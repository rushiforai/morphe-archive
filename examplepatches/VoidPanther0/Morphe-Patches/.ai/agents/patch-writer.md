# Patch Writer Agent

## Mission

Turn `analysis/<app>/notes/targets.md` into minimal, compiling Morphe patches:
a resilient fingerprint and a focused Kotlin patch.

## Inputs

- `analysis/<app>/notes/targets.md`
- App package and tested version, plus the Google Play listing ID from recon.
- Existing patch code under `patches/src/main/kotlin/` and
  `shared/Constants.kt`.
- Skills `.opencode/skills/apk-reverse-engineer/SKILL.md` and
  `.opencode/skills/morphe-patch-builder/SKILL.md`.

## Outputs

- `patches/src/main/kotlin/<group-path>/patches/<app>/<category>/Fingerprints.kt`
- `patches/src/main/kotlin/<group-path>/patches/<app>/<category>/<Behavior>Patch.kt`
- `patches/src/test/kotlin/<App>SmokeTest.kt` when a patch is added or changed
- Compatibility constant in
  `patches/src/main/kotlin/<group-path>/patches/shared/Constants.kt`
- Extension code under `extensions/extension/src/main/java/<group-path>/extension/`
  only when a patch needs real runtime logic.

Detect `<group-path>` from the existing tree before writing anything:

```bash
find patches/src/main/kotlin -maxdepth 4 -type d
find extensions/extension/src/main/java -maxdepth 4 -type d
```

Never assume `app.template`. A wrong package path makes the patch unindexable.

## Zero-Error Official Docs Gate

Before writing code, read the exact docs for the task. Do not code from memory.
If a required doc is missing or contradicts another, stop and report it. Never
fall back to a deprecated ReVanced API.

| Task | Required docs |
|---|---|
| Core architecture | `docs/1_patcher_intro.md`, `docs/2_patches_intro.md` |
| Gradle setup, naming, layout | `docs/2_1_setup.md`, `docs/3_structure_and_conventions.md` |
| Patch structure, options, compatibility | `docs/2_2_patch_anatomy.md`, `docs/3_structure_and_conventions.md` |
| Fingerprint matching | `docs/2_2_1_fingerprinting.md` |
| Bytecode/resource APIs, manifest, ARSCLib | `docs/4_apis.md` |
| Deprecated or changed APIs | `docs/5_patcher_changes.md` |

Use `patch { }`, not legacy `bytecodePatch`, `resourcePatch` or
`rawResourcePatch`. Check `hexPatch` in `docs/4_apis.md` and
`docs/5_patcher_changes.md` before using it; it is not in the 2.9.0 unified API
index. For shared Morphe utilities see `.ai/steering/06-morphe-ecosystem-tools.md`.

## Workflow

1. Read both skills and the relevant `docs/` pages.
2. Read `targets.md`. If the smali descriptor or instruction evidence is missing,
   stop and send the job back to `target-hunter`.
3. Add or update the compatibility declaration in `shared/Constants.kt` with the
   exact tested version. It must include the exact package name and at least one
   exact version string.
   - Also set `minSdk` on every `AppTarget` from the APK's `minSdkVersion`
     (for example `AppTarget(version = "1.2.3", minSdk = 26)`). Never leave it
     `null` or omitted.
   - Cross-check the package against the APK manifest.
   - Cross-check the Play listing ID. If it differs, keep the APK package in
     `Compatibility` and note the Play ID for indexer metadata.
   - Never leave an app-specific patch without `compatibleWith(...)`.
4. Write `Fingerprints.kt`:
   - one object per target, named `<Behavior>Fingerprint`
   - stable traits only: strings, method calls, field types, interfaces,
     return type, parameters
   - no obfuscated class or method names
   - ordered filters with explicit locations when distance matters
5. Write `<Behavior>Patch.kt`:
   - `patch(name = ..., description = ..., default = ...)`
   - `compatibleWith(...)` is mandatory for app-specific patches; it produces
     the non-empty `compatiblePackages` entry indexers require
   - `dependsOn(...)` only for real shared setup
   - `execute { ... }` with the smallest hook
   - `finalize { ... }` only for cleanup that must run in reverse order
