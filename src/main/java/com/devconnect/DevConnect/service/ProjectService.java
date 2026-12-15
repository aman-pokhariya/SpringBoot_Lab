package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;

public interface ProjectService {
    ProjectResponseDTO addProject(ProjectRequestDTO request);
    List<ProjectResponseDTO> getAllProjects();
    ProjectResponseDTO getProjectById(Long id);
    ProjectResponseDTO replaceProject(Long id, ProjectRequestDTO request);
    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request);
    List<ProjectResponseDTO> getProjectsBySkill(String skill);
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);
}
