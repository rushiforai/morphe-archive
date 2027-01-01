# AniNet Morphe Patches

Morphe patches for **AniNet** — remove ads, skip the Play license check, keep the app installable outside Google Play.

## Install

Add this source to Morphe:

```
https://github.com/willyouallow/aninet-morphe-patches
```

Or one tap: [Add to Morphe](https://morphe.software/add-source?github=willyouallow/aninet-morphe-patches)

Then select your AniNet APK and patch.

## Patches

| Patch | Description |
|---|---|
| **Disable ads** | Stops the AppLovin SDK from initializing. Banners, interstitials, rewarded and native ads never load. |
| **Disable PairIP license check** | Removes the Play integrity check that closes the app when installed outside Google Play. |
| **Disable in-app updater** | Points the built-in updater at a dead endpoint, so it can't offer the old 0.1.6 build. |
| **Harden manifest** | Blocks cleartext HTTP and drops advertising-only permissions. |

Clone the app with the official **Clone app** patch to install it next to the original.

## Supported versions

| App | Package | Versions |
|---|---|---|
| AniNet | `gagl.aninet.comeback` | 0.4.9 (verified), 0.4.8 and 0.4.7 (experimental) |

arm64-v8a only.

## Notes

- AniNet is a Flutter app. Its logic lives in `libapp.so`, so these patches only touch the Java bridge, manifest and native string table — not Dart behaviour.
- Google sign-in stops working after the package rename. Everything else works.

## Build

```bash
./gradlew :patches:build
```

Requires JDK 21 and a GitHub token with `read:packages` in `~/.gradle/gradle.properties`.

## License

GPLv3. See [LICENSE](LICENSE) for the full license text.
