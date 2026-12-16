<p align="center">
  <img src="docs/assets/brand/banner.png" alt="GPhotos Ultimate — Stock Google Photos, Unthrottled Sync & 22 Modular Patches" width="100%" />
</p>

<h1 align="center">GPhotos Ultimate</h1>

<p align="center">
  <b>Stock Google Photos by default — unlimited Pixel backup out of the box, 22 modular Morphe patches (<code>8.0.0–8.4.0</code>), Full-Speed Background Network v2, Storage Rescue, Library Power, and >52% leaner code verified end-to-end on real APKs.</b>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=G%20Photos%20Ultimate"><img src="https://img.shields.io/badge/Add%20to%20Morphe%20Manager-2DD4BF?style=for-the-badge&logo=android&logoColor=042F2E" alt="Add to Morphe Manager" /></a>
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/"><img src="https://img.shields.io/badge/Interactive%20Site-0F172A?style=for-the-badge&logo=githubpages&logoColor=2DD4BF" alt="Interactive Product Site" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases/latest"><img src="https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?style=for-the-badge&color=38BDF8" alt="Latest Release" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/mjyoke1111/gphotos-ultimate/ci.yml?branch=main&style=for-the-badge&label=CI" alt="CI Status" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-818CF8?style=for-the-badge" alt="GPL-3.0" /></a>
  <a href="https://buymeacoffee.com/mjyoke1111"><img src="https://img.shields.io/badge/Buy%20me%20a%20coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy me a coffee" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases"><img src="https://img.shields.io/github/downloads/mjyoke1111/gphotos-ultimate/total?style=for-the-badge&color=22C55E&label=Total%20Downloads" alt="Total Downloads"></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/stargazers"><img src="https://img.shields.io/github/stars/mjyoke1111/gphotos-ultimate?style=for-the-badge&color=FBBF24&label=Stars" alt="GitHub Stars"></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/network/members"><img src="https://img.shields.io/github/forks/mjyoke1111/gphotos-ultimate?style=for-the-badge&color=38BDF8&label=Forks" alt="GitHub Forks"></a>
</p>

<p align="center">
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/">🌐 Showcase &amp; Simulator</a> ·
  <a href="#one-click-install">⚡ 1-Click Install</a> ·
  <a href="#why-gphotos-ultimate">🏆 Comparison</a> ·
  <a href="#extreme-optimization-proof">📉 &gt;50% Code Reduction</a> ·
  <a href="#all-22-patches">🧩 22 Patches</a> ·
  <a href="#verified-live-on-android-10">📱 48/48 E2E</a> ·
  <a href="ARCHITECTURE.md">📐 Architecture</a>
</p>

