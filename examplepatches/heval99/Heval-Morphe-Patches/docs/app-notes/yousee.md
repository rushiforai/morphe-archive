# YouSee Play

`yiuo.mobile.tv`, `COMPATIBILITY_YOUSEE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against yiuo.mobile.tv 13.11.0 (versionCode 130110000, owner-supplied
APKCube .apks merged with APKEditor, arm64-v8a; launcher label "YouSee Play"; signer
OU=YIOU, O=YouSee A/S, cert SHA-256 54c2ab66...b9c2). Native Android app, 118k methods.
No ad SDK is used at all: there is no ad-unit string and the app code never references a
public ad API, so there is nothing for "Disable ads". Telemetry: Firebase Analytics,
Crashlytics, Performance and Sessions are registered as components and collect
automatically; AppsFlyer/Adjust/Branch/Amplitude appear only as strings (the old note that
Mixpanel is never referenced was wrong on 13.13.0, see 2026-12-15). "Disable telemetry" sets the five Firebase/ad-ID manifest
switches and removes Google Analytics from the Firebase component list; the other Firebase
components stay declared. The smoke test and the CLI without -f pass; not run on a device.

2026-11-08: the manifest switches moved to the bytecode (shared forceFirebaseManifestSwitches:
Analytics deactivated/ad-ID reads, the Crashlytics arbiter getter, the Sessions override and
the Performance collection reader), so the resource table is no longer re-encoded (13 id
names had come out as type_0x...). Smoke-tested only; no CLI run or device run since.

2026-11-11: updated to 13.12.0 (build 22025) (versionCode 130120000; Play arm64 build via
gplaydl, same signer); anchors unchanged; YouSeeSmokeTest passes.

## Until 25 December 2026, from inside the entry

2026-12-11: updated to 13.13.0 (build 22073) (130130000, Play arm64-v8a, same signer).
YouSeeSmokeTest 1/0; CLI 1/1 (output 99591C178D902DACD569EAA992B72A25FA2AC3156BB87C47B9F5E6066B4A7F93);
independent verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.

2026-12-15: "Disable telemetry" extended on the same 13.13.0 APK. The app does use Mixpanel 8.9.0
(MixpanelAPI built from the "mixpanel.token" config, used by its tracker hub and the uncaught
exception handler): hasOptedOutTracking() answers true, found as the only ()Z caller of the opt-out
reader with the library log "Cannot read opt out flag from sharedPreferences." + "opt_out_". Nielsen
DCR: the app's wrapper (found as the constructor outside com.nielsen that builds
com.nielsen.app.sdk.AppSdk) returns before building the AppSdk, and its five AppSdk users (loadMetadata,
play, progress, stop, end) return at once. The tracker hub itself (bookmark resume points) is untouched.
YouSeeSmokeTest, FingerprintProbe (2 OK-unique), CLI without -f and the full stock-vs-patched comparison (14 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

## Newer notes

2026-12-26, "Turn off next episode autoplay" (off by default; the app has no such setting). Followed in the dex of 13.13.0:
ExoPlayer's STATE_ENDED reaches the reducer of `BingeViewState(auto=` as one action, which sets `cancelled` (dismissed, or
no next episode) and `auto = !cancelled`. `auto` starts the next episode, `cancelled` closes the player. The patch makes `auto`
false there. The banner's Start button is another action and still starts the next episode; without a next episode, or after
Dismiss, the player still closes. The banner still counts down, and stays on the last picture at the end.
Not in stock: none of the Settings strings (channels, PIN, rentals, home device, subscription, account, log out) is about the
next episode; "autoplay" is only in the Cast library, and the unused label "Automatisk fortsættelse" has no user in the code.
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. Emulator: starts and
shows the same login page as stock. The feature itself is NOT_RUN, it needs a signed-in account: let an episode end, see that nothing starts, then tap Start.

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
