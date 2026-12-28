package com.g2kmedia.youpress.video;

import com.g2kmedia.youpress.channel.Channel;
import com.g2kmedia.youpress.channel.ChannelRepository;
import com.g2kmedia.youpress.llm.LlmClient;
import com.g2kmedia.youpress.subtitles.SubtitlesChunker;
import com.g2kmedia.youpress.subtitles.SubtitlesCleaner;
import com.g2kmedia.youpress.ytdlp.NoSubtitlesException;
import com.g2kmedia.youpress.ytdlp.VideoMetadata;
import com.g2kmedia.youpress.ytdlp.YtDlpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class VideoPipelineService {
    private final LlmClient llmClient;
    private final String systemPrompt;
    private final SubtitlesChunker subtitlesChunker;
    private final SubtitlesCleaner subtitlesCleaner;
    private final VideoRepository videoRepository;
    private static final Logger logger = LoggerFactory.getLogger(VideoPipelineService.class);
    private final ChannelRepository channelRepository;
    private final YtDlpService ytDlpService;

    public VideoPipelineService(
            LlmClient llmClient,
            @Value("classpath:article-system-prompt.txt") Resource systemPromptResource,
            SubtitlesChunker subtitlesChunker, SubtitlesCleaner subtitlesCleaner,
            VideoRepository videoRepository,
            ChannelRepository channelRepository, YtDlpService ytDlpService) {
        this.llmClient = llmClient;

        try {
            systemPrompt = systemPromptResource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load default system prompt", e);
        }

        this.subtitlesChunker = subtitlesChunker;
        this.subtitlesCleaner = subtitlesCleaner;
        this.videoRepository = videoRepository;
        this.channelRepository = channelRepository;
        this.ytDlpService = ytDlpService;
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

    // Stage 1
    public void discoverNewVideoUploads() {
        List<Channel> channels = channelRepository.findAll();

        for (Channel channel : channels) {
            try {
                Instant checkStartedAt = Instant.now();

                String channelVideosUrl = "https://www.youtube.com/channel/" + channel.getChannelId() + "/videos";
                LocalDate since = channel.getLastCheckedAt().atZone(ZoneOffset.UTC).toLocalDate();

                List<VideoMetadata> foundVideos = ytDlpService.listVideosSince(channelVideosUrl, since);

                foundVideos.forEach(video -> {
                    if (videoRepository.existsById(video.id())) {
                        return;
                    }

                    Video newVideo = new Video();
                    newVideo.setVideoId(video.id());
                    newVideo.setChannel(channel);
                    newVideo.setTitle(video.title());

                    LocalDate videoUploadDate = LocalDate.parse(video.uploadDate(), DateTimeFormatter.BASIC_ISO_DATE);
                    newVideo.setUploadDate(videoUploadDate);

                    newVideo.setStatus(VideoStatus.DISCOVERED);

                    videoRepository.save(newVideo);
                });

                channel.setLastCheckedAt(checkStartedAt);
                channelRepository.save(channel);
            } catch (Exception e) {
                logger.error("Failed to discover videos for channel {}", channel.getChannelId(), e);
            }
        }
    }

    // Stage 2
    public void fetchNewSubtitles() {
        List<Video> videos = videoRepository.findByStatusWithChannel(VideoStatus.DISCOVERED);

        for (Video video : videos) {
            try {
                String videoUrl = "https://www.youtube.com/watch?v=" + video.getVideoId();
                String subsLanguage = video.getChannel().getSubtitlesLanguage();

                String fetchedSubtitles = ytDlpService.downloadSubs(videoUrl, subsLanguage);

                String cleanedSubtitles = subtitlesCleaner.cleanupSubs(fetchedSubtitles);

                video.setCaptionText(cleanedSubtitles);
                video.setStatus(VideoStatus.SUBTITLES_FETCHED);

            } catch (NoSubtitlesException e) {
                logger.info("No subtitles for video {}", video.getVideoId());

                video.setStatus(VideoStatus.NO_SUBTITLES);
            } catch (Exception e) {
                logger.error("Failed to download subtitles for video {}", video.getVideoId(), e);

                video.setStatus(VideoStatus.FAILED);
                video.setErrorMessage(e.getMessage());
            }

            videoRepository.save(video);
        }
    }

    // Stage 3
    public void generateArticlesFromCaptions() {
        List<Video> fetchedSubtitles = videoRepository.findByStatus(VideoStatus.SUBTITLES_FETCHED);

        for (Video video : fetchedSubtitles) {
            try {
                String captionText = video.getCaptionText();

                if (captionText.isBlank()) {
                    video.setStatus(VideoStatus.NO_SUBTITLES);
                } else {
                    String article = generateArticle(captionText);
                    video.setArticleText(article);
                    video.setStatus(VideoStatus.ARTICLE_GENERATED);
                    video.setErrorMessage(null);
                }
            } catch (Exception e) {
                logger.error("Article generation failed for video {}", video.getVideoId(), e);

                video.setStatus(VideoStatus.FAILED);
                video.setErrorMessage(e.getMessage());
            }

            videoRepository.save(video);
        }
    }
}
