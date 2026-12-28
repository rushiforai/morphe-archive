<div align="center">

<img src="docs/assets/brand/banner.png" alt="GPhotos Ultimate — Stock Google Photos, Unthrottled Sync & 22 Modular Patches" width="100%" />

<p align="center">
  <img src="docs/assets/brand/stores-banner.png" alt="gphotos-ultimate release channels: Morphe Manager, GitHub Releases, Obtainium, Komi Store" width="100%" />
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=GPhotos%20Ultimate"><img src="https://img.shields.io/badge/Morphe%20Manager-Signed%20source-22D3EE?style=for-the-badge" alt="Morphe Manager signed source" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases"><img src="https://img.shields.io/badge/GitHub%20Releases-.mpp%20%2B%20SHA256-8B5CF6?style=for-the-badge" alt="GitHub Releases" /></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.google.android.apps.photos%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fmjyoke1111%2Fgphotos-ultimate%22%2C%22author%22%3A%22mjyoke1111%22%2C%22name%22%3A%22GPhotos%20Ultimate%22%7D"><img src="https://img.shields.io/badge/Obtainium-APK%20tracking-34D399?style=for-the-badge" alt="Add to Obtainium" /></a>
  <a href="https://komistore.app/"><img src="https://img.shields.io/badge/Komi%20Store-GitHub%20releases-0EA5E9?style=for-the-badge" alt="Komi Store" /></a>
  <a href="https://awesome-morphe.pages.dev/"><img src="https://img.shields.io/badge/Awesome%20Morphe-indexed-10B981?style=for-the-badge" alt="Awesome Morphe" /></a>
</p>

> **Published everywhere, automatically.** Every release runs the store fan-out ([`.github/workflows/publish-stores.yml`](.github/workflows/publish-stores.yml)): signed `.mpp` → **Morphe Manager**, **GitHub Releases**, **Awesome Morphe** and **morphe-patches.software**; release APK assets → **Obtainium** and **Komi Store**. Tag push → release → fan-out, no manual publishing step. See [docs/DISTRIBUTION.md](docs/DISTRIBUTION.md).


<br />

<img src="docs/assets/brand/logo.png" alt="GPhotos Ultimate Logo" width="80" height="80" />

# GPhotos Ultimate

**Stock Google Photos by default — unlimited Pixel backup out of the box, 22 modular Morphe patches (<code>8.0.0–8.4.0</code>), Full-Speed Background Network v2, Storage Rescue, Library Power, and >52% leaner code verified end-to-end on real APKs.**

<p>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases/latest"><img src="https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?style=for-the-badge&label=release&color=38BDF8" alt="Latest Release" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases"><img src="https://img.shields.io/github/downloads/mjyoke1111/gphotos-ultimate/total?style=for-the-badge&color=22C55E&label=downloads" alt="Total Downloads" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases/latest"><img src="https://img.shields.io/github/downloads/mjyoke1111/gphotos-ultimate/latest/total?style=for-the-badge&color=10B981&label=latest%20downloads" alt="Latest Release Downloads" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/mjyoke1111/gphotos-ultimate/ci.yml?branch=main&style=for-the-badge&label=CI" alt="CI Status" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-818CF8?style=for-the-badge" alt="GPL-3.0" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/stargazers"><img src="https://img.shields.io/github/stars/mjyoke1111/gphotos-ultimate?style=for-the-badge&color=FBBF24&label=Stars" alt="GitHub Stars" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/network/members"><img src="https://img.shields.io/github/forks/mjyoke1111/gphotos-ultimate?style=for-the-badge&color=38BDF8&label=Forks" alt="GitHub Forks" /></a>
  <a href="#all-22-patches"><img src="https://img.shields.io/badge/Google%20Photos-8.0.0%20%E2%80%93%208.4.0-2DD4BF?style=for-the-badge" alt="Google Photos 8.0.0 - 8.4.0" /></a>
  <a href="#verified-live-on-android-10"><img src="https://img.shields.io/badge/Live%20E2E-48%2F48%20Verified-8B5CF6?style=for-the-badge" alt="48/48 Live E2E Verified" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=GPhotos%20Ultimate">
    <img src=".github/assets/add-to-morphe.svg" alt="Add GPhotos Ultimate to Morphe Manager" height="52" />
  </a>
