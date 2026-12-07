# KazeXor Patches — Master Application Registry (`APP_REGISTRY.md`)

> **Repository:** https://github.com/k4z3x0r/kazexor-patches  
> **Last Updated:** `2026-12-07 (UTC+7)`  
> **Total Scale:** **`885` Non-Root Morphe Patches** (`723` Default-ON / `162` Opt-In) across **10 Android Applications** & **11 Extension Modules** (`:extensions:messenger`, `:extensions:zalo`, `:extensions:locket`, `:extensions:maps`, `:extensions:maps-car`, `:extensions:instagram`, `:extensions:soundcloud`, `:extensions:netflix`, `:extensions:threads`, `:extensions:chess`, `:extensions:spotify`).

---

## 1. Authoritative Multi-App Inventory

| # | Application | Package Name | Extension Module(s) | In-App Hub & Deep Link | Total Patches (Default / Opt-In) | Non-Root Production Status | Per-App Documentation Root |
| :---: | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| 1 | **Messenger** | `com.facebook.orca` | `:extensions:messenger` (`messenger.mpe`) | `Messenger X0R` (`zaxor-messenger://settings`) | **163** (`126` / `37`) | **VERIFIED 100% NON-ROOT** | [`docs/messenger/`](messenger/PATCH_CATALOG.md) |
| 2 | **Zalo** | `com.zing.zalo` | `:extensions:zalo` (`zalo.mpe`) | `Zalo X0R` (Settings > `Zalo X0R`) | **127** (`118` / `9`) | **VERIFIED 100% NON-ROOT** | [`docs/zalo/`](zalo/RESEARCH_AND_CATALOG.md) |
| 3 | **Locket Widget** | `com.locket.Locket` | `:extensions:locket` (`locket.mpe`) | `Locket X0R` (22 Interactive Studios) | **126** (`122` / `4`) | **VERIFIED 100% NON-ROOT** | [`docs/LOCKET_ENGINEERING_REPORT.md`](LOCKET_ENGINEERING_REPORT.md) |
| 4 | **Google Maps** | `com.google.android.apps.maps` | `:extensions:maps` + `:extensions:maps-car` | `Zaxor Maps` (Account > Customization) | **101** (`89` / `12`) | **VERIFIED 100% NON-ROOT** | [`docs/maps/`](maps/PATCH_CATALOG.md) |
| 5 | **Instagram** | `com.instagram.android` | `:extensions:instagram` (`instagram.mpe`) | `Instagram X0R` (`zaxor-instagram://settings`) | **95** (`91` / `4`) | **VERIFIED 100% NON-ROOT** | [`docs/instagram/`](instagram/PATCH_CATALOG.md) |
| 6 | **SoundCloud** | `com.soundcloud.android` | `:extensions:soundcloud` (`soundcloud.mpe`) | `SoundCloud X0R` (`zaxor-soundcloud://settings`) | **62** (`50` / `12`) | **VERIFIED 100% NON-ROOT** | [`docs/soundcloud/`](soundcloud/TEST_RESULTS.md) |
| 7 | **Netflix** | `com.netflix.mediaclient` | `:extensions:netflix` (`netflix.mpe`) | `Netflix X0R` (`zaxor-netflix://settings`) | **60** (`8` / `52`) | **VERIFIED 100% NON-ROOT** | [`docs/netflix/`](netflix/TEST_RESULTS.md) |
| 8 | **Threads** | `com.instagram.barcelona` | `:extensions:threads` (`threads.mpe`) | `Threads X0R` (`zaxor-threads://settings`) | **58** (`51` / `7`) | **VERIFIED 100% NON-ROOT** | [`docs/threads/`](threads/PATCH_CATALOG.md) |
| 9 | **Chess.com** | `com.chess` | `:extensions:chess` (`chess.mpe`) | `Chess X0R` (`zaxor-chess://settings`) | **49** (`45` / `4`) | **VERIFIED 100% NON-ROOT (Fair-Play)** | [`docs/chess/`](chess/PATCH_CATALOG.md) |
| 10 | **Spotify** | `com.spotify.music` | `:extensions:spotify` (`spotify.mpe`) | `Spotify X0R` (Floating `X0R` pill + internal launcher shortcut) | **44** (`23` / `21`) | **VERIFIED 100% NON-ROOT (Zero DRM/Ad-Bypass)** | [`docs/spotify/`](spotify/PATCH_CATALOG.md) |

---

## 2. Universal Non-Root, Legal & Policy Invariants

1. **100% Non-Root Production Runtime:** Zero `su`, Magisk, KernelSU, LSPosed, Xposed, `Runtime.exec`, `ProcessBuilder("su")`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, or `MANAGE_EXTERNAL_STORAGE` in any default build.
2. **Zero DRM / Auth / Payment / Fair-Play Bypasses:**
   - **Netflix:** Widevine L1 & official playback licensing remain 100% intact; zero DRM decryption or paid-tier spoofing.
   - **Chess.com:** Zero Diamond paywall bypasses; Stockfish 19 / Lichess Cloud Eval / Syzygy are hard-locked fail-closed to post-game / archived / standalone analysis screens only; Lichess WebViews enforce strict HTTPS origin/port pinning (`LichessSecurity`).
   - **Spotify:** Zero DRM, entitlement/Premium spoofing, audio-capture weakening, opaque native `.so` shims, or ad-bypass hooks (enforced statically by `SpotifyExtensionSyncTest`); `SpotifySettingsActivity` is non-exported (`exported="false"`); opt-in Android Auto enforces scoped `isAllowedCarCaller` allowlist.
   - **All Apps:** Biometric/PIN App Locks enforce fail-closed `ensureUnlocked`/`confirmSensitiveChange`, `CancellationSignal` identity guards, per-window `FLAG_SECURE` ownership tracking, exclude security keys from portable JSON backups, and remain immune to `Master Pause` & Safe Mode; sensitive private-message, diagnostic, and JSON-backup clipboard writes attach `android.content.extra.IS_SENSITIVE = true` (API 24+); zero log-only stubs (unviable `ShowRemoveContactPatch` honestly removed under Section 27).
3. **Bilingual Parity & Portability:** Every app provides instant Vietnamese / English localization, diacritic-insensitive live search, `Master Pause`, and allowlisted secret-redacted JSON settings backup/restore.
4. **License & Upstream Hygiene:** All community Morphe repositories integrated across all 10 apps are GPL-3.0 compatible and credited in root [`NOTICE`](../NOTICE) and per-app `THIRD_PARTY_NOTICES.md`.
