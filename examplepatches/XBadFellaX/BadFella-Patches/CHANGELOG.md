## 3.2.1 (2026-12-31)

### 🚀 Updated App Support

* **wanderlog,emby:** support Wanderlog 2.233 and verify Emby 3.5.88 0ef82aa

## 3.2.1-dev.1 (2026-12-30)

### 🚀 Updated App Support

- **Wanderlog:** support Wanderlog 2.233 (build 2026122308).
- **Emby:** verify the existing patches on Emby 3.5.88 (build 300005883).

## 3.2.0 (2026-12-31)

### 🐛 Bug Fixes

* **ticktick:** fall back to CredentialProviderFrameworkImpl when CredentialProviderFactory is obfuscated 032d350
* **ticktick:** route Sign in with Google through MicroG on Android 14 and newer 75347bc

### ✨ New Features

* **wisprflow:** add Voice input method patch af08653

## 3.2.0-dev.2 (2026-12-26)

### 🐛 Bug Fixes

- **TickTick:** resolve R8-obfuscated `CredentialProviderFrameworkImpl` when routing Sign in with Google through MicroG on Android 14 and newer.

## 3.2.0-dev.1 (2026-12-26)

### ✨ New Features

- **Wispr Flow:** add the **Voice input method** patch, registering Wispr Flow as a system voice-input engine and wiring `DictationController` and `RecognitionService` callbacks for keyboard mic dictation.

## 3.1.1-dev.1 (2026-12-26)

### 🐛 Bug Fixes

- **TickTick:** route Sign in with Google through MicroG instead of the system Google account picker on Android 14 and newer.

## 3.1.0 (2026-12-26)

### 🐛 Bug Fixes

* **tickbase:** preserve null-user guard in computeAchievements e78cb97
* **tickbase:** show Forever and hide trial/purchase UI on My Premium f3c5ffc

### ✨ New Features

* **tickbase:** add one billion XP to Unlock all achievements 211c6e9
* **tickbase:** add opt-in GmsCore support for push notifications 4778a45
* **tickbase:** add opt-in Unlock all achievements patch f5535f9
* **tickbase:** add Tickbase Premium and notification patches 95b694b
* **tickbase:** enable local Founder badges, crown, and gold icon 3f8e847
* **tickbase:** hide trial countdown and See Premium button on Account settings 26be55e

## 3.1.0-dev.8 (2026-12-26)

### ✨ New Features

- **Tickbase:** add the opt-in **Tickbase GmsCore support** patch, which delivers push notifications through MicroG.

## 3.1.0-dev.7 (2026-12-26)

### ✨ New Features

- **Tickbase:** the opt-in **Unlock all achievements** patch now also adds one billion XP, which reaches the top level (99).

## 3.1.0-dev.6 (2026-12-26)

### ✨ New Features

- **Tickbase:** add the opt-in **Unlock all achievements** patch.

## 3.1.0-dev.5 (2026-12-26)

### 🐛 Bug Fixes

- **Tickbase:** show **Forever** on the Settings **My Premium** row and **You have Tickbase Premium** without purchase buttons on the **Premium** screen.

## 3.1.0-dev.4 (2026-12-26)

### ✨ New Features

- **Tickbase:** show Tickbase Premium without the trial countdown or See Premium button on signed-in accounts.

## 3.1.0-dev.3 (2026-12-26)

### 🐛 Bug Fixes

- **Tickbase:** guard `premiumSince` in `computeAchievements` when signed out so Settings and Login do not crash.

## 3.1.0-dev.2 (2026-12-26)

### ✨ New Features

- **Tickbase:** enable local Founder crown, Founder badges, and Founder gold app icon.

## 3.1.0-dev.1 (2026-12-26)

### ✨ New Features

- **Tickbase:** support Tickbase 1.6.3 (build 69) with client-side Premium features/limits, PairIP bypass, Expo OTA guard, and Firebase/Play signature notification restoration.

## 3.0.0 (2026-12-25)

### ⚠ BREAKING CHANGES

* offer only the latest reviewed app versions

### 🐛 Bug Fixes

* **Brams Keyboard:** support keyboard 1.5.44 6a241a6
* **build:** compile pinned Morphe dependencies in CI 1150f63
* keep rolling 2-3 reviewed versions for fast-moving apps f6ed917
* **linkedin,wisprflow:** support LinkedIn 4.1.1287 and Wispr Flow 2.9.1 36fdabb
* **linkedin:** keep video tab icons readable and support Android 14+ GmsCore 52e32c1
* **linkedin:** support LinkedIn 4.1.1288 (build 219600) b3e6a02
* **ticktick:** preserve com.google account type for microG RE 699cd29
* **ticktick:** support TickTick 8.3.3.1 and prepare v3.0.0-dev.4 preview 09ef683
* **wanderlog:** support Wanderlog 2.232 2fc4491

### ✨ New Features

* **Brams Keyboard:** enable local Brams Pass One entitlement 98770b3
* **gmscore:** support Morphe MicroG 8.0 (app.morphe.android.gms) 5e3e39e
* offer only the latest reviewed app versions a6f758c
* **ticktick:** add GmsCore support for Google Calendar integration 7264a37

## 3.0.0-dev.9 (2026-12-25)

- **Brams Keyboard:** Enable local Brams Pass One alongside Brams Pass (Pro) and max Brams Points, verified on 1.5.49 (build 457) and 1.5.44 (build 445). Firebase wallet and sync remain server-controlled.

## 3.0.0-dev.8 (2026-12-25)

- **LinkedIn:** Support LinkedIn 4.1.1288 (build 219600), retaining reviewed support for 4.1.1284 (build 219200) and 4.1.1287 (build 219500).

## 3.0.0-dev.7 (2026-12-25)

- **Brams Keyboard:** Default **Brams Keyboard GmsCore support** to Morphe MicroG 8.0 (`app.morphe.android.gms`) with a `gmsCoreVendor` option to keep legacy `app.revanced.android.gms` support.
- **LinkedIn:** Default **GmsCore support** to Morphe MicroG 8.0 (`app.morphe.android.gms`) with a `gmsCoreVendor` option for legacy `app.revanced.android.gms`, and update the runtime MicroG check to read the configured package and guide legacy MicroG users to install Morphe MicroG without uninstalling first.
- **TickTick:** Default **GmsCore support** to Morphe MicroG 8.0 (`app.morphe.android.gms`) with a `gmsCoreVendor` option for legacy `app.revanced.android.gms`.

## 3.0.0-dev.6 (2026-12-23)

- **LinkedIn:** Keep unselected bottom bar icons and labels readable on the light glass capsule when viewing the Video tab, and route Android 14+ Credential Manager responses through microG RE in **GmsCore support**.

## 3.0.0-dev.5 (2026-12-20)

- **LinkedIn:** Restore reviewed support for 4.1.1282.1 (build 219001) and 4.1.1284 (build 219200) alongside 4.1.1287 (build 219500).
- **TickTick:** Restore reviewed support for 8.3.1.1 (build 8311) and 8.3.2.0 (build 8320) alongside 8.3.3.1 (build 8331).
- **Wanderlog:** Restore reviewed support for 2.229 (build 2026111701) and 2.230 (build 2026112404) alongside 2.232 (build 2026121100).
- **Wispr Flow:** Restore reviewed support for 2.9.0 alongside 2.9.1.

