# Phase AI app line (v1.3.0 development)

The `phase/ai-v1.3` branch carries the shared Phase AI runtime for **Bing / Copilot**,
**DeepSeek**, **Grok**, **Kimi**, **Liner**, **MiniMax**, **Pixel Studio**,
**Sider**, **Microsoft Copilot** (`com.microsoft.office.officehubrow`)
and **VPN by Google** (`com.google.android.apps.privacy.wildlife`). `patches-list.json` is the
ground truth for the exact patches and supported versions.

## Shared runtime

| Piece | Location | Purpose |
| --- | --- | --- |
| `PhaseAiRuntime` + `PhaseAiInitProvider` | `extensions/.../phaseai/` | Initializes the settings store once per process and runs the safe-mode/crash-loop check before any hook reads a switch. The provider is registered by every app's `Morphe settings` patch via `installPhaseAiRuntimeProvider()`. |
| `PhaseAiPause` | `extensions/.../phaseai/PhaseAiPause.java` | Pause and crash-loop recovery. When paused, every gate fails open to stock behavior. |
| `PhaseAiSettings` + `PhaseAiBackup` | `extensions/.../phaseai/` | One typed schema for every app setting (booleans, modes/enums, integers). Backup/export/import, the settings UI and hooks all consult the same key sets; unknown keys, wrong types, out-of-range values and store failures reject atomically. |
| Per-app `*SettingsStatus` | `extensions/.../phaseai/<app>/` | Installed-patch registry. Each runtime patch rewrites its public boolean getter to return `true`; hooks AND the settings UI combine it with the user switch, so an unselected patch never appears as a switch and never changes behavior. |
| `PhaseAiSettingsActivity` | `extensions/.../phaseai/PhaseAiSettingsActivity.java` | Host-themed settings screen that inherits the app theme, applies system-bar insets, resolves the host accent, and provides pause, backup/restore, diagnostics, the shared storage section and the About/Telegram link. |

The shared non-Phase-AI Morphe settings surface (`extensions/.../shared/settings/MorpheSettingsActivity.java`,
used by Runna, MyDialog and the generic HostMorpheSettingsActivity) now uses the same host-style
design: a fixed host-coloured toolbar with back affordance, grouped rounded cards with inset
dividers, whole-row toggles, native single-choice dialogs, contrast-floored host text/accent
colours and full-width content inset under status/navigation bars. MyDialog's theme picker and
data-viewer rows use the shared grouped-card rows. The Phase AI settings activities already
inherit the design; hosts still showing the old layout are stale installed APKs and need a
rebuild/reinstall from the current bundle.
| `PhaseAiSettingsEntry` | `extensions/.../phaseai/PhaseAiSettingsEntry.java` | Launcher long-press shortcut delegate to the shared `MorpheShortcut` and the in-app row/FAB helpers for hosts with page-scoped entries. |
| `PhaseAiCacheCleanup` | `extensions/.../phaseai/PhaseAiCacheCleanup.java` | Opt-in "Clear old cached images" (3/7/30 days), run once per day on a daemon worker from the init provider. Deletes only image files under the app's own cache directories. |

## Reaching Morphe settings and Telegram

Every app has a Morphe settings activity registered in its manifest and a launcher long-press
shortcut (`morphe_settings`) published via the shared `MorpheShortcut`. Hosts with a native
settings seam (DeepSeek, Kimi) or a host-specific settings-screen hook (MiniMax) show an in-app
entry/FAB only on their settings surface. Sider route-gates the shared FAB to its
Profile/settings tab and removes it when returning to Home; VPN by Google shows it on its
native settings screen. Compose/RN/Flutter/WebView hosts without a detectable settings surface
(for example Grok, Liner, Pixel Studio, Apneo and Stamina) rely on the launcher long-press
shortcut instead of a main-screen FAB. `MorpheMenuController` never attaches a FAB on a host
main/home/root screen, leaves no hidden placeholder view in the tree, and does no periodic
view-tree scanning. Every settings screen renders the shared About section with the
Telegram updates & discussions link. Bing uses the generic shared Morphe
menu/Telegram screen, while Microsoft Copilot has its own `CopilotSettingsActivity` status/
settings screen in the same host-style layout.

## hxreborn-inspired reimplementations (no community code copied)

* **DeepSeek — Disable update prompts:** anchors the class owning `check_update` and gates its
  automatic update coroutine (`public final (String, long, continuation) -> Object`) to return
  Kotlin `Unit` early; switches off in Morphe settings; Settings' manual update check and the
  Update Required dialog stay intact. Applies cleanly to the 2.10.0 fixture.
* **DeepSeek — Show Expert and Vision models (opt-in, default off):** shape-matched synthetic
  model-config constructor (presence bits `0x2009f`), rewrites the switchable boolean for the
  `expert`/`vision` model types through a status- and setting-gated extension hook.
  Applies cleanly to the 2.10.0 fixture.
* **Shared — Clear old cached images:** cross-app cache maintenance built into the runtime
  provider and settings UI instead of a single-app patch.
