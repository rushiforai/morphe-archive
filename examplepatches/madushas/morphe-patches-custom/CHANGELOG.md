# Changelog

All notable changes to Madusha's Morphe patch bundle (Pdb, MyDialog, Strava, Runna and other supported apps). The Manager reads this file to show per-app update hints and the in-app changelog.

## [1.5.0](https://github.com/madushas/morphe-patches-custom/compare/v1.4.3...v1.5.0) (2026-12-29)

### ✨ New Features

* **Shared:** Add universal opt-in `Block Play Store updates` patch (default off) that sets the manifest `versionCode` to `Int.MAX_VALUE` to detach from Play Store updates while preserving in-app `PackageInfo.versionCode` and `getLongVersionCode()` reads with the original version code (upper 32 bits of `versionCodeMajor` kept); incompatible with later downgrades/stock updates and root-mount setups.
* **DeepSeek:** Add `Multi-account switching` (default on, runtime toggle in Morphe settings). Saved sign-ins are encrypted with AndroidKeyStore AES-GCM under the app's no-backup directory: DeepSeek snapshots its `key_user_info` MMKV session string. An **Accounts** section in Morphe settings lists the current and saved accounts with confirmed Add another account (save current, clear live session, restart to sign-in), Switch (save current, restore chosen session, restart) and Remove (delete local snapshot only). Chats, account-scoped settings and other local data are not touched or archived; server accounts are never deleted. Verified by unit tests, static apply, DEX inspection, and on-device account add/switch on DeepSeek 2.11.1.
* **Pdb:** Rebuild Pdb support from scratch for **2.145.0** (versionCode 2800, APKS, minSdk 29; 2.135.1/2.143.0/2.144.0 dropped). New target-only patch set: `Allow standalone install (split-less APK)`, `Bypass PairIP license check` (license-check-only variant, restores `pdb.app.App`), `Disable first-party analytics` (stops `/metrics/ab` and `/metrics/user_events/batch/v2` uploads), `Disable local install & signature gate` (client install-source/signer probes only; server Play Integrity stays), `Disable third-party trackers` (Google Analytics/AppMetrica disabled, Firebase Analytics/Performance/Crashlytics opted out, ad-ID permissions removed, push kept), `Fix app icon`, `Google Sign-In support` (classic Play Services `SignInHubActivity` via shared `GmsCore support (MicroG)` with Pdb cert SHA-1, package visibility, account permissions and availability-check success; MicroG with a signed-in Google account required, server-side checks still apply), honest `Mock Pro (client-side)` (client flags only; premium Soul filters/coins/type unlocks remain server-authoritative), `Morphe settings` (native settings row + launcher long-press shortcut, **no main-screen FAB**, runtime switches, hidden developer options, Limits tools, pause, backup/restore, diagnostics, About/Telegram), `No profile-visitor limit`, `Remove ads`, `Show profile IDs on names`, `Soul history`, and optional `Relocate runtime MMKV copy`. Removes legacy FAB/bubble, Extras activity, icon-alias switcher, profile-chat entry and old multi-version anchors/tests.

### 🐛 Bug Fixes

* **Glassdoor:** Fix 13.18.1 crashing before any UI with `ExceptionInInitializerError` / `NullPointerException: pattern == null` in `ahp.<clinit>`: R8 renames PairIP holder classes per release, so the legacy capture matched zero 13.18.1 holders and was silently skipped. Add a captured 13.18.1 holder set (35 holders, 1549 strings + 3 method bindings, including empty-string fields), version-scope its selection, and make 13.18.1 baking fail closed on stale holders. Verified on-device: no crash, reaches `MainActivity`, and the Morphe settings shortcut opens; main screen remains the documented empty-root VM residual.
* **Shared:** Detect when a location-using host app is routed to a MicroG/GmsCore package that lacks Android location runtime permissions and show a prompt with an **Open MicroG settings** shortcut, instead of leaving location apps such as Strava stuck on "Acquiring GPS" after MicroG 8's own background permission activity is blocked by Android 14+. Arm the lifecycle hook from a manifest-registered startup provider before any Activity, and build the stock-GMS package name at runtime so the GmsCore DEX vendor rewrite cannot turn the vendor guard into a vendor-vs-vendor check that hides the dialog.
* **Kimi:** Fix the Google Sign-In provider hook being inverted on 3.2.3/3.2.5/3.2.6: a handled Credential Manager Google ID-token request now returns before the stock provider, so a single MicroG chooser opens with no stock Google Play Services overlay (`UNREGISTERED_ON_API_CONSOLE`), and non-Google credential requests still fall through to stock. Duplicate hook calls for the same pending request are ignored, a superseding request cancels the old callback cleanly, and the adapter logs under `MorpheKimiAuth`. Repatch Kimi and reinstall with the matching MicroG package.
* **Strava:** Make the recording screen's touch-lock shield a clearly visible dark scrim (`#B3000000`) while locked instead of fully transparent, so taps swallowed by the locked shield are not mistaken for an unlocked screen and the small **Tap to unlock** pill is easy to notice.
* **Shared:** Hide the Morphe settings "M" FAB on host main/home screens. Native in-app settings rows and the launcher long-press "Morphe settings" shortcut stay available, while the FAB is limited to native settings activities or explicit route-gated settings surfaces and removed immediately when leaving.
* **Pdb:** Fix the launcher long-press `morphe_settings` shortcut keeping the removed `PdbExtrasActivity` target on upgraded installs by making shared `MorpheShortcut.ensure()` compare the existing shortcut's action/component with the current settings activity and republish it (preserving other dynamic shortcuts, cleaning the old `morphe_phaseai_settings` id, and best-effort refreshing a pinned copy); same-target callers stay a no-op. Applies to every host using `MorpheShortcut`.
* **Kimi:** Fix Google sign-in failing with `Login failed` under Morphe MicroG 8.0 (`app.morphe.android.gms`): resolve the MicroG package from the patch vendor instead of hardcoding `app.revanced.android.gms`, read the server client ID and nonce from Kimi's Credential Manager request, leave non-Google credential requests stock, and deliver a credential error instead of hanging if the result cannot be constructed. Repatch Kimi with this bundle and install the matching MicroG package; Google and Kimi server-side account checks still apply.
* **Apneo:** Replace the persistent main-screen FAB fallback with the launcher long-press "Morphe settings" shortcut (the Capacitor WebView host has no native settings surface to attach it to).
* **Stamina:** Replace the persistent main-screen FAB fallback with the launcher long-press "Morphe settings" shortcut (the React Native host has no native settings surface to attach it to).
* **Sider:** Keep the Morphe settings FAB only on the Profile/settings tab and remove it as soon as the user returns to the main Home tab.
* **MyDialog:** Limit the in-app Morphe settings FAB to the settings page's own markers so it no longer appears on main/menu screens that show a generic "Settings" label.
* **Ninja VPN:** Stop installing the floating FAB controller on the Dashboard main screen; the native "Morphe settings" row in the app's own settings sheet and the launcher shortcut remain the entry points.
* **Pixel Studio:** Query MicroG's `auth.accounts` provider before `AccountManager` so the GoogleAuth (AANG) account list is visible on Android 16, and document the 2.3 sunset limit: the app intentionally shows the Open Gemini maintenance page instead of the removed image feed, and the feed RPC rejects non-attested devices; no attestation, entitlement or server-spoofing workaround is added.

### 🚀 Updated App Support

* **Pdb:** Support 2.145.0 only with the rebuilt Pdb patch set. The new default-on `Google Sign-In support` patch composes shared `GmsCore support (MicroG)` with Pdb's original cert SHA-1 `C2E08ED0BC51BAFE0576E317336F2C244335577E`, package visibility, account permissions and an availability-check success override so classic `SignInHubActivity` opens MicroG's account picker; MicroG with a signed-in Google account is required, Google and Pdb server-side account checks still apply, and email verification remains the no-MicroG fallback. Device-verified on Pdb 2.145.0: Google login completes and the upgraded launcher shortcut migrates to `PdbSettingsActivity`. Emulator note: Pdb is ARM-only; on an x86_64 emulator install the re-signed arm64 split with the standalone base to use native bridge.
* **Pixel Studio:** Re-verify 2.3.001.1014772875.01 (versionCode 192741) APKM compatibility with the existing default patches and signer; the empty home is the 2.3 sunset Open Gemini page plus the server's device-authorization gate, while launch and screenshot editing remain usable on non-Pixel devices.
* **Kimi:** Support 3.2.6 (versionCode 398) alongside 3.2.5 and 3.2.3 with dual-release event, promotion, model, AB, debug-panel, settings-entry and Google Sign-In anchors.
* **Sider:** Support 4.2.1 (versionCode 172) alongside 4.1.0 with dual-release telemetry, AppsFlyer, upgrade-prompt, Profile-tab and Google Sign-In anchors.
* **Glassdoor:** Support 13.18.1 (versionCode 125682) alongside 13.16.0 and 13.15.1 with the existing PairIP and tracker anchors re-verified.
* **Jooble:** Support 1.51.0 (versionCode 295879) alongside 1.49.0 and 1.47.0 with the existing ad and tracker anchors re-verified.
* **Skillshare:** Support 5.5.0 (versionCode 7711) alongside 5.4.81 with the existing entitlement and tracker anchors and optional Sentry handling.

## [1.4.3](https://github.com/madushas/morphe-patches-custom/compare/v1.4.2...v1.4.3) (2026-12-25)

### 🐛 Bug Fixes

* **Grok:** Hide the whole model-selector Premium upsell banner card so no invisible clickable area remains at the top of the selector; the model rows and locked models are unchanged.

## [1.4.2](https://github.com/madushas/morphe-patches-custom/compare/v1.4.1...v1.4.2) (2026-12-25)

### ✨ New Features

* **Grok:** Add `Hide premium reminders` (default on, switchable in Morphe settings) to hide the Try Premium chip, drawer/sidebar/settings upgrade banners, model-picker Premium upsell banner and subscription offer sheet; locked models, account state, model access and quotas are unchanged.

### 🐛 Bug Fixes

* **Runna:** Enable `OpenStreetMap base map (no API key)` by default so the map works after re-signing without a Google Maps API key; can still be turned off in Morphe settings.

## [1.4.1](https://github.com/madushas/morphe-patches-custom/compare/v1.4.0...v1.4.1) (2026-12-25)

### ✨ New Features

