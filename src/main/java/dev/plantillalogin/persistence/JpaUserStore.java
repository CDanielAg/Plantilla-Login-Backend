package dev.plantillalogin.persistence;

import dev.plantillalogin.application.port.UserStore;
import dev.plantillalogin.domain.AuthUser;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;

@Component
class JpaUserStore implements UserStore {
    private final UserJpaRepository repository;
    JpaUserStore(UserJpaRepository repository) { this.repository = repository; }

    public Optional<AuthUser> findByEmail(String email) { return repository.findByEmail(email).map(this::toDomain); }
    public Optional<AuthUser> findById(UUID id) { return repository.findById(id).map(this::toDomain); }
    public AuthUser save(AuthUser user) {
        UserEntity entity = repository.findById(user.id()).orElseGet(UserEntity::new);
        entity.id=user.id(); entity.email=user.email(); entity.passwordHash=user.passwordHash(); entity.displayName=user.displayName();
        entity.status=user.status(); entity.emailVerifiedAt=user.emailVerifiedAt(); entity.createdAt=user.createdAt();
        entity.updatedAt=user.updatedAt(); entity.lastLoginAt=user.lastLoginAt();
        return toDomain(repository.save(entity));
    }
    private AuthUser toDomain(UserEntity e) { return new AuthUser(e.id,e.email,e.passwordHash,e.displayName,e.status,e.emailVerifiedAt,e.createdAt,e.updatedAt,e.lastLoginAt); }
}

