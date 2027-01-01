# Patch QA checklist

Patch sources at `bfea02d` — **402 patches, 401 app/patch cases across 25 apps**: 196 pending here and 205 checked in [PATCH_QA_CHECKED.md](PATCH_QA_CHECKED.md). Unchecked or absent cases are not failed QA results.

### 1.1.1.1

`com.cloudflare.onedotonedotonedotone` · 6.38.12 · 1 case

- [ ] **Turn-off action** — Adds a Turn-off action row in 1.1.1.1 Settings > Advanced to choose what happens when the VPN is switched off. Choosing Pause for 15 minutes, Pause for 1 hour, Switch to DNS only mode or Until I turn it back on skips the pause dialog and applies that action directly; Ask every time keeps the stock dialog.

### Azota Student

`azt.azt` · 9.7.3, 9.7.2 · 1 case

- [ ] **Remove app-leave watcher** — Prevents Azota Student from detecting when you leave the app, switch apps, lose window focus, or reopen after background termination.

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

### Locket Widget

`com.locket.Locket` · 2.6.2 · 14 cases

- [ ] **Custom home screen widget** — Hides captions, sender avatar, badges/streak, or decorative frames on the home-screen widget, and optionally adds a frosted privacy blur. Configure in Locket Extra. **BLOCKED (requires placing the Locket widget on the launcher home screen, not exercised on the emulator):** widget customization hook present in the applied build
- [ ] **Double-tap a Locket to like** — Double-tap a friend's Locket in History to send a yellow heart. **BLOCKED (no friend Locket in History was double-tapped in this pass):** double-tap-to-like patch applied in the 148-patch build
- [ ] **Double-tap widget to like** — Double-tap the photo on the home-screen widget to send a yellow heart without opening Locket. A single tap opens Locket about 0.3 seconds later. A Locket Extra switch controls it. **BLOCKED (requires the home-screen widget on a launcher, not exercised):** widget double-tap hook present in the applied build
- [ ] **Fix history swipe stall** — Fixes rapid upward swipes in History stalling or stopping by disabling overscroll stretch on the outer Camera/History pager, tightening settle springs (815.67f on the outer pager, 1500f critically damped on the History pager), raising the nested-scroll pre-fling deadzone, and letting mid-settle catches pass through without freezing momentum. **BLOCKED (rapid History swipe timing was not measured on the emulator):** overscroll/spring constants patch applied in the 148-patch build
- [ ] **Fix reactions in History** — Adds the from_memory flag to reactions sent from History so they register for the recipient. **BLOCKED (a reaction from History was not sent in this pass):** from_memory reaction patch applied in the 148-patch build
- [ ] **Force-silent shutter** — Silences the camera shutter sound, including regions where Android forces the click (for example Japan and Korea). **BLOCKED (shutter audio cannot be verified on the headless emulator without audio capture):** silent-shutter mute hook present in the applied build
- [ ] **Keep unsent messages** — Keeps the cached text of a chat message after the sender unsends it. The sender still sees the message removed. **BLOCKED (requires a peer to unsend a chat message; not exercised with a second account):** keep-unsent-messages hook present in the applied build
- [ ] **Notification privacy shield** — Silences push notifications (no sender or message previews) while on; widget updates pause too. Controlled by a Locket Extra switch (off by default). **BLOCKED (requires an incoming push notification while the shield is on; none was received during this pass):** notification shield hook present and gated by the Locket Extra switch (default off)
- [ ] **Ultrawide camera** — Enables the standalone ultrawide lens mode where the device offers one. Applies after restart. **BLOCKED (emulator camera reports no ultrawide lens: log "LocketCameraControls: Lens zoom range 1.0-1.0 at ratio 1.0"):** ultrawide lens mode patch applied; requires a device with an ultrawide camera
- [ ] **Upload motion photos as still photos** — Optional toggle that always sends the still picture of a gallery motion (live) photo, never its video. It turns off "Upload motion photos as videos". **BLOCKED (no gallery motion-photo (live photo) fixture exists on the emulator):** motion-photo parser hook present; gated by the Locket Extra toggle
- [ ] **Upload motion photos as videos** — Optional toggle that extracts the embedded video from a user-uploaded gallery motion (live) photo and sends it through the video pipeline instead of a still photo. Requires the gallery videos patch. Known issue: still uploads still photo on some devices/versions; conversion is being investigated. **BLOCKED (no gallery motion-photo (live photo) fixture exists on the emulator; known issue still uploads a still photo on some devices):** motion-photo video extraction hook present; gated by the Locket Extra toggle
- [ ] **VIP auto-save** — Automatically archives incoming photos and videos from starred VIP friends into configurable custom per-person folders (e.g. Pictures/image/<FriendName>) with persistent deduplication. **BLOCKED (requires an incoming photo/video from a starred VIP friend; not exercised):** VIP auto-save hook and per-friend folder logic in the applied build
- [ ] **Widget friends** — Lets you choose which friends can appear on the home-screen widget. A Locket from anyone else leaves the current photo in place. Choose friends in Locket Extra. **BLOCKED (requires the home-screen widget on a launcher, not exercised):** widget friends filter hook present in the applied build
- [ ] **Widget refresh interval** — Changes how often the home-screen widget polls for new Lockets. Choose the interval in Locket Extra. Applies after restart. **BLOCKED (requires the home-screen widget on a launcher, not exercised):** widget refresh interval patch applied in the 148-patch build

