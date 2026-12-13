package com.uep.sors.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

/** organizationId is ignored for PIOs: their events always belong to their own organization. */
public record EventRequest(@NotBlank(message = "Title is required") String title,
                           String description, String location, LocalDateTime eventDate,
                           Long organizationId) { }
