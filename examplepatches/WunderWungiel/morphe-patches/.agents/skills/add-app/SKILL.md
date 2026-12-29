---
name: add-app
description: Adds support for an Android app that this repository does not patch yet, from analyzing the APK, XAPK, APKM or APKS to the new package, compatibility data, tests, analysis and first patch. Use it for requests such as "can you patch this app", "add support for <new app>" or "unlock premium in <app>", or when the user supplies an archive of an app that AGENTS.md does not list.
---

# Add a new app

## 1. Identify the original

Use the supplied archive, or look in `~/Downloads`. Never modify it or copy it into the repository.

```bash
python3 -I .agents/skills/bump-app/scripts/inspect_archive.py <archive>
```

Note the package, version, version code, `minSdk`, ABIs, splits and certificate. The script only reads the certificate, so ask where the file came from if it looks repacked, for example when the certificate is a debug one or names a modder. A modified original gives patches that fit nothing else.

## 2. Find where the logic lives

This decides how the app can be patched. `--entry <path> --out <folder>` extracts files; use a scratch folder outside the repository.

| Sign | Logic is in | Edit with |
| --- | --- | --- |
| `classes*.dex` only | DEX | `Fingerprint` and smali |
| `assets/*.bundle` with a Hermes version | Hermes bytecode | exact hashes and bytes, see the Flame analysis |
| `lib/*/libapp.so` (Flutter), `libil2cpp.so` (Unity) or the app's own libraries | native code | exact hashes and bytes, see [native.md](../bump-app/references/native.md) |

For DEX, decompile the base APK with [jadx](https://github.com/skylot/jadx) (`jadx --no-res -d <scratch folder> base.apk`; it needs Java, and a non-zero exit for a few failed classes is normal). Obfuscated code still has its strings: `toString()` texts, preference keys and product IDs lead to the state behind a feature. Find the one place that all readers depend on, and check when it is first set.

Look for code that reads the app's own signing certificate (`signingInfo`, `GET_SIGNING_CERTIFICATES`, `pairip`) and what it does with it, as it decides whether a re-signed app runs at all.

Before writing code, tell the user what is feasible and what may break. A patched app is signed with another key, so sign-in with Google or others, Play Integrity and purchases can stop working, and a feature that the server checks cannot be unlocked in the app.

## 3. Create the package

Take the app closest in kind as the model and copy its structure, not its code into a shared place. App packages do not import each other.

- `patches/src/main/kotlin/io/github/wunderwungiel/patches/<app>/`: `<App>Build.kt` with the `Compatibility` (exact version, version code, `minSdk`, signature, ABIs) and a build check that every patch depends on. Declare only analyzed ABIs with `versionCodes`. A plain `versionCode` means all ABIs, so use it only if the analyzed archive has all of them.
- `patches/src/test/kotlin/...` in the matching package.
- `docs/<app>-analysis.md`, with the sections the others have: supported build with the archive's SHA-256, how each patch works, "Updating" and "Not tested".

Then write the patches with [add-patch](../add-patch/SKILL.md).

## 4. Register the app

The build and catalog pick up new patches by themselves. These lists do not, and are easy to forget:

- `AGENTS.md`: the apps and their folders. The skills rely on this list, so they name no apps to update.
- With an extension: `registerExtension`, `processResources` and the test source set in `patches/build.gradle.kts`.
- [validate-patches](../validate-patches/SKILL.md): with archive tests, the environment variable there and in `patches/build.gradle.kts`.

`grep -rniI '<another app>' --exclude-dir=build --exclude-dir=.git .` finds lists added since.

## 5. Validate and commit

Use [validate-patches](../validate-patches/SKILL.md). If asked to commit, use `feat(<app>): <what it does>`, with the app name from `Compatibility` as `<app>`. Releasing is a separate step that the user starts.

Finish by telling the user what to test on the phone.
