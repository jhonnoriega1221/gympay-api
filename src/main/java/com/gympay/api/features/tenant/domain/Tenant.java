package com.gympay.api.features.tenant.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenants")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "slug", length = 50, nullable = false)
    private String slug;

    @Column(name = "timezone", length = 50, nullable = false)
    private String timezone = "America/Bogota";

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "primary_color", length = 7, nullable = false)
    private String primaryColor = "#2563EB";

    @Column(name = "secondary_color", length = 7)
    private String secondaryColor;

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private Instant createdAt;

    public Tenant(String name, String slug, String timezone) {
        this.name = name;
        this.slug = slug;
        if(timezone != null && !timezone.isBlank()) {
            this.timezone = timezone;
        }
    }
}
