## [3.0.2](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v3.0.1...v3.0.2) (2027-01-01)

### 🐛 Bug Fixes

* **player,home:** fix video player controls and Continue Watching remove/watched on 3.132.2 ([cb0b9be](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/cb0b9be3cf5963da16349abb6da6b0afe9d3807b))

## [3.0.1](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v3.0.0...v3.0.1) (2026-12-30)

### 🐛 Bug Fixes

* **navbar:** fix double bottom inset on 3-button nav and oversized gap on gesture nav ([bbc2d32](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/bbc2d32e92de2406b47cc93026e10e81b51981a3))

## [3.0.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v2.0.0...v3.0.0) (2026-12-30)

### ⚠ BREAKING CHANGES

* Major v3.0.0 release porting to Crunchyroll 3.132.2 with the 12-style customizable Bottom Navigation Bar engine, true zero-blur optical Liquid Glass lensing (AGSL), tilt-reactive specular lights, adaptive luminance/busyness shadow and light-dark flip, under-finger internal illumination, 420ms optical formation reveal, Clear <-> Tinted slider, dual-edge liquid-mercury spring horizontal stadium capsule animation with cycle-free PixelCopy pre-capture, HWUI RenderThread crash fix, and separate Show Page & Search Border Glow customizer patches (41 total patches).

### ✨ New Features

* port to Crunchyroll 3.132.2 and add 12-style customizable glass navbar ([cee5539](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/cee5539938eb0bb04242d55d3e5e64574088b5a0))
* v3.0.0 optical Liquid Glass redesign, horizontal stadium spring lens, and border glow customizers ([b5cf956](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/b5cf9563908a79950c3952fde6261877d50a1d9e))

### 🐛 Bug Fixes

* **downloads-tab:** bump lt0/s.$values() .registers 7 -> 8 to fix VerifyError ([41c3e89](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/41c3e8921a0ba9048b1d1a4c888d4c30f1add7ac))
* **navbar:** fix Compose node imbalance and v12 clobber in lt0/d0.smali ([e08b017](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/e08b0177efc1f93b9c415c88efc88266ca64c301))
* **navbar:** restore v4 (onTabSelected) after box_open in lt0/d0.b() ([e8508a7](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/e8508a7b100190952a1b7c667c708348cab4414b))

## [2.0.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.8.0...v2.0.0) (2026-12-29)

### ⚠ BREAKING CHANGES

* Major v2.0.0 milestone introducing the elastic swipe-to-change Liquid Glass navbar animation (FloatingLensOverlayView + NavBarSwipeWindowCallback), crisper outer glass rim, and the live Poster Border Glow customization menu (70% default intensity, sample poster preview, intensity slider, hex color picker, and preset chips) in both Compose Account and Fragment Settings.

### ✨ New Features

* v2.0 elastic swipe navbar and poster border glow customization menu ([be9084d](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/be9084da50307a91f81e0931d83c0a4ae4e2e501))

## [1.8.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.7.0...v1.8.0) (2026-12-28)

### ✨ New Features

* split bundle into 38 individual single-feature patches ([182bcb8](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/182bcb881ddfc4b5eca88765a6849d7098c14371))

### 🐛 Bug Fixes

* fix forward/backward skip position resolution and refine compact skip animation ([9f3bbfa](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/9f3bbfa1e6a1c4caaaa136c17313fd7b72fac52e))
* fix skip jumping to end of video by removing obfuscated position/duration guesses ([e99f7ec](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/e99f7ec5b00528e74c5213968771eef750a16442))

## [1.7.2](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.7.1...v1.7.2) (2026-12-28)

### 🐛 Bug Fixes

* fix skip jumping to end of video by removing obfuscated position/duration guesses ([e99f7ec](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/e99f7ec5b00528e74c5213968771eef750a16442))

## [1.7.1](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.7.0...v1.7.1) (2026-12-28)

### 🐛 Bug Fixes

* fix forward/backward skip position resolution and refine compact skip animation ([9f3bbfa](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/9f3bbfa1e6a1c4caaaa136c17313fd7b72fac52e))

