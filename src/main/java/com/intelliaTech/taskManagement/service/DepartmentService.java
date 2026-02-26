package com.intelliaTech.taskManagement.service;

import com.intelliaTech.taskManagement.dto.request.DepartmentRequest;
import com.intelliaTech.taskManagement.dto.response.DepartmentResponse;

import java.util.List;
import java.util.UUID;

public interface DepartmentService {

    DepartmentResponse createDepartment(DepartmentRequest request);

    List<DepartmentResponse> getAllDepartments();

    DepartmentResponse getDepartmentById(UUID id);

  void deleteDepartment(UUID id);
}
