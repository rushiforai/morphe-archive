# Patches

> Generated from `patches-list.json` — **v1.16.7** (`main`) · **436 patches** across **28 apps** · back to [README](../README.md)

---

<a id="1111-comcloudflareonedotonedotonedotone"></a>

## <img src="../.github/assets/apps/com.cloudflare.onedotonedotonedotone.png" alt="" width="24" height="24"> 1.1.1.1 (com.cloudflare.onedotonedotonedotone)

**Supported versions:** `6.38.12`

| Patch | Details |
|---|---|
| **Bypass manage-devices gate** | Forces all RolePermissions flags true so parent-device management actions stay enabled. |
| **Bypass SNI censorship** | Rewrites the MASQUE TLS SNI hostnames in libwarp_mobile.so to a frontable Cloudflare hostname so WARP can pass SNI filtering, and adds a Custom SNI row in WARP Settings > Advanced to override the hostname at runtime. Pinned gateway certificate checks stay intact.<br><sub>Options: MASQUE SNI hostname</sub> |
| **Custom DNS resolver host** | Routes DoH and DoT queries to custom resolver hostnames instead of the Cloudflare resolver address provider.<br><sub>Options: DoH resolver hostname, DoT resolver hostname</sub> |
| **Disable analytics / telemetry** | Disables Cloudflare analytics and Firebase event logging. |
| **Disable crash reporting** | Skips the Crashlytics block in the uncaught exception wrapper and no-ops the Zendesk support entry points. |
| **Disable SSL pinning** | Bypasses OkHttp certificate pinning for TLS inspection. |
| **Disable update nag** | Neutralizes AppUpdateManager entry points that register Play update listeners and show update prompts. |
| **Endpoint overrides** | Overrides the WARP, DoH and API endpoints via AppConfiguration and rewrites the hardcoded API base URLs.<br><sub>Options: WARP endpoint override, DoH endpoint override, API base URL</sub> |
| **Force Families block type** | Sets the initial 1.1.1.1 Families block type (none/malware/malware+adult) when no preference is stored, while leaving the DNS settings option switchable.<br><sub>Options: Families block type</sub> |
| **Hide upsell and referral UI** | Hides WARP+ subscribe, invite and refer-friend buttons in the WARP drawer fragments while keeping the DNS mode switch intact. |
| **Managed device posture bypass** | Bypasses the terms/managed-device tunnel enable policy gate and reports always_on/switch_locked false for device state requests. |
| **Post-quantum toggle** | Forces the AppConfiguration postQuantum field to the selected PostQuantumSupport value.<br><sub>Options: Post-quantum support</sub> |
| **Quiet VPN notification** | Lowers the VpnService notification channel importance from high (2) to low (1) so the persistent notification stays quiet. |
| **Spoof WARP+ unlimited UI** | Shows every account as WARP+ unlimited. |
| **Tunnel protocol picker** | Exposes the tunnel protocol picker to every account and forces the selected protocol (WireGuard/MASQUE) in AppConfiguration.<br><sub>Options: Tunnel protocol</sub> |
| **Turn-off action** | Adds a Turn-off action row in 1.1.1.1 Settings > Advanced to choose what happens when the VPN is switched off. Choosing Pause for 15 minutes, Pause for 1 hour, Switch to DNS only mode or Until I turn it back on skips the pause dialog and applies that action directly; Ask every time keeps the stock dialog. |
| **Unlock managed connection modes** | Clears the managed/administrator lock fields on AppConfiguration so modes and settings stay editable. |

---

<a id="azota-student-aztazt"></a>

## <img src="../.github/assets/apps/azt.azt.png" alt="" width="24" height="24"> Azota Student (azt.azt)

**Supported versions:** `9.7.3` (Requires Android 8.1+.), `9.7.2` (Requires Android 8.1+.)

| Patch | Details |
|---|---|
| **Allow screenshots** | Allows taking screenshots and recording the screen in Azota Student by disabling FLAG_SECURE and screen-capture detection callbacks. |
| **Fix Firebase API key** | Restores Google Sign-In on Azota Student 9.7.3, whose published APK ships the redacted placeholder "***REMOVED***" instead of the Firebase API key: replaces that placeholder with the real project key when Firebase Auth builds its ?key= request URL.<br><sub>Options: Firebase API key</sub> |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Patches settings** | Adds an in-app Patches Settings screen inside Azota Student's settings to toggle runtime patches, clear exam logs, switch UI language, and view build-time patch status and credits. |
| **Remove app-leave watcher** | Prevents Azota Student from detecting when you leave the app, switch apps, lose window focus, or reopen after background termination. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so Firebase Auth, FCM, and Remote Config keep working.<br><sub>Options: Original Firebase SHA-1</sub> |

---

<a id="chess-dna-combase69a04516fd2be6e9fdd5fbdeapp"></a>

## <img src="../.github/assets/apps/com.base69a04516fd2be6e9fdd5fbde.app.png" alt="" width="24" height="24"> Chess DNA (com.base69a04516fd2be6e9fdd5fbde.app)

**Supported versions:** `1.0.21`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Bypasses the PairIP license check and the Play licensing error dialog so re-signed builds start without Google Play signature or installer checks. |
| **Disable analytics / telemetry** | Disables Firebase Analytics and Google Analytics collection, removes the AppMeasurement upload services and drops queued Firebase Analytics tasks while keeping Firebase Messaging (FCM) and OneSignal push notifications. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and Play install-referrer permissions. |
| **Trust user certificates** | Trusts user-installed certificates for WebView and Java HTTPS traffic so HTTPS can be inspected. |

---

<a id="claude-comanthropicclaude"></a>

## 📦 Claude (com.anthropic.claude)

**Supported versions:** `1.261231.19`

| Patch | Details |
|---|---|
| **Allow screenshots** | Allows screenshots/screen recording and shows Claude in the recents preview instead of blanking it with a secure window. Also stops the app from registering screen-capture detection callbacks. |
| **Bypass forced updates** | Prevents the server-mandated update screen from blocking this build. |
| **Bypass TLS exposure check** | Stops withholding sandbox WebViews and diverting traffic to OkHttp when the leaked-CA probe considers this device exposed. |
| **Disable Play prompts** | Stops the flexible in-app update prompt and the Play in-app review prompt from appearing. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Claude, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Disable telemetry** | Disables Sentry crash reporting, Datadog RUM and Anthropic's internal event queue (analytics and feature-flag exposure logging). |
| **Enable internal settings** | Shows the internal settings bubble, unlocking the built-in GrowthBook override editor, endpoint selection and debug toggles. Server-backed tools may still require an employee account. |
| **Fake clean Sift device signals** | Reports clean values for Sift's device-properties model (no root evidence, release build tags) while keeping the real device identity in Sift events. |
| **Force OkHttp engine** | Skips the Cronet engine and uses OkHttp for all traffic, so user certificates from the network security config are honoured. Trade-off: no QUIC/Cronet benefits on connections that used it. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so push registration and Google Sign-In keep working.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Trust user certificates** | Trusts user-added certificates for TLS inspection. If app traffic still bypasses the proxy, enable the Force OkHttp engine patch as well. |
| **Web sign-in** | Signs in through the claude.ai website in an in-app WebView: the login screen's Google, email and SSO controls are removed and replaced with a single Sign in button that opens the web login, whose page header is hidden. The resulting session cookie is saved as the app's account session. Works on re-signed builds where the native sign-in endpoints reject Play Integrity. |

---

<a id="ezviz-comezviz"></a>

## <img src="../.github/assets/apps/com.ezviz.png" alt="" width="24" height="24"> EZVIZ (com.ezviz)

**Supported versions:** `7.6.13.1224`, `7.6.12.1208`, `7.6.11.1125`

| Patch | Details |
|---|---|
| **Block firmware upgrade prompts** | Blocks device firmware upgrade dialogs and the automatic firmware download service. |
| **Bypass signature check** | Skips the signature check that closes the repacked app on startup. |
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user-installed certificates for TLS inspection. |
| **Disable app update prompt** | Disables in-app update checks, upgrade tips and the update dialog. |
| **Disable telemetry & analytics** | Disables EZVIZ DCLOG, SensorsData analytics and mobile stat uploads. |
| **Hide Mall tab** | Hides the Mall tab from the bottom navigation bar. |
| **Hide promos & upsells** | Blocks value-add popups, cloud trial prompts and the app rating dialog. |
| **Hide ShortPlay tab** | Hides the ShortPlay tab from the bottom navigation bar. |
| **Remove ads** | Removes banner, splash, app-open, reward video ads and the offer wall. |
| **Remove video watermark (experimental)** | No-ops the player watermark setters and reports the watermark flag as off. Native-rendered watermarks may remain. |
| **Suppress battery optimization prompt** | Reports battery optimization as already disabled and skips the system exemption prompt. |

---

<a id="g-navigation-comgnavigationmobile"></a>

## <img src="../.github/assets/apps/com.gnavigation.mobile.png" alt="" width="24" height="24"> G Navigation (com.gnavigation.mobile)

