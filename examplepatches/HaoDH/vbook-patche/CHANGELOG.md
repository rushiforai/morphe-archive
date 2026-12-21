## [1.21.0](https://github.com/HaoDH/vbook-patche/compare/v1.20.1...v1.21.0) (2026-12-20)

### ✨ New Features

* **convert-editor:** translate Chinese discovery lists (1.17.0) ([a55ef7a](https://github.com/HaoDH/vbook-patche/commit/a55ef7a5f6d49d5d1be7eb34594b697a74fda081))

## [1.20.1](https://github.com/HaoDH/vbook-patche/compare/v1.20.0...v1.20.1) (2026-12-20)

### 🐛 Bug Fixes

* **convert-editor:** retry DeepSeek 5xx/429, longer timeout, in-flight dedupe, non-fatal cache save (1.16.1) ([73f5541](https://github.com/HaoDH/vbook-patche/commit/73f5541c5312eb431e43cb983b658e014f790baa))

## [1.20.0](https://github.com/HaoDH/vbook-patche/compare/v1.19.0...v1.20.0) (2026-12-20)

### ✨ New Features

* **convert-editor:** translate the Chinese detail page (1.16.0) ([3edf4bd](https://github.com/HaoDH/vbook-patche/commit/3edf4bdf68617b32cc47e9fd8dbb69bc2367632e))

## [1.19.0](https://github.com/HaoDH/vbook-patche/compare/v1.18.0...v1.19.0) (2026-12-20)

### ✨ New Features

* **convert-editor:** translate Chinese chapter titles in the table of contents (1.15.0) ([c01dd43](https://github.com/HaoDH/vbook-patche/commit/c01dd435940438397a92eea2f04e8af9bb3a9978))

## [1.18.0](https://github.com/HaoDH/vbook-patche/compare/v1.17.0...v1.18.0) (2026-12-20)

### ✨ New Features

* **convert-editor:** DeepSeek only, detailed last error, vi-convert source (1.14.0, Local 1.7.1) ([7ab27ce](https://github.com/HaoDH/vbook-patche/commit/7ab27ceebc06374adfc06655e05da59d0fdcd3cf))

### 🐛 Bug Fixes

* **convert-editor:** never fail a finished chapter on APK lock/unlock problems ([df4f4a6](https://github.com/HaoDH/vbook-patche/commit/df4f4a679e37b902877624005bdcbcba31de2e03))

## [1.17.0](https://github.com/HaoDH/vbook-patche/compare/v1.16.0...v1.17.0) (2026-12-20)

### ✨ New Features

* **convert-editor:** translate Chinese raw chapters, accept their longer output (1.13.0, Local 1.7.0) ([78957b4](https://github.com/HaoDH/vbook-patche/commit/78957b42890533b37569362a6e90328cea5bea84))

## [1.16.0](https://github.com/HaoDH/vbook-patche/compare/v1.15.0...v1.16.0) (2026-12-21)

### Updated App Support

* Add native reader AI for official vBook1.4.0 ARM64/versionCode44; retain all9 existing targets.
* Preserve local Premium, queue/saved translations, title protection, position mapping and bounded TTS prefetch while adapting to1.4.0.
* Update renamed reader fields/methods, saved-title and foreground registers, startup anchor registers, edit-event anchor mapping, TTS provider metadata and Premium tuple ABI.
* Verified host/native checks and36 reflection contracts. Actual Morphe roundtrip covers27 replacements,2 native declarations,27,230 original classes/123,070 methods and56 helpers; original resources/libraries remain.

Built and verified locally; GitHub Actions did not run. Device runtime on1.4.0 remains unverified; APK is offered as a prerelease.

## [1.15.0](https://github.com/HaoDH/vbook-patche/compare/v1.14.0...v1.15.0) (2026-12-16)

### Updated App Support

* Add native reader AI for official vBook1.3.8 ARM64/versionCode42; retain all8 existing targets.
* Keep local Premium, queue/saved translations, title protection, position mapping and bounded TTS prefetch while preserving upstream Japanese/Korean/Western name, Community block, error and E-ink changes.
* Update TextTranslateContent segments/comments lists and constructor, restored translated getter, coroutine/title-guard registers, parser mappings and TTS provider metadata ABI.
* Verified host/native checks and36 reflection contracts. Actual Morphe roundtrip covers27 replacements,2 native declarations,25,884 original classes/117,438 methods and56 helpers; original resources/libraries remain.

Built and verified locally; GitHub Actions did not run. Device runtime on1.3.8 remains unverified; APK is offered as a prerelease.

## [1.14.0](https://github.com/HaoDH/vbook-patche/compare/v1.13.0...v1.14.0) (2026-12-13)

### Updated App Support

* Add native reader AI for official vBook1.3.7 ARM64/versionCode41; retain all7 existing targets.
* Keep local Premium, queue/saved translations, title protection, position mapping and bounded TTS prefetch while preserving upstream ebook/sync changes.
* Update raw-result and translated-result ABI, removed content getter, HTML-body lookup, reader formatter, coroutine registers and reordered TTS warmup parameters.
* Verified host/native checks and36 reflection contracts. Actual Morphe roundtrip covers27 replacements,2 native declarations,25,932 original classes/117,231 methods and56 helpers; original resources/libraries remain.

Built and verified locally; GitHub Actions did not run. Device runtime on1.3.7 remains unverified; APK is offered as a prerelease.

## [1.13.0](https://github.com/HaoDH/vbook-patche/compare/v1.12.0...v1.13.0) (2026-12-12)

### Updated App Support

* Add Native reader AI for official vBook1.3.6 ARM64/versionCode40; retain all6 existing patch targets.
* Preserve AI queue/saved translations, chapter-title protection, reading position, local Premium and bounded TTS prefetch. Adapt account constructors, startup bookmark/progress registers and translation deletion hooks to1.3.6.
* Keep the stock decoder and add the pinned legacy compatibility decoder alongside it. Merge identical D8-generated annotations without allowing actual patch-class collisions.
* Actual Morphe roundtrip verifies27 replacements,2 approved native declarations,25,775 stock classes/116,419 methods and56 helpers. All original resources/libraries are preserved. Wrong metadata and a tampered native method are rejected.

Built and verified locally; GitHub Actions did not run. Device runtime on1.3.6 remains unverified; APK is available as a prerelease.

## [1.12.0](https://github.com/HaoDH/vbook-patche/compare/v1.11.1...v1.12.0) (2026-12-09)

### Updated App Support

* Add Native reader AI for official vBook1.3.5 ARM64/versionCode38. Keeps queue/saved chapters, title/TTS fixes and local Premium state. Adds a pinned legacy-source fallback alongside the unchanged stock decoder.
* Actual Morphe roundtrip verified27 replacements,2 approved native declarations,25,712 stock classes/116,130 stock methods and56 helpers. Original resources/native libraries are preserved.
* Existing5 patch targets are unchanged. Device runtime on1.3.5 remains unverified; APK is offered as a prerelease.

Release prepared locally from the verified bundle because GitHub Actions could not start due to the account billing/spending-limit restriction. No CI success is claimed.

## [1.11.1](https://github.com/HaoDH/vbook-patche/compare/v1.11.0...v1.11.1) (2026-12-04)

### 🐛 Bug Fixes

* match native offscreen result constructor on vBook 1.3.3 ([dc60af5](https://github.com/HaoDH/vbook-patche/commit/dc60af5b0bfa33799d37b6a37ad70d6c5eddd9c6))

## [1.11.0](https://github.com/HaoDH/vbook-patche/compare/v1.10.2...v1.11.0) (2026-12-04)

### ✨ New Features

* preload TTS segments and prepare next chapter earlier ([f95ee59](https://github.com/HaoDH/vbook-patche/commit/f95ee597a08d30b239d64ddf3469a4ae01030bf3))

## [1.10.2](https://github.com/HaoDH/vbook-patche/compare/v1.10.1...v1.10.2) (2026-12-04)

### 🐛 Bug Fixes

* restore Premium and source compatibility on vBook 1.3.3 ([1d35262](https://github.com/HaoDH/vbook-patche/commit/1d35262db0a02a37574ed4e0ba1f59388b9b0eea))

## [1.10.1](https://github.com/HaoDH/vbook-patche/compare/v1.10.0...v1.10.1) (2026-12-04)

### 🐛 Bug Fixes

* isolate editing language gate from discovery state ([8969610](https://github.com/HaoDH/vbook-patche/commit/8969610057ed107834044e6ea0d2cbe1964c7fca))

## [1.10.0](https://github.com/HaoDH/vbook-patche/compare/v1.9.0...v1.10.0) (2026-12-04)

### ✨ New Features

* support vBook 1.3.3 ARM64 with AI12 ([890f32c](https://github.com/HaoDH/vbook-patche/commit/890f32c28a4d686307e61642bd8f252d9bc74b6c))

## [1.9.0](https://github.com/HaoDH/vbook-patche/compare/v1.8.0...v1.9.0) (2026-12-03)

### ✨ New Features

* **convert-editor-local:** sync listening mode, plain output, chapter context and name normalization (1.4.0) ([5000c03](https://github.com/HaoDH/vbook-patche/commit/5000c036d9c4a0ba49b1eb2d57a8eba522723a88))
* **convert-editor:** compact usage report with per-day lines and old DeepSeek cost estimates (1.10.1) ([c6a5321](https://github.com/HaoDH/vbook-patche/commit/c6a5321ef9afab636360f76dbf7d60a5938b0896))
* **convert-editor:** failure reasons, free-source chain, monthly DeepSeek budget, address memory (1.11.0) ([7d8a4ec](https://github.com/HaoDH/vbook-patche/commit/7d8a4ec7feca799dba2b9e633b100d6151091895))
* **convert-editor:** name list import, gender/role memory, style sample, chapter titles, TOC names (1.12.0, Local 1.6.0) ([c330fc2](https://github.com/HaoDH/vbook-patche/commit/c330fc248930efdde21f94810823afd2ece7d814))

### 🐛 Bug Fixes

* **convert-editor:** turn TTS listening mode off by default (1.11.1, Local 1.5.1) ([e3262a0](https://github.com/HaoDH/vbook-patche/commit/e3262a0414cbfe38c9e03477ced9c1a2d74007c4))

## [1.8.0](https://github.com/HaoDH/vbook-patche/compare/v1.7.0...v1.8.0) (2026-12-02)

### ✨ New Features

* **convert-editor:** listening mode, plain output, chapter context and cheaper prompts (1.10.0) ([4c8f7d5](https://github.com/HaoDH/vbook-patche/commit/4c8f7d59f8b378c04325cb0549e46e88beb36df9))

## [1.7.0](https://github.com/HaoDH/vbook-patche/compare/v1.6.0...v1.7.0) (2026-11-30)

### ✨ New Features

* **convert-editor:** compact chapter cache, clear-cache action, DeepSeek cost estimate ([f013286](https://github.com/HaoDH/vbook-patche/commit/f013286062433819a65a3df293dae501cfd2802d))

### 🐛 Bug Fixes

* **convert-editor:** clear cache row by row instead of guessing bulk clear arguments ([e5ecd1b](https://github.com/HaoDH/vbook-patche/commit/e5ecd1b6dd61891322b54cb1c94f00e729e7b88b))

## [1.6.0](https://github.com/HaoDH/vbook-patche/compare/v1.5.2...v1.6.0) (2026-11-30)

### ✨ New Features

* **convert-editor:** better memory, output checks, few-shot and connection check ([eb1efff](https://github.com/HaoDH/vbook-patche/commit/eb1efff33c040111d7c93aafa9da2dcee4816fc6))

## [1.5.2](https://github.com/HaoDH/vbook-patche/compare/v1.5.1...v1.5.2) (2026-11-30)

### 🐛 Bug Fixes

* **convert-editor:** stop silent paid fallback and day-long token lockout ([0033878](https://github.com/HaoDH/vbook-patche/commit/00338786b14dd4a836902269e1fd0b9e112516bb))

## [1.5.1](https://github.com/HaoDH/vbook-patche/compare/v1.5.0...v1.5.1) (2026-11-30)

### 🐛 Bug Fixes

* avoid duplicate chapter heading in saved translation TTS ([ada57d3](https://github.com/HaoDH/vbook-patche/commit/ada57d31b298f4277b538eebcf0ea419e900d3fd))

## [1.5.0](https://github.com/HaoDH/vbook-patche/compare/v1.4.3...v1.5.0) (2026-11-29)

### ✨ New Features

* support vBook 1.3.2 ARM64 with AI11 and one editing target ([e672afb](https://github.com/HaoDH/vbook-patche/commit/e672afbbbaf5299c85716cbd04a20f0f2444c063))

## [1.4.3](https://github.com/HaoDH/vbook-patche/compare/v1.4.2...v1.4.3) (2026-11-29)

### 🐛 Bug Fixes

* restore saved AI chapters directly and repair proven corrupted titles ([69c8e0a](https://github.com/HaoDH/vbook-patche/commit/69c8e0ad6eeab5f52748832893c082e3ee758f27))

## [1.4.2](https://github.com/HaoDH/vbook-patche/compare/v1.4.1...v1.4.2) (2026-11-29)

### 🐛 Bug Fixes

* open ready chapter previews and preserve original chapter titles ([2842813](https://github.com/HaoDH/vbook-patche/commit/2842813261b17d9ef732683defda8e5e20f9e254))

## [1.4.1](https://github.com/HaoDH/vbook-patche/compare/v1.4.0...v1.4.1) (2026-11-29)

### 🐛 Bug Fixes

* restore native downloaded chapter loading and SQL callback ([62fe4ac](https://github.com/HaoDH/vbook-patche/commit/62fe4acb3edc3f196a4327df61bb7a76ac7f41ea))

## [1.3.2](https://github.com/HaoDH/vbook-patche/compare/v1.3.1...v1.3.2) (2026-11-29)

### 🐛 Bug Fixes

* retain reader position and reject stale AI navigation ([73483ba](https://github.com/HaoDH/vbook-patche/commit/73483ba213b9e70237c0c8a677f0bbacfb5bffbd))

## [1.3.1](https://github.com/HaoDH/vbook-patche/compare/v1.3.0...v1.3.1) (2026-11-25)

### 🐛 Bug Fixes

* **editor:** use distinct target language to enable Vietnamese chapter editing [skip ci] ([d0be665](https://github.com/HaoDH/vbook-patche/commit/d0be665c1d0b247917d6a907d0a0b29f727efbda))

## [1.3.0](https://github.com/HaoDH/vbook-patche/compare/v1.2.0...v1.3.0) (2026-11-25)

### ✨ New Features

* support vBook 1.2.9 with verified Premium class mappings ([47a6eff](https://github.com/HaoDH/vbook-patche/commit/47a6eff30665a83c211a5e864e81fa9867b95758))

## [1.2.0](https://github.com/HaoDH/vbook-patche/compare/v1.1.0...v1.2.0) (2026-11-21)

### ✨ New Features

* support vBook 1.2.7 with inspected Premium class mappings ([55282e4](https://github.com/HaoDH/vbook-patche/commit/55282e4a240b62e2b6605f8430e9d4e28802eb53))

## [1.1.0](https://github.com/HaoDH/vbook-patche/compare/v1.0.0...v1.1.0) (2026-11-19)

### ✨ New Features

* support vBook 1.2.6 while retaining 1.2.5 compatibility ([fa2af14](https://github.com/HaoDH/vbook-patche/commit/fa2af1405a4bc41e0a54a1463b4c8e9936da0545))

## [1.1.0-dev.1](https://github.com/HaoDH/vbook-patche/compare/v1.0.0...v1.1.0-dev.1) (2026-11-19)

### ✨ New Features

* support vBook 1.2.6 while retaining 1.2.5 compatibility ([fa2af14](https://github.com/HaoDH/vbook-patche/commit/fa2af1405a4bc41e0a54a1463b4c8e9936da0545))

## 1.0.0 (2026-11-18)

### ✨ New Features

* add version-limited vBook patches and official release workflow ([0eb751f](https://github.com/HaoDH/vbook-patche/commit/0eb751f48dbb466e9d5596528f6048f872013589))

### 🐛 Bug Fixes

* retain README markers required by Morphe release generator ([df36c57](https://github.com/HaoDH/vbook-patche/commit/df36c57a753ea503a791c42b39228753ab2ef61f))
