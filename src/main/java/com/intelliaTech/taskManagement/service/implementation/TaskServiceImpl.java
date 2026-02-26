package com.intelliaTech.taskManagement.service.implementation;

import com.intelliaTech.taskManagement.constants.AppConstants;
import com.intelliaTech.taskManagement.dto.request.StatusUpdateRequest;
import com.intelliaTech.taskManagement.dto.request.TaskRequest;
import com.intelliaTech.taskManagement.dto.response.PageResponse;
import com.intelliaTech.taskManagement.dto.response.TaskResponse;
import com.intelliaTech.taskManagement.dto.response.TaskStatsResponse;
import com.intelliaTech.taskManagement.entity.Task;
import com.intelliaTech.taskManagement.entity.User;
import com.intelliaTech.taskManagement.enums.Role;
import com.intelliaTech.taskManagement.enums.Status;
import com.intelliaTech.taskManagement.exception.AccessDeniedException;
import com.intelliaTech.taskManagement.exception.TaskNotFoundException;
import com.intelliaTech.taskManagement.exception.UserNotFoundException;
import com.intelliaTech.taskManagement.mapper.TaskMapper;
import com.intelliaTech.taskManagement.repository.TaskRepository;
import com.intelliaTech.taskManagement.repository.UserRepository;
import com.intelliaTech.taskManagement.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;


    // HELPER METHOD — Get Active User
    private User getActiveUser(String email) {
        return userRepository.findByEmail(email)
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("User not found or deactivated: {}", email);
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + email
                    );
                });
    }


    // HELPER METHOD — Build Pageable
    private Pageable buildPageable(
            int page, int size,
            String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        return PageRequest.of(page, size, sort);
    }

    // CREATE TASK
    @Override
    public TaskResponse createTask(
            TaskRequest request, String managerEmail) {

        log.info("Manager {} creating task: {}", managerEmail, request.title());

        //Find manager
        User manager = getActiveUser(managerEmail);

        //Find employee
        User employee = userRepository.findById(request.assignedToId())
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Employee not found: {}", request.assignedToId());
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + request.assignedToId()
                    );
                });

        // Check employee is EMPLOYEE role
        if (!employee.getRole().equals(Role.EMPLOYEE)) {
            log.error("User is not an employee: {}", request.assignedToId());
            throw new AccessDeniedException(AppConstants.NOT_AN_EMPLOYEE);
        }

        // Check same department
        if (!manager.getDepartment().getId()
                .equals(employee.getDepartment().getId())) {
            log.error("Employee not in manager's department");
            throw new AccessDeniedException(AppConstants.DIFFERENT_DEPARTMENT);
        }

        // Map and set fields
        Task task = taskMapper.toEntity(request);
        task.setStatus(Status.TODO);
        task.setAssignedTo(employee);
        task.setCreatedByManager(manager);
        task.setIsDeleted(false);

        //  Save
        Task saved = taskRepository.save(task);
        log.info("Task created successfully: {}", saved.getId());

        return taskMapper.toResponse(saved);
    }


    // GET ALL TASKS
    @Override
    public PageResponse<TaskResponse> getAllTasks(
            String managerEmail, Status status,
            int page, int size,
            String sortBy, String sortDir) {

        log.info("Manager {} fetching all tasks", managerEmail);

        getActiveUser(managerEmail);

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);

        Page<Task> tasks;

        if (status != null) {
            tasks = taskRepository
                    .findByCreatedByManager_EmailAndStatusAndIsDeletedFalse(
                            managerEmail, status, pageable
                    );
        } else {
            tasks = taskRepository
                    .findByCreatedByManager_EmailAndIsDeletedFalse(
                            managerEmail, pageable
                    );
        }

        log.info("Total tasks found: {}", tasks.getTotalElements());

        return PageResponse.of(tasks.map(taskMapper::toResponse));
    }

    // GET TASK BY ID
    @Override
    public TaskResponse getTaskById(UUID id, String managerEmail) {
        log.info("Manager {} fetching task: {}", managerEmail, id);

        User manager = getActiveUser(managerEmail);

        Task task = taskRepository.findById(id)
                .filter(t -> !t.getIsDeleted())
                .orElseThrow(() -> {
                    log.error("Task not found: {}", id);
                    return new TaskNotFoundException(
                            AppConstants.TASK_NOT_FOUND + id
                    );
                });

        // Check task belongs to this manager
        if (!task.getCreatedByManager().getEmail()
                .equals(manager.getEmail())) {
            log.error("Task does not belong to manager: {}", managerEmail);
            throw new AccessDeniedException(AppConstants.ACCESS_DENIED);
        }

        return taskMapper.toResponse(task);
    }


    // UPDATE TASK
    @Override
    public TaskResponse updateTask(
            UUID id, TaskRequest request, String managerEmail) {

        log.info("Manager {} updating task: {}", managerEmail, id);

        User manager = getActiveUser(managerEmail);

        // Find task
        Task task = taskRepository.findById(id)
                .filter(t -> !t.getIsDeleted())
                .orElseThrow(() -> {
                    log.error("Task not found: {}", id);
                    return new TaskNotFoundException(
                            AppConstants.TASK_NOT_FOUND + id
                    );
                });

        // Check ownership
        if (!task.getCreatedByManager().getEmail()
                .equals(manager.getEmail())) {
            log.error("Task does not belong to manager: {}", managerEmail);
            throw new AccessDeniedException(AppConstants.ACCESS_DENIED);
        }

        // Find new employee if changed
        User employee = userRepository.findById(request.assignedToId())
                .filter(User::getIsActive)
                .orElseThrow(() -> {
                    log.error("Employee not found: {}", request.assignedToId());
                    return new UserNotFoundException(
                            AppConstants.USER_NOT_FOUND + request.assignedToId()
                    );
                });

        // Check same department
        if (!manager.getDepartment().getId()
                .equals(employee.getDepartment().getId())) {
            log.error("Employee not in manager's department");
            throw new AccessDeniedException(AppConstants.DIFFERENT_DEPARTMENT);
        }

        // Update fields
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setAssignedTo(employee);

        Task updated = taskRepository.save(task);
        log.info("Task updated successfully: {}", id);

        return taskMapper.toResponse(updated);
    }


    // DELETE TASK (Soft Delete)
    @Override
    public void deleteTask(UUID id, String managerEmail) {
        log.info("Manager {} deleting task: {}", managerEmail, id);

        User manager = getActiveUser(managerEmail);

        Task task = taskRepository.findById(id)
                .filter(t -> !t.getIsDeleted())
                .orElseThrow(() -> {
                    log.error("Task not found: {}", id);
                    return new TaskNotFoundException(
                            AppConstants.TASK_NOT_FOUND + id
                    );
                });

        // Check ownership
        if (!task.getCreatedByManager().getEmail()
                .equals(manager.getEmail())) {
            log.error("Task does not belong to manager: {}", managerEmail);
            throw new AccessDeniedException(AppConstants.ACCESS_DENIED);
        }

        // Soft delete
        task.setIsDeleted(true);
        taskRepository.save(task);

        log.info("Task soft deleted successfully: {}", id);
    }


    // GET TODAY'S TASKS
    @Override
    public PageResponse<TaskResponse> getTodayTasks(
            String managerEmail,
            int page, int size,
            String sortBy, String sortDir) {

        log.info("Manager {} fetching today's tasks", managerEmail);

        getActiveUser(managerEmail);

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);

        Page<Task> tasks = taskRepository
                .findByCreatedByManager_EmailAndDueDateAndIsDeletedFalse(
                        managerEmail, LocalDate.now(), pageable
                );

        log.info("Today's tasks found: {}", tasks.getTotalElements());

        return PageResponse.of(tasks.map(taskMapper::toResponse));
    }


    // GET TASK STATS
    @Override
    public TaskStatsResponse getTaskStats(String managerEmail) {
        log.info("Manager {} fetching task stats", managerEmail);

        getActiveUser(managerEmail);

        long total = taskRepository
                .countByCreatedByManager_EmailAndIsDeletedFalse(managerEmail);

        long todo = taskRepository
                .countByCreatedByManager_EmailAndStatusAndIsDeletedFalse(
                        managerEmail, Status.TODO
                );

        long inProgress = taskRepository
                .countByCreatedByManager_EmailAndStatusAndIsDeletedFalse(
                        managerEmail, Status.IN_PROGRESS
                );

        long done = taskRepository
                .countByCreatedByManager_EmailAndStatusAndIsDeletedFalse(
                        managerEmail, Status.DONE
                );

        long overdue = taskRepository.countOverdueTasks(
                managerEmail, LocalDate.now(), Status.DONE
        );

        log.info("Stats — total:{} todo:{} inProgress:{} done:{} overdue:{}",
                total, todo, inProgress, done, overdue);

        return new TaskStatsResponse(total, todo, inProgress, done, overdue);
    }

    // GET MY TASKS (EMPLOYEE)
    @Override
    public PageResponse<TaskResponse> getMyTasks(
            String employeeEmail, Status status,
            int page, int size,
            String sortBy, String sortDir) {

        log.info("Employee {} fetching tasks", employeeEmail);

        getActiveUser(employeeEmail);

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);

        Page<Task> tasks;

        if (status != null) {
            tasks = taskRepository
                    .findByAssignedTo_EmailAndStatusAndIsDeletedFalse(
                            employeeEmail, status, pageable
                    );
        } else {
            tasks = taskRepository
                    .findByAssignedTo_EmailAndIsDeletedFalse(
                            employeeEmail, pageable
                    );
        }

        log.info("Total tasks found: {}", tasks.getTotalElements());

        return PageResponse.of(tasks.map(taskMapper::toResponse));
    }


    // GET MY TODAY'S TASKS (EMPLOYEE)
    @Override
    public PageResponse<TaskResponse> getMyTodayTasks(
            String employeeEmail,
            int page, int size,
            String sortBy, String sortDir) {

        log.info("Employee {} fetching today's tasks", employeeEmail);

        getActiveUser(employeeEmail);

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);

        Page<Task> tasks = taskRepository
                .findByAssignedTo_EmailAndDueDateAndIsDeletedFalse(
                        employeeEmail, LocalDate.now(), pageable
                );

        log.info("Today's tasks found: {}", tasks.getTotalElements());

        return PageResponse.of(tasks.map(taskMapper::toResponse));
    }


    // UPDATE TASK STATUS (EMPLOYEE)
    @Override
    public TaskResponse updateTaskStatus(
            UUID id,
            StatusUpdateRequest request,
            String employeeEmail) {

        log.info("Employee {} updating task status: {}", employeeEmail, id);

        getActiveUser(employeeEmail);

        // Find task
        Task task = taskRepository.findById(id)
                .filter(t -> !t.getIsDeleted())
                .orElseThrow(() -> {
                    log.error("Task not found: {}", id);
                    return new TaskNotFoundException(
                            AppConstants.TASK_NOT_FOUND + id
                    );
                });

        // Check task assigned to this employee
        if (!task.getAssignedTo().getEmail().equals(employeeEmail)) {
            log.error("Task not assigned to employee: {}", employeeEmail);
            throw new AccessDeniedException(AppConstants.ACCESS_DENIED);
        }

        // Update status
        task.setStatus(request.status());
        Task updated = taskRepository.save(task);

        log.info("Task status updated to {} for task: {}",
                request.status(), id);

        return taskMapper.toResponse(updated);
    }

}
