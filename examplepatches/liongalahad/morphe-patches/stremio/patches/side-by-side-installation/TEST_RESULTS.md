# Side-by-side installation acceptance result

Retested on 2026-08-22 with the native `.mpp` bundle applied by Morphe Desktop 1.12.0 to the registered Stremio 1.10.4 x86_64 APK.

| Check | Result |
| --- | --- |
| Side-by-side manifest finalizer applies | Pass |
| Result package is `com.stremio.morphe` | Pass |
| Result launcher label is `Stremio Morphe` | Pass |
| App-defined permission and provider authorities use the Morphe package | Pass |
| APK Signature Scheme v2 and v3 verification | Pass |
| Existing Morphe installation accepts the in-place update | Pass |
| Official `com.stremio.one` remains separately installed | Pass |
| Launcher resolves to `com.stremio.morphe.ProfileChooserActivity` | Pass |
| Fatal Android runtime exceptions after chooser and MainActivity launch | 0 |

No APK contents, signing material, screenshots, or device captures are retained in this module.

## Stremio Android TV 1.13.1

On 2 December 2026 the local builder produced a signed ARM APK with the same
certificate as the previous private ARM test build. Its Android manifest declares
`com.stremio.morphe`, the label `Stremio Morphe`, and the Leanback launcher
`com.stremio.morphe.ProfileChooserActivity`. APK v2/v3 signatures and 16 KB ZIP
alignment passed.

On an Android TV API 36 emulator, the composed x86_64 APK upgraded the local
1.10.4 test installation alongside official Stremio 1.13.1. The launcher opened
the account chooser, Add Account opened the QR login screen, and Back returned
to the chooser. The Morphe build also registered the renamed media provider and
updated its search configuration and URI matcher to the same authority.
