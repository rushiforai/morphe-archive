This unofficial WireGuard bundle includes the upstream changes on Morphe
Patches `main` at `99002f12e624a9003d5379faf25a22adb9d04aa1`. That commit
includes Morphe Patches v2.8.0 and its published metadata.

The bundle includes the experimental app-local WireGuard patches for YouTube
and YouTube Music with eight custom translations. `Network proxy` and
`WireGuard proxy (experimental)` are selected by default for both apps. Both
routing settings default to off inside the patched apps. To start WireGuard
routing, import a supported profile, enable it, and restart. Refresh the
source in Morphe, then patch and reinstall each target app to update it.

Only requests intercepted by the app-local proxy use the tunnel. Supported
formats and APK ABIs are in the [project README](https://github.com/seo-rii/morphe-wireguard-patches).

The bundle lists 334 patches. The two existing `Network proxy` entries are
default-selected in this build, and the two WireGuard entries are additions.
The JVM test run passed 4,591 tests, with 14 skipped. The release bundle
passed DEX and JNI checks for both native ABIs and checks for all 60 strings
in each of the eight translations.

Morphe Desktop 2.9.0 validation passed on YouTube Music 9.15.51 for arm64 with
both the WireGuard-focused selection and full defaults. The default run
applied 75 patches, including `Network proxy` and `WireGuard proxy (experimental)`.
Both output APKs passed manifest, native, and DEX inspection and matched
1,080 compiled locale values in total. Live Android execution remains unverified.

The unsigned `.mpp`, corresponding source ZIP, and SHA-256 checksums
are attached. The [validation report](https://github.com/seo-rii/morphe-wireguard-patches/blob/v2.8.0/docs/wireguard-upstream-2.8.0.md)
covers source and build provenance and executed checks. See the
[official release notes](https://github.com/MorpheApp/morphe-patches/releases/tag/v2.8.0)
for the upstream changes.

Bundle SHA-256 is `fabf9a2151b5b7ccbffbc8ed445046c5fff3f40e1feb46e629fc7f3392a6424c`.
The corresponding source was frozen at `5b7dbe36446815099c1fb290378c27758478ac98`.

The libass JNI producer supplies the matching archive with locked dependency
sources, licenses, and relink files. [Download libass-jni 0.1.2 source and relink files](https://github.com/MorpheApp/libass-jni/releases/download/v0.1.2/libass-jni-0.1.2-source.tar.gz).
