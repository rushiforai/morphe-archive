This release fixes the v2.8.0 rejection of universal APKs that contain both
32-bit and 64-bit app libraries. The report that prompted the fix used YouTube
21.35.448 with all original ABIs. A full patch of that exact APK and live
Android execution remain unverified.

The patch keeps the app's original ABIs and adds the WireGuard native library for
each available `arm64-v8a` and `x86_64` ABI. WireGuard routing is available in a
supported 64-bit process. Both `Network proxy` and `WireGuard proxy (experimental)`
are selected by default in Morphe. Routing defaults to off inside the patched
app.

Refresh the source in Morphe, then patch and reinstall the target APK. See
the [project README](https://github.com/seo-rii/morphe-wireguard-patches).

The custom bundle builds on the official Morphe Patches v2.8.0 source and
published metadata on `main` at `99002f12e624a9003d5379faf25a22adb9d04aa1`.

The patch JVM suite passed 87 tests, including four for ABI selection and
native payloads, with 14 skipped. The Python suite passed 46 tests. The
catalogue still lists 334 patches and updates the two WireGuard descriptions.

On the Google-signed universal YouTube 21.44.528 APK, the v2.8.0 bundle's ABI
selector reproduced the rejection. The v2.8.1 bundle selected `arm64-v8a` and
`x86_64` from the same four-ABI input. This check exercised the compiled selector.

The Google-signed YouTube Music 9.15.51 APK passed a WireGuard-focused Morphe
Desktop `--validate` run and static inspection. All 21 original native libraries
in the output matched their input bytes.

The final bundle passed loading, DEX, native payload, default selection,
and locale checks. Its SHA-256 is
`b5c039ec5b88cdf607b52f110258220793451314f78ff87dcfad043c862ee909`.
The corresponding source was frozen at `62786b8eb27484996541dd293deda0bf0b335b06`.

The release includes the unsigned patch bundle, corresponding source ZIP, and
SHA-256 checksums.
[Validation report](https://github.com/seo-rii/morphe-wireguard-patches/blob/v2.8.1/docs/wireguard-upstream-2.8.1.md)

The libass JNI producer supplies the matching archive with locked dependency
sources, licenses, and relink files.
[Download libass-jni 0.1.2 source and relink files](https://github.com/MorpheApp/libass-jni/releases/download/v0.1.2/libass-jni-0.1.2-source.tar.gz).
