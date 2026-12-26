## [1.6.0](https://github.com/trustosas/morphe-patches/compare/v1.5.0...v1.6.0) (2026-12-25)

### ✨ New Features

* add "Open in Just Player" share target for videos ([f3a4ba0](https://github.com/trustosas/morphe-patches/commit/f3a4ba0a11db4be22b0a871f2746da31d255b748))

### 🐛 Bug Fixes

* move the bridge logging into optional debug log patches ([e8cdff7](https://github.com/trustosas/morphe-patches/commit/e8cdff71c92499b4803390044c9ba58c31a8a4ab))
* shorten share target label so the share sheet does not truncate it ([cdc275d](https://github.com/trustosas/morphe-patches/commit/cdc275db9c8c97e195f6c8c33334c5d2479f7839))
* turn the background update failed notification channel off by default ([0300b93](https://github.com/trustosas/morphe-patches/commit/0300b9310e5ba6138f60c5eccedc17016f5b80da))

## [1.6.0-dev.4](https://github.com/trustosas/morphe-patches/compare/v1.6.0-dev.3...v1.6.0-dev.4) (2026-12-23)

### 🐛 Bug Fixes

* move the bridge logging into optional debug log patches ([e8cdff7](https://github.com/trustosas/morphe-patches/commit/e8cdff71c92499b4803390044c9ba58c31a8a4ab))

## [1.6.0-dev.3](https://github.com/trustosas/morphe-patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-12-23)

### 🐛 Bug Fixes

* turn the background update failed notification channel off by default ([0300b93](https://github.com/trustosas/morphe-patches/commit/0300b9310e5ba6138f60c5eccedc17016f5b80da))

## [1.6.0-dev.2](https://github.com/trustosas/morphe-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-12-23)

### 🐛 Bug Fixes

* shorten share target label so the share sheet does not truncate it ([cdc275d](https://github.com/trustosas/morphe-patches/commit/cdc275db9c8c97e195f6c8c33334c5d2479f7839))

## [1.6.0-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.5.0...v1.6.0-dev.1) (2026-12-23)

### ✨ New Features

* add "Open in Just Player" share target for videos ([f3a4ba0](https://github.com/trustosas/morphe-patches/commit/f3a4ba0a11db4be22b0a871f2746da31d255b748))

## [1.5.0](https://github.com/trustosas/morphe-patches/compare/v1.4.0...v1.5.0) (2026-12-22)

### ✨ New Features

* use title tag instead of filename in Just Player ([b26b056](https://github.com/trustosas/morphe-patches/commit/b26b056248def3b7e3653c26409ef7b6d3114596))

### 🐛 Bug Fixes

* temporary diagnostics to find why the update worker is cancelled ([f00f0be](https://github.com/trustosas/morphe-patches/commit/f00f0be76aae0dc9aadce574dbb59620b75fa935))

## [1.5.0-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.4.1-dev.1...v1.5.0-dev.1) (2026-12-22)

### ✨ New Features

* use title tag instead of filename in Just Player ([b26b056](https://github.com/trustosas/morphe-patches/commit/b26b056248def3b7e3653c26409ef7b6d3114596))

## [1.4.1-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.4.0...v1.4.1-dev.1) (2026-12-21)

### 🐛 Bug Fixes

* temporary diagnostics to find why the update worker is cancelled ([f00f0be](https://github.com/trustosas/morphe-patches/commit/f00f0be76aae0dc9aadce574dbb59620b75fa935))

## [1.4.0](https://github.com/trustosas/morphe-patches/compare/v1.3.1...v1.4.0) (2026-12-20)

### ✨ New Features

* Niagara refreshes stale weather by itself ([76d704b](https://github.com/trustosas/morphe-patches/commit/76d704b56c5ca3bafa53155360c55b26558ce414))
* refresh WeatherMaster from Niagara when its data is older than 15 minutes ([085102a](https://github.com/trustosas/morphe-patches/commit/085102a8a4e2beb4d1c08bb79a777c71e33430d4))

### 🐛 Bug Fixes

* clear WeatherMaster's updating notification once the payload is published ([b83ae91](https://github.com/trustosas/morphe-patches/commit/b83ae9199f7f43e94b68e7c02443a2c6c8fa4057))

## [1.4.0-dev.3](https://github.com/trustosas/morphe-patches/compare/v1.4.0-dev.2...v1.4.0-dev.3) (2026-12-20)

### 🐛 Bug Fixes

* clear WeatherMaster's updating notification once the payload is published ([b83ae91](https://github.com/trustosas/morphe-patches/commit/b83ae9199f7f43e94b68e7c02443a2c6c8fa4057))

## [1.4.0-dev.2](https://github.com/trustosas/morphe-patches/compare/v1.4.0-dev.1...v1.4.0-dev.2) (2026-12-18)

### ✨ New Features

* Niagara refreshes stale weather by itself ([76d704b](https://github.com/trustosas/morphe-patches/commit/76d704b56c5ca3bafa53155360c55b26558ce414))

## [1.4.0-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.3.1...v1.4.0-dev.1) (2026-12-18)

### ✨ New Features

* refresh WeatherMaster from Niagara when its data is older than 15 minutes ([085102a](https://github.com/trustosas/morphe-patches/commit/085102a8a4e2beb4d1c08bb79a777c71e33430d4))

## [1.3.1](https://github.com/trustosas/morphe-patches/compare/v1.3.0...v1.3.1) (2026-12-18)

### 🐛 Bug Fixes

* hand pushed weather to Niagara's store so it redraws immediately ([88985d4](https://github.com/trustosas/morphe-patches/commit/88985d45a43c75b81c82fd0e4ecd63af4c48a790))
* keep Niagara's weather repository strongly referenced for pushed updates ([151130b](https://github.com/trustosas/morphe-patches/commit/151130b988f3b6eee6be0dc294e1c23876cd51bc))
* register Niagara's weather repository where this is still valid ([609faf1](https://github.com/trustosas/morphe-patches/commit/609faf16a5b1f2b3508516498d2f5b3a558d1572))
* temporary diagnostics for the Niagara now-weather update ([087f302](https://github.com/trustosas/morphe-patches/commit/087f302f1d4474cf987665c2b2083311b07eda2e))
* write the bridge diagnostics to a file the shell can read ([3a1cd3f](https://github.com/trustosas/morphe-patches/commit/3a1cd3f2284aad42e6fb78edd8954576ac1ee0c8))

## [1.3.1-dev.5](https://github.com/trustosas/morphe-patches/compare/v1.3.1-dev.4...v1.3.1-dev.5) (2026-12-18)

### 🐛 Bug Fixes

* register Niagara's weather repository where this is still valid ([609faf1](https://github.com/trustosas/morphe-patches/commit/609faf16a5b1f2b3508516498d2f5b3a558d1572))

## [1.3.1-dev.4](https://github.com/trustosas/morphe-patches/compare/v1.3.1-dev.3...v1.3.1-dev.4) (2026-12-18)

### 🐛 Bug Fixes

* keep Niagara's weather repository strongly referenced for pushed updates ([151130b](https://github.com/trustosas/morphe-patches/commit/151130b988f3b6eee6be0dc294e1c23876cd51bc))

## [1.3.1-dev.3](https://github.com/trustosas/morphe-patches/compare/v1.3.1-dev.2...v1.3.1-dev.3) (2026-12-18)

### 🐛 Bug Fixes

* write the bridge diagnostics to a file the shell can read ([3a1cd3f](https://github.com/trustosas/morphe-patches/commit/3a1cd3f2284aad42e6fb78edd8954576ac1ee0c8))

## [1.3.1-dev.2](https://github.com/trustosas/morphe-patches/compare/v1.3.1-dev.1...v1.3.1-dev.2) (2026-12-18)

### 🐛 Bug Fixes

* temporary diagnostics for the Niagara now-weather update ([087f302](https://github.com/trustosas/morphe-patches/commit/087f302f1d4474cf987665c2b2083311b07eda2e))

## [1.3.1-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.3.0...v1.3.1-dev.1) (2026-12-18)

### 🐛 Bug Fixes

* hand pushed weather to Niagara's store so it redraws immediately ([88985d4](https://github.com/trustosas/morphe-patches/commit/88985d45a43c75b81c82fd0e4ecd63af4c48a790))

## [1.3.0](https://github.com/trustosas/morphe-patches/compare/v1.2.0...v1.3.0) (2026-12-17)

### ✨ New Features

* hold WeatherMaster's current temperature until its hour ends in Niagara ([bb03c01](https://github.com/trustosas/morphe-patches/commit/bb03c014ffb34c063aa3141d3ababb0f41a423e9))

### 🐛 Bug Fixes

* hold the current temperature without adding a visible hourly point ([f7b306c](https://github.com/trustosas/morphe-patches/commit/f7b306c44327ed694ac1a68ea36c695c7846f5b4))
* log weather bridge activity and drop the redundant current-point insertion ([fe13272](https://github.com/trustosas/morphe-patches/commit/fe1327232e184b683301ea4a067130eb5b51391a))
* make Niagara show WeatherMaster's current temperature ([827964c](https://github.com/trustosas/morphe-patches/commit/827964c96ef721b34b6ff56c156fd78e0e2ee22b))
* pull from WeatherMaster without blocking when Niagara fetches on the main thread ([f77fd34](https://github.com/trustosas/morphe-patches/commit/f77fd3487a2113c1e4164f8f5b9a3c5b66243292))
* pull the new weather before refreshing when WeatherMaster broadcasts ([b815b99](https://github.com/trustosas/morphe-patches/commit/b815b9932acffe4b94bd512e35ba434c25fdbf5b))

## [1.3.0-dev.4](https://github.com/trustosas/morphe-patches/compare/v1.3.0-dev.3...v1.3.0-dev.4) (2026-12-17)

### 🐛 Bug Fixes

* pull the new weather before refreshing when WeatherMaster broadcasts ([b815b99](https://github.com/trustosas/morphe-patches/commit/b815b9932acffe4b94bd512e35ba434c25fdbf5b))

## [1.3.0-dev.3](https://github.com/trustosas/morphe-patches/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-12-17)

### 🐛 Bug Fixes

* pull from WeatherMaster without blocking when Niagara fetches on the main thread ([f77fd34](https://github.com/trustosas/morphe-patches/commit/f77fd3487a2113c1e4164f8f5b9a3c5b66243292))

## [1.3.0-dev.2](https://github.com/trustosas/morphe-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-12-17)

### 🐛 Bug Fixes

* hold the current temperature without adding a visible hourly point ([f7b306c](https://github.com/trustosas/morphe-patches/commit/f7b306c44327ed694ac1a68ea36c695c7846f5b4))

## [1.3.0-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.2.1-dev.2...v1.3.0-dev.1) (2026-12-16)

### ✨ New Features

* hold WeatherMaster's current temperature until its hour ends in Niagara ([bb03c01](https://github.com/trustosas/morphe-patches/commit/bb03c014ffb34c063aa3141d3ababb0f41a423e9))

## [1.2.1-dev.2](https://github.com/trustosas/morphe-patches/compare/v1.2.1-dev.1...v1.2.1-dev.2) (2026-12-16)

### 🐛 Bug Fixes

* log weather bridge activity and drop the redundant current-point insertion ([fe13272](https://github.com/trustosas/morphe-patches/commit/fe1327232e184b683301ea4a067130eb5b51391a))

## [1.2.1-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.2.0...v1.2.1-dev.1) (2026-12-16)

### 🐛 Bug Fixes

* make Niagara show WeatherMaster's current temperature ([827964c](https://github.com/trustosas/morphe-patches/commit/827964c96ef721b34b6ff56c156fd78e0e2ee22b))

## [1.2.0](https://github.com/trustosas/morphe-patches/compare/v1.1.0...v1.2.0) (2026-12-12)

### ✨ New Features

* **niagara:** credit WeatherMaster in the weather settings ([191b703](https://github.com/trustosas/morphe-patches/commit/191b7031a7dc8d82851bffa5b6adbb25fb107cd2))

## [1.2.0-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-12-12)

### ✨ New Features

* **niagara:** credit WeatherMaster in the weather settings ([191b703](https://github.com/trustosas/morphe-patches/commit/191b7031a7dc8d82851bffa5b6adbb25fb107cd2))

## [1.1.0](https://github.com/trustosas/morphe-patches/compare/v1.0.1...v1.1.0) (2026-12-12)

### ✨ New Features

* **niagara:** open WeatherMaster on weather strip long press ([085f787](https://github.com/trustosas/morphe-patches/commit/085f78704fed19ae807878a456fce02d5780f38d))

## [1.1.0-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.0.1...v1.1.0-dev.1) (2026-12-12)

### ✨ New Features

* **niagara:** open WeatherMaster on weather strip long press ([085f787](https://github.com/trustosas/morphe-patches/commit/085f78704fed19ae807878a456fce02d5780f38d))

## [1.0.1](https://github.com/trustosas/morphe-patches/compare/v1.0.0...v1.0.1) (2026-12-12)

### 🐛 Bug Fixes

* use the condition names provided by WeatherMaster in the Niagara payload ([71b7516](https://github.com/trustosas/morphe-patches/commit/71b7516040903711c001d4bee63b2dcd7135a6f4))

## [1.0.1-dev.1](https://github.com/trustosas/morphe-patches/compare/v1.0.0...v1.0.1-dev.1) (2026-12-12)

### 🐛 Bug Fixes

* use the condition names provided by WeatherMaster in the Niagara payload ([71b7516](https://github.com/trustosas/morphe-patches/commit/71b7516040903711c001d4bee63b2dcd7135a6f4))

## 1.0.0 (2026-12-12)

### ✨ New Features

* add WeatherMaster <-> Niagara Launcher weather bridge patches ([e131f4d](https://github.com/trustosas/morphe-patches/commit/e131f4d4a05becf8d86041e0cf33f616e5b76039))

### 🐛 Bug Fixes

* restore PATCHES_END marker in README so the release can generate the patch list ([1c630a9](https://github.com/trustosas/morphe-patches/commit/1c630a92f62b5e16ec543e516b1a59c0cebf0068))

## 1.0.0-dev.1 (2026-12-12)

### ✨ New Features

* add WeatherMaster <-> Niagara Launcher weather bridge patches ([e131f4d](https://github.com/trustosas/morphe-patches/commit/e131f4d4a05becf8d86041e0cf33f616e5b76039))

### 🐛 Bug Fixes

* restore PATCHES_END marker in README so the release can generate the patch list ([1c630a9](https://github.com/trustosas/morphe-patches/commit/1c630a92f62b5e16ec543e516b1a59c0cebf0068))
