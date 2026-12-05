package com.g2kmedia.youpress.video;

import com.g2kmedia.youpress.llm.LlmClient;
import com.g2kmedia.youpress.subtitles.SubtitlesChunker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class VideoPipelineService {
    private final LlmClient llmClient;
    private final String systemPrompt;
    private final SubtitlesChunker subtitlesChunker;

    public VideoPipelineService(
            LlmClient llmClient,
            @Value("classpath:article-system-prompt.txt") Resource systemPromptResource, SubtitlesChunker subtitlesChunker) {
        this.llmClient = llmClient;

        try {
            systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load default system prompt", e);
        }

        this.subtitlesChunker = subtitlesChunker;
    }

    public String generateArticle(String captionText) {
        List<String> captionTextChunks = subtitlesChunker.splitIntoChunks(captionText);

        List<String> generatedArticleChunks = new ArrayList<>();

        for (String captionTextChunk : captionTextChunks) {
            String result = llmClient.generate(systemPrompt, captionTextChunk);

            String removedFencingResult = result
                    .strip()
                    .replaceFirst("(?i)^\\s*```html\\s*", "")
                    .replaceFirst("\\s*```\\s*$", "")
                    .strip();

            generatedArticleChunks.add(removedFencingResult);
        }

        return String.join("\n", generatedArticleChunks);
    }
}
