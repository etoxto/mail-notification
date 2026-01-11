package com.company.mail.notification.service;

import com.company.mail.notification.dto.IncomingMailEvent;
import com.company.mail.notification.dto.NotificationDto;
import com.company.mail.notification.dto.ReportReadyEvent;
import com.company.mail.notification.entity.NotificationEntity;
import com.company.mail.notification.repository.NotificationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;
    private final Map<String, Set<SseEmitter>> subscribers = new ConcurrentHashMap<>();

    public NotificationService(NotificationRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    public List<NotificationDto> getNotifications(String userId) {
        return notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationDto::fromEntity)
                .toList();
    }

    public SseEmitter subscribe(String userId) {
        SseEmitter emitter = new SseEmitter(0L);
        subscribers.computeIfAbsent(userId, key -> new CopyOnWriteArraySet<>()).add(emitter);
        emitter.onCompletion(() -> removeEmitter(userId, emitter));
        emitter.onTimeout(() -> removeEmitter(userId, emitter));
        emitter.onError(throwable -> removeEmitter(userId, emitter));
        return emitter;
    }

    public void handleIncomingMail(IncomingMailEvent event) {
        persistAndDispatch(event.userId(), "incoming-mail", event);
    }

    public void handleReportReady(ReportReadyEvent event) {
        persistAndDispatch(event.userId(), "report-ready", event);
    }

    private void persistAndDispatch(String userId, String type, Object payload) {
        NotificationEntity entity = new NotificationEntity();
        entity.setUserId(userId);
        entity.setType(type);
        entity.setPayloadJson(toJson(payload));
        NotificationEntity saved = notificationRepository.save(entity);
        dispatch(NotificationDto.fromEntity(saved));
    }

    private void dispatch(NotificationDto dto) {
        Set<SseEmitter> emitters = subscribers.get(dto.userId());
        if (emitters == null) {
            return;
        }
        emitters.forEach(emitter -> {
            try {
                emitter.send(dto);
            } catch (IOException ex) {
                removeEmitter(dto.userId(), emitter);
            }
        });
    }

    private void removeEmitter(String userId, SseEmitter emitter) {
        Set<SseEmitter> emitterSet = subscribers.get(userId);
        if (emitterSet != null) {
            emitterSet.remove(emitter);
            if (emitterSet.isEmpty()) {
                subscribers.remove(userId);
            }
        }
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize notification payload", e);
        }
    }
}
