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

**Limitations**

The patch only bypasses the app-side installation check. Features that actually start or communicate with AA still require Android Auto or AARE to be present at runtime.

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

The patch targets `defpackage.f34.n(Landroid/content/Context;)Lq;` in `classes.dex`
and replaces its return value with the `INSTALLED` enum constant `Lq;->c`. See the
`libs.versions.toml` file for the Morphe Patcher version used by this project.

## License

AAWireless Ungoogled patches are licensed under the [GNU General Public License v3.0](LICENSE).
