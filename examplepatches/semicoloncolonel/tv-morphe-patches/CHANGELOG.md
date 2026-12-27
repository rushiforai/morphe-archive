## [1.3.2](https://github.com/semicoloncolonel/tv-stream-patches/compare/v1.3.1...v1.3.2) (2026-12-26)


### Bug Fixes

* **JustWatch:** Support MicroG 8 for Google sign-in ([15da262](https://github.com/semicoloncolonel/tv-stream-patches/commit/15da262ffe1f9a1b818ea58a86832a7ab4cc5528))

## [1.3.1](https://github.com/semicoloncolonel/tv-stream-patches/compare/v1.3.0...v1.3.1) (2026-12-26)


### Bug Fixes

* Correct the app descriptions that named an old version code ([fcfdb1b](https://github.com/semicoloncolonel/tv-stream-patches/commit/fcfdb1bbcdb2fa9f9d9d5c0baefaf6fade0f948d))
* **Pluto TV:** List 17.6.0 for Android TV as well as Fire TV ([e0bd2c3](https://github.com/semicoloncolonel/tv-stream-patches/commit/e0bd2c3dff6d3ce45d4c67a28f5149dacfa873c6))

## [1.3.0](https://github.com/semicoloncolonel/tv-stream-patches/compare/v1.2.2...v1.3.0) (2026-12-26)

This release adds AMC+, for 32 apps in total. It also adds new patches for Tubi, Prime Video, and Peacock, and updates 20 apps to newer versions.

Patches marked *off by default* must be turned on in Morphe Manager. *Experimental* means not yet confirmed on every device.

### Before you update

- **The project has a new name.** TV Morphe Patches is now TV Stream Patches. Links to the old name still work.
- **YT TV+ installs as a new app.** Uninstall the old copy, install the new one, and sign in again with the code at [tv.youtube.com/start](https://tv.youtube.com/start).
- **Hide device identifiers** is now one patch for any app, instead of a separate patch in each app. It is still off by default. If you use it, select it again before you patch.

### New app

- **AMC+:** Disable over-the-air updates, Skip ads (experimental). Off by default: Block analytics & tracking (experimental), Disable auto-updates. Skip ads has not been tested on a plan with ads. Subscribe in the official app or on the AMC+ website first, because purchases do not work in a patched app. Patch the full bundle, not a single `.apk`.

### New patches

- **Peacock:** Disable Play Integrity check stops an error screen that Peacock could show in a patched app.
- **Prime Video:** Auto-skip (experimental, off by default) skips recaps and intros. Choose which in its options.
- **Tubi:** Three experimental patches, all off by default:
  - Mask live ad breaks covers live ad breaks with a "We'll be right back!" screen and mutes them.
  - Skip launch video opens the app without the animated logo and its sound.
  - Hide video quality survey stops the "How is your video quality?" question during live channels.

### Improvements

- **Apple TV:** Auto-skip works in every language the app supports, not only English.
- **Fox One** and **The Roku Channel:** Disable Pairip license check works on devices without the Play Store, such as a Fire TV.
- **Pluto TV:** On a Fire TV, patch the Amazon Appstore build of 17.6.0, so that Continue Watching saves your place.
- **Prime Video:** Both of the ways Skip ads removes ads work again on 32-bit devices, which include most Android TV devices.
- **Tubi:** Remove social sign-in also stops the Google account picker from opening.

### Newer app versions

The earlier versions are still supported.

<details>
<summary>20 apps now have patches for a newer version</summary>

ABC News 11.14.0 · Apple TV 17.0.5 · CNN 26.11.0 · Disney+ 26.23.1+rc1-2026.12.17 · ESPN 6.14.0 · Fandango at Home 10.21.a012 · Fox Local 2.19.3 · Fox One 1.23.0 · HBO Max 22.2.0.77 · JustWatch 26.49.8 · MGM+ 244.0.2026244001 · NBA 1.6.0.20261209170255 · NFL 18.30.0 · PBS 5.28.0 · Plex 2026.24.0 (Android 12L or later) and 2026.23.1 · Pluto TV 17.6.0 · Prime Video 6.24.15 · Starz 6.12.4 · Tubi 10.50.5001 · YT TV+ 8.07.302

</details>

## [1.2.2](https://github.com/semicoloncolonel/tv-morphe-patches/compare/v1.2.1...v1.2.2) (2026-12-05)


### Bug Fixes

* **Disney+:** Support Disney+ 26.22.0+rc3-2026.12.02 ([74b78e7](https://github.com/semicoloncolonel/tv-morphe-patches/commit/74b78e76003f5f096a3674240239f5411db59e70))
* **Fox One:** Support Fox One 1.22.0 ([3e5a631](https://github.com/semicoloncolonel/tv-morphe-patches/commit/3e5a6317d9c226dd24ba2530b5798c1af8de7e2a))
* **JustWatch:** Support JustWatch 26.48.2 ([c9dbf55](https://github.com/semicoloncolonel/tv-morphe-patches/commit/c9dbf55252540a8f9ba256e7700e01972ad11993))
* **MLB:** Support MLB 26.22.0.23 ([e31d17e](https://github.com/semicoloncolonel/tv-morphe-patches/commit/e31d17eb45f0d6cb38f653879c6aa3f0a798762d))
* **Starz:** Support Starz 6.12.3 ([c5729bd](https://github.com/semicoloncolonel/tv-morphe-patches/commit/c5729bd966f2ad7066b9104944cea6abded2c6d9))
* **The Roku Channel:** Support The Roku Channel 2.0.94 ([550c6f8](https://github.com/semicoloncolonel/tv-morphe-patches/commit/550c6f857afce4569a974fa21da72cb17082d4f3))
* **Tubi:** Support Tubi 10.48.5000 ([49b1d7b](https://github.com/semicoloncolonel/tv-morphe-patches/commit/49b1d7b41b606d5a4751d0363616c49f16688157))

## [1.2.1](https://github.com/semicoloncolonel/tv-morphe-patches/compare/v1.2.0...v1.2.1) (2026-12-04)


### Bug Fixes

* Restore the bug report form ([eb23224](https://github.com/semicoloncolonel/tv-morphe-patches/commit/eb23224309bbba591c56e4ccd96c7bc32bfe46dc))

## [1.2.0](https://github.com/semicoloncolonel/tv-morphe-patches/compare/v1.1.2...v1.2.0) (2026-11-28)

### New apps

- **ABC News**: Skip ads removes the ads in on-demand videos and the ads shown when a video is paused. Hide update prompt stops the app from asking for, or requiring, an update.
- **CBS News**: Skip ads, off by default, removes the ads before on-demand videos and local station streams. Hide "Are you still watching?" and Opt out of data sale & sharing are also included.
- **CNBC** and **NBC News**: Skip ads removes the ads in on-demand clips. Ads in the live stream still play.
- **CNN**: Allow screenshots, off by default, lets you take screenshots and screen recordings of the app.
- **Fandango at Home**: Mask ads covers the ads in free titles with a "We'll be right back!" screen and mutes them.
- **Fox Local**: Opt out of data sale & sharing starts the app opted out of the sale and sharing of your data.
- **Fox News**: Skip ads removes the video ads and pause ads in on-demand videos and the targeted ads on live channels. Opt out of data sale & sharing is also included.
- **Movies Anywhere**: The app is supported with the shared patches listed below.
- **MS NOW**: Skip ads removes the ads in on-demand clips, and Use the public web app loads the public MS NOW web app instead of the test version this build loads. The supported version, 7.10.2, is a beta, so it is marked experimental.
- **The Roku Channel**: Skip ads removes the Roku bumper, pre-roll, and mid-roll ads from on-demand videos. Disable Pairip license check lets the patched app start. Its Block analytics & tracking and Hide device identifiers are experimental and have not been tested on a device yet.

Every new app also has Block analytics & tracking and Hide device identifiers, and every one except The Roku Channel has Disable auto-updates. ABC News, CBS News, Fandango at Home, Fox Local, Fox News, and Movies Anywhere also have Force highest quality. All of these are off by default.

### New patches

- **Fox One**: Skip splash sound opens 1.21.0 with its silent splash animation. Without it, the patched app plays a few seconds of static at launch.

### Supported versions

- Apple TV 17.0.4, Disney+ 26.21.0+rc3-2026.11.17, Fox One 1.21.0, HBO Max 22.1.0.82, JustWatch 26.45.4, NBA 1.2.0.20261103221954 and 1.4.0.20261113201204, NFL 18.28.0 and 18.29.0, Peacock 7.11.200, Starz 6.12.2, Tubi 10.46.5000, and YT TV+ 8.02.300 and 8.03.300. The earlier versions are still supported.

### Changes

- **MLB** and **Pluto TV**: Translate ad break screen is now the Show it in your language option of Mask live ad breaks, off by default. If you used Translate ad break screen, turn on that option when you patch.

### Bug fixes

- **Apple TV**: Show release times now shows the time for evening releases in the Americas. Before, a release that fell on the next day in UTC kept its label without a time.
- **JustWatch**: GmsCore support no longer crashes the app when it starts Firebase In-App Messaging.


## [1.1.2](https://github.com/semicoloncolonel/tv-morphe-patches/compare/v1.1.1...v1.1.2) (2026-11-18)

### Bug fixes

- **MLB**: Skip ads no longer breaks a playlist that starts with an ad. Removing that ad also removed the lines that begin the playlist, so the video could not play. An encryption or map change right before an ad break is now kept as well.
- **YouTube TV**: Block tracking now answers each blocked request with an empty response, as intended. Before, the blocked request returned nothing, which could cause errors in the page.


## [1.1.1](https://github.com/semicoloncolonel/tv-morphe-patches/compare/v1.1.0...v1.1.1) (2026-11-18)

### Supported apps

- **Starz**: the Android TV build of 6.12.1 (version code 9511) is now supported. Before, 6.12.1 was listed with the phone build's version code (4519), so Morphe Manager refused the Android TV build and offered the phone build instead. 6.12.0 is still supported.
- **Starz**: 6.11.0 is no longer supported. It was a phone version and was never tested on an Android TV build.
