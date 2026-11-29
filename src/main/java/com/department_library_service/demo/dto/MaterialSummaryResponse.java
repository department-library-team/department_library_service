package com.department_library_service.demo.dto;

import java.util.UUID;

public record MaterialSummaryResponse(
        UUID id,
        String title,
        String authors,
        Integer publicationYear,
        String disciplineName,
        boolean hidden,
        Long downloadsCount
) {
}