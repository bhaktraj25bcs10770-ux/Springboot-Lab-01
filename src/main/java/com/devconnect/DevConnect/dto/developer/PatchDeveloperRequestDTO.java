package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PATCH /api/v1/developers/{id} : PARTIAL update.
 * Omitted fields and explicit JSON nulls are treated the same way: the stored value is left
 * unchanged (so optional URLs cannot be cleared via PATCH; use PUT for that).
 * Fields that are provided are validated. skillIds, when provided (even empty), replaces the skills.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100)
    private String name;

    @Email
    @Size(max = 255)
    private String email;

    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)")
    private String phoneNumber;

    @Size(min = 1, max = 2000)
    private String bio;

    @URL
    private String githubUrl;

    @URL
    private String linkedInUrl;

    @Min(0)
    @Max(60)
    private Double yearsOfExperience;

    private List<Long> skillIds;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
}
