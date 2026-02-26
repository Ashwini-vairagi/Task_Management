package com.intelliaTech.taskManagement.service.implementation;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.ChangePasswordRequest;
import com.intelliaTech.taskManagement.dto.request.RegisterEmployeeRequest;
import com.intelliaTech.taskManagement.dto.response.UserResponse;
import com.intelliaTech.taskManagement.entity.Department;
import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;
import com.intelliaTech.taskManagement.exception.AccessDeniedException;
import com.intelliaTech.taskManagement.exception.AlreadyExistsException;
import com.intelliaTech.taskManagement.exception.UserNotFoundException;
import com.intelliaTech.taskManagement.mapper.UserMapper;
import com.intelliaTech.taskManagement.repository.UserRepository;
import com.intelliaTech.taskManagement.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {


    public final UserRepository userRepository;
    public final UserMapper userMapper;
    public final PasswordEncoder passwordEncoder;

    // Manager creates Employee
    public UserResponse registerEmployee(RegisterEmployeeRequest request, String managerEmail){

        log.info("Manager {} registering employee: {}",
                managerEmail, request.email());

        User manager = userRepository.findByEmail(managerEmail)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Manager not found or deactivated with email: {}", managerEmail);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + managerEmail
                    );
                });

        if (userRepository.existsByEmail(request.email())) {
            log.error("Email already exists: {}", request.email());
            throw new AlreadyExistsException(
                    AppConstants.EMAIL_ALREADY_EXISTS + request.email()
            );
        }

        Department department =manager.getDepartment();

        User employee = userMapper.toEntity(request);

        employee.setPassword(passwordEncoder.encode(request.temporaryPassword()));
        employee.setRole(Role.EMPLOYEE);
        employee.setDepartment(department);
        employee.setIsActive(true);
        employee.setIsPasswordChanged(false);

        User saved = userRepository.save(employee);
        log.info("Employee registered successfully with id: {}", saved.getId());

        return userMapper.toResponse(saved);
    }

    // CHANGE PASSWORD
    public void changePassword(ChangePasswordRequest request,String userEmail) {

        log.info("Changing password for user: {}", userEmail);

        //Find user by email
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> {
                    log.error("User not found: {}", userEmail);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + userEmail
                    );
                });

        // Check old password is correct
        if (!passwordEncoder.matches(
                request.oldPassword(), user.getPassword())) {
            log.error("Wrong old password for user: {}", userEmail);
            throw new AccessDeniedException(AppConstants.WRONG_PASSWORD);
        }

        // Set new password
        user.setPassword(passwordEncoder.encode(request.newPassword()));

        // Mark password as changed
        user.setIsPasswordChanged(true);

        //Save
        userRepository.save(user);
        log.info("Password changed successfully for user: {}", userEmail);
    }

}
