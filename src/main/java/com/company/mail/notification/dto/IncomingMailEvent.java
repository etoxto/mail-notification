package com.company.mail.notification.dto;

public record IncomingMailEvent(
        String userId,
        String mailId,
        String subject,
        String preview
) {
}
