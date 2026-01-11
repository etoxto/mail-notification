package com.company.mail.notification.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.company.mail.notification.dto.IncomingMailEvent;
import com.company.mail.notification.dto.ReportReadyEvent;
import com.company.mail.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class NotificationServiceIntegrationTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @BeforeEach
    void clean() {
        notificationRepository.deleteAll();
    }

    @Test
    void persistsIncomingMailEvents() {
        IncomingMailEvent event = new IncomingMailEvent("user-1", "mail-1", "Subject", "Preview");
        notificationService.handleIncomingMail(event);

        assertThat(notificationRepository.findAllByUserIdOrderByCreatedAtDesc("user-1"))
                .hasSize(1)
                .first()
                .extracting("type")
                .isEqualTo("incoming-mail");
    }

    @Test
    void persistsReportReadyEvents() {
        ReportReadyEvent event = new ReportReadyEvent("user-2", "report-12", "https://example.com/report/12");
        notificationService.handleReportReady(event);

        assertThat(notificationRepository.findAllByUserIdOrderByCreatedAtDesc("user-2"))
                .hasSize(1)
                .first()
                .extracting("type")
                .isEqualTo("report-ready");
    }
}
