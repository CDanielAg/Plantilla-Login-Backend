package dev.plantillalogin.application.port;

import dev.plantillalogin.domain.AuthUser;
import java.time.Duration;

public interface AccessTokenIssuer {
    IssuedToken issue(AuthUser user);
    record IssuedToken(String value, Duration expiresIn) {}
}

