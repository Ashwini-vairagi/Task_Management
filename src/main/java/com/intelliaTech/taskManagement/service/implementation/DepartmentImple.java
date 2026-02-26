package com.intelliaTech.taskManagement.service.implementation;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.DepartmentRequest;
import com.intelliaTech.taskManagement.dto.response.DepartmentResponse;
import com.intelliaTech.taskManagement.entity.Department;
import com.intelliaTech.taskManagement.exception.AlreadyExistsException;
import com.intelliaTech.taskManagement.exception.DepartmentNotFoundException;
import com.intelliaTech.taskManagement.mapper.DepartmentMapper;
import com.intelliaTech.taskManagement.repository.DepartmentRepository;
import com.intelliaTech.taskManagement.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentImple implements DepartmentService {

    public final DepartmentRepository departmentRepository;
    public final DepartmentMapper departmentMapper;

    public DepartmentResponse createDepartment(DepartmentRequest request){

        log.info("Creating department with name:-",request.name());

        if(departmentRepository.existsByName(request.name())){
            log.error("Department already exists with name:-", request.name());

            throw new AlreadyExistsException( AppConstants.DEPARTMENT_ALREADY_EXISTS + request.name());

        }

        Department department = departmentMapper.toEntity(request);

        Department saved = departmentRepository.save(department);

        return departmentMapper.toResponse(saved);
    }

    public List<DepartmentResponse> getAllDepartments() {
        log.info("Fetching all departments");

        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }


    public DepartmentResponse getDepartmentById(UUID id) {
        log.info("Fetching department with id: {}", id);

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Department not found with id: {}", id);
                    return new DepartmentNotFoundException(
                            AppConstants.DEPARTMENT_NOT_FOUND + id
                    );
                });

        return departmentMapper.toResponse(department);
    }

    public void deleteDepartment(UUID id) {
        log.info("Deleting department with id: {}", id);

        // Check department exists
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Department not found with id: {}", id);
                    return new DepartmentNotFoundException(
                            AppConstants.DEPARTMENT_NOT_FOUND + id
                    );
                });

        departmentRepository.delete(department);
        log.info("Department deleted successfully with id: {}", id);
    }


}
