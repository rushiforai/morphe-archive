# YONO SBI (com.sbi.lotusintouch) — Target Hunt: Bureau SDK fold-the-verdict RASP bypass

- Package: `com.sbi.lotusintouch`
- Version: `2.30.01` (versionCode `23010002`)
- Scope: fold-the-verdict bypass for Bureau's (bureau.id) bundled device-fingerprinting SDK's
  **native root detection** (`VerifyRootNative.checkForRoot`, `libbureau-b1h1.so`) and **native
  Frida/instrumentation detection** (`NDKMappers.checkFrida`, `libndkdatacollector.so`). Per
  `research/recon.md`, these are a third-party SDK's own checks, not DexGuard's in-house RASP
  layer surveyed separately — out of scope here.
- DEX layout: `VerifyRootNative`/`VerifyRoot`/`VerifyRoot$util.a` live in **classes2.dex**;
  `NDKMappers`/`HookingDetectionProvider` also live in **classes2.dex**. All smali paths below are
  under `smali/classes2/...` in this worktree's decompile tree.
- **Decoy warning (confirmed, not just a recon note)**: `smali/classes2/` additionally contains
  un-prefixed root-package decoys with colliding simple names —
  `smali/classes2/HookingDetectionProvider.smali` (no `com/bureau` package) and (per recon)
  `LNDKMappers;`/`LSecureJNI;` at the DexGuard-root level. Every fingerprint below pins the full
  `Lcom/bureau/...` descriptor to avoid matching these.

## Target counts

- **2 viable fold-the-verdict targets**, both smali-verified: YES.
  1. Root-check chokepoint: `Lcom/bureau/checkRoot/VerifyRoot;->checkForRootNative()Z`
  2. Frida-check chokepoint: `Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;->run()Z`
     (equivalently its sole private caller `isFridaPresentInMaps()Z` — see Target 2 notes).
- **0 rejected candidates** that looked promising but failed verification (one false-positive
  string match excluded before it became a candidate — see Rejected/Excluded section).

## Call-chain summary (how the two native results get consumed)

- `VerifyRootNative` (`smali/classes2/com/bureau/checkRoot/VerifyRootNative.smali`) declares the
  two JNI-backed methods with zero Java-side logic beyond the native call itself:
  ```
  .method public native checkForRoot([Ljava/lang/Object;)I
  .method public native setLogDebugMessages(Z)I
  ```
  No other Java code in the APK calls `checkForRoot` except `VerifyRoot.checkForRootNative()Z`
  (confirmed by `grep -rn checkForRoot smali/` across all three dex trees — the only non-declaring
  hit is the one call site documented in Target 1).
- `VerifyRoot` is Bureau's own bundled RootBeer-style class (`checkForBinary`,
  `checkForDangerousProps`, `checkForMagiskBinary`, `checkForRWPaths`, `checkSuExists`,
  `detectTestKeys`, `checkForRootNative`), all OR'd together into one aggregate `isRooted()Z`.
  **`checkForRootNative()Z` is the only one of those OR terms that is Bureau's *native* check**
  (JNI into `libbureau-b1h1.so`) — the others are plain-Java/file-system checks bundled in the same
  class. This matters for scope: patching `isRooted()Z` wholesale would also silence the unrelated
  file/binary/su checks, which is broader than "the Bureau native root check" the task asked for.
  `checkForRootNative()Z` is the precise, single-purpose chokepoint for the native result.
- `NDKMappers` (`smali/classes2/com/bureau/devicefingerprint/tools/NDKMappers.smali`) declares:
  ```
  .method public final native checkFrida()I
  .method public final native getApplicationId()Ljava/lang/String;
  .method public final native getSourceDir(Landroid/content/Context;)Ljava/lang/String;
  .method public final native isPathReallyExist(Ljava/lang/String;)I
  ```
  The only real consumer of `checkFrida()I` is
  `Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;->isFridaPresentInMaps()Z`
  (confirmed by `grep -rln checkFrida smali/` — the other two hits,
  `smali/classes/checkFrida.smali` and `smali/classes/androidx/webkit/WebViewClientCompat.smali`,
  are an unrelated root-package decoy class (`LcheckFrida;`, a `WebResourceRequest`/`Uri` helper
  with no relation to Bureau) and an AndroidX WebView callback that merely happens to invoke that
  decoy — both excluded, see Rejected/Excluded).
  `HookingDetectionProvider` is itself one of many `...devicefingerprint.datacollectors.*`
  "provider" classes (siblings seen as fields of an internal Bureau aggregator class, DexGuard
  named `Lfinal;`, alongside `SettingsDataSource`, `NetworkInfoProvider`, `DebuggableInfoProvider`,
  `CallInfoProvider`, `LocationInfoProvider`, etc. — confirmed via
  `grep -n HookingDetectionProvider smali/classes3/final.smali`), each presumably implementing a
  common `run()` collector contract Bureau's SDK polls. `run()Z` is therefore the correct,
  SDK-internal verdict boundary for the Frida check, one layer above the raw native call.

---

## Target 1: Bureau native root-check verdict (`VerifyRoot.checkForRootNative()Z`)

