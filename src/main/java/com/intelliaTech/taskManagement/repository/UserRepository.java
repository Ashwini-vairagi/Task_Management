package com.intelliaTech.taskManagement.repository;

import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // Auth
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // Admin — get managers by active status
    Page<User> findByRoleAndIsActive(
            Role role, Boolean isActive, Pageable pageable
    );

   boolean existsByDepartment_NameAndRoleAndIsActive(String departmentName,Role role,boolean isActive);

    // Admin — get manager by department name
    Optional<User> findByDepartment_NameAndRole(
            String departmentName, Role role
    );

    // Manager — get employees with name filter + pagination
    Page<User> findByDepartment_NameAndRoleAndNameContainingIgnoreCase(
            String departmentName, Role role, String name, Pageable pageable
    );

}

