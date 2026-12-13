package com.campusplacement.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Job {

    public static final String APPROVAL_PENDING = "PENDING";
    public static final String APPROVAL_APPROVED = "APPROVED";
    public static final String APPROVAL_REJECTED = "REJECTED";

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";

    private int jobId;
    private int companyId;
    private int recruiterId;

    private String jobTitle;
    private String jobDescription;
    private String location;
    private String employmentType;
    private String requiredSkills;

    private double minimumCgpa;
    private int minimumSemester;
    private int maximumSemester;
    private int vacancies;

    private double minimumSalary;
    private double maximumSalary;

    private LocalDate applicationDeadline;

    private String approvalStatus;
    private String jobStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Job() {
        this.approvalStatus = APPROVAL_PENDING;
        this.jobStatus = STATUS_OPEN;
    }

    public Job(int jobId, int companyId, int recruiterId,
               String jobTitle, String jobDescription,
               String location, String employmentType,
               String requiredSkills, double minimumCgpa,
               int minimumSemester, int maximumSemester,
               int vacancies, double minimumSalary,
               double maximumSalary, LocalDate applicationDeadline,
               String approvalStatus, String jobStatus,
               LocalDateTime createdAt, LocalDateTime updatedAt) {

        this.jobId = jobId;
        this.companyId = companyId;
        this.recruiterId = recruiterId;
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.location = location;
        this.employmentType = employmentType;
        this.requiredSkills = requiredSkills;
        this.minimumCgpa = minimumCgpa;
        this.minimumSemester = minimumSemester;
        this.maximumSemester = maximumSemester;
        this.vacancies = vacancies;
        this.minimumSalary = minimumSalary;
        this.maximumSalary = maximumSalary;
        this.applicationDeadline = applicationDeadline;
        this.approvalStatus = approvalStatus;
        this.jobStatus = jobStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getRecruiterId() {
        return recruiterId;
    }

    public void setRecruiterId(int recruiterId) {
        this.recruiterId = recruiterId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    public double getMinimumCgpa() {
        return minimumCgpa;
    }

    public void setMinimumCgpa(double minimumCgpa) {
        this.minimumCgpa = minimumCgpa;
    }

    public int getMinimumSemester() {
        return minimumSemester;
    }

    public void setMinimumSemester(int minimumSemester) {
        this.minimumSemester = minimumSemester;
    }

    public int getMaximumSemester() {
        return maximumSemester;
    }

    public void setMaximumSemester(int maximumSemester) {
        this.maximumSemester = maximumSemester;
    }

    public int getVacancies() {
        return vacancies;
    }

    public void setVacancies(int vacancies) {
        this.vacancies = vacancies;
    }

    public double getMinimumSalary() {
        return minimumSalary;
    }

    public void setMinimumSalary(double minimumSalary) {
        this.minimumSalary = minimumSalary;
    }

    public double getMaximumSalary() {
        return maximumSalary;
    }

    public void setMaximumSalary(double maximumSalary) {
        this.maximumSalary = maximumSalary;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getJobStatus() {
        return jobStatus;
    }

    public void setJobStatus(String jobStatus) {
        this.jobStatus = jobStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isApproved() {
        return APPROVAL_APPROVED.equals(approvalStatus);
    }

    public boolean isOpen() {
        return STATUS_OPEN.equals(jobStatus);
    }

    public boolean isExpired() {
        return applicationDeadline != null
                && applicationDeadline.isBefore(LocalDate.now());
    }

    public boolean isAvailable() {
        return isApproved()
                && isOpen()
                && applicationDeadline != null
                && !isExpired()
                && vacancies > 0;
    }

    @Override
    public String toString() {
        return "Job ID: " + jobId
                + "\nCompany ID: " + companyId
                + "\nRecruiter ID: " + recruiterId
                + "\nJob Title: " + jobTitle
                + "\nDescription: " + jobDescription
                + "\nLocation: " + location
                + "\nEmployment Type: " + employmentType
                + "\nRequired Skills: "
                + (requiredSkills == null || requiredSkills.isBlank()
                   ? "None" : requiredSkills)
                + "\nMinimum CGPA: " + minimumCgpa
                + "\nSemester Range: " + minimumSemester
                + " - " + maximumSemester
                + "\nVacancies: " + vacancies
                + "\nSalary Range: " + minimumSalary
                + " - " + maximumSalary
                + "\nApplication Deadline: " + applicationDeadline
                + "\nApproval Status: " + approvalStatus
                + "\nJob Status: " + jobStatus;
    }
}