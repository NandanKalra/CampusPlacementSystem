package com.campusplacement.controller;

import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.model.*;
import com.campusplacement.service.*;
import com.campusplacement.utility.InputHelper;
import com.campusplacement.utility.ReportExporter;
import com.campusplacement.validation.AccountValidator;

import java.util.List;
import java.util.Map;

public class AdminController {

    private final AdminService adminService =
            new AdminService();

    private final CompanyService companyService =
            new CompanyService();

    private final ApplicationService applicationService =
            new ApplicationService();

    private final ReportService reportService =
            new ReportService();

    private final AuthenticationController authenticationController =
            new AuthenticationController();

    public void showMenu(int adminId) {

        while (true) {

            System.out.println("\n========== ADMIN DASHBOARD ==========");
            System.out.println("1. View Profile");
            System.out.println("2. Manage Students");
            System.out.println("3. Manage Recruiters");
            System.out.println("4. Manage Companies");
            System.out.println("5. Manage Job Postings");
            System.out.println("6. Manage User Accounts");
            System.out.println("7. View Applications");
            System.out.println("8. Placement Reports");
            System.out.println("9. Create Administrator");
            System.out.println("10. Change Password");
            System.out.println("0. Logout");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 10);

            try {

                switch (choice) {

                    case 1:
                        System.out.println(
                                adminService.getAdminProfile(adminId));
                        break;

                    case 2:
                        manageStudents(adminId);
                        break;

                    case 3:
                        manageRecruiters(adminId);
                        break;

                    case 4:
                        manageCompanies(adminId);
                        break;

                    case 5:
                        manageJobs(adminId);
                        break;

                    case 6:
                        manageAccounts(adminId);
                        break;

                    case 7:
                        viewApplications(adminId);
                        break;

                    case 8:
                        manageReports(adminId);
                        break;

                    case 9:
                        authenticationController.createAdmin(adminId);
                        break;

                    case 10:
                        authenticationController.changePassword(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("\nError: " + e.getMessage());
            }
        }
    }

    private void manageStudents(int adminId) {

        while (true) {

            System.out.println("\n========== STUDENT MANAGEMENT ==========");
            System.out.println("1. View All Students");
            System.out.println("2. View Students by Branch");
            System.out.println("3. View Branch-wise Student Count");
            System.out.println("4. View Placed Students");
            System.out.println("5. View Unplaced Students");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 5);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                adminService.getAllStudents(adminId));
                        break;

                    case 2:

                        String branch = InputHelper.selectOption(
                                "Select branch:",
                                AccountValidator.getBranches());

                        displayRecords(
                                adminService.getStudentsByBranch(
                                        adminId, branch));
                        break;

                    case 3:
                        displayStatistics(
                                reportService.getBranchWiseStudentCount(
                                        adminId));
                        break;

                    case 4:
                        displayRecords(
                                reportService.getPlacedStudents(adminId));
                        break;

                    case 5:
                        displayRecords(
                                reportService.getUnplacedStudents(adminId));
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void manageRecruiters(int adminId) {

        while (true) {

            System.out.println("\n========== RECRUITER MANAGEMENT ==========");
            System.out.println("1. View All Recruiters");
            System.out.println("2. View Pending Recruiters");
            System.out.println("3. Approve or Reject Recruiter");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 3);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                adminService.getAllRecruiters(adminId));
                        break;

                    case 2:
                        displayRecords(
                                adminService.getPendingRecruiters(adminId));
                        break;

                    case 3:
                        updateRecruiterApproval(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void updateRecruiterApproval(int adminId)
            throws ProjectException {

        List<Recruiter> recruiters =
                adminService.getAllRecruiters(adminId);

        displayRecords(recruiters);

        if (recruiters.isEmpty()) {
            return;
        }

        int recruiterId = InputHelper.readInt(
                "Enter recruiter ID: ", 1, Integer.MAX_VALUE);

        String status = selectApprovalDecision();

        if (InputHelper.readConfirmation("Confirm recruiter decision")) {

            adminService.updateRecruiterApproval(
                    adminId, recruiterId, status);

            System.out.println(
                    "Recruiter approval status updated successfully.");

            System.out.println("New Status: " + status);
        }
    }

    private void manageCompanies(int adminId) {

        while (true) {

            System.out.println("\n========== COMPANY MANAGEMENT ==========");
            System.out.println("1. View All Companies");
            System.out.println("2. View Pending Companies");
            System.out.println("3. Approve or Reject Company");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 3);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                companyService.getAllCompanies(adminId));
                        break;

                    case 2:
                        displayRecords(
                                companyService.getPendingCompanies(adminId));
                        break;

                    case 3:
                        updateCompanyApproval(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void updateCompanyApproval(int adminId)
            throws ProjectException {

        List<Company> companies =
                companyService.getAllCompanies(adminId);

        displayRecords(companies);

        if (companies.isEmpty()) {
            return;
        }

        int companyId = InputHelper.readInt(
                "Enter company ID: ", 1, Integer.MAX_VALUE);

        String status = selectApprovalDecision();

        if (InputHelper.readConfirmation("Confirm company decision")) {

            adminService.updateCompanyApproval(
                    adminId, companyId, status);

            System.out.println(
                    "Company approval status updated successfully.");

            System.out.println("New Status: " + status);
        }
    }

    private void manageJobs(int adminId) {

        while (true) {

            System.out.println("\n========== JOB MANAGEMENT ==========");
            System.out.println("1. View All Jobs");
            System.out.println("2. View Pending Jobs");
            System.out.println("3. Approve or Reject Job");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 3);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                adminService.getAllJobs(adminId));
                        break;

                    case 2:
                        displayRecords(
                                adminService.getPendingJobs(adminId));
                        break;

                    case 3:
                        updateJobApproval(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void updateJobApproval(int adminId)
            throws ProjectException {

        List<Job> jobs = adminService.getAllJobs(adminId);

        displayRecords(jobs);

        if (jobs.isEmpty()) {
            return;
        }

        int jobId = InputHelper.readInt(
                "Enter job ID: ", 1, Integer.MAX_VALUE);

        String status = selectApprovalDecision();

        if (InputHelper.readConfirmation("Confirm job decision")) {

            adminService.updateJobApproval(
                    adminId, jobId, status);

            System.out.println(
                    "Job approval status updated successfully.");

            System.out.println("New Status: " + status);
        }
    }

    private void manageAccounts(int adminId) {

        while (true) {

            System.out.println("\n========== ACCOUNT MANAGEMENT ==========");
            System.out.println("1. View Student Accounts");
            System.out.println("2. View Recruiter Accounts");
            System.out.println("3. Suspend Account");
            System.out.println("4. Reactivate Account");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 4);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                adminService.getAllStudents(adminId));
                        break;

                    case 2:
                        displayRecords(
                                adminService.getAllRecruiters(adminId));
                        break;

                    case 3:
                        suspendAccount(adminId);
                        break;

                    case 4:
                        reactivateAccount(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void suspendAccount(int adminId)
            throws ProjectException {

        int userId = InputHelper.readInt(
                "Enter user ID to suspend: ",
                1, Integer.MAX_VALUE);

        if (InputHelper.readConfirmation("Suspend this account")) {

            adminService.suspendAccount(adminId, userId);

            System.out.println("Account suspended successfully.");
        }
    }

    private void reactivateAccount(int adminId)
            throws ProjectException {

        int userId = InputHelper.readInt(
                "Enter user ID to reactivate: ",
                1, Integer.MAX_VALUE);

        if (InputHelper.readConfirmation("Reactivate this account")) {

            adminService.reactivateAccount(adminId, userId);

            System.out.println("Account reactivated successfully.");
        }
    }

    private void viewApplications(int adminId) {

        while (true) {

            System.out.println("\n========== APPLICATION MANAGEMENT ==========");
            System.out.println("1. View All Applications");
            System.out.println("2. View Applications by Status");
            System.out.println("3. View Application Details");
            System.out.println("4. View Submitted Resume");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 4);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                applicationService.getAllApplications(
                                        adminId));
                        break;

                    case 2:

                        String status = InputHelper.selectOption(
                                "Select application status:",
                                new String[]{
                                        Application.STATUS_APPLIED,
                                        Application.STATUS_UNDER_REVIEW,
                                        Application.STATUS_SHORTLISTED,
                                        Application.STATUS_REJECTED,
                                        Application.STATUS_SELECTED
                                });

                        displayRecords(
                                applicationService.getApplicationsByStatus(
                                        adminId, status));
                        break;

                    case 3:
                        viewApplicationDetails(adminId);
                        break;

                    case 4:
                        viewSubmittedResume(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void viewApplicationDetails(int adminId)
            throws ProjectException {

        int applicationId = InputHelper.readInt(
                "Enter application ID: ", 1, Integer.MAX_VALUE);

        System.out.println(
                applicationService.getApplicationDetails(
                        adminId, applicationId));
    }

    private void viewSubmittedResume(int adminId)
            throws ProjectException {

        int applicationId = InputHelper.readInt(
                "Enter application ID: ", 1, Integer.MAX_VALUE);

        System.out.println("\n========== SUBMITTED RESUME ==========");

        System.out.println(
                applicationService.getSubmittedResume(
                        adminId, applicationId));
    }

    private void manageReports(int adminId) {

        while (true) {

            System.out.println("\n========== PLACEMENT REPORTS ==========");
            System.out.println("1. Dashboard Statistics");
            System.out.println("2. Branch-wise Student Count");
            System.out.println("3. Branch-wise Placement Count");
            System.out.println("4. Application Statistics");
            System.out.println("5. Overall Placement Percentage");
            System.out.println("6. Generate Complete Placement Report");
            System.out.println("7. Export Placement Report");
            System.out.println("8. Export Statistics as CSV");
            System.out.println("9. Export Student Records as CSV");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 9);

            try {

                switch (choice) {

                    case 1:
                        displayStatistics(
                                reportService.getDashboardStatistics(
                                        adminId));
                        break;

                    case 2:
                        displayStatistics(
                                reportService.getBranchWiseStudentCount(
                                        adminId));
                        break;

                    case 3:
                        displayStatistics(
                                reportService.getBranchWisePlacementCount(
                                        adminId));
                        break;

                    case 4:
                        displayStatistics(
                                reportService.getApplicationStatistics(
                                        adminId));
                        break;

                    case 5:
                        System.out.println(
                                "Overall Placement Percentage: "
                                + reportService.getPlacementPercentage(
                                        adminId)
                                + "%");
                        break;

                    case 6:
                        System.out.println(
                                reportService.generatePlacementReport(
                                        adminId));
                        break;

                    case 7:
                        exportPlacementReport(adminId);
                        break;

                    case 8:
                        exportStatistics(adminId);
                        break;

                    case 9:
                        exportStudentRecords(adminId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void exportPlacementReport(int adminId)
            throws ProjectException {

        String report =
                reportService.generatePlacementReport(adminId);

        String filePath =
                ReportExporter.exportPlacementReport(report);

        System.out.println("Placement report exported successfully.");
        System.out.println("File: " + filePath);
    }

    private void exportStatistics(int adminId)
            throws ProjectException {

        System.out.println("\n========== EXPORT STATISTICS ==========");
        System.out.println("1. Dashboard Statistics");
        System.out.println("2. Branch-wise Student Count");
        System.out.println("3. Branch-wise Placement Count");
        System.out.println("4. Application Statistics");
        System.out.println("0. Back");

        int choice = InputHelper.readInt(
                "Enter your choice: ", 0, 4);

        Map<String, Integer> statistics;
        String reportName;

        switch (choice) {

            case 1:

                statistics =
                        reportService.getDashboardStatistics(adminId);

                reportName = "Dashboard_Statistics";
                break;

            case 2:

                statistics =
                        reportService.getBranchWiseStudentCount(adminId);

                reportName = "Branch_Wise_Student_Count";
                break;

            case 3:

                statistics =
                        reportService.getBranchWisePlacementCount(adminId);

                reportName = "Branch_Wise_Placement_Count";
                break;

            case 4:

                statistics =
                        reportService.getApplicationStatistics(adminId);

                reportName = "Application_Statistics";
                break;

            default:
                return;
        }

        String filePath = ReportExporter.exportStatistics(
                reportName, statistics);

        System.out.println("Statistics exported successfully.");
        System.out.println("File: " + filePath);
    }

    private void exportStudentRecords(int adminId)
            throws ProjectException {

        System.out.println("\n========== EXPORT STUDENT RECORDS ==========");
        System.out.println("1. All Students");
        System.out.println("2. Placed Students");
        System.out.println("3. Unplaced Students");
        System.out.println("0. Back");

        int choice = InputHelper.readInt(
                "Enter your choice: ", 0, 3);

        List<Student> students;
        String reportName;

        switch (choice) {

            case 1:

                students = adminService.getAllStudents(adminId);
                reportName = "All_Students";
                break;

            case 2:

                students = reportService.getPlacedStudents(adminId);
                reportName = "Placed_Students";
                break;

            case 3:

                students = reportService.getUnplacedStudents(adminId);
                reportName = "Unplaced_Students";
                break;

            default:
                return;
        }

        String filePath = ReportExporter.exportStudentReport(
                reportName, students);

        System.out.println("Student records exported successfully.");
        System.out.println("File: " + filePath);
    }

    private String selectApprovalDecision() {

        return InputHelper.selectOption(
                "Select approval decision:",
                new String[]{"APPROVED", "REJECTED"});
    }

    private void displayStatistics(Map<String, Integer> statistics) {

        System.out.println("\n----------------------------------------");

        for (Map.Entry<String, Integer> entry
                : statistics.entrySet()) {

            System.out.printf(
                    "%-30s : %d%n",
                    entry.getKey(),
                    entry.getValue());
        }

        System.out.println("----------------------------------------");
    }

    private <T> void displayRecords(List<T> records) {

        if (records.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (T record : records) {

            System.out.println("\n----------------------------------------");
            System.out.println(record);
        }

        System.out.println("----------------------------------------");
        System.out.println("Total records: " + records.size());
    }
}