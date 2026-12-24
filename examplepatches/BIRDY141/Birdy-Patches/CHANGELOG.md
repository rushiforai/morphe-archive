## [2.10.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.9.0...v2.10.0) (2026-12-23)

### ✨ New Features

* add Sidebar tab order setting to rearrange Search, Home, Subscriptions, Library, Shorts, and topic tabs ([95d4691](https://github.com/BIRDY141/Birdy-Patches/commit/95d4691b4fb73964f98a44760340a8677f165294))

## [2.9.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.8.0...v2.9.0) (2026-12-19)

### ✨ New Features

* add AiSList integration to warn about or hide AI-generated channels ([ab81096](https://github.com/BIRDY141/Birdy-Patches/commit/ab8109677815f398377b6f1d42364d226ba0ad74))
* add Disable Hover Autoplay toggle to stop preview autoplay on focus ([7a8462d](https://github.com/BIRDY141/Birdy-Patches/commit/7a8462d74e64f435225f6eced262692affcb037f))
* add Force Captions toggle to force captions on or off per video ([21bead3](https://github.com/BIRDY141/Birdy-Patches/commit/21bead37c0b1178ce84fd6e414b21afd5c22b488))
* add Grouped Auto-Generated Captions option for cleaner caption chunks ([bd699f3](https://github.com/BIRDY141/Birdy-Patches/commit/bd699f3e6e6b2c2f14a5e464b3a020dc1852a84c))
* add Hide Captions button toggle in player controls ([066115c](https://github.com/BIRDY141/Birdy-Patches/commit/066115cc50741a616b18fb83fc06c104bc2ebd5d))
* add independent Card Title Size scaling under Appearance & UI ([b9a91b1](https://github.com/BIRDY141/Birdy-Patches/commit/b9a91b12f61c404be00e1d0dbfd0c73e0cd1516b))
* add Launch on Specific Tab option to choose your startup tab ([6b98e2f](https://github.com/BIRDY141/Birdy-Patches/commit/6b98e2ff733c7d853fe2a9297867ce5566d48785))
* add scrollable player controls carousel with left/right arrows ([32162d4](https://github.com/BIRDY141/Birdy-Patches/commit/32162d44e85ea48bfe0976a46a077a4edafc251e))
* add SponsorBlock popup auto-hide timeout (5s, 7s, 10s, 15s) ([b6a2a0e](https://github.com/BIRDY141/Birdy-Patches/commit/b6a2a0ea0d480d74ded8c6b96c8fb9017abed0fe))
* add Subscriptions channel search with a built-in TV keyboard ([8186a97](https://github.com/BIRDY141/Birdy-Patches/commit/8186a97630620274d0292f868d2551c9fe30fd75))
* add Video Card Size scaling across the app (Extra small to Extra large) ([471a406](https://github.com/BIRDY141/Birdy-Patches/commit/471a406864a00be416b25d8a0e1c070cf8c43707))
* add Video Chapters button and drawer to browse and jump between chapters ([907094b](https://github.com/BIRDY141/Birdy-Patches/commit/907094b2d4b3cbf5caf689111d20eb3db8926830))
* add Video End-Time clock showing when the current video will finish ([08c5c35](https://github.com/BIRDY141/Birdy-Patches/commit/08c5c35a25a216e8bfff05593610d6692417b288))
* reorganize Settings with Miscellaneous, AiSList, and DeArrow tabs and RYD in Video ([c4a9df1](https://github.com/BIRDY141/Birdy-Patches/commit/c4a9df100ffdf1d563c9cf306abb30c53a9e3516))
* show 4 videos per row in Subscriptions on Small and Extra small card sizes ([bd07503](https://github.com/BIRDY141/Birdy-Patches/commit/bd075033fec794c3af8ace22f632534fd307cc37))

### 🔧 Improvements

* connect Home and Search quick-action bar to scroll smoothly with suggested videos ([68707cc](https://github.com/BIRDY141/Birdy-Patches/commit/68707cc88057eda966930ca7adc79eef7a0b4af4))
* faster patching time ([0a6c513](https://github.com/BIRDY141/Birdy-Patches/commit/0a6c5138b4fe4b07a863c6c5b1e4cd4622fd7416))
* place 1x (Normal) playback speed naturally between 0.75x and 1.25x ([2eed5de](https://github.com/BIRDY141/Birdy-Patches/commit/2eed5dec35efe6e156d37e8965046f7122226862))
* smoother scrolling across Home, Subscriptions, and Library ([dd18f5d](https://github.com/BIRDY141/Birdy-Patches/commit/dd18f5d912581a5fd85efd9e28c140dc08915f02))
* sync default playback speed with the in-app speed picker ([fabfdac](https://github.com/BIRDY141/Birdy-Patches/commit/fabfdacb2c1a3ec3738d80fe7b1781119281befe))
* update translations across English, Spanish, Arabic, French, and Russian ([01fc5fb](https://github.com/BIRDY141/Birdy-Patches/commit/01fc5fbef1dc9dd0d6ced71675ed0879d1ed20af))

### 🐛 Bug Fixes

* make GmsCore support optional by default during patching ([d21d249](https://github.com/BIRDY141/Birdy-Patches/commit/d21d249409ed90b5006f468b72ec1b115b5c7e02))
* prevent Picture-in-Picture (PiP) from closing the app or pausing playback ([2092fb0](https://github.com/BIRDY141/Birdy-Patches/commit/2092fb049685d166d6d6e7e5471cbc051839c6ef))
* prevent suggested videos from breaking when quick actions above suggested are disabled ([b1a46f7](https://github.com/BIRDY141/Birdy-Patches/commit/b1a46f7bbaf79992fde6c341685f57810b83f909))
* prevent the first Short from disappearing after leaving the right menu ([992465b](https://github.com/BIRDY141/Birdy-Patches/commit/992465bd9c58e801b17ee1f5ee9b22b70b39c256))
* prevent the Library Watch later button from disappearing after leaving the menu ([b2c82ef](https://github.com/BIRDY141/Birdy-Patches/commit/b2c82ef6e3b2f45eb56dd6c8cd0b2aafc6550adf))
* show BirdyTV in Android TV Recent Apps and third-party launchers ([0e45c05](https://github.com/BIRDY141/Birdy-Patches/commit/0e45c05ce3cf87f41dd1f15ec454be7ccbbe39e9))
* support selecting a folder from Morphe Manager's directory picker for Custom Branding ([054c4ed](https://github.com/BIRDY141/Birdy-Patches/commit/054c4eddec1fcf76cf3646bff35f8ecc107301dd))

## [2.8.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.7.3...v2.8.0) (2026-12-08)

### ✨ New Features

* **i18n:** add full Russian translation (ru.json) ([ea0d027](https://github.com/BIRDY141/Birdy-Patches/commit/ea0d02769ed2ffc7a0e7ceeb8177c790968c86b3)), closes [#7](https://github.com/BIRDY141/Birdy-Patches/issues/7)

## [2.8.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.7.3...v2.8.0) (2026-12-08)

### ✨ New Features

* **i18n:** add full Russian translation (ru.json) ([ea0d027](https://github.com/BIRDY141/Birdy-Patches/commit/ea0d02769ed2ffc7a0e7ceeb8177c790968c86b3)), closes [#7](https://github.com/BIRDY141/Birdy-Patches/issues/7)

## [2.7.3](https://github.com/BIRDY141/Birdy-Patches/compare/v2.7.2...v2.7.3) (2026-12-07)

### 🐛 Bug Fixes

* **GmsCore support:** make GmsCore support opt-in by default so standard patching runs without MicroG popup ([0459757](https://github.com/BIRDY141/Birdy-Patches/commit/0459757f40b01d9b5136858744867c41c943db9d))

## [2.7.2](https://github.com/BIRDY141/Birdy-Patches/compare/v2.7.1...v2.7.2) (2026-12-07)

### 🐛 Bug Fixes

* **Custom branding:** support folder picker selection in Morphe Manager and document setup steps ([3ae5355](https://github.com/BIRDY141/Birdy-Patches/commit/3ae5355503c21c3043fa3c206ac1a5cebc3530ce))

## [2.7.1](https://github.com/BIRDY141/Birdy-Patches/compare/v2.7.0...v2.7.1) (2026-12-07)

### 🐛 Bug Fixes

* **Custom branding:** support direct HTTPS PNG URLs, auto-resolve Android storage paths, and add xhdpi TV banner scaling ([2b8a579](https://github.com/BIRDY141/Birdy-Patches/commit/2b8a579fa5a0d6cf7e2f587c76aa3c4497db73fe))
* **GmsCore support / Change package name:** prevent launch crash when GmsCore support is disabled while keeping MicroG-RE prompt when enabled ([a0ec0d4](https://github.com/BIRDY141/Birdy-Patches/commit/a0ec0d4aa791de571ba22bfab7842192c63d1211))
* **Morphe Manager compatibility:** enforce armeabi-v7a build version codes for universal 32-bit and 64-bit Android TV installation ([eac68f1](https://github.com/BIRDY141/Birdy-Patches/commit/eac68f14e5610855c005d3e9890ce564cee46c82))
* **On-screen clock & Player quick actions:** use Android native timezone offset for accurate TV time and eliminate Search/Home button flashing on seekbar transitions ([e2c6ac9](https://github.com/BIRDY141/Birdy-Patches/commit/e2c6ac92da935850a0deffc89fee5682da90360e))
* **Play queue & In-player Home:** add slide-right removal animation, remove header shortcut hint text, and deduplicate InnerTube session headers ([19b8b4d](https://github.com/BIRDY141/Birdy-Patches/commit/19b8b4d7f2ed0bb46fcff5bea538de5d8bd23312))

## [2.7.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.6.0...v2.7.0) (2026-12-07)

### ✨ New Features

* add Appearance tab with Dark Gradient App Themes (5 presets + remote color picker) and On-screen TV Clock ([b6e7b3a](https://github.com/BIRDY141/Birdy-Patches/commit/b6e7b3a71f18d464cc82f886a0181bd80ae7ea86))
* add Auto-scroll Shorts option and fix custom playback speed drawer persistence ([f69cf09](https://github.com/BIRDY141/Birdy-Patches/commit/f69cf0951dc384584b4f4d193c0dfddf468fc608))
* add custom PNG app icon and TV banner options to Custom branding patch ([cd8c25d](https://github.com/BIRDY141/Birdy-Patches/commit/cd8c25db25f09f85604908dd04cda1bf04c70fb0))
* add Fix YouTube links setting in About with native Open-with picker on Android TV ([ee90bd5](https://github.com/BIRDY141/Birdy-Patches/commit/ee90bd59435311e27291fc0ad33b1d06f8b7034d))
* add full-screen translucent Home, Subscriptions & Library in-player overlay with 60fps scrolling and long-press actions ([a990ff1](https://github.com/BIRDY141/Birdy-Patches/commit/a990ff15483b0638bbac5eb00fc00f7acb6519a0))
* hide QR code and shopping ad overlays in both Shorts and the main video player ([40e43a7](https://github.com/BIRDY141/Birdy-Patches/commit/40e43a778838e7cf77019becf8dd8754b304d93f))

### 🐛 Bug Fixes

* remove duplicate BirdyTV About entries from YouTube's main Settings menu ([1d22bb2](https://github.com/BIRDY141/Birdy-Patches/commit/1d22bb23a48beb5ab846beacec4a1727d9ffa4f9))
* set extractNativeLibs=true in Spoof device patch for merged split APK compatibility ([690788c](https://github.com/BIRDY141/Birdy-Patches/commit/690788c36d23104f5e6afc00e5e6e23b2f52139c))

## [2.6.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.5.0...v2.6.0) (2026-12-05)

### ✨ New Features

* **account:** auto-skip startup account picker by selecting last used profile ([d39f41c](https://github.com/BIRDY141/Birdy-Patches/commit/d39f41cddf9c74e9a0dbcb06a742e705962f9121))
* **player:** add Screen Dimming menu & toggle button, double-press Seek Step, translucent capsules, and separate Queue settings ([7a4e066](https://github.com/BIRDY141/Birdy-Patches/commit/7a4e066a9eeaf78e6a298ebdd5df28a3da05ed17))
* **queue:** add Video Queue button, session queue drawer, and native long-press queue menu ([16544fd](https://github.com/BIRDY141/Birdy-Patches/commit/16544fde55f4f397efcb2dba0f08367846fa896d))
* **shorts:** add Hide Shorts everywhere option and rename tab/shelf toggle ([5ad001e](https://github.com/BIRDY141/Birdy-Patches/commit/5ad001ef2b5d0d072ad6002f1f90eb2148b06bd5))

### 🐛 Bug Fixes

* **captions:** fix manual auto-translate selection, instant Captions menu label sync, and speed observer performance ([1bb43f5](https://github.com/BIRDY141/Birdy-Patches/commit/1bb43f55ce3a5dc25023e49291c7b511be754d00))

## [2.5.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.4.0...v2.5.0) (2026-12-05)

### ✨ New Features

* **gms:** change default patched package name to app.birdytv.android.youtube.tv and update README for v2.5.0 ([1a8528a](https://github.com/BIRDY141/Birdy-Patches/commit/1a8528af983fd1bf41156b561384cb7711985bed))

## [2.1.0](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.14...v2.1.0) (2026-12-05)

### ✨ New Features

* **captions:** native timedtext auto-translate interceptor via NetBridge with sentence-aware translation ([67e7706](https://github.com/BIRDY141/Birdy-Patches/commit/67e7706ddbcacf9762e736068de9121009138873))
* **compatibility:** add YouTube for Android TV 8.03.302 target support ([961f766](https://github.com/BIRDY141/Birdy-Patches/commit/961f766b842032a15a41700078417fad48485b55))
* **player:** add native +100% Volume Boost, cycling Sleep Timer, hide end-screens, and hide watermark ([99afe0b](https://github.com/BIRDY141/Birdy-Patches/commit/99afe0bbb9d9991a48452b3d6e60f30e1cc7ea98))
* **settings:** grey out disabled sub-options, remove prompt_all, default DeArrow/Shorts off, and complete EN/ES/AR/FR locales ([5d29a65](https://github.com/BIRDY141/Birdy-Patches/commit/5d29a65c79be74806ef7831f7bf569adcf7401d1))
* **settings:** reorganize Video, Shorts, Player Controls, and DeArrow tabs with section headers ([30814d8](https://github.com/BIRDY141/Birdy-Patches/commit/30814d84ecd4a6cecad3663343ec4de17d31472c))
* **sponsorblock:** attach timeline colors directly via CSS and mount skip popup inside video player ([687503a](https://github.com/BIRDY141/Birdy-Patches/commit/687503afffb9a0fe1d48ab390edb01815147541b))
* **video:** add Background Play toggle in BirdyTV Video settings ([7966822](https://github.com/BIRDY141/Birdy-Patches/commit/7966822270e39a025c60da5dc0b676ced1800ff2))
* **video:** add custom seek step interval (5s / 10s / 15s / 30s) ([f112fe7](https://github.com/BIRDY141/Birdy-Patches/commit/f112fe7f48402e70921bcf71566445600cc782ac))
* **video:** add Disable HDR, VP9/AVC codec preference, 65 auto-translate languages, and fix video-language captions ([b47e370](https://github.com/BIRDY141/Birdy-Patches/commit/b47e37098b1ea82138be0554808075b390e6a766))

### 🐛 Bug Fixes

* **ads:** block Shorts adClientParams entries and skip Sponsored Shorts overlays ([38513b5](https://github.com/BIRDY141/Birdy-Patches/commit/38513b5152e3cc8e35bbfee940fd4be8c444aa05))
* **boot:** keep RECEIVE_BOOT_COMPLETED so leaving the app does not crash ([dd1713d](https://github.com/BIRDY141/Birdy-Patches/commit/dd1713df47be70dedff0541cbb8d9c0f708dac21))

## [2.0.14](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.13...v2.0.14) (2026-12-05)

### 🐛 Bug Fixes

* **settings:** size the hub sidebar in rem so it keeps its width on YouTube TV ([#3](https://github.com/BIRDY141/Birdy-Patches/issues/3)) ([44d2357](https://github.com/BIRDY141/Birdy-Patches/commit/44d23571cff9a31019deaa9ceb039da5140f1cb8))

## [2.0.13](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.12...v2.0.13) (2026-11-28)

### 🐛 Bug Fixes

* **ads:** filter Shorts ad endpoints and auto-skip active Shorts ads ([46dc2ee](https://github.com/BIRDY141/Birdy-Patches/commit/46dc2eebb6e4c6da0303dccd7181bd888959b94b))
* **captions:** stop overwriting Video Settings auto-translate when default is video ([d8e813d](https://github.com/BIRDY141/Birdy-Patches/commit/d8e813da421f015a47b25fe0ac48b51fdd358b77))
* **sponsorblock:** center 6px unfocused seekbar markers cleanly on track ([4816aa2](https://github.com/BIRDY141/Birdy-Patches/commit/4816aa2d5100d35bf4829f0f31d3bd19e8263459))

## [2.0.12](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.11...v2.0.12) (2026-11-28)

### 🐛 Bug Fixes

* **ads:** block Shorts adBreakServiceRenderer, adBreakParams, and ad overlay ([5446c11](https://github.com/BIRDY141/Birdy-Patches/commit/5446c119e679d6ac2529bd0379447a6c91122d0a))
* **captions:** wait for captions module tracklist and normalize translationLanguage ([9ef38d7](https://github.com/BIRDY141/Birdy-Patches/commit/9ef38d7219318e53289d8ff3ec512e3275d6642f))
* **sponsorblock:** match 6px unfocused seekbar height ([c7d4069](https://github.com/BIRDY141/Birdy-Patches/commit/c7d4069aef41434f6d22e56a0b8523e12ab68b6a))

## [2.0.11](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.10...v2.0.11) (2026-11-28)

### 🐛 Bug Fixes

* **ads:** block Shorts reelWatchEndpoint adParams and shortsAdRenderer ([13c64bd](https://github.com/BIRDY141/Birdy-Patches/commit/13c64bdca733c8f23303489a1858f4bf5ad4f8bf))
* **captions:** populate translationLanguages and match player translation object ([bebf4ab](https://github.com/BIRDY141/Birdy-Patches/commit/bebf4ab38a5e0973ef29bb9a19d0f527d24e4b93))
* **sponsorblock:** center unfocused seekbar markers on 4px track ([2dfd0ba](https://github.com/BIRDY141/Birdy-Patches/commit/2dfd0ba2eef246867aacb9a87508aff1dcfc5ba9))

## [2.0.10](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.9...v2.0.10) (2026-11-28)

### 🐛 Bug Fixes

* **player:** align unfocused seekbar, fix auto-translated captions, and block Shorts ads ([d608604](https://github.com/BIRDY141/Birdy-Patches/commit/d60860411baa01e13a30eec6e4264eafb7e42328))

## [2.0.9](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.8...v2.0.9) (2026-11-28)

### 🐛 Bug Fixes

* **sponsorblock:** align seekbar markers to inner bar and keep original skip prompt position ([a446ed6](https://github.com/BIRDY141/Birdy-Patches/commit/a446ed68027a9e57503e709a1046640c762cc3a7))

## [2.0.8](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.7...v2.0.8) (2026-11-28)

### 🐛 Bug Fixes

* **sponsorblock:** publish release v2.0.8 ([27a51a7](https://github.com/BIRDY141/Birdy-Patches/commit/27a51a72a1b56f894632456f729483d962dc4419))
* **sponsorblock:** thicker unfocused seekbar and anchor skip prompt to video frame behind controls ([54021b2](https://github.com/BIRDY141/Birdy-Patches/commit/54021b2184ead1964bafdf92cb0ca4557d99edd2))

## [2.0.8](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.7...v2.0.8) (2026-11-28)

### 🐛 Bug Fixes

* **sponsorblock:** thicker unfocused seekbar and anchor skip prompt to video frame behind controls ([54021b2](https://github.com/BIRDY141/Birdy-Patches/commit/54021b2184ead1964bafdf92cb0ca4557d99edd2))

## [2.0.7](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.6...v2.0.7) (2026-11-28)

### 🐛 Bug Fixes

* **sponsorblock:** publish release with seekbar thickness and focus-gated skip prompt ([85ced04](https://github.com/BIRDY141/Birdy-Patches/commit/85ced042be7b4e8c35ee99d503117372dd44602b))

## [2.0.6](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.5...v2.0.6) (2026-11-28)

### 🐛 Bug Fixes

* **sponsorblock:** match unfocused seekbar thickness and only intercept OK when video is focused ([e13d09a](https://github.com/BIRDY141/Birdy-Patches/commit/e13d09a081148dcb1456d0c96d0246802b1ee785))

## [2.0.5](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.4...v2.0.5) (2026-11-28)

### 🐛 Bug Fixes

* **sponsorblock:** release seekbar segment styling ([0dc9f5b](https://github.com/BIRDY141/Birdy-Patches/commit/0dc9f5b782c4fb3f1ac638188eee07d8f7642824))

## [2.0.4](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.3...v2.0.4) (2026-11-28)

### 🐛 Bug Fixes

* **captions:** allow manual caption changes when default caption language is video ([8ea4a86](https://github.com/BIRDY141/Birdy-Patches/commit/8ea4a8638cf931aedb3ccfffb2bf08051477afe0))

## [2.0.3](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.2...v2.0.3) (2026-11-28)

### 🐛 Bug Fixes

* **captions:** use video's defaultCaptionTrackIndex when caption language is set to video ([a0a37c4](https://github.com/BIRDY141/Birdy-Patches/commit/a0a37c41229c2ae8e325e5da2c07a8a343f221af))

## [2.0.2](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.1...v2.0.2) (2026-11-28)

### 🐛 Bug Fixes

* **captions:** reliably enforce caption language after player init ([6eb3c9a](https://github.com/BIRDY141/Birdy-Patches/commit/6eb3c9a36a48bb3e6ff172016440837eab387e68))

## [2.0.1](https://github.com/BIRDY141/Birdy-Patches/compare/v2.0.0...v2.0.1) (2026-11-28)

### 🐛 Bug Fixes

* **speed:** avoid overwriting chevron element on Speed settings row ([c5c9a60](https://github.com/BIRDY141/Birdy-Patches/commit/c5c9a60918f5d345d9cfbe19ac3e64e963960354))

## [2.0.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.28.0...v2.0.0) (2026-11-28)

### ⚠ BREAKING CHANGES

* Official release
* Official release

### ✨ New Features

* official release ([f675292](https://github.com/BIRDY141/Birdy-Patches/commit/f675292f257c2c1bb4109c82cc2737c48418ed1c))
* official release ([9f5623e](https://github.com/BIRDY141/Birdy-Patches/commit/9f5623e6c4b0f30ba1ea7e9b41306aa1b4cbd23f))
* **patches:** remove universal Clone app patch ([28a7162](https://github.com/BIRDY141/Birdy-Patches/commit/28a7162a16ce00050a04b60747e52f5fadfd7cc7))

## [1.28.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.27.0...v1.28.0) (2026-11-27)

### ✨ New Features

* **release:** clean up repo, integrate PiP into settings, remove diagnostics, and update README ([a32dd45](https://github.com/BIRDY141/Birdy-Patches/commit/a32dd4563b2288d89b42f6823e283e3dd0cf32c2))

## [1.27.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.26.0...v1.27.0) (2026-11-27)

### ✨ New Features

* **settings:** remove startup tab feature ([1ff0f59](https://github.com/BIRDY141/Birdy-Patches/commit/1ff0f593bb8c7e9dc7ca44b0a85b3b200af45e8b))

## [1.26.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.25.0...v1.26.0) (2026-11-27)

### ✨ New Features

* **branding,settings:** switch to birdy_red_banner, white pills without grey row, and robust startup guide navigation ([fa3fc17](https://github.com/BIRDY141/Birdy-Patches/commit/fa3fc1732da7b4ea4e9c8840004d7e3b5efbadba))

## [1.25.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.24.0...v1.25.0) (2026-11-27)

### ✨ New Features

* **branding,settings:** fix red launcher banner, white toggles, language dropdown in about, sidebar icon fill, and startup tab ([64873bc](https://github.com/BIRDY141/Birdy-Patches/commit/64873bc2ed6234b676ae6f44dcb66253169899f1))

## [1.24.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.23.2...v1.24.0) (2026-11-27)

### ✨ New Features

* **speed,ui:** overhaul settings hub UI, per-video speed, default speed setting, startup tab, and smooth speed drawer scrolling ([4c4a767](https://github.com/BIRDY141/Birdy-Patches/commit/4c4a76716b431e44b484f5709a7bcadc8a8ff7fe))

## [1.23.2](https://github.com/BIRDY141/Birdy-Patches/compare/v1.23.1...v1.23.2) (2026-11-27)

### 🐛 Bug Fixes

* **speed:** apply 38px title, 98px pill containers, and 680px native-width drawer ([8219188](https://github.com/BIRDY141/Birdy-Patches/commit/82191882cc4da229b2ab08a32dd17bde331fef28))

## [1.23.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.23.0...v1.23.1) (2026-11-27)

### 🐛 Bug Fixes

* **speed,banner:** fix drawer self-hiding loop, smooth 0.35s animation, and overwrite obfuscated res/dN.png banner ([346a7e5](https://github.com/BIRDY141/Birdy-Patches/commit/346a7e5869d7990559139806b645b25650294add))

## [1.23.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.12...v1.23.0) (2026-11-27)

### ✨ New Features

* **speed,branding:** add slide animation, 740px width, larger pills, and universal launcher banner ([c76d10f](https://github.com/BIRDY141/Birdy-Patches/commit/c76d10f1fcbbfd6e720e427b23e11886ff6627c0))

## [1.22.12](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.11...v1.22.12) (2026-11-27)

### 🐛 Bug Fixes

* **build:** add mavenCentral to pluginManagement repositories for transitive plugin dependencies ([d7b6ec0](https://github.com/BIRDY141/Birdy-Patches/commit/d7b6ec0c75c47f96a26898366e319943140e3d44))
* **speed,settings:** suppress default speed dialog, launch 1-to-1 custom drawer, and fix Birdy settings overlap ([12a6a68](https://github.com/BIRDY141/Birdy-Patches/commit/12a6a68bdfe6d602726a83b3290d505ac6dd951d))

## [1.22.11](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.10...v1.22.11) (2026-11-27)

### 🐛 Bug Fixes

* **speed:** complete 1-to-1 re-implementation from scratch for native speed menu ([9a51542](https://github.com/BIRDY141/Birdy-Patches/commit/9a515421d1058c6fbda8dabf80089d735df4750f))

## [1.22.10](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.9...v1.22.10) (2026-11-27)

### 🐛 Bug Fixes

* **speed,deploy:** stack speed items cleanly in flex column without breaking dialog layout and update in-place via adb install -r ([49c7294](https://github.com/BIRDY141/Birdy-Patches/commit/49c7294dfe0d3bbd1c0511b85553834dcd73ebf2))

## [1.22.9](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.8...v1.22.9) (2026-11-27)

### 🐛 Bug Fixes

* **speed:** remove ancestor clipping boundaries to display full speed list ([f4ff296](https://github.com/BIRDY141/Birdy-Patches/commit/f4ff2960425a50098bd8ce1edd26fddb82d3307d))

## [1.22.8](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.7...v1.22.8) (2026-11-27)

### 🐛 Bug Fixes

* **speed:** expand container height and accurately toggle checkmark icons ([70c01f8](https://github.com/BIRDY141/Birdy-Patches/commit/70c01f897ac05c2468a16c7023fb6fb36318d360))

## [1.22.7](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.6...v1.22.7) (2026-11-27)

### 🐛 Bug Fixes

* **speed:** preserve native drawer layout and enable full D-pad list navigation ([98f9985](https://github.com/BIRDY141/Birdy-Patches/commit/98f998537fac1bd823e8d15c95ecc301c44b135a))

## [1.22.6](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.5...v1.22.6) (2026-11-27)

### 🐛 Bug Fixes

* **speed:** avoid TrustedHTML violation when rebuilding speed menu container ([6ab2c26](https://github.com/BIRDY141/Birdy-Patches/commit/6ab2c26dc02ad1b04b6ed86f98c9cf16800e1371))

## [1.22.5](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.4...v1.22.5) (2026-11-27)

### 🐛 Bug Fixes

* **speed,branding:** instant 1-to-1 native speed menu and centered red launcher banner ([df28ab1](https://github.com/BIRDY141/Birdy-Patches/commit/df28ab1a7dd278956b4c18aceeaab6f245ffdfd3))

## [1.22.4](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.3...v1.22.4) (2026-11-27)

### 🐛 Bug Fixes

* **speed,branding:** populate speed options in native menu container and restore stock icon/banner resource mapping ([70933bb](https://github.com/BIRDY141/Birdy-Patches/commit/70933bb00600c982a2f775d9393149fdc0bac3a2))

## [1.22.3](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.2...v1.22.3) (2026-11-27)

### 🐛 Bug Fixes

* **branding,speed:** use fresh birdy_red_* resource names and mount idom-safe speed picker overlay ([2da045f](https://github.com/BIRDY141/Birdy-Patches/commit/2da045f86a863e89c117fdd66167b3d35ac3b93d))

## [1.22.2](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.1...v1.22.2) (2026-11-27)

### 🔧 Improvements

* **js:** remove full-DOM D-pad scans in sponsorblock/dearrow and fix speed popup detection ([bc4ddcb](https://github.com/BIRDY141/Birdy-Patches/commit/bc4ddcb0969a34b3e82afa9c671f641bd455fcce))

## [1.22.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.22.0...v1.22.1) (2026-11-27)

### 🔧 Improvements

* **quality,dearrow:** cache decoded settings, consolidate polling timers, and skip hidden tabs ([a4a3da6](https://github.com/BIRDY141/Birdy-Patches/commit/a4a3da6ae67322dd8ca9d6e0fe84b20cd1da5c8f))

## [1.22.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.21.1...v1.22.0) (2026-11-27)

### ✨ New Features

* update patches ([39e96d9](https://github.com/BIRDY141/Birdy-Patches/commit/39e96d9c6d3fc93ae918e9d62820ded0515340aa))

## [1.21.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.21.0...v1.21.1) (2026-11-27)

### 🐛 Bug Fixes

* **branding:** release restored red BirdyTV logo and banner ([d1df9a1](https://github.com/BIRDY141/Birdy-Patches/commit/d1df9a1eb550609889ef42316495f7932ad7b30b))
* **branding:** trigger release with restored original red logo and banner ([88555b8](https://github.com/BIRDY141/Birdy-Patches/commit/88555b8c831da1c921a6be9d96a98ecee4324dd2))

## [1.21.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.21.0...v1.21.1) (2026-11-27)

### 🐛 Bug Fixes

* **branding:** trigger release with restored original red logo and banner ([88555b8](https://github.com/BIRDY141/Birdy-Patches/commit/88555b8c831da1c921a6be9d96a98ecee4324dd2))

## [1.21.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.20.1...v1.21.0) (2026-11-27)

### ✨ New Features

* **speed,branding:** populate custom speeds in YouTube speed menu and fix obfuscated icon/banner branding ([faf27cd](https://github.com/BIRDY141/Birdy-Patches/commit/faf27cd56368e875a7fa870440da0261442b318b))

## [1.20.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.20.0...v1.20.1) (2026-11-27)

### 🐛 Bug Fixes

* **pip,speed:** move PiP button next to comments with icon/click handler and poll speed rates ([0372c04](https://github.com/BIRDY141/Birdy-Patches/commit/0372c045cbc5f488f17c953384fa63a22636dca2))

## [1.20.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.19.1...v1.20.0) (2026-11-27)

### ✨ New Features

* **pip,speed:** trigger PiP via player button only and unlock speed menu ([387bf81](https://github.com/BIRDY141/Birdy-Patches/commit/387bf81029300f078996fb7dd4db386827b3e15a))

## [1.19.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.19.0...v1.19.1) (2026-11-27)

### 🐛 Bug Fixes

* **pip:** use invoke-static/range for p0 register > v15 ([5d257d6](https://github.com/BIRDY141/Birdy-Patches/commit/5d257d6275e88173cf0ba3fcaca3a6bd31d5eafa))

## [1.19.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.18.0...v1.19.0) (2026-11-27)

### ✨ New Features

* **pip,speed,branding:** add PiP patch, unlock playback speed (0.25x-4x), and BirdyTV branding icons ([ada700a](https://github.com/BIRDY141/Birdy-Patches/commit/ada700a4b6099243f66f7b34ae3f3a15015d5666))

## [1.18.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.17.2...v1.18.0) (2026-11-27)

### ✨ New Features

* **player:** add Hide Join button and strengthen Subscribe button matching ([5d36d30](https://github.com/BIRDY141/Birdy-Patches/commit/5d36d30e0fc92c0109ae4518cd9701f402915242))

## [1.17.2](https://github.com/BIRDY141/Birdy-Patches/compare/v1.17.1...v1.17.2) (2026-11-27)

### 🐛 Bug Fixes

* **captions:** force ON_REQUIRED, update captionTrackIndices, and toggleSubtitlesOn ([3f9298e](https://github.com/BIRDY141/Birdy-Patches/commit/3f9298e8d8ca6d41ac11ed38494e7b240fcc7fcb))

## [1.17.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.17.0...v1.17.1) (2026-11-27)

### 🐛 Bug Fixes

* **quality:** use youtv.rawParse to prevent JSON.parse recursion freeze ([6763c33](https://github.com/BIRDY141/Birdy-Patches/commit/6763c337e7174e2e5dce0321b55ba24d2b8caf7b))

## [1.17.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.16.0...v1.17.0) (2026-11-27)

### ✨ New Features

* **video,shorts:** add caption language, auto-translate, original title, and original audio settings ([377a7ea](https://github.com/BIRDY141/Birdy-Patches/commit/377a7ea379e8c6efe5019f2731bf92d0cb786126))

## [1.16.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.15.1...v1.16.0) (2026-11-27)

### ✨ New Features

* **quality:** add Video tab and force quality dropdowns for Videos and Shorts ([4663faa](https://github.com/BIRDY141/Birdy-Patches/commit/4663faadb9923b7cd6f4f4a3fb930ede0f9dee8c))

## [1.15.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.15.0...v1.15.1) (2026-11-26)

### 🐛 Bug Fixes

* **dearrow:** proxy thumbnails through NetBridge as data URIs to satisfy Cobalt CSP ([0feced3](https://github.com/BIRDY141/Birdy-Patches/commit/0feced309ecc3b858f234b9e2ff76c73430dde6b))

## [1.15.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.14.1...v1.15.0) (2026-11-26)

### ✨ New Features

* **dearrow:** implement DeArrow titles, thumbnails, icons, and title cleanup ([1fca208](https://github.com/BIRDY141/Birdy-Patches/commit/1fca208f182374899fc3f759c7f8c281f41cc709))

## [1.14.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.14.0...v1.14.1) (2026-11-26)

### 🐛 Bug Fixes

* **ui:** fix Keep/Remove button handler in UI Tweaks and refine AMOLED black UI ([89054d2](https://github.com/BIRDY141/Birdy-Patches/commit/89054d24b0be047efa600bfb087b34fc48314652))

## [1.14.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.6...v1.14.0) (2026-11-26)

### ✨ New Features

* **ui:** add UI Tweaks tab with topic filter and AMOLED black settings theme ([ed08502](https://github.com/BIRDY141/Birdy-Patches/commit/ed085024d4b7e86f07d71e9dcd6436dccba61dad))

## [1.13.6](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.5...v1.13.6) (2026-11-26)

### 🐛 Bug Fixes

* **sponsorblock:** mount seekbar markers outside YouTube Incremental DOM to stop flickering ([33b6818](https://github.com/BIRDY141/Birdy-Patches/commit/33b6818a8b127d8648f81d62cac19e89223abe96))

## [1.13.5](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.4...v1.13.5) (2026-11-26)

### 🐛 Bug Fixes

* **sponsorblock:** cache seekbar markers to eliminate flickering during playback ([c20022d](https://github.com/BIRDY141/Birdy-Patches/commit/c20022db6e80e78f2c07530e6afa2d68a19be9b4))

## [1.13.4](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.3...v1.13.4) (2026-11-26)

### 🐛 Bug Fixes

* **sponsorblock:** re-show skip prompt when seeking back into a skipped segment ([9dd8674](https://github.com/BIRDY141/Birdy-Patches/commit/9dd8674d464d9941fb1c291fcb5e1005b4305c99))

## [1.13.3](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.2...v1.13.3) (2026-11-26)

### 🐛 Bug Fixes

* **sponsorblock:** show skip prompt for entire segment and honor prompt_all ([0b761f8](https://github.com/BIRDY141/Birdy-Patches/commit/0b761f8980c3a67d94c5889cd4278f9b344c8531))

## [1.13.2](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.1...v1.13.2) (2026-11-26)

### 🐛 Bug Fixes

* let left settings item focus right Open BirdyTV Settings button ([28a966d](https://github.com/BIRDY141/Birdy-Patches/commit/28a966ddcfb55f2867df085e9936af1cae53b95d))

## [1.13.1](https://github.com/BIRDY141/Birdy-Patches/compare/v1.13.0...v1.13.1) (2026-11-26)

### 🐛 Bug Fixes

* use GPU translateY list scrolling for Android TV Cobalt ([3295601](https://github.com/BIRDY141/Birdy-Patches/commit/3295601b571871fc72d04d0ec4baccb56f338a2a))

## [1.13.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.12.0...v1.13.0) (2026-11-26)

### ✨ New Features

* restore 2-column tabbed YouTube TV UI and fix scrolling ([292b83c](https://github.com/BIRDY141/Birdy-Patches/commit/292b83c5b65a34581b67ce1ef8b7e1228b0ff31a))

## [1.12.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.11.0...v1.12.0) (2026-11-26)

### ✨ New Features

* exact 1:1 YouTube TV Settings screen UI for BirdyTV hub ([430b1d2](https://github.com/BIRDY141/Birdy-Patches/commit/430b1d20793a8fc5a76a9568dda1b216f384ed2d))

## [1.11.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.10.0...v1.11.0) (2026-11-26)

### ✨ New Features

* update patches ([49867d4](https://github.com/BIRDY141/Birdy-Patches/commit/49867d4c86b95846608f9c4a7196020c1942fc26))
* update patches ([9c6f737](https://github.com/BIRDY141/Birdy-Patches/commit/9c6f737249168e8a8b9b4fa71018c705f325b5ad))

## [1.10.0](https://github.com/BIRDY141/Birdy-Patches/compare/v1.9.0...v1.10.0) (2026-11-26)

### ✨ New Features

* YouTube TV 2-column settings screen UI for BirdyTV hub ([0f00cfa](https://github.com/BIRDY141/Birdy-Patches/commit/0f00cfa9dafdb76745f212adf45a16a2d0656785))

## [1.9.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.8.0...v1.9.0) (2026-11-25)

### ✨ New Features

* exact TizenTube right-drawer drill-down style for settings hub ([fa86aec](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/fa86aec49ff35df5e228ea12f12d4c727b4fd068))

## [1.8.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.7.3...v1.8.0) (2026-11-25)

### ✨ New Features

* YouTube TV styling, scroll fix, and UI optimizations for settings hub ([a1b1e30](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/a1b1e30d2403fd8f4e18149f020c4b8aa2a39e05))

### 🐛 Bug Fixes

* bump app.morphe.patches Gradle plugin to 2.1.1 ([2c6ee1c](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/2c6ee1cc36f825fb0033914242e13e30996c4240))

## [1.7.3](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.7.2...v1.7.3) (2026-11-25)

### 🐛 Bug Fixes

* avoid innerHTML in settings hub for TrustedHTML CSP ([39f8b12](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/39f8b128442e9a5ed4f8d0caa6514eb8d3e994c3))

## [1.7.2](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.7.1...v1.7.2) (2026-11-25)

### 🐛 Bug Fixes

* detect focused BirdyTV hub entry on D-pad OK ([da5cd2c](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/da5cd2c7789dd1a3d3d2e92b6920bc45dba707b9))

## [1.7.1](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.7.0...v1.7.1) (2026-11-25)

### 🐛 Bug Fixes

* open BirdyTV settings hub via native client setting hook ([bfdc1eb](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/bfdc1eb1161c3e9193783646b11dafafbc3f6174))

## [1.7.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.6.0...v1.7.0) (2026-11-25)

### ✨ New Features

* update patches ([bd0cd7b](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/bd0cd7bee20f92d5a7842c698cad35c3a9c689e1))

## [1.6.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.5.0...v1.6.0) (2026-11-25)

### ✨ New Features

* update patches ([319463a](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/319463ab1778327fcede338140752e533cf4c7e9))

## [1.5.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.4.0...v1.5.0) (2026-11-25)

### ✨ New Features

* update patches ([587aeb7](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/587aeb78e457bae181a46032fde26526f28b0139))

## [1.4.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.3.1...v1.4.0) (2026-11-25)

### ✨ New Features

* **settings:** add TizenTube Cobalt-style TV settings hub and 1-click deploy script ([2c79b45](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/2c79b459660019353ea62b37ba12ca16a5eff006))
* update patches ([87c7c19](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/87c7c190df20268536defd77da4561f26d4bd199))
* update patches ([7d1ace8](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/7d1ace86f8182a3d656875d28283dfd7df4295c1))
* update patches ([22b01a4](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/22b01a401e285f3fad122ff13a8c5df394590c11))

### 🐛 Bug Fixes

* **deploy:** auto-detect Android Studio Java JBR and fallback paths ([4b8647f](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/4b8647f65a308d969aa54a42994039e7632ebe4a))
* **deploy:** handle signature mismatch reinstall and launch correct package ([471121e](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/471121e6a3f54e7de515adcefb9a68aaa5186e8c))
* **deploy:** use bundled Java 21 and correct Morphe CLI arguments ([2d0cbb7](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/2d0cbb77ba521327b4269da7aeb9deb74b55520a))

## [1.3.1](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.3.0...v1.3.1) (2026-11-24)

### 🐛 Bug Fixes

* **sponsorblock:** align seekbar markers strictly with player track line and fix sync script ([8dcb8a5](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/8dcb8a5023cbf2faf10d5bd2705ae4aaee4e8259))

## [1.3.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.2.0...v1.3.0) (2026-11-24)

### ✨ New Features

* **sponsorblock:** consolidate to 1 setting with 3 options on page and fix seekbar marker height ([099b625](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/099b625d24ee51b280cabf7c9d1129ac47ad1f56))

## [1.2.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.1.2...v1.2.0) (2026-11-24)

### ✨ New Features

* **sponsorblock:** add 3-mode skipping, seekbar color highlights, and modern pill overlay ([69941e3](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/69941e38340034ed36f3798af6c33c347a0100be))

### 🐛 Bug Fixes

* **sponsorblock:** respect category defaults for seekbar color settings to maintain query cache parity ([03eba22](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/03eba22b8f442191122dec3ddd9ec8ceabd7a769))
* **test:** add fallback for createElementNS in createSkipIcon and mock SVG support in test harness ([8df1393](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/8df139380efd6e9077afe84fa0fabe17ed5ef0e3))
* **test:** guard seekbar DOM methods and mock querySelectorAll in test harness ([16960cf](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/16960cf2c56f2f393701ad28180cf0044828696f))

## [1.1.2](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.1.1...v1.1.2) (2026-11-24)

### 🐛 Bug Fixes

* **source:** remove upstream signing key to enable direct installation in Morphe Manager ([503973f](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/503973f1de6ab744462557d1575921f3329507a2))

## [1.1.1](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.1.0...v1.1.1) (2026-11-24)

### 🐛 Bug Fixes

* **ci:** grant packages read and supply GITHUB_TOKEN credentials for Morphe plugin resolution ([0278779](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/0278779e9d67eb3dfbd4ce7dd287578116f1d69c))

## [1.1.0](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.0.1...v1.1.0) (2026-11-24)

### ✨ New Features

* **signing:** add automated key generation workflow and refine sync script ([174cbdd](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/174cbdd78d77e4525f3fffdc413a19942ad9f0a7))

## [1.0.1](https://github.com/SEIFELDEEN15/Birdy-Patches/compare/v1.0.0...v1.0.1) (2026-11-24)

### 🐛 Bug Fixes

* **release:** remove backmerge plugin for single-branch main repository ([b54e127](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/b54e1272642fb700220a9265d1f5b5cff8c9ee6a))

## 1.0.0 (2026-11-24)

### ✨ New Features

* Birdy Patches for Android TV with red branding and 3-mode SponsorBlock ([f4d0008](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/f4d0008c3915b5c53a5e9c66fa813973682fb99e))
* initial release of Birdy Patches for Android TV with red branding and 3-mode SponsorBlock ([0425dc8](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/0425dc872f795bf2f8ac47d2907d4724d2d61caf))

### 🐛 Bug Fixes

* **ci:** grant executable permissions to gradlew wrapper ([8499b4a](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/8499b4abbcfee0f1f1bbd8d3f47863c57081e3be))
* **locales:** strip UTF-8 BOM from docs locales and guard test parsers ([fd19ca0](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/fd19ca0edea130057ac89f1c51dd2c4c68300aa6))
* **release:** prevent tag collision and enable clean v1.0.0 initial release ([f3ea320](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/f3ea32098401f4bf1dafe1d81b63fa959fe26ff1))
* **sync:** allow push even when working tree is already committed ([c73ccbb](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/c73ccbbd94a535c031222c1cdf5866a05941229a))
* **sync:** automatically rebase remote release commits before push ([151e3bf](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/151e3bffdc7e0da3b5053f908e83dc701d1277ed))
* **tests:** provide fallback fixtures and fetch tags for regression baselines ([08c305d](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/08c305d709ce170bd7f4db1709641cce6ce2ff5b))
* **tests:** resolve relative paths dynamically in verify_tests.ps1 ([87ae3ad](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/87ae3ad8e64358f0926bab4536a9c5cea472d5d4))

## 1.0.0 (2026-11-24)

### ✨ New Features

* Birdy Patches for Android TV with red branding and 3-mode SponsorBlock ([f4d0008](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/f4d0008c3915b5c53a5e9c66fa813973682fb99e))
* initial release of Birdy Patches for Android TV with red branding and 3-mode SponsorBlock ([0425dc8](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/0425dc872f795bf2f8ac47d2907d4724d2d61caf))

### 🐛 Bug Fixes

* **ci:** grant executable permissions to gradlew wrapper ([8499b4a](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/8499b4abbcfee0f1f1bbd8d3f47863c57081e3be))
* **locales:** strip UTF-8 BOM from docs locales and guard test parsers ([fd19ca0](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/fd19ca0edea130057ac89f1c51dd2c4c68300aa6))
* **sync:** allow push even when working tree is already committed ([c73ccbb](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/c73ccbbd94a535c031222c1cdf5866a05941229a))
* **tests:** provide fallback fixtures and fetch tags for regression baselines ([08c305d](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/08c305d709ce170bd7f4db1709641cce6ce2ff5b))
* **tests:** resolve relative paths dynamically in verify_tests.ps1 ([87ae3ad](https://github.com/SEIFELDEEN15/Birdy-Patches/commit/87ae3ad8e64358f0926bab4536a9c5cea472d5d4))

## [1.7.0](https://github.com/jair1c/farotv-patches/compare/v1.6.0...v1.7.0) (2026-11-21)

### ✨ New Features

* **diagnostics:** medir recursos, tareas largas y coste de parches ([9398549](https://github.com/jair1c/farotv-patches/commit/93985495268e081591deaed91626d16b8ae86c81))
* **i18n:** incorporar árabe y dirección RTL para pruebas ([9bed63f](https://github.com/jair1c/farotv-patches/commit/9bed63fdb3c99de7bb8e317f2708dd66c5d5e41f)), closes [#16](https://github.com/jair1c/farotv-patches/issues/16)

### 🔧 Improvements

* **icons:** evitar hojas e ilustraciones duplicadas al reinyectar ([b608a8c](https://github.com/jair1c/farotv-patches/commit/b608a8c3a7590c71e5e516328eca758e18cdddac))
* **player:** evitar reescrituras de estilos sin cambios ([610ddc6](https://github.com/jair1c/farotv-patches/commit/610ddc68ed480e4555f26fb2cf0ae2257bb794c0))
* reducir recorridos y desplazamientos del filtro Premium ([baeba04](https://github.com/jair1c/farotv-patches/commit/baeba04dacefd8693a1e5700da3c34025e99d05d))
* repartir el recorrido de estilos en tareas pequeñas ([9bf64d4](https://github.com/jair1c/farotv-patches/commit/9bf64d4fa4badc2babc555dd9d11cd6c76ff5826))
* reutilizar ajustes y segmentos de SponsorBlock sin solicitudes repetidas ([a04030c](https://github.com/jair1c/farotv-patches/commit/a04030c44ba08c42ae23a539b6b3e854838c6f30))
* **runtime:** agrupar consultas y limitar la caché de votos ([2102f82](https://github.com/jair1c/farotv-patches/commit/2102f826571063e999652dc266ad0b75e6a8166a))
* unificar los recorridos de anuncios Premium y Shorts ([79e73f1](https://github.com/jair1c/farotv-patches/commit/79e73f1829dddf7a8fb24576a370690a1be352b2))

### 🐛 Bug Fixes

* **diagnostics:** activar el registro con un retorno booleano ([9379d4b](https://github.com/jair1c/farotv-patches/commit/9379d4b9026308aa881b468661ced2b7c435dcd4))
* **tv:** devolver las teclas de volumen al control de Android ([aafcccf](https://github.com/jair1c/farotv-patches/commit/aafcccf4fb9647b594e1b8c5786c22fa02fa0293)), closes [#17](https://github.com/jair1c/farotv-patches/issues/17)

## [1.7.0-dev.11](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.10...v1.7.0-dev.11) (2026-11-17)

### 🔧 Improvements

* unificar los recorridos de anuncios Premium y Shorts ([79e73f1](https://github.com/jair1c/farotv-patches/commit/79e73f1829dddf7a8fb24576a370690a1be352b2))

## [1.7.0-dev.10](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.9...v1.7.0-dev.10) (2026-11-17)

### 🔧 Improvements

* reducir recorridos y desplazamientos del filtro Premium ([baeba04](https://github.com/jair1c/farotv-patches/commit/baeba04dacefd8693a1e5700da3c34025e99d05d))

## [1.7.0-dev.9](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.8...v1.7.0-dev.9) (2026-11-17)

### 🔧 Improvements

* repartir el recorrido de estilos en tareas pequeñas ([9bf64d4](https://github.com/jair1c/farotv-patches/commit/9bf64d4fa4badc2babc555dd9d11cd6c76ff5826))

## [1.7.0-dev.8](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.7...v1.7.0-dev.8) (2026-11-17)

### 🔧 Improvements

* reutilizar ajustes y segmentos de SponsorBlock sin solicitudes repetidas ([a04030c](https://github.com/jair1c/farotv-patches/commit/a04030c44ba08c42ae23a539b6b3e854838c6f30))

## [1.7.0-dev.7](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.6...v1.7.0-dev.7) (2026-11-17)

### 🔧 Improvements

* **icons:** evitar hojas e ilustraciones duplicadas al reinyectar ([b608a8c](https://github.com/jair1c/farotv-patches/commit/b608a8c3a7590c71e5e516328eca758e18cdddac))

## [1.7.0-dev.6](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.5...v1.7.0-dev.6) (2026-11-17)

### 🐛 Bug Fixes

* **diagnostics:** activar el registro con un retorno booleano ([9379d4b](https://github.com/jair1c/farotv-patches/commit/9379d4b9026308aa881b468661ced2b7c435dcd4))

## [1.7.0-dev.5](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.4...v1.7.0-dev.5) (2026-11-17)

### ✨ New Features

* **diagnostics:** medir recursos, tareas largas y coste de parches ([9398549](https://github.com/jair1c/farotv-patches/commit/93985495268e081591deaed91626d16b8ae86c81))

## [1.7.0-dev.4](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.3...v1.7.0-dev.4) (2026-11-17)

### 🔧 Improvements

* **runtime:** agrupar consultas y limitar la caché de votos ([2102f82](https://github.com/jair1c/farotv-patches/commit/2102f826571063e999652dc266ad0b75e6a8166a))

## [1.7.0-dev.3](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.2...v1.7.0-dev.3) (2026-11-17)

### 🔧 Improvements

* **player:** evitar reescrituras de estilos sin cambios ([610ddc6](https://github.com/jair1c/farotv-patches/commit/610ddc68ed480e4555f26fb2cf0ae2257bb794c0))

## [1.7.0-dev.2](https://github.com/jair1c/farotv-patches/compare/v1.7.0-dev.1...v1.7.0-dev.2) (2026-11-17)

### 🐛 Bug Fixes

* **tv:** devolver las teclas de volumen al control de Android ([aafcccf](https://github.com/jair1c/farotv-patches/commit/aafcccf4fb9647b594e1b8c5786c22fa02fa0293)), closes [#17](https://github.com/jair1c/farotv-patches/issues/17)

## [1.7.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.6.0...v1.7.0-dev.1) (2026-11-17)

### ✨ New Features

* **i18n:** incorporar árabe y dirección RTL para pruebas ([9bed63f](https://github.com/jair1c/farotv-patches/commit/9bed63fdb3c99de7bb8e317f2708dd66c5d5e41f)), closes [#16](https://github.com/jair1c/farotv-patches/issues/16)

## [1.6.0](https://github.com/jair1c/farotv-patches/compare/v1.5.1...v1.6.0) (2026-11-15)

### ✨ New Features

* traducir FaroTV al idioma de YouTube con catálogos español e inglés ([860ce74](https://github.com/jair1c/farotv-patches/commit/860ce74bdc9d3e079f334feec01f72f14aa84fff))

## [1.6.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.5.1...v1.6.0-dev.1) (2026-11-15)

### ✨ New Features

* traducir FaroTV al idioma de YouTube con catálogos español e inglés ([860ce74](https://github.com/jair1c/farotv-patches/commit/860ce74bdc9d3e079f334feec01f72f14aa84fff))

## [1.5.1](https://github.com/jair1c/farotv-patches/compare/v1.5.0...v1.5.1) (2026-11-15)

### 🚀 Updated App Support

* declarar estable la compatibilidad con YouTube TV 8.02.300 ([7c0070b](https://github.com/jair1c/farotv-patches/commit/7c0070b69495aa78b7b6d7e74d3f47bdda5dde65))

## [1.5.1-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.5.0...v1.5.1-dev.1) (2026-11-15)

### 🚀 Updated App Support

* declarar estable la compatibilidad con YouTube TV 8.02.300 ([7c0070b](https://github.com/jair1c/farotv-patches/commit/7c0070b69495aa78b7b6d7e74d3f47bdda5dde65))

## [1.5.0](https://github.com/jair1c/farotv-patches/compare/v1.4.2...v1.5.0) (2026-11-15)

### ✨ New Features

* preparar compatibilidad experimental con YouTube TV 8.02.300 ([868ad2d](https://github.com/jair1c/farotv-patches/commit/868ad2df6e06dba877c6a3d824433268bab0510a))

## [1.5.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.4.2...v1.5.0-dev.1) (2026-11-15)

### ✨ New Features

* preparar compatibilidad experimental con YouTube TV 8.02.300 ([868ad2d](https://github.com/jair1c/farotv-patches/commit/868ad2df6e06dba877c6a3d824433268bab0510a))

## [1.4.2](https://github.com/jair1c/farotv-patches/compare/v1.4.1...v1.4.2) (2026-11-15)

### 🔧 Improvements

* Skip YouTube responses that cannot contain what a feature removes ([78ec470](https://github.com/jair1c/farotv-patches/commit/78ec470022daccd5cf9280aa2bfb2f508d073a18))

## [1.4.2-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.4.1...v1.4.2-dev.1) (2026-11-10)

### 🔧 Improvements

* Skip YouTube responses that cannot contain what a feature removes ([78ec470](https://github.com/jair1c/farotv-patches/commit/78ec470022daccd5cf9280aa2bfb2f508d073a18))

## [1.4.1](https://github.com/jair1c/farotv-patches/compare/v1.4.0...v1.4.1) (2026-11-10)

### 🐛 Bug Fixes

* Also hide "Compras y membresías" when signed in ([0acad71](https://github.com/jair1c/farotv-patches/commit/0acad71ae229bef9c9da74cb9b3db03b5ad9ec45))

## [1.4.1-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.4.0...v1.4.1-dev.1) (2026-11-10)

### 🐛 Bug Fixes

* Also hide "Compras y membresías" when signed in ([0acad71](https://github.com/jair1c/farotv-patches/commit/0acad71ae229bef9c9da74cb9b3db03b5ad9ec45))

## [1.4.0](https://github.com/jair1c/farotv-patches/compare/v1.3.0...v1.4.0) (2026-11-10)

### ✨ New Features

* 20% bigger FaroTV logo on the sign-in (activate) screen ([aff926c](https://github.com/jair1c/farotv-patches/commit/aff926c1bf18e917710bc28d2a4acedbc0018240))

## [1.4.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.3.0...v1.4.0-dev.1) (2026-11-10)

### ✨ New Features

* 20% bigger FaroTV logo on the sign-in (activate) screen ([aff926c](https://github.com/jair1c/farotv-patches/commit/aff926c1bf18e917710bc28d2a4acedbc0018240))

## [1.3.0](https://github.com/jair1c/farotv-patches/compare/v1.2.0...v1.3.0) (2026-11-10)

### ✨ New Features

* FaroTV Parches author and version in "Acerca de", without Help and Feedback ([8e4935d](https://github.com/jair1c/farotv-patches/commit/8e4935d745f64c024d23be167aee7c92395684cd))
* Hide "Obtener YouTube Premium"; the About item shows the installed versions and active features ([d0363a9](https://github.com/jair1c/farotv-patches/commit/d0363a90c8ffbefb24a2740146454174c25b696e))
* Pictures for the FaroTV Parches settings, in YouTube TV's style ([6db8fcb](https://github.com/jair1c/farotv-patches/commit/6db8fcb828e7fc8c8ab6f53bca6fa097e06b327a))

## [1.3.0-dev.3](https://github.com/jair1c/farotv-patches/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-11-10)

### ✨ New Features

* Hide "Obtener YouTube Premium"; the About item shows the installed versions and active features ([d0363a9](https://github.com/jair1c/farotv-patches/commit/d0363a90c8ffbefb24a2740146454174c25b696e))

## [1.3.0-dev.2](https://github.com/jair1c/farotv-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-11-10)

### ✨ New Features

* FaroTV Parches author and version in "Acerca de", without Help and Feedback ([8e4935d](https://github.com/jair1c/farotv-patches/commit/8e4935d745f64c024d23be167aee7c92395684cd))

## [1.3.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.2.0...v1.3.0-dev.1) (2026-11-10)

### ✨ New Features

* Pictures for the FaroTV Parches settings, in YouTube TV's style ([6db8fcb](https://github.com/jair1c/farotv-patches/commit/6db8fcb828e7fc8c8ab6f53bca6fa097e06b327a))

## [1.2.0](https://github.com/jair1c/farotv-patches/compare/v1.1.1...v1.2.0) (2026-11-10)

### ✨ New Features

* FaroTV card instead of the YouTube Premium offer, and hide Premium promotions ([5469a25](https://github.com/jair1c/farotv-patches/commit/5469a25bd831fa286d3c1df3ce71c1e4fbf4c2fa))
* Name the settings section "FaroTV Parches" and hide "Compras y membresías" ([e7c10bd](https://github.com/jair1c/farotv-patches/commit/e7c10bd02d982239c4d48417b44ebe5ca2fde362))
* Return YouTube Dislike ([3cfe5c1](https://github.com/jair1c/farotv-patches/commit/3cfe5c157d871a91284471fbdcb33799a2652218))
* SponsorBlock ([dbe60e7](https://github.com/jair1c/farotv-patches/commit/dbe60e7d361988d807423c37226dcf66d4676938))

## [1.2.0-dev.3](https://github.com/jair1c/farotv-patches/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-11-10)

### ✨ New Features

* Return YouTube Dislike ([3cfe5c1](https://github.com/jair1c/farotv-patches/commit/3cfe5c157d871a91284471fbdcb33799a2652218))

## [1.2.0-dev.2](https://github.com/jair1c/farotv-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-11-10)

### ✨ New Features

* Name the settings section "FaroTV Parches" and hide "Compras y membresías" ([e7c10bd](https://github.com/jair1c/farotv-patches/commit/e7c10bd02d982239c4d48417b44ebe5ca2fde362))
* SponsorBlock ([dbe60e7](https://github.com/jair1c/farotv-patches/commit/dbe60e7d361988d807423c37226dcf66d4676938))

## [1.2.0-dev.2](https://github.com/jair1c/farotv-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-11-10)

### ✨ New Features

* Name the settings section "FaroTV Parches" and hide "Compras y membresías" ([e7c10bd](https://github.com/jair1c/farotv-patches/commit/e7c10bd02d982239c4d48417b44ebe5ca2fde362))

## [1.2.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.1.1...v1.2.0-dev.1) (2026-11-10)

### ✨ New Features

* FaroTV card instead of the YouTube Premium offer, and hide Premium promotions ([5469a25](https://github.com/jair1c/farotv-patches/commit/5469a25bd831fa286d3c1df3ce71c1e4fbf4c2fa))

## [1.1.1](https://github.com/jair1c/farotv-patches/compare/v1.1.0...v1.1.1) (2026-11-10)

### 🐛 Bug Fixes

* Apply the patches again on morphe-desktop ([8b1c139](https://github.com/jair1c/farotv-patches/commit/8b1c1397a7891126f61f0a327861807bae638712))
* Mark YouTube 7.32.300 as a stable target for Android TV ([fb22cb7](https://github.com/jair1c/farotv-patches/commit/fb22cb70565ea21ff7f2a2196fdc7f0cdca598a0))

## [1.1.1-dev.2](https://github.com/jair1c/farotv-patches/compare/v1.1.1-dev.1...v1.1.1-dev.2) (2026-11-10)

### 🐛 Bug Fixes

* Apply the patches again on morphe-desktop ([8b1c139](https://github.com/jair1c/farotv-patches/commit/8b1c1397a7891126f61f0a327861807bae638712))

## [1.1.1-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.1.0...v1.1.1-dev.1) (2026-11-10)

### 🐛 Bug Fixes

* Mark YouTube 7.32.300 as a stable target for Android TV ([fb22cb7](https://github.com/jair1c/farotv-patches/commit/fb22cb70565ea21ff7f2a2196fdc7f0cdca598a0))

## [1.1.0](https://github.com/jair1c/farotv-patches/compare/v1.0.0...v1.1.0) (2026-11-10)

### ✨ New Features

* Do not start the app in the background when the TV is switched on ([c455c00](https://github.com/jair1c/farotv-patches/commit/c455c0084e9eb09c7d2c6f72df44f935987be9d5))
* FaroTV logo on the sign-in screen ([15241af](https://github.com/jair1c/farotv-patches/commit/15241af7ca0cbf6dfe65d01e86b32067a5f63e3f))
* FaroTV splash, accent colour and in-app MicroG-RE installer ([f10feda](https://github.com/jair1c/farotv-patches/commit/f10feda74ba210de3c6e4a5ec5f89d388626e63b))

### 🐛 Bug Fixes

* Keep MicroG-RE alive while the app is open ([b0810eb](https://github.com/jair1c/farotv-patches/commit/b0810ebd3c1fafb86258daa0c1eca5e08bc55b45))

## [1.1.0-dev.4](https://github.com/jair1c/farotv-patches/compare/v1.1.0-dev.3...v1.1.0-dev.4) (2026-11-10)

### ✨ New Features

* Do not start the app in the background when the TV is switched on ([c455c00](https://github.com/jair1c/farotv-patches/commit/c455c0084e9eb09c7d2c6f72df44f935987be9d5))

## [1.1.0-dev.3](https://github.com/jair1c/farotv-patches/compare/v1.1.0-dev.2...v1.1.0-dev.3) (2026-11-10)

### ✨ New Features

* FaroTV logo on the sign-in screen ([15241af](https://github.com/jair1c/farotv-patches/commit/15241af7ca0cbf6dfe65d01e86b32067a5f63e3f))

## [1.1.0-dev.2](https://github.com/jair1c/farotv-patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-11-10)

### 🐛 Bug Fixes

* Keep MicroG-RE alive while the app is open ([b0810eb](https://github.com/jair1c/farotv-patches/commit/b0810ebd3c1fafb86258daa0c1eca5e08bc55b45))

## [1.1.0-dev.1](https://github.com/jair1c/farotv-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-11-10)

### ✨ New Features

* FaroTV splash, accent colour and in-app MicroG-RE installer ([f10feda](https://github.com/jair1c/farotv-patches/commit/f10feda74ba210de3c6e4a5ec5f89d388626e63b))

## 1.0.0 (2026-11-10)

### ✨ New Features

* FaroTV patches for YouTube on Android TV ([93fdf12](https://github.com/jair1c/farotv-patches/commit/93fdf122e863317fda3bada14a6aea12adc90fe0))

## 1.0.0-dev.1 (2026-11-09)

### ✨ New Features

* FaroTV patches for YouTube on Android TV ([93fdf12](https://github.com/jair1c/farotv-patches/commit/93fdf122e863317fda3bada14a6aea12adc90fe0))
