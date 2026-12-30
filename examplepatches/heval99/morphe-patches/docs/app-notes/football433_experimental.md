# 433

`com.football433`, `COMPATIBILITY_FOOTBALL433_EXPERIMENTAL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Same app, used only by "Disable telemetry", so Morphe Manager flags it as experimental
(2026-10-17, 2.3.548 / versionCode 868; smoke- and decompile-checked, effect not visible on
the emulator, see below). The manifest gains
io.sentry.enabled=false: Dart starts Sentry Android through JNI, the SDK applies the manifest
before Dart's options callback (which never calls setEnabled) and Sentry.init stops when
disabled; Dart's envelopes go through the native SDK. UXCam: the flutter_uxcam
startWithConfiguration handler ((Map, Result)V with "userAppKey" and
"enableMultiSessionRecord") answers false at once, and every static void UXCam.start*
returns at once. Airship: AirshipConfigOptions$Builder.getAnalyticsEnabled answers false
(push and channel registration stay; event-triggered in-app automations stop). Branch: both
flutter_branch_sdk readers of the "branchAttributionLevel" argument (init and
setConsumerProtectionAttributionLevel) get "NONE" (tracking disabled, deterministic deep
links only; share links may come out in long form). Not covered: Segment and the app's own
analytics.prod.by433.com collector, both sent by Dart over HTTP with keys from
flutter_assets/env/.env.prod (blanking them could make Dart throw). Firebase Analytics is
not bundled: the GMA measurement client disables itself, so no Firebase flag is set.

Decompile-checked 2026-10-17 (every hook and the one-line manifest change). On the emulator
neither stock nor patched logged Sentry, UXCam or Branch lines, so the effect can't be told
apart there; Airship push work still runs, as intended. Stays experimental.

2026-10-23: moved to 2.3.585 with the main entry (telemetry anchors unchanged apart from R8 renames).

2026-11-07: updated to 2.3.608 together with the main entry; all patches apply unchanged; smoke + CLI without -f.

2026-11-25: updated to 2.3.646 together with the main entry (see there for the anchor diff).

2026-12-13: updated to 2.3.674 together with the main entry. R8 inlined the flutter_uxcam handler into the
plugin's onMethodCall and the OnVerificationListener callbacks into the SDK's dispatch (the interface has no
methods left), so the UXCam step now works at the SDK level: UXCam.addVerificationListener does not register
the listener and answers it the SDK's own way on verification failure (check-cast to the plugin listener,
read its Result, success(Boolean.FALSE)), the dispatch found as the one method that walks the listener list
and answers FALSE. Dart's startWithConfiguration future still completes with false. Branch: R8 also inlined
both "branchAttributionLevel" readers into the plugin's onMethodCall (key string hoisted) and unboxed the
BranchAttributionLevel enum, so each read is now found as the MethodCall.argument(String) result that reaches
the unboxed valueOf(String)I ("No enum constant io.branch.referral.Defines.BranchAttributionLevel."); "NONE"
still goes into the result right after the read (2 reads). The UXCam static start API, Airship and Sentry
steps are unchanged. Smoke test and matcher probe (both Branch fingerprints OK-unique) pass, as do CLI 2.7.0
without -f and the full stock-vs-patched comparison; runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-17: updated to version 2.3.688 together with the main entry; CLI without -f and the
full comparison show only the intended telemetry hooks and io.sentry.enabled=false. Runtime NOT_RUN.

## Newer notes
