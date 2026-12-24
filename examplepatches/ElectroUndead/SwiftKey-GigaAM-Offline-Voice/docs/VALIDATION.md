## 0.7.28 source checks

The catalog check covers all 75 IDs and style paths against SwiftKey 9.13.21.4. Darkness Transparent was selected on Vivo before the wider index cleanup. The other themes have not been individually tested on a device.

## Historical results

# Validation

> The sections below describe the validation history. The current acceptance of bundles **0.7.25** (19 patches, SwiftKey 9.13.21.4) and **0.7.25-beta.1** (19 patches, SwiftKey Beta 9.13.22.5) is summarized in the top section; earlier acceptances (`0.7.16`, `0.7.15`, `0.7.11`, `0.7.10`, `0.7.1`, `0.6.0`) are kept below.

## Historical bundle 0.7.25 / 0.7.25-beta.1 (2026-12-23, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Changes since 0.7.22: replaced Unicode symbols on all 24 graphic buttons of the Text editing panel with a uniform `24×24` vector `KeyIconDrawable` (`25dp`, `1.8dp` stroke) and aligned the overlay top edge to `282dp` cleanly below the prediction strip; verified visually on physical Vivo V2419A and via `--validate --bytecode-mode FULL` (`18/18` standalone, `19/19` clone, `18/18` beta).

## Bundle 0.7.22 / 0.7.22-beta.1 (2026-12-22, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Changes since 0.7.21: streamlined Morphe Manager list to 19 public patches (hid 4 technical patches as internal dependencies of GigaAM, merged 3 privacy patches into `Disable telemetry and tracking`); verified `--validate --bytecode-mode FULL` (`18/18` standalone, `19/19` clone, `18/18` beta).

## Bundle 0.7.21 / 0.7.21-beta.1 (2026-12-22, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Changes since 0.7.20: hid `Fix dash and hyphen spacing` from the public Morphe list as an internal dependency of `Custom layouts`; verified `--validate --bytecode-mode FULL` (`24/24` standalone, `25/25` clone, `24/24` beta) and confirmed `res/raw/punctuation_default.json` rules applied automatically.

## Bundle 0.7.20 / 0.7.20-beta.1 (2026-12-22, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Changes since 0.7.19: lowered Text editing panel overlay height to `272dp` so SwiftKey's prediction/candidate strip stays fully visible above the panel; verified visually on physical Vivo V2419A.

## Bundle 0.7.19 / 0.7.19-beta.1 (2026-12-22, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Changes since 0.7.18: added separate Morphe patch **Text editing panel** (`default = true`, 5x6 D-pad overlay invoked by swipe down on spacebar with cursor, direct `setSelection` selection mode, word/line select, case toggle, clipboard actions, monochrome clipboard icon, haptic feedback & press highlight) and a live toggle in Mod settings.

- `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain`: BUILD SUCCESSFUL on both `main` (`0.7.19`) and `beta` (`0.7.19-beta.1`).
- Morphe `--validate --bytecode-mode FULL`:
  - `main` standalone (`com.touchtype.swiftkey`): **25/25**, `success=true`, `failedPatches=[]`, `171 129 495 B`;
  - `main` clone (`com.touchtype.swiftkey.modded`): **26/26**, `success=true`, `failedPatches=[]`, `171 129 495 B`;
  - `beta` (`com.touchtype.swiftkey.beta`, `9.13.22.5`): **25/25**, `success=true`, `failedPatches=[]`, `287 869 283 B`.
- Packaging checks: `arm64-v8a` only, `assets/ggml-small-q4_1.bin` absent, `extractNativeLibs="false"`, all `.so` (18/16), `resources.arsc` and `res/raw/fx_*` (13) stored (`ZIP_STORED`), `zipalign -P 16 -f 4` verified, signed with the same keystore.
- Live check on physical **Vivo V2419A** (Android 17, OriginOS 7, ADB): `standalone`, `clone` and `beta` installed via `adb install -r` (`Success`) and launched with zero `AndroidRuntime:E` errors; 5x6 Text editing panel (`✎`, `Aa`, `≡`, `<···>` + arrows, Cut/Copy/Paste, Tab/Enter/Space) verified live in **Google Keep** and **WPS Office**; Mod settings toggle verified visually.

