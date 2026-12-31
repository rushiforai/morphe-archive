## [1.2.20](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.19...v1.2.20) (2026-12-22)

### 🐛 Bug Fixes

* apply ytm-connect fixed zip changes ([677141e](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/677141e5845a14b65d279aff402361c49d335e16))

## [1.2.14](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.13...v1.2.14) (2026-12-21)

### 🐛 Bug Fixes

* **connect:** reduce max reconnect attempts from 10 to 3 ([fc4043f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/fc4043fd18ff5fa88c764fce8c067476f79a487d))

## [1.2.13](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.12...v1.2.13) (2026-12-21)

### 🐛 Bug Fixes

* **connect:** limit reconnect attempts to 10, discovery candidate fallback to scheduleReconnect, stop stuck reconnect loop on old IP ([5160828](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/51608284c15d9b005cbc0a5b9f1813361e9d42db))

## [1.2.12](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.11...v1.2.12) (2026-12-21)

### 🐛 Bug Fixes

* **connect:** fix reconnect loop - scheduleReconnect() now updates delay instead of returning early when reconnecting; attemptReconnect() no longer double-schedules itself ([b4eb707](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/b4eb707c1dde5a41915ed2c6a7cfcea253504ae8))

## [1.2.11](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.10...v1.2.11) (2026-12-21)

### 🐛 Bug Fixes

* **build:** add missing addInstructions import to ConnectPatch.kt ([e63cc52](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/e63cc52a451fb869f33bfe7209e45881cdf04e3e))
* **build:** delete EzFingerprints.kt (duplicate MusicActivityOnCreateFingerprint with Fingerprints.kt) ([7823e78](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/7823e7834931691694988bda0bfa4226607d7554))
* **build:** remove getActiveSessions() RemoteSessionInfo block; keep only addOnActiveSessionsChangedListener() ([7644d5b](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/7644d5b0c44cdae249dbf0eb08170027e9aea953))
* **build:** remove unused EzFingerprints.kt (no longer needed without ez hook) ([b271879](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/b27187985c37f56d222caa800e3812f50a5e951b))
* **sync:** remove all ez hooks (crash on device); use MediaSessionManager.getActiveSessions() only — pure public API, no YT Music internals ([47b38ec](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/47b38ecdf528310403a52dcc330ff3f450d648e4))

## [1.2.10](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.9...v1.2.10) (2026-12-20)

### 🐛 Bug Fixes

* **sync:** hook ez.a() instead of ez.<init>() - this is fully initialized in non-constructor, can pass as Object; fixes VerifyError on device ([490c021](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/490c0213f1711f2a172ce87dc780c1d829ca80bf))

## [1.2.9](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.8...v1.2.9) (2026-12-20)

### 🐛 Bug Fixes

* **sync:** REA-based ez hook — use runtime class getClass() and find MediaSessionCompat.Token field by type; smali uses Object type to survive R8 obfuscation ([0638092](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/06380929ac048d8dc5b04def86e218143f0846d8))

## [1.2.8](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.7...v1.2.8) (2026-12-20)

### 🐛 Bug Fixes

* **build:** remove duplicate field declarations from ConnectActivity.java ([6196d61](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/6196d611efdc98ee2190017bfcd64f1a4c8d51b0))
* **sync:** patch ez.<init> without definingClass so fingerprint matches across obfuscation; ConnectActivity reads ez.b field via reflection ([b63337d](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/b63337d6230a581fab2321755b44cb31fcbf9d42))

## [1.2.7](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.6...v1.2.7) (2026-12-20)

### 🐛 Bug Fixes

* **sync:** patch ez.<init> to register instance with ConnectActivity; read ez.b field (MediaSession.Token) via reflection for true Spotify Connect-style sync ([afb1a14](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/afb1a147cf8f53551c1616609d838d18fb364157))

## [1.2.6](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.5...v1.2.6) (2026-12-20)

### 🐛 Bug Fixes

* **build:** getActiveSessions() returns RemoteSessionInfo on API 28+, not MediaController ([482d616](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/482d616d0d8c5cd4f43c3b000b92fcc9bf92bbf5))
* **build:** remove getActiveSessions() block, keep only addOnActiveSessionsChangedListener() with List<MediaController> ([a3f0088](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/a3f0088e7e0ac30e7dce34a92261239fee9a243e))
* **sync:** remove failing ezTokenPatch (fingerprint mismatch on v9.35.54); revert ConnectActivity to MediaSessionManager.getActiveSessions() + addOnActiveSessionsChangedListener() ([c81080f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/c81080f55137f1d1b77792c0d63f6fe20049212b))

