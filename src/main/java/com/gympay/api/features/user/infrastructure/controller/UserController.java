package com.gympay.api.features.user.infrastructure.controller;

import com.gympay.api.features.user.application.UserService;
import com.gympay.api.features.user.infrastructure.dto.CreateUserRequest;
import com.gympay.api.features.user.infrastructure.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Gym staff and user management")
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new user in a tenant")
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @GetMapping
    @Operation(summary = "List users by tenant")
    public List<UserResponse> listByTenant(@RequestParam UUID tenantId) {
        return userService.listByTenant(tenantId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user by ID and tenant")
    public UserResponse getById(
            @PathVariable UUID id,
            @RequestParam UUID tenantId
    ) {
        return userService.getById(tenantId, id);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate a user account")
    public void deactivate(
            @PathVariable UUID id,
            @RequestParam UUID tenantId
    ) {
        userService.deactivate(tenantId, id);
    }
}