package com.intelliaTech.taskManagement.controllers;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.CreateManagerRequest;
import com.intelliaTech.taskManagement.dto.request.UpdateManagerRequest;
import com.intelliaTech.taskManagement.dto.response.ApiResponse;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping(AppConstants.ADMIN_BASE)
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "APIs for Admin operations")
public class AdminController {

    private final AdminService adminService;

    @PostMapping
    @Operation(
            summary = "Create Manager",
            description = "Creates a new manager. Only ADMIN can perform this."
    )
    public ResponseEntity<ApiResponse<UserResponse>> createManager(@Valid @RequestBody CreateManagerRequest request){

        log.info("Request to create manager: {}", request.email());

        UserResponse response = adminService.createManager(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(AppConstants.MANAGER_CREATED, response));
    }

    @GetMapping
    @Operation(
            summary = "Get All Active Managers",
            description = "Returns paginated list of active managers. Only ADMIN can access."
    )
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllActiveManagers(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get all active managers");

        PageResponse<UserResponse> response = adminService
                .getAllActiveManagers(page, size, sortBy, sortDir);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Active managers fetched successfully", response
                ));
    }

    @GetMapping("/inactive")
    @Operation(
            summary = "Get All Inactive Managers",
            description = "Returns paginated list of inactive managers for history. Only ADMIN can access."
    )
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllInactiveManagers(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get all inactive managers");

        PageResponse<UserResponse> response = adminService
                .getAllInactiveManagers(page, size, sortBy, sortDir);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Inactive managers fetched successfully", response
                ));
    }

    // GET MANAGER BY ID
    @GetMapping("/{id}")
    @Operation(
            summary = "Get Manager by ID",
            description = "Returns a single manager by UUID. Only ADMIN can access."
    )
    public ResponseEntity<ApiResponse<UserResponse>> getManagerById(
            @PathVariable UUID id) {

        log.info("Request to get manager by id: {}", id);

        UserResponse response = adminService.getManagerById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Manager fetched successfully", response
                ));
    }

    // UPDATE MANAGER
    @PutMapping("/{id}")
    @Operation(
            summary = "Update Manager",
            description = "Updates manager name. Only ADMIN can perform this."
    )
    public ResponseEntity<ApiResponse<UserResponse>> updateManager(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateManagerRequest request) {

        log.info("Request to update manager with id: {}", id);

        UserResponse response = adminService.updateManager(id, request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Manager updated successfully", response
                ));
    }

    // DEACTIVATE MANAGER
    @PutMapping("/{id}/deactivate")
    @Operation(
            summary = "Deactivate Manager",
            description = "Deactivates a manager account. Only ADMIN can perform this."
    )
    public ResponseEntity<ApiResponse<Void>> deactivateManager(
            @PathVariable UUID id) {

        log.info("Request to deactivate manager with id: {}", id);

        adminService.deactivateManager(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Manager deactivated successfully"
                ));
    }

// GET MANAGER BY DEPARTMENT NAME

    @GetMapping("/department/{departmentName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get Manager by Department Name",
            description = "Returns active manager of given department."
    )
    public ResponseEntity<ApiResponse<UserResponse>> getManagerByDepartmentName(
            @PathVariable String departmentName) {

        log.info("Request to get manager by department: {}", departmentName);

        UserResponse response = adminService.getManagerByDepartmentName(departmentName);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Manager fetched successfully", response
                ));
    }
}
