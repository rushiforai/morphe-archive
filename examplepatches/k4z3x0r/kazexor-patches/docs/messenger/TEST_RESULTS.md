# Messenger X0R — Automated & Real-Device Verification Results (`85` Curated Flagship Patches • `590.0.0.12.199` & `589.0.0.118.98`)

All test results below are bound strictly to real builds, real bytecode audits, and real physical Android 15 (`49d8c506`) device runs.

## 00. Curated 85-Patch Flagship Suite (`167 -> 85` • Default iOS 27.3 RC Liquid Glass & 590 ModularSync Fix)

| Metric | Messenger `590.0.0.12.199` (`com.facebook.orca.xorqa`) | Messenger `589.0.0.118.98` (`com.facebook.orca.xorqa589`) |
| :--- | :--- | :--- |
| **Patched APK Size & SHA-256** | `123,263,853` B · `8fd2b8dc2712f0538de6edfa2d76b9753e4e00f62a505596a310c5baf29d8a57` | `120,637,982` B · `bc8b6af69301217b202e4b711bfedb25a0f4d2acd128e7bcea11960e75cd1b87` |
| **Morphe CLI (`patches-1.92.0.mpp`)** | **`85 / 85` applied, `0` failed** (`40.1s`) | **`85 / 85` applied, `0` failed** (`97.3s`) |
| **Bytecode & Signature Audit** | `apksigner --min-sdk-version 26` **PASS** · `dexdump -c` **`20 / 20` PASS** | `apksigner --min-sdk-version 26` **PASS** · `dexdump -c` **`21 / 21` PASS** |
| **590 ModularSync & Liquid Glass Proof** | `shouldSuppressModularMarkRead` hooked = **`True`** · Liquid Glass hooked = **`True`** | `shouldSuppressModularMarkRead` hooked = **`True`** · Liquid Glass hooked = **`True`** |
| **Physical Android 15 (`49d8c506`, API 35)** | `art_verify_gate=PASS` (`hard_errors=0`, `4737ms`) · Cold start alive (`PID 20179`, `0` fatals) · `zaxor-messenger://settings` (`MessengerSettingsActivity` visible, `0` fatals) · Clean uninstall | `art_verify_gate=PASS` (`hard_errors=0`, `3776ms`) · Cold start alive (`PID 21210`, `0` fatals) · `zaxor-messenger://settings` (`MessengerSettingsActivity` visible, `0` fatals) · Clean uninstall |
| **Gradle & Contract Gates** | `:extensions:messenger:test` + `:patches:test` (`MessengerExtensionSyncTest` 85-patch 1:1 contract + Liquid Glass default-ON + forbidden broken-590 token lock) + `:patches:checkAndroidApi` (`0` API 26 violations) **PASS** | Same |

---

## Historical Verification Archive

All test results below are bound strictly to the final verified **Messenger X0R** suite + **Studio v5 Bento & Liquid Glass Hub** (100% zero stubs).

## 0A. BUG-032 Local Read Receipts, Blue Checkmark & Persistent Badge Fix (`v1.65.1`)

