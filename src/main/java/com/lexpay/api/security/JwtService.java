package com.lexpay.api.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lexpay.api.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Minimal JWT (HS256) implementation built on the JDK so the project needs no
 * third-party token library.
 */
@Service
public class JwtService {

    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Base64.Encoder BASE64_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_DECODER = Base64.getUrlDecoder();

    private final byte[] secret;
    private final long expirationSeconds;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-seconds:86400}") long expirationSeconds,
                      ObjectMapper objectMapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
        this.objectMapper = objectMapper;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", String.valueOf(user.getId()));
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole().name());
        payload.put("superAdmin", user.isSuperAdmin());
        payload.put("firmId", user.getLawFirmId());
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", now.plusSeconds(expirationSeconds).getEpochSecond());

        String signingInput = encode(HEADER) + "." + encode(writeJson(payload));
        return signingInput + "." + BASE64_ENCODER.encodeToString(hmac(signingInput));
    }

    public long expiresInSeconds() {
        return expirationSeconds;
    }

    public Long extractUserId(String token) {
        String[] parts = split(token);
        byte[] expected = hmac(parts[0] + "." + parts[1]);
        byte[] provided = BASE64_DECODER.decode(parts[2]);
        if (!MessageDigest.isEqual(expected, provided)) {
            throw new IllegalArgumentException("Invalid token signature");
        }

        JsonNode payload = readJson(new String(BASE64_DECODER.decode(parts[1]), StandardCharsets.UTF_8));
        JsonNode expiresAt = payload.get("exp");
        if (expiresAt == null || expiresAt.asLong() <= Instant.now().getEpochSecond()) {
            throw new IllegalArgumentException("Token has expired");
        }
        JsonNode subject = payload.get("sub");
        if (subject == null || subject.asText().isBlank()) {
            throw new IllegalArgumentException("Token is missing a subject");
        }
        return Long.valueOf(subject.asText());
    }

    private static String[] split(String token) {
        if (token == null) {
            throw new IllegalArgumentException("Missing token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Malformed token");
        }
        return parts;
    }

    private String encode(String value) {
        return BASE64_ENCODER.encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String writeJson(Map<String, Object> value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialise token payload", e);
        }
    }

    private JsonNode readJson(String value) {
        try {
            return objectMapper.readTree(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Malformed token payload", e);
        }
    }

    private byte[] hmac(String signingInput) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to sign token", e);
        }
    }
}
