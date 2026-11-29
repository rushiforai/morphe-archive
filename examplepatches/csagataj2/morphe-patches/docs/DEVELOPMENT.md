# Development

The toolchain runs in Docker. The host only needs Docker, Git and `bash`.

## One-time setup

1. Create a **classic GitHub personal access token** with the scopes
   `repo`, `workflow` and `read:packages`.

2. Create the local environment file:

   ```bash
   cp .env.example .env
   chmod 600 .env
   ```

   Set `GITHUB_TOKEN` in `.env`. It is used for GitHub Packages (Gradle
   dependency download) and for Git pushes/releases.

3. Build the development image:

   ```bash
   ./scripts/build-image
   ```

4. Verify the tools:

   ```bash
   ./scripts/dev -lc 'java -version; adb version; morphe --version; jadx --version'
   ```

## Build the patches

```bash
./scripts/build
```

The bundle is written to:

```text
patches/build/libs/patches-<version>.mpp
```

`buildAndroid` also runs the Android API check (`checkAndroidApi`).

## Patch an APK

Put test APKs in `test-apks/` (ignored by Git; never commit copyrighted APKs).

```bash
./scripts/test-patch test-apks/MyApp.apk
```

This builds the bundle, runs `morphe patch` with `--validate` and a result JSON,
then verifies the output signature. The patched APK is written to
`build/patched-MyApp.apk`.

Pass extra Morphe flags after the APK:

```bash
./scripts/test-patch test-apks/MyApp.apk --continue-on-error
```

## Wi-Fi ADB

Enable **Developer options → Wireless debugging** on the phone and keep it on
the same network as the computer.

```bash
# Discover devices (optional)
./scripts/adb-wifi mdns

# First pairing (the pairing port is shown on the phone)
./scripts/adb-wifi pair 192.168.1.20:37123 123456

# Connect using the debugging port shown on the phone
./scripts/adb-wifi connect 192.168.1.20:37231

# List connected devices
./scripts/adb-wifi devices
```

The container uses host networking, and `~/.android` is mounted, so the ADB
authorisation keys persist between runs. If the port changes, reconnect with
the new port; pairing usually only has to be done once.

## Pull an installed APK

Play Store apps are often split APKs. This pulls every split and merges them:

```bash
./scripts/pull-apk com.grinch.rivo4
```

Output:

- `test-apks/com.grinch.rivo4/` — original splits
- `test-apks/com.grinch.rivo4-merged.apk` — merged APK for patching

## Decompile for analysis

```bash
./scripts/decompile test-apks/com.grinch.rivo4-merged.apk
```

The Java sources are written to `analysis/com.grinch.rivo4-merged/` (ignored).

## Install and test

A patched APK is signed with a different key than the original, so the original
app must be uninstalled first. This deletes the app's data.

```bash
./scripts/adb-wifi uninstall com.grinch.rivo4
./scripts/adb-wifi install -r build/patched-com.grinch.rivo4-merged.apk
./scripts/adb-wifi shell monkey -p com.grinch.rivo4 -c android.intent.category.LAUNCHER 1
```

Useful checks:

```bash
./scripts/adb-wifi logcat -d -s AndroidRuntime:E
./scripts/adb-wifi shell uiautomator dump /sdcard/window.xml
./scripts/adb-wifi pull /sdcard/window.xml build/window.xml
./scripts/adb-wifi exec-out screencap -p > build/screen.png
```

## Creating a patch

1. Add a `Compatibility` object in
   `patches/src/main/kotlin/app/<app>/patches/shared/Constants.kt` with the
   exact `versionName`, `versionCode` and signing certificate SHA-256.
2. Add fingerprints in `patches/src/main/kotlin/app/<app>/patches/Fingerprints.kt`.
3. Add the patch in its own file using `patch(...)`, `compatibleWith(...)` and
   `execute { ... }`.
4. Run `./scripts/test-patch ...` with `--validate`. `--validate` fails if a
   fingerprint matches more than one method.
5. Inspect the result JSON in `build/patch-result.json`.

The Morphe patcher API and fingerprint documentation:

- <https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_patch_anatomy.md>
- <https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_2_1_fingerprinting.md>
- <https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md>

## Bundle signing

Patch bundle signing is separate from APK signing.

```bash
./scripts/dev ./gradlew generateSigningKey
```

This creates `morphe-signing.pub` and `morphe-signing.key`.

- Commit `morphe-signing.pub`.
- Add the contents of `morphe-signing.key` as the `MORPHE_SIGNING_KEY` Actions
  secret.
- Back up the private key and delete it from the working tree. Never commit it.

## Releases

Commits must use Conventional Commits:

- `feat:` → new feature release
- `fix:` → patch release
- `chore:` → no release

Push to `dev` for a signed pre-release. When dev is ready, merge `dev` into
`main` (do not squash) for a stable release. Semantic release updates
`patches-list.json`, `patches-bundle.json`, `README.md`, `PATCHES.md` and
`CHANGELOG.md`.

Check the next version without publishing:

```bash
./scripts/release-check
```

Repository settings required once:

- Settings → Actions → General → Workflow permissions: **Read and write**
- Enable **Allow GitHub Actions to create and approve pull requests**
- Add the `MORPHE_SIGNING_KEY` secret

## History purge (one time)

The repository previously contained a local APK signing keystore and other
generated files. A backup is created before the rewrite:

```bash
git bundle create ~/.local/share/morphe/backups/morphe-patches.bundle --all
```

Run the rewrite inside the container:

```bash
./scripts/dev ./scripts/history-purge --yes
./scripts/history-verify
```

Then disable the Release workflow and force-push branches and tags only after
confirming the rewrite:

```bash
./scripts/dev -lc 'gh workflow disable "Release.yml" || true'
git push --force-with-lease origin dev main
git push --force --tags origin
```

After the upgrade commit is ready, re-enable the workflow:

```bash
./scripts/dev -lc 'gh workflow enable "Release.yml"'
```

This rewrites commit SHAs and release tag targets. Forks and existing clones
may still contain the old objects; rotate the APK signing keystore regardless.
