package dev.plantillalogin.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="refresh_tokens")
class RefreshTokenEntity {
    @Id UUID id;
    @Column(name="user_id",nullable=false) UUID userId;
    @Column(name="family_id",nullable=false) UUID familyId;
    @Column(name="token_hash",nullable=false,unique=true) String tokenHash;
    @Column(name="replaced_by_id") UUID replacedById;
    @Column(name="expires_at",nullable=false) Instant expiresAt;
    @Column(name="revoked_at") Instant revokedAt;
    @Column(name="revocation_reason") String revocationReason;
    @Column(name="created_at",nullable=false) Instant createdAt;
    protected RefreshTokenEntity() {}
}

