package com.gympay.api.features.payment.infrastructure.controller;

import com.gympay.api.features.payment.application.PaymentService;
import com.gympay.api.features.payment.infrastructure.dto.PaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Gym payments")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    @Operation(summary = "List payments by tenant")
    public List<PaymentResponse> listByTenant(@RequestParam UUID tenantId) {
        return paymentService.listByTenant(tenantId);
    }

    @GetMapping("/subscription/{subscriptionId}")
    @Operation(summary = "List payments by subscription and tenant")
    public List<PaymentResponse> listBySubscription(
            @PathVariable UUID subscriptionId,
            @RequestParam UUID tenantId) {
        return paymentService.listBySubscription(tenantId, subscriptionId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a payment by ID and tenant")
    public PaymentResponse getById(
            @PathVariable UUID id,
            @RequestParam UUID tenantId) {
        return paymentService.getById(tenantId, id);
    }
}
