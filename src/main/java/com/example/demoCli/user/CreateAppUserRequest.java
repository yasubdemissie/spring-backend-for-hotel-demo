package com.example.demoCli.user;

import java.util.List;

public record CreateAppUserRequest(
        String fullName,
        String username,
        String email,
        String password,
        List<RoleName> roles) {
}
