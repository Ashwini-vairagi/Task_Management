package com.intelliaTech.taskManagement.controllers;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.DepartmentRequest;
import com.intelliaTech.taskManagement.dto.response.ApiResponse;
import com.intelliaTech.taskManagement.dto.response.DepartmentResponse;
import com.intelliaTech.taskManagement.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(AppConstants.DEPARTMENT_BASE)
@RequiredArgsConstructor
public class DepartmentController {

    public final DepartmentService departmentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create Department",
            description = "Creates a new department. Only ADMIN can perform this action."
    )
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(@Valid @RequestBody DepartmentRequest request) {

        log.info("Request to create department: {}", request.name());
        DepartmentResponse response = departmentService.createDepartment(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(AppConstants.DEPARTMENT_CREATED, response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Get All Departments",
            description = "Returns list of all departments. ADMIN and MANAGER can access."
    )
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAllDepartments() {

        log.info("Request to get all departments");
        List<DepartmentResponse> response = departmentService.getAllDepartments();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success("Departments fetched successfully", response));
    }

    @GetMapping(AppConstants.DEPARTMENT_BY_ID)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(
            summary = "Get Department by ID",
            description = "Returns a single department by its UUID. ADMIN and MANAGER can access."
    )

    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartmentById(
            @PathVariable UUID id) {

        log.info("Request to get department by id: {}", id);
        DepartmentResponse response = departmentService.getDepartmentById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success("Department fetched successfully", response));
    }

    @DeleteMapping(AppConstants.DEPARTMENT_BY_ID)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete Department",
            description = "Soft deletes a department by ID. Only ADMIN can perform this action."
    )
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(
            @PathVariable UUID id) {

        log.info("Request to delete department by id: {}", id);
        departmentService.deleteDepartment(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(AppConstants.DEPARTMENT_DELETED));
    }

}
