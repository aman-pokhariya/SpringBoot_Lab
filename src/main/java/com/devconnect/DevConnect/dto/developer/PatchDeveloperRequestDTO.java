package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.Set;

// Null and omitted values are ignored. A supplied skillIds array replaces all skills.
public record PatchDeveloperRequestDTO(
        @Size(min = 2, max = 100) @Pattern(regexp = "(?s).*\\S.*") String name,
        @Email @Size(min = 1, max = 255) String email,
        @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String phoneNumber,
        @Size(max = 2000) @Pattern(regexp = "(?s).*\\S.*") String bio,
        @Min(0) @Max(60) Double yearsOfExperience,
        @Size(max = 255) String city,
        @Size(max = 255) String gitHubUrl,
        @Size(max = 255) String linkedInUrl,
        Set<@NotNull @Positive Long> skillIds
) {
}
