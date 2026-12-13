package com.campusplacement.validation;

import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.Resume;
import com.campusplacement.model.Skill;
import com.campusplacement.model.Project;

public final class ResumeValidator {

    private static final String[] PROFICIENCY_LEVELS = {
            Skill.LEVEL_BEGINNER,
            Skill.LEVEL_INTERMEDIATE,
            Skill.LEVEL_ADVANCED,
            Skill.LEVEL_EXPERT
    };

    private ResumeValidator() {
    }

    public static String[] getProficiencyLevels() {
        return PROFICIENCY_LEVELS.clone();
    }

    public static void validateResume(Resume resume)
            throws ValidationException {

        if (resume == null) {
            throw new ValidationException(
                    "Resume details are required.");
        }

        InputValidator.validateId(
                resume.getStudentId(), "Student ID");

        InputValidator.validateRequired(
                resume.getResumeTitle(), "Resume title", 150);

        InputValidator.validateOptional(
                resume.getProfessionalSummary(),
                "Professional summary", 3000);

        validateLinkedinUrl(resume.getLinkedinUrl());

        validateGithubUrl(resume.getGithubUrl());

        InputValidator.validateOptional(
                resume.getAchievements(), "Achievements", 5000);

        InputValidator.validateOptional(
                resume.getAdditionalEducation(),
                "Additional education", 5000);

        InputValidator.validateOptional(
                resume.getCertifications(), "Certifications", 5000);

        InputValidator.validateOptional(
                resume.getExperience(), "Experience", 5000);
    }

    public static void validateSkill(Skill skill)
            throws ValidationException {

        if (skill == null) {
            throw new ValidationException(
                    "Skill details are required.");
        }

        InputValidator.validateId(
                skill.getStudentId(), "Student ID");

        InputValidator.validateRequired(
                skill.getSkillName(), "Skill name", 100);

        if (!skill.getSkillName().matches(
                "[\\p{L}0-9][\\p{L}0-9 +#./&()_-]*")) {

            throw new ValidationException(
                    "Skill name contains invalid characters.");
        }

        InputValidator.validateChoice(
                skill.getProficiencyLevel(),
                PROFICIENCY_LEVELS,
                "proficiency level");
    }

    public static void validateProject(Project project)
            throws ValidationException {

        if (project == null) {
            throw new ValidationException(
                    "Project details are required.");
        }

        InputValidator.validateId(
                project.getStudentId(), "Student ID");

        InputValidator.validateRequired(
                project.getProjectTitle(), "Project title", 150);

        InputValidator.validateRequired(
                project.getDescription(), "Project description", 5000);

        InputValidator.validateRequired(
                project.getTechnologiesUsed(),
                "Technologies used", 500);

        InputValidator.validateUrl(
                project.getProjectUrl(), "Project URL", 500);

        InputValidator.validateDateRange(
                project.getStartDate(), project.getEndDate());
    }

    public static void validateLinkedinUrl(String url)
            throws ValidationException {

        InputValidator.validateUrl(url, "LinkedIn URL", 500);

        if (url == null || url.isBlank()) {
            return;
        }

        if (!url.matches(
                "(?i)^https?://([a-z0-9-]+\\.)?linkedin\\.com/"
                + "in/[^\\s/?#]+/?([?#][^\\s]*)?$")) {

            throw new ValidationException(
                    "Enter a valid LinkedIn profile URL.");
        }
    }

    public static void validateGithubUrl(String url)
            throws ValidationException {

        InputValidator.validateUrl(url, "GitHub URL", 500);

        if (url == null || url.isBlank()) {
            return;
        }

        if (!url.matches(
                "(?i)^https?://(www\\.)?github\\.com/"
                + "[a-z0-9-]+/?([?#][^\\s]*)?$")) {

            throw new ValidationException(
                    "Enter a valid GitHub profile URL.");
        }
    }
}