package com.gympay.api.features.plan.infrastructure.controller;

import com.gympay.api.features.plan.application.PlanService;
import com.gympay.api.features.plan.infrastructure.dto.CreatePlanRequest;
import com.gympay.api.features.plan.infrastructure.dto.PlanResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
}
