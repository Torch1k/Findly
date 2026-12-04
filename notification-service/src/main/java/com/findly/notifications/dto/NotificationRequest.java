package com.findly.notifications.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Message sent by another Findly service.
 */
public record NotificationRequest(
        @NotBlank(message = "Источник сообщения обязателен")
        String source,

        @NotBlank(message = "Тип события обязателен")
        String eventType,

        @NotBlank(message = "Текст сообщения обязателен")
        String message
) {
}
