package dev.plantillalogin.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AuthUserTest {
  @Test
  void verifiedUserCanAuthenticate() {
    var now = Instant.now();
    var user = new AuthUser(UUID.randomUUID(), "ana@example.com", "hash", "Ana",
        UserStatus.ACTIVE, now, now, now, null);

    assertThat(user.isVerified()).isTrue();
    assertThat(user.status()).isEqualTo(UserStatus.ACTIVE);
  }
}
