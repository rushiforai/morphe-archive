# Changelog

## 2.5.1

Fix the GitHub **Translate READMEs** patch (2.5.0) after first real-device use:

- **Readable panel in dark mode** — the in-page panel and its inputs picked up the app's dark
  theme text color on a white input background. The panel now carries its own light/dark palette
  keyed off the template's data-color-mode (contrast ~15:1 in both).
- **Source language detection without the network** — Chinese, Japanese, Korean, Arabic, Hebrew,
  Hindi, Thai and Greek pages are named from their script locally, so detection no longer depends
  on the engine; Latin/Cyrillic text still asks the engine's auto-detect, and a failed detection
  no longer aborts the translation.
- **Google Translate mirrors** — the Google path now tries translate.googleapis.com,
  translate.google.com and clients5.google.com in order (and remembers the last working host),
  adds a 15s request timeout, and says to pick OpenAI/Gemini when every Google host is
  unreachable.
- **Switch in the app's Settings screen** — a "Translate READMEs" switch (key
  gh_translate_readmes in settings_preferences) is appended to the GitHub Settings preference
  screen, so the feature can be switched on and off from Settings; the in-page panel and that
  switch stay in sync through a ghTranslate JavaScript bridge added by the extension dex.

## 2.5.0

Add a new **GitHub** patch (`com.github.android`, target 1.289.1):

- **Translate READMEs** — automatically translates the markdown pages the app renders (READMEs,
  issue and pull request bodies, comments, releases) into the device language whenever the page is
  in another language. Uses Google Translate's keyless public endpoint by default, or an OpenAI /
  Gemini API key configured from the in-page 文A settings panel (also target language, model and an
  OpenAI-compatible base URL). In-page settings are stored in the WebView's localStorage (the patch
  also enables DOM storage on the markdown WebView), including an on/off switch that is on by
  default. Code blocks, inline code and links keep their original markup; a page already in the
  device language is left untouched. Compatible and applied cleanly together with the Fakh Patches
  (amfakh) bundle on the same 1.289.1 build.

## 2.4.1

**Fix** two `VerifyError` crashes in the Google Flow (whisk) patch set that caused the app
to crash instantly on launch:

1. **`invoke-interface/range` register count mismatch** — all 5 `stubSuccessNullSafe()`
   helpers (DisableCrashReporting, DisableCuiTimers, DisableFeedback, DisableHatsSurveys,
   DisablePushNotifications) emitted `invoke-interface/range {p2 .. p2}` passing only 1
   register to `MethodChannel$Result.success(Object)`, which needs 2 (receiver + argument).
   The ART verifier rejected this with "expected 1 argument registers, method signature has
   2 or more". Fixed by copying the receiver into `v0`, zeroing `v1`, and invoking with
   `{v0 .. v1}`.

2. **Stale try-catch tables** — all 11 patches that `removeInstructions()` left orphaned
   exception handler entries (`startAddr=0 endAddr=0`), causing the verifier to reject the
   class with "bad exception entry". Fixed by adding `clearTryBlocks()` — a reflection-based
   helper that walks the `MutableMethodImplementation` class hierarchy to find and clear the
   underlying `tryBlocks` field (the public `getTryBlocks()` returns an unmodifiable wrapper).

All 11 whisk patches now produce verifier-clean DEX. Smali-verified: no `.catch` directives
remain in any stubbed method.

## 2.4.0

Add a second **Wispr Flow** patch (`com.wispr.flowapp`, targets 2.9.0 / 2.9.1):

- **Disable license check** — removes the PairIP licence check from the app's Application shell
  `com.pairip.application.Application.attachBaseContext`: without the Play Store the shell's
  `LicenseClient.checkLicense()` fails to bind `com.android.vending.licensing.ILicensingService`,
  retries, then calls `System.exit(0)` ~4 s after process start. The patch deletes that single
  `invoke-static` so the shell only delegates to the app's own `MainApplication`, and the app
  runs on de-Googled phones and emulators without Play services. Anchored on the PairIP SDK class
  and method names (manifest classes2.dex, not R8-renamed app code) and asserts exactly one such
  invoke so an unexpected SDK layout fails loudly. Verified on redroid Android 13: with the
  unpatched build the process logs `LicenseClient: ... Could not bind with the licensing service`
  → `System.exit called, status: 0`; with the patch it stays up and FlowService starts.

