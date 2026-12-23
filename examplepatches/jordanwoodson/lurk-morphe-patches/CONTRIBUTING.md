# Contributing to Lurk

[Report a bug](https://github.com/jordanwoodson/lurk-morphe-patches/issues/new?template=bug_report.yml) with the app version, Lurk release, selected patches and steps to reproduce it.
For crashes, include `adb logcat -s lurk AndroidRuntime`. Report security issues [privately](SECURITY.md).

## Pull requests

Discuss new patches and apps in an issue first. Branch from `dev`, target `dev` and keep each PR to one change.
Include the patch, its fingerprints, its setting and any relevant test. Give the app version and the checks you ran.
See the [development guide](docs/development.md) for setup.

### Rules

- Write original patches. Use Morphe’s own repos as API references. Get APKs only from APKMirror, Google Play or Uptodown. Keep APKs, decompiled code and patched builds out of Git.
- Match whole dex strings, signatures and instruction patterns. Require one match and record obfuscated names with the app’s match helper or `Locators.record`. After changing fingerprint strings, run `python3 tests/verify_fingerprint_strings.py --update` and commit the updated list.
- Use the checked smali helpers, `invokeStatic()` and `argumentRegister(i)`. List injected calls in `tests/<app>/expected-hooks.txt` and check the patched APK with `bin/verify-hooks`.
- Keep patch code in Kotlin and injected code in Java. Put target versions in the app’s `shared/Constants.kt`. Check that `bin/manager-link <app> <version>` reaches a stable APKMirror version before updating the target.
- Use short patch names and describe what changes for the user. Mention a limit, data sent or a patch-time change when it affects the choice.
- Keep settings keys and existing defaults. Each behavior patch gets a setting. With it off, the app should behave as it did before patching. Mark settings that require a restart.
- The release workflow writes the changelog, bundle metadata and patch listings. Let it create releases and tags.

### Defaults

Select new patches by default and start their switches off. Exceptions are lockout protection, on-device privacy, nags and restoring expected behavior. Use the same defaults for the same patch across apps. Changes made when patching have no switch. **Lurk icon** also offers an in-app choice of launcher icon.

Existing patches keep the defaults they shipped with. The main differences across apps are:

| Patch | Existing defaults |
| --- | --- |
| Twitch’s Hide Clips, Hide chat highlights, Hide Home sections, Hide subscription upsells, Hide Bits tipping, Hide player buttons and Show video stats | Unselected in Manager. Once included, their main switches start on. Only Stories and Recommended start on for Home sections. Cast and Chat mode start visible. |
| Hide mature content warning | Unselected and switched off on Twitch. Selected and switched off on Kick. |
| Chat filters and Chat timestamps | On in Twitch and Rumble, off in Kick. |
| Disable autoplay | On in Twitch and Kick, off in Rumble. |
| Background audio | Enabled by default in Twitch and Kick, off in Rumble. |
| Mute live ads | On in Twitch, off in Kick. |
| Default video quality | Unselected in Twitch and Kick. Selected in Rumble with Rumble’s own default quality. |

### Translations

Lurk's own texts (the settings screen, toasts and labels the patches add) are written in English in the code. `patches/src/main/resources/lurk/strings/<language>.json` holds each language's translations, keyed by the English text. A text without a translation shows in English. Patch names and descriptions in Manager stay English.

- **Show a text:** in `extensions/`, pass the English text to `Strings.t("…")`, or to `Strings.format("… %s …", value)` when it has placeholders. A setting's title, summary and choices need nothing: the settings screen translates them. Keep settings keys, the exported settings file, the bug report and log lines out of it.
- **Add or change a text:** run `python3 tests/shared/test_strings.py --update` after refreshing the settings registries (see [tests](tests/README.md#updating-fixtures)). It adds the new text to every language file with an empty translation and removes texts that are gone. Fill in the empty ones. `python3 tests/shared/test_strings.py`, part of `bin/test-host`, lists every text that still has no translation and every translation whose placeholders (`%s`, `%d`, `%1$s`) or line breaks differ from the English.
- **Add a language:** copy `es.json` to `<tag>.json` (`pt.json`, or `pt-BR.json` for one country; Chinese by script, `zh-Hans.json` or `zh-Hant.json`), set `"language"` to the language's own name, translate the values and leave the keys as they are. Add the tag to `LANGUAGES` in `patches/src/main/kotlin/io/github/jordanwoodson/patches/shared/settings/Translations.kt`. The language then follows the app's language and appears under **Advanced › Language**.
- **Translate** what the English means in plain, short words. Keep product names (Lurk, Twitch, Kick, Rumble, 7TV, BetterTTV, FrankerFaceZ) and use one word per concept, the one the app itself uses in that language where the apps agree.

### Commit messages

Use a lowercase conventional commit with the app as scope when applicable. For example, `fix(kick): keep the sleep timer running in the background`.
Use `bump(<app>): support <App> <version>` for app updates. Release notes use the subject, so describe the change a user will see.

Contributions use the [GPL-3.0 license](LICENSE). Use “Morphe” only to describe compatibility. [Naming terms](NOTICE)
