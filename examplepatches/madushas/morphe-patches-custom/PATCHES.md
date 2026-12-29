# Patches

> Generated from `patches-list.json` — **v1.5.0** (`main`) · **222 patches** across **27 apps** · back to [README](README.md)

---

## Apneo (com.vmi.apneo.android)

**Supported versions:** `1.5.13827`

| Patch | Details |
|---|---|
| **Disable trackers** | Disables Adjust attribution/analytics (Cordova plugin calls, referrer receiver and lifecycle provider), Google Analytics for Firebase collection (plugin methods, measurement components and documented opt-out flags), and Facebook auto app events/advertiser-ID collection while keeping Facebook login working. Removes AD_ID, install-referrer and AdServices advertising permissions. |
| **Google Sign-In support** | Enables native MicroG/GmsCore Google Sign-In compatibility for Apneo after re-signing: original-certificate identity metadata, package visibility, account permissions and bundled Play Services availability checks. Requires an installed MicroG/gmsCore fork with a signed-in Google account; Google and Apneo server-side account checks still apply. |
| **Morphe settings** | Adds the native-themed Morphe settings screen opened from the launcher long-press shortcut, with Telegram updates, pause, backup/restore and diagnostics. |
| **Unlock Apneo Pro (client-side)** | Forces the bundled Apneo web UI's profile subscription state to Subscribed and unlock state to Unlocked so locally gated Pro screens open. Experimental and client-side only: the Apneo account and receipt remain unsubscribed on the server, and server-checked actions may still be limited. |

---

## Bing / Copilot (com.microsoft.bing)

**Supported versions:** `34.7.441217022` `34.7.441218006`

| Patch | Details |
|---|---|
| **Disable trackers** | Stops Microsoft Aria records and Adjust initialization, events, third-party sharing and ad-revenue uploads. Disables the Adjust install-referrer receiver, strips advertising permissions and applies Firebase analytics/Crashlytics opt-outs. Firebase core, notifications and account features are preserved. |
| **Morphe settings** | Adds a Morphe settings menu with recovery, backup/restore and the Telegram updates link, opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Suppresses Bing's native answer-card ad composables (AdsCardView, AdsCardContent, CompactAdsCardView, LegacyAdsCardView, HorizontalAdListView, MultimediaAdView and AdsSummaryView) before Compose starts, and strips advertising-ID / ad-services permissions. Server responses are left intact; native ad cards are not rendered (WebView/miniapp ads are outside this patch). |
| **Show hidden debug tools** | Adds an optional 'Copilot Debug' launcher entry for Bing's built-in debug activity: feature switches, experiment and flight management, endpoint overrides, telemetry tools, mock location, build information and testing utilities. Off by default. |
| **Show paid-tier features (UI only)** | Changes the local account tier used by Bing's user-settings mapper and client feature gates. Choose Copilot Pro, Microsoft 365 Personal or Microsoft 365 Premium. This does not create a subscription and does not bypass server-side entitlements, generation limits or quotas. Off by default.<br><sub>Options: Displayed account tier</sub> |

---

## DeepSeek (com.deepseek.chat)

**Supported versions:** `2.10.0` `2.10.4` `2.11.1`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables DeepSeek's PairIP / Play licence verification, including the custom-trial re-arm and newer licensing-service connection path, so the app runs after Morphe re-signing. This is a launch-gate bypass only, not a subscription patch. |
| **Disable trackers** | Stops ByteDance ApmInsight initialization/start and WebView report/custom uploads; switchable from Morphe settings at runtime. Disables AppLog collector/migration, APM monitor provider and traffic transport components. DeepSeek chat, search, uploads and WebView rendering are preserved. |
| **Disable update prompts** | Skips the automatic update check and its dialog at launch and during chats; switchable from Morphe settings. Leaves Check for updates in Settings and the Update required dialog working. |
| **Google Sign-In support** | Enables native GmsCore sign-in compatibility, original-certificate metadata, package visibility and account permissions for DeepSeek after re-signing. Uses the installed MicroG account UI for Credential Manager sign-in. Google and DeepSeek server-side account checks still apply. |
| **Local settings knobs** | Lets Morphe settings adjust DeepSeek's client-side knobs: upload size and file-count limits, `$...$` markdown handling, plain-text copy, in-app web-content reporting, server alert/banner suppression, and files-with-search. Client-side validation only — DeepSeek's servers still enforce their own limits. |
| **Morphe settings** | Adds a long-press launcher shortcut opening Morphe Settings: telemetry controls and patch information. No home-screen icon is added. Static compatibility changes remain built in; DeepSeek server-side quota checks still apply. |
| **Morphe settings entry** | Adds a Morphe settings entry on top of DeepSeek's own settings page (DeepSeek is Compose-only, so no native settings seam exists to inject into). The entry appears only on the settings page and opens the Morphe settings screen; the launcher long-press shortcut stays available. |
| **Multi-account switching** | Saves encrypted local snapshots of signed-in DeepSeek accounts in Morphe settings so another account can be added by signing in, and saved accounts can be switched without logging out of each. Add/switch restarts the app. Saved sessions use AndroidKeyStore AES-GCM; chats and local data are left untouched and removing a saved account does not delete the server account. |
| **Show Expert and Vision models** | Lists the Expert and Vision models in the model picker. UI experiment only: server-side model access, credits and generation quotas remain enforced. Switchable from Morphe settings. Off by default. |

---

## Glassdoor (com.glassdoor.app)

**Supported versions:** `13.18.1` `13.16.0` `13.15.1`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Disables Glassdoor's PairIP integrity/licence verification (full VM + native check), restores the real Application class, removes the licence activity, and restores the runtime strings the VM would have provided. |
| **Disable AppsFlyer** | No-ops AppsFlyer's start() and logEvent() entry points, so no install attribution or analytics events are sent. |
| **Disable tracker components** | Disables the AppsFlyer install-referrer receiver/provider and any Google measurement component, turns Crashlytics and Firebase/Google-Analytics collection off, and removes the install-referrer permission. FCM push is kept. |
| **Fix launcher theme (PairIP VM)** | Points the launcher activity at the AppCompat @style/AppTheme instead of the splash theme, whose runtime theme-swap lives in the removed PairIP VM. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Removes the advertising-ID, ad-services and install-referrer permissions (and disables any ad-SDK init provider). Glassdoor ships no third-party ad SDK. |

---

## Grok (ai.x.grok)

