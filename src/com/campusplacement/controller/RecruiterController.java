package com.campusplacement.controller;

import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.model.*;
import com.campusplacement.service.*;
import com.campusplacement.utility.InputHelper;
import com.campusplacement.validation.PlacementValidator;

import java.util.List;

public class RecruiterController {

    private final RecruiterService recruiterService =
            new RecruiterService();

    private final CompanyService companyService =
            new CompanyService();

    private final JobService jobService =
            new JobService();

    private final ApplicationService applicationService =
            new ApplicationService();

    private final AuthenticationController authenticationController =
            new AuthenticationController();

    public void showMenu(int recruiterId) {

        while (true) {

            System.out.println("\n========== RECRUITER DASHBOARD ==========");
            System.out.println("1. View Profile");
            System.out.println("2. Edit Profile");
            System.out.println("3. Register Company");
            System.out.println("4. Join Existing Company");
            System.out.println("5. View Associated Company");
            System.out.println("6. Edit Company Details");
            System.out.println("7. Create Job Posting");
            System.out.println("8. View My Jobs");
            System.out.println("9. Edit Job Posting");
            System.out.println("10. Close Job Posting");
            System.out.println("11. View All Applicants");
            System.out.println("12. View Applicants by Job");
            System.out.println("13. View Applicant Resume");
            System.out.println("14. Update Application Status");
            System.out.println("15. Change Password");
            System.out.println("0. Logout");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 15);

            try {

                switch (choice) {

                    case 1:
                        viewProfile(recruiterId);
                        break;

                    case 2:
                        editProfile(recruiterId);
                        break;

                    case 3:
                        registerCompany(recruiterId);
                        break;

                    case 4:
                        joinCompany(recruiterId);
                        break;

                    case 5:
                        viewAssociatedCompany(recruiterId);
                        break;

                    case 6:
                        editCompany(recruiterId);
                        break;

                    case 7:
                        createJob(recruiterId);
                        break;

                    case 8:
                        displayRecords(
                                jobService.getJobsByRecruiter(recruiterId));
                        break;

                    case 9:
                        editJob(recruiterId);
                        break;

                    case 10:
                        closeJob(recruiterId);
                        break;

                    case 11:
                        displayRecords(
                                applicationService.getApplicantsForRecruiter(
                                        recruiterId));
                        break;

                    case 12:
                        viewApplicantsByJob(recruiterId);
                        break;

                    case 13:
                        viewApplicantResume(recruiterId);
                        break;

                    case 14:
                        updateApplicationStatus(recruiterId);
                        break;

                    case 15:
                        authenticationController.changePassword(recruiterId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("\nError: " + e.getMessage());
            }
        }
    }

    private void viewProfile(int recruiterId)
            throws ProjectException {

        System.out.println("\n========== RECRUITER PROFILE ==========");

        System.out.println(
                recruiterService.getRecruiterProfile(recruiterId));
    }

    private void editProfile(int recruiterId)
            throws ProjectException {

        Recruiter recruiter =
                recruiterService.getRecruiterProfile(recruiterId);

        System.out.println("\n========== EDIT PROFILE ==========");
        System.out.println(recruiter);

        recruiter.setName(InputHelper.readString(
                "Enter full name: "));

        recruiter.setEmail(InputHelper.readString(
                "Enter email: "));

        recruiter.setContact(InputHelper.readString(
                "Enter contact number: "));

        recruiter.setDesignation(InputHelper.readString(
                "Enter designation: "));

        if (InputHelper.readConfirmation("Save profile changes")) {

            recruiterService.updateProfile(recruiterId, recruiter);

            System.out.println("Profile updated successfully.");
        }
    }

    private Company readCompanyDetails() {

        Company company = new Company();

        company.setCompanyName(InputHelper.readString(
                "Enter company name: "));

        company.setIndustry(InputHelper.readString(
                "Enter industry: "));

        company.setWebsite(InputHelper.readOptionalString(
                "Enter company website (optional): "));

        company.setDescription(InputHelper.readOptionalString(
                "Enter company description (optional): "));

        company.setLocation(InputHelper.readString(
                "Enter company location: "));

        company.setContactEmail(InputHelper.readString(
                "Enter company email: "));

        company.setContactNumber(InputHelper.readString(
                "Enter company contact number: "));

        return company;
    }

    private void registerCompany(int recruiterId)
            throws ProjectException {

        Recruiter recruiter =
                recruiterService.getRecruiterProfile(recruiterId);

        if (recruiter.hasCompany()) {

            System.out.println(
                    "You are already associated with a company.");
            return;
        }

        System.out.println("\n========== REGISTER COMPANY ==========");

        Company company = readCompanyDetails();

        if (InputHelper.readConfirmation("Register this company")) {

            int companyId = companyService.registerCompany(
                    recruiterId, company);

            System.out.println("Company registered successfully.");
            System.out.println("Company ID: " + companyId);
            System.out.println("Approval Status: PENDING");
            System.out.println("Administrator approval is required.");
        }
    }

    private void joinCompany(int recruiterId)
            throws ProjectException {

        List<Company> companies =
                companyService.getApprovedCompanies(recruiterId);

        System.out.println("\n========== APPROVED COMPANIES ==========");

        displayRecords(companies);

        if (companies.isEmpty()) {
            return;
        }

        int companyId = InputHelper.readInt(
                "Enter company ID: ", 1, Integer.MAX_VALUE);

        if (InputHelper.readConfirmation("Join this company")) {

            recruiterService.joinCompany(recruiterId, companyId);

            System.out.println("Company association successful.");
            System.out.println(
                    "Recruiter approval is required before posting jobs.");
        }
    }

    private void viewAssociatedCompany(int recruiterId)
            throws ProjectException {

        System.out.println("\n========== ASSOCIATED COMPANY ==========");

        System.out.println(
                recruiterService.getAssociatedCompany(recruiterId));
    }

    private void editCompany(int recruiterId)
            throws ProjectException {

        Company existingCompany =
                recruiterService.getAssociatedCompany(recruiterId);

        System.out.println("\n========== EDIT COMPANY ==========");
        System.out.println(existingCompany);

        Company updatedCompany = readCompanyDetails();

        updatedCompany.setCompanyId(
                existingCompany.getCompanyId());

        if (InputHelper.readConfirmation("Save company changes")) {

            companyService.updateCompany(
                    recruiterId, updatedCompany);

            System.out.println("Company updated successfully.");
            System.out.println("Approval Status: PENDING");
            System.out.println("Fresh administrator approval is required.");
        }
    }

    private Job readJobDetails() {

        Job job = new Job();

        job.setJobTitle(InputHelper.readString(
                "Enter job title: "));

        job.setJobDescription(InputHelper.readString(
                "Enter job description: "));

        job.setLocation(InputHelper.readString(
                "Enter job location: "));

        job.setEmploymentType(InputHelper.selectOption(
                "Select employment type:",
                PlacementValidator.getEmploymentTypes()));

        job.setRequiredSkills(InputHelper.readOptionalString(
                "Enter required skills (comma-separated, optional): "));

        job.setMinimumCgpa(InputHelper.readDouble(
                "Enter minimum CGPA: ", 0.0, 10.0));

        job.setMinimumSemester(InputHelper.readInt(
                "Enter minimum semester: ", 1, 12));

        job.setMaximumSemester(InputHelper.readInt(
                "Enter maximum semester: ",
                job.getMinimumSemester(), 12));

        job.setVacancies(InputHelper.readInt(
                "Enter number of vacancies: ",
                1, Integer.MAX_VALUE));

        job.setMinimumSalary(InputHelper.readDouble(
                "Enter minimum salary (INR): ",
                0.0, 9999999999.99));

        job.setMaximumSalary(InputHelper.readDouble(
                "Enter maximum salary (INR): ",
                job.getMinimumSalary(), 9999999999.99));

        job.setApplicationDeadline(InputHelper.readDate(
                "Enter application deadline"));

        return job;
    }

    private void createJob(int recruiterId)
            throws ProjectException {

        Recruiter recruiter =
                recruiterService.getRecruiterProfile(recruiterId);

        if (!recruiter.isApproved() || !recruiter.hasCompany()) {

            System.out.println(
                    "An approved recruiter account and company are required.");
            return;
        }

        Company company =
                recruiterService.getAssociatedCompany(recruiterId);

        if (!company.isApproved()) {

            System.out.println("Your company is not approved.");
            return;
        }

        System.out.println("\n========== CREATE JOB ==========");

        Job job = readJobDetails();

        if (InputHelper.readConfirmation("Create this job posting")) {

            int jobId = jobService.createJob(recruiterId, job);

            System.out.println("Job created successfully.");
            System.out.println("Job ID: " + jobId);
            System.out.println("Approval Status: PENDING");
            System.out.println("Awaiting administrator approval.");
        }
    }

    private void editJob(int recruiterId)
            throws ProjectException {

        List<Job> jobs =
                jobService.getJobsByRecruiter(recruiterId);

        displayRecords(jobs);

        if (jobs.isEmpty()) {
            return;
        }

        int jobId = InputHelper.readInt(
                "Enter job ID: ", 1, Integer.MAX_VALUE);

        Job existingJob = jobService.getJobDetails(
                recruiterId, jobId);

        if (!existingJob.isOpen()) {

            System.out.println("Closed jobs cannot be edited.");
            return;
        }

        System.out.println("\n========== EDIT JOB ==========");
        System.out.println(existingJob);

        Job updatedJob = readJobDetails();

        updatedJob.setJobId(jobId);

        if (InputHelper.readConfirmation("Save job changes")) {

            jobService.updateJob(recruiterId, updatedJob);

            System.out.println("Job updated successfully.");
            System.out.println("Approval Status: PENDING");
            System.out.println("Fresh administrator approval is required.");
        }
    }

    private void closeJob(int recruiterId)
            throws ProjectException {

        List<Job> jobs =
                jobService.getJobsByRecruiter(recruiterId);

        displayRecords(jobs);

        if (jobs.isEmpty()) {
            return;
        }

        int jobId = InputHelper.readInt(
                "Enter job ID: ", 1, Integer.MAX_VALUE);

        System.out.println(
                jobService.getJobDetails(recruiterId, jobId));

        if (InputHelper.readConfirmation("Close this job")) {

            jobService.closeJob(recruiterId, jobId);

            System.out.println("Job closed successfully.");
        }
    }

    private void viewApplicantsByJob(int recruiterId)
            throws ProjectException {

        List<Job> jobs =
                jobService.getJobsByRecruiter(recruiterId);

        displayRecords(jobs);

        if (jobs.isEmpty()) {
            return;
        }

        int jobId = InputHelper.readInt(
                "Enter job ID: ", 1, Integer.MAX_VALUE);

        List<Application> applications =
                applicationService.getApplicantsForRecruiter(
                        recruiterId, jobId);

        System.out.println("\n========== JOB APPLICANTS ==========");

        displayRecords(applications);
    }

    private void viewApplicantResume(int recruiterId)
            throws ProjectException {

        List<Application> applications =
                applicationService.getApplicantsForRecruiter(
                        recruiterId);

        displayRecords(applications);

        if (applications.isEmpty()) {
            return;
        }

        int applicationId = InputHelper.readInt(
                "Enter application ID: ", 1, Integer.MAX_VALUE);

        String resume = applicationService.getSubmittedResume(
                recruiterId, applicationId);

        System.out.println("\n========== APPLICANT RESUME ==========");
        System.out.println(resume);
    }

    private void updateApplicationStatus(int recruiterId)
            throws ProjectException {

        List<Application> applications =
                applicationService.getApplicantsForRecruiter(
                        recruiterId);

        displayRecords(applications);

        if (applications.isEmpty()) {
            return;
        }

        int applicationId = InputHelper.readInt(
                "Enter application ID: ", 1, Integer.MAX_VALUE);

        Application application =
                applicationService.getApplicationDetails(
                        recruiterId, applicationId);

        System.out.println(application);

        if (application.isFinalized()) {

            System.out.println(
                    "Finalized applications cannot be modified.");
            return;
        }

        String[] availableStatuses;

        switch (application.getApplicationStatus()) {

            case Application.STATUS_APPLIED:

                availableStatuses = new String[]{
                        Application.STATUS_UNDER_REVIEW,
                        Application.STATUS_SHORTLISTED,
                        Application.STATUS_REJECTED
                };

                break;

            case Application.STATUS_UNDER_REVIEW:

                availableStatuses = new String[]{
                        Application.STATUS_SHORTLISTED,
                        Application.STATUS_REJECTED
                };

                break;

            case Application.STATUS_SHORTLISTED:

                availableStatuses = new String[]{
                        Application.STATUS_SELECTED,
                        Application.STATUS_REJECTED
                };

                break;

            default:

                System.out.println(
                        "No status changes are available.");
                return;
        }

        String newStatus = InputHelper.selectOption(
                "Select new application status:",
                availableStatuses);

        if (InputHelper.readConfirmation("Update application status")) {

            applicationService.updateApplicationStatus(
                    recruiterId,
                    applicationId,
                    newStatus);

            System.out.println(
                    "Application status updated successfully.");

            System.out.println("New Status: " + newStatus);
        }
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