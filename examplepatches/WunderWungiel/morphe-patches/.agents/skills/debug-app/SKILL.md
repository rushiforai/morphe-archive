---
name: debug-app
description: Installs a patched app on a phone or Android emulator over adb, reproduces a problem and traces it to a patch with logcat. Use it when a patched app crashes, freezes, does not start or install, or a patch applies but the feature does not work, when the user pastes a stack trace or says "it doesn't work on my phone", and when asked to test a patch on a device or emulator, even if validation passed.
---

# Debug a patched app

Validation shows that the patches apply, not that the app works. This finds out what happens when it runs.

## 1. Get a device

Run `adb devices -l`. If `adb`, a device or an emulator is missing, say what is needed and ask before installing anything or changing the system. On Arch, `adb` is in `android-tools`; the phone needs USB debugging turned on and the computer allowed.

With more than one device, pass `-s <serial>` to every `adb` command.

| | Phone | Emulator |
| --- | --- | --- |
| Good for | the real ABI, One UI, permissions from the user | crashes, verify errors, UI checks without risking the user's data |
| Cannot show | | Samsung-only behavior, such as Niagara's One UI patches |

For an emulator, install the SDK command-line tools, then:

```bash
sdkmanager "platform-tools" "emulator" "system-images;android-34;google_apis;x86_64"
avdmanager create avd -n morphe -k "system-images;android-34;google_apis;x86_64"
emulator -avd morphe    # run in the background
adb wait-for-device
```

x86_64 images of Android 11 and newer also run ARM apps through translation. An edit to an ARM library still has to be confirmed on a real ARM phone, and a crash that only the emulator shows may come from the translation.

## 2. Patch and install

An update only installs over an app signed with the same key. Desktop keeps the key it signs with in `.cache/morphe/morphe-data/morphe.keystore`, so builds from `patch-app.sh` update each other as long as that file stays. Do not delete `.cache` without keeping it.

```bash
./scripts/patch-app.sh patches/build/libs/morphe-patches-<version>.mpp <original> .cache/patched.apk
adb install -r .cache/patched.apk
```

Name the bundle in full: older ones stay in `build/libs`, and `*.mpp` would pass them as further arguments.

`INSTALL_FAILED_UPDATE_INCOMPATIBLE` means the installed app has another signature: it came from a store, or Morphe Manager or another key signed it. Uninstalling deletes the app's data, including logins and history, and may not be recoverable. Ask the user first, and say what will be lost. Do the same for `pm clear`. If they have the key that signed the installed app (Manager can export its own), use it instead.

## 3. Reproduce and read the log

Get the exact steps from the user, or follow them on the device yourself. On the user's phone, ask before tapping through anything that sends, buys or changes account data.

```bash
adb logcat -c
# reproduce
adb logcat -b crash -d
adb logcat -d --pid="$(adb shell pidof -s <package>)"
```

`pidof` finds nothing after a crash, so then read the whole log and search for the package. The extensions log under their own names (`grep -rn 'TAG =\|getLogger' extensions`). For a picture: `adb exec-out screencap -p > <scratch folder>/screen.png`.

Logs and screenshots can hold names, messages and tokens. Keep them outside the repository and quote only the lines that matter.

| In the log | Usually |
| --- | --- |
| `VerifyError` | inserted smali with a wrong register or type |
| `NoSuchMethodError`, `ClassNotFoundException` | a descriptor that does not match the extension, or a missing `extendWith` |
| `SIGSEGV`, `SIGILL` in a `.so` | a wrong native or bytecode edit |
| `UnsatisfiedLinkError` | a library of this ABI is missing, often a missing split |
| no error, feature absent | the hook is not on the path that runs, or the extension caught an error and logged a warning |

## 4. Find the cause

Narrow it down before reading code:

1. Does the original do the same? Installing it needs an uninstall, so prefer the emulator.
2. Patch with one patch at a time, by adding `--exclusive -e "<name>"`, to find which one it is, or which pair.
3. Add temporary log lines in the extension or the inserted smali to see whether the hook runs, and remove them afterwards.

For timing problems on Niagara, see "Measuring on a phone" in its analysis.

## 5. Fix and report

Follow "Consistency" and "Coding style" in `AGENTS.md`, also for a small fix. Fix the cause, add a test that would have caught it if a synthetic one can, and run [validate-patches](../validate-patches/SKILL.md). Repeat the steps on the device. Record in the app's analysis what was tested and what still is not.

Say which device, Android version and ABI you used. A pass on an emulator is not a pass on the phone.
