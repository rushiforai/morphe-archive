## [1.14.5](https://github.com/nibih/morphe-patches/compare/v1.14.4...v1.14.5) (2026-12-23)

### 🐛 Bug Fixes

* inject ReadEra bind and draw hooks at method entry to satisfy the verifier ([07f054b](https://github.com/nibih/morphe-patches/commit/07f054bcdd458438cbe5cbf61870a8cb87dcab1d))

## [1.14.4](https://github.com/nibih/morphe-patches/compare/v1.14.3...v1.14.4) (2026-12-23)

### 🐛 Bug Fixes

* draw ReadEra series headers without referencing renamed RecyclerView inner classes ([cc18947](https://github.com/nibih/morphe-patches/commit/cc1894764916a3f0b8806fac2f79bf7e569acc02))

## [1.14.3](https://github.com/nibih/morphe-patches/compare/v1.14.2...v1.14.3) (2026-12-23)

### 🐛 Bug Fixes

* inject ReadEra library hooks directly instead of silently missing fingerprints ([a4473db](https://github.com/nibih/morphe-patches/commit/a4473db9a4f373c69d38ccdbc702beabf3cbee17))

## [1.14.2](https://github.com/nibih/morphe-patches/compare/v1.14.1...v1.14.2) (2026-12-23)

### 🐛 Bug Fixes

* redraw ReadEra library after series grouping and log resolution ([38dacce](https://github.com/nibih/morphe-patches/commit/38daccece4e4a6c8e40e291bf55df7f94f9bed2b))

## [1.14.1](https://github.com/nibih/morphe-patches/compare/v1.14.0...v1.14.1) (2026-12-23)

### 🐛 Bug Fixes

* group ReadEra library by stored series metadata and coexist with other patch bundles ([64a289f](https://github.com/nibih/morphe-patches/commit/64a289f5cff00990a8354ca3bb293647b88e633d))

## [1.14.0](https://github.com/nibih/morphe-patches/compare/v1.13.0...v1.14.0) (2026-12-21)

### ✨ New Features

* add ReadEra patches and upgrade MovingLife companion ([c73eb3b](https://github.com/nibih/morphe-patches/commit/c73eb3be4d4ac1dc21c90fef56052034fe02b33b))

## [Unreleased]

### Clue
- Added `283.0` (`3203`) compatibility target and verified Unlock Plus, Hide Promos, and tracker hook targets on the `283.0` APK.
- Expanded tracker blocking with Firebase Analytics/AppMeasurement hooks (`setCurrentScreen`, `logEventInternal`, `setConditionalUserProperty`), verified on `282.0` and `283.0`.

### MovingLife
- Exact age calculation from full birth date instead of year only.
- Health Connect batch sync now deduplicates each record type at the same timestamp independently; permission action uses Health Connect's permission contract with settings fallback.
- Database bootstrap moved off the main thread with coalesced requests; widgets, companion UI, exporter, configurator, and coach dialog use the async path.
- Widgets refresh after measurement, plan, profile, settings, and data changes.
- Added **Body composition** widget with Body Fat, Lean Mass, Muscle, and BMR.
- Trends period and metric are persisted; goal editor supports weight or body-fat focus with fat-based progress, weekly rate, calories, and ETA.

### ReadEra
- Added `26.12.04+2380` (latest Play release) and `26.11.06+2360` targets.
- Ported **Full book descriptions**, **Page counter in long chapters**, and **Import log-named text files**.
- Added experimental **Library series dividers**; adapter hooks verified on `2380`. Grouping reads stored EPUB series metadata (`calibre:series` and EPUB3 `belongs-to-collection`) from each book URI, with title markers only as fallback.

## [1.13.0](https://github.com/nibih/morphe-patches/compare/v1.12.0...v1.13.0) (2026-12-17)

### ✨ New Features

* redesign MovingLife into Material 3 Body Composition Companion with multi-user isolation, cold-boot 8-electrode segments, tappable Healthy Range explainers, Health Connect batch sync, and Android 16 ergonomics ([457a8c0](https://github.com/nibih/morphe-patches/commit/457a8c0b472b3f995ec05a8c77229aa7140768ac))

## [1.12.0](https://github.com/nibih/morphe-patches/compare/v1.11.0...v1.12.0) (2026-12-16)

### ✨ New Features

* release MovingLife 2.0 full revamp (4-tab lab, interactive trends, Navy tape fusion, live settings, CSV/JSON export, Health Connect sync, configurable widgets) ([c3b5121](https://github.com/nibih/morphe-patches/commit/c3b5121fb7325abe973391955483458ecd1c3d78))

### 🐛 Bug Fixes

* close SQLite cursor directly in MovingLifeWidgetBridge.hasExistingLocalWeights ([4c38002](https://github.com/nibih/morphe-patches/commit/4c38002bcdb48a1fa7c4c7ec4d96473a42f68f14))

## [1.11.0](https://github.com/nibih/morphe-patches/compare/v1.10.0...v1.11.0) (2026-12-16)

### ⚠ BREAKING CHANGES

* add MovingLife Dark/AMOLED Fitness Lab UI revamp with instant local DB bootstrap

### ✨ New Features

* add MovingLife Dark/AMOLED Fitness Lab UI revamp with instant local DB bootstrap ([05273f2](https://github.com/nibih/morphe-patches/commit/05273f2cd1254caa2d68dd2fd7999dc6071eac18))
* release MovingLife Dark/AMOLED Fitness Lab UI revamp with instant local DB bootstrap ([1df7598](https://github.com/nibih/morphe-patches/commit/1df7598b3f71d5a9bd03f325830b393fd1e8996b))

## [1.10.0](https://github.com/nibih/morphe-patches/compare/v1.9.0...v1.10.0) (2026-12-16)

### ✨ New Features

* add 6 body ages, sex/age percentiles, symmetry, bloat index, and fun comparisons ([48d2d0d](https://github.com/nibih/morphe-patches/commit/48d2d0ddf696018b5a178ce26814fe806bbda0b3))

## [1.9.0](https://github.com/nibih/morphe-patches/compare/v1.8.1...v1.9.0) (2026-12-16)

### ✨ New Features

* upgrade all MovingLife clinical metrics, body ages, and Smart Plan Coach ([3460ca9](https://github.com/nibih/morphe-patches/commit/3460ca907dfdb8db14c65cb3920f636b7ee91e81))

### 🐛 Bug Fixes

* remove duplicate heightM declaration in refineLoadedSWeight ([76693b0](https://github.com/nibih/morphe-patches/commit/76693b079066ba7d62b88bbf26103b449a830def))

## [1.8.1](https://github.com/nibih/morphe-patches/compare/v1.8.0...v1.8.1) (2026-12-16)

### 🐛 Bug Fixes

* retroactively recalculate historical SWeight records on load ([3cf3f95](https://github.com/nibih/morphe-patches/commit/3cf3f95af4806fade9a321734a90135869b38a73))

## [1.8.0](https://github.com/nibih/morphe-patches/compare/v1.7.0...v1.8.0) (2026-12-16)

### ✨ New Features

* add MovingLife patch suite (accurate body composition, better charts, telemetry strip, Health Connect, widget) ([67bd26e](https://github.com/nibih/morphe-patches/commit/67bd26e9466fd0f08589a8724a8e1545b6825276))

### 🐛 Bug Fixes

* use classDefForEach and mutableClassDefByOrNull in MovingLife patches ([b088d82](https://github.com/nibih/morphe-patches/commit/b088d82205bb4efa66a5fbb73a2411ce234d9082))

## [1.7.0](https://github.com/nibih/morphe-patches/compare/v1.6.0...v1.7.0) (2026-12-16)

### ✨ New Features

* add on-device widget theme and opacity configurator ([e2fe03d](https://github.com/nibih/morphe-patches/commit/e2fe03dd38f4dad8cacaa6a21a29b9430dce31fe))

## [1.6.0](https://github.com/nibih/morphe-patches/compare/v1.5.1...v1.6.0) (2026-12-16)

### ✨ New Features

* overhaul custom widgets with live previews, resize-aware graphs, and phase-styled layouts ([2e3283d](https://github.com/nibih/morphe-patches/commit/2e3283d6d09905b8394bc7f54647a8af52e956d9))

## [1.5.1](https://github.com/nibih/morphe-patches/compare/v1.5.0...v1.5.1) (2026-12-16)

### 🐛 Bug Fixes

* pass widget theme via bytecode hook to avoid XmlEncode on res/values ([bf5c107](https://github.com/nibih/morphe-patches/commit/bf5c107bd1f20049a7fd9269b16296a8c0402b07))

## [1.5.0](https://github.com/nibih/morphe-patches/compare/v1.4.2...v1.5.0) (2026-12-16)

### ✨ New Features

* match Clue native widget style, add Cycle Ring and Phase Timeline graphs, and restore built-in widget sizes ([7434708](https://github.com/nibih/morphe-patches/commit/7434708bf14973621d7f9e1d247ccd2643858aaf))

## [1.4.2](https://github.com/nibih/morphe-patches/compare/v1.4.1...v1.4.2) (2026-12-16)

### 🐛 Bug Fixes

* make built-in and custom widgets full-width and polish dashboard/compact layouts ([a647c9e](https://github.com/nibih/morphe-patches/commit/a647c9e97e0e7b030199927d36d33b492040f992))

## [1.4.1](https://github.com/nibih/morphe-patches/compare/v1.4.0...v1.4.1) (2026-12-16)

### 🐛 Bug Fixes

* use actual cycle length via Analysis hook and allow larger widget sizing ([03b5f6b](https://github.com/nibih/morphe-patches/commit/03b5f6b85429fb1a0d0d968ae6622a83cdfaf22a))

## [1.4.0](https://github.com/nibih/morphe-patches/compare/v1.3.0...v1.4.0) (2026-12-16)

### ✨ New Features

* upgrade Better widgets with themes and 4x2 dashboard, expand tracker blocking, and add Custom app name ([715db51](https://github.com/nibih/morphe-patches/commit/715db5148fea4df2a82cc9bdb585a4b500319964))

## [1.3.0](https://github.com/nibih/morphe-patches/compare/v1.2.1...v1.3.0) (2026-12-16)

### ✨ New Features

* add Better widgets patch and verified Clue 282.0 target ([c00ef34](https://github.com/nibih/morphe-patches/commit/c00ef348ec00a3e6f3bf95d1a45fe7cd13fbc7c7))

## [1.2.1](https://github.com/nibih/morphe-patches/compare/v1.2.0...v1.2.1) (2026-12-08)

### 🐛 Bug Fixes

* prepend early returns to preserve try/catch blocks in Braze patches ([d6d73cc](https://github.com/nibih/morphe-patches/commit/d6d73cc74ac38ac528767d940d3029fbb9548e7a))

## [1.2.0](https://github.com/nibih/morphe-patches/compare/v1.1.0...v1.2.0) (2026-12-08)

### ✨ New Features

* fix Unlock Plus constructor patch and add GmsCore, tracker, and promo patches ([ae64ad8](https://github.com/nibih/morphe-patches/commit/ae64ad8f4141e244b9c5f12f8741c07d67aa0d7c))

## [1.1.0](https://github.com/nibih/morphe-patches/compare/v1.0.0...v1.1.0) (2026-12-07)

### ✨ New Features

* add Clue 281.0 target ([5d9f95a](https://github.com/nibih/morphe-patches/commit/5d9f95a390d4b156c53a905d4a99b1701c272200))

## 1.0.0 (2026-12-07)

### ✨ New Features

* initial patches repository setup with Clue patch ([7475a56](https://github.com/nibih/morphe-patches/commit/7475a563330d665ab10858753148cbf1caf5a5b3))

### 🐛 Bug Fixes

* use Fingerprint.method in UnlockPlusPatch for morphe-patcher 2.8.2 ([379ba2d](https://github.com/nibih/morphe-patches/commit/379ba2dff1779f145212c829dd78bd4ba2dbdad8))
