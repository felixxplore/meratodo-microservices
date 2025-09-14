package com.meratodo.notification_service.service;

import com.meratodo.notification_service.dto.NotificationMessage;

public interface NotificationHandler {
    void handle(NotificationMessage message) throws Exception;
    boolean supports(String notificationType);
}
