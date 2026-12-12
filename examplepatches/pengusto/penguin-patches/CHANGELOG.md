## [1.9.5](https://github.com/pengusto/penguin-patches/compare/v1.9.4...v1.9.5) (2026-12-12)

### 🚀 Updated App Support

* **messages:** support Fossify Messages 1.10.2 and 1.10.3 ([#89](https://github.com/pengusto/penguin-patches/issues/89)) ([f8e35da](https://github.com/pengusto/penguin-patches/commit/f8e35da63020ca2c01560fe2c3e62f5e3bbee551))

## [1.9.4](https://github.com/pengusto/penguin-patches/compare/v1.9.3...v1.9.4) (2026-12-12)

### 🐛 Bug Fixes

* **feeder:** retire image zoom backport after upstream release ([030d2da](https://github.com/pengusto/penguin-patches/commit/030d2da6fc50cd67293a4096228a79d32e06e4da))
* **readme:** drop retired Feeder patch from translations ([#87](https://github.com/pengusto/penguin-patches/issues/87)) ([2e70a76](https://github.com/pengusto/penguin-patches/commit/2e70a76e47277d1e67c8e60874a71cf554c4fbab))

## [1.9.3](https://github.com/pengusto/penguin-patches/compare/v1.9.2...v1.9.3) (2026-11-10)

### 🐛 Bug Fixes

* avoid redundant bot PR preflight ([494d323](https://github.com/pengusto/penguin-patches/commit/494d323a54e80a97c2563d63f7fb10523ed24bb7))
* **calendar:** support readable descriptions on 1.12.2 ([#80](https://github.com/pengusto/penguin-patches/issues/80)) ([556cf1e](https://github.com/pengusto/penguin-patches/commit/556cf1e8b97cef7b82db40f1d77a084688a6a93c))
* simplify Finamp patch maintenance ([597fc81](https://github.com/pengusto/penguin-patches/commit/597fc814c5ca22bf2355dcaa52179145eb6424f0))

## [1.9.2](https://github.com/pengusto/penguin-patches/compare/v1.9.1...v1.9.2) (2026-11-09)

### 🐛 Bug Fixes

* **release:** preserve compact bundles during Gradle publish ([#68](https://github.com/pengusto/penguin-patches/issues/68)) ([b7c0ec6](https://github.com/pengusto/penguin-patches/commit/b7c0ec68b2ac2b575e0ff522266b7834dbd4d659))
* **release:** publish Finamp without retired banner fix ([1bff73f](https://github.com/pengusto/penguin-patches/commit/1bff73fd1d87955af891c6e49a0b7af63081a693))
* **release:** verify hashed individual bundle ordering ([#70](https://github.com/pengusto/penguin-patches/issues/70)) ([8ea3497](https://github.com/pengusto/penguin-patches/commit/8ea349709b640826c36ba2af933015e892984f29))

## [1.9.1](https://github.com/pengusto/penguin-patches/compare/v1.9.0...v1.9.1) (2026-11-06)

### 🐛 Bug Fixes

* **release:** guard the verified bundle order in CI ([#71](https://github.com/pengusto/penguin-patches/issues/71)) ([2578f2e](https://github.com/pengusto/penguin-patches/commit/2578f2e50ff77a6423d82de4f235d2938c10248d)), closes [#68](https://github.com/pengusto/penguin-patches/issues/68)
* **release:** preserve compact bundles during Gradle publish ([#68](https://github.com/pengusto/penguin-patches/issues/68)) ([#69](https://github.com/pengusto/penguin-patches/issues/69)) ([4d6c9e3](https://github.com/pengusto/penguin-patches/commit/4d6c9e3735b5a2066d565fc44ca471cdfa58be2c))

## [1.8.0](https://github.com/pengusto/penguin-patches/compare/v1.7.0...v1.8.0) (2026-11-06)

### 🐛 Bug Fixes

* render localized backup warnings ([ba8fd33](https://github.com/pengusto/penguin-patches/commit/ba8fd3347c8ec544dac9b6b56ae226c9e275988a))
* sync bundle description with published release notes ([eeaea44](https://github.com/pengusto/penguin-patches/commit/eeaea444ad9cd9f07c16016799a4db193c70d365))

### ✨ New Features

* split optional Finamp and standard patch bundles ([68ae6b2](https://github.com/pengusto/penguin-patches/commit/68ae6b219a07d3eca086bc12a51105f149b3737f))

## [1.7.0](https://github.com/pengusto/penguin-patches/compare/v1.6.4...v1.7.0) (2026-11-05)

### ✨ New Features

* **finamp:** show album and track information ([Penguin PR #58](https://github.com/pengusto/penguin-patches/pull/58)); [upstream PR #1853](https://github.com/finamp-app/finamp/pull/1853) remains open.

## [1.6.4](https://github.com/pengusto/penguin-patches/compare/v1.6.3...v1.6.4) (2026-11-04)

### 🐛 Bug Fixes

* **calendar:** render descriptions in widgets and reminders ([c024eb0](https://github.com/pengusto/penguin-patches/commit/c024eb059cd01b399083128bfda017e810049afd))

## [1.6.3](https://github.com/pengusto/penguin-patches/compare/v1.6.2...v1.6.3) (2026-10-31)

### 🐛 Bug Fixes

* **Finamp:** sync artist count AsyncValue backport ([d3f0589](https://github.com/pengusto/penguin-patches/commit/d3f0589f1d01155e0a3cfe9eb37b7038f5a81e39))

## [1.6.2](https://github.com/pengusto/penguin-patches/compare/v1.6.1...v1.6.2) (2026-10-30)

### 🐛 Bug Fixes

* **Finamp:** complete reviewed artist pages backport ([fca7661](https://github.com/pengusto/penguin-patches/commit/fca7661dfc98aa3fbf49f68628ddcbb7da128447))

## [1.6.1](https://github.com/pengusto/penguin-patches/compare/v1.6.0...v1.6.1) (2026-10-30)

### 🐛 Bug Fixes

* **Finamp:** keep hidden player actions reachable in reviewed menus ([d9005af](https://github.com/pengusto/penguin-patches/commit/d9005af90ccc2915dc04449c99818ed1193c1ba5))
* **Finamp:** make same-size native writes detectable on Android ART ([9c7c9f7](https://github.com/pengusto/penguin-patches/commit/9c7c9f7915964b68170c29d4df067ee2cf1debc4))

## [1.6.0](https://github.com/pengusto/penguin-patches/compare/v1.5.0...v1.6.0) (2026-10-30)

### ✨ New Features

* **Komikku:** preserve local manga in exclusion searches ([bbd60d4](https://github.com/pengusto/penguin-patches/commit/bbd60d42f85952f17205d8465f07e3d06686002c))

## [1.5.0](https://github.com/pengusto/penguin-patches/compare/v1.4.0...v1.5.0) (2026-10-30)

### ✨ New Features

* **Mihon:** preserve excluded Default-category downloads ([5e0c20f](https://github.com/pengusto/penguin-patches/commit/5e0c20fe1fb198bcc91ceffeb09c4225154cf954))

## [1.4.0](https://github.com/pengusto/penguin-patches/compare/v1.3.0...v1.4.0) (2026-10-29)

### ✨ New Features

* **ReadYou:** import all feeds from nested OPML folders ([cccb14e](https://github.com/pengusto/penguin-patches/commit/cccb14e27fdfe7e7d6529223e2a9f1943c288b3b))

## [1.3.0](https://github.com/pengusto/penguin-patches/compare/v1.2.0...v1.3.0) (2026-10-29)

### ✨ New Features

* **Finamp:** keep output controls reachable and correct banner contrast ([f70e392](https://github.com/pengusto/penguin-patches/commit/f70e392614b1abb2ff2ac3da262849098ca4ee9f))

## [1.2.0](https://github.com/pengusto/penguin-patches/compare/v1.1.0...v1.2.0) (2026-10-28)

### ✨ New Features

* **finamp:** add offline artist and track alphabet fixes ([436dc63](https://github.com/pengusto/penguin-patches/commit/436dc638e9298bf1ae6d6d061b0c7fd225db8822))

## [1.1.0](https://github.com/pengusto/penguin-patches/compare/v1.0.1...v1.1.0) (2026-10-28)

### ✨ New Features

* **finamp:** add three selectable native fixes for Finamp 1.0.1 ([17786c3](https://github.com/pengusto/penguin-patches/commit/17786c3aeeb7c60a7b6a0c3c839c4fb83f180d51)), closes [finamp-app/finamp#1830](https://github.com/finamp-app/finamp/issues/1830) [#1831](https://github.com/pengusto/penguin-patches/issues/1831)

## [1.0.1](https://github.com/pengusto/penguin-patches/compare/v1.0.0...v1.0.1) (2026-10-25)

### 🐛 Bug Fixes

* make compatibility guards work on Morphe Manager 2.x ([bf2355b](https://github.com/pengusto/penguin-patches/commit/bf2355b0f61eadee2b1a0f2bf0ebef203fbfd219))

## 1.0.0 (2026-10-25)

### 🐛 Bug Fixes

* **calendar:** render HTML descriptions in day and agenda lists ([8d1fa96](https://github.com/pengusto/penguin-patches/commit/8d1fa96869909fb28c07b2aa014a1d51a4769039))

### ✨ New Features

* add merged Contacts fields and per-track Music artwork patches ([5e73ee0](https://github.com/pengusto/penguin-patches/commit/5e73ee0513cc04a5a3c50c3476fca5b386cd22ac))
* add native Calendar HTML description preview ([648a14a](https://github.com/pengusto/penguin-patches/commit/648a14ae0e191bd67f5969b16c7c42347fd33451))
* add tested Messages notifications and File Manager favorites patches ([acdb462](https://github.com/pengusto/penguin-patches/commit/acdb46281e40505d839641b82bbb2c845f5fc7ce))
* add verified Kvaesitso, Clock, Calendar and Tasks patches ([8b18dc6](https://github.com/pengusto/penguin-patches/commit/8b18dc631f5e79bc443e4a2e88b19a34b7b44256))
* **feeder:** add zoomable article images for official 2.25.0 APK ([ee6b92c](https://github.com/pengusto/penguin-patches/commit/ee6b92cceeb6a88ce0f5b0137c979e86dc080084))
* fix Messages conversation visibility and Calendar table previews ([2394547](https://github.com/pengusto/penguin-patches/commit/2394547defd368873f15e3181fd9a4c519a8edc9))
* **infinity:** add custom OAuth patch for Infinity+ 8.3.4 ([8315740](https://github.com/pengusto/penguin-patches/commit/8315740b731dd7a1dcaa931eb5820cc202d4a123))

## [1.0.0-dev.8](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.7...v1.0.0-dev.8) (2026-10-25)

### ✨ New Features

* **infinity:** add custom OAuth patch for Infinity+ 8.3.4 ([8315740](https://github.com/pengusto/penguin-patches/commit/8315740b731dd7a1dcaa931eb5820cc202d4a123))

## [1.0.0-dev.7](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.6...v1.0.0-dev.7) (2026-10-24)

### ✨ New Features

* add verified Kvaesitso, Clock, Calendar and Tasks patches ([8b18dc6](https://github.com/pengusto/penguin-patches/commit/8b18dc631f5e79bc443e4a2e88b19a34b7b44256))

## [1.0.0-dev.6](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.5...v1.0.0-dev.6) (2026-10-24)

### ✨ New Features

* **feeder:** add zoomable article images for official 2.25.0 APK ([ee6b92c](https://github.com/pengusto/penguin-patches/commit/ee6b92cceeb6a88ce0f5b0137c979e86dc080084))

## [1.0.0-dev.5](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.4...v1.0.0-dev.5) (2026-10-22)

### ✨ New Features

* add merged Contacts fields and per-track Music artwork patches ([5e73ee0](https://github.com/pengusto/penguin-patches/commit/5e73ee0513cc04a5a3c50c3476fca5b386cd22ac))

## [1.0.0-dev.4](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.3...v1.0.0-dev.4) (2026-10-21)

### ✨ New Features

* fix Messages conversation visibility and Calendar table previews ([2394547](https://github.com/pengusto/penguin-patches/commit/2394547defd368873f15e3181fd9a4c519a8edc9))

## [1.0.0-dev.3](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-10-21)

### ✨ New Features

* add tested Messages notifications and File Manager favorites patches ([acdb462](https://github.com/pengusto/penguin-patches/commit/acdb46281e40505d839641b82bbb2c845f5fc7ce))

## [1.0.0-dev.2](https://github.com/pengusto/penguin-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-10-21)

### 🐛 Bug Fixes

* **calendar:** render HTML descriptions in day and agenda lists ([8d1fa96](https://github.com/pengusto/penguin-patches/commit/8d1fa96869909fb28c07b2aa014a1d51a4769039))

## 1.0.0-dev.1 (2026-10-12)

### ✨ New Features

* add native Calendar HTML description preview ([648a14a](https://github.com/pengusto/penguin-patches/commit/648a14ae0e191bd67f5969b16c7c42347fd33451))
