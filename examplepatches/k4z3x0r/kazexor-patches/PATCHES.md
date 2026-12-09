# Patches

> Generated from `patches-list.json` — **v1.80.0** (`main`) · **2385 patches** across **51 apps** · back to [README](README.md)

---

## 1.1.1.1 (com.cloudflare.onedotonedotonedotone)

<img src="https://publicmetadata.co.uk/com.cloudflare.onedotonedotonedotone" width="48" height="48" alt="">

**Supported versions:** `6.38.12` `6.38.11`

| Patch | Details |
|---|---|
| **1.1.1.1 X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, Recents Privacy Curtain &amp; OLED Night Dimmer) with zaxor-1111://settings deep link. |
| **AMOLED dark comfort &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection screen overlay (0–65%). |
| **Change package name (Side-by-side clone)** | Installs 1.1.1.1 X0R alongside official 1.1.1.1 by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of 1.1.1.1.<br><sub>Options: Custom app name</sub> |
| **Disable analytics &amp; telemetry** | Two-layer zero-R8 guard stopping AnalyticsService and Firebase measurement callbacks while preserving DNS/WARP functionality and SSL pinning integrity. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate for smooth navigation. |
| **Keep screen awake** | Keeps the screen awake while viewing live DNS/WARP connection diagnostics. |
| **Recents privacy curtain (FLAG_SECURE)** | Hides VPN endpoints, DNS logs, and IP diagnostic details from Android Recents thumbnails. Toggleable live in the X0R Hub. |

---

## Alight Motion (com.alightcreative.motion)

<img src="https://publicmetadata.co.uk/com.alightcreative.motion" width="48" height="48" alt="">

**Supported versions:** `5.0.273.1028425` `5.0.270.1002578`

| Patch | Details |
|---|---|
| **Clean workspace &amp; promo clutter** | Live-toggleable UI filter hiding distracting tutorial and promotional nag cards (Pro/Subscription/License/Watermark/PairIP bypasses strictly EXCLUDED). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Alight Motion X0R installs side-by-side alongside stock Alight Motion.<br><sub>Options: Clone package name (blank = com.alightcreative.motion.x0r), Custom app name</sub> |
| **Disable ads &amp; mediation SDKs** | Strips Advertising ID / Privacy Sandbox permissions and live-toggleably blocks AdMob, AppLovin, and IronSource ad SDK initialization without touching paid entitlements. |
| **Disable analytics &amp; telemetry** | Disables Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly via manifest opt-out flags and live-toggleable SDK guards. |
| **Disable screenshot detection** | Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and live-toggleably guards screen-capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R control pill and redacted CrashGuard Safe Mode diagnostics. |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents shield concealing private media projects in Android Recents. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into Alight Motion via zaxor-alightmotion://settings and floating X0R pill. |

---

## Brave Beta (com.brave.browser_beta)

<img src="https://publicmetadata.co.uk/com.brave.browser_beta" width="48" height="48" alt="">

**Supported versions:** `1.102.64`

| Patch | Details |
|---|---|
| **AMOLED black theme** | Live-toggleable dark-mode color remapper turning charcoal browser surfaces into true #000000 AMOLED black and #0C0C0E elevated cards while keeping light themes &amp; accents intact (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Allow incognito screenshots** | Opt-in structural removal of FLAG_SECURE (0x2000) restrictions on Incognito tabs so screenshots and recents previews work in Incognito mode (GPL-3.0 credit: beepboopmachine/brave-patches). |
| **Auto-hide toolbar with accessibility** | Allows the address bar to auto-hide on scroll even when an Android accessibility service is active (GPL-3.0 credit: zimza1abim/kanye-morphe-patches). |
| **Block motion sensors** | Live-toggleable neutralization of PlatformSensorProvider.hasSensorType and PlatformSensor.create to prevent accelerometer/gyroscope browser fingerprinting (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Block popups &amp; rating dialogs** | Live-toggleable suppression of Rate Brave surveys, ad-free callouts, and Open-in-Brave promotional dialogs (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Block telemetry &amp; crash uploads** | Live-toggleable disabling of Brave P3A and usage-stats reporting via LocalStatePrefs, plus stripping Play install referrer and disabling Chrome minidump crash upload services (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Brave NTP four-column tiles** | Keeps pinned and most-visited New Tab tiles in a four-column downward grid even when a New Tab background image is enabled (GPL-3.0 credit: dh6k/morphe-patches). |
| **Brave privacy permissions** | Removes advertising attribution, promoted notifications, unused XR/AR hardware, and partner extras permissions from AndroidManifest.xml while preserving safe core permissions (GPL-3.0 credit: kveld9/kveld-morphe-patches).<br><sub>Options: Strip advertising attribution, Strip promoted notifications, Strip unused XR/AR hardware tracking, +4 more</sub> |
| **Clean New Tab Page** | Live-toggleable PrefService filter suppressing sponsored wallpapers, Brave Stats, sponsored tiles, and Brave News clutter on the New Tab Page (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, FileProvider/ContentProvider authorities, and launcher label so Brave X0R installs side-by-side alongside stock Brave without conflicts.<br><sub>Options: Clone package name (blank = auto &lt;pkg&gt;.x0r), Custom app name</sub> |
| **Close tab in group order** | Live-toggleable pre-selection of the previous tab in the same tab group when closing the active tab (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Disable sponsored NTP &amp; Rewards ads** | Live-toggleable blocking of sponsored new-tab takeover wallpapers and Brave Rewards signup ad popups (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Floating X0R pill &amp; CrashGuard** | Adds a draggable non-blocking floating X0R Hub pill on Brave activities and redacted CrashGuard Safe Mode crash diagnostics. |
| **Force max refresh rate** | Live-toggleable display mode selector forcing Chromium WindowAndroid to run at your screen's highest native-resolution refresh rate (90/120/144Hz) (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Keep all tabs loaded** | Live-toggleable prevention of Brave opening a blank NTP over your active tab after background inactivity (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **OLED comfort dimmer &amp; Keep awake** | Live-toggleable adjustable warm OLED eye-comfort tint dimmer (0–65%) and optional Keep Screen Awake while reading articles. |
| **Privacy recents shield** | Live-toggleable FLAG_SECURE privacy shield hiding Brave thumbnails in the Android Recents task switcher. |
| **Settings menu** | Adds the Aurora X0R v4.0 'Brave X0R' control hub (96 global languages + 9 RTL + Support Center + Quick Profiles + JSON Backup) accessible via Floating X0R Pill, dynamic launcher shortcut, and zaxor-brave://settings deep link.<br><sub>Options: Default settings language</sub> |
| **Skip welcome &amp; onboarding screens** | Live-toggleable bypass of first-run welcome, search engine choice, and onboarding screens on fresh installs (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Startup performance optimization** | Eliminates unused OEM/carrier partner startup I/O, ThreadPool waits, and 10s timeouts in PartnerBrowserCustomizations while draining callbacks immediately (GPL-3.0 credit: dh6k/morphe-patches). |
| **Stop background sync wakeups** | Live-toggleable disabling of Chromium background sync launch tasks when Brave is idle (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Stop promo notifications** | Live-toggleable block on Chromium tips scheduler, Brave Rewards onboarding reminders, and retention marketing notification publishers (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Stop text sharing with system** | Live-toggleable block on Chromium OnscreenContentProvider.shouldCapture so page text is never streamed to Android's ContentCapture service (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Strip menu &amp; settings bloat** | Live-toggleable removal of Brave Wallet, Leo AI, Rewards, News, and VPN rows from the 3-dot page menu and Settings screen using D8-safe hooks (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Strip tracking parameters** | Live-toggleable removal of marketing, analytics, and ad tracking query parameters (utm_*, fbclid, gclid, igsh, si, etc.) from copied and shared links while preserving OAuth/login URLs (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Turn off Brave News** | Live-toggleable Brave News policy disable removing the Brave News feed from New Tab, settings, and feed startup (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |

---

## Brave Browser (com.brave.browser)

<img src="https://publicmetadata.co.uk/com.brave.browser" width="48" height="48" alt="">

**Supported versions:** `1.100.62`

| Patch | Details |
|---|---|
| **AMOLED black theme** | Live-toggleable dark-mode color remapper turning charcoal browser surfaces into true #000000 AMOLED black and #0C0C0E elevated cards while keeping light themes &amp; accents intact (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Allow incognito screenshots** | Opt-in structural removal of FLAG_SECURE (0x2000) restrictions on Incognito tabs so screenshots and recents previews work in Incognito mode (GPL-3.0 credit: beepboopmachine/brave-patches). |
| **Auto-hide toolbar with accessibility** | Allows the address bar to auto-hide on scroll even when an Android accessibility service is active (GPL-3.0 credit: zimza1abim/kanye-morphe-patches). |
| **Block motion sensors** | Live-toggleable neutralization of PlatformSensorProvider.hasSensorType and PlatformSensor.create to prevent accelerometer/gyroscope browser fingerprinting (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Block popups &amp; rating dialogs** | Live-toggleable suppression of Rate Brave surveys, ad-free callouts, and Open-in-Brave promotional dialogs (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Block telemetry &amp; crash uploads** | Live-toggleable disabling of Brave P3A and usage-stats reporting via LocalStatePrefs, plus stripping Play install referrer and disabling Chrome minidump crash upload services (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Brave NTP four-column tiles** | Keeps pinned and most-visited New Tab tiles in a four-column downward grid even when a New Tab background image is enabled (GPL-3.0 credit: dh6k/morphe-patches). |
| **Brave privacy permissions** | Removes advertising attribution, promoted notifications, unused XR/AR hardware, and partner extras permissions from AndroidManifest.xml while preserving safe core permissions (GPL-3.0 credit: kveld9/kveld-morphe-patches).<br><sub>Options: Strip advertising attribution, Strip promoted notifications, Strip unused XR/AR hardware tracking, +4 more</sub> |
| **Clean New Tab Page** | Live-toggleable PrefService filter suppressing sponsored wallpapers, Brave Stats, sponsored tiles, and Brave News clutter on the New Tab Page (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, FileProvider/ContentProvider authorities, and launcher label so Brave X0R installs side-by-side alongside stock Brave without conflicts.<br><sub>Options: Clone package name (blank = auto &lt;pkg&gt;.x0r), Custom app name</sub> |
| **Close tab in group order** | Live-toggleable pre-selection of the previous tab in the same tab group when closing the active tab (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Disable sponsored NTP &amp; Rewards ads** | Live-toggleable blocking of sponsored new-tab takeover wallpapers and Brave Rewards signup ad popups (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Floating X0R pill &amp; CrashGuard** | Adds a draggable non-blocking floating X0R Hub pill on Brave activities and redacted CrashGuard Safe Mode crash diagnostics. |
| **Force max refresh rate** | Live-toggleable display mode selector forcing Chromium WindowAndroid to run at your screen's highest native-resolution refresh rate (90/120/144Hz) (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Keep all tabs loaded** | Live-toggleable prevention of Brave opening a blank NTP over your active tab after background inactivity (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **OLED comfort dimmer &amp; Keep awake** | Live-toggleable adjustable warm OLED eye-comfort tint dimmer (0–65%) and optional Keep Screen Awake while reading articles. |
| **Privacy recents shield** | Live-toggleable FLAG_SECURE privacy shield hiding Brave thumbnails in the Android Recents task switcher. |
| **Settings menu** | Adds the Aurora X0R v4.0 'Brave X0R' control hub (96 global languages + 9 RTL + Support Center + Quick Profiles + JSON Backup) accessible via Floating X0R Pill, dynamic launcher shortcut, and zaxor-brave://settings deep link.<br><sub>Options: Default settings language</sub> |
| **Skip welcome &amp; onboarding screens** | Live-toggleable bypass of first-run welcome, search engine choice, and onboarding screens on fresh installs (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Startup performance optimization** | Eliminates unused OEM/carrier partner startup I/O, ThreadPool waits, and 10s timeouts in PartnerBrowserCustomizations while draining callbacks immediately (GPL-3.0 credit: dh6k/morphe-patches). |
| **Stop background sync wakeups** | Live-toggleable disabling of Chromium background sync launch tasks when Brave is idle (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Stop promo notifications** | Live-toggleable block on Chromium tips scheduler, Brave Rewards onboarding reminders, and retention marketing notification publishers (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Stop text sharing with system** | Live-toggleable block on Chromium OnscreenContentProvider.shouldCapture so page text is never streamed to Android's ContentCapture service (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Strip menu &amp; settings bloat** | Live-toggleable removal of Brave Wallet, Leo AI, Rewards, News, and VPN rows from the 3-dot page menu and Settings screen using D8-safe hooks (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Strip tracking parameters** | Live-toggleable removal of marketing, analytics, and ad tracking query parameters (utm_*, fbclid, gclid, igsh, si, etc.) from copied and shared links while preserving OAuth/login URLs (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Turn off Brave News** | Live-toggleable Brave News policy disable removing the Brave News feed from New Tab, settings, and feed startup (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |

---

## Brave Nightly (com.brave.browser_nightly)

<img src="https://publicmetadata.co.uk/com.brave.browser_nightly" width="48" height="48" alt="">

**Supported versions:** `1.103.19`

| Patch | Details |
|---|---|
| **AMOLED black theme** | Live-toggleable dark-mode color remapper turning charcoal browser surfaces into true #000000 AMOLED black and #0C0C0E elevated cards while keeping light themes &amp; accents intact (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Allow incognito screenshots** | Opt-in structural removal of FLAG_SECURE (0x2000) restrictions on Incognito tabs so screenshots and recents previews work in Incognito mode (GPL-3.0 credit: beepboopmachine/brave-patches). |
| **Auto-hide toolbar with accessibility** | Allows the address bar to auto-hide on scroll even when an Android accessibility service is active (GPL-3.0 credit: zimza1abim/kanye-morphe-patches). |
| **Block motion sensors** | Live-toggleable neutralization of PlatformSensorProvider.hasSensorType and PlatformSensor.create to prevent accelerometer/gyroscope browser fingerprinting (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Block popups &amp; rating dialogs** | Live-toggleable suppression of Rate Brave surveys, ad-free callouts, and Open-in-Brave promotional dialogs (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Block telemetry &amp; crash uploads** | Live-toggleable disabling of Brave P3A and usage-stats reporting via LocalStatePrefs, plus stripping Play install referrer and disabling Chrome minidump crash upload services (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Brave NTP four-column tiles** | Keeps pinned and most-visited New Tab tiles in a four-column downward grid even when a New Tab background image is enabled (GPL-3.0 credit: dh6k/morphe-patches). |
| **Brave privacy permissions** | Removes advertising attribution, promoted notifications, unused XR/AR hardware, and partner extras permissions from AndroidManifest.xml while preserving safe core permissions (GPL-3.0 credit: kveld9/kveld-morphe-patches).<br><sub>Options: Strip advertising attribution, Strip promoted notifications, Strip unused XR/AR hardware tracking, +4 more</sub> |
| **Clean New Tab Page** | Live-toggleable PrefService filter suppressing sponsored wallpapers, Brave Stats, sponsored tiles, and Brave News clutter on the New Tab Page (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, FileProvider/ContentProvider authorities, and launcher label so Brave X0R installs side-by-side alongside stock Brave without conflicts.<br><sub>Options: Clone package name (blank = auto &lt;pkg&gt;.x0r), Custom app name</sub> |
| **Close tab in group order** | Live-toggleable pre-selection of the previous tab in the same tab group when closing the active tab (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Disable sponsored NTP &amp; Rewards ads** | Live-toggleable blocking of sponsored new-tab takeover wallpapers and Brave Rewards signup ad popups (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Floating X0R pill &amp; CrashGuard** | Adds a draggable non-blocking floating X0R Hub pill on Brave activities and redacted CrashGuard Safe Mode crash diagnostics. |
| **Force max refresh rate** | Live-toggleable display mode selector forcing Chromium WindowAndroid to run at your screen's highest native-resolution refresh rate (90/120/144Hz) (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Keep all tabs loaded** | Live-toggleable prevention of Brave opening a blank NTP over your active tab after background inactivity (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **OLED comfort dimmer &amp; Keep awake** | Live-toggleable adjustable warm OLED eye-comfort tint dimmer (0–65%) and optional Keep Screen Awake while reading articles. |
| **Privacy recents shield** | Live-toggleable FLAG_SECURE privacy shield hiding Brave thumbnails in the Android Recents task switcher. |
| **Settings menu** | Adds the Aurora X0R v4.0 'Brave X0R' control hub (96 global languages + 9 RTL + Support Center + Quick Profiles + JSON Backup) accessible via Floating X0R Pill, dynamic launcher shortcut, and zaxor-brave://settings deep link.<br><sub>Options: Default settings language</sub> |
| **Skip welcome &amp; onboarding screens** | Live-toggleable bypass of first-run welcome, search engine choice, and onboarding screens on fresh installs (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Startup performance optimization** | Eliminates unused OEM/carrier partner startup I/O, ThreadPool waits, and 10s timeouts in PartnerBrowserCustomizations while draining callbacks immediately (GPL-3.0 credit: dh6k/morphe-patches). |
| **Stop background sync wakeups** | Live-toggleable disabling of Chromium background sync launch tasks when Brave is idle (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Stop promo notifications** | Live-toggleable block on Chromium tips scheduler, Brave Rewards onboarding reminders, and retention marketing notification publishers (GPL-3.0 credit: kveld9/kveld-morphe-patches, heval99/Heval-Morphe-Patches). |
| **Stop text sharing with system** | Live-toggleable block on Chromium OnscreenContentProvider.shouldCapture so page text is never streamed to Android's ContentCapture service (GPL-3.0 credit: kveld9/kveld-morphe-patches). |
| **Strip menu &amp; settings bloat** | Live-toggleable removal of Brave Wallet, Leo AI, Rewards, News, and VPN rows from the 3-dot page menu and Settings screen using D8-safe hooks (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Strip tracking parameters** | Live-toggleable removal of marketing, analytics, and ad tracking query parameters (utm_*, fbclid, gclid, igsh, si, etc.) from copied and shared links while preserving OAuth/login URLs (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |
| **Turn off Brave News** | Live-toggleable Brave News policy disable removing the Brave News feed from New Tab, settings, and feed startup (GPL-3.0 credit: heval99/Heval-Morphe-Patches). |

---

## CamScanner (com.intsig.camscanner)

<img src="https://publicmetadata.co.uk/com.intsig.camscanner" width="48" height="48" alt="">

**Supported versions:** `7.29.6.2611250000` `7.27.0.2609220000` `7.24.5.2608200000`

| Patch | Details |
|---|---|
| **CamScanner X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, Recents Privacy Curtain &amp; OLED Night Dimmer) with floating X0R pill and zaxor-camscanner://settings deep link. |
| **Change package name (Side-by-side clone)** | Installs CamScanner X0R alongside official CamScanner by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of CamScanner.<br><sub>Options: Custom app name</sub> |
| **Disable ads** | Short-circuits AppInterceptor, PositionInterceptor, ItemHolderInterceptor, and SourceInterceptor cleanly without hardcoded R8 method names. Toggleable live in the X0R Hub. |
| **Disable notification prompts** | Opt-in patch removing POST_NOTIFICATIONS permission to silence promotional reminders. |
| **Disable telemetry &amp; LogAgent** | Guards both LogAgent.Init() and LogAgent.record() to block analytics safely without triggering uninitialized-LogAgent main-looper crashes on v7.29+, plus strips AD_ID/AdServices permissions. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate for smooth document browsing. |
| **Keep screen awake while scanning** | Keeps the screen awake during multi-page scanning sessions. Toggleable live in the X0R Hub. |
| **OLED Night Dimmer** | Adds an adjustable warm amber eye-protection screen overlay (0–65%) inside the CamScanner X0R Hub. |
| **Recents privacy curtain (FLAG_SECURE)** | Protects scanned IDs, contracts, and private documents from Android Recents preview thumbnails. Toggleable live in the X0R Hub. |

---

## Candy Crush Saga (com.king.candycrushsaga)

<img src="https://publicmetadata.co.uk/com.king.candycrushsaga" width="48" height="48" alt="">

**Supported versions:** `1.342.1.1` `1.341.2.1` `1.340.0.1`

| Patch | Details |
|---|---|
| **Candy Crush X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, OLED Night Dimmer &amp; hook diagnostics) plus clean King RPC response interception. |
| **Change package name (Side-by-side clone)** | Installs Candy Crush X0R alongside official Candy Crush Saga by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Candy Crush Saga.<br><sub>Options: Custom app name</sub> |
| **Disable events** | Opt-in toggle turning off limited-time events such as races, quests, and leagues. Toggleable live in the X0R Hub. |
| **Disable notifications** | Stops game reminders and removes the POST_NOTIFICATIONS permission prompt. Toggleable live in the X0R Hub. |
| **Disable tracking** | Stops AppsFlyer, Braze, Firebase Analytics, and Google measurement from collecting data and removes advertising ID / install referrer permissions. |
| **Hide ads** | Stops ad networks from starting and cleanly declines interstitial and rewarded ad loads without hanging the game engine. Toggleable live in the X0R Hub. |
| **OLED Night Dimmer** | Adds an adjustable warm amber eye-protection screen dimmer (0–65%) inside the Candy Crush X0R Hub. |
| **Parked app for Android Auto** | Lists Candy Crush Saga on Android Auto while parked (Android 15+ with Unknown Sources enabled in Android Auto developer settings). |
| **Remove ad offers** | Removes offers to watch an ad for extra moves, lives, or boosters via clean King RPC config filtering. Toggleable live in the X0R Hub. |
| **Remove offer pop-ups** | Removes pop-ups selling bundles, passes, piggy banks, and limited-time offers. Toggleable live in the X0R Hub. |
| **Remove rating prompts** | Removes prompts asking to rate Candy Crush Saga after completing a level. Toggleable live in the X0R Hub. |

---

## CapCut (com.lemon.lvoverseas)

<img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="48" height="48" alt="">

**Supported versions:** `20.5.0` `20.3.0` `20.0.0`

| Patch | Details |
|---|---|
| **120Hz / adaptive high refresh rate** | Requests the highest supported display refresh rate mode (90/120/144Hz) for ultra-fluid timeline scrubbing. |
| **AMOLED pure black editor canvas** | Forces pure #000000 OLED window, status bar, and navigation bar chrome across dark editor screens. |
| **Accidental-exit editor back guard** | Installs double-back protection inside Editor and Export screens (API 33+ OnBackInvokedCallback) preventing accidental exits or aborted renders. |
| **Allow functional network hosts** | Allowlists official capcutapi.com, ibyteimg.com, and tiktokcdn-us.com domains inside Helios ValidDomainManager to prevent false HTTP 410 drops (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches). |
| **Audio preview loudness monitor** | Applies session-local Android LoudnessEnhancer (0 to +900 mB) for monitoring quiet speech without modifying exported audio gain. |
| **Auto draft metadata checkpoint before export** | Captures a fast local draft metadata JSON checkpoint in private app storage immediately before export starts to protect against mid-render crashes. |
| **Auto-pause preview on app background** | Dispatches clean media pause and releases loudness boost when switching away from CapCut. |
| **Auto-snapshot draft metadata backups** | Creates rolling (max 5) non-root metadata ZIP snapshots on editor exit (throttled every 30 min) so draft manifests stay recoverable. |
| **Auto-trim temp cache on background** | Automatically trims temporary preview/thumbnail caches when exiting to background above threshold (512 MB default) while strictly protecting Projects/ drafts. |
| **B&amp;W luminance contrast check mode** | Applies a hardware-accelerated grayscale filter inside Editor and Preview screens to inspect exposure balance and luminance contrast (never baked into exports). |
| **Biometric &amp; PBKDF2 PIN App Lock** | Protects private CapCut drafts with Android BiometricPrompt + salted 100k PBKDF2-HMAC-SHA256 PIN and exponential lockout. |
| **Block telemetry &amp; trackers** | Strips ad/attribution permissions, disables ad/tracking components (strictly preserving TicketGuardProvider, BDInstallProvider, push &amp; widgets), and runtime-toggleably neutralizes AppMeasurement, AppsFlyer, AppLog, APM/Slardar, Reporter, TempStatics, Gecko, Pitaya (onEvent only), BDTuring, and UserGrowth (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches &amp; kveld9/kveld-extra-morphe-patches). |
| **Bluetooth A2DP latency awareness badge** | Detects active Bluetooth A2DP headphones when entering Editor and alerts about ~100-250ms audio sync latency. |
| **Bypass Effects Region Restriction** | Restores effects, transitions, and templates blocked by the region check. |
| **Bypass GeoBlock Region Restriction** | Forces CapCut GeoBlock config lists (cert, dock, entrance, page, scheme) to empty so region-blocked surfaces stay enabled. Server-refused content may still fail to load. |
| **Change package name (Side-by-side install)** | Renames CapCut's package ID, custom permissions, and ContentProvider authorities so CapCut X0R installs cleanly alongside stock CapCut (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches).<br><sub>Options: Package name, App name</sub> |
| **Cinema 2.39:1 &amp; 4:5 aspect matte guides** | Touch-passthrough preview-only cinema letterbox and 4:5 framing bars inside Editor (never baked into exports). |
| **Cinema aspect-ratio preview matte** | Touch-passthrough preview letterbox/pillarbox framing matte (2.39:1 Anamorphic, 1.85:1 Cinema, 4:5 Portrait, 1:1 Square) inside Editor (never baked into exports). |
| **Clean Home badges &amp; red dots** | Reduces distracting unread red dots and promotional badge counters on home navigation tabs. |
| **Color-blind safe waveform &amp; marker palette** | Applies Okabe-Ito deuteranopia and protanopia-safe highlight tokens across Editor framing guides, overlays, and waveform/headroom markers. |
| **Color-grading 18% gray &amp; D65 reference bar** | Displays a compact non-interactive pure-black / 18% middle-gray / D65 white swatch strip at the top edge of Editor for mobile color grading. |
| **Color-grading safe OLED night dimmer** | Adjustable 0-65% warm/pure dim screen filter that automatically pauses inside Editor/Preview so color grading remains accurate. |
| **Compact multi-track timeline density** | Tightens vertical padding on Editor timeline containers to view more tracks simultaneously and restores original padding cleanly when toggled off. |
| **Custom UI font scale for dense timelines** | Scales CapCut interface typography between 85% and 125% for cleaner multi-track labels on compact screens without changing system font settings. |
| **Custom launcher app name** | Renames CapCut's launcher display label (e.g. 'CapCut X0R').<br><sub>Options: Launcher app name</sub> |
| **Default startup tab (Projects / Edit)** | Prioritizes CapCut's local Projects/Edit workspace when launching instead of promotional template feeds. |
| **Disable CapCut Billing** | Makes Play Billing unavailable so CapCut falls back cleanly without Google Play. |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play does not overwrite CapCut X0R, while restoring the real versionCode on in-app PackageInfo queries. |
| **Disable haptic feedback** | Silences View haptic feedback and Vibrator pulses during timeline scrubbing and UI taps (zero virtual recursion, live toggleable). |
| **Draft crash recovery notice** | Tracks active editing sessions and displays an immediate recovery banner after an abnormal termination. |
| **Edit session timer &amp; eye-rest reminder** | Tracks local editing session duration and surfaces gentle eye-rest break reminders. |
| **Editor orientation &amp; landscape lock** | Locks Editor/Timeline windows to Portrait, Landscape, or Sensor Landscape for wide multi-track editing and restores cleanly on exit. |
| **Export wake-lock &amp; completion chime** | Keeps screen awake during active exports, tracks render duration, and alerts cleanly upon completion. |
| **Floating X0R quick-access pill** | Displays a draggable Cyan-Obsidian X0R pill with saved position and edge-snap (zero overlay permission, auto-hides inside Editor/Export). |
| **Framing &amp; social safe-zone grid overlay** | Touch-passthrough preview-only Rule of Thirds (3x3), Golden Ratio, and 9:16 TikTok/Reels/Shorts HUD safe-zone guide (never baked into exports). |
| **Global crash handler &amp; redacted logs** | Installs non-root CrashGuard UncaughtExceptionHandler + API 30+ ApplicationExitInfo recovery with automatic Safe Mode. |
| **Golden ratio &amp; center crosshair overlay** | Touch-passthrough preview-only Fibonacci golden-ratio grid and center crosshair guide inside Editor. |
| **Granular storage &amp; cache cleaner** | Symlink-safe cache analyzer and cleaner that strictly whitelists and protects Projects/ user drafts. |
| **Headphone disconnect auto-pause** | Listens to ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses playback immediately if headphones unplug. |
| **Hide startup splash ads** | Skips non-reward hot-start splash ad screen while strictly preserving all rewarded-ad callbacks, paid tiers, and licensing. |
| **High-contrast timeline accessibility mode** | Boosts Editor playhead hairline, timeline border contrast, and overlay labels to WCAG AAA (&gt;7:1) on bright displays. |
| **Keep screen on in editor** | Holds per-window tracked FLAG_KEEP_SCREEN_ON inside Editor, Timeline, Preview, and Export screens so sessions never sleep. |
| **Keyboard &amp; stylus editing shortcuts bridge** | Maps hardware keyboard and stylus keys (Space, J, K, L, Left, Right) inside Editor windows while never intercepting text input fields. |
| **Local draft health verifier** | Scans local Projects/ folders read-only to verify valid draft metadata JSON presence and flag empty or damaged drafts. |
| **Local export render history log** | Logs local export completion durations and timestamps (zero PII or paths) inside CapCut X0R Draft Inspector. |
| **Local project folder &amp; tag organizer** | Provides a non-destructive local JSON folder and tag organizer for large draft libraries inside CapCut X0R with zero cloud mutation. |
| **Local project notes &amp; shot-list vault** | Adds an offline per-project script, teleprompter cue, timecode marker, and shot-checklist studio with JSON import/export. |
| **Low-battery export safety warning** | Warns before starting heavy video renders when device battery is at or below 20% and not charging. |
| **Low-memory render OOM shield** | Responds to Android onTrimMemory signals during active exports by flushing non-essential UI bitmap caches before GC stalls or OOM kills. |
| **Media bin duplicate-clip detector** | Scans local draft and media folders read-only by file size plus partial SHA-256 head/tail hash (symlink-safe) to flag duplicate imports safely. |
| **Offline editing &amp; render session ledger** | Tracks daily offline editing sessions, cumulative timeline minutes, and completed export timings locally inside CapCut X0R with zero telemetry. |
| **Offline editing status badge** | Shows a non-blocking corner badge inside Editor when editing offline so you know local saves remain intact. |
| **On-device draft metadata inspector** | Provides a read-only symlink-safe scanner of local Projects/ displaying project disk footprint and file counts. |
| **On-device export bitrate &amp; file-size estimator** | Computes target MP4 video/audio bitrate budgets and estimated file sizes for resolution, FPS, codec, and duration directly inside CapCut X0R Hub. |
| **Outdoor preview brightness boost** | Raises window brightness (50-100%) inside Editor/Preview screens for sunny conditions and restores system brightness on exit. |
| **Per-app HTTP &amp; SOCKS5 proxy router** | Routes in-app Java HTTP/HTTPS/SOCKS5 requests through a custom proxy host and port while bypassing localhost cleanly without root. |
| **Pinned projects &amp; tag ledger** | Adds a local pin/bookmark ledger surfacing favorite CapCut drafts at the top of Draft Inspector with JSON backup integration. |
| **Pre-export low-battery safety guard** | Checks real device battery level and charging status before rendering and warns early below 15% unplugged to prevent mid-export shutdown. |
| **Pre-export low-storage safety guard** | Checks free storage via StatFs before rendering and warns early when available space falls below 1.5 GB. |
| **Pre-export readiness checklist summary** | Surfaces a quick non-blocking readiness check (free storage, thermal status, battery level) when entering Export. |
| **Prevent Gallery temp-cache pollution (.nomedia)** | Maintains .nomedia markers inside CapCut external temporary cache directories so preview frames never flood Gallery. |
| **Preview A-B loop region controller** | Manages local In/Out (A-B) timecode loop range markers inside Editor for focused timing, beat-sync, and color grading review. |
| **Preview audio peak &amp; headroom warning pill** | Monitors active preview audio stream levels in Editor and surfaces a local headroom warning pill when clipping risk approaches 0 dBFS. |
| **Preview playback speed quick presets (0.25x-4x)** | Persists and cycles local preview playback speed presets (0.25x, 0.5x, 1.0x, 1.5x, 2.0x, 4.0x) inside Editor via interactive corner pill and PlaybackParams bridge. |
| **Privacy Recents shield (FLAG_SECURE)** | Applies per-window FLAG_SECURE to hide unreleased video edits in Android Recents and prevent unauthorized screenshots. |
| **Project &amp; cache storage breakdown** | Displays ranked per-project disk footprint, cache share, and free storage ratios inside Draft Inspector. |
| **Remove Extra Language Assets** | Removes unselected CapCut asset locale bundles; English is always kept.<br><sub>Options: Locales to keep</sub> |
| **Remove Unused Native Libraries** | Zeroes unused companion native libraries; disabling speech engines breaks voice features.<br><sub>Options: Trim Speech Engines (Breaks Voice Features)</sub> |
| **Remove Watermark** | Forces CapCut watermark-removal gates and default ending gate to allow export without watermark or outro. |
| **Remove extra language assets** | Strips unselected assets/locales/*.json bundles from CapCut to reduce APK footprint while preserving English and chosen locales (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches &amp; durgesh0505/chiggi_morphe_patches).<br><sub>Options: Asset locales to keep</sub> |
| **Remove unused native ad crash library** | Zeroes unused ad-SDK native crash reporter (libapplovin-native-crash-reporter.so) to reduce binary bloat (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches).<br><sub>Options: Also trim speech engines (breaks TTS / auto-captions)</sub> |
| **Safe local draft backup &amp; export** | Exports local draft metadata JSON files and project notes as a timestamped ZIP archive using non-root private storage. |
| **Sanitize shared &amp; copied links** | Strips tracking parameters (utm_*, fbclid, tt_from, share_app_id, u_code, sec_uid) from shared intents and clipboard links. |
| **Scope internal deep links to own package** | Scopes unpackaged internal capcut:// Activity intents to this app's package ID so side-by-side CapCut X0R never pops Android's 'Open with' resolver. |
| **Sensitive clipboard flag &amp; auto-clear** | Marks sensitive clipboard exports with Android 13+ EXTRA_IS_SENSITIVE and schedules identity-checked 60-second clipboard auto-clear so system overlays never expose settings backups or private links. |
| **Settings menu** | Adds the CapCut X0R Aurora v3.5 Cyan-Obsidian Control Hub (96 languages + 9 RTL, Support Center, Theme Studio, Draft Inspector, Script/Shot Vault, Safe Cache Cleaner, Audio Monitor, Quick Profiles &amp; JSON Backup) accessible via floating X0R pill, dynamic launcher shortcut, and zaxor-capcut://settings deep link.<br><sub>Options: Default settings language</sub> |
| **Skip Unsafe-Package Warning** | Redirects the unsafe-package warning to the template portal instead of blocking the app. |
| **Studio ear-health volume safety guard** | Clamps headphone STREAM_MUSIC volume to a safe studio threshold (configurable 40-95%, default 75%) when entering Editor/Preview. |
| **Suppress cold-start &amp; export login nags** | Suppresses repetitive cold-start and post-export login nag prompts while keeping real account login and authentication 100% functional (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches). |
| **Suppress forced update popups** | Prevents server-driven forced update dialogs inside VersionUpdateService from interrupting editing sessions (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches). |
| **Thermal throttling monitor during export** | Monitors Android API 29+ PowerManager thermal status during export flows to warn before thermal throttling. |
| **Thumbnail cache budget &amp; memory limiter** | Enforces a configurable MB cap on thumbnail caches and evicts oldest thumbnails on trim-memory while strictly protecting Projects/ drafts. |
| **Timeline precision scrub multiplier** | Applies a configurable fine-scrubbing horizontal touch scale (0.25x-0.75x) across the Editor timeline area for frame-accurate playhead alignment. |
| **Unlock Premium** | Unlocks local VIP gates; cloud-gated assets may still fail. |
| **Unlock Premium Templates** | Marks premium template styles as available so locked template features stay usable. |
| **Unlock Ultra HD Export** | Forces CapCut Ultra HD / high-resolution export gates to unlocked so 4K export options stay available. |
| **Use Alternate API Endpoints** | Uses official alternate endpoints when the default effects, feed, or template hosts are blocked. |
| **Use alternate API endpoints (v2-boot)** | Routes CapCut's 4 official functional hosts (editor/feed/commerce/passport-api.capcutapi.com) to -v2-boot.capcutapi.com for congested networks while excluding all telemetry hosts (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches &amp; durgesh0505/chiggi_morphe_patches). |
| **VPN &amp; proxy compatibility** | Suppresses false VPN and HTTP proxy warnings (isWifiProxy, checkIsVpnOn, and NetworkCapabilities VPN probe) while leaving real network routing intact (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches &amp; durgesh0505/chiggi_morphe_patches). |
| **Workspace quick presets (Creator / Color / Battery)** | Enables 1-tap studio workspace preset switching with atomic undo inside CapCut X0R. |

---

## Chess.com (com.chess)

<img src="https://publicmetadata.co.uk/com.chess" width="48" height="48" alt="">

**Supported versions:** `4.10.33-googleplay`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Unlocks highest hardware display refresh rate (90Hz / 120Hz / 144Hz) for ultra-smooth piece dragging and board animations. |
| **AMOLED black** | Pure black backgrounds instead of chess.com's dark grey, in the newer and the older screens. Switch it in Chess X0R (then restart the app). |
| **Accent color** | Your own colour in place of chess.com's green, chosen in Chess X0R → Accent color: buttons, highlights, icons and text of the app. |
| **All-square coordinates** | Adds an All-square coordinates toggle in Chess X0R and the Quick Menu that shows subtle a1–h8 notation on every square of the board. |
| **App logs** | Keeps the app's recent logs on this phone and shows them in Chess X0R, so a bug report can include what happened before the app restarted. The log screen does not work with root mounting. |
| **Arcade animations** | Adds the chess.com website's Arcade piece animations to the classic board (live games and the Puzzle Rush, Puzzle Battle, Learning and Review puzzle modes): light trails, bursts when a piece is picked up, dropped or captured, a flash on check, outlined last-move squares and animated move hints. The newer board used by bot games, the Daily Puzzle, Solve Puzzles and Lichess Puzzles is not covered yet. Switch it in Chess X0R. |
| **Arrows in games** | Adds manual finger-drawn planning Arrows and Clear buttons to game bars, just like right-clicking on Chess.com web. |
| **Arrows in reviews** | Adds Arrows and Clear to Game Review's bottom bar. While Arrows is on, dragging on the board draws an arrow and tapping marks a square, as on the website, and pieces don't move. Clear joins Arrows while drawing and folds away when it is switched off, so the bar keeps its space. |
| **Audio volume &amp; quiet study mode** | Independent software volume control (0%–100%) for chess move sounds without changing system or music volume. |
| **Biometric / PIN app lock &amp; Recents shield** | Protects Chess.com with Biometric/PIN authentication, configurable relock grace delay, and FLAG_SECURE Recents privacy. |
| **Blindfold mode** | Hides all piece sprites on the board while keeping squares, coordinates and legal moves active for blindfold training. |
| **Block telemetry &amp; trackers** | Blocks AppsFlyer attribution, analytics event beacons, and invasive AD_ID permissions while keeping game sync and history intact. |
| **Board colors** | Choose the board's square colours: your own, or one of chess.com's colour themes, on every board of the app. In Chess X0R → Board colors. |
| **Chess X0R settings** | Adds the bilingual (VI/EN) Chess X0R Studio hub at the top of the More tab and via zaxor-chess://settings. |
| **Clone Chess.com** | Renames the app to com.chess.x0r so it installs next to the real Chess.com app instead of over it. Leave it off to keep updating your current install. |
| **Color-blind safe board &amp; arrow palette (Okabe-Ito)** | Applies the scientifically validated Okabe-Ito color-blind safe palette to board highlights, check indicators, and manual arrows for maximum deuteranopia/protanopia/tritanopia clarity, restoring stock colors when OFF. |
| **Curated dark theme palettes** | Extends AMOLED black with 6 hand-tuned dark palettes: Pitch Black, Catppuccin Mocha, Nord, Dracula, Tokyo Night &amp; Forest. |
| **Custom UI font scale &amp; high-contrast coordinates** | Independent UI typography scaling (85%–135%) across both Compose and XML views plus high-contrast board coordinate labels. |
| **Custom app name** | Changes Chess.com's launcher display name (default: Chess X0R).<br><sub>Options: App name</sub> |
| **Custom board sound packs** | Live-switchable synthesized board audio packs (Wooden OTB, Lichess Crisp, Marble, Soft Felt, Retro 8-bit) mapped per chess event. |
| **Customize Home screen** | Choose which tiles and sections the Home screen shows, and the order of the tiles. |
| **Customize bottom bar** | Choose the tabs between Home and More (Puzzles, Learn, Watch, Bots, Train) and their order, in Chess X0R → Bottom bar. |
| **Disable Play Store auto-updates** | Bumps AndroidManifest versionCode to 2147483647 so Google Play Store never silently overwrites your patched Chess.com build. |
| **Disable move haptics** | Independently disables move, capture, and check vibrations inside Chess.com without affecting system haptics. |
| **Discord Rich Presence** | Opt-in Discord status showing what you are doing on Chess.com (game, review, or puzzles) via Discord's official OAuth page. |
| **Double-back exit guard** | Requires pressing Back twice within 2 seconds on Home and live games to prevent accidental exits. |
| **Find the computer on the network** | Adds Find on the network to its own settings page: it sweeps the phone's Wi-Fi and fills in the address sf-bridge answers on, keeps the addresses that worked, and lets a review find the computer by itself when the set address no longer answers. In a guest, office or co-working network the devices are often kept apart, and then nothing is found. Needs Game Review on your computer, from this bundle. |
| **Fix EMUI adaptive launcher icon** | Keeps the launcher icon the system returned when it is not a plain AdaptiveIconDrawable, preventing crashes on EMUI and custom launchers. |
| **Game Review on your computer** | Adds Stockfish on your computer to Game Review: the same review, searched there over Wi-Fi by sf-bridge, much faster than on the phone. The settings have the computer's address and token, its own depth and thread count, a connection test and a benchmark. Selected by default. Needs Unlimited Game Review from this bundle: select both patches, and do not also select Unlimited Game Review from another source - two of them cannot be applied to one app, the second one fails. |
| **Global Crash Handler** | Catches uncaught exceptions and displays a custom crash screen with details to report issues. The crash screen does not work with root mounting; Android shows its own dialog instead. |
| **Grayscale monochrome study mode** | Applies a GPU hardware B&amp;W grayscale layer across Chess.com for calm late-night tactics and visual focus without eye glare. |
| **Great and Brilliant moves analysis** | Marks chess.com's Great (!) and Brilliant (!!) moves in a review by Local Stockfish or by Stockfish on your computer: the engine's own best move when it was the only one that kept the position good, and a best or nearly best move that offers material for good. It needs the engine's second-best line, so a review asks for two lines at once (MultiPV 2) - no extra time at the same node budget, but the best line ends a ply or two shallower. Selected by default. Needs Unlimited Game Review from this bundle: select both patches, and do not also select Unlimited Game Review from another source - two of them cannot be applied to one app, the second one fails. |
| **Hide Premium-only content** | Free accounts no longer see what only Premium members can use: Premium-only bots are not listed, and the Premium toolbar button, the Home and More banners and the Settings Upgrade row, the Home diamond, the sale banner and More's Membership row are gone. Nothing is unlocked. |
| **High-contrast low-time clock accessibility boost** | Enhances chess clock readability and low-time urgency cues to WCAG AA/AAA contrast ratios during time scrambles and cleanly restores original clock styling when OFF. |
| **Keep screen on** | Keeps the screen awake whenever Chess.com is open. Switch it in Chess X0R. |
| **Lichess Cloud Eval &amp; Syzygy Tablebase** | Enables fast Lichess Cloud Eval (depth 30+) and 7-piece Syzygy endgame tablebase lookup for post-game analysis. |
| **Lichess Puzzles** | Puzzles from Lichess becomes the Puzzles tab's big button, with chess.com's Solve Puzzles above it. Lichess's puzzles play in chess.com's own puzzle screen (board, coach, sounds), rated on the phone the way Lichess rates them; nothing is sent to chess.com. |
| **Limits as toasts** | When a free limit is reached (Game Review, puzzles, lessons, drills, videos…) a short toast says so instead of a full-screen Premium offer, and promotional pop-ups are not shown. Nothing is unlocked: the limits stay exactly as they are. |
| **Local cosmetic title flair** | 100% offline local-only cosmetic title badge (GM, IM, FM, X0R...) next to your own username. Zero external server calls. |
| **Local session stats &amp; Tilt Guard** | 100% offline local tracker for play time, game/puzzle/review counts, and configurable Tilt-Guard break reminders. |
| **Night dimmer &amp; blue-light filter** | Non-interactive OLED sub-1% night dimmer and warm amber blue-light filter with optional dusk-to-dawn schedule. |
| **No ads** | Banner, full-screen and game-over ads are not loaded or shown, and neither are their Remove Ads links: the app's own "ads enabled" state and the account's show-ads flag, which are off for members, stay off. |
| **No rating prompts** | The app doesn't ask you to rate it on Google Play. Switch it in Chess X0R. |
| **Offline ECO opening identifier &amp; Masters Explorer** | Transposition-proof offline ECO opening book badge and live Lichess Masters Explorer on finished/archived/analysis screens only. |
| **Offline opening repertoire notes** | Adds an offline personal opening repertoire &amp; endgame study flashcards vault (max 64 ECO-tagged lines with PGN-style export). Strictly study-only, never active in live games. |
| **Offline post-game PGN &amp; study notes vault** | Saves up to 64 finished/archived PGN games and personal post-game annotations locally on-device with clean PGN study pack export. Strictly post-game/archived/standalone fair-play only. |
| **Orientation lock &amp; immersive fullscreen** | Adds Portrait/Landscape orientation locking and Immersive fullscreen mode toggle in Chess X0R settings. |
| **Outdoor board brightness boost** | Boosts window screen brightness (50-100%) on Chess.com board screens for bright sunlight readability and restores system brightness on exit. |
| **Per-app HTTP &amp; SOCKS5 proxy router** | Routes in-app Java HTTP/SOCKS5 network calls through your custom proxy host/port while automatically bypassing localhost and LAN subnets so sf-bridge keeps working. |
| **Post-game FEN &amp; Lichess export** | One-tap FEN copy and Open-in-Lichess-Analysis pill on finished/archived/analysis screens only (never active in live games). |
| **Post-game FEN study bookmarks vault** | Bookmark interesting finished/review positions with ECO tags and personal study notes locally (up to 64) and export multi-game PGN study packs. Strictly post-game only. |
| **Sanitize shared links** | Automatically strips utm_*, ref, fbclid, and marketing tracking query parameters from shared Chess.com links. |
| **Session fatigue &amp; tilt-break reminder timer** | Tracks continuous Chess.com foreground play duration locally and displays a gentle non-blocking tilt-break reminder after your configured session limit with zero telemetry. |
| **Speak coordinates &amp; move notation (TTS)** | Speaks tapped squares and played moves aloud in English or Vietnamese via Android TextToSpeech. |
| **Stockfish analysis** | Stockfish 19 on your phone, offline (arm64-v8a and x86_64): best-move arrows on finished games, the analysis boards, the game explorer and Game Review (in a Lichess review, on the moves Lichess didn't mark), and an eval bar where chess.com has none of its own. It never shows while a game is being played or in puzzles. Patching downloads Stockfish 19 (80 MB per engine) while it runs, so it needs internet.<br><sub>Options: Engine build, Downloaded Stockfish archive</sub> |
| **Storage &amp; cache manager** | Adds an in-app storage breakdown and safe one-tap cleaner for caches, Lichess puzzles DB, saved reviews, and logs. |
| **Thermal &amp; battery-aware board animation governor** | Monitors Android thermal status and unplugged low battery (&lt;= 15%) to cap refresh rate to 60Hz and reduce board animation load during hot or low-power sessions, restoring smoothly when cool or OFF. |
| **Time controls under a minute** | The custom time slider goes below one minute: 10, 15, 20, 30 and 45 seconds, with or without increment, the way the website allows. Labels read "30 sec" and "0:30+1". |
| **Top-bar long-press Quick Menu** | Long-press the top bar anywhere in Chess.com for instant Zen Mode, Blindfold, Coordinates, Dimmer &amp; Audio toggles. |
| **Unlimited Game Review** | Game Review asks who reviews the game: chess.com, Lichess's servers (online, with your Lichess account) or, with the Stockfish analysis patch, Stockfish on your phone (offline, no daily limit). A Lichess or phone review is scored the Lichess way (accuracy, centipawn loss, and inaccuracies, mistakes and blunders) and shown in chess.com's own review screen. Finished games only; a live game on screen is never analysed. |
| **Zen / Focus mode** | Hides opponent rating, trophies/leagues, and chat bubbles during matches so you focus purely on the board. |

---

## Deezer (deezer.android.app)

<img src="https://publicmetadata.co.uk/deezer.android.app" width="48" height="48" alt="">

**Supported versions:** `9.0.27.3` `9.0.26.3` `1.0.1.1`

| Patch | Details |
|---|---|
| **Clone package &amp; custom app name** | Installs Deezer X0R side-by-side alongside stock Deezer without package or provider conflicts.<br><sub>Options: Clone package name (blank = deezer.android.app.x0r), Custom app name</sub> |
| **Disable Google Ads &amp; Privacy Sandbox** | Removes Advertising ID, Privacy Sandbox, Install Referrer, and Adjust preinstall permissions plus AdMob initialization metadata. |
| **Disable screenshot detection** | Removes DETECT_SCREEN_CAPTURE permission and disables screen-capture callbacks. |
| **Disable tracking &amp; analytics** | Disables Adjust, Braze, Firebase Analytics/Crashlytics/Perf/Sessions, and Facebook AutoLog/AdID telemetry (GPL-3.0 credit: johninnld/nl-morphe-patches). |
| **Floating X0R pill &amp; CrashGuard** | Draggable Aurora X0R pill and CrashGuard Safe Mode diagnostics. |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Warm OLED comfort dimmer, Keep Awake for lyrics, and max refresh rate. |
| **Privacy recents shield** | Opt-in FLAG_SECURE recents shield. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into Deezer via zaxor-deezer://settings and floating X0R pill. |
| **Unison playlist bridge (opt-in)** | Off-by-default zero-R8 observer on Deezer pipe Authorization headers enabling signed-in Unison playlist additions (GPL-3.0 credit: LuckyTheCookie/unison-morphe-patches). |

---

## Discord (com.discord)

<img src="https://publicmetadata.co.uk/com.discord" width="48" height="48" alt="">

**Supported versions:** `356.11 - Stable`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Requests the highest supported display refresh mode on Discord activities for smooth chat scrolling. |
| **AMOLED pure black dark theme** | Rewrites dark-mode native surface &amp; background colors in res/values*/colors.xml to pure #000000 OLED black while preserving Light Mode intact. |
| **Accidental ALL-CAPS normalizer** | Normalizes accidental ALL-CAPS paragraphs (&gt;=12 letters, &gt;=85% uppercase) outside code blocks and URLs into sentence case before send. |
| **Account &amp; server creation dates** | Decodes Discord Snowflake IDs locally on-device to show exact account and server creation timestamps. |
| **Adaptive OLED burn-in micro-shift** | Applies subtle periodic 1px window micro-shifting during long sessions to reduce static OLED chrome burn-in. |
| **Alert when removed (friend/server)** | Passively diffs local RelationshipStore and GuildStore snapshots (ignoring self-initiated removals) to alert when removed. |
| **Always expand profile bios** | Removes About Me line clamping on profile sheets so full bios are immediately readable. |
| **Always open links externally** | Routes external HTTP(S) links directly to Android's default browser instead of Discord's built-in Custom Tabs. |
| **Always trust links &amp; files (opt-in)** | Power-user opt-in wrapping MaskedLinkStore.isTrustedDomain and SuspiciousDownloadUtils while keeping Discord's malicious-domain blocklist. |
| **Android 14-17 screenshare FGS fix** | Fixes Android 14-17 ForegroundService permission crashes during standard screensharing by removing the redundant RECORD_AUDIO pre-gate next to FOREGROUND_SERVICE_MEDIA_PROJECTION. |
| **Anonymous upload file names** | Randomizes outgoing attachment filenames locally while preserving extensions so device model and capture timestamps are not leaked. |
| **Auto-close server folders (Accordion)** | Automatically collapses previously expanded server folders whenever you open another folder. |
| **Auto-collapse server folders on launch** | Starts with all guild rail folders collapsed on launch so server navigation stays uncluttered. |
| **Auto-compress large media uploads** | Compresses oversized photos natively with EXIF upright correction and binary-search JPEG/WebP quality to fit cleanly under your real Discord upload limit. |
| **Auto-leave empty voice calls** | Automatically disconnects from a voice channel after a 90-second grace window when everyone else leaves. |
| **Auto-leave voice after long deafen** | Automatically disconnects from voice if you remain self-deafened for 15 continuous minutes to save battery. |
| **Auto-mute / deafen on voice join** | Automatically mutes your microphone when joining a voice channel to prevent accidental hot-mic noise. |
| **Auto-mute newly joined servers** | Automatically mutes notifications and suppresses @everyone on newly joined servers after startup. |
| **Auto-spoiler media uploads** | Wraps UploadUtils.getAttachmentPayload and CloudUploaderUtils.getUploadPayload to set is_spoiler=true and SPOILER_ prefix. |
| **Avatars in typing bar** | Prepends compact overlapping circular user avatars (up to 6 + '+N' badge) to the incoming typing bar. |
| **Banners in Do Not Disturb** | Shows silent top in-app message banners while in Do Not Disturb mode without playing notification sounds. |
| **Better You bar shortcuts** | Appends quick-access shortcuts (X0R Hub, Bookmarks, Friends) directly inside Discord's native You bar row. |
| **Better friend list online counter** | Computes live online friend counts locally from RelationshipStore and PresenceStore and renders a counter badge. |
| **Biometric &amp; PIN app lock** | Protects Discord with Android BiometricPrompt (BIOMETRIC_STRONG) and PBKDF2-100k custom PIN with reboot-resilient brute-force lockout. |
| **Block Discord analytics &amp; tracking** | Blocks native TouchEventAnalyticsModule and MetricMonitorModule listeners and suppresses Flux TRACK / /science analytics events in Hermes JS (live-toggleable). |
| **Block JankStats &amp; TTI telemetry** | Disables background JankStatsModule, JankSessionModule, TelemetryRingModule, TTIModule, and TTIManagerModule profiling to reduce battery and memory overhead. |
| **Block crash reporting &amp; Sentry** | Neutralizes native CrashReportingModule, CrashReporting, WebrtcCrashReporting, SentryInitProvider, and RNSentryModule so stack traces and view hierarchies are not uploaded. |
| **Bluetooth A2DP call clarity** | Preserves stereo A2DP Bluetooth music quality during voice calls by guarding AudioManager SCO/communication-mode switches while using your phone's mic. |
| **Bring back Tenor GIFs** | Restores Tenor GIF search and trending results using tinywebp tiles with a 10-minute cache and 6-second timeout. |
| **Browse &amp; save server emojis &amp; stickers** | Adds a searchable server emoji and sticker browser with CDN link copy and local gallery saving (zero Nitro bypass). |
| **Call connect &amp; join haptic vibration** | Triggers crisp haptic feedback on default-context voice connect, disconnect, and first participant joining an empty call. |
| **Capitalize sentence start on send** | Auto-capitalizes the leading letter of outgoing prose messages (skips slash commands, URLs, mentions, and code). |
| **Clamp accidental repeated characters** | Clamps accidental runs of more than 5 identical ASCII letters outside URLs and code blocks down to 5. |
| **Clean channel names** | Strips decorative leading emoji/symbols and replaces dashes with readable spaces in channel titles. |
| **Clean chat input buttons** | Independently hides App Launcher, Gift Nitro, or Voice Note buttons in the composer while keeping Send and Threads intact (frozen-props safe). |
| **Clean tracking links** | Strips utm_*, fbclid, gclid, igsh, si, and ref_src tracking parameters when sending or opening links in Discord. |
| **Clean username flair &amp; clan tags** | Independently strips [TAG] clan badges and decorative gradient/font username styles in chat and profiles. |
| **Clipboard &amp; composer Discord token leak shield** | Detects accidental paste or send of Discord auth tokens and webhook URLs in chat composer and warns before transmission. |
| **Community icon packs engine** | Substitutes Discord UI icons from local/Themes+ JSON icon packs while preserving static component metadata via copyStatics. |
| **Compact thread &amp; forum preview cards** | Collapses verbose thread and forum post preview bodies to single-line summaries for denser channel scanning. |
| **Composer Markdown &amp; timestamp preview** | Locally previews headings, masked links, spoilers, fenced code blocks, and resolved &lt;t:...&gt; timestamps before sending. |
| **Confirm leaving group DMs** | Intercepts ChannelActionCreators.closePrivateChannel on Group DMs (type 3) to confirm with group name and member count. |
| **Confirm reactions &amp; voice calls** | Adds a safety confirmation guard against accidental DM voice/video calls. |
| **Convert text emoticons to shortcodes** | Converts standalone ASCII emoticons such as :), :(, :D, ;), :P, and &lt;3 outside code and URLs into Discord emoji shortcodes. |
| **Copy Spotify track &amp; 640px cover art** | Reads PresenceStore Spotify listening activity to copy song/artist/URL, open in Spotify, or download 640px cover art. |
| **Copy bot &amp; webhook embeds** | Extracts embed author, title, description, fields, and URLs cleanly to clipboard from message hold menus. |
| **Copy code blocks cleanly** | Linearly extracts fenced code blocks from messages for clean 1-tap clipboard copying without surrounding prose. |
| **Copy message with author &amp; time** | Formats copied message payloads as [YYYY-MM-DD HH:mm] Author: content for clean notes and quotes. |
| **Copy profile bios (selectable)** | Sets selectable=true on UserProfileBio text elements so users can highlight and copy any portion of a bio. |
| **Copy profile info &amp; connections** | Formats username, display name, bio, pronouns, banner URL, status, connections, user ID, and creation date for 1-tap copy. |
| **Crash-safe persistent drafts &amp; timeout guard** | Guards fileExists() before readFile() on persistent drafts and suppresses unhandled AbortError rejections on losing fetch race timeouts (fifix 0.1.17 hardening). |
| **CrashGuard &amp; storage cache cleaner** | Enables CrashGuard Safe Mode protection, token-redacted diagnostic logs, and symlink-safe NIO storage cache cleaning. |
| **Cumulative local voice time tracker** | Persists cumulative on-device personal voice session seconds and hours across disconnects locally with zero tracking of other users. |
| **Custom JSON themes engine** | Loads Revenge/Vendetta-compatible JSON color themes with built-in Pitch-Black AMOLED React Native tokens and live native surface color sync. |
| **Custom app name &amp; notification accent** | Customizes Discord's launcher display label (default Discord X0R) and notification accent color.<br><sub>Options: Custom app name, Notification accent color</sub> |
| **Custom chat wallpapers** | Applies local device image wallpapers globally or per server/channel with blur, dim alpha, tint, and transparent CHAT_BACKGROUND token. |
| **Custom idle timeout** | Overrides Discord's default 10-minute IDLE_DURATION dynamically (1-720 minutes or never idle) without restarting. |
| **Custom status presets** | Stores up to 20 reusable custom status presets (emoji, text, expiry, Online/Idle/DND) and applies them in 1 tap. |
| **Custom text macros &amp; replacements** | Expands /shrug, /tableflip, /unflip, /lenny and user-defined literal word macros (&lt;=100 rules, zero ReDoS) outside code blocks. |
| **Custom wave &amp; welcome message** | Wraps sendGreetMessage to send a customizable welcome template ({name}, {mention}, {server}, {channel}) instead of the default Wave sticker. |
| **Detailed message reactors sheet** | Enriches message reaction metadata with local count breakdowns, super-vs-standard tallies, and sortable reactor summaries. |
| **Direct friend invite links manager** | Wraps Discord's official /users/@me/invites and revokeAllFriendInvites endpoints for 1-tap friend invite link management. |
| **Disable Advertising ID &amp; AppsFlyer** | Returns Limit-Ad-Tracking on AdsModule, resolves InstallReferrerModule to null, and dynamically neutralizes AppsFlyerLib implementation subclasses without hardcoded R8 names. |
| **Discord timestamp &amp; spoiler shortcuts** | Expands @now and @+Nm/@+Nh/@+Nd shorthand into dynamic Discord &lt;t:unix:R&gt; timestamps automatically. |
| **Discord timestamp builder sheet** | Formats and inserts Discord &lt;t:unix:style&gt; (t/T/d/D/f/F/R) timestamps with live preview directly into active drafts. |
| **Double-back exit guard** | Requires pressing Back twice on MainActivity to prevent accidental app exits. |
| **Double-tap message gestures** | Configures double-tap message gestures (Reply, Edit own, Copy, Quote, Bookmark) while preserving TalkBack accessibility. |
| **Download voice messages button** | Adds a download CTA button under voice messages (flags &amp; 8192) to save the original lossless .ogg Opus file. |
| **Duplicate message send guard** | Prevents accidental double-tap re-sends of identical message text to the same channel within 4 seconds. |
| **Dyslexia &amp; Bionic reading mode** | Applies Bionic Reading prefix emphasis to chat text outside code/URLs/mentions, boosts contrast, and calms distracting motion and flair. |
| **Edit message text locally** | Supports strictly on-device in-memory message annotations and overrides (never transmitted to Discord; reversible anytime). |
| **Edit servers locally** | Applies local-only custom server names and icons via non-mutating WeakMap facades while keeping server settings untouched. |
| **Encrypted local X0R metadata vault** | Encrypts local X0R metadata stores and portable backups at rest using PBKDF2-100k and AES-256-GCM via the native bridge. |
| **Enhanced developer mode** | Keeps native UserSettings.DeveloperMode active and adds quick Copy Mention (&lt;@id&gt;) and Copy Link + ID utilities. |
| **Exact message timestamps (seconds &amp; edit)** | Appends exact HH:MM:SS timestamps and precise editedTimestamp formatting on chat rows. |
| **Expandable tall message bar** | Lifts composer max height cleanly with an expand/collapse toggle while keeping native EditText scrolling responsive. |
| **Favourite any image or video** | Enables starring static images and videos in the media viewer into your GIF favourites grid with clean JPEG thumbnails. |
| **Fix social media embeds (3rd-party vx/fx/dd)** | Opt-in rewrite of outgoing X/Twitter, Instagram, TikTok, and Reddit URLs to third-party fxtwitter, ddinstagram, vxtiktok, and rxddit embed mirrors (skips fenced code blocks). |
| **Fix unknown mentions (@unknown-user)** | Detects uncached &lt;@id&gt; mentions with fast indexOf pre-checks and rate-paces single user lookups (400ms, capped cache) to resolve names. |
| **Floating X0R quick-access pill** | Shows a draggable frosted 'X0R' pill inside Discord to open the Aurora X0R v2 Hub anytime (zero overlay permission). |
| **Focus &amp; deep-work workspaces** | Locally filters non-allowlisted servers from the guild rail and silences out-of-workspace banners during focus sessions without leaving servers. |
| **Force Krisp fullband noise cancellation** | Enables on-device Krisp fullband voice noise cancellation locally on Android devices (standard local DSP feature). |
| **Freeze animated stickers in chat** | Renders animated stickers as static first frames inside chat timelines to reduce visual clutter and GPU usage. |
| **Full typing usernames** | Wraps useTypingText to display exact full usernames and counts instead of 'Several people are typing...'. |
| **Full-resolution image loading** | Strips lossy CDN ?width=&amp;height=&amp;format=webp downscaling query parameters from Discord image URLs. |
| **Full-screen chat in landscape** | Expands chat full-screen when rotating phones into landscape while preserving split-view on tablets. |
| **Hide Gift Nitro button** | Hides the Nitro gift box button beside the chat composer input via dynamic Hermes runtime hook. |
| **Hide Nitro upsells &amp; Shop clutter** | Hides Nitro upsell banners, Shop nags, and decorative purchase prompts (pure UI cleanup; zero paid entitlement spoofing). |
| **Hide Quest promo banner** | Hides the QUEST_BAR_MOBILE promotional banner at the top of server channel lists. |
| **Hide blocked &amp; ignored messages** | Removes 'N blocked messages' divider bars completely from chat timelines. |
| **Hide decorative cosmetics &amp; clan flair** | Hides animated avatar decorations, profile effects, and noisy clan/guild tags in chat. |
| **Hide incoming typing indicator bar** | Hides the incoming 'is typing...' bar at the bottom of busy channels (pure client-side UI cleanup; does not alter outgoing events). |
| **Hide individual message locally** | Filters locally hidden message IDs out of createChannelStream without deleting anything on Discord (with 1-tap unhide). |
| **Hide server onboarding checklists** | Hides repetitive server onboarding checklist prompts at the top of guild channel lists. |
| **Hide system join &amp; boost notices** | Filters noisy member-join and server-boost system notices in busy server channels. |
| **Install beside stock Discord (Clone)** | Renames package ID (default com.discord.x0r), custom permissions, all com.discord.* ContentProvider authorities, taskAffinities, and metadata so Discord X0R installs side-by-side alongside Play Store Discord.<br><sub>Options: Clone package name</sub> |
| **Invite link inspector** | Inspects discord.gg invite codes via Discord's standard read-only invite metadata endpoint before joining a server. |
| **Invite link send guard** | Guards accidental sends containing discord.gg or discord.com/invite links outside code blocks (confirm on second tap within 4s). |
| **Jump to first message** | Adds a 1-tap action in channel, thread, and DM headers/menus to jump straight to message ID 0. |
| **Keep media &amp; voice playing in background** | Prevents AudioPlayerModule.pauseCurrentPlayer(remember=true) from stopping voice messages and audio files when Discord goes to the background. |
| **Keep screen awake in calls &amp; viewer** | Maintains an extension-owned FLAG_KEEP_SCREEN_ON during active media viewing and voice sessions. |
| **Live character counter pill** | Tracks live draft length against 2000/4000 limits and exposes a color-coded non-interactive counter state. |
| **Live voice call timer badge** | Displays a live tabular-nums MM:SS / H:MM:SS elapsed call duration badge directly in voice headers. |
| **Local @roll &amp; @flip shortcuts** | Expands @flip and @roll / @roll NdM locally on-device into formatted dice and coin toss results. |
| **Local keyword highlights &amp; alerts** | Escaped literal word-boundary keyword matcher (&lt;=40 keywords, zero ReDoS) highlighting rows and firing local toast alerts. |
| **Local message bookmarks &amp; word filter** | Supports local on-device message bookmarking and automatic client-side spoiler wrapping for custom keywords. |
| **Local milestones &amp; friendly actions** | Tracks client-side personal milestone trophies (messages, reactions, call hours) and provides pure-text friendly quick templates. |
| **Local user nicknames** | Stores offline custom nicknames per user (bounded &lt;=1000 entries) rendered locally in chat without sending anything to Discord. |
| **Local voice audio-level &amp; clipping indicator** | Monitors local microphone speaking/clipping bursts in calls and surfaces a non-intrusive warning before audio distortion. |
| **Long message wall guard** | Guards accidental walls of text over 1200 characters before sending (confirm on second tap within 4s). |
| **Mass mention &amp; role ping guard** | Guards accidental @everyone, @here, or role pings outside code blocks (confirm on second tap within 4s). |
| **Material You dynamic colors** | Resolves Android 12+ Material You wallpaper palettes natively and remaps both React Native semantic tokens and native chat surfaces. |
| **Message highlight gutter styling** | Customizes left highlight bar thickness (1x-8x) and accent colors on replies, mentions, and local keyword alerts via structural HighlightedMessageDrawer discovery. |
| **Message links extractor sheet** | Extracts every URL from message text, embeds, and attachments into a deduplicated 1-tap open/copy list. |
| **Message reminders (Remind me later)** | Schedules local persistent message reminders (1h / 8h / Tomorrow / 1 week / custom) with due alerts and jump-back links. |
| **Metered-network data saver guard** | Reads Android ConnectivityManager.isActiveNetworkMetered() natively to conserve bandwidth on cellular networks and restore full quality on Wi-Fi. |
| **Mobile Ctrl+K fuzzy omni-switcher** | Instant on-device fuzzy search across cached servers, channels, threads, DMs, favorites, recent chats, bookmarks, and X0R settings. |
| **Mod raid protection: pause invites** | Shown only when PermissionStore grants MANAGE_GUILD: toggles server invite pause via Discord's standard incident API. |
| **Mute keywords &amp; long messages** | Hides or collapses incoming messages matching ReDoS-safe keyword rules or exceeding character/line caps without mutating raw MessageRecords, with 1-tap reveal (GPL-3.0 upstream credit: fyfixCOM/fifix). |
| **Muted voice join &amp; speaking reminder** | Tracks local self-mute state on VOICE_STATE_UPDATES and surfaces a non-intrusive reminder pill when joining muted or speaking while muted. |
| **Mutual group DMs on profiles** | Filters local ChannelStore private channels (type 3) to list shared Group DMs on user profiles. |
| **Native animation speed &amp; smoothness** | Scales Reanimated 4 CSS transitions, Reduced Motion instant toggle, and Android Fragment/Screen animations live (clamped &gt;= 1ms to prevent view leaks). |
| **OLED night comfort dimmer** | Adds an in-window warm/dim OLED comfort filter with intensity slider and dusk-to-dawn schedule (zero overlay permission needed). |
| **Offline cached chat exporter** | Exports already-loaded MessageStore messages offline to HTML, TXT, or JSON (strictly cached-only; zero REST history scraping). |
| **Offline channel &amp; server directory notes** | Stores private local annotations keyed by guild or channel ID in bounded on-device LRU storage with zero network traffic. |
| **Offline channel catch-up digest** | Builds a 100% on-device extractive catch-up digest over already-loaded MessageStore messages (top reactions, links, code blocks, questions, mentions). |
| **One-handed bottom-edge gestures** | Maps configurable bottom-edge actions for Search, Pinned Messages, Jump-to-First, or Expand Bar without thumb stretching. |
| **One-tap Markdown &amp; CSV table exporter** | Detects pipe-delimited Markdown tables in chat messages and formats clean CSV/TSV exports for clipboard copy. |
| **Open Spotify links directly in app** | Converts tapped open.spotify.com track, album, playlist, and artist links into native spotify: URIs. |
| **PII &amp; payment check before sending** | Checks outgoing messages for Luhn-validated payment cards, emails, and phone numbers before submission and preserves draft on guard. |
| **Passive local last-seen &amp; Go-Live** | 100% passive local memory of contact activity observed in live Flux events plus local Go-Live session duration tracking. |
| **Passkey re-sign compatibility hint** | Replaces Google Play Services 50152 'RP ID cannot be validated' errors on re-signed builds with clear TOTP/SMS/backup-code login instructions. |
| **Pause GIFs in the GIF picker** | Pauses GIF animations in picker grids (search, categories, favorites) to save battery and keep scrolling silky smooth while allowing long-press previews to animate. |
| **Per-channel chat density &amp; scale** | Configures local compact (85%) or cozy (120%) typography and spacing overrides per server or channel. |
| **Per-channel quiet notification filter** | Local per-channel allow/quiet notification filter via /x0r-quiet or API without mutating Discord server notification settings. |
| **Performance &amp; speed booster** | Neutralizes scroll-time ImpressionStore trackers, suppresses SurveyStore nags, calms idle animated media, and trims image cache via native bridge. |
| **Permissions viewer** | Decodes Discord PermissionStore bitmasks into readable Granted and Denied permission lists with 1-tap copy. |
| **Persistent unsent drafts** | Preserves per-channel composer drafts locally across app restarts. |
| **Personal note badges in chat** | Reads your own private Discord notes from NoteStore and shows a compact badge/snippet next to noted users. |
| **Pin DMs to top** | Wraps PrivateChannelSortStore to float locally pinned Direct Messages and Group DMs to the top of your Messages list. |
| **Pin built-in Hermes bundle (disable OTA)** | Forces ReactInstance.loadJSBundle to always load the patched APK assets://index.android.bundle and suppresses background OTA bundle update checks that would silently overwrite patches. |
| **Pinned favorite channels** | Stars favorite text or voice channels into a searchable 1-tap Favorites drawer via NavigationUtils.transitionTo. |
| **Post-call voice summary card** | Computes a local duration, channel, and peak-participant summary card when disconnecting from a voice call. |
| **Prevent AFK voice disconnect** | Suppresses the local 3-minute solo voice channel auto-disconnect idle timer. |
| **Prevent voice note cancel** | Guards VoiceMessagesUIStore and VoiceMessageUtils.endAudioRecording against accidental gesture slips discarding recordings. |
| **Preview Discord message links** | Parses discord.com/channels/&lt;g&gt;/&lt;c&gt;/&lt;m&gt; links to preview cached message content or jump straight to the target message. |
| **Privacy recents shield** | Applies an extension-owned FLAG_SECURE window shield to black out Discord chat previews in Android Recents. |
| **Quick delete without confirmation** | Skips the repetitive delete confirmation prompt when deleting your own chat messages. |
| **Quick pin &amp; active thread jump helper** | Tracks the latest pinned message ID and active thread ID per channel locally for instant 1-tap navigation. |
| **Quick privacy control panel** | One-tap controls for Online/Idle/DND/Invisible presence status and Activity Sharing visibility. |
| **Quick reply text snippets** | Expands standalone ;brb, ;omw, ;ty, ;afk, ;gtg, and ;lgtm macros outside code blocks into full replies before send. |
| **Quick spoiler shortcut (!!text!!)** | Converts quick !!secret!! shorthand outside code blocks into native Discord \|\|secret\|\| spoiler tags. |
| **Quick text transforms** | Supports composer transforms (/mock, /spoilchars, /code) safely outside mentions, URLs, and code blocks. |
| **Quiet notification banners in calls** | Suppresses distracting in-app notification popups while you are actively connected to a voice channel. |
| **Quiet replies (default ping OFF)** | Defaults reply @Mention notifications to OFF so replies stay courteous unless explicitly pinged. |
| **Read all button** | Adds a Fabric-safe Read all pill under Direct Messages to acknowledge servers, DMs, or both via ReadStateActionCreators. |
| **Reanimated 4 &amp; navigation animation engine** | Dynamically scales Reanimated timing/spring presets, BaseAnimationBuilder, bottom sheets, and React Navigation transitions. |
| **Recent channels &amp; DMs switcher** | Maintains a local 20-item MRU ring buffer of visited channels and DMs with 1-tap Jump to Previous Chat. |
| **Reduce chat &amp; sticker motion** | Enables reduced-motion hints in Discord UI stores to calm heavy chat shimmer animations and save battery. |
| **Remove anything UI editor** | Interactive removal mode for hiding unused UI slots (Shop/Nitro/Quests/Orbs, composer extras, DM call buttons, quick reactions) with 1-tap restore. |
| **Reveal masked &amp; suspicious links** | Annotates Markdown [label](url) links with their true destination host domain to guard against phishing links. |
| **Reverse image search** | Launches Google Lens, SauceNAO, TinEye, IQDB, or Yandex reverse search from message images, stickers, avatars, and server icons. |
| **Role info, copy &amp; cached members** | Inspects role hex colors, IDs, mentions, and locally cached members in GuildMemberStore plus 1-tap Copy Roles. |
| **Role options &amp; quick copy sheet** | Adds quick role hex color, ID, position, and human-readable permission summary copy helpers on member and role inspection sheets. |
| **Safe screenshots redactor** | Anonymizes visible usernames (User 1, User 2), strips avatars, and redacts tokens, payment cards, emails, phones, and IPs locally. |
| **Save avatars, banners &amp; server icons** | Provides 1-tap full-resolution download and CDN link copying for user avatars, server avatars, banners, and guild icons. |
| **Save message attachments** | Adds sequential 1-tap attachment saving to Downloads via Discord's NativeMediaManagerModule. |
| **Scheduled quiet hours** | Silences in-app notification sounds and banners during a daily local time window without modifying your online presence. |
| **Scrollable expanded message bar** | Clamps expanded chat composer height to visible viewport with scrollEnabled and nestedScrollEnabled and resets cleanly on channel switch (fifix 0.1.17 #12 upstream sync). |
| **Search message on web** | Builds safe encoded search URLs for Google, DuckDuckGo, Wikipedia, or YouTube directly from message hold menus. |
| **Selective copy &amp; quote to draft** | Supports selecting partial text from a message to copy or quote ('&gt; ...') straight into the active channel draft. |
| **Send audio files as voice messages** | Converts local audio files on Android 10+ into OGG/Opus with a 256-bin waveform via the native bridge so they send cleanly as voice messages. |
| **Send messages silently (@silent)** | Prepends Discord's official @silent prefix to outgoing messages so recipients are not pinged with notification sounds. |
| **Send safety &amp; secret guard** | Blocks accidental outgoing leaks of Discord auth tokens, private keys, or payment card numbers before submission. |
| **Server &amp; chat header clock** | Displays a subtle live 12h/24h local or chosen-zone clock next to channel titles inside the chat header. |
| **Server info &amp; member count sheet** | Reads GuildMemberCountStore and GuildStore locally to display online/total counts, creation date, boosts, features, and cached friends. |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Discord X0R' Aurora X0R v2 control hub (accessible via floating X0R pill, launcher shortcut, and zaxor-discord://settings) and injects the zero-hardcoded-Metro-ID Hermes HBC98 runtime with native FileModule live bridge.<br><sub>Options: Default settings language</sub> |
| **Share message as formatted quote** | Formats messages with author and timestamp and invokes Android's native Share sheet cleanly. |
| **Show device indicators** | Reads PresenceStore.getClientStatus to display status-colored desktop, mobile, and web indicators beside usernames. |
| **Show file sizes when attaching** | Overlays formatted file sizes on media picker tiles before attaching photos or videos. |
| **Show me your name format** | Displays @username next to display names and server nicknames in chat rows using prototype-preserving author clones. |
| **Show owner &amp; mod staff tags** | Resolves Owner, Admin, Manager, and Mod labels locally from GuildStore/GuildRoleStore permissions and renders compact pills. |
| **Show pronouns next to names** | Displays Discord's native profile pronouns field beside usernames directly inside chat rows (100% local by default). |
| **Show timeout duration badges** | Reads communicationDisabledUntil locally from GuildMemberStore and shows remaining timeout duration next to timed-out users. |
| **Show voice participant count before joining** | Computes active voice-channel participant counts locally from VoiceStateStore and surfaces count badges before join confirmation. |
| **Skip block &amp; ignore confirmation** | Streamlines BlockConfirmationActionSheet and IgnoreConfirmationActionSheet for rapid anti-spam/harassment blocking. |
| **Skip pin &amp; unpin confirmation** | Skips the repetitive confirmation popup when pinning or unpinning chat messages. |
| **Smart clipboard paste inspector** | Inspects pasted clipboard text to strip tracking parameters, warn on secrets/PII, and detect raw multi-line code blocks before send. |
| **Soften harsh dark role colors** | Gently lifts low-contrast dark role colors toward legible pastel tones on OLED dark backgrounds. |
| **Split long messages automatically** | Automatically splits outgoing messages over 2000 characters on clean newline/word boundaries into sequential messages. |
| **Startup, heap &amp; upload-stall profiler** | Captures AppStartPerformance timings, live Java/Native/PSS memory stats, Android 11+ ApplicationExitInfo reports, and a 60s stalled-upload watchdog. |
| **Strip trackers from copied links** | Removes utm_*, fbclid, gclid, si, and igsh tracking parameters whenever copying links to the clipboard. |
| **Suppress link previews on send** | Wraps bare outgoing URLs outside code blocks in &lt;url&gt; so Discord omits large link preview cards. |
| **System &amp; custom emoji pack** | Renders Unicode emojis using your phone's emoji font or an imported OpenType color-emoji font (CBDT/COLR/sbix/SVG) via structural asset:///emoji- discovery while keeping custom server emojis untouched. |
| **System &amp; custom font override** | Replaces Discord's bundled gg sans family with your system font or a validated .ttf/.otf file via structural ReactFontManager discovery (preserves weights, italics, and monospace code blocks). |
| **Tap @mentions in composer** | Opens the user profile sheet when tapping an @mention or &lt;@id&gt; inside the chat input bar. |
| **Temporary quick-mute channel presets** | Adds local 15m / 1h / 8h / until-tomorrow silence presets for noisy channels without altering server notification state. |
| **Thermal &amp; low-battery governor** | Observes native PowerManager thermal status and BatteryManager level to step down 120Hz and calm heavy animations during low battery or heat. |
| **Tidy extra spaces &amp; blank lines** | Trims trailing whitespace per line and collapses 3+ consecutive blank lines outside fenced code blocks before send. |
| **Translate incoming messages** | Masks mentions, emojis, links, code, and timestamps before keyless on-demand translation with 8s timeout and bounded local cache. |
| **Translate outgoing messages (/tr)** | Translates messages prefixed with /tr &lt;lang&gt; before sending while preserving mentions, emojis, links, timestamps, and code. |
| **Typing bar avatars cap &amp; unlimited mode** | Upgrades typing avatars with 0=unlimited (Infinity) and 1-6 avatar cap plus singular/plural grammar formatting (fifix 0.1.17 upstream sync). |
| **Unfriend &amp; friend request guard** | Wraps UserProfileAlertUtils.confirmRemoveFriend and confirmCancelFriendRequest for strict confirmation safety. |
| **Unread &amp; mentions unified inbox** | Aggregates all channels and DMs with unread messages or mentions locally from ReadStateStore into a unified jump sheet. |
| **User activity watchlist alerts** | 100% passive local Flux subscriber firing toasts when watched friends come online, start typing, or post (zero extra API calls). |
| **User local timezones** | Stores per-user UTC/IANA timezones locally with minute-bucketed formatting and shows their current local time beside usernames. |
| **Video PiP &amp; media playback controls** | Adds Android Picture-in-Picture support on MainActivity, preserves MediaView configuration across PiP transitions, and declares FOREGROUND_SERVICE_MEDIA_PLAYBACK. |
| **View raw JSON data (PII-redacted)** | Inspects raw message, channel, server, profile, and role JSON locally with email, phone, and token fields redacted by default. |
| **Voice RTT ping &amp; packet-loss HUD badge** | Displays a compact non-interactive latency and packet-loss telemetry badge during active voice calls. |
| **Voice call sleep timer** | Local 15-120 minute countdown timer displaying a 1-minute warning before cleanly disconnecting from voice. |
| **Voice call timer &amp; alone alert** | Tracks active voice session duration and alerts when everyone else leaves the voice channel. |
| **Voice call wellness suite** | Unified voice companion with post-call duration summary, alone alert, muted-join reminder, join count, late-night notice, and session total. |
| **Voice channel join &amp; leave alerts** | Displays subtle join and leave toasts for your active voice channel and maintains a local chronological session log. |
| **Voice channel options (volume/output/sounds)** | Applies preferred call volume, preferred audio output device, and muted join/leave sound cues on voice connect (zero paid soundboard bypass). |
| **Voice channel status editor** | Adds voice channel status editing to voice channel hold menus (enforced by Discord server permissions). |
| **Voice mono downmix &amp; spike limiter** | Accessibility voice suite providing mono downmix hints, sudden volume spike ceiling protection, and live active Bluetooth audio telemetry. |
| **Voice volume boost (up to 400%)** | Raises local WebRTC per-user and stream volume slider ceilings above 200% up to 400% for quiet microphones. |
| **Volume-key push-to-mute in calls** | Active only during active voice calls: double-pressing Volume Down toggles microphone mute immediately with haptic feedback. |
| **Zero-clutter compact member sidebar** | Strips decorative activity subtext, custom status clutter, and flair from member sidebar rows for denser, smoother scrolling. |

---

## Duolingo (com.duolingo)

<img src="https://publicmetadata.co.uk/com.duolingo" width="48" height="48" alt="">

**Supported versions:** `6.107.4` `6.106.7` `6.106.6`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Replaces Duolingo's dark slate surfaces (#131F22) with pure OLED black (#000000) and pure black navigation bars. |
| **Change package name (Side-by-side clone)** | Installs Duolingo X0R alongside official Duolingo by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Duolingo.<br><sub>Options: Custom app name</sub> |
| **Disable dynamic app icon** | Removes disabled streak-nag activity aliases from AndroidManifest so the app icon never auto-switches. |
| **Disable reminder notifications** | Opt-in patch removing POST_NOTIFICATIONS permission to silence daily streak reminder prompts. |
| **Disable tracking &amp; ad SDKs** | Neutralizes Sentry, Adjust, Firebase Analytics, and third-party ad network initializers while preserving FacebookContentProvider for OAuth login. |
| **Duolingo X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, Study Focus Timer &amp; OLED Night Dimmer) with floating X0R pill and zaxor-duolingo://settings deep link. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode for silky animations. |
| **Keep screen awake while studying** | Keeps the screen awake during lessons and listening drills. Toggleable live in the X0R Hub. |
| **OLED Night Dimmer** | Adds an adjustable warm amber eye-protection screen overlay (0–65%) inside the Duolingo X0R Hub. |
| **Study Focus Pomodoro Timer** | Adds a 15/25/45-minute Pomodoro study session timer inside the Duolingo X0R Hub with live pill countdown. |

---

## Facebook (com.facebook.katana)

<img src="https://publicmetadata.co.uk/com.facebook.katana" width="48" height="48" alt="">

**Supported versions:** `589.0.0.103.55`

| Patch | Details |
|---|---|
| **AMOLED pure black dark theme** | Maps Facebook dark gray surfaces in res/values*/colors.xml to pure #000000 OLED black at patch time while preserving Light Mode. |
| **Accessibility Contrast &amp; Touch-Target Enlarger** | Expands cramped clickable controls smaller than 48dp via Android TouchDelegate for comfortable one-handed accessibility. |
| **Advanced feed content &amp; source filters** | Wires schema-keyed GraphQLStory accessors (message, actors, attachments, attached_story, feedback) into the feed funnel for allowlists, blocked sources, and content filtering. |
| **Allow screenshots on restricted screens** | Clears Facebook-imposed FLAG_SECURE window restrictions when enabled (never overrides your own X0R Recents Shield, opt-in). |
| **Anti-Doomscroll Session Budget &amp; Reel Limiter** | Tracks daily foreground minutes and Reels played locally via lifecycle &amp; FbGrootPlayer hooks with configurable break reminders. |
| **App icon in Android recent apps** | Sets your chosen Facebook X0R launcher icon on Android Recents cards instead of Facebook's default gray badge (HushFacebook #697 upstream sync). |
| **Ask before liking or following** | Requires a double-tap confirmation within 4 seconds before executing accidental Like, Reaction, or Follow actions across posts, comments, and Reels. |
| **Aurora Hub &amp; quick shortcuts in Menu** | Injects an Aurora X0R Settings entry bar directly into Facebook's Bookmarks Menu screen. |
| **Auto-mute autoplay videos on cellular data** | Checks ConnectivityManager.isActiveNetworkMetered() to automatically mute feed and Watch autoplay videos on cellular data while keeping Wi-Fi audio intact. |
| **Biometric/PIN lock &amp; Recents shield** | Protects Facebook with BIOMETRIC_STRONG + PBKDF2-100k PIN lock (BOOT_COUNT tamper-proof lockout) and FLAG_SECURE Recents Shield (opt-in). |
| **Block Instant Games ads** | Rejects interstitial, banner, and rewarded ad requests in Facebook Instant Games' Quicksilver bridge with standard ADS_NO_FILL responses. |
| **Block ad prefetch &amp; Audience Network** | Stops all 7 background WorkManager ad-prefetch and on-device ML ad-ranking jobs to save battery and mobile data. |
| **Block ad telemetry &amp; Advertising ID** | Stops AdsScreenshotController, AppInstallTracker, LatStatusJob, PrivacySandbox jobs, ad-ID mutation senders, and returns a null row from AttributionIdProvider. |
| **Block background-return feed refresh** | Prevents Facebook from discarding your scroll position and auto-refreshing the News Feed when returning from background. |
| **Block promotional notifications** | Suppresses noisy promotional push notifications (trending videos, memories, PYMK, highlights, registration nags) by NotificationType while keeping messages, comments, friend requests, and login alerts. |
| **Block screenshot &amp; recording detection** | Blocks Facebook's shared ScreenshotContentObserver and Android 14/15 screen-capture &amp; screen-recording callbacks app-wide (API 26-safe). |
| **Bottom-anchored navigation tab bar** | Anchors the main navigation tab strip to the bottom of FbMainTabActivity with safe system inset padding for ergonomic one-handed reach. |
| **Clean up Facebook chat list** | Hides Active Now/Notes trays, Meta AI search bar button, and push upsell banners from Facebook's built-in Chats inbox. |
| **Clean up Reels overlays, chips &amp; burn-in guard** | Declutters Reels remix/Edits chips, Follow/Subscribe buttons, floating comment bubbles, and search pills. |
| **Clean up story viewer** | Removes quick-reply suggestions, attribution credits, Follow/Subscribe chips, end-card prompts, and Up Next overlays in Stories. |
| **Coexist with Meta apps &amp; restore trust** | Renames shared Meta permissions (FB_APP_COMMUNICATION &amp; ACCESS) so Messenger/Lite stay installable, restores re-signed own-UID self-trust (PackageSigners + FBNS), and skips MprotectCode/InitCrashLoopMitigation on x86 translated hosts. |
| **Comment actions &amp; auto-expand reply threads** | Auto-expands comment reply threads and streamlines comment UFI actions via CommentSection &amp; CommentsUFIInlineDownvotePlugin. |
| **Comment composer &amp; inline clutter cleaner** | Hides GIF/Sticker buttons, emoji guide bars, Meta AI suggestion pills, Related Groups, and inline feed comments via plugin sockets. |
| **Comment sheet layout &amp; compact options** | Adds compact row density, clearer timestamps, and streamlined reaction-strip layout overrides for comment sheets. |
| **Compact nested comment reply indentation** | Tightens deep nested comment reply margins so multi-level reply threads remain readable on narrow screens. |
| **Custom Home header text** | Replaces the top-left 'facebook' wordmark on Home (WordmarkNavigationBar) with your own custom text or hides it. |
| **Custom accent color** | Replaces default Facebook blue across FDS and Mig color resolvers with your chosen accent hex color. |
| **Custom badge, logo &amp; active tab colors** | Recolors notification badges, Home wordmark logo, and active tab icons via FDS theme token resolution. |
| **Custom launcher app icon** | Adds toggleable launcher icon aliases in AndroidManifest.xml and guards PackageManager.setComponentEnabledSetting so Facebook never resets your chosen icon. |
| **Default comment sort order** | Overrides default comment sort order on FetchFeedbackParams &amp; FetchSingleStoryParams to All Comments or Newest. |
| **Default playback quality** | Applies your chosen default video resolution (1080p/720p/480p/360p) via HeroServicePlayer.setCustomQualityInternal and AbrContextAwareConfiguration. |
| **Disable Audience Network** | Disables all 5 Audience Network IPC components in AndroidManifest.xml and intercepts AudienceNetworkRemoteAPIsSetup so Facebook stops serving ads inside other apps. |
| **Disable Play Store updates** | Raises manifest versionCode to Int.MAX_VALUE so Google Play never offers conflicting updates while restoring the real versionCode inside Facebook (opt-in). |
| **Don't save search history** | Prevents Facebook from saving typed queries and opened profile visits to your search history and Recent list. |
| **Don't send reel watch history** | Blocks FbShortsSeenStateMutation, SfdVideoPositionWatchedMutation, view-time beacons, and media_playback_compound Falco events. |
| **Double-tap edges to skip (Reels)** | Enables double-tap left/right edge skipping inside the Reels viewer by hooking edge-skip eligibility flags. |
| **Download any photo** | Unlocks native photo downloads and injects a 'Save photo (Facebook X0R)' action into post three-dot menus. |
| **Download any reel** | Captures Reels VideoPlayerParams streams and adds native Reel download actions to post &amp; Reel menus. |
| **Download any story** | Unlocks Story photo &amp; video saving in StoryViewerMoreButtonCallback and captures active Story media streams. |
| **Download any video** | Captures VideoPlayerParams media streams and injects a 'Download video (Facebook X0R)' action into post three-dot menus. |
| **Feed scroll position &amp; crash-restore bookmark** | Locally persists the last viewed feed story ID and timestamp on FbMainTabActivity to restore reading context after restarts or crashes. |
| **Fix internal links after re-signing** | Lets Meta's TrustedApp family checks accept this re-signed app itself (strictly Process.myUid()), fixing internal Bloks deep links such as saved Marketplace listings (GPL-3.0 upstream credit: Just-a-lurker/facebook-morphe-patches). |
| **Floating X0R pill &amp; double-back guard** | Adds a draggable in-window frosted 'X0R' quick-access pill (zero overlay permission) plus a root-only double-Back exit guard on FbMainTabActivity. |
| **Fold long text** | Folds overly long comments and posts down to a configurable line limit via CommentBodyTruncationUtil. |
| **Followed-only Reels &amp; strip mid-cards** | Strips 'Threads you might like' and promo mid-cards from Reels pages and supports followed-only filtering. |
| **Following feed on Home** | Replaces ranked top_stories Home feed requests with chronological most_recent posts from people, groups, and Pages you follow (opt-in). |
| **Force dark mode (tablet &amp; fold fix)** | Forces Facebook's fb.e2e.enable_dark_mode controller ON so tablets and foldables never get stuck in light mode. |
| **Frame step seeking** | Hooks FbGrootPlayer frame-accurate seek pipeline for step-by-step paused video inspection. |
| **Gestures for comments, text selection &amp; quick react** | Wires FbFragmentActivity touch dispatch &amp; comment/reaction gesture anchors for quick comment open and selectable post text copy. |
| **Hide AI-detected posts** | Filters News Feed posts and Reels carrying Facebook's ai_generated_detected_info or creator self-disclosed AI metadata. |
| **Hide Create Story &amp; Create Reel prompt cards** | Strips Create Story and Create Reel callout prompt cards from feed top surfaces and the Stories tray. |
| **Hide Marketplace &amp; Watch promo banners** | Filters promotional carousel headers, upsell cards, and promo banners from Marketplace and Watch feeds. |
| **Hide Memories &amp; Throwback cards** | Removes On This Day / Throwback promotional memory cards from the News Feed (opt-in). |
| **Hide Menu promotions** | Removes upsell banners, Meta Verified promos, and 'Also from Meta' sections from Facebook's Menu tab. |
| **Hide Meta AI &amp; AI summaries** | Hides Meta AI feed cards and AI prompt units (XFBFBImplicitMetaAIFeedUnit) across the News Feed. |
| **Hide Meta AI comment summaries** | Removes Meta AI comment summaries from the top of comment sheets and inline below posts via plugin socket filtering. |
| **Hide Meta AI in Search** | Removes Meta AI answer modules and AI summary cards from Facebook Search results pages. |
| **Hide Meta AI questions under posts** | Suppresses Meta AI deep-dive question pills and below-caption AI prompts via DeepDivePillSocket and FeedStoryCtaSelectorSocket. |
| **Hide Meta upsells &amp; cross-app nags** | Suppresses Threads, Edits, Meta Verified after-post sheets, Forum interstitials, and Imagine Me cross-app promos. |
| **Hide People You May Know in Groups &amp; Search** | Extends People You May Know and friend-suggestion module filtering into Groups feeds and Facebook Search results. |
| **Hide Reels in news feed** | Removes inline Reels short-video shelves inserted between friends' posts in the Home News Feed. |
| **Hide Reels with fewer than N likes** | Filters low-engagement Reels below your chosen minimum like threshold (default 100, range 1..999,999) out of the Reels tab (HushFacebook #693 upstream sync). |
| **Hide Show your support Stars pill on Reels** | Removes Facebook's Stars tipping promotional pill ('Show your support') below Reel and Watch captions while preserving organic labels (HushFacebook #689 upstream sync). |
| **Hide Stories tray in feed** | Hides the top Stories tray (StoriesTrayFeedUnit / DiscoverFeedUnit) in the News Feed for a minimal posts-only layout (opt-in). |
| **Hide affiliate product links** | Removes floating affiliate product cards, commission badges, shop CTAs, and affiliate comment cards across posts and Reels. |
| **Hide carrier data banners** | Hides Facebook Flex carrier Data mode and Free mode banners at the top of the feed (opt-in). |
| **Hide chat read receipts** | Prevents in-app Facebook chats from sending Mailbox markAsReadThreadWithThreadIdentifier receipts while returning a valid future. |
| **Hide navigation tabs** | Filters Facebook's NavigationConfig shown-tab builder so you can hide Friends, Groups, Marketplace, Gaming, or Notifications tabs. |
| **Hide post prompts &amp; UI clutter** | Hides 'Are you interested?' bumpers, header Follow/Join links, easy-hide X button, and friend reaction bubble overlays on posts. |
| **Hide posts by custom keywords** | Filters News Feed posts matching custom comma-separated keywords configured live inside Facebook X0R Aurora Hub (opt-in). |
| **Hide profile notes** | Filters Bloks profile Notes bubble strips from profile headers. |
| **Hide reel interest prompts** | Suppresses 'Are you interested in this reel?' overlay bumper prompts interrupting Reels playback. |
| **Hide seen posts** | Remembers scrolled-past posts locally for 7 days via ViewportLoggingHandler's dwell gate and drops them on News Feed reloads (opt-in). |
| **Hide sponsored Marketplace listings** | Filters boosted and sponsored Marketplace listings on React Native's FBTigonCallbacks networking bridge and blocks Marketplace video ad drawers. |
| **Hide sponsored posts (Feed)** | Filters Sponsored, Promotion, and FBMultiAdsFeedUnit edges cleanly at the shared GraphQLFeedUnitEdge funnel without leaving blank gaps. |
| **Hide sponsored profile posts** | Removes sponsored ads inserted between posts on user profiles and Pages using schema-invariant GraphQLStory sponsored_data lookup. |
| **Hide sponsored reels** | Removes sponsored Reels, ReelsAdPool vends, profile reel ads, and instream mid-roll ad-break fetches across Watch &amp; Reels. |
| **Hide sponsored search results** | Strips SEARCH_ADS, TOP_POSITION_SEARCH_ADS, and MARKETPLACE_BOOSTED_LISTING_SEARCH_ADS modules from Facebook Search results pages. |
| **Hide sponsored stories** | Removes sponsored ad cards from the Stories viewer across all four verified bucket insertion sources without touching friends' stories. |
| **Hide story &amp; live rings** | Suppresses Story and Live rings around avatars on FeedStoryRingComponent, comments, and FDSProfilePhoto. |
| **Hide suggested &amp; PYMK posts** | Hides 'Suggested for you', Groups You Should Join, Quick Promotions, and People You May Know rows from the News Feed. |
| **Hide suggested stories** | Filters suggested non-friend story buckets and prompt cards out of the Stories tray. |
| **Hide tab badges** | Clears red dots and numeric counters across Facebook tabs, the launcher app icon badge, and the profile switcher badge (opt-in). |
| **Hide the Feeds header** | Hides the top navigation bar on the chronological Feeds tab via FeedFiltersFragment.shouldInitializeNavBar. |
| **Hide the Get Messenger card** | Hides the 'Get the Messenger app' upsell banner card at the top of in-app Facebook Chats. |
| **Hide the Reels tab** | Removes the Watch/Reels navigation tab cleanly from NavigationConfig without shifting or breaking layout. |
| **Hide the Reels tab dot** | Clears the unread red dot and counter badge on the Reels/Video navigation tab while leaving other tabs untouched. |
| **Hide typing indicator** | Hides typing indicators in in-app Facebook chats and comment boxes via Mailbox setter and Redex-annotated typing runnables. |
| **Hide, resize &amp; square-crop profile pictures** | Customizes profile picture rendering and corner radius across posts, comments, and friend lists. |
| **Hold back analytics, Papaya ML &amp; sensor uploads** | Holds back FBPapayaJobService federated ML jobs, XAnalytics uploads, CameraRoll cloud processing, and always-on motion sensor listeners. |
| **Hold reel for 2x speed** | Enables press-and-hold 2x playback speed on Reels with configurable speed multiplier and suppresses repeating 2x NUX hints. |
| **Install beside stock Facebook (Clone)** | Renames package (default com.facebook.katana.x0r), all Facebook-owned permissions, all 31 provider authorities, task affinities, push categories, launcher label, and DEX authority literals for side-by-side coexistence with preinstalled stock Facebook.<br><sub>Options: Clone package name, Clone app label</sub> |
| **Keep feed videos muted** | Keeps feed and story videos muted across sessions and after closing fullscreen video playback. |
| **Keep playing in background** | Enables BackgroundPlaybackManager eligibility and prevents FbGrootPlayer from pausing when Facebook moves to the background or screen turns off. |
| **Keep post dates** | Disables Facebook's rotating subtitle experiment under poster names so post dates stay consistently visible instead of turning blank. |
| **Keep progress bar &amp; controls visible** | Forces scrubbers to stay visible on short and long Reels and suppresses FeedFullscreenVideoControlsPlugin auto-hide. |
| **Likes and reactions Activity Log shortcut** | Adds a one-tap shortcut straight to Facebook's Likes &amp; Reactions Activity Log inside the X0R Hub and launcher quick actions (HushFacebook #677 upstream sync). |
| **Link Forensics &amp; Clean-URL Preview Sheet** | Intercepts BrowserLite external links to display unwrapped destination URLs and stripped trackers (fbclid/utm_*/mibextid) before opening. |
| **Liquid glass floating tab bar** | Styles FbMainTabActivity's bottom navigation bar as a frosted liquid-glass capsule without breaking navigation layout (opt-in). |
| **Local Per-Group &amp; VIP Priority Feed Lenses** | Instant client-side feed lens switcher (All / VIP Authors / Groups Only / Text &amp; Links Only) inside the News Feed funnel with zero signals to Meta. |
| **Local Reading &amp; Focus Mode** | Distraction-free Quiet Feed preset hiding Stories, Reels, and PYMK alongside an optional grayscale ColorMatrix layer on active Activities. |
| **Local chat background color &amp; gradient** | Paints a local-only solid or gradient background in MsysThreadViewFragment without modifying shared thread themes. |
| **Local friends list diff tracker** | Passively snapshots your All Friends list locally when scrolled to the end to detect removed friends (zero network calls). |
| **Longer music on photo stories** | Extends music clips added to photo Stories from 15 seconds up to 30 seconds. |
| **Marketplace-only mode** | Collapses the tab bar to Marketplace + Menu and skips background Home feed prefetching. |
| **Material You dynamic theme** | Maps Android 12+ wallpaper Material You system_accent1 tonal colors onto FDS and Mig theme resolvers. |
| **Memory-safe image decode cap** | Routes BitmapFactory decode calls through a bounded memory-pressure guard enforcing safe downsampling and RGB_565 config on low-RAM Android devices. |
| **Newest reels first** | Sorts loaded Reels tab items newest-first in place inside FbShortsUDDCSRRanker. |
| **OLED night dimmer &amp; 120Hz refresh** | Adds an in-window warm/dim OLED comfort filter (with optional dusk-to-dawn auto-night, zero overlay permission) plus 120Hz display refresh selection. |
| **Offline Private Bookmark Vault** | Adds a 'Save to Private Vault (X0R)' action to post menus storing bookmarks locally with JSON export — completely invisible to Meta's Saved graph. |
| **Open Messenger from top bar &amp; chat routing** | Routes top-bar Messaging button taps directly to the standalone Messenger app when installed. |
| **Open comments at full height** | Expands PopoverParams comment sheets to full height and bypasses cramped split-screen video comments. |
| **Open in Facebook from share menu** | Adds 'Open in Facebook' to Android's share sheet to open shared facebook.com / fb.watch URLs straight into Facebook X0R. |
| **Open on chosen tab** | Overrides StartupDestinationRouter and target_tab_id so Facebook launches directly onto Feeds, Marketplace, Groups, or Notifications. |
| **Open web links in external browser** | Redirects external web links launched in BrowserLiteDIActivity &amp; BrowserLiteActivity directly to Android's default browser with tracking removed. |
| **Original quality chat media** | Sends JPEG photos and videos up to 25 MB in in-app Facebook chats without re-compression via DefaultMediaTranscoder. |
| **Photo carousel in feed** | Switches multi-photo post collage grids to a horizontal swipeable carousel using MultiMediaAttachmentHScrollPlugin. |
| **Picture-in-picture mode** | Enables Android supportsPictureInPicture on FbMainTabActivity &amp; ImmersiveActivity and unlocks Facebook's Reels/Video PiP eligibility checks. |
| **Pinch to zoom media &amp; profiles** | Enables two-finger pinch-to-zoom across Stories, videos, photos, and ProfileFragment via ScaleGestureDetector. |
| **Post &amp; reel three-dot menu filter** | Filters promotional rows from post three-dot menus and expands collapsed post menus on first tap. |
| **Post action buttons customizer** | Hides Messenger 'Send message' dwell CTAs below posts and disables empty-space UFI wrapper taps opening comments. |
| **Pre-Upload Photo EXIF &amp; GPS Stripper** | Strips GPS coordinates, camera model, timestamps, and APP1/COM EXIF segments from JPEG bytes before DefaultMediaTranscoder uploads images. |
| **Quick copy post clean text &amp; link** | Adds a one-tap post overflow menu action copying clean post text and tracking-stripped permalink URL. |
| **Quiet Hours &amp; Scheduled Profile Automator** | Local time-of-day policy engine automatically elevating quiet-feed, muted videos, hidden Reels dots, and HDR clamping during scheduled hours. |
| **Reels playback: Force Original Audio &amp; no loop** | Disables Meta AI audio dubbing (enableAudioDubbingSupport), stops infinite Reel looping (shouldLoopVideo), and suppresses 'Still watching?' and slow-connection toasts. |
| **Remember reel playback speed** | Persists your chosen playback speed across Reels swipes instead of resetting to 1x on every new Reel. |
| **Remove gap above Marketplace listings** | Trims duplicated top status-bar safe-area padding in ReactSafeArea so Marketplace listings sit flush below the status bar. |
| **Resume long videos** | Remembers playback position locally for long videos via FbGrootPlayer bind, seek, and release hooks keyed by VideoPlayerParams. |
| **Round stories tray** | Compacts rectangular Stories tray tiles into a circular Instagram-style row on StoriesHScrollComponent. |
| **Route Instagram links to installed clone** | Resolves instagram.com links via Android's user-chosen Instagram handler (including com.instagram.x0r side-by-side clones) instead of forcing stock com.instagram.android (HushFacebook upstream sync). |
| **Sanitize shared links (strip tracking)** | Unwraps l.facebook.com redirects and strips mibextid, extid, sfnsn, fbclid, and utm_* tracking parameters from copied or shared links. |
| **Save files to Downloads** | Routes PDFs and documents downloaded from posts into Android's public Downloads folder instead of Facebook's hidden private directory. |
| **Saved button in search bar** | Attaches a one-tap Saved posts shortcut button at the end of Facebook's search bar LinearLayout. |
| **Search Posts tab recovery** | Restores and prioritizes the Posts filter chip to the front of Facebook Search results. |
| **Search date range filter** | Unlocks custom date-range filtering inside SearchResultsDateRangePickerMenuFragment. |
| **Search inside profiles** | Hooks ProfileFragment.getGraphSearchQuery() to scope search queries directly inside the viewed profile. |
| **See who shared** | Adds a 'See who shared' action to the post three-dot menu wired alongside Facebook's native reshares list launcher. |
| **Settings menu** | Adds the Aurora X0R v2 Facebook X0R Settings Hub with bilingual VI/EN UI, 14 themes, Bento Ring Gauge, Quick Profiles + Undo, PIN/Dimmer/Keyword controls, EXTRA_IS_SENSITIVE JSON Backup, internal Deep Link (zaxor-facebook://settings), Launcher Shortcut, CrashGuard &amp; SecureDirectoryStream Cache Cleaner. Base dependency for all Facebook X0R patches. |
| **Share sheet items customizer** | Filters unwanted share targets (such as Threads) from Facebook's in-app Share sheet. |
| **Share to Facebook chats** | Adds a 'Facebook Chats (X0R)' Android Share target forwarding links, photos, and videos into Facebook's built-in Chats. |
| **Show View profile on Marketplace sellers** | Forces the contextual_view_header_enabled MobileConfig flag true so every Marketplace seller page shows the View profile button. |
| **Show full post text** | Expands truncated post bodies and Reels descriptions by disabling truncation flags and raising message line limits. |
| **Skip location prompts** | Suppresses Facebook's full-screen Location Services promotional interstitial while preserving manual GPS features. |
| **Skip silent parts** | Activates ExoPlayer's native AudioSink silence-skipping mode on video and Reels playback. |
| **Smart Cache &amp; Media Disk Budget Trimmer** | Background LRU cache trimmer keeping Facebook's cacheDir under your configurable MB budget (default 250 MB) while strictly preserving login and prefs. |
| **Spoiler Shield &amp; Auto-Expiring Regex Mutes** | Enhances feed filtering with /regex/i, AND, NOT rules and auto-expiring timestamps (24h/72h/7d) for sports and TV spoiler protection. |
| **Start on x86 emulators &amp; Chromebooks** | Skips ARM-only MprotectCode and InitCrashLoopMitigation startup tasks on x86_64 Houdini/NDK translated hosts. |
| **Stop story auto-advance** | Prevents Stories from automatically advancing to the next card or bucket when the timer expires. |
| **Stop update prompts** | Blocks Facebook's in-app update prompts, Meta App Manager force-sync pushes, and chat app_max_version update nags. |
| **Stories hold-to-pause &amp; tap-zone sensitivity** | Adds configurable hold-to-pause delay threshold and left/right edge tap-zone margins inside the Story viewer. |
| **Story viewer tap navigation** | Guards StoryViewerTapController.onSingleTap against accidental center-screen story skips. |
| **Suppress explicit GC stalls (Optimize Facebook)** | Throttles explicit System.gc() and Runtime.gc() calls in Facebook DEX to eliminate forced stop-the-world scroll stutters. |
| **Switches Meta can see transparency panel** | Groups all toggles that can affect server-visible network behavior separately from strictly local UI patches for full privacy transparency (HushFacebook upstream sync). |
| **Tab bar position &amp; layout control** | Controls bottom/top tab bar placement via fb4a_bottom_tabs_override_enabled and scroll-away navigation anchors. |
| **Tag suggestions only after @** | Suppresses implicit friend-tag popups while typing ordinary words in posts and comments while keeping explicit @mentions intact. |
| **Tap shows video controls (Reels)** | Changes single-tap behavior on Reels to show/hide video controls instead of muting or unmuting audio. |
| **Tap to play (no autoplay)** | Blocks feed video autoplay on FbGrootPlayer and VideoAutoPlaySettingsChecker until you explicitly tap the screen. |
| **Thermal &amp; Low-Battery Adaptive Governor** | Monitors BatteryManager &amp; Android thermal status to automatically cap video bitrate/resolution, disable autoplay, clamp HDR, and throttle GC under load. |
| **Turn off auto-translation** | Keeps posts, comments, and Reels captions in their original language by intercepting GraphQLTranslatabilityType and caption translation flags. |
| **Turn off blinding HDR brightness** | Clamps Window.setColorMode(COLOR_MODE_HDR) and Window.setDesiredHdrHeadroom(&gt;1.0f) so HDR Reels and videos stop blinding your screen. |
| **Turn off double-tap to like** | Blocks accidental double-tap likes and heart-burst animations in GestureReactionComponent and FbShortsMutationUtil. |
| **Turn off haptics** | Silences Facebook's in-app View haptic feedback and Vibrator effect pulses while preserving system keyboard and phone vibrations. |
| **Turn off screen transitions** | Zeroes tab, sliding-panel, Activity, and photo-viewer transition animations for instant screen switching. |
| **Upload Stories in HD** | Requests high video upload quality instead of standard when publishing videos to your Facebook Story. |
| **Use system font** | Redirects Facebook's bundled custom Typeface loaders to your phone's native system font while preserving weights. |
| **Use the phone's emoji** | Renders text and chat emoji using your device's system emoji font instead of Meta's bundled typeface and remote big-emoji PNGs. |
| **Video &amp; photo CDN quality preference** | Exposes High, Balanced, and Data-Saver media quality policies wired into HeroServicePlayer, AbrContextAwareConfiguration, and media decode hooks. |
| **Video Audio Loudness Normalizer &amp; Sleep Timer** | Attaches Android LoudnessEnhancer to reduce sudden Reels volume blasts and enforces a configurable playback sleep timer on FbGrootPlayer. |
| **Video buffer &amp; ExoPlayer wakeup fix** | Tunes video LoadControl buffer watermarks and fixes ExoPlayerImplInternal's 10ms background wake-up battery drain. |
| **View stories anonymously** | Prevents Facebook from sending DirectSeenMutation story-view reports and fb_stories_visit_profile events so you stay off viewers lists. |
| **View-only comments reading mode** | Turns comment sections into calm read-only threads by hiding Like, Reply, and comment composer controls while preserving Copy and Share (HushFacebook #694 upstream sync). |

---

## Facebook Lite (com.facebook.lite)

<img src="https://publicmetadata.co.uk/com.facebook.lite" width="48" height="48" alt="">

**Supported versions:** `536.0.0.11.107`

| Patch | Details |
|---|---|
| **AMOLED bars &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%). |
| **Change package name (Side-by-side clone)** | Installs Facebook Lite X0R alongside official Facebook Lite by rewriting package name, authorities, and Meta coexistence permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Facebook Lite.<br><sub>Options: Custom app name</sub> |
| **Disable in-app browser** | Disables BrowserLiteInMainProcessActivity and BrowserLiteProxyActivity in AndroidManifest so links open externally. |
| **Disable tracking &amp; telemetry** | Removes AD_ID and AdServices tracking permissions and disables AppMeasurement receivers. |
| **Facebook Lite X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles &amp; hook diagnostics) with floating X0R pill and zaxor-fblite://settings deep link. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode for silky scrolling. |
| **Install beside Meta apps** | Namespaces shared Meta signature permissions so patched Facebook Lite installs smoothly beside Facebook, Messenger, and Instagram. |
| **Use system font** | Prevents downloaded Optimistic/InstagramSans font overrides so Android's crisp system font renders everywhere. |

---

## Gboard (com.google.android.inputmethod.latin)

<img src="https://publicmetadata.co.uk/com.google.android.inputmethod.latin" width="48" height="48" alt="">

**Supported versions:** `18.8.3.1022711984-release-arm64-v8a`

| Patch | Details |
|---|---|
| **2D cursor trackpad and lock mode** | Enables 2D spacebar cursor trackpad navigation and cursor lock mode via free_cursor / free_cursor_lock_mode / free_cursor_trackpadlike (GPL-3.0 credits: jasonwu1994, kveld9, assc0d3r/GLYPHCHEMY). |
| **AI Writing Tools and stylization** | Opt-in toggle exposing Gboard AI Writing Tools &amp; text stylization flags on AICore-capable phones (defaults OFF to avoid AICore startup crashes; GPL-3.0 credit: jasonwu1994). |
| **Agentic dictation and Rambler toolbar** | Opt-in toggle unlocking experimental Agentic Dictation &amp; Rambler toolbar flags (GPL-3.0 credit: JZ6/Flexboard, assc0d3r/GLYPHCHEMY). |
| **Block telemetry and diagnostics** | Runtime-toggleable neutralization of Google Primes LifeboatReceiver, NativeCrashHandlerImpl, AppDoctorReceiver, and adwords.google.com / reportingwidget.google.com literals (GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Bluetooth microphone and advanced voice** | Enables Bluetooth microphone dictation setting and longform voice typing flags (GPL-3.0 credit: jasonwu1994, kveld9, assc0d3r/GLYPHCHEMY). |
| **Change package name (Side-by-side clone)** | Renames Gboard's package, ContentProvider authorities, custom permissions, process tags, and XML authority references so Gboard X0R installs alongside stock Gboard (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, JZ6/Flexboard).<br><sub>Options: Clone package name</sub> |
| **Close proactive suggestions button** | Adds an (X) dismiss button to proactive suggestion chips via enable_close_proactive_suggestions_access_point (GPL-3.0 credit: JZ6/Flexboard, jasonwu1994). |
| **Compact suggestion strip density** | Tightens suggestion strip vertical height and density via Dynamic Flag Engine overrides for extra screen space. |
| **Crash handler and Safe Mode** | Installs a redacted uncaught-exception ring buffer and automatic CrashGuard Safe Mode recovery. |
| **Custom app name** | Renames Gboard's displayed app label (e.g. Gboard X0R) in the launcher and system keyboard picker.<br><sub>Options: Custom app name</sub> |
| **Custom clipboard grid columns** | Lets you switch Gboard's clipboard history grid between 1, 2, or 3 columns dynamically (GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Custom top toolbar item count** | Raises the top toolbar slot capacity (4–10 icons, live configurable) via Dynamic Flag Engine overrides on config_max_access_points &amp; config_default_access_points_num_on_bar (GPL-3.0 credit: JZ6/Flexboard, jasonwu1994, assc0d3r/GLYPHCHEMY).<br><sub>Options: Default top toolbar icons</sub> |
| **Device intelligence and email completion** | Enables local device intelligence suggestions and email provider auto-completion via the Dynamic Flag Engine (GPL-3.0 credit: jasonwu1994, assc0d3r/GLYPHCHEMY). |
| **Disable AI proofread &amp; rewrite promo nags** | Suppresses AI proofread, magic rewrite, and writing-tools promotional tooltips and banners via the Dynamic Flag Engine. |
| **Disable cloud backup** | Sets android:allowBackup=false and strips backupAgent / fullBackupContent / dataExtractionRules so typing data never syncs to Google Drive (GPL-3.0 credit: assc0d3r/GLYPHCHEMY). |
| **Disable remote Phenotype sync** | Blocks PhenotypeUpdateBackgroundBroadcastReceiver and AccountRemovedBroadcastReceiver from remotely overriding local Gboard flags (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Disable voice-typing feedback telemetry prompts** | Disables voice-typing satisfaction surveys, audio donation nags, and dictation feedback telemetry via Flag Engine &amp; guards. |
| **Expressive settings and UI polish** | Enables Material 3 Expressive settings styling and enhanced layout flags (GPL-3.0 credit: jasonwu1994, assc0d3r/GLYPHCHEMY). |
| **Extended clipboard retention TTL** | Extends unpinned clipboard history expiration from 1 hour up to 168 hours (configurable live in Clipboard Studio; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Fine-grained keypress haptic duration cap** | Caps VibrationEffect.createOneShot keypress haptic pulse durations (1–40ms) for crisp, battery-friendly tactile feedback. |
| **Floating X0R settings pill** | Displays a draggable in-window X0R quick-access badge on Gboard Settings (zero overlay permission required). |
| **Force incognito mode** | Forces Gboard into incognito mode across all apps to disable typing history and word learning (runtime toggleable, opt-in; GPL-3.0 credit: kveld9, ImNoammm, assc0d3r/GLYPHCHEMY). |
| **Grammar checker and Smart Compose** | Enables Gboard inline grammar correction and client-side Smart Compose predictions via the Dynamic Flag Engine (GPL-3.0 credits: JZ6/Flexboard, jasonwu1994, assc0d3r/GLYPHCHEMY). |
| **Harden components and strip Brella** | Removes exported WebDebugBridgeContentProvider, Brella federated-learning training services, telemetry startup initializers, and declares android.net.http.EnableTelemetry=false (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, kveld9). |
| **Hide floating sticker &amp; emoji promo badges** | Removes floating Emoji Kitchen, sticker pack, and Bitmoji promotional badges via the Dynamic Flag Engine. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode on Gboard Settings and Aurora Control Hub windows. |
| **High-contrast long-press symbol hints** | Boosts long-press secondary symbol hint contrast and opacity to WCAG AA (&gt;=4.5:1) legibility. |
| **Independent keyboard vibration** | Decouples Gboard keypress haptics from Android system Touch Feedback mute so keyboard vibration keeps working when system haptics are disabled (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Key border shapes and pill keys** | Enables pill-shaped and customizable key border geometry options via more_pill_keys (GPL-3.0 credit: jasonwu1994, ImNoammm, kveld9). |
| **Local personal text-shortcut JSON backup/restore** | Provides 100% offline personal text-shortcut storage with schema-validated JSON export and import (zero cloud sync). |
| **Memory-safe GIF &amp; sticker cache size limiter** | Enforces a configurable MB cap on Gboard GIF and sticker disk caches via symlink-safe oldest-first eviction. |
| **Modern keypress haptics** | Lowers vibration_effect_min_sdk to API 26 via the Dynamic Flag Engine to unlock crisp Android haptic tick primitives (GPL-3.0 credit: JZ6/Flexboard, jasonwu1994, kveld9). |
| **OCR Scan Text tool** | Opt-in toggle unlocking Gboard camera OCR text scanning across locales via enable_ocr &amp; enabled_ocr_language_tags (GPL-3.0 credit: jasonwu1994). |
| **OLED screen comfort dimmer** | Adds a warm amber or neutral night dimmer overlay to Gboard Settings and the Aurora Control Hub (adjustable 0–65%). |
| **Offline phrase and snippet vault** | Enables the 100% offline reusable snippet &amp; phrase vault inside the Gboard X0R Aurora Hub for instant 1-tap sensitive copy. |
| **Persist landscape split-keyboard preference** | Preserves your preferred split-keyboard layout in landscape orientation across rotations and restarts. |
| **Pure AMOLED black keyboard theme** | Replaces Gboard's dark keyboard theme stylesheets (style_sheet_color_black.binarypb &amp; style_sheet_color_common.binarypb) with pure #000000 OLED black and applies AMOLED surfaces to Gboard Settings (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, johninnld). |
| **Quick Insert / Super Insert** | Opt-in dynamic override for super_insert &amp; super_insert_vk quick-insert suggestions (off by default for privacy; GPL-3.0 credit: jasonwu1994, ImNoammm). |
| **Quick paste and clipboard in incognito** | Enables direct system clipboard quick-paste flag and allows clipboard capture/paste in incognito mode (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Raise per-clip character limit** | Raises text_clip_item_char_limit up to 100k characters per clipboard item via the Dynamic Flag Engine (live configurable in Clipboard Studio; GPL-3.0 credit: jasonwu1994, assc0d3r/GLYPHCHEMY). |
| **Raise unpinned clipboard limit** | Raises unpinned clipboard item capacity beyond stock 5/100 caps (live configurable 10–200 in Clipboard Studio; GPL-3.0 credit: jasonwu1994, kveld9, assc0d3r/GLYPHCHEMY). |
| **Redesigned access points toolbar** | Enables Gboard's Panel V2 access-points toolbar redesign via enable_access_points_menu_redesign (GPL-3.0 credit: jasonwu1994, kveld9). |
| **Remove inline translate character limit** | Removes the 200-character LengthFilter on Gboard's inline TranslateKeyboard EditTextOnKeyboard (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Sensitive clipboard auto-expire guard (60s)** | Automatically detects OTP codes, payment cards, and API tokens copied via Gboard X0R and clears them after 60 seconds. |
| **Settings menu** | Adds the Aurora X0R v3.5 'Gboard X0R' control hub (53 languages + RTL + Support Center + Toolbar/Clipboard/Snippet Studios + Safe Mode + JSON Backup) accessible via Floating X0R Pill on Gboard Settings, launcher shortcut, and zaxor-gboard://settings deep link. Also strips unsupported Android 16+ connectionless stylus XML attributes for clean AAPT2 packaging and installs the Zero-R8 Dynamic Flag Engine.<br><sub>Options: Default settings language</sub> |
| **Strip permissions and offline mode** | Opt-in manifest hardening patch removing selected privacy-sensitive permissions (Contacts, Mic, Media) or stripping INTERNET entirely for a 100% offline keyboard (GPL-3.0 credit: assc0d3r/GLYPHCHEMY, kveld9).<br><sub>Options: Remove Contacts permission, Remove Microphone permission, Remove Photos/Media permission, +1 more</sub> |
| **Voice typing in incognito** | Allows microphone voice dictation inside private fields and forced incognito mode (runtime toggleable; GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |
| **Zero bottom inset and gesture chin** | Eliminates the empty gesture-navigation chin below Gboard with live pixel padding and optional Android 11+ IME nav bar hiding (GPL-3.0 credit: kveld9, assc0d3r/GLYPHCHEMY). |

---

## Google Maps (com.google.android.apps.maps)

<img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="48" height="48" alt="">

**Supported versions:** `26.49.00.1032234246` `26.47.00.1022347503` `26.44.06.1006895251`

| Patch | Details |
|---|---|
| **1-tap driving profiles** | Adds 1-tap curated driving presets (Daily Commute, Night Driver, Privacy Shield, Pure Stock) directly inside the Zaxor Maps Customization Hub. |
| **120 refresh rate** | Lifts the 60 Hz limit Maps puts on itself, on the app and on the map, so it can run at your screen's full refresh rate (such as 120 Hz). Uses more battery, most of all while navigating. Off by default: switch it on on the Customization screen. |
| **Account sheet cleanup** | Removes the "More from this app" label from the account sheet, and keeps the sheet open when you come back from Settings or Customization or tap "Your profile", instead of dropping back to the map. |
| **Add microG-RE support** | Signs in to your Google account through microG-RE (MicroG-RE or ReVanced GmsCore), keeping the name from Change app name. Not for root installs; for original microG, use Add original microG support. |
| **Add original microG support** | Signs in through original microG on ROMs with signature spoofing. Keeps Maps' own package name; allow signature spoofing for it. |
| **Allow Morphe YouTube Music mini player** | Redirects Maps' built-in YouTube Music navigation mini-player to your modded YouTube Music package (Morphe / ReVanced / RVX) with clean scoped &lt;queries&gt; package visibility.<br><sub>Options: YouTube Music package name</sub> |
| **Allow offline maps over mobile data** | Adds a live Customization toggle to bypass the Wi-Fi-only lock when downloading or updating offline map areas over 4G/5G mobile data (off by default). |
| **Always show map scale bar** | Keeps Maps' distance scale bar permanently visible instead of auto-fading after zoom gestures. Live-toggleable in Customization. |
| **Android Auto options** | Adds an Android Auto page to the Customization screen: satellite view in the car, restoring satellite view on startup, and keeping your navatar on car screens. All three are read live, so changing one takes effect without repatching, and Maps' own settings stay the fallback. Nothing here changes Maps' entitlements or downloads extra content. |
| **Android Auto template-only app** | Optional: declares Maps strictly as an Android Auto navigation (template) app and removes legacy projection intent filters that can cause some head units to fall back to messaging. |
| **Android Auto travel modes &amp; crash guard** | Allows driving and two-wheeler routes on Android Auto without mode-mismatch errors, adds an optional motorcycle (two-wheeler) default switch, and guards re-signed builds against the private CarConnectionHandler SecurityException crash. All three options are live-toggleable in Customization. |
| **Any media app** | Navigation's Default media app (Settings &gt; Navigation) offers every music and podcast app that works with Android Auto, such as Poweramp, also where Google switches media controls off. YouTube Music and Spotify only connect to Google's own Maps. |
| **Avoid Flock cameras** | Steers driving directions around Flock cameras: when Google's route passes one, a camera-free way is worked out with BRouter, an OpenStreetMap router, and Maps asks Google again for a route through it, so Google still times and navigates the trip, and keeps it through reroutes. A detour longer than half again the distance is dropped. Off until turned on in Waze &amp; external data source, with Flock cameras; your route's start and end go to brouter.de. Trips with stops are left as they are. |
| **BYD EV battery &amp; range on navigation card** | Optional: appends your BYD EV's live battery percentage and remaining electric range (from byd-open-remote) to the navigation card status line on phone and Android Auto. Toggleable in Customization. |
| **BYD dead-reckoning motion sensors** | On BYD DiLink 3 head units lacking an uncalibrated gyroscope, bridges the car's fixed smi230 IMU into Google Maps' inertial dead-reckoning stage for smoother tunnel/low-GPS tracking. Automatically inactive on non-BYD devices; toggleable in Customization. |
| **Battery thermal &amp; overheat shield** | Displays live battery temperature and % in the HUD while Maps is open and optionally caps window brightness automatically when phone temperature exceeds 40–46 °C on sunny vehicle mounts. |
| **Battery-saver GPS accuracy diagnostic pill** | Surfaces a non-blocking diagnostic pill on MapsActivity whenever Android Battery Saver or critical low battery may throttle background GNSS accuracy, clearing automatically when OFF. |
| **Better offline maps** | Reworks the offline area picker: zooming out really selects more instead of being shrunk to Google's size cap, the box can be resized by dragging its edges and corners, a large area is split into several downloads whose true total size is shown, and areas already downloaded are drawn on the map. Can be turned off on the Customization screen. |
| **Biometric &amp; PIN app lock** | Adds an optional biometric / device-PIN lock with configurable re-lock timeout to protect saved places, Home/Work addresses, and timeline. Safely bypassed if no device screen lock is set (off by default). |
| **Black theme** | AMOLED-black theme. Pins Maps' own dark mode and its separate navigation colour scheme, and remaps colour resources, drawable fills and draw-time paints so no surface is left grey. |
| **Blue pin** | Chromium-coloured flat map pin on every in-app product logo and the search bar's leading icon. |
| **Brightness boost &amp; night dimmer** | Adds per-window outdoor brightness boost (75%–100%) for sunny mounts and an optional AMOLED night dimmer overlay (20%–75%) for glare-free night driving without extra permissions (off by default). |
| **Bypass Play Services checks** | Makes Maps' bundled Play services signature and availability checks always pass, so it runs re-signed and with Play services disabled or absent, and lets it load tiles, search and routing by sending Google's own package and certificate in the identity headers the Maps backend checks. Where Play services rejects the re-signed app, Maps degrades instead of crashing. Also skips Google's "isn't Play Protect certified" page, and with no Play services at all uses Android's own Cronet so the map still loads. |
| **Bypass in-app update prompts** | Suppresses Google Play Core in-app update checks and forced upgrade banners so patched Maps stays quiet without Play Store update nag loops. Live-toggleable in Customization. |
| **Change app name** | Sets the launcher and app-switcher name, with a choice of launcher icon styles on light or dark backgrounds.<br><sub>Options: App name, App icon</sub> |
| **Change package name** | Installs alongside stock Google Maps under its own package name. On by default, because stock Maps comes built into most phones and cannot be replaced by a patched copy.<br><sub>Options: Package name</sub> |
| **Change version code** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to prevent Google Play Store or Aurora Store from overwriting your patched Maps build. [Opt-in]<br><sub>Options: Spoofed versionCode</sub> |
| **Clean shared Maps links** | Automatically strips tracking parameters (g_st, entry, coh, g_ep, utm_*, etc.) from outgoing Google Maps share links before opening Android's share sheet. Toggleable live in Customization. |
| **Cockpit night-vision &amp; tunnel auto-dimmer** | Extends Screen Comfort with Warm Amber and Cockpit Red night-vision tints plus an ambient light sensor (&lt; 15 lux) Tunnel Auto-Dimmer for glare-free highway and tunnel driving. |
| **Custom UI display density (DPI)** | Adds an independent UI density scale selector (80%–125% DPI) in Customization so you can show more map canvas or enlarge controls on car/tablet displays without changing system DPI (Auto by default). |
| **Custom UI font scale** | Adds an independent font size selector (85%–145%) in Customization so street names, turn cards, and menus stay readable on car/motorcycle mounts regardless of system font size (Auto by default). |
| **Customization screen** | Adds a Customization row under Settings on the account sheet, with switches for the patches here that can be turned back off inside the app. |
| **Debug log export** | Optional: adds a Diagnostics row in Customization to save the last 60 seconds of Maps logs as a ZIP archive via Android's document picker. |
| **Device certification fix** | Skips Google's uncertified-device lockout screen (UncertifiedDeviceActivity) so Maps stays usable on custom ROMs, Chinese firmware, and uncertified Android head units. |
| **Digital compass &amp; parked-car radar** | Adds an offline stationary digital compass (Sensor.TYPE_ROTATION_VECTOR) and straight-line Parked-Car Radar pointing directly back to your saved parking spot from Live HUD and Customization. |
| **Disable Live Update notification** | Adds a live Customization toggle to stop Google Maps from requesting Android 15/16 promoted Live Update notifications, keeping a standard ongoing navigation notification (off by default). |
| **Disable UI haptics toggle** | Adds a live Customization toggle to disable haptic feedback vibrations in Google Maps (off by default; preserves normal haptics when disabled or Master Paused). |
| **Disable surveys &amp; shake feedback** | Suppresses HaTS satisfaction survey popups and accidental shake-to-send-feedback dialogs on rough roads or mounts. Live-toggleable in Customization. |
| **Disable video autoplay in places** | Prevents videos in place details from auto-playing to save mobile data and battery. Live-toggleable in Customization and respects Master Pause. |
| **Ditto 3D navigation vehicle** | Optional: adds an animated Ditto to the 3D vehicles picker during navigation (offers a one-time download of the Pokémon X/Y Ditto model archive on first launch). |
| **Double-back to exit** | Adds an optional Customization toggle requiring two Back presses within 2 seconds at Maps' root screen before exiting, preventing accidental exits while driving (off by default). |
| **Driving fatigue &amp; break guard** | Tracks continuous moving time offline (45/60/90/120 min presets) and displays an unobtrusive in-window rest-break banner with 1-tap snooze and automatic reset after stopping. |
| **EV arrival battery icon** | Draws EV arrival battery estimates as a color-coded horizontal battery pill with the percentage inside (green, amber, or red by level). Toggleable in Customization. |
| **Elevate right navigation buttons** | Elevates the right-side navigation buttons (Search, Sound, Report, Media) above the media player and bottom sheet during portrait turn-by-turn navigation. Toggleable and adjustable (dp) live in Customization.<br><sub>Options: Default elevation (dp)</sub> |
| **ElevenLabs voice for navigation** | Speaks navigation instructions with an ElevenLabs AI voice. Adds an "ElevenLabs voice" entry in Maps' Navigation Settings (Sound &amp; voice) and Customization Hub for API key, voice, and model. Falls back seamlessly to System TTS or Google's voice when disabled, unconfigured, or offline. |
| **Emergency SOS location card** | Adds a 1-tap offline high-contrast Emergency SOS Coordinate Card (Lat/Lng, DMS, Plus Code, altitude, accuracy, battery %) with instant Copy and SMS/App Share inside the HUD and Hub. |
| **Expand short Maps links** | Expands https://maps.app.goo.gl/... short links directly over HTTPS so shared Google Maps links open without Google Play Services or Firebase Dynamic Links. Toggleable in Customization and respects Master Pause. |
| **Find Hub people on Android Auto** | Optional: shows people sharing their location with you (Find Hub) on the Android Auto map with high-res profile photo pins (for signed-in / microG builds).<br><sub>Options: Photo pin size</sub> |
| **Flock cameras** | Puts Flock and other license plate reader cameras on the map, from OpenStreetMap -- the cameras DeFlock's volunteers map -- and chimes and shows a note when one is coming up ahead. Off until turned on in Waze &amp; external data source, a row on the account sheet, because it downloads the ones near you from an OpenStreetMap server, over the same area as the speed cameras. |
| **Follow playing media** | Navigation's media controls show what an app is playing, also apps that refuse Maps such as Pocket Casts and TIDAL. Needs notification access (Customization), not on root mount installs. |
| **GPX trip recorder &amp; coordinate toolkit** | Adds an offline GPX 1.1 trip recorder with SAF .gpx export plus Google Plus Codes, DMS coordinates, and 1-tap external map handoff (OsmAnd, Organic Maps, Waze) in the GPS HUD &amp; Customization. |
| **Hide Ask Maps &amp; Gemini search promos** | Disables Ask Maps and generative AI search opt-in prompts inside Google Maps. Live-toggleable in Customization and respects Master Pause. |
| **Hide Live View AR button** | Adds a Customization toggle to hide the AR Live View / Lens camera button from the Google Maps search bar for a cleaner map UI (off by default). |
| **Hide ads and clutter** | Hides promoted map pins (on the map, in search results and along a route) and "Sponsored" search results, Gemini's AI summaries ("Know before you go" and the review summary), the row of businesses under an address on its place sheet, the home tab's Explore feed and the Explore / Contribute / You tabs. Each can be switched back on on the Customization screen. |
| **Hide map watermark** | Adds a Customization toggle to hide the floating Google watermark logo on the map canvas (off by default; live-toggleable and respects Master Pause). |
| **Hide screenshot share sheet** | Stops Maps from opening its share sheet when you take a screenshot, restoring system scrolling screenshots. Toggleable in Customization. |
| **High-contrast turn-by-turn accessibility boost** | Enhances turn-by-turn navigation instruction cards with WCAG AAA contrast styling for bright sunlight and low-vision legibility, restoring original card styles cleanly when OFF. |
| **Home and Work shortcuts** | Adds Home and Work shortcut chips beside Maps' category carousel for one-tap routing from Offline saved places, with clean Back navigation. Toggleable at runtime in Customization. |
| **Keep screen awake** | Adds a live Customization toggle to keep the screen awake while viewing Google Maps (even outside active turn-by-turn navigation). Uses standard FLAG_KEEP_SCREEN_ON (off by default). |
| **Label search suggestions** | Shows matching local Home, Work, custom labels, saved places (by name, note, or category), and recent places above Maps' search suggestions as you type — case/accent-insensitive and 100% on-device. Toggleable at runtime in Customization. |
| **Legacy icon** | Uses the flat multicolour pin Maps had before the 2025 gradient icon as the launcher icon and on the screen Maps opens with. With Add microG-RE support, microG's C sits in the pin's circle. |
| **Light map** | Adds a Customization switch that keeps the map light while Maps' menus are dark. |
| **Live GPS speed &amp; compass HUD** | Adds a draggable Live GPS HUD overlay (speed in km/h or mph, compass bearing, altitude, GPS accuracy, and one-tap coordinate/OSM copy) visible outside and during navigation. Off until enabled in Customization. |
| **Live mobile speed cameras (Blitzer.de)** | Adds live mobile speed traps and radar alerts from Blitzer.de/Atudo directly into Maps' speed camera overlay and audio chime system. Off until enabled in Customization (Safety Cameras). |
| **Local offline route &amp; stop notes vault** | Adds a private 100% offline route and stop notes vault inside Zaxor Maps Customization for storing gate codes, fuel stops, and trip checklists strictly on-device. |
| **Location provider toggle** | Adds a Location source choice to the Customization screen: Android's own location providers, microG-RE's or Google Play services' fused provider. With Android, neither is ever asked for a location. A source that is missing or disabled is never used, so location keeps working without it. Also keeps the network (Wi-Fi/cell) provider registered when no fused provider answers, instead of GPS only, so a fix does not go stale indoors.<br><sub>Options: Default to Play services location</sub> |
| **Map region** | Adds a Customization option to pick the country the map's names and borders are shown for. |
| **Media panel can be closed** | Navigation's media button stays above the media controls, so they can be closed again; the lowered sheet ends right below them and the row of media apps scrolls. |
| **Native navigation for any Android Auto host** | Shows Maps' own car interface, as in Google's Android Auto, on any Android Auto compatible host: Google's Android Auto and community hosts such as DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE. Maps draws its map, turn and ETA cards, buttons, search, settings and route panels itself; the host shows the screen, passes touches through and supplies its keyboard for typing. |
| **Navigation TTS warmup &amp; synthesized speech** | Pre-warms the TTS engine on Maps startup so early spoken directions don't drop, and prefers synthesized street-name speech while keeping canned fallback. Toggleable in Customization and respects Master Pause. |
| **Navigation audio channel &amp; BYD routing** | Routes spoken directions to BYD DiLink's dedicated navigation stream (14) automatically on BYD head units, and lets phone users choose a separate audio channel (Alarm / Notification / Voice Call / Stock) in Customization to control navigation volume independently from music. |
| **Navigation vehicle in all travel modes** | Shows your chosen 3D driving vehicle while navigating on foot, by bike, two-wheeler, taxi, or transit instead of the plain blue arrow. Toggleable live in Customization. |
| **Night driving OLED HUD comfort dimmer** | Applies a dedicated night-driving touch-passthrough OLED dashboard HUD dimming veil on MapsActivity to reduce cabin glare and removes it cleanly when toggled OFF. |
| **Offline GPX waypoint importer** | Parses GPX &lt;wpt&gt; and &lt;trkpt&gt; waypoints from clipboard or pasted text completely offline and launches any waypoint directly in Google Maps. |
| **Offline quick waypoint &amp; place notes** | Save up to 100 private offline GPS waypoints with notes directly from the HUD or Hub with 1-tap navigation and copy, strictly excluded from portable JSON backups. |
| **Offline saved places** | Save places without a Google account, kept only on the phone: Save opens Maps' own "Place saved" sheet (Want to go, Travel plans, Starred places, Favorites, your own lists, a note), and a "Local saved" row on the account sheet rebuilds Maps' You tab -- your recent places, your lists and labels (Home, Work, your own) -- with export and import (backup file, KML, Google Takeout's saved lists and Saved Places.json, several files or the whole Takeout .zip at once). It also has a Timeline: where the phone has been, grouped into days and visits, kept only on the phone, with GPX export. Recording is off until switched on there; it shows a notification while it runs. With Add microG-RE support, Maps' own Save keeps syncing to your account and Local saved instead copies the account's saved lists to the phone (Pull from Google account). |
| **Open external map links** | Lets Google Maps open Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes links directly by translating them offline into geo: URIs (zero network calls; respects Master Pause). |
| **Orientation lock &amp; immersive mode** | Adds live screen orientation lock (Portrait, Landscape, Reverse Landscape, Full Sensor) and edge-to-edge immersive fullscreen mode on MapsActivity (off by default). |
| **Parking spot saver &amp; timer** | Adds an offline parked-car pin saver with floor/bay notes, meter countdown badge in the Live GPS HUD, and one-tap walk-back directions (never uploaded or exported in backups). |
| **Personal speed limit alert** | Offline configurable personal speed ceiling (40–120 km/h) with Live HUD red flash warning and optional audible chime cooldown for highways and motorbikes without needing online speed-limit data. |
| **Picture-in-picture toggle** | Adds a live Picture-in-picture ON/OFF switch in Customization. Turn it off so navigation does not open a floating mini window when leaving Maps (default ON, matching stock Maps). |
| **Pokémon GO auto-catcher stats** | Optional: shows your Pokémon GO auto-catcher's catches, spins, and runaways in a compact draggable card over the map (requires standard Android notification access when Pokémon GO is installed). |
| **Power saving mode** | Brings the Pixel-only power saving mode to every phone: while driving with navigation, press the power button and Maps shows only key information such as the next turn on a black screen. Turn it on or off in Settings &gt; Navigation &gt; Power saving mode. Pixels that have it built in keep Google's own version unless Power saving mode is turned on in Power Saving Options, a row on the account sheet under Customization, which also has: a navigation button that opens the power saving screen without locking the phone, switching to it by itself when idle, a speedometer on it, a lower frame rate, and its black map in navigation or all over Maps. |
| **Proxy** | Adds a Proxy screen to Customization that sends Maps' own traffic, map data included, through an HTTP proxy -- for example Orbot's (127.0.0.1:8118) to use Tor. Map data never falls back to a direct connection: if the proxy stops, Maps stops loading. Needs a recent Play services network engine (Cronet); Maps warns when it cannot take the proxy. |
| **Receive alerts from a third-party application** | Receives road alerts, current speed, speed limits and average-speed zones from a third-party application through an extendable provider interface, and shows them as map pins, car pills, chimes and voice. Today it supports the patched Waze (De-Waze) and Flitsmeister from Dutch App Patches (gitlab.com/johninnld/nl-morphe-patches), plus bearinmind's Waze Share alerts with Maps feed; further providers can be added. Choose a provider in Waze &amp; external data source; external data is off by default. Updated patched providers start silently and are monitored while Maps is in use. Complete provider setup and location permissions once. |
| **Recents &amp; screenshot privacy shield** | Adds live privacy shield modes to blank Maps' thumbnail in Android Recent Apps (keeping screenshots working on Android 13+) or enable full FLAG_SECURE screenshot blocking (off by default). |
| **Rectangle shapes** | Squares off rounded corners across the UI, including the two round navigation buttons. |
| **Remove permissions** | Removes permissions that only serve Google-account features or Google's data collection: background location, physical activity, contacts, microphone (voice search stops working), camera (Lens and Live View stop working), car speed, advertising ID, push messages and Google services settings. Left out with Add microG-RE support, whose account features need them. |
| **Remove sign-in prompts** | Removes Google's sign-in prompts: the first-launch "Make it your map" page, the search screen's "Tired of typing?" card and the account sheet's "Sign in" pill. Tapping "Your profile" (or the pill, where it still shows) answers with a "Can't sign in" toast instead of nothing. With Add microG-RE support, which signs in, only the first-launch page and the card go. |
| **Remove telemetry** | Points the Firebase Installations and Play services compliance check-ins at an unresolvable host, stops every ad impression and click ping from being sent, and deregisters Google's logging, performance-monitoring, survey and Location History libraries and the on-device federated-learning services. With Add microG-RE support, Firebase Installations and Location History are left alone, so Timeline, account sync and push messages keep working. |
| **Review counts in navigation search** | Places found while navigating show their review count next to the rating. |
| **Scheduled auto night dimmer** | Automatically activates the AMOLED night dimmer overlay only during your configured evening/night schedule (e.g. 19:00–06:00) and disables it during daytime (off by default). |
| **Show all map icons while navigating** | Keeps place icons (restaurants, shops, gas stations) and your pins (Home, Work, saved places, Find Hub people) on the map during navigation on phone and Android Auto. Toggleable in Customization. |
| **Speed cameras** | Chimes and shows a note when a speed or red light camera is coming up ahead, and puts the cameras on the map, from OpenStreetMap. Off until turned on in Waze &amp; external data source, a row on the account sheet, because it downloads the cameras near you from an OpenStreetMap server -- an area you choose there, about 25 to 175 km across. |
| **Speeding chime** | Plays a chime when your speed passes the speed limit during navigation, as Waze does. Maps itself only turns its speedometer red. When it chimes is chosen in Waze &amp; external data source, a row on the account sheet. |
| **Spoof Play Store installer** | Reports com.android.vending (Google Play Store) to Maps' internal installer checks so sideloaded installs avoid non-Play degradation paths. Live-toggleable in Customization. |
| **Thermal-aware navigation frame pacing guard** | Monitors Android thermal status during navigation and steps down display refresh rate to 60Hz when moderate or severe thermal throttling occurs, restoring smoothly when cool or OFF. |
| **Trim account menu** | Removes Your Timeline, Location sharing, Your data in Maps and Help &amp; feedback from the account sheet. Left out with Add microG-RE support, whose account features need them. |
| **Trip computer &amp; fuel/EV cost estimator** | Tracks live trip distance, average/max speed, and estimated fuel (L/100km) or EV energy (kWh/100km) cost in VND/USD/EUR completely offline inside the HUD and Customization Hub. |
| **Trust user certificates** | Updates network_security_config to trust user-installed CA certificates (with overridePins) for HTTPS debugging proxies, AdGuard HTTPS filtering, or enterprise CAs without root. [Opt-in] |
| **Unlock 3D buildings in navigation** | Unlocks the 3D buildings layer and Navigation Settings toggle during turn-by-turn navigation even when disabled by server-side flags. Toggleable in Customization. |
| **Unlock speed limits setting** | Prevents Maps from hiding the native Speed Limits toggle inside Navigation Settings in restricted regions or fresh non-GMS installs. Live-toggleable in Customization. |
| **Unlock speed-cam full audio &amp; alert options** | Unlocks Maps' native Navigation Alert Options menu and full spoken speed-camera audio alerts globally regardless of server region flags. Live-toggleable in Customization. |
| **Use the system voice for navigation** | Uses the phone's selected text-to-speech engine (e.g. DriveDeck, Sherpa-ONNX, Samsung TTS) for Maps navigation instead of requiring Google TTS. Toggleable at runtime in Customization (off by default); coexists cleanly with ElevenLabs voice. |
| **VietMap Live, WYN &amp; Waze Mod companion setup** | Connects live non-root VIETMAP LIVE speed-limit &amp; camera alerts via Android's official AppWidgetHost (zero root, zero VietMap patching, zero QUERY_ALL_PACKAGES) and detects installed WYN Auto, Waze Mod, and xADAS alert providers in Customization. |
| **Virtual GPS &amp; location privacy** | Adds optional in-app Privacy Jitter (±250 m to ±2 km) and Teleport Pin modes inside Maps without root or Android Mock Location settings. Starts OFF in Customization. |
| **Zoom controls in navigation** | Adds +, − and reset tiles during turn-by-turn that change the navigation zoom while the camera keeps following the car. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.3.0.1035852144`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) on every Google Photos window for ultra-smooth gallery scrolling. |
| **AMOLED pure black dark theme** | Makes Google Photos dark theme surfaces, bars, and gallery viewer backdrops pure #000000 while keeping Light Mode untouched (adapted from rushiforai GPL-3.0). |
| **Auto-download AI models** | Auto-seeds Gemini Nano, Magic Eraser, and MDD editing models so on-device AI tools work without Play Store MDD waits (toggleable in Photos X0R).<br><sub>Options: AI model download mode</sub> |
| **Biometric &amp; PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout, opaque veil, and Android 13+ Predictive Back trap. |
| **CrashGuard &amp; redacted logs** | Installs CrashGuard Safe Mode and PII-redacted diagnostic logging (automatically stripping OAuth tokens, emails, and cookies) inside Photos X0R. |
| **Custom UI font scale** | Scales Google Photos interface text cleanly between 85% and 130% without altering system-wide font size. |
| **Custom app name** | Customizes Google Photos' launcher display label (default: Photos X0R) and optional branding style (violet / teal / indigo / slate / hand-drawn).<br><sub>Options: Custom application label, Custom branding style</sub> |
| **Disable Play Store auto-updates** | Suppresses Google Play in-app update checks and version upgrade nags on patched Photos X0R builds. |
| **Disable haptic feedback** | Suppresses View haptic taps and Vibrator pulses across Google Photos interactions. Toggleable live in Photos X0R. |
| **Double-back exit guard** | Requires pressing Back twice within 2 seconds on the Home gallery before exiting (supports Android 13+ Predictive Back). |
| **EXIF &amp; GPS privacy scrubber** | Adds the EXIF Privacy Lab inside Photos X0R to inspect and losslessly strip GPS coordinates, camera metadata, XMP, IPTC, and post-EOI trailers from JPEG photos via Android SAF. |
| **Enable DCIM folders backup control** | Unlocks individual cloud backup toggles for Camera and every other DCIM subfolder (opt-in; toggleable live in Photos X0R; adapted from De-Vanced GPL-3.0). |
| **Exynos video encoder compatibility** | Applies Exynos MediaCodec video encoder compatibility fixes for smoother playback and export without Google One storage spoofing. |
| **Fix DCIM folder classification** | Clears forced LocalMedia inCameraFolder classification for full manual DCIM folder backup control (opt-in; toggleable live in Photos X0R; adapted from rushiforai GPL-3.0). |
| **Fix selected account persistence** | Prevents Google Photos from clearing the selected Google account after cold start when running under MicroG-RE (toggleable live in Photos X0R; adapted from ReVanced/De-Vanced GPL-3.0). |
| **Floating X0R quick-access pill** | Shows a draggable frosted 'X0R' quick-access pill inside Google Photos with persisted coordinates (zero overlay permission). |
| **Floating tab bar** | Enables Floating Menu Bar style switching (Stock / Compact / Minimal), adjustable both at patch time and inside Photos X0R.<br><sub>Options: Floating tab bar style</sub> |
| **Gallery session timer &amp; eye-rest guard** | Tracks daily offline gallery viewing time on-device and displays gentle 20-second eye-rest reminders at your chosen interval with zero telemetry. |
| **GmsCore / MicroG-RE support** | Routes Google Play Services bindings, permissions, push actions, and certificate verification through MicroG-RE (app.revanced.android.gms) for non-root installs (adapted from bearinmindcat &amp; ReVanced GPL-3.0). |
| **Google Photos toolkit** | Enables the Native Media Toolkit, local WebView Toolkit bridge, and resumable Batch Export Queue inside Photos X0R. |
| **Grayscale monochrome viewing mode** | Applies a hardware-accelerated B&amp;W grayscale layer across Google Photos for tonal composition checks and eye comfort (live toggleable in Photos X0R). |
| **Headphone disconnect auto-pause** | Listens for ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses video playback cleanly when headphones disconnect. |
| **Hide AI &amp; Gemini tools** | Hides Ask Photos, Gemini, Help me edit, Magic Editor, Remix, Photo-to-Video and generative Create tools (toggleable in Photos X0R; adapted from bearinmindcat GPL-3.0). |
| **Hide Google One &amp; storage promos** | Hides Google One upgrade offers, backup nags, winback banners, and the account menu storage upsell card (toggleable live in Photos X0R). |
| **Hide Memories &amp; Creations nags** | Suppresses 'Try this' launch promos, Create tab stamps, and intrusive memory feature tooltips while preserving legal and storage-full alerts. |
| **Hide print &amp; photo-book offers** | Blocks photo-book, canvas, mug and retail print store upsell banners inside Google Photos. |
| **High-contrast timeline date headers (WCAG AA)** | Boosts timeline date header legibility to WCAG AA/AAA contrast ratios with high-contrast pill surfaces and cleanly restores original styling when toggled OFF. |
| **Independent local media scanner** | Relaxes ContentResolverWrapper local read permission bottlenecks so Google Photos reliably discovers local media folders without root (toggleable live in Photos X0R; adapted from hmy0901 GPL-3.0). |
| **Install beside stock Photos (Clone)** | Renames package name, all provider authorities (including Samsung media-sync and Locked Folder), permissions, task affinities, and internal DEX literals so Photos X0R installs side-by-side with system Google Photos.<br><sub>Options: Clone package name</sub> |
| **Keep screen on in viewer** | Keeps the display awake with owned FLAG_KEEP_SCREEN_ON while inspecting full-screen photos and videos. |
| **Lift 200 MiB local file cap** | Raises legacy 200 MiB (209,715,200 B) client-side file size limits to 10 GiB for large high-bitrate local videos (adapted from hmy0901 GPL-3.0). |
| **Local duplicate photo size/hash inspector** | Performs a read-only Scoped Storage MediaStore scan grouping exact byte-size and SHA-256 photo duplicates locally to estimate reclaimable storage without root or broad file permissions. |
| **Low-memory gallery thumbnail trim guard** | Listens to Android ComponentCallbacks2 memory-pressure trim signals and safely trims expired temporary thumbnail cache files under app cache without touching user media. |
| **Metered cellular backup reminder** | Detects active metered cellular connections on startup and surfaces a once-per-session reminder so large video backups never unexpectedly burn mobile data. |
| **Night-safe OLED viewer comfort dimmer** | Applies a dedicated viewer-only touch-passthrough OLED comfort dimming veil on full-screen photo/video viewer screens and removes it automatically on exit or toggle OFF. |
| **OLED night comfort dimmer** | Adds an adjustable (0-65%) warm-amber or pure-dim touch-passthrough night filter with optional 20:00-06:00 dusk-to-dawn scheduling. |
| **Offline photo &amp; album notes vault** | Adds a 100% offline, sanitized private caption &amp; trip notes vault inside Photos X0R with zero cloud upload. |
| **Offline photo journal &amp; album notes** | Adds a private 100% offline photo journal &amp; caption notes vault (up to 100 entries with search &amp; plain-text export) inside Photos X0R with zero cloud upload. |
| **Only DCIM/Camera counts as Camera** | Only DCIM/Camera is treated as Camera roll so screenshots and third-party DCIM subfolders can be backed up selectively (toggleable live in Photos X0R; adapted from lokesh-sparrow GPL-3.0). |
| **Per-app HTTP &amp; SOCKS5 proxy router** | Routes in-app Java HTTP/HTTPS/SOCKS5 network requests through your configured proxy endpoint while bypassing localhost cleanly without root. |
| **Phenotype flag manager** | Enables the in-app Phenotype Flag Manager, curated feature flag presets (Ultra Pixel, Modern UI, Editor), and automatic curated flag overrides on startup.<br><sub>Options: Initial Phenotype preset</sub> |
| **Pre-share EXIF &amp; GPS privacy audit badge** | Audits JPEG photos for embedded GPS coordinates, EXIF camera tags, XMP data, and motion trailers and surfaces a non-blocking privacy guard badge inside the full-screen viewer. |
| **Prevent temp cache gallery pollution (.nomedia)** | Maintains .nomedia markers inside Photos X0R external cache directories so temporary scrubbed thumbnails never duplicate in Gallery. |
| **Privacy recents shield** | Blanks Google Photos thumbnails in Android Recents and prevents unauthorized captures using owned per-window FLAG_SECURE. |
| **Remove telemetry &amp; analytics** | Deregisters Clearcut/Primes/Surveys Phenotype libraries, disables Cronet &amp; Firebase Analytics, removes AD_ID permission, redirects HaTS survey hosts to .invalid, and blocks GrowthKit promo startup (adapted from bearinmindcat GPL-3.0). |
| **Restore Made for You &amp; creation downloads** | Restores the Made for You carousel in the Create tab and enables local saving of Creations and Stories without cloud upload. |
| **Sanitize shared links** | Automatically strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from outgoing share links when sharing from Google Photos. |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Photos X0R' Aurora X0R v2 control hub accessible via the floating X0R pill, launcher shortcut, and zaxor-photos://settings deep link with live ON/OFF switches, search, Quick Profiles, EXIF Privacy Lab, MicroG-RE Guide, Cache Cleaner, Diagnostics, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Spoof features** | Spoofs a Pixel XL / Pixel 5 / Auto device identity and system features for unlimited Google Photos backup, working standalone with Auto profile selection.<br><sub>Options: Pixel spoof profile</sub> |
| **Storage &amp; cache cleaner** | Adds an NIO symlink-safe cache analyzer and cleaner inside Photos X0R that clears temporary cache without ever touching user photos. |
| **Story fonts &amp; Memory carousel** | Preloads Google Sans story fonts for Skottie rendering and enables the organic scrapbook Memory carousel styling and typography. |
| **Thermal &amp; low-battery refresh governor** | Automatically steps down 120Hz display negotiation to system default when thermal status reaches moderate+ (API 29+) or unplugged battery drops to 15%. |
| **Timeline folder filter** | Adds per-folder allowlist / blocklist filtering in Photos X0R to customize which local device folders appear in the main Photos timeline. |
| **Upload photos only** | Adds the 'Upload photos only' toggle inside Photos X0R to skip video uploads during cloud backup while keeping photo backup active. |
| **Video playback loudness normalizer** | Applies session-local LoudnessEnhancer (+0 to +800 mB) during full-screen video playback so quiet home clips stay audible without modifying source files. |
| **Viewer EXIF &amp; display HUD badge** | Shows a compact non-blocking corner HUD badge in full-screen viewer with display Hz, brightness level, and 1-tap access to EXIF Privacy Lab. |
| **Viewer brightness boost** | Automatically boosts screen brightness (configurable 40-100%) inside Google Photos full-screen photo/video viewer and restores system brightness on exit. |
| **Viewer double-back exit guard** | Prevents accidental edge-swipe exits while inspecting full-screen photos and videos by requiring two back gestures within 2 seconds. |
| **Viewer orientation lock** | Locks full-screen photo and video viewer screens to Portrait, Landscape, or Sensor Landscape and restores system orientation automatically on exit. |
| **Viewing session eye-rest timer** | Tracks active gallery viewing time locally and surfaces a gentle eye-rest reminder after your chosen interval (15–180 min). |

---

## InShot (com.camerasideas.instashot)

<img src="https://publicmetadata.co.uk/com.camerasideas.instashot" width="48" height="48" alt="">

**Supported versions:** `2.243.1555` `2.214.1539`

| Patch | Details |
|---|---|
| **Clean workspace &amp; promo clutter** | Live-toggleable UI filter hiding distracting tutorial and promotional nag cards (InShot Pro/Watermark/Paid-FX bypasses strictly EXCLUDED). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so InShot X0R installs side-by-side alongside stock InShot.<br><sub>Options: Clone package name (blank = com.camerasideas.instashot.x0r), Custom app name</sub> |
| **Disable ads &amp; mediation SDKs** | Strips Advertising ID / Privacy Sandbox permissions and live-toggleably blocks AdMob, AppLovin, and IronSource ad SDK initialization without touching paid entitlements. |
| **Disable analytics &amp; telemetry** | Disables Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly via manifest opt-out flags and live-toggleable SDK guards. |
| **Disable screenshot detection** | Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and live-toggleably guards screen-capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R control pill and redacted CrashGuard Safe Mode diagnostics. |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents shield concealing private media projects in Android Recents. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into InShot via zaxor-inshot://settings and floating X0R pill. |

---

## Instagram (com.instagram.android)

<img src="https://publicmetadata.co.uk/com.instagram.android" width="48" height="48" alt="">

**Supported versions:** `457.0.0.55.73`

| Patch | Details |
|---|---|
| **AMOLED night dimmer and blue filter** | Adds a touch-transparent sub-1% night dimming overlay and optional warm amber filter for dark rooms. [Toggle in Settings: Live] |
| **Accent-tinted Reel username and caption** | Applies your active Aurora X0R accent color subtly to Reels creator handles and caption highlights for instant legibility (HushGram upstream sync). [Toggle in Settings: Live] |
| **Accessibility Alt-Text reader** | Reads Instagram's hidden accessibility_caption Pando metadata so you can inspect and copy auto-generated or author-written image descriptions. [Toggle in Settings: Live] |
| **Allow landscape and split-screen** | Enables multi-window resizing in AndroidManifest and routes Activity.setRequestedOrientation(int) so forced portrait locks relax when enabled. [Toggle in Settings: Live] |
| **Allow screen sleep when Reel is paused** | Releases FLAG_KEEP_SCREEN_ON whenever a Reel or feed video is paused so your display can sleep and save OLED battery. [Toggle in Settings: Live] |
| **Allow screenshots everywhere** | Routes Window.setFlags/addFlags and Instagram's secure-window helper to strip FLAG_SECURE on disappearing media (auto-yields to App Lock Recents shield). [Toggle in Settings: Live] |
| **Always show Reel seek bar** | Shows the interactive scrubbing bar on every Reel regardless of video length by lifting Instagram's minimum-duration gate. [Toggle in Settings: Restart] |
| **Ambient elevation glow behind Feed media** | Hooks RoundedCornerFrameLayout to add a lightweight ambient elevation backdrop around Feed media containers without GPU jank (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Android Chat Bubbles** | Attaches Android 11+ floating Chat Bubble metadata to Direct Message notifications without requiring overlay permissions. [Toggle in Settings: Live] |
| **Archive your own Story viewers locally** | Saves a local searchable archive of viewer lists for your own published Stories before they expire after 48 hours. [Toggle in Settings: Live] |
| **Ask for VP9 instead of AV1** | Reports no hardware AV1 decoder in Instagram's device_status map when enabled so video streams prefer widely compatible VP9. [Toggle in Settings: Restart] |
| **Auto-expand captions &amp; filter hashtags** | Automatically expands truncated post/Reel captions inline without tapping 'more' and optionally strips spam hashtag blocks. [Toggle in Settings: Live] |
| **Auto-mark DM read after reply** | Automatically flushes the held read state once you send a reply inside a thread while Ghost DM Seen is enabled. [Toggle in Settings: Live] |
| **Auto-prune media cache on startup** | Automatically trims Instagram's runaway video/image disk cache in the background whenever it exceeds your configured MB limit. [Toggle in Settings: Live] |
| **Auto-translate foreign comments** | Automatically requests inline translation for comments written in foreign scripts without tapping 'See translation' on every row. [Toggle in Settings: Live] |
| **Back leaves Home** | Lets pressing Back on Home exit Instagram immediately instead of scrolling to the top and reloading the feed. |
| **Background audio play &amp; Picture-in-Picture** | Keeps Reels, feed videos, and Stories playing in the background or floating Picture-in-Picture window when you switch apps or lock your screen. [Toggle in Settings: Live] |
| **Block AI Studio and AI character chats** | Blocks Meta AI Studio character bots, AI agent endpoints, and Create-an-AI discovery cards in Direct Messages and Feed. [Toggle in Settings: Live] |
| **Block Analytics2 and AD_ID trackers** | Strips 6 AD_ID/AdServices permissions, disables 22 analytics/FDID/PhoneId manifest components, blocks telemetry Tigon endpoints, and structurally hooks Analytics2 uploaders (zero hardcoded obfuscated method names). [Toggle in Settings: Live] |
| **Block GenAI stickers and Imagine prompts** | Blocks GenAI sticker generation, Imagine with AI feed units, and AI comment-rewrite prompts across composers. [Toggle in Settings: Live] |
| **Block Lead-Gen and instant ad forms** | Blocks Lead-Gen instant form ad endpoints and strips lead-capture advertisement units from feed parsing. [Toggle in Settings: Live] |
| **Block feed and Reels watch history** | Drops feed and Reels watch-duration impression beacons at the Tigon layer. [Toggle in Settings: Live] |
| **Block ghost-breaking actions** | Guards accidental likes, story reactions, replies, comments, shares, and posts while Ghost Mode is active so your cover is never blown. [Toggle in Settings: Live] |
| **Block screenshot and recording detection** | Disables both content-observer and folder-observer screenshot detectors so senders are never notified. [Toggle in Settings: Live] |
| **Bottom tab bar layout switcher** | Lets you switch between classic bottom tab bar order and the new Reels/DM-forward tab bar layout on demand. [Toggle in Settings: Restart] |
| **Call blocker** | Silently drops incoming Instagram audio and video calls matching your allowlist/blocklist rules so your phone never rings. [Toggle in Settings: Live] |
| **Caption URL, @mention &amp; #hashtag extractor** | Extracts clickable URLs, @handles, and #tags from non-selectable post captions with tracking parameters cleanly stripped. [Toggle in Settings: Live] |
| **Carousel contact-sheet &amp; batch HD save** | Provides a carousel slide-overview inspector and one-tap batch MediaStore saving for multi-photo/video album posts. [Toggle in Settings: Live] |
| **Carousel navigation arrows &amp; loop** | Adds desktop-style previous/next navigation affordances and optional seamless wrap-around looping on multi-slide carousels. [Toggle in Settings: Live] |
| **Center chat header title** | Centers the recipient title and subtitle cleanly inside the Direct Message thread header bar. [Toggle in Settings: Live] |
| **Chat history search &amp; export** | Captures local thread snippets for instant keyword search, jump-to-date, and offline plain-text export inside Instagram X0R. [Toggle in Settings: Live] |
| **Clean Back-exit when Home tab is hidden** | Fixes the stuck Back-button loop when the Home tab is hidden so pressing Back on your starting tab cleanly exits the app. [Toggle in Settings: Live] |
| **Clean up Reels overlay &amp; pinch clear mode** | Unlocks pinch-to-clear distraction-free Reels mode and hides Follow button and cluttered overlay chips over Reels videos. [Toggle in Settings: Restart] |
| **Clone Instagram side-by-side** | Renames package, all provider authorities, permissions, and safe package literals so Instagram X0R installs independently alongside stock Instagram. [Opt-in]<br><sub>Options: Clone package name, Clone app label</sub> |
| **Comment and caption keyword mute filter** | Hides spam, spoilers, and unwanted comments or posts matching your custom linear-time keyword mute rules (ReDoS-proof, zero regex backtracking). [Toggle in Settings: Live] |
| **Comment media zoom &amp; Back-closes-photo** | Supports full-screen zoom on comment photos/GIFs and ensures pressing Back closes only the photo viewer instead of dismissing the entire comment sheet. [Toggle in Settings: Live] |
| **Confirm before calling** | Prevents accidental voice or video calls in Direct chat threads by prompting with a confirmation dialog first. [Toggle in Settings: Live] |
| **Confirm before following** | Shows a confirmation dialog before following a new account (letting unfollows pass straight through) and automatically skips Instagram's redundant 'Review before following' prompt. [Toggle in Settings: Live] |
| **Confirm before liking** | Prompts for confirmation before liking or unliking Feed posts, Reels, and comments to prevent accidental mis-taps. [Toggle in Settings: Live] |
| **Confirm before pull-to-refresh &amp; Home retap** | Asks for confirmation before accidentally pulling to refresh or tapping Home to jump back to the top of your feed. [Toggle in Settings: Live] |
| **Conscious Gate and Focus Lock** | Enforces a configurable daily scroll-time budget with a crisp gate overlay, 15-minute snooze, and optional 24-hour cooling-off Focus Lock. [Toggle in Settings: Live] |
| **Control Reel above comments sheet** | Allows tapping and scrubbing the playing Reel directly above the half-height Comments sheet without closing comments. [Toggle in Settings: Live] |
| **Copy chat button links** | Copies hidden URLs behind Direct Message CTA buttons and action cards directly to your clipboard with tracking stripped. [Toggle in Settings: Live] |
| **Copy comments, save comment photos &amp; search** | Adds one-tap clipboard copy for comment text and author handles, high-res saving of comment photos/GIFs, and keyword search across comments. [Toggle in Settings: Live] |
| **Curated MobileConfig preset packs** | Hooks Instagram's Universal MobileConfig ID resolver to unlock curated performance, privacy, and clean-UI MobileConfig preset bundles safely. [Toggle in Settings: Restart] |
| **Custom Accent Color Studio** | Customizes accent highlight colors across both Instagram DSP ColorData tokens and Instagram X0R controls with custom hex presets. [Toggle in Settings: Live] |
| **Custom Home header text** | Lets you personalize the Home feed header wordmark text inside Instagram X0R. [Toggle in Settings: Live] |
| **Custom Like animation presets** | Lets you switch between Classic Heart, Minimal Pulse, Accent Glow, or Zero-Animation Instant Like feedback (HushGram / Piko GPL-3.0). [Toggle in Settings: Live] |
| **Custom Story timestamp format** | Displays Story timestamps in configurable 24h, 12h, ISO date-time, or dual relative+clock formatting (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Custom app font loader** | Loads a user-supplied .ttf/.otf typeface from local app storage to replace Instagram's default UI font safely without root. [Toggle in Settings: Restart] |
| **Custom app name** | Sets a custom launcher display label for Instagram during patching. [Opt-in]<br><sub>Options: Custom app name</sub> |
| **Custom emoji font style** | Overrides Instagram's bundled emoji typeface with a custom local emoji .ttf font when placed in app storage. [Toggle in Settings: Restart] |
| **Custom sharing domain** | Rewrites copied and shared instagram.com URLs to a validated custom embed domain such as kkinstagram.com or ddinstagram.com. [Toggle in Settings: Live] |
| **Customize Story rings &amp; progress bar** | Lets you scale Story tray avatar ring sizing and thicken the top Story progress bar for clearer visibility. [Toggle in Settings: Live] |
| **Customize bottom navigation tabs** | Hide or customize bottom navigation tabs (Reels, Create, Search) and choose your start tab structurally. [Toggle in Settings: Restart] |
| **Customize chat composer &amp; plus menu** | Hides unwanted composer buttons (Meta AI, Stickers, Voice, Camera) and declutters the DM '+' attachment sheet using dynamic resource IDs. [Toggle in Settings: Live] |
| **DM link phishing and lookalike domain shield** | Inspects incoming deep-links and shared URLs in linear time O(N) for Punycode, mixed-script homoglyphs, raw IP hosts, shorteners, and impersonated Meta login paths. [Toggle in Settings: Live] |
| **DM quick-reply template snippets** | Stores customizable quick-reply text snippets inside Instagram X0R so you can copy or paste frequent Direct Message replies in one tap. [Toggle in Settings: Live] |
| **DM sensitive secret and token leak guard** | Locally scans outbound DM text in linear time O(N) for AWS keys, GitHub tokens, API secrets, Bearer JWTs, PEM keys, and Luhn payment card numbers before you accidentally leak them. [Toggle in Settings: Live] |
| **Default video playback quality** | Hooks HeroServicePlayer's DASH ABR format evaluator to pin your preferred video quality (Highest, 1080p, 720p, or Lowest) automatically. [Toggle in Settings: Live] |
| **Direct Share shortcut limit guard** | Caps Instagram's dynamic Direct Share shortcut registration cleanly to stop Android Share Sheet lag and cloned-app shortcut limit crashes (Piko GPL-3.0). [Toggle in Settings: Restart] |
| **Direct-only focus mode** | Turns Instagram into a clean messaging-only client by suppressing Feed, Reels, and Explore when enabled. [Toggle in Settings: Restart] |
| **Disable Discover People and account chaining** | Blocks Discover People (AYML) and account-chaining endpoints and strips suggested user cards across Feed and Activity (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Disable Play Store auto-updates** | Raises manifest versionCode to Int.MAX_VALUE while spoofing internal PackageInfo version reads back to the original code so Play Store never overwrites your patched build. [Opt-in] |
| **Disable Reels completely** | Blocks Reels discovery streams, removes Reels from the tab bar and Home feed, and locks Reels swiping. [Toggle in Settings: Live] |
| **Disable Story swipe-up reply** | Blocks the accidental swipe-up reply gesture on Stories while keeping the reply composer clickable. [Toggle in Settings: Live] |
| **Disable Vanish Mode swipe-up** | Prevents accidental upward drag gestures in Direct threads from activating disappearing messages / Vanish Mode. [Toggle in Settings: Live] |
| **Disable background diagnostics bloat** | Disables Lacrima boot/lockscreen receivers, DumperUploadService, Flipper diagnostics, and Facebook Oxygen carrier preload components to save battery and RAM. [Build-time] |
| **Disable comment tap-to-reply** | Prevents accidental single-taps on a comment body from popping up the reply keyboard (keeps the explicit Reply button working). [Toggle in Settings: Live] |
| **Disable double-tap on comments and DM bubbles** | Stops accidental heart reactions when double-tapping or fast-scrolling over comments and Direct Message bubbles (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Disable double-tap to like** | Blocks accidental double-tap likes across Feed posts, Reels, comments, and Direct chat messages without breaking other gestures. [Toggle in Settings: Live] |
| **Disable in-app haptic feedback** | Routes View.performHapticFeedback calls across Instagram so in-app vibration feedback can be silenced live without affecting system haptics. [Toggle in Settings: Live] |
| **Disable video autoplay** | Prevents videos from autoplaying as you scroll via VideoAutoplayChecker and IgVideoPlayerImpl tap-window gating so videos start only when you tap. [Toggle in Settings: Live] |
| **Do not report Blend visits** | Prevents Instagram from notifying chats when you open a Blend by forcing the quiet visitation flag and skipping UpdateBlendLastVisitedTime beacons. [Toggle in Settings: Live] |
| **Do not save recent searches** | Prevents Instagram from registering search clicks on the server or writing them into the local RecentSearchCache. [Toggle in Settings: Live] |
| **Dont suggest posts from account in Reel menu** | Surfaces a quick account mute / dont-suggest action inside the Reels options menu for faster feed hygiene (HushGram upstream sync). [Toggle in Settings: Live] |
| **Double-back press to exit** | Requires pressing Back twice within two seconds on Instagram's main activity before exiting, preventing accidental closes. [Toggle in Settings: Live] |
| **Double-tap edges to skip Reels** | Enables YouTube-style double-tap left/right edge seeking on Reels with customizable jump seconds and touch zone width. [Toggle in Settings: Restart] |
| **Download DM voice notes and media** | Enables the native Save action on Direct chat voice messages and plain photos/videos, saving voice notes to Music/Instagram X0R via Scoped Storage MediaStore. [Toggle in Settings: Live] |
| **Download Posts, Reels, and Stories HD** | Adds native watermark-free Download actions across posts, carousels, Reels, and Stories backed by non-root MediaStore saving to Pictures/Instagram X0R &amp; Movies/Instagram X0R. [Toggle in Settings: Live] |
| **Expanded Meta AI removal (all surfaces)** | Disables every remaining Meta AI MobileConfig surface (Search bar, Explore AI, DM AI Agents, Imagine/Vibes, and AI Stickers) on Instagram 457. [Toggle in Settings: Restart] |
| **Explore &amp; search power tools** | Locks non-personalized Explore mode, hides null-state search suggestions, and uncaps your recent search history limit. [Toggle in Settings: Live] |
| **External downloader handoff** | Routes Download actions across Posts, Reels, and Stories directly to installed external downloaders like Seal or yt-dlp. [Toggle in Settings: Live] |
| **Feed video seek bar &amp; time remaining** | Tracks feed video playback progress and displays scrubbing / remaining-time support directly on Home feed video posts. [Toggle in Settings: Live] |
| **Filter Reels by view count &amp; duration** | Filters algorithmic Reels by minimum play count and maximum duration using zero-reflection Pando bridges. [Toggle in Settings: Live] |
| **Filter Stories by category** | Removes netego, promo, and non-organic Story cards from the Stories tray while preserving followed friends. [Toggle in Settings: Live] |
| **Filter posts &amp; Reels by keywords** | Silently filters out feed posts and Reels whose captions or alt-text match your custom muted keyword blocklist. [Toggle in Settings: Live] |
| **Find the Reel you came from** | Remembers the origin Reel when you open a creator's profile so you can immediately locate the video you just watched (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Fix push notification registration crash** | Ensures PendingIntent.FLAG_IMMUTABLE is set on Google IID token registration broadcasts so patched Instagram does not crash on launch on Android 12+. Adapted from Jellyfinsta/Piko (GPL-3.0). [Build-time] |
| **Flatten DM chat theme to AMOLED dark** | Overrides flashy animated Direct Message chat themes with calm AMOLED black for readability and OLED battery savings. [Toggle in Settings: Live] |
| **Following-only Home feed** | Rewrites Home timeline pagination headers dynamically so your feed displays only followed accounts. [Toggle in Settings: Live] |
| **Force SDR display mode** | Reroutes every Window.setColorMode(int) call across the DEX to pin windows to SDR so OLED dark blacks stay deep instead of washing out under HDR. [Toggle in Settings: Live] |
| **Force clean notification grouping** | Intercepts Notification.Builder, NotificationCompat.Builder, and NotificationManager.notify to group Instagram notifications cleanly into one stack or by category, fixing Android and One UI splitting. [Toggle in Settings: Live] |
| **Force phone layout on tablets &amp; foldables** | Keeps Instagram's bottom tab bar and phone layout on foldables and tablets by neutralizing hinge-sensor and expanded-width layout checks. [Toggle in Settings: Restart] |
| **Frosted glass chat &amp; wallpaper** | Applies frosted translucent glass bars and optional custom chat wallpaper styling inside Direct Message threads. [Toggle in Settings: Live] |
| **Full-resolution photo loader** | Forces FeedImageUseCase to fetch the sharpest highest-resolution CDN photo candidate available on every feed post. [Toggle in Settings: Live] |
| **Full-screen immersive bars &amp; Reels fill** | Renders transparent edge-to-edge system bars and lets Reels extend smoothly behind status and gesture navigation bars. [Toggle in Settings: Restart] |
| **Glass over videos (TextureView)** | Forces video playback onto TextureView instead of SurfaceView when enabled so Liquid Glass bars refract live videos cleanly. [Toggle in Settings: Live] |
| **Granular UFI button hider** | Independently hides Comment, Share, Repost, or Save action icons beneath feed posts and Reels. [Toggle in Settings: Live] |
| **Grayscale bedtime wind-down color filter** | Applies a reversible hardware-accelerated ColorMatrix monochrome filter to Instagram windows to reduce late-night visual overstimulation. [Toggle in Settings: Live] |
| **Hands-free feed auto-scroll** | Automatically advances to the next Home feed post when a feed video finishes, pausing immediately whenever you touch the screen. [Toggle in Settings: Live] |
| **Hidden chats private vault** | Hides selected Direct Message threads from the visible inbox behind your local X0R privacy lock (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Hide 3D Avatar prompts and sticker nudges** | Suppresses Meta 3D Avatar creation banners, profile flip cards, and Avatar sticker pack nudges. [Toggle in Settings: Live] |
| **Hide AI-labeled content** | Filters posts and Reels carrying AI-generated provenance labels at parse time. [Toggle in Settings: Live] |
| **Hide Boost Post and Ad Promote upsells** | Suppresses paid Boost Post and Promote Reel upsell endpoints, IgdsBanners, and feed netego prompts for Creator/Business accounts. [Toggle in Settings: Live] |
| **Hide Creator Fan Club and subscription upsells** | Hides paid Creator Subscription and Fan Club promotional banners without affecting content you already subscribe to. [Toggle in Settings: Live] |
| **Hide DM audio and video call buttons** | Hides audio and video calling icons from the Direct Message thread header to prevent accidental calls (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Hide DM read receipts** | Blocks outbound IGDirectItemSeenMutation receipts while locally reconciling unread state so chats still look read on your screen. [Toggle in Settings: Live] |
| **Hide Edits badges and Plus promos** | Suppresses Made with Edits attribution promotions and Instagram Plus / Meta Verified upsells. [Toggle in Settings: Live] |
| **Hide Explore recommendation grid** | Blocks the algorithmic Explore grid while keeping Search fully functional. [Toggle in Settings: Live] |
| **Hide Feed and inline sponsored ads** | Drops sponsored Feed posts and ad pivots cleanly at the JSON-parse, Media codec, and Tigon network layers without blank gaps. [Toggle in Settings: Live] |
| **Hide Follow button on feed posts** | Removes the inline 'Follow' chip next to usernames on Home feed posts for cleaner headers. [Toggle in Settings: Live] |
| **Hide Followers and Following counts on profiles** | Hides Followers and Following stat counters on profile headers for cleaner distraction-free browsing. [Toggle in Settings: Live] |
| **Hide Friend Map and location map prompts** | Blocks Instagram Friend Map endpoints, tray cards, QuickPromotions, and live location-sharing map banners across Direct and Feed. [Toggle in Settings: Live] |
| **Hide Home feed completely** | Blocks Home timeline loading at the network layer for distraction-free use. [Toggle in Settings: Live] |
| **Hide Instagram Plus prompts** | Suppresses Instagram Plus subscription promotional offers across chats, stories, and settings menus. |
| **Hide Instants** | Hides the Instants quick-photo stack inside Direct Messages by gating its MobileConfig eligibility check. |
| **Hide Live broadcasts in Reels** | Strips unsolicited live broadcast preview cards out of your algorithmic Reels feed. [Toggle in Settings: Live] |
| **Hide Notes on profile pictures** | Removes floating Notes bubbles from profile avatars while keeping Notes in Messages untouched. |
| **Hide Notes tray in Direct inbox** | Removes the Notes bubble tray from the Direct inbox across both View and Compose inbox layouts. [Toggle in Settings: Live] |
| **Hide Recent stories row in Search** | Hides the horizontal Recent story circles header row inside Search before typing while preserving text recent search history (HushGram #1014 upstream sync). [Toggle in Settings: Live] |
| **Hide Reel pinned author comments** | Hides creator-pinned comment bubbles floating over the Reels video frame (brandonp2412 GPL-3.0). [Toggle in Settings: Live] |
| **Hide Reels Follow button** | Hides the inline Follow action chip next to creator handles inside the Reels player overlay. [Toggle in Settings: Live] |
| **Hide Reels and Feed save buttons** | Hides inline bookmark Save buttons on Reels and Feed action bars for a cleaner minimal layout (brosssh / Piko GPL-3.0). [Toggle in Settings: Live] |
| **Hide Reels cards inside Home feed** | Filters inline Reels suggestion shelves out of Home while leaving the Reels tab intact. [Toggle in Settings: Live] |
| **Hide Reels comment input bar** | Hides the persistent bottom Add a comment input bar on Reels to maximize unobstructed video space (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Hide Reels suggested cards &amp; catch-up** | Removes suggested creators, friend-activity cards, and Threads/Stories promo cards inserted between Reels. [Toggle in Settings: Live] |
| **Hide Reels, Stories, and Explore ads** | Stops Instagram's ad-pod injection engine across Reels, Stories, Explore, and contextual feeds. [Toggle in Settings: Live] |
| **Hide Repost and clutter action buttons** | Hides Repost/Reshare and clutter action bar icons cleanly at the Pando LiveTreeJNI model layer without leaving empty gaps. [Toggle in Settings: Live] |
| **Hide Schools and campus prompts** | Blocks Schools verification endpoints, IgdsBanner nag cards, QuickPromotions, and campus directory upsells. [Toggle in Settings: Live] |
| **Hide Share sheet groups &amp; clutter** | Removes suggested group chats, broadcast channels, and redundant search clutter inside the Share bottom sheet. [Toggle in Settings: Restart] |
| **Hide Stories tray on Home** | Suppresses the top Stories row on Home for minimalist browsing. [Toggle in Settings: Live] |
| **Hide Story Follow button &amp; reply bar** | Hides the inline Follow button and bottom 'Send message' reply bar inside the Story viewer for unobstructed full-screen viewing. [Toggle in Settings: Live] |
| **Hide Threads button on profiles** | Removes the Threads shortcut from the profile top action bar (resolved dynamically by resource entry name, zero hardcoded IDs) and hides the Threads bio badge. [Toggle in Settings: Live] |
| **Hide Threads cross-posts and Barcelona cards** | Filters Threads (Barcelona) teaser carousels and cross-promo units injected into your Instagram Home feed. [Toggle in Settings: Live] |
| **Hide active online status** | Suppresses presence heartbeat endpoints so your active green dot stays hidden. [Toggle in Settings: Live] |
| **Hide activity bubbles** | Hides friend like/comment/reshare avatar bubbles overlaid on feed posts and Reels for all accounts. |
| **Hide already-seen Reels** | Tracks locally watched Reels and filters repeats out of the algorithmic Reels discovery tab. [Toggle in Settings: Live] |
| **Hide app rating &amp; review prompts** | Suppresses in-app Play Store rating popups and 'Enjoying Instagram?' review nags across network and UI triggers. [Toggle in Settings: Live] |
| **Hide blocked accounts' posts immediately** | Immediately purges posts from newly blocked accounts out of your live feed and skips redundant post-block confirmation popups. [Toggle in Settings: Live] |
| **Hide carrier Free-Mode and Zero-Rating banners** | Blocks carrier Zero-Rating nag endpoints, IgdsBanner headers, and Free-Mode prompts across Instagram. [Toggle in Settings: Live] |
| **Hide cluttered Instagram settings rows** | Selectively hides unwanted native rows inside Instagram's own Settings menu (e.g., Accounts Center promos, Meta Verified upsells). [Toggle in Settings: Live] |
| **Hide comment GIFs, AI labels &amp; Facebook rows** | Hides comment GIF embeds, AI comment labels, cross-posted Facebook comment rows, and About-this-account clutter inside comment sheets. [Toggle in Settings: Live] |
| **Hide comments everywhere** | Hides comment buttons on Feed and Reels and blocks opening the comment bottom sheet. [Toggle in Settings: Live] |
| **Hide feed &amp; Reel captions** | Cleanly hides captions on Home feed posts and/or Reels overlays while keeping the full caption accessible inside the Comments sheet. [Toggle in Settings: Live] |
| **Hide feed header subtitle clutter** | Hides noisy subtitle chips under post author names (Suggested, Paid Partnership labels, Original Audio spam) while keeping real locations. [Toggle in Settings: Live] |
| **Hide hidden message requests row** | Hides the Hidden Requests (Spam) folder row inside the Direct Message requests inbox (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Hide inbox search &amp; compose button** | Removes the inbox Meta AI search pill and/or top-right New Message button for a minimal Direct inbox. [Toggle in Settings: Live] |
| **Hide like buttons everywhere** | Hides heart Like buttons and liked-by social context rows across Feed, Reels, and Stories for zero-impulse browsing (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Hide like counts** | Hides public like counters across posts using Pando LiveTreeJNI model interception. [Toggle in Settings: Live] |
| **Hide paid partnership posts** | Filters branded content and paid-partnership sponsored units from feeds at media parse time. [Toggle in Settings: Live] |
| **Hide profile Story Highlights** | Suppresses Story Highlights trays on user profiles at the network layer. [Toggle in Settings: Live] |
| **Hide profile tabs, banners &amp; vanity counts** | Selectively hides unwanted profile tabs (Reels/Reposts/Tagged), promo banners, and optional follower/following vanity counters. [Toggle in Settings: Live] |
| **Hide shopping tags and promos** | Hides shopping recommendation units, product overlays, and promotional megaphones. [Toggle in Settings: Live] |
| **Hide suggested accounts in DMs** | Removes Accounts to follow from Direct inbox and More suggestions from Messages search at both client model and network layers while keeping chats and follow requests intact. [Toggle in Settings: Live] |
| **Hide suggested accounts on profiles** | Hides the 'Suggested for you' chaining account carousel on user profiles at both ProfileHeaderBinderGroup and network layers without disabling Explore. [Toggle in Settings: Live] |
| **Hide suggested posts and netego units** | Filters suggested accounts, recommended posts, netego shelves, and inline Threads cards out of Home. [Toggle in Settings: Live] |
| **Hide suggested stories in tray** | Filters recommended non-followed story tiles out of the Stories tray and cold-start tray cache. [Toggle in Settings: Live] |
| **Hide the 2x popup on Reels** | Hides the floating 2x speed-hold overlay and speed-lock toast messages on Reels while keeping 2x playback working. |
| **Hide the Community Standards reminder** | Removes the respectful-community reminder banner from the bottom of direct 1-on-1 and public chats. |
| **Hide the audio icon on posts** | Hides the corner speaker badge and tagged-people badge on feed posts while tapping videos still toggles sound. |
| **Hide the comment emoji row** | Removes the quick-reaction emoji strip above the comment box while keeping the text box intact. |
| **Hide turn-on-notifications prompts** | Suppresses notification opt-in nag promotions structurally across locales without affecting real notifications. [Toggle in Settings: Live] |
| **Hide typing indicator** | Blocks outbound MQTT indicate_activity packets so typing status is never shown to recipients. [Toggle in Settings: Live] |
| **High refresh rate display lock** | Locks Instagram windows to the highest supported refresh rate (120Hz/90Hz/60Hz) for ultra-smooth scrolling. [Toggle in Settings: Live] |
| **High-contrast reader spacing for long captions** | Applies generous 1.28x line spacing and subtle letter spacing to multi-line captions for comfortable, low-fatigue reading accessibility. [Toggle in Settings: Live] |
| **High-quality photo and Story uploads** | Routes Bitmap.compress across all DEX classes (including Redex classes) to 100% JPEG quality and unlocks Instagram's high_quality_media_upload preference gate. [Toggle in Settings: Live] |
| **Hold feed video for 2x speed** | Unlocks long-press 2x fast playback on Home feed videos and carousels with customizable hold speed. [Toggle in Settings: Restart] |
| **Home Reels below author name** | Renders Home feed Reels inside the standard post frame beneath the author bar instead of full-bleed overlaid chrome. [Toggle in Settings: Live] |
| **Inspect hidden Story mentions** | Extracts real @mentions from each Story's reel_mentions model at ReelViewerItemBinder.bindMedia, shows a clickable @N badge in the Story header, and logs @usernames locally. [Toggle in Settings: Live] |
| **Install beside Meta apps** | Namespaces shared Meta signature permissions so patched Instagram installs cleanly alongside Messenger, Facebook, and Threads. [Build-time] |
| **Keep DM scroll position on reply** | Prevents Instagram Direct from jumping to the bottom when replying to older messages. [Toggle in Settings: Live] |
| **Keep HDR on photo &amp; video uploads** | Preserves Android 14+ Ultra HDR gain maps on uploaded photos and HLG HDR color spaces on uploaded videos instead of crushing them to SDR. [Toggle in Settings: Live] |
| **Keep Home's top bar** | Keeps the Instagram logo and header buttons pinned at the top of Home while scrolling the feed. |
| **Keep Reel playback speed** | Remembers your chosen 1.25x / 1.5x / 2x playback speed across consecutive Reels instead of resetting to 1x on every swipe. [Toggle in Settings: Live] |
| **Keep Reels auto-scroll enabled** | Unlocks native Reels auto-scroll on all accounts and keeps it active across app restarts with tunable advance timing. [Toggle in Settings: Restart] |
| **Keep Story action buttons below canvas** | Reserves clean bottom padding beneath the Story canvas so reply and heart controls never overlap stickers or captions (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Keep bottom tab bar on Reel navigation** | Keeps the bottom navigation bar visible when opening Reels from profiles, chats, or search results. [Toggle in Settings: Live] |
| **Keep photo locations from Instagram** | Prevents Instagram from reading GPS coordinates from gallery photos and videos across all MediaStore.setRequireOriginal callers, gallery items, and EXIF GPS tag readers. [Toggle in Settings: Live] |
| **Keep screen on while playing video** | Routes View.setKeepScreenOn(boolean) through a register-safe static bridge to keep displays awake during active video playback. [Toggle in Settings: Live] |
| **Keep stories playing while zooming** | Keeps a Story playing while you pinch to zoom it instead of pausing, while leaving long-pressed Stories paused. Starts off in X0R Settings. [Toggle in Settings: Live] |
| **Keep the Reels top bar** | Keeps the Reels header title and top action buttons visible while scrolling through Reels. |
| **Keep your place in Home** | Prevents warm-start timers, background refresh alarms, and ActivityBackstackManager app resets from reloading Home and jumping back to the top when returning from background. [Toggle in Settings: Live] |
| **Liquid Glass navigation bar** | Applies a floating Liquid Glass pill over the bottom tab bar and optionally switches videos to TextureView (via getEnforceTextureView) for smooth translucency. [Toggle in Settings: Live] |
| **Local hook-health diagnostic dashboard** | Adds a 100% offline diagnostics card showing applied patches, active toggles, Quiet Hours, Thermal Guard, and Workspace status inside X0R Settings. [Toggle in Settings: Live] |
| **Long-press photo &amp; video zoom** | Lets you press and hold any feed photo or video to zoom in smoothly with one hand. [Toggle in Settings: Live] |
| **Loop a story** | Replays the current story from the beginning when it finishes instead of advancing to the next story. |
| **Manual read, Active-Now timer &amp; hide Spam folder** | Adds per-chat manual Mark as Read override while Ghost Seen is on, customizable Active-Now online timeout, and hides the inbox Spam folder row. [Toggle in Settings: Live] |
| **Mark view-once media badges** | Tags ephemeral view-once and replayable DM photos/videos clearly before you tap so you never accidentally trigger a one-time view. [Toggle in Settings: Live] |
| **Media and ExoPlayer cache cleaner** | Measures and clears Instagram's temporary image and video caches right from Instagram X0R without touching login sessions. [Toggle in Settings: Live] |
| **Media resolution, codec and CDN metadata inspector** | Captures live media width/height, aspect ratio, video codec, duration, and CDN host for inspection inside your X0R Diagnostics Hub. [Toggle in Settings: Live] |
| **Mobile Data Saver (metered network)** | Automatically picks bandwidth-efficient video streams and photo candidates whenever your device is on a metered cellular connection. [Toggle in Settings: Live] |
| **No menu on Reels long press** | Suppresses accidental long-press context menus on Reels while preserving edge-hold 2x playback speed (HushGram #187 upstream sync). [Toggle in Settings: Live] |
| **OLED burn-in HUD guard** | Subtly dims static bottom navigation bars after idle seconds and restores full brightness instantly on touch to prevent OLED screen burn-in. [Toggle in Settings: Live] |
| **Offline Saved-Collections Markdown exporter** | Hooks SavedCollection structurally to record viewed Saved Collection items locally and export clean Markdown lists with sanitized URLs directly from X0R Tools. [Toggle in Settings: Live] |
| **Offline private bookmark vault** | Saves post captions, authors, and canonical URLs into a 100% local private vault on your device that stays intact even if the original post is deleted. [Toggle in Settings: Live] |
| **Offline usage insights** | Tracks local session time and launch metrics completely on-device inside Instagram X0R with zero external telemetry. [Toggle in Settings: Live] |
| **One-tap X0R Quick-Profile preset switcher** | Atomically switches Instagram X0R between Minimalist, Stealth Ghost Max, Creator HD Studio, and Balanced X0R curated profiles with instant snapshot rollback. [Toggle in Settings: Live] |
| **Open Reels tab on Following** | Prioritizes the Following / Friends Reels feed when switching to the Reels tab instead of algorithmic discovery (HushGram upstream sync). [Toggle in Settings: Live] |
| **Open comments without the keyboard** | Opens comment sheets with the keyboard collapsed until you explicitly tap the text field or Reply. |
| **Open links in external browser** | Bypasses Instagram's in-app browser, unwraps l.instagram.com redirectors with strict URI host parsing, and enforces http/https + CATEGORY_BROWSABLE. [Toggle in Settings: Live] |
| **Open shared Reel links directly** | Skips the 'Shared by @user — Follow?' profile sheet and jumps straight to the Reel when opening shared links. [Toggle in Settings: Restart] |
| **Optional AR effects &amp; ARCore APK slimmer** | Opt-in APK slimmer that strips optional ARCore face-tracking binaries and Spark AR mask bundles at patch time to shrink install size. [Patch-Time] |
| **Own Story like history log** | Logs your own Story heart taps locally using zero-Redex hooks so you can review Stories you liked even after 24 hours. [Toggle in Settings: Live] |
| **PIN app lock and recents shield** | Adds non-root PBKDF2-HMAC-SHA256 PIN app lock across Instagram and the X0R Hub, opt-in Strong Biometric unlock, brute-force lockout, and Recents FLAG_SECURE privacy shielding. [Toggle in Settings: Live] |
| **Passive follower snapshot tracker** | Passively records scrolled Followers rows after FollowRowState check-cast to compute unfollowers locally with zero extra API requests. [Toggle in Settings: Live] |
| **Pause Reels watch history** | Blocks clips/write_seen_state telemetry at the Tigon layer so watched Reels aren't logged to your Reels Watch History. [Toggle in Settings: Live] |
| **Per-account X0R workspaces** | Detects active Instagram UserSession switches so different accounts (Personal vs Work/Creator) can track isolated X0R workspace profiles. [Toggle in Settings: Live] |
| **Per-app HTTP and SOCKS5 proxy** | Installs a non-root per-app HTTP/SOCKS5 JVM ProxySelector configurable inside Instagram X0R with automatic secret redaction in JSON backups. [Toggle in Settings: Live] |
| **Per-chat biometric lock &amp; vault** | Locks individual Direct Message conversations behind PIN/biometric verification, hides secret chats, and redacts locked-chat notification previews. [Toggle in Settings: Live] |
| **Pinch to zoom on Reels** | Enables two-finger pinch-to-zoom gestures on playing Reels via MobileConfig flag override (restart required). |
| **Preserve 60fps and high bitrate on video uploads** | Protects user-recorded 60fps frame rates and high video bitrate ceilings from aggressive client-side downsampling before upload. [Toggle in Settings: Live] |
| **Preserve post caption draft fix** | Syncs Compose post caption edits directly to the draft model before music or story navigation can discard them. [Toggle in Settings: Live] |
| **Preserve unknown friendship badge state** | Caches already-resolved Follows You friendship statuses so transient unknown network responses never wipe out profile badges (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Preview chats without opening** | Enables quick-preview peeking of Direct Message threads without marking messages as read or opening the full conversation. [Toggle in Settings: Live] |
| **Primary and General tabs** | Enables Primary and General inbox sorting tabs on personal accounts via MobileConfig flag override (restart required). |
| **Profile avatar zoom, bio copy &amp; Story ring fix** | Long-press avatars to inspect/save full-res profile photos, copy usernames/bios cleanly, and make tapping a profile's Story ring open Stories first. [Toggle in Settings: Restart] |
| **Profile grid jump-to-date** | Adds year/month quick-jump navigation on large profile post grids so you don't have to scroll through hundreds of rows. [Toggle in Settings: Live] |
| **Profile posts as scrollable list** | Lets you view profile post feeds in full-size vertical list mode instead of cramped 3-column thumbnails. [Toggle in Settings: Live] |
| **Quick Not-Interested topic filter on Reels** | Lets you suppress unwanted Reel authors and topic keywords locally for immediate Reels feed hygiene (AhmedYarub GPL-3.0). [Toggle in Settings: Live] |
| **Reduce background wake-ups** | Throttles non-essential background analytics/prefetch wake-ups while keeping Direct push notifications intact. [Toggle in Settings: Live] |
| **Reel tap-to-pause &amp; volume keys** | Lets single-tapping a Reel pause/resume cleanly instead of muting, with configurable hardware volume-key behavior. [Toggle in Settings: Live] |
| **Reels Audio-Only Focus and Podcast mode** | Steps video ABR bitrate down to minimum while preserving crisp full-fidelity audio so you can listen to podcast/music Reels with up to 75% less data and battery. [Toggle in Settings: Live] |
| **Reels edge-swipe brightness &amp; volume gestures** | Adds MX-Player-style left-edge vertical swipe for per-window screen brightness and right-edge swipe for media volume during video playback. [Toggle in Settings: Live] |
| **Remove Meta AI and Muse everywhere** | Removes Meta AI and Muse feed units (Vibes/Hatch/MeMu), share-sheet targets, QuickPromotion cards, and 'About this reel' AI summaries. [Toggle in Settings: Live] |
| **Remove build expired popup** | Suppresses build-age lockout dialogs and expiration warnings. [Toggle in Settings: Live] |
| **Remove empty space under bottom bar** | Removes the guessed navigation-bar gap Instagram reserves beneath its bottom tab bar when gesture hints are hidden or in pop-up view. [Toggle in Settings: Restart] |
| **Replay button over ended video** | Shows a clean non-intrusive Replay button overlay when Stop video looping halts playback at the end of a Reel or Feed video (HushGram upstream sync). [Toggle in Settings: Live] |
| **Restore trust on re-signed builds** | Lets Instagram's internal signing checks and deep links pass strictly for this APK's own signing certificate without trusting third-party apps. [Build-time] |
| **Resume Reels after scrolling back** | Remembers exact Reel playback timestamps when you scroll past a video and resumes where you left off when scrolling back (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Resume long videos where left off** | Remembers playback timestamps locally for longer Reels and videos so returning to them resumes cleanly instead of restarting at 0:00. [Toggle in Settings: Live] |
| **Rounded feed media corners** | Applies soft customizable corner rounding to feed images and videos for a modern card aesthetic. [Toggle in Settings: Live] |
| **Run without Google Play Services** | Marks Firebase token PendingIntents immutable so Instagram stays stable after login on Android 12+ devices without Google Play Services or with microG (HushGram GPL-3.0). [Toggle in Settings: Restart] |
| **Runtime MobileConfig override engine** | Intercepts Instagram MobileConfig boolean, long, double, and string flag lookups using portable in-app JSON overrides (zero hardcoded 64-bit IDs). [Toggle in Settings: Live] |
| **Sanitize incoming share and deep-link intents** | Hooks UrlHandlerActivity and ShareHandlerActivity to strip igsh, fbclid, and utm tracking parameters from incoming links before Instagram parses them. [Toggle in Settings: Live] |
| **Sanitize sharing links** | Strips tracking parameters (igsh, igshid, utm_*, fbclid, si) from copied and shared Instagram links while preserving img_index and comment_id. [Toggle in Settings: Live] |
| **Save Instants to gallery and vault** | Captures viewed QuickSnaps structurally and saves them to local storage inside Instagram X0R. [Toggle in Settings: Live] |
| **Save button in Post three-dot menu** | Keeps Save / Bookmark access inside the post three-dot overflow menu even when inline UFI save buttons are hidden (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Save deleted and unsent DM messages** | Locally archives received Direct Messages on your device so unsent messages stay readable in your X0R Hub with one-tap wipe (Piko GPL-3.0). [Toggle in Settings: Live] |
| **Save non-ephemeral chat photos and videos** | Enables clean MediaStore saving on regular permanent Direct Message photos and videos while strictly excluding view-once and replay-once disappearing media (HushGram PR #1040). [Toggle in Settings: Live] |
| **Saved tab on profile &amp; collection fast-scroll** | Brings quick access to your Saved collections directly on your own profile with dynamic resource-ID thumbnail resolution. [Toggle in Settings: Live] |
| **Scheduled Quiet Hours &amp; Focus rules** | Automatically blocks distracting Reels discovery and Explore feeds during user-configured Quiet Hours (e.g., 23:00–07:00) while keeping DMs open. [Toggle in Settings: Live] |
| **Search blocked accounts list** | Adds instant local username filtering inside your Blocked Accounts settings list so you can find and manage blocks effortlessly. [Toggle in Settings: Live] |
| **Search results date filter calendar** | Adds a quick calendar date-range filter trigger on Search results and Profile Reels tabs for jumping directly to historical posts (HushGram upstream sync). [Toggle in Settings: Live] |
| **Send keyboard GIFs directly** | Unblocks sending animated GIFs directly from Android keyboards (Gboard, SwiftKey, Samsung Keyboard) inside Instagram DMs. [Toggle in Settings: Live] |
| **Sent follow requests tracker** | Locally tracks pending follow requests you send to private accounts and skips repetitive follow-review nag prompts. [Toggle in Settings: Live] |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Instagram X0R' Obsidian Aurora Glass control hub with floating ⚙ X0R pill, in-app Settings banner, launcher shortcut, zaxor-instagram://settings deep link, diacritic-free search, 1-tap presets, Master Pause, CrashGuard safe mode, JSON backup/restore, and Licenses viewer.<br><sub>Options: Default settings language</sub> |
| **Shorter Active-Now and exact Last-Active badge** | Tightens the Active Now staleness window and displays crisp compact last-active badges such as 2m, 14m, and 1h (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Show Story rings on saved posts** | Shows live Story rings on author avatars when browsing your Saved posts feed. [Toggle in Settings: Live] |
| **Show a story's exact time** | Replaces relative story age text (e.g. '3h') with the exact localized posting date and time. |
| **Show exact Reel timestamps** | Reads the real Media taken_at Pando field to display exact Reel upload dates and times. [Toggle in Settings: Live] |
| **Show exact post timestamps** | Replaces vague relative timestamps ('2w', '3d') on posts with crisp exact dates and times. [Toggle in Settings: Live] |
| **Show full recent search history** | Expands the visible truncation limit on your local recent searches list so older entries stay easily reachable (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Show if a profile follows you** | Displays Follows you, Mutual, or Doesn't follow you directly beside the name on other accounts' profiles using fresh profile-screen Pando &amp; RelationshipInfoDict state. [Toggle in Settings: Live] |
| **Skip ad-data consent reminders** | Suppresses recurring ad-preferences and tracking personalization nag prompts. [Toggle in Settings: Live] |
| **Skip collections tray on Save** | Saves posts and Reels directly with the Saved toast instead of popping up the collections creation tray. [Toggle in Settings: Live] |
| **Skip the contacts and location popups** | Skips cold-start Bloks NDX onboarding prompts asking to sync contacts or enable location services while preserving all other Bloks screens. |
| **Smart Daily Reels time budget** | Tracks your daily Reels minutes on-device and softly blocks Reels discovery once your allowance is spent while keeping Direct Messages 100% open. [Toggle in Settings: Live] |
| **Smart Feed type filter pills** | Adds a floating All / Photos / Carousels / Videos quick-filter pill bar over Home so you can browse only photos or carousels on demand. [Toggle in Settings: Live] |
| **Smooth story opening** | Softens the story reveal spring stiffness and critically damps bounce for a gentler zoom transition when opening stories. |
| **Sort profile Reels by views** | Unlocks the 'Latest / Most Viewed' sort picker on profile Reels tabs across accounts. [Toggle in Settings: Live] |
| **Split the notes row** | Splits the top Messages notes tray into separate Instants, Notes, and Stories stacks (restart required). |
| **Spoof GPS location (stickers &amp; nearby maps)** | Replaces Android Location.getLatitude/getLongitude reads inside Instagram with user-chosen coordinates for location stickers and nearby search. [Toggle in Settings: Live] |
| **Start Home on Following or Favorites** | Makes the Home tab remember and start on your Following or Favorites chronological feed instead of reverting to algorithmic For You. [Toggle in Settings: Restart] |
| **Start Reels and Stories with sound** | Automatically unmutes Reels and Stories when media volume is turned up and cleanly restores mute when you leave the viewer. [Toggle in Settings: Live] |
| **Start feed videos with sound** | Starts Home feed videos unmuted automatically while respecting your manual mute state for the session. [Toggle in Settings: Live] |
| **Start on x86 devices** | Skips RuntimeInternals.mprotectExecCode() when ARM64 Instagram runs translated on x86 hosts (Chromebooks, emulators) while leaving native ARM phones and native x86 builds untouched. |
| **Stop OS background JobScheduler wakeups** | Blocks Instagram's periodic JobScheduler and background prefetch wakeups while keeping live Direct Message push delivery working. [Toggle in Settings: Live] |
| **Stop Story auto-advance** | Holds the current Story when its timer runs out instead of automatically advancing to the next slide. [Toggle in Settings: Live] |
| **Stop endless Reels scrolling** | Disables vertical swiping to the next Reel so you can watch linked Reels without doomscrolling. [Toggle in Settings: Live] |
| **Stop swipe to create** | Prevents accidental sideways swipes on Home from sliding open the camera while keeping the + button and swipe-back working normally. [Toggle in Settings: Live] |
| **Stop swiping between tabs** | Disables accidental horizontal swipes between Home, Reels, and main tabs while keeping tab bar taps and carousels working. |
| **Stop video looping** | Intercepts IgVideoPlayerImpl looping flags so Reels and Feed videos stop cleanly after playing once instead of looping endlessly. [Toggle in Settings: Live] |
| **Storage breakdown &amp; selective cleaner** | Inspects exact MB usage across Video Cache, Image Cache, ExoPlayer buffers, and Temp files so you can purge individual buckets without logging out. [Toggle in Settings: Live] |
| **Stories priority pinning** | Pins your favorite accounts permanently to the front of the Home Stories tray ahead of Instagram's ranking algorithm. [Toggle in Settings: Live] |
| **Story playback speed control** | Lets you cycle or hold video Stories at 1.5x / 2x playback speed cleanly. [Toggle in Settings: Live] |
| **Story video seek bar** | Adds interactive scrubbing and playback position control on video Stories. [Toggle in Settings: Live] |
| **Strip photo EXIF and GPS on upload** | Losslessly strips APP1 (EXIF, GPS coordinates, XMP), APP13 (IPTC), and COM segments from uploaded JPEG photos via the Bitmap.compress bridge. [Toggle in Settings: Live] |
| **Strip unused manifest permissions** | Removes unnecessary contacts, phone state, calendar, NFC, background location, and Ad ID permissions from AndroidManifest.xml at patch time. [Patch-Time] |
| **Style letterboxing bars around Reels** | Replaces harsh black letterboxing bars around non-9:16 Reels with a smooth low-cost ambient gradient frame (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Suppress noisy refresh error toasts** | Intercepts Instagram's Toast subclass show() to silence repeated network-block error pills cleanly (toggleable live; disabled by default inside X0R). [Toggle in Settings: Live] |
| **Swipe left on Reels to open profile** | Restores the classic swipe-left gesture inside Reels to jump directly into the creator's profile (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Swipe through Reels sent in chat** | Lets you swipe smoothly between all Reels shared in a DM thread without leaving the player or falling into algorithmic Reels. [Toggle in Settings: Restart] |
| **Swipe through chat photos and shared posts** | Collects permanent (non-ephemeral) photos and shared posts in the active Direct thread for continuous swipe-through browsing (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Swipe through saved Reels collection** | Keeps Reels opened from your Saved posts or collections swiping strictly through your saved items instead of algorithmic picks (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Tap feed video to pause** | Single-tapping a Home feed video pauses/resumes it in place instead of jumping into the full-screen Reels viewer. [Toggle in Settings: Live] |
| **Thermal &amp; battery saver media guard** | Monitors Android thermal throttling and Battery Saver state to gracefully step down DASH video ABR bitrate when your phone gets hot or low on battery. [Toggle in Settings: Live] |
| **Three-dot overflow menu declutter and reorder** | Hides noisy overflow rows (QR code, Remix, Why you're seeing this) and prioritizes Save, Copy Link, and Not Interested (HushGram / AhmedYarub GPL-3.0). [Toggle in Settings: Live] |
| **True AMOLED pure-black theme** | Applies a reversible #000000 pure-black overlay across both View styles (X0rAmoledOverlay) and Compose BasePrismColors/BasePrismColorsV2 without mutating stock colors. [Toggle in Settings: Restart] |
| **Unlimited replay for View Once media** | Allows replaying View Once / disappearing DM photos and videos locally. [Toggle in Settings: Live] |
| **Unlock internal Developer Options** | Unlocks Instagram's hidden internal Developer Options and QuickExperiment flag inspector. [Toggle in Settings: Restart] |
| **Unpersonalized Explore feed mode** | Blocks outbound Explore interest and personalization feedback beacons while keeping Explore browsing clean (HushGram GPL-3.0). [Toggle in Settings: Live] |
| **Upload Stories &amp; videos at full quality** | Lifts Instagram's aggressive Story/Reel upload bitrate, resolution, and frame-rate ceilings for crisp 1080p60 high-bitrate uploads. [Toggle in Settings: Live] |
| **View Instants anonymously** | Blocks IGQuickSnapUpdateSeenStateMutation so watching a friend's Instant never marks it as seen. [Toggle in Settings: Live] |
| **View and save HD profile pictures** | Long-press any profile avatar to download the full-resolution HD profile picture directly to gallery (zero MobileConfig IDs). [Toggle in Settings: Live] |
| **View disappearing DM media anonymously** | Completes visual-item seen mutations locally so Opened receipts are never sent or retried after restart for disappearing chat photos and videos. [Toggle in Settings: Live] |
| **View live streams anonymously** | Blocks live viewer heartbeat and join beacons at the Tigon layer when watching broadcasts. [Toggle in Settings: Live] |
| **View stories anonymously** | Blocks story seen-state requests and reels_tray view telemetry so you never appear in viewer lists. [Toggle in Settings: Live] |
| **Watch again in feed** | Replaces the 'Watch more Reels' overlay after a Home feed video ends with clean in-place replay. [Toggle in Settings: Live] |
| **Your Activity select-all cleanup** | Adds Select All batch selection support inside Your Activity screens (likes, comments, interactions) for rapid privacy cleanup. [Toggle in Settings: Live] |
| **iOS-style shared post Story cards** | Styles reposted feed posts on your Story canvas with cleaner iOS-inspired rounded corners and refined header typography. [Toggle in Settings: Live] |
| **microG and GmsCore support** | Rewrites Google Play Services and cloud messaging namespaces to microG/GmsCore for de-Googled Android devices. [Opt-in] |

---

## KineMaster (com.nexstreaming.app.kinemasterfree)

<img src="https://publicmetadata.co.uk/com.nexstreaming.app.kinemasterfree" width="48" height="48" alt="">

**Supported versions:** `8.2.20.37538.GP`

| Patch | Details |
|---|---|
| **Clean workspace &amp; promo clutter** | Live-toggleable UI filter hiding distracting tutorial and promotional nag cards (KineMaster Premium/Watermark/Asset Store entitlement bypasses strictly EXCLUDED). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so KineMaster X0R installs side-by-side alongside stock KineMaster.<br><sub>Options: Clone package name (blank = com.nexstreaming.app.kinemasterfree.x0r), Custom app name</sub> |
| **Disable ads &amp; mediation SDKs** | Strips Advertising ID / Privacy Sandbox permissions and live-toggleably blocks AdMob, AppLovin, and IronSource ad SDK initialization without touching paid entitlements. |
| **Disable analytics &amp; telemetry** | Disables Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly via manifest opt-out flags and live-toggleable SDK guards. |
| **Disable screenshot detection** | Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and live-toggleably guards screen-capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R control pill and redacted CrashGuard Safe Mode diagnostics. |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents shield concealing private media projects in Android Recents. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into KineMaster via zaxor-kinemaster://settings and floating X0R pill. |

---

## Lightroom Mobile (com.adobe.lrmobile)

<img src="https://publicmetadata.co.uk/com.adobe.lrmobile" width="48" height="48" alt="">

**Supported versions:** `12.0.02` `11.5.31` `6.2.1`

| Patch | Details |
|---|---|
| **Clean workspace &amp; promo clutter** | Live-toggleable UI filter hiding distracting tutorial and promotional nag cards (Creative Cloud Premium/Adobe Login/Cloud Storage bypasses strictly EXCLUDED). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Lightroom X0R installs side-by-side alongside stock Lightroom Mobile.<br><sub>Options: Clone package name (blank = com.adobe.lrmobile.x0r), Custom app name</sub> |
| **Disable Adobe Experience analytics** | Live-toggleable guard suppressing Adobe Marketing / Experience analytics dispatches while preserving authentication and photo editing. |
| **Disable ads &amp; mediation SDKs** | Strips Advertising ID / Privacy Sandbox permissions and live-toggleably blocks AdMob, AppLovin, and IronSource ad SDK initialization without touching paid entitlements. |
| **Disable analytics &amp; telemetry** | Disables Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly via manifest opt-out flags and live-toggleable SDK guards. |
| **Disable screenshot detection** | Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and live-toggleably guards screen-capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R control pill and redacted CrashGuard Safe Mode diagnostics. |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents shield concealing private media projects in Android Recents. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into Lightroom Mobile via zaxor-lightroom://settings and floating X0R pill. |

---

## LINE (jp.naver.line.android)

<img src="https://publicmetadata.co.uk/jp.naver.line.android" width="48" height="48" alt="">

**Supported versions:** `26.19.2` `26.19.0` `26.18.2`

| Patch | Details |
|---|---|
| **AMOLED Black &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%). |
| **Block analytics &amp; telemetry** | Strips AD_ID / AdServices permissions and deactivates Firebase Analytics telemetry. |
| **Change package name (Side-by-side clone)** | Installs LINE X0R alongside official LINE by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of LINE.<br><sub>Options: Custom app name</sub> |
| **Hide LINE &amp; OpenChat ad views** | Hides LadAdView and LyadAdView containers cleanly without skipping View lifecycle hooks. Toggleable live in the X0R Hub. |
| **Hide green dots &amp; N badges** | Suppresses green dots and N feature badges on settings rows and navigation bars. Toggleable live in the X0R Hub. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode for silky chat scrolling. |
| **LINE X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles &amp; hook diagnostics) with floating X0R pill and zaxor-line://settings deep link. |
| **Recents privacy curtain (FLAG_SECURE)** | Opt-in FLAG_SECURE screen curtain hiding LINE chats in Android Recents and screen shares. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `1.247.3` `1.247.2` `1.247.1`

| Patch | Details |
|---|---|
| **12-Zodiac Star Sign spoofer** | Lets you switch Locket's native Star Sign caption card to any of the 12 Zodiac signs all year round (instead of being locked to the current calendar month). [Toggle in Settings: Restart]<br><sub>Options: Default Zodiac Star Sign</sub> |
| **35mm Half-Frame Diptych camera** | Adds an Olympus Pen F 35mm Half-Frame 2-shot split camera pipeline (17A \| 18A) with Kodak sprockets, Classic Black &amp; Minimal White frames, plus an interactive 2-photo Gallery Studio. [Toggle in Settings: Live]<br><sub>Options: Half-Frame film strip style, Swap Left &amp; Right frames</sub> |
| **3D LUT (.cube) cinema color grading** | Applies built-in cinema 3D LUTs (Kodak 2383, Fuji Eterna, Tokyo Neon, Pastel Film) or user-imported .cube LUT files with live intensity control. [Toggle in Settings: Live]<br><sub>Options: Default 3D LUT profile, Default 3D LUT intensity (%)</sub> |
| **AMOLED black &amp; custom backdrop theme** | Overrides Locket's dynamic feed &amp; history backdrop colors live to Pure AMOLED Black (#000000) or 6 curated dark palettes with zero restart. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default backdrop theme</sub> |
| **Account export &amp; copy link** | Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet. [Toggle in Settings: Restart] |
| **Always show camera zoom button** | Shows Locket's camera zoom button on every Android device, even without an ultra-wide lens (pairs with Extended zoom tap stops). [Toggle in Settings: Restart] |
| **Always show email sign-in** | Keeps email sign-in and sign-up visible even when Remote Config switches login to phone-only. [Toggle in Settings: Restart] |
| **Always-on flash (hold icon)** | Hold the camera flash icon to latch continuous hardware LED torch on across live preview, photo capture, and video recording, with automatic pause on review/background and 1-tap off. [Toggle in Settings: Restart]<br><sub>Options: Flash icon hold delay (ms), Turn off torch after capture</sub> |
| **Anti-unsend (keep retracted messages)** | Keeps DM and Group Chat messages visible when the other person unsends them, with persistent 1-on-1 DM storage across restarts, configurable auto-delete interval, and optional [unsent] badge. [Toggle in Settings: Restart]<br><sub>Options: 1-on-1 DM persistence mode, Auto-delete kept messages (hours), Mark kept messages as [unsent]</sub> |
| **App &amp; chat biometric lock** | Locks Locket launch/resume and/or Chat behind fingerprint, face, or device PIN with a recents privacy shield. Starts OFF in Settings until you enable it. [Toggle in Settings: Live]<br><sub>Options: Default lock scope, Default re-lock timeout (seconds)</sub> |
| **App icon studio (35 icons)** | Adds a visual 35-icon launcher picker (Gold, 3D Pastel, Neon, Waves, Flowers, Gems &amp; Year of the Horse) inside Settings and prevents automatic icon resets. [Toggle in Settings: Live] |
| **Auto-save sent moments** | Automatically saves a clean copy of every photo and/or video Moment you send directly into DCIM/Locket without saving discarded retakes or avatars. [Toggle in Settings: Live]<br><sub>Options: Auto-save media scope</sub> |
| **Battery-aware widget refresh throttle** | Automatically relaxes home-screen widget background polling to 60 minutes when Android Battery Saver is active or battery drops to &lt;=15%, without mutating your saved refresh interval. [Toggle in Settings: Live] |
| **Bluetooth headset shutter &amp; shake gestures** | Triggers hands-free camera capture via Bluetooth headset / remote buttons and adds foreground-only wrist-shake gestures (shutter, filter cycle, brightness boost). [Toggle in Settings: Live]<br><sub>Options: Enable Bluetooth headset / remote shutter, Default wrist-shake gesture action, Default shake gesture sensitivity</sub> |
| **Boomerang &amp; Photo-to-Video Reel Studio** | Adds Studio #26 with pure Android hardware H.264 encoding for 2–5 photo Ken Burns/Crossfade MP4 Reels and smooth Forward-Reverse Video Boomerang loops saved to Movies/Locket. [Toggle in Settings: Live]<br><sub>Options: Default Photo Reel animation</sub> |
| **Bulk save moments** | Batch-downloads loaded History photos and videos in full quality to DCIM/Locket with original capture timestamps, friend/scope filters, and duplicate skip tracking. [Toggle in Settings: Live] |
| **Bypass Play Integrity for username search** | Fixes @username friend search on non-root patched APKs without Play Integrity by resolving via locket.cam &amp; fetchUserV2 when App Check is unavailable. [Toggle in Settings: Live] |
| **Bypass SSL pinning** | Trusts user-installed CA certificates and disables OkHttp certificate pinning and hostname checks for HTTPS proxy inspection. [Patch-time opt-in] |
| **Bypass forced updates** | Prevents forced update dialogs, Google Play in-app update flows, and automatic review prompts. [Toggle in Settings: Live (native Play update flow)] |
| **Bypass remaining reCAPTCHA gates** | Disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup that otherwise fail signature attestation on patched APKs. [Toggle in Settings: Restart] |
| **Camera brightness boost** | Adds a 1-tap max screen brightness boost (selfie fill-light / QR helper) in Settings and the camera viewfinder drawer. [Toggle in Settings: Live, default OFF] |
| **Camera grid overlay** | Draws a live composition grid (Rule of Thirds, 4x4, Golden Ratio, or Crosshair) and a quick toggle button on the viewfinder without appearing in captured photos. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default grid layout, Default grid opacity (%), Show viewfinder quick toggle button</sub> |
| **Camera orientation rotation** | Unlocks automatic camera control rotation and orientation handling when holding the phone sideways. [Toggle in Settings: Restart] |
| **Camera roll home preview** | Unlocks the live thumbnail preview of your latest Camera Roll photo on Locket's home camera screen. [Toggle in Settings: Restart] |
| **Camera zoom quick picker bar** | Adds a floating 1-tap focal-length bar (0.5× / 1× / 2× / 3× / 5×) over the camera viewfinder with smooth VisionCamera 5 hardware zoom transitions. [Toggle in Settings: Live]<br><sub>Options: Quick zoom picker stops, Smooth zoom animation, Show viewfinder Zoom Picker icon</sub> |
| **Cap camera photo resolution** | Caps VisionCamera's default photo output fallback at 1440x1920 (FHD_4_3) instead of 12MP+ UHD_4_3 for ~4x faster photo capture and lower RAM usage. [Patch-time only] |
| **Celebrity Star badge (self)** | Displays Locket's verified Celebrity star badge next to your own moments in History (strictly local &amp; self-only; defaults OFF in Settings). [Toggle in Settings: Restart] |
| **Chat conversation export** | Exports 1-on-1 DM threads (merging loaded messages and kept unsent vault entries) and full Group Chat histories to formatted .txt or structured .json files. [Toggle in Settings: Live]<br><sub>Options: Default export format</sub> |
| **Chat ghost mode** | Suppresses read receipts in 1-on-1 DMs and Group Chats (while clearing local badges) and adds a manual mark-as-read eye icon in chat headers. [Toggle in Settings: Restart (defaults OFF)] |
| **CineStill 800T Halation, Light Leak &amp; RGB FX** | Applies authentic analog film optical effects to captured Locket snapshots: CineStill 800T crimson highlight Halation, warm Light Leaks, RGB Prism dispersion, or full pack. [Toggle in Settings: Live]<br><sub>Options: Optical cinema film effect, Cinema FX intensity (%)</sub> |
| **Custom Gold theme &amp; accent color** | Replaces Locket's Gold theme accent color (patch-time) and unlocks a live 8-color Accent Palette Studio for VIP Widget Glow &amp; native studios. [Toggle in Settings: Live]<br><sub>Options: Gold theme accent color</sub> |
| **Custom app name** | Changes Locket's home-screen launcher name (for example 'Locket X0R' or 'Locket Gold') without changing the package ID. [Patch-time opt-in]<br><sub>Options: Launcher app name</sub> |
| **Custom quick reactions** | Replaces the Moment quick-reaction bar with your own custom emojis. [Toggle in Settings: Restart (defaults OFF)]<br><sub>Options: Quick-reaction emojis, Pin exact emoji order</sub> |
| **Deep History cache, Birthday &amp; client friend cap** | Expands offline History journal cache up to 60 months, unlocks Birthday frame/menu config, and raises client max_friends_count display cap. [Toggle in Settings: Restart]<br><sub>Options: History journal cache depth (months), Client max-friends cap</sub> |
| **Default back camera** | Starts the main camera on the back lens instead of the front selfie camera. [Toggle in Settings: Restart] |
| **Default start tab** | Lets you choose whether a plain launcher cold start opens Camera, History, or Chat without affecting widget taps, notifications, or deep links. [Toggle in Settings: Restart]<br><sub>Options: Default start tab</sub> |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket, while returning the genuine versionCode inside the app. [Patch-time opt-in] |
| **Disable haptic feedback** | Disables vibration and haptic feedback across camera, tabs, and buttons. [Toggle in Settings: Restart (defaults OFF)] |
| **Disable tracking and analytics** | Disables AppsFlyer, Amplitude, Sentry crash/tracing, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry. [Toggle in Settings: Live (native dispatchers &amp; Promise hooks; manifest flags stay disabled)] |
| **Doodle &amp; privacy mosaic blur studio** | Built-in touch photo editor to freehand draw, mosaic-blur sensitive faces or license plates, add text stamps &amp; save straight to DCIM/Locket. [Toggle in Settings: Live]<br><sub>Options: Default privacy mosaic block size (px)</sub> |
| **Dual-Camera PiP mode (BeReal style)** | Adds a BeReal-style 2-shot Front+Back Dual-Cam PiP capture pipeline (with viewfinder Dual toggle) and an interactive 2-photo Dual-Cam Studio supporting 4 corners, 4 border styles, and 1080×1080 export. [Toggle in Settings: Live]<br><sub>Options: Dual-Cam PiP corner, Dual-Cam PiP border style, Dual-Cam PiP size (%), +1 more</sub> |
| **Exact timestamps** | Replaces fuzzy relative dates (2h, 3d, just now) with compact exact clock times &amp; dates across History, Catch Up, and chat. [Toggle in Settings: Restart]<br><sub>Options: 24-hour clock, Always show chat timestamps</sub> |
| **Extended zoom tap stops** | Customize the camera zoom pill stop cycle (e.g. 0.5x / 1x / 3x or 0.5x / 1x / 2x / 3x) with live presets &amp; custom lists, safely clamped to each lens's hardware range. [Toggle in Settings: Restart]<br><sub>Options: Default zoom tap stops</sub> |
| **Extra caption presets** | Adds 8 decorative emoji &amp; gradient caption cards (Fit check, Coffee run, On my way, Weekend, Good vibes, Photo dump, Sunset, Late night) to the caption picker. [Patch-time only] |
| **Faster camera shutter** | Uses fast preview snapshots on Android 14+ (API 34+) instead of full-capture takePhoto. Trades HDR/low-light quality for shutter speed. [Toggle in Settings: Restart] |
| **Faster photo fallback** | Uses speed-first ZSL camera capture when Remote Config omits photo tuning and adds a live JPEG quality control (60–100%) on VisionCamera's PhotoOutputOptions. [Toggle in Settings: Live]<br><sub>Options: Default camera JPEG quality (%)</sub> |
| **Fix Weather &amp; Location overlays** | Restores live Weather (MET Norway / wttr.in / Open-Meteo failover) and Location search (OpenStreetMap Photon / Nominatim) overlays broken by App Check on re-signed APKs. [Toggle in Settings: Live] |
| **Fix reactions in History** | Includes from_memory: true in History reaction requests so reactions register on the server. [Patch-time only] |
| **FlashList fast gallery** | Enables Locket's high-performance FlashList gallery grid recycler for smoother 120Hz scrolling in History. [Toggle in Settings: Restart] |
| **Force crisp JPEG uploads** | Disables Android's WebP thumbnail down-conversion so Locket uploads crisp universal JPEG images matching iOS quality. [Toggle in Settings: Restart] |
| **Force-silent shutter** | Forces the camera shutter completely silent even when Remote Config sets shutterSound="on" or on JP/KR regional defaults, without affecting capture callbacks. [Toggle in Settings: Live] |
| **Frosted background blur** | Enables Locket's frosted glass background blur across navigation bars, reply bars, and sheets. [Toggle in Settings: Restart] |
| **Full-res avatar viewer &amp; save** | Long-press any profile avatar in chats, headers, or friend lists to preview it in full resolution and save it to Pictures/Locket. [Toggle in Settings: Live] |
| **Ghost Friends detector &amp; activity radar** | 100% offline Friend Activity Radar identifying dormant Ghost friends (configurable 7–180 day threshold), Top Active posters &amp; Night Owls, with 1080×1080 PNG summary card export. [Toggle in Settings: Live]<br><sub>Options: Ghost inactivity threshold (days)</sub> |
| **Ghost mode** | Prevents Locket from marking viewed History moments as seen and adds a manual mark-as-viewed eye icon on friend moments. [Toggle in Settings: Restart (defaults OFF)] |
| **Global custom app font** | Replaces Locket's typography globally with 6 curated styles or your own imported .ttf / .otf font file via Font Studio. [Toggle in Settings: Restart]<br><sub>Options: Default app font, Crisp bold weight</sub> |
| **Granular caption overlay filters** | Individually show or hide Music (Now Playing), Weather, Location, Star Review, Clock Time, and Decorative/Holiday caption cards in Locket's camera overlay drawer. [Toggle in Settings: Restart]<br><sub>Options: Show Music (Now Playing) caption, Show Weather caption, Show Location caption, +3 more</sub> |
| **Hide History friend suggestions** | Removes injected friend-suggestion cards from the History feed and dismisses nagging QR &amp; username discovery tooltips. [Toggle in Settings: Restart] |
| **Hide Locket in Recents** | Blanks Locket's thumbnail in Android's Recent Apps switcher without requiring biometric lock and without breaking in-app screenshots on Android 13+. [Toggle in Settings: Live, default OFF] |
| **Hide Rollcall banners** | Hides intrusive Rollcall promotional banners on the Home camera and Profile screens without breaking friends' Rollcall posts. [Toggle in Settings: Restart] |
| **Hide upgrade and invite prompts** | Hides Gold subscription banners, feature discovery popups, settings upsells, and rewarded referral prompts. [Toggle in Settings: Restart] |
| **High refresh rate (120Hz)** | Locks Locket's display window to your screen's highest supported refresh rate (120Hz/144Hz, or optional 90Hz/60Hz cap) to prevent OEM 60Hz throttling. [Toggle in Settings: Live]<br><sub>Options: Default target refresh rate</sub> |
| **High-contrast outdoor camera HUD** | Boosts camera HUD pill scrim opacity and WCAG AA contrast so zoom, timer, flash, and horizon overlays remain legible in direct sunlight. [Toggle in Settings: Live] |
| **High-quality media** | Uploads high-quality photos (92% WebP/JPEG, 1440px+), unlocks 1080p extended camera video recording, and loads full-res photos in History. [Toggle in Settings: Restart]<br><sub>Options: Photo upload size (px), Photo upload quality (%), Camera video resolution (px), +2 more</sub> |
| **Instagram &amp; TikTok Story Card Studio** | Adds an interactive 9:16 (1080×1920) Story Card Studio to export or share watermark-free Locket moments across 5 themes (Frosted Glass, AMOLED Midnight, Polaroid Story, Leica Editorial, Neon Accent). [Toggle in Settings: Live]<br><sub>Options: Default Story Card theme</sub> |
| **Interactive Poll, Streak &amp; Zodiac captions** | Unlocks Locket's hidden native 2-emoji interactive Poll creator, Live Flame Streak pill, and Zodiac Star Sign caption cards inside the camera overlay drawer. [Toggle in Settings: Restart]<br><sub>Options: Unlock Interactive Poll caption, Unlock Live Streak Flame caption, Unlock Zodiac Star Sign caption</sub> |
| **Interactive Sticker &amp; Transparent PNG Editor** | Upgrades Photo Editor with 12 Film/VN stickers plus SAF transparent PNG cutout import supporting drag, 2-finger pinch scale, and rotation before saving to DCIM/Locket. [Toggle in Settings: Live] |
| **Keep deleted Lockets** | Prevents History from removing cached Moments when senders delete them (Anti-Delete Moments). [Toggle in Settings: Restart] |
| **Keep reaction animations** | Keeps the emoji rain visible after sending or receiving a reaction even when Android system animations are turned off (e.g. Remove animations). [Patch-time only] |
| **Keep screen awake** | Prevents the screen from dimming or sleeping while Locket is open (ideal for framing shots, self-timers, or reading History). [Toggle in Settings: Live, default OFF] |
| **Keep seasonal &amp; holiday captions** | Keeps curated seasonal &amp; holiday gradient caption cards (Tet, Valentine, Summer, Mid-Autumn, Halloween, Christmas, New Year) available year-round via Locket's dynamic overlay_items pipeline (zero hardcoded offsets). [Toggle in Settings: Restart] |
| **Live 4-Shot Burst Photobooth Camera** | Arm sequential 2-shot or 4-shot live camera bursts (2×2 Grid, 4-Strip, or Polaroid Duo) that auto-compose a crisp 1440×1440 Photobooth directly onto the review screen. [Toggle in Settings: Live]<br><sub>Options: Default Live Burst layout, Default Live Burst frame palette</sub> |
| **Live Now-Playing Auto-Sync (YT Music / Spotify)** | Automatically reads real playing songs from YouTube Music, ReVanced YT Music, Spotify, SoundCloud &amp; Zing MP3 via non-root MediaSession/Broadcasts and populates Locket's Now Playing decoration live (&lt;1 ms). [Toggle in Settings: Live] |
| **Live camera filters (iOS &amp; Film)** | Adds 15 real-time GPU viewfinder &amp; capture filters (iOS Vivid, CPM35, D Classic, GRD R, Fuji Classic, Kodak 90s, B&amp;W Noir, Soft Pink, CineTeal...) switchable live from the camera drawer and Settings. [Toggle in Settings: Live]<br><sub>Options: Default camera filter, Show viewfinder filter button, Default filter intensity (%), +1 more</sub> |
| **Live photo badges (Battery, Love Counter &amp; Music)** | Burns glassmorphic live phone Battery %, Love/Anniversary day counter (D+), and Mini Music pills directly onto captured photos with an interactive Live Badges Studio. [Toggle in Settings: Live]<br><sub>Options: Imprint live Battery % badge, Imprint Love / Anniversary day counter, Imprint Mini Music pill, +1 more</sub> |
| **Live viewfinder Pro Color Tone &amp; LUT preview** | Adds Studio #23 for live Temperature, Contrast, Saturation &amp; Matte Film Fade grading on the camera viewfinder (Vulkan-safe), captured photos &amp; videos, plus live 3D LUT viewfinder preview. [Toggle in Settings: Live] |
| **Local drafts vault** | Privately archives captured &amp; graded camera shots into a bounded local drafts vault so cancelling review never loses a great photo. [Toggle in Settings: Live, default OFF]<br><sub>Options: Auto-archive camera captures when enabled, Max local drafts retained</sub> |
| **Local friend feed mute** | Hides chosen friends' moments from your History feed and Catch Up deck locally without unadding or notifying them, while keeping recipient pickers intact. [Toggle in Settings: Restart] |
| **Locket Gold ring &amp; badge** | Shows the client-side Locket Gold avatar ring and self-only Gold heart badge locally. [Toggle in Settings: Restart (badge defaults OFF)] |
| **Locket Wrapped &amp; activity analytics** | Adds an offline Locket Wrapped dashboard inside Settings (Top 10 Friends leaderboard, longest streak, photo/video ratio, peak hour) with 1-tap 1080x1080 Wrapped card export. [Toggle in Settings: Live] |
| **Long-press copy captions** | Long-press any moment caption to copy it to your clipboard, and enables copying captions on Group Chat moments from the chat menu. [Toggle in Settings: Live] |
| **Lossless square video passthrough** | Skips Media3 video re-encoding and stream-copies directly when a video already matches target square dimensions and upload size limit. [Toggle in Settings: Live] |
| **Mechanical camera shutter sounds** | Synthesizes realistic 44.1 kHz analog film shutter clicks (Leica M6, Nikon F3, Polaroid SX-70) with live Settings preview; honors Force-Silent Shutter &amp; defaults OFF. [Toggle in Settings: Live]<br><sub>Options: Mechanical shutter profile, Shutter sound volume (%)</sub> |
| **Memories calendar, Favorites &amp; Streak Guard** | Adds a monthly photo heatmap calendar, offline pinned Favorites album (immune to remote deletes) and local evening Streak Guard reminders. [Toggle in Settings: Live]<br><sub>Options: Enable local daily Streak Guard reminder, Streak Guard reminder hour (24h)</sub> |
| **Microphone toggle** | Adds a live microphone mute/unmute toggle in the camera viewfinder drawer and Settings to record videos with or without sound, and auto-requests RECORD_AUDIO permission. [Toggle in Settings: Live] |
| **Minimalist home-screen widget** | Turns Locket's home-screen widget into a clean minimalist photo frame by selectively hiding caption overlays, sender avatar, unread/streak badges, or decorative frames live. [Toggle in Settings: Live, default OFF]<br><sub>Options: Hide widget captions &amp; overlays, Hide sender avatar badge, Hide unread &amp; streak badges, +1 more</sub> |
| **Monthly Rewind 24/7** | Unlocks Locket's Monthly Rewind video recap generator and Journal banner every day of the month instead of only during the brief end-of-month window. [Toggle in Settings: Restart] |
| **Native UI Polish &amp; Hidden UX Flags** | Enables smooth Catch Up skeleton dismissal, smart username suggestions, native festive Year of the Horse icon &amp; suppresses repetitive QR discovery tooltips with independent Settings toggles. [Toggle in Settings: Restart]<br><sub>Options: Hide QR discovery tooltips, Enable smart username suggestions, Enable festive Year of the Horse icon</sub> |
| **Night Low-Light Boost &amp; optical pro controls** | Unlocks VisionCamera 5 hardware Night Low-Light Boost, Smooth Auto-Focus, Lens Distortion Correction, adjustable LED Torch strength (10–100%), and live AE/AF Lock in Camera Hardware Pro Studio. [Toggle in Settings: Live]<br><sub>Options: Enable Night Low-Light Boost, Enable smooth cinematic auto-focus, Enable optical distortion correction, +1 more</sub> |
| **No-Crop gallery blur fit &amp; Polaroid** | Keeps full portrait/landscape gallery photos uncropped inside a 1:1 Gaussian-blurred background or white/black Polaroid frame instead of slicing them square. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default No-Crop frame style</sub> |
| **Notification privacy shield** | Masks sender names, DM text, captions, and preview thumbnails on incoming push notifications (Lockscreen-only or Always Stealth mode) while keeping notification taps working. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default privacy masking mode, Default masked text</sub> |
| **Now Playing Music spoofer** | Auto-detects live Now Playing tracks from YouTube Music, Spotify, SoundCloud, Zing MP3 &amp; more (with HD album art &amp; 30s audio preview) plus instant custom song spoofing in Settings Studio. [Toggle in Settings: Live]<br><sub>Options: Spoofed music platform</sub> |
| **Offline Moment Search &amp; Biometric Secret Vault** | Adds Studio #29 for offline search across cached Locket history by caption, friend &amp; Photo/Video filter, plus a private .nomedia Secret Photo Vault locked behind biometric/PIN authentication. [Toggle in Settings: Live] |
| **Offline caption &amp; music history** | Maintains a bounded on-device history of recently used captions and Now Playing song tags for instant offline reuse with zero cloud upload. [Toggle in Settings: Live] |
| **Optical Lens FX (0.5× Fisheye, Bokeh &amp; Auto-HDR)** | Adds pure-pixel 0.5× Fisheye barrel lens distortion, Portrait radial bokeh, Tilt-Shift miniature, Disposable lens &amp; Backlight Auto-HDR rescue with interactive preview Studio #25. [Toggle in Settings: Live]<br><sub>Options: Default Optical Lens FX mode</sub> |
| **Panic privacy blur &amp; shake-to-lock shield** | Double-shake while Locket is open (0% background drain) to throw an instant FLAG_SECURE Obsidian Lock or interactive Decoy Calculator curtain over photos &amp; chats; defaults OFF. [Toggle in Settings: Live]<br><sub>Options: Panic curtain appearance, Foreground double-shake trigger, Require biometric / PIN to unlock</sub> |
| **Per-friend notification mute** | Silences push notifications (moments, Group Chats, reactions, and Rollcalls) from chosen friends live while optionally still delivering their 1-on-1 direct messages. [Toggle in Settings: Live]<br><sub>Options: Allow 1-on-1 direct messages</sub> |
| **Prevent double shutter firing** | Prevents duplicate full-photo shutter fallback on snapshot errors unless the camera preview truly had no frame ready. [Toggle in Settings: Restart] |
| **Privacy EXIF &amp; GPS scrubber** | Losslessly strips GPS location coordinates, serial numbers &amp; private EXIF comments from JPEG uploads before sending while keeping orientation. [Toggle in Settings: Live]<br><sub>Options: Also strip phone make &amp; model</sub> |
| **Pro exposure (EV), focus ring &amp; dual-lens filters** | Adds live hardware EV exposure compensation (-2.0..+2.0 EV), a viewfinder EV button, an animated golden Tap-to-Focus reticle, and separate Front vs Back camera filter presets. [Toggle in Settings: Live]<br><sub>Options: Default exposure bias (0.1 EV steps), Show viewfinder EV exposure button, Show golden Tap-to-Focus reticle, +1 more</sub> |
| **Pro-Mist glow, Leica frames &amp; Photobooth studio** | Adds optical Pro-Mist highlight bloom (1/8, 1/4, 1/2), Leica archival &amp; 35mm Kodak film frames, and an interactive 2x2 / 4-Strip Photobooth collage studio. [Toggle in Settings: Live]<br><sub>Options: Default Pro-Mist bloom, Default archival camera frame</sub> |
| **Quick Settings tile &amp; launcher shortcuts** | Registers a non-root Android Quick Settings 'Locket Snap' tile in the status shade and 4 app-icon long-press shortcuts (Quick Camera, History, Chat, Locket Settings). [Toggle in Settings: Live] |
| **Quick caption templates &amp; snippets studio** | Adds a curated bilingual caption templates, aesthetic kaomojis, and custom saved snippets studio with 1-tap clipboard copy inside Locket settings. [Toggle in Settings: Live] |
| **Real EXIF camera metadata &amp; signature** | Replaces static Leica/35mm header text with real device model &amp; EXIF lens specs (focal length, aperture, ISO) plus optional corner photography signature. [Toggle in Settings: Live]<br><sub>Options: Use real EXIF &amp; device metadata on archival frames, Default corner signature style, Default signature corner position</sub> |
| **Remote Config explorer** | Adds an in-app Firebase Remote Config browser &amp; typed override editor inside Locket Patches Settings (live for native getters, restart for JS). [Toggle in Settings: Live] |
| **Remove ads** | Disables history feed ads, ad reporting, client-side ad eligibility gates, and Nimbus ad SDK startup. [Toggle in Settings: Restart] |
| **Remove share watermarks** | Strips Locket overlay watermarks from shared History and Moment images while preserving normal saving and scaling. [Toggle in Settings: Live] |
| **Retro film date stamp** | Imprints a glowing 90s film-camera date stamp ('26 12 06) in the bottom-right corner of captured and uploaded Moment photos with 4 styles. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default date stamp style, Default date stamp corner, Default LED glow color</sub> |
| **Save &amp; share any moment** | Unlocks History sharing on restricted/celebrity accounts, exports raw video Memories as MP4, and removes Rewind watermarks. [Toggle in Settings: Restart] |
| **Scheduled Locket Queue &amp; 1-Tap Reminders** | Schedule photos &amp; captions for exact times (00:00, 23:00, or daily streak guard) with BigPicture notifications that auto-copy captions and stage the photo in 1 tap (Studio #28). [Toggle in Settings: Live] |
| **Screenshot &amp; recording privacy** | Blocks Android 14+ screenshot detection callbacks, strips FLAG_SECURE restrictions, and disables Sentry UI screenshot capture. [Toggle in Settings: Live] |
| **Selfie screen-flash boost** | Boosts display brightness to 100% before front-camera capture (with configurable warm-up delay and guaranteed restore) and lets you customize the softbox flash color tone. [Toggle in Settings: Live (peak brightness) / Restart (tone &amp; delay)]<br><sub>Options: Default screen-flash RGB tone, Selfie flash brightness (%), Boost screen brightness to 100%, +1 more</sub> |
| **Settings menu** | Adds a Locket-styled 'Locket Patches' bottom sheet inside Locket's Support settings to toggle patches live or on restart, plus a master Pause all patches switch.<br><sub>Options: Default diagnostic logging mode</sub> |
| **Show usernames in friend lists** | Always displays each account's @username under their display name in friend search results and suggestions. [Patch-time only] |
| **Smooth camera UI render** | Moves CameraConfig capture overrides off the synchronous React Native JS render thread to reduce camera UI jank. [Patch-time only] |
| **Spoof Firebase signing certificate** | Spoofs Locket's original release certificate SHA-1 for Firebase Installations, Remote Config, App Check, and Auth requests after re-signing. [Patch-time base dependency]<br><sub>Options: Original Firebase SHA-1</sub> |
| **Streak &amp; nudge silencer** | Unlocks Locket's built-in Notifications settings sheet, silences daily streak reminders and weekly Rollcall prompts live without muting friends' posts, and optionally hides streak UI counters. [Toggle in Settings: Live]<br><sub>Options: Silence daily streak reminders, Silence weekly Rollcall prompts, Hide streak counters in UI</sub> |
| **Text-Only Aesthetic Locket Status Studio** | Compose square 1080×1080 text-only mood &amp; quote Lockets across 8 themes without covering your camera, save to DCIM/Locket, or stage directly onto your next snap. [Toggle in Settings: Live]<br><sub>Options: Default Text Status theme</sub> |
| **Unlimited captions** | Raises Moment caption line/character caps and displays full multi-line captions in History without 4-line truncation. [Toggle in Settings: Restart]<br><sub>Options: Max caption lines, Max multi-line characters, Max single-line characters, +1 more</sub> |
| **Unlock Catch Up deck** | Enables Locket's hidden swipeable Catch Up card stack on widget taps and exposes the Catch-Up Preview row in Settings. [Toggle in Settings: Restart]<br><sub>Options: Always open Catch Up on widget tap</sub> |
| **Unlock Gold** | Unlocks client-side Locket Gold features and preserves custom Gold app icons, widget frames, and camera themes across launches. [Toggle in Settings: Restart] |
| **Unlock Groups chat, creation &amp; Rollcall** | Unlocks Locket Group Chat &amp; Group Creation (groups_feature_mode=enabled), raises the client group member cap, and enables Weekly Rollcall, Privacy Choices settings, and upload-failure alerts. [Toggle in Settings: Restart]<br><sub>Options: Client group member limit</sub> |
| **Unlock QR code &amp; scanner** | Enables Locket's hidden 3D gyroscope QR profile card and in-app camera QR friend scanner. [Toggle in Settings: Restart] |
| **Unlock all caption overlays** | Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7. [Toggle in Settings: Restart] |
| **Unmirror front camera** | Horizontally flips front-camera selfies so preview and uploaded photos match what you see. [Toggle in Settings: Restart (defaults OFF)] |
| **Unsend &amp; delete** | Unlocks Group Chat message unsend, removes the 24-hour DM unsend limit, and enables deleting any History moment. [Toggle in Settings: Restart]<br><sub>Options: Skip confirmation prompts</sub> |
| **Upload size debug** | Shows the exact photo/video file size as a toast and log entry right before Firebase Storage upload. [Toggle in Settings: Live, opt-in] |
| **Upload videos from camera roll** | Allows selecting and uploading videos from the device gallery alongside photos. [Patch-time only; requires Unlock Gold]<br><sub>Options: Max video file size (MiB)</sub> |
| **VIP friends incoming auto-save** | Star chosen VIP friends in Settings to automatically archive their incoming photos &amp; videos in full resolution to DCIM/Locket/VIP with deduplication. [Toggle in Settings: Live, default OFF]<br><sub>Options: Save into DCIM/Locket/VIP subfolder</sub> |
| **VIP home widget, slideshow &amp; frames** | Pin VIP or Favorite photos onto the home-screen widget with rotating slideshow and Gold Glow, Neon Cyber or Polaroid frames. [Toggle in Settings: Live]<br><sub>Options: Default VIP Widget photo mode, Default VIP Widget frame style</sub> |
| **Video GPU filters, date stamp &amp; no-crop** | Applies your active GPU film color filters, Retro Date Stamp, or No-Crop letterbox fit directly onto recorded and uploaded videos inside Media3 OpenGL. [Toggle in Settings: Live]<br><sub>Options: Sync active camera filter to videos, Imprint Retro Date Stamp on videos, Default No-Crop video fit</sub> |
| **Video Speed (Slow-Mo / 2×) &amp; Mute Export** | Change recorded &amp; gallery video speed (0.5× Cinematic Slow-Mo to 2.0× Time-Lapse) or strip video audio cleanly via Media3 Transformer. [Toggle in Settings: Live]<br><sub>Options: Default video export speed, Strip audio on video export</sub> |
| **Video Voice FX &amp; Custom MP3/M4A BGM Mixer** | Modulate recorded &amp; uploaded video voice pitch (Chipmunk, Deep Bass, Helium, Nightcore) via Media3 and mux local MP3/M4A background music into MP4 exports in Studio #27. [Toggle in Settings: Live]<br><sub>Options: Default Video Voice FX</sub> |
| **Video autoplay &amp; data saver** | Controls video moment autoplay (Always, Wi-Fi / unmetered only, or Tap to play), gates cellular video prefetching until tapped, and optionally starts videos muted with tap-to-unmute. [Toggle in Settings: Restart]<br><sub>Options: Video autoplay, Start videos muted</sub> |
| **Vietnamese viral caption pack** | Adds 12 Vietnamese Gen Z gradient caption cards (🇻🇳 Trend VN) and optional custom gradient caption cards to Locket's caption picker alongside Extra caption presets. [Toggle in Settings: Restart]<br><sub>Options: Custom gradient captions (optional)</sub> |
| **Virtual horizon level &amp; live sensor HUD** | Draws a zero-permission Leica/iOS tilt horizon spirit level (snaps Gold at 0°/90°), optional live ISO/shutter/aperture HUD strip, and optional VisionCamera 5 native debug overlay unlock. [Toggle in Settings: Live]<br><sub>Options: Show virtual horizon spirit level, Haptic micro-tick on flat level, Show live ISO / shutter telemetry HUD, +1 more</sub> |
| **Volume zoom &amp; self-timer** | Repurposes volume keys on the camera screen to step zoom stops or zoom smoothly ±0.5x (or restore stock shutter / system volume), and adds a live customizable 1–60 s photo &amp; video self-timer with viewfinder countdown HUD. [Toggle in Settings: Live]<br><sub>Options: Default volume rocker action, Default camera self-timer (seconds), Show viewfinder timer button</sub> |
| **Weather &amp; location overlay spoofer** | Spoof custom temperature, weather condition icons, day/night state, and custom city names inside Locket's live Weather &amp; Location overlays. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default spoof Weather enabled, Default spoofed temperature (°C), Default spoofed weather condition, +2 more</sub> |
| **Widget Shuffle, Privacy Blur Tile &amp; .zaxor Backup** | Adds 1-tap Home Widget memory shuffle, a Quick Settings 'Blur Widget' privacy tile, and passphrase-encrypted AES-256-GCM .zaxor All-in-One archive backup bundling Settings, custom LUTs &amp; Fonts. [Toggle in Settings: Live] |
| **Widget refresh control** | Customize the home-screen widget background refresh interval (0 = Manual only, 1-14 min AlarmManager, 15-720 min WorkManager) with live rescheduling. [Toggle in Settings: Live]<br><sub>Options: Widget refresh interval (minutes), Stealth widget open</sub> |
| **iOS-smooth History &amp; archive boost** | Unlocks 5,000-moment local archive (90d cache), 3x faster History pagination, 7-day friend profile cache, 24x parallel CDN downloads (OkHttp), 768 MiB Glide disk cache, and silences App Check stalls for buttery iOS-like scrolling with 100+ friends. [Toggle in Settings: Restart] |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `589.0.0.118.98` `588.1.0.66.98`

| Patch | Details |
|---|---|
| **AMOLED pure black theme** | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| **Adaptive thermal &amp; battery scroll governor** | Connects AuroraPerformanceGovernor to Messenger's foreground lifecycle to softly cap decorative refresh rate and animations under thermal throttling or Battery Saver without mutating saved preferences. [Toggle in Settings: Live] |
| **Allow landscape** | Unlocks landscape rotation across Messenger following your phone's auto-rotate setting while keeping calls and camera upright (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Allow screenshots &amp; screen recording** | Removes FLAG_SECURE restrictions on ephemeral, disappearing, View Once, and Quicksnap viewers so screenshots and screen recordings work freely. [Toggle in Settings: Live] |
| **Android Auto messages** | Unlocks Android Auto messaging notifications and appends the invisible Mark-as-Read action required for car readout and reply (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Appear offline** | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| **Ask before a call** | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| **Ask before messaging strangers** | Holds the first Send tap in a 1-on-1 chat with someone you aren't friends with; tap Send again within 5 seconds to confirm. [Toggle in Settings: Live] |
| **Auto reply to messages** | Automatically replies to matching or all incoming messages via Messenger's notification RemoteInput (works in E2EE chats with anti-loop protection &amp; cooldowns). [Toggle in Settings: Live] |
| **Bigger chat preview** | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| **Biometric &amp; PIN app lock** | Adds an opt-in non-root BiometricPrompt &amp; device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live] |
| **Block Meta AI chats** | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| **Block screenshot &amp; recording alerts** | Blocks Messenger's screenshot and screen-recording detection observers, Android 14 ScreenCaptureCallback, Android 15 ScreenRecordingCallback, and ephemeral SCREENSHOT GraphQL alerts. [Toggle in Settings: Live] |
| **Blur behind menus (Android 12+)** | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| **Bold and italic text** | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| **Change Photos picker package** | Redirects Messenger's media-tray Google Photos shortcut to a custom patched Photos package name (e.g., app.morphe.android.apps.photos).<br><sub>Options: Custom Photos package</sub> |
| **Chat bar buttons in + menu** | Consolidates extra composer bar buttons (camera, gallery, voice) cleanly into the '+' menu using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Chat focus timer &amp; break reminder** | Tracks active foreground Messenger session duration 100% locally (zero background battery drain) and displays a gentle break reminder after your chosen focus limit (15-60 min). [Toggle in Settings: Live] |
| **Clean tracking URLs** | Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live] |
| **Clone install** | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in]<br><sub>Options: Cloned package name, Cloned app label</sub> |
| **Compact quoted reply previews** | Clamps oversized quoted-reply snippet previews cleanly to 2 lines with ellipsis so more conversation stays visible on screen (instantly reversible). [Toggle in Settings: Live] |
| **Confirm double-back to exit** | Requires pressing Back twice within 2 seconds on Messenger's home screen to prevent accidental exits with Android gesture navigation. [Toggle in Settings: Live] |
| **Custom &amp; outlined tab icons** | Hooks TabBarPresenter.createRenderInfo so each bottom navigation tab can display custom PNG or outlined icons without touching any extra local registers. [Toggle in Settings: Restart] |
| **Custom app name** | Changes Messenger's launcher display label in AndroidManifest.xml.<br><sub>Options: Custom app name</sub> |
| **Custom home header** | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| **Custom launcher icon** | Restyles Messenger's adaptive launcher icon to minimal monochrome white-on-black or black-on-white at patch time (keeps Android 13 themed icon intact). [Toggle in Settings: Restart]<br><sub>Options: Launcher icon style</sub> |
| **Custom new-message notification sound** | Replaces Messenger's packaged new-message, send, sent, or in-app raw audio resources (.ogg/.m4a/.mp3/.wav &lt;= 1 MB) by SHA-256 hash at patch time.<br><sub>Options: New message notification sound path, Send sound path, Sent sound path, +1 more</sub> |
| **Customize message actions** | Lets you hide unwanted entries from the message long-press action bar (Reply, Forward, Copy, Delete, Bump, Pin) with live filtering. [Toggle in Settings: Live] |
| **Disable Audience Network** | Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch. |
| **Disable disappearing messages swipe-up** | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| **Enable chat heads &amp; split screen** | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| **Export message log (TXT &amp; JSON)** | Adds 1-tap TXT and JSON archive export inside the local Message &amp; Unsent Log modal with Android 13+ sensitive clipboard protection. [Toggle in Settings: Live] |
| **Fix Photos picker button not opening** | Bypasses Meta's SecureContextHelper IntentScope filter on both xapp and legacy media pickers so tapping Photos/Gallery always launches cleanly. |
| **Fix videos in chat heads** | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| **Fix videos that won't send (xHE-AAC)** | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| **GmsCore support** | Redirects Google Play Services, C2DM push, and CredentialManager availability checks to microG / GmsCore so Messenger runs on de-Googled devices without Play Services. [Opt-in]<br><sub>Options: GmsCore vendor group ID</sub> |
| **Hide AI sticker tools** | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| **Hide AI unread summaries** | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| **Hide Add friend button** | Removes the Add Friend shortcut button from conversation title bars in both legacy and newer bar layouts. [Toggle in Settings: Live] |
| **Hide Chat Moments** | Hides the Chat Moments navigation folder from your Messenger sidebar and tabs. [Toggle in Settings: Restart] |
| **Hide Create story tile** | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| **Hide Customize button** | Hides the Customize chat action button on conversation details screens. [Toggle in Settings: Restart] |
| **Hide Facebook buttons &amp; shortcuts** | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| **Hide Friend Requests** | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| **Hide Instants + button** | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| **Hide Mark as read action** | Hides the Mark as read row from chat-list long-press menus. [Toggle in Settings: Restart] |
| **Hide Notifications tab** | Hides the Notifications (Jewel) tab from the bottom navigation bar. [Toggle in Settings: Restart] |
| **Hide People You May Know** | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| **Hide People tab** | Hides the People tab from the bottom navigation bar. [Toggle in Settings: Restart] |
| **Hide Recent Reels in Search** | Removes recently viewed Reels rows from Messenger Search null-state results. [Toggle in Settings: Live] |
| **Hide Reels badge** | Hides distracting Reels badges on chat rows and previews. [Toggle in Settings: Restart] |
| **Hide Stories tab** | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Hide Suggested in Search** | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| **Hide View profile in empty chat** | Hides the View profile action button on the empty conversation header. [Toggle in Settings: Live] |
| **Hide Your story when sharing** | Removes Messenger's Your Story target from Android's share sheet and the in-app Send-to list so you never post to Story by mistake. [Toggle in Settings: Live] |
| **Hide ad context banner** | Hides click-to-message ad context banners inside business conversations. [Toggle in Settings: Restart] |
| **Hide avatar stickers tab** | Hides the 3D Meta Avatar tab from the sticker keyboard. [Toggle in Settings: Restart] |
| **Hide business suggested replies** | Hides automatic business suggested reply chips inside chats. [Toggle in Settings: Restart] |
| **Hide business typing suggestions** | Hides business suggest-as-you-type prompts in message composers. [Toggle in Settings: Restart] |
| **Hide call buttons** | Removes audio and video call buttons from chat top bars, business bars, and the New Message screen so you cannot tap one by accident. [Toggle in Settings: Live] |
| **Hide chat menu items** | Lets you hide chosen entries from the chat-list long-press context menu while keeping at least one row visible. [Toggle in Settings: Live] |
| **Hide chat promotions** | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| **Hide chosen chats from list** | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger X0R Vault. [Toggle in Settings: Live] |
| **Hide delivery receipts** | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| **Hide event promotions** | Hides Meta event promotion cards and upsell prompts. [Toggle in Settings: Restart] |
| **Hide games in calls** | Removes in-call games from video call menus and sharing lists (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Hide growth &amp; notes upsell prompts** | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| **Hide inbox ads** | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| **Hide inbox promotions** | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| **Hide inbox subtabs** | Hides the secondary inbox filter subtab bar (Chats / Channels / Unread). [Toggle in Settings: Restart] |
| **Hide joined community chats** | Keeps subscribed Facebook Community channels out of your main Chats inbox while leaving them accessible in Communities. [Toggle in Settings: Live] |
| **Hide messages with chosen words** | Masks messages containing your chosen keywords as [hidden] locally and suppresses their notifications without deleting anything. [Toggle in Settings: Live] |
| **Hide new message button** | Removes the Compose / New Message button from the top toolbar of the Chats screen. [Toggle in Settings: Live] |
| **Hide pictures on Blocked list** | Hides profile pictures on the Blocked accounts list while keeping names and the Unblock button. [Toggle in Settings: Live] |
| **Hide profile menu items** | Hides chosen entries from the in-chat sender-avatar popup menu using MenuItem.setVisible(false) so click indices stay aligned. [Toggle in Settings: Live] |
| **Hide read receipts** | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| **Hide recent photo card** | Stops the quick-send card above the message box that suggests sending your latest screenshot or photo. [Toggle in Settings: Live] |
| **Hide stories and notes tray** | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| **Hide strangers in Search** | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| **Hide tab badges** | Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button. [Toggle in Settings: Restart] |
| **Hide tab bar while scrolling** | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Hide tab labels** | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| **Hide typing indicator** | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| **High-contrast chat timestamps** | Boosts chat timestamp and date divider legibility to WCAG AA contrast in both AMOLED dark and light themes (instantly reversible). [Toggle in Settings: Live] |
| **Hold stories at the end** | Prevents stories from automatically advancing after the timer or video finishes so you can read at your own pace. [Toggle in Settings: Live] |
| **Install beside Meta apps** | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| **Invisible / dimmed buttons** | Dims or makes chosen toolbar and composer buttons visually transparent (0%-75%) while keeping their full tap areas responsive. [Toggle in Settings: Live] |
| **Jump to first message or date** | Adds a floating Jump-to-Top &amp; Date-Picker control inside conversations so you can page back to the very first message or any calendar date automatically. [Toggle in Settings: Live] |
| **Keep &amp; replay Quicksnap &amp; View Once** | Blocks local and server mark-seen / expiration calls for Quicksnap (consumption repo + GraphQL FBQuicksnapMarkSeenMutation) and View Once media across Classic, GraphQL, and E2EE MSYS chats so snaps can be replayed indefinitely without notifying the sender. [Toggle in Settings: Live] |
| **Keep a renamed copy working** | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| **Keep chat pop-ups** | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| **Keep emoji search on emoji** | Prevents typing in Messenger's emoji search box from jumping over to sticker search. [Toggle in Settings: Live] |
| **Keep screen awake** | Keeps the display awake (FLAG_KEEP_SCREEN_ON) while Messenger is active in the foreground. [Toggle in Settings: Live] |
| **Keep taps in chat preview** | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| **Keep the search bar** | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Keep unsent messages** | Intercepts ACTION_REVOKE_MESSAGE intents to prevent message removal and flags recalled message IDs in the Messenger X0R Message Log. [Toggle in Settings: Live] |
| **Liquid glass floating tab bar** | Styles Messenger's bottom navigation bar as a floating translucent rounded capsule with adaptive dark/light contrast and automatic clean stock restoration. [Toggle in Settings: Live] |
| **Live captions on calls** | Pipes far-end call audio into Android 13+ on-device SpeechRecognizer to render live real-time captions during voice and video calls without root. [Toggle in Settings: Restart] |
| **Mark as read button in chat** | Adds a floating blue checkmark button in chat: tap to mark the conversation read locally without sending Seen, or long-press to confirm sending a remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| **Mark as read stays on this phone** | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| **Mark chats read locally when opened** | Marks conversations read locally on your phone (clearing bold text and badge counts) whenever Hide read receipts holds back Seen on chat open. [Toggle in Settings: Live] |
| **Material You dynamic theme** | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| **Message log** | Captures incoming messages (including muted chats) locally inside app-private storage with searchable viewer &amp; unsent badges inside Messenger X0R. [Toggle in Settings: Live] |
| **Mini Chat rotation &amp; detach guard** | Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live] |
| **Native floating tab bar** | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Notify for restricted chats** | Delivers notifications for restricted contacts while keeping your active status and read receipts hidden from them. [Toggle in Settings: Live] |
| **Offer View once in every chat** | Always offers the View once toggle inside the media gallery picker across all conversations including group chats. [Toggle in Settings: Live] |
| **Open links externally** | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| **Open settings from logo &amp; menu** | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger X0R Control Hub directly. [Toggle in Settings: Live] |
| **Open your gallery app** | Redirects Messenger's gallery button to your phone's native gallery app via a translucent helper Activity with full image and video MIME support. [Toggle in Settings: Live] |
| **Paste photo into composer** | Routes photos pasted from your keyboard or clipboard into Messenger's editor instead of sending immediately so you can review or caption them. [Toggle in Settings: Live] |
| **Pause heavy media preload on cellular** | Pauses background video and rich media pre-fetching when connected to a metered cellular network while allowing explicit user taps to play immediately. [Toggle in Settings: Live] |
| **Pin more chats locally** | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Play sound in open chat** | Plays Messenger's in-app incoming message sound even when the conversation is already open on screen (respects ringer &amp; app sound settings). [Toggle in Settings: Live] |
| **Play video links in chat** | Plays YouTube, TikTok, Instagram, and Facebook video links inside a clean floating in-chat embed dialog with automatic cookie and storage wipe on close. [Toggle in Settings: Live] |
| **Preview chats on long press** | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Put gallery picks in chat** | Forces Messenger's composer attachment preview tray enabled so photos and videos picked from your gallery land cleanly inside the chat input bar. [Toggle in Settings: Live] |
| **Put words above photo** | Sends your typed composer caption ahead of attached photos and videos so your text message lands above the media bubble. [Toggle in Settings: Live] |
| **Quick reply templates &amp; canned phrases** | Stores up to 32 offline reusable reply templates with category tags, instant keyword search, and 1-tap clipboard copy inside Messenger X0R Settings. [Toggle in Settings: Live] |
| **Quicksnap Select All recipients** | Adds a 1-tap draggable ✓ Select All / Clear All pill (with automatic multi-page loading) to both Quicksnap Audience Picker and Audience List Editor so you can select all friends at once instead of tapping each person one by one. [Toggle in Settings: Live] |
| **Quiet incoming calls** | Silences incoming call ringtones, vibration, and full-screen pop-ups while keeping Answer/Decline in the notification shade. [Toggle in Settings: Live] |
| **Quiet mode** | Silences incoming message and call notifications during a timed break or nightly schedule while letting Special Contacts break through. [Toggle in Settings: Live] |
| **Record calls** | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| **Remember voice message playback speed** | Remembers your preferred voice note playback speed (1.25x, 1.5x, 2.0x) across Messenger voice messages instead of resetting to 1.0x every time. [Toggle in Settings: Live] |
| **Remove Meta AI** | Removes Meta AI surfaces (floating AI FAB, AI/MUSE bottom tabs, toolbar button, Create/Chat with AIs drawer items, and dynamic Meta AI MobileConfig flags). [Toggle in Settings: Live / Restart for tabs] |
| **Remove QuickSnap** | Removes Messenger's QuickSnap / Instants / S'more ephemeral photo sharing from the inbox tray, corner peek, toolbar, jewels, widgets, and push notifications. |
| **Restore old emoji drawer** | Disables Meta's redesigned emoji drawer using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Restore screens on re-signed builds** | Restores Meta self-signature trust and FBNS push checks on re-signed Messenger builds, and enables fallback launching for Threads and Instagram links. |
| **Save Quicksnap &amp; View Once media** | Adds a draggable 💾 Save button to Quicksnap and View Once viewers (with optional Auto-Save for Quicksnap) and unlocks native Save/Forward actions on E2EE View Once photos and videos using 100% non-root Android MediaStore. [Toggle in Settings: Live] |
| **Save any story** | Adds Messenger's native Save option to the More options menu on other people's photo and video stories (589 Redex-merged click dispatcher aware). [Toggle in Settings: Live] |
| **Save button for voice messages** | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| **Save voice messages you play** | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| **Scheduled messages** | Lets you queue scheduled messages (with exact or inexact AlarmManager fallback and reboot re-arming) and dispatch them through Messenger's native DirectReply pipeline. [Toggle in Settings: Live] |
| **Screen refresh rate** | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| **Search saved messages offline** | Adds an offline full-text SQLite message search screen running in an isolated ':zaxorsearch' process (zero POSIX lock interference) to search locally cached chat history. [Toggle in Settings: Live] |
| **Secure chat &amp; hide in Recents** | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| **See-through floating tab bar** | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| **Seen &amp; deleted message markers** | Draws subtle vector indicators beside incoming message bubbles whose Seen receipt is still held back (blue eye) or messages unsent by the sender (orange bubble) on 589 grouped Litho rows. [Toggle in Settings: Live] |
| **Select all chats in multi-select** | Adds Select All / Unselect All support inside Messenger's inbox multi-select bulk actions bar. [Toggle in Settings: Live] |
| **Send Instants from gallery** | Hooks Quicksnap / Instants capture frame decoding (588 direct callback &amp; 589 refactored pipeline) so you can pick and center-crop any EXIF-oriented gallery photo as an Instant. [Toggle in Settings: Live] |
| **Send photos at original quality** | Preserves full-resolution JPEG photo uploads (up to 20 MB) by disabling native UIT downscaling and passing original JPEG bytes through DefaultMediaTranscoder. [Toggle in Settings: Live] |
| **Send videos without re-encoding** | Keeps original video quality by bypassing bitrate-triggered re-encoding on uploads up to 25 MB in DefaultMediaTranscoder. [Toggle in Settings: Live] |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore.<br><sub>Options: Default settings language</sub> |
| **Show 40-character recovery code** | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| **Show Instants tab** | Adds the Quicksnap Instants camera tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Show Menu tab** | Restores the dedicated Menu tab in the bottom navigation bar using zero hardcoded MobileConfig IDs. [Toggle in Settings: Restart] |
| **Show People tab** | Adds the classic People contacts tab back into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Show Settings tab** | Adds the dedicated Me/Settings tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Show pinned messages bar** | Shows a clickable pinned-messages button inside MSYS and E2EE conversations that directly opens Messenger's native MsysPinnedMessagesListBottomSheet. [Toggle in Settings: Live] |
| **Skip passkey sign-in** | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |
| **Slide chats in and out** | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| **Smaller Stories &amp; Notes row** | Scales down Messenger's horizontal Stories and Notes tray at the top of your inbox (75%-95%) with width-compensated padding so more conversations fit on screen. [Toggle in Settings: Live] |
| **Special contacts tracker** | Passively tracks online/offline status and typing events for your chosen VIP contacts (0 extra network requests) and lets them break through Quiet Mode. [Toggle in Settings: Live] |
| **Spoof install source** | Reports Google Play Store (com.android.vending) as Messenger's installer package across PackageManager, InstallSourceInfo, and PackageInstaller checks. [Opt-in]<br><sub>Options: Installer package name</sub> |
| **Spoof package version** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA).<br><sub>Options: Spoofed versionCode</sub> |
| **Square profile pictures** | Reshapes Messenger profile pictures and story rings into crisp squares or rounded squares across Vito RoundingOptions, UserTile drawables, and Story rings. [Toggle in Settings: Restart] |
| **Stop MQTT telemetry** | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
| **Stop Meta PhoneID sync** | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| **Stop ad attribution uploads** | Stops LatStatusJob from reading Google Advertising ID and uploading attribution state to Meta. [Toggle in Settings: Live] |
| **Stop ad impression &amp; click events** | Stops inbox visibility impression events (inbox2_vr) and click-to-message ad entry reporting. [Toggle in Settings: Live] |
| **Stop analytics uploads** | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| **Stop attention dwell tracking** | Stops Messenger from logging fine-grained attention dwell timestamps (fb_ads_fine_grained_dwell). [Toggle in Settings: Live] |
| **Stop nearby Wi-Fi &amp; Bluetooth scans** | Stops Messenger's background Wi-Fi, Bluetooth, and location scan timers and masks SSID/BSSID reads outside WebRTC calls. [Toggle in Settings: Live] |
| **Strip photo GPS &amp; EXIF before send** | Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live] |
| **Swipe between bottom tabs** | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| **Thin story rings** | Draws thinner colored story rings around profile pictures at your chosen thickness (and suppresses rings automatically when Stories tray is hidden). [Toggle in Settings: Live] |
| **Translucent blurred chat bars** | Applies frosted translucent top header and bottom composer backdrops inside conversations with GPU RenderEffect blur on Android 12+ (clean translucent tint on API 26-30). [Toggle in Settings: Live] |
| **Typing indicator in chat list** | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Unsend several messages** | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| **Use phone camera app** | Routes Messenger's chat camera button to your device's native Camera app via a non-exported capture Activity and ContentProvider for crisp native HDR/night shots. [Toggle in Settings: Live] |
| **Use system emoji** | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| **Use system or custom font** | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |
| **Use your own chat sounds** | Hooks Messenger's in-app sound player so you can pick your own send, sent, and in-app chat sounds at runtime without repatching. [Toggle in Settings: Live] |
| **View stories anonymously** | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |
| **Write longer notes** | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger X0R: 60 / 120 / 250 / 500). [Toggle in Settings: Live]<br><sub>Options: Default Note character limit</sub> |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `experimental 9.96.0 build 10 74962` `experimental 9.96.0 build 7 74946` `9.95.0 build 3 74918` `9.95.0 build 3 74917` `9.95.0 build 3 74836` `9.94.0 build 2 74898` `9.94.0 build 2 74816` `9.93.0 build 8 74889` `9.93.0 build 8 74808` `experimental 9.93.0 build 7 74878` `9.92.0 build 9 74772` `9.91.0 build 10 74833` `9.91.0 build 10 74752` `9.90.1 build 12 74736` `9.90.0 build 10 74793` `9.90.0 build 10 74712` `9.89.0 build 14 74684` `9.88.0 build 7 74729`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Remaps dark gray backgrounds and Activity windows to pure #000000 AMOLED black dynamically. [Toggle in Settings: Live (recreate screen)]<br><sub>Options: Keep subtle elevated card contrast</sub> |
| **Allow UI screenshots** | Strips Window FLAG_SECURE on Netflix UI screens (note: hardware-protected Widevine L1 video surfaces remain OS-enforced). [Toggle in Settings: Live] |
| **App refresh rate (60Hz / 90Hz / 120Hz)** | Controls Netflix's display refresh rate: Smart Cinema (120Hz silky Browse + 60Hz battery-saving Player) or locked 60Hz, 90Hz, or 120Hz. [Toggle in Settings: Live]<br><sub>Options: Default refresh rate mode</sub> |
| **Audio volume boost (Loudness Enhancer)** | Attaches Android's LoudnessEnhancer (+3 dB to +15 dB) and API 28+ DynamicsProcessing Cinema DSP (Night Mode DRC, Dialogue Clarity, Cinema Bass) to ExoPlayer's AudioTrack, live-adjustable without restart. [Toggle in Settings: Live]<br><sub>Options: Default volume boost gain (dB), Default Cinema Audio DSP preset</sub> |
| **Auto-pause on headphone disconnect** | Automatically pauses active playback whenever wired headphones are unplugged or Bluetooth audio disconnects (ACTION_AUDIO_BECOMING_NOISY). [Toggle in Settings: Live] |
| **Auto-select profile** | Remembers your chosen profile and automatically skips the "Who's Watching?" profile gate on cold startup (skips PIN-locked profiles). [Toggle in Settings: Live]<br><sub>Options: Cold launch only</sub> |
| **Auto-skip intros &amp; recaps** | Automatically taps Skip Intro and Skip Recap in Netflix's player. Individually toggleable in Netflix X0R Settings. [Toggle in Settings: Live]<br><sub>Options: Skip intros, Skip recaps, Auto-play Next Episode immediately</sub> |
| **Binge-watch session timer &amp; eye-break notice** | Tracks continuous foreground Netflix PlayerActivity watch duration locally and displays a gentle non-blocking eye-break reminder after your session budget with zero telemetry. [Toggle in Settings: Live] |
| **Biometric &amp; PIN app lock** | Protects Netflix with Android BiometricPrompt / Device PIN authentication after leaving the app (100% non-root, API 28+). [Toggle in Settings: Live]<br><sub>Options: App Lock re-lock timeout</sub> |
| **Block UMA promo &amp; upsell popups** | Suppresses server-pushed UMA promo, survey, and plan-upsell dialogs/banners while preserving critical blocking account alerts unless overridden. [Toggle in Settings: Live]<br><sub>Options: Also block critical/blocking UMAs</sub> |
| **Block promo notifications &amp; permission nags** | Suppresses marketing/recommendation push notifications (messages &amp; NGC channels) and "Turn on Notifications" nag dialogs while preserving playback and download notifications. [Toggle in Settings: Live] |
| **Block telemetry &amp; analytics** | Strips Advertising ID / Install Referrer permissions, disables Firebase Analytics collection, and suppresses non-essential CL/Bugsnag telemetry uploads. [Toggle in Settings: Live]<br><sub>Options: Strip AD_ID &amp; Install Referrer permissions</sub> |
| **Bypass SSL pinning** | Trusts user-installed CA certificates via network_security_config and neutralizes OkHttp CertificatePinner / HostnameVerifier for HTTPS inspection proxies. [Patch-time opt-in] |
| **Bypass forced update** | Prevents Netflix from blocking playback or forcing an app upgrade via DeviceConfigData appMinVersion / maxAppLifeDays. [Toggle in Settings: Live] |
| **Bypass tamper protection** | Keeps a patched (re-signed) Netflix build from killing its own process after launch using bundled libnfkill.so. Non-root compatible and preserves Widevine L1. Required for all other Netflix patches. |
| **Cinema night filter, Extra-Dim &amp; OLED Blackout** | Adds Extra-Dim (below 1% brightness), warm blue-light night tint (Warm / Candle / Amber), and 1-tap OLED pure-black screen blackout to PlayerActivity. [Toggle in Settings: Live]<br><sub>Options: Default Extra-Dim strength, Default blue-light tint</sub> |
| **Custom UI font scale for browse cards** | Scales Netflix browse typography from 85% to 125% for easier readability or denser title rows, strictly skipping PlayerActivity so subtitle layout and DRM video surfaces remain untouched. [Toggle in Settings: Live] |
| **Custom app name** | Changes the Netflix launcher app name (default: Netflix X0R). [Patch-time]<br><sub>Options: App name</sub> |
| **Custom double-tap seek step** | Lets you customize double-tap forward/backward seek jump duration (5s, 10s, 15s, 20s, or 30s) live in Settings. [Toggle in Settings: Live]<br><sub>Options: Default double-tap seek step</sub> |
| **Custom hold-to-speedup rate** | Lets you customize Netflix's press-and-hold fast-forward speed (1.5x, 2.0x, 2.5x, or 3.0x) live in Settings. [Toggle in Settings: Live]<br><sub>Options: Default press-and-hold speed</sub> |
| **Custom player controls auto-hide timeout** | Lets you customize how quickly the player controls overlay fades out (1.5s, 3s, 5s, 10s, or Never auto-hide). [Toggle in Settings: Live]<br><sub>Options: Default controls auto-hide timeout</sub> |
| **Custom player orientation lock** | Lets you lock PlayerActivity to Landscape, Reverse Landscape, Sensor Landscape, Auto-Sensor, or Portrait (one-handed viewing in bed). [Toggle in Settings: Live]<br><sub>Options: Default player orientation lock</sub> |
| **Custom subtitle styling** | Overrides subtitle text color, font size (75%–175%), bottom vertical margin (2%–22%), font style (Bold/Serif/Mono), drop shadow / outline edge, and background opacity live inside Netflix X0R Settings. [Toggle in Settings: Live]<br><sub>Options: Default subtitle color, Default subtitle font size (%), Default subtitle vertical bottom margin (%), +1 more</sub> |
| **Declutter Home feed rows** | Selectively hides promo Billboard, Coming Soon / Trailers / Reminders, Top 10, and Clips / Trending rows from the Home feed. [Toggle in Settings: Live (pull-to-refresh)]<br><sub>Options: Hide top Billboard hero banner, Hide Coming Soon / Reminders / Trailers, Hide Top 10 rows, +1 more</sub> |
| **Default audio &amp; subtitle language** | Automatically selects your preferred audio language (Original, EN, JA, KO, VI, ZH...) and subtitle language (or Off) when starting playback without interfering with manual switching. [Toggle in Settings: Live]<br><sub>Options: Preferred audio language, Preferred subtitle language</sub> |
| **Default fill-screen video zoom** | Automatically enables crop-to-fill zoom on VideoViewContainer when playback starts to fill ultrawide phone displays; you can still pinch to zoom out anytime. [Toggle in Settings: Live] |
| **Disable Play Store auto-updates** | Bumps AndroidManifest versionCode by +10,000,000 so Google Play Store never silently overwrites your patched Netflix APK. [Patch-time]<br><sub>Options: versionCode offset</sub> |
| **Disable Post-Play credit shrink** | Automatically expands end credits back to full screen when Netflix shrinks the video into a Post-Play promo box. [Toggle in Settings: Live] |
| **Disable Smart Downloads &amp; Downloads For You** | Prevents Netflix Smart Downloads and Downloads For You from automatically downloading unsolicited titles while keeping manual downloads fully functional. [Toggle in Settings: Live] |
| **Disable autoplay** | Stops Netflix from auto-playing preview trailers while browsing and/or auto-advancing to the next episode. Each option is toggleable live in Settings. [Toggle in Settings: Live]<br><sub>Options: Stop preview autoplay, Stop next-episode autoplay</sub> |
| **Disable haptic feedback** | Silences View, Jetpack Compose, and Vibrator haptic feedback across the Netflix app and player controls. [Toggle in Settings: Live] |
| **Disable pause timeout** | Stops Netflix from closing the video player after several minutes of being paused, preserving your resume position. [Toggle in Settings: Live] |
| **Double-Back to exit** | Prevents accidental app exits from Netflix's root screen by requiring a second Back press within 2 seconds, without interfering with fragment/player Back or Android 13+ Predictive Back. [Toggle in Settings: Live] |
| **Ear health &amp; safe listening guard** | Locally tracks continuous high-volume (&gt;= 80%) headphone/Bluetooth playback and alerts you or gently lowers volume by 15% to protect hearing (100% on-device). [Toggle in Settings: Live]<br><sub>Options: High-volume exposure threshold (minutes), Auto gentle volume step-down (-15%)</sub> |
| **Enable split-screen multi-window** | Sets android:resizeableActivity="true" on Netflix's application and player activities so split-screen and freeform windows work on all devices. [Patch-time] |
| **Expanded &amp; persistent playback speed** | Raises Netflix's speed slider limit above 1.5x (up to 3.0x) and automatically remembers &amp; reapplies your chosen playback speed across episodes and movies. [Toggle in Settings: Live]<br><sub>Options: Default persistent playback speed</sub> |
| **Grayscale late-night browse mode** | Applies a GPU hardware-layer monochrome filter on Netflix browse screens for calmer late-night scrolling, automatically disabled in PlayerActivity so cinema colors and Widevine L1 video surfaces remain 100% untouched. [Toggle in Settings: Live] |
| **Hidden categories &amp; Surprise Me** | Bundles Netflix's 4,799+ secret genre codes with instant search, favorites, and a Surprise Me launcher activity accessible from Netflix X0R Settings. |
| **Hide Play Store rating prompts** | Suppresses Netflix's Google Play In-App Review flow so 5-star rating popups never interrupt browsing. [Toggle in Settings: Live] |
| **Hide content advisory &amp; rating badge** | Hides the age-rating and content advisory overlay (e.g. 16+, 18+, violence/language warning) shown in the corner when playback starts. [Toggle in Settings: Live] |
| **Hide device identifiers &amp; VPN** | Spoofs Settings.Secure android_id, zeroes Google Advertising ID (GAID), minimizes local network fingerprint (LAN IP/gateway/SSID), optionally hides carrier/SIM metadata, hides VPN transport, and optionally reports unmetered Wi-Fi. [Toggle in Settings: Live]<br><sub>Options: Spoof Android ID, Zero Google Advertising ID (GAID), Minimize local network fingerprint, +4 more</sub> |
| **Hide games rows** | Removes Netflix Games carousels and billboards from the Home feed. [Toggle in Settings: Live (pull-to-refresh)] |
| **Hide pause ads** | Prevents Netflix from presenting PauseAdsScreen and ModularPauseAdsScreen when playback is paused. [Toggle in Settings: Live] |
| **Hide player overlay buttons** | Cleanly hides unwanted Compose player bar buttons (Moments, Cast/Altcast, Lock, Report a Problem, Next Episode, Key Plays) with zero empty gaps. Individually toggleable in Settings. [Toggle in Settings: Live]<br><sub>Options: Hide Moments button, Hide Cast / Altcast button, Hide Lock button, +1 more</sub> |
| **High-contrast WCAG AA subtitle backdrop enhancer** | Enhances subtitle overlay legibility with a high-contrast WCAG AA/AAA scrim backdrop without touching Widevine L1 video surfaces and restores original subtitle styling cleanly when OFF. [Toggle in Settings: Live] |
| **Horizontal swipe-to-seek gesture** | Drag horizontally anywhere on PlayerActivity to scrub forward or backward with a live timestamp delta HUD (MX Player style). [Toggle in Settings: Live] |
| **Keep playing in background** | Keeps Netflix playing when you leave the app or turn off the screen. [Toggle in Settings: Restart] |
| **Keep screen awake &amp; Sleep timer** | Applies FLAG_KEEP_SCREEN_ON during playback and connects the in-app Sleep Timer to PlayerActivity. [Toggle in Settings: Live] |
| **Keep screen brightness** | Stops Netflix from overriding your system screen brightness during playback. [Toggle in Settings: Live] |
| **Local watch-time binge guard** | Shows a gentle 100% on-device break reminder after configurable continuous watch minutes (30–120m). [Toggle in Settings: Live]<br><sub>Options: Watch-time reminder interval</sub> |
| **Local watchlist &amp; episode notes** | Stores up to 64 offline show/episode notes, 1-5 star ratings, and rewatch reminders locally in Netflix X0R Settings with instant search and 1-tap text export. [Toggle in Settings: Live] |
| **Mute browse &amp; feed trailers** | Forces Home, Billboard, and Coming Soon mini-player preview trailers to stay muted even when preview autoplay is enabled. [Toggle in Settings: Live] |
| **Night-mode dynamic audio range leveler** | Engages Android multi-band Night Mode DRC dynamic range leveling on ExoPlayer AudioTrack sessions to clarify soft dialogue and tame loud effects while keeping Widevine L1 untouched. [Toggle in Settings: Live] |
| **Offline download &amp; surround tweaks** | Enables multi-channel surround audio for offline downloads and prevents server config from disabling the offline feature flag. [Toggle in Settings: Restart]<br><sub>Options: Enable multi-channel offline audio, Ignore server offline-disabled flag</sub> |
| **Offline episode timecode &amp; watch-notes vault** | Provides a private 100% offline episode timecode and watch-notes vault in UTF-8 JSON for saving scene timestamps and notes locally with zero cloud upload. [Toggle in Settings: Live] |
| **Per-app SOCKS5 / HTTP proxy** | Routes Netflix's Java/OkHttp &amp; HttpURLConnection traffic through a configurable SOCKS5 or HTTP proxy (with optional auth) live in Settings without system-wide VPN. [Toggle in Settings: Live]<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Per-device audio profiles** | Automatically switches your saved Volume Boost (dB) and Cinema Audio DSP presets (Off / Night DRC / Dialogue / Bass) whenever audio routes change between Bluetooth, Wired/USB headphones, and Speaker. [Toggle in Settings: Live] |
| **Picture-in-Picture always on** | Keeps Picture-in-Picture available even when Netflix disables it for your device via server config. [Toggle in Settings: Live] |
| **Player A-B Loop &amp; Quick Toolbox** | Adds a compact draggable "X0R" Quick Toolbox pill in the player for precision A-B dialogue looping (language learning), local watch-time tracking, and 1-tap access to Audio Boost, Night Filter, OLED Blackout, and Sleep Timer. [Toggle in Settings: Live]<br><sub>Options: Show draggable X0R pill inside player</sub> |
| **Player scene bookmarks** | Saves up to 32 timestamped favorite scenes or language-study checkpoints directly from the X0R Quick Toolbox pill and jumps straight back to any saved timestamp with one tap. [Toggle in Settings: Live] |
| **Player screen touch lock** | Adds a 1-tap full-screen Touch Lock (Child Lock) to the in-player X0R Quick Toolbox that absorbs accidental taps and swipes until double-tapped to unlock. [Toggle in Settings: Live] |
| **Remove bottom navigation tabs** | Selectively hide Clips (Fast Laughs), New &amp; Hot (Up Next), Search, or My Netflix tabs from the bottom bar. [Toggle in Settings: Live (restart for bar redraw)]<br><sub>Options: Hide Clips / Fast Laughs tab, Hide New &amp; Hot / Up Next tab, Hide Search tab, +2 more</sub> |
| **Remove cellular bitrate cap** | Lifts Netflix's client-side cellular bandwidth-saver cap (BwCap 600 kbps default and auto bandwidth throttling) for maximum quality on unlimited 4G/5G plans. [Toggle in Settings: Live] |
| **Respect rotation lock** | Keeps the player on one side of landscape while auto-rotate is off instead of flipping upside down. [Toggle in Settings: Live] |
| **Sanitize sharing links** | Strips tracking query parameters (trkid, shareUuid, shareType, trg, unifiedEntityIdEncoded, vlang) and optionally the 2-letter locale prefix from shared Netflix URLs while preserving clip timestamps. [Toggle in Settings: Live]<br><sub>Options: Strip 2-letter locale path prefix</sub> |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Netflix X0R' settings hub directly inside Netflix App Settings, launcher shortcuts, and zaxor-netflix://settings with live toggles, Master Pause, Sleep Timer, Hidden Categories, JSON Backup, and Diagnostic Logs.<br><sub>Options: Default settings language</sub> |
| **Skip "Are you still watching?" prompt** | Automatically confirms Continue Watching when Netflix's binge-watching interrupter prompt appears. [Toggle in Settings: Live] |
| **Skip startup splash &amp; Tudum sound** | Skips the full-screen animated Netflix startup logo video and Tudum audio cue for ~1.5s faster cold launch and quiet late-night opening. [Toggle in Settings: Live] |
| **Skip video ads** | Filters out pre-roll, mid-roll, and post-roll ad breaks from playback manifest models. [Toggle in Settings: Live] |
| **Stereo audio balance (Left / Right)** | Adjusts Left/Right stereo channel balance (-100% Left to +100% Right) live on ExoPlayer's AudioTrack for single-earbud listening or hearing comfort without touching Widevine DRM. [Toggle in Settings: Live]<br><sub>Options: Default stereo balance (%)</sub> |
| **Storage &amp; artwork cache cleaner** | Adds a 1-tap symlink-safe artwork and thumbnail cache cleaner in Netflix X0R Settings that reports reclaimable cache space while strictly preserving Widevine DRM licenses, offline downloads, and account data. [Toggle in Settings: Live] |
| **Swipe brightness &amp; volume gestures** | Adds MX-Player-style vertical swipe gestures to PlayerActivity: left half adjusts brightness, right half adjusts media volume with a translucent HUD. [Toggle in Settings: Live]<br><sub>Options: Left-side brightness swipe, Right-side volume swipe</sub> |
| **Thermal-aware UI refresh governor during playback** | Monitors Android thermal status during playback and steps UI display refresh down to 60Hz under moderate+ thermal load to preserve battery and smooth Widevine L1 decoding, restoring automatically when cool or OFF. [Toggle in Settings: Live] |
| **Unlock AV1 / HDR10 / Dolby Vision** | Overrides Netflix DeviceConfigData flags to enable AV1, HDR10, Dolby Vision, and AV1 HDR10+ on devices disabled by server config. [Toggle in Settings: Restart]<br><sub>Options: Enable AV1 codec, Enable HDR10, Enable Dolby Vision, +2 more</sub> |
| **Unlock catalog languages** | Overrides Netflix GraphQL, Falkor, and playback manifest locale headers (en-US, ja, ko, etc.) to surface titles hidden from your current UI language without VPN while preserving original subtitles, plus a 1-tap shortcut to native Profile Languages.<br><sub>Options: Default catalog locale</sub> |
| **Volume-key long-press seek** | Long-press Volume Up/Down inside PlayerActivity to seek forward/backward by your configured seek step (works hands-free even during Player Touch Lock or OLED Blackout; short tap adjusts volume normally). [Toggle in Settings: Live]<br><sub>Options: Long-press hold duration (ms)</sub> |

---

## Netflix (Android TV) (com.netflix.ninja)

<img src="https://publicmetadata.co.uk/com.netflix.ninja" width="48" height="48" alt="">

**Supported versions:** `13.2.2 build 27250` `13.0.1 build 25028`

| Patch | Details |
|---|---|
| **Change package name (Side-by-side clone)** | Installs Netflix TV X0R alongside official Netflix Android TV by rewriting package name, authorities, and custom permissions (zero signature borrowing).<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Netflix (Android TV).<br><sub>Options: Custom app name</sub> |
| **Keep TV screen awake** | Prevents premature Android TV screensaver activation while browsing. |
| **Minimize network telemetry &amp; AD_ID** | Removes AD_ID and AdServices tracking permissions, disables AppMeasurement services, and configures Firebase/GAID opt-out metadata without altering DRM or playback verification. |
| **Netflix TV X0R Settings Hub** | Embeds the D-pad friendly Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, OLED TV Night Dimmer &amp; Sleep Timer) with zaxor-netflixtv://settings deep link. Widevine DRM &amp; CertCheck remain untouched. |
| **OLED TV Night Dimmer** | Adds an adjustable warm ambient screen dimmer (0–65%) inside the Netflix TV X0R Hub. |
| **Sleep timer (Auto-standby)** | Adds a 15 / 30 / 60 / 120-minute auto-standby sleep timer inside the Netflix TV X0R Hub. |

---

## PicsArt (com.picsart.studio)

<img src="https://publicmetadata.co.uk/com.picsart.studio" width="48" height="48" alt="">

**Supported versions:** `30.9.5` `30.7.8`

| Patch | Details |
|---|---|
| **Change package name (Side-by-side clone)** | Installs PicsArt X0R alongside official PicsArt by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of PicsArt.<br><sub>Options: Custom app name</sub> |
| **Disable tracking &amp; telemetry** | Removes AD_ID and AdServices tracking permissions, disables AppMeasurement receivers/services, and opts out of Firebase analytics. |
| **Hide Try PRO button** | Hides the promotional Try PRO upsell badge in the editor toolbar cleanly (does not unlock paid tiers or bypass watermarks). Toggleable live in the X0R Hub. |
| **High refresh rate (120Hz) &amp; Keep awake** | Requests the highest supported display refresh rate and keeps the screen awake while editing. |
| **OLED Night Dimmer** | Adds an adjustable warm amber eye-protection overlay (0–65%) inside the PicsArt X0R Hub. |
| **PicsArt X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, OLED Night Dimmer &amp; hook diagnostics) with zaxor-picsart://settings deep link. |
| **Remove ads** | Enables PicsArt's internal ad-disabled check cleanly via zero-R8 string matching. Toggleable live in the X0R Hub. |

---

## Pinterest (com.pinterest)

<img src="https://publicmetadata.co.uk/com.pinterest" width="48" height="48" alt="">

**Supported versions:** `14.46.0` `14.45.0` `14.44.0` `14.30.0` `14.25.0`

| Patch | Details |
|---|---|
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Pinterest X0R installs side-by-side alongside stock Pinterest (GPL-3.0 credit: SysAdminDoc/HushPinterest).<br><sub>Options: Clone package name (blank = com.pinterest.x0r), Custom app name</sub> |
| **Disable AppsFlyer tracking** | Live-toggleable neutralization of AppsFlyerLib init() and isStopped() so attribution data is never transmitted (GPL-3.0 credit: SouBryan/pinterest-morphed). |
| **Disable Bugsnag crash tracking** | Removes Bugsnag API_KEY metadata so crash telemetry never initializes or uploads (GPL-3.0 credit: SouBryan/pinterest-morphed, binarymend/morphe-patches). |
| **Disable Firebase &amp; Google Analytics** | Deactivates Firebase Analytics/Crashlytics/Performance SDKs and sets all four Google Analytics consent defaults to false (GPL-3.0 credit: SouBryan/pinterest-morphed, ineednotitle/Proteus-Patches). |
| **Disable Google Ads &amp; Privacy Sandbox** | Removes AdMob initialization metadata, AD_SERVICES_CONFIG Privacy Sandbox property, and Advertising ID / Attribution permissions (GPL-3.0 credit: SouBryan/pinterest-morphed, Mubelotix/my-morphe-patches). |
| **Disable Google Engage integration** | Removes GoogleEngageBroadcastReceiver and live-toggleably neutralizes GoogleEngageWorker.createWork() (GPL-3.0 credit: SouBryan/pinterest-morphed). |
| **Disable screenshot detection** | Removes Android 14+ DETECT_SCREEN_CAPTURE permission and live-toggleably disables screen capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R floating control pill and redacted CrashGuard Safe Mode diagnostics. |
| **Hide ad views** | Live-toggleably collapses Pinterest's ad-specific views (TextAdView, promoted closeup bars, board sponsor headers) to View.GONE on construction (GPL-3.0 credit: SouBryan/pinterest-morphed). |
| **Hide promoted pins** | Live-toggleable zero-R8 Gson @SerializedName neutralizer for promoted pins, shopping-carousel ads, native ads, and ad_data payloads (GPL-3.0 credit: SouBryan/pinterest-morphed). |
| **Hide shopping &amp; product pins** | Live-toggleable zero-R8 neutralizer for shopping, buyable, and product pin flags across Pinterest feeds (GPL-3.0 credit: SysAdminDoc/HushPinterest). |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm OLED eye-comfort dimmer (0–65%), Keep Screen Awake toggle, and automatic highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents privacy shield concealing Pinterest screens in Android Recents. |
| **Sanitize copied links** | Live-toggleably resolves pin.it / url_shortener links and strips tracking parameters before placing URLs on the clipboard (GPL-3.0 credit: SouBryan/pinterest-morphed, browzomje/browzomje-patches). |
| **Sanitize sharing links** | Live-toggleably strips UTM, sfo, epik, and sender tracking parameters from the Android share sheet Intent (GPL-3.0 credit: SouBryan/pinterest-morphed). |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center, Quick Profiles &amp; CrashGuard) into Pinterest via zaxor-pinterest://settings, launcher shortcut, and floating X0R pill. |

---

## Reddit (com.reddit.frontpage)

<img src="https://publicmetadata.co.uk/com.reddit.frontpage" width="48" height="48" alt="">

**Supported versions:** `2026.49.0` `2026.48.2` `2026.48.0` `2026.47.0` `2026.46.0` `2026.44.0`

| Patch | Details |
|---|---|
| **Block NSFW content** | Opt-in safe-search enforcement, over-18 lockout, NSFW thumbnail blurring, and mature feed post filtering (GPL-3.0 credit: warleysr/reddit-nsfw-blocker). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, FileProvider/ContentProvider authorities, and launcher label so Reddit X0R installs side-by-side alongside stock Reddit.<br><sub>Options: Clone package name (blank = com.reddit.frontpage.x0r), Custom app name</sub> |
| **Collapse or hide AutoModerator &amp; bot comments** | Live-configurable collapse or hide for u/AutoModerator, App-badged bots, and stickied mod notices across comment threads (GPL-3.0 credit: bin0culars/bin0culars-patches, henr1klmb/henr1k-patches). |
| **Disable QUIC (Force TCP)** | Live-toggleable hook on CronetEngine.Builder.enableQuic(Z) routing Reddit requests over TCP for VPN/proxy stability (GPL-3.0 credit: bryceaspringfield/morphe, TahmidSummy/proxy-patches). |
| **Disable bottom navigation bar auto-hide** | Live-toggleable pin keeping the bottom navigation bar visible while scrolling feeds (GPL-3.0 credit: jkennethcarino/adobo, bin0culars/bin0culars-patches). |
| **Disable home feed auto-refresh** | Stops automatic home feed resets after reading a post or returning to Reddit (GPL-3.0 credit: jkennethcarino/adobo). |
| **Disable home feed swipe** | Disables the horizontal page swipe gesture between Home and Popular feeds (GPL-3.0 credit: jkennethcarino/adobo). |
| **Disable home screen redirect** | Live-toggleable block on automatic redirects back to the Home screen after returning from background (GPL-3.0 credit: jkennethcarino/adobo). |
| **Disable post detail swipe** | Disables horizontal swiping between adjacent posts on the post detail screen (GPL-3.0 credit: jkennethcarino/adobo). |
| **Disable screenshot banner &amp; detection** | Removes Android 14+ DETECT_SCREEN_CAPTURE permission and live-toggleably disables Reddit's screenshot callback banner (GPL-3.0 credit: jkennethcarino/adobo). |
| **Enable guest mode** | Live-toggleable guest browsing bypass allowing Reddit browsing without forced sign-in (GPL-3.0 credit: jkennethcarino/adobo, Santodan/santodan-patches). |
| **Hide Reddit Answers &amp; Ask button** | Live-toggleable removal of the Reddit Answers AI preview and trailing Ask search bar button (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide awards** | Live-toggleable hiding of Reddit awards and Gold entry points on posts and comments (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide community highlights** | Live-toggleable hiding of the pinned Community Highlights carousel in subreddits (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide community menu badge** | Live-toggleable hiding of the red unread badge on the community drawer menu button (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide crosspost** | Live-toggleable hiding of the Crosspost/Repost button on Reddit posts (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide post view counts** | Live-toggleable removal of view count indicators from post headers (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide related posts** | Live-toggleable removal of the Related Posts recommendation section at the bottom of posts (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide share count** | Live-toggleable hiding of numeric share counters on posts (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide upvote scores** | Live-toggleable hiding of upvote scores on posts and comments (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide user community badges** | Live-toggleable hiding of user achievement badges on comments (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide user flairs** | Live-toggleable hiding of user flairs next to usernames in comments (GPL-3.0 credit: jkennethcarino/adobo). |
| **Hide videos for you carousel** | Live-toggleable removal of the Videos For You recommendation carousel between feed posts (GPL-3.0 credit: jkennethcarino/adobo). |
| **Keyword &amp; subreddit content filter** | Live-configurable filtering of Reddit feed posts by custom blocked keywords, subreddits, and authors configured inside Reddit X0R Control Hub (GPL-3.0 credit: bryceaspringfield/morphe, ineednotitle/Proteus-Patches). |
| **Make system navigation bar transparent** | Makes the Android system navigation bar fully transparent edge-to-edge (GPL-3.0 credit: jkennethcarino/adobo). |
| **OLED comfort dimmer, Keep awake &amp; 120Hz+** | Adds a live-adjustable warm OLED eye-comfort tint dimmer (0–65%), Keep Screen Awake while reading, and automatic highest display refresh rate selection. |
| **Open external links directly** | Live-toggleable bypass of out.reddit.com click-tracking redirects when opening external URLs (GPL-3.0 credit: jkennethcarino/adobo, ineednotitle/Proteus-Patches). |
| **Privacy recents shield &amp; Floating X0R pill** | Adds an opt-in FLAG_SECURE recents privacy shield, draggable non-blocking floating Aurora X0R pill, and redacted CrashGuard Safe Mode diagnostics. |
| **Remove ads and telemetry** | Live-toggleable removal of GraphQL feed, search, and comment ads plus blocking Reddit/Branch telemetry and deactivating Firebase Analytics/Perf (GPL-3.0 credit: jkennethcarino/adobo). |
| **Sanitize share links** | Live-toggleable unshortening and tracking-parameter removal for shared Reddit URLs (GPL-3.0 credit: jkennethcarino/adobo). |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center, Quick Profiles &amp; CrashGuard) into Reddit via zaxor-reddit://settings, launcher shortcut, and floating X0R pill. |

---

## Remini (com.bigwinepot.nwdn.international)

<img src="https://publicmetadata.co.uk/com.bigwinepot.nwdn.international" width="48" height="48" alt="">

**Supported versions:** `3.7.1481.202527932`

| Patch | Details |
|---|---|
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Remini X0R installs side-by-side alongside stock Remini.<br><sub>Options: Clone package name (blank = com.bigwinepot.nwdn.international.x0r), Custom app name</sub> |
| **Disable ads &amp; mediation SDKs** | Strips Advertising ID / Privacy Sandbox permissions and live-toggleably blocks AdMob, AppLovin, and IronSource ad SDK initialization without touching paid entitlements. |
| **Disable analytics &amp; telemetry** | Disables Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly via manifest opt-out flags and live-toggleable SDK guards. |
| **Disable screenshot detection** | Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and live-toggleably guards screen-capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R control pill and redacted CrashGuard Safe Mode diagnostics. |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents shield concealing private media projects in Android Recents. |
| **Remove media location permission** | Removes ACCESS_MEDIA_LOCATION from AndroidManifest so photo GPS EXIF coordinates remain private. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into Remini via zaxor-remini://settings and floating X0R pill. |

---

## Snapchat (com.snapchat.android)

<img src="https://publicmetadata.co.uk/com.snapchat.android" width="48" height="48" alt="">

**Supported versions:** `14.35.1.0` `14.33.1.0`

| Patch | Details |
|---|---|
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Snapchat X0R installs side-by-side alongside stock Snapchat.<br><sub>Options: Clone package name (blank = com.snapchat.android.x0r), Custom app name</sub> |
| **Disable ads &amp; Blizzard analytics** | Live-toggleable blocking of Stories/Spotlight/Chat ad gates, chat feed sponsored requests, Blizzard analytics uploads, and Advertising ID permissions (GPL-3.0 credit: josselinonduty/morphe-patches). |
| **Disable location &amp; Loda services** | Removes location permissions, disables Loda location services, and live-toggleably reports no usable location provider (GPL-3.0 credit: josselinonduty/morphe-patches). |
| **Disable screenshot &amp; recording flags** | Removes Android 14/15 DETECT_SCREEN_CAPTURE &amp; DETECT_SCREEN_RECORDING permissions and disables screen-capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R floating control pill and redacted CrashGuard Safe Mode diagnostics. |
| **Hide My AI &amp; Team Snapchat rows** | Live-toggleable chat feed filter hiding My AI and Team Snapchat rows without hardcoded R8 class names (GPL-3.0 credit: josselinonduty/morphe-patches). |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm OLED eye-comfort dimmer (0–65%), Keep Screen Awake toggle, and highest display refresh rate selection. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents privacy shield concealing Snapchat previews in Android Recents. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into Snapchat via zaxor-snapchat://settings and floating X0R pill. |
| **Show honest compatibility disclaimer** | Shows a one-time disclaimer noting signature spoofing is strictly excluded and recommending secondary accounts (GPL-3.0 credit: josselinonduty/morphe-patches). |

---

## SoundCloud (com.soundcloud.android)

<img src="https://publicmetadata.co.uk/com.soundcloud.android" width="48" height="48" alt="">

**Supported versions:** `2026.12.03-release` `2026.11.20-release` `2026.11.02-release` `2026.10.28-release` `2026.09.09-release` `2026.08.26-release`

| Patch | Details |
|---|---|
| **120Hz Smooth UI &amp; Top Fans** | Fixes Likes screen scroll jank, smooths player collapse transitions, eliminates idle 120fps ring/marquee/spinner redraws, polishes Read More links, and restores Top Fans leaderboard visibility. |
| **A-B Loop** | Loops a chosen A-to-B segment on the current track from the Zaxor Settings panel. |
| **AMOLED true black dark theme** | Turns dark theme surfaces, bottom navigation bar, and mini-player footer pure black (#000000) for OLED displays while preserving orange accents and yielding automatically to Liquid Glass. |
| **Auto-pause on headset disconnect** | Registers an ACTION_AUDIO_BECOMING_NOISY safeguard so unplugging wired headphones or disconnecting Bluetooth earbuds pauses playback immediately without speaker blasts. |
| **Auto-skip 30s preview tracks** | Automatically skips 30-second snipped Go+ preview tracks in playlists and stations. |
| **Auto-switch EQ per audio output** | Detects Bluetooth, Wired/USB-C DAC, and Phone Speaker route changes via Android AudioDeviceCallback and automatically applies your preferred 10-band EQ preset per output. |
| **Battery optimization (polling &amp; Wi-Fi lock)** | Extends background inbox polling from 30s to configurable 60s–300s (default 180s) and releases idle ExoPlayer Wi-Fi wake locks while preserving all permissions and security protections. |
| **Biometric &amp; PIN app lock** | Protects SoundCloud behind Android BiometricPrompt (fingerprint, face, or device PIN) with configurable lock timeout and automatic pass-through if no device lock is configured (100% non-root). |
| **Block MoEngage promos &amp; upsell banners** | Suppresses startup MoEngage marketing popups and nudges, hides the Library upgrade button, and suppresses SDUI Home upsell/ad banner placeholders. |
| **Bluetooth reconnect auto-play suppression guard** | Monitors Android AudioDeviceCallback for Bluetooth A2DP/BLE reconnects and suppresses unwanted car-stereo or earbud auto-resume blasts when music was paused. |
| **Change package name** | Renames the SoundCloud package ID, internal receiver permission, and ContentProvider authorities so modded SoundCloud installs alongside stock SoundCloud.<br><sub>Options: Package name, Update receiver permissions, Update provider authorities</sub> |
| **Clean shared tracking URLs** | Automatically strips si, utm_*, ref, fbclid, and gclid tracking parameters when copying or sharing SoundCloud links. |
| **Compact 2×2 square player widget** | Adds a compact 2×2 dark square home-screen player widget synced live with track artwork, title, artist, and media transport controls. |
| **Crash log &amp; exit diagnostics** | Records PII-safe uncaught crash traces to a rolling 256 KB fsync file and includes Android 11+ historical process exit reasons (ANR, native crash, OOM) in X0R Diagnostic Logs. |
| **Curated dark theme palettes** | Applies a curated dark color scheme (Catppuccin Mocha, Nord, Dracula, Tokyo Night, or Midnight Ocean) to SoundCloud surfaces, dialogs, and accents.<br><sub>Options: Dark theme palette</sub> |
| **Custom app name** | Sets a custom launcher display label for SoundCloud without modifying the package ID.<br><sub>Options: Custom app name</sub> |
| **Custom waveform accent color** | Recolors SoundCloud's played audio waveform bars with curated accent presets or any custom #RRGGBB hex color chosen live in SoundCloud X0R Settings. |
| **Customize bottom bar &amp; start tab** | Hide optional bottom navigation tabs (Home, Feed, Search), preserve selected tab across bar rebuilds, and choose your preferred default launch tab. |
| **Disable OneTrust consent popup** | Routes SoundCloud to its built-in NoopPrivacyConsentController when enabled and collapses the OneTrust consent banner layout. |
| **Disable screenshot share sheet** | Disables Android 14+ screenshot capture callbacks and the pop-up 'Share screenshot' sheet. |
| **Display Studio (120Hz · Orientation · Warm Tint)** | Adds live 60/90/120Hz preferred display refresh rate control, portrait/landscape orientation lock, warm blue-light tint overlay, and optional dusk-to-dawn (21:00–06:00) night schedule. |
| **Double-back to exit SoundCloud** | Prevents accidental exits by requiring two Back presses within 2 seconds on the root MainActivity while preserving in-app back navigation, Android 13+ Predictive Back, and failing closed under Biometric App Lock. |
| **Double-tap artwork to seek** | Adds smooth double-tap left/right seek gestures (+/-10s, +/-15s, or +/-30s) directly on the full-screen player artwork with a subtle translucent feedback indicator. |
| **Dynamic cover-tinted widget heart** | Extracts a contrast-fitted accent color from the playing track's album cover and dynamically tints the home screen player widget heart icon. |
| **Ear Health &amp; Safe Listening Guard** | Tracks continuous high-volume (&gt;= 80%) headphone and Bluetooth listening exposure, alerts after your configured safe limit (15-120 min), and optionally lowers volume gently by -15%. |
| **Filter home sections** | Filters promotional, upsell, buzzing, and algorithmic recommendation carousels out of the SoundCloud Home feed (live toggle in Settings). |
| **Fix 'Play next' queue order** | Fixes SoundCloud's 'Play next' insertion order so consecutive taps play in natural FIFO order right after the current track without shifting the playing slot. |
| **Fix 'Your likes' widget covers** | Prevents null or corrupt cached cover images from breaking SoundCloud's 'Your likes' home screen widget. |
| **Fix Android 14+ background playback** | Guards MediaService's cached foreground flag against OS demotion on Android 14–17 by checking Service.getForegroundServiceType() and re-pinning mediaPlayback cleanly. |
| **Fix Android 8–10 edge-to-edge overlap** | Prevents SoundCloud from forcing legacy edge-to-edge window flags on Android 8–10 (API &lt; 30) where bars otherwise overlap the player. Automatic no-op on Android 11+. |
| **Fix notification cover artwork** | Fixes Android 13+ notification and lock-screen artwork placeholders by resolving the installed package's imageProvider authority dynamically. |
| **Focus Pomodoro listening timer** | Adds a study/work Focus Pomodoro timer (25/5, 50/10, 15/3) inside SoundCloud X0R that cycles focus and break blocks, pauses music on break, and tracks completed sessions offline. |
| **HD Cover Art Viewer &amp; Saver** | Preview and save full-resolution track cover artwork directly to Pictures/SoundCloud X0R via zero-permission Android MediaStore, with strict official SoundCloud CDN validation and offline metadata fallback. |
| **Hide Cast button** | Hides SoundCloud's Chromecast button in toolbar menus and standalone media route views (live toggle in Settings). |
| **Hide Message / Inbox icon** | Hides the top toolbar Inbox icon and direct-message buttons on artist profiles (live toggle in Settings). |
| **Hide Play Services missing dialog** | Suppresses Google Play Services availability error dialogs and notifications on Huawei and de-Googled devices. |
| **Hide Upload &amp; Notification Bell icons** | Hides the top toolbar Upload and Notification Bell icons on the SoundCloud Home header (live toggle in Settings). |
| **Hide duplicate recommendations** | Filters duplicate and re-uploaded tracks across Home SDUI carousels, galleries, and Search/Home sections. |
| **Hide library import banner** | Hides the recurring third-party 'Transfer your gems' library import prompt banner inside the Library screen. |
| **Hide pop-up player comments** | Hides timed listener comment pop-ups floating over the full-screen player artwork while keeping the comments sheet intact. |
| **Hide promoted items in Feed** | Filters promoted tracks and sponsored playlists out of Feed and Following. |
| **Hide reposts in Feed** | Optional runtime toggle (off by default) that filters reposted tracks and playlists out of Feed and Following so only original artist uploads appear. |
| **High-contrast accessibility waveform palette** | Applies a color-blind friendly WCAG AAA high-contrast Okabe-Ito waveform palette for maximum scrubbing legibility and restores original waveform colors cleanly when OFF. |
| **Home &amp; Up Next in Android Auto** | Populates the Android Auto Home tab from SoundCloud's phone SDUI Home and exports the real Up Next playback queue with direct item selection, falling back safely to stock car Home if unavailable. |
| **In-player X0R Quick Studio Dock** | Adds a sleek compact X0R quick-action pill inside the full-screen player for instant 1-tap access to Speed, EQ Presets, A-B Loop, Sleep Timer, Lyrics, and Play Mode without leaving the track. |
| **Keep screen awake &amp; Night dimmer** | Provides live toggles for FLAG_KEEP_SCREEN_ON (car mounts / DJ desks) and an optional ultra-low night brightness dimmer (1%–50%) for pitch-black bedroom listening. |
| **Liquid Glass tab bar &amp; mini-player** | Replaces SoundCloud's bottom navigation bar and mini-player with a floating Liquid Glass capsule featuring Android 13+ real-time AGSL backdrop blur, refraction, RGB dispersion, sliding spring lens, and live Zaxor Settings tuner. |
| **Local listening statistics** | Counts tracks played, listening duration, and top recent plays 100% locally on your device inside SoundCloud X0R Settings with zero external uploads. |
| **Local queue &amp; track metadata JSON exporter** | Exports and restores your active playback queue and track metadata locally as structured UTF-8 JSON on-device with zero telemetry or cloud upload. |
| **Long-press volume keys to skip tracks** | Long-press Volume Up for Next Track or Volume Down for Previous Track while SoundCloud is open; short taps adjust media volume normally. |
| **Lower minimum Android version** | Experimental opt-in patch that lowers minSdkVersion in AndroidManifest.xml so newer SoundCloud releases can install on older Android versions.<br><sub>Options: Minimum Android API level</sub> |
| **Material You dynamic theme** | Applies Android 12+ Material You dynamic wallpaper Monet accent colors to SoundCloud buttons, links, and waveform scrubber. |
| **Metered cellular artwork &amp; waveform guard** | Detects metered 4G/5G cellular connections and downscales cover artwork URLs and background waveform prefetching to conserve mobile data, restoring full HD on Wi-Fi or when OFF. |
| **Multi-account switcher &amp; sign-in fix** | Fixes Android's hidden-account sign-in refusal and adds a quick multi-account switcher inside SoundCloud X0R that waits cleanly for user data purge before switching. |
| **Notification pacing &amp; Play Mode control** | Paces media notification updates under Android's 5/sec drop limit when skipping rapidly and adds a live 1-tap 5-mode Repeat/Shuffle button directly on the media notification, lock screen, and SoundCloud X0R. |
| **Play along with other apps** | Optional runtime toggle (off by default) allowing SoundCloud to keep playing alongside videos, games, or navigation while still pausing automatically for phone/VoIP calls. |
| **Playback speed &amp; pitch** | Adjusts Media3 playback speed (0.5x–2.0x) with optional pitch-link (Slowed/Nightcore vs Podcast) and automatic skip for already-retimed track titles. |
| **Remove Phone State permission** | Removes unnecessary android.permission.READ_PHONE_STATE from AndroidManifest.xml (Android audio focus already pauses playback during phone calls). |
| **Resume long mixes &amp; podcasts** | Automatically saves your playback position on long DJ sets, live recordings, and podcasts (&gt;= 15 min) locally on-device and resumes right where you left off. |
| **Search Liked Tracks by Lyrics** | Extends SoundCloud's 'Your likes' search query to also match songs whose locally cached LRCLIB lyrics contain the searched phrase. |
| **Settings menu** | Adds a bilingual (Vietnamese/English) 'SoundCloud X0R' settings hub inside SoundCloud Settings with live toggles, Master Pause, Audio Studio DSP, Liquid Glass Tuner, Local Stats, Comfort Dimmer, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Shake to skip / play-pause** | Uses the accelerometer while active to skip tracks or toggle play/pause with configurable sensitivity. |
| **Skip extended silence** | Trims extended silent intro and outro gaps in Media3 audio output. |
| **Sleep timer in track menu** | Adds a bilingual circular sleep timer to the track menu with saved presets, end-of-current-track mode, +5 min quick extend, and smooth 30-second fade-out. |
| **Sleep timer smooth cosine fade-out** | Applies a raised-cosine smooth audio attenuation envelope at the tail of sleep timer countdowns so playback ends gently without abrupt cutoffs. |
| **Smart telemetry blocker** | Drops UI, screen, ad, error, and performance analytics while keeping PlaybackSessionEvent intact so Play History and Top Fans leaderboard continue to work. |
| **Smooth track crossfade** | Gently fades volume down at the end of a track and fades smoothly back in as the next track starts (configurable 2–8s, off by default in Settings). |
| **Software EQ &amp; Audio Studio** | Injects a zero-clip software Media3 AudioProcessor providing 10-band EQ (14 presets), preamp, bass shelf, Schroeder reverb, -14 LUFS loudness normalizer, stereo balance, mono downmix, stereo width, and safe ear-protection volume ceiling. |
| **Song &amp; Artist Blocklist (Auto-Skip)** | Maintains an on-device blocklist of disliked songs and artists that are automatically skipped when played, protected by a 5-skip infinite-loop guard and portable JSON backup. |
| **SoundCloud Go+ &amp; Ad/Upsell Controls** | Controls local Go+ plan and /configuration feature flags (offline_sync, no_audio_ads, hq_audio), hides Go upsell and user plan conversion screens, and disables client ad requests and ad display placements. SoundCloud servers still govern stream URLs, downloads, and audio quality. |
| **Stop idle Discover animations** | Eliminates endless 60/120fps Compose redraws in the Discover 'Tap to preview' speaker overlay and hidden card loading spinners to cut idle GPU and battery drain. |
| **Stream cache control** | Configures SoundCloud's ExoPlayer stream cache capacity (250 MB – 20 GB with &gt;= 1 GiB free-space guard), adds unwritable OEM storage fallback, auto-prunes stale chunks, and provides one-tap clear on next launch. |
| **Streaming quality &amp; Go+ info badge** | Displays a bilingual status banner on the Streaming Quality settings screen clarifying local Go+ HQ toggle state, server-side bitrate gating, and active Audio Studio DSP. |
| **Swipe left in Up Next to Play Next** | Adds a left-swipe gesture on Up Next play queue rows to immediately queue that track as Play Next while keeping stock right-swipe remove. |
| **Synced Lyrics (LRCLIB) &amp; real track metadata** | Adds a 1-tap Lyrics button directly on the full-screen player, fetches synced LRC and plain lyrics from open LRCLIB with live line highlight &amp; tap-to-seek, and feeds real track titles into Listening Stats. |
| **Track &amp; DJ mix bookmarks** | Save up to 64 labeled timestamp checkpoints inside DJ mixes, live sets, and podcasts locally on-device and jump straight back in 1 tap from the X0R Quick Studio pill. |
| **Trash Bin (Auto-skip tracks &amp; artists)** | Local track and artist blocklist that automatically skips unwanted tracks with a 5-skip loop breaker, 1-tap Skip &amp; Trash from Quick Studio, and portable JSON backup. |
| **Vietnamese language &amp; UI labels** | Adds full Vietnamese UI resources (strings, plurals, arrays, locale config) and live translation for server-driven Home/Search section headers and system playlists while preserving track and artist titles. |
| **Whole square cover in player** | Displays the complete rounded-square album cover centered on a soft blurred backdrop instead of a zoomed, side-cropped strip. |

---

## Spotify (com.spotify.music)

<img src="https://publicmetadata.co.uk/com.spotify.music" width="48" height="48" alt="">

**Supported versions:** `9.2.6.2785` `9.2.4.2659` `9.2.4.2644`

| Patch | Details |
|---|---|
| **120Hz / 90Hz high refresh rate** | Requests the highest supported display refresh rate mode (90/120/144Hz) for silky-smooth library and Home scrolling (live toggleable). |
| **A-B section loop** | Loops playback continuously between user-selected A and B timestamps for music practice or language study. |
| **Android Auto support (All car hosts)** | Opt-in: allows third-party Android Auto hosts and DHU head units to connect to Spotify's native Car App Library &amp; MediaBrowser (relaxes caller host allow-list; does not alter account entitlements). |
| **Audio Studio DSP (EQ, Bass &amp; Loudness)** | Attaches standard Android AudioEffect EQ (12 studio presets), Bass Boost, Loudness Enhancer (+0..+15 dB), and Safe Volume Ceiling cleanly to Spotify's audio session. |
| **Audio-only mode (Disable Canvas &amp; video)** | Natively disables Canvas RemoteConfig flags (preventing Canvas video downloads) and blocks video decoder usage for music videos &amp; video podcasts to save battery and mobile data (live toggleable). |
| **Auto-pause on headset disconnect** | Immediately pauses playback when wired headphones are unplugged or Bluetooth audio disconnects (API 33+ RECEIVER_NOT_EXPORTED safe). |
| **Auto-skip explicit tracks** | Automatically skips tracks marked Explicit via Spotify's player bridge (opt-in, live toggleable, respects account rules). |
| **Auto-skip music videos** | Automatically skips non-ad music video items for uninterrupted audio-only playback (opt-in, live toggleable). |
| **Biometric / PIN lock &amp; Recents shield** | Protects opening Spotify and Spotify X0R Settings with Android BiometricPrompt / custom PIN and optional FLAG_SECURE recents privacy blanking (live toggleable). |
| **Car &amp; Bluetooth auto-resume guard** | Suppresses unwanted automatic playback resume bursts immediately after Bluetooth or car audio reconnects unless you explicitly press Play. |
| **Change package name (Side-by-side install)** | Renames the Spotify package ID, custom permissions, and ContentProvider authorities (including @string/ and non-prefixed authorities) so patched Spotify installs cleanly alongside stock Spotify.<br><sub>Options: Package name, App name</sub> |
| **Custom AMOLED &amp; curated dark palettes** | Applies pure-black AMOLED (#000000) or 6 curated dark studio palettes (Catppuccin, Nord, Dracula, Tokyo Night, Midnight Ocean, AURA Olive) across resources and Compose UI (opt-in).<br><sub>Options: Dark theme palette, Custom accent hex (optional)</sub> |
| **Custom app font &amp; UI scale studio** | Hooks Spotify's native Font.Builder, Typeface.CustomFallbackBuilder, Typeface.Builder, Typeface.createFromFile/Asset &amp; Resources.getFont loaders (preserving icon fonts &amp; bold weights) plus Activity view trees for 6 built-in styles or SAF .ttf/.otf fonts and 85%–135% UI font scale (opt-in). |
| **Custom launcher app name** | Sets a custom launcher display label for Spotify without changing the package ID (default: Spotify X0R).<br><sub>Options: Custom app name</sub> |
| **Dark &amp; AMOLED Now Playing player** | Replaces dynamic cover-art gradients on the full-screen and mini player with clean AMOLED black or your selected dark palette (live toggleable in Spotify X0R). |
| **Diagnose Spotify client** | Read-only client diagnostic that logs signing-certificate SHA-256, allowlisted HTTP service status codes, Home failure classes, and ClientToken acquisition outcomes without modifying playback or logging secrets. |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play never auto-updates over patched Spotify, while restoring the real stock versionCode on in-app PackageInfo lookups. |
| **Disable Smart Shuffle default** | Prevents Smart Shuffle from activating as the default shuffle mode on playlists and Liked Songs, keeping your queue order clean. |
| **Disable haptic feedback** | Suppresses haptic vibration feedback on taps and gestures across Spotify to reduce distraction and save battery (live toggleable). |
| **Double-back to exit** | Prevents accidental exits by requiring two Back button presses within 2 seconds on the root Spotify screen (live toggleable). |
| **Ear health &amp; safe listening guard** | Monitors continuous high-volume headphone/Bluetooth/USB playback (&gt;=80%) and alerts or gently steps down volume (-15%) after your configured safe listening limit (opt-in, live toggleable). |
| **Enable Sing-Along vocal removal** | Unlocks Spotify's native Sing-Along karaoke vocal removal &amp; mask RemoteConfig flags where supported by your track and account (opt-in, restart-toggleable). |
| **Enable lyrics &amp; transcript translation** | Unlocks Spotify's native lyrics translation, read-along transcript translation, and translated lyrics request sharing flags via version-resilient RemoteConfig hooks (restart-toggleable). |
| **Fix third-party launchers widgets** | Allows Spotify home-screen widgets to bind cleanly on Nova, Lawnchair, Niagara, Smart Launcher, and other third-party launchers (live toggleable). |
| **Floating X0R quick-access button** | Adds a draggable translucent emerald X0R pill to open Spotify X0R Control Hub anytime (long-press opens Sleep Timer directly; live toggleable). |
| **Focus Pomodoro listening timer** | Adds an offline study/work Pomodoro timer (25/5, 50/10, 15/3) inside Spotify X0R that cycles focus and break blocks, pauses playback cleanly on break via Esperanto, and tracks completed sessions (live toggleable). |
| **Fullscreen Lyrics Comfort &amp; Track Swipe** | Keeps the screen awake automatically on Fullscreen Lyrics and enables Spotify's native fullscreen lyrics track switching (live toggleable). |
| **Grayscale focus listening mode** | Applies a GPU hardware B&amp;W grayscale layer across Spotify screens for calm distraction-free study and late-night listening. |
| **HD cover art viewer &amp; saver** | Previews full-resolution public album artwork from official Spotify CDN allowlist and saves directly to Pictures/Spotify X0R via zero-permission MediaStore (live toggleable). |
| **Hide '+ Create' navbar button** | Hides the bottom navigation '+ Create' button and AI Create entry point via native RemoteConfig flags and preference repository hooks for a cleaner Home/Search/Library navigation bar (opt-in, restart-toggleable). |
| **Hide Campfire chat &amp; UI nudges** | Hides Spotify's in-app Campfire chat sidebar rows, Jam education snackbars, sleep-timer nudges, and XR account-linking nudges via native RemoteConfig flags (opt-in, restart-toggleable). |
| **Hide Concerts &amp; Live Events cards** | Declutters concert carousels, event-day banners, ConcertCampaign/LiveEvent Home shelves, and concert share-card nudges via native RemoteConfig flags and HomeStructure filtering (opt-in). |
| **Hide Now Playing comments &amp; polls** | Hides comment cards and interactive episode polls in Now Playing and episode pages via native RemoteConfig flags for a distraction-free player (opt-in, restart-toggleable). |
| **Hide music video shelves on Home** | Hides Watch Feed and music-video carousel shelves on Home while keeping normal audio sections intact (live toggleable; never alters ad placements). |
| **Hide podcasts &amp; audiobooks shelves** | Filters podcast and audiobook shelves out of Home recommendations for a pure music-focused feed (live toggleable; never alters ad placements). |
| **Hide short clips, merch &amp; MiniChat AI** | Hides short-form music/audiobook clips, clip notes, artist merch shelves, and floating MiniChat AI widgets via native RemoteConfig flags and R8-immune Home section filtering while never suppressing ads (opt-in, restart-toggleable). |
| **High-contrast Now Playing accessibility mode** | Guarantees WCAG AA (4.5:1) contrast behind Now Playing controls by darkening bright album backdrops and applying a touch-passthrough adaptive bottom scrim. |
| **Home pull-to-refresh** | Enables Spotify's built-in SwipeRefreshLayout pull-to-refresh gesture on the Home feed (toggleable in Spotify X0R). |
| **Keep Repeat One across track changes** | Preserves Repeat One mode automatically when switching tracks manually. |
| **Local queue &amp; tracklist snapshot backup** | Captures active session queue and recently played track metadata locally with sanitized JSON and plain-text export (zero cloud upload). |
| **Long-press volume keys to skip tracks** | Long-press Volume Up for Next Track and Volume Down for Previous Track while Spotify is open (live toggleable). |
| **Long-track resume &amp; custom seek jump** | Automatically bookmarks and resumes long mixes, DJ sets, and live tracks (&gt;=10 min configurable) with 60-entry LRU persistence and one-tap -30s / -10s / +10s / +30s seek jump controls (live toggleable). |
| **Metered cellular artwork &amp; canvas guard** | Checks ConnectivityManager.isActiveNetworkMetered() on cellular networks to skip Canvas video playback and downsample heavy cover art decodes automatically. |
| **Minimal data saver (Block cover images)** | Optionally skips decoding downloaded cover art and banners for ultra-low-bandwidth or distraction-free listening (live toggleable). |
| **Native song speed menu (Zephyr)** | Enables Spotify's built-in android-zephyr song playback speed menu flags cleanly in bytecode (no native binary modifications). |
| **Now Playing scroll lock button** | Adds a draggable padlock button on the Now Playing screen to lock accidental vertical scrolling while keeping horizontal song swipes working (live toggleable).<br><sub>Options: Now Playing scroll view class</sub> |
| **Offline local listening statistics** | Tracks total plays, listening minutes, peak listening hour, and Top 10 songs/artists 100% locally on your device with zero network telemetry (live toggleable). |
| **Offline track &amp; lyrics notes vault** | Stores up to 100 private local song timestamps, lyric notes, and playlist curation reminders inside Spotify X0R with zero cloud upload. |
| **Orientation lock &amp; car landscape mode** | Intercepts programmatic Activity.setRequestedOrientation(int) locks and manifest portrait locks so phones, tablets, and car head units respect Auto / Portrait / Landscape / Full-Sensor mode live. |
| **Per-app HTTP &amp; SOCKS5 proxy router** | Routes in-app Java HTTP/SOCKS5 requests through your configured proxy host/port while automatically bypassing localhost and LAN subnets for Spotify Connect. |
| **Per-device Audio Studio EQ profiles** | Automatically saves and switches Audio Studio EQ preset, Bass Boost, and Loudness independently for Phone Speaker, Wired Headset, Bluetooth Audio, USB DAC, and Car/HDMI outputs using standard Android AudioDeviceCallback (API 26+, live toggleable). |
| **Pin custom shortcuts on Home** | Pins favorite playlists, albums, or artists to the top of Spotify Home shortcuts and section lists cleanly using structural bytecode bridges (never modifies ads). |
| **Play Next queue insertion** | Inserts tracks directly at the front of the active queue via Spotify's native ContextPlayer.PlayAsNextInQueue Esperanto RPC while strictly honoring server player restrictions (live toggleable). |
| **Play a random song from Library** | Adds a one-tap Random Song action in Spotify X0R Quick Tools that picks and plays a truly random song from your Liked Songs or Library playlists. |
| **Play along with other apps** | Allows Spotify to continue playing alongside videos, games, or navigation while still pausing automatically for phone and VoIP calls (opt-in, live toggleable). |
| **Queue remaining time calculator** | Reads the active queue up to spotify:delimiter over Esperanto ContextPlayer.GetState and calculates total remaining listening duration inside Spotify X0R (live toggleable). |
| **Queue swipe, Automix &amp; playlist history** | Unlocks Spotify's native Swipe-to-Play-Next in Queue, Swipe-to-Queue, Automix track order menu, Waveform minimap immediate snapping, Playlist editing history, and Sort by Recently Played (restart-toggleable). |
| **Restore Home scroll position** | Fixes the blank Home feed after pressing Back from an album and restores vertical and carousel scroll positions (live toggleable). |
| **Sanitize sharing &amp; copied links** | Strips tracking parameters (si, pi, utm_*, fbclid) from shared and copied Spotify links across ShareResult, link builder, clipboard, and Android Share Sheet while preserving timestamps (live toggleable). |
| **Screen comfort &amp; OLED night dimmer** | Adds foreground Keep Screen Awake, ultra-low OLED night brightness dimmer (1%-60%), and warm night blue-light tint overlay (live toggleable). |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Spotify X0R' control hub accessible via launcher shortcut and floating X0R pill with live ON/OFF switches, search, presets, Audio Studio EQ, Sleep Timer, Trash Bin, Stats, Diagnostics, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Shake phone to skip or pause** | Foreground-only accelerometer gesture to skip to Next Track or toggle Play/Pause with configurable sensitivity (opt-in, zero background drain). |
| **Shuffle+ (True random shuffle)** | Long-press (or optionally tap) Now Playing's shuffle button to play the current playlist, album, or Liked Songs in cryptographic Fisher-Yates order with recently-played cooldown.<br><sub>Options: Tap shuffles by default, Played-song cooldown window (hours)</sub> |
| **Shuffle+ from car &amp; external controls** | Routes shuffle toggles from Android Auto, Bluetooth head units, and external controls through Shuffle+ (opt-in, live toggleable). |
| **Skip song parts (Intro/Outro/Custom ranges)** | Mark custom [start, end] skip ranges on any song inside Spotify X0R to automatically jump over long intros, skits, or silent outros via Esperanto ContextPlayer (never touches ads or DRM; live toggleable). |
| **Sleep timer dial &amp; fade-out** | Adds a bilingual circular Sleep Timer dial (5–180 min) with quick presets, end-of-current-track mode, +5 min extend, and smooth 30s fade-out. |
| **Sleep timer gentle volume fade-out** | Uses a smooth 15-second cosine volume ramp before Sleep Timer pauses playback, then restores your original media volume cleanly. |
| **Storage &amp; cache diagnostics cleaner** | Safely measures and clears temporary image/UI caches inside Spotify X0R without ever touching login tokens or offline downloaded tracks. |
| **Trash Bin (Auto-skip songs &amp; artists)** | Maintains a local blocklist of disliked songs and artists that are automatically skipped when played, with Spicetify Desktop JSON import/export. |

---

## Subway Surfers (com.kiloo.subwaysurf)

<img src="https://publicmetadata.co.uk/com.kiloo.subwaysurf" width="48" height="48" alt="">

**Supported versions:** `3.72.10` `3.72.0` `3.71.0`

| Patch | Details |
|---|---|
| **Change package name (Side-by-side clone)** | Installs Subway Surfers X0R alongside official Subway Surfers by rewriting package name, all provider authorities (including FacebookContentProvider), and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Subway Surfers.<br><sub>Options: Custom app name</sub> |
| **Disable notifications** | Strips the POST_NOTIFICATIONS permission prompt to stop unsolicited game reminder notifications. |
| **Disable tracking &amp; telemetry** | Stops Firebase Analytics event logging, disables AppMeasurement services, and removes AD_ID / AdServices permissions. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode on capable Android displays. Toggleable live in the X0R Hub. |
| **Keep screen awake** | Opt-in toggle preventing display timeout during paused runs. |
| **OLED Night Dimmer** | Adds an adjustable warm amber eye-protection overlay (0–65%) inside the Subway Surfers X0R Hub. |
| **Parked app for Android Auto** | Lists Subway Surfers on Android Auto while parked (Android 15+). |
| **Remove non-rewarded ads** | Blocks banner and interstitial ad SDK loaders (AppLovin, AdMob, Pangle, Vungle, InMobi, IronSource, BidMachine) cleanly without spoofing rewarded-ad credits. Toggleable live in the X0R Hub. |
| **Subway Surfers X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, 120Hz &amp; OLED Dimmer) with floating X0R pill and zaxor-subwaysurfers://settings deep link. |

---

## Telegram (org.telegram.messenger)

<img src="https://publicmetadata.co.uk/org.telegram.messenger" width="48" height="48" alt="">

**Supported versions:** `13.4.6` `13.4.4` `13.3.1`

| Patch | Details |
|---|---|
| **AMOLED bars &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%) in the Telegram X0R Hub. |
| **Change package name (Side-by-side clone)** | Installs Telegram X0R alongside official Telegram or Telegram Web by rewriting package name, relative component classes, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Telegram.<br><sub>Options: Custom app name</sub> |
| **Disable analytics &amp; telemetry** | Stops channel scroll read-metrics batches, Premium promo tap telemetry, dual-camera device telemetry, and Firebase Analytics collection. Toggleable live in the X0R Hub. |
| **Disable auto-update prompts** | Blocks in-app update availability fetches so patched Telegram builds are not interrupted by update prompts. Toggleable live in the X0R Hub. |
| **Double-back to exit** | Opt-in accidental exit confirmation when pressing back on Telegram's main screen. |
| **Exact numbers** | Displays exact unrounded subscriber and post view counts instead of abbreviated K/M counters. Toggleable live in the X0R Hub. |
| **Hide Premium, gifts &amp; Stars upsells** | Suppresses promotional Premium and Stars upsell fetches without unlocking any paid tier. Toggleable live in the X0R Hub. |
| **Hide Stories requests** | Opt-in toggle stopping background Stories feed fetches for users preferring a clean chat list. Toggleable live in the X0R Hub. |
| **Hide ads** | Blocks sponsored messages in channels, ads in Telegram's video player, and sponsored accounts in global search. Toggleable live in the X0R Hub. |
| **Hide similar channel &amp; bot recommendations** | Drops similar channel and bot recommendation fetches for a distraction-free chat experience. Toggleable live in the X0R Hub. |
| **Hide sponsored proxy promotions** | Drops sponsored proxy promotion fetches via the zero-R8 MTProto request gate. Toggleable live in the X0R Hub. |
| **Keep screen awake** | Opt-in toggle keeping the display awake while reading long chats or channels. |
| **Recents privacy curtain (FLAG_SECURE)** | Opt-in toggle applying FLAG_SECURE to hide Telegram chat previews in Android Recents and screen shares. |
| **Strip link tracking (ClearURLs)** | Enables the ClearURLs parameter sanitizer stripping utm_*, fbclid, gclid, igsh, and si tracking tags. Toggleable live in the X0R Hub. |
| **Telegram X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles &amp; hook diagnostics), universal zero-R8 MTProto request gate, floating X0R pill, and zaxor-telegram://settings deep link. |

---

## Telegram (Direct Web APK) (org.telegram.messenger.web)

<img src="https://publicmetadata.co.uk/org.telegram.messenger.web" width="48" height="48" alt="">

**Supported versions:** `13.4.6` `13.4.4`

| Patch | Details |
|---|---|
| **AMOLED bars &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%) in the Telegram X0R Hub. |
| **Change package name (Side-by-side clone)** | Installs Telegram X0R alongside official Telegram or Telegram Web by rewriting package name, relative component classes, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Telegram.<br><sub>Options: Custom app name</sub> |
| **Disable analytics &amp; telemetry** | Stops channel scroll read-metrics batches, Premium promo tap telemetry, dual-camera device telemetry, and Firebase Analytics collection. Toggleable live in the X0R Hub. |
| **Disable auto-update prompts** | Blocks in-app update availability fetches so patched Telegram builds are not interrupted by update prompts. Toggleable live in the X0R Hub. |
| **Double-back to exit** | Opt-in accidental exit confirmation when pressing back on Telegram's main screen. |
| **Exact numbers** | Displays exact unrounded subscriber and post view counts instead of abbreviated K/M counters. Toggleable live in the X0R Hub. |
| **Hide Premium, gifts &amp; Stars upsells** | Suppresses promotional Premium and Stars upsell fetches without unlocking any paid tier. Toggleable live in the X0R Hub. |
| **Hide Stories requests** | Opt-in toggle stopping background Stories feed fetches for users preferring a clean chat list. Toggleable live in the X0R Hub. |
| **Hide ads** | Blocks sponsored messages in channels, ads in Telegram's video player, and sponsored accounts in global search. Toggleable live in the X0R Hub. |
| **Hide similar channel &amp; bot recommendations** | Drops similar channel and bot recommendation fetches for a distraction-free chat experience. Toggleable live in the X0R Hub. |
| **Hide sponsored proxy promotions** | Drops sponsored proxy promotion fetches via the zero-R8 MTProto request gate. Toggleable live in the X0R Hub. |
| **Keep screen awake** | Opt-in toggle keeping the display awake while reading long chats or channels. |
| **Recents privacy curtain (FLAG_SECURE)** | Opt-in toggle applying FLAG_SECURE to hide Telegram chat previews in Android Recents and screen shares. |
| **Strip link tracking (ClearURLs)** | Enables the ClearURLs parameter sanitizer stripping utm_*, fbclid, gclid, igsh, and si tracking tags. Toggleable live in the X0R Hub. |
| **Telegram X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles &amp; hook diagnostics), universal zero-R8 MTProto request gate, floating X0R pill, and zaxor-telegram://settings deep link. |

---

## Threads (com.instagram.barcelona)

<img src="https://publicmetadata.co.uk/com.instagram.barcelona" width="48" height="48" alt="">

**Supported versions:** `457.0.0.57.74`

| Patch | Details |
|---|---|
| **Allow landscape &amp; split-screen** | Enables split-screen resizing in the manifest and unlocks full landscape rotation at runtime. Starts off in Threads X0R settings &gt; Display. |
| **Allow screenshots everywhere** | Intercepts Window.setFlags/addFlags and SurfaceView.setSecure to allow screenshots on protected Threads screens. Automatically yields when App lock or Recents privacy shield is enabled. Starts off in Threads X0R settings &gt; Security. |
| **Anti-doomscroll session budget &amp; break reminder** | Tracks continuous foreground reading time locally and surfaces a mindful break reminder when your session budget is reached, resetting cleanly when paused or OFF. |
| **App lock (Biometric &amp; PIN)** | Protects Threads with Android BiometricPrompt and a local PBKDF2-SHA256 PIN (4-8 digits) with configurable background lock timeout. 100% non-root. Starts off in Threads X0R settings &gt; Security. |
| **Auto-reveal spoiler text** | Automatically reveals both hidden spoiler text and blurred spoiler photos/videos in feeds, posts, and replies without requiring a tap (leaves your own drafts untouched). Starts off in Threads X0R settings &gt; Posts. |
| **Block background-return feed refresh** | Keeps your place in your feed when you leave Threads and come back within ten minutes. Pulling down to refresh still loads new posts. Good if you hate losing the post you were reading. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Change app name** | Changes the name under the app's icon, so a copy you install beside Threads with Change package name is easy to tell apart. It isn't selected by default. Works as soon as you patch it in, with no switch.<br><sub>Options: App name</sub> |
| **Change package name** | Gives the patched Threads its own package name, so it installs beside the Threads you already have instead of over it. It's a separate app with its own sign-in. It isn't selected by default. Works as soon as you patch it in, with no switch.<br><sub>Options: Package name</sub> |
| **Change version code** | Raises the version number as high as Android allows, so Google Play won't offer Meta's updates over it. Going back to stock Threads means uninstalling, which deletes its data. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Confirm before Like &amp; Repost** | Asks for confirmation before liking or reposting a post so accidental taps while scrolling never trigger likes or reposts. Each action has its own instant toggle in Threads X0R settings &gt; Posts. |
| **Conscious usage gate &amp; daily timer** | Tracks your daily active time in Threads locally (zero background battery drain) and shows a mindful break prompt with a 15-minute snooze when your configured daily limit (15-120 min) is reached. Starts off in Threads X0R settings &gt; Display. |
| **Custom UI font scale** | Applies an independent UI font scale (80% to 135%) inside Threads without altering Android system font size. Starts off in Threads X0R settings &gt; Appearance. |
| **Custom accent color** | Lets you choose from 8 curated accent colors or Android 12+ Material You dynamic color for the Floating tab bar active highlight and Threads X0R accents. Starts off in Threads X0R settings &gt; Appearance. |
| **Custom font** | Shows Threads' text in a font file you pick, a .ttf or .otf. Icons keep their own font. Starts off. Turn it on and pick the file in Threads X0R settings &gt; Appearance, then restart Threads. |
| **Custom launcher icon** | Swaps the Threads icon on your home screen for the HushThreads logo, with a one-color version for themed icons, so a patched copy is easy to spot. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Custom share domain** | Rewrites shared Threads post domains to embed-friendly or custom hosts (vxthreads.net, fixthreads.net, threads.net, or your own host) after stripping tracking parameters. Starts off in Threads X0R settings &gt; Privacy. |
| **DM ghost mode — Hide read receipts** | Suppresses Slide DM read receipts, active-in-thread presence beacons, and Direct mark-thread-seen requests so messages remain unread to senders. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **DM ghost mode — Hide typing indicator** | Suppresses outgoing DM typing indicator mutations so contacts never see when you are typing. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **Dark theme palettes** | Extends Pure black dark mode with 6 curated dark surface palettes: AMOLED Pure Black, Catppuccin Mocha, Nord Polar Night, Tokyo Night, Midnight Ocean, and Dracula. Choose your palette in Threads X0R settings &gt; Appearance. |
| **Default home feed** | Lets you launch Threads straight to the Following, For you, or Ghost posts feed by hooking YourFeedsRepository default tab resolution. Starts off in Threads X0R settings &gt; Feed. |
| **Default video audio mode** | Controls default video audio state across HeroServicePlayer and MediaPlayer: Start unmuted (tap still mutes), Always unmuted, Always muted, or Default. Starts off in Threads X0R settings &gt; Feed. |
| **Disable HDR brightness boost** | Forces Threads windows and media surfaces to SDR by intercepting Window.setColorMode, Window/SurfaceView.setDesiredHdrHeadroom, and SurfaceControl.Transaction HDR APIs (Android 14+) so bright HDR photos and videos stop blinding your eyes. Starts off in Threads X0R settings &gt; Display. |
| **Disable analytics** | Stops Threads from sending most of its usage reports to Meta. A few may still get through. Good if you'd rather share less about how you use the app. On by default. Turn it off in HushThreads settings &gt; Privacy. |
| **Disable haptic feedback** | Silences both View.performHapticFeedback and Vibrator.vibrate pulses across Compose, Views, likes, reactions, and long-press actions in Threads. Starts off in Threads X0R settings &gt; Appearance. |
| **Disable screenshot detection** | Threads isn't told when you take a screenshot. It stops watching your photos for new screenshots. Good if you want to screenshot without Threads noticing. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **Disable swipe to Search** | Stops a sideways swipe on your feed from sliding into Search. The Search button still opens Search. Threads only has the swipe on some accounts. Good if you keep landing in Search while you scroll. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Disable video autoplay** | Videos in your feed wait for a tap instead of playing as you scroll. Good for a calmer feed and less data use. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Disable video looping** | Prevents videos in Threads from looping endlessly after playback finishes. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Double-back to exit** | Requires pressing Back twice within two seconds on the root screen (preserving normal single-press back navigation on nested screens). Starts off in Threads X0R settings &gt; Appearance. |
| **Filter comments** | Leaves out the replies to a post that match words or domains you list, such as the shop link a spam reply ends with, before Threads shows them. A second switch under it also hides any reply with a web link. The replies that stay keep their order. Starts off. Turn it on and add your list in HushThreads settings &gt; Comments. |
| **Filter feed posts** | Filters feed posts locally by custom keywords, #hashtags, @usernames, /regex/, reposts, quote posts, external links, AI-labeled content, ghost posts, or verified accounts. All switches start off in Threads X0R settings &gt; Feed. |
| **Floating tab bar** | Turns the tab bar at the bottom into a rounded, see-through bar that floats over your feed, with the tab you're on highlighted. It slides away as you scroll down and comes back when you scroll up. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Full size profile pictures** | Opens a profile picture full size when you tap it on a profile, so you can zoom in and save it, instead of Threads' small circle. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Grayscale monochrome reading mode** | Applies a hardware-accelerated monochrome / low-saturation filter (40%, 70%, or 100% e-ink grayscale) across Threads windows for calmer reading and reduced doomscrolling. Starts off in Threads X0R settings &gt; Display. |
| **Hide Meta AI prompts** | Suppresses Ask Meta AI post upsells and Meta AI feed units. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Hide ads** | Removes sponsored posts from your feed and from under the posts you open before Threads shows them, so they leave no gap. On by default. Turn it off in Threads X0R settings &gt; Feed. |
| **Hide engagement counts (Zen mode)** | Hides like, reply, repost, and share numbers under posts (Zen mode) while keeping every action button visible and tappable. Starts off in Threads X0R settings &gt; Posts. |
| **Hide feed trends &amp; promo cards** | Adds 4 independent Feed switches to hide trending topic cards &amp; ticker, communities/channels promos, surveys/upsells/welcome cards, and cross-app Reels &amp; shopping units. All start off in Threads X0R settings &gt; Feed. |
| **Hide ghost post bubbles** | Takes the ghost post bubbles off profile pictures, on profiles and in the row at the top of your feed. The pictures and the ghost posts themselves stay. Good for a calmer look. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide interest prompts** | Takes away the "Interested in this post?" card under posts, and "Is this relevant to your search?" in search. Nothing is answered for you. On by default. Turn it off in Threads X0R settings &gt; Feed. |
| **Hide navigation tabs** | Hides Search, Create (+), Activity (heart), or Messages tabs from Threads' bottom navigation bar individually while always keeping Home and Profile visible. Works with both stock and floating tab bar. Starts off in Threads X0R settings &gt; Appearance. |
| **Hide post buttons** | Takes the like, reply, repost, share and save buttons off posts and replies, each on its own switch. A hidden button's count goes with it. Good if you keep tapping one by mistake. Every button starts out showing. Pick the ones to hide in Threads X0R settings &gt; Posts. |
| **Hide suggested users** | Removes the cards that suggest accounts to follow, in your feed and on profiles, the Follow suggestions row in Search and the suggested threads under a post you open. Normal posts and reposts stay, and so do a post's replies and the rest of a profile or Search. Good if you only want posts in your feed. On by default. Its three switches are in Threads X0R settings &gt; Feed. |
| **Hide the Activity badge** | Takes the red dot or number off the Activity (heart) tab, so new replies and likes don't show a badge every time you open Threads. Messages keep theirs. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide the Create group button** | Takes the Create group button off the share sheet, so picking two people or more only offers Send separately. You can still start a group from your messages. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide the Instagram button** | Takes the Instagram button off the top of profiles, yours and other people's. The other buttons stay. Good for a tidier profile. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide verified badges** | Hides verified checkmark badges next to usernames in feeds and posts (UI-only, leaves feed filters intact). Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **High refresh rate (120Hz / 90Hz)** | Locks Threads windows to your chosen display refresh rate (Max / 120Hz / 90Hz / 60Hz) for buttery scrolling. Starts off in Threads X0R settings &gt; Display. |
| **High-contrast post timestamps &amp; replies (WCAG AA)** | Boosts post timestamps and reply counters to WCAG AA/AAA contrast ratios for crisp legibility and restores original typography cleanly when OFF. |
| **High-quality photo uploads** | Forces Threads' high_quality_media_upload preference and boosts JPEG Bitmap.compress quality to 100% when posting photos. Starts off in Threads X0R settings &gt; Posts. |
| **Keep screen awake** | Keeps the display awake while Threads is in the foreground. Starts off in Threads X0R settings &gt; Display. |
| **Local draft &amp; thread notes vault** | Stores up to 64 offline thread drafts, quotes, and reading notes locally with a 500-character post counter, instant search, and 1-tap clipboard copy. Starts off in Threads X0R settings &gt; Posts. |
| **Max image quality** | Loads photos at the largest size Threads has, instead of one picked for your screen. Photos look sharper but use more data. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Metered cellular auto-mute &amp; video preload guard** | Detects metered 4G/5G cellular connections to suppress aggressive feed video preloading and default video audio to muted while leaving Wi-Fi playback untouched. |
| **OLED night dimmer &amp; warm filter** | Adds a touch-transparent dimming (0-75%) and warm amber filter (0-65%) overlay across Threads for comfortable late-night OLED reading. Starts off in Threads X0R settings &gt; Display. |
| **Offline private post bookmark vault (JSON)** | Stores up to 150 private post bookmarks and thread excerpts strictly on-device in UTF-8 JSON with search and export, excluded from cloud and settings backups. |
| **Open links in browser** | Opens links you tap in your regular browser instead of inside Threads, and skips Threads' link tracking. Threads, Instagram and other Meta pages still open in Threads. On by default. Turn it off in Threads X0R settings &gt; Privacy. |
| **Per-app HTTP proxy** | Configures an app-scoped HTTP/HTTPS or SOCKS5 proxy (host, port, optional auth, and live TCP connection test) strictly for Threads (honored by Meta's native Tigon stack and JVM ProxySelector). Credentials are never exported or logged. Starts off in Threads X0R settings &gt; Security. |
| **Pre-upload photo EXIF &amp; GPS metadata stripper** | Losslessly strips EXIF, GPS coordinates, XMP, IPTC, and motion-photo trailers from outgoing JPEG photos before upload while preserving color ICC profiles. |
| **Pure black dark mode** | Makes Threads' dark mode truly black instead of dark gray behind your feed and posts. It looks deeper and can save battery on OLED screens. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Recents &amp; screenshot privacy shield** | Applies FLAG_SECURE and Android 13+ setRecentsScreenshotEnabled(false) across Threads windows so app switcher previews and screen captures stay blank. Starts off in Threads X0R settings &gt; Security. |
| **Remove invasive permissions** | Strips contacts, phone state, call phone, fine/coarse/media location, and Android 14+ OS screenshot/screen-recording detection permissions from the manifest at patch time. Opt-in (off by default). |
| **Remove share targets** | Takes Threads out of the share menu in other apps, so it isn't offered when you share a link, photo or video. Sharing from Threads still works. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Remove the advertising ID** | Stops Threads from reading your phone's advertising ID. It gets a string of zeros instead. Good for making your phone harder to track across apps. Works as soon as you patch it in, with no switch. |
| **Restore screens on re-signed builds** | Fixes Threads screens that fail on a patched app because they check who signed it. Also lets Threads share sign-in with an Instagram signed with this build's key, and makes the share sheet's tiles open patched Meta apps. Works as soon as you patch it in, with no switch. |
| **Sanitize sharing links** | Removes tracking tags from links you copy or share from Threads, and turns short share links into the post's own link. The link still opens the same post. On by default. Turn it off in Threads X0R settings &gt; Privacy. |
| **Save photos and videos** | Adds Save to a post's menu, below Copy link. It saves the photo or video to your gallery, every page of a carousel too, and on a text post it saves the video that post links or quotes. Good for keeping posts you like. On by default. Turn it off in Threads X0R settings &gt; Downloads. |
| **Settings menu** | Adds a HushThreads page to Threads where you turn features on or off, pause HushThreads, back up your settings and read the licenses. Open it from Threads' own settings, or long-press the Threads logo at the top of your feed. Works as soon as you patch it in. Each way in has its own switch under Pause, backup and diagnostics, and the last one that's on stays on. |
| **Show exact post times** | Posts and replies show the date and time they went up instead of 3h or 2d, in your phone's 12 or 24-hour format. Good if you want to know exactly when something was posted. Starts off. Turn it on in Threads X0R settings &gt; Posts. |
| **Spoof SIM region** | Threads sees a SIM and network from a country you pick, with one of that country's real carriers, instead of your own. Meta can still go by your connection and your account. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **Strip photo EXIF &amp; GPS on upload** | Losslessly strips GPS coordinates, camera make/model, timestamps, XMP/IPTC metadata, embedded thumbnails, and Motion Photo tails from uploaded JPEGs (ITU-T T.81 allowlist preserving JFIF, ICC color profiles, and orientation) and filters ExifInterface metadata reads. Starts off in Threads X0R settings &gt; Privacy. |
| **Threads X0R header logo** | Shows the HushThreads logo at the top of your feed instead of the Threads logo. It stays still while the feed refreshes, where Threads' logo spins. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Trust user-added certificates** | Lets Threads accept security certificates you installed yourself, such as for a work network or a debugging proxy. Meta's own checks stay, so a proxy can't read most traffic. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Video playback speed** | Plays videos in Threads at your preferred speed (0.5x to 2.0x) by hooking HeroServicePlayer setPlaybackSpeedInternal, playInternal, and HeroManager.setPlaybackSpeed. Starts off in Threads X0R settings &gt; Feed. |

---

## TikTok (com.zhiliaoapp.musically)

<img src="https://publicmetadata.co.uk/com.zhiliaoapp.musically" width="48" height="48" alt="">

**Supported versions:** `48.1.3` `47.9.3` `47.4.3`

| Patch | Details |
|---|---|
| **AMOLED bars &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%). |
| **Block feed ads &amp; sponsored cards** | Filters sponsored Aweme feed items and paid ad cards from FeedItemList.getItems(). Toggleable live in the X0R Hub. |
| **Block popups &amp; floating pendants** | Suppresses PopSuite promo dialogs and floating reward pendants. Toggleable live in the X0R Hub. |
| **Change package name (Side-by-side clone)** | Installs TikTok X0R alongside official TikTok by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of TikTok.<br><sub>Options: Custom app name</sub> |
| **Disable on-device Pitaya AI** | Prevents background Pitaya on-device ML plugin initialization to conserve battery and RAM. Toggleable live in the X0R Hub. |
| **Disable telemetry &amp; AppLog** | Blocks ByteDance AppLog tracking events, AppsFlyer init, and AD_ID/AdServices permissions. Toggleable live in the X0R Hub. |
| **Hide AI-generated content** | Opt-in filter hiding feed videos flagged with AIGC / AI-generated disclosure metadata. Toggleable live in the X0R Hub. |
| **Hide POI &amp; promo overlays** | Declutters location POI anchor chips over feed videos. Toggleable live in the X0R Hub. |
| **Hide Shop &amp; LIVE feed cards** | Filters TikTok Shop product cards and unfollowed LIVE streams out of the feed. Toggleable live in the X0R Hub. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode for smooth feed scrolling. |
| **Keep screen awake** | Opt-in toggle preventing display dimming while browsing feeds. |
| **Picture-in-Picture support** | Enables Android Picture-in-Picture manifest flags on TikTok's MainActivity. |
| **Play SDR instead of HDR** | Opt-in toggle preventing automatic HDR screen brightness spikes on OLED devices. Toggleable live in the X0R Hub. |
| **Play original audio (Disable auto-dubbing)** | Disables automatic AI TTS dubbing tracks so creators stay in their original voice. Toggleable live in the X0R Hub. |
| **Sanitize sharing links** | Strips utm_*, _t, _r, checksum, share_link_id, and sec_uid tracking parameters from shared links. Toggleable live in the X0R Hub. |
| **Show exact counts** | Displays exact unrounded like, comment, and view counts instead of abbreviated K/M counters. Toggleable live in the X0R Hub. |
| **Skip splash &amp; TopView ads** | Stops SplashAdManager, TopView, and RealTimeSplash ad preload tasks cleanly at launch. Toggleable live in the X0R Hub. |
| **Stop video looping** | Opt-in toggle disabling infinite auto-looping in TTVideoEngine. Toggleable live in the X0R Hub. |
| **TikTok X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, OLED Night Dimmer &amp; hook diagnostics) with floating X0R pill and zaxor-tiktok://settings deep link. |

---

## TikTok Lite (com.zhiliaoapp.musically.go)

<img src="https://publicmetadata.co.uk/com.zhiliaoapp.musically.go" width="48" height="48" alt="">

**Supported versions:** `48.1.2` `47.8.2`

| Patch | Details |
|---|---|
| **Clean share links** | Live-toggleable removal of tracking query parameters and promotional text from shared and copied TikTok Lite links (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **Clone package &amp; custom app name** | Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so TikTok Lite X0R installs side-by-side alongside stock TikTok Lite.<br><sub>Options: Clone package name (blank = com.zhiliaoapp.musically.go.x0r), Custom app name</sub> |
| **Disable screenshot detection** | Removes Android 14+ DETECT_SCREEN_CAPTURE permission and live-toggleably disables screen capture callbacks. |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R floating control pill and redacted CrashGuard Safe Mode diagnostics. |
| **Hide feed ads** | Live-toggleable filtering of sponsored ad entries from MiniLite and main TikTok Lite feed lists (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a live-adjustable warm OLED comfort dimmer (0–65%), Keep Screen Awake toggle, and highest display refresh rate selection. |
| **Pause first video on launch** | Adds an off-by-default switch to pause the first For You video on a fresh cold launch (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **Prefer clean playback download** | Live-toggleable preference for the cleaner playback source URL on permitted video saves (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents privacy shield preventing Android Recents thumbnails from leaking TikTok Lite playback frames. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center, Quick Profiles &amp; CrashGuard) into TikTok Lite via zaxor-tiktoklite://settings, launcher shortcut, and floating X0R pill. |
| **Show exact counts** | Live-toggleable replacement of abbreviated 1.2K/1.0M counters with exact locale-formatted numbers (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **Show video seekbar** | Live-toggleable forcing of the interactive video timeline scrubber on feed videos (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **Stop video looping** | Live-toggleable hook on TTVideoEngine / TTVideoEngineImpl preventing automatic video replay (GPL-3.0 credit: KyVexo/tiktok-lite-patches). |
| **Strip ad ID &amp; tracking permissions** | Removes Google AD_ID, Privacy Sandbox attribution, and Play Install Referrer permissions plus deactivates Firebase Analytics/Performance collection. |

---

## Tinder (com.tinder)

<img src="https://publicmetadata.co.uk/com.tinder" width="48" height="48" alt="">

**Supported versions:** `17.46.1` `17.45.0`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Requests the highest supported display refresh rate mode (90Hz/120Hz/144Hz) on every Tinder Activity window. |
| **AMOLED pure black theme** | Applies pure #000000 OLED window, status bar, and navigation bar backgrounds across Tinder when dark mode is enabled. |
| **Biometric / PIN app lock** | Locks Tinder on background resume using BiometricPrompt (BIOMETRIC_STRONG) and/or salted PBKDF2-HMAC-SHA256 PIN with exponential lockout (immune to Master Pause). |
| **Block ad &amp; attribution trackers** | Strips AD_ID, AdServices, and Install Referrer permissions from AndroidManifest.xml and short-circuits AppsFlyer &amp; Meta Audience Network initialization. |
| **Block screenshot &amp; screen-recording detection** | Prevents Tinder from registering Android 14+ ScreenCaptureCallback and Android 15+ ScreenRecordingCallback while keeping live ON/OFF toggling crash-free. |
| **Block user button on swipe deck** | Repurposes the First Impression button on the swipe deck to open Tinder's native block-user flow. Toggleable live in Tinder X0R. |
| **Change package name (Side-by-side install)** | Renames Tinder's package ID, custom permissions (e.g. MAPS_RECEIVE), and ContentProvider authorities (e.g. FileProvider) so Tinder X0R coexists cleanly alongside stock Tinder.<br><sub>Options: Package name, App name</sub> |
| **Confirm before Pass tap** | Prompts a quick confirmation before dispatching a Pass button tap on the swipe deck to prevent accidental left-swipes. |
| **Confirm before Super Like** | Displays a quick confirmation prompt when tapping the Super Like button to prevent accidental taps. |
| **Confirm before accidental Super Like / swipe-up** | Guards against accidental Super Like taps and unintended upward swipe-up gestures by requiring quick confirmation while preserving normal Play Integrity and official entitlements. |
| **Conscious daily swipe session budget guard** | Tracks active session swipe pace locally and surfaces mindful 75% and 100% cooldown reminders with optional extension so browsing stays intentional. |
| **Custom UI font scale** | Scales Tinder bio and chat typography between 85% and 130% without modifying Android system-wide font size. |
| **Custom launcher app name** | Renames Tinder's launcher display label (e.g. 'Tinder X0R').<br><sub>Options: Launcher app name</sub> |
| **Daily swipe focus guard** | Notifies you when reaching 80% and 100% of your chosen daily swipe budget with +25 snooze in Tinder X0R. |
| **Disable Likes You Gold upsell modal** | Suppresses the recurring Likes You Gold upsell bottom sheet while keeping tab navigation crash-free. |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Tinder, while restoring the real versionCode on in-app PackageInfo queries. |
| **Disable Watch-an-Ad rewarded video sheets** | Automatically dismisses Bouncer and Rewind rewarded-video ad bottom sheets. |
| **Disable consent (CMP) prompt** | Suppresses automatic TCF/CMP ad-consent popups while preserving manual Privacy Preferences access from Settings. |
| **Disable dynamic paywall sheet** | Dismisses PaywallDialogFragment popups immediately when triggered. Opt-in OFF by default; toggleable live in Tinder X0R. |
| **Disable haptic feedback** | Suppresses View haptic feedback and Vibrator pulses during Tinder swipes and UI interactions. Toggleable live in Tinder X0R. |
| **Disable paywall flow** | Short-circuits LaunchPaywallFlow screens. Opt-in OFF by default so manual upgrade clicks remain usable; toggleable live in Tinder X0R. |
| **Distance first on swipe cards** | Promotes the Tappy slide showing distance to position 0 on Main &amp; Curated swipe decks. Toggleable live in Tinder X0R. |
| **Double-back to exit** | Requires pressing Back twice within 2 seconds at the root of Tinder's MainActivity to prevent accidental exits without interfering with child screens. |
| **Fix Google Ads WebView preconnect crash** | Prevents startup IllegalStateException inside Google Mobile Ads SDK WebView Profile.preconnect. |
| **Floating X0R quick-access pill** | Shows a draggable Obsidian-Flame 'X0R' quick-access pill inside MainActivity with persisted coordinates (zero overlay permission). |
| **Ghost typing indicator** | Blocks outgoing typing and room-typing indicator frames over Tinder's Scarlet WebSocket so matches never see 'typing…'. |
| **Global crash handler &amp; redacted logs** | Installs CrashGuard UncaughtExceptionHandler capturing secret-redacted crash traces and enabling Safe Mode after repeated startup crashes. |
| **GmsCore support (Google Login &amp; Push)** | Redirects Google Play Services, Google Sign-In, Android 14+ CredentialManager, and C2DM push to MicroG-RE / ReVanced GmsCore so Continue with Google works on non-root re-signed Tinder builds (Issue #21). [Opt-in]<br><sub>Options: GmsCore vendor group ID</sub> |
| **Grayscale mindful swipe mode** | Applies a GPU hardware B&amp;W grayscale layer across Tinder screens to encourage mindful browsing and reduce late-night glare. |
| **Headphone disconnect auto-pause** | Listens for ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses profile videos/audio when headphones disconnect. |
| **Hide app in Recents (FLAG_SECURE)** | Applies per-window tracked FLAG_SECURE across Tinder activities to hide thumbnails in Recents and prevent screenshots. |
| **High-contrast profile bio scrim (WCAG AA)** | Applies a reversible WCAG AA/AAA dark translucent scrim and high-contrast typography boost behind profile bios and prompts over bright photos. |
| **Icebreaker &amp; opener studio** | Provides bilingual curated and custom conversation openers with 1-tap clipboard copy inside Tinder X0R. |
| **In-app date safety &amp; meeting checklist notes** | Provides a private offline date safety checklist and meeting preparation notes vault inside Tinder X0R with zero cloud upload. |
| **Keep screen on** | Keeps the screen awake while browsing Tinder profiles and chats using per-window tracked FLAG_KEEP_SCREEN_ON. |
| **Login compatibility helper (Phone / Email OTP)** | Adds a non-blocking Auth screen Login Guide &amp; live diagnostics modal explaining reliable Phone/Email OTP sign-in on non-root re-signed builds while strictly preserving Google OAuth and Play Integrity. |
| **Match &amp; profile notes vault** | Stores up to 100 private tagged offline reminders per match inside Tinder X0R with zero cloud upload. |
| **Outdoor swipe card brightness boost** | Boosts window screen brightness (50-100%) on active swipe screens for bright daylight viewing and restores system brightness cleanly on exit. |
| **Per-app HTTP &amp; SOCKS5 proxy router** | Routes in-app Java HTTP/HTTPS/SOCKS5 network traffic through your configured proxy endpoint while bypassing localhost cleanly without root. |
| **Pre-upload profile photo EXIF &amp; GPS stripper** | Strips EXIF camera tags, GPS coordinates, XMP/IPTC metadata, and trailing motion payloads losslessly from JPEG profile photos before upload while preserving JFIF and ICC color profiles. |
| **Profile bio &amp; prompt copy shortcut** | Adds a 1-tap Profile Bio Copy tool in Tinder X0R to extract visible profile card bio text cleanly to your clipboard without private APIs. |
| **Remove offer notification pill** | Prevents floating promo discount pills (OfferNotificationPill) from appearing on the swipe deck and match list. |
| **Remove plan banners &amp; upgrade cards** | Removes Gold/Platinum/Plus promo banners and cards across Profile, Settings, Discovery Preferences, and the Likes tab CTA. |
| **Remove sponsored chat messages** | Suppresses sponsored ad messages (/7214/mat.tinder) in the chat tab without disrupting unrelated merged observers. |
| **Remove swipe-stack ads** | Blocks Google Ads and AdRec card injectors on both Main and Curated swipe decks. Toggleable live in Tinder X0R. |
| **Remove upsell dialogs** | Dismisses Boost, Primetime Boost, Headless Purchase, Secret Admirer, and legacy MyLikes Platinum (17.45.0) upsell popups automatically. |
| **Sanitize sharing &amp; copied links** | Strips utm_*, fbclid, gclid, af_*, and referral tracking parameters from shared and copied Tinder URLs. |
| **Screen comfort &amp; OLED night dimmer** | Adds an adjustable (0-65%) warm-amber or pure dim touch-passthrough screen filter across Tinder activities and dialogs. |
| **Screen orientation lock** | Locks Tinder windows to Portrait, Sensor Portrait, or Full Sensor with reversible restoration when disabled. |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Tinder X0R' Obsidian-Flame control hub accessible via Settings &gt; Legal &gt; Tinder X0R, floating X0R pill, launcher shortcut, and zaxor-tinder://settings deep link with live ON/OFF switches, search, Quick Profiles, Swipe Stats, Diagnostics, Cache Cleaner, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Spoof signature (Fix push notifications)** | Answers Tinder's verified official signing certificate on in-app own-package PackageInfo &amp; SigningInfo reads so Firebase Cloud Messaging push notifications work on non-root builds without hidden API hacks. |
| **Storage &amp; media cache cleaner** | Measures and safely clears Tinder temporary photo, WebView, and media disk caches asynchronously without touching login or matches. |
| **Swipe session break timer** | Tracks active browsing time locally and surfaces a gentle eye-rest &amp; mindful break reminder after your chosen interval (10–120 min). |
| **Swipe session stats &amp; counter** | Tracks local offline Likes, Passes, Super Likes, Rewinds, right-swipe rate, and blocked ads/upsells inside Tinder X0R. |
| **Thermal &amp; low-battery refresh governor** | Automatically steps down 120Hz display negotiation to system default when the device reaches moderate thermal status (API 29+) or battery drops below 15% unplugged. |
| **Unlimited Rewind** | Allows rewinding the last swipe on free accounts without paywall or rewarded-video gates. Toggleable live in Tinder X0R. |
| **Version badge watermark** | Appends a subtle '· Tinder X0R' badge to the App Info version line in Tinder Settings. |

---

## Truecaller (com.truecaller)

<img src="https://publicmetadata.co.uk/com.truecaller" width="48" height="48" alt="">

**Supported versions:** `26.47.6` `26.46.7`

| Patch | Details |
|---|---|
| **AMOLED bars &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%). |
| **Change package name (Side-by-side clone)** | Installs Truecaller X0R alongside official Truecaller by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Truecaller.<br><sub>Options: Custom app name</sub> |
| **Disable ads** | Hides banner, native, interstitial, Ads V2, and app-open ads cleanly via zero-R8 bytecode hooks and feature toggles. |
| **Disable contact upload** | Blocks automatic phonebook contact discovery queries and disables call-assistant number sync. |
| **Disable nags &amp; surveys** | Disables default-dialer banners, battery optimization nags, rating cards, and surveys via feature toggles. |
| **Disable passive auto-launch** | Disables passive background auto-launch feature toggles to save battery. |
| **Disable telemetry &amp; analytics** | Stops AppStartTracker, CleverTap, AppsFlyer, and heartbeat telemetry purely in bytecode without touching Truecaller's resource table. |
| **Hide Assistant, Scam Feed &amp; Family clutter** | Opt-in toggle disabling Assistant, Scam Feed, and Family Protect tabs. |
| **Hide after-call screen for contacts** | Opt-in toggle disabling full-screen after-call overlays for saved phonebook contacts. |
| **Hide promotions &amp; subscription offers** | Hides referral cards and Premium upgrade promotions without unlocking paid tiers. |
| **Privacy defaults &amp; hide Who Viewed Me** | Disables Who Viewed Me and promotional analytics toggles cleanly. |
| **Restore classic call log** | Opt-in toggle restoring the classic call log presentation. |
| **Truecaller X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles &amp; hook diagnostics) plus Truecaller's zero-R8 FeatureToggle resolver hook. |

---

## Twitch (tv.twitch.android.app)

<img src="https://publicmetadata.co.uk/tv.twitch.android.app" width="48" height="48" alt="">

**Supported versions:** `32.3.0` `32.0.0` `31.9.0`

| Patch | Details |
|---|---|
| **AMOLED Black &amp; OLED Night Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%). |
| **Block client &amp; display ads** | Disables RNVideoAdPlayer pre-roll builders and display ad requests cleanly. Toggleable live in the X0R Hub. |
| **Block forced update prompts** | Suppresses forced in-app upgrade prompts on patched Twitch builds. Toggleable live in the X0R Hub. |
| **Change package name (Side-by-side clone)** | Installs Twitch X0R alongside official Twitch by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of Twitch.<br><sub>Options: Custom app name</sub> |
| **Disable analytics &amp; tracking** | Stops Sentry, Nielsen, comScore, and strips AD_ID / Install Referrer permissions while preserving watch-time Drops. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode for ultra-smooth chat scrolling. |
| **Keep screen awake** | Opt-in toggle keeping the display awake while watching streams or reading chat. |
| **Stream Sleep Timer** | Adds an interactive Sleep Timer (15–90 min) in the Twitch X0R Hub. |
| **Twitch X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, Sleep Timer &amp; OLED Dimmer) with floating X0R pill and zaxor-twitch://settings deep link. |

---

## VSCO (com.vsco.cam)

<img src="https://publicmetadata.co.uk/com.vsco.cam" width="48" height="48" alt="">

**Supported versions:** `501.2` `489.1`

| Patch | Details |
|---|---|
| **Clone package &amp; custom app name** | Installs VSCO X0R side-by-side alongside stock VSCO without package or provider conflicts.<br><sub>Options: Clone package name (blank = com.vsco.cam.x0r), Custom app name</sub> |
| **Disable Google Ads &amp; tracking** | Removes AD_ID, Privacy Sandbox, Play Install Referrer permissions, AdMob metadata, and deactivates Firebase Analytics/Crashlytics/Performance. |
| **Download original-quality posts** | Live-toggleable zero-R8 hooks on MediaDetailView capturing original-resolution media URLs for download (GPL-3.0 credit: Rov3r/morphe-patches). |
| **Download profile photos** | Live-toggleable zero-R8 hooks on ProfileHeaderDelegate capturing full-resolution creator profile photos (GPL-3.0 credit: Rov3r/morphe-patches). |
| **Floating X0R pill &amp; CrashGuard** | Attaches a draggable non-blocking Aurora X0R pill and CrashGuard Safe Mode diagnostics. |
| **Hide upsell banners &amp; suggestions** | Live-toggleably collapses VSCO membership upsell banners, trial prompts, and suggested-user carousels (GPL-3.0 credit: Rov3r/morphe-patches). |
| **OLED dimmer, Keep awake &amp; 120Hz+** | Adds a warm OLED comfort dimmer (0–65%), Keep Screen Awake toggle, and max display refresh rate. |
| **Privacy recents shield** | Adds an opt-in FLAG_SECURE recents privacy shield. |
| **Remove location permissions** | Strips coarse and media location permissions from VSCO. |
| **Settings menu** | Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center &amp; CrashGuard) into VSCO via zaxor-vsco://settings and floating X0R pill. |

---

## WhatsApp (com.whatsapp)

<img src="https://publicmetadata.co.uk/com.whatsapp" width="48" height="48" alt="">

**Supported versions:** `2.26.48.75` `2.26.47.82`

| Patch | Details |
|---|---|
| **Accidental-exit double-back guard** | Configurable per-screen double-back confirmation guard protecting active chats and composers from accidental exits. |
| **Auto-pause voice notes on headphone unplug** | Listens for ACTION_AUDIO_BECOMING_NOISY and automatically pauses active voice note playback when headphones disconnect. |
| **Block Falco usage telemetry** | Live-toggleable block on WAFalcoLoggerImpl analytics logging and uploads while leaving core registration intact (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **Change package name (Side-by-side clone)** | Renames WhatsApp's package, ContentProvider authorities, custom permissions, and relative components for side-by-side installation.<br><sub>Options: Clone package name</sub> |
| **Confirm before publishing Status update** | Requires an explicit confirmation window before publishing a text or media Status update. |
| **Confirm before voice or video call** | Prevents accidental voice or video dials by requiring a second confirmation tap within 4 seconds. |
| **Crash handler and Safe Mode** | Captures redacted uncaught exceptions locally and engages Safe Mode after repeated crashes. |
| **Custom app name** | Renames WhatsApp's launcher label (e.g. WhatsApp X0R).<br><sub>Options: Custom app name</sub> |
| **Double-back to exit** | Requires pressing Back twice within 2 seconds on HomeActivity to prevent accidental app exits. |
| **Enable local backup friendliness** | Sets android:allowBackup=true, fullBackupOnly=false, and relaxes client-side local backup gates for offline/degoogled backups (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **Floating X0R settings pill** | Displays a draggable in-window X0R quick-access pill on HomeActivity (zero overlay permission). |
| **Freeze last seen** | Opt-in live-toggleable freeze of online/available presence updates (GPL-3.0 credit: BOPBOP-glitch/WhatsApp-share). |
| **HD media quality** | Live-toggleable preference for high-definition outgoing photo and video processing via ProcessVideoQuality anchor (GPL-3.0 credit: BOPBOP-glitch/WhatsApp-share). |
| **Hide Channels &amp; Communities promo banners** | Hides Channels discovery cards and Communities promotional upsell banners while keeping your chats untouched. |
| **Hide Meta AI FAB and search suggestions** | Hides Meta AI floating action buttons and Ask Meta AI search bar suggestion chips across Home and Search. |
| **Hide read receipts (Blue ticks)** | Live-toggleable suppression of outgoing read receipts (blue ticks) while keeping local chat read state intact (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **Hide typing indicator** | Live-toggleable suppression of outgoing 'typing...' presence broadcasts (GPL-3.0 credit: BOPBOP-glitch/WhatsApp-share, mich111discord/MightyMichs-Patches). |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode across WhatsApp windows. |
| **High-contrast chat timestamps (WCAG AA)** | Automatically upgrades low-contrast chat timestamps to meet WCAG AA (&gt;=4.5:1) contrast in light and dark modes. |
| **Keep deleted messages (Anti-Revoke)** | Live-toggleable Anti-Revoke that keeps 'Deleted for everyone' messages visible locally by cleanly returning WhatsApp's no-update ack object (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **Keep screen awake** | Opt-in FLAG_KEEP_SCREEN_ON toggle preventing display sleep during long chat sessions. |
| **Keep screen awake during active calls** | Applies FLAG_KEEP_SCREEN_ON specifically while a WhatsApp voice or video call screen is active. |
| **Local quick-reply message templates** | Expands local /shortcut quick-reply templates (with {time}/{date} placeholders) and supports offline JSON backup/restore. |
| **MicroG compatibility** | Live-toggleable MicroG friendliness treating Google Play Services availability checks as SUCCESS (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **OLED screen comfort dimmer** | Adds an adjustable warm amber or neutral night dimmer overlay (0–65%) across WhatsApp chats. |
| **Privacy Recents shield (FLAG_SECURE)** | Opt-in FLAG_SECURE protection hiding WhatsApp screens in Android Recents and blocking screenshots. |
| **Private contact notes vault** | Enables the 100% offline Private Contact Notes Vault inside the WhatsApp X0R Aurora Hub (zero cloud sync). |
| **Pure AMOLED black surface** | Forces pure #000000 status bar, navigation bar, and window background when dark mode is active. |
| **Quick reply templates** | Enables the 100% offline Quick Reply Templates studio inside the WhatsApp X0R Aurora Hub. |
| **Remove Meta AI entry points** | Live-toggleable suppression of Meta AI FAB/pill entry points and bonsai_meta_ai show-gates without deleting existing Meta AI chats (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **Sanitize shared links** | Strips utm_*, fbclid, igshid, gclid, and referral parameters from shared URLs. |
| **Sanitize tracking params in shared URLs** | Unwraps Facebook/Instagram link redirectors and strips extended tracking parameters from shared URLs and Intent payloads. |
| **Settings menu** | Adds the Aurora X0R v3.5 'WhatsApp X0R' control hub (53 languages + RTL + Support Center + Contact Notes + Quick Replies + Quick Profiles + JSON Backup) accessible via Floating X0R Pill on HomeActivity, dynamic launcher shortcut, and zaxor-whatsapp://settings deep link.<br><sub>Options: Default settings language</sub> |
| **Strip GPS &amp; EXIF metadata on photo shares** | Removes GPS coordinates, EXIF camera tags, XMP, and comment blocks from shared JPEG photos without altering image quality. |
| **Suppress software expired dialog** | Live-toggleable suppression of client-side software-expired and force-upgrade nags (GPL-3.0 credit: mich111discord/MightyMichs-Patches). |
| **Thermal &amp; battery smooth-scroll governor** | Automatically caps refresh rate and smooth-scroll fling intensity under thermal throttling or low battery. |

---

## X (Twitter) (com.twitter.android)

<img src="https://publicmetadata.co.uk/com.twitter.android" width="48" height="48" alt="">

**Supported versions:** `12.48.1-prod.01` `12.46.1-prod.01` `12.19.1-release.0`

| Patch | Details |
|---|---|
| **AMOLED Lights Out &amp; OLED Dimmer** | Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%). |
| **Block X Lite redirect** | Prevents forced redirection away from the main app to X Lite. |
| **Change package name (Side-by-side clone)** | Installs X0R alongside official X / Twitter by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Clear tracking params** | Strips sessionToken, s=, t=, and utm_* tracking parameters from shared X / Twitter links. Toggleable live in the X0R Hub. |
| **Custom app name** | Changes the launcher display name of X / Twitter.<br><sub>Options: Custom app name</sub> |
| **Custom sharing domain (fxtwitter)** | Opt-in toggle rewriting shared x.com/twitter.com links to fxtwitter.com for rich embeds. |
| **Disable auto timeline refresh** | Preserves timeline reading position across cold starts and tab switches. |
| **Disable immersive video scroll** | Disables forced vertical swipe-to-next-video scrolling in the video player. |
| **Disable telemetry &amp; Crashlytics** | Disables Crashlytics feature switches and removes AD_ID / AdServices tracking permissions. |
| **Hide Premium &amp; Grok upsells** | Removes Premium and Grok subscription upsell banners without unlocking paid features. Toggleable live in the X0R Hub. |
| **High refresh rate (120Hz)** | Requests the highest supported display refresh rate mode for smooth timeline scrolling. |
| **Remove ads &amp; promoted posts** | Disables SSP ad client context and suppresses promoted timeline entries. Toggleable live in the X0R Hub. |
| **Remove view count** | Opt-in toggle hiding public post impression counts from the inline action bar. |
| **Use system font (Disable Chirp)** | Opt-in toggle disabling the Chirp font in favor of your Android system font. |
| **X / Twitter X0R Settings Hub** | Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles &amp; hook diagnostics) plus unified Feature Switch engine across Classic X &amp; NewX. |

---

## YouTube for Android TV (com.google.android.youtube.tv)

<img src="https://publicmetadata.co.uk/com.google.android.youtube.tv" width="48" height="48" alt="">

**Supported versions:** `8.03.302` `8.03.300` `8.02.300` `7.31.300`

| Patch | Details |
|---|---|
| **Background audio playback** | Keeps YouTube TV audio running when switching away from the app. Toggleable live in the X0R Hub. |
| **Change package name (Side-by-side clone)** | Installs YouTube TV X0R alongside official YouTube for Android TV.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the Android TV launcher label for YouTube for Android TV.<br><sub>Options: Custom app name</sub> |
| **D-pad fast seek multiplier** | Accelerates consecutive D-pad Left/Right seek presses (10s -&gt; 20s -&gt; 30s -&gt; 60s) for effortless scrubbing on TV remotes. |
| **Disable start on boot** | Removes BOOT_COMPLETED intent-filter actions so YouTube TV does not start automatically when the TV boots. |
| **Fix volume keys** | Routes remote volume up/down/mute keys to Android instead of Cobalt's web IME. Toggleable live in the X0R Hub. |
| **GmsCore support (MicroG)** | Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in on YouTube for Android TV.<br><sub>Options: GmsCore vendor group ID</sub> |
| **Hide Shorts shelf** | Filters Shorts shelves (reelShelfRenderer) out of Android TV browse feeds. |
| **High-contrast TV captions** | Injects 10-foot living-room WCAG AA high-contrast subtitle styles into Cobalt for effortless readability from the couch. |
| **Night audio dynamic compressor** | Engages a late-night dynamic loudness compressor in Cobalt Web Audio so sudden action spikes stay comfortable. |
| **OLED burn-in pixel shift** | Applies a subtle periodic 2px orbital shift across Cobalt TV HUD chrome to protect OLED TV panels from static burn-in. |
| **Performance diagnostics HUD** | Optional live diagnostic flag for monitoring Cobalt JS bridge and playback state. |
| **Picture-in-Picture mode** | Enables Android TV Picture-in-Picture (16:9) on MainActivity when pressing Home during playback. |
| **Skip video &amp; banner ads (Cobalt JS)** | Strips adPlacements, playerAds, and adSlots inside YouTube for Android TV's Cobalt web runtime. Toggleable live in the X0R Hub. |
| **Sleep timer TV fade-out** | Adds a configurable bedtime TV sleep timer with a smooth 60-second audio fade-out before pausing playback. |
| **SponsorBlock auto-skip** | Enables SponsorBlock segment auto-skipping inside the YouTube for Android TV Cobalt script bridge. |
| **Startup memory trim guard** | Protects low-RAM Android TV sticks (1–2GB) by trimming stale disk caches safely on startup. |
| **YouTube TV X0R Settings Hub &amp; Cobalt Bridge** | Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center, D-pad friendly cards) and hooks Cobalt's StartupGuardNavigationObserver for JS injection via zaxor-youtubetv://settings. |

---

## YouTube Kids (com.google.android.apps.youtube.kids)

<img src="https://publicmetadata.co.uk/com.google.android.apps.youtube.kids" width="48" height="48" alt="">

**Supported versions:** `11.47.542` `11.47.541`

| Patch | Details |
|---|---|
| **Accidental back lock** | Requires pressing Back twice within 2 seconds on MainActivity so kids do not exit playback accidentally. |
| **Bedtime gentle dimmer** | Progressively applies a warm amber eye-protection dimmer during configured bedtime hours (default 20:00–06:00). |
| **Block tracking &amp; telemetry** | Drops QoE, error, ad-measurement pings and InnerTube log_event batches while preserving Watch It Again playback history. Toggleable live in the X0R Hub. |
| **Change package name (Side-by-side clone)** | Installs YouTube Kids X0R alongside official YouTube Kids by rewriting package name, provider authorities, and custom permissions.<br><sub>Options: Clone package name</sub> |
| **Channel allow-list &amp; GMS resilience** | Prevents BaseGmsClient SecurityException crashes on non-root re-signed YouTube Kids APKs and enables the local parent channel allow-list vault. |
| **Custom app name** | Changes the launcher display name of YouTube Kids.<br><sub>Options: Custom app name</sub> |
| **GmsCore support (MicroG)** | Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in on non-root YouTube Kids.<br><sub>Options: GmsCore vendor group ID</sub> |
| **Hide Sign in tab** | Hides the bottom Sign in tab when signed out. Opt-in and toggleable live in the X0R Hub. |
| **Hide review prompt** | Suppresses the in-app rate YouTube Kids prompt card. Toggleable live in the X0R Hub. |
| **Hide video ads** | Stops pre-roll and mid-roll video ads in YouTube Kids while preserving slot expiration triggers. Toggleable live in the X0R Hub. |
| **High-contrast captions** | Applies WCAG AA high-contrast subtitle styling and enlarged legibility scaling for early readers. |
| **Local watch time summary** | Records daily on-device viewing minutes for parents with 100% offline JSON summary export (zero cloud sync). |
| **OLED Night Dimmer** | Adds an adjustable warm amber bedtime screen dimmer (0–65%) inside the YouTube Kids X0R Hub. |
| **Remove unneeded permissions** | Strips microphone, external storage, boot auto-start, package size, and GServices permissions and hides the disabled voice search button. |
| **Safe volume ceiling** | Protects children's hearing by capping media playback volume at a configurable safe ceiling (default 65%). |
| **Session break reminder** | Tracks continuous child viewing sessions and triggers a gentle eye-rest break reminder after the configured interval. |
| **Skip parent feature tour** | Automatically completes the onboarding parent feature tour slides. Toggleable live in the X0R Hub. |
| **YouTube Kids X0R Settings Hub** | Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center, live toggles, OLED Night Dimmer &amp; hook diagnostics) with floating X0R pill and zaxor-youtubekids://settings deep link. |

---

## YouTube TV (com.google.android.apps.youtube.unplugged)

<img src="https://publicmetadata.co.uk/com.google.android.apps.youtube.unplugged" width="48" height="48" alt="">

**Supported versions:** `10.49.0` `10.47.0` `10.46.0`

| Patch | Details |
|---|---|
| **Block telemetry** | Stops QoE reports, interaction logging (log_event), ad measurement pings, and analytics while preserving watch history and resume points. |
| **Change app name** | Renames YouTube TV on the home screen so it is easy to tell apart.<br><sub>Options: Custom app name</sub> |
| **Change skip interval** | Configures skip button and double-tap jump duration (5–60s) inside YouTube TV.<br><sub>Options: Skip interval (seconds)</sub> |
| **Disable live previews** | Stops live channel tiles from auto-playing previews so live sports scores are not spoiled. |
| **Fix picture-in-picture** | Keeps the Picture-in-Picture window locked to the video aspect ratio without size flickering. |
| **GmsCore support** | Signs in with Google through MicroG-RE / GmsCore instead of Google Play Services and guards CastContext on non-root builds.<br><sub>Options: GmsCore vendor group ID</sub> |
| **Hide membership upsell** | Hides the Add to membership upsell shelf on home and search screens. |
| **Hide prompts and promos** | Hides promo banners, app tours, and Watch on YouTube dialogs. |
| **Hide rating prompt** | Suppresses Google Play's in-app rate-this-app prompt sheet. |
| **High-contrast live captions** | Applies WCAG AA high-contrast closed-caption colors and enlarged scaling for live sports and news streams. |
| **Local channel favorites &amp; notes** | Stores personal favorite channel numbers and broadcast schedule notes locally with offline JSON export/import. |
| **Mask live ad breaks** | Covers and mutes DAI-inserted ads in live TV breaks while leaving in-broadcast commercials untouched. |
| **Metered cellular bitrate guard** | Detects metered cellular connections and caps live TV streaming bitrate to protect mobile data plans. |
| **Press and hold to speed up** | Hold on the player to speed up playback temporarily and release to restore normal speed. |
| **Set playback speed** | Sets a custom default playback speed (0.5x–2.5x) for YouTube TV videos. |
| **Skip ads** | Turns off server-inserted VOD/DVR Google DAI ads and client overlay/pause ads cleanly. Toggleable live in the X0R Hub. |
| **Sleep timer for live TV** | Adds a configurable sleep countdown timer (15–180 min) to stop live TV &amp; DVR playback cleanly at bedtime. |
| **Start at high quality** | Starts VOD and DVR recordings at high quality immediately instead of stepping up from low bitrate. |
| **Thermal stream governor** | Monitors Android thermal status and low battery to recommend adaptive resolution step-down on warm devices. |
| **Volume and brightness sliders** | Adds fullscreen swipe controls on the left edge for brightness and right edge for volume. |
| **Volume key fine step** | Uses finer 3% volume adjustment steps for smoother late-night listening on phones and tablets. |
| **YouTube TV Mobile X0R Settings Hub** | Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center, live toggles) accessible via zaxor-youtubeunplugged://settings. |

---

## YouTube TV (Android TV) (com.google.android.youtube.tvunplugged)

<img src="https://publicmetadata.co.uk/com.google.android.youtube.tvunplugged" width="48" height="48" alt="">

**Supported versions:** `4.01.03` `3.83.01`

| Patch | Details |
|---|---|
| **Block analytics &amp; ad pings** | Drops pagead, doubleclick, and QoE beacon pings inside the Cobalt runtime. |
| **Change package name (Side-by-side clone)** | Installs YouTube TV (Android TV) X0R alongside official YouTube TV.<br><sub>Options: Clone package name</sub> |
| **Custom app name** | Changes the launcher display name of YouTube TV (Android TV).<br><sub>Options: Custom app name</sub> |
| **D-pad channel surf debounce** | Debounces rapid Bluetooth remote channel-up/down key repeats (default 280ms) to prevent accidental double-skips. |
| **Disable start on boot** | Removes BOOT_COMPLETED filters so YouTube TV does not start automatically when the TV turns on. |
| **Fix volume keys** | Routes Android TV remote volume up/down/mute keys to Android instead of Cobalt IME. |
| **GmsCore support (MicroG)** | Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in.<br><sub>Options: GmsCore vendor group ID</sub> |
| **High-contrast EPG guide text** | Upgrades live TV Electronic Program Guide typography and focus borders to crisp WCAG AA 10-foot contrast. |
| **Low-RAM Android TV cache trim** | Keeps budget Android TV sticks and dongles responsive via symlink-safe oldest-first cache size trimming on startup. |
| **Night mode volume leveler** | Engages late-night Web Audio dynamic loudness leveling in Cobalt so loud broadcast commercials stay even with dialogue. |
| **OLED burn-in channel bug dimmer** | Applies subtle corner network-logo dimming and periodic 2px shift inside Chromium-Cobalt to protect OLED TV panels. |
| **Skip ads** | Removes YouTube-inserted on-demand and DVR recording ads on Chromium-Cobalt 4.01.03+ builds (commercials inside live broadcasts still play). Toggleable live in the X0R Hub. |
| **Sleep timer Android TV shutdown** | Adds a configurable living-room sleep timer with smooth 60-second fade-out before pausing playback. |
| **YouTube TV (Android TV) X0R Settings Hub** | Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center) and wires Chromium-Cobalt StartupGuardNavigationObserver hooks on 4.01.03+ builds (gracefully falling back on 3.83.01 classic Cobalt). |

---

## YouTube VR (com.google.android.apps.youtube.vr.oculus)

<img src="https://publicmetadata.co.uk/com.google.android.apps.youtube.vr.oculus" width="48" height="48" alt="">

**Supported versions:** `1.92.11` `1.91.10`

| Patch | Details |
|---|---|
| **App name** | Changes the app name displayed in the Meta Quest library and App Info.<br><sub>Options: App name</sub> |
| **Comfort vignette motion guard** | Applies progressive peripheral comfort vignetting during rapid 360°/180° pans to reduce VR motion sickness. |
| **Default video quality** | Starts every VR video at a preferred resolution cap (0=Auto, 1080, 1440, 2160, 4320 for 8K).<br><sub>Options: Preferred quality height (0 = Auto, 2160 = 4K, 4320 = 8K)</sub> |
| **Extension** | Injects the YouTube VR X0R extension runtime and Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center) via zaxor-youtubevr://settings. |
| **Hide ads** | Hides pre-roll, mid-roll, post-roll, PlayerBytes, and SABR cue-point video ads using zero-R8 structural hooks. Toggleable live in the X0R Hub. |
| **High-contrast VR subtitles** | Uses anti-halation warm-white stereoscopic subtitles on a dark translucent backdrop for effortless readability across 360° scenes. |
| **Install as clone** | Installs YouTube VR X0R alongside the Horizon Store YouTube VR app under a separate package name.<br><sub>Options: Clone package name</sub> |
| **Local VR bookmark notes** | Saves offline 360°/8K video timestamp bookmarks and spatial scene notes strictly on-device with JSON export/import. |
| **Patch settings** | Exposes the in-headset Aurora X0R Patch Settings &amp; SponsorBlock configuration screen. |
| **QUIC (HTTP/3)** | Adds an in-headset switch for Cronet QUIC (HTTP/3 over UDP). Disable on networks throttling UDP 443 to force TCP/TLS.<br><sub>Options: QUIC (HTTP/3)</sub> |
| **Remove viewer discretion dialog** | Auto-accepts the viewer discretion dialog on eligible videos without bypassing age restrictions. |
| **Session eye break reminder** | Tracks continuous headset viewing sessions and reminds you to rest your eyes after a configurable interval (default 30 min). |
| **Spatial audio volume ceiling** | Caps headset spatial audio output at a configurable safe hearing ceiling (default 75%) on session resume. |
| **SponsorBlock** | Enables SponsorBlock segment skipping controls in the YouTube VR X0R headset hub. |
| **Spoof app version** | Overrides the reported app version name and code sent to YouTube VR servers.<br><sub>Options: Spoofed version name</sub> |
| **Spoof package name in User-Agent** | Reports the official YouTube VR package name in Cronet User-Agent headers on side-by-side clones.<br><sub>Options: Spoofed package name</sub> |
| **Thermal frame pacing guard** | Monitors headset thermal status and smoothly steps down VR resolution and refresh pacing to avoid Quest reprojection stutter. |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Use true-black backgrounds in Zalo's dark mode, with slightly lifted popups, sheets and chat bubbles, and a dimmed call screen that can be made true black in Zaxor Settings. |
| **Auto save chat drafts** | Automatically caches unsent composer drafts locally when pausing a chat and restores them upon return (100% on-device). |
| **Auto-hide keyboard on scroll** | Opt-in toggle in Zaxor Settings to automatically dismiss the soft keyboard when scrolling through chat messages. |
| **Biometric app lock** | Opt-in fingerprint, face, and device PIN lock for Zalo app launch/resume and/or individual conversations with configurable grace timeout. Starts OFF in Zaxor Settings. |
| **Block Zalo tracking endpoints** | Opt-in toggle in Zaxor Settings to block Zalo's QoS, ad-platform, tracking log upload, and Google CCT transport telemetry endpoints while keeping chat, media, and call traffic untouched. |
| **Block background trackers** | Opt-in toggle in Zaxor Settings to disable startup/gallery passive GPS location, CPU/RAM telemetry trackers, and social data sharing. |
| **Block rating prompts** | Opt-in toggle in Zaxor Settings to suppress post-call quality rating screens and Google Play in-app review prompts. |
| **Boost call volume** | Opt-in toggle in Zaxor Settings to unlock Zalo's native in-call volume boost control during voice and video calls. |
| **Bug log** | Adds a Debugging section to Zaxor Settings with a local log, 1-tap feedback/bug reporting, and 1-tap log sharing. Errors, crashes and ANRs are always recorded and named by patch.<br><sub>Options: Feedback gateway URL</sub> |
| **Bypass Drive Contacts permission** | Allows Google Drive backup and restore account selection without requiring the Contacts permission. |
| **Bypass conversation protection** | Unblock screenshots, screen recording, forwarding, copying and saving media in protected conversations when enabled in Zaxor Settings. |
| **Call network quality HUD** | Displays a compact non-root Wi-Fi / 4G-5G link quality pill on VoIP call screens without touching native audio engines. |
| **Call recording** | Adds a record button to the Zalo call screen for 1-1 and group calls, with options to auto-record voice, video and/or group calls and to auto-send each 1-1 recording to the other person. Voice recordings are saved as m4a (AAC) or ogg (Opus) in Music/ZaloRecordings; video calls (1-1, and group calls while a camera is on) can be recorded with picture as mp4 in Movies/ZaloRecordings. A popup shows how each recording is processed, saved and sent; it can be hidden into a chip and reopened. |
| **Change Photos picker package** | Redirects Zalo's built-in Google Photos media picker and provider checks to a patched Google Photos package (e.g. Morphe Photos) and adds it to AndroidManifest &lt;queries&gt;.<br><sub>Options: Photos package name</sub> |
| **Change app name** | Changes Zalo's launcher display name (for example 'Zalo X0R') without cloning the package.<br><sub>Options: Launcher app name</sub> |
| **Chat File Keeper** | Experimental: this patch is still being tested and may not work correctly yet. Backs up chat photos, videos, voice messages and files, encrypted, to your own S3 server and shows them again in the chat after Zalo deletes them from its servers. Set up in Zaxor Settings. |
| **Chat avatar comet** | Draws a customizable animated glowing comet border around avatars in chats and the conversation list. |
| **Chat focus reader** | Opt-in compact floating pill inside ChatView to hide the composer (and optionally header) for distraction-free reading and jump quickly to the top or latest message. |
| **Chat heads instead of Android bubbles** | Use Zalo's overlay chat heads rather than native Android bubbles on Android 11 and newer. |
| **Chat media cache breakdown** | Computes a categorized storage breakdown (Images, Videos, Voice, Stickers, Other) of Zalo's app-private cache in Zaxor Settings. |
| **Chat reaction picker** | Allow the enabled chat reaction UI without a matching subscription package. |
| **Chat screen glass** | Opt-in Liquid Glass &amp; Soft Blur styling for Chat screen header/composer and Global Search bar plus pulsing Unread Glow halo on dock tabs, while preserving all native buttons. |
| **Clean Global Search** | Opt-in toggle in Zaxor Settings to remove OA ads, trending autocomplete suggestions, and auto-added Game Center / Zalo Video quick-access tiles from Global Search. |
| **Clean chat list** | Per-conversation privacy controls (hide preview, hide avatar, custom local display name, suppress unread badge/highlight) via long-press plus global toggles to hide timestamps, Draft labels, and preview emojis. |
| **Clean text quick copy** | Strips invisible zero-width tracking characters and redundant blank lines when copying chat text. |
| **Clone package** | Install an ARM64 Zalo clone alongside the original with a custom package and app name. Separate accounts are required.<br><sub>Options: Clone package name, Clone app name</sub> |
| **Compact sticker picker bar** | Caps oversized sticker and GIF suggestion tray height inside chats to keep more conversation visible. |
| **Configurable backup interval** | Lets you customize Zalo's automatic Drive backup interval (default 24h, or 1 / 3 / 6 / 12 hours) live in Zaxor Settings. |
| **Confirm before call** | Shows a native confirmation dialog before placing voice, video, or group calls from the chat header, toggleable in Zaxor Settings. |
| **Confirm before sending stickers** | Opt-in double-tap protection in Zaxor Settings to prevent accidentally sending stickers on a single tap. |
| **Confirm send guard** | Mark sensitive chats or work groups in Chat Info or Conversation long-press menu to require a 1-tap confirmation dialog before sending text messages, photos, videos, files, or voice messages (with optional 60-second temporary unlock). |
| **Confirm unfriend leave group** | Adds a two-tap safety confirmation guard before irreversible unfriend, leave-group, or chat-wipe actions. |
| **Contact notes** | Attach private offline notes (bank numbers, VIP details, reminders) to any contact or group via Chat Info and Conversation long-press menu, with a searchable Notes Vault in Zaxor Settings. |
| **Conversation glass menu** | Applies the live Liquid Glass lens to the conversation long-press context menu when Liquid Glass is enabled. |
| **Custom accent color** | Choose Zalo's accent color and light header gradient in Zaxor Settings (Android 11+). Buttons, links, tabs, checkmarks and the header follow it, with white or black text picked for contrast. Applied after restarting Zalo. |
| **Custom app font scale** | Opt-in preset selector in Zaxor Settings (89%–160%) to override Zalo's global font scale ratio independently of Android system font size. |
| **Custom app icon** | Adds 9 launcher icon presets (Original, Nature, Glitch, Pixel, AMOLED Black, Cyberpunk Neon, Gold VIP, Minimal White, Stealth Notes, and an optional Custom icon from your own images) switchable live in Zaxor Settings. The splash screen and Zalo notifications follow the selected icon.<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +2 more</sub> |
| **Custom chat text color** | Live 5-target color studio in Zaxor Settings to customize outgoing/incoming text, links, and chat bubble background colors without restarting. |
| **Custom chat wallpaper** | Full-screen Wallpaper Studio in Zaxor Settings with solid colors, procedural doodle patterns, custom gallery photos, dim scrim, and live chat preview. |
| **Custom disappearing TTL** | Opt-in picker in Zaxor Settings to override the outgoing self-destruct timer for disappearing-message chats (10s, 30s, 1m, 5m, 15m, 1h, 6h, 12h, 24h, or 7d). Leaves normal chats untouched. |
| **Custom font** | Choose a font in Zaxor Settings for Zalo's text, chat messages, info card, options, and contacts. |
| **Custom sounds** | Choose custom notification and incoming-call sounds in Zaxor Settings. |
| **Customize navigation tabs** | Hide and reorder the tabs of Zalo's main navigation bar in Zaxor Settings. The first tab opens when Zalo starts. |
| **Disable Timeline precache and reload** | Opt-in toggle in Zaxor Settings to disable Timeline background video precaching and stop Timeline from auto-reloading to the top. |
| **Disable Timeline video autoplay** | Opt-in toggle in Zaxor Settings to force Timeline video autoplay to Never, saving battery, RAM, and mobile data. |
| **Disable animated sticker autoplay** | Opt-in toggle in Zaxor Settings to stop animated stickers from auto-playing in bubbles, banners, replies, and the sticker panel, and to suppress full-screen sticker popups. |
| **Disable auto-share profile updates** | Opt-in toggle in Zaxor Settings to uncheck auto-sharing avatar, cover photo, and bio edits to Timeline by default. |
| **Disable built-in DoH** | Opt-in toggle in Zaxor Settings to skip Zalo's built-in DoH setup so Android Private DNS, AdGuard, or NextDNS takes effect. |
| **Disable chat effects** | Opt-in toggle in Zaxor Settings to disable full-screen chat keyword effects and stop GIF previews from auto-playing in the GIF panel. |
| **Disable sponsored and offline ads** | Disables Story sponsored ads, Community ads, and Adtima offline ad gates while keeping messages and calls untouched. |
| **Disable telemetry &amp; Ad ID** | Strips Google Advertising ID permissions, disables Firebase Crashlytics telemetry uploads, forces Adtima Limit Ad Tracking (LAT), and removes third-party AdMob/DFP/IMA ad networks. |
| **Drive backup via microG** | Enable Google Drive photo backup and use microG for Drive accounts and authentication. |
| **Enable E2EE everywhere** | Opt-in toggle in Zaxor Settings to unlock End-to-End Encryption entry points for group chats and stranger conversations. |
| **Enable group nicknames** | Opt-in toggle in Zaxor Settings to unlock setting and displaying custom member nicknames inside group conversations. |
| **Enable stranger notifications** | Adds an opt-in switch in Zaxor Settings to allow out-of-app notifications for Stranger Box messages. |
| **Enhance video calls** | Opt-in toggle in Zaxor Settings to unlock video call screen rotation &amp; beauty filters and suppress post-call RBT upsell banners. |
| **Exact message timestamps** | Opt-in toggle in Zaxor Settings to show exact seconds (HH:mm:ss) on chat message timestamps. |
| **Expand multi-select limit** | Opt-in toggle in Zaxor Settings to raise the client-side multi-select message limit to 200 and chat photo batch send limit to 100. |
| **Fast notifications** | Accelerates Zalo push and message notifications on Non-Root Android: holds a rate-budgeted 8s partial WakeLock on FCM wakeup, clamps chat socket reconnect backoff to 15s max while online, adds an opt-in silent Keep-Alive foreground service with instant network-change reconnect, and provides 1-tap Doze exemption &amp; Messages channel settings in Zaxor Settings. |
| **Filter promo notifications** | Filters Timeline, Stories, and Zalo Video push notifications while keeping message, call, friend-request, and birthday notifications intact. Toggleable in Zaxor Settings. |
| **Fix video call volume** | Fixes very low incoming voice volume on video calls by re-applying the speaker route after the call connects. Only enable this if your video calls are too quiet on speaker. |
| **Force high refresh rate** | Opt-in picker in Zaxor Settings to request Maximum (120-144Hz), 90Hz, or 60Hz refresh rate on every Zalo window while preserving native physical resolution. |
| **Force highest video quality** | Prefer 1080p, 8 Mbps, 60 fps when compressing outgoing videos instead of Zalo's lower defaults, toggleable in Zaxor Settings. |
| **Google Maps via microG** | Serve Zalo's embedded location-sharing Google Maps through microG with a LocationManager source so maps render and never ANR on re-signed non-root builds. |
| **Hide Birthday hub** | Opt-in toggle in Zaxor Settings to hide the Birthday hub, Contacts birthday red dots, and daily birthday reminder notifications. |
| **Hide Business Box in Messages** | Hide the Business Box row in Messages when enabled in Zaxor Settings. |
| **Hide Discovery red dots** | Opt-in toggle in Zaxor Settings to hide Discovery red notification dots and 'N' badges on bottom navigation tabs while keeping numeric unread message counts untouched. |
| **Hide Media Box in Messages** | Hide the Media Box row in Messages when enabled in Zaxor Settings. |
| **Hide OA accounts in Messages** | Hide OA accounts in Messages and/or mute their notifications. Both options are configurable in Zaxor Settings. |
| **Hide Stories bar** | Opt-in toggle in Zaxor Settings to hide the Stories bar and story rings across Timeline, Contacts, and Profiles. |
| **Hide Timeline ZVideo tab** | Opt-in toggle in Zaxor Settings to hide the Zalo Video sub-tab and its badge inside the Timeline tab. |
| **Hide Zalo Video ads** | Stop Zalo Video from loading sponsored videos, overlay, comment and outstream ads when enabled in Zaxor Settings. |
| **Hide Zalo update prompts** | Suppresses Zalo's native in-app update reminders, red warning badges, and Play Core update prompts, toggleable in Zaxor Settings. |
| **Hide ads in Messages** | Hide Z Instant Ads rows in Zalo's Messages page when enabled in Zaxor Settings. |
| **Hide call ended toast** | Suppresses the toast popup when the other party ends a call, toggleable in Zaxor Settings. |
| **Hide chat list call button** | Opt-in toggle in Zaxor Settings to hide quick call-back buttons on missed-call rows in the Messages list, preventing accidental calls. |
| **Hide chat tooltips** | Opt-in toggle in Zaxor Settings to suppress promotional tooltips in chat (trending stickers, zCloud/HD photo nags, community upgrades, remove-friend suggestions, and missed-call popups). |
| **Hide delivery receipts** | Suppress outgoing message delivery ACKs when enabled in Zaxor Settings. |
| **Hide feed ads** | Remove sponsored and advertising items from Zalo's user feed when enabled in Zaxor Settings. |
| **Hide friend suggestions in Messages** | Opt-in toggle in Zaxor Settings to hide "People you may know" friend suggestion cards from the Messages tab. |
| **Hide preview in Recents** | Opt-in toggle in Zaxor Settings to hide Zalo's thumbnail in the Android Recents switcher while keeping in-app screenshots enabled. |
| **Hide read receipts** | Keep outgoing read receipts private while retaining delivery ACKs when enabled in Zaxor Settings. Adds a Mark as read button to the chat toolbar for sending a read receipt on demand; the button can be hidden in Zaxor Settings. |
| **Hide sticker suggestions** | Opt-in toggle in Zaxor Settings to disable floating sticker auto-suggestion popups while typing in chats and feed. |
| **Hide story views** | Watch others' Zalo Stories anonymously without sending seen/view reports, toggleable in Zaxor Settings. |
| **Hide text typing** | Hide outgoing text typing and voice recording indicators in direct and group chats when enabled in Zaxor Settings. |
| **Hide video section in Timeline** | Opt-in toggle in Zaxor Settings to hide injected video and Zalo Video cards in the Timeline feed. |
| **Hide zCloud prompts** | Opt-in toggle in Zaxor Settings to hide zCloud upgrade/migration reminder sheets and Personal-tab red dots. |
| **Hide zStyle and zBusiness** | Hides the promotional zStyle conversation in Messages and zBusiness/zStyle banners in the Personal tab, toggleable in Zaxor Settings. |
| **High contrast chat timestamps** | Boosts chat timestamp and date divider legibility to WCAG AA contrast across dark and light themes. |
| **High-quality voice messages** | Opt-in toggle in Zaxor Settings to upgrade AAC voice note recording from 16 kHz / 64 kbps to studio 44.1 kHz / 128 kbps. |
| **Hold stories at end** | Opt-in toggle in Zaxor Settings that stops Stories from automatically advancing to the next story when the timer completes, while keeping manual tap and swipe navigation untouched. |
| **Inbox filter chips** | Adds a quick horizontal filter bar (All, Unread, Direct, Groups, Strangers, OA) at the top of the Messages tab, toggleable in Zaxor Settings. |
| **Inline message translator** | Adds a Translate action to the chat message long-press menu to translate messages into Vietnamese, English, Chinese, Japanese, Korean, French, German, or Thai in a clean popup. |
| **Instant delete effect** | Opt-in toggles in Zaxor Settings to skip the 'Delete for me' confirmation dialog &amp; undo snackbar and play a smooth Thanos dust particle disintegration animation when deleting messages. |
| **Keep disappearing messages** | Opt-in toggle in Zaxor Settings to stop Zalo's local TTL expiry worker and message-expiry check from deleting disappearing messages on your device. |
| **Keep expired media accessible** | Prevents Zalo from marking old chat files and media as expired when still locally or remotely readable. |
| **Keep recalled messages** | Keep received messages and locally available photos after another user recalls them, when enabled in Zaxor Settings. |
| **Keep screen on in chat** | Opt-in toggle in Zaxor Settings to keep the display awake while viewing a chat conversation. |
| **Liquid glass navigation bar** | Turn the main-screen tab bar into a floating glass pill that content scrolls behind. Can be switched off in Zaxor Settings. |
| **Local message reminders** | Schedule per-conversation local message reminders with draft text via Chat Info, Conversation menu, or Zaxor Settings; tapping the reminder notification opens the chat and auto-fills the composer. |
| **Mark as read from notifications** | Adds Mark as read to chat, reaction, message error and missed Zalo call notifications, and Mark all as read when two or more conversations have notifications. Read receipts follow the Hide read receipts setting. |
| **Media info** | Inspect real file size, pixel dimensions (MP), video duration/bitrate, JPEG EXIF/GPS status, and Original/HD quality verdict from the message long-press menu and a live badge inside the full-screen media viewer. |
| **Message bookmarks** | Adds unlimited private local message bookmarking from the message long-press menu with a searchable Bookmarks Vault in Zaxor Settings and Chat Info (no 3-pin limit, never synced to cloud). |
| **Message input lines** | Adds a setting to change how many lines the chat message input shows before scrolling. |
| **Message shield** | Opt-in anti-snooping privacy blur for the Messages list and chat conversations with a 1-tap floating toggle button. |
| **Mini Chat bounds rotation guard** | Clamps floating Zalo Mini Chat coordinates inside active display bounds after screen rotation or foldable resize, and clears saved overlay state on window detach. |
| **Minimal top bar** | Opt-in toggles in Zaxor Settings (Navigation) to independently hide the QR scanner icon and '+' add button on Zalo's main top action bar across all tabs. |
| **Mute @All notifications** | Block @All and forced notifications in muted group chats. Configurable in Zaxor Settings and per group in the group options. |
| **Native signature fix** | Allow Zalo 26.12.01 ARM64 to start after patching and re-signing. ARMv7 is not supported. |
| **Notification burst cooldown** | Silences repeated sound and vibration bursts (FLAG_ONLY_ALERT_ONCE) when the same conversation sends rapid consecutive messages within a configurable cooldown window. Incoming calls are never muted. |
| **Notification history** | Opt-in local notification log (up to 500 entries per account) with search, category filters, copy, and JSON export in Zaxor Settings. |
| **Notification privacy shield** | Opt-in privacy shield in Zaxor Settings to hide Zalo message previews on the lock screen or rebuild stealth notifications everywhere (stripping avatars, shortcuts, MessagingStyle, actions, and RemoteViews) while keeping active calls untouched. |
| **Notification rules** | Opt-in keyword and sender allow/block notification filter engine with Vietnamese diacritic-insensitive matching. Allow rules override block rules and active calls are never muted. |
| **Offline chat exporter** | Adds Export chat history (styled offline HTML or plain TXT) to Chat Info and Conversation long-press menu, reading directly from Zalo's local database with zero cloud uploads. |
| **One-tap Ghost Mode** | Master 1-tap stealth toggle in Zaxor Settings that enables all 6 privacy shields (read receipts, delivery receipts, typing, voice recording, story views, and online status) and restores your prior settings cleanly when turned off. |
| **Open links in external browser** | Applies Zalo's "Mở bằng trình duyệt web" choice (Settings &gt; Privacy &gt; Chọn cách mở link) to all links, including link-preview video cards, feed and comment links, group board/My Cloud links and scanned QR links. Zalo's own links (zalo.me) still open in Zalo. You must select "Mở bằng trình duyệt web" in that setting; with the default "Mở bằng Zalo" nothing changes. |
| **Passcode relock grace** | Adds 5, 10 and 30 minute options to Zalo's passcode lock timeout, plus a "When app closes or screen turns off" option that keeps Zalo unlocked while you switch apps and locks it when the screen turns off or Zalo is closed. |
| **Per-contact sounds** | Assign unique notification alert sounds per contact or VIP group via Chat Info, Conversation long-press menu, and Zaxor Settings. |
| **Quick jump pinned messages** | Enhances the chat pinned-message banner for faster jumping to pinned conversation messages. |
| **Quick rename in chat header** | Opt-in toggle in Zaxor Settings so long-pressing a 1:1 conversation's title header opens Zalo's native nickname sheet directly. |
| **Reaction controls** | Opt-in toggles in Zaxor Settings to either hide the chat reaction bar &amp; suppress accidental heart gestures, or add a custom arbitrary Unicode emoji reaction picker button. |
| **Read-only chats** | Long-press a conversation in the Messages list to lock it read-only, preventing accidental messages, reactions, or calls. |
| **Remove media backup age limit** | Overrides BACKUP_MEDIA_LIMIT_TIME_DAY readers to 0 so Zalo backs up older media without an age cutoff. |
| **Restore Dev Tools menu** | Opt-in toggle in Zaxor Settings (Debugging) that unhides and wires functional Dev Tools inside Settings &gt; About Zalo. |
| **Restore Google Drive backup** | Unhides Zalo's hidden and maintenance-only Google Drive backup sections in Backup &amp; Restore settings (enabled by default; toggleable in Zaxor Settings). |
| **Restore profile music** | Opt-in toggle in Zaxor Settings to re-enable MP3 profile background music flags and prevent forcing migration to paid zStyle RBT. |
| **Rich text formatting** | Adds a formatting toolbar (Aa) to the message composer and sends bold, italic, underline, strikethrough, size, color, lists and indent as rich text that the Zalo app and Zalo Web display. Copying a formatted message or composer text and pasting it into the composer keeps the formatting. Toggle in Zaxor Settings. |
| **Save media** | Adds Save to Gallery for profile avatar, profile cover, Story, Zalo Video, feed videos, and post videos and photos. |
| **Save sticker/GIF** | Adds a Save Sticker / GIF action to the message long-press menu to export chat stickers and GIFs directly to Pictures/ZaloStickers. |
| **Search recent contacts grid** | Shows up to 10 recent searched contacts in a 5x2 grid inside Global Search V3, toggleable in Zaxor Settings. |
| **Selectable partial text copy** | Opt-in toggle in Zaxor Settings to open a selectable text dialog when tapping Copy on a chat message, letting you highlight and copy any exact substring plus a 1-tap Copy all button. |
| **Send photos in original quality** | Unlocks Zalo's native original-photo quality option and selects it by default while preserving its normal quality picker, toggleable in Zaxor Settings. |
| **Share hidden sticker packs** | Opt-in toggle in Zaxor Settings to bypass the hidden-pack share restriction in both the sticker panel and chat sticker bubbles. |
| **Smart auto-reply** | Opt-in Away / Driving auto-reply that responds to incoming direct message notifications via Android's official RemoteInput Quick Reply action with per-chat cooldown and loop protection. |
| **Strip photo EXIF** | Losslessly strips GPS coordinates, camera model, and timestamps from outgoing photos before upload while keeping orientation and pixel quality intact, toggleable in Zaxor Settings. |
| **Unlimited quick messages** | Remove the client-side limit on the number of quick messages, ignoring the server-provided cap. |
| **Unlock My Cloud hide and pinning** | Opt-in toggle in Zaxor Settings to allow hiding My Cloud behind a PIN and unlock pinning OA and stranger conversations (up to 10). |
| **Unlock chat labels** | Opt-in toggle in Zaxor Settings to unlock Comm4Work conversation labels, tag manager, and label filter controls. |
| **View online status privately** | Hide your activity and show confirmed current-online status in the individual chat header when available. |
| **Voice note tools** | Adds Save voice note (.m4a/.aac) to the message long-press menu and configurable playback speed (1.0x / 1.25x / 1.5x / 2.0x) for chat voice messages in Zaxor Settings. |
| **Voice playback speed memory** | Remembers your preferred voice message playback speed (1.25x / 1.5x / 2.0x) across sessions instead of resetting to 1.0x. |
| **Wall comment Google Photos picker** | Adds a high-contrast, theme-adaptive Google Photos / Android System Photo Picker button next to the default gallery icon when commenting on Wall &amp; Personal Profile posts and when creating new Wall posts (Issue #20). |

---
