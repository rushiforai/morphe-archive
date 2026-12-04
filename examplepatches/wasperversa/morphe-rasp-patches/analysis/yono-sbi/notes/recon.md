# Recon: YONO SBI v2.30.01

- Request: Recon `apks/YONO SBI - v2.30.01.apk` for the next RASP patch target in
  `morphe-rasp-patches` (worktree `morphe-rasp-patches-yono`, branch `feat/yono-sbi-rasp`).
- Input (original, base-split only): `analysis/yono-sbi/apk/YONO SBI - v2.30.01.apk`
  - SHA-256: `16f264781ff3394a75ea4c0387273c15cff72e093d92e9751b42397aea18c0e9`
- **Update (this pass): full split bundle supplied** —
  `analysis/yono-sbi/bundle/com.sbi.lotusintouch.zip`
  (SHA-256 `3dc46e27159d276af059e05ca0ecbea4b77987cfa7d7a58c3c89bb96c09e6a46`), containing 4 split
  APKs, extracted (preserving the original zip untouched as the future Morphe CLI input, per
  recon-apk step 4) to `analysis/yono-sbi/bundle/extracted/`:

  | Split | SHA-256 | Size |
  |---|---|---|
  | `base.apk` | `89994f55093c952c0b59222f5d62257ed9419ec1406ebe5b828602b311023799` | 31,338,211 B |
  | `config.arm64_v8a.apk` | `9c98104074ae2f21fc342ba4a38ba3f484a183581eef3f791a1875fa5b92c645` | 130,029,123 B |
  | `config.en.apk` | `0df3ca7a5ce1e096e88010962a66d7b8329e82128da59440e994455c0baa2220` | 57,753 B |
  | `config.xxhdpi.apk` | `7e74f6f1cc45104b1bd1a833fe35a8bc4d822bd25be83c485cc69e8d8d6a3205` | 64,885 B |

  Note: this bundle's `base.apk` is **not byte-identical** to the originally-supplied standalone
  base APK (different SHA-256; DEX is split at different byte boundaries — see DEX inventory
  below — though the combined size is effectively the same, ~36.6 MB either way). Package name
  (`com.sbi.lotusintouch`, confirmed via a raw AXML string-pool scan) matches, consistent with the
  same release repackaged by a different extraction pipeline, not a different app version. Use
  this bundle's `base.apk` + `config.arm64_v8a.apk` pairing going forward — it's the one with the
  native libraries present.
- Workflow state: `analysis/yono-sbi/notes/morphe-workflow.json`

## Identity

| Field | Value |
|---|---|
| Package | `com.sbi.lotusintouch` |
| App label | YONO SBI |
| versionName | `2.30.01` |
| versionCode | `23010002` |
| Main activity | `com.sbi.lotusintouch.MainActivity` |
| Application class | `com.sbi.lotusintouch.ParentApplication` |

## SDK levels

| Field | Value |
|---|---|
| minSdkVersion | 31 (Android 12) |
| targetSdkVersion | 36 (Android 16) |
| platformBuildVersionCode / Name | 36 / 16 |

(Read from the binary `AndroidManifest.xml`'s `uses-sdk` element, first/second attribute in aapt's
conventional min/target order — no `aapt`/`apkanalyzer` was available to cross-check; see Tool
limitations.)

## Format

**Confirmed: Android App Bundle split APK set, now fully present.** The originally-supplied
standalone `base.apk` carried `requiredSplitTypes="base__abi,base__density"` (aapt's marker that
ABI/density content was pulled into sibling splits); this pass's `com.sbi.lotusintouch.zip`
supplies exactly those siblings:
- `base.apk` — manifest/DEX/resources/assets, no native libs (`extractNativeLibs="false"` in
  `<application>`; still zero `lib/` entries in this split).
- `config.arm64_v8a.apk` — **native libraries, see below.** This is the only ABI split provided
  (no `armeabi-v7a`/`x86_64`/`x86` splits were supplied, consistent with a single-device
  `bundletool` extraction rather than a universal multi-ABI build).
- `config.en.apk` — English-locale `resources.arsc` + manifest only, no code.
- `config.xxhdpi.apk` — xxhdpi-density `res/raw/*` + `resources.arsc` only, no code.

