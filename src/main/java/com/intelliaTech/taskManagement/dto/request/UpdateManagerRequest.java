package com.intelliaTech.taskManagement.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateManagerRequest(

        @NotBlank(message = "Name cannot be blank")
        String name

) {}
