package com.meratodo.auth_service.controller;

import com.meratodo.auth_service.dto.LoginRequest;
import com.meratodo.auth_service.dto.PasswordResetRequest;
import com.meratodo.auth_service.dto.RegisterRequest;
import com.meratodo.auth_service.service.impl.AuthServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.MessagingException;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthServiceImpl authService;

    // register user
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest dto){
        authService.register(dto);
        return ResponseEntity.ok("user Register successfully, verify email.");
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token){
        authService.verifyEmail(token);
        return ResponseEntity.ok("Email Verified Successfully");
    }

//    // login user
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest dto){
        return ResponseEntity.ok(authService.login(dto));

    }
//
//    // request password reset
    @PostMapping("/reset-password")
    public ResponseEntity<?> requestPasswordReset(@RequestBody String request ) throws MessagingException {
        authService.requestPasswordReset(request);
        return ResponseEntity.ok("Password reset link sent");
    }

    @PostMapping("/reset-password/confirm")
    public ResponseEntity<?> resetPassword(@RequestParam String token, @RequestBody PasswordResetRequest request){
        authService.resetPassword(token, request.getNewPassword());
        return ResponseEntity.ok("Password reset successful");
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authHeader){
        String token = authHeader.replace("Bearer ", "");
        return ResponseEntity.ok(authService.refreshToken(token));
    }



    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return ResponseEntity.ok("Logged out successfully");
    }

}
