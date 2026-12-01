package com.g2kmedia.youpress.video;

import com.g2kmedia.youpress.llm.LlmClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class VideoPipelineService {
    private final LlmClient llmClient;
    private final String systemPrompt;

    public VideoPipelineService(
            LlmClient llmClient,
            @Value("classpath:article-system-prompt.txt") Resource systemPromptResource) {
        this.llmClient = llmClient;

        try {
            systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load default system prompt", e);
        }
    }

    public String generateArticle(String captionText) {
        return llmClient.generate(systemPrompt, captionText);
    }
}
