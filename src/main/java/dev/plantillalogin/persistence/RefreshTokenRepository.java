package dev.plantillalogin.persistence;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {
    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);
    @Modifying @Query("update RefreshTokenEntity r set r.revokedAt=:now, r.revocationReason=:reason where r.familyId=:family and r.revokedAt is null")
    void revokeFamily(@Param("family") UUID family, @Param("reason") String reason, @Param("now") Instant now);
    @Modifying @Query("update RefreshTokenEntity r set r.revokedAt=:now, r.revocationReason=:reason where r.userId=:user and r.revokedAt is null")
    void revokeUser(@Param("user") UUID user, @Param("reason") String reason, @Param("now") Instant now);
}

