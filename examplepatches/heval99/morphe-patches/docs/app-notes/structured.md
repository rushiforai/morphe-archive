# Structured

`io.unorderly.structured`, `COMPATIBILITY_STRUCTURED`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-27 against io.unorderly.structured 3.9.6 (versionCode 30533, APKPure XAPK
merged with APKEditor; signer CN=Android, OU=Android, O=Google Inc., cert SHA-256 9e808bcb...36bc
- the Play app-signing key). Kotlin/Compose app, R8-renamed, RevenueCat for "pro" and
"recurring_tasks"; PairIP is the licence-check wrapper only (LicenseClient, no VM shield), so a
re-signed stock build stops at LicenseActivity. Disable license check returns from
LicenseClient.checkLicense(Context). Enable Premium: the app's only CustomerInfo consumer is a
static (CustomerInfo) mapper that reads entitlements.active.keySet() and tests "pro" and
"recurring_tasks"; the patch loads 1 into the "pro" answer right after Set.contains.
StructuredSmokeTest asserts both hooks. The CLI (no -f) applies both; resources.arsc and
AndroidManifest.xml stay byte-identical.

## Until 25 December 2026, from inside the entry

2026-11-03: updated to 3.9.6 build 30537 (versionCode 30533 -> 30537, Play arm64 build
via gplaydl, same Play signer), both patches apply unchanged; smoke + CLI without -f.

2026-11-03 emulator: patched cold starts reach MainActivity (stock stops at the PairIP licence screen), no crash.

2026-12-03: updated to version 4.1.0 (versionCode 41040, Play arm64 merged, same signer). The entitlement method is unchanged
(R8 rename and state-class rename only; OK-unique on the real matcher), the inline "pro" finder and LicenseClient.checkLicense
are unchanged. Firebase Analytics is new in 4.1.0. Smoke test (fresh, 2026-12-03) + CLI without -f + whole-APK method diff verified; runtime not run.

2026-12-03: Disable telemetry added (4.1.0). Firebase Analytics via forceFirebaseManifestSwitches (no Crashlytics/Sessions/
Performance in the build); PostHog ("posthog-java" 6.6.2, host us.i.posthog.com): the two void(ArrayList) uploads (/batch
events and /s/ replay snapshots) in the class holding the "/batch" string return early, the flags and remote-config
reads are kept; Sentry: SentryAndroid.init (found by "Fatal error during SentryAndroid.init(...)") returns early, the one
entry for both SentryInitProvider and Application.onCreate, no manifest edit. RevenueCat and FCM untouched.

2026-12-07: updated to 4.1.0 (41041, Play arm64-v8a, same signer). StructuredSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-13: updated to 4.1.1 (41042). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.

2026-12-18: updated to 4.1.2 (41044, Play arm64 merged, same signer). StructuredSmokeTest, CLI without -f (all three
patches applied) and the stock-vs-patched comparison (only the 8 intended methods changed) verified; runtime NOT_RUN.

## Newer notes

2026-12-25: updated to 4.1.3 (41046). Smoke test, CLI apply without -f and the stock-vs-patched comparison PASS on 2026-12-26.

2026-12-26 (4.1.3, emulator): starts and shows the main screen, no crash; the patched features were not checked.
