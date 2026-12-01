package com.g2kmedia.youpress.ytdlp;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/ytdlp")
public class YtDlpController {

    private final YtDlpService ytDlpService;

    public YtDlpController (YtDlpService ytDlpService) {
        this.ytDlpService = ytDlpService;
    }

    @GetMapping("/version")
    public String getYtDlpVersion() {
        return ytDlpService.ytDlpVersion();
    }

    @GetMapping(value = "/dumpjson", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getDumpJson(@RequestParam String url) {
        return ytDlpService.ytDlpDumpJson(url);
    }

    @GetMapping(value = "/metadata", produces = MediaType.APPLICATION_JSON_VALUE)
    public VideoMetadata getVideoMetadata(@RequestParam String url) {
        String rawJsonString = ytDlpService.ytDlpDumpJson(url);
        return ytDlpService.generateVideoMetadataRecord(rawJsonString);
    }

    // Temp API Endpoint for testing
    @GetMapping(value = "subtitles", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getSubtitles(@RequestParam String url, @RequestParam(defaultValue = "en") String lang) throws IOException {
        return ytDlpService.downloadSubs(url, lang);
    }
}
