package com.g2kmedia.youpress.subtitles;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SubtitlesCleaner {
    public String cleanupSubs(String subtitles) {
        List<String> subsArr = subtitles
                .lines()
                .filter(line ->
                        !line.startsWith("WEBVTT")
                                && !line.startsWith("Kind: ")
                                && !line.startsWith("Language: ")
                                && !line.contains("-->")
                                && !line.matches(".*<[^>]+>.*")
                                && !line.strip().matches("\\[[^\\]]+\\]")
                                && !line.isBlank()
                )
                .toList();

        // Dedupe subtitles
        String previousLine = null;
        List<String> cleanSubs = new ArrayList<>();

        for (String line : subsArr) {
            if (!line.equals(previousLine)) {
                cleanSubs.add(line);
            }

            previousLine = line;
        }

        return String.join(" ", cleanSubs);
    }
}
