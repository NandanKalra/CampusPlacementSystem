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

public class AuthenticationService {

    private final UserRepository userRepository =
            new UserRepository();

    private final StudentRepository studentRepository =
            new StudentRepository();

    private final RecruiterRepository recruiterRepository =
            new RecruiterRepository();

    private final CompanyRepository companyRepository =
            new CompanyRepository();

    public User login(String email, String password)
            throws ProjectException {

        AccountValidator.validateLogin(email, password);

        email = email.trim().toLowerCase(Locale.ROOT);

        try (Connection connection = DatabaseConnection.getConnection()) {

            User user = userRepository.findByEmail(connection, email)
                    .orElseThrow(() -> new ValidationException(
                            "Invalid email or password."));

            if (!password.equals(user.getPassword())) {
                throw new ValidationException(
                        "Invalid email or password.");
            }

            if (!user.isActive()) {
                throw new ProjectException(
                        "Your account has been suspended.");
            }

            return user;

        } catch (SQLException e) {
            throw new ProjectException("Unable to log in.", e);
        }
    }

    public int registerStudent(Student student)
            throws ProjectException {

        AccountValidator.validateStudentRegistration(student);

        student.setEmail(
                student.getEmail().trim().toLowerCase(Locale.ROOT));

        student.setAccountStatus(User.STATUS_ACTIVE);

        return DatabaseTransaction.execute(connection -> {

            validateUniqueEmail(connection, student.getEmail());

            int studentId = userRepository.insert(connection, student);

            student.setUserId(studentId);

            if (!studentRepository.insert(connection, student)) {
                throw new ProjectException(
                        "Unable to register student.");
            }

            return studentId;
        });
    }

    public int registerRecruiter(Recruiter recruiter)
            throws ProjectException {

        AccountValidator.validateRecruiterRegistration(recruiter);

        recruiter.setEmail(
                recruiter.getEmail().trim().toLowerCase(Locale.ROOT));

        recruiter.setAccountStatus(User.STATUS_ACTIVE);
        recruiter.setApprovalStatus(Recruiter.APPROVAL_PENDING);

        return DatabaseTransaction.execute(connection -> {

            validateUniqueEmail(connection, recruiter.getEmail());

            if (recruiter.getCompanyId() != null) {

                Company company = companyRepository.findById(
                        connection, recruiter.getCompanyId())
                        .orElseThrow(() -> new ValidationException(
                                "Company not found."));

                if (!company.isApproved()) {
                    throw new ValidationException(
                            "The selected company is not approved.");
                }
            }

            int recruiterId = userRepository.insert(
                    connection, recruiter);

            recruiter.setUserId(recruiterId);

            if (!recruiterRepository.insert(connection, recruiter)) {
                throw new ProjectException(
                        "Unable to register recruiter.");
            }

            return recruiterId;
        });
    }

    // Only called through the controlled initial administrator setup.
    // Synchronization prevents simultaneous setup within this application.
    public static synchronized int createFirstAdmin(Admin admin)
            throws ProjectException {

        AccountValidator.validateAdminCreation(admin);

        UserRepository repository = new UserRepository();

        admin.setEmail(
                admin.getEmail().trim().toLowerCase(Locale.ROOT));

        admin.setAccountStatus(User.STATUS_ACTIVE);

        return DatabaseTransaction.execute(connection -> {

            if (repository.countByRole(
                    connection, User.ROLE_ADMIN) > 0) {

                throw new ProjectException(
                        "An administrator account already exists.");
            }

            if (repository.existsByEmail(connection, admin.getEmail())) {
                throw new ValidationException(
                        "Email address is already registered.");
            }

            int adminId = repository.insert(connection, admin);

            admin.setUserId(adminId);

            return adminId;
        });
    }

    public int createAdmin(int loggedInAdminId, Admin admin)
            throws ProjectException {

        InputValidator.validateId(loggedInAdminId, "Admin ID");

        AccountValidator.validateAdminCreation(admin);

        admin.setEmail(
                admin.getEmail().trim().toLowerCase(Locale.ROOT));

        admin.setAccountStatus(User.STATUS_ACTIVE);

        return DatabaseTransaction.execute(connection -> {

            requireRole(
                    connection, loggedInAdminId, User.ROLE_ADMIN);

            validateUniqueEmail(connection, admin.getEmail());

            int adminId = userRepository.insert(connection, admin);

            admin.setUserId(adminId);

            return adminId;
        });
    }

    public void changePassword(int loggedInUserId,
                               String oldPassword,
                               String newPassword,
                               String confirmPassword)
            throws ProjectException {

        InputValidator.validateId(loggedInUserId, "User ID");

        AccountValidator.validatePasswordChange(
                oldPassword, newPassword, confirmPassword);

        DatabaseTransaction.execute(connection -> {

            User user = requireActiveUser(
                    connection, loggedInUserId);

            if (!oldPassword.equals(user.getPassword())) {
                throw new ValidationException(
                        "Current password is incorrect.");
            }

            if (!userRepository.updatePassword(
                    connection, loggedInUserId, newPassword)) {

                throw new ProjectException(
                        "Unable to update password.");
            }

            return null;
        });
    }

    public boolean hasAdmin() throws ProjectException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            return userRepository.countByRole(
                    connection, User.ROLE_ADMIN) > 0;

        } catch (SQLException e) {
            throw new ProjectException(
                    "Unable to check administrator accounts.", e);
        }
    }

    public static User requireActiveUser(Connection connection,
                                         int userId)
            throws SQLException, ProjectException {

        InputValidator.validateId(userId, "User ID");

        UserRepository repository = new UserRepository();

        User user = repository.findById(connection, userId)
                .orElseThrow(() -> new ValidationException(
                        "User account not found."));

        if (!user.isActive()) {
            throw new ProjectException(
                    "This account has been suspended.");
        }

        return user;
    }

    public static User requireRole(Connection connection,
                                   int userId, String requiredRole)
            throws SQLException, ProjectException {

        User user = requireActiveUser(connection, userId);

        if (!requiredRole.equals(user.getRole())) {
            throw new ProjectException(
                    "Unauthorized access. Required role: "
                    + requiredRole);
        }

        return user;
    }

    private void validateUniqueEmail(Connection connection,
                                     String email)
            throws SQLException, ValidationException {

        if (userRepository.existsByEmail(connection, email)) {
            throw new ValidationException(
                    "Email address is already registered.");
        }
    }
}