* **Shared + DeepSeek — Multi-account switching:** reimplemented from the hxreborn
  DeepSeek account-switcher concept (GPL-3.0; no code copied verbatim) as a shared
  `app.template.extension.phaseai.accounts` package (`AccountSession`, `SessionCipher`,
  `KeystoreSessionCipher`, `AccountStore`, `PendingStore`, `AccountHost`, `AccountSwitcher`,
  `AccountRestart`) plus the DeepSeek host adapter. Saved snapshots are AES-256-GCM encrypted
  with a non-exportable AndroidKeyStore key (AAD binds key alias + account id), written
  atomically under `<app no_backup>/phase_ai_accounts/<app>/`, and verified by reading back
  after write; failures fail closed without changing the live session. A pending add/switch
  marker is applied once before the host reads its session at app start; add clears only live
  sign-in, switch restores a validated snapshot, remove deletes only the local snapshot.
  **DeepSeek:** snapshots the default MMKV `key_user_info` JSON (`id`, `token`; label from
  email/masked mobile/first `id_profiles` entry), hooked after `MMKV->s(App)` initialization
  and after the `MMKV.q(String,String)` `key_user_info` save call; the anchors use MMKV
  call filters rather than the obfuscated store class name and were static-verified on
  DeepSeek 2.11.1 (2.10.x was not re-tested for this new patch). Chats, local databases and
  per-account profile SharedPreferences are not archived or modified; DeepSeek's local
  per-account personal settings archive from the reference is not implemented. The host
  exposes an Accounts section in its existing Morphe settings activity (no new FAB, existing
  settings entries unchanged) with a default-on, switchable `Multi-account switching` toggle.
  Unit-tested with fake cipher/host/prefs; static-applied with zero failed patches and DEX
  hooks inspected. Full two-account login/switch was not device-verified.
* **Shared — Installed-patch metadata and safe mode:** per-app status registries and the
  process-start crash counter follow the selected-patches-only UI and pause-after-crash model.
* **DeepSeek local knobs, trackers and Google Sign-In** remain the existing phase-line
  patches; all are now gated by their status and included in the unified schema/backup.
* **DeepSeek 2.11.1:** `DEEPSEEK_COMPATIBILITY` targets 2.11.1 (versionCode 314,
  minSdk 29) alongside 2.10.4 (versionCode 310, minSdk 29) and 2.10.0 (versionCode 302,
  minSdk 24); Credential Manager, settings-page navigation and shape-matched sign-in
  response/exception hooks are refreshed for the 2.11.1 layout.
* **DeepSeek 2.10.4:** `DEEPSEEK_COMPATIBILITY` targets both official builds of
  `com.deepseek.chat`: 2.10.0 and 2.10.4. The supplied 2.10.4 APKS is signed with the same two DeepSeek certificates
  (`CN=DeepSeek` v3.1 and legacy `CN=Android` v3.0) and has package label `DeepSeek`;
  settings/navigation and Credential Manager fingerprints support both the 2.10.0 and
  2.10.4 class layouts, and the extension resolves both old and new obfuscated
  credential/error class and method names. `PhaseAiCertificates` maps the official
  `com.deepseek.chat` SHA-1 `CA2378D7…`.

## Bing / Copilot 34.7 re-anchor (2026-12-20)

`BING_COMPATIBILITY` targets Bing / Copilot 34.7.441217022 (versionCode 441217022,
minSdk 30) and 34.7.441218006 (versionCode 441218006, minSdk 30). `Remove ads` re-anchors to the 34.7 `Lay` ad composables (AdsCardContent,
CompactAdsCardView, LegacyAdsCardView and the top-level AdsCardView, plus source-trace
anchors for HorizontalAdListView, MultimediaAdView and AdsSummaryView). `Show paid-tier
features` re-anchors the user-settings mapper to `Lq4x` on `ad_personalization` +
`google_dma` (removing the moved `has_preferred_name` filter). `Disable trackers` also
disables `com.adjust.sdk.SystemLifecycleContentProvider`. WebView/miniapp ads and
server-side entitlements remain outside these UI patches.

## Latest APK refresh (2026-12-25)

Targets added without dropping previous builds: Bing / Copilot 34.7.441218006, Kimi 3.2.5
(397), DeepSeek 2.11.1 (314), Grok 1.2.67-release.01 (11267201), Hutch 5.1.0
(400540001), Material Capsule 20.9 (209), Pdb 2.144.0 (2793) and Runna 9.1.0 (2099).
Anchors were re-resolved against the new dex; all eight fixtures apply statically with the
full default patch set.

## v1.5.0 APK refresh (2026-12-27)

Targets updated/verified from the new drop without dropping previous builds:

* **Pixel Studio:** the supplied 2.3.001.1014772875.01-release (192741) APKM is the same
  target version/signature already declared; Disable trackers, Enable on non-Pixel devices,
  Google Sign-In support, Morphe settings and both Phenotype patches apply statically with
  no re-anchor needed. The empty home is the 2.3 sunset build's intentional Open Gemini
  page plus the server's device-attestation gate; see the 2026-12-27 investigation below.
* **Kimi:** adds 3.2.6 (398); dual-release anchors cover the moved event sink
  (`Loq/w0;.o`), event forwarder (`Lkv/b;.h`), promotion coroutine (`Llx/c;.a` with
  `Lu00/c;->b:Lmg/b;`), model/AB/debug/ASR gates (`Ljq/t6;.n`, `Ll00/c;.e`, `Lwv/m2;.a`),
  hub-row constructor (`Lt50/b`), and Credential Manager types (`h6/m`, `h6/i`, `h6/p`).