**Supported versions:** `3.3`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Disables PairIP license verification and the "Get this app from Play" dialog so re-signed builds start without Google Play checks. |
| **De-Googled Maps support** | Points G Navigation at the de-Googled Google Maps clone instead of stock Google Maps: install detection, the navigation deep link and launch intent, notification reading and Maps icon lookups all target the selected clone package, and the clone is added to the manifest queries so package visibility checks can see it. Requires that clone to be installed (stock Google Maps may be disabled or absent). Leave off to keep using stock Google Maps.<br><sub>Options: Maps package</sub> |
| **Disable app & watch update prompts** | Suppresses in-app update dialogs, outdated watch update popups, and automatic background watch update checks while keeping manual watch update checks working. |
| **Disable signature & license verification** | Disables APK signing certificate verification, spoofs the release certificate for Xiaomi watch RPK/BLE and Huawei Wear Engine checks, routes Xiaomi watch communication via Direct BLE/SPP when a direct pairing profile exists, and pairs GT/FIT Huawei watches through the HarmonyOS Next watch app.<br><sub>Options: Use Direct BLE/SPP for Xiaomi transport</sub> |
| **Disable telemetry & traffic traces** | Disables passive traffic sample collection and trace uploads without affecting Firebase Messaging or local crash logs. |
| **Fallback to OSRM when routing returns 401** | Routes calculations through public OpenStreetMap OSRM when G Navigation's routing gateway or routing endpoint rejects a route request (HTTP 401, a ticket rejected with HTTP 403 for a free account, or an upstream error), so initial route calculation and Recalculate route still work. Routes produced by the fallback skip the account-only traffic-rules check, and a failed traffic-rules validation no longer blocks starting navigation or sending the route to the watch. |
| **Ignore single-device forced sign-out** | Prevents forced sign-out banners and local session wipes when using the same account across multiple devices. |
| **MicroG-RE support** | Redirects Google Play Services, Firebase Cloud Messaging, and AndroidX Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Navigation & UX tweaks** | Optional navigation and UX tweaks: preserve unpaved road routing preference, auto-accept privacy consent checks, and force both road sign display sources.<br><sub>Options: Preserve unpaved road setting, Auto-accept privacy consent, Force road sign display</sub> |
| **Offline maps without Premium** | Lets G Navigation download offline map regions without a Premium account. The app asks /v1/offline/ticket for a download ticket, which returns HTTP 403 PREMIUM_REQUIRED for a free account; the patch returns a local ticket instead. The tile server does not validate the ticket value, so offline region downloads and updates work as before. |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and HttpURLConnection) so HTTPS can be inspected. |
| **Unlock G Navigation Premium** | Unlocks all client-side premium features (phone & watch navigation, route preview, voice reply, voice notes, account sync, and Zepp tickets) and preserves entitlement across restarts and sign-outs. |
| **Unlock Huawei Health host** | Allows modded or alternate-signed Huawei Health hosts for voice reply, watch language compatibility, and notification integration while preserving package-name and installation checks. |
| **Unlock Mi Fitness host & watch models** | Allows modded or alternate-signed Mi Fitness hosts, removes the Xiaomi/Redmi watch model blocklist, and optionally defaults hidden Mi Fitness tools to enabled.<br><sub>Options: Enable hidden Mi Fitness tools</sub> |

---

<a id="http-sniffer-comanetcapturemock"></a>

## <img src="../.github/assets/apps/com.anetcapture.mock.png" alt="" width="24" height="24"> HTTP Sniffer (com.anetcapture.mock)

