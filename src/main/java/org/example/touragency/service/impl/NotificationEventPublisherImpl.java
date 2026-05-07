package org.example.touragency.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.touragency.client.NotificationClient;
import org.example.touragency.dto.event.SystemEvent;
import org.example.touragency.enums.EventType;
import org.example.touragency.service.abstractions.NotificationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationEventPublisherImpl implements NotificationEventPublisher {

    private final NotificationClient notificationClient;

    @Override
    public void publishEvent(EventType eventType, String entityId, UUID userId, Object payload) {
        SystemEvent event = SystemEvent.builder()
                .eventType(eventType)
                .entityId(entityId)
                .userId(userId)
                .payload(payload)
                .timestamp(LocalDateTime.now())
                .build();

        log.info("Publishing synchronous event [{}] for entity [{}] via Feign...", eventType, entityId);

        try {
            notificationClient.sendEvent(event);
            log.info("Successfully published event [{}]", eventType);
        } catch (Exception e) {
            log.error("Feign call failed! Notification service is unavailable or returned 500.", e);
            throw new RuntimeException("Rollback transaction: Notification service failed to process event", e);
        }
    }
}