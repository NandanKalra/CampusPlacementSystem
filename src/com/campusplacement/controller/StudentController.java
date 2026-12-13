package com.campusplacement.controller;

import com.campusplacement.exceptions.ProjectException;
import com.campusplacement.model.*;
import com.campusplacement.service.*;
import com.campusplacement.utility.InputHelper;
import com.campusplacement.utility.ReportExporter;
import com.campusplacement.validation.AccountValidator;
import com.campusplacement.validation.ResumeValidator;

import java.util.List;

public class StudentController {

    private final StudentService studentService =
            new StudentService();

    private final ResumeService resumeService =
            new ResumeService();

    private final CompanyService companyService =
            new CompanyService();

    private final JobService jobService =
            new JobService();

    private final ApplicationService applicationService =
            new ApplicationService();

    private final AuthenticationController authenticationController =
            new AuthenticationController();

    public void showMenu(int studentId) {

        while (true) {

            System.out.println("\n========== STUDENT DASHBOARD ==========");
            System.out.println("1. View Profile");
            System.out.println("2. Edit Profile");
            System.out.println("3. Manage Skills");
            System.out.println("4. Manage Projects");
            System.out.println("5. Manage Resume");
            System.out.println("6. View Companies");
            System.out.println("7. Browse Available Jobs");
            System.out.println("8. Search Jobs");
            System.out.println("9. Sort Jobs");
            System.out.println("10. Check Job Eligibility");
            System.out.println("11. View Eligible Jobs");
            System.out.println("12. Apply for Job");
            System.out.println("13. View My Applications");
            System.out.println("14. View Submitted Resume");
            System.out.println("15. Change Password");
            System.out.println("0. Logout");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 15);

            try {

                switch (choice) {

                    case 1:
                        viewProfile(studentId);
                        break;

                    case 2:
                        editProfile(studentId);
                        break;

                    case 3:
                        manageSkills(studentId);
                        break;

                    case 4:
                        manageProjects(studentId);
                        break;

                    case 5:
                        manageResume(studentId);
                        break;

                    case 6:
                        viewCompanies(studentId);
                        break;

                    case 7:
                        displayRecords(
                                jobService.getAvailableJobs(studentId));
                        break;

                    case 8:
                        searchJobs(studentId);
                        break;

                    case 9:
                        sortJobs(studentId);
                        break;

                    case 10:
                        checkEligibility(studentId);
                        break;

                    case 11:
                        displayRecords(
                                jobService.getEligibleJobs(studentId));
                        break;

                    case 12:
                        applyForJob(studentId);
                        break;

                    case 13:
                        displayRecords(
                                applicationService.getStudentApplications(
                                        studentId));
                        break;

                    case 14:
                        viewSubmittedResume(studentId);
                        break;

                    case 15:
                        authenticationController.changePassword(studentId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("\nError: " + e.getMessage());
            }
        }
    }

    private void viewProfile(int studentId)
            throws ProjectException {

        System.out.println("\n========== STUDENT PROFILE ==========");

        System.out.println(
                studentService.getStudentProfile(studentId));
    }

    private void editProfile(int studentId)
            throws ProjectException {

        Student student =
                studentService.getStudentProfile(studentId);

        System.out.println("\n========== EDIT PROFILE ==========");
        System.out.println(student);

        student.setName(InputHelper.readString(
                "Enter full name: "));

        student.setEmail(InputHelper.readString(
                "Enter email: "));

        student.setContact(InputHelper.readString(
                "Enter contact number: "));

        student.setBranch(InputHelper.selectOption(
                "Select branch:",
                AccountValidator.getBranches()));

        student.setSemester(InputHelper.readInt(
                "Enter semester: ", 1, 12));

        student.setCgpa(InputHelper.readDouble(
                "Enter CGPA: ", 0.0, 10.0));

        if (InputHelper.readConfirmation("Save profile changes")) {

            studentService.updateProfile(studentId, student);

            System.out.println("Profile updated successfully.");
        }
    }

    private void manageSkills(int studentId) {

        while (true) {

            System.out.println("\n========== SKILL MANAGEMENT ==========");
            System.out.println("1. View Skills");
            System.out.println("2. Add Skill");
            System.out.println("3. Update Skill");
            System.out.println("4. Delete Skill");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 4);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                studentService.getSkills(studentId));
                        break;

                    case 2:
                        addSkill(studentId);
                        break;

                    case 3:
                        updateSkill(studentId);
                        break;

                    case 4:
                        deleteSkill(studentId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private Skill readSkillDetails() {

        Skill skill = new Skill();

        skill.setSkillName(InputHelper.readString(
                "Enter skill name: "));

        skill.setProficiencyLevel(InputHelper.selectOption(
                "Select proficiency level:",
                ResumeValidator.getProficiencyLevels()));

        return skill;
    }

    private void addSkill(int studentId)
            throws ProjectException {

        Skill skill = readSkillDetails();

        int skillId = studentService.addSkill(
                studentId, skill);

        System.out.println("Skill added successfully.");
        System.out.println("Skill ID: " + skillId);
    }

    private void updateSkill(int studentId)
            throws ProjectException {

        List<Skill> skills = studentService.getSkills(studentId);

        displayRecords(skills);

        if (skills.isEmpty()) {
            return;
        }

        int skillId = InputHelper.readInt(
                "Enter skill ID: ", 1, Integer.MAX_VALUE);

        Skill skill = readSkillDetails();

        skill.setSkillId(skillId);

        studentService.updateSkill(studentId, skill);

        System.out.println("Skill updated successfully.");
    }

    private void deleteSkill(int studentId)
            throws ProjectException {

        List<Skill> skills = studentService.getSkills(studentId);

        displayRecords(skills);

        if (skills.isEmpty()) {
            return;
        }

        int skillId = InputHelper.readInt(
                "Enter skill ID: ", 1, Integer.MAX_VALUE);

        if (InputHelper.readConfirmation("Delete this skill")) {

            studentService.deleteSkill(studentId, skillId);

            System.out.println("Skill deleted successfully.");
        }
    }

    private void manageProjects(int studentId) {

        while (true) {

            System.out.println("\n========== PROJECT MANAGEMENT ==========");
            System.out.println("1. View Projects");
            System.out.println("2. Add Project");
            System.out.println("3. Update Project");
            System.out.println("4. Delete Project");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 4);

            try {

                switch (choice) {

                    case 1:
                        displayRecords(
                                studentService.getProjects(studentId));
                        break;

                    case 2:
                        addProject(studentId);
                        break;

                    case 3:
                        updateProject(studentId);
                        break;

                    case 4:
                        deleteProject(studentId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private Project readProjectDetails() {

        Project project = new Project();

        project.setProjectTitle(InputHelper.readString(
                "Enter project title: "));

        project.setDescription(InputHelper.readString(
                "Enter project description: "));

        project.setTechnologiesUsed(InputHelper.readString(
                "Enter technologies used: "));

        project.setProjectUrl(InputHelper.readOptionalString(
                "Enter project URL (optional): "));

        project.setStartDate(InputHelper.readDate(
                "Enter start date"));

        project.setEndDate(InputHelper.readOptionalDate(
                "Enter end date"));

        return project;
    }

    private void addProject(int studentId)
            throws ProjectException {

        Project project = readProjectDetails();

        int projectId = studentService.addProject(
                studentId, project);

        System.out.println("Project added successfully.");
        System.out.println("Project ID: " + projectId);
    }

    private void updateProject(int studentId)
            throws ProjectException {

        List<Project> projects =
                studentService.getProjects(studentId);

        displayRecords(projects);

        if (projects.isEmpty()) {
            return;
        }

        int projectId = InputHelper.readInt(
                "Enter project ID: ", 1, Integer.MAX_VALUE);

        Project project = readProjectDetails();

        project.setProjectId(projectId);

        studentService.updateProject(studentId, project);

        System.out.println("Project updated successfully.");
    }

    private void deleteProject(int studentId)
            throws ProjectException {

        List<Project> projects =
                studentService.getProjects(studentId);

        displayRecords(projects);

        if (projects.isEmpty()) {
            return;
        }

        int projectId = InputHelper.readInt(
                "Enter project ID: ", 1, Integer.MAX_VALUE);

        if (InputHelper.readConfirmation("Delete this project")) {

            studentService.deleteProject(studentId, projectId);

            System.out.println("Project deleted successfully.");
        }
    }

    private void manageResume(int studentId) {

        while (true) {

            System.out.println("\n========== RESUME MANAGEMENT ==========");
            System.out.println("1. Create or Edit Resume");
            System.out.println("2. View Resume Details");
            System.out.println("3. Generate Resume");
            System.out.println("4. Export Resume");
            System.out.println("5. Delete Resume");
            System.out.println("0. Back");

            int choice = InputHelper.readInt(
                    "Enter your choice: ", 0, 5);

            try {

                switch (choice) {

                    case 1:
                        saveResume(studentId);
                        break;

                    case 2:
                        System.out.println(
                                resumeService.getResume(studentId));
                        break;

                    case 3:
                        System.out.println(
                                resumeService.generateResume(studentId));
                        break;

                    case 4:
                        exportResume(studentId);
                        break;

                    case 5:
                        deleteResume(studentId);
                        break;

                    case 0:
                        return;
                }

            } catch (ProjectException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void saveResume(int studentId)
            throws ProjectException {

        Resume resume = new Resume();

        if (resumeService.hasResume(studentId)) {

            System.out.println("\nCurrent resume details:");

            System.out.println(
                    resumeService.getResume(studentId));

            System.out.println(
                    "\nEnter updated details. Empty optional fields will be cleared.");
        }

        resume.setResumeTitle(InputHelper.readString(
                "Enter resume title: "));

        resume.setProfessionalSummary(
                InputHelper.readOptionalString(
                        "Enter professional summary: "));

        resume.setLinkedinUrl(InputHelper.readOptionalString(
                "Enter LinkedIn profile URL: "));

        resume.setGithubUrl(InputHelper.readOptionalString(
                "Enter GitHub profile URL: "));

        resume.setAchievements(InputHelper.readOptionalString(
                "Enter achievements: "));

        resume.setAdditionalEducation(
                InputHelper.readOptionalString(
                        "Enter additional education: "));

        resume.setCertifications(InputHelper.readOptionalString(
                "Enter certifications: "));

        resume.setExperience(InputHelper.readOptionalString(
                "Enter experience: "));

        if (InputHelper.readConfirmation("Save resume")) {

            int resumeId = resumeService.saveResume(
                    studentId, resume);

            System.out.println("Resume saved successfully.");
            System.out.println("Resume ID: " + resumeId);
        }
    }

    private void exportResume(int studentId)
            throws ProjectException {

        String content =
                resumeService.generateResume(studentId);

        String filePath =
                ReportExporter.exportResume(studentId, content);

        System.out.println("Resume exported successfully.");
        System.out.println("File: " + filePath);
    }

    private void deleteResume(int studentId)
            throws ProjectException {

        System.out.println(
                "Previously submitted application resumes will remain unchanged.");

        if (InputHelper.readConfirmation("Delete current resume")) {

            resumeService.deleteResume(studentId);

            System.out.println("Resume deleted successfully.");
        }
    }

    private void viewCompanies(int studentId)
            throws ProjectException {

        List<Company> companies =
                companyService.getApprovedCompanies(studentId);

        displayRecords(companies);
    }

    private void searchJobs(int studentId)
            throws ProjectException {

        String keyword = InputHelper.readString(
                "Enter search keyword: ");

        displayRecords(
                jobService.searchJobs(studentId, keyword));
    }

    private void sortJobs(int studentId)
            throws ProjectException {

        System.out.println("\n========== SORT JOBS ==========");
        System.out.println("1. Salary (Highest First)");
        System.out.println("2. Application Deadline");
        System.out.println("0. Back");

        int choice = InputHelper.readInt(
                "Enter your choice: ", 0, 2);

        switch (choice) {

            case 1:
                displayRecords(
                        jobService.sortJobsBySalary(studentId));
                break;

            case 2:
                displayRecords(
                        jobService.sortJobsByDeadline(studentId));
                break;

            case 0:
                return;
        }
    }

    private void checkEligibility(int studentId)
            throws ProjectException {

        List<Job> jobs =
                jobService.getAvailableJobs(studentId);

        displayRecords(jobs);

        if (jobs.isEmpty()) {
            return;
        }

        int jobId = InputHelper.readInt(
                "Enter job ID: ", 1, Integer.MAX_VALUE);

        boolean eligible =
                jobService.checkEligibility(studentId, jobId);

        if (eligible) {
            System.out.println("You are eligible for this job.");
        } else {
            System.out.println(
                    "You do not meet the eligibility requirements "
                    + "or the job is unavailable.");
        }
    }

    private void applyForJob(int studentId)
            throws ProjectException {

        if (!resumeService.hasResume(studentId)) {

            System.out.println(
                    "Please create a resume before applying.");
            return;
        }

        List<Job> jobs =
                jobService.getEligibleJobs(studentId);

        displayRecords(jobs);

        if (jobs.isEmpty()) {
            return;
        }

        int jobId = InputHelper.readInt(
                "Enter job ID: ", 1, Integer.MAX_VALUE);

        System.out.println(
                jobService.getJobDetails(studentId, jobId));

        String coverLetter = InputHelper.readOptionalString(
                "Enter cover letter (optional): ");

        if (InputHelper.readConfirmation("Submit application")) {

            int applicationId =
                    applicationService.applyForJob(
                            studentId, jobId, coverLetter);

            System.out.println("Application submitted successfully.");
            System.out.println("Application ID: " + applicationId);
        }
    }

    private void viewSubmittedResume(int studentId)
            throws ProjectException {

        List<Application> applications =
                applicationService.getStudentApplications(studentId);

        displayRecords(applications);

        if (applications.isEmpty()) {
            return;
        }

        int applicationId = InputHelper.readInt(
                "Enter application ID: ", 1, Integer.MAX_VALUE);

        String resume =
                applicationService.getSubmittedResume(
                        studentId, applicationId);

        System.out.println("\n========== SUBMITTED RESUME ==========");
        System.out.println(resume);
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