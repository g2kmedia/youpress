package com.g2kmedia.youpress.feed;

import com.g2kmedia.youpress.video.Video;
import com.g2kmedia.youpress.video.VideoRepository;
import com.g2kmedia.youpress.video.VideoStatus;
import com.rometools.rome.feed.synd.*;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedOutput;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class FeedService {
    private final VideoRepository videoRepository;
    private final int maxItems;
    private final String feedLink;

    public FeedService(
            VideoRepository videoRepository,
            @Value("${feed.max-items}") int maxItems,
            @Value("${feed.link}") String feedLink
    ) {
        this.videoRepository = videoRepository;

        if (maxItems <= 0) {
            throw new IllegalArgumentException("feed.max-items must be > 0, got " + maxItems);
        }

        String feedLinkScheme = URI.create(feedLink).getScheme();
        if (!"http".equals(feedLinkScheme) && !"https".equals(feedLinkScheme)) {
            throw new IllegalArgumentException("feed.link must be an http or https URL");
        }

        this.maxItems = maxItems;
        this.feedLink = feedLink;
    }

    @Transactional(readOnly = true)
    public String generateFeed() {
        Pageable pageRequest = PageRequest.of(0, maxItems);
        List<Video> items = videoRepository.findByStatusOrderByUploadDateDesc(VideoStatus.ARTICLE_GENERATED, pageRequest);

        List<SyndEntry> feedEntries = items.stream().map(video -> {
            SyndEntry entry = new SyndEntryImpl();
            entry.setUri(video.getVideoId());
            entry.setTitle(video.getTitle());
            entry.setAuthor(video.getChannel().getName());
            entry.setLink("https://www.youtube.com/watch?v=" + video.getVideoId());

            Date publishedDate = Date.from(video.getUploadDate().atStartOfDay(ZoneId.of("UTC")).toInstant());
            entry.setPublishedDate(publishedDate);

            SyndContent content = new SyndContentImpl();
            content.setType("text/html");
            content.setValue(video.getArticleText());
            entry.setContents(List.of(content));

            return entry;
        }).toList();

        SyndFeed feed = new SyndFeedImpl();
        feed.setFeedType("rss_2.0");
        feed.setLink(feedLink);
        feed.setTitle("YouPress");
        feed.setDescription("They tube it, you press it.");
        feed.setEntries(feedEntries);

        SyndFeedOutput syndFeedOutput = new SyndFeedOutput();

        try {
            return syndFeedOutput.outputString(feed);
        } catch (FeedException e) {
            throw new IllegalStateException("Failed to generate feed", e);
        }
    }
}