## 3.0.0-dev.4 (2026-12-20)

- **TickTick:** Support TickTick 8.3.3.1 (build 8331).

## 3.0.0-dev.3 (2026-12-18)

- **LinkedIn:** Support LinkedIn 4.1.1287 (build 219500), including the updated `NavigateToUrlActionViewData` constructor parameter in **Open links directly**.
- **Wispr Flow:** Support Wispr Flow 2.9.1 (build 190).

## 3.0.0-dev.2 (2026-12-18)

- **Wanderlog:** Support Wanderlog 2.232 (build 2026121100), including deduplicated HBC98 paywall/badge functions.

## 3.0.0-dev.1 (2026-12-17)

- **Ultimea:** Offer only the latest reviewed app version in Morphe Manager. Remove older version choices and experimental wildcard entries.
- **LinkedIn:** Offer only the latest reviewed app version in Morphe Manager. Remove older version choices and experimental wildcard entries.
- **TickTick:** Offer only the latest reviewed app version in Morphe Manager. Remove older version choices and experimental wildcard entries.
- **Wanderlog:** Offer only the latest reviewed app version in Morphe Manager. Remove older version choices and experimental wildcard entries.

## 2.1.0-dev.3 (2026-12-17)

- **Brams Keyboard:** Restore the Pro and points patch on version 1.5.44 (build 445), retaining support for 1.5.29 and 1.5.30. Firebase wallet and sync remain server-controlled.

## 2.1.0-dev.2 (2026-12-12)

- **TickTick:** Preserve the `"com.google"` `AccountManager` account type in **GmsCore support** so Google Calendar integration uses GmsCore `GoogleSignIn` instead of falling back to browser OAuth.

## 2.1.0-dev.1 (2026-12-12)

- **TickTick:** Add optional **GmsCore support** patch (`default = false`) to route Google sign-in, Google Calendar integration, and push notifications through microG RE instead of Google Play services. Requires microG RE installed.

## 2.0.0 (2026-12-12)

### ⚠ BREAKING CHANGES

* **boldvoice:** remove BoldVoice patches due to server-side subscription enforcement

### 🐛 Bug Fixes

* **boldvoice:** restore native upload option key 5abe35c
* **linkedin:** support current builds and improve privacy hooks 10bdf9d
* **wispr-flow:** improve dark mode contrast on timestamps and stats cards 6566dfd
* **wisprflow:** fix dark mode text, button, and container contrast daacaa3
* **wisprflow:** theme Settings and Account backgrounds and color literals in dark mode b710145

### ✨ New Features

* **boldvoice:** remove BoldVoice patches due to server-side subscription enforcement 9fe2fbc
* **wisprflow:** add Wispr Flow 2.9.0 patches with Pro status and dark mode 994e4c1

## 2.0.0-dev.5 (2026-12-11)

- **Wispr Flow:** Fix Dark mode contrast on Home transcript timestamps (`transcriptTimeStyle`), stats cards (`BetaGreen`, `StatsGreen`), and transcript overflow menu.

## 2.0.0-dev.4 (2026-12-11)

- **Wispr Flow:** Theme Settings and Account backgrounds (`0xfff5f5f5`) and remaining hardcoded light-surface/dark-text color literals in Dark mode.

## 2.0.0-dev.3 (2026-12-11)

- **Wispr Flow:** Fix Dark mode text, button, and container contrast across signed-in screens, cards, and typography.

## 2.0.0-dev.2 (2026-12-11)

- **Wispr Flow:** Add Wispr Flow 2.9.0 support (Play Store install source, Unlimited words, Unlock Pro status, and Dark mode; based on V4inwald/wispr-flow-patches).

## 2.0.0-dev.1 (2026-12-11)

- **BoldVoice:** Remove BoldVoice patches because lesson videos are now gated server-side.

## 1.8.1-dev.2 (2026-12-11)

- **BoldVoice:** Fix recording uploads in 5.4.0 (build 503), including Day 3 Speech Session, by restoring the native upload option key.

## 1.8.1-dev.1 (2026-12-11)

- **LinkedIn:** Support 4.1.1282.1 (build 219001) and 4.1.1284 beta (build 219200), including updated screenshot callbacks, post expansion and removal of the obsolete legacy feed path.
- **LinkedIn:** Block additional analytics, video telemetry, advertising ID and ad measurement paths with the existing Block tracking setting.
- **LinkedIn:** Expand short links independently of the direct-link setting, and allow builds without legacy spacer views.

## 1.8.0 (2026-12-07)

### 🐛 Bug Fixes

* **brams:** check p2 in instance GooglePlayServicesUtilLight availability method 19fa20f
* **brams:** disambiguate local points getter by (III)J call 865dfff
* **brams:** disambiguate wallet class by (Context, I)J balance methods 68c01bb
* **brams:** match const-wide/32 2147483647 via WideLiteralInstruction 2c0787c
* **brams:** match static (settings, I, I)I signature in unlockPointsBalance 4235461
* **brams:** mutate PairIP LicenseClient methods directly 7851f7e

### ✨ New Features

* **brams:** add Pro/points unlock and GmsCore support 27b7c32

## 1.8.0-dev.21 (2026-12-07)

- **Brams Keyboard:** Fix GmsCore Play services version check on the instance availability method so Google Sign-In works via microG RE.

## 1.8.0-dev.20 (2026-12-07)

- **Brams Keyboard:** Add local Brams Pass (Pro) and max Brams Points unlock, PairIP license neutralization, and GmsCore support for Google Sign-In and Firebase Auth (requires microG RE installed).

## 1.7.3 (2026-12-07)

### 🐛 Bug Fixes

* **linkedin:** support versions 4.1.1280 and 4.1.1281 af19b76

## 1.7.3-dev.1 (2026-12-05)

- **LinkedIn:** Support versions 4.1.1280 (build 218800) and 4.1.1281 beta (build 218900), and keep Anonymous profile viewing working when R8 inlines `ProfileTrackingFeatureImpl.sendCustomProfileViewEvent`.

## 1.7.2 (2026-12-05)

### 🐛 Bug Fixes

* **boldvoice:** bypass automatic paywalls and correct update receiver 08dfb8c
* **boldvoice:** support version 5.4.0 with restored startup callbacks 6268e5f
* **ticktick:** reject inputs missing native storage libraries 7a49b74
* **ticktick:** support 8.3.2.0 a2e7d27

## 1.7.2-dev.6 (2026-12-04)

- **BoldVoice:** Include 5.4.0 (build 503, ARM64) support, startup callback restoration, and automatic paywall bypasses alongside 5.1.3 (build 470).
- **TickTick:** Include 8.3.2.0 (build 8320) support and incomplete-input rejection.

## 1.7.2-dev.5 (2026-12-03)

- **TickTick:** Reject incomplete inputs missing the native MMKV storage library, with instructions to select the complete stock split bundle or full APK. An extracted base APK cannot produce a working installation.

