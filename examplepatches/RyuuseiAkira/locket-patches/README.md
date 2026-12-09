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
> **Unlock Gold** and **Upload videos from camera roll** depend on `spoofSignaturePatch` (`PackageManager` signature spoofing) so Firebase Auth, Remote Config, and App Check still pass original-certificate checks on re-signed builds.
> Server-enforced entitlements, backend payment receipts, and server-side subscription checks stay controlled by Locket's servers; client-side Gold gates driven by `android_gold_subscription_override` are unlocked locally.

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.6.0](https://github.com/RyuuseiAkira/locket-patches/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**80 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 80 | `1.247.3`, `1.247.2`, `1.247.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
<!-- PATCHES_END -->

## ⚙️ In-App Settings Toggles

Open **Locket → Profile / Settings → Akira Patches** (Support section) — or long-press the Locket launcher icon → **Akira Patches** — to control installed patches without repatching. The clean English-only settings sheet features a pinned search bar and organizes everything with **Tools** right at the top (grouped into **Captions & Overlays**, **Moments & Media**, **Friends & Chats**, and **Storage & Backup** for 1-tap access to Custom caption presets, Weather & Location spoofer, **Saved drafts**, Bulk save moments, Manage VIP auto-save friends, Export chat conversations, Manage muted friends, Clear saved unsent messages, **Backup & restore settings**, and **Manage cache & storage**), followed by **Master** (`Pause all patches`, plus `Viewfinder icons` with an expandable tray to toggle **Grid**, **Self-timer**, **Microphone**, **Exposure (EV)**, and **Drafts** icons independently), 5 aligned feature sections (**Appearance**, **Captions**, **Camera & Media**, **Feed & Privacy**, and **Widgets & System**), **Diagnostics** (**Diagnostic logging**, **Export log**, **Clear saved logs**, **Copy debug info**, and **Remote Config explorer**), **Actions** (**Restart Locket**, **Reset to defaults**), and **Credits** linking directly to GitHub (`RyuuseiAkira/locket-patches`), Discord (`@_4k1ra1310`), `k4z3x0r/kazexor-patches`, and `toidicakhia/morphe-app-patches`:

| Patch | Default | In-App Settings Toggle | Notes |
|---|---|---|---|
| **Settings menu** | ON | Master **Pause all patches** (`Restart`) + live search bar + grouped **Tools** card | Locket-native English **Akira Patches** settings sheet with diacritic-insensitive live search across patches/options/tools, grouped **Tools** launcher card at the top (including JSON **Backup & restore** and **Manage cache & storage**), expandable **Viewfinder icons** toggles, and master pause |
| **Unlock Gold** | ON | **Toggleable (`Restart`)** | Also preserves custom Gold icon/frame/theme & unlocks Year of the Horse icon |
| **Locket Gold ring & badge** | ON | **Toggleable (`Restart`)** | Separate switches: **Gold avatar ring** (default ON) and self-only **Gold heart badge** (default OFF in Settings; friends stay stock) |
| **Gold colour** | OFF | **Patch-time only** | Swaps Locket Gold's yellow theme, badge & profile accent to any of 8 built-in palette colours at patch time |
| **Custom font** | ON | **Toggleable (`Restart`)** | Replaces Locket's UI text with a chosen Android system font while preserving all vector icon fonts (**default OFF in Settings**) |
| **Frosted background blur** | ON | **Toggleable (`Restart`)** | Enables frosted glass blur across 55+ Android screens |
| **Disable haptic feedback** | ON | **Toggleable (`Restart`)** | Turns off vibration feedback across camera, tabs, and buttons (**default OFF in Settings**) |
| **Default start tab** | ON | **Toggleable (`Restart`)** | Choose whether a plain launcher cold start opens Camera, History, or Chat without affecting widget taps or notifications |
| **High refresh rate & fast gallery** | ON | **Toggleable (`Live` / `Restart` for FlashList)** | Locks Locket's display window to your screen's highest refresh rate (`Max available`, `120 Hz`, `90 Hz`, or `System default`) to prevent OEM 60Hz throttling, and enables Locket's FlashList gallery grid recycler for smoother History scrolling |
| **AMOLED black & custom backdrop theme** | ON | **Toggleable (`Live`)** | Overrides Locket's dynamic feed & History backdrop colors live to Pure AMOLED Black (`#000000`) or 6 curated dark palettes with zero restart (**default OFF in Settings**) |
| **Cover screen & Z Flip layout** | ON | **Toggleable (`Restart`)** | Adapts Home camera, Post-Capture, and History for Samsung Galaxy Z Flip / Motorola Razr cover screens with Split Studio & Compact Vertical layouts, configurable navigation bar (`Auto-hide` / `Compact pill` / `Stock`), and live fold/unfold transitions |
| **High-quality media** | ON | **Toggleable (`Restart`)** | Configurable photo size (`1440 px` default, up to `2160 px`), quality (`92%` default), 1080p extended camera video with adaptive Media3 bitrate (`> 15 s`), lossless snapshot intermediate, and full-res History |
| **Unlock all caption overlays** | ON | **Toggleable (`Restart`)** | Unlocks Music, Weather, Location, Review, Streak & all time-locked overlays 24/7, appends your custom gradient caption presets (`⭐ Custom`, managed in **Tools → Custom caption presets**), and adds an **Akira Patches** `✨ Custom Captions` shortcut directly inside Locket's Captions picker |
| **Keep holiday captions** | ON | **Toggleable (`Restart`)** | Keeps seasonal & dated Remote Config caption overlays available year-round outside their date and daily hour windows |
| **Music caption** | ON | **Toggleable (`Restart`)** | Brings back the iOS-gated Now Playing music caption card in the Android caption picker |
| **Fix Weather & Location overlays** | ON | **Toggleable (`Live`)** | Restores live Weather (MET Norway / wttr.in / Open-Meteo failover) and Location search (OpenStreetMap Photon / Nominatim) overlays broken by App Check on re-signed APKs |
| **Weather & location overlay spoofer** | ON | **Toggleable (`Live`)** | Spoofs custom temperature (`-30..+50 °C`), weather condition icons, day/night state, and custom city names inside live Weather & Location overlays (**default OFF in Settings**, launchable from **Tools** or the `📍 Weather & Location` shortcut inside Locket's Captions picker) |
| **Pro exposure (EV) & focus ring** | ON | **Toggleable (`Live`)** | Live hardware EV exposure compensation (`-2.0..+2.0 EV`), viewfinder drawer EV quick-cycle button, and animated golden Tap-to-Focus reticle (**default OFF in Settings**) |
| **No-Crop photos & videos** | ON | **Toggleable (`Live`)** | Keeps full portrait/landscape gallery photos uncropped inside a `1:1` Gaussian-blurred backdrop or White/Black Polaroid / Cinema Matte frame, and fits portrait/landscape videos uncropped inside a `1:1` square via Media3 (**default OFF in Settings**) |
| **Cap camera photo resolution** | ON | **Patch-time only** | Caps VisionCamera's default photo output fallback at `1440×1920` (`FHD_4_3`) instead of 12MP+ `UHD_4_3` for ~4× faster capture and lower RAM |
| **Faster photo fallback** | ON | **Toggleable (`Live`)** | Uses speed-first CameraX ZSL capture fallback and adds a live JPEG quality control (`60–100%`) on VisionCamera's `PhotoOutputOptions` |
| **Force crisp JPEG uploads** | ON | **Toggleable (`Restart`)** | Disables Android's WebP thumbnail down-conversion so Locket uploads universal JPEG images matching iOS quality |
| **Camera orientation rotation** | ON | **Toggleable (`Restart`)** | Unlocks automatic camera control rotation and orientation handling when holding the phone sideways |
| **Force camera roll home preview** | ON | **Toggleable (`Restart`)** | Forces the live thumbnail preview of your latest Camera Roll photo on Locket's home camera screen even if Remote Config disables it |
| **Auto-save sent moments** | ON | **Toggleable (`Live`)** | Automatically saves a clean copy of sent photos and/or videos (`Photos & Videos`, `Photos only`, `Videos only`) into `DCIM/Locket` without saving retakes or avatars (**default OFF in Settings**) |
| **Moment drafts** | ON | **Toggleable (`Restart`)** | Adds a post-capture **`DRAFT`** pill button to save captured photos & videos locally with caption (stored safely outside `cache/`), marks loaded drafts with a non-captured top-left **`DRAFT`** badge on preview & in the **Saved Drafts** sheet, and adds a live-badged viewfinder drawer shortcut (plus **Tools → Saved drafts**) with configurable return-to-camera and auto-delete-on-send options |
| **Unlock QR code & scanner** | ON | **Toggleable (`Restart`)** | Unlocks the 3D gyroscope-tilting QR profile card and live in-app camera QR friend scanner |
| **Lossless square video passthrough** | ON | **Toggleable (`Live`)** | Stream-copies square videos (`<= 10.0 MB`, silent or with audio) directly without Media3 re-encoding |
| **Smooth camera UI render** | ON | **Patch-time only** | Moves `CameraConfig.setCaptureOverrides` off the synchronous JS render thread |
| **Prevent double shutter firing** | ON | **Toggleable (`Restart`)** | Only triggers slow `capturePhoto` fallback when preview truly had no frame ready |
| **Camera grid overlay** | ON | **Toggleable (`Live`)** | Draws live Rule of Thirds / 4×4 / Golden / Crosshair guide + quick bottom-right viewfinder toggle button (tap to toggle, hold to cycle style) — never appears in photos (**lines default OFF in Settings**) |
| **Extended zoom tap stops** | ON | **Toggleable (`Restart`)** | Customizable zoom pill stop cycle (presets like `0.5× · 1× · 3×`, `0.5× · 1× · 2× · 3×`, or any custom list `0.5×–10×`) clamped to lens hardware range |
| **Volume zoom & self-timer** | ON | **Toggleable (`Live`)** | Configurable camera volume rocker (**Stock shutter** default, or switch live to zoom stops / smooth `±0.5×` / system volume) plus live customizable `1–60 s` photo & video self-timer with countdown HUD |
| **Force-silent shutter** | ON | **Toggleable (`Live`)** | Suppresses camera shutter clicks even under `shutterSound="on"` Remote Config overrides or JP/KR regional defaults |
| **Selfie screen-flash boost** | ON | **Toggleable (`Live`)** | Boosts screen brightness to 100% during front-camera flash (with guaranteed restore) and customizes the softbox color tone (White / Warm / Rose / Gold) |
| **Always-on flash (hold icon)** | ON | **Toggleable (`Restart`)** | Hold the flash icon on the **back camera** to latch continuous LED torch across preview, photos, and video, or hold it on the **front (selfie) camera** to latch 100% screen brightness boost — with a 3-state gold pill indicator, configurable hold delay (`200–1000 ms`), and optional auto-off after capture |
| **Microphone toggle** | ON | **Toggleable (`Live`)** | Records camera videos with microphone audio (`VideoOutputOptions.getEnableAudio`), adds a toggleable live mic button to the viewfinder drawer (controlled under **Master → Viewfinder icons**), and safely checks/requests `RECORD_AUDIO` permission |
| **Video autoplay & data saver** | ON | **Toggleable (`Restart`)** | Unmutes full-screen video playback (History, Catch Up, Rewind) with a top-right frosted speaker toggle (auto-hidden on silent videos without audio tracks) and optional **Start videos muted**, fixes History video audio bleed onto adjacent image moments or Camera/Chat, controls autoplay (`Always`, `Wi-Fi / unmetered only`, or `Tap to play`), blocks cellular `.mp4` prefetching until tapped, adds tap-to-play/pause toggling, and displays a bottom-right badge when paused (chat replies & 3-column grid thumbnails stay muted) |
| **Save & share any moment** | ON | **Toggleable (`Restart`)** | Unlocks Save & Share on friends' or celebrity moments even when sharing is restricted, exports video Moments as clean `.mp4` files instead of watermarked photos, and removes TikTok watermarks from Monthly Rewind exports |
| **Bulk save moments** | ON | **Toggleable (`Live`)** | Batch-downloads loaded History photos & `.mp4` videos in full resolution to `DCIM/Locket` with original capture dates, friend/scope filters, duplicate skip tracking, and optional automatic **VIP friends incoming auto-save** to `DCIM/Locket/VIP` (launchers under **Tools**) |
| **Unlimited captions** | ON | **Toggleable (`Restart`)** | Configurable caps (`12` lines, `1,000` multiline chars, `240` single-line chars) + full-length History caption display |
| **Unmirror front camera** | ON | **Toggleable (`Restart`)** | Zero-lag `scaleX` preview + single-pass `ImageManipulator.flip("horizontal")` (**default OFF in Settings**) |
| **Unlock Catch Up deck** | ON | **Toggleable (`Restart`)** | Enables the swipeable Catch Up card stack for missed moments and its Settings preview row (**default OFF in Settings**) |
| **Monthly Rewind 24/7** | ON | **Toggleable (`Restart`)** | Unlocks Locket's Monthly Rewind video recap generator and Journal banner every day of the month |
| **Show usernames in friend lists** | ON | **Patch-time only** | Always displays each account's `@username` under their display name in friend search results and suggestions |
| **Custom quick reactions** | ON | **Toggleable (`Restart`)** | Customizes the Moment quick-reaction emoji bar (`"❤️ 🔥 😂 😭 💀"` default, pinned order; **default OFF in Settings**) |
| **Faster camera shutter** | ON | **Toggleable (`Restart`)** | Restores fast `takeSnapshot` on Android 14+ and bypasses remote `captureMethod: "takePhoto"` overrides |
| **Remove share watermarks** | ON | **Toggleable (`Live`)** | Takes effect immediately without restarting |
| **Upload videos from camera roll** | ON | **Patch-time only** | Baked into APK with configurable MiB size option, preserved upload audio, and audio-aware `9.2 MB` adaptive Media3 bitrate budgeting (requires Unlock Gold) |
| **Default back camera** | ON | **Toggleable (`Restart`)** | Starts main camera on the rear lens instead of the front selfie lens (**default OFF in Settings**) |
| **Ghost mode** | ON | **Toggleable (`Restart`)** | Unified Ghost Mode with independent toggles for **Locket moments** (hides viewed receipts + manual eye icon), **Chat messages** (suppresses 1-on-1 DM & Group Chat read receipts + manual eye icon), and **React without marking as viewed** (**default OFF in Settings**) |
| **Local friend feed mute** | ON | **Toggleable (`Restart`)** | Hides chosen friends' moments from History and Catch Up locally without unadding or notifying them, while keeping recipient pickers intact |
| **Per-friend notification mute** | ON | **Toggleable (`Live`)** | Silences push notifications (moments, Group Chats, reactions, and Rollcalls) from chosen friends live while optionally keeping their 1-on-1 DMs |
| **Notification privacy shield** | ON | **Toggleable (`Live`)** | Masks sender names, DM text, captions, and preview thumbnails on incoming push notifications (`Lockscreen only` or `Always Stealth` with customizable placeholder text; **default OFF in Settings**) |
| **Hide Locket in Recents** | ON | **Toggleable (`Live`)** | Blanks Locket's thumbnail in Android's Recent Apps switcher independently of biometric lock without breaking in-app screenshots on Android 13+ (**default OFF in Settings**) |
| **Chat conversation export** | ON | **Toggleable (`Live`)** | Exports 1-on-1 DM threads (loaded messages + kept unsent vault) and full Group Chat SQLite histories to formatted `.txt` or structured `.json` (launcher under **Tools**) |
| **Unsend & delete** | ON | **Toggleable (`Restart`)** | Unlocks Group Chat message unsend, removes the 24h DM unsend limit, enables deleting unmerged History moments, plus optional `skipConfirmation` |
| **Anti-unsend & keep deleted Lockets** | ON | **Toggleable (`Restart`)** | Independent switches to keep retracted DM & Group Chat messages (`Full vault` / `Live unsends` / `Session RAM`, auto-delete interval, optional `[unsent]` badge) AND keep cached History Locket moments after friends delete them with an optional persistent top-left **Deleted** badge (leaving your own deletes unaffected) |
| **Long-press copy captions** | ON | **Toggleable (`Live`)** | Long-press any moment caption to copy it live, and copy Group Chat moment captions from the chat menu |
| **Full-res avatar viewer & save** | ON | **Toggleable (`Live`)** | Long-press any profile avatar to preview in full resolution and save to `Pictures/Locket` |
| **Screenshot & recording privacy** | ON | **Toggleable (`Live`)** | Blocks Android 14+ `ScreenCaptureCallback`, clears `FLAG_SECURE`, and disables Sentry UI bitmap capture |
| **Account export & copy link** | ON | **Toggleable (`Restart`)** | Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet |
| **Remove ads** | ON | **Toggleable (`Restart`)** | Toggles History feed ads, ad reporting, eligibility gates, and Nimbus SDK init |
| **Hide upgrade and invite prompts** | ON | **Toggleable (`Restart`)** | Toggles Gold subscribe buttons, discovery popups, upsells, and referral prompts |
| **Hide Rollcall banners** | ON | **Toggleable (`Restart`)** | Hides intrusive Rollcall promotional banners on Home and Profile without breaking friends' Rollcall posts (**default OFF in Settings**) |
| **Hide History friend suggestions** | ON | **Toggleable (`Restart`)** | Removes injected friend-suggestion cards from the History feed and dismisses nagging QR & username discovery tooltips (**default OFF in Settings**) |
| **Bypass forced updates** | ON | **Toggleable (`Live`)** | Live-toggles native Play in-app update flow |
| **Disable tracking and analytics** | ON | **Toggleable (`Live`)** | Live-toggles native SDK dispatchers including Firebase Crashlytics & Sessions (manifest startup flags stay disabled) |
| **Fix reactions in History** | ON | **Patch-time only** | Always-on server bugfix (`from_memory: true`, shown as status indicator) |
| **Exact timestamps** | ON | **Toggleable (`Restart`)** | Compact exact clock times & dates (`14:32` / `Mon 14:32` / `Dec 4` / `Dec 4, 2025`), 12h/24h, plus optional always-on chat timestamps (**default OFF in Settings**) |
| **App & chat biometric lock** | ON | **Toggleable (`Live`)** | Locks Locket launch/resume and/or Chat behind fingerprint, face, or device PIN with a `#171717` + `FLAG_SECURE` recents shield (**default OFF in Settings**) |
| **Remote Config explorer** | ON | **Toggleable (`Live`)** | In-app Firebase Remote Config browser & typed override editor under **Diagnostics** (toggleable under **Widgets & System**; live for native, restart for JS) |
| **Widget refresh control** | ON | **Toggleable (`Live`)** | Custom widget polling interval (`0` = Manual, `1–14m` AlarmManager, `15–720m` WorkManager) with live rescheduling + live **Stealth widget open** |
| **Minimalist home-screen widget** | ON | **Toggleable (`Live`)** | Selectively hides widget caption overlays, sender avatar, unread/streak badges, or decorative frames with instant widget refresh (**default OFF in Settings**) |
| **Bypass remaining reCAPTCHA gates** | ON | **Toggleable (`Restart`)** | Disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup on re-signed APKs |
| **Keep screen awake** | ON | **Toggleable (`Live`)** | Prevents the screen from dimming or sleeping while Locket is open for framing shots, self-timers, or reading History (**default OFF in Settings**) |
| **Streak & nudge silencer** | ON | **Toggleable (`Live`)** | Unlocks Locket's built-in Notifications settings sheet, silences daily streak reminders & weekly Rollcall prompts live (keeps friends' posts), and optionally hides streak UI counters |

## 📚 Documentation

Technical notes, Hermes HBC v96 / DEX patching layout, defaults, and client/server scope live in [`docs/`](docs/):

- [Settings menu](docs/settings-menu.md) — Locket-styled English **Akira Patches** bottom sheet inside Support settings with live search bar, grouped **Tools** card at the top, expandable **Viewfinder icons** toggles, 5 aligned feature sections, and JSON backup/restore (`default: true`)
- [Unlock Gold & Hermes HBC v96 patching](docs/unlock-gold.md) — client-side Gold subscription override, customization preservation & seasonal icon (`default: true`)
- [Locket Gold ring & badge](docs/locket-gold-ring.md) — client-side `#FFB800` Gold avatar ring and self-only Gold heart badge (`default: true`, badge switch OFF by default)
- [Gold colour](docs/gold-color.md) — swaps Locket Gold's `#FFD871` accent/badge/profile colour across 8 built-in palette options (`default: false`, Patch-time)
- [Custom font](docs/custom-font.md) — icon-safe Android system font override for Locket UI text (`default: true`, toggle OFF by default in Settings, Restart)
- [Frosted background blur](docs/background-blur.md) — enables frosted glass blur across Android navigation and sheets (`default: true`)
- [Disable haptic feedback](docs/disable-haptics.md) — disables vibration feedback across camera and UI (`default: true`, toggle OFF by default in Settings)
- [Default start tab](docs/default-start-tab.md) — choose Camera, History, or Chat on a plain launcher cold start (`default: true`)
- [High refresh rate & fast gallery](docs/high-refresh-rate.md) — locks Locket's display window to your screen's highest supported refresh rate (`max`, `120`, `90`, or `system`) and enables FlashList gallery scrolling (`default: true`, Live / Restart for FlashList)
- [AMOLED black & custom backdrop theme](docs/amoled-backdrop-theme.md) — live Pure AMOLED Black (`#000000`) & 6 curated dark backdrop palettes (`default: true`, toggle OFF by default in Settings, Live)
- [Cover screen & Z Flip layout](docs/cover-screen-mode.md) — adapts Home camera, Post-Capture, and History for Galaxy Z Flip / Motorola Razr cover screens with Split Studio & Compact Vertical layouts, nav bar modes, and live fold/unfold reactivity (`default: true`, Restart)
- [High-quality media](docs/high-quality-media.md) — configurable upload resolution & quality, 1080p extended camera video with adaptive Media3 bitrate, and full-res History (`default: true`)
- [Unlock all caption overlays](docs/unlock-overlays.md) — Music, Weather, Location, Review, Streak & 24/7 decorative overlays plus custom gradient caption presets (`⭐ Custom`) and in-app Captions picker shortcut (`default: true`, Restart)
- [Keep holiday captions](docs/keep-holiday-captions.md) — keeps seasonal/dated Remote Config captions available year-round (`default: true`, Restart)
- [Music caption](docs/music-caption.md) — restores the iOS-gated Now Playing music caption card on Android (`default: true`, Restart)
- [Fix Weather & Location overlays](docs/fix-weather-location-overlays.md) — restores live Weather (MET Norway / wttr.in / Open-Meteo) and Location search (Photon / Nominatim) overlays on re-signed APKs (`default: true`, Live)
- [Weather & location overlay spoofer](docs/weather-location-spoofer.md) — spoof custom temperature, weather condition icons, day/night state, and custom city names live from Settings or the in-app Captions picker (`default: true`, toggle OFF by default in Settings, Live)
- [Pro exposure (EV) & focus ring](docs/camera-exposure-focus.md) — live hardware EV exposure compensation (`-2.0..+2.0 EV`), viewfinder EV button, and golden Tap-to-Focus reticle (`default: true`, toggle OFF by default in Settings, Live)
- [No-Crop photos & videos](docs/no-crop-gallery-fit.md) — fits full portrait/landscape gallery photos uncropped inside a `1:1` Gaussian-blurred backdrop or Polaroid / Cinema Matte frame, and fits portrait/landscape videos uncropped inside a `1:1` square via Media3 (`default: true`, toggle OFF by default in Settings, Live)
- [Cap camera photo resolution](docs/cap-camera-photo-resolution.md) — caps VisionCamera's default photo output fallback at `1440×1920` (`FHD_4_3`) for ~4× faster capture (`default: true`, Patch-time only)
- [Faster photo fallback](docs/faster-photo-fallback.md) — speed-first CameraX ZSL capture fallback + live JPEG quality control (`60–100%`) (`default: true`, Live)
- [Force crisp JPEG uploads](docs/force-jpeg-uploads.md) — disables Android WebP down-conversion to upload universal JPEG images (`default: true`, Restart)
- [Camera orientation rotation](docs/camera-orientation-rotation.md) — unlocks automatic camera control rotation and sideways orientation handling (`default: true`, Restart)
- [Force camera roll home preview](docs/camera-roll-home-preview.md) — forces the live latest-photo Camera Roll thumbnail preview on the home screen even if Remote Config disables it (`default: true`, Restart)
- [Auto-save sent moments](docs/auto-save-sent-moments.md) — automatically saves sent photo and/or video Moments to `DCIM/Locket` without saving discarded retakes or avatars (`default: true`, toggle OFF by default in Settings, Live)
- [Moment drafts](docs/moment-drafts.md) — post-capture `DRAFT` button, persistent local draft store (safe from cache clears), non-captured preview `DRAFT` badge, Saved Drafts sheet, and live-badged viewfinder drawer shortcut (`default: true`, Restart)
- [Unlock QR code & scanner](docs/unlock-qr-code.md) — 3D gyroscope QR profile card & live camera QR friend scanner (`default: true`)
- [Lossless square video passthrough](docs/video-passthrough.md) — stream-copies matching square videos (`<= 10.0 MB`, preserving audio) without Media3 re-encoding (`default: true`, Live)
- [Smooth camera UI render](docs/smooth-camera-render.md) — moves `CameraConfig.setCaptureOverrides` off the synchronous JS render thread (`default: true`)
- [Prevent double shutter firing](docs/prevent-double-shutter.md) — filters `takeSnapshot` fallback so errors never fire the shutter twice (`default: true`)
- [Camera grid overlay](docs/camera-grid-overlay.md) — live non-captured ViewOverlay composition grid + bottom-right viewfinder quick toggle button (`default: true`, lines OFF by default in Settings, Live)
- [Extended zoom tap stops](docs/zoom-tap-stops.md) — customizable zoom pill stop cycle (`0.5× · 1× · 3×`, `0.5× · 1× · 2× · 3×`, or custom lists) with DEX lens range clamp (`default: true`)
- [Volume zoom & self-timer](docs/volume-zoom-and-timer.md) — live camera volume rocker (`stock shutter` default, or `zoom stops` / `smooth ±0.5×` / `system volume`) and customizable `1–60 s` photo & video camera self-timer countdown HUD (`default: true`, Live)
- [Force-silent shutter](docs/force-silent-shutter.md) — live callback-safe shutter click silencer overriding `shutterSound="on"` and JP/KR defaults (`default: true`, Live)
- [Selfie screen-flash boost](docs/selfie-screen-flash.md) — live 100% display brightness boost with guaranteed restore + customizable softbox tint (`default: true`, Live)
- [Always-on flash (hold icon)](docs/always-on-torch.md) — hold the camera flash icon to latch continuous rear LED torch on the back camera or continuous 100% screen brightness boost on the front camera (`default: true`, Restart)
- [Microphone toggle](docs/microphone-toggle.md) — enables microphone audio on camera video recordings with a toggleable live viewfinder drawer mic button and permission-safe `RECORD_AUDIO` checks (`default: true`, Live)
- [Video autoplay & data saver](docs/video-playback-control.md) — unmuted full-screen video playback (History, Catch Up, Rewind) with silent-aware top-right speaker toggle & optional start-muted, HistoryCell audio-bleed fix, autoplay (`Always` / `Wi-Fi only` / `Tap to play`), cellular prefetch gate, tap-to-play/pause, and bottom-right paused indicator badge (`default: true`, Restart)
- [Save & share any moment](docs/save-moments.md) — unlocks Save & Share on restricted/celebrity moments, exports clean `.mp4` video Moments instead of watermarked photos, and strips Monthly Rewind TikTok watermarks (`default: true`)
- [Bulk save moments](docs/bulk-save-moments.md) — batch full-resolution photo & video downloader to `DCIM/Locket` with scope filters, original timestamps, duplicate tracking, and optional VIP friends incoming auto-save to `DCIM/Locket/VIP` (`default: true`, Live)
- [Unlimited captions](docs/unlimited-captions.md) — configurable multi-line & single-line caption limits + uncapped History caption display (`default: true`)
- [Unmirror front camera](docs/unmirror-selfie.md) — horizontal front-camera selfie unmirroring on preview & upload (`default: true`, toggle OFF by default in Settings)
- [Unlock Catch Up deck](docs/unlock-catch-up.md) — swipeable missed-moments Catch Up deck & Settings preview row (`default: true`, toggle OFF by default in Settings)
- [Monthly Rewind 24/7](docs/monthly-rewind-247.md) — unlocks Monthly Rewind video recaps & Journal banner every day of the month (`default: true`, Restart)
- [Show usernames in friend lists](docs/username-in-friend-lists.md) — always displays `@username` under display names in friend search results and suggestions (`default: true`, Patch-time only)
- [Custom quick reactions](docs/custom-quick-reactions.md) — custom Moment quick-reaction emoji bar & pinned order (`default: true`, toggle OFF by default in Settings)
- [Faster camera shutter](docs/faster-camera-shutter.md) — restores fast `takeSnapshot` capture on Android 14+ and bypasses remote `takePhoto` overrides (`default: true`)
- [Remove share watermarks](docs/remove-share-watermarks.md) — strips share overlays while keeping scaling and saving (`default: true`)
- [Upload videos from camera roll](docs/video-upload.md) — gallery video picker, 512 MiB limit, preserved audio, and audio-aware Media3 transcode routing (`default: true`)
- [Default back camera](docs/default-back-camera.md) — runtime-toggleable rear-lens camera default (`default: true`, toggle OFF by default in Settings)
- [Ghost mode](docs/ghost-mode.md) — unified Ghost Mode with independent toggles for Locket moments, 1-on-1 DM & Group Chat read receipts, and reacting without marking viewed (`default: true`, toggle OFF by default in Settings)
- [Local friend feed mute](docs/local-friend-mute.md) — hides chosen friends' moments from History and Catch Up locally without unadding or notifying them (`default: true`, Restart)
- [Per-friend notification mute](docs/friend-notif-mute.md) — live per-friend FCM push notification silencer across moments, groups, and Rollcalls with optional 1-on-1 DM allowlist (`default: true`, Live)
- [Notification privacy shield](docs/notification-privacy-shield.md) — live push notification masking (`Lockscreen only` / `Always Stealth`) with customizable neutral placeholder text (`default: true`, toggle OFF by default in Settings, Live)
- [Hide Locket in Recents](docs/recents-privacy-shield.md) — standalone Recent Apps switcher blanking without breaking Android 13+ in-app screenshots (`default: true`, toggle OFF by default in Settings, Live)
- [Chat conversation export](docs/chat-export.md) — exports 1-on-1 DMs (loaded + kept unsent vault) and full Group Chat SQLite histories to `.txt` or `.json` (`default: true`, Live)
- [Unsend & delete](docs/unsend-delete.md) — Group Chat message unsend, >24h DM unsend, unmerged moment delete & optional 1-tap skip-confirm (`default: true`)
- [Anti-unsend & keep deleted Lockets](docs/anti-unsend.md) — preserves remotely unsent DM & Group Chat messages and deleted History Locket moments (with a persistent top-left `Deleted` badge, leaving your own deletes unaffected), plus restart-persistent 1-on-1 vault modes, auto-delete interval, and optional `[unsent]` badge (`default: true`)
- [Long-press copy captions](docs/copy-text.md) — live long-press copy on moment captions + Group Chat moment caption copy (`default: true`, Live)
- [Full-res avatar viewer & save](docs/full-res-avatar-save.md) — live long-press full-resolution avatar modal with gallery save & URL copy (`default: true`, Live)
- [Screenshot & recording privacy](docs/screenshot-privacy.md) — blocks Android 14+ screenshot callbacks, strips `FLAG_SECURE`, and disables Sentry UI capture (`default: true`, Live)
- [Account export & copy link](docs/account-export-link.md) — Account Data Export workflow & 1-tap Copy Profile Link (`default: true`)
- [Remove ads](docs/remove-ads.md) — history feed ads, reporting, ad eligibility gates, and Nimbus SDK startup (`default: true`)
- [Hide upgrade and invite prompts](docs/hide-upgrade-prompts.md) — Gold banners, discovery popups, settings upsells, and referrals (`default: true`)
- [Hide Rollcall banners](docs/hide-rollcall-banners.md) — hides Rollcall promotional banners on Home and Profile while keeping friends' posts (`default: true`, toggle OFF by default in Settings, Restart)
- [Hide History friend suggestions](docs/hide-history-friend-card.md) — removes injected friend-suggestion cards from History and dismisses QR/username tips (`default: true`, toggle OFF by default in Settings, Restart)
- [Bypass forced updates](docs/bypass-forced-updates.md) — force-update dialogs, Play in-app updates, and review prompts (`default: true`)
- [Disable tracking and analytics](docs/disable-tracking.md) — AppsFlyer, Amplitude, Sentry, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry (`default: true`)
- [Fix reactions in History](docs/fix-history-reactions.md) — sends `from_memory: true` so History reactions register on the server (`default: true`)
- [Exact timestamps](docs/exact-timestamps.md) — compact exact clock times & dates across History, Catch Up, and chat (`default: true`, toggle OFF by default in Settings)
- [App & chat biometric lock](docs/app-chat-lock.md) — live biometric/PIN lock for app resume and/or Chat with `#171717` + `FLAG_SECURE` recents shield (`default: true`, toggle OFF by default in Settings, Live)
- [Remote Config explorer](docs/remote-config-explorer.md) — in-app Firebase Remote Config browser & typed override editor (`default: true`, Live)
- [Widget refresh control](docs/widget-control.md) — live customizable widget polling interval, manual-only mode, and live stealth widget open (`default: true`, Live)
- [Minimalist home-screen widget](docs/clean-minimal-widget.md) — selectively hides widget captions, sender avatar, unread/streak badges, or decorative frames live (`default: true`, toggle OFF by default in Settings, Live)
- [Bypass remaining reCAPTCHA gates](docs/bypass-recaptcha-gates.md) — disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup (`default: true`, Restart)
- [Keep screen awake](docs/keep-screen-awake.md) — keeps the screen awake while Locket is in the foreground (`default: true`, toggle OFF by default in Settings, Live)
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
