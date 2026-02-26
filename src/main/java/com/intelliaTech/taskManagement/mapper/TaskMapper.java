package com.intelliaTech.taskManagement.mapper;


import com.intelliaTech.taskManagement.dto.request.TaskRequest;
import com.intelliaTech.taskManagement.dto.response.TaskResponse;
import com.intelliaTech.taskManagement.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    // TaskRequest → Task Entity
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "assignedTo", ignore = true)
    @Mapping(target = "createdByManager", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    Task toEntity(TaskRequest request);

    // Task Entity → TaskResponse
    @Mapping(target = "assignedToName", source = "assignedTo.name")
    @Mapping(target = "createdByManagerName", source = "createdByManager.name")
    TaskResponse toResponse(Task task);

}

