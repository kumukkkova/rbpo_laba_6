
package ru.mtuci.jwtsessionmanagement.token;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Service;

import ru.mtuci.jwtsessionmanagement.config.JwtProperties;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey secretKey;

    public JwtService(JwtProperties properties) {
        this.properties = properties;

        byte[] keyBytes = properties.getSecret()
                .getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "JWT secret must contain exactly 32 bytes"
            );
        }

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(String username) {
        return generateToken(
                username,
                "access",
                properties.getAccessExpiration()
        );
    }

    public String generateRefreshToken(String username) {
        return generateToken(
                username,
                "refresh",
                properties.getRefreshExpiration()
        );
    }

    private String generateToken(
            String username,
            String type,
            long expiration
    ) {
        Instant now = Instant.now()
                .truncatedTo(java.time.temporal.ChronoUnit.SECONDS);

        Instant expiresAt = now.plusSeconds(expiration);

        return Jwts.builder()
                .subject(username)
                .id(UUID.randomUUID().toString())
                .claim("type", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public Claims validateAccessToken(String token) {
        return validateToken(token, "access");
    }

    public Claims validateRefreshToken(String token) {
        return validateToken(token, "refresh");
    }

    private Claims validateToken(String token, String expectedType) {

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getSubject() == null
                || claims.getId() == null
                || claims.get("type") == null) {
            throw new IllegalArgumentException(
                    "Required JWT claims are missing"
            );
        }

        if (!expectedType.equals(claims.get("type", String.class))) {
            throw new IllegalArgumentException(
                    "Invalid token type"
            );
        }

        return claims;
    }
}
