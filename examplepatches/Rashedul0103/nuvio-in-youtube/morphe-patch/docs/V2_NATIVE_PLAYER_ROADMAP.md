# Player v2 Roadmap: Native YouTube Player Hook

Version 1 ships with `YouTubeStyledPlayerActivity` (AndroidX Media3 ExoPlayer + `SurfaceView` + programmatic controls) because:
- It runs safely alongside official Morphe playback patches (SponsorBlock, Video Quality, Playback Speed, Swipe Controls).
- It supports multi-audio track switching, custom debrid HTTP headers, and embedded + external `.srt` / `.vtt` / `.ass` subtitles without colliding with YouTube's DASH/SABR pipeline or XML layouts.
- Any dead addon or broken HTTP link shows a clear Retry / Back recovery panel and never crashes YouTube.

## Moving to v2 (Native YouTube Player)
1. Validate addon installation, Keystore encryption, stream playback, and resume history on your Vivo Android 12 device using v1.
2. Inspect YouTube `21.35.448` for its internal ExoPlayer `MediaSource` factory instead of overriding playback controller hooks.
3. Add a user toggle: "Use experimental native YouTube player" (default OFF).
4. Skip SponsorBlock / RYD API requests when playing Stremio direct HTTP URLs.
