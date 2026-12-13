package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.*;
import com.campusplacement.repository.*;
import com.campusplacement.validation.AccountValidator;
import com.campusplacement.validation.InputValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

public class RecruiterService {

    private final UserRepository userRepository =
            new UserRepository();

    private final RecruiterRepository recruiterRepository =
            new RecruiterRepository();

    private final CompanyRepository companyRepository =
            new CompanyRepository();

    private final JobRepository jobRepository =
            new JobRepository();

    public Recruiter getRecruiterProfile(int loggedInRecruiterId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            return requireRecruiter(
                    connection, loggedInRecruiterId);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve recruiter profile.", e);
        }
    }

    public void updateProfile(int loggedInRecruiterId,
                              Recruiter recruiter)
            throws ProjectException {

        AccountValidator.validateRecruiterProfile(recruiter);

        if (loggedInRecruiterId != recruiter.getUserId()) {
            throw new ProjectException(
                    "You can only update your own profile.");
        }

        recruiter.setEmail(
                recruiter.getEmail().trim().toLowerCase(Locale.ROOT));

        DatabaseTransaction.execute(connection -> {

            requireRecruiter(connection, loggedInRecruiterId);

            if (userRepository.existsByEmailExcludingUser(
                    connection, recruiter.getEmail(),
                    loggedInRecruiterId)) {

                throw new ValidationException(
                        "Email address is already registered.");
            }

            if (!userRepository.updateProfile(
                    connection, recruiter)) {

                throw new ProjectException(
                        "Unable to update personal details.");
            }

            if (!recruiterRepository.update(
                    connection, recruiter)) {

                throw new ProjectException(
                        "Unable to update recruiter details.");
            }

            return null;
        });
    }

    public void joinCompany(int loggedInRecruiterId,
                            int companyId)
            throws ProjectException {

        InputValidator.validateId(companyId, "Company ID");

        DatabaseTransaction.execute(connection -> {

            Recruiter recruiter = requireRecruiter(
                    connection, loggedInRecruiterId);

            Company company = companyRepository.findById(
                    connection, companyId)
                    .orElseThrow(() -> new ValidationException(
                            "Company not found."));

            if (!company.isApproved()) {
                throw new ValidationException(
                        "The selected company is not approved.");
            }

            if (recruiter.hasCompany()
                    && recruiter.getCompanyId() == companyId) {

                throw new ValidationException(
                        "You are already associated with this company.");
            }

            // Preserve existing job and application relationships.
            // Recruiters with existing jobs cannot change companies.

            if (!jobRepository.findByRecruiterId(
                    connection, loggedInRecruiterId).isEmpty()) {

                throw new ValidationException(
                        "Cannot change company after creating job postings.");
            }

            if (!recruiterRepository.updateCompany(
                    connection, loggedInRecruiterId, companyId)) {

                throw new ProjectException(
                        "Unable to join company.");
            }

            return null;
        });
    }

    public Company getAssociatedCompany(int loggedInRecruiterId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            Recruiter recruiter = requireRecruiter(
                    connection, loggedInRecruiterId);

            if (!recruiter.hasCompany()) {
                throw new ValidationException(
                        "You are not associated with any company.");
            }

            return companyRepository.findById(
                    connection, recruiter.getCompanyId())
                    .orElseThrow(() -> new ValidationException(
                            "Associated company not found."));

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve company details.", e);
        }
    }

    public static Recruiter requireRecruiter(
            Connection connection, int recruiterId)
            throws SQLException, ProjectException {

        return (Recruiter) AuthenticationService.requireRole(
                connection, recruiterId, User.ROLE_RECRUITER);
    }

    public static Recruiter requireApprovedRecruiter(
            Connection connection, int recruiterId)
            throws SQLException, ProjectException {

        Recruiter recruiter = requireRecruiter(
                connection, recruiterId);

        if (!recruiter.isApproved()) {
            throw new ProjectException(
                    "Your recruiter account is not approved.");
        }

        if (!recruiter.hasCompany()) {
            throw new ProjectException(
                    "You must be associated with a company.");
        }

        CompanyRepository companyRepository =
                new CompanyRepository();

        Company company = companyRepository.findById(
                connection, recruiter.getCompanyId())
                .orElseThrow(() -> new ValidationException(
                        "Associated company not found."));

        if (!company.isApproved()) {
            throw new ProjectException(
                    "Your associated company is not approved.");
        }

        return recruiter;
    }
}