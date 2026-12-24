---
name: Morphe Patch Builder
description: Use when creating or changing Morphe patches in this repository: Fingerprints.kt, patch files, compatibility constants, extension hooks, or verifying with ./gradlew buildAndroid.
---

# Morphe Patch Builder

Build patches against **Morphe Patcher 2.9.0** (`gradle/libs.versions.toml`) with
the **`software.morphe.patches` Gradle plugin 2.3.1** (`settings.gradle.kts`).

Project facts:

- Group: detect it from `patches/build.gradle.kts`; never assume `app.template`.
- Patch packages: use the existing package path under
  `patches/src/main/kotlin/` plus `<app>.<category>`; never assume a prefix.
- Extension package: detect it under `extensions/extension/src/main/java/`.
- Minimum Android API: 26.
- Patches file output: `patches/build/libs/patches-*.mpp`.

Detect the namespace before writing code:

```bash
find patches/src/main/kotlin -maxdepth 4 -type d
find extensions/extension/src/main/java -maxdepth 4 -type d
```

Use the directories that actually exist. A stale `app.template` path produces
code in the wrong package and breaks indexing.

Throughout this skill, `<root-package>` is the detected root package with dots
(for example `com.example`) and `<group-path>` is the same package with slashes
(for example `com/example`). Read them from the tree; never hardcode them.

Before writing or changing patch code you MUST read the docs for the task. Do
not code from memory. If a required doc is missing or contradicts another, stop
and report it. Never fall back to a deprecated ReVanced API.

- Core architecture: `docs/1_patcher_intro.md`, `docs/2_patches_intro.md`.
- Gradle setup, naming and layout: `docs/2_1_setup.md`,
  `docs/3_structure_and_conventions.md`.
- Patch structure and naming: `docs/2_2_patch_anatomy.md` and
  `docs/3_structure_and_conventions.md`.
- Fingerprints (opcode, string, method, field): `docs/2_2_1_fingerprinting.md`.
- APIs and resource/manifest edits: `docs/4_apis.md`.
- Version changes and deprecated APIs: `docs/5_patcher_changes.md`.

Legacy names such as `bytecodePatch`, `resourcePatch` and `rawResourcePatch` are
documented in `docs/5_patcher_changes.md`; new code uses `patch { }`. `hexPatch`
is not part of the 2.9.0 unified API index. Check `docs/4_apis.md` and
`docs/5_patcher_changes.md` before using it; never assume it exists.

## Documentation index

| File | Open when you need |
|---|---|
| `docs/README.md` | Documentation index and reading order |
| `docs/1_patcher_intro.md` | How Morphe Patcher works |
| `docs/2_patches_intro.md` | Patch fundamentals |
| `docs/2_1_setup.md` | Toolchain and development setup |
| `docs/2_2_patch_anatomy.md` | Patch structure, options, extensions, compatibility |
| `docs/2_2_1_fingerprinting.md` | Fingerprints, filters, opcodes, strings, method matching |
| `docs/3_structure_and_conventions.md` | File layout, naming and conventions |
| `docs/4_apis.md` | Bytecode/resource APIs, registers, `resourceXml`, ARSCLib-backed edits |
| `docs/5_patcher_changes.md` | Version changes and deprecated APIs |
| `docs/morphe-development/README.md` | Morphe development docs index |
| `docs/morphe-development/0_prerequisites.md` | Development requirements |
| `docs/morphe-development/1_setup.md` | Desktop/CLI setup and terminal patching |
| `docs/morphe-development/2_signing.md` | Signing patches and keys |
| `docs/morphe-resources/questions.md` | Moved FAQ pointer |
| `docs/morphe-resources/troubleshooting.md` | Moved troubleshooting pointer |
| `docs/morphe-resources/troubleshooting_questions.md` | Troubleshooting and FAQ |

Use `_reference/morphe-patches` for real examples, but adapt them to this repo's
package, compatibility constants and style.

## Morphe shared libraries

Prefer the official MorpheApp libraries over re-implementing common work.
`MorpheApp/morphe-patches-library` publishes two Maven Central artifacts with
one shared version:

- `io.github.morpheapp:morphe-patches-library` - patch utilities such as
  `sharedExtensionPatch`, `resourceMappingPatch` and the instruction helpers in
  `app.morphe.util`.
