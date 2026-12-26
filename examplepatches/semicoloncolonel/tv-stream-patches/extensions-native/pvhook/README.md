# libpvhook

Source for the native hook that the Prime Video Android TV patches share, in
`patches/src/main/resources/native/primevideotv/{arm64-v8a,armeabi-v7a}/libpvhook.so`.

This is ajstrick81's `experimental/primevideo-libignite-native` from
[morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)
(GPL-3.0) at commit `d4d6196fbccade07dc9a7e171c1d9512fe8de7a9`, with the changes below.
All credit for the design goes to ajstrick81.

## What it does

Each patch turns on its own part from Java through `PrimeVideoHookLoader.enable`:
Skip ads the ad strip, and Auto-skip the timeline capture. The first call starts a
worker thread that waits for Prime Video's `libignite.so`,
then swaps its PLT/GOT import slots for `memcpy`, `memmove`, `__memcpy_chk`, and
`__memmove_chk`. Each proxy performs the real copy first. For Skip ads,
it then edits the destination buffer: it empties the `getVideoAds` response playlist
(`PV_EMPTY_REGOLITH`) and blanks Remote ad items in a complete
`intraTitlePlaylist` (`strip_remote_items`, with `PV_SKIP_GVA_REMOTES`). On
armeabi-v7a, it also patches the `chapteringAdBreak` parser in `libignite.so` to
suppress mid-roll insertion. Log tag: `PVNativeHook`.

For Auto-skip, it keeps a copy of the newest `TimelineChange` message, which lists
the intro and recap times of each title. `takeTimeline` hands it to
`AutoSkipper.java`. Nothing in the app is changed.

## Changes from upstream

`changes-from-upstream.patch` holds the full diff.

`jni/hooks.cpp` adds the timeline capture and the switch for each part, and
installs the hooks on the first `enable` call instead of from `JNI_OnLoad`.

In `jni/ignite_inline_patch.cpp`, upstream patches the `chapteringAdBreak` parser at a
fixed address measured on 6.24.7. The parser moves in every release, so this version
finds it by its opening bytes and by the option name it loads. It is patched only when
exactly one function matches. The addresses found are `0xDC6450` in 6.24.13 and
`0xF2DC3C` in 6.24.15.

Upstream also retries every 500 ms when the patch cannot be applied, which includes
every arm64 device. This version logs the reason once and stops. On arm64, the GOT
strip handles the ads.

Upstream's `timeline_action_patch.*` and `xray_*.h` research files are not compiled, so they
are not included here.

## Build

Requirements: Android NDK 28.2.13676358.

```sh
./build.sh
```

`build.sh` compiles `hooks.cpp`, `got_hook.cpp`, `remote_strip.cpp`, and
`ignite_inline_patch.cpp` for arm64-v8a and armeabi-v7a (API 23) with
`-std=c++17 -Os -fvisibility=hidden -ffunction-sections -fdata-sections`,
`-DPV_EMPTY_REGOLITH=1 -DPV_SKIP_GVA_REMOTES=1`, and
`-Wl,--gc-sections -Wl,--exclude-libs,ALL`. The outputs are not stripped. With
NDK 28.2.13676358, both are byte-identical to the shipped files:

| ABI | Shipped SHA-1 |
| --- | --- |
| arm64-v8a | `21e48ea9844f47c2532226dee1c84c95016e9d34` |
| armeabi-v7a | `60f29fa3c727e5f5cac750a7b7681d782a3f1d0c` |

`jni/CMakeLists.txt` is upstream's unchanged file. It builds the same sources
with the same defines, but the NDK toolchain adds its default flags, so that
output is not byte-identical.

## Third-party code

None. The GOT hook is self-contained and links only against `liblog`.
