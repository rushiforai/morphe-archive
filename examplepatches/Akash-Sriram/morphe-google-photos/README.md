# Morphe Google Photos (MGP)

[![Release](https://img.shields.io/github/v/release/Akash-Sriram/morphe-google-photos?label=Release&color=blue)](https://github.com/Akash-Sriram/morphe-google-photos/releases)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3.0-green.svg)](https://www.gnu.org/licenses/gpl-3.0)
![Status: Archived](https://img.shields.io/badge/Status-Archived%20%2F%20Unmaintained-orange)

> [!WARNING]
> **Notice — Project Archived / No Longer Maintained**
>
> Development on **Morphe Google Photos (MGP)** is paused indefinitely at [`v1.20.0`](https://github.com/Akash-Sriram/morphe-google-photos/releases/tag/v1.20.0) and this repository is now **archived** with no confirmed plans to resume maintenance.
>
> For ongoing updates, newer Google Photos versions, and active development built on top of this feature set, please follow these active maintainers:
> - **[kasimeka/morphe-patches](https://github.com/kasimeka/morphe-patches)**
> - **[k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches)**

**Morphe Google Photos (MGP)** is a modular patch suite for **Google Photos** (`com.google.android.apps.photos`), derived from [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced). It brings Pixel backup spoofing, non-root GmsCore/MicroG support, DCIM backup & timeline folder controls, a resumable batch media toolkit, Phenotype flag management, OLED dark theme, optional AI model seeding, and a Material 3 **Morphe Control Hub**.

[🩹 Latest Patch Bundle (.mpp)](https://github.com/Akash-Sriram/morphe-google-photos/releases) &nbsp;&bull;&nbsp; [🧩 Full Patch Reference](PATCHES.md) &nbsp;&bull;&nbsp; [📖 Architecture Knowledge](docs/GOOGLE_PHOTOS_KNOWLEDGE.md) &nbsp;&bull;&nbsp; [⚙️ Commands Runbook](COMMANDS.md)

---

## 🎯 Supported Google Photos Versions

<!-- PATCHES_START EXPANDED -->
> **[v1.20.0](https://github.com/Akash-Sriram/morphe-google-photos/releases/tag/v1.20.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**16 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 16 | `8.3.0.1032258758` (stable)<br><sub>+ 3 experimental (`8.3`–`8.4`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

<details>
<summary><b>🔍 View All Target Versions</b></summary>

* `8.3.0.1032258758` *(Recommended Stable)*
* `8.3.0.1034681970` *(Experimental)*
* `8.3.0.1035852144` *(Experimental)*
* `8.4.0.1038368332` *(Experimental Latest)*

</details>

---

## 🧩 Modular Patches (`v1.20.0`)

Starting with `v1.20.0`, the legacy monolithic `Morphe Core` patch has been unbundled into **16 independently selectable patches** (`14` enabled by default, `2` optional):

* **Modular & standalone:** Core capabilities (`Spoof features`, `GmsCore support`, `Remove telemetry & analytics`, `DCIM & backup folder control`, `Floating tab bar`, `Story fonts & Memory carousel`) work cleanly even without `Morphe settings`.
* **Stock-aligned defaults with control:** Features like `Upload photos only` and `Auto-download AI models` preserve stock behavior by default while letting you enable or customize them at patch time or inside **Morphe Settings**.

| Patch | Default | Key Options | Summary |
|---|:---:|---|---|
| **Spoof features** | `ON` | `default-profile` (`auto`) | Spoofs Pixel XL / Pixel 5 / **Hybrid 4K + Pixel 10 AI** device identity for unlimited backup & AI editing, includes Exynos video encoder fixes, and works standalone. |
| **GmsCore support** | `ON` | `package-name` (`app.morphe.android.apps.photos`) | Non-root MicroG / GmsCore operation, push notification channel & GNP routing, dynamic links fallback, and account avatar sync. |
| **Morphe settings** | `ON` | — | Adds the Material 3 **Morphe Control Hub** inside Google Photos Settings with live search, hub switcher, and crash diagnostics. |
| **DCIM & backup folder control** | `ON` | `decouple-dcim` (`true`), `photos-only-backup` (`toggle-off`) | Decouples `DCIM/Camera` auto-backup (can be toggled off for burst subfolders), restores per-folder backup toggles & badges, and optionally adds *Upload photos only*. |
| **External storage & USB media scanner** | `ON` | `bypass-200mb-limit` (`true`), `custom-scan-roots`, `always-mirror-default` (`false`) | Discovers & mirrors USB OTG / SD card / `Android/media` folders via passthrough MediaStore & SAF, accelerates device-folder SQLite queries, and raises the 200 MiB backup ceiling to 10 GiB. |
| **Timeline folder filter** | `ON` | — | Per-folder allowlist / hide-selected-folders filter for the main Photos timeline with instant grid cache invalidation. |
| **Restore Made for You & creation downloads** | `ON` | — | Restores the Made for You carousel in the Create tab and exports Creations & Stories locally to `Pictures/Google Photos`. |
| **Google Photos toolkit** | `ON` | — | 100% Native Media Toolkit, Storage & Cache Cleaner, Safe Offload, 50k Duplicate Finder, and resumable Batch Export Queue. |
| **Share privacy & EXIF scrubber** | `ON` | — | Strips tracking parameters (`utm_*`, `fbclid`, `gclid`, `si`, `igsh`), losslessly scrubs EXIF/GPS/XMP/IPTC & Motion trailers on outgoing shares, and adds Biometric App Lock & `FLAG_SECURE` Recents Shield. |
| **Remove telemetry & analytics** | `ON` | — | Strips `AD_ID` permission and Primes/Install analytics receivers and disables Firelog/Phenotype/Crashlytics telemetry metadata. |
| **Phenotype flag manager** | `ON` | `apply-curated-presets` (`true`) | In-app Phenotype flag search/override manager with curated UI, AI Search, and Editor presets. |
| **Floating tab bar** | `ON` | `default-mode` (`stock`) | Switches the bottom Floating Menu Bar between **Stock**, **Compact**, and **Minimal** (icon-only) modes. |
| **Story fonts & Memory carousel** | `ON` | — | Preloads Google Sans story fonts for Skottie rendering and enables Memory carousel typography & styling. |
| **AMOLED dark theme** | `ON` | — | Renders dark surfaces in true `#000000` black while keeping light mode untouched. |
| **Auto-download AI models** | `OFF` | `bypass-auto-download` (`false`) | Auto-seeds Gemini Nano, Magic Eraser, and MDD editing models (or exposes manual-only AI & ML Model Manager via bypass). |
| **Custom branding** | `OFF` | `app-name`, `change-icon` (`true`) | Customizes the app label and optionally replaces launcher icons, in-app logos, and pinwheel branding. |

<details>
<summary><b>⚙️ View All Patch Options & Presets</b></summary>

| Patch | Option Key | Default | Values / Notes |
|---|---|---|---|
| **Spoof features** | `default-profile` | `auto` | `auto` (Follows backup quality), `hybrid-4k-ai` (Pixel XL backup + Pixel 10 Pro XL AI), `pixel-xl` (Original quality), `pixel-5` (Storage saver), `original` (Disabled) |
| **External storage & USB media scanner** | `bypass-200mb-limit`, `custom-scan-roots`, `always-mirror-default` | `true`, `""`, `false` | Controls >200 MiB (up to 10 GiB) backup limit lift, custom volume scan roots, and passthrough vs persistent MediaStore mirroring |
| **GmsCore support** | `package-name` | `app.morphe.android.apps.photos` | Presets: `app.morphe.android.apps.photos`, `com.google.android.apps.photos`, `app.morphe.android.apps.photos.clone` (or custom) |
| **DCIM & backup folder control** | `decouple-dcim` | `true` | Enables DCIM subfolder decoupling by default (can be toggled off at patch time or in Morphe Settings for burst-folder cameras) |
| **DCIM & backup folder control** | `photos-only-backup` | `toggle-off` | `toggle-off` (In Morphe Settings, OFF by default), `toggle-on` (In Morphe Settings, ON by default), `disabled` (Stock) |
| **Floating tab bar** | `default-mode` | `stock` | `stock` (Classic text labels), `compact` (Unselected tabs as icons), `icon_only` (Icon only) |
| **Phenotype flag manager** | `apply-curated-presets` | `true` | Automatically applies curated UI, AI Search, and Editor flag bundles on startup (`Boolean`) |
| **Auto-download AI models** | `bypass-auto-download` | `false` | Skips startup auto-downloads & `ModelDownloadManager` overrides while keeping **AI & ML Model Manager** in Morphe Settings (`Boolean`) |
| **Custom branding** | `app-name` | `Morphe Google Photos` | Custom launcher & system app name (`String`) |
| **Custom branding** | `change-icon` | `true` | Replaces launcher icon, in-app logos, and collapsing pinwheel animation (`Boolean`) |

</details>

---

## 🚀 Key Capabilities

### 🔄 Dynamic Backup Spoofing & Exynos Video Fix
* **Auto & Manual Profiles:** Switch between **Auto** (follows your Google Photos backup quality setting), **Pixel XL** (unmetered Original Quality), **Pixel 5** (unmetered Storage Saver), or **Original device** from **Morphe Settings** or at patch time.
* **Bytecode-Level Spoofing:** Injects `invoke-static` hooks directly in smali to bypass Android 12+ reflection blocks on `static final` `Build` fields while excluding video decoders / ExoPlayer to preserve hardware-accelerated playback.
* **Exynos Encoder Guard:** Adjusts `MediaFormat` `max-width` / `max-height` bounds (`ExynosVideoFix`) to prevent video encoding failures on affected Exynos chipsets.

<details>
<summary><b>Details: Video Boost Passthrough for Pixel 8/9 Pro users</b></summary>

Switching the backup profile to **Original device (Disabled)** restores your physical device identity (`Build.MODEL`, `Build.DEVICE`). Genuine Pixel users can upload raw files for server-side **Video Boost** and **Night Sight Video** processing, then switch back to **Pixel XL** to back up the processed output with zero quota usage.
</details>

### 📁 DCIM Decoupling, Timeline Filter & Local Creations
* **DCIM & Backup Folder Control:** Removes forced `DCIM/Camera` auto-backup, restores per-folder backup toggles & upload status badges under **Collections → On this device**, and optionally adds an **Upload photos only** toggle to skip automatic video backup.
* **Timeline Folder Filter:** Show only selected local folders or hide selected folders from the main Photos timeline, with WAL cache invalidation and automatic restart handling when folder rules change.
* **Made for You & Creation Downloads:** Intercepts Creations and Stories and saves them locally to **`Pictures/Google Photos`** with original EXIF capture timestamps instead of triggering cloud-side renders.

### 🎛️ Morphe Control Hub & Crash Diagnostics
* **Material 3 Hub (`Morphe settings`):** Accessible inside Google Photos Settings with OLED/Light adaptive theming, real-time search across settings, and a unified switcher across **Settings**, **Toolkit**, and **Batch Export Queue**.
* **Diagnostics & Session Logs:** Inspect live logs, auto-select the most recent crashed session, attach crash excerpts and Android 11+ `ApplicationExitInfo` diagnostics, and copy/share redacted bug reports.
* **Floating Tab Bar:** Switch bottom navigation styling between **Stock**, **Compact**, and **Minimal** without re-patching.

### 🛠️ Google Photos Toolkit & Safe Batch Export
* **Native Media Toolkit:** Browse and run local media management, deduplication, Safe Offload, and batch planning tools directly inside the app.
* **Resumable Batch Export Queue:** Foreground-service-backed exporter with session ledger recovery, thermal throttling (`ThermalGovernor`), and **Safe Offload** output to **`Pictures/GooglePhotos_Export`** to avoid auto-rebackup loops.
* **Storage & Cache Cleaner:** One-tap cleanup of toolkit thumbnail memory caches and temporary export artifacts.

### 🧪 Phenotype Flag Manager & Optional AI Seeder
* **In-App Flag Manager:** Search, filter, and override Phenotype feature flags without root, apply curated bundles (**Ultra Pixel**, **Modern UI**, **Editor**), or reset all custom overrides to stock.
* **Optional AI / ML Model Seeder (`Auto-download AI models`):** Off by default to respect stock on-demand MDD behavior. When enabled, seeds **Gemini Nano**, **Magic Eraser**, and editing assets with low-tier GPU CPU fallback—or use `bypass-auto-download` for manual seeding inside **Morphe Settings**.

### 🌐 Universal GmsCore / MicroG Integration
* **Non-Root Operation:** Runs without proprietary Google Play Services using configurable package names (`app.morphe.android.apps.photos`, official package, or clone variant).
* **Push, Auth & Dynamic Links:** Spoofs Chime/GNP protobuf application IDs and FIS headers, restores `photos.app.goo.gl` HTTPS redirect resolution, disables Play Store updates when keeping the official package name, and synchronizes high-res account avatars.

---

## ⚠️ Nuances & Server-Side Limitations

<details>
<summary><b>1. Memories / Stories & Made-For-You Creations</b></summary>

Saving creations through Google's cloud renderer triggers server-side processing on Google's backend that bypasses on-device spoofing and consumes Google Drive storage quota.  
**Solution:** Enable **Restore Made for You & creation downloads** so creations export locally to `Pictures/Google Photos` with original EXIF timestamps, allowing them to back up via your spoofed device pipeline.
</details>

<details>
<summary><b>2. Video Boost & Night Sight Video</b></summary>

Google's cloud GPU clusters only process Video Boost uploads for eligible physical Pixel devices. Temporarily set **Backup Storage Profile** to **Original device (Disabled)** in **Morphe Settings** for upload, then switch back after processing completes.
</details>

<details>
<summary><b>3. "Free Up Space" Storage Percentage Display</b></summary>

The percentage displayed on the *"Free up space"* screen measures local device storage usage (`/data` via `StatFs`), not spoofed cloud capacity.
</details>

---

## 🛠️ Building & Verification

```bash
# Run security, fix, SQLite timeline, toolkit, AST bug-finder, Gradle unit tests, lint, and .mpp build
./scripts/check-all.sh

# Fast pure-JDK runtime suites & AST bug-finder (~15s)
./scripts/check-all.sh --quick

# Build .mpp patch bundle and regenerate patches-list.json
./gradlew :patches:buildAndroid generatePatchesList
```

See [COMMANDS.md](COMMANDS.md) for release, ADB deployment, and binding verification workflows.

---

## 🙏 Credits & Acknowledgements

| Project | Author | Contribution |
|---|---|---|
| **[De-Vanced](https://github.com/RookieEnough/De-Vanced)** | [RookieEnough](https://github.com/RookieEnough) | Original foundation and inspiration for Google Photos patching |
| **[GMS-Flags-Reborn](https://github.com/polodarb/GMS-Flags-Reborn)** | [polodarb](https://github.com/polodarb) | In-app Phenotype flag manipulation concepts and flag databases |
| **[XposedPhotosFIX](https://github.com/RevealedSoulEven/XposedPhotosFIX)** | [RevealedSoulEven](https://github.com/RevealedSoulEven) | DCIM and selective folder backup decoupling implementations |
| **[Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit)** | [xob0t](https://github.com/xob0t) | Media management utilities and batch creation tools |
| **[MorpheApp](https://github.com/MorpheApp)** | [Morphe](https://github.com/MorpheApp) | Core patch engine, runtime extensions, and patcher ecosystem |
| **[morphe-patches](https://github.com/kasimeka/morphe-patches)** | [kasimeka](https://github.com/kasimeka) | Native Kotlin/M3 UI direction, Share Privacy / EXIF scrubbing & Safe Offload hardening inspiration, and return-register safety checks |
| **[kazexor-patches](https://github.com/k4z3x0r/kazexor-patches)** | [k4z3x0r](https://github.com/k4z3x0r) | Hybrid 4K + Pixel 10 AI spoofing concept, Telemetry removal, Biometric App Lock / `FLAG_SECURE` Recents shield, and `dexdump -c` verification ideas |
| **[GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner)** | [hmy0901](https://github.com/hmy0901) | Original concept and independent local/USB media scanner patch (`ContentResolver` media bridge, SQLite scanner, >200 MiB bypass) expanded here with SAF picker & `CROSS JOIN` optimizations |
| **[morphe-patches](https://github.com/rushiranpise/morphe-patches)** | [rushiranpise](https://github.com/rushiranpise) | `SystemProperties` spoofing port in `SpoofFeaturesPatch` |

---

## License

This project is licensed under the GNU General Public License v3.0 (GPL-3.0) with Section 7 terms — see [NOTICE](NOTICE) and [LICENSE](LICENSE) in this repository.