- Java orientation: `com.bureau.checkRoot.VerifyRoot#checkForRootNative()` (not present as
  separate decompiled Java in this pass — `VerifyRoot.java` jadx-decompiles with the same
  DexGuard-string-table / reflection-heavy noise seen in `VerifyRootNative.java`; smali read
  directly instead, per this agent's mandate).
- Smali file: `smali/classes2/com/bureau/checkRoot/VerifyRoot.smali`
- DEX: `classes2.dex`
- Method: `.method public checkForRootNative()Z` (lines 2951–3094)
- Registers/locals: `.locals 9`
- Purpose: Bureau's Java-side boolean wrapper around the native `checkForRoot` JNI call. Used as
  one OR term inside `VerifyRoot.isRooted()Z` (see call-chain summary above) but is independently
  callable and is the sole consumer of `VerifyRootNative.checkForRoot([Ljava/lang/Object;)I`'s
  result.
- Smali verified: YES

### Smali evidence (exact relevant block, from the method body)

```smali
    :cond_2
    new-instance v1, Lcom/bureau/checkRoot/VerifyRootNative;

    invoke-direct {v1}, Lcom/bureau/checkRoot/VerifyRootNative;-><init>()V

    :try_start_0
    iget-boolean p0, p0, Lcom/bureau/checkRoot/VerifyRoot;->loggingEnabled:Z

    invoke-virtual {v1, p0}, Lcom/bureau/checkRoot/VerifyRootNative;->setLogDebugMessages(Z)I

    invoke-virtual {v1, v4}, Lcom/bureau/checkRoot/VerifyRootNative;->checkForRoot([Ljava/lang/Object;)I

    move-result p0
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    if-lez p0, :cond_3

    sget p0, Lcom/bureau/checkRoot/VerifyRoot;->e1:I
    ...
    const/4 p0, 0x1

    return p0

    :catch_0
    :cond_3
    return v2          # v2 == 0 (const/4 v2, 0x0, set earlier in the method)
```

- Patch point: right after `move-result p0` (the fold point for "invoke native + move-result" per
  `FOUNDATIONS.md`'s pattern), insert `const/4 p0, 0x0` so the subsequent `if-lez p0, :cond_3`
  always takes the "not rooted" branch and the method always returns `v2` (`0`/`false`) — i.e.
  Bureau's native root signal is permanently folded to "no root detected", with
  `checkForBinary`/`checkSuExists`/`detectTestKeys`/`checkForMagiskBinary`/etc. (the non-native,
  non-Bureau-SDK-native checks bundled in the same class) left completely untouched.
- Expected control-flow effect: `isRooted()Z`'s `checkForRootNative()Z` OR-term always contributes
  `false`; overall `isRooted()` still correctly reflects any of the other RootBeer-style signals.

### Fingerprint strategy

```kotlin
object BureauCheckForRootNativeInvokeFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bureau/checkRoot/VerifyRootNative;",
            name = "checkForRoot",
            parameters = listOf("[Ljava/lang/Object;"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
```

- `definingClass`/`name`/`parameters`/`returnType` on the `methodCall` filter anchor on the
  **stable SDK method reference** (`VerifyRootNative.checkForRoot`), not on any app-owned
  obfuscated symbol — this is exactly the kind of stable, vendor-owned call Morphe's fingerprinting
  rules call for.
- No `classFingerprint`/outer-class restriction is declared because `VerifyRoot` itself is
  unobfuscated (`Lcom/bureau/checkRoot/VerifyRoot;`); if a future app build DexGuard-renames
  `VerifyRoot` (unlikely given the "DexGuard didn't rename these wrapper classes" finding), the
  `methodCall` filter on `VerifyRootNative.checkForRoot` remains valid as a class-search anchor
  regardless of the containing class's name — only the patch's *reference* to
  `BureauCheckForRootNativeInvokeFingerprint.originalMethod` for edit targeting would need to be
  re-resolved, not the filter itself.
- Patch mechanics: after matching, insert a `const/4 vX, 0x0` instruction immediately after the
  index of the matched `MOVE_RESULT` (reading the destination register `vX` from the matched
  `move-result` instruction, e.g. via `instructionMatches[1].getInstruction<OneRegisterInstruction>().registerA`)
  so the fold works regardless of the exact register the compiler happened to allocate (`p0` here,
  but do not hardcode `p0` in the patch — read it from the match).

### Limitations

- The OR-term nature of `isRooted()` means a sophisticated attacker-model concern does not apply
  here (this is a bypass for the intended RASP-false-positive use case, not a security boundary),
  but it does mean testers should confirm the device under test triggers *only* the Bureau native
  check (e.g. Frida/rooted-via-non-su-detectable-method) and not also one of the untouched
  RootBeer-style checks in the same class, or the overall `isRooted()` will still return `true`.
- Not verified against other app versions; only this pinned `2.30.01` build was decompiled.
- `UnsatisfiedLinkError` is already caught around the native call (`:catch_0` also falls through to
  `return v2`) — i.e. the native lib failing to load already yields "not rooted" today; this patch
  simply makes that the *only* outcome, which is a strict superset of existing graceful-failure
  behavior, not a new code path.

---

## Target 2: Bureau native Frida-check verdict (`HookingDetectionProvider.run()Z`)

- Java orientation: `com.bureau.devicefingerprint.datacollectors.HookingDetectionProvider#run()`
  (decompiled Java not read in this pass — file not present in the trimmed `decompiled/sources`
  tree under that package; smali read directly, consistent with this agent's "smali is source of
  truth" mandate).
- Smali file:
  `smali/classes2/com/bureau/devicefingerprint/datacollectors/HookingDetectionProvider.smali`
- DEX: `classes2.dex`
- Method: `.method public final run()Z` (lines 77–86)
- Registers/locals: `.locals 0`
- Purpose: public Bureau SDK "data collector" entry point (pattern-matches a `run()`-style
  collector contract shared with sibling providers `NetworkInfoProvider`, `DebuggableInfoProvider`,
  `CallInfoProvider`, `LocationInfoProvider`, etc., all held as fields of an internal Bureau
  aggregator class seen DexGuard-renamed to `Lfinal;` in `smali/classes3/final.smali`). Delegates
  directly to the private `isFridaPresentInMaps()Z`, which is the sole caller of
  `NDKMappers.checkFrida()I`.
- Smali verified: YES

### Smali evidence (full method + its sole private callee)

```smali
.method private final isFridaPresentInMaps()Z
    .locals 2

    const/4 v0, 0x0

    :try_start_0
    invoke-static {p0}, Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;->access$getNdkMappers$p(Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;)Lcom/bureau/devicefingerprint/tools/NDKMappers;

    move-result-object p0

    invoke-virtual {p0}, Lcom/bureau/devicefingerprint/tools/NDKMappers;->checkFrida()I

    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    const/4 v1, 0x1

    if-ne p0, v1, :cond_0

    return v1

    :cond_0
    return v0

    :catchall_0
    move-exception p0

    invoke-static {p0}, LgetConservativeHeadingErrorDegrees;->RemoteActionCompatParcelizer(Ljava/lang/Throwable;)V

    return v0
.end method


# virtual methods
.method public final run()Z
    .locals 0

    invoke-direct {p0}, Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;->isFridaPresentInMaps()Z

    move-result p0

    return p0
.end method
```

- Patch point (preferred — the outer, public chokepoint): in `run()Z`, immediately after
  `move-result p0`, insert `const/4 p0, 0x0` so `run()` always returns `0`/`false`, regardless of
  what `isFridaPresentInMaps()`/`checkFrida()` reported.
- Alternative patch point (equivalent effect, one level deeper): the same fold applied in
  `isFridaPresentInMaps()Z` right after its own `move-result p0` (before the `if-ne p0, v1, :cond_0`
  compare) — pick whichever is easier to fingerprint uniquely in `patch-writer`; `run()Z` is
  recommended because it is `public final` (a stable, documented-feeling SDK entry point) versus
  `isFridaPresentInMaps()Z` which is `private final` (implementation detail, access via
  `invoke-direct`, slightly more brittle as a fingerprint anchor across SDK versions).
- Expected control-flow effect: Bureau's Frida/hooking-detection data collector always reports
  "not hooked" to whatever aggregates `HookingDetectionProvider.run()`'s result inside Bureau's own
  SDK pipeline (not reverse-engineered further in this pass — out of scope once the chokepoint is
  this specific and this close to the native call; see Limitations).

### Fingerprint strategy

```kotlin
object BureauHookingDetectionProviderRunFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;" &&
            method.name == "run"
    },
    filters = listOf(
        methodCall(
            definingClass = "Lcom/bureau/devicefingerprint/datacollectors/HookingDetectionProvider;",
            name = "isFridaPresentInMaps",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
```

- `custom` restricts the match to the full package-qualified `Lcom/bureau/devicefingerprint/...`
  descriptor specifically to reject the confirmed root-package decoy
  (`smali/classes2/HookingDetectionProvider.smali`, no `com/bureau` prefix) that this app ships
  alongside the real class — per this task's explicit trap warning and the "never identify a
  fingerprint with obfuscated app class... names" rule, pinning the full descriptor via `custom`
  (not `name`-only matching) is the safe way to exclude it, since `name = "run"` alone is far too
  common to use as the sole class-selection filter.
- `methodCall(name = "isFridaPresentInMaps", ...)` additionally anchors on the one private method
  `run()` is known to call — this is an app/SDK-owned method name, so per the fingerprinting rules
  it would normally be disallowed as a *sole* anchor ("never identify a fingerprint with obfuscated
  app class, method, or field names") — but `isFridaPresentInMaps` is **not obfuscated** (DexGuard
  left Bureau's wrapper classes/methods with readable names, confirmed by direct smali read), so it
  qualifies as a legitimate, stable, vendor (not app)-owned symbol here, same reasoning that makes
  `VerifyRootNative`/`NDKMappers`/`checkForRootNative` safe to use as anchors elsewhere in this
  file.
- Patch mechanics: same as Target 1 — read the destination register off the matched
  `MOVE_RESULT` instruction rather than hardcoding `p0`.

### Limitations

- `HookingDetectionProvider.run()`'s caller inside Bureau's own aggregation layer (`Lfinal;` in
  `smali/classes3/final.smali`) was not traced further — `Lfinal;` is a large, DexGuard-obfuscated
  Bureau-internal class with ~25 constructor parameters (other `...devicefingerprint.*` data
  collectors), and tracing its full aggregate verdict was judged out of scope once a clean,
  SDK-owned (non-app-owned) chokepoint this close to the native call was found; if `run()` turns
  out to be invoked reflectively/dynamically rather than via a directly-matchable `invoke-*` in
  `Lfinal;`'s smali, `patch-writer` should re-confirm the call site resolves statically before
  relying on this being "the" chokepoint for whatever final signal the app acts on.
- The `custom` lambda signature above is illustrative of the *intent* (package-qualified class
  match) per `fingerprinting.md`'s documented `custom` filter; `patch-writer` should confirm the
  exact `custom` callback parameter types/names against the pinned `morphe-patcher 6f189f9` API
  before finalizing (not independently re-verified against the patcher source in this pass).
- Not verified against other app versions; only this pinned `2.30.01` build was decompiled.

---

## Rejected / excluded candidates

1. **`LcheckFrida;`** (`smali/classes/checkFrida.smali`) — a root-package, un-prefixed class with
   only two methods (`RemoteActionCompatParcelizer(Landroid/webkit/WebResourceRequest;)Landroid/net/Uri;`
   and `e1(Landroid/webkit/WebResourceRequest;)Z`), both operating on `WebResourceRequest`/`Uri`.
   This is an unrelated WebView helper that happens to share the literal substring `checkFrida` in
   its class name only (not a method name match) — excluded per this task's explicit decoy
   warning and confirmed by reading the class body (no relation to Bureau, no native calls, no
   `com/bureau` package). `androidx/webkit/WebViewClientCompat.smali`'s single hit is just a normal
   `shouldInterceptRequest`-style callback invoking this decoy class's `Uri` helper — also excluded
   for the same reason.
2. **`VerifyRoot.isRooted()Z`** (the full aggregate, OR-ing `checkForBinary` /
   `checkForDangerousProps` / `checkForRWPaths` / `detectTestKeys` / `checkSuExists` /
   `checkForRootNative` / `checkForMagiskBinary`) — considered and rejected as *the* root target in
   favor of `checkForRootNative()Z` alone. Folding `isRooted()` wholesale would also silence
   Bureau's plain-Java/filesystem RootBeer-style checks that are **not** the native
   `libbureau-b1h1.so` check named in this task, which would be a broader behavior change than "the
   Bureau native root check" the request asked for, and arguably crosses from "false-positive RASP
   bypass" into "general root-detection bypass" — out of this repo's stated scope
   (`CLAUDE.md`: "never a blanket bypass of ... license ... validation"-adjacent over-reach, by
   analogy). Documented here rather than silently dropped, per the failure-handling instructions.
3. **`VerifyRootNative.m4684a()`** (decompiled as `public boolean a()`, smali name likely `a()Z`,
   backed by the static field `a:Z` / `f3615a` set in `<clinit>` when the native lib loads
   successfully) — this reflects "did the native lib load", not a root/Frida verdict; not a viable
   fold target for this task and not pursued further.

## Design recommendation for `patch-writer`

- One patch per target type file is appropriate here (`research/FOUNDATIONS.md`/this repo's
  "one app, one check, one patch" rule): a root-check patch folding
  `VerifyRoot.checkForRootNative()Z`, and a separate Frida-check patch folding
  `HookingDetectionProvider.run()Z`. Do not combine them into one patch even though both are
  "Bureau SDK" — they are independently triggerable false positives (a rooted-but-not-hooked device
  vs. a hooked-but-not-rooted device) and the task's own "one app, one check, one patch" rule treats
  them as distinct checks.
- Both patches are pure "fold invoke+move-result into a constant" edits at a single instruction
  index each — no new registers, no extension module, no control-flow restructuring beyond the one
  inserted `const/4` — the smallest authorized client-side modification available for this SDK.

## Limitations (overall)

- Only the `2.30.01` build's `classes2.dex` was searched for these two SDK classes; recon notes
  that native libs are only available for `arm64-v8a` in the supplied bundle, so cross-ABI
  behavior of the underlying `.so` files was not (and does not need to be, for a Java-level fold)
  re-verified.
- Neither target was validated against a running device/emulator in this pass (that is
  `patch-validator`'s job once `patch-writer` produces the actual patch).

---

# YONO SBI (com.sbi.lotusintouch) — Target Hunt 2: NPCI UPI "device must have a screen lock" gate

**Separate finding from the Bureau SDK targets above.** This section documents the block message
"For your safety, access to the app has been restricted. Please secure your device and try
again." — reported to fire on *both* a fully-patched build and a zero-patch control build, and
confirmed not to be a Play Protect / OEM-scanner intervention. Signature-verification and
anti-sideload hypotheses (per the task brief) were searched first and ruled out; the actual
mechanism found is a **first-party-to-the-NPCI-library device-security precondition check**, not a
signature/install-source/tamper check. Read this section as a correction of the initial hypothesis,
backed by full smali evidence.

## Target count (this section)

- **1 viable fold-the-verdict target**, smali-verified: YES —
  `Lorg/npci/upi/security/pinactivitycomponent/GetCredential;->hasDeviceLock()Ljava/lang/Boolean;`'s
  two `KeyguardManager.isKeyguardSecure()Z` call sites.
- **0 other candidates** reached viable-target status; the signature-verification hypothesis (see
  "Hypothesis ruled out" below) was investigated and explicitly rejected before this target was
  found.

## How the exact string was located (the string itself is not findable via plain Java/smali grep)

The task's own note that the string "isn't findable as a literal anywhere" in decompiled Java
sources or `libapp.so` was correct — it is a **native Android string resource**, not Dart/Flutter
text and not a smali `const-string`. It was located by extracting the raw `resources.arsc` from
`bundle/extracted/base.apk` and grepping it directly for ASCII fragments (the resource string pool
stores this string as plain ASCII here, not UTF-16, contrary to the task's UTF-16 concern):

```
grep -a -o -i ".\{0,80\}for your safety[^\"]\{0,200\}" resources.arsc
```
→ `` `For your safety, access to the app has been restricted. Please secure your device and try
again. Forgot UPI PIN? ``

The adjacent "Forgot UPI PIN?" fragment in the same string-pool neighborhood was the lead that
pointed at the UPI PIN library rather than app-owned code or a signature check — confirmed by
finding its resource ID (`forgot_upi = 0x7f12009a`) declared in
`smali/classes3/org/npci/upi/security/pinactivitycomponent/R$string.smali`, and finding four more
IDs in the same small ID range (`0x7f1200c2`–`0x7f1200c5`) named `mobile_lock_header`,
`mobile_lock_text`, `mobile_lock_desc`, `mobile_lock_title` — plus matching `R$id` entries
(`image_mobile_lock`, `mobile_lock_header`, `mobile_lock_msg`, `mobile_lock_title`) and an
`R$drawable` entry (`ic_mobile_lock`) in the same package. This is the NPCI common UPI library
("pinactivitycomponent"), bundled into every bank's YONO-style UPI app, not app-owned code.

## Hypothesis ruled out: signature verification / anti-sideload

Searched across all three DEX shards (`smali/classes`, `smali/classes2`, `smali/classes3`) per the
task's instructions:

- `GET_SIGNING_CERTIFICATES`, `GET_SIGNATURES`: **zero hits** anywhere in the APK.
- `com/android/vending` (installer-package comparison): **zero hits** anywhere in the APK.
- `getInstallerPackageName`: hits only in Firebase Crashlytics internals
  (`com/google/firebase/crashlytics/internal/common/{AppData,IdManager,InstallerPackageNameProvider}.smali`,
  `com/google/firebase/FirebaseCommonRegistrar.smali`) and unrelated Google Play Services/MLKit/GMS
  internals (`com/google/android/gms/internal/fido/zzfo.smali`,
  `com/google/android/gms/internal/mlkit_vision_barcode/zzbb.smali`) and Chromium's
  `org/chromium/base/ApkInfo.smali` — none of these are app-owned, none gate app launch, and none
  compare against `"com.android.vending"` (confirmed: that literal string does not appear in the
  APK at all, so no installer-identity gate exists here).
- `getSigningCertificateHistory` / `Landroid/content/pm/Signature;`: three real hits worth
  tracing, **all ruled out as the launch-blocking check**:
  1. `smali/classes3/org/chromium/base/BuildInfo.smali` — Chromium WebView's own internal
     diagnostics (used for `chrome://version`-style data), not app logic.
  2. `smali/classes2/com/google/android/gms/common/GoogleSignatureVerifier.smali` /
     `AndroidUtilsLight.smali` / `GooglePlayServicesUtilLight.smali` — Google Play Services' own
     internal check that **Play Services itself** is signed by Google, unrelated to this app's
     signing cert and not callable/gating this app's launch.
  3. **`smali/classes2/addOnContextAvailableListener.smali`** (DexGuard-obfuscated class,
     collides by name with an unrelated AndroidX interface — same decoy pattern as Target 1/2
     above) — this looked most promising (reflection-heavy `LPT6()[Landroid/content/pm/Signature;`
     method at line 1337, with a `getPackageInfo(...)` + `getSigningCertificateHistory()` fallback
     at line 4061–4067) but tracing its only real caller
     (`Lfinal;->MediaBrowserCompatCustomActionResultReceiver(Lfinal;)Lcom/bureau/devicefingerprint/models/devicedataholder/SignaturesInfo;`
     in `smali/classes3/final.smali`, confirmed via `grep -rln "LaddOnContextAvailableListener;->LPT6"`)
     shows it is **Bureau SDK's own device-fingerprint telemetry collector** — it builds a
     `SignaturesInfo` data object (signing cert hashes) to report to Bureau's backend as one more
     fingerprinting signal, exactly like the sibling `HookingDetectionProvider`/`NetworkInfoProvider`
     collectors documented in Target Hunt 1 above. It does not compare the result against any
     expected/hardcoded hash, does not branch on it, and nothing reads its return value to decide
     whether to block app launch — it is inert data collection, not a gate. (If a future pass wants
     to silence Bureau's signature telemetry specifically, this would be a 3rd Bureau-SDK
     fold-target analogous to Targets 1–2, but it is **not** the launch-blocking check this section
     was asked to find.)
- Also checked and ruled out: `zzxr.smali` (`smali/classes3/zzxr.smali`), which has both
  `getSigningCertificateHistory` and `getInstallSourceInfo` hits — this is a Google Play
  Integrity/Play Core internal helper class (`zzxr` naming matches other `com.google.android.gms`
  internal classes seen elsewhere in this tree), not app-owned, and not traced to any launch-gating
  caller.

**Conclusion: no signature-verification or install-source anti-sideload check blocks launch in
this build.** The block is unrelated to app signing or sideloading entirely, which is also why it
fires identically on the original Play Store cert and the user's re-signed merged build — the
check never looks at the app's own signature at all.

## Target: `GetCredential.hasDeviceLock()` — NPCI's "device has no screen lock" block

- Java orientation: not separately jadx-decompiled in this pass (smali read directly, consistent
  with the trimmed `decompiled/sources` tree not covering every DEX-3 class); class is
  `org.npci.upi.security.pinactivitycomponent.GetCredential`, the NPCI Common Library's public
  credential-collection entry point (class name itself is unobfuscated — ProGuard/DexGuard keep
  rules preserve NPCI's public API surface; its superclass is DexGuard-renamed to the decoy
  `LremoveCancellable;`, consistent with the decoy-naming pattern already documented in Target Hunt
  1, but this does not affect targeting since the fingerprint below anchors on the stable Android
  `KeyguardManager` API, not on any app/SDK-chosen class or method name).
- Smali file:
  `smali/classes3/org/npci/upi/security/pinactivitycomponent/GetCredential.smali`
- DEX: `classes3.dex`
- Method: `.method private hasDeviceLock()Ljava/lang/Boolean;` (lines 2996–3058)
- Registers/locals: `.locals 4`
- Purpose: called from `GetCredential`'s credential-collection flow (sole call site at line 3163,
  `invoke-direct {p0}, ...;->hasDeviceLock()Ljava/lang/Boolean;`, reached only when a JSON
  transaction-config flag parsed a few lines earlier evaluates `true` — i.e. this is conditionally
  invoked per-transaction, not unconditionally on every app launch, but functionally gates the UPI
  PIN/credential screen the task's reporter hit). Queries
  `KeyguardManager.isKeyguardSecure()Z` (via `getSystemService("keyguard")`); if `false` (device has
  no PIN/pattern/password/biometric lock configured), it `startActivity`s
  `org/npci/upi/security/pinactivitycomponent/UserAuthInfoActivity`, which inflates
  `R$layout;->activity_user_auth_info` — the layout whose `TextView` holds the
  `mobile_lock_text`/`mobile_lock_desc` string resource (`"For your safety, access to the app has
  been restricted. Please secure your device and try again."`) and a `settings_button` (confirmed
  present via `R$id;->settings_button`, consistent with a "go to Settings to set a lock" CTA, not a
  silent dead-end). `hasDeviceLock()` also independently re-checks the same
  `isKeyguardSecure()` result and returns it as a `Boolean`.
- Smali verified: YES

### Smali evidence (full method body)

```smali
.method private hasDeviceLock()Ljava/lang/Boolean;
    .locals 4

    const/4 v0, 0x2

    .line 11961
    rem-int v1, v0, v0

    iget-object v1, p0, Lorg/npci/upi/security/pinactivitycomponent/GetCredential;->context:Landroid/content/Context;

    const-string v2, "keyguard"

    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/KeyguardManager;

    invoke-virtual {v1}, Landroid/app/KeyguardManager;->isKeyguardSecure()Z

    move-result v2

    if-nez v2, :cond_0

    new-instance v2, Landroid/content/Intent;

    const-class v3, Lorg/npci/upi/security/pinactivitycomponent/UserAuthInfoActivity;

    invoke-direct {v2, p0, v3}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    invoke-virtual {p0, v2}, Lorg/npci/upi/security/pinactivitycomponent/GetCredential;->startActivity(Landroid/content/Intent;)V

    ... (DexGuard control-flow-obfuscation no-op integer churn, no branch effect) ...

    :cond_0
    invoke-virtual {v1}, Landroid/app/KeyguardManager;->isKeyguardSecure()Z

    move-result p0

    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object p0

    ... (same no-op churn) ...

    return-object p0
.end method
```

- Patch point: two independent fold points, both on `Landroid/app/KeyguardManager;->isKeyguardSecure()Z`
  call results within this one method:
  1. First `move-result v2` (line 3016): fold to `const/4 v2, 0x1` so `if-nez v2, :cond_0` always
     takes the "device is secure" branch and `UserAuthInfoActivity` is never started.
  2. Second `move-result p0` (line 3041, at `:cond_0`): fold to `const/4 p0, 0x1` so the method's
     returned `Boolean` also always reports "device has a lock" to any caller that does inspect the
     return value in the future (the current sole call site at line 3163 discards the return value,
     but folding only the first occurrence would leave the method's public contract
     inconsistent/stale if NPCI ever adds a second caller that does check it — fold both for a
     complete, non-partial patch of this method's verdict).
- Expected control-flow effect: `UserAuthInfoActivity` ("For your safety..." full-screen block) is
  never launched by this code path, and `hasDeviceLock()` always reports "secure" regardless of the
  device's actual lock-screen state.

### Fingerprint strategy

```kotlin
object NpciHasDeviceLockIsKeyguardSecureFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/KeyguardManager;",
            name = "isKeyguardSecure",
            parameters = emptyList(),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroid/app/KeyguardManager;",
            name = "isKeyguardSecure",
            parameters = emptyList(),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
```

- Every `methodCall` filter anchors on the stable platform API
  `Landroid/app/KeyguardManager;->isKeyguardSecure()Z` — no obfuscated app/SDK symbol is used for
  matching. Declaring the same `methodCall`+`opcode` pair twice in sequence relies on
  `MatchAfterAnywhere` (the default) continuing the search forward from the first match, so the
  second pair correctly lands on the method's *second* `isKeyguardSecure()` call site rather than
  re-matching the first.
- `returnType`/`accessFlags`/empty `parameters` on the enclosing `Fingerprint` narrow to
  `hasDeviceLock()`'s exact descriptor (`private ... ()Ljava/lang/Boolean;`) so the two ordered
  `isKeyguardSecure` filters only need to disambiguate within a method that is already uniquely
  shaped, not globally across the whole APK — `KeyguardManager.isKeyguardSecure()` is called
  elsewhere too (e.g. `GetCredential$...`/library-internal `o.smali` uses
  `createConfirmDeviceCredentialIntent`, a different API, not `isKeyguardSecure`), so this
  combination should be unique, but no `classFingerprint`/outer-class pin was added since
  `GetCredential` is already unobfuscated and directly referenceable if a second fingerprint ever
  needs to scope to it.
- Patch mechanics: after matching, read the destination register of `instructionMatches[1]` and
  `instructionMatches[3]` (both `OneRegisterInstruction` move-results) and insert
  `const/4 vX, 0x1` immediately after each, rather than hardcoding `v2`/`p0` — register allocation
  here is compiler-chosen and must not be assumed stable across a rebuild.

### Limitations

- `hasDeviceLock()` is reached conditionally (gated by a JSON transaction-config flag parsed just
  before its sole call site), not unconditionally on cold app launch — the user's report of this
  firing "on app launch" is consistent with YONO SBI triggering a UPI credential-setup flow very
  early in its own startup sequence (common for UPI-registration-on-first-run banking apps), but
  this was not independently confirmed against a running device in this pass; `patch-validator`
  should confirm the block screen the user saw is in fact `UserAuthInfoActivity` and not a
  different, still-unfound check, before this patch is considered to fully resolve the report.
- **This is a legitimate device-security precondition (NPCI mandates a secure lock screen for UPI
  PIN handling across every Indian bank's app that bundles this library), not a tamper/root/Frida
  false-positive in the usual RASP sense.** Folding it to "always secure" is a client-side-only
  change: if the user's device genuinely has no PIN/pattern/password/biometric configured, patching
  this does not make UPI PIN entry itself any safer — it only removes the app's own refusal to
  proceed. Per `CLAUDE.md`'s scope note, this is being documented as a found, verified chokepoint;
  whether it is in-scope for this repo (a *false-positive* detection, vs. a working-as-intended
  device-security requirement that the user's device happens to trip) is a product decision for
  the repo maintainer/task requester, not assumed here. If the user's device *does* already have a
  secure lock screen configured and this still fires, that would indicate `isKeyguardSecure()`
  itself is misbehaving on their device (e.g. work-profile keyguard semantics, biometric-only
  unlock edge cases) — a genuine false positive — but that device-side detail was not available to
  confirm in this static-analysis pass.
- Only the `2.30.01` build's `classes3.dex` was searched; not verified against other app versions.
- The two `move-result` folds must both be applied together (see Patch point above) for a
  self-consistent patch of this method's full contract, not just the branch that happens to be hit
  today.

---

# YONO SBI (com.sbi.lotusintouch) — Target Hunt 3: ArithmeticException divide-by-zero crash (supersedes Target Hunt 2's NPCI hypothesis)

**Target Hunt 2's conclusion is disproven and must not be acted on.** That section hypothesized
the launch block was NPCI's `GetCredential.hasDeviceLock()` /
`KeyguardManager.isKeyguardSecure()` gate. On the real test device (Vivo V2036, arm64-v8a) the
user set a genuine 6-digit PIN lock, confirmed via `adb shell dumpsys lock_settings` reporting
`CredentialType: Pin`, and the block still occurred identically. Whatever the NPCI gate's smali
evidence shows (it is real, verified code — see above), it is **not** the mechanism producing the
behavior reported to this hunt; that section is kept for the record but should not be used to
justify a patch for this symptom. The actual, confirmed-by-logcat root cause is the fatal
`ArithmeticException: divide by zero` described below, reproduced on every launch, including on a
zero-patches control build (so not caused by either of this repo's two Bureau-SDK patches).

## Target count (this section)

- **0 fully-confirmed-live targets.** One extremely strong textual/structural match
  (`LB;->run()V` in `classes2.dex`) was found and smali-verified to contain the exact
  `div-int/lit8 reg, reg, 0x0` instruction shape implied by the `B.run` crash frame — but static
  dataflow analysis proves the gating static field is a compile-time constant with **no writer
  anywhere else in the dex**, meaning this specific instance of the trap is provably unreachable
  under normal (non-reflective) execution. This is documented in full below as the most important,
  double-edged finding of this pass: it explains *why* a literal-string-perfect match is still not
  safe to treat as "found," and it surfaces a wider pattern (see "The real discovery" below) that
  materially changes the theory of the crash.
- **0 candidates reached "smali verified: YES, confirmed live."**
- The literal class name `invoke` (to match the `invoke.run` frame) **does not exist anywhere in
  this APK** as a class implementing `Runnable` — exhaustively searched (813 files tree-wide whose
  simple name ends in `invoke.smali`, none implement `Ljava/lang/Runnable`/declare `run()`). This
  is itself a meaningful negative result, detailed below.
- Bureau SDK's own package tree (`com/bureau/**`, 373 files) was fully searched for
  div/rem instructions and for `Runnable` implementations: **no overlap** — nothing in
  `com/bureau/*` implements `Runnable` with a `run()` method containing a division/remainder
  instruction. The task's hypothesis that the `Lfinal;` aggregator (`smali/classes3/final.smali`,
  documented in Target Hunt 1) computes an "average over N collectors" denominator is **not
  supported by any smali evidence found in this pass** — `Lfinal;` was re-checked and it is a plain
  constructor-parameter aggregator (collector fields), not a `Runnable`, and no division instruction
  was found inside it. This candidate is rejected, not confirmed.

## Search method and raw results (full trail, so the next pass doesn't repeat dead ends)

1. **Exact literal match search.** Searched all three dex trees for the literal denominator-is-zero
   shapes `div-int/lit8 .*, 0x0`, `div-int/lit16 .*, 0x0`, `div-long/lit.*, 0x0` (i.e. "the compiler
   baked a literal `0` divisor into the instruction itself," as opposed to a variable that merely
   evaluates to `0` at runtime). **Exactly one hit in the whole APK**:
   `smali/classes2/B.smali`, inside `.method public run()V`, line 64:
   `div-int/lit8 v1, p0, 0x0`. No other class in `classes`, `classes2`, or `classes3` contains this
   literal shape. This is as close to a smoking gun as static grep gets, and is why it is documented
   in full below despite ultimately being ruled dead.

2. **`invoke`-named Runnable search.** `find smali -iname "*invoke.smali"` → 813 files (both
   top-level `invoke.smali` and DexGuard's extremely common `$invoke` inner-class naming, which is
   overwhelmingly reused across the dex as a generic Kotlin-SAM-lambda/`invoke()`-method class name,
   *not* specifically tied to `Runnable`/`run()`). Narrowed to the 17 of those 813 that contain any
   `div-int|div-long|rem-int|rem-long` instruction anywhere in the class, then checked each for
   `Ljava/lang/Runnable` + a `run()` method: **zero matches**. The sole top-level `a/invoke.smali`
   (`La/invoke;`, a `ListView` subclass, read in full) has no division instructions at all and does
   not implement `Runnable`. **Conclusion: no class literally named (or ending in) `invoke` in this
   APK is a `Runnable` with a division bug.** The `invoke.run` stack frame must therefore refer to
   something this static pass could not resolve by name — see Limitations.

3. **Bureau SDK package search.** `find smali -path '*com/bureau*'` → 373 files; grepped all for
   div/rem → 23 hits, none of which implement `Runnable`/declare `run()` (checked individually:
   `a$g`, `a$d$a$a`, `sensordata/a$b`, `sensordata/b`, `KeystrokeTimingEvent`,
   `GetRSAEncryptedStringUseCase`, `GetAESEncryptedPayloadUseCase`, `CoroutineContextProviderImpl`,
   `behavioralbiometrics/data/local/e`, `CurrentTimeProvider` + its `$2$1` continuation,
   `IOCoroutineDispatcher$assert`, `VerifyRoot` (already documented in Target 1, unrelated),
   `BaseUtils`, `AppInfo`, `SubmitResult$Success`, `AppLifecycleEvent`, etc. — all plain data
   classes, use-cases, or coroutine continuations, none `Runnable`). **The task's own
   hypothesis #2 (an "N collectors" average inside Bureau's SDK) is not supported by any smali found
   in this pass and is rejected as a candidate**, not merely deprioritized.

4. **Whole-dex `Runnable`+division sweep.** `grep -rl 'implements Ljava/lang/Runnable' smali/` →
   1122 files. Wrote a small local Python scan (`scan_run.py`, scratch-only, not committed) that
   extracts each file's `run()V` method body and tests it for a div/rem instruction → **57 hits**
   across all three dex shards. These split cleanly into three buckets:
   - **Well-known, heavily-used library internals** (Firebase Crashlytics
     `CrashlyticsCore$$ExternalSyntheticLambda*`, `UserMetadata$$ExternalSyntheticLambda1`,
     `ReportQueue$$ExternalSyntheticLambda0`; GMS `GooglePlayServicesUtil`, `zaak`, `zabt`; Flutter
     plugin internals for Crashlytics/Messaging; `MediaSessionCompat*`/`MediaDescriptionCompat`/
     `MediaMetadataCompat`/`RatingCompat`/`ParcelableVolumeInfo` (AndroidX media-compat
     `Parcelable.Creator` boilerplate); `r8lambda*` synthetic classes). These are stable,
     battle-tested third-party/platform code running on billions of devices; not pursued further as
     a "merge broke this" theory would require these libraries themselves to be merge-sensitive,
     which is not plausible and not evidenced.
   - **A family of DexGuard-generated single-uppercase-letter decoy classes in `classes2.dex`'s
     root package**: confirmed to exist for at least `B`, `C`, `D`, `F`, `I`, `J`, `S` (checked `A`
     through `S` exhaustively; `A`, `E`, `G`, `K`–`R` either don't exist or contain no div/rem). All
     seven share an identical structural signature — detailed below — and this is the most
     important finding of this pass.
   - **Two app/third-party-integration candidates not yet eliminated**:
     `com/hcl/discover/dcxcore/service/QueueService$1` (classes3.dex, a `Handler`-posted,
     app-module-owned background queue Runnable) and
     `com/nuclei/websdk/WebSDKActivity$$ExternalSyntheticLambda1` (classes3.dex, the bundled Nuclei
     WebSDK third-party widget). `QueueService$1` was opened and traced (below); it turned out to be
     the *same* decoy-trap shape as the letter-class family, not a distinct bug.
     `WebSDKActivity$$ExternalSyntheticLambda1` was not opened in this pass due to time budget — see
     Limitations.

## The real discovery: a ubiquitous, apparently-dead DexGuard "checksum trap" pattern

`smali/classes2/B.smali`:

```smali
.class public LB;
.super Ljava/lang/Object;
.implements Ljava/lang/Runnable;

.field private static RemoteActionCompatParcelizer:I = 0x1
.field private static e1:I
.field public LPT6:I

.method public run()V
    .locals 3
    const/4 v0, 0x2
    rem-int v1, v0, v0                              # dead junk (0 % 0... wait v0%v0 both 2 -> 0, pure filler)
    sget v1, LB;->RemoteActionCompatParcelizer:I     # v1 = 1 (compile-time constant, see below)
    xor-int/lit8 v2, v1, 0x59
    and-int/lit8 v1, v1, 0x59
    shl-int/lit8 v1, v1, 0x1
    add-int/2addr v2, v1
    rem-int/lit16 v1, v2, 0x80
    sput v1, LB;->e1:I
    rem-int/2addr v2, v0                             # v2 = (checksum) % 2  -> parity gate
    if-eqz v2, :cond_0                                # if even -> safe branch
    iget p0, p0, LB;->LPT6:I
    div-int/lit8 v1, p0, 0x0                          # <<< literal divide-by-zero, only on odd parity
    goto :goto_0
    :cond_0
    iget p0, p0, LB;->LPT6:I
    add-int/lit8 v1, p0, -0x1
    :goto_0
    mul-int/2addr v1, p0
    rem-int/2addr v1, v0
    div-int/2addr p0, v1
    ... (Toast.makeText/.show, then a SECOND identical parity-gated div-int/2addr p0, v2 where v2
         was set to literal 0 a few lines earlier)
    return-void
.end method
```

Substituting `LB;->RemoteActionCompatParcelizer:I = 1` (its declared, compile-time field value) into
both parity computations yields **even** both times — i.e. **with the field at its declared value,
neither divide-by-zero in this method is ever reached; the method always takes the safe branch and
shows a `Toast`.** `grep -rn 'LB;->RemoteActionCompatParcelizer\|LB;->e1' smali/` across *all three*
dex trees returns only the four lines inside `B.smali` itself — **no other class anywhere in the
APK writes to this field**, and `<clinit>` is an empty `return-void` (the `= 0x1` is a pure field
default, never reassigned). Static analysis therefore proves this specific divide-by-zero is
unreachable by ordinary (non-reflective) control flow.

The same exact shape — `const/4 vX, 0x2` junk line, `sget` a static int, XOR/AND/shift/ADD churn,
`rem-int/lit16 ..., 0x80`, store to a sibling field, `rem-int/2addr ..., vX` for a parity test, then
branch into either a benign path or a trap (a literal divide-by-zero, or an unconditional
`throw`, or a `Ljava/lang/reflect/Field;->setBoolean` toggle) — recurs in `C.smali`, `D.smali`,
`F.smali`, `I.smali`, `J.smali`, `S.smali` (all `classes2.dex` root package, all implementing
`Runnable`), **and inside real, non-decoy application code**:
`smali/classes3/com/hcl/discover/dcxcore/service/QueueService$1.smali`'s `run()` method contains the
identical parity-gated `const/16 v0, 0x35 / div-int/2addr v0, v4` (v4 is a literal `0` set a few
lines earlier) guarding a `Handler.postDelayed(this, delayMs)` reschedule path. Its seed fields
(`e1 = 0x0`, `LPT9 = 0x1`, set in a fully-decrypted, non-reflective `<clinit>`) are likewise
compile-time constants, not values derived from runtime dex layout, reflection, or anything that
plausibly differs between a Play-Store split install and a merged/re-signed single APK.

A blunt structural grep (`rem-int/lit16 .*, 0x80`, the `% 0x80` step common to every instance of
this shape) matches **656 files** across the three dex trees. This is DexGuard's standard
"arithmetic/control-flow obfuscation" (opaque-predicate) noise-injection feature — it is pervasive,
not specific to Bureau's SDK, NPCI's library, or any one app module, and in the two instances this
pass could fully trace (`B`, `QueueService$1`) the gate is **not** sensitive to anything that would
plausibly change between a split-APK Play Store install and a merged/re-signed single APK (no
reflection, no dex-layout-derived seed, no field ever written by a second class). This directly
contradicts this pass's working hypothesis that a "collector/provider count that's legitimately 0
only after merging" is driving the crash — no such count-and-divide pattern was found anywhere;
every concrete division-by-literal-zero found is gated by a parity check on a constant that true,
unmodified compile-time execution never satisfies.

## Why this still isn't a closed case

Two things keep this from being a confident "not a bug, ignore it" conclusion:

1. **The crash genuinely happens, 100% reproducibly, including on the zero-patches control build.**
   If `LB;->run()V`'s trap really is permanently dead given the field is never written, then either
   (a) the `B.run` crash frame the task quoted does not correspond to this `LB;` class at all (a
   name collision — see point 2), or (b) something this static pass cannot see is writing to
   `LB;->RemoteActionCompatParcelizer` — DexGuard's whole design goal is resisting exactly this kind
   of grep-based proof, and reflective field mutation via a dynamically-constructed field name
   (as the sibling decoy classes `S`/`I`/`C` do to *other*, unrelated fields via
   `Lzzew;->RemoteActionCompatParcelizer:[Ljava/lang/reflect/Member;` /
   `Lzzet;->invoke:[Ljava/lang/reflect/Member;`) cannot be ruled out by `grep` alone.
2. **This static smali tree was decompiled from the pristine `bundle/extracted/base.apk` +
   config splits (the stock, unmodified Play Store delivery), not from the actual merged-and-re-signed
   single APK that was installed on the device and produced the crash.** If Morphe's merge path (or
   whatever merged the 4 split APKs into one) does anything beyond a byte-preserving repackage —
   even just concatenating/relabeling dex files without invoking a dexer/optimizer — two
   originally-separate dex files that each independently declared a class named simply `B` (a
   one-letter name is exactly the kind of name DexGuard would reuse across unrelated dex shards) could
   collide during the merge. Split APKs are normally never dex-merged by the platform (each split
   keeps its own classes*.dex, loaded by a shared `ClassLoader` that is tolerant of this because
   Android's split-APK model never flattens them into one dex set) — but a manual merge-into-one-APK
   step, as described in the task, **could** force a dex-merge that a stock Play Store install never
   performs, and name collisions among tiny single-letter obfuscated classes are far likelier than
   among normal human-chosen names. **This was not verified in this pass** (would require diffing the
   actual installed/merged APK's dex against `bundle/extracted/`'s pristine dex — out of scope for a
   static source-tree hunt and not available in this worktree).

Given both of these, the honest position is: **no instruction in this pass can be put forward as
"smali verified: YES, this is live."** The `LB;->run()V` literal divide-by-zero is the single
closest textual match to the `B.run` crash frame anywhere in the APK, but it is proven unreachable
under the only dataflow this static pass can see, and the methodology gap above (merge-time dex
identity vs. the pristine decompile) means that proof cannot be fully trusted either way.

## Ruled out, with evidence

- **Bureau SDK's own code is not where this bug lives** (point 3 above) — contradicts the task's
  hypothesis #2 that `Lfinal;` or a sibling collector/provider divides by a collector count.
- **No class literally named `invoke` implementing `Runnable` exists in the APK** (point 2 above).
- **The 7 confirmed single-letter `classes2.dex` decoy `Runnable`s (`B`, `C`, `D`, `F`, `I`, `J`,
  `S`) are, individually, provably dead code given their declared field values and the absence of
  any external writer** — `D` and `J` are even simpler (`run()` unconditionally throws
  `RuntimeException`), which only makes sense as compiled dead code the obfuscator knows will never
  execute (DexGuard explicitly documents inserting such "flow obfuscation" that is unreachable by
  design, specifically to waste a decompiler's/analyst's time), reinforcing that this whole class
  family is noise rather than live logic — individually. This does not rule out a class-identity
  collision at merge time per the Limitations above.
- **`com/hcl/discover/dcxcore/service/QueueService$1`'s division is the same decoy-trap shape, not
  a distinct "divide by a merge-sensitive count" bug** — its gating fields are compile-time
  constants (`e1 = 0`, `LPT9 = 1`) set in a straightforward, non-reflective `<clinit>`, same
  conclusion as `B`.

## Limitations

- **`com/nuclei/websdk/WebSDKActivity$$ExternalSyntheticLambda1.smali`** (classes3.dex) was flagged
  by the automated scan (implements `Runnable`, contains div/rem in `run()`) but was **not opened or
  traced in this pass** due to time budget — this is the single highest-value next step for a
  follow-up pass, since it is bundled third-party (Nuclei) widget code, not a DexGuard-generated
  decoy, and has not been individually ruled in or out.
- The remaining ~45 of the 57 `Runnable`+div/rem hits from the whole-dex sweep (step 4) that fall
  into the "well-known library internals" bucket were triaged by name/package recognition only, not
  individually opened — if the merge process does something unusual to exactly one of those
  libraries' dex-internal state, this pass would have missed it.
- **This static analysis cannot prove or disprove reflective mutation of `LB;->RemoteActionCompatParcelizer`
  (or the equivalent field in any sibling decoy class)** — DexGuard's reflection-obfuscation helpers
  (`Lzzew;`, `Lzzet;`, and likely further undiscovered siblings) are specifically designed to defeat
  this kind of static certainty.
- **The decompiled smali tree in this worktree (`smali/`, `decompiled/`) was built from the pristine
  Play-Store-shaped `bundle/extracted/base.apk` + config splits, not from the actual merged/re-signed
  single APK that was run on the test device and crashed.** Any class-identity collision introduced
  specifically by the merge step (most plausible for exactly the kind of one-letter-named classes
  documented here) would be invisible to this pass and is the most likely explanation this pass could
  not close out. Re-running baksmali against the actual installed/merged APK's dex files (not the
  pristine split bundle) and diffing class counts/declarations per simple name (especially the single
  uppercase letters `A`–`Z`) against this worktree's `classes`/`classes2`/`classes3` would be the
  concrete next step.
- No candidate fix is proposed in this section: per the task's own fix-shape guidance, a
  fold-the-denominator-to-a-safe-constant patch is only appropriate once the *actual* live
  instruction is identified with confidence; patching `LB;->run()V`'s already-dead branch would do
  nothing at runtime (consistent with this pass's proof that it's unreachable as currently written),
  and patching any of the other 656 structurally-similar "checksum trap" sites blind, without first
  confirming which one (if any) is actually reached in the merged build, risks silently disabling
  unrelated DexGuard anti-tampering logic that has nothing to do with this crash.

---

# YONO SBI (com.sbi.lotusintouch) — Target Hunt 4: Developer-mode/ADB detection and FLAG_SECURE screenshot block

**New, separate findings from Target Hunts 1–3.** Scope here is the two false positives confirmed
via fresh real-device testing (Vivo V2036, arm64-v8a) on the genuine, completely untouched,
originally-signed sideloaded app: (1) a blocking in-app dialog triggered by Developer
Options/USB debugging, and (2) a screenshot block (`adb exec-out screencap` produces an all-black
image). Both are distinct from the Bureau SDK root/Frida patches (Target Hunt 1) and from the
still-open merge/resign divide-by-zero investigation (Target Hunt 3).

## Target count (this section)

- **2 viable targets for Check 1** (developer-mode/ADB detection), both smali-verified: YES — both
  live in the same decoy-named Flutter plugin class `LGoogleApiAvailabilityLight;`
  (`com.google.android.gms.common.GoogleApiAvailabilityLight` is the real GMS class this name
  impersonates; this one is unrelated app-bundled plugin code — same decoy-naming pattern already
  documented in Target Hunts 1–3).
- **2 viable targets for Check 2** (FLAG_SECURE screenshot block), both smali-verified: YES — a
  primary direct-call chokepoint and a secondary `ActivityLifecycleCallbacks` reapplication
  chokepoint, both in the decoy-named class `LisGooglePlayServicesUid;` and its inner class
  `LisGooglePlayServicesUid$e1;` (`com.google.android.gms...GooglePlayServicesUid`-style name is
  impersonated; this is unrelated bundled plugin code implementing the open-source Flutter
  `no_screenshot` plugin's native Android side — method-name fingerprint below: `screenshotOn`,
  `screenshotOff`, `toggleScreenshot`, `startScreenshotListening`, `stopScreenshotListening`,
  `startScreenRecordingListening`/`stopScreenRecordingListening`, `was_screenshot_taken`,
  `screenshot_path`, `is_screen_recording`, `source_app` match that package's public Dart API
  one-for-one).
- **1 rejected candidate**: NPCI's `GetCredential` also applies `FLAG_SECURE` directly inside its
  PIN-entry `onCreate`, but this is the same NPCI-mandated-precondition category already flagged as
  out-of-this-pass's-scope-to-decide in Target Hunt 2 — documented, not silently dropped.
- **0 candidates found for an actual client-side blocking *dialog/Activity* on developer-mode/ADB.**
  The two `GoogleApiAvailabilityLight` methods only *report* a boolean back to Dart via
  `MethodChannel$Result.success(...)`; the UI that shows "developer mode enabled" to the user is
  **Dart/Flutter code consuming that `MethodChannel` result**, which is out of scope for a smali
  pass (per `references/target-patterns.md`'s own routing: "Flutter — app logic is usually native
  AOT; inspect platform channels... before considering reviewed native hex patterns"). This is
  flagged clearly in Limitations below: folding the two native-side booleans to `false` is the
  correct, smallest-possible fix (the Dart side never sees a `true` to act on), but the actual
  dialog-rendering code itself was not traced further since it almost certainly lives in
  `libapp.so` (Dart AOT), not smali.

---

## Check 1: Developer options / ADB detection

### How it was found

Searched all three DEX shards for `Landroid/provider/Settings$Global;->getInt` and
`Landroid/provider/Settings$Secure;->getInt`, and for the literal key strings
`development_settings_enabled` / `adb_enabled` / `adb_wifi_enabled` per the task's own search list:

```
grep -rln "Landroid/provider/Settings\$Global;->getInt" smali/
  → smali/classes2/BureauExceptionHandlerKt.smali
  → smali/classes2/GoogleApiAvailabilityLight.smali   <-- the hit
  → smali/classes3/zzqj.smali
  → smali/classes3/zzvq.smali

grep -rln "adb_enabled" smali/
  → smali/classes2/GoogleApiAvailabilityLight.smali   <-- only hit

grep -rln "development_settings_enabled" smali/
  → smali/classes2/GoogleApiAvailabilityLight.smali
  → smali/classes3/org/npci/upi/security/pinactivitycomponent/h.smali
```

`adb_wifi_enabled`: zero hits anywhere in the APK.

`org/npci/upi/security/pinactivitycomponent/h.smali`'s hit (its method `a()Ljava/lang/String;`,
line 6261) was traced and **ruled out**: it is one field (`"developmentSettingsEnabled"`) inside a
~30-field `JSONObject` device-fingerprint report builder (`autoTimeZone`, `httpProxy`, etc. are
sibling fields in the same method) — pure outbound telemetry collection for NPCI's backend, not a
local decision point, not a UI block. (This class also has an unrelated `z()Ljava/lang/Boolean;`
method that queries `Settings$Secure;->getInt(..., "data_roaming", ...)` — a different Settings
key, also not a dev-mode check; confirmed by reading the full method, not pursued further.)

`BureauExceptionHandlerKt.smali`, `zzqj.smali`, `zzvq.smali` (Bureau SDK crash-handling glue and
GMS internals respectively) were not traced further — their `getInt` hits are for unrelated
Settings keys (not `development_settings_enabled`/`adb_enabled`), confirmed by the fact that
neither of the two key-string greps above matched those three files.

**`GoogleApiAvailabilityLight.smali` is the real find.** Despite its decoy name (collides with
`com.google.android.gms.common.GoogleApiAvailabilityLight`, a real GMS class, per the same
decoy-naming pattern documented in Target Hunts 1–3), its class header shows it is **not** GMS code:

```smali
.class public final LGoogleApiAvailabilityLight;
.super Ljava/lang/Object;
.source ""

# interfaces
.implements Lio/flutter/embedding/engine/plugins/FlutterPlugin;
.implements Lio/flutter/plugin/common/MethodChannel$MethodCallHandler;
```

It is an app-bundled Flutter `MethodChannel` plugin. Its `onMethodCall` dispatches (confirmed via
`sparse-switch` on the hashed method-name string, with literal `const-string` equality checks
guarding each case) to two handlers relevant here (plus `isDeviceLockEnabled`, `checkVulnerableApps`
— not investigated, out of scope for this task):

- `"isDeveloperModeEnabled"` → `LPT6(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V`
- `"isUSBDebuggingEnabled"` → `LPT9(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V`

### Target 1a: `isDeveloperModeEnabled` → `GoogleApiAvailabilityLight.LPT6(Context, Result)`

- Java orientation: none decompiled separately in this pass (smali read directly); conceptually
  "Flutter plugin handler for Dart method `isDeveloperModeEnabled`".
- Smali file: `smali/classes2/GoogleApiAvailabilityLight.smali`
- DEX: `classes2.dex`
- Method: `.method private final LPT6(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V`
  (lines 359–446)
- Registers/locals: `.locals 4`
- Purpose: queries `Settings.Global.getInt(contentResolver, "development_settings_enabled", <default>)`
  twice (two call sites, gated by a DexGuard opaque-predicate branch that always resolves the same
  way at runtime — the same `sget/add-int/rem-int/sput` junk-arithmetic pattern already documented
  as pervasive noise in Target Hunt 3) and reports the boolean result back to Dart via
  `MethodChannel$Result.success(Boolean)`.
- Smali verified: YES

#### Smali evidence (full method body)

```smali
.method private final LPT6(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V
    .locals 4

    const/4 p0, 0x2

    rem-int v0, p0, p0                                    # junk (opaque predicate seed)
    sget v0, LGoogleApiAvailabilityLight;->e1:I
    add-int/lit8 v0, v0, 0x1b
    rem-int/lit16 v1, v0, 0x80
    sput v1, LGoogleApiAvailabilityLight;->RemoteActionCompatParcelizer:I
    rem-int/2addr v0, p0

    const-string v1, "development_settings_enabled"
    const/4 v2, 0x1
    const/4 v3, 0x0

    if-eqz v0, :cond_0

    invoke-virtual {p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object p1
    invoke-static {p1, v1, v2}, Landroid/provider/Settings$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result p1
    if-nez p1, :cond_1
    goto :goto_0

    :cond_0
    invoke-virtual {p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object p1
    invoke-static {p1, v1, v3}, Landroid/provider/Settings$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result p1
    if-ne p1, v2, :cond_1

    :goto_0
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object p0
    invoke-interface {p2, p0}, Lio/flutter/plugin/common/MethodChannel$Result;->success(Ljava/lang/Object;)V
    return-void

    :cond_1
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object p1
    invoke-interface {p2, p1}, Lio/flutter/plugin/common/MethodChannel$Result;->success(Ljava/lang/Object;)V
    ... (more opaque-predicate junk, no branch effect)
    return-void
.end method
```

- Patch point: fold both `Settings$Global;->getInt(...)` results to a value that always takes the
  "not enabled" path — i.e. insert `const/4 vX, 0x0` immediately after each `move-result p1` (there
  are two `getInt`+`move-result` pairs in this method, one per opaque-predicate branch; both must be
  folded for a self-consistent patch regardless of which branch DexGuard's junk predicate happens to
  take on a given build).
- Expected control-flow effect: `isDeveloperModeEnabled` always reports `Boolean.FALSE` to Dart via
  `MethodChannel$Result.success(...)`, regardless of the device's actual Developer Options state.

#### Fingerprint strategy

```kotlin
object DevModeIsDeveloperModeEnabledFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "Lio/flutter/plugin/common/MethodChannel$Result;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings$Global;",
            name = "getInt",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        methodCall(
            definingClass = "Landroid/provider/Settings$Global;",
            name = "getInt",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
```

- Every filter anchors on the stable platform API `Settings$Global.getInt` and the stable literal
  key string `"development_settings_enabled"` — no obfuscated method name (`LPT6`) is used as a
  match filter; `accessFlags`/`returnType`/`parameters` on the enclosing `Fingerprint` narrow the
  method's exact descriptor shape without naming it.
- Declaring the `methodCall`+`opcode` pair twice relies on `MatchAfterAnywhere` (default) continuing
  the search forward, landing the second pair on the second `getInt` call site — same technique
  used for the two-`isKeyguardSecure()`-call fold in Target Hunt 2.
- `"development_settings_enabled"` is also referenced in `org/npci/upi/security/pinactivitycomponent/h.smali`
  (the telemetry-report builder, ruled out above) — but that file uses `Settings$Secure;->getString`,
  not `Settings$Global;->getInt`, so the ordered `string`+`methodCall` combination here should not
  collide with it. No `classFingerprint` restriction was added since this combination (two
  consecutive `Settings$Global.getInt("development_settings_enabled", ...)` calls in one method) is
  already distinctive.
- Patch mechanics: read the destination register off each matched `MOVE_RESULT` rather than
  hardcoding `p1`.

#### Limitations

- Does not confirm what Dart/Flutter code does with the `false` now permanently returned — the
  actual dialog UI is Dart AOT code (`libapp.so`), out of scope for a smali-only pass per
  `references/target-patterns.md`'s Flutter routing guidance. Folding the native-side boolean to
  `false` is still the correct, smallest, and sufficient fix since the Dart side has no other local
  signal to act on for this specific `MethodChannel` call.
- Not verified against other app versions; only the pinned build in this worktree was decompiled.
- The DexGuard opaque-predicate junk around the two branches was read in full and confirmed to have
  no side effect other than updating two private static int fields (`e1`/`RemoteActionCompatParcelizer`)
  consumed only by further junk — consistent with the "checksum trap" noise pattern fully
  characterized in Target Hunt 3; not re-litigated here.

---

### Target 1b: `isUSBDebuggingEnabled` → `GoogleApiAvailabilityLight.LPT9(Context, Result)`

- Smali file: `smali/classes2/GoogleApiAvailabilityLight.smali`
- DEX: `classes2.dex`
- Method: `.method private final LPT9(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V`
  (lines 2728–2799)
- Registers/locals: `.locals 3`
- Purpose: queries `Settings.Global.getInt(contentResolver, "adb_enabled", 0)` once and reports the
  boolean result back to Dart via `MethodChannel$Result.success(Boolean)`. Dispatched from
  `onMethodCall` on the Dart method name `"isUSBDebuggingEnabled"` (confirmed at
  `smali/classes2/GoogleApiAvailabilityLight.smali:5526` / sswitch_3 → `LPT9` call at line 5574).
- Smali verified: YES

#### Smali evidence (full method body)

```smali
.method private final LPT9(Landroid/content/Context;Lio/flutter/plugin/common/MethodChannel$Result;)V
    .locals 3

    const/4 p0, 0x2
    rem-int v0, p0, p0                                    # junk

    invoke-virtual {p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object p1

    const-string v0, "adb_enabled"
    const/4 v1, 0x0

    invoke-static {p1, v0, v1}, Landroid/provider/Settings$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I
    move-result p1

    const/4 v0, 0x1

    if-ne p1, v0, :cond_1

    ... (junk field update)
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object p1
    invoke-interface {p2, p1}, Lio/flutter/plugin/common/MethodChannel$Result;->success(Ljava/lang/Object;)V
    ... (junk)
    return-void

    :cond_1
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object p0
    invoke-interface {p2, p0}, Lio/flutter/plugin/common/MethodChannel$Result;->success(Ljava/lang/Object;)V
    return-void
.end method
```

- Patch point: insert `const/4 p1, 0x0` immediately after the single `move-result p1` (right after
  the `Settings$Global;->getInt` call), so `if-ne p1, v0, :cond_1` always falls through to the
  `:cond_1` "not enabled" path.
- Expected control-flow effect: `isUSBDebuggingEnabled` always reports `Boolean.FALSE` to Dart.

#### Fingerprint strategy

```kotlin
object DevModeIsUsbDebuggingEnabledFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "Lio/flutter/plugin/common/MethodChannel$Result;"),
    filters = listOf(
        string("adb_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings$Global;",
            name = "getInt",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "I"),
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
    ),
)
```

- `"adb_enabled"` is a globally unique literal in this APK (confirmed: the only `grep` hit anywhere
  is this file), so the `string`+`methodCall`+`opcode` triple is unambiguous without needing a
  `classFingerprint` restriction. This is the single call site (no duplicate opaque-predicate branch
  pair here, unlike Target 1a).
- Patch mechanics: read the destination register off the matched `MOVE_RESULT` rather than
  hardcoding `p1`.

#### Limitations

- Same Dart/Flutter-boundary caveat as Target 1a: the actual blocking dialog UI was not traced past
  this `MethodChannel$Result.success(...)` boundary.
- Not verified against other app versions.
- If `isDeviceLockEnabled`/`checkVulnerableApps` (the other two `onMethodCall` cases in this same
  class, not investigated) also feed the same blocking dialog on the Dart side, patching only these
  two methods would not change their behavior — out of scope for this task's two named checks, not
  pursued further.

---

## Check 2: FLAG_SECURE screenshot block

### How it was found

Searched all three DEX shards for `Landroid/view/Window;->setFlags` and
`Landroid/view/Window;->addFlags`:

```
grep -rln "Landroid/view/Window;->setFlags" smali/
  → com/pichillilorenzo/flutter_inappwebview_android/.../InAppWebViewChromeClient.smali  (WebView plugin; ruled out)
  → handleOnBackPressed.smali                                                            (AlertController-style decoy; 0x20000=FLAG_ALT_FOCUSABLE_IM, not FLAG_SECURE; ruled out)
  → io/flutter/plugin/platform/SingleViewPresentation.smali                              (Flutter platform-view framework code, flag 0x8=FLAG_NOT_TOUCHABLE-adjacent, not FLAG_SECURE; ruled out)
  → org/npci/upi/security/pinactivitycomponent/GetCredential.smali                       (FLAG_SECURE, confirmed — see Rejected section)

grep -rln "Landroid/view/Window;->addFlags" smali/
  → io/flutter/embedding/android/FlutterActivity.smali        (flag -0x80000000 = FLAG_TRANSLUCENT_STATUS-class constant, not FLAG_SECURE; Flutter framework code; ruled out)
  → io/flutter/embedding/android/FlutterFragmentActivity.smali (same, ruled out)
  → compareTo.smali                                            (flag 0x18, not FLAG_SECURE; ruled out)
  → isGooglePlayServicesUid.smali                              (FLAG_SECURE, confirmed — Target 2a)
  → isGooglePlayServicesUid$e1.smali                           (FLAG_SECURE, confirmed — Target 2b)
  → setEnabled.smali                                           (flag 0x18, not FLAG_SECURE; ruled out)
  → zaar.smali                                                 (flag -0x80000000, GMS-style status-bar flag, not FLAG_SECURE; ruled out)
  → zzxy.smali                                                 (traced same as zaar's flag family; ruled out)
```

`isGooglePlayServicesUid.smali` is the real find (same decoy-naming pattern: collides with a GMS
class name but is unrelated). Its class header:

```smali
.class public final LisGooglePlayServicesUid;
.super Ljava/lang/Object;
.source ""

# interfaces
.implements Lio/flutter/embedding/engine/plugins/FlutterPlugin;
.implements Lio/flutter/plugin/common/MethodChannel$MethodCallHandler;
.implements Lio/flutter/embedding/engine/plugins/activity/ActivityAware;
.implements Lio/flutter/plugin/common/EventChannel$StreamHandler;
```

This is a Flutter plugin whose `onMethodCall` dispatch strings (`screenshotOn`, `screenshotOff`,
`toggleScreenshot`, `toggleScreenshotWithImage`, `toggleScreenshotWithColor`,
`toggleScreenshotWithBlur`, `startScreenshotListening`, `stopScreenshotListening`,
`startScreenRecordingListening`, `stopScreenRecordingListening`) and its emitted event keys
(`was_screenshot_taken`, `screenshot_path`, `is_screen_recording`, `source_app`) match the
open-source Flutter **`no_screenshot`** plugin's public Dart API one-for-one — this is third-party
bundled plugin code wired up by the app, not app-authored logic, but it is the mechanism producing
the observed black-screencap behavior. Per `research/FOUNDATIONS.md`'s "Screenshot / FLAG_SECURE"
row, **both halves of the predicted pattern are present**: a direct `Window.addFlags(FLAG_SECURE)`
call *and* a `ContentObserver` registered on `MediaStore.Images.Media.EXTERNAL_CONTENT_URI`
(confirmed at `smali/classes2/isGooglePlayServicesUid.smali`, method
`MediaBrowserCompatItemReceiver()V`, line 2838, call site at line 2868) for screenshot-attempt
detection/analytics, separate from the FLAG_SECURE block itself.

### Target 2a (primary): `screenshotOff` handler — `isGooglePlayServicesUid.MediaBrowserCompatMediaItem()Z`

- Java orientation: none decompiled separately (smali read directly); conceptually "no_screenshot
  plugin's `screenshotOff()` native handler — enables screenshot protection".
- Smali file: `smali/classes2/isGooglePlayServicesUid.smali`
- DEX: `classes2.dex`
- Method: `.method private final MediaBrowserCompatMediaItem()Z` (lines 2915–2948)
- Registers/locals: `.locals 2`
- Purpose: dispatched from `onMethodCall` on Dart method name `"screenshotOff"` (confirmed at line
  6369 `const-string v1, "screenshotOff"` → `cond_2` → `invoke-direct ... MediaBrowserCompatMediaItem()Z`
  at line 6381). Applies `Window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)` to the current
  foreground `Activity`'s window (read from an instance field `RemoteActionCompatParcelizer:Landroid/app/Activity;`)
  and persists an `is_screenshot_on=true` `SharedPreferences` flag via the sibling private method
  `LPT9(Z)V`.
- Smali verified: YES

#### Smali evidence (full method body)

```smali
.method private final MediaBrowserCompatMediaItem()Z
    .locals 2

    :try_start_0
    iget-object v0, p0, LisGooglePlayServicesUid;->RemoteActionCompatParcelizer:Landroid/app/Activity;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v0

    if-eqz v0, :cond_0

    const/16 v1, 0x2000

    invoke-virtual {v0, v1}, Landroid/view/Window;->addFlags(I)V

    :cond_0
    const/4 v0, 0x1

    invoke-direct {p0, v0}, LisGooglePlayServicesUid;->LPT9(Z)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    return v0

    :catch_0
    const/4 p0, 0x0

    return p0
.end method
```

- Patch point: the literal `const/16 v1, 0x2000` (line 2930) feeding `Window;->addFlags(I)V` is the
  exact fold point — changing it to `const/16 v1, 0x0` makes `addFlags(0)` a no-op (FLAG_SECURE is
  never set), while leaving the rest of the method (the `is_screenshot_on` preference bookkeeping,
  the try/catch shape, the return value contract) completely untouched. This is the smallest
  possible authorized change: one instruction's immediate operand, not a call deletion or
  control-flow rewrite.
- Expected control-flow effect: calling the Dart `screenshotOff()` API still runs (so the app's own
  internal `is_screenshot_on` state bookkeeping, and any `EventChannel` consumers relying on it,
  continue to behave as the app expects) but the window itself never actually receives
  `FLAG_SECURE`, so screenshots/screen recording are no longer blocked by this plugin's primary
  mechanism.

#### Fingerprint strategy

```kotlin
object NoScreenshotEnableFlagSecureFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == "LisGooglePlayServicesUid;" &&
            method.name == "MediaBrowserCompatMediaItem" &&
            method.parameterTypes.isEmpty()
    },
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Activity;",
            name = "getWindow",
            returnType = "Landroid/view/Window;",
        ),
        literal(0x2000),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)
```

- `methodCall(getWindow)` + `literal(0x2000)` + `methodCall(addFlags)` is an ordered, structural
  anchor on stable platform APIs and the `WindowManager.LayoutParams.FLAG_SECURE` numeric constant
  (a documented, stable Android SDK value, not an app-chosen literal) — no obfuscated method/field
  name is required as a *filter*.
- The `custom` block additionally pins the exact obfuscated class (`LisGooglePlayServicesUid;`,
  overloaded simple method name `MediaBrowserCompatMediaItem` also exists as a different-arity
  method at the same class, confirmed via `grep -n "MediaBrowserCompatMediaItem" smali/classes2/isGooglePlayServicesUid.smali`
  → three overloads: `()V` static synthetic bridge, `(Z)V` static private, and this `()Z` instance
  method) — per fingerprinting rules this is a legitimate use of `custom` (package/class-descriptor
  pinning), not a sole-obfuscated-name match, mirroring Target Hunt 1's `HookingDetectionProvider`
  fingerprint technique. `patch-writer` should confirm the exact `custom` callback signature against
  the pinned `morphe-patcher 6f189f9` API (same caveat already noted for Target Hunt 1's analogous
  fingerprint — not independently re-verified against patcher source in this pass).
- Patch mechanics: find the `literal(0x2000)` instruction in the match and rewrite its operand to
  `0`, rather than inserting a new instruction — this is a "fold the config value," not a
  "fold the invoke result," pattern (distinguish from the Check 1 and Bureau-SDK fold points, which
  neutralize a verdict *after* its native/platform call returns; here the thing being folded is the
  *flag value itself*, before the call).

#### Limitations

- This patches only the *direct* `screenshotOff()`-triggered path. See Target 2b — the same
  `FLAG_SECURE` value is independently reapplied by an `Activity.ActivityLifecycleCallbacks` hook on
  every `onActivityResumed`, which must also be patched for a complete fix (the two targets are
  presented as a matched pair, not alternatives).
- Does not touch the plugin's `ContentObserver`-based screenshot-*detection* path (separate from the
  FLAG_SECURE *block*) — per `research/FOUNDATIONS.md`'s note that some apps use both mechanisms,
  this patch only restores the ability to take a screenshot; it does not stop the app from being
  *notified* that one was taken (`was_screenshot_taken`/`screenshot_path` events still fire to Dart
  if the OS allows the capture through). This was judged out of scope — the task asked specifically
  about the screenshot *block*, not detection telemetry — but is flagged here per the task's own
  explicit instruction to check for both mechanisms.
- Not verified against other app versions; only this pinned build was decompiled.

---

### Target 2b (secondary, required for completeness): `onActivityResumed` reapplication — `isGooglePlayServicesUid$e1.onActivityResumed(Activity)V`

- Smali file: `smali/classes2/isGooglePlayServicesUid$e1.smali`
- DEX: `classes2.dex`
- Method: `.method public onActivityResumed(Landroid/app/Activity;)V` (lines 187–309)
- Registers/locals: `.locals 2`
- Purpose: inner class implementing `Landroid/app/Application$ActivityLifecycleCallbacks;`
  (`.implements` declared at the top of the file; `EnclosingMethod` annotation points to
  `LisGooglePlayServicesUid;->LPT9()V`, the plugin's lifecycle-hook registration method). On every
  `onActivityResumed`, if the plugin's current state flags (read via synthetic static accessors
  `AudioAttributesImplApi26Parcelizer`/`IconCompatParcelizer`/`MediaBrowserCompatItemReceiver` on the
  outer class — each a different boolean field: plain screenshot-block, image-overlay mode, and
  blur-overlay mode respectively) indicate protection is currently enabled, it re-applies
  `Window.addFlags(FLAG_SECURE)` to whichever `Activity` the user just navigated to. This exists
  because `FLAG_SECURE` is a per-`Window` flag — Android does not propagate it automatically to new
  Activities, so the plugin must re-set it each time the foreground Activity changes. **A complete
  bypass must patch this reapplication path too**, or FLAG_SECURE returns the moment the user
  navigates to a second screen within the app after `screenshotOff()` was called once.
- Smali verified: YES

#### Smali evidence (relevant excerpt — one of three structurally identical `addFlags` call sites in this method; all three share the same `const/16 v1, 0x2000` seed)

```smali
.method public onActivityResumed(Landroid/app/Activity;)V
    .locals 2

    const-string v0, ""
    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    iget-object v0, p0, LisGooglePlayServicesUid$e1;->LPT9:LisGooglePlayServicesUid;
    invoke-static {v0}, LisGooglePlayServicesUid;->RemoteActionCompatParcelizer(LisGooglePlayServicesUid;)Landroid/app/Activity;
    move-result-object v0
    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0

    const/16 v1, 0x2000

    if-eqz v0, :cond_0

    iget-object v0, p0, LisGooglePlayServicesUid$e1;->LPT9:LisGooglePlayServicesUid;
    invoke-static {v0}, LisGooglePlayServicesUid;->AudioAttributesImplApi26Parcelizer(LisGooglePlayServicesUid;)Z
    move-result v0
    if-eqz v0, :cond_0

    iget-object p0, p0, LisGooglePlayServicesUid$e1;->LPT9:LisGooglePlayServicesUid;
    invoke-static {p0}, LisGooglePlayServicesUid;->MediaBrowserCompatCustomActionResultReceiver(LisGooglePlayServicesUid;)V

    invoke-virtual {p1}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
    move-result-object p0
    if-eqz p0, :cond_2

    invoke-virtual {p0, v1}, Landroid/view/Window;->addFlags(I)V      # <-- site 1 (plain screenshot-block state)

    return-void

    :cond_0
    ... (areEqual + IconCompatParcelizer(...)  check, image-overlay state)
    invoke-virtual {p0, v1}, Landroid/view/Window;->addFlags(I)V      # <-- site 2 (image-overlay state)
    return-void

    :cond_1
    ... (areEqual + MediaBrowserCompatItemReceiver(...) check, blur-overlay state)
    invoke-virtual {p0, v1}, Landroid/view/Window;->addFlags(I)V      # <-- site 3 (blur-overlay state)

    :cond_2
    return-void
.end method
```

- Patch point: the single `const/16 v1, 0x2000` (declared once, reused by all three `addFlags` call
  sites further down in the same method) — folding this one literal to `0x0` neutralizes all three
  reapplication branches at once, with the same one-instruction-operand-change minimality as Target
  2a.
- Expected control-flow effect: navigating between Activities within the app after any of the three
  protection modes was enabled no longer re-imposes `FLAG_SECURE` on the newly-resumed Activity's
  window.

#### Fingerprint strategy

```kotlin
object NoScreenshotReapplyFlagSecureFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/app/Activity;"),
    custom = { method, classDef ->
        classDef.type == "LisGooglePlayServicesUid\$e1;" && method.name == "onActivityResumed"
    },
    filters = listOf(
        methodCall(
            definingClass = "Lkotlin/jvm/internal/Intrinsics;",
            name = "areEqual",
            returnType = "Z",
        ),
        literal(0x2000),
    ),
)
```

- `onActivityResumed(Landroid/app/Activity;)V` is itself a stable, non-obfuscated override name
  (inherited from the platform `Application.ActivityLifecycleCallbacks` interface), so using
  `method.name == "onActivityResumed"` inside `custom` is matching a **platform-mandated override
  name**, not an app/SDK-chosen obfuscated name — the same reasoning Target Hunt 1 used for
  `isFridaPresentInMaps` (there: a non-obfuscated vendor name; here: a non-obfuscated interface
  override name) applies. The class descriptor `LisGooglePlayServicesUid$e1;` is still pinned via
  `custom` for safety/uniqueness, consistent with this file's established pattern.
- `literal(0x2000)` anchors on the stable `FLAG_SECURE` platform constant; patch mechanics operate on
  whichever instruction index the `literal` filter matches (the single `const/16 v1, 0x2000` near the
  top of the method, confirmed to be read by all three downstream `addFlags` sites — only one
  literal instruction needs rewriting even though there are three call sites, since smali register
  values are not re-loaded between them).

#### Limitations

- `IconCompatParcelizer(LisGooglePlayServicesUid;)Z` / `MediaBrowserCompatItemReceiver(LisGooglePlayServicesUid;)Z`
  (the image-overlay and blur-overlay state accessors) were not independently traced to their own
  `addFlags`/screenshot-related enable methods (analogous to `MediaBrowserCompatMediaItem()Z` for the
  plain mode) — this task's two named checks (dev-mode dialog, FLAG_SECURE screenshot block) do not
  require tracing the overlay-mode variants, so they were not pursued further; if the app's "privacy
  screen" / app-switcher thumbnail blurring also needs addressing in a future pass, those two
  accessors are the next lead.
- Not verified against other app versions; only this pinned build was decompiled.
- Not validated against a running device in this pass (`patch-validator`'s job once `patch-writer`
  produces the actual patch) — in particular, confirming that Targets 2a+2b together (not just 2a
  alone) are sufficient to keep `screencap` producing a non-black image across an app-navigation
  sequence, not just on the first screen, should be part of that validation.

---

## Rejected / excluded candidates (this section)

1. **`org/npci/upi/security/pinactivitycomponent/GetCredential.smali`'s own `FLAG_SECURE` call**
   (`const/16 v6, 0x2000` / `const/16 v9, 0x2000` → `Window;->setFlags(II)V`, immediately before
   `invoke-super {...}, LremoveCancellable;->onCreate(...)V` inside `GetCredential`'s own `onCreate`
   override around line 35326–35336) — this is the NPCI Common UPI Library's own PIN-entry screen
   applying `FLAG_SECURE` to itself, the same class already investigated in Target Hunt 2 for its
   `hasDeviceLock()` gate. Per that section's own caution (NPCI mandates secure-screen behavior for
   UPI PIN handling across every bank's app bundling this library), this is flagged as the same
   "legitimate device-security precondition, not a RASP false positive in the usual sense" category,
   and left as a documented-but-not-recommended candidate rather than silently folded in with Target
   2a/2b (which are the app's own bundled `no_screenshot` plugin, a general-purpose screenshot block
   applied across the whole app, not scoped to one PIN-entry screen). If the user's screencap test
   specifically happened to land on this PIN-entry screen rather than a general app screen, this
   would be the actual mechanism instead of (or in addition to) Targets 2a/2b — `patch-validator`
   should confirm which screen(s) the black-screencap reproduction covers before assuming Targets
   2a/2b fully resolve the report.
2. **Flutter/AndroidX framework `setFlags`/`addFlags` call sites** (`InAppWebViewChromeClient`,
   `handleOnBackPressed` [AlertController decoy], `SingleViewPresentation`, `FlutterActivity`,
   `FlutterFragmentActivity`, `compareTo`, `setEnabled`, `zaar`, `zzxy`) — all read and confirmed to
   use flag values other than `0x2000`/`FLAG_SECURE` (`0x200`, `0x8`, `-0x80000000`, `0x18`), i.e.
   unrelated window-flag usage (soft-input mode, touch-modal behavior, status-bar translucency) —
   excluded.
3. **`onDeveloperModeStatusChanged.smali` / `onDeveloperModeStatusChanged$LPT6.smali`** — decoy
   classes whose simple names exactly match a real Bureau SDK callback method name
   (`SuspiciousSignalCallback.onDeveloperModeStatusChanged(Z)V`, see below) but are unrelated:
   reading the full method body (`LPT9(J)LonMockGpsStatusChanged;`) shows this is actually a
   video-format/MIME-type (`"video/mp4"`, `"video/quicktime"`) timestamp-delta calculator feeding a
   class literally named `LonMockGpsStatusChanged;` — confirmed no relation to developer-mode
   detection. Excluded per the established decoy-naming trap pattern (Target Hunts 1–3).
4. **`Lcom/bureau/devicefingerprint/models/SuspiciousSignalCallback;`** — the one **real**,
   fully-package-qualified Bureau SDK interface found in this search, declaring
   `onADBConnectedStatusChanged(Z)V`, `onADBEnabledStatusChanged(Z)V`, `onDeveloperModeStatusChanged(Z)V`,
   `onDeviceRooted(Z)V`, `onHookingStatusChanged(Z)V`, etc. — exactly the real-time signal names one
   would expect for this task's check. **Confirmed dead/unused**: `grep -rn` for the fully-qualified
   interface type anywhere else in the APK (as a field type, cast target, or `implements` clause)
   returns zero hits beyond the interface's own declaration — nothing in this app build implements
   or registers for this interface. This is inert Bureau SDK surface bundled into the APK but not
   wired up by the app; not a viable target for this task's confirmed-firing behavior. Not confused
   with the equally-named-but-fake `LSuspiciousSignalCallback;` (classes2, root package, no `Lcom/bureau`
   prefix) and `LSuspiciousSignalCheckMode;`/`LonADBConnectedStatusChanged;`, which were also checked
   and are themselves media3 FLV-extractor/EMSG-metadata decoy classes, same trap pattern again.
5. **`Packages.smali`** — investigated as a candidate implementer of the real
   `SuspiciousSignalCallback` interface (it holds instance fields of type `LSuspiciousSignalCallback;`
   and `LonADBConnectedStatusChanged;`) but both of those are the **fake/decoy** versions (confirmed
   by their `.super`/`.class` headers: `Landroidx/media3/extractor/flv/TagPayloadReader;`), not the
   real `Lcom/bureau/...` interface — `Packages.smali` itself is media3 FLV container-parsing code
   (`ExtractorInput`, `ParsableByteArray`, ID3/SCTE-35 tag handling), unrelated. Excluded.

## Limitations (overall, this section)

- Only this pinned build's `classes`/`classes2`/`classes3` smali trees (from the same pristine
  split-bundle decompile already used in Target Hunts 1–3) were searched; not verified against other
  app versions.
- Check 1's root cause (the Dart-side dialog that consumes `isDeveloperModeEnabled`/
  `isUSBDebuggingEnabled`'s `MethodChannel` result) is **not traced past the native boundary** — this
  static smali pass cannot see into `libapp.so` Dart AOT code. Folding the two native booleans to
  `false` is expected to be sufficient (Dart has no other local signal for this specific result), but
  this is not independently confirmed against a running device in this pass.
- Check 2's two targets (2a+2b) address the plugin's `FLAG_SECURE`-setting code paths exhaustively
  (every `addFlags`/`setFlags` call site in `LisGooglePlayServicesUid`/`LisGooglePlayServicesUid$e1`
  with the `0x2000` literal was found and is covered), but the plugin's screenshot-*detection*
  `ContentObserver` path is deliberately left untouched (see Target 2a Limitations) and NPCI's
  independent `GetCredential`-scoped `FLAG_SECURE` call is deliberately left as a flagged-but-rejected
  candidate pending a product decision (see Rejected Candidate 1).
- Neither Check 1 nor Check 2's targets were validated against a running device in this pass —
  that is `patch-validator`'s job once `patch-writer` produces the actual patches.

---

# YONO SBI (com.sbi.lotusintouch) — Target Hunt 5: signature-reading call sites behind the DexGuard tamper reaction

**Follow-up to Target Hunt 3.** That section confirmed the launch-crashing `ArithmeticException:
divide by zero` is DexGuard's tamper-detection reaction to a signing-certificate mismatch
(reproduced on a genuine, unpatched, un-merged build re-signed with a throwaway key — nothing else
varied), and that the reaction itself is reflection-triggered with **zero** static call sites for
the decoy `Runnable` classes (`B`/`C`/`D`/`F`/`I`/`J`/`S` in `smali/classes2`'s root package).
Patching those decoy classes is therefore pointless; this hunt instead searches for wherever the
app (or anything it bundles) *reads* its own installed signing certificate, on the theory that
folding every such read to report the genuine certificate defeats whatever comparison consumes it,
local or not, without needing to find that comparison itself.

## Search method (all three dex shards: `smali/classes`, `smali/classes2`, `smali/classes3`)

1. `GET_SIGNATURES`/`GET_SIGNING_CERTIFICATES` as literal strings: **zero hits anywhere** (these
   are `PackageManager` flag *constants*, i.e. plain `int` literals like `0x40`/`0x8000000` in
   smali, not strings — confirmed no code spells the symbolic name out).
2. `PackageManager.getPackageInfo` call sites: ~50 hits across all three dex shards. Every hit
   whose immediately-preceding `getPackageName()` call (i.e. querying *this app's own* package, not
   a parameter) was traced individually:
   - `NestfgetsubtypeToLabel.smali` (queries `"com.android.vending"`'s own versionCode, a Play
     Store availability check — not this app's signature), `setScopes.smali`,
     `getBrowserClient$invoke.smali`, `_resumeWith.smali`, `getOnBackPressedDispatcherannotations.smali`,
     `getTotalRAM_.smali`, `blockingConnect.smali`, `com/bureau/base/AppInfo.smali` — all read only
     `PackageInfo.versionCode`/`versionName` (GMS compatibility checks, WorkManager/ProfileInstaller
     cache keys, Bureau's own telemetry) with flags `0x0`/`0x1000`/`0x84`, never a signature flag.
   - `afterTextChanged.smali` (flag `0x84` = `GET_SERVICES|GET_META_DATA`) reads
     `PackageInfo.services` for an AndroidX CameraX feature-combination provider lookup — unrelated.
   - None of these own-package `getPackageInfo` call sites request `GET_SIGNATURES` (`0x40`) or
     `GET_SIGNING_CERTIFICATES` (`0x8000000`).
3. `PackageInfo.signatures`/`.signingInfo` field and `Landroid/content/pm/Signature;`/
   `Landroid/content/pm/SigningInfo;` type usage: narrowed the ~50 `getPackageInfo` hits to the
   handful that actually touch these types:
   - `smali/classes/unregisterOnLoadCanceledListener.smali` (line 144-153:
     `getPackageInfo(Ljava/lang/String;I)` with flag `0x40`=`GET_SIGNATURES`, then
     `PackageInfo;->signatures`) and its sibling `smali/classes2/detachService$invoke.smali`
     (line 37-45, same shape, flag `0x40`) — **both are the AndroidX `androidx.core.provider.FontProvider`
     compat shim** (`ContextCompatApi19Impl`/a later variant), confirmed by the surrounding
     structure (`LdetachService$RemoteActionCompatParcelizer;->e1`/`LPT6` methods matching
     `FontProvider`'s known `queryIntentContentProviders`/`getSignatures`/`"Unable to get provider
     info prior to API 19"` shape exactly) — this verifies the signing certificate of a **separate,
     externally-installed font-provider package** (the parameter `p2`/`p1` string, never this app's
     own `getPackageName()`), for Android's Downloadable Fonts feature. Not this app's own
     signature, not a tamper check — a legitimate, unrelated AndroidX security check that must stay
     untouched.
   - `smali/classes2/addOnContextAvailableListener.smali` (line 4053-4067): `getPackageName()` →
     `getPackageInfo(Ljava/lang/String;I)` with flag `0x8000000`=`GET_SIGNING_CERTIFICATES` →
     `SigningInfo;->getSigningCertificateHistory()[Landroid/content/pm/Signature;`. This **is** a
     read of this app's own signing certificate. Already traced in Target Hunt 4's "Hypothesis ruled
     out" section: its sole caller is
     `Lfinal;->MediaBrowserCompatCustomActionResultReceiver(Lfinal;)Lcom/bureau/devicefingerprint/models/devicedataholder/SignaturesInfo;`
     (`smali/classes3/final.smali`) — Bureau SDK's own device-fingerprint *telemetry* collector
     (same family as `HookingDetectionProvider`, `NetworkInfoProvider`, etc. from Target Hunt 1),
     which builds a `SignaturesInfo` object to report to Bureau's backend. It does not compare the
     result to anything locally and does not branch on it — not a local gate — but it is the one
     concrete, smali-verified call site in this APK that reads this app's own signing certificate
     through a standard, non-reflective Android API.
   - `smali/classes2/com/google/android/gms/common/{GoogleSignatureVerifier,AndroidUtilsLight,GooglePlayServicesUtilLight}.smali`,
     `smali/classes3/{zzxr,ActivityRecognition}.smali`, `smali/classes3/org/chromium/base/BuildInfo.smali`
     all also touch `Signature`/`SigningInfo`/`getSigningCertificateHistory` — all previously traced
     in Target Hunt 3/4 as GMS verifying **its own** package's signature, or Chromium WebView
     diagnostics — never this app's certificate, never a gate on this app's launch.
4. `PackageManager.checkSignatures`: **zero hits anywhere in the APK** (confirmed again in this
   pass; matches Target Hunt 3's finding).
5. `MessageDigest` usage near `Signature`: of the ~49 files using `MessageDigest` anywhere, only
   `com/bureau/base/HashUtil.smali` (Bureau's own general-purpose hash helper, called from many
   places, not Signature-specific), the already-ruled-out GMS/Chromium files above, and NPCI's own
   hashing helpers (`org/npci/upi/security/pinactivitycomponent/{u,f}.smali`,
   `in/org/npci/commonlibrary/f.smali`, `com/sbi/npci/npci/CryptoUtils.smali` — all unrelated to a
   signature/tamper verdict, consistent with NPCI's library being a UPI PIN-handling component per
   Target Hunt 2) appear; no file hashes a `Signature.toByteArray()` result and compares it to a
   baked-in constant anywhere in this build.

## Conclusion

**No app-owned signature *comparison*/verdict call site was found anywhere in this APK.** The only
concrete, non-reflective read of this app's own signing certificate is Bureau SDK's inert
telemetry collector (`addOnContextAvailableListener.smali` → `SigningInfo.getSigningCertificateHistory()`),
which does not gate anything locally. This is consistent with — not a contradiction of — Target
Hunt 3's finding that the actual tamper reaction is reflection-triggered: whatever instantiates the
decoy `Runnable` classes on a cert mismatch does so through a path invisible to static xref search,
and by the same token, whatever it reads the certificate through (if it reads it at all, rather
than e.g. comparing a dex/class-layout checksum) is not a plain `invoke-virtual`/`iget-object`
instruction this pass can find. Per this task's own design guidance, this rules out a narrow,
single-Fingerprint "fold the verdict" patch (there is no verdict call site to fingerprint) and
justifies the broader whole-dex hook technique instead.

## Patch implemented: `DisableSignatureTamperCheckPatch`

`patches/src/main/kotlin/app/sbi/patches/rasp/DisableSignatureTamperCheckPatch.kt` — a
`classDefForEach` whole-dex scan (no named `Fingerprint`, consistent with
`research/PATCHING_PLAYBOOK.md`'s "Banked for later" entry citing `Nai64/Nai64ExtraPatches`'
`SpoofAppSignaturePatch.kt`/`SpoofSignatureMatchPatch.kt` as the reference shape for this
situation), restricted to classes whose defining-class descriptor does **not** start with a known
third-party/framework prefix (`Landroid/`, `Landroidx/`, `Lcom/google/`, `Lorg/chromium/`,
`Lorg/npci/`, `Lin/org/npci/`, `Lkotlin(x)?/`, `Lokhttp3/`, `Lokio/`, `Lretrofit2/`, `Ldagger/`,
`Lcom/nuclei/`, `Lcom/hcl/`, `Lcom/pichillilorenzo/`) — this deliberately excludes the AndroidX
`FontProvider` and GMS/Chromium self-signature-check sites found above (spoofing those would break
unrelated, legitimate checks of *other* packages' certificates), while still covering
`Lcom/bureau/*` and any root-package decoy class, i.e. everything actually app-or-vendor-owned.
Within scope, it:

- Hooks every `SigningInfo.getSigningCertificateHistory()`/`getApkContentsSigners()` call (matches
  `addOnContextAvailableListener.smali`'s Bureau-telemetry call site above) and replaces the
  returned `[Landroid/content/pm/Signature;` with a freshly constructed one-element array holding a
  `Signature` built from the **genuine Play Store release's certificate bytes**, decoded at runtime
  from a baked-in base64 constant via `android.util.Base64.decode` (API 8+, well within the pinned
  API 26 floor `checkAndroidApi` enforces).
- Folds `PackageManager.checkSignatures(..)I` to `SIGNATURE_MATCH` (`0x0`) as defense-in-depth for a
  future app update, even though it has zero call sites in this build — matching
  `Nai64ExtraPatches`' `SpoofSignatureMatchPatch.kt` technique exactly, since this one *is* a
  straightforward, correct port (unlike their `SpoofAppSignaturePatch.kt`, whose own
  `getPackageInfo`/`getPackageArchiveInfo` hook never actually rewrites a `PackageInfo`'s signature
  fields when read — verified by reading that file's current source in full before deciding not to
  port it as-is).
- Does **not** hook the legacy `PackageInfo.signatures` field read directly, because the only two
  hits for that field (`unregisterOnLoadCanceledListener.smali`/`detachService$invoke.smali`) are
  the AndroidX `FontProvider` check of an external font-provider package, not this app's own
  certificate — folding that field universally (with no way to distinguish "whose package" a given
  `iget-object` read is for without deeper dataflow tracing) would spoof a legitimate, unrelated
  AndroidX security check instead of fixing anything.

### Certificate extraction and verification

The genuine signing certificate (DER, 889 bytes) was extracted directly from the APK Signing Block
v2 of this worktree's pristine, unmodified `analysis/yono-sbi/bundle/extracted/base.apk` (a small
Python script parsing the standard length-prefixed v2 block structure — `apksigner`/`keytool` don't
expose the raw DER for a v2/v3-only-signed APK, since there is no legacy `META-INF/*.RSA` file
here). The extracted bytes were verified byte-for-byte correct by independently hashing them
(SHA-256/SHA-1/MD5) and confirming an exact match against `apksigner verify --print-certs`'s
digests for Signer #1 (`435776891f2ca214e3ed167c42f60e47d96fa49e0c9ea76dbd9936fa54f15f42` /
`8d32bdc898ef38d82dd9bfad714d92c99ba97a34` / `1729078a30226594204dce76a63be5a3`, subject
`CN=LOTUS, OU=SBI GITC, O=SBI, L=NAVI MUMBAI, ST=MAHARASHTRA, C=IN`) — not the separate Source Stamp
signer (`CN=Android, O=Google Inc.`), which is unrelated.

## Limitations

- **This patch cannot intercept raw reflection** (`Method.invoke` on these same APIs). The decoy
  `Runnable` classes' own trigger path already demonstrates this app's protection uses exactly that
  technique to defeat static-xref-based patching (Target Hunt 3); if the real certificate read also
  goes through reflection rather than a direct `invoke-virtual`, this patch will not reach it. This
  is stated plainly rather than overclaimed: the one concrete signature-read call site found
  (Bureau's telemetry collector) is not provably *the* mechanism behind the crash, only the one
  genuine, non-reflective read this pass could locate.
- Only this pinned `2.30.02`/`23010004` build was searched; not verified against other app
  versions.
- Not validated against a running device in this pass — confirming whether this patch alone is
  sufficient to let a re-signed build launch without the `ArithmeticException` crash is explicitly
  out of scope for this pass (a separate step handles on-device validation).

## Target Hunt 6: locating and neutralizing the delayed-crash decoy-reaction family

Crash trace (fires ~12-15s after launch, even with the 5-patch build + signature spoof applied):
```
FATAL EXCEPTION: Thread-2
java.lang.NullPointerException: null receiver
  at java.lang.reflect.Method.invoke(Native Method)
  at io.flutter.embedding.engine.FlutterEngineGroup.$$a(:1233)
  at java.lang.reflect.Method.invoke(Native Method)
  at invoke.run(Unknown Source:4491)
```

Spent significant effort trying to locate a top-level, no-package class literally named
`invoke` (the bottom frame) in decompiled smali — never found it in any available tree
(confirmed via `find -iname "invoke.smali"` returning only one unrelated, confirmed-irrelevant
`a/invoke.smali` ListView subclass, consistently, across a stale `/tmp/merged-decode` tree AND a
fresh apktool decompile of the exact `base.apk` under test). Dynamic tracing (Frida via objection
gadget injection, and via LAMDA/firerpa) also both dead-ended on unrelated tooling issues (see
playbook). **Lesson: don't chase the bottom frame of a reflection-chain crash trace by class name
if it resists static location — walk UP the trace to the next frame that names a real,
findable symbol instead.**

The frame above it, `FlutterEngineGroup.$$a(:1233)`, names a REAL class that decompiles fine.
Reading its body revealed it is NOT actual Flutter code — it's an injected decoy reaction method
hidden inside the real `FlutterEngineGroup` class, identifiable by: fake non-monotonic `.line`
annotations (`.line 1233`, `.line 0`), self-modulo arithmetic obfuscation (`rem-int p2, p1, p1`),
a char-array string decoder call (`invoke-static {...}, <class>;->a([CI[Ljava/lang/Object;)V`),
and ends by reflectively resolving a method on `MainActivity$Companion` via
`Class;->getMethod(String, Class[])` + `AccessibleObject;->setAccessible(true)`, then invoking it
via `Method;->invoke(Object, Object[])` — but the receiver register passed had earlier been
zeroed out by the `rem-int p2, p1, p1` step (`p1=2`, so `p2 = 2%2 = 0`), making the receiver
`null` for what is presumably a non-static resolved method → guaranteed
`NullPointerException: null receiver`, deterministically, every time this decoy fires, regardless
of which top-level `Runnable` decoy class (the `invoke.run()` caller) triggered it.

**Searched the whole dex for this pattern's scope**: `grep -rl 'method public static \$\$a('
smali*` found this exact method, with the exact same signature
`$$a(Landroid/content/Context;JJ)V`, injected into **28 unrelated classes** spread across all 4
dex shards — real app classes, okhttp, Firebase, GMS, Chromium, and (notably) classes named like
genuine R8/D8 lambda-desugaring synthetics (`$$ExternalSyntheticLambda0/1/2`), confirming the
decoy-name-collision pattern applies here too: DexGuard reuses real synthetic-lambda class names
as decoy hosts, so `grep`-ing for "ExternalSyntheticLambda" and assuming genuine lambda code is
unsafe. Every one of the 28 has the IDENTICAL signature `(Landroid/content/Context;JJ)V` — no
genuine, unrelated code across okhttp/Firebase/GMS/Chromium/Flutter would coincidentally repeat
one exact signature 28 times. This is a clean, unique, scriptable fingerprint for the whole
decoy-reaction family.

**Fix**: whole-dex scan (same `classDefForEach` technique as patch 5, the signature-spoof patch)
for any method where `name == "$$a"` AND `descriptor == "(Landroid/content/Context;JJ)V"`, fold
its body to `return-void` immediately. This neutralizes all 28 decoy sites in one patch,
regardless of which specific decoy `Runnable` class ends up reflectively invoking it at runtime —
so the still-unlocated `invoke` class and any of its siblings (`B`, `C`, `D`, `F`, `I`, `J`, `S`
from the earlier divide-by-zero decoy family) become irrelevant: even if they still get
instantiated and `run()`, the reflective call into `$$a` now returns harmlessly instead of
crashing.

## Target Hunt 7: Bureau `isDebuggerAttached()` decoy gate, and conclusive proof the
## `invoke.run`/`zzgj.e1→zzgj.invoke→zzgk.LPT6` crash family cannot be statically fingerprinted

**Correction to this worktree's own analysis freshness first**: `analysis/yono-sbi/decompiled` and
`analysis/yono-sbi/smali` were generated against versionName `2.30.01` (versionCode `23010002`),
but the pristine `base.apk` this whole patch-build-test pipeline actually extracts and tests
against (`analysis/yono-sbi/bundle/extracted/base.apk`) is `2.30.02` (versionCode `23010004`) — a
later Play Store update. Structural/whole-dex-scan patches (patch 5's `SigningInfo` scan, the
`$$a` decoy-family fold) are version-independent and unaffected, but **any attempt to locate a
specific obfuscated class/method by exact name against the `analysis/yono-sbi/` tree is searching
the wrong build** - R8/DexGuard reassigns synthetic names per compilation, so names present in
2.30.01's smali are not guaranteed to exist, or to mean the same thing, in 2.30.02. This cost
significant time this session (see below) before being caught. **Always re-decompile the exact
`bundle/extracted/base.apk` currently in use, not an earlier recon pass's snapshot, before trusting
a class-name-based search.**

### The Bureau `isDebuggerAttached()` decoy gate (patch 7, `DisableDebuggerCheckDecoyGatePatch`)

`Lcom/bureau/devicefingerprint/datacollectors/DebuggableInfoProvider;->isDebuggerAttached()Z`
gates its entire decoy branch on
`Lcom/google/firebase/messaging/GmsRpc$$ExternalSyntheticLambda0;->LPT9(Ljava/util/List;)I`
returning non-zero (confirmed via smali: `invoke-static {v2}, ...->LPT9(...)I` /
`move-result v4` / `if-eqz v4, :cond_8` skips straight to the real `Debug.isDebuggerConnected()`
fallback when the result is zero). This is a legitimate, single-call-site, staticly pinnable
chokepoint (confirmed via `grep -rn` across all dex shards: exactly one call site), and patch 7
folds it to always-zero. **This patch is real and worth keeping, but it does NOT fix the
divide-by-zero crash** - see below for why; its header comment and description over-claimed this
and have been corrected to describe only what it verifiably does (fold this one gate).

### The crash is NOT one deterministic thing - at least two independent sites, one is unlocatable in principle

Across repeated, longer-window (45-90s) tests this session, the same underlying
`ArithmeticException: divide by zero` surfaced via **two different call chains**, at two different
points in the app lifecycle, and reproduced on builds with every patch combination tried
(including zero patches) - confirming (again, independently of Target Hunt 6's `$$a`/`invoke`
finding) that this is DexGuard's signing-certificate tamper-detection reaction, not something any
of this repo's RASP-bypass patches cause:

1. **Late/background-thread site** (`Target Hunt 6`'s `invoke.run`, Thread-2, reached via Flutter
   plugin registration, 12-60+s after launch depending on run).
2. **Early/main-thread site**, newly found this session via hand-crafted Frida gadget
   instrumentation (see playbook for the tooling story): `ParentApplication.attachBaseContext()`
   reflectively invokes a chain that bottoms out in a real `ArithmeticException`:
   ```
   Caused by: java.lang.ArithmeticException: divide by zero
     at zzgk.LPT6(Unknown Source:175)
     at zzgj.invoke(:3289)
     at zzgj.e1(Unknown Source:12)
     at java.lang.reflect.Method.invoke(Native Method)
     at com.sbi.lotusintouch.ParentApplication.attachBaseContext(:390)
   ```
   This reproduced **identically** (same class/method names, same line numbers) across two
   separate app launches/reinstalls - so this specific decoy is NOT randomly renamed per run (a
   hypothesis floated and then disproven mid-session). It IS, however, **conclusively absent from
   every dex shard's static bytecode**: exhaustively checked every `zzgj.smali`/`zzgk.smali` under
   every `com/google/android/gms/internal/*` package present in this build (auth, fido,
   mlkit_common, time, mlkit_vision_barcode, mlkit_vision_common,
   mlkit_vision_barcode_bundled) plus every dex shard's default (package-less) class listing - none
   declare an `e1()` or `invoke()` method, and `apktool d` reported zero duplicate/skipped classes
   during decode. A class that is called via reflection, reproduces deterministically, yet has no
   matching `.class`/type descriptor anywhere in the shipped dex **must be constructed at
   runtime** (likely via the same deterministic-reflection-table mechanism documented for
   `getDefaultSignChallenge.LPT6[N]` elsewhere in this app - same naming conventions, `LPT6`/`e1`
   reused everywhere).

**Conclusion**: a `Fingerprint`-based (or any static-bytecode-based) patch fundamentally cannot
target a class that does not exist until runtime, regardless of how deterministically it's named.
Patch 7 (and any future patch at this same layer) is a legitimate, narrowly-scoped mitigation of
one upstream decision gate - not a cure for the underlying crash. Per the existing playbook
entry ("DexGuard reaction crashes fire on re-signing alone"), the actual, only reliable fix for
testing this app at all is a genuine, original-key-signed build, or a rooted device with
signature-spoofing - not a patch. This matches this repo's own stated charter: bypassing a real,
working anti-repackaging check is explicitly a different thing from fixing a false-positive RASP
check, and isn't pursued further here for that reason as well as the technical one.

---

## Target Hunt 8: final on-device validation of all 7 patches (2026-12-04)

Built the full 7-patch bundle, applied it to a fresh copy of the pristine `2.30.02` `base.apk`,
re-signed (test keystore) and installed all splits via `adb install-multiple`, on a device with
BOTH `frida-server` running (shell uid) AND developer options/USB debugging genuinely enabled —
a deliberately hostile environment for patches 1-3. Two separate launch+logcat-capture runs
(~6-7s and ~15 minutes/multiple relaunch cycles respectively).

**Confirmed working:**
- **Patch 4** (`DisableScreenshotBlockPatch`, FLAG_SECURE): screenshot taken ~3s post-launch via
  `adb shell screencap` captured the actual YONO SBI splash-screen content (logo, status bar),
  not a black frame — proves FLAG_SECURE did not block the capture.
- **Patch 6** (`DisableAntiTamperReactionPatch`, `$$a` decoy fold): grepped both full logcat
  captures (~1900 lines each, spanning several app launch/crash/relaunch cycles) for the
  Target-Hunt-6-documented `"null receiver"` / `$$a(` signature — **zero matches in either
  capture**. The 28-site decoy-reaction NPE family never fired once across this validation.

**Positive but not airtight (absence-of-evidence over a bounded window):**
- **Patches 1-3** (root/Frida/dev-mode-ADB detection): zero root/Frida/developer-option
  detection or block messages appeared in either logcat capture, including the ~15-minute,
  multi-relaunch run — despite the hostile test environment. No direct "returned false" log
  confirmation exists (these SDKs don't log their verdict), so this is absence-of-detection
  evidence, not a direct return-value assertion.

**Inconclusive:**
- **Patch 5** (`DisableSignatureTamperCheckPatch`): the known, pre-existing, unrelated
  `VerifyError: Verifier rejected class zzxr: ... 'Signature[]' not instance of 'SigningInfo'`
  still appears in `GeneratedPluginsRegister` (Flutter/GMS plugin registration) in both captures,
  identically. This is a separate GMS-internal API-shape mismatch, NOT a path patch 5's actual
  fingerprints target (`SigningInfo.getSigningCertificateHistory()`/`getApkContentsSigners()`,
  `PackageManager.checkSignatures`) — no log evidence from either capture directly exercises
  those specific call sites, so patch 5 remains unconfirmed by direct observation (though it
  applies cleanly and its logic was already verified statically in Target Hunt 5).

**Untestable automatically:**
- **Patch 7** (`DisableDebuggerCheckDecoyGatePatch`): inherently requires an attached debugger to
  exercise its gated branch; no practical way to verify at runtime without one. Marked `[stub]`
  (see patch source) pending a future session with debugger-attach instrumentation available.

**Reconfirmed (again), now with one new detail:** the pre-existing, unrelated DexGuard
signing-cert tamper-reaction `ArithmeticException: divide by zero` still fires on this re-signed
build regardless of patches. In the second (longer) run it was observed firing on **both**
`Thread-2` (`invoke.run`) **and**, in the same instant, on `main` (via `Handler.handleCallback`
dispatching a `B.run()` posted message) — i.e. the same underlying divide-by-zero condition can
surface through at least two different dispatch paths in a single crash event, not just the one
documented in Target Hunt 7. Doesn't change the conclusion (still DexGuard's own anti-repackaging
reaction, still unfingerprintable per Target Hunt 7's exhaustive proof, still out of scope).

No new fingerprint-match failures; all 7 patches applied successfully on every build in this
validation.
