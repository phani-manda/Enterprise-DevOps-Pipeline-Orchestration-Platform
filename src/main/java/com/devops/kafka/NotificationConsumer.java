package com.devops.kafka;

import com.devops.kafka.dto.NotificationMessage;
import com.devops.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "notification-queue", groupId = "${spring.application.name}-notification-group")
    public void consumeNotification(NotificationMessage message) {
        log.info("Processing notification for user: {}", message.getUsername());
        notificationService.sendEmail(message.getEmail(), message.getSubject(), message.getBody());
    }
}
