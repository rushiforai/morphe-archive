# SAFE Intercom analysis

## Supported build
- Package: `pl.safe.intercom`, version `2.0.0.6528` (version code `6528`), ARM64, Android 10 / API 29+, target SDK 37
- Original archive SHA-256: split install pulled from the test device (base APK: `c369cf5c117f786d86d854974efce61cac2f0a58afcabf20b1454389857a1ef1`; splits: `split_config.arm64_v8a.apk`, `split_config.pl.apk`, `split_config.xxhdpi.apk`)
- Split APK SHA-256s: `split_config.arm64_v8a.apk` `30398afbb416d0880afc78b617bac962014316a3abe33afe8b5e823eb544568d`; `split_config.pl.apk` `d66e205d3585fd09a1205513d0248cf7eb53530322f00efef60ac6136e2a36f1`; `split_config.xxhdpi.apk` `39f03d23a1729c4005c8b30d9e3661e11e28f3b58a76a7a4865573dda86a26f7`.
- `classes.dex` (only DEX) SHA-256: `2ff2bda76f1dc9ac839d6eb465eb77c3133df1d3bf935cc0e49a61316cb18200`; original binary `AndroidManifest.xml` SHA-256: `3bb3128383862a20e6ae6999ef13c924effd770d52fed1e682bd28e1a8725b47` (recorded only; patch rejects a manifest already declaring the permission).

## Patches
- **Allow local network access** — adds and requests local network access on Android 17 so intercoms work without a VPN. Selected by default: yes.

## Validation
- Verified: `./gradlew test` passes synthetic fixtures for the manifest edit, hook placement, rejection of missing, bodiless, wrong-signature and already-hooked targets, and build metadata. `SAFE_INTERCOM_TEST_ARCHIVE=/absolute/path/to/base.apk ./gradlew test --rerun-tasks` verifies the original `classes.dex` hash and the hook against the real `AppActivity`. Morphe Desktop 1.19.1 patched the real `base.apk` end to end (unsigned); decoding the output showed the new `uses-permission`, `onResume` starting with the hook call followed by its original instructions, and the helper class in the DEX.
- Not verified: device validation (install of the signed output on Android 17, permission dialog on first launch, connection to the intercom on plain Wi-Fi, no repeat prompt after Deny, no crash in the app's permission callback) is still to be recorded. Push notifications and cloud features were not tested after re-signing. Only this exact build and ARM64 are accepted; the prompt appears once per process while the app is opened, and can be granted in system settings or with `adb shell pm grant pl.safe.intercom android.permission.ACCESS_LOCAL_NETWORK`.

## Testing an update
SAFE_INTERCOM_TEST_ARCHIVE=/absolute/path/to/base.apk ./gradlew test --rerun-tasks
