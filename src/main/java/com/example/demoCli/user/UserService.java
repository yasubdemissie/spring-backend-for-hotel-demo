package com.example.demoCli.user;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(
            AppUserRepository userRepository,
            RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public RoleResponse createRole(CreateRoleRequest request) {
        if (request == null || request.name() == null) {
            throw badRequest("Role name is required");
        }
        if (roleRepository.findByName(request.name()).isPresent()) {
            throw conflict("Role already exists: " + request.name());
        }
        Role role = new Role(request.name());
        return RoleResponse.from(roleRepository.save(role));
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> getRoles() {
        return roleRepository.findAll().stream()
                .map(RoleResponse::from)
                .toList();
    }

    @Transactional
    public AppUserResponse createUser(CreateAppUserRequest request) {
        if (request == null) {
            throw badRequest("User request is required");
        }

        String fullName = requireText(request.fullName(), "Full name");
        String username = requireText(request.username(), "Username");
        String email = requireText(request.email(), "Email");
        String password = requireText(request.password(), "Password");

        if (password.length() < 8) {
            throw badRequest("Password must contain at least 8 characters");
        }
        if (userRepository.existsByUsername(username)) {
            throw conflict("Username already exists: " + username);
        }
        if (userRepository.existsByEmail(email)) {
            throw conflict("Email already exists: " + email);
        }

        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));

        if (request.roles() != null) {
            for (RoleName roleName : request.roles()) {
                if (roleName != null) {
                    user.addRole(findRole(roleName));
                }
            }
        }

        return AppUserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<AppUserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(AppUserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppUserResponse getUser(Long id) {
        return AppUserResponse.from(findUser(id));
    }

    @Transactional
    public AppUserResponse assignRole(Long userId, RoleName roleName) {
        AppUser user = findUser(userId);
        Role role = findRole(roleName);
        user.addRole(role);
        return AppUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AppUserResponse removeRole(Long userId, RoleName roleName) {
        AppUser user = findUser(userId);
        Role role = findRole(roleName);
        user.removeRole(role);
        return AppUserResponse.from(userRepository.save(user));
    }

    @Transactional
    public AppUserResponse updateActiveStatus(Long id, boolean active) {
        AppUser user = findUser(id);
        user.setActive(active);
        return AppUserResponse.from(userRepository.save(user));
    }

    private AppUser findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + id));
    }

    private Role findRole(RoleName roleName) {
        if (roleName == null) {
            throw badRequest("Role name is required");
        }
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role not found: " + roleName));
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw badRequest(fieldName + " is required");
        }
        return value.trim();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
