# CricPK 2.5 (build 8) — investigation, patch paths, and verification

**Package:** `com.pro.cricpk`

**Supported build:** 2.5, version code 8; universal APK

**Stock APK source:** Official Telegram channel: [t.me/downloadCricpktv](https://t.me/downloadCricpktv)

**Patch bundle:** the CricPK support is built into the normal GinArena MPP release. Select both CricPK patch cards for the combined ad/restriction and playback-controls behavior.

> This document records the observed build-8 implementation paths so a future app update can be re-audited from disassembly. Cryptographic key material, IVs, encoded secrets, signer fingerprints, and server addresses are intentionally not reproduced here.

## Patch cards

| Patch | Default | Purpose |
|---|---:|---|
| **Remove ads & restrictions** | On | Suppresses CricPK-controlled promotional/ad paths and Telegram prompt; retains configurable notification, update, environment, and native/telemetry behavior. |
| **Hide playback controls at stream open** | On | Prevents automatic controller display at stream open and re-hides controls after fullscreen transitions. Controls remain available on demand. |

### Options on “Remove ads & restrictions”

| Option | Default | Effect |
|---|---:|---|
| Hide promo announcement bar | On | Hides the scrolling message ticker in the Events and Player layouts. |
| Remove push notifications | On | Removes the app's push-delivery manifest entries and skips notification permission prompts. |
| Bypass update & force-update screen | On | Skips configured update gates on Splash startup and Player exit. |
| Bypass root & sniffer checks | Off | Optional bypass for root, proxy-certificate, capture-app, and startup tamper lockouts. |
| Strip native & telemetry bloat | Off | Removes selected telemetry components and native libraries. It does not claim to remove every analytics/Firebase/media component. |

The controls patch is a separate card and is not one of those five options.

## 1. Build-8 landmarks

CricPK's resources are renamed/obfuscated. Resolve resource identifiers from `resources.arsc`; do not assume readable layout filenames or hard-code a path from another build.

| Landmark | Build-8 finding | How it is used |
|---|---|---|
| Main player | `androidx.media3.ui.PlayerView`, resource ID `player_view` (raw ID `0x7f0a0237`) in the activity-player layout; the player is backed by `PlayerActivity.f0`. | Distinguish the main player from unrelated/floating views; set its Media3 `auto_show` policy. |
| Main player layout | Current build's obfuscated entry is `res/zQ.xml`; the main player uses the `player_controller` layout (raw ID `0x7f0d00b0`). | Locate by tag, resource ID, and controller ID, not the filename alone. |
| Fullscreen transition | `PlayerActivity.F()V`, with state field `r0`, player field `f0`, and two orientation branches. | Re-hide controls on both transition exits. |
| PlayerView hide method | `PlayerView.b()V`; in this build it delegates to the controller's hide method. | Reuse the stock hide operation rather than removing or disabling controls. |
| Remote config parse | `ha/b.n(Context, ProApplication, JSONObject)`; ad/start-promo configuration lands in fields D/E/F/G. | Blank those configuration fields before UI consumers receive the config. |
| Playback external-ad route | `PlayerActivity.y(Intent)` reads the external-ad configuration before opening the stream. | Force the app-controlled browser-launch branch to skip. |
| Telegram prompt | `mc/p.a(Context, String)` is the shared dialog/URL entry point. | Keep this entry point inert so callers cannot open the automatic join prompt/link. |
| Promo ticker layouts | `res/i8.xml` and `res/zQ.xml`; the Android ID key is `message_txt`. | Apply the existing visibility option without editing unrelated views. |

Resource filename mappings are build-specific. On a new build, re-check the key-to-ID table and scan all candidate XML entries for the player element and its controller reference.

## 2. App-controlled ad and Telegram paths

The config parser's fields D/E/F/G carry the banner/startup-promo URL and action values into the home/event and startup/player surfaces. The patch writes empty strings to those model fields at parse time; this stops the downstream event-list banner and startup promo from being populated by those values.

Playback has a separate external-ad route. The stock `PlayerActivity.y(Intent)` checks the configured external-ad enable flag and URL and can hand the URL to the system browser before playback. The patch rewrites the conditional flow to skip that launch. It does not alter stream resolution or the Media3 player binding.

The app's automatic Telegram prompt goes through `mc/p.a(Context,String)`. Returning immediately there suppresses the dialog and its automatic link handoff; no manual navigation UI is globally removed by this change.

Ads embedded directly in upstream media/playlist content are server/stream content, not an app-controlled banner or browser-launch path, and are outside these edits.

## 3. Playback controls at stream open

The stock main-player XML leaves Media3 `auto_show` at its default. The resource half resolves `id/player_view` and `layout/player_controller` from the APK resource table, finds the matching main PlayerView, and sets `app:auto_show="false"`.

The bytecode half validates `PlayerView.b()V`, then inspects `PlayerActivity.F()V`. The method has two branches for embedded/fullscreen orientation changes. One call to `f0.b()` is inserted immediately before each branch's `return-void`, so switching either direction re-hides the controller. The patch checks the `r0` state access, expected `f0` loads, orientation/resize operations, return structure, and branch targets before editing. It fails closed if the audited shape changes.

This policy hides automatic display; it does not remove buttons or block touch/remote input that calls the controller to show itself.

## 4. Options: push, updates, environment, native/telemetry

- **Push:** the default-on option removes the notification permission and app/FCM delivery components from the rebuilt manifest. With the option off, the stock declarations remain.
- **Update gates:** the default-on option bypasses the configured Splash and Player update comparisons and removes the update-install permission. With the option off, the original comparisons remain.
- **Environment checks:** default off. When enabled, it bypasses the audited root/proxy warning and lockout paths, delegates the proxy trust callbacks to platform trust behavior, and neutralizes the app's startup tamper conjunction. Keep it off unless the app blocks the device.
- **Native/telemetry bloat:** default off. When enabled, it strips a selected set of telemetry components and unused native libraries; it intentionally preserves the startup/remote-config dependencies needed by the app. This is selective cleanup, not a claim of zero analytics.
- **Decoder / re-signing support:** the patch replaces the stock signer-bound native response decoder with the audited Java-compatible transform and neutralizes the native library initializer. Its cryptographic parameters are not documented here. Preserve them only in source and keep them out of public docs, examples, logs, and screenshots.

## 5. Verification record

Applied the combined MPP to the exact stock build-8 APK with both patch cards enabled and Morphe validation on. Three profiles were rebuilt: default options, all five options enabled, and all five disabled. Each run succeeded with both patch cards applied and no failed patches.

The emitted-code verifier (`tools/re/verify_cricpk_patched_code.py`) checks the rebuilt DEX and resource table—not only patch reports or marker strings. It confirms the ad config fields are blanked, Telegram entry is return-only, external-ad browser launch is skipped, and the player layout and both fullscreen exit paths contain the controls edits. It also compares push/update/environment/native option behavior to stock in the on/off profiles.

| Profile | Register audit | Invoke argument audit |
|---|---:|---:|
| Defaults | 774,166 instructions / 27,676 methods / 0 invalid registers | 172,843 invokes / 0 mismatches |
| All five options on | 774,085 instructions / 27,676 methods / 0 invalid registers | 172,505 invokes / 0 mismatches |
| All five options off | 774,166 instructions / 27,676 methods / 0 invalid registers | 173,075 invokes / 0 mismatches |

All three APKs were unsigned static-validation outputs. The user has since reported that the combined CricPK patch is working well on their device; this environment did not run a device/emulator session itself.

## 6. Re-audit checklist for a later CricPK release

1. Confirm package, version name, version code, ABI set, signer compatibility, and current stock APK before touching any anchor.
2. Disassemble both DEX files and identify callers for the promo config fields, Telegram launcher, external-ad URL, and PlayerView binding.
3. Resolve player and controller resource IDs from the new `resources.arsc`; find the main PlayerView by both its ID and controller-layout reference.
4. Recheck `PlayerView.b()V` and the complete fullscreen method's state field, player field, return paths, and branch destinations. Do not copy obfuscated method names from another app/build.
5. Build the MPP and apply to a clean stock APK in default, all-on, and all-off option profiles. Inspect emitted DEX/XML/manifest output.
6. Run README checks and whole-DEX register/invoke audits. Install and test stream open, fullscreen transitions, controls on demand, push/update behavior, and playback on device before calling a new build runtime-verified.
