# Patches

> Generated from `patches-list.json` — **v1.14.3** (`main`) · **108 patches** across **12 apps** · back to [README](README.md)

---

<a id="1111-comcloudflareonedotonedotonedotone"></a>

## <img src=".github/assets/apps/com.cloudflare.onedotonedotonedotone.png" alt="" height="24"> 1.1.1.1 (com.cloudflare.onedotonedotonedotone)

**Supported versions:** `6.38.12`

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Disables Cloudflare analytics and Firebase event logging. |
| **Disable SSL pinning** | Bypasses OkHttp certificate pinning for TLS inspection. |
| **Spoof WARP+ unlimited UI** | Shows every account as WARP+ unlimited. |

---

<a id="ezviz-comezviz"></a>

## <img src=".github/assets/apps/com.ezviz.png" alt="" height="24"> EZVIZ (com.ezviz)

**Supported versions:** `7.6.11.1125`

| Patch | Details |
|---|---|
| **Bypass signature check** | Skips the signature check that closes the repacked app on startup. |
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user-installed certificates for TLS inspection. |
| **Remove ads** | Removes banner, splash and app-open ads. |

---

<a id="http-sniffer-comanetcapturemock"></a>

## <img src=".github/assets/apps/com.anetcapture.mock.png" alt="" height="24"> HTTP Sniffer (com.anetcapture.mock)

**Supported versions:** `3.0.6-ad_mob`

| Patch | Details |
|---|---|
| **Unlock VIP** | Unlocks permanent VIP, removes ads and upgrade prompts, and bypasses PairIP. |

---

<a id="locket-widget-comlocketlocket"></a>

## <img src=".github/assets/apps/com.locket.Locket.png" alt="" height="24"> Locket Widget (com.locket.Locket)

**Supported versions:** `2.2.0` (Requires Android 8.1+.)

