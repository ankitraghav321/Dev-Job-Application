package com.ankit.jobportal.dto.user;

public class SkillResponse {

    private String name;
    private String experienceLevel;
    private String yearsOfExperience;

    public SkillResponse() {
    }

    public SkillResponse(
            String name,
            String experienceLevel,
            String yearsOfExperience) {
        this.name = name;
        this.experienceLevel = experienceLevel;
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(String yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
}