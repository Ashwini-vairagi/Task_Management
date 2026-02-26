package com.intelliaTech.taskManagement.constants;

public final class AppConstants {

    // Private constructor — prevent instantiation
    private AppConstants() {}


    // API BASE URLS
    public static final String API_BASE = "/api/v1";
    public static final String AUTH_BASE = API_BASE + "/auth";
    public static final String TASK_BASE = API_BASE + "/tasks";
    public static final String DEPARTMENT_BASE = API_BASE + "/departments";
    public static final String ADMIN_BASE = API_BASE + "/admin";
    public static final String USER_BASE = API_BASE + "/users";

    // AUTH URLS
    public static final String REGISTER_EMPLOYEE = "/register-employee";
    public static final String CHANGE_PASSWORD = "/change-password";

    // ADMIN URLS
    public static final String CREATE_MANAGER = "/create-manager";

    // TASK URLS
    public static final String GET_MY_TASKS = "/my-tasks";
    public static final String GET_TASK_STATS = "/stats";
    public static final String GET_OVERDUE_TASKS = "/overdue";
    public static final String UPDATE_TASK_STATUS = "/{id}/status";
    public static final String TASK_BY_ID = "/{id}";


    // DEPARTMENT URLS
    public static final String DEPARTMENT_BY_ID = "/{id}";

    // USER URLS
    public static final String GET_DEPARTMENT_EMPLOYEES = "/my-department";


    // SUCCESS MESSAGES
    public static final String DEPARTMENT_CREATED = "Department created successfully";
    public static final String DEPARTMENT_DELETED = "Department deleted successfully";
    public static final String MANAGER_CREATED = "Manager created successfully";
    public static final String EMPLOYEE_REGISTERED = "Employee registered successfully";
    public static final String TASK_CREATED = "Task created successfully";
    public static final String TASK_UPDATED = "Task updated successfully";
    public static final String TASK_DELETED = "Task deleted successfully";
    public static final String STATUS_UPDATED = "Task status updated successfully";
    public static final String PASSWORD_CHANGED = "Password changed successfully";


    // ERROR MESSAGES
    public static final String TASK_NOT_FOUND = "Task not found with id: ";
    public static final String USER_NOT_FOUND = "User not found with id: ";
    public static final String DEPARTMENT_NOT_FOUND = "Department not found with name: ";
    public static final String EMAIL_ALREADY_EXISTS = "Email already registered: ";
    public static final String MANAGER_ALREADY_EXISTS="Manager already registered: ";
    public static final String ACCESS_DENIED = "You do not have access to this resource";
    public static final String DIFFERENT_DEPARTMENT = "Cannot assign task to employee of different department";
    public static final String NOT_AN_EMPLOYEE = "Assigned user is not an employee";
    public static final String INVALID_STATUS = "Invalid status transition";
    public static final String WRONG_PASSWORD = "Old password is incorrect";
    public static final String DEPARTMENT_ALREADY_EXISTS = "Department already Exist: ";


    // PAGINATION DEFAULT
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 10;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIR = "desc";

}