## Bundle 0.7.18 / 0.7.18-beta.1 (2026-12-22, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Changes since 0.7.16: runtime custom layout import (`.json` / `.zip`) in Mod settings; RU/EN/ES device-language UI localization (PR #2 by `50P15`, Closes #1); "Not enough space" fix (`extractNativeLibs="false"` kept, `.so` stored uncompressed and 16 KB aligned); single-language `Kirhe` layouts restored (29 layouts: 17 RU + 12 EN); full English translation of repo/docs and Morphe Manager author credits.

- `gradlew.bat buildAndroid :extensions:swiftkey:test --no-daemon`: BUILD SUCCESSFUL on both `main` (`0.7.18`) and `beta` (`0.7.18-beta.1`), including `I18nTest` and `ToolbarSettingsActivityTest` (RU / EN / ES).
- Morphe `--validate --bytecode-mode FULL`:
  - `main` standalone (`com.touchtype.swiftkey`): **24/24**, `success=true`, `failedPatches=[]`, `171 125 399 B`;
  - `main` clone (`com.touchtype.swiftkey.modded`): **25/25**, `success=true`, `failedPatches=[]`, `171 125 399 B`;
  - `beta` (`com.touchtype.swiftkey.beta`, `9.13.22.5` lean): **24/24**, `success=true`, `failedPatches=[]`, `173 005 321 B`.
- Packaging checks: `arm64-v8a` only, `assets/ggml-small-q4_1.bin` absent, `extractNativeLibs="false"`, all `.so`, `resources.arsc` and `res/raw/fx_*` stored (`ZIP_STORED`), `zipalign -P 16 -f 4`, signed with the same keystore.
- Live check on MuMu emulator (Android 15, portrait 1080x1920): runtime `.json` and `.zip` layout import (`tufi_kirhe_arrows.zip`, RU + EN Kirhe arrows) imported in one tap, survived `force-stop` restart, typing + `< >` arrows + long-press hints verified, one-tap Reset restored built-in layout; all mod entries on home screen localized in Russian (`Настройки мода`, `Буфер обмена с Mac`, `Настройка панели`).
- Live check on physical **Vivo V2419A** (Android 17, OriginOS 7, ADB): `standalone`, `clone` and `beta` installed via `adb install -r` (`Success`); Russian home screen and **"Звук и вибрация"** verified; `clone` and `beta` `GigaAmSettingsActivity` launch cleanly; both **GGUF** (`GigaAM-Dev`) and **ONNX** (`GigaAM v4`) open the dictation panel and actively listen (`Говорите сейчас` + Android mic indicator) with zero `AndroidRuntime` errors.

## Bundle 0.7.16 / 0.7.16-beta.1 (2026-12-21, SwiftKey 9.13.21.4 and Beta 9.13.22.5)

Change 0.7.16 vs 0.7.15: `Kirhe` keeps only paired layouts — the regular RU+EN/EN+RU pair and the arrow pair; the four single-language Kirhe layouts were removed (25 custom layouts: RU15 + EN10). A separate pair with arrows at the top right of the digits (the former 0.7.18) was cancelled by the owner and never published.