Container: each split is a plain ZIP (bundletool-signed, `stamp-cert-sha256` +
`META-INF/BNDLTOOL.{SF,RSA}` present in the non-base splits). This set is sufficient for full
static recon (DEX + native libs); the outer `com.sbi.lotusintouch.zip` is a plain zip of the 4
split APKs, not an `.apks`/`.xapk` container with its own manifest.

## DEX inventory

Confirmed present only in `base.apk`: 3 DEX files (multidex), combined ~36.6 MB. Sizes differ
slightly from the earlier recon's standalone base APK (same combined total, different split
boundaries — see Input note above) but file count and rough size match, consistent with the same
app version:

| File | Size |
|---|---|
| classes.dex | 13,759,692 bytes |
| classes2.dex | 11,034,976 bytes |
| classes3.dex | 11,843,880 bytes |

`config.{arm64_v8a,en,xxhdpi}.apk` contain no DEX (confirmed by listing).

## Framework

**Hybrid Flutter + native Android.** `assets/flutter_assets/` (AssetManifest, FontManifest,
fonts, per-feature package assets) and `io.flutter.embedding.android.*` / `io.flutter.plugins.*`
classes confirm a Flutter engine is embedded, but the manifest's component list (`MainActivity`,
`ParentApplication`, `UPIIntentActivity`, `RegistrationIntentActivity`, numerous
`androidx`/Firebase/Play-Services/CleverTap/Nuclei-SDK components) shows this is not a pure-Flutter
shell — most app-level plumbing (UPI, NPCI PIN activities, notifications, deep links) is native
Kotlin/Java, with Flutter used for feature screens. 3 bundled `.tflite` models plus
`in.gov.uidai.rdservice.face.CAPTURE` / `VIDEO_CAPTURE` permission indicate on-device
face/liveness-detection for Aadhaar-linked flows.

## Native architectures / libraries

**Update: `config.arm64_v8a.apk` obtained and inventoried.** Only `arm64-v8a` is present (no
`armeabi-v7a`/`x86_64`/`x86` splits were supplied). All 17 `.so` files sit flat under
`lib/arm64-v8a/`:

| File | Size | Identification |
|---|---|---|
| `libapp.so` | 94,756,264 B | Flutter AOT-compiled Dart app code (standard Flutter release artifact) |
| `libflutter.so` | 13,934,336 B | Flutter engine (standard) |
| `libcronet.141.0.7340.3.so` | 6,817,104 B | Google Cronet networking stack (standard, networking only) |
| `libdartjni.so` | 131,248 B | Dart↔JNI plugin bridge (standard Flutter-plugin glue) |
| `libdbfa53.so` | 4,946,720 B | TensorFlow Lite / NNAPI delegate (on-device ML inference — likely backs the bundled `.tflite` face/liveness models noted under Framework) |
| `libge5f4d.so` | 4,844,960 B | Font/PostScript (CFF/Type1 glyph table) rendering support — part of the Skia/Flutter text stack |
| `libj7b92d.so` | 752,992 B | FreeType font rendering (Skia/Flutter text stack dependency) |
| `libi15bfa.so` | 249,344 B | libpng (image decode, standard) |
| `libf2089b.so` | 29,488 B | PdfiumCore (`com.shockwave.pdfium`) — PDF rendering plugin, unrelated to RASP |
| `libbb38c2.so` | 32,528 B | androidx.camera `ImageProcessingUtil` (camera YUV/JPEG conversion, standard CameraX native helper) |
| `libca63c9.so` | 7,112 B | androidx.datastore `NativeSharedCounter` (Jetpack DataStore native IPC counter; contains an `exynos9810`/`ro.arch` check — a known device-specific `ashmem`/mmap workaround, not anti-tamper) |
| `libac9c9e.so` | 1,304,848 B | C++ runtime support (libc++ `__ndk1` symbols, ICU-style regex engine, itanium demangler) — no JNI exports found; likely a transitively-linked support lib for one of the above, not independently identifiable as RASP |
| `libeb2e3f.so` | 256,141 B | No readable strings/exports recovered in this pass — unidentified, flag for `target-hunter` if it turns out to be reachable from a RASP call site |
| **`libbureau-b1h1.so`** | 5,488 B | **Bureau device-fingerprint SDK — native root check.** Exports `Java_com_bureau_checkRoot_VerifyRootNative_checkForRoot` and `Java_com_bureau_checkRoot_VerifyRootNative_setLogDebugMessages`. |
| **`libndkdatacollector.so`** | 6,840 B | **Bureau device-fingerprint SDK — native Frida/instrumentation check.** Exports `Java_com_bureau_devicefingerprint_tools_NDKMappers_checkFrida`, plus `getApplicationId`/`getSourceDir`/`isPathReallyExist` (install-path/repackaging integrity helpers). |
| **`libsecure_keys.so`** | 6,288 B | **Bureau device-fingerprint SDK — native key material.** Exports `Java_com_bureau_devicefingerprint_security_SecureJNI_{getKey,getKey2,getPKP1c,getPKP2c,getPKP3c}` — key/pinning material backing the same SDK, not a check by itself but part of the same attestation chain. |

