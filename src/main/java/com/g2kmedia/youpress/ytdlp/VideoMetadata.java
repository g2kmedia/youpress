package com.g2kmedia.youpress.ytdlp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VideoMetadata(
            String id,
            String title,
            String description,
            @JsonProperty("upload_date") String uploadDate,
            String thumbnail,
            String channel,
            @JsonProperty("channel_id") String channelId
) {}
