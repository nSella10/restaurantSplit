package com.dinesync.backend.admin;

import com.dinesync.backend.admin.dto.LoginRequest;
import com.dinesync.backend.admin.dto.LoginResponse;
import com.dinesync.backend.exception.InvalidCredentialsException;
import com.dinesync.backend.security.AdminJwtAuthFilter;
import com.dinesync.backend.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long tokenTtlMinutes;

    public AdminAuthService(AdminUserRepository adminUserRepository,
                             PasswordEncoder passwordEncoder,
                             JwtService jwtService,
                             @Value("${dinesync.jwt.admin-token-ttl-minutes}") long tokenTtlMinutes) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenTtlMinutes = tokenTtlMinutes;
    }

    public LoginResponse login(LoginRequest request) {
        AdminUser admin = adminUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password."));

        if (!passwordEncoder.matches(request.password(), admin.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password.");
        }

        String token = issueToken(admin);
        UUID restaurantId = admin.getRestaurant() != null ? admin.getRestaurant().getId() : null;
        return new LoginResponse(token, admin.getId(), admin.getUsername(), admin.getRole(), restaurantId);
    }

    private String issueToken(AdminUser admin) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", AdminJwtAuthFilter.TOKEN_TYPE);
        claims.put("username", admin.getUsername());
        claims.put("role", admin.getRole().name());
        if (admin.getRestaurant() != null) {
            claims.put("restaurantId", admin.getRestaurant().getId().toString());
        }
        return jwtService.generateToken(admin.getId().toString(), claims, Duration.ofMinutes(tokenTtlMinutes));
    }
}
