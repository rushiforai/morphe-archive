# Expedia patches for Morphe

Patches for the [Expedia](https://play.google.com/store/apps/details?id=com.expedia.bookings) Android app
(`com.expedia.bookings`), applied with [Morphe](https://morphe.software). No root needed.

They:

- **stop the trackers**: AppsFlyer, Quantum Metric session recording, Datadog, Firebase and Google Analytics,
  Crashlytics, Firebase Performance, Facebook app events and Google Engage, plus Expedia's own clickstream
  analytics and remote logs;
- **remove the AI assistant**: the AI trip planner banners and the AI "property expert" on hotel pages and in trip
  details;
- **turn off Live Updates**: no check-in countdown pinned to your lock screen and status bar (Android 16);
- **answer Expedia's cookie questions with no**: "performance" and "social media" always, and "marketing" too if
  you want;
- **remove permissions** the app doesn't need: phone state, the advertising ID, and if you want the microphone
  and calendar;
- **allow screenshots** on checkout, payment and car rental pages, so you can keep your own copy of a price or a
  booking;
- **hide sponsored content**: the advertisers' banners, videos, galleries and listings on the home screen, on hotel
  pages, in the Trips list and in trip details;
- **clean up the home screen**: Expedia's own promotions (credit card, refer a friend, One Key banners, the
  incentive offer), the travel insurance carousel, and the limited-time deals carousel;
- **skip start-up nags**: onboarding screens, the location and notification prompts at start, and the "complete
  your profile" sheet;
- **take out the nags**: the Google Play rating prompt, the Play Store update prompt, the "Turn on notifications"
  banner and the Qualtrics surveys;
- **sign in with Google through MicroG-RE**, which also brings back Maps and push notifications in the patched
  app;
- **a Patch settings screen inside the app** with a switch for each of these, so you can turn one off without
  patching again.

Works with Expedia **2026.50.0** (recommended) and **2026.46.0**, on Android 10 or newer.

> **Status: tested by patching only.** Every patch applies to Expedia 2026.50.0 and 2026.46.0 and the patched
> code has been checked, but the patched app hasn't been run on a phone yet. Before you rely on it for a real
> booking, try it with your account and check that searching and checkout work. Please
> [open an issue](https://github.com/JC3901/expedia-patches/issues) if something breaks.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software), and [**MicroG-RE**](https://github.com/MorpheApp/MicroG-RE/releases)
   (the same one Morphe-patched YouTube uses). Open
   MicroG-RE and add your Google account to it if you want to sign in to Expedia with Google.
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JC3901/expedia-patches) on your phone, or in Morphe
   Manager add `https://github.com/JC3901/expedia-patches` as a source.
3. Download **Expedia 2026.50.0** as an **APKM** bundle from
   [APKMirror](https://www.apkmirror.com/apk/expedia/expedia-hotels-flights-cars/expedia-hotels-flights-cars-2026-50-0-release/)
   (pick the **arm64-v8a** bundle, not a single APK). Pick the file in Morphe Manager.
4. Morphe Manager patches with the patches that are on by default. To pick others, such as **Decline marketing
   consent**, first turn on Settings > **Expert mode** in Morphe Manager; you then choose the patches before
   patching.
5. Uninstall the Play Store version of Expedia first. The patched app is signed with a different key, so
   Android won't install it over the original.
6. Tap Install. If Google Play Protect says it hasn't seen the app before, tap **More details** and
   **Install without scanning**.

## Patch settings

Open **Account > Settings** in the patched app and tap the **⚙ Patch settings** button at the bottom right. It
lists the patches you picked that can be switched on and off in the app:

- Block tracking
- Block Expedia analytics
- Decline marketing consent (if you patched it in)
- Hide sponsored content
- Hide home promos
- Hide insurance offers
- Hide limited-time deals
- Hide AI assistant
- Fewer start-up nags
- Disable Live Updates
- Allow screenshots
- Disable prompts
- Hide surveys

Tap **Restart app** after changing a switch: the patches act while the app starts, so a change applies after a
restart. All switches start on.

Some things can only be changed by patching again: patches you left out when patching, the permissions the
patches removed, and the Firebase and Google Analytics switches in the app's manifest (part of Block tracking,
which stay off even if you switch Block tracking off).

## Updating

- **New patches:** when this repository has a new version, Morphe Manager shows an update for the source. Patch
  the same Expedia file again and install it over the patched app. No need to uninstall.
- **New Expedia version:** the patched app doesn't update from the Play Store. Wait until this page lists the
  new version as supported, then patch that version. Patches for one version often still apply to the next
  (Morphe Manager marks it as experimental), but that isn't guaranteed.

## Patches

| Patch | On by default | What it does |
| --- | --- | --- |
| Block Expedia analytics | Yes | Stops Expedia's own clickstream analytics and remote logs. |
| Block tracking | Yes | Stops AppsFlyer, Quantum Metric, Datadog, Firebase and Google Analytics, Crashlytics, Firebase Performance, Facebook app events and Google Engage. Answers the "performance" and "social media" cookie questions with no and removes the advertising ID permissions. |
| Decline marketing consent | No | Answers the "targeting" (marketing) cookie question with no. Push notifications may stop (see below). |
| Remove unneeded permissions | Yes | Removes phone state access. |
| Remove microphone access | No | Removes the microphone permission. Voice features stop working. |
| Remove calendar access | No | Removes calendar access. "Add to calendar" stops working. |
| Hide sponsored content | Yes | Hides the ads on the home screen, on hotel and other product pages, in the Trips list and in trip details. |
| Hide home promos | Yes | Takes Expedia's own promotions off the home screen. |
| Hide insurance offers | Yes | Takes the travel insurance carousel off the home screen. |
| Hide limited-time deals | Yes | Takes the limited-time deals carousel off the home screen. |
| Hide AI assistant | Yes | Takes the AI trip planner banners and the AI "property expert" out of the app. |
| Fewer start-up nags | Yes | No onboarding screens, start-up location and notification prompts or "complete your profile" sheet. |
| Disable Live Updates | Yes | No check-in Live Updates notification on the lock screen and status bar (Expedia 2026.50+, Android 16). |
| Allow screenshots | Yes | Allows screenshots and screen recording on the pages that block them. |
| Disable prompts | Yes | No "Rate this app" prompts, no Play Store update prompt or banner and no "Turn on notifications" banner. |
| Hide surveys | Yes | No Qualtrics feedback surveys. |

The patches in the table with an in-app switch (all but the three permission patches) can be turned off in
[Patch settings](#patch-settings).

### Block tracking

Expedia asks its consent manager (OneTrust, the app's privacy preferences) before it starts most trackers.
Outside the EU the answer is usually yes. This patch makes the answer **no** for the "performance" and "social
media" categories, wherever you are and whatever you picked. Expedia's own code then switches those trackers
off, the same as when you decline in the EU. On top of that, it switches some trackers off directly:

- **AppsFlyer** (install attribution and marketing events, with your device ID as customer ID) is never set up
  or started. Links from AppsFlyer marketing campaigns no longer open a specific page in the app.
- **Quantum Metric**, which records your taps, scrolls and screens for session replay, never starts.
- **Datadog** (performance monitoring of every screen and network call, tagged with your device ID) is never set
  up, so its calls do nothing.
- **Firebase and Google Analytics, Crashlytics, Firebase Sessions and Firebase Performance** are switched off in
  the app's manifest, so the app can't turn them back on. Google's data transport backend for Firebase logs is
  removed.
- **Facebook SDK**: no automatic app events and no advertiser ID. The SDK is still set up, always as "not
  consented".
- **Google Engage** doesn't publish your recent searches and trips to Google (the "continue" cards in the Play
  Store and on the home screen).
- **Advertising**: the advertising ID and ad services permissions are removed, and the app is told ads
  personalisation isn't allowed.

Left alone on purpose: sign-in, payment, Klarna/Affirm, captcha and Expedia's anti-fraud checks (the "trust
widget" and Arkose). Blocking those could stop you signing in or booking.

### Block Expedia analytics

Block tracking stops the third-party trackers. This one stops Expedia's own:

- **clickstream**: the events the app records for every screen you open, search you make, listing you see and
  button you tap, uploaded to Expedia. Every event goes through one publisher, which now drops it before it is
  stored;
- **remote logs**: the app's logs and errors, uploaded to expedia.com.

### Decline marketing consent

Off by default. Answers the "targeting" cookie question with no as well: Salesforce marketing, the marketing
analytics cookie and the Facebook SDK's tracking stay off. **Expedia ties push notification sign-up to this
consent**, so with this patch you may get no push notifications. Your trips still update in the app and by
email.

### Remove unneeded permissions

Removes `READ_PHONE_STATE`, which only device fingerprinting code reads (network type and phone details). That
code checks for the permission first, and the app never asks you for it, so nothing you use changes. Also
removes `READ_PRIVILEGED_PHONE_STATE`, which a store app can never get anyway.

### Allow screenshots

The web checkout, payments, flight checkout, activities checkout and car rental pages, and (from 2026.50) the
card verification (3-D Secure) screens, mark their window as secure, so screenshots and recordings come out black. The patch finds every place in the app that sets this flag
and takes it out. Other window settings are left as they were.

### Hide sponsored content

Expedia shows ads for its advertisers (hotels, tourist boards, airlines, car rental firms) as "sponsored" blocks.
This patch hides:

- on the **home screen**: the sponsored banner (marquee), the video showcase, the partner gallery and the
  sponsored multi-listing ad. The cards are taken out of the home screen, so no gaps are left;
- on **hotel and other product pages**: the sponsored travel carousel, the contextual carousel and the partner
  gallery. The page leaves these components out, as it does when Expedia switches them off;
- in the **Trips list**: the sponsored tile (new in Expedia 2026.50);
- in **trip details**: the partner gallery.

Not yet: sponsored hotels inside the search results list (see [Not done yet](#not-done-yet)).

### Hide home promos

Takes these cards off the home screen: the Expedia credit card offer, refer a friend, the One Key loyalty banner,
the "why book with us" carousel, the One Key account announcement and the sign-in card (you can still sign in
from the Account tab). The incentive offer (a first-booking discount and the like) isn't shown either. Your
trips, recent searches, recommendations and deals stay.

### Hide insurance offers

Takes the travel insurance carousel ("Protect your trip") off the home screen. Insurance offered during checkout
is part of Expedia's checkout page and stays, so read that page carefully.

### Hide limited-time deals

Takes the limited-time deals carousel (Black Friday and other sales) off the home screen. Other deals and
recommendations stay.

### Hide AI assistant

Takes Expedia's AI assistant out of the app:

- the AI trip planner banner on the home screen, and the same banner wherever Expedia's server-built pages place
  it;
- on **hotel pages**: the AI "property expert" banner, its floating button and its answer sheet. The page leaves
  them out, as it does when Expedia switches them off;
- in **trip details**: the property expert blocks.

Customer support chat (the virtual agent in Trips) stays, because it is also the way to reach Expedia's support.

### Disable Live Updates

From Expedia 2026.50, the app posts a Live Updates notification on Android 16 before a hotel check-in: a
countdown pinned to the lock screen and status bar, with the access code and directions. This patch stops it, and
removes the Live Updates permission (`POST_PROMOTED_NOTIFICATIONS`), so even with the switch off in Patch
settings the notification shows as an ordinary one and isn't pinned. Your booking details stay in Trips.

### Fewer start-up nags

- No onboarding screens (welcome and sign-in) when the app starts.
- No "use your location" screen every few starts, and no location prompt when you come back to the app.
- No notification permission prompt at start. To get notifications, allow them in Android's settings for the app.
- No "complete your profile" sheet after you sign in.

### Disable prompts

The Google Play "Rate this app" card and the launch screen's own review dialog never appear, the app doesn't
check the Play Store for updates and shows no "update recommended" banner, and the "Turn on notifications"
banner (shown again every 90 days) stays away. A patched app can't update from the Play
Store anyway; update by patching a newer version.

### Hide surveys

The app never shows Qualtrics feedback surveys ("How was your experience?") over its screens.

## MicroG-RE (GmsCore support)

A patched app is signed with a different key than Expedia's, so Google Play services won't serve it: Google
sign-in, Google Maps and push notifications would fail. These patches therefore send everything the app asks of
Google Play services to **MicroG-RE** instead, and MicroG-RE tells Google it is the real Expedia app (its package
and original signature).

This is built into every patch: it is always applied and isn't listed in Morphe Manager, so it can't be left out
by mistake. What it does:

- points the app's Google Play services calls, push messages (FCM) and permissions at MicroG-RE;
- answers the app's "is genuine Google Play services installed?" check with yes;
- makes "Continue with Google" use Credential Manager's Google Play services path (and so MicroG-RE) on Android
  14 and later too, where it would otherwise only ask the system's credential services;
- adds Expedia's package name and original signature for MicroG-RE to present to Google;
- keeps MicroG-RE's maps from crashing when the app sets the map type or style again (adapted from the
  Booking.com patches);
- shows "Install MicroG-RE to sign in with Google." when the app starts without MicroG-RE.

**You need MicroG-RE installed.** Without it, Google sign-in, maps, push notifications and the "use my current
location" search don't work (email sign-in and everything else still do).

**Untested:** this hasn't been tried on a phone yet. The same approach makes Google sign-in work in the
Booking.com patches, but Expedia uses Google's One Tap sign-in, which may behave differently. If sign-in with
Google fails, use email sign-in and [open an issue](https://github.com/JC3901/expedia-patches/issues).

## Known limitations

- **Facebook sign-in may not work**, because Facebook checks the app's signature. Use email or Google.
- **Google Pay** in checkout may not be offered.

Expedia also runs anti-fraud checks that these patches leave on. A new install with a different signature might
make Expedia ask for extra verification (a code by email, or a captcha).

## Not done yet

Expedia builds its search results and hotel pages from its servers (server-driven UI). These need testing on a
phone first:

- hide sponsored hotels inside the search results list (Expedia's results code is obfuscated, so this needs a
  phone to find and test);
- hide scarcity and pressure messages ("Only 2 rooms left", "Booked 10 times today");
- compare the price with the hotel's own website, and watch prices.

## Building

You need JDK 21 and a GitHub token with `read:packages` (Morphe's Gradle plugin and patcher are on GitHub
Packages; see the [Morphe docs](https://github.com/MorpheApp/morphe-documentation)).

```bash
GITHUB_ACTOR=<you> GITHUB_TOKEN=<token> ./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-<version>.mpp`. It is signed when `morphe-signing.key` is in
the project folder or `MORPHE_SIGNING_KEY` is set; the public key is [morphe-signing.pub](morphe-signing.pub).

To release, run the **Release** workflow under Actions with the new version number. It builds and signs the
bundle (with the `MORPHE_SIGNING_KEY` repository secret), creates a GitHub release and updates
`patches-bundle.json`, which Morphe Manager reads.

To test a bundle against an APKM with the [Morphe CLI](https://github.com/MorpheApp/morphe-cli):

```bash
java -jar morphe-cli.jar patch --patches=patches/build/libs/patches-1.5.0.mpp -o expedia-patched.apk expedia.apkm
```

## Credits and licence

The structure of this project, a few helpers (`MethodLookup.kt`, `StringReplace.kt`, the permissions and tracking
manifest code) and the GmsCore support (with its MicroG-RE maps fix) are adapted from [JoFSlash/morphe-patches](https://github.com/JoFSlash/morphe-patches), the Booking.com patches
these are modelled on.

GPLv3, see [LICENSE](LICENSE). Not affiliated with Expedia or with the Morphe project.
