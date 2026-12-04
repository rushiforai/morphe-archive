# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is

GPL-3.0 Morphe (Android ReVanced-style patcher) patches that disable false-positive **RASP**
(Runtime Application Self-Protection) checks in Android apps — apps that refuse to run when they
see developer options, an accessibility service, a non-rooted device's dev tools, etc. See
`README.md` for the user-facing scope/caution notice and `research/FOUNDATIONS.md` for the
catalog of bypass patterns and prior art this repo draws on (10 surveyed sibling repos, with
attribution — code adapted from any of them needs a credit comment per GPL-3.0).

**These patches are for advanced users who know exactly which apps run on their device.** Any
patch added here must target a specific, named false-positive detection (a specific check, in a
specific app) — never a blanket bypass of login, payment, licensing, or server-side validation.

## Commands

- Build the patch bundle: `./gradlew buildAndroid` → output at `patches/build/libs/patches-*.mpp`.
  Apply the `.mpp` with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).
- Compile-check without a full build (what CI runs on non-release pushes):
  `./gradlew :patches:buildAndroid clean --no-daemon`
- Verify patches only use Android-available APIs (fails the build otherwise):
  `./gradlew :patches:check` (runs `checkAndroidApi`, an Animalsniffer check against API 26).
- Generate `patches-list.json` from the built jar (used by CI before building the README):
  `./gradlew generatePatchesList`
- There is no patch-level unit test suite; correctness is verified by applying a patch to the
  real target APK (see `morphe-patch-creator` skill / local jadx+baksmali workflow if available)
  and confirming the detection no longer fires at runtime.

## Branching and releases — do not hand-roll these

- **All work happens on `dev`.** `main` only receives merges from `dev` (no squash), which trigger
  a stable release; `dev` itself produces pre-releases. `.github/workflows/open_pull_request.yml`
  auto-opens the `dev → main` PR.
- Commits **must** use [semantic-commit](https://www.conventionalcommits.org) types, and only
  three are used here: `feat:`, `fix:`, `chore:`. `feat:`/`fix:` trigger a new release;
  `chore:` does not. See `.releaserc` for the exact release-rule mapping.
- **Never hand-edit or hand-commit generated files**: `patches-list.json`, `patches-bundle.json`,
  `PATCHES.md`, `CHANGELOG.md`, and the `<!-- PATCHES_START -->...<!-- PATCHES_END -->` section of
  `README.md`. All of these are rewritten by `release.yml` via `semantic-release` +
  `.github/scripts/generate_patches_readme.py`. Never force-push a release commit.
- Push commits to **both** remotes (`origin` has two push URLs configured: GitHub and Codeberg,
  the latter kept as a takedown-safe mirror) — `git push origin <branch>` updates both.

## Architecture

Single Gradle project (`app.morphe.patches` Gradle plugin, pinned via `morphe-patcher` 2.7.0 in
`gradle/libs.versions.toml`), two subprojects:

- **`patches/`** — the actual patch logic, Kotlin, under
  `patches/src/main/kotlin/app/<app-package>/patches/<feature>/`. Each patch is declared with the
  framework's `patch { ... }` DSL and gated to a specific app via a `Compatibility` object (name,
  package, APK file type, supported `AppTarget` versions) — **a patch with no `Compatibility` is
  silently force-disabled by the framework**, so every new patch needs one. Fingerprints (how a
  patch locates its target method/call site in the obfuscated bytecode) are declared as named
  `Fingerprint` objects in a sibling `Fingerprints.kt`, never inline — a named fingerprint puts its
  name in the stack trace on a match failure. See
  `patches/src/main/kotlin/app/template/patches/example/{ExamplePatch,Fingerprints}.kt` and
  `patches/src/main/kotlin/app/template/patches/shared/Constants.kt` for the confirmed-working
  shapes against the pinned patcher version (delete the `example/` package once a real patch
  exists). Cross-patch helpers live in `patches/src/main/kotlin/app/shared/` (currently
  `InstructionHelpers.kt` — reference-decoding and backward-register-dataflow scan primitives used
  when a bypass needs to find every call site of an API across the whole dex, not one pinned
  fingerprint match).
- **`extensions/extension/`** — a separate Android module compiled to real APK bytecode (not
  patcher DSL) and bundled into the patch as `extensions/extension.mpe` via `extendWith(...)` in a
  patch's `patch { }` block. Use this only when a bypass needs genuinely new runtime code (e.g. a
  custom `Application` subclass that must run before the target app's own `onCreate`) that can't
  be expressed as an edit to existing bytecode.
- `patches/src/main/kotlin/util/PatchListGenerator.kt` — build-time tool (not a runtime patch
  helper) invoked by the `generatePatchesList` Gradle task; serializes every loaded `Patch` to
  `patches-list.json`, which `release.yml` then feeds into `generate_patches_readme.py` to rebuild
  `README.md`'s patch table and `PATCHES.md`.
- `research/` — recon notes and the prior-art catalog (`FOUNDATIONS.md`). Follow its convention of
  documenting *how* a detection target was found (which strings/calls, which dex shard) before
  writing the fingerprint — this matters because the fingerprint will need updating on app
  updates, and the next person (or Claude) needs the "how was this found" trail, not just the
  final bytecode match.

## Writing a new RASP bypass patch

1. Add recon notes to `research/` (how the check was found: strings, call signatures, dex shard).
2. One app, one check, one patch — do not fold unrelated detections into a single patch.
3. Prefer forcing the existing check's verdict (fingerprint the boolean/verdict method, force its
   return value) over deleting or rewriting the check's internals — see `research/FOUNDATIONS.md`
   for the "fold `invoke`+`move-result` into a constant" and "neutralize the chokepoint, not the
   sensor" patterns, and port the `fold*`/detection-context helper family described there once a
   method needs patching at every call site rather than one pinned fingerprint match.
4. Declare the patch's `Compatibility` for the exact app/version tested; mark it `isExperimental`
   if untested on other versions.
5. Describe in the patch's `description` exactly what false positive it fixes — this becomes
   user-facing text in Morphe Manager and in the generated `PATCHES.md`.
