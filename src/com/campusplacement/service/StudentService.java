package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.AccountValidator;
import com.campusplacement.validation.InputValidator;
import com.campusplacement.validation.ResumeValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class StudentService {

    private final UserRepository userRepository =
            new UserRepository();

    private final StudentRepository studentRepository =
            new StudentRepository();

    private final SkillRepository skillRepository =
            new SkillRepository();

    private final ProjectRepository projectRepository =
            new ProjectRepository();

    public Student getStudentProfile(int studentId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            return requireStudent(connection, studentId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve student profile.", e);
        }
    }

    public void updateProfile(int loggedInStudentId, Student student)
            throws ProjectException {

        AccountValidator.validateStudentProfile(student);

        if (loggedInStudentId != student.getUserId()) {
            throw new ProjectException(
                    "You can only update your own profile.");
        }

        student.setEmail(
                student.getEmail().trim().toLowerCase(Locale.ROOT));

        DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            if (userRepository.existsByEmailExcludingUser(
                    connection, student.getEmail(), loggedInStudentId)) {

                throw new ValidationException(
                        "Email address is already registered.");
            }

            if (!userRepository.updateProfile(connection, student)) {
                throw new ProjectException(
                        "Unable to update personal details.");
            }

            if (!studentRepository.update(connection, student)) {
                throw new ProjectException(
                        "Unable to update academic details.");
            }

            return null;
        });
    }

    public int addSkill(int loggedInStudentId, Skill skill)
            throws ProjectException {

        if (skill == null) {
            throw new ValidationException(
                    "Skill details are required.");
        }

        skill.setStudentId(loggedInStudentId);

        ResumeValidator.validateSkill(skill);

        return DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            if (skillRepository.existsByStudentIdAndSkillName(
                    connection, loggedInStudentId,
                    skill.getSkillName())) {

                throw new ValidationException(
                        "This skill already exists.");
            }

            int skillId = skillRepository.insert(connection, skill);

            skill.setSkillId(skillId);

            return skillId;
        });
    }

    public List<Skill> getSkills(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            requireStudent(connection, loggedInStudentId);

            return skillRepository.findByStudentId(
                    connection, loggedInStudentId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve skills.", e);
        }
    }

    public void updateSkill(int loggedInStudentId, Skill skill)
            throws ProjectException {

        if (skill == null) {
            throw new ValidationException(
                    "Skill details are required.");
        }

        skill.setStudentId(loggedInStudentId);

        ResumeValidator.validateSkill(skill);

        InputValidator.validateId(skill.getSkillId(), "Skill ID");

        DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            Skill existingSkill = skillRepository.findById(
                    connection, skill.getSkillId())
                    .orElseThrow(() -> new ValidationException(
                            "Skill not found."));

            if (existingSkill.getStudentId() != loggedInStudentId) {
                throw new ProjectException(
                        "You can only update your own skills.");
            }

            if (skillRepository.existsByNameExcludingSkill(
                    connection, loggedInStudentId,
                    skill.getSkillName(), skill.getSkillId())) {

                throw new ValidationException(
                        "This skill already exists.");
            }

            if (!skillRepository.update(connection, skill)) {
                throw new ProjectException(
                        "Unable to update skill.");
            }

            return null;
        });
    }

    public void deleteSkill(int loggedInStudentId, int skillId)
            throws ProjectException {

        InputValidator.validateId(skillId, "Skill ID");

        DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            Skill skill = skillRepository.findById(
                    connection, skillId)
                    .orElseThrow(() -> new ValidationException(
                            "Skill not found."));

            if (skill.getStudentId() != loggedInStudentId) {
                throw new ProjectException(
                        "You can only delete your own skills.");
            }

            if (!skillRepository.delete(
                    connection, skillId, loggedInStudentId)) {

                throw new ProjectException(
                        "Unable to delete skill.");
            }

            return null;
        });
    }

    public int addProject(int loggedInStudentId, Project project)
            throws ProjectException {

        if (project == null) {
            throw new ValidationException(
                    "Project details are required.");
        }

        project.setStudentId(loggedInStudentId);

        ResumeValidator.validateProject(project);

        return DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            int projectId = projectRepository.insert(
                    connection, project);

            project.setProjectId(projectId);

            return projectId;
        });
    }

    public List<Project> getProjects(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            requireStudent(connection, loggedInStudentId);

            return projectRepository.findByStudentId(
                    connection, loggedInStudentId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve projects.", e);
        }
    }

    public void updateProject(int loggedInStudentId, Project project)
            throws ProjectException {

        if (project == null) {
            throw new ValidationException(
                    "Project details are required.");
        }

        project.setStudentId(loggedInStudentId);

        ResumeValidator.validateProject(project);

        InputValidator.validateId(
                project.getProjectId(), "Project ID");

        DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            Project existingProject = projectRepository.findById(
                    connection, project.getProjectId())
                    .orElseThrow(() -> new ValidationException(
                            "Project not found."));

            if (existingProject.getStudentId() != loggedInStudentId) {
                throw new ProjectException(
                        "You can only update your own projects.");
            }

            if (!projectRepository.update(connection, project)) {
                throw new ProjectException(
                        "Unable to update project.");
            }

            return null;
        });
    }

    public void deleteProject(int loggedInStudentId, int projectId)
            throws ProjectException {

        InputValidator.validateId(projectId, "Project ID");

        DatabaseTransaction.execute(connection -> {

            requireStudent(connection, loggedInStudentId);

            Project project = projectRepository.findById(
                    connection, projectId)
                    .orElseThrow(() -> new ValidationException(
                            "Project not found."));

            if (project.getStudentId() != loggedInStudentId) {
                throw new ProjectException(
                        "You can only delete your own projects.");
            }

            if (!projectRepository.delete(
                    connection, projectId, loggedInStudentId)) {

                throw new ProjectException(
                        "Unable to delete project.");
            }

            return null;
        });
    }

    public static Student requireStudent(Connection connection,
                                         int studentId)
            throws SQLException, ProjectException {

        return (Student) AuthenticationService.requireRole(
                connection, studentId, User.ROLE_STUDENT);
    }
}