**Supported versions:** `3.1.3-ad_mob`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Bypasses the PairIP license check and security-check dialog so the repacked app starts without its signature and installer checks. |
| **Disable ads** | Blocks banner, interstitial and rewarded ads and stops ad requests. |
| **Extra panel** | Adds an HTTP Sniffer Extra panel (More-page row and httpsniffer://extra/open deep link) with runtime switches for ads, pro features, AI Professional and themes. |
| **Remove feature restrictions** | Unlocks pro-only features such as request forwarding, cURL copy, bulk domain rules and decrypt tools. |
| **Unlock AI Professional** | Grants the AI assistant the Professional tier entitlement. |
| **Unlock themes** | Unlocks all theme colors and removes theme purchase prompts. |
| **Unlock VIP** | Unlocks permanent VIP, removes ads and upgrade prompts. |

---

<a id="locket-widget-comlocketlocket"></a>

## <img src="../.github/assets/apps/com.locket.Locket.png" alt="" width="24" height="24"> Locket Widget (com.locket.Locket)

**Supported versions:** `2.6.2`

| Patch | Details |
|---|---|
| **Account data export** | Enables Locket's built-in account data export in Privacy settings. Applies after restart. |
| **Account switcher** | Adds an Accounts screen to Locket Extra and the Danger Zone of the profile menu to log in to, create, switch and remove Locket accounts on one phone. Each account keeps its own login and local data. Switching restarts Locket. |
| **All History share destinations** | Offers every share destination (WhatsApp, Telegram, Messenger, Line, KakaoTalk, Zalo, Instagram and more) when sharing from History. Applies after restart. |
| **Allow multi-window mode** | Enables split-screen and pop-up/freeform windows for Locket by marking the app resizeable in AndroidManifest.xml, removing MainActivity's aspect-ratio caps, and handling resize and density configuration changes without restarting the activity. Keeps MainActivity in portrait by default while allowing split-screen/pop-up resizing (switch Orientation to follow system Auto-Rotate if you want landscape). Camera layouts may look cramped in very small windows. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Orientation</sub> |
| **Always-on flash (hold icon)** | Hold the viewfinder flash icon to latch continuous rear CameraX LED torch or front-camera 100% screen brightness boost, with 1-tap off and automatic safety cleanup on review, camera flip, leaving camera, or backgrounding. |
| **App biometric lock** | Locks Locket behind fingerprint, face, or device PIN after a timeout in the background. Off by default; enable it in Locket Extra. |
| **Auto-Brightness Boost on Camera Open** | Sets a chosen screen brightness while composing in the camera and restores the previous level on exit. |
| **Auto-save sent moments** | Copies every photo moment you send into DCIM/Locket. Controlled by a Locket Extra switch (off by default). |
| **Battery caption** | Adds a battery level caption card, and {battery} for custom captions. |
| **Bypass Play Integrity** | Skips the doomed Play Integrity exchange on modified builds by answering App Check token requests with the placeholder token, and resolves friendship status through fetchUserV2 when no App Check token is available. Server-enforced endpoints such as sending friend requests still require a valid verdict. |
| **Bypass Play Integrity for username search** | When App Check is unavailable, resolves username search through Locket's public profile page and fetchUserV2 instead of the gated search callable. Search results still appear on modified builds; adding the friend goes through Locket's reCAPTCHA-backed sendFriendRequestV2 callable, which the server may still reject on modified builds. |
| **Bypass reCAPTCHA gates** | Skips client-side reCAPTCHA for signup, group membership, username actions and account export. Friend requests keep reCAPTCHA because Locket 2.6.2 only uses the reCAPTCHA-backed sendFriendRequestV2 callable when it has a token; skipping it falls back to the App Check-gated sendFriendRequest callable. Server-side verification may still apply. Applies after restart. |
| **Bypass SSL pinning** | Trusts user certificates and disables OkHttp certificate pinning for TLS inspection. |
| **Camera EXIF watermark badge** | Burns a compact camera model, exposure and date badge from source JPEG EXIF into new photo drafts. Controlled in Locket Extra; off by default. |
| **Camera grid overlay** | Draws a rule-of-thirds composition grid over the camera viewfinder. A Locket Extra switch controls it. |
| **Camera level line** | Shows a thin horizon line that turns yellow when the phone is level. It is never in the photo. |
| **Camera orientation rotation** | Rotates camera controls and captured photo orientation when holding the phone sideways while keeping the screen in portrait. Applies after restart. |
| **Camera Styles** | Adds film, digital, instant and specialty camera effects (including a live Fisheye preview warp), picked from the small button in the preview's bottom-left corner or Locket Extra. Preview framing on front/rear cameras still needs on-device verification. |
| **Camera timer** | Arms a 3s, 5s, or 10s self-timer from the viewfinder drawer or Locket Extra. Tapping the main shutter starts a cancellable countdown before capturing. Controlled by a Locket Extra switch (off by default). |
| **Camera zoom picker** | Shows Locket's native Compose camera zoom button on every device. Tapping it cycles through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera reports), wrapping back to the first ratio after the highest; pinch-to-zoom still works continuously. |
| **Cap camera photo resolution** | Caps Locket's default camera photo output at 1440x1920 instead of the sensor's full resolution. An explicit camera-config resolution still wins. |
| **Chat Bubble Custom Colors** | Set separate colors for sent and received text bubbles in Locket Extra. Each color can be returned to the stock style. |
| **Chat Export to TXT / JSON** | Save full direct and group chat logs to a TXT or JSON file. Open a conversation and tap the export button to load older messages and choose where to save. |
| **Chat long-press preview** | Hold on a conversation in the Chat list to read its latest message in a popup without opening the chat or marking it as seen. |
| **Chat Wallpaper Background** | Set a custom image, AMOLED black, or the conversation's latest snap as a blurred chat wallpaper in Locket Extra. |
| **Clamp camera zoom to hardware range** | Clamps every camera zoom request to the active lens's reported minimum and maximum so an out-of-range level cannot freeze the preview. |
| **Clone app** | Install Locket alongside the original with separate app data. Use a unique package name for each clone. Some sign-in methods and app links may not work.<br><sub>Options: Package name, App name</sub> |
| **Compact camera layout for cover screens** | Adapts the camera screen to short cover-screen viewports: the preview moves to the left and the capture buttons stack in a side rail so they stay on-screen. Tall screens are unchanged. |
| **Compact UI Density / DPI Override** | Sets the density of Locket's main UI. Choose System, Compact (85% of system density), or a custom value from 120 to 640 DPI in Locket Extra → Gold & Appearance. Defaults to System and applies after restart. |
| **Config editor** | Lets you toggle and edit any hidden feature-config (Remote Config) value inside Locket Extra → Debug. Your overrides are applied on top of all other toggles and take effect after restart; with none set, stock values are used. |
| **Countdown / Milestone Sticker** | Adds a draggable date sticker to photos on the review screen. |
| **Crop & rotate photos** | Adds a Crop button to the photo review screen with rotate and straighten. |
| **Custom app icon shortcut** | Choose an image in Locket Extra to create a home-screen shortcut with a custom icon. |
| **Custom captions studio** | Adds a Custom Captions Studio in Locket Extra to design up to 16 custom emoji and 2/3-stop gradient caption cards merged into the caption picker.<br><sub>Options: Initial custom caption cards</sub> |
| **Custom font** | Replaces Locket's text with a system font or imported .ttf/.otf font file chosen in Locket Extra. Keeps Proxima Soft until you pick a font; applies after restart. |
| **Custom friend nicknames** | Lets you set custom display nicknames for friends in Locket Extra. |
| **Custom home screen widget** | Hides captions, sender avatar, badges/streak, or decorative frames on the home-screen widget. Locket Extra also offers timestamp visibility and formatting, frosted privacy blur, and scheduled photo dimming. |
| **Custom quick reactions** | Replaces the quick-reaction row with your own emojis, chosen in Locket Extra. Applies after restart. |
| **Custom send-confirmation whoosh SFX** | Plays a short custom whoosh when a Locket finishes sending. Toggleable in Locket Extra. |
| **Custom Theme Studio** | Native palette editor with saved palettes, native window gradients/fades and selected Compose colors. Not whole-app/server theming. Opt in from Theme Studio; recomposition/restart may be needed. Other stock native controls stay original. |
| **Data saver** | Lowers outgoing upload thumbnail size and quality to save mobile data (overrides HQ Thumbnails while on). Applies after restart. Toggleable in Locket Extra. |
| **Default quick reaction** | Chooses which emoji appears first in the quick-reaction row. Applies after restart. |
| **Default to back camera** | Starts the camera with the rear lens when Locket opens. A Locket Extra switch can start with the front camera instead. |
| **Detailed History timestamp** | Shows the local date and time beneath each History post. |
| **Disable all telemetry** | Disables Amplitude, AppsFlyer and Sentry telemetry. The Locket Extra switch can turn Amplitude and AppsFlyer back on; Sentry auto-start stays off while this patch is applied. |
| **Disable daily reminders** | Stops Locket's scheduled daily reminder notifications. Applies after restart. |
| **Disable haptic feedback** | Turns off vibration feedback on taps and gestures in Locket. A Locket Extra switch controls it. |
| **Disable History ads** | Forces Locket's History feed ads off. A Locket Extra switch can allow them again. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Disable store review prompts** | Stops Locket asking you to review it on the Play Store. Applies after restart. |
| **Double-tap a Locket to like** | Double-tap a friend's Locket in History to send a yellow heart. |
| **Double-tap widget to like** | Double-tap the photo on the home-screen widget to send a yellow heart without opening Locket. A single tap opens Locket about 0.3 seconds later. A Locket Extra switch controls it. |
| **Dual camera** | Adds a viewfinder tool that takes one photo with the back and front cameras, with a small picture you can move or swap. Photos only. |
| **Dynamic caption tags** | Adds {time}, {date} and {streak} placeholders for custom caption cards, fixed at capture time. |
| **Enable unsend message** | Shows Undo Send for your own chat messages within Locket's 24-hour window. A Locket Extra switch can turn it off. Experimental: the server must accept the unsend. |
| **Extended zoom tap stops** | Cycles the viewfinder zoom button live through extended zoom tap stops (default 0.5, 1, 2, 3), configurable in Locket Extra. |
| **Extra caption presets** | Adds decorative caption cards with emoji, gradient colours and text colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker. |
| **Faster camera shutter** | Adds a Locket Extra switch between fast preview-frame capture and a full photo. The switch overrides Remote Config camera flags; fast capture may miss focus/exposure and loses HDR or low-light quality. |
| **Faster photo fallback** | Uses speed-first capture and a Locket Extra JPEG-quality setting when Locket's camera config omits the photo tuning, so its validation fallback does not run the slower balanced pipeline. |
| **Fit photos uncropped** | Optional toggle that keeps full portrait/landscape gallery photos inside a 1:1 blurred backdrop instead of the forced square centre-crop when sending a Moment. |
| **Fix history swipe stall** | Fixes rapid upward swipes in History stalling or stopping by disabling overscroll stretch on the outer Camera/History pager, tightening settle springs (815.67f on the outer pager, 1500f critically damped on the History pager), raising the nested-scroll pre-fling deadzone, and letting mid-settle catches pass through without freezing momentum. |
| **Fix reactions in History** | Adds the from_memory flag to reactions sent from History so they register for the recipient. |
| **Flashlight toggle** | Keeps the LED torch on while the camera is open. Controlled by a Locket Extra switch (off by default). |
| **Force-silent shutter** | Silences the camera shutter sound, including regions where Android forces the click (for example Japan and Korea). |
| **Fresher friend & profile cache** | Refreshes friends and profiles in 1 hour instead of 1-7 days. Applies after restart. |
| **Friend last locket timestamp** | Tracks and displays the date and relative time ago of your friends' latest Lockets. |
| **Friend list username, UID & user info** | Shows each friend's username and UID on a second line in the friend list. Tap a friend to copy it, or long-press for full user info. |
| **Friends-of-friends suggestions** | Shows people your friends know in the friends list so you can add new friends. Applies after restart. |
| **Front flash color** | Lets you choose the color of the screen light used as flash by the front camera. Off by default, which keeps Locket's white. |
| **Full-res avatar viewer & save** | Long-press any profile avatar to preview it in full resolution, save it to Pictures/Locket, or copy its URL. Toggleable in Locket Extra. |
| **Ghost mode for chat** | Stops Locket from telling the other person that you read their chat messages, with a live manual Mark-as-Read eye button in the Chat header. Off by default; enable it in Locket Extra. Takes effect immediately. |
| **Ghost mode for Lockets** | Stops Locket from reporting that you viewed a friend's Locket, with a live manual Mark-as-Viewed eye button in the History pill. Off by default; enable it in Locket Extra. Takes effect immediately. |
| **GIF to video** | Converts an animated GIF picked from the gallery into a video Moment through Locket's video pipeline. |
| **Gold colour** | Changes the Gold theme accent to another colour from Locket's own palette. Choose the colour in Locket Extra. Applies after restart. |
| **Groups heartbeat (data saver)** | Sets the Groups websocket heartbeat to 5 minutes instead of 30 seconds, saving data and battery. Applies after restart. |
| **Hide birthday prompt** | Stops the automatic "When is your birthday?" bottom sheet on app launch while keeping manual birthday editing in Profile. |
| **Hide corner zoom button** | Hides the native corner zoom button. |
| **Hide email & phone in settings** | Masks your display name, email address, and phone number on the stock settings screen with placeholder bullets. Controlled by a Locket Extra switch (off by default). |
| **Hide Gold subscribe button** | Hides the Subscribe-to-Gold button in menus. Applies after restart. |
| **Hide Locket in recents** | Adds a Privacy switch to hide Locket from the recents/overview screen. |
| **Hide rewarded referral popups** | Stops rewarded-referral popups from appearing. Applies after restart. |
| **Hide tips & discovery popups** | Hides caption tips, the username tip, QR discovery tooltips and feature-discovery popups. Applies after restart. |
| **Hide UI clutter & prompts** | Hides Gold upsell prompts and History friend-suggestion cards. |
| **High refresh rate (120Hz)** | Uses the highest display refresh rate while Locket is open. A Locket Extra switch controls it. |
| **High-quality JPEG thumbnails** | Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. Applies after restart. |
| **History photo pan & zoom** | Allows panning around zoomed photos in History instead of locking zoom to the center. |
| **History search, filters & bookmarks** | Adds live History & Grid search/filters (caption, overlay, friend, media type, date range), Jump to Date in the History viewer, an offline Bookmarks Vault, and floating Viewfinder & History quick-action pills. |
| **Hold shutter for video** | In Photo mode, tap the shutter for a photo or hold to record video and release to stop. Toggle in Locket Extra. Requires video to be available in the camera. |
| **Keep deleted Lockets** | Keeps Moments that are already cached in History after they are deleted. Deleted media that was not cached may not load. |
| **Keep holiday captions** | Keeps holiday and other dated Remote Config captions available outside their date window. Applies after restart. |
| **Keep screen awake** | Keeps the screen on while Locket is open. A Locket Extra switch can turn it off. |
| **Keep unsent messages** | Keeps the cached text of a chat message after the sender unsends it. The sender still sees the message removed. |
| **Landscape Mode Unlock** | Lets the History viewer and the Crop & rotate photo editor follow system Auto-Rotate. Restores the previous orientation when you leave them. Applied at APK build time. |
| **Large photo uploads (4K/8K)** | Adds an upload size choice up to 7680 px (4K/8K) and a JPEG quality setting for gallery photos in Locket Extra, and raises Locket's upload config limit so the larger sizes are accepted. Applies after restart. |
| **Larger History cache & pages** | Fetches 48 moments per History page, caches 12 months of journal and batches friend lookups. Applies after restart. |
| **Local account archive** | Exports non-secret account and observed friend data plus available own photos to a local ZIP. New completed captures can be retained separately; missing remote photos are explicitly listed. |
| **Local friend birthday tracker** | Save friends' birthdays in Locket Extra → Friends & Network. Stores the month and day on this device and shows a cake badge on their friend rows on their birthday. |
| **Local unread count spoofer** | Locally replaces only the bottom-pill count int. It never changes unread, readAt, messages, or server state. |
| **Longer video recording** | Allows the configured video lengths (30 seconds standard, 60 seconds with Gold) on Locket 2.6.2 instead of capping recordings at 10 seconds. |
| **Low-data mode** | On mobile data and hotspots, video Lockets show their still picture and load only when you tap Play. Photos are unaffected because Locket serves them in one size. Turn it on in Locket Extra. |
| **Microphone toggle** | Adds a microphone mute toggle inside the viewfinder drawer to record the next video with or without sound. |
| **Mirror front camera** | Mirrors the front camera preview and photo. Turn off to keep the unmirrored camera. Applies after restart. |
| **Moment drafts** | Saves captured photo and video moments locally so you can reload them into the post-capture composer later. Manage saved drafts in Locket Extra. |
| **Monthly Rewind 24/7** | Shows the yearly Rewind in December and keeps the monthly recap available in every other month. Server availability still applies. Applies after restart. |
| **Music caption** | Controls the Now Playing music caption card in Locket Extra. Applies after restart. |
| **Notification privacy shield** | Silences push notifications (no sender or message previews) while on; widget updates pause too. Controlled by a Locket Extra switch (off by default). |
| **Now Playing from any app** | Reads the active media session (YouTube Music, NCT, Zing MP3, Spotify…) for the Now Playing music caption and {song}/{artist}/{album} caption tags. Requires notification access. |
| **Photo Upload Size Viewer** | Shows the latest photo moment upload's file size and pixel dimensions in Locket Extra. |
| **Pin friends & groups** | Long-press a friend, or hold a chat, to pin them. Pinned friends and groups come first in the friend list, send row, History friend picker and chats. A Locket Extra switch controls it. |
| **Pocket shutter protection** | Blocks accidental camera captures while the proximity sensor is covered. Enable it in Locket Extra. |
| **Post capture-time display** | Independent default-OFF past/future epoch editor and local preview for the selected History post's capture-time text. Changes only el7's formatter capture argument. |
| **Privacy Choices setting** | Shows the Privacy Choices row in Locket settings. Applies after restart. |
| **Private upload (Only me)** | Adds an Only me choice to the send row. The Locket is uploaded to your own History and sent to nobody. It is still stored on Locket's servers. A Locket Extra switch controls it. |
| **Pure black for OLED screens** | Applies pure #000000 black backgrounds to dark surfaces and system bars for OLED displays. Toggleable in Locket Extra. |
| **QR code scanner** | Enables Locket's built-in QR scanner and profile QR share sheet. Scan a Locket invite QR from the camera to add that friend. Applies after restart. |
| **Quick Settings tile** | Registers a Quick Settings 'Locket Snap' tile that opens the camera. |
| **Quick snap** | The shutter sends the photo at once to all your friends. There is no review screen or animation, only a short uploading or sent message. Toggleable in Locket Extra. |
| **Raise friend limit** | Raises the client-side friend cap from 20 to 1000. The server limit may still apply. Applies after restart. |
| **Record video** | Shows Locket's video camera mode and records clips with audio without Locket Gold, up to the maximum recording time chosen in Locket Extra (1-60 seconds, default 60). A Locket Extra switch can turn it off and a slider sets the video bitrate. |
| **Remote Config explorer** | Shows the captured native feature-configuration (Remote Config) snapshot inside Locket Extra, including Extra overrides. |
| **Remove share watermarks** | Strips Locket overlays when sharing images. A Locket Extra switch can turn it off. |
| **Save captions on cancel** | Restores your typed caption on the next Moment when you cancel a capture. |
| **Screenshot privacy** | Lets you screenshot and screen-record Locket. Clears FLAG_SECURE and disables Sentry screenshot capture. Live switch. |
| **Shake to flip camera** | Flick your wrist to switch between the front and back cameras. Enable it in Locket Extra. |
| **Show email login** | Keeps the email sign-in and sign-up options visible even when Locket's Remote Config selects a phone-only login screen. Applies after restart. |
| **Show Locket Gold badge** | Shows your Gold badge in the account menu and profile on this device without a subscription. Toggle from Locket Extra or the in-app Gold badge switch. |
| **Show usernames in friend lists** | Shows a person's username under their name in search results and friend suggestions, so the right account is easier to pick. |
| **Skip redundant video crop** | Copies a video that already matches the crop size instead of re-encoding it, caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit, and removes the video length limit when sending. Video size can be changed in Locket Extra; the maximum recording time only caps camera clips. An optional toggle fits videos uncropped inside the square instead of centre-cropping. |
| **Speedometer / Altitude Overlay** | Shows live GPS speed and altitude on the camera viewfinder. A Locket Extra switch controls it. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Spoof location (weather)** | Reports custom coordinates to the weather/location overlays, so weather and place names show for the spoofed location. Set coordinates in Locket Extra. |
| **Spoof streak** | Shows a custom streak day count instead of the real one on the widget, profile/journal and streak ring, including offline. Set the count in Locket Extra. Display only; the server streak is unchanged. |
| **Spoof time** | Freezes the app-level clock (time overlay, weather timestamps, caches) at a custom date/time set in Locket Extra. Display/data only; the device clock and server time are unchanged. |
| **Streak & nudge silencer** | Silences daily streak reminder nudges. Off by default in Locket Extra. |
| **Streak keeper** | Optional toggle that sends one blank photo to yourself only on a day without a Locket, to keep your streak. Nobody else receives it, but it is in your own History and on Locket's servers. Off by default. |
| **Strip upload metadata** | Adds a live switch to strip JPEG metadata and MP4/MOV GPS tags before local file uploads. |
| **Three-stop zoom pill** | Adds a bottom-center camera zoom pill with exactly three ratios editable in Locket Extra. |
| **Thumbnail and cache cleaner** | Adds a one-tap thumbnail and media cache cleaner with live size reporting to Locket Extra. |
| **Ultrawide camera** | Enables the standalone ultrawide lens mode where the device offers one. Applies after restart. |
| **Unlimited captions** | Raises the Moment caption character limit from 200 to 1000 and the multi-line limit from 4 to 100 lines. |
| **Unlock all caption overlays** | Enables every caption overlay kind (polls, weather, location, review, streak, star sign and more). Applies after restart. |
| **Unlock all gated features** | Unlocks every RemoteConfig-gated feature that is switched off, including gates added by future Locket updates. Ads, telemetry, debug and kill-switch keys are left alone, and specific Locket Extra toggles still win. Controlled by a Locket Extra switch (off by default, like stock). |
| **Unlock Catch Up deck** | Shows the Catch Up swipe deck for moments you missed. Applies after restart. |
| **Unlock Groups, Rollcall & Birthday** | Enables Groups chat and creation, Rollcall and Birthday frames that are otherwise gated off. |
| **Unlock Locket Gold** | Treats the account as a Locket Gold subscriber and removes the paywall. |
| **Unmute video playback** | Plays Locket videos with sound instead of muting them. |
| **Unsend any message** | Shows Undo Send for your own chat messages even after Locket's 24-hour window. This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. Experimental: the server may still refuse older messages. |
| **Upload failure notifications** | Notifies you when a moment upload fails and records every upload stage (uploading, published, failed) in the Locket Extra log. Applies after restart. |
| **Upload motion photos as still photos** | Optional toggle that always sends the still picture of a gallery motion (live) photo, never its video. It turns off "Upload motion photos as videos". |
| **Upload motion photos as videos** | Optional toggle that extracts the embedded video from a user-uploaded gallery motion (live) photo and sends it through the video pipeline instead of a still photo. Requires the gallery videos patch. Providers that strip the embedded video, or report a streaming length, are handled by spooling the photo first; files with no embedded MP4 still upload as a still photo. |
| **Upload size debug** | Shows the size of the file being uploaded as a toast and in logcat. Useful for checking photo/video compression before sending. Off by default; enable it in Locket Extra. |
| **Upload videos from camera roll** | Lets Locket's gallery button pick and trim videos and sends them through the recorded-video crop, preview and upload pipeline. |
| **Username suggestions** | Shows username suggestions while claiming a username. Applies after restart. |
| **Viewfinder tool drawer** | Adds a collapsible camera viewfinder drawer for camera tools. Available tools depend on the applied patches. |
| **VIP auto-save** | Automatically archives incoming photos and videos from starred VIP friends into configurable custom per-person folders (e.g. Pictures/image/<FriendName>) with persistent deduplication. |
| **Volume key zoom** | Volume up/down step through zoom stops while the camera is open. Controlled by a Locket Extra switch (off by default). |
| **Widget friends** | Lets you choose which friends can appear on the home-screen widget. A Locket from anyone else leaves the current photo in place. Choose friends in Locket Extra. |
| **Widget refresh interval** | Changes how often the home-screen widget polls for new Lockets. Choose the interval in Locket Extra. Applies after restart. |
| **Year of the Horse icon** | Enables the seasonal Year of the Horse app icon. Applies after restart. |
| **Zoom while recording video** | Keeps the native camera zoom button active while recording a video instead of letting Locket disable it. |

---

<a id="nct-htnct"></a>

## <img src="../.github/assets/apps/ht.nct.png" alt="" width="24" height="24"> NCT (ht.nct)

**Supported versions:** `8.5.06`

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Disables the app's log uploader plus Firebase Analytics, Crashlytics, Sessions and Facebook event collection. |
| **Download without login** | Opens the download quality chooser for login-gated songs while signed out instead of showing the login sheet. Save downloaded files as song title - author - quality [track ID] instead of a random URL/ID filename. |
| **Fix Facebook login** | Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Remove ads** | Removes cold and hot splash ads and in-app banner ads, including Facebook and mediation banners. |
| **Save downloads to internal storage** | Saves downloaded songs, videos and lyrics to shared internal storage (/storage/emulated/0/NhacCuaTui) instead of app-private storage and requests the storage permission needed to write there. |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and WebView) so HTTPS traffic can be inspected. |
| **Unlock VIP** | Unlocks paid VIP and base VIP features and reports a far-future VIP expiry. |