## 2.3.1

**Fix** the Wispr Flow «Voice input method» extension: it no longer extends
`android.speech.RecognitionService`. That base class runs the platform's own
`PermissionChecker` call before `onStartListening`; when the recognizer and the caller live in
different apps (the normal keyboard case), the check runs under the service's uid with the
caller's attribution source and fails on stock Android 13/14 — Android 13 throws
`IllegalArgumentException: <caller> not found from <service uid>` from
`AppOpsService.verifyIncomingPackage` (process dies), Android 14 logs «caller without permission»
and returns `ERROR_INSUFFICIENT_PERMISSIONS`.

The extension now implements the `android.speech.IRecognitionService` Binder protocol directly
(raw `Binder.onTransact`; transaction numbers are the stable AIDL positional codes), so the
service receives `startListening` and answers `onReadyForSpeech`/`onError` without that broken
framework check. `checkRecognitionSupport` is answered with `onError` for Android 13's 2-arg
and 14+'s 3-arg signature. Behaviour is otherwise unchanged: `startListening` starts
FlowService with `ACTION_SHOW`, stop/cancel hide it and answer `ERROR_CLIENT`.

Verified on Android 13 (redroid): `onBind` → `startListening` → client `onReadyForSpeech`,
`ActivityManager: Background started FGS: Allowed` for `ACTION_SHOW`, FlowService starts.
Note: on a GMS-less device (redroid) the app's PairIP `LicenseClient` check fails and calls
`System.exit(0)`; a licence-check bypass is a separate patch.


## 2.3.0

Add a **Wispr Flow** patch (`com.wispr.flowapp`, targets 2.9.0 / 2.9.1):

- **Voice input method** — registers Wispr Flow as a system Voice Input method, so it appears in
  Settings → System → Languages & input → Voice input. Selecting it makes the dictation bubble
  appear whenever a keyboard's mic button is pressed; Wispr transcribes and inserts the text at
  the cursor through its existing accessibility pipeline.

  Wispr ships no `RecognitionService`, so the platform has no way to list or invoke it. The patch
  injects a `<service>` declaration (`BIND_RECOGNITION_SERVICE` +
  `android.speech.RecognitionService`) plus the `wispr_recognition_service.xml` metadata resource,
  and ships a small extension service that bridges `onStartListening` to FlowService's existing
  `ACTION_SHOW` (and stop/cancel to `ACTION_HIDE`). No existing app bytecode is modified.

  This is the bundle's first extension-backed patch. `build.sh` now also compiles
  `extensions/extension/` (Java, against the installed `android.jar`) and dexes it into the
  `.mpp` at `extensions/extension.mpe`, where `extendWith()` picks it up.

Also folds in the in-tree **Google Flow** (`com.google.android.apps.labs.whisk`) hardening that
had not shipped yet: the crash-info, CUI, feedback, HATS, and push-messaging handlers are now
located by channel string alone (no parameter-count filter), their stubs use `const/16` +
`invoke-*/range` so high-`.locals` methods can't overflow the register encoding, and the
survey/Google-One activity stubs use `invoke-virtual/range` for the same reason.


## 2.2.0

Add a **Google Photos** patch:

- **Fix set wallpaper crash** — stops Photos dying with `ActivityNotFoundException` when the media
  viewer launches its set-wallpaper cropper (`com.google.android.apps.photos.setwallpaper.SetWallpaperActivity`).
  Photos builds an `ACTION_ATTACH_DATA` intent, pins it to its own cropper with an explicit
  `setClassName`, then calls `startActivity` with no resolution check — so on any install where that
  component is not resolvable (disabled, stripped/lite repack, cloned package) the UI thread throws
  and the process dies (the "Crash Recovery" notification).

  The patch guards that one launch site: if the component resolves, behaviour is unchanged; if it
  does not, the intent's component is cleared and re-resolved so the platform's own `ATTACH_DATA`
  set-as handler takes it; if nothing can handle it the launch is skipped instead of crashing.

  Anchored on the fully-qualified cropper class-name literal plus the `Context.startActivity`
  invoke, so it survives R8 renaming. Verified A/B on Android 11 x86_64: with the component
  disabled the stock build reproduces the exact `ActivityNotFoundException` and dies; the patched
  build keeps the same pid with no fatal log line.

