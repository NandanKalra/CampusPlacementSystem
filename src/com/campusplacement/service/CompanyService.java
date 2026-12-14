package com.campusplacement.service;

import com.campusplacement.database.DatabaseConnection;
import com.campusplacement.database.DatabaseTransaction;
import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.Company;
import com.campusplacement.model.Recruiter;
import com.campusplacement.model.User;
import com.campusplacement.repository.CompanyRepository;
import com.campusplacement.repository.RecruiterRepository;
import com.campusplacement.validation.InputValidator;
import com.campusplacement.validation.PlacementValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CompanyService {

    private final CompanyRepository companyRepository =
            new CompanyRepository();

    private final RecruiterRepository recruiterRepository =
            new RecruiterRepository();

    public int registerCompany(int loggedInRecruiterId,
                               Company company)
            throws ProjectException {

        PlacementValidator.validateCompany(company);

        company.setApprovalStatus(Company.APPROVAL_PENDING);

        return DatabaseTransaction.execute(connection -> {

            Recruiter recruiter = RecruiterService.requireRecruiter(
                    connection, loggedInRecruiterId);

            if (recruiter.hasCompany()) {
                throw new ValidationException(
                        "You are already associated with a company.");
            }

            if (companyRepository.existsByName(
                    connection, company.getCompanyName())) {

                throw new ValidationException(
                        "A company with this name already exists.");
            }

            int companyId = companyRepository.insert(
                    connection, company);

            company.setCompanyId(companyId);

            if (!recruiterRepository.updateCompany(
                    connection, loggedInRecruiterId, companyId)) {

                throw new ProjectException(
                        "Unable to associate recruiter with company.");
            }

            return companyId;
        });
    }

    public List<Company> getApprovedCompanies(int loggedInUserId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            AuthenticationService.requireActiveUser(
                    connection, loggedInUserId);

            return companyRepository.findApprovedCompanies(
                    connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve approved companies.", e);
        }
    }

    public Company getCompanyDetails(int loggedInUserId,
                                     int companyId)
            throws ProjectException {

        InputValidator.validateId(companyId, "Company ID");

        try (Connection connection = DatabaseConnection.getConnection()) {

            User user = AuthenticationService.requireActiveUser(
                    connection, loggedInUserId);

            Company company = companyRepository.findById(
                    connection, companyId)
                    .orElseThrow(() -> new ValidationException(
                            "Company not found."));

            if (company.isApproved()
                    || User.ROLE_ADMIN.equals(user.getRole())) {

                return company;
            }

            if (user instanceof Recruiter) {

                Recruiter recruiter = (Recruiter) user;

                if (recruiter.hasCompany()
                        && recruiter.getCompanyId() == companyId) {

                    return company;
                }
            }

            throw new ProjectException(
                    "You are not authorized to view this company.");

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve company details.", e);
        }
    }

    public void updateCompany(int loggedInRecruiterId,
                              Company company)
            throws ProjectException {

        PlacementValidator.validateCompany(company);

        InputValidator.validateId(
                company.getCompanyId(), "Company ID");

        DatabaseTransaction.execute(connection -> {

            Recruiter recruiter = RecruiterService.requireRecruiter(
                    connection, loggedInRecruiterId);

            if (!recruiter.hasCompany()
                    || recruiter.getCompanyId()
                    != company.getCompanyId()) {

                throw new ProjectException(
                        "You can only update your associated company.");
            }

            Company existingCompany = companyRepository.findById(
                    connection, company.getCompanyId())
                    .orElseThrow(() -> new ValidationException(
                            "Company not found."));

            if (!recruiter.isApproved()) {

                // Allow correction of an unapproved company only
                // when the recruiter is its sole associated recruiter.

                List<Recruiter> recruiters =
                        recruiterRepository.findByCompanyId(
                                connection, company.getCompanyId());

                if (existingCompany.isApproved()
                        || recruiters.size() != 1) {

                    throw new ProjectException(
                            "Recruiter approval is required.");
                }
            }

            if (companyRepository.existsByNameExcludingCompany(
                    connection, company.getCompanyName(),
                    company.getCompanyId())) {

                throw new ValidationException(
                        "Another company with this name already exists.");
            }

            // Modified company details require fresh admin approval.

            company.setApprovalStatus(Company.APPROVAL_PENDING);

            if (!companyRepository.update(connection, company)) {
                throw new ProjectException(
                        "Unable to update company details.");
            }

            return null;
        });
    }

    public List<Company> getAllCompanies(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            AuthenticationService.requireRole(
                    connection, loggedInAdminId, User.ROLE_ADMIN);

            return companyRepository.findAll(connection);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve companies.", e);
        }
    }

    public List<Company> getPendingCompanies(int loggedInAdminId)
            throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            AuthenticationService.requireRole(
                    connection, loggedInAdminId, User.ROLE_ADMIN);

            return companyRepository.findByApprovalStatus(
                    connection, Company.APPROVAL_PENDING);

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to retrieve pending companies.", e);
        }
    }
}