## 1.7.2-dev.4 (2026-12-03)

- **TickTick:** Support 8.3.2.0 (build 8320) with all four patches. Retain 8.3.0.2 and 8.3.1.1 support.
- **YouCaster:** Verify Pro patch compatibility with 1.11.0 (build 11100, ARM64), preserving native libraries and unrelated code.

## 1.7.2-dev.3 (2026-12-03)

- **BoldVoice:** Disable automatic subscription paywall redirects and the onboarding paywall, and bypass the separate sound-practice check in 5.1.3 (build 470) and 5.4.0 (build 503). Fix a 5.4.0 startup crash when Google configuration updates arrive. Server-controlled features retain their existing requirements.

## 1.7.2-dev.2 (2026-12-02)

- **BoldVoice:** Support version 5.4.0 (build 503, ARM64), restore startup callbacks and retain support for 5.1.3 (build 470). Server-controlled features retain their existing requirements.
- **Quinn:** Retain support for 4.5.13 (build 901).

## 1.7.2-dev.1 (2026-12-02)

- **Quinn:** Support Quinn 4.5.13 (build 901).

## 1.7.1 (2026-12-02)

### 🐛 Bug Fixes

* **linkedin:** open patch settings under root mount 403c0db
* **tvbrowser:** allow patches on mobile phones as well as Android TV e0f6709
* **tvbrowser:** hide Customize Home Screen Ads Pro upsell toggle d202d61

## 1.7.1-dev.3 (2026-12-01)

- **Browser:** Hide the hardcoded `Ads [Pro]` upsell toggle in Customize Home Screen so tapping it no longer opens the Pro paywall.

## 1.7.1-dev.2 (2026-12-01)

- **Browser:** Remove the TV-only form-factor restriction so the same `com.internet.tvbrowser` patches apply on mobile phones as well as Android TV.

## 1.7.1-dev.1 (2026-12-01)

- **LinkedIn:** Fix a crash when opening BadFella Patches settings from a root-mounted install. The same settings open inside LinkedIn when Android cannot launch the separate settings screen.

## 1.7.0 (2026-12-01)

### 🐛 Bug Fixes

* **boldvoice:** continue startup after skipping the update prompt b360fae
* **boldvoice:** use the Hermes 99 jump opcode 410d318
* **boldvoice:** withdraw 5.3.6 and ship upgrade-nudge bypass a7c8fb3
* exclude prerelease app listings from update checks [skip ci] 7b3c9ff
* link each source version to its listing [skip ci] 886d56a
* **linkedin:** rewrite c2dm REGISTRATION intent in GmsCore support 20de690
* **ultimea:** support 1.4.5 build 520 on ARM64 eaec9e8
* **wanderlog:** support 2.230 build 2026112404 44c659d

### ✨ New Features

* **linkedin:** add 4.1.1278 support, More-page games guard, Expand posts hook, sidebar pill, and Patch status filters eefdbe8
* **quinn:** add local premium, listening, download and screen-record patches 6986979
* **tvbrowser:** add premium, ads and tracking patches cbe66d2
* **youcaster:** add unlock Pro patch for 1.10.1 7be578c

### 🚀 Updated App Support

* **emby:** verify compatibility with Android 3.5.79 e871ffb
* **ticktick:** support Android 8.3.1.1 c27c8a8

## 1.6.0 (2026-11-20)

- **LinkedIn:** Support 4.1.1275 and 4.1.1276 beta, including the newer divider colors. Reduce repeated feed parsing while scrolling and hide video carousels. Normal feed reload on reopening is now the default; an explicitly enabled Keep feed on reopen setting is retained.
- **LinkedIn:** Restore Firebase package and certificate headers for regular Google Play services and cloned builds. GmsCore support remains optional and needs microG RE when selected.
- **LinkedIn:** Add screenshot share-sheet blocking, top-bar controls, navigation-tab ordering and Messaging in the bottom bar. Add elapsed video time and optional automatic advance, separate post-menu copy/download switches, GIF file types, PDF completion notifications, settings backup files and menu scroll restoration.
- **Remote for Android TV:** Add optional Disable remote page swipes and Increase D-pad hold tolerance for 6.1.0 build 45. Started arrow holds continue through finger movement in both repeat modes, with normal release/cancellation handling. Both options are off by default; hold tolerance also enables swipe lock.
- **Wanderlog:** Add support for 2.229 (build 2026111701), retaining the earlier supported versions.
- **Ultimea:** Add Black Mode, Hide Explorer Tab, Accent color, Disable tracking, Remove distractions and Remove popups for 1.4.4 build 495, ARM64 only. The in-app settings entry uses BadFella Patches branding.

Refresh BadFella Patches in Morphe Manager, repatch the original supported app APK/APKM and install using your existing Manager signing key. Select optional patches explicitly. Existing app data and signing keys should be retained.

LinkedIn feed behavior and push delivery can still depend on account, server and device settings. GmsCore support routes Google sign-in and push through microG RE; leave it unselected to use regular Google Play services. Ultimea startup and soundbar reconnection have not been verified on physical hardware.

Thanks to the upstream authors lokesh-sparrow, amfakh, heyymichii and hxreborn, and to the contributors and reporters who helped test these changes.

## 1.6.0-dev.18 (2026-11-20)

- **LinkedIn:** Add support for 4.1.1276 beta (build 218400), including its updated divider colors for Remove gaps and dividers. Earlier supported versions remain available.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources, and repatch the original LinkedIn APK. Install using your existing Manager signing key.

## 1.6.0-dev.17 (2026-11-19)

- **Remote for Android TV:** Fix another movement-cancellation path in Increase D-pad hold tolerance. Started arrow holds now use the same protection before and after gesture acceptance, in both repeat modes. Ordinary taps, center/select, repeat timing and release/cancel handlers remain unchanged. The patch stays optional and off by default for 6.1.0 build 45.

Enable pre-releases in Morphe Manager and refresh Sources. Repatch the original APKM with Increase D-pad hold tolerance enabled and install using your existing Manager signing key.

## 1.6.0-dev.16 (2026-11-19)

- **Remote for Android TV:** Update the optional Increase D-pad hold tolerance patch for 6.1.0 build 45 to keep the original arrow held through finger movement until release or cancellation. Cover both ways the app repeats held arrows; dev.15 only covered one. Ordinary taps, center/select and repeat timing are unchanged.

Enable pre-releases in Morphe Manager and refresh Sources. Repatch the original APKM with Increase D-pad hold tolerance enabled and install using your existing Manager signing key.

## 1.6.0-dev.15 (2026-11-19)

- **Remote for Android TV:** Add the optional Increase D-pad hold tolerance patch for 6.1.0 build 45. It allows three times more finger movement after an arrow hold starts, retaining release and cancel handling. Requires the remote page swipe lock; both optional patches remain off by default.

Enable pre-releases in Morphe Manager and refresh Sources. Repatch the original APKM with Increase D-pad hold tolerance enabled and install using your existing Manager signing key.

## 1.6.0-dev.14 (2026-11-19)