* **Bing / Copilot:** Support 34.7.441218006 (versionCode 441218006) alongside 34.7.441217022 with re-anchored ad, paid-tier and tracker fingerprints; server-side entitlements remain unchanged.
* **Kimi:** Support 3.2.5 (versionCode 397) alongside 3.2.3 with re-anchored Compose settings-row and navigation hooks for the new class layout.
* **DeepSeek:** Support 2.11.1 (versionCode 314) alongside 2.10.4 and 2.10.0 with refreshed Credential Manager, settings-page navigation and sign-in response/exception hooks.
* **Grok:** Support 1.2.67-release.01 (versionCode 11267201) alongside 1.2.66 and 1.2.60 with re-anchored analytics, Mixpanel, session-replay, Castle, paywall, shortcut and Google Sign-In hooks.
* **Hutch:** Support 5.1.0 (versionCode 400540001) alongside 5.0.0 and 4.4.1 with the same signer and unchanged library anchors.
* **Material Capsule:** Support 20.9 (versionCode 209) alongside 20.5 with refreshed target metadata and manifest debloat compatibility.
* **Pdb:** Support 2.144.0 (versionCode 2793) alongside 2.143.0 and 2.135.1, updating the app-scoped base-activity anchor to `Lje1;`.
* **Runna:** Support 9.1.0 (versionCode 2099) with re-verified hooks and the OpenStreetMap base-map patch unchanged.

## [1.4.0](https://github.com/madushas/morphe-patches-custom/compare/v1.3.3...v1.4.0) (2026-12-22)

### ✨ New Features

* **Ninja VPN:** Add new app support for `app.ninjavpn.android` 1.4.8 (versionCode 45, arm64-v8a) with `Remove ads`, `Disable trackers`, `Debloat manifest`, `Disable prompts`, a native `Morphe settings` entry row at the top of the app's own settings sheet plus launcher long-press shortcut, `Server favourites & hidden` native star/hide row controls with ordered favourites and hidden-server management, `Hide Pro servers` display filter with Morphe switch, and the cosmetic `Subscription UI only (cosmetic)` patch.
* **Ninja VPN:** `Subscription UI only (cosmetic)` (default on) shows the local Subscription/Active UI state only; it does not unlock a paid subscription or paid datacenters, and Play Billing tokens, paid server flags and Play Integrity stay server-side.
* **Shima+ Dynamic Island:** Support 0.7.0 (versionCode 18) alongside 0.5.1 with re-anchored local `Unlock Pro`, updated PairIP/tracker/ad patches, and a new `Debloat` patch that removes obsolete storage/Bluetooth permissions, disables DataTransport and the exported profile receiver.
* **Apneo:** Add `Morphe settings` with the shared settings screen, launcher long-press shortcut and bottom-right `M` FAB fallback for the Capacitor WebView host.
* **Stamina:** Add `Morphe settings` with the shared settings screen, launcher long-press shortcut and bottom-right `M` FAB fallback for the React Native host.

### 🐛 Bug Fixes

* **Ninja VPN:** Fix native server-row star/hide controls not rendering by injecting the row hook before `dt0.b` reuses `p0` for its listener, and keep the WebView/React Native Morphe FAB persistent across host content-view changes so the Stamina entry stays visible.

## [1.3.3](https://github.com/madushas/morphe-patches-custom/compare/v1.3.2...v1.3.3) (2026-12-22)

### ✨ New Features

* **Apneo:** Add new app support for `com.vmi.apneo.android` 1.5.13827 (APKS) with `Disable trackers` (disables Adjust plugin calls, referrer receiver and lifecycle provider; neutralises Google Analytics for Firebase plugin calls and measurement components; turns off Facebook auto events and advertiser-ID collection while keeping Facebook login; removes AD_ID, install-referrer and AdServices permissions) and opt-in `Unlock Apneo Pro (client-side)` (default off; forces the bundled web UI to Subscribed/Unlocked; Apneo server receipt validation still applies).
* **Stamina:** Add new app support for `com.shuowang.stamina` 1.24.2 (41) with `Bypass PairIP license check`, `Disable trackers` (disables Facebook components and auto events/advertiser-ID collection, neutralises PostHog session replay and redirects its host, freezes Expo OTA updates, removes ad permissions) and `Debloat unused components` (disables Amazon IAP receiver/activity and removes `SYSTEM_ALERT_WINDOW`; keeps `DETECT_SCREEN_CAPTURE` required by expo-screen-capture at startup).
* **Apneo:** Add `Google Sign-In support` for Apneo's classic Play Services `SignInHubActivity` flow through MicroG/GmsCore with original certificate `C2E8028009669D02C25BFE775A62328191F3C6C2`, package visibility, account permissions and `GoogleApiAvailability` success checks.
* **Shared:** Make the GmsCore tracker cleanup tolerate vendor-renamed `AD_ID` permissions so Apneo still applies cleanly alongside GmsCore support.

### 🐛 Bug Fixes

* **Strava:** Fix GPS/location detection and workout recording under MicroG by namespacing the fused-location service intent action `com.google.android.location.internal.GoogleLocationManagerService.START` for fork vendors; stock GMS and official MicroG keep the Google literal action.
* **Tooling:** Rebrand the README and project metadata from the original Pdb-only name to Madusha's Morphe Patches, a multi-app Morphe patch bundle for Android.

## [1.3.2](https://github.com/madushas/morphe-patches-custom/compare/v1.3.1...v1.3.2) (2026-12-21)

### 🐛 Bug Fixes

* **MyDialog:** Remove the test-only `test.omobio.dialogsc` side-by-side package alias. The bundle now lists only the production MyDialog package (`net.omobio.dialogsc`), with all 17 MyDialog patches available on that entry; the duplicate MyDialog source in Morphe Manager is gone.

## [1.3.1](https://github.com/madushas/morphe-patches-custom/compare/v1.3.0...v1.3.1) (2026-12-21)

### 🐛 Bug Fixes

* **DeepSeek:** Remove the accidental `com.deepseek.chat.nov` ("DSeek") lookalike compatibility entry. The bundle now targets only the official `com.deepseek.chat` package, adding 2.10.4 (versionCode 310, APKS) alongside 2.10.0 and re-anchoring Credential Manager, settings-entry and navigation hooks for the genuine 2.10.4 build while keeping the 2.10.0 anchors.

## [1.3.0](https://github.com/madushas/morphe-patches-custom/compare/v1.2.0...v1.3.0) (2026-12-21)

### ✨ New Features

