package com.campusplacement.model;

import java.time.LocalDateTime;

public class Resume {

    private int resumeId;
    private int studentId;

    private String resumeTitle;
    private String professionalSummary;
    private String linkedinUrl;
    private String githubUrl;
    private String achievements;
    private String additionalEducation;
    private String certifications;
    private String experience;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Resume() {
    }

    public Resume(int resumeId, int studentId,
                  String resumeTitle, String professionalSummary,
                  String linkedinUrl, String githubUrl,
                  String achievements, String additionalEducation,
                  String certifications, String experience,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {

        this.resumeId = resumeId;
        this.studentId = studentId;
        this.resumeTitle = resumeTitle;
        this.professionalSummary = professionalSummary;
        this.linkedinUrl = linkedinUrl;
        this.githubUrl = githubUrl;
        this.achievements = achievements;
        this.additionalEducation = additionalEducation;
        this.certifications = certifications;
        this.experience = experience;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getResumeTitle() {
        return resumeTitle;
    }

    public void setResumeTitle(String resumeTitle) {
        this.resumeTitle = resumeTitle;
    }

    public String getProfessionalSummary() {
        return professionalSummary;
    }

    public void setProfessionalSummary(String professionalSummary) {
        this.professionalSummary = professionalSummary;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getAchievements() {
        return achievements;
    }

    public void setAchievements(String achievements) {
        this.achievements = achievements;
    }

    public String getAdditionalEducation() {
        return additionalEducation;
    }

    public void setAdditionalEducation(String additionalEducation) {
        this.additionalEducation = additionalEducation;
    }

    public String getCertifications() {
        return certifications;
    }

    public void setCertifications(String certifications) {
        this.certifications = certifications;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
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

    private String formatValue(String value) {
        return value == null || value.isBlank()
                ? "N/A" : value;
    }

    @Override
    public String toString() {
        return "Resume ID: " + resumeId
                + "\nStudent ID: " + studentId
                + "\nResume Title: " + resumeTitle
                + "\nProfessional Summary: " + formatValue(professionalSummary)
                + "\nLinkedIn: " + formatValue(linkedinUrl)
                + "\nGitHub: " + formatValue(githubUrl)
                + "\nAchievements: " + formatValue(achievements)
                + "\nAdditional Education: " + formatValue(additionalEducation)
                + "\nCertifications: " + formatValue(certifications)
                + "\nExperience: " + formatValue(experience)
                + "\nLast Updated: " + updatedAt;
    }
}