- **Wanderlog:** Add support for Wanderlog 2.229, build 2026111701, retaining the existing supported versions.

Enable pre-releases in Morphe Manager and refresh Sources. Repatch the original APKM and install using your existing Manager signing key.

## 1.6.0-dev.13 (2026-11-18)

## Remote for Android TV 6.1.0 (build 45)

- **Remote for Android TV:** Add the optional Disable remote page swipes patch. It prevents swiping between the D-pad or touchpad and number pad while retaining the switch button and setup page swipes. The patch is off by default.

Enable pre-releases for BadFella Patches in Morphe Manager and refresh Sources. Select the original Remote for Android TV 6.1.0 build 45 APKM, enable Disable remote page swipes alongside Remote ATV ad-free, and repatch. Install using your existing Manager signing key.

## 1.6.0-dev.12 (2026-11-18)

## LinkedIn 4.1.1275 beta (build 218300)

- **LinkedIn:** Add support for version 4.1.1275 beta, build 218300, while retaining earlier supported versions.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources, and repatch the original LinkedIn APK. Install using your existing Manager signing key.

## 1.6.0-dev.11 (2026-11-17)

- **LinkedIn:** Use LinkedIn’s normal Home feed reload behavior on reopen by default. If you explicitly enabled Keep feed on reopen, that choice is retained.
- **LinkedIn:** Reorder bottom tabs, add Messaging, choose which Home top-bar buttons to show, and keep swipe gestures in the profile drawer from changing tabs.
- **LinkedIn:** Disable the screenshot share sheet, show elapsed video time, and optionally advance to the next video. Select the Video tab patch in Morphe Manager to enable its settings.
- **LinkedIn:** Save animated GIFs with their own file type, show a completion notification after saving a PDF when notifications are allowed, and switch post-menu copy and download actions on or off independently.
- **LinkedIn:** Save and restore settings as a JSON file, return to the same position in the patch menu, and turn off the microG RE battery reminder.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources, and patch the original LinkedIn APK. Install using your existing Manager signing key.

## 1.6.0-dev.10 (2026-11-16)

- **LinkedIn:** Smoother feed scrolling. Feed filters no longer parse each whole post while it scrolls into view: Hide suggested posts, Hide ads labels and Hide video posts use quick checks, and the work for the post menu and short links runs in the background.
- **LinkedIn:** Remove the per-post result cache added in 1.6.0-dev.8, which never matched because LinkedIn creates a new post object on every update.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources and repatch the original stock APK. Install with your existing Manager signing key to preserve app data.

## 1.6.0-dev.9 (2026-11-16)

- **LinkedIn:** Hide video posts also hides video carousels such as "Videos for you", matched by the video components inside a post or module rather than by its text.
- **LinkedIn:** The Diagnostics performance capture also reports filter time per LinkedIn component name (server template names such as feed-full-update, no post content) and how often a post's filter result was reused while scrolling.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources and repatch the original stock APK. Install with your existing Manager signing key to preserve app data.

## 1.6.0-dev.8 (2026-11-16)

- **LinkedIn:** Smoother feed scrolling. Feed filters now check each post once instead of re-reading every visible post on each scroll update.
- **LinkedIn:** Changing a BadFella Patches setting re-checks posts with the new setting.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources and repatch the original stock APK. Install with your existing Manager signing key to preserve app data.

## 1.6.0-dev.7 (2026-11-16)

- **LinkedIn:** Restore Firebase's original package and certificate headers in the normal LinkedIn patch path, including cloned builds. The correction also applies without GmsCore support.
- **LinkedIn:** Keep GmsCore support disabled to use regular Google Play services. Selecting it routes Google sign-in and push through microG RE, which must be installed and allowed to run in the background.
- **LinkedIn:** Notification permission and LinkedIn notification settings still apply. End-to-end push delivery requires device verification.

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources and repatch the original stock APK. Install with your existing Manager signing key to preserve app data.

## 1.6.0-dev.6 (2026-11-16)

- **Ultimea:** Rename the Ultimea Profile entry and settings-page title to BadFella Patches. Bluetooth/device-control behavior is unchanged from dev.5.

## 1.6.0-dev.5 (2026-11-16)

- **Ultimea:** Add hxreborn-derived Accent color, Disable tracking, Remove distractions and Remove popups for Ultimea 1.4.4 build 495 (ARM64).
- **Ultimea:** Apply removal edits during patching and prepare accent colors on launch. Preserve Bluetooth/device-control implementations and Flutter library loading.
- **Ultimea:** The existing Feedback contrast issue is unchanged. Physical startup, appearance and soundbar reconnection still require testing.

## 1.6.0-dev.4 (2026-11-16)

- **Ultimea:** Replace the incomplete Ultimea theme and Explorer edits with the scoped hxreborn-derived port for Ultimea 1.4.4 build 495 (ARM64 only).
- **Ultimea:** Keep Bluetooth connection methods, device controls and Flutter engine libraries unchanged. Physical startup and soundbar reconnection remain unverified.

## 1.5.0 (2026-11-16)

### 🐛 Bug Fixes

* **boldvoice:** neutralize PairIP DRM chain to fix Play Store installer check 53e1e16
* **boldvoice:** preserve startup and complete local license state c6ff92c
* **boldvoice:** preserve StartupLauncher to fix startup crash ed98d4d
* **boldvoice:** restore PairIP virtualized startup, strings, and callbacks bceb8d6
* **chatgpt:** preserve the registered OAuth redirect in clones 5e266fa
* **linkedin:** expose premium navigation hook to app callers fd111d6
* **linkedin:** include translated settings in combined development preview 36eb695, closes #6
* **linkedin:** match settings shortcut to drawer cards 1bcdbd1
* **linkedin:** never open the full screen Premium page instead of closing it 41905b7
* **sciencenews:** bypass PairIP Play Store installer check 1f8c536

### ✨ New Features

* **boldvoice:** support BoldVoice 5.1.3 (build 470) 4167628
* **chatgpt:** add Install next to ChatGPT clone patch (v1.4.1-dev.2) ca484a9
* **linkedin:** add private performance diagnostics and report export 98ebaef
* **linkedin:** support GmsCore push notifications and enable privacy by default (v1.5.0-dev.12) bbcda7e
* **sciencenews:** support Science News Daily 23.8 (build 238) 4b168f6
* **ticktick,linkedin:** support TickTick 8.3.0.2 and LinkedIn 4.1.1272 60d5b29

## 1.5.0-dev.12 (2026-11-15)

### LinkedIn

- **GmsCore Push Notifications Fix:** Spoofs the `X-Android-Cert` request header to LinkedIn's official signing certificate when communicating with Firebase, resolving `API_KEY_ANDROID_APP_BLOCKED` and `FIS_AUTH_ERROR` so push notifications register and deliver reliably under microG / GmsCore.
- **Privacy Defaults:** Enabled **Anonymous profile viewing** and **Block tracking** by default out of the box, ensuring private profile browsing and tracking suppression without requiring manual configuration.

### Installation

Enable pre-releases for BadFella Patches in Morphe Manager and refresh Sources. Repatch the app with dev.12, then install using your existing Manager signing key to preserve app data.

