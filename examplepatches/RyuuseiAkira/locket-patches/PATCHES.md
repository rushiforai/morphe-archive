# Patches

> Generated from `patches-list.json` — **v1.4.0** (`main`) · **41 patches** across **1 app** · back to [README](README.md)

---

## Locket Widget (com.locket.Locket)

**Supported versions:** `1.247.3` `1.247.1`

| Patch | Details |
|---|---|
| **Account export &amp; copy link** | Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet. [Toggle in Settings: Restart] |
| **Anti-unsend (keep retracted messages)** | Keeps DM and Group Chat messages visible when the other person unsends them, with persistent 1-on-1 DM storage across restarts, configurable auto-delete interval, and optional [unsent] badge. [Toggle in Settings: Restart]<br><sub>Options: 1-on-1 DM persistence mode, Auto-delete kept messages (hours), Mark kept messages as [unsent]</sub> |
| **Bypass forced updates** | Prevents forced update dialogs, Google Play in-app update flows, and automatic review prompts. [Toggle in Settings: Live (native Play update flow)] |
| **Camera grid overlay** | Draws a live composition grid (Rule of Thirds, 4x4, Golden Ratio, or Crosshair) and a quick toggle button on the viewfinder without appearing in captured photos. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default grid layout, Default grid opacity (%), Show viewfinder quick toggle button</sub> |
| **Chat ghost mode** | Suppresses read receipts in 1-on-1 DMs and Group Chats (while clearing local badges) and adds a manual mark-as-read eye icon in chat headers. [Toggle in Settings: Restart (defaults OFF)] |
| **Custom quick reactions** | Replaces the Moment quick-reaction bar with your own custom emojis. [Toggle in Settings: Restart (defaults OFF)]<br><sub>Options: Quick-reaction emojis, Pin exact emoji order</sub> |
| **Default back camera** | Starts the main camera on the back lens instead of the front selfie camera. [Toggle in Settings: Restart] |
| **Disable haptic feedback** | Disables vibration and haptic feedback across camera, tabs, and buttons. [Toggle in Settings: Restart (defaults OFF)] |
| **Disable tracking and analytics** | Disables AppsFlyer, Amplitude, Sentry crash/tracing, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry. [Toggle in Settings: Live (native dispatchers &amp; Promise hooks; manifest flags stay disabled)] |
| **Exact timestamps** | Replaces fuzzy relative dates (2h, 3d, just now) with compact exact clock times &amp; dates across History, Catch Up, and chat. [Toggle in Settings: Restart]<br><sub>Options: 24-hour clock, Always show chat timestamps</sub> |
| **Extended zoom tap stops** | Customize the camera zoom pill stop cycle (e.g. 0.5x / 1x / 3x or 0.5x / 1x / 2x / 3x) with live presets &amp; custom lists, safely clamped to each lens's hardware range. [Toggle in Settings: Restart]<br><sub>Options: Default zoom tap stops</sub> |
| **Faster camera shutter** | Uses fast preview snapshots on Android 14+ (API 34+) instead of full-capture takePhoto. Trades HDR/low-light quality for shutter speed. [Toggle in Settings: Restart] |
| **Fix reactions in History** | Includes from_memory: true in History reaction requests so reactions register on the server. [Patch-time only] |
| **Force-silent shutter** | Forces the camera shutter completely silent even when Remote Config sets shutterSound="on" or on JP/KR regional defaults, without affecting capture callbacks. [Toggle in Settings: Live] |
| **Frosted background blur** | Enables Locket's frosted glass background blur across navigation bars, reply bars, and sheets. [Toggle in Settings: Restart] |
| **Full-res avatar viewer &amp; save** | Long-press any profile avatar in chats, headers, or friend lists to preview it in full resolution and save it to Pictures/Locket. [Toggle in Settings: Live] |
| **Ghost mode** | Prevents Locket from marking viewed History moments as seen and adds a manual mark-as-viewed eye icon on friend moments. [Toggle in Settings: Restart (defaults OFF)] |
| **Hide upgrade and invite prompts** | Hides Gold subscription banners, feature discovery popups, settings upsells, and rewarded referral prompts. [Toggle in Settings: Restart] |
| **High-quality media** | Uploads high-quality photos (92% WebP/JPEG, 1440px+), unlocks 1080p extended camera video recording, and loads full-res photos in History. [Toggle in Settings: Restart]<br><sub>Options: Photo upload size (px), Photo upload quality (%), Camera video resolution (px), +1 more</sub> |
| **Locket Gold ring &amp; badge** | Shows the client-side Locket Gold avatar ring and self-only Gold heart badge locally. [Toggle in Settings: Restart (badge defaults OFF)] |
| **Long-press copy captions** | Long-press any moment caption to copy it to your clipboard, and enables copying captions on Group Chat moments from the chat menu. [Toggle in Settings: Live] |
| **Lossless square video passthrough** | Skips Media3 video re-encoding and stream-copies directly when a video already matches target square dimensions and upload size limit. [Toggle in Settings: Live] |
| **Prevent double shutter firing** | Prevents duplicate full-photo shutter fallback on snapshot errors unless the camera preview truly had no frame ready. [Toggle in Settings: Restart] |
| **Remote Config explorer** | Adds an in-app Firebase Remote Config browser &amp; typed override editor inside Locket Patches Settings (live for native getters, restart for JS). [Toggle in Settings: Live] |
| **Remove ads** | Disables history feed ads, ad reporting, client-side ad eligibility gates, and Nimbus ad SDK startup. [Toggle in Settings: Restart] |
| **Remove share watermarks** | Strips Locket overlay watermarks from shared History and Moment images while preserving normal saving and scaling. [Toggle in Settings: Live] |
| **Save &amp; share any moment** | Unlocks History sharing on restricted/celebrity accounts, exports raw video Memories as MP4, and removes Rewind watermarks. [Toggle in Settings: Restart] |
| **Screenshot &amp; recording privacy** | Blocks Android 14+ screenshot detection callbacks, strips FLAG_SECURE restrictions, and disables Sentry UI screenshot capture. [Toggle in Settings: Live] |
| **Settings menu** | Adds a Locket-styled 'Locket Patches' bottom sheet inside Locket's Support settings to toggle patches live or on restart, plus a master Pause all patches switch.<br><sub>Options: Default diagnostic logging mode</sub> |
| **Smooth camera UI render** | Moves CameraConfig capture overrides off the synchronous React Native JS render thread to reduce camera UI jank. [Patch-time only] |
| **Streak &amp; nudge silencer** | Unlocks Locket's built-in Notifications settings sheet, silences daily streak reminders and weekly Rollcall prompts live without muting friends' posts, and optionally hides streak UI counters. [Toggle in Settings: Live]<br><sub>Options: Silence daily streak reminders, Silence weekly Rollcall prompts, Hide streak counters in UI</sub> |
| **Unlimited captions** | Raises Moment caption line/character caps and displays full multi-line captions in History without 4-line truncation. [Toggle in Settings: Restart]<br><sub>Options: Max caption lines, Max multi-line characters, Max single-line characters, +1 more</sub> |
| **Unlock Catch Up deck** | Enables Locket's hidden swipeable Catch Up card stack on widget taps and exposes the Catch-Up Preview row in Settings. [Toggle in Settings: Restart]<br><sub>Options: Always open Catch Up on widget tap</sub> |
| **Unlock Gold** | Unlocks client-side Locket Gold features, preserves custom Gold app icons/widget frames/camera themes across launches, and unlocks the seasonal Year of the Horse app icon. [Toggle in Settings: Restart] |
| **Unlock QR code &amp; scanner** | Enables Locket's hidden 3D gyroscope QR profile card and in-app camera QR friend scanner. [Toggle in Settings: Restart] |
| **Unlock all caption overlays** | Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7. [Toggle in Settings: Restart] |
| **Unmirror front camera** | Horizontally flips front-camera selfies so preview and uploaded photos match what you see. [Toggle in Settings: Restart (defaults OFF)] |
| **Unsend &amp; delete** | Unlocks Group Chat message unsend, removes the 24-hour DM unsend limit, and enables deleting any History moment. [Toggle in Settings: Restart]<br><sub>Options: Skip confirmation prompts</sub> |
| **Upload videos from camera roll** | Allows selecting and uploading videos from the device gallery alongside photos. [Patch-time only; requires Unlock Gold]<br><sub>Options: Max video file size (MiB)</sub> |
| **Volume zoom &amp; self-timer** | Repurposes volume keys on the camera screen to step zoom stops or zoom smoothly ±0.5x (or restore stock shutter / system volume), and adds a live customizable 1–60 s photo &amp; video self-timer with viewfinder countdown HUD. [Toggle in Settings: Live]<br><sub>Options: Default volume rocker action, Default camera self-timer (seconds), Show viewfinder timer button</sub> |
| **Widget refresh control** | Customize the home-screen widget background refresh interval (0 = Manual only, 1-14 min AlarmManager, 15-720 min WorkManager) with live rescheduling. [Toggle in Settings: Live]<br><sub>Options: Widget refresh interval (minutes), Stealth widget open</sub> |

---
