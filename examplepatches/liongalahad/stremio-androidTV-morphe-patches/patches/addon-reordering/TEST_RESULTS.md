# Addon reordering acceptance result

Tested on 2026-08-22 against Stremio Android TV 1.10.4.

## Build verification

| Check | Result |
| --- | --- |
| Java 8 compilation against Android API 36 | Pass |
| Smali diff compatibility check against supported 1.10.4 x86_64 decode | Pass |
| Full x86_64 compose and Apktool rebuild | Pass |
| Full arm64-v8a compose and Apktool rebuild | Pass |
| x86_64 APK Signature Scheme v2/v3 verification | Pass |
| arm64-v8a APK Signature Scheme v2/v3 verification | Pass |
| Multi-account `classes10.dex` retained | Pass |
| Addon-reordering `classes11.dex` injected | Pass |
| Final dex contains selection, click-suppression, and Back-cancellation hooks | Pass |

## Device verification

Environment: Android API 36, x86_64 Android TV emulator, 3840 x 2160 display, existing authenticated multi-account installation updated in place.

| Check | Result |
| --- | --- |
| Signed APK installs as an in-place Morphe update | Pass |
| Account chooser cold launch | Pass |
| Existing account opens MainActivity | Pass |
| Addons screen opens on the Installed one-column list | Pass |
| Long-press OK enters reorder mode | Pass |
| Boundary item shows only the available lower chevron | Pass |
| Thick 4dp Stremio-purple outline does not change card layout | Pass |
| D-pad Down performs one adjacent swap | Pass |
| Focus remains on the moved addon | Pass |
| Interior item shows centered upper and lower chevrons | Pass |
| Back exits reorder mode | Pass |
| Back restores the exact original visible order | Pass |
| Fatal exception, verification error, or missing-class error | 0 |

## Deliberate test boundary

The moved item was cancelled with Back. OK-after-move was not exercised because it would mutate the authenticated account's server-side addon collection. Persistence has build/static coverage for current-collection fetch, unique URL matching, position-preserving merge, full collection submit, error rollback, and Stremio Core refresh, but still requires an explicitly authorized account-write test before it can be marked device-accepted.

No APK contents, authentication values, screenshots, or device captures are retained in this module.

## Morphe Manager bundle regression

Retested on 2026-08-22 with the native `.mpp` bundle and the supported x86_64 Stremio 1.10.4 APK.

| Check | Result |
| --- | --- |
| Manager lists Addon reordering with the gated Stremio target | Pass |
| Selection, click-suppression, and Back fingerprints each match exactly once | Pass |
| All three bytecode hooks apply | Pass |
| Shared `AddonReorderBridge` Java source compiles into `extensions/stremio.mpe` | Pass |
| Composed APK rebuilds, signs, installs, and reaches authenticated Home | Pass |
| Installed-addon deep link opens the authenticated Installed list | Pass |
| Hold OK enters reorder mode with the boundary outline and lower chevron | Pass |
| Back cancels reorder mode without a server write | Pass |
| Fatal Android runtime exceptions after installation and launch | 0 |

The authenticated server-write boundary remains unchanged from the device verification above.

## Stremio Android TV 1.13.1 port

The 2026-12-02 port targets the stock Compose addon screen. The list and grid read the same addon model and use the descriptor transport URL as the item key.

| Check | Result |
| --- | --- |
| Addon Java sources compile with Java 8 target and Android API 36 | Pass |
| Compact addon diff passes `git apply --check` against the checksum-matched x86_64 stock decode | Pass |
| Legacy 1.10.4 addon diff passes the same check against its checksum-matched x86_64 stock decode | Pass |
| Morphe Gradle Android bundle build | Pass |
| Morphe Desktop applies the addon patch and signs the 1.13.1 APK across x86_64, armeabi-v7a and arm64-v8a | Pass |
| The same Morphe bundle applies the legacy addon hooks to the 1.10.4 x86_64 APK | Pass |

The test scope excludes saving an order to an authenticated Stremio account.

On an Android TV API 36 x86_64 emulator, the 1.13.1 replacement build opened an existing authenticated account's Installed catalogue. In list view, holding OK, pressing Down and pressing Back kept focus on the moved card and restored the original visible order. In grid view, the same sequence swapped the first two cards and restored the order of all 12 visible cards. The screen stayed in Installed after Back in both cases. No changed order was submitted to the server.
