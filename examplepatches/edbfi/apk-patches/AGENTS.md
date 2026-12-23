# Agent instructions

edbfi patches ships two editions, Morphe and Reseam. They share the catalog, app pages, behaviour, runtime and
release version. Each owns its matching, hooks, extensions and bundle.
Follow [edbfi-ci](https://github.com/edbfi/edbfi-ci).
`CLAUDE.md` links to this file.

## Commands

Run `just` from the repository root and `./gradlew` from the relevant `ecosystems/<edition>/` directory.
Coordinate with other agents. **Run only one build, patch run or device boot at a time** on this machine.

- Install hooks with `just hooks-install`. Run `just skills-install` with Bun in each new checkout or worktree.
  Save local skill edits first because the frozen restore can overwrite them.
- `just check` runs hooks, the release feed fixture and both bundle checks. `just build` builds both bundles.
  Set `ANDROID_HOME` to the SDK. Catalog scripts need Python 3.11+.
- Run the affected editions' `just morphe-check` or `just reseam-check`. Verify the bundle and patch an APK
  with the pinned CLI using `just morphe-patch <apk>` or `just reseam-patch <apk>`.
  Run the relevant [device checks](docs/dev/device-checks.md) in both editions for patch, behaviour or runtime
  changes.

## Test device

- Use `just device-guest` (`ANDROID_SERIAL=127.0.0.1:5601`) for fresh installs, comparisons and all checks except
  those that need the shared device's own login. It reuses a running guest. `just device-guest-remove` deletes only
  the guest and its data.
- `just device` (`ANDROID_SERIAL=127.0.0.1:5600`) is shared and persistent. Take turns. **Never uninstall, clear
  or log out of the owner's apps, or change anything on their accounts:** no posts, edits, votes, messages,
  subscriptions or settings. Only run `just device-reset` at the owner's explicit request.
  On a shared device, verify the Android guest user's ID with `adb shell pm list users`. Clear only that user's data with
  `adb shell pm clear --user <guest-id> <package>`.
- Log in to the test Reddit account without asking, new logins on the guest. Change nothing on it either. Its
  `username` and `password` files are in `${XDG_DATA_HOME:-~/.local/share}/apk-patches/accounts/reddit-test/`, outside
  Git. If they are missing, ask through a private prompt and store them there, the directory with mode 700 and the
  files with 600. Enter any other credentials only when the owner supplies them through a private prompt. Pass all
  credentials through standard input and keep them out of commands, logs and evidence.
- The owner can also log in through scrcpy. Preserve **Spoof client** options and verify the APK signing certificate
  matches the installed app before `adb install -r`. Both editions use `just test-keystore`. Back up the file it
  prints privately and restore it before patching on a replacement host.
- Redroid needs binderfs and PSI. Use native `adb` on arm64.
- Video plays on devices created with the GPU, the default on x86-64 hosts with an AMD one. Prove it with
  `just device-video-check` (needs `ffmpeg`). **On others, older devices included, it is black or crashes
  SurfaceFlinger.** Disable autoplay and use downloads and logs there. If a device doesn't boot with the GPU, create it
  with `REDROID_GPU_MODE=guest`.
- Use each edition's Manager for Manager checks. Use `morphe-device-test` only for Morphe. Its examples predate
  `ecosystems/morphe/`, `docs/install/morphe.md` and the shared `docs/<app>.md` pages.

## Catalog

- Define patches once in `catalog/<app>.toml` using the [schema](scripts/catalog/catalog.py). Record compatibility
  and option keys per edition and the Reseam manifest ID. Keep `[[patch.difference]]` only while values differ.
- When names, descriptions, defaults, versions or options change, update the catalog, run
  `python3 scripts/catalog/render.py` and commit the generated pages with the patch. Never edit `docs/<app>.md`
  directly. Update README counts per edition for user-visible patches only.
- Use “Compatible version” for Reseam until every listed version has runtime evidence.

## Behaviour and runtime

Share pure Java and JUnit 4 tests in `behaviour/{app,patch}/<domain>/<area>/`, and Java the editions inject into
apps in `runtime/<domain>/<area>/`. When extracting either, move its tests unchanged and remove both editions'
copies in the same PR. Both toolchains must run the tests.

- Behaviour uses Java types, `org.json` and already parsed DOM nodes. Only tests may parse XML with
  `javax.xml.parsers`.
- Runtime may use Android, compile-only OkHttp and app classes from `runtime/stubs/<app>/`, one stub set per app.
  It gets options and app callbacks as parameters or small interfaces.
- Neither uses `app.morphe` or `app.reseam`, `@Export`, Kotlin or patch options. Hooks reject `app.morphe.`,
  `app.reseam.` and `@Export` in their Java, any Kotlin file, and other imports in `behaviour/`.
  Keep hooks, switches and facades in the editions.
- Patched apps support Android 7.0 (API 24) or later in both editions: Reseam compiles its extensions for API 24, and
  Morphe signs only for it. Morphe still builds and lints against each app's own minimum (21 for rif, 23 for Sync), so
  shared app code must keep to API 21. Wire its sources as described under each edition.
- Patch-time code may use Java 17. Add main sources directly to Morphe's patches module and every consuming
  Reseam patch module. Include tests in Morphe (JUnit Vintage) and one consuming Reseam module.

## Patches

Give each named patch a unique imperative name within its app and a third-person description. Declare the app,
package and supported versions. Expose patches, keep helpers internal and leave shared hooks inert until enabled.

Match stable strings, types, flags and opcodes. Explain unavoidable obfuscated names in comments.
**Resolve every target uniquely and validate every edit before changing the app.**

Keep each edition's Gradle wrapper, build, scripts, tests and `recipes.just` together under `ecosystems/`.
Before changing an edition, check upstream stable CLI, plugin and patcher or SDK releases. Use the latest
stable CLI and compatible stable tools. Update pins, checksums, release scripts and install guides together.
Paths in the Morphe and Reseam sections are relative to each edition unless stated otherwise.

## Morphe (`ecosystems/morphe/`)

- Use the pinned Patcher API. Check `software.morphe.patches` in `settings.gradle.kts`, desktop CLI and SHA-256
  in `recipes.just` and `morphe-patcher` in `gradle/libs.versions.toml`. Pin the newest patcher supported by
  both stable Manager and desktop. Gradle uses JDK 25. Keep patch class files at Java 17 or older for Manager.
- Use `patch(...)` with `execute {}`, adjacent `Fingerprints.kt` and the app's `Compatibility` with tested
  versions in `targets`. Morphe saves selections by patch name and options by key. Keep both stable.
- Use `matchSingle()` or check counts from `matchAll()` or `matchAllOrNull()`. Throw `PatchException` on missing
  or ambiguous matches. Never take the first match. Fingerprint `accessFlags` match exactly. For subsets use
  `hasFlags` in `custom`. Collect `Edit`s and check counts before applying them. Morphe keeps changes
  already applied if a patch fails.
- Bundles share a class loader. Use `patches/src/main/resources/edbfi/<app>/<feature>/` and name the extension
  `extensions/edbfi/<app>.mpe`.
- Put Morphe-only injected logic and the facades smali calls in `extensions/<app>/` under
  `app.edbfi.extension.<app>`. Call only extension classes from smali so R8 follows their references.
  Keep stubs compile-only, share ProGuard rules and exclude kotlin-stdlib at runtime.
  Add app behaviour and runtime main and test directories directly to each consuming extension's source sets.
  Stub modules compile `runtime/stubs/<app>/`.

## Reseam (`ecosystems/reseam/`)

- Match the `app.reseam.workspace` plugin in `settings.gradle.kts` to the CLI in `recipes.just`. Update
  `scripts/reseam-release.sh`, the arm64 example and [SDK guide link](https://github.com/Reseam/reseam/tree/v1.6.1/docs)
  with the pin.
- Define public top-level patch `val`s in `apps/<app>/patch/`. The Kotlin package and property form the manifest ID.
  Keep both stable. Use unnamed patches for dependencies, English resources in `src/main/strings/values/strings.xml`
  and `compatibleWith` for package and version. Prefer SDK targets, points and typed code blocks.
- Call app extensions through generated bindings. Reseam adds an extension module to the app as one DEX file once a
  patch uses it, so there are three: `shared/common/` for what both apps use and `apps/<app>/extensions/app/` for the
  rest. Add an app behaviour or runtime leaf to the list in one module's build file. Keep a leaf only one app uses out
  of `shared/common/`: a change there changes the update fingerprints of both apps' patches. App extensions take
  `shared:common` as `compileOnly` and wrap shared code with `@Export`. Their `stubs` source set, which is never dexed,
  points at `runtime/stubs/<app>/`. A patch module adds `shared:common` to `reseamExtensions` only to call an export
  of its own.
- Set `JAVA_HOME` to a native JDK 17 for Gradle. On arm64 Linux the CLI needs QEMU and an x64 JVM, or supply
  a compatible executable via `RESEAM_BIN`. For direct calls from the repository root on arm64 Linux, run

  ```sh
  export RESEAM_X64_BIN="$(just _reseam-cli)"
  export RESEAM_X64_JAVA_HOME="${RESEAM_X64_BIN%/reseam-1.6.1/reseam}/temurin-17-x64"
  reseam() { "$PWD/ecosystems/reseam/scripts/reseam-arm64.sh" "$@"; }
  reseam --version
  ```

## Docs

Keep shared guidance in the README, Manager and CLI steps in `docs/install/`, app content in the catalog and
developer checks in `docs/dev/`. Explain option purposes and remove fixed issues. Update facts everywhere in place.
Keep plans, notes and reports out of Git. Put evidence in the PR body.

Use “edbfi patches” for the product and “apk-patches” for the repository. Morphe's NOTICE permits “for use with
Morphe” as secondary wording and forbids “Morphe” in project, bundle or product names.

## Local files

Keep APKs, bundles, keystores, private keys and app code out of Git. Fetch APKs with `agent-browser` from APKMirror,
APKPure or similar. Use the main checkout's ignored `tmp/` for `inputs/<name>-<version>/` (app directory or
repository name), `decompiled/<app>-<version>/`, `repos/`, `tools/<purpose>/`, `evidence/<feature>/`,
`releases/<version>/` and `archive/`. Patched APKs go to the current checkout's `tmp/out/`.

## Project skills and rea

Keep `.github`, `.agents`, `.rea`, `.claude` and `.codex` at the root. Preview Morphe skill changes with
`just skills-update --check`, review with `just skills-update` in a terminal and compare both app checklists with their
pages before committing `skills-lock.json`.

`just setup-rea` installs the current pin in the main checkout's shared `.rea/install/` and checks Ghidra and JADX.
Use OpenJDK, Ghidra 12.x (12.2+), apktool and native adb. On arm64 build Ghidra's decompiler with
`support/gradle/gradlew buildNatives`. Linux arm64 needs `qemu-user-binfmt` and `libc6-amd64-cross` for x64 tools.

Upgrade rea and its skill together. Edit `.rea/package.json` and use the published tarball because the Git tag
lacks release metadata.

```sh
npm install --package-lock-only --prefix .rea
archive=$(jq -r '.packages["node_modules/rea-agents"].resolved' .rea/package-lock.json)
DO_NOT_TRACK=1 SKILLS_DOWNLOAD_MAX_BYTES=53000000 SKILLS_EXTRACT_MAX_BYTES=225000000 \
  SKILLS_EXTRACT_MAX_FILES=12000 bunx --bun skills@1.12.1 add "$archive" -s reverse-engineer-anything -a codex claude-code -y
just setup-rea
```

Check `.rea/reverse-engineer-anything.LICENSE`. Commit notice changes, `.rea/package.json`, `.rea/package-lock.json`
and `skills-lock.json` together.

## Commits and releases

- Use Conventional Commits through a PR with DCO sign-off (`git commit -s`). Scope app patches to
  `<ecosystem>-<app>`, whole editions to `morphe` or `reseam`, otherwise use `behaviour`, `runtime`, `catalog`, `ci`,
  `device`, `rea` or `docs`.
  Add `SPDX-License-Identifier: AGPL-3.0-or-later` to new source files. Never copy other patch repositories' source.
- Use `!` for changes requiring user action, including removed or renamed patches or options and dropped app versions.
  Bump both bundles from all commits since the last tag. Breaking changes take a major bump (minor on `0.y.z`),
  `feat` a minor and `fix` or `perf` a patch. Release from main as `vX.Y.Z`. Never move, delete or reuse tags.
- Require green CI on the tagged commit before signing both bundles with the same Ed25519 publisher key.
  Verify `keys/morphe-signing.pub` and `keys/reseam-signing.pub` at the tag.
  Keep `scripts/release-virustotal.sh` in place for edbfi-ci.
- The [release workflow](.github/workflows/release.yml) owns `patches-bundle.json`. Never edit it by hand.
  During Morphe key rotation the feed keeps the old key until a release publishes the new one.
  Keep the archived v0.4.0 ReVanced feed attachment until v1.0.0.
