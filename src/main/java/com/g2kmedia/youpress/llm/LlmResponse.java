package com.g2kmedia.youpress.llm;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LlmResponse(
        List<Choice> choices,
        String model,
        Usage usage
) {
    public record Choice(
            @JsonProperty("finish_reason") String finishReason,
            Integer index,
            LlmMessage message
    ) {}

    public record Usage(
             @JsonProperty("completion_tokens") Integer completionTokens,
             @JsonProperty("prompt_tokens") Integer promptTokens,
             @JsonProperty("total_tokens") Integer totalTokens
    ) {}
}
