package com.bodymatch.iam.user;

import java.util.List;

public record AssignRolesRequest(List<String> roles) {
}
