# Patch feature QA checklist

Use a fresh copy for each bundle under test. This worksheet covers the 289 entries in the checked-in patch catalog at commit `852830c`. Expanding shared patches by Android package gives 319 cases across 21 apps. Shopee VN and PH have separate results. All boxes start pending.

## Prepare the run

- [ ] Record commit, bundle filename and SHA-256, patcher version, Android version, device model, ABI, launcher and locale. For each app record the input file hash, package, version name/code and installed splits. Run each listed target version or mark the missing target BLOCKED.
- [ ] Match the inventory to the bundle. When testing another revision, build in a disposable checkout with `./gradlew :patches:buildAndroid`, then run `./gradlew :patches:generatePatchesList`. Compare package, patch name, options and targets against this worksheet. Add new cases and identify removed ones before counting coverage.
- [ ] For each app, run its main workflow on stock first. Record the exact screen, input and result. Use reproducible test data and accounts. Make a baseline snapshot before installing a differently signed build.
- [ ] Apply the default selection and save the patcher's selected patches, dependencies, options, warnings and output hash. Install and cold-launch. Repeat for optional patches in compatible groups. For build-time effects, compare equivalent builds with the patch included and omitted. For a failure, retry the smallest selection containing the patch and its required dependencies.

## How to check a case

Each box is one package/patch pair. An entry names the behavior to exercise. For multi-feature entries record one observation per named control, destination or effect. Keep the box open until every observation has a result.

1. Trigger the feature from the normal app entry point. Record what appeared, changed, was saved or was delivered. For suppressed events, trigger the same event on stock first and observe both builds for the same interval. If the stock trigger cannot be observed, record BLOCKED.
2. For a runtime setting, record its fresh-install value, switch it, exercise the feature, then switch it back. Follow any restart requirement and force-stop/reopen once to check persistence. For patch options, try the default and each enumerated choice individually, both Boolean values, and a valid alternate for free text. Try empty input where supported. Record the selected value with its result.
3. Repeat the nearest ordinary workflow to catch regressions. For example, after changing a camera feature, capture, review and retake. For account, hardware or service dependencies, record the missing prerequisite and the exact untested observation.
4. Mark the box only for PASS. Append FAIL and an issue ID for a mismatch, BLOCKED and the prerequisite for a missing fixture, or PARTIAL with the outstanding observations. For protection-related entries labeled **regression only**, run the stated ordinary-use checks and record PARTIAL for overall feature coverage.

## Cases by app

### 1.1.1.1

`com.cloudflare.onedotonedotonedotone` · 6.38.12 · 16 cases

- [ ] **Bypass manage-devices gate** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Bypass SNI censorship** — **Regression only.** Open Advanced settings, cancel an edit in Custom SNI, reopen it and check the saved display value. Check Save & restart returns to a usable settings screen with the existing value.
- [ ] **Custom DNS resolver host** — Routes DoH and DoT queries to custom resolver hostnames instead of the Cloudflare resolver address provider.  Build options: `dohResolverHost`, `dotResolverHost`.
- [ ] **Disable analytics / telemetry** — Disables Cloudflare analytics and Firebase event logging.
- [ ] **Disable crash reporting** — Skips the Crashlytics block in the uncaught exception wrapper and no-ops the Zendesk support entry points.
- [ ] **Disable SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Disable update nag** — Neutralizes AppUpdateManager entry points that register Play update listeners and show update prompts.
- [ ] **Endpoint overrides** — Overrides the WARP, DoH and API endpoints via AppConfiguration and rewrites the hardcoded API base URLs.  Build options: `warpEndpoint`, `dohEndpoint`, `apiEndpoint`.
- [ ] **Force Families block type** — Forces the 1.1.1.1 Families block type (none/malware/malware+adult) across resolver routing and the stored preference.  Build options: `familiesBlockType` (none, block_malware, block_malware_adult).
- [ ] **Hide upsell and referral UI** — Hides WARP+ subscribe, invite and refer-friend buttons in the WARP drawer fragments while keeping the DNS mode switch intact.
- [ ] **Managed device posture bypass** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Post-quantum toggle** — Forces the AppConfiguration postQuantum field to the selected PostQuantumSupport value.  Build options: `postQuantum` (disabled, enabled, enabled_with_downgrades).
- [ ] **Quiet VPN notification** — Lowers the VpnService notification channel importance from high (2) to low (1) so the persistent notification stays quiet.
- [ ] **Spoof WARP+ unlimited UI** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Tunnel protocol picker** — Exposes the tunnel protocol picker to every account and forces the selected protocol (WireGuard/MASQUE) in AppConfiguration.  Build options: `tunnelProtocol` (auto, wireguard, masque).
- [ ] **Unlock managed connection modes** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### Azota Student

`azt.azt` · 9.7.2, 9.7.3 · 5 cases

- [ ] **Allow screenshots** — Allows taking screenshots and recording the screen in Azota Student by disabling FLAG_SECURE and screen-capture detection callbacks.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Patches settings** — Adds an in-app Patches Settings screen inside Azota Student's settings to toggle runtime patches, clear exam logs, switch UI language, and view build-time patch status and credits.
- [ ] **Remove app-leave watcher** — **Regression only.** Switch away from a practice activity, resume and verify saved progress.
- [ ] **Spoof Firebase signing certificate** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.

### Claude

`com.anthropic.claude` · 1.261222.19 · 12 cases