* **Sider:** adds 4.2.1 (172, minSdk 26); dual-release anchors cover the moved Firebase
  Scion runner (`Lsfh;.a`), AppsFlyer start/listener, Credential Manager providers
  (`Ld25;` + named play-services), tab route (`Lq1b;.t(Lfn7;)` with `a8d`), and upgrade
  nav/intent seams (`Lky9;` + `Lrrh;.U`); extension reflection resolves both releases.
* **Glassdoor 13.18.1 (125682), Jooble 1.51.0 (295879), Skillshare 5.5.0 (7711):** newer
  genuine builds with unchanged signers; existing anchors apply statically (Skillshare's
  removed Sentry anchor is now optional).
* **Pdb 2.145.0 (2800, APKS, minSdk 29):** deliberate from-scratch rebuild of the
  Pdb support, replacing the legacy multi-version anchors, FAB/bubble and Extras
  activity. Fresh audit confirmed license-check-only PairIP (no DEX VM/native
  library), a local install-source/signature gate in an obfuscated
  `LocalSecurityManager` class (server `/api/v2/integrity` Play Integrity stays),
  ad SDK providers including Unity Ads startup, Firebase/AppMetrica third-party
  telemetry, and Pdb's own `/metrics/ab` + `/metrics/user_events/batch/v2`
  analytics. The new patch set targets 2.145.0 only: standalone split-less base,
  PairIP bypass, first-party/third-party tracker cleanup, local integrity-gate fix,
  adaptive app icon, honest client-only Mock Pro, native `Morphe settings` row +
  launcher shortcut (no main-screen FAB), switchable visitor-limit and profile-ID
  decoration, local Soul history, and hidden app preference controls. Static
  `--validate` run applied 12/12 default patches with 0 failures; on an Android 16
  x86_64 emulator with arm64 native bridge (patched base + re-signed arm64 split)
  Pdb launched to `LoginActivity` with no FATAL, published the `morphe_settings`
  shortcut, and opened `PdbSettingsActivity` from the shortcut. The default-on
  `Google Sign-In support` patch now composes shared `GmsCore support (MicroG)`
  with Pdb cert SHA-1 `C2E08ED0BC51BAFE0576E317336F2C244335577E`, package
  visibility, account permissions and a Play Services availability success override
  for classic `SignInHubActivity`; MicroG with a signed-in Google account is
  required, and Google/Pdb server-side token/account checks plus server-gated
  premium/Soul filters/coins/Play Integrity remain authoritative. Email verification
  remains the no-MicroG fallback. The shared launcher shortcut helper also
  republishes `morphe_settings` when its target activity changes, fixing stale
  `PdbExtrasActivity` shortcuts on upgraded installs.
* **DeepSeek 2.11.1 (314):** both APKMirror APKM and APKPure XAPK match the official
  `com.deepseek.chat` package, label, dual signer set and already-declared target; both
  apply statically. **MiniMax Code 4.26.1 (42601)** is the existing `com.minimax.ai` target
  with the same signer. **Bing 34.7.441218006** and **Shima 0.7.0 (18)** match existing
  targets. The APKPure `com.microsoft.copilot` 30.0.441021001 XAPK is the separate legacy
  package `Copilot (Legacy)` (same Microsoft Bing signer), not the supported
  `com.microsoft.office.officehubrow` host, and is not added.

## Pixel Studio GoogleAuth AANG fallback (2026-12-21)

Pixel Studio's TikTok/OneGoogle account layer does not use GoogleSignInAccount directly: after
the MicroG account prompt it requests accounts, capabilities and account restrictions through
the bundled GMS `GoogleAuth.API` (AANG) service on `Ljyh`. MicroG does not register that
service, so the stock calls fail with `API_DISABLED` and the app shows its generic
"Something went wrong" screen after the user chooses an account. The `Google Sign-In support`
patch now reroutes `Ljyh.b(Ljxo;)`, `Ljyh.d(Ljxv;)` and `Ljyh.a(Ljxm;)` into
`PixelStudioHooks`, which:

* build the `jxp` account list as `jxu` entries and complete the app's `kti` Task. The list
  comes from MicroG's exported account provider
  (`content://<gms-package>.auth.accounts`, method `get_accounts`, key `accounts`) first,
  because on Android 16 that provider is what grants the calling app account visibility;
  it falls back to `AccountManager.getAccountsByType(...)` when the provider is absent or
  empty;
* return capability value `1` (enabled) for the adult/age-qualified capability gate instead of
  the unavailable service error; and
* return an unrestricted, non-hidden `jxi(jxk(false, false), null)` restriction result so
  OneGoogle's account menu does not show its fetch-failed dialog.

The extension resolves the app's short obfuscated class names directly (`jxu`, `jxp`, `kti`,
`jxi`, `jxk`, `jxj`) because they live in the dex default package. Device-verified on the test
device: Pixel Studio proceeds from "Choose an account" → "Continue as Madusha" to the home
screen with no error or crash; the remaining `GoogleApiManager` `API_DISABLED` warning is the
non-user-facing MDI profile sync fallback, which already falls back to its backup
implementation.


## Pixel Studio 2.3 empty home and sunset investigation (2026-12-27)

The reported "no content / empty" home on Pixel Studio 2.3.001.1014772875.01 (192741) is not a
broken Pixel hardware spoof. The supplied build is Google's **sunset release**, and the old
content feed is also behind a server-side device-authorization check that MicroG cannot pass.

