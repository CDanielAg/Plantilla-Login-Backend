package dev.plantillalogin.application;

import dev.plantillalogin.application.port.*;
import dev.plantillalogin.domain.*;
import dev.plantillalogin.infrastructure.TokenSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class AuthService {
    private final UserStore users; private final TokenStore tokens; private final PasswordHasher passwords; private final AccessTokenIssuer jwt; private final EmailSender emails; private final TokenSupport tokenSupport;
    private final Duration refreshTtl,verificationTtl,resetTtl; private final String publicUrl;
    AuthService(UserStore users,TokenStore tokens,PasswordHasher passwords,AccessTokenIssuer jwt,EmailSender emails,TokenSupport tokenSupport,
      @Value("${app.auth.refresh-ttl}") Duration refreshTtl,@Value("${app.auth.verification-ttl}") Duration verificationTtl,
      @Value("${app.auth.reset-ttl}") Duration resetTtl,@Value("${app.public-url}") String publicUrl){this.users=users;this.tokens=tokens;this.passwords=passwords;this.jwt=jwt;this.emails=emails;this.tokenSupport=tokenSupport;this.refreshTtl=refreshTtl;this.verificationTtl=verificationTtl;this.resetTtl=resetTtl;this.publicUrl=publicUrl;}

    @Transactional public RegisterResult register(String name,String rawEmail,String password){String email=normalize(rawEmail);Instant now=Instant.now();AuthUser user=users.findByEmail(email).orElse(null);if(user==null){user=users.save(new AuthUser(UUID.randomUUID(),email,passwords.hash(password),name.trim(),UserStatus.PENDING_VERIFICATION,null,now,now,null));}String raw=tokenSupport.generate();tokens.replaceVerification(user.id(),tokenSupport.hash(raw),now.plus(verificationTtl));emails.sendVerification(user.email(),user.displayName(),publicUrl+"/verify-email?token="+raw);return new RegisterResult("VERIFICATION_REQUIRED",mask(email),30);}
    @Transactional public void verify(String raw){var token=tokens.findVerification(tokenSupport.hash(raw)).orElseThrow(()->error("TOKEN_INVALID","Este enlace ya no es válido.",HttpStatus.BAD_REQUEST));Instant now=Instant.now();if(token.consumedAt()!=null)throw error("TOKEN_ALREADY_USED","Este enlace ya fue utilizado.",HttpStatus.CONFLICT);if(token.expiresAt().isBefore(now))throw error("TOKEN_EXPIRED","Este enlace venció.",HttpStatus.GONE);var u=requiredUser(token.userId());users.save(new AuthUser(u.id(),u.email(),u.passwordHash(),u.displayName(),UserStatus.ACTIVE,now,u.createdAt(),now,u.lastLoginAt()));tokens.consumeVerification(token.id(),now);}
    public void resend(String rawEmail){users.findByEmail(normalize(rawEmail)).filter(u->!u.isVerified()).ifPresent(u->{String raw=tokenSupport.generate();tokens.replaceVerification(u.id(),tokenSupport.hash(raw),Instant.now().plus(verificationTtl));emails.sendVerification(u.email(),u.displayName(),publicUrl+"/verify-email?token="+raw);});}
    @Transactional public SessionResult login(String rawEmail,String password){var u=users.findByEmail(normalize(rawEmail)).orElseThrow(this::invalidCredentials);if(!passwords.matches(password,u.passwordHash()))throw invalidCredentials();if(!u.isVerified())throw error("EMAIL_NOT_VERIFIED","Verifica tu correo antes de iniciar sesión.",HttpStatus.FORBIDDEN);Instant now=Instant.now();u=users.save(new AuthUser(u.id(),u.email(),u.passwordHash(),u.displayName(),u.status(),u.emailVerifiedAt(),u.createdAt(),now,now));return createSession(u,UUID.randomUUID(),null);}
    @Transactional public SessionResult refresh(String raw){String hash=tokenSupport.hash(raw);var stored=tokens.findRefresh(hash).orElseThrow(()->error("SESSION_INVALID","La sesión ya no es válida.",HttpStatus.UNAUTHORIZED));Instant now=Instant.now();if(stored.revokedAt()!=null){tokens.revokeFamily(stored.familyId(),"REUSE",now);throw error("SESSION_INVALID","La sesión ya no es válida.",HttpStatus.UNAUTHORIZED);}if(stored.expiresAt().isBefore(now))throw error("SESSION_INVALID","La sesión venció.",HttpStatus.UNAUTHORIZED);return createSession(requiredUser(stored.userId()),stored.familyId(),stored.id());}
    @Transactional public void logout(String raw){if(raw==null||raw.isBlank())return;tokens.findRefresh(tokenSupport.hash(raw)).ifPresent(t->tokens.revokeFamily(t.familyId(),"LOGOUT",Instant.now()));}
    public void forgot(String rawEmail){users.findByEmail(normalize(rawEmail)).ifPresent(u->{String raw=tokenSupport.generate();tokens.replacePasswordReset(u.id(),tokenSupport.hash(raw),Instant.now().plus(resetTtl));emails.sendPasswordReset(u.email(),u.displayName(),publicUrl+"/reset-password?token="+raw);});}
    @Transactional public void reset(String raw,String newPassword){var token=tokens.findPasswordReset(tokenSupport.hash(raw)).orElseThrow(()->error("TOKEN_INVALID","Este enlace ya no es válido.",HttpStatus.BAD_REQUEST));Instant now=Instant.now();if(token.consumedAt()!=null)throw error("TOKEN_ALREADY_USED","Este enlace ya fue utilizado.",HttpStatus.CONFLICT);if(token.expiresAt().isBefore(now))throw error("TOKEN_EXPIRED","Este enlace venció.",HttpStatus.GONE);var u=requiredUser(token.userId());users.save(new AuthUser(u.id(),u.email(),passwords.hash(newPassword),u.displayName(),u.status(),u.emailVerifiedAt(),u.createdAt(),now,u.lastLoginAt()));tokens.consumePasswordReset(token.id(),now);tokens.revokeUserSessions(u.id(),"PASSWORD_CHANGE",now);}
    @Transactional public void change(UUID id,String current,String next){var u=requiredUser(id);if(!passwords.matches(current,u.passwordHash()))throw invalidCredentials();Instant now=Instant.now();users.save(new AuthUser(u.id(),u.email(),passwords.hash(next),u.displayName(),u.status(),u.emailVerifiedAt(),u.createdAt(),now,u.lastLoginAt()));tokens.revokeUserSessions(id,"PASSWORD_CHANGE",now);}
    public AuthUser profile(UUID id){return requiredUser(id);}
    @Transactional public AuthUser updateProfile(UUID id,String name){var u=requiredUser(id);return users.save(new AuthUser(u.id(),u.email(),u.passwordHash(),name.trim(),u.status(),u.emailVerifiedAt(),u.createdAt(),Instant.now(),u.lastLoginAt()));}
    private SessionResult createSession(AuthUser u,UUID family,UUID rotateId){String raw=tokenSupport.generate();Instant expiry=Instant.now().plus(refreshTtl);if(rotateId==null)tokens.createRefresh(u.id(),family,tokenSupport.hash(raw),expiry);else tokens.rotateRefresh(rotateId,tokenSupport.hash(raw),expiry,Instant.now());var access=jwt.issue(u);return new SessionResult(access.value(),access.expiresIn().toSeconds(),raw,toProfile(u));}
    private AuthUser requiredUser(UUID id){return users.findById(id).orElseThrow(()->error("ACCOUNT_UNAVAILABLE","La cuenta no está disponible.",HttpStatus.FORBIDDEN));}
    private AuthException invalidCredentials(){return error("INVALID_CREDENTIALS","No pudimos iniciar sesión con esos datos.",HttpStatus.UNAUTHORIZED);}
    private AuthException error(String c,String m,HttpStatus s){return new AuthException(c,m,s);}
    private String normalize(String e){return e.trim().toLowerCase(Locale.ROOT);}
    private String mask(String e){int at=e.indexOf('@');return at<2?"***"+e.substring(Math.max(0,at)):e.charAt(0)+"***"+e.substring(at);}
    private Profile toProfile(AuthUser u){return new Profile(u.id(),u.displayName(),u.email(),u.isVerified(),u.createdAt(),u.lastLoginAt());}
    public record RegisterResult(String status,String maskedEmail,int resendAvailableInSeconds){}
    public record Profile(UUID id,String displayName,String email,boolean emailVerified,Instant createdAt,Instant lastLoginAt){}
    public record SessionResult(String accessToken,long expiresIn,String refreshToken,Profile user){}
}

