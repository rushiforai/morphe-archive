## [1.5.0](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.4.0...v1.5.0) (2026-12-12)

### ✨ New Features

* switch to 1MB x 12 full-speed burst with precision hysteresis buffer gate, concurrency taper, photo exemption, and hard stop on exit ([92129d0](https://github.com/showfor/morphe-tg-bandwidth/commit/92129d0041fdc4a273c3f988e0ddaa54bf600f6a))

## [1.4.0](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.3.0...v1.4.0) (2026-12-12)

### ✨ New Features

* widen speed caps to 20MB/s with adaptive chunks, remove MB cap on 10s startup burst, exempt photos, and hard-stop exited video downloads ([df125b1](https://github.com/showfor/morphe-tg-bandwidth/commit/df125b13eb3d32b9e70970547c561533a5e75da5))

## [1.3.0](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.2.0...v1.3.0) (2026-12-12)

### ✨ New Features

* redesign UI with minimalist Notion aesthetic (zero emojis, status dots, segmented pills, tabular numerals) ([95c7e2a](https://github.com/showfor/morphe-tg-bandwidth/commit/95c7e2a5c65c4e09d8774b7d784412390868b9f1))

## [1.2.0](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.1.0...v1.2.0) (2026-12-12)

### ✨ New Features

* make smart startup burst configurable (0-10s slider, default 6s) ([2198c1b](https://github.com/showfor/morphe-tg-bandwidth/commit/2198c1bb910d2ad558bd46c38358090d5d8322f2))

## [1.1.0](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.0.2...v1.1.0) (2026-12-12)

### ✨ New Features

* fix live speed hook, add TrafficStats dual-source metering, smart startup burst, slider settings UI, and draggable auto-fade HUD ([c0be3ed](https://github.com/showfor/morphe-tg-bandwidth/commit/c0be3ed49b9fa6239e9d18a9ca9c4c4fbab2d586))

## [1.0.2](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.0.1...v1.0.2) (2026-12-12)

### 🐛 Bug Fixes

* resolve ART VerifyError register clobbering in updateParams, startDownloadRequest, and DataSettingsActivity ([34cefc7](https://github.com/showfor/morphe-tg-bandwidth/commit/34cefc7bcc5702c703f54e84b03f880859b91c23))

## [1.0.1](https://github.com/showfor/morphe-tg-bandwidth/compare/v1.0.0...v1.0.1) (2026-12-12)

### 🐛 Bug Fixes

* support Telegram 12.10.1 fingerprints, ExoPlayer2, ApplicationLoader, and safe high-register hooks ([874022d](https://github.com/showfor/morphe-tg-bandwidth/commit/874022d99e080f19e595be6234ca9a2a3d80c135))

## 1.0.0 (2026-12-12)

### ✨ New Features

* initial Telegram bidirectional bandwidth, preload cutoff, HUD, and coexistence Morphe patches ([c5547ef](https://github.com/showfor/morphe-tg-bandwidth/commit/c5547ef452068dfb406146f624340788ee8e2200))

### 🐛 Bug Fixes

* mark gradlew executable for Linux GitHub Actions ([0b103e6](https://github.com/showfor/morphe-tg-bandwidth/commit/0b103e654278cb3dfe65c033872b0f7e10520a0a))
