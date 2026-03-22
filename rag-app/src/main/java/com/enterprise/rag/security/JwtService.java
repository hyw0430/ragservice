package com.enterprise.rag.security;

import com.enterprise.rag.properties.RagSecurityProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final RagSecurityProperties securityProperties;

    public JwtService(RagSecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public String createToken(String username) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(securityProperties.getJwtExpirationMinutes() * 60L);
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey())
                .compact();
    }

    public String parseUsername(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    private SecretKey signingKey() {
        byte[] bytes = securityProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("rag.security.jwt-secret must be at least 32 bytes for HS256");
        }
        return Keys.hmacShaKeyFor(bytes);
    }
}
