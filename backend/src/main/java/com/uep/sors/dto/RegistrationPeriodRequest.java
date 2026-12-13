package com.uep.sors.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record RegistrationPeriodRequest(@NotNull(message = "Organization ID is required") Long organizationId,
                                        @NotNull(message = "Start date is required") LocalDateTime startDate,
                                        @NotNull(message = "End date is required") LocalDateTime endDate,
                                        Boolean isActive, String description) { }
