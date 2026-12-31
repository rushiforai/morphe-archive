# Patch QA checklist

Patch sources at `b1be51c` — 343 patches, 357 app/patch cases across 22 apps.

### 1.1.1.1

`com.cloudflare.onedotonedotonedotone` · 6.38.12 · 17 cases

- [x] **Bypass manage-devices gate** — Forces all RolePermissions flags true so parent-device management actions stay enabled.
- [x] **Bypass SNI censorship** — Rewrites the MASQUE TLS SNI hostnames in libwarp_mobile.so to a frontable Cloudflare hostname so WARP can pass SNI filtering, and adds a Custom SNI row in WARP Settings > Advanced to override the hostname at runtime. Pinned gateway certificate checks stay intact.
- [x] **Custom DNS resolver host** — Routes DoH and DoT queries to custom resolver hostnames instead of the Cloudflare resolver address provider.
- [x] **Disable analytics / telemetry** — Disables Cloudflare analytics and Firebase event logging.
- [x] **Disable crash reporting** — Skips the Crashlytics block in the uncaught exception wrapper and no-ops the Zendesk support entry points.
- [x] **Disable SSL pinning** — Bypasses OkHttp certificate pinning for TLS inspection.
- [x] **Disable update nag** — Neutralizes AppUpdateManager entry points that register Play update listeners and show update prompts.
- [x] **Endpoint overrides** — Overrides the WARP, DoH and API endpoints via AppConfiguration and rewrites the hardcoded API base URLs.
- [x] **Force Families block type** — Sets the initial 1.1.1.1 Families block type (none/malware/malware+adult) when no preference is stored, while leaving the DNS settings option switchable.
- [x] **Hide upsell and referral UI** — Hides WARP+ subscribe, invite and refer-friend buttons in the WARP drawer fragments while keeping the DNS mode switch intact.
- [x] **Managed device posture bypass** — Bypasses the terms/managed-device tunnel enable policy gate and reports always_on/switch_locked false for device state requests.
- [x] **Post-quantum toggle** — Forces the AppConfiguration postQuantum field to the selected PostQuantumSupport value.
- [x] **Quiet VPN notification** — Lowers the VpnService notification channel importance from high (2) to low (1) so the persistent notification stays quiet.
- [x] **Spoof WARP+ unlimited UI** — Shows every account as WARP+ unlimited.
- [x] **Tunnel protocol picker** — Exposes the tunnel protocol picker to every account and forces the selected protocol (WireGuard/MASQUE) in AppConfiguration.
- [ ] **Turn-off action** — Adds a Turn-off action row in 1.1.1.1 Settings > Advanced to choose what happens when the VPN is switched off. Choosing Pause for 15 minutes, Pause for 1 hour, Switch to DNS only mode or Until I turn it back on skips the pause dialog and applies that action directly; Ask every time keeps the stock dialog.
- [x] **Unlock managed connection modes** — Clears the managed/administrator lock fields on AppConfiguration so modes and settings stay editable.

### Azota Student

`azt.azt` · 9.7.3, 9.7.2 · 6 cases

- [x] **Allow screenshots** — Allows taking screenshots and recording the screen in Azota Student by disabling FLAG_SECURE and screen-capture detection callbacks.
- [x] **Fix Firebase API key** — Restores Google Sign-In on Azota Student 9.7.3, whose published APK ships the redacted placeholder "***REMOVED***" instead of the Firebase API key: replaces that placeholder with the real project key when Firebase Auth builds its ?key= request URL. **PASS:** stock Play 9.7.3 patched only with this patch (`m8.l` gets the `***REMOVED***` → project-key check) signs in through MicroG-RE: `verifyAssertion?key=AIzaSyCW…juw` and `getAccountInfo` return HTTP 200, home opens signed in as Ruiz Kevin; 9.7.2 does not hit the placeholder and is unchanged.
- [x] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [x] **Patches settings** — Adds an in-app Patches Settings screen inside Azota Student's settings to toggle runtime patches, clear exam logs, switch UI language, and view build-time patch status and credits.
- [ ] **Remove app-leave watcher** — Prevents Azota Student from detecting when you leave the app, switch apps, lose window focus, or reopen after background termination.
- [x] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so Firebase Auth, FCM, and Remote Config keep working.

### Claude

`com.anthropic.claude` · 1.261228.19 · 12 cases

- [ ] **Allow screenshots** — Allows screenshots/screen recording and shows Claude in the recents preview instead of blanking it with a secure window. Also stops the app from registering screen-capture detection callbacks.
- [ ] **Bypass forced updates** — Prevents the server-mandated update screen from blocking this build.
- [ ] **Bypass TLS exposure check** — Stops withholding sandbox WebViews and diverting traffic to OkHttp when the leaked-CA probe considers this device exposed.
- [ ] **Disable Play prompts** — Stops the flexible in-app update prompt and the Play in-app review prompt from appearing.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Claude, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Disable telemetry** — Disables Sentry crash reporting, Datadog RUM and Anthropic's internal event queue (analytics and feature-flag exposure logging).
- [ ] **Enable internal settings** — Shows the internal settings bubble, unlocking the built-in GrowthBook override editor, endpoint selection and debug toggles. Server-backed tools may still require an employee account.
- [ ] **Fake clean Sift device signals** — Reports clean values for Sift's device-properties model (no root evidence, release build tags) while keeping the real device identity in Sift events.
- [ ] **Force OkHttp engine** — Skips the Cronet engine and uses OkHttp for all traffic, so user certificates from the network security config are honoured. Trade-off: no QUIC/Cronet benefits on connections that used it.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [ ] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so push registration and Google Sign-In keep working.
- [ ] **Trust user certificates** — Trusts user-added certificates for TLS inspection. If app traffic still bypasses the proxy, enable the Force OkHttp engine patch as well.

### EZVIZ

`com.ezviz` · 7.6.13.1224, 7.6.12.1208, 7.6.11.1125 · 11 cases

- [ ] **Block firmware upgrade prompts** — Blocks device firmware upgrade dialogs and the automatic firmware download service.
- [ ] **Bypass signature check** — Skips the signature check that closes the repacked app on startup.
- [ ] **Bypass SSL pinning** — Bypasses certificate pinning and trusts user-installed certificates for TLS inspection.
- [ ] **Disable app update prompt** — Disables in-app update checks, upgrade tips and the update dialog.
- [ ] **Disable telemetry & analytics** — Disables EZVIZ DCLOG, SensorsData analytics and mobile stat uploads.
- [ ] **Hide Mall tab** — Hides the Mall tab from the bottom navigation bar.
- [ ] **Hide promos & upsells** — Blocks value-add popups, cloud trial prompts and the app rating dialog.
- [ ] **Hide ShortPlay tab** — Hides the ShortPlay tab from the bottom navigation bar.
- [ ] **Remove ads** — Removes banner, splash, app-open, reward video ads and the offer wall.
- [ ] **Remove video watermark (experimental)** — No-ops the player watermark setters and reports the watermark flag as off. Native-rendered watermarks may remain.
- [ ] **Suppress battery optimization prompt** — Reports battery optimization as already disabled and skips the system exemption prompt.

### G Navigation

`com.gnavigation.mobile` · 3.2 · 12 cases

- [ ] **Bypass PairIP** — Disables PairIP license verification and the "Get this app from Play" dialog so re-signed builds start without Google Play checks.
- [ ] **De-Googled Maps support** — Points G Navigation at the de-Googled Google Maps clone instead of stock Google Maps: install detection, the navigation deep link and launch intent, notification reading and Maps icon lookups all target the selected clone package, and the clone is added to the manifest queries so package visibility checks can see it. Requires that clone to be installed (stock Google Maps may be disabled or absent). Leave off to keep using stock Google Maps.
- [ ] **Disable app & watch update prompts** — Suppresses in-app update dialogs, outdated watch update popups, and automatic background watch update checks while keeping manual watch update checks working.
- [ ] **Disable signature & license verification** — Disables APK signing certificate verification, spoofs the release certificate for Xiaomi watch RPK/BLE and Huawei Wear Engine checks, routes Xiaomi watch communication via Direct BLE/SPP when a direct pairing profile exists, and pairs GT/FIT Huawei watches through the HarmonyOS Next watch app.
- [ ] **Disable telemetry & traffic traces** — Disables passive traffic sample collection and trace uploads without affecting Firebase Messaging or local crash logs.
- [ ] **Fallback to OSRM when routing returns 401** — Routes calculations through public OpenStreetMap OSRM when G Navigation's routing gateway rejects a route request with HTTP 401 (for example after a single-device sign-out or an unverified session), so initial route calculation and Recalculate route still work.
- [ ] **Ignore single-device forced sign-out** — Prevents forced sign-out banners and local session wipes when using the same account across multiple devices.
- [ ] **MicroG-RE support** — Redirects Google Play Services, Firebase Cloud Messaging, and AndroidX Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [ ] **Navigation & UX tweaks** — Optional navigation and UX tweaks: preserve unpaved road routing preference, auto-accept privacy consent checks, and force both road sign display sources.
- [ ] **Unlock G Navigation Premium** — Unlocks all client-side premium features (phone & watch navigation, route preview, voice reply, voice notes, account sync, and Zepp tickets) and preserves entitlement across restarts and sign-outs.
- [ ] **Unlock Huawei Health host** — Allows modded or alternate-signed Huawei Health hosts for voice reply, watch language compatibility, and notification integration while preserving package-name and installation checks.
- [ ] **Unlock Mi Fitness host & watch models** — Allows modded or alternate-signed Mi Fitness hosts, removes the Xiaomi/Redmi watch model blocklist, and optionally defaults hidden Mi Fitness tools to enabled.

