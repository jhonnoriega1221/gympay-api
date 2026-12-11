package com.gympay.api.features.plan.application;

import com.gympay.api.core.exception.ResourceNotFoundException;
import com.gympay.api.features.plan.domain.Plan;
import com.gympay.api.features.plan.domain.PlanRepository;
import com.gympay.api.features.plan.infrastructure.dto.CreatePlanRequest;
import com.gympay.api.features.plan.infrastructure.dto.PlanResponse;
import com.gympay.api.features.plan.infrastructure.dto.UpdatePlanRequest;
import com.gympay.api.features.tenant.domain.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public PlanResponse create(CreatePlanRequest request) {
        if (!tenantRepository.existsById(request.tenantId())) {
            throw new ResourceNotFoundException("Tenant not found: " + request.tenantId());
        }

        Plan plan = new Plan(
                request.tenantId(),
                request.name(),
                request.price(),
                request.durationDays()
        );

        Plan saved = planRepository.save(plan);
        return PlanResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> listActiveByTenant(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }

        return planRepository.findAllByTenantIdAndIsActiveTrue(tenantId).stream().map(PlanResponse::fromEntity).toList();
    }

    @Transactional
    public PlanResponse update(UUID tenantId, UUID planId, UpdatePlanRequest request) {
        Plan plan = planRepository.findByIdAndTenantId(planId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planId));

        plan.update(request.name(), request.price(), request.durationDays());
        return PlanResponse.fromEntity(plan);
    }

    @Transactional
    public void deactivate(UUID tenantId, UUID planId) {
        Plan plan = planRepository.findByIdAndTenantId(planId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planId));

        plan.deactivate();
    }

    @Transactional
    public void activate(UUID tenantId, UUID planId) {
        Plan plan = planRepository.findByIdAndTenantId(planId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planId));

        plan.activate();
    }


}
