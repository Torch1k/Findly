package com.findly.candidates.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Sends candidate events to the Notifications Service over HTTP.
 */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestClient restClient;

    public NotificationClient(
            RestClient.Builder builder,
            @Value("${services.notifications.url:http://localhost:8083}") String notificationsUrl
    ) {
        this.restClient = builder.baseUrl(notificationsUrl).build();
    }

    public void send(String eventType, String message) {
        try {
            restClient.post()
                    .uri("/api/notifications")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new NotificationRequest("candidate-service", eventType, message))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            // Notification delivery is helpful, but it must not break candidate operations.
            log.warn("Could not send notification to Notifications Service: {}", exception.getMessage());
        }
    }

    private record NotificationRequest(String source, String eventType, String message) {
    }
}
