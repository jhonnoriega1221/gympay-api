package com.gympay.api.features.payment.infrastructure.dto;

import com.gympay.api.features.payment.domain.Payment;
import com.gympay.api.features.payment.domain.PaymentMethod;

import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID tenantId,
        UUID subscriptionId,
        Long amount,
        PaymentMethod paymentMethod,
        String reference,
        String notes,
        UUID createdBy,
        Instant createdAt
) {
    public static PaymentResponse fromEntity(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getTenantId(),
                payment.getSubscriptionId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getReference(),
                payment.getNotes(),
                payment.getCreatedBy(),
                payment.getCreatedAt()
        );
    }
}