### NetMonster

`cz.mroczis.netmonster` · 5.5.0 · 1 case

- [ ] **Fix Google Maps** — Restores Google Maps after repackaging by spoofing the signing certificate seen by the Maps SDK, with an optional custom Maps API key.

### Shopee PH

`com.shopee.ph` · 3.88.18 · 4 cases

- [ ] **Daily check-in** — Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (needs a logged-in Shopee account to open the live Shopee Coins page; the guest Coins page reached via "Open Shopee Coins" only showed "Loading failed…", so no real check-in could be observed):** asset `assets/shopee-farm/checkin-enabled`=1, Farm dashboard shows "Daily check-in: on" (plus a local-only "Manual daily check-in record" card), and the check-in step lives in the patched extension (`ShopeeFarmRunner` Coins step + `ShopeeFarmPolicy` `CHECKIN_TEST_IDS`/`isCheckinAlreadyClaimed` selectors)
- [ ] **Farm rainwater** — Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (needs a logged-in Shopee account and the Shopee Farm WebView to run the rainwater script; guest cannot load the Farm/Coins page — "Loading failed…"):** asset `assets/shopee-farm/rain-enabled`=1, Farm dashboard shows "Farm rainwater: on" and `shopee-farm-runner.js` contains the rainwater collector
- [ ] **Farm visible friends** — Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (needs a logged-in Shopee account with visible Farm friends inside the Shopee Farm WebView):** asset `assets/shopee-farm/friends-enabled`=1 (patch default off; enabled for this build), Farm dashboard shows "Farm visible friends: on" and the JS caps friend watering at 5 per session
- [ ] **Shopee Farm assistant** — In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (harvest/free-Xu planting/watering only run inside the logged-in Shopee Farm WebView; guest stops at the Coins page "Loading failed…" so the automation was not exercised):** runtime verified on emulator-5568: injected FARM floating control, dashboard, risk notice, "Ready — no Accessibility needed", "Open Shopee Coins" and the schedule switch; static: `assets/shopee-farm/enabled`=1, `ShopeeApplication_.onCreate` call to `ShopeeFarmActivity.install`, and the `assets/shopee-farm/shopee-farm-runner.js` script

### Shopee VN

`com.shopee.vn` · 3.88.18 · 4 cases

