# 🧩 Locket Patches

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
> **[v1.4.0](https://github.com/RyuuseiAkira/locket-patches/releases/tag/v1.4.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**41 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 41 | `1.247.3`, `1.247.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
<!-- PATCHES_END -->

## ⚙️ In-App Settings Toggles

Open **Locket → Profile / Settings → Locket Patches** (Support section) — or long-press the Locket launcher icon → **Locket Patches** — to control installed patches without repatching. Every row displays its toggle mode, and **Actions** includes **Restart Locket**, **Export log**, **Copy debug info**, and **Reset to defaults**:

| Patch | Default | In-App Settings Toggle | Notes |
|---|---|---|---|
| **Settings menu** | ON | Master **Pause all patches** (`Restart`) + live search bar | Locket-native settings sheet with live search across patches/options/actions and master pause |
| **Unlock Gold** | ON | **Toggleable (`Restart`)** | Also preserves custom Gold icon/frame/theme & unlocks Year of the Horse icon |
| **Locket Gold ring & badge** | ON | **Toggleable (`Restart`)** | Separate switches: **Gold avatar ring** (default ON) and self-only **Gold heart badge** (default OFF in Settings; friends stay stock) |
| **Frosted background blur** | ON | **Toggleable (`Restart`)** | Enables frosted glass blur across 55+ Android screens |
| **Disable haptic feedback** | ON | **Toggleable (`Restart`)** | Turns off vibration feedback across camera, tabs, and buttons (**default OFF in Settings**) |
| **High-quality media** | ON | **Toggleable (`Restart`)** | Configurable photo size (`1440 px` default, up to `2160 px`), quality (`92%` default), 1080p extended camera video with adaptive Media3 bitrate (`> 15 s`), lossless snapshot intermediate, and full-res History |
| **Unlock all caption overlays** | ON | **Toggleable (`Restart`)** | Unlocks Music, Weather, Location, Review, Streak & all time-locked overlays 24/7 |
| **Unlock QR code & scanner** | ON | **Toggleable (`Restart`)** | Unlocks the 3D gyroscope-tilting QR profile card and live in-app camera QR friend scanner |
| **Lossless square video passthrough** | ON | **Toggleable (`Live`)** | Stream-copies square videos (`<= 5.8 MB`) directly without Media3 re-encoding |
| **Smooth camera UI render** | ON | **Patch-time only** | Moves `CameraConfig.setCaptureOverrides` off the synchronous JS render thread |
| **Prevent double shutter firing** | ON | **Toggleable (`Restart`)** | Only triggers slow `capturePhoto` fallback when preview truly had no frame ready |
| **Camera grid overlay** | ON | **Toggleable (`Live`)** | Draws live Rule of Thirds / 4×4 / Golden / Crosshair guide + quick bottom-right viewfinder toggle button (tap to toggle, hold to cycle style) — never appears in photos (**lines default OFF in Settings**) |
| **Extended zoom tap stops** | ON | **Toggleable (`Restart`)** | Customizable zoom pill stop cycle (presets like `0.5× · 1× · 3×`, `0.5× · 1× · 2× · 3×`, or any custom list `0.5×–10×`) clamped to lens hardware range |
| **Volume zoom & self-timer** | ON | **Toggleable (`Live`)** | Repurposes volume keys into zoom stops / smooth `±0.5×` (or restores stock shutter / system volume) plus live customizable `1–60 s` photo & video self-timer with countdown HUD |
| **Force-silent shutter** | ON | **Toggleable (`Live`)** | Suppresses camera shutter clicks even under `shutterSound="on"` Remote Config overrides or JP/KR regional defaults |
| **Save & share any moment** | ON | **Toggleable (`Restart`)** | Unlocks History sharing on restricted/celebrity accounts, exports raw `.mp4` video Memories, and removes Rewind watermarks |
| **Unlimited captions** | ON | **Toggleable (`Restart`)** | Configurable caps (`12` lines, `1,000` multiline chars, `240` single-line chars) + full-length History caption display |
| **Unmirror front camera** | ON | **Toggleable (`Restart`)** | Zero-lag `scaleX` preview + single-pass `ImageManipulator.flip("horizontal")` (**default OFF in Settings**) |
| **Unlock Catch Up deck** | ON | **Toggleable (`Restart`)** | Enables the swipeable Catch Up card stack for missed moments and its Settings preview row |
| **Custom quick reactions** | ON | **Toggleable (`Restart`)** | Customizes the Moment quick-reaction emoji bar (`"❤️ 🔥 😂 😭 💀"` default, pinned order; **default OFF in Settings**) |
| **Faster camera shutter** | ON | **Toggleable (`Restart`)** | Restores fast `takeSnapshot` on Android 14+ and bypasses remote `captureMethod: "takePhoto"` overrides |
| **Remove share watermarks** | ON | **Toggleable (`Live`)** | Takes effect immediately without restarting |
| **Upload videos from camera roll** | ON | **Patch-time only** | Baked into APK with configurable MiB size option (requires Unlock Gold) |
| **Default back camera** | ON | **Toggleable (`Restart`)** | Starts main camera on the rear lens instead of the front selfie lens |
| **Ghost mode** | ON | **Toggleable (`Restart`)** | Stops auto-marking viewed History moments as seen and adds a manual Mark-as-viewed eye button on friend moments (**default OFF in Settings**) |
| **Chat ghost mode** | ON | **Toggleable (`Restart`)** | Suppresses automatic 1-on-1 DM & Group Chat read receipts while adding a manual Mark-as-read eye button in chat headers (**default OFF in Settings**) |
| **Unsend & delete** | ON | **Toggleable (`Restart`)** | Unlocks Group Chat message unsend, removes the 24h DM unsend limit, enables deleting unmerged History moments, plus optional `skipConfirmation` |
| **Anti-unsend (keep retracted messages)** | ON | **Toggleable (`Restart`)** | Keeps DM & Group Chat messages when the other person unsends them, with 1-on-1 DM persistence modes (`Full vault` / `Live unsends` / `Session RAM`), auto-delete interval (`7d` default), clear button, and optional `[unsent]` badge |
| **Long-press copy captions** | ON | **Toggleable (`Live`)** | Long-press any moment caption to copy it live, and copy Group Chat moment captions from the chat menu |
| **Full-res avatar viewer & save** | ON | **Toggleable (`Live`)** | Long-press any profile avatar to preview in full resolution and save to `Pictures/Locket` |
| **Screenshot & recording privacy** | ON | **Toggleable (`Live`)** | Blocks Android 14+ `ScreenCaptureCallback`, clears `FLAG_SECURE`, and disables Sentry UI bitmap capture |
| **Account export & copy link** | ON | **Toggleable (`Restart`)** | Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet |
| **Remove ads** | ON | **Toggleable (`Restart`)** | Toggles History feed ads, ad reporting, eligibility gates, and Nimbus SDK init |
| **Hide upgrade and invite prompts** | ON | **Toggleable (`Restart`)** | Toggles Gold subscribe buttons, discovery popups, upsells, and referral prompts |
| **Bypass forced updates** | ON | **Toggleable (`Live`)** | Live-toggles native Play in-app update flow |
| **Disable tracking and analytics** | ON | **Toggleable (`Live`)** | Live-toggles native SDK dispatchers including Firebase Crashlytics & Sessions (manifest startup flags stay disabled) |
| **Fix reactions in History** | ON | **Patch-time only** | Always-on server bugfix (`from_memory: true`, shown as status indicator) |
| **Exact timestamps** | ON | **Toggleable (`Restart`)** | Compact exact clock times & dates (`14:32` / `Mon 14:32` / `Dec 4` / `Dec 4, 2025`), 12h/24h, plus optional always-on chat timestamps |
| **Remote Config explorer** | ON | **Toggleable (`Live`)** | In-app Firebase Remote Config browser & typed override editor under **WIDGETS & TOOLS** (live for native, restart for JS) |
| **Widget refresh control** | ON | **Toggleable (`Live`)** | Custom widget polling interval (`0` = Manual, `1–14m` AlarmManager, `15–720m` WorkManager) with live rescheduling + live **Stealth widget open** |
| **Streak & nudge silencer** | ON | **Toggleable (`Live`)** | Unlocks Locket's built-in Notifications settings sheet, silences daily streak reminders & weekly Rollcall prompts live (keeps friends' posts), and optionally hides streak UI counters |

