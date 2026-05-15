package com.bodymatch.iam.user;

import com.bodymatch.iam.role.Role;

import java.util.List;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        boolean active,
        boolean emailVerified,
        List<String> roles) {

    public static UserResponse from(User user) {
        var roles = user.getRoles().stream().map(Role::getStringName).toList();
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.isActive(),
                user.isEmailVerified(),
                roles);
    }
}
