# Changelog

## [1.53.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.52.3...v1.53.0) (2026-12-30)

### ✨ New Features

* **xp-hero:** add support for v29.1.0 (ARM64) ([49ee977](https://github.com/REP-Julian/Morphe-Patches/commit/49ee977fec17a989584afd9114f8ddedb24c1fca))

## [1.52.3](https://github.com/REP-Julian/Morphe-Patches/compare/v1.52.2...v1.52.3) (2026-12-15)

### 🐛 Bug Fixes

* **growcastle:** guard il2cpp_domain_get() in 120 FPS flag to fix onCreate startup SIGSEGV ([9c94c0a](https://github.com/REP-Julian/Morphe-Patches/commit/9c94c0ab360173df328124bc3ffbda62e8fb85da))

## [1.52.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.52.1...v1.52.2) (2026-12-15)

### 🐛 Bug Fixes

* **growcastle:** fix battle hero/skill freeze (guard 120 FPS init + zero-trampoline crit/autoskill patches) ([7b021c2](https://github.com/REP-Julian/Morphe-Patches/commit/7b021c272b30a066991fa58008bcc8c2dcd99b2b))

## [1.52.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.52.0...v1.52.1) (2026-12-15)

### 🐛 Bug Fixes

* **growcastle:** link libmodmenu.so with -static-libstdc++ to fix libc++_shared.so crash ([72902b6](https://github.com/REP-Julian/Morphe-Patches/commit/72902b6ea8c3c23185579a0ebc14c094b94b8f3a))

## [1.52.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.51.0...v1.52.0) (2026-12-15)

### ✨ New Features

* **growcastle:** harden 1.51.11 mods, fix Action 12 & HighFpsPatch, restore RX pages, API28+ SigSpoof ([8dfb069](https://github.com/REP-Julian/Morphe-Patches/commit/8dfb069650a4688c3813e94109f0cbe1a82107cc))

## [1.51.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.50.0...v1.51.0) (2026-12-15)

### ✨ New Features

* **xp-hero:** add experimental Skip All Ads patch for v29.0.0 ([e3e881e](https://github.com/REP-Julian/Morphe-Patches/commit/e3e881e41c10df272de1413b877c2255ac00c3af))

## [1.50.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.49.1...v1.50.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add Reset Gold 1M action with verified 1.51.11 offset ([569062e](https://github.com/REP-Julian/Morphe-Patches/commit/569062ea7862a88876a4595bacbdf314f728f4ce))

## [1.49.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.49.0...v1.49.1) (2026-12-14)

### 📦 Changes

* **xp-hero:** remove old 26.2.0, 27.0.0, 27.2.0 targets ([f429a49](https://github.com/REP-Julian/Morphe-Patches/commit/f429a49ee1cbcee20e98c8f8e6f315bd2fd84eb5))

## [1.49.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.48.0...v1.49.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add real-time in-game honest safety calculator (HUD + CALC tab) ([9df15cd](https://github.com/REP-Julian/Morphe-Patches/commit/9df15cd953d468987d06d3cbe4c0eb8813853a38))

## [1.48.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.47.0...v1.48.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add Main AFK and Hell Mode presets + Worker Gold 5X ([be7280e](https://github.com/REP-Julian/Morphe-Patches/commit/be7280e5e3075d14b13220f008f5ec241bfc5810))

## [1.47.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.46.4...v1.47.0) (2026-12-14)

### ✨ New Features

* **growcastle:** replace Hero Atk Speed with Hero DMG 2X (GetMoreDamage) ([b0b0a6c](https://github.com/REP-Julian/Morphe-Patches/commit/b0b0a6cebfefd979856721efcdb207dbdb6e1252))

## [1.46.4](https://github.com/REP-Julian/Morphe-Patches/compare/v1.46.3...v1.46.4) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** remove non-working Colony Speed 2X toggle ([3936182](https://github.com/REP-Julian/Morphe-Patches/commit/3936182932fbb9efd127a829116c37d5726be723))

## [1.46.3](https://github.com/REP-Julian/Morphe-Patches/compare/v1.46.2...v1.46.3) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** remove unused Treasure XP & Hell Archer DMG toggles ([3a365eb](https://github.com/REP-Julian/Morphe-Patches/commit/3a365ebfb0bce6291db687eb8391045e2420b8c0))

## [1.46.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.46.1...v1.46.2) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** hook active Colony, SpellUpdater, UnitObject.get_Damage, and log hits ([e760700](https://github.com/REP-Julian/Morphe-Patches/commit/e760700f6d8832c8abe219ee002417a911798a1d))

## [1.46.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.46.0...v1.46.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** cover all Gold & Crystal spend paths for 50% discounts ([498ad45](https://github.com/REP-Julian/Morphe-Patches/commit/498ad456801f3b5190e6b2d1774bd9d837dc7370))

## [1.46.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.45.0...v1.46.0) (2026-12-14)

### ✨ New Features

* **growcastle:** update Bonus Gold 5X, Crit Gold 10X, and Bonus XP 3X ([b18a202](https://github.com/REP-Julian/Morphe-Patches/commit/b18a202c4c370cc48edded00d14091f2160ad26e))

## [1.45.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.44.0...v1.45.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add 10 safe (72-100%) mods across combat, economy, town, utility ([f4481b9](https://github.com/REP-Julian/Morphe-Patches/commit/f4481b9e4c564775fbfaf15825785019615625a1))

## [1.44.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.43.0...v1.44.0) (2026-12-14)

### ✨ New Features

* **growcastle:** upgrade all mods to 70%+ safe (50% discounts, 2x worker/contract, paced wave skip 10) ([0defe40](https://github.com/REP-Julian/Morphe-Patches/commit/0defe40ae43e0dfae064bc2a111e9e7982cb64f9))

## [1.43.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.42.1...v1.43.0) (2026-12-14)

### ✨ New Features

* **growcastle:** upgrade Anti-Ban & Anti-Cheat to Full Stealth Shield (39 hooks + error.dat wipe) ([ec19684](https://github.com/REP-Julian/Morphe-Patches/commit/ec196842c8aa254e4e56977a83d1d652f82508eb))

## [1.42.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.42.0...v1.42.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** calculate Mod Risk Calculator as sum/count average of active gameplay mods ([d982c33](https://github.com/REP-Julian/Morphe-Patches/commit/d982c33e8280a7801bdf11156131293c0ce4ece6))

## [1.42.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.41.2...v1.42.0) (2026-12-14)

### ✨ New Features

* **growcastle:** replace God Mode/Inf MP/HP with Fast MP & HP Recovery and % risk breakdown ([56c3e7b](https://github.com/REP-Julian/Morphe-Patches/commit/56c3e7be78156c3b8614d56be142dad9e793ae89))

## [1.41.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.41.1...v1.41.2) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** cap multi-mod stack penalty so low-risk mods don't tank score ([0c70c7e](https://github.com/REP-Julian/Morphe-Patches/commit/0c70c7ed7d3da81e565b2a644f5a703dc3de5ed5))

## [1.41.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.41.0...v1.41.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** use ceiling + stack risk math and remove false Anti-Ban penalty ([f8c37b8](https://github.com/REP-Julian/Morphe-Patches/commit/f8c37b88cb90ec4fbf7b547de8edc94c7fcbab1f))

## [1.41.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.40.2...v1.41.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add live Mod Risk Calculator badge and breakdown dialog ([d4d7883](https://github.com/REP-Julian/Morphe-Patches/commit/d4d78834a7953260ff4234ac14c3e21f251394c0))

## [1.40.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.40.1...v1.40.2) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** remove Free Auto Battle toggle ([6ae1ce0](https://github.com/REP-Julian/Morphe-Patches/commit/6ae1ce06d77bfb18c153acfaa4031fbedaaacab7))

## [1.40.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.40.0...v1.40.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** keep HWID spoof OFF by default on startup ([d9c2626](https://github.com/REP-Julian/Morphe-Patches/commit/d9c2626283341b7870c8772fec3926cf91647d7d))

## [1.40.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.39.3...v1.40.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add Free Auto Battle (Gold Mode) toggle ([e2773b5](https://github.com/REP-Julian/Morphe-Patches/commit/e2773b5cf17771d75ce0426de0f7d420e7c8534f))

## [1.39.3](https://github.com/REP-Julian/Morphe-Patches/compare/v1.39.2...v1.39.3) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** fix Auto Wave Skip 10 offset (0x40) and add Auto Wave Skip 20 ([62cbff9](https://github.com/REP-Julian/Morphe-Patches/commit/62cbff98d004ede97f73a3af1babcb185fce8861))

## [1.39.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.39.1...v1.39.2) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** add mutex, timestamps, and readable names to modmenu log ([d4f159b](https://github.com/REP-Julian/Morphe-Patches/commit/d4f159bdec1b879a50aa8ae8aa6d9dbd59ebf2eb))

## [1.39.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.39.0...v1.39.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** deduplicate patch logs and log inline hook + Dark Crystal hits ([3c94682](https://github.com/REP-Julian/Morphe-Patches/commit/3c94682a3c4addc094f0f3322ca9e1cc79d05ccd))

## [1.39.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.38.0...v1.39.0) (2026-12-14)

### ✨ New Features

* **growcastle:** boost Orc chances (50/50/62%) and Dark Crystal 3X gain ([dd3109a](https://github.com/REP-Julian/Morphe-Patches/commit/dd3109a813f50a04b1c3f5aac855d556a7805016))

## [1.38.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.37.1...v1.38.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add Auto Wave Skip 10 toggle ([3dd003c](https://github.com/REP-Julian/Morphe-Patches/commit/3dd003cff76532e633111325360dba407820f759))

## [1.37.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.37.0...v1.37.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** restore RVAs for stackable multipliers and MacroDetector ([6f46da3](https://github.com/REP-Julian/Morphe-Patches/commit/6f46da3c5f289e6a8ab4f8b19eaa4bc0ed71730d))

## [1.37.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.36.1...v1.37.0) (2026-12-14)

### ✨ New Features

* **growcastle:** make Crit DMG, Bonus Gold, Crit Gold, Bonus XP stackable ([7348303](https://github.com/REP-Julian/Morphe-Patches/commit/7348303e309c6e1825c1177b1023f0311d416a1c))

## [1.36.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.36.0...v1.36.1) (2026-12-14)

### 🐛 Bug Fixes

* **growcastle:** use file offsets for MacroDetector hooks ([ca155bc](https://github.com/REP-Julian/Morphe-Patches/commit/ca155bc98b408a499afe04759de1fb0c75134528))

## [1.36.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.35.2...v1.36.0) (2026-12-14)

### ✨ New Features

* **growcastle:** add MacroDetector shield to Anti-Ban ([994deeb](https://github.com/REP-Julian/Morphe-Patches/commit/994deeb24a007e6c679711a158e0ca92ae855af2))

## [1.35.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.35.1...v1.35.2) (2026-12-13)

### 🐛 Bug Fixes

* **growcastle:** default Stream Proof OFF and auto-hide on screen share ([064ba7a](https://github.com/REP-Julian/Morphe-Patches/commit/064ba7a966b367b7cfd4dd9045a570879de8c9f8))

## [1.35.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.35.0...v1.35.1) (2026-12-13)

### 🐛 Bug Fixes

* **growcastle:** hide Stream Proof pill with alpha 0 instead of FLAG_SECURE ([1725d67](https://github.com/REP-Julian/Morphe-Patches/commit/1725d67e78d81753fb694e88cc4e92ddb4e93ee0))

## [1.35.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.34.1...v1.35.0) (2026-12-13)

### ✨ New Features

* **growcastle:** add Stream Proof (FLAG_SECURE) toggle in Utility ([2c607f2](https://github.com/REP-Julian/Morphe-Patches/commit/2c607f2606cd373b0c972adb350f4b69774d1913))

## [1.34.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.34.0...v1.34.1) (2026-12-13)

### 🐛 Bug Fixes

* **growcastle:** block send/sendmsg and runtime libs in Offline Mode ([4bcd584](https://github.com/REP-Julian/Morphe-Patches/commit/4bcd584a4d77b317bf0648151a3e88aa0b7a1b9c))

## [1.34.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.33.0...v1.34.0) (2026-12-13)

### ✨ New Features

* **growcastle:** add Offline Mode toggle and network gate ([632d56d](https://github.com/REP-Julian/Morphe-Patches/commit/632d56da23c53ba07518e4437a648ccc3978863a))

## [1.32.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.32.0...v1.32.1) (2026-12-13)

### 🐛 Bug Fixes

* **xp-hero:** restore XP135NativeEditor.kt from 118c808 ([7fda146](https://github.com/REP-Julian/Morphe-Patches/commit/7fda146286b91d2ce4c53bf514cc109988e5ca0f))

## [1.31.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.31.0...v1.31.1) (2026-12-13)

### 🐛 Bug Fixes

* **growcastle:** populate UnknownContract slot 8001 and lock setter in Unknown Contract 150 ([a43b8c6](https://github.com/REP-Julian/Morphe-Patches/commit/a43b8c679e21861d7425f015eecde0491c7e9e0b))

## [1.31.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.30.0...v1.31.0) (2026-12-13)

### ✨ New Features

* **growcastle:** add Unknown Contract 150 (locked under Safe Online Mode) ([12a3b3f](https://github.com/REP-Julian/Morphe-Patches/commit/12a3b3f78cc8f72f88d44d9245cd92f6105060ad))

## [1.30.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.29.0...v1.30.0) (2026-12-13)

### ✨ New Features

* **growcastle:** add Auto-Solve Quiz (Quiz Brain) and link Safe Online Mode locks ([3223987](https://github.com/REP-Julian/Morphe-Patches/commit/3223987b4293e1b5d2b7a4091917c3950fb0775e))

## [1.29.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.28.1...v1.29.0) (2026-12-11)

### ✨ New Features

* **growcastle:** fix v1.51.11 offsets, add Anti-Ban, Auto-Rotate HWID, Log, and reorder menu ([576a592](https://github.com/REP-Julian/Morphe-Patches/commit/576a59221f1094851947aee32c6b9f1818fdfc6f))

## [1.28.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.28.0...v1.28.1) (2026-12-11)

### 🐛 Bug Fixes

* **growcastle:** update all PatchSite offsets for v1.51.11 ([6c4e4cd](https://github.com/REP-Julian/Morphe-Patches/commit/6c4e4cd106019c7f786c916f3130f7591687e217))

## [1.28.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.27.0...v1.28.0) (2026-12-11)

### ✨ New Features

* **growcastle:** bump compatibleWith version to 1.51.11 ([e3fa326](https://github.com/REP-Julian/Morphe-Patches/commit/e3fa32646e6852acc83b81b6b38fc926303b4593))

## [1.27.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.26.1...v1.27.0) (2026-12-11)

### ✨ New Features

* **growcastle:** update Auto Wave Skip 30 offset for v1.51.11 ([5b18681](https://github.com/REP-Julian/Morphe-Patches/commit/5b18681b645a0143a623c1d1337d9f236236f5ca))

## [1.26.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.26.0...v1.26.1) (2026-12-11)

### 🐛 Bug Fixes

* **growcastle:** static-link libstdc++ in libmodmenu.so ([d092cde](https://github.com/REP-Julian/Morphe-Patches/commit/d092cdeb79e55045bbaca6c08eb9873163337dd0))

## [1.26.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.25.2...v1.26.0) (2026-12-11)

### ✨ New Features

* **growcastle:** add Auto Wave Skip 30 module ([ec81c2d](https://github.com/REP-Julian/Morphe-Patches/commit/ec81c2de62cf2fa4917fbffe1baad1652da4df83))

## [1.25.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.25.1...v1.25.2) (2026-12-10)

### 🐛 Bug Fixes

* **ci:** show only latest app version in README ([c143e16](https://github.com/REP-Julian/Morphe-Patches/commit/c143e1646601abf975f32608aaa151a33a74f4a9))

## [1.25.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.25.0...v1.25.1) (2026-12-10)

### 🐛 Bug Fixes

* **ci:** parse all AppTarget versions in sync_readme.py ([f14a7f5](https://github.com/REP-Julian/Morphe-Patches/commit/f14a7f5d59eea5148927985c87d21140f824d1e8))

## [1.25.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.24.1...v1.25.0) (2026-12-10)

## [1.23.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.23.0...v1.23.1) (2026-12-10)

### 🐛 Bug Fixes

* **xp-hero:** port all asset hashes, SHA-256 checks, and ARM64 IL2CPP offsets to v29.0.0 ([a5bf5f9](https://github.com/REP-Julian/Morphe-Patches/commit/a5bf5f9c4f2aba4fb0373aa522e005d031514aa7))

## [1.23.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.22.1...v1.23.0) (2026-12-10)

### ✨ New Features

* **xp-hero:** add XP Hero v29.0.0 patches under app.morphe.patches.xphero ([df2e50d](https://github.com/REP-Julian/Morphe-Patches/commit/df2e50d66009e515da3a01373d9b6524229b2a0e))

## [1.22.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.22.0...v1.22.1) (2026-12-10)

### 📦 Changes

* remove lopikss/patches (XP Hero) from repository ([4774cd9](https://github.com/REP-Julian/Morphe-Patches/commit/4774cd9b47605292eefe405c210001819b6cd45b))

## [1.21.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.21.1...v1.21.2) (2026-12-10)

## [1.18.8](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.7...v1.18.8) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** remove non-working Auto Play toggle from OverlayMenu ([c93bcd8](https://github.com/REP-Julian/Morphe-Patches/commit/c93bcd8effc3498bd9214d7f05a00b11605b78ce))

## [1.18.7](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.6...v1.18.7) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** patch AutoBattle.get_Price, LeftSubcribeSeconds, and OnSpendSubcribeTime for Auto Play ([1696a3e](https://github.com/REP-Julian/Morphe-Patches/commit/1696a3ef75c2ff885ba9a759013e9ad8827a957f))

## [1.18.6](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.5...v1.18.6) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** harden risky toggles to safe 4/5+ values and auto-enable anti-cheat bypass ([7fbc8a5](https://github.com/REP-Julian/Morphe-Patches/commit/7fbc8a562269c1405f383b5c25b424087b6d601d))

## [1.18.5](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.4...v1.18.5) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** remove Wave Skip +5/+10/+30 toggles to avoid server wave-jump flags ([e2ff3bf](https://github.com/REP-Julian/Morphe-Patches/commit/e2ff3bf7eaf533af9cce1ec890c7b6557c7a4e50))

## [1.18.4](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.3...v1.18.4) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** use addInstructions at end of onCreate in HighFpsPatch and NoAdsPatch to avoid clobbering v0 ([490d302](https://github.com/REP-Julian/Morphe-Patches/commit/490d3024e87415b1d6372054eaebe85f8deabc45))

## [1.18.3](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.2...v1.18.3) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** use actual move-result register and hook Android 11+ InstallSourceInfo getters in SpoofInstallSourcePatch ([91f0cb5](https://github.com/REP-Julian/Morphe-Patches/commit/91f0cb585f916f403763435b11d379650242ec7d))

## [1.18.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.1...v1.18.2) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** statically link libstdc++ in libmodmenu.so to fix missing libc++_shared.so crash ([e098d66](https://github.com/REP-Julian/Morphe-Patches/commit/e098d663d82264df29958f28689b9c7478c5fda1))

## [1.18.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.18.0...v1.18.1) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** inject growcastle/classes.dex, libmodmenu.so, and extractNativeLibs=true to prevent startup crash ([d7b0825](https://github.com/REP-Julian/Morphe-Patches/commit/d7b0825d549e2af9c6371042504edc8c435b3d33))

## [1.18.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.6...v1.18.0) (2026-12-09)

### ✨ New Features

* **grow-castle:** replace Auto Skill with Auto Play (free auto battle + fast auto-skill) and add Wave Skip +5/+10/+30 ([c44d158](https://github.com/REP-Julian/Morphe-Patches/commit/c44d158c567efab8d810789397b016a3ff0c4009))

## [1.17.6](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.5...v1.17.6) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** resize WindowManager overlay layout when expanding MORPHE HUD ([a1f5224](https://github.com/REP-Julian/Morphe-Patches/commit/a1f5224efbb9cb58da3554209e00a7a67bcf1f37))

## [1.17.5](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.4...v1.17.5) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** balance symmetrical HUD columns, 2-line GAME title, and compact MORPHE pill ([2f5c0f7](https://github.com/REP-Julian/Morphe-Patches/commit/2f5c0f758087f3ff4d82e283ca3b1c539f07c662))

## [1.17.4](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.3...v1.17.4) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** render real game app icon in HUD ring and widen RAM column spacing ([e88f1ee](https://github.com/REP-Julian/Morphe-Patches/commit/e88f1ee39b30124f18964d6f105e2b2134c22f07))

## [1.17.3](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.2...v1.17.3) (2026-12-09)

### 🐛 Bug Fixes

* **grow-castle:** redesign MORPHE overlay HUD with live CPU/FPS/RAM/TEMP telemetry and landscape scroll ([cc98916](https://github.com/REP-Julian/Morphe-Patches/commit/cc989169b3cc0f389942123ad3126f0916c494d0))

## [1.17.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.1...v1.17.2) (2026-12-09)

### 📦 Changes

* **grow-castle:** mark Overlay menu experimental and default off ([c554941](https://github.com/REP-Julian/Morphe-Patches/commit/c554941c9f21e8f0f2a4a74e7a35bf4421f7f8a1))

## [1.17.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.17.0...v1.17.1) (2026-12-09)

### 📦 Changes

* **grow-castle:** update Overlay menu count to 23 (remove duplicated toggles) ([091f54d](https://github.com/REP-Julian/Morphe-Patches/commit/091f54d4c35644696168112d8cfb3b7dc74b507d))

## [1.17.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.16.0...v1.17.0) (2026-12-09)

## [1.15.2](https://github.com/REP-Julian/Morphe-Patches/compare/v1.15.1...v1.15.2) (2026-12-08)

### 🐛 Bug Fixes

* **punch-hero:** add Fix Skill Unlock Popup patch for stuck post-match popup ([4e9bfe5](https://github.com/REP-Julian/Morphe-Patches/commit/4e9bfe59c6a25f9c5e2edc9734728a106b3b8556))

## [1.15.1](https://github.com/REP-Julian/Morphe-Patches/compare/v1.15.0...v1.15.1) (2026-12-03)

### 🐛 Bug Fixes

* **mini-militia:** real-time mod menu toggle restore, unlimited bullet range, and enhanced Facebook/MicroG patch ([15c057e](https://github.com/REP-Julian/Morphe-Patches/commit/15c057e19603db7940398147bff36996ec49f567))

## [1.15.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.14.0...v1.15.0) (2026-12-02)

### ✨ New Features

* **mini-militia:** add Multi-Shot 3x, 0.05s Rapid Fire, Instant Auto-Heal, Super Thrust dash, and REP-Julian Credits tab ([f9f2f95](https://github.com/REP-Julian/Morphe-Patches/commit/f9f2f95f86cc04dd1e55a46fa438fd1d4eb7af48))

## [1.14.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.13.0...v1.14.0) (2026-12-02)

### ✨ New Features

* **mini-militia:** add velocity prediction to Auto Aim and post-update same-frame Melee Aura ([e0f8f77](https://github.com/REP-Julian/Morphe-Patches/commit/e0f8f7737db67780f08b3d875bfbd4b57a2a151f))

## [1.13.0](https://github.com/REP-Julian/Morphe-Patches/compare/v1.12.0...v1.13.0) (2026-12-02)

### ✨ New Features

* **mini-militia:** add Gas/Prox/EMP bullet types and aim-snapped Melee Auto-Kill Aura ([8a0d820](https://github.com/REP-Julian/Morphe-Patches/commit/8a0d820552fca42da3eba53f3af8833c66406af2))

## v1.5.2

### Patches for Mini Militia (`com.appsomniacs.da2`, v5.6.0 APKS)

- Fixed `INSTALL_FAILED_INVALID_APK: Failed to extract native libraries, res=-2` when installing patched `.apks` by setting `android:extractNativeLibs="true"` in `AndroidManifest.xml` for native-modifying patches.

## v1.5.1

### Patches for Mini Militia (`com.appsomniacs.da2`, v5.6.0 APKS)

- Marked **Mini Militia | Overlay Mod Menu (Experimental)** and **Mini Militia | Fix Facebook Login & MicroG Support (Experimental)** as experimental and disabled by default (`default = false`).

## v1.5.0

### Patches for Mini Militia (`com.appsomniacs.da2`, v5.6.0 APKS)

- **Mini Militia | Level 1 Unlocks** *(New)*
  - Unlocks Avatar, Armory, Store, Custom Games, Rewards, and Friends at level 1.
- **Mini Militia | Overlay Mod Menu** *(New)*
  - Injects the interactive Mini Militia overlay mod menu (combat, movement, speed presets, and drone zoom).
- **Mini Militia | Remove Ads** *(New)*
  - Blocks forced interstitial ads while keeping rewarded video callbacks safe.
- **Mini Militia | Fix Facebook Login & MicroG Support** *(New)*
  - Forces CustomTab/WebView OAuth for Facebook login and bypasses Google Play Services signature checks for MicroG/GmsCore.

## v1.4.1

### Patches for They Are Coming (`dev.onhit.theyarecoming`, v1.30.1 APKS)

- **They Are Coming | No Ads & Instant Rewards** *(New)*
  - Enables `PlayerModel.adFree`, disables AdMob/Unity interstitial ads (`AdMob.CanShowInterstitialAd` / `ShowInterstitialAd`), and auto-grants rewarded ad bonuses (`AdMob.ShowRewardedAd` / `AdHandler.Show`) without watching ads.

## v1.4.0

### Patches for They Are Coming (`dev.onhit.theyarecoming`, v1.30.1 APKS)

- **They Are Coming | Free Campaign Shop** *(New)*
  - Bypasses `CampaignModel.balance` checks and skips subtracting balance when buying non-gold items in `CampaignShop.Choose`.
- **They Are Coming | Free Gold Shop (Experimental)** *(New)*
  - Bypasses `PlayerModel.gold` checks and skips subtracting gold when buying gold items in `CampaignShop.Choose`.
- **They Are Coming | Force Unlock Campaign Shop (Experimental)** *(New)*
  - Unlocks day-locked (`buyableAfterDay` / `unbuyableAfterDay`), prerequisite-locked (`requireItem`), and gold-locked items in `CampaignShop.Start`.
- **They Are Coming | Day Adder (Experimental)** *(New)*
  - Adds a configurable number of days (`1–9999`, `Days to Add` option) when finishing the shop in `CampaignShop.Finish` (updates leaderboard; experimental/bannable).

## v1.3.3

### Patches for Undead Slayer (`com.nhncorp.skundeadgr`, v2.0.0 ARM64 port)

- **Undead Slayer | Unlock All Menus & Search** *(New)*
  - Unlocks `SKILL`, `RECORD`, `TRAINING`, `FORGE`, `PET`, and `SEARCH` in Story Mode from Stage 1 (`UI_map.SetMenuOpen` + `UI_map.OnGUI`).

## v1.3.2

### Patches & Base APK Updates for Undead Slayer (`com.nhncorp.skundeadgr`, v2.0.0 ARM64 port)

- **Undead Slayer | Always 6-Star Hero Search** *(New)*
  - Forces `UI_map.GetGeneral` to always summon a 6-star hero (`g_grade = 5`, Lv `120` cap) on both Gold and Jade searches.
- **Updated Offsets & Base APK (`UndeadSlayer-arm64.apk`)**
  - Fixed `imagenum` dynamic font rendering in `UIAspectHelper` (medal counts no longer overlap text in Captain Selection).
  - Fixed bottom-right widescreen bar clipping during `Transmit` in `UI_general`.
  - Updated app icon and re-verified all 4 Undead Slayer patch offsets.

## v1.3.0

### Patches for Undead Slayer (`com.nhncorp.skundeadgr`, v2.0.0 ARM64 port)

- **Undead Slayer | Free Shop ($0 Jade Packs)**
  - Sets all real-money Jade bundle prices (`cost_jade[0..5]`) in `UI_cashshop` to `0` and routes purchases to `UI_cashshop.Test_CashBuy()` without faking currency balances.
- **Undead Slayer | Max +4 Forge Upgrade & Free Gems**
  - Sets `UI_forge.Impact()` target gauge to `208.0f` on first hammer hit (`+4` max upgrade) and removes gem check/consumption in `UI_forge.OnGUI()`.
- **Undead Slayer | 10x EXP Boost**
  - Multiplies combat EXP gained via `Cha_Control.GainExp` by `10x`.

## v1.2.1

### Patches for XP Hero (`io.supercent.weaponrpg`, v26.2.0 – v27.2.0)

- **XP Hero | Choose S-Ticket Trait** — Pick a specific S-Ticket trait when rolling traits (`Options`).
- **XP Hero | Free Hero Evolve** — Makes hero evolution free.
- **XP Hero | Free Hero Level Up** — Makes hero level-ups free.
- **XP Hero | Free Hero Upgrade (0 Shards)** — Makes hero upgrades cost 0 shards.
- **XP Hero | Free Party Skill Enhancements** — Makes party skill enhancements free.
- **XP Hero | Free Rune Upgrades** — Makes rune upgrades free.
- **XP Hero | Free S-Ticket Rolls** — Makes S-Ticket rolls free.
- **XP Hero | Free Shops** — Makes in-game shop purchases free.
- **XP Hero | Free Tickets & Return** — Free daily ticket refills (PvP / Boss Raid / Tomb / Tower) and instant Return.
- **XP Hero | Free Trait Presets** — Unlocks and applies trait presets for free.
- **XP Hero | Free Trait Rerolls** — Makes trait rerolls free.
- **XP Hero | Hero Upgrade (1 Shard - Fallback)** — Fallback mode setting hero upgrades to 1 shard.
- **XP Hero | Highest-Rarity Tomb Runes** — Forces highest-rarity rune drops in Heroes' Tomb.
- **XP Hero | Massive EXP Multiplier** — Multiplies EXP gained (`Options`).
- **XP Hero | Unlock All Heroes (FREE)** — Unlocks all heroes for free.

## v1.2.0

### Patches for Punch Hero (`com.gamevil.punchhero.glo`, v1.3.8)

- **Punch Hero | Unlock All Costumes & Sets** — Unlocks all shop costumes and costume sets.
- **Punch Hero | Zero Cost Shop & Upgrades** — Makes shop items, training, and skill upgrades free (`0` cost).
- **Punch Hero | Unlock All Arcade Boxers** — Unlocks all Arcade opponents for selection.

## v1.0.2

### Patches for Last Extract (`com.xiaomo.lastextract`, v0.0.45)

- **Last Extract | Zero Cost Shop, Upgrades, Blueprints & Skins**
  - Free Chip Chests (`Buy 1` / `Buy 10`), Gold, Material Shop, and Stamina (`GetBuyNeedGem` -> `0`).
  - Free Chip Slot Unlock (`200` / `1000` gems) and Chip Recast.
  - Free Helmet, Belt, Bracer, Armor, Leggings, and Boots upgrades (`UIEquipPartLevelUp`, `EquipManager.PartLvUp`).
  - Free Weapon Blueprint upgrades (`UIWeaponInfo.OnClickLevelUp`, `CheckLevelUpByTier`, `CheckLevelUpByCost`).
  - Free Character & Weapon Skins (`UISkinSelect`, `UIWeaponSkinInfo`, `AccountManager`, `GetSkinStarCost` -> `0`).
  - Zero meta-game currency deduction (`MoneyManager.CostMoney` -> `RET`) while keeping in-match `BattleMoney` untouched.
- **Last Extract | Fix Return-to-Base & Sweep Crash**
  - Prevents null-pointer `SIGSEGV` in `ActivityManager.OnBattleGiveUp` when returning to base or sweeping chapters.
- **Last Extract | Unlock 120 FPS**
  - Forces `UnityEngine.Application.set_targetFrameRate` to `120` FPS.
- **Last Extract | No-Ads Premium & 10x EXP Rate**
  - Enables `IsNoAdsPremium` (`true`) and sets `AccountManager.get_PlayerExpRate` to `10.0f`.
