package com.department_library_service.demo.controller;

import com.department_library_service.demo.domain.Role;
import com.department_library_service.demo.dto.MaterialCreateRequest;
import com.department_library_service.demo.dto.MaterialDetailResponse;
import com.department_library_service.demo.dto.MaterialSummaryResponse;
import com.department_library_service.demo.dto.MaterialUpdateRequest;
import com.department_library_service.demo.dto.UserResponse;
import com.department_library_service.demo.service.MaterialService;
import com.department_library_service.demo.service.MaterialService.DownloadedFile;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public Page<MaterialSummaryResponse> getCatalog(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UUID disciplineId,
            @RequestParam(required = false) Integer publicationYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session
    ) {
        requireAuthenticated(session);
        return materialService.getCatalog(query, disciplineId, publicationYear, page, size);
    }

    @GetMapping("/{id}")
    public MaterialDetailResponse getById(@PathVariable UUID id, HttpSession session) {
        requireAuthenticated(session);
        return materialService.getById(id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID id, HttpSession session) {
        requireAuthenticated(session);
        DownloadedFile file = materialService.download(id);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(file.fileName())
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(disposition);
        headers.setContentType(MediaType.APPLICATION_PDF);

        return ResponseEntity.ok()
                .headers(headers)
                .body(file.resource());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialDetailResponse create(
            @Valid @RequestPart("data") MaterialCreateRequest request,
            @RequestPart("file") MultipartFile file,
            HttpSession session
    ) {
        requireLibrarian(session);
        return materialService.create(request, file);
    }

    @PutMapping("/{id}")
    public MaterialDetailResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody MaterialUpdateRequest request,
            HttpSession session
    ) {
        requireLibrarian(session);
        return materialService.update(id, request);
    }

    @PatchMapping("/{id}/hide")
    public MaterialDetailResponse hide(@PathVariable UUID id, HttpSession session) {
        requireLibrarian(session);
        return materialService.hide(id);
    }

    @GetMapping("/stats/top-downloads")
    public List<MaterialSummaryResponse> getTopDownloads(HttpSession session) {
        requireLibrarian(session);
        return materialService.getTop10Downloads();
    }

    private UserResponse requireAuthenticated(HttpSession session) {
        Object attribute = session.getAttribute(AuthController.SESSION_USER_KEY);
        if (!(attribute instanceof UserResponse user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход в систему");
        }
        return user;
    }

    private void requireLibrarian(HttpSession session) {
        UserResponse user = requireAuthenticated(session);
        if (user.role() != Role.LIBRARIAN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ разрешён только библиотекарю");
        }
    }
}