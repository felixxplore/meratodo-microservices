package com.meratodo.auth_service.service.impl;


import com.meratodo.auth_service.dto.LoginRequest;
import com.meratodo.auth_service.dto.RegisterRequest;
import com.meratodo.auth_service.dto.TokenResponse;
import com.meratodo.auth_service.enums.Role;
import com.meratodo.auth_service.enums.TokenType;
import com.meratodo.auth_service.exception.InvalidTokenException;
import com.meratodo.auth_service.messaging.producer.NotificationProducer;
import com.meratodo.auth_service.model.PasswordResetToken;
import com.meratodo.auth_service.model.Token;
import com.meratodo.auth_service.model.UserCredential;
import com.meratodo.auth_service.repository.PasswordResetTokenRepository;
import com.meratodo.auth_service.repository.TokenRepository;
import com.meratodo.auth_service.repository.UserCredentialRepository;
import com.meratodo.auth_service.service.AuthService;
import com.meratodo.auth_service.utils.JwtUtils;
import com.meratodo.user_service.grpc.SaveUserRequest;
import com.meratodo.user_service.grpc.UserResponse;
import com.meratodo.user_service.grpc.UserServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.jsonwebtoken.Jwts;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtService;

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private UserCredentialRepository userCredentialRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    private final UserServiceGrpc.UserServiceBlockingStub userServiceStub;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private NotificationProducer notificationProducer;


    public AuthServiceImpl(@Value("${user.service.host:localhost}") String userServiceHost,
                           @Value("${user.service.port:9090}") int userServicePort) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(userServiceHost, userServicePort)
                .usePlaintext()
                .build();
        this.userServiceStub = UserServiceGrpc.newBlockingStub(channel);
    }


    @Transactional
    @Override
    public void register(RegisterRequest dto) {
//        PasswordValidator.validate(dto.getPassword());

        UserCredential user = userCredentialRepository.findByEmail(dto.getEmail()).orElseThrow(()-> new EntityExistsException(dto
                .getEmail() + " user already exists"));



        UserCredential newUser = new UserCredential();
        newUser.setUsername(dto.getName());
        newUser.setEmail(dto.getEmail());
        newUser.setPassword(passwordEncoder.encode(dto.getPassword()));
        newUser.setRole(Role.USER);

        userCredentialRepository.save(newUser);

        UserResponse userSaved = userServiceStub.saveUser(SaveUserRequest.newBuilder()
                .setName(dto.getName())
                .setEmail(dto.getEmail())
                .setPassword(passwordEncoder.encode(dto.getPassword()))
                .setRole(Role.USER.toString())
                .build());


        String verificationToken = UUID.randomUUID().toString();
        Token token = new Token();
        token.setEmail(dto.getEmail());
        token.setToken(verificationToken);
        token.setType(TokenType.VERIFICATION);
        tokenRepository.save(token);


        notificationProducer.sendVerificationEmail(dto.getEmail(), verificationToken);
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        Token verificationToken = tokenRepository.findByTokenAndType(token, TokenType.VERIFICATION);
        UserCredential user = userCredentialRepository.findByEmail(verificationToken.getEmail()).orElseThrow(()-> new UsernameNotFoundException("User not found"));


        user.setEmailVerified(true);
        userCredentialRepository.save(user);
        tokenRepository.delete(verificationToken);
    }

    @Override
    @Transactional
    public TokenResponse login(LoginRequest dto) {

        UserCredential user = userCredentialRepository.findByEmail(dto.getEmail()).orElseThrow(()-> new EntityNotFoundException(dto.getEmail() + " user not found"));



        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));

        String refreshToken = jwtService.generateRefreshToken(user);
        Token token = new Token();
        token.setToken(refreshToken);
        token.setType(TokenType.REFRESH);
        token.setEmail(dto.getEmail());
        tokenRepository.save(token);

        return new TokenResponse(jwtService.generateAccessToken(user), refreshToken);
    }

    @Override
    @Transactional
    public TokenResponse refreshToken(String refreshToken) {
        Token token = tokenRepository.findByTokenAndType(refreshToken, TokenType.REFRESH);

        if(token==null){
            throw new InvalidTokenException("Invalid refresh token");
        }


        if (token.isRevoked() || !jwtService.validateToken(refreshToken)) {
             throw new InvalidTokenException("Invalid or Revoke refresh token");
        }

        UserCredential user = userCredentialRepository.findByEmail(token.getEmail()).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        token.setRevoked(true);
        tokenRepository.save(token);

        String newRefreshToken = jwtService.generateRefreshToken(user);
        Token newToken = new Token();
        newToken.setToken(newRefreshToken);
        newToken.setEmail(user.getEmail());
        newToken.setType(TokenType.REFRESH);
        tokenRepository.save(newToken);


        return new TokenResponse(jwtService.generateAccessToken(user), newRefreshToken);
    }

    @Override
    public UserCredential getUserFromToken(String token) {
        String email = jwtService.getUsernameFromToken(token);
        return userCredentialRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public long parseTokenExpiration(String token) {

        return Jwts.parser()
                .verifyWith(jwtService.getPublicKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration()
                .getTime() - System.currentTimeMillis();

    }

    @Override
    @Transactional
    public void logout(String accessToken) {
        UserCredential user = getUserFromToken(accessToken);

        if (!jwtService.validateToken(accessToken)) {
             throw new InvalidTokenException("Invalid access token");
        }

        long expiry = parseTokenExpiration(accessToken);
//        redisTemplate.opsForValue().set("blacklist:access:" + accessToken, "revoked", expiry, TimeUnit.MILLISECONDS);


        List<Token> tokenList = tokenRepository.findByEmailAndType(user.getEmail(), TokenType.REFRESH);
        tokenList.forEach(t -> {
            t.setRevoked(true);

//            redisTemplate.opsForValue().set("blacklist:refresh:" + t.getToken(), "revoked", parseTokenExpiration(t.getToken()), TimeUnit.MILLISECONDS);

        });
        tokenRepository.saveAll(tokenList);

//        logAuditEvent(user.getEmail(), "LOGOUT_SUCCESS", "UserLogged Out successfully");
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email) {

        UserCredential user = userCredentialRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = UUID.randomUUID().toString();
        PasswordResetToken passwordResetToken = new PasswordResetToken();
        passwordResetToken.setToken(token);
        passwordResetToken.setUser(user);
        passwordResetToken.setExpiryDate(LocalDateTime.now().plusHours(1));
        passwordResetTokenRepository.save(passwordResetToken);

        notificationProducer.sendPasswordResetEmail(email,token);



//        logAuditEvent(email, "PASSWORD_RESET_LINK_SENT", "Sent Password reset link");
    }

    @Transactional
    @Override
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token).orElseThrow(() -> new InvalidTokenException("Invalid Token"));

        UserCredential user = userCredentialRepository.findByEmail(resetToken.getUser().getEmail()).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        PasswordValidator.validate(newPassword);

        if (resetToken.isExpired()) {
            throw new RuntimeException("Token expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userCredentialRepository.save(user);
        passwordResetTokenRepository.delete(resetToken);

//        logAuditEvent(user.getEmail(), "PASSWORD_RESET_SUCCESS", "Password reset successfully");
    }
}
