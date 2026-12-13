package com.campusplacement.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/campus_placement_system_v2";

    private static final String USERNAME = "root";

    // Replace with your local MySQL password.
    // Do not commit real credentials to GitHub.
    private static final String PASSWORD = "dbms";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL, USERNAME, PASSWORD
        );
    }

    public static boolean testConnection() throws SQLException {

        try (Connection connection = getConnection()) {
            return connection.isValid(5);
        }
    }
}