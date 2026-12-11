# Lurk patches workspace

Read [docs/development.md](docs/development.md) first. [README.md](README.md) is the public page.
Keep [CONTRIBUTING.md](CONTRIBUTING.md) consistent with these rules. Claude reads this file through `CLAUDE.md`.

Lurk is Jordan’s Android patch bundle for Twitch (`tv.twitch.android.app`), Kick (`com.kick.mobile`) and Rumble (`com.rumble.battles`).
Use “Morphe” only to describe compatibility. The GitHub repo is `jordanwoodson/lurk-morphe-patches`. See [NOTICE](NOTICE).

## Rules

- Get APKs only from APKMirror, Google Play or Uptodown. Never use another mirror, even for inspection. Store downloads with `bin/apk-add` (checks the pinned signing certificate) or `bin/apk-fetch` (Google Play).
- Jordan writes his own patches. Never copy or port another Twitch, Kick or Rumble bundle. Use Morphe’s official repos (`bin/refs`) for API reference.
- Keep generated APKs, decompiled code, emulators and screenshots outside the repo in `~/build/lurk-morphe-patches/`. `apks/` and `tools/` are gitignored.
- Work on `dev` and use semantic commits. Pushing `feat:` or `fix:` publishes a pre-release. Never hand-edit `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md` or the README patch list.

## Writing patches

- Put `<Name>Patch.kt` and `Fingerprints.kt` in `patches/src/main/kotlin/io/github/jordanwoodson/patches/<app>/<feature>/`. Call `compatibleWith(COMPATIBILITY_<APP>)` from the app’s `shared/Constants.kt`. Keep all version literals there.
- Shared app patches (settings, icon, clone, rename, permissions) use the builders in `shared/apps/` and the `LurkApp` in `Apps.kt`. Keep the Manager name and description in the app’s patch file.
- Write injected code in Java under `extensions/`. `shared/Extensions.kt` defines extension paths and the Logger descriptor. The log tag is `lurk`.
- Kick uses Hermes bytecode in `assets/index.android.bundle`. Use `hermesPatch` from morphe-patches-library. `bin/decompile kick` writes disassembly and decompiled JavaScript.
- Match whole dex strings, method signatures and instruction patterns. After changing a fingerprint string, run `python3 tests/verify_fingerprint_strings.py --update` and commit `tests/<app>/fingerprint-strings.json` for CI.
- Use the checked `addInstructions*` and `replaceInstruction` helpers in `shared/Smali.kt`. Use `invokeStatic()`, `requireLowRegisters()` and `argumentRegister(i)` from `shared/Registers.kt`. List each injected extension call in `tests/<app>/expected-hooks.txt`.
- `twitchMatch`, `kickMatch` and Rumble’s `single` record matches as `<app>.match.<fingerprint>`. Record other obfuscated names with `Locators.record("<app>.<patch>.<what>", ...)`. Probes read `assets/lurk/locators.json`.
- Never rename a settings key. Select new patches by default and start switches off except for lockout protection, on-device privacy, nags and restoring expected behavior. Use matching defaults across apps for new same-named patches.
- Preserve shipped defaults. Jordan decides any changes. See the [existing exceptions](CONTRIBUTING.md#defaults). Patch-time-only changes have no switch and say so. Lurk icon also offers an App icon choice, which requires the patched launcher aliases and has no effect on a root mount install.
- Update an app target only after testing the version and confirming APKMirror lists it as stable with `bin/manager-link <app> <version>`. Until then, keep the bump on a branch. Commit as `bump(<app>): support <App> <version>`.

## Testing

Run `bin/test-host` first. Use `bin/verify-hooks <app> <apk>` and `bin/test-<app>*` to check the patched code on ART.
For UI checks use `bin/ui tree`, `bin/ui tap`, `bin/ui wait` and `bin/ui log --dump`. Take screenshots for layout checks.

Reuse builds with `bin/patch <app> --no-build --install=emulator-5580`. After `--`, pass `--exclusive -e "<Patch>"` and its dependencies to test a selection.
Save prepared emulator states with `bin/emu save NAME`. Restore them with `bin/emu load NAME` or `bin/emu start NAME`. Restart the emulator if QEMU grows beyond about 10 GB.

Use a separate worktree and emulator port for parallel work. Prefer a stored x86_64 or universal APK for emulator installs.
The real phone is a development phone that every agent shares: read `~/projects/android/AGENTS.md` and take it with `android-phone lease` before installing on it.
The [Kick notes](docs/kick.md#development) cover ARM translation. See the [development guide](docs/development.md) for commands, version bumps and releases.
