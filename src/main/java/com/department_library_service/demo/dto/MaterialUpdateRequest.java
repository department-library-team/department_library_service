package com.department_library_service.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record MaterialUpdateRequest(
        @NotBlank String title,
        @NotBlank String authors,
        @NotNull @Positive Integer publicationYear,
        @NotNull UUID disciplineId,
        String description,
        boolean hidden
        ) {

}