**Supported versions:** `1.2.66-release.00` `1.2.60-release.01` `1.2.67-release.01`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Grok's PairIP / Play licence verification, including repeated and custom-trial paths. This is only a re-signing compatibility patch: Play Integrity, hardware attestation and server-side subscription/quota decisions are not bypassed. |
| **Disable Imagine watermark** | Adds an AUTO/ON/OFF control for IMAGINE_WATERMARK_ENABLED in Morphe Settings. AUTO preserves Grok's original value. Changes watermarks on newly generated content only; existing watermarks and Imagine quotas are unchanged. |
| **Disable trackers** | Disables Grok analytics, Mixpanel/session replay, Castle, Firebase and Braze marketing telemetry by default, with runtime troubleshooting switches in Morphe Settings. Removes advertising-ID permissions and analytics/performance registrars. Braze marketing push is disabled; chat, login, uploads, support chat and non-Braze notifications stay intact. Crashlytics registration remains available for app compatibility with collection disabled. Manifest cleanup is static and cannot be restored by Pause. |
| **Enable debug menu** | Adds an AUTO/ON/OFF control for ANDROID_SHOW_DEBUG_MENU in Morphe Settings. AUTO preserves Grok's original value. This exposes the built-in debug surface where present; it does not change subscription, model or quota flags. |
| **Google Sign-In support** | Enables native GmsCore sign-in compatibility, original-certificate metadata, package visibility and account-permission explanation for Grok after re-signing. Uses the installed MicroG account UI where supported; Google and Grok server-side account, attestation and region checks still apply. |
| **Hide premium reminders** | Hides Grok's Try Premium pill, sidebar and settings Upgrade banners, model-picker premium card and subscription offer nags. Chat, sign-in, account state, model access and quotas are unchanged. Switchable from Morphe settings at runtime. |
| **Morphe settings** | Adds a long-press launcher shortcut opening Morphe Settings, with runtime feature flags, telemetry controls, quick setups, pause/safe mode, backup/restore and diagnostics. No home-screen icon is added. Static compatibility changes remain built in; no subscriptions or quotas are changed. |
| **Suppress paywall pop-ups** | Stops Grok's app-open paywall popup from opening on top of the chat screen. Chat, sign-in, generation and account features are unaffected. Switchable from Morphe settings at runtime. |
| **Suppress premium promotions** | Adds an AUTO/ON/OFF control for ANDROID_IMAGINE_SUPERGROK_REQUIRED in Morphe Settings. AUTO preserves Grok's original value. This is a UI experiment only: model access, generation and quotas remain server-enforced. |

---

## Grok Build (ai.x.grok.build)

**Supported versions:** `0.6.0`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Grok Build's PairIP / Play licence verification, including repeated and custom-trial paths. This is only a re-signing compatibility patch: Play Integrity, hardware attestation and server-side account/quota decisions are not bypassed. |
| **Morphe settings** | Adds a Morphe settings menu with recovery, backup/restore and the Telegram updates link, opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |

---

## Hutch (com.omobio.etisalatone)

**Supported versions:** `5.0.0` `4.4.1` `5.1.0`

| Patch | Details |
|---|---|
| **Disable App Check** | Forces Hutch's own JS DISABLE_APP_CHECK kill switch on at both the startup verifyAppCheck gate and the API getAppCheckHeaders path, so the "We couldn't verify this app" blocking screen never appears on a re-signed install. Avoids Play Integrity attestation entirely. |
| **Disable SSL pinning** | Unpins the react-native-ssl-public-key-pinning OkHttp client so HTTPS traffic can be intercepted, drops the app's own certificate pin-set and trusts user-installed CAs (targetSdk 36). Normal TLS validation stays intact. |
| **Disable security checks** | Stops Hutch from refusing to run on rooted, adb-enabled, developer-options or emulator devices. The device-integrity probes (jail-monkey + react-native-device-info) all answer "clean". |
| **Disable trackers** | Disables Google Analytics for Firebase collection (the app's only third-party analytics) and removes the advertising-ID permissions. Push notifications keep working. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Blocks Hutch's server-driven ads (the home banner carousel and the popup banner) by breaking their API routes in the Hermes bundle, so ad data is never fetched and the ad components render nothing. Hutch bundles no ad SDK; this covers the app's own ad delivery. |

---

## Jooble (jooble.org)

**Supported versions:** `1.51.0` `1.49.0` `1.47.0`

| Patch | Details |
|---|---|
| **Disable AppsFlyer** | No-ops AppsFlyer's start() and logEvent() entry points, so no install attribution or analytics events are sent. |
| **Disable trackers** | Disables AppsFlyer/Facebook/Google measurement components, switches Facebook app events and Firebase/Crashlytics/Google-Analytics collection off, and removes the install-referrer permission. Push notifications are kept. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Stops Google Mobile Ads from initialising (removes the AdMob app id) and strips the advertising-ID, ad-services and install-referrer permissions. Ad slots in the Flutter UI cannot be removed, but they no longer fill. |

---

## Kimi (com.moonshot.kimichat)

**Supported versions:** `3.2.3` `3.2.5` `3.2.6`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Kimi's PairIP / Play licence verification, including the custom-trial and repeated-check paths. This build has no PairIP VM. The patch is a re-signing compatibility measure, not a membership or quota override. |
| **Disable trackers** | Stops Kimi's event sink and AppLog forwarder (the shared msh_/android_tech_ path plus ByteDance AppLog events and ALink attribution), MonitorCrash, ByteDance APM, AppsFlyer and Firebase Analytics; switchable from Morphe settings at runtime. Disables measurement, referrer, AppLog and APM components and removes advertising-ID permissions. Chat, account requests, notifications, widgets and ML Kit are preserved. |
| **Enable debug panels** | Reveals Kimi's hidden debug panel (model and task route list, dev routes) and the ASR debug panel. Both are developer surfaces and off by default; turning one on is a support/debug tool, not a feature unlock. Endpoints and purchases are unaffected. Switchable from Morphe settings at runtime. |
| **Google Sign-In support** | Enables native GmsCore sign-in compatibility, original-certificate metadata, package visibility and account permissions for Kimi after re-signing. Uses the installed MicroG account UI for Credential Manager sign-in. Google and Kimi server-side account checks still apply. |
| **Morphe settings** | Adds a long-press launcher shortcut opening Morphe Settings: telemetry controls and patch information. No home-screen icon is added. Static compatibility changes remain built in; Kimi server-side membership and quota checks still apply. |
| **Morphe settings entry** | Adds a Morphe settings entry on top of Kimi's own settings screen (Kimi's UI is Compose with her own navigator, so no native settings seam exists to inject into). The entry appears only on the settings screen and opens the Morphe settings screen; the launcher long-press shortcut stays available. |
| **Show gated models (UI only)** | Wraps only Kimi's model availability predicate so locally present gated model options can appear when the Morphe settings toggle is on, while leaving the stock body untouched when off (including the free-tier checks). UI experiment only: membership, K2 access, Deep Research, storage, balances and generation quotas remain server-enforced; gated requests may still be rejected. |
| **Strip ad identifiers** | Removes the AD_ID, AdServices and install-referrer permissions plus their attribution receivers, so install attribution and advertising-id reads have no manifest surface. Analytics suppression is separate (Disable trackers). |
| **Suppress premium promotions** | Clears promotion_cache and returns Unit from the promotional-assets coroutine before the PromotionalAssetService/ListPromotionalAssets request. Stops remotely supplied promotional cards and banners without changing chat, history or account settings. |
| **Unlock AB features (UI only)** | Reports Kimi's has_claw_group, plugin-list and audio_transcription_exp AB variables as enabled, so the Claw group entry, the plugin list and the Android recording-transcription entry become reachable when they are hidden. Also offers the ASR vendor switch (Aliyun instead of Tencent, restart to apply). UI access only: Kimi's server authorises what those entries actually do, and the features may still be rejected. Switchable from Morphe settings at runtime. |

---

## Liner (com.getliner.liner)

**Supported versions:** `26.45.0`

