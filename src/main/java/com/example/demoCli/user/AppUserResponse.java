package com.example.demoCli.user;

import java.time.OffsetDateTime;
import java.util.List;

public record AppUserResponse(
        Long id,
        String fullName,
        String username,
        String email,
        boolean active,
        OffsetDateTime createdAt,
        List<RoleName> roles) {

    public static AppUserResponse from(AppUser user) {
        return new AppUserResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getEmail(),
                user.isActive(),
                user.getCreatedAt(),
                user.getRoles().stream()
                        .map(Role::getName)
                        .sorted()
                        .toList());
    }
}
