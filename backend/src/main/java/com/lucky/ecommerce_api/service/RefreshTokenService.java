
package com.lucky.ecommerce_api.service;

import com.lucky.ecommerce_api.entity.RefreshToken;
import com.lucky.ecommerce_api.entity.User;
import com.lucky.ecommerce_api.exception.InvalidRefreshTokenException;
import com.lucky.ecommerce_api.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final long expiration;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${app.jwt.refresh-token-expiration}") long expiration
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.expiration = expiration;
    }

    @Transactional
    public RefreshTokenResult createSession(User user) {

        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);
        String familyId = UUID.randomUUID().toString();

        Instant expiresAt = Instant.now().plusMillis(expiration);

        RefreshToken refreshToken = RefreshToken.create(
                user,
                tokenHash,
                familyId,
                expiresAt
        );

        refreshTokenRepository.save(refreshToken);

        return new RefreshTokenResult(rawToken, expiresAt, user);
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public RefreshTokenResult rotate(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidRefreshTokenException(
                    "Refresh token is missing"
            );
        }

        String oldTokenHash = hashToken(rawToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(oldTokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"
                        )
                );

        if (oldToken.isRevoked()) {
            revokeTokenFamily(oldToken.getFamilyId());

            throw new InvalidRefreshTokenException(
                    "Refresh token reuse detected. Please log in again."
            );
        }

        if (oldToken.isExpired()) {
            oldToken.revoke(null);

            throw new InvalidRefreshTokenException(
                    "Refresh token has expired. Please log in again."
            );
        }

        User user = oldToken.getUser();

        if (!user.isEnabled()) {
            oldToken.revoke(null);

            throw new InvalidRefreshTokenException(
                    "User account is disabled"
            );
        }

        String newRawToken = generateRawToken();
        String newTokenHash = hashToken(newRawToken);

        Instant newExpiresAt = Instant.now().plusMillis(expiration);

        RefreshToken newToken = RefreshToken.create(
                user,
                newTokenHash,
                oldToken.getFamilyId(),
                newExpiresAt
        );

        oldToken.revoke(newTokenHash);
        refreshTokenRepository.save(newToken);

        return new RefreshTokenResult(
                newRawToken,
                newExpiresAt,
                user
        );
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        refreshTokenRepository.revokeAllActiveTokensForUser(userId);
    }

    @Transactional
    public void revoke(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .ifPresent(token -> {
                    if (!token.isRevoked()) {
                        token.revoke(null);
                    }
                });
    }

    private void revokeTokenFamily(String familyId) {

        List<RefreshToken> familyTokens =
                refreshTokenRepository
                        .findAllByFamilyIdAndRevokedAtIsNull(familyId);

        for (RefreshToken token : familyTokens) {
            token.revoke(null);
        }
    }

    public String hashToken(String rawToken) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    private String generateRawToken() {

        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    public record RefreshTokenResult(
            String rawToken,
            Instant expiresAt,
            User user
    ) {
    }
}
