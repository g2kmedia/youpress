package com.g2kmedia.youpress.llm;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import org.springframework.http.HttpHeaders;

import java.util.List;

@Component
public class OpenAiCompatibleClient implements LlmClient {
    private final RestClient restClient;
    private final String model;
    private final LlmRequest.Reasoning reasoning;
    private final Integer maxTokens;

    public OpenAiCompatibleClient(
            @Value("${llm.base-url}") String baseUrl,
            @Value("${llm.api-key}") String apiKey,
            @Value("${llm.model}") String model,
            @Value("${llm.reasoning-effort:}") String reasoningEffort,
            @Value("${llm.max-tokens}") Integer maxTokens
    ) {
        if (maxTokens == null || maxTokens <= 0) {
            throw new IllegalArgumentException("llm.max-tokens must be > 0, got " + maxTokens);
        }

        this.model = model;

        this.reasoning = reasoningEffort.isBlank()
                ? null
                : new LlmRequest.Reasoning(reasoningEffort);

        this.maxTokens = maxTokens;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
    }

    @Override
    public String generate (String systemPrompt, String userText) {
        List<LlmMessage> messages = List.of(
                new LlmMessage("system", systemPrompt),
                new LlmMessage("user", userText)
        );

        LlmRequest request = new LlmRequest(maxTokens, messages, model, null, reasoning);

        LlmResponse response = restClient
                .post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(LlmResponse.class);

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("Empty response from LLM");
        }

        System.out.println(response.usage());

        var choice = response.choices().getFirst();

        if (!"stop".equals(choice.finishReason())) {
            throw new IllegalStateException("LLM stopped early, finish_reason=" + choice.finishReason());
        }

        if (choice.message() == null || choice.message().content() == null) {
            throw new IllegalStateException("LLM did not return a message");
        }

        return choice.message().content();
    }
}
