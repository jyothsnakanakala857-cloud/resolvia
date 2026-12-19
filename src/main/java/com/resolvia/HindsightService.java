
package com.resolvia;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class HindsightService {

    private final RestClient restClient;
    private final String bankId;

    public HindsightService(
            @Value("${HINDSIGHT_API_URL}") String apiUrl,
            @Value("${HINDSIGHT_API_KEY}") String apiKey,
            @Value("${HINDSIGHT_BANK_ID}") String bankId) {

        this.bankId = bankId;

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public void retainIncident(String incidentText, String documentId) {

        Map<String, Object> item = Map.of(
                "content", incidentText,
                "context", "Software incident and resolution",
                "document_id", documentId
        );

        Map<String, Object> request = Map.of(
                "items", List.of(item)
        );

        restClient.post()
                .uri("/v1/default/banks/{bankId}/memories", bankId)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public String recallIncidents(String query) {

        Map<String, Object> request = Map.of(
                "query", query,
                "budget", "low",
                "max_tokens", 1500
        );

        Map response = restClient.post()
                .uri("/v1/default/banks/{bankId}/memories/recall", bankId)
                .body(request)
                .retrieve()
                .body(Map.class);

        List results = (List) response.get("results");

        if (results == null || results.isEmpty()) {
            return "No similar incidents found in memory.";
        }

        StringBuilder memories = new StringBuilder();

        for (Object result : results) {
            Map memory = (Map) result;
            memories.append("- ")
                    .append(memory.get("text"))
                    .append("\n");
        }

        return memories.toString();
    }
}
