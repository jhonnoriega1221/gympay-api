package com.gympay.api.features.plan.infrastructure.controller;

import com.gympay.api.features.plan.application.PlanService;
import com.gympay.api.features.plan.infrastructure.dto.CreatePlanRequest;
import com.gympay.api.features.plan.infrastructure.dto.PlanResponse;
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
@Tag(name = "Plan")
public class PlanController {

    private final PlanService planService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a plan in a tenant")
    public PlanResponse create(@Valid @RequestBody CreatePlanRequest request) {
        return planService.create(request);
    }

    @GetMapping
    @Operation(summary = "List active plans by ")
    public List<PlanResponse> listActive(@RequestParam UUID tenantId) {
        return planService.listActiveByTenant(tenantId);
    }
}