## [1.2.5](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.4...v1.2.5) (2026-12-20)

### 🐛 Bug Fixes

* **build:** add Method import; escape $ in MediaSession$Token Kotlin string ([d14628b](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/d14628b689c707e830a668d6e89b603998a3874c))
* **sync:** patch ez to expose MediaSession.Token via static field; ConnectActivity reads token via reflection for true Spotify Connect-style sync ([46e7a58](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/46e7a588be1aaceb9544bbfa55567f6a5b21a2d5))

## [1.2.4](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.3...v1.2.4) (2026-12-20)

### 🐛 Bug Fixes

* **sync:** add retry mechanism for playFromMediaId when MediaController isn't ready yet ([e967179](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/e967179c459ff3cc2e1858f0f8e062ab51b5ca77))

## [1.2.3](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.2...v1.2.3) (2026-12-20)

### 🐛 Bug Fixes

* **build:** add MediaMetadata import ([0513483](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/0513483cb1b98dc0decebdbe25fd52de97ed36b6))
* **build:** fix MediaSessionManager.OnActiveSessionsChangedListener signature ([243537d](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/243537d556027d0d450ac5bea9427a91eb88e3f1))
* **build:** remove getActiveSessions, use only addOnActiveSessionsChangedListener ([6e9f1b3](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/6e9f1b3838cf1cfc24056788614c15d99eb1bc8e))
* **build:** remove MediaMetadata import and onMetadataChanged; remove duplicate imports ([3f6e6bd](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/3f6e6bd6dfcf8bdf921a77b8258d6f922d601581))
* **build:** use controller.getPackageName() instead of token.getPackageName() ([430f6fb](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/430f6fb035a9da59a0c4ac9e55720a114b432848))
* **build:** use direct API calls instead of reflection for MediaSessionManager ([3116395](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/3116395d599fbaa3f14f51d32af39386d75af82c))
* **sync:** use MediaSessionManager.addOnActiveSessionsChangedListener() to detect YT Music session when it becomes active ([ac2840f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/ac2840fdaa79177ae0c50d87ee2a4349a7da1961))

## [1.2.2](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.1...v1.2.2) (2026-12-20)

### 🐛 Bug Fixes

* **build:** remove leftover syncedToPhone reference ([bce6ab4](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/bce6ab41d1ce2da2c848c4176186d8dc2150be16))
* **build:** remove leftover syncedToPhone refs; fix perms val declaration ([f7936cc](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/f7936ccc18cba23ab60401f1f6f58bcdba7cc8fe))
* **sync:** use lastSyncedVideoId instead of one-time flag; retry MediaController connection on each song change; add MEDIA_CONTENT_CONTROL permission ([5522634](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/5522634ce225a24aaa9a074dd50341917ebbce5e))

## [1.2.1-dev.1](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.2.0...v1.2.1-dev.1) (2026-12-20)

### 🐛 Bug Fixes

* **crash:** robust ConnectFloatingButtonService with better error handling ([a0f9eeb](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/a0f9eebe77c73ea8f9582785dca0ae554277405d))

## [1.2.0](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.1.0...v1.2.0) (2026-12-20)

### ✨ New Features

* **sync:** add MediaSessionBridge for true Spotify Connect-style sync ([37ffa80](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/37ffa8019d2e807116b36f909044b4643fce4c68))
* **sync:** use MediaSessionManager.getActiveSessions() instead of ez hook ([2ea0d5f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/2ea0d5f262f0cec0b73f604071f52abb90b26ddb))

### 🐛 Bug Fixes

* **build:** add TAG constant to ConnectActivity ([dfe4333](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/dfe4333688bd7b4d3282dccf5ee75caec4c35ff1))
* **build:** use reflection for MediaSessionManager.getActiveSessions() ([58375d9](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/58375d915e0effb38ed13e79b4f6ca146a239c6b))
* **crash:** catch ActivityNotFoundException when opening YouTube Music URL from overlay ([276ca09](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/276ca098d43395cd066ee74661f4c6d397337826))
* **crash:** catch overlay permission denial in ConnectFloatingButtonService instead of crashing YT Music ([4df18fb](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/4df18fb2d8f8bea291886ceb73a1924796d03581))
* **crash:** Create Button programmatically instead of inflating TextView layout in ConnectFloatingButtonService ([21d6977](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/21d6977fd95fb7e3816904ee1a7d5c6f76dd1780))
* **reconnect:** skip reconnect for discovery-triggered attempts and filter non-local-subnet IPs ([fc18c40](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/fc18c40ea1cc4790f326402dff6d788715f46928))
* **sync:** auto-load desktop's current video on phone when connecting ([79d57d5](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/79d57d549556015be967055c8d74f1b1146c0c4f))
* **sync:** remove setPackage from YouTube Music URL intent so Android resolver can find YT Music app ([b60194d](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/b60194ddffe79751b91d03d4fbd503e97f19f3fc))