Static evidence from the 2.3.001 APK (`jadx`/`apktool`):

* `hvq` initializes the compile-time feature flags `hvv.d` (`merlin.home.maintenance.enabled`)
  and `hvv.e` (`merlin.home.projectonly.enabled`) to `true`, and `hvv.f`
  (`merlin.home.v2.enabled`) to `false`.
* `jpz` branches on `hvq.i(hvv.d)` and, when true, calls `ixs.ak` — the maintenance page.
  That page's `jql.b` -> `jjc` case 14 renders `maintenance_illustration` and
  `R.string.try_gemini_message` ("To create images and animations, try Nano Banana in the
  Gemini app") with no category or image grid. `jey` stores the same flag for the home state.
* The local Projects/screenshot-editing surface and `R.string.project_empty_text_maintenance`
  ("No projects") remain, matching Google's published notice that v2.2 removed generation and
  v2.3 redirects users to Gemini. No Phenotype override or device-feature spoof was added to
  force the maintenance flag off: that would only expose an empty/blocked feed, not restore
  content.
* The stock 2.3.001 APK crashes with `android.util.SuperNotCalledException` on an unsupported
  device: `MainActivity.onCreate` checks `hfp.c()` before calling `super.onCreate()` and
  finishes itself when false. `Enable on non-Pixel devices` returns true from `hfp.c()`, which
  prevents that stock crash; the crash is not in the extension or Morphe settings activity.
* A valid OAuth token with the app's requested
  `https://www.googleapis.com/auth/pixelmerlin` scope (issued by MicroG, same scope advertised
  by `oauth2.googleapis.com/tokeninfo`) was sent to
  `pixelmerlin-pa.googleapis.com/google.internal.android.pixel.merlin.v1.MerlinService/ListFeedItemCategories`
  and `ListFeedItems`. Both returned HTTP/2 200 with `grpc-status: 7` and
  `grpc-message: Device authorization failed.` and an empty body, with no attestation,
  empty attestation, or a fake attestation payload. Missing auth returns
  `UNAUTHENTICATED` instead, so the token and scope are accepted and the server is rejecting
  the device/Play Integrity side. No honest client patch can produce real Pixel hardware
  attestation.

Account-hook fix from the same investigation: on Android 16, MicroG's `AccountManager`
returned zero accounts to the re-signed app until its exported
`org.microg.gms.auth.AccountContentProvider` was called; calling
`ContentResolver.call("content://app.morphe.android.gms.auth.accounts", "get_accounts",
"app.morphe", null)` returned the signed-in `Account` and made it visible. `PixelStudioHooks`
now asks that provider first and falls back to `AccountManager`, so the AANG account screen
gets the account list and the token step can proceed instead of showing "Something went
wrong". The hook still resolves the app's short default-package classes (`jxu`, `jxp`, `kti`,
`jxi`, `jxk`, `jxj`); all still exist in 2.3.001, and account-list failures are logged and
fall back to an empty list.

