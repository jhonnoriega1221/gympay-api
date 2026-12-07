package com.gympay.api.features.plan.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlanRepository extends JpaRepository<Plan, UUID> {
    List<Plan> findAllByTenantIdAndIsActiveTrue(UUID tenantId);
    Optional<Plan> findByIdAndTenantId(UUID id, UUID tenantId);
}
