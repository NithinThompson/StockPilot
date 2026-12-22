package com.stockpilot.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank(message = "Username or email is required") String username,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record RefreshRequest(
            @NotBlank(message = "Refresh token is required") String refreshToken
    ) {}

    public record UserInfo(
            Long id,
            String fullName,
            String username,
            String email,
            Boolean active,
            List<String> roles
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            UserInfo user
    ) {}
}
