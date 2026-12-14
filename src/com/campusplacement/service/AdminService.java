package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.AccountValidator;
import com.campusplacement.validation.InputValidator;
import com.campusplacement.validation.PlacementValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AdminService {

    private final UserRepository userRepository =
            new UserRepository();

    private final StudentRepository studentRepository =
            new StudentRepository();

    private final RecruiterRepository recruiterRepository =
            new RecruiterRepository();

    private final CompanyRepository companyRepository =
            new CompanyRepository();

    private final JobRepository jobRepository =
            new JobRepository();

    public List<Student> getAllStudents(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            requireAdmin(connection, loggedInAdminId);

            return studentRepository.findAll(connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve students.", e);
        }
    }

    public List<Student> getStudentsByBranch(
            int loggedInAdminId, String branch)
            throws ProjectException {

        InputValidator.validateChoice(
                branch, AccountValidator.getBranches(), "branch");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            requireAdmin(connection, loggedInAdminId);

            return studentRepository.findByBranch(
                    connection, branch);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve students by branch.", e);
        }
    }

    public List<Recruiter> getAllRecruiters(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            requireAdmin(connection, loggedInAdminId);

            return recruiterRepository.findAll(connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve recruiters.", e);
        }
    }

    public List<Recruiter> getPendingRecruiters(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            requireAdmin(connection, loggedInAdminId);

            return recruiterRepository.findByApprovalStatus(
                    connection, Recruiter.APPROVAL_PENDING);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve pending recruiters.", e);
        }
    }

    public List<Job> getAllJobs(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            requireAdmin(connection, loggedInAdminId);

            return jobRepository.findAll(connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve jobs.", e);
        }
    }

    public List<Job> getPendingJobs(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            requireAdmin(connection, loggedInAdminId);

            return jobRepository.findByApprovalStatus(
                    connection, Job.APPROVAL_PENDING);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve pending jobs.", e);
        }
    }

    public void updateRecruiterApproval(int loggedInAdminId,
                                        int recruiterId,
                                        String approvalStatus)
            throws ProjectException {

        InputValidator.validateId(recruiterId, "Recruiter ID");

        validateApprovalDecision(approvalStatus);

        DatabaseTransaction.execute(connection -> {

            requireAdmin(connection, loggedInAdminId);

            Recruiter recruiter = recruiterRepository.findById(
                    connection, recruiterId)
                    .orElseThrow(() -> new ValidationException(
                            "Recruiter not found."));

            if (approvalStatus.equals(
                    recruiter.getApprovalStatus())) {

                throw new ValidationException(
                        "Recruiter already has this approval status.");
            }

            if (Recruiter.APPROVAL_APPROVED.equals(approvalStatus)) {

                if (!recruiter.isActive()) {
                    throw new ValidationException(
                            "Suspended recruiters cannot be approved.");
                }

                if (!recruiter.hasCompany()) {
                    throw new ValidationException(
                            "Recruiter must be associated with a company.");
                }

                Company company = companyRepository.findById(
                        connection, recruiter.getCompanyId())
                        .orElseThrow(() -> new ValidationException(
                                "Associated company not found."));

                if (!company.isApproved()) {
                    throw new ValidationException(
                            "The associated company must be approved first.");
                }
            }

            if (!recruiterRepository.updateApprovalStatus(
                    connection, recruiterId, approvalStatus)) {

                throw new ProjectException(
                        "Unable to update recruiter approval.");
            }

            return null;
        });
    }

    public void updateCompanyApproval(int loggedInAdminId,
                                      int companyId,
                                      String approvalStatus)
            throws ProjectException {

        InputValidator.validateId(companyId, "Company ID");

        validateApprovalDecision(approvalStatus);

        DatabaseTransaction.execute(connection -> {

            requireAdmin(connection, loggedInAdminId);

            Company company = companyRepository.findById(
                    connection, companyId)
                    .orElseThrow(() -> new ValidationException(
                            "Company not found."));

            if (approvalStatus.equals(
                    company.getApprovalStatus())) {

                throw new ValidationException(
                        "Company already has this approval status.");
            }

            if (!companyRepository.updateApprovalStatus(
                    connection, companyId, approvalStatus)) {

                throw new ProjectException(
                        "Unable to update company approval.");
            }

            return null;
        });
    }

    public void updateJobApproval(int loggedInAdminId,
                                  int jobId,
                                  String approvalStatus)
            throws ProjectException {

        InputValidator.validateId(jobId, "Job ID");

        validateApprovalDecision(approvalStatus);

        DatabaseTransaction.execute(connection -> {

            requireAdmin(connection, loggedInAdminId);

            Job job = jobRepository.findByIdForUpdate(
                    connection, jobId)
                    .orElseThrow(() -> new ValidationException(
                            "Job not found."));

            if (approvalStatus.equals(job.getApprovalStatus())) {

                throw new ValidationException(
                        "Job already has this approval status.");
            }

            if (Job.APPROVAL_APPROVED.equals(approvalStatus)) {

                if (!job.isOpen()) {
                    throw new ValidationException(
                            "Closed jobs cannot be approved.");
                }

                PlacementValidator.validateJob(job);

                Recruiter recruiter =
                        RecruiterService.requireApprovedRecruiter(
                                connection, job.getRecruiterId());

                if (recruiter.getCompanyId() != job.getCompanyId()) {

                    throw new ValidationException(
                            "Recruiter and job company do not match.");
                }
            }

            if (!jobRepository.updateApprovalStatus(
                    connection, jobId, approvalStatus)) {

                throw new ProjectException(
                        "Unable to update job approval.");
            }

            return null;
        });
    }

    public void updateAccountStatus(int loggedInAdminId,
                                    int targetUserId,
                                    String accountStatus)
            throws ProjectException {

        InputValidator.validateId(targetUserId, "User ID");

        AccountValidator.validateAccountStatus(accountStatus);

        DatabaseTransaction.execute(connection -> {

            requireAdmin(connection, loggedInAdminId);

            User user = userRepository.findById(
                    connection, targetUserId)
                    .orElseThrow(() -> new ValidationException(
                            "User account not found."));

            // Administrators cannot be suspended through this module.
            if (User.ROLE_ADMIN.equals(user.getRole())) {

                throw new ProjectException(
                        "Administrator accounts cannot be modified here.");
            }

            if (accountStatus.equals(user.getAccountStatus())) {

                throw new ValidationException(
                        "User already has this account status.");
            }

            if (!userRepository.updateAccountStatus(
                    connection, targetUserId, accountStatus)) {

                throw new ProjectException(
                        "Unable to update account status.");
            }

            return null;
        });
    }

    public void suspendAccount(int loggedInAdminId, int targetUserId)
            throws ProjectException {

        updateAccountStatus(
                loggedInAdminId,
                targetUserId,
                User.STATUS_SUSPENDED);
    }

    public void reactivateAccount(int loggedInAdminId, int targetUserId)
            throws ProjectException {

        updateAccountStatus(
                loggedInAdminId,
                targetUserId,
                User.STATUS_ACTIVE);
    }

    public Admin getAdminProfile(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            return requireAdmin(connection, loggedInAdminId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve administrator profile.", e);
        }
    }

    public static Admin requireAdmin(Connection connection,
                                     int adminId)
            throws SQLException, ProjectException {

        return (Admin) AuthenticationService.requireRole(
                connection, adminId, User.ROLE_ADMIN);
    }

    private void validateApprovalDecision(String approvalStatus)
            throws ValidationException {

        PlacementValidator.validateApprovalStatus(approvalStatus);

        if ("PENDING".equals(approvalStatus)) {

            throw new ValidationException(
                    "Approval decision must be APPROVED or REJECTED.");
        }
    }
}