- Morphe `--validate --bytecode-mode FULL`: main **24/24** (`com.touchtype.swiftkey`) and **25/25** (`com.touchtype.swiftkey.modded`) on stock 9.13.21.4; beta **24/24** (`com.touchtype.swiftkey.beta`) on stock beta 9.13.22.5 (APKMirror bundle, only base + arm64 + en/ru + xxhdpi merged: 44.7 MB, `res/raw-*/lp.zip` exactly en+ru), `failed=0`.
- Extension JVM tests and catalog generation: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain` — passed (main and beta worktree).
- APK contents: `arm64-v8a` only, `resources.arsc` and all 13 `res/raw/fx_*` stored (`ZIP_STORED`), `.so` compressed (`DEFLATED`), `assets/ggml-small-q4_1.bin` absent, same signing key (`5b9cb820...`). Sizes: main standalone/clone 95 042 199 B each, beta 98 683 401 B; `.mpp` main 59 673 689 B, beta 59 677 114 B.
- Live check on the MuMu emulator (both builds — main standalone and beta):
  - `Kirhe RU+EN` by default: the `En` button switches to the English layout with the English bottom row without jumping, back via `Ru` too; digits `0–9` scaled down, `-` normal;
  - **"Sound & vibration"** section opens without errors; `logcat`: `Registered 25 custom layouts`, `Resolved 25/25`, `AndroidRuntime:E` clean (only the service SIGSEGV of uiautomator);
  - Vivo was not restarted in this run (install is blocked by an OriginOS confirmation on screen); for main, install and settings opening on Vivo are confirmed in the 0.7.15 round.
- Not checked in this run: live GigaAM voice dictation (ONNX/GGUF, dictation code unchanged in 0.7.16; fully exercised in 0.7.15 on Vivo). The stock banner "Enabled languages: Russian" is left as is (appears once before OK/language change, not suppressed).

## Bundle 0.7.15-gigaam-mods (2026-12-21, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` on the compact original APK 9.13.21.4 (`base` + `arm64-v8a` + `ru`/`en`/`uk` + `xxhdpi`/`xxxhdpi`, without `Camera` and extra `LanguagesBundled`): **24/24** (`com.touchtype.swiftkey`) and **25/25** (`com.touchtype.swiftkey.modded`), `failed=0`.
- Extension JVM tests and catalog generation: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain` — passed.
- Contents of both built APKs (`80.3 MB` each): `arm64-v8a` only, `resources.arsc` and all 13 `res/raw/fx_*` stored (`ZIP_STORED`), `.so` compressed (`DEFLATED`, `extractNativeLibs=true`), `assets/ggml-small-q4_1.bin` absent, `res/raw/punctuation_default.json` contains rules for `-`, `—` and `–`, same signing key (`5b9cb820...`).
- Live check on the MuMu emulator (Android 15, `1440x3120`):
  - the `En` / `Ru` button switches `Kirhe RU+EN (arrows)` ↔ `Kirhe EN+RU (arrows)` both ways;
  - digits `0–9` scaled down (`0.78`), the `-` key in `Kirhe` renders correctly both with and without hint watermarks;
  - typing into the "Try your settings" field produced the exact string `'hi-a hi-a hi — hi — hi – hi'` (hyphen without spaces and with auto-space removed, em dash `—` and en dash `–` with single spaces on both sides, no doubling);
  - **"Sound & vibration"** section opens without errors; the `clone` (`com.touchtype.swiftkey.modded`) starts alongside the original; `logcat` (`AndroidRuntime:E`) clean.
- Not checked in this run: physical Vivo device (disconnected by the owner), live GigaAM voice dictation (ONNX/GGUF, dictation code unchanged), `beta` branch.

## Bundle 0.7.11-gigaam-mods (2026-12-18, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` on the original 9.13.21.4 APK: all **24/24** (regular package `com.touchtype.swiftkey`) and **25/25** (clone `com.touchtype.swiftkey.modded`) patches apply without errors (`failed=0`).
- Extension JVM tests and catalog generation: `gradlew.bat buildAndroid :extensions:swiftkey:test generatePatchesList --console=plain` — passed.
- Contents of both built APKs (`v0.7.11`, 100.5 MB each): `arm64-v8a` only, `libsherpa-onnx-jni.so` and `libtranscribe_jni.so` present, stock model `assets/ggml-small-q4_1.bin` stripped (`hasWhisper=0`), all 13 `res/raw/fx_*` and `resources.arsc` stored (`ZIP_STORED`), same signing key (`5b9cb820...`).
- Live check on Redmi Note 7: clone `SwiftKey-GigaAM-9.13.21.4-mods-0.7.11-clone-signed.apk` installed over `0.7.9` with the same key; space-bar swipe with `Kirhe (RU+EN)` and `Kureichyk (EN)` selected cycles exactly 2 layouts without the extra stock `RUSSIAN_WIN`; **"Sound & vibration"** opens without errors (`Sound profile` available); `logcat` (`AndroidRuntime:E`) clean.

