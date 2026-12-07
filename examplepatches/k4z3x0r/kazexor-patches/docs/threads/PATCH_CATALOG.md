# Threads X0R — Complete 67-Patch Catalog (`com.instagram.barcelona` `457.0.0.57.74`)

All **67** patches (`60` default-ON + `7` opt-in) target `com.instagram.barcelona` (`457.0.0.57.74`, `minSdk 28`), compile cleanly with Android API 26 AnimalSniffer compliance, and run **100% non-root**.

## Core & Compatibility (`2` Default)
1. **Settings menu** (`default = true`) — Adds the native **Threads X0R** settings screen (accessible via Threads Settings row, long-pressing the Threads feed logo, dynamic launcher shortcut, `APPLICATION_PREFERENCES`, and `zaxor-threads://settings` deep link), live search, Master Pause, CrashGuard safe mode, **1-tap Quick Profiles** (*Night reading OLED*, *Stealth privacy*, *Zen focus* + atomic **Undo**), JSON settings backup/restore, diagnostics export, in-app 12-language switcher (including 100% Vietnamese with **649** translated strings), local session filter stats, and safe media cache cleaner.
2. **Restore screens on re-signed builds** (`default = true`) — Restores Threads screens that reject re-signed APKs.

## Privacy & Stealth (`8` Default + `1` Opt-in)
3. **DM ghost mode — Hide read receipts** (`default = true`, starts off) — Quad-layer suppression of `ChatRepository.A0a`, Slide read receipt mutations (`LX/QmL;.E9G(null)` callback-safe), active-in-thread presence beacons, and legacy Direct `mark_thread_seen-` requests.
4. **DM ghost mode — Hide typing indicator** (`default = true`, starts off) — Suppresses outgoing `BcnPublishTypingIndicatorEventMutation` typing indicators.
5. **Strip photo EXIF & GPS on upload** (`default = true`, starts off) — Lossless ITU-T T.81 JPEG allowlist scrubber stripping GPS coordinates, camera model, timestamps, XMP/IPTC/COM segments, and Motion Photo tails before upload while preserving orientation and ICC profiles, plus safe geometric `ExifInterface` filtering.
6. **Disable analytics** (`default = true`) — Suppresses Meta analytics uploads across `PIGEON`, `DEFAULT`, and `MQTT` channels.
7. **Disable screenshot detection** (`default = true`) — Blocks screenshot and Android 14+ screen-capture observer notifications.
8. **Sanitize sharing links** (`default = true`) — Strips Meta tracking query parameters (`xmt`, `slof`, `igsh`, etc.) from shared and copied links.
9. **Remove the advertising ID** (`default = true`) — Strips `AD_ID` permission from the manifest.
10. **Spoof SIM region** (`default = true`) — Spoofs SIM MCC/MNC/ISO country code locally for region-gated testing.
11. **Remove invasive permissions** (`default = false`, opt-in) — Strips 8 invasive manifest permissions (`DETECT_SCREEN_CAPTURE`, `DETECT_SCREEN_RECORDING`, `READ_CONTACTS`, `READ_PHONE_STATE`, `CALL_PHONE`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `ACCESS_MEDIA_LOCATION`).

## Security & Network (`4` Default + `1` Opt-in)
12. **App lock (Biometric & PIN)** (`default = true`, starts off) — Pause-immune `BiometricPrompt` (`BIOMETRIC_STRONG`) and/or local `PBKDF2WithHmacSHA256` (`100,000` iterations) salted PIN (4–8 digits) with 5-attempt exponential lockout, deep-link bypass immunity, and configurable lock timeout (Immediate / 15s / 1m / 5m).
13. **Recents & screenshot privacy shield** (`default = true`, starts off) — Pause-immune `FLAG_SECURE` and Android 13+ `setRecentsScreenshotEnabled(false)` across all Threads activities and dialogs.
14. **Allow screenshots everywhere** (`default = true`, starts off) — Strips `FLAG_SECURE` from Threads windows and `SurfaceView`s; automatically yields whenever App Lock or Recents Privacy Shield is active.
15. **Per-app HTTP proxy** (`default = true`, starts off) — Routes Threads HTTP/HTTPS or SOCKS5 traffic through a user-configured app-scoped proxy with host/port-pinned credentials (redacted from exports and logs) and live `Proxy.NO_PROXY` TCP reachability testing.
16. **Trust user-added certificates** (`default = false`, opt-in) — Adds user certificate store trust to Android's network security configuration.

