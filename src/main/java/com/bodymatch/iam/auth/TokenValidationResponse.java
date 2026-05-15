package com.bodymatch.iam.auth;

public record TokenValidationResponse(boolean valid, String email) {
}
