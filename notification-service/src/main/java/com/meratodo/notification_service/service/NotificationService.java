package com.meratodo.notification_service.service;


import com.meratodo.notification_service.dto.NotificationMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private List<NotificationHandler> handlers;

    public NotificationService(List<NotificationHandler> handlers) {
        this.handlers = handlers;
    }

    public void dispatchNotification(NotificationMessage message) throws Exception {
        for (NotificationHandler handler : handlers) {
            if (handler.supports(message.getType())) {
                handler.handle(message);
                return;
            }
        }
        throw new IllegalArgumentException("No handler found for notification type: " + message.getType());
    }
}