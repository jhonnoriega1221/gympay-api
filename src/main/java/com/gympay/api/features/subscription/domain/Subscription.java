package com.gympay.api.features.subscription.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "member_id")
    private UUID memberId;

    @NotNull
    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @NotNull
    @Column(name = "price", nullable = false)
    private Long price;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SubscriptionStatus status;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Subscription(UUID tenantId, UUID memberId, UUID planId, Long price, LocalDate startDate, LocalDate endDate, UUID createdBy) {
        this.tenantId = tenantId;
        this.memberId = memberId;
        this.planId = planId;
        this.price = price;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdBy = createdBy;
        this.status = SubscriptionStatus.ACTIVE;
        this.cancelledAt = null;
        this.createdAt = Instant.now();
    }

    public boolean isCancelled() {
        return this.status == SubscriptionStatus.CANCELLED;
    }

    public void cancel() {
        if (this.status == SubscriptionStatus.CANCELLED) {
            return;
        }
        this.status = SubscriptionStatus.CANCELLED;
        this.cancelledAt = Instant.now();
    }
}
