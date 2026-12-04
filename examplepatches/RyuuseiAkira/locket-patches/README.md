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
> **[v1.2.0](https://github.com/RyuuseiAkira/locket-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**23 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 23 | `1.247.3`, `1.247.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
<!-- PATCHES_END -->

## ⚙️ In-App Settings Toggles

Open **Locket → Profile / Settings → Locket Patches** (Support section) — or long-press the Locket launcher icon → **Locket Patches** — to control installed patches without repatching. Every row displays its toggle mode, and **Actions** includes **Restart Locket**, **Export log**, **Copy debug info**, and **Reset to defaults**:

| Patch | Default | In-App Settings Toggle | Notes |
|---|---|---|---|
| **Settings menu** | ON | Master **Pause all patches** (`Restart`) | Temporarily restores stock behavior across all toggleable patches |
| **Unlock Gold** | ON | **Toggleable (`Restart`)** | Also preserves custom Gold icon/frame/theme & unlocks Year of the Horse icon |
| **Locket Gold ring & badge** | ON | **Toggleable (`Restart`)** | Separate switches: **Gold avatar ring** (default ON) and self-only **Gold heart badge** (default OFF in Settings; friends stay stock) |
| **Frosted background blur** | ON | **Toggleable (`Restart`)** | Enables frosted glass blur across 55+ Android screens |
| **Disable haptic feedback** | ON | **Toggleable (`Restart`)** | Turns off vibration feedback across camera, tabs, and buttons (**default OFF in Settings**) |
| **High-quality media** | ON | **Toggleable (`Restart`)** | Configurable photo size (`1440 px` default, up to `2160 px`), quality (`92%` default), 1080p extended camera video, lossless snapshot intermediate, and full-res History |
| **Unlock all caption overlays** | ON | **Toggleable (`Restart`)** | Unlocks Music, Weather, Location, Review, Streak & all time-locked overlays 24/7 |
| **Save & share any moment** | ON | **Toggleable (`Restart`)** | Unlocks History sharing on restricted/celebrity accounts, exports raw `.mp4` video Memories, and removes Rewind watermarks |
| **Unlimited captions** | ON | **Toggleable (`Restart`)** | Configurable caps: `12` lines, `1,000` multiline chars, `240` single-line chars |
| **Unmirror front camera** | ON | **Toggleable (`Restart`)** | Zero-lag `scaleX` preview + single-pass `ImageManipulator.flip("horizontal")` (**default OFF in Settings**) |
| **Faster camera shutter** | ON | **Toggleable (`Restart`)** | Restores fast `takeSnapshot` on Android 14+ (trades HDR/low-light quality) |
| **Remove share watermarks** | ON | **Toggleable (`Live`)** | Takes effect immediately without restarting |
| **Upload videos from camera roll** | ON | **Patch-time only** | Baked into APK with configurable MiB size option (requires Unlock Gold) |
| **Default back camera** | ON | **Patch-time only** | Baked into APK (shown as status indicator) |
| **Ghost mode** | ON | **Toggleable (`Restart`)** | Stops marking viewed History moments as seen (**default OFF in Settings**) |
| **Chat ghost mode** | ON | **Toggleable (`Restart`)** | Suppresses 1-on-1 DM & Group Chat read receipts while still clearing your local unread badge (**default OFF in Settings**) |
| **Unsend & delete** | ON | **Toggleable (`Restart`)** | Unlocks Group Chat message unsend, removes the 24h DM unsend limit, enables deleting unmerged History moments, plus optional `skipConfirmation` |
| **Screenshot & recording privacy** | ON | **Toggleable (`Live`)** | Blocks Android 14+ `ScreenCaptureCallback`, clears `FLAG_SECURE`, and disables Sentry UI bitmap capture |
| **Remove ads** | ON | **Toggleable (`Restart`)** | Toggles History feed ads, ad reporting, eligibility gates, and Nimbus SDK init |
| **Hide upgrade and invite prompts** | ON | **Toggleable (`Restart`)** | Toggles Gold subscribe buttons, discovery popups, upsells, and referral prompts |
| **Bypass forced updates** | ON | **Toggleable (`Live`)** | Live-toggles native Play in-app update flow |
| **Disable tracking and analytics** | ON | **Toggleable (`Live`)** | Live-toggles native SDK dispatchers (manifest startup flags stay disabled) |
| **Fix reactions in History** | ON | **Patch-time only** | Always-on server bugfix (`from_memory: true`, shown as status indicator) |

## 📚 Documentation

Technical notes, Hermes HBC v96 / DEX patching layout, defaults, and client/server scope live in [`docs/`](docs/):

- [Settings menu](docs/settings-menu.md) — Locket-styled bottom sheet inside Support settings to toggle patches (`default: true`)
- [Unlock Gold & Hermes HBC v96 patching](docs/unlock-gold.md) — client-side Gold subscription override, customization preservation & seasonal icon (`default: true`)
- [Locket Gold ring & badge](docs/locket-gold-ring.md) — client-side `#FFB800` Gold avatar ring and self-only Gold heart badge (`default: true`, badge switch OFF by default)
- [Frosted background blur](docs/background-blur.md) — enables frosted glass blur across Android navigation and sheets (`default: true`)
- [Disable haptic feedback](docs/disable-haptics.md) — disables vibration feedback across camera and UI (`default: true`, toggle OFF by default in Settings)
- [High-quality media](docs/high-quality-media.md) — configurable upload resolution & quality, 1080p extended camera video, and full-res History (`default: true`)
- [Unlock all caption overlays](docs/unlock-overlays.md) — Music, Weather, Location, Review, Streak & 24/7 decorative overlays (`default: true`)
- [Save & share any moment](docs/save-moments.md) — celebrity/restricted share unlock, raw MP4 video Memory shares, and watermark-free Rewinds (`default: true`)
- [Unlimited captions](docs/unlimited-captions.md) — configurable multi-line & single-line caption limits (`default: true`)
- [Unmirror front camera](docs/unmirror-selfie.md) — horizontal front-camera selfie unmirroring on preview & upload (`default: true`, toggle OFF by default in Settings)
- [Faster camera shutter](docs/faster-camera-shutter.md) — restores fast `takeSnapshot` capture on Android 14+ (`default: true`)
- [Remove share watermarks](docs/remove-share-watermarks.md) — strips share overlays while keeping scaling and saving (`default: true`)
- [Upload videos from camera roll](docs/video-upload.md) — gallery video picker, 512 MiB limit, and Media3 transcode routing (`default: true`)
- [Default back camera](docs/default-back-camera.md) — starts main camera on the rear lens (`default: true`)
- [Ghost mode](docs/ghost-mode.md) — prevents marking viewed History moments as seen (`default: true`, toggle OFF by default in Settings)
- [Chat ghost mode](docs/chat-ghost-mode.md) — suppresses 1-on-1 DM & Group Chat read receipts while clearing local badges (`default: true`, toggle OFF by default in Settings)
- [Unsend & delete](docs/unsend-delete.md) — Group Chat message unsend, >24h DM unsend, unmerged moment delete & optional 1-tap skip-confirm (`default: true`)
- [Screenshot & recording privacy](docs/screenshot-privacy.md) — blocks Android 14+ screenshot callbacks, strips `FLAG_SECURE`, and disables Sentry UI capture (`default: true`, Live)
- [Remove ads](docs/remove-ads.md) — history feed ads, reporting, ad eligibility gates, and Nimbus SDK startup (`default: true`)
- [Hide upgrade and invite prompts](docs/hide-upgrade-prompts.md) — Gold banners, discovery popups, settings upsells, and referrals (`default: true`)
- [Bypass forced updates](docs/bypass-forced-updates.md) — force-update dialogs, Play in-app updates, and review prompts (`default: true`)
- [Disable tracking and analytics](docs/disable-tracking.md) — AppsFlyer, Amplitude, Sentry, Firebase Analytics/Performance, and native telemetry (`default: true`)
- [Fix reactions in History](docs/fix-history-reactions.md) — sends `from_memory: true` so History reactions register on the server (`default: true`)

## 🛠️ Building locally

- `./gradlew :patches:buildAndroid` → outputs the patch bundle under `patches/build/libs/patches-*.mpp`
- `./gradlew :patches:test :patches:checkAndroidApi` → runs JVM unit tests and Android API compatibility checks
- Patch your APK/APKM with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager using that `.mpp` bundle.
- Requires JDK 17+ and GitHub Packages `read:packages` credentials (`gpr.user`/`gpr.key` or `GITHUB_ACTOR`/`GITHUB_TOKEN`) to resolve `app.morphe:*` dependencies.

## 📜 License

[GNU General Public License v3.0](LICENSE).

## 🙏 Credits

- Built with [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template), [MorpheApp/morphe-patcher](https://github.com/MorpheApp/morphe-patcher), and [MorpheApp/morphe-patches-library](https://github.com/MorpheApp/morphe-patches-library) (GPLv3).
