# Development

## What you need

- Git
- JDK 17 or newer. The release workflow uses 21.
- The Android SDK with a platform and the build tools, and `ANDROID_HOME` set to its folder.
  Android Studio installs it to `%LOCALAPPDATA%\Android\Sdk` on Windows.
- Python 3, only to update the TDLib stub

No GitHub token is needed. The Morphe plugin, patcher and library come from the Gradle Plugin Portal and Maven Central.

## Commands

`scripts/dev.ps1` works with Windows PowerShell 5.1 and PowerShell 7. It calls Gradle and adb, which also work without it.

| Command                       | What it does                                                                   | Without the script                                   |
|-------------------------------|--------------------------------------------------------------------------------|------------------------------------------------------|
| `.\scripts\dev.ps1 doctor`    | Checks that everything above is installed                                      |                                                      |
| `.\scripts\dev.ps1 build`     | Builds `patches/build/libs/patches-*.mpp`                                      | `gradlew :patches:buildAndroid`                      |
| `.\scripts\dev.ps1 test`      | Runs the unit tests of the extension                                           | `gradlew :extensions:extension:testDebugUnitTest`    |
| `.\scripts\dev.ps1 download`  | Downloads the official APK from the GitHub release, and checks its SHA-256      |                                                      |
| `.\scripts\dev.ps1 patch`     | Applies the default patches to that APK, verifies and signs the result         | `gradlew :patches:patchApk -Papk=<file>`             |
| `.\scripts\dev.ps1 install`   | Installs the patched APK with adb                                              | `adb install -r <file>`                              |
| `.\scripts\dev.ps1 log`       | Shows the log of the extension and crashes of the app                          | `adb logcat`                                         |

`patch` can do a few more things:

- `-Apk <file>` uses another APK.
- `-Patches "Ghost mode,Reveal spoilers"` applies only these patches.
- `-Separately` applies every patch alone, also the ones that are not selected by default, which finds a patch that only works because another one is also applied.

Android does not install an app over one that is signed with another key. Uninstall the official Telegram X before the
first `install`. That removes its data, so make sure you can log in again. The key is saved in `.dev/`. Keep it, or you
must uninstall again.

`patch` turns on the validation of the patcher, so a fingerprint that matches more than one method is an error. It also
verifies all DEX files, and reports methods and fields of the app that the extension uses but that do not exist.

## Where things are

| Path                                       | What it has                                                                    |
|--------------------------------------------|--------------------------------------------------------------------------------|
| `patches/src/main/kotlin/.../telegramx/`   | The patches, with a folder for each topic. Fingerprints are next to the patch. |
| `patches/src/main/kotlin/.../misc/`        | What other patches depend on: the extension, settings and TDLib hook           |
| `extensions/extension/src/main/java/`      | The code that is added to the app                                              |
| `extensions/extension/stub/`               | Classes of the app the extension uses. Only for the compiler.                  |
| `extensions/extension/src/test/java/`      | Unit tests                                                                     |
| `patches/src/test/kotlin/util/PatchApk.kt` | The code of the `patchApk` task                                                |

## Adding a feature

1. Look if TDLib is enough. Most features only need to change a request, a result or an update, and then no code of the
   app must be found. See [How the Telegram X patches work](telegram-x.md).
2. Write the feature as an extension class. Catch exceptions in code that the app calls, and log them with
   `Logger.printException`, so a problem never crashes the app.
3. Add a setting to `Settings.java`, and its key to `LowMistSettingsFragment.java`. It should be off by default if it
   changes how the app looks or works, or what others see.
4. Write the patch. It calls `addSetting` with the texts of the setting, and only injects calls to the extension.
5. Run `test` and `patch`, and then try it on a device.

Rules for fingerprints:

- Never use an obfuscated name, such as `Lue5;`. It is different in every version. Use strings, resource ids, types of
  Android or TDLib, and the order of instructions. Get obfuscated names from the match.
- Do not use strings that the extension also has, or the extension matches too.

## Updating to a new version of Telegram X

1. Change `$TelegramX` at the top of `scripts/dev.ps1`, and run `download` and `patch`.
2. Fix fingerprints that no longer match.
3. If TDLib changed, create the stub again with `python scripts/generate_tdlib_stub.py <TdApi.java>`. The script says
   where that file is. Compiler errors then show what changed.
4. Check the patched app on a device. That the patches apply does not prove that a feature works.
5. Change the version in `Constants.kt`, and commit it as `bump:`.

## Commits and releases

Commits use [Conventional Commits](https://www.conventionalcommits.org). A push to `dev` creates a pre-release, and a
push to `main` a release. `feat`, `fix`, `bump` and `perf` create one, and others such as `build`, `docs` and `test` do
not. The release workflow writes `CHANGELOG.md`, `patches-list.json`, `patches-bundle.json` and the list of patches in
`README.md`. Do not change these by hand.
