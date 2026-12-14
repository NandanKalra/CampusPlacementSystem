package com.campusplacement.model;

import java.time.LocalDateTime;

public class Application {

    public static final String STATUS_APPLIED = "APPLIED";
    public static final String STATUS_UNDER_REVIEW = "UNDER_REVIEW";
    public static final String STATUS_SHORTLISTED = "SHORTLISTED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_SELECTED = "SELECTED";

    private int applicationId;
    private int studentId;
    private int jobId;

    private String resumeSnapshot;
    private String coverLetter;
    private String applicationStatus;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;

    public Application() {
        this.applicationStatus = STATUS_APPLIED;
    }

    public Application(int applicationId, int studentId,
                       int jobId, String resumeSnapshot,
                       String coverLetter, String applicationStatus,
                       LocalDateTime appliedAt,
                       LocalDateTime updatedAt) {

        this.applicationId = applicationId;
        this.studentId = studentId;
        this.jobId = jobId;
        this.resumeSnapshot = resumeSnapshot;
        this.coverLetter = coverLetter;
        this.applicationStatus = applicationStatus;
        this.appliedAt = appliedAt;
        this.updatedAt = updatedAt;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getResumeSnapshot() {
        return resumeSnapshot;
    }

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isSelected() {
        return STATUS_SELECTED.equals(applicationStatus);
    }

    public boolean isRejected() {
        return STATUS_REJECTED.equals(applicationStatus);
    }

    public boolean isFinalized() {
        return isSelected() || isRejected();
    }

    @Override
    public String toString() {
        return "Application ID: " + applicationId
                + "\nStudent ID: " + studentId
                + "\nJob ID: " + jobId
                + "\nCover Letter: "
                + (coverLetter == null || coverLetter.isBlank()
                   ? "N/A" : coverLetter)
                + "\nApplication Status: " + applicationStatus
                + "\nApplied At: " + appliedAt
                + "\nLast Updated: " + updatedAt;
    }
}