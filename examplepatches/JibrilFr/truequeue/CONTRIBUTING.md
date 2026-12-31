# Contributing to TrueQueue

Security problems are never reported in public: see [SECURITY.md](SECURITY.md).

For patch code, the [Morphe guidelines](https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md) come
first. The rules below complete them.

## Principles

- **Do not break the app.** With its setting off, a patch changes nothing: no UI, no background work.
- **On an error, YouTube Music keeps its normal behavior.** Errors are logged, never silently swallowed.
- **Stay light.** No feature for show, no dependency for three lines of code.

## Code

- Everything is in English. User-facing text lives in the translation files, in English and French.
- Names say what a thing does. No magic values. Published setting keys are never renamed.
- Files stay below about 400 lines; a function fits on a screen. `ktlint` checks the format of Kotlin.
- Never rely on an obfuscated name of the app: it changes with each version.
- The queue logic is separate from the code that touches the app, so it can be tested alone.
- Do not change the Android manifest: root installs keep the original one.

## Security and privacy

- No telemetry, no new network connection, no new permission, no access to the account.
- No listening data in the logs of released versions.
- Never commit an APK, code extracted from the app, a key or a secret.

## Tests

- The queue logic has automated tests, and every fixed bug gets a test that would have caught it.
- Tests are deterministic: no real clock, network or uncontrolled randomness.
- Patches pass `--validate` in Morphe Desktop on every declared version, and are tried in the app both alone and with the
  official Morphe patches.

## Git and releases

- One small pull request per change, to `dev`. Checks pass before merging.
- Commits start with `feat:`, `fix:` or `chore:`. The first two create a release.
- `dev` publishes pre-releases and `main` stable releases. Only `release.yml` publishes; do not edit the files it generates.
- New dependencies are justified: purpose, maintainers, license and size.
