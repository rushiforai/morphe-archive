## 1.0.1 (2026-12-15)

### 🐛 Bug Fixes

* Fix Compose dark theme fingerprint order in `SignalThemeKt.<clinit>()` so all Jetpack Compose screens are patched consistently alongside XML views ([e2e31d9](https://github.com/atharvsshete/signal-patches/commit/e2e31d9cbeea242375cccd022fb4b709fa806146))
* Derive intermediate dark surface tokens from selected options and override Material 3 `m3_sys_color_dark_*` and remaining Signal night XML surfaces

## 1.0.0 (2026-12-15)

### ✨ New Features

* Add Pure Black dark mode patch for Signal Android ([35e67f3](https://github.com/atharvsshete/signal-patches/commit/35e67f3ff29339a1dac57d783ef903da9d93bc5e))
