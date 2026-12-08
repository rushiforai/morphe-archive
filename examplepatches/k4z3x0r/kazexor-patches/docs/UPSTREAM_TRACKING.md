# Global Upstream Ecosystem Synchronization & Tracking (`UPSTREAM_TRACKING.md`)

> **Synchronization Audit Date:** `2026-12-08 (UTC+7)`  
> **Scope (Wave M Global Discovery):** **`332` repositories probed** across GitHub, GitLab, Codeberg, and `morphe-patches.software` → **`107` active external patch providers** → **`1,506` unique external candidates** audited with 100% Candidate Accountability in [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json) & [`docs/FEATURE_GAP_REPORT.md`](FEATURE_GAP_REPORT.md) (`ReVanced/revanced-patches` observed HTTP `451` DMCA takedown notice).  
> **License Rule:** Only GPL-3.0-compatible SPDX licenses (`GPL-3.0`, `LGPL-3.0`, `MIT`, `Apache-2.0`, `BSD-2/3-Clause`, `ISC`, `CC0-1.0` — strictly enforced by positive allowlist in `scripts/feature_gap_gate.py --strict`) are adopted with exact `owner/repo` attribution in [`NOTICE`](../NOTICE). Unlicensed (`NONE`/`NOASSERTION`) repositories and DRM/paywall/ad-bypass/root-bypass patches are strictly excluded.

---

## 1. Core Toolchain & MicroG Ecosystem

| Repository | Audited HEAD SHA (UTC Date) | Latest Upstream Milestone | Disposition in KazeXor Patches |
|---|---|---|---|
| `MorpheApp/morphe-patches` | `49488bb3` (`2026-12-05`) | Core Morphe patch library & issue workflow | **MONITORED** — core patcher contracts aligned |
| `MorpheApp/morphe-patcher` | `b3ec1e59` (`2026-12-03`) | `v2.8.2` release | **ALIGNED** — repo builds cleanly on Morphe Patcher toolchain |
| `MorpheApp/morphe-cli` | `6ad87ef1` (`2026-12-03`) | `v2.6.3` release | **ACTIVE** — all APKs locally built & validated via `morphe-desktop-2.6.3-all.jar --validate` |
| `MorpheApp/MicroG-RE` | `61a31027` (`2026-12-07`) | `v7.5.0` release, PR `#375` (Android 17 read-only `System.load()`), Issue `#397` (OAuth regression note) | **SYNCED** — Maps & Zalo `MicroG.java`/`ZaloMicroGSupport.java` include exact MicroG-RE `7.5.0` account-privacy guidance (Issue `#9`); `portfolio_quality_gate.py` guards `System.load()` for Android 17 |
| `ReVanced/revanced-patches` | HTTP `451` (`2026-12-08`) | Repository unavailable for legal reasons (DMCA) | **NOT AVAILABLE** — audited honestly; zero dependency on unavailable upstream |

---

## 2. Per-Application Community Patch Providers Audited

