# Phase AI app line (v1.3.0 development)

The `phase/ai-v1.3` branch carries the shared Phase AI runtime for **Bing / Copilot**,
**DeepSeek**, **Grok**, **Kimi**, **Liner**, **MiniMax**, **Pixel Studio**,
**Sider**, **Microsoft Copilot** (`com.microsoft.office.officehubrow`) and
**VPN by Google** (`com.google.android.apps.privacy.wildlife`). `patches-list.json` is the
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
settings seam (DeepSeek, Kimi) or a host-specific FAB hook (MiniMax) show an in-app entry/FAB;
Compose/RN hosts without one (Grok, Liner, Sider, Pixel Studio) get the shared
`MorpheMenuController` FAB installed by `PhaseAiInitProvider` (Sider limits it to the Compose
profile/settings screen). Every settings screen renders the shared About section with the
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

## Pixel Studio GoogleAuth AANG fallback (2026-12-21)

Pixel Studio's TikTok/OneGoogle account layer does not use GoogleSignInAccount directly: after
the MicroG account prompt it requests accounts, capabilities and account restrictions through
the bundled GMS `GoogleAuth.API` (AANG) service on `Ljyh`. MicroG does not register that
service, so the stock calls fail with `API_DISABLED` and the app shows its generic
"Something went wrong" screen after the user chooses an account. The `Google Sign-In support`
patch now reroutes `Ljyh.b(Ljxo;)`, `Ljyh.d(Ljxv;)` and `Ljyh.a(Ljxm;)` into
`PixelStudioHooks`, which:

* build the `jxp` account list from `AccountManager.getAccountsByType("com.google")` as `jxu`
  entries and complete the app's `kti` Task;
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
