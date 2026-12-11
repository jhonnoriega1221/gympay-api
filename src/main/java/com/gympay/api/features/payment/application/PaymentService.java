package com.gympay.api.features.payment.application;

import com.gympay.api.core.exception.ResourceNotFoundException;
import com.gympay.api.features.payment.domain.Payment;
import com.gympay.api.features.payment.domain.PaymentRepository;
import com.gympay.api.features.payment.infrastructure.dto.PaymentResponse;
import com.gympay.api.features.tenant.domain.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TenantRepository tenantRepository;

    @Transactional(readOnly = true)
    public List<PaymentResponse> listByTenant(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }
        return paymentRepository.findAllByTenantId(tenantId)
                .stream().map(PaymentResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listBySubscription(UUID tenantId, UUID subscriptionId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }
        return paymentRepository.findAllByTenantId(tenantId)
                .stream()
                .map(PaymentResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(UUID tenantId, UUID paymentId) {
        Payment payment = paymentRepository.findByIdAndTenantId(paymentId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        return PaymentResponse.fromEntity(payment);
    }
}
