package com.meratodo.notification_service.dto;

import lombok.Data;

@Data
public class NotificationMessage {
    private String type; // e.g., VERIFICATION, OTP, PASSWORD_RESET, TASK_ASSIGNMENT
    private String email;
    private String token; // For verification, OTP, password reset
    private String taskTitle; // For task assignment
    private String projectName; // For task assignment
    private String teamName; // For team invitation
    private String role; // For team invitation
    private String inviteUrl; // For team invitation
}
