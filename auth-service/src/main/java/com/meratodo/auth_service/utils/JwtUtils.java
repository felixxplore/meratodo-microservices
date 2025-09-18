package com.meratodo.auth_service.utils;


import com.meratodo.auth_service.model.UserCredential;
import io.github.cdimascio.dotenv.Dotenv;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtUtils {
    private static final Dotenv dotenv = Dotenv.load();

    private final String accessTokenExpiry = dotenv.get("APP_JWT_ACCESS_TOKEN_EXPIRY");

    private final String refreshTokenExpiry = dotenv.get("APP_JWT_REFRESH_TOKEN_EXPIRY");


    private PrivateKey privateKey; // to store the private key

    @Getter
    private PublicKey publicKey; // to store the public key

    @Getter
    private final String keyId = UUID.randomUUID().toString(); // unique id for key pair (for rotation)

    @PostConstruct
    public void init() {
        try {
            // Load from classpath
            String privateKeyPem = new String(new ClassPathResource("keys/private_key.pem").getInputStream().readAllBytes())
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            String publicKeyPem = new String(new ClassPathResource("keys/public_key.pem").getInputStream().readAllBytes())
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyPem)));
            publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyPem)));
        } catch (Exception ex) {
            throw new RuntimeException("Failed to load keys", ex);
        }
    }

    public String generateAccessToken(UserCredential user) {
        long expiry = parseDuration(accessTokenExpiry);
        return Jwts.builder()
                .header().add("kid", keyId).and()
                .subject(user.getEmail())
                .claim("role", user.getRole())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiry))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public String generateRefreshToken(UserCredential user) {
        long expiry = parseDuration(refreshTokenExpiry);
        return Jwts.builder()
                .header().add("kid", keyId).and()
                .subject(user.getEmail())
                .claim("role", user.getRole())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiry))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload().getSubject();

    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(publicKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    private long parseDuration(String duration) {
        if (duration.endsWith("m")) {
            return Long.parseLong(duration.replace("m", "")) * 60 * 1000;
        } else if (duration.endsWith("d")) {
            return Long.parseLong(duration.replace("d", "")) * 24 * 60 * 60 * 1000;
        }
        throw new IllegalArgumentException("Invalid Duration format");
    }
}
