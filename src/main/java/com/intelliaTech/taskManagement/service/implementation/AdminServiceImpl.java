package com.intelliaTech.taskManagement.service.implementation;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.CreateManagerRequest;
import com.intelliaTech.taskManagement.dto.request.UpdateManagerRequest;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.entity.Department;
import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;
import com.intelliaTech.taskManagement.exception.AlreadyExistsException;
import com.intelliaTech.taskManagement.exception.DepartmentNotFoundException;
import com.intelliaTech.taskManagement.exception.UserNotFoundException;
import com.intelliaTech.taskManagement.mapper.UserMapper;
import com.intelliaTech.taskManagement.repository.DepartmentRepository;
import com.intelliaTech.taskManagement.repository.UserRepository;
import com.intelliaTech.taskManagement.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    //Create Manager by Admin
    public UserResponse createManager(CreateManagerRequest request) {
        log.info("Creating manager with email: {}", request.email());

        // Check email already exists
        if (userRepository.existsByEmail(request.email())) {
            log.error("Email already exists: {}", request.email());
            throw new AlreadyExistsException(
                    AppConstants.EMAIL_ALREADY_EXISTS + request.email()
            );
        }
        Department department = departmentRepository
                .findByName(request.departmentName())
                .orElseThrow(() -> {
                    log.error("Department not found: {}", request.departmentName());
                    return new DepartmentNotFoundException(
                            AppConstants.DEPARTMENT_NOT_FOUND + request.departmentName()
                    );
                });

        boolean managerExists = userRepository
                .existsByDepartment_NameAndRoleAndIsActive(
                        request.departmentName(), Role.MANAGER, true
                );

        if (managerExists) {
            log.error("Active manager already exists in department: {}",
                    request.departmentName());
            throw new AlreadyExistsException(
                    AppConstants.MANAGER_ALREADY_EXISTS + request.departmentName()
            );
        }

        User manager = userMapper.toEntity(request);

        // Set fields manually
        manager.setPassword(passwordEncoder.encode(request.temporaryPassword()));
        manager.setRole(Role.MANAGER);
        manager.setDepartment(department);
        manager.setIsActive(true);
        manager.setIsPasswordChanged(false);

        // Save to DB
        User saved = userRepository.save(manager);
        log.info("Manager created successfully with id: {}", saved.getId());

        return userMapper.toResponse(saved);
    }

    // Active managers — daily use
    public PageResponse<UserResponse> getAllActiveManagers(int page, int size, String sortBy, String sortDir){

        log.info("fatching all active manager");

        Sort sort = sortDir.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending().descending()
                                                                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page,size,sort);

        Page<User> managers = userRepository.findByRoleAndIsActive(Role.MANAGER,true,pageable);

        log.info("Total active managers found: {}", managers.getTotalElements());

        return PageResponse.of(managers.map(userMapper::toResponse));

    }

    // GET ALL INACTIVE MANAGERS (HISTORY)
    public PageResponse<UserResponse> getAllInactiveManagers(
            int page, int size,
            String sortBy, String sortDir) {

        log.info("Fetching all inactive managers");

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> managers = userRepository
                .findByRoleAndIsActive(Role.MANAGER, false, pageable);

        log.info("Total inactive managers found: {}", managers.getTotalElements());

        return PageResponse.of(managers.map(userMapper::toResponse));
    }

    // GET MANAGER BY ID
    @Override
    public UserResponse getManagerById(UUID id) {
        log.info("Fetching manager with id: {}", id);

        User manager = userRepository.findById(id)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Manager not found or deactivated with id: {}", id);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + id
                    );
                });


        return userMapper.toResponse(manager);
    }

    //UPDATE MANAGER
    public UserResponse updateManager(UUID id, UpdateManagerRequest request) {
        log.info("Updating manager with id: {}", id);

        // Find manager
        User manager = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Manager not found with id: {}", id);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + id
                    );
                });

        // Update name only
        manager.setName(request.name());

        // Save
        User updated = userRepository.save(manager);
        log.info("Manager updated successfully with id: {}", updated.getId());

        return userMapper.toResponse(updated);
    }
    // DEACTIVATE MANAGER
    public void deactivateManager(UUID id) {
        log.info("Deactivating manager with id: {}", id);

        User manager = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Manager not found with id: {}", id);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + id
                    );
                });

        // Soft deactivate
        manager.setIsActive(false);
        userRepository.save(manager);

        log.info("Manager deactivated successfully with id: {}", id);
    }


// GET MANAGER BY DEPARTMENT NAME
    public UserResponse getManagerByDepartmentName(String departmentName) {
        log.info("Fetching manager for department: {}", departmentName);

        User manager = userRepository
                .findByDepartment_NameAndRole(departmentName, Role.MANAGER)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("No active manager found for department: {}",
                            departmentName);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND
                                    + departmentName
                    );
                });

        return userMapper.toResponse(manager);
    }

}
