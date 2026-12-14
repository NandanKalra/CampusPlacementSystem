package com.campusplacement.validation;

import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.Company;
import com.campusplacement.model.Job;
import com.campusplacement.model.Application;

public final class PlacementValidator {

    private static final String[] EMPLOYMENT_TYPES = {
            "FULL_TIME",
            "PART_TIME",
            "INTERNSHIP",
            "CONTRACT"
    };

    private static final String[] APPROVAL_STATUSES = {
            "PENDING",
            "APPROVED",
            "REJECTED"
    };

    private static final String[] JOB_STATUSES = {
            Job.STATUS_OPEN,
            Job.STATUS_CLOSED
    };

    private static final String[] APPLICATION_STATUSES = {
            Application.STATUS_APPLIED,
            Application.STATUS_UNDER_REVIEW,
            Application.STATUS_SHORTLISTED,
            Application.STATUS_REJECTED,
            Application.STATUS_SELECTED
    };

    private PlacementValidator() {
    }

    public static String[] getEmploymentTypes() {
        return EMPLOYMENT_TYPES.clone();
    }

    public static void validateCompany(Company company)
            throws ValidationException {

        if (company == null) {
            throw new ValidationException(
                    "Company details are required.");
        }

        InputValidator.validateRequired(
                company.getCompanyName(), "Company name", 150);

        InputValidator.validateRequired(
                company.getIndustry(), "Industry", 100);

        InputValidator.validateUrl(
                company.getWebsite(), "Company website", 255);

        InputValidator.validateOptional(
                company.getDescription(), "Company description", 5000);

        InputValidator.validateRequired(
                company.getLocation(), "Company location", 150);

        InputValidator.validateEmail(company.getContactEmail());

        InputValidator.validateContact(company.getContactNumber());
    }

    public static void validateJob(Job job)
            throws ValidationException {

        if (job == null) {
            throw new ValidationException(
                    "Job details are required.");
        }

        InputValidator.validateId(
                job.getCompanyId(), "Company ID");

        InputValidator.validateId(
                job.getRecruiterId(), "Recruiter ID");

        InputValidator.validateRequired(
                job.getJobTitle(), "Job title", 150);

        InputValidator.validateRequired(
                job.getJobDescription(), "Job description", 10000);

        InputValidator.validateRequired(
                job.getLocation(), "Job location", 150);

        InputValidator.validateChoice(
                job.getEmploymentType(),
                EMPLOYMENT_TYPES,
                "employment type");

        InputValidator.validateOptional(
                job.getRequiredSkills(), "Required skills", 2000);

        InputValidator.validateDoubleRange(
                job.getMinimumCgpa(), 0.0, 10.0, "Minimum CGPA");

        InputValidator.validateIntRange(
                job.getMinimumSemester(), 1, 12, "Minimum semester");

        InputValidator.validateIntRange(
                job.getMaximumSemester(), 1, 12, "Maximum semester");

        if (job.getMaximumSemester() < job.getMinimumSemester()) {
            throw new ValidationException(
                    "Maximum semester cannot be below minimum semester.");
        }

        InputValidator.validateIntRange(
                job.getVacancies(), 1, Integer.MAX_VALUE, "Vacancies");

        InputValidator.validateDoubleRange(
                job.getMinimumSalary(),
                0.0, 9999999999.99, "Minimum salary");

        InputValidator.validateDoubleRange(
                job.getMaximumSalary(),
                0.0, 9999999999.99, "Maximum salary");

        if (job.getMaximumSalary() < job.getMinimumSalary()) {
            throw new ValidationException(
                    "Maximum salary cannot be below minimum salary.");
        }

        InputValidator.validateFutureDate(
                job.getApplicationDeadline(), "Application deadline");
    }

    public static void validateApplication(Application application)
            throws ValidationException {

        if (application == null) {
            throw new ValidationException(
                    "Application details are required.");
        }

        InputValidator.validateId(
                application.getStudentId(), "Student ID");

        InputValidator.validateId(
                application.getJobId(), "Job ID");

        InputValidator.validateRequired(
                application.getResumeSnapshot(),
                "Resume snapshot", 60000);

        if (application.getResumeSnapshot()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8).length
                > 65535) {

            throw new ValidationException(
                    "Resume exceeds the supported storage limit.");
        }

        InputValidator.validateOptional(
                application.getCoverLetter(), "Cover letter", 5000);

        validateApplicationStatus(
                application.getApplicationStatus());
    }

    public static void validateApprovalStatus(String status)
            throws ValidationException {

        InputValidator.validateChoice(
                status, APPROVAL_STATUSES, "approval status");
    }

    public static void validateJobStatus(String status)
            throws ValidationException {

        InputValidator.validateChoice(
                status, JOB_STATUSES, "job status");
    }

    public static void validateApplicationStatus(String status)
            throws ValidationException {

        InputValidator.validateChoice(
                status, APPLICATION_STATUSES, "application status");
    }

    public static void validateStatusTransition(String currentStatus,
                                                String newStatus)
            throws ValidationException {

        validateApplicationStatus(currentStatus);
        validateApplicationStatus(newStatus);

        if (currentStatus.equals(newStatus)) {
            throw new ValidationException(
                    "Application already has this status.");
        }

        boolean allowed = false;

        switch (currentStatus) {

            case Application.STATUS_APPLIED:
                allowed = newStatus.equals(Application.STATUS_UNDER_REVIEW)
                        || newStatus.equals(Application.STATUS_SHORTLISTED)
                        || newStatus.equals(Application.STATUS_REJECTED);
                break;

            case Application.STATUS_UNDER_REVIEW:
                allowed = newStatus.equals(Application.STATUS_SHORTLISTED)
                        || newStatus.equals(Application.STATUS_REJECTED);
                break;

            case Application.STATUS_SHORTLISTED:
                allowed = newStatus.equals(Application.STATUS_SELECTED)
                        || newStatus.equals(Application.STATUS_REJECTED);
                break;

            case Application.STATUS_SELECTED:
            case Application.STATUS_REJECTED:
                throw new ValidationException(
                        "Finalized applications cannot be modified.");
        }

        if (!allowed) {
            throw new ValidationException(
                    "Invalid application status transition from "
                    + currentStatus + " to " + newStatus + ".");
        }
    }
}