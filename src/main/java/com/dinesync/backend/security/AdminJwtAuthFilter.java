package com.dinesync.backend.security;

import com.dinesync.backend.admin.AdminRole;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AdminJwtAuthFilter extends OncePerRequestFilter {

    public static final String TOKEN_TYPE = "admin";

    private final JwtService jwtService;

    public AdminJwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            Optional<Claims> claimsOpt = jwtService.parseClaims(token);
            if (claimsOpt.isPresent()) {
                Claims claims = claimsOpt.get();
                if (TOKEN_TYPE.equals(claims.get("type", String.class))) {
                    UUID adminId = UUID.fromString(claims.getSubject());
                    AdminRole role = AdminRole.valueOf(claims.get("role", String.class));
                    String restaurantIdStr = claims.get("restaurantId", String.class);
                    UUID restaurantId = restaurantIdStr != null ? UUID.fromString(restaurantIdStr) : null;
                    String username = claims.get("username", String.class);

                    AdminPrincipal principal = new AdminPrincipal(adminId, username, role, restaurantId);
                    var authToken = new UsernamePasswordAuthenticationToken(
                            principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
