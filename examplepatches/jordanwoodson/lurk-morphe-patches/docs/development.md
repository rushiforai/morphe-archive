# Development

## Setup

Use JDK 21 or later, the Android SDK with platform 36 and build-tools, and [mise](https://mise.jdx.dev).
Set `ANDROID_HOME`. The build needs GitHub Packages access for Morphe’s Gradle plugin.

```sh
gh auth refresh -h github.com -s read:packages
bin/bootstrap
bin/build
```

For unattended builds, set `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties` (mode 600) using a classic token with `read:packages`.

## Getting APKs

Use **APKMirror, Google Play or Uptodown only**. Download an APK or bundle from APKMirror or Uptodown, then run `bin/apk-add <file>`.
It checks the package and signatures before storing it in `apks/<app>/<version>/`. Use `bin/apk-info <app>` to see the versions and architectures you have.

For Google Play, configure `email` and `aas_token` under `[google]` in `~/.config/apkeep/apkeep.ini`, then run `bin/apk-fetch <app>`.
[apkeep setup](https://github.com/EFForg/apkeep/blob/master/USAGE-google-play.md)

## Workflow

```sh
bin/scan twitch
bin/decompile twitch
bin/emu start
bin/patch twitch --install=emulator-5580
bin/ui launch twitch
bin/ui tree
bin/ui lurk twitch
bin/ui log --dump
```

After a build, reuse the bundle with `bin/patch twitch --no-build`. To test one patch, pass Morphe options after `--`,
for example `bin/patch twitch --no-build -- --exclusive -e "Disable analytics"`.

Decompiled code, patched APKs, logs and emulators go in `$MORPHE_WORK` (default `~/build/lurk-morphe-patches/`).
Worktrees share APKs, tools and decompiled sources. Each writes its own outputs under `worktrees/<name>/`.
Keep the signing keystore in `~/.local/share/morphe/` to install future updates over your patched app.

## Writing a patch

| Location | Contents |
| --- | --- |
| `patches/src/main/kotlin/io/github/jordanwoodson/patches/<app>/<feature>/` | Patch declaration and fingerprints |
| `<app>/shared/Constants.kt` | Package, signing certificate and supported versions |
| `patches/.../shared/apps/` | Common settings, launcher icon, clone, app name and permissions patches |
| `extensions/shared/` | Java code loaded by patched apps, including Lurk settings |
| `tests/<app>/` | Output checks, Android probes and expected hooks |

- Call `compatibleWith(COMPATIBILITY_<APP>)`. Match whole strings, signatures and instructions. Record any obfuscated names used by probes in `assets/lurk/locators.json` through the app’s match helper or `Locators.record`.
- Insert smali with the checked helpers in `shared/Smali.kt`. Use `addInstructionsWithLabels` for local labels, `invokeStatic()` for calls and `argumentRegister(i)` for parameters. Guard four-bit operands with `requireLowRegisters()`.
- Register switches and choices on the app’s settings screen. Use the app’s original behavior when a key is missing or Lurk is paused. Preserve existing keys, defaults and restart flags.
- Use `LurkHttp` for extension requests so app cookies stay out of them. Put channel, account and viewing details only in opt-in debug logs.
- For Kick and Twitch’s React Native code, use the shared Hermes helpers. `bin/decompile <app>` produces the disassembly. `bin/hermes-find <app> dis <function>` shows an individual function.
- After changing fingerprint strings, run `python3 tests/verify_fingerprint_strings.py --update` with the target APK stored. Add every injected extension call to the app’s `expected-hooks.txt`.
- Show text to people through `Strings.t` or `Strings.format` in the extension. After adding or changing a setting or a shown text, run `python3 tests/shared/test_strings.py --update` and translate the new entries. See [Translations](../CONTRIBUTING.md#translations).

[Contribution rules and switch defaults](../CONTRIBUTING.md#rules) · [Morphe API references](../bin/refs)

## Testing

Run `bin/test-host`, patch the target APK and exercise the setting on and off.
`bin/verify-hooks <app> <patched.apk>` checks the injected calls. `bin/test-<app> <patched.apk>` runs the app’s probes on Android.
[Host dependencies and test commands](../tests/README.md)

Emulator installs prefer a stored x86_64 build. Save a prepared state with `bin/emu save NAME` and return to it with `bin/emu load NAME`.
`bin/emu` renders on the GPU when the headless X server on `:99` is usable, otherwise on the CPU (`EMU_GPU=host|swangle_indirect` picks one). A saved state starts on the renderer it was saved with.
Use `bin/emu --port 5582 start` and `ANDROID_SERIAL=emulator-5582` for a second device.
`bin/ui --help` lists taps, text search, links, screenshots and other actions.

`bin/emu --fold start` boots a foldable with the Pixel 11 Pro Fold's screens on port 5590 (`ANDROID_SERIAL=emulator-5590`).
`bin/emu --fold posture open|half|closed` moves the hinge and `bin/emu --fold rotate 0|90|180|270` turns the device.
Half open at `rotate 90` is tabletop. The shared `Fold` and `Tabletop` extension classes do the work for **Tabletop mode**;
an app's patch only makes the app use its stacked layout and names its player view.

## Version bumps

1. Store the new APK and run `bin/bump <app> <version> [file]`. For a changed Hermes bundle, use `--pin` to update the hash. Check its bytecode version before reusing the compiler.
2. Fix failed matches and repeat the run. It checks every patch, hooks, fingerprint strings, probe references and the Manager download link. Logs are in `$MORPHE_WORK/bump/<app>-<version>/`. Exercise any patch-time options separately.
3. Run the probes and open the app. Once APKMirror lists the stable version and `bin/manager-link <app> <version>` passes, update `targets` in `shared/Constants.kt`, refresh the fingerprint list and update the README’s tested variant.
4. Commit as `bump(<app>): support <App> <version>`. Until the download link works, keep the bump on a branch.

## Releasing

Push conventional commits to `dev`. Features produce minor releases. Fixes, performance changes, reverts and app bumps produce patch releases. Breaking changes produce major releases.
`dev` publishes pre-releases. Merge `dev` into `main` with a merge commit for a stable release.

The workflow runs host checks, builds the bundle and generates the changelog, catalog and README patch list.
It also tags the release and publishes the bundle. Preview the notes with `python3 .github/scripts/release.py --dry-run --branch dev`.

## Dependencies

`bin/morphe-versions` compares the pinned Morphe tools with published versions. Gradle dependencies are in `gradle/libs.versions.toml`.
The Hermes compiler versions are pinned in `mise.toml` and both build workflows. Their checksums are in `bin/lib/compile-hermes.py`.
Kick’s compile-only OkHttp dependency follows the version shipped by Kick.
