# AGENTS.md

Operating guide for this repository. This file covers how to work here; per-app reverse-engineering notes live in `docs/`.

## What this repo is

Morphe patch repository (Kotlin patches built with Gradle). A patch rewrites a target Android app's compiled bytecode, resources, or bundled assets.

- Patches: `patches/src/main/kotlin/**`
- Built bundle: `patches/build/libs/patches-*.mpp`
- Compatibility metadata: `patches/src/main/kotlin/**/shared/Constants.kt`
- Build metadata: `patches/build.gradle.kts`
- Tracked reverse-engineering notes: `docs/<app>/`
- Agent procedures: `.agents/skills/<name>/SKILL.md`

## Scratch and toolchain

- Put all scratch work in `tmp/` (gitignored). Never use the system `/tmp`.
- Decompile apps into `tmp/<package>-<version>/` (for example `tmp/com.pocketpalai-1.25.1/`). Keep APKs and extracted bundles there too.
- `java` 21 is required by Gradle and the Morphe CLI.
- Useful tools: `aapt dump badging`, `unzip -l` / `unzip -p`, `jadx`, `apktool`, and the Morphe Desktop CLI (`tmp/morphe-desktop*.jar`).
- Check the Gradle plugin access setup if `settings.gradle.kts` cannot resolve `software.morphe.patches`; credentials belong in your user Gradle properties or environment, never in the repo.

## Patching workflow

1. **Inspect the APK.** Record package name, version name, version code, and file type. Extract the relevant artifact (`classes*.dex`, resources, `assets/index.android.bundle`, native libs).
2. **Check existing docs.** Read `docs/<app>/` before decompiling again. It records the known anchors, dead ends, and verification status.
3. **Find the gate.** Decompile with `jadx`/`apktool` into `tmp/`, or read the upstream app source. Identify the smallest shared method/function that decides the behavior. Do not patch many callers when one callee controls all of them.
4. **Check whether the gate is local.** A check computed in the app process can usually be patched. Server-side checks and checks made by another process (Play Services, a signature check in a separate service) usually cannot. Stop and report instead of shipping a no-op patch.
5. **Document the anchors.** Add or update `docs/<app>/` with the class/method/function, fingerprint selectors, observed behavior, dead ends, and verification matrix. Follow `.agents/skills/patch-docs/SKILL.md`.
6. **Implement the smallest reliable patch.** Prefer stable strings, resource names, and framework calls over obfuscated class names. Parse structured formats; never hardcode offsets from one APK unless the format is snapshot-pinned and the patch fails loudly on mismatch.
7. **Build, apply, and verify.** Compilation is not verification. Apply the built `.mpp` to a real APK, inspect the changed output, then test on a device when possible. Follow `.agents/skills/smali-patching/SKILL.md` or `.agents/skills/react-native-hermes/SKILL.md`.
8. **Update docs for the version tested.** Record what was statically, packaging, or runtime verified. Do not claim runtime success without a device observation.
9. **Keep compatibility metadata current.** Update `Constants.kt` for the target app, set `AppTarget.minSdk` to the APK's declared `minSdkVersion` when present, and remove template/example patches once a real app patch exists.

## Documentation contract (`docs/`)

Documentation is part of the patch, not an optional write-up. It lets the next version bump start from known anchors instead of repeating the decompilation.

- Use one directory per app: `docs/<app>/README.md` for the app overview and version/verification matrix, plus optional area files for larger apps.
- Record the exact anchors used by fingerprints: stable strings, resource IDs, framework calls, class/method or Hermes function names, and what drifting looks like.
- Record what the original code does, what the patch changes, why the selector should survive an app update, and dead ends that should not be retried.
- Record verification per app version using the labels `static`, `packaging`, and `runtime` (defined below). Leave unverified items explicitly unverified.
- Keep decompiled source and extracted APKs in `tmp/` and out of git. Commit concise notes and small anchor excerpts, not whole decompiled trees.
- On every supported-version bump, re-check every anchor against the new APK and update the matrix. Use `.agents/skills/app-bump/SKILL.md`.

