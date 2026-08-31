package dev.plantillalogin.persistence;

import dev.plantillalogin.application.port.TokenStore;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
class JpaTokenStore implements TokenStore {
    private final VerificationTokenRepository verifications;
    private final PasswordResetTokenRepository resets;
    private final RefreshTokenRepository refreshes;
    JpaTokenStore(VerificationTokenRepository v, PasswordResetTokenRepository p, RefreshTokenRepository r) { verifications=v; resets=p; refreshes=r; }

    @Transactional public void replaceVerification(UUID userId,String hash,Instant expiry) {
        verifications.deleteByUserId(userId); var e=new VerificationTokenEntity(); e.id=UUID.randomUUID(); e.userId=userId; e.tokenHash=hash; e.expiresAt=expiry; e.createdAt=Instant.now(); verifications.save(e);
    }
    public Optional<OneTimeToken> findVerification(String hash) { return verifications.findByTokenHash(hash).map(e->new OneTimeToken(e.id,e.userId,e.expiresAt,e.consumedAt)); }
    @Transactional public void consumeVerification(UUID id,Instant at) { var e=verifications.findById(id).orElseThrow(); e.consumedAt=at; verifications.save(e); }
    @Transactional public void replacePasswordReset(UUID userId,String hash,Instant expiry) {
        resets.deleteByUserId(userId); var e=new PasswordResetTokenEntity(); e.id=UUID.randomUUID(); e.userId=userId; e.tokenHash=hash; e.expiresAt=expiry; e.createdAt=Instant.now(); resets.save(e);
    }
    public Optional<OneTimeToken> findPasswordReset(String hash) { return resets.findByTokenHash(hash).map(e->new OneTimeToken(e.id,e.userId,e.expiresAt,e.consumedAt)); }
    @Transactional public void consumePasswordReset(UUID id,Instant at) { var e=resets.findById(id).orElseThrow(); e.consumedAt=at; resets.save(e); }
    public RefreshToken createRefresh(UUID userId,UUID familyId,String hash,Instant expiry) { var e=new RefreshTokenEntity(); e.id=UUID.randomUUID(); e.userId=userId;e.familyId=familyId;e.tokenHash=hash;e.expiresAt=expiry;e.createdAt=Instant.now();return map(refreshes.save(e)); }
    public Optional<RefreshToken> findRefresh(String hash) { return refreshes.findByTokenHash(hash).map(this::map); }
    @Transactional public RefreshToken rotateRefresh(UUID currentId,String newHash,Instant expiry,Instant now) { var old=refreshes.findById(currentId).orElseThrow(); old.revokedAt=now;old.revocationReason="ROTATED"; var next=new RefreshTokenEntity();next.id=UUID.randomUUID();next.userId=old.userId;next.familyId=old.familyId;next.tokenHash=newHash;next.expiresAt=expiry;next.createdAt=now;old.replacedById=next.id;refreshes.save(old);return map(refreshes.save(next)); }
    @Transactional public void revokeFamily(UUID familyId,String reason,Instant now) { refreshes.revokeFamily(familyId,reason,now); }
    @Transactional public void revokeUserSessions(UUID userId,String reason,Instant now) { refreshes.revokeUser(userId,reason,now); }
    private RefreshToken map(RefreshTokenEntity e){return new RefreshToken(e.id,e.userId,e.familyId,e.expiresAt,e.revokedAt);}
}

