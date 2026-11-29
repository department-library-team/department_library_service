package com.department_library_service.demo.dto;

import java.util.UUID;

public record DisciplineResponse (
        UUID id,
        String name
) {

}
