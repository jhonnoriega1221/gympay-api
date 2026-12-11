package com.gympay.api.features.subscription.infrastructure.controller;

import com.gympay.api.features.subscription.application.SubscriptionService;
import com.gympay.api.features.subscription.infrastructure.dto.CreateSubscriptionRequest;
import com.gympay.api.features.subscription.infrastructure.dto.SubscriptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "Gym subscriptions and sales management")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a sale (subscription + full payment) in a tenant")
    public SubscriptionResponse createSale(@Valid @RequestBody CreateSubscriptionRequest request) {
        return subscriptionService.createSale(request);
    }

    @GetMapping
    @Operation(summary = "List subscriptions by tenant")
    public List<SubscriptionResponse> listByTenant(@RequestParam UUID tenantId) {
        return subscriptionService.listByTenant(tenantId);
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "List subscriptions by member and tenant")
    public List<SubscriptionResponse> listByMember(
            @PathVariable UUID memberId,
            @RequestParam UUID tenantId) {
        return subscriptionService.listByMember(tenantId, memberId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a subscription by ID and tenant")
    public SubscriptionResponse getById(
            @PathVariable UUID id,
            @RequestParam UUID tenantId) {
        return subscriptionService.getById(tenantId, id);
    }

    @PatchMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancel a subscription (payment history is kept)")
    public void cancel(
            @PathVariable UUID id,
            @RequestParam UUID tenantId) {
        subscriptionService.cancel(tenantId, id);
    }
}
