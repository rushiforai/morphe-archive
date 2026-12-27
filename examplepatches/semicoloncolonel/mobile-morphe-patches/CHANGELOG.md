## [1.4.4](https://github.com/semicoloncolonel/mobile-enhancement-patches/compare/v1.4.3...v1.4.4) (2026-12-26)

### MicroG 8 support

MicroG 8 has a new package name, so apps patched with GmsCore support reported that it was not installed and closed. This release fixes that in every app with GmsCore support, including YouTube TV, Moviebase, and The Athletic.

**Before you patch again:**

- GmsCore support now uses MicroG 8 or newer. Install [MicroG 8](https://github.com/MorpheApp/MicroG-RE/releases/latest) first.
- To keep using MicroG 7 or ReVanced GmsCore, change the **MicroG version** option of GmsCore support when you patch.
- Patch each of your apps that uses GmsCore support again. Keep MicroG 7 installed until you have patched all of them.
- Some apps may ask you to sign in again.

## [1.4.3](https://github.com/semicoloncolonel/mobile-enhancement-patches/compare/v1.4.2...v1.4.3) (2026-12-26)

### The Athletic

- **Skip ads** now removes the ads in articles and live blogs, on 13.160.0 through 13.163.0.
- **Skip ads** removes the ads in the feeds on 13.163.0 again, and no longer leaves empty boxes where the ads were.

### The New York Times

- **Skip ads** now removes the ads in the Home feed and in articles.
- **Hide upsell pop-ups** now also removes the offer link next to the days left in a free trial.

To get these changes, patch the app again with 1.4.3.

## [1.4.2](https://github.com/semicoloncolonel/mobile-enhancement-patches/compare/v1.4.1...v1.4.2) (2026-12-23)


### Bug Fixes

* Support both Apple TV 3.2.0 builds, and leave its closing credits alone ([2c1a19a](https://github.com/semicoloncolonel/mobile-enhancement-patches/commit/2c1a19af3d336d9904f931bde1f285a7665fb3a0))

## [1.4.1](https://github.com/semicoloncolonel/mobile-enhancement-patches/compare/v1.4.0...v1.4.1) (2026-12-23)


### Bug Fixes

* Mark every app version in the stable release as stable ([4e17524](https://github.com/semicoloncolonel/mobile-enhancement-patches/commit/4e175240647bca4895c789410f87332f05a25347))

# [1.4.0](https://github.com/semicoloncolonel/mobile-enhancement-patches/compare/v1.3.1...v1.4.0) (2026-12-23)

This release adds 10 apps, for 125 in total. It also turns on the privacy patches by default in most apps, adds quality patches to four streaming apps, and updates 63 apps to newer versions.

Patches marked *off by default* must be turned on in Morphe Manager. *Experimental* means not yet confirmed on every device.

### Highlights

- **10 new apps:** 7-Eleven, Amazon Alexa, Bookclubs, CARROT Weather, Fetch Rewards, Groupon, iHeartRadio, Krazy Coupon Lady, Newsweek, and Xbox.
- **Privacy on by default:** Block analytics & tracking no longer has to be turned on by hand in 75 apps.
- **Force highest quality** comes to Disney+, ESPN, and Peacock. HBO Max has it as a replacement for two older patches.
- **Walmart** gains shopping list tools, in-store tools, and price history.
- **Three new patches for any app:** Hide device identifiers, Hide marketing pop-ups, and Reject cookie consent.

### New apps

- **7-Eleven** (experimental): Allow screenshots, Disable Mobile Protect, Suppress rating prompt. Off by default: Disable forced update, Disable session replay, Disable tracking, Enable API debug logging
- **Amazon Alexa:** Block analytics & tracking, Disable Bugsnag, Rename shared permissions
- **Bookclubs:** Block analytics & tracking. Off by default: GmsCore support
- **CARROT Weather:** Hide ads. Off by default: Block analytics & tracking
- **Fetch Rewards:** Block analytics & tracking, Disable Pairip license check
- **Groupon:** Block ads, Hide sponsored deals, Strip affiliate links, Hide prompts and pop-ups, Block analytics & tracking. Off by default: Disable auto-updates
- **iHeartRadio:** Block analytics & tracking. Off by default: Mute ads
- **Krazy Coupon Lady:** Strip affiliate links, Hide rating prompt, Block analytics & tracking. Off by default: GmsCore support, Disable auto-updates
- **Newsweek:** Hide prompts and pop-ups. Off by default: Block analytics & tracking, Route traffic through a proxy
- **Xbox:** Block analytics & tracking

### New patches for supported apps

### Streaming

- **Disney+:** Force highest quality, Keep playing in the background (experimental). Both are off by default. Force highest quality signs in to Disney+ as an Android TV, because Disney+ limits phones to 720p.
- **ESPN** and **Peacock:** Force highest quality (off by default)
- **HBO Max:** Hide upsell messages (experimental). Force highest quality (off by default) replaces Video quality and Force decode capability.
- **Netflix:** Hide pause ads, Hide content advisory, Remove bitrate cap. All are off by default.
- **Paramount+:** Hide upgrade prompts (experimental). Off by default: Hide premium upsells

### Shopping

- **Walmart:** Shopping list tools, In-store tools. Off by default: Price history, which stays on your phone

### Dating

- **Bumble:** Hide typing and read status (off by default)
- **Hinge:** Hide premium upsells (off by default)

### Patches for any app

All three are off by default.

- **Hide device identifiers** hides details about your phone from an app. It replaces the separate patch that some apps had.
- **Hide marketing pop-ups** hides the pop-ups that apps show through Braze or Airship. Push notifications still arrive.
- **Reject cookie consent** answers OneTrust and Sourcepoint banners with "Reject all" before they are shown.

### Improvements

- **Block analytics & tracking** is now named after each app, such as "Block CNN analytics & tracking". If you saved a patch selection, check it before you patch.
- **On by default now:** Dark mode in Checkout 51, CNBC, DealSeek, and RetailMeNot, and the patches that hide promotions in CNBC, The Straits Times, White House, and YouTube TV.
- **Apple TV:** Auto-skip intro and recap now recognizes over 30 languages.
- **HBO Max:** Skip ads keeps full quality, and Auto-skip also skips the promos before a title.
- **Hide rating prompt** also stops the prompts and surveys of the Apptentive feedback service.
- **Yahoo News:** Hide pop-ups also stops the app announcements at launch.
- **Fox News:** Hide prediction markets takes effect again.
- **Walmart** and **Sam's Club:** Search results show when Disable AI is on.

### Paused apps

FreeDrama and Zedge are not in this release.

### Newer app versions

<details>
<summary>63 apps now have patches for a newer version</summary>

ABC News 8.103.0 · Al Jazeera 12.4.0 · Amazon Shopping 32.21.0.100 · AP News 6.34 · Apple TV 3.2.0 · The Athletic 13.163.0 · BBC 2026.12.0 · BJ's Wholesale Club 15.16.0 · Bumble 5.496.0 · CNA 4.5.3 · CNN 26.25.0 · Consumer Reports 5.26.0-1348 · The Daily Wire 3.6.0 · DealSeek 1.69.1 · Disney+ 26.23.1+rc1-2026.12.17 · DrawNames 1.81.37 · The Economist 4.118.0 · ESPN 8.32.1 · Flipp 117.0.0 · Fox News 5.55.0 · Fox One 1.29.0 · GoWish 9.3.11 · HBO Max 22.2.1.2 · The Home Depot 8.2.13 · JustWatch 26.51.2 · Lowe's 26.12.4 · Mint Mobile 2.3.44 · Moviebase 7.8.1 · NBA 1.6.0 · NBC News 15.1.1 · Netflix 9.96.1 · The New York Times 12.4.0 · NewsBreak 26.51.1 · NFL 61.0.25 · NYT Games 6.53.0 · Paramount+ 17.6.0 · PBS 5.28.0 · Plex 2026.24.1 · Prime Video 3.0.485.4147 · RetailMeNot 10.2.1 · Reuters 8.2.1 · Sam's Club 26.12.20 · Settings Home 1.7.0 · SiriusXM 2612.3.0 · Slickdeals 6.39.0 · South China Morning Post 7.2.11 · Starz 6.12.4 · Substack 3.19.1 · Target 2026.44.1 · Truth Social 1.29.1 · Tubi 10.50.1 · Visible 3.0.10 · Walgreens 119.1 · The Wall Street Journal 15.15.0.46456 · Walmart 26.49 · Watch Duty 2026.12.17 · The Weather Channel 16.33.0 · WebMD 11.38.0.17448597 · White House 47.8.1 · Xfinity 6.17.0-3 · Yahoo Finance 26.25.1 · Yahoo News 103.0.0 · YouTube TV 10.50.3

</details>

## [1.3.1](https://github.com/semicoloncolonel/mobile-enhancement-patches/compare/v1.3.0...v1.3.1) (2026-12-12)


### Bug Fixes

* Bump CVS, Lowe's, NYT Games, Peacock, Prime Video, Recreation.gov, Shudder, and Visible ([ce14968](https://github.com/semicoloncolonel/mobile-enhancement-patches/commit/ce14968548c642670e1ee8df1546474a28f9b1b1))

# [1.3.0](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.3...v1.3.0) (2026-12-08)

This release adds 19 apps, for 117 in total. It also brings new playback patches to most streaming apps and updates 47 apps to newer versions.

Patches marked *off by default* must be turned on in Morphe Manager. *Experimental* means not yet confirmed on every device.

### Highlights

- **19 new apps**, among them Bumble, Hinge, Sam's Club, The Economist, The Weather Channel and Zedge.
- **Streaming playback:** auto-skip intros, skip "Are you still watching?", respect the rotation lock, and strip tracking from shared links. These cover Disney+, HBO Max, Netflix, Prime Video, Peacock and more.
- **Paramount+** now also supports the international app.
- **Spoof signature**, a new patch for any app, for apps that close when they detect a re-signed install.

### New apps

Most new apps also include optional privacy patches: Block analytics & tracking, Hide device identifiers and Disable auto-updates. Where the app needs them, they also include GmsCore support and Route traffic through a proxy. Each list below names only the patches specific to that app.

**News and reading**
- **The Economist:** Skip ads, Hide prompts and pop-ups. Off by default: Disable AI
- **The Athletic:** Skip ads, Hide rating prompt
- **The Business Times:** Skip ads
- **NYT Cooking:** Skip ads, Hide rating prompt. Off by default: Library pass reminder
- **NYT Games:** Skip ads, Hide rating prompt. Off by default: Library pass reminder, Unlock premium features
- **Medscape** and **WebMD:** Skip ads

**Shopping**
- **Sam's Club:** Hide sponsored listings, Hide rating prompt. Off by default: Disable AI
- **BJ's Wholesale Club:** Hide sponsored products, Hide rating prompt
- **DrawNames:** Strip affiliate links
- **GoWish:** privacy patches only

**Dating**

All of these are off by default.
- **Bumble** and **Bumble For Friends:** Remove ads, Hide upsells, Hide rating prompt
- **Hinge:** Hide rating prompt

**Weather and safety**
- **The Weather Channel:** Hide premium upsells, Hide rating prompt, Block analytics & tracking. Off by default: Unlock premium features
- **Watch Duty:** Hide prompts and pop-ups. Off by default: Unlock local features

**Entertainment and other apps**
- **FreeDrama:** Skip ads
- **Zedge Wallpapers & Ringtones:** Skip ads, Hide upsells and prompts. Off by default: Force local entitlement
- **Beta Maniac:** Off by default: Unlock Premium

FreeDrama, Zedge and Beta Maniac include the Pairip patches they need to run once patched.

### New patches for supported apps

#### Streaming

Unless a note says otherwise, these are off by default and experimental.

| Patch | Apps |
| --- | --- |
| Auto-skip intros, recaps or credits | AMC+, Disney+, Fawesome, HBO Max, MGM+, Paramount+, Peacock, Prime Video, Shudder, Starz, Tubi, Viki |
| Skip "Are you still watching?" | Disney+, Fandango at Home, HBO Max, Paramount+, PBS, Prime Video, Starz, Tubi |
| Respect rotation lock | Fandango at Home, Fawesome, Fox One, HBO Max, MGM+, Peacock, Starz, Sundance Now |
| Strip tracking from shared links | ESPN, Fandango at Home, Netflix, NFL, Prime Video, Tubi, Xumo Play, YouTube TV |
| Background audio | Fox One, NFL |
| Picture-in-picture | Movies Anywhere, Viki |
| Skip ads | Netflix |
| Force highest quality (not experimental) | Apple TV, MLB, NBA, Viki. On by default for Pluto TV |

Also new:
- **Paramount+ (international app):** Skip ads, Enable picture-in-picture, Force highest quality, Skip launch video. Off by default: Auto-skip intro, Skip "Are you still watching?"
- **Tubi:** Load local subtitles
- **CNN:** Disable autoplay (off by default)

#### News

- **BBC, Reuters, Yonhap News English:** Skip cookies
- **AP News:** Skip ad personalization
- **CNA:** Skip ads, Hide games
- **South China Morning Post:** Skip tracking notice, Suppress Piano paywall
- **The Straits Times:** Hide article sections. Off by default: Hide subscribe banner, Route traffic through a proxy
- **The New York Times:** Unlock premium features (off by default)

#### Other

- **Libby:** Volume buttons turn pages, Block analytics & tracking (both off by default)

### Patches for any app

- **Spoof signature** (off by default): shows an app its original signature when it checks itself, so apps that close after being re-signed keep running.

### Newer app versions

<details>
<summary>47 apps now have patches for a newer version</summary>

ABC News 8.102.0 · Al Jazeera 12.3.0 · AMC+ 3.10.0 · AP News 6.33 · Best Buy 26.12.10 · CVS 26.11.50 · DealNews 10.7.4 · Disney+ 26.22.0 · ESPN 8.31.0 · Fawesome 21.6 · Fox Local 7.24.0 · Fox One 1.28.0 · Hulu 6.36.0 · JustWatch 26.48.1 · Kanopy 6.33.0 · Koupon 3.1.10 · MGM+ 243.0 · MLB 26.23.0 · MS NOW 14.8.0 · NBA 1.5.0 · Netflix 9.94.0, 9.95.0 · NewsBreak 26.46.2, 26.49.0 · NFL 61.0.23 · Paramount+ 17.5.0 · Peacock 7.11.25 · Plex 2026.23.1 · Pluto TV 17.5.0 · Prime Video 3.0.482, 3.0.483 · Recreation.gov 2.2.70 · South China Morning Post 7.2.10 · Starz 6.12.3 · Substack 3.16.0 · T-Life 12.6.0 · The Daily Wire 3.5.25 · The Home Depot 8.2.9 · The New York Times 12.2.0 · The Wall Street Journal 15.14.0 · The Washington Post 7.21.1 · theScore 26.17.0 · Truth Social 1.29.0 · Tubi 10.46.1, 10.48.0 · Visible 3.0.8 · White House 47.7.13 · Xfinity 6.16.1 · Yahoo Finance 26.24.0 · Yahoo News 101.0.0, 101.0.1 · YouTube TV 10.49.0

</details>

# [1.3.0-dev.91](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.90...v1.3.0-dev.91) (2026-12-08)


### Bug Fixes

* **The New York Times:** disable Unlock premium features by default ([2ab9468](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2ab94689f87848ffaa4029e332854217847bca80))


### Features

* **The New York Times:** add experimental Unlock premium features patch ([afe763b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/afe763b61839fe92a50ff9b2eff570fac1ea782a))


### Reverts

* **The New York Times:** remove Unlock premium features from main ([d37828a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d37828a75da859dc5e75708579a8e54f073015d3))

# [1.3.0-dev.90](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.89...v1.3.0-dev.90) (2026-12-08)


### Bug Fixes

* **Beta Maniac, Zedge, Watch Duty:** Turn off the unlock patches by default ([5f956b0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5f956b088a3e0098f7b61d37cdab8d02cdba8a0c))
* **NYT Games, The Weather Channel:** Turn off Unlock premium features by default and document it ([12f8cd2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/12f8cd2bf3e25f9a81ddf01c34b6d9d35ba3d545))


### Reverts

* Revert "feat: Add Reject Sourcepoint consent" ([6a9134c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6a9134ce221a45aaf23732e05dfa08ea5e3cb3e1))
* Revert "fix: Match a renamed message model in Hide Braze in-app messages" ([2a223b8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2a223b87dd5073d3e5690caee4d4ecd37ed11194))
* Revert "Merge pull request [#408](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/408) from semicoloncolonel/c/onetrust-universal" ([7bc853d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7bc853d8bd51754aacf050ee7c985aea84509bd7))
* Revert "Merge pull request [#409](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/409) from semicoloncolonel/feat/universal-sdk-patches" ([0045cfb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0045cfb8a2264110d1c1578a2fd4ac0a307a06e0))
* Revert "Merge pull request [#412](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/412) from semicoloncolonel/fix/rating-prompt-already-blocked" ([248b95b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/248b95bd11bedf85b3b592c2f17e99da5fa78680))
* Revert "Merge pull request [#413](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/413) from semicoloncolonel/feat/alexa" ([976df96](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/976df9644561e2b204bcd37d72fb9f5084a2b67a))

# [1.3.0-dev.89](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.88...v1.3.0-dev.89) (2026-12-08)


### Bug Fixes

* **Bumble, Hinge:** Accept Bumble 5.495.0 build 4159 and Hinge 10.15.0 ([77327a2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/77327a201fa7f648b1d7f48acc05652a62c8eb4a))
* Keep Hide upsells and Reject Sourcepoint consent extension entry points ([9c82e34](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9c82e3444710329bbf617fd719c0106f734c833c))
* Match a renamed message model in Hide Braze in-app messages ([a38e93a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a38e93a785c54cf109823f37e63a1c4332e2b8fe))


### Features

* Add Reject Sourcepoint consent ([540f098](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/540f0982d4fc11ea7edf3e74c9a55d28dae90dcb))
* **Bumble, Hinge:** Add Hide rating prompt ([06abeac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/06abeac9db3b7ea189080920fd23feba15fc10b8))
* **Bumble, Hinge:** Block Snowplow, logz.io, GIPHY analytics and Split events ([32af8d0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/32af8d0f01387a1cb18bb98716ae512b1384db7e))
* **Bumble:** Add Hide upsells ([abd6bea](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/abd6beab73530e01fa61bbd51c03f65bddf6ddef))

# [1.3.0-dev.88](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.87...v1.3.0-dev.88) (2026-12-08)


### Bug Fixes

* Mark older Prime Video and Yahoo News versions as stable ([9aa30c5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9aa30c5219a7f92eefc9cf5e6c39fad465853475))
* testing the latest Google Play releases of 16 apps ([c286441](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c286441c13e17bfde212707d0e77d4d444ccfae0))

# [1.3.0-dev.87](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.86...v1.3.0-dev.87) (2026-12-08)


### Bug Fixes

* **Amazon Alexa:** Refuse base.apk with the setup patch alone, and correct the analytics description ([db0b03c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/db0b03cadb9362bd38df4a411c164e1eae9292fd))


### Features

* **Amazon Alexa:** Add experimental Block analytics & tracking and Disable Bugsnag ([f5da7e8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f5da7e83ec6e8a29e178c23c970652d7eb84774e))

# [1.3.0-dev.86](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.85...v1.3.0-dev.86) (2026-12-08)


### Bug Fixes

* Accept rating calls another patch already blocked in Hide Google Play rating prompt ([a22035c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a22035cb95d22dd268dff141bd8ab38342c85b9e))

# [1.3.0-dev.85](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.84...v1.3.0-dev.85) (2026-12-08)


### Features

* Add experimental Hide Braze in-app messages for any app ([b2ee926](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b2ee9262d207e02dcf2d7aca10bddc92d2998d16))
* Add experimental universal rating, Airship, and attribution patches ([d70a113](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d70a113df5559a480592baaa2f45b9e3275a326f))

# [1.3.0-dev.84](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.83...v1.3.0-dev.84) (2026-12-07)


### Bug Fixes

* testing Xinhua News 5.4.3 ([c252152](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c25215235bc884f4b4656104e27eb861c15ce0ad))


### Features

* Add experimental Reject OneTrust consent for any app ([cbdd060](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cbdd06029f4b6d8895f8c10c5472b712a9a7a697))

# [1.3.0-dev.83](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.82...v1.3.0-dev.83) (2026-12-07)


### Bug Fixes

* testing The Economist 4.116.0 ([0561fd6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0561fd6edee2d37f69e886770c8ffb00fcb98d57))

# [1.3.0-dev.82](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.81...v1.3.0-dev.82) (2026-12-07)


### Bug Fixes

* **Disney+, AMC+:** Patch the newest Disney+ and AMC+ releases ([05ead77](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/05ead77ef1be616392fe3d031ac6a2322bfd5e9d))
* **MGM+:** Let Skip ads and Remove social sign-in patch 243 ([8c177d5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8c177d53f46b9758b60722e45bc7d7262a35c50b))

# [1.3.0-dev.81](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.80...v1.3.0-dev.81) (2026-12-07)


### Bug Fixes

* Fix the screen in place when auto-rotate turns off during playback ([351195a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/351195ab75439e5fe1c1860e4f4024d96734d361))
* Keep the FixedRotationLock and PictureInPicture extension classes ([ceff3cb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ceff3cb3d9e78e02f0c0cbe06afb053b8ab80b51))


### Features

* Add experimental Strip tracking from shared links ([78991fe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/78991fe05fc73dff3bde89952c98d9b209f6e6af))
* **Fandango at Home, Fox One:** Add experimental Respect rotation lock ([2607ada](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2607adaa1ef8e335ab0a170575cdf1f7844a057e))
* **Fox One, NFL:** Add experimental Background audio ([3f8d182](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3f8d182280460c9ad9aabf16f42242e1f1e521f6))
* **Movies Anywhere:** Add experimental Picture-in-picture ([b6d72d5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b6d72d598f189c39f8f8b291b7b659ecd71b5879))
* **PBS, Fandango at Home:** Add experimental Skip Still watching ([c1174eb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c1174eb6fa48fb948b851db7a3ad406770cab51e))

# [1.3.0-dev.80](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.79...v1.3.0-dev.80) (2026-12-07)


### Features

* Add experimental player features for eight streaming apps ([3b30142](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3b3014234044641b9d56394c69434426e65536e6))

# [1.3.0-dev.79](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.78...v1.3.0-dev.79) (2026-12-07)


### Features

* **Disney+:** Add experimental auto-skip and Skip Are you still watching ([71f215f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/71f215fa2cadfce37607da9dc7a51051479b0155))
* **HBO Max:** Add experimental auto-skip, Skip Are you still watching, and Respect rotation lock ([136f5f9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/136f5f90d5155021ff2bee7c7826a722c9db7f6f))
* **Paramount+:** Add experimental auto-skip intro and Skip Are you still watching ([ecbae12](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ecbae124e835dba7a14ac6ff881ae8c72ffc26c6))
* **Peacock:** Add experimental auto-skip and Respect rotation lock ([db2f5b6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/db2f5b652e8794f2f8de1c33a9e5fcc1319b6bb1))
* **Prime Video:** Add experimental auto-skip and Skip Are you still watching ([916faa4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/916faa4476b29698eb749f618df48f5714583264))

# [1.3.0-dev.78](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.77...v1.3.0-dev.78) (2026-12-07)


### Bug Fixes

* **Zedge:** Refuse to patch versions the Pairip recovery does not support ([c013047](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c0130478d02ce2dcadb60bccafcc7bebc2bd842a))


### Features

* **Zedge:** Add Hide upsells and prompts ([81c2c8e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/81c2c8e530fea80c4a0058a6fc5769309b090cce))

# [1.3.0-dev.77](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.76...v1.3.0-dev.77) (2026-12-07)


### Bug Fixes

* **Sam's Club, BJ's Wholesale Club:** Add both apps to the issue forms, the apps list, and the README counts ([1c32183](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1c32183047eef269eafd6457b8a691e363872bd7))
* **Tubi:** Check the Local file row in the captions menu ([064cfb8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/064cfb81907d162d844d3697b732fe6f986a1023))
* **Tubi:** Read the picked subtitle file off the main thread ([98317c0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/98317c0ad9ed47ae356fd70c99ba17491fd7dd36))


### Features

* **Sam's Club, BJ's Wholesale Club:** Add support for Sam's Club 26.11.50 and BJ's Wholesale Club 15.15.0 ([0bf4fe2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0bf4fe2adc1fa677679a539b4e2ca51a8550d8ba))
* **Tubi:** Add Load local subtitles ([3bb9717](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3bb97176f54809ef76b1e7e3fb3fc57a0d0a1e89))

# [1.3.0-dev.76](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.75...v1.3.0-dev.76) (2026-12-06)


### Features

* **NYT Games, NYT Cooking:** Add the Library pass reminder ([32453cd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/32453cdd420453c2cbe77ef28ee134b3247db0a6))

# [1.3.0-dev.75](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.74...v1.3.0-dev.75) (2026-12-06)


### Bug Fixes

* **The New York Times:** Remind every three hours, and start over after a reinstall ([0bc7832](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0bc7832625413365dbb59be35085b3c462eab0d6))

# [1.3.0-dev.74](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.73...v1.3.0-dev.74) (2026-12-06)


### Bug Fixes

* **The New York Times:** Library pass reminder reads the account level on each foreground ([9151f35](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9151f3516af96a39009e37ae1aad69552cb7db0d))
* **The New York Times:** Name the NYTimes Library Pass in the reminder ([4f4ffbe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4f4ffbec0523c7e7581f87d2c461c33c335e4c80))


### Features

* **The New York Times:** Keep the Library Pass reminder as a notification when it is dismissed ([a55af41](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a55af41605617dec844d824f1e63e2983c4f61cc))

# [1.3.0-dev.73](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.72...v1.3.0-dev.73) (2026-12-05)


### Bug Fixes

* testing The Home Depot 8.2.9 ([b478620](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b47862072639a59aa533f1804246d42e497f3670))

# [1.3.0-dev.72](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.71...v1.3.0-dev.72) (2026-12-05)


### Bug Fixes

* **CVS:** Find the Hide sponsored listings hooks in 26.11.50 ([5c9273d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5c9273d74e70c867a99b1d112367cf2270907273))

# [1.3.0-dev.71](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.70...v1.3.0-dev.71) (2026-12-05)


### Bug Fixes

* testing The Athletic 13.161.0, White House 47.7.13 ([13bc05f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/13bc05f1c557a9195c853c31443c4d299af6c24d))

# [1.3.0-dev.70](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.69...v1.3.0-dev.70) (2026-12-05)


### Reverts

* **NYT Cooking, The Athletic:** remove Unlock premium features ([9499ab7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9499ab7f73e84b6cc20cbb5ffc47724b86ff1c04))

# [1.3.0-dev.69](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.68...v1.3.0-dev.69) (2026-12-05)


### Bug Fixes

* **NYT Cooking, The Athletic:** target NYTEntitlementDetail for entitlement checks ([b8cd54f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b8cd54f128becb1f746941bf3e888fbe2a71ce29))

# [1.3.0-dev.68](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.67...v1.3.0-dev.68) (2026-12-05)


### Features

* **NYT Cooking, The Athletic:** add experimental Unlock premium features patches ([adf6d6b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/adf6d6b5488a44faf28c74b56ad4c960d8a52e89))
* **The New York Times:** add experimental Unlock premium features patch ([2048e71](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2048e71374e3caf45f477465aee8f8e3bdd9f6ae))

# [1.3.0-dev.67](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.66...v1.3.0-dev.67) (2026-12-05)


### Features

* **NYT Cooking, The Athletic:** Add support for NYT Cooking 2.144.0 and The Athletic 13.160.0 ([0ba4e95](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0ba4e95ad4f756e026e10fc6a4e4cb0ed7c684b5))

# [1.3.0-dev.66](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.65...v1.3.0-dev.66) (2026-12-05)


### Bug Fixes

* **NYT Games:** remove trailing junk from UnlockPremiumFeaturesPatch ([ddff303](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ddff30389b513e14e081f4b7052dc53661427dce))


### Features

* **NYT Games:** add experimental Unlock premium features patch ([52565a0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/52565a05d084eca72bb2870d32fb15c4dcfcda4b))
* **NYT Games:** Add support for NYT Games 6.51.0 ([f144b25](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f144b25a89704afd7d62b7488c1e520b49218d73))

# [1.3.0-dev.65](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.64...v1.3.0-dev.65) (2026-12-05)


### Bug Fixes

* **The Weather Channel:** remove trailing junk from UnlockPremiumFeaturesPatch ([554c321](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/554c3215fd311abba6f7083b937e920bf8d5a8b1))


### Features

* **The Weather Channel:** add experimental Unlock premium features patch ([0503955](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/05039554934c20f6e51f6348f17c14f8c065c8d3))
* **The Weather Channel:** Add support for The Weather Channel 16.31.0 ([9c9a8df](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9c9a8dfa4c56445802b85c2f3f22d9d22873bcc8))

# [1.3.0-dev.64](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.63...v1.3.0-dev.64) (2026-12-05)


### Features

* **Watch Duty:** Add local feature unlocks ([8d40dd4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8d40dd4748f6cd6896ec351c566fb7c425c24fd3))
* **Watch Duty:** Add support for Watch Duty 2026.11.18 ([ee5d7e2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ee5d7e25e579e0e462fe3e77f17baf791c28fda8))

# [1.3.0-dev.63](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.62...v1.3.0-dev.63) (2026-12-05)


### Features

* **Bumble:** Add GmsCore support to Bumble and Bumble For Friends ([683bcc5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/683bcc55ee3b0811a5794e54fcd197515c4ef9e8))

# [1.3.0-dev.62](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.61...v1.3.0-dev.62) (2026-12-05)


### Features

* **The Economist:** Add support for The Economist 4.114.0 ([ddb9942](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ddb9942afa8e40903179f8b2a6ca8f256553b36a))

# [1.3.0-dev.61](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.60...v1.3.0-dev.61) (2026-12-05)


### Bug Fixes

* **AMC+:** Hold registered players weakly ([3716266](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3716266dafe17802ed32d539b62308302f90c06c))
* **AMC+:** Skip ads supports 3.10.0 ([33647e5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/33647e563d43c112a51fb46b6bf81eb10715eb01))

# [1.3.0-dev.60](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.59...v1.3.0-dev.60) (2026-12-05)


### Bug Fixes

* **Bumble, Hinge:** Stop every AppsFlyer start overload ([8961be7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8961be795fc407c6f4e48c6523f49f7e897bbdd8))


### Features

* **Bumble For Friends:** Add support through the Bumble patches ([66159fe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/66159fed48b9b4aeef3dbd76fab958c220eb3a9f))
* **Medscape, WebMD:** Add GmsCore support ([79cb7ce](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/79cb7cec460ff15b067650758e4818249d4a8874))

# [1.3.0-dev.59](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.58...v1.3.0-dev.59) (2026-12-04)


### Bug Fixes

* testing DrawNames 1.81.28, JustWatch 26.48.1 ([61ea40c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/61ea40ca3f7a874fd1fb0797a522eadc256ebeee))

# [1.3.0-dev.58](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.57...v1.3.0-dev.58) (2026-12-04)


### Features

* **Paramount+:** Support the international app (com.cbs.ca) ([68f37e9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/68f37e907a9b55b3b4b484b9b093aff9fce6932c))

# [1.3.0-dev.57](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.56...v1.3.0-dev.57) (2026-12-04)


### Features

* **Medscape, WebMD:** Skip ads through the shared WebMD ad SDK ([428e7c4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/428e7c452e9159f08241ffa41b7943bfba78591a))

# [1.3.0-dev.56](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.55...v1.3.0-dev.56) (2026-12-04)


### Bug Fixes

* **CBS News:** Hide the sticky banner box on section tabs ([2dde8a1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2dde8a175374bcdcdfd8dfa62c8a776b8c964aee))

# [1.3.0-dev.55](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.54...v1.3.0-dev.55) (2026-12-04)


### Features

* **Yahoo Finance:** Disable AI removes the daily brief ([c59a655](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c59a655b2e7c915dbcc4edf770343bbaa5ac54fa))

# [1.3.0-dev.54](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.53...v1.3.0-dev.54) (2026-12-04)


### Bug Fixes

* **GmsCore support:** Send Credential Manager sign-in to GmsCore when R8 strips its log text ([d39e128](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d39e128ba7457e23499f597169695fe00c45c256))

# [1.3.0-dev.53](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.52...v1.3.0-dev.53) (2026-12-04)


### Bug Fixes

* **Netflix:** Target 9.95.0 build 3 and fix Auto-skip and Keep playing in the background ([883109c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/883109ca9ec510ca54f8ebfe64a920bbe4fb8071))
* **Yahoo Finance:** Target 26.24.0 and fix Skip ads and Hide prompts and pop-ups ([59d0c3f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/59d0c3f10c366e5fbec07e4cb940ce6e2c1f1b9e))

# [1.3.0-dev.52](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.51...v1.3.0-dev.52) (2026-12-04)


### Bug Fixes

* testing AP News 6.33 PROD, Disney+ 26.22.0+rc3-2026.12.02, Hulu 6.36.0+19534463-google, NFL 61.0.23, The Daily Wire 3.5.25, theScore 26.17.0, Xfinity 6.16.1-4 ([c2d8607](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c2d860744e234c2ab351a17f247e41a643c190a8))
* **The Washington Post:** Leave no gaps where feed ads were ([1159cb2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1159cb2cf91fa11ce55514174134e750ee9556c3)), closes [#344](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/344)

# [1.3.0-dev.51](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.50...v1.3.0-dev.51) (2026-12-04)


### Features

* **issues:** Label bug reports and enhancement requests by priority ([5cf3f81](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5cf3f8164136013b57b0da434be5bbd467f35b46))

# [1.3.0-dev.50](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.49...v1.3.0-dev.50) (2026-12-04)


### Features

* **Reuters:** Add Skip cookies ([49bc399](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/49bc3997b11ba2c896043527a8677a36fecee265))

# [1.3.0-dev.49](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.48...v1.3.0-dev.49) (2026-12-04)


### Bug Fixes

* **Reuters:** Keep hidden bottom tabs reachable from the Menu ([4313a22](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4313a2263cf55ce7958d5c7a45ca837094e531ca))
* **The Business Times:** Remove the Taboola recommendations at the end of articles ([9ef9e46](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9ef9e46b461e2fee99c9dfae2cc6f4818d11d1c8)), closes [#274](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/274)
* **The Straits Times:** Collapse the Recommended buys shopping widget ([d0de08b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d0de08bac28f67b9d91868bf7fbbc3b063ff8d6e))


### Features

* **SCMP:** Hide the subscribe card at the end of locked articles ([a1d9db8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a1d9db82e22fbd2ccf55c607bb49209e5d6c6b36))

# [1.3.0-dev.48](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.47...v1.3.0-dev.48) (2026-12-04)


### Features

* **The Business Times:** Add Skip ads and Hide device identifiers ([a26027d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a26027d9ccd178f6a53f685df0fa652bbbaedd7a)), closes [#274](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/274)

# [1.3.0-dev.47](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.46...v1.3.0-dev.47) (2026-12-04)


### Bug Fixes

* **SCMP:** Match the paywall sheet lambda by its field name ([a53b967](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a53b967d8351aec428fd05c0a6652c10f0f32b7b))

# [1.3.0-dev.46](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.45...v1.3.0-dev.46) (2026-12-04)


### Bug Fixes

* **Yahoo Finance:** Remove the ad cards in the quote page News tab ([b8cc715](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b8cc7158501d32bd05ae7c2a26de2a9f0df806a3)), closes [#333](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/333)

# [1.3.0-dev.45](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.44...v1.3.0-dev.45) (2026-12-04)


### Features

* **BBC: World News & Stories:** skip the privacy screen with Reject all ([51c0999](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/51c0999b06cdb08c87a090df098265677fb7ac20))

# [1.3.0-dev.44](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.43...v1.3.0-dev.44) (2026-12-04)


### Bug Fixes

* **aljazeera:** Remove the news live-blog ad between live updates ([85defe5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/85defe5bb985815e3bc15e91182816b01b7184f0))

# [1.3.0-dev.43](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.42...v1.3.0-dev.43) (2026-12-04)


### Features

* **The Straits Times:** Hide the Taboola and Recommended buys sections, and blank the subscribe banner ([76db4d3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/76db4d3aad44aea4eb28f10d6faea6ecc4393cd6)), closes [#307](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/307)

# [1.3.0-dev.42](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.41...v1.3.0-dev.42) (2026-12-04)


### Bug Fixes

* **amc:** Target AMC+ 3.10.0 for the generic patches ([ba659e9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ba659e92f95484024d5672c622319bb05383df00)), closes [#312](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/312)

# [1.3.0-dev.41](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.40...v1.3.0-dev.41) (2026-12-04)


### Bug Fixes

* **WSJ:** Support 15.14.0 and find Airship's relocated in-app feed ([43b9ab9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/43b9ab9c22bb0cda7164410c0592bb49d6f84453)), closes [#321](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/321)
* **Yahoo Finance:** Remove the ad slots above and below the quote page chart ([361e9fa](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/361e9fa8d1297b8d3e5980373579fb64f1dd061a)), closes [#308](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/308)


### Features

* **Pluto TV:** add 17.5.0 target ([3c36339](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3c3633952623b7d969aa6f3d81280ad961a728af)), closes [#319](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/319)
* **SCMP:** Skip the app tracking notice on launch ([b0c571e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b0c571e2cf4fbd077f3e75868481df4e66d6e1c0))

# [1.3.0-dev.40](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.39...v1.3.0-dev.40) (2026-12-03)


### Bug Fixes

* **Slickdeals:** Look up the renamed kotlin.Unit field instead of hardcoding INSTANCE ([1bc53ab](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1bc53ab0e1a65c92538318a2618cac77f912494f))

# [1.3.0-dev.39](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.38...v1.3.0-dev.39) (2026-12-03)


### Bug Fixes

* testing Fox One 1.28.0, Kanopy 6.33.0, NBA 1.5.0, NewsBreak 26.49.0, Paramount+ 17.5.0, Peacock 7.11.25, The New York Times 12.2.0, Visible 3.0.8 ([ad3f281](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ad3f2815aee8ec280f988b9dbebbe604a9b6446c))

# [1.3.0-dev.38](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.37...v1.3.0-dev.38) (2026-12-03)


### Bug Fixes

* **cnn:** keep the user's own mute when masking in-video ads ([ab456a6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ab456a601878b700066f07396ba30bb2371a4478))


### Features

* **cnn:** mask the in-video ads on on-demand clips ([2282a99](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2282a994216d78b7e438ec30e50c23b519e977ac)), closes [#294](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/294)

# [1.3.0-dev.37](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.36...v1.3.0-dev.37) (2026-12-03)


### Features

* **cnn:** add Disable autoplay patch ([15e2c74](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/15e2c745c9a1816bd94c66ef2f91cbb1b41ef394)), closes [#293](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/293)

# [1.3.0-dev.36](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.35...v1.3.0-dev.36) (2026-12-03)


### Bug Fixes

* **scmp:** suppress paywall sheet and web template (experimental) ([63405f8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/63405f868dea6f15ceacbfd6485ed1bd5916ee1a))

# [1.3.0-dev.35](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.34...v1.3.0-dev.35) (2026-12-03)


### Bug Fixes

* **scmp:** suppress paywall bottom sheet (experimental) ([c9329a9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c9329a9062546b0d536392bae1252d55ddcd6dd6))

# [1.3.0-dev.34](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.33...v1.3.0-dev.34) (2026-12-03)


### Features

* **scmp:** suppress Piano paywall template (experimental) ([f0115bc](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f0115bcd89d19c16103069ed32fab54731a68ccd))

# [1.3.0-dev.33](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.32...v1.3.0-dev.33) (2026-12-03)


### Features

* **scmp:** suppress Piano paywall template (experimental) ([93ee86a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/93ee86a9ad6ce3d89965114a03e4b5172e3eda94))

# [1.3.0-dev.32](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.31...v1.3.0-dev.32) (2026-12-02)


### Features

* **gowish:** add 9.3.8 target and record signing certificate ([7465c10](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7465c10ebb90992e149480df8a613bfe8989d90e))

# [1.3.0-dev.31](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.30...v1.3.0-dev.31) (2026-12-02)


### Bug Fixes

* testing NewsBreak 26.46.2, Recreation.gov 2.2.70, Starz 6.12.3, Substack 3.16.0, Tubi 10.48.0, Yahoo News 101.0.0 ([5aa024e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5aa024e099079138e116d7a5d8fd57fa59b4b927))

# [1.3.0-dev.30](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.29...v1.3.0-dev.30) (2026-12-02)


### Features

* **apnews:** add Skip ad personalization patch ([a934c95](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a934c95ebd528e772366bc6c5f25fa391173407d))

# [1.3.0-dev.29](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.28...v1.3.0-dev.29) (2026-12-02)


### Bug Fixes

* **all:** Spoof signature no longer recurses into itself (StackOverflow) ([0fd432e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0fd432e319f4bfe884d657c4a77c1ec5f2c0a060))

# [1.3.0-dev.28](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.27...v1.3.0-dev.28) (2026-12-02)


### Bug Fixes

* **Bumble, Hinge:** bundle extension in analytics patches; register apps ([58262eb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/58262ebac8a5fb0d287a6232e3ee5d3fc2e8b490)), closes [#277](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/277)


### Features

* **Bumble, Hinge:** add privacy patches, Bumble ad removal, Hinge GmsCore support ([8181763](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8181763072b25f10f4f25c6dd0cf4011ec04e5ba))

# [1.3.0-dev.27](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.26...v1.3.0-dev.27) (2026-12-02)


### Bug Fixes

* **all:** address Codex review on Spoof signature ([00d7eb3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/00d7eb3f05dced28bde1f40e6e646f3bc8e77a76))
* **all:** address second Codex review on Spoof signature ([31f9469](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/31f9469ef5fb5078fc801b6adea9fab42c947bcd))
* **all:** address third Codex review on Spoof signature ([bc4b91b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/bc4b91be25df8404fb51b4492f52cd77873a0ef8))


### Features

* **all:** add universal "Spoof signature" patch ([e852bc0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e852bc0607e7291c95228852b194238f691953d9))

# [1.3.0-dev.26](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.25...v1.3.0-dev.26) (2026-12-02)


### Bug Fixes

* **Visible:** target the Play versionCode for 3.0.7 ([57619f8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/57619f85a14a8fedcb3c8851b9bf421d1e2b4ca7))

# [1.3.0-dev.25](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.24...v1.3.0-dev.25) (2026-12-02)


### Bug Fixes

* **Viki:** target the Play versionCode for 26.23.0 ([3282eaa](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3282eaa0c0555d42c827ebf3229273c1677b4632))

# [1.3.0-dev.24](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.23...v1.3.0-dev.24) (2026-12-02)


### Features

* **Apple TV:** add Force highest quality ([38a89e3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/38a89e340d36c0d1f6ce98f4e219ada33c1551e6))
* **MLB:** add Force highest quality patch ([7f8b023](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7f8b0231bc31d91e9820f2d0b79eb2fe0d26512a))
* **NBA:** add Force highest quality ([1fb7d0e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1fb7d0ece2d4fe3b9e0463d783c4d6f668cdd957))
* **Pluto TV:** add Force highest quality patch ([686fb19](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/686fb19d9d283b8c06a5d7ee4c26b6b69f091f15))
* **Viki:** add Force highest quality ([053c957](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/053c95746c81fd205650b69e34a2e6a8915860e7))

# [1.3.0-dev.23](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.22...v1.3.0-dev.23) (2026-12-02)


### Bug Fixes

* **Paramount+:** lift self-imposed bitrate cap in Force highest quality ([3da12b8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3da12b80477cfd1318ae854498bf644664ae48fd))

# [1.3.0-dev.22](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.21...v1.3.0-dev.22) (2026-12-01)


### Bug Fixes

* **release:** hold back semantic-release major bumps in Dependabot ([4b725a3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4b725a3dfeef710192122bf070735aa17b521bf8))
* **release:** pin semantic-release to ^25 ([7764bb6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7764bb609802d094729c8996d8598dcd6fe655c5))
* **release:** use the correct Dependabot semver-major ignore type ([5826942](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5826942577902520fe9dfd7205723bf545918b60))


### Features

* **yonhap:** add Skip cookies patch ([aef302f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/aef302f085d0d1d15598921d402292eb342c22d0))

# [1.3.0-dev.21](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.20...v1.3.0-dev.21) (2026-12-01)


### Bug Fixes

* **Privacy:** never connect directly when the proxy fails ([aeab247](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/aeab24708b7047db37c2958accca141ed7686276))
* **Zedge:** compile the entitlement patch against the current Fingerprint API ([d8eb441](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d8eb441b091a923f822fe0ae6608f250f3c377f1))

# [1.3.0-dev.20](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.19...v1.3.0-dev.20) (2026-12-01)


### Features

* **CNA:** add Hide games patch ([6d5012d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6d5012de4e981fe1719a542174c750302c913fb1)), closes [#251](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/251)

# [1.3.0-dev.19](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.18...v1.3.0-dev.19) (2026-12-01)


### Features

* **Zedge:** add PairIP bypass and Skip ads, Block analytics, Hide device identifiers ([5e3de0d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5e3de0dc27eda80baec3dfafd8ec347eeed80e0b))

# [1.3.0-dev.18](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.17...v1.3.0-dev.18) (2026-12-01)


### Bug Fixes

* **Zedge:** port Unlock Zedge Plus to the Morphe patcher API ([04e238f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/04e238fa2793e361377846869499ce817045b701))

# [1.3.0-dev.17](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.16...v1.3.0-dev.17) (2026-12-01)


### Features

* **Netflix:** experimental Skip ads patch ([440190a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/440190a1e1c4f7cea34df4d8531f56b3ae661721))

# [1.3.0-dev.16](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.15...v1.3.0-dev.16) (2026-12-01)


### Bug Fixes

* **CNA:** collapse leftover ad slots on 4.5.2 ([4bf86d5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4bf86d5f6b522d587274386f84a1478e2cf9d00f)), closes [#244](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/244)
* **Privacy:** keep blocked hosts off the proxy ([8703435](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8703435e0f776bb2dede32ea01510ab39a87dd41))

# [1.3.0-dev.15](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.14...v1.3.0-dev.15) (2026-12-01)


### Bug Fixes

* **Netflix:** target 9.94.0 build 2 and make four patches version-resilient ([9e41052](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9e410520e7befb74a7798dc13f7fd8cb0660164b))

# [1.3.0-dev.14](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.13...v1.3.0-dev.14) (2026-12-01)


### Bug Fixes

* testing DrawNames 1.81.27 ([8fbeae3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8fbeae32fbfecfc6e41e44147b0b09e48235ea00))


### Features

* **Libby:** add Volume buttons turn pages ([6e4c5a0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6e4c5a0a6bf047156057c381eee2cd065148e5bc))

# [1.3.0-dev.13](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.12...v1.3.0-dev.13) (2026-12-01)


### Bug Fixes

* **Prime Video:** apply Disable AI on 3.0.483.1847 ([ee18cf9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ee18cf91165f152092f8e5dbf18d7b33b029c2f2))

# [1.3.0-dev.12](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.11...v1.3.0-dev.12) (2026-12-01)


### Bug Fixes

* Retry the request-match comment if it fails ([7cced8b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7cced8b1a2923e5f578c95661efcce594c99fc96))


### Features

* Add a community requests check against the feed ([14a4965](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/14a496528230a8fc5e75104038634125f65357cd))

# [1.3.0-dev.11](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.10...v1.3.0-dev.11) (2026-12-01)


### Bug Fixes

* **Plex:** remove the beta label from 2026.23.1 ([c450230](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c450230c5a2e22c6e80a2301f3223e8b9b26303d))

# [1.3.0-dev.10](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.9...v1.3.0-dev.10) (2026-12-01)


### Bug Fixes

* testing Plex 2026.23.1, South China Morning Post 7.2.10 ([e8e04fd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e8e04fdb719b2f5aacdb0ab48df938144ea7786e))

# [1.3.0-dev.9](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.8...v1.3.0-dev.9) (2026-11-30)


### Bug Fixes

* **CBS News:** keep the root-check bypass on mount installs ([cb384fd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cb384fd3c2411af1c1228aa45a0ceb9d9d19256b))
* **GoWish:** block trackers at the DNS layer too ([5ebafb1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5ebafb13eceb13a185e5bfbafe6d6232cc1b40cf))
* make Pairip and signature boot patches mandatory ([c21f434](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c21f434dc8ef2b6d6402103b2d5760a30f4e67ef))
* **Netflix:** make Bypass tamper protection mandatory ([3349ebe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3349ebe57a9235cd0c517ad0ae228dc831f1c839))


### Features

* **Beta Maniac, GoWish:** GmsCore support and Beta Maniac Pairip bypass ([6ea34ad](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6ea34adb51d4826c0ea6f31ce2b2f5fc21886ab6))
* **DrawNames:** strip affiliate links from gift finder and webshop redirects ([11c22bb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/11c22bb8e06c47901886d047933e59316fe75cd4))
* **FreeDrama:** add GmsCore support ([1d5169f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1d5169f54c9c97642e8554fa047be45d00b4a937))
* **Libby:** add Block analytics & tracking ([f704b6f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f704b6fddd3989b978de2d6b2e146a14746c4e20))

# [1.3.0-dev.8](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.7...v1.3.0-dev.8) (2026-11-29)


### Bug Fixes

* testing Al Jazeera 12.3.0, Prime Video 3.0.482.2447 ([6fd5d06](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6fd5d06860f436346dc4e5c0e842b8586623183e))

# [1.3.0-dev.7](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.6...v1.3.0-dev.7) (2026-11-29)


### Features

* **FreeDrama:** add the app with a static Pairip VM bypass ([399235f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/399235f36da8294fe7acad60d7490282688ceb17))

# [1.3.0-dev.6](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.5...v1.3.0-dev.6) (2026-11-29)


### Features

* **Tubi:** support 10.46.1 and drop the phone-build labels ([217f96b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/217f96b885a2c47f0d88293a2722795cfb781c7a))

# [1.3.0-dev.5](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.4...v1.3.0-dev.5) (2026-11-29)


### Bug Fixes

* **Netflix:** drop the 9.93.0 build 7 beta target ([359e966](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/359e966467ebf65bb288cdeaadaf477a202c278d))

# [1.3.0-dev.4](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.3...v1.3.0-dev.4) (2026-11-29)


### Features

* **news:** add CNA Skip ads, route The Straits Times through the proxy, and fix Application detection ([f0e58fe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f0e58fe3303cfe2c2fe59b8b70b7ed4139cab621))

# [1.3.0-dev.3](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-11-29)


### Features

* **DrawNames:** add the app with GmsCore support and block analytics ([7c8f0e6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7c8f0e655bbf6c3d5e266d3cd1c3ab06ae29674a))
* **GoWish:** add the app with a Block analytics & tracking patch ([d5d93e6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d5d93e6208d3808b61834a113d21973776b425a0))

# [1.3.0-dev.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-11-29)


### Bug Fixes

* **C-SPAN Now:** skip the cookie consent shown on first launch ([c17a796](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c17a796096bc2156052076919dfd32585cad731b))
* **CBS News:** collapse the ad slots that leave blank space ([734b42a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/734b42aa6d557869bd2f841bf65012288d41f1f0))
* **CGTN:** drop it from the issue forms and app counts ([8d97484](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8d974844b798b4a74cf41bcf305e0f0f460b6c44))
* **CGTN:** remove the app until its hardening can be bypassed ([90177ea](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/90177ea507c9f74139693a0de413792c067b62df))
* **CNA:** support 4.5.2 ([c16e66e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c16e66e5f50883194774407080c33993cae75e33))
* **The Straits Times:** remove the full-screen ad shown on launch ([f29de1c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f29de1c37291167d7298c4fb70c9ccf44693c50b))
* **The Straits Times:** support 11.11.0 ([1c4c47e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1c4c47e47c07ee52f0e78864debca63e3d5d34be))

# [1.3.0-dev.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0...v1.3.0-dev.1) (2026-11-28)


### Features

* **release:** Begin the 1.3.0 dev line ([b1651c3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b1651c3f36b7b381da451d69000c979019fa046c))

## [1.2.3](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.2...v1.2.3) (2026-12-05)


### Reverts

* **The New York Times:** remove Unlock premium features from main ([d37828a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d37828a75da859dc5e75708579a8e54f073015d3))

## [1.2.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.1...v1.2.2) (2026-12-05)


### Bug Fixes

* **The New York Times:** disable Unlock premium features by default ([2ab9468](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2ab94689f87848ffaa4029e332854217847bca80))


### Features

* **The New York Times:** add experimental Unlock premium features patch ([afe763b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/afe763b61839fe92a50ff9b2eff570fac1ea782a))

## [1.2.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0...v1.2.1) (2026-11-29)


### Bug Fixes

* **C-SPAN Now:** skip the cookie consent shown on first launch ([c17a796](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c17a796096bc2156052076919dfd32585cad731b))
* **CBS News:** collapse the ad slots that leave blank space ([734b42a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/734b42aa6d557869bd2f841bf65012288d41f1f0))
* **CGTN:** drop it from the issue forms and app counts ([8d97484](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8d974844b798b4a74cf41bcf305e0f0f460b6c44))
* **CGTN:** remove the app until its hardening can be bypassed ([90177ea](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/90177ea507c9f74139693a0de413792c067b62df))
* **CNA:** support 4.5.2 ([c16e66e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c16e66e5f50883194774407080c33993cae75e33))
* **The Straits Times:** remove the full-screen ad shown on launch ([f29de1c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f29de1c37291167d7298c4fb70c9ccf44693c50b))
* **The Straits Times:** support 11.11.0 ([1c4c47e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1c4c47e47c07ee52f0e78864debca63e3d5d34be))

# [1.2.0](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.1.2...v1.2.0) (2026-11-28)


### Bug Fixes

* **Amazon Shopping:** Remove the empty cards left by hidden sponsored products ([7a1bacd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7a1bacd7e8f898df95ac5d3df0140add012af1ee)), closes [#135](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/135)
* **ci:** Do not bump a version whose issue is labeled "not patchable" ([5bd73a2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5bd73a298f129e2e02b3001e919c5900c0429595))
* **ci:** Read Android TV patches in the update check, and accept "v1.2.3" versions ([15cf9c1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/15cf9c175ef264111bed91ebcd5d787c0d01fbac))
* **ci:** Report an Android restart in the launch check instead of blaming the app ([c665e0c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c665e0c832baded494b3d3cec6329908408f2272))
* **ci:** Run the launch check on an Android 16 emulator ([af3aac3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/af3aac3b2ca9538e0291e3fbd7b314dce64f4b84))
* **cnn:** Explain that Faster launch is not needed on 26.23.0 ([e18d1f3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e18d1f37ba089aacf04fd5364114bcd6d0cb050f))
* **ebay:** cover every eBay Live surface in Hide live listings ([e702668](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e702668433a849b6fd31f049de9aa8817f894657))
* **ebay:** hide the Home-tab eBay Live shelf too ([d1c4919](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d1c4919856d8b0c8ac4d2437553de863f9b0a486))
* **espn:** Find the ad-disabled flag in 8.30.0 ([d3a110f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d3a110f9f805ea2ae9c2afa7dd786ba6e7ea950a))
* **gmscore:** Keep gRPC header keys intact ([8c4a448](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8c4a4485e87d2fbd2c9282b1c9cca719aaafaac6))
* keep unconfirmed apps experimental in the stable bundle ([e4c7f46](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e4c7f4614c1cf9458fd1f7d01086d4782a5ea60e))
* **mlb:** Keep the playlist header when a preroll ad is removed ([b022a02](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b022a02547a80cc211716efca59ec6ad648816ad)), closes [#EXTM3U](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/EXTM3U) [#EXT-X-TARGETDURATION](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/EXT-X-TARGETDURATION) [#EXT-X-MEDIA-SEQUENCE](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/EXT-X-MEDIA-SEQUENCE) [#EXT-X-KEY](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/EXT-X-KEY) [#EXT-X-MAP](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/EXT-X-MAP)
* **Moviebase:** Stop targeting 7.7.2, which closes when patched ([fe33f4f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fe33f4f8545cc53f011572527c7d72762b974ac9)), closes [#158](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/158)
* **Netflix:** Turn Respect rotation lock off by default ([30dbfa8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/30dbfa815042e4236261ef682ee2f39208e434cc)), closes [#142](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/142)
* **nytimes:** default Library pass reminder URL to blank ([0306eeb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0306eebdef239d8ee935218acbcf7a6c9d4b8c3d))
* **plex:** Accept both Plex 2026.23.0 builds ([d702f76](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d702f7665e04734705a6cff4e7d3d822d88599c9))
* **plex:** Support Plex 2026.23.0 ([4ba1e68](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4ba1e685b667ddd02c8d69ca4ab334d032cbb9fe))
* **primevideo:** Skip the ads built into the video stream and keep subtitles in sync ([caa42ba](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/caa42ba06ac034a20bdb493d1dd863dc9f3ca7e9))
* **reuters:** port Hide prompts "promotions" to 8.1.0 ([f46a92c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f46a92cb26172e9d7e15d85c924ac8a6538d26ef))
* **reuters:** support 8.1.0 for most patches ([374663e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/374663e6138467e4a5f31c796174b0f2a0c7a053))
* testing ABC News 8.101.0, Amazon Shopping 32.20.2.100, Costco 26.11.1, CVS 26.11.31, Fox News 5.52.0, Lowe's 26.10.8, Mint Mobile 2.3.43, Moviebase 7.7.2, MS NOW 14.7.1, National Forests & Grasslands 1.4.0, Recreation.gov 2.2.69, Slickdeals 6.37.0, Sundance Now 5.0.30.1, The Daily Wire 3.5.24, The Home Depot 8.2.8, The New York Times 12.1.0, Truth Social 1.28.4, Xfinity 6.16.0-2 ([eb57477](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/eb57477a78cf47d4aca56f4f613ade200937847c))
* testing DealSeek 1.66.17, Slickdeals 6.37.1 ([6fc2143](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6fc21431e1455ea1001851ab08f18a2c8b82936b))
* testing DealSeek 1.67.0, Flipp 116.2.0 ([06f773f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/06f773f05cb8de7d0c21f8d5c224e55dc18fb6c9))
* testing Disney+ 26.21.0+rc3-2026.11.17, Prime Video 3.0.481.2847, The Daily Wire 3.5.23, The New York Times 12.0.0 ([a154e7e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a154e7e1eb001eefa3b72c1ce2228ed5f1fead94))
* testing ESPN 8.30.1, NFL 61.0.22, Substack 3.15.1 ([5c8b2f5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5c8b2f51cb246781b1b1dc32690e48223990cb5a))
* testing Flipp 116.1.0, Fox News 5.51.0, myAT&T 2026.11.2, Prime Video 3.0.481.2447, Visible 3.0.7, Walmart 26.42.3 ([8aec1da](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8aec1daa67f856146d6f457fef012530c1f71ff7))
* testing Fox One 1.26.0 ([d0f8142](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d0f814221a6592a1a6e2b5b2e0ba047875796cf5))
* testing HBO Max 22.1.0.340 ([2c2c48d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2c2c48d87ea9a5fa8434963564abd19135ceb336)), closes [#143](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/143) [#144](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/144)
* testing JustWatch 26.46.2, Tubi 10.46.0 ([2bb8e74](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2bb8e74e0198a8e54e3b0389d6ef3b2ab92e03dd))
* testing JustWatch 26.47.1, MLB 26.22.0.41, Substack 3.15.0 ([13d5c4f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/13d5c4f68e8c06f90b76e860c957cdec2ccc4ff2))
* testing Koupon 3.1.9, Moviebase 7.7.2, Settings Home 1.6.7 ([ba2abb1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ba2abb16a35ec98277bda328e948cebf03995ea6))
* testing NBA 1.4.2, RetailMeNot 10.2.0 ([eadfe53](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/eadfe531aa0ab516217ed771d262c4753773bff9))
* testing NFL 61.0.21 ([2a9ba0e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2a9ba0eff789264a371fe59b196211eff0373bc6))
* testing Paramount+ 17.4.1 ([e4545e7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e4545e7f7a7aca3ece5624498d4273d12873c24c))
* testing Peacock 7.11.22, Prime Video 3.0.482.2147, Walgreens 119.0 ([a48578f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a48578f15f1fc2f93c87235807e58c7a1969ccb4))
* testing Prime Video 3.0.482.1447, YouTube TV 10.47.0 ([046ab8d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/046ab8d22315c1d6ce5c28f079e0c81e5dfff8d0))
* testing Substack 3.14.0, Settings Home 1.6.6 ([0bbd075](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0bbd075bd239a92d45e34a131f90dac8c7ca7a5f))
* testing Yahoo Finance 26.23.0, Koupon 3.1.8 ([7f8fe03](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7f8fe0313cd1847eaeecf7724e8f3ace5114abc8))
* **updates:** Check apps whose versions are build hashes against Google Play ([2fcdc4b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2fcdc4b3eac8db01bca3d13dd97f2403aa054f89))
* **updates:** Check Google Play when APKPure lacks a newer version ([6c28c32](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6c28c320f2a12a93b0ffcf49db182e3e72877b85))
* **wsj:** Find the profile Subscribe Now button on 15.12.0 ([95ce6d8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/95ce6d8c9dca8b84120c361b6572bd2afb63ffc5))
* **wsj:** Stop scrolling up from getting stuck at removed feed ads ([1265184](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1265184b4dded03af455121e5ac68ea8575fc856))
* **yahoofinance:** Find renamed classes by their signatures for 26.23.0 ([54e5e17](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/54e5e17e9de94ef47c0d9917e9174f9908ee43db))
* **yahoonews:** Hide the ad slots in web articles ([7e5a249](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7e5a249d7a85bbdd6945cc784e31852db5d47576)), closes [#131](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/131)
* **yttv:** Make the skip button labels match the chosen skip interval ([77b5269](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/77b52696620cadf63b3283c85959acd459bb869f))
* **yttv:** Make the swipe sliders, press-and-hold, and set playback speed work ([830d796](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/830d796d250572e44df9999b028ae365f2c85769))
* **yttv:** Make the volume and brightness swipe register ([c8cc5a5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c8cc5a54f8ab58be12718e02e60160ec6b1b8f43))


### Features

* Add Al Jazeera and South China Morning Post ([d855162](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d855162ada0120e9a7317731a71fbfc4e18484d8)), closes [#171](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/171) [#174](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/174)
* Add BBC: World News & Stories and Fawesome ([1053d88](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1053d889bcd0b13cd0eb2d57acadc8c37145f424)), closes [#130](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/130) [#137](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/137)
* add CGTN, CNA, Xinhua, Yonhap, and The Straits Times news apps ([870d283](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/870d283af0a3be6bc5c94dd4c657e353947a0c8c))
* **cnn:** support 26.24.0 ([89316c1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/89316c1e2cac20c654c99cb2bbeac1cd4ad4cb59))
* **consumerreports:** add Consumer Reports 5.25.0-1326 ([c92e644](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c92e644cfa642ecaeb756e21d5db0493af003af2))
* **dealseek:** add experimental option to skip the sign-up marketing screen ([32cf63a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/32cf63a1cd50706d70d6c38e682c5a2577728e59))
* **dealseek:** strip the text-alert and promo prompts ([47f7d2b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/47f7d2b8ba97381c080d7ae7301d36b8afd8c7fe))
* **ebay:** Add eBay 6.244.0.1 patches ([4812521](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4812521900197c43c4c871b1cbbcdfc451d5fd87))
* **ebay:** Hide live listings ([d374a46](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d374a469a44ad0b169d74d388ab0598d0d473bd1))
* **foxnews:** Add Hide comments and reactions, and Hide app promotions ([1a08ffd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1a08ffd307ecabe7fd1dc680f9ebed8577726669)), closes [#132](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/132)
* **libby:** add Libby (9.6.0) baseline ([d03de3b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d03de3b11cab6e07d5cc5a17d4e91adf26a27acb))
* Merge related patches into options ([48bb76b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/48bb76b65a6382574bba481e28499832de695bdb))
* **moviesanywhere:** Add Movies Anywhere 1.54.0 with prompts and quality patches ([95a24cf](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/95a24cf9c78cd07b3b8bf41ff8d87746b38ac597))
* **Netflix:** Add "Respect rotation lock" patch ([094a45c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/094a45c22047bd8f750ebcceee51a1bb9cb39252)), closes [#142](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/142)
* **netflix:** add patch to keep the player open while paused ([f5f7bc3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f5f7bc3b635f9f5c79e373d442f1f8738d1e9805))
* **netflix:** Automatically skip intros and recaps ([a60e907](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a60e907554c68c5a4b5bc8075e1c1d03ced3b600))
* **netflix:** Keep Picture-in-Picture available when Netflix turns it off ([3e7b3db](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3e7b3db262b32d5550d90e2e72d6af1a22157d6e))
* **netflix:** Keep playing in the background ([1af12c2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1af12c230e0fa968d2487054dfc62139dcdd1e29))
* **NHK WORLD-JAPAN:** Add Skip cookie settings and Block analytics & tracking ([18bb4b1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/18bb4b15b4ae030e2428b06b71c90942a38a4543)), closes [#150](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/150)
* **Nikkei Asia:** Add Hide subscriber-only buttons and Block analytics & tracking ([46bba84](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/46bba8443c49d869f92ccfd1a4305aa3922cba78)), closes [#149](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/149)
* **nytimes:** add Library pass reminder (opt-in, experimental) ([fc5501c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fc5501c049e1cb4d6a3ac3592a12df9e3056698b))
* **nytimes:** trigger Library pass reminder on account status, not just the paywall ([cf6327d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cf6327df78c01334d47b3ceb26697c0a963ea712))
* Patch phone apps only, without the Android TV apps ([1304d22](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1304d221e4f459a22555cf1c21850a2e613ff233))
* **privacy:** block FullStory session replay in the shared blocklist ([a9c99c7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a9c99c71e17a2416fda9a0ae19ffda6637a7c9b5))
* **release:** Begin the 1.2.0 dev line ([359312e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/359312ec560ac0a369b3cde7bbae5a59318e39b0))
* **reuters:** Add Hide paywall overlay, and support 8.0.0 ([f5299fb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f5299fbcfa41709126ac99318ba3fe7959b98b59))
* route every news app's traffic through a proxy ([e9f9f5b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e9f9f5b6e448e86d3cdd7e6c7f48d1b8db06fa52))
* Sort every patch into a folder ([d31685c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d31685cfc921377031487ad6448ab25fcf32211a))
* **substack:** Add GmsCore support for Google sign-in ([f90b82d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f90b82d56ef9099b4fe26d336c01601ceb8acd8d))
* **tlife:** Add Mask device identity with relaxed and aggressive modes ([f7450fb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f7450fb50c6001bc13a7f016e22a91454758ef26))
* **viki:** add Viki support with Skip ads, Block analytics, and shared privacy patches ([ca73724](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ca737246539c6ca210616d0a125e0b45921ada76))
* **washingtonpost:** Hide the edge of the next article at the top of an article ([ba62ac2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ba62ac25eaeb4073502f3913e56f0ce7fff0a51a)), closes [#98](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/98)
* **washingtonpost:** Skip the age check error dialog when Google Play cannot check ([5fb7d8f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5fb7d8f7545e0d49aa05b2bd6f4548fb4a242eb7))
* **wsj:** Add Hide paywall overlay ([c22a857](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c22a857c3e62fd4721c62265139c9706b2357095))
* **wsj:** Hide the welcome tour, cookie pop-ups, and subscription offers ([daa437a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/daa437a657ada2b912daf511eeb35f86d4d3901c))
* **yttv:** Add Change the seek interval for the double tap and buttons ([05bc250](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/05bc2502da574a4a9cab1eff0180ff80c9c178e2))
* **yttv:** Add press-and-hold speed-up and a set-playback-speed option ([0210671](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/02106711f34442d14a3076d143aab2308534d2da)), closes [#102](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/102) [#100](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/100)
* **yttv:** Add volume and brightness sliders ([e5467a2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e5467a21a92fdee297143ce7a1550f2ff0792498)), closes [#103](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/103)
* **yttv:** Change how far the skip buttons and double-tap move ([5f21f3e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5f21f3e6c23541fd0a6de9062277571ac0aeef9e)), closes [#101](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/101)
* **yttv:** Stop live channel tiles from playing previews ([24705e8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/24705e8517805bad00f1e23bace801e4bc284d73)), closes [#99](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/99)

# [1.2.0-dev.52](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.51...v1.2.0-dev.52) (2026-11-28)


### Bug Fixes

* keep unconfirmed apps experimental in the stable bundle ([e4c7f46](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e4c7f4614c1cf9458fd1f7d01086d4782a5ea60e))

# [1.2.0-dev.51](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.50...v1.2.0-dev.51) (2026-11-28)


### Bug Fixes

* **mlb:** Keep the playlist header when a preroll ad is removed ([6cc20c9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6cc20c98430f3601424fc3c42ba6fcd152a518f8))


### Features

* **ebay:** Add eBay 6.244.0.1 patches ([7ce66f7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7ce66f76f539fbb2b92bb10131f1f3d87118c02a))

# [1.2.0-dev.50](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.49...v1.2.0-dev.50) (2026-11-28)


### Bug Fixes

* **nytimes:** default Library pass reminder URL to blank ([0306eeb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0306eebdef239d8ee935218acbcf7a6c9d4b8c3d))


### Features

* **nytimes:** add Library pass reminder (opt-in, experimental) ([fc5501c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fc5501c049e1cb4d6a3ac3592a12df9e3056698b))
* **nytimes:** trigger Library pass reminder on account status, not just the paywall ([cf6327d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cf6327df78c01334d47b3ceb26697c0a963ea712))

# [1.2.0-dev.49](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.48...v1.2.0-dev.49) (2026-11-27)


### Features

* **consumerreports:** add Consumer Reports 5.25.0-1326 ([c92e644](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c92e644cfa642ecaeb756e21d5db0493af003af2))
* **libby:** add Libby (9.6.0) baseline ([d03de3b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d03de3b11cab6e07d5cc5a17d4e91adf26a27acb))
* **privacy:** block FullStory session replay in the shared blocklist ([a9c99c7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a9c99c71e17a2416fda9a0ae19ffda6637a7c9b5))

# [1.2.0-dev.48](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.47...v1.2.0-dev.48) (2026-11-27)


### Bug Fixes

* **ebay:** cover every eBay Live surface in Hide live listings ([e702668](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e702668433a849b6fd31f049de9aa8817f894657))
* **ebay:** hide the Home-tab eBay Live shelf too ([d1c4919](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d1c4919856d8b0c8ac4d2437553de863f9b0a486))

# [1.2.0-dev.47](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.46...v1.2.0-dev.47) (2026-11-27)


### Bug Fixes

* testing Koupon 3.1.9, Moviebase 7.7.2, Settings Home 1.6.7 ([ba2abb1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ba2abb16a35ec98277bda328e948cebf03995ea6))

# [1.2.0-dev.46](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.45...v1.2.0-dev.46) (2026-11-27)


### Features

* **ebay:** Add eBay 6.244.0.1 patches ([4812521](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4812521900197c43c4c871b1cbbcdfc451d5fd87))
* **ebay:** Hide live listings ([d374a46](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d374a469a44ad0b169d74d388ab0598d0d473bd1))

# [1.2.0-dev.45](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.44...v1.2.0-dev.45) (2026-11-27)


### Bug Fixes

* **reuters:** port Hide prompts "promotions" to 8.1.0 ([f46a92c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f46a92cb26172e9d7e15d85c924ac8a6538d26ef))

# [1.2.0-dev.44](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.43...v1.2.0-dev.44) (2026-11-27)


### Features

* add CGTN, CNA, Xinhua, Yonhap, and The Straits Times news apps ([870d283](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/870d283af0a3be6bc5c94dd4c657e353947a0c8c))

# [1.2.0-dev.43](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.42...v1.2.0-dev.43) (2026-11-27)


### Bug Fixes

* **reuters:** support 8.1.0 for most patches ([374663e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/374663e6138467e4a5f31c796174b0f2a0c7a053))


### Features

* **cnn:** support 26.24.0 ([89316c1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/89316c1e2cac20c654c99cb2bbeac1cd4ad4cb59))

# [1.2.0-dev.42](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.41...v1.2.0-dev.42) (2026-11-27)


### Features

* **viki:** add Viki support with Skip ads, Block analytics, and shared privacy patches ([ca73724](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ca737246539c6ca210616d0a125e0b45921ada76))

# [1.2.0-dev.41](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.40...v1.2.0-dev.41) (2026-11-27)


### Features

* **netflix:** add patch to keep the player open while paused ([f5f7bc3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f5f7bc3b635f9f5c79e373d442f1f8738d1e9805))

# [1.2.0-dev.40](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.39...v1.2.0-dev.40) (2026-11-27)


### Features

* **dealseek:** add experimental option to skip the sign-up marketing screen ([32cf63a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/32cf63a1cd50706d70d6c38e682c5a2577728e59))

# [1.2.0-dev.39](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.38...v1.2.0-dev.39) (2026-11-27)


### Features

* **dealseek:** strip the text-alert and promo prompts ([47f7d2b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/47f7d2b8ba97381c080d7ae7301d36b8afd8c7fe))

# [1.2.0-dev.38](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.37...v1.2.0-dev.38) (2026-11-26)


### Bug Fixes

* testing DealSeek 1.67.0, Flipp 116.2.0 ([06f773f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/06f773f05cb8de7d0c21f8d5c224e55dc18fb6c9))

# [1.2.0-dev.37](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.36...v1.2.0-dev.37) (2026-11-25)


### Bug Fixes

* testing DealSeek 1.66.17, Slickdeals 6.37.1 ([6fc2143](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6fc21431e1455ea1001851ab08f18a2c8b82936b))

# [1.2.0-dev.36](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.35...v1.2.0-dev.36) (2026-11-25)


### Features

* route every news app's traffic through a proxy ([e9f9f5b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e9f9f5b6e448e86d3cdd7e6c7f48d1b8db06fa52))

# [1.2.0-dev.35](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.34...v1.2.0-dev.35) (2026-11-25)


### Bug Fixes

* testing ESPN 8.30.1, NFL 61.0.22, Substack 3.15.1 ([5c8b2f5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5c8b2f51cb246781b1b1dc32690e48223990cb5a))

# [1.2.0-dev.34](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.33...v1.2.0-dev.34) (2026-11-25)


### Features

* Add Al Jazeera and South China Morning Post ([d855162](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d855162ada0120e9a7317731a71fbfc4e18484d8)), closes [#171](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/171) [#174](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/174)

# [1.2.0-dev.33](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.32...v1.2.0-dev.33) (2026-11-25)


### Bug Fixes

* **Amazon Shopping:** Remove the empty cards left by hidden sponsored products ([7a1bacd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7a1bacd7e8f898df95ac5d3df0140add012af1ee)), closes [#135](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/135)

# [1.2.0-dev.32](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.31...v1.2.0-dev.32) (2026-11-25)


### Bug Fixes

* **ci:** Do not bump a version whose issue is labeled "not patchable" ([5bd73a2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5bd73a298f129e2e02b3001e919c5900c0429595))
* **ci:** Report an Android restart in the launch check instead of blaming the app ([c665e0c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c665e0c832baded494b3d3cec6329908408f2272))
* **ci:** Run the launch check on an Android 16 emulator ([af3aac3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/af3aac3b2ca9538e0291e3fbd7b314dce64f4b84))
* **Moviebase:** Stop targeting 7.7.2, which closes when patched ([fe33f4f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fe33f4f8545cc53f011572527c7d72762b974ac9)), closes [#158](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/158)
* **Netflix:** Turn Respect rotation lock off by default ([30dbfa8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/30dbfa815042e4236261ef682ee2f39208e434cc)), closes [#142](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/142)
* testing ABC News 8.101.0, Amazon Shopping 32.20.2.100, Costco 26.11.1, CVS 26.11.31, Fox News 5.52.0, Lowe's 26.10.8, Mint Mobile 2.3.43, Moviebase 7.7.2, MS NOW 14.7.1, National Forests & Grasslands 1.4.0, Recreation.gov 2.2.69, Slickdeals 6.37.0, Sundance Now 5.0.30.1, The Daily Wire 3.5.24, The Home Depot 8.2.8, The New York Times 12.1.0, Truth Social 1.28.4, Xfinity 6.16.0-2 ([eb57477](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/eb57477a78cf47d4aca56f4f613ade200937847c))
* **updates:** Check apps whose versions are build hashes against Google Play ([2fcdc4b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2fcdc4b3eac8db01bca3d13dd97f2403aa054f89))


### Features

* **NHK WORLD-JAPAN:** Add Skip cookie settings and Block analytics & tracking ([18bb4b1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/18bb4b15b4ae030e2428b06b71c90942a38a4543)), closes [#150](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/150)
* **Nikkei Asia:** Add Hide subscriber-only buttons and Block analytics & tracking ([46bba84](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/46bba8443c49d869f92ccfd1a4305aa3922cba78)), closes [#149](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/149)

# [1.2.0-dev.32](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.31...v1.2.0-dev.32) (2026-11-25)


### Bug Fixes

* **ci:** Report an Android restart in the launch check instead of blaming the app ([c665e0c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c665e0c832baded494b3d3cec6329908408f2272))
* **ci:** Run the launch check on an Android 16 emulator ([af3aac3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/af3aac3b2ca9538e0291e3fbd7b314dce64f4b84))
* testing ABC News 8.101.0, Amazon Shopping 32.20.2.100, Costco 26.11.1, CVS 26.11.31, Fox News 5.52.0, Lowe's 26.10.8, Mint Mobile 2.3.43, Moviebase 7.7.2, MS NOW 14.7.1, National Forests & Grasslands 1.4.0, Recreation.gov 2.2.69, Slickdeals 6.37.0, Sundance Now 5.0.30.1, The Daily Wire 3.5.24, The Home Depot 8.2.8, The New York Times 12.1.0, Truth Social 1.28.4, Xfinity 6.16.0-2 ([eb57477](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/eb57477a78cf47d4aca56f4f613ade200937847c))

# [1.2.0-dev.32](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.31...v1.2.0-dev.32) (2026-11-24)


### Bug Fixes

* testing ABC News 8.101.0, Amazon Shopping 32.20.2.100, Costco 26.11.1, CVS 26.11.31, Fox News 5.52.0, Lowe's 26.10.8, Mint Mobile 2.3.43, Moviebase 7.7.2, MS NOW 14.7.1, National Forests & Grasslands 1.4.0, Recreation.gov 2.2.69, Slickdeals 6.37.0, Sundance Now 5.0.30.1, The Daily Wire 3.5.24, The Home Depot 8.2.8, The New York Times 12.1.0, Truth Social 1.28.4, Xfinity 6.16.0-2 ([eb57477](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/eb57477a78cf47d4aca56f4f613ade200937847c))

# [1.2.0-dev.31](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.30...v1.2.0-dev.31) (2026-11-24)


### Bug Fixes

* testing HBO Max 22.1.0.340 ([2c2c48d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2c2c48d87ea9a5fa8434963564abd19135ceb336)), closes [#143](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/143) [#144](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/144)
* **updates:** Check Google Play when APKPure lacks a newer version ([6c28c32](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6c28c320f2a12a93b0ffcf49db182e3e72877b85))

# [1.2.0-dev.30](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.29...v1.2.0-dev.30) (2026-11-24)


### Bug Fixes

* testing Peacock 7.11.22, Prime Video 3.0.482.2147, Walgreens 119.0 ([a48578f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a48578f15f1fc2f93c87235807e58c7a1969ccb4))

# [1.2.0-dev.29](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.28...v1.2.0-dev.29) (2026-11-24)


### Bug Fixes

* **yahoonews:** Hide the ad slots in web articles ([7e5a249](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7e5a249d7a85bbdd6945cc784e31852db5d47576)), closes [#131](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/131)

# [1.2.0-dev.28](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.27...v1.2.0-dev.28) (2026-11-24)


### Features

* **Netflix:** Add "Respect rotation lock" patch ([14872b1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/14872b1f2f30f8c9a017d21c7ddca3223316d85e)), closes [#142](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/142)

# [1.2.0-dev.27](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.26...v1.2.0-dev.27) (2026-11-24)


### Bug Fixes

* testing Yahoo Finance 26.23.0, Koupon 3.1.8 ([29c0a34](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/29c0a34ab165cdcba5b47b184f2d6b0fe8337e69))

# [1.2.0-dev.26](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.25...v1.2.0-dev.26) (2026-11-24)


### Bug Fixes

* **ci:** Read Android TV patches in the update check, and accept "v1.2.3" versions ([9280da5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9280da550768a3ae640c8e61f658c1fb2c03dd2a))
* **gmscore:** Keep gRPC header keys intact ([b0074c0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b0074c0edf71b5ef0e89228ba70b0a297cf446c4))
* **yahoofinance:** Find renamed classes by their signatures for 26.23.0 ([e4d949a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e4d949a9340921298d69c3ec7400ca5480799e1f))


### Features

* Add BBC: World News & Stories and Fawesome ([1081b30](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1081b3071d34727a9694126a124968fc95eaf763)), closes [#130](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/130) [#137](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/137)
* **foxnews:** Add Hide comments and reactions, and Hide app promotions ([2cbe9b0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2cbe9b09342025ea11e918ed09201b27d3b2ef9c)), closes [#132](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/132)
* **reuters:** Add Hide paywall overlay, and support 8.0.0 ([909b7b5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/909b7b5c13fca6880f9a8a8e5d627fb467b9ae29))

# [1.2.0-dev.25](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.24...v1.2.0-dev.25) (2026-11-24)


### Bug Fixes

* testing JustWatch 26.47.1, MLB 26.22.0.41, Substack 3.15.0 ([d3f129c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d3f129c3ebdb812fd302d574e89dcdf73548e8f3))

# [1.2.0-dev.24](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.23...v1.2.0-dev.24) (2026-11-21)


### Bug Fixes

* testing Prime Video 3.0.482.1447, YouTube TV 10.47.0 ([3e78040](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3e78040ba214bf6ef1ac992ca4ae9a5dd41dfd19))

# [1.2.0-dev.23](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.22...v1.2.0-dev.23) (2026-11-20)


### Bug Fixes

* testing NBA 1.4.2, RetailMeNot 10.2.0 ([54e00c5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/54e00c5689ae9663cbdc915743ac3c9ce513a691))

# [1.2.0-dev.22](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.21...v1.2.0-dev.22) (2026-11-20)


### Bug Fixes

* testing Disney+ 26.21.0+rc3-2026.11.17, Prime Video 3.0.481.2847, The Daily Wire 3.5.23, The New York Times 12.0.0 ([420c7de](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/420c7dee26baed86420e9d09c481fef5bb07e974))

# [1.2.0-dev.21](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.20...v1.2.0-dev.21) (2026-11-19)


### Bug Fixes

* testing Fox One 1.26.0 ([cc1b7f3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cc1b7f32fb2b2bc00d3dd934abe96f4a84a427d5))

# [1.2.0-dev.20](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.19...v1.2.0-dev.20) (2026-11-19)


### Bug Fixes

* testing JustWatch 26.46.2, Tubi 10.46.0 ([88b932d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/88b932ded169dacc99b8f1cb45898474024304c8))

# [1.2.0-dev.19](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.18...v1.2.0-dev.19) (2026-11-19)


### Bug Fixes

* **cnn:** Explain that Faster launch is not needed on 26.23.0 ([bb74b1e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/bb74b1efa98a2d97c3f7508b32a5a8870db639c7))

# [1.2.0-dev.18](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.17...v1.2.0-dev.18) (2026-11-19)


### Bug Fixes

* **plex:** Accept both Plex 2026.23.0 builds ([f0f39bb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f0f39bbfe5239997997063103e27370223541dbb))

# [1.2.0-dev.17](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.16...v1.2.0-dev.17) (2026-11-19)


### Bug Fixes

* **plex:** Support Plex 2026.23.0 ([3a10191](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3a10191295530a4fa0a46dac36d5fb127d7090a5))

# [1.2.0-dev.16](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.15...v1.2.0-dev.16) (2026-11-19)


### Bug Fixes

* **wsj:** Find the profile Subscribe Now button on 15.12.0 ([f85d942](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f85d94264093cc384443d071f27c10a523a56296))
* **wsj:** Stop scrolling up from getting stuck at removed feed ads ([d14ef0a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d14ef0a16aab10a08bf173129064e7eef392c90b))


### Features

* **wsj:** Add Hide paywall overlay ([425a2d7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/425a2d72345479c40d860bfa43124eeab8917745))
* **wsj:** Hide the welcome tour, cookie pop-ups, and subscription offers ([470f694](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/470f694d0fbbcb8fe0ff394d64ce1afb0b3df4c8))

# [1.2.0-dev.15](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.14...v1.2.0-dev.15) (2026-11-19)


### Bug Fixes

* **yttv:** Make the skip button labels match the chosen skip interval ([705896c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/705896c5adfc78df98b6dcb618c8cfc318eeb87e))

# [1.2.0-dev.14](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.13...v1.2.0-dev.14) (2026-11-19)


### Bug Fixes

* **yttv:** Make the swipe sliders, press-and-hold, and set playback speed work ([2d257fd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2d257fddd0b3f32e07cb8475708da539195fdcec))

# [1.2.0-dev.13](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.12...v1.2.0-dev.13) (2026-11-18)


### Bug Fixes

* **yttv:** Make the volume and brightness swipe register ([ddf6ba6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ddf6ba6268ac37742e3d118701fb4bbee0c75330))

# [1.2.0-dev.12](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.11...v1.2.0-dev.12) (2026-11-18)


### Bug Fixes

* testing Flipp 116.1.0, Fox News 5.51.0, myAT&T 2026.11.2, Prime Video 3.0.481.2447, Visible 3.0.7, Walmart 26.42.3 ([d6420af](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d6420af026d04a492a97c79ef582342e5cb9ba2c))


### Features

* **yttv:** Add press-and-hold speed-up and a set-playback-speed option ([37f775b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/37f775b0ed3214f2d518064752b253685a475546)), closes [#102](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/102) [#100](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/100)
* **yttv:** Add volume and brightness sliders ([88d427f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/88d427f0c2f3502c724b58d95c05960acc021872)), closes [#103](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/103)

# [1.2.0-dev.11](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.10...v1.2.0-dev.11) (2026-11-18)


### Bug Fixes

* testing Flipp 116.1.0, Fox News 5.51.0, myAT&T 2026.11.2, Prime Video 3.0.481.2447, Visible 3.0.7, Walmart 26.42.3 ([d6420af](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d6420af026d04a492a97c79ef582342e5cb9ba2c))


### Features

* **washingtonpost:** Hide the edge of the next article at the top of an article ([20aad32](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/20aad32a7f2927ddbdee49ac4c2c369125ea1d68)), closes [#98](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/98)
* **yttv:** Add press-and-hold speed-up and a set-playback-speed option ([37f775b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/37f775b0ed3214f2d518064752b253685a475546)), closes [#102](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/102) [#100](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/100)
* **yttv:** Add volume and brightness sliders ([88d427f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/88d427f0c2f3502c724b58d95c05960acc021872)), closes [#103](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/103)
* **yttv:** Change how far the skip buttons and double-tap move ([c1a9e48](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c1a9e48a061e9ef937585554e947c79242115a3f)), closes [#101](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/101)
* **yttv:** Stop live channel tiles from playing previews ([f442ce6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f442ce61f575cc3bcc10bdfc3a5af8fdecf2398d)), closes [#99](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/99)

# [1.2.0-dev.11](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.10...v1.2.0-dev.11) (2026-11-18)


### Features

* **washingtonpost:** Hide the edge of the next article at the top of an article ([20aad32](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/20aad32a7f2927ddbdee49ac4c2c369125ea1d68)), closes [#98](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/98)
* **yttv:** Change how far the skip buttons and double-tap move ([c1a9e48](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c1a9e48a061e9ef937585554e947c79242115a3f)), closes [#101](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/101)
* **yttv:** Stop live channel tiles from playing previews ([f442ce6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f442ce61f575cc3bcc10bdfc3a5af8fdecf2398d)), closes [#99](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/99)

# [1.2.0-dev.10](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.9...v1.2.0-dev.10) (2026-11-18)


### Features

* **tlife:** Add Mask device identity with relaxed and aggressive modes ([daa3897](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/daa3897fb30e9fe9f16522571e6dec47eba6f256))
* **yttv:** Add Change the seek interval for the double tap and buttons ([d3d44dc](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d3d44dc05e6f2f600aab2f596731e19ee2d534c6))

# [1.2.0-dev.9](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.8...v1.2.0-dev.9) (2026-11-18)


### Bug Fixes

* testing NFL 61.0.21 ([7fd328c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7fd328c3c7af7f7b6dff2d7615c82df38707abff))

# [1.2.0-dev.8](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.7...v1.2.0-dev.8) (2026-11-18)


### Features

* **netflix:** Automatically skip intros and recaps ([52fca9c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/52fca9c44160a136292390ed23239bec186fb5d6))
* **netflix:** Keep Picture-in-Picture available when Netflix turns it off ([06172dc](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/06172dce4a20f7109cab6612644b340ea9b20dba))
* **netflix:** Keep playing in the background ([88062f4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/88062f4822b2cad5857c437128445b61f5b84522))

# [1.2.0-dev.7](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.6...v1.2.0-dev.7) (2026-11-18)


### Bug Fixes

* **primevideo:** Skip the ads built into the video stream and keep subtitles in sync ([867427a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/867427ad977d83883ada6ad1507cea6381fe02c2))

# [1.2.0-dev.6](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.5...v1.2.0-dev.6) (2026-11-18)


### Features

* **washingtonpost:** Skip the age check error dialog when Google Play cannot check ([b751374](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b751374db8adb71337c5b50272b1ae3edc347fc5))

# [1.2.0-dev.5](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.4...v1.2.0-dev.5) (2026-11-18)


### Features

* **moviesanywhere:** Add Movies Anywhere 1.54.0 with prompts and quality patches ([97e56b8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/97e56b8a39a5fff4c430249d2f0049a76caeed90))

# [1.2.0-dev.4](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.3...v1.2.0-dev.4) (2026-11-18)


### Bug Fixes

* **mlb:** Keep the playlist header when a preroll ad is removed ([d51516e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d51516eacffaaf8ac61180babc126e4d9ca6b703))

# [1.2.0-dev.3](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-11-18)


### Bug Fixes

* **espn:** Find the ad-disabled flag in 8.30.0 ([f82ecbf](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f82ecbf70c9698e49d88ad67b47f554037a7a4ca))
* testing Substack 3.14.0, Settings Home 1.6.6 ([23af522](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/23af5224a400d9ee5b29ef0eb55c80f64fe0da3d))


### Features

* **substack:** Add GmsCore support for Google sign-in ([7841bd0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7841bd0a91c739376baf48c9af851a1358471e28))

# [1.2.0-dev.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-11-17)


### Bug Fixes

* testing Paramount+ 17.4.1 ([004c0ec](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/004c0eceb1c5888229e0e404d0298d4072dcfdfb))

# [1.2.0-dev.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-11-17)

### Android TV

This source now patches phone apps only. The Android TV patches are in [TV Morphe Patches](https://github.com/semicoloncolonel/tv-morphe-patches). Add that source in Morphe Manager to keep receiving them.

### Folders

Every patch is now in one of five folders in Morphe Manager: Ads, Privacy, Interface, Playback, and Setup.

### Merged patches

Several small patches are now options of one patch. **Merged and renamed patches reset their saved selections in Morphe Manager**, so check their options before you patch again.

**Block analytics & tracking**
- Opt out of data sale & sharing is now its option "Opt out of data sale & sharing" on CBS News, CNN, Fox Local, Fox News, MS NOW, NBC News, and NPR. It is on by default.
- Block session recording is now its option "Session recording" on myAT&T, My Verizon, T-Life, and Visible. It is on by default.
- Block location tracking is now its option "Location tracking" on T-Life. It is on by default.
- Stop behavioral tracking is now its option "Behavioral tracking" on DealSeek and Koupon. It is off by default.
- On the 11 apps above with an option that is on by default, Block analytics & tracking is now on by default. Its own blocking of analytics services is the option "Analytics and tracking services", which is off by default. On DealSeek and Koupon, the patch stays off by default.

**Hide prompts and pop-ups**, a new patch for 23 apps. Every option is on by default.
- Hide rating prompt is now its option "Rating prompt" on Apple TV, CNBC, Kanopy, NewsBreak, Recreation.gov, and USA TODAY.
- Hide surveys is now its option "Surveys" on CBS News and RetailMeNot.
- Hide surveys and rating prompt is now its option "Surveys and rating prompt" on MLB, NBC News, and Walgreens.
- Hide pop-ups is now its option "Pop-ups" on Checkout 51, DealNews, DealSeek, Koupon, Walmart, Yahoo Finance, and Yahoo News.
- Hide marketing pop-ups is now its option "Marketing pop-ups" on The Washington Post and The Wall Street Journal.
- Hide promo banners is now its option "Promo banners" on C-SPAN Now and The Daily Wire.
- Hide promotions is now its option "Promotions" on Reuters.
- On CBS News, C-SPAN Now, Checkout 51, The Daily Wire, DealNews, DealSeek, Koupon, MLB, NBC News, RetailMeNot, Reuters, Walgreens, Walmart, The Washington Post, and The Wall Street Journal, Hide rating prompt is now the option "Rating prompt" of Hide prompts and pop-ups.

**Skip ads**
- Mask live ad breaks is now its option "Mask live ad breaks" on ABC News and Pluto TV, where it is on by default, and on MLB and Xumo Play, where it is experimental and off by default.
- Skip pre-roll promo is now its option "Skip pre-roll promo" on MGM+, where it is experimental and off by default.

Mask live ad breaks on Xumo Play and Skip pre-roll promo on MGM+ were on by default before. Turn the option on if you used them.

These stay their own patches: Block location tracking on Checkout 51, Mask live ad breaks on SiriusXM and YouTube TV, Skip pre-roll promo on Starz, and Hide promotions on White House.

## [1.1.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.1.1...v1.1.2) (2026-11-27)


### Features

* **ebay:** Add eBay 6.244.0.1 patches ([7ce66f7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7ce66f76f539fbb2b92bb10131f1f3d87118c02a))

## [1.1.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.1.0...v1.1.1) (2026-11-18)

### Bug fixes

- **MLB**: Skip ads no longer breaks a playlist that starts with an ad. Removing that ad also removed the lines that begin the playlist, so the video could not play. An encryption or map change right before an ad break is now kept as well.


# [1.1.0](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21...v1.1.0) (2026-11-17)

### Android TV

This is the last stable release of this source that includes the Android TV apps. From 1.2.0, the Android TV patches are only in [TV Morphe Patches](https://github.com/semicoloncolonel/tv-morphe-patches). Add that source in Morphe Manager to keep receiving them. In this release, each Android TV version is labeled in Morphe Manager as moving to the TV source, and patched Android TV apps show a one-time notice.

New Android TV apps:

- **Prime Video (Android TV)**: Skip ads (experimental), Force highest quality (off by default).
- **Hulu (Android TV)** (experimental): Skip ads, which removes the ads Hulu stitches into on-demand shows, and Block analytics and tracking (off by default).
- **YouTube TV** (the official Android TV app, 4.01.03): Skip ads (experimental). This app needs Android 12 or later.

Android TV builds now supported:

- **ESPN** 6.13.2, with Skip ads (experimental).
- **Fox One** 1.20.0.
- **MGM+** 241.0.2026241001.
- **MLB** 26.21.0.76, with Hide betting odds (off by default).
- **NBA** 1.1.0.20261026155843, with Skip ads (experimental) and Reject tracking consent.
- **NFL** 18.27.0, with Reject tracking consent.
- **PBS** 5.27.0.
- **Peacock** 7.10.200.
- **JustWatch** 26.44.5 and **NewsNation** 4.71.

YouTube for Android TV: Skip injected ads is now **YT TV+ (ad-free YouTube TV)**, a clearer name for the patch that turns it into a standalone, ad-free YouTube TV app. It now refuses an input without its native libraries, which made the patched app close on launch.

### New phone apps

- **Koupon**: Strip affiliate links, Keep new-user promo codes, Hide promo code countdown, Show promo codes, Hide pop-ups, Hide rewards, Hide sponsored cards, Hide rating prompt, Block analytics and tracking, Stop behavioral tracking, Disable AI, Hide device identifiers, Disable auto-updates, GmsCore support.
- **Netflix**: Bypass tamper protection (experimental), Browse hidden categories, Disable autoplay, Keep screen brightness, Remove bottom tabs, Hide device identifiers. All but Bypass tamper protection are off by default.
- **Reuters**: Hide promotions (experimental), Skip ads (experimental), Hide rating prompt, Customize bottom bar, Move Today section (experimental), Block analytics and tracking, Hide device identifiers, Disable auto-updates.

### New patches

- **Translate ad break screen** (experimental): shows the "We'll be right back!" screen in your device's language. ABC News, Fandango at Home, MLB, Pluto TV, Xumo Play, and YouTube TV.
- **Incognito reading** (experimental, off by default): stops the app from recording which articles you read. The New York Times, The Washington Post, and The Wall Street Journal.
- **Paramount+**: Force highest quality, and Enable picture-in-picture (experimental).
- **The Washington Post**: Hide paywall sheet, for 7.19.0.
- **HBO Max**: Force decode capability (experimental, off by default), which pairs with Video quality.
- **GmsCore support** (off by default), for Google sign-in: Flipp and Slickdeals.
- **National Forests & Grasslands**: Hide device identifiers (off by default).

### Changes

- **Hide device identifiers** now holds the other shared privacy patches as options: Spoof carrier, Report Wi-Fi connection, Hide VPN connection, Hide Wi-Fi networks, Block Bluetooth scanning, Hide cell tower info, and Block background location. Each app lists one privacy entry instead of up to eight. If you used any of the old patches, turn on the matching option in Hide device identifiers.
- **Block analytics and tracking** now also blocks the domains of the malware that compromised Optimizely website scripts on 16 November 2026.
- **CNN**: Faster launch applies only to 26.21.0. Version 26.23.0 no longer hangs on the splash screen.
- **Experimental versions**: every app version that is public on Google Play is a standard target. Hulu (Android TV), CVS 26.11.30, Netflix 9.93.0 build 7, and the official YouTube TV app 4.01.03 stay experimental.
- **Supported apps** has a new "Get it from" column that says which download works for each app.

### Version support

Newly supported versions, with the previous versions kept:

- AP News 6.32.1
- Best Buy 26.11.10
- ESPN 8.27.0
- Flipp 116.0.0
- Fox One 1.24.0
- HBO Max 7.14.0.530
- JustWatch 26.44.2 and 26.43.10
- myAT&T 2026.11.1 and 2026.10.1
- NPS 2.15.0
- NBA 1.2.0
- NewsBreak 26.46.1 and 26.44.1
- NFL 61.0.18
- NPR 7.11.0
- Paramount+ 17.2.0
- Pluto TV 17.4.0
- Prime Video 3.0.481.1947, 3.0.480.647, and 3.0.477.1447
- RetailMeNot 10.1.0
- Starz 6.12.1 and 6.11.0
- Target 2026.43.0
- The Wall Street Journal 15.13.0.44249
- Tubi 10.44.1
- Walmart 26.42 and 26.38
- YouTube TV 10.46.0

## [1.0.21](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20...v1.0.21) (2026-11-14)


### Bug Fixes

* **appletv:** support the Android TV build 17.0.3, and find the MetricsKit chunk by its contents ([82f6880](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/82f6880e02a58692fa3f826cfe97a8bd6fb7f7fe))
* **checkout51:** open gas offer details from the list, and add Directions in place of the blank details map ([f68e9b7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f68e9b71479a2a76ab212ad3c4b32bccfb0abd0a))
* **checkout51:** send the full station address to the maps app ([0de3e78](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0de3e7860f350f552ac61320704970e1e02ee479))
* **cnn:** keep the patches working on 26.23.0 and 26.21.0 ([f0a8af8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f0a8af8b02348b4a0849d42788bb8f8a1abc9df6))
* **issue-forms:** list YouTube TV (Android TV) in the app dropdowns ([1491c2d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1491c2dbd0469ea8c29c23c16129623dd2492e26))
* **justwatch:** block the 26.45.1 free-streaming pre-roll ads ([78a7d39](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/78a7d392044fc96cdc6b57da8945b2a25191e8e7))
* keep the previous version supported when bumping to a newer one ([f666674](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f666674b6957d4bddf26b7bdd1d9c7e085222f57))
* **settingshome:** disable the Pairip license check ([544de09](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/544de0979acb3ccbbada52e9bc827e2f623380fe))
* testing ABC News 8.100.0, Fox News 5.50.0 ([cd29a65](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cd29a6504b4c41dff42aec6d9b5e1c0fc51d2f75))
* testing AP News 6.32, Costco 26.10.3, theScore 26.16.1, and T-Mobile Play 19.5.2 as a standard target ([6a80146](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6a80146ee2d0bc79a309b0dff3ea703492647395))
* testing CNN 26.23.0, JustWatch 26.45.1, NewsBreak 26.46.0 ([36d798d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/36d798d7c584623574c86186cfa33735cf067ab6))
* testing DealSeek 1.65.0, The Daily Wire 3.5.22 ([414a81a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/414a81a6dce4af0562d0e286817c17c4d1b5d7a2))
* testing My Verizon 22.3.5, Peacock 7.11.11 ([5354bb7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5354bb7747ba2f97cecc86a8b18870fae118dbe5))
* testing Prime Video 3.0.480.847, White House 47.7.11, Tubi 10.44.3, The New York Times 11.99.0 ([2e36fc2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2e36fc293145579dd3bf98521c45c3ae2c18e60b))
* testing Starz 6.12.0 ([111cf80](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/111cf80680d8d6ae7eb50b7f61a05317d3c9cdd1))
* testing Visible 3.0.6 ([a9234d2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a9234d21503ae44dc8f76bb972888743451240c9))
* testing Walgreens 118.1 ([3cb334b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3cb334b443d14ff5e17d86e47abe0bb7390086e3))
* **tlife:** support 12.4.0, where Radar, Adobe, Amplitude, and Luciq classes are renamed ([3ff6486](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3ff6486c0b98fb1b278e44c55b4c6c25444e03d1))
* **washingtonpost:** support 7.19.0, and find the summary flag without a fixed field name ([f70fe4f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f70fe4f3f2a9a690d6139466e9aaffcfef537517))
* **yahoofinance:** hide the Premium upgrade card and the Premium perks row on Account ([86d2fe0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/86d2fe06f743a7131665088ec5759e98165096ad))
* **yahoofinance:** hide the remaining ad slots and article ads, and close the gaps they left ([43da8e0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/43da8e042020b089dcd8d8a5f80667bd5433f6dd))
* **yahoofinance:** tighten the space above Your most actives left by the removed ad ([6abb146](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6abb146ec63e1863fa18ea347b062bc748c0924a))


### Features

* add ad-free YouTube TV on Android TV via the Chromium-Cobalt shell ([e471d8c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e471d8c93f12e2a5b94d59a150d1e23ccedb0714))
* add Checkout 51 ([d93fb98](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d93fb98fb184ac525b802e0a8f94d4146a202499))
* add Flipp, with Block ads and Skip tutorials ([28e6b7c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/28e6b7ce5028f73134756c9c92389fcb2f80af99))
* add Hide editor articles and Dark mode to DealSeek ([dab8d4b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/dab8d4b3378c6355410530d9b78e0156dd8d93ab))
* add Hide sponsored listings to Walmart, The Home Depot, and CVS ([04b4334](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/04b4334467167c04b67b8beeb5867c1a3a7ff9a6))
* add Hide sponsored products and Hide surveys and rating prompt to Walgreens ([af4f975](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/af4f975985b5183cd435544cbd79c1d52bff0ec7))
* add Lowe's, with Hide sponsored listings and Disable AI ([bcb52ac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/bcb52ac936925ac10ff52dcf93eebf4a68479fe5))
* add RetailMeNot ([9063375](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/90633753d6d7456b98a4120c170ac7bf8181424f))
* add Settings Home launcher ([03afa6c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/03afa6c6bcc6d45e2613f75fff71220a1857167c))
* add Slickdeals and DealNews ([c42295c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c42295c27047c251a6bc09ab9b44b9b1f5922b6a))
* add Strip affiliate links to every deal app, and clean shared and copied links ([5a1e267](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5a1e26775fe8fb26787ba6729f6732136c0b5d8a))
* add Yahoo Finance ([cce8603](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cce86039ddc65bd9b6e4163f0e8790d120327cba))
* add Yahoo News ([8a75262](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8a7526234dcba9a909316ee0242327c818a999be))
* **checkout51:** add Block location tracking, which stops Foursquare's Movement SDK ([cded9d8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cded9d880db2ad420aea1d893dfc82f41a55a544))
* **checkout51:** add GmsCore support and hide more pop-ups ([7de7ded](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7de7ded53fbc34260d38d2e0ce044ffcc4abbaec))
* **checkout51:** hide the location data notice ([d29d200](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d29d200b53d4f5b20df037871bdc06970d38d71c))
* **checkout51:** list gas offers over the blank gas map ([7d8af2b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7d8af2b0b02387caf368c39c442f4291193057c7))
* **checkout51:** show gas offers on OpenStreetMap in place of the blank Google maps ([95a7400](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/95a7400cf551baec87b7b81fdef70c7d1f553141))
* **dealnews:** support the public Play version 10.7.1 ([de96eb2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/de96eb217bf833198050f17e2a776bd01ecc545e))
* **dealseek:** add Stop behavioral tracking patch ([d6f2591](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d6f25919fe62477515a5c6344d49ece96132daf3))
* Hide promo banners for The Daily Wire, and widen version support ([0d64d16](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0d64d16fe9c3457bc6c2203b47a23adf8b8b1334))
* **justwatch:** add Unlock JustWatch Pro patch ([f6ea4ac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f6ea4ac2cd6493084bc35e8bfbbdefa16b92f0be))
* **justwatch:** add Unlock JustWatch Pro patch ([f10d0b7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f10d0b75adda7922835945b83899b279641225cd))
* **retailmenot:** add Dark mode ([62e48c2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/62e48c29f08fb192fc5b5a9f7d1f0013bc336985))
* **retailmenot:** add Hide VPN connection ([98c3a6e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/98c3a6e93ebe51880ea57aa0270de8fb993ed65e))
* **retailmenot:** add Remove location access ([fc82afe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fc82afe5aa21072d13600f94edcfe60a8160d2a9))
* sort the patches of apps with five or more into folders in Morphe Manager ([85b2005](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/85b2005e0c5cc6db995b0826c49090611a18bd59))
* support the Disney+ and Starz Android TV builds ([4ee3aaf](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4ee3aafd82be861e3c6b0de3da32ccf8b282308c))
* **tubi:** add Hide update prompts ([e4632c5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e4632c505b9d153a921d1163ccb1c2d608022817))
* **tubi:** support the Android TV build 10.44.5001 ([cc03dd7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cc03dd716fc17875c95c0a63ebde0446d5be1918)), closes [#43](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/43)
* **walmart:** hide card offers, Walmart+ promotions, creator videos, and pop-ups ([96bd978](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/96bd9784b45b8d05b70250de1f702e34d1d73345))
* **yahoonews:** add Customize bottom bar, and Show unreleased features with Video tab, continuous picture-in-picture, and Listen ([05f65ac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/05f65ac541a2718dbffc64383ddaa29282e4ea6d))
* **yahoonews:** add Show Follow and Local ([57f0868](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/57f0868535e75d119a9249a3008759ed2d88e903))
* **yttvshell:** install YouTube TV as a standalone "YT TV+" app ([39e5bbb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/39e5bbb73a894a0828de6778c5ad2e6208429211))
* **yttvshell:** make the YouTube TV conversion explicit in Morphe Manager ([964c724](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/964c724d177e8c91a1dd74e06f047a48df00e09b))
* **yttvshell:** use YouTube TV's icon and banner for YT TV+ ([d56d4ca](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d56d4ca3b1ab1b5bbc6324f51f6424738b123a8b))


### Reverts

* **justwatch:** remove the Unlock JustWatch Pro patch ([9d6e761](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9d6e761d978b00c2fd990b8bcc9efa72de0c152a))

## [1.0.21-dev.31](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.30...v1.0.21-dev.31) (2026-11-13)


### Bug Fixes


## [1.0.21-dev.30](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.29...v1.0.21-dev.30) (2026-11-13)


### Bug Fixes


## [1.0.21-dev.29](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.28...v1.0.21-dev.29) (2026-11-13)


### Bug Fixes

* testing DealSeek 1.65.0, The Daily Wire 3.5.22 ([414a81a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/414a81a6dce4af0562d0e286817c17c4d1b5d7a2))

## [1.0.21-dev.28](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.27...v1.0.21-dev.28) (2026-11-13)


### Features


## [1.0.21-dev.27](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.26...v1.0.21-dev.27) (2026-11-13)


### Bug Fixes


## [1.0.21-dev.26](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.25...v1.0.21-dev.26) (2026-11-13)


### Features


## [1.0.21-dev.25](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.24...v1.0.21-dev.25) (2026-11-13)


### Bug Fixes

* testing Walgreens 118.1 ([3cb334b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3cb334b443d14ff5e17d86e47abe0bb7390086e3))

## [1.0.21-dev.24](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.23...v1.0.21-dev.24) (2026-11-13)


### Bug Fixes

* **settingshome:** disable the Pairip license check ([544de09](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/544de0979acb3ccbbada52e9bc827e2f623380fe))

## [1.0.21-dev.23](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.22...v1.0.21-dev.23) (2026-11-13)


### Features

* add Settings Home launcher ([03afa6c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/03afa6c6bcc6d45e2613f75fff71220a1857167c))

## [1.0.21-dev.22](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.21...v1.0.21-dev.22) (2026-11-13)


### Bug Fixes

* **justwatch:** block the 26.45.1 free-streaming pre-roll ads ([78a7d39](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/78a7d392044fc96cdc6b57da8945b2a25191e8e7))

## [1.0.21-dev.21](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.20...v1.0.21-dev.21) (2026-11-13)


### Bug Fixes

* **cnn:** keep the patches working on 26.23.0 and 26.21.0 ([f0a8af8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f0a8af8b02348b4a0849d42788bb8f8a1abc9df6))

## [1.0.21-dev.20](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.19...v1.0.21-dev.20) (2026-11-13)


### Bug Fixes

* testing CNN 26.23.0, JustWatch 26.45.1, NewsBreak 26.46.0 ([36d798d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/36d798d7c584623574c86186cfa33735cf067ab6))

## [1.0.21-dev.19](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.18...v1.0.21-dev.19) (2026-11-13)


### Bug Fixes

* **issue-forms:** list YouTube TV (Android TV) in the app dropdowns ([1491c2d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1491c2dbd0469ea8c29c23c16129623dd2492e26))


### Features

* add ad-free YouTube TV on Android TV via the Chromium-Cobalt shell ([e471d8c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e471d8c93f12e2a5b94d59a150d1e23ccedb0714))
* **yttvshell:** install YouTube TV as a standalone "YT TV+" app ([39e5bbb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/39e5bbb73a894a0828de6778c5ad2e6208429211))
* **yttvshell:** make the YouTube TV conversion explicit in Morphe Manager ([964c724](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/964c724d177e8c91a1dd74e06f047a48df00e09b))
* **yttvshell:** use YouTube TV's icon and banner for YT TV+ ([d56d4ca](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d56d4ca3b1ab1b5bbc6324f51f6424738b123a8b))

## [1.0.21-dev.18](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.17...v1.0.21-dev.18) (2026-11-12)


### Bug Fixes

* testing Visible 3.0.6 ([a9234d2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a9234d21503ae44dc8f76bb972888743451240c9))

## [1.0.21-dev.17](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.16...v1.0.21-dev.17) (2026-11-12)


### Features

* support the Disney+ and Starz Android TV builds ([4ee3aaf](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4ee3aafd82be861e3c6b0de3da32ccf8b282308c))


### Reverts

* Revert "feat: add Run on Android TV to streaming apps without a TV build" ([b151b68](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b151b68100669a08834f45c68d4265b2de5e7b76))
* Revert "feat: extend Run on Android TV to AMC+, Fox One, PBS, and Fandango at Home" ([5647117](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5647117868a7da3e1e94675cf8a7438cad6b31bb))

## [1.0.21-dev.16](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.15...v1.0.21-dev.16) (2026-11-12)


### Bug Fixes

* **yahoofinance:** hide the Premium upgrade card and the Premium perks row on Account ([86d2fe0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/86d2fe06f743a7131665088ec5759e98165096ad))
* **yahoofinance:** hide the remaining ad slots and article ads, and close the gaps they left ([43da8e0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/43da8e042020b089dcd8d8a5f80667bd5433f6dd))
* **yahoofinance:** tighten the space above Your most actives left by the removed ad ([6abb146](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6abb146ec63e1863fa18ea347b062bc748c0924a))


### Features

* add Run on Android TV to streaming apps without a TV build ([e967ef9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e967ef9f812b6ff340b2f8f2f8c05eed37b9e488))
* add Yahoo Finance ([cce8603](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cce86039ddc65bd9b6e4163f0e8790d120327cba))
* add Yahoo News ([8a75262](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8a7526234dcba9a909316ee0242327c818a999be))
* extend Run on Android TV to AMC+, Fox One, PBS, and Fandango at Home ([b2abfbb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b2abfbb5334df5099d29a597dc47472c7ee010f9))
* **yahoonews:** add Customize bottom bar, and Show unreleased features with Video tab, continuous picture-in-picture, and Listen ([05f65ac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/05f65ac541a2718dbffc64383ddaa29282e4ea6d))
* **yahoonews:** add Show Follow and Local ([57f0868](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/57f0868535e75d119a9249a3008759ed2d88e903))

## [1.0.21-dev.15](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.14...v1.0.21-dev.15) (2026-11-12)


### Bug Fixes

* **appletv:** support the Android TV build 17.0.3, and find the MetricsKit chunk by its contents ([82f6880](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/82f6880e02a58692fa3f826cfe97a8bd6fb7f7fe))
* testing AP News 6.32, Costco 26.10.3, theScore 26.16.1, and T-Mobile Play 19.5.2 as a standard target ([6a80146](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6a80146ee2d0bc79a309b0dff3ea703492647395))
* **tlife:** support 12.4.0, where Radar, Adobe, Amplitude, and Luciq classes are renamed ([3ff6486](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3ff6486c0b98fb1b278e44c55b4c6c25444e03d1))
* **washingtonpost:** support 7.19.0, and find the summary flag without a fixed field name ([f70fe4f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f70fe4f3f2a9a690d6139466e9aaffcfef537517))


### Features

* sort the patches of apps with five or more into folders in Morphe Manager ([85b2005](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/85b2005e0c5cc6db995b0826c49090611a18bd59))
* **tubi:** add Hide update prompts ([e4632c5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e4632c505b9d153a921d1163ccb1c2d608022817))

## [1.0.21-dev.14](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.13...v1.0.21-dev.14) (2026-11-12)


### Bug Fixes

* testing Starz 6.12.0 ([111cf80](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/111cf80680d8d6ae7eb50b7f61a05317d3c9cdd1))

## [1.0.21-dev.13](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.12...v1.0.21-dev.13) (2026-11-12)


### Bug Fixes

* **checkout51:** open gas offer details from the list, and add Directions in place of the blank details map ([f68e9b7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f68e9b71479a2a76ab212ad3c4b32bccfb0abd0a))
* **checkout51:** send the full station address to the maps app ([0de3e78](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0de3e7860f350f552ac61320704970e1e02ee479))


### Features

* add Strip affiliate links to every deal app, and clean shared and copied links ([5a1e267](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5a1e26775fe8fb26787ba6729f6732136c0b5d8a))
* **checkout51:** add Block location tracking, which stops Foursquare's Movement SDK ([cded9d8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cded9d880db2ad420aea1d893dfc82f41a55a544))
* **checkout51:** hide the location data notice ([d29d200](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d29d200b53d4f5b20df037871bdc06970d38d71c))
* **checkout51:** list gas offers over the blank gas map ([7d8af2b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7d8af2b0b02387caf368c39c442f4291193057c7))
* **checkout51:** show gas offers on OpenStreetMap in place of the blank Google maps ([95a7400](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/95a7400cf551baec87b7b81fdef70c7d1f553141))
* **dealnews:** support the public Play version 10.7.1 ([de96eb2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/de96eb217bf833198050f17e2a776bd01ecc545e))

## [1.0.21-dev.12](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.11...v1.0.21-dev.12) (2026-11-12)


### Features

* **tubi:** support the Android TV build 10.44.5001 ([cc03dd7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cc03dd716fc17875c95c0a63ebde0446d5be1918)), closes [#43](https://github.com/semicoloncolonel/mobile-morphe-patches/issues/43)
* **walmart:** hide card offers, Walmart+ promotions, creator videos, and pop-ups ([96bd978](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/96bd9784b45b8d05b70250de1f702e34d1d73345))

## [1.0.21-dev.11](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.10...v1.0.21-dev.11) (2026-11-12)


### Features

* **checkout51:** add GmsCore support and hide more pop-ups ([7de7ded](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7de7ded53fbc34260d38d2e0ce044ffcc4abbaec))

## [1.0.21-dev.10](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.9...v1.0.21-dev.10) (2026-11-12)


### Features

* add Checkout 51 ([d93fb98](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d93fb98fb184ac525b802e0a8f94d4146a202499))

## [1.0.21-dev.9](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.8...v1.0.21-dev.9) (2026-11-11)


### Bug Fixes

* testing ABC News 8.100.0, Fox News 5.50.0 ([cd29a65](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cd29a6504b4c41dff42aec6d9b5e1c0fc51d2f75))

## [1.0.21-dev.8](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.7...v1.0.21-dev.8) (2026-11-11)


### Features

* **retailmenot:** add Dark mode ([62e48c2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/62e48c29f08fb192fc5b5a9f7d1f0013bc336985))

## [1.0.21-dev.7](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.6...v1.0.21-dev.7) (2026-11-11)


### Features

* **retailmenot:** add Remove location access ([fc82afe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fc82afe5aa21072d13600f94edcfe60a8160d2a9))

## [1.0.21-dev.6](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.5...v1.0.21-dev.6) (2026-11-11)


### Features

* **retailmenot:** add Hide VPN connection ([98c3a6e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/98c3a6e93ebe51880ea57aa0270de8fb993ed65e))

## [1.0.21-dev.5](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.4...v1.0.21-dev.5) (2026-11-11)


### Features

* add RetailMeNot ([9063375](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/90633753d6d7456b98a4120c170ac7bf8181424f))

## [1.0.21-dev.4](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.3...v1.0.21-dev.4) (2026-11-11)


### Features

* add Flipp, with Block ads and Skip tutorials ([28e6b7c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/28e6b7ce5028f73134756c9c92389fcb2f80af99))
* add Slickdeals and DealNews ([c42295c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/c42295c27047c251a6bc09ab9b44b9b1f5922b6a))

## [1.0.21-dev.3](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.2...v1.0.21-dev.3) (2026-11-11)


### Bug Fixes

* testing Prime Video 3.0.480.847, White House 47.7.11, Tubi 10.44.3, The New York Times 11.99.0 ([2e36fc2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2e36fc293145579dd3bf98521c45c3ae2c18e60b))


### Features

* add Hide editor articles and Dark mode to DealSeek ([dab8d4b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/dab8d4b3378c6355410530d9b78e0156dd8d93ab))
* add Hide sponsored listings to Walmart, The Home Depot, and CVS ([04b4334](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/04b4334467167c04b67b8beeb5867c1a3a7ff9a6))
* add Hide sponsored products and Hide surveys and rating prompt to Walgreens ([af4f975](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/af4f975985b5183cd435544cbd79c1d52bff0ec7))
* add Lowe's, with Hide sponsored listings and Disable AI ([bcb52ac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/bcb52ac936925ac10ff52dcf93eebf4a68479fe5))


### Reverts

* **justwatch:** remove the Unlock JustWatch Pro patch ([9d6e761](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9d6e761d978b00c2fd990b8bcc9efa72de0c152a))

## [1.0.21-dev.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.1...v1.0.21-dev.2) (2026-11-11)


### Features

* **justwatch:** add Unlock JustWatch Pro patch ([f6ea4ac](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f6ea4ac2cd6493084bc35e8bfbbdefa16b92f0be))
* **justwatch:** add Unlock JustWatch Pro patch ([f10d0b7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f10d0b75adda7922835945b83899b279641225cd))

## [1.0.21-dev.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.1...v1.0.21-dev.2) (2026-11-11)


### Features

* **justwatch:** add Unlock JustWatch Pro patch ([f10d0b7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f10d0b75adda7922835945b83899b279641225cd))

## [1.0.21-dev.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.21-dev.1...v1.0.21-dev.2) (2026-11-11)


### Features

* **justwatch:** add Unlock JustWatch Pro patch ([f10d0b7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f10d0b75adda7922835945b83899b279641225cd))

## [1.0.21-dev.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20...v1.0.21-dev.1) (2026-11-10)


### Bug Fixes

* testing My Verizon 22.3.5, Peacock 7.11.11 ([5354bb7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5354bb7747ba2f97cecc86a8b18870fae118dbe5))

## [1.0.20](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.19...v1.0.20) (2026-11-10)


### New apps

* add Kanopy, with Hide rating prompt, Hide survey, and Block analytics & tracking
* add CNBC
* add SiriusXM
* add Costco


### New patches

* add Hide rating prompt to every app
* add Video quality to HBO Max
* add Hide League Pass upsells to NBA, off by default


### Supported versions

* Disney+: 26.20.0+rc3-2026.11.02 is now a regular supported version, so Morphe Manager no longer offers 26.20.0+rc2-2026.10.28 as an update. 26.20.0+rc2-2026.10.28 is still supported.
* Walmart: 26.42.2 is now a regular supported version.
* support NBA 1.3.0, NewsBreak 26.45.1, NPS 2.16.0, Target 2026.44.0, Prime Video 3.0.480.747 and 3.0.479.847, Amazon Shopping 32.20.0.100, Moviebase 7.7.1, The New York Times 11.98.2, Substack 3.13.1, The Home Depot 8.2.6, and The Washington Post 7.18.4
* support T-Mobile Play 19.5.2 as experimental


### Fixes

* Disable Pairip license check no longer fails on an app version without Pairip, such as Moviebase 7.7.1
* say that Hide marketing pop-ups does not remove The Washington Post or WSJ paywalls

## [1.0.20-dev.7](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20-dev.6...v1.0.20-dev.7) (2026-11-10)


### Bug Fixes

* list Disney+ 26.20.0+rc3-2026.11.02 as a regular supported version, so Morphe Manager stops offering rc2 as an update ([f8acbe1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f8acbe15868b3314ec0b4f099892c3bca4a7b4fe))
* support the current public versions of Amazon Shopping, Moviebase, The New York Times, Prime Video, Substack, The Home Depot, and The Washington Post, and T-Mobile Play 19.5.2 as experimental ([cfba7a5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cfba7a55a1d40ea6abaf5548ae200350f02c9fe3))


### Features

* add Kanopy ([0ed4374](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0ed4374d47dc21faf6dd18d5dad6ae1c85b9ecc9))

## [1.0.20-dev.6](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20-dev.5...v1.0.20-dev.6) (2026-11-10)


### Bug Fixes

* testing NBA 1.3.0, NewsBreak 26.45.1 ([23521ad](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/23521adaf09d09f00001dc5d06a2b3dad08e8aae))

## [1.0.20-dev.5](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20-dev.4...v1.0.20-dev.5) (2026-11-10)


### Bug Fixes

* testing Prime Video 3.0.480.747 ([1ca95c8](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1ca95c88b14522953e5531f77f274f3559873b64))

## [1.0.20-dev.4](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20-dev.3...v1.0.20-dev.4) (2026-11-09)


### Bug Fixes

* support NPS 2.16.0, Target 2026.44.0 ([326ae5f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/326ae5fd796413fbee01ff3bbb47680b744def6a))

## [1.0.20-dev.3](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20-dev.2...v1.0.20-dev.3) (2026-11-09)


### Bug Fixes

* accept only the phone build of Disney+ 26.20.0+rc2-2026.10.28 ([851a29e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/851a29e2229af2f1c3b4569a40d9f9516b607832))
* say that Hide marketing pop-ups does not remove The Washington Post or WSJ paywalls ([8420d87](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/8420d87b82da0f4ae104413e4a92e3b999fc4535))

## [1.0.20-dev.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.20-dev.1...v1.0.20-dev.2) (2026-11-09)


### Bug Fixes

* let CNBC's Hide rating prompt include the shared one, and cover SiriusXM and Costco ([aaaa4db](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/aaaa4db447562617c23876539a09a958eee30151))


### Features

* add CNBC ([3015e53](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3015e53a5ac5bcfd0bf2d8a906dd5d9ee27425da))
* add Costco (experimental) ([7d36368](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7d36368fc4130c4833974a05f1ce545c5b925303))
* add Hide rating prompt to every app ([0b2d79a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/0b2d79afecd84d052ed905e834b7213fd625add8))
* add SiriusXM ([dde5670](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/dde5670a4ee1c2bc9cb9a0d9a2f52f73886c3544))

## [1.0.20-dev.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.19...v1.0.20-dev.1) (2026-11-09)


### Features

* add Video quality to HBO Max ([7c9a573](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7c9a5731e047973c9881966a7c011fe65a3ea875))

## [1.0.19](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.18...v1.0.19) (2026-11-09)


### Bug Fixes

* accept only the phone build of Disney+ 26.20.0+rc3-2026.11.02, and offer the Android TV build of HBO Max on Android 11 TVs ([1ef60e9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1ef60e920c9d22b634cd93118cf54da6204c6863))
* offer the Android TV build of HBO Max under the Play Store package name ([6d37589](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6d375899930a21cc780f6b586d446dac63222eff))

## [1.0.18](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.17...v1.0.18) (2026-11-09)


### Bug Fixes

* accept the Google Play build of JustWatch for Android TV, and support Disney+ 26.20.0+rc3-2026.11.02 ([4ac0e49](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4ac0e49848b6a5fc187d76a61245303e54015fdc))

## [1.0.17](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.16...v1.0.17) (2026-11-09)


### Bug Fixes

* support Prime Video 3.0.480.647 ([3cf56cd](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3cf56cdf2b997202112141d8c7365dfdd1387414))
* Support Walmart 26.42.2 as an experimental version ([7dc6058](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7dc6058ffb6122b9313e7d053b0de1c934259625))


### Features

* Add Auto-skip, release times, and player options to the Apple TV phone app ([fbf4267](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/fbf42678d06c666007ac88d06e350362e810bc47))
* Add JustWatch Watchlist filters and GmsCore support, and remove its empty banner spaces ([3bd544d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3bd544d35cf93b81e317bd55b0f436dccb1bc767))
* Add release times and analytics blocking to Apple TV on Android TV ([9d2a463](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/9d2a46362976b961bfd5dea388b5d441a3ab3264))

## [1.0.16](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.15...v1.0.16) (2026-11-08)


### Bug Fixes

* let YouTube TV's GmsCore support patch apply to 10.45.0, where Google moved the Android ID lookup ([5e21acc](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5e21accfcf41e7c134fb1bb413aa9a87b7483794))

## [1.0.15](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.14...v1.0.15) (2026-11-08)


### Bug Fixes

* block ads in NFL article clips without tripping the app's ad-blocker check ([3f2463f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3f2463f4fad9e6075bdda480e66e7d52d10105c0))
* build with Morphe patcher 2.3.0 ([3457197](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/345719765abbee0f7a7cadc5e06ca287e3427638))
* hide myAT&T's Andi button and Ask Andi card when Disable AI is on ([804397c](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/804397ce1b1ce54c09fe61931071e17093578b1d))
* label phone and TV builds in Morphe Manager, and keep pins on public app versions ([42e7bd2](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/42e7bd22c0affd29bfbaafd2c745c93feb13b1a8))
* let Pluto TV's Block analytics patch apply when the app has no DNS lookups to block ([868464e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/868464e82af6bc499320e44d642e596582666376))
* mark app versions from the dev branch as experimental, and skip HBO Max's social sign-in patch on the TV build ([dc84ef4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/dc84ef4ef58cc6de0bc27bd60c5a9fb8787243f4))
* mark NewsNation's Android TV build as a TV app ([994d017](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/994d01704492bc3caea6aeac18a2b398329a0810))
* show Recreation.gov's hidden ticket and booking details, and write booking windows as a day and time ([3751952](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3751952e501cb8acc130ad6680b50a5eb28c7d08))
* support the latest versions of 16 apps, and HBO Max on Android TV ([4abceb4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4abceb49a98da8c39107f1522a1cb87455771923))


### Features

* add a Highest quality patch for Tubi ([e025cb1](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e025cb10f72a1ad94516ed52f4931938325f31a0))
* add Truth Social ([a59fc13](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a59fc135ef84f86f9da88617582c849473e42ae9))
* support Apple TV on Android TV, with auto-skip for promos, recaps, and intros, and a hidden review prompt ([cf27426](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/cf2742673401b5c6bbba21ef597c8b4a5b9b9064))
* support HBO Max as the Play Store installs it (com.wbd.stream) ([d8c0d22](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d8c0d22ff0bfa83b67f4b7b94e47fadb63731563))

## [1.0.14](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.13...v1.0.14) (2026-11-07)


### Bug Fixes

* let Pluto TV's Block analytics patch apply when the app has no DNS lookups to block ([842166d](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/842166dfc1b79935f941de5db328265c54b035e6))
* resume Pluto TV at the right spot, and add a blocking level to its Block analytics patch ([3794c91](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3794c9155842fcc4a4b64d7bed29c0128d937d06))

## [1.0.13](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.12...v1.0.13) (2026-11-07)


### Bug Fixes

* say which build to patch for Pluto TV, Starz, and Disney+ on Android TV ([a3cc7ea](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a3cc7ea04ed28d2da29739c6af95acd315b3d36a))

## [1.0.12](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.11...v1.0.12) (2026-11-06)


### Features

* add C-SPAN, NewsNation, The Daily Wire, USA TODAY, Substack, MLB, NPR, AP News, and NewsBreak, and support Pluto TV on Android TV ([1173da3](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1173da345c569fefd1b41e4f2989594f8a9cd1fe))
* add theScore, Shudder, Sundance Now, ESPN betting and prediction-market removal, and WaPo and CNN fixes ([1dcbf4b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1dcbf4b74b98ba12c8ae16de695186fc47131e21))

## [1.0.11](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.10...v1.0.11) (2026-11-05)


### Features

* add Plex on Android TV, DealSeek and White House patches, and YouTube TV quality and picture-in-picture fixes ([4f44861](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/4f44861338a0473729178807822e582da9101f98))

## [1.0.10](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.9...v1.0.10) (2026-11-05)


### Bug Fixes

* find Tubi's ad-break error result instead of naming it ([1baffdb](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/1baffdb5319de5c6a05a127d2bdee833922f4456))

## [1.0.9](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.8...v1.0.9) (2026-11-05)


### Bug Fixes

* support the latest ESPN, Paramount+, Prime Video, Tubi, Mint Mobile, and JustWatch ([f3f0f3f](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f3f0f3f8266e3de743f3eacad3ff008ba02f0abb))


### Features

* add Plex ([3603e62](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3603e62aa65eb452dfeec3d102c3494c80c29f40))

## [1.0.8](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.7...v1.0.8) (2026-11-05)


### Features

* add Xumo Play, a YouTube TV live ad mask, and JustWatch on Android TV ([d15f7a0](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d15f7a02acba56a556b45bebb9fab8abd524174b))

## [1.0.7](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.6...v1.0.7) (2026-11-04)


### Features

* hide YouTube TV's membership upsell and show Recreation.gov lottery counts in a dialog ([61d64e4](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/61d64e4739af6a8420a31b0b0ba3f546b2df7304))

## [1.0.6](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.5...v1.0.6) (2026-11-03)


### Features

* add Moviebase and clean up the README ([e7cd229](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/e7cd229ce019db4d82239eeb974b157bb6b39a18))

## [1.0.5](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.4...v1.0.5) (2026-11-03)


### Features

* add ABC News, CBS News, NBC News, Fox Local, YouTube TV, and My Verizon ([7c2d45e](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/7c2d45ec6a80eff82baad07c9e1ccb32de79962a))

## [1.0.4](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.3...v1.0.4) (2026-11-02)


### Features

* add carrier, government, and Recreation.gov apps ([3bdb4b5](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/3bdb4b5b156e1fd3d2d5c8a2366f25a1cdf29bbd))

## [1.0.3](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.2...v1.0.3) (2026-11-02)


### Bug Fixes

* limit the store-tracking privacy patches to the shopping apps ([6b2084b](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6b2084b7427102f33ae145c979cee6a8d3e11805))
* offer Report Wi-Fi connection and Hide VPN connection on streaming and news apps only ([dc77c43](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/dc77c43a5527ea9b5741c22678a6aa8578179ca4))
* **primevideo:** rename shared Amazon permissions ([2eeb522](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2eeb5229cb3c1eee24dbfcbba2b31a7299e07477))


### Features

* add DealSeek and seven store apps, with shopping privacy patches ([6c6abfa](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/6c6abfa0cbaf084dbc779d87c37f3f2689c54a25))

## [1.0.2](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.1...v1.0.2) (2026-10-31)


### Features

* add carrier presets to Spoof carrier ([00bc6c7](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/00bc6c756b489d971dad5311f8eb5c53e746cacc))
* add Spoof carrier ([80bae66](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/80bae6637793cca09548af088d94554b2aad0b18))
* enable the shared patches for ESPN, NFL and NBA ([03128b9](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/03128b9714ccf176d544325039ab737a6907d90c))
* **espn:** add ESPN Skip ads and Block analytics ([a954b61](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/a954b61f8a932fb6fa5ca8c1d8150251abfd4ea8))
* **nba:** add NBA Skip ads, Disable Ask NBA AI and Block analytics ([11f9b1a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/11f9b1a0debc3d0c55bceeaf76373fd0f49ec62d))
* **nfl:** add NFL Skip ads and Block analytics ([5cd4dfe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5cd4dfecc8b41b0dba9d05e6673d97b03b32f4f9))

## [1.0.1](https://github.com/semicoloncolonel/mobile-morphe-patches/compare/v1.0.0...v1.0.1) (2026-10-31)


### Bug Fixes

* match the Fox IMA ad listener by name only ([ef0f399](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/ef0f39933a9730aeba05b1c12a1966a3efce0660))

# 1.0.0 (2026-10-31)


### Bug Fixes

* drop Hallmark+ ([5d9f0ee](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5d9f0eefb35c9befd083cd616cf5cf4cbe5e4004))
* Fox News ad crash and drop Samsung TV Plus ([2f7ff23](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2f7ff23c8a86979847aa0409703f2e8471696e4e))
* **msnow:** stop tracking SDKs without breaking startup ([10eec0a](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/10eec0aba4664d45346a8b8b7dbcfb455ce19ffe))
* **primevideo:** skip ads on accounts moved to the newer player ([5091b80](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/5091b802d527a1ad07cf6ca689c2d3593e8b4554))


### Features

* add Report Wi-Fi connection and Hide VPN connection ([dfd9a14](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/dfd9a14d49945ef7e1cdea8cc35db991203dbea6))
* **foxnews:** add Enable developer menu ([f89ae58](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/f89ae58e54744a0088b706da20f54d1ab9745b41))
* **hulu:** add Hulu support ([b227c17](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/b227c17c1e7efa1e4727d1ce88bc4cac8179c502))
* initial release of Mobile Stream Patches ([d73f7e6](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/d73f7e61f1bd721d758c1cc24edff668c2c00b7a))
* skip launch videos in AMC+, Disney+, Paramount+, Pluto TV, and Starz ([2c351fe](https://github.com/semicoloncolonel/mobile-morphe-patches/commit/2c351fe8248443e66941bacd9242abb468fe8047))
