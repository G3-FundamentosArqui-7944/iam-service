package com.bodymatch.iam.auth;

import com.bodymatch.iam.config.HashingService;
import com.bodymatch.iam.config.JwtService;
import com.bodymatch.iam.role.Role;
import com.bodymatch.iam.role.RoleRepository;
import com.bodymatch.iam.role.Roles;
import com.bodymatch.iam.user.User;
import com.bodymatch.iam.user.UserRepository;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final HashingService hashingService;
    private final JwtService jwtService;

    @Value("${authorization.jwt.refresh.expiration.days:30}")
    private int refreshExpirationDays;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            HashingService hashingService,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.hashingService = hashingService;
        this.jwtService = jwtService;
    }

    @Transactional
    public Optional<User> signUp(SignUpRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists: " + request.email());
        }
        var resolvedRoles = new ArrayList<Role>();
        if (request.roles() == null || request.roles().isEmpty()) {
            roleRepository.findByName(Roles.ROLE_ATHLETE).ifPresent(resolvedRoles::add);
        } else {
            for (var requested : request.roles()) {
                var roleEnum = Roles.valueOf(requested);
                var persisted = roleRepository.findByName(roleEnum)
                        .orElseThrow(() -> new IllegalArgumentException("Role not found: " + requested));
                resolvedRoles.add(persisted);
            }
        }
        var user = new User(
                request.email(),
                hashingService.encode(request.password()),
                request.firstName(),
                request.lastName(),
                request.phone(),
                resolvedRoles
        );
        userRepository.save(user);
        return userRepository.findByEmail(request.email());
    }

    @Transactional
    public Optional<ImmutableTriple<User, String, String>> signIn(SignInRequest request) {
        var user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!user.isActive()) {
            throw new IllegalStateException("User is deactivated");
        }
        if (!hashingService.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        var accessToken = jwtService.generateToken(user.getEmail());
        var refresh = createRefreshTokenFor(user.getId());
        return Optional.of(new ImmutableTriple<>(user, accessToken, refresh.getToken()));
    }

    @Transactional
    public Optional<ImmutableTriple<User, String, String>> refresh(String refreshToken) {
        var refresh = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token not found"));
        if (!refresh.isUsable()) {
            throw new IllegalStateException("Refresh token is expired or revoked");
        }
        var user = userRepository.findById(refresh.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found for refresh token"));
        if (!user.isActive()) {
            throw new IllegalStateException("User is deactivated");
        }
        refresh.revoke();
        refreshTokenRepository.save(refresh);
        var accessToken = jwtService.generateToken(user.getEmail());
        var newRefresh = createRefreshTokenFor(user.getId());
        return Optional.of(new ImmutableTriple<>(user, accessToken, newRefresh.getToken()));
    }

    @Transactional
    public void revoke(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(refresh -> {
            refresh.revoke();
            refreshTokenRepository.save(refresh);
        });
    }

    public TokenValidationResponse validateAccessToken(String token) {
        boolean valid = jwtService.validateToken(token);
        String email = valid ? jwtService.getEmailFromToken(token) : null;
        return new TokenValidationResponse(valid, email);
    }

    private RefreshToken createRefreshTokenFor(Long userId) {
        var expiresAt = Instant.now().plus(refreshExpirationDays, ChronoUnit.DAYS);
        return refreshTokenRepository.save(new RefreshToken(userId, expiresAt));
    }
}
