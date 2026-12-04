package com.findly.notifications.service;

import com.findly.notifications.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Writes incoming events to the application console log.
 * This educational service does not need its own database table.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void logNotification(NotificationRequest request) {
        log.info(
                "FINDLY NOTIFICATION | source={} | event={} | message={}",
                request.source(),
                request.eventType(),
                request.message()
        );
    }
}