</p>

<p>
  <a href="https://buymeacoffee.com/mjyoke1111"><img src="https://img.shields.io/badge/Buy%20me%20a%20coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy me a coffee" /></a>
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/"><img src="https://img.shields.io/badge/Interactive%20Site-0F172A?style=for-the-badge&logo=githubpages&logoColor=2DD4BF" alt="Interactive Product Site" /></a>
  <a href="https://github.com/mjyoke1111/mjyoke-morphe-patches"><img src="https://img.shields.io/badge/All--in--One%20Source-mjyoke--morphe--patches-7C3AED?style=for-the-badge" alt="MJYOKE Morphe Patches" /></a>
  <a href="https://github.com/mjyoke1111/x-enhanced"><img src="https://img.shields.io/badge/Sister%20Bundle-X%20Enhanced-0EA5E9?style=for-the-badge" alt="X Enhanced" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/issues"><img src="https://img.shields.io/badge/Report%20a%20Bug-EF4444?style=for-the-badge&logo=github&logoColor=white" alt="Report a Bug" /></a>
</p>

<p>
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/">🌐 Showcase &amp; Simulator</a> &nbsp;&middot;&nbsp;
  <a href="#one-click-install">⚡ 1-Click Install</a> &nbsp;&middot;&nbsp;
  <a href="#why-gphotos-ultimate">🏆 Comparison</a> &nbsp;&middot;&nbsp;
  <a href="#ultimate-engines">⚡ 6 Ultimate Engines</a> &nbsp;&middot;&nbsp;
  <a href="#extreme-optimization-proof">📉 &gt;50% Code Reduction</a> &nbsp;&middot;&nbsp;
  <a href="#all-22-patches">🧩 22 Patches</a> &nbsp;&middot;&nbsp;
  <a href="#verified-live-on-android-10">📱 48/48 E2E</a> &nbsp;&middot;&nbsp;
  <a href="ARCHITECTURE.md">📐 Architecture</a>
</p>

</div>