- `io.github.morpheapp:morphe-extensions-library` - Android extension code such
  as `Logger`, `Utils`, `ResourceUtils` and the settings classes in
  `app.morphe.extension.shared`.

Add them through the version catalog:

```toml
[versions]
morphe-patches-library = "<latest>"

[libraries]
morphe-patches-library = { module = "io.github.morpheapp:morphe-patches-library", version.ref = "morphe-patches-library" }
morphe-extensions-library = { module = "io.github.morpheapp:morphe-extensions-library", version.ref = "morphe-patches-library" }
```

```kt
// patches/build.gradle.kts
dependencies {
    implementation(libs.morphe.patches.library)
}
```

Use `sharedExtensionPatch` for the app context and shared extension:

```kt
val sharedExtensionPatch = sharedExtensionPatch(
    "extension", // Also adds extensions/extension.mpe.
    activityOnCreateExtensionHook("/MainActivity;"),
)
```

Other patches that call extension code use `dependsOn(sharedExtensionPatch)`.
Extension modules use the extensions library with `compileOnly`, except the
shared extension that bundles it. Check `docs/4_apis.md` and the library README
before using an API; do not copy a stale version from another patch.

For local library development, add a Gradle composite build in
`settings.gradle.kts` that substitutes `:patch-library` and
`:extension-library`. Keep it conditional on the checkout existing.

## Resource and manifest edits (ARSCLib)

