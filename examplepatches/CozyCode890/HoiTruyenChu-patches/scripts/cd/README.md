# CD: basic tests before every release

The `Test` job of [`release.yml`](../../.github/workflows/release.yml) runs on every push. The
`Release` job (semantic-release, then the patched APK) only starts when `Test` passed, so a broken
build never reaches the phone. On other branches only `Test` runs. The run's summary page lists every
check; screenshots, logcat and the test APK are in the run's `cd-report` artifact (kept 7 days).

| Step | Script | Catches (seen before in this project) |
|---|---|---|
| Static | `static_checks.py` | `.js` edited but not converted (`scripts/js2java.py`), JS syntax errors in the shipped `SCRIPT` strings, `__htcR('name')` missing from an app version's module table (scripts silently do nothing: "modules not found"), hard-coded `__r(id)` |
| Unit | `unit_tests.py` | every `scripts/*Test.java`: `SpeechTextTest` (how lines are read aloud), `SyncLogicTest` (history merge, deleted books, titles kept, book info filled) |
| Patch | `patch_check.py` | a patch that fails or is left out, wrong package/version, APK not signed with the Morphe Manager key (would not install over the phone's app) |
| Smoke | `smoke.py` | on an Android emulator: all `[HTC-...] ready`, no crash; settings screen opens and keeps a value after restart; reader: TTS speaks, tapping a line jumps, speed change applies while reading; chapter list shows real titles instead of "Vô Đề Mục" |

`summary.py` prints the table (GitHub job summary or console).

## Run it on this PC

```powershell
.\scripts\cd\run_local.ps1                 # everything, emulator emulator-5554 (booted, with internet)
.\scripts\cd\run_local.ps1 -SkipSmoke      # no emulator
python scripts\cd\smoke.py --apk build\cd\apk\itruyenchu-3.0.0-test.apk --only reader
```

Set `$env:ANDROID_ADB_SERVER_PORT = "5300"` first on this machine (Windows reserves the default adb port).
Original apps come from `..\apks\app-*.apk` (CI: the `app-source` release); the keystore from
`~\Downloads\Morphe.keystore` (CI: secret `MORPHE_KEYSTORE_BASE64`).

## When something changes

- **UI text of the app or of the settings screen** used by the smoke test: constants at the top of
  `smoke.py` (`T_*`, `TITLES_QUERY`, `READ_GREEN` = colour of the book page's "Đọc truyện" button,
  found on the screen because that page is never idle for uiautomator).
- **New app version**: upload `app-<version>.apk` to the `app-source` release; add its module table to
  `AppInfo.java` (the static step checks every `__htcR` name against each table).
- **A module that exists in one app version only**: `VERSION_ONLY` in `static_checks.py`.
- **New unit test**: `scripts/<Name>Test.java` with a `main()` printing `PASS:` / `FAIL:` and exiting 1
  on failure (see `SyncLogicTest.java`). Android classes the tested code calls at run time need a test
  double in `scripts/cd/jvm-shadow/`.
