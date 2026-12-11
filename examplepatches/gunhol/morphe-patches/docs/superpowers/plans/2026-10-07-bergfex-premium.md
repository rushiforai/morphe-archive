# Bergfex Premium Implementation Plan

> For agentic workers: execute locally with superpowers:executing-plans. No delegation is needed for this single patch.

**Goal:** Build and statically validate a private Morphe bundle for bergfex/Ski 4.7.1/333.

**Architecture:** Change the existing license-to-status mapper, not individual UI gates. Resolve it structurally and require exactly one match. Keep the application and build tooling separate.

**Tech stack:** Official Morphe patches plugin 1.3.4, patcher 1.15.1, Gradle wrapper 9.8.0, Kotlin, Android Studio JDK, APKEditor, apktool, Python standard library.

**Spec:** `docs/superpowers/specs/2026-10-07-bergfex-morphe-design.md`

## Constraints

- Only `com.bergfex.mobile.android`, version `4.7.1`, version code `333` is supported.
- The repository is `gunhol/bergfex-morphe-patches` and must remain private.
- Never upload APKs, original/modified third-party code, credentials, or signing keys.
- Do not commit, push, publish releases, or install APKs without further authorization.
- No extension DEX, native hooks, new app dependencies, or testing framework.
- Version 4.13.0 support and the reusable skill follow device verification of phase one.

## Task 1: Runnable output check and build foundation

**Files:** `.gitignore`, `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/`, `gradlew`, `gradlew.bat`, `patches/build.gradle.kts`, `scripts/check_premium_patch.py`.

**Interface:** `python3 scripts/check_premium_patch.py ORIGINAL_DECODED PATCHED_DECODED PATCHED_APK` must reject unchanged mapper instructions and verify the intended output without a testing framework.

- [x] Write the check: locate one Function1 Object-to-Object mapper accessing Free, Lifetime, and Subscription of the same enum; compare input/output class inventories; require exactly the Subscription field load and object return; reject `libyrf.so`.
- [x] Run against the original disassembly as both input and output. Expect an assertion that the mapper has not been rewritten.
- [x] Import the official wrapper and license/notice. Configure the official settings plugin and a patches-only project, with no extension module or release workflows.
- [x] Verify the dedicated Keychain token has only `read:packages`, and use it as `GITHUB_TOKEN` with `GITHUB_ACTOR=gunhol` only in the build process environment. Use an isolated Gradle user home; leave the existing `gh` login unchanged. Run `./gradlew buildAndroid --no-daemon`; do not save tokens in files.

## Task 2: Minimal bytecode patch

**File:** `patches/src/main/kotlin/app/bergfex/patches/PremiumPatch.kt`.

**Interface:** One exported `unlockPremiumPatch` using Morphe's `bytecodePatch`, with `Compatibility` and experimental `AppTarget(version = "4.7.1", versionCode = 333, minSdk = 24)` metadata.

- [x] Declare a fingerprint for public-final Object-to-Object methods in Function1 classes, with three static field references named Free, Lifetime, and Subscription, sharing their declaring enum/type.
- [x] Reject any package, version name, or version code other than the phase-one input even if CLI compatibility checks are forced.
- [x] Resolve the target with `fingerprint.matchAll(1..1).single().method` and obtain the actual Subscription field reference from its original instructions.
- [x] Require a usable register and no try/catch blocks, then remove the original instructions and insert only:

```smali
sget-object v0, Lpn/a;->Subscription:Lpn/a;
return-object v0
```

The implementation derives the field descriptor from the matched method rather than hardcoding `Lpn/a;`.

- [x] Build the Android `.mpp` and confirm it contains both JVM patch classes and `classes.dex`.

## Task 3: End-to-end static validation and handoff

**Files:** `README.md`, `artifacts/` (ignored), local Git metadata; update this plan's checklist.

**Interface:** An `.mpp` bundle, a signed clean-original-based APK, a JSON CLI result report, and reproducible local validation commands. Runtime verification is explicitly separate.

- [x] Use APKEditor `m` to merge the supplied 4.7.1 XAPK into a standalone clean APK. Run Morphe Desktop 1.18.1 with the local `.mpp`, explicit output/report/temp paths, and no install flag.
- [x] Decode the output with `apktool d --no-res --no-assets --no-debug-info` and run the output check. Verify the intended mapper rewrite, intact original class inventory, and no injected native helper.
- [x] Attempt the original 4.13.0 input with CLI `--force`, proving the patch's own version guard fails and the CLI report records failure.
- [x] Inspect the output's package/version and signing certificate with APKEditor; independently verify the APK v2 signature with the bundled `apksig` library. Do not claim full DEX/runtime verification from disassembly alone.
- [x] Document build/use/check commands, private-repository status, signing/update limitations, and the pending device validation.
- [x] Initialize/connect local Git, confirm all input binaries, outputs, tools, and keys are ignored, and recheck remote visibility. Leave changes uncommitted and the remote empty.

No app installation or device test is part of this execution without explicit approval.

## Current checkpoint

The private remote has been created and connected. Source and the official wrapper
are present, but nothing has been committed or uploaded. The unchanged original
fails the regression check for the intended reason.

The dedicated Keychain credential was verified to have exactly `read:packages`.
The bundle builds successfully, including a subsequent offline rebuild without
a real token. The clean-original-based APK patches, rebuilds, and signs successfully.
The runnable output check passes, the manifest/resources/native libraries are
unchanged, and the APK v2 signature verifies. The forced 4.13.0 negative test exits
1, reports the version guard failure, and creates no APK. Device validation and
Manager import are still pending; no application has been installed.

The bounded code review found no actionable issues. Final checks confirm that the
remote remains private and empty, all original inputs are unchanged, signing keys
are owner-only and ignored, and the existing `gh` login has not been changed.
Keep the current workspace as-is; there are no commits, uploads, or extra worktrees
to integrate or clean up. Runtime testing is the next user-approved step.
