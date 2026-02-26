package com.intelliaTech.taskManagement.repository;

import com.intelliaTech.taskManagement.entity.Task;
import com.intelliaTech.taskManagement.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {


    // Get all tasks created by manager
    Page<Task> findByCreatedByManager_EmailAndIsDeletedFalse(
            String managerEmail, Pageable pageable
    );

    // Get tasks by status created by manager
    Page<Task> findByCreatedByManager_EmailAndStatusAndIsDeletedFalse(
            String managerEmail, Status status, Pageable pageable
    );

    // Get today's tasks created by manager
    Page<Task> findByCreatedByManager_EmailAndDueDateAndIsDeletedFalse(
            String managerEmail, LocalDate dueDate, Pageable pageable
    );



    // Get all tasks assigned to employee
    Page<Task> findByAssignedTo_EmailAndIsDeletedFalse(
            String employeeEmail, Pageable pageable
    );

    // Get tasks by status assigned to employee
    Page<Task> findByAssignedTo_EmailAndStatusAndIsDeletedFalse(
            String employeeEmail, Status status, Pageable pageable
    );

    // Get today's tasks assigned to employee
    Page<Task> findByAssignedTo_EmailAndDueDateAndIsDeletedFalse(
            String employeeEmail, LocalDate dueDate, Pageable pageable
    );


    // Count by status for manager
    long countByCreatedByManager_EmailAndStatusAndIsDeletedFalse(
            String managerEmail, Status status
    );

    // Count total tasks for manager
    long countByCreatedByManager_EmailAndIsDeletedFalse(
            String managerEmail
    );

    // Count overdue tasks for manager
    @Query("SELECT COUNT(t) FROM Task t " +
            "WHERE t.createdByManager.email = :managerEmail " +
            "AND t.dueDate < :today " +
            "AND t.status != :status " +
            "AND t.isDeleted = false")
    long countOverdueTasks(
            @Param("managerEmail") String managerEmail,
            @Param("today") LocalDate today,
            @Param("status") Status status
    );

}

