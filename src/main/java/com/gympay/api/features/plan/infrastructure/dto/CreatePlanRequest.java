package com.gympay.api.features.plan.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreatePlanRequest(@NotNull UUID tenantId,
                                @NotBlank @Size(max = 50) String name,
                                @NotNull @Positive Long price,
                                @NotNull @Positive Integer durationDays) {

}