| Patch | Details |
|---|---|
| **Bypass Play Integrity** | Skips the doomed Play Integrity exchange on modified builds by answering App Check token requests with the placeholder token, and resolves friendship status through fetchUserV2 when no App Check token is available. Server-enforced endpoints such as sending friend requests still require a valid verdict. |
| **Bypass Play Integrity for username search** | When App Check is unavailable, resolves username search through Locket's public profile page and fetchUserV2 instead of the gated search callable. Search results still appear on modified builds; adding the friend still uses the normal App Check protected endpoint. |
| **Bypass SSL pinning** | Trusts user certificates and disables pinning and hostname checks for TLS inspection. |
| **Camera brightness boost** | Raises screen brightness to full while Locket is open (selfie fill-light / QR helper). A Locket Extra switch controls it. |
| **Camera grid overlay** | Draws a rule-of-thirds composition grid over the camera viewfinder. A Locket Extra switch controls it. |
| **Camera zoom picker** | Shows Locket's camera zoom button on every device. Tapping it cycles through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera reports), wrapping back to the first ratio after the highest; pinch-to-zoom still works continuously. |
| **Cap camera photo resolution** | Caps Locket's default camera photo output at 1440x1920 instead of the sensor's full resolution. An explicit camera-config resolution still wins. |
| **Clamp camera zoom to hardware range** | Clamps every camera zoom request to the active lens's reported minimum and maximum so an out-of-range level cannot freeze the preview. |
| **Custom font** | Replaces Locket's text with a system font chosen in Locket Extra. Applies after restart. |
| **Default quick reaction** | Chooses which emoji appears first in the quick-reaction row. Applies after restart. |
| **Default to back camera** | Starts the camera with the rear lens when Locket opens. A Locket Extra switch can start with the front camera instead. |
| **Disable all telemetry** | Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, Amplitude and Locket telemetry. A Locket Extra switch can turn the SDKs back on. |
| **Disable haptic feedback** | Turns off vibration feedback on taps and gestures in Locket. A Locket Extra switch controls it. |
| **Disable History ads** | Forces Locket's History feed ads off. A Locket Extra switch can allow them again. |
| **Enable unsend message** | Shows Undo Send for your own chat messages within Locket's 24-hour window. A Locket Extra switch can turn it off. Experimental: the server must accept the unsend. |
| **Extra caption presets** | Adds decorative caption cards with emoji, gradient colours and text colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker. |
| **Faster camera shutter** | Adds a Locket Extra switch between fast preview-frame capture and a full photo. The switch overrides Remote Config camera flags; fast capture may miss focus/exposure and loses HDR or low-light quality. |
| **Faster photo fallback** | Uses speed-first capture and a Locket Extra JPEG-quality setting when Locket's camera config omits the photo tuning, so its validation fallback does not run the slower balanced pipeline. |
| **Fix reactions in History** | Adds the from_memory flag to reactions sent from History so they register for the recipient. |
| **Force-silent shutter** | Silences the camera shutter sound, including regions where Android forces the click (for example Japan and Korea). |
| **Ghost mode for chat** | Stops Locket from telling the other person that you read their chat messages. Your own unread state still updates. Applies after restart. |
| **Ghost mode for Lockets** | Stops Locket from reporting that you viewed a friend's Locket. The sender will not see a new view. Applies after restart. |
| **Gold colour** | Changes the Gold theme accent to another colour from Locket's own palette.<br><sub>Options: Gold colour</sub> |
| **Hide Locket in recents** | Adds a Privacy switch to hide Locket from the recents/overview screen. |
| **Hide UI clutter & prompts** | Hides Gold upsell prompts and History friend-suggestion cards. |
| **High refresh rate (120Hz)** | Uses the highest display refresh rate while Locket is open. A Locket Extra switch controls it. |
| **Keep deleted Lockets** | Keeps Moments that are already cached in History after they are deleted. Deleted media that was not cached may not load. |
| **Keep Gold badge toggle state local** | Stores the Gold badge toggle locally so it works without a subscription. |
| **Keep holiday captions** | Keeps holiday and other dated Remote Config captions available outside their date window. Applies after restart. |
| **Keep screen awake** | Keeps the screen on while Locket is open. A Locket Extra switch can turn it off. |
| **Keep unsent messages** | Keeps the cached text of a chat message after the sender unsends it. The sender still sees the message removed. |
| **Longer video recording** | Allows the configured video lengths (30 seconds standard, 60 seconds with Gold) on Locket 2.2.0 instead of capping recordings at 10 seconds. |
| **Microphone toggle** | Adds a mic button to the top-right of Locket's camera preview in video mode. Tap it to record the next video with or without sound. |
| **Mirror front camera** | Mirrors the front camera preview and photo. Turn off to keep the unmirrored camera. Applies after restart. |
| **Music caption** | Brings back the Now Playing caption card on Android. Applies after restart. |
| **QR code scanner** | Enables Locket's built-in QR scanner and profile QR share sheet. Scan a Locket invite QR from the camera to add that friend. Applies after restart. |
| **Record video** | Shows Locket's video camera mode and records up to 60-second clips with audio without Locket Gold. A Locket Extra switch can turn it off and a slider sets the video bitrate. |
| **Remove share watermarks** | Strips Locket overlays when sharing images. A Locket Extra switch can turn it off. |
| **Screenshot privacy** | Lets you screenshot and screen-record Locket. Clears FLAG_SECURE and disables Sentry screenshot capture. Live switch. |
| **Show email login** | Keeps the email sign-in and sign-up options visible even when Locket's Remote Config selects a phone-only login screen. Applies after restart. |
| **Show usernames in friend lists** | Shows a person's username under their name in search results and friend suggestions, so the right account is easier to pick. |
| **Skip redundant video crop** | Copies a video that already matches the crop size instead of re-encoding it, and caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit.<br><sub>Options: Video size</sub> |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Streak & nudge silencer** | Silences daily streak reminder nudges. Off by default in Locket Extra. |
| **Unlimited captions** | Raises the Moment caption character limit from 200 to 1000 and the multi-line limit from 4 to 100 lines. |
| **Unlock Groups, Rollcall & Birthday** | Enables Groups chat and creation, Rollcall and Birthday frames that are otherwise gated off. |
| **Unlock Locket Gold** | Treats the account as a Locket Gold subscriber and removes the paywall. |
| **Unmute video playback** | Plays Locket videos with sound instead of muting them. |
| **Unsend any message** | Shows Undo Send for your own chat messages even after Locket's 24-hour window. This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. Experimental: the server may still refuse older messages. |
| **Upload size debug** | Shows the size of the file being uploaded as a toast and in logcat. Useful for checking photo/video compression before sending. |
| **Upload videos from camera roll** | Lets Locket's gallery button pick videos and sends them through the recorded-video crop, preview and upload pipeline. |
| **Widget refresh interval** | Changes how often the home-screen widget polls for new Lockets.<br><sub>Options: Refresh interval (minutes)</sub> |

---

<a id="netmonster-czmroczisnetmonster"></a>

## <img src=".github/assets/apps/cz.mroczis.netmonster.png" alt="" height="24"> NetMonster (cz.mroczis.netmonster)

**Supported versions:** `5.4.0`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks all premium features.<br><sub>Options: Google Maps API key</sub> |

---

<a id="proxyman-comproxymanproxymanandroid"></a>

## <img src=".github/assets/apps/com.proxyman.proxymanandroid.png" alt="" height="24"> Proxyman (com.proxyman.proxymanandroid)

**Supported versions:** `1.33.0`

