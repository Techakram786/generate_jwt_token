package com.bsaapi.demo.utils;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JWTUtil {
    // 256-bit secret key for signing JWT (not encryption key)
    private static final Key SIGNING_KEY = Keys.hmacShaKeyFor("MySuperSecretSigningKey1234567890".getBytes());

    // 24 hours expiration
    private static final long EXPIRATION_MS = 1000 * 60 * 60 * 24;

    public static String generateToken(String encryptedData) {
        return Jwts.builder()
                .subject("EncryptedUserData")
                .claim("data", encryptedData)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(SIGNING_KEY)
                .compact();
    }

    public static String extractEncryptedData(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) SIGNING_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("data", String.class);
    }

    public static boolean isTokenValid(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith((SecretKey) SIGNING_KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Date expiration = claims.getExpiration();
            return expiration.after(new Date());
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            System.out.println("Token expired: " + e.getMessage());
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            System.out.println("Invalid token: " + e.getMessage());
            return false;
        }
    }

}
