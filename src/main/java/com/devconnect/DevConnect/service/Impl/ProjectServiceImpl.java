package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(ProjectRequestDTO request) {
        return saveFullProject(new Project(), request);
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return toResponse(findProject(id));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO request) {
        return saveFullProject(findProject(id), request);
    }

    private ProjectResponseDTO saveFullProject(Project project, ProjectRequestDTO request) {
        Developer owner = findDeveloper(request.ownerId());
        List<Developer> members = findMembers(request.memberIds());
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());
        project.setOwner(owner);
        project.replaceMembers(members);
        return toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        if (request.ownerId() != null) {
            project.setOwner(findDeveloper(request.ownerId()));
        }
        if (request.memberIds() != null) {
            project.replaceMembers(findMembers(request.memberIds()));
        }
        if (request.title() != null) {
            project.setTitle(request.title());
        }
        if (request.description() != null) {
            project.setDescription(request.description());
        }
        if (request.status() != null) {
            project.setStatus(request.status());
        }
        return toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill is required");
        }
        return projectRepository.findProjectsBySkill(skill.trim()).stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream().map(this::toResponse).toList();
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
    }

    private List<Developer> findMembers(Set<Long> ids) {
        List<Developer> members = developerRepository.findAllById(ids);
        if (members.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more members not found");
        }
        return members;
    }

    private ProjectResponseDTO toResponse(Project project) {
        List<Long> memberIds = project.getMembers().stream()
                .map(member -> member.getDeveloper().getDeveloperId())
                .sorted()
                .toList();
        return new ProjectResponseDTO(
                project.getProjectId(), project.getTitle(), project.getDescription(), project.getStatus(),
                project.getOwner().getDeveloperId(), memberIds, project.getCreatedAt(), project.getUpdatedAt());
    }
}
