# Update-Safe Design & Reliability Guide

| Concern | Solution |
|---|---|
| **YouTube & Morphe updates** | Uses a single unobfuscated `MainActivity` lifecycle hook (with superclass fallback and `Throwable` guards) plus a transparent `Window.Callback` top-left logo tap interceptor — zero fragile string fingerprints or silent skips. Works even when Morphe Custom Branding shows Premium or a custom logo. |
| **Video Playback** | **Media3 ExoPlayer** with a 100% programmatic `SurfaceView` + guarded `SubtitleView` (zero `media3-ui` `PlayerView` XML/`R.layout` crash risk inside patched YouTube), `DefaultHttpDataSource` custom `proxyHeaders`, HLS, MKV, multi-audio, playback speed, `.srt`/`.vtt` subtitles, plus **"Open in external player"** (VLC/MX/mpv) fallback. |
| **Direct HTTP only** | Strict direct HTTP/HTTPS filtering skips torrent/`infoHash` entries cleanly. |
| **Speed & Offline Resilience** | `PosterLoader` memory `LruCache` + 30 MB SHA-256 disk cache; `StremioClient` 15-min catalog & 1-hr meta disk TTL cache with stale fallback + tight 5s/9s timeouts. Streams are never cached. |
| **Zero Data Loss on Reinstall** | **Export / Import JSON backup** in **Settings → Data & Storage** using Android Storage Access Framework (zero extra permissions). **Keep the same signing keystore** in Morphe Manager so updating patched YouTube preserves all app data automatically. |
| **Security** | Addon manifest URLs encrypted with Android Keystore AES-256-GCM; manifest URLs and `proxyHeaders` are never logged; redirects strictly checked for HTTP/HTTPS. |
