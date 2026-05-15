package com.bodymatch.iam.auth;

import java.util.List;

public record SignUpRequest(
        String email,
        String password,
        String firstName,
        String lastName,
        String phone,
        List<String> roles) {
}
