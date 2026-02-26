package com.intelliaTech.taskManagement.mapper;

import com.intelliaTech.taskManagement.dto.request.CreateManagerRequest;
import com.intelliaTech.taskManagement.dto.request.RegisterEmployeeRequest;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // CreateManagerRequest → User Entity
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "isPasswordChanged", ignore = true)
    User toEntity(CreateManagerRequest request);

    // RegisterEmployeeRequest → User Entity
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "isPasswordChanged", ignore = true)
    User toEntity(RegisterEmployeeRequest request);

    // User Entity → UserResponse
    @Mapping(target = "departmentName", source = "department.name")
    UserResponse toResponse(User user);
}