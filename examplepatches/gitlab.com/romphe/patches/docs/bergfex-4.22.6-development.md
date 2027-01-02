# Bergfex 4.22.6 development results

Local premium support for `com.bergfex.mobile.android` 4.22.6 (code 522).
Existing Bergfex mutation logic is unchanged; the supported-version list is
trimmed to the three latest targets (4.22.2/513, 4.22.5/520, 4.22.6/522),
dropping 4.13.0/358, 4.20.0/468, 4.21.4/481, 4.22.0/507, and 4.22.1/509.
The now-unused 4.13.0 merged-dispatcher fingerprint was removed; only the
4.20.0+ dedicated-mapper fingerprint remains.

## Input identity

- Clean input pulled from the test emulator (`emulator-5554`, Android 36) with
  `scripts/pull_from_device.sh bergfex --open-aurora --wait` (Aurora Store
  anonymous, fully unattended): four splits merged with APKEditor 1.4.9 into
  `artifacts/com.bergfex.mobile.android_4.22.6-522_clean.apk`, SHA-256
  `1fa90cbc24a3417c306301e1e8f793d4bd3d295db22a756bbcad199d0e7f8158`.
- Binary manifest (`aapt2 dump badging` and APKEditor agree): package
  `com.bergfex.mobile.android`, version `4.22.6`, version code `522`,
  minimum SDK **32** (raised from 29 in 4.22.5), target SDK 36.
- `scripts/check_app_updates.py --app bergfex` confirmed 4.22.6 is the
  current Google Play release before the pull.

## Port result

4.22.6 retains the 4.20.0+ dedicated mapper shape. The existing structural
fingerprint resolves `Lssd;->c(Lyx8;Lnsd;)Lnsd;` uniquely across all 27,741
original classes (the 4.22.5 descriptors `Lnsd;`/`Lisd;` shuffled again). The
mapper loads the three self-typed Pro-status enum fields, and the `Lnsd;`
static initializer maps them to `Free` (`a`), `Lifetime` (`b`), and
`Subscription` (`c`) — the same obfuscated field names as 4.22.5 under a new
descriptor.

The mutation is unchanged: replace the Free and Lifetime `SGET_OBJECT` loads
with the Subscription field, preserving destination registers and every other
instruction.

## Verified locally

- `./gradlew buildAndroid --no-daemon` succeeds (`patches-1.6.0.mpp`,
  `Patcher-Version` 2.9.2); `generatePatchesList` refreshed
  `patches-list.json` to the three targets.
- Morphe Desktop 2.6.3 applies `Unlock premium` to the clean merged input,
  changing 1 of 27,741 classes; result JSON reports PATCHING/REBUILDING/
  SIGNING success.
- `scripts/check_premium_patch.py` PASS: `Lssd;` maps Free/Lifetime to
  Subscription; other branches unchanged; 27,741 original classes retained;
  no `libyrf.so`. Smali diff against the original mapper shows only the two
  intended substitutions plus `.line` directive reordering.
- Patched APK metadata intact (4.22.6/522, minSdk 32); `apksigner verify
  --print-certs` passes (CN=Morphe). Patched APK SHA-256
  `4c06d944dca402f0c6e751d117427988af0c7a5f5d9dcd7d41ecf41478b9024d`.
- Mismatched-version input: clean bergfex 4.22.1/509 (APKPure XAPK, merged,
  SHA-256 `d48aa9d7ed49ddc387340f426abc4bf8099a69a4f354666fd8023b25e06990b4`)
  applies zero patches — the trimmed compatibility target list gates it out
  before `execute` (the in-`execute` version guard remains the backstop).
  SCRL 2.2.1 in the same bundle still applies its own `Unlock premium`, as
  expected for a multi-app bundle.
- Release check: the `1.7.0-dev.1` prerelease bundle (4.22.6 flagged
  experimental) reproduces the identical patched APK
  (`4c06d944dca402f0c6e751d117427988af0c7a5f5d9dcd7d41ecf41478b9024d`).

## Limits

Static validation plus device validation: the patched 4.22.6 was installed
via the `1.7.0-dev.1` prerelease and confirmed working on the maintainer's
device on 2027-01-01. Local Pro status is not a genuine purchase or server
entitlement.