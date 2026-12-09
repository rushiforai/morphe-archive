<div align="center">

<img src="docs/assets/brand/banner.png" alt="GPhotos Ultimate — Morphe patch bundle for Google Photos" width="100%" />

<br />

# GPhotos Ultimate

**Stock Google Photos by default. Unlimited backup out of the box. Every power tool opt-in, live, reversible.**

<p>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/mjyoke1111/gphotos-ultimate/ci.yml?branch=main&style=flat-square&label=CI" alt="CI Status" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases/latest"><img src="https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?style=flat-square&label=release&color=0ea5e9" alt="Latest Release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-22c55e?style=flat-square" alt="License: GPL-3.0" /></a>
  <a href="#-supported-google-photos-versions"><img src="https://img.shields.io/badge/Google%20Photos-8.0.0%20%E2%80%93%208.3.0-2dd4bf?style=flat-square" alt="Supported Google Photos 8.0.0 - 8.3.0" /></a>
  <a href="#-verification--what-it-works-means-here"><img src="https://img.shields.io/badge/live%20E2E-48%2F48%20(8.0%20%2B%208.3)-8b5cf6?style=flat-square" alt="Live Emulator E2E 48/48 Passing" /></a>
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/"><img src="https://img.shields.io/badge/project%20site-live-f59e0b?style=flat-square" alt="Live Project Site" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&amp;name=GPhotos%20Ultimate">
    <img src=".github/assets/add-to-morphe.svg" alt="Add GPhotos Ultimate to Morphe Manager" height="44" />
  </a>
</p>

<p>
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/"><b>Interactive Project Site &amp; Simulator</b></a> &nbsp;&middot;&nbsp;
  <a href="#-install--three-steps-zero-setup">Install</a> &nbsp;&middot;&nbsp;
  <a href="#-the-ultimate-engine">Features</a> &nbsp;&middot;&nbsp;
  <a href="#-live-screenshots">Screenshots</a> &nbsp;&middot;&nbsp;
  <a href="#-architecture">Architecture</a> &nbsp;&middot;&nbsp;
  <a href="#-verification--what-it-works-means-here">Verification</a> &nbsp;&middot;&nbsp;
  <a href="#-honest-shipped-vs-planned">Roadmap</a> &nbsp;&middot;&nbsp;
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/discussions">Discussions</a>
</p>

</div>

---

## Why GPhotos Ultimate