---

<a id="netmonster-czmroczisnetmonster"></a>

## <img src="../.github/assets/apps/cz.mroczis.netmonster.png" alt="" width="24" height="24"> NetMonster (cz.mroczis.netmonster)

**Supported versions:** `5.5.0` (Requires Android 12L+.)

| Patch | Details |
|---|---|
| **Bypass PairIP** | Bypasses the PairIP license check so the repacked app starts without its signature and installer checks. |
| **De-Googled Maps support** | Points NetMonster at the de-Googled Google Maps clone instead of stock Google Maps: the navigation deep link and map-link intents target the selected clone package, and the clone is added to the manifest queries so package visibility checks can see it. Requires that clone to be installed (stock Google Maps may be disabled or absent). Leave off to keep using stock Google Maps.<br><sub>Options: Maps package</sub> |
| **Fix Google Maps** | Restores Google Maps after repackaging by spoofing the signing certificate seen by the Maps SDK, with an optional custom Maps API key.<br><sub>Options: Google Maps API key</sub> |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and map SDK) so HTTPS can be inspected. |
| **Unlock Premium** | Unlocks all premium features. |

---

<a id="proxyman-comproxymanproxymanandroid"></a>

## <img src="../.github/assets/apps/com.proxyman.proxymanandroid.png" alt="" width="24" height="24"> Proxyman (com.proxyman.proxymanandroid)

