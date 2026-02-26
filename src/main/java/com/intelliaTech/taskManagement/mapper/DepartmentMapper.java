package com.intelliaTech.taskManagement.mapper;

import com.intelliaTech.taskManagement.dto.request.DepartmentRequest;
import com.intelliaTech.taskManagement.dto.response.DepartmentResponse;
import com.intelliaTech.taskManagement.entity.Department;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    // DepartmentRequest → Department Entity
    Department toEntity(DepartmentRequest request);

    // Department Entity → DepartmentResponse
    DepartmentResponse toResponse(Department department);

}
