package com.gympay.api.features.plan.infrastructure.controller;

import com.gympay.api.features.plan.application.PlanService;
import com.gympay.api.features.plan.infrastructure.dto.CreatePlanRequest;
import com.gympay.api.features.plan.infrastructure.dto.PlanResponse;
import com.gympay.api.features.plan.infrastructure.dto.UpdatePlanRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Tag(name = "Plans", description = "Gym plan catalog management")
public class PlanController {

    private final PlanService planService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new plan in a tenant")
    public PlanResponse create(@Valid @RequestBody CreatePlanRequest request) {
        return planService.create(request);
    }

    @GetMapping
    @Operation(summary = "List active plans by tenant")
    public List<PlanResponse> listActive(@RequestParam UUID tenantId) {
        return planService.listActiveByTenant(tenantId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a plan by ID and tenant")
    public PlanResponse update(
            @PathVariable UUID id,
            @RequestParam UUID tenantId,
            @Valid @RequestBody UpdatePlanRequest request) {
        return planService.update(tenantId, id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate a plan (retire it from the catalog)")
    public void deactivate(
            @PathVariable UUID id,
            @RequestParam UUID tenantId
    ) {
        planService.deactivate(tenantId, id);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reactivate a plan")
    public void activate(
            @PathVariable UUID id,
            @RequestParam UUID tenantId
    ) {
        planService.activate(tenantId, id);
    }
}
