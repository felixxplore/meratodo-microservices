package com.meratodo.notification_service.service;

import com.meratodo.notification_service.dto.NotificationMessage;
import com.meratodo.notification_service.enums.NotificationType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationHandler implements NotificationHandler {

    @Autowired
    private EmailService emailService;

    @Override
    public void handle(NotificationMessage message) throws Exception {
        switch (NotificationType.valueOf(message.getType())) {
            case VERIFICATION:
                emailService.sendVerificationEmail(message.getEmail(), message.getToken());
                break;
            case OTP:
                emailService.sendOtpEmail(message.getEmail(), message.getToken());
                break;
            case PASSWORD_RESET:
                emailService.sendPasswordResetEmail(message.getEmail(), message.getToken());
                break;
            case TASK_ASSIGNMENT:
                emailService.sendTaskAssignmentEmail(message.getEmail(), message.getTaskTitle(), message.getProjectName());
                break;
            case TEAM_INVITATION:
                emailService.sendTeamInvitationEmail(message.getEmail(), message.getInviteUrl(), message.getTeamName(), message.getRole());
                break;
            default:
                throw new IllegalArgumentException("Unsupported notification type: " + message.getType());
        }
    }

    @Override
    public boolean supports(String notificationType) {
        try {
            NotificationType.valueOf(notificationType);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
