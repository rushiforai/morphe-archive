# libpvhook

Source for the Prime Video Android TV native ad strip in
`patches/src/main/resources/native/primevideotv/{arm64-v8a,armeabi-v7a}/libpvhook.so`.

This is ajstrick81's `experimental/primevideo-libignite-native` from
[morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)
(GPL-3.0) at commit `d4d6196fbccade07dc9a7e171c1d9512fe8de7a9`, with one change.
All credit for the design goes to ajstrick81.

This project shipped it in releases v1.1.0 through v1.1.2. It is no longer part
of the patch bundle.

## What it does

A worker thread started from `JNI_OnLoad` waits for Prime Video's `libignite.so`,
then swaps its PLT/GOT import slots for `memcpy`, `memmove`, `__memcpy_chk`, and
`__memmove_chk`. Each proxy performs the real copy first, then edits the
destination buffer: it empties the `getVideoAds` response playlist
(`PV_EMPTY_REGOLITH`) and blanks Remote ad items in a complete
`intraTitlePlaylist` (`strip_remote_items`, with `PV_SKIP_GVA_REMOTES`). On
armeabi-v7a, it also patches the `chapteringAdBreak` parser in `libignite.so` to
suppress mid-roll insertion. Log tag: `PVNativeHook`.

## Change from upstream

`changes-from-upstream.patch` holds the full diff, which touches
`jni/ignite_inline_patch.cpp` only. Upstream's `apply_adbreak_patch()` returns
`false` on arm64 and logs a warning, so the worker loop retries it every 500 ms
for the full attempt window. This version returns `true` on arm64 and logs once
that the inline patch does not apply there, because the GOT strip already
handles ads on that ABI.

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
| arm64-v8a | `d79b4b058a9dd00b1eca9c3250d4c69205333fed` |
| armeabi-v7a | `951612695a0a75461fa150b287689453e8bcde9f` |

`jni/CMakeLists.txt` is upstream's unchanged file. It builds the same sources
with the same defines, but the NDK toolchain adds its default flags, so that
output is not byte-identical.

## Third-party code

None. The GOT hook is self-contained and links only against `liblog`.
