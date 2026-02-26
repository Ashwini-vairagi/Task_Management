package com.intelliaTech.taskManagement.controllers;


import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.StatusUpdateRequest;
import com.intelliaTech.taskManagement.dto.request.TaskRequest;
import com.intelliaTech.taskManagement.dto.response.ApiResponse;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.TaskResponse;
import com.intelliaTech.taskManagement.dto.response.TaskStatsResponse;
import com.intelliaTech.taskManagement.enums.Status;
import com.intelliaTech.taskManagement.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(AppConstants.TASK_BASE)
@RequiredArgsConstructor
@Tag(name = "Task", description = "APIs for Task operations")
public class TaskController extends BaseController {

    private final TaskService taskService;


    // CREATE TASK
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Create Task",
            description = "Manager creates and assigns task to employee."
    )
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request) {

        log.info("Request to create task: {}", request.title());

        TaskResponse response = taskService
                .createTask(request, getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        AppConstants.TASK_CREATED, response
                ));
    }


    // GET ALL TASKS
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Get All Tasks",
            description = "Manager gets all tasks with optional status filter."
    )
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getAllTasks(
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get all tasks");

        PageResponse<TaskResponse> response = taskService.getAllTasks(
                getCurrentUserEmail(),
                status, page, size, sortBy, sortDir
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Tasks fetched successfully", response
                ));
    }


    // GET TASK BY ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Get Task by ID",
            description = "Manager gets single task by ID."
    )

    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(
            @PathVariable UUID id) {

        log.info("Request to get task by id: {}", id);

        TaskResponse response = taskService
                .getTaskById(id, getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Task fetched successfully", response
                ));
    }

    // UPDATE TASK
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Update Task",
            description = "Manager updates task details."
    )
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable UUID id,
            @Valid @RequestBody TaskRequest request) {

        log.info("Request to update task: {}", id);

        TaskResponse response = taskService
                .updateTask(id, request, getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        AppConstants.TASK_UPDATED, response
                ));
    }


    // DELETE TASK
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Delete Task",
            description = "Manager soft deletes a task."
    )
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable UUID id) {

        log.info("Request to delete task: {}", id);

        taskService.deleteTask(id, getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(AppConstants.TASK_DELETED));
    }


    // GET TODAY'S TASKS
    @GetMapping("/today")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Get Today's Tasks",
            description = "Manager gets all tasks due today."
    )
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getTodayTasks(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get today's tasks");

        PageResponse<TaskResponse> response = taskService.getTodayTasks(
                getCurrentUserEmail(), page, size, sortBy, sortDir
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Today's tasks fetched successfully", response
                ));
    }


    // GET TASK STATS
    @GetMapping("/stats")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Get Task Statistics",
            description = "Manager gets task statistics for his department."
    )
    public ResponseEntity<ApiResponse<TaskStatsResponse>> getTaskStats() {

        log.info("Request to get task stats");

        TaskStatsResponse response = taskService
                .getTaskStats(getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Task stats fetched successfully", response
                ));
    }


    // GET MY TASKS (EMPLOYEE)
    @GetMapping(AppConstants.GET_MY_TASKS)
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(
            summary = "Get My Tasks",
            description = "Employee gets all assigned tasks with optional status filter."
    )
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getMyTasks(
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get my tasks");

        PageResponse<TaskResponse> response = taskService.getMyTasks(
                getCurrentUserEmail(),
                status, page, size, sortBy, sortDir
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Tasks fetched successfully", response
                ));
    }

    // GET MY TODAY'S TASKS (EMPLOYEE)
    @GetMapping("/my-tasks/today")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(
            summary = "Get My Today's Tasks",
            description = "Employee gets tasks due today."
    )
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getMyTodayTasks(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get my today's tasks");

        PageResponse<TaskResponse> response = taskService.getMyTodayTasks(
                getCurrentUserEmail(), page, size, sortBy, sortDir
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Today's tasks fetched successfully", response
                ));
    }

    // UPDATE TASK STATUS (EMPLOYEE)
    @PutMapping(AppConstants.UPDATE_TASK_STATUS)
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(
            summary = "Update Task Status",
            description = "Employee updates status of assigned task."
    )
    public ResponseEntity<ApiResponse<TaskResponse>> updateTaskStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {

        log.info("Request to update task status: {}", id);

        TaskResponse response = taskService.updateTaskStatus(
                id, request, getCurrentUserEmail()
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        AppConstants.STATUS_UPDATED, response
                ));
    }

}