## 1.5.0-dev.11 (2026-11-14)

### BoldVoice 5.1.3 (build 470, ARM64)

Complete devirtualization and PairIP neutralization fix:
- Devirtualizes and inlines the 5 startup lifecycle methods moved to external DEX.
- Restores 1,417 hoisted static strings across 32 classes via bytecode initialization.
- Restores notification callbacks (`GuardedAsyncTask.doInBackground` and `NotificationsService.onReceive`) and provides `NotificationTask`.
- Restores pristine ARM64 native shared libraries (`libreactnative.so`, `libonnxruntime.so`, and `libavformat.so`), completely severing the `libpairipcore.so` dependency and eliminating PairIP tampering detection / Play Store redirects / crashes.
- Sets `extractNativeLibs=true` to ensure shared libraries load reliably.
- Retains client-side subscription unlocks and Expo OTA protection.

### Installation

Enable pre-releases for BadFella Patches in Morphe Manager and refresh Sources. Repatch the original stock app with dev.11, then install using your existing Manager signing key to preserve app data.

## 1.5.0-dev.10 (2026-11-14)

### LinkedIn 4.1.1272

Adds French translations for the Navigation bar, More tab and newer feed settings, plus the post-copy confirmation. Download buttons now use the selected language for their accessibility labels. Other languages retain English fallback for missing translations.

### BoldVoice 5.1.3 (build 470, ARM64)

Includes the dev.9 startup correction: initializes the local license state and preserves the native VM, application wrapper and protected lifecycle methods. Retains the subscription edits and Expo OTA guard. Server-controlled authentication, scoring and content access retain their existing requirements.

### Installation

Enable pre-releases for BadFella Patches in Morphe Manager and refresh Sources. Repatch the original stock app with dev.10, then install using your existing Manager signing key to preserve app data.

## 1.5.0-dev.9 (2026-11-14)

### BoldVoice 5.1.3 (build 470, ARM64)

Corrects the local PairIP license-state handling used by the startup and Play Store checks. Keeps the native VM, application wrapper and protected lifecycle methods intact. The earlier preview disabled the outer license entry point but left the state at CHECK_REQUIRED; this preview initializes FULL_CHECK_OK and disables the inner license-check entry point and local installer restriction.

Client-side subscription edits and the Expo OTA guard are retained. Server-controlled authentication, scoring and content access retain their existing requirements.

### Installation

Enable pre-releases for BadFella Patches in Morphe Manager, refresh Sources, and apply **BoldVoice subscription features** to the original BoldVoice 5.1.3 APKS. Install the result using the same Manager signing key and preserve existing app data.

## 1.5.0-dev.8 (2026-11-14)

### 🐛 Bug Fixes

* **boldvoice:** preserve StartupLauncher to fix startup crash while keeping PairIP DRM neutralized

### BoldVoice startup crash fix

Fixes the startup crash (**"BoldVoice closed because this app has a bug"**) introduced in v1.5.0-dev.7.

The root cause was neutralizing `StartupLauncher.launch()`. StartupLauncher is required to run `VMRunner.invoke()` which initializes the obfuscated reflection method table (`androidx.constraintlayout.widget.gp.BEMMk.bRWkwQWZoKIbUe`) invoked during `MainApplication.onCreate()`. Without this initialization, `MainApplication.onCreate()` threw a `NullPointerException` immediately upon opening the app.

**Fix:**
- Preserved `StartupLauncher.launch()` so the method pointers required by `MainApplication.onCreate()` are initialized properly.
- Kept `SignatureCheck.verifyIntegrity()`, `LicenseClient.checkLicense()`, and `LicenseClient.startErrorDialogActivity()` neutralized with `return-void` to prevent the APK signature check and the Google Play licensing "Get this app from Play Store" dialog.
- Also neutralized `LicenseClient.scheduleAppShutdown()` with `return-void` to prevent delayed shutdown triggers.

## 1.5.0-dev.7 (2026-11-13)

### 🐛 Bug Fixes

* **boldvoice:** neutralize PairIP DRM chain to fix "Get this app from Play Store" dialog

### BoldVoice PairIP DRM fix

Fixes the **"Get this app from Play Store"** dialog shown after installing the patched BoldVoice 5.1.3 (build 470) outside Google Play.

The root cause was the PairIP DRM chain executing during app startup even after the manifest application-class swap:

- `StartupLauncher.launch()` is called from `MainApplication.<clinit>` and `CoreComponentFactory.<clinit>`, triggering `VMRunner` which runs the native `libpairipcore.so` DRM program.
- `SignatureCheck.verifyIntegrity(Context)` compares the APK signature against Google Play's certificate hash and throws `SignatureTamperedException` when re-signed with a different key.
- `LicenseClient.checkLicense(Context)` contacts Google Play's licensing service and, on failure, calls `LicenseClient.startErrorDialogActivity()` which displays the Play Store install dialog.

**Fix:** All four methods — `StartupLauncher.launch`, `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense`, and `LicenseClient.startErrorDialogActivity` — are now replaced with `return-void` in DEX before the manifest is rewritten, neutralizing the entire DRM chain at the bytecode level.

## 1.5.0-dev.6 (2026-11-13)

### 🚀 Features

* **boldvoice:** support BoldVoice 5.1.3 (build 470)

### BoldVoice 5.1.3 support

Adds **BoldVoice subscription features** for com.wellocution.androidapp version 5.1.3 (build 470, ARM64). The patch unlocks client-side premium features and lessons by patching Hermes 99 bytecode targets (`hasClientPremiumAccess`, `selectIsSubscriber`, and `selectIsProSubscriber`) to return constant true. Google Play's PairIP licensing wrapper is neutralized by restoring the real application class (`com.wellocution.android.MainApplication`) and removing PairIP activities and stamp metadata. Expo OTA updates are disabled to prevent overwriting the patched bundle on launch.

### Installation

1. Enable pre-releases for the BadFella Patches source in Morphe Manager and refresh Sources.
2. Select the original BoldVoice 5.1.3 APKS.
3. Apply **BoldVoice subscription features**.
4. Install with the existing Manager signing key and keep existing app data.

### Limits

Patch-output verification covers the reviewed 5.1.3 (build 470) input. Server-side AI processing and accounts remain untouched; microphone recording, pronunciation analysis, and authentication continue to function normally.

## 1.5.0-dev.5 (2026-11-13)

### 🐛 Bug Fixes

* **sciencenews:** bypass PairIP Play Store installer check

### Science News Daily PairIP bypass

Restores the application class in AndroidManifest.xml to com.appsfornexus.sciencenews.AppController and removes the PairIP licensing activity and Google Play stamp metadata so the app launches cleanly when installed outside Google Play.

## 1.5.0-dev.4 (2026-11-13)

### 🚀 Features

* **sciencenews:** support Science News Daily 23.8 (build 238)

### Science News Daily 23.8 support

Adds **Science News Daily local subscription** for com.appsfornexus.dailysciencenews version 23.8 (build 238, ARM64). The patch reports the cached subscription flag as active (CONST_4 0, 1 return), enabling ad-free reading, premium article browsing, offline downloads, and upsell-free screens. Google Play billing callbacks, authentication, restore flows, and server verification requests remain preserved.