| Patch | Details |
|---|---|
| **Unlock Pro** | Unlocks all Pro features and bypasses the PairIP license check. |

---

<a id="terabox-comduboxdrive"></a>

## <img src=".github/assets/apps/com.dubox.drive.png" alt="" height="24"> TeraBox (com.dubox.drive)

**Supported versions:** `4.30.0`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user certificates for TLS inspection. |

---

<a id="universal-copy-comcamelcorpuniversalcopy"></a>

## <img src=".github/assets/apps/com.camel.corp.universalcopy.png" alt="" height="24"> Universal Copy (com.camel.corp.universalcopy)

**Supported versions:** `7.2.3`

| Patch | Details |
|---|---|
| **Unlock Plus** | Unlocks Plus, removes ads and the Internet permission, and bypasses PairIP. |

---

<a id="vtvgo-vnvtvvtvgo"></a>

## <img src=".github/assets/apps/vn.vtv.vtvgo.png" alt="" height="24"> VTVGo (vn.vtv.vtvgo)

**Supported versions:** `12.12.01`

| Patch | Details |
|---|---|
| **Block product ad banners** | Points the product-ad API at a missing endpoint. Ads in content responses are not affected. |
| **Disable analytics / telemetry** | Disables Firebase, Sentry and Facebook analytics and telemetry. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove calendar permissions** | Removes calendar permissions. Programme reminders will no longer work. |
| **Remove video ads** | Removes pre-roll, mid-roll and welcome video ads. |
| **Trust user certificates** | Trusts user-installed certificates for native traffic; Flutter keeps its own trust store. |
| **Unlock 1080p quality** | Unlocks the app's FullHD (1080p) quality option without the premium package. |

---

<a id="w3schools-comw3schoolsappprod"></a>

## <img src=".github/assets/apps/com.w3schools.app.prod.png" alt="" height="24"> W3Schools (com.w3schools.app.prod)

**Supported versions:** `1.0.11`

