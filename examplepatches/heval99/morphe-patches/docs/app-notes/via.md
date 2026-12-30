# Via

`mark.via.gp`, `COMPATIBILITY_VIA`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-15 against mark.via.gp 7.3.3 (versionCode 20260823, single universal
APK, no native libs; signer CN=Various Tu, C=CN, SHA-256 3df7f89d...a390, same on APKMirror
and APKPure; Play developer Tu Yafeng). No packer or shield. Launcher label "Via". The
app and the bundled Firebase SDK are R8-renamed (FirebaseAnalytics keeps its class name, but
logEvent is a(String, Bundle) and setAnalyticsCollectionEnabled is stripped). Telemetry is
Firebase Analytics only; the tracker's crash method logs locally and Crashlytics never starts
(no FirebaseInitProvider) [wrong, corrected 2026-12-15 below: Crashlytics does start, and the
manifest edit is gone]. Disable telemetry: the tracker's event sink (7.3.3: t8/b.a;
7.6.1: n81.a, found by its (String, Map)V shape plus its call to FirebaseAnalytics' only
(String, Bundle)V method) returns at once, and the manifest gets firebase_analytics_collection_deactivated =
true for the automatic events. The tracker init (t8/f.i) is left alone, because the hub
queues events until a tracker registers. The remote config fetch (c.viayoo.com/api/frontend),
which carries identifiers, is deliberately left alone as functional (it drives app
features), as are update/sync (app.viayoo.com), report-abuse and the ad-block filter list
downloads. ViaSmokeTest asserts the sink and the manifest switch. CLI (no -f) rewrites only
the sink plus the manifest; apkanalyzer shows return-void first in the sink and the meta-data set
to true. Emulator (FA verbose logging): stock logs 5 events (first_open, session_start,
fetch_conf, channel_new_unknown, search_google); patched logs "App measurement deactivated via
the manifest" and 0 events; browsing, search, bookmarks, settings and ad blocking work. The
manifest edit re-encodes resources; the UI was checked in English only.

## Until 25 December 2026, from inside the entry

2026-11-13: updated to 7.4.1 (versionCode 20261113); signer unchanged; smoke test passed.

2026-11-27: updated to 7.5.0 (versionCode 20261125); signer unchanged. Smoke test passed; CLI without -f applied every patch. Runtime not run. 7.4.1 dropped.

2026-12-10: updated to 7.6.1 (versionCode 20261210, same signer). ViaSmokeTest passed; CLI 2.1.1
without -f applied Disable telemetry (output C4B36943D40008C6EFFB68B3507E711627FCB9AAFA844A9BAD8EDF48F581FDD4);
independent apply byte-identical, resource table ID/value-equivalent. Runtime NOT_RUN.

2026-12-15: Disable telemetry corrected. The claim above that Crashlytics never starts was wrong: the
tracker's constructor calls FirebaseApp.initializeApp (R8-renamed) and ComponentDiscoveryService
registers CrashlyticsRegistrar. The AndroidManifest.xml edit (a resource patch, rule 12) is replaced by
forceFirebaseManifestSwitches (Analytics deactivated TRUE + ad ID FALSE, Crashlytics arbiter getter
false; Sessions/Performance absent), anchored on the Firebase key strings and the "Crashlytics
automatic data collection " log line; the tracker sink hook stays. ViaSmokeTest asserts the forced
reads, the sink, and that no resource patch runs (manifest and resources.arsc byte-identical);
FingerprintProbe (1 OK-unique), CLI without -f and the full stock-vs-patched comparison (4 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-24: "Strip tracking parameters" (opt-in): the copy helper (IS_SENSITIVE string, setPrimaryClip) and
the share sheet helper (ACTION_SEND strings). The hand-over to an external download manager keeps its link.
BrowserExtrasSmokeTest; seen on the emulator.

2026-12-24: updated to version 7.7.0 (versionCode 20261222, same signer). Smoke test and real matcher pass;
CLI without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison of the
defaults: 4 methods in 3 classes, manifest unchanged. Opened on the emulator without a crash; the patched
features were not tried there.

## Newer notes