- [ ] **Daily check-in** — Press an available daily check-in control on the live Shopee VN/PH Coins page once per run (VI+EN). Skips already-claimed days and paid/redeem controls. Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (needs a logged-in Shopee account to open the live Shopee Coins page; on the guest build "Open Shopee Coins" only opened a blank/loading WebView, so no real check-in could be observed):** asset `assets/shopee-farm/checkin-enabled`=1, Farm dashboard on emulator-5566 shows "Core Farm: on / Daily check-in: on / Farm rainwater: on / Farm visible friends: on / Daily schedule: on" and "Open Shopee Coins", and the check-in step lives in the patched extension (`ShopeeFarmRunner` Coins step + `ShopeeFarmPolicy` `CHECKIN_TEST_IDS`/`isCheckinAlreadyClaimed` selectors)
- [ ] **Farm rainwater** — Collect free HeavyRain rainwater inside the Shopee VN/PH Farm WebView (no notification opt-in, no ads or purchases). Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (needs a logged-in Shopee account and the Shopee Farm WebView to run the rainwater script; the guest "Open Shopee Coins" WebView stayed blank/loading):** asset `assets/shopee-farm/rain-enabled`=1, Farm dashboard shows "Farm rainwater: on" and `shopee-farm-runner.js` contains the rainwater collector
- [ ] **Farm visible friends** — Give free water to eligible visible game friends inside Shopee VN/PH Farm (up to 5 per session). Never syncs contacts or sends invitations. Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (needs a logged-in Shopee account with visible Farm friends inside the Shopee Farm WebView):** asset `assets/shopee-farm/friends-enabled`=1 (patch default off; enabled for this build), Farm dashboard shows "Farm visible friends: on" and the JS caps friend watering at 5 per session
- [ ] **Shopee Farm assistant** — In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later). **BLOCKED (harvest/free-Xu planting/watering only run inside the logged-in Shopee Farm WebView; the guest Coins WebView stayed blank/loading so the automation was not exercised):** runtime verified on emulator-5566 (fix2 build): injected FARM floating control, risk notice, dashboard showing "Ready — no Accessibility needed", "Start Farm runner", "Start on open Farm page", "Open Shopee Coins", "Stop runner" and the schedule switch; static: `assets/shopee-farm/enabled`=1, `ShopeeApplication_.onCreate` calls `ShopeeFarmActivity.install` and `ShopeeTheme.install`, and `assets/shopee-farm/shopee-farm-runner.js` is packaged

### T2S: Text to Voice/Read Aloud

`hesoft.T2S` · 13.2.5 · 13 cases

- [ ] **Clone app** — Install T2S alongside the original with separate app data. Use a unique package name for each clone. Play Store purchases, deep links and TTS engine selection may not work as expected.
- [ ] **Disable analytics / telemetry** — Disables Firebase Analytics event logging and Crashlytics crash reporting.
- [ ] **Disable in-app update check** — Skips the GitHub-hosted latest-version check and hides the update-available prompt.
- [ ] **Disable Play Store auto-updates** — Sets manifest android:versionCode to Int.MAX_VALUE so Google Play never overwrites patched T2S, while returning the genuine versionCode inside the app. Applied at APK build time (not runtime-toggleable).
- [ ] **Fix speech engine initialization loop** — Prevents T2S from staying stuck on "Speech engine initializing…" forever. If the speech engine does not finish initializing within T2S's 5-second watchdog plus a 10-second grace period, the stuck engine is torn down and T2S is moved to its normal initialization-failed state instead of hanging.
- [ ] **Fix text rule conflicts** — Applies overlapping custom text rules in a single independent pass: the most specific match wins (longer match first, literal rules before regex rules on equal spans, earlier rule breaks remaining ties), replacements are not re-scanned, duplicate rules run once. Previews conflicts and the result in the rule edit test area, without popup warnings when rules are added.
- [ ] **Remove ad ID permissions** — Removes advertising ID, ad-services and install-referrer permissions.
- [ ] **Remove ads** — Removes the AdMob banner ads from the file, text, type-and-speak and dialog screens.
- [ ] **Remove legacy storage permissions** — Removes READ_EXTERNAL_STORAGE and WRITE_EXTERNAL_STORAGE, which are not needed on Android 10+.
- [ ] **Search rules** — Adds a search box to the Speaking text process screen to filter pre-made and custom rules by title, match text or replacement. The search box spans the Custom rules header row, between the section title and the 3-dot menu, as a slim single-line bar without a floating label.
- [ ] **Spoof Firebase signing certificate** — Uses the original signing-certificate SHA-1 for Firebase requests after repackaging.
- [ ] **Trust user certificates** — Trusts user-installed certificates for native and WebView traffic so HTTPS traffic can be inspected.
- [ ] **Unlock Pro** — Treats T2S Pro as purchased and disables the Google Play billing checks, unlocking the Pro features and hiding upgrade prompts.

