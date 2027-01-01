# Memory: context, decisions and gotchas of PilaScat Patches

## Why this bundle exists

The bundle holds patches proposed upstream, so they can be used before the upstream PR is merged.
A patch leaves the bundle when its PR is merged, and the bundle is archived when none is left.

- **App lock** (X) is the NewX *App lock* of crimera/piko PR #2318.
- **Disable Shorts scrolling** (YouTube) left the bundle on 2026-12-14: Morphe 2.6.0 has it as
  *Disable vertical swiping* in *Hide Shorts components* (MorpheApp/morphe-patches #6164 and #6171).

## App lock

`extensions/extension/.../x/AppLock.java` is the extension of piko PR #2318, with these changes:

- It reads no Piko settings: the patch is the switch.
- The delay before locking again comes from the `timeoutMinutes` patch option. The patch replaces
  the body of `AppLock.timeoutMinutes()` with that constant.
- Texts are constants in English, or Italian when the device language is Italian.
- It logs with `android.util.Log` and shows its toast with `Toast`.
- Tags start with `pilascat_`, so the Piko version can run beside it without sharing a cover.

The patch calls `AppLock.install(Application)` at the start of `onCreate()` of the class that
extends `android.app.Application` (`com.x.android.XApplication`), where Piko runs its own setup.
The base context is already attached there. X 12.48.1 calls `super.onCreate()` in three
branches, and the first is for isolated processes: a call placed after the first
`super.onCreate()` never ran in the app's main process.

The patch also adds `USE_BIOMETRIC` to the manifest, because `BiometricPrompt` throws without it.
The code is GPLv3 with the Piko and Hushfeed attribution of [NOTICE](../NOTICE).

## Decisions

- The patch is the switch and has no in-app setting. A third-party bundle cannot add preferences
  to the Piko settings screen without bundling all of Piko.
- X targets are 12.48.1-prod.01, the newest version of Piko 3.12.0, and 12.43.0-prod.01, tested
  on a phone. 12.48.1 passes `--validate` with all the default Piko patches; Piko's own target
  declares minSdk 29 for an APK that needs 32, an error that comes from Piko.

## Build

- JDK 17 or newer.
- The Android SDK with the `platforms/android-37.0` package, in `ANDROID_HOME`, for the extension.
- GitHub Packages needs a token with `read:packages`, in `GITHUB_ACTOR` and `GITHUB_TOKEN`:
  `GITHUB_ACTOR=PilaScat GITHUB_TOKEN=$(gh auth token) ./gradlew buildAndroid`
- The output is `patches/build/libs/patches-<version>.mpp`.

## Test

- Patch with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) together with Piko.
  Use `--validate`: every fingerprint must match exactly one method.
- Install the test build as a clone with Piko's *NewX: Clone* patch and its own package name, so
  it does not replace the daily X. Morphe's *Clone app* refuses X.
- In the Morphe Desktop CLI, `-O` and `-e` belong to the `-p` before them, with `-O` written before
  its `-e`. A patch named after the wrong bundle is ignored without an error:
  ```
  java -jar morphe-desktop-<version>-all.jar patch \
    -p piko-<version>.mpp -O packageName=com.twitter.android.test -O "appName=X test" -e "NewX: Clone" \
    -p patches/build/libs/patches-<version>.mpp \
    --validate -o x-test.apk x.apkm
  ```
- Checks on the phone, with *Lock again after* set to *Right away*:
  1. Opening X asks for the fingerprint, face or screen lock.
  2. After going to the home screen and back from recent apps, it asks again.

## Gotchas

- `release.yml` runs on every push to any branch. A `feat:` or `fix:` commit on `dev` makes a
  pre-release; merging `dev` into `main` makes a stable release. Until a stable 1.0.0 exists,
  every pre-release is 1.0.0-dev.N, whatever the commit type.
- The release notes turn a bare `#N` in a commit message into a link to an issue of this
  repository, and add "closes #N". Another repository's issue or PR is written `owner/repo#N`.
- `CHANGELOG.md`, `patches-list.json`, `patches-bundle.json` and `PATCHES.md` are written by the
  release workflow. Do not edit them by hand.
- The root `gradle.properties` is listed in `.gitignore` but tracked, because the release bumps
  its `version`. A new copy needs `git add -f`.
- `gradlew` must stay executable in git (mode 100755). A copy added from Windows loses the bit,
  and the release fails with `spawn ./gradlew EACCES`.
