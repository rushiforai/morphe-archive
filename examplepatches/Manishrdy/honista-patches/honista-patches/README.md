# Honista Local Patches

## Local 1.1.14 response-stream candidate (unreleased)

The November 29 device audit confirmed that the installed replacement methods
match 1.1.13, including restoration of the original interceptor setup class.
A reproduced login failure did not crash the process or emit `HonistaHTTP`
entries. Logcat did not expose the failing login request or its server response;
the exact cause of that attempt is not yet confirmed.

The installed pinned module contains a definite stream-loss bug: `X.Y.e0`
consumes its input, but `X.Y.b8.w` returns the original, exhausted stream when
JSON parsing fails or a later operation throws. The candidate stream hook returns
`LocalSponsoredFilter.stream` directly, avoiding the additional module pass.
Authentication endpoints outside the filter allowlist retain their original
stream. This also skips other module processing on this hook; module-dependent
features on that path need device testing. The separate ByteBuffer hooks and
startup module remain unchanged, so this is not a full module compatibility fix.
Raw OkHttp URL/body logging is removed to avoid exposing session data and adding
body reads to request handling.

The module also decodes 53 class names absent from both this APK and the module
(out of 84 class-like string-table entries checked). This exposes unresolved
reflective targets, not that every entry is executed during login. Direct-reference checks
do not validate these reflective names. The input audit list again includes the
unchanged interceptor setup class retained in the nine-class trusted baseline;
1.1.13 had removed it from the list without changing the baseline, breaking
`verifyInput`.

`tests/android/AuthStreamTest.java` uses synthetic responses in a separate Android
process: login/Bloks/attestation streams pass through without reads, feed filtering
still removes ads, and the frozen module wrapper exhausts its source. Input/reference validation and full compilation of 35 DEX files pass. A successful
login on the candidate is still required before calling this a login fix. Do not
uninstall or clear data; any device update must use the installed signing key.
The remote release descriptor is unchanged.

## Local 1.1.10 startup-module candidate

Device logs on Samsung SM-S938U1 / Android 17 show repeated process deaths at
`Choreographer.doFrame` because `ActivityThread.currentActivityThread()` returns
null. A separate crash reports `X.038x` missing even though that class is present
in the installed APK. These are consistent with startup state/class-loader
corruption, rather than a login page refresh. The existing Choreographer helper
looks for an instance field; this firmware reads the global ActivityThread.

This candidate restores the bundled startup module through the existing module
cache. It changes only the Java `Ail9.b` / `Ail9.d` task entry points and preserves
the native constructor and `c()` declaration for JNI registration. The cache was
identified from the native factory and checked against the installed DEX. Module
bytes are SHA-256 checked before loading; the cache is populated before module
initialization, matching the original ordering.

Input/reference checks and full DEX compilation pass. Shipped as v1.1.10. Full
module initialization requires the app's Application context; an additional startup
API lookup (`X.Zs57`) is absent from the frozen module, so full feature
compatibility is not established. Install using the existing Morphe signing key,
then verify cold launch, login-screen stability and login.

A local Morphe `.mpp` bundle implementing the retained changes in the workspace's `action_items.md`. One selectable patch, **Honista v13 complete local fixes**, installs all dependent changes together. This is an independent bundle; it does not require Piko.

## Local 1.1.3 startup candidate

Direct-reference auditing found stale calls in 1.1.2 that can fail at runtime despite successful DEX compilation. The candidate updates the startup/interceptor references and stream-provider call and preserves the native startup loader instead of substituting an old Java body. The four native UI overrides are also removed to preserve native registration. The frozen module asset/helper remain packaged, but the obsolete native-loader replacement is removed, so dynamic module substitution is no longer active. This is a compatibility tradeoff, not a verified restoration of all startup/integrity behavior.

No device was connected during this investigation. Successful launch and the exact reported crash remain unverified; use a crash log to confirm the next step. The published remote source is still 1.1.2.

## Supported input

Use the **original** `Honista_v13.1__x64.apk`, package `cc.honista.app`, version `426.0.0.37.70`, version code `383207254`. It contains ARM64 native libraries despite its filename.

The patch checks package/version/code and compares the nine protected original classes against trusted reference classes, serializing both with the same runtime DEX writer. It does not compare runtime output against hashes produced by a different build-time writer. It rejects modified inputs and existing local helper classes. Future Honista versions require a port; do not force compatibility. No original APK or signing key is included in the source archive.

## Apply using Morphe Manager

1. Add `https://github.com/Manishrdy/honista-patches` as a Remote patch source, or copy `honista-patches-1.1.2.mpp` and the original APK to your phone for local import.
2. In Manager, open **Add patch source → Local → Select patch source files** and select the `.mpp`. The exact entry point can vary by Manager release.
3. Select Honista's original APK from storage. Select **Honista v13 complete local fixes** from **Honista Local Patches**.
4. Patch with Manager's default settings, then install the result using the signing-key instructions below.

Morphe Manager source supports local `.mpp` import: https://github.com/MorpheApp/morphe-manager/blob/main/app/src/main/java/app/morphe/manager/ui/screen/home/SourceManagementDialogs.kt

## Preserve the existing installation and data

The installed local build uses `output/local-test-signing.p12` in the parent workspace. Before installing a Manager-produced APK over that app, import that same signing key into Manager's **Signing keystore** settings:

- Format: PKCS12 (`.p12`)
- Alias: `local-build`
- Key/store password: use the existing local key credentials (kept outside this repository)
- Expected certificate SHA-256: `7bd3bde00d9266a17e265aa69d9427a0b610d783208cb0e2e2e04bc0a35e2b28`

