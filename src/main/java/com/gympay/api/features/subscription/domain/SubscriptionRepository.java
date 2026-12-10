package com.gympay.api.features.subscription.domain;

import com.gympay.api.features.subscription.infrastructure.dto.SubscriptionResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    Optional<Subscription> findByIdAndTenantId(UUID id, UUID tenantId);

    List<Subscription> findAllByTenantId(UUID tenantId);

    List<Subscription> findAllByTenantIdAndMemberIdOrderByEndDateDesc( UUID tenantId , UUID memberId);

    Optional<Subscription> findFirstByTenantIdAndMemberIdAndStatusAndEndDateGreaterThanEqualOrderByEndDateDesc(
            UUID tenantId, UUID memberId, SubscriptionStatus status, LocalDate endDate
    );
}
