package com.intelliaTech.taskManagement.dto.request;

import com.intelliaTech.taskManagement.enums.Priority;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record TaskRequest(
        @NotBlank(message = "Title cannot be blank")
        String title,

        String description,

        @NotNull(message = "Priority cannot be null")
        Priority priority,

        @NotNull(message = "Due date cannot be null")
        @Future(message = "Due date must be in future")
        LocalDate dueDate,

        @NotNull(message = "Assigned employee cannot be null")
        UUID assignedToId
) {
}