**Supported versions:** `1.36.0`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Bypasses the PairIP license check so re-signed builds start without its signature, installer and Play redirect checks. |
| **Disable analytics / telemetry** | Disables Firebase Analytics, Crashlytics and Sentry telemetry. |
| **Disable auto paywall** | Stops Proxyman's automatic Pro paywall and Black Friday sheet from appearing on foreground. |
| **Hide Pro upsell & billing dialog** | Hides the Proxyman PRO and Manage Subscription rows and suppresses Play Billing error dialogs. |
| **Hide rate prompt** | Removes the "Enjoy using Proxyman?" rating row from the More tab. |
| **Proxyman Extra** | Adds a Proxyman Extra entry to the More tab that opens an App Settings-style screen with the app's bottom navigation bar and runtime switches for telemetry, onboarding, Pro upsell, billing dialogs, auto paywall and rating prompt. |
| **Skip onboarding** | Skips the first-launch welcome tour and opens the capture screen directly. |
| **Trust user certificates** | Trusts user-installed certificates for Proxyman's own and SDK traffic so HTTPS can be inspected. |
| **Unlock Pro** | Unlocks all Pro features. |

---

<a id="quickedit-text-editor-comrhmsoftedit"></a>

## 📦 QuickEdit Text Editor (com.rhmsoft.edit)

**Supported versions:** `1.12.14`

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Removes Firebase initialization and its Analytics, Crashlytics, Sessions and legacy measurement components, skips the app's FirebaseAnalytics.getInstance() call, and disables Firebase/Facebook collection flags. |
| **Disable rate prompt** | Disables the free-version Play Store rating prompt and stops the launch/hit tracker that triggers it. |
| **Remove ads** | Removes the banner, native, interstitial and app-open ads along with the Google consent prompt, the Google Mobile Ads and Meta Audience Network SDK components, ad-ID permissions and SDK startup. |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and WebView) so HTTPS can be inspected. |
| **Unlock Pro** | Shows QuickEdit as the Pro build: uses the QuickEdit Pro title and hides the Remove Ads menu item and Settings upsell. |

---

<a id="scientific-calculator-991-advancedscientificcalculatorcalc991plus"></a>

## <img src="../.github/assets/apps/advanced.scientific.calculator.calc991.plus.png" alt="" width="24" height="24"> Scientific Calculator 991+ (advanced.scientific.calculator.calc991.plus)

**Supported versions:** `7.8.4.99`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Removes the PairIP VM so the repacked app starts without its signature, installer and Play redirect checks. |
| **Disable ad SDK components** | Removes AppLovin, Google Ads, InMobi, Vungle and Fyber/FairBid manifest components and metadata, and stops their runtime startup: AppLovin is never initialized and the AdMob setters the app calls on launch become no-ops. |
| **Disable analytics / telemetry** | Disables Firebase Analytics, Crashlytics, Sessions and Google Analytics collection, removes the AppMeasurement upload services and drops every queued Firebase Analytics event before it reaches the measurement SDK. Remote Config, Firebase Auth and Firestore stay available. |
| **Disable AppLovin crash reporter** | Prevents the AppLovin native crash reporter library and its signal handlers from being installed. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Scientific Calculator 991+, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Disable rate app prompt** | Stops the RateThisApp prompt from appearing on launch and makes the "Rate the app" drawer action a no-op; no RateThisApp preferences are written. |
| **Hide rate and feedback rows** | Hides the "Rate the app" and "Feedback" buttons in the calculator drawer header while keeping the views in the layout so other screens that bind them keep working. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and Play install-referrer permissions. |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and WebView) so HTTPS can be inspected. |
| **Unlock Premium** | Unlocks all premium features and removes ads. |

---

<a id="shopee-ph-comshopeeph"></a>

## <img src="../.github/assets/apps/com.shopee.ph.png" alt="" width="24" height="24"> Shopee PH (com.shopee.ph)

**Supported versions:** `3.88.18`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | Disables OkHttp and Shopee shpssdk certificate pinning, strips network security config pin-sets and trusts user-installed certificates for TLS inspection. |
| **Daily check-in** | Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later). |
| **Daily Farm schedule** | Enable opt-in once-daily foreground Shopee Farm execution and reminders in region time (Vietnam or Philippines, default 09:00). Based on Nity Mods (AGPL-3.0-or-later). |
| **Dark mode / AMOLED theme** | Adds an opt-in runtime dark / AMOLED (#000000) theme for Shopee native surfaces (navigation bars, lists, cards, settings, search, chat and native dialogs) while preserving product images, banners and text contrast. Switch between Off, Dark and AMOLED from the Shopee Theme launcher shortcut. WebView pages are left unchanged. |
| **Disable analytics / telemetry** | Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest. |
| **Disable app update prompt** | Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear. |
| **Disable root detection** | Disables the RootBeer-style root check and the legacy system-path check used for root flags and JS bridges. |
| **Farm rainwater** | Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later). |
| **Farm visible friends** | Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later). |
| **Fix Facebook login** | Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Remove ads** | Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler. |
| **Shopee Farm assistant** | In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later). |
| **Spoof signature** | Reports Shopee's original signing certificate to the app and its libraries, so their integrity checks see a stock install. |