Device evidence on the Android 16 x86_64 emulator with the same default patch set (installed
under a diagnostic suffix package because the stock Google-signed package cannot be replaced
in place without uninstalling it): the stock build crashes with `SuperNotCalledException`
before drawing; the patched diagnostic build passes `PhaseAiMicrogPermissions` (GET_ACCOUNTS +
`app.morphe.gms.EXTENDED_ACCESS`), logs `MorphePixelStudio: GoogleAuth accounts type=app.morphe
count=1`, issues the `pixelmerlin` token, and opens `MainActivity` showing the Pixel Studio
toolbar plus the Open Gemini maintenance page ("To create images and animations, try Nano
Banana in the Gemini app" / "Open Gemini"). There is no `SuperNotCalledException` and no
sign-in error screen; the screenshot-editing/projects entry remains, while the image feed is
intentionally absent.

Limit: the 2.3.001 target intentionally shows the Open Gemini page and cannot display the
removed in-app image feed; the feed RPC is separately device-authorization gated. Older
pre-2.3 versions are not in `PIXEL_STUDIO_COMPATIBILITY`, and the 2.3 APK cannot be installed
over an existing Google-signed build (`INSTALL_FAILED_UPDATE_INCOMPATIBLE` with the Morphe
test key), so stable-package device verification requires a fresh install on another
profile/device or the user's explicit permission to replace the stock install.

## Verification notes

* Unit tests cover the schema round-trip and rejection cases, cache cleanup file selection,
  per-app hook status gating and the new patch anchors.
* Static apply against the available base APKs (`~/dev/work/phase-ai/auth`):
  DeepSeek, Kimi, MiniMax, Pixel Studio, Sider and Liner all patch with defaults in
  `morphe-desktop` 2.7.0; DeepSeek also patches with the opt-in Expert/Vision models patch.
  MiniMax's launcher `MainSplashActivity` inherits `onCreate` from `BaseActivity`;
  `GmsCoreSupportPatch` now resolves the `onCreate` owner by walking superclasses so the
  MicroG check injects into `BaseActivity`.
* Device verification of the new runtime provider/FAB wiring and the two new DeepSeek patches
  is still to be run on the test device. (2026-12-21 update: rebuilt/reinstalled Grok 1.2.66,
  Kimi 3.2.3, DeepSeek 2.10.0 and `.nov` 2.10.4, Pixel Studio, Bing 34.7, MiniMax 4.26.1,
  Liner, Sider and Runna 9.1.0 with the current bundle; Grok, Kimi, DeepSeek and Runna
  settings screens now show the host-style toolbar/cards/toggles with no crash. Microsoft
  Copilot and VPN by Google were also installed and device-tested on the same Snapdragon
  test device: Copilot launches past Code Transparency through welcome/skip to its sign-in
  screen with the Morphe settings launcher shortcut published; VPN by Google installs after
  the Pixel 2022 `uses-feature` is marked not required, opens its own `Add Google Account`
  settings screen through `SettingsLauncher`, and the Morphe FAB opens the host-style
  Wildlife settings page with no crash. VPN account/eligibility remains server-gated and was
  not signed in.)

## Microsoft Copilot (`com.microsoft.office.officehubrow`) 16.0.20813.20018

New host added alongside Bing / Copilot: the Microsoft 365 Copilot / Office hub package
(APKM, arm64-v8a + density splits, minSdk 33, versionCode 45629894). It is not covered by
`BING_COMPATIBILITY`; it has its own `COPILOT_COMPATIBILITY`, Phase AI settings activity,
status registry and hooks.

Recon findings:

* The core chat UI is React Native + Hermes v96; M365 account licensing, OneAuth broker,
  `signature_config.json` cross-app certificate chains and `liblicensebridge.so` are native
  and server-validated, so there is no honest client-side premium unlock. The static patch
  set is therefore the standard: telemetry cleanup, manifest debloat, ad-ID permission
  removal, Morphe settings and an optional developer UI entry.
* Telemetry is broad: **Microsoft Aria/ACT** (`LogManager`/`core.v` + `TelemetryHelper`),
  **UCS** (`UcsLoggerInstaller`/`TelemetryManager`), **AppCenter/MERP**, **Sentry**,
  **Singular** attribution and the native **Office Diagnostics** structured trace bridge
  (`com.microsoft.office.diagnosticsapi.Diagnostics` -> `Diagnostics_SendDiagnosticTraceNative`).
  `Disable trackers` gates each SDK at its public entry points with the shared
  `CopilotHooks.telemetryDisabled()` runtime switch (default on, pause-aware), disables the
  telemetry-only receivers (`ContextualNotificationTelemetryReceiver`,
  `PublishTelemetryBroadcastReceiver`, `TelemetryWorker`), and writes idempotent manifest
  opt-outs for Firebase auto-session/analytics and Microsoft auto-session. Gating the native
  Diagnostics bridge also avoids a stock `libmso20android.so` SIGSEGV during the login-cancel
  path when the app tries to report `Account not found for Activity Center` from
  `com.microsoft.office.officemobile.getto.o`. Firebase messaging, account sign-in and Copilot
  features stay intact.
* The shipped **Fluid Developer Settings** activity
  (`com.microsoft.office.officemobile.dashboard.settingsHub.FluidDeveloperSettingsActivity`)
  is hidden behind production gates on `APKIdentifier.d()/g()`. `Show hidden developer
  settings` (opt-in, default off) adds a launcher alias and rewrites only those gate calls
  inside `handleOnCreate` to `CopilotHooks.developerSettingsBlocked()`, which stays blocked
  unless the runtime `Enable hidden developer settings` toggle is on; `APKIdentifier` is
  never changed globally. The Copilot Morphe settings page adds a Developer tools section
  with that toggle, an **Open Fluid Developer Settings** button (opens the shipped Compose
  screen) and a **Reset hidden debug settings** button clearing only the
  `fluid_developer_settings` / `discoverDebugSettings` prefs. Device-verified on the opt-in
  build: toggling the switch and tapping Open lands on Fluid Developer Settings. It exposes
  client debug request overrides, not a subscription or entitlement bypass.
* **Code Transparency:** the stock APK ships `META-INF/code_transparency_signed.jwt` and its
  startup checker `com.microsoft.office.android.transparencyverification.c.L(Context)`
  rejects a re-signed build with the blocking "Can't open app — this app may not be from a
  trusted source" dialog (`transparency_failed_*` strings). The default-on `Bypass code
  transparency check` patch returns early from `a0.L(ZipFile, ZipEntry, LinkedHashMap, b,
  EnumSet)`, so the stock `c.L(Context)` path still parses and validates the Code Transparency
  JWT/trust chain, but skips only the DEX/`.so` digest comparison invalidated by patching;
  Copilot's account and M365 entitlement checks are untouched.
* **Google Sign-In adapter:** on Android 14+ the system Credential Manager bypasses Copilot's
  bundled `CredentialProviderPlayServicesImpl`, so `Google Sign-In support` conditionally
  hooks `androidx.credentials.m.b` only for Google ID-token requests (classic and `.siwg`
  option bundle keys) and delegates them to `CopilotGoogleSignInActivity`, which launches
  MicroG's `GOOGLE_SIGN_IN` account picker and wraps the returned Google account in Copilot's
  `googleid.c` / `androidx.credentials.x` response for the callback. Non-Google credential
  requests (passkeys/restore/clear) fall through to stock. The patch also forces the bundled
  Play Services availability checks (`com.google.android.gms.common.d.a(Context)` and
  `c(Context,int)`) to `SUCCESS` so the account picker opens; Google/Microsoft server-side
  token and account validation still apply. Device-verified: tapping **Continue with Google**
  from Add account opens MicroG's `AuthSignInActivity` account chooser titled "to continue to
  Copilot"; cancelling returns cleanly to Copilot with no crash.
* `Debloat manifest` disables the exported Compose `PreviewActivity`; `Strip ad identifiers`
  removes `AD_ID`, install-referrer and the Singular preinstall permission.
* **Microsoft account login:** MSAL/OneAuth builds the OAuth redirect URI with
  `PackageHelper.getSha1SignatureForPackage` as
  `msauth://com.microsoft.office.officehubrow/<base64 SHA-1 of signing cert>`. The stock cert
  SHA-1 base64 is `Rk/ofRcGCDjlkwDBRy1r7wdFk6g=`; re-signing changed it and login returned
  `invalid_request: redirect_uri is not valid`. The default-on `Fix Microsoft account sign-in`
  patch returns the original SHA-1 value from `getSha1SignatureForPackage` for the Copilot
  package only; account/MFA/M365 licensing checks are untouched. `Fix Microsoft account
  sign-in` now depends on the shared `Spoof app signature` patch: it restores the original
  Microsoft certificate through `SignatureHookApp`'s `PackageInfo.CREATOR` hook and pins the
  Microsoft Publisher base64 DER in `CertExtractor` for Copilot's v3-only split base, because
  re-signing also caused delayed native `libmso20android.so` JNI crashes (telemetry/timer
  callbacks) after ~40-70s. Device-verified: the default build now signs in to Copilot and
  remains stable past the previous crash window; Microsoft's real "Sign in" / "Create a
  Microsoft account" screen loads with no `invalid_request`.

Default patches applied statically to the 346 MB 16.0.20813.20018 base APK with
`morphe-desktop` 2.7.0; the opt-in developer-settings, hide-upsell and skip-onboarding patches
also apply cleanly. Device-verified on the test device: after installing the signed default
build (base + all splits), Copilot no longer shows the Code Transparency "Can't open app"
dialog; it starts at "Welcome to Copilot", advances past "Skip introduction" to the
Microsoft/Google sign-in screen, Microsoft sign-in works, Google add-account opens the MicroG
account picker, and the `morphe_settings` launcher shortcut is published with no crash. The
opt-in developer build opens Fluid Developer Settings after enabling the toggle and
resetting hidden debug prefs causes no crash.

Follow-up: Copilot's `Disable trackers` runtime hooks are split into UCS, native Office
Diagnostics, Aria/ACT, AppCenter/MERP, Sentry and Singular switches; `Disable update prompts`
suppresses `appupgrade.d.c/d` and the `appupdatenudge.f.d()` launcher; opt-in `Hide upgrade
nudges` (`AIUpsellNudgeManager.canShowNudge`, `OfficeFeatureUpsellBottomSheet.isUpsellEnabled`)
and `Skip Copilot onboarding` (FRE decision `usecase.c.a`) are available. The host-styled
Copilot settings screen exposes privacy, developer-tools, onboarding/prompts, account/sign-in
(with the MicroG picker toggle) and built-in-change sections. Copilot Pro/Cowork Premium/
Think Deeper/Deep Research/Vision/Labs stay server-side; no fake Pro toggle is shipped.

## VPN by Google (`com.google.android.apps.privacy.wildlife`) 2026.12.12.1042813214.0

New host: Google's VPN by Google package (APKM, minSdk 34, versionCode 133474, Google
signing certificate SHA-256 `ed0a7210…0fd239`). The stock app ships **no launcher activity**
(its settings provider is exported only for `com.android.settings.action.wildlife`), so the
`Morphe settings` patch adds a `SettingsLauncher` activity-alias targeting
`MainSettingsComposeActivity` while keeping the stock settings activity intact; the shared
Phase AI init provider and Morphe FAB/shortcut then make the Telegram/backup/recovery settings
page reachable.

