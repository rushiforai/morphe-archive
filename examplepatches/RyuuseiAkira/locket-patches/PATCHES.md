# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **23 patches** across **1 app** · back to [README](README.md)

---

## Locket Widget (com.locket.Locket)

**Supported versions:** `1.247.3` `1.247.1`

| Patch | Details |
|---|---|
| **Bypass forced updates** | Prevents forced update dialogs, Google Play in-app update flows, and automatic review prompts. [Toggle in Settings: Live (native Play update flow)] |
| **Chat ghost mode** | Suppresses read receipts in 1-on-1 DMs and Group Chats while still clearing your local unread badge. [Toggle in Settings: Restart (defaults OFF)] |
| **Default back camera** | Starts the main camera on the back lens instead of the front selfie camera. [Patch-time only] |
| **Disable haptic feedback** | Disables vibration and haptic feedback across camera, tabs, and buttons. [Toggle in Settings: Restart (defaults OFF)] |
| **Disable tracking and analytics** | Disables AppsFlyer, Amplitude, Sentry crash/tracing, Firebase Analytics/Performance, and native telemetry. [Toggle in Settings: Live (native dispatchers &amp; Promise hooks; manifest flags stay disabled)] |
| **Faster camera shutter** | Uses fast preview snapshots on Android 14+ (API 34+) instead of full-capture takePhoto. Trades HDR/low-light quality for shutter speed. [Toggle in Settings: Restart] |
| **Fix reactions in History** | Includes from_memory: true in History reaction requests so reactions register on the server. [Patch-time only] |
| **Frosted background blur** | Enables Locket's frosted glass background blur across navigation bars, reply bars, and sheets. [Toggle in Settings: Restart] |
| **Ghost mode** | Prevents Locket from marking viewed History moments as seen. [Toggle in Settings: Restart (defaults OFF)] |
| **Hide upgrade and invite prompts** | Hides Gold subscription banners, feature discovery popups, settings upsells, and rewarded referral prompts. [Toggle in Settings: Restart] |
| **High-quality media** | Uploads high-quality photos (92% WebP/JPEG, 1440px+), unlocks 1080p extended camera video recording, and loads full-res photos in History. [Toggle in Settings: Restart]<br><sub>Options: Photo upload size (px), Photo upload quality (%), Camera video resolution (px), +1 more</sub> |
| **Locket Gold ring &amp; badge** | Shows the client-side Locket Gold avatar ring and self-only Gold heart badge locally. [Toggle in Settings: Restart (badge defaults OFF)] |
| **Remove ads** | Disables history feed ads, ad reporting, client-side ad eligibility gates, and Nimbus ad SDK startup. [Toggle in Settings: Restart] |
| **Remove share watermarks** | Strips Locket overlay watermarks from shared History and Moment images while preserving normal saving and scaling. [Toggle in Settings: Live] |
| **Save &amp; share any moment** | Unlocks History sharing on restricted/celebrity accounts, exports raw video Memories as MP4, and removes Rewind watermarks. [Toggle in Settings: Restart] |
| **Screenshot &amp; recording privacy** | Blocks Android 14+ screenshot detection callbacks, strips FLAG_SECURE restrictions, and disables Sentry UI screenshot capture. [Toggle in Settings: Live] |
| **Settings menu** | Adds a Locket-styled 'Locket Patches' bottom sheet inside Locket's Support settings to toggle patches live or on restart, plus a master Pause all patches switch. |
| **Unlimited captions** | Raises the 36-char single-line and 4-line / 200-char multi-line Moment caption limits. [Toggle in Settings: Restart]<br><sub>Options: Max caption lines, Max multi-line characters, Max single-line characters</sub> |
| **Unlock Gold** | Unlocks client-side Locket Gold features, preserves custom Gold app icons/widget frames/camera themes across launches, and unlocks the seasonal Year of the Horse app icon. [Toggle in Settings: Restart] |
| **Unlock all caption overlays** | Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7. [Toggle in Settings: Restart] |
| **Unmirror front camera** | Horizontally flips front-camera selfies so preview and uploaded photos match what you see. [Toggle in Settings: Restart (defaults OFF)] |
| **Unsend &amp; delete** | Unlocks Group Chat message unsend, removes the 24-hour DM unsend limit, and enables deleting any History moment. [Toggle in Settings: Restart]<br><sub>Options: Skip confirmation prompts</sub> |
| **Upload videos from camera roll** | Allows selecting and uploading videos from the device gallery alongside photos. [Patch-time only; requires Unlock Gold]<br><sub>Options: Max video file size (MiB)</sub> |

---
