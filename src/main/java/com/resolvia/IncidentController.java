
package com.resolvia;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final GroqService groqService;
    private final HindsightService hindsightService;

    public IncidentController(
            GroqService groqService,
            HindsightService hindsightService) {

        this.groqService = groqService;
        this.hindsightService = hindsightService;
    }

    @PostMapping
    public String receiveIncident(@RequestBody IncidentRequest incident) {

        // Preserve the original user-provided incident details.
        String originalIncident =
                "Service: " + incident.getService()
                + "\nError: " + incident.getError()
                + "\nDescription: " + incident.getDescription();

        // Retrieve relevant historical incidents.
        String pastIncidents =
                hindsightService.recallIncidents(originalIncident);

        // Add historical context for AI analysis.
        incident.setDescription(
                incident.getDescription()
                + "\n\nRelevant past incidents from memory:\n"
                + pastIncidents
        );

        // Generate incident analysis.
        String analysis =
                groqService.analyzeIncident(incident);

        // Store only original user-provided details.
        hindsightService.retainIncident(
                "User-reported incident:\n" + originalIncident,
                UUID.randomUUID().toString()
        );

        return analysis;
    }
}
