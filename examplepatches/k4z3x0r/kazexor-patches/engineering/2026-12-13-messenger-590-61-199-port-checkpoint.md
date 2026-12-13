# Messenger `590.0.0.61.199` Engineering Checkpoint & Release Package (`v3`)

- **Date:** `2026-12-13`
- **Repository / Branch:** `k4z3x0r/kazexor-patches` · branch `dev` (uncommitted working tree; zero external push/release performed)
- **Target Application:** Meta Messenger (`com.facebook.orca`) **`590.0.0.61.199`** (`versionCode 348023597`, `arm64-v8a`, `minSdk 28`, `targetSdk 37`)
- **Overall Classification:** **ROOT VERIFIED** (`22` patches live-verified on physical Android 15 device + `51` additional applied patches cold-start/stability/reboot verified + `10` opt-in patches `BUILD PASSED`) · **Non-Root: PARTIALLY VERIFIED** (static zero-root compliance 100% PASS; unrooted runtime **BLOCKED** by missing host hypervisor for x86_64 AVD and QEMU2 ARM64 host restriction).
- **Full 12-Column Implementation Matrix:** [`docs/messenger/IMPLEMENTATION_MATRIX_590_61_199.md`](../docs/messenger/IMPLEMENTATION_MATRIX_590_61_199.md)

---

## 1. Reproducible Artifact Inventory & SHA-256 Checksums

All test artifacts were built locally under `%TEMP%\mres\` using **Morphe Desktop CLI `2.7.0`** (`morphe-desktop-2.7.0-all.jar`), `zipalign -p 4` (`build-tools 36.0.0`), and `apksigner` with an isolated local test keystore outside Git (`CN=x0r-test`, cert SHA-256 `761398dcf878e88bbe3103abf5338730e577e8982d68eea5072fc62383de627f`; production `MORPHE_SIGNING_KEY` untouched).

| Artifact | Path (Local Scratch) | Size (Bytes) | Patch Count | SHA-256 Checksum |
| :--- | :--- | ---: | :--- | :--- |
| **Stock Reference APK** | `%TEMP%\mres\orca590.apk` | `103,975,840` | Stock (`com.facebook.orca`) | `027E3DCA7F743B93AC6DE42FB101056731B9A357381350FEEEDB9A422DA0FA72` |
| **Compiled Patch Bundle (`v3`)** | `%TEMP%\mres\patches-1.119.0-dev.1-messenger-v3.mpp` | `17,862,283` | `83` Messenger patches (`72` default + `11` opt-in incl. Clone) | `7B39A2CFB6970BF568C4218D5E8CE462F94BE76C1ADFA30CE0811BB6F23604C9` |
| **Clone Test APK (`v3`, signed)** | `%TEMP%\mres\orca590-clone-v3.apk` | `113,814,756` | `73 / 73` applied, `0` failed (`com.facebook.orca.x0r`) | `AC66C2885AB7EDB12270A270092CF7B00CD8EE86F1661CE5F0D5E497B9779DFB` |
| **Standard Test APK (`v3`, signed)** | `%TEMP%\mres\orca590-std-v3.apk` | `113,810,660` | `72 / 72` applied, `0` failed (`com.facebook.orca`) | `A7303634CC305E95441BA81E7D7D8C2DEF7F7A28E3FC15DC3FC45E893DD5DFC4` |

---

## 2. Build, Signing, Installation & Rollback Instructions

### A. Build & Gate Verification
```powershell
# 1. Run Messenger unit tests, 83-patch sync/hygiene contract, API 26 check, and build .mpp bundle
.\gradlew.bat :extensions:messenger:test :patches:test --tests '*Messenger*' :patches:checkAndroidApi :patches:buildAndroid --console=plain

# 2. Enforce strict GPL-3.0 / provenance attribution gate (must report errors=0, warnings=0)
python scripts/provenance_attribution_gate.py --strict
```

### B. Patching & Cryptographic Signing (Standard & Clone)
```powershell
# Standard (com.facebook.orca — 72/72 default patches)
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch -p patches-1.119.0-dev.1-messenger-v3.mpp -o orca590-std-raw.apk orca590.apk
zipalign -f -p 4 orca590-std-raw.apk orca590-std-aligned.apk
apksigner sign --ks <local-keystore> --out orca590-std-signed.apk orca590-std-aligned.apk
apksigner verify --print-certs orca590-std-signed.apk

