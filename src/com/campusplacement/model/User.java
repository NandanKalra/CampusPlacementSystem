package com.campusplacement.model;

import java.time.LocalDateTime;

public abstract class User {

    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_RECRUITER = "RECRUITER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_SUSPENDED = "SUSPENDED";

    private int userId;
    private String name;
    private String email;
    private String password;
    private String contact;
    private String accountStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected User() {
        this.accountStatus = STATUS_ACTIVE;
    }

    protected User(int userId, String name, String email,
                   String password, String contact,
                   String accountStatus,
                   LocalDateTime createdAt,
                   LocalDateTime updatedAt) {

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.contact = contact;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public abstract String getRole();

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return STATUS_ACTIVE.equals(accountStatus);
    }

    @Override
    public String toString() {
        return "User ID: " + userId
                + "\nName: " + name
                + "\nEmail: " + email
                + "\nContact: " + contact
                + "\nRole: " + getRole()
                + "\nAccount Status: " + accountStatus;
    }
}