- [ ] **Allow screenshots** — Allows screenshots/screen recording and shows Claude in the recents preview instead of blanking it with a secure window. Also stops the app from registering screen-capture detection callbacks.
- [ ] **Bypass forced updates** — Prevents the server-mandated update screen from blocking this build.
- [ ] **Bypass TLS exposure check** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Disable Play prompts** — Stops the flexible in-app update prompt and the Play in-app review prompt from appearing.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Claude, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Disable telemetry** — Disables Sentry crash reporting, Datadog RUM and Anthropic's internal event queue (analytics and feature-flag exposure logging).
- [ ] **Enable internal settings** — **Regression only.** Open and dismiss the settings panel, then confirm normal chat and settings navigation.
- [ ] **Fake clean Sift device signals** — **Regression only.** Use normal sign-in and sign-out on an ordinary test device and check error recovery.
- [ ] **Force OkHttp engine** — Skips the Cronet engine and uses OkHttp for all traffic, so user certificates from the network security config are honoured. Trade-off: no QUIC/Cronet benefits on connections that used it.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Spoof Firebase signing certificate** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Trust user certificates** — **Regression only.** Load ordinary HTTPS content and exercise offline/reconnect handling.

### EZVIZ

`com.ezviz` · 7.6.11.1125, 7.6.12.1208 · 22 cases

- [ ] **Block firmware upgrade prompts** — Blocks device firmware upgrade dialogs and the automatic firmware download service.
- [ ] **Block firmware upgrade prompts** — Blocks device firmware upgrade dialogs and the automatic firmware download service.
- [ ] **Bypass signature check** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass signature check** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Disable app update prompt** — Disables in-app update checks, upgrade tips and the update dialog.
- [ ] **Disable app update prompt** — Disables in-app update checks, upgrade tips and the update dialog.
- [ ] **Disable telemetry & analytics** — Disables EZVIZ DCLOG, SensorsData analytics and mobile stat uploads.
- [ ] **Disable telemetry & analytics** — Disables EZVIZ DCLOG, SensorsData analytics and mobile stat uploads.
- [ ] **Hide Mall tab** — Hides the Mall tab from the bottom navigation bar.
- [ ] **Hide Mall tab** — Hides the Mall tab from the bottom navigation bar.
- [ ] **Hide promos & upsells** — Blocks value-add popups, cloud trial prompts and the app rating dialog.
- [ ] **Hide promos & upsells** — Blocks value-add popups, cloud trial prompts and the app rating dialog.
- [ ] **Hide ShortPlay tab** — Hides the ShortPlay tab from the bottom navigation bar.
- [ ] **Hide ShortPlay tab** — Hides the ShortPlay tab from the bottom navigation bar.
- [ ] **Remove ads** — Removes banner, splash, app-open, reward video ads and the offer wall.
- [ ] **Remove ads** — Removes banner, splash, app-open, reward video ads and the offer wall.
- [ ] **Remove video watermark (experimental)** — No-ops the player watermark setters and reports the watermark flag as off. Native-rendered watermarks may remain.
- [ ] **Remove video watermark (experimental)** — No-ops the player watermark setters and reports the watermark flag as off. Native-rendered watermarks may remain.
- [ ] **Suppress battery optimization prompt** — Reports battery optimization as already disabled and skips the system exemption prompt.
- [ ] **Suppress battery optimization prompt** — Reports battery optimization as already disabled and skips the system exemption prompt.

### G Navigation

`com.gnavigation.mobile` · 2.7, 2.8, 2.9, 3.0 · 10 cases

- [ ] **De-Googled Maps support** — Points G Navigation at the de-Googled Google Maps clone instead of stock Google Maps: install detection, the navigation deep link and launch intent, notification reading and Maps icon lookups all target the selected clone package, and the clone is added to the manifest queries so package visibility checks can see it. Requires that clone to be installed (stock Google Maps may be disabled or absent). Leave off to keep using stock Google Maps.  Build options: `mapsPackageName` (org.ungoogled.android.apps.maps.microg, org.ungoogled.android.apps.maps).
- [ ] **Disable app & watch update prompts** — Suppresses in-app update dialogs, outdated watch update popups, and automatic background watch update checks while keeping manual watch update checks working.
- [ ] **Disable signature & license verification** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Disable telemetry & traffic traces** — Disables passive traffic sample collection and trace uploads without affecting Firebase Messaging or local crash logs.
- [ ] **Ignore single-device forced sign-out** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **MicroG-RE support** — Redirects Google Play Services, Firebase Cloud Messaging, and AndroidX Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Navigation & UX tweaks** — Optional navigation and UX tweaks: preserve unpaved road routing preference, auto-accept privacy consent checks, and force both road sign display sources.  Build options: `preserveUnpavedRoadSetting`, `autoAcceptPrivacyConsent`, `forceRoadSignDisplay`.
- [ ] **Unlock G Navigation Premium** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Huawei Health host** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Mi Fitness host & watch models** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### HTTP Sniffer

`com.anetcapture.mock` · 3.1.2-ad_mob · 7 cases

- [ ] **Bypass PairIP** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Disable ads** — Blocks banner, interstitial and rewarded ads and stops ad requests.
- [ ] **Extra panel** — **Regression only.** Open the panel from More and its documented app link. Check back navigation and relaunch.
- [ ] **Remove feature restrictions** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock AI Professional** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock themes** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock VIP** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### Locket Widget

`com.locket.Locket` · 2.6.2 · 117 cases

