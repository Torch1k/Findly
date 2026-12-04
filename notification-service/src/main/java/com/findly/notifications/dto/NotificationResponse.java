package com.findly.notifications.dto;

/**
 * Confirms that the notification was accepted and written to the log.
 */
public record NotificationResponse(
        String status,
        String message
) {
}
