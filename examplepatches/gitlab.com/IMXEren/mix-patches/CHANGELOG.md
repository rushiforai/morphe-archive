## [2.1.0](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0...v2.1.0) (2027-01-01)

### 🐛 Bug Fixes

* **RailOne - Spoof UTS geofence location:** clear mocked location flag ([b8a1b2b](https://gitlab.com/IMXEren/mix-patches/commit/b8a1b2b946cbc2f7ecc4244690c4ad69902366d4))
* **Spoof signature verification:** Remove HiddenApiBypass ceiling ([4fdcad6](https://gitlab.com/IMXEren/mix-patches/commit/4fdcad6e4a4a7ebfc09e0258eedb48d48f0c7d4c))
* **Sync for Reddit - Add Reddit chat:** persist room activity after sending ([f470eec](https://gitlab.com/IMXEren/mix-patches/commit/f470eec725dde6c1078ccdbe5dd2575743860944))
* **Sync for Reddit - Add Reddit chat:** render Reddit rich-text messages ([c2068ae](https://gitlab.com/IMXEren/mix-patches/commit/c2068ae42393a6df418bd3bfacfd916fcddf1d63))
* **Sync for Reddit - Add Reddit chat:** return home from chat notifications ([449d1d5](https://gitlab.com/IMXEren/mix-patches/commit/449d1d5884bf8e4a123dfc29c0fcdc05cd24e72c))
* **Sync for Reddit - Clone Sync for Reddit:** find Sync's resources in clones ([3176d9f](https://gitlab.com/IMXEren/mix-patches/commit/3176d9f18329b9643169398024f259a06f15615b))
* **Sync for Reddit - Clone Sync for Reddit:** give the patch a unique name ([7a0ae43](https://gitlab.com/IMXEren/mix-patches/commit/7a0ae43349512d0eef41b07ad775950bcceba3a8))
* **Sync for Reddit - Fix comment submission status:** report submission outcomes correctly ([390c64d](https://gitlab.com/IMXEren/mix-patches/commit/390c64d848d42be0ef24fff24e72967c35876a56))
* **Sync for Reddit - Fix Glide decode fallback:** handle a missing load path ([b0b3846](https://gitlab.com/IMXEren/mix-patches/commit/b0b3846addc125fff7ce3edd09856edf6d482f17))
* **Sync for Reddit - Fix install source lookup:** skip the read on Android 10 and older ([14296f8](https://gitlab.com/IMXEren/mix-patches/commit/14296f87f60b53dced5b0d523a81fd4734c685c9))
* **Sync for Reddit - Fix OAuth rate-limit date parsing:** use an English locale ([addab12](https://gitlab.com/IMXEren/mix-patches/commit/addab129757480e42de9b70b23b83ac770297d70))
* **Sync for Reddit - Fix saved post sort:** decode saved Rising correctly ([34a3beb](https://gitlab.com/IMXEren/mix-patches/commit/34a3bebe391516a454904a72944a37b01cc7ba67))
* **Sync for Reddit - Fix subreddit About and Wiki:** load the sidebar on demand ([9c7c4e2](https://gitlab.com/IMXEren/mix-patches/commit/9c7c4e25fef442b9c06151ee16c876dbc89df29d))
* **Sync for Reddit - Fix text-to-speech memory leak:** free closed threads ([f7098f3](https://gitlab.com/IMXEren/mix-patches/commit/f7098f395e2edff2cb2df1e8f2db7d6c8e50ed4f))
* **Sync for Reddit - Fix toolbar menu crash:** stop toolbar menus from crashing ([8d0f49e](https://gitlab.com/IMXEren/mix-patches/commit/8d0f49e77d03f6b758e697b6a8fbecff3ebec42b))
* **Sync for Reddit - Restore deleted content:** recover banned subreddit listings ([b13c402](https://gitlab.com/IMXEren/mix-patches/commit/b13c4023edad53e224e5f8e2706d109bf0651c57))
* **Sync for Reddit - Restore deleted content:** report archive outages ([72b4a8e](https://gitlab.com/IMXEren/mix-patches/commit/72b4a8e8120f9b3e55f6cc50bff09d0a6457331d))
* **Sync for Reddit - Restore deleted content:** restore usernames on their own ([58916f9](https://gitlab.com/IMXEren/mix-patches/commit/58916f92ef31cdf1a50205005b8d534709fb2c06))
* **Sync for Reddit - Restore deleted content:** show fewer archive notices ([2e6e678](https://gitlab.com/IMXEren/mix-patches/commit/2e6e678191f9cf516a313f76ea28ce785eced8cb))
* **Sync for Reddit - Show linked images inline:** show Inbox images ([321a541](https://gitlab.com/IMXEren/mix-patches/commit/321a541a26d5006834ace376a37624af12e846bd))
* **Sync for Reddit - Show subreddit highlights:** tie the row to its screen ([639a758](https://gitlab.com/IMXEren/mix-patches/commit/639a758eb9d4a15b0f142f3d048dad34857408c8))
* **Sync for Reddit - Show subreddit weekly stats:** stop delaying posts ([ab05848](https://gitlab.com/IMXEren/mix-patches/commit/ab058480d3d5d5b8acacd741e0cc2513ee6e3374))
* **Sync for Reddit - Translation:** stop endless redraws ([e5d3619](https://gitlab.com/IMXEren/mix-patches/commit/e5d3619d3d45207c299cb67bbcd41cb69dd6b0eb))
* **Sync for Reddit - Translation:** translate the text of text posts ([00e8aa0](https://gitlab.com/IMXEren/mix-patches/commit/00e8aa08d84ce9db0e817b861ddd2e06339e4fb7))
* **Sync for Reddit - Unhide profile feed:** retain native listings on archive failure ([7d66917](https://gitlab.com/IMXEren/mix-patches/commit/7d6691722bc99a54d225ca2b93b7269c69cd43c0))
* **Sync for Reddit - Unhide profile feed:** show Reddit's own profile errors ([b9e2897](https://gitlab.com/IMXEren/mix-patches/commit/b9e2897ad7a75746c654206e6f70fc5c7618e4c1))
* **Sync for Reddit - Unhide profile feed:** stop paging after a failed archive request ([d1e08bf](https://gitlab.com/IMXEren/mix-patches/commit/d1e08bfed13b0ea8de876a666f6f23bc28515039))
* **Sync for Reddit - Use Reddit web session:** set the Inbox fallback timeout on the client ([1fd561e](https://gitlab.com/IMXEren/mix-patches/commit/1fd561e03ff301f36f2cdbcc7f03dd1a630ec01c))
* **Sync for Reddit - Use Reddit web session:** use direct OkHttp for Inbox listings ([9fe470d](https://gitlab.com/IMXEren/mix-patches/commit/9fe470d02e5b4fa79c057cd7e290e469e34b4e31))
* **Sync for Reddit:** open negative settings shortcuts in comments ([902ca40](https://gitlab.com/IMXEren/mix-patches/commit/902ca4064bdb9143995430b4358cae6d88d1feb2))
* **Sync for Reddit:** parse negative settings deep links ([1d29059](https://gitlab.com/IMXEren/mix-patches/commit/1d2905900238618a776f7c46db12c05e4cf040d7))

### ✨ New Features

* **native:** add arm64 pattern and Dart frame helpers ([11af1ba](https://gitlab.com/IMXEren/mix-patches/commit/11af1ba54c55150179af16da12b5e6af90eb2d14))
* **RailOne - Bypass developer options:** hide mock location and runtime status ([7961da7](https://gitlab.com/IMXEren/mix-patches/commit/7961da7751a1632283ceb67400a2db7cceb21720))
* **RailOne - Bypass mandatory update:** bypass forced update gate ([6a0256e](https://gitlab.com/IMXEren/mix-patches/commit/6a0256e6c393cfc27e477263248a4ac3f10e2d97))
* **RailOne - Disable native kill checks:** disable native wipe, anti-Frida and crash routines ([d2eedf6](https://gitlab.com/IMXEren/mix-patches/commit/d2eedf6eccfe43e0ac2341123de22ffb7a830798))
* **RailOne - Spoof UTS geofence location:** offset reported coordinates ([a83b13c](https://gitlab.com/IMXEren/mix-patches/commit/a83b13ccd365119db7d4e819a0babb3dc39c2f47))
* **Sync for Reddit - Add Best post sort:** offer Best in subreddit feeds ([32d1d1c](https://gitlab.com/IMXEren/mix-patches/commit/32d1d1c77afd6561b484def45270f0043a20528a))
* **Sync for Reddit - Add Reddit chat:** open Sync settings shortcuts ([f246cd5](https://gitlab.com/IMXEren/mix-patches/commit/f246cd5edeb51e77a14254c25331b917b6cb6fe8))
* **Sync for Reddit - Diagnostics:** include the patch by default ([2c3666a](https://gitlab.com/IMXEren/mix-patches/commit/2c3666ad15a8b02bc2d0ce09a4e7f025669685fc))
* **Sync for Reddit - Diagnostics:** record hangs and add a main switch ([f4ec26f](https://gitlab.com/IMXEren/mix-patches/commit/f4ec26f5479a03f467f564028abaf35421ca995d))
* **Sync for Reddit - Diagnostics:** share saved reports as files ([a7e1337](https://gitlab.com/IMXEren/mix-patches/commit/a7e133759085ea4cfe7cca21450051a83d4ed91b))
* **Sync for Reddit - Diagnostics:** trace OAuth exchanges and API 401s ([e4deccc](https://gitlab.com/IMXEren/mix-patches/commit/e4deccc2f0436f56fb4dbe18cbcebdcb4e440cb3))
* **Sync for Reddit - Fix profile links:** keep profile links in Sync ([98d39b3](https://gitlab.com/IMXEren/mix-patches/commit/98d39b31e929196b9a3b05e76554054e7d393b8d))
* **Sync for Reddit - Preload subreddit posts:** load posts with the details ([6dbf5d2](https://gitlab.com/IMXEren/mix-patches/commit/6dbf5d2ae014795505a9f129137fd2bdc972452c))
* **Sync for Reddit - Preload subreddit posts:** preload hot posts too ([ee50e34](https://gitlab.com/IMXEren/mix-patches/commit/ee50e344b58d44505580a4abab82f911d6c08fb6))
* **Sync for Reddit - Preload subreddit posts:** trace preloads ([b499bbb](https://gitlab.com/IMXEren/mix-patches/commit/b499bbbb5558c5834fc10bcd6686b42998590239))
* **Sync for Reddit - Restore deleted content:** restore visible rows asynchronously ([5fac678](https://gitlab.com/IMXEren/mix-patches/commit/5fac6786b44b9737618da29e63a8bc922e4d3ac7))
* **Sync for Reddit - Show loading placeholders:** outline loading content ([978cb7a](https://gitlab.com/IMXEren/mix-patches/commit/978cb7a41ce8c92ee426e701d933aa3d9229fe4e))
* **Sync for Reddit - Show subreddit highlights:** show highlights in a row ([0809668](https://gitlab.com/IMXEren/mix-patches/commit/0809668661a3d3abc5d5b12b4cd2d9386c0b0c73))
* **Sync for Reddit - Show subreddit restrictions:** explain missing posts ([f0aa2dc](https://gitlab.com/IMXEren/mix-patches/commit/f0aa2dc8eadf297bb9c72abf01eb710d89188fcd))
* **Sync for Reddit - Unhide profile feed:** list hidden posts separately ([a735217](https://gitlab.com/IMXEren/mix-patches/commit/a7352179344a1632d4bc0ad29f1015ab5693f1e1))

### 🚀 Updated App Support

* **RailOne:** target version `2.1.86` ([33707ec](https://gitlab.com/IMXEren/mix-patches/commit/33707ec9470dd3c6a04432fdaa2e63615afc4d0a))
* **Trakt:** support v3 releases from version code 331 ([f1ced44](https://gitlab.com/IMXEren/mix-patches/commit/f1ced44af4a6b14a6eba5051ae04b5a7c3b4174c))

### 🔧 Improvements

* share in-flight Arctic Shift post lookups ([3e48b15](https://gitlab.com/IMXEren/mix-patches/commit/3e48b15213761c7c07780fbddf166ce5f0202aa5))
* **Sync for Reddit - Restore deleted content:** cache archive records by ID ([85357da](https://gitlab.com/IMXEren/mix-patches/commit/85357da6802990277baa730e3ad9c552c51010b2))
* **Sync for Reddit - Restore deleted content:** load restored avatars off the response path ([ecc74da](https://gitlab.com/IMXEren/mix-patches/commit/ecc74dac270d7b1ec64a1589394f91e9a8523269))
* **Sync for Reddit - Restore deleted content:** speed up profile listings ([66a53a6](https://gitlab.com/IMXEren/mix-patches/commit/66a53a6e07c3763f708b4da673489621c67f053e))
* **Sync for Reddit - Restore deleted content:** streamline archived comment lookups ([e4b67fb](https://gitlab.com/IMXEren/mix-patches/commit/e4b67fb152e139b775857a3f1d8b651f73af1fdf))
* **Sync for Reddit - Use Reddit web session:** warm up View more when Sync starts ([987b375](https://gitlab.com/IMXEren/mix-patches/commit/987b37553ac2ae6018871228203561535851c8fc))

## [2.1.0-dev.16](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.15...v2.1.0-dev.16) (2026-12-31)

### 🐛 Bug Fixes

* **Sync for Reddit - Fix text-to-speech memory leak:** free closed threads ([f7098f3](https://gitlab.com/IMXEren/mix-patches/commit/f7098f395e2edff2cb2df1e8f2db7d6c8e50ed4f))
* **Sync for Reddit - Translation:** stop endless redraws ([e5d3619](https://gitlab.com/IMXEren/mix-patches/commit/e5d3619d3d45207c299cb67bbcd41cb69dd6b0eb))
* **Sync for Reddit - Translation:** translate the text of text posts ([00e8aa0](https://gitlab.com/IMXEren/mix-patches/commit/00e8aa08d84ce9db0e817b861ddd2e06339e4fb7))

### ✨ New Features

* **Sync for Reddit - Diagnostics:** include the patch by default ([2c3666a](https://gitlab.com/IMXEren/mix-patches/commit/2c3666ad15a8b02bc2d0ce09a4e7f025669685fc))
* **Sync for Reddit - Diagnostics:** record hangs and add a main switch ([f4ec26f](https://gitlab.com/IMXEren/mix-patches/commit/f4ec26f5479a03f467f564028abaf35421ca995d))

## [2.1.0-dev.15](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.14...v2.1.0-dev.15) (2026-12-30)

### 🐛 Bug Fixes

* **Sync for Reddit - Fix toolbar menu crash:** stop toolbar menus from crashing ([8d0f49e](https://gitlab.com/IMXEren/mix-patches/commit/8d0f49e77d03f6b758e697b6a8fbecff3ebec42b))

## [2.1.0-dev.14](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.13...v2.1.0-dev.14) (2026-12-28)

### 🐛 Bug Fixes

* **Sync for Reddit - Clone Sync for Reddit:** find Sync's resources in clones ([3176d9f](https://gitlab.com/IMXEren/mix-patches/commit/3176d9f18329b9643169398024f259a06f15615b))
* **Sync for Reddit - Fix subreddit About and Wiki:** load the sidebar on demand ([9c7c4e2](https://gitlab.com/IMXEren/mix-patches/commit/9c7c4e25fef442b9c06151ee16c876dbc89df29d))
* **Sync for Reddit - Restore deleted content:** restore usernames on their own ([58916f9](https://gitlab.com/IMXEren/mix-patches/commit/58916f92ef31cdf1a50205005b8d534709fb2c06))
* **Sync for Reddit - Show linked images inline:** show Inbox images ([321a541](https://gitlab.com/IMXEren/mix-patches/commit/321a541a26d5006834ace376a37624af12e846bd))
* **Sync for Reddit - Show subreddit highlights:** tie the row to its screen ([639a758](https://gitlab.com/IMXEren/mix-patches/commit/639a758eb9d4a15b0f142f3d048dad34857408c8))
* **Sync for Reddit - Show subreddit weekly stats:** stop delaying posts ([ab05848](https://gitlab.com/IMXEren/mix-patches/commit/ab058480d3d5d5b8acacd741e0cc2513ee6e3374))

### ✨ New Features

* **Sync for Reddit - Preload subreddit posts:** load posts with the details ([6dbf5d2](https://gitlab.com/IMXEren/mix-patches/commit/6dbf5d2ae014795505a9f129137fd2bdc972452c))
* **Sync for Reddit - Preload subreddit posts:** preload hot posts too ([ee50e34](https://gitlab.com/IMXEren/mix-patches/commit/ee50e344b58d44505580a4abab82f911d6c08fb6))
* **Sync for Reddit - Preload subreddit posts:** trace preloads ([b499bbb](https://gitlab.com/IMXEren/mix-patches/commit/b499bbbb5558c5834fc10bcd6686b42998590239))
* **Sync for Reddit - Show loading placeholders:** outline loading content ([978cb7a](https://gitlab.com/IMXEren/mix-patches/commit/978cb7a41ce8c92ee426e701d933aa3d9229fe4e))
* **Sync for Reddit - Show subreddit highlights:** show highlights in a row ([0809668](https://gitlab.com/IMXEren/mix-patches/commit/0809668661a3d3abc5d5b12b4cd2d9386c0b0c73))
* **Sync for Reddit - Unhide profile feed:** list hidden posts separately ([a735217](https://gitlab.com/IMXEren/mix-patches/commit/a7352179344a1632d4bc0ad29f1015ab5693f1e1))

## [2.1.0-dev.13](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.12...v2.1.0-dev.13) (2026-12-25)

### 🐛 Bug Fixes

* **Sync for Reddit - Restore deleted content:** show fewer archive notices ([2e6e678](https://gitlab.com/IMXEren/mix-patches/commit/2e6e678191f9cf516a313f76ea28ce785eced8cb))
* **Sync for Reddit - Unhide profile feed:** show Reddit's own profile errors ([b9e2897](https://gitlab.com/IMXEren/mix-patches/commit/b9e2897ad7a75746c654206e6f70fc5c7618e4c1))
* **Sync for Reddit - Unhide profile feed:** stop paging after a failed archive request ([d1e08bf](https://gitlab.com/IMXEren/mix-patches/commit/d1e08bfed13b0ea8de876a666f6f23bc28515039))

### ✨ New Features

* **Sync for Reddit - Fix profile links:** keep profile links in Sync ([98d39b3](https://gitlab.com/IMXEren/mix-patches/commit/98d39b31e929196b9a3b05e76554054e7d393b8d))
* **Sync for Reddit - Show subreddit restrictions:** explain missing posts ([f0aa2dc](https://gitlab.com/IMXEren/mix-patches/commit/f0aa2dc8eadf297bb9c72abf01eb710d89188fcd))

## [2.1.0-dev.12](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.11...v2.1.0-dev.12) (2026-12-25)

### 🐛 Bug Fixes

* **Sync for Reddit - Restore deleted content:** report archive outages ([72b4a8e](https://gitlab.com/IMXEren/mix-patches/commit/72b4a8e8120f9b3e55f6cc50bff09d0a6457331d))
* **Sync for Reddit - Unhide profile feed:** retain native listings on archive failure ([7d66917](https://gitlab.com/IMXEren/mix-patches/commit/7d6691722bc99a54d225ca2b93b7269c69cd43c0))

## [2.1.0-dev.11](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.10...v2.1.0-dev.11) (2026-12-23)

### 🐛 Bug Fixes

* **RailOne - Spoof UTS geofence location:** clear mocked location flag ([b8a1b2b](https://gitlab.com/IMXEren/mix-patches/commit/b8a1b2b946cbc2f7ecc4244690c4ad69902366d4))

## [2.1.0-dev.10](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.9...v2.1.0-dev.10) (2026-12-23)

### ✨ New Features

* **native:** add arm64 pattern and Dart frame helpers ([11af1ba](https://gitlab.com/IMXEren/mix-patches/commit/11af1ba54c55150179af16da12b5e6af90eb2d14))
* **RailOne - Bypass developer options:** hide mock location and runtime status ([7961da7](https://gitlab.com/IMXEren/mix-patches/commit/7961da7751a1632283ceb67400a2db7cceb21720))
* **RailOne - Bypass mandatory update:** bypass forced update gate ([6a0256e](https://gitlab.com/IMXEren/mix-patches/commit/6a0256e6c393cfc27e477263248a4ac3f10e2d97))
* **RailOne - Disable native kill checks:** disable native wipe, anti-Frida and crash routines ([d2eedf6](https://gitlab.com/IMXEren/mix-patches/commit/d2eedf6eccfe43e0ac2341123de22ffb7a830798))
* **RailOne - Spoof UTS geofence location:** offset reported coordinates ([a83b13c](https://gitlab.com/IMXEren/mix-patches/commit/a83b13ccd365119db7d4e819a0babb3dc39c2f47))

### 🚀 Updated App Support

* **RailOne:** target version `2.1.86` ([33707ec](https://gitlab.com/IMXEren/mix-patches/commit/33707ec9470dd3c6a04432fdaa2e63615afc4d0a))

## [2.1.0-dev.9](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.8...v2.1.0-dev.9) (2026-12-21)

### 🐛 Bug Fixes

* **Sync for Reddit - Fix comment submission status:** report submission outcomes correctly ([390c64d](https://gitlab.com/IMXEren/mix-patches/commit/390c64d848d42be0ef24fff24e72967c35876a56))

## [2.1.0-dev.8](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.7...v2.1.0-dev.8) (2026-12-17)

### ✨ New Features

* **Sync for Reddit - Diagnostics:** share saved reports as files ([a7e1337](https://gitlab.com/IMXEren/mix-patches/commit/a7e133759085ea4cfe7cca21450051a83d4ed91b))

## [2.1.0-dev.7](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.6...v2.1.0-dev.7) (2026-12-15)

### 🐛 Bug Fixes

* **Sync for Reddit - Add Reddit chat:** persist room activity after sending ([f470eec](https://gitlab.com/IMXEren/mix-patches/commit/f470eec725dde6c1078ccdbe5dd2575743860944))
* **Sync for Reddit - Add Reddit chat:** return home from chat notifications ([449d1d5](https://gitlab.com/IMXEren/mix-patches/commit/449d1d5884bf8e4a123dfc29c0fcdc05cd24e72c))
* **Sync for Reddit - Use Reddit web session:** set the Inbox fallback timeout on the client ([1fd561e](https://gitlab.com/IMXEren/mix-patches/commit/1fd561e03ff301f36f2cdbcc7f03dd1a630ec01c))
* **Sync for Reddit:** open negative settings shortcuts in comments ([902ca40](https://gitlab.com/IMXEren/mix-patches/commit/902ca4064bdb9143995430b4358cae6d88d1feb2))

### ✨ New Features

* **Sync for Reddit - Add Reddit chat:** open Sync settings shortcuts ([f246cd5](https://gitlab.com/IMXEren/mix-patches/commit/f246cd5edeb51e77a14254c25331b917b6cb6fe8))

## [2.1.0-dev.6](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.5...v2.1.0-dev.6) (2026-12-12)

### 🐛 Bug Fixes

* **Sync for Reddit - Add Reddit chat:** render Reddit rich-text messages ([c2068ae](https://gitlab.com/IMXEren/mix-patches/commit/c2068ae42393a6df418bd3bfacfd916fcddf1d63))
* **Sync for Reddit - Use Reddit web session:** use direct OkHttp for Inbox listings ([9fe470d](https://gitlab.com/IMXEren/mix-patches/commit/9fe470d02e5b4fa79c057cd7e290e469e34b4e31))

## [2.1.0-dev.5](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.4...v2.1.0-dev.5) (2026-12-11)

### ✨ New Features

* **Sync for Reddit - Diagnostics:** trace OAuth exchanges and API 401s ([e4deccc](https://gitlab.com/IMXEren/mix-patches/commit/e4deccc2f0436f56fb4dbe18cbcebdcb4e440cb3))

## [2.1.0-dev.4](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.3...v2.1.0-dev.4) (2026-12-11)

### 🐛 Bug Fixes

* **Sync for Reddit - Fix Glide decode fallback:** handle a missing load path ([b0b3846](https://gitlab.com/IMXEren/mix-patches/commit/b0b3846addc125fff7ce3edd09856edf6d482f17))
* **Sync for Reddit - Fix OAuth rate-limit date parsing:** use an English locale ([addab12](https://gitlab.com/IMXEren/mix-patches/commit/addab129757480e42de9b70b23b83ac770297d70))

## [2.1.0-dev.3](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.2...v2.1.0-dev.3) (2026-12-09)

### 🐛 Bug Fixes

* **Sync for Reddit - Fix saved post sort:** decode saved Rising correctly ([34a3beb](https://gitlab.com/IMXEren/mix-patches/commit/34a3bebe391516a454904a72944a37b01cc7ba67))

### ✨ New Features

* **Sync for Reddit - Add Best post sort:** offer Best in subreddit feeds ([32d1d1c](https://gitlab.com/IMXEren/mix-patches/commit/32d1d1c77afd6561b484def45270f0043a20528a))

## [2.1.0-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v2.1.0-dev.1...v2.1.0-dev.2) (2026-12-08)

### 🐛 Bug Fixes

* **Sync for Reddit - Fix install source lookup:** skip the read on Android 10 and older ([14296f8](https://gitlab.com/IMXEren/mix-patches/commit/14296f87f60b53dced5b0d523a81fd4734c685c9))
* **Sync for Reddit:** parse negative settings deep links ([1d29059](https://gitlab.com/IMXEren/mix-patches/commit/1d2905900238618a776f7c46db12c05e4cf040d7))

## [2.1.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.1-dev.3...v2.1.0-dev.1) (2026-12-08)

### 🐛 Bug Fixes

* **Sync for Reddit - Restore deleted content:** recover banned subreddit listings ([b13c402](https://gitlab.com/IMXEren/mix-patches/commit/b13c4023edad53e224e5f8e2706d109bf0651c57))

### ✨ New Features

* **Sync for Reddit - Restore deleted content:** restore visible rows asynchronously ([5fac678](https://gitlab.com/IMXEren/mix-patches/commit/5fac6786b44b9737618da29e63a8bc922e4d3ac7))

### 🔧 Improvements

* share in-flight Arctic Shift post lookups ([3e48b15](https://gitlab.com/IMXEren/mix-patches/commit/3e48b15213761c7c07780fbddf166ce5f0202aa5))
* **Sync for Reddit - Restore deleted content:** cache archive records by ID ([85357da](https://gitlab.com/IMXEren/mix-patches/commit/85357da6802990277baa730e3ad9c552c51010b2))
* **Sync for Reddit - Restore deleted content:** speed up profile listings ([66a53a6](https://gitlab.com/IMXEren/mix-patches/commit/66a53a6e07c3763f708b4da673489621c67f053e))

## [2.0.1-dev.3](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.1-dev.2...v2.0.1-dev.3) (2026-12-07)

### 🐛 Bug Fixes

* **Sync for Reddit - Clone Sync for Reddit:** give the patch a unique name ([7a0ae43](https://gitlab.com/IMXEren/mix-patches/commit/7a0ae43349512d0eef41b07ad775950bcceba3a8))

## [2.0.1-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.1-dev.1...v2.0.1-dev.2) (2026-12-06)

### 🐛 Bug Fixes

* **Spoof signature verification:** Remove HiddenApiBypass ceiling ([4fdcad6](https://gitlab.com/IMXEren/mix-patches/commit/4fdcad6e4a4a7ebfc09e0258eedb48d48f0c7d4c))

### 🔧 Improvements

* **Sync for Reddit - Restore deleted content:** load restored avatars off the response path ([ecc74da](https://gitlab.com/IMXEren/mix-patches/commit/ecc74dac270d7b1ec64a1589394f91e9a8523269))
* **Sync for Reddit - Restore deleted content:** streamline archived comment lookups ([e4b67fb](https://gitlab.com/IMXEren/mix-patches/commit/e4b67fb152e139b775857a3f1d8b651f73af1fdf))
* **Sync for Reddit - Use Reddit web session:** warm up View more when Sync starts ([987b375](https://gitlab.com/IMXEren/mix-patches/commit/987b37553ac2ae6018871228203561535851c8fc))

## [2.0.1-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0...v2.0.1-dev.1) (2026-12-06)

### 🚀 Updated App Support

* **Trakt:** support v3 releases from version code 331 ([f1ced44](https://gitlab.com/IMXEren/mix-patches/commit/f1ced44af4a6b14a6eba5051ae04b5a7c3b4174c))

## [2.0.0](https://gitlab.com/IMXEren/mix-patches/compare/v1.8.0...v2.0.0) (2026-12-05)

### ⚠ BREAKING CHANGES

* **morphe:** Morphe patch bundles require the v2 patcher toolchain. This requirement was introduced in 0267050dd without a breaking-change footer.

* **morphe:** upgrade patcher and patches library to 2.1.0 ([12e18ed](https://gitlab.com/IMXEren/mix-patches/commit/12e18ed5c30178c0e0a8d0ddadafa47c55784c1c))

### 🐛 Bug Fixes

* **deps:** revert hiddenapibypass to 6.1 ([baffbac](https://gitlab.com/IMXEren/mix-patches/commit/baffbace9d93586e80010e548b41ed2d8e1e4f11))
* **deps:** update dependency com.google.code.gson:gson to v2.15.0 ([2a0efde](https://gitlab.com/IMXEren/mix-patches/commit/2a0efde9091d22c996a5150fc527713ff1832d6f))
* **deps:** update dependency com.squareup.okhttp3:okhttp to v5.5.1 ([1453ca2](https://gitlab.com/IMXEren/mix-patches/commit/1453ca25aa1f467667a7e4529df598daa92fc2ed))
* **deps:** update dependency org.jsoup:jsoup to v1.23.2 [security] ([96da385](https://gitlab.com/IMXEren/mix-patches/commit/96da38548a5f0299f2de88f8cdeadac7fc9489b4))
* **deps:** update dependency org.lsposed.hiddenapibypass:hiddenapibypass to v6.2 ([dbf5e88](https://gitlab.com/IMXEren/mix-patches/commit/dbf5e882f35e06030deaab8c31a9cc0fa351ed0a))
* **readme:** group generated patches by form factor ([3305e89](https://gitlab.com/IMXEren/mix-patches/commit/3305e89837efacf93704af2bb385aa51a61c8be4))
* **reddit-sync:** accept Reddit's "#_" fragment on OAuth redirect ([96b5721](https://gitlab.com/IMXEren/mix-patches/commit/96b57218b032da32eae67da94c7d3f62e2e5504b))
* **reddit-sync:** always show a post on its own page ([866181b](https://gitlab.com/IMXEren/mix-patches/commit/866181b3dfc4a690cd097001b015771feeeff029))
* **reddit-sync:** anchor fingerprints on app structure ([920667b](https://gitlab.com/IMXEren/mix-patches/commit/920667ba24540a3d46cccda8e790a69a49c158c1))
* **reddit-sync:** avoid APIs missing on Android 6 ([f3a3221](https://gitlab.com/IMXEren/mix-patches/commit/f3a3221758796aa61757267fd3bf975b3135848a))
* **reddit-sync:** buffer archived profile feeds and reconcile missing items ([0d35961](https://gitlab.com/IMXEren/mix-patches/commit/0d35961d3130137b10566ee96801faba2bc68aa8))
* **reddit-sync:** close a sliding drawer on back ([5137053](https://gitlab.com/IMXEren/mix-patches/commit/513705317c22093459945a6fc760148628dcae18))
* **reddit-sync:** disambiguate validated fingerprints ([dfd52f5](https://gitlab.com/IMXEren/mix-patches/commit/dfd52f573f0f4d29cf923283a1a9c96659ab4cb2))
* **reddit-sync:** emulate blocked /api/info post lookups ([deb1c1a](https://gitlab.com/IMXEren/mix-patches/commit/deb1c1af5d87804dd3d0c760c3b238541dbb2e99))
* **reddit-sync:** handle main screen back under predictive back ([59a527a](https://gitlab.com/IMXEren/mix-patches/commit/59a527a9a1f32fa3f6dc47ecad2b8c80136aad07))
* **reddit-sync:** handle share links restored without a link ([985e5df](https://gitlab.com/IMXEren/mix-patches/commit/985e5df2eba9eba80c9601e73525303d215be50d))
* **reddit-sync:** keep capped comment video previews at their aspect ratio ([5a14fb2](https://gitlab.com/IMXEren/mix-patches/commit/5a14fb299cf5e87d4ab4d2db2308822404215a43))
* **reddit-sync:** keep each account's web session across failed logins and switches ([8cbcc58](https://gitlab.com/IMXEren/mix-patches/commit/8cbcc588069f4e74e62aa31bd0cd16535889f9af))
* **reddit-sync:** keep the media of archived galleries in profile feeds ([50cb27f](https://gitlab.com/IMXEren/mix-patches/commit/50cb27fa3cecf4b21c1b39611ef5764aebb23c94))
* **reddit-sync:** load subreddit About reliably ([d88e2ed](https://gitlab.com/IMXEren/mix-patches/commit/d88e2ed098ac44af5a0946d16d7c4655488fdfbb))
* **reddit-sync:** load the remaining comments of large threads ([2eaf754](https://gitlab.com/IMXEren/mix-patches/commit/2eaf7541bd3a501590de51c728ced63e39bf0fde))
* **reddit-sync:** load the web transport from a page Reddit's edge accepts ([d4ac8b4](https://gitlab.com/IMXEren/mix-patches/commit/d4ac8b4ae60b821e46555aaa80598b5584190221))
* **reddit-sync:** offer Restore comment for Reddit-removed comments ([c648991](https://gitlab.com/IMXEren/mix-patches/commit/c64899147eea2a878ea77c43e952afa932be5b17))
* **reddit-sync:** open GIFs with a stray byte between frames ([b5e465b](https://gitlab.com/IMXEren/mix-patches/commit/b5e465b3bd38cfbbff6f93f1e194f7dd76d59b75))
* **reddit-sync:** open threads the API redirects to a subreddit search ([0cb71b4](https://gitlab.com/IMXEren/mix-patches/commit/0cb71b4cd34b937d00591310017afb23334b3551))
* **reddit-sync:** open titled Imgur album links ([062b21f](https://gitlab.com/IMXEren/mix-patches/commit/062b21f465e3ac7d24ef763b73e2a8fcfd050db9))
* **reddit-sync:** post notifications on Android 7 and older ([c6da4f0](https://gitlab.com/IMXEren/mix-patches/commit/c6da4f03d3475d0d092132ba4cd80894efe44509))
* **reddit-sync:** preserve full-resolution Giphy inline previews ([dcde818](https://gitlab.com/IMXEren/mix-patches/commit/dcde81888ec6aefa4746da7f17b8439a11553cb4))
* **reddit-sync:** preserve reply draft on back gesture ([dd81a5d](https://gitlab.com/IMXEren/mix-patches/commit/dd81a5d42f6799724e84c2143da793275c7119de))
* **reddit-sync:** redraw inline videos when the window regains focus ([1d066bf](https://gitlab.com/IMXEren/mix-patches/commit/1d066bf99c2bc4c658a3469e39439615ffcb2faa))
* **reddit-sync:** replace the remaining Android 7+ API calls ([6f86be4](https://gitlab.com/IMXEren/mix-patches/commit/6f86be429d18626dc4cd0cce4cb7bebe20900db0))
* **reddit-sync:** require encodable Redgifs scratch registers ([89683ea](https://gitlab.com/IMXEren/mix-patches/commit/89683eada9e663df25f5080636c46a12e8406a4f))
* **reddit-sync:** resolve patch targets instead of naming them ([edf1c47](https://gitlab.com/IMXEren/mix-patches/commit/edf1c47e130d7475ac1cf7c4d8665627aaa54501))
* **reddit-sync:** restore account session on client ID revert ([7229432](https://gitlab.com/IMXEren/mix-patches/commit/722943279327b01fc517b1d6141fbdd3c615b031))
* **reddit-sync:** restore load-more comments and skip filtered archive lookups ([6b9e556](https://gitlab.com/IMXEren/mix-patches/commit/6b9e556d37f91be39de897c1737e1401ce7dbd8d))
* **reddit-sync:** restore removed posts in subreddit feeds ([36ad4f3](https://gitlab.com/IMXEren/mix-patches/commit/36ad4f39b637811457b7521704af199b6613c9dd))
* **reddit-sync:** retry profiles when Arctic Shift is busy ([e65b70e](https://gitlab.com/IMXEren/mix-patches/commit/e65b70e1db9033345207d2f62d8ed56cfc14c73c))
* **reddit-sync:** run the settings screens' resume hooks ([5573ea9](https://gitlab.com/IMXEren/mix-patches/commit/5573ea95ed9e42a07b3f0b1e9d73542d11d7a55a))
* **reddit-sync:** save client changes and reset refresh session ([b761706](https://gitlab.com/IMXEren/mix-patches/commit/b761706a32b300248d526081e90f019c17c99861))
* **reddit-sync:** scope profile tokens to OAuth client ([0c6c5a4](https://gitlab.com/IMXEren/mix-patches/commit/0c6c5a45d6990f690dea09e90f407da3470ad20e))
* **reddit-sync:** show the web session notice as a toast when notifications are blocked ([b003e61](https://gitlab.com/IMXEren/mix-patches/commit/b003e61cdad6adcae860167d9f79335ee9cf3b9e))
* **reddit-sync:** stop inline video previews drawing outside their row ([6e51181](https://gitlab.com/IMXEren/mix-patches/commit/6e5118141035321b88df2501dbd99e4d7a74cd35))
* **reddit-sync:** theme spoof settings save icon ([85e7cf5](https://gitlab.com/IMXEren/mix-patches/commit/85e7cf52e7fc24e88316b3572f5562963dce6488))
* **reddit-sync:** update `Spoof client` description ([82cf99c](https://gitlab.com/IMXEren/mix-patches/commit/82cf99c3a1a234698bceed1920bd0d84778cf74e))
* **redgifs:** request the token over the API request's connection ([6b8de83](https://gitlab.com/IMXEren/mix-patches/commit/6b8de83e7de1fcd0336f4d3ea0ab70981d8e5246))
* **resources:** locate APK certificate without walking staged files ([980f0f3](https://gitlab.com/IMXEren/mix-patches/commit/980f0f3b10b63acdfd031337d03cbf3a98f52a5c))
* **sync:** isolate Reddit web sessions by account ([022746c](https://gitlab.com/IMXEren/mix-patches/commit/022746ce32d82e4c2ddaef49f76714e09124c415))
* **sync:** keep profile pictures in load-more comments ([205676c](https://gitlab.com/IMXEren/mix-patches/commit/205676c857f04cb086af27bfc9a0c95b0bb1cc5c))
* **sync:** recover gallery images with missing sources ([601113a](https://gitlab.com/IMXEren/mix-patches/commit/601113a483cc44ed37bb183c96d50dad7a70eeaf))
* **sync:** renew the website token on every session check ([10817d9](https://gitlab.com/IMXEren/mix-patches/commit/10817d90a368cb9de73408cb3a747136726c115a))
* **sync:** show wide inline images whole and keep their size on rebuild ([cc7e9cc](https://gitlab.com/IMXEren/mix-patches/commit/cc7e9ccdbb5e0cd88991490d59c6f916e25ee142))

### ✨ New Features

* add Disable Play Store updates ([129944b](https://gitlab.com/IMXEren/mix-patches/commit/129944bdbb3f200a5d32587a6a3f1d7092d4aad3))
* **reddit-sync:** add a Diagnostics patch ([233ed9a](https://gitlab.com/IMXEren/mix-patches/commit/233ed9aa91505f3e415e9141c16122132540c84e))
* **reddit-sync:** add a diagnostics recorder ([330d784](https://gitlab.com/IMXEren/mix-patches/commit/330d784f1a86594cfa9d439a79afb13fd79e6dff))
* **reddit-sync:** add account-safe web session fallback ([669c21e](https://gitlab.com/IMXEren/mix-patches/commit/669c21e687888537fc7be3624628d67b4f5624ec))
* **reddit-sync:** add Clone app ([2e505b2](https://gitlab.com/IMXEren/mix-patches/commit/2e505b26463865230b73e2589be6674ce0171471))
* **reddit-sync:** add custom fonts ([9e27354](https://gitlab.com/IMXEren/mix-patches/commit/9e27354976ba7e14d43a81134dae5ecbc0d69a5d))
* **reddit-sync:** add Reddit chat ([8a6f05d](https://gitlab.com/IMXEren/mix-patches/commit/8a6f05dfccb11179dbe9e366a8bf9cd743550654))
* **reddit-sync:** add translation without Sync Ultra and auto-translate ([28f979d](https://gitlab.com/IMXEren/mix-patches/commit/28f979daf734e585864d5bc7a98185070192ff41))
* **reddit-sync:** add whole-word, regex and loose keyword filter matching ([965821e](https://gitlab.com/IMXEren/mix-patches/commit/965821e70d8b73659d73fb5be2c05510ff03191d))
* **reddit-sync:** cache archive responses and pace Wayback lookups ([193b32e](https://gitlab.com/IMXEren/mix-patches/commit/193b32e0127c73afac3447581e7bff6b485d5ceb))
* **reddit-sync:** choose Reddit video quality in viewer ([4f3234f](https://gitlab.com/IMXEren/mix-patches/commit/4f3234f833cea76dc24f0180d845ad423b057e50))
* **reddit-sync:** configure OAuth client in settings ([19c8528](https://gitlab.com/IMXEren/mix-patches/commit/19c85284cd17fa2631c5d6441cbc5baf348129db))
* **reddit-sync:** default Spoof client to RedReader identity ([433082e](https://gitlab.com/IMXEren/mix-patches/commit/433082e02134def8ddeb287d90449473add024f1))
* **reddit-sync:** enable predictive back navigation ([b51a7bc](https://gitlab.com/IMXEren/mix-patches/commit/b51a7bcfca9afe1638f4e9044160c5ad8eed3c3d))
* **reddit-sync:** expose native media-cache clearing ([4df34d8](https://gitlab.com/IMXEren/mix-patches/commit/4df34d89fa7f377dbee47cfa7ac37ba8adfefc31))
* **reddit-sync:** fill empty subreddit About and Wiki ([85adffb](https://gitlab.com/IMXEren/mix-patches/commit/85adffbeb4443fd3f21b027b91830fd8e93cfec0))
* **reddit-sync:** include Morphe preferences in Sync backups ([9d7c665](https://gitlab.com/IMXEren/mix-patches/commit/9d7c665ac03a253e16374861484c5c8ef2bd604a))
* **reddit-sync:** leave out restored posts with nothing left ([77122da](https://gitlab.com/IMXEren/mix-patches/commit/77122da04e7efe78d6648db29bac6b76eda35923))
* **reddit-sync:** manage each account's website session ([cc914ab](https://gitlab.com/IMXEren/mix-patches/commit/cc914abf2045fa00c145adce07cd801e61c0e483))
* **reddit-sync:** open WebP and query-string image links natively ([2fe28c5](https://gitlab.com/IMXEren/mix-patches/commit/2fe28c53d44774b578296588867ae5709649069e))
* **reddit-sync:** port humzakh Sync patches ([6d165f4](https://gitlab.com/IMXEren/mix-patches/commit/6d165f4bd428863703b9f9f119051fdfa45f58f8))
* **reddit-sync:** port wchill Sync patches ([f24dc07](https://gitlab.com/IMXEren/mix-patches/commit/f24dc073ec9a437f4633f2b1754c2751e971021c))
* **reddit-sync:** recover webpage previews after proxy failures ([24dea2a](https://gitlab.com/IMXEren/mix-patches/commit/24dea2ad9c6c283a36714fa0a5fc12e635f26e6c))
* **reddit-sync:** render comment images and Giphy inline ([edbcbab](https://gitlab.com/IMXEren/mix-patches/commit/edbcbabe532ee5f704d3ab2292aebf981d16ae25))
* **reddit-sync:** restore archived media and preserve removal provenance ([37fd308](https://gitlab.com/IMXEren/mix-patches/commit/37fd308450d6f3b6ec410dd7ae018c726eae8bbe))
* **reddit-sync:** restore content and unhide profile feeds ([7db073b](https://gitlab.com/IMXEren/mix-patches/commit/7db073be1138f3ff5eb969de97e26f0eaa46c1f7))
* **reddit-sync:** restore deleted authors and filter removed comments ([fdea035](https://gitlab.com/IMXEren/mix-patches/commit/fdea035bd8c15adae902dac26530a578d21f130b))
* **reddit-sync:** rework inline media ([63c530a](https://gitlab.com/IMXEren/mix-patches/commit/63c530a35086a185580ea58e38b1d376a27729b7))
* **reddit-sync:** scope Morphe Settings reset recursively ([e8ee6db](https://gitlab.com/IMXEren/mix-patches/commit/e8ee6dbfe8f917bc576c0feb1be55a5ea9000f99))
* **reddit-sync:** show subreddit weekly stats and highlights ([69575b0](https://gitlab.com/IMXEren/mix-patches/commit/69575b0dffdc37654a94f3c7a30aa7ee6649ae95))
* **reddit-sync:** strip dead media from archived posts ([39d57be](https://gitlab.com/IMXEren/mix-patches/commit/39d57befaa95e5dd9e7bdd2793d65e0eadeb733b))
* **reddit-sync:** support inline GIF and Reddit video playback ([9eaf57e](https://gitlab.com/IMXEren/mix-patches/commit/9eaf57eb870873d47d554f608b021a919fcce334))
* **reddit-sync:** toggle custom feeds in Morphe Settings ([f87a0e9](https://gitlab.com/IMXEren/mix-patches/commit/f87a0e96e464c6274643d9ed0e16b898c86e4376))
* **reddit-sync:** upload media to Reddit ([654242a](https://gitlab.com/IMXEren/mix-patches/commit/654242a67e436ac7e0b9d33db2072148b71f6cba))
* **sync:** add animated profile pictures ([ff06048](https://gitlab.com/IMXEren/mix-patches/commit/ff06048a64520ab88aaca7c2387af11f024d64ee))
* **sync:** add Don't auto-translate languages ([d182038](https://gitlab.com/IMXEren/mix-patches/commit/d18203822212bc65759811e2f424e8048539d40b))
* **sync:** add profile pictures to restored content ([775a02c](https://gitlab.com/IMXEren/mix-patches/commit/775a02c7f3910c91810245de16a58c58f711ace3))
* **sync:** translate posts and comments in place from their menus ([9dea45e](https://gitlab.com/IMXEren/mix-patches/commit/9dea45e67695e14a836977ef5d1590aab3493880))

### 🚀 Updated App Support

* **railone:** target version `2.1.79` ([66c4b16](https://gitlab.com/IMXEren/mix-patches/commit/66c4b166ad87b0416f0c03980611603ac520108a))

### 🔧 Improvements

* **reddit-sync:** keep archived captures and files on the device ([154d419](https://gitlab.com/IMXEren/mix-patches/commit/154d419e53d2804edcc49baedcc1f8a82679efd7))

## [2.0.0-dev.21](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.20...v2.0.0-dev.21) (2026-12-05)

### 🐛 Bug Fixes

* **reddit-sync:** post notifications on Android 7 and older ([c6da4f0](https://gitlab.com/IMXEren/mix-patches/commit/c6da4f03d3475d0d092132ba4cd80894efe44509))
* **reddit-sync:** replace the remaining Android 7+ API calls ([6f86be4](https://gitlab.com/IMXEren/mix-patches/commit/6f86be429d18626dc4cd0cce4cb7bebe20900db0))

## [2.0.0-dev.20](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.19...v2.0.0-dev.20) (2026-12-05)

### 🐛 Bug Fixes

* **reddit-sync:** avoid APIs missing on Android 6 ([f3a3221](https://gitlab.com/IMXEren/mix-patches/commit/f3a3221758796aa61757267fd3bf975b3135848a))
* **reddit-sync:** retry profiles when Arctic Shift is busy ([e65b70e](https://gitlab.com/IMXEren/mix-patches/commit/e65b70e1db9033345207d2f62d8ed56cfc14c73c))
* **reddit-sync:** run the settings screens' resume hooks ([5573ea9](https://gitlab.com/IMXEren/mix-patches/commit/5573ea95ed9e42a07b3f0b1e9d73542d11d7a55a))

### ✨ New Features

* add Disable Play Store updates ([129944b](https://gitlab.com/IMXEren/mix-patches/commit/129944bdbb3f200a5d32587a6a3f1d7092d4aad3))
* **reddit-sync:** add Clone app ([2e505b2](https://gitlab.com/IMXEren/mix-patches/commit/2e505b26463865230b73e2589be6674ce0171471))
* **reddit-sync:** add custom fonts ([9e27354](https://gitlab.com/IMXEren/mix-patches/commit/9e27354976ba7e14d43a81134dae5ecbc0d69a5d))
* **reddit-sync:** add Reddit chat ([8a6f05d](https://gitlab.com/IMXEren/mix-patches/commit/8a6f05dfccb11179dbe9e366a8bf9cd743550654))
* **reddit-sync:** leave out restored posts with nothing left ([77122da](https://gitlab.com/IMXEren/mix-patches/commit/77122da04e7efe78d6648db29bac6b76eda35923))
* **reddit-sync:** strip dead media from archived posts ([39d57be](https://gitlab.com/IMXEren/mix-patches/commit/39d57befaa95e5dd9e7bdd2793d65e0eadeb733b))

## [2.0.0-dev.19](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.18...v2.0.0-dev.19) (2026-12-02)

## [2.0.0-dev.18](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.17...v2.0.0-dev.18) (2026-12-02)

### 🐛 Bug Fixes

* **redgifs:** request the token over the API request's connection ([6b8de83](https://gitlab.com/IMXEren/mix-patches/commit/6b8de83e7de1fcd0336f4d3ea0ab70981d8e5246))
* **sync:** keep profile pictures in load-more comments ([205676c](https://gitlab.com/IMXEren/mix-patches/commit/205676c857f04cb086af27bfc9a0c95b0bb1cc5c))
* **sync:** show wide inline images whole and keep their size on rebuild ([cc7e9cc](https://gitlab.com/IMXEren/mix-patches/commit/cc7e9ccdbb5e0cd88991490d59c6f916e25ee142))

### ✨ New Features

* **sync:** add animated profile pictures ([ff06048](https://gitlab.com/IMXEren/mix-patches/commit/ff06048a64520ab88aaca7c2387af11f024d64ee))
* **sync:** add profile pictures to restored content ([775a02c](https://gitlab.com/IMXEren/mix-patches/commit/775a02c7f3910c91810245de16a58c58f711ace3))
* **sync:** translate posts and comments in place from their menus ([9dea45e](https://gitlab.com/IMXEren/mix-patches/commit/9dea45e67695e14a836977ef5d1590aab3493880))

## [2.0.0-dev.17](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.16...v2.0.0-dev.17) (2026-11-30)

## [2.0.0-dev.16](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.15...v2.0.0-dev.16) (2026-11-29)

### 🐛 Bug Fixes

* **sync:** renew the website token on every session check ([10817d9](https://gitlab.com/IMXEren/mix-patches/commit/10817d90a368cb9de73408cb3a747136726c115a))

### ✨ New Features

* **sync:** add Don't auto-translate languages ([d182038](https://gitlab.com/IMXEren/mix-patches/commit/d18203822212bc65759811e2f424e8048539d40b))

## [2.0.0-dev.15](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.14...v2.0.0-dev.15) (2026-11-25)

### 🐛 Bug Fixes

* **reddit-sync:** keep the media of archived galleries in profile feeds ([50cb27f](https://gitlab.com/IMXEren/mix-patches/commit/50cb27fa3cecf4b21c1b39611ef5764aebb23c94))

### ✨ New Features

* **reddit-sync:** add translation without Sync Ultra and auto-translate ([28f979d](https://gitlab.com/IMXEren/mix-patches/commit/28f979daf734e585864d5bc7a98185070192ff41))
* **reddit-sync:** add whole-word, regex and loose keyword filter matching ([965821e](https://gitlab.com/IMXEren/mix-patches/commit/965821e70d8b73659d73fb5be2c05510ff03191d))

## [2.0.0-dev.14](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.13...v2.0.0-dev.14) (2026-11-22)

### 🐛 Bug Fixes

* **reddit-sync:** preserve reply draft on back gesture ([dd81a5d](https://gitlab.com/IMXEren/mix-patches/commit/dd81a5d42f6799724e84c2143da793275c7119de))

## [2.0.0-dev.13](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.12...v2.0.0-dev.13) (2026-11-22)

### 🐛 Bug Fixes

* **deps:** update dependency com.google.code.gson:gson to v2.15.0 ([2a0efde](https://gitlab.com/IMXEren/mix-patches/commit/2a0efde9091d22c996a5150fc527713ff1832d6f))

## [2.0.0-dev.12](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.11...v2.0.0-dev.12) (2026-11-13)

### 🐛 Bug Fixes

* **reddit-sync:** show the web session notice as a toast when notifications are blocked ([b003e61](https://gitlab.com/IMXEren/mix-patches/commit/b003e61cdad6adcae860167d9f79335ee9cf3b9e))

## [2.0.0-dev.11](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.10...v2.0.0-dev.11) (2026-11-12)

### 🐛 Bug Fixes

* **reddit-sync:** open threads the API redirects to a subreddit search ([0cb71b4](https://gitlab.com/IMXEren/mix-patches/commit/0cb71b4cd34b937d00591310017afb23334b3551))

## [2.0.0-dev.10](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.9...v2.0.0-dev.10) (2026-11-12)

### 🐛 Bug Fixes

* **reddit-sync:** close a sliding drawer on back ([5137053](https://gitlab.com/IMXEren/mix-patches/commit/513705317c22093459945a6fc760148628dcae18))
* **reddit-sync:** handle main screen back under predictive back ([59a527a](https://gitlab.com/IMXEren/mix-patches/commit/59a527a9a1f32fa3f6dc47ecad2b8c80136aad07))
* **reddit-sync:** handle share links restored without a link ([985e5df](https://gitlab.com/IMXEren/mix-patches/commit/985e5df2eba9eba80c9601e73525303d215be50d))
* **reddit-sync:** load subreddit About reliably ([d88e2ed](https://gitlab.com/IMXEren/mix-patches/commit/d88e2ed098ac44af5a0946d16d7c4655488fdfbb))
* **reddit-sync:** open GIFs with a stray byte between frames ([b5e465b](https://gitlab.com/IMXEren/mix-patches/commit/b5e465b3bd38cfbbff6f93f1e194f7dd76d59b75))
* **reddit-sync:** open titled Imgur album links ([062b21f](https://gitlab.com/IMXEren/mix-patches/commit/062b21f465e3ac7d24ef763b73e2a8fcfd050db9))

### ✨ New Features

* **reddit-sync:** add a Diagnostics patch ([233ed9a](https://gitlab.com/IMXEren/mix-patches/commit/233ed9aa91505f3e415e9141c16122132540c84e))
* **reddit-sync:** add a diagnostics recorder ([330d784](https://gitlab.com/IMXEren/mix-patches/commit/330d784f1a86594cfa9d439a79afb13fd79e6dff))
* **reddit-sync:** manage each account's website session ([cc914ab](https://gitlab.com/IMXEren/mix-patches/commit/cc914abf2045fa00c145adce07cd801e61c0e483))
* **reddit-sync:** open WebP and query-string image links natively ([2fe28c5](https://gitlab.com/IMXEren/mix-patches/commit/2fe28c53d44774b578296588867ae5709649069e))
* **reddit-sync:** restore deleted authors and filter removed comments ([fdea035](https://gitlab.com/IMXEren/mix-patches/commit/fdea035bd8c15adae902dac26530a578d21f130b))
* **reddit-sync:** rework inline media ([63c530a](https://gitlab.com/IMXEren/mix-patches/commit/63c530a35086a185580ea58e38b1d376a27729b7))

### 🔧 Improvements

* **reddit-sync:** keep archived captures and files on the device ([154d419](https://gitlab.com/IMXEren/mix-patches/commit/154d419e53d2804edcc49baedcc1f8a82679efd7))

## [2.0.0-dev.9](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.8...v2.0.0-dev.9) (2026-11-07)

### 🐛 Bug Fixes

* **reddit-sync:** always show a post on its own page ([866181b](https://gitlab.com/IMXEren/mix-patches/commit/866181b3dfc4a690cd097001b015771feeeff029))
* **reddit-sync:** load the remaining comments of large threads ([2eaf754](https://gitlab.com/IMXEren/mix-patches/commit/2eaf7541bd3a501590de51c728ced63e39bf0fde))
* **reddit-sync:** restore load-more comments and skip filtered archive lookups ([6b9e556](https://gitlab.com/IMXEren/mix-patches/commit/6b9e556d37f91be39de897c1737e1401ce7dbd8d))
* **reddit-sync:** restore removed posts in subreddit feeds ([36ad4f3](https://gitlab.com/IMXEren/mix-patches/commit/36ad4f39b637811457b7521704af199b6613c9dd))

### ✨ New Features

* **reddit-sync:** fill empty subreddit About and Wiki ([85adffb](https://gitlab.com/IMXEren/mix-patches/commit/85adffbeb4443fd3f21b027b91830fd8e93cfec0))
* **reddit-sync:** show subreddit weekly stats and highlights ([69575b0](https://gitlab.com/IMXEren/mix-patches/commit/69575b0dffdc37654a94f3c7a30aa7ee6649ae95))

## [2.0.0-dev.8](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.7...v2.0.0-dev.8) (2026-11-07)

### ✨ New Features

* **reddit-sync:** toggle custom feeds in Morphe Settings ([f87a0e9](https://gitlab.com/IMXEren/mix-patches/commit/f87a0e96e464c6274643d9ed0e16b898c86e4376))

## [2.0.0-dev.7](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.6...v2.0.0-dev.7) (2026-11-06)

### 🐛 Bug Fixes

* **reddit-sync:** keep capped comment video previews at their aspect ratio ([5a14fb2](https://gitlab.com/IMXEren/mix-patches/commit/5a14fb299cf5e87d4ab4d2db2308822404215a43))
* **reddit-sync:** keep each account's web session across failed logins and switches ([8cbcc58](https://gitlab.com/IMXEren/mix-patches/commit/8cbcc588069f4e74e62aa31bd0cd16535889f9af))
* **reddit-sync:** load the web transport from a page Reddit's edge accepts ([d4ac8b4](https://gitlab.com/IMXEren/mix-patches/commit/d4ac8b4ae60b821e46555aaa80598b5584190221))
* **reddit-sync:** redraw inline videos when the window regains focus ([1d066bf](https://gitlab.com/IMXEren/mix-patches/commit/1d066bf99c2bc4c658a3469e39439615ffcb2faa))

### ✨ New Features

* **reddit-sync:** upload media to Reddit ([654242a](https://gitlab.com/IMXEren/mix-patches/commit/654242a67e436ac7e0b9d33db2072148b71f6cba))

## [2.0.0-dev.6](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.5...v2.0.0-dev.6) (2026-11-04)

### 🐛 Bug Fixes

* **reddit-sync:** stop inline video previews drawing outside their row ([6e51181](https://gitlab.com/IMXEren/mix-patches/commit/6e5118141035321b88df2501dbd99e4d7a74cd35))

## [2.0.0-dev.5](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.4...v2.0.0-dev.5) (2026-11-04)

### 🐛 Bug Fixes

* **reddit-sync:** offer Restore comment for Reddit-removed comments ([c648991](https://gitlab.com/IMXEren/mix-patches/commit/c64899147eea2a878ea77c43e952afa932be5b17))

### ✨ New Features

* **reddit-sync:** choose Reddit video quality in viewer ([4f3234f](https://gitlab.com/IMXEren/mix-patches/commit/4f3234f833cea76dc24f0180d845ad423b057e50))
* **reddit-sync:** support inline GIF and Reddit video playback ([9eaf57e](https://gitlab.com/IMXEren/mix-patches/commit/9eaf57eb870873d47d554f608b021a919fcce334))

### 🚀 Updated App Support

* **railone:** target version `2.1.79` ([66c4b16](https://gitlab.com/IMXEren/mix-patches/commit/66c4b166ad87b0416f0c03980611603ac520108a))

## [2.0.0-dev.4](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.3...v2.0.0-dev.4) (2026-10-31)

### 🐛 Bug Fixes

* **sync:** recover gallery images with missing sources ([601113a](https://gitlab.com/IMXEren/mix-patches/commit/601113a483cc44ed37bb183c96d50dad7a70eeaf))

## [2.0.0-dev.3](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.2...v2.0.0-dev.3) (2026-10-31)

### 🐛 Bug Fixes

* **sync:** isolate Reddit web sessions by account ([022746c](https://gitlab.com/IMXEren/mix-patches/commit/022746ce32d82e4c2ddaef49f76714e09124c415))

## [2.0.0-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v2.0.0-dev.1...v2.0.0-dev.2) (2026-10-31)

### ✨ New Features

* **reddit-sync:** add account-safe web session fallback ([669c21e](https://gitlab.com/IMXEren/mix-patches/commit/669c21e687888537fc7be3624628d67b4f5624ec))
* **reddit-sync:** enable predictive back navigation ([b51a7bc](https://gitlab.com/IMXEren/mix-patches/commit/b51a7bcfca9afe1638f4e9044160c5ad8eed3c3d))

## [2.0.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.15...v2.0.0-dev.1) (2026-10-30)

### ⚠ BREAKING CHANGES

* **morphe:** Morphe patch bundles require the v2 patcher toolchain. This requirement was introduced in 0267050dd without a breaking-change footer.

* **morphe:** upgrade patcher and patches library to 2.1.0 ([12e18ed](https://gitlab.com/IMXEren/mix-patches/commit/12e18ed5c30178c0e0a8d0ddadafa47c55784c1c))

## [1.9.0-dev.15](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.14...v1.9.0-dev.15) (2026-10-30)

### 🐛 Bug Fixes

* **reddit-sync:** emulate blocked /api/info post lookups ([deb1c1a](https://gitlab.com/IMXEren/mix-patches/commit/deb1c1af5d87804dd3d0c760c3b238541dbb2e99))

## [1.9.0-dev.14](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.13...v1.9.0-dev.14) (2026-10-30)

### 🐛 Bug Fixes

* **deps:** update dependency org.jsoup:jsoup to v1.23.2 [security] ([96da385](https://gitlab.com/IMXEren/mix-patches/commit/96da38548a5f0299f2de88f8cdeadac7fc9489b4))

## [1.9.0-dev.13](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.12...v1.9.0-dev.13) (2026-10-27)

### 🐛 Bug Fixes

* **reddit-sync:** preserve full-resolution Giphy inline previews ([dcde818](https://gitlab.com/IMXEren/mix-patches/commit/dcde81888ec6aefa4746da7f17b8439a11553cb4))

## [1.9.0-dev.12](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.11...v1.9.0-dev.12) (2026-10-27)

### 🐛 Bug Fixes

* **readme:** group generated patches by form factor ([3305e89](https://gitlab.com/IMXEren/mix-patches/commit/3305e89837efacf93704af2bb385aa51a61c8be4))

### ✨ New Features

* **reddit-sync:** include Morphe preferences in Sync backups ([9d7c665](https://gitlab.com/IMXEren/mix-patches/commit/9d7c665ac03a253e16374861484c5c8ef2bd604a))
* **reddit-sync:** scope Morphe Settings reset recursively ([e8ee6db](https://gitlab.com/IMXEren/mix-patches/commit/e8ee6dbfe8f917bc576c0feb1be55a5ea9000f99))

## [1.9.0-dev.11](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.10...v1.9.0-dev.11) (2026-10-27)

### 🐛 Bug Fixes

* **reddit-sync:** accept Reddit's "#_" fragment on OAuth redirect ([96b5721](https://gitlab.com/IMXEren/mix-patches/commit/96b57218b032da32eae67da94c7d3f62e2e5504b))

## [1.9.0-dev.10](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.9...v1.9.0-dev.10) (2026-10-27)

### 🐛 Bug Fixes

* **reddit-sync:** buffer archived profile feeds and reconcile missing items ([0d35961](https://gitlab.com/IMXEren/mix-patches/commit/0d35961d3130137b10566ee96801faba2bc68aa8))

### ✨ New Features

* **reddit-sync:** cache archive responses and pace Wayback lookups ([193b32e](https://gitlab.com/IMXEren/mix-patches/commit/193b32e0127c73afac3447581e7bff6b485d5ceb))
* **reddit-sync:** expose native media-cache clearing ([4df34d8](https://gitlab.com/IMXEren/mix-patches/commit/4df34d89fa7f377dbee47cfa7ac37ba8adfefc31))
* **reddit-sync:** recover webpage previews after proxy failures ([24dea2a](https://gitlab.com/IMXEren/mix-patches/commit/24dea2ad9c6c283a36714fa0a5fc12e635f26e6c))
* **reddit-sync:** render comment images and Giphy inline ([edbcbab](https://gitlab.com/IMXEren/mix-patches/commit/edbcbabe532ee5f704d3ab2292aebf981d16ae25))
* **reddit-sync:** restore archived media and preserve removal provenance ([37fd308](https://gitlab.com/IMXEren/mix-patches/commit/37fd308450d6f3b6ec410dd7ae018c726eae8bbe))

## [1.9.0-dev.9](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.8...v1.9.0-dev.9) (2026-10-24)

### 🐛 Bug Fixes

* **reddit-sync:** anchor fingerprints on app structure ([920667b](https://gitlab.com/IMXEren/mix-patches/commit/920667ba24540a3d46cccda8e790a69a49c158c1))
* **reddit-sync:** resolve patch targets instead of naming them ([edf1c47](https://gitlab.com/IMXEren/mix-patches/commit/edf1c47e130d7475ac1cf7c4d8665627aaa54501))

## [1.9.0-dev.8](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.7...v1.9.0-dev.8) (2026-10-24)

### ✨ New Features

* **reddit-sync:** port humzakh Sync patches ([6d165f4](https://gitlab.com/IMXEren/mix-patches/commit/6d165f4bd428863703b9f9f119051fdfa45f58f8))
* **reddit-sync:** port wchill Sync patches ([f24dc07](https://gitlab.com/IMXEren/mix-patches/commit/f24dc073ec9a437f4633f2b1754c2751e971021c))
* **reddit-sync:** restore content and unhide profile feeds ([7db073b](https://gitlab.com/IMXEren/mix-patches/commit/7db073be1138f3ff5eb969de97e26f0eaa46c1f7))

## [1.9.0-dev.7](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.6...v1.9.0-dev.7) (2026-10-24)

### 🐛 Bug Fixes

* **reddit-sync:** restore account session on client ID revert ([7229432](https://gitlab.com/IMXEren/mix-patches/commit/722943279327b01fc517b1d6141fbdd3c615b031))

## [1.9.0-dev.6](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.5...v1.9.0-dev.6) (2026-10-24)

### 🐛 Bug Fixes

* **reddit-sync:** require encodable Redgifs scratch registers ([89683ea](https://gitlab.com/IMXEren/mix-patches/commit/89683eada9e663df25f5080636c46a12e8406a4f))
* **resources:** locate APK certificate without walking staged files ([980f0f3](https://gitlab.com/IMXEren/mix-patches/commit/980f0f3b10b63acdfd031337d03cbf3a98f52a5c))

### ✨ New Features

* **reddit-sync:** default Spoof client to RedReader identity ([433082e](https://gitlab.com/IMXEren/mix-patches/commit/433082e02134def8ddeb287d90449473add024f1))

## [1.9.0-dev.5](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.4...v1.9.0-dev.5) (2026-10-23)

### 🐛 Bug Fixes

* **reddit-sync:** disambiguate validated fingerprints ([dfd52f5](https://gitlab.com/IMXEren/mix-patches/commit/dfd52f573f0f4d29cf923283a1a9c96659ab4cb2))

## [1.9.0-dev.4](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.3...v1.9.0-dev.4) (2026-10-23)

### 🐛 Bug Fixes

* **deps:** revert hiddenapibypass to 6.1 ([baffbac](https://gitlab.com/IMXEren/mix-patches/commit/baffbace9d93586e80010e548b41ed2d8e1e4f11))
* **deps:** update dependency com.squareup.okhttp3:okhttp to v5.5.1 ([1453ca2](https://gitlab.com/IMXEren/mix-patches/commit/1453ca25aa1f467667a7e4529df598daa92fc2ed))
* **deps:** update dependency org.lsposed.hiddenapibypass:hiddenapibypass to v6.2 ([dbf5e88](https://gitlab.com/IMXEren/mix-patches/commit/dbf5e882f35e06030deaab8c31a9cc0fa351ed0a))

## [1.9.0-dev.3](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.2...v1.9.0-dev.3) (2026-10-12)

### 🐛 Bug Fixes

* **reddit-sync:** update `Spoof client` description ([82cf99c](https://gitlab.com/IMXEren/mix-patches/commit/82cf99c3a1a234698bceed1920bd0d84778cf74e))

## [1.9.0-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v1.9.0-dev.1...v1.9.0-dev.2) (2026-10-12)

### 🐛 Bug Fixes

* **reddit-sync:** save client changes and reset refresh session ([b761706](https://gitlab.com/IMXEren/mix-patches/commit/b761706a32b300248d526081e90f019c17c99861))
* **reddit-sync:** theme spoof settings save icon ([85e7cf5](https://gitlab.com/IMXEren/mix-patches/commit/85e7cf52e7fc24e88316b3572f5562963dce6488))

## [1.9.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.8.0...v1.9.0-dev.1) (2026-10-12)

### 🐛 Bug Fixes

* **reddit-sync:** scope profile tokens to OAuth client ([0c6c5a4](https://gitlab.com/IMXEren/mix-patches/commit/0c6c5a45d6990f690dea09e90f407da3470ad20e))

### ✨ New Features

* **reddit-sync:** configure OAuth client in settings ([19c8528](https://gitlab.com/IMXEren/mix-patches/commit/19c85284cd17fa2631c5d6441cbc5baf348129db))

## [1.8.0](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.2...v1.8.0) (2026-10-07)

### ✨ New Features

* **reddit-sync:** restore deleted posts from Arctic Shift ([9c74db3](https://gitlab.com/IMXEren/mix-patches/commit/9c74db306124a4015739ee1b62068f19cb870150))
* **reddit-sync:** use a rounded archive badge ([539a1c8](https://gitlab.com/IMXEren/mix-patches/commit/539a1c856ffd8cf50f9b6ba6e93448c21fa6798d))

## [1.8.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.2...v1.8.0-dev.1) (2026-10-02)

### ✨ New Features

* **reddit-sync:** restore deleted posts from Arctic Shift ([9c74db3](https://gitlab.com/IMXEren/mix-patches/commit/9c74db306124a4015739ee1b62068f19cb870150))
* **reddit-sync:** use a rounded archive badge ([539a1c8](https://gitlab.com/IMXEren/mix-patches/commit/539a1c856ffd8cf50f9b6ba6e93448c21fa6798d))

## [1.7.2](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.1...v1.7.2) (2026-09-27)

### 🐛 Bug Fixes

* **deps:** update dependency androidx.annotation:annotation to v1.11.0 ([86b603d](https://gitlab.com/IMXEren/mix-patches/commit/86b603db27f31b29502099517773d13424753c1f))
* **reddit-sync:** prevent random response crash ([91c7458](https://gitlab.com/IMXEren/mix-patches/commit/91c745829ed5d087d83564bd4f4b0c2ce9fd6f10))

## [1.7.2-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.2-dev.1...v1.7.2-dev.2) (2026-09-27)

### 🐛 Bug Fixes

* **deps:** update dependency androidx.annotation:annotation to v1.11.0 ([86b603d](https://gitlab.com/IMXEren/mix-patches/commit/86b603db27f31b29502099517773d13424753c1f))

## [1.7.2-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.1...v1.7.2-dev.1) (2026-09-13)

### 🐛 Bug Fixes

* **reddit-sync:** prevent random response crash ([91c7458](https://gitlab.com/IMXEren/mix-patches/commit/91c745829ed5d087d83564bd4f4b0c2ce9fd6f10))

## [1.7.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.0...v1.7.1) (2026-09-11)

### 🔧 Improvements

* **reddit-sync:** fetch profile sources concurrently ([450efdb](https://gitlab.com/IMXEren/mix-patches/commit/450efdb197fca0c03ed0707ee7f09af6faba7eec))
* **reddit-sync:** reduce profile metadata lookups ([d8a7d64](https://gitlab.com/IMXEren/mix-patches/commit/d8a7d64ec5069e7167e4cbb628db4eaef863ad33))

## [1.7.1-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.0...v1.7.1-dev.1) (2026-09-11)

### 🔧 Improvements

* **reddit-sync:** fetch profile sources concurrently ([450efdb](https://gitlab.com/IMXEren/mix-patches/commit/450efdb197fca0c03ed0707ee7f09af6faba7eec))
* **reddit-sync:** reduce profile metadata lookups ([d8a7d64](https://gitlab.com/IMXEren/mix-patches/commit/d8a7d64ec5069e7167e4cbb628db4eaef863ad33))

## [1.7.0](https://gitlab.com/IMXEren/mix-patches/compare/v1.6.0...v1.7.0) (2026-09-08)

### 🐛 Bug Fixes

* **deps:** update dependency androidx.annotation:annotation to v1.10.0 ([b4dd46c](https://gitlab.com/IMXEren/mix-patches/commit/b4dd46c2600af00709e7583a5454223b965ebc8a))
* **reddit-sync:** apply sorting to other discussions ([201f1f1](https://gitlab.com/IMXEren/mix-patches/commit/201f1f18b47f774dbb54a106066fa61b5203a1eb))
* **reddit-sync:** avoid URL hook label collisions ([3c0fe7b](https://gitlab.com/IMXEren/mix-patches/commit/3c0fe7bc869e97cbe7a078c4536572c2c51afd21))

### ✨ New Features

* **clone:** add Clone app patch ([2807d71](https://gitlab.com/IMXEren/mix-patches/commit/2807d719f77670d5c01a453557c961feb03d55c1))
* **ipay-srilanka:** add device integrity bypass patch ([79491e7](https://gitlab.com/IMXEren/mix-patches/commit/79491e7d7c6272f04c87fc41490ff59a62d255cd))
* **native:** add MOV_ZERO opcode and returnZero helper for deterministic zero-return stubs ([ffecbbb](https://gitlab.com/IMXEren/mix-patches/commit/ffecbbbded097e241c4e47f86f9fb52a621091b6)), closes [#0](https://gitlab.com/IMXEren/mix-patches/issues/0)
* **pairip:** add Disable PairIP license check patch ([742aa25](https://gitlab.com/IMXEren/mix-patches/commit/742aa2520c13c1f32b3b51c9f622fc46b233d1b7))
* **reddit-sync:** mark Arctic Shift profile items ([fdb6e8c](https://gitlab.com/IMXEren/mix-patches/commit/fdb6e8cf27c55edcd5ecdd74b30afcb9e3b20124))
* **reddit-sync:** merge archived profile comments ([285d1bf](https://gitlab.com/IMXEren/mix-patches/commit/285d1bfac03e1b35607f21aa18403925d7dc1b52))
* **reddit-sync:** merge native and archive profile feeds ([1c197d4](https://gitlab.com/IMXEren/mix-patches/commit/1c197d411b19fd2ee5096c7d7374fd0f763111a9))

### 🚀 Updated App Support

* **trakt:** add support for `3.19.0` ([4a725ef](https://gitlab.com/IMXEren/mix-patches/commit/4a725efa881f3bf3a93b5a126c44b15afadab449))

## [1.7.0-dev.5](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.0-dev.4...v1.7.0-dev.5) (2026-09-08)

### ✨ New Features

* **reddit-sync:** mark Arctic Shift profile items ([fdb6e8c](https://gitlab.com/IMXEren/mix-patches/commit/fdb6e8cf27c55edcd5ecdd74b30afcb9e3b20124))
* **reddit-sync:** merge archived profile comments ([285d1bf](https://gitlab.com/IMXEren/mix-patches/commit/285d1bfac03e1b35607f21aa18403925d7dc1b52))

## [1.7.0-dev.4](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.0-dev.3...v1.7.0-dev.4) (2026-09-08)

### 🐛 Bug Fixes

* **reddit-sync:** avoid URL hook label collisions ([3c0fe7b](https://gitlab.com/IMXEren/mix-patches/commit/3c0fe7bc869e97cbe7a078c4536572c2c51afd21))

## [1.7.0-dev.3](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.0-dev.2...v1.7.0-dev.3) (2026-09-08)

### 🐛 Bug Fixes

* **reddit-sync:** apply sorting to other discussions ([201f1f1](https://gitlab.com/IMXEren/mix-patches/commit/201f1f18b47f774dbb54a106066fa61b5203a1eb))

### ✨ New Features

* **reddit-sync:** merge native and archive profile feeds ([1c197d4](https://gitlab.com/IMXEren/mix-patches/commit/1c197d411b19fd2ee5096c7d7374fd0f763111a9))

## [1.7.0-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v1.7.0-dev.1...v1.7.0-dev.2) (2026-09-02)

### 🚀 Updated App Support

* **trakt:** add support for `3.19.0` ([4a725ef](https://gitlab.com/IMXEren/mix-patches/commit/4a725efa881f3bf3a93b5a126c44b15afadab449))

## [1.7.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.6.1-dev.1...v1.7.0-dev.1) (2026-09-01)

### ✨ New Features

* **clone:** add Clone app patch ([2807d71](https://gitlab.com/IMXEren/mix-patches/commit/2807d719f77670d5c01a453557c961feb03d55c1))
* **ipay-srilanka:** add device integrity bypass patch ([79491e7](https://gitlab.com/IMXEren/mix-patches/commit/79491e7d7c6272f04c87fc41490ff59a62d255cd))
* **native:** add MOV_ZERO opcode and returnZero helper for deterministic zero-return stubs ([ffecbbb](https://gitlab.com/IMXEren/mix-patches/commit/ffecbbbded097e241c4e47f86f9fb52a621091b6)), closes [#0](https://gitlab.com/IMXEren/mix-patches/issues/0)
* **pairip:** add Disable PairIP license check patch ([742aa25](https://gitlab.com/IMXEren/mix-patches/commit/742aa2520c13c1f32b3b51c9f622fc46b233d1b7))

## [1.6.1-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.6.0...v1.6.1-dev.1) (2026-08-27)

### 🐛 Bug Fixes

* **deps:** update dependency androidx.annotation:annotation to v1.10.0 ([b4dd46c](https://gitlab.com/IMXEren/mix-patches/commit/b4dd46c2600af00709e7583a5454223b965ebc8a))

## [1.6.0](https://gitlab.com/IMXEren/mix-patches/compare/v1.5.0...v1.6.0) (2026-08-25)

### 🐛 Bug Fixes

* **deps:** update dependency com.squareup.okhttp3:okhttp to v5.5.0 ([665276e](https://gitlab.com/IMXEren/mix-patches/commit/665276ee766cc4b1e98ec1df2197666df2715e07))
* **gradle:** avoid extension resolution during IntelliJ sync ([6a5eca9](https://gitlab.com/IMXEren/mix-patches/commit/6a5eca91e1c837be6f2813d0a1446660c992f7a0))
* **redgifs:** canonicalize malformed media URLs ([9c353b0](https://gitlab.com/IMXEren/mix-patches/commit/9c353b09801031165055e63b31927e382cb3a868))
* **redgifs:** normalize extracted gif IDs ([7344a90](https://gitlab.com/IMXEren/mix-patches/commit/7344a9021184a45d6be327e963f0c864cb8ae6e5))
* **redgifs:** restore removed API flow and token recovery ([8acc1c9](https://gitlab.com/IMXEren/mix-patches/commit/8acc1c943085c08d1f5880c52197c3fab790551b))
* **redgifs:** support modified WebView calls ([606d539](https://gitlab.com/IMXEren/mix-patches/commit/606d539120456f5a351bed42f4e41387a8841453))

### ✨ New Features

* **redgifs:** fall back to WebView after playback failures ([af578da](https://gitlab.com/IMXEren/mix-patches/commit/af578dafb4fd34d0ba1e0ccec977829de441fc72))
* **Sync for reddit:** port `Fix Redgifs API` patch from wchill/patcheddit ([627d388](https://gitlab.com/IMXEren/mix-patches/commit/627d3881b6d6ec6d743e17295b31651bd8312537))

## [1.6.0-dev.3](https://gitlab.com/IMXEren/mix-patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-08-25)

### 🐛 Bug Fixes

* **deps:** update dependency com.squareup.okhttp3:okhttp to v5.5.0 ([665276e](https://gitlab.com/IMXEren/mix-patches/commit/665276ee766cc4b1e98ec1df2197666df2715e07))

## [1.6.0-dev.2](https://gitlab.com/IMXEren/mix-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-08-23)

### 🐛 Bug Fixes

* **redgifs:** support modified WebView calls ([606d539](https://gitlab.com/IMXEren/mix-patches/commit/606d539120456f5a351bed42f4e41387a8841453))

## [1.6.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.5.0...v1.6.0-dev.1) (2026-08-23)

### 🐛 Bug Fixes

* **gradle:** avoid extension resolution during IntelliJ sync ([6a5eca9](https://gitlab.com/IMXEren/mix-patches/commit/6a5eca91e1c837be6f2813d0a1446660c992f7a0))
* **redgifs:** canonicalize malformed media URLs ([9c353b0](https://gitlab.com/IMXEren/mix-patches/commit/9c353b09801031165055e63b31927e382cb3a868))
* **redgifs:** normalize extracted gif IDs ([7344a90](https://gitlab.com/IMXEren/mix-patches/commit/7344a9021184a45d6be327e963f0c864cb8ae6e5))
* **redgifs:** restore removed API flow and token recovery ([8acc1c9](https://gitlab.com/IMXEren/mix-patches/commit/8acc1c943085c08d1f5880c52197c3fab790551b))

### ✨ New Features

* **redgifs:** fall back to WebView after playback failures ([af578da](https://gitlab.com/IMXEren/mix-patches/commit/af578dafb4fd34d0ba1e0ccec977829de441fc72))
* **Sync for reddit:** port `Fix Redgifs API` patch from wchill/patcheddit ([627d388](https://gitlab.com/IMXEren/mix-patches/commit/627d3881b6d6ec6d743e17295b31651bd8312537))

## [1.5.0](https://gitlab.com/IMXEren/mix-patches/compare/v1.4.2...v1.5.0) (2026-08-19)

### 🐛 Bug Fixes

* **ci:** provision Android SDK for extension builds ([c13abcf](https://gitlab.com/IMXEren/mix-patches/commit/c13abcf7ba27afff65957c231f717349ee49ae40))
* **ci:** restrict release job to release branches ([64576ec](https://gitlab.com/IMXEren/mix-patches/commit/64576ec00bdbe4dcaa59dbe5635fa55fd91c1110))
* create release marker cross-platform ([5471e98](https://gitlab.com/IMXEren/mix-patches/commit/5471e985b94e43afe2d2ad0cac201c9d91dd2c76))

### ✨ New Features

* **firebase:** add certificate hash spoofing ([f3e5cfa](https://gitlab.com/IMXEren/mix-patches/commit/f3e5cfa11245c6e2ce41844ed8bf8a885004ecfc))
* **native:** add native library patching ([8c91a78](https://gitlab.com/IMXEren/mix-patches/commit/8c91a78708ccec772eab163c9983e63e80455395))
* **railone:** bypass developer option checks ([3399653](https://gitlab.com/IMXEren/mix-patches/commit/3399653c473745eafbd05f839fbb101751cf961e))
* **railone:** bypass signature verification ([d70c7a0](https://gitlab.com/IMXEren/mix-patches/commit/d70c7a03e2f9b9d3740e10dfbd8270966b58564e))
* **signature:** add package manager signature spoofing ([ecefa2a](https://gitlab.com/IMXEren/mix-patches/commit/ecefa2a08bc275ca874f5cbe67afd37d615cfa6f))

## [1.5.0-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.4.3-dev.1...v1.5.0-dev.1) (2026-08-19)

### 🐛 Bug Fixes

* **ci:** provision Android SDK for extension builds ([c13abcf](https://gitlab.com/IMXEren/mix-patches/commit/c13abcf7ba27afff65957c231f717349ee49ae40))
* create release marker cross-platform ([5471e98](https://gitlab.com/IMXEren/mix-patches/commit/5471e985b94e43afe2d2ad0cac201c9d91dd2c76))

### ✨ New Features

* **firebase:** add certificate hash spoofing ([f3e5cfa](https://gitlab.com/IMXEren/mix-patches/commit/f3e5cfa11245c6e2ce41844ed8bf8a885004ecfc))
* **native:** add native library patching ([8c91a78](https://gitlab.com/IMXEren/mix-patches/commit/8c91a78708ccec772eab163c9983e63e80455395))
* **railone:** bypass developer option checks ([3399653](https://gitlab.com/IMXEren/mix-patches/commit/3399653c473745eafbd05f839fbb101751cf961e))
* **railone:** bypass signature verification ([d70c7a0](https://gitlab.com/IMXEren/mix-patches/commit/d70c7a03e2f9b9d3740e10dfbd8270966b58564e))
* **signature:** add package manager signature spoofing ([ecefa2a](https://gitlab.com/IMXEren/mix-patches/commit/ecefa2a08bc275ca874f5cbe67afd37d615cfa6f))

## [1.4.3-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.4.2...v1.4.3-dev.1) (2026-08-18)

### 🐛 Bug Fixes

* **ci:** restrict release job to release branches ([64576ec](https://gitlab.com/IMXEren/mix-patches/commit/64576ec00bdbe4dcaa59dbe5635fa55fd91c1110))

## [1.4.2](https://gitlab.com/IMXEren/mix-patches/compare/v1.4.1...v1.4.2) (2026-08-18)

### 🐛 Bug Fixes

* **release:** use GitLab assets in patch bundle ([71af8f8](https://gitlab.com/IMXEren/mix-patches/commit/71af8f8c9a7fb3d41630161c4ea432447890596f))

## [1.4.2-dev.1](https://gitlab.com/IMXEren/mix-patches/compare/v1.4.1...v1.4.2-dev.1) (2026-08-18)

### 🐛 Bug Fixes

* **release:** use GitLab assets in patch bundle ([71af8f8](https://gitlab.com/IMXEren/mix-patches/commit/71af8f8c9a7fb3d41630161c4ea432447890596f))

## [1.4.1](https://github.com/IMXEren/mix-patches/compare/v1.4.0...v1.4.1) (2026-07-23)

### 🚀 Updated App Support

* morphe-patches-library to 1.5.1 ([55829a5](https://github.com/IMXEren/mix-patches/commit/55829a59f045bbb987b0863a7670563c3e010be0))

## [1.4.1-dev.1](https://github.com/IMXEren/mix-patches/compare/v1.4.0...v1.4.1-dev.1) (2026-07-23)

### 🚀 Updated App Support

* morphe-patches-library to 1.5.1 ([55829a5](https://github.com/IMXEren/mix-patches/commit/55829a59f045bbb987b0863a7670563c3e010be0))

## [1.4.0](https://github.com/IMXEren/mix-patches/compare/v1.3.0...v1.4.0) (2026-06-26)

### ✨ New Features

* **trakt:** add support for `3.13.0` ([66341a7](https://github.com/IMXEren/mix-patches/commit/66341a7652ca2dd9bf6c1e91d66c986b6e99a065))

## [1.4.0-dev.1](https://github.com/IMXEren/mix-patches/compare/v1.3.0...v1.4.0-dev.1) (2026-06-26)

### ✨ New Features

* **trakt:** add support for `3.13.0` ([66341a7](https://github.com/IMXEren/mix-patches/commit/66341a7652ca2dd9bf6c1e91d66c986b6e99a065))

## [1.3.0](https://github.com/IMXEren/mix-patches/compare/v1.2.0...v1.3.0) (2026-06-20)

### ✨ New Features

* **sync:** add Fix Other discussions patch ([ebd5e02](https://github.com/IMXEren/mix-patches/commit/ebd5e023d51c5d549fc80614f3704c648fff72e0))

## [1.3.0-dev.1](https://github.com/IMXEren/mix-patches/compare/v1.2.0...v1.3.0-dev.1) (2026-06-16)

### ✨ New Features

* **sync:** add Fix Other discussions patch ([ebd5e02](https://github.com/IMXEren/mix-patches/commit/ebd5e023d51c5d549fc80614f3704c648fff72e0))

# [1.2.0](https://github.com/IMXEren/mix-patches/compare/v1.1.0...v1.2.0) (2026-05-20)


### Features

* **trakt:** add support for `3.4.1` ([1f91f1b](https://github.com/IMXEren/mix-patches/commit/1f91f1b5f22f3fb1d9507e91fe81ab83c358fe98))

# [1.2.0-dev.1](https://github.com/IMXEren/mix-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-03-30)


### Features

* **trakt:** add support for `3.4.1` ([1f91f1b](https://github.com/IMXEren/mix-patches/commit/1f91f1b5f22f3fb1d9507e91fe81ab83c358fe98))

# [1.1.0](https://github.com/IMXEren/mix-patches/compare/v1.0.0...v1.1.0) (2026-03-26)


### Features

* update Morphe patcher to 1.2.0 ([20a2f98](https://github.com/IMXEren/mix-patches/commit/20a2f98e5b0c715c53599d867df857080964fb6d))

# [1.1.0-dev.1](https://github.com/IMXEren/mix-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-03-26)


### Features

* update Morphe patcher to 1.2.0 ([20a2f98](https://github.com/IMXEren/mix-patches/commit/20a2f98e5b0c715c53599d867df857080964fb6d))

# 1.0.0 (2026-01-18)


### Features

* **trakt:** add Unlock pro patch ([64af918](https://github.com/IMXEren/mix-patches/commit/64af918d36c364fe7f71c77d8170d1ded67afc97))