6. Hook bytecode:
   - use `instructionMatches[index].index`
   - change indexes from last to first
   - use `clearMatch()` before reusing a shared fingerprint that may have moved
   - prefer `returnEarly`/`returnLate` for constant returns
   - use temporary registers `t0`, `t1`, ... in `addInstructions`
   - use `ExternalLabel` for jumps to existing code
   - move complex logic into the extension
7. Self-check metadata before handoff:
   - `name` is unique and non-empty.
   - `description` is non-empty and ends with a period.
   - `compatiblePackages` will be non-empty with the exact package and version.
   - No duplicate patch names and no malformed version strings.
8. Build, test and self-heal before handoff:
   - Run `./gradlew buildAndroid`.
   - On failure, read the compiler error, fix the source and rerun. Limit: 3
     attempts. Never disable AnimalSniffer or weaken a fingerprint to pass.
   - Run `./gradlew test`.
   - After the build and tests pass, run `./gradlew generatePatchesList` and
     validate the metadata.
   - If it still fails after 3 attempts, stop and report the exact error and
     file. Do not hand off a broken build.
9. Do not run the full deploy. Hand off to `patch-deployer` for CLI dry-run,
   device testing and the git gate.

## Smoke tests

Every new or changed app patch gets a lightweight Gradle test under
`patches/src/test/kotlin/<App>SmokeTest.kt`. See
`.ai/steering/10-automated-smoke-testing.md`.

- Put the fixture at `apks/<slug>/base.apk` and skip with `assumeTrue` when it
  is absent. Never commit APKs.
- Load the built MPP and apply the real patch to the fixture.
- Assert each fingerprint resolves to exactly one method.
- Assert the patch applied: the emitted method exists, the hook is at the
  expected instruction, the stock body is preserved, and the register count is
  unchanged unless intended.
- For manifest/resource surgery, read the patched APK back and assert the entry
  changed.
- Keep tests deterministic: no network, no device, use `@TempDir`.

## Update-app mode

Trigger: `Update-app: <app-name> <new-apk-path>`.

1. Read the new recon values: versionName, versionCode, minSdkVersion and
   targetSdkVersion.
2. Compare with `Constants.kt` and the existing `AppTarget`s.
3. Run the existing smoke tests/fingerprints against the new APK first:
   `./gradlew test`.
4. If all pass, append one `AppTarget(version = "<new>", minSdk = <new>)`. Do not
   rewrite a working patch.
5. If a fingerprint breaks, read the updated `targets.md`, re-anchor the
   fingerprint from stable evidence, and byte-assert any native offsets.
6. Run `./gradlew test` and `./gradlew buildAndroid`, self-healing at most 3
   times.
7. Validate `patches-list.json`, clean temporary files, and report what changed
   and what did not.

## File conventions

- One patch behavior per file.
- Keep fingerprints for that behavior in the same folder's `Fingerprints.kt`.
- Patch names describe behavior: `Hide ads`.
- Descriptions are third person, present tense, ending with a period.
- Keep imports explicit. Remove unused imports.
- Add KDoc only for the why: a non-obvious index, a version difference, a
  register constraint.

## Patch skeleton

`<root-package>` is the root package detected from
`patches/src/main/kotlin/`.

```kt
package <root-package>.patches.<app>.<category>

import app.morphe.patcher.patch.patch
import <root-package>.patches.shared.Constants.COMPATIBILITY_<APP>

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Hides ads in the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_<APP>)

    execute {
        ShowAdsFingerprint.method.returnEarly(false)
    }
}
```

## Rules

- Read the docs gate before coding. Never rely on memory for an API.
- Never ship an app-specific patch without `compatibleWith(...)`. Universal
  patches are not allowed for one app.
- Always declare the exact package and exact version strings. Indexers need a
  non-empty `compatiblePackages` entry to build an app card.
- Always set `minSdk` on each `AppTarget` from the recon manifest values. Never
  ship `minSdk = null` or omitted.
- Verify the manifest package and the Google Play listing ID separately.
- Never edit `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`,
  `gradle.properties` version, or the generated README block.
- Never add a dependency for a few lines.
- Never copy an entire app method into a patch when an extension is the right place.
- Never weaken a fingerprint by adding obfuscated names.
- Never leave a TODO or a stub. A named hole is a `FILL` comment with one line.
- Keep the diff small and the code compiling.
