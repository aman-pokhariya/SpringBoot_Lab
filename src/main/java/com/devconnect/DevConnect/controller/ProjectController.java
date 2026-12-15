package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping("/projects")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponseDTO addProject(@Valid @RequestBody ProjectRequestDTO request) {
        return projectService.addProject(request);
    }

    @GetMapping("/projects")
    public List<ProjectResponseDTO> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/projects/{id}")
    public ProjectResponseDTO getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }

    @PutMapping("/projects/{id}")
    public ProjectResponseDTO replaceProject(@PathVariable Long id, @Valid @RequestBody ProjectRequestDTO request) {
        return projectService.replaceProject(id, request);
    }

    @PatchMapping("/projects/{id}")
    public ProjectResponseDTO updateProject(@PathVariable Long id, @Valid @RequestBody PatchProjectRequestDTO request) {
        return projectService.updateProject(id, request);
    }

    @GetMapping("/projects/search")
    public List<ProjectResponseDTO> getProjectsBySkill(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping({"/projects/developer/{developerId}", "/developers/{developerId}/projects"})
    public List<ProjectResponseDTO> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return projectService.getProjectsByDeveloperId(developerId);
    }
}
