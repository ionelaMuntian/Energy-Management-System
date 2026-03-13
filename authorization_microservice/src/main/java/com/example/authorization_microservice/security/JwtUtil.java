package com.example.authorization_microservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {

    // Must be >= 32 bytes for HS256. Put this in application.properties or env.
    @Value("${security.jwt.secret:this_is_a_demo_secret_key_with_32+_bytes_123456}")
    private String secret;

    private SecretKey key() {
        // Uses raw bytes (NOT Base64). Enforces proper size.
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private static final long EXPIRATION_MS = 86400000L; // 1 day

    public String generateToken(UUID userId, String username, String role) {
        return Jwts.builder()
                .claim("userId", userId.toString())
                .claim("username", username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** Parsed view of the JWT claims we care about. */
    public static record ParsedClaims(String userId, String username, String role) {}

    /**
     * Validates signature & expiration and returns selected claims.
     * Throws JwtException (or IllegalArgumentException) if invalid.
     */
    public ParsedClaims parseAndValidate(String jwt) throws JwtException, IllegalArgumentException {
        Jws<Claims> jws = Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(jwt);

        Claims c = jws.getBody();
        String userId   = c.get("userId", String.class);
        String username = c.get("username", String.class);
        String role     = c.get("role", String.class);

        return new ParsedClaims(userId, username, role);
    }
}
