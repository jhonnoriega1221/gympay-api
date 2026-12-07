package com.gympay.api.features.plan.infrastructure.dto;

import com.gympay.api.features.plan.domain.Plan;

import java.util.UUID;

public record PlanResponse(
        UUID id,
        UUID tenantId,
        String name,
        Long price,
        Integer durationDays,
        Boolean isActive
) {
    public static PlanResponse fromEntity(Plan plan) {
        return new PlanResponse(
                plan.getId(),
                plan.getTenantId(),
                plan.getName(),
                plan.getPrice(),
                plan.getDurationDays(),
                plan.getIsActive()
        );
    }
}