## [1.7.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.6.2...v1.7.0) (2026-12-28)

### ✨ New Features

* floating glowing double-tap skip overlay with unlimited multi-tap and playback fixes ([ebeb64d](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/ebeb64d499bce1456ae0d5c6585db4ee418ef9df))
* remove invalid SeekBar.setClipToPadding call ([98fa463](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/98fa463d126493cdcf6056c47c23bad3cf24d6d7))

## [1.6.2](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.6.1...v1.6.2) (2026-12-27)

### 🐛 Bug Fixes

* fix Next Episode Dub/Sub label visibility by relaxing clearance guards ([10ca914](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/10ca914d62afaa3e7ae23fd1115d763c97a9c2f4))

## [1.6.1](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.6.0...v1.6.1) (2026-12-27)

### 🐛 Bug Fixes

* position Next Episode Dub/Sub label directly below episode title via ViewOverlay ([58658f2](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/58658f285b6de3a245efe93109f2361cc15da8f8))

## [1.6.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.5.0...v1.6.0) (2026-12-27)

### ✨ New Features

* add Dub/Sub availability label in Next Episode card ([b7d1e82](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/b7d1e828a28238f8d4cff3c11afe57224b531e6f))

## [1.5.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.4.4...v1.5.0) (2026-12-27)

### ✨ New Features

* add episode Dub/Sub availability indicators on thumbnail overlay ([33ee330](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/33ee330c068ead66777dfe199e2b25db5840d17e))

## [1.4.4](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.4.3...v1.4.4) (2026-12-25)

### 🐛 Bug Fixes

* fix Compose 3-button nav overlap, refine player icon size, revert gesture sensitivity ([a729339](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/a7293394a6621d4f5b4b8f72c4df272c42f65263))

## [1.4.3](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.4.2...v1.4.3) (2026-12-25)

### 🐛 Bug Fixes

* rebuild lg_helpers_dec20.mpe in CI, bulletproof 3-button nav inset, reduce volume gesture sensitivity ([7865dd2](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/7865dd2323cec4b10d06264b87a126fcb9fd59a0))

## [1.4.2](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.4.1...v1.4.2) (2026-12-25)

### 🐛 Bug Fixes

* 3-button nav inset overlap, larger player bottom icons, update README ([243234f](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/243234fe4a5677e7aaf47dd46badcdf67474f576))

## [1.4.1](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.4.0...v1.4.1) (2026-12-21)

### 🐛 Bug Fixes

* preserve original Crunchyroll font on timeline time labels ([0ea752a](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/0ea752acffdb0dc347092557b24432b021f23a6f))

## [1.4.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.3.1...v1.4.0) (2026-12-21)

### ✨ New Features

* tap timeline time to toggle remaining time left (e.g. 17:15 / -6:25) ([197eb5e](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/197eb5e4f6f42786db3f81e572392a2b855350de))

## [1.3.1](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.3.0...v1.3.1) (2026-12-20)

### 🐛 Bug Fixes

* curve Download All pill, fix popup download icon, orange search & recent searches glass, round/inset NEW badge ([420c55f](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/420c55f24e1c4ae6d9db0057ee0342a1724b0eb7))

## [1.3.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.2.0...v1.3.0) (2026-12-20)

### ✨ New Features

* add copper-glow borders to Season picker, overflow, Download All, and download icon ([24a4a5e](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/24a4a5e37b3e6ed845ea42078d925d172dd4a8de))

## [1.2.0](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.1.1...v1.2.0) (2026-12-20)

### ✨ New Features

* fix smooth stadium curves and missing copper-glow icon borders on ShowPage ([be05c62](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/be05c62ab03e7f8e238caa9db3a2315b23f9a610))

## [1.1.1](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/compare/v1.1.0...v1.1.1) (2026-12-20)

### 🐛 Bug Fixes

* mark gradlew executable for CI ([7016009](https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved/commit/7016009c598cb305e34b3cd7d0e6c5a220eeac18))
