package com.department_library_service.demo.dto;

import java.util.UUID;

public record FavoriteResponse(
        UUID materialId,
        String title,
        String authors,
        Integer publicationYear,
        String disciplineName,
        boolean hidden,
        boolean downloadable
) {
}