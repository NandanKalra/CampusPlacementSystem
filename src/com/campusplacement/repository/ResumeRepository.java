package com.campusplacement.repository;

import com.campusplacement.model.Resume;

import java.sql.*;
import java.util.Optional;

public class ResumeRepository {

    public int insert(Connection connection, Resume resume)
            throws SQLException {

        String sql = "INSERT INTO resumes "
                + "(student_id, resume_title, professional_summary, "
                + "linkedin_url, github_url, achievements, "
                + "additional_education, certifications, experience) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, resume.getStudentId());
            statement.setString(2, resume.getResumeTitle());
            statement.setString(3, resume.getProfessionalSummary());
            statement.setString(4, resume.getLinkedinUrl());
            statement.setString(5, resume.getGithubUrl());
            statement.setString(6, resume.getAchievements());
            statement.setString(7, resume.getAdditionalEducation());
            statement.setString(8, resume.getCertifications());
            statement.setString(9, resume.getExperience());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to create resume.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException(
                    "Unable to retrieve generated resume ID.");
        }
    }

    public Optional<Resume> findById(Connection connection,
                                     int resumeId)
            throws SQLException {

        String sql = "SELECT * FROM resumes WHERE resume_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, resumeId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapResume(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Resume> findByStudentId(Connection connection,
                                            int studentId)
            throws SQLException {

        String sql = "SELECT * FROM resumes WHERE student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapResume(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(Connection connection, Resume resume)
            throws SQLException {

        String sql = "UPDATE resumes SET "
                + "resume_title = ?, professional_summary = ?, "
                + "linkedin_url = ?, github_url = ?, achievements = ?, "
                + "additional_education = ?, certifications = ?, "
                + "experience = ? "
                + "WHERE resume_id = ? AND student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, resume.getResumeTitle());
            statement.setString(2, resume.getProfessionalSummary());
            statement.setString(3, resume.getLinkedinUrl());
            statement.setString(4, resume.getGithubUrl());
            statement.setString(5, resume.getAchievements());
            statement.setString(6, resume.getAdditionalEducation());
            statement.setString(7, resume.getCertifications());
            statement.setString(8, resume.getExperience());
            statement.setInt(9, resume.getResumeId());
            statement.setInt(10, resume.getStudentId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsByStudentId(Connection connection,
                                      int studentId)
            throws SQLException {

        String sql = "SELECT 1 FROM resumes WHERE student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean delete(Connection connection,
                          int resumeId, int studentId)
            throws SQLException {

        String sql = "DELETE FROM resumes "
                + "WHERE resume_id = ? AND student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, resumeId);
            statement.setInt(2, studentId);

            return statement.executeUpdate() > 0;
        }
    }

    public int count(Connection connection)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM resumes";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    private Resume mapResume(ResultSet resultSet)
            throws SQLException {

        Timestamp createdAt = resultSet.getTimestamp("created_at");
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");

        return new Resume(
                resultSet.getInt("resume_id"),
                resultSet.getInt("student_id"),
                resultSet.getString("resume_title"),
                resultSet.getString("professional_summary"),
                resultSet.getString("linkedin_url"),
                resultSet.getString("github_url"),
                resultSet.getString("achievements"),
                resultSet.getString("additional_education"),
                resultSet.getString("certifications"),
                resultSet.getString("experience"),
                createdAt == null ? null : createdAt.toLocalDateTime(),
                updatedAt == null ? null : updatedAt.toLocalDateTime()
        );
    }
}