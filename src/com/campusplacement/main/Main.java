package com.campusplacement.main;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.utility.InputHelper;

import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try {

            System.out.println("Connecting to database...");

            if (!DatabaseConnection.testConnection()) {

                System.out.println("Database connection failed.");
                return;
            }

            System.out.println("Database connected successfully.");

            AppController appController = new AppController();

            // Initial administrator setup must be explicitly requested.
            // Run Main with the argument --setup-admin.

            if (args.length == 1
                    && args[0].equals("--setup-admin")) {

                appController.setupFirstAdmin();
                return;
            }

            if (args.length > 0) {

                System.out.println("Invalid command-line argument.");
                return;
            }

            appController.run();

        } catch (SQLException e) {

            System.out.println("\nDatabase Error: " + e.getMessage());

            System.out.println("Please verify:");
            System.out.println("1. MySQL server is running.");
            System.out.println("2. Database schema has been executed.");
            System.out.println("3. Database credentials are correct.");
            System.out.println("4. MySQL JDBC driver is available.");

        } catch (ProjectException e) {

            System.out.println("\nApplication Error: " + e.getMessage());

        } catch (Exception e) {

            System.out.println("\nUnexpected Error: " + e.getMessage());

        } finally {

            InputHelper.close();

            System.out.println("\nApplication terminated.");
        }
    }
}