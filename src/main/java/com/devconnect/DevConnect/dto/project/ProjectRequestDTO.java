package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

// POST and PUT use the same full representation of the writable fields.
public record ProjectRequestDTO(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 255) String description,
        @NotNull ProjectStatus status,
        @NotNull @Positive Long ownerId,
        Set<@NotNull @Positive Long> memberIds
) {
    public ProjectRequestDTO {
        if (memberIds == null) {
            memberIds = Set.of();
        }
    }
}
