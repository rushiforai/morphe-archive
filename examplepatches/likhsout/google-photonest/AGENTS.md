# AGENTS.md — Google Photonest Continuity & Engineering Guide

This file is the canonical starting point for any human or AI coding agent resuming work on **`likhsout/google-photonest`** from any machine or session.

---

## 1. Project Identity & Live Endpoints

- **Repository:** `https://github.com/likhsout/google-photonest` (GPL-3.0 + Section 7; see [LICENSE](LICENSE), [NOTICE.md](NOTICE.md), [ATTRIBUTION.md](ATTRIBUTION.md))
- **Live Interactive Product Site (GitHub Pages):** `https://likhsout.github.io/google-photonest/`
- **Latest Stable Release (this repository):** see `https://github.com/likhsout/google-photonest/releases/latest` (`v1.3.0` was the first release cut here; version line in [docs/STATUS.md](docs/STATUS.md))
- **Last upstream release with device evidence (GPhotos Ultimate):** `v1.2.1` (`https://github.com/mjyoke1111/gphotos-ultimate/releases/tag/v1.2.1`)
  - Binary: `patches-1.2.1.mpp` (`4,050,524 B`, SHA-256 `fe5a35689cb5f34159e4aea378ef442752d714bab177a62368c5b1e26b23ce14`)
  - Verification assets: `SHA256SUMS` + GitHub SLSA build provenance attestation
- **Morphe Manager Discovery:** `patches-bundle.json` (served on `main` and `cdn.jsdelivr.net/gh/likhsout/google-photonest@main/patches-bundle.json`)
- **One-Click Install Link:** `https://morphe.software/add-source?github=likhsout/google-photonest&name=Google%20Photonest`
- **Upstream Lineage:** `RookieEnough/De-Vanced` → `Akash-Sriram/morphe-google-photos` (MGP) → `mjyoke1111/gphotos-ultimate` (GPhotos Ultimate, taken at `v1.2.2`) → `likhsout/google-photonest`
- **Release state of this repository:** releases are cut here by `semantic-release` from `main`. They are covered by the offline suites, JUnit and the Gradle build in CI only; the `v1.2.1` binding, emulator E2E and screenshot evidence below was produced by GPhotos Ultimate and has **not** been re-run for this repository.
- **Supported Google Photos Matrix:** `8.0.0.1011730683` (stable anchor) through `8.4.0.1038368332`; `8.0.0` & `8.3.0.1032258758` binding- and E2E-verified.

---

## 2. Current Shipped State (19 Patches)

