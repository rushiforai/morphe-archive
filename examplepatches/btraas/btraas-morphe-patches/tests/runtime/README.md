# Runtime tests

Run these before declaring support for a new MyFitnessPal release. They patch the release with
every patch, install it on an emulator or device, and check each patched screen.

Patching alone does not catch everything: much of the extension code finds app classes at
runtime, so a broken feature can still patch without errors.

## Setup (once)

1. An Android emulator or device with `adb` access. The emulator's date must be correct:
   the Goals and diary screens load data for the device's date.
2. Morphe CLI (`morphe-desktop-*-all.jar` from
   [MorpheApp/morphe-cli](https://github.com/MorpheApp/morphe-cli/releases)), and Java 21 or newer.
3. A keystore for the test builds. Use the same one every time: reinstalling with another key
   erases the app's data, including the sign-in.
4. Copy `config.example.json` to `config.local.json` and fill it in. It is ignored by git.
5. Patch and install once (run the tests), then sign in to the signed-in package
   (`signedInPackage`, "MFP Morphe") with a test account. Use a test account, not your own:
   the tests change settings and open goal dialogs, though they cancel before saving.

## Run

```bash
python3 tests/runtime/run.py --build --apk path/to/com.myfitnesspal.android_X.Y.Z.apkm
```

- `--build` builds the patches first.
- `--reuse` installs the APKs from the previous run instead of patching again.
- `--skip-signed-out` skips the sign-in screen checks.

The script exits with 1 when a check fails. Patch logs and APKs are written to `output/`.

## What is checked

| Check | Patches |
|---|---|
| Patching succeeds with fingerprint validation | All |
| Signed in, main screen opens | Clone app, Allow side-by-side install, sign-in provider fix |
| Diary, Progress and More tabs | Customize tab bar |
| Morphe settings opens with its settings | Settings |
| Customize Today tab screen opens | Customize Today tab |
| Dashboard tab and calories card | Classic dashboard |
| Classic diary layout | Customize tab bar (Classic diary) |
| Goals screen opens, custom weekly goal options | Fix Goals screen crash, Custom weekly goal |
| "Over 9000!" alert for 9002 lb per week | Custom weekly goal |
| Logging settings are on by default | Prevent double logging, Undo quick log |
| Two quick taps on a + button log one item | Prevent double logging |
| Undo removes a quick logged item and Today updates | Undo quick log |
| Heart Healthy and Low Carb are locked, or left out when premium features are hidden | Classic dashboard |
| Complete Diary opens the Diary complete sheet and the button turns grey | Classic diary |
| Login and Sign up screens: Google and Facebook buttons and notices | GmsCore support, Unsupported sign-in notice |
| No crashes and no Morphe errors in the log | All |

The quick log checks add one Banana (105 cal) to Snacks each run, so the test account needs a Banana
in its history. The Complete Diary check marks the day complete, so later runs that day only check the grey button.

The signed-out checks use a second install (`signedOutPackage`) whose data is cleared first.

## Not checked

Check these by hand on a phone:

- Google sign-in itself (needs microG and a Google account)
- Hide ads, Hide premium promotions, Hide recipe suggestions
- Saving a custom weekly goal, and deleting entries in the classic diary
- Tab bar settings other than the defaults