## Feed & Content Control (`13` Default)
17. **Default home feed** (`default = true`, starts off) — Opens Threads straight to **Following**, **For you**, or **Ghost posts** instead of resetting to Meta's default tab.
18. **Hide ads** (`default = true`) — Strips sponsored posts and injected ad units from For You and Following feeds.
19. **Hide suggested users** (`default = true`) — Removes suggested-account carousels and follow recommendation units.
20. **Hide feed trends & promo cards** (`default = true`, starts off) — Hides trending topic clusters and promotional banner units across all 80 `LX/3AH;` feed unit types.
21. **Hide Meta AI prompts** (`default = true`, starts off) — Blocks Ask Meta AI post upsells and Meta AI feed units.
22. **Filter feed posts** (`default = true`, starts off) — Local multi-rule post filter supporting custom keywords, `#hashtags`, `@usernames`, `/regex/`, plus dedicated toggles for Reposts, Quote Posts, External Links, AI-labeled Posts, Ghost Posts, and Verified Accounts.
23. **Hide interest prompts** (`default = true`) — Removes interest-picker and topic onboarding cards.
24. **Hide ghost post bubbles** (`default = true`) — Removes floating ghost-post bubbles from the feed.
25. **Block background-return feed refresh** (`default = true`) — Preserves scroll position when returning to Threads from background.
26. **Disable video autoplay** (`default = true`) — Stops feed videos from auto-playing until tapped.
27. **Disable video looping** (`default = true`, starts off) — Dual-layer (`HeroServicePlayer` + `MediaPlayer`) stop-at-end playback.
28. **Video playback speed** (`default = true`, starts off) — Custom playback speed (`0.5x`, `0.75x`, `1.0x`, `1.25x`, `1.5x`, `1.75x`, `2.0x`) applied cleanly across `HeroServicePlayer.setPlaybackSpeedInternal`, `playInternal`, and `HeroManager.setPlaybackSpeed`.
29. **Default video audio mode** (`default = true`, starts off) — Start videos unmuted (keeping tap-to-mute working per player), or enforce Always unmuted / Always muted across `HeroServicePlayer` and `MediaPlayer`.

## Comments, Posts & Links (`8` Default)
30. **Filter comments** (`default = true`) — Filters spam replies by words, shop domains, or regex rules.
31. **Auto-reveal spoiler text** (`default = true`, starts off) — Automatically reveals both hidden spoiler text spans and blurred spoiler media (`is_spoiler_media`) while leaving user drafts untouched.
32. **Hide post buttons** (`default = true`) — Individually hide Like, Reply, Repost, Share, or Save action buttons on posts and replies.
33. **Hide engagement counts (Zen mode)** (`default = true`, starts off) — Hides Like, Reply, Repost, and Share numbers under posts while keeping every action button visible, tappable, and accessibility-labeled.
34. **Confirm before Like & Repost** (`default = true`, starts off) — Independent confirmation dialogs before liking or reposting a thread (Compose-identity-stable via `WeakHashMap`) to prevent accidental taps while scrolling.
35. **Show exact post times** (`default = true`) — Displays exact timestamps alongside relative ages (plus hold-to-copy post text built into `Settings menu`).
36. **Open links in browser** (`default = true`) — Opens external post links directly in your system browser instead of Meta's in-app WebView.
37. **Custom share domain** (`default = true`, starts off) — Rewrites shared `threads.com` / `threads.net` URLs to `vxthreads.net`, `fixthreads.net`, or a custom validated hostname.

## Media & Downloads (`4` Default)
38. **Save photos and videos** (`default = true`) — Adds native non-root photo, video, and multi-page carousel downloads with progress notification, custom folder, filename template, and quality selector.
39. **Full size profile pictures** (`default = true`) — Tap any avatar to view and save the full-resolution profile photo.
40. **Max image quality** (`default = true`) — Requests highest available image resolution from Threads CDN.
41. **High-quality photo uploads** (`default = true`, starts off) — Forces Threads' `high_quality_media_upload` mode and boosts JPEG `Bitmap.compress` quality to 100% when posting photos.

