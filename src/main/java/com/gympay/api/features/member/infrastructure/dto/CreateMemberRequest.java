package com.gympay.api.features.member.infrastructure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateMemberRequest(

        @NotNull(message = "Tenant ID is required")
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID tenantId,

        @NotBlank(message = "Document number is required")
        @Size(max = 20, message = "Document number must not exceed 20 characters")
        @Schema(example = "1047485920")
        String documentNumber,

        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        @Schema(example = "Carlos")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        @Schema(example = "Mendoza")
        String lastName,

        @Size(max = 20, message = "Phone must not exceed 20 characters")
        @Schema(example = "+573001234567")
        String phone,

        @Schema(description = "Optional user ID who registered the member", nullable = true)
        UUID createdBy
) {
}