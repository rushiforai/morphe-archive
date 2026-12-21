# FalconCast 4.3.4 (build 14) — patch-suite audit

**Package:** `com.falconnew.live`<br>
**Supported build:** 4.3.4, version code 14; universal APK, minSdk 23<br>
**Stock APK SHA-256:** `9fe253dae3c9e123a944ed1cc4933847bded10055bb256832d4583a68d137194`<br>
**Signer SHA-256:** `7859132d7a4b8162405f6d94d4e2582a478137b83a76a34b029612e9f5e5e00c`<br>
**Official links:** [falconcast.to](https://falconcast.to/) · [Telegram channel](https://t.me/falconcast)

This guide records the implementation landmarks and checks for the FalconCast 4.3.4 (14) patch suite. It does not claim support for any other app build.

## Patch cards

All four patches are on by default:

| Patch | What it does |
|---|---|
| **Remove ads & restrictions** | Suppresses app-controlled ad/promo surfaces and adapts the signer-bound response decoder for the patched build. Its five options are listed below. |
| **Hide playback controls at stream open** | Disables Media3 auto-show before the first player attachment, then hides controls at stream start, fullscreen changes, and PiP return. Controls remain accessible on demand. |
| **Hide FalconCast logo in player** | Hides only the small player watermark; it does not change the launcher icon or other layouts. |
| **Pin FalconCast categories** | Long-press to pin, move, or unpin a category. The order is local, and identity comes from the provider API value rather than the displayed title. |

### Options on “Remove ads & restrictions”

| Option | Default | Effect |
|---|---:|---|
| Hide promo announcement bar | On | Clears configured announcement text and hides the Player and event-feed message cards. |
| Remove push notifications | On | Removes the app's push entry point and notification prompt/delivery components. |
| Bypass update & force-update screen | On | Skips the server-version update gate on startup. |
| Bypass root & sniffer checks | Off | Optional bypass for the audited RootBeer request gate. |
| Strip native & telemetry bloat | Off | Removes the now-unused native decoder library and selected declarations; Firebase Remote Config remains. |

The response decoder and self-check bridge are part of re-signing compatibility, not an assertion that all network restrictions are removed. The patch retains content/config requests and does not rewrite stream destinations.

## Build-specific landmarks

| Role | 4.3.4 (14) finding | Patch use |
|---|---|---|
| Category model | `q7.c`; API identity in field `c`, display title in field `a` | Exact identity is read from `q7.c.c`; the label is not used as the pin key. |
| Category adapter | `h7.f` inherits from `h7.b`; backing list field `d` | The shared `Pins` profile identifies the actual list. |
| Adapter list setter | `h7.b.k(List)` | Calls `Pins.onSubmitList(adapter, list)` before the stock clear/copy path. |
| Category row bind | `h7.f.e(r4.z0, int)` | Applies pin-row behavior after the holder cast and decorates the category title view. |
| Row holder | `h7.e`; title `TextView` field `v` | Targets the category title, not another `setText` call in the bind method. |
| App startup | `com.falconnew.live.app.ProApplication.onCreate()` | Initializes `Pins` and selects profile 8 after `Application.onCreate()`. |
| Player controls | `PlayerActivity` setup, stream attach, fullscreen and PiP return paths | Keeps Media3's automatic controller display off while retaining user-triggered controls. |
| Player watermark | `activity_player` layout; bottom-end `ImageView` using `@drawable/ic_noti` | Hides the single verified watermark only. |

Names are obfuscated and build-specific. Re-resolve the methods, fields, resources, and call sites from a fresh stock APK before supporting another release.

## Shared extension integration

The category patch references `extensions/playfy.mpe` and selects profile **8**. The MPE must be inside the `.mpp` archive under that path; placing it beside the MPP is insufficient. Profile 8 configures `q7.c`, API field `c`, title field `a`, list `d`, holder title view `v`, and setter `k(List)`.

API identities are opaque case-sensitive values. This profile uses exact-ID matching and skips label-based spelling-healing behavior used by some other supported apps. That prevents case-folding or label normalization from merging distinct API routes. The shared setter also serves non-category lists, so the model guard must pass those lists through unchanged. Reusing FalconCast's setter on a reorder preserves its null-selector row behavior.

## Verification record

- Built the standalone extension and MPP with the documented no-Gradle scripts; the shared MPE is embedded in the bundle.
- Morphe's own loader accepted the complete MPP and reported **4 patches, 5 options**, and compatibility with `com.falconnew.live`.
- Strict Desktop application to the supplied stock 4.3.4 (14) APK succeeded with all four patch cards explicitly enabled and validation on. Morphe applied every card, rebuilt the DEX/resources, and wrote the validated output APK.
- The user reports that the resulting MPP is working great on-device. This environment did not run its own device/emulator test.

## Re-audit checklist for a later FalconCast release

1. Confirm package, version name/code, signer, minSdk, and ABI set on a fresh official APK.
2. Re-resolve the response/config, startup-ad, notification, update, player-control, watermark-layout, category model, adapter, and row-bind structures.
3. Confirm `q7.c.c` (or its new-build replacement) remains the unique, non-empty category API identity; do not substitute visible titles.
4. Recheck all options in both on/off states, including manifest component removals and native-library dependencies.
5. Rebuild the standalone extension and MPP; verify the MPE is embedded at `extensions/playfy.mpe` and Morphe's loader discovers all cards and options.
6. Apply the complete default-on suite with strict validation to clean stock, inspect output DEX/resources/manifest, then test startup, promo surfaces, stream start, fullscreen/PiP, pin/move/unpin, restart persistence, selector-row behavior, and unchanged channel lists on-device before claiming a new build supported.
