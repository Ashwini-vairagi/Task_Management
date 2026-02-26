package com.intelliaTech.taskManagement.controllers;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.ChangePasswordRequest;
import com.intelliaTech.taskManagement.dto.request.RegisterEmployeeRequest;
import com.intelliaTech.taskManagement.dto.response.ApiResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping(AppConstants.AUTH_BASE)
@RequiredArgsConstructor
@Tag(name = "Auth", description = "APIs for Authentication operations")
public class AuthController extends BaseController {

    public final AuthService authService;

    // REGISTER EMPLOYEE
    @PostMapping(AppConstants.REGISTER_EMPLOYEE)
    @Operation(
            summary = "Register Employee",
            description = "Manager registers a new employee in his department."
    )
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<UserResponse>> registerEmployee(
            @Valid @RequestBody RegisterEmployeeRequest request) {

        // Email from Security Context
        String managerEmail = getCurrentUserEmail();

        UserResponse response = authService.registerEmployee(request,managerEmail);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse
                .success(AppConstants.EMPLOYEE_REGISTERED, response));
    }

    // CHANGE PASSWORD
    @PutMapping(AppConstants.CHANGE_PASSWORD)
    @Operation(
            summary = "Change Password",
            description = "Change password for logged in user. All roles can use this."
    )
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        // Email from Security Context
        String managerEmail = getCurrentUserEmail();
        log.info("Request to change password for user: {}",managerEmail);

        authService.changePassword(request,managerEmail);// logged in user email

        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(AppConstants.PASSWORD_CHANGED));
    }
}
