package com.intelliaTech.taskManagement.dto.request;

import com.intelliaTech.taskManagement.enums.Status;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Status cannot be null")
        Status status
) {
}
