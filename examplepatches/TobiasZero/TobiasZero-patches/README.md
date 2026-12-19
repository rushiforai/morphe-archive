# TobiasZero Patches

Morphe patch bundle containing patches for the apps I use. New app patches are added to this same bundle.

## Patches

| App | Package | Version | Patch | Description |
| --- | --- | --- | --- | --- |
| 100 Push-Ups | `app.foxyfitness.pushups` | 2.18.1 | Unlock PRO features | Forces the app's PRO status to PRO so all PRO features are unlocked. |

Each patch is restricted to the app version and original app signature it was developed against.

## Building

```sh
./gradlew buildAndroid
```

The built patch bundle is located at `patches/build/libs/patches-1.0.0.mpp`.

## Usage

### Morphe Manager (Android)

1. Copy the `.mpp` file to the device.
2. Open Morphe Manager, go to **Sources**, tap **+**, choose **Local**, and select the `.mpp` file.
3. Select the app and apply its patch.
4. For the app, select the original **XAPK** (not only the base APK), so Morphe merges all splits into an installable APK.

### Morphe Desktop (CLI)

```sh
java -jar morphe-desktop-2.7.0-all.jar patch \
  --patches=pushup-pro-patches-1.0.0.mpp \
  --out=pushup-patched.apk \
  Push+Up+Counter+and+Tracker_2.18.1_APKPure.xapk
```

Use the original **XAPK**. Patching only the base APK produces an APK without the native libraries and resource splits, which cannot run.

## How it works

The app tracks its PRO status with the obfuscated enum `fh9` and exposes it through `fh9.a()`. The state is held in a `StateFlow` (`nv9.g`), initialized to `UNKNOWN` and set to `NON_PRO` whenever RevenueCat reports no active `PRO` entitlement. The patch:

- Makes `fh9.a()` always return `true`.
- Replaces the writes of `fh9.UNKNOWN` and `fh9.NON_PRO` in `nv9` and `gv9` with `fh9.PRO`.

## Credits and license

Based on the [Morphe Patches template](https://github.com/MorpheApp/morphe-patches-template). Licensed under the GNU General Public License v3.0.
