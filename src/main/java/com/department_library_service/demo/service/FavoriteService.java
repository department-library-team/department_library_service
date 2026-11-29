package com.department_library_service.demo.service;

import com.department_library_service.demo.domain.Favorite;
import com.department_library_service.demo.domain.Material;
import com.department_library_service.demo.domain.User;
import com.department_library_service.demo.dto.FavoriteResponse;
import com.department_library_service.demo.repository.FavoriteRepository;
import com.department_library_service.demo.repository.MaterialRepository;
import com.department_library_service.demo.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final MaterialRepository materialRepository;

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getUserFavorites(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }
        return favoriteRepository.findByUserId(userId).stream()
                .map(fav -> {
                    Material m = fav.getMaterial();
                    return new FavoriteResponse(
                            m.getId(),
                            m.getTitle(),
                            m.getAuthors(),
                            m.getPublicationYear(),
                            m.getDiscipline().getName(),
                            m.isHidden(),
                            !m.isHidden()
                    );
                })
                .toList();
    }

    @Transactional
    public void addFavorite(UUID userId, UUID materialId) {
        if (favoriteRepository.existsByUserIdAndMaterialId(userId, materialId)) {
            return;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал не найден"));

        favoriteRepository.save(Favorite.builder()
                .user(user)
                .material(material)
                .build());
    }

    @Transactional
    public void removeFavorite(UUID userId, UUID materialId) {
        favoriteRepository.findByUserIdAndMaterialId(userId, materialId)
                .ifPresent(favoriteRepository::delete);
    }
}