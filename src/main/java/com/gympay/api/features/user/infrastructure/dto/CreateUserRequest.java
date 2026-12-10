package com.gympay.api.features.user.infrastructure.dto;

import com.gympay.api.features.user.domain.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateUserRequest(

        @NotNull(message = "Tenant ID is required")
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID tenantId,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        @Schema(example = "admin@ironfitgym.com")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Schema(example = "StrongPass123!")
        String password,

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must not exceed 100 characters")
        @Schema(example = "Laura Gomez")
        String fullName,

        @NotNull(message = "Role is required")
        @Schema(example = "ADMIN")
        UserRole role
) {
}