## [1.5.1](https://github.com/Seregaosm66pon/morphe-patches-adblockify/compare/v1.5.0...v1.5.1) (2026-12-09)

### 🐛 Bug Fixes

* avoid crashing when both ad slot patches are selected ([c3c45d5](https://github.com/Seregaosm66pon/morphe-patches-adblockify/commit/c3c45d5f4b64781f6d51a5991b2fc91f21609d8b))

## [1.5.0](https://github.com/Seregaosm66pon/morphe-patches-adblockify/compare/v1.4.0...v1.5.0) (2026-12-09)

### 🐛 Bug Fixes

* remove redundant SecurityException in Adblockify multi-catch ([923c9e7](https://github.com/Seregaosm66pon/morphe-patches-adblockify/commit/923c9e7428f0d826ceb3ee3dfb36c49c36aef45b))
* tune Gradle memory and CI Robolectric mirror, harden Adblockify tests ([9fabfdf](https://github.com/Seregaosm66pon/morphe-patches-adblockify/commit/9fabfdf5966b7260772a36fba52b8b28ce27b9da))

### ✨ New Features

* give the extensions that are on their own settings page ([a4741a4](https://github.com/Seregaosm66pon/morphe-patches-adblockify/commit/a4741a4f71a01f35c1b99d6a29db5ed12269d05e))
* port adblockify for Android and integrate ad-slot request blocking ([93a2343](https://github.com/Seregaosm66pon/morphe-patches-adblockify/commit/93a234313662f3e2ca9f24b20b475a890629c9a4))

## [1.4.0](https://github.com/spicetify/morphe-patches/compare/v1.3.0...v1.4.0) (2026-12-07)

### 🐛 Bug Fixes

* have a screen reader say the queue time and saved rows' details ([09c1a51](https://github.com/spicetify/morphe-patches/commit/09c1a5163e0f03294e9c86085240d30d1662935d))
* match ports whose manifest main is a raw GitHub URL ([5868d45](https://github.com/spicetify/morphe-patches/commit/5868d451e1404f32579c83c91cc269071085d737))

### ✨ New Features

* add an authenticated Web API GET for extensions ([ccb8d85](https://github.com/spicetify/morphe-patches/commit/ccb8d857fe29a62019d94cbc955b7f9de0713efc))
* add five auto-skip extensions on one skip engine ([c9264e8](https://github.com/spicetify/morphe-patches/commit/c9264e886ad32dce74fd74b46e3d57548a198a2b))
* add four read-only library tools ([0085d6c](https://github.com/spicetify/morphe-patches/commit/0085d6c0ae5214a46ee237de746963909e9ea85e))
* add resume and context update player commands ([3f5ecf8](https://github.com/spicetify/morphe-patches/commit/3f5ecf86c08f255941fc5153fda8a4100f49e2fa))
* add seek, play next and queue reads to the player bridge ([7ec88ca](https://github.com/spicetify/morphe-patches/commit/7ec88ca3656490afd0574447d41b75f063965bfc))
* add SkipStats, Session Stats, Star Ratings and Writeify ([4ef023b](https://github.com/spicetify/morphe-patches/commit/4ef023b466cac8cb9cdbf1bf4f1e71def7c52511))
* let a port declare its menu actions and settings rows ([62337d8](https://github.com/spicetify/morphe-patches/commit/62337d8ca3ab0161318d16ee6c2ab9e99edb1785))
* list a ported extension once in the Marketplace ([d579be9](https://github.com/spicetify/morphe-patches/commit/d579be9068cbf14b0adbcf5f0780d24e74c46fb7))
* port Autoplay ([a10af10](https://github.com/spicetify/morphe-patches/commit/a10af10d0c5b19383f6fc47d260a14bec43c0997))
* port Bookmark, Play Next and Queue Time ([c5cce04](https://github.com/spicetify/morphe-patches/commit/c5cce04da7b4281a53f0f801d6981f8912600d58))
* port Context Switcher ([cc90473](https://github.com/spicetify/morphe-patches/commit/cc904731a42369a89f1b05eeadceaa3f1b45468b))
* port five link and copy extensions as menu actions ([5ff357c](https://github.com/spicetify/morphe-patches/commit/5ff357c8020d080f52a1f8174f7dd6942131fc4f))
* port four information extensions as menu actions ([21e0899](https://github.com/spicetify/morphe-patches/commit/21e089915bf895c2fffb0cc55cdb074b4b4c3eb9))
* port Loopy Loop and Skip song part ([bb10ebf](https://github.com/spicetify/morphe-patches/commit/bb10ebf7e0a5740fc446f837be673d63c26384a5))
* port LuckyLP ([59d0307](https://github.com/spicetify/morphe-patches/commit/59d0307b835ef78301d3eae4ae64efa2c66ca12c))
* port Play without Context ([16cb45c](https://github.com/spicetify/morphe-patches/commit/16cb45c04d8371ca0fbafd6d846b921252fd1341))
* port Weighted Playlists ([cd29019](https://github.com/spicetify/morphe-patches/commit/cd290193099d96afbc084861f50adb3cf975492b))
* read playlist ownership, add dates and catalog entries ([551d25d](https://github.com/spicetify/morphe-patches/commit/551d25d6f48ab8660548c5ed334ca04f845ca634))
* read the artist, album and list names from the player state ([ca3fa07](https://github.com/spicetify/morphe-patches/commit/ca3fa0773e1dc84915099f7fc25b398ce322011b))
* read the playing item's title, length and position ([b6fea02](https://github.com/spicetify/morphe-patches/commit/b6fea02401c63b1d12fcb57800998ddfcf7953f9))
* read the track's album, explicit and liked state, and album credits ([86468cb](https://github.com/spicetify/morphe-patches/commit/86468cb5cccd60015406ab728bb22c153ac447a1))

## [1.3.0](https://github.com/spicetify/morphe-patches/compare/v1.2.0...v1.3.0) (2026-11-26)

### 🐛 Bug Fixes

* check Spotify classes by what they do, not by their dex bytes ([6741682](https://github.com/spicetify/morphe-patches/commit/6741682b28f5c120e7e995537b49705a5d8789ec))

### ✨ New Features

* recommend the Spotify customization patches ([#35](https://github.com/spicetify/morphe-patches/issues/35)) ([bd7bca4](https://github.com/spicetify/morphe-patches/commit/bd7bca4992b4ae08db78e2494cff0a1b516f84b5))
* target Spotify 9.2.4.2644 ([f8a0016](https://github.com/spicetify/morphe-patches/commit/f8a00168e1304218c00a8ec6cd5f74fb925a8ae3))

## [1.2.0](https://github.com/spicetify/morphe-patches/compare/v1.1.0...v1.2.0) (2026-10-08)

### ✨ New Features

* add a Random pill to Home's filter row ([8de9300](https://github.com/spicetify/morphe-patches/commit/8de9300795776309ef9c295e9a60409d77c376fd))
* add Hide podcasts ([51a6bba](https://github.com/spicetify/morphe-patches/commit/51a6bba200e7a5db94a67ed83d3f9f7fa453c4c2))
* add Play a random song ([a612526](https://github.com/spicetify/morphe-patches/commit/a612526e5229da8f84c4197dce56ad6ac2e09a6e))
* add Show only my pins to Home shortcuts ([c8c1131](https://github.com/spicetify/morphe-patches/commit/c8c11317b7bc32e84581d9b135c17cd80c4f8c04))
* add Shuffle+ ([2557b3e](https://github.com/spicetify/morphe-patches/commit/2557b3e1c25a5dcf809cb2afcf02191f72abd63a))
* add Shuffle+ to the playlist menu ([9cd3e74](https://github.com/spicetify/morphe-patches/commit/9cd3e744aa4cfdcf9464c285f102bb76c4bf5270))
* add Trash Bin ([d6a2842](https://github.com/spicetify/morphe-patches/commit/d6a284234a96667d6d95059df8df0a21693bc0b7))
* connect extensions to Spotify's player core ([915e585](https://github.com/spicetify/morphe-patches/commit/915e5853d7e6a6301ed46cb905c8c1f2cfea44e0))
* keep Home pins in the order they were picked ([c0174a9](https://github.com/spicetify/morphe-patches/commit/c0174a9ff97d6db6af480bc91ea81e5599847830))
* list every saved playlist in the Home shortcuts picker ([9be6ddf](https://github.com/spicetify/morphe-patches/commit/9be6ddf3b6ed31deeb3e157ec1cdb1b9426908e2))
* long-press Now Playing's shuffle button for Shuffle+ ([3dc2a81](https://github.com/spicetify/morphe-patches/commit/3dc2a81969cf7e22d64bc2bb31197d54b303cca2))
* show pinned playlists on Home even when Spotify leaves them out ([465e5ed](https://github.com/spicetify/morphe-patches/commit/465e5ede38f2bfa4e4978ffd7d7ca9f3d1e2ec6b))
* turn Marketplace extensions on in Spotify ([09d2ee6](https://github.com/spicetify/morphe-patches/commit/09d2ee61f41d386496b345bb0f044c42f9573f92))

## [1.1.0](https://github.com/spicetify/morphe-patches/compare/v1.0.1...v1.1.0) (2026-10-03)

Spicetify Android patches 1.1.0 targets **Spotify 9.1.80.2221, ARM64**. Other Spotify versions are not supported. Themes require Android 11 or later.

Changes in this release:

- Apply themes through Spicetify color roles, with presets, custom colors, and migration of previously saved themes.
- Paste colors from a Spicetify `color.ini` or CSS theme.
- Browse community themes in the Spicetify Marketplace, with search, previews, and a cached list.
- Apply theme background images, including Galaxy V2, with optional blur.
- Open Spicetify settings without adding a manifest Activity, and hide server files on mount installations that cannot support their separate process.

The Spotify 9.1.88 port and analytics and attestation experiments are archived and are not included in this release.

Download [patches-1.1.0.mpp](https://github.com/spicetify/morphe-patches/releases/download/v1.1.0/patches-1.1.0.mpp), or update the Spicetify source in Morphe Manager.

## [1.0.1](https://github.com/spicetify/morphe-patches/compare/v1.0.0...v1.0.1) (2026-10-01)

### 🐛 Bug Fixes

* serve server tracks from their own process so Spotify never wedges ([0ec5e69](https://github.com/spicetify/morphe-patches/commit/0ec5e693e6f1015875809c1673467589c2db2eb2))

## 1.0.0 (2026-09-30)

### 🐛 Bug Fixes

* add the player-ad capability to the development app ([3d6d0b3](https://github.com/spicetify/morphe-patches/commit/3d6d0b32cd0f6bed8071115c628faea34725cd24))
* clarify disabling server files after cancellation tests ([c98c63f](https://github.com/spicetify/morphe-patches/commit/c98c63f327b0091aa18cdd1accbcde4af901b193))
* clean server-generated Spotify sharing links ([c01bddb](https://github.com/spicetify/morphe-patches/commit/c01bddb1c07c670c94922961ee955c7ecc0d064f))
* describe Jellyfin in the server-files patch picker ([7aa0707](https://github.com/spicetify/morphe-patches/commit/7aa070740d52dcd47796f3eb5288ccb4ddb7a6ce))
* discard server listings cancelled during network reads ([9e844a5](https://github.com/spicetify/morphe-patches/commit/9e844a54ae4aa4f36d526dbd79f2c671ecbb6073))
* extend Jellyfin Quick Connect approval window ([d706634](https://github.com/spicetify/morphe-patches/commit/d70663474dbf4418eddb72f767a9c09b7d097664))
* fail patching when submitted theme colors are invalid ([56c4cc0](https://github.com/spicetify/morphe-patches/commit/56c4cc00cedce0d09405cd0b5bf28fe90b885880))
* include native settings generation in source packaging ([740d7a9](https://github.com/spicetify/morphe-patches/commit/740d7a9a3019c6d892e1fee6b9cc876877cd6836))
* order untagged discs first and drop singles filed under albums ([b00a7cc](https://github.com/spicetify/morphe-patches/commit/b00a7cc0e287efc6317fd9bb9c6568d31c6f45c0))
* polish server settings after device verification ([2429a12](https://github.com/spicetify/morphe-patches/commit/2429a12d9977a000d63f6c84f338f114bfb922b5))
* preserve server browser padding with system insets ([336fc5c](https://github.com/spicetify/morphe-patches/commit/336fc5c4acc1dd35a8387026b254491121c5c556))
* tighten theme palette hooks and keep unsaved color groups stock ([5171b09](https://github.com/spicetify/morphe-patches/commit/5171b0991ed677b7e40c10746c9cf096678b8cef))

### ✨ New Features

* add a reversible Premium navigation tab setting ([b2d2a7a](https://github.com/spicetify/morphe-patches/commit/b2d2a7a3b2b2ea61faa493a8c5a2afa357d07238))
* add in-app Spotify patch settings ([7822e51](https://github.com/spicetify/morphe-patches/commit/7822e51a809ee9de226fca12e65433461f122c96))
* add Jellyfin authentication and streaming protocol ([c470e97](https://github.com/spicetify/morphe-patches/commit/c470e979e3ffe744f578effacc475013d4527aa6))
* add Jellyfin library setup to server files settings ([ce687a3](https://github.com/spicetify/morphe-patches/commit/ce687a31f6245e2ab9933fa62b23b67d3df07965))
* add optional Home and Browse brand-ad filtering ([46cf033](https://github.com/spicetify/morphe-patches/commit/46cf0338c5699d0524ca2843e1ef2cf904ce0ff1))
* add optional Home pins and WebDAV server files ([37b4f5e](https://github.com/spicetify/morphe-patches/commit/37b4f5e7da99168f06b24ef11371f257e58815cd))
* add Spotify sharing cleanup and theme colors ([7213920](https://github.com/spicetify/morphe-patches/commit/7213920d3b4986364e006da08f4944f8a4aa48d7))
* browse server music by albums and artists ([f1f2ca5](https://github.com/spicetify/morphe-patches/commit/f1f2ca501dd28e04354c1c827ffcda26af7ed6e2))
* change theme colors from Spicetify settings ([a37f1a1](https://github.com/spicetify/morphe-patches/commit/a37f1a1e60c239c298ba0bcb7c7250b6e045de6c))
* choose theme colors only in the app and recolor Encore palettes ([4909197](https://github.com/spicetify/morphe-patches/commit/4909197025bb45ede4bf4cec50cda18234bab9e2))
* connect Jellyfin sessions to server indexing and streaming ([7a96b1b](https://github.com/spicetify/morphe-patches/commit/7a96b1b8d62f12fb8e76911b92feb4c6cb973fde))
* follow the in-app theme in Spicetify settings ([520e457](https://github.com/spicetify/morphe-patches/commit/520e45775cce94b60402ac39f677360efde94eb1))
* group Spicetify settings into Spotify-styled pages ([8439bab](https://github.com/spicetify/morphe-patches/commit/8439bab8529df09670d0062a2b5d1a07a11e45ce))
* hide embedded ad pages in Now Playing ([cc3d971](https://github.com/spicetify/morphe-patches/commit/cc3d971397f16324a43d525ef282631759c24a84))
* hide Now Playing image ad cards ([b89e227](https://github.com/spicetify/morphe-patches/commit/b89e227fdae31055134fed3022314c7104625d55))
* keep album artwork tags in the server catalog ([cec06e2](https://github.com/spicetify/morphe-patches/commit/cec06e2cc7adf7d93c0d24fa442b86e7171b3b3a))
* lay out server albums and artists like Spotify's pages ([add517e](https://github.com/spicetify/morphe-patches/commit/add517eb74da8bf2cc31677090048e07191e6837))
* pick a theme such as OLED, with custom colors including the header surface ([1b9b34b](https://github.com/spicetify/morphe-patches/commit/1b9b34b827d155350c4b7116d460e4f3c3dc2090))
* read album release years from Jellyfin ([13b66d8](https://github.com/spicetify/morphe-patches/commit/13b66d87518aa11a2f99dd9a0f86d723dc66ce16))
* restart Spotify from settings when a change needs it ([0687d32](https://github.com/spicetify/morphe-patches/commit/0687d3212bc0fb55837cfe7898cda1667568f839))
* retain server album and artist catalog metadata ([52a76e0](https://github.com/spicetify/morphe-patches/commit/52a76e03da4712135666622fe4347cfdb110b31c))
* serve sized server artwork for albums and artists ([13c9715](https://github.com/spicetify/morphe-patches/commit/13c9715a32bab59f29d01dd204c05ab42acb57b4))
* show server album artwork for local tracks in the player ([4c025d0](https://github.com/spicetify/morphe-patches/commit/4c025d0354a73c99064715deac8ed87fd8c83383))
* show server albums and artists in Your Library ([483d066](https://github.com/spicetify/morphe-patches/commit/483d0669156b9514ae132dd242ad517fbf29ec9a))
* show settings dialogs as Spotify-style bottom sheets ([4215d22](https://github.com/spicetify/morphe-patches/commit/4215d223eb5bbe6b5c59ab5dd9357a2639de6c0b))
* show the release year and the playing song on server albums ([37d04f1](https://github.com/spicetify/morphe-patches/commit/37d04f18e4a60fef9e4057da7d6dde72d77defb1))
* simplify Jellyfin sign-in and link Quick Connect approval ([9ff0dc1](https://github.com/spicetify/morphe-patches/commit/9ff0dc1034e549e3e92f098323e6379004bb94ed))

### 🔧 Improvements

* avoid repeated server file scan and status work ([47a04d5](https://github.com/spicetify/morphe-patches/commit/47a04d51277410ff14c4aa881512c0384a9dd5d4))

## [1.0.0-dev.4](https://github.com/spicetify/morphe-patches/compare/v1.0.0-dev.3...v1.0.0-dev.4) (2026-09-18)

### 🐛 Bug Fixes

* clarify disabling server files after cancellation tests ([c98c63f](https://github.com/spicetify/morphe-patches/commit/c98c63f327b0091aa18cdd1accbcde4af901b193))
* discard server listings cancelled during network reads ([9e844a5](https://github.com/spicetify/morphe-patches/commit/9e844a54ae4aa4f36d526dbd79f2c671ecbb6073))
* polish server settings after device verification ([2429a12](https://github.com/spicetify/morphe-patches/commit/2429a12d9977a000d63f6c84f338f114bfb922b5))

### ✨ New Features

* add optional Home pins and WebDAV server files ([37b4f5e](https://github.com/spicetify/morphe-patches/commit/37b4f5e7da99168f06b24ef11371f257e58815cd))

### 🔧 Improvements

* avoid repeated server file scan and status work ([47a04d5](https://github.com/spicetify/morphe-patches/commit/47a04d51277410ff14c4aa881512c0384a9dd5d4))

## [1.0.0-dev.3](https://github.com/spicetify/morphe-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-09-18)

### 🐛 Bug Fixes

* include native settings generation in source packaging ([740d7a9](https://github.com/spicetify/morphe-patches/commit/740d7a9a3019c6d892e1fee6b9cc876877cd6836))

### ✨ New Features

* add in-app Spotify patch settings ([7822e51](https://github.com/spicetify/morphe-patches/commit/7822e51a809ee9de226fca12e65433461f122c96))

## [1.0.0-dev.2](https://github.com/spicetify/morphe-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-09-18)

### 🐛 Bug Fixes

* clean server-generated Spotify sharing links ([c01bddb](https://github.com/spicetify/morphe-patches/commit/c01bddb1c07c670c94922961ee955c7ecc0d064f))

## 1.0.0-dev.1 (2026-09-17)

### 🐛 Bug Fixes

* fail patching when submitted theme colors are invalid ([56c4cc0](https://github.com/spicetify/morphe-patches/commit/56c4cc00cedce0d09405cd0b5bf28fe90b885880))

### ✨ New Features

* add Spotify sharing cleanup and theme colors ([7213920](https://github.com/spicetify/morphe-patches/commit/7213920d3b4986364e006da08f4944f8a4aa48d7))
