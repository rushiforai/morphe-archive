# my-morphe-patches

Morphe patches for Android apps. One folder per app under `patches/src/main/kotlin/app/morphe/patches/<app>/`, with its `Compatibility` (name, package, versions) in `shared/Constants.kt`.

## Build and patch

- Build the bundle: `./gradlew :patches:build --offline` → `patches/build/libs/patches-<version>.mpp`.
- Patch an app with Morphe CLI (`~/tools/morphe-cli/morphe-desktop-*-all.jar`):
  `java -jar <cli jar> patch -p <mpp> -e "<patch name>" -o out.apk -t <tmp dir> <apk or apkm>`.
  List patches with `java -jar <cli jar> list-patches --patches=<mpp>`.

## Testing on the phone

The main phone's ISP blocks ad domains; the test phone (Realme) does not. Test every ad patch with ad domains blocked too: `scripts/ad-dns.sh on`, test, then `scripts/ad-dns.sh off`.

## Releases

semantic-release runs on every push to `dev` (pre-releases) and `main`. A PR's squash title becomes its `CHANGELOG.md` bullet, which Morphe Manager reads to decide which patched apps get an update, so a `feat`/`fix`/`perf`/`bump` title names the app by its full `Compatibility` name; `check_pr_title.yml` enforces this.

semantic-release records each release's channel in git notes (`refs/notes/semantic-release-<tag>`) keyed by commit hash: a history rewrite has to move those notes to the rewritten tag commits.