## 📚 Documentation

Technical notes, Hermes HBC v96 / DEX patching layout, defaults, and client/server scope live in [`docs/`](docs/):

- [Settings menu](docs/settings-menu.md) — Locket-styled bottom sheet inside Support settings with live search bar to filter and toggle patches (`default: true`)
- [Unlock Gold & Hermes HBC v96 patching](docs/unlock-gold.md) — client-side Gold subscription override, customization preservation & seasonal icon (`default: true`)
- [Locket Gold ring & badge](docs/locket-gold-ring.md) — client-side `#FFB800` Gold avatar ring and self-only Gold heart badge (`default: true`, badge switch OFF by default)
- [Frosted background blur](docs/background-blur.md) — enables frosted glass blur across Android navigation and sheets (`default: true`)
- [Disable haptic feedback](docs/disable-haptics.md) — disables vibration feedback across camera and UI (`default: true`, toggle OFF by default in Settings)
- [High-quality media](docs/high-quality-media.md) — configurable upload resolution & quality, 1080p extended camera video with adaptive Media3 bitrate, and full-res History (`default: true`)
- [Unlock all caption overlays](docs/unlock-overlays.md) — Music, Weather, Location, Review, Streak & 24/7 decorative overlays (`default: true`)
- [Unlock QR code & scanner](docs/unlock-qr-code.md) — 3D gyroscope QR profile card & live camera QR friend scanner (`default: true`)
- [Lossless square video passthrough](docs/video-passthrough.md) — stream-copies matching square videos (`<= 5.8 MB`) without Media3 re-encoding (`default: true`, Live)
- [Smooth camera UI render](docs/smooth-camera-render.md) — moves `CameraConfig.setCaptureOverrides` off the synchronous JS render thread (`default: true`)
- [Prevent double shutter firing](docs/prevent-double-shutter.md) — filters `takeSnapshot` fallback so errors never fire the shutter twice (`default: true`)
- [Camera grid overlay](docs/camera-grid-overlay.md) — live non-captured ViewOverlay composition grid + bottom-right viewfinder quick toggle button (`default: true`, lines OFF by default in Settings, Live)
- [Extended zoom tap stops](docs/zoom-tap-stops.md) — customizable zoom pill stop cycle (`0.5× · 1× · 3×`, `0.5× · 1× · 2× · 3×`, or custom lists) with DEX lens range clamp (`default: true`)
- [Volume zoom & self-timer](docs/volume-zoom-and-timer.md) — live volume-rocker zoom (`zoom stops` / `smooth ±0.5×` / `stock shutter` / `system volume`) and customizable `1–60 s` photo & video camera self-timer countdown HUD (`default: true`, Live)
- [Force-silent shutter](docs/force-silent-shutter.md) — live callback-safe shutter click silencer overriding `shutterSound="on"` and JP/KR defaults (`default: true`, Live)
- [Save & share any moment](docs/save-moments.md) — celebrity/restricted share unlock, raw MP4 video Memory shares, and watermark-free Rewinds (`default: true`)
- [Unlimited captions](docs/unlimited-captions.md) — configurable multi-line & single-line caption limits + uncapped History caption display (`default: true`)
- [Unmirror front camera](docs/unmirror-selfie.md) — horizontal front-camera selfie unmirroring on preview & upload (`default: true`, toggle OFF by default in Settings)
- [Unlock Catch Up deck](docs/unlock-catch-up.md) — swipeable missed-moments Catch Up deck & Settings preview row (`default: true`)
- [Custom quick reactions](docs/custom-quick-reactions.md) — custom Moment quick-reaction emoji bar & pinned order (`default: true`, toggle OFF by default in Settings)
- [Faster camera shutter](docs/faster-camera-shutter.md) — restores fast `takeSnapshot` capture on Android 14+ and bypasses remote `takePhoto` overrides (`default: true`)
- [Remove share watermarks](docs/remove-share-watermarks.md) — strips share overlays while keeping scaling and saving (`default: true`)
- [Upload videos from camera roll](docs/video-upload.md) — gallery video picker, 512 MiB limit, and Media3 transcode routing (`default: true`)
- [Default back camera](docs/default-back-camera.md) — runtime-toggleable rear-lens camera default (`default: true`)
- [Ghost mode](docs/ghost-mode.md) — prevents auto-marking viewed History moments as seen and adds a manual Mark-as-viewed eye button (`default: true`, toggle OFF by default in Settings)
- [Chat ghost mode](docs/chat-ghost-mode.md) — suppresses automatic 1-on-1 DM & Group Chat read receipts and adds a manual Mark-as-read header eye button (`default: true`, toggle OFF by default in Settings)
- [Unsend & delete](docs/unsend-delete.md) — Group Chat message unsend, >24h DM unsend, unmerged moment delete & optional 1-tap skip-confirm (`default: true`)
- [Anti-unsend (keep retracted messages)](docs/anti-unsend.md) — preserves remotely unsent DM & Group Chat messages with restart-persistent 1-on-1 vault modes, auto-delete interval, clear control & optional `[unsent]` badge (`default: true`)
- [Long-press copy captions](docs/copy-text.md) — live long-press copy on moment captions + Group Chat moment caption copy (`default: true`, Live)
- [Full-res avatar viewer & save](docs/full-res-avatar-save.md) — live long-press full-resolution avatar modal with gallery save & URL copy (`default: true`, Live)
- [Screenshot & recording privacy](docs/screenshot-privacy.md) — blocks Android 14+ screenshot callbacks, strips `FLAG_SECURE`, and disables Sentry UI capture (`default: true`, Live)
- [Account export & copy link](docs/account-export-link.md) — Account Data Export workflow & 1-tap Copy Profile Link (`default: true`)
- [Remove ads](docs/remove-ads.md) — history feed ads, reporting, ad eligibility gates, and Nimbus SDK startup (`default: true`)
- [Hide upgrade and invite prompts](docs/hide-upgrade-prompts.md) — Gold banners, discovery popups, settings upsells, and referrals (`default: true`)
- [Bypass forced updates](docs/bypass-forced-updates.md) — force-update dialogs, Play in-app updates, and review prompts (`default: true`)
- [Disable tracking and analytics](docs/disable-tracking.md) — AppsFlyer, Amplitude, Sentry, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry (`default: true`)
- [Fix reactions in History](docs/fix-history-reactions.md) — sends `from_memory: true` so History reactions register on the server (`default: true`)
- [Exact timestamps](docs/exact-timestamps.md) — compact exact clock times & dates across History, Catch Up, and chat (`default: true`)
- [Remote Config explorer](docs/remote-config-explorer.md) — in-app Firebase Remote Config browser & typed override editor (`default: true`, Live)
- [Widget refresh control](docs/widget-control.md) — live customizable widget polling interval, manual-only mode, and live stealth widget open (`default: true`, Live)
- [Streak & nudge silencer](docs/streak-nudge-silencer.md) — unlocks Locket's Notifications sheet, silences daily streak reminders & Rollcall prompts live, and optionally hides streak UI counters (`default: true`, Live)

## 🛠️ Building locally

- `./gradlew :patches:buildAndroid` → outputs the patch bundle under `patches/build/libs/patches-*.mpp`
- `./gradlew :patches:test :patches:checkAndroidApi` → runs JVM unit tests and Android API compatibility checks
- Patch your APK/APKM with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager using that `.mpp` bundle.
- Requires JDK 17+ and GitHub Packages `read:packages` credentials (`gpr.user`/`gpr.key` or `GITHUB_ACTOR`/`GITHUB_TOKEN`) to resolve `app.morphe:*` dependencies.

## 📜 License

[GNU General Public License v3.0](LICENSE).

## 🙏 Credits

- Built with [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template), [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher), and [MorpheApp/morphe-patches-library](https://github.com/MorpheApp/morphe-patches-library) (GPLv3).
