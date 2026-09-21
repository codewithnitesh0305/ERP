package com.springboot.Service.Authentication;

import com.springboot.Dto.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUserService {
    private CurrentUserService() {
        // Prevent object creation
    }
    public static CurrentUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new RuntimeException("User is not authenticated");
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CurrentUser)) {
            throw new RuntimeException("Invalid authenticated user");
        }
        return (CurrentUser) principal;
    }
    public static Long getUserId() {
        return getCurrentUser().getUserId();
    }
    public static Long getEmployeeId() {
        return getCurrentUser().getEmployeeId();
    }
    public static Long getOrganizationId() {
        return getCurrentUser().getOrganizationId();
    }
    public static Long getBranchId() {
        return getCurrentUser().getBranchId();
    }
    public static Long getUserTypeId() {
        return getCurrentUser().getUserTypeId();
    }

    public static String getEmailId() {
        return getCurrentUser().getEmailId();
    }
}