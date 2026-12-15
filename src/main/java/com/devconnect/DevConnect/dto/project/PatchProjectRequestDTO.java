package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PATCH /api/v1/projects/{id} : PARTIAL update.
 * Omitted fields and explicit JSON nulls both leave the stored value unchanged.
 * techStackIds, when provided (even empty), replaces the tech stack.
 */
public class PatchProjectRequestDTO {

    @Size(min = 1, max = 255)
    private String projectTitle;

    @Size(min = 1, max = 2000)
    private String description;

    @URL
    private String githubUrl;

    private List<Long> techStackIds;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }
}
