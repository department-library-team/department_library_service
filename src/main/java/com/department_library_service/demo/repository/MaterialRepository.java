package com.department_library_service.demo.repository;

import com.department_library_service.demo.domain.Material;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaterialRepository extends JpaRepository<Material, UUID> {

    Page<Material> findByHiddenFalse(Pageable pageable);

    @Query("""
            SELECT m FROM Material m
            WHERE m.hidden = false
              AND (
                :query IS NULL OR :query = ''
                OR LOWER(m.title) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(m.authors) LIKE LOWER(CONCAT('%', :query, '%'))
              )
              AND (:disciplineId IS NULL OR m.discipline.id = :disciplineId)
              AND (:publicationYear IS NULL OR m.publicationYear = :publicationYear)
            """)
    Page<Material> searchCatalog(
            @Param("query") String query,
            @Param("disciplineId") UUID disciplineId,
            @Param("publicationYear") Integer publicationYear,
            Pageable pageable
    );

    List<Material> findTop10ByHiddenFalseOrderByDownloadsCountDesc();
}