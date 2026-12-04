# SDK/protection notes: Bureau device-fingerprinting SDK + DexGuard runtime internals

Generic, app-independent notes on the specific vendor SDK and protection-suite internals
encountered while patching YONO SBI (`com.sbi.lotusintouch`). Kept separate from
`analysis/yono-sbi/notes/target-hunt.md` (which is YONO-SBI-specific, with exact line numbers and
register allocations for that one build) so the *recognizable, portable* parts — "if you see this
shape in a different app, here's what it is and how to approach it" — aren't buried in one app's
investigation log. See `PATCHING_PLAYBOOK.md`'s "Known vendor RASP/anti-fraud SDKs" table for the
one-line summary; this file is the expanded version.

## Bureau SDK (`com.bureau.*`, package `com.bureau.devicefingerprint`/`com.bureau.checkRoot`)

A device-fingerprinting / fraud-risk SDK. Confirmed native libs: `libbureau-b1h1.so`,
`libndkdatacollector.so`, `libsecure_keys.so`. Java wrapper classes are **not** DexGuard-renamed
(fully readable package/class/method names) even in an otherwise heavily obfuscated app — this
held true across both Bureau checks found in YONO SBI, and is the single most useful fact for
future target-hunting against this SDK: grep for the literal `com/bureau/` package path first,
don't assume you need to deobfuscate anything to find it.

### Recognizable shapes

- **Native root check**: `com.bureau.checkRoot.VerifyRootNative.checkForRoot([Ljava/lang/Object;)I`,
  consumed by `com.bureau.checkRoot.VerifyRoot.checkForRootNative()Z` as one OR-term inside a
  broader `isRooted()` (which also runs ordinary RootBeer-style Java checks in the same class —
  folding only the native term is the correct, minimal-blast-radius patch).
- **Native Frida/hooking check**: `com.bureau.devicefingerprint.tools.NDKMappers.checkFrida()I`,
  consumed by a private `isFridaPresentInMaps()Z`, itself wrapped by a `public final run()Z` —
  this `run()` method name is a shared contract across sibling "data collector" classes in the
  same package (`NetworkInfoProvider`, `DebuggableInfoProvider`, `CallInfoProvider`,
  `LocationInfoProvider`, ...), all aggregated by an internal, heavily-obfuscated Bureau class
  (DexGuard-renamed differently per build/app — do not rely on its name).
- **Debugger-attached check**: `com.bureau.devicefingerprint.datacollectors
  .DebuggableInfoProvider.isDebuggerAttached()Z`. In at least one observed build this method
  additionally gated entry to an app-injected decoy-reaction branch (see "Decoy-reaction family"
  below) behind an unrelated-looking call elsewhere in the app's own code
  (`GmsRpc$$ExternalSyntheticLambda0.LPT9(List)I` in YONO SBI) — Bureau's own check logic was a
  plain `Debug.isDebuggerConnected()` fallback once that gate returned zero. Treat the gate
  (whatever form it takes) and the SDK's actual check as two separate patch targets; folding the
  gate stops the decoy branch, not necessarily anything about the SDK's own verdict.
- **Decoy root-package class**: at least one of Bureau's "public" class names is duplicated by an
  app-owned, root-package (no `com/bureau` prefix) decoy class of the same simple name (e.g. a
  bare `HookingDetectionProvider.smali` with no package) — **never anchor a fingerprint on a bare
  class/method name from this SDK family; always pin the full `com/bureau/...` descriptor**, via
  a `custom` filter or `definingClass` on the fingerprint, not `name`-only matching.

### Patch pattern (applies to both native-check targets found so far)

