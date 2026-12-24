# libhuluhook and libhulutrack

Source for the two Hulu Android TV libraries in
`patches/src/main/resources/native/armeabi-v7a/`. Both are armeabi-v7a only and
hook functions inside Hulu's `libwkf_support.so` with ShadowHook. semicoloncolonel
wrote them for this project in November 2026, building on ajstrick81's work as
the Third-party code section describes.

This project shipped them in releases v1.1.0 through v1.1.2. They are no longer
part of the patch bundle.

## What they do

`libhuluhook.so` (`hooks.cpp`, `hulu_inplace.cpp`, `hulu_mpd_filter.cpp`) hooks
zlib's `inflate`. When a decompressed body contains a complete `<MPD>...</MPD>`
DASH manifest, it removes the stitched ad and bumper `<Period>` elements, re-bases
the remaining periods, and pads the result back to the original byte length so
the stream state stays consistent. Only explicit Hulu ad markers are removed. Any
parse failure leaves the bytes unchanged. Log tag: `HuluNativeHook`.

`libhulutrack.so` (`hooks_track.cpp`) hooks `curl_easy_setopt`. When
`CURLOPT_URL` points at a telemetry host (`doppler.hulu.com`, `vortex`,
`conviva`, or `demdex`), it substitutes `http://127.0.0.1:1/` so the request
fails locally. The option value is forwarded as 64 bits so 64-bit curl options
are not truncated. Log tag: `HuluTrackHook`.

Both libraries link against the prebuilt `libshadowhook.so`, which the patches
ship next to them.

`hulu_reassembler.h` and the `test_*.cpp` files are host-side unit tests for the
manifest filter and are not part of either library.

## Build

Requirements: Android SDK with NDK 28.2.13676358 and CMake 3.22.1, plus `curl`
and `unzip`.

```sh
./build.sh
```

`build.sh` runs `fetch-deps.sh` when `vendor/` is missing, configures
`CMakeLists.txt` for armeabi-v7a, android-21, and Release with Ninja, builds both
targets, and writes the stripped libraries (`llvm-strip --strip-unneeded`) to
`out/armeabi-v7a/`.

The rebuilt libraries match the shipped ones in code, data, exported symbols,
and section sizes. Only the 20-byte GNU build ID differs. The NDK toolchain
compiles with `-g`, and the linker computes the build ID before stripping, so the
ID depends on the source directory path recorded in the debug information. Built
from the original source directory, both outputs are byte-identical to the
shipped files:

| Library | Shipped SHA-1 |
| --- | --- |
| `libhuluhook.so` | `c7108b0d30003181f996a7bf961574a4793f47fe` |
| `libhulutrack.so` | `f878c028521477312a8b83a7f2eb4dd2ae897ed2` |

Host tests (macOS or Linux clang):

```sh
clang++ -std=c++17 hulu_mpd_filter.cpp vendor/tinyxml2/tinyxml2.cpp test_hulu_mpd_filter.cpp -o t && ./t
clang++ -std=c++17 hulu_mpd_filter.cpp hulu_inplace.cpp vendor/tinyxml2/tinyxml2.cpp test_hulu_inplace.cpp -o t && ./t
clang++ -std=c++17 hulu_mpd_filter.cpp vendor/tinyxml2/tinyxml2.cpp test_hulu_reassembler.cpp -o t && ./t
```

## Third-party code

| Component | Version | License | Use |
| --- | --- | --- | --- |
| [ShadowHook](https://github.com/bytedance/android-inline-hook) | 1.1.1 (Maven `com.bytedance.android:shadowhook:1.1.1`) | MIT | Header at build time; prebuilt `libshadowhook.so` and `libshadowhook_nothing.so` shipped alongside |
| [TinyXML-2](https://github.com/leethomason/tinyxml2) | 10.0.0 | zlib | Compiled into `libhuluhook.so` |

`fetch-deps.sh` downloads both into `vendor/` and checks their SHA-256 sums. The
`libshadowhook.so` and `libshadowhook_nothing.so` files in the AAR are identical
to the ones the patches ship.

The manifest filter is a port of `HuluMpdFilter.java`, whose period removal
follows ajstrick81's PlutoDashManifestProbe (GPL-3.0). The hook approach follows
ajstrick81's native-adstrip-toolkit (GPL-3.0).
