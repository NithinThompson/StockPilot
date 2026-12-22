package com.stockpilot.service;

import com.stockpilot.dto.MasterDtos.*;
import com.stockpilot.entity.Role;
import com.stockpilot.entity.User;
import com.stockpilot.exception.ConflictException;
import com.stockpilot.exception.ResourceNotFoundException;
import com.stockpilot.repository.RoleRepository;
import com.stockpilot.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDto> listUsers() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req) {
        String username = req.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("DUPLICATE_USERNAME", "Username already exists: " + username);
        }
        String email = req.email() != null && !req.email().isBlank() ? req.email().trim() : null;
        if (email != null && userRepository.existsByEmail(email)) {
            throw new ConflictException("DUPLICATE_EMAIL", "Email already exists: " + email);
        }
        String roleName = req.role().trim().toUpperCase();
        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setActive(true);
        user.setRoles(Set.of(role));
        return toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setFullName(req.fullName().trim());
        if (req.email() != null && !req.email().isBlank()) {
            String email = req.email().trim();
            if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new ConflictException("DUPLICATE_EMAIL", "Email already exists: " + email);
            }
            user.setEmail(email);
        }
        if (req.password() != null && !req.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(req.password()));
        }
        if (req.role() != null && !req.role().isBlank()) {
            Role role = roleRepository.findByRoleName(req.role().trim().toUpperCase())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + req.role()));
            user.setRoles(Set.of(role));
        }
        if (req.active() != null) {
            user.setActive(req.active());
        }
        return toDto(userRepository.save(user));
    }

    private UserDto toDto(User u) {
        List<String> roles = u.getRoles().stream().map(Role::getRoleName).sorted().toList();
        return new UserDto(u.getId(), u.getFullName(), u.getUsername(), u.getEmail(), u.getActive(), roles, u.getCreatedAt());
    }
}
