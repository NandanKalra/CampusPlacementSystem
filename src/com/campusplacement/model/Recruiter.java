package com.campusplacement.model;

import java.time.LocalDateTime;

public class Recruiter extends User {

    public static final String APPROVAL_PENDING = "PENDING";
    public static final String APPROVAL_APPROVED = "APPROVED";
    public static final String APPROVAL_REJECTED = "REJECTED";

    private String designation;
    private Integer companyId;
    private String approvalStatus;

    public Recruiter() {
        super();
        this.approvalStatus = APPROVAL_PENDING;
    }

    public Recruiter(int userId, String name, String email,
                     String password, String contact,
                     String accountStatus,
                     LocalDateTime createdAt,
                     LocalDateTime updatedAt,
                     String designation, Integer companyId,
                     String approvalStatus) {

        super(userId, name, email, password, contact,
              accountStatus, createdAt, updatedAt);

        this.designation = designation;
        this.companyId = companyId;
        this.approvalStatus = approvalStatus;
    }

    @Override
    public String getRole() {
        return ROLE_RECRUITER;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public boolean isApproved() {
        return APPROVAL_APPROVED.equals(approvalStatus);
    }

    public boolean hasCompany() {
        return companyId != null && companyId > 0;
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nDesignation: " + designation
                + "\nCompany ID: "
                + (hasCompany() ? companyId : "Not Assigned")
                + "\nApproval Status: " + approvalStatus;
    }
}
