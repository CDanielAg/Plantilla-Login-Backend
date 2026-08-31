package dev.plantillalogin.infrastructure;

import dev.plantillalogin.application.port.*;
import dev.plantillalogin.domain.AuthUser;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Component;
import java.security.*;
import java.security.spec.*;
import java.time.*;
import java.util.Base64;

@Component
class ArgonPasswordHasher implements PasswordHasher {
    private final Argon2PasswordEncoder delegate = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    public String hash(String raw) { return delegate.encode(raw); }
    public boolean matches(String raw,String encoded) { return delegate.matches(raw,encoded); }
}

@Component
public class SecurityAdapters implements AccessTokenIssuer {
    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final String issuer;
    private final String audience;
    private final Duration ttl;

    SecurityAdapters(@Value("${app.jwt.private-key:}") String privateDer,
                     @Value("${app.jwt.public-key:}") String publicDer,
                     @Value("${app.jwt.issuer}") String issuer,
                     @Value("${app.jwt.audience}") String audience,
                     @Value("${app.jwt.access-ttl}") Duration ttl) throws GeneralSecurityException {
        this.issuer=issuer; this.audience=audience; this.ttl=ttl;
        if (!privateDer.isBlank() && !publicDer.isBlank()) {
            var factory=KeyFactory.getInstance("RSA");
            this.privateKey=factory.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateDer)));
            this.publicKey=factory.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicDer)));
        } else {
            var generator=KeyPairGenerator.getInstance("RSA"); generator.initialize(2048); var pair=generator.generateKeyPair();
            this.privateKey=pair.getPrivate(); this.publicKey=pair.getPublic();
        }
    }
    public IssuedToken issue(AuthUser user) {
        Instant now=Instant.now();
        String token=Jwts.builder().subject(user.id().toString()).issuer(issuer).audience().add(audience).and()
            .issuedAt(java.util.Date.from(now)).expiration(java.util.Date.from(now.plus(ttl)))
            .claim("email",user.email()).claim("name",user.displayName()).signWith(privateKey).compact();
        return new IssuedToken(token,ttl);
    }
    public PublicKey publicKey(){return publicKey;}
    public String issuer(){return issuer;}
    public String audience(){return audience;}
}