| Area | Status | Key Classes / Files |
|---|---|---|
| **MGP v1.20 Parity Base (16 Patches)** | Shipped | `googlephotos/...` (16 modular patches: `Morphe settings`, `MicroG support`, `Spoof features`, `Phenotype flag manager`, `DCIM & backup folder control`, `Timeline folder filter`, `External storage & USB media scanner`, `Remove telemetry & analytics`, `Share privacy & EXIF scrubber`, `Restore Made for You & creation downloads`, `Google Photos toolkit`, `Auto-download AI models`, `Story fonts & Memory carousel`, `Floating tab bar`, `AMOLED dark theme`, `Custom branding`) + embedded GPTK v3.3.0 |
| **Full-Speed Background Network v2** | Shipped (`OFF` default) | `patches/network/`: `FullSpeedSchedule`, `FullSpeedNetworkManager`, `FullSpeedNetworkService` (`dataSync` FGS, notification `id=49102`, broadcast `"Stop Boost"` action, Android 15–16 `onTimeout` `stopSelf()`, peak `TrafficStats`), `FullSpeedScheduleReceiver`, `FullSpeedNetworkScreen` (`1h`/`3h` Timed Boost + window schedule) |
| **Backup Health & Pipeline Ledger** | Shipped (`OFF` default) | `patches/backup/health/`: `BackupFailureParser`, `QuotaLedgerScreen` (read-only `gphotos*.db` audit + spoof/GmsCore/Toolkit/Doze self-check), `BackupPendingPlanner` / `BackupPendingScanner` / `BackupPendingScreen` ("Not backed up" list from a read-only DB scan, retry via the Toolkit `ManualBackupScheduler`; list run on one real phone, retry uploads not confirmed on a device; per-item **Open** in Photos' viewer and the 30-day **Backup history** (`BackupHistory`, `BackupHistoryStore`: daily not-backed-up counts recorded once shortly after Photos' home screen opens and never while Photos is closed, a bar chart, retry outcomes, live names of retried items still waiting, attempt counts kept across restarts) shipped in `v1.9.0`; **Open**, the history chart and the retry follow-up are not yet confirmed on a device) |
| **Backup delay & guards** | Shipped in `v1.9.0` (`OFF` default; offline-tested, the holding itself not yet confirmed on a device) | `patches/backup/hold/`: `BackupHoldPlanner`, `BackupHold`, `BackupHoldScreen` (hold new items `30 min`–`24 h`, Wi-Fi only, Charging only; appends to the automatic backup queue query through the existing `PhotosOnlyBackupFilter` hook, no new fingerprint; no service, alarm or receiver) |
| **Storage Rescue v1** | Shipped (`OFF` default, read-only) | `patches/storage/`: `StorageRescuePlanner`, `StorageRescueManager`, `StorageRescueScreen` (dry-run quota & verified-space planner, fail-closed `Keep recent originals` floor, policy-aware `RAW/HEIC/Motion` & video skip lists, zero file mutations) |
| **Library Power v1** | Shipped (`OFF` default, read-only) | `patches/library/`: `LibraryDateParser`, `LibraryPowerManager`, `LibraryPowerScreen` (strict stock-first OFF gate, Smart Views, directory-cached Takeout `.json` sidecars + filename >24h drift preview, filtered low-memory SQLite cloud index, atomic `manifest_version: 1` JSON export) |
| **Comfort & Cleanup** | Shipped (`OFF` default) | `patches/comfort/`: `ComfortCleanup`, `ComfortCleanupScreen` (7 reversible Phenotype declutter filters + `Reset All`), `ComfortHiddenReport` (status-only "What is hidden" view: which filters are on and for how long, no per-view counts; shipped in `v1.9.0`, not yet tried on a device) |
| **Flag Snapshots & Diff** | Shipped | `patches/developer/`: `FlagSnapshotCodec`, `FlagSnapshotManager`, `FlagSnapshotScreen` (JSON snapshots, diff with risk tiers, validated clipboard JSON import/export with 2 MiB UTF-8 byte cap & no `content://` UI coercion, 1-tap restore) |
| **Toolkit album search & album shortcut** | Shipped (shortcut `OFF` default) | `patches/toolkit/`: `AlbumSearch` (pure Java search / ordering / key matching), `AlbumToolkitShortcut` (optional top-bar button on `AlbumActivity`, pref `morphe_album_toolkit_shortcut`, hook is `methodOrNull` in `ToolkitBindingsPatch`), `NativeToolkitDialog.showForAlbum`; hidden while the photo viewer is open; maintainer-tested on a real device with Photos `8.0.0` and `8.4.0` only |
| **Settings Hub & UI Polish** | Shipped | `settings/MorpheSettingsScreen.java` (Material 3 hub, live version pill, fading edges, Android 6–16 system nav-bar `WindowInsets` padding); shipped in `v1.9.0` and tried on one real phone: collapsible categories closed when the screen opens (open state kept in memory only, until Photos is closed) with a one-line "what is on" summary, a **Favorites** category pinned by press-and-hold, and an **Advanced** category for rarely used rows (`SettingsHubModel`) |
| **In-app icon switcher** | Shipped in `v1.9.0` (default icon until the user picks one; patched against stock `8.0.0`, `8.3.0`, `8.4.0`; switching, Apply & Restart, Recents, the plain launch screen and the hidden top-bar pinwheel tried on one real phone) | `patches/branding/`: `AppIconPlanner`, `AppIconSwitcher`, `AppIconScreen`; `CustomBrandingPatch.kt` option `icon-switcher` adds `app.morphe.extension.icon.*` launcher aliases (exported, forwarding to the already exported `HomeActivity`) and moves the `LAUNCHER` category off `HomeActivity`; only these aliases are ever enabled or disabled; with the option on, the launch theme gets a logo-free background and an empty Android 12+ splash icon, and `iconSwitcherHeaderPatch` routes the top-bar pinwheel's drawable and Lottie ids through `AppIconSwitcher.headerLogo` / `headerSpin` (empty stand-ins only while another icon is chosen); resources in `branding/switcher/`; concept SVGs in `docs/assets/brand/concepts/` |
| **Product Site & Brand** | Shipped | `docs/site/index.html`, `.github/workflows/pages.yml`, `docs/assets/brand/banner.{svg,png}`, `poster.{svg,png}`, 8 live Android 10 emulator screenshots `docs/assets/screenshots/emu-02..09.png` |

### Verified Evidence

