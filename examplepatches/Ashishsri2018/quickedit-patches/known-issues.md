# Known Issues & Caveats

Project-specific caveats and Morphe patcher gotchas. Keep all caveats here rather than in `AGENTS.md`.

## Morphe patcher

- `Compatibility.appIconColor` must be `0xRRGGBB` (currently `0x4C60DC`); don't use ARGB/`toInt()`.
- Early return: `returnEarly()` for `V`, `returnEarly(null)` for object returns, `returnEarly(false)` for `Z`.
- `returnEarly` inserts an early return and leaves the original body as dead code; this is expected and passes DEX verification.
- `resourceXml("AndroidManifest.xml")`: materialize `.elements(...).toList()` before removing in a loop; remove permissions/meta-data with `it.remove()`, disable providers/services/receivers with `it.setAttribute("android:enabled", "false")`.
- `PatcherConfig(..., validate = true)` validates fingerprints; the default verifier is a no-op, and `SdkDexVerifier(File("/opt/android-sdk"))` enables DEX validation plus cross-DEX hierarchy validation.
- QuickEdit 1.12.13 contains pre-existing dangling `com.amazon.privacypass.*` references in `ads_mobile_sdk/zs0.smali` (inside `Lads_mobile_sdk/zs0;`). Consequently, `SdkDexVerifier.verifyDexDirectory` fails cross-DEX hierarchy validation even on the unmodified base, though per-DEX dexdump/D8 validation passes. The smoke-test harness wraps `SdkDexVerifier` with a `PerDexVerifier` that calls `delegate.verifyDexFile` for each DEX; this is a base-APK issue, not a regression from these patches.
- `writeApk(File)` triggers dex/resource compilation; call it after collecting the patch Flow.

## Target APK / fingerprints

- Obfuscated QuickEdit classes live in the default package; fingerprints must use raw smali descriptors (`LkM;`, `LMF;`, `LVQ;`, `LqG;`, `Lkv0;`, `Lx4;`, etc.), not jadx's `defpackage.*`.
- Do not early-return `LVQ.b` or `LVQ.f`: they host the exit-confirmation and save-success dialogs, not just ads. The exit handlers (`eM.c` for back-to-exit and `kB.c` for the exit menu) call `LVQ.b` and return before `finish()`; patching it makes both exit paths appear dead. `LVQ.f` replaces the save-success dialog/toast. Leave both intact and disable ad loading via `LVQ.c/d/e` and the ad loaders; the dialogs then show without ads.
- Fingerprints target exact obfuscated members; changing them requires re-analyzing the target APK (see `notes.md`).
- The base APK also has nested `assets/audience_network/classes*.dex`; patches do not inspect/modify those.
- Decoded 1.12.13 base APK resources/dex live at `/tmp/qe-1.12.13/*` and the jadx extraction under `/tmp` can disappear on reset. The base APK came from the APKPure XAPK because the APKMirror download is Cloudflare-blocked; its MD5 matches the expected APKMirror base.

## Build / environment

- `extensions/proguard-rules.pro` is referenced by `settings.gradle.kts`; keep it even though there is no extension module.
- Java 21 and Android SDK at `/opt/android-sdk` (`local.properties`) are required; offline builds work with `--offline`.
- `kotlinx-coroutines` is runtime-only in the template, so the smoke-test harness needs it added temporarily.
- No Android device/emulator is available; verification is DEX/manifest-based. Test APKs are unsigned and need signing for install.
