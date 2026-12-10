package com.gympay.api.features.subscription.infrastructure.dto;

import com.gympay.api.features.subscription.domain.Subscription;
import com.gympay.api.features.subscription.domain.SubscriptionStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionResponse(
        UUID id,
        UUID tenantId,
        UUID memberId,
        UUID planId,
        Long price,
        LocalDate startDate,
        LocalDate endDate,
        SubscriptionStatus status,
        Instant cancelledAt,
        UUID createdBy,
        Instant createdAt
) {
    public static SubscriptionResponse fromEntity(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getTenantId(),
                subscription.getMemberId(),
                subscription.getPlanId(),
                subscription.getPrice(),
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.getStatus(),
                subscription.getCancelledAt(),
                subscription.getCreatedBy(),
                subscription.getCreatedAt()
        );
    }
}
