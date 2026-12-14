package com.campusplacement.controller;

import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.service.AuthenticationService;
import com.campusplacement.utility.InputHelper;
import com.campusplacement.validation.AccountValidator;

public class AuthenticationController {

    private final AuthenticationService authenticationService =
            new AuthenticationService();

    public User login() throws ProjectException {

        System.out.println("\n========== LOGIN ==========");

        String email = InputHelper.readString("Enter email: ");
        String password = InputHelper.readString("Enter password: ");

        User user = authenticationService.login(email, password);

        System.out.println("\nLogin successful.");
        System.out.println("Welcome, " + user.getName() + "!");

        return user;
    }

    public void registerStudent() throws ProjectException {

        System.out.println("\n========== STUDENT REGISTRATION ==========");

        Student student = new Student();

        readCommonDetails(student);

        student.setBranch(InputHelper.selectOption(
                "Select your branch:",
                AccountValidator.getBranches()));

        student.setSemester(InputHelper.readInt(
                "Enter semester: ", 1, 12));

        student.setCgpa(InputHelper.readDouble(
                "Enter CGPA: ", 0.0, 10.0));

        if (!InputHelper.readConfirmation("Confirm registration")) {
            System.out.println("Registration cancelled.");
            return;
        }

        int studentId = authenticationService.registerStudent(student);

        System.out.println("\nStudent registration successful.");
        System.out.println("Student ID: " + studentId);
        System.out.println("You can now log in.");
    }

    public void registerRecruiter() throws ProjectException {

        System.out.println("\n========== RECRUITER REGISTRATION ==========");

        Recruiter recruiter = new Recruiter();

        readCommonDetails(recruiter);

        recruiter.setDesignation(InputHelper.readString(
                "Enter designation: "));

        // Company association is completed after registration.
        recruiter.setCompanyId(null);

        if (!InputHelper.readConfirmation("Confirm registration")) {
            System.out.println("Registration cancelled.");
            return;
        }

        int recruiterId =
                authenticationService.registerRecruiter(recruiter);

        System.out.println("\nRecruiter registration successful.");
        System.out.println("Recruiter ID: " + recruiterId);
        System.out.println("Approval Status: PENDING");
        System.out.println(
                "Log in to register or join a company.");
        System.out.println(
                "Administrator approval is required for recruitment operations.");
    }

    // Called only through the controlled administrator setup.
    // This method must not appear in the public registration menu.

    public void createFirstAdmin() throws ProjectException {

        if (authenticationService.hasAdmin()) {
            throw new ProjectException(
                    "An administrator account already exists.");
        }

        System.out.println("\n========== INITIAL ADMIN SETUP ==========");

        Admin admin = new Admin();

        readCommonDetails(admin);

        if (!InputHelper.readConfirmation(
                "Confirm administrator creation")) {

            System.out.println("Administrator creation cancelled.");
            return;
        }

        int adminId = AuthenticationService.createFirstAdmin(admin);

        System.out.println("\nAdministrator created successfully.");
        System.out.println("Admin ID: " + adminId);
    }

    public void createAdmin(int loggedInAdminId)
            throws ProjectException {

        System.out.println("\n========== CREATE ADMINISTRATOR ==========");

        Admin admin = new Admin();

        readCommonDetails(admin);

        if (!InputHelper.readConfirmation(
                "Confirm administrator creation")) {

            System.out.println("Administrator creation cancelled.");
            return;
        }

        int adminId = authenticationService.createAdmin(
                loggedInAdminId, admin);

        System.out.println("\nAdministrator created successfully.");
        System.out.println("Admin ID: " + adminId);
    }

    public void changePassword(int loggedInUserId)
            throws ProjectException {

        System.out.println("\n========== CHANGE PASSWORD ==========");

        String oldPassword = InputHelper.readString(
                "Enter current password: ");

        displayPasswordRequirements();

        String newPassword = InputHelper.readString(
                "Enter new password: ");

        String confirmPassword = InputHelper.readString(
                "Confirm new password: ");

        authenticationService.changePassword(
                loggedInUserId,
                oldPassword,
                newPassword,
                confirmPassword);

        System.out.println("\nPassword changed successfully.");
    }

    private void readCommonDetails(User user)
            throws ValidationException {

        user.setName(InputHelper.readString(
                "Enter full name: "));

        user.setEmail(InputHelper.readString(
                "Enter email: "));

        user.setContact(InputHelper.readString(
                "Enter contact number: "));

        displayPasswordRequirements();

        String password = InputHelper.readString(
                "Enter password: ");

        String confirmPassword = InputHelper.readString(
                "Confirm password: ");

        if (!password.equals(confirmPassword)) {
            throw new ValidationException(
                    "Passwords do not match.");
        }

        user.setPassword(password);
    }

    private void displayPasswordRequirements() {

        System.out.println("\nPassword requirements:");
        System.out.println("1. Between 8 and 64 characters.");
        System.out.println("2. At least one uppercase letter.");
        System.out.println("3. At least one lowercase letter.");
        System.out.println("4. At least one digit.");
        System.out.println("5. At least one special character.");
        System.out.println("6. No whitespace.");
    }
}