## [2.2.0](https://github.com/likhsout/google-photonest/compare/v2.1.1...v2.2.0) (2026-12-31)

### ✨ New Features

* **Google Photos:** make Hybrid Mode the default and recommended backup storage profile ([#9](https://github.com/likhsout/google-photonest/issues/9)) ([7967243](https://github.com/likhsout/google-photonest/commit/7967243c59bb7188c0cf909cdc031e4cc13e5d4b))

## [2.1.1](https://github.com/likhsout/google-photonest/compare/v2.1.0...v2.1.1) (2026-12-31)

### 🐛 Bug Fixes

* **Google Photos:** make Backup Storage Profile choice dialog scrollable so action buttons are never clipped ([#8](https://github.com/likhsout/google-photonest/issues/8)) ([123d019](https://github.com/likhsout/google-photonest/commit/123d0198c32039a3973e3822862b87b113d1c909))

## [2.1.0](https://github.com/likhsout/google-photonest/compare/v2.0.0...v2.1.0) (2026-12-31)

### ✨ New Features

* **Google Photos:** expose dynamic Hybrid Storage Profile with Pixel 10 Pro XL AI ([#6](https://github.com/likhsout/google-photonest/issues/6)) ([#7](https://github.com/likhsout/google-photonest/issues/7)) ([b6e3f7c](https://github.com/likhsout/google-photonest/commit/b6e3f7cf909bccee3487f076664c7974f24ac167))

## [2.0.0](https://github.com/likhsout/google-photonest/compare/v1.10.0...v2.0.0) (2026-12-30)

### ⚠ BREAKING CHANGES

* **Google Photos:** Standalone patch names "Flag Snapshots & Diff",
"Comfort & Cleanup", and "Storage Rescue Planner" have been folded into
"Phenotype flag manager" and "Backup Health & Pipeline Ledger".

### ✨ New Features

* **Google Photos:** consolidate 22 patches into 19 ([4adb92e](https://github.com/likhsout/google-photonest/commit/4adb92ed545775084d48f3e3daef688d972961c7))

## [1.10.0](https://github.com/likhsout/google-photonest/compare/v1.9.0...v1.10.0) (2026-12-29)

### ✨ New Features

* **Google Photos:** add a Developer row to About and move settings export and import to Advanced ([57b97f7](https://github.com/likhsout/google-photonest/commit/57b97f720b1dca4b861cc5ddf83f8857197d4b43))
* **Google Photos:** redesign About section with hero card, copyable build info, quick links, and credits dialog ([2a75c48](https://github.com/likhsout/google-photonest/commit/2a75c4829424374234a60a170daa22a18267d3e5))

### 🐛 Bug Fixes

* **Google Photos:** add missing ClipData and ClipboardManager imports ([cf2d600](https://github.com/likhsout/google-photonest/commit/cf2d6004122a352abd73bb955e02236649086eb7))
* **Google Photos:** polish About hero alignment, single-line version pill, and distinct icons ([681575b](https://github.com/likhsout/google-photonest/commit/681575b08270176a393c021315d00349f1520858))

## [1.9.0](https://github.com/likhsout/google-photonest/compare/v1.8.2...v1.9.0) (2026-12-28)

### ✨ New Features

* **Google Photos:** add a "What is hidden" view to Comfort & Cleanup showing which filters are on and for how long ([55f85db](https://github.com/likhsout/google-photonest/commit/55f85db19ee36818e7854b249b2136dff6238334))
* **Google Photos:** add an in-app icon switcher with nine extra launcher icon styles ([e0098a4](https://github.com/likhsout/google-photonest/commit/e0098a45eac0e7729ce9fdf57d390d6883a7f1de))
* **Google Photos:** add an Open button to each item in the Backup Health "Not backed up" list ([0e9824d](https://github.com/likhsout/google-photonest/commit/0e9824dad125f06e312a36b8de03623605dff37a))
* **Google Photos:** add Backup delay & guards to hold automatic backup for new items, off Wi-Fi or off the charger ([9519b2e](https://github.com/likhsout/google-photonest/commit/9519b2ed506c671b877d3a8e9c81a42033fe0a5b))
* **Google Photos:** keep a 30-day Backup Health history of not-backed-up counts and the outcome of each retry ([90dade4](https://github.com/likhsout/google-photonest/commit/90dade48ed36728fba37d4f9f9bbd6102b76e349))
* **Google Photos:** make Morphe Settings categories collapsible, with summaries, Favorites and an Advanced category ([ef2285c](https://github.com/likhsout/google-photonest/commit/ef2285c233f874155e0aaa45f9cfd75d849e8cd5))
* **Google Photos:** record Backup history when Photos opens, and add a chart and the list of retried items still waiting ([02b5f69](https://github.com/likhsout/google-photonest/commit/02b5f69c1e22ab26b8bf2ab740043b7e0b1bfebf))
* **Google Photos:** rename the "GmsCore support" patch to "MicroG support" ([acea81c](https://github.com/likhsout/google-photonest/commit/acea81c38a59c02d0179c972e91e0abb75a70455))

### 🐛 Bug Fixes

* **Google Photos:** close the Morphe settings categories again after the app restarts ([6d56baa](https://github.com/likhsout/google-photonest/commit/6d56baaa88fa60b5b6d8e6a2ab5624ee1dcaddc0))
* **Google Photos:** give Morphe Settings categories depth and count non-switch settings as on ([5b4a3dd](https://github.com/likhsout/google-photonest/commit/5b4a3ddc16e70017d710154a80dcb7bbba6bd51a))
* **Google Photos:** hide the Compose top-bar pinwheel while a non-default app icon is chosen ([e492424](https://github.com/likhsout/google-photonest/commit/e49242405aa4474ca9de199cba09e4b4e50ab641))
* **Google Photos:** hide the top-bar pinwheel at start while a non-default app icon is chosen ([5ccdff6](https://github.com/likhsout/google-photonest/commit/5ccdff6d84f07675d99b08d121543ffe5c96ed80))
* **Google Photos:** leave the Android 12+ launch icon empty when the icon switcher is on ([5fa27d1](https://github.com/likhsout/google-photonest/commit/5fa27d1fae77db01cace0b838ecdba6c301b8aa7))
* **Google Photos:** mark "Not backed up" items that match a cloud item by name and time as likely already in the cloud ([dba74d4](https://github.com/likhsout/google-photonest/commit/dba74d4046a8b04f3555991851816a059378bd9a))
* **Google Photos:** restart Google Photos after an app icon change and draw every icon preview round ([0eca2cf](https://github.com/likhsout/google-photonest/commit/0eca2cf95266b596239c009217f80fd9f5c997f0))
* **Google Photos:** stop a cold start flashing the old logo after an app icon change ([901e99d](https://github.com/likhsout/google-photonest/commit/901e99d9a1e3031e6c71b247d61c8f495f5c7f31))
* **Google Photos:** stop listing backed-up items as "Not backed up" when their server key is in remote_media_key ([eb14387](https://github.com/likhsout/google-photonest/commit/eb143873e82117c04ec1534a9530cda40dc72234))
* **Google Photos:** stop Recents showing a blank icon or name after an app icon change ([55db636](https://github.com/likhsout/google-photonest/commit/55db636615e4043c716d60f1423f216dcb2de61c))
* **Google Photos:** stop the 30-minute chip in Backup delay & guards from losing its last letter ([02482d9](https://github.com/likhsout/google-photonest/commit/02482d99a3779c79bd82079fc504a2c3db053ebe))

## [1.9.0-dev.10](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.9...v1.9.0-dev.10) (2026-12-28)

### 🐛 Bug Fixes

* **Google Photos:** close the Morphe settings categories again after the app restarts ([6d56baa](https://github.com/likhsout/google-photonest/commit/6d56baaa88fa60b5b6d8e6a2ab5624ee1dcaddc0))
* **Google Photos:** hide the Compose top-bar pinwheel while a non-default app icon is chosen ([e492424](https://github.com/likhsout/google-photonest/commit/e49242405aa4474ca9de199cba09e4b4e50ab641))
* **Google Photos:** hide the top-bar pinwheel at start while a non-default app icon is chosen ([5ccdff6](https://github.com/likhsout/google-photonest/commit/5ccdff6d84f07675d99b08d121543ffe5c96ed80))
* **Google Photos:** leave the Android 12+ launch icon empty when the icon switcher is on ([5fa27d1](https://github.com/likhsout/google-photonest/commit/5fa27d1fae77db01cace0b838ecdba6c301b8aa7))

## [1.9.0-dev.9](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.8...v1.9.0-dev.9) (2026-12-28)

### 🐛 Bug Fixes

* **Google Photos:** stop a cold start flashing the old logo after an app icon change ([901e99d](https://github.com/likhsout/google-photonest/commit/901e99d9a1e3031e6c71b247d61c8f495f5c7f31))
* **Google Photos:** stop Recents showing a blank icon or name after an app icon change ([55db636](https://github.com/likhsout/google-photonest/commit/55db636615e4043c716d60f1423f216dcb2de61c))

## [1.9.0-dev.8](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.7...v1.9.0-dev.8) (2026-12-28)

### 🐛 Bug Fixes

* **Google Photos:** restart Google Photos after an app icon change and draw every icon preview round ([0eca2cf](https://github.com/likhsout/google-photonest/commit/0eca2cf95266b596239c009217f80fd9f5c997f0))

## [1.9.0-dev.7](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.6...v1.9.0-dev.7) (2026-12-28)

### ✨ New Features

* **Google Photos:** add an in-app icon switcher with nine extra launcher icon styles ([e0098a4](https://github.com/likhsout/google-photonest/commit/e0098a45eac0e7729ce9fdf57d390d6883a7f1de))

## [1.9.0-dev.6](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.5...v1.9.0-dev.6) (2026-12-27)

### 🐛 Bug Fixes

* **Google Photos:** give Morphe Settings categories depth and count non-switch settings as on ([5b4a3dd](https://github.com/likhsout/google-photonest/commit/5b4a3ddc16e70017d710154a80dcb7bbba6bd51a))

## [1.9.0-dev.5](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.4...v1.9.0-dev.5) (2026-12-27)

### ✨ New Features

* **Google Photos:** make Morphe Settings categories collapsible, with summaries, Favorites and an Advanced category ([ef2285c](https://github.com/likhsout/google-photonest/commit/ef2285c233f874155e0aaa45f9cfd75d849e8cd5))
* **Google Photos:** record Backup history when Photos opens, and add a chart and the list of retried items still waiting ([02b5f69](https://github.com/likhsout/google-photonest/commit/02b5f69c1e22ab26b8bf2ab740043b7e0b1bfebf))

### 🐛 Bug Fixes

* **Google Photos:** stop the 30-minute chip in Backup delay & guards from losing its last letter ([02482d9](https://github.com/likhsout/google-photonest/commit/02482d99a3779c79bd82079fc504a2c3db053ebe))

## [1.9.0-dev.4](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.3...v1.9.0-dev.4) (2026-12-27)

### ✨ New Features

* **Google Photos:** keep a 30-day Backup Health history of not-backed-up counts and the outcome of each retry ([90dade4](https://github.com/likhsout/google-photonest/commit/90dade48ed36728fba37d4f9f9bbd6102b76e349))

## [1.9.0-dev.3](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.2...v1.9.0-dev.3) (2026-12-27)

### ✨ New Features

* **Google Photos:** add Backup delay & guards to hold automatic backup for new items, off Wi-Fi or off the charger ([9519b2e](https://github.com/likhsout/google-photonest/commit/9519b2ed506c671b877d3a8e9c81a42033fe0a5b))

## [1.9.0-dev.2](https://github.com/likhsout/google-photonest/compare/v1.9.0-dev.1...v1.9.0-dev.2) (2026-12-27)

### 🐛 Bug Fixes

* **Google Photos:** mark "Not backed up" items that match a cloud item by name and time as likely already in the cloud ([dba74d4](https://github.com/likhsout/google-photonest/commit/dba74d4046a8b04f3555991851816a059378bd9a))
* **Google Photos:** stop listing backed-up items as "Not backed up" when their server key is in remote_media_key ([eb14387](https://github.com/likhsout/google-photonest/commit/eb143873e82117c04ec1534a9530cda40dc72234))

## [1.9.0-dev.1](https://github.com/likhsout/google-photonest/compare/v1.8.2...v1.9.0-dev.1) (2026-12-27)

### ✨ New Features

* **Google Photos:** add a "What is hidden" view to Comfort & Cleanup showing which filters are on and for how long ([55f85db](https://github.com/likhsout/google-photonest/commit/55f85db19ee36818e7854b249b2136dff6238334))
* **Google Photos:** add an Open button to each item in the Backup Health "Not backed up" list ([0e9824d](https://github.com/likhsout/google-photonest/commit/0e9824dad125f06e312a36b8de03623605dff37a))
* **Google Photos:** rename the "GmsCore support" patch to "MicroG support" ([acea81c](https://github.com/likhsout/google-photonest/commit/acea81c38a59c02d0179c972e91e0abb75a70455))

## [1.8.2](https://github.com/likhsout/google-photonest/compare/v1.8.1...v1.8.2) (2026-12-26)

### 🐛 Bug Fixes

* **Google Photos:** hide the album Toolkit shortcut while a single photo or video is open ([3341379](https://github.com/likhsout/google-photonest/commit/33413796fc74369181e173d2ce2cd5231b0a775d)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.8.2-dev.1](https://github.com/likhsout/google-photonest/compare/v1.8.1...v1.8.2-dev.1) (2026-12-26)

### 🐛 Bug Fixes

* **Google Photos:** hide the album Toolkit shortcut while a single photo or video is open ([3341379](https://github.com/likhsout/google-photonest/commit/33413796fc74369181e173d2ce2cd5231b0a775d)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.8.1](https://github.com/likhsout/google-photonest/compare/v1.8.0...v1.8.1) (2026-12-26)

### 🐛 Bug Fixes

* **Google Photos:** make the album Toolkit shortcut a Material 3 Expressive button ([62f15a7](https://github.com/likhsout/google-photonest/commit/62f15a743f9227ed8714ded39d014efcc6e4e220)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.8.0](https://github.com/likhsout/google-photonest/compare/v1.7.0...v1.8.0) (2026-12-26)

### ✨ New Features

* **Google Photos:** add an optional Toolkit button on album screens ([390981d](https://github.com/likhsout/google-photonest/commit/390981db3ecaadab4f070842994640abefe86d09)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)
* **Google Photos:** move the album Toolkit shortcut into the album's top bar ([12d6300](https://github.com/likhsout/google-photonest/commit/12d63006dda87463c450035cf457321c4325d7f9)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)
* **Google Photos:** search the Toolkit album list and open the Toolkit on one album ([4d0be2e](https://github.com/likhsout/google-photonest/commit/4d0be2e765e582bc6cc83925e0a7d230242dcdfa)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.8.0-dev.3](https://github.com/likhsout/google-photonest/compare/v1.8.0-dev.2...v1.8.0-dev.3) (2026-12-26)

### ✨ New Features

* **Google Photos:** move the album Toolkit shortcut into the album's top bar ([918710f](https://github.com/likhsout/google-photonest/commit/918710ff5355f0767db341e94df5a50c1e4e3854)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.8.0-dev.2](https://github.com/likhsout/google-photonest/compare/v1.8.0-dev.1...v1.8.0-dev.2) (2026-12-26)

### ✨ New Features

* **Google Photos:** add an optional Toolkit button on album screens ([13174d7](https://github.com/likhsout/google-photonest/commit/13174d70c3b75dba1f70b9123caaa69b8376d689)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.8.0-dev.1](https://github.com/likhsout/google-photonest/compare/v1.7.0...v1.8.0-dev.1) (2026-12-26)

### ✨ New Features

* **Google Photos:** search the Toolkit album list and open the Toolkit on one album ([4d0be2e](https://github.com/likhsout/google-photonest/commit/4d0be2e765e582bc6cc83925e0a7d230242dcdfa)), closes [#2](https://github.com/likhsout/google-photonest/issues/2)

## [1.7.0](https://github.com/likhsout/google-photonest/compare/v1.6.4...v1.7.0) (2026-12-26)

### ✨ New Features

* **Google Photos:** add gms-provider option for Morphe MicroG 8.0+ ([51f43ef](https://github.com/likhsout/google-photonest/commit/51f43ef714e5356a5b93d02e2a02eb044e08d274))

## [1.6.4](https://github.com/likhsout/google-photonest/compare/v1.6.3...v1.6.4) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** keep the timeline folder filter on album and collection queries ([8805169](https://github.com/likhsout/google-photonest/commit/8805169be736cdc019c4f4d6f7adc1b0e079586c))
* **Google Photos:** run album and collection queries as stock SQL ([2b06fb4](https://github.com/likhsout/google-photonest/commit/2b06fb43974bd70a9350b5315192ff3e0e60b476))
* **Google Photos:** stop the timeline folder filter slowing down Collections ([6792ac4](https://github.com/likhsout/google-photonest/commit/6792ac48a504efcb8e8233dcd989d8c81cc6eb7b))

## [1.6.4-dev.1](https://github.com/likhsout/google-photonest/compare/v1.6.3...v1.6.4-dev.1) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** stop the timeline folder filter slowing down Collections ([6792ac4](https://github.com/likhsout/google-photonest/commit/6792ac48a504efcb8e8233dcd989d8c81cc6eb7b))

## [1.6.3](https://github.com/likhsout/google-photonest/compare/v1.6.2...v1.6.3) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** explain "Not backed up" items in the report without slowing the list ([9cae238](https://github.com/likhsout/google-photonest/commit/9cae238562dab6cbbad2ae13358b01f96b6a865e))

## [1.6.2](https://github.com/likhsout/google-photonest/compare/v1.6.1...v1.6.2) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** save the settings export as a JSON file ([977257f](https://github.com/likhsout/google-photonest/commit/977257fd1222244f81ea2b4a2a6d93bb323c905c))

## [1.6.1](https://github.com/likhsout/google-photonest/compare/v1.6.0...v1.6.1) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** export and import settings through a file instead of the clipboard ([5bec9bb](https://github.com/likhsout/google-photonest/commit/5bec9bbbbddf8e62efa8207f31b37f1d95ea5954))
* **Google Photos:** keep Toolkit action buttons inside their row ([21b9334](https://github.com/likhsout/google-photonest/commit/21b9334916195f03051c6404343b276be491ede2))

## [1.6.0](https://github.com/likhsout/google-photonest/compare/v1.5.0...v1.6.0) (2026-12-22)

### ✨ New Features

* **Google Photos:** export and import Morphe settings and flag overrides ([46efbb9](https://github.com/likhsout/google-photonest/commit/46efbb97fff74f1127ee8ea169f5b6c0fecfb78e))
* **Google Photos:** tidy the Toolkit layout and use a gear icon ([1abec0d](https://github.com/likhsout/google-photonest/commit/1abec0d3e97b1902210dd00daa768a8d64577f47))

### 🐛 Bug Fixes

* **Google Photos:** fit Toolkit storage figures and selection badge on narrow screens ([8d01742](https://github.com/likhsout/google-photonest/commit/8d01742d56e889bfbd34817d6c200b382bad3426))
* **Google Photos:** stop Toolkit action buttons being clipped at the top ([95d5f84](https://github.com/likhsout/google-photonest/commit/95d5f84ca20a4158606a2a23719d8e661f83006b))

## [1.6.0-dev.1](https://github.com/likhsout/google-photonest/compare/v1.5.0...v1.6.0-dev.1) (2026-12-22)

### ✨ New Features

* **Google Photos:** export and import Morphe settings and flag overrides ([46efbb9](https://github.com/likhsout/google-photonest/commit/46efbb97fff74f1127ee8ea169f5b6c0fecfb78e))
* **Google Photos:** tidy the Toolkit layout and use a gear icon ([1abec0d](https://github.com/likhsout/google-photonest/commit/1abec0d3e97b1902210dd00daa768a8d64577f47))

## [1.5.0-dev.5](https://github.com/likhsout/google-photonest/compare/v1.5.0-dev.4...v1.5.0-dev.5) (2026-12-22)

### ✨ New Features

* **Google Photos:** export and import Morphe settings and flag overrides ([46efbb9](https://github.com/likhsout/google-photonest/commit/46efbb97fff74f1127ee8ea169f5b6c0fecfb78e))
* **Google Photos:** tidy the Toolkit layout and use a gear icon ([1abec0d](https://github.com/likhsout/google-photonest/commit/1abec0d3e97b1902210dd00daa768a8d64577f47))

## [1.5.0-dev.4](https://github.com/likhsout/google-photonest/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** stop listing uploaded items as not backed up ([8ecc35a](https://github.com/likhsout/google-photonest/commit/8ecc35aa44665179fba22d748cb054e9a3c6f68b))

## [1.5.0-dev.3](https://github.com/likhsout/google-photonest/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** apply the DCIM decoupling switch to indexed items and show retry results ([9dcc56c](https://github.com/likhsout/google-photonest/commit/9dcc56cb2891737a5bd588a472135eccb15e436b))

## [1.5.0-dev.2](https://github.com/likhsout/google-photonest/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** bind the manual backup scheduler on 8.3.0 and show a DCIM folder check ([8132eb6](https://github.com/likhsout/google-photonest/commit/8132eb6ac21f8657fb5e1d6af06a57d2f8d6462c))

## [1.5.0-dev.1](https://github.com/likhsout/google-photonest/compare/v1.4.3...v1.5.0-dev.1) (2026-12-22)

### ✨ New Features

* **Google Photos:** list items that are not backed up and retry them from Backup Health ([17c28ea](https://github.com/likhsout/google-photonest/commit/17c28ea5161deca69bd2a95f9ece6db91137cdeb))

## [1.4.3](https://github.com/likhsout/google-photonest/compare/v1.4.2...v1.4.3) (2026-12-22)

### 🐛 Bug Fixes

* **Google Photos:** restore the Decouple DCIM folders switch and hide rows whose patch is not included ([aae4da9](https://github.com/likhsout/google-photonest/commit/aae4da9c5301f8388af8f162eec97b4e4a381271))

## [1.4.2](https://github.com/likhsout/google-photonest/compare/v1.4.1...v1.4.2) (2026-12-21)

### 🐛 Bug Fixes

* **Google Photos:** settings under camera cut-out, AI models with custom package names, map hook safety ([3ae8a0e](https://github.com/likhsout/google-photonest/commit/3ae8a0ed723c218ff3624c79738913daf2e42e6b))

## [1.4.1](https://github.com/likhsout/google-photonest/compare/v1.4.0...v1.4.1) (2026-12-21)

### 🐛 Bug Fixes

* **Google Photos:** Toolkit failed to open with a NullPointerException ([ea3c5a6](https://github.com/likhsout/google-photonest/commit/ea3c5a6a2f9d9a92683543d7004eda4ecf50a0ad))

## [1.4.0](https://github.com/likhsout/google-photonest/compare/v1.3.0...v1.4.0) (2026-12-21)

### ✨ New Features

* **Google Photos:** add Photonest Original icon style to Custom branding ([9aea654](https://github.com/likhsout/google-photonest/commit/9aea654fd6df73d9f03fc2da16f2178bea5520da))

## [1.3.0](https://github.com/likhsout/google-photonest/compare/v1.2.2...v1.3.0) (2026-12-21)

### ✨ New Features

* **Google Photos:** add Settings / Toolkit / Queue switcher to Morphe Settings ([a79afe3](https://github.com/likhsout/google-photonest/commit/a79afe354360400488125ce574014feedd506785))
* **Google Photos:** regroup Morphe Settings, add search, storage card, dynamic color toggle and custom package name ([4019a2e](https://github.com/likhsout/google-photonest/commit/4019a2e0fb0c57b2ac81e08b02574a8251dd1a2a))

## [1.2.2](https://github.com/mjyoke1111/gphotos-ultimate/compare/v1.2.1...v1.2.2) (2026-12-20)

### 🐛 Bug Fixes

* **Google Photos:** insert killswitch check after move-result in GmsCoreMaps ([9351d1b](https://github.com/mjyoke1111/gphotos-ultimate/commit/9351d1b0114111805f1891335509fed967ffd960))

## [1.2.1](https://github.com/mjyoke1111/gphotos-ultimate/compare/v1.2.0...v1.2.1) (2026-12-15)

### 🔧 Improvements

* **Google Photos - Extensions:** fix hot-path regex/cache/HTTP/crash-guard bugs and add JUnit benchmarks\n\n- Hoist 17 per-call Pattern.compile calls in StorageScanner, PhotosModelSeeder, and LocalCreationDownloader\n- Replace unbounded static caches with bounded LRU/WeakHashMap caches and fix HttpURLConnection disconnect leak in GooglePhotosAccountAvatar\n- Replace per-byte String.format in CdnAssetDownloader.calculateSha1 with zero-allocation hex lookup\n- Harden SessionLogManager and PhotosModelSeeder crash guards against re-entrancy and self-delegation\n- Add PonytailGPhotosAuditTest JUnit tests and microbenchmarks verified under Gradle R8 + AnimalSniffer ([c68bdb0](https://github.com/mjyoke1111/gphotos-ultimate/commit/c68bdb04532b11daa279c354e14d6056694ec4c2))
* **Google Photos:** extreme >50% codebase optimization, unified E2E harness, and production homepage/site overhaul ([c429834](https://github.com/mjyoke1111/gphotos-ultimate/commit/c429834051f1d3291e96c5d18338d8dc0f3c6774))

## [1.2.0](https://github.com/mjyoke1111/gphotos-ultimate/compare/v1.1.0...v1.2.0) (2026-12-14)

### ✨ New Features

* **Google Photos:** merge MGP v1.20.0 — 22 selectable patches, 8.4.0 support, Ultimate extras as standalone patches ([184e55c](https://github.com/mjyoke1111/gphotos-ultimate/commit/184e55c90e743423c63e87622d387cf7d22fc13d))

### 🐛 Bug Fixes

* **Google Photos:** align branding/package-name with MGP v1.20 and update regression check ([841ba0a](https://github.com/mjyoke1111/gphotos-ultimate/commit/841ba0a696e84edef2845063fc507aeda32dd092))
* **Google Photos:** drop package-name option from Custom branding (lives on GmsCore support) ([e60a63f](https://github.com/mjyoke1111/gphotos-ultimate/commit/e60a63f42d8a849a3b82e6f8535d4dff9137aad3))
* **Google Photos:** restore branding package-name option and update dialog regression check ([25a7d6f](https://github.com/mjyoke1111/gphotos-ultimate/commit/25a7d6f9541b377a5581754e378a79a2892892eb))

## [1.1.0](https://github.com/mjyoke1111/gphotos-ultimate/compare/v1.0.0...v1.1.0) (2026-12-09)

### ✨ New Features

* **Google Photos:** Full-Speed v2 timed boost & Stop action, Storage Rescue dry-run planner, Library Power smart views & manifest export, and Flag Snapshot JSON import/export ([5208b03](https://github.com/mjyoke1111/gphotos-ultimate/commit/5208b03c07c1f30c0bfa6cbec6557a75d43fc4bc))

### 🐛 Bug Fixes

* **Google Photos:** harden Android 15-16 FGS timeout, timed boost state, clipboard bounds, Storage Rescue & Library Power FUSE/stock-first gates, and nav-bar insets ([af4a9dc](https://github.com/mjyoke1111/gphotos-ultimate/commit/af4a9dc6e02c8a85d317764fe0324e83b271d268))

## [1.0.0](https://github.com/mjyoke1111/gphotos-ultimate/compare/v0.11.1...v1.0.0) (2026-12-08)

### ⚠ BREAKING CHANGES

* **Google Photos:** Promotes GPhotos Ultimate from 0.x preview to stable v1.0.0 with Full-Speed Background Network Engine + scheduler, Backup Health & Pipeline Ledger, Comfort & Cleanup (7 filters), Flag Snapshots & Diff, 100% 8.0.0/8.3.0 patch-time binding verification, and 18/18 Android 10 emulator E2E verification.

### ✨ New Features

* **Google Photos:** release GPhotos Ultimate v1.0.0 ([859f25c](https://github.com/mjyoke1111/gphotos-ultimate/commit/859f25cb3c4273418fb8a5e84a139f110f794d7c))
* **Google Photos - Network,Ultimate,Brand:** Full-Speed Background Network Engine + schedule, Pipeline Ledger, Comfort Cleanup dialog, Flag Snapshots, and production brand assets ([98a98e3](https://github.com/mjyoke1111/gphotos-ultimate/commit/98a98e31c34e05593c6517c3123f61ee1b23e297))

### 🐛 Bug Fixes

* **Google Photos - Network:** monochrome FGS icon, Android 15 timeout safety, verified E2E screenshots and homepage overhaul ([9ddc0b6](https://github.com/mjyoke1111/gphotos-ultimate/commit/9ddc0b6fc6b3c8a57f9331e6863da24f514709f0))
* **Google Photos - Network:** defer cold-start foreground service init and promote in onCreate ([910b59c](https://github.com/mjyoke1111/gphotos-ultimate/commit/910b59c5eecfacd695c369d4a3a2d50a780dd6ce))
* **Google Photos - Network:** prefer startService in foreground and START_NOT_STICKY to prevent cold-start RemoteServiceException ([1fe333c](https://github.com/mjyoke1111/gphotos-ultimate/commit/1fe333c9e63aa1be8b3b1e8b54f31c4306d434c7))

## [0.10.0](https://github.com/mjyoke1111/gphotos-ultimate/compare/v0.9.0...v0.10.0) (2026-12-07)

### ✨ New Features

* **Google Photos - Backup Health:** opt-in Backup Health section with classified error console ([2e6979a](https://github.com/mjyoke1111/gphotos-ultimate/commit/2e6979a75500ed5155df129cd5d8062f043e6f76))

## [1.19.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0...v1.19.0) (2026-12-02)

### 🐛 Bug Fixes

* **Google Photos - Avatar:** resolve redraw loop via bitmap reference tracking and purge default blue silhouette cache ([f1ded3a](https://github.com/Akash-Sriram/morphe-google-photos/commit/f1ded3ad7ca316fd8a606fed21ced126de5c8414))
* **Google Photos - Backup:** decouple account presence from backup toggle and synchronize state with backup_prefs ([d4fcef7](https://github.com/Akash-Sriram/morphe-google-photos/commit/d4fcef724404fb56da8af2b98b7e2a3c20890124))
* **Google Photos - Backup:** silence MORPHE_BACKUP loop logging and cap diagnostic session file size ([f64f326](https://github.com/Akash-Sriram/morphe-google-photos/commit/f64f32607a4e903d664088965975d0f23168fd34))
* **Google Photos - Backup:** support v8.1 continuation type for loadCreationsMethod ([78ec682](https://github.com/Akash-Sriram/morphe-google-photos/commit/78ec6829bb39b0a828a7cc3c13ef295ac53a8e46))
* **Google Photos - Branding:** consolidate package options into single editable dropdown ([2053710](https://github.com/Akash-Sriram/morphe-google-photos/commit/20537100720e23cad69c72389979b690a77df0b8))
* **Google Photos - Ci:** ensure release workflow fetches all tags for semantic-release prerelease detection ([f5230d1](https://github.com/Akash-Sriram/morphe-google-photos/commit/f5230d10f6511e762f9c82f67fedc460d32a3e4b))
* **Google Photos - Ci:** register git notes for all dev prerelease tags ([2e141f7](https://github.com/Akash-Sriram/morphe-google-photos/commit/2e141f767a6247d84aa67e10fd23a17e262cca5b))
* **Google Photos - Ci:** register missing dev.2 git note to allow dev.3 prerelease increment ([07df95c](https://github.com/Akash-Sriram/morphe-google-photos/commit/07df95cf7b3217d19937bcde7e8845e467312db8))
* **Google Photos - Ci:** set git identity before creating notes in release workflow ([daf3245](https://github.com/Akash-Sriram/morphe-google-photos/commit/daf3245f7f279a30e70db117963f1bfc2166b72f))
* **Google Photos - Creations:** export creations to Pictures/Google Photos and refresh docs ([9b67f48](https://github.com/Akash-Sriram/morphe-google-photos/commit/9b67f48e83a83c1d188b6c06c2987679e78b5e63))
* **Google Photos - Creations:** resolve timestamp collision causing premature saved state and enhance Glide stream fallback ([dfca715](https://github.com/Akash-Sriram/morphe-google-photos/commit/dfca71530ea87e3c61a7b4e3f8fd7956d5693fec))
* **Google Photos - Engine:** stop globally patching story gatekeeper Lapqa to restore story save button ([82a4116](https://github.com/Akash-Sriram/morphe-google-photos/commit/82a411644aee6ba015e92bacd90ef7a3156a2cfc))
* **Google Photos - Fingerprints:** exclude extension class from TimelineQueryBuilderFingerprint ([fc20c49](https://github.com/Akash-Sriram/morphe-google-photos/commit/fc20c4907023a7a5132ed3393979ab0150cbaee3))
* **Google Photos - Gms:** add HTTPS redirect fallback for photos.app.goo.gl dynamic links ([ed19a80](https://github.com/Akash-Sriram/morphe-google-photos/commit/ed19a8005f7b557e2e244b6f1cf22e1e97da418f)), closes [#100](https://github.com/Akash-Sriram/morphe-google-photos/issues/100)
* **Google Photos - Gms:** add missing imports for Map and Bundle ([3833227](https://github.com/Akash-Sriram/morphe-google-photos/commit/3833227b0eaad5c47f5f863ea52bdda69fa22534))
* **Google Photos - Gms:** disable Play Store updates when official package name is kept ([#96](https://github.com/Akash-Sriram/morphe-google-photos/issues/96)) ([8c70a6e](https://github.com/Akash-Sriram/morphe-google-photos/commit/8c70a6ec5e1ff6bcc50ebfea5ea6c2d14d7a0c32))
* **Google Photos - Gms:** organically sanitize GmsCore backup settings and remove UI suppression ([a0a64d8](https://github.com/Akash-Sriram/morphe-google-photos/commit/a0a64d897cf778cbba7a2a4f1a47176e84f5a5f3))
* **Google Photos - Gms:** resolve auto account switcher popup and enhance registered account resolution for v8.2 ([610b3fd](https://github.com/Akash-Sriram/morphe-google-photos/commit/610b3fd7a217a0aae16e81bb299a03ee4e3d392e))
* **Google Photos - Gms:** use invoke-static/range for Luvh.a hooks ([1e69f24](https://github.com/Akash-Sriram/morphe-google-photos/commit/1e69f24d244aa6701eb117beaef5e7720270cb57))
* **Google Photos:** make GmsCore backup account resolution linear to prevent verifier error ([78b1f17](https://github.com/Akash-Sriram/morphe-google-photos/commit/78b1f17ba7c1065f406f869dc0615279f87e18fd))
* **Google Photos:** prevent SpoofFeaturesPatch from false-matching BackupSettingsDialogUiState and forcing showAccountDialog ([b9e155b](https://github.com/Akash-Sriram/morphe-google-photos/commit/b9e155b4c9283b0029f2afc9a3fb9eed60d34cb1))
* **Google Photos:** remove erroneous return hooks and streamline Luvh entry sanitization ([76a0b8e](https://github.com/Akash-Sriram/morphe-google-photos/commit/76a0b8edfa951b5cf13d0afaaad5c5b6772ec936))
* **Google Photos - Mfy:** add 8.2 status classes (tac, tab, taa) for MFY creation tiles ([c12acf0](https://github.com/Akash-Sriram/morphe-google-photos/commit/c12acf0ead9bb12ec2ecb3d3ce23f4c32461ea51))
* **Google Photos - Mfy:** restore stock Google Photos storefront lifecycle without artificial legacy assistant fallback ([5bc48e5](https://github.com/Akash-Sriram/morphe-google-photos/commit/5bc48e5fe90cdb2f80a665febca2049e388446dc))
* **Google Photos:** preserve backed-up cloud photos when hiding camera roll ([#89](https://github.com/Akash-Sriram/morphe-google-photos/issues/89)) ([c71fe8f](https://github.com/Akash-Sriram/morphe-google-photos/commit/c71fe8f95f5a4d9a3f8728cd66f5d4a540205c40))
* **Google Photos:** protect diagnostic logs and shared reports ([10b74e2](https://github.com/Akash-Sriram/morphe-google-photos/commit/10b74e2a6938d238440d79fcef9f8dd4b6ef7584))
* **Google Photos:** secure media downloads and exports ([33eb81d](https://github.com/Akash-Sriram/morphe-google-photos/commit/33eb81db9405ee61bff952b581ea6aaacf183078))
* **Google Photos - Security:** enforce LF line endings for shell scripts ([f013255](https://github.com/Akash-Sriram/morphe-google-photos/commit/f013255bff954879d98c540d6127845132bf3dd7))
* **Google Photos - Stories:** notify save success lifecycle to display saved cloud checkmark icon ([3022498](https://github.com/Akash-Sriram/morphe-google-photos/commit/302249844158511c38279d85d55dc88aeaea45a1))
* **Google Photos - Theme:** ensure solid AMOLED black background for Theme.Photos.ThemedTransparent ([5079063](https://github.com/Akash-Sriram/morphe-google-photos/commit/5079063231663e7c179eeb4b69c3fe54ffbaae03))
* **Google Photos - Theme:** prevent transparent Gemini consent dialog in AMOLED dark theme ([#86](https://github.com/Akash-Sriram/morphe-google-photos/issues/86)) ([936a933](https://github.com/Akash-Sriram/morphe-google-photos/commit/936a93328d2024fd71f69aae9778cf8ec6cf7e67))
* **Google Photos - Timeline:** harden camera and custom folder filters against trashed photos ([7b8baf0](https://github.com/Akash-Sriram/morphe-google-photos/commit/7b8baf048841a82ab57097e827354e4e8703f9f7))
* **Google Photos - Toolkit:** bind Toolkit symbols at patch time and fix online Trash/Archive sync ([4498150](https://github.com/Akash-Sriram/morphe-google-photos/commit/44981508bc2fe4bf19cfa55907d772081d062485)), closes [#99](https://github.com/Akash-Sriram/morphe-google-photos/issues/99)
* **Google Photos - Toolkit:** handle display cutout/notch insets and fix light theme button contrast ([dd8f006](https://github.com/Akash-Sriram/morphe-google-photos/commit/dd8f006a6e4f66ec4d9fc82fcd017348987a47cb))
* **Google Photos - Toolkit:** resolve exact trash factory in ToolkitAligner and add TRASH_FACTORIES fallback ([e88b5a3](https://github.com/Akash-Sriram/morphe-google-photos/commit/e88b5a319d20cd716641adeb088d44106c027d63))
* **Google Photos - Toolkit:** update v8.2 obfuscation mappings, direct restore interface, and media engine hooks ([6250831](https://github.com/Akash-Sriram/morphe-google-photos/commit/6250831fb2b2ce97ba54730bc107d5bc94a3566c))

### ✨ New Features

* **Google Photos:** add support for Google Photos 8.1.0.1020990585 ([c0e8046](https://github.com/Akash-Sriram/morphe-google-photos/commit/c0e80467c8c3c5d1ca0d666108fc47c380aeb78b))
* **Google Photos - Branding:** consolidate package options and shorten preset labels ([d21a663](https://github.com/Akash-Sriram/morphe-google-photos/commit/d21a66348c676c0528cd8e832a35453c89dd1825))
* **Google Photos - Compat:** add Google Photos 8.2.0.1026567706 to supported versions ([65ef6b9](https://github.com/Akash-Sriram/morphe-google-photos/commit/65ef6b959cb59493d2f0a9fa11a84d30562ed797))
* **Google Photos - Compat:** add Google Photos 8.2.1.1030301731 and 8.3.0.1032258758 targets ([c948fa9](https://github.com/Akash-Sriram/morphe-google-photos/commit/c948fa96e8ce12ae577aca4c5aa18dc8ebb4bec3))
* **Google Photos - Compat:** add Google Photos v8.1.0.1023737660 target ([c282625](https://github.com/Akash-Sriram/morphe-google-photos/commit/c2826259fc4fac278247d2d843931ccd1801d5aa))
* **Google Photos - Compat:** mark Google Photos 8.1.0 as experimental target ([6cb7958](https://github.com/Akash-Sriram/morphe-google-photos/commit/6cb7958d2dc297833ec9c06c0987bd4e2a7924d2))
* **Google Photos - Compat:** set Google Photos 8.1.0.1020990585 as supported target ([9eef2ef](https://github.com/Akash-Sriram/morphe-google-photos/commit/9eef2efc731bef1dd70d29b0eb0aec10190332b0))
* **Google Photos - Core:** consolidate into Morphe Core suite and fix Collections camera views ([e8275e1](https://github.com/Akash-Sriram/morphe-google-photos/commit/e8275e150bffe623773685603edc063ce675e230))
* **Google Photos - Create:** modernize Create tab button renderer hook for v8.1 ([1b063a3](https://github.com/Akash-Sriram/morphe-google-photos/commit/1b063a30542a791fc4d6965b40ef48e8ad7404e3))
* **Google Photos - Flags:** add Memories Explore (Video Lane) and Photo Puzzle (Kuma) curated flags ([4a184bc](https://github.com/Akash-Sriram/morphe-google-photos/commit/4a184bcba15ffd81aa5182fc27bfb842fd708cba))
* **Google Photos - Flags:** add reels-style create tab and remix hub flags to curated registry and baseline configuration ([16b1112](https://github.com/Akash-Sriram/morphe-google-photos/commit/16b1112ceba6a776fcc58e4cc6ec362c0f0760bc))
* **Google Photos - Gms:** add client-side GNP, gRPC, and URLConnection header spoofing for push notifications ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([fc016a0](https://github.com/Akash-Sriram/morphe-google-photos/commit/fc016a019e67aa0192c45788044d324742e09d51))
* **Google Photos - Gms:** add Cronet & GNP HTTP response logging hooks ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([10a9ca0](https://github.com/Akash-Sriram/morphe-google-photos/commit/10a9ca0604d967b0517a17d223e5520f403a9840))
* **Google Photos - Gms:** add GNP cert provider hook and bump patch version to 1.19.0-dev.5 ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([eab3812](https://github.com/Akash-Sriram/morphe-google-photos/commit/eab3812213fc1043f987f84615ac1a93af850142))
* **Google Photos - Gms:** add live backup diagnostics, state sanitization, and LaunchedEffect probe ([49ad424](https://github.com/Akash-Sriram/morphe-google-photos/commit/49ad424c062562043a2576972288e2d14a3423c3))
* **Google Photos - Gms:** fix GmsCore backup account resolution on MicroG/LineageOS ([5e823cc](https://github.com/Akash-Sriram/morphe-google-photos/commit/5e823cc59a9f272bf05780f9f31b9ffc081efa10))
* **Google Photos - Gms:** hook Cronet UrlRequest addHeader and all HTTP header setters for GNP ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([7934f6a](https://github.com/Akash-Sriram/morphe-google-photos/commit/7934f6a02ff09a80806dc931c688da45cec61e03))
* **Google Photos - Gms:** integrate 'Keep official package name' option into GmsCore support ([#87](https://github.com/Akash-Sriram/morphe-google-photos/issues/87), [#80](https://github.com/Akash-Sriram/morphe-google-photos/issues/80)) ([8f43d16](https://github.com/Akash-Sriram/morphe-google-photos/commit/8f43d16e64f8102a1e79b5cfcc98fb3b21f27627))
* **Google Photos:** add patch-side GNP/Chime and protobuf spoofing to gmsCoreSupportPatch ([6503b40](https://github.com/Akash-Sriram/morphe-google-photos/commit/6503b402123c77a5c67300c2763b602d255b0c47))
* **Google Photos:** add support and fix fingerprints for 8.2.0.1023899193 ([a26dd0f](https://github.com/Akash-Sriram/morphe-google-photos/commit/a26dd0f2b138605e3ffe2225715059c989a488d4))
* **Google Photos:** customize timeline folders and camera roll display ([#46](https://github.com/Akash-Sriram/morphe-google-photos/issues/46), [#89](https://github.com/Akash-Sriram/morphe-google-photos/issues/89)) ([3c2a55a](https://github.com/Akash-Sriram/morphe-google-photos/commit/3c2a55a4f224d8aaac4addb97909869c60590805))
* **Google Photos:** spoof GNP target package name in protobuf registration payload ([0df199a](https://github.com/Akash-Sriram/morphe-google-photos/commit/0df199a81fdf82b0dbba65d22f74a0068640c5f0))
* **Google Photos - Shared:** migrate GNP/Chime registration and protobuf spoofing to universal shared patch layer ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([c45bb59](https://github.com/Akash-Sriram/morphe-google-photos/commit/c45bb5918de3a16c3b6bda3fa9c855a4b5f4f9cc))
* **Google Photos - Toolkit:** boost export concurrency to 6 workers, stream live bytes, and streamline notification UI ([8e03d61](https://github.com/Akash-Sriram/morphe-google-photos/commit/8e03d6181dce0a75e2176d3b6690721aade2e89a))
* **Google Photos - Toolkit:** display actual cloud total, consumed, and free sizes ([f1bc76b](https://github.com/Akash-Sriram/morphe-google-photos/commit/f1bc76b18f64e82b0ec4b55c7ae491ec307d2da1))
* **Google Photos - Toolkit:** dynamic symbol alignment and support for Google Photos 8.2.0.1026567706 ([cb24b14](https://github.com/Akash-Sriram/morphe-google-photos/commit/cb24b148fc1f45c1564505cbc563a60f0ad1df41))
* **Google Photos - Toolkit:** implement dynamic CPU thermal governor and default background execution ([1927406](https://github.com/Akash-Sriram/morphe-google-photos/commit/19274068eeeb58b6f5b737532f46bda925ee548c))
* **Google Photos - Toolkit:** implement Live Multi-Worker Progress (Option F) and Failure Recovery (Option 5) ([bbfaf92](https://github.com/Akash-Sriram/morphe-google-photos/commit/bbfaf92c6f26a1c5860253af6e6f5d1b89a2b251))
* **Google Photos - Toolkit:** one-tap quick clean presets, storage breakdown bar, and floating action bar ([92eda7a](https://github.com/Akash-Sriram/morphe-google-photos/commit/92eda7a0b602e05398e7d819080663f4a8001184))
* **Google Photos - Toolkit:** redesign Toolkit as full-screen native page with docked bottom action bar ([e6f6820](https://github.com/Akash-Sriram/morphe-google-photos/commit/e6f682017590ec07e6a6cc6d633a875f15175710))
* **Google Photos - Toolkit:** self-sustaining version-resilient pipeline and runtime structural resolver ([96878d3](https://github.com/Akash-Sriram/morphe-google-photos/commit/96878d3f708c826ab8663f092f4093cb4a07c030))
* **Google Photos - Toolkit:** smart duplicate selection with keep best copy and cluster badges ([35c44bf](https://github.com/Akash-Sriram/morphe-google-photos/commit/35c44bf1c60f561a18e93656b5446b575868dfd0))
* **Google Photos - Toolkit:** unify minimal Material 3 styling with vector icons and fix action dispatch ([62c25d6](https://github.com/Akash-Sriram/morphe-google-photos/commit/62c25d6f5eed8bac94f0873ccda874d413151735))
* **Google Photos - Ui:** migrate Flag Manager and Diagnostics to full-screen native page on phones ([d6a54e8](https://github.com/Akash-Sriram/morphe-google-photos/commit/d6a54e85eac00ab7561f2e2321b5f5fdfafd1507))

### 🚀 Updated App Support

* **Google Photos - Compat:** next app version release ([cac0487](https://github.com/Akash-Sriram/morphe-google-photos/commit/cac0487f6409d11fdd7dce50db27e07b167ba11c))
* **Google Photos - Compat:** next app version release ([3504a9e](https://github.com/Akash-Sriram/morphe-google-photos/commit/3504a9eba85792fdaf141f9b633e4301f6e92912))

### 🔧 Improvements

* **Google Photos - Toolkit:** optimize large DCIM exports with zero-copy video dedup, Range resume, and calibrated thermal thresholds ([ef13ebe](https://github.com/Akash-Sriram/morphe-google-photos/commit/ef13ebe51f01f024c98c9ddaea5a57fb98f142c2))

## [1.19.0-dev.10](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.9...v1.19.0-dev.10) (2026-12-02)

### 🐛 Bug Fixes

* **Google Photos - Branding:** consolidate package options into single editable dropdown ([2053710](https://github.com/Akash-Sriram/morphe-google-photos/commit/20537100720e23cad69c72389979b690a77df0b8))
* **Google Photos - Gms:** add HTTPS redirect fallback for photos.app.goo.gl dynamic links ([ed19a80](https://github.com/Akash-Sriram/morphe-google-photos/commit/ed19a8005f7b557e2e244b6f1cf22e1e97da418f)), closes [#100](https://github.com/Akash-Sriram/morphe-google-photos/issues/100)
* **Google Photos - Toolkit:** bind Toolkit symbols at patch time and fix online Trash/Archive sync ([4498150](https://github.com/Akash-Sriram/morphe-google-photos/commit/44981508bc2fe4bf19cfa55907d772081d062485)), closes [#99](https://github.com/Akash-Sriram/morphe-google-photos/issues/99)

### ✨ New Features

* **Google Photos - Branding:** consolidate package options and shorten preset labels ([d21a663](https://github.com/Akash-Sriram/morphe-google-photos/commit/d21a66348c676c0528cd8e832a35453c89dd1825))
* **Google Photos - Compat:** add Google Photos 8.2.1.1030301731 and 8.3.0.1032258758 targets ([c948fa9](https://github.com/Akash-Sriram/morphe-google-photos/commit/c948fa96e8ce12ae577aca4c5aa18dc8ebb4bec3))

## [1.19.0-dev.9](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.8...v1.19.0-dev.9) (2026-11-29)

### 🐛 Bug Fixes

* **Google Photos - Ci:** register git notes for all dev prerelease tags ([2e141f7](https://github.com/Akash-Sriram/morphe-google-photos/commit/2e141f767a6247d84aa67e10fd23a17e262cca5b))
* **Google Photos - Gms:** disable Play Store updates when official package name is kept ([#96](https://github.com/Akash-Sriram/morphe-google-photos/issues/96)) ([8c70a6e](https://github.com/Akash-Sriram/morphe-google-photos/commit/8c70a6ec5e1ff6bcc50ebfea5ea6c2d14d7a0c32))

## [1.19.0-dev.8](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.7...v1.19.0-dev.8) (2026-11-27)

### 🐛 Bug Fixes

* **Google Photos - Creations:** export creations to Pictures/Google Photos and refresh docs ([9b67f48](https://github.com/Akash-Sriram/morphe-google-photos/commit/9b67f48e83a83c1d188b6c06c2987679e78b5e63))

## [1.19.0-dev.7](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.6...v1.19.0-dev.7) (2026-11-27)

### 🐛 Bug Fixes

* **Google Photos - Timeline:** harden camera and custom folder filters against trashed photos ([7b8baf0](https://github.com/Akash-Sriram/morphe-google-photos/commit/7b8baf048841a82ab57097e827354e4e8703f9f7))

### ✨ New Features

* **Google Photos - Core:** consolidate into Morphe Core suite and fix Collections camera views ([e8275e1](https://github.com/Akash-Sriram/morphe-google-photos/commit/e8275e150bffe623773685603edc063ce675e230))

## [1.19.0-dev.6](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.5...v1.19.0-dev.6) (2026-11-22)

### ✨ New Features

* **Google Photos - Toolkit:** self-sustaining version-resilient pipeline and runtime structural resolver ([96878d3](https://github.com/Akash-Sriram/morphe-google-photos/commit/96878d3f708c826ab8663f092f4093cb4a07c030))

## [1.19.0-dev.5](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.4...v1.19.0-dev.5) (2026-11-22)

### 🐛 Bug Fixes

* **Google Photos - Toolkit:** handle display cutout/notch insets and fix light theme button contrast ([dd8f006](https://github.com/Akash-Sriram/morphe-google-photos/commit/dd8f006a6e4f66ec4d9fc82fcd017348987a47cb))
* **Google Photos - Toolkit:** resolve exact trash factory in ToolkitAligner and add TRASH_FACTORIES fallback ([e88b5a3](https://github.com/Akash-Sriram/morphe-google-photos/commit/e88b5a319d20cd716641adeb088d44106c027d63))

### ✨ New Features

* **Google Photos - Compat:** add Google Photos 8.2.0.1026567706 to supported versions ([65ef6b9](https://github.com/Akash-Sriram/morphe-google-photos/commit/65ef6b959cb59493d2f0a9fa11a84d30562ed797))
* **Google Photos - Gms:** add client-side GNP, gRPC, and URLConnection header spoofing for push notifications ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([fc016a0](https://github.com/Akash-Sriram/morphe-google-photos/commit/fc016a019e67aa0192c45788044d324742e09d51))
* **Google Photos - Gms:** add Cronet & GNP HTTP response logging hooks ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([10a9ca0](https://github.com/Akash-Sriram/morphe-google-photos/commit/10a9ca0604d967b0517a17d223e5520f403a9840))
* **Google Photos - Gms:** add GNP cert provider hook and bump patch version to 1.19.0-dev.5 ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([eab3812](https://github.com/Akash-Sriram/morphe-google-photos/commit/eab3812213fc1043f987f84615ac1a93af850142))
* **Google Photos - Gms:** hook Cronet UrlRequest addHeader and all HTTP header setters for GNP ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([7934f6a](https://github.com/Akash-Sriram/morphe-google-photos/commit/7934f6a02ff09a80806dc931c688da45cec61e03))
* **Google Photos:** add patch-side GNP/Chime and protobuf spoofing to gmsCoreSupportPatch ([6503b40](https://github.com/Akash-Sriram/morphe-google-photos/commit/6503b402123c77a5c67300c2763b602d255b0c47))
* **Google Photos:** spoof GNP target package name in protobuf registration payload ([0df199a](https://github.com/Akash-Sriram/morphe-google-photos/commit/0df199a81fdf82b0dbba65d22f74a0068640c5f0))
* **Google Photos - Shared:** migrate GNP/Chime registration and protobuf spoofing to universal shared patch layer ([#351](https://github.com/Akash-Sriram/morphe-google-photos/issues/351)) ([c45bb59](https://github.com/Akash-Sriram/morphe-google-photos/commit/c45bb5918de3a16c3b6bda3fa9c855a4b5f4f9cc))
* **Google Photos - Toolkit:** boost export concurrency to 6 workers, stream live bytes, and streamline notification UI ([8e03d61](https://github.com/Akash-Sriram/morphe-google-photos/commit/8e03d6181dce0a75e2176d3b6690721aade2e89a))
* **Google Photos - Toolkit:** dynamic symbol alignment and support for Google Photos 8.2.0.1026567706 ([cb24b14](https://github.com/Akash-Sriram/morphe-google-photos/commit/cb24b148fc1f45c1564505cbc563a60f0ad1df41))
* **Google Photos - Toolkit:** implement dynamic CPU thermal governor and default background execution ([1927406](https://github.com/Akash-Sriram/morphe-google-photos/commit/19274068eeeb58b6f5b737532f46bda925ee548c))
* **Google Photos - Toolkit:** implement Live Multi-Worker Progress (Option F) and Failure Recovery (Option 5) ([bbfaf92](https://github.com/Akash-Sriram/morphe-google-photos/commit/bbfaf92c6f26a1c5860253af6e6f5d1b89a2b251))
* **Google Photos - Toolkit:** one-tap quick clean presets, storage breakdown bar, and floating action bar ([92eda7a](https://github.com/Akash-Sriram/morphe-google-photos/commit/92eda7a0b602e05398e7d819080663f4a8001184))
* **Google Photos - Toolkit:** redesign Toolkit as full-screen native page with docked bottom action bar ([e6f6820](https://github.com/Akash-Sriram/morphe-google-photos/commit/e6f682017590ec07e6a6cc6d633a875f15175710))
* **Google Photos - Toolkit:** smart duplicate selection with keep best copy and cluster badges ([35c44bf](https://github.com/Akash-Sriram/morphe-google-photos/commit/35c44bf1c60f561a18e93656b5446b575868dfd0))
* **Google Photos - Toolkit:** unify minimal Material 3 styling with vector icons and fix action dispatch ([62c25d6](https://github.com/Akash-Sriram/morphe-google-photos/commit/62c25d6f5eed8bac94f0873ccda874d413151735))
* **Google Photos - Ui:** migrate Flag Manager and Diagnostics to full-screen native page on phones ([d6a54e8](https://github.com/Akash-Sriram/morphe-google-photos/commit/d6a54e85eac00ab7561f2e2321b5f5fdfafd1507))

## [1.19.0-dev.4](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.3...v1.19.0-dev.4) (2026-11-19)

### 🐛 Bug Fixes

* **Google Photos - Backup:** decouple account presence from backup toggle and synchronize state with backup_prefs ([d4fcef7](https://github.com/Akash-Sriram/morphe-google-photos/commit/d4fcef724404fb56da8af2b98b7e2a3c20890124))
* **Google Photos - Mfy:** restore stock Google Photos storefront lifecycle without artificial legacy assistant fallback ([5bc48e5](https://github.com/Akash-Sriram/morphe-google-photos/commit/5bc48e5fe90cdb2f80a665febca2049e388446dc))

### ✨ New Features

* **Google Photos - Flags:** add reels-style create tab and remix hub flags to curated registry and baseline configuration ([16b1112](https://github.com/Akash-Sriram/morphe-google-photos/commit/16b1112ceba6a776fcc58e4cc6ec362c0f0760bc))

## [1.19.0-dev.3](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.2...v1.19.0-dev.3) (2026-11-19)

### 🐛 Bug Fixes

* **Google Photos - Ci:** ensure release workflow fetches all tags for semantic-release prerelease detection ([f5230d1](https://github.com/Akash-Sriram/morphe-google-photos/commit/f5230d10f6511e762f9c82f67fedc460d32a3e4b))
* **Google Photos - Ci:** register missing dev.2 git note to allow dev.3 prerelease increment ([07df95c](https://github.com/Akash-Sriram/morphe-google-photos/commit/07df95cf7b3217d19937bcde7e8845e467312db8))
* **Google Photos - Ci:** set git identity before creating notes in release workflow ([daf3245](https://github.com/Akash-Sriram/morphe-google-photos/commit/daf3245f7f279a30e70db117963f1bfc2166b72f))
* **Google Photos - Creations:** resolve timestamp collision causing premature saved state and enhance Glide stream fallback ([dfca715](https://github.com/Akash-Sriram/morphe-google-photos/commit/dfca71530ea87e3c61a7b4e3f8fd7956d5693fec))
* **Google Photos - Engine:** stop globally patching story gatekeeper Lapqa to restore story save button ([82a4116](https://github.com/Akash-Sriram/morphe-google-photos/commit/82a411644aee6ba015e92bacd90ef7a3156a2cfc))
* **Google Photos - Fingerprints:** exclude extension class from TimelineQueryBuilderFingerprint ([fc20c49](https://github.com/Akash-Sriram/morphe-google-photos/commit/fc20c4907023a7a5132ed3393979ab0150cbaee3))
* **Google Photos - Mfy:** add 8.2 status classes (tac, tab, taa) for MFY creation tiles ([c12acf0](https://github.com/Akash-Sriram/morphe-google-photos/commit/c12acf0ead9bb12ec2ecb3d3ce23f4c32461ea51))
* **Google Photos:** preserve backed-up cloud photos when hiding camera roll ([#89](https://github.com/Akash-Sriram/morphe-google-photos/issues/89)) ([c71fe8f](https://github.com/Akash-Sriram/morphe-google-photos/commit/c71fe8f95f5a4d9a3f8728cd66f5d4a540205c40))
* **Google Photos - Stories:** notify save success lifecycle to display saved cloud checkmark icon ([3022498](https://github.com/Akash-Sriram/morphe-google-photos/commit/302249844158511c38279d85d55dc88aeaea45a1))

### ✨ New Features

* **Google Photos:** customize timeline folders and camera roll display ([#46](https://github.com/Akash-Sriram/morphe-google-photos/issues/46), [#89](https://github.com/Akash-Sriram/morphe-google-photos/issues/89)) ([3c2a55a](https://github.com/Akash-Sriram/morphe-google-photos/commit/3c2a55a4f224d8aaac4addb97909869c60590805))

## [1.19.0-dev.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.1...v1.19.0-dev.2) (2026-11-19)

### 🐛 Bug Fixes

* **Google Photos - Backup:** silence MORPHE_BACKUP loop logging and cap diagnostic session file size ([f64f326](https://github.com/Akash-Sriram/morphe-google-photos/commit/f64f32607a4e903d664088965975d0f23168fd34))
* **Google Photos - Ci:** ensure release workflow fetches all tags for semantic-release prerelease detection ([f5230d1](https://github.com/Akash-Sriram/morphe-google-photos/commit/f5230d10f6511e762f9c82f67fedc460d32a3e4b))
* **Google Photos - Creations:** resolve timestamp collision causing premature saved state and enhance Glide stream fallback ([dfca715](https://github.com/Akash-Sriram/morphe-google-photos/commit/dfca71530ea87e3c61a7b4e3f8fd7956d5693fec))
* **Google Photos - Engine:** stop globally patching story gatekeeper Lapqa to restore story save button ([82a4116](https://github.com/Akash-Sriram/morphe-google-photos/commit/82a411644aee6ba015e92bacd90ef7a3156a2cfc))
* **Google Photos - Fingerprints:** exclude extension class from TimelineQueryBuilderFingerprint ([fc20c49](https://github.com/Akash-Sriram/morphe-google-photos/commit/fc20c4907023a7a5132ed3393979ab0150cbaee3))
* **Google Photos - Gms:** resolve auto account switcher popup and enhance registered account resolution for v8.2 ([610b3fd](https://github.com/Akash-Sriram/morphe-google-photos/commit/610b3fd7a217a0aae16e81bb299a03ee4e3d392e))
* **Google Photos - Mfy:** add 8.2 status classes (tac, tab, taa) for MFY creation tiles ([c12acf0](https://github.com/Akash-Sriram/morphe-google-photos/commit/c12acf0ead9bb12ec2ecb3d3ce23f4c32461ea51))
* **Google Photos:** preserve backed-up cloud photos when hiding camera roll ([#89](https://github.com/Akash-Sriram/morphe-google-photos/issues/89)) ([c71fe8f](https://github.com/Akash-Sriram/morphe-google-photos/commit/c71fe8f95f5a4d9a3f8728cd66f5d4a540205c40))
* **Google Photos:** protect diagnostic logs and shared reports ([10b74e2](https://github.com/Akash-Sriram/morphe-google-photos/commit/10b74e2a6938d238440d79fcef9f8dd4b6ef7584))
* **Google Photos:** secure media downloads and exports ([33eb81d](https://github.com/Akash-Sriram/morphe-google-photos/commit/33eb81db9405ee61bff952b581ea6aaacf183078))
* **Google Photos - Security:** enforce LF line endings for shell scripts ([f013255](https://github.com/Akash-Sriram/morphe-google-photos/commit/f013255bff954879d98c540d6127845132bf3dd7))
* **Google Photos - Stories:** notify save success lifecycle to display saved cloud checkmark icon ([3022498](https://github.com/Akash-Sriram/morphe-google-photos/commit/302249844158511c38279d85d55dc88aeaea45a1))
* **Google Photos - Theme:** ensure solid AMOLED black background for Theme.Photos.ThemedTransparent ([5079063](https://github.com/Akash-Sriram/morphe-google-photos/commit/5079063231663e7c179eeb4b69c3fe54ffbaae03))
* **Google Photos - Toolkit:** update v8.2 obfuscation mappings, direct restore interface, and media engine hooks ([6250831](https://github.com/Akash-Sriram/morphe-google-photos/commit/6250831fb2b2ce97ba54730bc107d5bc94a3566c))

### ✨ New Features

* **Google Photos - Compat:** add Google Photos v8.1.0.1023737660 target ([c282625](https://github.com/Akash-Sriram/morphe-google-photos/commit/c2826259fc4fac278247d2d843931ccd1801d5aa))
* **Google Photos:** add support and fix fingerprints for 8.2.0.1023899193 ([a26dd0f](https://github.com/Akash-Sriram/morphe-google-photos/commit/a26dd0f2b138605e3ffe2225715059c989a488d4))
* **Google Photos:** customize timeline folders and camera roll display ([#46](https://github.com/Akash-Sriram/morphe-google-photos/issues/46), [#89](https://github.com/Akash-Sriram/morphe-google-photos/issues/89)) ([3c2a55a](https://github.com/Akash-Sriram/morphe-google-photos/commit/3c2a55a4f224d8aaac4addb97909869c60590805))

### 🚀 Updated App Support

* **Google Photos - Compat:** next app version release ([cac0487](https://github.com/Akash-Sriram/morphe-google-photos/commit/cac0487f6409d11fdd7dce50db27e07b167ba11c))

## [1.19.0-dev.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.19.0-dev.1...v1.19.0-dev.2) (2026-11-18)

### 🐛 Bug Fixes

* **Google Photos - Backup:** silence MORPHE_BACKUP loop logging and cap diagnostic session file size ([f64f326](https://github.com/Akash-Sriram/morphe-google-photos/commit/f64f32607a4e903d664088965975d0f23168fd34))
* **Google Photos - Gms:** resolve auto account switcher popup and enhance registered account resolution for v8.2 ([610b3fd](https://github.com/Akash-Sriram/morphe-google-photos/commit/610b3fd7a217a0aae16e81bb299a03ee4e3d392e))
* **Google Photos:** protect diagnostic logs and shared reports ([10b74e2](https://github.com/Akash-Sriram/morphe-google-photos/commit/10b74e2a6938d238440d79fcef9f8dd4b6ef7584))
* **Google Photos:** secure media downloads and exports ([33eb81d](https://github.com/Akash-Sriram/morphe-google-photos/commit/33eb81db9405ee61bff952b581ea6aaacf183078))
* **Google Photos - Security:** enforce LF line endings for shell scripts ([f013255](https://github.com/Akash-Sriram/morphe-google-photos/commit/f013255bff954879d98c540d6127845132bf3dd7))
* **Google Photos - Theme:** ensure solid AMOLED black background for Theme.Photos.ThemedTransparent ([5079063](https://github.com/Akash-Sriram/morphe-google-photos/commit/5079063231663e7c179eeb4b69c3fe54ffbaae03))
* **Google Photos - Toolkit:** update v8.2 obfuscation mappings, direct restore interface, and media engine hooks ([6250831](https://github.com/Akash-Sriram/morphe-google-photos/commit/6250831fb2b2ce97ba54730bc107d5bc94a3566c))

### ✨ New Features

* **Google Photos - Compat:** add Google Photos v8.1.0.1023737660 target ([c282625](https://github.com/Akash-Sriram/morphe-google-photos/commit/c2826259fc4fac278247d2d843931ccd1801d5aa))
* **Google Photos:** add support and fix fingerprints for 8.2.0.1023899193 ([a26dd0f](https://github.com/Akash-Sriram/morphe-google-photos/commit/a26dd0f2b138605e3ffe2225715059c989a488d4))

### 🚀 Updated App Support

* **Google Photos - Compat:** next app version release ([cac0487](https://github.com/Akash-Sriram/morphe-google-photos/commit/cac0487f6409d11fdd7dce50db27e07b167ba11c))

## [1.19.0-dev.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0...v1.19.0-dev.1) (2026-11-18)

### 🐛 Bug Fixes

* **Google Photos - Avatar:** resolve redraw loop via bitmap reference tracking and purge default blue silhouette cache ([f1ded3a](https://github.com/Akash-Sriram/morphe-google-photos/commit/f1ded3ad7ca316fd8a606fed21ced126de5c8414))
* **Google Photos - Backup:** support v8.1 continuation type for loadCreationsMethod ([78ec682](https://github.com/Akash-Sriram/morphe-google-photos/commit/78ec6829bb39b0a828a7cc3c13ef295ac53a8e46))
* **Google Photos - Gms:** add missing imports for Map and Bundle ([3833227](https://github.com/Akash-Sriram/morphe-google-photos/commit/3833227b0eaad5c47f5f863ea52bdda69fa22534))
* **Google Photos - Gms:** organically sanitize GmsCore backup settings and remove UI suppression ([a0a64d8](https://github.com/Akash-Sriram/morphe-google-photos/commit/a0a64d897cf778cbba7a2a4f1a47176e84f5a5f3))
* **Google Photos - Gms:** use invoke-static/range for Luvh.a hooks ([1e69f24](https://github.com/Akash-Sriram/morphe-google-photos/commit/1e69f24d244aa6701eb117beaef5e7720270cb57))
* **Google Photos:** make GmsCore backup account resolution linear to prevent verifier error ([78b1f17](https://github.com/Akash-Sriram/morphe-google-photos/commit/78b1f17ba7c1065f406f869dc0615279f87e18fd))
* **Google Photos:** prevent SpoofFeaturesPatch from false-matching BackupSettingsDialogUiState and forcing showAccountDialog ([b9e155b](https://github.com/Akash-Sriram/morphe-google-photos/commit/b9e155b4c9283b0029f2afc9a3fb9eed60d34cb1))
* **Google Photos:** remove erroneous return hooks and streamline Luvh entry sanitization ([76a0b8e](https://github.com/Akash-Sriram/morphe-google-photos/commit/76a0b8edfa951b5cf13d0afaaad5c5b6772ec936))
* **Google Photos - Theme:** prevent transparent Gemini consent dialog in AMOLED dark theme ([#86](https://github.com/Akash-Sriram/morphe-google-photos/issues/86)) ([936a933](https://github.com/Akash-Sriram/morphe-google-photos/commit/936a93328d2024fd71f69aae9778cf8ec6cf7e67))

### ✨ New Features

* **Google Photos:** add support for Google Photos 8.1.0.1020990585 ([c0e8046](https://github.com/Akash-Sriram/morphe-google-photos/commit/c0e80467c8c3c5d1ca0d666108fc47c380aeb78b))
* **Google Photos - Compat:** mark Google Photos 8.1.0 as experimental target ([6cb7958](https://github.com/Akash-Sriram/morphe-google-photos/commit/6cb7958d2dc297833ec9c06c0987bd4e2a7924d2))
* **Google Photos - Compat:** set Google Photos 8.1.0.1020990585 as supported target ([9eef2ef](https://github.com/Akash-Sriram/morphe-google-photos/commit/9eef2efc731bef1dd70d29b0eb0aec10190332b0))
* **Google Photos - Create:** modernize Create tab button renderer hook for v8.1 ([1b063a3](https://github.com/Akash-Sriram/morphe-google-photos/commit/1b063a30542a791fc4d6965b40ef48e8ad7404e3))
* **Google Photos - Gms:** add live backup diagnostics, state sanitization, and LaunchedEffect probe ([49ad424](https://github.com/Akash-Sriram/morphe-google-photos/commit/49ad424c062562043a2576972288e2d14a3423c3))
* **Google Photos - Gms:** fix GmsCore backup account resolution on MicroG/LineageOS ([5e823cc](https://github.com/Akash-Sriram/morphe-google-photos/commit/5e823cc59a9f272bf05780f9f31b9ffc081efa10))
* **Google Photos - Gms:** integrate 'Keep official package name' option into GmsCore support ([#87](https://github.com/Akash-Sriram/morphe-google-photos/issues/87), [#80](https://github.com/Akash-Sriram/morphe-google-photos/issues/80)) ([8f43d16](https://github.com/Akash-Sriram/morphe-google-photos/commit/8f43d16e64f8102a1e79b5cfcc98fb3b21f27627))

### 🚀 Updated App Support

* **Google Photos - Compat:** next app version release ([3504a9e](https://github.com/Akash-Sriram/morphe-google-photos/commit/3504a9eba85792fdaf141f9b633e4301f6e92912))

## [1.18.0-dev.9](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.8...v1.18.0-dev.9) (2026-11-16)

### 🐛 Bug Fixes

* **Google Photos - Theme:** prevent transparent Gemini consent dialog in AMOLED dark theme ([#86](https://github.com/Akash-Sriram/morphe-google-photos/issues/86)) ([936a933](https://github.com/Akash-Sriram/morphe-google-photos/commit/936a93328d2024fd71f69aae9778cf8ec6cf7e67))

### ✨ New Features

* **Google Photos - Backup:** add "Upload photos only" toggle — skip videos in automatic backup ([#82](https://github.com/Akash-Sriram/morphe-google-photos/issues/82)) ([c1af957](https://github.com/Akash-Sriram/morphe-google-photos/commit/c1af9571d3820bb9c1cb0b266d3928803883a2a0))
* **Google Photos - Engine:** render organic wavy scrapbook shapes and Google Sans typography for memory cards ([dac931c](https://github.com/Akash-Sriram/morphe-google-photos/commit/dac931cae0875aa03cb186031623ae45720ddbcb))
* **Google Photos - Gms:** enable MicroG-RE live Phenotype sync and remove hardcoded flag defaults ([7390ceb](https://github.com/Akash-Sriram/morphe-google-photos/commit/7390ceb2b072520967cedc2660a5fe24463b5392))
* **Google Photos - Gms:** integrate 'Keep official package name' option into GmsCore support ([#87](https://github.com/Akash-Sriram/morphe-google-photos/issues/87), [#80](https://github.com/Akash-Sriram/morphe-google-photos/issues/80)) ([8f43d16](https://github.com/Akash-Sriram/morphe-google-photos/commit/8f43d16e64f8102a1e79b5cfcc98fb3b21f27627))

## [1.18.0-dev.8](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.7...v1.18.0-dev.8) (2026-11-13)

### 🐛 Bug Fixes

* **Google Photos - Avatar,Notifications:** resolve v8 avatar click crash, restore Google One Blue Aura Ring, and suppress 24h notification nag ([#80](https://github.com/Akash-Sriram/morphe-google-photos/issues/80), [#81](https://github.com/Akash-Sriram/morphe-google-photos/issues/81)) ([1b30afc](https://github.com/Akash-Sriram/morphe-google-photos/commit/1b30afc8fa22ae39dbbdea0784a2050f63448108))

### ✨ New Features

* **Google Photos - Flags:** update base phenotype configuration to official Google Photos v8.0 snapshot ([e246d89](https://github.com/Akash-Sriram/morphe-google-photos/commit/e246d89872c49e56d0134ccb66edbcdac36b59a4))

## [1.18.0-dev.8](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.7...v1.18.0-dev.8) (2026-11-13)

### 🐛 Bug Fixes

* **Google Photos - Avatar,Notifications:** resolve v8 avatar click crash, restore Google One Blue Aura Ring, and suppress 24h notification nag ([#80](https://github.com/Akash-Sriram/morphe-google-photos/issues/80), [#81](https://github.com/Akash-Sriram/morphe-google-photos/issues/81)) ([1b30afc](https://github.com/Akash-Sriram/morphe-google-photos/commit/1b30afc8fa22ae39dbbdea0784a2050f63448108))

### ✨ New Features

* **Google Photos - Flags:** update base phenotype configuration to official Google Photos v8.0 snapshot ([e246d89](https://github.com/Akash-Sriram/morphe-google-photos/commit/e246d89872c49e56d0134ccb66edbcdac36b59a4))

## [1.18.0-dev.8](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.7...v1.18.0-dev.8) (2026-11-13)

### 🐛 Bug Fixes

* **Google Photos - Avatar,Notifications:** resolve v8 avatar click crash, restore Google One Blue Aura Ring, and suppress 24h notification nag ([#80](https://github.com/Akash-Sriram/morphe-google-photos/issues/80), [#81](https://github.com/Akash-Sriram/morphe-google-photos/issues/81)) ([1b30afc](https://github.com/Akash-Sriram/morphe-google-photos/commit/1b30afc8fa22ae39dbbdea0784a2050f63448108))

## [1.18.0-dev.7](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.6...v1.18.0-dev.7) (2026-11-11)

### ✨ New Features

* **Google Photos - Models:** add experimental support for low-tier phones in AI editing pipelines ([#72](https://github.com/Akash-Sriram/morphe-google-photos/issues/72)) ([72bfd1b](https://github.com/Akash-Sriram/morphe-google-photos/commit/72bfd1bb1de36159fa96b2d30b8ce8731c8e6534))

## [1.18.0-dev.6](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.5...v1.18.0-dev.6) (2026-11-11)

### 🐛 Bug Fixes

* **Google Photos - Avatar:** resolve account switch profile photo sync and restore collections v2 shelves ([b43384b](https://github.com/Akash-Sriram/morphe-google-photos/commit/b43384b7cd261eac65361cb11ded68ce7cd6e790))

## [1.18.0-dev.5](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.4...v1.18.0-dev.5) (2026-11-09)

### 🐛 Bug Fixes

* **Google Photos - Lens:** spoof authentic caller package for OneLens IPC handshake ([#77](https://github.com/Akash-Sriram/morphe-google-photos/issues/77)) ([d27dec4](https://github.com/Akash-Sriram/morphe-google-photos/commit/d27dec4de071e9ccab9001a15b6602dea33a2ab7))

## [1.18.0-dev.4](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.3...v1.18.0-dev.4) (2026-11-07)

### 🐛 Bug Fixes

* **Google Photos:** mask modern pixel features for genuine pixels and preserve stock passthrough ([#75](https://github.com/Akash-Sriram/morphe-google-photos/issues/75)) ([d5cef7e](https://github.com/Akash-Sriram/morphe-google-photos/commit/d5cef7e174f25726738a576368be59af56bbbd28))

## [1.18.0-dev.3](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.2...v1.18.0-dev.3) (2026-11-07)

### 🐛 Bug Fixes

* **Google Photos:** resolve status enum type for camera unbacked badge ([#75](https://github.com/Akash-Sriram/morphe-google-photos/issues/75)) ([c859ffa](https://github.com/Akash-Sriram/morphe-google-photos/commit/c859ffa49ad0e797cae95e6ac6501de3bcf3ff19))

## [1.18.0-dev.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.18.0-dev.1...v1.18.0-dev.2) (2026-11-07)

### 🐛 Bug Fixes

* **Google Photos - Toolkit:** restore 7.99.0 symbol candidates to support older app versions ([#73](https://github.com/Akash-Sriram/morphe-google-photos/issues/73)) ([408a3dc](https://github.com/Akash-Sriram/morphe-google-photos/commit/408a3dc372db20921163b65003b50290f80b1518))

### ✨ New Features

* **Google Photos:** implement compact navigation bar in Morphe Settings ([#74](https://github.com/Akash-Sriram/morphe-google-photos/issues/74)) ([71f489e](https://github.com/Akash-Sriram/morphe-google-photos/commit/71f489ebc4c124fd2ef119f958977cfa605fd6eb))

## [1.18.0-dev.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.10...v1.18.0-dev.1) (2026-11-04)

### 🐛 Bug Fixes

* **Google Photos:** enable Compose Morphe settings entry unconditionally and index backup queries ([7d09a0a](https://github.com/Akash-Sriram/morphe-google-photos/commit/7d09a0acdeae652a3a0f0fa80fee68af31bcdbf6))
* **Google Photos:** resolve tune icon dynamically and index skottie fingerprints ([aff2d57](https://github.com/Akash-Sriram/morphe-google-photos/commit/aff2d57e33f57aee57f1fa3789842e9d6e252ba3))
* **Google Photos:** ensure backup quality row is visible in compose settings under auto mode ([591139c](https://github.com/Akash-Sriram/morphe-google-photos/commit/591139c97c4c662a42f2674951f7a9bc78b465df))
* **Google Photos - Release:** remove package.json release block and use .releaserc for dev prereleases ([12cbdf2](https://github.com/Akash-Sriram/morphe-google-photos/commit/12cbdf23300707751cbdda38a1a4b4cd4e7f8c2d))

### ✨ New Features

* **Google Photos:** add support and fix fingerprints for 8.0.0.1011730683 ([2396a3b](https://github.com/Akash-Sriram/morphe-google-photos/commit/2396a3b9cc32cb071788a5502caf42f4d7f4fb78))

### 🚀 Updated App Support

* **Google Photos - Compat:** next app version release ([e2cef9a](https://github.com/Akash-Sriram/morphe-google-photos/commit/e2cef9a5439470f83dc7854ec429ddb6c8ea09ee))

### 🔧 Improvements

* **Google Photos - Engine:** anchor Skottie font loader and uri resolver via class fingerprints ([5601466](https://github.com/Akash-Sriram/morphe-google-photos/commit/56014664da91a781f3e605ef30a140f28fd8cbf7))

## [1.17.10](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.9...v1.17.10) (2026-11-04)

### 🐛 Bug Fixes

* **Google Photos - Ui:** prevent flag count tab overflow with auto-sizing and rename to Custom Flags ([#68](https://github.com/Akash-Sriram/morphe-google-photos/issues/68)) ([5621b4f](https://github.com/Akash-Sriram/morphe-google-photos/commit/5621b4fd2592cc48523b9ef10034510fb897d033))

### ✨ New Features

* **Google Photos - Branding:** support custom app name and rename patch to Custom branding ([#69](https://github.com/Akash-Sriram/morphe-google-photos/issues/69)) ([ccf258e](https://github.com/Akash-Sriram/morphe-google-photos/commit/ccf258eddc7319ffb7ba556c28e3deeeee74194e))

## [1.17.9](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.8...v1.17.9) (2026-11-04)

### 🐛 Bug Fixes

* **Google Photos - Location:** fix map re-entry ANR, optimize UI performance, and guard missing mapbox styles ([#67](https://github.com/Akash-Sriram/morphe-google-photos/issues/67)) ([32f34b4](https://github.com/Akash-Sriram/morphe-google-photos/commit/32f34b44b6ba5b540676954e493d3f893a27c506))

### ✨ New Features

* **Google Photos - Spoof:** add patch-level profile selection option for minimal builds ([47a5268](https://github.com/Akash-Sriram/morphe-google-photos/commit/47a5268990d4bea48b3aba3f45c2cb492ff1f389))

## [1.17.8](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.7...v1.17.8) (2026-11-03)

### ✨ New Features

* **Google Photos:** add original device profile, fix crash on Android 12+, update documentation ([c763717](https://github.com/Akash-Sriram/morphe-google-photos/commit/c763717118e1a078e89ff0de450e96139f3ef018)), closes [#63](https://github.com/Akash-Sriram/morphe-google-photos/issues/63) [#64](https://github.com/Akash-Sriram/morphe-google-photos/issues/64) [#62](https://github.com/Akash-Sriram/morphe-google-photos/issues/62)

## [1.17.7](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.6...v1.17.7) (2026-11-02)

### ✨ New Features

* **Google Photos - Settings:** add static Pixel XL and Pixel 5 device profile override options ([ee4a12c](https://github.com/Akash-Sriram/morphe-google-photos/commit/ee4a12ceefafd65a2a0c1c47e92744642eb0f2d9))
* **Google Photos - Spoof:** add dynamic Auto-Sync profile switching matching backup quality ([10364c6](https://github.com/Akash-Sriram/morphe-google-photos/commit/10364c6f404d2a743f4581ab38bf2fe6fc0aa49d))

## [1.17.6](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.5...v1.17.6) (2026-11-01)

### 🐛 Bug Fixes

* **Google Photos - Toolkit:** make quota-item exports re-upload as new quota-free items ([#56](https://github.com/Akash-Sriram/morphe-google-photos/issues/56)) ([636440f](https://github.com/Akash-Sriram/morphe-google-photos/commit/636440f8de58941b0bf5f32a5077b30c0a9c4cb3))

## [1.17.5](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.4...v1.17.5) (2026-11-01)

### 🐛 Bug Fixes

* **Google Photos - Creations:** separate MFY and story save reset, redirect exports to Pictures, and refine settings UI ([67c2208](https://github.com/Akash-Sriram/morphe-google-photos/commit/67c22085ee67774eddc2f0fc789edb5916a7b000))

## [1.17.4](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.3...v1.17.4) (2026-11-01)

### 🐛 Bug Fixes

* **Google Photos - Ui:** wrap overview chips in HorizontalScrollView and center single-line text ([328c526](https://github.com/Akash-Sriram/morphe-google-photos/commit/328c526c36b939297c9c3da182f739b964750ee9))

## [1.17.3](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.2...v1.17.3) (2026-11-01)

### 🐛 Bug Fixes

* **Google Photos - Mfy:** enable Made For You feature flags in Photos Features to restore creations carousel ([a501946](https://github.com/Akash-Sriram/morphe-google-photos/commit/a5019468442b6f27051dc4baa513575c70f08020))

## [1.17.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.1...v1.17.2) (2026-11-01)

### 🐛 Bug Fixes

* **Google Photos - Creations:** restore MFY save check state on registry clear and fix sync branch ([efe12b8](https://github.com/Akash-Sriram/morphe-google-photos/commit/efe12b8fc22275db406b92dc5dfab91e5d2c45ea))

## [1.17.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.17.0...v1.17.1) (2026-11-01)

### 🐛 Bug Fixes

* **Google Photos - Mdd:** prevent fatal bvrh MDD_MODEL_CONTROL crash and harden manifest seeding ([d9f88a3](https://github.com/Akash-Sriram/morphe-google-photos/commit/d9f88a3ec85932602f1ec86fe0bb6283705e0446))
* **Google Photos - Toolkit:** fix DCIM export failures, add bearer auth download, error inspection and retry ([31ab08f](https://github.com/Akash-Sriram/morphe-google-photos/commit/31ab08f9779ac4129e0057631d4d61a5f070ac3d))

## [1.17.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.16.1...v1.17.0) (2026-10-30)

### 🐛 Bug Fixes

* **Google Photos - Deps:** bump undici to 6.29.1 and ip-address to 10.7.5 to resolve Dependabot alerts ([2c512f6](https://github.com/Akash-Sriram/morphe-google-photos/commit/2c512f63fb76c1432727ee8bfac5dde18bfabb30))
* **Google Photos - Phenotype:** restore official baseline values on custom flag removal and align curated registry ([9da405c](https://github.com/Akash-Sriram/morphe-google-photos/commit/9da405ccf11b17b633d7ccddac57bd7e722f058f))

### ✨ New Features

* **Google Photos - Flag Manager:** add clear saved creations registry action to options menu ([09d7951](https://github.com/Akash-Sriram/morphe-google-photos/commit/09d7951e08810e42b3430cdd4de1e76f329670eb))
* **Google Photos - Patches:** align fingerprints, GmsCore support, and AMOLED theme hooks ([6722bce](https://github.com/Akash-Sriram/morphe-google-photos/commit/6722bce1191568bcd2de7f703bde3082fd896969))
* **Google Photos - Settings:** integrate native Morphe settings item with Material 3 Expressive styling ([b45a1ed](https://github.com/Akash-Sriram/morphe-google-photos/commit/b45a1ed00d606eb3a085c02bf72332f17fe4fbdf))
* **Google Photos - Toolkit:** enhance native toolkit dialog and local creation downloader ([d30aed3](https://github.com/Akash-Sriram/morphe-google-photos/commit/d30aed30e2885b5b78110c5491132e40ee273f21))

### 🚀 Updated App Support

* **Google Photos - Compat:** next app version release ([59e66b8](https://github.com/Akash-Sriram/morphe-google-photos/commit/59e66b8a6603a93eb7a810b1495106a9a5027b3e))

## [1.16.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.16.0...v1.16.1) (2026-10-26)

### 🐛 Bug Fixes

* **Google Photos - Seeder:** exclude non-ML promo assets and prevent model health revert ([#44](https://github.com/Akash-Sriram/morphe-google-photos/issues/44)) ([28214c4](https://github.com/Akash-Sriram/morphe-google-photos/commit/28214c4c349282794ae0f8e2a42c8f18cb086ff8))
* **Google Photos - Theme:** ensure translucent expander windows retain transparent background in night mode ([#45](https://github.com/Akash-Sriram/morphe-google-photos/issues/45)) ([4c45121](https://github.com/Akash-Sriram/morphe-google-photos/commit/4c45121b7743ec570b1c7fda142c25263e460c79))
* **Google Photos - Theme:** preserve transparent window background on bottom sheet and translucent dialogs ([#45](https://github.com/Akash-Sriram/morphe-google-photos/issues/45)) ([856db4d](https://github.com/Akash-Sriram/morphe-google-photos/commit/856db4d9893081e715a483f8ecaf241338d38579))

## [1.16.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.15.4...v1.16.0) (2026-10-25)

### 🐛 Bug Fixes

* **Google Photos - Backup:** decouple camera home feed visibility from auto-backup ([#41](https://github.com/Akash-Sriram/morphe-google-photos/issues/41)) ([256bbcf](https://github.com/Akash-Sriram/morphe-google-photos/commit/256bbcf010e90e3d8f22801ca91ac7be8c767d8f))
* **Google Photos - Creations:** compile empty creations skip with move-object/16 and remove false hero save trigger ([436561a](https://github.com/Akash-Sriram/morphe-google-photos/commit/436561a202fefb02121df0aa41ed938b2901be8c))
* **Google Photos - Creations:** resolve Glide RequestManager and prioritize active account for creation save ([a026c1d](https://github.com/Akash-Sriram/morphe-google-photos/commit/a026c1dc6be971c1b190cced24f98533d5c67505))
* **Google Photos - Engine:** safeguard ByteSizeFeature against 0-byte or corrupted media items ([1ff1022](https://github.com/Akash-Sriram/morphe-google-photos/commit/1ff1022ab1441bd351063b7f6d476af469c4ba30))
* **Google Photos - Gms:** bypass permission coordinator concurrent request guard ([#42](https://github.com/Akash-Sriram/morphe-google-photos/issues/42)) ([2722702](https://github.com/Akash-Sriram/morphe-google-photos/commit/2722702ce2441b5ed80a158e9938319e62bab346))
* **Google Photos - Theme:** restore card container contrast on pure black AMOLED background ([7b59155](https://github.com/Akash-Sriram/morphe-google-photos/commit/7b5915576e50b07f21daff9d3556a279d165e151))
* **Google Photos - Theme:** strictly isolate AMOLED theme to dark mode and protect light mode ([36d2e22](https://github.com/Akash-Sriram/morphe-google-photos/commit/36d2e220dbe314dbd57c25c7733ea5fae030aa04))
* **Google Photos - Theme:** support Android 12+/14+ dynamic themes and compose surfaces in AMOLED dark theme ([e45efc7](https://github.com/Akash-Sriram/morphe-google-photos/commit/e45efc7612949608af1e1de496a3679d7ffb5ace))
* **Google Photos - Toolkit:** auto-purge orphan local media records in media table ([487e32a](https://github.com/Akash-Sriram/morphe-google-photos/commit/487e32a466045abafbee7b917d3974322e3a2b62))
* **Google Photos - Toolkit:** auto-resync in_camera_folder state from local_media to media table ([dc57f3e](https://github.com/Akash-Sriram/morphe-google-photos/commit/dc57f3e530662c74783d4baef84a69eba9e5e171))
* **Google Photos - Toolkit:** enable WAL mode on sqlite database connections for concurrency resilience ([10892f1](https://github.com/Akash-Sriram/morphe-google-photos/commit/10892f1b9ed223d7930de004143f5f2e7b744bfe))

### ✨ New Features

* **Google Photos - Creations:** enable Create tab Made For You section and fix creation save pipeline ([a86a8d6](https://github.com/Akash-Sriram/morphe-google-photos/commit/a86a8d6944b7e4bfff0ef473b42f7518f17c5766))
* **Google Photos - Models:** add SHA-1 cryptographic integrity validation and self-healing engine ([#44](https://github.com/Akash-Sriram/morphe-google-photos/issues/44)) ([f45d100](https://github.com/Akash-Sriram/morphe-google-photos/commit/f45d100468d4162ff0c20eefdd0dc26582eaa308))
* **Google Photos - Phenotype:** update baseline to official Photos 7.98 and bump seed version to 1792807800 ([471b3d0](https://github.com/Akash-Sriram/morphe-google-photos/commit/471b3d0d88112021522e4609111b4829d781f823))
* **Google Photos - Toolkit:** add ToolkitAligner for automated Glide/RemoteMediaModel alignment ([7ed80a4](https://github.com/Akash-Sriram/morphe-google-photos/commit/7ed80a4aeebefce3b9f2b945ebc18f16fb851309))

### 🚀 Updated App Support

* **Google Photos - Compat:** add target support for Photos version 7.98.0.1001971222 ([c31bfd4](https://github.com/Akash-Sriram/morphe-google-photos/commit/c31bfd4a3f96ff992bf69e392ee88fbe2226157d))
* **Google Photos - Compat:** next app version release ([4cc185e](https://github.com/Akash-Sriram/morphe-google-photos/commit/4cc185ef362d837e83e59c5aa219b9d9ee94515b))

## [1.15.4](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.15.3...v1.15.4) (2026-10-17)

### 🐛 Bug Fixes

* **Google Photos - Toolkit:** gate Locked Folder behind biometric prompt, enable silent unlock, and enforce components mode ([761d43f](https://github.com/Akash-Sriram/morphe-google-photos/commit/761d43ff5dcc06fb991bdb3ce9df0dd756818969)), closes [#37](https://github.com/Akash-Sriram/morphe-google-photos/issues/37)

## [1.15.3](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.15.2...v1.15.3) (2026-10-16)

### 🐛 Bug Fixes

* **Google Photos - Toolkit:** restore unlocked Locked Folder items to cloud library and fix dialog warning ([834a370](https://github.com/Akash-Sriram/morphe-google-photos/commit/834a37027e266863fc5ad8b0ae909a776f18165f))
* **Google Photos - Ui:** introduce tablet studio layout and filter controls ([6ed8e1f](https://github.com/Akash-Sriram/morphe-google-photos/commit/6ed8e1f77a8b97af82172e61108fa57e7c9ea3fb))

## [1.15.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.15.1...v1.15.2) (2026-10-16)

### 🐛 Bug Fixes

* **Google Photos - Toolkit:** validate core media loader and resolve features request for locked folder unlock ([ecd9241](https://github.com/Akash-Sriram/morphe-google-photos/commit/ecd9241f3eebdb8610720eca584f33e973527c7d))

## [1.15.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.15.0...v1.15.1) (2026-10-16)

### 🐛 Bug Fixes

* **Google Photos - Gms:** resolve Official package name patch conflict with GmsCore support ([#35](https://github.com/Akash-Sriram/morphe-google-photos/issues/35)) ([5ef31c9](https://github.com/Akash-Sriram/morphe-google-photos/commit/5ef31c925606b40745253ea345e694531ebe8e40))
* **Google Photos - Ui:** dynamically update active navigation dock tab and dialog switching ([#34](https://github.com/Akash-Sriram/morphe-google-photos/issues/34)) ([9b99977](https://github.com/Akash-Sriram/morphe-google-photos/commit/9b9997712c137b7869023f7daedc0f74433638b3))

## [1.15.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.14.4...v1.15.0) (2026-10-15)

### 🚀 Updated App Support

* **Google Photos:** Add support for v7.97.0.997578476 ([ad8039a](https://github.com/Akash-Sriram/morphe-google-photos/commit/ad8039a2630226babc9f5e5e2fa0971acfc35dd2))

### ✨ New Features

* **Google Photos - Toolkit:** Introduce Morphe Toolkit in Photos Settings for batch cloud trash, restore, archive, personal/shared album management, and DCIM export ([04d6868](https://github.com/Akash-Sriram/morphe-google-photos/commit/04d68687248536b0136fb1a5ce13b9aa34613170))
* **Google Photos - Toolkit:** Photo inspector & comparison modal with difference hash (dHash) visual similarity clustering ([50931df](https://github.com/Akash-Sriram/morphe-google-photos/commit/50931df181f77e99239d95f763905367e53df041))
* **Google Photos - Toolkit:** Direct biometric unlock for Locked Folder with local-vs-cloud storage backup status notices ([899da3e](https://github.com/Akash-Sriram/morphe-google-photos/commit/899da3eccfb41c6690829409288b99babf4f620d))
* **Google Photos - Diagnostics:** In-app universal diagnostic log viewer with severity/scope filters, noise suppression, and one-tap GitHub report export ([85197e9](https://github.com/Akash-Sriram/morphe-google-photos/commit/85197e9af6911f6750ebb9b0299af2e47d590b12))
* **Google Photos - Flags:** Add `components` option to choose between Flag Manager, Morphe Toolkit, or both ([19f0a62](https://github.com/Akash-Sriram/morphe-google-photos/commit/19f0a622192b40c5d76c834cb43bb86a74918aec))
* **Google Photos - UI:** Unify Material 3 styling, search inputs, dialog geometries, and add a dedicated terminal console vector icon ([ea345e1](https://github.com/Akash-Sriram/morphe-google-photos/commit/ea345e128ae34cbe90bc2614b7e1ce8e11a684b7), [14652a8](https://github.com/Akash-Sriram/morphe-google-photos/commit/14652a8c3d0f046b043c9ba81b7e289bf592c3a7))

### 🐛 Bug Fixes

* **Google Photos - Patches:** Consolidate patch registry into 8 core patches and integrate Play Store update blocker directly into `Official package name` ([5a59076](https://github.com/Akash-Sriram/morphe-google-photos/commit/5a590760f3817f7d1b3294c7b88ec7b09c6ae983))
* **Google Photos - UI:** Dynamically adapt floating pill launchers to system navigation bar and gesture insets ([c11bb7c](https://github.com/Akash-Sriram/morphe-google-photos/commit/c11bb7c4ad11c3a1bc7b561c72369b9f227fdaa9))
* **Google Photos - Gms:** Automatically rename all package and component permissions during package name changes ([cc4ba67](https://github.com/Akash-Sriram/morphe-google-photos/commit/cc4ba676334e4b8d6ce4707bcfdfaa7a95fca51f))
* **Google Photos - Flags:** Remove obsolete and dead legacy flags purged by upstream Google servers ([738c08b](https://github.com/Akash-Sriram/morphe-google-photos/commit/738c08b23073b58cc4ab8450cf4bdac218399f7b))

## [1.14.4](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.14.3...v1.14.4) (2026-10-12)

### 🐛 Bug Fixes

* **Google Photos - Backup:** initialize missing notification channels on startup to prevent JobScheduler crash ([1ee0725](https://github.com/Akash-Sriram/morphe-google-photos/commit/1ee072577222a1e59fcebfcf624174daacecc3a4)), closes [#32](https://github.com/Akash-Sriram/morphe-google-photos/issues/32)

## [1.14.3](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.14.2...v1.14.3) (2026-10-09)

### 🐛 Bug Fixes

* **Google Photos - Localcreationdownloader:** Samsung specific optimization for local story and creation downloads ([aae1dc0](https://github.com/Akash-Sriram/morphe-google-photos/commit/aae1dc092c5d1b135290c646c621030904d008fc))

## [1.14.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.14.1...v1.14.2) (2026-10-08)

### 🐛 Bug Fixes

* **Google Photos - Localcreationdownloader:** transition hero creation button from saving to saved state ([f2c08c8](https://github.com/Akash-Sriram/morphe-google-photos/commit/f2c08c8e9d61e96d20737a209e73b546f454b07c))

## [1.14.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.14.0...v1.14.1) (2026-10-08)

### 🐛 Bug Fixes

* **Google Photos - Seeder:** prevent PhotosModelSeeder from overwriting phenotype flags ([4307a0f](https://github.com/Akash-Sriram/morphe-google-photos/commit/4307a0f1fe8b904822cb11e0b7054f92bbf8df08))

## [1.14.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.13.4...v1.14.0) (2026-10-08)

### 🐛 Bug Fixes

* **Google Photos - Deps:** bump ip-address to 10.7.1 to resolve CVE-2026-101912 ([22b2382](https://github.com/Akash-Sriram/morphe-google-photos/commit/22b23823879541722763f7f7f036c3c88b09c884))
* **Google Photos - Deps:** bump postcss-selector-parser, http-cache-semantics, brace-expansion, undici to resolve Dependabot alerts ([db857be](https://github.com/Akash-Sriram/morphe-google-photos/commit/db857be6561a75a631ebd00c3e9ef999a3372776))
* **Google Photos - Localcreationdownloader:** add video/animation export support and fix MFY state flow update ([a76113a](https://github.com/Akash-Sriram/morphe-google-photos/commit/a76113a63f0f6a19ac7dfec6fd8a8aa859bd4156))
* **Google Photos - Localcreationdownloader:** fix mark as saved state tracking for Create tab hero cards ([1dc1ce5](https://github.com/Akash-Sriram/morphe-google-photos/commit/1dc1ce59c31d20b8843c2d9f7108a1324835e3bb))
* **Google Photos - Localcreationdownloader:** remove Lamfd read-state hooks to prevent auto-downloading memories on view ([c58c3bd](https://github.com/Akash-Sriram/morphe-google-photos/commit/c58c3bd18d54562b9022f44ac6af19d8033bb086))
* **Google Photos - Localcreationdownloader:** remove toast popup for silent creation saves ([e2cf941](https://github.com/Akash-Sriram/morphe-google-photos/commit/e2cf941a0038a5476e523fc80a48ad78ba52bf10))

### ✨ New Features

* **Google Photos - Compat:** omit explicit versionCodes restriction from target specification ([2b7afd2](https://github.com/Akash-Sriram/morphe-google-photos/commit/2b7afd21c2912507760193f8b7c41dd4c6983449))
* **Google Photos - Compat:** update target specification to template latest spec with SupportedAbi and ApkFileType ([d9cdb89](https://github.com/Akash-Sriram/morphe-google-photos/commit/d9cdb89998913b3d218af6d54c30fe5ce127adf6))
* **Google Photos - Creations:** divert Create tab and Made-For-You saves to local storage with EXIF timestamps ([d29fb88](https://github.com/Akash-Sriram/morphe-google-photos/commit/d29fb8873f43054f488a0cee7e8be38282a27585))
* **Google Photos - Flags:** reorganize curated flags registry and unify stories and memories category ([7decf63](https://github.com/Akash-Sriram/morphe-google-photos/commit/7decf63547795d83b0ce7f7f07fbbb87e8097f62))
* **Google Photos:** add Google Photos 7.96.0 support, update patch availability, and upgrade build tooling ([2ec8d06](https://github.com/Akash-Sriram/morphe-google-photos/commit/2ec8d06b812dfae3a805d707fb412ebff4cc35ec))
* **Google Photos:** embed EXIF timestamp, suppress duplicate creation downloads, and add 5s Logs long-press reset ([e939902](https://github.com/Akash-Sriram/morphe-google-photos/commit/e939902396424480cd192ac4dbd2c12d2fcf35a8))

## [1.13.4](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.13.3...v1.13.4) (2026-10-04)

### 🐛 Bug Fixes

* **Google Photos - Patches:** match official collage naming, local wall-clock timestamp, and permanent save state ([d370f79](https://github.com/Akash-Sriram/morphe-google-photos/commit/d370f79222f71bd1c9649cbd4f3ea1eaf7633e37))

## [1.13.3](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.13.2...v1.13.3) (2026-10-04)

### 🐛 Bug Fixes

* **Google Photos:** remove toast popups from local creation downloader ([11b28bc](https://github.com/Akash-Sriram/morphe-google-photos/commit/11b28bc29143e30d69e9295e5f759b3f6ec450a0))
* **Google Photos:** save collages to DCIM/Google Photos and upgrade Fife URL quality ([2fa4468](https://github.com/Akash-Sriram/morphe-google-photos/commit/2fa4468732b202794070a6cbc51f2298088c8d4f))

### ✨ New Features

* **Google Photos:** add local creation downloader for quota-free memory collages ([b3db13b](https://github.com/Akash-Sriram/morphe-google-photos/commit/b3db13b6fa0c4c9bb15707e5e48e036df7c06586))
* **Google Photos:** hide save button when saved locally and prevent duplicate downloads ([6f81101](https://github.com/Akash-Sriram/morphe-google-photos/commit/6f8110154ae3f664ca110a433d8db55396039a5a))

## [1.13.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.13.1...v1.13.2) (2026-10-04)

### 🐛 Bug Fixes

* **Google Photos - Avatar:** restore active account from native preferences to prevent startup flicker ([585cdf0](https://github.com/Akash-Sriram/morphe-google-photos/commit/585cdf05b7096f4bc0fc4be0bba6a50cc6725701))
* **Google Photos - Branding:** realign pinwheel logos and recolor collapse lottie animation ([4078c4b](https://github.com/Akash-Sriram/morphe-google-photos/commit/4078c4b5c55c72382003cfe93daedadf8ae6fdf3))
* **Google Photos - Gms:** restrict scroll offset injection to static non-RecyclerView methods ([549f918](https://github.com/Akash-Sriram/morphe-google-photos/commit/549f9184900e64cf529ca1906f3f95e48ec042cc))

## [1.13.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.13.0...v1.13.1) (2026-10-03)

### 🚀 Updated App Support

* **Google Photos:** promote 7.95.0.989626323 as sole supported version ([0aa6704](https://github.com/Akash-Sriram/morphe-google-photos/commit/0aa6704ad3b2cc6cbbcf66577c604a0a65cba1b6))

## [1.13.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.12.2...v1.13.0) (2026-10-03)

### 🐛 Bug Fixes

* **Google Photos - Diagnostics:** disable text selection in log viewer and upgrade logcat reader to zero-drop buffered pipeline ([01d36f8](https://github.com/Akash-Sriram/morphe-google-photos/commit/01d36f872558a66577431b78c07bd9204083c487))
* **Google Photos - Flags:** respect theme, fix search filter expand/collapse, and disallow multiline in search bar ([06289d5](https://github.com/Akash-Sriram/morphe-google-photos/commit/06289d5b44f68312a309b6dfd35981b07193c898))
* **Google Photos:** handle missing MicroG location permission and resolve avatar layout loop ([#25](https://github.com/Akash-Sriram/morphe-google-photos/issues/25)) ([205ba91](https://github.com/Akash-Sriram/morphe-google-photos/commit/205ba915719ca626d5236a07b51be428640c84b5))

### ✨ New Features

* **Google Photos - Flags:** scope enable/disable all to active list and tab, implement reset/load preset lifecycle, and scope category toggle ([083bf00](https://github.com/Akash-Sriram/morphe-google-photos/commit/083bf00dfbe98d405ee3054bed0fbdcaf67823ae))
* **Google Photos - Map:** fix explore map photo count recalculation and grid clipping on location center ([3df096f](https://github.com/Akash-Sriram/morphe-google-photos/commit/3df096faeb063d6c64b563eb4409e1e2d9b2515a))
* **Google Photos:** add custom flags tab with individual/bulk clear, fix category enable/disable logic, update restart icon, and unify diagnostics to single view ([60f4e32](https://github.com/Akash-Sriram/morphe-google-photos/commit/60f4e32a816dfec51eeb461328a215a2479584ae))
* **Google Photos:** redesign diagnostics dialog to M3, fix flag manager dialog rounding, and remove duplicate logs menu item ([b8ea57b](https://github.com/Akash-Sriram/morphe-google-photos/commit/b8ea57bf7bbab4e098c0ba9aabc8653c03c50e97))
* **Google Photos - Ui:** redesign session selector with M3 picker, add expand/collapse quick pills, and enable Google One Bento Badge ([cb130b6](https://github.com/Akash-Sriram/morphe-google-photos/commit/cb130b6b0e9c008ba106acd2fa7d48498b692ca6))
* **Google Photos - Ui:** redesign settings dock and flag manager with native Material 3 styling and vector icons ([91eec8d](https://github.com/Akash-Sriram/morphe-google-photos/commit/91eec8dd42fa33589f17b91712d617b7d79c86cc))
* **Google Photos - Ui:** tailor-made Material vector icons, meaningful category names, and 24dp curves ([ae0246a](https://github.com/Akash-Sriram/morphe-google-photos/commit/ae0246a856df9df9ba078d8a2ec9214aebb83844))

## [1.12.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.12.1...v1.12.2) (2026-09-26)

### 🐛 Bug Fixes

* **Google Photos - Flags:** prevent empty search state when categories are collapsed without query ([0db0ccb](https://github.com/Akash-Sriram/morphe-google-photos/commit/0db0ccb7a738c76a6e7b008eb43ebc96d0b8f4b5))

## [1.12.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.12.0...v1.12.1) (2026-09-26)

### 🐛 Bug Fixes

* **Google Photos - Flags:** collapse categories by default and align scrollbar outside UI ([0ab74a6](https://github.com/Akash-Sriram/morphe-google-photos/commit/0ab74a6f90e9356da078502a682ac79faec96716)), closes [#22](https://github.com/Akash-Sriram/morphe-google-photos/issues/22) [#24](https://github.com/Akash-Sriram/morphe-google-photos/issues/24) [#22](https://github.com/Akash-Sriram/morphe-google-photos/issues/22) [#24](https://github.com/Akash-Sriram/morphe-google-photos/issues/24)

## [1.12.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.11.0...v1.12.0) (2026-09-26)

### ✨ New Features

* **Google Photos - Flags:** add collapsible headers and fix preset dialog styling ([9802906](https://github.com/Akash-Sriram/morphe-google-photos/commit/980290640016559a0852fac18095421deb555b81))

## [1.11.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.10.1...v1.11.0) (2026-09-26)

### 🐛 Bug Fixes

* **Google Photos - Flags:** fix curated flag default state, active counter, and deduplicate custom overrides ([bf07950](https://github.com/Akash-Sriram/morphe-google-photos/commit/bf07950d9b75bebc4b76f5a72e3275783a9e8407))
* **Google Photos - Flags:** strip inline comments/quotes and add self-healing sanitization for contaminated flag values ([8f67cc4](https://github.com/Akash-Sriram/morphe-google-photos/commit/8f67cc44f5b2876fa446901f99bda82127a6eb57))
* **Google Photos - Maps:** synchronize photo carousel and fix current location FAB toggle in Map Explore ([dadcbed](https://github.com/Akash-Sriram/morphe-google-photos/commit/dadcbed7e9f8cc982049000c187b68a66c4817c4))

### ✨ New Features

* **Google Photos - Compat:** add 7.94.0.984908898 to experimental support ([a4ff34f](https://github.com/Akash-Sriram/morphe-google-photos/commit/a4ff34f3747c2e2aeca5d818b702229330417b50))
* **Google Photos - Diagnostics:** add in-app session log manager, crash reporting, and 1-tap sharing tool ([508aaba](https://github.com/Akash-Sriram/morphe-google-photos/commit/508aaba09e3c0200bbbf97e0458933d770296ed6))
* **Google Photos - Flags:** add complete 8 Creator Tab tools profile merged with user flags ([b0a9f60](https://github.com/Akash-Sriram/morphe-google-photos/commit/b0a9f607d2e32a93b6a2245f850e36d2f5ccaf7a))
* **Google Photos - Flags:** feed all 362 curated Morphe flags as default preset ([f25b284](https://github.com/Akash-Sriram/morphe-google-photos/commit/f25b284df9db2c7710009653b62377b5ba90b9f7))
* **Google Photos - Flags:** implement tool-centric group headers with Enable All batch toggles and trigger badges ([d9ae58e](https://github.com/Akash-Sriram/morphe-google-photos/commit/d9ae58ee82490ab41bd478115b6468fcb9619e9f))
* **Google Photos - Flags:** keep empty slate clean, move load presets to 3-dot menu as placeholder ([13e3f54](https://github.com/Akash-Sriram/morphe-google-photos/commit/13e3f542c14c5a29f5782f05426be8b576ea1bf4))
* **Google Photos - Flags:** only display configured flags, showing clean empty slate upon clearing ([1c94e7c](https://github.com/Akash-Sriram/morphe-google-photos/commit/1c94e7cbeaa5963f6c2826320c7c2ac55f95f458))
* **Google Photos - Flags:** redesign Flag Manager with single view, SAF file picker, and bulk paste ([e87d422](https://github.com/Akash-Sriram/morphe-google-photos/commit/e87d422d8247385f84cdfbef26ee3af5f400f19c))
* **Google Photos - Flags:** support all flag types and wire dynamic OneGoogle protobuf bridge ([355cde3](https://github.com/Akash-Sriram/morphe-google-photos/commit/355cde3a89576d9af4d04209eb8b1c6789c2f864))
* **Google Photos:** add Google One Bento Badge patch to restore genuine Pro badge on MicroG ([483c41f](https://github.com/Akash-Sriram/morphe-google-photos/commit/483c41f319669bb86476ef007720ef7881f99875))
* **Google Photos - Morphe:** strip preloaded flags, load 568 flags from morphe_photos_flags.txt ([2139ad4](https://github.com/Akash-Sriram/morphe-google-photos/commit/2139ad48fdf32443f6294155c6285d61a7ffcb95))

### 🔧 Improvements

* **Google Photos - Flags:** optimize Flag Manager for 1k+ flags with virtualized ListView, debounced search, and async stream import ([1f287b0](https://github.com/Akash-Sriram/morphe-google-photos/commit/1f287b058578ee752bfe9f3703bc89f18b7ce230))

## [1.10.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.10.0...v1.10.1) (2026-09-23)

### 🚀 Updated App Support

* **Google Photos:** promote Google Photos v7.93.0.982110057 to stable target ([01366bc](https://github.com/Akash-Sriram/morphe-google-photos/commit/01366bca5d3e6a3c6eae1c0483ced6e3bb0f21ab))

## [1.10.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.9.0...v1.10.0) (2026-09-23)

### 🐛 Bug Fixes

* **Google Photos:** parallelize model downloads and resolve startup freezes ([99287f6](https://github.com/Akash-Sriram/morphe-google-photos/commit/99287f67ad97a13d4e1b61cf71b3cd65e36e0e50))

### ✨ New Features

* **Google Photos:** add deviceComplianceCheckPatch to suppress Play Protect screen ([5613eae](https://github.com/Akash-Sriram/morphe-google-photos/commit/5613eae789aa0cbc37686817fbfd11ccfe754338)), closes [MorpheApp/morphe-patches#2977](https://github.com/MorpheApp/morphe-patches/issues/2977) [#13](https://github.com/Akash-Sriram/morphe-google-photos/issues/13)

## [1.9.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.8.0...v1.9.0) (2026-09-22)

### ✨ New Features

* **Google Photos - Branding:** add Custom Morphe branding patch and 46 assets ([38f188e](https://github.com/Akash-Sriram/morphe-google-photos/commit/38f188e795db2525aed643eb3df6111d6469091c))

## [1.8.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.7.0...v1.8.0) (2026-09-22)

### 🐛 Bug Fixes

* **Google Photos:** repair map binder resolution, Mapbox camera fly-to, and gate ML model seeder ([1ea95c4](https://github.com/Akash-Sriram/morphe-google-photos/commit/1ea95c4b135e64cf2307043a716124c35f789cb8))

### ✨ New Features

* **Google Photos:** remove in-app update checker from base patches repository ([4e8d94b](https://github.com/Akash-Sriram/morphe-google-photos/commit/4e8d94b69f09072bb4e82ce03af30cacdfecff37))

## [1.7.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.6.2...v1.7.0) (2026-09-21)

### ✨ New Features

* **Google Photos:** add AMOLED dark theme patch (closes [#12](https://github.com/Akash-Sriram/morphe-google-photos/issues/12)) ([e4cbe58](https://github.com/Akash-Sriram/morphe-google-photos/commit/e4cbe58e49fd3b7df95bcb50a728ddfa196d9900))

## [1.6.2](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.6.1...v1.6.2) (2026-09-21)

### 🐛 Bug Fixes

* **Google Photos - Updater:** add in-app update checker and normalize changelog scopes for Morphe Manager ([64fcd6e](https://github.com/Akash-Sriram/morphe-google-photos/commit/64fcd6eb33902a6144981e1c05b8f11930344b73))
* **Google Photos - Updater:** add REQUEST_INSTALL_PACKAGES permission and handle SecurityException ([05fed19](https://github.com/Akash-Sriram/morphe-google-photos/commit/05fed1972aceb62b57e1cd386894ff5364b2a382))

## [1.6.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.6.0...v1.6.1) (2026-09-21)

### 🐛 Bug Fixes

* **Google Photos:** repair map live location tracking and dynamic Mars provider authority [skip ci] ([4cddf8f](https://github.com/Akash-Sriram/morphe-google-photos/commit/4cddf8fbd4f25fc4811555133f661af23f7f6e8e))

## [1.5.1](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.5.0...v1.5.1) (2026-09-20)

### 🐛 Bug Fixes

* **Google Photos:** remove hardware and id spoofing to prevent Play Protect certification errors ([1fea300](https://github.com/Akash-Sriram/morphe-google-photos/commit/1fea300a0c3bc46c36d87297432e51949be52850))

## [1.5.0](https://github.com/Akash-Sriram/morphe-google-photos/compare/v1.4.1...v1.5.0) (2026-09-19)

### 🐛 Bug Fixes

* **Google Photos - Flags:** purge obsolete 3024 and legacy memory flags, align 3999 to official dump ([e729331](https://github.com/Akash-Sriram/morphe-google-photos/commit/e72933185457d609d3ca07ab8fba03380db98d26))
* **Google Photos - Flags:** purge truncated 4-digit flags, use verified 8-digit keys, and ensure synchronous persistence ([f6c0d66](https://github.com/Akash-Sriram/morphe-google-photos/commit/f6c0d666be8572a2959ee3dcd1ec7440a93da6c9))
* **Google Photos - Flags:** sync recipe toggle state bidirectionally with Curated Flags and write zero-values on disable ([97b0788](https://github.com/Akash-Sriram/morphe-google-photos/commit/97b0788457f2a97b8aea116e861d90b659d4fbe6))
* **Google Photos:** align story cutouts, system fonts, OneGoogle avatar, and seed data ([4e294c2](https://github.com/Akash-Sriram/morphe-google-photos/commit/4e294c28fc8dd65e8830f60a3ffff1c49d00cf17))
* **Google Photos:** resolve Locked Folder cloud backup on mod package name ([02caf09](https://github.com/Akash-Sriram/morphe-google-photos/commit/02caf093742bc5b273fc0a178163e05139471c6c))
* **Google Photos - Ui:** dynamic flag count in reset menu, now shows correct 29 instead of stale 26 ([0821a8a](https://github.com/Akash-Sriram/morphe-google-photos/commit/0821a8a1bbd32bf982c0186af424f749ed583e9e))

### ✨ New Features

* **Google Photos - Flags:** add 45709528 (Enhanced Pixel Processing) to curated flags, updating total to 25 ([0e6466f](https://github.com/Akash-Sriram/morphe-google-photos/commit/0e6466f32af3e38ca6e8f9d9fa99ae14f6f95fb4))
* **Google Photos - Flags:** add curated flags table and refine patch definitions ([8c0e159](https://github.com/Akash-Sriram/morphe-google-photos/commit/8c0e1599ae8dea90e5c624f2839eabdde83cf72b))

## [1.4.1](https://github.com/Akash-Sriram/De-Vanced/compare/v1.4.0...v1.4.1) (2026-09-18)

### 🐛 Bug Fixes

* **Google Photos - Ci:** prevent gradlew.bat line ending changes from failing backmerge ([3af9529](https://github.com/Akash-Sriram/De-Vanced/commit/3af95291e23708bce7e7153cb9f3384ff10b0aa2))

## [1.4.0](https://github.com/Akash-Sriram/De-Vanced/compare/v1.3.1...v1.4.0) (2026-09-18)

### 🐛 Bug Fixes

* **Google Photos - Ci:** remove duplicate release note generation from semantic-release ([4d6093e](https://github.com/Akash-Sriram/De-Vanced/commit/4d6093eb7ef2cfafca26ce6c63f8dbf4b1f2d7bc))
* **Google Photos:** catch Throwable and skip framework views during avatar reflection ([6aa80b8](https://github.com/Akash-Sriram/De-Vanced/commit/6aa80b8c562d773b4aa46d61dd593e180fe2605b))
* **Google Photos:** restore global background model seeder and clean readiness gates ([336e7f5](https://github.com/Akash-Sriram/De-Vanced/commit/336e7f59875d62a8f423f23fe8ba54c2c65bb6cd))

### ✨ New Features

* **Google Photos:** align with latest patch template and refine photo patches ([8b6468a](https://github.com/Akash-Sriram/De-Vanced/commit/8b6468a1194f19a9dbce20fdd762f3bd4027a68c))

## [1.3.1](https://github.com/Akash-Sriram/De-Vanced/compare/v1.3.0...v1.3.1) (2026-09-16)


### Bug Fixes

* **Google Photos:** bypass GmsCore battery optimization and background check dialogs ([24e3a1e](https://github.com/Akash-Sriram/De-Vanced/commit/24e3a1ebc1def251d36abfa856e23cd1ebbe5c96))

# [1.3.0](https://github.com/Akash-Sriram/De-Vanced/compare/v1.2.3...v1.3.0) (2026-09-15)


### Features

* **Google Photos:** dynamic ML model discovery and download from MDD manifests ([e39c700](https://github.com/Akash-Sriram/De-Vanced/commit/e39c700c7a19173fcf5c2a848afbdd3c8cddc389))

## [1.2.3](https://github.com/Akash-Sriram/De-Vanced/compare/v1.2.2...v1.2.3) (2026-09-13)


### Bug Fixes

* **Google Photos - Google Photos V7.92:** Restore ML Models and Fix Story Crashes ([9fa2350](https://github.com/Akash-Sriram/De-Vanced/commit/9fa23505e4c76790da39d84ae18035dd1d1f168b))
* **Google Photos:** revert crashy dynamic story fingerprinting and separate model readiness gates safely ([e34f695](https://github.com/Akash-Sriram/De-Vanced/commit/e34f695c4200ace18840cdb8a5ea2cba8af48e01))
* **Google Photos:** use dynamic fingerprinting for memory style flags ([62bc026](https://github.com/Akash-Sriram/De-Vanced/commit/62bc026b4cf2320f6a017ec80688a15361e27ece))

## [1.2.2](https://github.com/Akash-Sriram/De-Vanced/compare/v1.2.1...v1.2.2) (2026-09-13)


### Bug Fixes

* **Google Photos:** unconditionally report models as loaded to fix 0MB bug for Moods suite ([c032335](https://github.com/Akash-Sriram/De-Vanced/commit/c0323359bc4aa4ee2f870ca89681c10fe5364dd0))

## [1.2.1](https://github.com/Akash-Sriram/De-Vanced/compare/v1.2.0...v1.2.1) (2026-09-13)


### Bug Fixes

* **Google Photos:** bump REMOTE_MODELS_URL to v1.1-models to support 72 models ([8dfc0c3](https://github.com/Akash-Sriram/De-Vanced/commit/8dfc0c329d8e7949de904c59ae901d27ed752735))
* **Google Photos:** remove leftover Google CDN fallback from seeder ([2022eaf](https://github.com/Akash-Sriram/De-Vanced/commit/2022eaf1c6f062f49b38f4965f272db9359e6e47))

# [1.2.0](https://github.com/Akash-Sriram/De-Vanced/compare/v1.1.0...v1.2.0) (2026-09-13)


### Features

* **Google Photos:** add dynamic auto-fingerprinting and v7.92 support for memory style flags ([8bd398c](https://github.com/Akash-Sriram/De-Vanced/commit/8bd398c50093da46f594f6bd7b8f02a845f93ee4))
* **Google Photos:** expand neural model pack to 72 models with Moods suite ([764ff87](https://github.com/Akash-Sriram/De-Vanced/commit/764ff87a822e1e550cecd4526a52da26c8f99ac1))

# [1.1.0](https://github.com/Akash-Sriram/De-Vanced/compare/v1.0.0...v1.1.0) (2026-09-13)


### Features

* **Google Photos:** port SystemProperties spoofing to cover native C/C++ property reads ([605e4cb](https://github.com/Akash-Sriram/De-Vanced/commit/605e4cb5451379f02370b503df4451dbade37774))

# 1.0.0 (2026-09-12)


### Bug Fixes

* **Google Photos:** avoid forcing Photos frictionless login ([9cb1e11](https://github.com/Akash-Sriram/De-Vanced/commit/9cb1e117551bf759c11163417cef160b3f9bac37))
* **Google Photos:** change googlephotos extension to base shared and remove unused cert pinning patch ([6c93248](https://github.com/Akash-Sriram/De-Vanced/commit/6c93248de1039ede74d92af8d4d18f4ce1b44787))
* **Google Photos - Ci:** restore semantic-release rules so feat, fix, and release commits trigger versions ([3728b97](https://github.com/Akash-Sriram/De-Vanced/commit/3728b978519854968a56847075aa9d58565a85e3))
* **Google Photos - Flags:** prevent auto-reseeding defaults on clear-all and enforce high-contrast dialog buttons ([bbcb716](https://github.com/Akash-Sriram/De-Vanced/commit/bbcb7160ea420512e23ce87b0e5a8d6f6d23dcc2)), closes [hi#contrast](https://github.com/hi/issues/contrast)
* **Google Photos:** google photos patch logic ([58f8bc8](https://github.com/Akash-Sriram/De-Vanced/commit/58f8bc80dfd601cfe5a5dfee81e64d78bab0f496))
* **Google Photos:** enable complete Maps SDK multi-DEX routing and MicroG-RE VTM support ([c6ce1b5](https://github.com/Akash-Sriram/De-Vanced/commit/c6ce1b5b1ec6a8aae48a914617fbd2f901165e03))
* **Google Photos:** fix Map Explore current location FAB and persistent location puck ([50386ec](https://github.com/Akash-Sriram/De-Vanced/commit/50386ecc07672f1ca1eebed30855b81642748955))
* **Google Photos:** isolate Phenotype from GmsCore wipe and fix HomeActivity startup lifecycle hook ([26c03a9](https://github.com/Akash-Sriram/De-Vanced/commit/26c03a94c243504330c01d3ce22f52d95de82b6a))
* **Google Photos:** make legacy check optional to prevent matching errors ([ffcf044](https://github.com/Akash-Sriram/De-Vanced/commit/ffcf0447961f9f4c0e214ec0c9ded7e7e775a4e6))
* **Google Photos:** prevent NullPointerException in BackupNotificationManager during local media sync scheduling ([7b481ae](https://github.com/Akash-Sriram/De-Vanced/commit/7b481ae5e61e2310c8f7813036bfda8f8194b4cc))
* **Google Photos:** resolve classcast exception in smali string injection ([669f375](https://github.com/Akash-Sriram/De-Vanced/commit/669f37545acc687eb00d0fc2fe7d2fe749c34a7d))
* **Google Photos:** resolve DCIM backup control patch compatibility issues ([8096849](https://github.com/Akash-Sriram/De-Vanced/commit/8096849b16c29fd04600fe1e830aeea5d09cad1f))
* **Google Photos:** resolve HomeActivity onCreate fingerprint and remove redundant constructor hooks ([bbf7a21](https://github.com/Akash-Sriram/De-Vanced/commit/bbf7a21bba34453ca9e6fe9d06f1f304078c7af3))
* **Google Photos:** silence avatar fetch error toasts and avoid redundant build-number update dialogs ([63aa7b4](https://github.com/Akash-Sriram/De-Vanced/commit/63aa7b4e5d6002d9780ef374e45ea562b92a879e))
* **Google Photos:** use single userinfo.profile scope and support direct avatar fallback from accountManager ([a3bfb5a](https://github.com/Akash-Sriram/De-Vanced/commit/a3bfb5a746decfbe019c7968c56e509d01e5ed81))
* **Google Photos:** inline changePackageNamePatch as private implementation to hide it ([0976e55](https://github.com/Akash-Sriram/De-Vanced/commit/0976e55733cf04a58ee1c4fc3270b7e3d7affbe5))
* **Google Photos:** make Google Photos spoof build patch self-contained ([7b431dd](https://github.com/Akash-Sriram/De-Vanced/commit/7b431dd5a707231b5289db60a6fdee5d24b27832))
* **Google Photos:** make gradlew executable ([3be2ec5](https://github.com/Akash-Sriram/De-Vanced/commit/3be2ec51fff5990c174c166e7a02625971832063))
* **Google Photos - Phenotype:** use theme-independent button backgrounds and high contrast text for Samsung OneUI & AOSP ([2c9e9fe](https://github.com/Akash-Sriram/De-Vanced/commit/2c9e9fe6d04860f652b48c5a4f597d5b4f34010b))
* **Google Photos:** fix editor launch by reverting unnecessary package name string rewrites and finalize phenotype UI defaults ([c29f936](https://github.com/Akash-Sriram/De-Vanced/commit/c29f9369760aad5b8f52ba030b328f7a114ac554))
* **Google Photos:** handle signed-out state and support avatar in account switcher list ([f7c82ee](https://github.com/Akash-Sriram/De-Vanced/commit/f7c82ee420526db3c10a721fcac6f3c915e00ecc))
* **Google Photos:** remove duplicate Morphe Photos compatibility target ([7099408](https://github.com/Akash-Sriram/De-Vanced/commit/70994082e501851e7a362dfefc644b8a1d593a6d))
* **Google Photos:** render avatar in clean circle with anti-aliased border ring ([5411a4e](https://github.com/Akash-Sriram/De-Vanced/commit/5411a4eac78e9e4a22757ff34ecf114e5be464d0))
* **Google Photos:** resolve avatar loading with openid scope and dynamic view binding ([18315d8](https://github.com/Akash-Sriram/De-Vanced/commit/18315d89db51ded1a255395963de50695db53958))
* **Google Photos:** support onboarding bottom sheet account avatar and multi-depth row binding ([6f8cdaa](https://github.com/Akash-Sriram/De-Vanced/commit/6f8cdaa12bf9c02470e64e5ccadbc74d40e3d782))
* **Google Photos:** release 1.0.1 ([b68b315](https://github.com/Akash-Sriram/De-Vanced/commit/b68b31503e57a9253237a3bf2be8bacfd23f7c86))
* **Google Photos:** release 1.0.1 ([26175cf](https://github.com/Akash-Sriram/De-Vanced/commit/26175cf2910917be08734a741087018e127a1648))
* **Google Photos:** release v1.0.3 with Google Recorder fix ([c03c701](https://github.com/Akash-Sriram/De-Vanced/commit/c03c701a6ba658afb4f4f2093faca9e6bc91e49c))
* **Google Photos:** release v1.0.4 (Photos account persistence + TikTok defaults) ([b04a57e](https://github.com/Akash-Sriram/De-Vanced/commit/b04a57e97d82d8e236e0979ff1069c540380f353))
* **Google Photos:** restore GmsCoreSupportPatch to shared extension module ([ec9ce23](https://github.com/Akash-Sriram/De-Vanced/commit/ec9ce239f2159c5f6219b48a1431663f5a1005de))
* **Google Photos:** stabilize Google Photos GmsCore support ([b3ef0b6](https://github.com/Akash-Sriram/De-Vanced/commit/b3ef0b672fd411d468fc80ca827056266352ba14))


### Features

* **Google Photos - Flags:** set exact default UI preset flags and fix photo editor launch ([235b894](https://github.com/Akash-Sriram/De-Vanced/commit/235b8941bc4f38d14e3a5e75d2a3ec15d6368e8c))
* **Google Photos:** add PhenotypeFlagManager with Import/Export, clean top toolbar and decouple update checker ([171b43e](https://github.com/Akash-Sriram/De-Vanced/commit/171b43eb31fe56153dcebd82dd4065112d3ff328))
* **Google Photos:** add standalone Account avatar patch and decouple GmsCore support ([1008618](https://github.com/Akash-Sriram/De-Vanced/commit/1008618e4ea510c779573ab1914eb36851f2f0b0))
* **Google Photos:** bundle verified floating pill Phenotype XML and hook Application early seeding ([ad3efba](https://github.com/Akash-Sriram/De-Vanced/commit/ad3efbaf4bc2b162295090d9041e8ae67dc733c5))
* **Google Photos:** stabilize non-root support with 2021 feature flags, avatar bridge & media fixes ([507c805](https://github.com/Akash-Sriram/De-Vanced/commit/507c805de8078257006dc2a167e688a8188fa8ab))
* **Google Photos:** add background streaming downloader for non-root model provisioning ([f265b26](https://github.com/Akash-Sriram/De-Vanced/commit/f265b2631a32740a9e3ebb91716ddb4968978850))
* **Google Photos:** add Google Photos avatar bridge and Play Services signature bypass ([#114](https://github.com/Akash-Sriram/De-Vanced/issues/114)) ([9e29ee7](https://github.com/Akash-Sriram/De-Vanced/commit/9e29ee7beaeeb43576a047568debcd44a7b7cad3))
* **Google Photos:** add PhotosModelSeeder for persistent ML model and MDD rehydration ([712ffee](https://github.com/Akash-Sriram/De-Vanced/commit/712ffee068bb4065cbbf6207af2190db8e8bca78))
* **Google Photos:** bundle full 223KB official phenotype flags for modern floating pill navigation ([6977531](https://github.com/Akash-Sriram/De-Vanced/commit/6977531df9f843e7a7867bb2f9cee02c285a2287))
* **Google Photos:** bundle official phenotype flags and auto-seed in-memory on first launch ([d3d112b](https://github.com/Akash-Sriram/De-Vanced/commit/d3d112be46b40daf78b647a0bf01ebddab7e90aa))
* **Google Photos:** embed clean official phenotype flags with dynamic account sync and early application hook ([cb6c752](https://github.com/Akash-Sriram/De-Vanced/commit/cb6c7520e770148b26b5a80634bd991d3c44e8a2))
* **Google Photos:** enable all Google Photos patches by default and prune obsolete legacy patches ([e6f9655](https://github.com/Akash-Sriram/De-Vanced/commit/e6f965520fa9fa0f1984ffe5d2789bb72fc4119b))
* **Google Photos:** enable all PIXEL_PRELOAD and PIXEL_EXPERIENCE features ([d2ecdf4](https://github.com/Akash-Sriram/De-Vanced/commit/d2ecdf41a7eaa015881022b1a17506ac8e4be55b))
* **Google Photos:** enable modern Pixel experience features across multi-DEX for redesigned Collections UI ([ad26f7e](https://github.com/Akash-Sriram/De-Vanced/commit/ad26f7eac45e52dab53c4949d76d7955f2d30617))
* **Google Photos:** hard-bake memory style flags and local font fallback for scrapbook cutouts ([5f72625](https://github.com/Akash-Sriram/De-Vanced/commit/5f7262588e0b0f5c9af06136df9f31c29f80c335))
* **Google Photos:** limit default spoof features to Pixel 2016 and add model readiness gates ([d5de929](https://github.com/Akash-Sriram/De-Vanced/commit/d5de929597c681a8d04f24c4e9dadb0ab1eaf084))
* **Google Photos:** pre-fetch avatars on launch and bind account row avatars dynamically ([c921078](https://github.com/Akash-Sriram/De-Vanced/commit/c9210781302fa96c4a3205173d47698c83f26652))
* **Google Photos:** redesign phenotype flag manager with M3 floating modal, live GMS Flags API sync, and unified dialogs ([1b38d88](https://github.com/Akash-Sriram/De-Vanced/commit/1b38d88d78fd417ebb3579fb10c63d84638cf84d))
* **Google Photos:** sync official phenotype flags and optimize flag manager UI ([5cf6026](https://github.com/Akash-Sriram/De-Vanced/commit/5cf60269162a95f8a76a39d42168ec6d274623de))
* **Google Photos:** relax FrictionlessEligibilityFingerprint to support Google Photos 7.87.0+ ([3eef011](https://github.com/Akash-Sriram/De-Vanced/commit/3eef011b82ddaadb745f972ae2e1f4ea2be00b16))
* **Google Photos:** release v1.1.0 ([901b2ec](https://github.com/Akash-Sriram/De-Vanced/commit/901b2ec28fb8e5863d2085d471f0cf529de08422))

# [1.0.0](https://github.com/Akash-Sriram/De-Vanced/releases/tag/v1.0.0) (2026-09-13)

Welcome to the inaugural standalone release of **De-Vanced (Morphe Patches)**! This release consolidates months of advanced research and engineering into a unified, out-of-the-box experience for Google Photos on both rooted and non-rooted devices (including Samsung Galaxy S24, Pixel, OnePlus, Xiaomi, and more).

---

### ✨ Core Highlights & Features

#### 🧠 Neural Model Auto-Seeder & Background Streaming (`PhotosModelSeeder`)
- **Seamless Non-Root Delivery**: Automatically provisions all official TensorFlow Lite ML models required for Google Photos AI editing tools.
- **Moods & Creative Lab Expansion**: Bundled complete 20-asset neural suite (Vision Transformer ToneFix model `vit_tonefix_v2.tflite`, 10 3D LUT profiles, 5 film textures, and 2 light leak overlays) bringing the total bundle to 72 verified models (~336.8 MB) with automated MDD group registration.
- **In-App Background Downloader**: On fresh installs (such as on Samsung Galaxy S24), streams and unzips the verified model pack directly from GitHub Releases CDN with zero user intervention.
- **Clear-Data Immunity**: Simultaneously caches all models and MDD manifests into persistent external storage (`/storage/emulated/0/Android/media/app.morphe.android.apps.photos/`), ensuring models instantly rehydrate after "Clear Data" without needing network access.
- **Model Readiness Smali Gates**: Hard-baked bytecode overrides for `Lanqb`, `Lanrk`, `Laspz`, and `Larea` to report Magic Eraser, Portrait Segmenter, and Sky replacement models as loaded and ready.

#### ☁️ Unlimited Original Quality Backup (Pixel 2016 Spoof)
- **Permanent Unmetered Cloud Storage**: Default feature spoofing set to original Google Pixel (`NEXUS_PRELOAD`) for unlimited photo and video backups at full original quality.
- **Tensor TPU Crash Prevention**: Selectively avoids newer Pixel 8/9 spoof flags (`PIXEL_2023_MIDYEAR_PRELOAD`) that trigger missing `.darwinn` Tensor NPU hardware traps on Qualcomm Snapdragon and Samsung Exynos chipsets.

#### 🎛️ Complete Official Phenotype Flags Engine (2,492 Flags)
- **Zero-Config Feature Parity**: Embeds the full set of 2,492 production phenotype flags (`PhenotypeSeedData.java`), automatically seeded into SharedPreferences on first boot.
- **In-App Phenotype Flag Manager**: Access and customize experimental Google Photos flags directly from the app toolbar with built-in search, toggle overrides, and JSON import/export.
- **Dynamic Google Account Synchronization**: Automatically links the active Google account token across multi-account environments to preserve individual settings.

#### 👤 Dynamic Google Account Avatar Bridge
- **Native Account Switcher Support**: Fetches and renders user Google profile avatars dynamically in circular anti-aliased views across top app bars and account switcher sheets without requiring Google Play Services signature spoofing.

#### 🎨 Scrapbook Memories & Local Font Provider Bypass
- **Offline Font Resolution**: Hard-bakes a local font provider bypass (`BakeMemoryStyleFlagsPatch.kt`) pointing to system `/system/fonts/` (Roboto, Noto Serif), eliminating corrupted cutout text or crashes caused by missing GMS font certificates.
- **Memory Styles**: Fully unlocks modern scrapbooking styles, animated collage templates, and memory music playback.

---

### 📦 Compatibility
- **Target Application**: Google Photos (`com.google.android.apps.photos` / `app.morphe.android.apps.photos`)
- **Supported Versions**: `7.0.0` - `7.92.0+`
- **Supported Android Versions**: Android 8.0 (API 26) through Android 15 (API 35)
- **Supported Architectures**: `arm64-v8a`, `armeabi-v7a`