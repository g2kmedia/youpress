package com.g2kmedia.youpress.ytdlp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class YtDlpService {
    @Value("${ytdlp.path}")
    private String ytDlpPath;

    @Value("${ytdlp.subs-tmp-dir-parent}")
    private String subsTmpDirParent;

    private final ObjectMapper objectMapper;

    public YtDlpService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private List<String> readOutput(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return reader.lines().toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String runYtDlpCommand(Set<Integer> okExitCodes, String... ytDlpArgs) {
        List<String> ytDlpCommand = new ArrayList<>();
        ytDlpCommand.add(ytDlpPath);
        ytDlpCommand.addAll(List.of(ytDlpArgs));

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(ytDlpCommand);
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            List<String> results = readOutput(process.getInputStream());
            String finalResults = String.join("\n", results);

            int exitCode = process.waitFor();
            if (!okExitCodes.contains(exitCode)) throw new RuntimeException("yt-dlp failed with exit code " + exitCode + ": " + finalResults);

            return finalResults;
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Something went wrong:", e);
        }
    }

    // Overloading
    private String runYtDlpCommand(String... ytDlpArgs) {
        return runYtDlpCommand(Set.of(0, 101), ytDlpArgs);
    }

    public String ytDlpVersion() {
        return runYtDlpCommand("--version");
    }

    public String ytDlpDumpJson(String videoUrl) {
        return runYtDlpCommand("--dump-json", "--skip-download", videoUrl);
    }

    public List<VideoMetadata> listVideosSince(String channelVideosUrl, LocalDate since) {
        String output = runYtDlpCommand(
                "--dump-json", "--skip-download",
                "--dateafter", since.format(DateTimeFormatter.BASIC_ISO_DATE),
                "--break-on-reject",
                channelVideosUrl);

        List<VideoMetadata> result = new ArrayList<>();
        for (String line : output.lines().toList()) {
            if (line.startsWith("{")) {
                result.add(objectMapper.readValue(line, VideoMetadata.class));
            }
        }

        return result;
    }

    public VideoMetadata generateVideoMetadataRecord(String rawJsonString) {
        try {
            return objectMapper.readValue(rawJsonString, VideoMetadata.class);
        } catch (JacksonException e) {
            throw new RuntimeException("Could not parse yt-dlp metadata", e);
        }
    }

    private boolean isSubtitleMissing(Path tmpDir) throws IOException {
        try (Stream<Path> files = Files.list(tmpDir)) {
            return files.noneMatch(path ->
                    Files.isRegularFile(path) &&
                            path.toString().endsWith(".vtt")
            );
        }
    }

    public String downloadSubs(String videoUrl, String lang) throws IOException {
        Path tmpDir = Files.createTempDirectory(Path.of(subsTmpDirParent),"TempSubsDir");

        try {
            // Attempt to download manually uploaded subtitles (creator subs)
            // values passed as separate args for processBuilder
            runYtDlpCommand(
                    "--skip-download",
                    "--write-subs",
                    // "--write-auto-subs",
                    "--sub-langs", lang,
                    "--sub-format", "vtt/best",
                    "--convert-subs", "vtt", // convert to .vtt to keep the subs format consistent
                    "-o", "%(id)s",
                    "-P", tmpDir.toString(),
                    videoUrl
            );

            // Fallback: download automatically generated subtitles
            if (isSubtitleMissing(tmpDir)) {
                runYtDlpCommand(
                        "--skip-download",
                        "--write-auto-subs",
                        "--sub-langs", lang,
                        "--sub-format", "vtt/best",
                        "--convert-subs", "vtt",
                        "-o", "%(id)s",
                        "-P", tmpDir.toString(),
                        videoUrl
                );
            }

            try (Stream<Path> downloadedFiles = Files.list(tmpDir)) {
                Path downloadedsubsPath = downloadedFiles.findFirst().orElseThrow(
                        () -> new NoSubtitlesException("No subtitle file found for " + videoUrl)
                );

                return Files.readString(downloadedsubsPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not download or read subtitles for" + videoUrl, e);
        } finally {
            // cleanup files/folders
            try (Stream<Path> leftovers = Files.list(tmpDir)) {
                for (Path file: leftovers.toList()) {
                    Files.deleteIfExists(file);
                }
            }

            Files.deleteIfExists(tmpDir);
        }
    }
}