| Patch | Details |
|---|---|
| **Block JavaScript analytics upload** | Statically redirects Liner's JavaScript Amplitude analytics upload URL to an .invalid endpoint inside the Hermes bundle. This is a client-side privacy trade-off and a static change (cannot be undone by Pause or the runtime telemetry switch); keep it off unless you want all Amplitude JS uploads blocked. |
| **Bypass PairIP license check** | Disables Liner's PairIP / Play licence verification, including the custom-trial and repeated-check paths, and restores the real MainApplication class so the PairIP attachBaseContext wrapper no longer runs. This build has no PairIP VM. The patch is a re-signing compatibility measure, not a premium or quota override. |
| **Disable Velocity ads** | Prevents Liner's Velocity native-ad SDK from initializing and from loading native ads, so search-result ad slots stay empty without network requests; switchable from Morphe settings at runtime. Search, chat and all non-ad content are preserved. |
| **Disable trackers** | Stops Liner's Sentry crash/event reporting, Airbridge attribution and Firebase Analytics event logging, native Analytics collection metadata and measurement upload components; switchable from Morphe settings at runtime. Chat, sign-in, notifications and widgets are preserved. |
| **Google Sign-In support** | Enables native GmsCore sign-in compatibility for Liner after re-signing: original-certificate metadata, package visibility and account permissions. Liner's classic Google Sign-In flow is answered by the installed MicroG accounts. Google and Liner server-side account checks still apply. |
| **Morphe settings** | Adds a long-press launcher shortcut opening Morphe Settings: telemetry and ads controls plus patch information, styled with Liner's own theme. No home-screen icon is added. Static compatibility changes remain built in; Liner server-side subscriptions and quotas still apply. |
| **Strip ad identifiers** | Removes the advertising-ID, AdServices attribution and install-referrer permissions and their receivers from Liner. This is a static change: repatching is required to restore it. |

---

## Material Capsule (com.pryshedko.mtisland)

**Supported versions:** `17.3` `20.5` `20.9`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Material Capsule's PairIP / Play licence verification so the app runs after Morphe re-signs it. Restores the real Application class (com.pryshedko.mtisland.App). |
| **Disable trackers** | Disables Google Analytics for Firebase measurement and switches off Firebase Analytics / Advertising-ID data collection via the official opt-out flags. |
| **Mock Pro (client-side)** | Forces the client-side Pro entitlement (custom colors, card/anim controls, full-size player, app search, widgets, gestures). Material Capsule's premium is a local flag derived from a Play purchase query and stored AES-encrypted on-device — it is NOT server-re-validated, so the whole set opens. No purchase is fabricated; real purchases and restore still work. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Material Capsule ships no ad SDK or ad placement; this additionally disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services permissions so no advertising ID is exposed. |

---

## Microsoft Copilot (com.microsoft.office.officehubrow)

**Supported versions:** `16.0.20813.20018`

| Patch | Details |
|---|---|
| **Bypass code transparency check** | Skips only the Code Transparency DEX/.so digest comparison so the patched Copilot build can open instead of showing the 'Can't open app' dialog, while still parsing the stock JWT trust chain. Account and M365 licensing checks remain native/server-side. |
| **Debloat manifest** | Disables the exported Compose preview tooling activity in the manifest. Keeps Copilot document, Lens, Teams, Intune and accounting components untouched. |
| **Disable trackers** | Stops Microsoft Aria/ACT, UCS, AppCenter/MERP, Sentry, Singular and native Office Diagnostics trace telemetry initialization and events, removes telemetry-only manifest components, strips Microsoft/Firebase auto-session and analytics opt-ins, and keeps Firebase messaging, account sign-in and Copilot features intact. |
| **Disable update prompts** | Suppresses Microsoft Copilot's forced and optional app-upgrade dialogs plus the Play Core in-app update nudge at launch. Manual store updates remain available; the app keeps running on the installed build. |
| **Fix Microsoft account sign-in** | Restores the original Microsoft signing-certificate SHA-1 in Copilot's MSAL/OneAuth redirect URI so Microsoft account login no longer fails with invalid_request after Morphe re-signing. Account, MFA and M365 licensing checks stay native/server-side. |
| **Google Sign-In support** | Enables native GmsCore account compatibility for Microsoft Copilot after re-signing (original-certificate identity metadata, package visibility, account permissions and Google package/action rewrites) and routes its Google ID-token Credential Manager requests through the installed MicroG account picker. Requires an installed MicroG/gmsCore fork with a signed-in Google account; Microsoft and Google server-side account checks still apply. |
| **Hide upgrade nudges** | Suppresses client-side Copilot AI upsell nudges and the premium feature upsell bottom sheet. Does not unlock Copilot Pro/Cowork Premium or remove server-driven trial/upgrade banners. Off by default. |
| **Morphe settings** | Adds a Morphe settings menu with recovery, backup/restore and the Telegram updates link, opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Show hidden developer settings** | Adds an optional 'Copilot dev settings' launcher entry for Copilot's built-in Fluid Developer Settings and Discover Diagnostics UI (client request overrides such as endpoint, force-generate and tier hints). It does not bypass Microsoft account or M365 entitlements. Off by default. |
| **Skip Copilot onboarding** | Suppresses Copilot's first-run welcome/FRE decision pipeline. Privacy, sign-in, consent and legal screens are untouched; verify after app updates. Off by default. |
| **Strip ad identifiers** | Removes Microsoft Copilot's advertising-ID and install-referrer permissions from the manifest. Static manifest change: does not disable the app's telemetry SDKs or advertising services. |

---

## MiniMax (com.minimax.ai)

**Supported versions:** `4.25.0` `4.26.1`

| Patch | Details |
|---|---|
| **Bypass boot checks** | Disables PairIP / Play licence verification and MiniMax's Ua/c.e() boot guard, which combines signer verification with sensitive-class detection and a finish/kill path. Both are required for this re-signed build to start. |
| **Disable trackers** | Stops Sensors initialization/events, Meerkat reporting, Web telemetry and OkHttp request/response logging; switchable from Morphe settings at runtime. Disables Sensors, AppsFlyer referrer and measurement components, removes advertising-ID permissions and Firebase Analytics/Crashlytics registrars. Chat, Firebase Auth, Facebook login and model traffic are preserved. |
| **Google Sign-In support** | Enables native GmsCore sign-in compatibility, original-certificate metadata, package visibility and account permissions for MiniMax after re-signing. Uses the installed MicroG account UI for Credential Manager sign-in. Google and MiniMax server-side account checks still apply. |
| **Morphe settings** | Adds a bottom-right Morphe 'M' FAB on MiniMax's own settings screen and a long-press launcher shortcut. Runtime feature flags, telemetry controls, quick setups, pause/safe mode, backup/restore and diagnostics live there. Static compatibility changes remain built in; no subscriptions or quotas are changed. |
| **Show gated models (UI only)** | Makes lg/v.n() and lg/u.F() follow the Morphe settings toggle to expose the local model/media picker options. UI experiment only: premium models, credits, uploads and generation quotas remain server-enforced. |
| **Strip ad identifiers** | Removes the AD_ID, AdServices and install-referrer permissions plus their attribution receivers, so install attribution and advertising-id reads have no manifest surface. Analytics suppression is separate (Disable trackers). |
| **Suppress premium promotions** | Sets the native common_subscription_banner layout to zero height and GONE, removing its subscription upsell while leaving account, purchase and settings screens unchanged. This does not add credits or unlock server-side models. |
| **Use bundled web assets** | Makes Qb/a.d(bundleName) true for local asset bundles and disables AppSettingUltron.support_offline_update, keeping MiniMax's Next.js UI on the packaged version instead of independently delivered updates. Switchable from Morphe settings at runtime; turning it off restores the original remote-update path. No JavaScript is modified. |