- [ ] **Account data export** — Enables Locket's built-in account data export in Privacy settings. Applies after restart.
- [ ] **All History share destinations** — Offers every share destination (WhatsApp, Telegram, Messenger, Line, KakaoTalk, Zalo, Instagram and more) when sharing from History. Applies after restart.
- [ ] **Allow multi-window mode** — Enables split-screen and pop-up/freeform windows for Locket by marking the app resizeable in AndroidManifest.xml, removing MainActivity's aspect-ratio caps, and handling resize and density configuration changes without restarting the activity. Keeps MainActivity in portrait by default while allowing split-screen/pop-up resizing (switch Orientation to follow system Auto-Rotate if you want landscape). Camera layouts may look cramped in very small windows. Applied at APK build time (not runtime-toggleable).  Build options: `orientationMode` (portrait, sensorPortrait, unspecified).
- [ ] **Always-on flash (hold icon)** — Hold the viewfinder flash icon to latch continuous rear CameraX LED torch or front-camera 100% screen brightness boost, with 1-tap off and automatic safety cleanup on review, camera flip, leaving camera, or backgrounding.
- [ ] **App biometric lock** — Locks Locket behind fingerprint, face, or device PIN after a timeout in the background. Off by default; enable it in Locket Extra. Enroll a test credential. Try cancel, successful authentication and resume on both sides of the timeout.
- [ ] **Auto-save sent moments** — Copies every photo moment you send into DCIM/Locket. Controlled by a Locket Extra switch (off by default).
- [ ] **Bypass Play Integrity** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass Play Integrity for username search** — **Regression only.** Search for a known test contact through the normal signed-in UI. Check empty results, offline handling and recovery.
- [ ] **Bypass reCAPTCHA gates** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Camera brightness boost** — Raises screen brightness to full while Locket is open (selfie fill-light / QR helper). A Locket Extra switch controls it.
- [ ] **Camera grid overlay** — Draws a rule-of-thirds composition grid over the camera viewfinder. A Locket Extra switch controls it.
- [ ] **Camera orientation rotation** — Rotates camera controls and captured photo orientation when holding the phone sideways while keeping the screen in portrait. Applies after restart.
- [ ] **Camera Styles** — Adds film, digital, instant and specialty camera effects (including a live Fisheye preview warp), picked from the small button in the preview's bottom-left corner or Locket Extra. Preview framing on front/rear cameras still needs on-device verification. Compare front and rear preview framing with the saved photo for Original and Fisheye.
- [ ] **Camera timer** — Arms a 3s, 5s, or 10s self-timer from the viewfinder drawer or Locket Extra. Tapping the main shutter starts a cancellable countdown before capturing. Controlled by a Locket Extra switch (off by default). Try each duration, leave during countdown and confirm no late or duplicate capture.
- [ ] **Camera zoom picker** — Shows Locket's native Compose camera zoom button on every device. Tapping it cycles through 0.5x, 1x, 2x, 3x and 5x (limited to the zoom range your camera reports), wrapping back to the first ratio after the highest; pinch-to-zoom still works continuously.
- [ ] **Cap camera photo resolution** — Caps Locket's default camera photo output at 1440x1920 instead of the sensor's full resolution. An explicit camera-config resolution still wins.
- [ ] **Chat long-press preview** — Hold on a conversation in the Chat list to preview messages in a popup without opening the chat or marking it as seen.
- [ ] **Clamp camera zoom to hardware range** — Clamps every camera zoom request to the active lens's reported minimum and maximum so an out-of-range level cannot freeze the preview.
- [ ] **Clone app** — Install Locket alongside the original with separate app data. Use a unique package name for each clone. Some sign-in methods and app links may not work.  Build options: `packageName`, `appName`.
- [ ] **Compact camera layout for cover screens** — Adapts the camera screen to short cover-screen viewports: the preview moves to the left and the capture buttons stack in a side rail so they stay on-screen. Tall screens are unchanged.
- [ ] **Config editor** — **Regression only.** Change a local cosmetic setting, relaunch and restore the default.
- [ ] **Custom captions studio** — Adds a Custom Captions Studio in Locket Extra to design up to 16 custom emoji and 2/3-stop gradient caption cards merged into the caption picker. Create one 2-stop and one 3-stop card, save, restart and select each in the picker. Edit one, delete the other and reopen. Try the 16th and 17th cards and check existing cards survive. Build options: `customCaptions`.
- [ ] **Custom font** — Replaces Locket's text with a system font or imported .ttf/.otf font file chosen in Locket Extra. Keeps Proxima Soft until you pick a font; applies after restart.
- [ ] **Custom friend nicknames** — Lets you set custom display nicknames for friends in Locket Extra.
- [ ] **Custom home screen widget** — Hides captions, sender avatar, badges/streak, or decorative frames on the home-screen widget, and optionally adds a frosted privacy blur. Configure in Locket Extra. Place a populated widget on the launcher and inspect every visibility switch and blur level there after a refresh.
- [ ] **Custom quick reactions** — Replaces the quick-reaction row with your own emojis, chosen in Locket Extra. Applies after restart.
- [ ] **Data saver** — Lowers outgoing upload thumbnail size and quality to save mobile data (overrides HQ Thumbnails while on). Applies after restart. Toggleable in Locket Extra. Send the same test image with HQ thumbnails enabled, first with Data saver off and then on. Compare thumbnail dimensions and bytes.
- [ ] **Default quick reaction** — Chooses which emoji appears first in the quick-reaction row. Applies after restart.
- [ ] **Default to back camera** — Starts the camera with the rear lens when Locket opens. A Locket Extra switch can start with the front camera instead.
- [ ] **Disable all telemetry** — Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, Amplitude and Locket telemetry. The Locket Extra switch can turn Firebase telemetry back on; the third-party SDKs stay off while this patch is applied.
- [ ] **Disable daily reminders** — Stops Locket's scheduled daily reminder notifications. Applies after restart.
- [ ] **Disable haptic feedback** — Turns off vibration feedback on taps and gestures in Locket. A Locket Extra switch controls it.
- [ ] **Disable History ads** — Forces Locket's History feed ads off. A Locket Extra switch can allow them again.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Disable store review prompts** — Stops Locket asking you to review it on the Play Store. Applies after restart.
- [ ] **Enable unsend message** — Shows Undo Send for your own chat messages within Locket's 24-hour window. A Locket Extra switch can turn it off. Experimental: the server must accept the unsend.
- [ ] **Extended zoom tap stops** — Cycles the viewfinder zoom button live through extended zoom tap stops (default 0.5, 1, 2, 3), configurable in Locket Extra.
- [ ] **Extra caption presets** — Adds decorative caption cards with emoji, gradient colours and text colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker.
- [ ] **Faster camera shutter** — Adds a Locket Extra switch between fast preview-frame capture and a full photo. The switch overrides Remote Config camera flags; fast capture may miss focus/exposure and loses HDR or low-light quality.
- [ ] **Faster photo fallback** — Uses speed-first capture and a Locket Extra JPEG-quality setting when Locket's camera config omits the photo tuning, so its validation fallback does not run the slower balanced pipeline.
- [ ] **Fit photos uncropped** — Optional toggle that keeps full portrait/landscape gallery photos inside a 1:1 blurred backdrop instead of the forced square centre-crop when sending a Moment.
- [ ] **Fix history swipe stall** — Fixes rapid upward swipes in History stalling or stopping by disabling overscroll stretch on the outer Camera/History pager, tightening settle springs (815.67f on the outer pager, 1500f critically damped on the History pager), raising the nested-scroll pre-fling deadzone, and letting mid-settle catches pass through without freezing momentum.
- [ ] **Fix reactions in History** — Adds the from_memory flag to reactions sent from History so they register for the recipient.
- [ ] **Flashlight toggle** — Keeps the LED torch on while the camera is open. Controlled by a Locket Extra switch (off by default).
- [ ] **Force-silent shutter** — Silences the camera shutter sound, including regions where Android forces the click (for example Japan and Korea).
- [ ] **Fresher friend & profile cache** — Refreshes friends and profiles in 1 hour instead of 1-7 days. Applies after restart.
- [ ] **Friend last locket timestamp** — Tracks and displays the date and relative time ago of your friends' latest Lockets.
- [ ] **Friend list username, UID & user info** — Shows each friend's @username and UID in the Friends list; tap to view full user info and copy UID/username.
- [ ] **Friends-of-friends suggestions** — Shows people your friends know in the friends list so you can add new friends. Applies after restart.
- [ ] **Full-res avatar viewer & save** — Long-press any profile avatar to preview it in full resolution, save it to Pictures/Locket, or copy its URL. Toggleable in Locket Extra.
- [ ] **Ghost mode for chat** — **Regression only.** Use two consenting test profiles, exchange a message and verify ordinary chat navigation.
- [ ] **Ghost mode for Lockets** — Stops Locket from reporting that you viewed a friend's Locket, with a live manual Mark-as-Viewed eye button in the History pill. Off by default; enable it in Locket Extra. Takes effect immediately.
- [ ] **Gold colour** — Changes the Gold theme accent to another colour from Locket's own palette. Choose the colour in Locket Extra. Applies after restart.
- [ ] **Groups heartbeat (data saver)** — Sets the Groups websocket heartbeat to 5 minutes instead of 30 seconds, saving data and battery. Applies after restart.
- [ ] **Hide birthday prompt** — Stops the automatic "When is your birthday?" bottom sheet on app launch while keeping manual birthday editing in Profile.
- [ ] **Hide email & phone in settings** — Masks your display name, email address, and phone number on the stock settings screen with placeholder bullets. Controlled by a Locket Extra switch (off by default).
- [ ] **Hide Gold subscribe button** — Hides the Subscribe-to-Gold button in menus. Applies after restart.
- [ ] **Hide Locket in recents** — Adds a Privacy switch to hide Locket from the recents/overview screen.
- [ ] **Hide rewarded referral popups** — Stops rewarded-referral popups from appearing. Applies after restart.
- [ ] **Hide tips & discovery popups** — Hides caption tips, the username tip, QR discovery tooltips and feature-discovery popups. Applies after restart.
- [ ] **Hide UI clutter & prompts** — Hides Gold upsell prompts and History friend-suggestion cards.
- [ ] **High refresh rate (120Hz)** — Uses the highest display refresh rate while Locket is open. A Locket Extra switch controls it.
- [ ] **High-quality JPEG thumbnails** — Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. Applies after restart.
- [ ] **History search, filters & bookmarks** — Adds live History & Grid search/filters (caption, overlay, friend, media type, date range), an offline Bookmarks Vault, and floating Viewfinder & History quick-action pills.
- [ ] **Keep deleted Lockets** — **Regression only.** Create a disposable test moment and verify ordinary history navigation and account isolation.
- [ ] **Keep holiday captions** — Keeps holiday and other dated Remote Config captions available outside their date window. Applies after restart.
- [ ] **Keep screen awake** — Keeps the screen on while Locket is open. A Locket Extra switch can turn it off.
- [ ] **Keep unsent messages** — **Regression only.** Use a test conversation and verify normal message delivery and list refresh.
- [ ] **Larger History cache & pages** — Fetches 48 moments per History page, caches 12 months of journal and batches friend lookups. Applies after restart.
- [ ] **Longer video recording** — Allows the configured video lengths (30 seconds standard, 60 seconds with Gold) on Locket 2.6.2 instead of capping recordings at 10 seconds.
- [ ] **Microphone toggle** — Adds a microphone mute toggle inside the viewfinder drawer to record the next video with or without sound.
- [ ] **Mirror front camera** — Mirrors the front camera preview and photo. Turn off to keep the unmirrored camera. Applies after restart.
- [ ] **Moment drafts** — Saves captured photo and video moments locally so you can reload them into the post-capture composer later. Manage saved drafts in Locket Extra.
- [ ] **Monthly Rewind 24/7** — Shows the yearly Rewind in December and keeps the monthly recap available in every other month. Server availability still applies. Applies after restart.
- [ ] **Music caption** — Brings back the Now Playing caption card on Android. Applies after restart.
- [ ] **Notification privacy shield** — Silences push notifications (no sender or message previews) while on; widget updates pause too. Controlled by a Locket Extra switch (off by default).
- [ ] **Privacy Choices setting** — Shows the Privacy Choices row in Locket settings. Applies after restart.
- [ ] **Pure black for OLED screens** — Applies pure #000000 black backgrounds to dark surfaces and system bars for OLED displays. Toggleable in Locket Extra.
- [ ] **QR code scanner** — Enables Locket's built-in QR scanner and profile QR share sheet. Scan a Locket invite QR from the camera to add that friend. Applies after restart.
- [ ] **Quick Settings tile** — Registers a Quick Settings 'Locket Snap' tile that opens the camera.
- [ ] **Quick snap** — Instagram-style instant capture: pressing the shutter immediately sends the Locket without stopping on the review screen. Toggleable in Locket Extra.
- [ ] **Raise friend limit** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Record video** — Shows Locket's video camera mode and records clips with audio without Locket Gold, up to the maximum recording time chosen in Locket Extra (1-60 seconds, default 60). A Locket Extra switch can turn it off and a slider sets the video bitrate.
- [ ] **Remote Config explorer** — Shows the captured native feature-configuration (Remote Config) snapshot inside Locket Extra, including Extra overrides.
- [ ] **Remove share watermarks** — Strips Locket overlays when sharing images. A Locket Extra switch can turn it off.
- [ ] **Screenshot privacy** — Lets you screenshot and screen-record Locket. Clears FLAG_SECURE and disables Sentry screenshot capture. Live switch.
- [ ] **Show email login** — Keeps the email sign-in and sign-up options visible even when Locket's Remote Config selects a phone-only login screen. Applies after restart.
- [ ] **Show Locket Gold badge** — Shows your Gold badge in the account menu and profile on this device without a subscription. Toggle from Locket Extra or the in-app Gold badge switch.
- [ ] **Show usernames in friend lists** — Shows a person's username under their name in search results and friend suggestions, so the right account is easier to pick.
- [ ] **Skip redundant video crop** — Copies a video that already matches the crop size instead of re-encoding it, caps the remaining Media3 transcode so uploads stay under Locket's 6 MiB Storage limit, and removes the video length limit when sending. Video size can be changed in Locket Extra; the maximum recording time only caps camera clips. An optional toggle fits videos uncropped inside the square instead of centre-cropping.
- [ ] **Spoof Firebase signing certificate** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Spoof location (weather)** — Reports custom coordinates to the weather/location overlays, so weather and place names show for the spoofed location. Set coordinates in Locket Extra.
- [ ] **Spoof streak** — Shows a custom streak day count instead of the real one on the widget, profile/journal and streak ring, including offline. Set the count in Locket Extra. Display only; the server streak is unchanged.
- [ ] **Spoof time** — Freezes the app-level clock (time overlay, weather timestamps, caches) at a custom date/time set in Locket Extra. Display/data only; the device clock and server time are unchanged.
- [ ] **Streak & nudge silencer** — Silences daily streak reminder nudges. Off by default in Locket Extra.
- [ ] **Strip upload metadata** — Adds a live switch to strip JPEG metadata and MP4/MOV GPS tags before local file uploads.
- [ ] **Thumbnail and cache cleaner** — Adds a one-tap thumbnail and media cache cleaner with live size reporting to Locket Extra.
- [ ] **Ultrawide camera** — Enables the standalone ultrawide lens mode where the device offers one. Applies after restart.
- [ ] **Unlimited captions** — Raises the Moment caption character limit from 200 to 1000 and the multi-line limit from 4 to 100 lines.
- [ ] **Unlock all caption overlays** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock all gated features** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Catch Up deck** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Groups, Rollcall & Birthday** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Locket Gold** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unmute video playback** — Plays Locket videos with sound instead of muting them.
- [ ] **Unsend any message** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Upload failure notifications** — Notifies you when a moment upload fails. Applies after restart.
- [ ] **Upload motion photos as videos** — Optional toggle that extracts the embedded video from a user-uploaded gallery motion (live) photo and sends it through the video pipeline instead of a still photo. Requires the gallery videos patch. Known issue: still uploads still photo on some devices/versions; conversion is being investigated.
- [ ] **Upload size debug** — Shows the size of the file being uploaded as a toast and in logcat. Useful for checking photo/video compression before sending. Off by default; enable it in Locket Extra.
- [ ] **Upload videos from camera roll** — Lets Locket's gallery button pick videos and sends them through the recorded-video crop, preview and upload pipeline.
- [ ] **Username suggestions** — Shows username suggestions while claiming a username. Applies after restart.
- [ ] **Viewfinder tool drawer** — Adds a collapsible bottom-right camera viewfinder tool drawer (Grid, Timer, Mic, Drafts) rendered natively in Jetpack Compose.
- [ ] **VIP auto-save** — Automatically archives incoming photos and videos from starred VIP friends into configurable custom per-person folders (e.g. Pictures/image/<FriendName>) with persistent deduplication.
- [ ] **Volume key zoom** — Volume up/down step through zoom stops while the camera is open. Controlled by a Locket Extra switch (off by default).
- [ ] **Widget refresh interval** — Changes how often the home-screen widget polls for new Lockets. Choose the interval in Locket Extra. Applies after restart.
- [ ] **Year of the Horse icon** — Enables the seasonal Year of the Horse app icon. Applies after restart.