Reality check on features: VPN provisioning is gated server-side by Google account
eligibility, the OAuth subscription scope and a **Play Integrity** `WildlifeIntegrityTokenFactory`
token passed to `Ike.provision` (`com.google.android.apps.privacy.wildlife.vpn…`). Client-side
patches cannot forge that attestation or unlock the VPN; no premium-enabler patch is shipped.
Account/OAuth and Play Integrity can still fail on a re-signed build, so the VPN may report
eligibility errors.

Privacy and debloat work that is honest and shipped:

* `Disable trackers` (default on, runtime-switchable from Morphe settings) gates the native
  telemetry surfaces: Wildlife Cobalt event loggers (`Lerw`, `Lfce` TelemetryLoggerImpl,
  `Lfcc` VpnSetupCobaltLogger, `Lfco` engagement loggers), the specific onboarding/UI
  Westworld logger methods in the R8-merged classes (`Lesr;->g(II)V`, `Lhjc;->g(III)V` —
  not all void methods, so `esr.f()`'s `vpn_first_time_enabled` write, GMS pending-result
  fan-out and `hjc.e`'s OneGoogle view binding stay intact), the Cobalt logging API in `Lfml`
  (both `a(IJ[I)Lgdi;` and `b(I[I)Lgdi;` return a fresh no-op `gdn` task, keeping callers
  type-safe), the OneGoogle Streamz counters/latency/flush (`Lidp;->b`, `Lidm;->b`,
  `Lidv;->b`), the app's Clearcut event logger submission (`Lehy;->x(Leqf;)V`), OneGoogle's
  account-menu Clearcut logger lookup (`Lgjr;->a(Lgjd;)Lfjz;` returns null, which the
  OneGoogle `hxt` caller handles as a no-op), the Primes Clearcut metric snapshot transmitter
  and clearcut client
  (`Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;->a(Context, htz)Ljpo;`
  and `Lhuh;->a()Ljpo;` return a no-op `jpo` proxy), the Primes lifeboat receiver, and the
  `android.net.http.MetaDataHolder` service with `android.net.http.EnableTelemetry=false`
  in the manifest. The `WildlifeHooks.telemetryDisabled()` switch is gated on the
  installed-patch status and saved preference, like every Phase AI host.
* `Debloat manifest` disables the exported Compose `PreviewActivity`, the hidden debug-only
  `FlagsSettingsComposeActivity` (its menu item is forced invisible and its backing `esg`
  flags store returns an empty, non-toggleable list, so it is not a useful hidden setting to
  expose), `AppDoctorReceiver`, `DiagnosticsReceiver` and `ProviderRelayReceiver`, leaving
  VPN services, the tile service, notifications, settings and account providers untouched.
* `Morphe settings` adds the Phase AI settings activity, startup provider and launcher alias
  with the Telegram updates link and backup/recovery controls. It also marks the stock
  `uses-feature android:name="com.google.android.feature.PIXEL_2022_EXPERIENCE"` as
  `android:required="false"` so the patched APK installs on non-Pixel devices; the app itself
  has no runtime `hasSystemFeature` check for that feature.

Non-Google device compatibility (`Non-Google device compatibility`, default on):
the manifest `PIXEL_2022_EXPERIENCE` relaxation covers installation, but the client also
queries a Phenotype Pixel VPN device flag (`Letr;->r()Ljpo;`, flag `45420057`) used by
`Leqq->o` isAllowedAccount and the quick-settings tile path. The compatibility patch forces
that flag query to a resolved true task, makes `Letr;->ap()Z` return true so the Google
CarrierConfig mobile-network gate does not disable VPN on mobile data, optionally forces the
`broader_ip_region` preference for a country-level IP region request, replaces the
Google-only Settings lockdown/app-bypass intents with AOSP `android.settings.VPN_SETTINGS`
on devices that lack Pixel Settings, and gives the missing
`content://com.google.android.settings.AdvancedVpnContentProvider` calls a safe Bundle/task
fallback. Its hooks are runtime-switchable from Morphe settings and gated on the selected
patch plus saved preference.

Honest limits: Google account/location eligibility (`PhosphorV1Service/EligibleInternal`),
Play Integrity (`Letl`/`Lhza`) and PPN provisioning remain server-authoritative. An
experimental `Allow client eligibility UI bypass` patch (default off) only relaxes the local
`Leqq;->o` check so the app attempts provisioning; it does not unlock the VPN service and is
documented as client-UI-only.

Telemetry controls are split into Cobalt, Westworld, Primes/Clearcut, OneGoogle Streamz/
Clearcut and app Clearcut switches under the master `Disable telemetry` toggle. The shared
`WildlifeHooks` build a no-op `jpo` proxy for Primes task returns, and `WildlifeSettingsActivity`
uses the host-styled shared settings layout with compatibility, experimental, privacy,
connection notes, built-in-changes, recovery/backup/storage and About sections.

Static verification: default patches (including `Non-Google device compatibility` and
`Google Sign-In support`) apply to the base APK with `morphe-desktop` 2.7.0 and the GmsCore
check targets `MainSettingsComposeActivity`; the patched manifest contains the
`SettingsLauncher` alias, the Phase AI provider and `PIXEL_2022_EXPERIENCE required=false`.
Device-verified on the test device (base + arm64/en/ru/density splits): launches via
`SettingsLauncher` to the native `Add Google Account to use VPN` screen; the bottom-right
`M` FAB opens `WildlifeSettingsActivity` with the host-style toolbar/cards, compatibility
switches, telemetry family switches and `Open system VPN settings` action; tapping that
action opens Android's `Settings$VpnSettingsActivity` on the non-Pixel device; after
granting the MicroG `GET_ACCOUNTS`/`EXTENDED_ACCESS` permissions the `Next` button opens the
MicroG account-add screen with no security exception. Signing into a Google account / VPN
provisioning was not performed and remains server/Play-Integrity gated.

## Kimi Google Sign-In / MicroG 8.0 fix (2026-12-28)

**Report:** GitHub issue #4 ("Kimi not working") and its 2026-12-27 comment: Kimi v3.2.5
patched with bundle 1.4.3 (10 patches applied) showed `Login failed` after
`Continue with Google`; the reporter said they "updated everything". No device model,
MicroG version or logcat was supplied in the issue.

**Root cause (bundle-side):** The 1.4.3 bundle still defaulted the GMS vendor to
`app.revanced.android.gms` (MicroG 7.x) and `KimiGoogleSignInActivity` hardcoded that
package for the MicroG `auth.GOOGLE_SIGN_IN` intent. Morphe MicroG 8.0+ renamed its
package to `app.morphe.android.gms`, so on a device with only MicroG 8.0 the adapter threw
`ActivityNotFoundException`, delivered a canceled credential result, and Kimi showed
`Login failed`. PR #9 (merged in this branch) changed the default vendor to
`app.morphe.android.gms` and made every Phase AI sign-in activity resolve the package via
`GmsCoreSupportPatch.getGmsCorePackageName()`; static apply on Kimi 3.2.6 now produces a
vendor-consistent manifest (`app.morphe.android.gms` queries, `app.morphe.gms.EXTENDED_ACCESS`,
spoof metadata, `MICROG_PACKAGE_NAME`) and no `app.revanced.android.gms` references.

**3.2.6 decompile check:** Kimi 3.2.6 (398) still uses Credential Manager with the
framework provider `h6/m.onGetCredential(Context, h6/p, CancellationSignal, Executor, h6/i)`
and the Play Services provider `CredentialProviderPlayServicesImpl.onGetCredential(...)`;
both are instrumented. The request wraps option classes `tq/a` (classic Google ID-token
bundle keys) or `tq/b` (SIWG `.siwg.` bundle keys) with the same server client ID
`626581754197-v82pavblj7tgk6ap9ouqbi9lv821l6qo.apps.googleusercontent.com` and a per-login
nonce; the credential/response types moved to `h6/n`/`h6/q`, and exceptions are `i6/d`
(canceled) / `i6/j` (no credential). The response bundle keys Kimi parses are unchanged
(`com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID` / `BUNDLE_KEY_ID_TOKEN` /
names / photo). Kimi 3.2.3 still matches the legacy `h6/n` provider, `h6/o` credential,
`h6/r` response and `h6/j` callback anchors.

**Additional hardening in this branch:** Kimi's hook now handles only Google ID-token
requests (`handleGoogleSignIn` returns false so non-Google Credential Manager requests stay
stock), propagates the request's server client ID as well as the nonce (removing the
hardcoded client ID from the adapter), and fails the credential callback with an error
instead of leaving Kimi waiting if a response cannot be built. All matching is unchanged
for 3.2.3/3.2.5/3.2.6.

