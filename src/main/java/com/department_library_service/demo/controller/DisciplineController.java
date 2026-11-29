package com.department_library_service.demo.controller;

import com.department_library_service.demo.domain.Role;
import com.department_library_service.demo.dto.DisciplineRequest;
import com.department_library_service.demo.dto.DisciplineResponse;
import com.department_library_service.demo.dto.UserResponse;
import com.department_library_service.demo.service.DisciplineService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/disciplines")
@RequiredArgsConstructor
public class DisciplineController {

    private final DisciplineService disciplineService;

    @GetMapping
    public List<DisciplineResponse> findAll(HttpSession session) {
        requireAuthenticated(session);
        return disciplineService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplineResponse create(@Valid @RequestBody DisciplineRequest request, HttpSession session) {
        requireLibrarian(session);
        return disciplineService.create(request);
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