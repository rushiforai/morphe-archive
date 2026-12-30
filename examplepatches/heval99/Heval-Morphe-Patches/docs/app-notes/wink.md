# Wink

`com.meitu.wink`, `COMPATIBILITY_WINK`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-28 against com.meitu.wink 3.21.5 (versionCode 32105, merged Play split
set, base + arm64 + xxhdpi; signer CN=meitu, O=meitu Inc, cert SHA-256
5fff7312661f889266713284367684b0356f63ef52a7ed00200dbad5c6244652). No PairIP, DexGuard or
other shield. Ads run through Google Mobile Ads and AppLovin MAX mediation; the app's own
com.meitu.business.ads wraps them. Disable ads neuters the public GMA/MAX load and show
hooks and keeps MaxAdView GONE. Premium (AccountSdkLoginSsoCheckBean/AccountVipBean) is
server-populated and is not patched. (The 2026-11-28 note that no third-party telemetry SDK
was found was wrong for 3.22.5, see below.) Smoke-tested, CLI without -f and decompiled;
runtime NOT_RUN.

2026-12-16: Disable telemetry added on 3.22.5 (same APK and signer). 3.22.5 bundles Firebase
Analytics (no Crashlytics/Sessions/Performance), Adjust and the Facebook SDK (kept for login).
Firebase Analytics switches forced (shared helper); FacebookSdk.getAutoLogAppEventsEnabled /
getAdvertiserIDCollectionEnabled answer false, publishInstallAsync and the App Events core
logEvent ("app_events_killswitch") + enqueue ("fb_mobile_activate_app") return at once. Adjust
is left stock: wink-global.go.link deep links resolve via processAndResolveDeeplink, which
only calls back from an initialised SDK, and the app never calls trackEvent/trackAdRevenue.
Meitu first-party analytics untouched. WinkSmokeTest; matcher/CLI/runtime state in
docs/patch-candidates.md (round 4).

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 3.22.5 (32205, Play arm64-v8a, same signer). WinkSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-19: updated to version 3.24.5 (versionCode 32405, Play, same signer), no patch code changed.
Smoke test and FingerprintProbe pass; CLI without -f applied the default patches. Runtime NOT_RUN.

## Newer notes
