package dev.plantillalogin.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="password_reset_tokens")
class PasswordResetTokenEntity {
    @Id UUID id;
    @Column(name="user_id",nullable=false) UUID userId;
    @Column(name="token_hash",nullable=false,unique=true) String tokenHash;
    @Column(name="expires_at",nullable=false) Instant expiresAt;
    @Column(name="consumed_at") Instant consumedAt;
    @Column(name="created_at",nullable=false) Instant createdAt;
    protected PasswordResetTokenEntity() {}
}

