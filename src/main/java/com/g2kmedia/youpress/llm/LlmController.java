package com.g2kmedia.youpress.llm;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/llm")
public class LlmController {
    private final LlmClient llmClient;

    public LlmController(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    // Temp API Endpoint for testing
    @GetMapping(value = "/generate", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getGeneratedResponse(@RequestParam String systemPrompt, @RequestParam String userText) {
        return llmClient.generate(systemPrompt, userText);
    }
}
