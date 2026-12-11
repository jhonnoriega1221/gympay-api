package com.gympay.api.features.user.application;

import com.gympay.api.core.exception.ResourceNotFoundException;
import com.gympay.api.features.tenant.domain.TenantRepository;
import com.gympay.api.features.user.domain.User;
import com.gympay.api.features.user.domain.UserRepository;
import com.gympay.api.features.user.infrastructure.dto.CreateUserRequest;
import com.gympay.api.features.user.infrastructure.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (!tenantRepository.existsById(request.tenantId())) {
            throw new ResourceNotFoundException("Tenant not found: " + request.tenantId());
        }

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(request.tenantId(), normalizedEmail)) {
            throw new DataIntegrityViolationException(
                    "User with email '" + normalizedEmail + "' already exists in this tenant"
            );
        }

        String hashedPassword = passwordEncoder.encode(request.password());

        User user = new User(
                request.tenantId(),
                normalizedEmail,
                hashedPassword,
                request.fullName(),
                request.role()
        );

        User savedUser = userRepository.save(user);
        return UserResponse.fromEntity(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listByTenant(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException("Tenant not found: " + tenantId);
        }

        return userRepository.findAllByTenantIdAndIsActiveTrue(tenantId)
                .stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID tenantId, UUID userId) {
        User user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        return UserResponse.fromEntity(user);
    }

    @Transactional
    public void activate(UUID tenantId, UUID userId) {
        User user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.activate();
    }

    @Transactional
    public void deactivate(UUID tenantId, UUID userId) {
        User user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.deactivate();
    }
}