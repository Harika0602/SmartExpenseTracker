package com.example.smartexpensetracker.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

/*
 * JWT Token Provider: Responsible for generating, parsing, and validating JWT tokens.
 */
@Component
public class JwtTokenProvider {

    // JWT expiration time in milliseconds (default: 1 day = 86400000 ms)
    @Value("${jwt.expiration:86400000}")
    private long jwtExpirationMs;

    // JWT secret key. If not provided, a secure random key will be generated
    @Value("${jwt.secret:}")
    private String jwtSecret;

    private SecretKey key; // Secret key used for signing and verifying JWT

    /*
     * Initialize the secret key after bean creation.
     * If no secret is provided or it is too short, generate a secure random key for HS256.
     */
    @PostConstruct
    public void init() {
        if (jwtSecret == null || jwtSecret.isEmpty() || jwtSecret.getBytes().length < 32) {
            // Generate a secure random key for signing JWT
            key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            // Use user-provided secret (must be at least 32 bytes for HS256)
            key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        }
    }

    /*
     * Generate JWT token with username and roles.
     * @param username the username of the authenticated user
     * @param roles    list of roles of the user
     * @return a signed JWT token as a String
     */
    public String generateToken(String username, List<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs); // Set expiration

        return Jwts.builder()
                .setSubject(username)       // Set username as subject
                .claim("roles", roles)      // Include roles in token claims
                .setIssuedAt(now)           // Token issue date
                .setExpiration(expiryDate)  // Token expiration date
                .signWith(key)              // Sign token with secret key
                .compact();
    }

    /*
     * Extract username from JWT token.
     * @param token JWT token string
     * @return username stored in token
     */
    public String getUsernameFromJWT(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /*
     * Extract roles from JWT token.
     * @param token JWT token string
     * @return list of roles stored in token
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return (List<String>) claims.get("roles");
    }

    /*
     * Validate JWT token for integrity and expiration.
     * @param token JWT token string
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            System.out.println("Invalid JWT: " + ex.getMessage());
        }
        return false;
    }
}
