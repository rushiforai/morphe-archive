---
name: bump-app
description: Moves this repository's Morphe patches to a new version or build of an app that it already supports. Use it for requests such as "bump <app> to 1.16.4", "support <app> X.Y.Z", "there is a new <app> version" or "add ARMv7 to this app", when the user supplies a newer APK, XAPK, APKM or APKS, or when a patch rejects an app because its version or hash differs.
---

# Bump an app

A bump means analyzing one exact build and moving the patches to it. Many edits work on hashes, offsets or obfuscated names, so changing only the version number would give a patch that fails or, worse, damages the app silently.

## 1. Identify the original

Use the supplied archive, or look in `~/Downloads`. Never modify it or copy it into the repository.

```bash
python3 -I .agents/skills/bump-app/scripts/inspect_archive.py <archive> --entry lib/arm64-v8a/libapp.so
```

This prints the package, version, code, SDK levels, ABIs, certificate and hashes, without an Android SDK. `--entry` hashes further files and `--out <folder>` saves them. Compare the result with `<App>Build.kt`:

- **Certificate:** it must be in `signatures`. If not, stop and tell the user: the archive may have been modified. The script only reads the certificate, so a match alone does not prove that the archive is original.
- **ABIs:** the archive must have every ABI the app supports now, or there must be one archive for each. A download often has only one of them.
- **Version code:** one version name can cover several builds.

If something is missing, name the exact build or split that is needed and stop before the analysis. Its files can differ from those of the archive at hand.

## 2. Read up on the app

1. `docs/<app>-analysis.md`: how the patches work, and in "Updating" what to check.
2. The app's package under `patches/src/main/kotlin/io/github/wunderwungiel/patches/`, and its tests.
3. The last bump: `git log --oneline --grep '^bump'`.

## 3. Move the edits

Hash the files that the patches read. If one is unchanged, so are its edits. For the others:

- **Fingerprints:** update the build metadata and [validate](../validate-patches/SKILL.md). Only fix the ones that fail, but check that the others still mean the same.
- **Native libraries:** read [references/native.md](references/native.md) first.
- **Hermes bundles:** see the Flame analysis. The bytecode version decides which disassembler works.
- **Obfuscated names (StepsApp):** find each target again by what it does, not by its old name.

Get the expected output hashes from an output you have inspected. A hash copied from the patch's own output proves nothing.

Follow "Consistency" and "Coding style" in `AGENTS.md`, also when only a few lines change.

Replace the old build, as each app supports one version. Change metadata, edits and test expectations together. Keep the exact version checks and hashes, and advertise only what was analyzed.

## 4. Validate

Use the [validate-patches](../validate-patches/SKILL.md) skill with the new original: the archive tests, then every patch of the app, also those that are off by default.

## 5. Record and commit

- Update the analysis: the supported build, whatever works differently now, and the device checks that are open. Describe the current state and leave out the history, which is in Git.
- Update `docs/patch-notes.md` if setup steps changed. Leave `README.md`'s patch table, `PATCHES.md`, `patches-list.json`, `patches-bundle.json` and `CHANGELOG.md` alone, because the release workflow generates them.
- If asked to commit, use `bump(<app>): support <version>`, with the app name from `Compatibility` as `<app>`. Releasing is a separate step that the user starts.

Finish by telling the user what to test on the phone.
