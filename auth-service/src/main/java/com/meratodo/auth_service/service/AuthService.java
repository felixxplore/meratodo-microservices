package com.meratodo.auth_service.service;

import com.meratodo.auth_service.dto.LoginRequest;
import com.meratodo.auth_service.dto.RegisterRequest;
import com.meratodo.auth_service.dto.TokenResponse;
import com.meratodo.auth_service.model.UserCredential;

import javax.security.auth.login.AccountLockedException;

public interface AuthService {
    // User lifecycle
    void register(RegisterRequest dto);
    void verifyEmail(String token);

    // Login & Authentication
    TokenResponse login(LoginRequest dto);
    TokenResponse refreshToken(String refreshToken);
    UserCredential getUserFromToken(String token);
    void logout(String accessToken);

    // Password Reset
    void requestPasswordReset(String email);
    void resetPassword(String token, String newPassword);
}