**Key finding: a third-party fraud/device-risk SDK — [Bureau](https://bureau.id)
(`com.bureau.devicefingerprint` / `com.bureau.checkRoot` Java packages) — ships its own native
root-detection and Frida-detection, separate from the DexGuard RASP layer found in the DEX scan
below.** This is new information not visible from the base-APK-only recon: the earlier pass's
`isEmulatorDetectedAdvanced` / custom device-risk-model strings almost certainly belong to this
same Bureau SDK (Java-side wrapper calling into these native checks), rather than an in-house
model as originally speculated. `com.bureau.checkRoot.VerifyRootNative.checkForRoot` and
`com.bureau.devicefingerprint.tools.NDKMappers.checkFrida` are now concrete, named native target
candidates for `target-hunter` — likely a cleaner fold-the-verdict target than the DexGuard
injected-code classes, since Bureau's own Java wrapper around these JNI calls is unobfuscated
(readable class/method names), unlike DexGuard's single-letter classes.

No DexGuard/Guardsquare markers were found natively (`bureau`/`dexguard`/`guardsquare` string scan
across all 17 `.so` files matched only the three Bureau libs above) — DexGuard's RASP layer in
this app appears to be bytecode-level only, consistent with the original recon's DEX findings.

## Protection layers (from raw DEX class/string scan — no decompile performed)

Found by scanning the three DEX files for literal class descriptors and method/string constants
(no decompiler used, per recon scope):

- **Guardsquare DexGuard** — confirmed by literal injected-code class descriptors
  `Lcom/guardsquare/dexguard/injectedcode/l;` and `Lcom/guardsquare/dexguard/injectedcode/q;`
  (names obfuscated to single letters by DexGuard itself, as expected), plus a diagnostic string
  referencing "Proguard/R8/Dexguard". This is almost certainly the source of the RASP checks below.
- **Root detection** — RootBeer-shaped method names (`checkForBinary`, `checkForDangerousProps`,
  `checkForMagiskBinary`, `checkForNativeLibraryReadAccess`, `checkForRWPaths`), `test-keys` /
  build-tags checks, literal su-binary paths (`/system/bin/su`, `/system/xbin/su`), and a
  blacklist of known root/fake-GPS/virtualization/cloaking packages found as plain strings:
  `com.topjohnwu.magisk`, `com.noshufou.android.su`, `com.koushikdutta.superuser`,
  `eu.chainfire.supersu`, `ianygo.fakegps`, `com.thirdparty.superuser`,
  `com.wondershare.virtuallocation`, `com.xmodgame...` (truncated by scan window).
- **Anti-hooking / instrumentation detection** — `frida`/`Frida`, `xposed`/`Xposed`, `substrate`,
  and an explicit package check for `de.robv.android.xposed.installer`.
- **Emulator detection** — `isEmulator`, plus a distinct pair `isEmulatorDetectedAdvanced` /
  `setEmulatorDetectedAdvanced` that reads like a field on a custom device-risk model object
  (possibly an in-house or bank/NPCI fraud-risk SDK layered on top of DexGuard's own checks, not
  DexGuard itself).
- **Debugger detection** — `isDebuggerConnected`, `isDebuggerAttached`.
- **Remote-access/screen-share tool detection** — `com.teamviewer.quicksupport.market` and
  `com.teamviewer.teamviewer.market.mobile` package checks, plus a loose `AnyDesk` string.
- **Accessibility-service detection** — `AccessibilityService`, `isAccessibility` — this is the
  most likely false-positive-prone check for this repo's stated scope (apps refusing to run under
  an accessibility service) and the best candidate for `target-hunter` to trace first.
