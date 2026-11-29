package com.department_library_service.demo.dto;

import com.department_library_service.demo.domain.Role;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        Role role
) {
}