### Installation

1. Enable pre-releases for the BadFella Patches source in Morphe Manager and refresh Sources.
2. Select the original Science News Daily 23.8 APKS.
3. Apply **Science News Daily local subscription**.
4. Install with the existing Manager signing key and keep existing app data.

### Limits

Patch-output verification covers the reviewed 23.8 (build 238) input. Local subscription flag does not create a purchase or grant remote server-authorized content.

## 1.5.0-dev.3 (2026-11-13)

### 🚀 Features

* **ticktick:** support TickTick 8.3.0.2 (build 8302)
* **linkedin:** declare LinkedIn 4.1.1272 (build 218000) as a concrete target

### TickTick 8.3.0.2 support

TickTick 8.3.0.2 (build 8302) renames the obfuscated preferences class from `Ltv8` to `Lov8`. The reminder privacy gate now matches `Lov8->d()Z`, so the reminder scheduler still runs, and every other TickTick patch keeps its existing class, method and instruction anchors. 8.3.0.2 replaces 8.3.0.1 as the concrete target because the reminder gate's class no longer resolves on 8.3.0.1; the previous bundle remains available for that build.

### LinkedIn 4.1.1272 support

LinkedIn 4.1.1272 (build 218000) is declared as a concrete target alongside 4.1.1271 and 4.1.1267. The patches already resolve their classes, methods and instruction shapes, so no patch byte changed; Morphe and Helper for Morphe can now resolve the matching stock APK for 4.1.1272.

### Installation

1. Enable pre-releases for the BadFella Patches source in Morphe Manager and refresh Sources.
2. Select the original TickTick 8.3.0.2 APKS or LinkedIn 4.1.1272 APK.
3. Apply the TickTick or LinkedIn patches.
4. Install with the existing Manager signing key and keep existing app data.

### Limits

Patch-output verification covers the reviewed 8.3.0.2 and 4.1.1272 inputs; it does not establish phone, account or server behavior.

## 1.5.0-dev.2 (2026-11-13)

The complete 45-patch bundle retains the existing ChatGPT clone and LinkedIn improvements.

### LinkedIn 4.1.1271 (build 217900)

* Add a Diagnostics section with a 20-second performance capture, clipboard report and text-file export.
* Capture frame durations, slow-frame counts and aggregate SDUI hook timings only while the capture is running. It stops automatically and is off by default.
* Reports include versions, device model, included patches, known boolean choices, fixed event counts and extension error locations. Account identity, messages, posts, links, cookies, tokens and custom setting text are excluded. Reports stay local until copied or saved; nothing is uploaded automatically.
* Remove synchronous diagnostic log writes, verbose component-tree inspection and request-body formatting. Reuse scrolling-hook cache storage and glass-bar position buffers.
* Include the French translation update and block the Premium takeover page before it opens.

### Updating and diagnostics

Enable pre-releases for the BadFella Patches source in Morphe Manager, refresh Sources, re-patch the original LinkedIn APK and install using the same signing key.

Open BadFella Patches → Diagnostics. Start performance capture and scroll the screen that feels slow for 20 seconds. Reopen Diagnostics and use Save diagnostic report to create a text file. Review the file before sharing it. The capture adds some overhead and is diagnostic information, not a guarantee that scrolling is fixed. Results and event counts cover the current app process only.


## 1.5.0-dev.1 (2026-11-12)

The complete 45-patch BadFella Patches bundle includes ChatGPT clone support and the LinkedIn drawer layout fix.

### ChatGPT 1.2026.307

* Keep the original OAuth callback in sign-in requests instead of deriving an unregistered address from the clone package. The clone retains its separate Android package and app data.
* Check the native redirect builder before applying the change and reject changed or ambiguous code.
* If Android asks which app should handle the sign-in callback, choose the copy. Actual sign-in remains subject to the service's checks; a successful patch does not establish account sign-in compatibility.

### LinkedIn 4.1.1271

* Keep BadFella Patches below Groups with the same inset card width, icon and spacing as Puzzle games.

### Updating

Enable pre-releases for the BadFella Patches source in Morphe Manager, refresh Sources and patch the original app again with the same signing key.

## 1.4.1-dev.2 (2026-11-12)

The complete 45-patch BadFella Patches bundle includes ChatGPT clone support.

### ✨ New Features

* **ChatGPT:** add "Install next to ChatGPT" clone patch with dual OAuth redirect scheme registration for login callback handling, signature and package verification bypass, and Play Integrity escalation interception.

### Updating

Enable pre-releases for the BadFella Patches source in Morphe Manager, refresh Sources and patch the original app again with the same signing key.

## 1.4.1-dev.1 (2026-11-12)

The complete 44-patch BadFella Patches bundle includes this LinkedIn layout fix.

### Fixes

* **LinkedIn 4.1.1271:** place BadFella Patches directly after the Groups shortcut in the Me panel, with the same inset width, icon, spacing and native card styling as Puzzle games. If Groups is hidden or More items stay in their tab, settings remains available above Settings & Privacy.

### Updating

Enable pre-releases for the BadFella Patches source in Morphe Manager, refresh Sources and patch the original app again with the same signing key.

## 1.4.0 (2026-11-12)

The complete 44-patch BadFella Patches bundle includes these improvements to our LinkedIn patches.

### ✨ New Features

* **LinkedIn:** add preset and custom hex accent colors alongside wallpaper colors; give Copy text, Download and Save PDF their own post-menu icons; refine the glass navigation bar with a spring selection pill, a thin rim and no press ripple while keeping its floating inset and full-height hiding behavior.

### 🔧 Improvements

* **LinkedIn:** use Morphe's class, string and method-call indexes for theme, share-link and GmsCore patch discovery, preserving the existing checks and Google identity.
* Keep the post-text extraction and failed PDF-download cleanup fixes from 1.3.1.

### Updating

Refresh Sources in Morphe Manager and patch the original app again with the same signing key. Accent colors require Material You; glass styling requires Glass navigation bar. Restart LinkedIn after changing colors. Experimental features remain experimental.

## 1.4.0-dev.1 (2026-11-12)

The complete 44-patch BadFella Patches bundle includes these improvements to our LinkedIn patches.

### ✨ New Features

* **LinkedIn:** add preset and custom hex accent colors alongside wallpaper colors; give Copy text, Download and Save PDF their own post-menu icons; refine the glass navigation bar with a spring selection pill, a thin rim and no press ripple while keeping its floating inset and full-height hiding behavior.

### 🔧 Improvements

* **LinkedIn:** use Morphe's class, string and method-call indexes for theme, share-link and GmsCore patch discovery, preserving the existing checks and Google identity.
* Keep the post-text extraction and failed PDF-download cleanup fixes from 1.3.1.

### Updating

Refresh Sources in Morphe Manager and patch the original app again with the same signing key. Accent colors require Material You; glass styling requires Glass navigation bar. Restart LinkedIn after changing colors. Experimental features remain experimental.

## 1.3.1 (2026-11-12)

