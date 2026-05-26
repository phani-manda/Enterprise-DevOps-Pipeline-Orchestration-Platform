package com.devops.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic buildRequestsTopic() {
        return TopicBuilder.name("build-requests")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic buildResultsTopic() {
        return TopicBuilder.name("build-results")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationQueueTopic() {
        return TopicBuilder.name("notification-queue")
                .partitions(2)
                .replicas(1)
                .build();
    }
}
