package com.bodymatch.iam.auth;

import com.bodymatch.iam.role.Role;
import com.bodymatch.iam.user.User;

import java.util.Set;
import java.util.stream.Collectors;

public record AuthenticatedUserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String accessToken,
        String refreshToken,
        Set<String> roles) {

    public static AuthenticatedUserResponse from(User user, String accessToken, String refreshToken) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getStringName)
                .collect(Collectors.toSet());
        return new AuthenticatedUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                accessToken,
                refreshToken,
                roleNames);
    }
}
