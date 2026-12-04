package com.findly.vacancies.client;

import com.findly.vacancies.dto.CandidateSummaryResponse;
import com.findly.vacancies.dto.DetachCandidatesResponse;
import com.findly.vacancies.exception.RemoteCandidateServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/**
 * Gets candidate information and removes vacancy links through Candidates Service.
 */
@Component
public class CandidateServiceClient {

    private final RestClient restClient;

    public CandidateServiceClient(
            RestClient.Builder builder,
            @Value("${services.candidates.url:http://localhost:8081}") String candidatesUrl
    ) {
        this.restClient = builder.baseUrl(candidatesUrl).build();
    }

    public List<CandidateSummaryResponse> getCandidatesByVacancy(String vacancyId) {
        try {
            List<CandidateSummaryResponse> response = restClient.get()
                    .uri("/api/internal/candidates/by-vacancy/{vacancyId}", vacancyId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            return response == null ? List.of() : response;
        } catch (RestClientException exception) {
            throw new RemoteCandidateServiceException(exception);
        }
    }

    public int detachCandidatesFromVacancy(String vacancyId) {
        try {
            DetachCandidatesResponse response = restClient.delete()
                    .uri("/api/internal/candidates/vacancy/{vacancyId}", vacancyId)
                    .retrieve()
                    .body(DetachCandidatesResponse.class);

            return response == null ? 0 : response.detachedCount();
        } catch (RestClientException exception) {
            throw new RemoteCandidateServiceException(exception);
        }
    }
}
