# Sunbird Patches

Sunbird as a [Morphe](https://github.com/MorpheApp) patchset. One patch installs the Sunbird loader
into Discord, so Morphe Manager builds and signs the APK with the user's own key, next to the
`sunbird.tools` site build.

## What the patch does

The `Sunbird` patch runs on `com.discord` bundles and, for each ABI present:

- Renames the host library's `DT_NEEDED` `liblog.so` to `libplm.so`, so Android loads the loader at
  `dlopen` and its constructor starts the runtime. The loader keeps `liblog.so` bound through its own
  dependency, and the two names are the same length so the `.dynstr` entry is rewritten in place.
- Adds `lib/<abi>/libplm.so` (the loader) and `lib/<abi>/libplm.plugins.so` (an empty `{}` bundle).
- Restores the older Sunbird icon aliases that Discord's redesigned drawable set dropped.

The client-access gate is left alone on disk. The loader opens it in memory by hooking its evaluator,
so a Morphe-signed APK needs no gate patch. See `crates/runtime-mobile/src/gate.rs` in the Sunbird
repo.

## Building

`buildAndroid` fetches `app.morphe.patches` and `morphe-patcher` from the Morphe GitHub package
registry, so a `GITHUB_TOKEN` (or `gpr.user`/`gpr.key` in `gradle.properties`) with `read:packages`
is required.

The loader is built in `sunbird-tools/sunbird` and served by the site. CI drops the current loader
per ABI into `patches/src/main/resources/loader/` before the build. To build locally, place
`libphoenix-arm64.so` and `libphoenix-armv7.so` there first:

```sh
base="https://assets.sunbird.tools/plugins"
curl -fsSL "$base/libphoenix-android-arm64.so" -o patches/src/main/resources/loader/libphoenix-arm64.so
curl -fsSL "$base/libphoenix-android-armv7.so" -o patches/src/main/resources/loader/libphoenix-armv7.so
./gradlew buildAndroid
```

The `.mpp` bundle lands in `patches/build/libs/`. Load it in Morphe Manager as a patch source.

## Releases

A `fix:` or `feat:` commit cuts a pre-release on `dev`. Merging `dev` into `main` cuts a stable
release. The loader version tracks the site, so a repatch in Morphe Manager picks up loader updates.
