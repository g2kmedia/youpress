package com.g2kmedia.youpress.llm;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LlmRequest(
        @JsonProperty("max_tokens") Integer maxTokens,
        List<LlmMessage> messages,
        String model,
        Float temperature,
        Reasoning reasoning
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Reasoning(
        String effort
    ) {}
}