### TDTU Student

`tdtu.edu.vn.apptdtsinhvien` · 2.0.21 · 2 cases

- [ ] **Home screen schedule widgets** — Adds resizable Material 3 Expressive home screen widgets for TDTU classes and exams (Agenda, Month, Today, Week strip, Countdown), each with its own settings and live preview. Includes the Material 3 Expressive UI patch. **BLOCKED (guest mode only renders a login prompt; no TDTU student account to verify schedule/exam data, per-widget settings, or live preview):** 5 widget providers (Agenda/Month/Today/Week/Countdown) are registered in the patched manifest and "TDTU Agenda" was pinned from TDTU Patches → "Thêm widget" onto the emulator-5570 launcher (dumpsys appwidget bound widget id=2, provider `TdtuWidgetProvider$Agenda`), where it renders "Đăng nhập TDTU Student để xem lịch"; live schedule content requires TDTU login.
- [ ] **Material 3 Expressive UI** — Replaces the TDTU Student interface with a full native Android Material 3 Expressive redesign (floating pill nav, morphing FAB menu, expressive shapes, spring motion, dynamic/custom palettes, live schedule hero, barcode/QR Student ID wallet pass) with one-tap switch to Classic Flutter UI. **BLOCKED (live schedule hero and barcode/QR Student ID wallet pass require a TDTU student login, so only the guest M3E shell and settings could be verified):** the patched build cold-starts into M3E UI in guest mode with floating pill nav, FAB menu, expressive hero card "Khách tham quan"/"Đang ở chế độ khách", palette picker (TDTU Expressive selected, Dynamic You, Xanh thảo mộc, Tím hoàng hôn), Hệ thống/Tối/Sáng theme, Tiếng Việt/English, Chuyển động Expressive toggle, and a one-tap switch to Classic Flutter UI plus an in-app M3E chip to return; Student ID pass and live schedule data could not be verified without TDTU credentials.

### VTVGo

`vn.vtv.vtvgo` · 13.01.01 · 14 cases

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

`com.w3schools.app.prod` · 1.0.12 · 7 cases

- [ ] **Bypass forced updates** — Prevents remote minimumClientBuild version lockouts and disables Play in-app review prompts on sideloaded builds. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Fast startup** — Boots immediately from cached app config and refreshes in the background instead of blocking cold startup on network. Trade-off: remote config changes apply on the next launch. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **High refresh rate** — Requests the highest supported Display.Mode matching the current resolution in BridgeActivity.onResume so W3Schools runs at 90Hz/120Hz+ instead of OEM 60Hz throttling. Applied at APK build time (not runtime-toggleable).
- [ ] **Instant dialogue** — Renders Lynx speech bubbles and lesson intros immediately instead of revealing text character-by-character. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Mute Code Duel music** — Defaults Code Duel background music to muted when no explicit preference has been saved, while still respecting the in-game audio toggle and preserving your choice across sign-out. Off by default; enable in Settings -> W3Schools patches.
- [ ] **Remember lesson position** — Unlocks W3Schools' built-in last-visited lesson memory for free accounts so Lynx snaps back to where you left off on the map instead of resetting to Lesson 1. Can be toggled on/off in Settings -> W3Schools patches.
- [ ] **Skip completion screens** — Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Off by default; enable in Settings -> W3Schools patches.

### WiFi Master

`com.halo.wifikey.wifilocating` · 5.6.9 · 4 cases

- [ ] **Block Wi-Fi password upload** — Stops ShareApTask from sending the connected access point and its password to the app's cloud share endpoint.
- [ ] **Bypass SSL pinning** — Bypasses OkHttp certificate pinning, trusts user-installed certificates and auto-proceeds on WebView SSL errors for TLS inspection.
- [ ] **Save Wi-Fi passwords to system settings** — After a successful connection, offers Android's add-network prompt (at most once per credential every 30 days) so the Wi-Fi password is stored in the system saved-network list and can be viewed or shared from Android Settings. Requires Android 11+ for the system prompt; WPA2/WPA3 networks only.
- [ ] **Spoof purchase success** — Reports a successful purchase to the WebView pay page without going through Google Play billing. The entitlement is verified by the app's server, so VIP access may not persist between launches.
