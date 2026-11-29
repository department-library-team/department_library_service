package com.department_library_service.demo.repository;

import com.department_library_service.demo.domain.Favorite;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {

    List<Favorite> findByUserId(UUID userId);

    Optional<Favorite> findByUserIdAndMaterialId(UUID userId, UUID materialId);

    boolean existsByUserIdAndMaterialId(UUID userId, UUID materialId);
}