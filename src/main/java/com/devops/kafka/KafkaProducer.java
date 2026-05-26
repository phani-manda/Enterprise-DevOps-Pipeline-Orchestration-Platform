package com.devops.kafka;

import com.devops.dto.BuildTriggerRequest;
import com.devops.kafka.dto.BuildMessage;
import com.devops.kafka.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.build.queue-capacity:100}")
    private int queueCapacity;

    public void sendBuildRequest(BuildMessage buildMessage) {
        send("build-requests", buildMessage.getPipelineId().toString(), buildMessage);
    }

    public void sendBuildResult(BuildMessage buildMessage) {
        send("build-results", buildMessage.getBuildId().toString(), buildMessage);
    }

    public void sendNotification(NotificationMessage notification) {
        send("notification-queue", notification.getUserId().toString(), notification);
    }

    private void send(String topic, String key, Object message) {
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, message);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send message to topic {}: {}", topic, ex.getMessage());
            } else {
                log.debug("Message sent to topic {}: offset={}", topic,
                        result.getRecordMetadata().offset());
            }
        });
    }
}
