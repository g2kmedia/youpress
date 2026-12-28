package com.g2kmedia.youpress.video;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class VideoScheduler {
    private final VideoPipelineService videoPipelineService;

    public VideoScheduler(VideoPipelineService videoPipelineService) {
        this.videoPipelineService = videoPipelineService;
    }

    @Scheduled(fixedDelay = 60, timeUnit = TimeUnit.MINUTES)
    public void runVideoPipeline() {
            videoPipelineService.discoverNewVideoUploads();
            videoPipelineService.fetchNewSubtitles();
            videoPipelineService.generateArticlesFromCaptions();
    }
}