This release also publishes the **2.1.0** sources below, which were in the tree but never shipped
as a release: the patch bundle carries 14 patches.

## 2.1.0

Add 6 more **Google Flow** patches (11 total now):

- **Disable push notifications** — stubs the Google Notifications Platform (Chime/GNP) push
  messaging plugin (plugins.flutter.io/push_messaging + push_messaging_inbox). No device
  registration, no inbox fetch, no local notification creation.
- **Disable HATS surveys** — stubs the Google HATS survey plugin (plugins.flutter.io/hats).
  No surveys are ever presented or requested.
- **Remove Google Play surveys** — stubs SurveyActivity.onCreate to finish(). Prevents the
  Google Play in-app survey overlay (satisfaction/rating popup) from rendering.
- **Disable crash reporting** — stubs the crash_info plugin (plugins.flutter.io/crash_info).
  Crash report URLs return null, debug crash methods are no-ops.
- **Disable feedback channel** — stubs the feedback plugin (plugins.flutter.io/feedback).
  Feedback log/screenshot calls return null.
- **Disable Google One API** — stubs the Google One Pigeon API handler (flutter_googleone
  channel). All 9 methods (launch, getInterventions, recordInterventionImpression, etc.)
  return null. Complementary to "Remove Google One upsells".
- **Remove Workspace upsell** — stubs WsRouterActivity.onCreate to finish(). Prevents the
  Google Workspace business signup/upgrade flow from rendering.

## 2.0.0

Add **Google Flow** (`com.google.android.apps.labs.whisk`) patch set — four patches targeting
the Java/smali layer of this Flutter AOT app:

- **Disable Firebase Analytics** — stubs the single dispatcher method (structurally located by
  ExecutorService field read + execute() call pattern) that all 28 Firebase Analytics event
  paths funnel through. Also kills Visual Elements interaction forwarding. No R8 names
  hard-coded.
- **Disable Primes telemetry** — stubs ClearcutMetricSnapshotTransmitter's upload method to
  return null, killing all Primes/Clearcut performance telemetry (network timing, memory,
  battery, jank, crash traces) under log source LABS_WHISK_ANDROID_PRIMES.
- **Disable CUI timers** — stubs the CUI (Critical User Journey) channel handler's
  onMethodCall to return success(null), preventing 51 user-flow timers from firing and
  blocking Google One intervention triggers. Located by the "startCui"/"endCui"/"cancelCui"
  string anchors.
- **Remove Google One upsells** — stubs GoogleOneFlowActivity.onCreate to immediately finish(),
  preventing the subscription/upgrade/storage-purchase UI from ever rendering. Every launch
  behaves as an instant user-cancel.

All patches are Java/smali only — no Dart AOT editing required. The Firebase and CUI patches
use structural anchoring (no R8 names); Primes and Google One reference non-obfuscated class
names from the Google SDK.

## 1.2.0

- **Raise uploaded image quality** is now build-independent. It no longer anchors on the R8 names
  `Lspe;` / `Lu79;`, which change every release; it finds the image request by constructor *shape*
  `(X, Uri, I, Y)` and derives the JPEG encoder from that same type. It also refuses to patch when
  no call site passes 512/1080 into the int slot, so a shape-alike constructor elsewhere in the app
  cannot be mangled.
- **Hide Computer mode chip** anchors on structure too: the one method that both calls a chip
  renderer and reads the chip flag. No obfuscated name is hard-coded in either patch.

## 1.1.0

- Add **Hide Computer mode chip** for Perplexity (`ai.perplexity.app.android`).
  Removes the Computer button from the search input bar; the remaining mode chips and the model
  picker reflow into its place, so the bar keeps its original height and spacing. Computer stays
  reachable from its own tab.

## 1.0.0

- Add **Raise uploaded image quality** for Perplexity (`ai.perplexity.app.android`).
  Uploads keep their full resolution - the client's 1080 px project cap, 512 px project-file cap
  and 1024 px voice cap all become 8192 px - and are compressed at JPEG quality 100 instead of
  80/85.