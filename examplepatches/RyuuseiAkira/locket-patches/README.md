# ⚠️ THIS REPOSITORY IS ARCHIVED & HANDED OVER ⚠️

> [!CAUTION]
> # 📦 PROJECT MOVED TO [`toidicakhia/morphe-app-patches`](https://github.com/toidicakhia/morphe-app-patches)
>
> ### **This repository is archived and will no longer receive updates here.**
>
> **All Locket Widget patches from this project are being merged into [`toidicakhia/morphe-app-patches`](https://github.com/toidicakhia/morphe-app-patches), which is now taking over maintenance and future releases.**
>
> ### 👉 Switch your Morphe patch source to:
> ```
> https://github.com/toidicakhia/morphe-app-patches
> ```
> ### 🔗 New home & updates: **https://github.com/toidicakhia/morphe-app-patches**

---

# 🧩 Akira Patches

Morphe patches for **Locket Widget** (`com.locket.Locket`).

## ➕ Add to Morphe

**One tap** (open on the phone that runs Morphe Manager):
[**Add to Morphe**](https://morphe.software/add-source?github=RyuuseiAkira/locket-patches)

**Manually:** Morphe Manager → patch sources **+** → **Remote** → paste
`https://github.com/RyuuseiAkira/locket-patches`

Uninstall the Play Store version of Locket Widget first. The patched build is signed with a different key.
Provide an unmodified APK / APKM (such as `com.locket.Locket` `1.247.3`).

> GPLv3 · Not affiliated with Locket Labs. Targets the Locket Widget versions in the patch list below.
> **Locket Gold & cosmetics** and **Video upload & export toolkit** depend on `spoofSignaturePatch` (`PackageManager` signature spoofing) so Firebase Auth, Remote Config, and App Check still pass original-certificate checks on re-signed builds.
> Server-enforced entitlements, backend payment receipts, and server-side subscription checks stay controlled by Locket's servers; client-side Gold gates driven by `android_gold_subscription_override` are unlocked locally.

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v2.0.0](https://github.com/RyuuseiAkira/locket-patches/releases/tag/v2.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**61 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 61 | `1.247.3`, `1.247.2`, `1.247.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
<!-- PATCHES_END -->

## ⚙️ In-App Settings Toggles

Open **Locket → Profile / Settings → Akira Patches** (Support section) — or long-press the Locket launcher icon → **Akira Patches** — to control all **61 patches** (`60` default ON, `1` opt-in OFF: **Disable Play Store auto-updates**) and their **94 in-app feature switches** without repatching. The clean English-only settings sheet features a pinned search bar and organizes everything with **Tools** right at the top (grouped into **Captions & Overlays**, **Moments & Media**, **Friends & Chats**, and **Storage & Backup** for 1-tap access to Custom caption presets, Weather & Location spoofer, **Now Playing Music & Auto-Sync**, **Custom font**, **Saved drafts**, **Recipient presets**, Bulk save moments, Manage VIP auto-save friends, **Search & Filter History**, **Bookmarks Vault**, Export chat conversations, Manage muted friends, Clear saved unsent messages, **Backup & restore settings**, and **Manage cache & storage**), followed by **Master** (`Pause all patches`, plus `Viewfinder icons` with an expandable tray to toggle **Grid**, **Self-timer**, **Microphone**, **Exposure (EV)**, and **Drafts** icons independently, and `Quick-action pill` with an expandable tray to toggle **Bookmark**, **Search**, and **Add to VIP** icons independently), 5 aligned feature sections (**Appearance**, **Captions**, **Camera & Media**, **Feed & Privacy**, and **Widgets & System**), **Diagnostics** (**Diagnostic logging**, **Export log**, **Clear saved logs**, **Copy debug info**, and **Remote Config explorer**), **Actions** (**Restart Locket**, **Reset to defaults**), and **Credits** linking directly to GitHub (`RyuuseiAkira/locket-patches`), Discord (`@_4k1ra1310`), `k4z3x0r/kazexor-patches`, and `toidicakhia/morphe-app-patches`. **Keep screen awake** and **Hide Locket in Recents** are built-in `Live` switches provided directly by **Settings menu** (`default OFF` in Settings):

| Patch | Category | Default | In-App Settings Toggle | Notes |
|---|---|---|---|---|
| **Settings menu** | Settings | ON | Master **Pause all patches** (`Restart`) + built-in `Live` **Keep screen awake** & **Hide Locket in Recents** | Locket-native English **Akira Patches** sheet with live search, grouped **Tools** (incl. JSON **Backup & restore** and **Manage cache & storage**), expandable **Viewfinder icons** & **Quick-action pill** toggles, and master pause |
| **Locket Gold & cosmetics** | Appearance | ON | **Toggleable (`Restart`)**; Gold accent colour is patch-time (`#FFD871` stock no-op) | Client-side Gold features, custom icon/frame/theme persistence, Year of the Horse icon, separate **Gold avatar ring** (default ON) & self-only **Gold heart badge** (default OFF), plus optional 8-palette **Gold accent colour** |
| **Display, blur & haptics** | Appearance | ON | **Toggleable (`Live` refresh rate / `Restart` blur, haptics & FlashList)** | Locks display refresh rate (`Max`, `120 Hz`, `90 Hz`, `System`) + FlashList fast gallery, frosted glass background blur across 55+ screens, and optional disable haptic feedback (**default OFF in Settings**) |
| **AMOLED black & custom backdrop theme** | Appearance | ON | **Toggleable (`Live`)** | Overrides feed & History backdrop colors live to Pure AMOLED Black (`#000000`) or 6 curated dark palettes (**default OFF in Settings**) |
| **Cover screen & Z Flip layout** | Appearance | ON | **Toggleable (`Restart`)** | Adapts Home camera, Post-Capture, and History for Galaxy Z Flip / Motorola Razr cover screens with Split Studio & Compact Vertical layouts, nav bar modes, and live fold/unfold transitions |
| **Custom font** | Appearance | ON | **Toggleable (`Restart`)** | Replaces Locket's UI text with a chosen system font or imported `.ttf`/`.otf` file while preserving vector icon fonts (**default OFF in Settings**) |
| **Default start tab** | Appearance | ON | **Toggleable (`Restart`)** | Choose Camera, History, or Chat on a plain launcher cold start without affecting widget taps or notifications |
| **Hide UI clutter & prompts** | Appearance | ON | **Toggleable (`Restart`)** | Independently hides Gold upgrade/referral upsells & Settings invite banner (default ON), Rollcall promo banners (default OFF), and History friend-suggestion cards & tooltips (default OFF) |
| **Caption overlays, polls & copy** | Captions | ON | **Toggleable (`Restart` overlays / `Live` custom presets & copy)** | Unlocks Music, Weather, Location, Review, Streak, seasonal/holiday overlays 24/7, native 2-emoji Polls, Live Streak Flame & 12-Zodiac Star Sign cards, custom 2/3-stop gradient & no-emoji caption presets (`⭐ Custom`) with picker shortcut, and live long-press clean copy on sent captions, DM replies & Group Chat captions |
| **Fix & spoof Weather & Location overlays** | Captions | ON | **Toggleable (`Live`)** | Restores live Weather (Open-Meteo / MET Norway / wttr.in failover) & Location search (OSM Photon / Nominatim) broken by App Check, plus live temperature/condition/day-night/city spoofing (**spoofer default OFF in Settings**) |
| **Now Playing Music spoofer** | Captions | ON | **Toggleable (`Live`)** | Auto-detects live playing music from YouTube Music, ReVanced YT Music, Spotify, SoundCloud & Apple Music with HD cover art and 30s previews, or spoofs any custom song live |
| **Unlimited captions** | Captions | ON | **Toggleable (`Restart`)** | Configurable caps (`12` lines, `1,000` multiline chars, `240` single-line chars) + uncapped History caption display |
| **High-quality media & JPEG uploads** | Camera & Media | ON | **Toggleable (`Restart`)** | Universal crisp JPEG uploads (`92%`, `1440 px` default up to `2160 px`; disables WebP down-conversion), 1080p extended camera video with adaptive Media3 bitrate, and full-res History |
| **Camera capture stability & speed** | Camera & Media | ON | **Toggleable (`Live` / `Restart` / `Patch-time`)** | Fast Android 14+ preview shutter, speed-first CameraX ZSL fallback + live JPEG quality (`60–100%`), double-shutter guard, off-main-thread `CameraConfig` render, and `1440×1920` fallback resolution cap |
| **Camera viewfinder & orientation** | Camera & Media | ON | **Toggleable (`Restart`)** | Optional rear-lens default & horizontal selfie unmirroring (both **default OFF in Settings**), automatic sideways camera orientation rotation, and forced live Camera Roll home thumbnail preview |
| **Video upload & export toolkit** | Camera & Media | ON | **Toggleable (`Live` passthrough & speed/mute / `Patch-time` gallery upload)** | Gallery video uploads with configurable MiB cap & preserved audio (requires **Locket Gold & cosmetics**), lossless square video passthrough (`<= 10 MB`), and live Media3 `0.5×–2.0×` speed & audio mute export |
| **Video autoplay & data saver** | Camera & Media | ON | **Toggleable (`Restart`)** | Unmuted full-screen playback with silent-aware bottom-right frosted mute toggle (`right: 16, bottom: 16`) & bottom-left frosted paused play badge (`left: 16, bottom: 16`) in matched translucent dark style, History audio-bleed fix, autoplay (`Always` / `Wi-Fi only` / `Tap to play`), cellular prefetch gate, and tap-to-play/pause |
| **Moment saving, sharing & watermarks** | Camera & Media | ON | **Toggleable (`Restart` save/share / `Live` watermarks & bulk save)** | Unlocks Save & Share on restricted moments (clean `.mp4` video exports, no TikTok Rewind watermarks), strips share watermarks live, and adds batch History saving + VIP friends incoming auto-save to `DCIM/Locket/VIP` |
| **Auto-save sent moments** | Camera & Media | ON | **Toggleable (`Live`)** | Automatically saves a clean copy of sent photos and/or videos to `DCIM/Locket` without saving retakes or avatars (**default OFF in Settings**) |
| **Moment drafts** | Camera & Media | ON | **Toggleable (`Restart`)** | Post-capture **`DRAFT`** pill button to save photos & videos locally with caption (outside `cache/`), non-captured preview badge, **Saved Drafts** sheet, and live-badged viewfinder drawer shortcut |
| **Composer recipients & send guard** | Camera & Media | ON | **Toggleable (`Live`, default OFF)** | Remembers last-used recipients or auto-applies a saved named friend/group preset after capture, plus an optional 2-tap Send confirmation guard (`All sends` / `Everyone only` — both switches **default OFF in Settings**) |
| **Share to Locket** | Camera & Media | ON | **Toggleable (`Live`)** | Registers Locket in Android's system Share sheet (`ACTION_SEND`) so photos & videos from Gallery, Chrome, or other apps stage straight into Locket's post-capture composer (**default ON in Settings**) |
| **No-Crop photos & videos** | Camera & Media | ON | **Toggleable (`Live`)** | Fits portrait/landscape gallery photos & uploaded videos uncropped inside a `1:1` Gaussian-blurred, Polaroid, or Cinema Matte frame (**default OFF in Settings**) |
| **Camera grid overlay** | Camera & Media | ON | **Toggleable (`Live`)** | Non-captured Rule of Thirds / 4×4 / Golden / Crosshair viewfinder guide + quick toggle button (**lines default OFF in Settings**) |
| **Extended zoom tap stops** | Camera & Media | ON | **Toggleable (`Restart`)** | Customizable zoom pill stop cycle (`0.5×–10×`) clamped to lens hardware range + always-show zoom button option |
| **Volume zoom & self-timer** | Camera & Media | ON | **Toggleable (`Live`)** | Configurable camera volume rocker (**Stock shutter** default, zoom stops, smooth `±0.5×`, or system volume) + live `1–60 s` capture self-timer countdown HUD |
| **Pro exposure (EV) & focus ring** | Camera & Media | ON | **Toggleable (`Live`)** | Hardware EV exposure (`-2.0..+2.0 EV`), viewfinder EV button, animated golden Tap-to-Focus reticle, and VisionCamera 5 optical pro controls (**default OFF in Settings**) |
| **Selfie screen-flash boost** | Camera & Media | ON | **Toggleable (`Live` brightness / `Restart` tone & delay)** | 100% display brightness boost during front-camera flash (with guaranteed restore) and customizable softbox color tone |
| **Always-on flash (hold icon)** | Camera & Media | ON | **Toggleable (`Restart`)** | Hold flash icon on back camera for continuous LED torch or front camera for continuous 100% screen fill-light, with configurable hold delay and optional auto-off after capture |
| **Force-silent shutter** | Camera & Media | ON | **Toggleable (`Live`)** | Suppresses camera shutter clicks even under `shutterSound="on"` Remote Config overrides or JP/KR regional defaults |
| **Microphone toggle** | Camera & Media | ON | **Toggleable (`Live`)** | Live mic mute/unmute toggle in the viewfinder drawer & Settings with safe `RECORD_AUDIO` permission handling |
| **Unlock QR code & scanner** | Camera & Media | ON | **Toggleable (`Restart`)** | Unlocks the 3D gyroscope QR profile card and in-app camera QR friend scanner |
| **Ghost mode** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Independent switches for Locket moment views (manual eye icon), 1-on-1 DM & Group Chat read receipts (manual eye icon), and reacting without marking viewed (**default OFF in Settings**) |
| **Friend muting (feed & notifications)** | Feed & Privacy | ON | **Toggleable (`Restart` feed / `Live` notifications)** | Hides chosen friends' moments from History & Catch Up locally without unadding, and silences their push notifications live with optional 1-on-1 DM allowlist |
| **History feed, timestamps & reactions** | Feed & Privacy | ON | **Toggleable (`Live` / `Restart` / `Patch-time` reactions)** | Fixes History reactions (`from_memory: true`) + keeps emoji rain animations, unlocks Monthly Rewind 24/7, adds compact exact timestamps (default OFF), unlocks the Catch Up swipe deck (default OFF), and adds live **Double-Tap to Quick-React** with customizable emoji (**default OFF in Settings**) |
| **History search, filters & bookmarks** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Adds live History keyword, media type, date range & bookmarked-only filters across vertical History & 3-column Grid, **Bookmarks Vault** saving full captions & multi-overlays with caption-pill photo export & offline cached photo/video backups, native **Bookmarks feed mode** with live expired/offline snapshot merge & translucent **Bookmarks / Search** mode indicators, toggleable translucent **Quick-Action Pill** (History moments: unified **Bookmark** ribbon — tap to save/fill, hold for Bookmarks Feed, **Search**, **Confirm VIP**, fades on pinch-zoom; Camera viewfinder: **Bookmark** & **Search**; auto-hidden in cover mode), and sorted **Custom** category (`Bookmark`/`Saved`, `Bookmarks` vault, `Search`) in History Share & overflow menus (both switches **default ON in Settings**) |
| **History speed & cache boost** | Feed & Privacy | ON | **Toggleable (`Restart`)** | 128/24 parallel OkHttp CDN downloads, 768 MiB Glide disk cache, 5000-moment / 90-day History archive, deeper offline journal cache, and zero-stall App Check fast-fail |
| **Custom quick reactions** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Customizes the Moment quick-reaction emoji bar (`"❤️ 🔥 😂 😭 💀"` default, pinned order; **default OFF in Settings**) |
| **Unsend & delete** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Unlocks Group Chat unsend, removes the 24h DM unsend limit, enables deleting any History moment, plus optional `skipConfirmation` |
| **Anti-unsend & keep deleted Lockets** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Independent switches to preserve retracted DM & Group Chat messages (`Full vault` / `Live unsends` / `Session RAM`, retention TTL, `[unsent]` badge) and kept deleted History Lockets with `Deleted` badge |
| **App & chat biometric lock** | Feed & Privacy | ON | **Toggleable (`Live`)** | Locks Locket launch/resume and/or Chat behind fingerprint, face, or device PIN with a `#171717` + `FLAG_SECURE` recents shield (**default OFF in Settings**) |
| **Notification privacy shield** | Feed & Privacy | ON | **Toggleable (`Live`)** | Masks sender names, DM text, captions, and thumbnails on incoming push notifications (`Lockscreen only` / `Always Stealth`; **default OFF in Settings**) |
| **Privacy EXIF & GPS scrubber** | Feed & Privacy | ON | **Toggleable (`Live`)** | Losslessly strips GPS coordinates, serial numbers & private EXIF metadata from JPEG uploads (optional camera make/model strip) |
| **Screenshot & recording privacy** | Feed & Privacy | ON | **Toggleable (`Live`)** | Blocks Android 14+ `ScreenCaptureCallback`, clears `FLAG_SECURE`, and disables Sentry UI bitmap capture |
| **Chat conversation export** | Feed & Privacy | ON | **Toggleable (`Live`)** | Exports 1-on-1 DM threads (incl. kept unsent vault) and Group Chat histories to `.txt` or `.json` (launcher under **Tools**) |
| **Full-res avatar viewer & save** | Feed & Privacy | ON | **Toggleable (`Live`)** | Long-press any profile avatar to preview in full resolution and save to `Pictures/Locket` |
| **Account export & copy link** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet |
| **Bypass Play Integrity for username search** | Feed & Privacy | ON | **Toggleable (`Live`)** | Fixes `@username` friend search on non-root patched APKs without Play Integrity via `locket.cam` & `fetchUserV2` |
| **Show usernames in friend lists** | Feed & Privacy | ON | **Patch-time only** | Always displays each account's `@username` under their display name in friend search results and suggestions |
| **Unlock Groups, Rollcall & Birthday** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Unlocks Groups Chat & creation (configurable member cap) with rich group notifications, Rollcall & Rollcall Notifications V2, Privacy Choices, raised client friend cap, and Birthday frames/profile menu |
| **Remove ads** | Feed & Privacy | ON | **Toggleable (`Restart`)** | Disables History feed ads, ad reporting, client-side ad eligibility gates, and Nimbus SDK startup |
| **Bypass forced updates** | Feed & Privacy | ON | **Toggleable (`Live`)** | Prevents forced update dialogs, Google Play in-app update flows, and review prompts |
| **Disable tracking and analytics** | Feed & Privacy | ON | **Toggleable (`Live`)** | Live-toggles native SDK dispatchers including AppsFlyer, Amplitude, Sentry, and Firebase Analytics/Crashlytics/Sessions |
| **Widget refresh control** | Widgets & System | ON | **Toggleable (`Live`)** | Custom widget polling interval (`0` = Manual, `1–14m` AlarmManager, `15–720m` WorkManager) with live rescheduling + live **Stealth widget open** |
| **Minimalist home-screen widget** | Widgets & System | ON | **Toggleable (`Live`)** | Selectively hides widget captions, sender avatar, unread/streak badges, or frame + 1-tap **Widget Privacy Blur** & Quick Settings `Locket Blur` tile (**default OFF in Settings**) |
| **Quick Settings tile & launcher shortcuts** | Widgets & System | ON | **Toggleable (`Live`)** | Registers non-root Quick Settings `Locket Snap` tile and 4 app-icon long-press shortcuts (Quick Camera, History, Chat, Akira Patches Settings) |
| **Remote Config explorer** | Widgets & System | ON | **Toggleable (`Live`)** | In-app Firebase Remote Config browser & typed override editor under **Diagnostics** |
| **Streak & nudge silencer** | Widgets & System | ON | **Toggleable (`Live`)** | Unlocks Notifications settings sheet, silences daily streak reminders & weekly Rollcall prompts live, and optionally hides streak UI counters |
| **Always show email sign-in** | Widgets & System | ON | **Toggleable (`Restart`)** | Keeps email sign-in and sign-up visible even when Remote Config switches login to phone-only |
| **Bypass remaining reCAPTCHA gates** | Widgets & System | ON | **Toggleable (`Restart`)** | Disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup |
| **Disable Play Store auto-updates** | Widgets & System | OFF | **Patch-time opt-in** | Sets manifest `versionCode` to `Int.MAX_VALUE` so Play Store never overwrites patched Locket while returning the genuine `versionCode` inside the app |

## 📚 Documentation

Technical notes, Hermes HBC v96 / DEX patching layout, defaults, and client/server scope live in [`docs/`](docs/):

- [Settings menu](docs/settings-menu.md) — Locket-styled English **Akira Patches** bottom sheet inside Support settings with live search bar, grouped **Tools** card at the top, expandable **Viewfinder icons** & **Quick-action pill** toggles, 5 aligned feature sections, and JSON backup/restore (`default: true`)
- [Unlock Gold & Hermes HBC v96 patching](docs/unlock-gold.md) — part of **Locket Gold & cosmetics**; client-side Gold subscription override, customization preservation & seasonal icon (`default: true`)
- [Locket Gold ring & badge](docs/locket-gold-ring.md) — part of **Locket Gold & cosmetics**; client-side `#FFB800` Gold avatar ring and self-only Gold heart badge (`default: true`, badge switch OFF by default)
- [Gold colour](docs/gold-color.md) — part of **Locket Gold & cosmetics**; swaps Locket Gold's `#FFD871` accent/badge/profile colour across 8 built-in palette options (stock `#FFD871` is a no-op, Patch-time option)
- [Custom font](docs/custom-font.md) — icon-safe Android system font override for Locket UI text (`default: true`, toggle OFF by default in Settings, Restart)
- [Frosted background blur](docs/background-blur.md) — part of **Display, blur & haptics**; enables frosted glass blur across Android navigation and sheets (`default: true`)
- [Disable haptic feedback](docs/disable-haptics.md) — part of **Display, blur & haptics**; disables vibration feedback across camera and UI (`default: true`, toggle OFF by default in Settings)
- [Default start tab](docs/default-start-tab.md) — choose Camera, History, or Chat on a plain launcher cold start (`default: true`)
- [High refresh rate & fast gallery](docs/high-refresh-rate.md) — part of **Display, blur & haptics**; locks Locket's display window to your screen's highest supported refresh rate (`max`, `120`, `90`, or `system`) and enables FlashList gallery scrolling (`default: true`, Live / Restart for FlashList)
- [AMOLED black & custom backdrop theme](docs/amoled-backdrop-theme.md) — live Pure AMOLED Black (`#000000`) & 6 curated dark backdrop palettes (`default: true`, toggle OFF by default in Settings, Live)
- [Cover screen & Z Flip layout](docs/cover-screen-mode.md) — adapts Home camera, Post-Capture, and History for Galaxy Z Flip / Motorola Razr cover screens with Split Studio & Compact Vertical layouts, nav bar modes, and live fold/unfold reactivity (`default: true`, Restart)
- [High-quality media](docs/high-quality-media.md) — part of **High-quality media & JPEG uploads**; configurable upload resolution & quality, 1080p extended camera video with adaptive Media3 bitrate, and full-res History (`default: true`)
- [Unlock all caption overlays](docs/unlock-overlays.md) — part of **Caption overlays, polls & copy**; Music, Weather, Location, Review, Streak & 24/7 decorative overlays plus custom gradient caption presets (`⭐ Custom`) and in-app Captions picker shortcut (`default: true`, Restart)
- [Keep holiday captions](docs/keep-holiday-captions.md) — part of **Caption overlays, polls & copy**; keeps seasonal/dated Remote Config captions available year-round (`default: true`, Restart)
- [Music caption](docs/music-caption.md) — part of **Caption overlays, polls & copy**; restores the iOS-gated Now Playing music caption card on Android (`default: true`, Restart)
- [Fix Weather & Location overlays](docs/fix-weather-location-overlays.md) — part of **Fix & spoof Weather & Location overlays**; restores live Weather (MET Norway / wttr.in / Open-Meteo) and Location search (Photon / Nominatim) overlays on re-signed APKs (`default: true`, Live)
- [Weather & location overlay spoofer](docs/weather-location-spoofer.md) — part of **Fix & spoof Weather & Location overlays**; spoof custom temperature, weather condition icons, day/night state, and custom city names live from Settings or the in-app Captions picker (`default: true`, toggle OFF by default in Settings, Live)
- [Pro exposure (EV) & focus ring](docs/camera-exposure-focus.md) — live hardware EV exposure compensation (`-2.0..+2.0 EV`), viewfinder EV button, and golden Tap-to-Focus reticle (`default: true`, toggle OFF by default in Settings, Live)
- [No-Crop photos & videos](docs/no-crop-gallery-fit.md) — fits full portrait/landscape gallery photos uncropped inside a `1:1` Gaussian-blurred backdrop or Polaroid / Cinema Matte frame, and fits portrait/landscape videos uncropped inside a `1:1` square via Media3 (`default: true`, toggle OFF by default in Settings, Live)
- [Cap camera photo resolution](docs/cap-camera-photo-resolution.md) — part of **Camera capture stability & speed**; caps VisionCamera's default photo output fallback at `1440×1920` (`FHD_4_3`) for ~4× faster capture (`default: true`, Patch-time only)
- [Faster photo fallback](docs/faster-photo-fallback.md) — part of **Camera capture stability & speed**; speed-first CameraX ZSL capture fallback + live JPEG quality control (`60–100%`) (`default: true`, Live)
- [Force crisp JPEG uploads](docs/force-jpeg-uploads.md) — part of **High-quality media & JPEG uploads**; disables Android WebP down-conversion to upload universal JPEG images (`default: true`, Restart)
- [Camera orientation rotation](docs/camera-orientation-rotation.md) — part of **Camera viewfinder & orientation**; unlocks automatic camera control rotation and sideways orientation handling (`default: true`, Restart)
- [Force camera roll home preview](docs/camera-roll-home-preview.md) — part of **Camera viewfinder & orientation**; forces the live latest-photo Camera Roll thumbnail preview on the home screen even if Remote Config disables it (`default: true`, Restart)
- [Auto-save sent moments](docs/auto-save-sent-moments.md) — automatically saves sent photo and/or video Moments to `DCIM/Locket` without saving discarded retakes or avatars (`default: true`, toggle OFF by default in Settings, Live)
- [Moment drafts](docs/moment-drafts.md) — post-capture `DRAFT` button, persistent local draft store (safe from cache clears), non-captured preview `DRAFT` badge, Saved Drafts sheet, and live-badged viewfinder drawer shortcut (`default: true`, Restart)
- [Unlock QR code & scanner](docs/unlock-qr-code.md) — 3D gyroscope QR profile card & live camera QR friend scanner (`default: true`)
- [Lossless square video passthrough](docs/video-passthrough.md) — part of **Video upload & export toolkit**; stream-copies matching square videos (`<= 10.0 MB`, preserving audio) without Media3 re-encoding (`default: true`, Live)
- [Smooth camera UI render](docs/smooth-camera-render.md) — part of **Camera capture stability & speed**; moves `CameraConfig.setCaptureOverrides` off the synchronous JS render thread (`default: true`)
- [Prevent double shutter firing](docs/prevent-double-shutter.md) — part of **Camera capture stability & speed**; filters `takeSnapshot` fallback so errors never fire the shutter twice (`default: true`)
- [Camera grid overlay](docs/camera-grid-overlay.md) — live non-captured ViewOverlay composition grid + bottom-right viewfinder quick toggle button (`default: true`, lines OFF by default in Settings, Live)
- [Extended zoom tap stops](docs/zoom-tap-stops.md) — customizable zoom pill stop cycle (`0.5× · 1× · 3×`, `0.5× · 1× · 2× · 3×`, or custom lists) with DEX lens range clamp (`default: true`)
- [Volume zoom & self-timer](docs/volume-zoom-and-timer.md) — live camera volume rocker (`stock shutter` default, or `zoom stops` / `smooth ±0.5×` / `system volume`) and customizable `1–60 s` photo & video camera self-timer countdown HUD (`default: true`, Live)
- [Force-silent shutter](docs/force-silent-shutter.md) — live callback-safe shutter click silencer overriding `shutterSound="on"` and JP/KR defaults (`default: true`, Live)
- [Selfie screen-flash boost](docs/selfie-screen-flash.md) — live 100% display brightness boost with guaranteed restore + customizable softbox tint (`default: true`, Live)
- [Always-on flash (hold icon)](docs/always-on-torch.md) — hold the camera flash icon to latch continuous rear LED torch on the back camera or continuous 100% screen brightness boost on the front camera (`default: true`, Restart)
- [Microphone toggle](docs/microphone-toggle.md) — enables microphone audio on camera video recordings with a toggleable live viewfinder drawer mic button and permission-safe `RECORD_AUDIO` checks (`default: true`, Live)
- [Video autoplay & data saver](docs/video-playback-control.md) — unmuted full-screen video playback (History, Catch Up, Rewind) with silent-aware bottom-right frosted mute toggle & optional start-muted, HistoryCell audio-bleed fix, autoplay (`Always` / `Wi-Fi only` / `Tap to play`), cellular prefetch gate, tap-to-play/pause, and bottom-left frosted paused play indicator badge (`default: true`, Restart)
- [Save & share any moment](docs/save-moments.md) — part of **Moment saving, sharing & watermarks**; unlocks Save & Share on restricted/celebrity moments, exports clean `.mp4` video Moments instead of watermarked photos, and strips Monthly Rewind TikTok watermarks (`default: true`)
- [Bulk save moments](docs/bulk-save-moments.md) — part of **Moment saving, sharing & watermarks**; batch full-resolution photo & video downloader to `DCIM/Locket` with scope filters, original timestamps, duplicate tracking, and optional VIP friends incoming auto-save to `DCIM/Locket/VIP` (`default: true`, Live)
- [Unlimited captions](docs/unlimited-captions.md) — configurable multi-line & single-line caption limits + uncapped History caption display (`default: true`)
- [Unmirror front camera](docs/unmirror-selfie.md) — part of **Camera viewfinder & orientation**; horizontal front-camera selfie unmirroring on preview & upload (`default: true`, toggle OFF by default in Settings)
- [Unlock Catch Up deck](docs/unlock-catch-up.md) — part of **History feed, timestamps & reactions**; swipeable missed-moments Catch Up deck & Settings preview row (`default: true`, toggle OFF by default in Settings)
- [Monthly Rewind 24/7](docs/monthly-rewind-247.md) — part of **History feed, timestamps & reactions**; unlocks Monthly Rewind video recaps & Journal banner every day of the month (`default: true`, Restart)
- [Show usernames in friend lists](docs/username-in-friend-lists.md) — always displays `@username` under display names in friend search results and suggestions (`default: true`, Patch-time only)
- [Custom quick reactions](docs/custom-quick-reactions.md) — custom Moment quick-reaction emoji bar & pinned order (`default: true`, toggle OFF by default in Settings)
- [Faster camera shutter](docs/faster-camera-shutter.md) — part of **Camera capture stability & speed**; restores fast `takeSnapshot` capture on Android 14+ and bypasses remote `takePhoto` overrides (`default: true`)
- [Remove share watermarks](docs/remove-share-watermarks.md) — part of **Moment saving, sharing & watermarks**; strips share overlays while keeping scaling and saving (`default: true`)
- [Upload videos from camera roll](docs/video-upload.md) — part of **Video upload & export toolkit**; gallery video picker, 512 MiB limit, preserved audio, and audio-aware Media3 transcode routing (`default: true`)
- [Default back camera](docs/default-back-camera.md) — part of **Camera viewfinder & orientation**; runtime-toggleable rear-lens camera default (`default: true`, toggle OFF by default in Settings)
- [Ghost mode](docs/ghost-mode.md) — unified Ghost Mode with independent toggles for Locket moments, 1-on-1 DM & Group Chat read receipts, and reacting without marking viewed (`default: true`, toggle OFF by default in Settings)
- [Local friend feed mute](docs/local-friend-mute.md) — part of **Friend muting (feed & notifications)**; hides chosen friends' moments from History and Catch Up locally without unadding or notifying them (`default: true`, Restart)
- [Per-friend notification mute](docs/friend-notif-mute.md) — part of **Friend muting (feed & notifications)**; live per-friend FCM push notification silencer across moments, groups, and Rollcalls with optional 1-on-1 DM allowlist (`default: true`, Live)
- [Notification privacy shield](docs/notification-privacy-shield.md) — live push notification masking (`Lockscreen only` / `Always Stealth`) with customizable neutral placeholder text (`default: true`, toggle OFF by default in Settings, Live)
- [Hide Locket in Recents](docs/recents-privacy-shield.md) — built-in `Live` switch in **Settings menu**; Recent Apps switcher blanking without breaking Android 13+ in-app screenshots (`default: true`, toggle OFF by default in Settings, Live)
- [Chat conversation export](docs/chat-export.md) — exports 1-on-1 DMs (loaded + kept unsent vault) and full Group Chat SQLite histories to `.txt` or `.json` (`default: true`, Live)
- [Unsend & delete](docs/unsend-delete.md) — Group Chat message unsend, >24h DM unsend, unmerged moment delete & optional 1-tap skip-confirm (`default: true`)
- [Anti-unsend & keep deleted Lockets](docs/anti-unsend.md) — preserves remotely unsent DM & Group Chat messages and deleted History Locket moments (with a persistent top-left `Deleted` badge, leaving your own deletes unaffected), plus restart-persistent 1-on-1 vault modes, auto-delete interval, and optional `[unsent]` badge (`default: true`)
- [Long-press copy captions](docs/copy-text.md) — part of **Caption overlays, polls & copy**; live long-press copy on moment captions + Group Chat moment caption copy (`default: true`, Live)
- [Full-res avatar viewer & save](docs/full-res-avatar-save.md) — live long-press full-resolution avatar modal with gallery save & URL copy (`default: true`, Live)
- [Screenshot & recording privacy](docs/screenshot-privacy.md) — blocks Android 14+ screenshot callbacks, strips `FLAG_SECURE`, and disables Sentry UI capture (`default: true`, Live)
- [Account export & copy link](docs/account-export-link.md) — Account Data Export workflow & 1-tap Copy Profile Link (`default: true`)
- [Remove ads](docs/remove-ads.md) — history feed ads, reporting, ad eligibility gates, and Nimbus SDK startup (`default: true`)
- [Hide UI clutter & prompts](docs/hide-ui-clutter.md) — consolidates Gold upsell/referral hiding, Rollcall banner hiding, and History friend-suggestion removal into one patch with independent Settings switches (`default: true`, Restart)
- [Hide upgrade and invite prompts](docs/hide-upgrade-prompts.md) — part of **Hide UI clutter & prompts**; Gold banners, discovery popups, settings upsells, and referrals (`default: true`)
- [Hide Rollcall banners](docs/hide-rollcall-banners.md) — part of **Hide UI clutter & prompts**; hides Rollcall promotional banners on Home and Profile while keeping friends' posts (`default: true`, toggle OFF by default in Settings, Restart)
- [Hide History friend suggestions](docs/hide-history-friend-card.md) — part of **Hide UI clutter & prompts**; removes injected friend-suggestion cards from History and dismisses QR/username tips (`default: true`, toggle OFF by default in Settings, Restart)
- [Bypass forced updates](docs/bypass-forced-updates.md) — force-update dialogs, Play in-app updates, and review prompts (`default: true`)
- [Disable tracking and analytics](docs/disable-tracking.md) — AppsFlyer, Amplitude, Sentry, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry (`default: true`)
- [Fix reactions in History](docs/fix-history-reactions.md) — part of **History feed, timestamps & reactions**; sends `from_memory: true` so History reactions register on the server (`default: true`)
- [Exact timestamps](docs/exact-timestamps.md) — part of **History feed, timestamps & reactions**; compact exact clock times & dates across History, Catch Up, and chat (`default: true`, toggle OFF by default in Settings)
- [History speed & cache boost](docs/history-speed-boost.md) — 128/24 parallel OkHttp CDN downloads, 768 MiB Glide disk cache, 5,000-moment / 90-day History archive, deeper offline journal cache, and zero-stall App Check fast-fail (`default: true`, Restart)
- [History search, filters & bookmarks](docs/history-search-bookmarks.md) — live History search & filters (vertical + 3-column Grid), Bookmarks Vault (captions, multi-overlays & offline media), native Bookmarks feed mode, unified 3-icon Quick-Action Pill (History & Viewfinder), and Share/overflow Custom category (`default: true`, Restart)
- [Unlock Groups, Rollcall & Birthday](docs/unlock-groups-rollcall.md) — Groups Chat & creation (configurable member cap), Rollcall & Rollcall Notifications V2, Privacy Choices, raised client friend cap, and Birthday frames/profile menu (`default: true`, Restart)
- [App & chat biometric lock](docs/app-chat-lock.md) — live biometric/PIN lock for app resume and/or Chat with `#171717` + `FLAG_SECURE` recents shield (`default: true`, toggle OFF by default in Settings, Live)
- [Remote Config explorer](docs/remote-config-explorer.md) — in-app Firebase Remote Config browser & typed override editor (`default: true`, Live)
- [Widget refresh control](docs/widget-control.md) — live customizable widget polling interval, manual-only mode, and live stealth widget open (`default: true`, Live)
- [Minimalist home-screen widget](docs/clean-minimal-widget.md) — selectively hides widget captions, sender avatar, unread/streak badges, or decorative frames live (`default: true`, toggle OFF by default in Settings, Live)
- [Bypass remaining reCAPTCHA gates](docs/bypass-recaptcha-gates.md) — disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup (`default: true`, Restart)
- [Keep screen awake](docs/keep-screen-awake.md) — built-in `Live` switch in **Settings menu**; keeps the screen awake while Locket is in the foreground (`default: true`, toggle OFF by default in Settings, Live)
- [Streak & nudge silencer](docs/streak-nudge-silencer.md) — unlocks Locket's Notifications sheet, silences daily streak reminders & Rollcall prompts live, and optionally hides streak UI counters (`default: true`, Live)

## 🛠️ Building locally

- `./gradlew :patches:buildAndroid` → outputs the patch bundle under `patches/build/libs/patches-*.mpp`
- `./gradlew :patches:test :patches:checkAndroidApi` → runs JVM unit tests and Android API compatibility checks
- Patch your APK/APKM with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager using that `.mpp` bundle.
- Requires JDK 17+ and GitHub Packages `read:packages` credentials (`gpr.user`/`gpr.key` or `GITHUB_ACTOR`/`GITHUB_TOKEN`) to resolve `app.morphe:*` dependencies.

## 📜 License

[GNU General Public License v3.0](LICENSE).

## 🙏 Credits

- **Author:** [RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches) · Discord: `_4k1ra1310`
- Built with [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template), [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher), and [MorpheApp/morphe-patches-library](https://github.com/MorpheApp/morphe-patches-library) (GPLv3).
- **Community attributions (GPL-3.0):**
  - [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) — `DisableTrackingPatch` Master Pause cold-start NPE fix, `AppChatLock` biometric action gates & hardening, viewfinder drawer microphone toggle integration, Weather & Location overlay failover, reCAPTCHA gate bypasses, auto-save sent moments, notification & Recents privacy shields, minimalist widget customizer, high refresh rate (120Hz), Monthly Rewind 24/7, keep screen awake, in-app cache & storage manager, AMOLED black & custom backdrop themes, pro camera EV exposure & Tap-to-Focus reticle, VIP friends incoming auto-save, live Weather & Location overlay spoofer, crisp JPEG uploads, front-camera screen brightness boost, camera orientation rotation, camera roll home preview, Rollcall banner & History friend-suggestion hiding, FlashList fast gallery, No-Crop gallery blur fit & Polaroid frames, Media3 No-Crop video layout, Custom Captions Studio, and community patch research.
  - [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) — upstream Locket microphone toggle & `RECORD_AUDIO` permission bridge, empirical Firebase Storage `10 MiB` upload size-limit testing, friend-list `@username` visibility research, VisionCamera `FHD_4_3` photo resolution cap & speed-first ZSL fallback research, Keep deleted Lockets, Keep holiday captions, Music caption, Gold accent colour, Custom font (`79ee42de`), and community Locket patch research.
