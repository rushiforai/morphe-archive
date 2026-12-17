# KAZEXOR — OMEGA ENGINEERING MASTER PLAN

- **Repository:** `https://github.com/k4z3x0r/kazexor-patches` (`dev` branch)
- **Ecosystem Reference:** `https://morphe.software/`
- **Target Applications:** 19 authoritative Android applications (`rea/APK_INVENTORY.json` & `docs/compatibility/app-baseline.json`)
- **Physical QA Device:** `49d8c506` (`Xiaomi 12T Pro` / `diting` / `22081212G`, Android 15 / API 35, `arm64-v8a`)
- **Clean-Room Policy:** `100%` independent clean-room engineering (`modified_by = 0`), strict Section 22 security/entitlement boundary compliance, zero root/Xposed runtime dependencies, 63-language full-sentence offline localization.

---

## 1. Execution Architecture & Stage Pipeline

| Stage | Milestone | Tooling / Artifacts | Verification Gate |
|---:|---|---|---|
| **1** | **Stock APK & REA Baseline Verification** | `scripts/rea_verify_apks.py`, `scripts/rea_pipeline.py`, `rea/apps/<slug>/indexes/rea_index.sqlite` | 19/19 SHA-256 verified; `2,289,516` classes & `9,404,243` methods indexed; `0` false-positive static missing classes across 18/19 apps (+ native `2.5.0` migration for Locket). |
| **2** | **Unlimited Global & Cross-Platform Research** | 4 parallel domain research clusters (`cluster1_meta`, `cluster2_media`, `cluster3_community`, `cluster4_utility`), `scripts/build_omega_kb.py` | `399+` cross-platform repositories/extensions/userscripts/desktop mods & target-APK hidden flags cataloged in `GLOBAL_RESEARCH_INDEX.json`, `FEATURE_KNOWLEDGE_BASE.json`, and `docs/FEATURE_GAP_MATRIX.json` (`feature_gap_gate.py --strict` PASS). |
| **3** | **Shared Bytecode & Runtime Hardening** | `SafeMethodHook.kt`, `AuroraBackExitGuard.java`, `AuroraOemBadgeSync.java`, `AuroraExclusiveSettingsEntry.java`, `SpotifySignatureTrust.java` | Zero `SuperNotCalledException` (post-`super.onCreate` injection), zero `VerifyError` on 0-local-register methods, API 33+ predictive back support, Android 15–18 edge-to-edge nav-bar clearance, Vivo/iQOO stale launcher badge clearing, `v16..v255` register signature trust. |
| **4** | **19-App Independent Implementation & Modernization** | 4 parallel isolated implementation clusters (`Meta/Social`, `Media/Creative`, `Community/Messaging`, `Navigation/Utility`) | Every unwired switch wired or cleaned; Section 22 remediation in WARP & CapCut; Locket `2.5.0` Coil 3/OkHttp/friend-cache/WidgetPushService/Media3 migration; open GitHub Issues (#168, #174, #179, #205, #206, #234, #241, #246, #248) addressed. |
| **5** | **63-Language Offline Localization & Static Gates** | `scripts/build_all_apps_l10n.py`, `./gradlew test :patches:buildAndroid :patches:checkAndroidApi`, full `.github/workflows/ci.yml` gate suite | All 19 `AuroraAppL10nGenerated.java` packs generated; `ExtensionBridgeVerificationTest` expanded to all 19 `.mpe` DEX modules; `PatchNameOriginalityTest`, `AnimalSniffer` API 26, `bytecode_safety_gate.py --strict`, `provenance_attribution_gate.py --strict`, `localization_quality_gate.py --strict` PASS. |
| **6** | **19-App Patching, Cryptographic Signing & Physical Device QA** | `scripts/omega_patch_pipeline.py`, `scripts/omega_device_qa_benchmark.py`, `scripts/art_verify_gate.py`, `scripts/device_coordinator.py` | 19/19 `Morphe CLI --validate` PASS; `zipalign -p 4` + `apksigner verify` PASS; 7 continuity in-place upgrades (with rollback backup) + 12 `.x0r` isolated clones installed on `49d8c506`; Android 15 ART `cmd package compile -m verify` PASS; Aurora Hub & lifecycle verified; `0` patch-induced crashes/ANRs; 3-run cold/warm startup, PSS memory & frame jank benchmarked. |
| **7** | **README/SSOT Modernization, 26 Engineering Deliverables & Final Audit** | `scripts/sync_ssot.py`, `scripts/generate_patches_readme.py`, `engineering/omega/*.md` / `*.json` | All 26 required Section 36 deliverables populated with real verified data; `README.md` & `docs/UPSTREAM.md` updated; independent Section 38–39 completion audit PASS. |

---

## 2. Authoritative 19-Application Target Matrix

| # | Slug | Application | Package | Target Version | versionCode | Install Strategy on `49d8c506` |
|---:|---|---|---|---|---:|---|
| 01 | `warp1111` | 1.1.1.1 WARP | `com.cloudflare.onedotonedotonedotone` | `6.38.12` | `5722` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 02 | `booking` | Booking | `com.booking` | `71.8` | `32253` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 03 | `capcut` | CapCut | `com.lemon.lvoverseas` | `20.6.0` | `20601600` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 04 | `duolingo` | Duolingo | `com.duolingo` | `6.108.3` | `2514` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 05 | `facebook` | Facebook | `com.facebook.katana` | `590.1.0.55.111` | `708024990` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
| 06 | `fblite` | Facebook Lite | `com.facebook.lite` | `542.0.0.7.103` | `517801948` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
| 07 | `maps` | Google Maps | `com.google.android.apps.maps` | `26.49.00.1032234246` | `1068916962` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
| 08 | `photos` | Google Photos | `com.google.android.apps.photos` | `8.4.0.1038368332` | `52841733` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 09 | `instagram` | Instagram | `com.instagram.android` | `459.0.0.47.68` | `386513489` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 10 | `locket` | Locket Widget | `com.locket.Locket` | `2.5.0` | `678` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 11 | `messenger` | Messenger | `com.facebook.orca` | `590.0.0.61.199` | `348023597` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
| 12 | `netflix` | Netflix | `com.netflix.mediaclient` | `9.95.0 build 3 74836` | `74836` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
| 13 | `reddit` | Reddit | `com.reddit.frontpage` | `2026.50.0` | `2650001` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 14 | `soundcloud` | SoundCloud | `com.soundcloud.android` | `2026.12.04-release` | `384070` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 15 | `spotify` | Spotify | `com.spotify.music` | `9.2.8.2987` | `149442989` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
| 16 | `threads` | Threads | `com.instagram.barcelona` | `459.0.0.50.69` | `512908289` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 17 | `tinder` | Tinder | `com.tinder` | `17.47.0` | `17470025` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 18 | `waze` | Waze | `com.waze` | `5.30.0.0` | `1030761` | `.x0r` Side-by-Side Clone (`kazexor-local-test.jks`) |
| 19 | `zalo` | Zalo | `com.zing.zalo` | `26.12.01` | `261201901` | In-Place Continuity Upgrade (`morphe.keystore` + rollback backup) |