---

## MyDialog (net.omobio.dialogsc)

**Supported versions:** `18.7.3` `18.7.2` `18.7.0` `18.6.5`

| Patch | Details |
|---|---|
| **Data viewer capture** | Records the app's own account/service API payloads (balance, usage, quota, plans, tier points, device info) into Morphe settings → Data viewer. Secrets are redacted, data stays on the device. |
| **Disable AppsFlyer** | Neutralizes AppsFlyer attribution/telemetry: the SDK is never initialized or started, and the JS bridge reports success as usual. |
| **Disable CleverTap** | Stops CleverTap session/activity tracking and push-click attribution. Push notifications themselves keep working. |
| **Disable Firebase Performance + installer check** | Makes Firebase Performance's connection wrapper a pass-through (no perf telemetry) and reports installs as Play-installed regardless of the actual installer. |
| **Disable SSL pinning** | Removes certificate pinning at both layers (OkHttp pin comparison and the platform network-security-config pin-set) and trusts user-installed CAs, so HTTPS traffic can be inspected with a MITM proxy. Normal TLS validation stays intact. |
| **Disable security checks** | Stops MyDialog from exiting itself on root/debug/emulator/adb detection and on Play Integrity failure. Signature verification is reported clean so patched builds pass. |
| **Disable trackers** | Disables Google Analytics measurement and Facebook SDK auto-init, and turns off Firebase Analytics/AdID data collection via their official opt-out flags. |
| **Fix SIM identifier access** | Replaces the IMSI lookup with the public getSimOperator() call so the pre-login flow passes on Android 11+ where re-signed builds lost carrier privileges ('App Error: NO IMSI'). Falls back to Dialog's 41305 on SIM-less devices. |
| **Inspect HTTPS traffic (adb reverse proxy)** | Routes RN network traffic through 127.0.0.1:8080 on the device (adb reverse tunnel to mitmproxy). Off by default; needs the tunnel and a trusted CA.<br><sub>Options: Proxy host, Proxy port</sub> |
| **Kill residual beacon traffic** | Silences the Facebook SDK's remaining phone-home: app-event uploads (/activities, /app) and the SDK config fetch (mobile_sdk_gk). The SDK class init stays alive (required by RN); only transmission dies. |
| **Morphe settings** | Adds a native Morphe settings entry inside the app's settings page, with runtime privacy switches, recovery, backup/restore and diagnostics. Static compatibility changes remain built in. |
| **Preview Power Plan offers** | Requests the Power Plan catalogue in Quick Add-on for browsing. Does not unlock eligibility, activation, or redemption. Experimental; 18.7.x only. |
| **Remove AI assistant FAB (+ footer patch id)** | Removes the AI overlay FAB button itself (not just its menu) from every screen, and surfaces the Morphe patch version on the side-menu footer ("ID ⚡&lt;version&gt;" next to the device id). |
| **Remove unnecessary permissions** | Removes the advertising id and Privacy Sandbox attribution permissions from the manifest (AD_ID, ACCESS_ADSERVICES_*, install-referrer binding) and disables Firebase Analytics auto-init. Feature permissions are kept; the trackers themselves stay switchable at runtime. |
| **Runtime theme colours (Morphe settings)** | Resolves the app's colour tokens from the theme preset chosen in Morphe settings → Appearance (Light / Dark / AMOLED): light surface tints become dark ones and dark text becomes light, keeping the brand purple. Takes effect at the next app start. Unknown presets leave the stock bundle untouched. |
| **Spoof stock signing cert hash** | Makes NativeUtils.setAppToken() return the stock app's certificate hash instead of the patched build's, so the server-side device/app integrity verdict ('App Error: NO IMSI') is not tripped by the re-signed APK. |
| **Unlock hidden feature flags** | Flips the server-sent feature flags showO2A/showO2AShop/showO2ABuy/showUber/showDeleteAccount to true in every API response before the JS sees it, revealing app screens the server hides. |

---

## Nike Run Club (com.nike.plusgps)

**Supported versions:** `4.80.0` `4.80.1`

| Patch | Details |
|---|---|
| **Disable tracker components** | Disables Adobe's extension-discovery service and messaging activities and sets the Firebase Analytics collection opt-outs. |
| **Disable trackers** | Disables Adobe (Omniture) analytics by stopping the Adobe Experience Platform extension registration, so no tracking payload is built or sent. |
| **Enable app-wide dark theme** | Extends Nike Run Club's dark theme to the View-based screens (top bar, toolbars, settings shell) by pointing the light theme alias at Nike's own shipped dark theme. Pairs with 'Enable dark mode', which covers the Compose surface. |
| **Enable dark mode** | Turns on Nike Run Club's built-in dark theme by forcing the DefaultDesignManager colour-mode gate, so the Compose UI renders dark. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Nike obfuscator access-gate bypass** | Nike Run Club's libnike-obfuscator.so refuses to decrypt its client configuration when the APK is not signed with Nike's key, which breaks the OIDC login (accounts.nike.com answers HTTP 500). This patch forces the library's access gate to allow the transform in every ABI, so the OIDC client id decrypts correctly on re-signed builds. |
| **Remove ads** | Nike Run Club ships no ad SDK or placement; this disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services / referrer permissions so no advertising ID is exposed. |

---

## Ninja VPN (app.ninjavpn.android)

**Supported versions:** `1.4.8`

| Patch | Details |
|---|---|
| **Debloat manifest** | Disables the unused WorkManager, Room multi-instance and diagnostics components that Ninja VPN ships transitively through AdMob / Play Core. Keeps the VPN, billing and Firebase components the app actually uses. |
| **Disable prompts** | Skips the first-run consent sheet, the Play install-referrer read and the rating sheet. The referrer/rating values are also no longer attached to the edge manifest request. |
| **Disable trackers** | Turns off Google Analytics for Firebase measurement and DataTransport, applies the documented Firebase collection opt-outs, removes the install-referrer permission and stops Ninja VPN's own event upload. Core Firebase stays initialized. |
| **Hide Pro servers** | Removes servers the edge marks paid/Pro from the native home list. Controlled by the default-on "Hide Pro servers" Morphe switch (turn it off to show them again). Display filter only: Pro servers stay server-gated. |
| **Morphe settings** | Adds a native Morphe settings screen opened from a "Morphe settings" row at the top of the app's own settings sheet and the launcher long-press shortcut, with Ninja VPN runtime controls, recovery, backup/restore and diagnostics. |
| **Remove ads** | Removes the rewarded ad shown before a free VPN connect: disables the ad gate and preload, turns off AdMob's manifest components and strips the advertising-ID / AdServices permissions. Does not change any premium entitlement. |
| **Server favourites &amp; hidden** | Adds star/hide controls to every native server row, pins favourite servers in saved order and removes hidden servers. Managed from Morphe settings (feature switch, favourites, hidden servers, restore). Only reorders/filters the rendered list; premium flags are untouched. |
| **Subscription UI only (cosmetic)** | Shows Ninja VPN's local Subscription/Active UI state only: isPremium returns true, Premium$Mode.get resolves to PREMIUM and the upgrade-sheet gate is suppressed. This does not unlock a paid subscription: Play Billing tokens, server-gated paid datacenters and the Play Integrity protect exchange stay server-side. |

