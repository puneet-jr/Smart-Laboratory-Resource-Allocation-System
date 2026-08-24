package com.smartlab.api.security;

import com.smartlab.api.domain.RefreshToken;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

/** Stores only a SHA-256 digest, rotates each successful refresh, and supports explicit revocation. */
@Service
public class RefreshTokenService {
    private final RefreshTokenRepository tokens;
    private final int lifetimeDays;
    private final SecureRandom random = new SecureRandom();
    public RefreshTokenService(RefreshTokenRepository tokens, @Value("${smartlab.jwt.refresh-expiration-days:7}") int lifetimeDays) {
        this.tokens = tokens; this.lifetimeDays = lifetimeDays;
    }
    @Transactional
    public String issue(User user) {
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new RefreshToken(UUID.randomUUID(), user, hash(raw), Instant.now().plus(lifetimeDays, ChronoUnit.DAYS), Instant.now()));
        return raw;
    }
    @Transactional
    public User consume(String raw) {
        RefreshToken token = tokens.findByTokenHashAndRevokedFalse(hash(raw))
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid"));
        if (!token.getExpiresAt().isAfter(Instant.now())) { token.revoke(); throw new IllegalArgumentException("Refresh token has expired"); }
        token.revoke();
        return token.getUser();
    }
    @Transactional
    public void revoke(String raw) { tokens.findByTokenHashAndRevokedFalse(hash(raw)).ifPresent(RefreshToken::revoke); }
    private String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception exception) { throw new IllegalStateException("SHA-256 unavailable", exception); }
    }
}
