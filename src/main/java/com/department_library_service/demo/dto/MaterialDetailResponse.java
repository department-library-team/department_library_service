package com.department_library_service.demo.dto;

import java.util.UUID;

public record MaterialDetailResponse (
        UUID id,
        String title,
        String authors,
        Integer publicationYear,
        UUID disciplineId,
        String disciplineName,
        String description,
        String fileName,
        String fileType,
        Long fileSizeBytes,
        boolean hidden,
        Long downloadsCount
) {
}
