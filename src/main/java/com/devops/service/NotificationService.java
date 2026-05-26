package com.devops.service;

import com.devops.entity.Notification;
import com.devops.entity.User;
import com.devops.kafka.KafkaProducer;
import com.devops.kafka.dto.NotificationMessage;
import com.devops.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;
    private final KafkaProducer kafkaProducer;

    @Async
    @Transactional
    public void sendBuildFailureNotification(User user, String pipelineName, String buildId, String error) {
        String subject = "Build Failed: " + pipelineName;
        String body = String.format("""
                Build #%s for pipeline '%s' has failed.

                Error: %s

                View logs: http://localhost:8080/api/v1/build/%s/logs

                DevOps Platform
                """, buildId, pipelineName, error != null ? error : "Unknown error", buildId);

        NotificationMessage message = NotificationMessage.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .subject(subject)
                .body(body)
                .type("EMAIL")
                .build();

        kafkaProducer.sendNotification(message);

        Notification notification = Notification.builder()
                .user(user)
                .type(Notification.NotificationType.EMAIL)
                .subject(subject)
                .body(body)
                .status(Notification.NotificationStatus.PENDING)
                .build();

        notificationRepository.save(notification);
    }

    @Async
    @Transactional
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    @Transactional
    public void markAsSent(Long notificationId) {
        notificationRepository.findById(java.util.UUID.fromString(notificationId.toString()))
                .ifPresent(n -> {
                    n.setStatus(Notification.NotificationStatus.SENT);
                    n.setSentAt(ZonedDateTime.now());
                    notificationRepository.save(n);
                });
    }

    @Transactional
    public void markAsFailed(Long notificationId, String error) {
        notificationRepository.findById(java.util.UUID.fromString(notificationId.toString()))
                .ifPresent(n -> {
                    n.setStatus(Notification.NotificationStatus.FAILED);
                    n.setErrorMessage(error);
                    notificationRepository.save(n);
                });
    }

    public List<Notification> getPendingNotifications() {
        return notificationRepository.findByStatus(Notification.NotificationStatus.PENDING);
    }
}
