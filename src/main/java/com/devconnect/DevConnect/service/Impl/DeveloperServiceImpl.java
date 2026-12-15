package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return toResponse(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill.trim()).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.email(), request.phoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already in use");
        }
        return saveFullProfile(new Developer(), request);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, CreateDeveloperRequestDTO request) {
        return saveFullProfile(findDeveloper(developerId), request);
    }

    private DeveloperResponseDTO saveFullProfile(Developer developer, CreateDeveloperRequestDTO request) {
        List<Skill> skills = resolveSkills(request.skillIds());
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setCity(request.city());
        developer.setGithubInURL(request.gitHubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setSkills(skills);
        return save(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        if (request.skillIds() != null) {
            developer.setSkills(resolveSkills(request.skillIds()));
        }
        if (request.name() != null) developer.setName(request.name());
        if (request.email() != null) developer.setEmail(request.email());
        if (request.phoneNumber() != null) developer.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) developer.setBio(request.bio());
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience());
        if (request.city() != null) developer.setCity(request.city());
        if (request.gitHubUrl() != null) developer.setGithubInURL(request.gitHubUrl());
        if (request.linkedInUrl() != null) developer.setLinkedInURL(request.linkedInUrl());
        return save(developer);
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private List<Skill> resolveSkills(Set<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        List<Skill> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != skillIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skills not found");
        }
        return skills;
    }

    private DeveloperResponseDTO save(Developer developer) {
        try {
            // Flush here so uniqueness conflicts and generated timestamps are available before returning.
            return toResponse(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Developer conflicts with an existing email, phone number or profile URL", ex);
        }
    }

    private DeveloperResponseDTO toResponse(Developer developer) {
        List<Skill> skills = developer.getSkills().stream().sorted(Comparator.comparing(Skill::getName)).toList();
        return new DeveloperResponseDTO(
                developer.getDeveloperId(), developer.getName(), developer.getEmail(),
                developer.getPhoneNumber(), developer.getBio(), developer.getYearsOfExperience(),
                developer.getCity(), developer.getGithubInURL(), developer.getLinkedInURL(),
                skills.stream().map(Skill::getSkillId).toList(),
                skills.stream().map(Skill::getName).toList(),
                developer.getCreatedAt(), developer.getUpdatedAt());
    }
}
