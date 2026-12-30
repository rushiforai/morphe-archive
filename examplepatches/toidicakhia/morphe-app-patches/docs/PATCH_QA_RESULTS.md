# Locket emulator run, partial results

Build under test: patched Locket 2.6.2 (vc 688) from /tmp/opencode/locket-262/locket-262-patched.apk, bundle 1.16.2, 89 patches applied. Emulator-5554, API 35, x86_64, logged in to a real account. No crashes in logcat during the run.

## PASS (observed)
- L012 grid: shows, not in saved photo
- L015 timer: 3s countdown, Cancel button, single capture
- L013/L113 viewfinder drawer: Grid, Timer, Mic, Drafts all open and work
- L072 mic toggle: toast "Mic OFF", icon changes (recording not tested)
- L074 drafts: photo draft saved, survives force-stop, opens, deletes with confirm (video draft not tested)
- L023 captions studio: card saved, count 1/16 persisted after force-stop (17th card, gradient types not tested)
- L093 location spoofer: preset applies; lat 999 clamps to 90; reset restores real
- L095 time spoofer: -6h applies; garbage text rejected; reset OK
- L094 streak spoofer: preset works; 99999 clamps to 36500; reset OK
- L030 default to back camera: rear (id 10) opened on 3/3 cold starts
- L016/L019/L038 zoom: front cycles stops; rear camera on this AVD is fixed 1x so no change is correct
- L065 history search: zero-match state and Show all work; bookmark toggles with toast
- L085 remote config explorer: snapshot searchable, shows gold/subscribe overrides
- L058/L105 gold keys: android_subscribe_gold_button_enabled=false, gold_subscription_override=true

## Possible bug
- L114 VIP auto-save prompt shows raw UID (XHa9pQI8KT6bPhA77aFM) instead of friend name "Lin" and would create Pictures/Locket/<UID>. Needs a retest and a stock comparison.

## Not tested
Everything else. Needs a second account, sending to real friends, a PIN/fingerprint, microphone/torch/ultrawide hardware, widgets, notifications, or rebuilding with default-off patches enabled (about 28 patches).

# 1.1.1.1 6.38.12 WARP patches run

All 16 patches tested with Tinydroid and `warp_1111_api36` (Android 16, GMS, ARM64 translation bridge, WARP connects for real), bundle 1.16.4. All 16 PASS after fixing the 3 bugs below (re-verified on the emulator).

## Bugs found (confirmed on device, fixed)

- **WARP-001 — Disable analytics / telemetry crashed the app.** `zzdq.<init>` returned right after the `Object` super call, leaving `AppMeasurementSdk` null, so `AnalyticsConnectorImpl.<init>` threw an NPE: the standalone build died right after onboarding and the default bundle logged `Failed to initialize Firebase` on every cold start. Fixed by stub-assigning `zzdq`'s final fields (`a`, `b`, `e`, `d`) before returning and no-oping `zzdq.i(zzdq$zza)`.
- **WARP-002 — Hide upsell and referral UI left most upsell visible.** Settings still showed the `Upgrade to to WARP+` banner and `Give your friends a faster Internet too` card, Account still showed the upgrade subtitle, `Upgrade to UNLIMITED` and share row, and the drawer still showed upsell copy. Fixed by hiding those views in `WarpSettingsActivity`, `AccountPersonalFragment` (+ observer) and the drawer fragments.
- **WARP-003 — Tunnel protocol picker checkmark stayed on Auto.** Forced `tunnelProtocol` was written to `AppConfiguration`, but the picker reads `WarpDataStore.e()` (`user_forced_tunnel_protocol`), which the patch never set. Fixed by falling back to the forced protocol in `WarpDataStore.e()`.
