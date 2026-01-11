package com.company.mail.notification.dto;

public record ReportReadyEvent(
        String userId,
        String reportId,
        String downloadUrl
) {
}
