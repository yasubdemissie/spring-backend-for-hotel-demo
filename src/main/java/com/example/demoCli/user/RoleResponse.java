package com.example.demoCli.user;

public record RoleResponse(Long id, RoleName name) {

    public static RoleResponse from(Role role) {
        return new RoleResponse(role.getId(), role.getName());
    }
}
