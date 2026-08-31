package dev.plantillalogin.presentation.api;

import dev.plantillalogin.application.AuthService;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;

@RestController @RequestMapping("/api/v1/auth")
class AuthController {
    private static final String COOKIE="refresh_token";
    private final AuthService service; private final boolean secure; private final Duration refreshTtl;
    AuthController(AuthService service,@Value("${app.auth.cookie-secure}") boolean secure,@Value("${app.auth.refresh-ttl}") Duration refreshTtl){this.service=service;this.secure=secure;this.refreshTtl=refreshTtl;}
    @PostMapping("/register") ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){return ResponseEntity.accepted().body(service.register(r.displayName(),r.email(),r.password()));}
    @PostMapping("/verify-email") @ResponseStatus(HttpStatus.NO_CONTENT) void verify(@Valid @RequestBody TokenRequest r){service.verify(r.token());}
    @PostMapping("/resend-verification") ResponseEntity<?> resend(@Valid @RequestBody EmailRequest r){service.resend(r.email());return ResponseEntity.accepted().body(new Accepted("REQUEST_ACCEPTED","Si existe una cuenta pendiente, enviaremos un enlace."));}
    @PostMapping("/login") ResponseEntity<?> login(@Valid @RequestBody LoginRequest r){return session(service.login(r.email(),r.password()));}
    @PostMapping("/refresh") ResponseEntity<?> refresh(@CookieValue(name=COOKIE,required=false) String token){return session(service.refresh(token));}
    @PostMapping("/logout") ResponseEntity<Void> logout(@CookieValue(name=COOKIE,required=false) String token){service.logout(token);return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,clearCookie().toString()).build();}
    @PostMapping("/forgot-password") ResponseEntity<?> forgot(@Valid @RequestBody EmailRequest r){service.forgot(r.email());return ResponseEntity.accepted().body(new Accepted("REQUEST_ACCEPTED","Si existe una cuenta, enviaremos un enlace de recuperación."));}
    @PostMapping("/reset-password") @ResponseStatus(HttpStatus.NO_CONTENT) void reset(@Valid @RequestBody ResetRequest r){service.reset(r.token(),r.newPassword());}
    @PostMapping("/change-password") @ResponseStatus(HttpStatus.NO_CONTENT) void change(@org.springframework.security.core.annotation.AuthenticationPrincipal java.util.UUID id,@Valid @RequestBody ChangeRequest r){service.change(id,r.currentPassword(),r.newPassword());}
    private ResponseEntity<?> session(AuthService.SessionResult s){var body=new SessionResponse(s.accessToken(),"Bearer",s.expiresIn(),s.user());return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie(s.refreshToken()).toString()).body(body);}
    private ResponseCookie cookie(String value){return ResponseCookie.from(COOKIE,value).httpOnly(true).secure(secure).sameSite("Lax").path("/api/v1/auth").maxAge(refreshTtl).build();}
    private ResponseCookie clearCookie(){return ResponseCookie.from(COOKIE,"").httpOnly(true).secure(secure).sameSite("Lax").path("/api/v1/auth").maxAge(Duration.ZERO).build();}
    record RegisterRequest(@NotBlank @Size(max=120) String displayName,@NotBlank @Email @Size(max=320) String email,@NotBlank @Size(min=12,max=128) String password,@AssertTrue boolean termsAccepted){}
    record LoginRequest(@NotBlank @Email String email,@NotBlank String password){}
    record EmailRequest(@NotBlank @Email String email){}
    record TokenRequest(@NotBlank @Size(max=256) String token){}
    record ResetRequest(@NotBlank String token,@NotBlank @Size(min=12,max=128) String newPassword){}
    record ChangeRequest(@NotBlank String currentPassword,@NotBlank @Size(min=12,max=128) String newPassword){}
    record Accepted(String status,String message){}
    record SessionResponse(String accessToken,String tokenType,long expiresIn,AuthService.Profile user){}
}