| Metric | Verified Value |
| :--- | :--- |
| **Target Messenger Version** | `com.facebook.orca` `589.0.0.118.98` (`versionCode 347826165`, `minSdk 28`, `targetSdk 37`) |
| **Default-128 APK (`messenger-589-x0r-default.apk`)** | `120,113,694` bytes — SHA-256 `C46D73B77463D7A4BA1CD289575B5A18A06A8B5B5D41AEBAD2BFA672B8C8284E` (`apksigner RC=0`, `dexdump 21/21 PASS`, `d8 --min-api 28 RC=0`) |
| **Clone APK (`messenger-589-x0r-clone.apk`, `com.facebook.orca.x0r`)** | `120,113,694` bytes — SHA-256 `48FBF272A7AF9E1B98213342B43E8D91BF5E649CCFF40D6A3A6EDD6992B8D0F5` (`apksigner RC=0`, `dexdump 21/21 PASS`, `d8 --min-api 28 RC=0`) |
| **4 Isolated Single-Patch APKs (`--exclusive`)** | `only-auto-local-read` (`225CF6EF...`), `only-mark-read-button` (`45C43B8B...`), `only-local-read-state` (`9361C700...`), `only-hide-read-receipts` (`23DE83C3...`) — all `apksigner RC=0`, `dexdump 21/21 PASS`, `d8 RC=0` |
| **Static, Unit, Contract & Quality Gates** | `:extensions:messenger:test` (`24/24 PASS`, incl. `ValueEqualSummary` identity-settling regression), `:patches:test` (16 DEX bridge assertions), `:patches:checkAndroidApi` (AnimalSniffer API 26 `0` violations), `portfolio_quality_gate.py --strict-warnings` (`blockers=0, warnings=0`), `d8` SDK validation across Android 7 (`android-24`), 15 (`android-35`), 16 (`android-36`), 17 (`android-37.2`), and 18 (`android-38.0-beta1`) (`5/5 RC=0`) |
| **Non-Root Android 12 (`127.0.0.1:16544`, SDK 32, `SU=NO_SU`)** | **`A12_NONROOT_ALL_PASS=True` + `39/39` Real ART Hook Tests PASS**: Full Default-128 + all 4 isolated single-patch APKs installed non-root, ART `verify` PASS, `applied=127, safeMode=false`, live search (`"read locally"` → 3 default-ON switches; `"blue checkmark"` → 1 default-ON switch), toggle OFF/ON persisted across `am force-stop`; `LocalReadArtVerifier` Phase 1 + Phase 2 (fresh ART process cold restart) **39/39 PASS** directly executing patched `OpaqueParcelable`, `X.2k2.A0K` (1-on-1, Group, Community `A0N=3`, identity DiffUtil settling, +180s clock skew, new incoming message), `X.4xT.A00`, `X.XtC.zaxorGuardModularMarkRead`, `X.8BK.zaxorInterceptMarkRead/Unread`, blue checkmark single-tap (zero remote Seen), `UnreadBadge` (`3→1`), Master Pause, server resync, and all-OFF stock restoration |
| **Physical ARM64 Android 15 (`49d8c506`, SDK 35)** | **`A15_UPGRADE_AND_REAL_ART_PASS=True` (`39/39` PASS)**: Rebuilt `com.facebook.orca` & `com.facebook.orca.x0r` installed + ART `verify` PASS, Settings UI/search/default-ON/force-stop persistence PASS, live Frida verification of `INBOX_SUPPLIERS`, `INBOX_COORDINATORS`, `LX/7Wh;.A0D`, and all 39/39 real ART Phase 1 + Phase 2 bytecode-hook checks PASS (`0` fatals/VerifyErrors/ANRs) |
| **Remaining Limitation** | Live over-the-network two-account Meta-server messaging between two distinct logged-in Facebook accounts was not executed because `com.facebook.orca` had no second test account logged in on the device during this session; user approved shipping `v1.65.1` with this documented cleanly. |

---

## 0. Wave E5.1 Verified Build & Non-Root E2E (`163` Patches • `5DB8BB8D...`)

| Metric | Verified Value |
| :--- | :--- |
| **Patched APK (`messenger-589.0.0.118.98-x0r-all161-vi.apk`)** | `120,302,110` bytes — SHA-256 `5DB8BB8D60765DFD28AC43B80BA890DA2915919683CC95624A53BC8363010A9F` |
| **Independent Final Audits (Post-Wave E5.1)** | `code-reviewer`: **APPROVE — NO BLOCKERS** (0B/0W/0N) · `security-auditor`: **SECURITY AUDIT PASS** (`0C / 0H / 0M`) |
| **Patches Applied (`589.0.0.118.98`)** | **`161 / 161`** stock-package patches applied (`163` total incl. opt-in `Clone install` & `GmsCore support`, `0` errors) |
| **Static & Bytecode Gates** | `apksigner verify`: **PASS (`RC=0`)** · `dexdump -c`: **`21 / 21` PASS** · Full 10-extension Gradle suite (`519` tasks) + `:patches:checkAndroidApi`: **100% PASS** |
| **Genuine Non-Root Android 12 (`127.0.0.1:16544`, `SU=NO_SU`, Dual-FIFO)** | **`7 / 7` PASS (`MESSENGER_WAVED_PASS=True`)**: install `7.86s`, `art_verify=True`, `studio_v5_hub_rendered=True` (cold-start deep link), `reversible_quick_profile_undo=True` (`Tàng hình → Hoàn tác`), `undo_cleared_snapshot=True`, `wave4_url_cleaner_visible=True` (`fbclid` search), `zero_fatals=True`, **`TOTAL PSS: 361,323 KB`**, cleanly uninstalled & both FIFO locks released. |

