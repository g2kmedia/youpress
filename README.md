# YouPress

A Spring Boot service that watches YouTube channels for new videos, turns their subtitles into readable articles with an LLM, and serves them as an RSS feed.

> [!NOTE]
> Articles are generated from other people's videos, so the feed is meant for **personal use only**.

## How it works

1. Check subscribed channels for new videos
2. Fetch subtitles and metadata with `yt-dlp`
3. Clean the captions (VTT → plain text)
4. Generate an article via any OpenAI-compatible LLM API
5. Store everything in the DB and serve the latest articles as a feed

## Roadmap

- [x] 1. Project setup
- [x] 2. Run yt-dlp from Java
- [x] 3. Subtitle cleanup
- [x] 4. Persistence with JPA
- [ ] 5. LLM API call *(in progress)*
- [ ] 6. RSS endpoint
- [ ] 7. Async processing
- [ ] 8. Dockerize
- [ ] 9. Error handling, config cleanup, tests
- [ ] 10. Angular frontend for settings and management

> [!WARNING]
> **Work in progress.** Features are incomplete, and the schema and endpoints may change without notice. Some endpoints are temporary test endpoints.