* **DeepSeek:** Add `Disable update prompts` to skip the automatic update check and dialog at launch and during chats while leaving manual check and Update required intact.
* **DeepSeek:** Add opt-in `Show Expert and Vision models` (default off) to list Expert and Vision in the model picker; server access and quotas stay enforced.
* **Shared:** Add opt-in `Clear old cached images` (3, 7 or 30 days) to every Phase AI settings screen, run once a day from the shared startup provider.
* **Bing / Copilot:** Add the native `Morphe settings` menu with the shared Telegram updates link, launcher long-press shortcut and bottom-right Morphe FAB.
* **DeepSeek:** Add support for the `com.deepseek.chat.nov` 2.10.4 (DSeek) variant with its own compatibility, signer mapping and dual-version patch anchors.
* **Liner:** Add the opt-in `Block JavaScript analytics upload` static Hermes patch (default off) that redirects the Amplitude JS upload URL to an `.invalid` endpoint.
* **Strava:** Add `Google Sign-In support` for Strava's classic Play Services flow through MicroG/GmsCore, with explicit original certificate `0B2B63B14D04BD13FC14C75AADC1B1FA0E446337`, package visibility, account permissions and GoogleApiAvailability success checks.
* **Grok Build:** Add new app support for `ai.x.grok.build` 0.6.0 with `Bypass PairIP license check` and the shared native `Morphe settings` menu (launcher shortcut, Morphe FAB and Telegram link).
* **Microsoft Copilot:** Add new app support for `com.microsoft.office.officehubrow` 16.0.20813.20018 with the shared native `Morphe settings` menu and `Strip ad identifiers` manifest privacy cleanup.
* **Microsoft Copilot:** Add default-on `Disable trackers` (Microsoft Aria/ACT, UCS, AppCenter/MERP, Sentry and Singular entry points, telemetry receivers and manifest opt-ins), `Debloat manifest` (release Compose preview activity), and opt-in `Show hidden developer settings` (default off) exposing Copilot's shipped Fluid Developer Settings UI; M365/account entitlements stay native/server-validated.
* **Microsoft Copilot:** Add default-on `Bypass code transparency check` so the re-signed patched build opens instead of showing the blocking "Can't open app — this app may not be from a trusted source" dialog; account and M365 licensing checks stay native/server-side.
* **Microsoft Copilot:** Add default-on `Fix Microsoft account sign-in` so MSAL/OneAuth sends the original Microsoft signing-certificate SHA-1 in the `msauth://` redirect URI instead of failing with `invalid_request: redirect_uri is not valid` after re-signing; account/MFA/M365 licensing checks stay native/server-side.
* **Microsoft Copilot:** Extend `Disable trackers` to gate the native Office Diagnostics structured trace bridge (`Diagnostics_SendDiagnosticTraceNative`), removing the remaining native diagnostic telemetry and preventing a `libmso20android.so` SIGSEGV when the login flow reports an account-not-found diagnostic after cancelling the credential picker.
* **Microsoft Copilot:** Restore the original Microsoft signing certificate through the shared `Spoof app signature` hook (pinned original cert auto-seeded for Copilot's v3-only base) so native Office JNI/telemetry callbacks no longer SIGSEGV after re-signing; `Fix Microsoft account sign-in` now depends on it, and `Bypass code transparency check` skips only the DEX/.so digest comparison while keeping JWT validation.
* **VPN by Google:** Add new app support for `com.google.android.apps.privacy.wildlife` 2026.12.12.1042813214.0 (APKM) with `Disable trackers` (Cobalt event loggers, Westworld/setup metrics, Cobalt no-op task gates and Primes lifeboat receiver), `Debloat manifest` (preview and diagnostic receivers), and the shared native `Morphe settings` menu/FAB plus a `VPN by Google` launcher alias for its settings screen; the VPN itself stays Google account and Play Integrity server-gated.
* **VPN by Google:** Add `Non-Google device compatibility` (default on) forcing the Phenotype Pixel VPN device flag query true, allowing VPN on mobile networks instead of the carrier-config default, adding an optional country-level wider IP region request, falling back to AOSP system VPN settings when Pixel Settings lockdown/app-bypass activities are missing, and safely handling missing Google `AdvancedVpnContentProvider` always-on queries. Add opt-in `Allow client eligibility UI bypass` (default off) that only relaxes the client UI/start check; Google account/location eligibility, Play Integrity attestation and PPN provisioning remain server-validated.
* **Microsoft Copilot:** Add `Google Sign-In support` with the shared GmsCore/MicroG metadata, account permissions, package visibility and GoogleApiAvailability checks.
* **Microsoft Copilot:** Route Copilot's Google ID-token Credential Manager requests through the MicroG account picker (both native add-account and Microsoft-login Google flows, with `.siwg` option keys) and bypass the bundled Play Services availability checks so the picker opens on Android 14+; non-Google credential requests stay stock, and Google/Microsoft server validation still applies.
* **Microsoft Copilot:** Add opt-in `Hide upgrade nudges` (AI upsell nudges and feature upsell sheet) and `Skip Copilot onboarding` (first-run FRE decisions) patches, and make `Show hidden developer settings` runtime-gated with Developer tools controls: enable toggle, Open Fluid Developer Settings button and Reset hidden debug settings.

### 🔧 Improvements

* **Runna:** Keyless OpenStreetMap map now drives the overlay camera directly from accepted location fixes in one JS call (removing the 50 ms reflection/Binder camera poll), caches route reflection, mirrors only changed or appended route points, caps the tile cache, and fixes mock-location preference. Runna sign-in remains browser/OIDC AppAuth, not GMS.
* **Bing / Copilot:** Support 34.7.441217022 (441217022) with re-anchored Remove ads (AdsCardView, AdsCardContent, Compact, Legacy, Horizontal, Multimedia and AdsSummary), Show paid-tier mapper, and Adjust lifecycle provider cleanup.
* **Strava:** `Remove upsells & promos` now skips the removed legacy maps data-peek renderer on 494.14 with a log note instead of aborting default patching; the modular upsell dispatcher gate still applies.
* **VPN by Google:** Narrow merged-class telemetry gates to the exact Cobalt/Westworld logger methods, cover OneGoogle Streamz/Clearcut/event-logger and HTTP telemetry metadata, and disable the hidden empty debug flags editor.
* **VPN by Google:** Split telemetry switches into Cobalt, Westworld, Primes/Clearcut, OneGoogle and app Clearcut families and expand the host-styled Morphe settings page with compatibility, experimental, privacy, connection and built-in-change sections (including an Open system VPN settings action).
* **Microsoft Copilot:** Split telemetry switches into UCS, native Office Diagnostics, Aria/ACT, AppCenter/MERP, Sentry and Singular families and expand the host-styled Morphe settings page with account/sign-in and built-in-change sections.
* **Shared:** Every Phase AI app now initializes the settings store and crash-loop safe mode once per process through `PhaseAiInitProvider`, and every settings screen shows the Telegram updates & discussions link through the shared About section.
* **Shared:** Per-app installed-patch status registries gate runtime hooks and settings rows so unselected patches stay hidden and stock behavior is preserved.
* **Shared:** Unified the Phase AI backup schema across booleans, enums and integers, including cache cleanup and the new DeepSeek update and Expert/Vision toggles.
* **MiniMax:** Settings screen rewritten around the selected-patches-only model with privacy and UI-only feature rows.
* **Kimi:** Support 3.2.3 (395) with re-anchored event sink, promotion cache clear, model/AB/ASR/debug-panel, navigation/settings and Google Sign-In targets; add AppLog/ALink tracker guards and an Audio transcription AB toggle.
* **Grok:** Support 1.2.66-release.00 (11266200) alongside 1.2.60 with dual-version structural anchors for paywall, flags, analytics, telemetry, session replay, settings and Google Sign-In; adapt credential result delivery and remove temporary auth debug logging.
* **MiniMax:** Support 4.26.1 (42601) alongside 4.25.0 with structural dual-version anchors, decoy exclusions, residual Sensors hooks and Facebook auto-event/advertiser-ID metadata off-switches.
* **Shared:** MicroG account permission prompt now also runs on the first resumed activity from the startup provider, so hosts that hand off to a separate sign-in activity (Pixel Studio) show the account prompt and load accounts.
* **Pixel Studio:** Settings screen rewritten around the selected-patches-only model with the shared storage and About sections.
* **Sider:** Settings screen rewritten around the selected-patches-only model with privacy, prompt and storage controls.
* **Liner:** Settings screen rewritten around the selected-patches-only model with privacy and storage controls.
* **Grok:** Settings screen rewritten around the selected-patches-only model with the quick setups, backup and storage controls.
* **Kimi:** Settings screen rewritten around the selected-patches-only model with privacy, gated-model, AB-feature, debug-panel and voice controls.
* **Shared:** The Phase AI settings FAB now uses the host app accent and shares the same launcher shortcut id/icon as the generic Morphe settings menu.
* **Shared:** Phase AI launcher-entry hosts without an in-app settings seam now receive the shared Morphe FAB controller through the init provider.
* **Shared:** Phase AI launcher shortcuts are re-ensured on every activity resume so hosts that rebuild their dynamic shortcuts (Kimi, Grok, DeepSeek) keep the "Morphe settings" entry, and the old pre-shared Phase AI shortcut id is cleaned up on upgrade.
* **Kimi:** Toggleable feature patches now default on so the Morphe settings screen exposes the full switch set (gated models, AB features and debug panels); add the shared pause/recovery, backup and built-in-changes sections.
* **Grok:** Toggleable feature patches now default on so the Morphe settings screen exposes the full switch set (debug menu and Imagine watermark); add the shared pause/recovery, backup and built-in-changes sections.
* **MiniMax:** Toggleable feature patches now default on so the Morphe settings screen exposes the full switch set (gated models); add the shared pause/recovery, backup and built-in-changes sections.
* **MiniMax:** Split telemetry controls into Sensors/Meerkat analytics, web telemetry and network logging switches, and add a runtime `Use bundled web assets` toggle that restores MiniMax's original remote-update path when off.
* **MiniMax:** Add the shared bottom-right Morphe "M" FAB on the app's own settings screen, inset above the navigation bar with a visible bottom margin.

### 🐛 Bug Fixes

* **Pixel Studio:** Fix Google Sign-In showing "Something went wrong" after choosing an account by routing the bundled GMS GoogleAuth (AANG) account list, capability and restriction queries through Android's AccountManager/MicroG instead of the unavailable AANG service; verified on device from account selection to the home screen.
* **Pixel Studio:** Fix Google Sign-In's package verifier helper returning the wrong parameter register (`p2` instead of `p1`).
* **Pixel Studio:** Disable trackers now also blocks the Apps Framework `ClientLoggingBackend` direct Clearcut upload path; Morphe settings drops the redundant startup shortcut hook.
* **Liner:** Fix the Sentry gate hooking the unused 2-arg `init` overload and Google Sign-In resolving `null` instead of `Boolean.TRUE`; disable native Firebase Analytics collection metadata, restore `MainApplication` in the PairIP bypass, and add a manifest test.
* **Sider:** Fix `Disable AWS analytics` skipping Clickstream initialization and gating all category overloads; gate AppsFlyer SDK init/event chokepoints; fix upgrade-prompt AUTO mode and block direct upgrade intents with a private no-op activity; deliver Google Sign-In errors on failure.
* **DeepSeek:** Fix Local settings knobs never writing by using real MMKV `put*`/`remove` methods with structural singleton lookup and only writing saved keys; adapt Google Sign-In response/error reflection to 2.10.4 names.
* **Kimi:** Fix `Show gated models (UI only)` inverting the free-tier predicate and changing stock behavior when off; restrict tracker manifest cleanup to real components and include AppLog components.
* **MiniMax:** Fix the settings row being skipped when the activity is recreated by injecting at `onCreate` entry.
* **Grok:** Read feature-flag overrides without allocating the full settings map and stop writing `android:enabled` to the AppsFlyer `<queries>` action.
* **MiniMax:** Fix GmsCore support failing to find the launch Activity's `onCreate` when `MainSplashActivity` inherits it from `BaseActivity`; the check now resolves the nearest superclass implementation.
* **Shared:** Fix Phase AI hooks failing open on every app except Grok because the settings store was not initialized at app startup.
* **Shared:** Suspend-style runtime guards now resolve the static `Lkotlin/Unit;` singleton field present in the build (app-shrunk field names or the extension dex `INSTANCE`), fixing launch `NoSuchFieldError` crashes in DeepSeek and MiniMax while keeping Kimi and Grok safe.
* **MiniMax:** Fix the settings row injection on activity recreation, add the new Audio transcription/settings status wiring and keep Facebook login initialization while disabling auto events and advertiser-ID collection.
* **Kimi:** Fix the Claw AB anchor, audio-transcription toggle, ASR vendor setter/reset and Google Sign-In error callback/reflection; remove temporary auth debug logging and gate tracker hooks on installed-patch status.
* **Shared:** Fix the Phase AI in-app Morphe FAB attaching an empty hidden container instead of the native-styled Morphe "M" button, and reuse the shared FAB view/tag so it cannot overlap the generic menu button.
* **Liner:** Remove the misleading `Report paid plan` patch. It rewrote local plan/credit payloads so the account screen showed Pro and 2,500 credits, but Liner's servers enforce Pro models and credits, so Pro-model chats still failed with "You ran out of credits"; the settings screen no longer offers the local plan/tier controls.
* **Sider:** Hide the Morphe FAB on the home/main screen; keep it on the app's profile/settings screen only, where the Account, Language and Haptic Feedback settings live.
* **Shared:** Morphe FABs now add the system navigation-bar inset to their bottom/right margins so they sit above the navigation bar with a visible bottom gap instead of overlapping it on edge-to-edge hosts.
* **Shared:** Phase AI Morphe settings screens now follow the host app's own style: a fixed host-coloured toolbar with a native back affordance and title, grouped rounded cards with row dividers, whole-row toggles, native single-choice dialogs instead of bare spinners, host text/accent colours with a contrast floor, and full-width content inset under the status and navigation bars.
* **Shared:** The standard Morphe settings screen used by Runna, MyDialog and the generic hosts now shares the same host-style layout: fixed host-coloured toolbar with back affordance, grouped rounded cards with inset dividers, whole-row toggles, native single-choice dialogs, contrast-floored host colours and full-width inset content; MyDialog's theme picker and data rows use the shared grouped rows.

## [1.2.0](https://github.com/madushas/morphe-patches-custom/compare/v1.1.0...v1.2.0) (2026-12-20)

### ✨ New Features

* **Runna:** Add the opt-in `OpenStreetMap base map (no API key)` patch with Roads, Satellite, Terrain and Dark styles, a heading arrow, accuracy ring, route mirroring, pan, pinch, double-tap zoom and a recenter button.
* **Runna:** Add the opt-in `Custom Google Maps API key` patch with an `apiKey` option that replaces `google_maps_api_key_android`, validates the manifest and never logs the key.
* **Runna:** Open Morphe settings from the bottom-right "M" FAB and a launcher long-press shortcut, which stays published while Runna is active.
* **Hutch:** Add `Disable App Check` to skip the re-signed startup verification warning and App Check request headers.
* **Pdb:** Add the Telegram updates and discussions link to Pdb Extras and publish the launcher long-press Morphe settings shortcut alongside the native entry.
* **Strava:** Publish the launcher long-press Morphe settings shortcut alongside the native Extra Settings entry.
* **MyDialog:** Open Morphe settings from the bottom-right "M" FAB and a launcher long-press shortcut.
* **Glassdoor:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Hutch:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Jooble:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Material Capsule:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Nike Run Club:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Pluralsight:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Shima+ Dynamic Island:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **Skillshare:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.
* **We Love Deals:** Add the native-themed Morphe settings menu with a bottom-right "M" FAB and launcher long-press shortcut.

### 🚀 Updated App Support

* **Pdb:** Support 2.143.0 (versionCode 2785) with re-anchored patches.
* **Strava:** Support 494.14 (versionCode 12401045) with re-anchored targets and duplicate flat patches removed.
* **Runna:** Support 9.1.0 with re-verified anchors and device-tested customisation patches.
* **Hutch:** Support 5.0.0 with a split bundle, R8 re-shrift and updated SSL pinning handling.
* **Material Capsule:** Support 20.5 with re-verified anchors and fail-closed tests.
* **Nike Run Club:** Accept all 4.80.1 repack version codes (1717921625, 1717921628 and 1717921629) so APKMirror and APKCube builds patch and show the Morphe menu.

### 🔧 Improvements

* **Shared:** Morphe settings screens now draw a native-style app bar from the host palette with correct system-bar insets; Pdb Extras and Strava Extra Settings use the same chrome.
* **Shared:** Generic Morphe menu detection covers Compose, Flutter and React Native hosts, falls back to the always-visible "M" FAB where no native settings row exists, and reads broader settings titles and accessibility text.
* **Shared:** `Provide Original app certificate` manual options now override automatic extraction, rotated signing keys prefer V3.1 over V3 over V2 and Base64 DER input validates SHA-1 and SHA-256.
* **Shared:** Required patch anchors fail closed, string rewrites handle `const-string` and `const-string/jumbo`, Hermes edits validate header, version and footer and refuse ambiguous edits, and `SignatureHookApp` fails open with one logged error.
* **Shared:** The GmsCore manifest rewrite is shared by both patch paths, derives `EXTENDED_ACCESS` from the chosen vendor, requests `android.permission.FAKE_PACKAGE_SIGNATURE` with the legacy name and keeps manifest text edits.
* **Shared:** Certificate, signature and Strava settings globals reset per patch run.
* **Runna:** Customisation patches use declared Morphe string options instead of environment variables, default off, fail loudly when enabled empty and log hashed inputs.

### 🐛 Bug Fixes

* **MyDialog:** Fix Dark/AMOLED resetting to Light after selection and the settings screen not following the chosen palette.
* **MyDialog:** Fix the Hermes colour rewrite corrupting neighbouring strings by preserving shared prefix and suffix bytes and handling 3-digit colour tokens; version the cache so old bundles cannot hide changes.
* **MyDialog:** Recolour native React Native backgrounds, neutral labels and system bars in Dark/AMOLED so headers, tab bars, tiles and sheets stay readable while brand purple and white-on-accent text stay intact.
* **MyDialog:** Fix patch-time aborts when GmsCore support is combined with default patches by also stripping the vendor-rewritten `app.revanced.android.gms.permission.AD_ID`.
* **Pdb:** Fix `Show profile IDs on names` never showing IDs on fresh installs; names stay visible and IDs are appended as extra UI.
* **Pdb:** Fix `Chat button on profiles` patch-time failures on 2.143.0 by skipping framework `new-instance` types, formatting descriptors with parameter parentheses and emitting valid constructor smali.
* **Runna:** Fix the Morphe settings shortcut being removed by Runna's quick-actions module; it is now exported and re-published while Runna is active without disturbing Runna's own shortcuts.
* **Shared:** Fix `SignatureHookApp` throwing during static init or parcel hooks; it now fails open with a single logged error.

### 🧹 Changes

* **Tooling:** Added `scripts/verify-app`, `scripts/fingerprint-health`, `scripts/check-microg-contract`, `scripts/ci-synthetic-apply`, Gradle `verifyBundle`, `fingerprintHealth` and `syntheticApply`, and a CI synthetic-apply job; extension unit tests now run in verification.
* **Tooling:** `verifyBundle` rejects bundles missing DEX payloads, and the patch catalogue and README are regenerated for 1.2.0.
* **Tooling:** `Debug: log premium hooks (alpha)` is excluded from default builds and the catalogue unless explicitly enabled; local build scripts enforce app-version compatibility by default with `--force` or `MORPHE_FORCE=1` opt-in.
* **Tooling:** Removed unused `BuildSecrets` generation and added a Google API key check to public hygiene; shared `PatchLog` replaces `println` diagnostics.
* **Tooling:** The code namespace remains `app.template`; the rename inventory is in `docs/NAMESPACE-RENAME-INVENTORY.md`.

## [1.1.0](https://github.com/madushas/morphe-patches-custom/compare/v1.0.3-dev.5...v1.1.0) (2026-12-18)

### ✨ New Features

* five new app patch sets, fail-closed guards, category metadata, tooling ([dbcbf86](https://github.com/madushas/morphe-patches-custom/commit/dbcbf86))
* add patch support for Hutch, Material Capsule, Nike Run Club, Fitbit/Health, adidas Running and TextNow ([e717b96](https://github.com/madushas/morphe-patches-custom/commit/e717b96))

### 🐛 Bug Fixes

* deep links need a host (router reads path segments) — pdb://pdb.app/chat/{type}:{id} and /u/{id}; verified live on device ([0330d7a](https://github.com/madushas/morphe-patches-custom/commit/0330d7a))
* chat deep link colon format (router splits type:id), 30-min upsert dedupe for seen, native-styled history cards ([e164fc9](https://github.com/madushas/morphe-patches-custom/commit/e164fc9))
* native Soul history screen with per-entry Chat; drop redundant bubble Chat directly ([ab73dfa](https://github.com/madushas/morphe-patches-custom/commit/ab73dfa))

### 🧹 Changes

* merge: origin/main (release automation, MyDialog integrity/Power Plan work) into main ([7ecad69](https://github.com/madushas/morphe-patches-custom/commit/7ecad69))
* docs: store version audit before 1.1.0 (7 apps need re-anchor) ([e276d23](https://github.com/madushas/morphe-patches-custom/commit/e276d23))
* revert(MyDialog): entry back on the username card ([fe5c7d6](https://github.com/madushas/morphe-patches-custom/commit/fe5c7d6))
* fix(MyDialog): entry sits above the username card, not on top of it ([adabc5e](https://github.com/madushas/morphe-patches-custom/commit/adabc5e))
* docs: release notes for 1.1.0 (ready, awaiting go) ([9800ef6](https://github.com/madushas/morphe-patches-custom/commit/9800ef6))
* chore: regenerate the patch catalogue for 1.1.0 (106 patches) ([5756f84](https://github.com/madushas/morphe-patches-custom/commit/5756f84))
* chore: version 1.1.0 (stable release of the 1.1.0 dev line) ([9903a34](https://github.com/madushas/morphe-patches-custom/commit/9903a34))
* chore(Strava): modular refactor follow-ups (imports, gate helpers, targets) ([4117044](https://github.com/madushas/morphe-patches-custom/commit/4117044))
* feat(Strava): feature-switch panel and internal tools ([367b1ac](https://github.com/madushas/morphe-patches-custom/commit/367b1ac))
* fix(MyDialog): Appearance section in the settings-section list ([1072a4c](https://github.com/madushas/morphe-patches-custom/commit/1072a4c))
* docs: release prep for 1.1.0-dev.2 (blocked by the Strava WIP) ([faabe03](https://github.com/madushas/morphe-patches-custom/commit/faabe03))
* chore: version 1.1.0-dev.2 (matches the GitHub release tag convention) ([d838133](https://github.com/madushas/morphe-patches-custom/commit/d838133))
* docs: devlog for the theme-wrapper crash fix ([0ab76c3](https://github.com/madushas/morphe-patches-custom/commit/0ab76c3))
* fix(MyDialog): crash from the theme wrappers (register collision -> VerifyError) ([575a3c1](https://github.com/madushas/morphe-patches-custom/commit/575a3c1))
* docs: devlog for the runtime theme presets ([c4b7800](https://github.com/madushas/morphe-patches-custom/commit/c4b7800))
* feat(MyDialog): runtime theme presets (Dark / AMOLED) in Morphe settings → Appearance ([00f150f](https://github.com/madushas/morphe-patches-custom/commit/00f150f))
* refactor(Strava): modular patch layout following the repo standard ([e50eda2](https://github.com/madushas/morphe-patches-custom/commit/e50eda2))
* fix(MyDialog): anchor the entry on the username card, not the app bar ([ac38532](https://github.com/madushas/morphe-patches-custom/commit/ac38532))
* docs: devlog for the entry placement and brand-purple theme ([de004ff](https://github.com/madushas/morphe-patches-custom/commit/de004ff))
* fix(MyDialog): place the Morphe settings entry ON the user card, not over it ([2fb7cf7](https://github.com/madushas/morphe-patches-custom/commit/2fb7cf7))
* chore(Runna): commit the customisation patches and refresh the catalogue ([07fd607](https://github.com/madushas/morphe-patches-custom/commit/07fd607))
* feat(Runna): palette previews, colour picker and the appearance screen ([fded9e7](https://github.com/madushas/morphe-patches-custom/commit/fded9e7))
* fix(Runna): mirror res/raw into the theme cache dir ([4276809](https://github.com/madushas/morphe-patches-custom/commit/4276809))
* fix(MyDialog): make the in-app settings entry actually anchor on 18.7.3 ([66d1e2f](https://github.com/madushas/morphe-patches-custom/commit/66d1e2f))
* fix(Runna): read the stock overlay bytes before recolouring them ([18112f4](https://github.com/madushas/morphe-patches-custom/commit/18112f4))
* feat(Runna): runtime overlay colours for the Skia SVG assets ([d1c73aa](https://github.com/madushas/morphe-patches-custom/commit/d1c73aa))
* docs: devlog for the MyDialog data viewer ([df7765e](https://github.com/madushas/morphe-patches-custom/commit/df7765e))
* feat(MyDialog): data viewer for the app's own account payloads ([bc3efac](https://github.com/madushas/morphe-patches-custom/commit/bc3efac))
* docs: devlog for the MyDialog entry-fix, shortcut, permissions and settings-sections slices ([c5b6156](https://github.com/madushas/morphe-patches-custom/commit/c5b6156))
* feat(MyDialog): split the settings menu into Privacy / Permissions / Built-in sections ([239da43](https://github.com/madushas/morphe-patches-custom/commit/239da43))
* feat(MyDialog): strip the over-reaching advertising/attribution permissions ([107e006](https://github.com/madushas/morphe-patches-custom/commit/107e006))
* fix(MyDialog): make the Morphe settings entry findable (marker bug + launcher shortcut) ([c93dc33](https://github.com/madushas/morphe-patches-custom/commit/c93dc33))
* docs: devlog for the MyDialog 18.7.3 FAB removal and shared Hermes architecture ([6698d69](https://github.com/madushas/morphe-patches-custom/commit/6698d69))
* test(MyDialog): pin the FloatingWidget kill's fingerprint and fail-closed transfer tests ([8161dc3](https://github.com/madushas/morphe-patches-custom/commit/8161dc3))
* refactor(MyDialog): move the FAB patch onto the shared Hermes architecture ([c1d6cd3](https://github.com/madushas/morphe-patches-custom/commit/c1d6cd3))
* feat(MyDialog): Morphe settings entry and runtime gates for 18.7.3 ([b4e8619](https://github.com/madushas/morphe-patches-custom/commit/b4e8619))
* feat(Runna): theme the Morphe settings screen with the runtime palette ([5748f96](https://github.com/madushas/morphe-patches-custom/commit/5748f96))
* feat(Runna): hijack the Refer a friend card for the Morphe settings entry ([861bea9](https://github.com/madushas/morphe-patches-custom/commit/861bea9))
* feat(Runna): runtime theme colours in Morphe settings ([82d6065](https://github.com/madushas/morphe-patches-custom/commit/82d6065))
* feat(Runna): themed Morphe settings in Runna's own palette ([fb276f8](https://github.com/madushas/morphe-patches-custom/commit/fb276f8))
* fix(Runna): KDoc comment drifted into the smali template — invalid directive ([318f96f](https://github.com/madushas/morphe-patches-custom/commit/318f96f))
* fix(Runna): subscription rewrite gates on subscriptionStatus (profile payloads lack the V2 field) ([bf4e786](https://github.com/madushas/morphe-patches-custom/commit/bf4e786))
* fix(Runna): restore dumpTexts helper dropped in the reconcile edit ([9923279](https://github.com/madushas/morphe-patches-custom/commit/9923279))
* fix(Runna): self-healing profile entry — re-wire the button when RN's bridgeless runtime replaces the content view ([6db3915](https://github.com/madushas/morphe-patches-custom/commit/6db3915))
* fix(Runna): marker walk depth 256 + skip invisible subtrees — RN nests >100 native levels ([8294b4d](https://github.com/madushas/morphe-patches-custom/commit/8294b4d))
* fix(Runna): 800 overflows const/4 — use const/16 in the debug dump blocks ([dbabd79](https://github.com/madushas/morphe-patches-custom/commit/dbabd79))
* debug(Runna): instrument the profile entry (attach/marker/visibility logs) ([eaac1e6](https://github.com/madushas/morphe-patches-custom/commit/eaac1e6))
* fix(Runna): entry button next to EDIT PROFILE, anchored on the stable text marker ([dfb1514](https://github.com/madushas/morphe-patches-custom/commit/dfb1514))
* fix(Runna): detect the profile screen by its testID (account-overview-screen) and pin the entry to its top ([9c2b791](https://github.com/madushas/morphe-patches-custom/commit/9c2b791))
* fix(Runna): profile-entry anchors per the real page order; capture subscription payloads in the alpha debug build ([98d46ed](https://github.com/madushas/morphe-patches-custom/commit/98d46ed))
* fix(Runna): anchor the profile entry to the real MY STUFF boundary ([7164793](https://github.com/madushas/morphe-patches-custom/commit/7164793))
* fix(Runna): profile-entry marker scan depth — RN hierarchies nest deeper than 24 ([ca4c758](https://github.com/madushas/morphe-patches-custom/commit/ca4c758))
* feat(Runna): drop the launcher alias — the profile-page row is the entry ([bb2a2ec](https://github.com/madushas/morphe-patches-custom/commit/bb2a2ec))
* fix(Runna): restore the promiseRegister helper ([0adb22f](https://github.com/madushas/morphe-patches-custom/commit/0adb22f))
* fix(Runna): wrapper delegate tail must move-result before returning ([1c9f10d](https://github.com/madushas/morphe-patches-custom/commit/1c9f10d))
* chore(Runna): temporary gate-text debug output ([0bb4290](https://github.com/madushas/morphe-patches-custom/commit/0bb4290))
* fix(Runna): missing Gravity import in the profile entry ([0e8f868](https://github.com/madushas/morphe-patches-custom/commit/0e8f868))
* fix(Runna): restore Constants import in the Expo OTA switch ([b6f24a7](https://github.com/madushas/morphe-patches-custom/commit/b6f24a7))
* feat(Runna): expanded switch set, profile-page entry, upsell banner neutralisation ([6e7bc7b](https://github.com/madushas/morphe-patches-custom/commit/6e7bc7b))
* feat(Runna): native Morphe settings surface and Hermes tracker rewrite ([bdf3ecb](https://github.com/madushas/morphe-patches-custom/commit/bdf3ecb))
* docs(Runna): record settings-architecture verification and emulator tracker gap ([23c622d](https://github.com/madushas/morphe-patches-custom/commit/23c622d))
* fix(Runna - Morphe settings): stamp status before the clinit return ([22fa71c](https://github.com/madushas/morphe-patches-custom/commit/22fa71c))
* fix(Runna - Privacy): count wide-parameter register slots in the gate wrapper ([61e5c58](https://github.com/madushas/morphe-patches-custom/commit/61e5c58))
* fix(Runna - Privacy): wrap bridge methods instead of injecting into their frames ([1c8b244](https://github.com/madushas/morphe-patches-custom/commit/1c8b244))
* fix(Runna - Morphe settings): canonical setting lookup and promise registers ([193e839](https://github.com/madushas/morphe-patches-custom/commit/193e839))
* docs(Runna): record 9.0.0 anchor verification and premium hook fix ([abcdd71](https://github.com/madushas/morphe-patches-custom/commit/abcdd71))
* chore(Runna): add alpha debug logging patch (not for release) ([4b9e656](https://github.com/madushas/morphe-patches-custom/commit/4b9e656))
* feat(Runna): fix Firebase after re-signing (Installations 403) ([8b9d565](https://github.com/madushas/morphe-patches-custom/commit/8b9d565))
* fix(Runna - Unlock Premium): only rewrite plan-shaped responses ([b45594e](https://github.com/madushas/morphe-patches-custom/commit/b45594e))
* bump(Runna): support verified version 9.0.0 ([8d61e56](https://github.com/madushas/morphe-patches-custom/commit/8d61e56))
* docs(architecture): record patcher 2.9 upgrade ([94962c2](https://github.com/madushas/morphe-patches-custom/commit/94962c2))
* merge: Morphe patcher 2.9 toolchain ([e4ef2dd](https://github.com/madushas/morphe-patches-custom/commit/e4ef2dd))
* chore(build): upgrade to Morphe patcher 2.9 ([ada7c48](https://github.com/madushas/morphe-patches-custom/commit/ada7c48))
* fix(build): keep verifier out of shipped patch jar ([e8679dd](https://github.com/madushas/morphe-patches-custom/commit/e8679dd))
* fix(gms): canonical MicroG package metadata key ([1d766ed](https://github.com/madushas/morphe-patches-custom/commit/1d766ed))
* feat(shared): add typed runtime settings model ([de83ae2](https://github.com/madushas/morphe-patches-custom/commit/de83ae2))
* feat(build): independently verify final MPP artifacts ([dbce6fb](https://github.com/madushas/morphe-patches-custom/commit/dbce6fb))
* feat(shared): add control-flow safe register liveness ([6c996fc](https://github.com/madushas/morphe-patches-custom/commit/6c996fc))
* docs(architecture): plan Hush and Morphe inspired safety upgrade ([1e3a63d](https://github.com/madushas/morphe-patches-custom/commit/1e3a63d))
* docs(welovedeals): separate referral withdrawal from redeem unlock ([bdb99a5](https://github.com/madushas/morphe-patches-custom/commit/bdb99a5))
* docs(mydialog): audit engagement channels and promo surfaces ([b7db8fc](https://github.com/madushas/morphe-patches-custom/commit/b7db8fc))
* docs(materialcapsule): verify Pro scope and separate integrity service ([4049a88](https://github.com/madushas/morphe-patches-custom/commit/4049a88))
* docs(shima): flag Fitbit fixture masquerading as Shima ([6e57b50](https://github.com/madushas/morphe-patches-custom/commit/6e57b50))
* docs(hutch): audit ad reroutes and uncovered loyalty popup ([8ff2713](https://github.com/madushas/morphe-patches-custom/commit/8ff2713))
* docs(jooble): correct ad surface and find Firebase performance gap ([6f48774](https://github.com/madushas/morphe-patches-custom/commit/6f48774))
* docs(glassdoor): audit remaining telemetry and blank UI blocker ([29b4c67](https://github.com/madushas/morphe-patches-custom/commit/29b4c67))
* docs(pluralsight): find safe Mux disable and Firebase gaps ([e0bcd42](https://github.com/madushas/morphe-patches-custom/commit/e0bcd42))
* docs(skillshare): audit telemetry gaps and playback error handling ([d57d364](https://github.com/madushas/morphe-patches-custom/commit/d57d364))
* docs(nike): audit remaining telemetry and premium workout paths ([85493e1](https://github.com/madushas/morphe-patches-custom/commit/85493e1))
* docs(runna): identify remaining tracker and paywall patch candidates ([1a111d6](https://github.com/madushas/morphe-patches-custom/commit/1a111d6))
* docs(strava): audit 490.15 for additional patch candidates ([5134879](https://github.com/madushas/morphe-patches-custom/commit/5134879))
* fix(mydialog): full security chain — probe neuters (MainActivity + a/lY0), RP0 dialog, integrity error resolve ([71faf1c](https://github.com/madushas/morphe-patches-custom/commit/71faf1c))
* fix(runna): keep Intercom — it backs the Support tab ([2c5e20c](https://github.com/madushas/morphe-patches-custom/commit/2c5e20c))
* fix(runna): keep Facebook SDK init — FBAccessToken read killed React after login ([4041e1e](https://github.com/madushas/morphe-patches-custom/commit/4041e1e))
* fix(mydialog): 18.7.0 boot chain — NSC base-config ordering, exact-match flags callback, extractNativeLibs workaround ([b1f6717](https://github.com/madushas/morphe-patches-custom/commit/b1f6717))
* feat(strava): extract native libraries on request (x86_64 emulator support) ([002c82a](https://github.com/madushas/morphe-patches-custom/commit/002c82a))
* feat(runna): extract native libraries on request (x86_64 emulator support) ([0a983b2](https://github.com/madushas/morphe-patches-custom/commit/0a983b2))
* feat(mydialog): support 18.7.0 rebuilt native layout — per-feature fingerprints, version gate, community-standard structure ([a9a05a5](https://github.com/madushas/morphe-patches-custom/commit/a9a05a5))
* feat(strava): block Snowplow tracking (De-Vanced 'Block Snowplow tracking' analog) ([896fe66](https://github.com/madushas/morphe-patches-custom/commit/896fe66))
* feat(runna): finish the tracker story and add the dev-tools strip + custom name ([d19d622](https://github.com/madushas/morphe-patches-custom/commit/d19d622))
* docs: v0.7.4 devlog (p1_updates audit, MyDialog 18.7.0 verdict); runna category ([eb0677f](https://github.com/madushas/morphe-patches-custom/commit/eb0677f))
* nikerunclub: fix dark-theme launch loop — keep themeName as OneNikeLightTheme ([edf2b39](https://github.com/madushas/morphe-patches-custom/commit/edf2b39))
* chore(docs): scrub local paths, device serials and IPs from public docs; prune stale eval/plan artifacts and unused images ([7517ec2](https://github.com/madushas/morphe-patches-custom/commit/7517ec2))
* feat(runna): extend tracker removal — Sentry bridge off, analytics components disabled ([0e5928b](https://github.com/madushas/morphe-patches-custom/commit/0e5928b))
* feat(nike): ship the app-wide dark theme patch (left uncommitted after v0.7.2) ([1d772bc](https://github.com/madushas/morphe-patches-custom/commit/1d772bc))
* feat(runna): add Runna 8.63.0 package — premium unlock, Expo OTA off, startup trackers off ([6655f2e](https://github.com/madushas/morphe-patches-custom/commit/6655f2e))
* fix(pdbrelease): SIGPIPE false-negative in the dex check (capture listing before grepping) ([e80da28](https://github.com/madushas/morphe-patches-custom/commit/e80da28))
* docs: v0.7.2 shipped; GitHub auth recovery note ([fe231b1](https://github.com/madushas/morphe-patches-custom/commit/fe231b1))
* feat(bundle): drop adidas Running, Fitbit and TextNow (verdicts in docs/DEVLOG) — 78 patches, v0.7.2 ([e3b6495](https://github.com/madushas/morphe-patches-custom/commit/e3b6495))
* drop adidas, fitbark, textnow, googleapp targets; add universal patches, hutch ads, GmsCore extension, pairip tooling ([515bdb1](https://github.com/madushas/morphe-patches-custom/commit/515bdb1))
* welovedeals: release tidy - drop probe and diagnostic patches from the bundle ([52da9c9](https://github.com/madushas/morphe-patches-custom/commit/52da9c9))
* welovedeals: phone A/B verification + Frida/Dart probe lesson ([5190205](https://github.com/madushas/morphe-patches-custom/commit/5190205))
* welovedeals: document the Dart unchecked-entry Frida hook limitation (device-proven) ([744623c](https://github.com/madushas/morphe-patches-custom/commit/744623c))
* welovedeals: document the complete gate decode + device A/B evidence ([d9e116f](https://github.com/madushas/morphe-patches-custom/commit/d9e116f))
* welovedeals: probe script - log via android.util.Log for detached runs ([8921b68](https://github.com/madushas/morphe-patches-custom/commit/8921b68))
* welovedeals: NOP the redeem paywall gate branch (third patch site) ([82deed6](https://github.com/madushas/morphe-patches-custom/commit/82deed6))
* welovedeals: inline class-id names into probe script output (191 classes) ([b5d1d69](https://github.com/madushas/morphe-patches-custom/commit/b5d1d69))
* welovedeals: document the experimental probe patch + decoded redeem gate (phase 1) ([906b63d](https://github.com/madushas/morphe-patches-custom/commit/906b63d))
* welovedeals: final probe script - full redeem-gate decode chain ([7e1326d](https://github.com/madushas/morphe-patches-custom/commit/7e1326d))
* welovedeals: EXPERIMENTAL Frida probe patch (phase 1 - deep runtime probing) ([dcf3602](https://github.com/madushas/morphe-patches-custom/commit/dcf3602))
* welovedeals: document redeem-gate anatomy (redemption state machine vs subscription flag) ([6c56751](https://github.com/madushas/morphe-patches-custom/commit/6c56751))
* welovedeals: unlock premium by forcing has_active_subscription (Dart AOT patch) ([c3ee041](https://github.com/madushas/morphe-patches-custom/commit/c3ee041))
* welovedeals: device-verified working; map Dart-AOT premium gate; drop OferHub ([7064673](https://github.com/madushas/morphe-patches-custom/commit/7064673))
* adidas: drop 14.12.1 (full-VM check binds signature+running dexes; device-proven unpatchable) ([30d7ae2](https://github.com/madushas/morphe-patches-custom/commit/30d7ae2))
* refactor(adidas): re-form the 14.12.x PairIP pass after studying community patches ([dda1488](https://github.com/madushas/morphe-patches-custom/commit/dda1488))
* fix(adidas): re-anchor Disable trackers for 14.12.1 via the analytics SDK sinks ([ecacf67](https://github.com/madushas/morphe-patches-custom/commit/ecacf67))
* docs(strava): clarify telemetry and target scope ([a436f78](https://github.com/madushas/morphe-patches-custom/commit/a436f78))
* fix(strava): keep race banner delegate registers valid ([3b70f08](https://github.com/madushas/morphe-patches-custom/commit/3b70f08))
* fix(strava): make target resolution fail closed ([38eae2f](https://github.com/madushas/morphe-patches-custom/commit/38eae2f))
* feat(strava): add 490.15 compatibility ([a0ee33e](https://github.com/madushas/morphe-patches-custom/commit/a0ee33e))
* feat(strava): retarget upsell fingerprints ([efac9e2](https://github.com/madushas/morphe-patches-custom/commit/efac9e2))
* feat(strava): resolve version-drifted targets ([4c3a0b8](https://github.com/madushas/morphe-patches-custom/commit/4c3a0b8))
* feat(strava): broaden upsell module suppression ([79d8d7f](https://github.com/madushas/morphe-patches-custom/commit/79d8d7f))
* feat(adidas): support 14.12.1 PairIP full VM by keeping the VM alive ([4eef43a](https://github.com/madushas/morphe-patches-custom/commit/4eef43a))
* feat(welovedeals): ads pass strips the vestigial CHECK_LICENSE permission ([d74a5e8](https://github.com/madushas/morphe-patches-custom/commit/d74a5e8))
* feat(skillshare): drop Crashlytics user-identity custom keys ([969274b](https://github.com/madushas/morphe-patches-custom/commit/969274b))
* fix(fitbit): enable the GmsCore sign-in fix by default ([97e2278](https://github.com/madushas/morphe-patches-custom/commit/97e2278))
* feat(fitbit): add the rotated-key cert seed and GmsCore Google sign-in fix ([3baf4c2](https://github.com/madushas/morphe-patches-custom/commit/3baf4c2))
* docs: per-app docs for pluralsight, oferhub and welovedeals ([76270af](https://github.com/madushas/morphe-patches-custom/commit/76270af))
* feat(pluralsight): bypass PairIP and remove the reachable telemetry ([eeb2565](https://github.com/madushas/morphe-patches-custom/commit/eeb2565))
* feat(welovedeals): bypass PairIP launch gate incl. the custom-trial re-arm ([7b2b126](https://github.com/madushas/morphe-patches-custom/commit/7b2b126))
* feat(oferhub): bypass the PairIP launch gate ([53c669d](https://github.com/madushas/morphe-patches-custom/commit/53c669d))
* feat(skillshare): add off-by-default Blueshift patch and per-app docs ([450e115](https://github.com/madushas/morphe-patches-custom/commit/450e115))
* feat(skillshare): defensive ad permission strip ([27c6eb2](https://github.com/madushas/morphe-patches-custom/commit/27c6eb2))
* feat(skillshare): disable Sentry, Singular and the app-owned event sink ([a652b54](https://github.com/madushas/morphe-patches-custom/commit/a652b54))
* feat(skillshare): add client-side premium unlock patch ([338d404](https://github.com/madushas/morphe-patches-custom/commit/338d404))
* fix(nike): bypass libnike-obfuscator signing-cert gate so OIDC login works ([92d3a40](https://github.com/madushas/morphe-patches-custom/commit/92d3a40))
* fix(strava): close the upsell leak with a shape predicate and chokepoints ([1468ef7](https://github.com/madushas/morphe-patches-custom/commit/1468ef7))
* security: remove hardcoded account email/name from tools/pdblogin ([be5317e](https://github.com/madushas/morphe-patches-custom/commit/be5317e))
* fix(pdb): soul history newest-first + honest Chat/Profile pill (channel pre-check off-thread); PdbTools.DB_EXECUTOR public ([7c54d92](https://github.com/madushas/morphe-patches-custom/commit/7c54d92))
* fix(pdb): demote Chat-button-on-profiles to expert (bad anchor on 2.135.1 — Ldra; is a different menu; blank+ANR) — v0.5.7 stable set verified: chat→profile renders ([4d3c4b2](https://github.com/madushas/morphe-patches-custom/commit/4d3c4b2))
* chore(repo): keep local app packages untracked (*.apkm/*.xapk/*.apks/*.aab, .kotlin/) ([aa7ab16](https://github.com/madushas/morphe-patches-custom/commit/aa7ab16))
* chore(build): pin patcher 2.0.1 + smali ac700e1942, record Manager 2.2.0 floor ([4cd66e1](https://github.com/madushas/morphe-patches-custom/commit/4cd66e1))
* docs: DEVLOG — cross-app screenshot contamination was co-agent interference, not an app bug ([9aa60dd](https://github.com/madushas/morphe-patches-custom/commit/9aa60dd))
* fix(pdb): async openChat + cached-user guard (blank-profile ANR), MmkvRelocate patch, DEVLOG bisection lessons ([a5a5e60](https://github.com/madushas/morphe-patches-custom/commit/a5a5e60))
* fix(manager): add CHANGELOG.md — the Manager 404s it into an empty list, which suppresses the per-app update badge; pdbrelease now maintains it ([16ffa6c](https://github.com/madushas/morphe-patches-custom/commit/16ffa6c))
* mydialog: spoof stock signing cert hash in setAppToken (server integrity gate) ([f198694](https://github.com/madushas/morphe-patches-custom/commit/f198694))
* v0.5.1: Fix SIM identifier access (getSimOperator, default-on), strip platform pin-set + trust user CAs, generic bundle name ([381a10d](https://github.com/madushas/morphe-patches-custom/commit/381a10d))
* docs: DEVLOG for v0.5.0 (v2 format, multi-app, rename, release verification); tools/mydbuild ([b9a63e8](https://github.com/madushas/morphe-patches-custom/commit/b9a63e8))
* fix repo URLs after rename to morphe-patches-custom ([37f3b21](https://github.com/madushas/morphe-patches-custom/commit/37f3b21))
* v0.5.0: multi-app bundle (Pdb + MyDialog), Morphe v2 format (patcher 2.0.0, Gradle 9.8.1), repo renamed morphe-patches ([b2e2572](https://github.com/madushas/morphe-patches-custom/commit/b2e2572))
* release hardening: dex check after last gradle task; env-only GITHUB_TOKEN; DEVLOG for the 0.4.1/0.4.2 dex-less release saga ([eec0b7b](https://github.com/madushas/morphe-patches-custom/commit/eec0b7b))
* docs: DEVLOG entry for the 0-patches dex root cause (v0.4.1) ([20ad2c2](https://github.com/madushas/morphe-patches-custom/commit/20ad2c2))
* tools: add pdbrelease to keep version metadata and the release in sync ([f1065f8](https://github.com/madushas/morphe-patches-custom/commit/f1065f8))
* fix release metadata: Manager only shows released versions ([dfce18c](https://github.com/madushas/morphe-patches-custom/commit/dfce18c))
* v0.4.0: power button on every screen ([f907547](https://github.com/madushas/morphe-patches-custom/commit/f907547))
* v0.3.9: in-screen power button, Extras redesign, first client-side limit patch ([9ecfaeb](https://github.com/madushas/morphe-patches-custom/commit/9ecfaeb))
* v0.3.6: DB/MMKV tools, signed-in evaluation, release hardening ([83cefa0](https://github.com/madushas/morphe-patches-custom/commit/83cefa0))
* Fix metadata: bump project version to 0.2.0 so the bundle asset matches the download URL ([c9ba312](https://github.com/madushas/morphe-patches-custom/commit/c9ba312))
* Release v0.2.0 — comprehensive power-user extras\n\nNew features: user inspector, profile-ID navigation, DirectChatByID, hidden screen launcher,\nMBTI icon switcher, database tools, streaks, drafts, crash-fix, icon fix,\nand rewritten ExtrasActivity with native widgets + 16 power tools. ([d841c60](https://github.com/madushas/morphe-patches-custom/commit/d841c60))
* Fix startup crash: keep Crashlytics registered, disable collection instead ([3635489](https://github.com/madushas/morphe-patches-custom/commit/3635489))
* Pdb Extras entry on Settings top, full extras screen, tracker removal ([dba8500](https://github.com/madushas/morphe-patches-custom/commit/dba8500))
* Make premium + ad removal patch-time always-on; menu keeps only toggleable rows ([1bd25e5](https://github.com/madushas/morphe-patches-custom/commit/1bd25e5))
* Build Android-dexed bundle: add PatchListGenerator, regenerate patches-list.json ([a5c5348](https://github.com/madushas/morphe-patches-custom/commit/a5c5348))
* Fix patches-list.json format for Morphe manager (match tele_web_patch schema) ([699cf79](https://github.com/madushas/morphe-patches-custom/commit/699cf79))
* Add bundle metadata for Morphe manager: patches-bundle.json + patches-list.json ([e4d8f6f](https://github.com/madushas/morphe-patches-custom/commit/e4d8f6f))
* Patch: new power-features batch (MMKV + DB + preference writer + MMKV controls) ([85de5f8](https://github.com/madushas/morphe-patches-custom/commit/85de5f8))
* Pdb patches: standalone repo ([88e8f06](https://github.com/madushas/morphe-patches-custom/commit/88e8f06))

## [0.7.4](https://github.com/madushas/morphe-patches-custom/compare/v0.7.3...v0.7.4) (2026-11-30)

### 🧹 Changes

* nikerunclub: fix dark-theme launch loop — keep themeName as OneNikeLightTheme ([edf2b39](https://github.com/madushas/morphe-patches-custom/commit/edf2b39))
* chore(docs): scrub local paths, device serials and IPs from public docs; prune stale eval/plan artifacts and unused images ([7517ec2](https://github.com/madushas/morphe-patches-custom/commit/7517ec2))
* feat(runna): extend tracker removal — Sentry bridge off, analytics components disabled ([0e5928b](https://github.com/madushas/morphe-patches-custom/commit/0e5928b))

## [0.7.3](https://github.com/madushas/morphe-patches-custom/compare/v0.7.2...v0.7.3) (2026-11-30)

### 🧹 Changes

* feat(nike): ship the app-wide dark theme patch (left uncommitted after v0.7.2) ([1d772bc](https://github.com/madushas/morphe-patches-custom/commit/1d772bc))
* feat(runna): add Runna 8.63.0 package — premium unlock, Expo OTA off, startup trackers off ([6655f2e](https://github.com/madushas/morphe-patches-custom/commit/6655f2e))
* fix(pdbrelease): SIGPIPE false-negative in the dex check (capture listing before grepping) ([e80da28](https://github.com/madushas/morphe-patches-custom/commit/e80da28))
* docs: v0.7.2 shipped; GitHub auth recovery note ([fe231b1](https://github.com/madushas/morphe-patches-custom/commit/fe231b1))

## [0.7.2](https://github.com/madushas/morphe-patches-custom/compare/v0.7.0...v0.7.2) (2026-11-28)

### 🧹 Changes

* feat(bundle): drop adidas Running, Fitbit and TextNow (verdicts in docs/DEVLOG) — 78 patches, v0.7.2 ([e3b6495](https://github.com/madushas/morphe-patches-custom/commit/e3b6495))
* drop adidas, fitbark, textnow, googleapp targets; add universal patches, hutch ads, GmsCore extension, pairip tooling ([515bdb1](https://github.com/madushas/morphe-patches-custom/commit/515bdb1))
* welovedeals: release tidy - drop probe and diagnostic patches from the bundle ([52da9c9](https://github.com/madushas/morphe-patches-custom/commit/52da9c9))
* welovedeals: phone A/B verification + Frida/Dart probe lesson ([5190205](https://github.com/madushas/morphe-patches-custom/commit/5190205))
* welovedeals: document the Dart unchecked-entry Frida hook limitation (device-proven) ([744623c](https://github.com/madushas/morphe-patches-custom/commit/744623c))
* welovedeals: document the complete gate decode + device A/B evidence ([d9e116f](https://github.com/madushas/morphe-patches-custom/commit/d9e116f))
* welovedeals: probe script - log via android.util.Log for detached runs ([8921b68](https://github.com/madushas/morphe-patches-custom/commit/8921b68))
* welovedeals: NOP the redeem paywall gate branch (third patch site) ([82deed6](https://github.com/madushas/morphe-patches-custom/commit/82deed6))
* welovedeals: inline class-id names into probe script output (191 classes) ([b5d1d69](https://github.com/madushas/morphe-patches-custom/commit/b5d1d69))
* welovedeals: document the experimental probe patch + decoded redeem gate (phase 1) ([906b63d](https://github.com/madushas/morphe-patches-custom/commit/906b63d))
* welovedeals: final probe script - full redeem-gate decode chain ([7e1326d](https://github.com/madushas/morphe-patches-custom/commit/7e1326d))
* welovedeals: EXPERIMENTAL Frida probe patch (phase 1 - deep runtime probing) ([dcf3602](https://github.com/madushas/morphe-patches-custom/commit/dcf3602))
* welovedeals: document redeem-gate anatomy (redemption state machine vs subscription flag) ([6c56751](https://github.com/madushas/morphe-patches-custom/commit/6c56751))
* welovedeals: unlock premium by forcing has_active_subscription (Dart AOT patch) ([c3ee041](https://github.com/madushas/morphe-patches-custom/commit/c3ee041))
* welovedeals: device-verified working; map Dart-AOT premium gate; drop OferHub ([7064673](https://github.com/madushas/morphe-patches-custom/commit/7064673))
* adidas: drop 14.12.1 (full-VM check binds signature+running dexes; device-proven unpatchable) ([30d7ae2](https://github.com/madushas/morphe-patches-custom/commit/30d7ae2))
* refactor(adidas): re-form the 14.12.x PairIP pass after studying community patches ([dda1488](https://github.com/madushas/morphe-patches-custom/commit/dda1488))
* fix(adidas): re-anchor Disable trackers for 14.12.1 via the analytics SDK sinks ([ecacf67](https://github.com/madushas/morphe-patches-custom/commit/ecacf67))
* docs(strava): clarify telemetry and target scope ([a436f78](https://github.com/madushas/morphe-patches-custom/commit/a436f78))
* fix(strava): keep race banner delegate registers valid ([3b70f08](https://github.com/madushas/morphe-patches-custom/commit/3b70f08))
* fix(strava): make target resolution fail closed ([38eae2f](https://github.com/madushas/morphe-patches-custom/commit/38eae2f))
* feat(strava): add 490.15 compatibility ([a0ee33e](https://github.com/madushas/morphe-patches-custom/commit/a0ee33e))
* feat(strava): retarget upsell fingerprints ([efac9e2](https://github.com/madushas/morphe-patches-custom/commit/efac9e2))
* feat(strava): resolve version-drifted targets ([4c3a0b8](https://github.com/madushas/morphe-patches-custom/commit/4c3a0b8))
* feat(strava): broaden upsell module suppression ([79d8d7f](https://github.com/madushas/morphe-patches-custom/commit/79d8d7f))
* feat(adidas): support 14.12.1 PairIP full VM by keeping the VM alive ([4eef43a](https://github.com/madushas/morphe-patches-custom/commit/4eef43a))
* feat(welovedeals): ads pass strips the vestigial CHECK_LICENSE permission ([d74a5e8](https://github.com/madushas/morphe-patches-custom/commit/d74a5e8))
* feat(skillshare): drop Crashlytics user-identity custom keys ([969274b](https://github.com/madushas/morphe-patches-custom/commit/969274b))
* fix(fitbit): enable the GmsCore sign-in fix by default ([97e2278](https://github.com/madushas/morphe-patches-custom/commit/97e2278))
* feat(fitbit): add the rotated-key cert seed and GmsCore Google sign-in fix ([3baf4c2](https://github.com/madushas/morphe-patches-custom/commit/3baf4c2))
* docs: per-app docs for pluralsight, oferhub and welovedeals ([76270af](https://github.com/madushas/morphe-patches-custom/commit/76270af))
* feat(pluralsight): bypass PairIP and remove the reachable telemetry ([eeb2565](https://github.com/madushas/morphe-patches-custom/commit/eeb2565))
* feat(welovedeals): bypass PairIP launch gate incl. the custom-trial re-arm ([7b2b126](https://github.com/madushas/morphe-patches-custom/commit/7b2b126))
* feat(oferhub): bypass the PairIP launch gate ([53c669d](https://github.com/madushas/morphe-patches-custom/commit/53c669d))
* feat(skillshare): add off-by-default Blueshift patch and per-app docs ([450e115](https://github.com/madushas/morphe-patches-custom/commit/450e115))
* feat(skillshare): defensive ad permission strip ([27c6eb2](https://github.com/madushas/morphe-patches-custom/commit/27c6eb2))
* feat(skillshare): disable Sentry, Singular and the app-owned event sink ([a652b54](https://github.com/madushas/morphe-patches-custom/commit/a652b54))
* feat(skillshare): add client-side premium unlock patch ([338d404](https://github.com/madushas/morphe-patches-custom/commit/338d404))
* fix(nike): bypass libnike-obfuscator signing-cert gate so OIDC login works ([92d3a40](https://github.com/madushas/morphe-patches-custom/commit/92d3a40))

## [0.7.1](https://github.com/madushas/morphe-patches-custom/compare/v0.7.0...v0.7.1) (2026-11-14)

* Bundle maintenance release.

## [0.7.0](https://github.com/madushas/morphe-patches-custom/compare/v0.6.0...v0.7.0) (2026-11-13)

* Bundle maintenance release.

## [0.6.0](https://github.com/madushas/morphe-patches-custom/compare/v0.5.9...v0.6.0) (2026-11-12)

### ✨ New Features

* five new app patch sets, fail-closed guards, category metadata, tooling ([dbcbf86](https://github.com/madushas/morphe-patches-custom/commit/dbcbf86))

### 🧹 Changes

* fix(strava): close the upsell leak with a shape predicate and chokepoints ([1468ef7](https://github.com/madushas/morphe-patches-custom/commit/1468ef7))
* security: remove hardcoded account email/name from tools/pdblogin ([be5317e](https://github.com/madushas/morphe-patches-custom/commit/be5317e))

## [0.5.9](https://github.com/madushas/morphe-patches-custom/compare/v0.5.8...v0.5.9) (2026-11-12)

### ✨ New Features

* five new app patch sets, fail-closed guards, category metadata, tooling ([dbcbf86](https://github.com/madushas/morphe-patches-custom/commit/dbcbf86))
* add patch support for Hutch, Material Capsule, Nike Run Club, Fitbit/Health, adidas Running and TextNow ([e717b96](https://github.com/madushas/morphe-patches-custom/commit/e717b96))

### 🧹 Changes

* fix(strava): close the upsell leak with a shape predicate and chokepoints ([1468ef7](https://github.com/madushas/morphe-patches-custom/commit/1468ef7))
* security: remove hardcoded account email/name from tools/pdblogin ([be5317e](https://github.com/madushas/morphe-patches-custom/commit/be5317e))

## [0.5.8](https://github.com/madushas/morphe-patches-custom/compare/v0.5.7...v0.5.8) (2026-11-02)

### 🧹 Changes

* fix(pdb): soul history newest-first + honest Chat/Profile pill (channel pre-check off-thread); PdbTools.DB_EXECUTOR public ([7c54d92](https://github.com/madushas/morphe-patches-custom/commit/7c54d92))

## [0.5.7](https://github.com/madushas/morphe-patches-custom/compare/v0.5.6...v0.5.7) (2026-11-01)

### 🧹 Changes

* fix(pdb): demote Chat-button-on-profiles to expert (bad anchor on 2.135.1 — Ldra; is a different menu; blank+ANR) — v0.5.7 stable set verified: chat→profile renders ([4d3c4b2](https://github.com/madushas/morphe-patches-custom/commit/4d3c4b2))
* chore(repo): keep local app packages untracked (*.apkm/*.xapk/*.apks/*.aab, .kotlin/) ([aa7ab16](https://github.com/madushas/morphe-patches-custom/commit/aa7ab16))
* chore(build): pin patcher 2.0.1 + smali ac700e1942, record Manager 2.2.0 floor ([4cd66e1](https://github.com/madushas/morphe-patches-custom/commit/4cd66e1))
* docs: DEVLOG — cross-app screenshot contamination was co-agent interference, not an app bug ([9aa60dd](https://github.com/madushas/morphe-patches-custom/commit/9aa60dd))
* fix(pdb): async openChat + cached-user guard (blank-profile ANR), MmkvRelocate patch, DEVLOG bisection lessons ([a5a5e60](https://github.com/madushas/morphe-patches-custom/commit/a5a5e60))
* fix(manager): add CHANGELOG.md — the Manager 404s it into an empty list, which suppresses the per-app update badge; pdbrelease now maintains it ([16ffa6c](https://github.com/madushas/morphe-patches-custom/commit/16ffa6c))

## [0.5.6](https://github.com/madushas/morphe-patches-custom/compare/v0.5.5...v0.5.6) (2026-10-28)

### 🐛 Bug Fixes

* **Pdb - Soul history:** injected screens now follow the app's dark mode (the in-app appearance setting is read from MMKV; Extras + Soul history use a mode-aware palette)
* **Pdb - Soul history:** thought-bubble and other non-Soul users no longer pollute the local history (only the learned Soul card class is recorded; likes always)
* **Pdb - Soul history:** timestamps are real again (30-minute upsert dedupe instead of per-render records)
* **Pdb - Chat:** deep links carry the required host — `pdb://pdb.app/chat/{type}:{id}` and `/u/{id}` (host-less forms hit the router's blank fallback)

### ✨ New Features

* **Pdb:** native Soul history screen — every Soul profile you saw or liked, newest first, with per-entry Chat (opens your existing conversation; channels are server-created, so no channel = profile fallback)
* **Pdb:** "Chat" entry in the profile screen's ⋯ menu (the stock app has no chat CTA on profiles)
* **Pdb:** Extras power row opens the native history screen

## [0.5.5](https://github.com/madushas/morphe-patches-custom/compare/v0.5.4...v0.5.5) (2026-10-27)

### ✨ New Features

* **Pdb:** Soul history — a local record of every Soul profile you saw or liked (server keeps only a short window; likes beyond it are still recorded)
* **Pdb:** "Chat directly" power action for the last viewed profile

### 🐛 Bug Fixes

* **Pdb:** chat deep link colon format (router splits `type:id`), 30-minute upsert dedupe for seen entries, native-styled history cards
* **Pdb:** deep links need a host — `pdb://pdb.app/chat/{type}:{id}` and `/u/{id}` (verified live on device)

## [0.5.4](https://github.com/madushas/morphe-patches-custom/compare/v0.5.3...v0.5.4) (2026-10-26)

### ✨ New Features

* **MyDialog:** remove the AI assistant FAB entirely (server-driven `fabItems` resolves to nothing)
* **MyDialog:** the menu footer now shows the patch release id next to the device id

## [0.5.3](https://github.com/madushas/morphe-patches-custom/compare/v0.5.2...v0.5.3) (2026-10-25)

### ✨ New Features

* **MyDialog:** unlock hidden feature flags (`showO2A`, `showO2AShop`, `showO2ABuy`, `showUber`, `showDeleteAccount`) via a native response rewrite

## [0.5.2](https://github.com/madushas/morphe-patches-custom/compare/v0.5.1...v0.5.2) (2026-10-25)

### ✨ New Features

* **MyDialog:** kill residual beacon traffic (Facebook event queue + config fetch, CleverTap domain hijack)

## [0.5.1](https://github.com/madushas/morphe-patches-custom/compare/v0.5.0...v0.5.1) (2026-10-24)

### 🐛 Bug Fixes

* **MyDialog:** the server integrity gate passed — the spoofed signing-cert hash now returns `success:true` ("NO IMSI" fixed on re-signed builds)

### ✨ New Features

* **MyDialog:** "Spoof stock signing cert hash" patch (setAppToken resolves the stock constant)
