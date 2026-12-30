package com.example.demoCli.user;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/roles")
    public ResponseEntity<RoleResponse> createRole(
            @RequestBody CreateRoleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createRole(request));
    }

    @GetMapping("/roles")
    public List<RoleResponse> getRoles() {
        return userService.getRoles();
    }

    @PostMapping("/users")
    public ResponseEntity<AppUserResponse> createUser(
            @RequestBody CreateAppUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    @GetMapping("/users")
    public List<AppUserResponse> getUsers() {
        return userService.getUsers();
    }

    @GetMapping("/users/{id}")
    public AppUserResponse getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PostMapping("/users/{id}/roles/{roleName}")
    public AppUserResponse assignRole(
            @PathVariable Long id,
            @PathVariable RoleName roleName) {
        return userService.assignRole(id, roleName);
    }

    @DeleteMapping("/users/{id}/roles/{roleName}")
    public AppUserResponse removeRole(
            @PathVariable Long id,
            @PathVariable RoleName roleName) {
        return userService.removeRole(id, roleName);
    }

    @PatchMapping("/users/{id}/active")
    public AppUserResponse updateActiveStatus(
            @PathVariable Long id,
            @RequestBody boolean active) {
        return userService.updateActiveStatus(id, active);
    }
}
