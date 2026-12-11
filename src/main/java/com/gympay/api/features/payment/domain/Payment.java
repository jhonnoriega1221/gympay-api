package com.gympay.api.features.payment.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @NotNull
    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @NotNull
    @Column(name = "amount", nullable = false)
    private Long amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Size(max = 100)
    @Column(name = "reference", length = 100)
    private String reference;

    @Size(max = 255)
    @Column(name = "notes", length = 255)
    private String notes;

    @Column(name = "created_by")
    private UUID createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Payment(UUID tenantId, UUID subscriptionId, Long amount, PaymentMethod paymentMethod, String reference, String notes, UUID createdBy) {
        this.tenantId = tenantId;
        this.subscriptionId = subscriptionId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.reference = reference;
        this.notes = notes;
        this.createdBy = createdBy;
        this.createdAt = Instant.now();
    }
}