> **Source & Patch Bundle Only:** GPhotos Ultimate ships auditable source code and signed `.mpp` Morphe patch bundles — never pre-patched APKs. Derivative of [`Akash-Sriram/morphe-google-photos`](https://github.com/Akash-Sriram/morphe-google-photos) (`v1.20.0`) and [`RookieEnough/De-Vanced`](https://github.com/RookieEnough/De-Vanced) for the [Morphe](https://morphe.software) engine.

---

<a id="one-click-install"></a>
## ⚡ Install in Three Steps (Non-Root & Root)

1. **Add Source to Morphe Manager** — Tap **[Add to Morphe Manager](https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=G%20Photos%20Ultimate)** (or paste `https://mjyoke1111.github.io/gphotos-ultimate/patches-bundle.json` inside **Morphe Manager → Settings → Sources → Add GitHub repo: `mjyoke1111/gphotos-ultimate`**).
2. **Select Stock Google Photos & Patches** — Target Google Photos `8.0.0.1011730683` through `8.4.0`. Core backup, GmsCore, toolkit, privacy, and USB scanning defaults stay enabled; toggle any of the **6 opt-in Ultimate patches** (`Full-Speed Background Network`, `Backup Health & Pipeline Ledger`, `Storage Rescue Planner`, `Library Power`, `Comfort & Cleanup`, `Flag Snapshots & Diff`) or install them all cleanly.
3. **Install & Verify Checksums** — Install alongside MicroG-RE `7.5.0` (`app.revanced.android.gms`) for non-root devices, then open **Google Photos → Settings → Morphe Settings**. Every release ships `SHA256SUMS` and GitHub build provenance:

```bash
curl -fsSLO https://github.com/mjyoke1111/gphotos-ultimate/releases/download/v1.2.1/patches-1.2.1.mpp
curl -fsSLO https://github.com/mjyoke1111/gphotos-ultimate/releases/download/v1.2.1/SHA256SUMS
sha256sum -c SHA256SUMS
gh attestation verify patches-1.2.1.mpp --repo mjyoke1111/gphotos-ultimate
```

---

<a id="why-gphotos-ultimate"></a>
## 🏆 Why GPhotos Ultimate Outperforms Every Offering

| Capability | Stock Photos | Legacy ReVanced Forks | Upstream MGP (`v1.20.0`) | **GPhotos Ultimate** |
|---|:---:|:---:|:---:|:---:|
| **Modular 22-patch bundle (`8.0.0–8.4.0`)** | — | ❌ Monolithic / stale | ✅ 16 patches | ✅ **Full 16 MGP + 6 Ultimate patches** |
| **Unlimited Pixel XL / Pixel 5 backup spoof** | ❌ | Single spoof | ✅ | ✅ **Auto + per-mode Pixel XL / Pixel 5** |
| **Stock-first opt-in guarantee** | — | ❌ Forced flags | Mostly | ✅ **All 6 Ultimate engines OFF until toggled** |
| **Background Full-Speed Network v2** | ❌ Doze-throttled | ❌ | ❌ | ✅ **DataSync FGS + 1h/3h Timed Boost + Window + Thermal Guard** |
| **Backup Health & SQLite Pipeline Ledger** | ❌ | ❌ | ❌ | ✅ **Error classifier + SQLite/spoof/GmsCore/Doze self-check** |
| **Storage Rescue v1 (dry-run audit)** | ❌ | ❌ | ❌ | ✅ **Zero-mutation quota & space planner + keep-days/RAW skip** |
| **Library Power v1 (views, drift & export)** | ❌ | ❌ | ❌ | ✅ **Smart Views, >24h date-drift check, `manifest_version: 1` JSON** |
| **Comfort Declutter & Flag Snapshots** | ❌ Forced upsells | ❌ | Raw flags | ✅ **7 declutter cards + JSON diff/import/export rollback** |
| **Dual-APK real emulator E2E proof** | First-party | ❌ Rare | Build-only CI | ✅ **48/48 Android 10 E2E (`8.0.0` + `8.3.0`) · 0 crashes** |

---

<a id="extreme-optimization-proof"></a>
## 📉 Extreme Optimization Proof (`>50%` Code Reduction, Zero Lost Features)

The entire repository underwent systemic consolidation (`SharedExtensionPatch`, `BindingHelpers.kt`, `MorpheUiPrimitives.java`, `LocalLibraryIndex.java`, `ToolkitAligner.java`, unified `scripts/e2e/colab_e2e.py`, and streamlined static site/CI) while preserving every single one of the **22 patches**, option keys, Material 3 dialogs, and E2E assertions:

| Metric | Baseline (`c68bdb0`) | Final Optimized | Reduction |
|---|---:|---:|---:|
| **Source code files** (`.java,.kt,.kts,.py,.sh,.html,.js,.css`) | `230` | **`168`** | **`-27.0%` files** |
| **Source code total lines** | `87,855 L` | **`39,606 L`** | **`-54.92%`** |
| **Source code non-blank/non-comment SLOC** | `73,158 S` | **`34,711 S`** | **`-52.55%`** |
| **Source + XML total lines** | `93,040 L` | **`42,211 L`** | **`-54.63%`** |
| **Source + XML SLOC** | `78,335 S` | **`37,308 S`** | **`-52.37%`** |
| **Colab E2E harnesses** | `3` scripts (`2,636 L`) | **`1` unified script (`402 L`)** | **`-84.7%`** |

---

<a id="verified-live-on-android-10"></a>
## 📱 Live Android 10 Emulator Screenshots (`48 / 48` Verified)

Captured automatically from patched Google Photos APKs running alongside MicroG-RE `7.5.0` on Android 10 (`API 29`, real seeded `MediaStore` media):

| Morphe Settings Hub | Speed Schedule & Guards | Full-Speed Boost Active | Pipeline & Storage Ledger |
| :---: | :---: | :---: | :---: |
| <img src="docs/assets/screenshots/emu-02-settings-top.png" width="210" alt="Morphe Settings Hub" /> | <img src="docs/assets/screenshots/emu-03-schedule-dialog.png" width="210" alt="Speed Schedule Dialog" /> | <img src="docs/assets/screenshots/emu-04-settings-active.png" width="210" alt="Full-Speed Active" /> | <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" width="210" alt="Pipeline Ledger" /> |
| **Comfort & Cleanup (7 Filters)** | **Flag Snapshots & Diff** | **Storage Rescue v1 Planner** | **Library Power v1 + Manifest** |
| <img src="docs/assets/screenshots/emu-06-comfort.png" width="210" alt="Comfort & Cleanup" /> | <img src="docs/assets/screenshots/emu-07-flag-snapshots.png" width="210" alt="Flag Snapshots" /> | <img src="docs/assets/screenshots/emu-08-storage-rescue.png" width="210" alt="Storage Rescue v1" /> | <img src="docs/assets/screenshots/emu-09-library-power.png" width="210" alt="Library Power v1" /> |

<p align="center">
  <img src="docs/assets/brand/poster.png" alt="GPhotos Ultimate Three-Layer Architecture & Verification Poster" width="100%" />
</p>

---

<a id="all-22-patches"></a>
## 🧩 All 22 Modular Patches

<!-- PATCHES_START -->
Currently **`22` patches** across **1 package** — full details and options in [**`PATCHES.md`**](PATCHES.md). · **v1.2.1** (`main`)

| # | App | Patches | Versions | Package |
|---:|---|---:|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 22 | `8.3.0.1032258758`, `8.0.0.1011730683` (stable)<br><sub>+ 9 experimental (`8.1`–`8.4`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

---

## 🧪 End-to-End Verification Ledger

| Gate | Command / Harness | Latest Result |
|---|---|---|
| **Offline regression suites** | `sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh` | **499 / 499 passed** (`193` security, `122` fix + `5` SQLite timeline assertions, `179` Ultimate checks) |
| **Gradle JUnit + R8 + AnimalSniffer** | `./gradlew :patches:check :extensions:shared:library:testDebugUnitTest :patches:buildAndroid generatePatchesList` | **BUILD SUCCESSFUL** (`17 / 17` JUnit tests across `PonytailGPhotosAuditTest` + `BytecodeAndGmsTests`, `minApiLevel 26`, `patches-1.2.1.mpp` = `4,050,524 B`) |
| **Real stock APK bindings** | `MORPHE_CLI=... bash scripts/verify-bindings.sh patches-*.mpp stock_apks/*.apk` | **100% bound, 0 warnings/errors** on both `8.0.0.1011730683` and `8.3.0.1032258758` |
| **Android 10 Dual-Build Live E2E** | `colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e.py` | **48 / 48 passed** (`24 / 24` on `8.0.0.1011730683`, `24 / 24` on `8.3.0.1032258758`, **0 crashes**) |

---

## 📚 Documentation & Support

- **[Interactive Showcase & Full-Speed Simulator](https://mjyoke1111.github.io/gphotos-ultimate/)** — Live Morphe setup, filterable 22-patch index, simulator & lightbox.
- **[ARCHITECTURE.md](ARCHITECTURE.md)** — Three-layer Kotlin/Java/Toolkit architecture, fingerprint risk map & invariants.
- **[docs/TESTING.md](docs/TESTING.md)** · **[docs/STATUS.md](docs/STATUS.md)** · **[COMMANDS.md](COMMANDS.md)** — Verification ledger, reproducible Colab E2E guide, and commands runbook.
- **[docs/RELEASING.md](docs/RELEASING.md)** · **[SECURITY.md](SECURITY.md)** · **[CONTRIBUTING.md](CONTRIBUTING.md)** · **[NOTICE.md](NOTICE.md)** — Dual-channel `semantic-release`, trust boundaries, and upstream attributions.


## Support

<p align="center">
  If <strong>GPhotos Ultimate</strong> saves you time, consider supporting ongoing development:
</p>
<p align="center">
  <a href="https://buymeacoffee.com/mjyoke1111" target="_blank" rel="noopener noreferrer">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="48">
  </a>
</p>
