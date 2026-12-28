# Changelog

## [1.9.1](https://github.com/patapon888/morphe-patches/releases/tag/v1.9.1) (2026-12-27)

### DuskDream
* Needs MicroG RE 8.0.0 or newer: its package name changed to `app.morphe.android.gms`. Patch all four Daydream apps again with this version. Keep MicroG 7 installed next to it while other apps still use it
* Fixed: the Cardboard app could not save a new headset, because the patched VR Services refused every app that isn't part of the system

## [1.9.0](https://github.com/patapon888/morphe-patches/releases/tag/v1.9.0) (2026-12-25)

* Needs Morphe Manager 2.11.0 or Morphe Desktop 2.7.0, or newer

### Fruit Ninja Classic
* Offline mode hides the "Manage profile" button in the settings: it only led to the Play Games sign-in and the account deletion, which are online only

### Best Fiends
* New: Offline mode for Best Fiends 12.0.1. The game never uses the network, and the account buttons are hidden
* The gold shop is free, and VIP works offline
* The fortune wheel needs no video ads: one free spin per day, or two every 10 minutes with VIP
* Six solo events run from a local schedule: a new one every 3 days, and after the last one they start over

## [1.8.0](https://github.com/patapon888/morphe-patches/releases/tag/v1.8.0) (2026-12-23)

### Fruit Ninja Classic
* Support Fruit Ninja Classic 3.39.6
* Drop support for Fruit Ninja Classic 3.39.3

### Bejeweled Classic
* Remove boosters: the hint button is centered in the tray in Butterflies, Diamond Mine and Poker too

## [1.7.0](https://github.com/patapon888/morphe-patches/releases/tag/v1.7.0) (2026-12-06)

### Fruit Ninja Classic
* Fixed: the game could stay on a black screen at start without network access. It no longer waits for Firebase Remote Config, whose fetch can hang offline (seen after a Google Play services update); the config saved on the device is used

### Nova Launcher
* Support Nova Launcher 9.0.5
* Drop support for Nova Launcher 9.0.0

## [1.6.0](https://github.com/patapon888/morphe-patches/releases/tag/v1.6.0) (2026-11-21)

### Fruit Ninja Classic
* New: Remove Halfbrick+ check, Offline mode, Skip startup video, Remove rating prompts, Disable debug logging, Disable tracking, Loop events
* The game starts and plays without network access, also on a first start with no saved data
* The save stays on the device: Offline mode stops the online account service, which replaced the save with an empty account's, and removes the Play Games sign-in pop-up
* Fixed: the game froze after game over when the save had no starfruit yet
* Disable tracking removes the network access and turns off analytics and crash reports, with no effect on frame rate
* Offline mode hides the weekly leaderboards (main menu button and results panel), which are empty offline
* Loop events: once the event calendar bundled with the app is over, it starts again, and each event starts with fresh points and rewards

### Daydream
* The Daydream Everywhere patches are now named DuskDream

## [1.5.0](https://github.com/patapon888/morphe-patches/releases/tag/v1.5.0) (2026-11-20)

### Daydream
* The app catalog (store.json and its icons) now comes from this repository
* New XR category in discovery, with Wolvic

## [1.4.0](https://github.com/patapon888/morphe-patches/releases/tag/v1.4.0) (2026-11-20)

First release from this repository: Daydream, Nova Launcher and Bejeweled Classic patches in one bundle.

### Daydream
* 6DoF head tracking in Daydream (GVR) apps through ARCore
* Controller state is sent again after the VR service reconnects

### Nova Launcher
* Enable Prime, Open in bubble
* Support Nova Launcher 9.0.0 (8.9.5 and 8.8.6 are no longer supported)

### Bejeweled Classic
* Unlock game modes, purchases and ads removal, Play Games removal, classic layout, language setting and other fixes
