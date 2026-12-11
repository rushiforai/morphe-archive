# Agent And Contributor Instructions

## Scope And Layout

These instructions apply to the whole repository. Keep changes focused and
reuse existing patterns; do not add settings, dependencies, or extension DEX
when the app's existing instructions suffice.

- `patches/src/main/kotlin/app/` contains application-specific patches.
- `scripts/` contains runnable local regression checks.
- `docs/` contains app notes; `docs/superpowers/` is historical design/plan material.
- `skills/morphe-patching/` contains the repository's patch-development guidance.
- `tools/`, `artifacts/`, and `analysis/` are ignored local working directories.
- Keep README focused on available patches, supported builds, and user setup.
  Put implementation/build/release instructions here or in app-specific docs.

Read the applicable Morphe skill and its toolchain/distribution references before
changing a patch or publishing a bundle. Inspect the actual binary manifest;
filenames and APKTool YAML are not authoritative version/package metadata.

## Safety And Inputs

- Preserve original APK/APKM/XAPK inputs and record their hashes. Use clean
  originals for patching. Third-party mods are static comparison references only.
- Never execute or copy their injected classes, native hooks, or obfuscation.
- Keep application binaries, extracted app code, downloaded tools, credentials,
  and signing keys out of Git and release assets. Never force-add ignored files.
- Do not obtain credentials by asking for tokens in chat.
- Installing, uninstalling, clearing data, or replacing an app requires explicit
  approval. Preserve the signing key; signature conflicts can make updates fail.
- Distinguish local premium gates from genuine purchases/server entitlements.
  Do not promise remote access based on a local status override.

## Patch Constraints

- Support only independently validated package/version/code combinations.
  Require expected fingerprint match counts; fail on unexpected input.
- Preserve callers, registers, dispatcher cases, validation, and error handling.
  Whole-method returns are appropriate only for dedicated feature methods.
- Bergfex supports `4.13.0`/`358`, `4.20.0`/`468`, and `4.21.4`/`481` only.
  Leave its deep-settings upgrade label alone.
- Drops supports `39.18`/`110391800` and `39.23`/`110392301` only, each with
  its exact clean Hermes digest. Do not reintroduce 39.0 support or broad
  telemetry/permission cleanup.
- Moneta supports `1.4.0`/`179178627` and `1.4.1`/`179645989` (arm64) only.
  Its five native mutations are pinned to one exact `libapp.so` per build;
  re-derive with Blutter (or document equivalent structural evidence) for any
  other build.
- Slopes supports `2026.16`/`2821` and `2026.19`/`3662` only.
- Parcels was dropped. Its 4.0.0 rewrite gates tracking behind a
  server-verified Play Integrity/key-attestation enrollment
  (`/api/mobile/v2/installations/attest`) that refuses re-signed installs, and
  the server does not admit no-proof sessions. Do not re-add it.
- Preserve Drops' explicit asset timestamp marker and failure check. Same-size
  same-tick writes can be silently skipped by Morphe's resource change detector.

## Build

Pinned tooling: patches plugin 2.2.0, patcher 2.8.2, Gradle wrapper 9.9.3,
APKEditor 1.4.9. Bundles carry `Patcher-Version` 2.8.2 and need Manager 2.x
(1.x Managers may refuse them).
Use JDK 21+ and `buildAndroid`, not just `jar`: an Android MPP needs `classes.dex`.
The official template is the foundation; no extension project is needed here.

On this Mac:

```sh
export JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home'
export GRADLE_USER_HOME="$PWD/.gradle/user-home"
GITHUB_ACTOR=gunhol \
GITHUB_TOKEN="$(security find-generic-password -a gunhol -s morphe-packages -w)" \
./gradlew buildAndroid --no-daemon
```

Use the dedicated `read:packages` build credential, not an account-wide `gh`
token. Do not print it or store it in project files. An isolated Gradle home
avoids unrelated global credentials. A cached offline build can use a non-secret
placeholder when the plugin requires credential variables during configuration.

Output: `patches/build/libs/patches-VERSION.mpp`; VERSION comes from
`gradle.properties`. About metadata must contain non-null name, description,
source, author, contact, website, and license; use `na` where appropriate.

## Verification

Apply the bundle to a clean matching input with explicit output/report/temp
paths. Use Desktop 2.6.3 (patcher 2.7 removed `--bytecode-mode`; preservation
checks compare outputs directly). Use `--prerelease` only for experimental
targets; never use an install flag as part of static verification. Signing
keys remain local and ignored.

```sh
bundle_version=$(sed -n 's/^version *= *//p' gradle.properties)
bundle_file="patches/build/libs/patches-${bundle_version}.mpp"
"$JAVA_HOME/bin/java" -jar tools/morphe-desktop-2.6.3-all.jar patch \
  -p "$bundle_file" \
  --out artifacts/APP-patched.apk --result-file artifacts/APP-result.json \
  --temporary-files-path artifacts/APP-tmp artifacts/APP-original.apk
```

Existing checks:

- `scripts/check_premium_patch.py ORIGINAL_SMALI PATCHED_SMALI PATCHED_APK`
  checks Bergfex's complete mapper body, enum, retained classes, and no injected hook.
- `scripts/check_drops_patch.py ORIGINAL_APK PATCHED_APK` checks the exact five
  gates/selectors, neighboring bytes/headers, footer, and other APK payloads.
- `scripts/CheckDropsManagerRebuild.java ORIGINAL_APK MPP FRESH_WORK_DIR`, run
  through JDK Java with the Desktop JAR on its classpath, tests the actual patch
  under a deterministic same-timestamp Manager-style rebuild. It uses pinned
  patcher snapshot internals; revalidate it when upgrading the patcher.

Also check MPP JVM/Dex loading, compatibility metadata, cryptographic APK signing,
an older/mismatched input, and an altered same-version asset. Re-run existing
Bergfex checks when changing the shared bundle. Do not fix unrelated failures.

Keep build success, static output validation, Manager import/output, and device
behavior as separate claims. A success message alone does not prove the installed
APK contains the mutation. Read back the relevant output when diagnosing.

## Releases And Pull Requests

- User approval is required before committing, pushing, merging, or publishing.
  Use `feature/` for requested working branches unless the user specifies a name.
- Use a PR/MR to merge reviewed release changes into `main` when requested.
  Preserve feature history needed by semantic-release to derive the version.
- Use the existing manually dispatched Release workflow and official publisher.
  A normal push or PR does not publish. Do not hand-edit generated
  `gradle.properties`, `CHANGELOG.md`, or `patches-bundle.json` for a normal release.
- `main` contains device-approved, non-experimental targets and stable releases.
  If any target is experimental, keep its bundle on `dev` as a prerelease,
  never Latest. Promotion needs user approval after reported device validation.
- Preserve the user's exact requested release version. In-place replacements
  are exceptional and require explicit direction; do not accidentally bump them.
- Keep Actions permissions repository-scoped: contents write and packages read.
  Manager's repository-readable credential is separate from the build credential.
- Verify repository visibility, tag, manifest version/URL/timestamp, asset name
  and digest, downloaded MPP metadata/loading, and its application to clean input.
  Both a branch manifest and its declared release asset are required for Manager.
- Review dependency advisories before expanding the workflow to untrusted
  contributors/inputs. Do not use forceful dependency upgrades as incidental cleanup.

Historical validations and release records live in the app notes and ignored
`artifacts/` reports; do not copy snapshot claims into the README as current facts.