### HTTP Sniffer

`com.anetcapture.mock` · 3.1.2-ad_mob · 7 cases

- [x] **Bypass PairIP** — Bypasses the PairIP license check and security-check dialog so the repacked app starts without its signature and installer checks.
- [x] **Disable ads** — Blocks banner, interstitial and rewarded ads and stops ad requests.
- [x] **Extra panel** — Adds an HTTP Sniffer Extra panel (More-page row and httpsniffer://extra/open deep link) with runtime switches for ads, pro features, AI Professional and themes.
- [x] **Remove feature restrictions** — Unlocks pro-only features such as request forwarding, cURL copy, bulk domain rules and decrypt tools.
- [x] **Unlock AI Professional** — Grants the AI assistant the Professional tier entitlement.
- [x] **Unlock themes** — Unlocks all theme colors and removes theme purchase prompts.
- [x] **Unlock VIP** — Unlocks permanent VIP, removes ads and upgrade prompts.

### Locket Widget

`com.locket.Locket` · 2.6.2 · 156 cases

- [x] **Account data export** — Enables Locket's built-in account data export in Privacy settings. Applies after restart. **PASS:** Profile > Privacy and Data shows the "Request an archive of your data" row.
- [ ] **Account switcher** — Adds an Accounts screen to Locket Extra and the Danger Zone of the profile menu to log in to, create, switch and remove Locket accounts on one phone. Each account keeps its own login and local data. Switching restarts Locket.
- [x] **All History share destinations** — Offers every share destination (WhatsApp, Telegram, Messenger, Line, KakaoTalk, Zalo, Instagram and more) when sharing from History. Applies after restart. **PASS:** Remote Config snapshot (Locket Extra > Remote Config Explorer) applied android_history_share_config with 10 destinations + link and expanded prominent_find_friends_link_types; History > Photo options > Other apps opens the system share chooser.
- [x] **Allow multi-window mode** — Enables split-screen and pop-up/freeform windows for Locket by marking the app resizeable in AndroidManifest.xml, removing MainActivity's aspect-ratio caps, and handling resize and density configuration changes without restarting the activity. Keeps MainActivity in portrait by default while allowing split-screen/pop-up resizing (switch Orientation to follow system Auto-Rotate if you want landscape). Camera layouts may look cramped in very small windows. Applied at APK build time (not runtime-toggleable). **PASS:** Extra-patched build (155 patches): manifest MainActivity resizeableActivity=true (0xffffffff), screenOrientation=1, configChanges=0x40001d80.
- [ ] **Always-on flash (hold icon)** — Hold the viewfinder flash icon to latch continuous rear CameraX LED torch or front-camera 100% screen brightness boost, with 1-tap off and automatic safety cleanup on review, camera flip, leaving camera, or backgrounding.
- [ ] **App biometric lock** — Locks Locket behind fingerprint, face, or device PIN after a timeout in the background. Off by default; enable it in Locket Extra.
- [x] **App icon picker** — Restores the native app-icon picker entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Profile menu shows the "Choose app icon" row.
- [x] **Auto-save sent moments** — Copies every photo moment you send into DCIM/Locket. Controlled by a Locket Extra switch (off by default). **PASS:** Extra-patched build: Extra toggle locket_extra_auto_save_sent=true; after sending a moment copies appear in /sdcard/DCIM/Locket/<uuid>-<suffix>.webp (8d0584de….webp 2114 B, b64f660f….webp 2084 B).
- [x] **Battery caption** — Adds a battery level caption card, and {battery} for custom captions. **PASS:** Captions sheet shows the battery caption card "🔋 100%".
- [ ] **Bypass Play Integrity** — Skips the doomed Play Integrity exchange on modified builds by answering App Check token requests with the placeholder token, and resolves friendship status through fetchUserV2 when no App Check token is available. Server-enforced endpoints such as sending friend requests still require a valid verdict.
- [ ] **Bypass Play Integrity for username search** — When App Check is unavailable, resolves username search through Locket's public profile page and fetchUserV2 instead of the gated search callable. Search results still appear on modified builds; adding the friend still uses the normal App Check protected endpoint.
- [x] **Bypass reCAPTCHA gates** — Skips client-side reCAPTCHA for signup, friend requests, group membership, username actions and account export. Server-side verification may still apply. Applies after restart. **PASS:** Remote Config snapshot applied android_recaptcha_disabled_actions = [signup, send_friend_request, group_membership, validate_username, claim_username, suggest_usernames, request_user_data_export].
- [x] **Bypass SSL pinning** — Trusts user certificates and disables OkHttp certificate pinning for TLS inspection. **PASS:** Extra-patched build: res/xml/network_security_config.xml base-config trust-anchors system+user with overridePins=true.
- [x] **Camera brightness boost** — Raises screen brightness to full while Locket is open (selfie fill-light / QR helper). A Locket Extra switch controls it. **PASS:** Extra toggle sets window sbrt=1.0 (dumpsys window), pref locket_extra_camera_brightness_boost=true.
- [x] **Camera grid overlay** — Draws a rule-of-thirds composition grid over the camera viewfinder. A Locket Extra switch controls it. **PASS:** Extra default on; viewfinder drawer Grid toggle draws rule-of-thirds lines over the preview that are not in the captured review photo.
- [x] **Camera level line** — Shows a thin horizon line that turns yellow when the phone is level. It is never in the photo. **PASS:** Yellow horizon line drawn over the preview and absent from the captured review photo.
- [x] **Camera orientation rotation** — Rotates camera controls and captured photo orientation when holding the phone sideways while keeping the screen in portrait. Applies after restart. **PASS:** Remote Config snapshot applied android_orientation_rotation_enabled = true (Extra switch on, config-only patch).
- [x] **Camera roll access** — Restores the native camera-roll feature entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Choose photo opens the Android Photo Picker and imports the picked photo into review ("Imported photo"); camera_roll gate enabled in feature_gates snapshot.
- [x] **Camera Styles** — Adds film, digital, instant and specialty camera effects (including a live Fisheye preview warp), picked from the small button in the preview's bottom-left corner or Locket Extra. Preview framing on front/rear cameras still needs on-device verification. **PASS:** Extra enables the bottom-left "Camera style: Digicam" button; style sheet lists 12 presets; picking Digicam stores locket_extra_camera_film_style=digicam and applies the green grade to the captured photo.
- [x] **Camera theme** — Restores the native camera-theme entitlement, separate from custom film styles. Locket Extra provides an independent switch. Applies after restart. **PASS:** Profile menu shows "Choose camera theme"; Extra Camera theme switch on (RESTART).
- [x] **Camera timer** — Arms a 3s, 5s, or 10s self-timer from the viewfinder drawer or Locket Extra. Tapping the main shutter starts a cancellable countdown before capturing. Controlled by a Locket Extra switch (off by default). **PASS:** Drawer Timer 3s: shutter shows countdown ring with Cancel, then single capture reaches review.
- [x] **Camera zoom picker** — Shows Locket's native Compose camera zoom button on every device. Tapping it cycles through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera reports), wrapping back to the first ratio after the highest; pinch-to-zoom still works continuously. **PASS:** Rear emulated camera zoom button cycles 1x→2x→3x→1x.
- [ ] **Cap camera photo resolution** — Caps Locket's default camera photo output at 1440x1920 instead of the sensor's full resolution. An explicit camera-config resolution still wins.
- [x] **Chat long-press preview** — Hold on a conversation in the Chat list to read its latest message in a popup without opening the chat or marking it as seen. **PASS:** Long-press a chat row opens "Chat Preview — em bé mùa đông" with @username · UID, last message, date, Status: Read and Pin to top/Close; chat not opened.
- [x] **Clamp camera zoom to hardware range** — Clamps every camera zoom request to the active lens's reported minimum and maximum so an out-of-range level cannot freeze the preview. **PASS:** Emulated camera range 1.0–3.0; cycling never exceeded 3x.
- [x] **Clone app** — Install Locket alongside the original with separate app data. Use a unique package name for each clone. Some sign-in methods and app links may not work. **PASS:** Patched exclusively Clone app (package com.locket.Locket.morphe, label "Locket Clone"); rebuilt splits with that package + versionCode 688; installed alongside com.locket.Locket, launched the clone to its own signed-out welcome screen with separate dataDir /data/user/0/com.locket.Locket.morphe.
- [x] **Compact camera layout for cover screens** — Adapts the camera screen to short cover-screen viewports: the preview moves to the left and the capture buttons stack in a side rail so they stay on-screen. Tall screens are unchanged. **PASS:** with `wm size 1080x1400` (aspect 1.30 → cover viewport) + relaunch the camera renders the cover layout: preview left at ~75% width with rounded-rect clip, right side rail stacking thumbnail, shutter and flip vertically, dock hidden (cover_on.png).
- [x] **Config editor** — Lets you toggle and edit any hidden feature-config (Remote Config) value inside Locket Extra → Debug. Your overrides are applied on top of all other toggles and take effect after restart; with none set, stock values are used. **PASS:** Locket Extra "Edit hidden config" dialog lists snapshot keys/values with Search and Add key (stock values, no overrides).
- [x] **Crop & rotate photos** — Adds a Crop button to the photo review screen with rotate and straighten. **PASS:** Review Crop opens native editor (0°, Straighten, Cancel/Rotate/Done); Rotate turns the photo 90° and Done applies it to the review photo.
- [x] **Custom captions studio** — Adds a Custom Captions Studio in Locket Extra to design up to 16 custom emoji and 2/3-stop gradient caption cards merged into the caption picker. **PASS:** Added card "✨ QATest" (Sunset preset): count 0/16→1/16 and card appears under Captions > ⭐ Custom.
- [x] **Custom font** — Replaces Locket's text with a system font or imported .ttf/.otf font file chosen in Locket Extra. Keeps Proxima Soft until you pick a font; applies after restart. **PASS:** setting locket_extra_custom_font="serif" + restart re-renders all Locket text in the chosen typeface (profile sheet, menu rows) instead of Proxima Soft (font_serif_profile.png).
- [x] **Custom friend nicknames** — Lets you set custom display nicknames for friends in Locket Extra. **PASS:** Extra > Custom friend nicknames > Edit dialog saves locket_extra_friend_nicknames JSON; Friends sheet shows "EmBe" instead of "em bé mùa đông" when keyed by the friend name (UID/display name).
- [ ] **Custom home screen widget** — Hides captions, sender avatar, badges/streak, or decorative frames on the home-screen widget, and optionally adds a frosted privacy blur. Configure in Locket Extra.
- [x] **Custom quick reactions** — Replaces the quick-reaction row with your own emojis, chosen in Locket Extra. Applies after restart. **PASS:** Extra toggle locket_extra_custom_quick_reactions_enabled=true + list "😀 😃 😄 😁 😆": chat message reaction row renders 😀 😃 😄 😁 😆 instead of stock 💛 🔥 😍 (reactions_custom2.png).
- [x] **Custom Theme Studio** — Native palette editor with saved palettes, native window gradients/fades and selected Compose colors. Not whole-app/server theming. Opt in from Theme Studio; recomposition/restart may be needed. Other stock native controls stay original. **PASS:** Extra "Custom Theme Studio" opens the palette editor (Design/Effects/Library, Use custom theme switch, Background/Surface/Text/Accent/Button colours); enabling stores custom_theme_studio_state_v1 enabled=true and the Friends sheet background switches from dark gray to the custom gold palette (theme_friends.png).
- [x] **Custom widget frames** — Restores the native widget-frame entitlement, separate from custom widget rendering. Locket Extra provides an independent switch. Applies after restart. **PASS:** Profile menu shows the "Edit widget frame" row.
- [x] **Data saver** — Lowers outgoing upload thumbnail size and quality to save mobile data (overrides HQ Thumbnails while on). Applies after restart. Toggleable in Locket Extra. **PASS:** Extra toggle locket_extra_data_saver=true + restart: Remote Config snapshot (Locket Extra > Remote Config Explorer) shows android_upload_thumbnail_image_size 1020→480, android_upload_thumbnail_image_quality 0.8→0.55, android_upload_use_webp_thumbnail=true.
- [x] **Default quick reaction** — Chooses which emoji appears first in the quick-reaction row. Applies after restart. **PASS:** Extra pref locket_extra_default_reaction=😄: chat quick-reaction row starts with 😄 then 💛 🔥 (reactions_default.png).
- [x] **Default to back camera** — Starts the camera with the rear lens when Locket opens. A Locket Extra switch can start with the front camera instead. **PASS:** Remote Config snapshot applied android_back_camera = true; camera opens camera ID 0 (rear) on launch.
- [x] **Disable all telemetry** — Disables Amplitude, AppsFlyer and Sentry telemetry. The Locket Extra switch can turn Amplitude and AppsFlyer back on; Sentry auto-start stays off while this patch is applied. **PASS:** Remote Config snapshot: amplitude_session_tracking=false, firestore_amplitude_logging=0; no Amplitude/AppsFlyer/Sentry log lines on cold launch.
- [x] **Disable daily reminders** — Stops Locket's scheduled daily reminder notifications. Applies after restart. **PASS:** Remote Config snapshot applied daily_reminder_config = '' (empty).
- [x] **Disable haptic feedback** — Turns off vibration feedback on taps and gestures in Locket. A Locket Extra switch controls it. **PASS:** Extra toggle locket_extra_disable_haptics=true (LIVE).
- [x] **Disable History ads** — Forces Locket's History feed ads off. A Locket Extra switch can allow them again. **PASS:** History feed scrolled through all items with no sponsored/ad cards.
- [x] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable). **PASS:** Build-time: updates-only build manifest versionCode=2147483647 (0x7fffffff) while versionName 2.6.2, with the in-app genuine-versionCode spoof helper compiled into the DEX.
- [x] **Disable store review prompts** — Stops Locket asking you to review it on the Play Store. Applies after restart. **PASS:** Remote Config snapshot applied android_store_review_send = 0.
- [ ] **Double-tap a Locket to like** — Double-tap a friend's Locket in History to send a yellow heart.
- [ ] **Double-tap widget to like** — Double-tap the photo on the home-screen widget to send a yellow heart without opening Locket. A single tap opens Locket about 0.3 seconds later. A Locket Extra switch controls it.
- [ ] **Dual camera** — Adds a viewfinder tool that takes one photo with the back and front cameras, with a small picture you can move or swap. Photos only.
- [x] **Enable unsend message** — Shows Undo Send for your own chat messages within Locket's 24-hour window. A Locket Extra switch can turn it off. Experimental: the server must accept the unsend. **PASS:** Remote Config snapshot applied android_unsend_message_enabled = true.
- [x] **Extended zoom tap stops** — Cycles the viewfinder zoom button live through extended zoom tap stops (default 0.5, 1, 2, 3), configurable in Locket Extra. **PASS:** Locket Extra shows "Extended zoom tap stops" (LIVE) with cycle "0.5× · 1× · 2× · 3×"; tapping the viewfinder zoom pill cycled 1x→2x→3x→1x on the emulated rear camera (0.5x clamped to reported min 1.0).
- [x] **Extra caption presets** — Adds decorative caption cards with emoji, gradient colours and text colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker. **PASS:** Captions > ✨ Ideas lists Fit check, Coffee run, On my way, Weekend, Good vibes, Photo dump, Sunset, Late night.
- [x] **Faster camera shutter** — Adds a Locket Extra switch between fast preview-frame capture and a full photo. The switch overrides Remote Config camera flags; fast capture may miss focus/exposure and loses HDR or low-light quality. **PASS:** Extra toggle locket_extra_fast_camera: default true → Remote Config snapshot android_full_capture=false (fast preview-frame capture); switch off + restart → android_full_capture=true (full photo).
- [ ] **Faster photo fallback** — Uses speed-first capture and a Locket Extra JPEG-quality setting when Locket's camera config omits the photo tuning, so its validation fallback does not run the slower balanced pipeline.
- [ ] **Fit photos uncropped** — Optional toggle that keeps full portrait/landscape gallery photos inside a 1:1 blurred backdrop instead of the forced square centre-crop when sending a Moment.
- [ ] **Fix history swipe stall** — Fixes rapid upward swipes in History stalling or stopping by disabling overscroll stretch on the outer Camera/History pager, tightening settle springs (815.67f on the outer pager, 1500f critically damped on the History pager), raising the nested-scroll pre-fling deadzone, and letting mid-settle catches pass through without freezing momentum.
- [ ] **Fix reactions in History** — Adds the from_memory flag to reactions sent from History so they register for the recipient.
- [ ] **Flashlight toggle** — Keeps the LED torch on while the camera is open. Controlled by a Locket Extra switch (off by default).
- [ ] **Force-silent shutter** — Silences the camera shutter sound, including regions where Android forces the click (for example Japan and Korea).
- [x] **Fresher friend & profile cache** — Refreshes friends and profiles in 1 hour instead of 1-7 days. Applies after restart. **PASS:** Remote Config snapshot applied android_friends_cache_threshold_ms 7200000→3600000 and android_profile_cache_max_stale_ms 86400000.
- [x] **Friend last locket timestamp** — Tracks and displays the date and relative time ago of your friends' latest Lockets. **PASS:** Extra wrote locket_extra_friend_last_send with all 3 friends' timestamps on launch (FmOI…, ZeKh44… em bé mùa đông, vzflw… Bi An).
- [x] **Friend list username, UID & user info** — Shows each friend's username and UID on a second line in the friend list. Tap a friend to copy it, or long-press for full user info. **PASS:** Friends sheet shows "@username - UID:…" under each friend; User info dialog shows Username/UID/Celebrity/Avatar with Copy UID and Copy @user.
- [ ] **Friends-of-friends suggestions** — Shows people your friends know in the friends list so you can add new friends. Applies after restart.
- [ ] **Front flash color** — Lets you choose the color of the screen light used as flash by the front camera. Off by default, which keeps Locket's white.
- [x] **Full-res avatar viewer & save** — Long-press any profile avatar to preview it in full resolution, save it to Pictures/Locket, or copy its URL. Toggleable in Locket Extra. **PASS:** long-press avatar "em bé mùa đông" in the Chat list → "Profile Picture" sheet (320 × 320 • 22 KB) with "Save to Gallery" and "Copy URL" (av_dialog.xml, now3.png); "Save to Gallery" wrote /sdcard/Pictures/Locket/Locket_Avatar_1798636079657.webp (22,694 B) (av_saved.png).
- [ ] **Ghost mode for chat** — Stops Locket from telling the other person that you read their chat messages, with a live manual Mark-as-Read eye button in the Chat header. Off by default; enable it in Locket Extra. Takes effect immediately. **FAIL (L117):** with the toggle LIVE and Show Mark icon LIVE, the chat header never shows the Mark-as-Read eye button (no `LocketGhostMode$ChatEyeButton` view in the hierarchy); see docs/PATCH_QA_BUGS.md#L117.
- [x] **Ghost mode for Lockets** — Stops Locket from reporting that you viewed a friend's Locket, with a live manual Mark-as-Viewed eye button in the History pill. Off by default; enable it in Locket Extra. Takes effect immediately. **PASS:** Extra toggle locket_extra_ghost_lockets=true; friend post in History shows the eye Mark-as-Viewed icon and tapping it toggles the crossed-eye state.
- [x] **Gold colour** — Changes the Gold theme accent to another colour from Locket's own palette. Choose the colour in Locket Extra. Applies after restart. **PASS:** Extra pref locket_extra_gold_color=#19F1FF (Cyan, applies after restart): Friends sheet Gold accents (friend avatar rings, QR Code icon, streak heart badge) render cyan #19F1FF instead of yellow (oled_friends.png).
- [x] **Groups heartbeat (data saver)** — Sets the Groups websocket heartbeat to 5 minutes instead of 30 seconds, saving data and battery. Applies after restart. **PASS:** Remote Config snapshot applied websocket_groups_heartbeat_interval 30→300.
- [x] **Hide birthday prompt** — Stops the automatic "When is your birthday?" bottom sheet on app launch while keeping manual birthday editing in Profile. **PASS:** Remote Config snapshot applied birthday_feature_config prompt_interval = null (show_frame true).
- [x] **Hide email & phone in settings** — Masks your display name, email address, and phone number on the stock settings screen with placeholder bullets. Controlled by a Locket Extra switch (off by default). **PASS:** Extra toggle locket_extra_hide_account_details=true (LIVE): profile sheet header name changed from "cakhia toidi" to "••••••" (prof_scrolled dump).
- [x] **Hide Gold subscribe button** — Hides the Subscribe-to-Gold button in menus. Applies after restart. **PASS:** Remote Config snapshot applied android_subscribe_gold_button_enabled true→false.
- [x] **Hide Locket in recents** — Adds a Privacy switch to hide Locket from the recents/overview screen. **PASS:** Extra toggle locket_extra_hide_from_recents=true; detailed log "LocketHideFromRecents: Exclude task 55 from recents=true"; after Home then Overview the recents screen no longer shows Locket (recents4.png).
- [x] **Hide rewarded referral popups** — Stops rewarded-referral popups from appearing. Applies after restart. **PASS:** Remote Config snapshot applied rewarded_referrals_popup_config = ''.
- [x] **Hide tips & discovery popups** — Hides caption tips, the username tip, QR discovery tooltips and feature-discovery popups. Applies after restart. **PASS:** Remote Config snapshot applied caption_interaction_tips_enabled=false, android_username_tip_enabled=false, android_qr_code_discovery_tooltips_enabled=false, feature_discovery_popup_config=''.
- [x] **Hide UI clutter & prompts** — Hides Gold upsell prompts and History friend-suggestion cards. **PASS:** Remote Config snapshot applied android_history_friend_card_enabled true→false and android_upsell_features {}.
- [x] **High refresh rate (120Hz)** — Uses the highest display refresh rate while Locket is open. A Locket Extra switch controls it. **PASS:** Extra switch locket_extra_high_refresh_rate=true + restart sets the Locket window preferredDisplayMode=1 (highest supported mode; the emulator display only exposes one 60Hz mode); switch off + restart removes the preference.
- [x] **High-quality JPEG thumbnails** — Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. Applies after restart. **PASS:** Remote Config snapshot applied android_upload_thumbnail_image_size 1020→1440, quality 0.83→0.92, android_upload_use_webp_thumbnail true→false.
- [x] **History search, filters & bookmarks** — Adds live History & Grid search/filters (caption, overlay, friend, media type, date range), an offline Bookmarks Vault, and floating Viewfinder & History quick-action pills. **PASS:** History quick-action pill search icon opens "Search & Filter History" with query field, Media type (All/Photos/Videos), Date range (Any/Today/7 days/30 days), Bookmarked only, Open Bookmarks Vault and Clear/Apply; filtering by "em" narrowed the feed to the matching friend post.
- [x] **Hold shutter for video** — In Photo mode, tap the shutter for a photo or hold to record video and release to stop. Toggle in Locket Extra. Requires video to be available in the camera. **PASS:** Holding the Photo-mode shutter ~2.6s records a video clip; review shows "Send video" (LocketVideoCrop log).
- [x] **Home Trip top refresh** — Restores the native pull-to-refresh behavior at the top of Home Trip. Locket Extra provides an independent switch. Applies after restart. **PASS:** Remote Config snapshot applied android_home_trip_top_refresh = true.
- [x] **Instagram branded caption** — Optional plain branded caption with a required Instagram username and optional ID; never an Instagram platform card or profile lookup. **PASS:** Extra > Social captions → "Enable Instagram caption" ON + username toidicakhia → Save (prefs locket_extra_instagram_caption_enabled=true, username=toidicakhia); Captions sheet gains an "Instagram" section with tile "Instagram @toidicakhia" and applying it overlays the branded "Instagram @toidicakhia" pill on the photo in review (ig_caption_review.png).
- [ ] **Keep deleted Lockets** — Keeps Moments that are already cached in History after they are deleted. Deleted media that was not cached may not load.
- [ ] **Keep holiday captions** — Keeps holiday and other dated Remote Config captions available outside their date window. Applies after restart.
- [x] **Keep screen awake** — Keeps the screen on while Locket is open. A Locket Extra switch can turn it off. **PASS:** Locket MainActivity window has fl=KEEP_SCREEN_ON.
- [ ] **Keep unsent messages** — Keeps the cached text of a chat message after the sender unsends it. The sender still sees the message removed.
- [x] **Larger History cache & pages** — Fetches 48 moments per History page, caches 12 months of journal and batches friend lookups. Applies after restart. **PASS:** Remote Config snapshot applied android_history_manager_v4_page_size=48, min_results=96, android_journaling_cached_months 24→12, android_fetch_users_batch_size=20.
- [x] **Local account archive** — Exports non-secret account and observed friend data plus available own photos to a local ZIP. New completed captures can be retained separately; missing remote photos are explicitly listed. **PASS:** Extra Tools "Export local account archive" → dialog "Export ZIP now" wrote /sdcard/Download/Locket/Locket-account-<ts>.zip containing manifest.json, account.json, friends.json (13 KB), own-history.json, unavailable-photos.json and README.txt (no credential/session files).
- [ ] **Local unread count spoofer** — Locally replaces only the bottom-pill count int. It never changes unread, readAt, messages, or server state.
- [x] **Locket Views** — Restores the native Locket Views entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Locket Extra "Locket Views" entitlement switch on (RESTART); Remote Config snapshot feature_gates shows "locket_views":"enabled" and "Force feature gates" is ON.
- [x] **Long captions** — Restores Locket’s native long-caption entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Locket Extra "Long captions" entitlement switch on (RESTART); Remote Config snapshot feature_gates shows "long_captions":"enabled" and "Force feature gates" is ON.
- [x] **Longer video** — Restores Locket’s native longer-video entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Locket Extra "Longer videos" entitlement switch on by default (RESTART); "Force feature gates" is ON so feature_gates forces the gate enabled.
- [ ] **Longer video recording** — Allows the configured video lengths (30 seconds standard, 60 seconds with Gold) on Locket 2.6.2 instead of capping recordings at 10 seconds.
- [ ] **Low-data mode** — On mobile data and hotspots, video Lockets show their still picture and load only when you tap Play. Photos are unaffected because Locket serves them in one size. Turn it on in Locket Extra.
- [x] **Map location caption** — Optional custom static caption for a user Map URL or signed latitude/longitude and label; never a native Map card or a location lookup. **PASS:** Extra > Social captions → "Enable Map caption" ON + Map URL/Latitude/Longitude/Map label + Save (prefs locket_extra_map_location_caption_* saved); Captions sheet gains a "Map location" section with tile "Saigon • 10.7769, 106.7009 / https://maps.google.com" and applying it overlays the static pill "Saigon • 10.7769, 106.7009" on the photo in review (map_review.png).
- [x] **Microphone toggle** — Adds a microphone mute toggle inside the viewfinder drawer to record the next video with or without sound. **PASS:** Drawer mic icon toggles locket_extra_microphone=false; next video logs "LocketMicrophone: audioEnabled=false ... microphoneEnabled=false" with no LocketAudioRecorder capture (mic on produced audioBytes=55207).
- [ ] **Mirror front camera** — Mirrors the front camera preview and photo. Turn off to keep the unmirrored camera. Applies after restart.
- [x] **Moment drafts** — Saves captured photo and video moments locally so you can reload them into the post-capture composer later. Manage saved drafts in Locket Extra. **PASS:** Review DRAFT saves photo draft (LocketDraftStore: Saved draft d_… (photo, 14773 B)); drawer Drafts badge 1, Saved Drafts 1/25 with Open/Edit note/Delete, Open restores the draft into the composer.
- [ ] **Monthly Rewind 24/7** — Shows the yearly Rewind in December and keeps the monthly recap available in every other month. Server availability still applies. Applies after restart.
- [x] **Music caption** — Controls the Now Playing music caption card in Locket Extra. Applies after restart. **PASS:** Extra toggle "Music caption" (locket_extra_music_caption, default true) → Remote Config snapshot android_music_caption_send_enabled=true; switch OFF + restart → android_music_caption_send_enabled=false (rc_snapshot_music_off.txt).
- [ ] **Notification privacy shield** — Silences push notifications (no sender or message previews) while on; widget updates pause too. Controlled by a Locket Extra switch (off by default).
- [x] **Pin friends & groups** — Long-press a friend, or hold a chat, to pin them. Pinned friends and groups come first in the friend list, send row, History friend picker and chats. A Locket Extra switch controls it. **PASS:** Chat long-press "Pin to top" moved the chat to the top and stored locket_extra_pinned_ids; long-press again shows Unpin and clears it.
- [ ] **Post capture-time display** — Independent default-OFF past/future epoch editor and local preview for the selected History post's capture-time text. Changes only el7's formatter capture argument.
- [x] **Privacy Choices setting** — Shows the Privacy Choices row in Locket settings. Applies after restart. **PASS:** Privacy and Data screen shows "Allow friends to add me via username" and "Opt out of targeted advertising" toggles.
- [x] **Private upload (Only me)** — Adds an Only me choice to the send row. The Locket is uploaded to your own History and sent to nobody. It is still stored on Locket's servers. A Locket Extra switch controls it. **PASS:** Send row shows Only me; sending to Only me returns to camera and History shows a new "You ♥ Just now — No activity yet!" post.
- [x] **Profile badge** — Restores Locket’s native profile-badge entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Locket Extra "Gold profile badge" entitlement switch on by default (RESTART); "Force feature gates" is ON; profile menu shows the Gold badge toggle.
- [x] **Pure black for OLED screens** — Applies pure #000000 black backgrounds to dark surfaces and system bars for OLED displays. Toggleable in Locket Extra. **PASS:** Extra toggle locket_extra_oled_black=true (applies after restart): Friends sheet background becomes pure #000000 (pixel (540,1200) = (0,0,0) vs #151515 before) (oled_friends.png).
- [x] **QR code scanner** — Enables Locket's built-in QR scanner and profile QR share sheet. Scan a Locket invite QR from the camera to add that friend. Applies after restart. **PASS:** Remote Config snapshot shows the runtime override android_qr_code_config = {"profile_enabled":true,"scanning_enabled":true}; Friends sheet → QR Code opens the "Your Locket invite QR code" share sheet (Add me on Locket, Save QR, Copy Link) (qr_sheet.png). Actual camera scan of another device's QR not executed (no second screen to display an invite QR).
- [x] **Quick Settings tile** — Registers a Quick Settings 'Locket Snap' tile that opens the camera. **PASS:** `cmd statusbar add-tile com.locket.Locket/me.toidicakhia.extension.locket.tile.LocketSnapTile` registered the custom tile in sysui_qs_tiles; Quick Settings shows "Locket Snap, Open camera" (qs_tile.png) and tapping it opens Locket on the camera screen.
- [ ] **Quick snap** — The shutter sends the photo at once to all your friends. There is no review screen or animation, only a short uploading or sent message. Toggleable in Locket Extra.
- [x] **Raise friend limit** — Raises the client-side friend cap from 20 to 1000. The server limit may still apply. Applies after restart. **PASS:** Remote Config snapshot applied max_friends_count 20→1000.
- [ ] **Reactions by friend & Locket** — Per-Locket and per-friend choose-as-you-tap reaction preferences. No automatic sending.
- [x] **Record video** — Shows Locket's video camera mode and records clips with audio without Locket Gold, up to the maximum recording time chosen in Locket Extra (1-60 seconds, default 60). A Locket Extra switch can turn it off and a slider sets the video bitrate. **PASS:** Video mode records 3s clips; review shows "Send video"; log LocketAudioRecorder audio merge succeeded audioBytes=55207 without a Gold paywall.
- [x] **Remote Config explorer** — Shows the captured native feature-configuration (Remote Config) snapshot inside Locket Extra, including Extra overrides. **PASS:** Locket Extra shows "Remote Config Explorer — 365 feature-config keys captured"; dialog has Search snapshot keys, key=value list and Copy.
- [ ] **Remove share watermarks** — Strips Locket overlays when sharing images. A Locket Extra switch can turn it off.
- [ ] **Reply to Locket capture routes** — Adds standard Android still-camera and gallery routes to the local reference editor. Cancellation retains the reference. No proprietary Locket camera methods are assumed. The separate in-app switch is off by default; the reference-editor catalog entry is required.
- [ ] **Reply to Locket ordinary photo handoff** — Shares, edits or saves a new photo with standard Android routes. A replyMomentId is not required or inferred, and no linked uploader is called. The separate in-app switch is off by default; the capture routes catalog entry is required.
- [ ] **Reply to Locket reference editor** — Provides an adjustable local original reference in a native editor, selected through Reply by Locket. It is not injection into Locket's proprietary camera and not linked upload. The separate in-app switch is off by default.
- [x] **Restore purchases** — Restores Locket's native Restore purchases action. Uses the real storefront/account recovery flow. Applies after restart. **PASS:** default locket_extra_restore_purchases=true shows the "Restore purchases" row in the profile menu (profile_gold.png); setting it false + restart hides the row (restore_off_profile.png).
- [x] **Screenshot privacy** — Lets you screenshot and screen-record Locket. Clears FLAG_SECURE and disables Sentry screenshot capture. Live switch. **PASS:** Screenshots/screen recording via adb screencap succeeded on every app screen (FLAG_SECURE cleared).
- [x] **Show email login** — Keeps the email sign-in and sign-up options visible even when Locket's Remote Config selects a phone-only login screen. Applies after restart. **PASS:** Signed-out flow offered email sign-in/sign-up (email then password screens); user signed in with email.
- [x] **Show Locket Gold badge** — Shows your Gold badge in the account menu and profile on this device without a subscription. Toggle from Locket Extra or the in-app Gold badge switch. **PASS:** Profile shows "Locket Gold / Manage subscription" and the Gold badge toggle is ON.
- [x] **Show Subscribe Gold button** — Exposes the stock Subscribe Gold action without simulating ownership. Off by default in Locket Extra; Hide Subscribe Gold takes precedence. Applies after restart. **PASS:** with Unlock Gold OFF, hide_gold_button=false and show_gold_subscribe_button=true the profile menu shows the stock "Get Locket Gold / Unlock the best of Locket" card (gold_off_profile.png); Hide Subscribe Gold takes precedence — hide_gold_button=true removes it even when show=true (gold_hide_wins.png).
- [ ] **Show usernames in friend lists** — Shows a person's username under their name in search results and friend suggestions, so the right account is easier to pick.
- [x] **Skip redundant video crop** — Copies a video that already matches the crop size instead of re-encoding it, caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit, and removes the video length limit when sending. Video size can be changed in Locket Extra; the maximum recording time only caps camera clips. An optional toggle fits videos uncropped inside the square instead of centre-cropping. **PASS:** Log "LocketVideoCrop: Copied a video that already matches the crop target" after recording.
- [x] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging. **PASS:** Patched APK classes4.dex contains the original Locket signing SHA-1 187A27D3D7364A044307F56E66230F973DCCD5B7 (not present in stock classes.dex); Firebase Auth/Storage requests succeed on the re-signed build.
- [ ] **Spoof location (weather)** — Reports custom coordinates to the weather/location overlays, so weather and place names show for the spoofed location. Set coordinates in Locket Extra.
- [x] **Spoof streak** — Shows a custom streak day count instead of the real one on the widget, profile/journal and streak ring, including offline. Set the count in Locket Extra. Display only; the server streak is unchanged. **PASS:** Extra Tools Streak Spoofer: 365d preset + Save Streak → prefs locket_extra_streak_spoof_enabled=true, locket_extra_streak_spoof_days=365; dialog shows "ON · 365 days"; the Captions sheet streak caption card then shows 365 instead of the real streak 1 (widget/profile not separately checked).
- [x] **Spoof time** — Freezes the app-level clock (time overlay, weather timestamps, caches) at a custom date/time set in Locket Extra. Display/data only; the device clock and server time are unchanged. **PASS (fixed):** with locket_extra_time_spoof_enabled=true + locket_extra_time_spoof_millis=1798607640000 (2026-12-30 05:14) + restart, the Captions time card and the overlay placed on the review photo both show "5:14 AM" instead of the real 1:58 PM (ts_cap.xml, ts_overlay.png, ts_review_overlay.png). Fix: freeze Instant in the caption time formatter (arf.P) and the app-level java.time clock (Clock.system*, Instant.now, LocalDate.now, ZonedDateTime.now) in LocketTimeSpoofPatch/LocketSpoofs.
- [x] **Streak & nudge silencer** — Silences daily streak reminder nudges. Off by default in Locket Extra. **PASS:** Extra toggle locket_extra_streak_silencer=true + restart → Remote Config snapshot streak_config = {"a":false,"b":1} (rc_snapshot_streak.txt) replacing the stock server streak config.
- [ ] **Streak keeper** — Optional toggle that sends one blank photo to yourself only on a day without a Locket, to keep your streak. Nobody else receives it, but it is in your own History and on Locket's servers. Off by default.
- [ ] **Strip upload metadata** — Adds a live switch to strip JPEG metadata and MP4/MOV GPS tags before local file uploads.
- [x] **Thumbnail and cache cleaner** — Adds a one-tap thumbnail and media cache cleaner with live size reporting to Locket Extra. **PASS:** Extra Tools "Clean thumbnail & cache" dialog with "Include Locket app cache" switch and "Clean logs & cache now" reporting "Logs: 236.3 KB · Temp cache: 0 B"; confirming "Clean now" cleared it to "Logs: 0 B · Temp cache: 0 B" (cache_dialog.png).
- [ ] **Ultrawide camera** — Enables the standalone ultrawide lens mode where the device offers one. Applies after restart.
- [x] **Unlimited captions** — Raises the Moment caption character limit from 200 to 1000 and the multi-line limit from 4 to 100 lines. **PASS:** review "Add a message" field accepted a 260-character caption (EditText len 260 in the UI dump) — beyond the stock 200-character limit (unlim_caption.png).
- [x] **Unlimited friends** — Restores Locket’s native friend-limit entitlement. Locket Extra provides an independent switch; server limits still apply. Applies after restart. **PASS:** Locket Extra "Unlimited friends" entitlement switch on by default (RESTART); Remote Config snapshot shows max_friends_count=1000 and "Force feature gates" is ON.
- [x] **Unlock all caption overlays** — Enables every caption overlay kind (polls, weather, location, review, streak, star sign and more). Applies after restart. **PASS:** Captions sheet exposes Now Playing, Location, Weather, Time, Streak and star-sign (Capricorn Season) overlays.
- [x] **Unlock all gated features** — Unlocks every RemoteConfig-gated feature that is switched off, including gates added by future Locket updates. Ads, telemetry, debug and kill-switch keys are left alone, and specific Locket Extra toggles still win. Controlled by a Locket Extra switch (off by default, like stock). **PASS:** Extra toggle locket_extra_unlock_all_gated=true (RESTART); Remote Config snapshot shows feature_gates all enabled and the broad unlock pass runs at startup.
- [x] **Unlock Catch Up deck** — Shows the Catch Up swipe deck for moments you missed. Applies after restart. **PASS:** Remote Config snapshot applied android_catch_up_enabled = true.
- [x] **Unlock Groups & Birthday** — Enables Groups chat and creation, and Birthday frames, with Rollcall available as its own patch. **PASS:** Remote Config snapshot applied groups_feature_mode=enabled, groups_user_limit 16→50 and birthday_feature_config show_frame=true.
- [x] **Unlock Locket Gold** — Treats the account as a Locket Gold subscriber and removes the paywall. **PASS:** Profile shows "Locket Gold / Manage subscription" instead of a Get Locket Gold upsell.
- [x] **Unlock Rollcall** — Enables Rollcall independently of Groups and Birthday frames. Applies after restart. **PASS:** Remote Config snapshot applied android_rollcall_enabled = true; Rollcall button present on camera screen.
- [ ] **Unmute video playback** — Plays Locket videos with sound instead of muting them.
- [x] **Unsend any message** — Shows Undo Send for your own chat messages even after Locket's 24-hour window. This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. Experimental: the server may still refuse older messages. **PASS:** long-press own chat message dated Dec 13 (17 days old, em bé conversation) shows the context menu with "Copy text" and "Undo Send" — beyond the stock 24h window (unsend_longpress.png). Did not confirm server-side deletion of an old message.
- [x] **Upload failure notifications** — Notifies you when a moment upload fails. Applies after restart. **PASS:** Remote Config snapshot applied android_upload_failure_notification_enabled = true; upload-failures notification channel registered.
- [ ] **Upload motion photos as still photos** — Optional toggle that always sends the still picture of a gallery motion (live) photo, never its video. It turns off "Upload motion photos as videos".
- [ ] **Upload motion photos as videos** — Optional toggle that extracts the embedded video from a user-uploaded gallery motion (live) photo and sends it through the video pipeline instead of a still photo. Requires the gallery videos patch. Known issue: still uploads still photo on some devices/versions; conversion is being investigated.
- [x] **Upload size debug** — Shows the size of the file being uploaded as a toast and in logcat. Useful for checking photo/video compression before sending. Off by default; enable it in Locket Extra. **PASS:** Extra toggle locket_extra_upload_debug=true; logcat "LocketUpload: Uploading 2.0 KB -> gs://<redacted>" alongside LocketUploadStage PREPARED→UPLOADING→MEDIA_UPLOADED→PUBLISHING→PUBLISHED.
- [ ] **Upload videos from camera roll** — Lets Locket's gallery button pick videos and sends them through the recorded-video crop, preview and upload pipeline.
- [x] **Username suggestions** — Shows username suggestions while claiming a username. Applies after restart. **PASS:** Remote Config snapshot applied android_username_suggestions_enabled = true.
- [x] **Video support** — Restores Locket’s native video entitlement. Locket Extra provides an independent switch. Applies after restart. **PASS:** Remote Config snapshot applied android_camera_video_recording = true; video mode records and reviews clips.
- [x] **Viewfinder tool drawer** — Adds a collapsible bottom-right camera viewfinder tool drawer (Grid, Timer, Mic, Drafts) rendered natively in Jetpack Compose. **PASS:** Collapsible drawer opens with Grid, Timer, Mic and Drafts tools; Grid and Timer toggled live.
- [ ] **VIP auto-save** — Automatically archives incoming photos and videos from starred VIP friends into configurable custom per-person folders (e.g. Pictures/image/<FriendName>) with persistent deduplication.
- [x] **Volume key zoom** — Volume up/down step through zoom stops while the camera is open. Controlled by a Locket Extra switch (off by default). **PASS:** Extra toggle locket_extra_volume_zoom=true; pressing Volume Up in the camera stepped zoom 1×→2× (volkey.png).
- [ ] **Widget friends** — Lets you choose which friends can appear on the home-screen widget. A Locket from anyone else leaves the current photo in place. Choose friends in Locket Extra.
- [ ] **Widget refresh interval** — Changes how often the home-screen widget polls for new Lockets. Choose the interval in Locket Extra. Applies after restart.
- [x] **Year of the Horse icon** — Enables the seasonal Year of the Horse app icon. Applies after restart. **PASS:** Remote Config snapshot applied android_year_of_the_horse_icon_enabled = true.

