package com.meratodo.auth_service.messaging.producer;

import com.meratodo.auth_service.dto.EmailVerificationMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationProducer {

    private static final String TOPIC1 = "email-verification";
    private static final String TOPIC2="password-reset-email";

    @Autowired
    private KafkaTemplate<String, EmailVerificationMessage> kafkaTemplate;

    public void sendVerificationEmail(String email, String verificationToken) {
        EmailVerificationMessage message = new EmailVerificationMessage(email, verificationToken);
        kafkaTemplate.send(TOPIC1, message);
    }

    public void sendPasswordResetEmail(String email, String token) {
        EmailVerificationMessage message = new EmailVerificationMessage(email,  token);
        kafkaTemplate.send(TOPIC2, message);

    }
}