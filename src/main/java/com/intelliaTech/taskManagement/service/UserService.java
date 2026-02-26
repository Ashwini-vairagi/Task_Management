package com.intelliaTech.taskManagement.service;


import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;

import java.util.UUID;

public interface UserService {

    // Get all employees of manager's department
    PageResponse<UserResponse> getMyDepartmentEmployees(
            String managerEmail,
            String name,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    // Get employee by ID
    UserResponse getEmployeeById(UUID id, String managerEmail);

    // Deactivate employee
    void deactivateEmployee(UUID id, String managerEmail);

}