### NCT

`ht.nct` · 8.5.05 · 7 cases

- [ ] **Disable analytics / telemetry** — Disables the app's log uploader plus Firebase Analytics, Crashlytics, Sessions and Facebook event collection.
- [ ] **Download without login** — Opens the download quality chooser for login-gated songs while signed out instead of showing the login sheet. Save downloaded files as song title - author - quality instead of a random URL/ID filename.
- [ ] **Fix Facebook login** — Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [ ] **Remove ads** — Removes cold and hot splash ads and in-app banner ads, including Facebook and mediation banners.
- [ ] **Save downloads to internal storage** — Saves downloaded songs, videos and lyrics to shared internal storage (/storage/emulated/0/NhacCuaTui) instead of app-private storage and requests the storage permission needed to write there.
- [ ] **Unlock VIP** — Unlocks paid VIP and base VIP features and reports a far-future VIP expiry.

### NetMonster

`cz.mroczis.netmonster` · 5.5.0 · 4 cases

- [x] **Bypass PairIP** — Bypasses the PairIP license check so the repacked app starts without its signature and installer checks.
- [x] **De-Googled Maps support** — Points NetMonster at the de-Googled Google Maps clone instead of stock Google Maps: the navigation deep link and map-link intents target the selected clone package, and the clone is added to the manifest queries so package visibility checks can see it. Requires that clone to be installed (stock Google Maps may be disabled or absent). Leave off to keep using stock Google Maps. **PASS:** NetMonster 5.5.0 patched with `mapsPackageName=org.ungoogled.android.apps.maps` (build `final-check.apk`) injects `setPackage("org.ungoogled.android.apps.maps")` at the return sites of both maps intent factories (`Luadl->oqaaz` for `google.navigation:q=` and `Luadl->uysk` for `geo:0,0?q=`) and adds `<queries><package android:name="org.ungoogled.android.apps.maps"/></queries>` to the manifest.
- [ ] **Fix Google Maps** — Restores Google Maps after repackaging by spoofing the signing certificate seen by the Maps SDK, with an optional custom Maps API key.
- [x] **Unlock Premium** — Unlocks all premium features.

