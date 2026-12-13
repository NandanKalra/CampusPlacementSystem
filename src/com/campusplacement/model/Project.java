package com.campusplacement.model;

import java.time.LocalDate;

public class Project {

    private int projectId;
    private int studentId;

    private String projectTitle;
    private String description;
    private String technologiesUsed;
    private String projectUrl;

    private LocalDate startDate;
    private LocalDate endDate;

    public Project() {
    }

    public Project(int projectId, int studentId,
                   String projectTitle, String description,
                   String technologiesUsed, String projectUrl,
                   LocalDate startDate, LocalDate endDate) {

        this.projectId = projectId;
        this.studentId = studentId;
        this.projectTitle = projectTitle;
        this.description = description;
        this.technologiesUsed = technologiesUsed;
        this.projectUrl = projectUrl;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTechnologiesUsed() {
        return technologiesUsed;
    }

    public void setTechnologiesUsed(String technologiesUsed) {
        this.technologiesUsed = technologiesUsed;
    }

    public String getProjectUrl() {
        return projectUrl;
    }

    public void setProjectUrl(String projectUrl) {
        this.projectUrl = projectUrl;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean isOngoing() {
        return endDate == null;
    }

    @Override
    public String toString() {
        return "Project ID: " + projectId
                + "\nProject Title: " + projectTitle
                + "\nDescription: " + description
                + "\nTechnologies Used: " + technologiesUsed
                + "\nProject URL: "
                + (projectUrl == null || projectUrl.isBlank()
                   ? "N/A" : projectUrl)
                + "\nStart Date: " + startDate
                + "\nEnd Date: "
                + (isOngoing() ? "Ongoing" : endDate.toString());
    }
}