## Display & Ergonomics (`7` Default)
42. **High refresh rate (120Hz / 90Hz)** (`default = true`, starts off) — Locks Threads windows to Max / 120Hz / 90Hz / 60Hz display modes.
43. **Disable HDR brightness boost** (`default = true`, starts off) — Clamps all 5 Android HDR boost APIs (`11` call sites) to SDR / `1.0x` headroom.
44. **OLED night dimmer & warm filter** (`default = true`, starts off) — Attaches a touch-transparent dimming (`0–75%`) and warm amber filter (`0–65%`) overlay to every Threads activity and settings dialog.
45. **Keep screen awake** (`default = true`, starts off) — Applies `FLAG_KEEP_SCREEN_ON` while Threads is in the foreground.
46. **Allow landscape & split-screen** (`default = true`, starts off) — Relaxes `screenOrientation="unspecified"` and `resizeableActivity="true"` across all 16 non-camera browsing/modal/webview activities while preserving portrait when OFF.
47. **Disable haptic feedback** (`default = true`, starts off) — Dual-layer blocker across `View.performHapticFeedback` (`33` sites) and all 7 `Vibrator.vibrate` overloads (`11` sites).
48. **Conscious usage gate & daily timer** (`default = true`, starts off) — Local `yyyyMMdd` foreground timer (`15–120 min` daily limit) with a mindful break prompt, 15-minute snooze, live daily counter, and 1-tap reset.

## Appearance & Interface (`14` Default)
49. **Pure black dark mode** (`default = true`) — Replaces dark gray backgrounds with true `#000000` AMOLED black.
50. **Dark theme palettes** (`default = true`, starts off) — Extends Pure Black with 6 curated OLED/dark palettes: AMOLED Black, Catppuccin Mocha, Nord Polar, Tokyo Night, Midnight Ocean, and Dracula.
51. **Custom accent color** (`default = true`, starts off) — Applies 8 curated accent presets plus Android 12+ Material You dynamic accent across Settings UI, Floating Tab Bar, and App Lock.
52. **Custom UI font scale** (`default = true`, starts off) — Independent in-app UI font scale (`80%–135%`) without altering system font size.
53. **Custom font** (`default = true`) — Loads user-supplied `.ttf`/`.otf` typefaces across Threads.
54. **Floating tab bar** (`default = true`) — Replaces the docked bottom bar with an accent-tinted floating glass pill bar.
55. **Hide navigation tabs** (`default = true`, starts off) — Individually hides Search, Create (`+`), Activity (heart), or Messages tabs from the bottom navigation bar while always keeping Home and Profile visible (coexists cleanly with Floating tab bar).
56. **Hide verified badges** (`default = true`, starts off) — UI-only hiding of Compose verified checkmark badges without altering `User.isVerified()`.
57. **Hide the Activity badge** (`default = true`) — Hides the red notification badge dot on the Activity tab.
58. **Hide the Instagram button** (`default = true`) — Hides the Instagram cross-app shortcut in the profile header.
59. **Hide the Create group button** (`default = true`) — Hides the Create group prompt button.
60. **Disable swipe to Search** (`default = true`) — Prevents accidental left/right swipes into Search.
61. **Double-back to exit** (`default = true`, starts off) — Requires pressing Back twice within 2 seconds before exiting Threads (with full Android 13–17 Predictive Back `OnBackInvokedCallback` support).
62. **Threads X0R header logo** (`default = true`) — Displays the custom header logo at the top of the feed.

## Packaging & Coexistence (`5` Opt-in)
63. **Change package name** (`default = false`) — Clones Threads under a separate package name (e.g. `com.instagram.barcelona.zaxor`) with namespaced authorities/permissions for clean side-by-side installation.
64. **Change app name** (`default = false`) — Customizes launcher display name (e.g. `Threads X0R`).
65. **Custom launcher icon** (`default = false`) — Replaces launcher icons with the custom monochrome/branded vector icon.
66. **Change version code** (`default = false`) — Raises `versionCode` to `2147483647` to prevent Google Play auto-overwrite while spoofing the true version back to Threads.
67. **Remove share targets** (`default = false`) — Removes Threads from Android's incoming Share sheet while keeping outgoing sharing intact.
