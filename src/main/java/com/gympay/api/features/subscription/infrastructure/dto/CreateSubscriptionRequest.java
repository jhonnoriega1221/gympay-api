package com.gympay.api.features.subscription.infrastructure.dto;

import com.gympay.api.features.payment.domain.PaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSubscriptionRequest(
        @NotNull(message = "Tenant ID is required")
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID tenantId,

        @Schema(description = "Member ID, or null for an anonymous day pass", nullable = true)
        UUID memberId,

        @NotNull(message = "Plan ID is required")
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID planId,

        @NotNull(message = "Payment method is required")
        @Schema(example = "NEQUI")
        PaymentMethod paymentMethod,

        @Size(max = 100, message = "Reference must not exceed 100 characters")
        @Schema(description = "Optional payment reference (e.g. transaction code)", nullable = true)
        String reference,

        @Size(max = 255, message = "Notes must not exceed 255 characters")
        @Schema(description = "Optional payment notes", nullable = true)
        String notes,

        @Schema(description = "Optional user ID who registered the sale", nullable = true)
        UUID createdBy
) {
}