## Verification labels

Never write just "verified". State what was checked:

- **static**: the patch compiles and the target code/format was confirmed in the decompiled app; fingerprints were reasoned about but not applied.
- **packaging**: the built `.mpp` applied to the real target APK and the output APK was inspected to confirm the change is present.
- **runtime**: the patched app was observed on a device/emulator, ideally with a stock-vs-patched comparison showing the behavior changed.

A patch that applies cleanly can still target the wrong method or do nothing. If the code was patched but behavior did not change, inspect reachability/callers instead of guessing another gate.

## Build and test commands

```bash
GRADLE_USER_HOME=$PWD/tmp/gradle-home ./gradlew buildAndroid
```

Use `GRADLE_USER_HOME=$PWD/tmp/gradle-home` only if the default Gradle home is not writable.

Apply a built patch with Morphe Desktop CLI:

```bash
java -jar tmp/morphe-desktop.jar patch \
  -p patches/build/libs/patches-*.mpp \
  -o tmp/patched.apk --unsigned -f app.apk
```

Use `-f` only for local testing against an unlisted version. Install/test with `adb install -r tmp/patched.apk`. Confirm the output APK actually changed (for example re-extract the patched asset or disassemble the class), and verify with a stock-vs-patched comparison when testing behavior.

## Skills

Procedures live in `.agents/skills/<name>/SKILL.md`. Read the matching file if your tool does not load skills automatically:

- `smali-patching`: APK investigation, dex/smali fingerprints, `bytecodePatch`/`resourcePatch` authoring, patcher API pitfalls, and verification.
- `patch-docs`: how to write and update `docs/<app>/` notes, anchor maps, and the version verification matrix.
- `app-bump`: support a new upstream app version by re-checking documented anchors and fingerprints, updating `Constants.kt`, and re-verifying.
- `react-native-hermes`: Hermes bytecode bundle parsing, gate patching, footer SHA-1 update, and `rawResourcePatch`.

## Repo and release workflow

- Develop on the `dev` branch. Commits with `feat:` or `fix:` publish a prerelease; `chore:`, `docs:`, and `build:` do not publish user-facing releases.
- Use semantic commit messages. Scope app changes with the app name from `Constants.kt`, for example `feat(PocketPal): ...` or `fix(PocketPal - Unlock PocketPal Plus): ...`; unscoped changes touch no specific app.
- For a stable release, merge `dev` into `main` (merge commit, do not squash). Let `.github/workflows/release.yml` publish; do not manually upload releases.
- Do not force-push semantic release commits. If a release is broken, publish a new release instead of rewriting it.
- Do not modify existing release scripts unless needed; modify `release.yml`/`.releaserc` instead of creating new scripts.
- Optional release signing: run `./gradlew generateSigningKey`, commit `morphe-signing.pub`, and add `morphe-signing.key` as the `MORPHE_SIGNING_KEY` GitHub Actions secret. Never commit the private key.

## Rules

- Do not manually edit generated files (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`, or the generated block in `README.md`) except when the repo workflow explicitly says to generate them.
- Keep secrets, tokens, APKs, and decompiled app trees out of git.
- Patches must fail with a clear error if the target cannot be found or the expected structure does not match.
- Keep patches version-scoped unless a version-independent fingerprint or parser is proven safe. Re-verify against each supported version when bumping.
- Create a separate source file for each patch (for example `CallReelProUnlockPatch.kt`, `CallReelDisclaimerBypassPatch.kt`) with its own fingerprint(s) kept local to that file. Do not add a new patch to an existing patch file or share a single file for unrelated patches; each patch should remain independently selectable, reviewable, and revertible.
- Do not commit, push, or release without explicit confirmation.