### NCT

`ht.nct` · 8.5.04 · 7 cases

- [ ] **Disable analytics / telemetry** — Disables the app's log uploader plus Firebase Analytics, Crashlytics, Sessions and Facebook event collection.
- [ ] **Download without login** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Fix Facebook login** — Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Remove ads** — Removes cold and hot splash ads and in-app banner ads, including Facebook and mediation banners.
- [ ] **Save downloads to internal storage** — Saves downloaded songs, videos and lyrics to shared internal storage (/storage/emulated/0/NhacCuaTui) instead of app-private storage and requests the storage permission needed to write there.
- [ ] **Unlock VIP** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### NetMonster

`cz.mroczis.netmonster` · 5.5.0 · 3 cases

- [ ] **Bypass PairIP** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Fix Google Maps** — Restores Google Maps after repackaging by spoofing the signing certificate seen by the Maps SDK, with an optional custom Maps API key.  Build options: `mapsApiKey`.
- [ ] **Unlock Premium** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### Proxyman

`com.proxyman.proxymanandroid` · 1.35.0 · 1 cases

- [ ] **Unlock Pro** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### QuickEdit Text Editor

`com.rhmsoft.edit` · 1.12.13 · 2 cases

- [ ] **Disable analytics / telemetry** — Disables Firebase Analytics, Crashlytics and Facebook event collection.
- [ ] **Remove ads** — Removes the banner, native, interstitial and app-open ads along with the Google consent prompt.

