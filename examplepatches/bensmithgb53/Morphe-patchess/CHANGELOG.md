## [1.9.1](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.9.0...v1.9.1) (2026-12-31)

### 🐛 Bug Fixes

* **keep:** bypass requestGoogleAccountsAccess SecurityException on MicroG RE ([d3fb20c](https://github.com/bensmithgb53/Morphe-patchess/commit/d3fb20c43c7b7ff019f27b756faf214bdb446f83))

## [1.9.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.14...v1.9.0) (2026-12-30)

### ✨ New Features

* add Keep Notes and Pixel Camera patches, update Quick IPTV, remove example app ([1ec543e](https://github.com/bensmithgb53/Morphe-patchess/commit/1ec543e2444fbf2a2a02f9c9373fad8dcae6f4f3))

### 🐛 Bug Fixes

* include Nutracheck in README patches table with placeholder files ([1887b4e](https://github.com/bensmithgb53/Morphe-patchess/commit/1887b4e2a35bd7c7cccce1650a568ea37b67d856))
* remove example app targets and update README patches table ([d61b88b](https://github.com/bensmithgb53/Morphe-patchess/commit/d61b88b8e31b7f3f834e02f8f7ce032accaa11ef))

## [1.8.14](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.13...v1.8.14) (2026-12-18)

### 🐛 Bug Fixes

* reset lastAttemptForwardedBytes before openUpstream so 407 errors trigger backoff ([8ffaf6f](https://github.com/bensmithgb53/Morphe-patchess/commit/8ffaf6f7bf435695c012b3f23abac1dc5d915a84))

## [1.8.13](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.12...v1.8.13) (2026-12-18)

### 🐛 Bug Fixes

* reset proxy failure counter when data was streamed before read timeout ([4a31019](https://github.com/bensmithgb53/Morphe-patchess/commit/4a31019ed48ad40e8983c528e8be893df4268d09))

## [1.8.12](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.11...v1.8.12) (2026-12-18)

### 🐛 Bug Fixes

* lower proxy read timeout to 5s so stalls stitch before 10s watchdog ([00c5433](https://github.com/bensmithgb53/Morphe-patchess/commit/00c543348e1eeb80acd1c7fe853409da7c581016))

## [1.8.11](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.10...v1.8.11) (2026-12-18)

### 🐛 Bug Fixes

* back off cleanly on 407 rate-limits and cancel pending reconnect on playback resume ([cb7ad35](https://github.com/bensmithgb53/Morphe-patchess/commit/cb7ad350f93a3e141e9a36be4beba5b376ec9138))

## [1.8.10](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.9...v1.8.10) (2026-12-18)

### 🐛 Bug Fixes

* calibrate stitch PTS gap dynamically using measured audio PES step ([d47eb7b](https://github.com/bensmithgb53/Morphe-patchess/commit/d47eb7befb4c4f5b530b2d75760359b068c6f832))

## [1.8.9](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.8...v1.8.9) (2026-12-18)

### 🐛 Bug Fixes

* avoid premature reload while STATE_BUFFERING is actively filling buffer ([3d3a86a](https://github.com/bensmithgb53/Morphe-patchess/commit/3d3a86afdc2d9af0bb44425f57bee975d6ee4b4b))

## [1.8.8](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.7...v1.8.8) (2026-12-18)

### 🐛 Bug Fixes

* raise stitch PTS gap to 400ms to prevent multi-frame audio discontinuity ([df0fc81](https://github.com/bensmithgb53/Morphe-patchess/commit/df0fc81a52913ed997f70b9f521269f9e736288b))

## [1.8.7](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.6...v1.8.7) (2026-12-17)

### 🐛 Bug Fixes

* pin audioPid when skipping stitch overlap and calibrating PTS ([628db86](https://github.com/bensmithgb53/Morphe-patchess/commit/628db866bef76717b075ace37de11c6ace3f42e2))

## [1.8.6](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.5...v1.8.6) (2026-12-17)

### 🐛 Bug Fixes

* raise stitch overlap skip cap to 262144 packets and 60s window ([a780a43](https://github.com/bensmithgb53/Morphe-patchess/commit/a780a4301f39727f304fcb57f458f85b29e9074c))

## [1.8.5](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.4...v1.8.5) (2026-12-17)

### 🐛 Bug Fixes

* skip already-played ring-buffer overlap when stitching TS streams ([172be49](https://github.com/bensmithgb53/Morphe-patchess/commit/172be49402427e8182275ae2875bdb8dbbe6ad52))

## [1.8.4](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.3...v1.8.4) (2026-12-17)

### 🐛 Bug Fixes

* raise stitch pre-calibration buffer to 4096 packets with fallback PTS ([10cb12d](https://github.com/bensmithgb53/Morphe-patchess/commit/10cb12d94273b040d43fbee41e456af3535ec1a8))

## [1.8.3](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.2...v1.8.3) (2026-12-16)

### 🐛 Bug Fixes

* require 2-packet TS sync and drop pre-PUSI video packets on stitch ([58689eb](https://github.com/bensmithgb53/Morphe-patchess/commit/58689eb92a034e233010dc767c6e2ecd78cac9d1))

## [1.8.2](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.1...v1.8.2) (2026-12-16)

### 🐛 Bug Fixes

* calibrate TS stitch PTS offset on first audio PES packet ([3d5ec7c](https://github.com/bensmithgb53/Morphe-patchess/commit/3d5ec7c7a27f2d99722bacbc1527ec5560b2dc31))

## [1.8.1](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.8.0...v1.8.1) (2026-12-16)

### 🐛 Bug Fixes

* rewrite MPEG-TS PCR/PTS/DTS timestamps across proxy stitches ([8e71413](https://github.com/bensmithgb53/Morphe-patchess/commit/8e7141319f43e16ac279ee26257af846472ef750))

## [1.8.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.7.5...v1.8.0) (2026-12-16)

### ✨ New Features

* add localhost MPEG-TS stitching proxy for seamless reconnects ([14dc47f](https://github.com/bensmithgb53/Morphe-patchess/commit/14dc47fd28e136b72a30b7e6532ac95cd642c14e))

## [1.7.5](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.7.4...v1.7.5) (2026-12-16)

### 🐛 Bug Fixes

* use Lt24.L0 first match + 4 for M3uParserFingerprint ([ec73db9](https://github.com/bensmithgb53/Morphe-patchess/commit/ec73db9932eabba1f2efbb5ca513ea7b9f3d345c))

## [1.7.4](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.7.3...v1.7.4) (2026-12-16)

### 🐛 Bug Fixes

* support EXTVLCOPT headers and 0ms initial STATE_ENDED reload ([cd67573](https://github.com/bensmithgb53/Morphe-patchess/commit/cd67573901e0347ec50a6859795caa10e2a5bd4f))

## [1.7.3](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.7.2...v1.7.3) (2026-12-16)

### 🐛 Bug Fixes

* invert c33.l background check so watchdog and Play recovery run in foreground ([fa25b33](https://github.com/bensmithgb53/Morphe-patchess/commit/fa25b3368151dc88fc44da2615d891ce8eadfb97))

## [1.7.2](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.7.1...v1.7.2) (2026-12-16)

### 🐛 Bug Fixes

* reload live streams with TIME_UNSET and hook channel-open path ([c43cf49](https://github.com/bensmithgb53/Morphe-patchess/commit/c43cf49f3313a8278379baf33f4424bc756621a4))

## [1.7.1](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.7.0...v1.7.1) (2026-12-16)

### 🐛 Bug Fixes

* monitor STATE_READY stalls and recover on manual Play ([9d92384](https://github.com/bensmithgb53/Morphe-patchess/commit/9d92384a589165f042879b8b828ecc3e269106ba))

## [1.7.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.6.0...v1.7.0) (2026-12-16)

### ✨ New Features

* add Quick IPTV live stream stability and auto-reconnect patch ([39102ca](https://github.com/bensmithgb53/Morphe-patchess/commit/39102ca758e72da4d29af0fead242931c47ec5de))

## [1.6.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.5.0...v1.6.0) (2026-12-08)

### ✨ New Features

* trigger search health checks when on-screen keyboard closes ([1b772d0](https://github.com/bensmithgb53/Morphe-patchess/commit/1b772d048ba96f6dbda94366e83fef79856956ff))

## [1.5.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.4.0...v1.5.0) (2026-12-08)

### ✨ New Features

* add 550ms search debounce and Android TV long-press menu fix ([58a31e1](https://github.com/bensmithgb53/Morphe-patchess/commit/58a31e17470158f5e5949e2b1b426b7fa6a0fe10))

## [1.3.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.2.2...v1.3.0) (2026-12-07)

### ✨ New Features

* speed up channel probing and bypass PairIP Play Store check ([7056fd1](https://github.com/bensmithgb53/Morphe-patchess/commit/7056fd17f2a375a329f4613c43dcf1e83da87328))

## [1.2.1](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.2.0...v1.2.1) (2026-12-07)

### 🐛 Bug Fixes

* sequential IPTV-safe probing and generation-safe Favorites re-entry ([af5db82](https://github.com/bensmithgb53/Morphe-patchess/commit/af5db827393283c457d40fb4741c109bc0c31b29))

## [1.2.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.1.0...v1.2.0) (2026-12-07)

### ✨ New Features

* add Favorites health checks and cross-protocol redirect probe fix ([2c9ad57](https://github.com/bensmithgb53/Morphe-patchess/commit/2c9ad5761a298a8361eb579499e10c818edfc71a))

## [1.1.0](https://github.com/bensmithgb53/Morphe-patchess/compare/v1.0.0...v1.1.0) (2026-12-07)

### ✨ New Features

* Quick IPTV 2.4 search-only stream health check patch ([2b36663](https://github.com/bensmithgb53/Morphe-patchess/commit/2b36663676601c02b0637b4e37cd143ce9f30ec3))
