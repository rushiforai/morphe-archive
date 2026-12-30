# TV 2 Play

`dk.tv2.tv2play`, `COMPATIBILITY_TV2PLAY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.tv2.tv2play 2026.10-1 (versionCode 90851, Google Play
arm64-v8a split set merged with APKEditor; signer CN=Bjarne Lundgren, OU=Digital, O=TV 2,
cert SHA-256 ed472cfc...e819 - the same key as TV 2 Nyheder). Native Kotlin app.
  - Disable telemetry: Google Analytics for Firebase (the full measurement SDK is bundled) is
    switched off through the manifest switches. Bugsnag stays on: this app builds the Client
    inline in PlayApplication.onCreate, so there is no start call to drop (unlike TV 2
    Nyheder). Firebase Messaging (push) is left alone.
  - No billing client: the subscription is a TV 2 account state, so there is nothing for
    Enable Premium to hook. (The 2026-11-08 "no ads" finding missed the player library's
    client-side IMA prerolls; see 2026-12-15 below.)
Smoke-tested; not run on a device.

## Until 25 December 2026, from inside the entry

2026-11-22: updated to 2026.11 (versionCode 90852, Play arm64, same signer). Smoke test passes, no anchor changes. Smoke test, CLI 2.1.1 without -f and a 1-method whole-APK diff done; not run on a device.

2026-11-28: updated to 2026.12 (90853), Play, same signer; anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN.

2026-12-15 (same 2026.12 APK, signer checked): added Disable ads (ImaAdStreamController.verify: the ad URL
isBlank checks answer true, so client-side IMA ad breaks end through the app's empty-ad path; "Dai"/Yospace
live paths stock, so ads stitched into live channels remain) and Disable rating prompts
(InAppReviewHelper.requestReview); Disable telemetry now also stops Adobe (trackState/trackAction/
lifecycleStart, AdobeMediaTrackerWrapper; push registration kept), the Nielsen wrapper and NPAW (initNpaw,
feature-flag NpawPlugin components). Anchors are kept dk.tv2 class/method names plus SDK call filters.
Tv2PlaySmokeTest, FingerprintProbe (4 OK-unique), CLI without -f and the full stock-vs-patched comparison
(23 methods changed, all intended; resources unchanged, the manifest edit is the existing telemetry
meta-data) verified; runtime NOT_RUN.

2026-12-18: updated to 2026.12-1 (90854, Play arm64-v8a, same signer). Tv2PlaySmokeTest, CLI without -f
and the full stock-vs-patched comparison verified; runtime NOT_RUN.

2026-12-23: opt-in "Hide main tabs" (Live and Search passed over while the bar is drawn) and "Disable update prompts"
(optional dialog only). Read in the 2026.12-1 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes
