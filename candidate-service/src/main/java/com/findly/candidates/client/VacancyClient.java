package com.findly.candidates.client;

import com.findly.candidates.dto.VacancyExistsResponse;
import com.findly.candidates.exception.RemoteVacancyServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Checks vacancy IDs by calling Vacancies Service over HTTP.
 */
@Component
public class VacancyClient {

    private final RestClient restClient;

    public VacancyClient(
            RestClient.Builder builder,
            @Value("${services.vacancies.url:http://localhost:8082}") String vacanciesUrl
    ) {
        this.restClient = builder.baseUrl(vacanciesUrl).build();
    }

    public boolean vacancyExists(String vacancyId) {
        try {
            VacancyExistsResponse response = restClient.get()
                    .uri("/api/internal/vacancies/{id}/exists", vacancyId)
                    .retrieve()
                    .body(VacancyExistsResponse.class);

            return response != null && response.exists();
        } catch (RestClientException exception) {
            throw new RemoteVacancyServiceException(exception);
        }
    }
}
