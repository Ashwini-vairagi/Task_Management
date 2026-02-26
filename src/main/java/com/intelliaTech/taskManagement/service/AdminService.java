package com.intelliaTech.taskManagement.service;

import com.intelliaTech.taskManagement.dto.request.CreateManagerRequest;
import com.intelliaTech.taskManagement.dto.request.UpdateManagerRequest;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;

import java.util.Optional;
import java.util.UUID;

public interface AdminService {

    UserResponse createManager(CreateManagerRequest request);

    // Active managers — daily use
    PageResponse<UserResponse> getAllActiveManagers(
            int page, int size, String sortBy, String sortDir
    );

    // Inactive managers — history/audit
    PageResponse<UserResponse> getAllInactiveManagers(
            int page, int size, String sortBy, String sortDir
    );

    UserResponse getManagerById(UUID id);

    UserResponse updateManager(UUID id, UpdateManagerRequest request);

    void deactivateManager(UUID id);

    // Admin — get manager by department name
    UserResponse getManagerByDepartmentName(String departmentName
    );
}
