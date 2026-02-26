package com.intelliaTech.taskManagement.service;

import com.intelliaTech.taskManagement.dto.request.StatusUpdateRequest;
import com.intelliaTech.taskManagement.dto.request.TaskRequest;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.TaskResponse;
import com.intelliaTech.taskManagement.dto.response.TaskStatsResponse;
import com.intelliaTech.taskManagement.enums.Status;

import java.util.UUID;

public interface TaskService {

    // Create task
    TaskResponse createTask(TaskRequest request, String managerEmail);

    // Get all tasks with optional status filter
    PageResponse<TaskResponse> getAllTasks(
            String managerEmail,
            Status status,
            int page, int size,
            String sortBy, String sortDir
    );

    // Get task by ID
    TaskResponse getTaskById(UUID id, String managerEmail);

    // Update task
    TaskResponse updateTask(UUID id, TaskRequest request, String managerEmail);

    // Soft delete task
    void deleteTask(UUID id, String managerEmail);

    // Get today's tasks
    PageResponse<TaskResponse> getTodayTasks(
            String managerEmail,
            int page, int size,
            String sortBy, String sortDir
    );

    // Get task stats
    TaskStatsResponse getTaskStats(String managerEmail);


    // Get my tasks with optional status filter
    PageResponse<TaskResponse> getMyTasks(
            String employeeEmail,
            Status status,
            int page, int size,
            String sortBy, String sortDir
    );

    // Get my today's tasks
    PageResponse<TaskResponse> getMyTodayTasks(
            String employeeEmail,
            int page, int size,
            String sortBy, String sortDir
    );

    // Update task status
    TaskResponse updateTaskStatus(
            UUID id,
            StatusUpdateRequest request,
            String employeeEmail
    );

}
