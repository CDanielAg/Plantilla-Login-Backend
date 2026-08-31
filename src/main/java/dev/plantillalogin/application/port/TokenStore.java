package dev.plantillalogin.application.port;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TokenStore {
    void replaceVerification(UUID userId, String hash, Instant expiresAt);
    Optional<OneTimeToken> findVerification(String hash);
    void consumeVerification(UUID id, Instant consumedAt);
    void replacePasswordReset(UUID userId, String hash, Instant expiresAt);
    Optional<OneTimeToken> findPasswordReset(String hash);
    void consumePasswordReset(UUID id, Instant consumedAt);
    RefreshToken createRefresh(UUID userId, UUID familyId, String hash, Instant expiresAt);
    Optional<RefreshToken> findRefresh(String hash);
    RefreshToken rotateRefresh(UUID currentId, String newHash, Instant expiresAt, Instant now);
    void revokeFamily(UUID familyId, String reason, Instant now);
    void revokeUserSessions(UUID userId, String reason, Instant now);

    record OneTimeToken(UUID id, UUID userId, Instant expiresAt, Instant consumedAt) {}
    record RefreshToken(UUID id, UUID userId, UUID familyId, Instant expiresAt, Instant revokedAt) {}
}

