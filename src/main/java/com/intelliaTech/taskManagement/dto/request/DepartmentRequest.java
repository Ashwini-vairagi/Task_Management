package com.intelliaTech.taskManagement.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(

        @NotBlank(message="Department name cannot be blank")
        String name
) {
}
