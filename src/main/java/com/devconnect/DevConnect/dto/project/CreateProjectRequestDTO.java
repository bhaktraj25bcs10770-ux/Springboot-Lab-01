package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/** POST /api/v1/projects. The id and createdAt are server-controlled. */
public class CreateProjectRequestDTO {

    @NotBlank
    @Size(max = 255)
    private String projectTitle;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @URL
    private String githubUrl;

    /** ID of an existing developer; becomes the project owner (and an OWNER member). */
    @NotNull
    private Long ownerId;

    /** Optional IDs of existing skills forming the tech stack. */
    private List<Long> techStackIds;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }
}
