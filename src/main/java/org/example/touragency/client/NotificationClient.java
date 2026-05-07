package org.example.touragency.client;

import org.example.touragency.dto.event.SystemEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/v1/notifications/events")
    void sendEvent(@RequestBody SystemEvent event);
}