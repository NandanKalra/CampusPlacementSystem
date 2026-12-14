package com.campusplacement.model;

import java.time.LocalDateTime;

public class Company {

    public static final String APPROVAL_PENDING = "PENDING";
    public static final String APPROVAL_APPROVED = "APPROVED";
    public static final String APPROVAL_REJECTED = "REJECTED";

    private int companyId;
    private String companyName;
    private String industry;
    private String website;
    private String description;
    private String location;
    private String contactEmail;
    private String contactNumber;
    private String approvalStatus;
    private LocalDateTime createdAt;

    public Company() {
        this.approvalStatus = APPROVAL_PENDING;
    }

    public Company(int companyId, String companyName,
                   String industry, String website,
                   String description, String location,
                   String contactEmail, String contactNumber,
                   String approvalStatus, LocalDateTime createdAt) {

        this.companyId = companyId;
        this.companyName = companyName;
        this.industry = industry;
        this.website = website;
        this.description = description;
        this.location = location;
        this.contactEmail = contactEmail;
        this.contactNumber = contactNumber;
        this.approvalStatus = approvalStatus;
        this.createdAt = createdAt;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isApproved() {
        return APPROVAL_APPROVED.equals(approvalStatus);
    }

    @Override
    public String toString() {
        return "Company ID: " + companyId
                + "\nCompany Name: " + companyName
                + "\nIndustry: " + industry
                + "\nWebsite: " + (website == null ? "N/A" : website)
                + "\nDescription: " + (description == null ? "N/A" : description)
                + "\nLocation: " + location
                + "\nContact Email: " + contactEmail
                + "\nContact Number: " + contactNumber
                + "\nApproval Status: " + approvalStatus;
    }
}