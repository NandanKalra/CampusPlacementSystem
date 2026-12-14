package com.campusplacement.repository;

import com.campusplacement.model.Recruiter;
import com.campusplacement.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecruiterRepository {

    private final UserRepository userRepository = new UserRepository();

    public boolean insert(Connection connection, Recruiter recruiter)
            throws SQLException {

        String sql = "INSERT INTO recruiters "
                + "(recruiter_id, designation, company_id, approval_status) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recruiter.getUserId());
            statement.setString(2, recruiter.getDesignation());

            if (recruiter.getCompanyId() == null) {
                statement.setNull(3, Types.INTEGER);
            } else {
                statement.setInt(3, recruiter.getCompanyId());
            }

            statement.setString(4, recruiter.getApprovalStatus());

            return statement.executeUpdate() > 0;
        }
    }

    public Optional<Recruiter> findById(Connection connection,
                                        int recruiterId)
            throws SQLException {

        Optional<User> user =
                userRepository.findById(connection, recruiterId);

        if (user.isPresent() && user.get() instanceof Recruiter) {
            return Optional.of((Recruiter) user.get());
        }

        return Optional.empty();
    }

    public List<Recruiter> findAll(Connection connection)
            throws SQLException {

        List<Recruiter> recruiters = new ArrayList<>();

        List<User> users = userRepository.findAllByRole(
                connection, User.ROLE_RECRUITER);

        for (User user : users) {
            if (user instanceof Recruiter) {
                recruiters.add((Recruiter) user);
            }
        }

        return recruiters;
    }

    public List<Recruiter> findByCompanyId(Connection connection,
                                           int companyId)
            throws SQLException {

        List<Recruiter> recruiters = new ArrayList<>();

        for (Recruiter recruiter : findAll(connection)) {

            if (recruiter.getCompanyId() != null
                    && recruiter.getCompanyId() == companyId) {

                recruiters.add(recruiter);
            }
        }

        return recruiters;
    }

    public List<Recruiter> findByApprovalStatus(Connection connection,
                                                String approvalStatus)
            throws SQLException {

        List<Recruiter> recruiters = new ArrayList<>();

        for (Recruiter recruiter : findAll(connection)) {

            if (approvalStatus.equals(recruiter.getApprovalStatus())) {
                recruiters.add(recruiter);
            }
        }

        return recruiters;
    }

    public boolean update(Connection connection, Recruiter recruiter)
            throws SQLException {

        String sql = "UPDATE recruiters SET designation = ? "
                + "WHERE recruiter_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, recruiter.getDesignation());
            statement.setInt(2, recruiter.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateCompany(Connection connection,
                                 int recruiterId,
                                 Integer companyId)
            throws SQLException {

        String sql = "UPDATE recruiters "
                + "SET company_id = ?, approval_status = 'PENDING' "
                + "WHERE recruiter_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (companyId == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, companyId);
            }

            statement.setInt(2, recruiterId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateApprovalStatus(Connection connection,
                                        int recruiterId,
                                        String approvalStatus)
            throws SQLException {

        String sql = "UPDATE recruiters SET approval_status = ? "
                + "WHERE recruiter_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);
            statement.setInt(2, recruiterId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsById(Connection connection, int recruiterId)
            throws SQLException {

        String sql = "SELECT 1 FROM recruiters WHERE recruiter_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recruiterId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public int count(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM recruiters";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    public int countByApprovalStatus(Connection connection,
                                     String approvalStatus)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM recruiters "
                + "WHERE approval_status = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }
}