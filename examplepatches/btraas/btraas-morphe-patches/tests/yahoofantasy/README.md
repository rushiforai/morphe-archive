# Yahoo Fantasy compatibility check

Run this on a new Yahoo Fantasy release to see whether the patches still work, and which ones
need changes.

## Setup (once)

1. Morphe CLI (`morphe-desktop-*-all.jar` from
   [MorpheApp/morphe-cli](https://github.com/MorpheApp/morphe-cli/releases)) and Java 21 or newer.
2. The Android SDK build tools (for `dexdump`), and `adb` for the device check. For an
   emulator, use a release system image such as `android-34`, not a preview such as
   `android-UpsideDownCake`. microG's screens crash on preview images, so Google sign-in
   cannot work there.
3. Copy `config.example.json` to `config.local.json` and fill it in. It is ignored by git.
   The keystore is only needed for `--device`. Use the same one every time: reinstalling with
   another key erases the app's data, including the sign-in.

## Run

```bash
python3 tests/yahoofantasy/check.py --build --apk path/to/yahoo-fantasy-X.Y.Z.apkm
```

- `--build` builds the patches first.
- `--device [serial]` also installs the patched app and runs it. Without a serial it uses
  `device` from the config. Sign in to the patched app once to also check the bottom tabs.

The script exits with 1 when a check fails. The patch log, the result and the patched APK are
written to `output/`. Once every check passes, add the version to `AppTarget` in
`patches/.../yahoofantasy/shared/Constants.kt`.

## What is checked

| Check | Catches |
|---|---|
| Each patch applies (with `--force`, so any version) | Fingerprints that no longer match, and renamed minified classes the patches name |
| Texts in the app's code | Home item keys and sport names the extension matches at runtime |
| Classes and methods in the app's code | Classes the extension looks up by name at runtime |
| App starts, bottom tabs open, no crash or Morphe error in the log | Runtime failures of the hooks |

A patch that applies can still be wrong, for example when a minified class keeps its name but
does something else. After a new release, also check by hand that hiding a sport removes it from
the Home, Scores, News and Games tabs.
