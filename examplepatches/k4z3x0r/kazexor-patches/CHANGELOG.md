## [1.170.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.169.0...v1.170.0) (2027-01-02)

### ✨ New Features

* **locket:** unsend anytime, compact DPI, Vietnamese captions, draft & birthday tracker ([5f71740](https://github.com/k4z3x0r/kazexor-patches/commit/5f7174092f66a77fe99c1f4e0655c7cda5d23373))
* **zalo:** add Disable root detection toggle & hook ([#451](https://github.com/k4z3x0r/kazexor-patches/issues/451)+) ([f7b1d9b](https://github.com/k4z3x0r/kazexor-patches/commit/f7b1d9b186bc5f8b3a6457ff309a1181e9bd50cb))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.170.0/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.170.0/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.170.0/NOTICE)

## [1.169.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.168.0...v1.169.0) (2027-01-01)

### ✨ New Features

* **photos:** add Skip Move to Trash confirmation toggle ([#432](https://github.com/k4z3x0r/kazexor-patches/issues/432)) ([dd0e60e](https://github.com/k4z3x0r/kazexor-patches/commit/dd0e60ec06191e975b4b2c31a6235385cef6391c))

### 🐛 Bug Fixes

* **messenger:** isolate cross-thread recall fallback and preserve recalled photo archive ([ffe59af](https://github.com/k4z3x0r/kazexor-patches/commit/ffe59af21df3beb33a6dafad3ee2650e85ef298f))
* **photos:** avoid escaped quotes in SKIP_TRASH_CONFIRMATION description ([9d16f18](https://github.com/k4z3x0r/kazexor-patches/commit/9d16f1808c87c6a29803d909747fb02a598a1fa0))
* **photos:** use bytecodePatch receiver and update feature count test ([ba681da](https://github.com/k4z3x0r/kazexor-patches/commit/ba681da368fcb11926b435383719c8d92eb67dbc))
* **zalo:** preserve group/control ACKs, fix HighlightChats wrapper lookup, and remove duplicate settings addView ([c452155](https://github.com/k4z3x0r/kazexor-patches/commit/c4521559de49e6a70fff068a7047bdcd93c528f9))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.169.0/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.169.0/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.169.0/NOTICE)

## [1.168.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.167.1...v1.168.0-dev.1) (2027-01-01)

### ✨ New Features

* **maps,zalo:** add transit bus-stop voice TTS & unified blocked contacts sync ([0d60a6e](https://github.com/k4z3x0r/kazexor-patches/commit/0d60a6e06cc6c7e9d814cc9d8f7324373b452c21))
* **netflix,zalo:** add high-risk badges, quiet-hours @All block & incoming caller TTS ([fb98723](https://github.com/k4z3x0r/kazexor-patches/commit/fb9872333d9b9abb400d43d1b5909436bb7518a3))

### 🐛 Bug Fixes

* **photos,instagram:** fix edge gesture touch cancel & add configurable refresh rate ([5c89c9f](https://github.com/k4z3x0r/kazexor-patches/commit/5c89c9f815ba54d0f55db47d1043cdf679fd31ae))
* **photos:** enable AMOLED dark theme and shared link sanitization by default ([8efd56c](https://github.com/k4z3x0r/kazexor-patches/commit/8efd56c73a2d655edcf17534b3148a02bc5a6698))
* **zalo:** add FLAG_NOT_TOUCH_MODAL to EmojiReactionDialog overlay ([bb442a1](https://github.com/k4z3x0r/kazexor-patches/commit/bb442a12ffd0e09db308d9dbdb4651c6a090bdac))
* **zalo:** fix duplicate CHECK_INCOMING and FQN ZaloWorkQuietSchedule in MuteMentionAll ([c3877f7](https://github.com/k4z3x0r/kazexor-patches/commit/c3877f71aef70ec47d4614623e85a60ba2c261d5))
* **zalo:** keep Aurora quick-seen and message-shield eye toggles visible when collapsing chat header ([#451](https://github.com/k4z3x0r/kazexor-patches/issues/451)) ([81dcf7e](https://github.com/k4z3x0r/kazexor-patches/commit/81dcf7e4dddb0f41e08d105d7428f62e35f55bf4))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.168.0-dev.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.168.0-dev.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.168.0-dev.1/NOTICE)

## [1.167.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.167.0...v1.167.1) (2026-12-31)

### 🐛 Bug Fixes

* **zalo,netflix:** fix HighlightChats row binding/menu ([#445](https://github.com/k4z3x0r/kazexor-patches/issues/445)) and HidePauseAds ClassCastException ([#444](https://github.com/k4z3x0r/kazexor-patches/issues/444)) ([37c5928](https://github.com/k4z3x0r/kazexor-patches/commit/37c592897a4cea6a45d790a727d063ee18e80b58))
* **zalo:** keep chat header auto-collapse smooth after opening conversation menu ([#452](https://github.com/k4z3x0r/kazexor-patches/issues/452)) ([faced01](https://github.com/k4z3x0r/kazexor-patches/commit/faced0188e34a1acaf6d682ac05da1b3a0195d25))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.1/NOTICE)

## [1.167.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.167.0...v1.167.1-dev.1) (2026-12-30)

### 🐛 Bug Fixes

* **zalo,netflix:** fix HighlightChats row binding/menu ([#445](https://github.com/k4z3x0r/kazexor-patches/issues/445)) and HidePauseAds ClassCastException ([#444](https://github.com/k4z3x0r/kazexor-patches/issues/444)) ([37c5928](https://github.com/k4z3x0r/kazexor-patches/commit/37c592897a4cea6a45d790a727d063ee18e80b58))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.1-dev.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.1-dev.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.1-dev.1/NOTICE)

## [1.167.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.166.2...v1.167.0) (2026-12-30)

### ✨ New Features

* **catalog:** restore Messenger 203-patch suite (+591 hardening), IG, Spotify, Maps, FB Lite & SoundCloud ([8353fbf](https://github.com/k4z3x0r/kazexor-patches/commit/8353fbf8b11d2c48bb12565ba778dedefe46a207))
* **gmail:** restore Gmail X0R (20 patches) and upgrade hub to Aurora v7.0 ([c50788f](https://github.com/k4z3x0r/kazexor-patches/commit/c50788fc59de98cdd7f75b3044f088fe95ce295d))
* **l10n:** generate AuroraAppL10nGenerated for Gmail and refresh packs ([31313cc](https://github.com/k4z3x0r/kazexor-patches/commit/31313cc16c6b3b37f5b180b4956c3d9effae8d28))
* **zalo:** add APK installer, doc viewer, long-text export, default reaction, call playback, and chat highlight ([5c6c42d](https://github.com/k4z3x0r/kazexor-patches/commit/5c6c42dec776ae10f519ad4b918e8dc360254ef3))
* **zalo:** add Custom System Message Pill with per-group templates, batching, and Aurora preview studio ([3545649](https://github.com/k4z3x0r/kazexor-patches/commit/35456495dad3b8f91f72eb6963dc59890c50030f))

### 🐛 Bug Fixes

* **audit:** map com.google.android.gm and support typed patch vals in omega_deep_patch_audit ([6792c51](https://github.com/k4z3x0r/kazexor-patches/commit/6792c5166ce01184e2cdfcce2cd83498f5bf3741))
* **ci,security:** refresh provenance, credits, Zalo catalog and resolve CodeQL alerts ([fd94805](https://github.com/k4z3x0r/kazexor-patches/commit/fd948057b469dedc21caddf03956af9cbe23858f))
* **ci:** skip staged baseline entries without patchRegistry in test_catalog ([3e14917](https://github.com/k4z3x0r/kazexor-patches/commit/3e1491724d3a741ddb9cf10fd7299280ed1ed57a))
* **gmail,test:** wire AuroraCrashFlightRecorder isolator and scope originality test to live apps ([350fbba](https://github.com/k4z3x0r/kazexor-patches/commit/350fbba10b8ea555a789a43932ced800ace823f0))
* **l10n:** keep existing app l10n packs intact, add Gmail pack only ([3375a55](https://github.com/k4z3x0r/kazexor-patches/commit/3375a55928f3d29a8f38b522e8ea6a06c560aeb8))
* **messenger,test:** fix RemoveMetaAiPatch DEX bridge & sync PatchNameOriginalityTest (812 patches) ([96cac7a](https://github.com/k4z3x0r/kazexor-patches/commit/96cac7a81798043d324de730062a690fd76de9dc))
* **messenger:** apply four patches again on 591.1.0.72.94 ([3ab9bbd](https://github.com/k4z3x0r/kazexor-patches/commit/3ab9bbd964bdce434950cd43eb42a1758ba06072))
* **netflix:** allow the player touch override when the inherited method is final ([726ea9d](https://github.com/k4z3x0r/kazexor-patches/commit/726ea9de69d736f6a69e7948bd0c8cc630d6a293)), references [#438](https://github.com/k4z3x0r/kazexor-patches/issues/438)
* **netflix:** restore libkxguard startup on Android 15+ and hook PlayerActivity gestures ([d86b674](https://github.com/k4z3x0r/kazexor-patches/commit/d86b674292785e727d628634e29cab457735285c))
* **provenance:** restore the upstream credit of five restored files ([66a648c](https://github.com/k4z3x0r/kazexor-patches/commit/66a648c70f2a494fdca74583e47a4f7647516310))
* **zalo:** add interactive OSM WebView map and auto-fallback for blank ZaloMapView in CustomLocationPicker ([72aba6a](https://github.com/k4z3x0r/kazexor-patches/commit/72aba6a9296b4e8eeedd2ca57fee738a572639af))
* **zalo:** align MessageMenuRegistry, ConversationMenuRegistry, and ZaloUi calls ([0a36694](https://github.com/k4z3x0r/kazexor-patches/commit/0a36694bafd6d002b7146502c035f67ca9a4deb6))
* **zalo:** animate chat header collapse and expand transitions ([#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)) ([4d15ce3](https://github.com/k4z3x0r/kazexor-patches/commit/4d15ce32788865c98b9abe5ab1240fc22a958305))
* **zalo:** apply Custom Location Picker and Smartwatch Call Notice again ([da7dd9c](https://github.com/k4z3x0r/kazexor-patches/commit/da7dd9ca00707ad7c34d2436e064af7df3da7d22)), closes [#430](https://github.com/k4z3x0r/kazexor-patches/issues/430)
* **zalo:** cache early app context and add fallback for ZaloEnv.appContext ([fe6bb5b](https://github.com/k4z3x0r/kazexor-patches/commit/fe6bb5b0d6bc20ae7e4d39745ac14b5f82902301))
* **zalo:** call ZaxorExtras.isZStyleBusinessHidden in HideZStyleBusinessPatch ([07fff1c](https://github.com/k4z3x0r/kazexor-patches/commit/07fff1caa85689925901a4759af50b4b31c594ac))
* **zalo:** fix swapped lng/lat in CustomLocationPicker and static junit imports ([db6e063](https://github.com/k4z3x0r/kazexor-patches/commit/db6e063a396091afbfefc99c31e17f2cadfa500c))
* **zalo:** use one Aurora card for every call confirmation ([7e6ca63](https://github.com/k4z3x0r/kazexor-patches/commit/7e6ca6396593c16834dc750a285b0f3ed232ef97)), references [#440](https://github.com/k4z3x0r/kazexor-patches/issues/440)
* **zalo:** wire MapView lifecycle, getMapAsync, and touch handling for custom location picker ([7ee1005](https://github.com/k4z3x0r/kazexor-patches/commit/7ee1005643037bad371a284aeaaa2726f3e6acb3))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.0/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.0/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.0/NOTICE)

## [1.167.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.166.2...v1.167.0-dev.1) (2026-12-30)

### ✨ New Features

* **catalog:** restore Messenger 203-patch suite (+591 hardening), IG, Spotify, Maps, FB Lite & SoundCloud ([8353fbf](https://github.com/k4z3x0r/kazexor-patches/commit/8353fbf8b11d2c48bb12565ba778dedefe46a207))
* **gmail:** restore Gmail X0R (20 patches) and upgrade hub to Aurora v7.0 ([c50788f](https://github.com/k4z3x0r/kazexor-patches/commit/c50788fc59de98cdd7f75b3044f088fe95ce295d))
* **l10n:** generate AuroraAppL10nGenerated for Gmail and refresh packs ([31313cc](https://github.com/k4z3x0r/kazexor-patches/commit/31313cc16c6b3b37f5b180b4956c3d9effae8d28))
* **zalo:** add APK installer, doc viewer, long-text export, default reaction, call playback, and chat highlight ([5c6c42d](https://github.com/k4z3x0r/kazexor-patches/commit/5c6c42dec776ae10f519ad4b918e8dc360254ef3))
* **zalo:** add Custom System Message Pill with per-group templates, batching, and Aurora preview studio ([3545649](https://github.com/k4z3x0r/kazexor-patches/commit/35456495dad3b8f91f72eb6963dc59890c50030f))

### 🐛 Bug Fixes

* **audit:** map com.google.android.gm and support typed patch vals in omega_deep_patch_audit ([6792c51](https://github.com/k4z3x0r/kazexor-patches/commit/6792c5166ce01184e2cdfcce2cd83498f5bf3741))
* **ci,security:** refresh provenance, credits, Zalo catalog and resolve CodeQL alerts ([fd94805](https://github.com/k4z3x0r/kazexor-patches/commit/fd948057b469dedc21caddf03956af9cbe23858f))
* **ci:** skip staged baseline entries without patchRegistry in test_catalog ([3e14917](https://github.com/k4z3x0r/kazexor-patches/commit/3e1491724d3a741ddb9cf10fd7299280ed1ed57a))
* **gmail,test:** wire AuroraCrashFlightRecorder isolator and scope originality test to live apps ([350fbba](https://github.com/k4z3x0r/kazexor-patches/commit/350fbba10b8ea555a789a43932ced800ace823f0))
* **l10n:** keep existing app l10n packs intact, add Gmail pack only ([3375a55](https://github.com/k4z3x0r/kazexor-patches/commit/3375a55928f3d29a8f38b522e8ea6a06c560aeb8))
* **messenger,test:** fix RemoveMetaAiPatch DEX bridge & sync PatchNameOriginalityTest (812 patches) ([96cac7a](https://github.com/k4z3x0r/kazexor-patches/commit/96cac7a81798043d324de730062a690fd76de9dc))
* **messenger:** apply four patches again on 591.1.0.72.94 ([3ab9bbd](https://github.com/k4z3x0r/kazexor-patches/commit/3ab9bbd964bdce434950cd43eb42a1758ba06072))
* **netflix:** allow the player touch override when the inherited method is final ([726ea9d](https://github.com/k4z3x0r/kazexor-patches/commit/726ea9de69d736f6a69e7948bd0c8cc630d6a293)), references [#438](https://github.com/k4z3x0r/kazexor-patches/issues/438)
* **netflix:** restore libkxguard startup on Android 15+ and hook PlayerActivity gestures ([d86b674](https://github.com/k4z3x0r/kazexor-patches/commit/d86b674292785e727d628634e29cab457735285c))
* **provenance:** restore the upstream credit of five restored files ([66a648c](https://github.com/k4z3x0r/kazexor-patches/commit/66a648c70f2a494fdca74583e47a4f7647516310))
* **zalo:** add interactive OSM WebView map and auto-fallback for blank ZaloMapView in CustomLocationPicker ([72aba6a](https://github.com/k4z3x0r/kazexor-patches/commit/72aba6a9296b4e8eeedd2ca57fee738a572639af))
* **zalo:** align MessageMenuRegistry, ConversationMenuRegistry, and ZaloUi calls ([0a36694](https://github.com/k4z3x0r/kazexor-patches/commit/0a36694bafd6d002b7146502c035f67ca9a4deb6))
* **zalo:** animate chat header collapse and expand transitions ([#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)) ([4d15ce3](https://github.com/k4z3x0r/kazexor-patches/commit/4d15ce32788865c98b9abe5ab1240fc22a958305))
* **zalo:** apply Custom Location Picker and Smartwatch Call Notice again ([da7dd9c](https://github.com/k4z3x0r/kazexor-patches/commit/da7dd9ca00707ad7c34d2436e064af7df3da7d22)), closes [#430](https://github.com/k4z3x0r/kazexor-patches/issues/430)
* **zalo:** cache early app context and add fallback for ZaloEnv.appContext ([fe6bb5b](https://github.com/k4z3x0r/kazexor-patches/commit/fe6bb5b0d6bc20ae7e4d39745ac14b5f82902301))
* **zalo:** call ZaxorExtras.isZStyleBusinessHidden in HideZStyleBusinessPatch ([07fff1c](https://github.com/k4z3x0r/kazexor-patches/commit/07fff1caa85689925901a4759af50b4b31c594ac))
* **zalo:** fix swapped lng/lat in CustomLocationPicker and static junit imports ([db6e063](https://github.com/k4z3x0r/kazexor-patches/commit/db6e063a396091afbfefc99c31e17f2cadfa500c))
* **zalo:** use one Aurora card for every call confirmation ([7e6ca63](https://github.com/k4z3x0r/kazexor-patches/commit/7e6ca6396593c16834dc750a285b0f3ed232ef97)), references [#440](https://github.com/k4z3x0r/kazexor-patches/issues/440)
* **zalo:** wire MapView lifecycle, getMapAsync, and touch handling for custom location picker ([7ee1005](https://github.com/k4z3x0r/kazexor-patches/commit/7ee1005643037bad371a284aeaaa2726f3e6acb3))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.0-dev.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.0-dev.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.167.0-dev.1/NOTICE)

## [1.166.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.166.0-dev.3...v1.166.0-dev.4) (2026-12-30)

### ✨ New Features

* **zalo:** add APK installer, doc viewer, long-text export, default reaction, call playback, and chat highlight ([5c6c42d](https://github.com/k4z3x0r/kazexor-patches/commit/5c6c42dec776ae10f519ad4b918e8dc360254ef3))

### 🐛 Bug Fixes

* **zalo:** align MessageMenuRegistry, ConversationMenuRegistry, and ZaloUi calls ([0a36694](https://github.com/k4z3x0r/kazexor-patches/commit/0a36694bafd6d002b7146502c035f67ca9a4deb6))
* **zalo:** call ZaxorExtras.isZStyleBusinessHidden in HideZStyleBusinessPatch ([07fff1c](https://github.com/k4z3x0r/kazexor-patches/commit/07fff1caa85689925901a4759af50b4b31c594ac))
* **zalo:** fix swapped lng/lat in CustomLocationPicker and static junit imports ([db6e063](https://github.com/k4z3x0r/kazexor-patches/commit/db6e063a396091afbfefc99c31e17f2cadfa500c))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.4/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.4/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.4/NOTICE)

## [1.166.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.166.0-dev.2...v1.166.0-dev.3) (2026-12-30)

### ✨ New Features

* **catalog:** restore Messenger 203-patch suite (+591 hardening), IG, Spotify, Maps, FB Lite & SoundCloud ([8353fbf](https://github.com/k4z3x0r/kazexor-patches/commit/8353fbf8b11d2c48bb12565ba778dedefe46a207))
* **gmail:** restore Gmail X0R (20 patches) and upgrade hub to Aurora v7.0 ([c50788f](https://github.com/k4z3x0r/kazexor-patches/commit/c50788fc59de98cdd7f75b3044f088fe95ce295d))
* **l10n:** generate AuroraAppL10nGenerated for Gmail and refresh packs ([31313cc](https://github.com/k4z3x0r/kazexor-patches/commit/31313cc16c6b3b37f5b180b4956c3d9effae8d28))
* **zalo:** add Custom System Message Pill with per-group templates, batching, and Aurora preview studio ([3545649](https://github.com/k4z3x0r/kazexor-patches/commit/35456495dad3b8f91f72eb6963dc59890c50030f))

### 🐛 Bug Fixes

* **audit:** map com.google.android.gm and support typed patch vals in omega_deep_patch_audit ([6792c51](https://github.com/k4z3x0r/kazexor-patches/commit/6792c5166ce01184e2cdfcce2cd83498f5bf3741))
* **ci,security:** refresh provenance, credits, Zalo catalog and resolve CodeQL alerts ([fd94805](https://github.com/k4z3x0r/kazexor-patches/commit/fd948057b469dedc21caddf03956af9cbe23858f))
* **ci:** skip staged baseline entries without patchRegistry in test_catalog ([3e14917](https://github.com/k4z3x0r/kazexor-patches/commit/3e1491724d3a741ddb9cf10fd7299280ed1ed57a))
* **gmail,test:** wire AuroraCrashFlightRecorder isolator and scope originality test to live apps ([350fbba](https://github.com/k4z3x0r/kazexor-patches/commit/350fbba10b8ea555a789a43932ced800ace823f0))
* **l10n:** keep existing app l10n packs intact, add Gmail pack only ([3375a55](https://github.com/k4z3x0r/kazexor-patches/commit/3375a55928f3d29a8f38b522e8ea6a06c560aeb8))
* **messenger,test:** fix RemoveMetaAiPatch DEX bridge & sync PatchNameOriginalityTest (812 patches) ([96cac7a](https://github.com/k4z3x0r/kazexor-patches/commit/96cac7a81798043d324de730062a690fd76de9dc))
* **messenger:** apply four patches again on 591.1.0.72.94 ([3ab9bbd](https://github.com/k4z3x0r/kazexor-patches/commit/3ab9bbd964bdce434950cd43eb42a1758ba06072))
* **netflix:** allow the player touch override when the inherited method is final ([726ea9d](https://github.com/k4z3x0r/kazexor-patches/commit/726ea9de69d736f6a69e7948bd0c8cc630d6a293)), references [#438](https://github.com/k4z3x0r/kazexor-patches/issues/438)
* **netflix:** restore libkxguard startup on Android 15+ and hook PlayerActivity gestures ([d86b674](https://github.com/k4z3x0r/kazexor-patches/commit/d86b674292785e727d628634e29cab457735285c))
* **provenance:** restore the upstream credit of five restored files ([66a648c](https://github.com/k4z3x0r/kazexor-patches/commit/66a648c70f2a494fdca74583e47a4f7647516310))
* **zalo:** add interactive OSM WebView map and auto-fallback for blank ZaloMapView in CustomLocationPicker ([72aba6a](https://github.com/k4z3x0r/kazexor-patches/commit/72aba6a9296b4e8eeedd2ca57fee738a572639af))
* **zalo:** animate chat header collapse and expand transitions ([#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)) ([4d15ce3](https://github.com/k4z3x0r/kazexor-patches/commit/4d15ce32788865c98b9abe5ab1240fc22a958305))
* **zalo:** apply Custom Location Picker and Smartwatch Call Notice again ([da7dd9c](https://github.com/k4z3x0r/kazexor-patches/commit/da7dd9ca00707ad7c34d2436e064af7df3da7d22)), closes [#430](https://github.com/k4z3x0r/kazexor-patches/issues/430)
* **zalo:** cache early app context and add fallback for ZaloEnv.appContext ([fe6bb5b](https://github.com/k4z3x0r/kazexor-patches/commit/fe6bb5b0d6bc20ae7e4d39745ac14b5f82902301))
* **zalo:** use one Aurora card for every call confirmation ([7e6ca63](https://github.com/k4z3x0r/kazexor-patches/commit/7e6ca6396593c16834dc750a285b0f3ed232ef97)), references [#440](https://github.com/k4z3x0r/kazexor-patches/issues/440)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.3/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.3/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.3/NOTICE)

## [1.166.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.166.0-dev.1...v1.166.0-dev.2) (2026-12-28)

### 🐛 Bug Fixes

* **zalo:** wire MapView lifecycle, getMapAsync, and touch handling for custom location picker ([7ee1005](https://github.com/k4z3x0r/kazexor-patches/commit/7ee1005643037bad371a284aeaaa2726f3e6acb3))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.2/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.2/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.2/NOTICE)

## [1.166.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0...v1.166.0-dev.1) (2026-12-28)

### ✨ New Features

* **photos:** implement EXIF copy restorer, NAS ping probe, and screenshot trash actions ([03e2400](https://github.com/k4z3x0r/kazexor-patches/commit/03e2400816af48db7477df4212725e17d4ef6a71))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.166.0-dev.1/NOTICE)

## [1.165.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0...v1.165.0) (2026-12-28)

### ✨ New Features

* **aurora:** move app hubs onto the shared Aurora Control Hub v7 ([31a620f](https://github.com/k4z3x0r/kazexor-patches/commit/31a620f01d9efad54506346326039845e1fad017))
* **booking:** integrate nine 71.8.1 patches with Aurora, offline labels and provenance ([cd68274](https://github.com/k4z3x0r/kazexor-patches/commit/cd682742e8c37f9470d6380d2ed737b81fe143c7))
* **capcut:** add privacy, interface and connectivity patches for 20.8.0 ([0b999e6](https://github.com/k4z3x0r/kazexor-patches/commit/0b999e60e9faddb132f6b3c2b4783a42ad7b7db9))
* **catalog:** remove CapCut support ([5a4b838](https://github.com/k4z3x0r/kazexor-patches/commit/5a4b83808c091b4030efd22fb957b3224c8bb07a))
* **locket:** add a custom accent colour and a device-only streak number ([e589e5c](https://github.com/k4z3x0r/kazexor-patches/commit/e589e5c2dab6e6188be6fe3cfca76db48cf1f8d9))
* **locket:** add back-camera start, caption extras and weather location ([dd48f9d](https://github.com/k4z3x0r/kazexor-patches/commit/dd48f9dbe17e6e4e073b5c28c9567db5f8a3d369))
* **locket:** add Fix History Reactions, Fix History Swipe Stall and Streak Silencer (86 patches) ([07d7b43](https://github.com/k4z3x0r/kazexor-patches/commit/07d7b436c0905b4244dc6ada093480a96ce6d6e6))
* **locket:** add moment auto-save and chat peek; publish nicknames and history sound ([1ddc6d6](https://github.com/k4z3x0r/kazexor-patches/commit/1ddc6d611323afe82152779653a1c50346f6eb54))
* **locket:** add private upload switch for self-only sends ([dfa801c](https://github.com/k4z3x0r/kazexor-patches/commit/dfa801c7dd7d0a3d834af1627b1e2da55e027423))
* **locket:** enable core Gold, Photo Fit, Extended Captions, Video Upload and QoL perks by default ([4fec64e](https://github.com/k4z3x0r/kazexor-patches/commit/4fec64e749231eb11d1954a788fad5a5491bacf7))
* **locket:** expose 64 granular controls to reach 150 Locket patches ([fe81844](https://github.com/k4z3x0r/kazexor-patches/commit/fe81844700f3475efbb3b6b15823342109e7355a))
* **locket:** integrate build 688 camera, History, chat and widget controls in Aurora v7 ([91cb090](https://github.com/k4z3x0r/kazexor-patches/commit/91cb090b2a6996bdb1bf86a8520426e6ed43605b))
* **locket:** port photo fit, extended captions and deleted moments guard to dev (62 patches) ([90d75aa](https://github.com/k4z3x0r/kazexor-patches/commit/90d75aa7e5b0d31cae7b8629af0da09446987b44))
* **locket:** publish receipt, sound and nickname hooks; wire recall and email ([fc1cce3](https://github.com/k4z3x0r/kazexor-patches/commit/fc1cce3c771f767e3ee5a2b74bba90dcbefec832))
* **locket:** report failed sends and allow still Motion Photo imports ([24dd152](https://github.com/k4z3x0r/kazexor-patches/commit/24dd1527abf0f32a3fcc9e5d5539446d6c54f667))
* **locket:** send a held-back view report on request while Ghost Mode is on ([e548c00](https://github.com/k4z3x0r/kazexor-patches/commit/e548c00bc895882d5dd6fd9e11ab6cd2ee60ddfe))
* **locket:** send library videos and Motion Photos ([0a36811](https://github.com/k4z3x0r/kazexor-patches/commit/0a36811299ba5019cc5053263b2efbd4519f8a31))
* **messenger:** show unsent message text and lock chats ([c25a732](https://github.com/k4z3x0r/kazexor-patches/commit/c25a732ce46500c3901a2ed6cec29da5bc1358d6))
* **photos:** add Backup Doctor to list unbacked files and retry failures ([0b744a9](https://github.com/k4z3x0r/kazexor-patches/commit/0b744a975c971ff082250c66053a9cc7835d3d35))
* **photos:** add Quota Hogs to list the cloud items that use account storage ([be36b26](https://github.com/k4z3x0r/kazexor-patches/commit/be36b2671cbb509315261c414a177aef0c849f89))
* **photos:** open a Quota Hogs item in Photos, with a warning before deleting ([8be797c](https://github.com/k4z3x0r/kazexor-patches/commit/8be797c59e200772e3c7d2e6dd2de572c78a5c09))
* **photos:** stability fixes, safer media rewrites and flag snapshots ([175145a](https://github.com/k4z3x0r/kazexor-patches/commit/175145ad045fabd0acd3200d0d3f67537c4e7dc5))
* **tooling:** audit release metadata and verify Morphe host hook coverage ([8beb267](https://github.com/k4z3x0r/kazexor-patches/commit/8beb2679a642028a4ffa70db4e41c0cf7518da3c))
* **zalo:** add custom location picker, @GIF default, notif grouping, inbox typing & smartwatch call guard ([a367e61](https://github.com/k4z3x0r/kazexor-patches/commit/a367e61645b795a7c795de898a535ade9ddfe77c))
* **zalo:** add opt-in per-chat AI replies to Smart Auto-Reply ([5be01d4](https://github.com/k4z3x0r/kazexor-patches/commit/5be01d4861e91062e32a9a7280a357132e9b6985))
* **zalo:** arrange composer buttons and play the dust effect on recalled messages ([ae8b644](https://github.com/k4z3x0r/kazexor-patches/commit/ae8b64465aad3dd1890274e89f2cab84f0fc1b8d))
* **zalo:** fold chat header buttons into one menu with a fold-back delay ([44c07b8](https://github.com/k4z3x0r/kazexor-patches/commit/44c07b8907c70f3193c684c933e2daf1397f4fa2)), references [#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)
* **zalo:** hide biometric-locked chats from the Share and Forward sheet ([0e80b22](https://github.com/k4z3x0r/kazexor-patches/commit/0e80b227033709364c61b495b7180ad6e7311f61))
* **zalo:** notify about new friend requests ([e47b705](https://github.com/k4z3x0r/kazexor-patches/commit/e47b705e18423b73913db33ddc91cce3a1d12fcd))
* **zalo:** send any point from the OSM map as a chat location ([455fe90](https://github.com/k4z3x0r/kazexor-patches/commit/455fe9091bab375e7e4f9cc64cb6e377111ab653))

### 🐛 Bug Fixes

* **aurora:** stop half-translated labels and translate the shared hub chrome ([98fd577](https://github.com/k4z3x0r/kazexor-patches/commit/98fd57730f40ae9fa622153f148d3ed9704d7289))
* **aurora:** translate app settings strings into 23 more languages ([b40a0d5](https://github.com/k4z3x0r/kazexor-patches/commit/b40a0d598d172bd9eae5f4c07ae2e2036085f83c))
* **aurora:** translate missing feature names and descriptions into id, ko, ja and zh-cn ([1b69907](https://github.com/k4z3x0r/kazexor-patches/commit/1b69907fbc9ce5833f62590ef424bed69eada6cd))
* **booking:** synchronize version watcher and portfolio test with nine declarations ([8a0c090](https://github.com/k4z3x0r/kazexor-patches/commit/8a0c090ad81ee964a5d38e05599d2230e378d03b))
* **capcut:** state device-test limits in two patch descriptions ([fa99956](https://github.com/k4z3x0r/kazexor-patches/commit/fa9995619932c52c4ae4ea599895510347b34000))
* **l10n:** join surrogate pairs and drop lone halves before writing packs ([3000e9c](https://github.com/k4z3x0r/kazexor-patches/commit/3000e9c3ce9d0e882d4e9da2b3de5c341fadea9d))
* **locket:** cache reaction lookups and align the portfolio test with 81 patches ([3a7467b](https://github.com/k4z3x0r/kazexor-patches/commit/3a7467be780b7658b43ebd5603a0d771e80b44b3))
* **locket:** describe Ghost Mode as it works; record Netflix clone startup finding ([c5dd72b](https://github.com/k4z3x0r/kazexor-patches/commit/c5dd72bdf81eabcebde2f40a14b7a5871fba6639))
* **locket:** exclude PRIVATE_UPLOAD and pocket locks from Enable All ([ac9f028](https://github.com/k4z3x0r/kazexor-patches/commit/ac9f02820c98ace603b11216a6264460c391fad2))
* **locket:** guard the camera model constructor hook ([4997c82](https://github.com/k4z3x0r/kazexor-patches/commit/4997c82a98ed899373c015ececb77eb2b481ba86))
* **locket:** raise video recording/upload limit to 60s and disable viewfinder drawer by default ([f5156c1](https://github.com/k4z3x0r/kazexor-patches/commit/f5156c10ab3d3d7f1ca7fbf004f12c57d1c707ee))
* **locket:** support B-frame reordered samples in LocketVideoTrim ([5250187](https://github.com/k4z3x0r/kazexor-patches/commit/52501871602a3d00871ee6fb1625a3a3a08ef56c))
* **locket:** unlock Gold status/fields, return FileProvider content URI in PhotoFit, and disable noisy touch/overlay defaults ([da1ff96](https://github.com/k4z3x0r/kazexor-patches/commit/da1ff9619d323b694efb29e4c5a1f7879cc3d394))
* **locket:** wire Gold entitlement and star badge hooks for 688 ([d1e028e](https://github.com/k4z3x0r/kazexor-patches/commit/d1e028e7757b523eb40c1ceae3325a3d7d94b301))
* **messenger:** refuse row getters that overwrite their parameters ([2e511ec](https://github.com/k4z3x0r/kazexor-patches/commit/2e511ecd12611c70b426f0ac311afcccbf849c48))
* **netflix:** isolate Android 15 startup, clone permissions and Aurora player controls ([98f7b1b](https://github.com/k4z3x0r/kazexor-patches/commit/98f7b1b3131f53604b2069c88056af0f8ce57fbe))
* **netflix:** press renamed skip click and read XOM code before hooking ([cb6daa7](https://github.com/k4z3x0r/kazexor-patches/commit/cb6daa76ba65fb8fb43746200cc79d8654127d9b)), references [#420](https://github.com/k4z3x0r/kazexor-patches/issues/420) [#413](https://github.com/k4z3x0r/kazexor-patches/issues/413)
* **photos:** isolate clean shares, stream authenticated vault records and default to MicroG-RE 8 ([f29503e](https://github.com/k4z3x0r/kazexor-patches/commit/f29503e980569874aeb8572d94df69b1db034da6))
* **photos:** name the account in the Quota Hogs link so Photos opens the item ([b7ae4c8](https://github.com/k4z3x0r/kazexor-patches/commit/b7ae4c835cfefd25c285b8a9d5caa91c6c98f75c))
* **photos:** open Quota Hogs items by their cloud key, not the local placeholder ([119556f](https://github.com/k4z3x0r/kazexor-patches/commit/119556f45f9b08cf540a3907cefd160c4e17a128))
* **photos:** show one close button, real unbacked total and a backup-off hint in Backup Doctor ([5cdcd38](https://github.com/k4z3x0r/kazexor-patches/commit/5cdcd388f7b70cc17d7f123a2a9ee04e4ef6c77f))
* **photos:** stop USB scan writing .nomedia, scrub HEIC, classify DCIM by path ([875096d](https://github.com/k4z3x0r/kazexor-patches/commit/875096daf29937304114e2bd31f38f3239f4b5ee))
* **release:** sync catalog, counts and contract hashes for the 88-patch Zalo catalog ([e3d4b5e](https://github.com/k4z3x0r/kazexor-patches/commit/e3d4b5e4cd017703972de0f540ce2ac22f7d6e7f))
* **release:** sync SSOT totalPatches (409) and Locket anchor contract digest ([bb2e819](https://github.com/k4z3x0r/kazexor-patches/commit/bb2e819d9f376e77c2af3fc85ad1c431996b7b6a))
* **zalo:** alert on unfriends while Zalo runs and read friends on 26.12.01 ([60256f2](https://github.com/k4z3x0r/kazexor-patches/commit/60256f29ca4314c016f54605445625fb0cfe8828))
* **zalo:** distinguish the peer name formatter from two r1 status helpers ([ea589dc](https://github.com/k4z3x0r/kazexor-patches/commit/ea589dcd90806ce7e1e69ad2a4f2c3d29bd3d595))
* **zalo:** hide server-driven zStyle entries on the Personal tab and profile ([1e4bde5](https://github.com/k4z3x0r/kazexor-patches/commit/1e4bde5739414d02fc31f3ac9af0537da9ac7f63)), references [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401)
* **zalo:** hide the zStyle avatar decor button on the own profile header ([99dbfe2](https://github.com/k4z3x0r/kazexor-patches/commit/99dbfe2c695092d3d11b3be03092e4c61439adb4)), references [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401)
* **zalo:** hook the location picker safely and refresh source anchors ([1cf094e](https://github.com/k4z3x0r/kazexor-patches/commit/1cf094e527219ff0ff7d1627600ef06046316cdc))
* **zalo:** hook the Mini Chat visibility toggle on 26.12.02 ([0120d39](https://github.com/k4z3x0r/kazexor-patches/commit/0120d39fabe549c02d80abd6992a2706b2b0ad14))
* **zalo:** keep the overflow button, drop the menu red dot, let chat tags work without filter tabs ([4d91b3d](https://github.com/k4z3x0r/kazexor-patches/commit/4d91b3dbedb0c809770d8491bc114494a5aaebb4)), references [#414](https://github.com/k4z3x0r/kazexor-patches/issues/414) [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401) [#404](https://github.com/k4z3x0r/kazexor-patches/issues/404)
* **zalo:** keep the Personal tab header below the floating search pill ([fb48703](https://github.com/k4z3x0r/kazexor-patches/commit/fb48703b907b8dd373a7d8735771dd485afa5d5e))
* **zalo:** rebind call recording send and auto mute on 26.12.02 ([ac7f13d](https://github.com/k4z3x0r/kazexor-patches/commit/ac7f13d7738484dcebc4c9f2377f47c5a65fa3ff))
* **zalo:** register the new zStyle filters with their patch ([3778427](https://github.com/k4z3x0r/kazexor-patches/commit/3778427dd28f76d68020cb41084a532155588685)), references [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401)
* **zalo:** replace CustomLocationBridge bodies safely without IndexOutOfBoundsException ([284e3e1](https://github.com/k4z3x0r/kazexor-patches/commit/284e3e12ced6e871ba87c2b47912f924dd4c1364))
* **zalo:** report unfriends that were silently dropped or late ([b6c7f19](https://github.com/k4z3x0r/kazexor-patches/commit/b6c7f19f0c4b0ca5600926f307cae8e8b4eeb16f))
* **zalo:** resolve r1 call and chat hooks structurally, unify Aurora and select MicroG at runtime ([671b5ae](https://github.com/k4z3x0r/kazexor-patches/commit/671b5ae63e9697866bd7ac0de701d8cc49cd2238))
* **zalo:** skip the Maps SDK credential patch when no key is supplied ([4ba18ac](https://github.com/k4z3x0r/kazexor-patches/commit/4ba18acf6e84dd456d65e2c055a60fad7b424d5d))
* **zalo:** stop inbox typing hook replacing chat names with ids ([6205ed5](https://github.com/k4z3x0r/kazexor-patches/commit/6205ed5834b497c5b13425ccaef6d374c09ac21b)), references [#429](https://github.com/k4z3x0r/kazexor-patches/issues/429) [#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)


### Tiếng Việt

* **catalog:** Gỡ toàn bộ 15 bản vá CapCut khỏi KazeXor.
* **zalo:** Báo lên thanh thông báo khi có người gửi lời mời kết bạn (bật trong cài đặt)
* **zalo:** Gửi vị trí bất kỳ: chọn điểm trên bản đồ OSM rồi bấm Gửi trong chat
* **zalo:** Ảnh đại diện ở tab Cá nhân không còn bị thanh tìm kiếm che
* **zalo:** Lịch sử xóa kết bạn chạy được trên 26.12.01 và báo ngay khi Zalo đang mở, không cần vào cài đặt
* **zalo:** Chọn bản vá Maps SDK mà không nhập key không còn làm hỏng cả lần vá

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0/NOTICE)

## [1.165.0-dev.30](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.29...v1.165.0-dev.30) (2026-12-28)

### ✨ New Features

* **photos:** stability fixes, safer media rewrites and flag snapshots ([175145a](https://github.com/k4z3x0r/kazexor-patches/commit/175145ad045fabd0acd3200d0d3f67537c4e7dc5))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.30/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.30/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.30/NOTICE)

## [1.165.0-dev.29](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.28...v1.165.0-dev.29) (2026-12-28)

### ✨ New Features

* **catalog:** remove CapCut support ([5a4b838](https://github.com/k4z3x0r/kazexor-patches/commit/5a4b83808c091b4030efd22fb957b3224c8bb07a))


### Tiếng Việt

* **catalog:** Gỡ toàn bộ 15 bản vá CapCut khỏi KazeXor.

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.29/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.29/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.29/NOTICE)

## [1.165.0-dev.28](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.27...v1.165.0-dev.28) (2026-12-28)

### ✨ New Features

* **zalo:** fold chat header buttons into one menu with a fold-back delay ([44c07b8](https://github.com/k4z3x0r/kazexor-patches/commit/44c07b8907c70f3193c684c933e2daf1397f4fa2)), references [#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.28/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.28/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.28/NOTICE)

## [1.165.0-dev.27](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.26...v1.165.0-dev.27) (2026-12-27)

### 🐛 Bug Fixes

* **locket:** raise video recording/upload limit to 60s and disable viewfinder drawer by default ([f5156c1](https://github.com/k4z3x0r/kazexor-patches/commit/f5156c10ab3d3d7f1ca7fbf004f12c57d1c707ee))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.27/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.27/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.27/NOTICE)

## [1.165.0-dev.26](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.25...v1.165.0-dev.26) (2026-12-27)

### 🐛 Bug Fixes

* **locket:** support B-frame reordered samples in LocketVideoTrim ([5250187](https://github.com/k4z3x0r/kazexor-patches/commit/52501871602a3d00871ee6fb1625a3a3a08ef56c))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.26/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.26/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.26/NOTICE)

## [1.165.0-dev.25](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.24...v1.165.0-dev.25) (2026-12-27)

### 🐛 Bug Fixes

* **locket:** exclude PRIVATE_UPLOAD and pocket locks from Enable All ([ac9f028](https://github.com/k4z3x0r/kazexor-patches/commit/ac9f02820c98ace603b11216a6264460c391fad2))
* **zalo:** hide the zStyle avatar decor button on the own profile header ([99dbfe2](https://github.com/k4z3x0r/kazexor-patches/commit/99dbfe2c695092d3d11b3be03092e4c61439adb4)), references [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.25/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.25/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.25/NOTICE)

## [1.165.0-dev.24](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.23...v1.165.0-dev.24) (2026-12-27)

### 🐛 Bug Fixes

* **locket:** unlock Gold status/fields, return FileProvider content URI in PhotoFit, and disable noisy touch/overlay defaults ([da1ff96](https://github.com/k4z3x0r/kazexor-patches/commit/da1ff9619d323b694efb29e4c5a1f7879cc3d394))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.24/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.24/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.24/NOTICE)

## [1.165.0-dev.23](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.22...v1.165.0-dev.23) (2026-12-27)

### 🐛 Bug Fixes

* **zalo:** stop inbox typing hook replacing chat names with ids ([6205ed5](https://github.com/k4z3x0r/kazexor-patches/commit/6205ed5834b497c5b13425ccaef6d374c09ac21b)), references [#429](https://github.com/k4z3x0r/kazexor-patches/issues/429) [#414](https://github.com/k4z3x0r/kazexor-patches/issues/414)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.23/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.23/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.23/NOTICE)

## [1.165.0-dev.22](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.21...v1.165.0-dev.22) (2026-12-27)

### ✨ New Features

* **locket:** add Fix History Reactions, Fix History Swipe Stall and Streak Silencer (86 patches) ([07d7b43](https://github.com/k4z3x0r/kazexor-patches/commit/07d7b436c0905b4244dc6ada093480a96ce6d6e6))
* **locket:** expose 64 granular controls to reach 150 Locket patches ([fe81844](https://github.com/k4z3x0r/kazexor-patches/commit/fe81844700f3475efbb3b6b15823342109e7355a))

### 🐛 Bug Fixes

* **release:** sync SSOT totalPatches (409) and Locket anchor contract digest ([bb2e819](https://github.com/k4z3x0r/kazexor-patches/commit/bb2e819d9f376e77c2af3fc85ad1c431996b7b6a))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.22/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.22/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.22/NOTICE)

## [1.165.0-dev.21](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.20...v1.165.0-dev.21) (2026-12-27)

### ✨ New Features

* **zalo:** arrange composer buttons and play the dust effect on recalled messages ([ae8b644](https://github.com/k4z3x0r/kazexor-patches/commit/ae8b64465aad3dd1890274e89f2cab84f0fc1b8d))

### 🐛 Bug Fixes

* **zalo:** replace CustomLocationBridge bodies safely without IndexOutOfBoundsException ([284e3e1](https://github.com/k4z3x0r/kazexor-patches/commit/284e3e12ced6e871ba87c2b47912f924dd4c1364))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.21/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.21/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.21/NOTICE)

## [1.165.0-dev.20](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.19...v1.165.0-dev.20) (2026-12-27)

### ✨ New Features

* **locket:** enable core Gold, Photo Fit, Extended Captions, Video Upload and QoL perks by default ([4fec64e](https://github.com/k4z3x0r/kazexor-patches/commit/4fec64e749231eb11d1954a788fad5a5491bacf7))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.20/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.20/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.20/NOTICE)

## [1.165.0-dev.19](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.18...v1.165.0-dev.19) (2026-12-27)

### ✨ New Features

* **locket:** add a custom accent colour and a device-only streak number ([e589e5c](https://github.com/k4z3x0r/kazexor-patches/commit/e589e5c2dab6e6188be6fe3cfca76db48cf1f8d9))
* **zalo:** add custom location picker, @GIF default, notif grouping, inbox typing & smartwatch call guard ([a367e61](https://github.com/k4z3x0r/kazexor-patches/commit/a367e61645b795a7c795de898a535ade9ddfe77c))
* **zalo:** hide biometric-locked chats from the Share and Forward sheet ([0e80b22](https://github.com/k4z3x0r/kazexor-patches/commit/0e80b227033709364c61b495b7180ad6e7311f61))

### 🐛 Bug Fixes

* **release:** sync catalog, counts and contract hashes for the 88-patch Zalo catalog ([e3d4b5e](https://github.com/k4z3x0r/kazexor-patches/commit/e3d4b5e4cd017703972de0f540ce2ac22f7d6e7f))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.19/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.19/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.19/NOTICE)

## [1.165.0-dev.18](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.17...v1.165.0-dev.18) (2026-12-27)

### ✨ New Features

* **zalo:** notify about new friend requests ([e47b705](https://github.com/k4z3x0r/kazexor-patches/commit/e47b705e18423b73913db33ddc91cce3a1d12fcd))
* **zalo:** send any point from the OSM map as a chat location ([455fe90](https://github.com/k4z3x0r/kazexor-patches/commit/455fe9091bab375e7e4f9cc64cb6e377111ab653))

### 🐛 Bug Fixes

* **zalo:** hook the location picker safely and refresh source anchors ([1cf094e](https://github.com/k4z3x0r/kazexor-patches/commit/1cf094e527219ff0ff7d1627600ef06046316cdc))


### Tiếng Việt

* **zalo:** Báo lên thanh thông báo khi có người gửi lời mời kết bạn (bật trong cài đặt)
* **zalo:** Gửi vị trí bất kỳ: chọn điểm trên bản đồ OSM rồi bấm Gửi trong chat

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.18/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.18/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.18/NOTICE)

## [1.165.0-dev.17](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.16...v1.165.0-dev.17) (2026-12-27)

### ✨ New Features

* **locket:** integrate build 688 camera, History, chat and widget controls in Aurora v7 ([91cb090](https://github.com/k4z3x0r/kazexor-patches/commit/91cb090b2a6996bdb1bf86a8520426e6ed43605b))

### 🐛 Bug Fixes

* **locket:** cache reaction lookups and align the portfolio test with 81 patches ([3a7467b](https://github.com/k4z3x0r/kazexor-patches/commit/3a7467be780b7658b43ebd5603a0d771e80b44b3))
* **zalo:** alert on unfriends while Zalo runs and read friends on 26.12.01 ([60256f2](https://github.com/k4z3x0r/kazexor-patches/commit/60256f29ca4314c016f54605445625fb0cfe8828))
* **zalo:** distinguish the peer name formatter from two r1 status helpers ([ea589dc](https://github.com/k4z3x0r/kazexor-patches/commit/ea589dcd90806ce7e1e69ad2a4f2c3d29bd3d595))
* **zalo:** keep the Personal tab header below the floating search pill ([fb48703](https://github.com/k4z3x0r/kazexor-patches/commit/fb48703b907b8dd373a7d8735771dd485afa5d5e))
* **zalo:** skip the Maps SDK credential patch when no key is supplied ([4ba18ac](https://github.com/k4z3x0r/kazexor-patches/commit/4ba18acf6e84dd456d65e2c055a60fad7b424d5d))


### Tiếng Việt

* **zalo:** Ảnh đại diện ở tab Cá nhân không còn bị thanh tìm kiếm che
* **zalo:** Lịch sử xóa kết bạn chạy được trên 26.12.01 và báo ngay khi Zalo đang mở, không cần vào cài đặt
* **zalo:** Chọn bản vá Maps SDK mà không nhập key không còn làm hỏng cả lần vá

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.17/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.17/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.17/NOTICE)

## [1.165.0-dev.16](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.15...v1.165.0-dev.16) (2026-12-27)

### ✨ New Features

* **tooling:** audit release metadata and verify Morphe host hook coverage ([8beb267](https://github.com/k4z3x0r/kazexor-patches/commit/8beb2679a642028a4ffa70db4e41c0cf7518da3c))

### 🐛 Bug Fixes

* **zalo:** resolve r1 call and chat hooks structurally, unify Aurora and select MicroG at runtime ([671b5ae](https://github.com/k4z3x0r/kazexor-patches/commit/671b5ae63e9697866bd7ac0de701d8cc49cd2238))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.16/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.16/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.16/NOTICE)

## [1.165.0-dev.15](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.14...v1.165.0-dev.15) (2026-12-27)

### ✨ New Features

* **booking:** integrate nine 71.8.1 patches with Aurora, offline labels and provenance ([cd68274](https://github.com/k4z3x0r/kazexor-patches/commit/cd682742e8c37f9470d6380d2ed737b81fe143c7))

### 🐛 Bug Fixes

* **booking:** synchronize version watcher and portfolio test with nine declarations ([8a0c090](https://github.com/k4z3x0r/kazexor-patches/commit/8a0c090ad81ee964a5d38e05599d2230e378d03b))
* **netflix:** isolate Android 15 startup, clone permissions and Aurora player controls ([98f7b1b](https://github.com/k4z3x0r/kazexor-patches/commit/98f7b1b3131f53604b2069c88056af0f8ce57fbe))
* **photos:** isolate clean shares, stream authenticated vault records and default to MicroG-RE 8 ([f29503e](https://github.com/k4z3x0r/kazexor-patches/commit/f29503e980569874aeb8572d94df69b1db034da6))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.15/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.15/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.15/NOTICE)

## [1.165.0-dev.14](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.13...v1.165.0-dev.14) (2026-12-27)

### 🐛 Bug Fixes

* **aurora:** translate app settings strings into 23 more languages ([b40a0d5](https://github.com/k4z3x0r/kazexor-patches/commit/b40a0d598d172bd9eae5f4c07ae2e2036085f83c))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.14/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.14/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.14/NOTICE)

## [1.165.0-dev.13](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.12...v1.165.0-dev.13) (2026-12-27)

### 🐛 Bug Fixes

* **zalo:** hook the Mini Chat visibility toggle on 26.12.02 ([0120d39](https://github.com/k4z3x0r/kazexor-patches/commit/0120d39fabe549c02d80abd6992a2706b2b0ad14))
* **zalo:** rebind call recording send and auto mute on 26.12.02 ([ac7f13d](https://github.com/k4z3x0r/kazexor-patches/commit/ac7f13d7738484dcebc4c9f2377f47c5a65fa3ff))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.13/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.13/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.13/NOTICE)

## [1.165.0-dev.12](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.11...v1.165.0-dev.12) (2026-12-27)

### ✨ New Features

* **locket:** report failed sends and allow still Motion Photo imports ([24dd152](https://github.com/k4z3x0r/kazexor-patches/commit/24dd1527abf0f32a3fcc9e5d5539446d6c54f667))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.12/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.12/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.12/NOTICE)

## [1.165.0-dev.11](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.10...v1.165.0-dev.11) (2026-12-27)

### ✨ New Features

* **locket:** add back-camera start, caption extras and weather location ([dd48f9d](https://github.com/k4z3x0r/kazexor-patches/commit/dd48f9dbe17e6e4e073b5c28c9567db5f8a3d369))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.11/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.11/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.11/NOTICE)

## [1.165.0-dev.10](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.9...v1.165.0-dev.10) (2026-12-27)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.10/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.10/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.10/NOTICE)

## [1.165.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.8...v1.165.0-dev.9) (2026-12-27)

### ✨ New Features

* **locket:** add private upload switch for self-only sends ([dfa801c](https://github.com/k4z3x0r/kazexor-patches/commit/dfa801c7dd7d0a3d834af1627b1e2da55e027423))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.9/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.9/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.9/NOTICE)

## [1.165.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.7...v1.165.0-dev.8) (2026-12-27)

### ✨ New Features

* **messenger:** show unsent message text and lock chats ([c25a732](https://github.com/k4z3x0r/kazexor-patches/commit/c25a732ce46500c3901a2ed6cec29da5bc1358d6))

### 🐛 Bug Fixes

* **messenger:** refuse row getters that overwrite their parameters ([2e511ec](https://github.com/k4z3x0r/kazexor-patches/commit/2e511ecd12611c70b426f0ac311afcccbf849c48))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.8/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.8/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.8/NOTICE)

## [1.165.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.6...v1.165.0-dev.7) (2026-12-27)

### 🐛 Bug Fixes

* **zalo:** report unfriends that were silently dropped or late ([b6c7f19](https://github.com/k4z3x0r/kazexor-patches/commit/b6c7f19f0c4b0ca5600926f307cae8e8b4eeb16f))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.7/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.7/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.7/NOTICE)

## [1.165.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.5...v1.165.0-dev.6) (2026-12-27)

### ✨ New Features

* **locket:** send library videos and Motion Photos ([0a36811](https://github.com/k4z3x0r/kazexor-patches/commit/0a36811299ba5019cc5053263b2efbd4519f8a31))
* **photos:** open a Quota Hogs item in Photos, with a warning before deleting ([8be797c](https://github.com/k4z3x0r/kazexor-patches/commit/8be797c59e200772e3c7d2e6dd2de572c78a5c09))

### 🐛 Bug Fixes

* **locket:** guard the camera model constructor hook ([4997c82](https://github.com/k4z3x0r/kazexor-patches/commit/4997c82a98ed899373c015ececb77eb2b481ba86))
* **photos:** name the account in the Quota Hogs link so Photos opens the item ([b7ae4c8](https://github.com/k4z3x0r/kazexor-patches/commit/b7ae4c835cfefd25c285b8a9d5caa91c6c98f75c))
* **photos:** open Quota Hogs items by their cloud key, not the local placeholder ([119556f](https://github.com/k4z3x0r/kazexor-patches/commit/119556f45f9b08cf540a3907cefd160c4e17a128))
* **zalo:** hide server-driven zStyle entries on the Personal tab and profile ([1e4bde5](https://github.com/k4z3x0r/kazexor-patches/commit/1e4bde5739414d02fc31f3ac9af0537da9ac7f63)), references [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401)
* **zalo:** register the new zStyle filters with their patch ([3778427](https://github.com/k4z3x0r/kazexor-patches/commit/3778427dd28f76d68020cb41084a532155588685)), references [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.6/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.6/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.6/NOTICE)

## [1.165.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.4...v1.165.0-dev.5) (2026-12-27)

### 🐛 Bug Fixes

* **aurora:** translate missing feature names and descriptions into id, ko, ja and zh-cn ([1b69907](https://github.com/k4z3x0r/kazexor-patches/commit/1b69907fbc9ce5833f62590ef424bed69eada6cd))
* **netflix:** press renamed skip click and read XOM code before hooking ([cb6daa7](https://github.com/k4z3x0r/kazexor-patches/commit/cb6daa76ba65fb8fb43746200cc79d8654127d9b)), references [#420](https://github.com/k4z3x0r/kazexor-patches/issues/420) [#413](https://github.com/k4z3x0r/kazexor-patches/issues/413)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.5/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.5/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.5/NOTICE)

## [1.165.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.3...v1.165.0-dev.4) (2026-12-27)

### ✨ New Features

* **locket:** send a held-back view report on request while Ghost Mode is on ([e548c00](https://github.com/k4z3x0r/kazexor-patches/commit/e548c00bc895882d5dd6fd9e11ab6cd2ee60ddfe))

### 🐛 Bug Fixes

* **l10n:** join surrogate pairs and drop lone halves before writing packs ([3000e9c](https://github.com/k4z3x0r/kazexor-patches/commit/3000e9c3ce9d0e882d4e9da2b3de5c341fadea9d))
* **locket:** describe Ghost Mode as it works; record Netflix clone startup finding ([c5dd72b](https://github.com/k4z3x0r/kazexor-patches/commit/c5dd72bdf81eabcebde2f40a14b7a5871fba6639))
* **zalo:** keep the overflow button, drop the menu red dot, let chat tags work without filter tabs ([4d91b3d](https://github.com/k4z3x0r/kazexor-patches/commit/4d91b3dbedb0c809770d8491bc114494a5aaebb4)), references [#414](https://github.com/k4z3x0r/kazexor-patches/issues/414) [#401](https://github.com/k4z3x0r/kazexor-patches/issues/401) [#404](https://github.com/k4z3x0r/kazexor-patches/issues/404)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.4/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.4/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.4/NOTICE)

## [1.165.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.2...v1.165.0-dev.3) (2026-12-26)

### ✨ New Features

* **locket:** add moment auto-save and chat peek; publish nicknames and history sound ([1ddc6d6](https://github.com/k4z3x0r/kazexor-patches/commit/1ddc6d611323afe82152779653a1c50346f6eb54))
* **locket:** publish receipt, sound and nickname hooks; wire recall and email ([fc1cce3](https://github.com/k4z3x0r/kazexor-patches/commit/fc1cce3c771f767e3ee5a2b74bba90dcbefec832))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.3/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.3/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.3/NOTICE)

## [1.165.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.165.0-dev.1...v1.165.0-dev.2) (2026-12-26)

### ✨ New Features

* **locket:** port photo fit, extended captions and deleted moments guard to dev (62 patches) ([90d75aa](https://github.com/k4z3x0r/kazexor-patches/commit/90d75aa7e5b0d31cae7b8629af0da09446987b44))

### 🐛 Bug Fixes

* **locket:** wire Gold entitlement and star badge hooks for 688 ([d1e028e](https://github.com/k4z3x0r/kazexor-patches/commit/d1e028e7757b523eb40c1ceae3325a3d7d94b301))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.2/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.2/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.2/NOTICE)

## [1.165.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0...v1.165.0-dev.1) (2026-12-26)

### ✨ New Features

* **aurora:** move app hubs onto the shared Aurora Control Hub v7 ([31a620f](https://github.com/k4z3x0r/kazexor-patches/commit/31a620f01d9efad54506346326039845e1fad017))
* **capcut:** add privacy, interface and connectivity patches for 20.8.0 ([0b999e6](https://github.com/k4z3x0r/kazexor-patches/commit/0b999e60e9faddb132f6b3c2b4783a42ad7b7db9))
* **photos:** add Backup Doctor to list unbacked files and retry failures ([0b744a9](https://github.com/k4z3x0r/kazexor-patches/commit/0b744a975c971ff082250c66053a9cc7835d3d35))
* **photos:** add Quota Hogs to list the cloud items that use account storage ([be36b26](https://github.com/k4z3x0r/kazexor-patches/commit/be36b2671cbb509315261c414a177aef0c849f89))
* **zalo:** add opt-in per-chat AI replies to Smart Auto-Reply ([5be01d4](https://github.com/k4z3x0r/kazexor-patches/commit/5be01d4861e91062e32a9a7280a357132e9b6985))

### 🐛 Bug Fixes

* **aurora:** stop half-translated labels and translate the shared hub chrome ([98fd577](https://github.com/k4z3x0r/kazexor-patches/commit/98fd57730f40ae9fa622153f148d3ed9704d7289))
* **capcut:** state device-test limits in two patch descriptions ([fa99956](https://github.com/k4z3x0r/kazexor-patches/commit/fa9995619932c52c4ae4ea599895510347b34000))
* **photos:** show one close button, real unbacked total and a backup-off hint in Backup Doctor ([5cdcd38](https://github.com/k4z3x0r/kazexor-patches/commit/5cdcd388f7b70cc17d7f123a2a9ee04e4ef6c77f))
* **photos:** stop USB scan writing .nomedia, scrub HEIC, classify DCIM by path ([875096d](https://github.com/k4z3x0r/kazexor-patches/commit/875096daf29937304114e2bd31f38f3239f4b5ee))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.165.0-dev.1/NOTICE)

## [1.164.0-dev.31](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.30...v1.164.0-dev.31) (2026-12-26)

### ✨ New Features

* **zalo:** add opt-in per-chat AI replies to Smart Auto-Reply ([5be01d4](https://github.com/k4z3x0r/kazexor-patches/commit/5be01d4861e91062e32a9a7280a357132e9b6985))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.31/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.31/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.31/NOTICE)

## [1.164.0-dev.30](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.29...v1.164.0-dev.30) (2026-12-26)

### ✨ New Features

* **photos:** add Quota Hogs to list the cloud items that use account storage ([be36b26](https://github.com/k4z3x0r/kazexor-patches/commit/be36b2671cbb509315261c414a177aef0c849f89))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.30/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.30/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.30/NOTICE)

## [1.164.0-dev.29](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.28...v1.164.0-dev.29) (2026-12-26)

### 🐛 Bug Fixes

* **aurora:** stop half-translated labels and translate the shared hub chrome ([98fd577](https://github.com/k4z3x0r/kazexor-patches/commit/98fd57730f40ae9fa622153f148d3ed9704d7289))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.29/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.29/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.29/NOTICE)

## [1.164.0-dev.28](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.27...v1.164.0-dev.28) (2026-12-26)

### ✨ New Features

* **aurora:** move app hubs onto the shared Aurora Control Hub v7 ([31a620f](https://github.com/k4z3x0r/kazexor-patches/commit/31a620f01d9efad54506346326039845e1fad017))
* **capcut:** add privacy, interface and connectivity patches for 20.8.0 ([0b999e6](https://github.com/k4z3x0r/kazexor-patches/commit/0b999e60e9faddb132f6b3c2b4783a42ad7b7db9))
* **photos:** add Backup Doctor to list unbacked files and retry failures ([0b744a9](https://github.com/k4z3x0r/kazexor-patches/commit/0b744a975c971ff082250c66053a9cc7835d3d35))

### 🐛 Bug Fixes

* **capcut:** state device-test limits in two patch descriptions ([fa99956](https://github.com/k4z3x0r/kazexor-patches/commit/fa9995619932c52c4ae4ea599895510347b34000))
* **photos:** show one close button, real unbacked total and a backup-off hint in Backup Doctor ([5cdcd38](https://github.com/k4z3x0r/kazexor-patches/commit/5cdcd388f7b70cc17d7f123a2a9ee04e4ef6c77f))
* **photos:** stop USB scan writing .nomedia, scrub HEIC, classify DCIM by path ([875096d](https://github.com/k4z3x0r/kazexor-patches/commit/875096daf29937304114e2bd31f38f3239f4b5ee))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.28/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.28/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.28/NOTICE)

## [1.164.0-dev.27](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.26...v1.164.0-dev.27) (2026-12-26)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.27/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.27/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.27/NOTICE)

## [1.164.0-dev.26](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.25...v1.164.0-dev.26) (2026-12-26)

### ✨ New Features

* **zalo:** raise the account switch limit from 3 to 10 ([b75a742](https://github.com/k4z3x0r/kazexor-patches/commit/b75a7426415ebd13176b482bb92cf9b8cad413ce))


### Tiếng Việt

* **zalo:** Nâng giới hạn chuyển tài khoản Zalo từ 3 lên 10

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.26/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.26/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.26/NOTICE)

## [1.164.0-dev.25](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.24...v1.164.0-dev.25) (2026-12-26)

### ✨ New Features

* **messenger:** add 60 opt-in patches for Messenger 591.1.0.72.94 ([4c4d2c0](https://github.com/k4z3x0r/kazexor-patches/commit/4c4d2c09bc41161cf3cd2c81c3a4ef1926eb1ccd))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.25/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.25/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.25/NOTICE)

## [1.164.0-dev.24](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.23...v1.164.0-dev.24) (2026-12-25)

### ✨ New Features

* **locket:** add data, QR, share, brightness and sent-photo switches to Flag Lab ([053f4d3](https://github.com/k4z3x0r/kazexor-patches/commit/053f4d39fa8dd4c34bb42c54a693a3f1db2599ff))
* **locket:** add flashlight switch and gated friend nicknames ([f83ad83](https://github.com/k4z3x0r/kazexor-patches/commit/f83ad83cbc04cb282cc3d97bc0ad24a560eda299))

### 🐛 Bug Fixes

* **locket:** skip constructors that reuse their own register, refresh evidence lines ([ad3ea0e](https://github.com/k4z3x0r/kazexor-patches/commit/ad3ea0e93db22870122a3057c1fa2d030c3ae66c))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.24/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.24/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.24/NOTICE)

## [1.164.0-dev.23](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.22...v1.164.0-dev.23) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** run startup cleanup and settings snapshot with the attach context ([4c86452](https://github.com/k4z3x0r/kazexor-patches/commit/4c86452a2adc2f19912975ee2b886717852d6194))


### Tiếng Việt

* **zalo:** Sửa lỗi dọn tệp tạm và sao lưu cài đặt tự động bị bỏ qua khi mở Zalo

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.23/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.23/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.23/NOTICE)

## [1.164.0-dev.22](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.21...v1.164.0-dev.22) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** credit Google on translations it serves ([7d7a681](https://github.com/k4z3x0r/kazexor-patches/commit/7d7a68132cdaefa251310f01111486ff8a214aae))


### Tiếng Việt

* **zalo:** Nhãn dưới bản dịch ghi Google Dịch khi bật công tắc dịch

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.22/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.22/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.22/NOTICE)

## [1.164.0-dev.21](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.20...v1.164.0-dev.21) (2026-12-25)

### ✨ New Features

* **locket:** add popup preset and gated receipt, history sound, zoom hooks ([199920b](https://github.com/k4z3x0r/kazexor-patches/commit/199920b80f9b29a9c26357f2520b3f1729c83f6c))
* **locket:** publish hardware button zoom for build 688 ([65cd39d](https://github.com/k4z3x0r/kazexor-patches/commit/65cd39dce80127c065189d8442ddb2d3afcf7808))

### 🐛 Bug Fixes

* **netflix:** match skip states by button text and harden autoplay binding ([7e73f9c](https://github.com/k4z3x0r/kazexor-patches/commit/7e73f9c4b44b03c7de4b2e8546a138e924ee5b22))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.21/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.21/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.21/NOTICE)

## [1.164.0-dev.20](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.19...v1.164.0-dev.20) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** send a browser agent so Google does not redirect translation requests ([b4560a8](https://github.com/k4z3x0r/kazexor-patches/commit/b4560a8ed68515c58eab300a2f1718ff57749957))


### Tiếng Việt

* **zalo:** Sửa dịch tin nhắn báo không kết nối được máy chủ

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.20/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.20/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.20/NOTICE)

## [1.164.0-dev.19](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.18...v1.164.0-dev.19) (2026-12-25)

### ✨ New Features

* **zalo:** route the native Translate action through Google with a second route ([fee2bce](https://github.com/k4z3x0r/kazexor-patches/commit/fee2bce06ab4030375f15e6aac196fce520506ee))


### Tiếng Việt

* **zalo:** Nút Dịch sẵn có của Zalo hiện bản dịch Google ngay trong bong bóng; tự đổi máy chủ khi Google chặn theo IP

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.19/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.19/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.19/NOTICE)

## [1.164.0-dev.18](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.17...v1.164.0-dev.18) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** run message menu items when the host rebuilds the chat session ([549cfb8](https://github.com/k4z3x0r/kazexor-patches/commit/549cfb80a35307214869ee333b5af7f4ea704b1f))


### Tiếng Việt

* **zalo:** Sửa lỗi bấm Dịch tin nhắn và các mục menu KazeXor khác không phản hồi

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.18/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.18/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.18/NOTICE)

## [1.164.0-dev.17](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.16...v1.164.0-dev.17) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** log why a message menu tap is dropped ([4c9edd6](https://github.com/k4z3x0r/kazexor-patches/commit/4c9edd66ebb8b767b7e965d0d03c81f29e8e6005))


### Tiếng Việt

* **zalo:** Ghi nhật ký chẩn đoán khi bấm mục menu tin nhắn không có phản hồi

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.17/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.17/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.17/NOTICE)

## [1.164.0-dev.16](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.15...v1.164.0-dev.16) (2026-12-25)

### ✨ New Features

* **zalo:** apply Hub-controlled patches by default ([0b5400a](https://github.com/k4z3x0r/kazexor-patches/commit/0b5400a4bd234a013bf855dcdef390b2f2e2e572))


### Tiếng Việt

* **zalo:** Bật sẵn lại 6 bản vá điều khiển được trong Hub: chụp màn hình chat bảo vệ, ghi âm cuộc gọi, đổi biểu tượng app, thanh kính PrismGlass, tăng tốc thông báo, chặn theo dõi (mặc định từ 66 lên 72)

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.16/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.16/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.16/NOTICE)

## [1.164.0-dev.15](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.14...v1.164.0-dev.15) (2026-12-25)

### ✨ New Features

* **zalo:** hide online dots, collapse chat header buttons, OSM location picker ([6be3d77](https://github.com/k4z3x0r/kazexor-patches/commit/6be3d77845e83a95aeca9207e5842c776c294db0))


### Tiếng Việt

* **zalo:** Thêm công tắc ẩn chấm xanh đang hoạt động trên ảnh đại diện (tắt sẵn)
* **zalo:** Thêm công tắc thu gọn nút trên đầu khung chat, chỉ giữ nút ⋮ (tắt sẵn)
* **zalo:** Màn chia sẻ vị trí có nút Bản đồ OSM để chọn điểm hoặc nhập toạ độ và chép link

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.15/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.15/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.15/NOTICE)

## [1.164.0-dev.14](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.13...v1.164.0-dev.14) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** read friends from the per-account friend table ([820e61e](https://github.com/k4z3x0r/kazexor-patches/commit/820e61e63df2918027df1d579b0b3752b8733d35))


### Tiếng Việt

* **zalo:** Sửa thông báo xóa kết bạn đếm 0 bạn bè

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.14/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.14/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.14/NOTICE)

## [1.164.0-dev.13](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.12...v1.164.0-dev.13) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** retry and explain failed friend list reads ([64ae617](https://github.com/k4z3x0r/kazexor-patches/commit/64ae617cda9467bb18f41fa33f1444a12883071a))


### Tiếng Việt

* **zalo:** Lịch sử xóa kết bạn đọc lại danh sách khi mở và báo lý do nếu không đọc được

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.13/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.13/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.13/NOTICE)

## [1.164.0-dev.12](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.11...v1.164.0-dev.12) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** read the friend table through Zalo's own database helper ([ceff626](https://github.com/k4z3x0r/kazexor-patches/commit/ceff6266eb93fa6430347cd34ee24a12ff567b9d))


### Tiếng Việt

* **zalo:** Sửa lỗi thông báo xóa kết bạn không đọc được danh sách bạn bè

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.12/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.12/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.12/NOTICE)

## [1.164.0-dev.11](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.10...v1.164.0-dev.11) (2026-12-25)

### ✨ New Features

* **zalo:** unfriend alerts, name variable in slash snippets, warm and cool call presets ([eb8340e](https://github.com/k4z3x0r/kazexor-patches/commit/eb8340eedb721ea0b14eb1a24933226a5d995cb3))


### Tiếng Việt

* **zalo:** Thông báo khi một người không còn trong danh sách bạn bè, có lịch sử trong Aurora Hub (tắt sẵn)
* **zalo:** Lệnh / hỗ trợ {name} hoặc {ten} để điền tên người đang chat
* **zalo:** Thêm tông màu ấm và lạnh cho camera gọi video

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.11/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.11/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.11/NOTICE)

## [1.164.0-dev.10](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.9...v1.164.0-dev.10) (2026-12-25)

### ✨ New Features

* **zalo:** per-chat translation language, per-group switch off, fuller settings backup ([7f96453](https://github.com/k4z3x0r/kazexor-patches/commit/7f96453495a047e4fe87ee611c115f0a46ab7841))


### Tiếng Việt

* **zalo:** Dịch tin nhắn nhớ ngôn ngữ theo từng cuộc trò chuyện
* **zalo:** Nhấn giữ tiêu đề nhóm trong Aurora Hub để tắt riêng nhóm đó
* **zalo:** Sao lưu cài đặt giữ thêm công tắc Voice DSP, trả lời tự động theo giờ yên lặng, danh sách ghi âm, tab hộp thư

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.10/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.10/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.10/NOTICE)

## [1.164.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.8...v1.164.0-dev.9) (2026-12-25)

### ✨ New Features

* **zalo:** make six heavy or sensitive patches opt-in and regroup into eight categories ([b3de049](https://github.com/k4z3x0r/kazexor-patches/commit/b3de04989a0f4097c6865696636ff786e6aa6342))


### Tiếng Việt

* **zalo:** Tắt mặc định 6 bản vá nhạy cảm hoặc nặng, gom còn 8 nhóm, giữ nguyên tên 85 bản vá

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.9/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.9/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.9/NOTICE)

## [1.164.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.7...v1.164.0-dev.8) (2026-12-25)

### ✨ New Features

* **zalo:** bilingual update dialog, prompt only for releases that change Zalo ([4729ac7](https://github.com/k4z3x0r/kazexor-patches/commit/4729ac78243bc002c5bca9463d83ae854f049bf3))


### Tiếng Việt

* **zalo:** Thông báo cập nhật hiện tiếng Việt trước, chỉ nhắc khi bản mới có thay đổi cho Zalo

### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.8/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.8/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.8/NOTICE)

## [1.164.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.6...v1.164.0-dev.7) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** add block-calls to the chat menu and accept MicroG-RE maps ([2a43a41](https://github.com/k4z3x0r/kazexor-patches/commit/2a43a41155b49257c249ea5d45481213a3d1d3ee))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.7/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.7/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.7/NOTICE)

## [1.164.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.5...v1.164.0-dev.6) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** keep the composer mic icon full size under liquid glass ([f7279db](https://github.com/k4z3x0r/kazexor-patches/commit/f7279dbbb10182ac99b6542a905861757506d95a))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.6/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.6/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.6/NOTICE)

## [1.164.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.4...v1.164.0-dev.5) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** keep a refused settings switch drawn as off ([16ea443](https://github.com/k4z3x0r/kazexor-patches/commit/16ea4430b09e4309ba56900eccaaee587625ee65))
* **zalo:** stop Ghost Mode from enabling hidden story views on exit ([359cfb9](https://github.com/k4z3x0r/kazexor-patches/commit/359cfb9247fbd26820388a06181e88c538ed83a0))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.5/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.5/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.5/NOTICE)

## [1.164.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.3...v1.164.0-dev.4) (2026-12-25)

### ✨ New Features

* **zalo:** add 26.12.02.r1 (261202911) target across all 85 patches ([ffdd1a9](https://github.com/k4z3x0r/kazexor-patches/commit/ffdd1a973db067e8f11caf278ed57f8128a24a73))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.4/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.4/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.4/NOTICE)

## [1.164.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.2...v1.164.0-dev.3) (2026-12-25)

### 🐛 Bug Fixes

* **zalo:** require complete 26.12.02 catalog coverage ([7a38442](https://github.com/k4z3x0r/kazexor-patches/commit/7a38442960c35f6cd190a6ceb2528a412e1278c8))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.3/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.3/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.3/NOTICE)

## [1.164.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.164.0-dev.1...v1.164.0-dev.2) (2026-12-25)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.2/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.2/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.2/NOTICE)

## [1.164.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0...v1.164.0-dev.1) (2026-12-25)

### ✨ New Features

* **zalo:** port all 85 patches to 26.12.02 (261202903) and fix extension unit tests ([5bc2d95](https://github.com/k4z3x0r/kazexor-patches/commit/5bc2d95593e2585daa8572346101767a23a20707))
* **zalo:** port keyword rules and mention-all mute to 26.12.02 ([72557ae](https://github.com/k4z3x0r/kazexor-patches/commit/72557ae0ea79ffb5c40643474243e2a65241783f))
* **zalo:** port native passcode relock timer to 26.12.02 ([aaa3e4c](https://github.com/k4z3x0r/kazexor-patches/commit/aaa3e4cbafc673703cd305418255019664f2216a))

### 🐛 Bug Fixes

* **ci:** update omega audit and zalo preview verifier for full 85-patch 26.12.02 port ([d24b629](https://github.com/k4z3x0r/kazexor-patches/commit/d24b62934e269c1426d543be33232bc85cffd878))
* **zalo:** align inbox filter choices with available row bindings ([18d694f](https://github.com/k4z3x0r/kazexor-patches/commit/18d694f20b9f20db6ec5fefdb5d379fd23214f1c))
* **zalo:** apply keyword rules after stock account validation ([9123ab1](https://github.com/k4z3x0r/kazexor-patches/commit/9123ab1f65490bcf1094e178597fae7b5b9acc12))
* **zalo:** bind contact sounds to notification subtype and respect mute ([ce1c078](https://github.com/k4z3x0r/kazexor-patches/commit/ce1c07803ecb4ad616fa111a5058ae68969d93cb))
* **zalo:** bind explicit chat export and entity scan to the requesting account ([7ce9e99](https://github.com/k4z3x0r/kazexor-patches/commit/7ce9e994173e7e77d35b0a152b4dd1ee40ca91f2))
* **zalo:** bind per-chat rendering to the originating account ([c698aed](https://github.com/k4z3x0r/kazexor-patches/commit/c698aedaceb767c0ee49389b920ec5b9f6cb842a))
* **zalo:** bind preview message actions to their original menu session ([e0400cd](https://github.com/k4z3x0r/kazexor-patches/commit/e0400cdaf60a079f2b7a59dd7c78192b15fda2ac))
* **zalo:** bind wall picker results to the originating composer ([80cc160](https://github.com/k4z3x0r/kazexor-patches/commit/80cc16052592e70c653ccfa2b82ee17baa4fd884))
* **zalo:** confine screen-off relock receiver to the main process ([80f7ae0](https://github.com/k4z3x0r/kazexor-patches/commit/80f7ae02adea9692608df6294dbecad76588a35b))
* **zalo:** confirm relationship actions against the original click binding ([ccf2c23](https://github.com/k4z3x0r/kazexor-patches/commit/ccf2c2399b4bb2a87656fe51a9153188077a90c5))
* **zalo:** deliver OCR only to its originating image window ([4b36a75](https://github.com/k4z3x0r/kazexor-patches/commit/4b36a753fdd8ce4033717395a7ce651d40c3c94a))
* **zalo:** discard stale media inspector reports ([c236894](https://github.com/k4z3x0r/kazexor-patches/commit/c236894234a096cca2e74d633fa26c86478731ba))
* **zalo:** discard wall picker results after comment presenter rebinding ([1f57036](https://github.com/k4z3x0r/kazexor-patches/commit/1f570361fc9a59667959ed25e98a6b6d3117cead))
* **zalo:** gate the profile visit promotion at its display decision ([b948b5a](https://github.com/k4z3x0r/kazexor-patches/commit/b948b5a0145b02356c0189c1df6438cb8052183d))
* **zalo:** isolate nine shared Wave V runtime controls by selection ([b669a3d](https://github.com/k4z3x0r/kazexor-patches/commit/b669a3d64681a852ff9ead0da62a4bced92dfa98))
* **zalo:** isolate search contacts from stale filtering state ([583c926](https://github.com/k4z3x0r/kazexor-patches/commit/583c92694ff1d6a290dce60320c7cdd5aa96b7b8))
* **zalo:** isolate slide selection by conversation popover ([642209a](https://github.com/k4z3x0r/kazexor-patches/commit/642209a9b96ec322e49802b8d93dfe9644e06bb5))
* **zalo:** isolate voice accessibility from window resume failures ([b2b9609](https://github.com/k4z3x0r/kazexor-patches/commit/b2b96096dac28f2d2b58f4e6da2fcc184efe6244))
* **zalo:** keep inbox tag badges independent of filter tabs ([1185b35](https://github.com/k4z3x0r/kazexor-patches/commit/1185b354bd99730fa357cc432c05d8847d4ba2e1))
* **zalo:** keep native search tab sizing under Glass ([1221c52](https://github.com/k4z3x0r/kazexor-patches/commit/1221c52496e161b096565f49b3dfdd9a8a13ce4a))
* **zalo:** keep search results when there are no chat locks ([25b1b39](https://github.com/k4z3x0r/kazexor-patches/commit/25b1b3983281c5acceef5f86a7df449e1b628694))
* **zalo:** preserve dock controls when switching Liquid Glass style ([418b654](https://github.com/k4z3x0r/kazexor-patches/commit/418b654bfc072421e5d0e4152939560c7c4b50c7))
* **zalo:** preserve native conversation menu controls under glass ([020a02c](https://github.com/k4z3x0r/kazexor-patches/commit/020a02c488e41679c565cb72d0844b70c278f75e))
* **zalo:** preserve native global search tab affordances ([06b241a](https://github.com/k4z3x0r/kazexor-patches/commit/06b241ac629610d39e3a610b809c7aa00cc0b333))
* **zalo:** preserve valid bubble styles across preference errors ([36e1a75](https://github.com/k4z3x0r/kazexor-patches/commit/36e1a7516b6d78b98bf624b22d8978f4b804260a))
* **zalo:** register bubble glass before optional chrome ([c1e997c](https://github.com/k4z3x0r/kazexor-patches/commit/c1e997cd12b64dbd5d01e98703623effdf4278fa))
* **zalo:** reject stale custom conversation menu actions ([fb29b6b](https://github.com/k4z3x0r/kazexor-patches/commit/fb29b6bef43bab428c95a41099c06c995abee6b3))
* **zalo:** reject unrelated and stale relationship actions ([0d34139](https://github.com/k4z3x0r/kazexor-patches/commit/0d341399fdc9acaaf0215373a0ab84a7a41cc68f))
* **zalo:** release glass composer button layout overrides ([f8e0959](https://github.com/k4z3x0r/kazexor-patches/commit/f8e09595aa8b44a15cc006bf4bdccda068d1ea5d))
* **zalo:** restore chat header text and icon styling ([1c60fd5](https://github.com/k4z3x0r/kazexor-patches/commit/1c60fd5222b89e35265082e518f2b46ac7e4d2bc))
* **zalo:** restore glass-owned chat backgrounds and editor colors ([5a87903](https://github.com/k4z3x0r/kazexor-patches/commit/5a87903f129d0b2653c0dc20f25d9498b3198738))
* **zalo:** restore native composer insets when glass stops ([68d3551](https://github.com/k4z3x0r/kazexor-patches/commit/68d3551351f42167516e46770a1bc64ef7b838a1))
* **zalo:** restore native search text colors when glass turns off ([3e47abe](https://github.com/k4z3x0r/kazexor-patches/commit/3e47abe77e824096f419212fb3b5d286f749f6f5))
* **zalo:** retain readable direct contact search results ([3c7d6e0](https://github.com/k4z3x0r/kazexor-patches/commit/3c7d6e009acea8230bbdde6de8548715b134afaf))
* **zalo:** retain recents privacy across registered chat roots ([dc3a4ab](https://github.com/k4z3x0r/kazexor-patches/commit/dc3a4ab42eec22a86b7f689652450eb5122ecaa1))
* **zalo:** scope biometric chat authorization to account and origin ([ce258b4](https://github.com/k4z3x0r/kazexor-patches/commit/ce258b466de0ece6c03e917e30920ef77aeb5d70))
* **zalo:** scope glass status bar styling to the active window ([02eb9f4](https://github.com/k4z3x0r/kazexor-patches/commit/02eb9f4fa9ea8b8ae15413c0f4952f4777a9c537))
* **zalo:** scope group mention mute preferences to the active account ([567387a](https://github.com/k4z3x0r/kazexor-patches/commit/567387a3762db50936470a7bd646d4ad1444e79e))
* **zalo:** scope notification quick read to the active account ([8c72639](https://github.com/k4z3x0r/kazexor-patches/commit/8c726392d7f3b96b2ae9c64c29fb1eabe8d02ec4))
* **zalo:** scope outgoing selfie mirroring to a known camera session ([51eb0e6](https://github.com/k4z3x0r/kazexor-patches/commit/51eb0e66481251915cd8944166d748de31912474))
* **zalo:** validate camera and video config before overriding ([1ec6957](https://github.com/k4z3x0r/kazexor-patches/commit/1ec695781bff5012950795851a9c980539782937))
* **zalo:** validate mention-all cleanup and group identity ([4ff2698](https://github.com/k4z3x0r/kazexor-patches/commit/4ff269873934c1852a7786f5816ee0cfbce3cb65))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.1/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.1/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.164.0-dev.1/NOTICE)

## [1.163.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.162.0...v1.163.0) (2026-12-24)

### ✨ New Features

* **capcut:** add creator accessibility and isolated workspace for 20.8.0 ([e7e82b7](https://github.com/k4z3x0r/kazexor-patches/commit/e7e82b7d27eeaf542168680a3c2f7417d387d777))
* **locket:** cap camera JPEG output on build 688 ([0ac405e](https://github.com/k4z3x0r/kazexor-patches/commit/0ac405ea879220224e9f97b8e317496a1507314f))
* **locket:** integrate camera and media improvements for build 688 ([4509fe1](https://github.com/k4z3x0r/kazexor-patches/commit/4509fe12344008c80ec49b6ad3de6d804e4de371))
* **locket:** label camera models in local Studio JPEG copies ([2f5d7c7](https://github.com/k4z3x0r/kazexor-patches/commit/2f5d7c769de6468bb8180164f34ee60904e9fd81))
* **locket:** restore local film strip and photo sharing ([0dfab82](https://github.com/k4z3x0r/kazexor-patches/commit/0dfab82b66265caf1fad0c8845bf3a309d42ef0f))
* **locket:** restore monthly media ZIP export ([1ccd222](https://github.com/k4z3x0r/kazexor-patches/commit/1ccd2226aaa21f5b6cf8a69cc64454c83c1cc1d8))
* **locket:** restore offline bilingual caption lookup ([2a9b633](https://github.com/k4z3x0r/kazexor-patches/commit/2a9b6332e08993ed9f674a037fe196cad3bbbe46))
* **locket:** restore pocket shutter protection for build 688 ([f676f79](https://github.com/k4z3x0r/kazexor-patches/commit/f676f79eb63fd81b063672db6a82ae1702ec7e2b))
* **locket:** restore profile contact masking on build 688 ([6550b0a](https://github.com/k4z3x0r/kazexor-patches/commit/6550b0aeaaf95d2aeddd985fda1005c6ea4dd974))
* **locket:** show byte count for prepared photo uploads ([837fffb](https://github.com/k4z3x0r/kazexor-patches/commit/837fffbef745beb14d95f9b62c6f1bb1ba5ba0dc))
* **locket:** show byte count for staged video uploads ([d21e526](https://github.com/k4z3x0r/kazexor-patches/commit/d21e526eeb4641eb89ef248bb22f8aab7c1f0d68))
* **photos:** localize PhotosI18n labels in zh-CN ([ba67d90](https://github.com/k4z3x0r/kazexor-patches/commit/ba67d9072fa4a278534b24f0852891fad90d48f3))
* restore Google Photos and Netflix with four-app attribution and opt-in controls ([ed53db1](https://github.com/k4z3x0r/kazexor-patches/commit/ed53db18354c85eb3ccac14e51956375a9621568))
* **zalo:** add scoped draft templates, calendar review and safer clipboard and translation controls ([feb509d](https://github.com/k4z3x0r/kazexor-patches/commit/feb509d55412c87bf23e3cb321936fdb1ec74ffa))
* **zalo:** add six opt-in accessibility and appearance patches ([132fdff](https://github.com/k4z3x0r/kazexor-patches/commit/132fdffc5d4698b12958ad6cb11e1bf54d428393))
* **zalo:** compare and save a chosen JPEG or WebP encode without modifying the source ([236ad23](https://github.com/k4z3x0r/kazexor-patches/commit/236ad23edb74c961869d4c0d4cc5eeb5e9de516c))
* **zalo:** compare two local chat photos privately before export ([f597fe9](https://github.com/k4z3x0r/kazexor-patches/commit/f597fe9418fa353ebda201d1c572cb313374b1c5))
* **zalo:** control notification media previews and reduce Story motion ([297b3d0](https://github.com/k4z3x0r/kazexor-patches/commit/297b3d06029895816b8e6cab530311210f9fb9bd))
* **zalo:** customize text bubble width and vertical spacing independently ([dac00d6](https://github.com/k4z3x0r/kazexor-patches/commit/dac00d659603569cc298f81e2337acc1793937b8))
* **zalo:** export selected chat photos and control JPEG capture time retention ([4f50dd2](https://github.com/k4z3x0r/kazexor-patches/commit/4f50dd231e2554970faa0c2bfd45d98095a46310))
* **zalo:** include all 14 Lab selections in the standard 26.12.01 bundle ([71cc45c](https://github.com/k4z3x0r/kazexor-patches/commit/71cc45cd51ac8f8ef5296ee625c23f16c6217c83))
* **zalo:** include all 14 Lab selections in the standard 26.12.01 bundle ([5f8a317](https://github.com/k4z3x0r/kazexor-patches/commit/5f8a31735e1c3a340513d5a8649f8d1cbac8c8ac))
* **zalo:** independently hide viewer thumbnails and clipboard link prompts ([f87b7de](https://github.com/k4z3x0r/kazexor-patches/commit/f87b7de1895d0cec8a0c237b634a59efcc22c0ef))
* **zalo:** limit outgoing transcode bitrate manually, on metered networks or under heat ([1fd2e6c](https://github.com/k4z3x0r/kazexor-patches/commit/1fd2e6ce3fcca67ebfcb33364ebdf71189de7fd1))
* **zalo:** offer the native photo blur brush and limit feed detail preloading ([fa51ac6](https://github.com/k4z3x0r/kazexor-patches/commit/fa51ac6542a6785203b316b8b6be555669ebdc89))
* **zalo:** open an exact original message from the local calendar ([479bc40](https://github.com/k4z3x0r/kazexor-patches/commit/479bc40bade5709e5971d0dda3147c65a2c215b9))
* **zalo:** preview portable glass styles and measure adaptive performance ([b78852a](https://github.com/k4z3x0r/kazexor-patches/commit/b78852afbfdf19814a4713b5d5df491314d882df))
* **zalo:** protect bookmark search and add notes, highlight groups and reply reminders ([665255a](https://github.com/k4z3x0r/kazexor-patches/commit/665255a75aaa86790f554736db275aaae10ba939))
* **zalo:** request microphone mute once for listed direct calls after connection ([f3c8a7e](https://github.com/k4z3x0r/kazexor-patches/commit/f3c8a7ef97376554442be1fb601444fdfb9f59f0))
* **zalo:** restore 26.12.01 Lab integrations and research catalog [zalo-901-preview] ([9c20bf7](https://github.com/k4z3x0r/kazexor-patches/commit/9c20bf7bdeea2c9d44c43bcc20882534fe4bddcb))
* **zalo:** reuse gallery preview and harden locale fallback ([5225af9](https://github.com/k4z3x0r/kazexor-patches/commit/5225af90d3227f67890b72af5ba490e2a2c4f782))
* **zalo:** review Morphe selections, provenance and manual session results offline ([bdb7f65](https://github.com/k4z3x0r/kazexor-patches/commit/bdb7f65300ef77556f00b2d3d6ef8405c8d9544c))
* **zalo:** scope camera and pasted photo preferences to each conversation ([b8d3e08](https://github.com/k4z3x0r/kazexor-patches/commit/b8d3e086349b22750a70ec1d2b58b06ba51f6466))
* **zalo:** separate inbox birthday decorations and chat camera controls ([d2f2cc8](https://github.com/k4z3x0r/kazexor-patches/commit/d2f2cc88685d064ec4383d3774fabdd61e3fb4ec))
* **zalo:** trim, normalize and preview a private AAC voice copy before saving ([281b60d](https://github.com/k4z3x0r/kazexor-patches/commit/281b60d1466787779ef985ab597f97ce08f6d3fb))

### 🐛 Bug Fixes

* **capcut:** align catalog, provenance and audit with both 20.8.0 patches ([7dfd57b](https://github.com/k4z3x0r/kazexor-patches/commit/7dfd57b4b216a7fe12105e7cf70fd245f56030db))
* **capcut:** register Google Play version source for compatibility reports ([7ef61c4](https://github.com/k4z3x0r/kazexor-patches/commit/7ef61c4de5ef028fd86da146ecdf030988412b9b))
* **catalog:** distinguish the verified restoration from historical holds ([6e4e422](https://github.com/k4z3x0r/kazexor-patches/commit/6e4e4229b5f44d0ed6334268d1bc61eb7e775482))
* **ci:** validate audited Zalo preview targets in generated catalog ([d39a885](https://github.com/k4z3x0r/kazexor-patches/commit/d39a8854aa227034e882443680ee87613b7bee66))
* **ci:** verify exact Zalo ARM64 preview targets ([7b6db4c](https://github.com/k4z3x0r/kazexor-patches/commit/7b6db4c71ad022bf513ff9a14603705d43a8bc16))
* credit and quarantine two launcher edits and verify the 85-patch catalog ([43d9127](https://github.com/k4z3x0r/kazexor-patches/commit/43d9127dec75b92d3a2aad2ae9153f179b85beea))
* **locket:** preserve Java 8 compatibility when writing reel frames ([cb15350](https://github.com/k4z3x0r/kazexor-patches/commit/cb15350744843fdc72cb88d3bd1ad9b73c91f12a))
* **locket:** sync pocket shutter feature count in extension tests ([e541fdc](https://github.com/k4z3x0r/kazexor-patches/commit/e541fdcca918c1057fee17dbf2540d496d58ac8b))
* **locket:** synchronize feature matrix with restored patches ([7682da8](https://github.com/k4z3x0r/kazexor-patches/commit/7682da841d5717c9186fa811486f4a435865ffa1))
* **locket:** update portfolio patch count assertion ([36af603](https://github.com/k4z3x0r/kazexor-patches/commit/36af60351e60f9d877c1e3efe50d3b7efba39745))
* narrow the Morphe catalog and quarantine unverified patches ([d09ba3c](https://github.com/k4z3x0r/kazexor-patches/commit/d09ba3c57dc7c0c01c2bd4293159f429c2320ec7))
* **photos:** align remaining zh-CN product terms ([9df9b6e](https://github.com/k4z3x0r/kazexor-patches/commit/9df9b6e1eb4d2ae3f02b03a91a43af1109b8d14c))
* **photos:** resolve zh-CN translation review findings ([fc2b491](https://github.com/k4z3x0r/kazexor-patches/commit/fc2b491030d2d527c18827f513392df40fc6368e))
* require granted audio documents and bound portrait rows ([19c5262](https://github.com/k4z3x0r/kazexor-patches/commit/19c5262514774a71fc9693ee44bde4287469a9a9))
* restore four-app catalog, credit Locket sources and target Zalo 26.12.01 ([23c3a28](https://github.com/k4z3x0r/kazexor-patches/commit/23c3a2822ba87dd1a6c69d8ac3a863d1efc0475c))
* **tests:** exercise opt-in Photos and Zalo settings explicitly ([2b52c9b](https://github.com/k4z3x0r/kazexor-patches/commit/2b52c9b2322964778da64cc12a73f94d7bc8d778))
* verify patch provenance and device launches, correct Photos 8.4 minimum SDK ([6adc797](https://github.com/k4z3x0r/kazexor-patches/commit/6adc7972b76dff863c73af3e1479a0f515f2d756))
* **zalo:** add coroutine API to stock fixture test classpath ([a615bae](https://github.com/k4z3x0r/kazexor-patches/commit/a615bae530c34c62f8516b07bd7cb426689065c0))
* **zalo:** add reversible AMOLED surfaces to the live OLED controls ([56a9bef](https://github.com/k4z3x0r/kazexor-patches/commit/56a9befb00b7f541fedb5a6385aa614147a95170))
* **zalo:** align avatar switches, preview all colors and respect reduced motion ([c8f0504](https://github.com/k4z3x0r/kazexor-patches/commit/c8f0504c288c334590486f47cffb5a8093c74686))
* **zalo:** attribute outgoing video controls to their diagnostic owner ([beaa71d](https://github.com/k4z3x0r/kazexor-patches/commit/beaa71db1cadd5ec03605de96170f68b30d59d83))
* **zalo:** bind activity tracking to the current application instance ([d881bbf](https://github.com/k4z3x0r/kazexor-patches/commit/d881bbfe7ea25570aa33e88e6e0b427f42813695))
* **zalo:** bind call prompts to floating chats and refine call filtering and glass [zalo-901-preview] ([1c5aa82](https://github.com/k4z3x0r/kazexor-patches/commit/1c5aa824260707ae31b37e2e57bfbf3d5c72122b))
* **zalo:** compose glass, contrast and custom bubble colors in one draw ([b48081c](https://github.com/k4z3x0r/kazexor-patches/commit/b48081c6d239b952e19f6312c6193ed0d2edd384))
* **zalo:** connect scheduled drafts, consent prompts, cache review and patch diagnostics ([2b7ae0a](https://github.com/k4z3x0r/kazexor-patches/commit/2b7ae0ab4e23e795983b87b949859ddbdb997a43))
* **zalo:** dispatch message actions from the native item tap callback ([b18a97d](https://github.com/k4z3x0r/kazexor-patches/commit/b18a97dfcb996d76a68ce30a49937130dc2c5364))
* **zalo:** expose notification mutations to release audit ([095cf7a](https://github.com/k4z3x0r/kazexor-patches/commit/095cf7ad1a4da98dbecc268897ab9803d434df43))
* **zalo:** filter locked contacts and blocked OAs from recent search on reload ([358571e](https://github.com/k4z3x0r/kazexor-patches/commit/358571eabe2ee012dd64ed07a927bc2aa63ee77b))
* **zalo:** filter typed profile and compact message results by conversation owner ([f5074c0](https://github.com/k4z3x0r/kazexor-patches/commit/f5074c0088268f905facdb75c51aee962a319b79))
* **zalo:** keep emoji dialogs and reactions bound to their originating window ([b5cc2f2](https://github.com/k4z3x0r/kazexor-patches/commit/b5cc2f21ba6f1a3247b1a4b5cae0d66907a274c4)), references [#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)
* **zalo:** keep frosted chat bubbles independent of dock ([37d07ce](https://github.com/k4z3x0r/kazexor-patches/commit/37d07ce56169f2bf14c5326b881302846afef8c7))
* **zalo:** open emoji picker from chat heads, brighten sheet, add "All" tab ([#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)) ([9e4d425](https://github.com/k4z3x0r/kazexor-patches/commit/9e4d42503ef4bfccad6ea8a8d13c33002d37ee29))
* **zalo:** open the expanded emoji sheet before native menu dismissal ([#399](https://github.com/k4z3x0r/kazexor-patches/issues/399)) ([acc956d](https://github.com/k4z3x0r/kazexor-patches/commit/acc956d5b24b4f717e0024dcc49f2e52a95754d9))
* **zalo:** port selected-photo preview and verify exact targets ([36d964b](https://github.com/k4z3x0r/kazexor-patches/commit/36d964b9e17de32d6dfead7ea2c276914d60daf8))
* **zalo:** preserve contact search rows with aliased profiles ([9931664](https://github.com/k4z3x0r/kazexor-patches/commit/9931664a85c7774f6f766d9bec8dd8a1230a691e))
* **zalo:** preserve native pane bounds and add opt-in background diagnostics ([7295a10](https://github.com/k4z3x0r/kazexor-patches/commit/7295a10a93e01b99a7fcbe49484820a2387c77ac))
* **zalo:** preserve native search tabs when glass lookup fails ([22541f5](https://github.com/k4z3x0r/kazexor-patches/commit/22541f50437d141f2e770b3c8dbf86737cd646f0))
* **zalo:** preview compact birthday cards on 261202903 ([f3d3596](https://github.com/k4z3x0r/kazexor-patches/commit/f3d3596b8c993c0624a0b178e5467f33a3d0c732))
* **zalo:** preview full OLED theme on 261202903 ([d7d7204](https://github.com/k4z3x0r/kazexor-patches/commit/d7d7204a011ee2486460b9b2d11dec217ba3dae6))
* **zalo:** preview launcher label on 261202903 ([ed2e6fc](https://github.com/k4z3x0r/kazexor-patches/commit/ed2e6fc7a0a8ef5cca969548a956186122a6088e))
* **zalo:** preview quiet reaction picker on 261202903 ([9ea6043](https://github.com/k4z3x0r/kazexor-patches/commit/9ea6043a1390f9db60b335d029efb1a52ecb198c))
* **zalo:** preview resource accessibility patches on 261202903 ([0ddd442](https://github.com/k4z3x0r/kazexor-patches/commit/0ddd442e74b9984173f6c564a73b01f9a1741ecc))
* **zalo:** recheck guarded recipients and flag sensitive media filenames ([f2e2be2](https://github.com/k4z3x0r/kazexor-patches/commit/f2e2be288cac9f87a1c21157cd573de6057824c2))
* **zalo:** redact notification history when chat lock is active ([d5570dc](https://github.com/k4z3x0r/kazexor-patches/commit/d5570dc10bcf4b38a622ea3e0ae2ccbae08f01ba))
* **zalo:** regenerate diagnostics and check before Android build ([4f2d020](https://github.com/k4z3x0r/kazexor-patches/commit/4f2d020044d7cc9860d5485f251e126825651fdc))
* **zalo:** reject background dialog owners and summarize startup and recent app exits ([50aee66](https://github.com/k4z3x0r/kazexor-patches/commit/50aee66c7b1887baeab37f42b236a2cd828a7f8f))
* **zalo:** require explicit peek receipts and expire only opted-in checked copies ([30b6395](https://github.com/k4z3x0r/kazexor-patches/commit/30b6395fe0971b3b6188b538a6b62014da276d22))
* **zalo:** resolve inbox rows once, attach standalone tag pills and guard paused bookmarks ([166e91c](https://github.com/k4z3x0r/kazexor-patches/commit/166e91c855218e7a42a2ab4bf2de4efd57de1923))
* **zalo:** restore chat tone access and refine reaction and mention controls ([404df08](https://github.com/k4z3x0r/kazexor-patches/commit/404df084de0f8b2aac8fc291cfd6e64098c1b025))
* **zalo:** restore default optical liquid glass surfaces ([7272471](https://github.com/k4z3x0r/kazexor-patches/commit/7272471fc504a227c542f4697ee41c230fcca236))
* **zalo:** restore native search tabs when glass turns off ([1fcd9d6](https://github.com/k4z3x0r/kazexor-patches/commit/1fcd9d663a20caa4eb9a99e1246b17c183444e3f))
* **zalo:** restore search header backgrounds after glass ([5fddfea](https://github.com/k4z3x0r/kazexor-patches/commit/5fddfea1a81640878fed5ac7e92c983b89fcde4d))
* **zalo:** restore stock search elevation when glass is off ([9a10315](https://github.com/k4z3x0r/kazexor-patches/commit/9a10315ab07027d4af8ea45f8262ac561db4577f))
* **zalo:** review selected photo text locally and match seasonal Personal cards ([41cff92](https://github.com/k4z3x0r/kazexor-patches/commit/41cff92a9337c040c2b4d19566544d840a217655))
* **zalo:** route Personal list exits through filters and add scoped viewer speed ([9cdb4d4](https://github.com/k4z3x0r/kazexor-patches/commit/9cdb4d4cfabb3d72a5f23a172b2ffc29c784fbb0)), references [#397](https://github.com/k4z3x0r/kazexor-patches/issues/397)
* **zalo:** scope voice exports to the selected message and report local operation outcomes ([e35f685](https://github.com/k4z3x0r/kazexor-patches/commit/e35f685a11a182e598f76d420d8e1588790a84d3))
* **zalo:** synchronize catalog and diagnostics for dev release ([6772c5c](https://github.com/k4z3x0r/kazexor-patches/commit/6772c5c51392b896b6a3b552bc64aa79eaaa6a4c))
* **zalo:** target the opposite voice mode segment for TalkBack ([47c896f](https://github.com/k4z3x0r/kazexor-patches/commit/47c896fe7e826937d1f45c284227f969c61ca1bb))
* **zalo:** trim and preview guarded voice notes before explicit send ([2142c53](https://github.com/k4z3x0r/kazexor-patches/commit/2142c535e071186033fa0e414e59ed58f3b39f23))
* **zalo:** use shared chat bubble glass descriptor ([e956ba5](https://github.com/k4z3x0r/kazexor-patches/commit/e956ba5b2cc84baa4fd29c7c6bd5a7e469475fa0))
* **zalo:** validate explicit read receipt owners and isolate malformed rows ([a97894b](https://github.com/k4z3x0r/kazexor-patches/commit/a97894b426a318bf894ac317e19c99d1bd27a2cd))
* **zalo:** validate Photos picker package input ([fbb238c](https://github.com/k4z3x0r/kazexor-patches/commit/fbb238c8f04dc878393c11351db9d70b92fec6d2))
* **zalo:** verify 65 restored patches and 14 research selections [zalo-901-preview] ([fcc2d05](https://github.com/k4z3x0r/kazexor-patches/commit/fcc2d05bb270719dafd3d5bf0a011e1c5eae6429))
* **zalo:** verify all 85 catalog rows in diagnostics tests ([6dd2992](https://github.com/k4z3x0r/kazexor-patches/commit/6dd2992e900a74051b997e8d51e5b0f25d8000b2))
* **zalo:** verify generated preview catalog and glass hooks ([9209b2a](https://github.com/k4z3x0r/kazexor-patches/commit/9209b2a0995829f17f7cfae5abe10126dd232153))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0/NOTICE)

## [1.163.0-dev.71](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.70...v1.163.0-dev.71) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.71/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.71/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.71/NOTICE)

## [1.163.0-dev.70](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.69...v1.163.0-dev.70) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.70/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.70/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.70/NOTICE)

## [1.163.0-dev.69](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.68...v1.163.0-dev.69) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.69/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.69/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.69/NOTICE)

## [1.163.0-dev.68](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.67...v1.163.0-dev.68) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** restore search header backgrounds after glass ([5fddfea](https://github.com/k4z3x0r/kazexor-patches/commit/5fddfea1a81640878fed5ac7e92c983b89fcde4d))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.68/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.68/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.68/NOTICE)

## [1.163.0-dev.67](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.66...v1.163.0-dev.67) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** restore native search tabs when glass turns off ([1fcd9d6](https://github.com/k4z3x0r/kazexor-patches/commit/1fcd9d663a20caa4eb9a99e1246b17c183444e3f))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.67/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.67/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.67/NOTICE)

## [1.163.0-dev.66](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.65...v1.163.0-dev.66) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** preserve native search tabs when glass lookup fails ([22541f5](https://github.com/k4z3x0r/kazexor-patches/commit/22541f50437d141f2e770b3c8dbf86737cd646f0))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.66/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.66/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.66/NOTICE)

## [1.163.0-dev.65](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.64...v1.163.0-dev.65) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.65/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.65/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.65/NOTICE)

## [1.163.0-dev.64](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.63...v1.163.0-dev.64) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** expose notification mutations to release audit ([095cf7a](https://github.com/k4z3x0r/kazexor-patches/commit/095cf7ad1a4da98dbecc268897ab9803d434df43))
* **zalo:** redact notification history when chat lock is active ([d5570dc](https://github.com/k4z3x0r/kazexor-patches/commit/d5570dc10bcf4b38a622ea3e0ae2ccbae08f01ba))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.64/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.64/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.64/NOTICE)

## [1.163.0-dev.63](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.62...v1.163.0-dev.63) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.63/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.63/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.63/NOTICE)

## [1.163.0-dev.62](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.61...v1.163.0-dev.62) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** keep frosted chat bubbles independent of dock ([37d07ce](https://github.com/k4z3x0r/kazexor-patches/commit/37d07ce56169f2bf14c5326b881302846afef8c7))
* **zalo:** verify generated preview catalog and glass hooks ([9209b2a](https://github.com/k4z3x0r/kazexor-patches/commit/9209b2a0995829f17f7cfae5abe10126dd232153))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.62/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.62/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.62/NOTICE)

## [1.163.0-dev.61](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.60...v1.163.0-dev.61) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** validate Photos picker package input ([fbb238c](https://github.com/k4z3x0r/kazexor-patches/commit/fbb238c8f04dc878393c11351db9d70b92fec6d2))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.61/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.61/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.61/NOTICE)

## [1.163.0-dev.60](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.59...v1.163.0-dev.60) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.60/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.60/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.60/NOTICE)

## [1.163.0-dev.59](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.58...v1.163.0-dev.59) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** preview full OLED theme on 261202903 ([d7d7204](https://github.com/k4z3x0r/kazexor-patches/commit/d7d7204a011ee2486460b9b2d11dec217ba3dae6))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.59/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.59/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.59/NOTICE)

## [1.163.0-dev.58](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.57...v1.163.0-dev.58) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.58/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.58/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.58/NOTICE)

## [1.163.0-dev.57](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.56...v1.163.0-dev.57) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.57/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.57/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.57/NOTICE)

## [1.163.0-dev.56](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.55...v1.163.0-dev.56) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** restore stock search elevation when glass is off ([9a10315](https://github.com/k4z3x0r/kazexor-patches/commit/9a10315ab07027d4af8ea45f8262ac561db4577f))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.56/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.56/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.56/NOTICE)

## [1.163.0-dev.55](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.54...v1.163.0-dev.55) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.55/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.55/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.55/NOTICE)

## [1.163.0-dev.54](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.53...v1.163.0-dev.54) (2026-12-24)


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.54/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.54/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.54/NOTICE)

## [1.163.0-dev.53](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.52...v1.163.0-dev.53) (2026-12-24)

### 🐛 Bug Fixes

* **ci:** validate audited Zalo preview targets in generated catalog ([d39a885](https://github.com/k4z3x0r/kazexor-patches/commit/d39a8854aa227034e882443680ee87613b7bee66))
* **ci:** verify exact Zalo ARM64 preview targets ([7b6db4c](https://github.com/k4z3x0r/kazexor-patches/commit/7b6db4c71ad022bf513ff9a14603705d43a8bc16))
* **zalo:** port selected-photo preview and verify exact targets ([36d964b](https://github.com/k4z3x0r/kazexor-patches/commit/36d964b9e17de32d6dfead7ea2c276914d60daf8))
* **zalo:** preview compact birthday cards on 261202903 ([f3d3596](https://github.com/k4z3x0r/kazexor-patches/commit/f3d3596b8c993c0624a0b178e5467f33a3d0c732))
* **zalo:** preview launcher label on 261202903 ([ed2e6fc](https://github.com/k4z3x0r/kazexor-patches/commit/ed2e6fc7a0a8ef5cca969548a956186122a6088e))
* **zalo:** preview quiet reaction picker on 261202903 ([9ea6043](https://github.com/k4z3x0r/kazexor-patches/commit/9ea6043a1390f9db60b335d029efb1a52ecb198c))
* **zalo:** preview resource accessibility patches on 261202903 ([0ddd442](https://github.com/k4z3x0r/kazexor-patches/commit/0ddd442e74b9984173f6c564a73b01f9a1741ecc))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.53/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.53/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.53/NOTICE)

## [1.163.0-dev.52](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.51...v1.163.0-dev.52) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** preserve contact search rows with aliased profiles ([9931664](https://github.com/k4z3x0r/kazexor-patches/commit/9931664a85c7774f6f766d9bec8dd8a1230a691e))
* **zalo:** restore default optical liquid glass surfaces ([7272471](https://github.com/k4z3x0r/kazexor-patches/commit/7272471fc504a227c542f4697ee41c230fcca236))
* **zalo:** use shared chat bubble glass descriptor ([e956ba5](https://github.com/k4z3x0r/kazexor-patches/commit/e956ba5b2cc84baa4fd29c7c6bd5a7e469475fa0))


### Nguồn mã của bản phát hành / Release credits

[Bảng ghi công tiếng Việt](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.52/docs/PATCH_CREDITS.md) · [English credits](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.52/docs/PATCH_CREDITS.en.md) · [NOTICE](https://github.com/k4z3x0r/kazexor-patches/blob/v1.163.0-dev.52/NOTICE)

## [1.163.0-dev.51](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.50...v1.163.0-dev.51) (2026-12-24)

### 🐛 Bug Fixes

* require granted audio documents and bound portrait rows ([19c5262](https://github.com/k4z3x0r/kazexor-patches/commit/19c5262514774a71fc9693ee44bde4287469a9a9))

## [1.163.0-dev.50](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.49...v1.163.0-dev.50) (2026-12-24)

### 🐛 Bug Fixes

* **zalo:** regenerate diagnostics and check before Android build ([4f2d020](https://github.com/k4z3x0r/kazexor-patches/commit/4f2d020044d7cc9860d5485f251e126825651fdc))
* **zalo:** verify all 85 catalog rows in diagnostics tests ([6dd2992](https://github.com/k4z3x0r/kazexor-patches/commit/6dd2992e900a74051b997e8d51e5b0f25d8000b2))

## [1.163.0-dev.49](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.48...v1.163.0-dev.49) (2026-12-24)

### ✨ New Features

* **zalo:** add six opt-in accessibility and appearance patches ([132fdff](https://github.com/k4z3x0r/kazexor-patches/commit/132fdffc5d4698b12958ad6cb11e1bf54d428393))
* **zalo:** reuse gallery preview and harden locale fallback ([5225af9](https://github.com/k4z3x0r/kazexor-patches/commit/5225af90d3227f67890b72af5ba490e2a2c4f782))

### 🐛 Bug Fixes

* **zalo:** add coroutine API to stock fixture test classpath ([a615bae](https://github.com/k4z3x0r/kazexor-patches/commit/a615bae530c34c62f8516b07bd7cb426689065c0))
* **zalo:** restore chat tone access and refine reaction and mention controls ([404df08](https://github.com/k4z3x0r/kazexor-patches/commit/404df084de0f8b2aac8fc291cfd6e64098c1b025))
* **zalo:** synchronize catalog and diagnostics for dev release ([6772c5c](https://github.com/k4z3x0r/kazexor-patches/commit/6772c5c51392b896b6a3b552bc64aa79eaaa6a4c))

## [1.163.0-dev.48](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.47...v1.163.0-dev.48) (2026-12-24)

### ✨ New Features

* **locket:** show byte count for prepared photo uploads ([837fffb](https://github.com/k4z3x0r/kazexor-patches/commit/837fffbef745beb14d95f9b62c6f1bb1ba5ba0dc))

## [1.163.0-dev.47](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.46...v1.163.0-dev.47) (2026-12-24)

### ✨ New Features

* **locket:** show byte count for staged video uploads ([d21e526](https://github.com/k4z3x0r/kazexor-patches/commit/d21e526eeb4641eb89ef248bb22f8aab7c1f0d68))

## [1.163.0-dev.46](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.45...v1.163.0-dev.46) (2026-12-24)

### ✨ New Features

* **locket:** label camera models in local Studio JPEG copies ([2f5d7c7](https://github.com/k4z3x0r/kazexor-patches/commit/2f5d7c769de6468bb8180164f34ee60904e9fd81))
* **locket:** restore pocket shutter protection for build 688 ([f676f79](https://github.com/k4z3x0r/kazexor-patches/commit/f676f79eb63fd81b063672db6a82ae1702ec7e2b))

### 🐛 Bug Fixes

* **locket:** sync pocket shutter feature count in extension tests ([e541fdc](https://github.com/k4z3x0r/kazexor-patches/commit/e541fdcca918c1057fee17dbf2540d496d58ac8b))

## [1.163.0-dev.45](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.44...v1.163.0-dev.45) (2026-12-24)

### ✨ New Features

* **locket:** restore offline bilingual caption lookup ([2a9b633](https://github.com/k4z3x0r/kazexor-patches/commit/2a9b6332e08993ed9f674a037fe196cad3bbbe46))

## [1.163.0-dev.44](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.43...v1.163.0-dev.44) (2026-12-24)

### ✨ New Features

* **locket:** cap camera JPEG output on build 688 ([0ac405e](https://github.com/k4z3x0r/kazexor-patches/commit/0ac405ea879220224e9f97b8e317496a1507314f))

## [1.163.0-dev.43](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.42...v1.163.0-dev.43) (2026-12-24)

### ✨ New Features

* **locket:** restore profile contact masking on build 688 ([6550b0a](https://github.com/k4z3x0r/kazexor-patches/commit/6550b0aeaaf95d2aeddd985fda1005c6ea4dd974))

## [1.163.0-dev.42](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.41...v1.163.0-dev.42) (2026-12-24)

### ✨ New Features

* **locket:** restore monthly media ZIP export ([1ccd222](https://github.com/k4z3x0r/kazexor-patches/commit/1ccd2226aaa21f5b6cf8a69cc64454c83c1cc1d8))

## [1.163.0-dev.41](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.40...v1.163.0-dev.41) (2026-12-24)

### ✨ New Features

* **locket:** restore local film strip and photo sharing ([0dfab82](https://github.com/k4z3x0r/kazexor-patches/commit/0dfab82b66265caf1fad0c8845bf3a309d42ef0f))

### 🐛 Bug Fixes

* **locket:** synchronize feature matrix with restored patches ([7682da8](https://github.com/k4z3x0r/kazexor-patches/commit/7682da841d5717c9186fa811486f4a435865ffa1))
* **locket:** update portfolio patch count assertion ([36af603](https://github.com/k4z3x0r/kazexor-patches/commit/36af60351e60f9d877c1e3efe50d3b7efba39745))

## [1.163.0-dev.40](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.39...v1.163.0-dev.40) (2026-12-23)

### ✨ New Features

* **locket:** integrate camera and media improvements for build 688 ([4509fe1](https://github.com/k4z3x0r/kazexor-patches/commit/4509fe12344008c80ec49b6ad3de6d804e4de371))

### 🐛 Bug Fixes

* **locket:** preserve Java 8 compatibility when writing reel frames ([cb15350](https://github.com/k4z3x0r/kazexor-patches/commit/cb15350744843fdc72cb88d3bd1ad9b73c91f12a))

## [1.163.0-dev.39](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.38...v1.163.0-dev.39) (2026-12-23)

### ✨ New Features

* **capcut:** add creator accessibility and isolated workspace for 20.8.0 ([e7e82b7](https://github.com/k4z3x0r/kazexor-patches/commit/e7e82b7d27eeaf542168680a3c2f7417d387d777))

### 🐛 Bug Fixes

* **capcut:** align catalog, provenance and audit with both 20.8.0 patches ([7dfd57b](https://github.com/k4z3x0r/kazexor-patches/commit/7dfd57b4b216a7fe12105e7cf70fd245f56030db))
* **capcut:** register Google Play version source for compatibility reports ([7ef61c4](https://github.com/k4z3x0r/kazexor-patches/commit/7ef61c4de5ef028fd86da146ecdf030988412b9b))

## [1.163.0-dev.38](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.37...v1.163.0-dev.38) (2026-12-23)

### ✨ New Features

* **zalo:** separate inbox birthday decorations and chat camera controls ([d2f2cc8](https://github.com/k4z3x0r/kazexor-patches/commit/d2f2cc88685d064ec4383d3774fabdd61e3fb4ec))

## [1.163.0-dev.37](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.36...v1.163.0-dev.37) (2026-12-23)

### ✨ New Features

* **zalo:** control notification media previews and reduce Story motion ([297b3d0](https://github.com/k4z3x0r/kazexor-patches/commit/297b3d06029895816b8e6cab530311210f9fb9bd))

## [1.163.0-dev.36](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.35...v1.163.0-dev.36) (2026-12-23)

### ✨ New Features

* **zalo:** offer the native photo blur brush and limit feed detail preloading ([fa51ac6](https://github.com/k4z3x0r/kazexor-patches/commit/fa51ac6542a6785203b316b8b6be555669ebdc89))

## [1.163.0-dev.35](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.34...v1.163.0-dev.35) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** validate explicit read receipt owners and isolate malformed rows ([a97894b](https://github.com/k4z3x0r/kazexor-patches/commit/a97894b426a318bf894ac317e19c99d1bd27a2cd))

## [1.163.0-dev.34](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.33...v1.163.0-dev.34) (2026-12-23)

### ✨ New Features

* **zalo:** request microphone mute once for listed direct calls after connection ([f3c8a7e](https://github.com/k4z3x0r/kazexor-patches/commit/f3c8a7ef97376554442be1fb601444fdfb9f59f0))

## [1.163.0-dev.33](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.32...v1.163.0-dev.33) (2026-12-23)

### ✨ New Features

* **zalo:** independently hide viewer thumbnails and clipboard link prompts ([f87b7de](https://github.com/k4z3x0r/kazexor-patches/commit/f87b7de1895d0cec8a0c237b634a59efcc22c0ef))

## [1.163.0-dev.32](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.31...v1.163.0-dev.32) (2026-12-23)

### ✨ New Features

* **zalo:** review Morphe selections, provenance and manual session results offline ([bdb7f65](https://github.com/k4z3x0r/kazexor-patches/commit/bdb7f65300ef77556f00b2d3d6ef8405c8d9544c))

## [1.163.0-dev.31](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.30...v1.163.0-dev.31) (2026-12-23)

### ✨ New Features

* **zalo:** customize text bubble width and vertical spacing independently ([dac00d6](https://github.com/k4z3x0r/kazexor-patches/commit/dac00d659603569cc298f81e2337acc1793937b8))

## [1.163.0-dev.30](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.29...v1.163.0-dev.30) (2026-12-23)

### ✨ New Features

* **zalo:** open an exact original message from the local calendar ([479bc40](https://github.com/k4z3x0r/kazexor-patches/commit/479bc40bade5709e5971d0dda3147c65a2c215b9))

## [1.163.0-dev.29](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.28...v1.163.0-dev.29) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** open the expanded emoji sheet before native menu dismissal ([#399](https://github.com/k4z3x0r/kazexor-patches/issues/399)) ([acc956d](https://github.com/k4z3x0r/kazexor-patches/commit/acc956d5b24b4f717e0024dcc49f2e52a95754d9))

## [1.163.0-dev.28](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.27...v1.163.0-dev.28) (2026-12-23)

### ✨ New Features

* **zalo:** limit outgoing transcode bitrate manually, on metered networks or under heat ([1fd2e6c](https://github.com/k4z3x0r/kazexor-patches/commit/1fd2e6ce3fcca67ebfcb33364ebdf71189de7fd1))

### 🐛 Bug Fixes

* **zalo:** attribute outgoing video controls to their diagnostic owner ([beaa71d](https://github.com/k4z3x0r/kazexor-patches/commit/beaa71db1cadd5ec03605de96170f68b30d59d83))

## [1.163.0-dev.27](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.26...v1.163.0-dev.27) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** trim and preview guarded voice notes before explicit send ([2142c53](https://github.com/k4z3x0r/kazexor-patches/commit/2142c535e071186033fa0e414e59ed58f3b39f23))

## [1.163.0-dev.26](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.25...v1.163.0-dev.26) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** add reversible AMOLED surfaces to the live OLED controls ([56a9bef](https://github.com/k4z3x0r/kazexor-patches/commit/56a9befb00b7f541fedb5a6385aa614147a95170))

## [1.163.0-dev.25](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.24...v1.163.0-dev.25) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** align avatar switches, preview all colors and respect reduced motion ([c8f0504](https://github.com/k4z3x0r/kazexor-patches/commit/c8f0504c288c334590486f47cffb5a8093c74686))

## [1.163.0-dev.24](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.23...v1.163.0-dev.24) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** review selected photo text locally and match seasonal Personal cards ([41cff92](https://github.com/k4z3x0r/kazexor-patches/commit/41cff92a9337c040c2b4d19566544d840a217655))

## [1.163.0-dev.23](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.22...v1.163.0-dev.23) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** recheck guarded recipients and flag sensitive media filenames ([f2e2be2](https://github.com/k4z3x0r/kazexor-patches/commit/f2e2be288cac9f87a1c21157cd573de6057824c2))

## [1.163.0-dev.22](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.21...v1.163.0-dev.22) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** preserve native pane bounds and add opt-in background diagnostics ([7295a10](https://github.com/k4z3x0r/kazexor-patches/commit/7295a10a93e01b99a7fcbe49484820a2387c77ac))

## [1.163.0-dev.21](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.20...v1.163.0-dev.21) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** require explicit peek receipts and expire only opted-in checked copies ([30b6395](https://github.com/k4z3x0r/kazexor-patches/commit/30b6395fe0971b3b6188b538a6b62014da276d22))

## [1.163.0-dev.20](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.19...v1.163.0-dev.20) (2026-12-23)

### ✨ New Features

* **zalo:** trim, normalize and preview a private AAC voice copy before saving ([281b60d](https://github.com/k4z3x0r/kazexor-patches/commit/281b60d1466787779ef985ab597f97ce08f6d3fb))

## [1.163.0-dev.19](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.18...v1.163.0-dev.19) (2026-12-23)

## [1.163.0-dev.18](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.17...v1.163.0-dev.18) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** bind activity tracking to the current application instance ([d881bbf](https://github.com/k4z3x0r/kazexor-patches/commit/d881bbfe7ea25570aa33e88e6e0b427f42813695))
* **zalo:** reject background dialog owners and summarize startup and recent app exits ([50aee66](https://github.com/k4z3x0r/kazexor-patches/commit/50aee66c7b1887baeab37f42b236a2cd828a7f8f))

## [1.163.0-dev.17](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.16...v1.163.0-dev.17) (2026-12-23)

### ✨ New Features

* **zalo:** compare and save a chosen JPEG or WebP encode without modifying the source ([236ad23](https://github.com/k4z3x0r/kazexor-patches/commit/236ad23edb74c961869d4c0d4cc5eeb5e9de516c))

## [1.163.0-dev.16](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.15...v1.163.0-dev.16) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** keep emoji dialogs and reactions bound to their originating window ([b5cc2f2](https://github.com/k4z3x0r/kazexor-patches/commit/b5cc2f21ba6f1a3247b1a4b5cae0d66907a274c4)), references [#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)

## [1.163.0-dev.15](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.14...v1.163.0-dev.15) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** route Personal list exits through filters and add scoped viewer speed ([9cdb4d4](https://github.com/k4z3x0r/kazexor-patches/commit/9cdb4d4cfabb3d72a5f23a172b2ffc29c784fbb0)), references [#397](https://github.com/k4z3x0r/kazexor-patches/issues/397)

## [1.163.0-dev.14](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.13...v1.163.0-dev.14) (2026-12-23)

### ✨ New Features

* **zalo:** compare two local chat photos privately before export ([f597fe9](https://github.com/k4z3x0r/kazexor-patches/commit/f597fe9418fa353ebda201d1c572cb313374b1c5))

## [1.163.0-dev.13](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.12...v1.163.0-dev.13) (2026-12-23)

### ✨ New Features

* **zalo:** scope camera and pasted photo preferences to each conversation ([b8d3e08](https://github.com/k4z3x0r/kazexor-patches/commit/b8d3e086349b22750a70ec1d2b58b06ba51f6466))

## [1.163.0-dev.12](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.11...v1.163.0-dev.12) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** filter typed profile and compact message results by conversation owner ([f5074c0](https://github.com/k4z3x0r/kazexor-patches/commit/f5074c0088268f905facdb75c51aee962a319b79))

## [1.163.0-dev.11](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.10...v1.163.0-dev.11) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** compose glass, contrast and custom bubble colors in one draw ([b48081c](https://github.com/k4z3x0r/kazexor-patches/commit/b48081c6d239b952e19f6312c6193ed0d2edd384))

## [1.163.0-dev.10](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.9...v1.163.0-dev.10) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** target the opposite voice mode segment for TalkBack ([47c896f](https://github.com/k4z3x0r/kazexor-patches/commit/47c896fe7e826937d1f45c284227f969c61ca1bb))

## [1.163.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.8...v1.163.0-dev.9) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** filter locked contacts and blocked OAs from recent search on reload ([358571e](https://github.com/k4z3x0r/kazexor-patches/commit/358571eabe2ee012dd64ed07a927bc2aa63ee77b))

## [1.163.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.7...v1.163.0-dev.8) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** dispatch message actions from the native item tap callback ([b18a97d](https://github.com/k4z3x0r/kazexor-patches/commit/b18a97dfcb996d76a68ce30a49937130dc2c5364))

## [1.163.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.6...v1.163.0-dev.7) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** scope voice exports to the selected message and report local operation outcomes ([e35f685](https://github.com/k4z3x0r/kazexor-patches/commit/e35f685a11a182e598f76d420d8e1588790a84d3))

## [1.163.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.5...v1.163.0-dev.6) (2026-12-23)

### ✨ New Features

* **zalo:** export selected chat photos and control JPEG capture time retention ([4f50dd2](https://github.com/k4z3x0r/kazexor-patches/commit/4f50dd231e2554970faa0c2bfd45d98095a46310))

## [1.163.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.4...v1.163.0-dev.5) (2026-12-23)

### 🐛 Bug Fixes

* **catalog:** distinguish the verified restoration from historical holds ([6e4e422](https://github.com/k4z3x0r/kazexor-patches/commit/6e4e4229b5f44d0ed6334268d1bc61eb7e775482))
* **zalo:** resolve inbox rows once, attach standalone tag pills and guard paused bookmarks ([166e91c](https://github.com/k4z3x0r/kazexor-patches/commit/166e91c855218e7a42a2ab4bf2de4efd57de1923))

## [1.163.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.3...v1.163.0-dev.4) (2026-12-23)

### ✨ New Features

* **zalo:** protect bookmark search and add notes, highlight groups and reply reminders ([665255a](https://github.com/k4z3x0r/kazexor-patches/commit/665255a75aaa86790f554736db275aaae10ba939))

## [1.163.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.2...v1.163.0-dev.3) (2026-12-23)

### ✨ New Features

* **zalo:** preview portable glass styles and measure adaptive performance ([b78852a](https://github.com/k4z3x0r/kazexor-patches/commit/b78852afbfdf19814a4713b5d5df491314d882df))

## [1.163.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.163.0-dev.1...v1.163.0-dev.2) (2026-12-23)

### ✨ New Features

* **photos:** localize PhotosI18n labels in zh-CN ([ba67d90](https://github.com/k4z3x0r/kazexor-patches/commit/ba67d9072fa4a278534b24f0852891fad90d48f3))
* restore Google Photos and Netflix with four-app attribution and opt-in controls ([ed53db1](https://github.com/k4z3x0r/kazexor-patches/commit/ed53db18354c85eb3ccac14e51956375a9621568))
* **zalo:** add scoped draft templates, calendar review and safer clipboard and translation controls ([feb509d](https://github.com/k4z3x0r/kazexor-patches/commit/feb509d55412c87bf23e3cb321936fdb1ec74ffa))
* **zalo:** include all 14 Lab selections in the standard 26.12.01 bundle ([5f8a317](https://github.com/k4z3x0r/kazexor-patches/commit/5f8a31735e1c3a340513d5a8649f8d1cbac8c8ac))
* **zalo:** restore 26.12.01 Lab integrations and research catalog [zalo-901-preview] ([9c20bf7](https://github.com/k4z3x0r/kazexor-patches/commit/9c20bf7bdeea2c9d44c43bcc20882534fe4bddcb))

### 🐛 Bug Fixes

* credit and quarantine two launcher edits and verify the 85-patch catalog ([43d9127](https://github.com/k4z3x0r/kazexor-patches/commit/43d9127dec75b92d3a2aad2ae9153f179b85beea))
* narrow the Morphe catalog and quarantine unverified patches ([d09ba3c](https://github.com/k4z3x0r/kazexor-patches/commit/d09ba3c57dc7c0c01c2bd4293159f429c2320ec7))
* **photos:** align remaining zh-CN product terms ([9df9b6e](https://github.com/k4z3x0r/kazexor-patches/commit/9df9b6e1eb4d2ae3f02b03a91a43af1109b8d14c))
* **photos:** resolve zh-CN translation review findings ([fc2b491](https://github.com/k4z3x0r/kazexor-patches/commit/fc2b491030d2d527c18827f513392df40fc6368e))
* restore four-app catalog, credit Locket sources and target Zalo 26.12.01 ([23c3a28](https://github.com/k4z3x0r/kazexor-patches/commit/23c3a2822ba87dd1a6c69d8ac3a863d1efc0475c))
* **tests:** exercise opt-in Photos and Zalo settings explicitly ([2b52c9b](https://github.com/k4z3x0r/kazexor-patches/commit/2b52c9b2322964778da64cc12a73f94d7bc8d778))
* verify patch provenance and device launches, correct Photos 8.4 minimum SDK ([6adc797](https://github.com/k4z3x0r/kazexor-patches/commit/6adc7972b76dff863c73af3e1479a0f515f2d756))
* **zalo:** bind call prompts to floating chats and refine call filtering and glass [zalo-901-preview] ([1c5aa82](https://github.com/k4z3x0r/kazexor-patches/commit/1c5aa824260707ae31b37e2e57bfbf3d5c72122b))
* **zalo:** connect scheduled drafts, consent prompts, cache review and patch diagnostics ([2b7ae0a](https://github.com/k4z3x0r/kazexor-patches/commit/2b7ae0ab4e23e795983b87b949859ddbdb997a43))
* **zalo:** open emoji picker from chat heads, brighten sheet, add "All" tab ([#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)) ([9e4d425](https://github.com/k4z3x0r/kazexor-patches/commit/9e4d42503ef4bfccad6ea8a8d13c33002d37ee29))
* **zalo:** verify 65 restored patches and 14 research selections [zalo-901-preview] ([fcc2d05](https://github.com/k4z3x0r/kazexor-patches/commit/fcc2d05bb270719dafd3d5bf0a011e1c5eae6429))

## [1.160.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.0...v1.160.0) (2026-12-23)

### ✨ New Features

* **Locket:** add local media studio, ZIP bulk save and native configuration controls ([660a6e7](https://github.com/k4z3x0r/kazexor-patches/commit/660a6e78d3280e2015f5964c33135539c6446fca))
* **photos:** localize PhotosI18n labels in zh-CN ([ba67d90](https://github.com/k4z3x0r/kazexor-patches/commit/ba67d9072fa4a278534b24f0852891fad90d48f3))
* restore Google Photos and Netflix with four-app attribution and opt-in controls ([ed53db1](https://github.com/k4z3x0r/kazexor-patches/commit/ed53db18354c85eb3ccac14e51956375a9621568))
* **zalo:** include all 14 Lab selections in the standard 26.12.01 bundle ([5f8a317](https://github.com/k4z3x0r/kazexor-patches/commit/5f8a31735e1c3a340513d5a8649f8d1cbac8c8ac))
* **zalo:** restore 26.12.01 Lab integrations and research catalog [zalo-901-preview] ([9c20bf7](https://github.com/k4z3x0r/kazexor-patches/commit/9c20bf7bdeea2c9d44c43bcc20882534fe4bddcb))

### 🐛 Bug Fixes

* **ci,zalo:** sync 2-app catalog files and harden Zalo 26.12.02 menu & monogram ([#343](https://github.com/k4z3x0r/kazexor-patches/issues/343)) ([6d5d674](https://github.com/k4z3x0r/kazexor-patches/commit/6d5d674c80cd837f339ded9819e8dcf232badd07))
* credit and quarantine two launcher edits and verify the 85-patch catalog ([43d9127](https://github.com/k4z3x0r/kazexor-patches/commit/43d9127dec75b92d3a2aad2ae9153f179b85beea))
* **locket:** align Android requirements and gate live studio controls ([94bad88](https://github.com/k4z3x0r/kazexor-patches/commit/94bad88888e18329cfb612ecff003d6e7053f6c1))
* **locket:** hide disconnected switches and verify the attribution screen ([19abbf7](https://github.com/k4z3x0r/kazexor-patches/commit/19abbf7a9596743780c2dd60c8237a4308a168b5))
* **locket:** keep attribution in repository and bundle notices outside Settings ([9472849](https://github.com/k4z3x0r/kazexor-patches/commit/947284909f0a8e23acf74566d9dc5de4bb98eb96))
* **locket:** launch quick settings tile on Android 14 and newer ([cd6c3e3](https://github.com/k4z3x0r/kazexor-patches/commit/cd6c3e3095948ee89d595564fc9fe1b93aeeecb8))
* **locket:** match minimum SDK to stock 2.6.0 build 684 ([832415c](https://github.com/k4z3x0r/kazexor-patches/commit/832415c2395b492336f874a0d44e3f7bbea98007))
* **Locket:** open Aurora from the profile dialog and handle widget updates ([104949d](https://github.com/k4z3x0r/kazexor-patches/commit/104949d1522d9be5172cbd63335a8ae0bee07ae9))
* **locket:** reject already patched APKs before adding a second settings hub ([36530bd](https://github.com/k4z3x0r/kazexor-patches/commit/36530bddb9412e2f2ac22bcd214c16346d997ba3))
* **locket:** replace stale language pack and honor selected feature language ([cb325c6](https://github.com/k4z3x0r/kazexor-patches/commit/cb325c642f5d7e13c0f87c4a0acec88b3a9497aa))
* **locket:** restore feature registry attribution and enforce strict provenance in CI ([d6c2c6c](https://github.com/k4z3x0r/kazexor-patches/commit/d6c2c6c3d5e748714a92f5a6048b53167975fa1e))
* **locket:** restore historical credits and hold distribution pending source review ([bfa8983](https://github.com/k4z3x0r/kazexor-patches/commit/bfa89834bc408fcacab44af9d75575f5af67ce92))
* **locket:** restore host window settings and preserve secret notification visibility ([dbc59be](https://github.com/k4z3x0r/kazexor-patches/commit/dbc59be0db862e19f628227007ca37a0e58a9ffa))
* narrow the Morphe catalog and quarantine unverified patches ([d09ba3c](https://github.com/k4z3x0r/kazexor-patches/commit/d09ba3c57dc7c0c01c2bd4293159f429c2320ec7))
* **notices:** package license texts and verify historical release sources ([1789b5f](https://github.com/k4z3x0r/kazexor-patches/commit/1789b5ff3a4f7be5762d6921d12d49c56a9e7eb6))
* **photos:** align remaining zh-CN product terms ([9df9b6e](https://github.com/k4z3x0r/kazexor-patches/commit/9df9b6e1eb4d2ae3f02b03a91a43af1109b8d14c))
* **photos:** resolve zh-CN translation review findings ([fc2b491](https://github.com/k4z3x0r/kazexor-patches/commit/fc2b491030d2d527c18827f513392df40fc6368e))
* **photos:** WAL-aware DB selection, exact dedup-key delta, and analytics totals ([603aed9](https://github.com/k4z3x0r/kazexor-patches/commit/603aed9c0cd196f9735c7d0083ad29e4c2b80a03))
* preserve Locket controls and PIN checks and select live Zalo menu hosts ([ca7d342](https://github.com/k4z3x0r/kazexor-patches/commit/ca7d342f3f43deb774f4207602def8b042f691bf))
* preserve Morphe notices in both apps and document historical Locket credits ([97ba122](https://github.com/k4z3x0r/kazexor-patches/commit/97ba122ece7be9fecdc385569ca6010a2bc44279))
* restore four-app catalog, credit Locket sources and target Zalo 26.12.01 ([23c3a28](https://github.com/k4z3x0r/kazexor-patches/commit/23c3a2822ba87dd1a6c69d8ac3a863d1efc0475c))
* **spotify,duolingo:** expand OLED surface palette ([#324](https://github.com/k4z3x0r/kazexor-patches/issues/324)) and fix Dalvik localRegs register clobber ([#296](https://github.com/k4z3x0r/kazexor-patches/issues/296)) ([f55181e](https://github.com/k4z3x0r/kazexor-patches/commit/f55181ed815e0966f931d5874618caccfe95075f)), references [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [d9/#e6121212](https://github.com/k4z3x0r/kazexor-patches/issues/e6121212)
* **tests:** exercise opt-in Photos and Zalo settings explicitly ([2b52c9b](https://github.com/k4z3x0r/kazexor-patches/commit/2b52c9b2322964778da64cc12a73f94d7bc8d778))
* verify patch provenance and device launches, correct Photos 8.4 minimum SDK ([6adc797](https://github.com/k4z3x0r/kazexor-patches/commit/6adc7972b76dff863c73af3e1479a0f515f2d756))
* **zalo:** bind call prompts to floating chats and refine call filtering and glass [zalo-901-preview] ([1c5aa82](https://github.com/k4z3x0r/kazexor-patches/commit/1c5aa824260707ae31b37e2e57bfbf3d5c72122b))
* **zalo:** harden MessageMenuRegistry Activity extraction, main-thread click dispatch, and dismiss fallback ([#314](https://github.com/k4z3x0r/kazexor-patches/issues/314)) ([b3960b3](https://github.com/k4z3x0r/kazexor-patches/commit/b3960b31c207b969bdbc98ced936d3a5dc09e490))
* **zalo:** open emoji picker from chat heads, brighten sheet, add "All" tab ([#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)) ([9e4d425](https://github.com/k4z3x0r/kazexor-patches/commit/9e4d42503ef4bfccad6ea8a8d13c33002d37ee29))
* **zalo:** verify 65 restored patches and 14 research selections [zalo-901-preview] ([fcc2d05](https://github.com/k4z3x0r/kazexor-patches/commit/fcc2d05bb270719dafd3d5bf0a011e1c5eae6429))

## [1.163.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.162.0...v1.163.0-dev.1) (2026-12-23)

### ✨ New Features

* **zalo:** include all 14 Lab selections in the standard 26.12.01 bundle ([71cc45c](https://github.com/k4z3x0r/kazexor-patches/commit/71cc45cd51ac8f8ef5296ee625c23f16c6217c83))

## [1.162.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.161.0...v1.162.0) (2026-12-23)

### ✨ New Features

* **zalo:** restore 26.12.01 Lab integrations and research catalog [zalo-901-preview] ([cb1a588](https://github.com/k4z3x0r/kazexor-patches/commit/cb1a5884f9f6508e2ba39c112cd47020f8057914))

### 🐛 Bug Fixes

* restore four-app catalog, credit Locket sources and target Zalo 26.12.01 ([ec51f34](https://github.com/k4z3x0r/kazexor-patches/commit/ec51f34f7518e318a46a3140f6af83056e126e36))
* **zalo:** verify 65 restored patches and 14 research selections [zalo-901-preview] ([d4f51db](https://github.com/k4z3x0r/kazexor-patches/commit/d4f51db25d61e069cde883b8c20a69f126a39070))

## [1.161.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0...v1.161.0) (2026-12-23)

### ✨ New Features

* **photos:** localize PhotosI18n labels in zh-CN ([6edadab](https://github.com/k4z3x0r/kazexor-patches/commit/6edadab9c14238bfd0ffb1d4db134cab9dd54050))

### 🐛 Bug Fixes

* credit and quarantine two launcher edits and verify the 85-patch catalog ([25c1d9b](https://github.com/k4z3x0r/kazexor-patches/commit/25c1d9b861767b5df2b23eefda3dd6c49ed55439))
* narrow the Morphe catalog and quarantine unverified patches ([214b85f](https://github.com/k4z3x0r/kazexor-patches/commit/214b85f9e482b3dabde08234aa21ef4fcf1ee667))
* **photos:** align remaining zh-CN product terms ([9f7114c](https://github.com/k4z3x0r/kazexor-patches/commit/9f7114c68aabedef83f3677534926b9ad4cf878d))
* **photos:** resolve zh-CN translation review findings ([d715635](https://github.com/k4z3x0r/kazexor-patches/commit/d7156359af9a167b8057dd3219d2bbd0ee67fd79))
* verify patch provenance and device launches, correct Photos 8.4 minimum SDK ([31a2ef1](https://github.com/k4z3x0r/kazexor-patches/commit/31a2ef14f841f9407ace7de56dd3d51d8590fc28))
* **zalo:** bind call prompts to floating chats and refine call filtering and glass [zalo-901-preview] ([573c8b4](https://github.com/k4z3x0r/kazexor-patches/commit/573c8b4c48cb6cce87ef7c702b7d30f977deabe2))

## [1.161.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.1-dev.4...v1.161.0-dev.1) (2026-12-23)

### ✨ New Features

* **photos:** localize PhotosI18n labels in zh-CN ([6edadab](https://github.com/k4z3x0r/kazexor-patches/commit/6edadab9c14238bfd0ffb1d4db134cab9dd54050))

### 🐛 Bug Fixes

* **photos:** align remaining zh-CN product terms ([9f7114c](https://github.com/k4z3x0r/kazexor-patches/commit/9f7114c68aabedef83f3677534926b9ad4cf878d))
* **photos:** resolve zh-CN translation review findings ([d715635](https://github.com/k4z3x0r/kazexor-patches/commit/d7156359af9a167b8057dd3219d2bbd0ee67fd79))

## [1.160.1-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.1-dev.3...v1.160.1-dev.4) (2026-12-23)

### 🐛 Bug Fixes

* **zalo:** bind call prompts to floating chats and refine call filtering and glass [zalo-901-preview] ([573c8b4](https://github.com/k4z3x0r/kazexor-patches/commit/573c8b4c48cb6cce87ef7c702b7d30f977deabe2))

## [1.160.1-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.1-dev.2...v1.160.1-dev.3) (2026-12-23)

## [1.160.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.1-dev.1...v1.160.1-dev.2) (2026-12-22)

### 🐛 Bug Fixes

* credit and quarantine two launcher edits and verify the 85-patch catalog ([25c1d9b](https://github.com/k4z3x0r/kazexor-patches/commit/25c1d9b861767b5df2b23eefda3dd6c49ed55439))
* narrow the Morphe catalog and quarantine unverified patches ([214b85f](https://github.com/k4z3x0r/kazexor-patches/commit/214b85f9e482b3dabde08234aa21ef4fcf1ee667))

## [1.160.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0...v1.160.1-dev.1) (2026-12-21)

### 🐛 Bug Fixes

* verify patch provenance and device launches, correct Photos 8.4 minimum SDK ([31a2ef1](https://github.com/k4z3x0r/kazexor-patches/commit/31a2ef14f841f9407ace7de56dd3d51d8590fc28))

## 1.160.0 · earlier development changelog entry (2026-12-21)

### ✨ New Features

* **Locket:** add local media studio, ZIP bulk save and native configuration controls ([660a6e7](https://github.com/k4z3x0r/kazexor-patches/commit/660a6e78d3280e2015f5964c33135539c6446fca))
* restore Google Photos and Netflix with four-app attribution and opt-in controls ([d41c0ed](https://github.com/k4z3x0r/kazexor-patches/commit/d41c0ed067e2d8396e234f6274ab7740bbbfcbfb))

### 🐛 Bug Fixes

* **ci,zalo:** sync 2-app catalog files and harden Zalo 26.12.02 menu & monogram ([#343](https://github.com/k4z3x0r/kazexor-patches/issues/343)) ([6d5d674](https://github.com/k4z3x0r/kazexor-patches/commit/6d5d674c80cd837f339ded9819e8dcf232badd07))
* **locket:** align Android requirements and gate live studio controls ([94bad88](https://github.com/k4z3x0r/kazexor-patches/commit/94bad88888e18329cfb612ecff003d6e7053f6c1))
* **locket:** hide disconnected switches and verify the attribution screen ([19abbf7](https://github.com/k4z3x0r/kazexor-patches/commit/19abbf7a9596743780c2dd60c8237a4308a168b5))
* **locket:** keep attribution in repository and bundle notices outside Settings ([9472849](https://github.com/k4z3x0r/kazexor-patches/commit/947284909f0a8e23acf74566d9dc5de4bb98eb96))
* **locket:** launch quick settings tile on Android 14 and newer ([cd6c3e3](https://github.com/k4z3x0r/kazexor-patches/commit/cd6c3e3095948ee89d595564fc9fe1b93aeeecb8))
* **locket:** match minimum SDK to stock 2.6.0 build 684 ([832415c](https://github.com/k4z3x0r/kazexor-patches/commit/832415c2395b492336f874a0d44e3f7bbea98007))
* **Locket:** open Aurora from the profile dialog and handle widget updates ([104949d](https://github.com/k4z3x0r/kazexor-patches/commit/104949d1522d9be5172cbd63335a8ae0bee07ae9))
* **locket:** reject already patched APKs before adding a second settings hub ([36530bd](https://github.com/k4z3x0r/kazexor-patches/commit/36530bddb9412e2f2ac22bcd214c16346d997ba3))
* **locket:** replace stale language pack and honor selected feature language ([cb325c6](https://github.com/k4z3x0r/kazexor-patches/commit/cb325c642f5d7e13c0f87c4a0acec88b3a9497aa))
* **locket:** restore feature registry attribution and enforce strict provenance in CI ([d6c2c6c](https://github.com/k4z3x0r/kazexor-patches/commit/d6c2c6c3d5e748714a92f5a6048b53167975fa1e))
* **locket:** restore historical credits and hold distribution pending source review ([bfa8983](https://github.com/k4z3x0r/kazexor-patches/commit/bfa89834bc408fcacab44af9d75575f5af67ce92))
* **locket:** restore host window settings and preserve secret notification visibility ([dbc59be](https://github.com/k4z3x0r/kazexor-patches/commit/dbc59be0db862e19f628227007ca37a0e58a9ffa))
* **notices:** package license texts and verify historical release sources ([1789b5f](https://github.com/k4z3x0r/kazexor-patches/commit/1789b5ff3a4f7be5762d6921d12d49c56a9e7eb6))
* **photos:** WAL-aware DB selection, exact dedup-key delta, and analytics totals ([603aed9](https://github.com/k4z3x0r/kazexor-patches/commit/603aed9c0cd196f9735c7d0083ad29e4c2b80a03))
* preserve Locket controls and PIN checks and select live Zalo menu hosts ([ca7d342](https://github.com/k4z3x0r/kazexor-patches/commit/ca7d342f3f43deb774f4207602def8b042f691bf))
* preserve Morphe notices in both apps and document historical Locket credits ([97ba122](https://github.com/k4z3x0r/kazexor-patches/commit/97ba122ece7be9fecdc385569ca6010a2bc44279))
* **spotify,duolingo:** expand OLED surface palette ([#324](https://github.com/k4z3x0r/kazexor-patches/issues/324)) and fix Dalvik localRegs register clobber ([#296](https://github.com/k4z3x0r/kazexor-patches/issues/296)) ([f55181e](https://github.com/k4z3x0r/kazexor-patches/commit/f55181ed815e0966f931d5874618caccfe95075f)), references [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [d9/#e6121212](https://github.com/k4z3x0r/kazexor-patches/issues/e6121212)
* **tests:** exercise opt-in Photos and Zalo settings explicitly ([6953407](https://github.com/k4z3x0r/kazexor-patches/commit/6953407e1631ee8bce92f50cae06bfa20cd587f7))
* **zalo:** harden MessageMenuRegistry Activity extraction, main-thread click dispatch, and dismiss fallback ([#314](https://github.com/k4z3x0r/kazexor-patches/issues/314)) ([b3960b3](https://github.com/k4z3x0r/kazexor-patches/commit/b3960b31c207b969bdbc98ced936d3a5dc09e490))
* **zalo:** open emoji picker from chat heads, brighten sheet, add "All" tab ([#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)) ([aed95b9](https://github.com/k4z3x0r/kazexor-patches/commit/aed95b9905dea0497689fe9f11f231e289904d56))

## [1.160.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0-dev.5...v1.160.0-dev.6) (2026-12-21)

### 🐛 Bug Fixes

* **tests:** exercise opt-in Photos and Zalo settings explicitly ([6953407](https://github.com/k4z3x0r/kazexor-patches/commit/6953407e1631ee8bce92f50cae06bfa20cd587f7))

## [1.160.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0-dev.4...v1.160.0-dev.5) (2026-12-21)

### ✨ New Features

* restore Google Photos and Netflix with four-app attribution and opt-in controls ([d41c0ed](https://github.com/k4z3x0r/kazexor-patches/commit/d41c0ed067e2d8396e234f6274ab7740bbbfcbfb))

## [1.160.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0-dev.3...v1.160.0-dev.4) (2026-12-21)

## [1.160.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0-dev.2...v1.160.0-dev.3) (2026-12-20)

### 🐛 Bug Fixes

* **zalo:** open emoji picker from chat heads, brighten sheet, add "All" tab ([#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)) ([aed95b9](https://github.com/k4z3x0r/kazexor-patches/commit/aed95b9905dea0497689fe9f11f231e289904d56))

## [1.160.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.160.0-dev.1...v1.160.0-dev.2) (2026-12-20)

### 🐛 Bug Fixes

* **Locket:** open Aurora from the profile dialog and handle widget updates ([104949d](https://github.com/k4z3x0r/kazexor-patches/commit/104949d1522d9be5172cbd63335a8ae0bee07ae9))

## [1.160.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.7...v1.160.0-dev.1) (2026-12-20)

### ✨ New Features

* **Locket:** add local media studio, ZIP bulk save and native configuration controls ([660a6e7](https://github.com/k4z3x0r/kazexor-patches/commit/660a6e78d3280e2015f5964c33135539c6446fca))

## [1.159.1-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.6...v1.159.1-dev.7) (2026-12-20)

### 🐛 Bug Fixes

* **locket:** reject already patched APKs before adding a second settings hub ([36530bd](https://github.com/k4z3x0r/kazexor-patches/commit/36530bddb9412e2f2ac22bcd214c16346d997ba3))

## [1.159.1-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.5...v1.159.1-dev.6) (2026-12-20)

### 🐛 Bug Fixes

* **locket:** launch quick settings tile on Android 14 and newer ([cd6c3e3](https://github.com/k4z3x0r/kazexor-patches/commit/cd6c3e3095948ee89d595564fc9fe1b93aeeecb8))
* preserve Locket controls and PIN checks and select live Zalo menu hosts ([ca7d342](https://github.com/k4z3x0r/kazexor-patches/commit/ca7d342f3f43deb774f4207602def8b042f691bf))

## [1.159.1-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.4...v1.159.1-dev.5) (2026-12-20)

## [1.159.1-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.3...v1.159.1-dev.4) (2026-12-20)

### 🐛 Bug Fixes

* **locket:** keep attribution in repository and bundle notices outside Settings ([9472849](https://github.com/k4z3x0r/kazexor-patches/commit/947284909f0a8e23acf74566d9dc5de4bb98eb96))

## [1.159.1-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.2...v1.159.1-dev.3) (2026-12-20)

### 🐛 Bug Fixes

* **locket:** hide disconnected switches and verify the attribution screen ([19abbf7](https://github.com/k4z3x0r/kazexor-patches/commit/19abbf7a9596743780c2dd60c8237a4308a168b5))
* **locket:** match minimum SDK to stock 2.6.0 build 684 ([832415c](https://github.com/k4z3x0r/kazexor-patches/commit/832415c2395b492336f874a0d44e3f7bbea98007))
* **locket:** replace stale language pack and honor selected feature language ([cb325c6](https://github.com/k4z3x0r/kazexor-patches/commit/cb325c642f5d7e13c0f87c4a0acec88b3a9497aa))
* **locket:** restore feature registry attribution and enforce strict provenance in CI ([d6c2c6c](https://github.com/k4z3x0r/kazexor-patches/commit/d6c2c6c3d5e748714a92f5a6048b53167975fa1e))
* **locket:** restore historical credits and hold distribution pending source review ([bfa8983](https://github.com/k4z3x0r/kazexor-patches/commit/bfa89834bc408fcacab44af9d75575f5af67ce92))
* **locket:** restore host window settings and preserve secret notification visibility ([dbc59be](https://github.com/k4z3x0r/kazexor-patches/commit/dbc59be0db862e19f628227007ca37a0e58a9ffa))
* **notices:** package license texts and verify historical release sources ([1789b5f](https://github.com/k4z3x0r/kazexor-patches/commit/1789b5ff3a4f7be5762d6921d12d49c56a9e7eb6))
* preserve Morphe notices in both apps and document historical Locket credits ([97ba122](https://github.com/k4z3x0r/kazexor-patches/commit/97ba122ece7be9fecdc385569ca6010a2bc44279))

## [1.159.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.1-dev.1...v1.159.1-dev.2) (2026-12-19)

### 🐛 Bug Fixes

* **locket:** align Android requirements and gate live studio controls ([94bad88](https://github.com/k4z3x0r/kazexor-patches/commit/94bad88888e18329cfb612ecff003d6e7053f6c1))

## [1.159.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.0...v1.159.1-dev.1) (2026-12-19)

### 🐛 Bug Fixes

* **ci,zalo:** sync 2-app catalog files and harden Zalo 26.12.02 menu & monogram ([#343](https://github.com/k4z3x0r/kazexor-patches/issues/343)) ([6d5d674](https://github.com/k4z3x0r/kazexor-patches/commit/6d5d674c80cd837f339ded9819e8dcf232badd07))
* **photos:** WAL-aware DB selection, exact dedup-key delta, and analytics totals ([603aed9](https://github.com/k4z3x0r/kazexor-patches/commit/603aed9c0cd196f9735c7d0083ad29e4c2b80a03))
* **spotify,duolingo:** expand OLED surface palette ([#324](https://github.com/k4z3x0r/kazexor-patches/issues/324)) and fix Dalvik localRegs register clobber ([#296](https://github.com/k4z3x0r/kazexor-patches/issues/296)) ([f55181e](https://github.com/k4z3x0r/kazexor-patches/commit/f55181ed815e0966f931d5874618caccfe95075f)), references [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [d9/#e6121212](https://github.com/k4z3x0r/kazexor-patches/issues/e6121212)
* **zalo:** harden MessageMenuRegistry Activity extraction, main-thread click dispatch, and dismiss fallback ([#314](https://github.com/k4z3x0r/kazexor-patches/issues/314)) ([b3960b3](https://github.com/k4z3x0r/kazexor-patches/commit/b3960b31c207b969bdbc98ced936d3a5dc09e490))

## [1.159.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.159.0-dev.1...v1.159.0-dev.2) (2026-12-18)

### 🐛 Bug Fixes

* **photos:** WAL-aware DB selection, exact dedup-key delta, and analytics totals ([603aed9](https://github.com/k4z3x0r/kazexor-patches/commit/603aed9c0cd196f9735c7d0083ad29e4c2b80a03))
* **spotify,duolingo:** expand OLED surface palette ([#324](https://github.com/k4z3x0r/kazexor-patches/issues/324)) and fix Dalvik localRegs register clobber ([#296](https://github.com/k4z3x0r/kazexor-patches/issues/296)) ([f55181e](https://github.com/k4z3x0r/kazexor-patches/commit/f55181ed815e0966f931d5874618caccfe95075f)), references [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [#121212](https://github.com/k4z3x0r/kazexor-patches/issues/121212) [d9/#e6121212](https://github.com/k4z3x0r/kazexor-patches/issues/e6121212)

## [1.159.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.158.0...v1.159.0-dev.1) (2026-12-18)

### ✨ New Features

* **compliance:** enforce machine-readable provenance registry and permanent GPL-3.0/MIT CI gates ([f3c8b06](https://github.com/k4z3x0r/kazexor-patches/commit/f3c8b06a2d0e8d41f85db016cfe55702424ee350))
* **locket:** rebuild Locket as 100% independent Native 2.6.0 suite (50 patches) ([7fc19ae](https://github.com/k4z3x0r/kazexor-patches/commit/7fc19aeb239cb7d7224d3ad7b6d86c1eec8a5e11))

### 🐛 Bug Fixes

* **licensing:** remove improper KazeXor GPL-3.0 Section 7(b)/(c) notices and downstream watch ([c6c4d59](https://github.com/k4z3x0r/kazexor-patches/commit/c6c4d59ee50ab2bf85d8904b4d318a21aaf6a351))
* **messenger:** keep Aurora launcher shortcut alive across OriginOS 7 / Android 17 pauses ([#172](https://github.com/k4z3x0r/kazexor-patches/issues/172)) ([6b518e9](https://github.com/k4z3x0r/kazexor-patches/commit/6b518e94c73124ceca0a74099032854ef94925e4))
* **photos,zalo:** prevent settings overlay on sub-screens ([#317](https://github.com/k4z3x0r/kazexor-patches/issues/317)) and harden Zalo menu context/dismiss across R8 renames ([#314](https://github.com/k4z3x0r/kazexor-patches/issues/314)) ([acd6688](https://github.com/k4z3x0r/kazexor-patches/commit/acd66888cee98fe1194317cc8029e13fc2851541))
* **spotify,facebook:** fix HyperOS launcher widget stall ([#323](https://github.com/k4z3x0r/kazexor-patches/issues/323)) and profile search tap hijacking ([#322](https://github.com/k4z3x0r/kazexor-patches/issues/322)) ([986ea7a](https://github.com/k4z3x0r/kazexor-patches/commit/986ea7aadf73fcb7593fe6b02cefa964c6e29d2b))
* **zalo,duolingo:** fix Aurora smart filter chips ([#311](https://github.com/k4z3x0r/kazexor-patches/issues/311)), Quick-Hub dock overlap ([#312](https://github.com/k4z3x0r/kazexor-patches/issues/312)), and Duolingo startup hang ([#296](https://github.com/k4z3x0r/kazexor-patches/issues/296)) ([361bda2](https://github.com/k4z3x0r/kazexor-patches/commit/361bda2df55716a1d1db020187f1f981d420f321))

## [1.158.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.158.0-dev.4...v1.158.0-dev.5) (2026-12-18)

### 🐛 Bug Fixes

* **messenger:** keep Aurora launcher shortcut alive across OriginOS 7 / Android 17 pauses ([#172](https://github.com/k4z3x0r/kazexor-patches/issues/172)) ([6b518e9](https://github.com/k4z3x0r/kazexor-patches/commit/6b518e94c73124ceca0a74099032854ef94925e4))

## [1.158.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.158.0-dev.3...v1.158.0-dev.4) (2026-12-18)

### 🐛 Bug Fixes

* **spotify,facebook:** fix HyperOS launcher widget stall ([#323](https://github.com/k4z3x0r/kazexor-patches/issues/323)) and profile search tap hijacking ([#322](https://github.com/k4z3x0r/kazexor-patches/issues/322)) ([986ea7a](https://github.com/k4z3x0r/kazexor-patches/commit/986ea7aadf73fcb7593fe6b02cefa964c6e29d2b))

## [1.158.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.158.0-dev.2...v1.158.0-dev.3) (2026-12-18)

### 🐛 Bug Fixes

* **photos,zalo:** prevent settings overlay on sub-screens ([#317](https://github.com/k4z3x0r/kazexor-patches/issues/317)) and harden Zalo menu context/dismiss across R8 renames ([#314](https://github.com/k4z3x0r/kazexor-patches/issues/314)) ([acd6688](https://github.com/k4z3x0r/kazexor-patches/commit/acd66888cee98fe1194317cc8029e13fc2851541))

## [1.158.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.158.0-dev.1...v1.158.0-dev.2) (2026-12-18)

### 🐛 Bug Fixes

* **zalo,duolingo:** fix Aurora smart filter chips ([#311](https://github.com/k4z3x0r/kazexor-patches/issues/311)), Quick-Hub dock overlap ([#312](https://github.com/k4z3x0r/kazexor-patches/issues/312)), and Duolingo startup hang ([#296](https://github.com/k4z3x0r/kazexor-patches/issues/296)) ([361bda2](https://github.com/k4z3x0r/kazexor-patches/commit/361bda2df55716a1d1db020187f1f981d420f321))

## [1.158.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.157.0...v1.158.0-dev.1) (2026-12-18)

### ✨ New Features

* **zalo:** add direct Settings toggle to hide native Priority/Other bar ([#309](https://github.com/k4z3x0r/kazexor-patches/issues/309)) ([9a3f24c](https://github.com/k4z3x0r/kazexor-patches/commit/9a3f24cecce2ff9219ba37b21f74eca32b61bd7d))

## [1.157.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.157.0-dev.1...v1.157.0-dev.2) (2026-12-18)

### 🐛 Bug Fixes

* **zalo:** walk ancestor levels to locate and hide native ZdsTabBar row ([#307](https://github.com/k4z3x0r/kazexor-patches/issues/307)) ([7f8da05](https://github.com/k4z3x0r/kazexor-patches/commit/7f8da050aebdc2ecfc2789e7d27049d9d925cd83))

## [1.157.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.156.0...v1.157.0-dev.1) (2026-12-17)

### ✨ New Features

* **zalo:** redesign Settings Hub with collapsible category accordions and 1-tap Turn Off All ([#303](https://github.com/k4z3x0r/kazexor-patches/issues/303)) ([ec42d0b](https://github.com/k4z3x0r/kazexor-patches/commit/ec42d0b7a5e31630ffe3085977769554c492d79b))

### 🐛 Bug Fixes

* **zalo:** hide native Priority/Other tab row when both modes are toggled off in InboxFilter ([#305](https://github.com/k4z3x0r/kazexor-patches/issues/305)) ([fb06f2b](https://github.com/k4z3x0r/kazexor-patches/commit/fb06f2ba4c421697309657e24cbb72c71d46f98f))

## [1.156.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.155.0...v1.156.0-dev.1) (2026-12-17)

### ✨ New Features

* **zalo:** add 26.12.01 stable target alongside 26.12.02 ([1a13a20](https://github.com/k4z3x0r/kazexor-patches/commit/1a13a20e96ce66660c5e6cf7eeb17231ea5d2345))

## [1.155.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0...v1.155.0-dev.1) (2026-12-17)

### ✨ New Features

* **duolingo:** add 12 hidden feature switches and DuolingoHiddenLab suite ([18523be](https://github.com/k4z3x0r/kazexor-patches/commit/18523bec4278daa9f4ff18166660f3ad43c50344))
* **filemanager:** add File Manager Plus (com.alphainventor.filemanager) clean-room Organizer Mode Morphe patch suite (App [#20](https://github.com/k4z3x0r/kazexor-patches/issues/20), 4 patches, 60-lang L10n) ([f3dbac0](https://github.com/k4z3x0r/kazexor-patches/commit/f3dbac094d5f71f4318a5f66ff24c14c6e0810ea))
* **zalo:** add 19 clean-room 26.12.02 hidden flags, update REA & sync PATCHES.md ([fee90c3](https://github.com/k4z3x0r/kazexor-patches/commit/fee90c3931b87a961fd38629b3769a9016dc190e))
* **zalo:** expand to 65 modular patches with 5 new clean-room Wave-65 engines ([eca75f5](https://github.com/k4z3x0r/kazexor-patches/commit/eca75f512ad28652a7df2a0a3d79842ae8b75ae4))

### 🐛 Bug Fixes

* **maps,shared-ui,locket:** fix Phenotype flag filter ([#289](https://github.com/k4z3x0r/kazexor-patches/issues/289)), dynamic parked-car timer ([#288](https://github.com/k4z3x0r/kazexor-patches/issues/288)), Hub pill toolkit ([#286](https://github.com/k4z3x0r/kazexor-patches/issues/286)), Nav Vehicle Avatar ([#285](https://github.com/k4z3x0r/kazexor-patches/issues/285)) & Locket >900KB downscale ([#278](https://github.com/k4z3x0r/kazexor-patches/issues/278)) ([f77d0f0](https://github.com/k4z3x0r/kazexor-patches/commit/f77d0f078443412cdc8f20f347751d6513a1bf74))
* **messenger:** infer per-track PCM sample rate & linearly resample call audio ([#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)) ([dc55d76](https://github.com/k4z3x0r/kazexor-patches/commit/dc55d76f4de5f8114f90443d460980b7f4c4f708))
* **photos,messenger,zalo:** support Photos 8.4.0 StorageInfo ([#277](https://github.com/k4z3x0r/kazexor-patches/issues/277)), filter E2EE placeholders ([#279](https://github.com/k4z3x0r/kazexor-patches/issues/279)/[#271](https://github.com/k4z3x0r/kazexor-patches/issues/271)) & restore Zalo missed-call capsule ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) ([94afbd6](https://github.com/k4z3x0r/kazexor-patches/commit/94afbd6cfa2486b7968772c847ffdecb493929cb))
* **spotify,locket,messenger,instagram:** harden Master Pause gating, upload/recall diagnostics, and custom font studio ([8d7e8b2](https://github.com/k4z3x0r/kazexor-patches/commit/8d7e8b276ea111f9e605c54394c45cea827942f3))
* **spotify,locket,messenger:** unify Master Pause hook telemetry, add gallery skip diag & recall vault metrics ([57769ed](https://github.com/k4z3x0r/kazexor-patches/commit/57769ed61ed7bdf2934fc6546ac6bcf802808a0a))
* **spotify:** scope Now Playing Vertical Scroll Lock strictly to Now Playing screen ([#284](https://github.com/k4z3x0r/kazexor-patches/issues/284)) ([b173d12](https://github.com/k4z3x0r/kazexor-patches/commit/b173d1287f7bae165db65420f4d3f5907558e073))
* **zalo:** support CBZ+20 and adjacent failure stub in AArch64ElfScanner for 26.12.02 ([ac29f88](https://github.com/k4z3x0r/kazexor-patches/commit/ac29f8809901054b24388c8a9f934c067f3ce781))

## [1.154.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.7...v1.154.0-dev.8) (2026-12-17)

### ✨ New Features

* **zalo:** expand to 65 modular patches with 5 new clean-room Wave-65 engines ([eca75f5](https://github.com/k4z3x0r/kazexor-patches/commit/eca75f512ad28652a7df2a0a3d79842ae8b75ae4))

## [1.154.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.6...v1.154.0-dev.7) (2026-12-17)

### 🐛 Bug Fixes

* **zalo:** support CBZ+20 and adjacent failure stub in AArch64ElfScanner for 26.12.02 ([ac29f88](https://github.com/k4z3x0r/kazexor-patches/commit/ac29f8809901054b24388c8a9f934c067f3ce781))

## [1.154.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.5...v1.154.0-dev.6) (2026-12-17)

### ✨ New Features

* **zalo:** add 19 clean-room 26.12.02 hidden flags, update REA & sync PATCHES.md ([fee90c3](https://github.com/k4z3x0r/kazexor-patches/commit/fee90c3931b87a961fd38629b3769a9016dc190e))

### 🐛 Bug Fixes

* **maps,shared-ui,locket:** fix Phenotype flag filter ([#289](https://github.com/k4z3x0r/kazexor-patches/issues/289)), dynamic parked-car timer ([#288](https://github.com/k4z3x0r/kazexor-patches/issues/288)), Hub pill toolkit ([#286](https://github.com/k4z3x0r/kazexor-patches/issues/286)), Nav Vehicle Avatar ([#285](https://github.com/k4z3x0r/kazexor-patches/issues/285)) & Locket >900KB downscale ([#278](https://github.com/k4z3x0r/kazexor-patches/issues/278)) ([f77d0f0](https://github.com/k4z3x0r/kazexor-patches/commit/f77d0f078443412cdc8f20f347751d6513a1bf74))

## [1.154.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.4...v1.154.0-dev.5) (2026-12-17)

### ✨ New Features

* **filemanager:** add File Manager Plus (com.alphainventor.filemanager) clean-room Organizer Mode Morphe patch suite (App [#20](https://github.com/k4z3x0r/kazexor-patches/issues/20), 4 patches, 60-lang L10n) ([f3dbac0](https://github.com/k4z3x0r/kazexor-patches/commit/f3dbac094d5f71f4318a5f66ff24c14c6e0810ea))

### 🐛 Bug Fixes

* **spotify,locket,messenger,instagram:** harden Master Pause gating, upload/recall diagnostics, and custom font studio ([8d7e8b2](https://github.com/k4z3x0r/kazexor-patches/commit/8d7e8b276ea111f9e605c54394c45cea827942f3))
* **spotify,locket,messenger:** unify Master Pause hook telemetry, add gallery skip diag & recall vault metrics ([57769ed](https://github.com/k4z3x0r/kazexor-patches/commit/57769ed61ed7bdf2934fc6546ac6bcf802808a0a))

## [1.154.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.3...v1.154.0-dev.4) (2026-12-17)

### ✨ New Features

* **duolingo:** add 12 hidden feature switches and DuolingoHiddenLab suite ([18523be](https://github.com/k4z3x0r/kazexor-patches/commit/18523bec4278daa9f4ff18166660f3ad43c50344))

### 🐛 Bug Fixes

* **messenger:** infer per-track PCM sample rate & linearly resample call audio ([#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)) ([dc55d76](https://github.com/k4z3x0r/kazexor-patches/commit/dc55d76f4de5f8114f90443d460980b7f4c4f708))
* **photos,messenger,zalo:** support Photos 8.4.0 StorageInfo ([#277](https://github.com/k4z3x0r/kazexor-patches/issues/277)), filter E2EE placeholders ([#279](https://github.com/k4z3x0r/kazexor-patches/issues/279)/[#271](https://github.com/k4z3x0r/kazexor-patches/issues/271)) & restore Zalo missed-call capsule ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) ([94afbd6](https://github.com/k4z3x0r/kazexor-patches/commit/94afbd6cfa2486b7968772c847ffdecb493929cb))
* **spotify:** scope Now Playing Vertical Scroll Lock strictly to Now Playing screen ([#284](https://github.com/k4z3x0r/kazexor-patches/issues/284)) ([b173d12](https://github.com/k4z3x0r/kazexor-patches/commit/b173d1287f7bae165db65420f4d3f5907558e073))

## [1.154.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.2...v1.154.0-dev.3) (2026-12-17)

### ✨ New Features

* **amazonmusic:** add Amazon Music (com.amazon.mp3) clean-room Aurora suite (6 patches, DSP studio & 60-lang L10n) ([8ec34f2](https://github.com/k4z3x0r/kazexor-patches/commit/8ec34f2fed995d7f0e255449880555607b8b2cab))
* **duolingo,zalo:** add Super/Max unlock & update 9 CH Play baselines ([2f5574a](https://github.com/k4z3x0r/kazexor-patches/commit/2f5574a4875796103768b2ae3609b210ab5d71f3))
* **locket:** add collapsible auto-dim viewfinder dock, live portrait glow preview, and Wave 16 unit tests ([f1ae094](https://github.com/k4z3x0r/kazexor-patches/commit/f1ae094d8c584345f6f04411b0663a34112ab06d))
* **locket:** add pixel-accurate iOS-style 4-corner vector viewfinder HUD and glass 1x/2x zoom pill ([ee26c10](https://github.com/k4z3x0r/kazexor-patches/commit/ee26c10107fef2e0071831742a06531228920912))
* **locket:** replace timer dialog with inline iOS frosted pill bar (Off/3s/5s/10s) ([4cccf64](https://github.com/k4z3x0r/kazexor-patches/commit/4cccf64473f6b269fa3bf7d4d20571695f1e78fc))
* **locket:** wire real CameraX hardware zoom, live GPU TextureView styles, and verified iOS HUD actions on 2.5.1 ([9a12e06](https://github.com/k4z3x0r/kazexor-patches/commit/9a12e064d953d89925ad48fe7911b6f4aeb39026))
* **photos:** add batch album ZIP exporter, pattern auto-archiver & in-place modal UX ([#265](https://github.com/k4z3x0r/kazexor-patches/issues/265), [#266](https://github.com/k4z3x0r/kazexor-patches/issues/266), [#267](https://github.com/k4z3x0r/kazexor-patches/issues/267)) ([fc1e08b](https://github.com/k4z3x0r/kazexor-patches/commit/fc1e08b7b3e908efe91b95ea1b5fab5fda29d02e))

### 🐛 Bug Fixes

* **aurora:** fix Android 16 shortcut 'App not installed' & Compose/Bloks Settings entry detection for Instagram & Spotify ([0419ee6](https://github.com/k4z3x0r/kazexor-patches/commit/0419ee60464b23dd47a4a56a467d46d7d73273b6))
* **ci,spotify:** sync patches-list/matrix after SoundCloud cleanup (973) & add SponsorBlock status indicator ([#234](https://github.com/k4z3x0r/kazexor-patches/issues/234)) ([f55a9cd](https://github.com/k4z3x0r/kazexor-patches/commit/f55a9cd64b0461c09b80300dbcbaba66190bfa63))
* **ci:** register com.amazon.mp3 and sync FEATURE_GAP_MATRIX counts ([f33dab6](https://github.com/k4z3x0r/kazexor-patches/commit/f33dab60cd3e245e7701d53f11bf339d83a9de01))
* **locket:** arm iOS self-timer on select and intercept shutter tap until countdown hits 0 ([8779c49](https://github.com/k4z3x0r/kazexor-patches/commit/8779c4924fc48b9a09a8fb23aa928f7c239fdee8))
* **locket:** exclude Pocket Lock and 1-Hand viewfinder badges from enableAllAppliedFeatures ([a39e7c1](https://github.com/k4z3x0r/kazexor-patches/commit/a39e7c1453ca33400ae7b8fc36bfb97acb2656b9))
* **locket:** keep camera viewfinder 100% clean in enableAllAppliedFeatures ([b498e7c](https://github.com/k4z3x0r/kazexor-patches/commit/b498e7c0b1bb085227c1bea974f208b202ddb58a))
* **locket:** preserve Native 2.5.1 WebP thumbnails and enforce <900KB upload ceiling to prevent Storage 403 ([6ab3055](https://github.com/k4z3x0r/kazexor-patches/commit/6ab30550bcf90674ac3a95c63ed565865b860eb3))
* **locket:** remove floating viewfinder quick-strip overlay to keep camera UI 100% clean ([4deab88](https://github.com/k4z3x0r/kazexor-patches/commit/4deab88067beeac83091f9390171111d39870aca))
* **maps:** add APPWIDGET_UPDATE query & dynamic VIETMAP LIVE/WYN provider discovery for Android 15-17 / MagicOS ([969783c](https://github.com/k4z3x0r/kazexor-patches/commit/969783c7016b0c43d4ed3c7fe7a14ad1d7d4d6f0))
* **maps:** install Settings fragment layout watcher & Android 16/17 safe shortcut for Maps 26.x Settings sheet ([1905ad9](https://github.com/k4z3x0r/kazexor-patches/commit/1905ad96087a34a7d41dbb484abec2e03441f24e))
* **messenger,locket:** fix PixelCopy deadlock ([#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)), skip draft re-grade on gallery upload ([#274](https://github.com/k4z3x0r/kazexor-patches/issues/274)) & sync feature gap matrix ([6cc56ee](https://github.com/k4z3x0r/kazexor-patches/commit/6cc56ee47bb846f4de395fb5c153d2a327889b23))
* **messenger:** promote unclaimed notification & snapshot recalls by threadKey or senderHint in ThreadView ([#262](https://github.com/k4z3x0r/kazexor-patches/issues/262)) ([1529071](https://github.com/k4z3x0r/kazexor-patches/commit/1529071da28c8f8cedd99e770e5f4e20742e4c4a))
* **zalo,locket:** restore missed-call capsule in Zalo Dynamic Island ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) & add Morphe/RVX YT Music broadcast actions ([#269](https://github.com/k4z3x0r/kazexor-patches/issues/269)) ([ab6f1c0](https://github.com/k4z3x0r/kazexor-patches/commit/ab6f1c05479129d405a044e148d9d4ff8ec9e87f))
* **zalo:** bridge TalkBack ACTION_CLICK to parent/child & synthetic touch tap for VoiceBoard mode switcher ([#270](https://github.com/k4z3x0r/kazexor-patches/issues/270)) ([a20ea18](https://github.com/k4z3x0r/kazexor-patches/commit/a20ea189bd2d937fb53f9bc1fcab3185e6cec15e))

## [1.154.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.154.0-dev.1...v1.154.0-dev.2) (2026-12-16)

### ✨ New Features

* **locket:** add Wave 16 Apex Studio & WebApp-Killer suite (5 patches) ([75d6d5e](https://github.com/k4z3x0r/kazexor-patches/commit/75d6d5ebaac36d71a10af343f29afd6188d64dbf))

## [1.154.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0...v1.154.0-dev.1) (2026-12-16)

### ✨ New Features

* **locket:** wire 2.5.1 Monthly Rewind 24/7 schedule and live Gold/Overlays Remote Config flags ([b53682e](https://github.com/k4z3x0r/kazexor-patches/commit/b53682e40aeee5b86497b8a2a4cb6060f9224cc0))

## [1.153.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.152.0...v1.153.0) (2026-12-16)

### ✨ New Features

* **19-apps:** add 18 new clean-room patches (911 total), fix Maps Metric/Imperial ([#250](https://github.com/k4z3x0r/kazexor-patches/issues/250)), Facebook Vivo badges ([#248](https://github.com/k4z3x0r/kazexor-patches/issues/248)), and Zalo Dynamic Island capsule ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) ([7bbe466](https://github.com/k4z3x0r/kazexor-patches/commit/7bbe46619a8014c1737f9bd33adad925d6ddaf36))
* **i18n:** add 63-language offline full-feature localization across all apps and lock CI gate ([b684e6a](https://github.com/k4z3x0r/kazexor-patches/commit/b684e6a5d7945fefaa013e4d992e533346ba73ad))
* **messenger:** bundle 5 KazeXor original Adaptive Vector launcher icons in live switcher ([4e70292](https://github.com/k4z3x0r/kazexor-patches/commit/4e70292015956ddfd83c34bc204e1e8a46b2fe88))
* **messenger:** crisp Porcelain Silk v2 Light Mode for Messenger Aurora Hub ([57a22f8](https://github.com/k4z3x0r/kazexor-patches/commit/57a22f8f326aeae81a85f0146fa90b546e4a9a72))
* **messenger:** futuristic Neon Glass CapsulePillSpan badges for Original, Edited, and Recalled messages ([805b36b](https://github.com/k4z3x0r/kazexor-patches/commit/805b36ba51470bb9ea3b4658e8cedb9b6be44a00))
* **messenger:** high-contrast permanent Neon Glass CapsulePillSpan with FontMetrics padding & mustache pills ([d2b0ceb](https://github.com/k4z3x0r/kazexor-patches/commit/d2b0ceb5258b929cb27e09aca49a49288151d1bc))
* **messenger:** mount k4z3x0r Setting row directly below Settings on Menu tab ([8e54a55](https://github.com/k4z3x0r/kazexor-patches/commit/8e54a558e4353c5372540143f3bfeb5aeb99c8f4))
* **messenger:** redesign Slash Commands & Settings dialogs to Aurora Glass and add 200-patch A-to-Z tests ([8d6bd4a](https://github.com/k4z3x0r/kazexor-patches/commit/8d6bd4a9194913a3a6071e11c300f92b48bc6731))
* **messenger:** sleek layered typography for recalled/edited bubbles and monochrome ◷ timestamps ([696d375](https://github.com/k4z3x0r/kazexor-patches/commit/696d3753a1f3b5bf26fcd9241515169f6974c451))
* **messenger:** translucent Liquid Glass Neon CapsulePillSpan with specular sheen & adaptive contrast ([41af8e3](https://github.com/k4z3x0r/kazexor-patches/commit/41af8e3ad0f7942a5ae7a6a756ebe46078aef273))
* **messenger:** unify all remaining dialogs onto Aurora Liquid Glass bottom sheets ([c71b171](https://github.com/k4z3x0r/kazexor-patches/commit/c71b171658e4de285f864fe334bae1bb60939936))
* **messenger:** View-Once video resurrection, 1-Tap Save HD pills & Vault Liquid Glass filter chips ([3873205](https://github.com/k4z3x0r/kazexor-patches/commit/38732050661abb80ba38fbe717726dca85fd0b4c))
* **shared-ui:** craft sculpted Aurora Glass Card with KazeXor X crystal emblem and live STUDIO pill ([01ef8e2](https://github.com/k4z3x0r/kazexor-patches/commit/01ef8e2a29afebfcf6612b97597928ea7a42e0f0))
* **shared-ui:** dock k4z3x0r Setting cleanly at bottom of native Settings screens ([536a865](https://github.com/k4z3x0r/kazexor-patches/commit/536a8650c21c69c8ea9aa1434584793a0b6f4d8e))
* **shared-ui:** upgrade k4z3x0r Setting with Aurora squircle emblem, gradient title, and live STUDIO badge ([04535ce](https://github.com/k4z3x0r/kazexor-patches/commit/04535ce799fe35a4e519e1411decd18bf0d5425a))
* **spotify:** add Podcast Sponsor Chapters as a separate opt-in preview ([68f4947](https://github.com/k4z3x0r/kazexor-patches/commit/68f4947eec2a541a380e6ce87f4de0f12c2f0a0f)), references [#234](https://github.com/k4z3x0r/kazexor-patches/issues/234)

### 🐛 Bug Fixes

* bảo vệ khóa ứng dụng và dữ liệu Zalo, loại 146 mục chưa hoạt động khỏi đề xuất ([51c5836](https://github.com/k4z3x0r/kazexor-patches/commit/51c58360f039cdd7a1fb9973180eb534ad933447))
* **diagnostics:** redact private fields and verify local APK results against the catalog ([a4a292b](https://github.com/k4z3x0r/kazexor-patches/commit/a4a292b234e7a76b31f7cda0f3ea5a9a48c861db))
* đồng bộ 18 ứng dụng, cập nhật Locket 2.5.1 và bảo vệ dữ liệu khi khôi phục, xuất ảnh và nhắn tin ([cfdcad0](https://github.com/k4z3x0r/kazexor-patches/commit/cfdcad0a42f81a449c9d06e28443e7da1fa9be7b))
* **ecosystem:** resolve backlog [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) P1/P2/P3, Locket [#49](https://github.com/k4z3x0r/kazexor-patches/issues/49), Messenger [#253](https://github.com/k4z3x0r/kazexor-patches/issues/253), Zalo [#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)/[#242](https://github.com/k4z3x0r/kazexor-patches/issues/242), Spotify [#179](https://github.com/k4z3x0r/kazexor-patches/issues/179) ([721673f](https://github.com/k4z3x0r/kazexor-patches/commit/721673f0075d71e406f81f0534edcb5951cf0fb2))
* **facebook,instagram:** expand Meta Business Suite coexistence perms ([#258](https://github.com/k4z3x0r/kazexor-patches/issues/258)) & IG home ad endpoints ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)) ([24e3d49](https://github.com/k4z3x0r/kazexor-patches/commit/24e3d49e4aa398327a88ff417a60802bcb175e35))
* **fblite,messenger:** qualify clone manifest components/permissions ([#240](https://github.com/k4z3x0r/kazexor-patches/issues/240)) & composite remote SurfaceView HD call video + fix stereo AAC ([#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)) ([7fa53f0](https://github.com/k4z3x0r/kazexor-patches/commit/7fa53f0aa57ef95670deb396a8c86c76c6b87911))
* **fblite:** live scroll/layout declutter watchers, ZWSP/multilingual Sponsored matching & full Feed/Reels card hiding ([fc45a2c](https://github.com/k4z3x0r/kazexor-patches/commit/fc45a2ccd0caefe480986c35c4a7d4473dfe2a51))
* giới hạn bộ nhớ Messenger, bảo vệ nhật ký và kiểm tra nguồn dữ liệu ([37f4e07](https://github.com/k4z3x0r/kazexor-patches/commit/37f4e07209877e984cc1a47dce28090fc3262bc6))
* **locket,fblite,zalo,instagram:** fix Locket Gold repeat gallery upload, FBLite Bloks/Reels ads & clone manifest, Zalo Maps co-patch resilience, and IG Settings Hub detection ([2d9373d](https://github.com/k4z3x0r/kazexor-patches/commit/2d9373d73f67274ebd4cc566f552e13519587073))
* **messenger:** add default-state=false metadata to KazeXor icon aliases and self-heal duplicate launcher icons ([97e507a](https://github.com/k4z3x0r/kazexor-patches/commit/97e507a3951b85b0f39b1e7090e2aec36674b880))
* **messenger:** ẩn số trên Vivo mà không xóa thông báo hoặc đổi tổng chưa đọc ([73d0fcf](https://github.com/k4z3x0r/kazexor-patches/commit/73d0fcfd9788ae9e8d49bad64a9a80557247ff92)), references [#246](https://github.com/k4z3x0r/kazexor-patches/issues/246) [#244](https://github.com/k4z3x0r/kazexor-patches/issues/244)
* **messenger:** restore launcher dynamic shortcut when overwritten by Messenger ([#172](https://github.com/k4z3x0r/kazexor-patches/issues/172)) ([1cb598d](https://github.com/k4z3x0r/kazexor-patches/commit/1cb598d3c7cdde096566c711b5f4ace21dff84f1))
* **messenger:** restore Light Mode Mustache pill contrast, default-enable View-Once unlimited replay & resurrect expired View-Once photos ([510888e](https://github.com/k4z3x0r/kazexor-patches/commit/510888ef15cb92f48bfc706ddff40f94037f09a7))
* **messenger:** resurrect expired View-Once PhotoMessage bubbles from archived local copy ([fa24317](https://github.com/k4z3x0r/kazexor-patches/commit/fa243176167b5e51a78507cae4db132bfa89edd3))
* **messenger:** return 0 unread badge when Hide Tab Badges is ON & clear stale launcher badge notifications ([#246](https://github.com/k4z3x0r/kazexor-patches/issues/246)) ([17c9284](https://github.com/k4z3x0r/kazexor-patches/commit/17c9284d6d19711f4286cca79e8a265e393e3af6))
* **messenger:** separate editedTimestampMs from recalledTimestampMs & render original text chain with exact sent/edit/recall times ([5ff73b3](https://github.com/k4z3x0r/kazexor-patches/commit/5ff73b39e30c3f0c0854e7cafd0825df47f70e50))
* **messenger:** sync Vivo launcher badge with Local Read State & send zero-count Vivo broadcast ([#246](https://github.com/k4z3x0r/kazexor-patches/issues/246)) ([0e8333d](https://github.com/k4z3x0r/kazexor-patches/commit/0e8333d3bcb5d82371f39fdecd6306415e75981e))
* **shared-ui:** align native Settings entry flush above Litho RecyclerView with zero overlap ([3659460](https://github.com/k4z3x0r/kazexor-patches/commit/3659460084c300da30becce7c5a50c911bf54d9a))
* validate podcast spans, protect Messenger macros and improve Zalo permission and backup recovery ([5132bba](https://github.com/k4z3x0r/kazexor-patches/commit/5132bba8d3f53904cb3d217b28324b19ddee48e1))
* **zalo,instagram,messenger:** clear OneUI popup shadow ([#204](https://github.com/k4z3x0r/kazexor-patches/issues/204)), render IG View-Once photo in Vault ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)), expand Story freeze triggers ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([e62d692](https://github.com/k4z3x0r/kazexor-patches/commit/e62d6923ead37e7e263931b6d951574c066c0d68))
* **zalo,instagram:** enforce explicit Material Dark/Light dialogs across all Zalo Studios ([#244](https://github.com/k4z3x0r/kazexor-patches/issues/244)) & run IG M3/Liquid Glass alongside True Black OLED ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)) ([b0eacec](https://github.com/k4z3x0r/kazexor-patches/commit/b0eacec275b7dab2ca32c37256811cb23bf20699))
* **zalo,messenger:** skip promoted-ongoing on incoming ringing calls ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) & guard 1-hop video/timer Story advance delegate ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([aed4a63](https://github.com/k4z3x0r/kazexor-patches/commit/aed4a63f3f957e3db4b8458f0a614eea8c7223c1))
* **zalo,messenger:** sync Control Center/Studio dark palette ([#244](https://github.com/k4z3x0r/kazexor-patches/issues/244)) & resolve ThreadSummary.threadKey + inbox recall vault capture ([#245](https://github.com/k4z3x0r/kazexor-patches/issues/245)) ([503ebce](https://github.com/k4z3x0r/kazexor-patches/commit/503ebce7df67795bc5c02eedcd343b4fb5812066))
* **zalo:** bring Mini Chat back on the same chat after closing its camera ([67a9456](https://github.com/k4z3x0r/kazexor-patches/commit/67a94562956e160dda466991db38a40ec720d579))
* **zalo:** check canonical path components before treating chat files as archived ([2baf3d6](https://github.com/k4z3x0r/kazexor-patches/commit/2baf3d6ceb29d5ebc22005c3f67994b15e455d22))
* **zalo:** keep native quick reply on interactive message notifications ([1e17c81](https://github.com/k4z3x0r/kazexor-patches/commit/1e17c815ee6853b3f46332ace73132a1a9c8aea3))
* **zalo:** keep Zalo's label row in place above the inbox tab dock while scrolling ([090e863](https://github.com/k4z3x0r/kazexor-patches/commit/090e86358ddc9490b7fd347b0e7dc18fb7a9e605))
* **zalo:** preflight MicroG Mapbox style assets to prevent LiteGoogleMapImpl crash ([9f0d6ef](https://github.com/k4z3x0r/kazexor-patches/commit/9f0d6ef177066f8b7a303263256c624d3f4d626a))
* **zalo:** resolve Lxng.l repo lookup for Recalled Vault & intercept immediate delete-batch bypass (Lprr.c) ([0a9ddda](https://github.com/k4z3x0r/kazexor-patches/commit/0a9ddda11af48e56286bf9a4598136499e448136))

## [1.153.0-dev.16](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.15...v1.153.0-dev.16) (2026-12-16)

### 🐛 Bug Fixes

* bảo vệ khóa ứng dụng và dữ liệu Zalo, loại 146 mục chưa hoạt động khỏi đề xuất ([51c5836](https://github.com/k4z3x0r/kazexor-patches/commit/51c58360f039cdd7a1fb9973180eb534ad933447))

## [1.153.0-dev.15](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.14...v1.153.0-dev.15) (2026-12-16)

### 🐛 Bug Fixes

* đồng bộ 18 ứng dụng, cập nhật Locket 2.5.1 và bảo vệ dữ liệu khi khôi phục, xuất ảnh và nhắn tin ([cfdcad0](https://github.com/k4z3x0r/kazexor-patches/commit/cfdcad0a42f81a449c9d06e28443e7da1fa9be7b))
* **ecosystem:** resolve backlog [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) P1/P2/P3, Locket [#49](https://github.com/k4z3x0r/kazexor-patches/issues/49), Messenger [#253](https://github.com/k4z3x0r/kazexor-patches/issues/253), Zalo [#252](https://github.com/k4z3x0r/kazexor-patches/issues/252)/[#242](https://github.com/k4z3x0r/kazexor-patches/issues/242), Spotify [#179](https://github.com/k4z3x0r/kazexor-patches/issues/179) ([721673f](https://github.com/k4z3x0r/kazexor-patches/commit/721673f0075d71e406f81f0534edcb5951cf0fb2))
* **facebook,instagram:** expand Meta Business Suite coexistence perms ([#258](https://github.com/k4z3x0r/kazexor-patches/issues/258)) & IG home ad endpoints ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)) ([24e3d49](https://github.com/k4z3x0r/kazexor-patches/commit/24e3d49e4aa398327a88ff417a60802bcb175e35))
* **messenger:** restore launcher dynamic shortcut when overwritten by Messenger ([#172](https://github.com/k4z3x0r/kazexor-patches/issues/172)) ([1cb598d](https://github.com/k4z3x0r/kazexor-patches/commit/1cb598d3c7cdde096566c711b5f4ace21dff84f1))
* **zalo,instagram,messenger:** clear OneUI popup shadow ([#204](https://github.com/k4z3x0r/kazexor-patches/issues/204)), render IG View-Once photo in Vault ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)), expand Story freeze triggers ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([e62d692](https://github.com/k4z3x0r/kazexor-patches/commit/e62d6923ead37e7e263931b6d951574c066c0d68))
* **zalo:** preflight MicroG Mapbox style assets to prevent LiteGoogleMapImpl crash ([9f0d6ef](https://github.com/k4z3x0r/kazexor-patches/commit/9f0d6ef177066f8b7a303263256c624d3f4d626a))

## [1.153.0-dev.14](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.13...v1.153.0-dev.14) (2026-12-16)

### 🐛 Bug Fixes

* **zalo:** resolve Lxng.l repo lookup for Recalled Vault & intercept immediate delete-batch bypass (Lprr.c) ([0a9ddda](https://github.com/k4z3x0r/kazexor-patches/commit/0a9ddda11af48e56286bf9a4598136499e448136))

## [1.153.0-dev.13](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.12...v1.153.0-dev.13) (2026-12-16)

### ✨ New Features

* **19-apps:** add 18 new clean-room patches (911 total), fix Maps Metric/Imperial ([#250](https://github.com/k4z3x0r/kazexor-patches/issues/250)), Facebook Vivo badges ([#248](https://github.com/k4z3x0r/kazexor-patches/issues/248)), and Zalo Dynamic Island capsule ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) ([7bbe466](https://github.com/k4z3x0r/kazexor-patches/commit/7bbe46619a8014c1737f9bd33adad925d6ddaf36))

## [1.153.0-dev.12](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.11...v1.153.0-dev.12) (2026-12-15)

### ✨ New Features

* **i18n:** add 63-language offline full-feature localization across all apps and lock CI gate ([b684e6a](https://github.com/k4z3x0r/kazexor-patches/commit/b684e6a5d7945fefaa013e4d992e533346ba73ad))
* **messenger:** View-Once video resurrection, 1-Tap Save HD pills & Vault Liquid Glass filter chips ([3873205](https://github.com/k4z3x0r/kazexor-patches/commit/38732050661abb80ba38fbe717726dca85fd0b4c))

## [1.153.0-dev.11](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.10...v1.153.0-dev.11) (2026-12-15)

### 🐛 Bug Fixes

* **messenger:** restore Light Mode Mustache pill contrast, default-enable View-Once unlimited replay & resurrect expired View-Once photos ([510888e](https://github.com/k4z3x0r/kazexor-patches/commit/510888ef15cb92f48bfc706ddff40f94037f09a7))
* **messenger:** resurrect expired View-Once PhotoMessage bubbles from archived local copy ([fa24317](https://github.com/k4z3x0r/kazexor-patches/commit/fa243176167b5e51a78507cae4db132bfa89edd3))
* **messenger:** sync Vivo launcher badge with Local Read State & send zero-count Vivo broadcast ([#246](https://github.com/k4z3x0r/kazexor-patches/issues/246)) ([0e8333d](https://github.com/k4z3x0r/kazexor-patches/commit/0e8333d3bcb5d82371f39fdecd6306415e75981e))

## [1.153.0-dev.10](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.9...v1.153.0-dev.10) (2026-12-15)

### ✨ New Features

* **messenger:** futuristic Neon Glass CapsulePillSpan badges for Original, Edited, and Recalled messages ([805b36b](https://github.com/k4z3x0r/kazexor-patches/commit/805b36ba51470bb9ea3b4658e8cedb9b6be44a00))
* **messenger:** high-contrast permanent Neon Glass CapsulePillSpan with FontMetrics padding & mustache pills ([d2b0ceb](https://github.com/k4z3x0r/kazexor-patches/commit/d2b0ceb5258b929cb27e09aca49a49288151d1bc))
* **messenger:** sleek layered typography for recalled/edited bubbles and monochrome ◷ timestamps ([696d375](https://github.com/k4z3x0r/kazexor-patches/commit/696d3753a1f3b5bf26fcd9241515169f6974c451))
* **messenger:** translucent Liquid Glass Neon CapsulePillSpan with specular sheen & adaptive contrast ([41af8e3](https://github.com/k4z3x0r/kazexor-patches/commit/41af8e3ad0f7942a5ae7a6a756ebe46078aef273))

### 🐛 Bug Fixes

* **messenger:** separate editedTimestampMs from recalledTimestampMs & render original text chain with exact sent/edit/recall times ([5ff73b3](https://github.com/k4z3x0r/kazexor-patches/commit/5ff73b39e30c3f0c0854e7cafd0825df47f70e50))

## [1.153.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.8...v1.153.0-dev.9) (2026-12-15)

### 🐛 Bug Fixes

* **messenger:** ẩn số trên Vivo mà không xóa thông báo hoặc đổi tổng chưa đọc ([73d0fcf](https://github.com/k4z3x0r/kazexor-patches/commit/73d0fcfd9788ae9e8d49bad64a9a80557247ff92)), references [#246](https://github.com/k4z3x0r/kazexor-patches/issues/246) [#244](https://github.com/k4z3x0r/kazexor-patches/issues/244)
* **messenger:** return 0 unread badge when Hide Tab Badges is ON & clear stale launcher badge notifications ([#246](https://github.com/k4z3x0r/kazexor-patches/issues/246)) ([17c9284](https://github.com/k4z3x0r/kazexor-patches/commit/17c9284d6d19711f4286cca79e8a265e393e3af6))
* **zalo,instagram:** enforce explicit Material Dark/Light dialogs across all Zalo Studios ([#244](https://github.com/k4z3x0r/kazexor-patches/issues/244)) & run IG M3/Liquid Glass alongside True Black OLED ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)) ([b0eacec](https://github.com/k4z3x0r/kazexor-patches/commit/b0eacec275b7dab2ca32c37256811cb23bf20699))

## [1.153.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.7...v1.153.0-dev.8) (2026-12-15)

### ✨ New Features

* **messenger:** crisp Porcelain Silk v2 Light Mode for Messenger Aurora Hub ([57a22f8](https://github.com/k4z3x0r/kazexor-patches/commit/57a22f8f326aeae81a85f0146fa90b546e4a9a72))

### 🐛 Bug Fixes

* giới hạn bộ nhớ Messenger, bảo vệ nhật ký và kiểm tra nguồn dữ liệu ([37f4e07](https://github.com/k4z3x0r/kazexor-patches/commit/37f4e07209877e984cc1a47dce28090fc3262bc6))
* **zalo,messenger:** skip promoted-ongoing on incoming ringing calls ([#242](https://github.com/k4z3x0r/kazexor-patches/issues/242)) & guard 1-hop video/timer Story advance delegate ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([aed4a63](https://github.com/k4z3x0r/kazexor-patches/commit/aed4a63f3f957e3db4b8458f0a614eea8c7223c1))

## [1.153.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.6...v1.153.0-dev.7) (2026-12-15)

### 🐛 Bug Fixes

* **zalo,messenger:** sync Control Center/Studio dark palette ([#244](https://github.com/k4z3x0r/kazexor-patches/issues/244)) & resolve ThreadSummary.threadKey + inbox recall vault capture ([#245](https://github.com/k4z3x0r/kazexor-patches/issues/245)) ([503ebce](https://github.com/k4z3x0r/kazexor-patches/commit/503ebce7df67795bc5c02eedcd343b4fb5812066))

## [1.153.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.5...v1.153.0-dev.6) (2026-12-15)

### 🐛 Bug Fixes

* **locket,fblite,zalo,instagram:** fix Locket Gold repeat gallery upload, FBLite Bloks/Reels ads & clone manifest, Zalo Maps co-patch resilience, and IG Settings Hub detection ([2d9373d](https://github.com/k4z3x0r/kazexor-patches/commit/2d9373d73f67274ebd4cc566f552e13519587073))

## [1.153.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.4...v1.153.0-dev.5) (2026-12-15)

### 🐛 Bug Fixes

* **zalo:** check canonical path components before treating chat files as archived ([2baf3d6](https://github.com/k4z3x0r/kazexor-patches/commit/2baf3d6ceb29d5ebc22005c3f67994b15e455d22))
* **zalo:** keep native quick reply on interactive message notifications ([1e17c81](https://github.com/k4z3x0r/kazexor-patches/commit/1e17c815ee6853b3f46332ace73132a1a9c8aea3))

## [1.153.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.3...v1.153.0-dev.4) (2026-12-15)

### 🐛 Bug Fixes

* validate podcast spans, protect Messenger macros and improve Zalo permission and backup recovery ([5132bba](https://github.com/k4z3x0r/kazexor-patches/commit/5132bba8d3f53904cb3d217b28324b19ddee48e1))

## [1.153.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.2...v1.153.0-dev.3) (2026-12-15)

### ✨ New Features

* **shared-ui:** craft sculpted Aurora Glass Card with KazeXor X crystal emblem and live STUDIO pill ([01ef8e2](https://github.com/k4z3x0r/kazexor-patches/commit/01ef8e2a29afebfcf6612b97597928ea7a42e0f0))

## [1.153.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.153.0-dev.1...v1.153.0-dev.2) (2026-12-15)

### ✨ New Features

* **messenger:** mount k4z3x0r Setting row directly below Settings on Menu tab ([8e54a55](https://github.com/k4z3x0r/kazexor-patches/commit/8e54a558e4353c5372540143f3bfeb5aeb99c8f4))
* **messenger:** unify all remaining dialogs onto Aurora Liquid Glass bottom sheets ([c71b171](https://github.com/k4z3x0r/kazexor-patches/commit/c71b171658e4de285f864fe334bae1bb60939936))
* **shared-ui:** dock k4z3x0r Setting cleanly at bottom of native Settings screens ([536a865](https://github.com/k4z3x0r/kazexor-patches/commit/536a8650c21c69c8ea9aa1434584793a0b6f4d8e))
* **shared-ui:** upgrade k4z3x0r Setting with Aurora squircle emblem, gradient title, and live STUDIO badge ([04535ce](https://github.com/k4z3x0r/kazexor-patches/commit/04535ce799fe35a4e519e1411decd18bf0d5425a))

### 🐛 Bug Fixes

* **diagnostics:** redact private fields and verify local APK results against the catalog ([a4a292b](https://github.com/k4z3x0r/kazexor-patches/commit/a4a292b234e7a76b31f7cda0f3ea5a9a48c861db))
* **fblite,messenger:** qualify clone manifest components/permissions ([#240](https://github.com/k4z3x0r/kazexor-patches/issues/240)) & composite remote SurfaceView HD call video + fix stereo AAC ([#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)) ([7fa53f0](https://github.com/k4z3x0r/kazexor-patches/commit/7fa53f0aa57ef95670deb396a8c86c76c6b87911))
* **fblite:** live scroll/layout declutter watchers, ZWSP/multilingual Sponsored matching & full Feed/Reels card hiding ([fc45a2c](https://github.com/k4z3x0r/kazexor-patches/commit/fc45a2ccd0caefe480986c35c4a7d4473dfe2a51))
* **messenger:** add default-state=false metadata to KazeXor icon aliases and self-heal duplicate launcher icons ([97e507a](https://github.com/k4z3x0r/kazexor-patches/commit/97e507a3951b85b0f39b1e7090e2aec36674b880))
* **shared-ui:** align native Settings entry flush above Litho RecyclerView with zero overlap ([3659460](https://github.com/k4z3x0r/kazexor-patches/commit/3659460084c300da30becce7c5a50c911bf54d9a))
* **zalo:** bring Mini Chat back on the same chat after closing its camera ([67a9456](https://github.com/k4z3x0r/kazexor-patches/commit/67a94562956e160dda466991db38a40ec720d579))
* **zalo:** keep Zalo's label row in place above the inbox tab dock while scrolling ([090e863](https://github.com/k4z3x0r/kazexor-patches/commit/090e86358ddc9490b7fd347b0e7dc18fb7a9e605))

## [1.153.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.152.0...v1.153.0-dev.1) (2026-12-15)

### ✨ New Features

* **messenger:** bundle 5 KazeXor original Adaptive Vector launcher icons in live switcher ([4e70292](https://github.com/k4z3x0r/kazexor-patches/commit/4e70292015956ddfd83c34bc204e1e8a46b2fe88))
* **messenger:** redesign Slash Commands & Settings dialogs to Aurora Glass and add 200-patch A-to-Z tests ([8d6bd4a](https://github.com/k4z3x0r/kazexor-patches/commit/8d6bd4a9194913a3a6071e11c300f92b48bc6731))
* **spotify:** add Podcast Sponsor Chapters as a separate opt-in preview ([68f4947](https://github.com/k4z3x0r/kazexor-patches/commit/68f4947eec2a541a380e6ce87f4de0f12c2f0a0f)), references [#234](https://github.com/k4z3x0r/kazexor-patches/issues/234)

## [1.152.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.151.0...v1.152.0) (2026-12-15)

### ✨ New Features

* **compat:** validate & update targets for Locket 2.5.0, Facebook 590.1, Tinder 17.47, Threads 459, CapCut 20.6 ([8a1c504](https://github.com/k4z3x0r/kazexor-patches/commit/8a1c504d464bcecba0f6bc25563e42e4fea97a8a))

### 🐛 Bug Fixes

* **messenger:** harden call video recording lifecycle, PixelCopy fallback, and diagnostics (Refs [#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)) ([7568e57](https://github.com/k4z3x0r/kazexor-patches/commit/7568e578c671acada785995ced32f13a394d04da))
* **release:** verify the published digest and record both channels with the update manifest ([ea5a742](https://github.com/k4z3x0r/kazexor-patches/commit/ea5a74283b02c7e8b906429b738901ae2ac8f39d))
* **zalo,messenger:** use native rounded FrameLayout for [#204](https://github.com/k4z3x0r/kazexor-patches/issues/204) popover card, suppress nav red dots, and guard Story onFinish()V for [#169](https://github.com/k4z3x0r/kazexor-patches/issues/169) ([0e1d9bc](https://github.com/k4z3x0r/kazexor-patches/commit/0e1d9bcac3777e4729ba23cddb568f45c0672d49))

## [1.152.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.152.0-dev.2...v1.152.0-dev.3) (2026-12-15)

### 🐛 Bug Fixes

* **messenger:** harden call video recording lifecycle, PixelCopy fallback, and diagnostics (Refs [#235](https://github.com/k4z3x0r/kazexor-patches/issues/235)) ([7568e57](https://github.com/k4z3x0r/kazexor-patches/commit/7568e578c671acada785995ced32f13a394d04da))

## [1.152.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.152.0-dev.1...v1.152.0-dev.2) (2026-12-15)

### 🐛 Bug Fixes

* **release:** verify the published digest and record both channels with the update manifest ([ea5a742](https://github.com/k4z3x0r/kazexor-patches/commit/ea5a74283b02c7e8b906429b738901ae2ac8f39d))
* **zalo,messenger:** use native rounded FrameLayout for [#204](https://github.com/k4z3x0r/kazexor-patches/issues/204) popover card, suppress nav red dots, and guard Story onFinish()V for [#169](https://github.com/k4z3x0r/kazexor-patches/issues/169) ([0e1d9bc](https://github.com/k4z3x0r/kazexor-patches/commit/0e1d9bcac3777e4729ba23cddb568f45c0672d49))

## [1.152.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.151.0...v1.152.0-dev.1) (2026-12-15)

### ✨ New Features

* **compat:** validate & update targets for Locket 2.5.0, Facebook 590.1, Tinder 17.47, Threads 459, CapCut 20.6 ([8a1c504](https://github.com/k4z3x0r/kazexor-patches/commit/8a1c504d464bcecba0f6bc25563e42e4fea97a8a))

## [1.151.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.150.0...v1.151.0) (2026-12-15)

### ✨ New Features

* **locket,instagram:** scrollable Locket Hub overview ([#230](https://github.com/k4z3x0r/kazexor-patches/issues/230)) & Instagram batch carousel download ([#125](https://github.com/k4z3x0r/kazexor-patches/issues/125)) ([1ae256d](https://github.com/k4z3x0r/kazexor-patches/commit/1ae256d07cb00c3cb3b3fcd61a706f5e73e04c04))

### 🐛 Bug Fixes

* **messenger:** wrap ValueAnimator.addListener in MontageProgressIndicatorView to truly freeze Stories ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([9d560e3](https://github.com/k4z3x0r/kazexor-patches/commit/9d560e3ce1f478caee487d2a772939676e08959a))
* **release:** preserve generated files during sync and attest published bundles independently ([5962911](https://github.com/k4z3x0r/kazexor-patches/commit/596291105a3ef8aecbbfff572e380bafabb5d1d8))
* **zalo:** allow muting stock/non-custom notification channels in NotificationSoundGuard ([#231](https://github.com/k4z3x0r/kazexor-patches/issues/231)) ([ef9dd05](https://github.com/k4z3x0r/kazexor-patches/commit/ef9dd0576e793ef151ca690888772e7dc2e3ee8c))
* **zalo:** promote message capsules, prevent status-bar overlap, hide ongoing call pill in ZmInCallActivity ([#222](https://github.com/k4z3x0r/kazexor-patches/issues/222)) ([f5ea52a](https://github.com/k4z3x0r/kazexor-patches/commit/f5ea52a72a1edc7833f5b94a4919193d766f761b))

## [1.151.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.150.1-dev.1...v1.151.0-dev.1) (2026-12-15)

### ✨ New Features

* **locket,instagram:** scrollable Locket Hub overview ([#230](https://github.com/k4z3x0r/kazexor-patches/issues/230)) & Instagram batch carousel download ([#125](https://github.com/k4z3x0r/kazexor-patches/issues/125)) ([1ae256d](https://github.com/k4z3x0r/kazexor-patches/commit/1ae256d07cb00c3cb3b3fcd61a706f5e73e04c04))

### 🐛 Bug Fixes

* **zalo:** allow muting stock/non-custom notification channels in NotificationSoundGuard ([#231](https://github.com/k4z3x0r/kazexor-patches/issues/231)) ([ef9dd05](https://github.com/k4z3x0r/kazexor-patches/commit/ef9dd0576e793ef151ca690888772e7dc2e3ee8c))
* **zalo:** promote message capsules, prevent status-bar overlap, hide ongoing call pill in ZmInCallActivity ([#222](https://github.com/k4z3x0r/kazexor-patches/issues/222)) ([f5ea52a](https://github.com/k4z3x0r/kazexor-patches/commit/f5ea52a72a1edc7833f5b94a4919193d766f761b))

## [1.150.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.150.0...v1.150.1-dev.1) (2026-12-15)

### 🐛 Bug Fixes

* **messenger:** wrap ValueAnimator.addListener in MontageProgressIndicatorView to truly freeze Stories ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([9d560e3](https://github.com/k4z3x0r/kazexor-patches/commit/9d560e3ce1f478caee487d2a772939676e08959a))
* **release:** preserve generated files during sync and attest published bundles independently ([5962911](https://github.com/k4z3x0r/kazexor-patches/commit/596291105a3ef8aecbbfff572e380bafabb5d1d8))

## [1.150.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.149.0...v1.150.0) (2026-12-15)

### ✨ New Features

* **zalo:** add 20 clean-room power features evenly across 50 Flagship Suites with full unit tests & device verification ([4315e08](https://github.com/k4z3x0r/kazexor-patches/commit/4315e0818fd0e154e7d5b71010b7e3102f78790f))

### 🔧 Improvements

* **zalo:** eliminate Settings Hub open lag with Frame-0 Hero/Studios, detached staging, 12-row drain & O(1) caches ([65ad5ce](https://github.com/k4z3x0r/kazexor-patches/commit/65ad5ce46756ec76c0ace3f25af28ca43fcc10fd))

### 🐛 Bug Fixes

* **locket,maps:** atomic draft grading & payload cap (LOCKET-NEW-03), Focus Peaking green-corner labels (LOCKET-NEW-04), and Android Auto non-root note (MAP-NEW-02) ([384c44d](https://github.com/k4z3x0r/kazexor-patches/commit/384c44d49a9ee85da04123aba3823f6f840e0b61))
* **zalo,spotify:** resolve Zalo Dynamic Island cutout/stuck-call/Magic Capsule ([#222](https://github.com/k4z3x0r/kazexor-patches/issues/222)) and harden Spotify InstallSourceInfo trust ([#176](https://github.com/k4z3x0r/kazexor-patches/issues/176)) ([65443ef](https://github.com/k4z3x0r/kazexor-patches/commit/65443ef78f8ea9ea1653bbcc3a8d7b5062412442))
* **zalo:** guard null TargetBackupInfo in MicroG Drive backup, fix live Auto Dark Mode & verify full device sweep ([e8fb1ea](https://github.com/k4z3x0r/kazexor-patches/commit/e8fb1eac63534302ae154d066ac954ab95a3761f))
* **zalo:** restore full 1.0 alpha on open Mini Chat HostFrameLayout after rotation ([#78](https://github.com/k4z3x0r/kazexor-patches/issues/78)) ([96e1241](https://github.com/k4z3x0r/kazexor-patches/commit/96e1241eb8ad3a4a3742d81df4a8e568f20cea39))
* **zalo:** wire Master Pause hooks into FastNotifications, ZaloDynamicIsland & notification guards with unit tests ([56e32b6](https://github.com/k4z3x0r/kazexor-patches/commit/56e32b6ae9520ba1741498cb2f4551375d083407))

## [1.149.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0...v1.149.0) (2026-12-15)

This release contains 892 patches for 19 apps. See the [versioned catalog](https://github.com/k4z3x0r/kazexor-patches/blob/v1.149.0/PATCHES.md) for supported packages.

### ✨ New Features

* **zalo:** consolidate to 50 clean-room patches, add Pro Camera/File Keeper/Media Purge/Per-Chat Stealth & live iOS 27 / Android 18 Dual UI ([3acb20d](https://github.com/k4z3x0r/kazexor-patches/commit/3acb20d29afcf55777dd1b359b89e73f11f46e4b))

### 🐛 Bug Fixes

* **multi-app:** resolve Locket [#208](https://github.com/k4z3x0r/kazexor-patches/issues/208)/[#219](https://github.com/k4z3x0r/kazexor-patches/issues/219), Maps [#210](https://github.com/k4z3x0r/kazexor-patches/issues/210), Spotify [#199](https://github.com/k4z3x0r/kazexor-patches/issues/199), Messenger [#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)/[#218](https://github.com/k4z3x0r/kazexor-patches/issues/218), Zalo [#204](https://github.com/k4z3x0r/kazexor-patches/issues/204)/[#217](https://github.com/k4z3x0r/kazexor-patches/issues/217) ([d35f052](https://github.com/k4z3x0r/kazexor-patches/commit/d35f05288a8e0be1eeed649c737d40006f849450))

## [1.148.0-dev.11](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.10...v1.148.0-dev.11) (2026-12-14)

### ✨ New Features

* **hypic:** add Pro Studio unlocker, upgrade promo suppressor, reinstall guard, and GmsCore bridge ([5c4efd3](https://github.com/k4z3x0r/kazexor-patches/commit/5c4efd30ec95f88170fd88c80a6857a04fda809e))
* **hypic:** hook RemoveWaterMarkSettingConfig and add 9 hidden labs/settings to Hub ([e1e38e1](https://github.com/k4z3x0r/kazexor-patches/commit/e1e38e149d658d324abc1f11c25850d3a0cb6c5a))

### 🐛 Bug Fixes

* **hypic:** guard FacebookShareModuleInitializer on Clone package ([20ac716](https://github.com/k4z3x0r/kazexor-patches/commit/20ac71622e8eeb7f1987311d4b1ddff33afc9494))
* **hypic:** guard RETURN_VOID p0 hooks with isParamIntact(0) ([5e28087](https://github.com/k4z3x0r/kazexor-patches/commit/5e280879f34e5e53cb183a7499cc1ff26756881d))
* **hypic:** passthrough CrackingInterceptor.intercept and block clearDataCache reinstall prompt ([270223d](https://github.com/k4z3x0r/kazexor-patches/commit/270223d864108deee8f3bdcbebb27e1c34fd228f))

## [1.148.0-dev.10](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.9...v1.148.0-dev.10) (2026-12-14)

### ✨ New Features

* **zalo:** consolidate to 50 clean-room patches, add Pro Camera/File Keeper/Media Purge/Per-Chat Stealth & live iOS 27 / Android 18 Dual UI ([3acb20d](https://github.com/k4z3x0r/kazexor-patches/commit/3acb20d29afcf55777dd1b359b89e73f11f46e4b))

## [1.148.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.8...v1.148.0-dev.9) (2026-12-14)

### 🐛 Bug Fixes

* **locket:** hook Native 2.4.1 CameraX photo capture pipeline & live SurfaceView viewfinder overlay ([ceae97e](https://github.com/k4z3x0r/kazexor-patches/commit/ceae97ed1e6fc6a4c1f1d8dd4b731f48d7dacc4b))

## [1.148.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.7...v1.148.0-dev.8) (2026-12-14)

### ✨ New Features

* **locket:** wire all Wave 14 Apex patches into live photo, viewfinder, widget, video, DND, lifecycle, and Studio pipelines ([a2bde39](https://github.com/k4z3x0r/kazexor-patches/commit/a2bde3976f212ab9abb9524b0f65cc1740f7305f))

## [1.148.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.6...v1.148.0-dev.7) (2026-12-14)

### ✨ New Features

* **locket:** expand Locket 2.4.1 to 100 clean-room Morphe patches (+35 Wave 14 Apex patches) ([1cc69a1](https://github.com/k4z3x0r/kazexor-patches/commit/1cc69a1e9cff6726ddc9a98998749222064fff39))

## [1.148.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.5...v1.148.0-dev.6) (2026-12-14)

### ✨ New Features

* **locket:** hook Native 2.4.1 getSpotifyCurrentlyPlayingTrack to Apple Music, YouTube Music & Universal LiveMusicReader ([d347842](https://github.com/k4z3x0r/kazexor-patches/commit/d34784279307c6b2bbaeea750be08e7f54019cde))
* **portfolio:** 20/20 Morphe --validate pass, SDK DEX hooks & 6-Suite consolidation ([b4cbe58](https://github.com/k4z3x0r/kazexor-patches/commit/b4cbe5831cddb00e7c8a9f07fc4fbd9ac7b25fc3))
* **ui:** unify all 20 apps to sleek Zalo-style 'k4z3x0r Setting' native row ([e59014e](https://github.com/k4z3x0r/kazexor-patches/commit/e59014e3d547127e6b346ec7dae25646382a16b4))
* **warp1111:** replace Settings banner with native 1-row Zalo-style button ([e88ecfa](https://github.com/k4z3x0r/kazexor-patches/commit/e88ecfaef58f2f40aa83786b79623fea54bb1dd1))

### 🐛 Bug Fixes

* **locket:** preserve stock streak_config schema, measure real clip duration for adaptive bitrate, and wire final 2.4.1 flags ([ba50a58](https://github.com/k4z3x0r/kazexor-patches/commit/ba50a58af1334eb07393d0e630a66058cec0a71b))
* **multi-app:** resolve GitHub issues [#210](https://github.com/k4z3x0r/kazexor-patches/issues/210), [#209](https://github.com/k4z3x0r/kazexor-patches/issues/209), [#208](https://github.com/k4z3x0r/kazexor-patches/issues/208), [#205](https://github.com/k4z3x0r/kazexor-patches/issues/205), [#204](https://github.com/k4z3x0r/kazexor-patches/issues/204), [#174](https://github.com/k4z3x0r/kazexor-patches/issues/174), [#169](https://github.com/k4z3x0r/kazexor-patches/issues/169) ([d978b79](https://github.com/k4z3x0r/kazexor-patches/commit/d978b79dc3d108c5de7eac699a67721901e7014b))

## [1.148.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.4...v1.148.0-dev.5) (2026-12-14)

### ✨ New Features

* **hub:** add hidden internal debug & config lab launchers to Spotify, Photos, Messenger, CapCut, SoundCloud & Netflix ([0177e00](https://github.com/k4z3x0r/kazexor-patches/commit/0177e00ddb3bd92139ab629ee0587a189eb492e1))
* **locket:** add interactive LocketApexCreativeStudioDialog UI right in Aurora Hub ([1365eb6](https://github.com/k4z3x0r/kazexor-patches/commit/1365eb60134ef9c0f0969c4c532da22b6ce722ff))
* **locket:** add LocketApexCreativeSuite (Color Pop HSL, Black Mist/KiraKira, Golden Hour/Prism, 4 Skin Tones, Polaroid + 7 VIP Frames, Now-Playing Card, Cache Pruner, Friend EXIF, Night Guard) ([66069e1](https://github.com/k4z3x0r/kazexor-patches/commit/66069e10ed86e37804ae8419f16e4a3a4fcec26f))
* **locket:** hook Native 2.4.1 Media3 long-video bitrate with <=5.0 MiB adaptive budget so 15s-60s clips pass Firebase 6 MiB server rule ([97f5533](https://github.com/k4z3x0r/kazexor-patches/commit/97f553300b3ee0ef436fbab40df1de9abb320655))
* **locket:** lift 2.4.1 video duration bytecode cap to 60s, wire all 18 Gold perks, Custom Widget Frame Upload & Private Posting ([3c64ace](https://github.com/k4z3x0r/kazexor-patches/commit/3c64acec74a8092081b35380c7357671a6b7b5b0))
* **wave2:** add 50 app-specific flagship patches & 6 verified DEX hooks across 11 apps (20 apps / 1051 patches) ([f411e96](https://github.com/k4z3x0r/kazexor-patches/commit/f411e96510ca3ed4def4fde4a7a3040e21bf9402))
* **wave3:** complete all 36 remaining flagship patches across 11 apps & 1.1.1.1 DNS trace check (20 apps / 1087 patches) ([ea245e2](https://github.com/k4z3x0r/kazexor-patches/commit/ea245e262a47f3d662054b2a08c04996b6737ac8))
* **wave4:** add 52 original clean-room power-user patches & WireGuard/MASQUE shortcut (20 apps / 1139 patches) ([878db93](https://github.com/k4z3x0r/kazexor-patches/commit/878db9360dfbcc4bd92ce004a259bb56c71fd883))
* **wave5:** add 44 clean-room QoL, data-saver & accessibility patches + WarpSettings launcher (20 apps / 1183 patches) ([cebcdb0](https://github.com/k4z3x0r/kazexor-patches/commit/cebcdb0af14e266098ee3c152217647c73204123))
* **wave6-7:** add 66 clean-room practicality, privacy & OLED longevity patches + LocalDomainFallback shortcut (20 apps / 1249 patches) ([0b480b5](https://github.com/k4z3x0r/kazexor-patches/commit/0b480b558ce7c49d1781079188f77757fbbe4b87))

### 🐛 Bug Fixes

* **ci:** sync renamed Locket Endless Caption Studio patch in FEATURE_GAP_MATRIX.json ([eb866fd](https://github.com/k4z3x0r/kazexor-patches/commit/eb866fdeba7aa6b8aa745a60eb9cdf757270aaf5))
* **locket:** lift 6 MiB (0x600000) video upload file-size cap to 32 MiB (0x2000000) so 15s-60s videos preview and upload cleanly on 2.4.1 ([1654c9c](https://github.com/k4z3x0r/kazexor-patches/commit/1654c9c9be32fd6d82a75109779eae003d3eeb4d))
* **locket:** return valid JSON array for android_overlay_items_enabled so Review/Music/Weather/Location/Poll captions show on 2.4.1 ([e41edeb](https://github.com/k4z3x0r/kazexor-patches/commit/e41edeb6ae3ab0ddb840987dead5043fd996d2e6))
* **locket:** structurally lift all 500..10001ms video duration guards to 60001ms so 60s recording runs crash-free on 2.4.1 ([8ee60bc](https://github.com/k4z3x0r/kazexor-patches/commit/8ee60bc204e9703723c817030713e7f8fe77a2a1))
* **spotify:** intercept Compose & XML color rendering for live Material You & Accent Studio ([#199](https://github.com/k4z3x0r/kazexor-patches/issues/199)) ([33e7415](https://github.com/k4z3x0r/kazexor-patches/commit/33e7415385ed40245938a9b214b32b897edcedd5))

## [1.148.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.3...v1.148.0-dev.4) (2026-12-14)

### ✨ New Features

* **portfolio:** add 9 clean-room app suites, deepen Facebook/CapCut hooks & bump Locket 2.4.1 (20 apps / 1001 patches) ([45d67a3](https://github.com/k4z3x0r/kazexor-patches/commit/45d67a3ea229c4bad87770fcc3e8f146cd1d0bbb))
* **rea:** complete 20-app Morphe cert audit, SoundCloud Vungle hook & 7 hidden debug lab launchers ([8a14e95](https://github.com/k4z3x0r/kazexor-patches/commit/8a14e953ecb93e048ede3ff1fe3119be3c9bdc06))

### 🐛 Bug Fixes

* **ci:** register 11 new package channels in version-sources.json & normalize self-repo NOTICE check ([0369cb0](https://github.com/k4z3x0r/kazexor-patches/commit/0369cb07651296df7d8d91a9c6a34e4e8eb21ed8))

## [1.148.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.2...v1.148.0-dev.3) (2026-12-14)

### ✨ New Features

* **locket:** harden biometric App Lock with AndroidKeyStore AES-256-GCM CryptoObject verification ([00fc16c](https://github.com/k4z3x0r/kazexor-patches/commit/00fc16cfe5a12f34f218790cc3618159b615b1bc))

## [1.148.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.148.0-dev.1...v1.148.0-dev.2) (2026-12-14)

### ✨ New Features

* **locket:** wire all Locket 2.4.1 native Remote Config flags (reCAPTCHA, upload alerts, heartbeat, birthday, FoF, HQ camera) ([61289cf](https://github.com/k4z3x0r/kazexor-patches/commit/61289cfa841d115e19b81cfaaf0ae67cb6a67ef9))

## [1.148.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1...v1.148.0-dev.1) (2026-12-14)

### ✨ New Features

* **locket:** add Play Store 2.4.1 primary target and verify all 9 fresh stock APKs ([fadd7e1](https://github.com/k4z3x0r/kazexor-patches/commit/fadd7e1065da2a5e2a521e20522006d1b75cbe6c))

## [1.147.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.0...v1.147.1) (2026-12-14)

### 🐛 Bug Fixes

* **fblite:** hide X0R Settings banner on Reels/Home and show only on Settings screens ([3e71221](https://github.com/k4z3x0r/kazexor-patches/commit/3e712219d34e291058c1993ddb8b29775c73fa75))
* **instagram:** wire Flag-Secure unlocker bytecode hooks and live DM/View-Once vault ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)) ([9fc09a2](https://github.com/k4z3x0r/kazexor-patches/commit/9fc09a227bb2898366a3b16f799aac7929e2e84e))
* **messenger:** broaden Story Freeze auto-advance triggers and harden Edited Message original badge ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([c794a92](https://github.com/k4z3x0r/kazexor-patches/commit/c794a92a83ba118667daa9fd5bd8e380cab47197))
* **messenger:** unlock in-chat screenshots across all Window/Recents hooks & fix Quicksnap LithoView auto-save ([a163390](https://github.com/k4z3x0r/kazexor-patches/commit/a163390d3422d9ff6c4eff59c217cf4ecc5acce3))
* **photos,spotify:** fix [#202](https://github.com/k4z3x0r/kazexor-patches/issues/202) playback speed/seek bar and [#199](https://github.com/k4z3x0r/kazexor-patches/issues/199) accent studio tinting ([475c3a0](https://github.com/k4z3x0r/kazexor-patches/commit/475c3a024c27569e5cf9cda2bfad59a2dee48b56))
* **photos:** fall back to inline PhotosSettingsDialog on root-mount installs ([#206](https://github.com/k4z3x0r/kazexor-patches/issues/206)) ([95fa72c](https://github.com/k4z3x0r/kazexor-patches/commit/95fa72c8a42dc5c42e3aac4a177363be92e0cf24))
* **photos:** hide speed/loop mini-bar on static images and harden Media3 playback speed hook ([#202](https://github.com/k4z3x0r/kazexor-patches/issues/202)) ([a436e4c](https://github.com/k4z3x0r/kazexor-patches/commit/a436e4c5c3f2977e15c4f6b864c38b37f1cc2d54))
* **spotify:** watch Settings fragment transitions so Spotify X0R row mounts reliably ([69fe860](https://github.com/k4z3x0r/kazexor-patches/commit/69fe860cdb0a7cc4fe0785f31054639ce3c1e051))
* **zalo:** add guaranteed frosted card background to chatlist long-press popover menu ([#204](https://github.com/k4z3x0r/kazexor-patches/issues/204)) ([348acd3](https://github.com/k4z3x0r/kazexor-patches/commit/348acd32ecbbd046c74c00bdb1c77bf4597941ea))

## [1.147.1-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.7...v1.147.1-dev.8) (2026-12-14)

### 🐛 Bug Fixes

* **messenger:** unlock in-chat screenshots across all Window/Recents hooks & fix Quicksnap LithoView auto-save ([a163390](https://github.com/k4z3x0r/kazexor-patches/commit/a163390d3422d9ff6c4eff59c217cf4ecc5acce3))

## [1.147.1-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.6...v1.147.1-dev.7) (2026-12-14)

### 🐛 Bug Fixes

* **messenger:** broaden Story Freeze auto-advance triggers and harden Edited Message original badge ([#169](https://github.com/k4z3x0r/kazexor-patches/issues/169)) ([c794a92](https://github.com/k4z3x0r/kazexor-patches/commit/c794a92a83ba118667daa9fd5bd8e380cab47197))
* **spotify:** watch Settings fragment transitions so Spotify X0R row mounts reliably ([69fe860](https://github.com/k4z3x0r/kazexor-patches/commit/69fe860cdb0a7cc4fe0785f31054639ce3c1e051))

## [1.147.1-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.5...v1.147.1-dev.6) (2026-12-14)

### 🐛 Bug Fixes

* **photos:** fall back to inline PhotosSettingsDialog on root-mount installs ([#206](https://github.com/k4z3x0r/kazexor-patches/issues/206)) ([95fa72c](https://github.com/k4z3x0r/kazexor-patches/commit/95fa72c8a42dc5c42e3aac4a177363be92e0cf24))

## [1.147.1-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.4...v1.147.1-dev.5) (2026-12-14)

### 🐛 Bug Fixes

* **fblite:** hide X0R Settings banner on Reels/Home and show only on Settings screens ([3e71221](https://github.com/k4z3x0r/kazexor-patches/commit/3e712219d34e291058c1993ddb8b29775c73fa75))

## [1.147.1-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.3...v1.147.1-dev.4) (2026-12-14)

### 🐛 Bug Fixes

* **instagram:** wire Flag-Secure unlocker bytecode hooks and live DM/View-Once vault ([#205](https://github.com/k4z3x0r/kazexor-patches/issues/205)) ([9fc09a2](https://github.com/k4z3x0r/kazexor-patches/commit/9fc09a227bb2898366a3b16f799aac7929e2e84e))

## [1.147.1-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.2...v1.147.1-dev.3) (2026-12-14)

### 🐛 Bug Fixes

* **photos,spotify:** fix [#202](https://github.com/k4z3x0r/kazexor-patches/issues/202) playback speed/seek bar and [#199](https://github.com/k4z3x0r/kazexor-patches/issues/199) accent studio tinting ([475c3a0](https://github.com/k4z3x0r/kazexor-patches/commit/475c3a024c27569e5cf9cda2bfad59a2dee48b56))

## [1.147.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.1-dev.1...v1.147.1-dev.2) (2026-12-14)

### 🐛 Bug Fixes

* **zalo:** add guaranteed frosted card background to chatlist long-press popover menu ([#204](https://github.com/k4z3x0r/kazexor-patches/issues/204)) ([348acd3](https://github.com/k4z3x0r/kazexor-patches/commit/348acd32ecbbd046c74c00bdb1c77bf4597941ea))

## [1.147.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.147.0...v1.147.1-dev.1) (2026-12-14)

### 🐛 Bug Fixes

* **photos:** hide speed/loop mini-bar on static images and harden Media3 playback speed hook ([#202](https://github.com/k4z3x0r/kazexor-patches/issues/202)) ([a436e4c](https://github.com/k4z3x0r/kazexor-patches/commit/a436e4c5c3f2977e15c4f6b864c38b37f1cc2d54))

## [1.147.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.146.1...v1.147.0) (2026-12-14)

### ✨ New Features

* **zalo,messenger:** add Zalo Apex Elite Wave (17 features), Messenger Quicksnap replay vault & iOS 27 Taptic Liquid Glass ([5428f1a](https://github.com/k4z3x0r/kazexor-patches/commit/5428f1a6670cac043441897ab2c37aa48ce65537))

## [1.147.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.146.0...v1.147.0-dev.1) (2026-12-14)

### ✨ New Features

* **zalo,messenger:** add Zalo Apex Elite Wave (17 features), Messenger Quicksnap replay vault & iOS 27 Taptic Liquid Glass ([5428f1a](https://github.com/k4z3x0r/kazexor-patches/commit/5428f1a6670cac043441897ab2c37aa48ce65537))

## [1.146.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.146.0...v1.146.1) (2026-12-14)

### 🐛 Bug Fixes

* **netflix:** expand relative manifest component names and rewrite custom permissions in ClonePackagePatch ([b39e4c8](https://github.com/k4z3x0r/kazexor-patches/commit/b39e4c8bbf6889aaaa05b4ac7c40ca67de6e297e))
* **spotify:** hook Android 13+ PackageInfoFlags & hasSigningCertificate, keep signature trust in Safe Mode, add Material You Accent Studio ([9767041](https://github.com/k4z3x0r/kazexor-patches/commit/9767041b8e0cc0b6340f0c58126c1b4abf65772f))

## [1.146.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.145.0...v1.146.0) (2026-12-14)

### ✨ New Features

* **spotify:** consolidate 94 features into 48 flagship patches with 20 audiophile & cross-platform engines ([2aa8a0f](https://github.com/k4z3x0r/kazexor-patches/commit/2aa8a0fcd11d13a788ab338a65ce64b18375e58e))

### 🐛 Bug Fixes

* **instagram,photos,shared-ui:** fix Instagram Hub fragment watcher & launcher shortcut eviction ([#194](https://github.com/k4z3x0r/kazexor-patches/issues/194)), add Photos Storage Hygiene image previews & Select All toggle ([#195](https://github.com/k4z3x0r/kazexor-patches/issues/195)) ([ca131a3](https://github.com/k4z3x0r/kazexor-patches/commit/ca131a3648cd234b1f26f1dfec1b57f3641b0d4e))
* **instagram:** prevent duplicate launcher icons and clean up blocked gesture cancellation ([4eba0ad](https://github.com/k4z3x0r/kazexor-patches/commit/4eba0ad34290d544d8b55a58113b5ab812c471d6))

## [1.145.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.145.0...v1.145.1-dev.1) (2026-12-14)

### 🐛 Bug Fixes

* **instagram,photos,shared-ui:** fix Instagram Hub fragment watcher & launcher shortcut eviction ([#194](https://github.com/k4z3x0r/kazexor-patches/issues/194)), add Photos Storage Hygiene image previews & Select All toggle ([#195](https://github.com/k4z3x0r/kazexor-patches/issues/195)) ([ca131a3](https://github.com/k4z3x0r/kazexor-patches/commit/ca131a3648cd234b1f26f1dfec1b57f3641b0d4e))

## [1.145.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.144.0...v1.145.0) (2026-12-14)

### ✨ New Features

* **spotify:** add 4 exclusive KazeXor weapons & 8 interactive Aurora Hub studios (74 patches) ([0d8a82c](https://github.com/k4z3x0r/kazexor-patches/commit/0d8a82c35631527997d7d89bd0d4568be87680c8))

## [1.145.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.144.0...v1.145.0-dev.1) (2026-12-14)

### ✨ New Features

* **spotify:** add 4 exclusive KazeXor weapons & 8 interactive Aurora Hub studios (74 patches) ([0d8a82c](https://github.com/k4z3x0r/kazexor-patches/commit/0d8a82c35631527997d7d89bd0d4568be87680c8))

## [1.144.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.143.0...v1.144.0) (2026-12-14)

### ✨ New Features

* **spotify:** add 7 clean-room ecosystem patches (70 total: Auto/DHU, Coil3 Data Saver, Scroll Lock, Shuffle+, Accent Studio, Vinyl DSP, LAN Streamer) ([a17ace5](https://github.com/k4z3x0r/kazexor-patches/commit/a17ace568cc19c1f6d5177ef471a97bac1a258d2))
* **spotify:** unlock all 9 remaining hidden feature labs (+70 flags, 63 patches) & ad auto-dismiss ([7ea9936](https://github.com/k4z3x0r/kazexor-patches/commit/7ea993633a4df58d534f992011efbda7a96379fd))

### 🐛 Bug Fixes

* **zalo:** enforce Hide tab titles when glass drop is OFF, across layout/tab switches, and in live preview ([ef7c0a7](https://github.com/k4z3x0r/kazexor-patches/commit/ef7c0a70f2846a7ab4f082e86ab3c9650ce28fb8))

## [1.144.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.144.0-dev.1...v1.144.0-dev.2) (2026-12-14)

### ✨ New Features

* **spotify:** add 7 clean-room ecosystem patches (70 total: Auto/DHU, Coil3 Data Saver, Scroll Lock, Shuffle+, Accent Studio, Vinyl DSP, LAN Streamer) ([a17ace5](https://github.com/k4z3x0r/kazexor-patches/commit/a17ace568cc19c1f6d5177ef471a97bac1a258d2))

## [1.144.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.143.0...v1.144.0-dev.1) (2026-12-14)

### ✨ New Features

* **spotify:** unlock all 9 remaining hidden feature labs (+70 flags, 63 patches) & ad auto-dismiss ([7ea9936](https://github.com/k4z3x0r/kazexor-patches/commit/7ea993633a4df58d534f992011efbda7a96379fd))

### 🐛 Bug Fixes

* **zalo:** enforce Hide tab titles when glass drop is OFF, across layout/tab switches, and in live preview ([ef7c0a7](https://github.com/k4z3x0r/kazexor-patches/commit/ef7c0a70f2846a7ab4f082e86ab3c9650ce28fb8))

## [1.143.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.142.0...v1.143.0) (2026-12-14)

### ✨ New Features

* **spotify:** unlock all 9 remaining hidden feature labs (+70 flags, 63 patches) & ad auto-dismiss ([f22e45d](https://github.com/k4z3x0r/kazexor-patches/commit/f22e45da336e7c8fda58ea507973e8be11b36fa6))

### 🐛 Bug Fixes

* **security,ci,photos,netflix,instagram:** harden feedback gateway & release gates, fix SQLite/Trakt/AI-Sub/icon bugs, and sync 9-app 815-patch metadata ([6c1b69c](https://github.com/k4z3x0r/kazexor-patches/commit/6c1b69ce5ebaebcee3b2c3e235649da3f9c934b7))

## [1.143.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.142.1-dev.1...v1.143.0-dev.1) (2026-12-14)

### ✨ New Features

* **spotify:** unlock all 9 remaining hidden feature labs (+70 flags, 63 patches) & ad auto-dismiss ([f22e45d](https://github.com/k4z3x0r/kazexor-patches/commit/f22e45da336e7c8fda58ea507973e8be11b36fa6))

## [1.142.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.142.0...v1.142.1-dev.1) (2026-12-14)

### 🐛 Bug Fixes

* **security,ci,photos,netflix,instagram:** harden feedback gateway & release gates, fix SQLite/Trakt/AI-Sub/icon bugs, and sync 9-app 815-patch metadata ([6c1b69c](https://github.com/k4z3x0r/kazexor-patches/commit/6c1b69ce5ebaebcee3b2c3e235649da3f9c934b7))

## [1.142.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.141.0...v1.142.0) (2026-12-14)

### ✨ New Features

* **instagram:** add Custom Launcher Icon, 26 MobileConfig presets, and exact 250-patch consolidation ([43e2010](https://github.com/k4z3x0r/kazexor-patches/commit/43e201094990a9fbb11d2dbc111a843c6b247193))
* **spotify:** add 4-layer clean-room ad blocker and 4 hidden labs (54 patches) ([95a0f49](https://github.com/k4z3x0r/kazexor-patches/commit/95a0f491076e18e068880a1b6690c2c4ca9c2601))

### 🐛 Bug Fixes

* **photos:** preserve official Google Photos icon and use Stock Pinwheel as default launcher preset ([ff1d854](https://github.com/k4z3x0r/kazexor-patches/commit/ff1d854e553acf8b13259753be85817be10346f5))

## [1.142.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.141.0...v1.142.0-dev.1) (2026-12-14)

### ✨ New Features

* **instagram:** add Custom Launcher Icon, 26 MobileConfig presets, and exact 250-patch consolidation ([43e2010](https://github.com/k4z3x0r/kazexor-patches/commit/43e201094990a9fbb11d2dbc111a843c6b247193))
* **spotify:** add 4-layer clean-room ad blocker and 4 hidden labs (54 patches) ([95a0f49](https://github.com/k4z3x0r/kazexor-patches/commit/95a0f491076e18e068880a1b6690c2c4ca9c2601))

### 🐛 Bug Fixes

* **photos:** preserve official Google Photos icon and use Stock Pinwheel as default launcher preset ([ff1d854](https://github.com/k4z3x0r/kazexor-patches/commit/ff1d854e553acf8b13259753be85817be10346f5))

## [1.141.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.140.0...v1.141.0) (2026-12-14)

### ✨ New Features

* **photos:** show live backed-up total photos & videos counter on Home, Hub & Settings ([59d6380](https://github.com/k4z3x0r/kazexor-patches/commit/59d63804af7d565547e8301703b75356f1add4cb))

### 🐛 Bug Fixes

* **spotify:** restore official APK signature trust on re-signed builds ([#179](https://github.com/k4z3x0r/kazexor-patches/issues/179), [#176](https://github.com/k4z3x0r/kazexor-patches/issues/176)) ([cce5173](https://github.com/k4z3x0r/kazexor-patches/commit/cce5173665ebe6375deebfd94fd8f299d01b9bfe))

## [1.140.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.140.0...v1.140.1-dev.1) (2026-12-14)

### 🐛 Bug Fixes

* **spotify:** restore official APK signature trust on re-signed builds ([#179](https://github.com/k4z3x0r/kazexor-patches/issues/179), [#176](https://github.com/k4z3x0r/kazexor-patches/issues/176)) ([cce5173](https://github.com/k4z3x0r/kazexor-patches/commit/cce5173665ebe6375deebfd94fd8f299d01b9bfe))

## [1.140.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.139.1...v1.140.0) (2026-12-14)

### ✨ New Features

* **zalo:** add Hide tab titles (icons only) toggle in Liquid Glass Navigation Bar ([c2e13d4](https://github.com/k4z3x0r/kazexor-patches/commit/c2e13d4f59b993004dddcb71281f9680b391c4bd))

### 🐛 Bug Fixes

* **locket,zalo,maps:** native 2.2.3 camera color control (LOCKET-NEW-01), rounded bar overflow guard (ZALO-NEW-09), and 10-20km Route Weather HUD (MAP-FR-NEW-01) ([94de3e0](https://github.com/k4z3x0r/kazexor-patches/commit/94de3e0b14a017488c60a194c62050e5d64a8213))
* **maps:** declare maps.app.goo.gl and app.goo.gl https hosts on clone intent-filters ([#182](https://github.com/k4z3x0r/kazexor-patches/issues/182)) ([32145de](https://github.com/k4z3x0r/kazexor-patches/commit/32145deb39d98d16e4bf9f7a0c0266b3e0188fc9))
* **spotify:** bundle EsperantoGetAdsPatch in Recommended (default=true, in-app OFF) and align clone category ([#178](https://github.com/k4z3x0r/kazexor-patches/issues/178)) ([e228006](https://github.com/k4z3x0r/kazexor-patches/commit/e228006c43c890608a721bb51afcbf38f0653f63))

## [1.140.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.139.1-dev.2...v1.140.0-dev.1) (2026-12-14)

### ✨ New Features

* **zalo:** add Hide tab titles (icons only) toggle in Liquid Glass Navigation Bar ([c2e13d4](https://github.com/k4z3x0r/kazexor-patches/commit/c2e13d4f59b993004dddcb71281f9680b391c4bd))

### 🐛 Bug Fixes

* **locket,zalo,maps:** native 2.2.3 camera color control (LOCKET-NEW-01), rounded bar overflow guard (ZALO-NEW-09), and 10-20km Route Weather HUD (MAP-FR-NEW-01) ([94de3e0](https://github.com/k4z3x0r/kazexor-patches/commit/94de3e0b14a017488c60a194c62050e5d64a8213))
* **maps:** declare maps.app.goo.gl and app.goo.gl https hosts on clone intent-filters ([#182](https://github.com/k4z3x0r/kazexor-patches/issues/182)) ([32145de](https://github.com/k4z3x0r/kazexor-patches/commit/32145deb39d98d16e4bf9f7a0c0266b3e0188fc9))
* **spotify:** bundle EsperantoGetAdsPatch in Recommended (default=true, in-app OFF) and align clone category ([#178](https://github.com/k4z3x0r/kazexor-patches/issues/178)) ([e228006](https://github.com/k4z3x0r/kazexor-patches/commit/e228006c43c890608a721bb51afcbf38f0653f63))

## [1.139.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.139.1-dev.1...v1.139.1-dev.2) (2026-12-14)

### 🐛 Bug Fixes

* **zalo:** lower AppTarget minSdk from 32 to 26 to support Android 8-12 (API 26-31) ([0e05fd8](https://github.com/k4z3x0r/kazexor-patches/commit/0e05fd87d0716285af59403048b5d1c07dc66770))

## [1.139.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.139.0...v1.139.1-dev.1) (2026-12-14)

### 🐛 Bug Fixes

* **locket,messenger:** unlock native 2.2.3 Now Playing/Weather RC flags ([#170](https://github.com/k4z3x0r/kazexor-patches/issues/170)) and add Hide in-app Aurora Settings entry toggle ([#172](https://github.com/k4z3x0r/kazexor-patches/issues/172)) ([0a59c60](https://github.com/k4z3x0r/kazexor-patches/commit/0a59c6029b1d2c26b5f2da3d1a08a7c6e57e633e))

## [1.139.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.138.0...v1.139.0) (2026-12-14)

### ✨ New Features

* **fblite:** add 54-patch clean-room Facebook Lite suite with Tier-2 secondary DEX patcher ([375a7a8](https://github.com/k4z3x0r/kazexor-patches/commit/375a7a8178b39939d4e511883bb8c516012f5fe1))
* **ui-ux,portfolio:** unify Zalo-style native Settings row, Aurora Pro Weapons, 00..08 categories across all 9 apps, and wave expansions ([2a46f3a](https://github.com/k4z3x0r/kazexor-patches/commit/2a46f3af8f7e128f85e21227ebde65dad740c593))

## [1.139.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.138.0...v1.139.0-dev.1) (2026-12-14)

### ✨ New Features

* **fblite:** add 54-patch clean-room Facebook Lite suite with Tier-2 secondary DEX patcher ([375a7a8](https://github.com/k4z3x0r/kazexor-patches/commit/375a7a8178b39939d4e511883bb8c516012f5fe1))
* **ui-ux,portfolio:** unify Zalo-style native Settings row, Aurora Pro Weapons, 00..08 categories across all 9 apps, and wave expansions ([2a46f3a](https://github.com/k4z3x0r/kazexor-patches/commit/2a46f3af8f7e128f85e21227ebde65dad740c593))

## [1.138.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.138.0-dev.1...v1.138.0-dev.2) (2026-12-14)

### ✨ New Features

* **fblite:** add 54-patch clean-room Facebook Lite suite with Tier-2 secondary DEX patcher ([375a7a8](https://github.com/k4z3x0r/kazexor-patches/commit/375a7a8178b39939d4e511883bb8c516012f5fe1))

## [1.138.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0...v1.138.0-dev.1) (2026-12-14)

### ✨ New Features

* **portfolio:** add Facebook Lite suite and expand Instagram, Maps, Messenger, and Photos to 735 clean-room patches ([9c0cd38](https://github.com/k4z3x0r/kazexor-patches/commit/9c0cd38a39936f43f65a10ad3499d28e3fda4799))

### 🐛 Bug Fixes

* **ci,messenger,photos:** guard API 30+ cutout mode, ReturnVoidSafety hook, and sync FEATURE_GAP_MATRIX counts ([850968c](https://github.com/k4z3x0r/kazexor-patches/commit/850968ca1d3fb8be435e9db4258611900060ff85))
* **compat:** register com.facebook.lite in version-sources.json ([3c809b3](https://github.com/k4z3x0r/kazexor-patches/commit/3c809b3c771e48c190bc6d7fc0d697738ed99439))

## [1.137.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.136.0...v1.137.0) (2026-12-13)

### ✨ New Features

* **all:** upgrade StructuralFlagHookEngine for R8/Redex interface & URI anchors + int/long flags across all 6 Lab apps ([9240c16](https://github.com/k4z3x0r/kazexor-patches/commit/9240c16ffd9ef70ca1dea6a7dc2a2918364bc9bd))
* **aurora-ui,instagram:** redesign 3-channel step-by-step Support & Bug Report UX across all 8 apps ([efec673](https://github.com/k4z3x0r/kazexor-patches/commit/efec673d05a695fdfe67cdf1843d6215f825bd14))
* **locket,instagram,zalo:** add 5 CCD digicam filters ([#148](https://github.com/k4z3x0r/kazexor-patches/issues/148)), block Instagram Meta Verified/Subscriptions upsells, and add instant pause sync for Zalo 0MB Google Photos ([2e38def](https://github.com/k4z3x0r/kazexor-patches/commit/2e38def3837978963765695f61f2afb59a20a42c))
* **spotify,instagram:** add Spotify Hidden Labs (4 patches), Instagram Tigon/Clipboard hooks & Wave 2 (5 patches) ([f55c46e](https://github.com/k4z3x0r/kazexor-patches/commit/f55c46e92e6fa44f15b8c61702562afd3cbba746))
* **ui:** add 1-tap Enable All curated hidden flags button to AuroraFlagLabDialog across all 6 apps ([3708ef0](https://github.com/k4z3x0r/kazexor-patches/commit/3708ef05564f52afce5b282bacdbcde592254c02))

### 🐛 Bug Fixes

* **instagram:** declare minSdk = 28 on 458.0.0.58.163 AppTarget ([0ea2425](https://github.com/k4z3x0r/kazexor-patches/commit/0ea2425151ad0b41ad56ff628fb89eceac5ed288))
* **locket:** align Locket 2.2.3 AppTarget minSdk to 29 per stock APK ([0947081](https://github.com/k4z3x0r/kazexor-patches/commit/094708155be20db34f8b94b005a77dd0d467d623))
* **locket:** bridge full overlay_items caption catalog on Native 2.2.3+ ([30c6f6a](https://github.com/k4z3x0r/kazexor-patches/commit/30c6f6abdad22b28e5647868ed0cd9d1e8ae9744))
* **maps,instagram:** enforce default-OFF pill init and Settings-only ModalActivity entry ([2ab405e](https://github.com/k4z3x0r/kazexor-patches/commit/2ab405e1dadfebe95878cc281a235031f8c1dc0c))
* **shared-ui,zalo:** prevent Settings card overlap on narrow screens ([#174](https://github.com/k4z3x0r/kazexor-patches/issues/174)) and add Contacts tab call confirmation (ZALO-NEW-08) ([ec62673](https://github.com/k4z3x0r/kazexor-patches/commit/ec62673406e4c45f44ad4a445b2ee64935e27674))
* **spotify:** detect single-Activity Settings header and show 1-time Hub discovery hint ([fe137f7](https://github.com/k4z3x0r/kazexor-patches/commit/fe137f7036f939f2b74fda4f6bb1e9cea1cab10e))
* **spotify:** route zaxor-spotify://settings directly to exported SpotifySettingsActivity ([e0f226e](https://github.com/k4z3x0r/kazexor-patches/commit/e0f226eb6dc96abd6e46f4f1ca7391024ef65381))
* **zalo,maps,messenger:** resolve Gmail Feedback [#02](https://github.com/k4z3x0r/kazexor-patches/issues/02) (ZALO-NEW-06/07, MAP-NEW-01, MSG-NEW-02) ([60313e0](https://github.com/k4z3x0r/kazexor-patches/commit/60313e08af7c7188f85975a92a33b8987cbcdd7c))
* **zalo,messenger:** align Zalo composer right icon symmetrically and harden Messenger Liquid Glass ([be4ea88](https://github.com/k4z3x0r/kazexor-patches/commit/be4ea88727c96a7cb4224645ad3ea27baaa59c58))
* **zalo,photos:** decouple Zalo AMOLED bubble glass ([#78](https://github.com/k4z3x0r/kazexor-patches/issues/78)) and add Photos hide-in-app-settings toggle ([#171](https://github.com/k4z3x0r/kazexor-patches/issues/171)) ([dc80eaf](https://github.com/k4z3x0r/kazexor-patches/commit/dc80eafcbcc0df989c0909761f505f3c8cebc203))
* **zalo:** claim ACTION_DOWN on non-interactive empty-tab views so InboxFilter tab swipe never drops ([ec0089d](https://github.com/k4z3x0r/kazexor-patches/commit/ec0089dbee2df4f146d5d7477bea69911002996f))

## [1.137.0-dev.16](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.15...v1.137.0-dev.16) (2026-12-13)

### ✨ New Features

* **aurora-ui,instagram:** redesign 3-channel step-by-step Support & Bug Report UX across all 8 apps ([efec673](https://github.com/k4z3x0r/kazexor-patches/commit/efec673d05a695fdfe67cdf1843d6215f825bd14))

## [1.137.0-dev.15](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.14...v1.137.0-dev.15) (2026-12-13)

### 🐛 Bug Fixes

* **instagram:** declare minSdk = 28 on 458.0.0.58.163 AppTarget ([0ea2425](https://github.com/k4z3x0r/kazexor-patches/commit/0ea2425151ad0b41ad56ff628fb89eceac5ed288))

## [1.137.0-dev.14](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.13...v1.137.0-dev.14) (2026-12-13)

### 🐛 Bug Fixes

* **maps,instagram:** enforce default-OFF pill init and Settings-only ModalActivity entry ([2ab405e](https://github.com/k4z3x0r/kazexor-patches/commit/2ab405e1dadfebe95878cc281a235031f8c1dc0c))

## [1.137.0-dev.13](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.12...v1.137.0-dev.13) (2026-12-13)

### 🐛 Bug Fixes

* **shared-ui,zalo:** prevent Settings card overlap on narrow screens ([#174](https://github.com/k4z3x0r/kazexor-patches/issues/174)) and add Contacts tab call confirmation (ZALO-NEW-08) ([ec62673](https://github.com/k4z3x0r/kazexor-patches/commit/ec62673406e4c45f44ad4a445b2ee64935e27674))

## [1.137.0-dev.12](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.11...v1.137.0-dev.12) (2026-12-13)

### 🐛 Bug Fixes

* **zalo,photos:** decouple Zalo AMOLED bubble glass ([#78](https://github.com/k4z3x0r/kazexor-patches/issues/78)) and add Photos hide-in-app-settings toggle ([#171](https://github.com/k4z3x0r/kazexor-patches/issues/171)) ([dc80eaf](https://github.com/k4z3x0r/kazexor-patches/commit/dc80eafcbcc0df989c0909761f505f3c8cebc203))

## [1.137.0-dev.11](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.10...v1.137.0-dev.11) (2026-12-13)

### 🐛 Bug Fixes

* **zalo,maps,messenger:** resolve Gmail Feedback [#02](https://github.com/k4z3x0r/kazexor-patches/issues/02) (ZALO-NEW-06/07, MAP-NEW-01, MSG-NEW-02) ([60313e0](https://github.com/k4z3x0r/kazexor-patches/commit/60313e08af7c7188f85975a92a33b8987cbcdd7c))

## [1.137.0-dev.10](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.9...v1.137.0-dev.10) (2026-12-13)

### 🐛 Bug Fixes

* **spotify:** detect single-Activity Settings header and show 1-time Hub discovery hint ([fe137f7](https://github.com/k4z3x0r/kazexor-patches/commit/fe137f7036f939f2b74fda4f6bb1e9cea1cab10e))

## [1.137.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.8...v1.137.0-dev.9) (2026-12-13)

### 🐛 Bug Fixes

* **zalo,messenger:** align Zalo composer right icon symmetrically and harden Messenger Liquid Glass ([be4ea88](https://github.com/k4z3x0r/kazexor-patches/commit/be4ea88727c96a7cb4224645ad3ea27baaa59c58))

## [1.137.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.7...v1.137.0-dev.8) (2026-12-13)

### 🐛 Bug Fixes

* **locket:** align Locket 2.2.3 AppTarget minSdk to 29 per stock APK ([0947081](https://github.com/k4z3x0r/kazexor-patches/commit/094708155be20db34f8b94b005a77dd0d467d623))

## [1.137.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.6...v1.137.0-dev.7) (2026-12-13)

### 🐛 Bug Fixes

* **spotify:** route zaxor-spotify://settings directly to exported SpotifySettingsActivity ([e0f226e](https://github.com/k4z3x0r/kazexor-patches/commit/e0f226eb6dc96abd6e46f4f1ca7391024ef65381))

## [1.137.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.5...v1.137.0-dev.6) (2026-12-13)

### ✨ New Features

* **spotify,instagram:** add Spotify Hidden Labs (4 patches), Instagram Tigon/Clipboard hooks & Wave 2 (5 patches) ([f55c46e](https://github.com/k4z3x0r/kazexor-patches/commit/f55c46e92e6fa44f15b8c61702562afd3cbba746))

## [1.137.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.4...v1.137.0-dev.5) (2026-12-13)

### ✨ New Features

* **ui:** add 1-tap Enable All curated hidden flags button to AuroraFlagLabDialog across all 6 apps ([3708ef0](https://github.com/k4z3x0r/kazexor-patches/commit/3708ef05564f52afce5b282bacdbcde592254c02))

## [1.137.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.3...v1.137.0-dev.4) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** claim ACTION_DOWN on non-interactive empty-tab views so InboxFilter tab swipe never drops ([ec0089d](https://github.com/k4z3x0r/kazexor-patches/commit/ec0089dbee2df4f146d5d7477bea69911002996f))

## [1.137.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.2...v1.137.0-dev.3) (2026-12-13)

### 🐛 Bug Fixes

* **locket:** bridge full overlay_items caption catalog on Native 2.2.3+ ([30c6f6a](https://github.com/k4z3x0r/kazexor-patches/commit/30c6f6abdad22b28e5647868ed0cd9d1e8ae9744))

## [1.137.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.137.0-dev.1...v1.137.0-dev.2) (2026-12-13)

### ✨ New Features

* **locket,instagram,zalo:** add 5 CCD digicam filters ([#148](https://github.com/k4z3x0r/kazexor-patches/issues/148)), block Instagram Meta Verified/Subscriptions upsells, and add instant pause sync for Zalo 0MB Google Photos ([2e38def](https://github.com/k4z3x0r/kazexor-patches/commit/2e38def3837978963765695f61f2afb59a20a42c))

## [1.137.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.136.0...v1.137.0-dev.1) (2026-12-13)

### ✨ New Features

* **all:** upgrade StructuralFlagHookEngine for R8/Redex interface & URI anchors + int/long flags across all 6 Lab apps ([9240c16](https://github.com/k4z3x0r/kazexor-patches/commit/9240c16ffd9ef70ca1dea6a7dc2a2918364bc9bd))

## [1.136.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.1...v1.136.0) (2026-12-13)

### ✨ New Features

* **locket:** unlock all 7 remaining Locket 2.2.3 native Remote Config hidden flags ([cb58aba](https://github.com/k4z3x0r/kazexor-patches/commit/cb58abacbaf459697d624c2195a3f4bb726dcdb3))
* **zalo:** add 0 MB Google Photos Mod media sync bridge (Pictures/Zalo & Movies/Zalo, SHA-256 deduplicated) ([d415736](https://github.com/k4z3x0r/kazexor-patches/commit/d41573608dc2f0076a96df360893d5d4152adb47))
* **zalo:** wire 22 Wave-2 verified hidden client flags into ZaloRemoteConfig Lab ([f148b42](https://github.com/k4z3x0r/kazexor-patches/commit/f148b42afd87ec2b4a850fa92f560ab2cab07118))

## [1.136.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.1...v1.136.0-dev.1) (2026-12-13)

### ✨ New Features

* **locket:** unlock all 7 remaining Locket 2.2.3 native Remote Config hidden flags ([cb58aba](https://github.com/k4z3x0r/kazexor-patches/commit/cb58abacbaf459697d624c2195a3f4bb726dcdb3))
* **zalo:** add 0 MB Google Photos Mod media sync bridge (Pictures/Zalo & Movies/Zalo, SHA-256 deduplicated) ([d415736](https://github.com/k4z3x0r/kazexor-patches/commit/d41573608dc2f0076a96df360893d5d4152adb47))
* **zalo:** wire 22 Wave-2 verified hidden client flags into ZaloRemoteConfig Lab ([f148b42](https://github.com/k4z3x0r/kazexor-patches/commit/f148b42afd87ec2b4a850fa92f560ab2cab07118))

## [1.135.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0...v1.135.1) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** accept listTopInWindow == 0 in InboxFilter so Full-Bleed chat list never overlaps search bar ([#160](https://github.com/k4z3x0r/kazexor-patches/issues/160)) ([bc2626a](https://github.com/k4z3x0r/kazexor-patches/commit/bc2626a25eaf89ab91a66da05646d8f8b15d6f30))

## [1.135.0-dev.9](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.8...v1.135.0-dev.9) (2026-12-13)

### ✨ New Features

* **messenger:** add custom colors and animated text effects for recalled messages ([c3afeff](https://github.com/k4z3x0r/kazexor-patches/commit/c3afefff6338723ae1cddea71c93e0cb2e1cf0e0))
* **messenger:** add Wave G/H, Meta One app icons, hidden features unlocker & Quicksnap Daily Vault ([8f3acc3](https://github.com/k4z3x0r/kazexor-patches/commit/8f3acc3d4ebd1344817999263163db98661edd69))
* **messenger:** expand anti-recall customization studio with presets, custom label, font styles, and 11 effects ([293dc30](https://github.com/k4z3x0r/kazexor-patches/commit/293dc30f7342b3e060d15434fc3e461fbc305c4a))

### 🐛 Bug Fixes

* **zalo:** accept listTopInWindow == 0 in InboxFilter so Full-Bleed chat list never overlaps search bar ([#160](https://github.com/k4z3x0r/kazexor-patches/issues/160)) ([bc2626a](https://github.com/k4z3x0r/kazexor-patches/commit/bc2626a25eaf89ab91a66da05646d8f8b15d6f30))

## [1.135.0-dev.8](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.7...v1.135.0-dev.8) (2026-12-13)

### 🐛 Bug Fixes

* **messenger,zalo:** fix Messenger anti-recall defaults & matching, redirect Zalo '+' reaction button, and add auto-expand incoming chat bubbles ([09824d4](https://github.com/k4z3x0r/kazexor-patches/commit/09824d4da9757b889d6b81d2c940dbc7e89f6e0e))

## [1.135.0-dev.7](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.6...v1.135.0-dev.7) (2026-12-13)

### ✨ New Features

* **all:** add 8-app Hidden Features & Dynamic Flag Labs, in-memory structural hooks, Instagram 5-patch power suite, and Spotify LRC/Speed studio ([6b8a766](https://github.com/k4z3x0r/kazexor-patches/commit/6b8a766db4181642a1878ae3314c95001fde093c))

## [1.135.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.5...v1.135.0-dev.6) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** use absolute max(baseTop, overlap + gap) in InboxFilter to eliminate 52dp gap below filter dock ([24af20b](https://github.com/k4z3x0r/kazexor-patches/commit/24af20b1d1e16ec4b430cbd2c5be287bb787068b))

## [1.135.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.4...v1.135.0-dev.5) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** stop InboxFilter swipe fallback from hijacking ZdsTabBar ('Khác') or adding black gap ([#158](https://github.com/k4z3x0r/kazexor-patches/issues/158)), and remove background-warping V-Line slimming ([aafdf00](https://github.com/k4z3x0r/kazexor-patches/commit/aafdf00cb9faa6d43c6d555c49d2caa467795bcd))

## [1.135.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.3...v1.135.0-dev.4) (2026-12-13)

### 🐛 Bug Fixes

* **maps,zalo:** contain Maps DroidGuard SecurityException ([#118](https://github.com/k4z3x0r/kazexor-patches/issues/118)), Zalo MicroG VTM GLThread NPE ([#156](https://github.com/k4z3x0r/kazexor-patches/issues/156)), and clear ZdsTabBar in InboxFilter overlay ([#158](https://github.com/k4z3x0r/kazexor-patches/issues/158)) ([1d07a6b](https://github.com/k4z3x0r/kazexor-patches/commit/1d07a6bc0a9d352bcc7e577aa636dda5e00d7d1c))

## [1.135.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.2...v1.135.0-dev.3) (2026-12-13)

### ✨ New Features

* **ui:** overhaul Feedback & Diagnostic Log UX with live readiness, 1-tap enable, Downloads/KazeXorLogs export, and guided GitHub flow ([8dc30f0](https://github.com/k4z3x0r/kazexor-patches/commit/8dc30f0ff897c173a9c31d2ab5d053807ccc576b))

## [1.135.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.135.0-dev.1...v1.135.0-dev.2) (2026-12-13)

### 🐛 Bug Fixes

* **locket:** scope KeepDeletedLockets Room hooks to SQL branches in R8-merged lambdas and preserve crash logs ([#155](https://github.com/k4z3x0r/kazexor-patches/issues/155)) ([0999ee0](https://github.com/k4z3x0r/kazexor-patches/commit/0999ee0216d859ebab1f6d5384fffe5534b3cca6))

## [1.135.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.1...v1.135.0-dev.1) (2026-12-13)

### ✨ New Features

* **zalo:** add hardware ISP face-tracked V-Line slimming and TikTok Beauty v4 ([30fceed](https://github.com/k4z3x0r/kazexor-patches/commit/30fceedba72a2773b8ef2b0c1c0e955d4cc54044))

## [1.134.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0...v1.134.1) (2026-12-13)

### 🐛 Bug Fixes

* **photos:** unlock native Locked Folder (Mars) immediately for signed-in accounts ([7bf1b46](https://github.com/k4z3x0r/kazexor-patches/commit/7bf1b46ae08005a6bae1675ccf321b3e18c1119f))

## [1.134.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0...v1.134.1-dev.1) (2026-12-13)

### 🐛 Bug Fixes

* **photos:** unlock native Locked Folder (Mars) immediately for signed-in accounts ([7bf1b46](https://github.com/k4z3x0r/kazexor-patches/commit/7bf1b46ae08005a6bae1675ccf321b3e18c1119f))

## [1.134.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.0...v1.134.0) (2026-12-13)

### ✨ New Features

* **zalo:** add Mirror Outgoing Selfie toggle for video calls (orientation-aware GPU shader) ([1335f06](https://github.com/k4z3x0r/kazexor-patches/commit/1335f06448e3fbad3989475719f422ca29cec550))
* **zalo:** TikTok frequency-separation skin smoothing v3 & real-time GPU V-Line face slimming ([21614a9](https://github.com/k4z3x0r/kazexor-patches/commit/21614a908c527e2e5084feb5a0393da51d51c594))

### 🐛 Bug Fixes

* **locket:** default 2-finger Hub hold gesture OFF, cancel on pinch-to-zoom, and add live toggle ([#153](https://github.com/k4z3x0r/kazexor-patches/issues/153)) ([5696579](https://github.com/k4z3x0r/kazexor-patches/commit/5696579213cebfe180109eca019b06e38a9e85c4))
* **maps:** install cold-start AuroraCrashFlightRecorder to capture early startup crashes (Refs [#118](https://github.com/k4z3x0r/kazexor-patches/issues/118)) ([c44827b](https://github.com/k4z3x0r/kazexor-patches/commit/c44827bc2df814d831710ea86c46ddb33420335c))
* **zalo:** clear InboxFilter overlay below native ZdsTabBar ([#143](https://github.com/k4z3x0r/kazexor-patches/issues/143)), exclude call channels from CustomSounds ([#151](https://github.com/k4z3x0r/kazexor-patches/issues/151)), and dynamically clear Avatar FLAG_SECURE ([#150](https://github.com/k4z3x0r/kazexor-patches/issues/150)) ([705aa49](https://github.com/k4z3x0r/kazexor-patches/commit/705aa49f55aed1f1eb9418f1399047ac97fb94d7))
* **zalo:** clear opaque ZdsTabBar background and use full capsule radius for Timeline glass pill ([ea77a83](https://github.com/k4z3x0r/kazexor-patches/commit/ea77a83826991115f4faf5d74f26b95c4672f9d7))
* **zalo:** fix bidirectional inbox filter tab swipe on empty tabs, empty space & chat rows ([e6d5f49](https://github.com/k4z3x0r/kazexor-patches/commit/e6d5f49ad4e6e6f057de2e091c28202bf0e5cb66))
* **zalo:** hook MediaCodecVideoEncoder.encodeTexture & YuvConverter.convert for outgoing selfie mirror ([d32a0c0](https://github.com/k4z3x0r/kazexor-patches/commit/d32a0c0bf4d1d4ac3b2ba6c1e499cbfe760c5c49))
* **zalo:** preserve null JSONObject and fail-safe all RemoteConfig filters to prevent ChatView open crash (Refs [#137](https://github.com/k4z3x0r/kazexor-patches/issues/137), [#141](https://github.com/k4z3x0r/kazexor-patches/issues/141)) ([29a366f](https://github.com/k4z3x0r/kazexor-patches/commit/29a366f34451c8ef10831f7feb0626fcc92c9e38))
* **zalo:** recursively clear nested opaque backgrounds and clamp glass pill bounds on tab header ([#143](https://github.com/k4z3x0r/kazexor-patches/issues/143)) ([1836697](https://github.com/k4z3x0r/kazexor-patches/commit/183669716a6cb396bd3865f397f4c63069030063))
* **zalo:** remove broken tab-header glass capsule overlay ([#107](https://github.com/k4z3x0r/kazexor-patches/issues/107), [#143](https://github.com/k4z3x0r/kazexor-patches/issues/143)) and clarify native '+' zStyle gate ([#144](https://github.com/k4z3x0r/kazexor-patches/issues/144)) ([4b3d2c8](https://github.com/k4z3x0r/kazexor-patches/commit/4b3d2c89789cf61b6cfa1ca0e5a4e61befb8e0c0))
* **zalo:** remove unreliable static-UV V-Line warp from VideoCallBeautyFilter (keep TikTok v3 & Mirror Selfie) ([0dc47ca](https://github.com/k4z3x0r/kazexor-patches/commit/0dc47cade3bc72227ff6dccce7551488c4e43cad))
* **zalo:** use app-namespace tag key in VoiceModeAccessibility to stop ChatView crash ([#141](https://github.com/k4z3x0r/kazexor-patches/issues/141)) ([8e18cec](https://github.com/k4z3x0r/kazexor-patches/commit/8e18cec4f2d3a7372c8581cc22e7d396f469aa4b))

## [1.134.0-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0-dev.5...v1.134.0-dev.6) (2026-12-13)

### 🐛 Bug Fixes

* **maps:** install cold-start AuroraCrashFlightRecorder to capture early startup crashes (Refs [#118](https://github.com/k4z3x0r/kazexor-patches/issues/118)) ([c44827b](https://github.com/k4z3x0r/kazexor-patches/commit/c44827bc2df814d831710ea86c46ddb33420335c))

## [1.134.0-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0-dev.4...v1.134.0-dev.5) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** hook MediaCodecVideoEncoder.encodeTexture & YuvConverter.convert for outgoing selfie mirror ([d32a0c0](https://github.com/k4z3x0r/kazexor-patches/commit/d32a0c0bf4d1d4ac3b2ba6c1e499cbfe760c5c49))

## [1.134.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0-dev.3...v1.134.0-dev.4) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** remove unreliable static-UV V-Line warp from VideoCallBeautyFilter (keep TikTok v3 & Mirror Selfie) ([0dc47ca](https://github.com/k4z3x0r/kazexor-patches/commit/0dc47cade3bc72227ff6dccce7551488c4e43cad))

## [1.134.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0-dev.2...v1.134.0-dev.3) (2026-12-13)

### 🐛 Bug Fixes

* **locket:** default 2-finger Hub hold gesture OFF, cancel on pinch-to-zoom, and add live toggle ([#153](https://github.com/k4z3x0r/kazexor-patches/issues/153)) ([5696579](https://github.com/k4z3x0r/kazexor-patches/commit/5696579213cebfe180109eca019b06e38a9e85c4))

## [1.134.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.134.0-dev.1...v1.134.0-dev.2) (2026-12-13)

### ✨ New Features

* **zalo:** add Mirror Outgoing Selfie toggle for video calls (orientation-aware GPU shader) ([1335f06](https://github.com/k4z3x0r/kazexor-patches/commit/1335f06448e3fbad3989475719f422ca29cec550))

### 🐛 Bug Fixes

* **zalo:** clear InboxFilter overlay below native ZdsTabBar ([#143](https://github.com/k4z3x0r/kazexor-patches/issues/143)), exclude call channels from CustomSounds ([#151](https://github.com/k4z3x0r/kazexor-patches/issues/151)), and dynamically clear Avatar FLAG_SECURE ([#150](https://github.com/k4z3x0r/kazexor-patches/issues/150)) ([705aa49](https://github.com/k4z3x0r/kazexor-patches/commit/705aa49f55aed1f1eb9418f1399047ac97fb94d7))

## [1.134.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.1-dev.6...v1.134.0-dev.1) (2026-12-13)

### ✨ New Features

* **zalo:** TikTok frequency-separation skin smoothing v3 & real-time GPU V-Line face slimming ([21614a9](https://github.com/k4z3x0r/kazexor-patches/commit/21614a908c527e2e5084feb5a0393da51d51c594))

## [1.133.1-dev.6](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.1-dev.5...v1.133.1-dev.6) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** fix bidirectional inbox filter tab swipe on empty tabs, empty space & chat rows ([e6d5f49](https://github.com/k4z3x0r/kazexor-patches/commit/e6d5f49ad4e6e6f057de2e091c28202bf0e5cb66))

## [1.133.1-dev.5](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.1-dev.4...v1.133.1-dev.5) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** remove broken tab-header glass capsule overlay ([#107](https://github.com/k4z3x0r/kazexor-patches/issues/107), [#143](https://github.com/k4z3x0r/kazexor-patches/issues/143)) and clarify native '+' zStyle gate ([#144](https://github.com/k4z3x0r/kazexor-patches/issues/144)) ([4b3d2c8](https://github.com/k4z3x0r/kazexor-patches/commit/4b3d2c89789cf61b6cfa1ca0e5a4e61befb8e0c0))

## [1.133.1-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.1-dev.3...v1.133.1-dev.4) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** recursively clear nested opaque backgrounds and clamp glass pill bounds on tab header ([#143](https://github.com/k4z3x0r/kazexor-patches/issues/143)) ([1836697](https://github.com/k4z3x0r/kazexor-patches/commit/183669716a6cb396bd3865f397f4c63069030063))

## [1.133.1-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.1-dev.2...v1.133.1-dev.3) (2026-12-13)

### 🐛 Bug Fixes

* **zalo:** use app-namespace tag key in VoiceModeAccessibility to stop ChatView crash ([#141](https://github.com/k4z3x0r/kazexor-patches/issues/141)) ([8e18cec](https://github.com/k4z3x0r/kazexor-patches/commit/8e18cec4f2d3a7372c8581cc22e7d396f469aa4b))

## [1.133.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.1-dev.1...v1.133.1-dev.2) (2026-12-12)

### 🐛 Bug Fixes

* **zalo:** clear opaque ZdsTabBar background and use full capsule radius for Timeline glass pill ([ea77a83](https://github.com/k4z3x0r/kazexor-patches/commit/ea77a83826991115f4faf5d74f26b95c4672f9d7))

## [1.133.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.133.0...v1.133.1-dev.1) (2026-12-12)

### 🐛 Bug Fixes

* **zalo:** preserve null JSONObject and fail-safe all RemoteConfig filters to prevent ChatView open crash (Refs [#137](https://github.com/k4z3x0r/kazexor-patches/issues/137), [#141](https://github.com/k4z3x0r/kazexor-patches/issues/141)) ([29a366f](https://github.com/k4z3x0r/kazexor-patches/commit/29a366f34451c8ef10831f7feb0626fcc92c9e38))

## [1.133.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.132.0...v1.133.0) (2026-12-12)

### ✨ New Features

* **zalo:** extend Crystal Prism Glass v4 scroll specular sheen & dome polish to all Android (API 26-37) ([fc7de47](https://github.com/k4z3x0r/kazexor-patches/commit/fc7de47af873f6bf03cb2f03dc16049455f16020))

### 🐛 Bug Fixes

* **docs:** sync FEATURE_GAP_MATRIX patch names after removing X0R branding ([f18319f](https://github.com/k4z3x0r/kazexor-patches/commit/f18319f7190f34d26ca61ac7781361ee15653c6c))

## [1.133.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.132.0...v1.133.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** extend Crystal Prism Glass v4 scroll specular sheen & dome polish to all Android (API 26-37) ([fc7de47](https://github.com/k4z3x0r/kazexor-patches/commit/fc7de47af873f6bf03cb2f03dc16049455f16020))

### 🐛 Bug Fixes

* **docs:** sync FEATURE_GAP_MATRIX patch names after removing X0R branding ([f18319f](https://github.com/k4z3x0r/kazexor-patches/commit/f18319f7190f34d26ca61ac7781361ee15653c6c))

## [1.132.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.131.0...v1.132.0) (2026-12-12)

### ✨ New Features

* **multi-app:** bytecode-verified Hidden Features Labs across Spotify, Photos, Locket, Netflix & Messenger ([9604429](https://github.com/k4z3x0r/kazexor-patches/commit/96044292c6d6612b130a9cb9fad58116bb53bfe2))
* **zalo:** upgrade Crystal Prism Glass v4 (GPU adaptive luminance, scroll specular sheen, Timeline glass pill) ([be0a2ea](https://github.com/k4z3x0r/kazexor-patches/commit/be0a2ea242811578dd257f143cb7ac1ae6712117))

### 🐛 Bug Fixes

* **zalo:** clear Full-Bleed Search + Timeline tab header combo over wall feed (Refs [#107](https://github.com/k4z3x0r/kazexor-patches/issues/107)) ([8ed0a37](https://github.com/k4z3x0r/kazexor-patches/commit/8ed0a371444913ea897f4e234b894f5587a29208))

## [1.132.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.131.1-dev.1...v1.132.0-dev.1) (2026-12-12)

### ✨ New Features

* **multi-app:** bytecode-verified Hidden Features Labs across Spotify, Photos, Locket, Netflix & Messenger ([9604429](https://github.com/k4z3x0r/kazexor-patches/commit/96044292c6d6612b130a9cb9fad58116bb53bfe2))
* **zalo:** upgrade Crystal Prism Glass v4 (GPU adaptive luminance, scroll specular sheen, Timeline glass pill) ([be0a2ea](https://github.com/k4z3x0r/kazexor-patches/commit/be0a2ea242811578dd257f143cb7ac1ae6712117))

## [1.131.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.131.0...v1.131.1-dev.1) (2026-12-12)

### 🐛 Bug Fixes

* **zalo:** clear Full-Bleed Search + Timeline tab header combo over wall feed (Refs [#107](https://github.com/k4z3x0r/kazexor-patches/issues/107)) ([8ed0a37](https://github.com/k4z3x0r/kazexor-patches/commit/8ed0a371444913ea897f4e234b894f5587a29208))

## [1.131.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.130.0...v1.131.0) (2026-12-12)

### ✨ New Features

* **photos:** add 9 independent KazeXor X0R/Aurora Photos features with unit tests ([50a8b12](https://github.com/k4z3x0r/kazexor-patches/commit/50a8b12b2e19b403fc046757800a469990cedb9f))

## [1.131.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.130.0...v1.131.0-dev.1) (2026-12-12)

### ✨ New Features

* **photos:** add 9 independent KazeXor X0R/Aurora Photos features with unit tests ([50a8b12](https://github.com/k4z3x0r/kazexor-patches/commit/50a8b12b2e19b403fc046757800a469990cedb9f))

## [1.130.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.129.0...v1.130.0) (2026-12-12)

### ✨ New Features

* **zalo:** add 1080p60, 2K60, 4K60 & Auto Max (hardware-adaptive) video call recording with graceful fallback ([4326cef](https://github.com/k4z3x0r/kazexor-patches/commit/4326cef1a2a9fdc8bd81fb8b6e8509f72a96e893))

## [1.130.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.129.0...v1.130.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** add 1080p60, 2K60, 4K60 & Auto Max (hardware-adaptive) video call recording with graceful fallback ([4326cef](https://github.com/k4z3x0r/kazexor-patches/commit/4326cef1a2a9fdc8bd81fb8b6e8509f72a96e893))

## [1.129.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.128.0...v1.129.0) (2026-12-12)

### ✨ New Features

* **zalo:** add 1080p Full HD (30 fps) quality option for 1:1 and group video call recording ([1fb552c](https://github.com/k4z3x0r/kazexor-patches/commit/1fb552ccf0ee48b5f1ea855e6643f52d7c4eeabb))

## [1.129.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.128.0...v1.129.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** add 1080p Full HD (30 fps) quality option for 1:1 and group video call recording ([1fb552c](https://github.com/k4z3x0r/kazexor-patches/commit/1fb552ccf0ee48b5f1ea855e6643f52d7c4eeabb))

## [1.128.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.127.0...v1.128.0) (2026-12-12)

### ✨ New Features

* **zalo:** add Stealth Unread Digest (0 Seen), Anti-Scam CCCD Watermark presets/colors & 2 verified client limit unlocks (96 flags total) ([25eb081](https://github.com/k4z3x0r/kazexor-patches/commit/25eb081f89c158e95f4f15212c424af6cfaac9bb))

## [1.127.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.126.1...v1.127.0) (2026-12-12)

### ✨ New Features

* 7-app 403-patch 100% clean-room suite (Spotify X0R 40, Messenger X0R 83, Zalo/Maps feedback fixes, 0 name collisions, modified_by=0) ([bfebfe7](https://github.com/k4z3x0r/kazexor-patches/commit/bfebfe70d803a1362f9f314827c75c9645fabf8d))
* **zalo:** TikTok Studio video call beauty v2, fix bidirectional inbox tab swipe vs dock, +21 verified hidden flags (94 total) ([3e47f6e](https://github.com/k4z3x0r/kazexor-patches/commit/3e47f6e7e761889d8499bbe7a72b23b381ce244c))

## [1.127.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.126.1...v1.127.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** TikTok Studio video call beauty v2, fix bidirectional inbox tab swipe vs dock, +21 verified hidden flags (94 total) ([3e47f6e](https://github.com/k4z3x0r/kazexor-patches/commit/3e47f6e7e761889d8499bbe7a72b23b381ce244c))

## [1.126.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.126.0...v1.126.1) (2026-12-12)

### 🐛 Bug Fixes

* **photos:** always show X0R pill in stock Photos Settings & add total cloud backed-up photo counter ([ddfabee](https://github.com/k4z3x0r/kazexor-patches/commit/ddfabeea05428b688af2ef429a02597d5feab56a))

## [1.126.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.126.0...v1.126.1-dev.1) (2026-12-12)

### 🐛 Bug Fixes

* **photos:** always show X0R pill in stock Photos Settings & add total cloud backed-up photo counter ([ddfabee](https://github.com/k4z3x0r/kazexor-patches/commit/ddfabeea05428b688af2ef429a02597d5feab56a))

## [1.126.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.125.0...v1.126.0) (2026-12-12)

### ✨ New Features

* **photos:** add 30 evergreen offline features across 5 Wave engines with unit tests ([c6f8ba0](https://github.com/k4z3x0r/kazexor-patches/commit/c6f8ba0831c14fe5b03e686c16fd6d99ea9f5851))

## [1.126.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.125.0...v1.126.0-dev.1) (2026-12-12)

### ✨ New Features

* **photos:** add 30 evergreen offline features across 5 Wave engines with unit tests ([c6f8ba0](https://github.com/k4z3x0r/kazexor-patches/commit/c6f8ba0831c14fe5b03e686c16fd6d99ea9f5851))

## [1.125.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.124.0...v1.125.0) (2026-12-12)

### ✨ New Features

* **zalo:** add 10 verified hidden/ad flags + bulk media saver, keyword radar, slash snippets & call notes CSV export ([0c4275b](https://github.com/k4z3x0r/kazexor-patches/commit/0c4275b7dd89a083d2d32a74f91c858068b0133c))

## [1.125.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.124.0...v1.125.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** add 10 verified hidden/ad flags + bulk media saver, keyword radar, slash snippets & call notes CSV export ([0c4275b](https://github.com/k4z3x0r/kazexor-patches/commit/0c4275b7dd89a083d2d32a74f91c858068b0133c))

## [1.124.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.123.0...v1.124.0) (2026-12-12)

### ✨ New Features

* **photos:** add 8.4.0 Hidden Labs studio with 5 granular lab switches and live hit counters ([97476f5](https://github.com/k4z3x0r/kazexor-patches/commit/97476f530879c1424117777fc10e9463b3cf0bca))

## [1.124.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.123.0...v1.124.0-dev.1) (2026-12-12)

### ✨ New Features

* **photos:** add 8.4.0 Hidden Labs studio with 5 granular lab switches and live hit counters ([97476f5](https://github.com/k4z3x0r/kazexor-patches/commit/97476f530879c1424117777fc10e9463b3cf0bca))

## [1.123.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.122.0...v1.123.0) (2026-12-12)

### ✨ New Features

* **photos:** unlock final 12 Ask Photos, blur, magic enhance lite, and hdrify flags ([7b7e3bb](https://github.com/k4z3x0r/kazexor-patches/commit/7b7e3bb8daa6c0b9f744da54f3eaf1b5fd550b83))
* **zalo:** add Hidden Zalo Client Features Lab (40 flags) and silence 23 remaining ad/upsell/telemetry flags ([40e1c58](https://github.com/k4z3x0r/kazexor-patches/commit/40e1c581c4891d0503e2af82f35ae6ff3f12493b))

## [1.123.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.122.0...v1.123.0-dev.1) (2026-12-12)

### ✨ New Features

* **photos:** unlock final 12 Ask Photos, blur, magic enhance lite, and hdrify flags ([7b7e3bb](https://github.com/k4z3x0r/kazexor-patches/commit/7b7e3bb8daa6c0b9f744da54f3eaf1b5fd550b83))
* **zalo:** add Hidden Zalo Client Features Lab (40 flags) and silence 23 remaining ad/upsell/telemetry flags ([40e1c58](https://github.com/k4z3x0r/kazexor-patches/commit/40e1c581c4891d0503e2af82f35ae6ff3f12493b))

## [1.122.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.121.0...v1.122.0) (2026-12-12)

### ✨ New Features

* **photos:** unlock 24 hidden 8.4.0 BooleanSupplier flags (fondue, kepler, spotlight, unblur, hdrify, promo blocks) ([555a4e1](https://github.com/k4z3x0r/kazexor-patches/commit/555a4e1bf827f916d902002115e17b7d5c42e98f))

## [1.122.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.121.0...v1.122.0-dev.1) (2026-12-12)

### ✨ New Features

* **photos:** unlock 24 hidden 8.4.0 BooleanSupplier flags (fondue, kepler, spotlight, unblur, hdrify, promo blocks) ([555a4e1](https://github.com/k4z3x0r/kazexor-patches/commit/555a4e1bf827f916d902002115e17b7d5c42e98f))

## [1.121.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.120.0...v1.121.0) (2026-12-12)

### ✨ New Features

* **photos,zalo:** wire 12 Photos BooleanSupplier flags and 4 Zalo VoIP/promo/bubble switches ([9286cd8](https://github.com/k4z3x0r/kazexor-patches/commit/9286cd86163dddb77e39e50f776f4865a640794c))

## [1.121.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.120.0...v1.121.0-dev.1) (2026-12-12)

### ✨ New Features

* **photos,zalo:** wire 12 Photos BooleanSupplier flags and 4 Zalo VoIP/promo/bubble switches ([9286cd8](https://github.com/k4z3x0r/kazexor-patches/commit/9286cd86163dddb77e39e50f776f4865a640794c))

## [1.120.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.119.0...v1.120.0) (2026-12-12)

### ✨ New Features

* **all-apps:** unlock verified hidden client flags across Locket, Photos, and Zalo ([9532108](https://github.com/k4z3x0r/kazexor-patches/commit/953210815192277c29c430573491321dce3ae2e7))

### 🐛 Bug Fixes

* **photos,maps:** default Photos GmsCore/MicroG-RE ON with variant routing & Dynamite guard ([#120](https://github.com/k4z3x0r/kazexor-patches/issues/120)), restore Maps Android 10-11 minSdk=29 & base Dynamite/API-30 safety ([#118](https://github.com/k4z3x0r/kazexor-patches/issues/118)) ([030e65a](https://github.com/k4z3x0r/kazexor-patches/commit/030e65aee95b6fd92640345af059e6273da367f8))

## [1.120.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.119.0...v1.120.0-dev.1) (2026-12-12)

### ✨ New Features

* **all-apps:** unlock verified hidden client flags across Locket, Photos, and Zalo ([9532108](https://github.com/k4z3x0r/kazexor-patches/commit/953210815192277c29c430573491321dce3ae2e7))

### 🐛 Bug Fixes

* **photos,maps:** default Photos GmsCore/MicroG-RE ON with variant routing & Dynamite guard ([#120](https://github.com/k4z3x0r/kazexor-patches/issues/120)), restore Maps Android 10-11 minSdk=29 & base Dynamite/API-30 safety ([#118](https://github.com/k4z3x0r/kazexor-patches/issues/118)) ([030e65a](https://github.com/k4z3x0r/kazexor-patches/commit/030e65aee95b6fd92640345af059e6273da367f8))

## [1.119.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.118.1...v1.119.0) (2026-12-12)

### ✨ New Features

* **locket:** exploit android_v2_camera_config (FHD_16_9 photo, QUALITY mode, HD video 6Mbps, native shutter_sound OFF) ([ca327a1](https://github.com/k4z3x0r/kazexor-patches/commit/ca327a130f92735fe99a9f29984901e4d5509b25))

### 🐛 Bug Fixes

* **zalo,locket:** fix ChatTags phantom popup, MessageShield header & Full-Bleed Khac overlap, Locket 2.2.3 Gold badge & native Settings entry ([#115](https://github.com/k4z3x0r/kazexor-patches/issues/115), [#116](https://github.com/k4z3x0r/kazexor-patches/issues/116), [#117](https://github.com/k4z3x0r/kazexor-patches/issues/117)) ([aef7d0a](https://github.com/k4z3x0r/kazexor-patches/commit/aef7d0a05ba4fbd6f8df221cb577ab4deedc7a1f))

## [1.119.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.118.1...v1.119.0-dev.1) (2026-12-12)

### ✨ New Features

* **locket:** exploit android_v2_camera_config (FHD_16_9 photo, QUALITY mode, HD video 6Mbps, native shutter_sound OFF) ([ca327a1](https://github.com/k4z3x0r/kazexor-patches/commit/ca327a130f92735fe99a9f29984901e4d5509b25))

## [1.118.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.118.0...v1.118.1) (2026-12-12)

### 🐛 Bug Fixes

* **locket:** scope 2.2.3 X0R hub pill to Settings dialog and add floating toggle (refs [#116](https://github.com/k4z3x0r/kazexor-patches/issues/116)) ([04b4993](https://github.com/k4z3x0r/kazexor-patches/commit/04b4993a713a2d4edda77273ec2085b227761191))

## [1.118.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.118.0...v1.118.1-dev.1) (2026-12-12)

### 🐛 Bug Fixes

* **locket:** scope 2.2.3 X0R hub pill to Settings dialog and add floating toggle (refs [#116](https://github.com/k4z3x0r/kazexor-patches/issues/116)) ([04b4993](https://github.com/k4z3x0r/kazexor-patches/commit/04b4993a713a2d4edda77273ec2085b227761191))

## [1.118.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.117.0...v1.118.0) (2026-12-12)

### ✨ New Features

* **zalo:** fix AMOLED top bar & Full-Bleed tab overlap, add 2 Black icons & chat header blur eye (Refs [#107](https://github.com/k4z3x0r/kazexor-patches/issues/107), [#109](https://github.com/k4z3x0r/kazexor-patches/issues/109), [#110](https://github.com/k4z3x0r/kazexor-patches/issues/110)) ([01e6d6b](https://github.com/k4z3x0r/kazexor-patches/commit/01e6d6bfe8ec43f85e76fc818bf10cc34b5f32f0))

### 🐛 Bug Fixes

* **locket:** fix 2.2.3 Coil3 disk cache, fetch_users batch cap, OkHttp concurrency & inlined AppCheck stall ([2da722f](https://github.com/k4z3x0r/kazexor-patches/commit/2da722f96d33c1b64cfc80a6235e84323b14acca))
* **zalo,maps:** resolve Maps Dynamite crash, Zalo dark dialog contrast, monogram UID bug, flicker, and glass/AMOLED polish (Refs [#107](https://github.com/k4z3x0r/kazexor-patches/issues/107), [#112](https://github.com/k4z3x0r/kazexor-patches/issues/112), [#113](https://github.com/k4z3x0r/kazexor-patches/issues/113), [#114](https://github.com/k4z3x0r/kazexor-patches/issues/114), [#115](https://github.com/k4z3x0r/kazexor-patches/issues/115)) ([a230291](https://github.com/k4z3x0r/kazexor-patches/commit/a230291035a20a25af39eba701d4a370a00ead44))

## [1.118.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.118.0-dev.2...v1.118.0-dev.3) (2026-12-12)

### 🐛 Bug Fixes

* **locket:** fix 2.2.3 Coil3 disk cache, fetch_users batch cap, OkHttp concurrency & inlined AppCheck stall ([2da722f](https://github.com/k4z3x0r/kazexor-patches/commit/2da722f96d33c1b64cfc80a6235e84323b14acca))

## [1.118.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.118.0-dev.1...v1.118.0-dev.2) (2026-12-12)

### 🐛 Bug Fixes

* **zalo,maps:** resolve Maps Dynamite crash, Zalo dark dialog contrast, monogram UID bug, flicker, and glass/AMOLED polish (Refs [#107](https://github.com/k4z3x0r/kazexor-patches/issues/107), [#112](https://github.com/k4z3x0r/kazexor-patches/issues/112), [#113](https://github.com/k4z3x0r/kazexor-patches/issues/113), [#114](https://github.com/k4z3x0r/kazexor-patches/issues/114), [#115](https://github.com/k4z3x0r/kazexor-patches/issues/115)) ([a230291](https://github.com/k4z3x0r/kazexor-patches/commit/a230291035a20a25af39eba701d4a370a00ead44))

## [1.118.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.117.0...v1.118.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** fix AMOLED top bar & Full-Bleed tab overlap, add 2 Black icons & chat header blur eye (Refs [#107](https://github.com/k4z3x0r/kazexor-patches/issues/107), [#109](https://github.com/k4z3x0r/kazexor-patches/issues/109), [#110](https://github.com/k4z3x0r/kazexor-patches/issues/110)) ([01e6d6b](https://github.com/k4z3x0r/kazexor-patches/commit/01e6d6bfe8ec43f85e76fc818bf10cc34b5f32f0))

## [1.117.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.116.0...v1.117.0) (2026-12-12)

### ✨ New Features

* **zalo:** refine crystal-clear glass dock, sapphire lenses, and clean native inbox default ([9753e00](https://github.com/k4z3x0r/kazexor-patches/commit/9753e0027a15b503b9a07013b40b8f400c80d3ac))
* **zalo:** restore default crystal glass filter dock and enforce hiding native priority/other bar ([bfa43c6](https://github.com/k4z3x0r/kazexor-patches/commit/bfa43c625757aa3d203237574e87814772678421))
* **zalo:** unify Crystal Prism Glass across all bars, fix search elevation occlusion & polish auto-fit filter dock ([80c5796](https://github.com/k4z3x0r/kazexor-patches/commit/80c5796ac0de7cf792dc2d34f84d21a79230c166))

## [1.117.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.117.0-dev.2...v1.117.0-dev.3) (2026-12-12)

### ✨ New Features

* **zalo:** restore default crystal glass filter dock and enforce hiding native priority/other bar ([bfa43c6](https://github.com/k4z3x0r/kazexor-patches/commit/bfa43c625757aa3d203237574e87814772678421))

## [1.117.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.117.0-dev.1...v1.117.0-dev.2) (2026-12-12)

### ✨ New Features

* **zalo:** refine crystal-clear glass dock, sapphire lenses, and clean native inbox default ([9753e00](https://github.com/k4z3x0r/kazexor-patches/commit/9753e0027a15b503b9a07013b40b8f400c80d3ac))

## [1.117.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.116.0...v1.117.0-dev.1) (2026-12-12)

### ✨ New Features

* **zalo:** unify Crystal Prism Glass across all bars, fix search elevation occlusion & polish auto-fit filter dock ([80c5796](https://github.com/k4z3x0r/kazexor-patches/commit/80c5796ac0de7cf792dc2d34f84d21a79230c166))

## [1.116.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.1...v1.116.0) (2026-12-12)

### ✨ New Features

* **locket:** add Native 2.2.3 Compose Theme/Accent/Font/Scale engines, rescue 5 RN-only features, and expose 26 Morphe options ([d186ce6](https://github.com/k4z3x0r/kazexor-patches/commit/d186ce67507c4ef6cc7cd44f028413bab4a8871f))

### 🐛 Bug Fixes

* **locket:** complete dual-arch Unlock Locket Gold for React Native 1.247.3 & Native 2.2.3 ([#83](https://github.com/k4z3x0r/kazexor-patches/issues/83)) ([aa050a7](https://github.com/k4z3x0r/kazexor-patches/commit/aa050a7d1785f9077c61d9682aff8ef8b766ce43))
* **maps:** complete Compose M3/GM3 AMOLED Black, 4-corner offline picker, MicroG-RE OAuth auto-heal & live UX fixes ([#85](https://github.com/k4z3x0r/kazexor-patches/issues/85), [#84](https://github.com/k4z3x0r/kazexor-patches/issues/84)) ([2a6a754](https://github.com/k4z3x0r/kazexor-patches/commit/2a6a754c0639983de8ecc87ddc082da6e8c02aff))
* **zalo:** isolate GlShader beauty filter with ES 1.00 fallback, fix Bubble Glass attach/blur & upgrade Recording Library ([#104](https://github.com/k4z3x0r/kazexor-patches/issues/104), [#105](https://github.com/k4z3x0r/kazexor-patches/issues/105), [#78](https://github.com/k4z3x0r/kazexor-patches/issues/78)) ([4b47cef](https://github.com/k4z3x0r/kazexor-patches/commit/4b47cefc5149412cbda4dbf004e23aaea3510f3f))

## [1.116.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.2-dev.1...v1.116.0-dev.1) (2026-12-12)

### ✨ New Features

* **locket:** add Native 2.2.3 Compose Theme/Accent/Font/Scale engines, rescue 5 RN-only features, and expose 26 Morphe options ([d186ce6](https://github.com/k4z3x0r/kazexor-patches/commit/d186ce67507c4ef6cc7cd44f028413bab4a8871f))

## [1.115.2-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.1...v1.115.2-dev.1) (2026-12-12)

### 🐛 Bug Fixes

* **locket:** complete dual-arch Unlock Locket Gold for React Native 1.247.3 & Native 2.2.3 ([#83](https://github.com/k4z3x0r/kazexor-patches/issues/83)) ([aa050a7](https://github.com/k4z3x0r/kazexor-patches/commit/aa050a7d1785f9077c61d9682aff8ef8b766ce43))
* **maps:** complete Compose M3/GM3 AMOLED Black, 4-corner offline picker, MicroG-RE OAuth auto-heal & live UX fixes ([#85](https://github.com/k4z3x0r/kazexor-patches/issues/85), [#84](https://github.com/k4z3x0r/kazexor-patches/issues/84)) ([2a6a754](https://github.com/k4z3x0r/kazexor-patches/commit/2a6a754c0639983de8ecc87ddc082da6e8c02aff))
* **zalo:** isolate GlShader beauty filter with ES 1.00 fallback, fix Bubble Glass attach/blur & upgrade Recording Library ([#104](https://github.com/k4z3x0r/kazexor-patches/issues/104), [#105](https://github.com/k4z3x0r/kazexor-patches/issues/105), [#78](https://github.com/k4z3x0r/kazexor-patches/issues/78)) ([4b47cef](https://github.com/k4z3x0r/kazexor-patches/commit/4b47cefc5149412cbda4dbf004e23aaea3510f3f))

## [1.115.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.0...v1.115.1) (2026-12-12)

### 🔧 Improvements

* **netflix:** avoid rebuilding Aurora Hero dashboard on search keystrokes and filter taps ([d2b7841](https://github.com/k4z3x0r/kazexor-patches/commit/d2b78413cb133cb68e68b7c4d819171782c7858c))

### 🐛 Bug Fixes

* **locket:** align isOptionModified with Native 2.2.3+ 10s cap and outline API 30 display lookup ([114a0db](https://github.com/k4z3x0r/kazexor-patches/commit/114a0db7beb45ace058cff942033857793224555))
* **locket:** live-gate 2.2.3 GoldAccess.d, hook leaf RemoteViews pre-wrap, clamp video & feature_gates ([b7dee2f](https://github.com/k4z3x0r/kazexor-patches/commit/b7dee2fca3238c5c80fc91d7cdf36bd3ccd8cd64))
* **locket:** restore dual-arch 1.247.3/2.2.3 entrypoints and align 10s video duration UI clamp ([86dba65](https://github.com/k4z3x0r/kazexor-patches/commit/86dba65054d6f33fcd1468f295aa57140d3fdfcc))
* **locket:** stop GoldAccess.equals StateFlow corruption, fix 2.2.3 widget hook/IDs & nested video RC schema ([#83](https://github.com/k4z3x0r/kazexor-patches/issues/83)) ([68bdbe5](https://github.com/k4z3x0r/kazexor-patches/commit/68bdbe56deaaeb687f4defe2f3cfee3b569acfea))
* **maps:** enforce 120Hz lock/clear, fix zaxor-maps://settings target & fallback SOS location ([ce66ebb](https://github.com/k4z3x0r/kazexor-patches/commit/ce66ebb33d44cbceb46b1c1c43dac5fab7da415e))
* **maps:** hook secondary gRPC header keys, restore AD_ID strip, fix DPI baseline & Hub gating ([37cd561](https://github.com/k4z3x0r/kazexor-patches/commit/37cd5618e9e76eaf16425658ef42957fba01327f))
* **maps:** resolve live GPS in SOS/Compass, unify 4-mode M3 theme, wire runtime engines & stop idle GPS polling ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84), [#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)) ([8465736](https://github.com/k4z3x0r/kazexor-patches/commit/8465736e6e0c744d8fee31a76a2e6ab8ba59634d))
* **maps:** sync MapsI18n with AuroraConfig 248-locale picker and refresh live state on Quick Sheet Master Pause ([36820b0](https://github.com/k4z3x0r/kazexor-patches/commit/36820b0d2f1d587cac8662087b79f516906f6bef))
* **netflix:** live-refresh Hero counter on pause/toggle, fix non-VI Aurora locale leak & RTL Quick Action margins ([0b45786](https://github.com/k4z3x0r/kazexor-patches/commit/0b45786e192be1c557d7402d15b89fc78774fef4))
* **netflix:** track FLAG_KEEP_SCREEN_ON ownership to preserve stock playback awake state and sync preferredRefreshRate ([f7b714e](https://github.com/k4z3x0r/kazexor-patches/commit/f7b714ed8349069e5ae9f37e964502e0db3f5c5e))
* **photos:** clear owned 120Hz display mode on live toggle OFF/Master Pause and outline API 30 display lookup ([807cde2](https://github.com/k4z3x0r/kazexor-patches/commit/807cde216963d5dee16753c04c97706cd0b5f91a))
* **photos:** gate Viewer Quick Studio for Swipe Gestures and expose Ultra HDR SDR toggle ([caa7907](https://github.com/k4z3x0r/kazexor-patches/commit/caa79079785bb3fe09a2bafcd0a9b484beb32ad3))
* **zalo:** disable PopoverView slide-to-select when expanded chat menu scrolls ([#102](https://github.com/k4z3x0r/kazexor-patches/issues/102)) ([f173883](https://github.com/k4z3x0r/kazexor-patches/commit/f1738830d2aac94310d32c9d68b518ef2739ee94))
* **zalo:** guard API 28+ Typeface weight=0 crash, fix hidden switch Hero count & live filter chip race ([6cc788a](https://github.com/k4z3x0r/kazexor-patches/commit/6cc788ac1b7147ed9f116ed0d5755818a3dc386b))
* **zalo:** preserve stock false in PopoverConfig slide-to-select hook ([#102](https://github.com/k4z3x0r/kazexor-patches/issues/102)) ([4a0502e](https://github.com/k4z3x0r/kazexor-patches/commit/4a0502e379bed9f12260fb7294fddc830cdecfc1))
* **zalo:** sync Hero counter live with SettingsSearch without collapsing during search filter ([4f93162](https://github.com/k4z3x0r/kazexor-patches/commit/4f93162be58e307019f19b1415348f36e9fedac5))

## [1.115.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.1-dev.1...v1.115.1-dev.2) (2026-12-12)

### 🐛 Bug Fixes

* **locket:** align isOptionModified with Native 2.2.3+ 10s cap and outline API 30 display lookup ([114a0db](https://github.com/k4z3x0r/kazexor-patches/commit/114a0db7beb45ace058cff942033857793224555))
* **maps:** sync MapsI18n with AuroraConfig 248-locale picker and refresh live state on Quick Sheet Master Pause ([36820b0](https://github.com/k4z3x0r/kazexor-patches/commit/36820b0d2f1d587cac8662087b79f516906f6bef))
* **netflix:** track FLAG_KEEP_SCREEN_ON ownership to preserve stock playback awake state and sync preferredRefreshRate ([f7b714e](https://github.com/k4z3x0r/kazexor-patches/commit/f7b714ed8349069e5ae9f37e964502e0db3f5c5e))
* **photos:** clear owned 120Hz display mode on live toggle OFF/Master Pause and outline API 30 display lookup ([807cde2](https://github.com/k4z3x0r/kazexor-patches/commit/807cde216963d5dee16753c04c97706cd0b5f91a))
* **zalo:** preserve stock false in PopoverConfig slide-to-select hook ([#102](https://github.com/k4z3x0r/kazexor-patches/issues/102)) ([4a0502e](https://github.com/k4z3x0r/kazexor-patches/commit/4a0502e379bed9f12260fb7294fddc830cdecfc1))

## [1.115.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.0...v1.115.1-dev.1) (2026-12-12)

### 🔧 Improvements

* **netflix:** avoid rebuilding Aurora Hero dashboard on search keystrokes and filter taps ([d2b7841](https://github.com/k4z3x0r/kazexor-patches/commit/d2b78413cb133cb68e68b7c4d819171782c7858c))

### 🐛 Bug Fixes

* **locket:** live-gate 2.2.3 GoldAccess.d, hook leaf RemoteViews pre-wrap, clamp video & feature_gates ([b7dee2f](https://github.com/k4z3x0r/kazexor-patches/commit/b7dee2fca3238c5c80fc91d7cdf36bd3ccd8cd64))
* **locket:** restore dual-arch 1.247.3/2.2.3 entrypoints and align 10s video duration UI clamp ([86dba65](https://github.com/k4z3x0r/kazexor-patches/commit/86dba65054d6f33fcd1468f295aa57140d3fdfcc))
* **locket:** stop GoldAccess.equals StateFlow corruption, fix 2.2.3 widget hook/IDs & nested video RC schema ([#83](https://github.com/k4z3x0r/kazexor-patches/issues/83)) ([68bdbe5](https://github.com/k4z3x0r/kazexor-patches/commit/68bdbe56deaaeb687f4defe2f3cfee3b569acfea))
* **maps:** enforce 120Hz lock/clear, fix zaxor-maps://settings target & fallback SOS location ([ce66ebb](https://github.com/k4z3x0r/kazexor-patches/commit/ce66ebb33d44cbceb46b1c1c43dac5fab7da415e))
* **maps:** hook secondary gRPC header keys, restore AD_ID strip, fix DPI baseline & Hub gating ([37cd561](https://github.com/k4z3x0r/kazexor-patches/commit/37cd5618e9e76eaf16425658ef42957fba01327f))
* **maps:** resolve live GPS in SOS/Compass, unify 4-mode M3 theme, wire runtime engines & stop idle GPS polling ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84), [#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)) ([8465736](https://github.com/k4z3x0r/kazexor-patches/commit/8465736e6e0c744d8fee31a76a2e6ab8ba59634d))
* **netflix:** live-refresh Hero counter on pause/toggle, fix non-VI Aurora locale leak & RTL Quick Action margins ([0b45786](https://github.com/k4z3x0r/kazexor-patches/commit/0b45786e192be1c557d7402d15b89fc78774fef4))
* **photos:** gate Viewer Quick Studio for Swipe Gestures and expose Ultra HDR SDR toggle ([caa7907](https://github.com/k4z3x0r/kazexor-patches/commit/caa79079785bb3fe09a2bafcd0a9b484beb32ad3))
* **zalo:** disable PopoverView slide-to-select when expanded chat menu scrolls ([#102](https://github.com/k4z3x0r/kazexor-patches/issues/102)) ([f173883](https://github.com/k4z3x0r/kazexor-patches/commit/f1738830d2aac94310d32c9d68b518ef2739ee94))
* **zalo:** guard API 28+ Typeface weight=0 crash, fix hidden switch Hero count & live filter chip race ([6cc788a](https://github.com/k4z3x0r/kazexor-patches/commit/6cc788ac1b7147ed9f116ed0d5755818a3dc386b))
* **zalo:** sync Hero counter live with SettingsSearch without collapsing during search filter ([4f93162](https://github.com/k4z3x0r/kazexor-patches/commit/4f93162be58e307019f19b1415348f36e9fedac5))

## [1.115.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.114.0...v1.115.0) (2026-12-12)

### ✨ New Features

* **maps:** add Smart GMS Location Router ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84)), Material 3 AMOLED & Offline Guard ([#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)), and fix Locket CI ([6360bd3](https://github.com/k4z3x0r/kazexor-patches/commit/6360bd3ef86eb28c6225ac503024cf99e5001fd5)), closes [#48896988915](https://github.com/k4z3x0r/kazexor-patches/issues/48896988915) [#48896953160](https://github.com/k4z3x0r/kazexor-patches/issues/48896953160)

### 🐛 Bug Fixes

* **maps,shared-ui:** eliminate gRPC VerifyError, BOOT_COMPLETED ANR, overridePins & harden Aurora ([86198cc](https://github.com/k4z3x0r/kazexor-patches/commit/86198ccde644fd8ea21eb077c40796e475885543)), closes [#84](https://github.com/k4z3x0r/kazexor-patches/issues/84) [#84](https://github.com/k4z3x0r/kazexor-patches/issues/84) [#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)

## [1.115.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.115.0-dev.1...v1.115.0-dev.2) (2026-12-12)

### 🐛 Bug Fixes

* **maps,shared-ui:** eliminate gRPC VerifyError, BOOT_COMPLETED ANR, overridePins & harden Aurora ([86198cc](https://github.com/k4z3x0r/kazexor-patches/commit/86198ccde644fd8ea21eb077c40796e475885543)), closes [#84](https://github.com/k4z3x0r/kazexor-patches/issues/84) [#84](https://github.com/k4z3x0r/kazexor-patches/issues/84) [#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)

## [1.115.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.114.0...v1.115.0-dev.1) (2026-12-12)

### ✨ New Features

* **maps:** add Smart GMS Location Router ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84)), Material 3 AMOLED & Offline Guard ([#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)), and fix Locket CI ([6360bd3](https://github.com/k4z3x0r/kazexor-patches/commit/6360bd3ef86eb28c6225ac503024cf99e5001fd5)), closes [#48896988915](https://github.com/k4z3x0r/kazexor-patches/issues/48896988915) [#48896953160](https://github.com/k4z3x0r/kazexor-patches/issues/48896953160)

## [1.114.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.113.0...v1.114.0) (2026-12-11)

### ✨ New Features

* **locket:** hook Native 2.2.3 DailyReminderWorker.doWork in StreakNudgeSilencerPatch ([087672e](https://github.com/k4z3x0r/kazexor-patches/commit/087672e89f6ed992aa496dbdee222b510f98f48f))

## [1.113.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.112.0...v1.113.0) (2026-12-11)

### ✨ New Features

* **locket:** add 2.2.3 Room anti-delete, GroupDatabase exporter, push auto-save & SquareCrop quality hooks ([77c54a9](https://github.com/k4z3x0r/kazexor-patches/commit/77c54a9be7b838b3ba87d0513e800af5b6d4ac8f))

## [1.112.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.111.1-dev.1...v1.112.0-dev.1) (2026-12-11)

### ✨ New Features

* **locket:** wire android_unsend_message_enabled into Native 2.2.3 RC bridge ([d4044b6](https://github.com/k4z3x0r/kazexor-patches/commit/d4044b695922063802a896bf5fb359257efc20fc))

### 🐛 Bug Fixes

* **locket:** gate 15 dead RN-only Hub switches on 2.2.3 and wire JPEG/History RC flags ([4673423](https://github.com/k4z3x0r/kazexor-patches/commit/4673423f0aeb9d6ccf9dbe0d39494eee47c9ab46))

## [1.111.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.111.0...v1.111.1-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **locket,maps:** restore Vietnamese i18n CI green and R8-safe Maps gRPC identity ([00d1f68](https://github.com/k4z3x0r/kazexor-patches/commit/00d1f680cbf348e2729dbe016d8cd0298dfafc68))

## [1.111.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.110.0...v1.111.0) (2026-12-11)

### ✨ New Features

* **locket:** upgrade to 2.2.3 Pure Native, add O(1) RC bridge, Maps AuroraReflectCache & sync 280-patch matrix ([912a569](https://github.com/k4z3x0r/kazexor-patches/commit/912a56952ef1fbf12de33d45f8ab91163c3e642b))
* **zalo:** add pro call player/notes/groupId, recalled media vault, smart call shield & full encrypted backup ([5f12c70](https://github.com/k4z3x0r/kazexor-patches/commit/5f12c70d9d4b52de0f71733034ef107feec104c8))

### 🐛 Bug Fixes

* **photos:** eliminate all 8.4.0 soft-hook drifts across Media3, BackupQueue, AuraTab & BottomNav ([774da76](https://github.com/k4z3x0r/kazexor-patches/commit/774da762ee8062eb6acbd130ea19ed42c06ddfa7))

## [1.110.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.109.0...v1.110.0-dev.1) (2026-12-11)

### ✨ New Features

* **netflix:** expose all 71 Netflix patches individually for Morphe catalog ([438efc8](https://github.com/k4z3x0r/kazexor-patches/commit/438efc89c4bdef1a601eaed31424cacaf45e021f))

## [1.109.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.108.0...v1.109.0) (2026-12-11)

### ✨ New Features

* **photos:** add verified support for Google Photos 8.4.0.1038368332 stable ([a019ec4](https://github.com/k4z3x0r/kazexor-patches/commit/a019ec4184ba0e82f305f00bd00592edb2063e34))
* **zalo:** add per-contact call recording history with direction and time-slot filters ([467a659](https://github.com/k4z3x0r/kazexor-patches/commit/467a65985e52ef71fca369756c763d20565009bd))
* **zalo:** implement 20 clean-room Zalo 26.12.01 flagship features and encrypted vault backup ([3ea9e5a](https://github.com/k4z3x0r/kazexor-patches/commit/3ea9e5a2f32221a5719a060110dd3b20f12d311a)), closes [1-#20](https://github.com/k4z3x0r/1-/issues/20) [#1](https://github.com/k4z3x0r/kazexor-patches/issues/1) [#2](https://github.com/k4z3x0r/kazexor-patches/issues/2) [#3](https://github.com/k4z3x0r/kazexor-patches/issues/3) [#4](https://github.com/k4z3x0r/kazexor-patches/issues/4) [#5](https://github.com/k4z3x0r/kazexor-patches/issues/5) [#6](https://github.com/k4z3x0r/kazexor-patches/issues/6) [#7](https://github.com/k4z3x0r/kazexor-patches/issues/7) [#8](https://github.com/k4z3x0r/kazexor-patches/issues/8) [#9](https://github.com/k4z3x0r/kazexor-patches/issues/9) [#10](https://github.com/k4z3x0r/kazexor-patches/issues/10) [#11](https://github.com/k4z3x0r/kazexor-patches/issues/11) [#12](https://github.com/k4z3x0r/kazexor-patches/issues/12) [#13](https://github.com/k4z3x0r/kazexor-patches/issues/13) [#14](https://github.com/k4z3x0r/kazexor-patches/issues/14) [#15](https://github.com/k4z3x0r/kazexor-patches/issues/15) [#16](https://github.com/k4z3x0r/kazexor-patches/issues/16) [#17](https://github.com/k4z3x0r/kazexor-patches/issues/17) [#19](https://github.com/k4z3x0r/kazexor-patches/issues/19) [#20](https://github.com/k4z3x0r/kazexor-patches/issues/20)
* **zalo:** upgrade floating bottom dock to crystal-clear refractive PrismGlass v3 ([a5b3e0d](https://github.com/k4z3x0r/kazexor-patches/commit/a5b3e0dcb1aa8848ba2284b9f612fd3eea9e89ec))

### 🐛 Bug Fixes

* **zalo:** preserve canonical Adaptive Launcher Icon Studio patch name for compatibility ([c2f536d](https://github.com/k4z3x0r/kazexor-patches/commit/c2f536d01ec243ea79f86ca0727d8aac3cb79471))

## [1.109.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.109.0-dev.3...v1.109.0-dev.4) (2026-12-11)

### ✨ New Features

* **photos:** add verified support for Google Photos 8.4.0.1038368332 stable ([a019ec4](https://github.com/k4z3x0r/kazexor-patches/commit/a019ec4184ba0e82f305f00bd00592edb2063e34))

## [1.109.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.109.0-dev.2...v1.109.0-dev.3) (2026-12-11)

### ✨ New Features

* **zalo:** add per-contact call recording history with direction and time-slot filters ([467a659](https://github.com/k4z3x0r/kazexor-patches/commit/467a65985e52ef71fca369756c763d20565009bd))

## [1.109.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.109.0-dev.1...v1.109.0-dev.2) (2026-12-11)

### ✨ New Features

* **zalo:** upgrade floating bottom dock to crystal-clear refractive PrismGlass v3 ([a5b3e0d](https://github.com/k4z3x0r/kazexor-patches/commit/a5b3e0dcb1aa8848ba2284b9f612fd3eea9e89ec))

## [1.109.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.108.0...v1.109.0-dev.1) (2026-12-11)

### ✨ New Features

* **zalo:** implement 20 clean-room Zalo 26.12.01 flagship features and encrypted vault backup ([3ea9e5a](https://github.com/k4z3x0r/kazexor-patches/commit/3ea9e5a2f32221a5719a060110dd3b20f12d311a)), closes [1-#20](https://github.com/k4z3x0r/1-/issues/20) [#1](https://github.com/k4z3x0r/kazexor-patches/issues/1) [#2](https://github.com/k4z3x0r/kazexor-patches/issues/2) [#3](https://github.com/k4z3x0r/kazexor-patches/issues/3) [#4](https://github.com/k4z3x0r/kazexor-patches/issues/4) [#5](https://github.com/k4z3x0r/kazexor-patches/issues/5) [#6](https://github.com/k4z3x0r/kazexor-patches/issues/6) [#7](https://github.com/k4z3x0r/kazexor-patches/issues/7) [#8](https://github.com/k4z3x0r/kazexor-patches/issues/8) [#9](https://github.com/k4z3x0r/kazexor-patches/issues/9) [#10](https://github.com/k4z3x0r/kazexor-patches/issues/10) [#11](https://github.com/k4z3x0r/kazexor-patches/issues/11) [#12](https://github.com/k4z3x0r/kazexor-patches/issues/12) [#13](https://github.com/k4z3x0r/kazexor-patches/issues/13) [#14](https://github.com/k4z3x0r/kazexor-patches/issues/14) [#15](https://github.com/k4z3x0r/kazexor-patches/issues/15) [#16](https://github.com/k4z3x0r/kazexor-patches/issues/16) [#17](https://github.com/k4z3x0r/kazexor-patches/issues/17) [#19](https://github.com/k4z3x0r/kazexor-patches/issues/19) [#20](https://github.com/k4z3x0r/kazexor-patches/issues/20)

### 🐛 Bug Fixes

* **zalo:** preserve canonical Adaptive Launcher Icon Studio patch name for compatibility ([c2f536d](https://github.com/k4z3x0r/kazexor-patches/commit/c2f536d01ec243ea79f86ca0727d8aac3cb79471))

## [1.108.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.107.0...v1.108.0) (2026-12-11)

### ✨ New Features

* **netflix:** add Wave X/Y/Z playback studios, 2026 feedback fixes & hardware-verified hooks ([87ae08d](https://github.com/k4z3x0r/kazexor-patches/commit/87ae08d64ba3b84a1fa03cdcfcef448d32a90ded))

### 🐛 Bug Fixes

* **zalo:** fix 16KB MicroG Maps Location crash, add opt-in Full-Bleed Liquid Glass & GPU Video Call Beauty Studio ([d38e3d3](https://github.com/k4z3x0r/kazexor-patches/commit/d38e3d3369486e1f3c7b6382e31666f67f7f4d1f))
* **zalo:** sync PatchTest modular patch count (60) and map VideoCallBeautyFilter owner ([884c1f3](https://github.com/k4z3x0r/kazexor-patches/commit/884c1f3ecf08d529653d0e7e1ce152edfbcdffd4))

## [1.108.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.107.1-dev.2...v1.108.0-dev.1) (2026-12-11)

### ✨ New Features

* **netflix:** add Wave X/Y/Z playback studios, 2026 feedback fixes & hardware-verified hooks ([87ae08d](https://github.com/k4z3x0r/kazexor-patches/commit/87ae08d64ba3b84a1fa03cdcfcef448d32a90ded))

## [1.107.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.107.1-dev.1...v1.107.1-dev.2) (2026-12-11)

### 🐛 Bug Fixes

* **zalo:** sync PatchTest modular patch count (60) and map VideoCallBeautyFilter owner ([884c1f3](https://github.com/k4z3x0r/kazexor-patches/commit/884c1f3ecf08d529653d0e7e1ce152edfbcdffd4))

## [1.107.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.107.0...v1.107.1-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **zalo:** fix 16KB MicroG Maps Location crash, add opt-in Full-Bleed Liquid Glass & GPU Video Call Beauty Studio ([d38e3d3](https://github.com/k4z3x0r/kazexor-patches/commit/d38e3d3369486e1f3c7b6382e31666f67f7f4d1f))

## [1.107.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.3...v1.107.0) (2026-12-11)

### ✨ New Features

* modularize all 5 flagship apps into 225 studio & feature Morphe patches ([3127328](https://github.com/k4z3x0r/kazexor-patches/commit/3127328f7788712cf6d5a9a6ca5bc7839019fbb3))

## [1.107.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.3...v1.107.0-dev.1) (2026-12-11)

### ✨ New Features

* modularize all 5 flagship apps into 225 studio & feature Morphe patches ([3127328](https://github.com/k4z3x0r/kazexor-patches/commit/3127328f7788712cf6d5a9a6ca5bc7839019fbb3))

## [1.106.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.2...v1.106.3) (2026-12-11)

### 🐛 Bug Fixes

* **maps:** bypass Play Protect UncertifiedDeviceActivity and GmsDeviceCompliance gate ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84)) ([0164712](https://github.com/k4z3x0r/kazexor-patches/commit/0164712dd473c69ab8fe6bbb8312100f4a88792b))

## [1.106.3-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.2...v1.106.3-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **maps:** bypass Play Protect UncertifiedDeviceActivity and GmsDeviceCompliance gate ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84)) ([0164712](https://github.com/k4z3x0r/kazexor-patches/commit/0164712dd473c69ab8fe6bbb8312100f4a88792b))

## [1.106.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.1...v1.106.2) (2026-12-11)

### 🐛 Bug Fixes

* **locket:** intercept Settings deep-link natively and clear local DM unread badges in Chat Ghost Mode ([#83](https://github.com/k4z3x0r/kazexor-patches/issues/83), [#88](https://github.com/k4z3x0r/kazexor-patches/issues/88)) ([b13584f](https://github.com/k4z3x0r/kazexor-patches/commit/b13584fdb94f81ea3225e9dca77456640959380f))

## [1.106.2-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.1...v1.106.2-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **locket:** intercept Settings deep-link natively and clear local DM unread badges in Chat Ghost Mode ([#83](https://github.com/k4z3x0r/kazexor-patches/issues/83), [#88](https://github.com/k4z3x0r/kazexor-patches/issues/88)) ([b13584f](https://github.com/k4z3x0r/kazexor-patches/commit/b13584fdb94f81ea3225e9dca77456640959380f))

## [1.106.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.0...v1.106.1) (2026-12-11)

### 🐛 Bug Fixes

* **maps:** restore API identity headers, Play Services checks, and complete MicroG-RE bridge ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84), [#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)) ([e13a740](https://github.com/k4z3x0r/kazexor-patches/commit/e13a740d5e8f0debbe4943b610007aaa5c8ce222))

## [1.106.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.106.0...v1.106.1-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **maps:** restore API identity headers, Play Services checks, and complete MicroG-RE bridge ([#84](https://github.com/k4z3x0r/kazexor-patches/issues/84), [#85](https://github.com/k4z3x0r/kazexor-patches/issues/85)) ([e13a740](https://github.com/k4z3x0r/kazexor-patches/commit/e13a740d5e8f0debbe4943b610007aaa5c8ce222))

## [1.106.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.105.0...v1.106.0) (2026-12-11)

### ✨ New Features

* **zalo:** auto-enable Anti-Recall & History Vault on install, add scannable VietQR PNG cards & inline VN money calculator ([ed75fb2](https://github.com/k4z3x0r/kazexor-patches/commit/ed75fb2efca864194881ee1f9526f37d7714097d))

## [1.106.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.105.0...v1.106.0-dev.1) (2026-12-11)

### ✨ New Features

* **zalo:** auto-enable Anti-Recall & History Vault on install, add scannable VietQR PNG cards & inline VN money calculator ([ed75fb2](https://github.com/k4z3x0r/kazexor-patches/commit/ed75fb2efca864194881ee1f9526f37d7714097d))

## [1.105.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.104.0...v1.105.0) (2026-12-11)

### ✨ New Features

* fix Photos MicroG MDD (0 MB), Zalo [#75](https://github.com/k4z3x0r/kazexor-patches/issues/75)/[#77](https://github.com/k4z3x0r/kazexor-patches/issues/77)/[#78](https://github.com/k4z3x0r/kazexor-patches/issues/78) & recalled vault, Locket gallery upload, and clean-room Maps ([6e502c2](https://github.com/k4z3x0r/kazexor-patches/commit/6e502c2f1a997bbed33a97a76725134fcc32253a)), closes [#66](https://github.com/k4z3x0r/kazexor-patches/issues/66)
* **maps:** add 5 original clean-room Apex engines and expand to 23 Flagship Suites ([411fc47](https://github.com/k4z3x0r/kazexor-patches/commit/411fc4739d457200e7c38da2e024aee25638bb8b))

## [1.105.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.105.0-dev.1...v1.105.0-dev.2) (2026-12-11)

### ✨ New Features

* **maps:** add 5 original clean-room Apex engines and expand to 23 Flagship Suites ([411fc47](https://github.com/k4z3x0r/kazexor-patches/commit/411fc4739d457200e7c38da2e024aee25638bb8b))

## [1.105.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.104.0...v1.105.0-dev.1) (2026-12-11)

### ✨ New Features

* fix Photos MicroG MDD (0 MB), Zalo [#75](https://github.com/k4z3x0r/kazexor-patches/issues/75)/[#77](https://github.com/k4z3x0r/kazexor-patches/issues/77)/[#78](https://github.com/k4z3x0r/kazexor-patches/issues/78) & recalled vault, Locket gallery upload, and clean-room Maps ([6e502c2](https://github.com/k4z3x0r/kazexor-patches/commit/6e502c2f1a997bbed33a97a76725134fcc32253a)), closes [#66](https://github.com/k4z3x0r/kazexor-patches/issues/66)

## [1.104.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.103.0...v1.104.0) (2026-12-11)

### ✨ New Features

* **maps:** add 6 clean-room Maps Pro engines and expand to 20 flagship suites ([e09b03d](https://github.com/k4z3x0r/kazexor-patches/commit/e09b03d2a2ef1a9ade6efa028798712d2e76e2d2))

## [1.104.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.103.0...v1.104.0-dev.1) (2026-12-11)

### ✨ New Features

* **maps:** add 6 clean-room Maps Pro engines and expand to 20 flagship suites ([e09b03d](https://github.com/k4z3x0r/kazexor-patches/commit/e09b03d2a2ef1a9ade6efa028798712d2e76e2d2))

## [1.103.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.102.0...v1.103.0) (2026-12-11)

### ✨ New Features

* **maps:** re-architect 100% clean-room Google Maps X0R (16 flagship suites, Aurora v5.1 & Android 18 guard) ([7311ee3](https://github.com/k4z3x0r/kazexor-patches/commit/7311ee3f962fe6ba74acb204f39c3dcc10698fa7))

## [1.103.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.102.0...v1.103.0-dev.1) (2026-12-11)

### ✨ New Features

* **maps:** re-architect 100% clean-room Google Maps X0R (16 flagship suites, Aurora v5.1 & Android 18 guard) ([7311ee3](https://github.com/k4z3x0r/kazexor-patches/commit/7311ee3f962fe6ba74acb204f39c3dcc10698fa7))

## [1.102.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.101.1...v1.102.0) (2026-12-11)

### ✨ New Features

* Aurora X0R v5.1 core and everyday user-demand studios across all 4 apps ([2740688](https://github.com/k4z3x0r/kazexor-patches/commit/2740688d0f1fee797543eb409601564b641be249))

## [1.102.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.101.1...v1.102.0-dev.1) (2026-12-11)

### ✨ New Features

* Aurora X0R v5.1 core and everyday user-demand studios across all 4 apps ([2740688](https://github.com/k4z3x0r/kazexor-patches/commit/2740688d0f1fee797543eb409601564b641be249))

## [1.101.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.101.0...v1.101.1) (2026-12-11)

### 🐛 Bug Fixes

* **catalog:** format all 71 flagship suite descriptions with [N Features] bullet breakdown ([fe5643e](https://github.com/k4z3x0r/kazexor-patches/commit/fe5643e6c38bc7936985cffc064d1fcb1ae09a33))

## [1.101.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.101.0...v1.101.1-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **catalog:** format all 71 flagship suite descriptions with [N Features] bullet breakdown ([fe5643e](https://github.com/k4z3x0r/kazexor-patches/commit/fe5643e6c38bc7936985cffc064d1fcb1ae09a33))

## [1.101.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.100.0...v1.101.0) (2026-12-11)

### ✨ New Features

* consolidate 4-app portfolio to 71 flagship suites, Aurora X0R v5.0 Spatial Glass, 3 Pro Weapons & 8 Zalo VN studios ([7c3ba67](https://github.com/k4z3x0r/kazexor-patches/commit/7c3ba67b326ab9a076ae29a896f8b8ce63c1c799))

## [1.101.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.100.0...v1.101.0-dev.1) (2026-12-11)

### ✨ New Features

* consolidate 4-app portfolio to 71 flagship suites, Aurora X0R v5.0 Spatial Glass, 3 Pro Weapons & 8 Zalo VN studios ([7c3ba67](https://github.com/k4z3x0r/kazexor-patches/commit/7c3ba67b326ab9a076ae29a896f8b8ce63c1c799))

## [1.100.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.99.1...v1.100.0) (2026-12-10)

### ✨ New Features

* **zalo:** add Zalo Blue Liquid Glass accents, align dock notification badges, and redesign Focus Reader capsule with vector icons ([d0a1d67](https://github.com/k4z3x0r/kazexor-patches/commit/d0a1d67abdfdeb18307850f913f646434783f9d3))

## [1.100.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.99.1...v1.100.0-dev.1) (2026-12-10)

### ✨ New Features

* **zalo:** add Zalo Blue Liquid Glass accents, align dock notification badges, and redesign Focus Reader capsule with vector icons ([d0a1d67](https://github.com/k4z3x0r/kazexor-patches/commit/d0a1d67abdfdeb18307850f913f646434783f9d3))

## [1.99.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.99.0...v1.99.1) (2026-12-10)

### 🐛 Bug Fixes

* **photos:** auto-bootstrap MicroG-RE Phenotype flag sync and clarify runtime boundaries ([#66](https://github.com/k4z3x0r/kazexor-patches/issues/66)) ([1411440](https://github.com/k4z3x0r/kazexor-patches/commit/1411440c700e04e2f88a76727508a554f64f9f73))
* **zalo:** fix Light Mode glass contrast, non-overlapping backdrop ghosting, chat header/composer overlap, and InboxFilter row clearance ([792c2df](https://github.com/k4z3x0r/kazexor-patches/commit/792c2df8b4d63ed7adbb86109ed11bd901148e38))

## [1.99.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.99.1-dev.1...v1.99.1-dev.2) (2026-12-10)

### 🐛 Bug Fixes

* **zalo:** fix Light Mode glass contrast, non-overlapping backdrop ghosting, chat header/composer overlap, and InboxFilter row clearance ([792c2df](https://github.com/k4z3x0r/kazexor-patches/commit/792c2df8b4d63ed7adbb86109ed11bd901148e38))

## [1.99.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.99.0...v1.99.1-dev.1) (2026-12-10)

### 🐛 Bug Fixes

* **photos:** auto-bootstrap MicroG-RE Phenotype flag sync and clarify runtime boundaries ([#66](https://github.com/k4z3x0r/kazexor-patches/issues/66)) ([1411440](https://github.com/k4z3x0r/kazexor-patches/commit/1411440c700e04e2f88a76727508a554f64f9f73))

## [1.99.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.98.0...v1.99.0) (2026-12-10)

### ✨ New Features

* **portfolio,zalo:** fix ChatAvatarCometPatch register crash, unify LocketPolicyKernel/AuroraReflectCache, and eliminate all 121 patch-name collisions ([24ebad4](https://github.com/k4z3x0r/kazexor-patches/commit/24ebad41cdbe6e484310b71b06a233eddc440bbe))

## [1.99.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.98.0...v1.99.0-dev.1) (2026-12-10)

### ✨ New Features

* **portfolio,zalo:** fix ChatAvatarCometPatch register crash, unify LocketPolicyKernel/AuroraReflectCache, and eliminate all 121 patch-name collisions ([24ebad4](https://github.com/k4z3x0r/kazexor-patches/commit/24ebad41cdbe6e484310b71b06a233eddc440bbe))

## [1.98.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.97.0...v1.98.0) (2026-12-10)

### ✨ New Features

* **netflix:** replace libnfkill.so with clean-room W^X BTI/PAC libkxguard.so & PatchCatalogExporter ([0e73cd3](https://github.com/k4z3x0r/kazexor-patches/commit/0e73cd3496cdcf0f50bb5ec28a6443f05e5624de))

## [1.98.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.97.0...v1.98.0-dev.1) (2026-12-10)

### ✨ New Features

* **netflix:** replace libnfkill.so with clean-room W^X BTI/PAC libkxguard.so & PatchCatalogExporter ([0e73cd3](https://github.com/k4z3x0r/kazexor-patches/commit/0e73cd3496cdcf0f50bb5ec28a6443f05e5624de))

## [1.97.0-dev.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.97.0-dev.2...v1.97.0-dev.3) (2026-12-10)

### ✨ New Features

* **netflix:** replace libnfkill.so with clean-room W^X BTI/PAC libkxguard.so & PatchCatalogExporter ([0e73cd3](https://github.com/k4z3x0r/kazexor-patches/commit/0e73cd3496cdcf0f50bb5ec28a6443f05e5624de))

## [1.97.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.96.0...v1.97.0) (2026-12-10)

### ✨ New Features

* **photos:** add clean-room generation-isolated Pixel device profile engine ([#66](https://github.com/k4z3x0r/kazexor-patches/issues/66)) ([63adc21](https://github.com/k4z3x0r/kazexor-patches/commit/63adc21c4e8f3e7c4bb2a5273150a1f1eb45a12c))
* **photos:** default Pixel device profile to Auto 4K XL & enable 10 GiB 4K cap ([2ea56e8](https://github.com/k4z3x0r/kazexor-patches/commit/2ea56e89d17933cc80ebb61dbe8483a8733ce6c7))

### 🔧 Improvements

* **photos:** prune 21 bloat patches (55->34) & harden 4K upload/120Hz smoothness ([cd327dc](https://github.com/k4z3x0r/kazexor-patches/commit/cd327dcd827f9370dd7be5fc7f262598c51a1678))

## [1.97.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.97.0-dev.1...v1.97.0-dev.2) (2026-12-10)

### 🔧 Improvements

* **photos:** prune 21 bloat patches (55->34) & harden 4K upload/120Hz smoothness ([cd327dc](https://github.com/k4z3x0r/kazexor-patches/commit/cd327dcd827f9370dd7be5fc7f262598c51a1678))

## [1.97.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.96.0...v1.97.0-dev.1) (2026-12-10)

### ✨ New Features

* **photos:** add clean-room generation-isolated Pixel device profile engine ([#66](https://github.com/k4z3x0r/kazexor-patches/issues/66)) ([63adc21](https://github.com/k4z3x0r/kazexor-patches/commit/63adc21c4e8f3e7c4bb2a5273150a1f1eb45a12c))
* **photos:** default Pixel device profile to Auto 4K XL & enable 10 GiB 4K cap ([2ea56e8](https://github.com/k4z3x0r/kazexor-patches/commit/2ea56e89d17933cc80ebb61dbe8483a8733ce6c7))

## [1.96.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.95.0...v1.96.0) (2026-12-10)

### ✨ New Features

* **portfolio:** remove 15 overlapping third-party apps and focus bundle on 4 apps (408 patches) ([0783a47](https://github.com/k4z3x0r/kazexor-patches/commit/0783a47a65f561ec4d2d2ee12ac7c924c0355653)), closes [#58](https://github.com/k4z3x0r/kazexor-patches/issues/58)

### 🐛 Bug Fixes

* **tiktok:** hook all three static count formatters via matchAll() in Show exact counts ([d3637ed](https://github.com/k4z3x0r/kazexor-patches/commit/d3637edd529016a9485c835cc02af3d5c90219ab))
* **zalo,ci:** add GitHub fallback for offline feedback gateway ([#30](https://github.com/k4z3x0r/kazexor-patches/issues/30)) and prune retired apps in version watch ([#39](https://github.com/k4z3x0r/kazexor-patches/issues/39)) ([7ae6270](https://github.com/k4z3x0r/kazexor-patches/commit/7ae627064ac16add543d87f196bf8f597a382e5e))
* **zalo:** keep the glass chat composer under the gallery and panels above it ([703cc7e](https://github.com/k4z3x0r/kazexor-patches/commit/703cc7e2e8f5f4cb032042a36b4375527e90212c))
* **zalo:** lay the Mini Chat out again when the keyboard opens or closes ([16cd5b7](https://github.com/k4z3x0r/kazexor-patches/commit/16cd5b790887d3f18fd313a3745609661d268c8b))
* **zalo:** put the Mini Chat composer on top of the keyboard from the chat's position ([5d3d9d8](https://github.com/k4z3x0r/kazexor-patches/commit/5d3d9d8749b4ffe1029fd2f3860db9361bb63ec2))

### 🚀 Updated App Support

* **portfolio:** pin all 19 apps to single latest official Google Play stable versions ([612276d](https://github.com/k4z3x0r/kazexor-patches/commit/612276d708c2612574766765efbec73c305a13ad))

## [1.96.0-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.95.1-dev.2...v1.96.0-dev.1) (2026-12-10)

### ✨ New Features

* **portfolio:** remove 15 overlapping third-party apps and focus bundle on 4 apps (408 patches) ([0783a47](https://github.com/k4z3x0r/kazexor-patches/commit/0783a47a65f561ec4d2d2ee12ac7c924c0355653)), closes [#58](https://github.com/k4z3x0r/kazexor-patches/issues/58)

## [1.95.1-dev.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.95.1-dev.1...v1.95.1-dev.2) (2026-12-10)

### 🐛 Bug Fixes

* **tiktok:** hook all three static count formatters via matchAll() in Show exact counts ([d3637ed](https://github.com/k4z3x0r/kazexor-patches/commit/d3637edd529016a9485c835cc02af3d5c90219ab))
* **zalo,ci:** add GitHub fallback for offline feedback gateway ([#30](https://github.com/k4z3x0r/kazexor-patches/issues/30)) and prune retired apps in version watch ([#39](https://github.com/k4z3x0r/kazexor-patches/issues/39)) ([7ae6270](https://github.com/k4z3x0r/kazexor-patches/commit/7ae627064ac16add543d87f196bf8f597a382e5e))
* **zalo:** keep the glass chat composer under the gallery and panels above it ([703cc7e](https://github.com/k4z3x0r/kazexor-patches/commit/703cc7e2e8f5f4cb032042a36b4375527e90212c))
* **zalo:** lay the Mini Chat out again when the keyboard opens or closes ([16cd5b7](https://github.com/k4z3x0r/kazexor-patches/commit/16cd5b790887d3f18fd313a3745609661d268c8b))
* **zalo:** put the Mini Chat composer on top of the keyboard from the chat's position ([5d3d9d8](https://github.com/k4z3x0r/kazexor-patches/commit/5d3d9d8749b4ffe1029fd2f3860db9361bb63ec2))

## [1.95.1-dev.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.95.0...v1.95.1-dev.1) (2026-12-10)

### 🚀 Updated App Support

* **portfolio:** pin all 19 apps to single latest official Google Play stable versions ([612276d](https://github.com/k4z3x0r/kazexor-patches/commit/612276d708c2612574766765efbec73c305a13ad))

## [1.95.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.94.0...v1.95.0) (2026-12-10)

### ✨ New Features

* **portfolio:** remove InShot suite and consolidate to 19 apps (1,375 patches) ([1d30613](https://github.com/k4z3x0r/kazexor-patches/commit/1d30613d32993525944466f7ec546641c3aa0486))

## [1.94.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.93.0...v1.94.0) (2026-12-10)

### ✨ New Features

* **messenger:** curate 85 flagship patches with default iOS 27.3 Liquid Glass, fix 590 ModularSync read receipts & drop 82 broken/bloat patches ([7fc7121](https://github.com/k4z3x0r/kazexor-patches/commit/7fc7121b275d37232d72edcdd49807da0dd047c4))

## [1.93.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.92.0...v1.93.0) (2026-12-10)

### ✨ New Features

* **portfolio:** remove 29 apps and consolidate suite to 20 apps (1,466 patches) ([9147003](https://github.com/k4z3x0r/kazexor-patches/commit/9147003efb82bafec486f2678198074c19d4ff51))

## [1.92.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.91.0...v1.92.0) (2026-12-10)

### ✨ New Features

* **portfolio:** harden 45 apps, purge copied CapCut pro/ & policy bypasses, fix FB 589 Redex crash & sync docs ([edb3b88](https://github.com/k4z3x0r/kazexor-patches/commit/edb3b8860aad788a82f482c36c81aa3f3483736d)), closes [#36](https://github.com/k4z3x0r/kazexor-patches/issues/36) [#59](https://github.com/k4z3x0r/kazexor-patches/issues/59) [56/#55](https://github.com/56/kazexor-patches/issues/55) [#48](https://github.com/k4z3x0r/kazexor-patches/issues/48) [8/#7](https://github.com/8/kazexor-patches/issues/7) [38/#29](https://github.com/38/kazexor-patches/issues/29)

## [1.91.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.90.0...v1.91.0) (2026-12-10)

### ✨ New Features

* **zalo:** add per-tab show/hide toggles for built-in inbox filter tabs in inline editor and Settings ([85f4b49](https://github.com/k4z3x0r/kazexor-patches/commit/85f4b49ac71793073a7616f3dc9f4702141e0dfb))

## [1.90.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.89.0...v1.90.0) (2026-12-10)

### ✨ New Features

* **zalo:** upgrade chat classifier to floating iOS 27.3 RC Liquid Glass tab dock with inline top editor, drag-reorder, anchored color popover, and 3-piece chat glass rims ([944f8d0](https://github.com/k4z3x0r/kazexor-patches/commit/944f8d0e6191abc808a380fa3be1a278405beacb))

## [1.89.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.88.0...v1.89.0) (2026-12-10)

### ✨ New Features

* **messenger:** build GPU AGSL iOS 27.3 RC Liquid Glass dock, chat bars, top search pill, spring menus, and live presets ([02907b0](https://github.com/k4z3x0r/kazexor-patches/commit/02907b0daac04044a15ddc71a2fe6c3150369b6e))
* **zalo:** upgrade UI to iOS 27.3 RC Liquid Glass preset, GPU blur guard, crystal bubbles, spring popovers, and 120Hz haptics ([4a0ad8c](https://github.com/k4z3x0r/kazexor-patches/commit/4a0ad8c89863f60a914ca6f99ec3b6a435844bbc))

## [1.88.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.87.0...v1.88.0) (2026-12-10)

### ✨ New Features

* **zalo:** upgrade iOS 26 Liquid Glass floating search pill, circular QR/+ buttons, 75% icon-only dock, and 3-piece Chat/Search strips ([133dece](https://github.com/k4z3x0r/kazexor-patches/commit/133dece898579edaa6fa0d40e1db1ad6fe38da75))

## [1.87.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.86.0...v1.87.0) (2026-12-10)

### ✨ New Features

* **zalo:** upgrade Full Liquid Glass v2, local Chat Tags, Dock Stretch, Bubble Glass, Lunar Calendar, and launcher icon recovery ([b154b24](https://github.com/k4z3x0r/kazexor-patches/commit/b154b2436acacffe1d1b922b4a66915f4b954011))

## [1.86.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.85.2...v1.86.0) (2026-12-10)

### ✨ New Features

* **zalo:** add phishing link guard, chat entity extractor, image OCR, and OLED night dimmer ([083bd91](https://github.com/k4z3x0r/kazexor-patches/commit/083bd914c8c07ac853c28fd79b3543f56173d2a1))

## [1.85.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.85.1...v1.85.2) (2026-12-10)

### 🐛 Bug Fixes

* **locket:** transcode uploads to empirical AVC target ([123f177](https://github.com/k4z3x0r/kazexor-patches/commit/123f177b97fa323e9b3c873d2b2fa8447e4b5277))
* **spotify:** restrict diagnostic service labels ([1cce201](https://github.com/k4z3x0r/kazexor-patches/commit/1cce201d9beeafc0680f2d1f491d1263b331c505))

## [1.85.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.85.0...v1.85.1) (2026-12-10)

### 🔧 Improvements

* **discord,messenger:** curate Discord (219->60) and Messenger (175->171) to verified hooks and sync README ([7871822](https://github.com/k4z3x0r/kazexor-patches/commit/787182266c9a775ccc6a9d26b2fbd3cdbb92aba5))
* **instagram:** curate Instagram X0R catalog from 302 to 64 focused patches ([48d2147](https://github.com/k4z3x0r/kazexor-patches/commit/48d21479a5749a41d5a4410b858a459a91279523))

## [1.85.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.84.0...v1.85.0) (2026-12-10)

### ✨ New Features

* add Android device and release readiness checks ([b6200ed](https://github.com/k4z3x0r/kazexor-patches/commit/b6200eda9d6a311b19c46c5a18cacfacdfd8a340))
* add compatibility monitoring and review gates ([e56ac07](https://github.com/k4z3x0r/kazexor-patches/commit/e56ac07d0ac3e16d100f0c2d3b8a9585c467f661))
* **locket:** add persistent tappable iOS-style camera filter pill ([5093718](https://github.com/k4z3x0r/kazexor-patches/commit/50937182d9458c36189f985b0fdc9a7510b71256))
* **zalo:** close the open Mini Chat with an edge swipe on the HyperOS home screen ([5c0ceef](https://github.com/k4z3x0r/kazexor-patches/commit/5c0ceefbb75fc312373d90f6c094dc7ae54c017e))

### 🐛 Bug Fixes

* **zalo:** keep Mini Chat overlays under Android's touch occlusion limit ([01ede75](https://github.com/k4z3x0r/kazexor-patches/commit/01ede7522db722ebc655a1348c5a94e0631ce096))
* **zalo:** keep Zalo's own Mini Chat window flags while the window is hidden ([9e5650b](https://github.com/k4z3x0r/kazexor-patches/commit/9e5650b076793d97b7fa866770b8d5af5080e75e))
* **zalo:** let taps reach apps that filter obscured touches around a resting Mini Chat bubble ([26270d2](https://github.com/k4z3x0r/kazexor-patches/commit/26270d2770655c09fd42514511c2fc45c15bfdc7))
* **zalo:** lift the Mini Chat composer fully above the keyboard ([99a7b55](https://github.com/k4z3x0r/kazexor-patches/commit/99a7b55041f5edcbbd462ad5d47b1b139d59c87d))

## [1.84.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.83.0...v1.84.0) (2026-12-09)

### ✨ New Features

* **locket:** port cherry, holo, peach, and sky cloud frames from VPS TEST into Photobooth and VIP Widget ([433648c](https://github.com/k4z3x0r/kazexor-patches/commit/433648c1200a1785e23f2835f1d09757b198ef74))

### 🔧 Improvements

* **locket:** coalesce Photobooth preview renders on single executor and enable widget gradient dithering ([157eb94](https://github.com/k4z3x0r/kazexor-patches/commit/157eb94e697faefbb1315c9b6d2badb1f6865f83))

### 🐛 Bug Fixes

* **locket:** update cached streak on self-post and guard syncFromOwnMoments fallback ([fcc5435](https://github.com/k4z3x0r/kazexor-patches/commit/fcc5435752d77fc4563ce6becb578d4f93734f2c))

## [1.83.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.82.1...v1.83.0) (2026-12-09)

### ✨ New Features

* **locket:** add 3-shot triptych, 2160px XL auto-armed photobooth, and daily/streak VIP widget frames ([70b853f](https://github.com/k4z3x0r/kazexor-patches/commit/70b853f8d16c6dbd2dfed7b1cc601be83659c674))
* **locket:** add mint/sky/gold photobooth palettes, film sprockets, and Y2K/MintSky widget frames ([14e3172](https://github.com/k4z3x0r/kazexor-patches/commit/14e3172104179e39e02255dab67032c5466d6cbd))
* **locket:** add split_2x1 photobooth, starry/floral widget frames, and winter snowfall FX ([4c5c574](https://github.com/k4z3x0r/kazexor-patches/commit/4c5c574045ed31299179468f152d473aef7e8e01))

## [1.82.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.82.0...v1.82.1) (2026-12-09)

### 🐛 Bug Fixes

* **locket:** guard LocketMicrophone RECORD_AUDIO permission & refresh l10n ledger ([383ef20](https://github.com/k4z3x0r/kazexor-patches/commit/383ef2097945976838aad165abfc348d7000590f)), closes [#32](https://github.com/k4z3x0r/kazexor-patches/issues/32)

## [1.82.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.81.0...v1.82.0) (2026-12-09)

### ✨ New Features

* **wave-w:** harden Gmail X0R (20 patches), expand Aurora v5.0 to 222 distinct offline languages & Patch Banner Studio, and remediate P0/P1 security & code-review findings ([c6533cf](https://github.com/k4z3x0r/kazexor-patches/commit/c6533cf1219cca47cddaf4f683e1b8effa239228))

## [1.81.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.80.0...v1.81.0) (2026-12-09)

### ✨ New Features

* **wave-w:** add Gmail X0R (20 patches), 214+ Aurora languages, and fix Locket [#32](https://github.com/k4z3x0r/kazexor-patches/issues/32) & Zalo [#27](https://github.com/k4z3x0r/kazexor-patches/issues/27) ([0a9dce1](https://github.com/k4z3x0r/kazexor-patches/commit/0a9dce1b3b2b55ce44cae51e23802d8c75a7eabd)), closes [#33](https://github.com/k4z3x0r/kazexor-patches/issues/33)

## [1.80.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.79.0...v1.80.0) (2026-12-09)

### ✨ New Features

* **capcut:** integrate pro unlock, export, watermark, template, and bypass patches ([4015ca7](https://github.com/k4z3x0r/kazexor-patches/commit/4015ca7c87f54010f4d0c6a669878586f1ab9471))

## [1.79.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.78.0...v1.79.0) (2026-12-09)

### ✨ New Features

* **issues:** complete Zalo [#20](https://github.com/k4z3x0r/kazexor-patches/issues/20) 4-surface Photos picker, fix Maps 26.49 ART VerifyErrors & unified SearchAds, harden Zalo [#27](https://github.com/k4z3x0r/kazexor-patches/issues/27)/[#5](https://github.com/k4z3x0r/kazexor-patches/issues/5)/[#22](https://github.com/k4z3x0r/kazexor-patches/issues/22)/[#30](https://github.com/k4z3x0r/kazexor-patches/issues/30)/[#6](https://github.com/k4z3x0r/kazexor-patches/issues/6), Locket [#19](https://github.com/k4z3x0r/kazexor-patches/issues/19), Tinder [#21](https://github.com/k4z3x0r/kazexor-patches/issues/21) & align CapCut [#23](https://github.com/k4z3x0r/kazexor-patches/issues/23)-[#25](https://github.com/k4z3x0r/kazexor-patches/issues/25) policy ([f181724](https://github.com/k4z3x0r/kazexor-patches/commit/f181724fb319f7e2baabb430c91b9c94136d2e7d))

## [1.78.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.77.0...v1.78.0) (2026-12-09)

### ✨ New Features

* **aurora:** add AuroraPerformanceGovernor, CRC32 X0R1 theme share codes, and 68-locale / 6-RTL localization ([9ce0ed6](https://github.com/k4z3x0r/kazexor-patches/commit/9ce0ed6749f105c6ba0ca1ac96a9788fded34f53))

### 🐛 Bug Fixes

* **wave-t:** fix Zalo [#22](https://github.com/k4z3x0r/kazexor-patches/issues/22) QuickCommentView VerifyError, harden Mini Chat overlays, CapCut [#24](https://github.com/k4z3x0r/kazexor-patches/issues/24) CDN, and D8 return hooks ([fc1198e](https://github.com/k4z3x0r/kazexor-patches/commit/fc1198ec118fb789c8daed55e119ad031ee843fb))

## [1.77.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.76.0...v1.77.0) (2026-12-09)

### ✨ New Features

* **wave-v:** add +169 verified non-root patches across all 22 portfolio apps (1780 -> 1949) ([b2730a8](https://github.com/k4z3x0r/kazexor-patches/commit/b2730a8e84437450544db2b4864def8eb60e4395))
* **wave-v:** deliver Wave V full 22-app integration, security/review remediation & 48-app sync (2,308 unique patches) ([877c076](https://github.com/k4z3x0r/kazexor-patches/commit/877c076d88c54fa6bd16d40eff0efb7e007b1c84))
* **wave-v:** freeze audit baseline, merge AuroraPerformanceGovernor & X0R1 theme codes, harden all 43 RETURN_VOID hooks ([94d703b](https://github.com/k4z3x0r/kazexor-patches/commit/94d703b0587f164fac6e5ec98a1353f84376951b))

### 🐛 Bug Fixes

* **wave-v:** remediate all security & code review findings across 22 apps (audit PASS/APPROVE) ([0665e73](https://github.com/k4z3x0r/kazexor-patches/commit/0665e73e1ed6f6f6f058cb35500c114e5994f6bd))
* **zalo:** eliminate D8 p0-clobber in ChatDrawerButton and MinimalTopBar & reconcile Wave V ledgers ([50c3fba](https://github.com/k4z3x0r/kazexor-patches/commit/50c3fbab77f5eeb8e2eb9f1493de95dff2d39614))

## [1.76.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.75.0...v1.76.0) (2026-12-09)

### ✨ New Features

* **aurora,maps:** port AuroraPerformanceGovernor & CRC32 X0R1 share codes (preserving 96 locales/9 RTL) and fix Maps 26.49 Explore Sheet & Sponsored SearchAds ([#28](https://github.com/k4z3x0r/kazexor-patches/issues/28)) ([3b598cf](https://github.com/k4z3x0r/kazexor-patches/commit/3b598cf58949164d8e9d5b280079ce66e351c3af))
* **batch2a:** add Snapchat, VSCO & Deezer X0R suites (29 zero-R8 patches, dual-device verified) & fix MobileAdsInitProvider ([d78e2c6](https://github.com/k4z3x0r/kazexor-patches/commit/d78e2c64c66fde865076116de8e2b9f3bfea8965))
* **batch2b:** add Alight Motion, PicsArt, Lightroom, InShot, Remini & KineMaster X0R strictly non-entitlement suites (55 zero-R8 patches) ([01bb27b](https://github.com/k4z3x0r/kazexor-patches/commit/01bb27b3ccec7b5f4482eaf68299d8729a5cb36a))
* **brave:** add Brave X0R 26-patch multi-channel suite with Aurora v4.0 Hub ([d058c8c](https://github.com/k4z3x0r/kazexor-patches/commit/d058c8c055146bdf34bcc6dab6cad2550a323cdd))
* **pinterest:** add Pinterest X0R 14.46.0 suite with 16 zero-R8 patches and Aurora v4.0 Hub ([a0c3313](https://github.com/k4z3x0r/kazexor-patches/commit/a0c33131511bf8a7e1934de82696241a3e099ac2))
* **reddit:** add Reddit X0R 2026.49.0 suite with 31 zero-R8 patches and Aurora v4.0 Hub ([4aac926](https://github.com/k4z3x0r/kazexor-patches/commit/4aac926260d2b7b284dfd0dc1ce71efbb1965d75))
* **tiktoklite:** add TikTok Lite X0R suite (14 zero-R8 patches + Aurora v4.0 Hub, dual-device verified) ([d437969](https://github.com/k4z3x0r/kazexor-patches/commit/d437969bddc1483c8470792180b9d83d74e3e909))

### 🐛 Bug Fixes

* **patches:** add shared ReturnHookSafety.isParamIntact() D8 clobber guard across Wave V & core hook engines ([9602297](https://github.com/k4z3x0r/kazexor-patches/commit/9602297759f9f7de51312d57ff5221bb287e73b7))
* **zalo:** prevent chat head touch-freeze after camera exit ([#30](https://github.com/k4z3x0r/kazexor-patches/issues/30)) & boost dark-mode Google Photos icon contrast ([#20](https://github.com/k4z3x0r/kazexor-patches/issues/20)) ([8790024](https://github.com/k4z3x0r/kazexor-patches/commit/8790024c3df0e5914c9b5b39c63911f435ac7497))

## [1.75.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.74.0...v1.75.0) (2026-12-09)

### ✨ New Features

* expand KazeXor Patches to 36 apps (+14 Morphe catalog apps, Aurora X0R v4.0) ([cde09ae](https://github.com/k4z3x0r/kazexor-patches/commit/cde09ae5e3865a41174ecc604ba90f3856c8016a))

## [1.74.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.73.1...v1.74.0) (2026-12-08)

### ✨ New Features

* **instagram:** expand Instagram X0R to 300 verified non-root patches (+52) & harden Discord [#26](https://github.com/k4z3x0r/kazexor-patches/issues/26) ([506c206](https://github.com/k4z3x0r/kazexor-patches/commit/506c2068dd524570848a39fe5a1f85e30a50d3c0))

## [1.73.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.73.0...v1.73.1) (2026-12-08)

### 🐛 Bug Fixes

* **discord:** prevent QuestDock null 'type' crash after login ([#26](https://github.com/k4z3x0r/kazexor-patches/issues/26)) ([f3ae0b3](https://github.com/k4z3x0r/kazexor-patches/commit/f3ae0b39d52df1b3db030f30efe343e0d726a7e3))

## [1.73.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.72.0...v1.73.0) (2026-12-08)

### ✨ New Features

* **capcut:** fix Security Notice [#23](https://github.com/k4z3x0r/kazexor-patches/issues/23), scope clone deep links & expand to 52 patches (Wave P) ([3f77ce7](https://github.com/k4z3x0r/kazexor-patches/commit/3f77ce781f247395dc4090a71b5b69901476b00a))
* **l10n:** expand Aurora X0R to 96 verified global locales & 9 RTL scripts (18,432 strings) ([5d8503b](https://github.com/k4z3x0r/kazexor-patches/commit/5d8503b7f1677e1dd22e8883f6416829195f17ba))
* **wave-p:** sync IG (+8), FB (+7), Discord (+7) upstreams & harden Threads 457/458 (1,604 total patches) ([cedb911](https://github.com/k4z3x0r/kazexor-patches/commit/cedb911b5cfaab6e88cd8d25fab09b55cc1cfec7))
* **wave-p:** unify 1,780 verified non-root patches across 22 apps, Aurora v4.0 (96 locales + 9 RTL), CapCut [#23](https://github.com/k4z3x0r/kazexor-patches/issues/23)-[#25](https://github.com/k4z3x0r/kazexor-patches/issues/25) & R3 zero-defect hardening ([dd7047a](https://github.com/k4z3x0r/kazexor-patches/commit/dd7047a7d25465f887fdff8d81fb14733fe0ac50))

### 🐛 Bug Fixes

* **capcut:** resolve Issue [#24](https://github.com/k4z3x0r/kazexor-patches/issues/24) Filters/Effects Shark WAF block & hook ValidDomainManager.d (53 patches, 1,605 total) ([e9f72e1](https://github.com/k4z3x0r/kazexor-patches/commit/e9f72e1c83cebf67d70b912bcb5901cebba6c89e))
* **wave-p:** complete R3 zero-defect polish (IG replay/fail-closed DM/Reels guard, FB reel-page/URI/order, Discord /x0r-mute/CSV/hashed token, CapCut backup/clipboard/hosts) ([e9e8121](https://github.com/k4z3x0r/kazexor-patches/commit/e9e812174607bd23ef92ec093f416315f52d5966))
* **wave-p:** remediate all R1 security & code-review findings (live wire IG/FB/Discord, harden CapCut/Threads) ([8031a2a](https://github.com/k4z3x0r/kazexor-patches/commit/8031a2a39da9438ebbbbd341cd0ff98d54ca8a9e))

## [1.72.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.71.0...v1.72.0) (2026-12-08)

### ✨ New Features

* **wave-p:** unify 1,749 non-root patches across 22 apps, Aurora v4.0 (80 locales + 8 RTL), Photos & SoundCloud ART fixes, Tinder [#21](https://github.com/k4z3x0r/kazexor-patches/issues/21) login suite & strict ART gate ([a2004b7](https://github.com/k4z3x0r/kazexor-patches/commit/a2004b72db76a8e213e3154c9eec919ef98995cb))

## [1.71.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.70.0...v1.71.0) (2026-12-08)

### ✨ New Features

* **wave-q:** Aurora v4.0 (75 locales / 7 RTL), 0 fake switches across Discord/FB/IG & FB clone per-package Meta perms ([e932082](https://github.com/k4z3x0r/kazexor-patches/commit/e93208232eb31aeb42a1d555cbc3abbbd0ec6d5a))

## [1.70.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.69.0...v1.70.0) (2026-12-08)

### ✨ New Features

* **portfolio:** add 7 Wave P apps (Gboard, WhatsApp, YouTube Kids/TV/Unplugged/VR) expanding suite to 22 apps ([8091c00](https://github.com/k4z3x0r/kazexor-patches/commit/8091c00151a451845fac71a9f8139db304f7bf2f))
* **tinder:** add opt-in GmsCore support for Google Login and push ([#21](https://github.com/k4z3x0r/kazexor-patches/issues/21)) ([0efb06f](https://github.com/k4z3x0r/kazexor-patches/commit/0efb06f31822be1f4cf9fbdab61dc13853b8adcc))

### 🐛 Bug Fixes

* **capcut:** allowlist regional CapCut effect/filter CDNs in Helios host check ([#24](https://github.com/k4z3x0r/kazexor-patches/issues/24)) ([b122401](https://github.com/k4z3x0r/kazexor-patches/commit/b12240193f1cf250ce0f809dc7bec1b85023a349))
* **capcut:** block regional mon-/log-/applog- telemetry prefixes in functional host allowlist ([#24](https://github.com/k4z3x0r/kazexor-patches/issues/24)) ([e1498eb](https://github.com/k4z3x0r/kazexor-patches/commit/e1498ebefcdec6690baf48fb947b1f5f0eff2ad1))

## [1.69.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.68.0...v1.69.0) (2026-12-08)

### ✨ New Features

* **wave-r:** reach 1,602 verified patches across 15 apps (+26 Wave R innovations, IG HushGram hooks, D8 ReturnVoidSafety, Zalo minSdk=32, 30/30 dual-device E2E & 21/21 registries) ([b6d5863](https://github.com/k4z3x0r/kazexor-patches/commit/b6d5863bb33f5899eb04d0f8cbf9951bb6869302))

## [1.68.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.67.0...v1.68.0) (2026-12-08)

### ✨ New Features

* **wave-s:** fix Zalo [#22](https://github.com/k4z3x0r/kazexor-patches/issues/22) QuickCommentView.R6 VerifyError, add FB internal links & Discord wordMute/lastSeen, harden Photos SQL/CapCut clone/Tinder [#21](https://github.com/k4z3x0r/kazexor-patches/issues/21), add Crash Triage Engine & all 21 Section 69 registries ([b662d22](https://github.com/k4z3x0r/kazexor-patches/commit/b662d229b1c6f202d99a3e97c4dc0091ec35cf2d)), closes [#23](https://github.com/k4z3x0r/kazexor-patches/issues/23)

## [1.67.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.66.1...v1.67.0) (2026-12-08)

### ✨ New Features

* **photos:** add full 40-patch suite (Spoof features, Phenotype, Toolkit, Timeline Filter, Floating Bar, AI Models, Made for You, Story Fonts, Upload Photos Only) & fix Wave O build ([51e7d71](https://github.com/k4z3x0r/kazexor-patches/commit/51e7d71fcc73163fa7a00841be74fad606a2dd21))
* **wave-o:** complete 15-app 1,574-patch superset (IG 240, Discord 199, FB 151, CapCut 44), Aurora v3.5 (53 locales), Mini Chat/[#22](https://github.com/k4z3x0r/kazexor-patches/issues/22) fix & Round 3 audit hardening ([f24da1b](https://github.com/k4z3x0r/kazexor-patches/commit/f24da1bcef69da29f4618796952e7e6787764452))

## [1.66.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.66.0...v1.66.1) (2026-12-08)

### 🐛 Bug Fixes

* **zalo,messenger:** repair Mini Chat overlay touch blocking & add Wall comment Google Photos picker ([#20](https://github.com/k4z3x0r/kazexor-patches/issues/20)) ([8477dfd](https://github.com/k4z3x0r/kazexor-patches/commit/8477dfd4d5b8b879f0bf909cfc909796e3f383b7))

## [1.66.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.65.1...v1.66.0) (2026-12-08)

### ✨ New Features

* **wave-n:** Aurora X0R v3.0 (38 languages + 4 RTL), unified In-App Support Center, WCAG 2.2 AA & Issues [#15](https://github.com/k4z3x0r/kazexor-patches/issues/15)/[#16](https://github.com/k4z3x0r/kazexor-patches/issues/16)/[#18](https://github.com/k4z3x0r/kazexor-patches/issues/18)/[#19](https://github.com/k4z3x0r/kazexor-patches/issues/19) ([58aeb81](https://github.com/k4z3x0r/kazexor-patches/commit/58aeb81e6e15bd7670841f9a4f7ff6fa2874aa6b))

## [1.65.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.65.0...v1.65.1) (2026-12-08)

### 🐛 Bug Fixes

* **messenger:** fix local read receipts, auto-read on open, blue checkmark & badge persistence ([e169cbb](https://github.com/k4z3x0r/kazexor-patches/commit/e169cbb5ee83a552d47113c3960bedb4b53011be))

## [1.65.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.64.0...v1.65.0) (2026-12-08)

### ✨ New Features

* **wave-m:** expand 14-app portfolio by +80 verified superset patches (1,104 -> 1,184) ([078b204](https://github.com/k4z3x0r/kazexor-patches/commit/078b204c019d877c6ef82e0e6720b1d8a9073256))

## [1.64.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.63.0...v1.64.0) (2026-12-08)

### ✨ New Features

* **portfolio:** Wave L 14-app overhaul, Tinder 17.46.1, Turkish (tr) i18n & Aurora X0R v2.1 ([c5dbc71](https://github.com/k4z3x0r/kazexor-patches/commit/c5dbc71c79f5ddb3501c5e466c3ca3c86c2e2d49))

## [1.63.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.62.0...v1.63.0) (2026-12-07)

### ✨ New Features

* **discord:** add Discord X0R (48 non-root patches, dynamic HBC98 runtime, Aurora X0R v2, 356.11 - Stable) ([bbc9816](https://github.com/k4z3x0r/kazexor-patches/commit/bbc98166e7de6f0574178c42d4c0b1d9024116ff))
* **facebook:** add Facebook X0R (24 zero-stub non-root patches, Meta coexistence, Aurora X0R v2, 589.0.0.103.55) ([fa496a7](https://github.com/k4z3x0r/kazexor-patches/commit/fa496a751e026609f61519ad7ed4d82e3b45bdb3))
* **instagram:** Wave 4 parity superset (+8 verified non-root patches on 457.0.0.55.73) ([8019ba6](https://github.com/k4z3x0r/kazexor-patches/commit/8019ba643a4cbf61d1e5535ff96ce722b78851da))
* **photos:** add Google Photos X0R (30 non-root patches, Aurora X0R v2, 8.3.0.1035852144) ([fe1e8c9](https://github.com/k4z3x0r/kazexor-patches/commit/fe1e8c9120b77e232c5a140b52d9c6778938f364))

## [1.62.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.61.0...v1.62.0) (2026-12-07)

### ✨ New Features

* **compat:** Android 7-18 (API 24-38) universal hardening, Aurora X0R v2 compat, sync tests, quality gate & audit registries ([ec70682](https://github.com/k4z3x0r/kazexor-patches/commit/ec7068252f105037cd7ab251670c3ca3fa0166ee))

## [1.61.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.60.0...v1.61.0) (2026-12-07)

### ✨ New Features

* **portfolio:** Wave J Universal 11-App Superset (994 patches, Google Maps 26.49.00) ([5423cdd](https://github.com/k4z3x0r/kazexor-patches/commit/5423cddaf8f02e45cdff5ca306c9a9c1afb6daf1)), closes [#9](https://github.com/k4z3x0r/kazexor-patches/issues/9)

## [1.60.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.59.0...v1.60.0) (2026-12-07)

### ✨ New Features

* **ui:** Aurora X0R v2 — 0.25x AGSL shader, 6s zero-idle settle, 14 WCAG themes & Bento Ring Gauge ([b556468](https://github.com/k4z3x0r/kazexor-patches/commit/b55646871c5d1258251d264dba3f6fb7310ac56f))

## [1.59.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.58.0...v1.59.0) (2026-12-07)

### ✨ New Features

* **ui:** launch Aurora X0R futuristic design system & 120Hz motion engine across all 11 apps ([9bc3235](https://github.com/k4z3x0r/kazexor-patches/commit/9bc3235e80f5ee98cc9299a43d109d3b0a47dcf9))

## [1.58.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.57.0...v1.58.0) (2026-12-07)

### ✨ New Features

* **portfolio:** Wave I — SoundCloud 70, Netflix 66, Instagram 98, Maps Wave 7 Vietmap Widget & Zalo API 26 (972 total) ([943e32e](https://github.com/k4z3x0r/kazexor-patches/commit/943e32e9d7d679d400e577acab0632eab52cbfd3))

## [1.57.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.56.0...v1.57.0) (2026-12-07)

### ✨ New Features

* **chess:** Studio v2 Royal Atelier UI/UX overhaul (10 themes, Material You, animated controls & Bottom Sheets) ([a10a7ee](https://github.com/k4z3x0r/kazexor-patches/commit/a10a7ee4459ddfbe504d22f6c4b6fea270363aa7))
* **netflix:** ship Netflix X0R Wave B (+5 Widevine-safe non-root patches -> 65 total, 967 suite) unified atop v1.56.0 ([f038f7f](https://github.com/k4z3x0r/kazexor-patches/commit/f038f7f61c5a6d37ca5252fba073897291e27ac9))
* **netflix:** Wave B — Double-Back Exit, Ear Health Guard, Per-Device Audio Profiles, Auto-Pause Noisy & Volume-Key Seek (65 total) ([83eab11](https://github.com/k4z3x0r/kazexor-patches/commit/83eab11dc6a708d6dec86ac92d1123907f9910a8))

## [1.56.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.55.0...v1.56.0) (2026-12-07)

### ✨ New Features

* **tinder:** add Tinder X0R suite (36 non-root patches for 17.45.0) & update 11-app registries (962 total) ([5feb17d](https://github.com/k4z3x0r/kazexor-patches/commit/5feb17d099693aa5ea406e311fc6ed25af9e18f4))

## [1.55.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.54.0...v1.55.0) (2026-12-07)

### ✨ New Features

* **locket:** Wave 13 (+10 non-root innovations -> 136 total), Issue [#12](https://github.com/k4z3x0r/kazexor-patches/issues/12) YT Music live sync & upstream hardening ([c9d1f77](https://github.com/k4z3x0r/kazexor-patches/commit/c9d1f770b6d5f300c236e616fabe3187a98e6fdb))

## [1.54.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.53.1...v1.54.0) (2026-12-07)

### ✨ New Features

* **universal:** Wave G — 10-app security, predictive-back, Recents, backup & parity hardening ([2cbded9](https://github.com/k4z3x0r/kazexor-patches/commit/2cbded9539604f19c0bf42b2b1a490556588f39d))

## [1.53.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.53.0...v1.53.1) (2026-12-07)

### 🐛 Bug Fixes

* **locket,maps,zalo:** Wave H — fix Issue [#12](https://github.com/k4z3x0r/kazexor-patches/issues/12) Captions & Live YouTube Music, fix Issue [#9](https://github.com/k4z3x0r/kazexor-patches/issues/9) MicroG-RE 7.5 ([b77cf4b](https://github.com/k4z3x0r/kazexor-patches/commit/b77cf4bc7ee0dff5c14a07c61a83c7aeeb4a57e8))

## [1.53.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.52.0...v1.53.0) (2026-12-07)

### ✨ New Features

* **soundcloud:** Wave C — Ear Health Guard, HD Cover Art Studio, Double-Back Exit, Volume-Key Skip & Blocklist (67 total) ([e14ab14](https://github.com/k4z3x0r/kazexor-patches/commit/e14ab14f6995a4e62e034824b3174545463289eb))

## [1.52.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.51.0...v1.52.0) (2026-12-07)

### ✨ New Features

* **spotify:** add Spotify X0R 41-patch non-root suite, Java extension & tests ([c2e4d1c](https://github.com/k4z3x0r/kazexor-patches/commit/c2e4d1c21dbe5166b1b43e352b921c49cbf9a45e))
* **spotify:** ship Wave 2 deep-hook upgrades, 3 new patches (44 total) & 10-app portfolio sync ([e469ae2](https://github.com/k4z3x0r/kazexor-patches/commit/e469ae2447131a55ec650c12c42e62a75f4cef3a))
* **spotify:** Unify Wave 3+4+F (54 patches, 908 total) and harden Robolectric CI cache ([42af501](https://github.com/k4z3x0r/kazexor-patches/commit/42af50122e67c14ef86a0f79e24d3490d20eed68))
* **spotify:** Wave 3 deep-completeness, R8-resilient hooks & adversarial hardening ([f90f0f0](https://github.com/k4z3x0r/kazexor-patches/commit/f90f0f0f14d41385017aeb023b98548634a0c581))
* **spotify:** Wave 4 expansion (44 -> 54 patches) & triple-audited hardening ([137273f](https://github.com/k4z3x0r/kazexor-patches/commit/137273f4ed76f9400166feded7fda841b3f7de86))
* **zalo:** Wave 11 — Confirm Media/File/Voice Send, Local Message Reminders, Media Info & Chat Focus Reader (130 total) ([3de004e](https://github.com/k4z3x0r/kazexor-patches/commit/3de004e285d74596f953d5c0bc79886e1f741e3e))

## [1.51.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.50.0...v1.51.0) (2026-12-07)

### ✨ New Features

* **chess:** Wave 3 — Offline ECO Opening & Masters Explorer, 6 Custom Sound Packs, SAN PGN + HD Board Card, Zen Clocks/Identity, Tilt Cooldown & 100% VI/EN ([1d7550c](https://github.com/k4z3x0r/kazexor-patches/commit/1d7550c5ad92078518a774edf31577247d781d27))

## [1.50.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.49.0...v1.50.0) (2026-12-07)

### ✨ New Features

* **instagram:** Wave 3 deep functional remediation, 56/56 stubs, +2 patches (97 total) & security hardening ([28516c6](https://github.com/k4z3x0r/kazexor-patches/commit/28516c613608ff8e92d91911cee56025b613c597))

## [1.49.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.48.0...v1.49.0) (2026-12-07)

### ✨ New Features

* **multi-app:** Wave F — 10-app forensic completeness, security hardening & 10/10 verified builds ([d410150](https://github.com/k4z3x0r/kazexor-patches/commit/d4101502a329855f17abdd969c7932f4b5b835b8))

## [1.48.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.47.2...v1.48.0) (2026-12-07)

### ✨ New Features

* **threads:** add Wave 4 (+9 non-root patches -> 67 total) and 1-tap Quick Profiles ([53c5320](https://github.com/k4z3x0r/kazexor-patches/commit/53c532029ff9a1bd78ca42d732560319a426e7e2))

## [1.47.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.47.1...v1.47.2) (2026-12-07)

### 🐛 Bug Fixes

* **locket:** exhaustive 126-patch functional remediation (LCK-FUNC-126) ([fdc9c11](https://github.com/k4z3x0r/kazexor-patches/commit/fdc9c11b9678ffb671356adadd40993d09d98620))

## [1.47.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.47.0...v1.47.1) (2026-12-07)

### 🐛 Bug Fixes

* **chess,zalo,maps,spotify,messenger,soundcloud,instagram:** resolve issues [#6](https://github.com/k4z3x0r/kazexor-patches/issues/6)/[#7](https://github.com/k4z3x0r/kazexor-patches/issues/7)/[#8](https://github.com/k4z3x0r/kazexor-patches/issues/8)/[#9](https://github.com/k4z3x0r/kazexor-patches/issues/9), harden AppLock, and add cross-app DEX bridge verification ([2ee42f6](https://github.com/k4z3x0r/kazexor-patches/commit/2ee42f6a225963e12bf70cfd02785e3a3ca3f425))

## [1.47.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.46.0...v1.47.0) (2026-12-07)

### ✨ New Features

* **chess:** Wave 2 deep completion — standalone boardPositionHook, Compose fontScale, PC/Brilliants/PingRace UI, real Cache/Backup/TiltGuard & code-review hardening ([8dbdda6](https://github.com/k4z3x0r/kazexor-patches/commit/8dbdda6c00db044a98bd8f1966a5ff2c208a02b9))

## [1.46.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.45.0...v1.46.0) (2026-12-07)

### ✨ New Features

* **threads:** Wave 3 deep 22-DEX feature-depth & bytecode completeness hardening ([ffe474f](https://github.com/k4z3x0r/kazexor-patches/commit/ffe474f064a020dca3267d448805b3d9e64f50ed))

## [1.45.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.44.0...v1.45.0) (2026-12-07)

### ✨ New Features

* **spotify:** merge Wave 2 deep-hook upgrades & 3 new patches (44 total) preserving Wave E1-E5.1 security hardening ([28a304a](https://github.com/k4z3x0r/kazexor-patches/commit/28a304a645fe5ba85f18f7c95365376d5c7705a6))

## [1.44.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.43.0...v1.44.0) (2026-12-07)

### ✨ New Features

* **multi-app:** Wave E1-E5.1 — exhaustive 10-app audit, Messenger zero-stub remediation (163 patches) & AppLock/SAF/bytecode security hardening ([93e1834](https://github.com/k4z3x0r/kazexor-patches/commit/93e18345174512b9b05d255793cba6240386a117))

## [1.43.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.42.0...v1.43.0) (2026-12-07)

### ✨ New Features

* **instagram:** Wave 2 — fix all 15 silent/shallow hooks & expand Instagram X0R to 95 verified non-root patches ([53a9993](https://github.com/k4z3x0r/kazexor-patches/commit/53a99932d41de1798db6bcc072c669a50005bd7a))

## [1.42.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.41.1...v1.42.0) (2026-12-07)

### ✨ New Features

* **threads:** Wave 2 security, bytecode & runtime hardening for Threads X0R (58 patches) ([2a709f7](https://github.com/k4z3x0r/kazexor-patches/commit/2a709f7b0610d042a371e53d821ddc71244e318e))

### 🐛 Bug Fixes

* **locket:** harden all 126 patches across Hermes HBC96, DEX safety, security, media & 29-dialog UI (LCK-AUD-126) ([7927d0d](https://github.com/k4z3x0r/kazexor-patches/commit/7927d0d8411f0b9107c3458efd05078e62774b71))

## [1.41.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.41.0...v1.41.1) (2026-12-07)

### 🐛 Bug Fixes

* **chess:** harden 4.10.33 DoubleBackExit/Audio/Title hooks, Stockfish UI, bilingual TTS & dual-device E2E ([8010abc](https://github.com/k4z3x0r/kazexor-patches/commit/8010abc9d8aaff4c08632cd4a1672bbbb5dfd2b0))

## [1.41.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.40.0...v1.41.0) (2026-12-07)

### ✨ New Features

* **spotify,chess,maps,zalo:** Wave E — integrate & harden Spotify X0R (41 patches -> 10 apps / 868 total), Chess WebView isolation, Issue [#5](https://github.com/k4z3x0r/kazexor-patches/issues/5) MicroG visibility fix & portfolio clipboard hardening ([7003399](https://github.com/k4z3x0r/kazexor-patches/commit/7003399d2e0e0cae5e490796c09026addfc87963)), closes [#10](https://github.com/k4z3x0r/kazexor-patches/issues/10)

## [1.40.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.39.0...v1.40.0) (2026-12-06)

### ✨ New Features

* **messenger,locket,maps:** Wave D — Messenger 164 patches, Locket backup & Maps GPX/Radar hardening + 9-app Global Master Registries (827 total) ([3b0858f](https://github.com/k4z3x0r/kazexor-patches/commit/3b0858fbe55ba92db4f4ffcdd4b7ef547faa61cb))

## [1.39.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.38.0...v1.39.0) (2026-12-06)

### ✨ New Features

* **instagram:** add Instagram X0R 80-patch non-root suite for v457.0.0.55.73 ([a2cef5e](https://github.com/k4z3x0r/kazexor-patches/commit/a2cef5e0978f4055081db870a4d3f80b4459789d))

## [1.38.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.37.0...v1.38.0) (2026-12-06)

### ✨ New Features

* **maps:** Wave 6 — Cockpit Night Vision, Stationary Compass Radar, GPX Importer, Driving Profiles & P0 hardening (101 total) ([0cf693d](https://github.com/k4z3x0r/kazexor-patches/commit/0cf693d95f22daf3cab3bed993253eb80426e288))

## [1.37.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.36.0...v1.37.0) (2026-12-06)

### ✨ New Features

* **soundcloud:** fix 2 critical conflicts & 10 bugs, add 5 non-root patches (62 total) & Studio Hub ([e4afc54](https://github.com/k4z3x0r/kazexor-patches/commit/e4afc540286fa9954b9e24a07c720a3a8c55d6fa))
* **threads:** add Threads X0R 457.0.0.57.74 suite (58 patches, 100% non-root & 100% VI) ([5879b0b](https://github.com/k4z3x0r/kazexor-patches/commit/5879b0bcf6070722c1c38de41b2fdd9af79c0b9b))

## [1.36.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.35.0...v1.36.0) (2026-12-06)

### ✨ New Features

* **chess:** add Chess X0R 4.10.33-googleplay suite (49 patches, 100% non-root, Fair-Play) ([5bb3d5b](https://github.com/k4z3x0r/kazexor-patches/commit/5bb3d5b05d3c555b7d38575f34bae8ccc96a59ff))
* **locket:** Wave 12 — Media3 Speed/Mute, Burst Photobooth, RGB Ring Light Studio [#22](https://github.com/k4z3x0r/kazexor-patches/issues/22), Focus Audio Isolation, 100% VI & KazeXor-only GitHub UI (126 patches) ([c2d9927](https://github.com/k4z3x0r/kazexor-patches/commit/c2d992761e2a000e959e8fb6c963f53ef8e9c1ae))
* **maps:** add Wave 5 Driver Safety, Thermal Shield & Emergency Offline Suite (97 total) + 6-app portfolio registry ([35cc13c](https://github.com/k4z3x0r/kazexor-patches/commit/35cc13c2ed84523011dc57112ca7a6d650fec122))

## [1.35.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.34.0...v1.35.0) (2026-12-06)

### ✨ New Features

* **netflix:** fix 10 P0/P1 issues, add 4 non-root patches (60 total) & full docs ([1407b61](https://github.com/k4z3x0r/kazexor-patches/commit/1407b61a5f04316274f8f5945c1419fc13bfcb36))

## [1.34.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.33.0...v1.34.0) (2026-12-06)

### ✨ New Features

* **zalo:** add Wave 10 Mega Suite — 15 features ([#2](https://github.com/k4z3x0r/kazexor-patches/issues/2)-[#16](https://github.com/k4z3x0r/kazexor-patches/issues/16)), 9 App Icons default ON & security hardening (127 total) ([d11c270](https://github.com/k4z3x0r/kazexor-patches/commit/d11c270e10abbb106b007facf418d0cbf69bf6d4))

## [1.33.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.32.0...v1.33.0) (2026-12-06)

### ✨ New Features

* **messenger:** introduce signature Messenger X0R Studio v5 Bento & Liquid Glass UI ([0c42b55](https://github.com/k4z3x0r/kazexor-patches/commit/0c42b55c651d6d038b166b87a283c350cf31bdc1))

## [1.32.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.31.0...v1.32.0) (2026-12-06)

### ✨ New Features

* **locket:** add 10 Wave 11 non-root patches, 4 Studios & optical film FX (123 total) ([d6ada81](https://github.com/k4z3x0r/kazexor-patches/commit/d6ada81d6e9119ed79379aecdc2a12571f4b5a7d))

## [1.31.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.30.0...v1.31.0) (2026-12-06)

### ✨ New Features

* **messenger:** redesign Messenger X0R settings hub with Hush-grade native Dark/Light UI v4 ([1584d3d](https://github.com/k4z3x0r/kazexor-patches/commit/1584d3d1562da526d1d12f0a9698ffc44c1e8305))

## [1.30.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.29.0...v1.30.0) (2026-12-06)

### ✨ New Features

* **zalo:** add Fast notifications & anti-delay patch (117 total) ([b006ae2](https://github.com/k4z3x0r/kazexor-patches/commit/b006ae23fb8561cf2fd68f9f72f0b98a11ac974e))

## [1.29.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.28.0...v1.29.0) (2026-12-06)

### ✨ New Features

* **soundcloud:** achieve full Go+ parity with parse-time Feature/UserConsumerPlan, downgrade storage, lifecycle transition & mapToPlan hooks ([c9bd85a](https://github.com/k4z3x0r/kazexor-patches/commit/c9bd85a093d9653b9c92f297fd49fafd422ab1f4))

## [1.28.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.27.0...v1.28.0) (2026-12-06)

### ✨ New Features

* **soundcloud:** expand SoundCloud X0R to 57 patches (lyrics search, 2x2 widget, multi-account switcher, 5 dark palettes, package rename, quality badge & idle anim stop) ([32cf667](https://github.com/k4z3x0r/kazexor-patches/commit/32cf6671cd95cd5f2a0ac67d67c4de841911fb50))

## [1.27.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.26.0...v1.27.0) (2026-12-06)

### ✨ New Features

* **messenger:** expand Messenger X0R to 161 modular patches (Wave 3 Ultimate) & premium animated Control Hub UI ([31bc2b4](https://github.com/k4z3x0r/kazexor-patches/commit/31bc2b4c460aea8e2302638dfdbc46a42b31ef8e))

## [1.26.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.25.0...v1.26.0) (2026-12-06)

### ✨ New Features

* **maps:** expand to 92 non-root patches, dual 26.47/26.44 support & Wave 4 hardening ([c6daab8](https://github.com/k4z3x0r/kazexor-patches/commit/c6daab87b7d161cb221c0046ac4fe5a2e7129ba5))

## [1.25.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.24.0...v1.25.0) (2026-12-06)

### ✨ New Features

* **netflix:** add Wave 5 Ultimate Edition (56 patches), Cinema DSP, A-B Loop, Night Filter & 9.88-9.96 multi-version support ([c17e678](https://github.com/k4z3x0r/kazexor-patches/commit/c17e678a6872f7bc8285e24b05b7ef139deeb008))

## [1.24.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.23.0...v1.24.0) (2026-12-06)

### ✨ New Features

* **locket:** add Wave 10 VisionCamera 5 Optical Pro, Hidden Native Unlocks & Creative Studios (113 patches) ([7120b9c](https://github.com/k4z3x0r/kazexor-patches/commit/7120b9c03575fa62a8ae2b6017a8af26107a5a10))

## [1.23.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.22.1...v1.23.0) (2026-12-06)

### ✨ New Features

* **zalo:** add Batch 8 ecosystem wave (9 new patches + 5 upgrades, 116 total) ([c9c28a0](https://github.com/k4z3x0r/kazexor-patches/commit/c9c28a0cd6c3535c5ae464174634c98ab98c3cdb))

## [1.22.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.22.0...v1.22.1) (2026-12-06)

### 🐛 Bug Fixes

* **messenger:** harden 96-patch Wave 2 suite (39 dual-review fixes) and update docs ([60aa7a9](https://github.com/k4z3x0r/kazexor-patches/commit/60aa7a9da0ba4e5516f7791405e6ae5c48d13072))

## [1.22.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.21.0...v1.22.0) (2026-12-06)

### ✨ New Features

* **messenger:** expand Messenger X0R to 96 patches (Wave 2 Morphe Ultimate: 120Hz, story & voice save, auto-reply, privacy & declutter suite) ([047b6a9](https://github.com/k4z3x0r/kazexor-patches/commit/047b6a97a006ff894fbd11ab8e26fdeff1102786))
* **soundcloud:** expand SoundCloud X0R to 50 patches (synced LRCLIB lyrics, Play Mode control, queue swipe, telemetry & OneTrust/MoEngage blockers) ([e5c9f1b](https://github.com/k4z3x0r/kazexor-patches/commit/e5c9f1b2c05402159b1f5fd56fc123ff2996ff5e))

## [1.21.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.20.0...v1.21.0) (2026-12-06)

### ✨ New Features

* **maps:** expand Google Maps to 80 non-root Morphe patches with Wave 3 ecosystem features ([646d285](https://github.com/k4z3x0r/kazexor-patches/commit/646d285b6ad69f51eb964ecee6a5804b5d31e0af))

## [1.20.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.19.0...v1.20.0) (2026-12-06)

### ✨ New Features

* **zalo:** add Batch 7 cross-app Morphe wave (10 new patches + 3 upgrades, 107 total) ([1030790](https://github.com/k4z3x0r/kazexor-patches/commit/10307908fb46e6a40da93c6ed98f3c4ee2d5dc40))

## [1.19.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.18.0...v1.19.0) (2026-12-06)

### ✨ New Features

* **netflix:** add Wave 4 Ultimate Edition (45 patches) & Morphe ecosystem upgrades ([32437c3](https://github.com/k4z3x0r/kazexor-patches/commit/32437c3a94f7cedc7063e7d3593d816bff404eaa))

## [1.18.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.17.0...v1.18.0) (2026-12-06)

### ✨ New Features

* **messenger:** add Quicksnap & View Once suite (51 patches), 100% VI/EN localization & non-root verified builds ([76c6da3](https://github.com/k4z3x0r/kazexor-patches/commit/76c6da3a81b9c56d7f0ed41ccdf3981fa4f08ed8))

## [1.17.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.16.0...v1.17.0) (2026-12-06)

### ✨ New Features

* **locket:** add 15 Wave 8+9 patches (103 total) — 3D LUT, EXIF/Signature, Drafts, Doodle/Blur, Calendar/Favorites, VIP Widget, Gestures & Morphe community suite ([4dffbd4](https://github.com/k4z3x0r/kazexor-patches/commit/4dffbd4a3a14d0fa0e8e0791b0f0d1f3a3764e0d))

## [1.16.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.15.0...v1.16.0) (2026-12-06)

### ✨ New Features

* **zalo:** add 8 Batch 6 privacy, QoL, and 5-tab bubble color studio patches ([31605d7](https://github.com/k4z3x0r/kazexor-patches/commit/31605d7d099dad7fd0bd36ee653bfad3c769a98d))

## [1.15.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.14.0...v1.15.0) (2026-12-06)

### ✨ New Features

* **netflix:** add 6 Wave 3 patches (37 total) — Auto-select profile, Custom subtitles, 3.0x persistent speed, Hide advisory, Post-Play & UMA blocker ([a94ea33](https://github.com/k4z3x0r/kazexor-patches/commit/a94ea33b495e071cb882424df22d67f8dc549f59))

## [1.14.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.13.0...v1.14.0) (2026-12-06)

### ✨ New Features

* **messenger:** add 48 non-root Messenger X0R patches, bilingual control hub, AMOLED & Liquid Glass UI, privacy & telemetry hardening ([b201b54](https://github.com/k4z3x0r/kazexor-patches/commit/b201b54a44f01f29b6f8a7ca88e0ff08a37dee64))

## [1.13.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.12.0...v1.13.0) (2026-12-06)

### ✨ New Features

* **zalo:** add 7 Batch 5 customization, HD voice, and power-user patches ([11aa4e6](https://github.com/k4z3x0r/kazexor-patches/commit/11aa4e6583898f2b94106c85cf9625b1ee0495d1))

## [1.12.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.11.3...v1.12.0) (2026-12-06)

### ✨ New Features

* **soundcloud:** expand SoundCloud X0R to 40 patches (A-B loop, silence & preview skippers, shake controls, SoundCloud Go & feed promo filter) ([f1d6003](https://github.com/k4z3x0r/kazexor-patches/commit/f1d6003c455d284e72c3fff7f3b0deb5561bf1a3))

## [1.11.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.11.2...v1.11.3) (2026-12-06)

### 🐛 Bug Fixes

* **locket:** harden Photobooth SAF export, focus reticle DP scaling, corner-safe stamps & live Location reverse-geocode spoofing ([5492245](https://github.com/k4z3x0r/kazexor-patches/commit/5492245660816e2654050e090038ab46bec9ab04))

## [1.11.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.11.1...v1.11.2) (2026-12-06)

### 🐛 Bug Fixes

* **netflix:** hook Compose Pinot Home section filtering & AMOLED base NetflixActivity ([7041028](https://github.com/k4z3x0r/kazexor-patches/commit/70410285e709b5a2275f693048b593884fd70a79))

## [1.11.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.11.0...v1.11.1) (2026-12-06)

### 🐛 Bug Fixes

* **locket:** publish Wave 7 Morphe release bundle (88 patches) ([c1a8b43](https://github.com/k4z3x0r/kazexor-patches/commit/c1a8b4350e4cf466ef5958e910b5a7de9d8c1018))

## [1.11.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.10.0...v1.11.0) (2026-12-06)

### ✨ New Features

* **locket:** add Wave 7 Pro Studio, GPU video filters, 35-icon studio, AMOLED theme & Wrapped analytics (88 patches) ([68db07a](https://github.com/k4z3x0r/kazexor-patches/commit/68db07a12cb7a419369cb5a1c1f2f39e91568a0a))

## [1.10.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.9.0...v1.10.0) (2026-12-06)

### ✨ New Features

* **zalo:** add 8 Batch 4 anti-annoyance, search, and power-user patches ([7f74648](https://github.com/k4z3x0r/kazexor-patches/commit/7f74648a9141d5c36a2d3576b5c3ace2d0e425ac))

## [1.9.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.8.0...v1.9.0) (2026-12-06)

### ✨ New Features

* **maps:** add 6 upstream & mobile patches + ActivityResultRegistry guard (64 Maps patches) ([a75a70b](https://github.com/k4z3x0r/kazexor-patches/commit/a75a70b86cfe9a6594fb053ab10c114377d9ffd6))

## [1.8.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.7.0...v1.8.0) (2026-12-06)

### ✨ New Features

* **netflix:** add Unlock catalog languages patch & 1-tap Profile Languages shortcut (31 patches) ([cc604f4](https://github.com/k4z3x0r/kazexor-patches/commit/cc604f4e3951845ad07f519ea249c12958b94a44))

## [1.7.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.6.2...v1.7.0) (2026-12-06)

### ✨ New Features

* **zalo:** add 9 Batch 3 QoL, privacy, and declutter patches ([8f36e02](https://github.com/k4z3x0r/kazexor-patches/commit/8f36e02b2631e9dd40268a49e106ffd01ea0a86a))

## [1.6.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.6.1...v1.6.2) (2026-12-06)

### 🐛 Bug Fixes

* **netflix:** attach Netflix X0R entry bar to Compose App Settings & quick pill to My Netflix ([f4fc228](https://github.com/k4z3x0r/kazexor-patches/commit/f4fc22881cc4d1cb5241d77a2d32577aee26593a))

## [1.6.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.6.0...v1.6.1) (2026-12-06)

### 🐛 Bug Fixes

* **netflix:** clear FINAL on ancestor dispatchTouchEvent to prevent LinkageError ([e99cdb1](https://github.com/k4z3x0r/kazexor-patches/commit/e99cdb17ab15504a09e905d041e6bb0edef6dbb6))

## [1.6.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.5.4...v1.6.0) (2026-12-06)

### ✨ New Features

* **netflix:** add Wave 2 (30 patches total) — native Settings banner, AV1/HDR10/DV, Home declutter, offline surround, swipe gestures & screenshots ([a8f6267](https://github.com/k4z3x0r/kazexor-patches/commit/a8f626721eb47226ea1010fce8e2649cbce82b15))

## [1.5.4](https://github.com/k4z3x0r/kazexor-patches/compare/v1.5.3...v1.5.4) (2026-12-06)

### 🐛 Bug Fixes

* **soundcloud:** hook Media3 WifiLockManager.setStayAwake directly & record live 2026.12.03 E2E verification ([45eafb9](https://github.com/k4z3x0r/kazexor-patches/commit/45eafb905062c4459f2677b4916f34ba6775242a))

## [1.5.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.5.2...v1.5.3) (2026-12-06)

### 🐛 Bug Fixes

* **locket:** preserve PreviewView hierarchy fitter and fix live camera filters on Android 15 ([bd3f356](https://github.com/k4z3x0r/kazexor-patches/commit/bd3f3567e45ffca3cc365ae4b4f193e86f93233b))

## [1.5.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.5.1...v1.5.2) (2026-12-06)

### 🐛 Bug Fixes

* **locket:** silence FirebaseContextProvider App Check spam and guard isolated-process storage ([968e049](https://github.com/k4z3x0r/kazexor-patches/commit/968e0496cc1fbaad53251831208aab13e58d843b))

## [1.5.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.5.0...v1.5.1) (2026-12-06)

### 🐛 Bug Fixes

* **netflix:** preserve original networkSecurityConfig CAs in BypassSslPinningPatch ([da12e85](https://github.com/k4z3x0r/kazexor-patches/commit/da12e85b86cf056a01d99ffcf4e1174ecd4aa37a))

## [1.5.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.4.0...v1.5.0) (2026-12-06)

### ✨ New Features

* **chatgpt:** add 40 non-root Morphe patches, bilingual Settings hub, AMOLED studio, Statsig explorer & device coordinator ([dae8af6](https://github.com/k4z3x0r/kazexor-patches/commit/dae8af60b323c14546a69770579e3994fd823c74))
* **chatgpt:** merge 40 non-root ChatGPT patches and bilingual ChatGPT X0R extension ([#2](https://github.com/k4z3x0r/kazexor-patches/issues/2)) ([72156fd](https://github.com/k4z3x0r/kazexor-patches/commit/72156fd513a9148dc5b6096232a8b87ddc3e17f3))
* **soundcloud:** add 33 non-root SoundCloud patches, Audio Studio DSP & shared-device coordinator ([799c3ef](https://github.com/k4z3x0r/kazexor-patches/commit/799c3ef9b1787404d68c8693690265032c29847c))
* **soundcloud:** merge 33 non-root SoundCloud patches and Audio Studio DSP ([1685e9a](https://github.com/k4z3x0r/kazexor-patches/commit/1685e9a7211831e51b8e38a3d3a37024fd8d0aba))

### 🐛 Bug Fixes

* **chatgpt:** resolve FontEngine weightedMethod ART verifier merge, enforce 100% dialog FLAG_SECURE, complete GPL notices & final v1.0.3 verification ([4b014ca](https://github.com/k4z3x0r/kazexor-patches/commit/4b014ca155a31caa13cdac136221cc547ad5a3aa))

## [1.4.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.3.0...v1.4.0) (2026-12-06)

### ✨ New Features

* **maps:** add 58 non-root Google Maps 26.47.00.1022347503 patches, bilingual Hub, and verification suite ([968d40f](https://github.com/k4z3x0r/kazexor-patches/commit/968d40fb0836ad55eca36e1368824151eedc6bfb))

## [1.3.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.2.0...v1.3.0) (2026-12-06)

### ✨ New Features

* **locket:** expand Locket Widget to 80 non-root patches, Studio Pro, Android 15 and Master Pause fixes ([0f6faa4](https://github.com/k4z3x0r/kazexor-patches/commit/0f6faa4f610e5add0f8efb16bcde31866f9fe7bf))

## [1.2.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.1.0...v1.2.0) (2026-12-06)

### ✨ New Features

* **zalo:** add 8 non-root patches, Mini Chat camera fix, Settings search/reset, and live toggles ([5129dfd](https://github.com/k4z3x0r/kazexor-patches/commit/5129dfd54f018a826038dff2d33de02141df5687))

## [1.1.0](https://github.com/k4z3x0r/kazexor-patches/compare/v1.0.3...v1.1.0) (2026-12-06)

### ✨ New Features

* **netflix:** add 25 non-root Netflix 9.95.0 patches and bilingual Netflix X0R extension ([f7973fc](https://github.com/k4z3x0r/kazexor-patches/commit/f7973fc1678b34e8307a1f0c1a6b708edc0e17db))

## [1.0.3](https://github.com/k4z3x0r/kazexor-patches/compare/v1.0.2...v1.0.3) (2026-12-05)

### 🐛 Bug Fixes

* **zalo:** add Zalo app description metadata to Compatibility ([a108e28](https://github.com/k4z3x0r/kazexor-patches/commit/a108e28a6db9131c87eac81b3b2fe3b9faede085))

## [1.0.2](https://github.com/k4z3x0r/kazexor-patches/compare/v1.0.1...v1.0.2) (2026-12-05)

### 🐛 Bug Fixes

* **zalo:** exclude colon-scoped private keys from backup and guard fragment lifecycle ([ac3f965](https://github.com/k4z3x0r/kazexor-patches/commit/ac3f96536b768c61f4616e4cfc6c1b163db7e7bd))

## [1.0.1](https://github.com/k4z3x0r/kazexor-patches/compare/v1.0.0...v1.0.1) (2026-12-05)

### 🔧 Improvements

* **locket:** fast-fail App Check provider token fetches to eliminate 600-900ms stalls ([ef3ce0a](https://github.com/k4z3x0r/kazexor-patches/commit/ef3ce0a73f1157ea63002f313013c1cff145f7d6))

## 1.0.0 (2026-12-05)

### ✨ New Features

* add multi-app KazeXor Patches suite (Zalo & Locket Widget) ([efc20d2](https://github.com/k4z3x0r/kazexor-patches/commit/efc20d2cc676d002cdfe096ace9eda07d65f0579))