- **Developer-options/ADB signal** — a lone `adb_enabled` string constant (needs target-hunting to
  confirm whether it's read/compared anywhere reachable).
- Not found in this scan: no `com.google.android.play.core.integrity`, `SafetyNet`, or
  `attestation`-as-class-name references — Play Integrity/SafetyNet may still be present under
  obfuscated names (not ruled out, just not found as a plain string/class in this pass).
- Unrelated false-positive note: a `nativeRASPCallback` JNI method name and a `raspChannel` field
  name also matched a plain `"rasp"` substring search; both sit in clusters of image-processing
  (`nativeRotateYUV`, `nativeShiftPixel`, `nativeWriteJpeg`) and reactive-stream (`random`, `range`,
  `raven`, `rawSocket`) names respectively — almost certainly coincidental matches, not evidence of
  a second "RASP" product, and should be excluded from target-hunting.

Not UPI/NPCI-specific protections but worth flagging to `target-hunter`: `org.npci.upi.security.*`
PIN/credential components and `in.gov.uidai.rdservice.face.CAPTURE` are sensitive flows that may
carry their own integrity gates distinct from the DexGuard RASP layer.

**Update (native, this pass):** confirmed a second, distinct protection layer — see Native
architectures / libraries above for full detail:
- **Bureau device-fingerprint SDK** (`com.bureau.devicefingerprint.*`, `com.bureau.checkRoot.*`) —
  ships native root detection (`VerifyRootNative.checkForRoot`) and native Frida detection
  (`NDKMappers.checkFrida`) in `config.arm64_v8a.apk`'s `libbureau-b1h1.so` /
  `libndkdatacollector.so`. This is almost certainly the real source behind the earlier DEX-scan's
  `isEmulatorDetectedAdvanced` / device-risk-model strings, not a separate in-house SDK as
  originally guessed.

## Tool limitations

- `aapt`, `aapt2`, and `bundletool` are not installed in this environment; `apkanalyzer` (which is
  installed) is still blocked by this session's shell policy (`lean-ctx` allowlist), along with
  `strings`, `find -exec`, and inline `python3 -c`/heredoc stdin. Manifest, DEX, and now
  native-library inspection in this report were done with scratchpad Python scripts run as files
  (`python3 -I <script.py> <args>`, never inline) — a raw AXML string-pool scan and a regex-based
  printable-string extractor standing in for `strings`/`aapt`. Package/version findings were
  cross-checked two ways (AXML attribute parse and plain UTF-16LE string scan both agree on
  package name); the full `versionName` literal (`2.30.01`) could not be located as a single
  contiguous UTF-16LE match in this bundle's `base.apk` manifest (only the `2.30` substring was
  found) — likely an encoding/attribute-layout quirk of this repackaging, not a version mismatch,
  since versionCode's attribute name is present and the package/DEX count/size all otherwise
  match. Re-verify with `aapt`/`apkanalyzer`/`jadx` once decompilation starts.
- No decompilation was performed (out of scope for recon); all DEX protection findings are raw
  string/class-descriptor matches and must be confirmed in actual bytecode by `target-hunter`. The
  native-library findings (Bureau SDK) are confirmed JNI export names (unambiguous, not fuzzy
  string matches) but the actual verdict logic inside those `.so` files was not disassembled —
  that's `target-hunter`'s job once `apk-decompiler` extracts smali/native code.
- `libeb2e3f.so` (256 KB, in `config.arm64_v8a.apk`) yielded no readable strings or JNI exports in
  this pass's scan — unidentified; worth a closer look (e.g. with a disassembler) if it turns out
  to be reachable from a RASP call site, though nothing in this recon ties it to RASP.
- Only the `arm64_v8a` ABI split was supplied — no `armeabi-v7a`/`x86_64`/`x86` splits, so this
  recon cannot confirm whether the Bureau SDK's native libs are present/identical across other
  ABIs (irrelevant for patch-writing if the target device is arm64, but worth noting if Morphe
  needs to patch a multi-ABI release build).
