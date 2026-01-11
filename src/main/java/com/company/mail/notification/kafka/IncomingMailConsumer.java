package com.company.mail.notification.kafka;

import com.company.mail.notification.dto.IncomingMailEvent;
import com.company.mail.notification.service.NotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class IncomingMailConsumer {

    private static final Logger logger = LoggerFactory.getLogger(IncomingMailConsumer.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public IncomingMailConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "incoming-mail", groupId = "notification-service")
    public void consume(String payload) {
        try {
            IncomingMailEvent event = objectMapper.readValue(payload, IncomingMailEvent.class);
            notificationService.handleIncomingMail(event);
        } catch (JsonProcessingException e) {
            logger.error("Failed to parse incoming mail event: {}", payload, e);
        }
    }
}
