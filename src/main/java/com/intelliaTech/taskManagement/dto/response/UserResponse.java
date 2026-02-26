package com.intelliaTech.taskManagement.dto.response;

import com.intelliaTech.taskManagement.enums.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        Role role,
        String departmentName
) {
}
