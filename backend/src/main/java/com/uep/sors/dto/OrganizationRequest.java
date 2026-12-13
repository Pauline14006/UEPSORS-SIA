package com.uep.sors.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrganizationRequest(
        @NotBlank(message = "Name is required") @Size(max = 255) String name,
        @Size(max = 5000) String description,
        @Size(max = 100) String category,
        @Size(max = 500) String logoUrl,
        List<String> officers) { }
