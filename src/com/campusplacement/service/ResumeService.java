package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.ResumeValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ResumeService {

    private final ResumeRepository resumeRepository =
            new ResumeRepository();

    private final SkillRepository skillRepository =
            new SkillRepository();

    private final ProjectRepository projectRepository =
            new ProjectRepository();

    public int saveResume(int loggedInStudentId, Resume resume)
            throws ProjectException {

        if (resume == null) {
            throw new ValidationException(
                    "Resume details are required.");
        }

        resume.setStudentId(loggedInStudentId);

        ResumeValidator.validateResume(resume);

        return DatabaseTransaction.execute(connection -> {

            StudentService.requireStudent(
                    connection, loggedInStudentId);

            Optional<Resume> existingResume =
                    resumeRepository.findByStudentId(
                            connection, loggedInStudentId);

            if (existingResume.isPresent()) {

                int resumeId = existingResume.get().getResumeId();

                resume.setResumeId(resumeId);

                if (!resumeRepository.update(connection, resume)) {
                    throw new ProjectException(
                            "Unable to update resume.");
                }

                return resumeId;
            }

            int resumeId = resumeRepository.insert(
                    connection, resume);

            resume.setResumeId(resumeId);

            return resumeId;
        });
    }

    public Resume getResume(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            StudentService.requireStudent(
                    connection, loggedInStudentId);

            return resumeRepository.findByStudentId(
                    connection, loggedInStudentId)
                    .orElseThrow(() -> new ValidationException(
                            "Resume not found. Please create a resume."));

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve resume.", e);
        }
    }

    public boolean hasResume(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            StudentService.requireStudent(
                    connection, loggedInStudentId);

            return resumeRepository.existsByStudentId(
                    connection, loggedInStudentId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to check resume availability.", e);
        }
    }

    public void deleteResume(int loggedInStudentId)
            throws ProjectException {

        DatabaseTransaction.execute(connection -> {

            StudentService.requireStudent(
                    connection, loggedInStudentId);

            Resume resume = resumeRepository.findByStudentId(
                    connection, loggedInStudentId)
                    .orElseThrow(() -> new ValidationException(
                            "Resume not found."));

            if (!resumeRepository.delete(
                    connection,
                    resume.getResumeId(),
                    loggedInStudentId)) {

                throw new ProjectException(
                        "Unable to delete resume.");
            }

            return null;
        });
    }

    public String generateResume(int loggedInStudentId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return buildSnapshot(connection, loggedInStudentId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to generate resume.", e);
        }
    }

    public String buildSnapshot(Connection connection,
                                int studentId)
            throws SQLException, ProjectException {

        Student student = StudentService.requireStudent(
                connection, studentId);

        Resume resume = resumeRepository.findByStudentId(
                connection, studentId)
                .orElseThrow(() -> new ValidationException(
                        "Please create a resume before applying."));

        ResumeValidator.validateResume(resume);

        List<Skill> skills = skillRepository.findByStudentId(
                connection, studentId);

        List<Project> projects = projectRepository.findByStudentId(
                connection, studentId);

        StringBuilder builder = new StringBuilder();

        builder.append("========================================\n");
        builder.append(resume.getResumeTitle()).append("\n");
        builder.append("========================================\n");

        builder.append(student.getName()).append("\n");
        builder.append("Email: ")
                .append(student.getEmail()).append("\n");

        builder.append("Contact: ")
                .append(student.getContact()).append("\n");

        appendOptionalField(
                builder, "LinkedIn", resume.getLinkedinUrl());

        appendOptionalField(
                builder, "GitHub", resume.getGithubUrl());

        appendSection(
                builder,
                "PROFESSIONAL SUMMARY",
                resume.getProfessionalSummary());

        builder.append("\nACADEMIC DETAILS\n");
        builder.append("----------------------------------------\n");

        builder.append("Branch: ")
                .append(student.getBranch()).append("\n");

        builder.append("Semester: ")
                .append(student.getSemester()).append("\n");

        builder.append("CGPA: ")
                .append(student.getCgpa()).append(" / 10\n");

        appendSection(
                builder,
                "ADDITIONAL EDUCATION",
                resume.getAdditionalEducation());

        if (!skills.isEmpty()) {

            builder.append("\nTECHNICAL AND PROFESSIONAL SKILLS\n");
            builder.append("----------------------------------------\n");

            for (Skill skill : skills) {

                builder.append("- ")
                        .append(skill.getSkillName())
                        .append(" (")
                        .append(skill.getProficiencyLevel())
                        .append(")\n");
            }
        }

        if (!projects.isEmpty()) {

            builder.append("\nPROJECTS\n");
            builder.append("----------------------------------------\n");

            int projectNumber = 1;

            for (Project project : projects) {

                builder.append(projectNumber++)
                        .append(". ")
                        .append(project.getProjectTitle())
                        .append("\n");

                builder.append("Description: ")
                        .append(project.getDescription())
                        .append("\n");

                builder.append("Technologies: ")
                        .append(project.getTechnologiesUsed())
                        .append("\n");

                builder.append("Duration: ")
                        .append(project.getStartDate())
                        .append(" to ")
                        .append(project.isOngoing()
                                ? "Present"
                                : project.getEndDate().toString())
                        .append("\n");

                appendOptionalField(
                        builder, "Project URL",
                        project.getProjectUrl());

                builder.append("\n");
            }
        }

        appendSection(
                builder,
                "EXPERIENCE",
                resume.getExperience());

        appendSection(
                builder,
                "CERTIFICATIONS",
                resume.getCertifications());

        appendSection(
                builder,
                "ACHIEVEMENTS",
                resume.getAchievements());

        builder.append("\n========================================\n");

        return builder.toString();
    }

    private void appendSection(StringBuilder builder,
                               String heading,
                               String content) {

        if (content != null && !content.isBlank()) {

            builder.append("\n")
                    .append(heading)
                    .append("\n");

            builder.append("----------------------------------------\n");

            builder.append(content.trim())
                    .append("\n");
        }
    }

    private void appendOptionalField(StringBuilder builder,
                                     String label,
                                     String value) {

        if (value != null && !value.isBlank()) {

            builder.append(label)
                    .append(": ")
                    .append(value.trim())
                    .append("\n");
        }
    }
}