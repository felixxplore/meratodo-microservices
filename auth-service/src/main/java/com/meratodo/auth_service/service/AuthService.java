package com.meratodo.auth_service.service;


import com.meratodo.auth_service.dto.UserRegistrationDTO;
import com.meratodo.auth_service.enums.TokenType;
import com.meratodo.auth_service.model.Token;
import com.meratodo.auth_service.repository.TokenRepository;
import com.meratodo.user_service.grpc.FindByEmailRequest;
import com.meratodo.user_service.grpc.SaveUserRequest;
import com.meratodo.user_service.grpc.UserResponse;
import com.meratodo.user_service.grpc.UserServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class AuthService {
    private final int MAX_LOGIN_ATTEMPTS = 5;
    private final int LOCK_DURATION_MINUTES = 15;
    private final int OTP_LENGTH = 6;
    private final long OTP_EXPIRE_MINUTES = 5;
    private final int OTP_MAX_ATTEMPTS = 5;
    private final String OTP_PREFIX = "mfa:otp:";

//    @Autowired
//    private AuthenticationManager authenticationManager;

//    @Autowired
//    private JwtService jwtService;
//
    @Autowired
    private TokenRepository tokenRepository;
//
//    @Autowired
//    private EmailService emailService;
//
//    @Autowired
//    private AuditLogRepository auditLogRepository;
//
//    @Autowired
//    private PasswordResetTokenRepository passwordResetTokenRepository;
//
//    @Autowired
//    private RedisTemplate<String, String> redisTemplate;
//
//    @Autowired
//    private KafkaTemplate<String, String> kafkaTemplate;
//
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    private final UserServiceGrpc.UserServiceBlockingStub userServiceStub;

    public AuthService(@Value("${user.service.host:localhost}") String userServiceHost,
                       @Value("${user.service.port:9090}") int userServicePort) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(userServiceHost, userServicePort)
                .usePlaintext()
                .build();
        this.userServiceStub = UserServiceGrpc.newBlockingStub(channel);
    }


    public void register(UserRegistrationDTO dto) {
//        PasswordValidator.validate(dto.getPassword());

        try {
          UserResponse user =  userServiceStub.findByEmail(FindByEmailRequest.newBuilder()
                    .setEmail(dto.getEmail())
                    .build());

            throw new RuntimeException(dto.getEmail());
        } catch (Exception e) {
            // User not found, proceed with registration
        }

        UserResponse user = userServiceStub.saveUser(SaveUserRequest.newBuilder()
                .setName(dto.getName())
                .setEmail(dto.getEmail())
                .setPassword(passwordEncoder.encode(dto.getPassword()))
                .setRole("USER")
                .build());

        String verificationToken = UUID.randomUUID().toString();
        Token token = new Token();
        token.setEmail(dto.getEmail());
        token.setToken(verificationToken);
        token.setType(TokenType.VERIFICATION);
        tokenRepository.save(token);

//        try {
////            emailService.sendVerificationEmail(dto.getEmail(), verificationToken);
////            kafkaTemplate.send("auth-events", "Registration: User " + dto.getEmail() + " registered");
//        } catch (MessagingException e) {
//            throw new RuntimeException(e);
//        }

//        logAuditEvent(dto.getEmail(), "REGISTRATION", "User Registered Successfully");
    }
}
