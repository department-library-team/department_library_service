package com.department_library_service.demo.controller;

import com.department_library_service.demo.dto.FavoriteResponse;
import com.department_library_service.demo.dto.UserResponse;
import com.department_library_service.demo.service.FavoriteService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public List<FavoriteResponse> getFavorites(HttpSession session) {
        UserResponse user = requireAuthenticated(session);
        return favoriteService.getUserFavorites(user.id());
    }

    @PostMapping("/{materialId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@PathVariable UUID materialId, HttpSession session) {
        UserResponse user = requireAuthenticated(session);
        favoriteService.addFavorite(user.id(), materialId);
    }

    @DeleteMapping("/{materialId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable UUID materialId, HttpSession session) {
        UserResponse user = requireAuthenticated(session);
        favoriteService.removeFavorite(user.id(), materialId);
    }

    private UserResponse requireAuthenticated(HttpSession session) {
        Object attribute = session.getAttribute(AuthController.SESSION_USER_KEY);
        if (!(attribute instanceof UserResponse user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход в систему");
        }
        return user;
    }
}