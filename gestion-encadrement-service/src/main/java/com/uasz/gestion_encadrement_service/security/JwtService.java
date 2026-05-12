package com.uasz.gestion_encadrement_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Long extractUserId(String token) {
        Object id = extractAllClaims(token).get("id");

        if (id == null) {
            throw new RuntimeException("Le token JWT ne contient pas l'id utilisateur.");
        }

        if (id instanceof Integer i) return i.longValue();
        if (id instanceof Long l) return l;

        return Long.parseLong(id.toString());
    }

    public String extractRole(String token) {
        Object role = extractAllClaims(token).get("role");
        return role == null ? "" : role.toString().replace("ROLE_", "");
    }

    public String extractNomComplet(String token) {
        Claims claims = extractAllClaims(token);

        String prenom = claims.get("prenom", String.class);
        String nom = claims.get("nom", String.class);

        prenom = prenom == null ? "" : prenom;
        nom = nom == null ? "" : nom;

        return (prenom + " " + nom).trim();
    }

    public boolean isTokenValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration == null || expiration.before(new Date());
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}