
package com.resolvia;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GroqService {

    private final RestClient restClient;

    public GroqService(@Value("${GROQ_API_KEY}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public String analyzeIncident(IncidentRequest incident) {

        String fullDescription = incident.getDescription() == null
                ? ""
                : incident.getDescription();

        String marker = "Relevant past incidents from memory:";

        String currentDescription = fullDescription;
        String pastMemories = "No past incident memories were provided.";

        int memoryIndex = fullDescription.indexOf(marker);

        if (memoryIndex >= 0) {
            currentDescription =
                    fullDescription.substring(0, memoryIndex).trim();

            pastMemories =
                    fullDescription.substring(memoryIndex + marker.length()).trim();
        }

        String prompt =
                "Analyze the following software incident.\n\n"

                + "CURRENT INCIDENT DETAILS:\n"
                + "Service: " + incident.getService() + "\n"
                + "Error: " + incident.getError() + "\n"
                + "Description: " + currentDescription + "\n\n"

                + "PAST INCIDENT MEMORIES FROM HINDSIGHT:\n"
                + pastMemories + "\n\n"

                + "Provide your analysis using these sections:\n"
                + "1. Current Incident Summary\n"
                + "2. Confirmed Facts\n"
                + "3. Relevant Past Memories\n"
                + "4. Possible Root Causes (hypotheses)\n"
                + "5. Investigation Steps\n"
                + "6. Suggested Resolutions\n"
                + "7. Recommended Next Action\n\n"

                + "Important instructions:\n"
                + "- Only details explicitly supplied in the current "
                + "incident are confirmed facts.\n"
                + "- Treat Hindsight memories as historical information "
                + "that may be unverified.\n"
                + "- Never present a previous AI-generated suggestion "
                + "as verified evidence.\n"
                + "- Never invent logs, metrics, configuration values, "
                + "timestamps, test results, or events.\n"
                + "- Clearly label unverified explanations as hypotheses.\n"
                + "- If information is missing, state that it is unknown.\n"
                + "- Recommend checks that could verify each hypothesis.\n"
                + "- Never claim a fix has been executed unless the user "
                + "explicitly confirms it.";

        Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-120b",
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content",
                                "You are Resolvia, an evidence-based "
                                + "software incident response assistant. "
                                + "Be accurate, transparent, and careful "
                                + "with evidence. Never fabricate facts."
                        ),
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        );

        Map response = restClient.post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(Map.class);

        List choices = (List) response.get("choices");
        Map firstChoice = (Map) choices.get(0);
        Map message = (Map) firstChoice.get("message");

        return (String) message.get("content");
    }
}
