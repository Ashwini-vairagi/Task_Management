package com.intelliaTech.taskManagement.dto.response;

public record TaskStatsResponse(

        long total,
        long todo,
        long inProgress,
        long done,
        long overdue
) {
}
