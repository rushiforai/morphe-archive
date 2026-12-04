# RASP bypass foundations — survey of prior art

Collected 2026-12-02 from 10 public Morphe/ReVanced-style patch repos and two standalone tools,
to identify reusable patterns before writing our own patches. All source repos are GPL-3.0 (or
compatible); this repo is GPL-3.0 too, so porting actual code from them is fine, but **keep an
attribution note in any file whose logic is adapted from one of these**, per the license.

Sources surveyed:

| Repo | Scope |
|---|---|
| [jkennethcarino/adobo](https://github.com/jkennethcarino/adobo) | Gboard/Reddit/9GAG/IMDb; signature + Firebase cert spoofing, screenshot detection |
| [L-JINBIN/ApkSignatureKillerEx](https://github.com/L-JINBIN/ApkSignatureKillerEx) | Standalone Xposed-style signature spoofer (not Morphe) |
| [VipinVIP/railone-patches](https://github.com/VipinVIP/railone-patches) | RailOne (Indian Railways); native anti-tamper, signature, ADB, screenshot |
| [hoodles/morphe-patches](https://codeberg.org/hoodles/morphe-patches) | ~45 apps; anti-tamper, signature spoof, Pairip native unpacker |
| [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches) | 210 apps; the broadest commercial-protector toolkit (Pairip, LIAPP, Jiagu, Ijiami, SecShell, Dart/Dotnet AOT) |
| [xob0t/morphe-patches](https://github.com/xob0t/morphe-patches) | Wildberries/Avito/T-Bank/Ozon; tightest engineering, self-validating patches |
| [ak-a-ra/kplus-root-bypass](https://github.com/ak-a-ra/kplus-root-bypass) | K PLUS (Thai bank); V-Key VGuard verdict short-circuit |
| [Nai64/Nai64ExtraPatches](https://github.com/Nai64/Nai64ExtraPatches) | Mostly ad-blocking; strong generic `fold*` helper library |
| [Basil-AS/ru-apps-patches](https://github.com/Basil-AS/ru-apps-patches) | Avito/T-Bank/Ozon/Sber/RuStore etc.; richest single collection, explicitly ports from xob0t |

## The dominant idiom: fold `invoke` + `move-result` into a constant

Across nearly every repo, the standard way to defeat a check is **not** to delete code or rewrite
control flow. It's to find the `invoke-*` call to the check, replace it with `nop`, and replace
the following `move-result[-object|-wide]` with a `const` of the value you want the caller to see:

```
invoke-static {}, Lcom/foo/RootBeer;->isRooted()Z   →  nop
move-result v0                                       →  const/4 v0, 0x0
```

This is safer than deleting instructions (no offset/branch-target shift) and safer than touching
the check's internals (works even when the check is in an unpatchable native `.so`). Two ways to
find the call:

1. **Pinned fingerprint** (`app.morphe.patcher.Fingerprint` + `filters`): when you want exactly
   one known method/call site, matched by its surrounding instruction shape. Low false-positive
   risk, brittle to app updates. Use for anti-tamper `<clinit>`s and other precise single targets
   (see railone's `bypassSignatureVerificationPatch`, T-Bank's tamper-flag provider in xob0t and
   ru-apps-patches).
2. **Whole-dex manual scan**: `classDefForEach { classDef -> ... }` over every method's
   instructions, matching by `(definingClass, name, parameters, returnType)` via the reference
   decoders below, for "patch *every* call site to this API, wherever it occurs" (RootBeer,
   `Settings.Global.getInt`, `Debug.isDebuggerConnected`, `Build.*` field reads). This is what
   `foldBooleanReturns`/`foldSettingsGetterConst`/etc. in Nai64ExtraPatches generalize into a
   reusable family, one function per return-type/argument shape.

Prefilter cheaply (read-only pass over immutable instructions) before touching anything, so you
never pay the cost of making a class mutable unless it actually contains the target.

## "Neutralize the chokepoint, not the sensor"

For native (JNI/`.so`) or third-party-SDK detection that can't be patched directly, every repo
converges on the same move: find the single Java-level **verdict** method/field everything funnels
through, and override *that*, regardless of how the native layer actually computed it:

- kplus: `VGuard.getSecurityStatus()` → force-return `SAFE`.
- ru-apps-patches: `RootBeerNative.checkForRoot()` (native, no body) → nop every call site + fold result to 0.
- xob0t / ru-apps-patches T-Bank: `Executor.exec(long):String` / `execN(boolean):void` (JNI dispatch)
  → nop the invokes, fold string results to `""`; **also** nop the `System.loadLibrary(...)` call for
  the native RASP lib itself, so no un-stubbed native call can crash once the lib never loads.
- Both: a `<clinit>` writing a "tamper flag" (`clonnedApp_flag`/`repackagedApk_flag`) → nop the
  instructions that construct it with a real value.
- adobo/Nai64/ru-apps-patches: freeRASP/Talsec SDK → nop its single `start(Context, Config)V` entry
  point (found via its distinctive log string), disabling every check the SDK runs internally
  from one patch instead of fighting root/debugger/emulator/hook checks individually.

## Signature verification: two strategies

- **Disable the check** (`returnEarly(true)` or nop the comparison) — simplest, used when the app
  only gates a feature on "is my signature what I expect."
- **Spoof a plausible value** — when disabling isn't enough (the app sends the signature
  somewhere, or re-derives it elsewhere): read the APK's *real* signing cert at build time
  (`packageMetadata.stockSigningCertificate()` / parsing `META-INF/*.RSA`), base64-encode it, and
  make the check's getter return that instead of faking a boolean. hxreborn's `SpoofSignature.kt`
  goes further and **fails the build** if the source APK was re-signed/cracked, so a bad cert never
  gets baked into a release.
- adobo's `pms` patch extends this to a **bundled extension class**: ship a precompiled
  `Application` subclass (`extensions/.../pms.mpe`, `extendWith(...)`) that installs a
  `PackageInfo.CREATOR` hook at process-attach, then walks every `ClassDef` and force-reparents
  any other `Application` subclass onto it. Worth the extra complexity only when the fix needs to
  run *before* the target app's own `onCreate`, or needs to touch system-cache internals
  (`sPackageInfoCache`, `Parcel.mCreators`) that bytecode editing alone can't reach.
- `ApkSignatureKillerEx`'s two techniques (CREATOR-field swap, PLT/GOT `open()`-redirect for
  native re-reads of the APK) are a Xposed-style system hook, not a bytecode patch — not portable
  to Morphe directly. The goal they achieve is better reached in our model via the getter-spoof or
  loadLibrary-disable patterns above.

## Detection categories and how each is bypassed

| Category | Typical signal | Bypass |
|---|---|---|
| Root (RootBeer / custom) | su binary paths, test-keys, root-app packages, a native `checkForRoot` | fold/override the aggregate verdict method |
| Developer options / ADB | `Settings.{Global,Secure,System}.getInt/getString` on `adb_enabled`, `development_settings_enabled`, `adb_wifi_enabled`, `usb_mass_storage_enabled` | resolve the key string via backward register scan, fold matching calls to 0/`""` |
| Debugger | `Debug.isDebuggerConnected()`, `waitingForDebugger()` | fold to `false` |
| Emulator | QEMU/Genymotion/Nox/BlueStacks markers, `Build.*` fields, `ro.kernel.qemu`, emulator-launcher package queries | spoof `Build.*` to a real device, fold property/file/package checks to "not found", gated behind a cheap "does this method look like a detector" context check (≥3 Build reads, or a marker string present) to avoid over-patching |
| Accessibility service ("non-root malware" false positive) | `AccessibilityManager.getEnabledAccessibilityServiceList()` | swap the call for `Collections.emptyList()` (keep it non-null) |
| Install source / anti-sideload | `PackageManager.getInstallerPackageName`, `InstallSourceInfo.get*PackageName` | fold the result to `"com.android.vending"` |
| VPN | `NetworkCapabilities.hasTransport(TRANSPORT_VPN)`, VPN interface/proxy introspection | fold to false, blank interface/proxy getters when VPN context detected |
| Screenshot / `FLAG_SECURE` | `Window.setFlags(FLAG_SECURE, ...)`, a `ContentObserver` on `MediaStore.Images.Media` | rewrite the call to the matching `clearFlags`, or skip the observer registration entirely |
| Commercial protectors (Pairip, LIAPP, Jiagu, Ijiami, SecShell, freeRASP/Talsec) | vendor-specific license-check entry points, sometimes virtualized bytecode or packed native payloads | for a simple license-gate: fold the one entry point (`InitializeLicenseCheck`); for actual code protection (Pairip virtualization, Jiagu/Ijiami/SecShell packers): a dedicated unpacker, out of scope until/unless a target app needs it |

## Reusable code adopted into this repo

- `patches/src/main/kotlin/app/shared/InstructionHelpers.kt` — the `methodReferenceOrNull` /
  `fieldReferenceOrNull` / `stringReferenceOrNull` trio (near-identical across xob0t,
  ru-apps-patches, hxreborn — the de facto standard), plus `registersUsed()`, `writesRegister()`
  and `constantStringForRegisterBefore()` for backward dataflow scans. These depend only on
  stable `com.android.tools.smali.dexlib2` types, so they're safe to adopt as-is regardless of
  which morphe-patcher version we're pinned to.

Deliberately **not** ported yet: the `fold*` family (`foldBooleanGetterConst`, etc.) and the
detection-context heuristics (`hasEmulatorDetectionContext`, etc.). Both are real workhorses, but
their exact shape depends on morphe-patcher's `BytecodePatchContext` API (`classDefForEach`,
`mutableClassDefBy`, `findMutableMethodOf`), which varies between forks (`app.morphe.util.returnEarly`
vs `app.morphe.patcher.util.returnEarly`) and wasn't verified against our pinned `morphe-patcher
2.7.0` (jar not yet resolved locally). Port the `fold*` helpers once we pick a first real target
app and can compile against the actual API — see `patches/src/main/kotlin/app/template/patches/example/`
for the confirmed-working `Fingerprint`/`patch{}` shapes in this version.

## Conventions worth following from day one

1. **Fingerprint co-location**: `Fingerprints.kt` next to `<Feature>Patch.kt`, never inline —
   named fingerprints put their name in the exception when a match fails.
2. **`Compatibility`/`AppTarget` per app** (see `patches/src/main/kotlin/app/template/patches/shared/Constants.kt`):
   the framework silently force-disables any patch with no package-scoped `Compatibility`, so a
   universal bypass still needs explicit per-app `Compatibility` entries to ship enabled by default.
3. **Self-validate, don't silently no-op**: T-Bank's `BypassAntiTamperPatch` (xob0t, ported into
   ru-apps-patches) counts every expected target category and throws `PatchException` naming
   exactly which ones weren't found — a silently-skipped bypass is worse than a build failure,
   since the app update that broke the fingerprint is exactly when you most need to know.
4. **Recon provenance**: document how a target was found (dexdump/grep across all dex shards,
   confirmed vs. assumed packages) in a comment block or a sibling `FINDINGS.md`/`research/` note
   (kplus's `FINDINGS.md`, ru-apps-patches' `research/targets.md` are good templates) — this repo
   already has a `research/` directory for exactly that.
