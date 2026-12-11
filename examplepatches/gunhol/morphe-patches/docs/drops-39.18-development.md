# Drops 39.18: Premium Without Ads

This target is approved for stable publication after the user confirmed Manager
patching and recognized premium status on the device: no lower Premium tab and
a golden Drop indicator. The user requested promotion for the 1.2.0 release.
The 39.0 original/modded inputs were comparison references; **39.0 is not supported**.
Server-side entitlements and untested remote features are not claimed.

## Supported Input

- Package: `com.languagedrops.drops.international`.
- Version: `39.18`, version code `110391800`, minimum Android API 26.
- Hermes bytecode: version 96, 83,260 functions.
- Clean Hermes asset SHA-256:
  `a0ab0de609a24247bfbeba866f396562de168ecbd1e053996f2fb4f391015596`.
- Supplied APKM SHA-256:
  `793aab5fa305e02820c763a5ceab1f5ab6088fb9b9278e8e246c7677617e10c7`.

Package/version/code and the complete asset digest are checked before writing.
An altered asset is rejected even if its application version is identical.
Different builds require a fresh comparison and independent validation.

## Changes

The raw-resource patch modifies only `assets/index.android.bundle`:

| Existing gate/selector | Function ID | Change |
| --- | ---: | --- |
| `shouldDisplayAllWordsInWordCollection` | 11370 | Default false branch becomes true |
| `isPremiumExperienceEnforced` | 11371 | Default false branch becomes true |
| `isAdDisabled` | 11377 | Returns true |
| `getHasUserPaid` | 30112 | Returns true |
| `getHasUserUsedTopUps` | 30113 | Returns true |

The three dedicated selectors get a four-byte `LoadConstTrue; Ret` body and an
updated function length. The original frame/parameters/flags remain intact.
The two application-type gates retain their other instructions and branches.
The Hermes SHA-1 footer is recomputed; the reference mod had left its footer
stale. The compiler's source hash is retained, not misrepresented as a newly
compiled JavaScript source.

After rewriting, the asset's modification time is explicitly advanced by one
second from its original timestamp. Morphe's raw-resource change detection can
otherwise miss a same-size rewrite within one filesystem timestamp tick. A
failed metadata update aborts the patch instead of silently exporting the
unchanged asset.

The app's ad-request thunk checks `getHasUserPaid` and `isAdDisabled` before
loading ads. Its display decisions also check the ad-disable/premium gates.
Those existing skip paths are used instead of breaking Redux thunk return
values, generator completion, promises, or native SDK callbacks.

Premium capability selection follows the existing premium-enforcement branch.
The user-paid/top-up selectors reproduce the reference mod's local decisions.
They do not create a purchase, grant server entitlements, or promise access to
remotely enforced content. Product classification (`isSubscription`) is retained.

DEX, permissions/components, resources, native libraries, other assets, analytics,
and logging are outside this patch. No `PinkiePie`, signature-spoofing wrapper,
Hidden API bypass, extension DEX, or native hook is copied from the mod.

## Local Validation

After merging the supplied APKM with the existing APKEditor tool, build the MPP
using `buildAndroid`. Apply it to the clean merged APK with Desktop 1.18.1:

```sh
"$JAVA_HOME/bin/java" -jar tools/morphe-desktop-1.18.1-all.jar patch \
  --patches patches/build/libs/patches-VERSION.mpp \
  --bytecode-mode FULL \
  --out artifacts/drops/39.18-patched.apk \
  --result-file artifacts/drops/patch-result.json \
  --temporary-files-path artifacts/drops/patch-tmp \
  analysis/drops/original-39.18-merged.apk

python3 scripts/check_drops_patch.py \
  analysis/drops/original-39.18-merged.apk artifacts/drops/39.18-patched.apk
```

The check verifies the complete expected asset, unchanged neighboring code and
headers, a correct checksum, and byte-identical remaining APK payloads. Verify
package metadata, cryptographic signing, rejected older/altered inputs, and the
existing Bergfex regression separately. The checks need local app inputs; no
third-party APK or extracted app code is distributed with the patch source.

### Manager Same-Timestamp Regression

On the user's Manager 1.34.0 / patcher 1.15.1 session, the named patch succeeded
but the log moved only one resource file. Read-back of the installed APK showed
the exact original Hermes asset. The same silent skip was reproduced locally
with unchanged size/timestamp; the original bundle failed the regression.
The persistence fix exports two files and retains the expected patched asset.

```sh
"$JAVA_HOME/bin/java" -Xmx4g \
  --class-path tools/morphe-desktop-1.18.1-all.jar \
  scripts/CheckDropsManagerRebuild.java \
  analysis/drops/original-39.18-merged.apk \
  patches/build/libs/patches-VERSION.mpp artifacts/drops/coarse-clock-test
```

The fixture seeds a future baseline before executing the actual patch, so
normal elapsed execution cannot imitate the explicit timestamp marker. It
simulates a same-tick write during the Manager-style rebuild and checks the
final archived asset, not only successful patch execution. This check uses
the pinned patcher 1.15.1 snapshot internals. Re-patching and reading back the
actual device output should be checked when diagnosing future persistence issues.
After the dev.2 fix, the user confirmed the premium status and tab behavior on-device.

## Distribution And Device Test

### Static Validation Results

The Android MPP built and applied successfully to the clean merged 39.18 APK.
The regression check and an independent Hermes decoder verified the five
intended functions, all 83,260 retained function entries, and the updated footer.
All other APK payloads were byte-identical, including the five original DEX
files, 108 native libraries, manifest, resources, and remaining assets.
Android apksig verified the rebuilt APK's v2 signature. Both an older 39.0 input
and a checksum-valid altered 39.18 asset were rejected before APK output.
The existing Bergfex regression also passed with all 22,597 classes retained.

Patched Hermes SHA-256:
`bfec4f514e8847482907465b2a1eb373c68b60cf843758975325fd80f323c943`.

### Release History And Device Confirmation

The October 8, 2026 publication is `v1.2.0-dev.1`, a GitHub prerelease on `dev`.
The generated dev manifest and downloaded MPP were verified against the release
asset digest, and the published bundle was reapplied and passed the same checks.
Stable `v1.1.0` remained Latest; its source manifest, tag, asset, and release notes
were unchanged. The repository remained private.

Published MPP SHA-256:
`a270e8a8aa3e9b555d87d1f2e222260ae8dd91056cb2d11eee86473f8fa0a92d`.

The dev.2 release added the asset timestamp marker. After re-patching, the user
confirmed premium recognition, the golden Drop indicator, and removal of the
lower purchase tab, then approved stable promotion. Stable users can refresh
the ordinary `main` source; future experimental work remains on `dev`.

Test a fresh or explicitly approved test installation: launch/onboarding,
account/guest flows, premium topics and word collection, session limits/top-ups,
offline content, and a normal session through its end without interstitials or
rewarded-ad prompts. Also check resume/relaunch and errors/offline behavior.
Do not assume this covers every remote feature or device configuration. The
user's approval is the basis for the stable flag, not a claim of exhaustive testing.

Re-signing can prevent updating an existing official installation in place.
Preserve the local test key and application data; do not uninstall, replace, or
clear an existing installation without explicit approval.