---

## 1. Verified Final Build Artifacts & Checksums (Wave 3 & Wave 4)

| Artifact | Size (bytes) | SHA-256 | Signature & Bytecode Verification |
| :--- | ---: | :--- | :--- |
| Stock APK (`com.facebook.orca` `589.0.0.118.98`, `versionCode 347826165`) | `186,915,162` | `8C47C0B71841075E076FBD46998017914DFCDC5472A57FBBDCFECDB1EA4CE97E` | Meta v3.1 (`911d6044...`) + Legacy (`e3f9e1e0...`) |
| **Patched APK — Full All-159 Vietnamese Default (`messenger-x0r-589-all159-vi.apk`, `-e "Settings menu" -O defaultLanguage=vi`)** | `120,248,862` | `9CA53E68C895DBF6811D3B251E2BC59124DE8C196402C329BD2A5CD6F9A188DC` | `apksigner verify`: **PASS** (v2); `dexdump -c` `21/21` **PASS**; `d8 --min-api 28` **RC=0** |
| **Patched APK — Full All-159 Bilingual (`messenger-x0r-589-all159.apk`)** | `120,248,862` | `90ABBF1DFE1815D6C893A6B623300DAEB366B246B1A36E3FE04F82DE3F7DD792` | `apksigner verify`: **PASS** (v2); `dexdump -c` `21/21` **PASS**; `d8 --min-api 28` **RC=0** |
| **Patched APK — Default-124 Vietnamese Default (`messenger-x0r-589-default124-vi.apk`, `-e "Settings menu" -O defaultLanguage=vi`)** | `119,777,822` | `7262DF03DC8E4A3D78C4D2E12BB5007E4EBD4C49A12E22BA5BA2323846A81933` | `apksigner verify`: **PASS** (v2); `dexdump -c` `21/21` **PASS**; `d8 --min-api 28` **RC=0** |
| **Patched APK — Default-124 Bilingual (`messenger-x0r-589-default124.apk`)** | `119,777,822` | `37B89EB6DB2165362CDCA2949786CCB4AD76C6996EC64550B84D6F0A54178BC6` | `apksigner verify`: **PASS** (v2); `dexdump -c` `21/21` **PASS**; `d8 --min-api 28` **RC=0** |
| **Validation APK — Clone + GmsCore (`messenger-x0r-589-clone-gms-validation.apk`, `6/6` patches)** | `118,848,030` | `EC483FC9E9CBA157DF4AA34CFF5143C2CCCE97C7E2E372F578B53AA167A92703` | `apksigner verify`: **PASS** (v2); `dexdump -c` `21/21` **PASS**; `d8 --min-api 28` **RC=0** |

---

## 2. Static, Unit, Contract, API & Bytecode Gates