Standard "fold `invoke` + `move-result` into a constant" (see `FOUNDATIONS.md`). Anchor the
`Fingerprint`'s `methodCall` filter on the **Bureau SDK method reference** itself
(`definingClass`/`name`/`parameters`/`returnType` all vendor-owned, never app-owned), immediately
followed by `opcode(Opcode.MOVE_RESULT, ...)`. Read the destination register off the matched
`MOVE_RESULT` instruction at patch-apply time (`getInstruction<OneRegisterInstruction>().registerA`)
rather than hardcoding a register number — the compiler's register allocation isn't guaranteed
stable across builds/versions even when the method body is otherwise identical. **Use
`const/16`, not `const/4`, whenever the target register could belong to a method with more than
16 locals** (`const/4` is smali format 11n, 4-bit register field, v0-v15 only; `const/16` is
format 21s, 8-bit field, v0-v255 — check the method's `.locals` count before choosing).

## DexGuard runtime internals observed (app-independent patterns)

These are DexGuard/R8 protection-suite behaviors, not Bureau-specific, and are worth recognizing
quickly in any future DexGuard-protected target:

### The decoy-reaction family (reflective, deterministic, often unfingerprintable)

DexGuard can inject reaction code that is reached only reflectively (`Class.getMethod` +
`Method.invoke`), hidden inside the body of an otherwise-real class (observed: injected as an
extra method inside genuine `FlutterEngineGroup`, with fake non-monotonic `.line` annotations,
self-modulo arithmetic obfuscation like `rem-int p2, p1, p1` to zero a register, and a
char-array string decoder call, before reflectively invoking a method with the now-null receiver
— producing a deterministic `NullPointerException: null receiver` every time it fires). Two
properties make this family tractable even though the trigger path (a `Runnable`-shaped class
calling `.run()` on a timer/background thread) is hard to pin down:

1. **The decoy *implementation* method is often repeated verbatim, with an identical signature,
   across dozens of unrelated classes** (confirmed: 28 occurrences of a `$$a
   (Landroid/content/Context;JJ)V` method across app, okhttp, Firebase, GMS, and Chromium
   classes in one build). A whole-dex scan for that exact name+descriptor pair, folding every
   match's body to `return-void`, neutralizes the entire family in one patch — regardless of
   which specific caller ends up invoking it.
2. **DexGuard reuses real synthetic-lambda naming conventions as decoy hosts** (`$$a`,
   `$$ExternalSyntheticLambda0/1/2`-shaped names). Don't assume a method matching one of these
   patterns is genuine R8/D8-generated code just because the name looks like it — read the body.

**A class can be reflectively, deterministically named and reproduce identically across repeated
launches/reinstalls, yet have zero static presence in any dex shard** — i.e. it is constructed
entirely at runtime (same mechanism as other deterministic-reflection-table naming observed
elsewhere in DexGuard-protected code, e.g. `<Class>.LPT6[N]`-style accessors). Before concluding a
crash site "must be in the dex somewhere, we just haven't found it yet," exhaust: (a) every
plausible package directory via its real smali class name, (b) every dex shard's package-less
(default) class listing, and (c) confirm `apktool d` reported zero duplicate/skipped classes
during decode (ruling out a decode failure as the explanation). If all three check out empty, the
right conclusion is "runtime-synthesized, not a static fingerprint target" — stop looking for the
`.smali` file, it doesn't exist to find.

### Signing-certificate tamper reaction fires on re-signing alone

A DexGuard-protected app's own anti-repackaging check (comparing the running APK's signing
certificate against an expected value) is a genuine, working protection — not a RASP false
positive this repo's patches are chartered to bypass (see root `CLAUDE.md`). **It will fire on
any Morphe-patched build, with no patches applied at all**, because `morphe patch` re-signs with
a different key by construction. Expect:

- A variable, sometimes long delay before the reaction surfaces (observed range: under 1 second
  to 60+ seconds after launch) — **always observe a freshly-launched build for 45-90+ seconds
  before concluding "no crash,"** not 8-15s; multiple false "patch X is safe" conclusions this
  session were built on short windows later disproven.
- The reaction can surface through more than one independent dispatch path in the same build —
  observed both a background-thread path (`Thread-2`, reached via Flutter plugin registration)
  and a main-thread path (`Handler.handleCallback` dispatching a posted `Runnable`) producing the
  identical `ArithmeticException: divide by zero` in the same crash event.
- The only real fix for *testing* such an app at all is a build signed with the original key, or
  a rooted device with signature-spoofing at the OS level — not a patch. Don't spend further
  session time trying to fingerprint-patch this reaction once it's confirmed to reproduce on a
  zero-patch control build; that's the signal to stop and document, not keep digging.

### A real, separate `VerifyError` quirk seen alongside the above (don't conflate the two)

`GeneratedPluginsRegister` (Flutter/GMS plugin registration init) can throw
`VerifyError: Verifier rejected class <X>: ... 'this' argument 'Reference:
android.content.pm.Signature[]' not instance of 'Reference: android.content.pm.SigningInfo'` —
this is a GMS-internal class built against the old `Signature[]`-returning
`PackageManager.getSignatures` API being verified against a device/runtime that expects the newer
`SigningInfo`-based API shape. It is **unrelated to this repo's own signature-spoof patches**
(which target `SigningInfo.getSigningCertificateHistory()`/`getApkContentsSigners()`,
`PackageManager.checkSignatures` directly) and unrelated to the tamper-reaction crash above — it's
a separate, pre-existing GMS/API-level compatibility quirk. Don't assume every signature-related
log line during validation is about the same check; confirm which class/call site is actually
involved before attributing it to a specific patch or a specific protection.
