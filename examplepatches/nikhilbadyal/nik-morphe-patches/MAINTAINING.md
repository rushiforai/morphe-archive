# Updating for a new Swift Backup release

The patches name no R8-obfuscated class or member. Everything obfuscated is found at patch time from stable
anchors, so a new Swift Backup release usually needs nothing more than a version bump. This guide covers that
routine update and what to do when an anchor moves.

## How the patches find obfuscated code

| Where | What it does |
| --- | --- |
| [`shared/Anchors.kt`](patches/src/main/kotlin/app/swiftbackup/patches/shared/Anchors.kt) | Fingerprints for the stable anchors: log strings, unobfuscated types, and call shapes. |
| [`shared/AppBridgePatch.kt`](patches/src/main/kotlin/app/swiftbackup/patches/shared/AppBridgePatch.kt) | Derives every obfuscated reference from the anchors' bodies and implements the extension's `AppBridge` with them. |
| [`AppBridge.java`](extensions/swiftbackup/src/main/java/app/morphe/extension/swiftbackup/AppBridge.java) | Placeholder methods: the extension's only boundary with app code. The patch replaces their bodies. |

Every lookup either finds exactly the shape it expects or fails the patch with a `Swift Backup: ...` message
naming the anchor. A changed app therefore fails at patch time, never as a crash on the device.

## Routine update

1. Download the new APK (universal, `nodpi`). APKs are git-ignored; keep them out of commits.
2. Add the version to [`shared/Constants.kt`](patches/src/main/kotlin/app/swiftbackup/patches/shared/Constants.kt),
   newest first. Keep older versions listed while the bundle still patches them.
3. Build and patch:

   ```sh
   ./gradlew :patches:buildAndroid
   morphe patch -p patches/build/libs/patches-<version>.mpp --unsigned -o patched.apk swiftbackup-<new>.apk
   ```

   All patches should report `Applied`. Patch the previous release's APK as well to confirm it still works.
4. Check the blacklist limit sites. The test finds them by shape, so it works on any release:

   ```sh
   java -cp /path/to/morphe.jar patches/tests/swiftbackup/BlacklistLimitDexTest.java patched.apk
   ```

5. Run the host tests and lint, which CI also runs on every pull request:

   ```sh
   python3 extensions/swiftbackup/tests/run.py
   ./gradlew :extensions:swiftbackup:lint
   ```

6. On a device: Wi-Fi backups are found in the cloud, the Cloud tab keeps backups across a restart, the
   **Cloud settings backup** row appears under Settings, and the blacklist accepts more than 100 apps.
7. Commit as `bump: support Swift Backup <version>` and open a pull request. The release workflow publishes a
   patch release once it reaches `main`.

## When a patch fails

The failure names what it was looking for, for example
`Swift Backup: expected one existence check in Lb92;->e(Ljava/lang/String;)Z, found []`.

1. Disassemble the new and the previous APK (`apktool d -r`) and find the anchor in both. Search for the log
   string, or for the unobfuscated type in the fingerprint.
2. Compare the anchor method's body between the two versions and see what moved: a renamed log string, an extra
   call with the same shape, or a member that is now inlined.
3. Tighten or move the derivation in `AppBridgePatch.kt`, or pick a new anchor in `Anchors.kt`. Prefer anchors the
   app cannot rename: log strings, `org.swiftapps.*` model types, Android or library API calls, and Kotlin
   property names.
4. Keep the rule strict, with exactly one match and a `fail(...)` message otherwise, and check that it still
   resolves the same members in the previous release. Comparing the generated `AppBridge` methods across both
   patched APKs is the quickest way to check:

   ```sh
   apktool d -r -o patched-dir patched.apk
   grep -A20 'method public static' patched-dir/smali*/app/morphe/extension/swiftbackup/AppBridge.smali
   ```

Feature patches that edit app code directly (blacklist limit, cloud apps visibility, premium, settings transfer)
use the same approach. Their fingerprints match on behavior, such as the `100` limit or `Const.p` calls, not on
names.

## Not covered

- Swift Backup 5.0.x and earlier use a different Google Drive client and are not supported.