| Gate | Command / Tool | Outcome | Details |
| :--- | :--- | :---: | :--- |
| Extension JUnit 4 Suite | `:extensions:messenger:test` | **PASS** | Covers all `160` `MessengerPatchFeature` entries (100% pure VI/EN), Wave 3 helpers (Call Recording WAV streamer, Quiet Mode timer/nightly schedule, Special Contacts tracking, Scheduled Messages queue, Local Read reconciliation, Material You dark remapping, Tab Bar opacity, Avatar rounding, Quicksnap Replay/Save/Select All), diacritic folding, Master Pause, conflict guard, and JSON backup round-trip. |
| Patch Contract & Non-Root Hygiene Suite | `:patches:test` (entire repository) | **PASS** | All multi-app tests + `MessengerExtensionSyncTest` (`161` unique Messenger patches, `160/160` 1:1 `MessengerFeatureId ↔ MessengerPatchFeature` sync, all DEX bridges across `26` extension classes verified, Meta signatures verified, `0` hardcoded `LX/*`, `0` hardcoded MobileConfig/FRSC IDs, `0` forbidden root/Xposed references). |
| Android API 26 Compatibility | `:patches:checkAndroidApi` (AnimalSniffer) | **PASS** | `0` API violations after D8 desugaring. |
| Dual Independent Adversarial Reviews | Java & Premium UI Auditor (`661e1f3d`) + Kotlin & Emitted 21-DEX Auditor (`45ba3a81`) + Visual QA (`96895329`) | **APPROVED** | All **44 findings** (`28` Java/UI + `16` Kotlin/Emitted-DEX) resolved and verified directly inside emitted DEX/manifests; Visual QA **PASS** on Obsidian Aurora Glass Control Hub v3. |
| Strict Patch Application (All-159, Default-124 & Clone/GmsCore) | `morphe-desktop-2.6.3-all.jar patch --exclusive` | **PASS** | `159/159` standard + `124/124` default-ON + `6/6` Clone/GmsCore (`161/161` patches live-verified on `589.0.0.118.98`, `0` errors/warnings); `-e "Settings menu" -O defaultLanguage=vi` verified inside emitted DEX. |
| DEX Structural & Checksum Audit | `dexdump -c` on all 21 output DEX files | **PASS** | `21 / 21` DEX files passed (`0` failures) across all 5 signed APKs. |
| SDK `d8` Verification on New/Modified DEXes | `d8 --min-api 28` on `classes20.dex` & `classes21.dex` | **PASS** | Exit code `0` on all 5 signed APKs. |

---

## 3. Coordinated Real-Device Verification Matrix (`OVERALL_TORTURE_E2E_PASS=True` on BOTH Devices)

All physical and non-root device testing acquired exclusive per-serial FIFO locks on BOTH host coordinators (`scripts/device_coordinator.py` and `tools/device-coordinator/zaxor_device_coordinator.py`), avoided disruptive global ADB commands and `logcat -c`, and verified clean coordinator release (`active: null, queue_length: 0` on both serials).

### 3A. Rooted Android 15 Physical Device (`Xiaomi 22081212G`, Serial `49d8c506`, SDK 35)