# Clone (com.facebook.orca.x0r — 73/73 patches, installs beside stock Meta apps)
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch -p patches-1.119.0-dev.1-messenger-v3.mpp -e "Clone install" -o orca590-clone-raw.apk orca590.apk
zipalign -f -p 4 orca590-clone-raw.apk orca590-clone-aligned.apk
apksigner sign --ks <local-keystore> --out orca590-clone-signed.apk orca590-clone-aligned.apk
apksigner verify --print-certs orca590-clone-signed.apk
```

### C. Installation & Rollback Procedure
- **Install / In-Place Upgrade (preserves login & Vault):**
  - Clone: `adb install -r orca590-clone-signed.apk` (`com.facebook.orca.x0r`)
  - Standard (after removing Meta-signed stock if replacing): `adb install -r orca590-std-signed.apk` (`com.facebook.orca`)
- **Open Settings Hub:** Long-press `"Messenger"` header wordmark, tap floating `"X0R"` pill, or run `adb shell am start -a android.intent.action.VIEW -d zaxor-messenger://settings <pkg>`.
- **Rollback to Stock:**
  1. Export settings/vault via Aurora X0R Hub (`Xuất JSON` / `Xuất TXT`) if desired.
  2. Remove patched package: `adb uninstall com.facebook.orca.x0r` (Clone) or `adb uninstall com.facebook.orca` (Standard).
  3. Reinstall stock Meta-signed `orca590.apk`: `adb install orca590.apk`.

---

## 3. Changelog (`590.0.0.61.199` Engineering Cycle)

1. **Restored & Ported 82-Patch Curated Messenger Suite to `590.0.0.61.199`:**
   - Added `AppTarget(version = "590.0.0.61.199", minSdk = 28)` in `MessengerConstants.kt` and KazeXor GPL-3.0 provenance headers across all Messenger source files.
   - Fixed 2 `590.0.0.61.199` fingerprint drifts structurally: `UnsendSeveralMessagesPatch.kt` (`callsUnsendExecutor` structural matcher) and `ShowRecoveryCodePatch.kt` (dynamic FRSC resource-ID pair resolution).
2. **Engineered Clean-Room 4-Layer Recalled Message Vault (`83rd Patch`, `v1 -> v3`):**
   - Created `RecalledMessageVaultPatch.kt`, `MessengerRecalledVaultStore.java`, `MessengerRecalledMessageKeeper.java`, `MessengerRecalledVaultStudio.java`, and 6 JVM tests in `MessengerRecalledVaultTest.java`.
   - **Layer 1 (`MailboxMessageListAdapter`):** Structural zero-hardcoded-obfuscation resolution of `T6M`/`T6N` copy pairs, all 9 `Vsb` subclasses, `Photo` 9-field item builder, `VideoAttachment` + `VideoDataSource` (`X.6Qs` / `X.6Qu`) native reconstruction, `AudioMessage` native reconstruction, and `Spannable` crimson `[Đã thu hồi]` metadata.
   - **Layer 2 (`FbnDeleteMessageDeltaApplicator`):** Multi-hop subtype resolver (`LX/7B9; -> LX/7K1; -> LX/BxA;`) hooking `X.Dl2.CcT` + exact bytecode extraction of `deltaThreadMapField=A01`, `deltaMsgMapField=A02`, `deltaPayloadField=A00`, `deltaReplacementField=A02`, `deltaThreadField=A07`, `deltaMsgIdField=A04`, `deltaSenderField=A06`.
   - **Layer 3 (`LastMessageSnippetImpl`):** Live inbox snippet cache & crimson `[Đã thu hồi]` tombstone rewrite.
   - **Layer 4 (`NewMessageNotification`):** Background push message snapshot capture.
   - **Vault Studio & Archiver:** Confined 150 MB LRU local media archiver (25 MB/file cap, canonical containment, magic-byte sniffing, sidecar `.thumb.jpg` video poster generation via API-26-safe `MediaMetadataRetriever`), fullscreen `VideoView` + `MediaController` playback, inline `MediaPlayer` voice playback, diacritic-insensitive search, category chips, `EXTRA_IS_SENSITIVE` clipboard copy, and non-root `MediaStore` save/export to `Download/Zaxor/MessengerRecalled/`.
