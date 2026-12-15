package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperResponseDTO(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        Double yearsOfExperience,
        String city,
        String gitHubUrl,
        String linkedInUrl,
        List<Long> skillIds,
        List<String> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
