# AAWireless Ungoogled Morphe Patches

Morphe patches for the AAWireless Android app (`app.aawireless`) to make it compatible with [AARE](https://github.com/prototux/AARE).

## About

[AAWireless](https://play.google.com/store/apps/details?id=app.aawireless) normally requires Android Auto to be installed. If Android Auto is missing (on an ungoogled phone), the app stops at a setup screen requiring an install from the Play Store.

This patch bypasses that installation check so AAWireless can be used with [AARE](https://github.com/prototux/AARE) instead.

### How to use these patches

Add this patch source to Morphe Manager:

https://github.com/uberhalit/AAWireless-ungoogled

<a href="https://morphe.software/add-source?github=uberhalit/AAWireless-ungoogled">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches

### Bypass Android Auto installation check

- **App:** AAWireless (`app.aawireless`)
- **Supported version:** `8.11.2858` (`8112858`), APKM bundle from APKMirror
- **Default:** enabled

**What it does**

The patch targets a single setup gate/check function for `com.google.android.projection.gearhead` 
and replaces its return value with the `INSTALLED` enum constant so it passes no matter what.

**Limitations**

The patch only bypasses the app-side installation check. Features that actually start or communicate with AA still require Android Auto or AARE to be present at runtime.

### Prevent Play Store updates

- **App:** AAWireless (`app.aawireless`)
- **Supported version:** `8.11.2858` (`8112858`), APKM bundle from APKMirror
- **Default:** enabled

**What it does**

Raises `android:versionCode` in `AndroidManifest.xml` to `2147483647` (the maximum Android version code). Google Play then treats the installed patched app as newer than any available store release and will never automatically update it.

**Limitations**

This prevents Play Store updates only while the patched version remains installed. The patched app cannot be updated through the Play Store afterwards; install a newer patched build manually to update.

## Building locally

Requirements: Java 21+ and the Android SDK configured in `local.properties` (for
the patch bundle build and Android API check).

```bash
./gradlew buildAndroid
```

The built patch bundle is written to:

```
patches/build/libs/patches-*.mpp
```

## Applying locally with Morphe Desktop

```bash
java -jar morphe-desktop-*-all.jar patch \
  -p patches/build/libs/patches-*.mpp \
  -o AAWireless-patched.apk \
  app.aawireless_8.11.2858-8112858_4arch_6dpi_24lang_apkmirror.com.apkm
```

To verify fingerprint matching while patching, add `--validate`:

```bash
java -jar morphe-desktop-*-all.jar patch --validate \
  -p patches/build/libs/patches-*.mpp \
  -o AAWireless-patched.apk \
  app.aawireless_8.11.2858-8112858_4arch_6dpi_24lang_apkmirror.com.apkm
```

## Development

- Patch source: `patches/src/main/kotlin/app/aawireless/patches/`
- Compatibility metadata: `patches/src/main/kotlin/app/aawireless/patches/shared/Constants.kt`
- Fingerprint: `patches/src/main/kotlin/app/aawireless/patches/Fingerprints.kt`



## License

AAWireless Ungoogled patches are licensed under the [GNU General Public License v3.0](LICENSE).
