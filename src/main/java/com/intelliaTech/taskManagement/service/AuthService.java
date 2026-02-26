package com.intelliaTech.taskManagement.service;

import com.intelliaTech.taskManagement.dto.request.ChangePasswordRequest;
import com.intelliaTech.taskManagement.dto.request.RegisterEmployeeRequest;
import com.intelliaTech.taskManagement.dto.response.UserResponse;

public interface AuthService {

    // Manager creates Employee
    UserResponse registerEmployee(RegisterEmployeeRequest request, String managerEmail);

    // Change password — all roles
    void changePassword(ChangePasswordRequest request, String userEmail);


}