---

<a id="shopee-vn-comshopeevn"></a>

## <img src="../.github/assets/apps/com.shopee.vn.png" alt="" width="24" height="24"> Shopee VN (com.shopee.vn)

**Supported versions:** `3.88.18`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | Disables OkHttp and Shopee shpssdk certificate pinning, strips network security config pin-sets and trusts user-installed certificates for TLS inspection. |
| **Daily check-in** | Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later). |
| **Daily Farm schedule** | Enable opt-in once-daily foreground Shopee Farm execution and reminders in region time (Vietnam or Philippines, default 09:00). Based on Nity Mods (AGPL-3.0-or-later). |
| **Dark mode / AMOLED theme** | Adds an opt-in runtime dark / AMOLED (#000000) theme for Shopee native surfaces (navigation bars, lists, cards, settings, search, chat and native dialogs) while preserving product images, banners and text contrast. Switch between Off, Dark and AMOLED from the Shopee Theme launcher shortcut. WebView pages are left unchanged. |
| **Disable analytics / telemetry** | Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest. |
| **Disable app update prompt** | Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear. |
| **Disable root detection** | Disables the RootBeer-style root check and the legacy system-path check used for root flags and JS bridges. |
| **Farm rainwater** | Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later). |
| **Farm visible friends** | Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later). |
| **Fix Facebook login** | Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Remove ads** | Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler. |
| **Shopee Farm assistant** | In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later). |
| **Spoof signature** | Reports Shopee's original signing certificate to the app and its libraries, so their integrity checks see a stock install. |

---

<a id="t2s-text-to-voiceread-aloud-hesoftt2s"></a>

## <img src="../.github/assets/apps/hesoft.T2S.png" alt="" width="24" height="24"> T2S: Text to Voice/Read Aloud (hesoft.T2S)

**Supported versions:** `13.2.5`

| Patch | Details |
|---|---|
| **Clone app** | Install T2S alongside the original with separate app data. Use a unique package name for each clone. Play Store purchases, deep links and TTS engine selection may not work as expected.<br><sub>Options: Package name, App name</sub> |
| **Disable analytics / telemetry** | Disables Firebase Analytics event logging and Crashlytics crash reporting. |
| **Disable in-app update check** | Skips the GitHub-hosted latest-version check and hides the update-available prompt. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched T2S, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Fix speech engine initialization loop** | Prevents T2S from staying stuck on "Speech engine initializing…" forever. If the speech engine does not finish initializing within T2S's 5-second watchdog plus a 10-second grace period, the stuck engine is torn down and T2S is moved to its normal initialization-failed state instead of hanging. |
| **Fix text rule conflicts** | Applies overlapping custom text rules in a single independent pass: the most specific match wins (longer match first, literal rules before regex rules on equal spans, earlier rule breaks remaining ties), replacements are not re-scanned, duplicate rules run once. Previews conflicts and the result in the rule edit test area, without popup warnings when rules are added. |
| **Number rules** | Shows a 1-based numeric order (1., 2., ...) before every rule in the Speaking text process list: pre-made rules use their position in the pre-made rule list and custom rules use their position in the full custom rule list (matching the rule numbers in the conflict preview), even while the search filter is showing a subset. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove ads** | Removes the AdMob banner ads from the file, text, type-and-speak and dialog screens. |
| **Remove legacy storage permissions** | Removes READ_EXTERNAL_STORAGE and WRITE_EXTERNAL_STORAGE, which are not needed on Android 10+. |
| **Search rules** | Adds a search box to the Speaking text process screen to filter pre-made and custom rules by title, match text or replacement. The search box spans the Custom rules header row, between the section title and the 3-dot menu, as a slim single-line bar without a floating label. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Trust user certificates** | Trusts user-installed certificates for native and WebView traffic so HTTPS traffic can be inspected. |
| **Unlock Pro** | Treats T2S Pro as purchased and disables the Google Play billing checks, unlocking the Pro features and hiding upgrade prompts. |

---

<a id="tdtu-student-tdtueduvnapptdtsinhvien"></a>

## 📦 TDTU Student (tdtu.edu.vn.apptdtsinhvien)

**Supported versions:** `2.0.21`

| Patch | Details |
|---|---|
| **Disable activity telemetry** | Blocks client usage telemetry uploads (ActivityLog/WriteLog) inside libapp.so. Requires a merged APK or arm64-v8a split containing libapp.so. |
| **Disable Impeller renderer** | Forces Flutter to use the Skia rendering backend instead of Impeller Vulkan/GLES to avoid GPU glitches or jank on affected devices. |
| **Disable in-app update prompts** | Suppresses UpgradeAlert Play Store update dialogs inside TDTU Student without spoofing the displayed app version. |
| **Disable Play Store auto-updates** | Prevents Google Play Store from overwriting the patched TDTU Student build while preserving the real version code inside the app. |
| **Fix notification channels** | Replaces placeholder notification channel names/descriptions, routes FCM notifications to the sanitized channel, and registers missing flutter_local_notifications receivers.<br><sub>Options: Notification channel name, Notification channel description, Register missing scheduled notification receivers</sub> |
| **Home screen schedule widgets** | Adds resizable Material 3 Expressive home screen widgets for TDTU classes and exams (Agenda, Month, Today, Week strip, Countdown), each with its own settings and live preview. Includes the Material 3 Expressive UI patch. |
| **Keep screen awake** | Keeps the device screen awake while viewing TDTU Student (useful for schedules, exam rooms, and PDFs) via FLAG_KEEP_SCREEN_ON. |
| **Material 3 Expressive UI** | Replaces the TDTU Student interface with a full native Android Material 3 Expressive redesign (floating pill nav, morphing FAB menu, expressive shapes, spring motion, dynamic/custom palettes, live schedule hero, barcode/QR Student ID wallet pass) with one-tap switch to Classic Flutter UI.<br><sub>Options: Color palette, Theme mode, Expressive spring motion, Start in Expressive UI, API refresh interval</sub> |
| **Patches settings menu** | Adds an in-app Material 3 Expressive TDTU Patches settings sheet (in-app entry, launcher shortcut, Quick Settings tile, or Classic long-press fallback) to configure M3E themes, motion, refresh intervals, keep screen awake, update suppression, and notification channels live.<br><sub>Options: Register Quick Settings tile</sub> |
| **Remove dead permissions and harden privacy** | Strips unused location/phone permissions and FlutterLocationService, disables dead LocationPlugin registration, caps READ_EXTERNAL_STORAGE at SDK 32, disables cloud backup, enforces HTTPS network security config, and cleans up verified unused assets.<br><sub>Options: Trust user-installed CA certificates (WebViews), Remove unreferenced leftover assets</sub> |
| **Unlock screen rotation and multi-window** | Unlocks landscape/auto-rotation and split-screen/freeform multi-window mode for TDTU Student by updating AndroidManifest.xml and making MainActivity.setRequestedOrientation a no-op. |

---

<a id="terabox-comduboxdrive"></a>

## <img src="../.github/assets/apps/com.dubox.drive.png" alt="" width="24" height="24"> TeraBox (com.dubox.drive)

**Supported versions:** `4.32.5`

| Patch | Details |
|---|---|
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user certificates for TLS inspection. |

---

<a id="tv360-comvietteltv360"></a>

## <img src="../.github/assets/apps/com.viettel.tv360.png" alt="" width="24" height="24"> TV360 (com.viettel.tv360)

**Supported versions:** `6.7.4` (Requires Android 7.0+.)

| Patch | Details |
|---|---|
| **Bypass forced updates** | Reports the server's forced-update and update-prompt flags as off so TV360 never blocks on or asks about a newer release. |
| **Bypass PairIP** | Removes the PairIP VM and Play licensing checks so the re-signed app starts without its signature, installer and "Get this app from Play" checks. Restores the VM-extracted lifecycle methods from the startup asset and bakes the captured VM strings into the dex. |
| **Disable analytics / telemetry** | Disables Firebase Analytics, CleverTap and Facebook event logging. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched TV360, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Fix Facebook login** | Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key. |
| **Keep screen awake** | Keeps the screen on while TV360 is open so playback is not interrupted by the display timeout. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove ads** | Removes Wiinvent in-stream video ads, display and overlay banner ads, and welcome video ads. |
| **Remove phone-state and legacy storage permissions** | Removes READ_PHONE_STATE and the legacy external-storage permissions. Some carrier or storage features may be affected on older Android versions. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase and Facebook certificate checks after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and WebView) for TLS inspection. |

