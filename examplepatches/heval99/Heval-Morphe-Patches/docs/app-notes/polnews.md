# Politiken

`dk.pol.news`, `COMPATIBILITY_POLNEWS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.pol.news 4.1.4 (versionCode 300, Google Play arm64-v8a split set
merged with APKEditor; launcher label "Politiken"; the Play app-signing key, CN=Android,
O=Google Inc., cert SHA-256 a197b596...52e9). Shared JP/Politikens platform, 88k methods.
Telemetry: the Gemius audience senders plus Firebase Analytics/Crashlytics; "Disable
telemetry" no-ops the Gemius events, empties AnalyticsConnectorRegistrar and sets six
Firebase manifest switches. There is no Snowplow. "Disable ads" adds a blocking
shouldInterceptRequest to the app's WebViewClient, so only ad/tracking hosts get an empty
response; every other callback still runs. Smoke tests and CLI without -f pass; not run on a
device.

2026-11-11: updated to 4.1.5 (versionCode 301; Play arm64 build via gplaydl, same Play
app-signing key); anchors unchanged; PolnewsSmokeTest passes.

## Until 25 December 2026, from inside the entry

2026-12-18: updated to 4.1.6 (302, Play arm64-v8a, same Play app-signing key). PolnewsSmokeTest, CLI
without -f and the full stock-vs-patched comparison verified; runtime NOT_RUN.

## Newer notes

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
