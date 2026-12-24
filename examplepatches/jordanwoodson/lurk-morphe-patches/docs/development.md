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
At most three builds run at a time on the machine (`VERIFY_MAX_BUILDS`); `bin/build` waits for its turn and says so.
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
`bin/verify-hooks <app> <patched.apk>` checks the injected calls, the settings against the stored registry (a changed default fails)
and the “What’s new” lines. After adding or changing a setting, patch with every patch and run `python3 tests/shared/test_settings.py --update <patched.apk>`.
`tests/shared/test_register_flow.py` checks that hooks only overwrite registers nothing reads later. `bin/test-<app> <patched.apk>` runs the app’s probes on Android.
`bin/test-single-patches <app>` applies every patch alone, as someone who picks one in Manager does, and checks each APK
with `bin/verify-hooks`. All of Rumble's take about six minutes with `--jobs=6`, Kick's seven with 5 and Twitch's 20 with 4. Name patches to try only those.
[Host dependencies and test commands](../tests/README.md)

`bin/emu` runs Android 17 QPR2 with 16 KB memory pages, the image `sdkmanager 'system-images;android-37.2;google_apis_ps16k;x86_64'` installs.
`EMU_IMAGE` names another installed image for a new emulator. An emulator made with an image that is gone doesn't start: `bin/emu wipe` makes it anew.

Emulator installs prefer a stored x86_64 build. Save a prepared state with `bin/emu save NAME` and return to it with `bin/emu load NAME`.
`bin/emu` renders on the GPU when the headless X server on `:99` is usable, otherwise on the CPU (`EMU_GPU=host|swangle_indirect` picks one). A saved state starts on the renderer it was saved with.
Use `bin/emu --port 5582 start` and `ANDROID_SERIAL=emulator-5582` for a second device.
`bin/ui --help` lists taps, text search, links, screenshots and other actions.

`bin/emu --fold start` boots a foldable with the Pixel 11 Pro Fold's screens on port 5590 (`ANDROID_SERIAL=emulator-5590`).
`bin/emu --fold posture open|half|closed` moves the hinge and `bin/emu --fold rotate 0|90|180|270` turns the device.
Half open at `rotate 90` is tabletop. The shared `Fold` and `Tabletop` extension classes do the work for **Tabletop mode**;
an app's patch only makes the app use its stacked layout and names its player view.

### Testing on a phone

Use a phone for what an emulator can't show: arm64 code, real ads, a signed-in account, speed.
On Jordan's machine the phone is shared, so take it first (`~/projects/android/AGENTS.md` has the rules):

```sh
export ANDROID_SERIAL=$(android-phone lease --for "Lurk: Rumble player")
apk=$(bin/patch rumble --no-build --abi=arm64-v8a -- -e "Clone app" -e "Rename app" | tail -1)
android-phone install "$apk"
bin/test-rumble "$apk"
android-phone release
```

- The scripts and `bin/ui` use the device in `ANDROID_SERIAL`. Without it they use `bin/emu`'s first emulator, `emulator-5580`.
- **Clone app** gives the build the package name `<package>.lurk`, so it installs beside the real app with its own data and
  sign-in. Pass the clone's package name to `bin/ui`. Uninstall it when you are done. Without it the build only installs over
  an app signed with the same key; the store's app has to be uninstalled first, which deletes its data.
- The probes run as the shell user and need no root. Opening Lurk settings with `bin/ui lurk` and reading or
  writing `shared_prefs/lurk_settings.xml` do. On a phone without root, long-press the app icon and tap **Lurk settings**, and turn
  on **Advanced › Debug logging** there to follow the `lurk` tag with `bin/ui log`.
- A root mount install needs root as well. Check it on an emulator, as below.

### Root mount install

A root manager installs the stock app and mounts the patched APK over it. Android keeps the stock manifest, so there is no
Lurk activity, launcher shortcut or icon choice, and Lurk settings open as a dialog over the app (`SettingsDialog`). On an emulator:

```sh
# In a folder with the unpacked stock .apkm; for Kick also split_config.en.apk.
adb install-multiple base.apk split_config.x86_64.apk split_config.xxhdpi.apk
adb push "$apk" /data/local/tmp/patched.apk
adb shell su 0 sh -s <<'SH'
base=$(pm path com.rumble.battles | sed -n 's/^package:\(.*base.apk\)$/\1/p')
mkdir -p /data/adb/lurk && mv /data/local/tmp/patched.apk /data/adb/lurk/rumble.apk
chown system:system /data/adb/lurk/rumble.apk && chmod 644 /data/adb/lurk/rumble.apk
chcon u:object_r:apk_data_file:s0 /data/adb/lurk/rumble.apk
nsenter -t 1 -m -- mount -o bind /data/adb/lurk/rumble.apk "$base"
am force-stop com.rumble.battles
SH
```

