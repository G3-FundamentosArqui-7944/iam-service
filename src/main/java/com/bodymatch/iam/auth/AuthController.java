package com.bodymatch.iam.auth;

import com.bodymatch.iam.user.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/authentication", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Authentication and Identity Management Endpoints")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/sign-up/athlete")
    public ResponseEntity<UserResponse> signUpAthlete(@RequestBody SignUpRequest request) {
        var withRole = new SignUpRequest(
                request.email(), request.password(), request.firstName(), request.lastName(), request.phone(),
                List.of("ROLE_ATHLETE"));
        return signUpInternal(withRole);
    }

    @PostMapping("/sign-up/coach")
    public ResponseEntity<UserResponse> signUpCoach(@RequestBody SignUpRequest request) {
        var withRole = new SignUpRequest(
                request.email(), request.password(), request.firstName(), request.lastName(), request.phone(),
                List.of("ROLE_COACH"));
        return signUpInternal(withRole);
    }

    @PostMapping("/sign-up")
    public ResponseEntity<UserResponse> signUp(@RequestBody SignUpRequest request) {
        return signUpInternal(request);
    }

    @PostMapping("/sign-in")
    public ResponseEntity<AuthenticatedUserResponse> signIn(@RequestBody SignInRequest request) {
        return authService.signIn(request)
                .map(triple -> AuthenticatedUserResponse.from(triple.getLeft(), triple.getMiddle(), triple.getRight()))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthenticatedUserResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken())
                .map(triple -> AuthenticatedUserResponse.from(triple.getLeft(), triple.getMiddle(), triple.getRight()))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/sign-out")
    public ResponseEntity<Void> signOut(@RequestBody RefreshTokenRequest request) {
        authService.revoke(request.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate-token")
    public ResponseEntity<TokenValidationResponse> validateToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.validateAccessToken(request.refreshToken()));
    }

    private ResponseEntity<UserResponse> signUpInternal(SignUpRequest request) {
        return authService.signUp(request)
                .map(UserResponse::from)
                .map(response -> new ResponseEntity<>(response, HttpStatus.CREATED))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }
}
