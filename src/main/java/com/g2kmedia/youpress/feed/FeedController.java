package com.g2kmedia.youpress.feed;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FeedController {
    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping(value = "/feed.xml", produces = "application/rss+xml")
    public String getFeed() {
        return feedService.generateFeed();
    }
}
