package com.g2kmedia.youpress.ytdlp;

import com.g2kmedia.youpress.llm.OpenAiCompatibleClient;
import com.g2kmedia.youpress.subtitles.SubtitlesChunker;
import com.g2kmedia.youpress.subtitles.SubtitlesCleaner;
import com.g2kmedia.youpress.video.VideoPipelineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ytdlp")
public class YtDlpController {

    private final YtDlpService ytDlpService;
    private final VideoPipelineService videoPipelineService;
    private final SubtitlesCleaner subtitlesCleaner;

    public YtDlpController (YtDlpService ytDlpService, SubtitlesChunker subtitlesChunker, OpenAiCompatibleClient openAiCompatibleClient, VideoPipelineService videoPipelineService, SubtitlesCleaner subtitlesCleaner) {
        this.ytDlpService = ytDlpService;
        this.videoPipelineService = videoPipelineService;
        this.subtitlesCleaner = subtitlesCleaner;
    }

    @GetMapping("/version")
    public String getYtDlpVersion() {
        return ytDlpService.ytDlpVersion();
    }
}