### Scientific Calculator 991+

`advanced.scientific.calculator.calc991.plus` · 7.7.8.345 · 6 cases

- [ ] **Bypass PairIP** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass PairIP** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Disable AppLovin crash reporter** — Prevents the AppLovin native crash reporter library and its signal handlers from being installed.
- [ ] **Disable AppLovin crash reporter** — Prevents the AppLovin native crash reporter library and its signal handlers from being installed.
- [ ] **Unlock Premium** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Premium** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### Shopee PH

`com.shopee.ph` · 3.88.18 · 13 cases

- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Daily check-in** — Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Daily Farm schedule** — Enable opt-in once-daily foreground Shopee Farm execution and reminders in region time (Vietnam or Philippines, default 09:00). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Disable analytics / telemetry** — Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest.
- [ ] **Disable app update prompt** — Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear.
- [ ] **Disable root detection** — **Regression only.** Cold-launch on a stock device, browse the home screen, background and resume.
- [ ] **Farm rainwater** — Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Farm visible friends** — Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Fix Facebook login** — Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Remove ads** — Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler.
- [ ] **Shopee Farm assistant** — In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later). Exercise STOP mid-run on a test farm. Check it stays stopped when reopening the dashboard and verify the watering count.
- [ ] **Spoof signature** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.

### Shopee VN

