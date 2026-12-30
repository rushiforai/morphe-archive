# Hevy

`com.hevy`, `COMPATIBILITY_HEVY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-13 against com.hevy 3.1.16 (versionCode 3325935, XAPK base + arm64 + en +
mdpi splits merged with APKEditor). Hevy is React Native on Hermes: the Pro logic is Hermes
bytecode (HBC v96) in assets/index.android.bundle, which ships in the base split, so patch a
merged APK. No expo-updates or CodePush, so no OTA bundle replaces the patched one.
  - Unlock Pro (rawResourcePatch): hevy/pro/HermesBytecode parses the HBC header, function
    headers and string table; the locator resolves the string ids of
    "isProStatusOverrideEnabled", "is_pro" and "isWithinProOfflineGracePeriod" and requires
    exactly one function whose bytecode holds all three as operands: HevyProStore's isPro
    getter (#32111 at 0x11b9d9c in this build, cross-checked with hermes-dec 0.1.7). Its first
    4 bytes become LoadConstTrue r0; Ret r0 (length-preserving; the footer SHA-1 is not checked
    at runtime). arandomhooman's fixed byte signature (isWithinProOfflineGracePeriod prologue, 3.1.0)
    no longer matches. Server-side limits (cloud-backed Pro features, Hevy Coach) stay locked.
  - Block telemetry & trackers (ported from kveld9): RNSentryModuleImpl.initNativeSdk
    resolves true without SentryAndroid.init; Adjust PackageHandler addPackage/
    sendFirstPackage, Facebook AppEventQueue.flush and Amplitude AndroidContextProvider.prefetch
    return at once; isLimitAdTrackingEnabled and Branch.isTrackingDisabled -> true; Amplitude
    getLegacyEvents resolves an empty array; SentryInitProvider/SentryPerformanceProvider are
    disabled in the manifest. Firebase Messaging, push and RevenueCat are untouched.
The bundle's trailing 20-byte SHA-1 is recomputed after the edit. HevySmokeTest asserts the
rewritten getter, the footer and every telemetry hook; a CLI decompile (no -f) shows only the
getter's first bytes and the 6 telemetry classes changed. On the emulator the patched bundle
loads through Hermes and the app reaches its welcome screen like stock (no crash or JS
error); Pro screens need an account and were not reached.

Verified 2026-10-14 against 3.2.0 (versionCode 3364731, XAPK merged, arm64; the owner keeps
only the latest verified version). The bundle is still HBC v96; the three strings still
pick exactly one function, the isPro getter (#33380 at 0x122b846, same 99-byte body as
3.1.16), and no new function reads is_pro or bypasses it. The bigger RevenueCat SDK is
only reached from JS (no app-side native entitlement check). All telemetry hooks and both
Sentry providers are unchanged; HevySmokeTest passes.

Emulator 2026-10-14 (3.2.0): not runtime-tested; the merged APK fails to load libreactnative.so on the
x86_64 emulator for stock and patched alike. Smoke test and CLI (bundle bytes + SHA-1 footer) pass.

2026-10-25: updated to version 3.2.2 (versionCode 3398745; APKPure XAPK merged, same signer).
Unlock Pro is unchanged (the three strings still pick one getter). 3.2.2 R8-renames the
Sentry, Facebook, Amplitude and Branch SDK classes, so Block telemetry & trackers is
re-anchored: Sentry on the RNSentryModule.initNativeSdk bridge method (the renamed Impl's
only caller); Facebook on AppEventQueue.flushAndWait (V6.n.n) by the APP_EVENTS_FLUSHED /
_NUM_EVENTS_FLUSHED intent strings, which every flush path reaches; Branch.isTrackingDisabled
(Mg.e.r0) as the ()Z the RNBranchModule.isTrackingDisabled bridge method calls. Amplitude's
isLimitAdTrackingEnabled and prefetch are gone (unused, removed by R8), so the two ad-ID
readers (a$a.t by the getAdvertisingIdInfo/isLimitAdTrackingEnabled reflection strings,
a$a.s by limit_ad_tracking/advertising_id) return null instead. Adjust PackageHandler and
Amplitude getLegacyEvents are unchanged by name. FingerprintProbe: all three new fingerprints
OK-unique; HevySmokeTest passes. CLI (no -f) applies both patches: exactly 8 methods change
(the hooks above), the Hermes bundle Pro bytes + SHA-1 footer, and the two Sentry providers
are disabled; no string value changed (rule 12). flushAndWait is broader than the old flush
hook (the timer and event-count flushes reach it too). Not runtime-tested: libreactnative.so
still doesn't load on the x86_64 emulator.

2026-11-07: updated to 3.2.5 (Play arm64 build via gplaydl, versionCode 3431793, same signer), all patches apply unchanged; smoke + CLI without -f.
Real-device check (Android 15, arm64), patched build: cold start to sign-up (no account),
no crash log.

2026-12-22: updated to version 3.6.1 (versionCode 3531108, Play, same signer), no patch code changed.
HevySmokeTest PASS, CLI 2.7.0 --validate without -f applied both patches, full comparison: 7 changed methods
and the Hermes bundle. Runtime NOT_RUN.

2026-12-22 (#303): "Start on the Workout tab" (opt-in): a launcher start hands React Native's
Linking.getInitialURL the app's own link to that tab; a start from a real link keeps its link. The route was
read from the Hermes bundle. Runtime NOT_RUN: the tabs need a signed-in account.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 3.2.6 (versionCode 3440487): all fingerprints unique on the real matcher; smoke test passed.

2026-11-13: updated to 3.2.7.1 (versionCode 3449157, same signer). The old 3.2.2 anchors
(Mg.e.r0, a$a.t / a$a.s) were replaced by two re-anchors in "Block telemetry & trackers":
Amplitude CachedInfo <init> (strings getAdvertisingIdInfo / limit_ad_tracking, both ad-ID
readers inlined) has its trackAdid flag (first Z iget of the outer provider class tested by
the next branch) forced to 0; Branch has no isTrackingDisabled any more, so the tracking
field (stored from "bnc_tracking_state" in the Branch constructor) is read directly and
every iget-boolean of it (10 reads in 10 methods, incl. the RN bridge isTrackingDisabled)
is forced to true, so the reload that R8 inlined into onActivityStopped (a store) can no
longer turn tracking back on after the app goes to the background. Verified: FingerprintProbe on
the real matcher, smoke test, CLI without -f, apkanalyzer disassembly.

2026-11-22: updated to version 3.2.8 (versionCode 3461877, same signer). Smoke test passed; CLI 2.1.1 without -f applied every patch; whole-APK method diff: only the intended methods changed (Hermes bundle isPro getter, two Sentry manifest providers, dex hooks); aapt2 string values unchanged. Runtime not run.

2026-11-27: updated to version 3.3.0 (versionCode 3474951). The Facebook SDK is gone from 3.3.0, so step 3 of
"Block telemetry & trackers" was removed. Smoke test passed; CLI without -f applied every patch. Runtime not run. 3.2.8 dropped.

2026-12-11: Play now serves 3.5.0 (3507000), but its Hermes bytecode is v99; the patch
parser supported only v96 (HermesBytecode.kt), so 3.5.0 was blocked.

2026-12-15: updated to 3.5.0 (versionCode 3507000, goopdl arm64-v8a, same signer). The bundle
is Hermes V1 bytecode v99, so HermesBytecode now reads v96 and v99 (anything else fails):
v99 has a 12-byte SmallFuncHeader (offset:25 paramCount:5 loopDepth:2 | size:14 name:8
numberRegs:5 nonPtrRegs:5 | frameSize, caches, flags), a 36-byte large header found at
(name << 24) | offset, and 20 header u32 fields; the string table is unchanged. Format from
facebook/hermes tag hermes-v260318099.0.0 (a2004344) vs the v96 tag
hermes-2025-09-01-RNv0.82.0 (265ef62f). v99 opcodes: LoadConstTrue 0x95, Ret 0x76, so
Unlock Pro writes 95 00 76 00. The three strings still pick exactly one function, "get
isPro" (#19848 at 0x1379bfe, 95 bytes, not shared), which still reads the override,
subscription.is_pro and the grace period and returns booleans in r0. Telemetry anchors
unchanged. Smoke test and real matcher passed; CLI 2.7.0 without -f applied both patches and the full
comparison shows only the getter's 4 bytes + SHA-1 footer, the 15 dex hook methods and the 2 Sentry manifest
attributes changed. Runtime not run. 3.3.0 dropped.

2026-12-15: Block telemetry no longer edits the manifest; SentryInitProvider/SentryPerformanceProvider
onCreate return true at once instead. Any resource patch re-encodes the whole resource table, which
renamed four long react-navigation drawable names (the header back icon React Native finds by name).
HevySmokeTest, CLI without -f and the full stock-vs-patched comparison (17 methods changed: the 15 earlier
telemetry hooks and the two Sentry onCreate; manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-19: updated to version 3.6.0 (versionCode 3507525, Play, same signer). The Branch SDK is gone
from the app (no io.branch classes or bnc_ strings), so Block telemetry & trackers drops its Branch
tracking-state step; HevySmokeTest fails if Branch comes back. Smoke test and FingerprintProbe pass,
CLI without -f applied the default patches. Runtime NOT_RUN.

2026-12-24: updated to version 3.6.2 (versionCode 3533118, same signer). Smoke test and real matcher pass;
CLI without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison of the
defaults: 7 methods in 6 classes and the JS bundle, manifest unchanged. Runtime BLOCKED: the stock app does
not start on the x86_64 emulator either (libreactnative.so).

## Newer notes

2026-12-26, 3.6.2: "Disable rating prompts" and opt-in "Hide feed cards", both in the Hermes bundle (v99 only). All bundle
patches now write through `editHevyBundle` (HevyBundle.kt), which reads the file as the patch before left it and renews the
SHA-1 footer. Rating: `nthWorkoutRatingPromptBehaviour` returns its own "do-nothing", `get hasDisabledReviewRequests` returns
true (only the feed's review card asks it); the user's own rate entry stays. Feed: `get topCell` fills a list with every card
that is due and returns the first. The promotion is jumped over and the function returns behind the payment card
(gracePeriodCell), which is an account notice and stays. Every name the function reads is on a list in the patch, so a new
card fails the build instead of vanishing. Stock lacks both: the bundle has no name for hiding feed cards, promotions or reports and no feed settings; a card can only be
dismissed itself, and disabled_review_request is the answer to the question once it was asked. Offsets and bytes were
checked on the held bundle with a script. Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the
stock comparison pass. Runtime not run: the app does not start on the emulator, see above.
