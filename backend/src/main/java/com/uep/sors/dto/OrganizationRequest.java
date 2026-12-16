package com.uep.sors.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

public record OrganizationRequest(
        @NotBlank(message = "Name is required") @Size(max = 255) String name,
        @Size(max = 5000) String description,
        @NotBlank(message = "Choose a category")
        @Pattern(regexp = "Academic|Non-Academic|Civic|Publication", message = "Choose a category") String category,
        @Size(max = 500) String logoUrl,
        @Valid List<Officer> officers) {

    /** An officer is an existing user account with a position. dateElected defaults to today. */
    public record Officer(@NotNull(message = "Officer userId is required") Long userId,
                          @NotBlank(message = "Officer position is required") @Size(max = 100) String position,
                          LocalDate dateElected) { }
}