`com.shopee.vn` · 3.88.18 · 13 cases

- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Daily check-in** — Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Daily Farm schedule** — Enable opt-in once-daily foreground Shopee Farm execution and reminders in region time (Vietnam or Philippines, default 09:00). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Disable analytics / telemetry** — Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest.
- [ ] **Disable app update prompt** — Stops the in-app update resolver and the legacy update gate from reporting a newer version, so forced and flexible update prompts never appear.
- [ ] **Disable root detection** — **Regression only.** Cold-launch on a stock device, browse the home screen, background and resume.
- [ ] **Farm rainwater** — Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Farm visible friends** — Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later).
- [ ] **Fix Facebook login** — Forces Facebook Login to use the web-view flow so login works after repackaging with a different signing key.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Remove ads** — Hides sponsored item cards and livestream ad slots in the home feed and disables the live ad refresh handler.
- [ ] **Shopee Farm assistant** — In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later). Exercise STOP mid-run on a test farm. Check it stays stopped when reopening the dashboard and verify the watering count.
- [ ] **Spoof signature** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.

### TDTU Student

`tdtu.edu.vn.apptdtsinhvien` · 2.0.21 · 11 cases

- [ ] **Disable activity telemetry** — Blocks client usage telemetry uploads (ActivityLog/WriteLog) inside libapp.so. Requires a merged APK or arm64-v8a split containing libapp.so.
- [ ] **Disable Impeller renderer** — Forces Flutter to use the Skia rendering backend instead of Impeller Vulkan/GLES to avoid GPU glitches or jank on affected devices.
- [ ] **Disable in-app update prompts** — Suppresses UpgradeAlert Play Store update dialogs inside TDTU Student without spoofing the displayed app version.
- [ ] **Disable Play Store auto-updates** — Prevents Google Play Store from overwriting the patched TDTU Student build while preserving the real version code inside the app.
- [ ] **Fix notification channels** — Replaces placeholder notification channel names/descriptions, routes FCM notifications to the sanitized channel, and registers missing flutter_local_notifications receivers.  Build options: `channelName`, `channelDescription`, `registerScheduledReceivers`.
- [ ] **Home screen schedule widgets** — Adds resizable Material 3 Expressive home screen widgets for TDTU classes and exams (Agenda, Month, Today, Week strip, Countdown), each with its own settings and live preview. Includes the Material 3 Expressive UI patch. Place all five on the launcher. Configure two instances differently, resize, refresh, and compare dates and grid entries with the app. Switch accounts and sign out. Check both instances clear the previous account’s schedule.
- [ ] **Keep screen awake** — Keeps the device screen awake while viewing TDTU Student (useful for schedules, exam rooms, and PDFs) via FLAG_KEEP_SCREEN_ON.
- [ ] **Material 3 Expressive UI** — Replaces the TDTU Student interface with a full native Android Material 3 Expressive redesign (floating pill nav, morphing FAB menu, expressive shapes, spring motion, dynamic/custom palettes, live schedule hero, barcode/QR Student ID wallet pass) with one-tap switch to Classic Flutter UI. Open the schedule and ID wallet, switch to Classic and return. Compare the same account’s schedule and check Back navigation. Build options: `colorScheme` (dynamic, tdtu_expressive, botanical_sage, sunset_iris), `themeMode` (follow_system, dark, light), `expressiveMotion`, `startInExpressiveUi`, `refreshIntervalMinutes` (15, 30, 60, 180, 360, 1440, 0).
- [ ] **Patches settings menu** — Adds an in-app Material 3 Expressive TDTU Patches settings sheet (in-app entry, launcher shortcut, Quick Settings tile, or Classic long-press fallback) to configure M3E themes, motion, refresh intervals, keep screen awake, update suppression, and notification channels live.  Build options: `registerQuickSettingsTile`.
- [ ] **Remove dead permissions and harden privacy** — Strips unused location/phone permissions and FlutterLocationService, disables dead LocationPlugin registration, caps READ_EXTERNAL_STORAGE at SDK 32, disables cloud backup, enforces HTTPS network security config, and cleans up verified unused assets.  Build options: `allowUserCerts`, `removeUnusedAssets`.
- [ ] **Unlock screen rotation and multi-window** — Unlocks landscape/auto-rotation and split-screen/freeform multi-window mode for TDTU Student by updating AndroidManifest.xml and making MainActivity.setRequestedOrientation a no-op.

### TeraBox

`com.dubox.drive` · 4.31.0 · 1 cases

- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.

