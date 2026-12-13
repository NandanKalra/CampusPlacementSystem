package com.campusplacement.repository;

import com.campusplacement.model.Application;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApplicationRepository {

    public int insert(Connection connection, Application application)
            throws SQLException {

        String sql = "INSERT INTO applications "
                + "(student_id, job_id, resume_snapshot, "
                + "cover_letter, application_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, application.getStudentId());
            statement.setInt(2, application.getJobId());
            statement.setString(3, application.getResumeSnapshot());
            statement.setString(4, application.getCoverLetter());
            statement.setString(5, application.getApplicationStatus());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to submit application.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException(
                    "Unable to retrieve generated application ID.");
        }
    }

    public Optional<Application> findById(Connection connection,
                                          int applicationId)
            throws SQLException {

        String sql = "SELECT * FROM applications "
                + "WHERE application_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapApplication(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Application> findByIdForUpdate(
            Connection connection, int applicationId)
            throws SQLException {

        String sql = "SELECT * FROM applications "
                + "WHERE application_id = ? FOR UPDATE";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapApplication(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Application> findAll(Connection connection)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql = "SELECT * FROM applications "
                + "ORDER BY applied_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                applications.add(mapApplication(resultSet));
            }
        }

        return applications;
    }

    public List<Application> findByStudentId(Connection connection,
                                             int studentId)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql = "SELECT * FROM applications "
                + "WHERE student_id = ? ORDER BY applied_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public List<Application> findByJobId(Connection connection,
                                         int jobId)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql = "SELECT * FROM applications "
                + "WHERE job_id = ? ORDER BY applied_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public List<Application> findByRecruiterId(Connection connection,
                                               int recruiterId)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql = "SELECT a.* FROM applications a "
                + "JOIN jobs j ON a.job_id = j.job_id "
                + "WHERE j.recruiter_id = ? "
                + "ORDER BY a.applied_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recruiterId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public List<Application> findByRecruiterIdAndJobId(
            Connection connection, int recruiterId, int jobId)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql = "SELECT a.* FROM applications a "
                + "JOIN jobs j ON a.job_id = j.job_id "
                + "WHERE j.recruiter_id = ? AND j.job_id = ? "
                + "ORDER BY a.applied_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recruiterId);
            statement.setInt(2, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public List<Application> findByStatus(Connection connection,
                                          String applicationStatus)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql = "SELECT * FROM applications "
                + "WHERE application_status = ? "
                + "ORDER BY applied_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, applicationStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    applications.add(mapApplication(resultSet));
                }
            }
        }

        return applications;
    }

    public boolean existsByStudentIdAndJobId(
            Connection connection, int studentId, int jobId)
            throws SQLException {

        String sql = "SELECT 1 FROM applications "
                + "WHERE student_id = ? AND job_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean updateStatus(Connection connection,
                                int applicationId,
                                String currentStatus,
                                String newStatus)
            throws SQLException {

        String sql = "UPDATE applications "
                + "SET application_status = ? "
                + "WHERE application_id = ? "
                + "AND application_status = ? "
                + "AND application_status NOT IN ('SELECTED', 'REJECTED')";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setInt(2, applicationId);
            statement.setString(3, currentStatus);

            return statement.executeUpdate() > 0;
        }
    }

    public int count(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM applications";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    public int countByStatus(Connection connection,
                             String applicationStatus)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM applications "
                + "WHERE application_status = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, applicationStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    public int countByJobId(Connection connection, int jobId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM applications "
                + "WHERE job_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    public int countSelectedByJobId(Connection connection, int jobId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM applications "
                + "WHERE job_id = ? "
                + "AND application_status = 'SELECTED'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    public int countPlacedStudents(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(DISTINCT student_id) "
                + "FROM applications "
                + "WHERE application_status = 'SELECTED'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    private Application mapApplication(ResultSet resultSet)
            throws SQLException {

        Timestamp appliedAt = resultSet.getTimestamp("applied_at");
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");

        return new Application(
                resultSet.getInt("application_id"),
                resultSet.getInt("student_id"),
                resultSet.getInt("job_id"),
                resultSet.getString("resume_snapshot"),
                resultSet.getString("cover_letter"),
                resultSet.getString("application_status"),
                appliedAt == null ? null : appliedAt.toLocalDateTime(),
                updatedAt == null ? null : updatedAt.toLocalDateTime()
        );
    }
}
