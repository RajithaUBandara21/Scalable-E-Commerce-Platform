package com.Scalable.E_Commerce.Platform.API_gateway.filter;

import com.Scalable.E_Commerce.Platform.API_gateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class);
    private static final String HEADER_AUTH_USER = "X-Auth-User";
    private static final String HEADER_AUTH_ROLE = "X-Auth-Role";

    private final JwtUtil jwtUtil;

    private boolean isTrustedIdentityHeader(String name) {
        return HEADER_AUTH_USER.equalsIgnoreCase(name) || HEADER_AUTH_ROLE.equalsIgnoreCase(name);
    }

    private HttpServletRequest sanitizedRequest(HttpServletRequest request, String username, String role) {
        return new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                if (name == null) {
                    return super.getHeader(null);
                }
                if (HEADER_AUTH_USER.equalsIgnoreCase(name)) {
                    return username;
                }
                if (HEADER_AUTH_ROLE.equalsIgnoreCase(name)) {
                    return role;
                }
                return super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                if (name == null) {
                    return super.getHeaders(null);
                }
                if (HEADER_AUTH_USER.equalsIgnoreCase(name)) {
                    return username == null
                            ? Collections.emptyEnumeration()
                            : Collections.enumeration(List.of(username));
                }
                if (HEADER_AUTH_ROLE.equalsIgnoreCase(name)) {
                    return role == null
                            ? Collections.emptyEnumeration()
                            : Collections.enumeration(List.of(role));
                }
                return super.getHeaders(name);
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                List<String> names = new ArrayList<>();
                Enumeration<String> currentNames = super.getHeaderNames();

                while (currentNames.hasMoreElements()) {
                    String name = currentNames.nextElement();
                    if (!isTrustedIdentityHeader(name)) {
                        names.add(name);
                    }
                }

                if (username != null) {
                    names.add(HEADER_AUTH_USER);
                }
                if (role != null) {
                    names.add(HEADER_AUTH_ROLE);
                }

                return Collections.enumeration(names);
            }
        };
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        boolean isPublicAuthPath = "/api/auth".equals(path) || path.startsWith("/api/auth/");
        boolean isPublicProductPath = "/api/product".equals(path) || path.startsWith("/api/product/");
        HttpServletRequest sanitizedRequest = sanitizedRequest(request, null, null);

        log.debug("Gateway received {} {}", request.getMethod(), path);
        // Pass auth endpoints through without token check
        if (isPublicAuthPath || isPublicProductPath) {
            log.debug("Allowing public access to {}", path);
            filterChain.doFilter(sanitizedRequest, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Let Spring Security handle unauthenticated access for protected endpoints.
            filterChain.doFilter(sanitizedRequest, response);
            return;
        }

        try {
            String token = authHeader.substring(7);
            Claims claims = jwtUtil.validateAndExtract(token);

            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            if (role == null || role.isBlank()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            String normalizedRole = role.toUpperCase(Locale.ROOT);

            // Set authentication in Spring Security context
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            username, null,
                            Collections.singleton(() -> "ROLE_" + normalizedRole)
                    );
            SecurityContextHolder.getContext().setAuthentication(auth);

            // Forward trusted identity headers to downstream services.
            HttpServletRequest mutatedRequest = sanitizedRequest(request, username, normalizedRole);

            filterChain.doFilter(mutatedRequest, response);

        } catch (JwtException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}
