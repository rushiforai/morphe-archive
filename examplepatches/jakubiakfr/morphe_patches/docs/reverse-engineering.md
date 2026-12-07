# Reverse engineering the reMarkable app

Facts below were observed on 3.29.1 (versionCode 1826). Re-check them on any other version.

## What is in the package

The `.xapk` holds three APKs: base, `config.arm64_v8a` and `config.xxhdpi`. Morphe Desktop merges
them before patching. minSdk 30, targetSdk 36.

| Part | Where | Patch with |
|---|---|---|
| Java: `com.remarkable.mobile` (`MainActivity`, `DocumentEditor`, `DocumentInputConnection`, `DocumentScannerActivity`), obfuscated libraries | `classes.dex` | Fingerprints |
| Manifest, Android resources, icons | base APK | `resourceXml` |
| UI: QML and JS | zlib or raw Qt resources inside `libremarkable_mobile_arm64-v8a.so` | Native library edit |
| Design system QML (`ark`), icons, translations (`.qm`), fonts | Qt resources in the native libraries | Native library edit |
| Logic: sync, library, settings, rendering | C++ in `libxofm-libs-*.so`, `libentry.so`, `libscene-core.so` and others | Machine code edit |
| Qt module `qmldir` files only | `assets/android_rcc_bundle.rcc` | Rarely relevant |

## Finding things

After `scripts/decompile.sh`:

- `../analysis/<ver>/qml/<lib>/<resource path>` - recovered sources, for example
  `libremarkable_mobile_arm64-v8a/qml/client/...`. `index.csv` gives each file's entry offset,
  compression, stored size and real size.
- `../analysis/<ver>/jadx`, `../analysis/<ver>/apktool` - Java and resources.
- `nm -DC <lib>.so`, `strings`, `readelf` - exported C++ symbols in `../apk/<ver>/lib/lib/arm64-v8a`.

Start from the visible text: search the QML for `qsTr("...")`, then follow properties and signals.
Types imported from `com.remarkable` are implemented in C++.

## Qt resource format (what a QML patch edits)

Each entry in the data array is a 4 byte big endian length followed by the payload. For a zlib
entry the payload is `qCompress` output: 4 byte big endian uncompressed size, then a zlib stream.
The length counts the size field plus the stream.

To rewrite an entry in place: edit the source, compress at level 9, check the stream is no longer
than the original, write both size fields and the stream, and leave the leftover bytes alone.
Removing comment lines usually frees enough space.

An edited library stays stored uncompressed, and the library contains no `qv4cdata` units, so no
precompiled QML overrides edited source.

Qt caches compiled QML on the device, keyed by the modification time in the resource tree. An
edited resource needs a new time, or an update over an earlier install keeps running the old code
(seen on 3.29.1). `shared/QmlResources.kt` does this: queue edits with `editQml` and depend on
`qmlResourcesPatch`. All edits are written in one pass, because a rewritten resource can only
shrink into its original space once.

## Installing a patched build

Patched APKs are signed with `../bin/morphe-data/morphe.keystore`. Back it up: a different key
means uninstalling the app, which removes its local data. The first install over the official app
needs that uninstall too. Sign-in features that check the app signature may fail in patched builds.