### Universal Copy

`com.camel.corp.universalcopy` · 8.0.2 · 6 cases

- [ ] **Bypass PairIP** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass PairIP** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Remove Internet permission** — Removes the INTERNET permission. Network features and ads will no longer work.
- [ ] **Remove Internet permission** — Removes the INTERNET permission. Network features and ads will no longer work.
- [ ] **Unlock Plus** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Plus** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### VTVGo

`vn.vtv.vtvgo` · 12.12.18 · 14 cases

- [ ] **Block product ad banners** — Points the product-ad API at a missing endpoint. Ads in content responses are not affected.
- [ ] **Bypass forced updates** — Spoofs the app version reported to VTVGo's force-update check (shows as 99.99.99) so the mandatory-update screen never blocks this build.
- [ ] **Disable analytics / telemetry** — Disables Firebase, Sentry and Facebook analytics and telemetry.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched VTVGo, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Hide upgrade prompts** — Automatically dismisses premium upgrade sheets, popup dialogs such as event popups, and error popovers. Server-side entitlements are unchanged.
- [ ] **Keep screen awake** — Keeps the screen on while VTVGo is open so playback is not interrupted by the display timeout.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Remove ad ID permissions** — Removes advertising ID, ad-services and install-referrer permissions.
- [ ] **Remove calendar permissions** — Removes calendar permissions. Programme reminders will no longer work.
- [ ] **Remove phone-state and legacy storage permissions** — Removes READ_PHONE_STATE and the legacy external-storage permissions, which are not needed on Android 12L+.
- [ ] **Remove video ads** — Removes pre-roll, mid-roll and welcome video ads.
- [ ] **Spoof Firebase signing certificate** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Trust user certificates** — **Regression only.** Load ordinary HTTPS content and exercise offline/reconnect handling.
- [ ] **Unlock 1080p quality** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### W3Schools

`com.w3schools.app.prod` · 1.0.12 · 31 cases

- [ ] **Allow screen rotation** — Removes the portrait orientation lock on MainActivity in AndroidManifest.xml so W3Schools can rotate to landscape and display its responsive side navigation. Applied at APK build time (not runtime-toggleable).  Build options: `rotationMode` (unspecified, fullSensor).
- [ ] **AMOLED dark theme** — Replaces dark-mode charcoal surfaces with true #000000 AMOLED black or curated dark palettes (Midnight Navy, Nord, Catppuccin Mocha, Gruvbox Dark) and live-syncs the native status bar color with zero reload. Off by default; enable in Settings -> W3Schools patches.  Build options: `defaultPalette` (amoled, midnight, nord, catppuccin, gruvbox).
- [ ] **Bypass forced updates** — Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Clean top bar** — Hides selected stat pills (XP, Streak, and/or Energy) from the top bar and tablet sidebar while keeping remaining pills clickable. Off by default; enable and choose pills in Settings -> W3Schools patches.  Build options: `hideXp`, `hideStreak`, `hideEnergy`.
- [ ] **Code syntax theme** — Overrides lesson, quiz, exam, and duel code-block highlight.js token colors with 5 developer syntax palettes (Dracula, Tokyo Night, One Dark, Monokai, GitHub Dark) and a live 12px-16px code font-size selector. Off by default; enable in Settings -> W3Schools patches.  Build options: `defaultPalette` (dracula, tokyo-night, one-dark, monokai, github-dark), `defaultFontSize` (12, 13, 14, 15, 16).
- [ ] **Copy code button** — Adds a one-tap Copy button to lesson and quiz code blocks so snippets copy cleanly on mobile. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Custom font** — Overrides W3Schools' --font-pixel and --font-mono CSS variables so headings, buttons, and code blocks can use Clean Sans, JetBrains Mono, System Monospace, or stock OverPixel. Off by default; enable in Settings -> W3Schools patches.  Build options: `uiFont` (sans, mono, pixel), `codeFont` (jetbrains, sysmono, sans).
- [ ] **Custom text size** — Enables Android's native Capacitor TextZoom plugin (85%, 100%, 115%, 130%, or System font size) with live switching. Off by default; enable in Settings -> W3Schools patches. Note: fixed-height pixel buttons may clip at 130%.  Build options: `textScale` (0.85, 1, 1.15, 1.3, system).
- [ ] **Customize navigation bar** — Hides selected competitive and promotional navigation items (Code Clash, Weekly Quests, Leaderboard / League, and Certificates) across the bottom tab bar and tablet side navigation. Off by default; enable and choose tabs in Settings -> W3Schools patches.  Build options: `hideClashAndQuests`, `hideLeaderboard`, `hideCertificates`.
- [ ] **Default start tab** — Redirects authenticated cold app launches to a chosen start tab (Home, Code Duel, Daily Quests, League, Profile, or Advent) instead of always landing on Home. Unauthenticated welcome/login flow is untouched. Off by default; enable and choose a tab in Settings -> W3Schools patches.  Build options: `startTab` (/home, /duel, /daily-quests, /league, /profile, /advent).
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched W3Schools, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Disable push notification prompts** — Prevents startup push notification permission prompts, device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Disable tracking and analytics** — Disables Meta AppEvents, AdServices attribution, AAID/InstallReferrer harvesting, RevenueCat diagnostic telemetry, and WebView Google Tag Manager while preserving login and billing. Applied at APK build time (not runtime-toggleable).  Build options: `disableMetaSdk`, `disableRevenueCatTelemetry`, `disableGoogleTagManager`.
- [ ] **Enable developer tools** — Unlocks the hidden Billing Debug and Developer Console screens in Settings, adds an opt-in Phaser map debug overlay, and enables Android WebView remote debugging (chrome://inspect) without switching away from production APIs. Settings screens can be toggled on/off in Settings -> W3Schools patches.  Build options: `mapDebugOverlay`.
- [ ] **Enable pinch-to-zoom** — Enables native WebView zoom support in Capacitor and unlocks the HTML viewport meta tag so lessons, code blocks, and quizzes support two-finger pinch-to-zoom. Can be toggled and scaled live in Settings -> W3Schools patches.  Build options: `maxZoomScale` (3, 5, 8, 10).
- [ ] **Fast startup** — Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Hide upgrade prompts** — Hides the Explore plans upsell card on Streak, Go unlimited in Code Duel, Unlock quests in Daily Quests, and the Billing row in Settings. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **High refresh rate** — Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).  Build options: `refreshMode` (max, 120, 90).
- [ ] **Instant dialogue** — Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Keep screen awake** — Adds WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON in BridgeActivity.onResume so the screen stays awake while reading lessons and code examples. Applied at APK build time (not runtime-toggleable).
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg).
- [ ] **Mute Code Duel music** — Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Quiz study helper** — Adds Fill answer and Learn why controls across lessons, Weekly Quests, Advent Calendar, checkpoints, and milestones, and remembers seen Code Clash (Battle Area) duel answers for instant highlight and one-tap fill on repeats. Exams are strictly server-graded and Daily Quests is a preview screen. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Reduce motion** — Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Off by default; enable in Settings -> W3Schools patches.  Build options: `instantMapSnap`.
- [ ] **Remember lesson position** — Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Skip completion screens** — Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Skip onboarding tours** — Suppresses spotlight tours on Home and Advent, map chest intro popups, the Code Duel battle intro modal, and the post-lesson League join interstitial. Can be toggled on/off in Settings -> W3Schools patches.  Build options: `skipLeagueWelcome`.
- [ ] **Unlimited energy** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock curriculum map** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Unlock Lynx Advent calendar** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **W3Schools patches menu** — Adds a "W3Schools patches" menu in Profile -> Settings, matching the app UI, to turn installed runtime patches and sub-options on/off grouped by category, plus Export/Import backup and Debug info. Export settings, change one toggle, import and relaunch. Confirm the original value returns. Try a malformed backup and verify existing settings survive. Build options: `startEnabled`, `menuTitle`.

