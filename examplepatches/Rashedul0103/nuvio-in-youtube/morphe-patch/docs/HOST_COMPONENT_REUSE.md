> **Outdated design note.** The released patch bundles AndroidX Media3 ExoPlayer for playback; the player and size described below do not match it.

# Lightweight Host-Reuse Architecture (~36 KB delta)

To keep the patched YouTube APK lightweight, TubeStream reuses existing YouTube and Android components instead of bundling duplicate libraries:

- **Video Playback**: Hands direct HTTP/debrid streams to YouTube's internal player hook via `HostUiBridge.tryLaunchHostPlayer(...)` (with Android SDK `VideoView` fallback if a YouTube update changes hooks). Saves ~4.9 MB by removing Media3 ExoPlayer AARs.
- **Captions / Subtitles**: Reuses YouTube's native **CC** drawable (with active red underline) wired directly inside `YouTubeStyledPlayerActivity`.
- **Settings / Audio / Speed**: Reuses YouTube's native **Settings Gear** drawable wired directly inside `YouTubeStyledPlayerActivity`.
- **Icons, Ripples & Theme**: Resolves `yt_*` drawables, `?android:attr/selectableItemBackgroundBorderless`, and theme colors (`yt_black1`, `yt_white1`, `yt_red_brand`) at runtime.
- **JSON Parsing**: Uses Android's built-in `org.json` instead of Gson (~285 KB saved).
- **SponsorBlock / RYD Guard**: `StremioExtension.isStremioVideoId(...)` prevents irrelevant lookups on `tubestream:` streams.
