package com.intelliaTech.taskManagement.controllers;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.response.ApiResponse;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(AppConstants.USER_BASE)
@RequiredArgsConstructor
@Tag(name = "User", description = "APIs for User operations")
public class UserController extends BaseController {

    private final UserService userService;


    // GET MY DEPARTMENT EMPLOYEES
    @GetMapping(AppConstants.GET_DEPARTMENT_EMPLOYEES)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Get Department Employees",
            description = "Manager gets all employees of his department."
    )
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getMyDepartmentEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE + "") int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SIZE + "") int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {

        log.info("Request to get department employees");

        PageResponse<UserResponse> response = userService.getMyDepartmentEmployees(
                        getCurrentUserEmail(),
                        name,
                        page,
                        size,
                        sortBy,
                        sortDir
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Employees fetched successfully", response
                ));
    }


    // GET EMPLOYEE BY ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Get Employee by ID",
            description = "Manager gets single employee by ID from his department."
    )
    public ResponseEntity<ApiResponse<UserResponse>> getEmployeeById(
            @PathVariable UUID id) {

        log.info("Request to get employee by id: {}", id);

        UserResponse response = userService
                .getEmployeeById(id, getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Employee fetched successfully", response
                ));
    }


    // DEACTIVATE EMPLOYEE
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
            summary = "Deactivate Employee",
            description = "Manager deactivates an employee from his department."
    )

    public ResponseEntity<ApiResponse<Void>> deactivateEmployee(
            @PathVariable UUID id) {

        log.info("Request to deactivate employee: {}", id);

        userService.deactivateEmployee(id, getCurrentUserEmail());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Employee deactivated successfully"
                ));
    }

}