[Morphe Google Photos (MGP)](https://github.com/Akash-Sriram/morphe-google-photos) solved the hard part: unmetered Pixel backup, decoupled DCIM, non-root GmsCore support, and a native Material 3 settings screen inside Google Photos. **GPhotos Ultimate** keeps **100% of MGP intact** and adds the daily-driver engine power users actually need — unthrottled background transfers on a schedule, honest backup diagnostics & local SQLite ledger, reversible UI decluttering, and safe flag snapshots — all behind live toggles that change nothing until you flip them.

| Capability | Stock Photos | Upstream MGP | **GPhotos Ultimate** |
|---|:---:|:---:|:---:|
| Unlimited 0-byte Pixel XL / Pixel 5 backup profiles + Auto-Sync | ❌ | ✅ | ✅ |
| Decoupled DCIM, per-folder backup, timeline filter, AMOLED, MicroG-RE, Toolkit | ❌ | ✅ | ✅ |
| **Full-Speed Background Network v2** (DataSync FGS, 1h/3h Timed Boost, Stop Boost action, schedule, peak speed, thermal cut-out) | ❌ | ❌ | ✅ (`OFF` by default) |
| **Backup Health & Pipeline Ledger** (classified `MORPHE_BACKUP` console + read-only SQLite audit) | ❌ | ❌ | ✅ (`OFF` by default) |
| **Storage Rescue v1** (safe dry-run quota & verified space planner, keep-recent-originals floor, zero mutations) | ❌ | ❌ | ✅ (`OFF` by default) |
| **Library Power v1** (smart local views, filename/Takeout date-drift preview, Immich/PhotoPrism v1 JSON manifest) | ❌ | ❌ | ✅ (`OFF` by default) |
| **Comfort & Cleanup** (7 reversible Phenotype declutter filters + 1-tap reset) | ❌ | ❌ | ✅ (`OFF` by default) |
| **Flag Snapshots & Diff** (JSON backups, risk tiers, clipboard import/export, 1-tap rollback) | ❌ | ❌ | ✅ |
| Dual-version live Android emulator E2E (`8.0.0` + `8.3.0`) + SLSA provenance + `SHA256SUMS` | — | — | ✅ (`48 / 48` passing) |

### Three non-negotiable commitments

| Commitment | What it means in practice |
|---|---|
| **Stock-first** | Install it and Google Photos behaves like stock. Only the invisible backup plumbing is default-on. Every Ultimate section ships **OFF**. |
| **Live & reversible** | Every setting toggles live inside *Photos → Settings → Morphe Settings*. No re-patch, no data migration. Turning a toggle off removes its override cleanly. |
| **Honest telemetry** | Every number shown on screen comes from real device state (kernel `TrafficStats`, read-only Photos SQLite, `PowerManager`, `PackageManager`). Zero synthetic metrics, zero claims for unshipped features. |

---

## 🚀 Install — Three Steps, Zero Setup

1. **Add the source** — tap **[Add to Morphe](https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=GPhotos%20Ultimate)** on your phone, or paste `mjyoke1111/gphotos-ultimate` into *Morphe Manager → Sources → Add Remote*.
2. **Patch & install** — pick a supported Google Photos APK (`8.0.0.1011730683` stable anchor, or `8.1`–`8.3` experimental), keep the safe defaults (`Morphe Core`, `AMOLED dark theme`, `GmsCore support`), and install.
3. **Sign in & back up** — install **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** (**no root required**), sign into your Google account, and let Photos back up through the Pixel pipeline at **0 bytes quota**. Open *Photos → Settings → Morphe Settings* whenever you want the Ultimate controls.

<details>
<summary><b>What "zero setup" means — and MicroG note</b></summary>

* The default profile spoofs a **Pixel XL** identity for unmetered Original Quality backup. This is the only always-on behavior beyond stock.
* Every Ultimate section (`Full-Speed Background Network`, `Backup Health`, `Storage Rescue`, `Library Power`, `Comfort & Cleanup`, `Flag Snapshots`) is **opt-in, default OFF**, and toggles live without re-patching.
* **MicroG requirement:** Use **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** for non-root installs. Rooted installs with native Google Play Services can disable the `GmsCore support` patch before patching.

</details>

---

## ⚡ The Ultimate Engine

| Section | What it does | Default |
|---|---|:---:|
| **Full-Speed Background Network v2** | Non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` priority, high-performance / low-latency Wi-Fi lock, and bounded CPU WakeLock so uploads and downloads stay fast when Google Photos is unfocused or the screen is off — with one-tap **Timed Boost (`1h` / `3h`)**, an interactive **"Stop Boost" notification action**, overnight/custom schedule window, Wi-Fi & charging guards, `AlarmManager` boundary transitions, live & peak `TrafficStats` metering, Android 15–16 `onTimeout` safety, and automatic thermal cut-out. | `OFF` |
| **Backup Health** | Classified backup-error console (`Identity` · `Account` · `Quota` · `Permission` · `Network` · `Server`) backed directly by the real `MORPHE_BACKUP` diagnostic log ring buffer, with category counts and one-tap copy. | `OFF` |
| **Pipeline & Storage Ledger** | On-device self-check verifying the active spoof profile, GmsCore detection, patch-time Toolkit bindings, Doze exemption, and real cloud vs. local item counts from read-only Photos SQLite (`gphotos*.db`). | `OFF` (read-only) |
| **Storage Rescue v1 (Dry-Run Planner)** | Strictly read-only quota & space planner scanning real local `MediaStore` media and read-only `gphotos*.db`: computes clearly labelled `estimated` Storage Saver savings, protects `RAW / HEIC / Motion Photos` and optional videos, enforces a fail-closed `Keep recent originals` (`7d` / `30d` / `90d` / `Forever`) floor, and copies a structured dry-run report — zero files modified or deleted. | `OFF` |
| **Library Power v1 (Audit & Manifest)** | Strictly read-only local library intelligence (zero scanning until enabled): Smart Library Views (Screenshots, Messaging Media, Large Videos, Local-Only Unbacked-Up), >24h capture-date drift preview from Pixel/Camera/WhatsApp/Screenshot filenames and directory-cached Takeout `.json` sidecars, and atomic `manifest_version: 1` Immich/PhotoPrism JSON export to app-private storage. | `OFF` |
| **Comfort & Cleanup** | Seven independent, reversible Phenotype declutter filters in a dedicated Material 3 sheet: Memories Explore lane, Photo Puzzle card, Create hero banner, suggestion chips, Made-For-You promo shelf, Google One avatar ring, and Gemini blue aura ring. | `OFF` |
| **Flag Snapshots & Diff** | Captures timestamped JSON snapshots of your Phenotype overrides, computes live diffs with risk tiers (`Safe UI` · `Feature Gate` · `High Impact`), supports validated clipboard JSON export & import, and rolls back in one tap after any experiment. | — |
| **100% MGP Core** | Live-switchable Pixel XL / Pixel 5 / Original Device profiles with auto-sync, Video Boost passthrough, decoupled DCIM & per-folder backup toggles, timeline folder filter, creation interception, on-device AI model seeding, AMOLED dark theme, GmsCore support, and embedded Google-Photos-Toolkit. | as upstream |

<details>
<summary><b>Deep dive: how Full-Speed Background Network eliminates Android throttling</b></summary>

When Google Photos leaves the foreground, Android demotes the process out of foreground priority, engages Doze network throttling, and drops the Wi-Fi radio into power-save mode — turning a 2 GB library backup into a trickle unless you keep the screen awake.

When enabled, GPhotos Ultimate:

1. Promotes Google Photos via a **non-exported `FOREGROUND_SERVICE_TYPE_DATA_SYNC` service** (`FullSpeedNetworkService`), using foreground `startService()` with an `IllegalStateException` fallback to `startForegroundService()`, `START_NOT_STICKY` semantics, and Android 15 `onTimeout` graceful standby — preventing Android 8–15 `RemoteServiceException` crashes.
2. Acquires `WIFI_MODE_FULL_LOW_LATENCY` (API 29+) / `WIFI_MODE_FULL_HIGH_PERF` plus a **bounded `PARTIAL_WAKE_LOCK`** slice renewed only while guards and thermals remain healthy.
3. Arms an **`AlarmManager` transition alarm** (`FullSpeedScheduleReceiver`, non-exported) for schedule window boundaries — including overnight wrap-around windows like `23:00 – 07:00` — and re-arms cleanly across cold launches.
4. Monitors device thermals through **`ThermalGovernor`** and automatically releases locks at battery ≥ 46 °C or OS critical thermal status, resuming cleanly once cooled below 42 °C.
5. Displays **real kernel UID counters** (`TrafficStats.getUidTxBytes` / `getUidRxBytes`) in both the live monochrome notification (`id=49102`) and the settings sheet.

Try the interactive schedule & thermal simulator on the **[live project site](https://mjyoke1111.github.io/gphotos-ultimate/#simulator)**, or read [docs/specs/full-speed-network.md](docs/specs/full-speed-network.md).

</details>

---

## 📸 Live Screenshots

Every screen below is captured directly from **`v1.1.0`** running on Google Photos with **Morphe MicroG-RE 7.5.0** and real seeded `MediaStore` fixtures in our automated Android 10 emulator end-to-end suite — zero mockups.

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-02-settings-top.png" alt="Morphe Settings v1.1.0 — Ultimate sections" width="100%" /><br />
      <sub><b>Morphe Settings Hub (v1.1.0)</b><br />Live status chips, Backup, Full-Speed &amp; Health</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-03-schedule-dialog.png" alt="Full-Speed v2 Timed Boost 1h/3h, schedule and guards" width="100%" /><br />
      <sub><b>Full-Speed v2 &amp; Timed Boost</b><br />Boost 1h/3h chips, pickers, presets &amp; peak telemetry</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-04-settings-active.png" alt="Full-Speed active — live Boost chip and monochrome status bar icon" width="100%" /><br />
      <sub><b>Timed Boost Active</b><br />Live <code>Boost 1h</code> chip &amp; monochrome DataSync icon</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-05-pipeline-ledger.png" alt="Backup pipeline and storage ledger self-check" width="100%" /><br />
      <sub><b>Pipeline &amp; Storage Ledger</b><br />Spoof profile, SQLite counts, GmsCore &amp; bindings</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-08-storage-rescue.png" alt="Storage Rescue v1 dry-run quota and space planner" width="100%" /><br />
      <sub><b>Storage Rescue v1</b><br />Dry-run quota estimate, keep-days floor &amp; skip lists</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-09-library-power.png" alt="Library Power v1 smart views, date-drift preview and manifest export" width="100%" /><br />
      <sub><b>Library Power v1</b><br />Smart views, &gt;24h date drift &amp; v1 JSON manifest</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-06-comfort.png" alt="Comfort &amp; Cleanup declutter filters" width="100%" /><br />
      <sub><b>Comfort &amp; Cleanup</b><br />7 independent, reversible declutter switches</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/emu-07-flag-snapshots.png" alt="Flag snapshots, diff, clipboard import and one-tap restore" width="100%" /><br />
      <sub><b>Flag Snapshots &amp; Import</b><br />JSON backups, clipboard import, diff &amp; rollback</sub>
    </td>
  </tr>
</table>

---

## 🏗 Architecture

<div align="center">
  <img src="docs/assets/brand/poster.png" alt="GPhotos Ultimate — Three-layer architecture and verification summary" width="100%" />
</div>

<p align="center"><sub>Three-layer modular design: Patch-Time Kotlin bindings → Injected Material 3 runtime (<code>shared.mpe</code>) → Native Toolkit &amp; 4-step symbol resolver ladder. Full engineering reference: <a href="ARCHITECTURE.md">ARCHITECTURE.md</a>.</sub></p>

---

## 🎯 Supported Google Photos Versions

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/mjyoke1111/gphotos-ultimate/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 4 | `8.0.0.1011730683` (stable)<br><sub>+ 7 experimental (`8.1`–`8.3`)</sub> | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
<!-- PATCHES_END -->

<details>
<summary><b>All targeted builds (8.0.0 stable anchor → 8.3.0 latest)</b></summary>

| Version | Tier | Verification Evidence (`v1.1.0`) |
|---|---|---|
| `8.0.0.1011730683` | **Stable anchor** | 100% bindings (0 warnings) + **24/24 live Android 10 emulator E2E** (0 crashes) |
| `8.1.0.1020990585` | Experimental | Supported in bundle |
| `8.1.0.1023737660` | Experimental | Supported in bundle |
| `8.2.0.1023899193` | Experimental | Supported in bundle |
| `8.2.0.1026567706` | Experimental | Supported in bundle |
| `8.2.1.1030128190` | Experimental | Supported in bundle |
| `8.2.1.1030301731` | Experimental | Supported in bundle |
| `8.3.0.1032258758` | Experimental (latest) | 100% bindings (0 warnings) + **24/24 live Android 10 emulator E2E** (0 crashes) |

</details>

---

## 🧩 Everything From Morphe Google Photos — Kept

Ultimate is a strict superset of [Morphe Google Photos (MGP)](https://github.com/Akash-Sriram/morphe-google-photos). Permanent patch-time choices are minimized to four consolidated patches:

| Patch | Default | Description |
|---|:---:|---|
| **Morphe Core** | `ON` | Master engine: backup identity spoofing with live profiles, DCIM decoupling & per-folder backup, timeline folder filter, AI model seeding, Phenotype flag manager + clipboard snapshots, Full-Speed Background Network v2 (timed boost + Stop action), Backup Health & Ledger, Storage Rescue v1 dry-run planner, Library Power v1 smart views & manifest exporter, Comfort & Cleanup, and Material 3 Morphe Settings. |
| **AMOLED dark theme** | `ON` | Pure pitch-black (`#000000`) surfaces on OLED displays while keeping the light theme intact. |
| **GmsCore support** | `ON` | Non-root Morphe MicroG-RE operation, push notifications for background uploads, and synced account avatars. |
| **Custom branding** | `OFF` | Optional custom app name, package name, and Morphe launcher icon. |

<details>
<summary><b>⚠️ Server-side nuances inherited from MGP</b></summary>

* **Cloud-rendered creations** — Google's server renderer debits real quota. Ultimate intercepts and exports Made-For-You creations locally with original EXIF timestamps so they re-upload through the Pixel pipeline at 0 bytes.
* **Video Boost / Night Sight Video** — only processed for eligible physical devices. Switch to *Original Device* for the upload, then switch back to *Pixel XL* afterwards.
* **"Free up space" percentage** — measures whole-device storage, not spoofed Pixel capacity.

</details>

---

## ✅ Verification — What "It Works" Means Here

Nothing is claimed shipped without an executable gate. Full reproduction commands and emulator harnesses live in **[docs/TESTING.md](docs/TESTING.md)** and the per-release ledger in **[docs/STATUS.md](docs/STATUS.md)**.

| Gate | Live Evidence (`v1.1.0`) |
|---|---|
| **Offline regression suites** | **531 / 531 checks** passing in CI on every push: 193 security, 154 fix + 5 real SQLite timeline queries, 179 Ultimate engine, schedule, Storage Rescue planner, Library Power parser, codec, and Android 15–16 contract checks (`tests/`) |
| **Patch-time symbol bindings** | `scripts/verify-bindings.sh` — **100% bindings resolved, 0 warnings/errors** on both `8.0.0.1011730683` and `8.3.0.1032258758` |
| **Real patched APK** | `morphe-cli patch` → `zipalign` → `apksigner verify` (APK Signature Scheme v2 + v3), official Google certificate (`SHA-1 24bb24c0...`) verified on both stock inputs |
| **Dual-build Android runtime E2E** | **48 / 48 checks passing** (**24/24** on `8.0.0.1011730683` + **24/24** on `8.3.0.1032258758`) on live Android 10 (API 29) emulators with MicroG-RE 7.5.0 and real seeded `MediaStore` fixtures ([colab_v11_e2e.py](scripts/e2e/colab_v11_e2e.py)): stock-first OFF across every section, live `v1.1.0` badge, Timed Boost `1h` + `AlarmManager` shutoff, `"Stop Boost"` broadcast action, foreground `dataSync` service + `WakeLock` + monochrome notification (`49102`), unfocused survival, force-stop cold auto-restore, Pipeline Ledger, Storage Rescue dry-run estimate with zero file mutations, Comfort Phenotype write, Library Power smart views + `PXL_`/`WA` date drift + `manifest_version: 1` JSON export, Flag Snapshots save + clipboard import ready, and **0 `FATAL EXCEPTION` / `RemoteServiceException` crashes** |
| **Release supply chain** | CI-gated `semantic-release` publishing `patches-1.1.0.mpp`, clean 1-line `SHA256SUMS`, SLSA build provenance attestation, and jsDelivr CDN purge |

<details>
<summary><b>🔐 Verify your downloaded bundle (SHA-256 + SLSA provenance)</b></summary>

```bash
curl -fsSLO https://github.com/mjyoke1111/gphotos-ultimate/releases/download/v1.1.0/patches-1.1.0.mpp
curl -fsSLO https://github.com/mjyoke1111/gphotos-ultimate/releases/download/v1.1.0/SHA256SUMS
sha256sum -c SHA256SUMS
gh attestation verify patches-1.1.0.mpp --repo mjyoke1111/gphotos-ultimate
```

Security policy and trust boundaries: **[SECURITY.md](SECURITY.md)**.

</details>

---

## 🧭 Honest Shipped-vs-Planned

| Section | Status | Shipped in `v1.1.0` | Next |
|---|:---:|---|---|
| **Full-Speed Background Network** | ✅ | Foreground `dataSync` engine, **1h / 3h Timed Boost**, **"Stop Boost" notification action**, time-window schedule, Wi-Fi/charging guards, `ThermalGovernor` cut-out, live + peak `TrafficStats` counters, Android 15–16 `onTimeout` safety | Per-transfer diagnostics (`v1.x`) |
| **Backup Health** | ✅ | Classified error console over real `MORPHE_BACKUP` log path | Item-level retry + queue priority (`v1.x`) |
| **Pipeline & Storage Ledger** | ✅ | Spoof / GmsCore / Toolkit bindings / Doze self-check + read-only SQLite counts | Historical quota ledger (`v1.x`) |
| **Storage Rescue** | ✅ (`v1`) | Safe **dry-run** quota & verified-space planner over real `MediaStore` + read-only SQLite, fail-closed `Keep recent originals` floor, `RAW/HEIC/Motion` & video skip lists, clipboard report (zero file mutations) | Active Storage Saver re-encode + verified delete execution (`v1.2+`) |
| **Library Power** | ✅ (`v1`) | **Smart Library Views**, >24h capture-date drift dry-run preview (filenames + directory-cached Takeout sidecars), and atomic `manifest_version: 1` Immich/PhotoPrism JSON export | Live date restore apply, visual cloud dedup & saved custom queries (`v1.2+`) |
| **Comfort & Cleanup** | ✅ | 7 reversible Phenotype-backed declutter filters + 1-tap reset | Upsell / print-store view suppression (`v1.x`) |
| **Flag Snapshots & Diff** | ✅ | Local JSON snapshots, diff with risk tiers, **validated clipboard JSON export/import**, one-tap restore | Multi-device profile sync (`v1.x`) |
| **Automation** | 🧭 | — | IF-THIS-THEN rules on new media (`v2.x`) |

> 🧭 **Planned is not shipped.** Unshipped sections are not in the bundle and are never claimed as active capabilities.

---

<details>
<summary><b>❓ FAQ &amp; Troubleshooting</b></summary>

* **Why Morphe MicroG-RE instead of ReVanced GmsCore?** Google Photos maps and account services require **[Morphe MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases)** for non-root installs; ReVanced GmsCore causes map crashes.
* **Can I keep stock Google Photos installed?** Yes. With `GmsCore support` enabled, the patched package installs side-by-side as `app.morphe.android.apps.photos`.
* **Rooted device with genuine Google Play Services?** Uncheck `GmsCore support` before patching to keep the stock package name and native Play Services.
* **What happens after 6 hours on Android 15+?** Android 15 enforces a 6-hour OS timeout on `dataSync` foreground services. `FullSpeedNetworkService.onTimeout()` stops cleanly and re-arms the schedule transition alarm without crashing.
* **Morphe Manager isn't showing an update yet?** Wait a moment for jsDelivr CDN cache invalidation or refresh sources inside Morphe Manager (`patches-bundle.json` is automatically purged on every release).

</details>

<details>
<summary><b>🛠 Build from source, runbook &amp; upstream lineage</b></summary>

```bash
git clone https://github.com/mjyoke1111/gphotos-ultimate
cd gphotos-ultimate

# 1. Run all 531 offline regression checks
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh

# 2. Build the Morphe patch bundle (.mpp) and patch index
./gradlew :patches:buildAndroid generatePatchesList

# 3. Verify patch-time bindings against real stock Google Photos APKs
MORPHE_CLI=/path/to/morphe-cli bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk
```

* Full developer commands: [COMMANDS.md](COMMANDS.md) · Release pipeline: [docs/RELEASING.md](docs/RELEASING.md) · Contributing: [CONTRIBUTING.md](CONTRIBUTING.md).
* **Upstream merge contract:** Strictly additive in upstream-owned paths (`patches/.../shared/`, `patches/.../all/`) so `git fetch upstream && git merge` remains mechanical ([ARCHITECTURE.md](ARCHITECTURE.md)).

```text
RookieEnough/De-Vanced
  └─ Akash-Sriram/morphe-google-photos (MGP)
       └─ mjyoke1111/gphotos-ultimate (this repo — GPL-3.0 derivative)
```

</details>

---

## 🙏 Credits & Legal Provenance

Built on [MorpheApp](https://github.com/MorpheApp) (`morphe-patcher` + Gradle toolchain), derived from [Morphe Google Photos](https://github.com/Akash-Sriram/morphe-google-photos) and [De-Vanced](https://github.com/RookieEnough/De-Vanced). The embedded userscript (`google_photos_toolkit.user.js` v3.3.0) and toolkit conventions come from [xob0t/Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit) (MIT). Additional inspiration and roadmap attribution: Baltiapps/Pixelify-Google-Photos, mtalcott/google-photos-deduper, TheLastGimbus/GooglePhotosTakeoutHelper, mattwilson1024/google-photos-exif, anderbggo/GooglePhotosMatcher, garzj/google-photos-migrate, hmy0901/GPhotos-MediaScanner, polodarb/GMS-Flags-Reborn, and RevealedSoulEven/XposedPhotosFIX.

Component-level provenance, security policy, and license obligations: **[NOTICE.md](NOTICE.md)** · **[ATTRIBUTION.md](ATTRIBUTION.md)** · **[SECURITY.md](SECURITY.md)** · **[LICENSE](LICENSE)**.
