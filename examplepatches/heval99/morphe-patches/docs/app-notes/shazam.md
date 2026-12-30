# Shazam

`com.shazam.android`, `COMPATIBILITY_SHAZAM`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-05 against com.shazam.android 16.62.0 (versionCode 1606200,
APKPure universal). No ad SDK, no billing client, no shields in the dex, so
the only patchable surface is telemetry: FirebaseAnalytics.logEvent(String,
Bundle) is public and concrete, and FirebaseCrashlytics is fully public
(isCrashlyticsCollectionEnabled/recordException/log). No premium gate exists
(Apple-owned free app).

Verified 2026-10-11 against the same build: "Open in YouTube (Music)" rows come
from server config (streamingproviders[]: packagename + intent:// song/artist/album
URIs with package=<stock>;). Every consumer reads the StreamingProvider data class
(R8 Hn.u), found by its unique toString string "StreamingProvider(streamingProviderId=";
its only constructor (obj, String x5, Z) is hooked so p3..p6 pass through the shazam
extension's remap(). Cross-checked against the config parser (List-returning, strings
"packageName(...)"/"songUri(...)"/"albumUri(...)") constructing that class. The
manifest's <queries> lists only the stock packages (targetSdk 36), so the patch adds
the Morphe packages there too. Version names carry a build suffix ("16.62.0-261001");
the old bare "16.62.0" target made Manager/CLI skip Shazam patches (fixed 2026-10-11).
16.62.1-261006 (APKMirror bundle, merged) verified 2026-10-11: both patches' smoke
test + CLI without -f, and on the emulator with Morphe YouTube 21.20.405 / YT Music
9.18.50 + MicroG RE the rows open the Morphe apps (START pkg=app.morphe.android.*).
Shazam ships as a bundle only (requiredSplitTypes base__abi,base__density).

2026-10-18 (issue #62): "Spoof signature" (on by default; original cert CN=Tony Miller, O=Shazam
Entertainment Ltd., SHA-1 b804e188301813b5d8d47d0bb2280607c16fd8b6, from the APKMirror
16.63.0-261008 bundle) fixes account sign-in on the patched app and also makes the bundled
Spotify Auth SDK's SpotifyNativeAuthUtil.startAuthActivity() return false, so Spotify login
uses the SDK's WebView page (the Spotify app rejects the re-signed caller). "GmsCore support"
(off; launcher SplashActivity.onCreate) for Google sign-in/FCM; it also makes the sign-in use
case (found by "prefkey_should_attempt_silent_sign_in" + (Context, String, Z, continuation))
return false when silent, so MicroG RE shows no uninvited chooser on the Library tab or the
login screen. Rule 12: 0 of 19,925 string values changed. Smoke + CLI (no -f) verified on
16.63.0 only.

2026-10-19 (issue list; smoke test, not runtime-tested): Disable telemetry also forces
the Crashlytics DataCollectionArbiter's no-arg boolean getters (16.63.0:
isAutomaticDataCollectionEnabled and its isFirebaseDataCollectionDefaultEnabled fallback,
found by the "firebase_crashlytics_collection_enabled" key the class reads) to false, the
Business Calendar approach: IdManager, the settings controller and the
CrashlyticsAppQualitySessionsSubscriber call the arbiter directly, so forcing only
FirebaseCrashlytics.isCrashlyticsCollectionEnabled (kept) never stopped collection.
GmsCore support no longer offers the Clone package name: the dex hard-codes the original
package name in behaviour checks (SplashActivity.onStart branches on
"com.shazam.android", and Apple's AMS kit pairs "com.shazam.android" with its
signing-certificate allowlist), so a clone takes broken paths.

2026-10-19: older targets 16.62.1-261006, 16.62.0-261001 dropped (latest version only,
owner); ShazamSmokeTest ran against 16.63.0-261008 then (now 16.64.0-261015, see the target).