## [1.1.0](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.18...v1.1.0) (2026-12-19)

### ✨ New Features

* **sync:** add MediaSessionBridge for true Spotify Connect-style sync ([6857219](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/68572198cfebe0631806b7c87b941a02fbc39735))

### 🐛 Bug Fixes

* **build:** add androidx.media:media dependency for MediaSessionBridge ([9743a23](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/9743a2399a2c795c404e890dd84a8d7e021ce807))
* **build:** add repositories block for extension module ([f45b34d](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/f45b34df22d7f76c2eadfa45dd6f3f35065e8d39))
* **build:** bump compileSdk to 34 for androidx.media:media:1.7.0 ([fb2dd3c](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/fb2dd3c45cf916fa828809549943999a9847f836))
* **build:** MediaMetadata import + remove PlaybackState.getMaxVolume() ([69e16a5](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/69e16a5b35b08495c40bbecc5cb5f2164ec6c98f))
* **build:** MediaMetadata is top-level class, not nested in MediaSession ([578222f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/578222fc0ffff134bc3722627d542ea130c7a51b))
* **build:** remove androidx.media dependency, use framework MediaController API ([df05730](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/df05730d4c0a36b511d202520dfaa9d46f803b66))
* **build:** remove MediaMetadata (not available in framework API) ([53c7aa3](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/53c7aa3aa974622b00278fe7c586f7ae7fd1aaaf))
* **build:** use androidx.media.session imports for MediaSessionCompat classes ([25d96ef](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/25d96ef739cd55fcdfcf8bc25d669cca6f93db05))
* **build:** use framework MediaSession APIs (no androidx dependency) ([aec2a32](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/aec2a3281b05ec3a2bba3d5fae6650a0d441235e))
* **build:** use MediaController(context, token) constructor API 21+ ([b1aff75](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/b1aff75f4d7069e22ea76f30c780eb07ede3e228))

## [1.0.18](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.17...v1.0.18) (2026-12-19)

### 🐛 Bug Fixes

* **sync:** remove setPackage from YouTube Music URL intent so Android resolver can find YT Music app ([3583d83](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/3583d83b89963fee1d66092d0cd87100c1bf6284))

## [1.0.17](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.16...v1.0.17) (2026-12-19)

### 🐛 Bug Fixes

* **build:** add ActivityNotFoundException, Log imports and TAG constant ([a3fa03e](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/a3fa03ebb6a100619f6f139efac3b98def894d53))
* **crash:** catch ActivityNotFoundException when opening YouTube Music URL from overlay ([10663fe](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/10663febd33dcf245d5804cebe63c0d434886ecf))

## [1.0.16](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.15...v1.0.16) (2026-12-19)

### 🐛 Bug Fixes

* **build:** add missing Intent import, fix song.position reference ([69122e1](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/69122e1b40d60f010937a3f79d14d5b7765081c8))
* **sync:** auto-load desktop's current video on phone when connecting ([0358266](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/0358266fdf5b7d5c14f2e44be3c2dbdea2db8c22))

## [1.0.15](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.14...v1.0.15) (2026-12-19)

### 🐛 Bug Fixes

* **reconnect:** skip reconnect for discovery-triggered attempts and filter non-local-subnet IPs ([b68a5bd](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/b68a5bd4f24c60a3bb0993bdbd1bd2f6e64228ab))

## [1.0.14](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.13...v1.0.14) (2026-12-19)

### 🐛 Bug Fixes

* **crash:** catch overlay permission denial in ConnectFloatingButtonService instead of crashing YT Music ([240682f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/240682fe79e783660d885a48d0b8f858c989e3c9))

## [1.0.13](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.12...v1.0.13) (2026-12-19)

### 🐛 Bug Fixes

* **crash:** Create Button programmatically instead of inflating TextView layout in ConnectFloatingButtonService ([7347439](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/7347439836cde346eb50477fbe5d2d034b4a0030))

## [1.0.12](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.11...v1.0.12) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** merge patches from patches-list.json into patches-bundle.json after changelog ([e66e881](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/e66e8818af6ca2cd187ff0eb8e39158f81c51c2c))

