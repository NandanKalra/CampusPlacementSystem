package com.campusplacement.repository;

import com.campusplacement.model.User;
import com.campusplacement.model.Student;
import com.campusplacement.model.Recruiter;
import com.campusplacement.model.Admin;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {

    private static final String SELECT_USERS =
            "SELECT u.*, s.branch, s.semester, s.cgpa, "
            + "r.designation, r.company_id, r.approval_status "
            + "FROM users u "
            + "LEFT JOIN students s ON u.user_id = s.student_id "
            + "LEFT JOIN recruiters r ON u.user_id = r.recruiter_id ";

    public int insert(Connection connection, User user)
            throws SQLException {

        String sql = "INSERT INTO users "
                + "(name, email, password, contact, role, account_status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getContact());
            statement.setString(5, user.getRole());
            statement.setString(6, user.getAccountStatus());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to create user.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException("Unable to retrieve generated user ID.");
        }
    }

    public Optional<User> findById(Connection connection, int userId)
            throws SQLException {

        String sql = SELECT_USERS + "WHERE u.user_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<User> findByEmail(Connection connection, String email)
            throws SQLException {

        String sql = SELECT_USERS + "WHERE u.email = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<User> findAll(Connection connection)
            throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = SELECT_USERS + "ORDER BY u.user_id";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }

        return users;
    }

    public List<User> findAllByRole(Connection connection, String role)
            throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = SELECT_USERS
                + "WHERE u.role = ? ORDER BY u.user_id";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, role);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
            }
        }

        return users;
    }

    public boolean existsByEmail(Connection connection, String email)
            throws SQLException {

        String sql = "SELECT 1 FROM users WHERE email = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean existsByEmailExcludingUser(
            Connection connection, String email, int userId)
            throws SQLException {

        String sql = "SELECT 1 FROM users "
                + "WHERE email = ? AND user_id <> ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setInt(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean updateProfile(Connection connection, User user)
            throws SQLException {

        String sql = "UPDATE users "
                + "SET name = ?, email = ?, contact = ? "
                + "WHERE user_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getContact());
            statement.setInt(4, user.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(Connection connection,
                                  int userId, String password)
            throws SQLException {

        String sql = "UPDATE users SET password = ? "
                + "WHERE user_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, password);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateAccountStatus(Connection connection,
                                       int userId, String status)
            throws SQLException {

        String sql = "UPDATE users SET account_status = ? "
                + "WHERE user_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public int countByRole(Connection connection, String role)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, role);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    public int countByRoleAndStatus(Connection connection,
                                    String role, String status)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM users "
                + "WHERE role = ? AND account_status = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, role);
            statement.setString(2, status);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    private User mapUser(ResultSet resultSet)
            throws SQLException {

        int userId = resultSet.getInt("user_id");

        String name = resultSet.getString("name");
        String email = resultSet.getString("email");
        String password = resultSet.getString("password");
        String contact = resultSet.getString("contact");
        String role = resultSet.getString("role");
        String accountStatus = resultSet.getString("account_status");

        Timestamp createdTimestamp = resultSet.getTimestamp("created_at");
        Timestamp updatedTimestamp = resultSet.getTimestamp("updated_at");

        LocalDateTime createdAt = createdTimestamp == null
                ? null : createdTimestamp.toLocalDateTime();

        LocalDateTime updatedAt = updatedTimestamp == null
                ? null : updatedTimestamp.toLocalDateTime();

        switch (role) {

            case User.ROLE_STUDENT:

                return new Student(
                        userId,
                        name,
                        email,
                        password,
                        contact,
                        accountStatus,
                        createdAt,
                        updatedAt,
                        resultSet.getString("branch"),
                        resultSet.getInt("semester"),
                        resultSet.getDouble("cgpa")
                );

            case User.ROLE_RECRUITER:

                Integer companyId = resultSet.getInt("company_id");

                if (resultSet.wasNull()) {
                    companyId = null;
                }

                return new Recruiter(
                        userId,
                        name,
                        email,
                        password,
                        contact,
                        accountStatus,
                        createdAt,
                        updatedAt,
                        resultSet.getString("designation"),
                        companyId,
                        resultSet.getString("approval_status")
                );

            case User.ROLE_ADMIN:

                return new Admin(
                        userId,
                        name,
                        email,
                        password,
                        contact,
                        accountStatus,
                        createdAt,
                        updatedAt
                );

            default:
                throw new SQLException("Invalid user role: " + role);
        }
    }
}