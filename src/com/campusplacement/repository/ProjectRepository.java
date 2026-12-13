package com.campusplacement.repository;

import com.campusplacement.model.Project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjectRepository {

    public int insert(Connection connection, Project project)
            throws SQLException {

        String sql = "INSERT INTO projects "
                + "(student_id, project_title, description, "
                + "technologies_used, project_url, start_date, end_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, project.getStudentId());
            statement.setString(2, project.getProjectTitle());
            statement.setString(3, project.getDescription());
            statement.setString(4, project.getTechnologiesUsed());
            statement.setString(5, project.getProjectUrl());
            statement.setDate(6, Date.valueOf(project.getStartDate()));

            if (project.getEndDate() == null) {
                statement.setNull(7, Types.DATE);
            } else {
                statement.setDate(
                        7, Date.valueOf(project.getEndDate()));
            }

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to add project.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException("Unable to retrieve project ID.");
        }
    }

    public Optional<Project> findById(Connection connection,
                                      int projectId)
            throws SQLException {

        String sql = "SELECT * FROM projects WHERE project_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, projectId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapProject(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Project> findByStudentId(Connection connection,
                                         int studentId)
            throws SQLException {

        List<Project> projects = new ArrayList<>();

        String sql = "SELECT * FROM projects "
                + "WHERE student_id = ? ORDER BY start_date DESC";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    projects.add(mapProject(resultSet));
                }
            }
        }

        return projects;
    }

    public boolean update(Connection connection, Project project)
            throws SQLException {

        String sql = "UPDATE projects SET "
                + "project_title = ?, description = ?, "
                + "technologies_used = ?, project_url = ?, "
                + "start_date = ?, end_date = ? "
                + "WHERE project_id = ? AND student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, project.getProjectTitle());
            statement.setString(2, project.getDescription());
            statement.setString(3, project.getTechnologiesUsed());
            statement.setString(4, project.getProjectUrl());
            statement.setDate(5, Date.valueOf(project.getStartDate()));

            if (project.getEndDate() == null) {
                statement.setNull(6, Types.DATE);
            } else {
                statement.setDate(
                        6, Date.valueOf(project.getEndDate()));
            }

            statement.setInt(7, project.getProjectId());
            statement.setInt(8, project.getStudentId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Connection connection,
                          int projectId, int studentId)
            throws SQLException {

        String sql = "DELETE FROM projects "
                + "WHERE project_id = ? AND student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, projectId);
            statement.setInt(2, studentId);

            return statement.executeUpdate() > 0;
        }
    }

    public int countByStudentId(Connection connection, int studentId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM projects "
                + "WHERE student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    private Project mapProject(ResultSet resultSet)
            throws SQLException {

        Date startDate = resultSet.getDate("start_date");
        Date endDate = resultSet.getDate("end_date");

        return new Project(
                resultSet.getInt("project_id"),
                resultSet.getInt("student_id"),
                resultSet.getString("project_title"),
                resultSet.getString("description"),
                resultSet.getString("technologies_used"),
                resultSet.getString("project_url"),
                startDate == null ? null : startDate.toLocalDate(),
                endDate == null ? null : endDate.toLocalDate()
        );
    }
}