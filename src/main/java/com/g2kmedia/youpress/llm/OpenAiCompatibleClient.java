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

    public OpenAiCompatibleClient(
            @Value("${llm.base-url}") String baseUrl,
            @Value("${llm.api-key}") String apiKey,
            @Value("${llm.model}") String model
    ) {
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
    }

    @Override
    public String generate(String systemPrompt, String userText) {
        List<LlmMessage> messages = List.of(
                new LlmMessage("system", systemPrompt),
                new LlmMessage("user", userText)
        );

        LlmRequest request = new LlmRequest(null, messages, model, null);

        LlmResponse response = restClient
                .post()
                .uri("/chat/completions")
                .body(request)
                .retrieve()
                .body(LlmResponse.class);

        return response.choices().getFirst().message().content();
    }
}