---

## Pdb (pdb.app)

**Supported versions:** `2.145.0`

| Patch | Details |
|---|---|
| **Allow standalone install (split-less APK)** | Removes Pdb's base-APK split requirement (requiredSplitTypes=base__abi,base__density) so the single patched APK installs. Required when patching the APKS/base APK outside Play. |
| **Bypass PairIP license check** | Disables Pdb's license-check-only PairIP wrapper: restores the real Application class (pdb.app.App), removes LicenseActivity and CHECK_LICENSE, and neutralises LicenseClient's local/binder checks. This is an app-launch compatibility change, not a purchase or entitlement unlock. |
| **Disable first-party analytics** | Stops Pdb's own metrics uploads to metrics.personality-database.com (/metrics/ab and /metrics/user_events/batch/v2) by short-circuiting the two suspend call sites. Account, chat, Soul, push and premium calls are untouched; server-side A/B assignment may differ. |
| **Disable local install &amp; signature gate** | Neutralises Pdb's client-side install-source/signing-certificate probes that flag re-signed builds as tampered (Invalid Device/BannedAlert). The server's /api/v2/integrity Play Integrity attestation still runs; no server response is spoofed. |
| **Disable third-party trackers** | Disables Google Analytics measurement and Yandex AppMetrica components, turns off Firebase Analytics/Performance/Crashlytics/In-App Messaging collection via official opt-out flags, and removes AD_ID/AdServices/install-referrer permissions. Firebase Messaging and Pdb's own account/chat endpoints stay intact. |
| **Fix app icon** | Restores a visible launcher icon: points the base APK's adaptive ic_logo/ic_logo_round foreground at Pdb's own brand logo bitmap (the stock base ships a null foreground; theme aliases would normally supply the icon). |
| **Google Sign-In support** | Enables native MicroG/GmsCore Google Sign-In compatibility for Pdb after re-signing: original-certificate identity metadata, package visibility, account permissions and the bundled Play Services availability check. Requires an installed MicroG/gmsCore fork with a signed-in Google account; Google and Pdb server-side account checks still apply. |
| **Mock Pro (client-side)** | Forces Pdb's client-side pro predicate (isProUser -&gt; true) and the local ProStatus getters to true, and writes the app's mockIsProUser backdoor preference at startup. CLIENT-SIDE ONLY: premium-badge UI and client-gated perks change, but server-validated features (premium Soul filters, coins/boosts, type unlocks, some AI limits) still check the real subscription and can refuse. No real subscription is granted. |
| **Morphe settings** | Adds a native 'Morphe settings' row at the top of Pdb's Settings screen and a launcher long-press shortcut. The settings screen provides runtime switches, hidden app options, limit tools, Soul history, pause, backup/restore, diagnostics and About/Telegram. No floating button is added to Pdb's main/home screen. |
| **No profile-visitor limit** | Lifts Pdb's client-side cap of 3 profile-visitor views/card clicks per hour ('slow down' sheet). Switchable in Morphe settings (default off); client-side only — server-side premium Soul filters and paid budgets stay server-enforced. |
| **Relocate runtime MMKV copy** | Copies the bundled MMKV library to a fresh file name so a stale copy from another ABI can never be loaded (fixes an UnsatisfiedLinkError on emulator/device switches; no effect on a clean install). |
| **Remove ads** | Disables Pdb's ad SDK auto-initialisation providers and services (Google Mobile Ads, AppLovin, Vungle, Yandex, Unity Ads) and sets Pdb's own isADLibDisabled preference at startup. Does not alter account, push or billing. |
| **Show profile IDs on names** | Appends the numeric profile id (#1234567) after profile names in Soul cards, chat headers and lists, with compact verification/mod/pro badges. Switchable in Morphe settings (default on); UI decoration only. |
| **Soul history** | Records Soul profiles you see or like in a local on-device history, viewable from Morphe settings, so they survive the server's short feed window. Local only; the app's real vote request still runs and server-side limits are unchanged. |

---

## Pixel Studio (com.google.android.apps.pixel.creativeassistant)

**Supported versions:** `2.3.001.1014772875.01-release`

| Patch | Details |
|---|---|
| **Disable trackers** | Returns an already-completed future from Primes' Clearcut snapshot transmitter, drops the Apps Framework ClientLoggingBackend Clearcut log call, and disables LifeboatReceiver, preventing those metrics uploads and the separate primes_lifeboat process; switchable from Morphe settings at runtime. AiCore, accounts and model-delivery services are preserved. |
| **Enable external editing** | Forces Phenotype flag 45704442 true so ikf can enable the exported ExternalEditActivity integration. No other device or feature flag is changed. Verify the Google Photos / external-editor flow and AiCore model support on device. |
| **Enable on non-Pixel devices** | Marks the PIXEL_2024_EXPERIENCE manifest requirement optional and makes the single hfp.c() launch evaluator true on non-Pixel devices. The separate Pixel 2026 / midyear launcher-icon logic and all Phenotype flags are preserved. Pixel Studio 2.3 is Google's sunset build: the app intentionally replaces its image feed with the Open Gemini page, and the feed RPC rejects non-attested devices, so this enables launch and screenshot editing without restoring removed content or server access. |
| **Google Sign-In support** | Enables native GmsCore account compatibility, original-certificate metadata, package visibility and account permissions for Pixel Studio after re-signing, and accepts the installed MicroG services in the bundled Google Play services availability/signature checks. The GoogleAuth (AANG) fallback reads MicroG's account provider so the re-signed app can see the signed-in account. Google and Pixel Studio server-side account, device and feed checks still apply. |
| **Morphe settings** | Adds a long-press launcher shortcut opening Morphe Settings and patch information. No home-screen icon is added. Static compatibility changes remain built in; Google and Pixel Studio server-side checks still apply. |
| **Override Phenotype flags** | Overrides selected numeric Phenotype flag IDs in pma.a(package, flagId). Use comma-separated force-true and force-false lists; matching flags return Nwu.P and every other flag follows the stock implementation. Off by default; incorrect flags can break models or crash the app.<br><sub>Options: Force-true flag IDs, Force-false flag IDs</sub> |

---

## Pluralsight (com.pluralsight)

**Supported versions:** `2026.11.05`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Pluralsight's PairIP / Play licence verification (including its custom-trial re-check) so the app runs after Morphe re-signs it. Launch gate only — subscriptions and course access are validated by Pluralsight's servers. |
| **Disable tracker components** | Disables Heap's two auto-init ContentProviders (behavioural session recording) and sets the Firebase analytics collection opt-outs. FCM push and remote config are kept. |
| **Disable trackers** | No-ops Pluralsight's own Firebase Analytics event sink (pa1.a), so no usage event and no analytics user-id is sent. SDK components are disabled by 'Disable tracker components'. Mux video analytics is deliberately left alone (see the docs): it is reachable only through suspend wrappers. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |

---

## Runna (com.runbuddy.prod)

**Supported versions:** `8.63.0` `9.0.0` `9.1.0`

| Patch | Details |
|---|---|
| **Custom API response rewrites** | Rewrites fields in the API responses the app receives (plan locks, subscription state, catalogue flags) using `from\|to` pairs supplied in the runnaResponseRewrites option.<br><sub>Options: API response rewrites</sub> |
| **Custom Google Maps API key** | Replaces Runna's Google Maps API key with your own billing-enabled Google Cloud Maps SDK for Android key, restricted to package com.runbuddy.prod and the SHA-1 of the signing certificate this patched build uses. Without a matching key the map shows only the Google watermark after re-signing because the stock key is tied to Runna's certificate. Enter the key in the apiKey option; leave it empty to keep Runna's original key. Off by default.<br><sub>Options: Google Maps API key</sub> |
| **Custom app name** | Renames the Runna app on your home screen (Settings &gt; Apps) to the value of the runnaAppName option. Leave the option empty to keep the original name.<br><sub>Options: Custom launcher name</sub> |
| **Custom share-screen overlays** | Swaps the share-screen SVG overlays (gradient, Parkrun gradient, Running Day logo) for custom artwork. Set any of the shareGradient / shareParkrun / shareLogo / shareLogoMono options to a local file path; unset options keep the stock overlay.<br><sub>Options: Gradient overlay file, Parkrun gradient overlay file, Running Day logo file, +1 more</sub> |
| **Custom string overrides** | Swaps hardcoded strings in the Hermes bundle using a list of same-length replacements (`from\|to` per line) supplied in the runnaStringOverrides option.<br><sub>Options: String overrides</sub> |
| **Disable Expo OTA updates** | Stops the app from downloading a production JavaScript bundle over the patched one on every launch. Required by bundle patches so a later Expo update cannot replace the patched JavaScript, and removes a network round trip from each cold start. On by default. Turn it off in Morphe settings &gt; Performance. |
| **Disable Facebook app events** | Drops the purchase, product, push-open and profile events that Runna's JavaScript logs through the Facebook bridge; login keeps working. On by default. Turn it off in Morphe settings &gt; Privacy. |
| **Disable Firebase Analytics events** | Drops the analytics events, screen views and user properties that Runna's JavaScript logs through the Firebase bridge; push notifications keep working. On by default. Turn it off in Morphe settings &gt; Privacy. |
| **Disable Intercom event tracking** | Skips Intercom's analytics event logging while Help Center and Support conversations keep working. On by default. Turn it off in Morphe settings &gt; Privacy. |
| **Disable analytics components** | Disables Firebase AppMeasurement and the Sentry startup providers in the manifest (they run before Application.onCreate), switches off Facebook automatic app-event logging and adds the official Firebase analytics opt-out flags. Less cold-start work, no native analytics collection. Crash reporting through Sentry stops. |
| **Disable startup trackers** | Installs runtime switches for the five startup SDKs: Embrace (APM), Iterable (marketing), AppsFlyer (attribution), Mixpanel (analytics) and the Sentry bridge. All off by default — configure them in Morphe settings &gt; Startup trackers. |
| **Expert: script Morphe switches from adb** | EXPERT ONLY — lets adb set the Morphe switches (activity start extras or a shell-only broadcast), so every switch combination can be exercised on a real device. Remove before any release build. |
| **Extract native libraries (emulator support)** | Flips android:extractNativeLibs to true so the ARM-only libraries are unpacked to disk. Required to run Runna on x86_64 emulators with ARM translation (otherwise it dies at React startup with 'couldn't find DSO to load: libreactnative.so'). On real devices it only costs disk space. |
| **Fix Firebase (push after re-signing)** | Makes Firebase Installations (and therefore FCM push registration) work again by sending the original app certificate hash to Firebase instead of the re-signing certificate. Fixes the 403 on FirebaseInstallations registration. |
| **Morphe settings** | Adds a native Morphe settings entry (own launcher icon) with runtime privacy switches, recovery, backup/restore and diagnostics. Static compatibility changes remain built in. |
| **Neutralize JavaScript event trackers** | Points Runna's in-app JavaScript event uploader at a dead endpoint so app events never leave the device. The Snowplow endpoint is resolved at runtime and cannot be rewritten statically. Works as soon as you patch it in, with no switch. |
| **OpenStreetMap base map (no API key)** | Replaces Runna's blank Google base map with a keyless OpenStreetMap overlay with satellite, terrain and dark map styles, a directional user arrow with accuracy ring, route mirroring, pan/pinch/double-tap gestures and map style/recenter buttons. Useful after re-signing because Runna's Google Maps key is tied to its original certificate. No API key is needed. On by default; requires internet access for map tiles. |
| **Remove Expo dev tools** | Strips the leftover expo-development-client deep links (staging/dev/prod schemes) from the production app, so it no longer advertises itself as an Expo development client. |
| **Remove advertising identifier permissions** | Strips the AD_ID and ACCESS_ADSERVICES_* permissions from the manifest so Play services returns a zeroed advertising ID. Works as soon as you patch it in, with no switch. |
| **Runtime overlay colours (Morphe settings)** | Recolours Runna's share gradients, personal-best badges and other Skia SVG overlays from a Morphe settings table: pick a palette preset (or match the app theme) and optionally override colours per overlay, in Morphe settings → Appearance. Overlays stay stock when nothing is configured. |
| **Runtime theme colours (Morphe settings)** | Resolves the app's colour tokens from a Morphe settings table at every start: pick a preset (AMOLED, Nord, Rose, Neon, Ocean) or custom hex colours in Morphe settings → Appearance. Changes apply after an app restart. |
| **Suppress the TTS engine prompt** | Runna asks the user to install a text-to-speech engine when none is available. This patch makes the module report itself ready, so the modal never appears. Voice coaching stays silent on devices without a TTS engine. |
| **Unlock Premium** | Reports an active premium entitlement and unlocks plan weeks, share images and stickers on-device, and removes the join-Premium banners. Subscription management and restore purchases stay truthful. On by default. Turn it off in Morphe settings &gt; Premium. |

---

## Shima+ Dynamic Island (com.piyush.island)

**Supported versions:** `0.7.0` `0.5.1`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Disables Shima+'s PairIP licence/trial verification, restores the real Application class and removes the licence activity. |
| **Debloat** | Drops storage/Bluetooth permissions capped below minSdk 32 and disables the inert Google DataTransport components plus the exported baseline-profile install receiver. |
| **Disable trackers** | Adds the official analytics/Crashlytics collection opt-out flags, disables any Google measurement component and removes the install-referrer permission. Shima+ itself ships no telemetry SDK. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Shima+ ships no ad SDK or ad placement; this additionally disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services / install-referrer permissions so no advertising ID is exposed. |
| **Unlock Pro** | Unlocks Shima+ Pro locally: forces the 0.7.0 Pro state store to the lifetime plan (and the 0.5.1 pro_unlock membership tests to true). The signed purchase store and Google Play billing are left untouched.<br><sub>Options: Unlock Pro</sub> |

---

## Sider (ai.sider.ChatGPT.android)

**Supported versions:** `4.2.1` `4.1.0`

| Patch | Details |
|---|---|
| **Disable AWS analytics** | Stops Sider's AWS Amplify Clickstream analytics: skips Clickstream initialization and drops event recording, identity, global properties and flushes at the category; switchable from Morphe settings at runtime (restart after re-enabling). Chat, sign-in, push notifications and crash reporting are preserved. |
| **Disable Firebase analytics** | Stops Sider's Firebase Analytics event, user-property and screen-view reporting at the SDK dispatch point; switchable from Morphe settings at runtime. Chat, sign-in, push notifications and Crashlytics crash reporting are preserved. |
| **Disable push notifications** | Stops Sider's push registration: no FCM device token is fetched or registered with the server, and the app's notification channels are not created. Chat, sign-in and other features are unaffected. Switchable from Morphe settings at runtime. |
| **Disable trackers** | Stops Sider's AppsFlyer attribution: blocks SDK initialization and its event uploads without affecting other analytics pipelines; switchable from Morphe settings at runtime (restart after re-enabling). Chat, sign-in, push notifications and Crashlytics crash reporting are preserved. |
| **Google Sign-In support** | Enables native GmsCore sign-in compatibility for Sider after re-signing: original-certificate metadata, package visibility and account permissions. Both Credential Manager providers are intercepted and answered by the installed MicroG account UI using Sider's own OAuth client. Google and Sider server-side account checks still apply. |
| **Morphe settings** | Adds a long-press launcher shortcut opening Morphe Settings: telemetry controls plus patch information, styled with Sider's own theme. No home-screen icon is added. Static compatibility changes remain built in; Sider server-side subscriptions and quotas still apply. |
| **Strip ad identifiers** | Removes the advertising-ID, AdServices attribution and install-referrer permissions and their receivers from Sider. This is a static change: repatching is required to restore it. |
| **Suppress upgrade prompts** | Blocks the navigation events and direct intents that open Sider's upgrade/pricing screen (chat-settings, claw-membership, exhausted-quota, sidekick and direct upgrade-launch prompts); switchable from Morphe settings at runtime (AUTO/ON suppress, OFF allows). The Play purchase/restore flow on the account screen is untouched. |

---

## Skillshare (com.skillshare.Skillshare)

**Supported versions:** `5.5.0` `5.4.81`

| Patch | Details |
|---|---|
| **Disable Blueshift engagement SDK** | No-ops Blueshift's SDK initialisation, identification and event endpoints, so no campaign, push or in-app-message engagement data is sent. Off by default: Blueshift also drives rich push and the in-app inbox, so enabling this can stop in-app messages and inbox content from appearing. |
| **Disable trackers** | No-ops the crash-reporting (Sentry on builds that ship it), attribution (Singular), the app-owned analytics event sink and the Crashlytics user-identity custom keys, so no crash report, install-attribution or usage event is sent and no username or membership flag is attached to crash reports. Firebase push and install-ID are left intact. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | Skillshare ships no ad SDK or ad placement; this additionally disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services permissions so no advertising ID is exposed. |
| **Unlock premium (client-side)** | Forces the app's client-side entitlement flags (isMember → true, isLocked → false) so premium badges, paywall CTAs and locked-lesson chrome are gone and every lesson row is playable/downloadable in the UI. Honestly: the video stream itself is served by Skillshare's backend, so premium lessons may still fail to play — that is a server-side check. |

---

## Stamina (com.shuowang.stamina)

**Supported versions:** `1.24.2`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Stamina's PairIP / Play licence verification so the app runs after Morphe re-signs it. Restores the real Application class (com.shuowang.stamina.MainApplication). |
| **Debloat unused components** | Disables the unused Amazon IAP fallback receiver/activity bundled by RevenueCat and drops the unused SYSTEM_ALERT_WINDOW permission. Keeps DETECT_SCREEN_CAPTURE because expo-screen-capture requires it at startup. |
| **Disable trackers** | Disables Facebook auto app events, manual event logging and advertiser-ID collection, neutralises PostHog session replay and points PostHog at a closed host, removes advertising-ID/AdServices/install-referrer permissions, and freezes Expo OTA updates so a later EAS update cannot replace the patched bundle or config. |
| **Morphe settings** | Adds the native-themed Morphe settings screen opened from the launcher long-press shortcut, with Telegram updates, pause, backup/restore and diagnostics. |

---

## Strava (com.strava)

**Supported versions:** `486.9` `486.11` `490.15` `494.14`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Replaces standard dark mode with pure black backgrounds on OLED/AMOLED screens — saves battery and looks cleaner at night. The dark surface colors (#141413 / #21211f / #43423f) are remapped to a black ladder; light mode is untouched. |
| **Custom app name** | Renames the Strava app on your home screen (Settings &gt; Apps) to the value of the stravaAppName option. Leave the option empty to keep the original name.<br><sub>Options: Custom launcher name</sub> |
| **Export Strava's internal tools** | Makes Strava's own debug and diagnostic screens startable from outside the app: Network log, Network settings, Analytics cache, Map settings, feature switches, language switch and the other internal tools. |
| **Extract native libraries (emulator support)** | Flips android:extractNativeLibs to true so the ARM-only libraries are unpacked to disk. Required to run Strava on x86_64 emulators with ARM translation (otherwise it dies at startup with 'couldn't find DSO to load'). On real devices it only costs disk space. |
| **Feature switch overrides** | Lets Morphe settings override Strava's own feature switches. Without this, anything written into Strava's preferences is overwritten by its server sync, so the switch panel and the internal-tools unlock cannot stick. |
| **Feature switches (Morphe settings)** | Lists Strava's own feature switches with their shipped names and descriptions. Turn one on to expose a feature the app ships behind a server flag, or turn one off to remove one, in Morphe Settings. Overrides win over anything the server sends. |
| **Google Sign-In support** | Enables native MicroG/GmsCore Google Sign-In compatibility for Strava after re-signing: original-certificate identity metadata, package visibility, account permissions and bundled Play Services availability checks. Requires an installed MicroG/gmsCore fork with a signed-in Google account; Google and Strava server-side account checks still apply. |
| **Morphe Settings resources** | Registers the Morphe Settings activity and bundles its resources so the custom settings menu integrates into the Strava UI; also applies the accent color.<br><sub>Options: Accent color, Export SuperUser debug console, Unlock share overlay designs</sub> |
| **Morphe settings screen** | Adds a dedicated 'Morphe Settings' menu at the top of the app Settings to toggle patch features on or off — theme mode switching, patch toggles and patch info. Accent color is a build-time option. |
| **Remove telemetry** | Blocks hidden background tracking: strips Sentry, Embrace, Facebook and Snowplow analytics, disables Firebase analytics, empties the advertising ID and suppresses the local analytics-event cache — better privacy and less background data. Push notifications keep working; the first-party Strava network sender remains active. |
| **Remove upsells &amp; promos** | Hides subscription banners, upgrade pop-ups, promo cards and feed clutter. Covers Strava's server-driven modular promos (matched by shape so new server types stay covered), the subscription bottom-sheet upsells and the dedicated upsell screens (Year in Sport 2026, Best Efforts Data Peek, Device Connect). Runtime toggles in Morphe Settings; the Settings Subscriptions section is stripped. |
| **Show Strava's internal tools** | Opens Strava's own debug and diagnostic screens: the HTTP network log, the analytics-event cache (browse, filter and export), network endpoint and canary overrides, map diagnostics, a 24-language in-app language switch, and the feature-switch editor. Reachable from Morphe Settings or with `adb shell am start`. |
| **Unlock Premium** | Unlocks paid Strava Subscriber features — training analysis, advanced stats and the subscriber surfaces — by spoofing the PAID subscription state with a far-future expiry. Also re-enables password login after OTP. |

---

## VPN by Google (com.google.android.apps.privacy.wildlife)

**Supported versions:** `2026.12.12.1042813214.0-release`

| Patch | Details |
|---|---|
| **Allow client eligibility UI bypass** | Experimental client-UI-only override for VPN by Google: lets the app attempt provisioning even when cached/server account eligibility says the account is not allowed. It does not unlock or guarantee the VPN service; Google account/location eligibility, Play Integrity attestation and PPN provisioning remain server-validated. Off by default. |
| **Debloat manifest** | Disables the exported Compose preview activity, the hidden debug flags editor, the AppDoctor diagnostic receiver, WorkManager diagnostics receiver and the generated remotecallback relay in the manifest. Keeps the VPN service, tile, notifications, settings and account providers. |
| **Disable trackers** | Stops Cobalt event logs, Westworld engagement/UI telemetry, OneGoogle Streamz metrics, the app's Clearcut event logger and Primes metric transmission in VPN by Google, and disables the Primes lifeboat receiver and HTTP telemetry metadata. VPN provisioning, account eligibility and Play Integrity checks are untouched and still server-validated. |
| **Google Sign-In support** | Enables native MicroG/GmsCore Google Sign-In compatibility for VPN by Google after re-signing: original-certificate identity metadata, package visibility, account permissions and bundled Play Services availability checks. Requires an installed MicroG/gmsCore fork with a signed-in Google account; Google account eligibility, Play Integrity and VPN provisioning checks still apply. |
| **Morphe settings** | Adds a Morphe settings menu with recovery, backup/restore, telemetry controls and the Telegram updates link, reachable from a bottom-right Morphe 'M' FAB on VPN's settings screen and a launcher shortcut. Also adds a 'VPN by Google' launcher alias for the app's own settings screen because the stock app has no launcher icon. |
| **Non-Google device compatibility** | Makes VPN by Google cooperate on non-Pixel/non-Google devices: forces the Pixel VPN device flag query true, allows VPN on mobile networks instead of the carrier-config default, adds an optional country-level wider IP region request, uses AOSP system VPN settings when the Pixel Settings activities are missing, and safely handles the missing Google AdvancedVpnContentProvider calls. Google account eligibility, Play Integrity and VPN provisioning remain server-validated. |

---

## We Love Deals (com.thina.welovedeals)

**Supported versions:** `1.2.0`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables We Love Deals' PairIP / Play licence verification (including its custom-trial re-check) so the app runs after Morphe re-signs it. Launch gate only — the Flutter deals logic and any server-side checks are untouched. |
| **Morphe settings** | Adds a native-themed Morphe settings menu opened from the launcher icon long-press shortcut, plus a bottom-right Morphe 'M' FAB on native settings screens. |
| **Remove ads** | We Love Deals ships no ad SDK, no ad placement and no advertising permission. This only disables any ad-SDK auto-init provider for future builds and removes the vestigial Play-licence permission. |
| **Unlock premium** | Forces User.has_active_subscription to true in the Dart AOT snapshot (both JSON parse sites), the flag every premium gate branches on, and NOPs the redeem paywall's own branch (tbnz on the gate bool at 0x58eea0) so the redeem flow always runs. Vendor-issued redemption codes and anything the backend re-validates stay server-gated. |

---

## Universal

| Patch | Details |
|---|---|
| **Block Play Store updates** | Detaches the app from Play Store updates by setting the manifest versionCode to Int.MAX_VALUE (2147483647). Rewrites in-app PackageInfo.versionCode field reads and getLongVersionCode() calls to return the original version code (preserving versionCodeMajor in the upper 32 bits of long reads) so in-app version checks keep working. Incompatible with later downgrades or stock updates and with root-mount setups; off by default because it changes install/update behaviour. |
| **Disable PairIP license check** | Disables PairIP license verification, VM checks, and repeated background checks. |
| **Disable root checks (RootBeer)** | Forces the RootBeer library's detection methods to report a non-rooted device, for apps that use it to refuse to run. Only affects RootBeer; app-specific root checks are not covered. |
| **Fix Firebase after re-signing** | Fixes Firebase services (push notifications, Remote Config, Firebase Auth) that break after Morphe re-signs the app with a different certificate. Apply with Original app certificate patch — no other config needed. |
| **GmsCore support (MicroG)** | Routes Google Play Services calls through MicroG instead of real GPS. Works for: Google apps (YouTube, Maps, News, Photos) and third-party apps using classic Google Sign-In (Android 13 and below). Does not work for: Android 14+ Credential Manager sign-in (most modern third-party apps), Play Integrity / SafetyNet checks, or apps with custom auth. Requires MicroG RE installed. Apply with Original app certificate patch.<br><sub>Options: MicroG package name, Main activity class (optional), Custom package name (optional)</sub> |
| **Override certificate pinning** | Trusts user-installed certificate authorities and disables declarative pin-set enforcement, so a debugging proxy can intercept HTTPS traffic. Covers network-security-config pinning only; in-code pinning (e.g. OkHttp CertificatePinner) needs its own patch. Normal TLS validation is otherwise unchanged. |
| **Provide Original app certificate** | Automatically reads the signing certificate from the APK you are patching — no original app installed or file provided needed. Only fill the options below if you are patching an APK that was already re-signed (e.g. a previously patched build): in that case point to the original APK file, or enter the certificate manually.<br><sub>Options: Path to original APK (if uninstalled), Certificate SHA-1 (manual), Certificate SHA-256 (manual), +1 more</sub> |
| **Remove privacy-sensitive permissions** | Strips selected capability permissions (notifications, camera, microphone, media/storage, location, contacts, calendar, nearby devices, sensors, installed-apps visibility) from the app's manifest. Off by default — disabling a permission the app needs breaks the feature that uses it.<br><sub>Options: Notifications, Camera, Microphone, +7 more</sub> |
| **Spoof Widevine / DRM level** | Reports Widevine L1 (hardware DRM) to apps that check DRM level locally. Useful for apps that refuse to play HD/4K content on L3 devices or after re-signing. Does not bypass server-side DRM - Netflix, Disney+ and similar are not affected.<br><sub>Options: Widevine security level to report, HDCP level to report</sub> |
| **Spoof app signature** | Makes the app think its signing certificate is unchanged after Morphe re-signs it. Useful when an app crashes or shows a tamper warning because it checks its own certificate. Does not bypass Play Integrity / SafetyNet hardware attestation. Apply with Original app certificate patch.<br><sub>Options: Package name override (optional)</sub> |
| **Spoof install source** | Makes the app think it was installed from a specific store (default: Google Play). Useful when an app blocks features or shows errors because it detects it was not installed from the Play Store. Only affects what the app itself sees - does not change the real system install record.<br><sub>Options: Store to impersonate</sub> |
