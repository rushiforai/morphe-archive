# Patches

> Generated from `patches-list.json` — **v1.8.14** (`main`) · **6 patches** across **2 apps** · back to [README](README.md)

---

## Quick IPTV Player (com.pappuraj.quickiptvplayer)

**Supported versions:** `2.4`

| Patch | Details |
|---|---|
| **Bypass Play Store Startup Prompt** | Removes/bypasses the "Get this from Play Store to continue using Quick IPTV Player" block on launch. |
| **Disable Startup Scan &amp; Clear Stale Health Cache** | Disables automatic full-playlist background scanning on startup/playlist load and clears persisted/cached health results on startup and before fresh Search/Favorites passes. |
| **Fix Android TV Long-Press Channel Menu** | Fixes holding D-pad Select/OK on a channel row on Android TV so releasing the button keeps the context menu open instead of closing it and playing the channel. |
| **Improve Live Stream Stability &amp; Auto-Reconnect** | Prevents live streams from permanently stopping when download speed drops to 0 B/s by tuning HTTP read timeouts, monitoring buffering stalls, and automatically reconnecting with exponential backoff on 0 B/s stalls, unexpected stream endings, and recoverable network errors. |
| **Search &amp; Favorites Stream Health Checker** | Automatically checks matching channels when the on-screen keyboard closes on Search (or immediately when opening Favorites) using sequential, rate-safe probing with retry and generation tracking so playable streams aren't falsely marked failed and rows don't get stuck on "Not checked yet". |

---

## XYZ app (com.example.app)

**Supported versions:** `2.0.0` `1.0.2`

| Patch | Details |
|---|---|
| **Example Patch** | Example patch to start with. |

---
