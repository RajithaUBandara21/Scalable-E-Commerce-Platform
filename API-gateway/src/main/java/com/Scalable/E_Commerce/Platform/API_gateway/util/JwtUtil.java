package com.Scalable.E_Commerce.Platform.API_gateway.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.audience}")
    private String audience;

    public Claims validateAndExtract(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (!issuer.equals(claims.getIssuer())) {
            throw new io.jsonwebtoken.JwtException("Invalid token issuer");
        }

        Object tokenAudience = claims.get("aud");
        boolean audienceValid = false;
        if (tokenAudience instanceof String audienceClaim) {
            audienceValid = audience.equals(audienceClaim);
        } else if (tokenAudience instanceof Collection<?> audienceClaims) {
            audienceValid = audienceClaims.stream().anyMatch(audience::equals);
        }

        if (!audienceValid) {
            throw new io.jsonwebtoken.JwtException("Invalid token audience");
        }

        return claims;
    }
}