**Verification:** static apply of the rebuilt bundle to the 3.2.6 base APK applied 10/10
default patches with `failedPatches: []`; patched DEX has the conditional hook in both
providers and the activity resolves `GmsCoreSupportPatch.getGmsCorePackageName()`; unit
tests cover request gating, 3.2.6/legacy callback/exception dispatch and response mapping;
fixture-aware tests (opt-in env paths) verify the decoded 3.2.6 and 3.2.3 anchors plus the
patched manifest vendor consistency; `scripts/check-microg-contract` passes against Morphe
MicroG 8.0.1. Device sign-in with a real Google account was **not** re-run in this pass (the
only phone was busy); Kimi's server-side Google ID-token/nonce and account checks remain
unchanged and are not bypassed. Users on 1.4.3 must update to the new bundle and repatch,
and the installed MicroG must match the patch's MicroG package option.

### Follow-up: real-device login still failed after the 3.2.6 build (fixed)

Real-device verification on Android 15 with Kimi 3.2.6 + MicroG 8.0.0 showed the earlier
pass was incomplete: tapping `Continue with Google` opened three MicroG account pickers
plus the stock `com.google.android.gms` CredentialChooser/GoogleSignInActivity overlay, and
selecting MicroG accounts returned to Kimi's login screen. Stock GMS logged
`GetGoogleIdOperation failed [28444]` / `UNREGISTERED_ON_API_CONSOLE`, while no
`MorpheKimiAuth` logs appeared.