3. **Resolved Defects Found During Autonomous Debugging Loops:**
   - **D-001 (`Mark chats read locally`):** Added `OpaqueParcelable` bundle unwrapping in `MessengerInboxAndChatHelpers.extractThreadKeyFromBundle`; confirmed `msg_local_read_map` & `msg_local_read_held` populate and clear chat-row unread state (prior `"Tin chưa đọc"` label belonged to avatar Story ring).
   - **D-002 (Sender name polluted by avatar URL):** Added `sanitizeSenderName()` filtering `http(s)://`, `fbcdn.net`, `scontent.` inside `MessengerRecalledVaultStore` & `extractParticipantDisplayName`.
   - **D-003 (`T6M` copy pairs & `Photo.toString()` field collision):** Cleared `regToSrc` on `CONST*` opcodes and tracked `(fieldName, dexType)` pairs with `StringBuilder.append` type matching -> verified 9/9 exact `Photo` fields & native post-restart photo bubbles with 0 warnings.
   - **D-004 (Recalled video fell back to text card & no Vault video preview/player):** Implemented structural `VideoAttachment`/`VideoDataSource` native `VideoMessage` (`X.6cY`) reconstruction + `MediaMetadataRetriever` frame-0 thumbnail extraction + fullscreen `VideoView` player in Vault Studio. Verified 2 real 4.4 MB `0:14` videos play natively inline in chat (`Tắt tiếng, chưa nhấn`) and fullscreen in Vault Studio!
   - **D-005 (Layer 2 `LX/7B9;` 2-hop hierarchy + `vaFileSizeIdx`/`deltaThreadMapField` precision):** Added 6-hop `isSubtypeOf()` + separated `vaEndPosIdx=16` from `vaFileSizeIdx=17` and bound `deltaThreadMapField=A01` from `CcT` bytecode.

---

## 4. Test, Stability & Regression Evidence

### Automated Gates (`PASS 100%`)
- `:extensions:messenger:test` -> **PASS (`33/33` unit tests, including 6 Recalled Vault tests)**
- `:patches:test --tests '*Messenger*'` -> **PASS (83-patch sync contract, Meta cert check, zero-root / zero-Xposed static hygiene)**
- `:patches:checkAndroidApi` -> **PASS (Android API 26 AnimalSniffer)**
- `python scripts/provenance_attribution_gate.py --strict` -> **PASS (`sources=1131, modified_by=9, patches=403, errors=0, warnings=0`)**

### Physical Device Environment (Sensitive Identifiers Redacted)
- **Model:** Xiaomi 12T Pro (`Android 15 / API 35`, `arm64-v8a`)
- **Privilege Mode:** KernelSU root present on OS (note: Messenger X0R patches & extension execute purely in normal Android app sandbox with **0 root calls**; `su` was used only by test harness for inspecting `shared_prefs` and `files/` diagnostics)
- **Packages Verified:** `com.facebook.orca.x0r` (`applied=73, safeMode=false`, logged in) + `com.facebook.orca` (`applied=72, safeMode=false`, side-by-side coexistence, update-in-place, clean uninstall rollback)

### Verified Live Behavior Highlights (`0 FATAL`, `0 ANR`, `CRASH_BUFFER_HAS_ORCA=False`)
- **Recalled Vault (`VAULT_COUNT=12`):** 2 texts (`Hi beb`, `Hi`), 4 photos, 2 view-once photos, 2 videos (`4.47 MB` + `4.40 MB`, `0:14`, native `Tin nhắn video đã nhận` inline playback + `VideoView` fullscreen playback), 1 sticker; inbox snippet `[Đã thu hồi] Đã gửi một video.`; non-root MediaStore exports (`X0R_Messenger_Recalled_*.json`, `*.txt`, `X0R_Recalled_photo_*.jpg`, `X0R_Recalled_video_*.mp4`).
- **Privacy & UI Controls:** Floating `✓` button, `Mark chats read locally`, `Open settings from logo & menu` (`LOGO_LONGPRESS_HUB_OPEN=True`), floating `X0R` pill (`X0R_PILL_OPENED_HUB=True`), `Hide Create story tile`, `Hide Instants + button`, `Hide tab badges` (A/B verified on 5 unread messages), `Hide tab labels`, `Remove Meta AI` (Inbox + Search), `Hide Facebook buttons & shortcuts`, `Hide Suggested in Search`, `Preview chats on long press` + `Bigger chat preview` (`1,551 px` height), `Native floating tab bar` (`[93..1127]` floating pill) + `Translucent blurred chat bars`.
- **Stability & Reboot:** Cold start, warm start, background/foreground (`PID=30909`), landscape<->portrait rotation (`same=True`), low-memory `RUNNING_CRITICAL` (`PID=30909`), offline network loss (`OFFLINE_INBOX_RECALLED_SNIPPET=True`, `OFFLINE_CHAT_VIDEO_BUBBLE=True`, `OFFLINE_CHAT_PHOTO_BUBBLE=True`) & recovery, >12 `adb install -r` updates, side-by-side install/uninstall rollback, and full `adb reboot` persistence (`POST_REBOOT_PID=9066`, `POST_REBOOT_LOGGED_IN=True`, `POST_REBOOT_RECALLED_SNIPPET=True`, `POST_REBOOT_CREATE_STORY_STILL_HIDDEN=True`, `POST_REBOOT_INSTANTS_STILL_HIDDEN=True`).

