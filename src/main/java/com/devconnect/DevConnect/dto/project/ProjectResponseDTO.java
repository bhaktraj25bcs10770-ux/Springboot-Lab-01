package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

/** Response for a project: owner as a bounded summary, tech stack as skill names. */
public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private DeveloperSummaryDTO owner;
    private List<String> techStack;
    private int memberCount;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        dto.githubUrl = project.getGithubUrl();
        dto.owner = project.getOwner() == null ? null : DeveloperSummaryDTO.from(project.getOwner());
        dto.techStack = project.getTechStack() == null ? List.of()
                : project.getTechStack().stream().map(s -> s.getName()).sorted().toList();
        dto.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();
        dto.createdAt = project.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public DeveloperSummaryDTO getOwner() { return owner; }
    public void setOwner(DeveloperSummaryDTO owner) { this.owner = owner; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
    public int getMemberCount() { return memberCount; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