## Bundle 0.7.10-gigaam-mods (2026-12-17, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` on the original 9.13.21.4 APK: all **25/25** patches apply without errors (`failed=0`).
- Extension JVM tests: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain` — passed.
- Built APKs (`0.7.9` regular and clone, ~100.5 MB): `arm64-v8a` only, `libsherpa-onnx-jni.so` and `libtranscribe_jni.so` present, stock model `assets/ggml-small-q4_1.bin` stripped (`hasWhisper=0`), all `res/raw/fx_*` stored (`ZIP_STORED`), 67th theme `black_glossy_tight` added under `assets/themes/` (130 files, entry in `themelist.json`).
- `.mpp` manifest (`0.7.10`): `Name: SwiftKey GigaAM Offline Voice & Mods`, `Author: ElectroUndead (based on M1zir, gusruben, Tanh, kureichyk)`, `Version: 0.7.10`. The remote source `raw.githubusercontent.com/.../patches-bundle.json` was verified on Redmi Note 7 and Vivo (Morphe Manager loaded `0.7.10`).
- Live check on Redmi Note 7: clone `0.7.9` installed over `0.7.8` with the same key, theme **`Black Glossy Tight`** selected and rendered cleanly, 29 custom layouts (`Kirhe`, `Llerik`, etc.) and the `123` panel with BB-codes work, **"Sound & vibration"** opens without errors, `logcat` (`AndroidRuntime:E`) clean.

## Bundle 0.7.1-gigaam-mods (2026-12-17, SwiftKey 9.13.21.4)

- Morphe `--validate --bytecode-mode FULL` on the original 9.13.21.4 APK: all 21 patches apply (run with all patches enabled); the default set — 8/8 applies in a default run. Enabling patches by name (`-e` + `--exclusive`) is more reliable than `--ei` indexes: Morphe's internal bundle order differs from `patches-list.json`.
- The `patches-list.json` catalog from the built MPP contains 21 public patches for SwiftKey 9.13.21.4; 8 patches enabled by default. Compatibility target is 9.13.21.4 only.
- Extension JVM tests: `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain`.
- Live check on Redmi Note 7 (Android 15, USB), 2026-12-17 on the default build (8 patches, regular package): typing works (text visible in a Google Keep note); the GigaAM settings screen opens, both models are installed from saved app data, engine (ONNX/GGUF) and mode (streaming / "On stop") toggles work both ways; the voice panel opens and listens (mic indicator, "Speak now"/"Listening..."). Dictation was driven by the agent through the phone's TTS (speaker → mic): in ONNX streaming and GGUF "On stop" the recognized fragments reached the input field — both insertion branches (streaming and stop path) work; accuracy of the source is low due to the single-device acoustic loop, real human speech needs separate confirmation. The toolbar editor opens our settings screen, the clipboard panel opens, the themes screen opens, the account screen shows an existing Microsoft session and OneDrive backup (no fresh sign-in in this run). "Arabic 123 (legacy)" is present in Languages: the layout was selected and rendered live; the Arabic language was removed afterwards and user settings restored. `logcat` clean (no FATAL EXCEPTION or AndroidRuntime exceptions). The default keyboard was returned to GboardSamsung after the check. A separate run on the same Redmi validated the build with all 20 patches (no clone, regular package): extra symbols work live on the Russian layout (long-press "с" opens the " " row, slide inserts "«", "п" offers the dash variant) and on English (added temporarily: long-press "c" opens the same row; e/a show stock alternatives) — English was removed afterwards, only Russian stayed. Pinned clipboard works live: copied the words another/party/we, pinned the another card via the "Pin" menu, after copying again ("угу") the pinned card with the pin badge stayed first in the panel. "Mod settings" opens with all toggles (rainbow trail, ripple, watermarks, Capital I, two-finger input, debug log). The `com.touchtype.swiftkey.modded` clone installed alongside the regular package: both coexist, the clone keyboard enables and types (character inserted into the note field). `logcat` clean in this run (only uiautomator service lines). After all runs the default keyboard was returned to GboardSamsung, `stay_on_while_plugged_in` reset to 0.
- Regression on 9.13.19.3 was not tested on this branch: the 19.3 APK is not on the machine, the branch targets 21.4 only. Bundle 0.6.0 for 19.3 stayed on the release branch.

## Bundle 0.6.0-gigaam-mods (2026-12-16, SwiftKey 9.13.19.3)

- The `patches-list.json` catalog from the built MPP contains 21 public patches for SwiftKey 9.13.19.3; 8 enabled by default.
- Extension JVM tests: 18/18 (see the 0.6.0 section in CHANGELOG); command `gradlew.bat buildAndroid :extensions:swiftkey:test --console=plain`.
- The catalog from the built MPP matched the committed `patches-list.json` (checked by `git diff --exit-code -- patches-list.json`).
- Russian UI and log export: verified live on Redmi Note 7 and Vivo V2419A ("Export logs" creates a log file).
- Microsoft sign-in without browser check: verified live on Redmi on the regular `com.touchtype.swiftkey` package — the browser error dialog disappeared, the account was picked up, OneDrive backup succeeded. On the clone (`com.touchtype.swiftkey.modded`) Microsoft's server rejected the request before the password (`redirect_uri` not registered) — a server limitation, not a patch bug.
- 66 themes: verified live on Redmi and Vivo (Blue and Hidden Gems applied).
- Extra symbols: patch files compared with the donor byte for byte (568/568 layouts matched); live on Redmi checked the Russian layout (С opens the «» row, П inserts —). The English layout is included but was not verified live.
- x86/x86_64 builds: verified by contents only (built, no GigaAM libraries by design); not run on an emulator.
- GigaAM dictation: both models (ONNX and GGUF) and both modes (streaming and "On stop") were checked during development on Redmi with text appearing in the input field; a rerun is needed for each new build.

## Version 0.4.0 (2026-11-24)

Added the optional **Mac clipboard sync** patch, using the same original SwiftKey
9.13.19.3 ARM64 APK and pinned tools listed below.

- All six patches applied in one pass with `--validate --bytecode-mode FULL`. The APK
  rebuilt and signed.
- `VerifyPatchedApk.java` now checks that `KeyboardService.onCreate`, `onDestroy`,
  `onWindowShown` and `onWindowHidden` each start with the matching
  `MacClipboardSync` call, and that `onCreate` passes the service itself.
- The combined output passed 394 clipboard behavior assertions, 380 layout behavior
  assertions with 144 structural and resource checks, and the toolbar and telemetry verifier.
- The manifest holds the private settings activity, and the home settings screen
  holds its entry.
- The compiled `MacClipboardClient` and `MacClipboardPairing` ran on a JVM against
  SyncClipboard 3.3.4 on a Mac over Tailscale. A sent clip reached the Mac
  clipboard, and a fetch returned it with the same hash. An unreachable first
  address fell back to the second in 3 seconds, and later requests took about
  120 ms. A wrong key pin, a wrong password and a malformed pairing code were refused.

Not yet tested on a phone: the clipboard listener, polling while the keyboard is
shown, the Keystore-encrypted pairing file and the settings screen.

## Version 0.3.1 — 2026-11-11

Corrected the Arabic legacy variant after the user's device screenshots showed
that v0.3.0 exposed a different layout with the same visible name. The intended
variant is `ARABIC_3_WESTERN`, not `ARABIC_WESTERN`.

- Layout-only and all-five-patch APKs rebuilt and signed with strict fingerprints.
- Each output passed 380 layout behavior assertions and 144 structural/resource
  checks. New checks decode the binary key maps and assert the letter arrangement
  in standard, compact and PC modes: middle row ends in ط, the third bottom-row
  letter is و, and there is no dedicated ؤ key. Long-press ؤ is preserved.
- A negative fixture confirms the modern variant has a dedicated ؤ key.
- The new verifier rejects the actual incorrect v0.3.0 APK output.
- The combined output also passed 394 clipboard behavior assertions and the
  upstream toolbar/telemetry verifier.
- Previous tests checked chooser behavior and unchanged resources but did not
  establish which of the two identically labeled layouts the user intended.
  The new key-level checks address that gap.

Physical-device confirmation of the corrected arrangement is still pending.
Users updating from v0.3.0 must reselect Arabic 123 - Legacy in Languages.

## Version 0.3.0 — 2026-11-11

Added **Restore Arabic 123 legacy layout** as a fifth selectable patch, using the
same original SwiftKey 9.13.19.3 ARM64 APK and pinned tools listed below.

- Arabic patch alone: strict fingerprint validation, APK rebuild and signing passed.
- All five patches together: strict validation, rebuild and signing passed.
- Actual emitted layout DEX: 295 behavior assertions and 111 structural/resource
  checks passed on each output. Covers all four Arabic model configurations,
  existing legacy entries, default selection, other languages, repeated reads,
  immutable results and unchanged stored pack data.
- Combined output: all 394 clipboard behavior assertions and the upstream
  toolbar/telemetry DEX verifier passed again.
- Repatching the restored-layout APK is rejected without producing an APK.
- Original Arabic legacy key-map resource files are unchanged; native layout enum,
  selection and persistence code are preserved.

See [Arabic layout evidence and reproduction](docs/ARABIC_LAYOUT.md). The tests
execute a limited model of the emitted DEX, not Android ART. No attached Android
device was available. Actual chooser/preview, typing, long-press characters,
symbols, compact/PC variants and selection after restart still need device tests.

## Version 0.2.0 — 2026-11-10

## Verified input and tools

- Upstream: murilosimao/swiftkey-patch v0.1.1,
  commit `2d6d054b387d5b39a8d35d35d335a478a542306b`.
- APK: Microsoft's public `SwiftKey-9.13.19.3.zip`, ARM64 member
  `SwiftKey-9.13.19.3-1236467760-market-release-arm64-v8a.apk`.
- Original APK SHA-256:
  `8963433d9a3a06b794c51e06fc26505ffd13f1e1b07dff210cbcb1821f96f542`.
- Official download: https://assets.swiftkey.com/files/SwiftKey-9.13.19.3.zip
- Version listing: https://support.microsoft.com/en-us/swiftkey-keyboard/for-microsoft-swiftkey-commercial-partners
- Morphe Desktop 2.1.1 / Patcher 2.3.0; R8 9.5.29; Gradle 9.7.1;
  Kotlin 2.4.21; JDK 21; Android SDK 36.
- Build/analysis host: Linux ARM64. No attached Android device.

## Implementation evidence

`Lu90/v;->b(J)Z` is the local clipboard age predicate. It converts one hour to
milliseconds and tests the entry's timestamp, pinned flag, and auto-added flag.
The patch prepends a false return. It does not change timestamps or set entries
to pinned.

The save-time predicate in `Lnh0/c;->invoke` combines explicit deletion with age
expiry. It and the surrounding `Lu90/l;->b` / `Lu90/o;->j` cleanup/save path are
unchanged, preserving deletion while removing the age condition's effect.
Local storage uses an ArrayList and `sk_clipboard.json`; the inspected add,
load, save, and clipboard adapter paths do not impose a fixed local count cap.

`Lu90/v;->compareTo(Object)I` originally narrowed the timestamp subtraction to
32 bits. This can reverse chronological order for entries about 25 days apart.
Two instructions are replaced by `cmp-long` and `nop`; pinned-first branches
stay intact.

## Completed checks

| Check | Result |
|---|---|
| Build Android MPP and generated catalog | Passed |
| Apply clipboard patch alone to original APK, strict fingerprint validation | Passed |
| Rebuild and sign clipboard-only APK | Passed |
| Apply all four selectable patches to original APK, strict validation | Passed |
| Rebuild and sign combined APK | Passed |
| Inspect/exercise emitted DEX using VerifyClipboardPatch.java | 394 behavior assertions passed on each output |
| Exact expiry and ordering edits | Passed |
| Deletion, pin/unpin, save and load methods unchanged | Passed |
| Original 30-day sorting overflow reproduced; patched result corrected | Passed |
| Upstream emitted-Dex toolbar/telemetry verifier on combined output | Passed |
| Reapplying clipboard patch to already modified APK | Correctly rejected; no output APK |
| Upstream ToolbarSelectionTest | 6 tests passed |
| Upstream ToolbarSettingsActivityTest | 8 tests could not run: Robolectric native runtime unsupported on Linux ARM64 |

The 394 behavior assertions execute the actual output instructions using a small
limited DEX interpreter. They cover pinned/unpinned entries, auto-added/manual
entries, one-hour/day/month/year timestamps, long integer extremes, ordering,
and reproduction of the stock comparator bug. This is an execution-model check,
**not execution on Android ART**. Unsupported instructions cause failure.

Full upstream test invocation attempted 14 tests: 6 passed and the other 8 failed
during test-environment setup with:
`The Robolectric native runtime is not supported on Linux (aarch64)`.
The six pure-JVM tests were also rerun successfully on their own.
The unrelated toolbar UI tests remain a validation limitation.

## Reproduce

After building and obtaining the same original APK:

```sh
./scripts/patch.sh /path/to/original.apk
```

For all four patches, omit `--exclusive --enable` when invoking Desktop manually,
then run both `scripts/VerifyClipboardPatch.java original.apk combined.apk`
and the upstream `scripts/VerifyPatchedApk.java combined.apk` with the Desktop JAR
on the Java classpath. Use `--validate --bytecode-mode FULL`.

## Device acceptance checks still required

1. Import the MPP in Morphe Manager on Android and apply only the clipboard patch
   to an original 9.13.19.3 APK.
2. Enable Remember copied items; copy several distinct text clips without pinning.
3. After more than 60 minutes, copy another clip, close/reopen the keyboard and
   app, then restart the phone. Confirm older clips remain and can be pasted.
4. Copy more than 100 distinct clips. Confirm old clips remain after restart.
5. Delete an old clip; reopen/restart and confirm it stays deleted.
6. Pin/unpin clips, verify pinned-first behavior, and exercise search/edit.
7. Test month-old entries and a realistically large history for latency.
8. If using cloud sync or images, test those separately; neither is an unlimited
   archive promised by this patch.

Real-device retention, Android Manager loading, performance at very large counts,
and other CPU APK variants have not been validated. Original APKs, decompiled
app code, test APKs, and signing keys are excluded from the source distribution.
