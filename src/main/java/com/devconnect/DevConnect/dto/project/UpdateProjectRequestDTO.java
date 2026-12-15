package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * PUT /api/v1/projects/{id} : FULL replacement of the editable fields.
 * Omitted/null githubUrl and techStackIds are CLEARED. The owner is fixed at creation
 * and cannot be changed here; id and createdAt are server-controlled.
 */
public class UpdateProjectRequestDTO {

    @NotBlank
    @Size(max = 255)
    private String projectTitle;

    @NotBlank
    @Size(max = 2000)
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
