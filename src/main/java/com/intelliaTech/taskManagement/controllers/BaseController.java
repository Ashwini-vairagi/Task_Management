package com.intelliaTech.taskManagement.controllers;

import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {

    // Get logged in user email
    protected String getCurrentUserEmail() {
        return SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
    }

}