## [1.0.11](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.10...v1.0.11) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** reorder .releaserc so exec runs before changelog plugin ([0a4815f](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/0a4815fd2942e118e1c2ab94fa31f0ac9fc712c1))
* **patches:** add patches array to patches-bundle.json so Morphe Manager can load patches ([23207f5](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/23207f582a21b918cc2a627258c128a2e04504ff))
* **readme:** use morphe.software/add-source link for Add to Morphe button ([82505b3](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/82505b33c68c1ddce8c166969b214d57a63eff44))

## [1.0.11](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.10...v1.0.11) (2026-12-18)

### 🐛 Bug Fixes

* **patches:** add patches array to patches-bundle.json so Morphe Manager can load patches ([23207f5](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/23207f582a21b918cc2a627258c128a2e04504ff))
* **readme:** use morphe.software/add-source link for Add to Morphe button ([82505b3](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/82505b33c68c1ddce8c166969b214d57a63eff44))

## [1.0.10](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.9...v1.0.10) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** fix .releaserc JSON syntax error ([3cfc742](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/3cfc742966e0332c51c80c2429fecc349cebb55c))
* **ci:** fix prepareCmd JSON escaping (actual newlines instead of backslash-n) ([3c4aa2d](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/3c4aa2d4614691fd287bae9e179412fdb624b1ae))
* **ci:** fix prepareCmd shell escaping with actual backslash-n for line continuation ([732617c](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/732617c4fc14fb62eedd63f7799fb31eefea5290))
* **ci:** put prepareCmd on single JSON line to avoid shell line continuation issues ([419fd5e](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/419fd5e6ffcd8a1acabf5a2564f5906bdbe42759))
* **ci:** remove failing successCmd git push, add patches-bundle.json to git assets ([43b6023](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/43b6023f0f712356c80952b73178615d6b35face))

## [1.0.9](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.8...v1.0.9) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** use 0xRRGGBB format for appIconColor (no alpha channel) ([aee49e0](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/aee49e096ace17c718fed390e54c9fc17171b1ac))

## [1.0.8](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.7...v1.0.8) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** cast 0xFF000000 toInt() for appIconColor Int parameter ([097f2ff](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/097f2ff467360fcc79922706bf753a163e1022e2))

## [1.0.7](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.6...v1.0.7) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** add ConnectManagerHolder to ConnectManager class ([9e38849](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/9e388493fd360363526cbf00bd6b697d80535231))

## [1.0.6](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.5...v1.0.6) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** set compileSdk 33 for NotificationChannel API ([67bb168](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/67bb1686af83d61c4e0878de3650686efe79f8ca))

## [1.0.5](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.4...v1.0.5) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** simplify ConnectManager and ConnectForegroundService to basic Java/Android APIs ([db050d8](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/db050d826c424d386afff37e5ea9e228641f3601))

## [1.0.4](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.3...v1.0.4) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** simplify extension code for template compatibility ([c99a381](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/c99a3815e06d84a57ff3603526f7bf9210abfcaf))

## [1.0.3](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.2...v1.0.3) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** remove androidx.annotation.Nullable import and annotation ([428e6be](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/428e6be004897c854332a7cb0fe343db392c58a5))

## [1.0.2](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.1...v1.0.2) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** add android.Manifest import, use compileSdk 33 ([6d1835b](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/6d1835b6d99a2741562f3ed6859052eb79707958))

## [1.0.1](https://github.com/EggY0lk/morphe-patches-ytm-connect/compare/v1.0.0...v1.0.1) (2026-12-18)

### 🐛 Bug Fixes

* **ci:** add compileSdk to extension build.gradle.kts, fix addAction arg order ([3cfcbaf](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/3cfcbafe4b48f08c67254355d3df494804b4576a))

## 1.0.0 (2026-12-18)

### ✨ New Features

* **connect:** migrate ytm-connect to morphe-patches-template structure ([e9e8fe1](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/e9e8fe1eada6c8b4371422d632e74cbec3ba9342))

### 🐛 Bug Fixes

* **ci:** add mavenCentral to pluginManagement repositories ([f988e9b](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/f988e9bd8b714e292833471f0c5350e5098b14d4))
* **ci:** include patches subproject in settings.gradle.kts ([922f004](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/922f00454cec2dc21859b6abdb2743acea890a6d))
* **ci:** remove signing config requiring MORPHE_SIGNING_KEY and morphe-signing.pub ([4b33ee7](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/4b33ee7a58f35bf11c692ed3ba02d8c4f0917140))
* **ci:** use :patches:generatePatchesList task path ([7998acb](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/7998acbaf9b17b6445282daafdacf12eb00e6405))
* **readme:** use raw.githubusercontent.com link for Add to Morphe button ([2adbd4a](https://github.com/EggY0lk/morphe-patches-ytm-connect/commit/2adbd4aaf274f388b581585630c69901d805a846))