### Proxyman

`com.proxyman.proxymanandroid` · 1.35.0 · 1 cases

- [ ] **Unlock Pro** — Unlocks all Pro features and bypasses the PairIP license check.

### QuickEdit Text Editor

`com.rhmsoft.edit` · 1.12.13 · 2 cases

- [ ] **Disable analytics / telemetry** — Disables Firebase Analytics, Crashlytics and Facebook event collection.
- [ ] **Remove ads** — Removes the banner, native, interstitial and app-open ads along with the Google consent prompt.

### Scientific Calculator 991+

`advanced.scientific.calculator.calc991.plus` · 7.8.4.99 · 3 cases

- [ ] **Bypass PairIP** — Removes the PairIP VM so the repacked app starts without its signature, installer and Play redirect checks.
- [ ] **Disable AppLovin crash reporter** — Prevents the AppLovin native crash reporter library and its signal handlers from being installed.
- [ ] **Unlock Premium** — Unlocks all premium features and removes ads.

### Shopee PH

`com.shopee.ph` · 3.88.18 · 14 cases

- [ ] **Bypass SSL pinning** — Disables OkHttp and Shopee shpssdk certificate pinning, strips network security config pin-sets and trusts user-installed certificates for TLS inspection.
- [ ] **Daily check-in** — Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Daily Farm schedule** — Enable opt-in once-daily foreground Shopee Farm execution and reminders in region time (Vietnam or Philippines, default 09:00). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Dark mode / AMOLED theme** — Adds an opt-in runtime dark / AMOLED (#000000) theme for Shopee native surfaces (navigation bars, lists, cards, settings, search, chat and native dialogs) while preserving product images, banners and text contrast. Switch between Off, Dark and AMOLED from the Shopee Theme launcher shortcut. WebView pages are left unchanged.
- [ ] **Disable analytics / telemetry** — Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest.
- [ ] **Disable app update prompt** — Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear.
- [ ] **Disable root detection** — Disables the RootBeer-style root check and the legacy system-path check used for root flags and JS bridges.
- [ ] **Farm rainwater** — Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Farm visible friends** — Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Fix Facebook login** — Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [ ] **Remove ads** — Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler.
- [ ] **Shopee Farm assistant** — In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Spoof signature** — Reports Shopee's original signing certificate to the app and its libraries, so their integrity checks see a stock install.

### Shopee VN

`com.shopee.vn` · 3.88.18 · 14 cases

- [ ] **Bypass SSL pinning** — Disables OkHttp and Shopee shpssdk certificate pinning, strips network security config pin-sets and trusts user-installed certificates for TLS inspection.
- [ ] **Daily check-in** — Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Daily Farm schedule** — Enable opt-in once-daily foreground Shopee Farm execution and reminders in region time (Vietnam or Philippines, default 09:00). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Dark mode / AMOLED theme** — Adds an opt-in runtime dark / AMOLED (#000000) theme for Shopee native surfaces (navigation bars, lists, cards, settings, search, chat and native dialogs) while preserving product images, banners and text contrast. Switch between Off, Dark and AMOLED from the Shopee Theme launcher shortcut. WebView pages are left unchanged.
- [ ] **Disable analytics / telemetry** — Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest.
- [ ] **Disable app update prompt** — Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear.
- [ ] **Disable root detection** — Disables the RootBeer-style root check and the legacy system-path check used for root flags and JS bridges.
- [ ] **Farm rainwater** — Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Farm visible friends** — Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Fix Facebook login** — Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [ ] **Remove ads** — Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler.
- [ ] **Shopee Farm assistant** — In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Spoof signature** — Reports Shopee's original signing certificate to the app and its libraries, so their integrity checks see a stock install.

### TDTU Student

`tdtu.edu.vn.apptdtsinhvien` · 2.0.21 · 11 cases

- [ ] **Disable activity telemetry** — Blocks client usage telemetry uploads (ActivityLog/WriteLog) inside libapp.so. Requires a merged APK or arm64-v8a split containing libapp.so.
- [ ] **Disable Impeller renderer** — Forces Flutter to use the Skia rendering backend instead of Impeller Vulkan/GLES to avoid GPU glitches or jank on affected devices.
- [ ] **Disable in-app update prompts** — Suppresses UpgradeAlert Play Store update dialogs inside TDTU Student without spoofing the displayed app version.
- [ ] **Disable Play Store auto-updates** — Prevents Google Play Store from overwriting the patched TDTU Student build while preserving the real version code inside the app.
- [ ] **Fix notification channels** — Replaces placeholder notification channel names/descriptions, routes FCM notifications to the sanitized channel, and registers missing flutter_local_notifications receivers.
- [ ] **Home screen schedule widgets** — Adds resizable Material 3 Expressive home screen widgets for TDTU classes and exams (Agenda, Month, Today, Week strip, Countdown), each with its own settings and live preview. Includes the Material 3 Expressive UI patch.
- [ ] **Keep screen awake** — Keeps the device screen awake while viewing TDTU Student (useful for schedules, exam rooms, and PDFs) via FLAG_KEEP_SCREEN_ON.
- [ ] **Material 3 Expressive UI** — Replaces the TDTU Student interface with a full native Android Material 3 Expressive redesign (floating pill nav, morphing FAB menu, expressive shapes, spring motion, dynamic/custom palettes, live schedule hero, barcode/QR Student ID wallet pass) with one-tap switch to Classic Flutter UI.
- [ ] **Patches settings menu** — Adds an in-app Material 3 Expressive TDTU Patches settings sheet (in-app entry, launcher shortcut, Quick Settings tile, or Classic long-press fallback) to configure M3E themes, motion, refresh intervals, keep screen awake, update suppression, and notification channels live.
- [ ] **Remove dead permissions and harden privacy** — Strips unused location/phone permissions and FlutterLocationService, disables dead LocationPlugin registration, caps READ_EXTERNAL_STORAGE at SDK 32, disables cloud backup, enforces HTTPS network security config, and cleans up verified unused assets.
- [ ] **Unlock screen rotation and multi-window** — Unlocks landscape/auto-rotation and split-screen/freeform multi-window mode for TDTU Student by updating AndroidManifest.xml and making MainActivity.setRequestedOrientation a no-op.

### TeraBox

`com.dubox.drive` · 4.32.5 · 1 cases

- [ ] **Bypass SSL pinning** — Bypasses certificate pinning and trusts user certificates for TLS inspection.

### Universal Copy

`com.camel.corp.universalcopy` · 8.0.2 · 3 cases

- [ ] **Bypass PairIP** — Bypasses the PairIP license check so the repacked app starts without its signature and installer checks.
- [ ] **Remove Internet permission** — Removes the INTERNET permission. Network features and ads will no longer work.
- [ ] **Unlock Plus** — Unlocks Plus.

### VTV Go for Smart TV

`vn.vtv.vtvgotv` · 12.12.28 · 10 cases

- [ ] **Block product ad banners** — Blocks in-player shopping/product ad overlays and banners. Promotional rows returned by content APIs are not affected.
- [ ] **Bypass client-side plan checks** — Treats the account as subscribed for client-side preview quotas, source gating and premium prompts. Entitlements enforced by the VTV server are unchanged.
- [ ] **Bypass forced updates** — Prevents the remote force-update check from showing soft or blocking update screens.
- [ ] **Disable analytics / telemetry** — Disables the app event tracker, Sentry crash/trace reporting and Firebase Analytics collection while keeping Firebase Cloud Messaging push notifications.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched VTV Go for Smart TV, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Remove ad ID permissions** — Removes advertising ID, ad-services and install-referrer permissions.
- [ ] **Remove video ads** — Removes the startup video ad and in-player pre-roll/mid-roll ads.
- [ ] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.
- [ ] **Trust user certificates** — Trusts user-installed certificates for native and WebView traffic so HTTPS traffic can be inspected.
- [ ] **Unlock 1080p quality** — Unlocks the player's FullHD/2K/4K quality options without a premium plan and removes the low-RAM 720p cap.

### VTVGo

`vn.vtv.vtvgo` · 12.12.27 · 14 cases

- [ ] **Block product ad banners** — Points the product-ad API at a missing endpoint. Ads in content responses are not affected.
- [ ] **Bypass forced updates** — Spoofs the app version reported to VTVGo's force-update check (shows as 99.99.99) so the mandatory-update screen never blocks this build.
- [ ] **Disable analytics / telemetry** — Disables Firebase, Sentry and Facebook analytics and telemetry.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched VTVGo, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Hide upgrade prompts** — Automatically dismisses premium upgrade sheets, popup dialogs such as event popups, and error popovers. Server-side entitlements are unchanged.
- [ ] **Keep screen awake** — Keeps the screen on while VTVGo is open so playback is not interrupted by the display timeout.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [ ] **Remove ad ID permissions** — Removes advertising ID, ad-services and install-referrer permissions.
- [ ] **Remove calendar permissions** — Removes calendar permissions. Programme reminders will no longer work.
- [ ] **Remove phone-state and legacy storage permissions** — Removes READ_PHONE_STATE and the legacy external-storage permissions, which are not needed on Android 12L+.
- [ ] **Remove video ads** — Removes pre-roll, mid-roll and welcome video ads.
- [ ] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.
- [ ] **Trust user certificates** — Trusts user-installed certificates for native traffic; Flutter keeps its own trust store.
- [ ] **Unlock 1080p quality** — Unlocks the app's FullHD (1080p) quality option without the premium package.

### W3Schools

`com.w3schools.app.prod` · 1.0.12 · 31 cases

- [x] **Allow screen rotation** — Removes the portrait orientation lock on MainActivity in AndroidManifest.xml so W3Schools can rotate to landscape and display its responsive side navigation. Applied at APK build time (not runtime-toggleable).
- [x] **AMOLED dark theme** — Replaces dark-mode charcoal surfaces with true #000000 AMOLED black or curated dark palettes (Midnight Navy, Nord, Catppuccin Mocha, Gruvbox Dark) and live-syncs the native status bar color with zero reload. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Bypass forced updates** — Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Clean top bar** — Hides selected stat pills (XP, Streak, and/or Energy) from the top bar and tablet sidebar while keeping remaining pills clickable. Off by default; enable and choose pills in Settings -> W3Schools patches.
- [x] **Code syntax theme** — Overrides lesson, quiz, exam, and duel code-block highlight.js token colors with 5 developer syntax palettes (Dracula, Tokyo Night, One Dark, Monokai, GitHub Dark) and a live 12px-16px code font-size selector. Off by default; enable in Settings -> W3Schools patches.
- [x] **Copy code button** — Adds a one-tap Copy button to lesson and quiz code blocks so snippets copy cleanly on mobile. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Custom font** — Overrides W3Schools' --font-pixel and --font-mono CSS variables so headings, buttons, and code blocks can use Clean Sans, JetBrains Mono, System Monospace, or stock OverPixel. Off by default; enable in Settings -> W3Schools patches.
- [x] **Custom text size** — Enables Android's native Capacitor TextZoom plugin (85%, 100%, 115%, 130%, or System font size) with live switching. Off by default; enable in Settings -> W3Schools patches. Note: fixed-height pixel buttons may clip at 130%.
- [x] **Customize navigation bar** — Hides selected competitive and promotional navigation items (Code Clash, Weekly Quests, Leaderboard / League, and Certificates) across the bottom tab bar and tablet side navigation. Off by default; enable and choose tabs in Settings -> W3Schools patches.
- [x] **Default start tab** — Redirects authenticated cold app launches to a chosen start tab (Home, Code Duel, Daily Quests, League, Profile, or Advent) instead of always landing on Home. Unauthenticated welcome/login flow is untouched. Off by default; enable and choose a tab in Settings -> W3Schools patches.
- [x] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched W3Schools, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [x] **Disable push notification prompts** — Prevents startup push notification permission prompts, device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Disable tracking and analytics** — Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer harvesting, RevenueCat diagnostic telemetry, and WebView Google Tag Manager while preserving login and billing. Applied at APK build time (not runtime-toggleable).
- [x] **Enable developer tools** — Unlocks the hidden Billing Debug and Developer Console screens in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -> W3Schools patches.
- [x] **Enable pinch-to-zoom** — Enables native WebView zoom support in Capacitor and unlocks the HTML viewport meta tag so lessons, code blocks, and quizzes support two-finger pinch-to-zoom. Can be toggled and scaled live in Settings -> W3Schools patches.
- [ ] **Fast startup** — Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Hide upgrade prompts** — Hides the Explore plans upsell card on Streak, Go unlimited in Code Duel, Unlock quests in Daily Quests, and the Billing row in Settings. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **High refresh rate** — Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).
- [ ] **Instant dialogue** — Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Off by default; enable in Settings -> W3Schools patches.
- [x] **Keep screen awake** — Adds WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON in BridgeActivity.onResume so the screen stays awake while reading lessons and code examples. Applied at APK build time (not runtime-toggleable).
- [x] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).
- [ ] **Mute Code Duel music** — Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Off by default; enable in Settings -> W3Schools patches.
- [x] **Quiz study helper** — Adds Fill answer and Learn why controls across lessons, Weekly Quests, Advent Calendar, checkpoints, and milestones, and remembers seen Code Clash (Battle Area) duel answers for instant highlight and one-tap fill on repeats. Exams are strictly server-graded and Daily Quests is a preview screen. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Reduce motion** — Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Remember lesson position** — Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Skip completion screens** — Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Off by default; enable in Settings -> W3Schools patches.
- [x] **Skip onboarding tours** — Suppresses spotlight tours on Home and Advent, map chest intro popups, the Code Duel battle intro modal, and the post-lesson League join interstitial. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Unlimited energy** — Bypasses client-side energy consumption, reports full charges, and shows the unlimited energy UI. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Unlock curriculum map** — Unlocks sequential lessons, checkpoints, and milestones on the curriculum map and removes overview unlock upsell banners. Can be toggled on/off in Settings -> W3Schools patches.
- [x] **Unlock Lynx Advent calendar** — Unlocks the 24-door Lynx Advent Calendar tab year-round, unfreezes missed past doors, unlocks future doors so all 24 activities are playable, and enables w3s-advent-dev-date outside dev builds. Off by default; enable in Settings -> W3Schools patches.
- [x] **W3Schools patches menu** — Adds a "W3Schools patches" menu in Profile -> Settings, matching the app UI, to turn installed runtime patches and sub-options on/off grouped by category, plus Export/Import backup and Debug info.

