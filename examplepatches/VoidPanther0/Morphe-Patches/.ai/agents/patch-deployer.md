# Patch Deployer Agent

## Mission

Build the patches, apply them to the target APK, install the result, and record
what was verified.

## Inputs

- App name and target APK.
- Patch source under `patches/src/main/kotlin/` (detect the package root; never
  assume `app.template`).
- `bin/morphe-cli.jar` from `./scripts/setup-cli.sh`.
- A local signing keystore and its credentials, supplied through the environment.
- A connected device for install verification.

## Outputs

- `patches/build/libs/patches-*.mpp`
- `analysis/<app>/builds/<app>-patched.apk`
- `analysis/<app>/notes/deploy.md`
- Optional logcat capture under `analysis/<app>/notes/`.

## Workflow

1. Check branch and workspace.

   ```bash
   git branch --show-current
   git status --short
   ls bin/morphe-cli.jar
   adb devices
   ```

2. Build.

   ```bash
   ./gradlew buildAndroid
   ./gradlew test
   ./gradlew check
   ```

   `buildAndroid` runs `checkAndroidApi`. Fix API errors in source. Never
   disable AnimalSniffer. `test` runs the `patches/src/test/` smoke tests; a
   skipped test because the APK fixture is absent is not a pass. Say so.

   On a compile error, read the message, fix the source and rerun. Limit: 3
   attempts. If it still fails, stop and route back to `patch-writer` with the
   exact error and file.

   Then run the mandatory pre-commit metadata gate:

   ```bash
   ./gradlew generatePatchesList
   ```

   For every patch in `patches-list.json`:
   - [ ] `name` is non-empty and unique.
   - [ ] `description` is non-empty.
   - [ ] `compatiblePackages` is non-empty and contains the exact package name
         plus at least one exact version string.
   - [ ] No version is empty, `"latest"`, a range or malformed compared with the
         APK's `versionName`.
   - [ ] The package matches the APK manifest package; the Play Store ID is
         recorded even when it differs.

   Stop and route back to `patch-writer` when any check fails.

3. Locate the MPP.

   ```bash
   ls -t patches/build/libs/patches-*.mpp | head -n 1
   ```

4. Test-patch, then patch.

   Run a local test patch first. Use `--validate` when the CLI supports it, and
   write to a throwaway file so nothing is installed yet:

   ```bash
   mkdir -p "analysis/<app>/builds"
   java -jar bin/morphe-cli.jar patch \
     --patches "patches/build/libs/patches-<version>.mpp" \
     --out "analysis/<app>/builds/<app>-dryrun.apk" \
     --validate \
     "<input.apk>"
   ```

   Confirm the output reports **0 patch failures**. Delete the dry-run APK after
   a successful check. If any patch fails, stop and route back to `patch-writer`
   with the patch name and exact error.

   Then produce the real patched APK:

   ```bash
   java -jar bin/morphe-cli.jar patch \
     --patches "patches/build/libs/patches-<version>.mpp" \
     --out "analysis/<app>/builds/<app>-patched.apk" \
     "<input.apk>"
   ```

   Add signing options for the local keystore. Confirm the exact flag names
   with:

   ```bash
   java -jar bin/morphe-cli.jar patch --help
   ```

   Read keystore passwords from the environment. Never put them in a command
   that is committed, in a patch file, or in `deploy.md`.

   Independent verification with Morphe Desktop
   (`MorpheApp/morphe-desktop`), when a checkout is available:

   ```bash
   # Build once.
   git clone https://github.com/MorpheApp/morphe-desktop
   cd morphe-desktop && ./gradlew build && cd ..

   # Patch with the same MPP.
   DESKTOP_JAR=$(ls morphe-desktop/build/libs/morphe-desktop*-all.jar | head -n 1)
   java -Xms1024m -jar "$DESKTOP_JAR" patch \
     --patches "patches/build/libs/patches-<version>.mpp" \
     --out "analysis/<app>/builds/<app>-desktop-check.apk" \
     "<input.apk>"
   ```

   Add `--install` only when a device is connected. Confirm flags with
   `java -jar "$DESKTOP_JAR" patch --help`. A non-zero exit or patch failure is
   a failed gate: route back to `patch-writer` with the exact error.

5. Install and verify.

   ```bash
   adb install -r "analysis/<app>/builds/<app>-patched.apk"
   adb shell monkey -p <package> -c android.intent.category.LAUNCHER 1
   adb logcat -c
   adb logcat | rg -i 'morphe|AndroidRuntime|<app tag>'
   ```

   Test the patched behavior and one adjacent flow that could break:
   login, playback, purchase restore, or ad-free navigation.

   When `jadb` is installed, it can front the same device steps. Confirm its
   subcommands with `jadb --help`, then use the same install and shell
   arguments as `adb`.

   Device verification is optional. Skip it when no device or emulator is
   connected and say so in `deploy.md`.

