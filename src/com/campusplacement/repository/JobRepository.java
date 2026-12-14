package com.campusplacement.repository;

import com.campusplacement.model.Job;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JobRepository {

    public int insert(Connection connection, Job job)
            throws SQLException {

        String sql = "INSERT INTO jobs "
                + "(company_id, recruiter_id, job_title, job_description, "
                + "location, employment_type, required_skills, "
                + "minimum_cgpa, minimum_semester, maximum_semester, "
                + "vacancies, minimum_salary, maximum_salary, "
                + "application_deadline, approval_status, job_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, job.getCompanyId());
            statement.setInt(2, job.getRecruiterId());
            statement.setString(3, job.getJobTitle());
            statement.setString(4, job.getJobDescription());
            statement.setString(5, job.getLocation());
            statement.setString(6, job.getEmploymentType());
            statement.setString(7, job.getRequiredSkills());
            statement.setDouble(8, job.getMinimumCgpa());
            statement.setInt(9, job.getMinimumSemester());
            statement.setInt(10, job.getMaximumSemester());
            statement.setInt(11, job.getVacancies());
            statement.setDouble(12, job.getMinimumSalary());
            statement.setDouble(13, job.getMaximumSalary());
            statement.setDate(14, Date.valueOf(job.getApplicationDeadline()));
            statement.setString(15, job.getApprovalStatus());
            statement.setString(16, job.getJobStatus());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to create job.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException("Unable to retrieve generated job ID.");
        }
    }

    public Optional<Job> findById(Connection connection, int jobId)
            throws SQLException {

        String sql = "SELECT * FROM jobs WHERE job_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapJob(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Job> findByIdForUpdate(Connection connection, int jobId)
            throws SQLException {

        String sql = "SELECT * FROM jobs WHERE job_id = ? FOR UPDATE";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapJob(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Job> findAll(Connection connection)
            throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs ORDER BY created_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                jobs.add(mapJob(resultSet));
            }
        }

        return jobs;
    }

    public List<Job> findByRecruiterId(Connection connection,
                                       int recruiterId)
            throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs WHERE recruiter_id = ? "
                + "ORDER BY created_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, recruiterId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    jobs.add(mapJob(resultSet));
                }
            }
        }

        return jobs;
    }

    public List<Job> findByCompanyId(Connection connection,
                                     int companyId)
            throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs WHERE company_id = ? "
                + "ORDER BY created_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, companyId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    jobs.add(mapJob(resultSet));
                }
            }
        }

        return jobs;
    }

    public List<Job> findByApprovalStatus(Connection connection,
                                          String approvalStatus)
            throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs WHERE approval_status = ? "
                + "ORDER BY created_at DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    jobs.add(mapJob(resultSet));
                }
            }
        }

        return jobs;
    }

    public List<Job> findAvailableJobs(Connection connection)
            throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT j.* FROM jobs j "
                + "JOIN companies c ON j.company_id = c.company_id "
                + "JOIN recruiters r ON j.recruiter_id = r.recruiter_id "
                + "JOIN users u ON r.recruiter_id = u.user_id "
                + "WHERE j.approval_status = 'APPROVED' "
                + "AND j.job_status = 'OPEN' "
                + "AND j.application_deadline >= CURRENT_DATE "
                + "AND j.vacancies > (SELECT COUNT(*) FROM applications a "
                + "WHERE a.job_id = j.job_id "
                + "AND a.application_status = 'SELECTED') "
                + "AND c.approval_status = 'APPROVED' "
                + "AND r.approval_status = 'APPROVED' "
                + "AND r.company_id = j.company_id "
                + "AND u.account_status = 'ACTIVE' "
                + "ORDER BY j.application_deadline";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                jobs.add(mapJob(resultSet));
            }
        }

        return jobs;
    }

    public boolean update(Connection connection, Job job)
            throws SQLException {

        String sql = "UPDATE jobs SET "
                + "job_title = ?, job_description = ?, "
                + "location = ?, employment_type = ?, "
                + "required_skills = ?, minimum_cgpa = ?, "
                + "minimum_semester = ?, maximum_semester = ?, "
                + "vacancies = ?, minimum_salary = ?, "
                + "maximum_salary = ?, application_deadline = ?, "
                + "approval_status = 'PENDING' "
                + "WHERE job_id = ? AND recruiter_id = ? "
                + "AND company_id = ? AND job_status = 'OPEN'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, job.getJobTitle());
            statement.setString(2, job.getJobDescription());
            statement.setString(3, job.getLocation());
            statement.setString(4, job.getEmploymentType());
            statement.setString(5, job.getRequiredSkills());
            statement.setDouble(6, job.getMinimumCgpa());
            statement.setInt(7, job.getMinimumSemester());
            statement.setInt(8, job.getMaximumSemester());
            statement.setInt(9, job.getVacancies());
            statement.setDouble(10, job.getMinimumSalary());
            statement.setDouble(11, job.getMaximumSalary());
            statement.setDate(12, Date.valueOf(job.getApplicationDeadline()));
            statement.setInt(13, job.getJobId());
            statement.setInt(14, job.getRecruiterId());
            statement.setInt(15, job.getCompanyId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateApprovalStatus(Connection connection,
                                        int jobId,
                                        String approvalStatus)
            throws SQLException {

        String sql = "UPDATE jobs SET approval_status = ? "
                + "WHERE job_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, approvalStatus);
            statement.setInt(2, jobId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateJobStatus(Connection connection,
                                   int jobId, String jobStatus)
            throws SQLException {

        String sql = "UPDATE jobs SET job_status = ? WHERE job_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, jobStatus);
            statement.setInt(2, jobId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsById(Connection connection, int jobId)
            throws SQLException {

        String sql = "SELECT 1 FROM jobs WHERE job_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, jobId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public int count(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM jobs";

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

        String sql = "SELECT COUNT(*) FROM jobs WHERE approval_status = ?";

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

    public int countByJobStatus(Connection connection, String jobStatus)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM jobs WHERE job_status = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, jobStatus);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    private Job mapJob(ResultSet resultSet)
            throws SQLException {

        Date deadline = resultSet.getDate("application_deadline");

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");

        return new Job(
                resultSet.getInt("job_id"),
                resultSet.getInt("company_id"),
                resultSet.getInt("recruiter_id"),
                resultSet.getString("job_title"),
                resultSet.getString("job_description"),
                resultSet.getString("location"),
                resultSet.getString("employment_type"),
                resultSet.getString("required_skills"),
                resultSet.getDouble("minimum_cgpa"),
                resultSet.getInt("minimum_semester"),
                resultSet.getInt("maximum_semester"),
                resultSet.getInt("vacancies"),
                resultSet.getDouble("minimum_salary"),
                resultSet.getDouble("maximum_salary"),
                deadline == null ? null : deadline.toLocalDate(),
                resultSet.getString("approval_status"),
                resultSet.getString("job_status"),
                createdAt == null ? null : createdAt.toLocalDateTime(),
                updatedAt == null ? null : updatedAt.toLocalDateTime()
        );
    }
}