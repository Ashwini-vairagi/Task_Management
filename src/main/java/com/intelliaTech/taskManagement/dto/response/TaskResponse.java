package com.intelliaTech.taskManagement.dto.response;

import com.intelliaTech.taskManagement.enums.Priority;
import com.intelliaTech.taskManagement.enums.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        String title,
        String description,
        Status status,
        Priority priority,
        LocalDate dueDate,
        String assignedToName,
        String createdByManagerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
