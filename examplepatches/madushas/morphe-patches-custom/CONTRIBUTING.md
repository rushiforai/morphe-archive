# Contributing

## Public-repository rules

Do not commit app packages, patched apps, decompiled sources, session/reconnaissance logs, account data, device serials, personal network addresses, credentials, keystores, local settings, or machine-specific paths. Keep original fixtures and generic local helper scripts outside the tracked tree. CI checks tracked content for forbidden files and common sensitive-data patterns; local verification additionally checks generated metadata and built bundles.

Use a GitHub no-reply email for public commits. Never commit `morphe-signing.key`, `local.properties`, `patches-options.json`, or environment files.

## Patch conventions

- Use the unified `patch(...)` DSL and current global patcher functions.
- Give every public patch a human-readable name, third-person description, and category.
- Preserve `default = false` for debugging, traffic interception, or potentially disruptive behavior.
- Declare verified app names, package names, signing SHA-256s, per-ABI version codes, minimum SDKs, form factors, and target versions. Do not claim an untested target.
- Fail closed when a required fingerprint, native library, or mutation is missing.
- Keep Manager options for build-time choices and runtime switches for user-toggleable behavior.
- State client/server limits honestly in the patch description and release notes.

## Commit scopes and release notes

Use Conventional Commits. Scopes become Manager changelog scopes, so use the app's display name or `App - Patch name`:

```text
feat(Pdb - Soul history): keep viewed profiles on device
fix(Strava): preserve push notifications
bump(Runna): add support for 8.63.0
perf(Tooling): reduce extension merge work
```

Release types are `feat`, `fix`, `perf`, and `bump` (Updated App Support). Use `chore`, `docs`, `test`, `refactor`, and `build` for work that should not create a user-facing feature release.

`CHANGELOG.md`, `patches-list.json`, `PATCHES.md`, the generated README index, and `patches-bundle.json` are generated. Do not hand-edit them.

## Verify changes

Run focused tests first, then the complete checks:

```bash
./gradlew :patches:test :patches:check --no-daemon
./gradlew :patches:generatePatchesList --no-daemon
./gradlew :patches:buildAndroid --no-daemon
```

Use private original fixtures to run Morphe Desktop with `--validate` and `--verify-with-sdk`. Compare intended manifest/resource/bytecode changes, perform relevant device smoke tests, and record any target that could not be verified instead of claiming full coverage. Never uninstall an app or wipe account data without explicit permission.

## Releases

Maintainers release locally with the private `release` wrapper. It defaults to a semantic-release dry run and publishes only after an explicit authorization flag. CI verifies builds and privacy but never publishes, so CI and local releases cannot race.

The official semantic-release plugins determine versions and generate notes, `CHANGELOG.md`, `patches-bundle.json`, tags, and GitHub releases. The release must then be downloaded and checked for DEX content and raw default-branch metadata before announcing it.
