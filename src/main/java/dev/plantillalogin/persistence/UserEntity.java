package dev.plantillalogin.persistence;

import dev.plantillalogin.domain.UserStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "users")
class UserEntity {
    @Id UUID id;
    @Column(nullable=false, unique=true, length=320) String email;
    @Column(name="password_hash", nullable=false) String passwordHash;
    @Column(name="display_name", nullable=false, length=120) String displayName;
    @Enumerated(EnumType.STRING) @Column(nullable=false) UserStatus status;
    @Column(name="email_verified_at") Instant emailVerifiedAt;
    @Column(name="last_login_at") Instant lastLoginAt;
    @Column(name="created_at", nullable=false) Instant createdAt;
    @Column(name="updated_at", nullable=false) Instant updatedAt;
    @Version long version;
    protected UserEntity() {}
}

