package com.findly.notifications.service;

import com.findly.notifications.dto.NotificationRequest;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    @Test
    void shouldAcceptNotificationWithoutThrowingAnError() {
        NotificationService service = new NotificationService();

        service.logNotification(new NotificationRequest(
                "test-service",
                "TEST_EVENT",
                "Проверка уведомлений"
        ));
    }
}
