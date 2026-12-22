package com.stockpilot.service;

import com.stockpilot.dto.AuthDtos.*;
import com.stockpilot.entity.Role;
import com.stockpilot.entity.User;
import com.stockpilot.exception.ApiException;
import com.stockpilot.repository.UserRepository;
import com.stockpilot.security.CustomUserDetailsService;
import com.stockpilot.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final CurrentUserService currentUserService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            CustomUserDetailsService userDetailsService,
            JwtService jwtService,
            CurrentUserService currentUserService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.currentUserService = currentUserService;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));

        User user = userRepository.findByUsername(request.username().trim())
                .or(() -> userRepository.findByEmail(request.username().trim()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid credentials"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        return new AuthResponse(accessToken, refreshToken, "Bearer", toUserInfo(user));
    }

    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();
        String username;
        try {
            username = jwtService.extractUsername(token);
            if (!"refresh".equals(jwtService.extractTokenType(token))) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Invalid refresh token");
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Invalid or expired refresh token");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        if (!jwtService.isTokenValid(token, userDetails) || !userDetails.isEnabled()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "Invalid or expired refresh token");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", "User not found"));

        String newAccess = jwtService.generateAccessToken(userDetails);
        String newRefresh = jwtService.generateRefreshToken(userDetails);
        return new AuthResponse(newAccess, newRefresh, "Bearer", toUserInfo(user));
    }

    public UserInfo me() {
        return toUserInfo(currentUserService.getCurrentUser());
    }

    private UserInfo toUserInfo(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getRoleName).sorted().toList();
        return new UserInfo(user.getId(), user.getFullName(), user.getUsername(), user.getEmail(), user.getActive(), roles);
    }
}
