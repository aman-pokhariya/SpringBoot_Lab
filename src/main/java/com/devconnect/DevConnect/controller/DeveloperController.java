package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerService.getAllDevelopers();
    }

    @GetMapping("/{id}")
    public DeveloperResponseDTO getDeveloperByID(@PathVariable Long id) {
        return developerService.getDeveloperByID(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponseDTO> getDevelopersBySkill(@RequestParam @NotBlank String skill) {
        return developerService.getDevelopersBySkill(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperResponseDTO addDeveloper(@Valid @RequestBody CreateDeveloperRequestDTO request) {
        return developerService.addDeveloper(request);
    }

    @PutMapping("/{id}")
    public DeveloperResponseDTO replaceDeveloper(@PathVariable Long id,
                                                 @Valid @RequestBody CreateDeveloperRequestDTO request) {
        return developerService.replaceDeveloper(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponseDTO updateDeveloper(@PathVariable Long id,
                                                @Valid @RequestBody PatchDeveloperRequestDTO request) {
        return developerService.updateDeveloper(id, request);
    }
}
