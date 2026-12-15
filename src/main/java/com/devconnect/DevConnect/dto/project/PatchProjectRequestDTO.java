package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

// Null or omitted fields are ignored. An empty memberIds set removes all memberships.
public record PatchProjectRequestDTO(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String title,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String description,
        ProjectStatus status,
        @Positive Long ownerId,
        Set<@NotNull @Positive Long> memberIds
) {}
