package com.meratodo.notification_service.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meratodo.notification_service.dto.NotificationMessage;
import com.meratodo.notification_service.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class KafkaNotificationConsumer {


    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    @RetryableTopic(attempts = "3", backoff = @Backoff(delay = 1000))
    @KafkaListener(topics = "email-notifications", groupId = "notification-group")
    public void consumeNotification(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            NotificationMessage message = objectMapper.readValue(record.value(), NotificationMessage.class);
            notificationService.dispatchNotification(message);
            log.info("Processed notification for email: {}", message.getEmail());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process notification: {}", record.value(), e);
            throw new RuntimeException("Notification processing failed", e);
        }
    }

    @DltHandler
    public void handleDlt(ConsumerRecord<String, String> record) {
        log.error("Sent to DLQ: {}", record.value());
        // Notify admin or log to external system
    }
}