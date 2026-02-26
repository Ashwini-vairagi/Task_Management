package com.intelliaTech.taskManagement.service.implementation;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;
import com.intelliaTech.taskManagement.exception.AccessDeniedException;
import com.intelliaTech.taskManagement.exception.UserNotFoundException;
import com.intelliaTech.taskManagement.mapper.UserMapper;
import com.intelliaTech.taskManagement.repository.UserRepository;
import com.intelliaTech.taskManagement.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;


    // GET MY DEPARTMENT EMPLOYEES
    @Override
    public PageResponse<UserResponse> getMyDepartmentEmployees(
            String managerEmail,
            String name,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        log.info("Manager {} fetching department employees", managerEmail);

        // Find manager
        User manager = userRepository.findByEmail(managerEmail)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Manager not found: {}", managerEmail);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + managerEmail
                    );
                });

        // Get department name
        String departmentName = manager.getDepartment().getName();
        log.info("Fetching employees for department: {}", departmentName);

        // Build pageable
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        //Fetch employees
        if (name == null) name = "";

        Page<User> employees = userRepository
                .findByDepartment_NameAndRoleAndNameContainingIgnoreCase(
                        departmentName, Role.EMPLOYEE, name, pageable
                );

        log.info("Total employees found: {}", employees.getTotalElements());

        return PageResponse.of(employees.map(userMapper::toResponse));
    }


    // GET EMPLOYEE BY ID
    @Override
    public UserResponse getEmployeeById(UUID id, String managerEmail) {
        log.info("Manager {} fetching employee by id: {}", managerEmail, id);

        // Find manager
        User manager = userRepository.findByEmail(managerEmail)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Manager not found: {}", managerEmail);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + managerEmail
                    );
                });

        // Find employee
        User employee = userRepository.findById(id)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Employee not found: {}", id);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + id
                    );
                });

        // Check same department
        if (!manager.getDepartment().getId()
                .equals(employee.getDepartment().getId())) {
            log.error("Employee {} not in manager {} department",
                    id, managerEmail);
            throw new AccessDeniedException(
                    AppConstants.DIFFERENT_DEPARTMENT
            );
        }

        return userMapper.toResponse(employee);
    }


    // DEACTIVATE EMPLOYEE
    @Override
    public void deactivateEmployee(UUID id, String managerEmail) {
        log.info("Manager {} deactivating employee: {}", managerEmail, id);

        // Find manager
        User manager = userRepository.findByEmail(managerEmail)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Manager not found: {}", managerEmail);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + managerEmail
                    );
                });

        // Find employee
        User employee = userRepository.findById(id)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Employee not found: {}", id);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + id
                    );
                });

        // Check same department
        if (!manager.getDepartment().getId()
                .equals(employee.getDepartment().getId())) {
            log.error("Employee {} not in manager {} department",
                    id, managerEmail);
            throw new AccessDeniedException(
                    AppConstants.DIFFERENT_DEPARTMENT
            );
        }

        // Deactivate
        employee.setIsActive(false);
        userRepository.save(employee);

        log.info("Employee deactivated successfully: {}", id);
    }

}