| Patch | Details |
|---|---|
| **Allow screen rotation** | Removes the portrait orientation lock on MainActivity in AndroidManifest.xml so W3Schools can rotate to landscape and display its responsive side navigation. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Rotation mode</sub> |
| **AMOLED dark theme** | Replaces dark-mode charcoal surfaces with true #000000 AMOLED black or curated dark palettes (Midnight Navy, Nord, Catppuccin Mocha, Gruvbox Dark) and live-syncs the native status bar color with zero reload.<br><sub>Options: Default dark palette</sub> |
| **Bypass forced updates** | Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -> W3Schools patches. |
| **Clean top bar** | Hides selected stat pills (XP, Streak, and/or Energy) from the top bar and tablet sidebar while keeping remaining pills clickable. Initial defaults can be toggled live in Settings -> W3Schools patches.<br><sub>Options: Hide XP, Hide Streak, Hide Energy</sub> |
| **Code syntax theme** | Overrides lesson, quiz, exam, and duel code-block highlight.js token colors with 5 developer syntax palettes (Dracula, Tokyo Night, One Dark, Monokai, GitHub Dark) and a live 12px-16px code font-size selector in Settings -> W3Schools patches.<br><sub>Options: Default syntax palette, Default code font size</sub> |
| **Copy code button** | Adds a one-tap Copy button to lesson and quiz code blocks so snippets copy cleanly on mobile. Can be toggled on/off in Settings -> W3Schools patches. |
| **Custom font** | Overrides W3Schools' --font-pixel and --font-mono CSS variables so headings, buttons, and code blocks can use Clean Sans, JetBrains Mono, System Monospace, or stock OverPixel. Can be switched live in Settings -> W3Schools patches.<br><sub>Options: UI & heading font, Code & body font</sub> |
| **Custom text size** | Enables Android's native Capacitor TextZoom plugin (85%, 100%, 115%, 130%, or System font size) with live switching in Settings -> W3Schools patches. Note: fixed-height pixel buttons may clip at 130%.<br><sub>Options: Text scale</sub> |
| **Customize navigation bar** | Hides selected competitive and promotional navigation items (Code Clash, Weekly Quests, Leaderboard / League, and Certificates) across the bottom tab bar and tablet side navigation. Initial choices can be toggled live in Settings -> W3Schools patches.<br><sub>Options: Hide Code Clash & Quests, Hide Leaderboard / League, Hide Certificates (tablet/landscape)</sub> |
| **Default start tab** | Redirects authenticated cold app launches to a chosen start tab (Home, Code Duel, Daily Quests, League, Profile, or Advent) instead of always landing on Home. Unauthenticated welcome/login flow is untouched. Can be changed in Settings -> W3Schools patches.<br><sub>Options: Start tab</sub> |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched W3Schools, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Disable push notification prompts** | Prevents startup push notification permission prompts, device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. Can be toggled on/off in Settings -> W3Schools patches. |
| **Disable tracking and analytics** | Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer harvesting, RevenueCat diagnostic telemetry, and WebView Google Tag Manager while preserving login and billing. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Disable Meta AppEvents & AdServices, Disable RevenueCat diagnostics & events, Disable Google Tag Manager</sub> |
| **Enable developer tools** | Unlocks the hidden Billing Debug and Developer Console screens in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -> W3Schools patches.<br><sub>Options: Phaser map debug overlay</sub> |
| **Enable pinch-to-zoom** | Enables native WebView zoom support in Capacitor and unlocks the HTML viewport meta tag so lessons, code blocks, and quizzes support two-finger pinch-to-zoom. Can be toggled and scaled live in Settings -> W3Schools patches.<br><sub>Options: Max zoom scale</sub> |
| **Fast startup** | Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -> W3Schools patches. |
| **Hide upgrade prompts** | Hides the Explore plans upsell card on Streak, Go unlimited in Code Duel, Unlock quests in Daily Quests, and the Billing row in Settings. Can be toggled on/off in Settings -> W3Schools patches. |
| **High refresh rate** | Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Refresh rate mode</sub> |
| **Instant dialogue** | Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Can be toggled on/off in Settings -> W3Schools patches. |
| **Keep screen awake** | Adds WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON in BridgeActivity.onResume so the screen stays awake while reading lessons and code examples. Applied at APK build time (not runtime-toggleable). |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID</sub> |
| **Mute Code Duel music** | Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Can be toggled on/off in Settings -> W3Schools patches. |
| **Quiz study helper** | Adds Fill answer and Learn why controls before submitting and unlocks Show answer across all quiz question types when you get stuck. Can be toggled on/off in Settings -> W3Schools patches. |
| **Reduce motion** | Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Can be toggled live in Settings -> W3Schools patches.<br><sub>Options: Instant Lynx map snap</sub> |
| **Remember lesson position** | Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -> W3Schools patches. |
| **Skip completion screens** | Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Can be toggled on/off in Settings -> W3Schools patches. |
| **Skip onboarding tours** | Suppresses spotlight tours on Home and Advent, map chest intro popups, the Code Duel battle intro modal, and the post-lesson League join interstitial. Can be toggled on/off in Settings -> W3Schools patches.<br><sub>Options: Skip League join screen</sub> |
| **Unlimited energy** | Bypasses client-side energy consumption, reports full charges, and shows the unlimited energy UI. Can be toggled on/off in Settings -> W3Schools patches. |
| **Unlock curriculum map** | Unlocks sequential lessons, checkpoints, and milestones on the curriculum map and removes overview unlock upsell banners. Can be toggled on/off in Settings -> W3Schools patches. |
| **Unlock Lynx Advent calendar** | Unlocks the 24-door Lynx Advent Calendar tab year-round, unfreezes missed past doors, unlocks future doors so all 24 activities are playable, and enables w3s-advent-dev-date outside dev builds. Can be toggled on/off in Settings -> W3Schools patches. |
| **W3Schools patches menu** | Adds a "W3Schools patches" menu in Profile -> Settings, matching the app UI, to turn installed runtime patches and sub-options on/off grouped by category, plus Export/Import backup and Debug info.<br><sub>Options: Start with patches enabled, Menu title</sub> |

---

<a id="wedj-compioneerdjwedj"></a>

## <img src=".github/assets/apps/com.pioneerdj.WeDJ.png" alt="" height="24"> WeDJ (com.pioneerdj.WeDJ)

**Supported versions:** `1.1.4.5` (Requires Android 13+.)

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Stops WeDJ's Mobylog tracker from uploading usage events. |
| **Unlock unlimited playback** | Unlocks Unlimited Playback and removes the free-version track limit. |

---

<a id="wifi-master-comhalowifikeywifilocating"></a>

## <img src=".github/assets/apps/com.halo.wifikey.wifilocating.png" alt="" height="24"> WiFi Master (com.halo.wifikey.wifilocating)

**Supported versions:** `5.6.7`

| Patch | Details |
|---|---|
| **Bypass signature check** | Skips the signature check that closes the repacked app on startup. |
| **Bypass SSL pinning** | Bypasses OkHttp certificate pinning, trusts user-installed certificates and auto-proceeds on WebView SSL errors for TLS inspection. |
| **Disable analytics / telemetry** | Disables the app's analytics agent and Firebase data collection. |
| **Remove ads** | Removes splash, interstitial, banner and native ads, including ads triggered from WebView pages. |
| **Spoof purchase success** | Reports a successful purchase to the WebView pay page without going through Google Play billing. The entitlement is verified by the app's server, so VIP access may not persist between launches. |
