package com.smartsdlc.ai;

import com.smartsdlc.model.TaskType;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@ConditionalOnProperty(name = "app.ai.mode", havingValue = "openai-compatible")
public class OpenAiCompatibleAssistantProvider implements AssistantProvider {

    private final RestClient restClient;
    private final String model;
    private final String apiKey;

    public OpenAiCompatibleAssistantProvider(
            RestClient.Builder builder,
            @Value("${app.ai.base-url}") String baseUrl,
            @Value("${app.ai.model}") String model,
            @Value("${app.ai.api-key:}") String apiKey) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.model = model;
        this.apiKey = apiKey == null ? "" : apiKey;
    }

    @Override
    public String name() {
        return "openai-compatible";
    }

    @Override
    @SuppressWarnings("unchecked")
    public String answer(TaskType taskType, String language, String prompt, String code, String conversationContext) {
        String systemPrompt = "You are SmartSDLC, a careful senior software engineering assistant. "
                + "Perform the requested task for the selected language. Explain assumptions, identify uncertainty, "
                + "and do not claim code was executed or tested. Do not execute user code. "
                + "When providing source code, use fenced code blocks and preserve formatting. "
                + "For debugging, distinguish confirmed issues from possible issues."
                + " Task: " + taskType + ". Language: " + language + ".";
        String userPrompt = "Earlier conversation (if any):\n" + safe(conversationContext)
                + "\n\nCurrent requirement / question:\n" + safe(prompt)
                + "\n\nSubmitted code:\n```\n" + safe(code) + "\n```";

        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.2
        );

        try {
            RestClient.RequestBodySpec request = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON);
            if (!apiKey.isBlank()) {
                request.header("Authorization", "Bearer " + apiKey);
            }
            Map<String, Object> response = request.body(payload).retrieve().body(Map.class);
            if (response == null) {
                throw new IllegalStateException("The AI provider returned an empty response.");
            }
            Object choicesObject = response.get("choices");
            if (!(choicesObject instanceof List<?> choices) || choices.isEmpty()) {
                throw new IllegalStateException("The AI provider response did not contain any choices.");
            }
            Object firstChoice = choices.get(0);
            if (!(firstChoice instanceof Map<?, ?> choice)) {
                throw new IllegalStateException("The AI provider returned an unexpected choice format.");
            }
            Object messageObject = choice.get("message");
            if (!(messageObject instanceof Map<?, ?> message)) {
                throw new IllegalStateException("The AI provider response did not contain a message.");
            }
            Object content = message.get("content");
            if (!(content instanceof String text) || text.isBlank()) {
                throw new IllegalStateException("The AI provider returned empty message content.");
            }
            return text.trim();
        } catch (RestClientException ex) {
            throw new IllegalStateException("Could not contact the configured AI provider. Check AI_BASE_URL, AI_MODEL, AI_API_KEY, network access, and provider compatibility. Details: " + ex.getMessage(), ex);
        }
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "(not supplied)" : value;
    }
}