**This repository (every push, CI):** all offline shell suites (`tests/security`, `tests/fixes` + SQLite timeline, `tests/ultimate`), Gradle JUnit (`PonytailGPhotosAuditTest`, `ProtoPackageRewriterTest`, `BytecodeAndGmsTests`), R8 and AnimalSniffer. Counts change with every fix, so read them from the run output rather than from this file. One on-device finding so far: the Toolkit failed to open on a real phone in `v1.3.0`/`v1.4.0` (fixed in `v1.4.1`), which the inherited E2E evidence did not catch.

**Inherited from GPhotos Ultimate `v1.2.1` (not re-run here):**
- **Offline & JUnit gates:** `499 / 499` shell checks (`193` security + `122` fixes + `5` SQLite timeline queries + `179` Ultimate) + `17 / 17` Gradle JUnit tests (`PonytailGPhotosAuditTest` + `BytecodeAndGmsTests`).
- **Patch-time symbol bindings:** `100%` resolved, `0` warnings/errors via `scripts/verify-bindings.sh` on both `8.0.0.1011730683` and `8.3.0.1032258758`.
- **Dual-build Android 10 live emulator E2E:** `48 / 48` passing (`24/24` on `8.0.0.1011730683` + `24/24` on `8.3.0.1032258758`, `0` crashes) with MicroG-RE `7.5.0` and real seeded `MediaStore` fixtures via `scripts/e2e/colab_e2e.py`.
- **Visual QA:** `8 / 8` passing across all fresh emulator screenshots (`emu-02..09.png`).

---

## 3. Non-Negotiable Engineering Invariants

1. **Stock-first (`OFF` by default):** Every Ultimate feature MUST default to `false` in `morphe_settings` and MUST NOT run background scans, start services, schedule alarms, or mutate state while disabled. Add an automated regression check in `tests/ultimate/UltimateFeaturesTest.java` for every new feature's OFF state.
2. **Additive-only in upstream paths:** Keep Ultimate code in isolated packages under `extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/` so `git fetch upstream && git merge` remains mechanical. See [ARCHITECTURE.md](ARCHITECTURE.md).
3. **Android `minSdk = 23` / `compileSdk = 35` API safety:** `:patches:buildAndroid` runs **AnimalSniffer** against Android API 23 signatures. Never use `java.util.function.*` (API 24+), `List.of`/`Map.of` (Java 9+), or unguarded API 24–35 framework methods in extension Java code.
4. **Android 8–16 service & security hygiene:**
   - All added services and broadcast receivers MUST remain `android:exported="false"`.
   - `FullSpeedNetworkService.onTimeout` MUST call unconditional `stopSelf()` (never `stopSelf(startId)`).
   - All `PendingIntent`s MUST set `PendingIntent.FLAG_IMMUTABLE`; use inexact `setAndAllowWhileIdle` alarms (no `SCHEDULE_EXACT_ALARM`); use `Context.RECEIVER_NOT_EXPORTED` on API 33+.
   - Zero new dangerous/runtime permissions.
   - Never call `ClipData.Item.coerceToText()` on untrusted clipboard `content://` URIs on the UI thread; always bound UTF-8 byte sizes.
5. **Honesty contract:** Dry-run estimates MUST always be explicitly labelled `estimated` and MUST NEVER claim bytes were `reclaimed`. Never claim planned features as shipped in `README.md`, `docs/site/index.html`, `patches/build.gradle.kts`, or `docs/STATUS.md`.
6. **Zero secrets or patched APKs in git:** Never commit tokens, keystores, or Google Photos APKs. Pass GitHub Packages credentials via `-Pgpr.user=... -Pgpr.key=...` or `GITHUB_ACTOR`/`GITHUB_TOKEN` env vars.
7. **Heavy compute on Colab — and ALWAYS shut down VMs:** Run heavy Gradle builds, `verify-bindings.sh`, and Android emulator E2E on Google Colab High-RAM VMs, and **always run `colab stop -s <name>`** and verify via `colab sessions` immediately after downloading artifacts so compute units are never wasted.

---

## 4. Essential Commands

