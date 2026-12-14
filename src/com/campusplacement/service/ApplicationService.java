package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.InputValidator;
import com.campusplacement.validation.PlacementValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ApplicationService {

    private final ApplicationRepository applicationRepository =
            new ApplicationRepository();

    private final JobRepository jobRepository =
            new JobRepository();

    private final JobService jobService =
            new JobService();

    private final ResumeService resumeService =
            new ResumeService();

    public int applyForJob(int loggedInStudentId,
                          int jobId,
                          String coverLetter)
            throws ProjectException {

        InputValidator.validateId(jobId, "Job ID");

        InputValidator.validateOptional(
                coverLetter, "Cover letter", 5000);

        return DatabaseTransaction.execute(connection -> {

            Job job = jobRepository.findByIdForUpdate(
                    connection, jobId)
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            Student student = StudentService.requireStudent(
                    connection, loggedInStudentId);

            if (!jobService.isJobAvailable(connection, job)) {
                throw new ValidationException(
                        "This job is no longer available.");
            }

            if (applicationRepository.existsByStudentIdAndJobId(
                    connection, loggedInStudentId, jobId)) {

                throw new ValidationException(
                        "You have already applied for this job.");
            }

            if (!jobService.meetsEligibility(
                    connection, student, job)) {

                throw new ValidationException(
                        "You do not meet the eligibility requirements.");
            }

            // Implemented in the upcoming ResumeService.java file.
            String resumeSnapshot = resumeService.buildSnapshot(
                    connection, loggedInStudentId);

            Application application = new Application(
                    0,
                    loggedInStudentId,
                    jobId,
                    resumeSnapshot,
                    coverLetter,
                    Application.STATUS_APPLIED,
                    null,
                    null
            );

            PlacementValidator.validateApplication(application);

            return applicationRepository.insert(
                    connection, application);
        });
    }

    public List<Application> getStudentApplications(
            int loggedInStudentId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            StudentService.requireStudent(
                    connection, loggedInStudentId);

            return applicationRepository.findByStudentId(
                    connection, loggedInStudentId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve student applications.", e);
        }
    }

    public List<Application> getApplicantsForRecruiter(
            int loggedInRecruiterId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            RecruiterService.requireApprovedRecruiter(
                    connection, loggedInRecruiterId);

            return applicationRepository.findByRecruiterId(
                    connection, loggedInRecruiterId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve applicants.", e);
        }
    }

    public List<Application> getApplicantsForRecruiter(
            int loggedInRecruiterId, int jobId)
            throws ProjectException {

        InputValidator.validateId(jobId, "Job ID");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            RecruiterService.requireApprovedRecruiter(
                    connection, loggedInRecruiterId);

            Job job = jobRepository.findById(connection, jobId)
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            if (job.getRecruiterId() != loggedInRecruiterId) {
                throw new ProjectException(
                        "You can only view applicants for your own jobs.");
            }

            return applicationRepository.findByRecruiterIdAndJobId(
                    connection, loggedInRecruiterId, jobId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve job applicants.", e);
        }
    }

    public Application getApplicationDetails(
            int loggedInUserId, int applicationId)
            throws ProjectException {

        InputValidator.validateId(
                applicationId, "Application ID");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            User user = AuthenticationService.requireActiveUser(
                    connection, loggedInUserId);

            Application application =
                    applicationRepository.findById(
                            connection, applicationId)
                            .orElseThrow(() -> new ValidationException(
                                    "Application not found."));

            if (User.ROLE_ADMIN.equals(user.getRole())) {
                return application;
            }

            if (User.ROLE_STUDENT.equals(user.getRole())
                    && application.getStudentId()
                    == loggedInUserId) {

                return application;
            }

            if (User.ROLE_RECRUITER.equals(user.getRole())) {

                Recruiter recruiter =
                        RecruiterService.requireApprovedRecruiter(
                                connection, loggedInUserId);

                Job job = jobRepository.findById(
                        connection, application.getJobId())
                        .orElseThrow(() -> new ValidationException(
                                "Associated job not found."));

                if (job.getRecruiterId() == loggedInUserId
                        && job.getCompanyId()
                        == recruiter.getCompanyId()) {

                    return application;
                }
            }

            throw new ProjectException(
                    "You are not authorized to view this application.");

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve application details.", e);
        }
    }

    public String getSubmittedResume(int loggedInUserId,
                                     int applicationId)
            throws ProjectException {

        Application application = getApplicationDetails(
                loggedInUserId, applicationId);

        return application.getResumeSnapshot();
    }

    public void updateApplicationStatus(
            int loggedInRecruiterId,
            int applicationId,
            String newStatus)
            throws ProjectException {

        InputValidator.validateId(
                applicationId, "Application ID");

        PlacementValidator.validateApplicationStatus(newStatus);

        DatabaseTransaction.execute(connection -> {

            Application application =
                    applicationRepository.findByIdForUpdate(
                            connection, applicationId)
                            .orElseThrow(() -> new ValidationException(
                                    "Application not found."));

            Job job = jobRepository.findByIdForUpdate(
                    connection, application.getJobId())
                    .orElseThrow(() -> new ValidationException(
                            "Associated job not found."));

            Recruiter recruiter =
                    RecruiterService.requireApprovedRecruiter(
                            connection, loggedInRecruiterId);

            if (job.getRecruiterId() != loggedInRecruiterId
                    || job.getCompanyId()
                    != recruiter.getCompanyId()) {

                throw new ProjectException(
                        "You can only manage applications for your own jobs.");
            }

            if (!job.isApproved()) {
                throw new ValidationException(
                        "The associated job is not approved.");
            }

            PlacementValidator.validateStatusTransition(
                    application.getApplicationStatus(),
                    newStatus);

            if (Application.STATUS_SELECTED.equals(newStatus)) {

                StudentService.requireStudent(
                        connection, application.getStudentId());

                int selectedCount =
                        applicationRepository.countSelectedByJobId(
                                connection, job.getJobId());

                if (selectedCount >= job.getVacancies()) {
                    throw new ValidationException(
                            "All vacancies for this job have been filled.");
                }
            }

            if (!applicationRepository.updateStatus(
                    connection,
                    applicationId,
                    application.getApplicationStatus(),
                    newStatus)) {

                throw new ProjectException(
                        "Unable to update application status.");
            }

            if (Application.STATUS_SELECTED.equals(newStatus)) {

                int selectedCount =
                        applicationRepository.countSelectedByJobId(
                                connection, job.getJobId());

                if (selectedCount >= job.getVacancies()
                        && job.isOpen()) {

                    if (!jobRepository.updateJobStatus(
                            connection,
                            job.getJobId(),
                            Job.STATUS_CLOSED)) {

                        throw new ProjectException(
                                "Unable to close the filled job.");
                    }
                }
            }

            return null;
        });
    }

    public List<Application> getAllApplications(
            int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AuthenticationService.requireRole(
                    connection, loggedInAdminId, User.ROLE_ADMIN);

            return applicationRepository.findAll(connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve applications.", e);
        }
    }

    public List<Application> getApplicationsByStatus(
            int loggedInAdminId, String status)
            throws ProjectException {

        PlacementValidator.validateApplicationStatus(status);

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            AuthenticationService.requireRole(
                    connection, loggedInAdminId, User.ROLE_ADMIN);

            return applicationRepository.findByStatus(
                    connection, status);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve applications by status.", e);
        }
    }
}