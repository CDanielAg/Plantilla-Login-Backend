package dev.plantillalogin.domain;

import java.time.Instant;
import java.util.UUID;

public record AuthUser(UUID id, String email, String passwordHash, String displayName,
                       UserStatus status, Instant emailVerifiedAt, Instant createdAt,
                       Instant updatedAt, Instant lastLoginAt) {
    public boolean isVerified() { return status == UserStatus.ACTIVE && emailVerifiedAt != null; }
}