```bash
# 1. Offline regression gates (~5s locally)
sh tests/security/run.sh && sh tests/fixes/run.sh && sh tests/ultimate/run.sh

# 2. Unit tests + .mpp bundle + AnimalSniffer + patches-list.json (prefer Colab or CI)
./gradlew :patches:check :extensions:shared:library:testDebugUnitTest :patches:buildAndroid generatePatchesList

# 3. Verify 100% patch-time bindings against real stock Google Photos APKs
MORPHE_CLI=/path/to/morphe-cli \
  bash scripts/verify-bindings.sh patches/build/libs/patches-*.mpp stock_apks/*.apk

# 4. Re-render brand PNGs after editing SVGs
rsvg-convert -w 1600 -h 520 docs/assets/brand/banner.svg -o docs/assets/brand/banner.png
rsvg-convert -w 1600 -h 920 docs/assets/brand/poster.svg -o docs/assets/brand/poster.png

# 5. Dual-build live Android 10 emulator E2E on Google Colab (24 checks/build)
colab new -s gphotos-e2e --high-mem
colab exec -s gphotos-e2e -f scripts/e2e/colab_e2e.py \
  --env "GITHUB_TOKEN=$TOKEN" --env "BRANCH=main" \
  --env "TARGET_VERSION=8.0.0.1011730683" --timeout 0
# Reuse installed APK on warm VM: add --env "SKIP_BUILD=1"
# Always shut down when finished:
colab stop -s gphotos-e2e && colab sessions
```

Full runbook: [COMMANDS.md](COMMANDS.md) · Testing contract: [docs/TESTING.md](docs/TESTING.md) · Release pipeline: [docs/RELEASING.md](docs/RELEASING.md).

---

## 5. Release & Branch Workflow

- **`main` → stable releases (`v1.1.0`, `v1.2.0`, …)**; **`dev` → prereleases (`v1.2.0-dev.1`, …)**.
- Use conventional commits scoped to **`Google Photos`** (`feat(Google Photos): ...`, `fix(Google Photos): ...`) so Morphe Manager detects updates properly via `.github/scripts/normalize_changelog.py`.
- `docs(...)`, `chore(...)`, `ci(...)`, `test(...)` commits run `CI` without cutting a new release.
- Never run `git push --tags` after fetching `upstream` (upstream tags belong to MGP `v1.19.x` and would break `semantic-release`).
- After a new release commit (`chore(release): vX.Y.Z [skip ci]`), trigger `workflow_dispatch` on `.github/workflows/pages.yml` so GitHub Pages updates its local copy of `patches-bundle.json`, and purge jsDelivr cache (`patches-bundle.json`, `patches-bundle.png`, `patches-list.json`, `README.md`, `PATCHES.md`).

---

## 6. Next Roadmap Milestones (`v1.2+` / `v2.x`)

When continuing feature development, read the corresponding spec first:

1. **Storage Rescue v2 (`v1.2+`):** Active Storage Saver re-encode pipeline (JPEG/PNG EXIF round-trip, `DedupBreaker` tagging, verified re-upload, trash + undo) and verified free-up-space execution — spec: [docs/specs/storage-rescue.md](docs/specs/storage-rescue.md).
2. **Library Power v2 (`v1.2+`):** Live date-restore apply with undo & conflict reporting, visual/embedding cloud dedup review UI, and custom saved smart queries — spec: [docs/specs/library-power.md](docs/specs/library-power.md).
3. **Backup Health v2 (`v1.x`):** item-level list and retry are shipped; delay & guards and a 30-day history shipped in `v1.9.0`; remaining: per-item server failure classes, queue priority, and a time-of-day backup schedule — spec: [docs/specs/backup-health.md](docs/specs/backup-health.md).
4. **Comfort & Cleanup v2 (`v1.x`):** View-hook suppression for Google One upsells / print-store banners and Memories category notification controls — spec: [docs/specs/comfort-cleanup.md](docs/specs/comfort-cleanup.md).
5. **Automation (`v2.x`):** Local IF-THIS-THEN rules on new media with dry-run first and per-rule safety caps — spec: [docs/specs/automation.md](docs/specs/automation.md).

---

## 7. Key Documentation Index

- [README.md](README.md) — Public repository homepage & install guide
- [ARCHITECTURE.md](ARCHITECTURE.md) — Three-layer architecture, fingerprint risk map, upstream merge rules
- [docs/STATUS.md](docs/STATUS.md) — Canonical shipped release & verification ledger
- [docs/TESTING.md](docs/TESTING.md) — Offline, binding, and 48-point Colab E2E test specifications
- [docs/RELEASING.md](docs/RELEASING.md) — Dual-channel `semantic-release` pipeline & troubleshooting
- [docs/BUILD_FACTORY.md](docs/BUILD_FACTORY.md) — CI, Colab, and local build tiers
- [SECURITY.md](SECURITY.md) — Trust model, permissions, and vulnerability reporting
