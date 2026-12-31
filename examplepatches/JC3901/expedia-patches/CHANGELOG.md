# Changelog

## 1.5.0 (2026-12-30)

### New features

* Hide AI assistant (was Hide AI assistant banner): also takes out the AI trip planner banners in other pages and the AI "property expert" (banner, floating button and answer sheet) on hotel pages and in trip details
* Block Expedia analytics: stops Expedia's own clickstream analytics and remote logs
* Disable Live Updates: no check-in Live Updates notification on the lock screen and status bar (Expedia 2026.50+, Android 16), and removes the Live Updates permission
* All three have a switch in Patch settings

## 1.4.0 (2026-12-30)

### New features

* Supports Expedia 2026.50.0 (2026.46.0 still works). All patches apply to both.
* Hide sponsored content also hides the new sponsored tile in the Trips list (Expedia 2026.50)
* Allow screenshots also covers the new card verification (3-D Secure) screens in Expedia 2026.50

## 1.3.1 (2026-11-22)

### Bug fixes

* "Continue with Google" did nothing on Android 14 and later: Expedia signs in with Google through Credential Manager, which on those versions only asks the system's credential services (where MicroG-RE can't answer). It now uses its Google Play services path, which goes to MicroG-RE.

## 1.3.0 (2026-11-22)

### New features

* MicroG-RE support, built into every patch: Google sign-in, Google Maps and push notifications go through MicroG-RE, which presents the patched app to Google as the real Expedia. Install MicroG-RE and add your Google account to it.
* Keeps MicroG-RE's maps from crashing when the app sets the map type or style again
* Shows a notice at start when MicroG-RE isn't installed

## 1.2.0 (2026-11-22)

### New features

* Hide limited-time deals: the limited-time deals carousel on the home screen
* Hide AI assistant banner: the AI trip planning assistant's banner on the home screen
* Both have a switch in Patch settings (Account > Settings)

## 1.1.0 (2026-11-22)

### New features

* Hide home promos: credit card, refer a friend, One Key and "why book with us" banners, the sign-in card and the incentive offer
* Hide insurance offers: the travel insurance carousel on the home screen
* Fewer start-up nags: onboarding screens, start-up location and notification prompts, "complete your profile" sheet
* Hide sponsored content also takes the ad cards out of the home screen, leaving no gaps
* Disable prompts also covers the launch screen's review dialog and the "update recommended" banner
* All of these have a switch in Patch settings (Account > Settings)

## 1.0.0 (2026-11-22)

First release, for Expedia 2026.46.0.

### New features

* Patch settings: a screen in Account > Settings with a switch for each patch
* Block tracking: AppsFlyer, Quantum Metric, Datadog, Firebase and Google Analytics, Crashlytics, Firebase Performance, Facebook app events, Google Engage
* Decline marketing consent (off by default)
* Hide sponsored content on the home screen, product pages and trip details
* Allow screenshots on checkout, payment and car rental pages
* Disable prompts: rating, Play Store update and "Turn on notifications"
* Hide surveys
* Remove unneeded permissions, Remove microphone access (off by default), Remove calendar access (off by default)

The bundle is signed with this repository's key ([morphe-signing.pub](https://github.com/JC3901/expedia-patches/blob/main/morphe-signing.pub)).
