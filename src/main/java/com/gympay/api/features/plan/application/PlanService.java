package com.gympay.api.features.plan.application;

import com.gympay.api.features.plan.domain.Plan;
import com.gympay.api.features.plan.domain.PlanRepository;
import com.gympay.api.features.plan.infrastructure.dto.CreatePlanRequest;
import com.gympay.api.features.plan.infrastructure.dto.PlanResponse;
import com.gympay.api.features.tenant.domain.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found");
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
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found");
        }

        return planRepository.findAllByTenantIdAndIsActiveTrue(tenantId).stream().map(PlanResponse::fromEntity).toList();
    }

}