### WeDJ

`com.pioneerdj.WeDJ` · 1.1.4.5 · 2 cases

- [ ] **Disable analytics / telemetry** — Stops WeDJ's Mobylog tracker from uploading usage events.
- [ ] **Unlock unlimited playback** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

### WiFi Master

`com.halo.wifikey.wifilocating` · 5.6.9 · 21 cases

- [ ] **Block installed-app list upload** — Stops the background task that enumerates installed packages, hashes them and uploads the inventory through analytics event 005022.
- [ ] **Block Wi-Fi password upload** — Stops ShareApTask from sending the connected access point and its password to the app's cloud share endpoint.
- [ ] **Bypass signature check** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Bypass SSL pinning** — **Regression only.** Load ordinary content on a trusted connection, go offline, reconnect and check recovery.
- [ ] **Disable ad SDK components** — Removes AppLovin, Google Ads, Pangle, Meta Audience Network, FairBid/Fyber, InMobi, Mintegral and Vungle manifest components, metadata and ad-ID permissions.
- [ ] **Disable analytics / telemetry** — Disables the app's analytics agent and Firebase data collection.
- [ ] **Disable background daemon** — Stops the native keep-alive daemon and JobScheduler/Firebase job registration that keep the app process alive.
- [ ] **Disable in-app update check** — Skips the Play Core update check and update prompts on startup.
- [ ] **Disable push notifications** — Drops incoming Firebase push messages, token refreshes and local random push scheduling.
- [ ] **Follow system dark mode** — Removes the forced light-mode override so the app follows the system dark mode setting.
- [ ] **Harden exported components** — Marks exported activities, services, receivers and providers other than the launcher activity as not exported.
- [ ] **Hide root status** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **MicroG-RE support** — Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) with package and signature spoofing so Google Sign-In works on re-signed builds without Google Play services. Requires a MicroG provider app to be installed. Applied at APK build time (not runtime-toggleable).  Build options: `gmsCoreVendorGroupId` (app.revanced, com.mgoogle, org.microg), `spoofedSignatureSha1`.
- [ ] **Remove ads** — Removes splash, interstitial, banner and native ads, including ads triggered from WebView pages.
- [ ] **Save Wi-Fi passwords to system settings** — After connecting to a WPA2/WPA3 network, opens Android's add-network prompt once per credential so the password is saved in system settings where it can be reviewed and shared. Verify Android 11+ prompt, acceptance in Saved networks, no repeat prompt for the same credential within 30 days, and no crash on Android 10 or WEP/EAP networks.
- [ ] **Skip foreground splash screen** — Skips the hot foreground splash activity that shows ads when returning to the app.
- [ ] **Skip rating and in-app review prompts** — Suppresses the automatic Play Store rating / in-app review prompt after connecting.
- [ ] **Skip region check** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.
- [ ] **Spoof device identifiers** — Returns constant Android ID, Wi-Fi MAC, IMEI and empty cell tower identifiers to the app and its analytics requests.
- [ ] **Spoof Firebase signing certificate** — **Regression only.** Check cold launch, normal signed-in use with a test account, cancellation and relaunch.
- [ ] **Spoof purchase success** — **Regression only.** Exercise the normal feature with an eligible test account. Check cancellation, offline errors and return navigation.

## Return the results

- [ ] Return counts of PASS, FAIL, PARTIAL, BLOCKED and pending by package and target version. Their sum for each target must match the applicable cases. List device-only and account-dependent gaps separately.
- [ ] For each bug include package and patch, target version, device/ABI, bundle hash, selected options and dependencies, initial state, shortest reproduction steps, expected and actual results, frequency, stock comparison and evidence. Attach a cropped screenshot, a sample output file or a short redacted log around the failure.
- [ ] Retest fixes with the original reproduction and the adjacent workflow. Keep the old result and identify the commit and bundle used for the retest.

Historical Locket observations and fixture limitations are available in [PATCH_VERIFICATION.md](../PATCH_VERIFICATION.md). Start a fresh result for the current build.
