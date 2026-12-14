package com.campusplacement.validation;

import com.campusplacement.exceptions.ValidationException;
import com.campusplacement.model.User;
import com.campusplacement.model.Student;
import com.campusplacement.model.Recruiter;
import com.campusplacement.model.Admin;

public final class AccountValidator {

    private static final String[] BRANCHES = {
            "CS",
            "BBA",
            "ECE",
            "Interior Designing",
            "Pharma",
            "Mechanical"
    };

    private static final String[] ACCOUNT_STATUSES = {
            User.STATUS_ACTIVE,
            User.STATUS_SUSPENDED
    };

    private static final String[] APPROVAL_STATUSES = {
            Recruiter.APPROVAL_PENDING,
            Recruiter.APPROVAL_APPROVED,
            Recruiter.APPROVAL_REJECTED
    };

    private AccountValidator() {
    }

    public static String[] getBranches() {
        return BRANCHES.clone();
    }

    private static void validateUser(User user)
            throws ValidationException {

        if (user == null) {
            throw new ValidationException(
                    "User details are required.");
        }

        InputValidator.validateName(user.getName());
        InputValidator.validateEmail(user.getEmail());
        InputValidator.validateContact(user.getContact());
    }

    public static void validateLogin(String email, String password)
            throws ValidationException {

        InputValidator.validateEmail(email);
        InputValidator.validateRequired(password, "Password", 64);
    }

    public static void validateStudentRegistration(Student student)
            throws ValidationException {

        validateUser(student);

        InputValidator.validatePassword(student.getPassword());

        validateAcademicDetails(student);
    }

    public static void validateStudentProfile(Student student)
            throws ValidationException {

        validateUser(student);

        InputValidator.validateId(
                student.getUserId(), "Student ID");

        validateAcademicDetails(student);
    }

    private static void validateAcademicDetails(Student student)
            throws ValidationException {

        InputValidator.validateChoice(
                student.getBranch(), BRANCHES, "branch");

        InputValidator.validateIntRange(
                student.getSemester(), 1, 12, "Semester");

        InputValidator.validateDoubleRange(
                student.getCgpa(), 0.0, 10.0, "CGPA");
    }

    public static void validateRecruiterRegistration(Recruiter recruiter)
            throws ValidationException {

        validateUser(recruiter);

        InputValidator.validatePassword(recruiter.getPassword());

        validateRecruiterDetails(recruiter);
    }

    public static void validateRecruiterProfile(Recruiter recruiter)
            throws ValidationException {

        validateUser(recruiter);

        InputValidator.validateId(
                recruiter.getUserId(), "Recruiter ID");

        validateRecruiterDetails(recruiter);
    }

    private static void validateRecruiterDetails(Recruiter recruiter)
            throws ValidationException {

        InputValidator.validateRequired(
                recruiter.getDesignation(), "Designation", 100);

        if (!recruiter.getDesignation().matches(
                "[\\p{L}][\\p{L}0-9 &/().'-]*")) {

            throw new ValidationException(
                    "Designation contains invalid characters.");
        }

        validateCompanyId(recruiter.getCompanyId());
    }

    public static void validateAdminCreation(Admin admin)
            throws ValidationException {

        validateUser(admin);

        InputValidator.validatePassword(admin.getPassword());
    }

    public static void validateAdminProfile(Admin admin)
            throws ValidationException {

        validateUser(admin);

        InputValidator.validateId(
                admin.getUserId(), "Admin ID");
    }

    public static void validateCompanyId(Integer companyId)
            throws ValidationException {

        if (companyId != null) {
            InputValidator.validateId(companyId, "Company ID");
        }
    }

    public static void validateAccountStatus(String status)
            throws ValidationException {

        InputValidator.validateChoice(
                status, ACCOUNT_STATUSES, "account status");
    }

    public static void validateApprovalStatus(String status)
            throws ValidationException {

        InputValidator.validateChoice(
                status, APPROVAL_STATUSES, "approval status");
    }

    public static void validatePasswordChange(String oldPassword,
                                              String newPassword,
                                              String confirmPassword)
            throws ValidationException {

        InputValidator.validateRequired(
                oldPassword, "Current password", 64);

        InputValidator.validatePassword(newPassword);

        if (oldPassword.equals(newPassword)) {
            throw new ValidationException(
                    "New password must differ from the current password.");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new ValidationException(
                    "Passwords do not match.");
        }
    }
}
