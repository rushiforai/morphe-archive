---
name: validate-patches
description: Checks this repository's patches against the original apps, with the archive tests and a real Morphe Desktop run. Use it after changing patches, fingerprints, extensions or the build, when bumping an app, before a release, or when asked whether the patches still work or whether a refactoring changed the patched app. A passing build alone does not show that fingerprints match.
---

# Validate patches

`./gradlew build` never sees the original apps unless told where they are, and fingerprints only run in Morphe Desktop. So a green build says little about whether an app can still be patched.

Needs JDK 27, through `JAVA_HOME` or `java` on `PATH`. Look for the originals in `~/Downloads`, and match them with the archive hashes in `docs/<app>-analysis.md`. If one is missing, say which app was not checked.

## 1. Build with the archive tests

Set the variable of every app whose original is available:

```bash
FLAME_TEST_ARCHIVE=... STEPSAPP_TEST_ARCHIVE=... EDUVULCAN_TEST_ARCHIVE=... FRUITNINJA_TEST_ARCHIVE=... ./gradlew build
```

A test whose variable is unset is skipped, so check the number of skipped tests. Fruit Ninja needs one run for each of its two APKs. Apps without a variable there have no archive tests.

## 2. Patch the original

```bash
./scripts/patch-app.sh patches/build/libs/morphe-patches-<version>.mpp <original> .cache/patched.apk
```

This applies the default patches. Name patches after the output to apply exactly those, and do so for the ones that are off by default. The script uses `--validate`, so it fails if a fingerprint matches no method or more than one, and it prints the log. It works on disk, because MobiOffice needs more space than an in-memory `/tmp` has.

A fingerprint that matches one method can still match the wrong one after an app update. The section "Updating" in the app's analysis says what to look at.

## 3. Compare with an earlier bundle

After a refactoring, the patched app should not change more than intended. Build the old bundle from a copy of the earlier commit, or download the last release with `gh release download`, then:

```bash
./scripts/compare-bundles.sh <old.mpp> <new.mpp> <original> "Unlock premium"
```

It lists the APK entries that differ and then exits with 1. Any changed line in an extension also changes its DEX file, because of the line numbers. If other DEX files differ, check which classes changed and why.

The script cannot compare a new app version, which the old bundle rejects, or a renamed patch. It also stops if the old bundle fails `--validate`, for example because of wrong metadata that was fixed since. In the last two cases, patch with each bundle separately and compare the two APKs.

## Report

Say which apps and patches were run, what differed and what was not checked. None of this replaces a phone: list the device checks that are still open.