### WeDJ

`com.pioneerdj.WeDJ` · 1.1.4.5 · 2 cases

- [ ] **Disable analytics / telemetry** — Stops WeDJ's Mobylog tracker from uploading usage events.
- [ ] **Unlock unlimited playback** — Unlocks Unlimited Playback and removes the free-version track limit.

### WiFi Master

`com.halo.wifikey.wifilocating` · 5.6.9 · 21 cases

- [x] **Block installed-app list upload** — Stops the background task that enumerates installed packages, hashes them and uploads the inventory through analytics event 005022.
- [ ] **Block Wi-Fi password upload** — Stops ShareApTask from sending the connected access point and its password to the app's cloud share endpoint.
- [x] **Bypass signature check** — Skips the signature check that closes the repacked app on startup.
- [ ] **Bypass SSL pinning** — Bypasses OkHttp certificate pinning, trusts user-installed certificates and auto-proceeds on WebView SSL errors for TLS inspection.
- [x] **Disable ad SDK components** — Removes AppLovin, Google Ads, Pangle, Meta Audience Network, FairBid/Fyber, InMobi, Mintegral and Vungle manifest components, metadata and ad-ID permissions.
- [x] **Disable analytics / telemetry** — Disables the app's analytics agent and Firebase data collection.
- [x] **Disable background daemon** — Stops the native keep-alive daemon and JobScheduler/Firebase job registration that keep the app process alive.
- [x] **Disable in-app update check** — Skips the Play Core update check and update prompts on startup.
- [x] **Disable push notifications** — Drops incoming Firebase push messages, token refreshes and local random push scheduling.
- [x] **Follow system dark mode** — Lets the app follow the system dark mode setting: forces the AppCompat night mode to FOLLOW_SYSTEM, swaps the Compose Material and extended colour schemes to dark palettes and recolours native views, custom backgrounds and dialog windows while dark mode is enabled (restoring the stock light colours when the system switches back).
- [x] **Harden exported components** — Marks exported activities, services, receivers and providers other than the launcher activity as not exported.
- [x] **Hide root status** — Reports the device as not rooted, skipping su binary detection sent in analytics and server parameters.
- [x] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG (Morphe MicroG 8 / MicroG-RE, or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).
- [x] **Remove ads** — Removes splash, interstitial, banner and native ads, including ads triggered from WebView pages.
- [ ] **Save Wi-Fi passwords to system settings** — After a successful connection, offers Android's add-network prompt (at most once per credential every 30 days) so the Wi-Fi password is stored in the system saved-network list and can be viewed or shared from Android Settings. Requires Android 11+ for the system prompt; WPA2/WPA3 networks only.
- [x] **Skip foreground splash screen** — Skips the hot foreground splash activity that shows ads when returning to the app.
- [x] **Skip rating and in-app review prompts** — Suppresses the automatic Play Store rating / in-app review prompt after connecting.
- [x] **Skip region check** — Reports a non-CN region immediately instead of probing the region endpoint and showing the China restriction dialog.
- [x] **Spoof device identifiers** — Returns constant Android ID, Wi-Fi MAC, IMEI and empty cell tower identifiers to the app and its analytics requests.
- [x] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging, so Firebase registration and Google Sign-In keep working.
- [ ] **Spoof purchase success** — Reports a successful purchase to the WebView pay page without going through Google Play billing. The entitlement is verified by the app's server, so VIP access may not persist between launches.
