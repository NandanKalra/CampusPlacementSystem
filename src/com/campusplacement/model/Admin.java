package com.campusplacement.model;

import java.time.LocalDateTime;

public class Admin extends User {

    public Admin() {
        super();
    }

    public Admin(int userId, String name, String email,
                 String password, String contact,
                 String accountStatus,
                 LocalDateTime createdAt,
                 LocalDateTime updatedAt) {

        super(userId, name, email, password, contact,
              accountStatus, createdAt, updatedAt);
    }

    @Override
    public String getRole() {
        return ROLE_ADMIN;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}