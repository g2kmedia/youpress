package com.g2kmedia.youpress.subtitles;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SubtitlesChunker {
    private final int maxWords;

    public SubtitlesChunker(@Value("${llm.chunk-size-words}") int maxWords) {
        if (maxWords <= 0) {
            throw new IllegalArgumentException("llm.chunk-size-words must be > 0, got " + maxWords);
        }

        this.maxWords = maxWords;
    }

    public List<String> splitIntoChunks(String subtitles) {
        List<String> words = Arrays.asList(subtitles.split("\\s+"));
        int totalWordCount = words.size();

        if (totalWordCount <= maxWords) {
            return List.of(subtitles);
        }

        int chunksCount = Math.ceilDiv(totalWordCount, maxWords);
        int chunkBaseSize = Math.ceilDiv(totalWordCount, chunksCount);

        List<String> chunks = new ArrayList<>();

        for (int i = 0; i < chunksCount; i++) {
            int start = i * chunkBaseSize;
            int end = Math.min(start + chunkBaseSize, totalWordCount);

            List<String> currentChunk = words.subList(start, end);
            String chunkString = String.join(" ", currentChunk);
            chunks.add(chunkString);
        }

        return chunks;
    }
}
