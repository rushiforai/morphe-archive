# Device testing

The build proves that a patch compiles, not that the app behaves. This is the only real verification. The rules
about sign-in, phones and leaving the build installed are in [AGENTS.md](../AGENTS.md#working-with-the-user).

## A test round

1. **Check the device** with `tools/check-device.sh` (`--wait 300` polls for five minutes). If there is none, ask
   the user to start one.
2. **Build and apply** with `--validate` ([command](../AGENTS.md#morphe-cli-and-signing)).
   `tools/device_test.py <patched.apk>` then [automates](#automated-checks) steps 3 and 5 and part of step 6.
3. **Install.** The same signer updates in place and keeps data; use `adb install-multiple` for split output:

   ```bash
   adb shell dumpsys package <package> | grep -E "versionName|versionCode"
   adb install -r patched.apk
   ```

   `INSTALL_FAILED_UPDATE_INCOMPATIBLE` means the installed build has a different key. Uninstalling loses its data,
   so get the user's confirmation, and never rotate the project key instead. `adb backup` is unreliable; prefer the
   app's own export or a throwaway account.
4. **Walk the first run** using the handbook's `## First-run onboarding`. That section names the screen the app opens
   on, the exact labels to tap in order, what to dismiss, the screen the flow ends on, whether sign-in or a permission
   is needed, and shortcuts (`am start -n …`, `pm grant …`). If it has not been recorded for the current target it
   carries a `FILL:` line naming the app and version; fill it on the next clean install. Never copy a tap path from an
   older version.
5. **Smoke test:**

   ```bash
   adb logcat -c
   adb shell am force-stop <package>
   adb shell monkey -p <package> -c android.intent.category.LAUNCHER 1
   adb logcat -d | grep -iE "FATAL EXCEPTION|AndroidRuntime"
   ```

   Expect a cold start without a fatal exception, the session intact after an in-place update, and the patched
   surfaces reachable. Take a screenshot of each result you will claim in the PR.
6. **Run the app's checks** below.
7. **Record the result** under the handbook's `## Verification`: build, device, date and what was **not** exercised. If
   the UI cannot reach a feature, check the patched DEX (`jadx`, `baksmali` or `dexdump`) and say it is static only.

If the user asks for an uninstall, reinstall the stock build, grant its runtime permissions again and force-stop it.

## Automated checks

```bash
uv run tools/device_test.py .tmp/<app>/<version>/out/<patched>.apk   # a phone also needs --serial and --physical
```

It installs over the existing app, cold-starts it and checks the version, crashes, ad permissions and the Analytics
log line. Then it runs the app's flow from `tools/device_flows/<app>.py`, which walks the screens and checks what the
patches change. Screenshots and logs go to `.tmp/<app>/<version>/`.

`uv run` installs the pinned [uiautomator2](https://github.com/openatx/uiautomator2) on first use; its version is at
the top of the script. It replaced `uiautomator dump`, which took 2.6 s per read instead of 0.3 s on a Pixel 9 and
failed on moving screens. Its helper stays on the device as `/data/local/tmp/u2.apk`, which is safe to delete.
`adb shell uiautomator dump` can't run at the same time as a test.

| Exit code | Meaning | What to do |
|---|---|---|
| 0 | all checks passed | do the checks the flow doesn't cover |
| 1 | a check failed or the app crashed | fix the patch |
| 2 | the test could not run | read the error (device, APK or tools) |
| 3 | a screen isn't where the flow expects it | look at `device-test-flow-changed.png` and update the flow |

**Writing a flow:** copy an existing one. Move with `ui.tap` and `ui.require`, and record a patch's effect with
`ui.check`. Prefer a resource ID (`#pro_badge`) or a visible text. Use `ui.tap_at` only for icons without either, and
follow it with a `ui.require`, so a moved button is noticed. Never sign in, buy anything or leave a setting changed,
except permissions the first run asks for. Set `DISABLES_ANALYTICS = True` if the default patches turn Google
Analytics off.

`ui.restart` starts the app again, for changes that only show then. `ui.check_removed_permissions` checks permissions
other than the ad ones, and `ui.device.screen_colors` returns the colors on the screen, for a theme patch.

On a TV, use `ui.select` instead of `ui.tap`. It presses a direction key until the target has the focus, then presses
OK, so an extra menu item doesn't break the flow. `ui.press` sends any other key and `ui.type` fills in a
text field. If the app needs a file from the network, such as a playlist, `ui.device.serve` offers one to the device.

Every app needs a flow; the rules are in [AGENTS.md](../AGENTS.md#device-tests).

## Per-app checks

Update the table when adding an app or changing a patched surface. For every *Disable tracking* or
permission-removing patch, "the ad permissions are gone" means `adb shell dumpsys package <package>` shows no `AD_ID`,
`ACCESS_ADSERVICES_*` or install-referrer permission, and "Analytics deactivated" means `logcat` has
`FA: App measurement deactivated via the manifest`.

| App | What to verify |
|---|---|
| 1Weather | Onboarding's “You're now a premium member!” icon sheet appears; the drawer shows the gold-badged 1Weather Premium row and its screen reports `Current Plan: Lifetime Plan`; Today and News feeds show no Shorts card and no ad banner; the drawer has no Skyla entry. Editorial article pages can still render a server-provided “AI summary by Skyla” card (not gated by the remote-config flag; known gap). With *Disable tracking*: no consent dialog anywhere in the flow (stock shows Google's UMP dialog), `logcat` has zero `AppsFlyer`/Swish/`FA-SVC` lines and shows `App measurement deactivated via the manifest`; the InMobi SingleHandshake compliance activity still runs quietly in the background (kept — killing it makes the app show a fake-EEA privacy dialog; see the app page). |
| atvTools | Cold start without a fatal exception; no premium banner and every Pro feature (*Apps control*, *Screen mirror*, *Permissions*, …) opens its tool instead of `PremiumActivity` (which finishes immediately); the restore path reports success; `logcat` shows no native certificate/runtime kill and requests to Firebase Installations carry `X-Android-Cert: 0C60FB639390B7F5CFABE85F9873CE943DB7948D` (the stock signer SHA-1). With *Disable tracking*: no UMP consent dialog or request, `logcat` shows Analytics deactivated, `FirebaseSessions: Sessions SDK disabled through data collection` and the Crashlytics `automatic data collection DISABLED by … manifest flag` line, has no `MobileAds`/`AdService`/consent-SDK requests, and the ad permissions are gone. |
| Calm | Sign in with a free account; Home, Sleep and Discover have no “Special Offer”/“Unlock everything with Calm Premium” `BannerPromo` card, while the subscriber-only “Set a Bedtime Reminder” remains on Sleep; premium sleep stories/meditations and locked guide sessions play instead of opening the upsell; the player's free-access banner is gone. Daily Move video returns HTTP 401 from `content.calm.com` (server-side; cannot be patched locally). Purchase/restore is untouched (client-side patch only). |
| Chess.com | hyzor's Patches row appears; only selected patches are listed; ads gone; *Arrows in games* draws in a bot game (bar has Arrows and Clear, dragging does not move a piece) and a puzzle; *Arrows in reviews* puts Arrows in Game Review's bottom bar, Clear joins while drawing and folds away, and a drag does not move a piece (signed in); all-square coordinates appear on every square of both boards when switched on (off by default) and follow a board flip; Disable FLAG_SECURE is listed and its switch prompts a restart (live-game screenshot/recording is not yet exercised); Prefer IPv4 is listed off by default; Stockfish analyses offline (after the patch-time download, on an ABI the app has an engine for — arm64-v8a or armeabi-v7a on a phone, x86_64 on an x86_64 emulator or WSA); with *Disable tracking*, `app-measurement.com` and AppsFlyer hosts are not contacted, and a clean first run still gets a push token ([how to see it](apps/chess-com.md#push-registration-on-a-re-signed-build)); optionally clone installs as `com.chess.hyzor` alongside the stock app. With *GmsCore support* (off by default) and Morphe MicroG 8 installed, **Continue with Google** opens MicroG's account picker and gets past Google. |
| Duolingo | Fresh install + email login works; Super Dashboard and profile badge; debug options open; one launcher icon; RampUp timer only if the account has a challenge. With *Disable tracking*: cold start leaves no `Sentry` lines in `logcat` and shows `App measurement deactivated via the manifest`, the ad permissions are gone, and home/lessons still work. With *GmsCore support* (off by default) and Morphe MicroG 8 installed, **SIGN IN WITH GOOGLE** opens MicroG's account sheet and gets past Google. |
| FolderSync | About / settings report the Premium version; no ads on the dashboard; the folder-pair webhook and Automation options are unlocked; more than two accounts and folder pairs can be created. With *Disable tracking*: no Google consent dialog on first start, Settings → Privacy shows **Crash reporting** and **Usage Analytics** off, and the package declares no `AD_ID` permission. |
| IMDb | Cold start without a fatal exception; browse, search and a title page render logged out, and IMDb-account sign-in shows the signed-in Profile/Home; no "Sponsored" banner on home/title/search and no ad before a trailer. Under *Block tracking*: `logcat` has no comScore, Branch, Pinpoint, ClickStream or install-referrer activity. Under *Remove unneeded permissions*: `dumpsys package com.imdb.mobile` shows none of `AD_ID`, `ACCESS_ADSERVICES_*`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `READ_PHONE_STATE` or `amazon.permission.COLLECT_METRICS`. Under *GmsCore support*: the manifest carries the `app.morphe.android.gms` queries/meta-data; on a fresh install with cleared app data (ask the operator before clearing) and no genuine Morphe MicroG installed, the one-time missing-MicroG toast appears. *Hide rating prompt*: no "Like the IMDb app?" dialog. *Disable Braze* (optional): Braze does not start. |
| Notesnook | Cold start without a fatal exception; onboarding (three-page carousel → *Get started* → *Use offline* → *I understand*) lands on the notes screen. After an app restart the notes-screen accent is the system accent, not the stock `#008837` green (Material You theme, light and dark). Signed in with a real account through the patched build, Settings shows **Believer plan** and the 25 GB quota with sync working — the subscription rewrite confirmed against the live `/users/me` response; the server-side limits (storage beyond the quota, attachments, monographs, SMS 2FA) are untouched. |
| Nova Launcher | Default set: Settings → version row reads `Nova Prime <version>` instead of `Nova Launcher <version>`; `Prime` badges next to App drawer → Hide apps (and similar rows) are gone and the rows open instead of the subscription screen; `adb shell dumpsys package com.teslacoilsw.launcher \| grep -E 'INTERNET\|AD_ID\|CHECK_LICENSE\|ATTRIBUTION\|BIND_GET_INSTALL_REFERRER_SERVICE'` shows none of the removed permissions, sockets fail with `android_getaddrinfo failed: EPERM`/`EAI_NODATA`, and home, drawer, local search and local Nova Now cards work while weather and Nova Now's cloud cards stay empty. No Nova Agents icon or dock button on the home screen, and no AI, promo, rewards or *Manage Subscription* row in settings. With *Disable telemetry* on a separate build with *Remove internet…* deselected: cold start leaves no `Amplitude` SDK lines in `logcat` (the stock build has them) and no `rawDataLog`/mediation traffic; Firebase's own manifest provider still initialises `FirebaseApp`, so Firebase Installations/Remote Config still call Google and Crashlytics still logs `Initializing` — that plumbing silence on the default build comes from *Remove internet…*, not from the consent hook. |
| NYT Games | Me → Settings reports a Games subscriber; archive opens; bonus puzzle is playable; AMOLED screens are black while WebView games stay dark grey. With *Disable tracking*: `logcat` shows Analytics deactivated and `Event not sent since app measurement is disabled`, has no `AppsFlyer`/`Datadog` lines, and the ad permissions are gone. |
| nzb360 | The side-menu header reads `nzb360 │ All ∞ Access`, Settings → Upgrade Center reads `Everything unlocked`, and every module in the Upgrade Center reads `Unlocked via ∞`. With *Disable tracking*: `logcat` shows Analytics deactivated and the consent-denied lines, the ad permissions are gone, and Settings → General → Crash logs and analytics stays off when tapped. |
| Projectivy Launcher | Both the universal APK and the arm64 APKM install and cold-start, and the Premium page and the premium-only editors (Display Profiles, theme/background import, parental control) open instead of redirecting to `PremiumActivity`. With *Disable tracking*: the app cold-starts normally and the emitted DEX has `PTUtils.e`, the Firebase Performance setter and the advertising-ID lookup returning at offset 0, with the Installations/Crashlytics URL builders loading `localhost` (tracking suppression itself is static-only; the app's own privacy setting already disables GA4 measurement). |
| Sleep as Android | Premium surfaces unlocked; no unknown-signature warning; Cloud Premium patch only when selected. With *Disable tracking*: `logcat` shows Analytics deactivated and `Event not sent since app measurement is disabled` even after agreeing to the analytics consent, and the ad permissions are gone. |
| SnoreLab | Grant microphone first (`adb shell pm grant com.snorelab.app android.permission.RECORD_AUDIO`); start and stop a session; Trends has no upgrade banner; *Settings → Profile → Your Subscription* reports “You're managing your snoring with SnoreLab Premium”; Playback Options accepts the premium-only **Full** night mode. With *Disable tracking*: `logcat` shows Analytics deactivated, `Event not sent since app measurement is disabled` and the Crashlytics “automatic data collection DISABLED by … manifest flag” line, has no AppsFlyer output, the ad permissions are gone, and Settings → Profile → Privacy shows **Third Party Tracking** off. With *GmsCore support* (off by default) and Morphe MicroG 8 installed, **Continue with Google** opens MicroG's account sheet and gets past Google. |
| Solid Explorer | The drawer header shows the **Pro** badge, Settings → Icon set → **Paper** applies instead of opening the Pro paywall, and no ads appear. The colour schemes are Play-Billing-owned and cannot be checked on the emulator ([why](apps/solidexplorer.md#verification)). |
| Sparkle TV | Setup wizard is not locked (with and without Play installed); multiple XMLTV EPG sources can be added; timeshift works; the setup screens stay unlocked after a billing error; Movies and Series open and render on a 4K/640 dpi display (the background artwork cap). With *Disable tracking*: `logcat` shows Analytics deactivated, no `FA-SVC` `Logging event`/`Uploading events`, and `Sessions SDK disabled through data collection` even after enabling *Send diagnostic information*; leave that switch off after installing (fresh install defaults off, in-place update keeps it); the ad permissions are gone. |
| Symfonium | Cold start reaches the home screen with no trial banner and no subscription/purchase prompt; Settings → License/About reports the app as licensed; premium-only settings (e.g. equalizer/skins/Cast) are available; playback starts without the native key-check halt. `logcat` shows no native license failure and the app stays alive. |
| Trakt | Sign-in completes through a regular Custom Tab and returns to `MainActivity`; the profile shows the VIP badge; Discover → Filters opens the advanced VIP panel. With *Disable tracking*: `logcat` shows Analytics deactivated and `FirebaseSessions: Sessions SDK disabled through data collection`, there is no `firebase-settings.crashlytics.com` request, and `dumpsys package` shows no `AD_ID` permission. |
| Yahoo Finance | Onboarding's three cards (Get started → Continue as guest → I'll do it later), cookie sheet (Reject all) and the daily brief sheet land on Home without a crash; Home and Markets show no `AD`/`ADVERTISEMENT`/`Sponsored` rows; Account has no "Upgrade to Yahoo Finance Premium" upsell card. With *Block Yahoo Finance analytics & tracking*: `logcat` shows `FA: App measurement deactivated via the manifest` on the default build (with GmsCore support, Firebase Analytics talks to MicroG and that line is not emitted); the manifest ad permissions stay (the patch does not remove them, the flow sets `KEEPS_AD_PERMISSIONS`). With *GmsCore support* (off by default) and Morphe MicroG 8 installed, the manifest carries the `app.morphe.android.gms` meta-data/queries, Account → Sign in opens the in-app `AuthWebViewActivity` (not Chrome), and **Sign in with Google** opens Morphe MicroG's account picker. *Disable AI*, prompt hiding, quote pages, article/video ads and *Route traffic through a proxy* are not covered by the flow and are listed under `ui.skip` in the flow; the handbook records what was exercised. On stock the automatic Analytics checks fail, but the logged-out visual checks may also pass because ad rows and the Premium card are not rendered. |
