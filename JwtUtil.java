package com.example.demo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

public class JwtUtil {

    // ✅ SECRET (must be at least 32 chars for HS256)
    private static final String SECRET =
            "mysecretkeymysecretkeymysecretkey12";

    private static final Key KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes());

    // =========================
    // GENERATE TOKEN
    // =========================
    public static String generateToken(String email, String role) {

        return Jwts.builder()
                .setSubject(email)
                // ✅ IMPORTANT: ROLE_ prefix
                .claim("role", "ROLE_" + role)
                .setIssuedAt(new Date())
                
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)
)

                .signWith(KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    // =========================
    // VALIDATE TOKEN
    // =========================
    public static void validateToken(String token) {
        Jwts.parser()
                .setSigningKey(KEY)
                .parseClaimsJws(token);
    }

    // =========================
    // GET EMAIL
    // =========================
    public static String getEmail(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(KEY)
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    // =========================
    // GET ROLE
    // =========================
    public static String getRole(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(KEY)
                .parseClaimsJws(token)
                .getBody();

        return claims.get("role", String.class);
    }

    public static String generateAccessToken(String email, String role) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'generateAccessToken'");
    }

    public static String generateRefreshToken(String email) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'generateRefreshToken'");
    }
}
