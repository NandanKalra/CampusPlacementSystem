package com.campusplacement.main;

import com.campusplacement.controller.AuthenticationController;
import com.campusplacement.controller.StudentController;
import com.campusplacement.controller.RecruiterController;
import com.campusplacement.controller.AdminController;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.model.User;
import com.campusplacement.utility.InputHelper;

public class AppController {

    private final SessionManager sessionManager =
            new SessionManager();

    private final AuthenticationController authenticationController =
            new AuthenticationController();

    private final StudentController studentController =
            new StudentController();

    private final RecruiterController recruiterController =
            new RecruiterController();

    private final AdminController adminController =
            new AdminController();

    public void run() {

        System.out.println("========================================");
        System.out.println("   CAMPUS PLACEMENT MANAGEMENT SYSTEM");
        System.out.println("              VERSION 2.0");
        System.out.println("========================================");

        while (true) {

            displayMainMenu();

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 3);

            try {

                switch (choice) {

                    case 1:
                        login();
                        break;

                    case 2:
                        authenticationController.registerStudent();
                        break;

                    case 3:
                        authenticationController.registerRecruiter();
                        break;

                    case 0:
                        sessionManager.logout();

                        System.out.println(
                                "\nThank you for using Campus Placement Management System.");

                        return;
                }

            } catch (ProjectException e) {

                System.out.println(
                        "\nError: " + e.getMessage());
            }
        }
    }

    private void displayMainMenu() {

        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Login");
        System.out.println("2. Student Registration");
        System.out.println("3. Recruiter Registration");
        System.out.println("0. Exit");
    }

    private void login() throws ProjectException {

        User user = authenticationController.login();

        sessionManager.login(user);

        try {

            openDashboard();

        } finally {

            sessionManager.logout();

            System.out.println("\nLogged out successfully.");
        }
    }

    private void openDashboard() throws ProjectException {

        int userId = sessionManager.getCurrentUserId();

        String role = sessionManager.getCurrentUserRole();

        switch (role) {

            case User.ROLE_STUDENT:

                studentController.showMenu(userId);
                break;

            case User.ROLE_RECRUITER:

                recruiterController.showMenu(userId);
                break;

            case User.ROLE_ADMIN:

                adminController.showMenu(userId);
                break;

            default:

                throw new ProjectException(
                        "Invalid user role.");
        }
    }

    // Invoked separately by Main during controlled initial setup.
    // Administrator creation is not available in the public menu.

    public void setupFirstAdmin() throws ProjectException {

        authenticationController.createFirstAdmin();
    }
}