package com.testgen.generator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testgen.models.ProblemSpec;
import com.testgen.models.GeneratedSuite;
import com.testgen.generator.util.PromptBuilder;
import com.testgen.generator.util.JsonSchemaValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class LLMService {
    private final WebClient webClient;
    private final ObjectMapper om = new ObjectMapper();

    public LLMService(@Value("${llm.api.url}") String apiUrl,
                      @Value("${llm.api.key}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    public GeneratedSuite generateTestcases(ProblemSpec spec) throws Exception {
        String prompt = PromptBuilder.buildPrompt(spec);

        // Example for OpenAI chat completion; adapt for other providers
        var body = java.util.Map.of(
            "model", "gpt-4o-mini",
            "messages", java.util.List.of(
                java.util.Map.of("role","system","content","You are a JSON-only generator."),
                java.util.Map.of("role","user","content", prompt)
            ),
            "temperature", 0.0,
            "max_tokens", 1500
        );

        String raw = webClient.post()
                .uri("/chat/completions")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(30))
                .block();

        // extract the assistant content from provider-specific response
        String json = extractContentFromProviderResponse(raw);

        // Validate JSON against schema (models module)
        JsonSchemaValidator.validate(json);

        GeneratedSuite suite = om.readValue(json, GeneratedSuite.class);

        // sanitize / enforce constraints (implement accordingly)
        // SuiteSanitizer.sanitize(suite, spec);

        return suite;
    }

    private String extractContentFromProviderResponse(String rawResponse) throws Exception {
        // Minimal approach: find the assistant content in the provider response JSON.
        JsonNode root = om.readTree(rawResponse);
        // Provider-specific: choices[0].message.content
        JsonNode content = root.path("choices").get(0).path("message").path("content");
        return content.asText();
    }
}
