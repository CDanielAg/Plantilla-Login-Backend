package dev.plantillalogin.presentation.api;

import dev.plantillalogin.application.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/v1/users")
class UserController {
    private final AuthService service; UserController(AuthService service){this.service=service;}
    @GetMapping("/me") AuthService.Profile me(@AuthenticationPrincipal UUID id){return profile(service.profile(id));}
    @PatchMapping("/me") AuthService.Profile update(@AuthenticationPrincipal UUID id,@Valid @RequestBody UpdateProfileRequest r){return profile(service.updateProfile(id,r.displayName()));}
    private AuthService.Profile profile(dev.plantillalogin.domain.AuthUser u){return new AuthService.Profile(u.id(),u.displayName(),u.email(),u.isVerified(),u.createdAt(),u.lastLoginAt());}
    record UpdateProfileRequest(@NotBlank @Size(max=120) String displayName){}
}

