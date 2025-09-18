package com.meratodo.auth_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// EmailVerificationMessage.java (simple DTO for the Kafka message)
@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmailVerificationMessage {
    private String email;
    private String verificationToken;

}