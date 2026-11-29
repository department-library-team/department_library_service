package com.department_library_service.demo.service;

import com.department_library_service.demo.domain.Discipline;
import com.department_library_service.demo.domain.Material;
import com.department_library_service.demo.dto.MaterialCreateRequest;
import com.department_library_service.demo.dto.MaterialDetailResponse;
import com.department_library_service.demo.dto.MaterialSummaryResponse;
import com.department_library_service.demo.dto.MaterialUpdateRequest;
import com.department_library_service.demo.repository.DisciplineRepository;
import com.department_library_service.demo.repository.MaterialRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private static final long MAX_FILE_SIZE_BYTES = 50L * 1024L * 1024L;

    private final MaterialRepository materialRepository;
    private final DisciplineRepository disciplineRepository;

    @Value("${app.storage.materials-dir:storage/materials}")
    private String materialsDir;

    @Transactional(readOnly = true)
    public Page<MaterialSummaryResponse> getCatalog(
            String query,
            UUID disciplineId,
            Integer publicationYear,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = size > 0 ? size : 20;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("title").ascending());

        String normalizedQuery = (query == null || query.isBlank()) ? null : query.trim();
        return materialRepository.searchCatalog(normalizedQuery, disciplineId, publicationYear, pageable)
                .map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public MaterialDetailResponse getById(UUID id) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал не найден"));
        return toDetail(material);
    }

    @Transactional
    public MaterialDetailResponse create(MaterialCreateRequest request, MultipartFile file) {
        validatePdfFile(file);

        Discipline discipline = disciplineRepository.findById(request.disciplineId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Дисциплина не найдена"));

        String originalName = (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank())
                ? "document.pdf"
                : Paths.get(file.getOriginalFilename()).getFileName().toString();

        Path storedPath = saveFileToDisk(file);

        Material material = Material.builder()
                .title(request.title().trim())
                .authors(request.authors().trim())
                .publicationYear(request.publicationYear())
                .discipline(discipline)
                .description(request.description())
                .fileName(originalName)
                .fileType("application/pdf")
                .fileSizeBytes(file.getSize())
                .fileStoragePath(storedPath.toString())
                .hidden(false)
                .downloadsCount(0L)
                .build();

        return toDetail(materialRepository.save(material));
    }

    @Transactional
    public MaterialDetailResponse update(UUID id, MaterialUpdateRequest request) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал не найден"));

        Discipline discipline = disciplineRepository.findById(request.disciplineId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Дисциплина не найдена"));

        material.setTitle(request.title().trim());
        material.setAuthors(request.authors().trim());
        material.setPublicationYear(request.publicationYear());
        material.setDiscipline(discipline);
        material.setDescription(request.description());
        material.setHidden(request.hidden());

        return toDetail(materialRepository.save(material));
    }

    @Transactional
    public MaterialDetailResponse hide(UUID id) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал не найден"));
        material.setHidden(true);
        return toDetail(materialRepository.save(material));
    }

    @Transactional
    public DownloadedFile download(UUID id) {
        Material material = materialRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал не найден"));
        if (material.isHidden()) {
            throw new ResponseStatusException(HttpStatus.GONE, "Материал скрыт и недоступен для скачивания");
        }

        try {
            byte[] content = Files.readAllBytes(Paths.get(material.getFileStoragePath()));
            material.setDownloadsCount(material.getDownloadsCount() + 1L);
            materialRepository.save(material);
            return new DownloadedFile(material.getFileName(), material.getFileType(), new ByteArrayResource(content));
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось прочитать файл");
        }
    }

    @Transactional(readOnly = true)
    public List<MaterialSummaryResponse> getTop10Downloads() {
        return materialRepository.findTop10ByHiddenFalseOrderByDownloadsCountDesc().stream()
                .map(this::toSummary)
                .toList();
    }

    private void validatePdfFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Файл обязателен");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Размер файла превышает 50 МБ");
        }
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        boolean isPdf = "application/pdf".equalsIgnoreCase(contentType) || filename.endsWith(".pdf");
        if (!isPdf) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Допускаются только файлы формата PDF");
        }
    }

    private Path saveFileToDisk(MultipartFile file) {
        try {
            Path dirPath = Paths.get(materialsDir);
            Files.createDirectories(dirPath);
            Path target = dirPath.resolve(UUID.randomUUID() + ".pdf");
            Files.write(target, file.getBytes());
            return target;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Не удалось сохранить файл");
        }
    }

    private MaterialSummaryResponse toSummary(Material material) {
        return new MaterialSummaryResponse(
                material.getId(),
                material.getTitle(),
                material.getAuthors(),
                material.getPublicationYear(),
                material.getDiscipline().getName(),
                material.isHidden(),
                material.getDownloadsCount()
        );
    }

    private MaterialDetailResponse toDetail(Material material) {
        return new MaterialDetailResponse(
                material.getId(),
                material.getTitle(),
                material.getAuthors(),
                material.getPublicationYear(),
                material.getDiscipline().getId(),
                material.getDiscipline().getName(),
                material.getDescription(),
                material.getFileName(),
                material.getFileType(),
                material.getFileSizeBytes(),
                material.isHidden(),
                material.getDownloadsCount()
        );
    }

    public record DownloadedFile(String fileName, String contentType, Resource resource) {
    }
}