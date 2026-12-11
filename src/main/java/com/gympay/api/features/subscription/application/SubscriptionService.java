package com.gympay.api.features.subscription.application;

import com.gympay.api.core.exception.ResourceNotFoundException;
import com.gympay.api.features.member.domain.MemberRepository;
import com.gympay.api.features.payment.domain.Payment;
import com.gympay.api.features.payment.domain.PaymentRepository;
import com.gympay.api.features.plan.domain.Plan;
import com.gympay.api.features.plan.domain.PlanRepository;
import com.gympay.api.features.subscription.domain.Subscription;
import com.gympay.api.features.subscription.domain.SubscriptionRepository;
import com.gympay.api.features.subscription.domain.SubscriptionStatus;
import com.gympay.api.features.subscription.infrastructure.dto.CreateSubscriptionRequest;
import com.gympay.api.features.subscription.infrastructure.dto.SubscriptionResponse;
import com.gympay.api.features.tenant.domain.Tenant;
import com.gympay.api.features.tenant.domain.TenantRepository;
import com.gympay.api.features.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final TenantRepository tenantRepository;
    private final PlanRepository planRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    private LocalDate resolveStartDate(UUID tenantId, UUID memberId, LocalDate today) {
        if (memberId == null) {
            return today;
        }
        return subscriptionRepository.findFirstByTenantIdAndMemberIdAndStatusAndEndDateGreaterThanEqualOrderByEndDateDesc(
                        tenantId, memberId, SubscriptionStatus.ACTIVE, today)
                .map(active -> active.getEndDate().plusDays(1))
                .orElse(today);
    }

    @Transactional
    public SubscriptionResponse createSale(CreateSubscriptionRequest request) {
        Tenant tenant = tenantRepository.findById(request.tenantId()).orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + request.tenantId()));

        Plan plan = planRepository.findByIdAndTenantId(request.planId(), request.tenantId()).orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + request.planId()));

        if (!Boolean.TRUE.equals(plan.getIsActive())) {
            throw new IllegalArgumentException("Plan is not active: " + request.planId());
        }

        if (request.memberId() != null) {
            memberRepository.findByIdAndTenantIdAndArchivedAtIsNull(request.memberId(), request.tenantId()).orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.memberId()));
        } else if (plan.getDurationDays() != 1) {
            throw new IllegalArgumentException("Anonymous sale requires a plan with duration of 1 day");
        }

        if (request.createdBy() != null && !userRepository.existsByIdAndTenantId(request.createdBy(), request.tenantId())) {
            throw new ResourceNotFoundException("User not found: " + request.createdBy());
        }

        LocalDate today = LocalDate.now(ZoneId.of(tenant.getTimezone()));
        LocalDate startDate = resolveStartDate(request.tenantId(), request.memberId(), today);
        LocalDate endDate = startDate.plusDays(plan.getDurationDays() - 1L);

        Subscription subscription = new Subscription(
                request.tenantId(),
                request.memberId(),
                plan.getId(),
                plan.getPrice(),
                startDate,
                endDate,
                request.createdBy()
        );
        Subscription savedSubscription = subscriptionRepository.save(subscription);

        Payment payment = new Payment(
                request.tenantId(),
                savedSubscription.getId(),
                plan.getPrice(),
                request.paymentMethod(),
                request.reference(),
                request.notes(),
                request.createdBy()
        );
        paymentRepository.save(payment);

        return SubscriptionResponse.fromEntity(savedSubscription);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> listByTenant(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }
        return subscriptionRepository.findAllByTenantId(tenantId)
                .stream()
                .map(SubscriptionResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> listByMember(UUID tenantId, UUID memberId) {
        if(!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }

        if(!memberRepository.existsByIdAndTenantId(memberId, tenantId)) {
            throw new ResourceNotFoundException("Member not found: " + memberId);
        }

        return subscriptionRepository.findAllByTenantIdAndMemberIdOrderByEndDateDesc(tenantId, memberId)
                .stream()
                .map(SubscriptionResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getById(UUID tenantId, UUID subscriptionId) {

        Subscription subscription = subscriptionRepository.findByIdAndTenantId(subscriptionId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + subscriptionId));

        return SubscriptionResponse.fromEntity(subscription);

    }

    @Transactional
    public void cancel(UUID tenantId, UUID subscriptionId){
        Subscription subscription = subscriptionRepository.findByIdAndTenantId(subscriptionId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + subscriptionId));

        subscription.cancel();
    }

}
