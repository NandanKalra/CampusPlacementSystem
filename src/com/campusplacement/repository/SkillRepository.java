package com.campusplacement.repository;

import com.campusplacement.model.Skill;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SkillRepository {

    public int insert(Connection connection, Skill skill)
            throws SQLException {

        String sql = "INSERT INTO skills "
                + "(student_id, skill_name, proficiency_level) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, skill.getStudentId());
            statement.setString(2, skill.getSkillName());
            statement.setString(3, skill.getProficiencyLevel());

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Unable to add skill.");
            }

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

            throw new SQLException("Unable to retrieve skill ID.");
        }
    }

    public Optional<Skill> findById(Connection connection, int skillId)
            throws SQLException {

        String sql = "SELECT * FROM skills WHERE skill_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, skillId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapSkill(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Skill> findByStudentId(Connection connection,
                                      int studentId)
            throws SQLException {

        List<Skill> skills = new ArrayList<>();

        String sql = "SELECT * FROM skills "
                + "WHERE student_id = ? ORDER BY skill_name";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    skills.add(mapSkill(resultSet));
                }
            }
        }

        return skills;
    }

    public boolean existsByStudentIdAndSkillName(
            Connection connection, int studentId, String skillName)
            throws SQLException {

        String sql = "SELECT 1 FROM skills "
                + "WHERE student_id = ? AND skill_name = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setString(2, skillName);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean existsByNameExcludingSkill(
            Connection connection, int studentId,
            String skillName, int skillId)
            throws SQLException {

        String sql = "SELECT 1 FROM skills "
                + "WHERE student_id = ? AND skill_name = ? "
                + "AND skill_id <> ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setString(2, skillName);
            statement.setInt(3, skillId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean update(Connection connection, Skill skill)
            throws SQLException {

        String sql = "UPDATE skills SET "
                + "skill_name = ?, proficiency_level = ? "
                + "WHERE skill_id = ? AND student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, skill.getSkillName());
            statement.setString(2, skill.getProficiencyLevel());
            statement.setInt(3, skill.getSkillId());
            statement.setInt(4, skill.getStudentId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Connection connection,
                          int skillId, int studentId)
            throws SQLException {

        String sql = "DELETE FROM skills "
                + "WHERE skill_id = ? AND student_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, skillId);
            statement.setInt(2, studentId);

            return statement.executeUpdate() > 0;
        }
    }

    public int countByStudentId(Connection connection, int studentId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM skills "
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

    private Skill mapSkill(ResultSet resultSet)
            throws SQLException {

        return new Skill(
                resultSet.getInt("skill_id"),
                resultSet.getInt("student_id"),
                resultSet.getString("skill_name"),
                resultSet.getString("proficiency_level")
        );
    }
}