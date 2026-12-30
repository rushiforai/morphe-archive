## [1.4.0](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0...v1.4.0) (2026-12-29)

### ✨ New Features

* **crunchyroll:** sync AniList when marked as watched ([609b802](https://github.com/Ikuradachi/Onmitsu/commit/609b802a447a0eb80526d8128f729bd8485df343))
* **crunchyroll:** update default patch selections and options ([e63ca1b](https://github.com/Ikuradachi/Onmitsu/commit/e63ca1b2d004507666bd4288c459e8ab0eb36321)), closes [#FFF066](https://github.com/Ikuradachi/Onmitsu/issues/FFF066) [#202020](https://github.com/Ikuradachi/Onmitsu/issues/202020)

### 🐛 Bug Fixes

* **crunchyroll:** retry AniList sync across ani.zip and Crunchyroll outages ([557e39b](https://github.com/Ikuradachi/Onmitsu/commit/557e39bcbff0682b6783e48781300dffc189c895))

## [1.4.0-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0...v1.4.0-dev.1) (2026-12-29)

### ✨ New Features

* **crunchyroll:** sync AniList when marked as watched ([609b802](https://github.com/Ikuradachi/Onmitsu/commit/609b802a447a0eb80526d8128f729bd8485df343))
* **crunchyroll:** update default patch selections and options ([e63ca1b](https://github.com/Ikuradachi/Onmitsu/commit/e63ca1b2d004507666bd4288c459e8ab0eb36321)), closes [#FFF066](https://github.com/Ikuradachi/Onmitsu/issues/FFF066) [#202020](https://github.com/Ikuradachi/Onmitsu/issues/202020)

### 🐛 Bug Fixes

* **crunchyroll:** retry AniList sync across ani.zip and Crunchyroll outages ([557e39b](https://github.com/Ikuradachi/Onmitsu/commit/557e39bcbff0682b6783e48781300dffc189c895))

## [1.3.0](https://github.com/Ikuradachi/Onmitsu/compare/v1.2.1...v1.3.0) (2026-12-29)

### ✨ New Features

* **crunchyroll:** add experimental AniList sync patch ([00c5a2c](https://github.com/Ikuradachi/Onmitsu/commit/00c5a2c3e5fa26cb6f22b87d3dce9b1659742310))
* **crunchyroll:** block Remote Config SSE, Crashlytics runtime queue, and Braze DUST ([5c1e684](https://github.com/Ikuradachi/Onmitsu/commit/5c1e684a803908ece29c50e55a2ae3a938239d44))
* **crunchyroll:** show download progress in episode notifications ([80e672e](https://github.com/Ikuradachi/Onmitsu/commit/80e672eb736c9a1149d54367dc4b41d310d3be84))

### 🔧 Improvements

* **crunchyroll:** move AniList disk I/O off UI thread and batch pending syncs ([f261f21](https://github.com/Ikuradachi/Onmitsu/commit/f261f21ed152acd0206d98942b97f0e973c11997))

### 🐛 Bug Fixes

* **crunchyroll:** adapt player toolbar fit for PiP and screen lock ([cabccf7](https://github.com/Ikuradachi/Onmitsu/commit/cabccf7dd354075e7ef99adbe6fded478faeb576))
* **crunchyroll:** confirm AniList disconnect, guard state load, drop permanent sync errors ([4046a37](https://github.com/Ikuradachi/Onmitsu/commit/4046a3722905c317df674af20bcc0608b24e3462))
* **crunchyroll:** delete the AniList token even when storage is full ([e593edc](https://github.com/Ikuradachi/Onmitsu/commit/e593edc465c784cf9857674e53088d27e1386628))
* **crunchyroll:** drop distant foreign title collisions and clear caches on disconnect ([9fd80ef](https://github.com/Ikuradachi/Onmitsu/commit/9fd80ef5f5742973692a84759a9b0aa4e292e86e))
* **crunchyroll:** expire unmatched AniList seasons, clear login flag on error, and clean helpers ([4eb2f22](https://github.com/Ikuradachi/Onmitsu/commit/4eb2f220891482b1114d2178841e8dea8e095ad3))
* **crunchyroll:** harden AniList GraphQL errors, recap guard, dub state, and ani.zip cooldown ([4657445](https://github.com/Ikuradachi/Onmitsu/commit/4657445b8e72b7b44092be862963f0dfdbd195b2))
* **crunchyroll:** harden AniList sync matching, retry backoff, and null guards ([4e3c552](https://github.com/Ikuradachi/Onmitsu/commit/4e3c5528896ef597c0318cf8cdb32df1c91e5043))
* **crunchyroll:** isolate failing AniList seasons and allow offline opt-out ([b7969cb](https://github.com/Ikuradachi/Onmitsu/commit/b7969cb1ce09dc092b81b7b190f29bbd16a3dfd4))
* **crunchyroll:** migrate dub offline opt-out and isolate per-item sync backoff ([8fca8df](https://github.com/Ikuradachi/Onmitsu/commit/8fca8dfc36bbf5e13d2981ec7d5f1352c5e78f3b))
* **crunchyroll:** reset corrupt AniList store, cap Retry-After, and reset client on login ([6ed9e46](https://github.com/Ikuradachi/Onmitsu/commit/6ed9e46ad75e28f96b997a9a3da249cfc3d42293))
* **crunchyroll:** stop retrying missing AniList panels and clarify lookup error text ([0bd4b4d](https://github.com/Ikuradachi/Onmitsu/commit/0bd4b4d548c2531d9599dd0111324ebc7fe24f1b))
* **crunchyroll:** use canonical season on partial opt-out failure and clear backoff after choose ([f6fe3ef](https://github.com/Ikuradachi/Onmitsu/commit/f6fe3efa9665775f372fde484f474df5ff6cbd79))

## [1.3.0-dev.9](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.8...v1.3.0-dev.9) (2026-12-28)

### ✨ New Features

* **crunchyroll:** show download progress in episode notifications ([80e672e](https://github.com/Ikuradachi/Onmitsu/commit/80e672eb736c9a1149d54367dc4b41d310d3be84))

## [1.3.0-dev.8](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.7...v1.3.0-dev.8) (2026-12-28)

### 🐛 Bug Fixes

* **crunchyroll:** isolate failing AniList seasons and allow offline opt-out ([b7969cb](https://github.com/Ikuradachi/Onmitsu/commit/b7969cb1ce09dc092b81b7b190f29bbd16a3dfd4))
* **crunchyroll:** migrate dub offline opt-out and isolate per-item sync backoff ([8fca8df](https://github.com/Ikuradachi/Onmitsu/commit/8fca8dfc36bbf5e13d2981ec7d5f1352c5e78f3b))
* **crunchyroll:** stop retrying missing AniList panels and clarify lookup error text ([0bd4b4d](https://github.com/Ikuradachi/Onmitsu/commit/0bd4b4d548c2531d9599dd0111324ebc7fe24f1b))
* **crunchyroll:** use canonical season on partial opt-out failure and clear backoff after choose ([f6fe3ef](https://github.com/Ikuradachi/Onmitsu/commit/f6fe3efa9665775f372fde484f474df5ff6cbd79))

## [1.3.0-dev.7](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.6...v1.3.0-dev.7) (2026-12-27)

### 🐛 Bug Fixes

* **crunchyroll:** adapt player toolbar fit for PiP and screen lock ([cabccf7](https://github.com/Ikuradachi/Onmitsu/commit/cabccf7dd354075e7ef99adbe6fded478faeb576))

## [1.3.0-dev.6](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.5...v1.3.0-dev.6) (2026-12-27)

### 🐛 Bug Fixes

* **crunchyroll:** reset corrupt AniList store, cap Retry-After, and reset client on login ([6ed9e46](https://github.com/Ikuradachi/Onmitsu/commit/6ed9e46ad75e28f96b997a9a3da249cfc3d42293))

## [1.3.0-dev.5](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.4...v1.3.0-dev.5) (2026-12-27)

### 🔧 Improvements

* **crunchyroll:** move AniList disk I/O off UI thread and batch pending syncs ([f261f21](https://github.com/Ikuradachi/Onmitsu/commit/f261f21ed152acd0206d98942b97f0e973c11997))

### 🐛 Bug Fixes

* **crunchyroll:** expire unmatched AniList seasons, clear login flag on error, and clean helpers ([4eb2f22](https://github.com/Ikuradachi/Onmitsu/commit/4eb2f220891482b1114d2178841e8dea8e095ad3))
* **crunchyroll:** harden AniList GraphQL errors, recap guard, dub state, and ani.zip cooldown ([4657445](https://github.com/Ikuradachi/Onmitsu/commit/4657445b8e72b7b44092be862963f0dfdbd195b2))

## [1.3.0-dev.4](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.3...v1.3.0-dev.4) (2026-12-26)

### 🐛 Bug Fixes

* **crunchyroll:** confirm AniList disconnect, guard state load, drop permanent sync errors ([4046a37](https://github.com/Ikuradachi/Onmitsu/commit/4046a3722905c317df674af20bcc0608b24e3462))
* **crunchyroll:** drop distant foreign title collisions and clear caches on disconnect ([9fd80ef](https://github.com/Ikuradachi/Onmitsu/commit/9fd80ef5f5742973692a84759a9b0aa4e292e86e))
* **crunchyroll:** harden AniList sync matching, retry backoff, and null guards ([4e3c552](https://github.com/Ikuradachi/Onmitsu/commit/4e3c5528896ef597c0318cf8cdb32df1c91e5043))

## [1.3.0-dev.3](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-12-26)

### 🐛 Bug Fixes

* **crunchyroll:** delete the AniList token even when storage is full ([e593edc](https://github.com/Ikuradachi/Onmitsu/commit/e593edc465c784cf9857674e53088d27e1386628))

## [1.3.0-dev.2](https://github.com/Ikuradachi/Onmitsu/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-12-26)

### ✨ New Features

* **crunchyroll:** add experimental AniList sync patch ([00c5a2c](https://github.com/Ikuradachi/Onmitsu/commit/00c5a2c3e5fa26cb6f22b87d3dce9b1659742310))

## [1.3.0-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.2.1...v1.3.0-dev.1) (2026-12-24)

### ✨ New Features

* **crunchyroll:** block Remote Config SSE, Crashlytics runtime queue, and Braze DUST ([5c1e684](https://github.com/Ikuradachi/Onmitsu/commit/5c1e684a803908ece29c50e55a2ae3a938239d44))

## [1.2.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.2.0...v1.2.1) (2026-12-24)

### 🐛 Bug Fixes

* harden bytecode liveness, R8 guards, and extension helpers ([006b8c0](https://github.com/Ikuradachi/Onmitsu/commit/006b8c05a93ae03174b1029dcb3d0c42192eba0c))
* resolve memory leak, wakelock race, swipe HUD/brightness, and proxy host case bugs ([d5c0a56](https://github.com/Ikuradachi/Onmitsu/commit/d5c0a56da7fb920424f13c74764da1877ad01839))
* update Crunchyroll target and fingerprints for 3.132.2 ([4ac2836](https://github.com/Ikuradachi/Onmitsu/commit/4ac283668a3a677ee757c3bf1e43b59dd5d4e7f3))

## [1.2.1-dev.2](https://github.com/Ikuradachi/Onmitsu/compare/v1.2.1-dev.1...v1.2.1-dev.2) (2026-12-24)

### 🐛 Bug Fixes

* update Crunchyroll target and fingerprints for 3.132.2 ([4ac2836](https://github.com/Ikuradachi/Onmitsu/commit/4ac283668a3a677ee757c3bf1e43b59dd5d4e7f3))

## [1.2.1-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.2.0...v1.2.1-dev.1) (2026-12-21)

### 🐛 Bug Fixes

* harden bytecode liveness, R8 guards, and extension helpers ([006b8c0](https://github.com/Ikuradachi/Onmitsu/commit/006b8c05a93ae03174b1029dcb3d0c42192eba0c))
* resolve memory leak, wakelock race, swipe HUD/brightness, and proxy host case bugs ([d5c0a56](https://github.com/Ikuradachi/Onmitsu/commit/d5c0a56da7fb920424f13c74764da1877ad01839))

## [1.2.0](https://github.com/Ikuradachi/Onmitsu/compare/v1.1.0...v1.2.0) (2026-12-21)

### ✨ New Features

* support v3.132.0, drop support v3.131.0 ([8cdd91c](https://github.com/Ikuradachi/Onmitsu/commit/8cdd91c1ac4b5fa697e7e70d38280f96673af340))

## [1.2.0-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.1.0...v1.2.0-dev.1) (2026-12-14)

### ✨ New Features

* support v3.132.0, drop support v3.131.0 ([8cdd91c](https://github.com/Ikuradachi/Onmitsu/commit/8cdd91c1ac4b5fa697e7e70d38280f96673af340))

## [1.1.0](https://github.com/Ikuradachi/Onmitsu/compare/v1.0.1...v1.1.0) (2026-12-08)

### ✨ New Features

* support v3.131.0, drop v3.130.2 ([d155449](https://github.com/Ikuradachi/Onmitsu/commit/d1554492f2d119993ce1c71171f70f7e5ac88cfb))

### 🐛 Bug Fixes

* disable 1 leaked telemetry (muxstats) ([e9afd16](https://github.com/Ikuradachi/Onmitsu/commit/e9afd166e4c33167b83d1e308882ed71bb8f0c53))
* disable uncovered bg service and telemetry patches ([9852182](https://github.com/Ikuradachi/Onmitsu/commit/9852182a78c19b1251900f25ea1e7fbe1778b7e6))
* keep alive when download patch ([77de82b](https://github.com/Ikuradachi/Onmitsu/commit/77de82b5e1acca95a2f39bea0a14128dec53cdf7))

## [1.1.0-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.0.2-dev.1...v1.1.0-dev.1) (2026-12-08)

### ✨ New Features

* support v3.131.0, drop v3.130.2 ([d155449](https://github.com/Ikuradachi/Onmitsu/commit/d1554492f2d119993ce1c71171f70f7e5ac88cfb))

### 🐛 Bug Fixes

* disable 1 leaked telemetry (muxstats) ([e9afd16](https://github.com/Ikuradachi/Onmitsu/commit/e9afd166e4c33167b83d1e308882ed71bb8f0c53))
* disable uncovered bg service and telemetry patches ([9852182](https://github.com/Ikuradachi/Onmitsu/commit/9852182a78c19b1251900f25ea1e7fbe1778b7e6))

## [1.0.2-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.0.1...v1.0.2-dev.1) (2026-12-05)

### 🐛 Bug Fixes

* keep alive when download patch ([77de82b](https://github.com/Ikuradachi/Onmitsu/commit/77de82b5e1acca95a2f39bea0a14128dec53cdf7))

## [1.0.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.0.0...v1.0.1) (2026-12-04)

### 🐛 Bug Fixes

* offline playback loop patches (miss target) ([994f310](https://github.com/Ikuradachi/Onmitsu/commit/994f310e4ced31e1bd96bfe2c5d8a26090b4401c))

## [1.0.1-dev.1](https://github.com/Ikuradachi/Onmitsu/compare/v1.0.0...v1.0.1-dev.1) (2026-12-04)

### 🐛 Bug Fixes

* offline playback loop patches (miss target) ([994f310](https://github.com/Ikuradachi/Onmitsu/commit/994f310e4ced31e1bd96bfe2c5d8a26090b4401c))

## 1.0.0 (2026-12-02)

### ✨ New Features

* initial Onmitsu patches for Crunchyroll ([73771cd](https://github.com/Ikuradachi/Onmitsu/commit/73771cdced83b55219ed5ef6267976ae9e17824a))

## 1.0.0-dev.1 (2026-12-02)

### ✨ New Features

* initial Onmitsu patches for Crunchyroll ([73771cd](https://github.com/Ikuradachi/Onmitsu/commit/73771cdced83b55219ed5ef6267976ae9e17824a))