Keep this key private and outside the patches source/bundle. Android rejects an update signed with a different key. Do not uninstall or clear Honista data to resolve a signature mismatch; use the same key. Apply to the regular app in user 0, where media already works. The bundle does not change Samsung Dual App/Secure Folder storage.

Manager's PKCS12 import implementation: https://github.com/MorpheApp/morphe-manager/blob/main/app/src/main/java/app/morphe/manager/util/KeystoreConversionUtils.kt

## Included changes

| Area | Behavior |
| --- | --- |
| Local premium features | Retains the tested local eligibility/expiry and account-screen changes; forces remove-ads/remove-suggested controls on |
| Honista advertising module | Neutralizes its six ad initialization, interaction, availability and display command adapters |
| Instagram sponsored content | Filters feed/Reels/GraphQL/ad responses, including nonempty `injected` markers used by native sponsored media |
| Suggested posts | Removes the known suggested-entry wrappers while preserving normal recommended Reels and pagination |
| Startup and module recovery | Retains static/dynamic integrity-crash neutralization, known-module substitution and launcher/init fallback |
| Compatibility fixes | Retains Android-ID exception guards, country checks and quality/profile initialization changes recorded in the action log |

There is no new media-picker patch: normal-gallery access worked after the dual app was deleted. Remaining unknown ad schemas, cached entries, and unresolved investigations in `action_items.md` remain subject to those recorded limits. This packages the implemented fixes, not a guarantee that every future ad format is blocked.

## Build and edit

The project includes Kotlin patch code, replacement method bodies in `payload-smali/` (15 source files across 13 obfuscated classes and 2 `com.instagram` classes), both helper Java sources, and the tested dynamic-module DEX asset. The full APK is not embedded. Original method annotations/register counts/exception tables are retained in the replacements; unrelated methods stay in the input APK.

Requirements: JDK 17+, Python 3 for optional helper regeneration, Android SDK platform 36/build-tools 36.1.0, and the pinned Gradle/Morphe dependencies. Set `ANDROID_HOME` and run:

```sh
./gradlew :patches:buildAndroid
# Result: patches/build/libs/patches-1.1.3.mpp
```

`buildAndroid` is required: `build`/`jar` alone produce JVM classes without the root Android patch-loader DEX. Re-run `buildAndroid` after any task that recreates the jar. GitHub Packages dependencies may require a token with read-package access on a fresh computer. Override the offline placeholders with `-Pgpr.user="$GITHUB_ACTOR" -Pgpr.key="$GITHUB_TOKEN"`; do not commit credentials. This workspace builds offline using its cached dependencies.

To edit filtering logic, change `helper-src/X/LocalSponsoredFilter.java`, run `python3 tools/rebuild_helpers.py`, then rebuild the bundle. The startup module is the frozen tested asset, matching `analysis/integrity/startup-module-patched.dex` in the parent workspace. Its original capture and rebuild scripts are documented in `action_items.md`; changing that asset also requires updating the replacement hash in `LocalModuleOverride.java`. Do not re-export baseline fingerprints from a modified APK.

For input-guard regressions and patching/compiling the available original APK:

```sh
./gradlew :patches:verifyInput :patches:verifyReferences :patches:verifyOriginal
```

These check all nine protected target classes, acceptance after DEX reserialization, rejection of missing/modified classes and existing helpers, and full patch execution/DEX compilation. They do not replace testing Manager on Android.

`baseline.dex` is a tracked reference, not an extension merged into the app. To regenerate it, run `./gradlew :patches:exportBaseline`; this first verifies the APK against the frozen `baseline.tsv` and refuses changed inputs. Rebuild afterward to package the updated resource.

For the older workspace with its separately tested patched APK, additional verification tasks are:

```sh
./gradlew :patches:verifyBundle :patches:verifyRejection
```

These use the parent's original/tested APKs, compare all 17 changed/added output classes and the module asset byte for byte after canonical DEX serialization, and confirm already-patched input rejection. `audit/classes.txt` and `audit/module-methods/` contain the target class list and module replacement source. Detailed logs and the local action record are excluded from Git.

## Desktop usage

```sh
java -Xmx6g -jar morphe-desktop-1.18.1-all.jar patch \
  --unsigned -p patches-1.1.2.mpp \
  -o Honista-morphe-unsigned.apk Honista_v13.1__x64.apk
```

Use Desktop's default bytecode mode. On the tested Desktop 1.18.1/JDK 26 combination, `STRIP_FAST` and `FULL` succeed; explicitly selecting `STRIP_SAFE` hit an upstream `Already closed` mapped-buffer failure during DEX compilation. The default is the mode used by Manager's patcher configuration too. Unsigned output is for inspection and must be signed before installing.

## Validation

Built using Morphe patches plugin 1.3.2 and patcher API 1.5.0, then successfully loaded/patched by **official Morphe Desktop 1.18.1** using its current patcher. The default-mode output matches all 17 tested changed/added classes exactly and includes the identical module asset. A complete descriptor-based comparison checked 179,274 source classes with no unaccounted retained changes.

Android bundle loading was prepared using the official Manager 1.34.0 runtime, but could not execute because ADB reported no connected device. Manager UI import/patch/install is therefore not claimed as device-tested. No app was installed or removed during bundle creation. Earlier Android filtering tests and live observations belong to the installed build documented in section 23 of the action log.

The public repository now includes `patches-bundle.json`, which resolves the remote source to the hosted v1.1.2 MPP asset. Update that descriptor when publishing future bundle versions. Local MPP import remains available.
