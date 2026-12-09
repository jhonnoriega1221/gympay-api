package com.gympay.api.features.member.infrastructure.dto;

import com.gympay.api.features.member.domain.Member;

import java.time.Instant;
import java.util.UUID;

public record MemberResponse(
        UUID id,
        UUID tenantId,
        String documentNumber,
        String firstName,
        String lastName,
        String phone,
        UUID createdBy,
        Instant archivedAt,
        Instant createdAt
) {
    public static MemberResponse fromEntity(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getTenantId(),
                member.getDocumentNumber(),
                member.getFirstName(),
                member.getLastName(),
                member.getPhone(),
                member.getCreatedBy(),
                member.getArchivedAt(),
                member.getCreatedAt()
        );
    }
}
