package com.campusplacement.model;

import java.time.LocalDateTime;

public class Student extends User {

    private String branch;
    private int semester;
    private double cgpa;

    public Student() {
        super();
    }

    public Student(int userId, String name, String email,
                   String password, String contact,
                   String accountStatus,
                   LocalDateTime createdAt,
                   LocalDateTime updatedAt,
                   String branch, int semester, double cgpa) {

        super(userId, name, email, password, contact,
              accountStatus, createdAt, updatedAt);

        this.branch = branch;
        this.semester = semester;
        this.cgpa = cgpa;
    }

    @Override
    public String getRole() {
        return ROLE_STUDENT;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    @Override
    public String toString() {
        return super.toString()
                + "\nBranch: " + branch
                + "\nSemester: " + semester
                + "\nCGPA: " + cgpa;
    }
}