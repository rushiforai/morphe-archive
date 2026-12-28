# WireGuard on Morphe Patches v2.8.0

This release combines the [Morphe Patches v2.8.0 release](https://github.com/MorpheApp/morphe-patches/releases/tag/v2.8.0) and the official `main` catalogue update at `99002f12e624a9003d5379faf25a22adb9d04aa1` with the custom YouTube and YouTube Music WireGuard patches. The previous custom release was based on Morphe Patches v2.2.0.

## Integration

- Both apps select `WireGuard proxy (experimental)` and `Network proxy` by default. The regular proxy and WireGuard tunnel each start only after users enable that mode. Each app retains its existing encrypted profile format and AndroidKeyStore alias.
- The WireGuard activity reads Morphe's new JSON translations using its own Android locale context. The bundle includes 60 strings in English and eight translations.
- Music's refactored lyrics and AI HTTP requests use the shared Requester. Sonos discovery and controls continue to use the local network.
- The native code and its pinned inputs are retained. The bundle builds for `arm64-v8a` and `x86_64` from Go source.

| App | Recommended WireGuard targets | Experimental targets |
| --- | --- | --- |
| YouTube | 21.23.492, 21.28.208, 21.35.448 | 21.49.128, 21.50.524 |
| YouTube Music | 9.15.51, 9.35.54 | 9.44.56, 9.50.51, 9.51.51 |

YouTube 20.26.46 is below the WireGuard installation gate. The versions in the table come from the bundle's compatibility declarations. The [device acceptance checklist](wireguard-device-acceptance.md) covers live app and network behavior.

## Build and verification

The [source build instructions](wireguard-source-build.md) identify the pinned tools and dependencies. Previous release results remain in the [v2.2.0 verification report](wireguard-upstream-2.2.0.md).

- Release code was built and tested at `e880f68e310d4b5c6600512b5a66ff1e6b8157d5`. The generated catalogue, APK validation script update and release documentation were added afterward.
- Morphe's resource checker verified 383,584 strings.
- 4,591 Java and Kotlin tests passed. The suites reported 14 skips and zero failures.
- The 44 Python tests, Go race tests and vet, and 80 host JNI checks passed.
- The updated locale harness APKs compiled with the pinned Morphe extensions library. Host inspection confirmed the app contains the English strings, Korean JSON and Android locale selectors. A separate synthetic APK exercised the verifier for all eight translation assets.
- The generated catalogue has 334 entries. Compared with upstream, both Network proxy entries have their default selection enabled and both app-specific WireGuard entries are present. Every other upstream entry matches.
- The source-built bundle passed Morphe's loader and Android DEX inspection, including both apps' WireGuard and Network proxy defaults, JNI signatures, both native ABIs and 480 translated entries.

The unsigned `morphe-wireguard-youtube-music-preview-2.8.0.mpp` has SHA-256
`fabf9a2151b5b7ccbffbc8ed445046c5fff3f40e1feb46e629fc7f3392a6424c`.

Morphe Desktop 2.9.0 applied the WireGuard-focused and full-default selections to the original, Google-signed YouTube Music 9.15.51 arm64 APK with `--validate`. The full-default result lists 75 patches, including Network proxy and WireGuard. Both unsigned APKs passed manifest, native, DEX and resource inspection. The locale verifier matched 60 English strings and 60 strings in each of eight translations for both APKs, for 1,080 value comparisons.

| Selection | Unsigned test APK SHA-256 |
| --- | --- |
| WireGuard-focused | `22df9761229a8fdb06fe75fbe4e79bda7ff07f4c69b9a8dac17888bf53e3bcd5` |
| Full defaults | `0343b2678089a7c17c8e04866c18e43a3057ad7af495fa55cd7a3f45cc4851a1` |

This release's checks ran on the build host. Device launch, profile import, tunnel handshakes and playback still need device verification.
