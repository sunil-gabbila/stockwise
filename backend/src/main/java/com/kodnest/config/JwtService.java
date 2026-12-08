package com.kodnest.config;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final byte[] secret;
    private final long expirationSeconds;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-hours}") long expirationHours) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationHours * 3600;
    }
    public String create(String email) {
        String header = base64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        long expiresAt = Instant.now().getEpochSecond() + expirationSeconds;
        String payload = base64("{\"sub\":\"" + escape(email) + "\",\"exp\":" + expiresAt + "}");
        return header + "." + payload + "." + signature(header + "." + payload);
    }
    public String subject(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3 || !constantTime(parts[2], signature(parts[0] + "." + parts[1]))) return null;
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            java.util.regex.Matcher match = java.util.regex.Pattern.compile("\\\"sub\\\":\\\"([^\\\"]+)\\\".*?\\\"exp\\\":(\\d+)").matcher(payload);
            if (!match.find() || Long.parseLong(match.group(2)) <= Instant.now().getEpochSecond()) return null;
            return match.group(1);
        } catch (Exception ignored) { return null; }
    }
    private String signature(String value) {
        try { Mac mac = Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret, "HmacSHA256")); return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception exception) { throw new IllegalStateException("JWT signing is unavailable", exception); }
    }
    private String base64(String value) { return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8)); }
    private String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
    private boolean constantTime(String left, String right) { return java.security.MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8)); }
}