Includes the complete 44-patch bundle from v1.3.0 and all dev changes promoted into v1.3.1, across LinkedIn, TickTick, Emby, Remote for Android TV, Pep Talk, Wanderlog and Torrent Search Revolution V2. This is the full BadFella Patches bundle, with additional LinkedIn corrections.

### 🐛 Bug Fixes

* **LinkedIn:** copy actual post text, including line breaks, from the post menu instead of a tracking identifier.
* **LinkedIn:** remove temporary document slices when a PDF download fails.
* Restore copyright notices and source credits.

### Updating

Refresh Sources in Morphe Manager and patch the original app again. Keep the same Manager signing key when updating an existing patched installation. Experimental features remain experimental.

## 1.3.1-dev.1 (2026-11-12)

### 🐛 Bug Fixes

* **LinkedIn:** copy the actual post text, including line breaks, from the post menu instead of a tracking identifier; remove temporary document slices when a PDF download fails; restore copyright notices and credits.

### Notes

* Applies to the existing LinkedIn 4.1.1271 patches. Keep the same Morphe Manager signing key when updating an existing patched installation.
* Anonymous profile viewing remains experimental. These fixes do not change Google sign-in or privacy guarantees.

## 1.3.0 (2026-11-12)

### ✨ New Features

* **torrent search revolution:** add the local Pro patch for Torrent Search Revolution V2 2.3.5, covering thirteen local Pro checks across search ads, banners, native ads and Pro settings to unlock the full offline search experience and remove ads while retaining startup callbacks
* **ticktick:** support TickTick 8.3.0.1 (build 8301) across TickTick Premium, Disable analytics collection, Restore notifications and Restore reminder alarms by finding the reviewed bytecode shapes instead of the class names R8 renamed, and declare 8.3.0.1 as an explicit target so Morphe can fetch that exact version
* **linkedin:** add the Install next to LinkedIn patch for LinkedIn 4.1.1271 and 4.1.1267, which installs the patched build as a second app with its own package name, home screen name and data, so both the copy and the installed LinkedIn can be signed in side by side (closes #2)
* **linkedin:** add a Dark app icon option, Material bottom navigation icons, an Icon-only post actions option, Copy post text and an Always show navigation bar option
* **linkedin:** float the glass navigation bar above the system navigation bar, with the screen showing through the room under it, and slide it fully off screen while scrolling

### 🐛 Bug Fixes

* **linkedin:** keep the Install next to LinkedIn copy's microG spoofed package name as LinkedIn's own, so Continue with Google signs in instead of reporting an account abnormality
* **linkedin:** center the tab icons and labels inside the glass navigation bar capsule
* **linkedin:** decode bottom bar icon resources before replacing them
* **linkedin:** close an empty Premium upsell full-page takeover instead of leaving a blank screen
* **linkedin:** resolve the My Network tab from the visible tab row when swiping between feeds

### 🗑️ Removed

* **ultimea:** remove the experimental Pitch black, Hide Explorer tab and Custom font patches and the font files bundled only for them, so the bundle covers LinkedIn, TickTick, Emby, Remote for Android TV, Pep Talk, Wanderlog and Torrent Search Revolution V2

### Notes

* Patch the unmodified APKs in Morphe Manager. Keep the same Manager signing key when updating an existing patched installation.
* TickTick Premium and the Torrent Search Revolution local Pro patch change local app behavior only; they do not grant a Pro Key, a subscription or a server entitlement.
* The Install next to LinkedIn copy starts with empty data and needs its own sign-in. Select GmsCore support to sign in with Google through microG RE.

## 1.3.0-dev.10 (2026-11-12)

### ✨ New Features

* **Torrent Search Revolution V2:** add local Pro/ad-free mode for the original 2.3.5 APKS, covering thirteen local Pro checks across search ads, banners, native ads and Pro settings while retaining startup callbacks.

### Notes

* Patch the unmodified Torrent Search Revolution V2 2.3.5 APKS in Morphe Manager. Keep the same Manager signing key when updating an existing patched installation.
* This patch changes local app behavior; it does not grant a Pro Key subscription or server entitlement. Changed app bytecode is rejected for review.

## 1.3.0-dev.9 (2026-11-11)

### ✨ New Features

* **ticktick:** support TickTick 8.3.0.1 (build 8301) by finding the premium wrapper, limits, privacy gate, reminder guard and analytics provider through their reviewed bytecode shapes instead of the class names that R8 renamed, and declare 8.3.0.1 as an explicit target so Morphe sources can fetch that exact version

### Notes

* TickTick also keeps the experimental any-version target. Every patch still verifies its own anchors and fails closed on a changed one.
* TickTick Premium remains client-side only: it does not grant server AI access, cloud quota or a subscription.

## 1.3.0-dev.8 (2026-11-10)

### 🗑️ Removed

* **ultimea:** remove the experimental Ultimea patches (Pitch black, Hide Explorer tab and Custom font) and the font files bundled only for them, so the bundle covers LinkedIn, TickTick, Emby, Remote for Android TV, Pep Talk and Wanderlog again

### Notes

* Preparation of a clean baseline for the upcoming stable release after the experimental Ultimea patches are withdrawn. An already patched Ultimea install is unaffected by this bundle change.

## 1.3.0-dev.7 (2026-11-11)

### 🐛 Bug Fixes

* **linkedin:** keep the Install next to LinkedIn copy's microG spoofed package name as LinkedIn's own, so Continue with Google signs in instead of reporting an account abnormality

## 1.3.0-dev.6 (2026-11-11)

### 🐛 Bug Fixes

* **linkedin:** slide the floating glass navigation bar completely off screen when scrolling, instead of leaving half of the capsule at the bottom

## 1.3.0-dev.5 (2026-11-11)

### 🐛 Bug Fixes

* **linkedin:** float the glass navigation bar above the system navigation bar, with the screen showing through the room under it, and center the tab icons and labels inside the capsule

## 1.3.0-dev.4 (2026-11-10)

### ✨ New Features

* **linkedin:** add a Dark app icon option that paints the launcher icon background black while keeping the white "in"
* **linkedin:** add Material icons to the bottom navigation bar, filled when selected and outlined otherwise
* **linkedin:** add an Icon-only post actions option that shows Like, Comment, Repost and Send as icons without their labels
* **linkedin:** add Copy post text, so long pressing a post's text copies all of it, including the part behind "...more"
* **linkedin:** add an Always show navigation bar option that keeps the bar on screen while scrolling

### 🐛 Bug Fixes

* **linkedin:** close an empty Premium upsell full-page takeover instead of leaving a blank screen
* **linkedin:** resolve the My Network tab from the visible tab row when swiping between feeds

## 1.3.0-dev.3 (2026-11-10)

### ✨ New Features

* **linkedin:** add the Install next to LinkedIn patch for LinkedIn 4.1.1271 and 4.1.1267, which installs the patched build as a second app with its own package name, home screen name and data, so both the copy and the installed LinkedIn can be signed in side by side (closes #2)

### Notes

* The copy starts with empty data and needs its own sign-in.
* Features that check the installed package or signing certificate, such as verified app links and Google Play services based sign-in, may behave differently in the copy. Select GmsCore support as well to sign in with Google through microG RE.

## 1.3.0-dev.2 (2026-11-10)

### 🐛 Bug Fixes

* **ultimea:** make the Ultimea patches take effect on device: pitch black dark mode now replaces the reviewed dark palette tokens and the native night window colors, the Explorer/Community tab is removed from the bottom navigation and its icons are blanked, and the chosen font is injected through the Flutter font manifest so it renders across the app

### 🚀 Features

* **ultimea:** add a Custom font option with Rosemary (Samsung), Google Sans, Open Sans, Segoe UI and System Default

## 1.3.0-dev.1 (2026-11-10)

### 🚀 Features

* **ultimea:** add Pitch black AMOLED dark theme, Hide Explorer tab, and Use system font patches for Ultimea 1.4.4

## 1.2.0 (2026-11-08)

### 🐛 Bug Fixes

* **linkedin:** comprehensively eliminate promoted, boosted, and sponsored feed content (v1.2.0-dev.13) b0246b8
* **linkedin:** describe boosted and label-only promoted coverage 3efbf11
* **linkedin:** eliminate feed scroll jitter and visual flicker (v1.2.0-dev.11) 802494b
* **linkedin:** filter ads at the feed collection boundary 6fcaf21
* **linkedin:** filter sponsored items in SDUI Compose feed (v1.2.0-dev.8) 85951fc
* **linkedin:** filter the parsed feed page before it reaches the paged list 1f9dcf8
* **linkedin:** remove boosted and label-only promoted posts from the feed 4e66a05
* **linkedin:** remove promoted ads and video carousels from the feed 9534f84

### ✨ New Features

* **linkedin:** add LinkedIn 4.1.1271 feed filters and navigation options c741941
* **linkedin:** add missing Fakh patches and restore customizable navigation (v1.2.0-dev.10) daa6e59
* **linkedin:** full AMOLED pitch black theme and fix default-enabled behavior (v1.2.0-dev.12) 4aadb58, closes #000000 #0D0D0D #1A1A1A
* **linkedin:** import complete 22-patch suite and add version-agnostic support (v1.2.0-dev.9) 9be6d86

## 1.2.0-dev.13 (2026-11-08)

### 🐛 Bug Fixes

* **linkedin:** remove promoted, boosted and sponsored posts again by hiding any server-driven component that carries sponsored tracking metadata regardless of its view name, expanding sponsored URN detection and matching Promoted/Sponsored badges, and applying the same sponsored URN, boost header, lead-gen, call-to-action and promoted label checks to the legacy feed

## 1.2.0-dev.12 (2026-11-08)

### 🚀 Features

* **linkedin:** rename AMOLED black bars to Pitch black and give it the complete three tone AMOLED theme (pure black canvas, dark cards and tints) across Compose and View screens, and enable it by default once its patch is included instead of leaving it inert until the in-app switch was found

## 1.2.0-dev.11 (2026-11-08)

### 🐛 Bug Fixes

* **linkedin:** make the home feed scroll smoothly by serializing and parsing each server-driven component at most once per visibility sample instead of for every component and every nested part of every post, and by only inspecting the components that Expand posts, Tap to hide in viewers and Post menu items can edit

## 1.2.0-dev.10 (2026-11-07)

### 🚀 Features

* **linkedin:** add the Expand posts, More tab, Navigation bar, Swipe between tabs and Glass navigation bar patches from Fakh Patches, restore Customize navigation bar with Morphe options for the six bottom tabs, and make AMOLED black bars work with or without Material You

## 1.2.0-dev.9 (2026-11-06)

### 🚀 Features

* **linkedin:** import comprehensive 22-patch LinkedIn suite from Loki Patches, featuring root SDUI component filtering (`ComponentTransformer.doTransform`), in-app BadFella Patches settings, media download, and version-agnostic support across future LinkedIn releases

## 1.2.0-dev.8 (2026-11-06)

### 🐛 Bug Fixes

* **linkedin:** filter the server-driven UI feed at `SduiPagedList.addAll(Collection)` before Compose receives the page, so sponsored, promoted and suggested components no longer enter the modern home feed; also match Promoted/Sponsored accessibility labels and Videos for you carousels

## 1.2.0-dev.7 (2026-11-06)

### 🐛 Bug Fixes

* **linkedin:** filter each parsed feed page at `addAll(CollectionTemplate)` before the paged list reads its elements, which is the ingestion funnel the home feed actually uses, and check the carousel content type before the sponsored test so organic carousels such as Videos for you no longer pass the suggested-carousel filter

## 1.2.0-dev.6 (2026-11-06)

### 🐛 Bug Fixes

* **linkedin:** drop sponsored, promoted, suggested and video updates from the parsed feed page before the list accepts them, so an ad no longer takes a list slot or reaches the presenter; also match sponsored URNs, ad tracking metadata, aggregated updates and contextual labels

## 1.2.0-dev.5 (2026-11-06)

### 🐛 Bug Fixes

* **linkedin:** remove boosted and label-only promoted posts from the feed, including labels in accessibility text, supplementary actor info, headers and call-to-action cards

## 1.2.0-dev.4 (2026-11-06)

### 🐛 Bug Fixes

* **linkedin:** remove promoted and lead-gen ads that carry entity, discovery or carousel cards, and remove video carousels such as Videos for you

## 1.2.0-dev.3 (2026-11-06)

### ✨ New Features

* **linkedin:** add LinkedIn 4.1.1271 sponsored-post, promoted-job, suggested-carousel and feed-video removal, plus a customizable bottom navigation bar

## 1.1.0 (2026-11-06)

### ✨ New Features

* support reviewed patch targets without version pins 05fa478
* **wanderlog:** make dark mode follow the device theme aa6b1a8
* **wanderlog:** make the theme follow the device dark-mode setting 4cc8368

# BadFella Patches

## 1.2.0-dev.2

### ✨ New Features

* **Wanderlog:** make the theme follow the device dark-mode setting 4cc8368

Wanderlog 2.227. The dark-mode provider's value is gated on a Pro check that
stays false for non-subscribers, so the previous preview never rendered the
dark theme. The patch now runs the preference evaluation regardless of that
gate and treats the light preference as the system setting: the app is dark
when the phone is dark and light when it is light. Export to Google Maps runs
on Wanderlog's servers and is not granted by the patch. Installation: enable
pre-releases for BadFella Patches in Morphe Manager, refresh the source, and
re-patch the original stock APKM.

## 1.2.0-dev.1

### ✨ New Features

* **Wanderlog:** make dark mode follow the device theme aa6b1a8

Wanderlog 2.227. The app's dark mode entry is Pro-only and the theme
preference is set by Wanderlog's servers on subscription; the patch now makes
the app theme follow the device dark-mode setting. Export to Google Maps runs
on Wanderlog's servers and is not granted by the patch. Installation: enable
pre-releases for BadFella Patches in Morphe Manager, refresh the source, and
re-patch the original stock APKM.

## 1.0.0

TickTick, Emby, Remote for Android TV, Pep Talk and Wanderlog patches.
