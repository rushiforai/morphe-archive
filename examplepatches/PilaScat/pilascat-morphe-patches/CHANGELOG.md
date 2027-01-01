## [1.5.0](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.4.0...v1.5.0) (2026-12-31)

### ✨ New Features

* add New York Times patches (ads, tracking, consent, paywall, onboarding) ([cf6f3d0](https://github.com/PilaScat/pilascat-morphe-patches/commit/cf6f3d0a61200f38ae15a32b3eba6be780f82733))

### 🐛 Bug Fixes

* avoid Firebase Perf startup deadlock in 3B Meteo ([93fb39e](https://github.com/PilaScat/pilascat-morphe-patches/commit/93fb39e1693d421ec46367156c964f59162159fd))
* call super.onCreate before finish in NYT onboarding skip ([b1c5a2b](https://github.com/PilaScat/pilascat-morphe-patches/commit/b1c5a2b086f7d6ed46ee229c0d439874814428cb))
* correct 3bmeteo iubenda fetch kill and wetter FirebaseInitProvider return value ([155bf82](https://github.com/PilaScat/pilascat-morphe-patches/commit/155bf8255856c0c0afa17d0464f5716f546b21ae))
* keep FirebaseApp initialized in Wetter FirebaseInitProvider ([fa7c2ed](https://github.com/PilaScat/pilascat-morphe-patches/commit/fa7c2ed3baf103e3395567286d12fcab954c9f08))
* no-op comScore Java wrappers instead of native bridge methods ([a27793b](https://github.com/PilaScat/pilascat-morphe-patches/commit/a27793bfc8150c284498237aa710bd18590ca10d))
* resolve crash after consent patches in Wetter and 3B Meteo ([5087cae](https://github.com/PilaScat/pilascat-morphe-patches/commit/5087caeb999c91130972c7b2756d3ffd47e44a6c))

## [1.5.0-dev.5](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.5.0-dev.4...v1.5.0-dev.5) (2026-12-31)

### 🐛 Bug Fixes

* avoid Firebase Perf startup deadlock in 3B Meteo ([93fb39e](https://github.com/PilaScat/pilascat-morphe-patches/commit/93fb39e1693d421ec46367156c964f59162159fd))

## [1.5.0-dev.4](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-12-31)

### 🐛 Bug Fixes

* resolve crash after consent patches in Wetter and 3B Meteo ([5087cae](https://github.com/PilaScat/pilascat-morphe-patches/commit/5087caeb999c91130972c7b2756d3ffd47e44a6c))

## [1.5.0-dev.3](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-12-31)

### 🐛 Bug Fixes

* call super.onCreate before finish in NYT onboarding skip ([b1c5a2b](https://github.com/PilaScat/pilascat-morphe-patches/commit/b1c5a2b086f7d6ed46ee229c0d439874814428cb))
* keep FirebaseApp initialized in Wetter FirebaseInitProvider ([fa7c2ed](https://github.com/PilaScat/pilascat-morphe-patches/commit/fa7c2ed3baf103e3395567286d12fcab954c9f08))

## [1.5.0-dev.2](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-12-31)

### 🐛 Bug Fixes

* no-op comScore Java wrappers instead of native bridge methods ([a27793b](https://github.com/PilaScat/pilascat-morphe-patches/commit/a27793bfc8150c284498237aa710bd18590ca10d))

## [1.5.0-dev.1](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.4.0...v1.5.0-dev.1) (2026-12-31)

### ✨ New Features

* add New York Times patches (ads, tracking, consent, paywall, onboarding) ([cf6f3d0](https://github.com/PilaScat/pilascat-morphe-patches/commit/cf6f3d0a61200f38ae15a32b3eba6be780f82733))

### 🐛 Bug Fixes

* correct 3bmeteo iubenda fetch kill and wetter FirebaseInitProvider return value ([155bf82](https://github.com/PilaScat/pilascat-morphe-patches/commit/155bf8255856c0c0afa17d0464f5716f546b21ae))

## [1.4.0](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.3.0...v1.4.0) (2026-12-31)

### ✨ New Features

* **wetter,meteo3b:** add Block data collection patches for AppsFlyer/iubenda/Sentry/Firebase tracking ([955963d](https://github.com/PilaScat/pilascat-morphe-patches/commit/955963df9504b61744e56597eab00bf14f2ac728))

## [1.4.0-dev.1](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.3.0...v1.4.0-dev.1) (2026-12-31)

### ✨ New Features

* **wetter,meteo3b:** add Block data collection patches for AppsFlyer/iubenda/Sentry/Firebase tracking ([955963d](https://github.com/PilaScat/pilascat-morphe-patches/commit/955963df9504b61744e56597eab00bf14f2ac728))

## [1.3.0](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.2.0...v1.3.0) (2026-12-31)

### ✨ New Features

* **wetter,meteo3b:** Block data collection patches + updated docs ([7ab1cf2](https://github.com/PilaScat/pilascat-morphe-patches/commit/7ab1cf29db16a72f78aceafc3998c0efa49c5567))

## [1.2.0](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.1.0...v1.2.0) (2026-12-31)

### ✨ New Features

* add patches for NYT, WSJ, Reuters, 3B Meteo, WetterOnline and Prezzi Benzina ([7bd5a4c](https://github.com/PilaScat/pilascat-morphe-patches/commit/7bd5a4c3229495af55830e2ce8125d4cc285775f))
* force dark theme for Wetter, ads+CMP bypass for 3B Meteo, drop Fuel patches ([065b02f](https://github.com/PilaScat/pilascat-morphe-patches/commit/065b02f4ac7ea2f23126baf79255c522bc9684bd))

## [1.2.0-dev.1](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-12-31)

### ✨ New Features

* add patches for NYT, WSJ, Reuters, 3B Meteo, WetterOnline and Prezzi Benzina ([7bd5a4c](https://github.com/PilaScat/pilascat-morphe-patches/commit/7bd5a4c3229495af55830e2ce8125d4cc285775f))
* force dark theme for Wetter, ads+CMP bypass for 3B Meteo, drop Fuel patches ([065b02f](https://github.com/PilaScat/pilascat-morphe-patches/commit/065b02f4ac7ea2f23126baf79255c522bc9684bd))

## [1.1.0](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.0.1...v1.1.0) (2026-12-14)

### ✨ New Features

* **YouTube - Disable Shorts scrolling:** Remove the patch, now in Morphe 2.6.0 ([fff4ad8](https://github.com/PilaScat/pilascat-morphe-patches/commit/fff4ad8bb2d75dc75d60dfece9b57d856219c462)), closes [MorpheApp/morphe-patches#6164](https://github.com/MorpheApp/morphe-patches/issues/6164) [MorpheApp/morphe-patches#6171](https://github.com/MorpheApp/morphe-patches/issues/6171)

## [1.1.0-dev.1](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.0.1...v1.1.0-dev.1) (2026-12-14)

### ✨ New Features

* **YouTube - Disable Shorts scrolling:** Remove the patch, now in Morphe 2.6.0 ([fff4ad8](https://github.com/PilaScat/pilascat-morphe-patches/commit/fff4ad8bb2d75dc75d60dfece9b57d856219c462)), closes [MorpheApp/morphe-patches#6164](https://github.com/MorpheApp/morphe-patches/issues/6164) [MorpheApp/morphe-patches#6171](https://github.com/MorpheApp/morphe-patches/issues/6171)

## [1.0.1](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.0.0...v1.0.1) (2026-12-10)

### 🐛 Bug Fixes

* **X - App lock:** App lock does not ask to unlock on X 12.48.1 ([a9cefdb](https://github.com/PilaScat/pilascat-morphe-patches/commit/a9cefdb3f830c1a26d9155bc8a825d168e650e00))

## [1.0.1-dev.1](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.0.0...v1.0.1-dev.1) (2026-12-10)

### 🐛 Bug Fixes

* **X - App lock:** App lock does not ask to unlock on X 12.48.1 ([a9cefdb](https://github.com/PilaScat/pilascat-morphe-patches/commit/a9cefdb3f830c1a26d9155bc8a825d168e650e00))

## 1.0.0 (2026-12-10)

### ✨ New Features

* **X - App lock:** Support X 12.48.1-prod.01 ([c41e164](https://github.com/PilaScat/pilascat-morphe-patches/commit/c41e1642dc27cc8f307500845d34c3ded1a357da))
* **X:** Add "App lock" patch ([8e283da](https://github.com/PilaScat/pilascat-morphe-patches/commit/8e283da83f145326060d1ab0d319df73f0ac74fa)), closes [#2318](https://github.com/PilaScat/pilascat-morphe-patches/issues/2318)
* **YouTube:** Add "Disable Shorts scrolling" patch ([8f48d36](https://github.com/PilaScat/pilascat-morphe-patches/commit/8f48d36aa952fbd02ea6f719466c726313a4db88))

### 🐛 Bug Fixes

* **YouTube - Disable Shorts scrolling:** Let Shorts autoplay go to the next Short ([9e76736](https://github.com/PilaScat/pilascat-morphe-patches/commit/9e76736400fa06385a1b0f516aa399aa040f37f6))

## [1.0.0-dev.3](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-12-09)

### 🐛 Bug Fixes

* **YouTube - Disable Shorts scrolling:** Let Shorts autoplay go to the next Short ([9e76736](https://github.com/PilaScat/pilascat-morphe-patches/commit/9e76736400fa06385a1b0f516aa399aa040f37f6))

## [1.0.0-dev.2](https://github.com/PilaScat/pilascat-morphe-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-12-09)

### ✨ New Features

* **X - App lock:** Support X 12.48.1-prod.01 ([c41e164](https://github.com/PilaScat/pilascat-morphe-patches/commit/c41e1642dc27cc8f307500845d34c3ded1a357da))
* **X:** Add "App lock" patch ([8e283da](https://github.com/PilaScat/pilascat-morphe-patches/commit/8e283da83f145326060d1ab0d319df73f0ac74fa)), closes [#2318](https://github.com/PilaScat/pilascat-morphe-patches/issues/2318)

## 1.0.0-dev.1 (2026-12-09)

### ✨ New Features

* **YouTube:** Add "Disable Shorts scrolling" patch ([8f48d36](https://github.com/PilaScat/pilascat-morphe-patches/commit/8f48d36aa952fbd02ea6f719466c726313a4db88))
