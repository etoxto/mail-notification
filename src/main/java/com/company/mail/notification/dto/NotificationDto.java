package com.company.mail.notification.dto;

import com.company.mail.notification.entity.NotificationEntity;
import java.time.Instant;

public record NotificationDto(
        Long id,
        String userId,
        String type,
        String payloadJson,
        Instant createdAt,
        Instant readAt
) {
    public static NotificationDto fromEntity(NotificationEntity entity) {
        return new NotificationDto(
                entity.getId(),
                entity.getUserId(),
                entity.getType(),
                entity.getPayloadJson(),
                entity.getCreatedAt(),
                entity.getReadAt()
        );
    }
}
