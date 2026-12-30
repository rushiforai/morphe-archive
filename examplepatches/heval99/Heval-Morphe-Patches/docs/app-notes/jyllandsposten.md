# Jyllands Posten

`dk.jyllandsposten.jp`, `COMPATIBILITY_JYLLANDSPOSTEN`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.jyllandsposten.jp 2026.09.24 (versionCode 90322937, Google Play
arm64-v8a split set merged with APKEditor; launcher label "Jyllands Posten"; signer
CN=Rune Lippert, O=Jyllands-Posten, cert SHA-256 ceca81c9...15d0). Shared JP/Politikens
platform, 92k methods. Telemetry: Gemius audience (BaseEvent/NetpanelEvent/AudienceEvent
sendEvent), the JPPol Snowplow tracker (endpoint https://c.jyllands-posten.dk; the wrapper is
found by that string and its tracker emits through one void (payload) method) and Firebase
Crashlytics. "Disable telemetry" no-ops the three Gemius senders and the Snowplow tracker and
sets six Firebase manifest switches. "Disable ads" installs the webviewads extension's
blocking client on the article WebView: page content, consent and the paywall are untouched,
only ad/tracking hosts get an empty response. Smoke tests and CLI without -f pass; not run on
a device.

2026-11-08: the Firebase switches moved from the manifest to the bytecode (shared
forceFirebaseManifestSwitches), so the resource table is no longer re-encoded
(xml/allowed_media_library_callers had been renamed). The dex has no Firebase Analytics or
Performance, so only the Crashlytics arbiter getter and the Sessions override are forced.
Smoke-tested only; no CLI run or device run since.

2026-11-11: updated to 2026.10.15 (versionCode 90353255; Play arm64 build via gplaydl, same
signer); JyllandspostenSmokeTest passes. Two anchors widened: the article WebView is now an app
subclass of android.webkit.WebView (Disable ads accepts the framework class or a direct subclass),
and the Snowplow wrapper has three app-typed fields (the tracker is the one the wrapper
instantiates itself).

2026-11-11: fixed "Disable ads" replacing the app's own WebViewClient. The wrapper's configure
callback sets a WebViewClientCompat (link routing, page callbacks, its own
shouldInterceptRequest, renderer-crash handling) before the injected AdBlock.install, which used
to overwrite it. install() now reads the client back (API 26+) and wraps it in a client that
forwards every WebViewClient callback and only answers ad/tracking hosts itself; below API 26
it still replaces the client. The configure callback also calls MobileAds.registerWebView, whose
GMA client wraps whatever client it finds, so the two chain. Extension unit tests, smoke test and
CLI without -f pass; not run on a device.

## Until 25 December 2026, from inside the entry

2026-12-16: Disable telemetry's Snowplow hook moved one level down. The SDK's automatic screen-view,
lifecycle, install, crash and diagnostic observers call the tracker's track(Event): UUID directly and
bypassed the old wrapper-controller no-op; that tracker method (reached from the controller's only
UUID-returning call) now returns null at once, as stock does while paused, and the controller is stock
again. Same held 2026.10.15 APK and signer. JyllandspostenSmokeTest PASS; no Fingerprint declarations (anchors
are the endpoint string and call shape, matcher N/A). CLI without -f and the full stock-vs-patched
comparison (6 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-18: updated to 2026.11.20 (90405314, Play arm64-v8a, same signer). The app now bundles the
next-gen GMA SDK (never initialised by app code), whose own WebView setup matched the Disable ads wrapper
scan, so the scan skips ads_mobile_sdk/. JyllandspostenSmokeTest, CLI without -f and the full
stock-vs-patched comparison (7 methods: 6 telemetry + the wrapper hook) verified; runtime NOT_RUN.

## Newer notes

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
