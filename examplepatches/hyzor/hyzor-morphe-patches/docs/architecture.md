# How Morphe patching works

How Morphe patches work in this bundle. The workflow and mandatory rules stay in
[AGENTS.md](../AGENTS.md); this page is the reference for patch structure, fingerprints,
extensions, resources, settings and signing effects.

### The pipeline

```text
stock APK/APKM/XAPK ──► Morphe + patches-<version>.mpp ──► patched APK (re-signed)
                              │
                              ├─ bytecode patches  : match a method, rewrite its smali
                              ├─ resource patches  : edit decoded XML / manifest / files
                              └─ extensions        : merge extra DEX classes into the app
```

Morphe Patcher (built on smali/dexlib2 for bytecode and ARSCLib for resources) receives the
APK and a set of patches. Each patch's `execute {}` block mutates the patch context: mutable
class definitions, decoded resources, or raw files. The patcher then hands back the modified
dex and resource components, which Morphe repackages and signs. The patched app is therefore
a new APK with a new certificate — that is why apps must be uninstalled first, and why
integrity checks inside an app start to fail.

### Patch types and lifecycle

Every patch is declared with `patch { }`, which can edit DEX and decoded resources in the same
patch. Each context is decoded the first time the patch needs it. The older `bytecodePatch`,
`resourcePatch` and `rawResourcePatch` builders are deprecated and no longer used here.

Each patch declares:

- `compatibleWith(...)` — the `Compatibility` from `shared/Constants.kt`. Patches without it
  are treated as universal, so always declare it for a user-facing patch.
- `dependsOn(...)` — dependencies run first, and a failing dependency skips the dependent
  patch.
- `extendWith("extensions/chesscom.mpe")` — merges the extension DEX before `execute` runs.
- `execute { }` — the work. `finalize { }` runs after all dependents (used by the chess.com
  clone patch to rename the package once every other patch has finished).
- `name`, `description`, `default` — what Morphe shows users. Patches with `name = null` are
  internal helpers and never appear in the patch list or the README.

Options (`stringOption`, and the other `option` builders) are shown in Morphe's UI and are
available in `execute`. Duolingo's *Type* option (Super / MAX) is the example here.

### Fingerprints

A `Fingerprint` is a declarative matcher: class, method name, return type, parameters,
strings, referenced methods/fields, and instruction filters with positions. The patch then
uses `.method` (or `.classDef`, `.matchAll()`) to get the mutable target. This is what makes
patches survive obfuscation and small app updates.

Rules that matter in this repo:

- Put fingerprints in the feature's `Fingerprints.kt`, named `…Fingerprint`, and document
  why a shape was chosen when it is not obvious.
