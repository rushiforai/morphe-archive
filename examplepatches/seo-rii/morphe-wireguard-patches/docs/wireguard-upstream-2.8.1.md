# WireGuard v2.8.1 universal APK support

WireGuard v2.8.0 stopped patching an APK when it contained a 32-bit library. That included the universal YouTube 21.35.448 APK, which carries both 32-bit and 64-bit libraries. With v2.8.1, the patch selects WireGuard payloads from the APK's existing `arm64-v8a` and `x86_64` directories. The app's libraries remain available for every original ABI.

The APK still needs at least one supported 64-bit ABI. The WireGuard engine runs in a 64-bit app process. Both YouTube and YouTube Music select `Network proxy` and `WireGuard proxy (experimental)` by default. Enabling and configuring the connection happens in the patched app.

This corrective release uses the same upstream Morphe Patches `main` commit (`99002f12e624a9003d5379faf25a22adb9d04aa1`) as [v2.8.0](wireguard-upstream-2.8.0.md). The [source build guide](wireguard-source-build.md) lists the pinned dependencies and build tools.

## Verification

- The bundle was built with the source and Gradle version recorded in `572edf7f72e5365c17e18d89e62c05b9e61b2035`.
- The patch JVM suite reported 87 passes, 14 skips and zero failures. All four native-payload tests passed, including the four-ABI case and rejection of APKs with no supported 64-bit ABI.
- The Python suite reported 46 passes, including tests that check original ABI retention and reject WireGuard payloads in 32-bit directories.
- Morphe verified 383,584 strings.
- Morphe's loader discovered 334 patches. DEX, native payload, locale and default selection checks passed. Compared with the v2.8.0 catalogue, the version and two WireGuard descriptions changed.
- The compiled selectors from both release bundles were tested against the native library paths in a Google-signed YouTube 21.44.528 universal APK. v2.8.0 reproduced the exception for `armeabi-v7a, x86`. v2.8.1 selected precisely `arm64-v8a` and `x86_64` from the same archive.
- Morphe Desktop 2.9.0 ran the focused patch with `--validate` and kept libraries on the Google-signed YouTube Music 9.15.51 APK. All 21 original native entries matched byte for byte. The generated APK contained the matching WireGuard engine and passed manifest, native and DEX inspection.

The specific YouTube 21.35.448 APK and device in the issue report were unavailable for end-to-end verification.

The unsigned `morphe-wireguard-youtube-music-preview-2.8.1.mpp` has SHA-256
`b5c039ec5b88cdf607b52f110258220793451314f78ff87dcfad043c862ee909`.
