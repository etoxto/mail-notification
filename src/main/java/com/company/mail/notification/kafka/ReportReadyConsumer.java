package com.company.mail.notification.kafka;

import com.company.mail.notification.dto.ReportReadyEvent;
import com.company.mail.notification.service.NotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReportReadyConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ReportReadyConsumer.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public ReportReadyConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "report-ready", groupId = "notification-service")
    public void consume(String payload) {
        try {
            ReportReadyEvent event = objectMapper.readValue(payload, ReportReadyEvent.class);
            notificationService.handleReportReady(event);
        } catch (JsonProcessingException e) {
            logger.error("Failed to parse report ready event: {}", payload, e);
        }
    }
}
