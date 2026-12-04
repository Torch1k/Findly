package com.findly.notifications.controller;

import com.findly.notifications.dto.NotificationRequest;
import com.findly.notifications.dto.NotificationResponse;
import com.findly.notifications.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Receives notifications sent by other Findly services.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> receiveNotification(
            @Valid @RequestBody NotificationRequest request
    ) {
        notificationService.logNotification(request);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new NotificationResponse(
                        "accepted",
                        "Уведомление записано в журнал приложения"
                ));
    }
}
