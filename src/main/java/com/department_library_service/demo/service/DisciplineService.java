package com.department_library_service.demo.service;

import com.department_library_service.demo.domain.Discipline;
import com.department_library_service.demo.dto.DisciplineRequest;
import com.department_library_service.demo.dto.DisciplineResponse;
import com.department_library_service.demo.repository.DisciplineRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class DisciplineService {

    private final DisciplineRepository disciplineRepository;

    @Transactional(readOnly = true)
    public List<DisciplineResponse> findAll() {
        return disciplineRepository.findAll().stream()
                .map(d -> new DisciplineResponse(d.getId(), d.getName()))
                .toList();
    }

    @Transactional
    public DisciplineResponse create(DisciplineRequest request) {
        String normalizedName = request.name().trim();
        if (normalizedName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Название дисциплины не должно быть пустым");
        }
        if (disciplineRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Дисциплина с таким названием уже существует");
        }

        Discipline saved = disciplineRepository.save(
                Discipline.builder().name(normalizedName).build()
        );
        return new DisciplineResponse(saved.getId(), saved.getName());
    }
}