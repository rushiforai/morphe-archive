# Development

The workspace side of the repo: building the bundle, getting apps, writing and testing a
patch, and how releases happen. The rules for contributions are in
[CONTRIBUTING.md](../CONTRIBUTING.md); the per-app pages next to this one say how each existing
patch works.

## Setup

```sh
bin/bootstrap
```

It checks the JDK (21+) and Android SDK (`ANDROID_HOME`, with platform 36 and build-tools),
installs jadx, apkeep, hermes-dec and uv through [mise](https://mise.jdx.dev) (`mise.toml`),
downloads Morphe Desktop and apktool into `tools/` with checksum checks, and checks GitHub
Packages access. Morphe's Gradle plugin is only published on GitHub Packages, so the build needs
a token with `read:packages`. `bin/build` borrows the `gh` CLI token; give it the scope once:

```sh
gh auth refresh -h github.com -s read:packages
```

For unattended builds (agents, a build server), put a classic token with `read:packages` in
`~/.gradle/gradle.properties` instead (`gpr.user`, `gpr.key`, mode 600): it doesn't depend on the
gh login, which loses the scope when it is renewed.

Everything regenerable (decompiled code, patched APKs, the emulator, logs) goes to
`$MORPHE_WORK`, default `~/build/lurk-morphe-patches/`. Set `MORPHE_WORK` to put it somewhere else.

A git worktree of the repo shares the main checkout's `apks/` and `tools/`, and gets a work directory of
its own without setting anything: `~/build/lurk-morphe-patches/worktrees/<worktree name>/`. Its patched
APKs (`out/`), bump results, compiled probes, test fixtures, screenshots and scratch files go there, so
two worktrees patching the same app version don't overwrite each other's builds. What is big and the
same for every checkout stays in one place and is linked in: each app's decompiled versions, the
reference repos, apktool's framework, the emulators (`avd/`) and `bin/hermes-find`'s tables.
`bin/decompile` takes a lock per app version, so two worktrees asking for the same one produce it once.
With `MORPHE_WORK` set, that directory is used as it is, for everything. Nothing prunes these
directories: `bin/patch`, `bin/bump` and `bin/decompile` say so when the disk runs low, and name the
directories of worktrees that no longer exist; delete those, and old `out/` APKs, by hand.

## Layout

| Path | What |
|---|---|
| `patches/src/main/kotlin/io/github/jordanwoodson/patches/<app>/` | Patches for one app, one folder per feature with `<Name>Patch.kt` and its `Fingerprints.kt`. `shared/Constants.kt` holds the app's package, target versions and pinned signing cert. |
| `patches/.../patches/shared/` | Code shared across apps: extension paths, the settings screen builders, and the helpers every patch inserts code with (`Smali.kt`, `Registers.kt`, `RegisterFlow.kt`, `Bridge.kt`, `Locators.kt`). |
| `patches/.../patches/shared/hermes/` | The Hermes bytecode layer of the React Native apps (Twitch, Kick): `HermesBundle.kt` finds code in a bundle and registers checked, equal-length edits; `HermesFormat.kt` has what differs between bytecode versions. Each app's `shared/Hermes.kt` names its version and bundle. |
| `patches/.../patches/shared/apps/` | The patches every app has (its hidden settings patch and React Native bundle loader, Lurk icon, Clone app, Change app name, Remove tracking permissions), built from one `LurkApp` per app in `Apps.kt`. The app's folder still declares each of them with its name, description and default; what differs between apps is a `LurkApp` field or a builder parameter. |
| `extensions/shared/` | Java injected into patched apps (`extensions/shared.mpe`): the Lurk settings screen, `Logger` (tag `lurk`), per-app helpers under `twitch/` and `kick/`. Add `extensions/<app>/` when an app needs its own module. |
| `tests/<app>/` | Output checks and on-device probes, run through `bin/test-<app>*`. See [Testing](#testing). |
| `docs/<app>.md` | Per-app notes: what each patch hooks, how it was found, how it was tested. |
| `assets/icon.png` | The Lurk icon at full size (1254 px): the hooded figure in mint `#39F8AE` on navy `#080D1B`. `patches-bundle.png` is a 512 px copy, which Manager shows for this source. |
| `assets/readme-hero.png`, `assets/readme-hero-light.png` | The README header (1600×400): the figure, the "Lurk" wordmark, the tagline and the three app icons, on navy for GitHub's dark theme and on white for the light one (a `<picture>` element picks one). |
| `assets/social-preview.png` | The same elements at 1280×640 for link previews. GitHub doesn't read it from the repository: upload it by hand under the repository's **Settings › General › Social preview** whenever it changes. |
| `assets/wordmark.svg` | "Lurk" in mint as outlines (DejaVu Sans Bold, letter-spaced 0.02 em), for places that need the name without the figure. |
| `assets/screenshots/<app>-settings.png` | The Lurk settings screen of each patched app, shown in the README's Screenshots section. |
| `assets/<app>-icon.png` | An app's Lurk launcher artwork, flattened to its two colors. `bin/app-icon` turns it into `patches/src/main/resources/<app>/icon/` (adaptive icon, vector logo, legacy `.webp`), which the app's icon patch copies in. |
| `assets/<app>-icon-round.webp` | The README patch-list icon for apps whose icon patch recolors Rumble's Lurk logo while patching instead of shipping its own (`twitch`, `kick`). |
| `apks/<app>/<version>/` | Original APKs, added with `bin/apk-add`. Not committed. |
| `tools/` | Downloaded jars and the Exodus tracker list. Not committed. |
| `$MORPHE_WORK` (`~/build/lurk-morphe-patches/`) | Decompiled code, patched APKs, the test emulator, reference repos, test output. Regenerable. |
| `~/.local/share/morphe/` | Morphe Desktop data, including the signing keystore. Keep it: updates only install over a patched app signed with the same key. |

Apps known to the workspace are the folders with a `shared/Constants.kt`: `twitch`, `kick`,
`rumble`. Add another with `bin/new-app <slug> "<Launcher name>" <package> [0xRRGGBB]`.

## Getting APKs

Only from **APKMirror**, **Google Play** or **Uptodown**. No other mirrors.

- APKMirror or Uptodown: download in a browser, then `bin/apk-add ~/Downloads/<file>`.
- Google Play: `bin/apk-fetch <app>` (latest version only). It needs a Google account token in
  `~/.config/apkeep/apkeep.ini`:

  ```ini
  [google]
  email = someone@gmail.com
  aas_token = aas_et/...
  ```

  Get the AAS token once with `apkeep -e <email> --oauth-token <oauth2_4/...>`, following
  [apkeep's Google Play guide](https://github.com/EFForg/apkeep/blob/master/USAGE-google-play.md).
  Use a spare account.

`bin/apk-add` reads the package and version from the base APK's manifest, checks the base APK's
signature, and compares the signing cert with the one pinned in the app's `Constants.kt`. It pins the
cert on an app's first APK and refuses a mismatch after that. Every split APK of a bundle has to verify
with the base APK's cert as well, and a bundle whose own metadata (`info.json`, `manifest.json`, which no
signature covers) names another package or version than its base APK is refused. Files land in
`apks/<app>/<version>/`.

Several variants of one version can sit side by side, and should: the phone's arm64-v8a build and
an x86_64 (or universal) one for the emulator. The patches change dex, Hermes and resources, not
native code, so a result on the x86_64 variant holds for the arm64 one. `bin/apk-info <app>` lists
each stored file's ABIs and splits; `bin/patch --abi=x86_64` picks a variant, and an install to an
`emulator-*` serial picks x86_64 by itself. Without such a variant the emulator runs ARM code
through its translation layer (slow, and Kick then needs the native-library workaround in
[kick.md](kick.md)). The smaller the variant, the faster every patch and install: Twitch's
all-ABI bundle patches to a 300 MB APK, a one-ABI one-density build to about 120 MB.

All three apps ship on APKMirror as `.apkm` bundles. Kick is React Native: most of its logic is
Hermes bytecode in `assets/index.android.bundle`. Patch it with `hermesPatch` from
morphe-patches-library (already a dependency); its native side (dex) patches like any other app.
Twitch has a React Native bundle too, next to its native code.

Both go through one class, `patches/shared/hermes/HermesBundle.kt`: it parses the bundle, finds code
(by function name, by the properties a function reads and the strings it loads, by runs of decoded
instructions with register flow, by byte patterns with `??` wildcards), registers equal-length edits
and writes the manifest the app's runtime loader switches them with. Every edit of a function's code
passes its `requireSafeEdit`: the edit starts and ends on instructions, the replacement decodes to
whole instructions, and no jump, switch case or exception range leads into the changed bytes. What
differs between Twitch's Hermes v98 and Kick's v99 is in `HermesFormat.kt` beside it: the opcode
numbering with the instruction lengths, and the size of the large function header. `HermesOp` names
the instructions in v99's numbers; a decoded instruction's `op` is its `HermesOp` whatever the
version, and `format.opcode(op)` is the byte a version writes for one. Each app's `shared/Hermes.kt`
is its side of it: a `HermesBundle` subclass that names the format and the one bundle the patches are
written for (`SOURCE_SHA256`), under the names the app's patches import. Twitch's also holds its one
append, the compiled delayed-moderation predicate. A third React Native app gets the same: a
`shared/Hermes.kt` with its format and hash, and a format in `HermesFormat.kt` when its bytecode
version is a new one.

## Workflow

```sh
bin/scan rumble          # tracker SDKs (Exodus Privacy signatures) and URL hosts in the app
bin/decompile rumble     # jadx Java, apktool smali, Hermes disassembly → $MORPHE_WORK/rumble/<version>/
# write patches under patches/.../rumble/
bin/patch rumble         # build the bundle, patch the newest stored version → $MORPHE_WORK/out/
bin/emu start            # headless Android 16 emulator (emulator-5580), ~5 s from its last state
bin/patch rumble --no-build --install=emulator-5580      # seconds; --no-build reuses the bundle
bin/ui launch rumble     # or: bin/ui open https://rumble.com/c/... --app rumble
bin/ui tree              # the screen as text; bin/ui tap "Settings", bin/ui wait "Lurk"
bin/ui lurk rumble       # the Lurk settings screen (runtime switches, no re-patch)
bin/ui log --dump        # Logger output from patched code (tag lurk); without --dump it follows
bin/emu save rumble-home # keep this state; bin/emu start rumble-home boots into it in ~6 s
```

`bin/ui --help` lists the rest (find, swipe, type, key, stop, reset, apps, shot). It honors
`ANDROID_SERIAL`, and keeps the last screen it read per device, so `bin/ui tap '#12'` refers to the tree
of the device it is pointed at. `bin/emu --port 5582 start` runs a second emulator with its own AVD for
parallel work; `bin/emu --port 5582 serial` prints its serial for `--install=` and `ANDROID_SERIAL`.
Parallel work means one worktree per job, each with its emulator: a worktree has its own work directory
(see [Setup](#setup)), two jobs in one checkout share `out/` and the compiled probes.

- `bin/app-icon <app> <artwork.png>` regenerates an app's launcher icon from square two-color
  artwork (a flat logo on a flat background).
- `bin/patch` passes anything after `--` to Morphe Desktop, for example
  `bin/patch twitch -- --exclusive -e "Disable analytics"`.
  Each run copies the unchanged input into its own `$MORPHE_WORK/tmp/patch.*` directory:
  Morphe extracts APKM components beside its input even when given `-t`. Extraction and
  temporary files are removed on exit; the original upload and shared signing directory
  stay intact, and the output remains in `$MORPHE_WORK/out/`.
- `bin/refs` clones Morphe's own repos (patcher docs, patches library, official patches, the
  template) into `$MORPHE_WORK/refs/` for API reference.
- `bin/apk-info <file|app>` shows a file's package, version and signing cert, or an app's stored versions.
- `bin/bump`, `bin/hermes-pin`, `bin/hermes-find` and `bin/verify-hooks` move an app to a new version; see
  [Version bumps](#version-bumps). `bin/manager-link [app [version]]` shows where Morphe Manager's
  download button sends people for a version (every app's target without arguments).
- `bin/morphe-versions` compares the pinned Morphe artifacts with the published ones; see
  [Dependencies](#dependencies).

## Writing a patch

The [Rumble notes](rumble.md) are the gentlest introduction: each Rumble patch, what it changes,
how it finds its code without obfuscated names, and how it was tested. The
[Twitch](twitch.md) and [Kick](kick.md) pages cover the native, React Native and Hermes cases.

One folder per feature under the app, with the patch and its fingerprints:

```
patches/.../patches/rumble/
  shared/Constants.kt
  analytics/DisableAnalyticsPatch.kt
  analytics/Fingerprints.kt
```

```kotlin
@Suppress("unused")
val disableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics",
    description = "Stops the app from sending usage analytics.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)

    execute {
        SomeAnalyticsFingerprint.method.returnEarly()
    }
}
```

Fingerprints match on strings, signatures and instruction patterns rather than class names,
since R8 renames classes between versions. Each app's `shared/` folder has match helpers
(`Bytecode.kt`, and `Hermes.kt` for the shared Hermes class) that require exactly one match and throw a
`PatchException` otherwise, so a new app version fails to patch instead of patching the wrong method. Give each string in a
fingerprint's `strings` whole, never a prefix: Morphe Patcher 2.0 compares them exactly whenever a bundle built
for it is in the same run (Morphe Manager 2.x with Morphe Patches selected), even though Lurk's bundle and
Morphe Desktop 1.18 still match a part. `tests/verify_fingerprint_strings.py` (in `bin/test-host`) checks them
against the stored APK of each target version, and in CI, which has no APK, against the strings recorded in
`tests/<app>/fingerprint-strings.json`: after adding or changing a fingerprint string, run it with `--update`
and commit that file with the change. See the patcher docs in
`$MORPHE_WORK/refs/morphe-patcher/docs/` (after `bin/refs`) and the
[fingerprinting guide](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md).

Patches with runtime behavior depend on the app's settings patch and register their switches
and choices on the app's `SettingsScreen` (`patches/.../shared/settings/Settings.kt`) at the end of
`execute`. A key can be registered once, and a setting's `parent` must be a top-level setting of the
same section (under a switch, it applies only while the switch is on). The settings patch writes the registrations as JSON into the extension, and the Lurk
settings activity (`extensions/shared/.../settings/`) builds its screen from that: only the
included patches' settings, grouped by section, with search, Pause Lurk, export and import, a bug
report link and a restart bar for `restart = true` settings. It is plain framework Java: views and
drawables made in code, no resources, AppCompat or Kotlin. The screen itself is `SettingsScreen`; `SettingsActivity`
hosts it, and where the installed app's manifest doesn't have that activity (a root mount install keeps the
original app's manifest, so nothing a patch adds to it exists) `Settings.open` shows it as `SettingsDialog`, a
full-screen dialog over the app's own activity, with export and import through the clipboard since a dialog gets
no file picker result. To see that path on the emulator: `adb shell su 0 pm disable <package>/<SettingsActivity>`
and open Lurk from the app's own menu. Injected code reads a value with
`Settings.isEnabled(key)` or `getInt(key)`. Lurk fails closed: a key that isn't registered reads
as off (a choice as 0), and so does every key if the registry can't be read; Pause Lurk turns
every switch off except those registered with `keepWhenPaused` (lockout protection such as Block
update prompts), and makes every choice and text read as 0 or "" for injected code, the same value
as for a patch that wasn't included, so write every hook to take that as the app's own behavior.
Only Lurk icon's App icon keeps its value while paused. The settings screen, exports and the
restart bar read the stored values (`Settings.storedString`), paused or not. Before the device's
first unlock after a restart Android refuses the preferences; `Settings` then reads defaults and
keeps nothing (`Settings.ready()` is false). Code that runs inside the app is plain Java in `extensions/shared/`, called
from injected smali; `Logger.d(...)` (tag `lurk`) is the quickest way to confirm a hook fires,
once Lurk settings > Advanced > Debug logging is on. `Logger.i`, `w` and `blocked` always write, so they
never carry what someone watches (a channel, a video, a position, an account): that goes in a `Logger.d`
line next to them. `tests/verify_log_privacy.py` (in `bin/test-host`) keeps a reviewed list of the
always-on calls and fails on a new one until it is added. A request the extension makes itself goes
through `LurkHttp` (`extensions/shared/.../LurkHttp.java`), never `HttpURLConnection` or `URL.openConnection`:
those use the process-wide `CookieHandler`, which the patched app may have pointed at its own cookie jar
(Twitch does), so the request would carry the app's cookies and keep the service's. `LurkHttp` has no cookie
jar; `tests/twitch/test_http.py` fails when extension code names the platform client.

Three things that bite: Morphe's inline smali compiler silently drops a line it rejects, most often a
non-range `invoke-*` or another four-bit form whose register is above v15 (the checked insertions below turn
that into a failed patch); a snippet that defines a label of its own must go in
through `addInstructionsWithLabels`, since plain `addInstructions` keeps the label's address relative to
the snippet, which only works at index 0 (`bin/verify-hooks` runs `tests/verify_branch_targets.py` to
catch the result, a class ART's verifier rejects); and the extension must not pull the Kotlin
standard library into the patched app (`extensions/shared/build.gradle.kts` excludes it).

### Rules that keep patches working across versions

[CONTRIBUTING.md](../CONTRIBUTING.md#rules) has the full list; these are the ones the tooling
relies on:

- **Injected smali**: insert it with `addInstructions`, `addInstruction`, `addInstructionsWithLabels`,
  `replaceInstruction` and `addInstructionsIfEnabled` from `patches/shared/Smali.kt` and
  `shared/settings/Settings.kt` (Twitch's patches import the same functions from `twitch/shared/`). They
  compile the smali, count the instructions that came out and fail the patch when a line is missing.
  Morphe's own functions of those names don't, and `tests/verify_smali_imports.py` (in `bin/test-host`)
  fails on an import of them.
- **Injected calls**: build them with `invokeStatic(method, registers...)` or
  `invoke(kind, method, registers...)` from `patches/shared/Registers.kt`. Below v16 they emit the
  plain form, above it the `/range` form, and they fail with a message when the registers aren't
  contiguous instead of emitting a call that would vanish. Guard any other four-bit form with
  `requireLowRegisters(what, registers...)` or `requireLowParameterRegisters(what)`, so a later app
  version that adds locals fails with a message that names the hook.
- **Parameters**: `argumentRegister(i)` is the register of the method's declared parameter `i` (0 is the
  first one in the signature), whether the method is static or not and however wide the parameters before
  it are; `argumentRegister(i, "Ljava/lang/String;")` also fails unless the parameter has that type.
  `thisRegister()` fails for a static method. Use them instead of a literal `pN`, which names another
  parameter once R8 makes the method static and still compiles. `parameterRegister(i)` counts as smali
  does (0 is `this` in an instance method) and is for code that walks the `p` registers; `localCount()` is
  the number of locals.
- **Registers a hook may use**: `patches/shared/RegisterFlow.kt` proves what a comment would only claim,
  under the same names in each app's `shared/Registers.kt`: `freeRegister` and `requireFreeRegister` (a
  local nothing reads again on any path), `requireKept` and `requireUnwritten` (a value is still in its
  register), `requireNoBranchTo` (nothing jumps past the inserted code), `lowParameters` (parameters
  copied below v16) and `fieldGetter` (the method is `iget-object; return-object` and nothing else).
  dexlib2's `Opcode.name` is the smali mnemonic (`add-int/2addr`), not the enum constant's name: compare
  it in lower case, or compare the `Opcode` itself.
- **Bridges**: `bridge(extensionClass, name, smali)` from `patches/shared/Bridge.kt` gives an empty
  extension stub a body that calls obfuscated app code. It checks every class, method and field the smali
  names against the app (`requireReferences`): the member must exist with that exact descriptor in the
  named class or one it inherits from, static or not as the instruction needs. A bridge to something the
  new app version dropped fails the patch instead of throwing `NoSuchMethodError` in the app.
- **Expected hooks**: each app's `tests/<app>/expected-hooks.txt` lists the extension methods its
  patches call (`Class.method`, `#` comments), under the setting key of the patch that injects them. Add
  new hooks to it; `bin/verify-hooks` checks a patched APK against it both ways: every listed hook of an
  included patch is called, and no extension method is called that the list doesn't have.
- **Locators**: each app's match helper (`twitchMatch`, `kickMatch`, Rumble's `single`) records the
  method a fingerprint matched as `<app>.match.<name>`: a named fingerprint object's name without
  "Fingerprint" in snake case (`rumble.match.count_formatter`), a composable's name, or for a fingerprint
  made in place the `what` it was matched with. Record any other obfuscated name a patch finds with
  `Locators.record("<app>.<patch>.<what>", typeOrMethod)` from `patches/shared/Locators.kt`. The app's
  settings patch writes them into the patched APK as `assets/lurk/locators.json`; probes look names up
  there instead of pinning R8's output.
- **Versions**: only `shared/Constants.kt` names app versions; everything else reads
  `COMPATIBILITY_<APP>.targets` (see [Version bumps](#version-bumps)).
- **Settings**: a new patch is selected by default with its switch off, except lockout protection,
  privacy that stays on the phone, nags and restoring expected behavior, and a same-named patch in
  another app takes the same defaults. Existing patches that differ (Twitch's older hiding patches, which
  are not selected by default and switched on once included, and a few same-named patches whose defaults
  differ between apps) keep the defaults they shipped with; [CONTRIBUTING.md](../CONTRIBUTING.md#rules)
  lists them. Patch-time-only changes (icon, name, clone, permissions) have no
  switch and say so. The exception is Lurk icon's App icon choice: the patch adds two launcher aliases of
  the launcher activity, one with Lurk's icon and one with the app's own, and the choice enables one and
  disables the other (`extensions/shared/.../settings/AppIcon.java`); on a root mount install, which keeps
  the original manifest, it does nothing. A settings key is never renamed: users' values are stored under it.

## Testing

Run `bin/test-host` for offline, APK-free checks with Python 3, Git, a JDK (21 recommended),
Chrome or Chromium, Node.js, the pinned Hermes compilers (`mise install`) and
`python3 -m pip install -r tests/requirements-host.txt`.
It honors `JAVA_HOME`, `CHROME` and `MORPHE_WORK`, runs all registered checks and fails if any check fails.
Both PR builds and release jobs require it before building or publishing. The suite runs the
extension's Twitch, Kick, Rumble and shared helpers on the JVM against small Android doubles, the
offline Kick chat page in headless Chrome, the Hermes compilers, the release script on local Git
fixtures, the patch tooling, and the source rules: no version literal outside `Constants.kt`, whole
fingerprint strings, Kick's update notice. See [tests/README.md](../tests/README.md)
for what each check covers and how to register another one.

Before each release build, `release.py` reruns the selected source's host gate after checkout,
including an older release being rebuilt for recovery. A missing or failed gate stops publication.

The other checks need a patched APK, decoded output or a Hermes bundle, and for the probes a device.
The workspace emulator is `emulator-5580`; every Android `bin/test-*` script uses it unless
`ANDROID_SERIAL` names another device, so a connected phone is never patched by accident.

```sh
bin/emu start
bin/patch twitch --install=emulator-5580
bash bin/test-twitch "$MORPHE_WORK/out/twitch-31.8.0-patched.apk"       # injected loader and settings
bash bin/test-twitch-privacy "$MORPHE_WORK/out/twitch-31.8.0-patched.apk"
```

- The emulator (`bin/emu`) is a headless Android 16 x86_64 image under KVM with 8 cores, 6 GB and
  a 720x1600 screen at 280 dpi; rendering is SwiftShader on the CPU, so fewer pixels mean faster
  frames and smaller screenshots. One AVD per port lives in `$MORPHE_WORK/avd/`; the profile is in
  `bin/emu` and is applied on start (changing it drops the AVD's snapshots).
- Snapshots: `bin/emu stop` saves the running state and the next `bin/emu start` restores it in about
  5 s; `bin/emu save NAME` keeps a prepared state (apps installed, signed in, on a channel) and
  `bin/emu start NAME` boots into it in about 6 s, discarding changes at stop, while `bin/emu load NAME`
  jumps back in 2 s without a restart. `bin/emu snapshots` lists them, `bin/emu delete NAME` removes
  one, `bin/emu wipe` starts over with a fresh AVD.
- The host renderer keeps about 400 MB for every app process that is killed, so a day of force-stops
  and relaunches adds up. `bin/emu status` shows QEMU's size; `bin/emu restart` releases it and keeps
  the state. On Linux the emulator runs under a 16 GB memory cap.
- `bin/test-<app>` and the other `bin/test-twitch-*` scripts compile a probe from `tests/<app>/`
  with the Android SDK, push it with the patched APK and run it with `app_process`, so the
  probe calls the app's real, patched methods on ART. Several accept `--compile-only`.
- Every patched APK carries `assets/lurk/locators.json`: the obfuscated classes and methods the
  patches matched, as a JSON object keyed `<app>.<patch>.<what>` (for example
  `rumble.settings.app_info_section`) with smali descriptors as values. A patch adds an entry with
  `Locators.record(...)` (`patches/shared/Locators.kt`); the app's settings patch writes the file
  after every other patch has finished. Probes read it from the APK's assets instead of pinning R8
  names, so they keep working when the app is rebuilt.
- `tests/<app>/verify_*.py` and `test_*.py` are standalone Python scripts: they diff stock and
  patched apktool output, decode Hermes bundles, or compile an extension helper against small
  stubs and run it on the JVM. Each docstring gives the usage. They honor `MORPHE_WORK` and
  `JAVA_HOME`.
- `bin/verify-hooks <app> <patched.apk>` checks that app code calls every extension method listed in
  `tests/<app>/expected-hooks.txt` whose patch the APK has, and that it calls no extension method the list
  doesn't have, through `tests/verify_extension_calls.py <patched.apk> --expected <list>` (which also takes
  `Class.method` names directly). The list has one `Class.method` per line: in groups headed `# always` or
  `# if <setting key> ...` for Twitch and Kick, after its setting keys for Rumble; other `#` lines are
  comments. Run it after adding a hook or patching a new app version: an injected call can vanish without an
  error (see [Writing a patch](#writing-a-patch)). Add the hook to the app's list in the same change; on a
  build with every patch (`bin/bump` makes one) a hook that is missing from the list fails the check.
  Both need `ANDROID_HOME` for `dexdump`.
- `bin/decompile <app>` decodes the stock APK; decode a patched one the same way for the Python
  checks: `java -jar tools/apktool_*.jar d -f -p "$MORPHE_WORK/apktool-framework" -o <dir> <patched.apk>`.

The per-app pages record which checks exist for each patch and what could not be verified
(signed-in flows, for example). When adding a patch, add a check where there is something
worth pinning, and say in the pull request what you ran.

## Version bumps

Each patch is written for one version of its app (the `targets` in `shared/Constants.kt`). Moving an
app to a new version is mostly finding what no longer matches.

Only target a version APKMirror lists as stable. Manager's download button asks Morphe's API
(`api.morphe.software/v2/web-search/<package>~<version>~<abi>`) and opens wherever it redirects, and the
API finds versions through APKMirror: for a Google Play release APKMirror hasn't posted yet it picks a beta
with the same number (Twitch 31.9.0 led to 31.9.0_BETA, a different build) or a web search (Rumble 3.22.0).
`bin/manager-link <app> <version>` follows the same redirects and passes only on APKMirror's release page of
that exact version (or an Uptodown build page); `bin/bump` runs it at the end. Until it passes, keep the
bump on a branch.

`bin/manager-link --newer [app]` looks the other way: it tries the likely version numbers after each target
and prints those Manager can already download. The API has no list of versions, so it is a guess at the
numbering (next patch, minor and major releases), not a complete answer. `version-watch.yml` runs it every
Monday and opens an issue for each version found. Morphe's API answers every lookup with a redirect, to a
web search for a version it doesn't know; when it answers anything else, `bin/manager-link` exits 2 and
the weekly run fails instead of reporting nothing.

```sh
bin/bump twitch 31.8.0 ~/Downloads/<file>.apkm   # store it (bin/apk-add), patch, sort the failures
bin/bump twitch 31.8.0 --pin                     # React Native apps: point the SHA gate at the new bundle
bin/hermes-find twitch 31.8.0 find '6f ?? ?? 01' # where a Hermes pattern went (see below)
```

- `bin/bump <app> <version> [file] [--pin] [--no-build]` stores the file if one is given, builds, and
  patches the new version with every patch enabled (the default-off ones too), Morphe's `-f` (ignore
  the targets) and `--continue-on-error`. It doesn't change `Constants.kt`. It runs five stages and ends
  with one summary line for each; it exits 1 when one says `FAIL`, while `check` (something to look at),
  `wait` and `skipped` leave it at 0:
  - **patches**: the failures grouped by cause: **SHA gate** (the React Native bundle isn't the one
    `Hermes.kt` pins, so every Hermes edit stops there), **Hermes pattern** (an edit found its byte
    pattern no times or more than once), **fingerprint, class or bytecode match**, and anything
    **other**. A patch that failed because a patch it depends on did is listed under that patch's
    cause. The patches that are off by default are enabled from Morphe Desktop's own listing; the stage
    stops when that listing fails, and fails when Morphe tried another number of patches than the
    bundle has for the app, so a run can't look clean after trying only the default selection.
  - **hooks**: `bin/verify-hooks` on the patched APK, once every patch applied.
  - **fingerprints**: `tests/verify_fingerprint_strings.py --version <version>`: every fingerprint string
    is a whole dex string of the new version.
  - **probes**: names the probes in `tests/<app>/` (and the class stubs in `bin/test-<app>*`) pin to R8's
    output. A class named where only a class can be (`Class.forName("r69")`, a smali descriptor, the
    fallback of a locator lookup whose key the patched APK doesn't record) fails the stage when the new
    version doesn't define it. The ones that are still defined are listed to look at, since R8 hands
    names out anew for each version, and so are locator keys the probes ask for that the APK doesn't
    have. A name a probe passes through a helper of its own reads like any other string: those are only
    found as classes the version the patches target (once `Constants.kt` names the new one, the stored
    version before it) defines and the new one doesn't, so when that version isn't stored the stage says
    it wasn't compared instead of guessing.
  - **manager link**: `bin/manager-link <app> <version>`; `wait` until Manager can download the version.

  The logs, Morphe's `result.json` and the summary land in `$MORPHE_WORK/bump/<app>-<version>/`, the
  patched APK in `$MORPHE_WORK/out/`.
- `bin/hermes-pin <app> [version] [--check]` prints the SHA-256 and Hermes bytecode version of a stored
  version's `assets/index.android.bundle` and rewrites `SOURCE_SHA256` in the app's `shared/Hermes.kt`
  (`--check` only compares). `bin/bump --pin` runs it first. A new hash only lets the Hermes edits run
  against the new bundle; whether they still match is what `bin/bump` then shows. When the bytecode
  version changes too, it says so: that needs a new parser and compiler family, not just a hash.
  `bin/apk-add` prints the bundle's hash when it stores a React Native app and says whether it is the
  pinned one.
- `bin/hermes-find <app> [version] <command>` searches a version's Hermes bundle next to its disassembly
  (`$MORPHE_WORK/<app>/<version>/hermes`, written by `bin/decompile`; a directory can be given instead of
  the app). It is how a Hermes edit that no longer matches is found again in the new version:
  - `find '<aa bb ?? cc>' [function]` lists the functions whose bytecode has the bytes (`??` is any
    byte) with the offset inside each, in the whole bundle or in one function;
  - `dis <function> [from [to]]` prints a function's disassembly between two body offsets;
  - `bytes <function> <from> <length>` prints the raw bytes there;
  - `str <text> [--exact]` gives the string ids of the strings containing a text;
  - `functions [text]` lists functions by name with their id, size and offset.

  A function is its id (`Function #<id>` in the disassembly) or its name when only one has it; offsets
  are hex, as the disassembly prints them. The usual round: `bytes` of what the edit matched in the old
  version, `??` where string and function ids sit (they shift between versions), `find` in the new one,
  then `dis` around the hit to confirm it is the same code. The function table is cached under
  `$MORPHE_WORK/hermes-find/`.
- Version strings live only in `shared/Constants.kt`. Code and messages that need the version read it
  from `COMPATIBILITY_<APP>.targets`; `tests/verify_version_literals.py` (part of `bin/test-host`) fails
  on a string literal like `"31.7.0"` anywhere else under `patches/src`.

One thing `bin/bump` doesn't show: a patch whose code only runs with an option set (Twitch's
*Playlist proxy* without its proxy URL) applies without matching anything, so patch it once more with
the option (`-e "<patch>" -O key=value` after `--`). The stock bundle's SHA-256 is written once, in
`Hermes.kt`; the tests read it from there.

When no stage fails and the manager link is `ok`: run the probes and the app itself, update the version
in `shared/Constants.kt`, run `python3 tests/verify_fingerprint_strings.py --update` (the committed
lists are per version), update the app's page under `docs/` and the APKMirror variant the README's
Install section names, and commit as `bump(<app>): support <App> <version>`.

## Releasing

- Work on the `dev` branch. Pushing `feat:` or `fix:` commits there makes `release.yml` publish a
  pre-release; `chore:` commits don't release but still build. Merge `dev` into `main` with a merge
  commit for a stable release; `open_pull_request.yml` keeps a `dev` → `main` PR open for that.
- Never squash or rebase that pull request. Either gives `main` dev's files under new commits, so dev's
  commits and pre-release tags, which the notes and the version come from, aren't in `main`.
  `release.py` notices (`main` has exactly the files of a dev commit it doesn't contain), fails the run
  before anything is published and prints the repair: one merge commit of that dev commit, which changes
  no file, after which the release runs as usual. Fast-forwarding `main` to `dev` is fine.
- `release.yml` runs `.github/scripts/release.py`. The version comes from the commits since the last
  release tag on the branch: `feat` is a minor release, `fix`, `perf`, `bump` and `revert` a patch, `feat!:` or a
  `BREAKING CHANGE:` footer a major one; `dev` adds `-dev.N`. `git revert`'s own subject
  (`Revert "fix(kick): ..."`) counts as a revert of that commit. A subject that is no conventional commit
  (`Fix(kick): ...`, `fix (kick): ...`, free text) releases nothing; the run lists those in a warning, so
  a typo in the type doesn't pass for "nothing to release". The script writes the generated files,
  builds the bundle, pushes the release commit and its tag together, then creates the GitHub release with
  the `.mpp`. If that last step fails, the next run (or "Run workflow" on the Release workflow) publishes
  the missing release. Recovery looks for the newest release commit of the branch's own kind, so a newer
  pre-release merged into `main`, or a stable release merged back into `dev`, doesn't hide it; a
  pre-release that a newer stable release already contains is left unpublished. A stable release is merged
  back into `dev`; reruns also finish a failed backmerge after successful publication, without publishing
  again or creating duplicate merges. Published asset outputs survive later failures so the workflow can
  still attest them. To preview the next release and its notes:
  `git fetch && python3 .github/scripts/release.py --dry-run --branch dev`.
- The release notes are the changelog entry, the GitHub release text and the description Manager shows
  (without commit links there). They group commits by app, from the scope, with everything else under
  "Shared", then by type: New Features, Updated App Support (`bump`), Bug Fixes, Improvements (`perf`),
  Reverts.
  A patch name in the subject is set in bold, and a subject that starts with `<Patch name>:` gets it as
  a label. Patch and app names are read from the sources, so new patches are recognized in the release
  that adds them.
- Moving an app to a new version is a `bump(<app>): support <App> <version>` commit (see
  [Version bumps](#version-bumps)). It publishes a patch release by itself: the target is the version
  Manager offers, so a new one is a change for users even when no patch changed.
- Release and backmerge commits carry no `[skip ci]` (they did up to v1.21.0): pushes made with the
  workflow's token start no workflow anyway, and GitHub skips every workflow for a branch whose tip
  carries the marker, which is what `main` got when `dev` was fast-forwarded or rebased onto it.
- Non-dry release runs require an index with no staged changes, including recovery of an older release.
  Commit or stash staged work first; the script rejects it before changing the checkout or publishing.
- Use semantic commit messages: `feat(twitch): ...`, `fix(kick): ...`, `bump(rumble): ...`, `chore: ...`.
  [CONTRIBUTING.md](../CONTRIBUTING.md#commit-messages) says how to write subjects that read well as
  release notes.
- Don't hand-edit generated files: `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`, or
  the patch list in `README.md` (written by `.github/scripts/generate_patches_readme.py`). Don't
  create releases or tags by hand.
- When patches are tested on a new app version, update that version in the app's `targets` in
  `shared/Constants.kt`; Manager links users to the version listed there, so do it only once
  `bin/manager-link <app> <version>` passes.

## Dependencies

What the build and the release pipeline pull in, and how each is kept honest:

| Dependency | Pinned by | Updated by |
|---|---|---|
| GitHub Actions in `.github/workflows/` | Commit SHA, with the release in a comment | Dependabot (monthly, into `dev`) |
| gson (`gradle/libs.versions.toml`) and the Gradle wrapper | Version (the wrapper's distribution by SHA-256 too) | Dependabot |
| Morphe's Gradle plugin (`settings.gradle.kts`), `morphe-patcher` and `morphe-patches-library` (`gradle/libs.versions.toml`) | Version | By hand. `bin/morphe-versions` lists the ones that are behind; `version-watch.yml` runs it weekly and keeps an issue |
| OkHttp (`gradle/libs.versions.toml`) | The version Kick ships | By hand, when Kick ships another one. Dependabot is told to ignore it |
| The host checks' Python package (`tests/requirements-host.txt`) | Exact version | Dependabot |
| Morphe Desktop and apktool (`bin/lib/common.sh`) | Version and SHA-256, checked by `bin/bootstrap` | By hand. `bin/morphe-versions` covers Morphe Desktop |
| jadx, apkeep, hermes-dec, uv (`mise.toml`) | Version | By hand |
| The two `hermes-compiler` npm packages (`mise.toml`, the workflows' `install_args`) | Version, and each platform's `hermesc` SHA-256 in `bin/lib/compile-hermes.py` | By hand, when an app moves to a new Hermes bytecode version |

Dependabot can't see the three Morphe artifacts: they are published only on GitHub Packages
(`maven.pkg.github.com/MorpheApp/registry`), which wants a token even to read, and `dependabot.yml`
gives it none. `bin/morphe-versions` reads the registry with the token the build uses and prints, for
each artifact and for Morphe Desktop, the pinned version, the newest one and the newest one with the same
major version. The bundle is built with the 1.x plugin, patcher and library and patched here with Morphe
Desktop 1.x, while Morphe publishes 2.x of all four; moving to a new major version is a migration (see the
fingerprint strings in [Writing a patch](#writing-a-patch)), not a version edit.

OkHttp is `compileOnly`: Kick's 7TV interceptor is compiled against it and runs on the copy inside Kick
(`okhttp/4.12.0` in Kick's dex strings), so the pinned version follows the app, not OkHttp's releases.

Dependabot doesn't read `mise.toml`. The Hermes compilers are pinned on purpose to the bytecode
versions the apps ship (98 for Twitch, 99 for Kick); a newer compiler is not an improvement unless the
app moved too. `compile-hermes.py` refuses a compiler binary whose SHA-256 differs from the pinned one,
so a changed package stops the build instead of compiling the bundle's runtime code. To move a family to
a new compiler version, update `mise.toml`, the `install_args` in both workflows and `VERSIONS` in
`compile-hermes.py`, then record the three new hashes (`hermesc/linux64-bin/hermesc`,
`hermesc/osx-bin/hermesc`, `hermesc/win64-bin/hermesc.exe` in the package from `mise where`) in
`COMPILER_SHA256` after checking the package came from the official `facebook/hermes` release.

Plugins resolve from the Gradle Plugin Portal, Google and Morphe's GitHub Packages registry only.