| Test Scenario | Final All-159 VI (`9CA53E68...`) | Evidence |
| :--- | :---: | :--- |
| Clean Install (`adb install -r -d`) | **PASS** (`17.66s`) | `Success`; `versionCode=2147483647`, `versionName=589.0.0.118.98`. |
| ART `dex2oat` Verify (`-m verify -f`) & Speed-Profile (`-m speed-profile -f`) | **PASS** (`4.25s` / `24.96s`) | `Success` across all 21 DEX files on Android 15 ART. |
| Cold Launch (`com.facebook.orca`) | **PASS** (`pid 21347`) | Resumed cleanly with zero crashes or ANRs. |
| Extension Init Log (`ZaxorMessenger`) | **PASS** (`applied=158`) | `Messenger X0R initialized (applied=158, safeMode=false)`. |
| Localized Dynamic Launcher Shortcut (`ShortcutManager`) | **PASS** | Registered `zaxor_messenger_x0r_settings` (`longLabel=Cài đặt Messenger X0R`). |
| Cold-Start Deep Link (`zaxor-messenger://settings`) | **PASS** | Opened directly in Vietnamese (`initial_lang_label="Tiếng Việt"`, splash hijack bypassed). |
| Premium Animated Control Hub v3 (Counter Pill, Filter Chips, Accordion, 1-Tap Preset) | **PASS** | Live `"80 / 158 đang bật"` pill, `"Riêng tư" → "Tất cả"` category chips, smooth accordion collapse/expand, and `"⚡ Siêu mượt 120Hz"` 1-tap preset all verified. |
| 100% Pure Vietnamese Full Scroll Audit (158 Features) | **PASS** | Reached bottom; **241 unique VI UI strings audited, `0` English leaks**. |
| Pure EN Audit & 3-Way Language Round-Trip | **PASS** | `0` VI leaks in EN mode; `Tiếng Việt ↔ English ↔ Tự động` round-trip verified. |
| Backup JSON Export / Valid Import / Corrupted JSON Fuzzing | **PASS** | Exported valid schema v1, imported cleanly, safely handled corrupted JSON without crash. |
| Diagnostics Modal (VI), Reset Confirm Dialog (VI), Master Pause, Message Log, Notes 500 & Auto-Save | **PASS** | Verified localized empty diagnostics state (`Trống — chưa có nhật ký chẩn đoán`), Reset confirm dialog, Master Pause `true`/`false`, Message Log modal, `500 ký tự` chip, and `Tự động lưu Quicksnap`. |
| Wave 2 & Wave 3 Modals (VI): Hidden Words, Auto Reply, Home Header & Interactive Vault | **PASS** | All 4 dialogs (`modal_hidden_words_vi`, `modal_auto_reply_vi`, `modal_home_header_vi`, `modal_wave3_vault_vi`) opened cleanly in pure Vietnamese and dismissed cleanly. |
| Diacritic-Free Search (`"chon tat ca"`, `"tu dong tra loi"`, `"che do yen lang"`), Quicksnap Suite & Conflict Guard | **PASS** | Wave 1, Wave 2 & Wave 3 diacritic-free queries matched; Quicksnap toggles & both conflict-guard directions logged cleanly. |
| Persistence Across `am force-stop` + Lifecycle Torture (Dark/Light + 3x Home/Resume) | **PASS** (`pid 23058`) | Settings persisted across force-stop; `0` `WindowLeaked` or crashes across config changes. |
| Warm Relaunch & Idle CPU / Memory | **PASS** | `pid 23058`, **`0.0%` process CPU** (`764%idle`), `TOTAL PSS: 355,304 KB`. |
| Full Timestamp-Scoped Logcat Audit | **PASS** | `0` fatal exceptions, `0` `VerifyError`/`NoSuchMethodError`/`NoClassDefFoundError`, `0` ANRs, `0` `WindowLeaked`. |
| Teardown | **PASS** | Kept installed on user device (`49d8c506`) as requested; both FIFO locks released cleanly. |

### 3B. Genuine Non-Root Android 12 Device (`Asus ASUS_AI2205_A`, Serial `127.0.0.1:16544`, SDK 32, `release-keys`, `ro.debuggable=0`, `NO_SU`)

See [`NON_ROOT_COMPATIBILITY.md`](NON_ROOT_COMPATIBILITY.md) for the complete non-root evidence table (`Final All-159 VI` APK `9CA53E68C895DBF6811D3B251E2BC59124DE8C196402C329BD2A5CD6F9A188DC`):
- **Install**: PASS (`7.29s`)
- **ART Verify / Speed-Profile**: PASS (`8.55s` / `9.41s`)
- **Cold Launch + Init + Localized Shortcut + Cold-Start Deep Link**: PASS (`pid 24133`, `applied=158, safeMode=false`, `longLabel=Cài đặt Messenger X0R`, `initial_lang_label="Tiếng Việt"`)
- **Premium Animated Control Hub v3 (Counter Pill, Filter Chips, Accordion, 1-Tap Preset) + Visual QA**: PASS
- **100% Pure VI Full Scroll Audit**: PASS (**299 unique VI strings audited, `0` English leaks**)
- **Pure EN Audit + 3-Way Language Round-Trip + JSON Export/Import/Fuzzing + Diagnostics (VI Empty) + Reset Confirm**: PASS
- **Master Pause + Message Log + Notes 500 + Auto-Save + All 4 Wave 2/3 Modals (Hidden Words, Auto Reply, Home Header, Interactive Vault)**: PASS
- **Diacritic-Free VI Search (`"chon tat ca"`, `"tu dong tra loi"`, `"che do yen lang"`) + Quicksnap Suite Toggles + Bidirectional Conflict Guard + Lifecycle Torture**: PASS
- **Warm Relaunch & Perf**: PASS (`pid 26793`, **`0.0%` CPU**, `392%idle`, `TOTAL PSS: 276,003 KB`)
- **Logcat Audit & Teardown**: PASS (`0` fatals, `0` verify errors, `0` ANRs, `0` `WindowLeaked`; cleanly uninstalled & both FIFO locks released)