2026-10-19 (issue #62, reporter's video): Spotify's login page no longer works in the SDK
1.2.3 WebView dialog (the email step resets, Facebook lands on the account page instead of
redirecting with ?code=, Google refuses WebViews). Spoof signature's Spotify part now hooks
WebViewAuthHandler.start to open the login in a browser tab (default browser if it supports
Custom Tabs, else the first that does, else any browser, never com.spotify.music) through
the shazam extension's SpotifyBrowserLoginPatch; the manifest gains the exported
SpotifyRedirectReceiverActivity for shazam-spotifyoauth://spotifylogincallback, which brings
the SDK LoginActivity back (CLEAR_TOP|SINGLE_TOP) and hands the redirect (or a cancel when
the tab is closed) to the SDK's own completion listener. The WebView dialog stays as the
fallback when no browser exists. Smoke test + CLI (no -f, smali + manifest checked, rule 12:
0 of 19,925 strings changed). Emulator (Chrome, via the shazam://spotifyconnect deep link):
Custom Tab on accounts.spotify.com, Back clears the tab and LoginActivity with Shazam's
"Connection failed" toast, an ?error= redirect clears the task back to MainActivity; no
crash. A real login (code exchange) was not tested: it needs a Spotify account.

2026-11-27 (issue #48): "Open in Morphe YouTube apps" gained a third option, "Spotify package"
(empty = stock Spotify), so "Open in Spotify" can open a modified Spotify client. Spotify is one
of the server-config StreamingProviders (id "spotify", next to applemusic in the provider config's
syncable set) built through the
same hooked constructor, so the hook's remap() also swaps com.spotify.music (bare package or
`package=com.spotify.music;` in the intent URIs) when the target is installed; the Spotify auth
SDK, the login patch and the "Connect to Spotify" sheet item (which checks for the stock
package) still talk to the real Spotify. Package options are now trimmed and
checked in execute with a clear PatchException (the old validator made the CLI log a warning and
silently keep the default, and rejected a value with a stray space); one shared resolver feeds
the extension getters and the <queries> entries so blank values agree. Verified statically
(smoke test with non-default and blank options, CLI no -f); the Spotify provider strings come
from the server config, which was not seen at runtime, so the Spotify remap is unproven there.

2026-11-28 (#48 follow-up): Manager handed one option the package twice on two lines; a value
that repeats one package across spaces or line breaks (no-break spaces included) now counts as
that package, and different values are rejected naming both (ShazamPackageOptionTest).

2026-12-06: "Hide promotions" on 17.2.0-261126 hides the Apple Music and Apple Music Classical offers.
Each hook is found by a stable string (data class toString prefix or SharedPreferences key) and must
match exactly once. (1) Library card AppleMusicUpsellCardItem (R8 a10): its only builder, the card use
case next to "my_shazam_am_upsell_dismissed", returns null before new-instance; both callers already
put the latest Shazam first on null. (2) Full-screen preview offer (PreviewUpsellActivity, text from
the server's targeted upsell): its eligibility check (keys "preview_upsell_*") boxes false. (3) "Open
song in" sheet banner: the sheet state constructor (BottomSheetDefaultStreamingProviderSelectorUiModel)
gets null for its AppleMusicUpsellUiModel; the app buttons are untouched. (4) Apple Music Classical:
the song page sheet check ("apple_music_classical_upsell_dismissed_post_release") and the tooltip check
("apple_music_classical_tooltip_dismissed") box false, and the home card source returns an empty list
before new-instance AppleMusicClassicalAnnouncement. The targeted upsell's highlightsCard and
playerUpNext texts are parsed but read nowhere in this build. Smoke test asserts every hook (and fails
without the patch). Device A/B on cleared app data (Nothing Phone 2a, Android 16, Manager 2.11.0-dev.2,
with the other four Shazam patches, same steps, signed out): the 3.3.0 build shows the Library card,
the sheet banner, the preview offer on the first preview, the Classical sheet on a classical song
page (search), the Classical tooltip on reopening it, and the Classical home card after a real
classical Shazam; the patched build shows none of them (the Library slot gets Shazam's own sign-in
card, the home slot the quick tile card), and its installed bytecode carries all hooks. The tooltip
only follows a closed Classical sheet, so on the patched build its own forced false is covered by the
smoke test only. No crash or VerifyError. Not tested: Apple Music connected (none of these is shown).

## Until 25 December 2026, from inside the entry

2026-10-23: updated to version 16.64.0-261015 (versionCode 1606400; APKMirror bundle;
signer CN=Tony Miller / Shazam Entertainment Ltd., cert SHA-256
bffeb14903fbc92fffe6404a3654098a3f85c81a3513afd5dceac121cd678d1c, SHA-1 b804e188...d8b6,
unchanged). The real matcher resolves all 11 Shazam fingerprints uniquely (4 R8
renames only) and ShazamSmokeTest passes; 16.63.0 dropped (latest verified only).

2026-10-28: updated to 16.65.0-261022 (versionCode 1606500, arm64-v8a, same signer).

2026-11-04: updated to 16.66.0-261029 (versionCode 1606600; Play arm64 split bundle
merged, same signer). All four patches apply unchanged: smoke test green and CLI
without -f applied them.

2026-11-11: updated to 16.67.0-261105 (versionCode 1606700): all fingerprints unique on the real matcher; smoke test passed.

2026-11-18: updated to version 16.68.0-261112 (versionCode 1606800, same signer).

2026-11-27: updated to version 17.0.3-261124 (versionCode 1700030, Play arm64 split bundle
merged, same signer). The provider toString/constructor anchors are unchanged in shape
(R8 renames only). The old config-parser cross-check string anchor ("packageName(...)"
etc.) is gone, so the check now finds the parser structurally (the one no-arg method
returning List that does new-instance + <init> of the provider class; exactly one or the
patch fails). Smoke test (default, custom and blank options) + CLI without -f verified.

2026-12-03: updated to version 17.2.0-261126 (versionCode 1700200, Play arm64 split bundle merged, same
signer). dexindex vs 17.0.3: every anchor survives (R8 renames of the sign-in and provider classes
only; the Spotify/Firebase library anchors are unchanged). No new ad, billing or analytics SDK beyond
the Firebase already patched. All 10 fingerprints OK-unique on the real matcher; smoke test and CLI without -f (all four patches, plus Open in with custom options) verified; runtime not run.

2026-12-11: updated to 17.3.0-261203 (1700300, Play arm64, same signer). ShazamSmokeTest 1/0;
CLI 5/5 (output 83AADF8A0DED04C22A6B96567C70597BA9D8F9F2AA779787B15F0BDF5798B381); independent
verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.

2026-12-23: "Disable nags" (rating prompt, survey card, and the home cards that suggest the floating button and the quick
settings tile). Anchors read in the 17.3.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

2026-12-24 (17.3.0): opt-in Hide song page sections: five section models, found by their toString() prefix, become null
in the one method that makes them, which drops nulls itself. Seen on the emulator for three of the five (the song had no concerts or announcement).

## Newer notes

2026-12-25: on a mount install Spotify sign-in cannot come back to the app: the browser opens
SpotifyRedirectReceiverActivity by its link, and that needs the patched manifest. A normal install is not affected.
It is a limit of mount installs, not a bug to fix here; the patch description and the README ("Good to know") say so.

2026-12-26, 17.3.0: opt-in "Export song history" (a row in the settings; CSV with title, artist, time and Shazam's track key). The
stock app has no export: no "text/csv", no CREATE_DOCUMENT and no such text. It keeps no song link either, so the key is
exported instead. The extension reads library.db read-only on its own thread; the patch fails when the name, a table or a
column of its query changes. The save dialog's result goes to a framework Fragment without a view, so the manifest stays as
it is and the answer survives a killed process. The place of a song is left out on purpose. Stock lacks it: looked in
the dex for "text/csv", "csv", "Export" and CREATE_DOCUMENT, in resources.arsc for export, CSV and download texts, and at the
rows of the four settings screens (general, account, streaming, other apps): nothing. The nearest row, "sync Shazam library", is on the
streaming screen and makes no file. Read in the dex; the CSV
writer's 7 unit tests pass; Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison
pass. On the emulator the row, an empty history, the save dialog, the file, cancelling and a killed app were checked with
songs put into its database (no microphone there).