| App Domain | Repository | Audited HEAD SHA (UTC Date) | Key Upstream Activity | Disposition & Integration Action |
|---|---|---|---|---|
| **Chess.com** | `ImNoammm/Noams-Morphe-Patches` | `5803bc42` (`2026-12-03`) | `v1.6.1`: Chess.com `4.10.29+` Game Review `isSeenMaskTwin` constructor filter + daily-game fair-play guard | **PORTED & TESTED** — ported `isSeenMaskTwin(...)` into `AppTypes.primaryCtor(...)` (verified by `ChessCompatAndUpstreamTest`); daily-game `AnalysisSelfEnginelessActivity` was already absent from our post-game-only `SCREENS` allowlist |
| **Locket Widget** | `RyuuseiAkira/locket-patches` | `c99cea49` (`2026-12-07`) | `v1.5.0` bundle release | **SYNCHRONIZED** — Wave 13 already incorporates upstream stability/bitrate/SWR hardening |
| **Locket Widget** | `toidicakhia/morphe-app-patches` | `f3b88ecb` (`2026-12-07`) | Locket Widget entry update & zoom descriptor note (`37221a9`) | **VERIFIED PARITY** — KazeXor Locket `1.247.3` `132/132` default patches already pass `--validate` cleanly |
| **Google Maps** | `ShindouAris/morphe-patches` | `f43cbb54` (`2026-12-07`) | `v1.9.0` Maps/general bundle update | **TRACKED & ATTRIBUTED** — credited in `docs/maps/THIRD_PARTY_NOTICES.md` |
| **Google Maps** | `v1rtu0s/morphe-googlemaps-blitzer` | `f0de6dfd` (`2026-12-05`) | `v2.9.9-blitzer.7` | **SYNCHRONIZED** — Blitzer Mobile & Wave 7 Vietmap non-root widget integrated |
| **Google Maps** | `Dan1elTheMan1el/Morphe-Patches` | `f4d7833a` (`2026-12-01`) | `v1.10.1` | **SYNCHRONIZED** — verified inside `ExtensionBridgeVerificationTest` (`app/danielthemaniel`) |
| **Google Maps** | `fangkampanat/gmaps-patches` | `0f388183` (`2026-11-02`) | MicroG-RE 7.3.0 / BYD notes | **SYNCHRONIZED** — BYD motion/EV patches verified non-root |
| **SoundCloud** | `Allvoid/arsound`, `Hoo-dles/morphe-patches`, `hhgddd184-pixel/morphe-patches-sc` | Wave M (`2026-12-08`) | `Arsound 1.3.6` + SDUI Home section filter + Top bar Upload/Notification Bell visibility | **INTEGRATED (WAVE M +2 -> 74)** — added version-resilient dynamic `ApiSDUIData` `FilterHomeSectionsPatch` + 1-for-1 `MenuItem.setVisible` `HideUploadAndBellIconsPatch` |
| **Netflix** | `semicoloncolonel/mobile-morphe-patches` | `3b95d8fb` (`2026-12-05`) | `v1.2.3` release | **SYNCHRONIZED** — Netflix X0R `68` patches retain Widevine L1 intact + `16 KB` `libnfkill.so` |
| **Instagram** | `SysAdminDoc/HushGram`, `crimera/piko`, `SatanMerde/D-moniakPatches` | `39ec39cc` (`2026-12-08`) | Wave M +20 zero-Redex MobileConfig/bytecode superset (DM/Privacy, Stories/Reels, Feed/Navigation) + `f222a8e0` GPU blur probe | **INTEGRATED (WAVE M +20 -> 128)** — unified shared `InstagramFlagLoadEngine.kt` + 20 verified superset patches with zero hardcoded Redex/hex IDs |
| **Instagram** | `Sayan201/jellyfinsta-morphe` | `c63d25ad` (`2026-12-07`) | `v3.13.4` release (`c99c8b7`, `fc286f9`) | **SYNCHRONIZED** — Wave I Patch `#98` (`FLAG_IMMUTABLE` notification fix) & Wave 3 hooks already integrated |
| **Threads** | `SysAdminDoc/HushThreads` | `c031846d` (`2026-12-06`) | Still targets `457.0.0.57.74`; local probe of `458.0.0.54.164` showed 17 Redex breaks | **SYNCHRONIZED (WAVE L)** — Threads X0R `69` patches + 13-language Aurora v2.1 sync cleanly retained on `457.0.0.57.74` |
| **Messenger** | `SysAdminDoc/HushMessenger`, `Just-a-lurker/messenger-morphe-patches`, `Prophet1218/Facebook-patches` | `66810802` (`2026-12-08`) | Audience Network disabling + QuickSnap removal | **INTEGRATED (WAVE M +2 -> 167)** — added `Disable Audience Network` (`default-state=false`) & zero-Redex structural `Remove QuickSnap` |
| **Multi-App** | `Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, `bearinmindcat/morphe-patches` | `5fc1714d`, `7503e6fe`, `30489798` | Community CI / bundle maintenance | **AUDITED** — 100% parity verified in `FEATURE_GAP_MATRIX.json` |
| **Spotify** | `spicetify/morphe-patches`, `pablobaro/pablobaro-morphe-patches`, `johninnld/nl-morphe-patches` (GitLab) | `09c1a516` (`2026-12-08`), `7c67ff8d`, GitLab audited | Safe UX/playback/Android Auto + read-only `DiagnoseSpotifyClient` observer (ad/paywall strictly excluded) | **INTEGRATED (WAVE M +1 -> 59, POLICY-CLEAN)** — added read-only secret-redacted `DiagnoseSpotifyClientPatch` (zero `Lp/` anchors, zero token logging, zero DRM/ad/Premium bypasses) |
| **Tinder** | `WaggBR/Wagg13Patch_Morphe`, `Kirby1997/morphe-patches`, `AWTMODS/AWT-Patches` | `e5dd64e6` (`2026-12-07`), `3d21cee7`, `4c53a8c2` | Tinder `17.41`–`17.45` community patches | **EXCEEDED (WAVE L/M)** — migrated Tinder X0R `40` patches ahead of upstream to **`17.46.1` (`vc 17460123`)** while retaining `17.45.0` compat, 100% ecosystem parity |
| **Google Photos** | `Akash-Sriram/morphe-patches`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/morphe-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches` | Wave K/L/M (`2026-12-08`) | Google Photos `8.3.0.1035852144` declutter, backup/privacy & MicroG-RE (Pixel/storage spoofing strictly excluded) | **VERIFIED PARITY (30, POLICY-CLEAN)** — Photos X0R `30` non-root patches, 100% policy-clean parity |
| **Discord** | `Kevz-ozz/Bettercord-Patches`, `fyfixCOM/Fifix`, `VenusIsJaded/Venus-Patches`, `JAPofc/JaPatch`, `Lildanlid1/discord-patches` | `fd11e627` (`2026-12-08`) | Discord `356.11 - Stable` React Native / Hermes HBC98 safety guards, composer QoL, voice/media & declutter (paid-Nitro/ToS-abuse strictly excluded) | **INTEGRATED (WAVE M +26 -> 74, POLICY-CLEAN)** — pure 7-bit ASCII `bootstrap.js`, $O(n)$ ReDoS-safe, strict-mode frozen-safe, verified by `test_discord_bootstrap.mjs` |
| **Facebook** | `SysAdminDoc/HushFacebook`, `Prophet1218/Facebook-patches`, `andrewliang25/morphe-patches`, `Just-a-lurker/facebook-patches`, `RookieEnough/De-Vanced` | `d512a10c` (`2026-12-08`) | Facebook `589.0.0.103.55` ads/feed/privacy/media/system superset (zero Redex `LX/*`) | **INTEGRATED (WAVE M +29 -> 53, ZERO-STUB)** — added 29 structural zero-Redex patches across 5 modules + `FacebookSupersetHooks.java`, verified on FB `589.0.0.103.55` |
