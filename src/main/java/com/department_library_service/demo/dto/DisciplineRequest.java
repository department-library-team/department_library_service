package com.department_library_service.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record DisciplineRequest (
    @NotBlank String name
) {

}
