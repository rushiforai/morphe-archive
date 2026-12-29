# Agent instructions

edbfi patches ships two editions, Morphe and Reseam. They share the catalog, app pages, behaviour, runtime, facades
and release version. Each owns its matching, hooks and bundle.
Follow [edbfi-ci](https://github.com/edbfi/edbfi-ci).
`CLAUDE.md` links to this file.

## Commands

Run `just` from the repository root and `./gradlew` from the relevant `ecosystems/<edition>/` directory.
Coordinate with other agents. **Run only one build, patch run or device boot at a time** on this machine.

- Put uv and prek 0.5.0 or later on PATH, then install hooks with `just hooks-install`.
  Run `just skills-install` with Bun in each new checkout or worktree.
  Save local skill edits first because the frozen restore can overwrite them.
- `just check` runs hooks, the release feed fixture and both bundle checks. `just build` builds both bundles.
  Set `ANDROID_HOME` to the SDK. Run `uv python install` from the root
  to install the Python version in `.python-version`.
- Run the affected editions' `just morphe-check` or `just reseam-check`. Verify the bundle and patch an APK
  with the pinned CLI using `just morphe-patch <apk>` or `just reseam-patch <apk>`.
  Run the relevant [device checks](docs/dev/device-checks.md) in both editions for patch, behaviour or runtime
  changes, **logged in as well as logged out**.

## Test device

- Use `just device-guest` (`ANDROID_SERIAL=127.0.0.1:5601`) for fresh installs, comparisons and all checks except
  those that need the shared device's own login. It reuses a running guest. `just device-guest-remove` deletes only
  the guest and its data.
- `just device` (`ANDROID_SERIAL=127.0.0.1:5600`) is shared and persistent. Take turns. **Never uninstall, clear
  or log out of the owner's apps, or change anything on their accounts:** no posts, edits, votes, messages,
  subscriptions or settings. Only run `just device-reset` at the owner's explicit request.
  On a shared device, verify the Android guest user's ID with `adb shell pm list users`. Clear only that user's data with
  `adb shell pm clear --user <guest-id> <package>`.
- **Always test with a real account, whatever app or service a patch is for.** This is imperative: patch, behaviour and
  runtime changes to an app with a login are not ready to merge until they are tested logged in.
  - The owner keeps accounts just for this. Use them without asking, new logins on the guest, and change nothing on
    them either. Each has `username` and `password` files in
    `${XDG_DATA_HOME:-~/.local/share}/apk-patches/accounts/<service>-test/`, outside Git, such as `reddit-test/`.
  - Look there before you call anything untested for lack of a login. If a service has no account there, ask the owner
    for one through a private prompt and store it the same way, the directory with mode 700 and the files with 600.
  - **Sign rif and Sync in with `just device-login rif` or `sync`**, on the guest, signed out. Reddit refuses its password
    form when a script fills it in, so never do that: repeated refusals can lock the account. The command uses the web
    session saved in `reddit-test/web-session.json`, after which Reddit only asks to allow access. The rest is the app's
    own login. Don't touch the guest through scrcpy meanwhile: Android restarts when both tap at once.
  - When the command says the session has ended, about every six months, ask the owner to log in to rif on the guest
    through scrcpy, and run `just device-login-save` while rif is still open. Logging that session out ends it too.
  - Enter any other credentials only when the owner supplies them through a private prompt. Pass all credentials through
    standard input and keep them out of commands, logs and evidence.
- Preserve **Spoof client** options and verify the APK signing certificate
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
  and option keys per edition and the Reseam manifest ID. All else holds for every edition the app has, so a patch lands
  in all of them at once. If a note or known issue is about one edition only, its text says so.
- Write names, descriptions and option texts only there. When a text, default, version or option changes, update the
  catalog and run `uv run --no-project python scripts/catalog/render.py`. Commit the generated `docs/<app>.md`,
  Morphe's `<app>/Catalog.kt` and Reseam's `strings.xml` with the patch. Never edit those directly.
  Update README counts per edition for user-visible patches only.
- Generated names follow the catalog's ids: `Catalog.SPOOFCLIENT_CLIENTID` in Morphe, `spoofclient_clientid` in Reseam,
  `<App>PatchStrings.spoofclientClientid` in its Kotlin.
  Option defaults come from the constants in `behaviour/patch/`, versions from each edition's compatibility file, and
  patches off by default are set so in Reseam's Kotlin. The parity check compares them with the catalog.
- Use “Compatible version” for Reseam until every listed version has runtime evidence.

## Behaviour and runtime

Share pure Java and JUnit 4 tests in `behaviour/{app,patch}/<unit>/`, and Java the editions inject into apps in
`runtime/<unit>/`, where the unit is `common` for what both apps use, or `rifisfun` or `syncforreddit`. The builds take
each folder whole, so a new class needs no build change. Give it a package of its area, as `reddit.api`. When
extracting either, move its tests unchanged and remove both editions' copies in the same PR. Both toolchains must run
the tests.

- `behaviour/patch/` holds what one edition could get wrong unnoticed: options, long lists of places to change, texts,
  the rules for XML files, over `XmlNode`, which wraps each edition's own XML, and every member of the app a patch
  changes, calls or reads (see Patches). Bytecode edits stay in the editions, with any literal whose mistake already
  fails the patch.
- Behaviour uses Java types, `org.json` and already parsed DOM nodes. Only tests may parse XML with
  `javax.xml.parsers`.
- Runtime may use Android, compile-only OkHttp and app classes from `runtime/stubs/<app>/`, one stub set per app.
  It gets options and app callbacks as parameters or small interfaces.
- Neither uses `app.morphe` or `app.reseam`, `@Export`, Kotlin or patch options. Hooks reject `app.morphe.`,
  `app.reseam.` and `@Export` in their Java, any Kotlin file, and other imports in `behaviour/`.
- `facades/<app>/` is the injected Java that both editions' hooks call, in `app.edbfi.extension.<app>`: a class for each
  patch or shared hook, more for a large patch. Keep each method to one call of shared code. Mark what patches call or
  fill in with `@Export`, from which Reseam generates bindings. Morphe compiles against the copy in `facades/export/`
  and ships none of it. Declare a call of the app, or an option's value, as a static `native` method that the patch
  fills in. Pass what the hook has at hand as a parameter. If one patcher ever needs facades of its own, copy the folder
  into its edition.
- Patched apps support Android 7.0 (API 24) or later in both editions: Reseam compiles its extensions for API 24, and
  Morphe signs only for it. Morphe still builds and lints against each app's own minimum (21 for rif, 23 for Sync), so
  shared app code must keep to API 21.
- Patch-time code may use Java 17. In `behaviour/patch/xml/`, `nodes` is the interface, which Reseam's
  `shared/app/patch/` holds for both apps, and `dom` wraps a DOM, for Morphe's patches and Reseam's tests.

## Patches

Give each named patch a unique imperative name within its app and a third-person description. In both editions, put it
in the folder `<area>/<id>/` of its catalog entry, so a change to one finds the other. Declare the app, package and
supported versions. Expose patches, keep helpers internal and let each patch add its own part to a shared
hook: no switches at runtime.

Both apps are discontinued, so the patches support one build of each: its last. Name a member of the app by what that
build calls it, once for both editions, as an `AppMethod` or `AppField` in `behaviour/patch/<app>/` (such as
`RifMembers`). Say there what it does, and give a method the strongest proof that holds whatever other
patches changed: literals it loads, else its class's source file or literals, or a name R8 kept. Both editions check that
whenever they look one up. Another build would need tables of its own.

Hook where one call, or one instruction in place of another, is enough, and let shared Java decide the rest.
**Find every place in a method uniquely and check what each edit relies on.**
A change that only restructures patches must leave the patched apps the same, with all patches and with each one alone:
every file, or at least every class member where only the layout of the DEX files differs.

Keep each edition's Gradle wrapper, build, scripts, tests and `recipes.just` together under `ecosystems/`.
Before changing an edition, check upstream stable CLI, plugin and patcher or SDK releases. Use the latest
stable CLI and compatible stable tools. Update pins, checksums, release scripts and install guides together.
Paths in the Morphe and Reseam sections are relative to each edition unless stated otherwise.

## Morphe (`ecosystems/morphe/`)

- Use the pinned Patcher API. Check `software.morphe.patches` in `settings.gradle.kts`, desktop CLI and SHA-256
  in `recipes.just` and `morphe-patcher` in `gradle/libs.versions.toml`. Pin the newest patcher supported by
  both stable Manager and desktop. Gradle uses JDK 25. Keep patch class files at Java 17 or older for Manager.
- Use `catalogPatch(Catalog.<ID>)` with `execute {}` and the app's `Compatibility` with tested versions in `targets`.
  Morphe saves selections by patch name and options by key. Keep both stable.
- Get a member with `mutable()` to change it, `smali()` to name it in code and `callOf()` to find its calls. Find a place
  in a method, other than its start, with `only`, the one run of instructions its filters describe, or with `each`,
  whose number of runs the patch checks unless any will do.
  A failed patch stops the run and no app is written, unless someone turns on “Continue on error” in Morphe desktop
  (`--continue-on-error` in its CLI), so keep each check beside its edit. An edit moves the instructions after it: look
  up all a patch needs of a method first, then edit it from its end.
- Change methods with the helpers in `shared/`: `insert`, or `insertOnEveryPath` where branches land, `replace`,
  `replaceBody`, `newMethod` and `alwaysReturn`, and `pass`, `returnIf` and `returnUnless` for the usual hooks. They
  check branches, registers and every extension method the code calls, then make the change. Use `replaceBody` only for a
  method no other patch changes.
  Before Morphe's own `removeInstructions`, check for branches to what goes, unless they may land on what follows.
  Morphe alone quietly rewrites code whose registers don't fit.
- Bundles share a class loader. Use `patches/src/main/resources/edbfi/<app>/<feature>/` and name the extension
  `extensions/edbfi/<app>.mpe`.
- `extensions/<app>/` builds the shared facades and what they call. Call only facades from smali, so R8 follows their
  references. Name a method as `facade("Imgur")["cover"]`: the signature comes from the extension. Patching doesn't
  check the types a hook passes, so after changing a facade's parameters, check each patch that calls it. Fill in their
  `native` methods with `fillStandIn`, given the member when that is all they call. Keep stubs compile-only, share
  ProGuard rules and exclude kotlin-stdlib at runtime. Stub modules compile `runtime/stubs/<app>/` and `facades/export/`.

## Reseam (`ecosystems/reseam/`)

- Match the `app.reseam.workspace` plugin in `settings.gradle.kts` to the CLI in `recipes.just`. Update
  `scripts/reseam-release.sh`, the arm64 example and [SDK guide link](https://github.com/Reseam/reseam/tree/v1.7.0/docs)
  with the pin.
- Define public top-level patch `val`s in `apps/<app>/patch/`. The Kotlin package and property form the manifest ID.
  Keep both stable. Use unnamed patches for dependencies, the generated `strings.xml` through `<App>PatchStrings`
  and `compatibleWith` for package and version. Get a member with `target()`, and use the SDK's points and typed code
  blocks on it.
- Reseam undoes everything a failed patch changed, so keep each check beside its edit: no pass that resolves targets
  first. Where an edit changes what a later target is found by, do the later one first.
- Call the facades through generated bindings and fill in their `native` methods with `implement`. Reseam adds an
  extension module to the app as one DEX file once a patch uses it, so there are three: `shared/common/` for what both
  apps use, from `behaviour/app/common/` and `runtime/common/`, and `apps/<app>/extensions/app/` for the rest. Keep what
  only one app uses out of `common`: a change there changes the update fingerprints of both apps' patches. App
  extensions take `shared:common` as `compileOnly` and compile `facades/<app>/`. Their `stubs` source set, which is
  never dexed, points at `runtime/stubs/<app>/`. A patch module adds `shared:common` to `reseamExtensions` only to call
  an export of its own.
- Set `JAVA_HOME` to a native JDK 17 for Gradle. On arm64 Linux the CLI needs QEMU and an x64 JVM, or supply
  a compatible executable via `RESEAM_BIN`. For direct calls from the repository root on arm64 Linux, run

  ```sh
  export RESEAM_X64_BIN="$(just _reseam-cli)"
  export RESEAM_X64_JAVA_HOME="${RESEAM_X64_BIN%/reseam-1.7.0/reseam}/temurin-17-x64"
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

- Use Conventional Commits through a PR with DCO sign-off (`git commit -s`). Scope app patches to `<ecosystem>-<app>`,
  whole editions to `morphe` or `reseam`, otherwise use `behaviour`, `runtime`, `facades`, `catalog`, `ci`, `device`,
  `rea` or `docs`. Add `SPDX-License-Identifier: AGPL-3.0-or-later` to new source files. Never copy other patch
  repositories' source.
- Use `!` for changes requiring user action, including removed or renamed patches or options and dropped app versions.
  Bump both bundles from all commits since the last tag. Breaking changes take a major bump (minor on `0.y.z`),
  `feat` a minor and `fix` or `perf` a patch. Release from main as `vX.Y.Z`. Never move, delete or reuse tags.
- Require green CI on the tagged commit before signing both bundles with the same Ed25519 publisher key.
  Verify `keys/morphe-signing.pub` and `keys/reseam-signing.pub` at the tag.
  Keep `scripts/release-virustotal.sh` in place for edbfi-ci.
- The ML-DSA-87 release key, shared with EasyHDR and game-mods, also signs both bundles. Signing secrets live in the
  `release` environment, which only `v*` tags can use. `keys/release-signing.asc` verifies releases up to v0.6.0.
- The [release workflow](.github/workflows/release.yml) owns `patches-bundle.json`. Never edit it by hand.
  During Morphe key rotation the feed keeps the old key until a release publishes the new one.
  Keep the archived v0.4.0 ReVanced feed attachment until v1.0.0.