### Remaining Blockers & Limitations
1. **Genuine Non-Root Runtime Execution (`BLOCKED` -> `PARTIALLY VERIFIED`):** Only connected physical device has KernelSU root; local x86_64 AVD (`xor-api35-nonroot`) cannot boot because Android Emulator Hypervisor Driver (AEHD/WHPX) is not installed on the Windows host, and `xor-api35-nonroot-arm64` is rejected by QEMU2 on x86_64 host.
2. **Untested Feature Triggers (`51` applied + `10` opt-in patches):** Cold-start, rotation, low-memory, update, and reboot passed for all 73 applied patches, but individual triggers (e.g., call recording, biometric lock prompt, xHE-AAC transcoding, voice note auto-save) require targeted interactive testing and remain honestly marked `PARTIALLY VERIFIED` / `NOT_RUN` in the 12-column matrix.
3. **Minor UX Polish:** `MessengerRecalledVaultStore.listEntries()` should explicitly sort by `recalledTimestampMs DESC` after reload so newest recalls always appear at index 0 regardless of reverse-scroll insertion order.
4. **Repository Scope Decision:** Restoring Messenger reverses the earlier `2026-12-10` 4-app pruning decision; working tree changes remain uncommitted pending owner review/authorization to commit or release.

---

### Update 4 (`v4`): Universal Crimson `[Đã thu hồi]` Media Badges via Native `MustacheMetadata` + Vault DESC Sort (`2026-12-13`)
- **Defect Resolved (`D-006`):** Restored native media bubbles (`PhotoMessage`, view-once photos, `VideoMessage`, `AudioMessage`, `StickerMessage`, files, links) lacked a visible in-chat `[Đã thu hồi]` marker.
- **Clean-Room Fix:** Structurally resolved Messenger's universal `MustacheMetadata` (`X.9LB`, key `X.6YH.A00`), `T6N.withMeta` (`A90`), and Litho Mustache renderer (`X.A2m.CZy` -> `UWm`/`MigText`) with zero hardcoded `LX/*` pins; hooked `shouldSuppressMustache()` (bypassing Meta's killswitch strictly for X0R badges) and `styleMustacheText()` (bold crimson `#E11D48` `Spannable`); attached type-specific badges (`[Đã thu hồi · Hình ảnh]`, `[Đã thu hồi · Ảnh xem 1 lần]`, `[Đã thu hồi · Video]`, `[Đã thu hồi · Tin nhắn thoại]`, `[Đã thu hồi · Nhãn dán]`, `[Đã thu hồi · Tệp]`, `[Đã thu hồi · Liên kết]`) to both live recalled `Vsb`s and post-restart reconstructed bubbles; sorted `MessengerRecalledVaultStore.listEntries()` strictly by `recalledTimestampMs DESC`.
- **v4 Artifacts (`%TEMP%\mres\`):**
  - Bundle `patches-1.119.0-dev.1-messenger-v4.mpp` (`17,868,003` bytes): SHA-256 `58064CFACD67DC7AE22DB72416BAD076DE096A286398444A60DD7B0C4F7CDA23`
  - Clone APK `orca590-clone-v4.apk` (`113,810,660` bytes, **73/73 applied, 0 failed**, `apksigner verify` PASS `CN=x0r-test`): SHA-256 `85CBF56CE3B64259344F9B51E2A5084F3187D864EAF64A121002BAAF0F51547A`
- **Live Device Verification (`Xiaomi 12T Pro`, `com.facebook.orca.x0r`, `applied=73, safeMode=false`, 0 warnings/errors):**
  - `[234,1032][708,1081] : [Đã thu hồi · Ảnh xem 1 lần]` rendered natively directly under recalled view-once photo bubble.
  - `[234,2077][570,2126] : [Đã thu hồi · Video]` rendered natively directly under recalled `0:14` video bubble.
  - `[234,702][624,751] : [Đã thu hồi · Hình ảnh]` rendered natively directly under recalled normal photo bubble.
  - `:extensions:messenger:test` -> **PASS (`34/34`)**, `provenance_attribution_gate.py --strict` -> **PASS (`errors=0, warnings=0`)**.

### Update 5 (`v5`): God-Mode Recalled/Edit History Vault + 5 New Clean-Room Wave 6 Patches (`83 -> 88` Patches, `2026-12-13`)
- **Mâm 1 — Recalled & Edit History Vault Upgrades:**
  - **Edit History Vault (`msg_recalled_edit_history`):** Detects live `TextMessage` edits in `MailboxMessageListAdapter` (`captureLiveVsb`), persists chronological version chains (`v1 -> v2 -> v3`) under `TYPE_EDITED` in `MessengerRecalledVaultStore`, renders bold warm amber `[Đã sửa · Gốc: "..."]` directly inside the edited `TextMessage` `Spannable` body (surviving Messenger's native `"Đã chỉnh sửa"` header), and adds a dedicated **`Đã sửa`** filter chip & chronological diff card (`Gốc: ...` -> `Hiện tại: ...`) in `MessengerRecalledVaultStudio`.
  - **Full Sticker (`X.6cW` `Photo` + `X.6cV` `Sticker`) & File Reconstruction:** Extended `extractStickerInfo` to read `Photo` on MSYS 590 `StickerAssetMessage` (`X.6cW.A00`) alongside `Sticker` (`X.6cV.A00`), kept live recalled stickers visually in-chat with crimson `[Đã thu hồi · Nhãn dán]`, and added `Mở tệp`/`Lưu về máy` actions for `TYPE_FILE` in Vault Studio.
  - **Instant Recall Alert Notification & Deep Link (`msg_recalled_instant_alert`):** Fires deduplicated non-root Android local notifications (`zaxor_recalled_alerts`, API 26+, Android 13+ `POST_NOTIFICATIONS` guarded) deep-linking straight to `zaxor-messenger://recalled-vault?thread=<key>` handled by `MessengerSettingsActivity`.
  - **Per-Thread Vault Filter + Dedicated Vault Biometric/PIN Lock (`msg_recalled_vault_lock`):** Added horizontal per-thread/sender filter chips in Vault Studio + fail-closed `BiometricPrompt` (API 29+) / `KeyguardManager` (API 26–28) authentication gate excluded from JSON backups and preserved across settings resets.
- **Mâm 2 — 5 New Standalone Clean-Room Patches (`83 -> 88`, All Smart Recommended `default=true` + Live `isApplied()` Gating):**
  1. `ConfirmBeforeLikePatch.kt` + `MessengerWave6Helpers.java`: Structural dual hook on composer event bus (`DEFAULT_HOT_LIKE_EMOJI_STRING`) + HotLike sender plugin (`emojiSizeConverter` + `HotLikeSendEvent`) with reference-equality re-entry guard.
  2. `InlineTranslatePatch.kt` + `MessengerTranslatorEngine.java`: Structural hooks on message long-press action builder `(ThreadKey, VsY) -> ImmutableList` and More drawer (`MORE_ACTION_DRAWER_MENU_DIALOG_TAG`), surfacing a floating `🌐 Dịch (X0R)` pill with VI/EN/JA/KO/ZH live HTTPS translation on explicit user tap, 200-entry LRU cache, and optional pinned teal `[Dịch: ...]` Mustache badge.
  3. `PhishingLinkGuardPatch.kt` + `MessengerPhishingGuard.java`: Offline URL risk engine detecting Punycode (`xn--`), Cyrillic/Greek homographs, `@` authority spoofing, raw IP hosts, plain-HTTP credential baits, shorteners, and VN bank/Meta impersonation after shim unwrapping; hooks `MessengerBrowserLauncher` (`V` + suspend `Object` overloads), `InstagramLinkLauncher`, and `SecureContextHelper` (`"Start launchSystemBrowser"`).
  4. `MediaViewHdSaverPatch.kt` + `MessengerMediaHdSaver.java`: Hooks `MediaViewFragment.onViewCreated`, `onDestroyView`, and static `(MediaViewFragment, MediaMessageItem)V` updaters to attach a floating `⬇ HD` button saving full-resolution photos/videos via non-root `MediaStore` to `Download/Zaxor/Messenger/`.
  5. `SmartAutoReplyPatch.kt` + `MessengerAutoReplyEngine.java`: Structurally hooks `NotificationManagerCompat.notify(String, int, Notification)` (`"android.support.useSideChannel"` & `"NotificationManagerCompat"`), evaluates diacritic-insensitive CSV keywords (`*` wildcard), timed/daily midnight-wrapping Quiet Mode, per-thread cooldown, and self/echo anti-loop checks, dispatching direct replies via public Android `RemoteInput` + `PendingIntent`, configured via Settings Hub dialog.
- **Autonomous Debugging Fixes Resolved During Live Device Validation (`D-007` & `D-008`):**
  - **D-007 (`PhishingLinkGuard` bypassed on XMA link preview cards):** Live device test revealed XMA link cards route through `MessengerBrowserLauncher.A0I -> A05 -> SecureContextHelper(Context, Intent)Z` rather than the void overloads. Extended `PhishingLinkGuardPatch.kt` structurally to hook Kotlin suspend `Object` overloads (`Lkotlin/Unit;->INSTANCE`) and `SecureContextHelper` (`Start launchSystemBrowser`) -> re-verified live on `xn--vitcombank-l4a.xyz` XMA card, blocking Chrome launch cleanly with 3 explicit risk indicators!
  - **D-008 (`Edit History` inline badge hidden behind Messenger's native `"Đã chỉnh sửa"` header):** Live device test confirmed Vault captured `["Hello world edit v1", "Hello world edit v2"]`, but native edited header occluded the `MustacheMetadata` slot. Switched edited `TextMessage` rendering to `buildBadgedEditedTextFromLive` (`Spannable` body append in bold warm amber `#D97706`) -> re-verified live across cold restart (`Hello world edit v2\n[Đã sửa · Gốc: "Hello world edit v1"]`)!
- **Final `v5` Reproducible Artifacts (`%TEMP%\mres\`):**
  - Compiled Patch Bundle (`v5`): `patches-messenger-v5.mpp` (`18,065,517` bytes) — SHA-256 `15C7814BEE73114ACCBB2C2D72B82EECFD13602296DFBCF4330F4C9BC678BE95`
  - Clone Test APK (`com.facebook.orca.x0r`, **78/78 applied, 0 failed**, `apksigner verify` PASS `CN=x0r-test`): `orca590-clone-v5.apk` (`113,888,484` bytes) — SHA-256 `9A9DD93DEBB72F9811EF559B6A7475CB8A2DE6069A58C6C48E71FD66E0A56CC0`
  - Standard Test APK (`com.facebook.orca`, **77/77 applied, 0 failed**, `apksigner verify` PASS `CN=x0r-test`): `orca590-std-v5.apk` (`113,884,388` bytes) — SHA-256 `CC51D6BD6C1CE9F95FC4EFC0940162214C106FDA9928999DA9B1715308077058`
- **Live Device Verification (`Xiaomi 12T Pro`, Android 15 / API 35, `com.facebook.orca.x0r`, `applied=78, safeMode=false`, `FATAL_OR_ANR_COUNT=0`):**
  - Deep link `zaxor-messenger://recalled-vault` opened Vault Studio directly (`21 tin đã lưu`, `Đã sửa` chip showing `Gốc: Hello world edit v1` -> `Hiện tại: Hello world edit v2`).
  - Edited chat bubble persisted across cold start with inline `[Đã sửa · Gốc: "Hello world edit v1"]`.
  - Recalled sticker (`Coffee`) stayed visible in-chat with `[Đã thu hồi · Nhãn dán]` and survived cold start.
  - `Confirm before Like 👍`: intercepted tap on 👍 with `Gửi biểu tượng 👍?` (`HỦY`/`GỬI`).
  - `Inline Message Translator`: `🌐 Dịch (X0R)` pill -> live HTTPS translated `"Hello world edit v1"` to `"Xin chào thế giới chỉnh sửa v1"` -> pinned `[Dịch: Xin chào thế giới chỉnh sửa v1]` below chat bubble.
  - `Phishing & Punycode Link Guard`: intercepted XMA card `xn--vitcombank-l4a.xyz` before Chrome with `⚠ Cảnh báo liên kết đáng ngờ (X0R)` + 3 risk bullets.
  - `MediaView One-Tap HD Saver`: `⬇ HD` button at `[853,276][1016,369]` saved 4.39 MB `X0R_HD_Video_20261213_040910.mp4` to `/sdcard/Download/Zaxor/Messenger/` and detached cleanly on `onDestroyView`.
  - `Smart Auto-Reply & Quiet Mode`: Settings Hub editor verified (`Keywords`, `Reply`, `Cooldown 300s`, `+1h/+2h/+8h`, `Daily 23:00–07:00`); live remote push reply remains `PARTIALLY VERIFIED` in single-device harness.
  - Cold start + landscape<->portrait rotation regression: `PID=19973`, `applied=78, safeMode=false`, `FATAL_OR_ANR_COUNT=0`.
  - Gates: `:extensions:messenger:test` **PASS (40 tests)**, `:patches:test --tests '*Messenger*'` **PASS (88-patch contract)**, `:patches:checkAndroidApi` **PASS**, `provenance_attribution_gate.py --strict` **PASS (`errors=0, warnings=0`)**.

### `v6` — Exact Message Timestamps (`HH:mm:ss` & Per-Contact Timezone) (`89` Patches, `590.0.0.61.199`-Only)
- **New Clean-Room Patch #89 (`ExactMessageTimestampPatch.kt` + `MessengerTimestampHelper.java`):**
  - Live chat messages display exact `🕒 HH:mm:ss` (plus `dd/MM` on previous days) in muted slate Mustache slot, with dual-timezone rendering (`🕒 04:05:24 · UTC+9: 06:05:24`) whenever a per-contact or global display timezone differs from the device timezone.
  - Recalled text & media bubbles display both exact recall time and sent time to the second (`[Đã thu hồi · Video · 03:56:38 · Gửi 03:45:30]`, `[Đã thu hồi · 04:12:17 · Gửi 04:11:22]`, with `(UTC±H: HH:mm:ss)` in dual-TZ mode).
  - `MessengerRecalledVaultStudio` cards now display both `Gửi lúc HH:mm:ss · dd/MM/yyyy` and `Đã thu hồi lúc / Đã sửa lúc HH:mm:ss · dd/MM/yyyy`.
  - `MessengerSettingsDialog` adds global timezone presets + `Múi giờ riêng theo từng đoạn chat` dialog for 1-tap timezone assignment on the currently open chat.
- **v6 Artifacts (`590.0.0.61.199`):**
  - Clone `v6` (`79/79`, `0` failed): `orca590-clone-v6.apk` (`113,896,676` bytes, SHA-256 `38852C75DB34F53A56FB7EC0605F9ED3C36F3F6060A96E5DE7DBF4F0B071A07C`).
  - Standard `v6` (`78/78`, `0` failed): `orca590-std-v6.apk` (`113,892,580` bytes, SHA-256 `4ACCE1B1255B5C91916F68F67579CE2326B7F0E3F5919B470BF7E58F035F7523`).
- **Live Device Verification (`49d8c506`, Xiaomi 12T Pro, Android 15, `com.facebook.orca.x0r`, `applied=79, safeMode=false`, `FATAL_OR_ANR=0`):**
  - Live chat verified: `🕒 04:05:24`, `🕒 04:08:51`, `🕒 04:09:33`, `[Đã thu hồi · Video · 03:56:38 · Gửi 03:45:30]`, `[Đã thu hồi · 04:12:17 · Gửi 04:11:22]`.
  - Dual-timezone (`Asia/Tokyo · UTC+9`) verified live: `🕒 04:05:24 · UTC+9: 06:05:24`, `[Đã thu hồi · Video · 03:56:38 (UTC+9: 05:56:38) · Gửi 03:45:30]`, `[Đã thu hồi · 04:12:17 (UTC+9: 06:12:17) · Gửi 04:11:22]` (restored back to `device` default after verification).
  - Vault Studio verified live: `Gửi lúc 04:11:22 · 13/12/2026` + `Đã thu hồi lúc 04:12:17 · 13/12/2026`.
  - Gates: `:extensions:messenger:test` **PASS (41 tests)**, `:patches:test --tests '*Messenger*'` **PASS (89-patch contract)**, `:patches:checkAndroidApi` **PASS**, `provenance_attribution_gate.py --strict` **PASS (`errors=0, warnings=0`)**.

### `v8` — Full 22-Feature Clean-Room X0R Expansion (`111` Patches Total, `590.0.0.61.199`-Only)
- **100% Clean-Room Independent Implementation (`modified_by=0`, KazeXor-only branding & architecture):**
  - **Wave A (7 S-Tier Patches, #90–#96 — `MessengerWave7Helpers.java`):** `X0R Ephemeral capture & stealth screenshot`, `X0R Block in-app update nags`, `X0R Free landscape rotation`, `X0R Story freeze at end`, `X0R Silent incoming call shield`, `X0R Deep telemetry & Wi-Fi scan firewall`, `X0R Per-chat biometric vault lock`.
  - **Wave B (8 A-Tier Patches, #97–#104 — `MessengerWave8Helpers.java`):** `X0R Scheduled message dispatch queue`, `X0R Thread time-machine jump`, `X0R E2EE pinned message banner`, `X0R Universal view-once composer`, `X0R Inline floating video player`, `X0R Clipboard image paste bridge`, `X0R Native camera & longer Story bridge`, `X0R Clean inbox subtabs & anti-spinner`.
  - **Wave C (7 B-Tier Patches, #105–#111 — `MessengerWave9Helpers.java`):** `X0R Keyword message shield`, `X0R Stranger first-send guard`, `X0R VIP contact presence radar`, `X0R Custom chat audio studio`, `X0R Message action menu editor`, `X0R Batch chat select & restricted alerts`, `X0R Live call subtitles & car bridge`.
- **v8 Artifacts (`590.0.0.61.199`):**
  - Clone `v8` (`101/101`, `0` failed): `orca590-clone-v8.apk` (`113,962,212` bytes, SHA-256 `67B801D13B14663EE43153104D29C3975FB7BD70035E461CA13C7ADB52D336C7`).
  - Standard `v8` (`100/100`, `0` failed): `orca590-std-v8.apk` (`113,962,212` bytes, SHA-256 `F3521A5D1F916D201FA724B88AA879935B18AA2C050FD0AECBDBA2250CB20D4B`).
- **Live Device Verification (`49d8c506`, Xiaomi 12T Pro, Android 15, `com.facebook.orca.x0r`, `applied=101, safeMode=false`, `FATAL_OR_ANR=0`):**
  - `V8_PID=1723`, `V8_STUCK_SPINNER_COUNT=0 []` (inbox `"Đang tải thêm đoạn chat"` spinner cleanly eliminated).
  - Gates: `:extensions:messenger:test` **PASS (43 tests)**, `:patches:test --tests '*Messenger*'` **PASS (111-patch contract)**, `:patches:checkAndroidApi` **PASS**, `provenance_attribution_gate.py --strict` **PASS (`sources=1193, modified_by=0, patches=463, errors=0, warnings=0`)**.

---

## 5. Provenance, Dependencies & License Inventory

- **Project License:** `GPL-3.0-or-later` with Section 7(b)/(c) attribution terms in [`NOTICE`](../NOTICE).
- **Source Provenance (100% Clean-Room / Project-Owned):**
  - **Restored Project-Owned Base (`82` patches):** Restored from this repository's own Git history (`0783a47a^`), adapted independently for `590.0.0.61.199` with structural anchors and KazeXor headers (`modified_by=0` for Messenger).
  - **Newly Authored Original Clean-Room Feature (`83rd` patch — Recalled Message Vault):** Designed and written 100% from scratch (`RecalledMessageVaultPatch.kt`, `MessengerRecalledVaultStore.java`, `MessengerRecalledMessageKeeper.java`, `MessengerRecalledVaultStudio.java`, `MessengerRecalledVaultTest.java`).
  - **Behavioral Reference Repositories (Zero Code Copied):** `SysAdminDoc/HushMessenger`, `anhtuan1402/aqua-patches`, `RookieEnough/De-Vanced`, `Just-a-lurker/messenger-morphe-patches`, `rushiforai/morphe-patches`, `Prophet1218/Facebook-patches`, and `mnhqngl/quang-patches` were consulted strictly as behavioral feature references; zero third-party source code, proprietary algorithms, or distinctive implementation structures were copied.
- **External Build Dependencies:**
  - `Morphe Patcher / CLI` (`app.morphe.patches`, `2.7.0`, `GPL-3.0`)
  - `smali / dexlib2` (bundled via Morphe Patcher, `BSD-3-Clause`)
  - Android SDK Platform / `AndroidX` / `MediaStore` / `MediaMetadataRetriever` / `VideoView` / `MediaPlayer` standard Android public APIs (API 26+)