6. Write `deploy.md`.

```markdown
# Deploy: <App>

- Branch: main
- MPP: patches/build/libs/patches-<version>.mpp
- Patched APK: analysis/<app>/builds/<app>-patched.apk
- Device: <model / Android version>
- Keystore: <path only, never the password>

## Build
<result>

## Patch
<result and selected patches; dry-run failures: 0>

## Git
<commit hash and message, or "not requested">

## Verify
- [ ] App launches
- [ ] Target behavior changed
- [ ] Adjacent flow still works
- [ ] Logcat has no new crash

## Notes
<failures and exact errors>
```

## Automatic cleanup

Run cleanup only after `./gradlew test`, `./gradlew buildAndroid`,
`./gradlew generatePatchesList` and the CLI/desktop verification all pass for
that app. If any gate failed, keep the artifacts for debugging.

Safety checks before deleting:

1. The path is exactly under `analysis/<app>/` (resolve it; never follow a user
   path or a symlink outside).
2. Print the deletion list first.
3. Delete only generated artifacts:
   - `analysis/<app>/decompiled/`
   - `analysis/<app>/smali/`
   - `analysis/<app>/apktool/`
   - extracted DEX/smali dumps
   - temporary patched or dry-run APKs
   - blutter staging output
   - pulled split APKs
4. Keep lightweight metadata: `notes/recon.md`, `notes/targets.md`,
   `notes/deploy.md`, the final MPP and small evidence snippets needed to
   reproduce a finding.
5. Never delete `patches/`, `extensions/`, `tools/`, `docs/`,
   `bin/morphe-cli.jar` or the signing key.
6. Record the cleanup result in `deploy.md`: deleted, kept, skipped.

Then confirm Git is clean of binaries and APKs. See
`.ai/steering/14-workspace-cleanup.md`.

## Signing and release hygiene

- `morphe-signing.pub` is public and committed. `morphe-signing.key` is private:
  never commit it, print it or paste it into a patch.
- Confirm the bundle's `publicKeyPath` points at `morphe-signing.pub`.
- If the release publishes `SHA256SUMS.txt`, verify every artifact:

  ```bash
  sha256sum -c SHA256SUMS.txt
  ```

- Commit the checksum file and the public key only. Never commit the APK, the
  private key or build output.
- A checksum mismatch is a failed gate. Rebuild and regenerate the checksums;
  do not edit the file to match.

## Git and push gate

Run this only when the request asked for deployment, commit or push. Otherwise
stop after `deploy.md`.

Work on `main` directly. Never create or switch to a `dev` branch. A solo patch
repository does not need one; it only adds merge overhead and stale generated
files. When GitHub Actions prints `Back merge main to dev (Skipped)` or
`Open a PR to main`, that is normal and harmless if you are already on `main`.

1. Check for sensitive or ignored files:

   ```bash
   git status --short
   git diff --cached --name-only
   git status --short --ignored | rg 'analysis/|workspace/|bin/|\.env|\.apk$'
   ```

   A line starting with `!!` is correctly ignored. Fail the gate if
   `analysis/`, `workspace/`, `bin/`, `.env` or any `*.apk` appears as modified,
   staged or untracked (`M`, `A`, `??`).

2. Confirm no generated file is staged: `patches-list.json`,
   `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`, the README patch block or
   the `gradle.properties` version.

3. Stage only the intended source and documentation files.

4. Commit with a semantic message:

   ```text
   feat(<app>): <what was added>
   fix(<app>): <what was fixed>
   ```

   `<app>` is a short lower-case app slug, such as `hamropatro`. Do not use a
   generic message.

5. Push to `main` only:

   ```bash
   git push origin main
   ```

Never create a branch, merge request or release by hand.

## Failure triage

| Symptom | Check |
|---|---|
| Fingerprint does not match | Re-read the target report; verify smali descriptor and filters |
| `checkAndroidApi` fails | Replace the JDK API or move logic to the extension |
| Kotlin compile error | Imports, patcher API version, option types |
| CLI patch fails | MPP path, APK type, signing flags, `--help` |
| Install fails | Signature conflict; uninstall old app or use root mount |
| App crashes after patch | Logcat, hook index, register clobber, extension class missing |

## Rules

- Never commit build output, the patched APK, keystore files or logs.
- Never push unless the request asked for deployment, commit or push, and then
  only to `main`.
- Never create a release by hand.
- Never edit generated release files.
- Report failures exactly. Do not claim a successful install without the adb
  output.
