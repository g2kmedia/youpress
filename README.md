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

- [x] Project setup
- [x] Run yt-dlp from Java
- [x] Subtitle cleanup
- [x] Persistence with JPA
- [x] LLM API call
- [x] RSS endpoint
- [x] Async processing
- [x] Dockerize
- [ ] Angular frontend for settings and management
- [ ] Error handling, config cleanup, tests


> [!WARNING]
> **Work in progress.** Features are incomplete, and the schema and endpoints may change without notice. Some endpoints are temporary test endpoints.
