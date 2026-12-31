## [1.5.5](https://github.com/catsmoker/anime-witcher-patches/compare/v1.5.4...v1.5.5) (2026-12-30)

### 🐛 Bug Fixes

* Start.io banner works with rebranding; use addInstructions ([15af3bc](https://github.com/catsmoker/anime-witcher-patches/commit/15af3bc5795d4e7227bf212c649592c888efa323))

## [1.5.4](https://github.com/catsmoker/anime-witcher-patches/compare/v1.5.3...v1.5.4) (2026-12-30)

### 🐛 Bug Fixes

* Start.io transitive deps and robust banner slot ([717b35a](https://github.com/catsmoker/anime-witcher-patches/commit/717b35a58336d84bc18f0957fd5a7e3e8d44750a))

## [1.5.3](https://github.com/catsmoker/anime-witcher-patches/compare/v1.5.2...v1.5.3) (2026-12-30)

### 🐛 Bug Fixes

* support Anime Witcher 1.5.2 and rewrite provider authorities ([ed53e85](https://github.com/catsmoker/anime-witcher-patches/commit/ed53e85f4b7347d77fbcb0e399e626246c0af1f8))

## Unreleased

## [1.5.2](https://github.com/catsmoker/anime-witcher-patches/compare/v1.5.1...v1.5.2) (2026-12-05)

### 🐛 Bug Fixes

* Android TV: stop swallowing D-pad LEFT/RIGHT/UP in the top bar. On the TV emulator focus
  was stuck on the first top-bar button because every arrow press was consumed by the
  redirect; only DPAD_DOWN now pulls focus towards the content

## [1.5.1](https://github.com/catsmoker/anime-witcher-patches/compare/v1.5.0...v1.5.1) (2026-12-05)

### 🐛 Bug Fixes

* ship the patch bundle the way the Gradle build does: add `classes.dex` and the full
  manifest (name, description, timestamp, source, author, licence, patcher version) to
  `patches-1.5.1.mpp`. v1.5.0 carried only `.class` files, which some Morphe clients cannot
  load.
* keep the app target at 1.5.0 in `patches-list.json`

## [1.5.0](https://github.com/catsmoker/anime-witcher-patches/compare/v1.3.0...v1.5.0) (2026-12-05)

Eight selectable patches targeting Anime Witcher 1.5.0 (seven enabled by default).

### 🐛 Bug Fixes

* fix manga chapter loading: replace the external AW Player launch with the in-app `MangaReader`
  (chapter pages in a full-screen WebView) and force the `isAwPlayerInstalled` gate so the
  "install AW Player" dialog is never shown; removes the previous smali hook that produced a
  `VerifyError` on the manga path
* route every AW Player `startActivity` call (chapters, Home recents, View More) through the
  same redirect, so no manga entry point shows the install prompt

* hide the Google sign-in card and point the welcome screen at email/guest: a re-signed APK can
  never obtain Google credentials (the Firebase project rejects any unregistered certificate
  hash), so the button previously failed silently

### ✨ New Features

* Start.io banner patch, disable-original-ads consolidation, AMOLED default, eight selectable
  patches (seven enabled by default, Android TV off)
* Start.io banner now runs in production mode with app ID `211563172` (test ads off,
  demo ID removed)
* `patches-bundle.json` and `patches-list.json` published as v1.5.0; release
  [v1.5.0](https://github.com/catsmoker/anime-witcher-patches/releases/tag/v1.5.0) carries
  `patches-1.5.0.mpp`

## [1.3.0](https://github.com/catsmoker/anime-witcher-patches/compare/v1.2.0...v1.3.0) (2026-11-06)

### 🐛 Bug Fixes

* correct PNG channel order in icon badge; remove crashing About credit typeface injection [skip ci] ([2cf90b5](https://github.com/catsmoker/anime-witcher-patches/commit/2cf90b5792a868a396633ffa4f25f5a631465aa3))
* replace AWT/ImageIO icon badging with portable PNG renderer [skip ci] ([99c2d6d](https://github.com/catsmoker/anime-witcher-patches/commit/99c2d6d63eadc90d7dcd8beb7591ec2621208860))

### ✨ New Features

* add AMOLED black theme patch; consolidate TV and rebranding patches ([8fe3ff2](https://github.com/catsmoker/anime-witcher-patches/commit/8fe3ff23f235b85a0ab4d8adfc414577348bddc4))
* add configurable Rebranding options (telegram handle, about credit) ([e891a9b](https://github.com/catsmoker/anime-witcher-patches/commit/e891a9b294bf9e4866443a6c299888f48b6ce612))

## [1.2.0](https://github.com/catsmoker/anime-witcher-patches/compare/v1.1.0...v1.2.0) (2026-09-05)

### ✨ New Features

* merge Android TV and Rebranding into single optional patch toggles ([5c7df50](https://github.com/catsmoker/anime-witcher-patches/commit/5c7df5073c31a5a998c905a06102f32bf5efa589))

## [1.1.0](https://github.com/catsmoker/anime-witcher-patches/compare/v1.0.0...v1.1.0) (2026-09-04)

### ✨ New Features

* add TV support patches and D-pad navigation ([1823891](https://github.com/catsmoker/anime-witcher-patches/commit/1823891dd91fdc5b52012e8c33d7c0de868f71a9))

## 1.0.0-dev.1 (2026-08-20)

### 🐛 Bug Fixes

* Add PATCHES_START/END markers to README.md ([a838a31](https://github.com/catsmoker/anime-witcher-patches/commit/a838a3151713496b241d4ca5bfe6b2f6c40cf1af))

### ✨ New Features

* Add Anime Witcher patches (disable ads, remove AppLovin, replace AWPlayer with VLC) ([a74afcc](https://github.com/catsmoker/anime-witcher-patches/commit/a74afcc0294574270f3e8fdde4bcbecf0d7df80b))