---

<a id="tv360-smarttv-android-tv-comvietteltv360tv"></a>

## <img src="../.github/assets/apps/com.viettel.tv360.tv.png" alt="" width="24" height="24"> TV360 SmartTV (Android TV) (com.viettel.tv360.tv)

**Supported versions:** `6.5` (Requires Android 6.0+.)

| Patch | Details |
|---|---|
| **Bypass forced updates** | Reports the server's forced-update and update-prompt flags as off so TV360 SmartTV never blocks on or asks about a newer release. |
| **Disable analytics / telemetry** | Disables Firebase Analytics, Crashlytics and Performance collection, TV360 KPI/API-error log uploads and Bitmovin player analytics while keeping Firebase Cloud Messaging notifications. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched TV360 SmartTV, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove ads** | Removes Wiinvent in-stream pre-roll/mid-roll video ads, the startup welcome video ad and Wiinvent banner ad slots. |
| **Remove legacy storage permissions** | Removes the legacy READ/WRITE_EXTERNAL_STORAGE permissions. Some storage features may be affected on older Android versions. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (OkHttp and WebView) for TLS inspection. |

---

<a id="universal-copy-comcamelcorpuniversalcopy"></a>

## <img src="../.github/assets/apps/com.camel.corp.universalcopy.png" alt="" width="24" height="24"> Universal Copy (com.camel.corp.universalcopy)

**Supported versions:** `8.0.2`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Bypasses the PairIP license check so the repacked app starts without its signature and installer checks. |
| **Remove Internet permission** | Removes the INTERNET permission. Network features and ads will no longer work. |
| **Unlock Plus** | Unlocks Plus. |

---

<a id="vtv-go-for-smart-tv-android-tv-vnvtvvtvgotv"></a>

## <img src="../.github/assets/apps/vn.vtv.vtvgotv.png" alt="" width="24" height="24"> VTV Go for Smart TV (Android TV) (vn.vtv.vtvgotv)

**Supported versions:** `13.01.01`

| Patch | Details |
|---|---|
| **Block product ad banners** | Blocks in-player shopping/product ad overlays and banners. Promotional rows returned by content APIs are not affected. |
| **Bypass client-side plan checks** | Treats the account as subscribed for client-side preview quotas, source gating and premium prompts. Entitlements enforced by the VTV server are unchanged. |
| **Bypass forced updates** | Prevents the remote force-update check from showing soft or blocking update screens. |
| **Disable analytics / telemetry** | Disables the app event tracker, Sentry crash/trace reporting and Firebase Analytics collection while keeping Firebase Cloud Messaging push notifications. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched VTV Go for Smart TV, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove video ads** | Removes the startup video ad and in-player pre-roll/mid-roll ads. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Trust user certificates** | Trusts user-installed certificates for native and WebView traffic so HTTPS traffic can be inspected. |
| **Unlock 1080p quality** | Unlocks the player's FullHD/2K/4K quality options without a premium plan and removes the low-RAM 720p cap. |

---

<a id="vtvgo-vnvtvvtvgo"></a>

## <img src="../.github/assets/apps/vn.vtv.vtvgo.png" alt="" width="24" height="24"> VTVGo (vn.vtv.vtvgo)

**Supported versions:** `13.01.01`

| Patch | Details |
|---|---|
| **Block product ad banners** | Points the product-ad API at a missing endpoint. Ads in content responses are not affected. |
| **Bypass forced updates** | Spoofs the app version reported to VTVGo's force-update check (shows as 99.99.99) so the mandatory-update screen never blocks this build. |
| **Disable analytics / telemetry** | Disables Firebase, Sentry and Facebook analytics and telemetry. |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched VTVGo, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Hide upgrade prompts** | Automatically dismisses premium upgrade sheets, popup dialogs such as event popups, and error popovers. Server-side entitlements are unchanged. |
| **Keep screen awake** | Keeps the screen on while VTVGo is open so playback is not interrupted by the display timeout. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |
| **Remove calendar permissions** | Removes calendar permissions. Programme reminders will no longer work. |
| **Remove phone-state and legacy storage permissions** | Removes READ_PHONE_STATE and the legacy external-storage permissions, which are not needed on Android 12L+. |
| **Remove video ads** | Removes pre-roll, mid-roll and welcome video ads. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Trust user certificates** | Trusts user-installed certificates for native traffic; Flutter keeps its own trust store. |
| **Unlock 1080p quality** | Unlocks the app's FullHD (1080p) quality option without the premium package. |

---

<a id="w3schools-comw3schoolsappprod"></a>

## <img src="../.github/assets/apps/com.w3schools.app.prod.png" alt="" width="24" height="24"> W3Schools (com.w3schools.app.prod)

**Supported versions:** `1.0.12`

| Patch | Details |
|---|---|
| **Allow screen rotation** | Removes the portrait orientation lock on MainActivity in AndroidManifest.xml so W3Schools can rotate to landscape and display its responsive side navigation. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Rotation mode</sub> |
| **AMOLED dark theme** | Replaces dark-mode charcoal surfaces with true #000000 AMOLED black or curated dark palettes (Midnight Navy, Nord, Catppuccin Mocha, Gruvbox Dark) and live-syncs the native status bar color with zero reload. Off by default; enable in Settings -> W3Schools patches.<br><sub>Options: Default dark palette</sub> |
| **Bypass forced updates** | Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -> W3Schools patches. |
| **Clean top bar** | Hides selected stat pills (XP, Streak, and/or Energy) from the top bar and tablet sidebar while keeping remaining pills clickable. Off by default; enable and choose pills in Settings -> W3Schools patches.<br><sub>Options: Hide XP, Hide Streak, Hide Energy</sub> |
| **Code syntax theme** | Overrides lesson, quiz, exam, and duel code-block highlight.js token colors with 5 developer syntax palettes (Dracula, Tokyo Night, One Dark, Monokai, GitHub Dark) and a live 12px-16px code font-size selector. Off by default; enable in Settings -> W3Schools patches.<br><sub>Options: Default syntax palette, Default code font size</sub> |
| **Copy code button** | Adds a one-tap Copy button to lesson and quiz code blocks so snippets copy cleanly on mobile. Can be toggled on/off in Settings -> W3Schools patches. |
| **Custom font** | Overrides W3Schools' --font-pixel and --font-mono CSS variables so headings, buttons, and code blocks can use Clean Sans, JetBrains Mono, System Monospace, or stock OverPixel. Off by default; enable in Settings -> W3Schools patches.<br><sub>Options: UI & heading font, Code & body font</sub> |
| **Custom text size** | Enables Android's native Capacitor TextZoom plugin (85%, 100%, 115%, 130%, or System font size) with live switching. Off by default; enable in Settings -> W3Schools patches. Note: fixed-height pixel buttons may clip at 130%.<br><sub>Options: Text scale</sub> |
| **Customize navigation bar** | Hides selected competitive and promotional navigation items (Code Clash, Weekly Quests, Leaderboard / League, and Certificates) across the bottom tab bar and tablet side navigation. Off by default; enable and choose tabs in Settings -> W3Schools patches.<br><sub>Options: Hide Code Clash & Quests, Hide Leaderboard / League, Hide Certificates (tablet/landscape)</sub> |
| **Default start tab** | Redirects authenticated cold app launches to a chosen start tab (Home, Code Duel, Daily Quests, League, Profile, or Advent) instead of always landing on Home. Unauthenticated welcome/login flow is untouched. Off by default; enable and choose a tab in Settings -> W3Schools patches.<br><sub>Options: Start tab</sub> |
| **Disable Play Store auto-updates** | Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched W3Schools, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). |
| **Disable push notification prompts** | Prevents startup push notification permission prompts, native FCM device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. The native token block is applied at APK build time; prompt and reminder suppression can be toggled in Settings -> W3Schools patches. |
| **Disable tracking and analytics** | Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer harvesting, RevenueCat diagnostic telemetry, and WebView Google Tag Manager while preserving login and billing. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Disable Meta AppEvents & AdServices, Disable RevenueCat diagnostics & events, Disable Google Tag Manager</sub> |
| **Enable developer tools** | Unlocks the hidden Billing Debug and Developer Console screens in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -> W3Schools patches.<br><sub>Options: Phaser map debug overlay</sub> |
| **Enable pinch-to-zoom** | Enables native WebView zoom support in Capacitor and unlocks the HTML viewport meta tag so lessons, code blocks, and quizzes support two-finger pinch-to-zoom. Can be toggled and scaled live in Settings -> W3Schools patches.<br><sub>Options: Max zoom scale</sub> |
| **Fast startup** | Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -> W3Schools patches. |
| **Hide upgrade prompts** | Hides the Explore plans upsell card on Streak, Go unlimited in Code Duel, Unlock quests in Daily Quests, and the Billing row in Settings. Can be toggled on/off in Settings -> W3Schools patches. |
| **High refresh rate** | Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).<br><sub>Options: Refresh rate mode</sub> |
| **Instant dialogue** | Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Off by default; enable in Settings -> W3Schools patches. |
| **Keep screen awake** | Adds WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON in BridgeActivity.onResume so the screen stays awake while reading lessons and code examples. Applied at APK build time (not runtime-toggleable). |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID</sub> |
| **Mute Code Duel music** | Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Off by default; enable in Settings -> W3Schools patches. |
| **Quiz study helper** | Adds Fill answer and Learn why controls across lessons, Weekly Quests, Advent Calendar, checkpoints, and milestones, and remembers seen Code Clash (Battle Area) duel answers for instant highlight and one-tap fill on repeats. Exams are strictly server-graded and Daily Quests is a preview screen. Can be toggled on/off in Settings -> W3Schools patches. |
| **Reduce motion** | Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Off by default; enable in Settings -> W3Schools patches.<br><sub>Options: Instant Lynx map snap</sub> |
| **Remember lesson position** | Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -> W3Schools patches. |
| **Skip completion screens** | Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Off by default; enable in Settings -> W3Schools patches. |
| **Skip onboarding tours** | Suppresses spotlight tours on Home and Advent, map chest intro popups, the Code Duel battle intro modal, and the post-lesson League join interstitial. Can be toggled on/off in Settings -> W3Schools patches.<br><sub>Options: Skip League join screen</sub> |
| **Trust user certificates** | Trusts user-installed certificates for WebView and OkHttp traffic so HTTPS can be inspected. |
| **Unlimited energy** | Bypasses client-side energy consumption, reports full charges, and shows the unlimited energy UI. Can be toggled on/off in Settings -> W3Schools patches. |
| **Unlock curriculum map** | Unlocks sequential lessons, checkpoints, and milestones on the curriculum map and removes overview unlock upsell banners. Can be toggled on/off in Settings -> W3Schools patches. |
| **Unlock Lynx Advent calendar** | Unlocks the 24-door Lynx Advent Calendar tab year-round, unfreezes missed past doors, unlocks future doors so all 24 activities are playable, and enables w3s-advent-dev-date outside dev builds. Off by default; enable in Settings -> W3Schools patches. |
| **W3Schools patches menu** | Adds a "W3Schools patches" menu in Profile -> Settings, matching the app UI, to turn installed runtime patches and sub-options on/off grouped by category, plus Export/Import backup and Debug info.<br><sub>Options: Start with patches enabled, Menu title</sub> |

