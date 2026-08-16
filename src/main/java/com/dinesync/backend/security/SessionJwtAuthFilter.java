package com.dinesync.backend.security;

import com.dinesync.backend.session.DinerRole;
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

@Component
public class SessionJwtAuthFilter extends OncePerRequestFilter {

    public static final String TOKEN_TYPE = "session";

    private final JwtService jwtService;

    public SessionJwtAuthFilter(JwtService jwtService) {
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
                    String sessionId = claims.get("sessionId", String.class);
                    String dinerId = claims.getSubject();
                    String name = claims.get("name", String.class);
                    DinerRole role = DinerRole.valueOf(claims.get("role", String.class));

                    SessionPrincipal principal = new SessionPrincipal(sessionId, dinerId, name, role);
                    var authToken = new UsernamePasswordAuthenticationToken(
                            principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
