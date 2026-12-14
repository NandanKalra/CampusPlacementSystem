package com.campusplacement.main;

import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.model.User;

public class SessionManager {

    private User currentUser;

    public SessionManager() {
        this.currentUser = null;
    }

    public void login(User user) throws ProjectException {

        if (user == null) {
            throw new ProjectException(
                    "Invalid user session.");
        }

        if (isLoggedIn()) {
            throw new ProjectException(
                    "A user is already logged in.");
        }

        if (!user.isActive()) {
            throw new ProjectException(
                    "Suspended accounts cannot log in.");
        }

        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() throws ProjectException {

        if (!isLoggedIn()) {
            throw new ProjectException(
                    "No active user session.");
        }

        return currentUser;
    }

    public int getCurrentUserId() throws ProjectException {
        return getCurrentUser().getUserId();
    }

    public String getCurrentUserName() throws ProjectException {
        return getCurrentUser().getName();
    }

    public String getCurrentUserRole() throws ProjectException {
        return getCurrentUser().getRole();
    }

    public boolean isStudent() {
        return isLoggedIn()
                && User.ROLE_STUDENT.equals(currentUser.getRole());
    }

    public boolean isRecruiter() {
        return isLoggedIn()
                && User.ROLE_RECRUITER.equals(currentUser.getRole());
    }

    public boolean isAdmin() {
        return isLoggedIn()
                && User.ROLE_ADMIN.equals(currentUser.getRole());
    }

    public void requireRole(String requiredRole)
            throws ProjectException {

        if (!isLoggedIn()) {
            throw new ProjectException(
                    "Please log in first.");
        }

        if (!currentUser.getRole().equals(requiredRole)) {
            throw new ProjectException(
                    "Unauthorized access.");
        }
    }
}