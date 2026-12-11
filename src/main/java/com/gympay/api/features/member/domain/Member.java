package com.gympay.api.features.member.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Size(max = 20)
    @NotBlank
    @Column(name = "document_number", nullable = false, length = 20)
    private String documentNumber;

    @Size(max = 50)
    @NotNull
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Size(max = 50)
    @NotNull
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Size(max = 20)
    @Column(name = "phone", length = 20)
    private String phone;

    @ColumnDefault("gen_random_uuid()")
    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @NotNull
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Member(
            UUID tenantId,
            String documentNumber,
            String firstName,
            String lastName,
            String phone,
            UUID createdBy
    ) {
        this.tenantId = tenantId;
        this.documentNumber = documentNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.createdBy = createdBy;
        this.archivedAt = null;
        this.createdAt = Instant.now();
    }

    public boolean isArchived(){
        return this.archivedAt != null;
    }

    public void archive() {
        if(this.archivedAt == null){
            this.archivedAt = Instant.now();
        }
    }

    public void reactivate(String firstName, String lastName, String phone) {
        this.archivedAt = null;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
    }
}