- Prefer structural anchors (return type, parameter list, string literals, field usage,
  JDK/framework calls, instruction patterns) over obfuscated names. R8 mappings can differ
  between APKs with the same `versionName` and `versionCode` (Play Store vs APKMirror, splits,
  rebuilds), so app-owned descriptors like `Loj0/l;c` and `Pref3.j` are not stable even within
  one semantic version. SnoreLab and Duolingo depend on structural matching; name-based
  matching would not survive an update or a different build. Issue
  [#174](https://github.com/hyzor/hyzor-morphe-patches/issues/174) is the example: Nova
  Launcher 9.0.8's `ConsentNotGrantedFingerprint` pinned `Loj0/l;c` and `Pref3.j` and failed on
  another 9.0.8 build; it now anchors on `korea_analytics_consent`, `Enum.ordinal()` and
  `Boolean.booleanValue()`. Passing `--validate` on one APK does not prove another build of the
  same version will match.
- A fingerprint must match **exactly one** method. Duplicate matches only fail when Morphe
  is run with `--validate` (or when you use `matchSingle()`), so a duplicate can otherwise
  patch the wrong method silently. Use `--validate` when testing.
- When a hook is genuinely optional, resolve it with `methodOrNull` and degrade to a no-op
  rather than failing the whole patch (Sleep as Android's cloud-state sentinel hook does this).
  Prefer `.method` for hooks every supported target must have.
- `tools/verify_fingerprints.py` checks the class/method anchors without Gradle or Morphe.
  It is a fast pre-check, not a replacement for building and applying the bundle.

### Memory use while patching

Morphe runs the patcher on the user's device (Morphe/UPM), not just on a build machine. The
UPM log in [issue #174](https://github.com/hyzor/hyzor-morphe-patches/issues/174) reported an
effective memory limit of 1024 MB and previous "killed for low memory" exits; low-memory phones
can kill an excessive patch run outright.

- Read immutable `ClassDef`s (`classDefForEach`, `classDef.methods`) to find targets and call
  `mutableClassDefBy` only for the classes a patch rewrites. Never call `mutableClassDefBy`
  inside `classDefForEach`: that converts every class in the app and recompiles each into a new
  DEX file. On Chess.com (91,400 classes) it needed 4.7 GB and failed at a 1.5 GB heap.
- Do not walk every method's `implementation.instructions` to find a target: each access
  decodes every instruction and reference into an object. On Chess.com 4.10.38 those scans
  allocated ~1.3 GB of sampled memory (30 % of the run). Use the patcher's indexes instead:
  `classDefByStrings` for string literals; a `Fingerprint` with bundled `fieldAccess`,
  `methodCall` or `newInstance` filters for reference shapes; and declare
  `definingClass`/`superclass`/`name`/`parameters`/`returnType` on a custom fingerprint so the
  matcher narrows candidates before calling `custom` (a custom-only fingerprint scans every
  class and method). Use `classDefBy(type)`/`classDefByOrNull(type)` for exact types rather
  than a predicate over `it.type`.
- Prefer a fingerprint's `.method` to app-wide `matchAll()` scans when one unique match is
  expected, and keep the bytecode hook thin — logic belongs in the extension.
- Decode only the resources the patch edits (`document(...)`, `resourceFile(...)`), close
  documents with `.use`, and avoid loading whole files into memory.
- Check the apply log's `Changed N of M classes to mutable`: N should match the hooked
  classes, not a large fraction of the app.

### Extensions

An extension is precompiled code merged into the patched app, so the patch itself only has
to insert a call. Each extension is a Java Android library under `extensions/<app>/`
(`extensions/chesscom/`, `extensions/notesnook/`):

- The Gradle plugin compiles it to DEX (`extensions/<app>.mpe`) and the patches build
  bundles that file into the `.mpp`. `extensions/chesscom/build.gradle.kts` declares only
  `compileOnly` dependencies (Kotlin stdlib, `androidx.annotation`): those classes are
  provided by the target app at runtime and must never be bundled. `extensions/notesnook/`
  needs no dependencies at all — its two classes use only `android.jar`'s `org.json`.
- An internal `patch { extendWith(...) }` dependency (chesscom's `extensionHookPatch`,
  notesnook's `notesnookExtensionPatch`) folds the `.mpe` in once, no matter how many
  feature patches reference it.
- Patches reference extension classes by exact descriptor, via `Extensions.kt` /
  `Constants.kt` (e.g. `Ldev/hyzor/extension/chesscom/Utils;`). If you rename a class or
  method, the smali reference must be updated at the same time.
- `AndroidManifest.xml` in the extension declares the permissions the extension uses so
  lint checks against them; the manifest is merged into the patched app.
- The extension supports API 23 minimum. Keep new code compatible with that.
- Keep the split thin-patch / fat-extension: a patch should be a hook plus a few
  instructions; logic, UI and storage belong in the extension.

The chess.com extension gets its context from a single hook inserted into
`MainApplication.onCreate()` (`extensionHookPatch`), which calls
`Utils.onApplicationCreate()`. That registers activity lifecycle callbacks, so the extension
can follow which screen is open.

### Resources and the manifest

Patch blocks decode resources with ARSCLib on first use. Typical operations in this repo:

```kotlin
document("res/values/strings.xml").use { doc -> /* edit XML */ }
resourceFile("res/drawable/icon.xml").writeText(...)
document("AndroidManifest.xml").use { doc -> /* add an activity, rename the package */ }
```

Files in `patches/src/main/resources/` are bundled into the `.mpp`; a patch reads them from
its own classloader (`javaClass.classLoader.getResourceAsStream(...)`) and writes them into
the app (`resourceFile("res/…")` returns the APK-side file). The chess.com Lichess badge
drawables are copied this way; the settings icon is written from a Kotlin string constant.

### In-app settings

The chess.com bundle has a settings screen inside the app. The pattern:

1. A resource patch adds `MorpheSettingsActivity` to the manifest and its title/icon.
2. A bytecode patch inserts a `HYZOR_PATCHES` entry into the More tab.
3. Each feature has a marker method in `Features`; the feature's patch calls
   `markFeaturePatched(...)`, which makes the marker return `true`.
4. The settings screen lists only features whose marker returns `true`, storing toggles in
   the `morphe_chesscom` SharedPreferences file.

If you add a chess.com feature, add its marker, page and settings plumbing in the extension
at the same time, or the feature will silently have no switch.

### Signing, and what it breaks

Morphe signs the output with the project key documented in
[Morphe CLI and signing](../AGENTS.md#morphe-cli-and-signing). Consequences you will meet:

- A stock app, or a build signed with a different key, must be uninstalled
  (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Only a build signed with the same project key can
  be updated in place with `adb install -r`.
- Letting Morphe generate a key (omitting `--keystore`) is how earlier builds ended up with
  several different `CN=Morphe` keys, one per Morphe data directory.
- Play Integrity and similar attestation fail. Duolingo's *Disable login integrity* patch
  exists because email login is rejected otherwise; it is a dependency of every other
  Duolingo patch.
- Signature checks inside an app fail: Sleep as Android's `isOurSignature` tamper flag is
  cleared by its patch, and the paid `com.urbandroid.sleep.full.key` unlocker can no longer
  match the package signature.
- Push registration can fail. Before FCM issues a token, Firebase Installations sends the
  signing certificate's SHA-1 in `X-Android-Cert`; if the developer restricted the API key to
  their own certificate, a re-signed app is refused and gets no push. This comes from signing,
  not from the tracking patches. `spoofCertificateHeaderPatch` (`shared/signature/`) writes the
  stock certificate's SHA-1 instead. Every app with Firebase Messaging must reach it from each
  public patch, directly or through a shared base patch, so it does not depend on which patches
  are selected. It cannot help where a server also demands Play Integrity.
- Server-side state is never changed. Every patch in this repo is client-side only.

