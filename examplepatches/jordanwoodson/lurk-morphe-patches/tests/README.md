# Tests

## Host checks

Install Python 3, a JDK, Git, Node.js, Chrome or Chromium and the pinned Hermes compilers.

```sh
mise install
python3 -m pip install -r tests/requirements-host.txt
bin/test-host
```

Set `CHROME` or `JAVA_HOME` to use a specific installation. The host checks run offline.
A failing check exits nonzero. A check that had nothing to verify exits 77 and is listed as skipped.
Register new checks in [bin/test-host](../bin/test-host).

## APK checks

```sh
bin/emu start
apk=$(bin/patch rumble --install=emulator-5580)
bin/verify-hooks rumble "$apk"
bin/test-rumble "$apk"
```

`bin/test-single-patches rumble` applies each patch alone and runs `bin/verify-hooks` on every APK. It needs no device. Run it
after changing what a patch depends on, a shared hook or `expected-hooks.txt`: a build with every patch can't show that one misses something.

The probes call patched methods on Android. Set `ANDROID_SERIAL` to test another device.
App-specific scripts also check decoded resources, settings and Hermes bytecode. Each script lists its inputs at the top.
`bin/test-twitch-structure` and `bin/test-kick-hermes` need no device: they decode the patched APK and compare it with
the stock one of `bin/decompile`.

| App | Checks |
| --- | --- |
| [Twitch](twitch) | Playback, ads, chat, emotes, privacy and React Native screens |
| [Kick](kick) | Player, WebView chat, HTTP requests and Hermes edits |
| [Rumble](rumble) | Playback, ads, chat, account state and launcher resources |

## Updating fixtures

- After adding or changing fingerprint strings, run `python3 tests/verify_fingerprint_strings.py --update` with the target APK stored. Commit the updated `tests/<app>/fingerprint-strings.json`.
- After adding extension calls, update `tests/<app>/expected-hooks.txt` and run `bin/verify-hooks <app> <patched.apk>`.
- To refresh the settings registries, run `python3 tests/shared/test_settings.py --update <patched.apk> ...` using builds with every settings patch included.
- After adding or changing a text Lurk shows (a setting's title, summary or choice, or a `Strings.t`, `Strings.format` or `Strings.later` text in `extensions/`), run `python3 tests/shared/test_strings.py --update` and fill in the empty entries in `patches/src/main/resources/lurk/strings/`. See [Translations](../CONTRIBUTING.md#translations).

[Build and emulator commands](../docs/development.md#testing)
