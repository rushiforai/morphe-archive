# Adding patches, apps and versions

## Working directories

Each app version has its own directory. `<app>` is the `.tmp/` name in the
[app table](../AGENTS.md#what-this-repository-is), and `<version>` is the exact target from `shared/Constants.kt`,
including any suffix. Never mix two versions in one directory.

```text
.tmp/
  <app>/<version>/
    in/            stock APK/APKM/XAPK, original filename
    out/           patched APK(s), apply log, result JSON
    decompiled/    jadx/apktool output
    harness/       scripts, pulled evidence, notes
    screenshots/   verification captures (01-…, 02-…)
  _shared/         non-versioned state: morphe-data/, tooling/
```

`tools/new-workdir.sh <app> <version>` creates it, is safe to re-run, and prints the `in/` path to hand to
whoever supplies the APK.

**Old versions are the rollback store**, for when a developer ships a buggy build. Per app, keep
the **two latest stable versions**, plus **one beta** when it is newer than the latest stable. Delete the other
version directories once the new target is verified. In the versions that are no longer a target:

- keep `in/` (the stock APK is the one file that is painful to replace), the known-good patched APK with its
  apply JSON, the logs, screenshots and notes;
- delete decompiled trees, DEX dumps, extracted splits, Morphe jars and caches.

Files loose in `.tmp/<app>/` or in `.tmp/_archive/` are an old layout. When you touch such an app, move its stock
APKs into `<version>/in/` and the evidence into `screenshots/` and `harness/`, and delete what can be rebuilt.

## Adding a patch

1. Read the app's handbook, branch from `dev`, and find the method in the decompiled target APK.
2. Add the fingerprint to the feature's `Fingerprints.kt` and the patch to `<app>/<feature>/`. Follow the
   [fingerprint](architecture.md#fingerprints) and [memory](architecture.md#memory-use-while-patching) rules.
3. Declare `compatibleWith(Constants.…)`, `dependsOn(...)` for shared infrastructure and `extendWith(...)` for an
   extension. In an app with Firebase Messaging, every public patch must reach
   [`spoofCertificateHeaderPatch`](architecture.md#signing-and-what-it-breaks).
4. Build, apply with `--validate`, and [test on a device](device-checks.md).
5. Update the handbook and, if a patched surface changed, the app's row in
   [device-checks.md](device-checks.md#per-app-checks) and its paragraph in [app-summaries.md](app-summaries.md).

## Adding a new app

An app missing from any of these is only half-added:

1. `<app>/shared/Constants.kt` with a `Compatibility` (package, targets, `minSdk`, `apkFileType`, `formFactor`),
   and the patches.
2. `tools/verify_fingerprints.py`: `MARKERS`, `TARGETS` and, for overloaded method names, `REQUIRED_PARAMS`.
3. `tools/check_updates.py`: APKMirror and/or Uptodown slugs in `LISTINGS` (APKPure needs only the package name),
   and `GITHUB_REPOS` if the publisher has GitHub releases. `tools/download_app.py`: the `.tmp/` name in
   `TMP_DIRS`.
4. Attribution in the source header, `NOTICE` and [credits.md](credits.md).
5. The handbook, `docs/apps/<app>.md` ([what goes in it](../AGENTS.md#per-app-handbooks)).
6. A `## <App>` paragraph in [app-summaries.md](app-summaries.md), in alphabetical order, and a row in
   [device-checks.md](device-checks.md#per-app-checks).
7. `AGENTS.md`: a row in the app table and the commit scope.
8. A passing [flow](device-checks.md#automated-checks) in `tools/device_flows/`, required before the app is published.
9. Build, apply with `--validate`, run the device checks, and record what was not exercised.
10. If the app has an extension, add `:extensions:<app>:check` to `.github/workflows/ci.yml`,
    `release.yml`, `codeql.yml` (`compileReleaseJavaWithJavac`) and `tools/check.sh`, and add
    `extensions/<app>` to the extension list in `cubic.yaml`.

If a new app needs another file or step, add it here in the same PR.

## Supporting a new app version

The policy is **always the latest stable version, plus the latest beta when it is newer than that stable**.
Port the patches to the new build and drop the targets it replaces: a new stable replaces the old stable and any
beta that isn't newer, and a new beta replaces only the old beta. While both are targets, every fingerprint has to
match both builds, so apply and test each one.

1. Get the stock file (see [below](#getting-the-stock-apk)).
2. Run `python3 tools/verify_fingerprints.py .tmp/<app>/<version>/in/<file>` and note every `MISS`. It opens APK,
   APKM and XAPK directly. It only checks pinned class/method signatures and strings; structural fingerprints (most
   of Duolingo's, for example) are covered only by a `--validate` apply.
3. Re-resolve the broken fingerprints on structural anchors instead of carrying obfuscated names forward.
4. Update `shared/Constants.kt` (version string, `versionCode`, `minSdk`, `apkFileType`) and `TARGETS` in
   `tools/verify_fingerprints.py`. Never bump the version before the fingerprints are verified: Morphe would show
   it as compatible while the patch fails or patches the wrong method.
5. Build, apply, and run the [device checks](device-checks.md). Update the app's flow in `tools/device_flows/`, or add
   it if there is none.
6. Walk the first-run flow on a clean install and re-record it. Onboarding changes between releases, so the old tap
   path is not evidence for the new target.
7. Update the handbook: replace the old target's names and verification record. Shared files don't name versions,
   and the README index and `PATCHES.md` regenerate on the next release.
8. Commit with `bump(<app>): support <version>`.

### Finding newer versions

`python3 tools/check_updates.py --updates-only` lists apps with a newer version on APKMirror, APKPure or Uptodown.
It caches the source snapshot for 120 minutes (`--refresh` or `--max-age 0` forces a live check); the table is
always recomputed from the current `Constants.kt`.

### Getting the stock APK

```bash
python3 tools/download_app.py <app> [<version>]
python3 tools/download_app.py <app> [<version>] --dry-run   # resolve source/variant only
python3 tools/download_app.py <app> [<version>] --source uptodown
python3 tools/download_app.py <app> [<version>] --links     # print manual links only
python3 tools/download_app.py <app> <older-version> --allow-older
```

It creates the version directory and saves the file in `in/`. The variant (container, ABIs, DPI and language
splits) is matched to the last accepted stock file of that app. It tries APKMirror, then Uptodown, then APKPure;
Projectivy also gets the GitHub universal APK. Mirrors can package the same version
differently: the tool notes when a file lacks feature modules that an earlier one had, and tries Uptodown first for
Solid Explorer because of that. APKMirror does not always carry the current build: SnoreLab is
stale there, and 1Weather and Sleep are often newer elsewhere.

If every source fails, or there is no previous file to match, it prints the links, the expected variant and the
target folder. Then ask the user, or pick the variant matching the previous file (default: arm64-v8a or universal,
480dpi or nodpi; Chess.com, Notesnook and Trakt use the universal APKM), and save it in `in/` with its original
filename. Don't substitute a different version, a random mirror or a repacked APK. Keep loose split APKs together in
`in/` and name the base file in the PR.
