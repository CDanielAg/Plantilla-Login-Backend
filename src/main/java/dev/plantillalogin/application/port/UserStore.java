package dev.plantillalogin.application.port;

import dev.plantillalogin.domain.AuthUser;
import java.util.Optional;
import java.util.UUID;

public interface UserStore {
    Optional<AuthUser> findByEmail(String email);
    Optional<AuthUser> findById(UUID id);
    AuthUser save(AuthUser user);
}

