package com.sipantau.sipantau_api.security;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final String SECRET_KEY = 
        "sipantau-secret-key-sipantau-secret-key-123456";
    
    private Key getSignKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generateToken(String username, String role) {
        return Jwts.builder()
            .subject(username)
            .claim("role", role)
            .issuedAt(new Date())
            .expiration(
                new Date(
                    System.currentTimeMillis()
                        + 1000 * 60 * 60))
            .signWith(getSignKey())
            .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser()
            .verifyWith((javax.crypto.SecretKey) getSignKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    public boolean isTokenValid(
        String token,
        String username) {

            String extractedUsername = extractUsername(token);
            return extractedUsername.equals(username)
                && !isTokenExpired(token);
        }
    
    private Date extractExpiration(String token) {

        return Jwts.parser()
            .verifyWith((javax.crypto.SecretKey) getSignKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getExpiration();
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String extractRole(String token) {
        return Jwts.parser()
            .verifyWith((javax.crypto.SecretKey) getSignKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("role", String.class);
    }
}