A reboot takes the mount away. Before installing the app again, take it away with `nsenter -t 1 -m -- umount "$base"`.
Open the settings, scroll, search, and change the theme with `adb shell cmd uimode night yes`: they have to come back at the same place.

### Crashes, a locked device and proxies

- Three crashes within a minute of starting pause Lurk, and the next start says so. Crash the app's own process with
  `adb shell am crash <pid>`, and wait until it is gone. With the package name instead, Android also crashes the WebView's
  process, and Chromium then ends the app with a native crash, which isn't counted.
- A push message can start the app before the first unlock after a restart. Set a PIN with `adb shell locksettings set-pin 1234`,
  reboot, and start the messaging service with `cmd deviceidle tempwhitelist <package>` and `su 0 am startservice`. Kick runs with
  Lurk's defaults until the unlock and with your settings after it. Rumble 3.26.0 and Twitch 32.5.0 crash there without Lurk too,
  and Lurk doesn't count those crashes.
- `bin/test-proxy <Twitch APK>` checks Lurk's own requests behind HTTP and SOCKS proxies. To try the app behind one, run
  `tests/shared/proxy_server.py`, `adb reverse` the port it prints for `http` and set `adb shell settings put global http_proxy 127.0.0.1:<port>`.
  Android has no such setting for SOCKS.

## Version bumps

1. Store the new APK and run `bin/bump <app> <version> [file]`. For a changed Hermes bundle, use `--pin` to update the hash. Check its bytecode version before reusing the compiler.
2. Fix failed matches and repeat the run. It checks every patch, hooks, fingerprint strings, probe references and the Manager download link. Logs are in `$MORPHE_WORK/bump/<app>-<version>/`. Exercise any patch-time options separately.
3. Run the probes and open the app. For Twitch, also run `bin/test-twitch-structure <patched.apk>`, which checks the decoded APK without a device. Once APKMirror lists the stable version and `bin/manager-link <app> <version>` passes, update `targets` in `shared/Constants.kt`, refresh the fingerprint list and update the README’s tested variant.
4. Commit as `bump(<app>): support <App> <version>`. Until the download link works, keep the bump on a branch.

## Releasing

Push conventional commits to `dev`. Features produce minor releases. Fixes, performance changes, reverts and app bumps produce patch releases. Breaking changes produce major releases.
`dev` publishes pre-releases. Merge `dev` into `main` with a merge commit for a stable release.

The workflow has two jobs. **Build** runs host checks, builds the bundle and generates the changelog, catalog and README patch list, without permission to change the repository.
**Publish** runs no build: it commits those files, tags the release, publishes the bundle and merges a stable release back into `dev`. Locally the two halves are `release.py --build-to DIR` and `--publish-from DIR`.
The app’s lines of the changelog go into the bundle: Lurk settings show them once after an update, and under **What’s new**.
Write `feat` and `fix` subjects for the people who will read them there. Preview the notes with `python3 .github/scripts/release.py --dry-run --branch dev`.

## Dependencies

`bin/morphe-versions` compares the pinned Morphe tools with published versions. Gradle dependencies are in `gradle/libs.versions.toml`.
The `morphe-patcher` pin sets the oldest Morphe Manager that can use the bundle: a Manager with an older patcher asks for an update instead.
Patcher 2.9.0 needs Manager 2.11.0. Before raising the pin, check which patcher the stable Manager has (`gradle/libs.versions.toml` in [morphe-manager](https://github.com/MorpheApp/morphe-manager)), leave people time to update, and change the Manager version in the README.
Raise `morphe-patcher`, `smali` and `morphe-patches-library` together, with the patcher and smali versions of the library’s own catalog. Another smali version fails the build with “Classpath type already present”.
After an update, patch each app with every patch before and after it and compare the APKs.
The Hermes compiler versions are pinned in `mise.toml` and both build workflows. Their checksums are in `bin/lib/compile-hermes.py`.
Kick’s compile-only OkHttp dependency follows the version shipped by Kick.
