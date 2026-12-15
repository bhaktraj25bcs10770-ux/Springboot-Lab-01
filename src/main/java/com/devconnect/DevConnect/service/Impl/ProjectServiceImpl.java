package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findByTechStackSkillName(skill.trim())
                .stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", request.getOwnerId()));

        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getProjectTitle())) {
            throw new DuplicateResourceException("This owner already has a project with that title");
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(resolveSkills(request.getTechStackIds()));
        // the owner is also recorded as an OWNER member (cascades on save)
        project.addMembers(List.of(new ProjectMember(owner, project, ProjectMemberRole.OWNER)));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        checkTitleNotDuplicate(project, request.getProjectTitle());

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStackIds()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO patchProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        if (request.getProjectTitle() != null) {
            checkTitleNotDuplicate(project, request.getProjectTitle());
        }

        // null (omitted or explicit null) => leave the stored value unchanged
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getTechStackIds() != null) {
            project.setTechStack(resolveSkills(request.getTechStackIds()));
        }

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private void checkTitleNotDuplicate(Project project, String newTitle) {
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                project.getOwner().getDeveloperId(), newTitle, project.getProjectId())) {
            throw new DuplicateResourceException("This owner already has a project with that title");
        }
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        List<Long> distinctIds = List.copyOf(new LinkedHashSet<>(skillIds));
        List<Skill> skills = skillRepository.findAllById(distinctIds);
        if (skills.size() != distinctIds.size()) {
            for (Long id : distinctIds) {
                if (skills.stream().noneMatch(s -> s.getId().equals(id))) {
                    throw new ResourceNotFoundException("Skill", "id", id);
                }
            }
        }
        return skills;
    }
}