> **Source &amp; Patch Bundle Only:** GPhotos Ultimate ships auditable GPL-3.0 source code and signed `.mpp` Morphe patch bundles — never pre-patched APKs. Derivative of [`Akash-Sriram/morphe-google-photos`](https://github.com/Akash-Sriram/morphe-google-photos) (`v1.20.0`) and [`RookieEnough/De-Vanced`](https://github.com/RookieEnough/De-Vanced) for the [Morphe](https://morphe.software) engine.

---

<a id="one-click-install"></a>
## ⚡ Install in Three Steps (Non-Root &amp; Root)

1. **Add Source to Morphe Manager** — Tap **[Add to Morphe Manager](https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=GPhotos%20Ultimate)** (or paste `https://mjyoke1111.github.io/gphotos-ultimate/patches-bundle.json` inside **Morphe Manager → Settings → Sources → Add GitHub repo: `mjyoke1111/gphotos-ultimate`**).
2. **Select Stock Google Photos &amp; Patches** — Target Google Photos `8.0.0.1011730683` through `8.4.0`. Core backup, GmsCore, toolkit, privacy, and USB scanning defaults stay enabled; toggle any of the **6 opt-in Ultimate patches** (`Full-Speed Background Network`, `Backup Health & Pipeline Ledger`, `Storage Rescue Planner`, `Library Power`, `Comfort & Cleanup`, `Flag Snapshots & Diff`) or install them all cleanly.
3. **Install &amp; Verify Checksums** — Install alongside **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** (`7.5.0`, non-root) or disable `GmsCore support` for rooted native Play Services, then open **Google Photos → Settings → Morphe Settings**. Every release ships `SHA256SUMS` and GitHub build provenance:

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
| **Backup Health &amp; SQLite Pipeline Ledger** | ❌ | ❌ | ❌ | ✅ **Error classifier + SQLite/spoof/GmsCore/Doze self-check** |
| **Storage Rescue v1 (dry-run audit)** | ❌ | ❌ | ❌ | ✅ **Zero-mutation quota &amp; space planner + keep-days/RAW skip** |
| **Library Power v1 (views, drift &amp; export)** | ❌ | ❌ | ❌ | ✅ **Smart Views, &gt;24h date-drift check, `manifest_version: 1` JSON** |
| **Comfort Declutter &amp; Flag Snapshots** | ❌ Forced upsells | ❌ | Raw flags | ✅ **7 declutter cards + JSON diff/import/export rollback** |
| **Dual-APK real emulator E2E proof** | First-party | ❌ Rare | Build-only CI | ✅ **48/48 Android 10 E2E (`8.0.0` + `8.3.0`) · 0 crashes** |

### Three non-negotiable commitments

| Commitment | What it means in practice |
|---|---|
| **Stock-first** | Install it and Google Photos behaves like stock. Only the invisible backup plumbing is default-on; every Ultimate engine ships **OFF**. |
| **Live &amp; reversible** | Toggle any engine or setting live inside **Photos → Settings → Morphe Settings** — zero re-patching, zero data migration. |
| **Honest telemetry** | Every counter shown on screen comes from real device state (kernel `TrafficStats`, read-only Photos SQLite, `PowerManager`, `PackageManager`). Zero synthetic metrics. |

---

<a id="ultimate-engines"></a>
## ⚡ The 6 Opt-In Ultimate Engines (+ Full 16 MGP Core)

| Engine / Feature Set | What It Delivers | Default |
|---|---|---:|
| **Full-Speed Background Network v2** | Non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` service (`FullSpeedNetworkService`), `WIFI_MODE_FULL_LOW_LATENCY` / `HIGH_PERF` + bounded `PARTIAL_WAKE_LOCK`, **1h / 3h Timed Boost**, interactive **"Stop Boost"** notification action, overnight schedule window, Wi-Fi/charging guards, `ThermalGovernor` thermal cut-out (`≥46 °C` pause / `&lt;42 °C` resume), Android 15–16 `onTimeout` graceful standby, and real `TrafficStats` metering. | `OFF` |
| **Backup Health &amp; Pipeline Ledger** | Classified backup-error console (`Identity · Account · Quota · Permission · Network · Server`) backed by `MORPHE_BACKUP` logs, plus read-only self-check verifying active spoof profile, GmsCore binding, Toolkit bindings, Doze status, and SQLite (`gphotos*.db`) local vs. cloud counts. | `OFF` |
| **Storage Rescue Planner v1** | Strictly read-only dry-run quota &amp; verified space planner over `MediaStore` + read-only `gphotos*.db`: estimates Storage Saver savings, protects `RAW / HEIC / Motion Photos` and optional videos, enforces a fail-closed `Keep recent originals` (`7d` / `30d` / `90d` / `Forever`) floor, and copies a structured report with zero mutations. | `OFF` |
| **Library Power v1** | On-demand local library audit: Smart Library Views (Screenshots, Messaging Media, Large Videos, Local-Only Unbacked-Up), `&gt;24h` capture-date drift preview across camera/WhatsApp filenames and cached Takeout `.json` sidecars, and atomic `manifest_version: 1` Immich/PhotoPrism JSON export. | `OFF` |
| **Comfort &amp; Cleanup** | Seven independent, reversible Phenotype declutter switches (Memories Explore lane, Photo Puzzle card, Create hero banner, suggestion chips, Made-For-You promo shelf, Google One avatar ring, Gemini blue aura ring) with 1-tap reset. | `OFF` |
| **Flag Snapshots &amp; Diff** | Timestamped JSON backups of Phenotype overrides, live risk-tiered diffs (`Safe UI` · `Feature Gate` · `High Impact`), validated clipboard JSON import/export, and 1-tap experiment rollback. | `OFF` |
| **Full 16 MGP Core (`8.0.0–8.4.0`)** | Live-switchable Pixel XL / Pixel 5 / Original Device spoofing + Exynos encoder fix, decoupled DCIM &amp; upload-photos-only toggle, timeline folder filter, local Creation exporter, Native Media Toolkit v3.3.0, USB/SAF `&gt;200 MB` media scanner, share link &amp; lossless EXIF/GPS scrubber, telemetry stripping, AMOLED black theme, AI model seeding, and GmsCore support. | Stock MGP |

---

<a id="extreme-optimization-proof"></a>
## 📉 Extreme Optimization Proof (`&gt;50%` Code Reduction, Zero Lost Features)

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

| Morphe Settings Hub | Speed Schedule &amp; Guards | Full-Speed Boost Active | Pipeline &amp; Storage Ledger |
| :---: | :---: | :---: | :---: |
| <img src="docs/assets/screenshots/emu-02-settings-top.png" width="210" alt="Morphe Settings Hub" /> | <img src="docs/assets/screenshots/emu-03-schedule-dialog.png" width="210" alt="Speed Schedule Dialog" /> | <img src="docs/assets/screenshots/emu-04-settings-active.png" width="210" alt="Full-Speed Active" /> | <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" width="210" alt="Pipeline Ledger" /> |
| **Comfort &amp; Cleanup (7 Filters)** | **Flag Snapshots &amp; Diff** | **Storage Rescue v1 Planner** | **Library Power v1 + Manifest** |
| <img src="docs/assets/screenshots/emu-06-comfort.png" width="210" alt="Comfort & Cleanup" /> | <img src="docs/assets/screenshots/emu-07-flag-snapshots.png" width="210" alt="Flag Snapshots" /> | <img src="docs/assets/screenshots/emu-08-storage-rescue.png" width="210" alt="Storage Rescue v1" /> | <img src="docs/assets/screenshots/emu-09-library-power.png" width="210" alt="Library Power v1" /> |

<p align="center">
  <img src="docs/assets/brand/poster.png" alt="GPhotos Ultimate Three-Layer Architecture & Verification Poster" width="100%" />
</p>

---

<a id="all-22-patches"></a>
## 🧩 All 22 Modular Patches

<!-- PATCHES_START -->
Currently **`22` patches** across **1 package** — full details and options in [**`PATCHES.md`**](PATCHES.md). · **v1.3.2** (`main`)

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

## 🗂 MJYOKE Morphe Ecosystem &amp; Documentation

| Project | Scope | Latest | Link |
|---|---|---|---|
| **GPhotos Ultimate** *(this repo)* | Modular **22-patch** bundle for Google Photos (`8.0.0–8.4.0`) | [`v1.2.1`](https://github.com/mjyoke1111/gphotos-ultimate/releases/latest) | [`mjyoke1111/gphotos-ultimate`](https://github.com/mjyoke1111/gphotos-ultimate) · [Homepage](https://mjyoke1111.github.io/gphotos-ultimate/) |
| **X Enhanced** | Focused **79-patch** bundle for X (`12.48.1–12.51.0-prod.01`) | [`v4.2.0`](https://github.com/mjyoke1111/x-enhanced/releases/latest) | [`mjyoke1111/x-enhanced`](https://github.com/mjyoke1111/x-enhanced) · [Homepage](https://mjyoke1111.github.io/x-enhanced/) |
| **MJYOKE Morphe Patches** | Unified **101-patch** 1-tap source bundling both GPhotos Ultimate &amp; X Enhanced | [`v4.3.0`](https://github.com/mjyoke1111/mjyoke-morphe-patches/releases/latest) | [`mjyoke1111/mjyoke-morphe-patches`](https://github.com/mjyoke1111/mjyoke-morphe-patches) · [Homepage](https://mjyoke1111.github.io/mjyoke-morphe-patches/) |

- **[Interactive Showcase &amp; Full-Speed Simulator](https://mjyoke1111.github.io/gphotos-ultimate/)** — Live Morphe setup, filterable 22-patch index, simulator &amp; lightbox.
- **[ARCHITECTURE.md](ARCHITECTURE.md)** — Three-layer Kotlin/Java/Toolkit architecture, fingerprint risk map &amp; invariants.
- **[docs/TESTING.md](docs/TESTING.md)** · **[docs/STATUS.md](docs/STATUS.md)** · **[COMMANDS.md](COMMANDS.md)** — Verification ledger, reproducible Colab E2E guide, and commands runbook.
- **[docs/RELEASING.md](docs/RELEASING.md)** · **[SECURITY.md](SECURITY.md)** · **[CONTRIBUTING.md](CONTRIBUTING.md)** · **[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)** · **[NOTICE.md](NOTICE.md)** — Dual-channel `semantic-release`, trust boundaries, and upstream attributions.

## Support

<p align="center">
  If <strong>GPhotos Ultimate</strong> saves you time, consider supporting ongoing development:
</p>
<p align="center">
  <a href="https://buymeacoffee.com/mjyoke1111" target="_blank" rel="noopener noreferrer">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="48">
  </a>
</p>
