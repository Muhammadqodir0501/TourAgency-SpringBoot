package org.example.touragency.service.abstractions;

import org.example.touragency.enums.EventType;

import java.util.UUID;

public interface NotificationEventPublisher {
    void publishEvent(EventType eventType, String entityId, UUID userId, Object payload);
}
