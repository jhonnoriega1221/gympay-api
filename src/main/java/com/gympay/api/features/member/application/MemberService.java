package com.gympay.api.features.member.application;

import com.gympay.api.core.exception.ResourceNotFoundException;
import com.gympay.api.features.member.domain.Member;
import com.gympay.api.features.member.domain.MemberRepository;
import com.gympay.api.features.member.infrastructure.dto.CreateMemberRequest;
import com.gympay.api.features.member.infrastructure.dto.MemberResponse;
import com.gympay.api.features.tenant.domain.TenantRepository;
import com.gympay.api.features.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    @Transactional
    public MemberResponse create(CreateMemberRequest request) {
        if (!tenantRepository.existsById(request.tenantId())) {
            throw new ResourceNotFoundException("Tenant not found: " + request.tenantId());
        }

        if (request.createdBy() != null && !userRepository.existsByIdAndTenantId(request.createdBy(), request.tenantId())) {
            throw new ResourceNotFoundException("User not found: " + request.createdBy());
        }

        String normalizedDocument = request.documentNumber().trim();
        String normalizedPhone = (request.phone() != null && !request.phone().isBlank())
                ? request.phone().trim()
                : null;


        Optional<Member> existingMember = memberRepository
                .findByTenantIdAndDocumentNumber(request.tenantId(), request.documentNumber());

        if (existingMember.isPresent()) {
            Member member = existingMember.get();

            if (!member.isArchived()) {
                throw new DataIntegrityViolationException(
                        "Member with document number " + normalizedDocument + " already exists in this tenant"
                );
            }

            member.reactivate(request.firstName().trim(), request.lastName().trim(), normalizedPhone);
            return MemberResponse.fromEntity(member);
        }

        Member member = new Member(
                request.tenantId(),
                normalizedDocument,
                request.firstName().trim(),
                request.lastName().trim(),
                normalizedPhone,
                request.createdBy()
        );

        Member savedMember = memberRepository.save(member);
        return MemberResponse.fromEntity(savedMember);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listActiveByTenant(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }

        return memberRepository.findAllByTenantIdAndArchivedAtIsNull(tenantId)
                .stream()
                .map(MemberResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(UUID tenantId, UUID memberId) {
        Member member = memberRepository.findByIdAndTenantIdAndArchivedAtIsNull(memberId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));

        return MemberResponse.fromEntity(member);
    }

    @Transactional
    public void archive(UUID tenantId, UUID memberId) {
        Member member = memberRepository.findByIdAndTenantIdAndArchivedAtIsNull(memberId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));

        member.archive();
    }
}