**Root cause (decompile + logcat):** Kimi calls `wd.a.N` -> `b5.b.b`, which selects the
framework provider `h6/m.onGetCredential` on API 34+ (Android 15 here) instead of
`CredentialProviderPlayServicesImpl`; Kimi's `b30.j` retries up to three Google requests
(classic `tq/a` then SIWG `tq/b`). The hook smali emitted
`if-nez v0, :kimi_stock_credential; return-void; :kimi_stock_credential` — the condition
was inverted. `handleGoogleSignIn` returning true (handled) jumped into the stock
framework Credential Manager body and started the stock GMS provider overlay, while a
return value of false returned early without running stock. The stock GMS request failed
fast for the re-signed package, Kimi retried, and each retry launched another MicroG
picker; the callback was eventually overwritten/failed so Kimi stayed on login.

**Fix:** emit `if-eqz v0, :kimi_stock_credential` so handled Google ID-token requests
return before the stock provider, and only unhandled/non-Google requests fall through to
stock. `KimiHooks.registerPendingRequest` ignores a duplicate hook for the same in-flight
callback, cancels a superseded pending request with `TYPE_USER_CANCELED`, synchronizes
pending state and logs under `MorpheKimiAuth`. Tests assert the exact `if-eqz` ordering
and exercise duplicate/supersede behavior. Older 3.2.3/3.2.5 anchors share the same
instrumentation and stay compatible.

**Device verification (2026-12-28, Android 15, Kimi 3.2.6 + MicroG 8.0.0):** rebuilt
signed merged APK (base+arm64_v8a+xxhdpi, same Morphe cert) installed with `-r`
(`firstInstallTime` preserved); after signing out, one tap on `Continue with Google`
opened exactly one MicroG `AuthSignInActivity` chooser with no stock GMS
CredentialChooser/GoogleSignIn overlay and no `UNREGISTERED_ON_API_CONSOLE` error.
Selecting the Madusha account returned to Kimi home
(`Hi Madusha Sandaruwan...`, `Upgrade Plan`) and survived a force-stop/relaunch; no
`Login failed` or fatal exception occurred.
