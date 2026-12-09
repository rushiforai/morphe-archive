# Agent notes

## Releasing a new version (Morphe Manager update)

Morphe Manager only sees a new version when **`patches-bundle.json` on `main`** points at a
published release. Bumping `gradle.properties` alone is not enough (v1.0.6 and v1.0.7 were
released but never showed up because this file was left at 1.0.5).

For version `X.Y.Z`, do all of these:

1. `gradle.properties`: `version = X.Y.Z`.
2. Build and regenerate the patch list (CI fails if `patches-list.json` is stale):
   ```sh
   export ANDROID_HOME=$HOME/Android/Sdk JAVA_HOME=$HOME/.local/jdks/jdk-21
   ./gradlew -Porg.gradle.java.installations.paths=$JAVA_HOME \
     :extensions:extension:testDebugUnitTest :extensions:extension:lintDebug \
     :extensions:extension:syncExtension :patches:test :patches:buildAndroid \
     :patches:generatePatchesList --no-daemon
   ```
   Output: `patches/build/libs/patches-X.Y.Z.mpp`.
3. `patches-bundle.json`: set `version` to `X.Y.Z`, `download_url` to
   `https://github.com/Zioyre/gboard-rambler-custom-endpoint/releases/download/vX.Y.Z/patches-X.Y.Z.mpp`,
   and `created_at` to the current UTC time.
4. Optional smoke test: `scripts/test-patch-apk.sh .test-assets/gboard-18-8-3-1022711984-release-arm64-v8a.xapk`
   (must report `applied=54 failed=0` with Gboard Patches 5.0.0 + Rambler Enhancements 2.0.0;
   `RealApkVerificationTest` also checks the resolver against `.test-assets/xapk-1883/` and
   `.test-assets/xapk-extracted/` (18.5.4) when present).
   When Gboard Patches / Rambler Enhancements move to a new Gboard build, fetch it with
   `apkeep -d apk-pure -o acknowledge_dangers=true,arch=arm64-v8a -a com.google.android.inputmethod.latin@<ver> .`,
   check `apksigner verify --print-certs` shows the Google cert, add an `Expect` in
   `RealApkVerificationTest`, and make it the first `AppTarget` in `Constants.kt`.
5. Commit as `vX.Y.Z: <summary>` and push `main`.
6. Publish the release with the `.mpp` attached (asset name must match `download_url`):
   ```sh
   gh release create vX.Y.Z patches/build/libs/patches-X.Y.Z.mpp --target main \
     --title "vX.Y.Z — <title>" --notes "<what's new + verification>"
   ```
7. Check: `curl -sL https://raw.githubusercontent.com/Zioyre/gboard-rambler-custom-endpoint/main/patches-bundle.json`
   shows the new version and its `download_url` returns 200.

## Local testing

- The system JVM is a JRE only; use `$HOME/.local/jdks/jdk-21` (see the build command above).
- Gateway backend: `~/Projects/rambler-voice-gateway` (user systemd unit `rambler-voice-gateway`,
  logs via `journalctl --user -u rambler-voice-gateway`).
- Live end-to-end client test against a real gateway: set `RCE_LIVE_URL`, `RCE_LIVE_PCM`
  (16 kHz mono pcm_s16le), optional `RCE_LIVE_TOKEN` / `RCE_LIVE_EXPECT`, then run
  `:extensions:extension:testDebugUnitTest --tests '*LiveGatewayTest' --rerun`.
- Waydroid (x86_64) can open Gboard's settings, but the keyboard itself crashes in Gboard's arm64
  decoder under both libhoudini and libndk_translation, so keyboard/mic testing needs a real device.
