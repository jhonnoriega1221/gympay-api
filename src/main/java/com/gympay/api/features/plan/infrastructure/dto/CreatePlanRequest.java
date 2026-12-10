package com.gympay.api.features.plan.infrastructure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreatePlanRequest(

        @NotNull(message = "Tenant ID is required")
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID tenantId,

        @NotBlank(message = "Name is required")
        @Size(max = 50, message = "Name must not exceed 50 characters")
        @Schema(example = "Monthly plan")
        String name,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        @Schema(example = "120000")
        Long price,

        @NotNull(message = "Duration days is required")
        @Positive(message = "Duration days must be positive")
        @Schema(example = "30")
        Integer durationDays
) {
}
