## [1.1.1](https://github.com/Error404rt/DOS/compare/v1.1.0...v1.1.1) (2026-12-08)

### 🐛 Bug Fixes

* Cover every ad with the curtain and fix the mute and the fast skip ([3cad47a](https://github.com/Error404rt/DOS/commit/3cad47a0676de7cd9ca1f2f6266f4957644546a4))

## Unreleased

### 🐛 Bug Fixes

* **Dark Curtains:** the curtain of an ad of an ad network is applied again and again while the ad is on the screen. Before, it was applied only once, so the creative of the ad was seen whenever it was loaded after the ad activity was resumed
* **Dark Curtains:** the ad activity is covered with a black overlay right away, so not a single pixel of the ad is seen. The overlay is not clickable, so the close button of the ad stays usable
* **Dark Curtains:** the container of the creative is painted black instead of being hidden, so the close button and the countdown of the ad stay visible and usable
* **Dark Curtains:** the creative of the ad of the game is hidden by the name of its resource, so it is hidden even when it is not laid out yet and its size is not known
* **Dark Curtains:** the ads of BidMachine in the IAB renderer are covered as well
* **Mute at sound:** the audio is restored when the ad dialog leaves the window. Before, the dialog was checked with isShowing(), which is false while the dialog is created, so the sound of the game came back right away
* **Mute at sound:** the mute is counted, so the audio is only restored when every ad that muted it is gone
* **Mute at sound:** the streams are muted and not turned down, so the volume of the device stays the way the user set it. The system stream is muted as well, because the sound effects of the game are played on it
* **Mute at sound:** the ads of the cross promotion SDK are muted as well, they are shown in a dialog of the game
* **Fast Skip:** the close button of the ad is used only when it is enabled and visible, so the ad is closed with the event of the ad and the game still counts the ad as watched
* **Fast Skip:** the back button is never used to close an ad of an ad network. It closed the ad without the events of the ad, so the game did not get the impression of the ad
* **Fast Skip:** a rewarded ad of an ad network is never closed automatically, because its reward would be lost

### 🔧 Improvements

* The patches were checked against the game version 1.18.7042 (version code 187042): every fingerprint was verified against the classes and the methods of the game

## [1.1.0](https://github.com/Error404rt/DOS/compare/v1.0.1...v1.1.0) (2026-12-08)

### ✨ New Features

* Added the Fast Skip patch and the detection of the ad network activities ([186fe9b](https://github.com/Error404rt/DOS/commit/186fe9bf9f4b2e8e4822af1eed202dbc09a8ea02))

### 🔧 Improvements

* Added the **Fast Skip** patch: an ad is only shown for 5 seconds, then it is closed with its own close button, so the ad counts as watched and a rewarded ad still gives its reward
* Detect the activities of the ad networks by their class, so an ad is covered even when the game shows it without asking the ad SDK first
* Cover the dialog of the cross promotion SDK (video, web and image ads) with the curtain
* Cover the ads of every ad network that is bundled with the game: AdMob, AppLovin, InMobi, IronSource and BidMachine, Mbridge, Moloco, Liftoff and Vungle, Unity Ads and Facebook Audience Network
* Hide the creative of an ad by its size, so the close button of an ad stays visible and in portrait and in landscape
* Keep the curtain of an ad while it is in the background, it is only removed when the ad is gone

## [1.0.1](https://github.com/Error404rt/DOS/compare/v1.0.0...v1.0.1) (2026-12-02)

### 🐛 Bug Fixes

* Cover the ads of every mediation network with the curtain and the mute ([40ae7db](https://github.com/Error404rt/DOS/commit/40ae7db50ef1609fe52c92b665c47980e17e9453))

## 1.0.0 (2026-11-30)

### ✨ New Features

* Added the dark curtain for ads of a mediation network ([3da6ab6](https://github.com/Error404rt/DOS/commit/3da6ab6df486c5ae263c540733694317a8bc9d0b))
* Added UNO patches for Dark Curtains and Mute at sound ([4a9e102](https://github.com/Error404rt/DOS/commit/4a9e10273b88a16b710d26e299d96587dd464ad5))

### 🐛 Bug Fixes

* Declare an app target for the compatibility, the patch list could not be generated ([5701bdf](https://github.com/Error404rt/DOS/commit/5701bdface33ddecbaf2b16b2d6f4518c7ed6e33))
