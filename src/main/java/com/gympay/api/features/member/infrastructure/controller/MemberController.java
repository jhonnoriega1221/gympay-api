package com.gympay.api.features.member.infrastructure.controller;

import com.gympay.api.features.member.application.MemberService;
import com.gympay.api.features.member.infrastructure.dto.CreateMemberRequest;
import com.gympay.api.features.member.infrastructure.dto.MemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Gym member management")
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new member in a tenant")
    public MemberResponse create(@Valid @RequestBody CreateMemberRequest request) {
        return memberService.create(request);
    }

    @GetMapping
    @Operation(summary = "List active members by tenant")
    public List<MemberResponse> listActiveByTenant(@RequestParam UUID tenantId) {
        return memberService.listActiveByTenant(tenantId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an active member by ID and tenant")
    public MemberResponse getById(
            @PathVariable UUID id,
            @RequestParam UUID tenantId
    ) {
        return memberService.getById(tenantId, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Archive a member (soft delete)")
    public void archive(
            @PathVariable UUID id,
            @RequestParam UUID tenantId
    ) {
        memberService.archive(tenantId, id);
    }
}