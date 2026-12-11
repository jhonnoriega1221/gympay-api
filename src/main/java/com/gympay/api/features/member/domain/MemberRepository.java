package com.gympay.api.features.member.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MemberRepository extends JpaRepository<Member, UUID> {
    List<Member> findAllByTenantIdAndArchivedAtIsNull(UUID tenantId);
    List<Member> findAllByTenantId(UUID tenantId);
    Optional<Member> findByIdAndTenantIdAndArchivedAtIsNull(UUID id, UUID tenantId);
    Optional<Member> findByIdAndTenantId(UUID id, UUID tenantId);
    Optional<Member> findByTenantIdAndDocumentNumber(UUID tenantId, String documentNumber);
    boolean existsByIdAndTenantId(UUID memberId, UUID tenantId);
}
