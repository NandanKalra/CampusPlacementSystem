package com.campusplacement.model;

public class Skill {

    public static final String LEVEL_BEGINNER = "BEGINNER";
    public static final String LEVEL_INTERMEDIATE = "INTERMEDIATE";
    public static final String LEVEL_ADVANCED = "ADVANCED";
    public static final String LEVEL_EXPERT = "EXPERT";

    private int skillId;
    private int studentId;
    private String skillName;
    private String proficiencyLevel;

    public Skill() {
        this.proficiencyLevel = LEVEL_BEGINNER;
    }

    public Skill(int skillId, int studentId,
                 String skillName, String proficiencyLevel) {

        this.skillId = skillId;
        this.studentId = studentId;
        this.skillName = skillName;
        this.proficiencyLevel = proficiencyLevel;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(String proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    @Override
    public String toString() {
        return "Skill ID: " + skillId
                + "\nSkill Name: " + skillName
                + "\nProficiency Level: " + proficiencyLevel;
    }
}