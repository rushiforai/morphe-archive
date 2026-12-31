# Patches

> Generated from `patches-list.json` — **v1.9.0** (`main`) · **12 patches** across **4 apps** · back to [README](README.md)

---

## Keep Notes (com.google.android.keep)

**Supported versions:** `5.26.501.02.90`

| Patch | Details |
|---|---|
| **GmsCore support (MicroG RE)** | Allows Google Keep to sign in and sync using MicroG RE (app.revanced.android.gms). |
| **In-note search** | Adds a compact pill search bar with match highlighting and up/down navigation inside the note editor top bar. |

---

## Nutracheck (com.nutratech.app.android)

**Supported versions:** `14.6.0`

| Patch | Details |
|---|---|
| **Local Diary** | Enables local food diary storage without a subscription. |

---

## Pixel Camera (com.google.android.GoogleCamera)

**Supported versions:** `10.4.117.936816638.14`

| Patch | Details |
|---|---|
| **Change package name** | Changes the package name and provider authorities so Pixel Camera can be installed alongside the system Pixel Camera app.<br><sub>Options: Package name</sub> |
| **Fix Photos preview black screen** | Defers launching Google Photos from the preview thumbnail until background Portrait/HDR+ processing finishes so it does not open a black screen. |
| **Fix Portrait Mode crash** | Disables EdgeTPU for the Portrait Mode segmenter and falls back to GPU/CPU so Portrait photos do not crash on non-system-signed installs. |
| **Photo date &amp; time stamp** | Adds a customizable date/time stamp to captured photos with settings in Camera Settings (e.g. 23 Dec 26 or 23/12/26). |

---

## Quick IPTV Player (com.pappuraj.quickiptvplayer)

**Supported versions:** `2.4`

| Patch | Details |
|---|---|
| **Bypass Play Store Startup Prompt** | Removes/bypasses the "Get this from Play Store to continue using Quick IPTV Player" block on launch. |
| **Disable Startup Scan &amp; Clear Stale Health Cache** | Disables automatic full-playlist background scanning on startup/playlist load and clears persisted/cached health results on startup and before fresh Search/Favorites passes. |
| **Fix Android TV Long-Press Channel Menu** | Fixes holding D-pad Select/OK on a channel row on Android TV so releasing the button keeps the context menu open instead of closing it and playing the channel. |
| **Improve Live Stream Stability &amp; Auto-Reconnect** | Improves live stream stability with tuned HTTP timeouts, a localhost MPEG-TS stitching proxy, and per-stream #EXTVLCOPT headers. Auto-reconnects with backoff (or on manual Play) across 0 B/s stalls, unexpected endings, and errors. |
| **Search &amp; Favorites Stream Health Checker** | Runs sequential, retry-safe Search (on IME close) and Favorites health checks with generation tracking. Adds up to 4 TV recent searches (clock icon, 0ms check, isolated Search button, and in-dialog list). |

---
