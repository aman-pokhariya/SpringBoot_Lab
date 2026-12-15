package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.Set;

// Creation and full replacement accept the same fields.
public record CreateDeveloperRequestDTO(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 255) String phoneNumber,
        @NotBlank @Size(max = 2000) String bio,
        @NotNull @Min(0) @Max(60) Double yearsOfExperience,
        @Size(max = 255) String city,
        @Size(max = 255) String gitHubUrl,
        @Size(max = 255) String linkedInUrl,
        Set<@NotNull @Positive Long> skillIds
) {
}
