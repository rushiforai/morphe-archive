# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **7 patches** across **1 app** · back to [README](README.md)

---

## Twitter (com.twitter.android)

**Supported versions:** `12.48.1-prod.01`

| Patch | Details |
|---|---|
| **Cache Piko drawer item lookups** | Caches string resource lookups in Piko's Customize drawer items extension to avoid UI freezes during navigation and drawer swipes. |
| **Close video viewer with one back gesture** | Closes the video viewer with a single back gesture, also when the video is in landscape or its overlay is hidden. |
| **Disable predictive back gesture** | Skips the interactive predictive back drag preview for in-app navigation and pops the screen cleanly when the gesture is released. |
| **Disable swipe to profile in video viewer** | Disables the horizontal swipe-to-profile gesture in the video viewer so right-edge back gestures do not wiggle the video. |
| **Keep previous screen composed** | Keeps the previous screen composed in the background so going back does not rebuild it from scratch. |
| **Mute timeline videos** | Keeps videos that play inline, such as in the timeline, always muted. Videos opened in the video viewer still play with sound. |
| **Pause videos when leaving the app** | Pauses videos as soon as the app leaves the foreground, instead of about a second later. Videos in picture-in-picture keep playing. |

---