---

<a id="wedj-compioneerdjwedj"></a>

## <img src="../.github/assets/apps/com.pioneerdj.WeDJ.png" alt="" width="24" height="24"> WeDJ (com.pioneerdj.WeDJ)

**Supported versions:** `1.1.4.5` (Requires Android 13+.)

| Patch | Details |
|---|---|
| **Disable analytics / telemetry** | Stops WeDJ's Mobylog tracker from uploading usage events. |
| **Trust user certificates** | Trusts user-installed certificates for app traffic (HttpURLConnection and WebView) so HTTPS can be inspected. |
| **Unlock unlimited playback** | Unlocks Unlimited Playback and removes the free-version track limit. |

---

<a id="wifi-map-iowifimapwifimap"></a>

## <img src="../.github/assets/apps/io.wifimap.wifimap.png" alt="" width="24" height="24"> WiFi Map (io.wifimap.wifimap)

**Supported versions:** `8.6.83`

| Patch | Details |
|---|---|
| **Block DexProtector telemetry** | Points the DexProtector crash-report and AMDB endpoints in libalice.so at an unresolvable host. |
| **Bypass DexProtector native integrity checks** | Rewrites libdexprotector.so (arm64-v8a, armeabi-v7a, x86_64) so the DexProtector runtime engine accepts a re-signed/repacked APK. |
| **Bypass signature check** | Skips the Java signing-certificate check in the DexProtector application stub. |
| **Bypass SSL pinning** | Bypasses certificate pinning and trusts user certificates for TLS inspection. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and install-referrer permissions. |

---

<a id="wifi-master-comhalowifikeywifilocating"></a>

## <img src="../.github/assets/apps/com.halo.wifikey.wifilocating.png" alt="" width="24" height="24"> WiFi Master (com.halo.wifikey.wifilocating)

**Supported versions:** `5.6.11`

| Patch | Details |
|---|---|
| **Block installed-app list upload** | Stops the background task that enumerates installed packages, hashes them and uploads the inventory through analytics event 005022. |
| **Block Wi-Fi password upload** | Stops ShareApTask from sending the connected access point and its password to the app's cloud share endpoint. |
| **Bypass signature check** | Skips the signature check that closes the repacked app on startup and feeds the native request crypto the original signing certificate so Wi-Fi hotspot key queries keep working in re-signed builds. |
| **Bypass SSL pinning** | Bypasses OkHttp certificate pinning, trusts user-installed certificates and auto-proceeds on WebView SSL errors for TLS inspection. |
| **Disable ad SDK components** | Removes AppLovin, Google Ads, Pangle, Meta Audience Network, FairBid/Fyber, InMobi, Mintegral and Vungle manifest components, metadata and ad-ID permissions, skips FairBid mediation startup so the bundled ad SDKs do not initialize at runtime, and makes the app's ad request engines fail fast instead of crashing on the unstarted SDKs. |
| **Disable analytics / telemetry** | Disables the app's analytics agent and Firebase data collection. |
| **Disable background daemon** | Stops the native keep-alive daemon, the persistent foreground service process, JobScheduler content jobs, Firebase job registration and the background account sync that keep the app process alive, and cancels any of those jobs left behind by an earlier installation. |
| **Disable in-app update check** | Skips the Play Core update check and update prompts on startup, including the AppUpdateManager listener registration and the onResume/Latest Version update-info calls. |
| **Disable push notifications** | Drops incoming Firebase push messages, token refreshes and local random push scheduling. |
| **Follow system dark mode** | Lets the app follow the system dark mode setting: forces the AppCompat night mode to FOLLOW_SYSTEM, swaps the Compose Material and extended colour schemes to dark palettes and recolours native views, custom backgrounds and dialog windows while dark mode is enabled (restoring the stock light colours when the system switches back). |
| **Harden exported components** | Marks exported activities, services, receivers and providers other than the launcher activity as not exported. |
| **Hide root status** | Reports the device as not rooted, skipping su binary detection sent in analytics and server parameters. |
| **MicroG-RE support** | Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Remove ads** | Removes splash, interstitial, banner and native ads, including ads triggered from WebView pages. |
| **Save Wi-Fi passwords to system settings** | After a successful connection, offers Android's add-network prompt (at most once per credential every 30 days) so the Wi-Fi password is stored in the system saved-network list and can be viewed or shared from Android Settings. If the connection completes while the app is in the background, the offer waits and opens the next time the app is in the foreground. Requires Android 11+ for the system prompt; WPA2/WPA3 networks only. |
| **Skip foreground splash screen** | Skips the hot foreground splash activity that shows ads when returning to the app. |
| **Skip rating and in-app review prompts** | Suppresses the automatic Play Store rating / in-app review prompt after connecting. |
| **Spoof device identifiers** | Returns constant Android ID, Wi-Fi MAC, IMEI and empty cell tower identifiers to the app and its analytics requests. |
| **Spoof Firebase signing certificate** | Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so Firebase registration and Google Sign-In keep working.<br><sub>Options: Original Firebase SHA-1</sub> |
| **Spoof purchase success** | Reports a successful purchase to the WebView pay page without going through Google Play billing. The entitlement is verified by the app's server, so VIP access may not persist between launches. |

---

<a id="zalo-comzingzalo"></a>

## <img src="../.github/assets/apps/com.zing.zalo.png" alt="" width="24" height="24"> Zalo (com.zing.zalo)

**Supported versions:** `26.12.02.r1`

| Patch | Details |
|---|---|
| **Bypass signature check** | Bypasses Zalo's native APK signature check in libnative_utils.so (arm64-v8a, armeabi-v7a) so re-signed/repacked builds start without reporting apk_tampered or exiting. |
| **Disable analytics / telemetry** | Disables Firebase Analytics, Crashlytics, Performance and Sessions collection and removes the measurement/session services while keeping Firebase Messaging (FCM) for push. |
| **Disable force update** | Prevents the server force_ver check from showing the blocking update dialog by making MainTabView.m5(5) return no dialog. |
| **Disable root detection** | Reports the device as not rooted so rooted devices skip the rooted prompt and the ROOTED/jailbroken analytics flags. |
| **Remove ad ID permissions** | Removes advertising ID, ad-services and Play install-referrer permissions. |

---

## Universal

| Patch | Details |
|---|---|
| **Bypass PairIP (universal)** | Universal PairIP bypass: stubs Play licensing, signature and VM checks, restores the VM-extracted bridge methods from the embedded startup dex and bakes the captured VM strings. Opt-in; app-specific Bypass PairIP patches are preferred for supported apps. |