Morphe uses [ARSCLib](https://github.com/MorpheApp/ARSCLib) to read and write
compiled Android resources and `resources.arsc`. Docs: `docs/4_apis.md`.

- Prefer `resourceXml(path)` over `document(path)`. It edits compiled XML and
  the resource table directly and is much faster.
- Read and write the manifest with the same API:
  `resourceXml("AndroidManifest.xml").use { ... }`.
- Edit one value resource without decoding the whole file:
  `resourceXml("res/values/strings.xml").use { it.resource("app_name").text = "..." }`.
- Add or replace a file without decoding it:
  `resourceFile("res/values-de/strings.xml", false).writeText(...)`.
- Delete entries with `deleteResource(path)`. The manifest and
  `resources.arsc` cannot be deleted.
- Discover entries with `listApkEntries(prefix)` or
  `listDecodableFiles(glob)` before walking directories.
- Call `decode(glob)` before listing or walking a directory. Resources decode on
  demand.
- Always close XML documents (`use`), keep the diff minimal, and never edit
  binary `resources.arsc` by hand.

## Multi-runtime apps

Identify the runtime before choosing a patch technique. Read
`.ai/steering/07-multi-runtime-patching.md` for the full playbook.

| Signal | Runtime | Approach |
|---|---|---|
| `libapp.so`, `libflutter.so`, `flutter_assets` | Flutter / Dart AOT | blutter map, byte-asserted `libapp.so` edits |
| `assets/index.android.bundle`, `libhermes.so` | React Native / Hermes | hermes-dec, length-preserving bundle edits, recompute SHA-1 |
| `libunity.so`, `libil2cpp.so`, `assets/bin/Data` | Unity | gate the Java/mediation layer first; IL2CPP offsets are build-pinned |
| `libmono.so` | Unity Mono | managed DLL inspection plus smali |
| embedded `#version 300 es` strings | Native / GLSL | equal-length shader or branch edit in the `.so` |
| `classes*.dex` only | Java/Kotlin | smali fingerprints |

Flutter rules:

- Confirm a blutter `addr` is the `libapp.so` file offset by checking the
  AArch64 prologue once per snapshot.
- `tbz wN, #bit, target` -> `b target` forces a skip; `b.ge target` -> `b target`
  forces the taken path. Recompute the branch offset.
- Swap Dart object-pool `true`/`false` slots only after byte-asserting the load.
- Equal-length host string rewrites only. A different length moves every later
  offset.
- Pin the app version, Dart version and snapshot hash. Fail loudly and tell the
  next person to re-run blutter.
- Never `nop` a conditional without reading its fall-through target.

PairIP, Hermes, Unity, native and GLSL details are in the steering guide.

## Options, SDK hooks and manifest surgery

Read `.ai/steering/08-advanced-patch-patterns.md`.

- Options: `booleanOption`, `stringOption` and `intOption` take `title`,
  `default`, `key`, `description` and optional `values`. Validate input and warn
  on bad values. Use `listOption` only when the patcher version documents it.
- SDK init: match all overloads, stub only `void` methods with a body, count the
  edits, warn on zero.
- Warn for optional misses. Throw `PatchException` when continuing would produce
  a broken or misleading APK.
- Manifest: `resourceXml("AndroidManifest.xml").use { ... }`; remove
  permissions/activities/providers by exact name or deliberate suffix; iterate
  backwards when removing; log the count.
- Universal overlay: patch-time discovery + extension runtime; inject
  `Application.onCreate`, or an Activity fallback after `invoke-super`; isolate
  module failures.
- GMS/MicroG: use existing helpers, make package/Activity configurable, and do
  not fake signatures the server verifies.

Related guides: `.ai/steering/09-app-patching-recipes.md` (signature, MicroG,
settings, AMOLED), `.ai/steering/10-automated-smoke-testing.md` (Gradle smoke
tests), `.ai/steering/11-modern-app-declutter.md` (AI/onboarding/ad-break
declutter), `.ai/steering/12-regional-and-split-apps.md` (regional and split
bundles).

## Project structure

```text
patches/src/main/kotlin/<group-path>/patches/
  <app>/<category>/
    Fingerprints.kt
    <Behavior>Patch.kt
  shared/
    Constants.kt
extensions/extension/src/main/java/<group-path>/extension/
  <Feature>Patch.java
```

- One feature per patch file. Name it after the behavior, such as
  `HideAdsPatch.kt`. Do not create a generic `Patch.kt`.
- Keep fingerprints of a feature in its `Fingerprints.kt`.
- Keep app compatibility in `shared/Constants.kt`.
- Put complex Java logic in the extension module, not in smali.

## Workflow

### 1. Establish the target

Use the `apk-reverse-engineer` skill first. You need the app package, exact
version, target smali descriptor, matched instructions and candidate
fingerprint evidence.

### 2. Declare compatibility

In `shared/Constants.kt`:

```kt
val COMPATIBILITY_MY_APP = Compatibility(
    name = "My App",                       // Launcher name.
    packageName = "com.example.app",
    apkFileType = ApkFileType.APK,          // Must match APKMirror/UpToDown.
    appIconColor = 0xFF0045,                // App icon background/primary color.
    targets = listOf(
        AppTarget(version = "1.2.3", minSdk = 26), // Version used while developing.
        AppTarget(version = null, minSdk = 26, isExperimental = true),
    ),
)
```

- Always include the exact version you developed against.
- Always set `minSdk` on every `AppTarget` from the APK's `minSdkVersion`, for
  example `AppTarget(version = "1.2.3", minSdk = 26)`. Never leave it `null` or
  omitted; `--validate` reports it as an error.
- `version = null` means latest and future versions.
- Add `versionCodes = mapOf(SupportedAbi.ARM64_V8A to 123)` only when several
  releases share a version name but only one works.
- Add `minSdk` only when the APK or patch needs more than the default.
- Declare one `Compatibility` per form factor if a package ships phone and TV
  or Wear builds.

Strict compatibility rules:

- Never omit `compatibleWith(...)` for an app-specific patch. An omitted
  declaration makes the patch universal (`compatiblePackages = null`), and
  indexers such as `morphe-patches.software` will not create an app card.
- Always declare the exact package name and at least one exact target version
  string. `Compatibility(packageName = "...", targets = listOf(AppTarget("...")))`
  is the 2.9.0 form; the generated `patches-list.json` `compatiblePackages`
  entry must contain the same package and versions.
- If the project uses a `CompatiblePackage("<package>", setOf("<version>"))`
  list form, declare both values there as well. Confirm the exact API in
  `docs/4_apis.md`; never mix forms or invent one.
- Verify the package against the APK manifest. Also look up the Google Play
  listing ID; it can differ from the manifest package. Declare the package the
  APK uses and record the Play ID for indexer metadata.
- No empty version strings, `"latest"`, ranges, or wildcards in a declared
  target version.

### 3. Create `Fingerprints.kt`

```kt
package <root-package>.patches.myapp.mycategory

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

object ShowAdsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        string("showBannerAds"),
        methodCall(definingClass = "Ljava/lang/String;", name = "equals"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
```

Fingerprint rules from the docs:

- Names end with `Fingerprint`, such as `ShowAdsFingerprint`. Use a `Legacy`
  suffix for an older app version's variant and choose it with a version check.
- Never use obfuscated class or method names. They change between releases.
- `definingClass`, `returnType`, `parameters`, `superclass` and `interfaces`
  follow `StringComparisonType` rules. An obfuscated object type is `"L"`, a
  package prefix is `"Lcom/some/app/"`, and a full class ends with `;`.
- Use `definingClass = "this"` in `methodCall` and `fieldAccess` when the
  instruction refers to the fingerprinted method's own class.
- Use `accessFlags` only when every flag is stable. Prefer `isStatic = true` or
  `isStatic = false` when only staticness matters. Never declare both.
- Match constructors with `name = "<init>"` and static initializers with
  `name = "<clinit>"`.
- Prefer `filters = listOf(string("..."))` over `strings = listOf("...")` when
  order matters. `strings` matches in any order and raw strings are exact.
- Available filters include `opcode`, `string`, `methodCall`, `fieldAccess`,
  `literal`, `resourceLiteral`, `newInstance`, `checkCast`, `instanceOf` and
  `anyInstruction`.
- Locations include `MatchAfterAnywhere` (default), `MatchAfterImmediately`,
  `MatchAfterWithin(n)`, `MatchFirst`, `MatchAfterLast` and the
  `MatchBefore*` variants.
- Use `classFingerprint = OtherFingerprint` to scope matching to a class found
  by another fingerprint.
- Use a lambda to reference another fingerprint's match, such as
  `methodCall(reference = { OtherFingerprint.originalMethod })`.
- Avoid `custom` conditions unless the built-in filters cannot express the
  target. They are checked for every otherwise matching method and are slower.

### 4. Create the patch file

```kt
package <root-package>.patches.myapp.mycategory

import app.morphe.patcher.patch.patch
import <root-package>.patches.shared.Constants.COMPATIBILITY_MY_APP

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Hides ads in the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MY_APP)

    dependsOn(internalPatch)

    extendWith("extensions/extension.mpe")

    execute {
        ShowAdsFingerprint.method.returnEarly(false)
    }
}
```

Patch rules:

- Name the patch after what it does, such as `Hide ads`.
- Write the description in third person, present tense, and end with a period.
  Omit it only when the name already says everything.
- Use `compatibleWith(...)` for every app the patch supports. It is mandatory
  for app-specific patches, never optional. A patch without it has
  `compatiblePackages = null` and will not appear under an app on
  `morphe-patches.software`.
- Declare the exact package and exact target versions. Do not use an empty
  target list when the patch only works on one version.
- Use `dependsOn(...)` for shared setup and `finalize { ... }` for cleanup that
  must run in reverse execution order.
- Use `default = true` only for patches users normally want.
- Declare options with `stringOption`, `option<T>`, and similar APIs. Keep them
  only when a user really needs a choice.
- Prefer `returnEarly(value)` when original code must not run. Prefer
  `returnLate(value)` when side effects must still happen.

### 5. Add bytecode hooks

Read the fingerprint match first:

```kt
execute {
    ShowAdsFingerprint.let { fingerprint ->
        val match = fingerprint.instructionMatches[1]
        val method = fingerprint.method
        val index = match.index
        val register = match.getInstruction<OneRegisterInstruction>().registerA

        method.addInstructions(
            index + 1,
            """
                const/4 t0, 0x0
                invoke-static { t0 }, L<group-path>/extension/AdsPatch;->shouldShowAds(Z)Z
                move-result t0
            """,
        )
    }
}
```

Hook rules:

- `instructionMatches[i]` belongs to the filter at position `i`.
  It exposes `index`, `instruction`, `getInstruction<T>()`, `methodReference`,
  `fieldReference`, `getMethodCalled()` and `getFieldAccessed()`.
- Make multiple changes from the last match index to the first. Adding or
  removing instructions invalidates later indexes.
- If a shared fingerprint was modified by another patch, call `clearMatch()`
  before reading its indexes again.
- Prefer `originalClassDef` and `originalMethod` for read-only access. Use
  `classDef` and `method` only when modifying.
- `addInstructions()` and `replaceInstructions()` accept temporary registers
  `t0`, `t1`, ... They are replaced with free registers and never collide with
  the original code. `addInstruction()` and `replaceInstruction()` do not
  accept temporary registers.
- Use `ExternalLabel("name", target)` when added smali jumps to existing code.
- Use `addInstructionsAtControlFlowLabel(index, smali)` when the new code must
  run when an existing branch targets that index. Plain `addInstructions()`
  places the code after the label, so the branch skips it.
- Use `addMethod()` to add a complete smali method and `addPatchInterface()` to
  implement an extension interface in an obfuscated app class.
- Use `registersUsed` for invoke instructions that may be compiled in 4-bit or
  range form.
- Prefer temporary registers over `findFreeRegister` and
  `getFreeRegisterProvider`. Use `cloneParameters()` or `addFreeRegisters(Int)`
  only when the method has no free registers left.
- For resources, prefer `resourceXml(path)` over `document(path)`.
  Call `decode(...)` before listing or walking a resource directory.
- Add `validate`-guarded checks for development-only assertions.

### 6. Extension code

Put Java helpers in `extensions/extension/src/main/java/<group-path>/extension/`
and reference them from a patch with `extendWith("extensions/extension.mpe")`.

```java
package <root-package>.extension;

public class AdsPatch {
    public static boolean shouldShowAds(boolean original) {
        return false;
    }
}
```

- Extension code is merged into the patched app before the patch runs.
- Call it from smali with the full descriptor:
  `L<group-path>/extension/AdsPatch;->shouldShowAds(Z)Z`.
- Keep the patch small. Move branching, state and multi-class logic here.
- Do not use extension code for a constant that `returnEarly()` already handles.

### 7. Verify

```bash
./gradlew buildAndroid
./gradlew check
```

- `buildAndroid` also runs `checkAndroidApi`, which rejects JDK APIs that do
  not exist on Android API 26.
- Output: `patches/build/libs/patches-*.mpp`.
- Apply the MPP with Morphe Desktop to a real target APK.
- Use `--validate` with the Morphe Desktop CLI for extra checks. It requires
  every fingerprint to match one method, checks `minSdk`, and logs slow work.
- If a fingerprint does not match, re-check the target report. Do not weaken
  the fingerprint with obfuscated names.
- If the build fails, read the compiler error, fix the source and rerun. Limit:
  3 attempts. Never disable AnimalSniffer or weaken a fingerprint to pass.
- If `checkAndroidApi` fails, replace the unavailable API or move the logic into
  the extension. Do not disable AnimalSniffer.

Patch metadata gate (required before commit):

```bash
./gradlew generatePatchesList
```

Then inspect `patches-list.json` and confirm for every patch:

- `name` is non-empty and unique across the file.
- `description` is non-empty and ends with a period.
- `compatiblePackages` is a non-empty list with the exact package name and at
  least one exact version string.
- No version is empty, `"latest"`, a range or otherwise malformed compared with
  the APK's `versionName`.
- The package matches the APK manifest package. The Google Play ID is recorded
  in recon even when it differs.

A patch that fails this gate is not done, even when it compiles.

## Morphe Patcher 2.9.0 field notes

These are the 2.9.0 behaviors that change how patch code is written. Re-check
`docs/5_patcher_changes.md` before using an older example.

- **Unified patch API.** Use `patch { }` from `app.morphe.patcher.patch`.
  `bytecodePatch`, `resourcePatch` and `rawResourcePatch` are legacy. New code
  must not use them.
- **Global functions.** `classDefBy`, `mutableClassDefBy`, `resourceFile`,
  `document`, `decode`, `validate` and friends are called directly while an APK
  is being patched. Do not thread a `BytecodePatchContext` or
  `ResourcePatchContext` through new helpers.
- **Temporary registers.** `addInstructions()` and `replaceInstructions()`
  accept `t0`, `t1`, ... The patcher chooses free registers and can add
  registers without moving fingerprint indexes. Prefer this over manual
  `findFreeRegister` work.
- **Any register in any instruction.** The patcher converts `const/4` to
  `const/16`, a call to a range call, or copies to a free register when needed.
  Do not hand-write those workarounds.
- **External labels.** `addInstructions(index, smali, ExternalLabel(...))` is
  the 2.9.0 form. `addInstructionsWithLabels()` is deprecated.
- **`addMethod()` and `addPatchInterface()`.** Use them instead of constructing
  `ImmutableMethod`, calling `toMutable()` and adding it by hand.
- **`matchAllMethodIndicesForEach()` and `replaceStrings()`.** Use them for
  every matching instruction or a bulk string replacement instead of a manual
  class walk.
- **`resourceXml()`.** Prefer it over `document()` for compiled XML. It edits
  the resource table directly and is much faster.
- **`validate`.** It is true under `--validate`. Use it for development-only
  assertions, including resource existence and `minSdk` checks. Do not make
  normal patching depend on it.

## Resilient fingerprint checklist

- [ ] Anchored on behavior: unique strings, stable library calls, field types,
      interfaces or resource ids.
- [ ] No obfuscated class or method names.
- [ ] Return type and parameter list match the target descriptor.
- [ ] `isStatic` used instead of exact `accessFlags` when only staticness matters.
- [ ] Filters in instruction order, with `MatchAfterImmediately()` or
      `MatchAfterWithin(n)` only where the distance is real.
      `MatchBefore*` used when the unique anchor comes later.
- [ ] `classFingerprint` used when a second fingerprint should stay in one class.
- [ ] Lambda references used when a filter depends on another fingerprint.
- [ ] `matchSingle()` used while developing when uniqueness matters.
- [ ] A `LegacyFingerprint` exists for older supported app versions when needed.
- [ ] The fingerprint still matches after the app version changes, or the
      compatibility target was narrowed.

## Build failure matrix

| Error | Likely cause | Fix |
|---|---|---|
| Fingerprint does not match | Wrong descriptor, filter order, split DEX, app version | Re-check smali evidence; try `matchOrNull()`; verify against the exact APK |
| More than one method matched | Fingerprint too loose | Add a stable filter or use `matchSingle()` to surface it |
| `checkAndroidApi` failure | JDK API missing on Android 26 | Replace API or move logic to the extension |
| Unresolved reference `patch` | Wrong import or old API | Import `app.morphe.patcher.patch.patch` |
| Unresolved reference `returnEarly` | Missing util import | Import `app.morphe.patcher.util.returnEarly` |
| Register error in injected smali | Manual register, wrong index | Use `t0`, `t1`, ... and re-read indexes |
| Index points at the wrong instruction | Method changed after an earlier hook | Hook from last index to first, or `clearMatch()` |
| Extension class not found | Extension not merged or wrong descriptor | Check `extendWith(...)` and the full `L...;` descriptor |
| Build passes, app crashes | Hook clobbers state or returns from a method with side effects | Inspect logcat; try `returnLate` or a narrower hook |

## Do not

- Do not edit generated files: `patches-list.json`, `patches-bundle.json`,
  `PATCHES.md`, `CHANGELOG.md`, the generated README block, or
  `gradle.properties` version.
- Do not create releases by hand. `release.yml` and `.releaserc` handle them.
- Do not force-push semantic-release commits.
- Do not add a dependency for something the standard library or Morphe Patcher
  already provides.
- Do not add abstractions, options or wrappers nobody asked for.
- Do not write whole methods in a patch when an extension is the documented place.
- Do not overload a fingerprint with information likely to change.
- Do not commit `morphe-signing.key`, tokens, APKs, `workspace/` or `_reference/`.

## Definition of done

- [ ] Target evidence exists and the fingerprint matches the intended method.
- [ ] Compatibility constant has the exact tested version.
- [ ] `compatiblePackages` is non-empty and matches the APK package.
- [ ] `patches-list.json` has unique names, non-empty descriptions and no
      malformed version strings.
- [ ] `Fingerprints.kt` and the behavior-named patch file are focused.
- [ ] Hooks use match indexes, temporary registers and the documented APIs.
- [ ] Extension code used for anything beyond a simple constant override.
- [ ] `./gradlew buildAndroid` passes.
- [ ] `./gradlew check` passes.
- [ ] The MPP was applied to the target app.
- [ ] No generated file was edited.
- [ ] Commit messages are semantic (`feat:`, `fix:`, `chore:`).
