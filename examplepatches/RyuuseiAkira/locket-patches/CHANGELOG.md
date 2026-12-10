## [2.0.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0...v2.0.0) (2026-12-10)

### ⚠ BREAKING CHANGES

* **patches:** consolidate Social, Share, Captions, UI, and History patches (68 -> 58)
* **patches:** consolidate Camera, Gold, and Video patches (80 -> 68)

### ✨ New Features

* **bookmarks:** alias bookmark-outline/filled to stock media3 bookmark drawables ([0e8fc7c](https://github.com/RyuuseiAkira/locket-patches/commit/0e8fc7cf343dc084c96c3622901aa511a436b7ce))
* **bookmarks:** save full captions/overlays, add VIP confirm dialog and live pill toggles ([9721d19](https://github.com/RyuuseiAkira/locket-patches/commit/9721d1921d53bd199437b16db050a0d2592414a5))
* **camera:** add Composer recipients & send guard patch ([#1](https://github.com/RyuuseiAkira/locket-patches/issues/1), [#2](https://github.com/RyuuseiAkira/locket-patches/issues/2), default OFF) ([0947f15](https://github.com/RyuuseiAkira/locket-patches/commit/0947f15e5adee77402e924c0654959568d71ecf5))
* **captions:** support no-emoji (text-only) cards in Custom Captions Studio ([237ff99](https://github.com/RyuuseiAkira/locket-patches/commit/237ff996a28bf1d54442feec3a661cc456819baf))
* **history,settings:** merge bookmark pill icon and move pill controls under Master ([5a40678](https://github.com/RyuuseiAkira/locket-patches/commit/5a406784ae42317fbd59a957944bc2c6dfcb68e3))
* **history:** add Bookmark, Bookmarks Vault, and Search in HistoryShareSheet Custom category ([8c549f6](https://github.com/RyuuseiAkira/locket-patches/commit/8c549f6946bb7e14806ca0fcb49d0f57b8fdf14a))
* **history:** add Double-Tap to Quick-React with video tap coordination ([#6](https://github.com/RyuuseiAkira/locket-patches/issues/6), default OFF) ([a8b8a54](https://github.com/RyuuseiAkira/locket-patches/commit/a8b8a54c370c9900ba2929f4dce273af2a2904f4))
* **history:** add History search, filters & Bookmarks Vault patch ([#7](https://github.com/RyuuseiAkira/locket-patches/issues/7), [#8](https://github.com/RyuuseiAkira/locket-patches/issues/8)) ([055f8a9](https://github.com/RyuuseiAkira/locket-patches/commit/055f8a936467195fdc5d3a79e3cda804ccaf09f8))
* **history:** bookmark ribbon icon, heart clipping fix, and pinch-zoom pill fade ([981cbee](https://github.com/RyuuseiAkira/locket-patches/commit/981cbee1e3abcde3b1f5b97a8c5cf37b99ddfc61))
* **history:** group custom share actions under Custom category in overflow sheet ([90a81cb](https://github.com/RyuuseiAkira/locket-patches/commit/90a81cbc45cc3c16f435dca3a9a32cc03011af39))
* **history:** merge bookmark snapshots in feed and add translucent mode indicators ([a88896b](https://github.com/RyuuseiAkira/locket-patches/commit/a88896b5935cfc3d6bc9c6d04f7150856d030362))
* **patches:** add clean DM copy, native rich group/rollcall notifications, and streak/invite QoL guards ([ccfcce0](https://github.com/RyuuseiAkira/locket-patches/commit/ccfcce0242bf749d772003d5bba3a9fd6590b2ee))
* **patches:** consolidate Camera, Gold, and Video patches (80 -> 68) ([69f493d](https://github.com/RyuuseiAkira/locket-patches/commit/69f493d2ee9415f2457f691aed6467f23e9e3c61))
* **patches:** consolidate Social, Share, Captions, UI, and History patches (68 -> 58) ([2484c22](https://github.com/RyuuseiAkira/locket-patches/commit/2484c22e713282a2f56cdf21ff4b3507d1b5383f))
* **pill:** add floating translucent quick-action pill on history moments and viewfinder ([273e633](https://github.com/RyuuseiAkira/locket-patches/commit/273e633f83f1bced6affce5f429b7648b02feafb))
* **pill:** move quick-action pill under Friends header with native vector icons and hold-to-view gestures ([12bdaeb](https://github.com/RyuuseiAkira/locket-patches/commit/12bdaeb023f35b75eee75148bf4204c53f4210c6))
* **share:** add Share to Locket (ACTION_SEND) patch with standalone drafts bridge ([#3](https://github.com/RyuuseiAkira/locket-patches/issues/3)) ([c78750b](https://github.com/RyuuseiAkira/locket-patches/commit/c78750b93334c71548794d6c52240f52c926a79b))
* **video:** move mute icon to bottom-right and match translucent overlay style ([81d2152](https://github.com/RyuuseiAkira/locket-patches/commit/81d21525133860efed5c6145e1e31e344c7402f7))

### 🔧 Improvements

* **hermes:** harden stack-top validation, stream final HBC, zero-copy string scans ([2f6aee0](https://github.com/RyuuseiAkira/locket-patches/commit/2f6aee019b2c982e87cb7b8c57ec75615f04b7a3))
* **ui,stores:** recycle bookmark thumbs, cache theme/animations, async init and search/export opts ([4f7e64c](https://github.com/RyuuseiAkira/locket-patches/commit/4f7e64ce555109ccab0cf0dd2b8130f755f887eb))

### 🐛 Bug Fixes

* **applock,ui:** prevent permission lockout, fix dialog lock bypass, extract LocketBaseSheetDialog ([ac80cac](https://github.com/RyuuseiAkira/locket-patches/commit/ac80cacfa8dc327d2b252ece8dce75e76bd444a9))
* **bookmarks:** guard nullable icon placeholder, catch gallery RuntimeException, and confine cache deletions ([af9846a](https://github.com/RyuuseiAkira/locket-patches/commit/af9846a011acdc80caafe3dbefd468e7c5b10850))
* **bookmarks:** harden file URI check, dedupe VIP push and expand tests ([39c4a25](https://github.com/RyuuseiAkira/locket-patches/commit/39c4a258a31f499a7c36b807d2242d698d010789))
* **camera:** zero all t2 orig regs, fail-closed NaN confirm guard, and prevent preset rename overwrite ([97c1d20](https://github.com/RyuuseiAkira/locket-patches/commit/97c1d206d25b94d5b187ff15427d87cd0debead2))
* **dex:** harden register/privacy/Media3/widget hooks and remove API-34 MainActivity synthesis ([410def0](https://github.com/RyuuseiAkira/locket-patches/commit/410def07118ff9a1f1665293824d8490574e807b))
* **hermes:** use exception-aware liveness in getStreakConfig and post-put PutByVal in BannerGroup ([c86b2d7](https://github.com/RyuuseiAkira/locket-patches/commit/c86b2d7fce731e898619a3d0e214eb1796594fc2))
* **history,viewfinder:** redesign and align quick-action pills ([86a7e0c](https://github.com/RyuuseiAkira/locket-patches/commit/86a7e0c1fde797977226b2b35ad9762190d7681f))
* **history:** guard bridge looper stub, test applied routes, and sync PATCHES.md ([e865962](https://github.com/RyuuseiAkira/locket-patches/commit/e865962c7dfde87959f3dd41870c5189105f1c6d))
* **history:** preserve Custom group title across overflow blur mapper ([0b2db3e](https://github.com/RyuuseiAkira/locket-patches/commit/0b2db3e5e212cb75df9564ba961425d50fc67aab))
* **history:** reload globalThis on onTouchEnd cold path and clear reactToMoment on own moments ([cf0b06d](https://github.com/RyuuseiAkira/locket-patches/commit/cf0b06d123f7f070d167f7a167f0f459e8fac090))
* **history:** route HistoryHeader pill dismiss through VolumeKeyModule bridge ([472711b](https://github.com/RyuuseiAkira/locket-patches/commit/472711bee247622ed7c74e04f435c2fd38bc3fcc))
* **history:** tighten TileGrid Custom container spacing and add overflow header key ([1d24892](https://github.com/RyuuseiAkira/locket-patches/commit/1d24892334b53a848124aec0ca3d8687b7c7d319))
* **locket:** harden iTunes track matching and guard clobbered return-void params ([1a9b3d5](https://github.com/RyuuseiAkira/locket-patches/commit/1a9b3d553abdcf4fdaa093de76d1e15881829b0c))
* **locket:** harden iTunes track matching and guard clobbered return-void params ([0cb5d01](https://github.com/RyuuseiAkira/locket-patches/commit/0cb5d01daf8e625c9ef59ec4142a8cb9b8fa5c54))
* **parser,build:** enforce ASCII hex in JSON parser, harden registry generator, add store/parser tests ([70448af](https://github.com/RyuuseiAkira/locket-patches/commit/70448af24ee73763d0a8910b4b1d5679ff908244))
* **patches:** regenerate patches-list.json with kotlin-reflect types and dedupe appendJsonString ([98d8ba6](https://github.com/RyuuseiAkira/locket-patches/commit/98d8ba60a0117797f40e4b05d253606064cefa38))
* **pill:** load HistoryCell action pill components from react-native instead of Reanimated ([c0d7c09](https://github.com/RyuuseiAkira/locket-patches/commit/c0d7c0965fe2441fefad832fee7ea01390c94021))
* **pill:** replace missing ic_gold icon and hide quick-action pills in cover mode ([8b08e84](https://github.com/RyuuseiAkira/locket-patches/commit/8b08e848ac8e9552e23bc5b302aac13ca7a1553e))
* **pill:** sync viewfinder pill invalidation on filter changes and isolate paint ([71f8954](https://github.com/RyuuseiAkira/locket-patches/commit/71f8954d4c84b863afe3e85aad143bd5b1b95271))
* **qol:** resolve final-review share lifecycle, async UI, persist race, and emoji validation ([4810778](https://github.com/RyuuseiAkira/locket-patches/commit/4810778c81e6da435fd715d6437e03172200a47f))
* **security:** enforce media SSRF allowlist and defer avatar fetch until show ([df68a76](https://github.com/RyuuseiAkira/locket-patches/commit/df68a7613cee84eee9615f09aef5c68e50bacb7b))
* **settings,camera:** wire live custom presets & cover mode, fix patch count and 100% torch ([00b0414](https://github.com/RyuuseiAkira/locket-patches/commit/00b041420b8813a9c8aefaee9de8f9eb8177dbde))
* **share:** ignore Recents relaunch and recreated-Activity ACTION_SEND replays ([e9aa875](https://github.com/RyuuseiAkira/locket-patches/commit/e9aa875d6ff900012272ef482dc5ed9f90eee38e))
* **stores:** fix compaction/import races, photos-only poster filter, extract LocketStoreIo & LocketGallerySaver ([08043c0](https://github.com/RyuuseiAkira/locket-patches/commit/08043c071249026329d129cb4a09359a5f26acc3))

## [2.0.0-dev.11](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.10...v2.0.0-dev.11) (2026-12-10)

### ✨ New Features

* **history,settings:** merge bookmark pill icon and move pill controls under Master ([5a40678](https://github.com/RyuuseiAkira/locket-patches/commit/5a406784ae42317fbd59a957944bc2c6dfcb68e3))

## [2.0.0-dev.10](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.9...v2.0.0-dev.10) (2026-12-10)

### ✨ New Features

* **bookmarks:** alias bookmark-outline/filled to stock media3 bookmark drawables ([0e8fc7c](https://github.com/RyuuseiAkira/locket-patches/commit/0e8fc7cf343dc084c96c3622901aa511a436b7ce))
* **captions:** support no-emoji (text-only) cards in Custom Captions Studio ([237ff99](https://github.com/RyuuseiAkira/locket-patches/commit/237ff996a28bf1d54442feec3a661cc456819baf))
* **history:** bookmark ribbon icon, heart clipping fix, and pinch-zoom pill fade ([981cbee](https://github.com/RyuuseiAkira/locket-patches/commit/981cbee1e3abcde3b1f5b97a8c5cf37b99ddfc61))

## [2.0.0-dev.9](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.8...v2.0.0-dev.9) (2026-12-10)

### 🔧 Improvements

* **hermes:** harden stack-top validation, stream final HBC, zero-copy string scans ([2f6aee0](https://github.com/RyuuseiAkira/locket-patches/commit/2f6aee019b2c982e87cb7b8c57ec75615f04b7a3))
* **ui,stores:** recycle bookmark thumbs, cache theme/animations, async init and search/export opts ([4f7e64c](https://github.com/RyuuseiAkira/locket-patches/commit/4f7e64ce555109ccab0cf0dd2b8130f755f887eb))

### 🐛 Bug Fixes

* **applock,ui:** prevent permission lockout, fix dialog lock bypass, extract LocketBaseSheetDialog ([ac80cac](https://github.com/RyuuseiAkira/locket-patches/commit/ac80cacfa8dc327d2b252ece8dce75e76bd444a9))
* **dex:** harden register/privacy/Media3/widget hooks and remove API-34 MainActivity synthesis ([410def0](https://github.com/RyuuseiAkira/locket-patches/commit/410def07118ff9a1f1665293824d8490574e807b))
* **parser,build:** enforce ASCII hex in JSON parser, harden registry generator, add store/parser tests ([70448af](https://github.com/RyuuseiAkira/locket-patches/commit/70448af24ee73763d0a8910b4b1d5679ff908244))
* **security:** enforce media SSRF allowlist and defer avatar fetch until show ([df68a76](https://github.com/RyuuseiAkira/locket-patches/commit/df68a7613cee84eee9615f09aef5c68e50bacb7b))
* **settings,camera:** wire live custom presets & cover mode, fix patch count and 100% torch ([00b0414](https://github.com/RyuuseiAkira/locket-patches/commit/00b041420b8813a9c8aefaee9de8f9eb8177dbde))
* **stores:** fix compaction/import races, photos-only poster filter, extract LocketStoreIo & LocketGallerySaver ([08043c0](https://github.com/RyuuseiAkira/locket-patches/commit/08043c071249026329d129cb4a09359a5f26acc3))

## [2.0.0-dev.8](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.7...v2.0.0-dev.8) (2026-12-10)

### 🐛 Bug Fixes

* **history,viewfinder:** redesign and align quick-action pills ([86a7e0c](https://github.com/RyuuseiAkira/locket-patches/commit/86a7e0c1fde797977226b2b35ad9762190d7681f))

## [2.0.0-dev.7](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.6...v2.0.0-dev.7) (2026-12-10)

### 🐛 Bug Fixes

* **pill:** replace missing ic_gold icon and hide quick-action pills in cover mode ([8b08e84](https://github.com/RyuuseiAkira/locket-patches/commit/8b08e848ac8e9552e23bc5b302aac13ca7a1553e))

## [2.0.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.5...v2.0.0-dev.6) (2026-12-09)

### ✨ New Features

* **pill:** move quick-action pill under Friends header with native vector icons and hold-to-view gestures ([12bdaeb](https://github.com/RyuuseiAkira/locket-patches/commit/12bdaeb023f35b75eee75148bf4204c53f4210c6))

## [2.0.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.4...v2.0.0-dev.5) (2026-12-09)

### 🐛 Bug Fixes

* **pill:** load HistoryCell action pill components from react-native instead of Reanimated ([c0d7c09](https://github.com/RyuuseiAkira/locket-patches/commit/c0d7c0965fe2441fefad832fee7ea01390c94021))

## [2.0.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.3...v2.0.0-dev.4) (2026-12-09)

### ✨ New Features

* **bookmarks:** save full captions/overlays, add VIP confirm dialog and live pill toggles ([9721d19](https://github.com/RyuuseiAkira/locket-patches/commit/9721d1921d53bd199437b16db050a0d2592414a5))
* **history:** merge bookmark snapshots in feed and add translucent mode indicators ([a88896b](https://github.com/RyuuseiAkira/locket-patches/commit/a88896b5935cfc3d6bc9c6d04f7150856d030362))
* **pill:** add floating translucent quick-action pill on history moments and viewfinder ([273e633](https://github.com/RyuuseiAkira/locket-patches/commit/273e633f83f1bced6affce5f429b7648b02feafb))
* **video:** move mute icon to bottom-right and match translucent overlay style ([81d2152](https://github.com/RyuuseiAkira/locket-patches/commit/81d21525133860efed5c6145e1e31e344c7402f7))

### 🐛 Bug Fixes

* **bookmarks:** harden file URI check, dedupe VIP push and expand tests ([39c4a25](https://github.com/RyuuseiAkira/locket-patches/commit/39c4a258a31f499a7c36b807d2242d698d010789))
* **history:** route HistoryHeader pill dismiss through VolumeKeyModule bridge ([472711b](https://github.com/RyuuseiAkira/locket-patches/commit/472711bee247622ed7c74e04f435c2fd38bc3fcc))
* **locket:** harden iTunes track matching and guard clobbered return-void params ([1a9b3d5](https://github.com/RyuuseiAkira/locket-patches/commit/1a9b3d553abdcf4fdaa093de76d1e15881829b0c))
* **locket:** harden iTunes track matching and guard clobbered return-void params ([0cb5d01](https://github.com/RyuuseiAkira/locket-patches/commit/0cb5d01daf8e625c9ef59ec4142a8cb9b8fa5c54))
* **pill:** sync viewfinder pill invalidation on filter changes and isolate paint ([71f8954](https://github.com/RyuuseiAkira/locket-patches/commit/71f8954d4c84b863afe3e85aad143bd5b1b95271))

## [2.0.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.2...v2.0.0-dev.3) (2026-12-09)

### ✨ New Features

* **history:** add Bookmark, Bookmarks Vault, and Search in HistoryShareSheet Custom category ([8c549f6](https://github.com/RyuuseiAkira/locket-patches/commit/8c549f6946bb7e14806ca0fcb49d0f57b8fdf14a))
* **history:** group custom share actions under Custom category in overflow sheet ([90a81cb](https://github.com/RyuuseiAkira/locket-patches/commit/90a81cbc45cc3c16f435dca3a9a32cc03011af39))

### 🐛 Bug Fixes

* **history:** guard bridge looper stub, test applied routes, and sync PATCHES.md ([e865962](https://github.com/RyuuseiAkira/locket-patches/commit/e865962c7dfde87959f3dd41870c5189105f1c6d))
* **history:** preserve Custom group title across overflow blur mapper ([0b2db3e](https://github.com/RyuuseiAkira/locket-patches/commit/0b2db3e5e212cb75df9564ba961425d50fc67aab))
* **history:** tighten TileGrid Custom container spacing and add overflow header key ([1d24892](https://github.com/RyuuseiAkira/locket-patches/commit/1d24892334b53a848124aec0ca3d8687b7c7d319))

## [2.0.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v2.0.0-dev.1...v2.0.0-dev.2) (2026-12-09)

### ✨ New Features

* **camera:** add Composer recipients & send guard patch ([#1](https://github.com/RyuuseiAkira/locket-patches/issues/1), [#2](https://github.com/RyuuseiAkira/locket-patches/issues/2), default OFF) ([0947f15](https://github.com/RyuuseiAkira/locket-patches/commit/0947f15e5adee77402e924c0654959568d71ecf5))
* **history:** add Double-Tap to Quick-React with video tap coordination ([#6](https://github.com/RyuuseiAkira/locket-patches/issues/6), default OFF) ([a8b8a54](https://github.com/RyuuseiAkira/locket-patches/commit/a8b8a54c370c9900ba2929f4dce273af2a2904f4))
* **history:** add History search, filters & Bookmarks Vault patch ([#7](https://github.com/RyuuseiAkira/locket-patches/issues/7), [#8](https://github.com/RyuuseiAkira/locket-patches/issues/8)) ([055f8a9](https://github.com/RyuuseiAkira/locket-patches/commit/055f8a936467195fdc5d3a79e3cda804ccaf09f8))
* **patches:** add clean DM copy, native rich group/rollcall notifications, and streak/invite QoL guards ([ccfcce0](https://github.com/RyuuseiAkira/locket-patches/commit/ccfcce0242bf749d772003d5bba3a9fd6590b2ee))
* **share:** add Share to Locket (ACTION_SEND) patch with standalone drafts bridge ([#3](https://github.com/RyuuseiAkira/locket-patches/issues/3)) ([c78750b](https://github.com/RyuuseiAkira/locket-patches/commit/c78750b93334c71548794d6c52240f52c926a79b))

### 🐛 Bug Fixes

* **bookmarks:** guard nullable icon placeholder, catch gallery RuntimeException, and confine cache deletions ([af9846a](https://github.com/RyuuseiAkira/locket-patches/commit/af9846a011acdc80caafe3dbefd468e7c5b10850))
* **camera:** zero all t2 orig regs, fail-closed NaN confirm guard, and prevent preset rename overwrite ([97c1d20](https://github.com/RyuuseiAkira/locket-patches/commit/97c1d206d25b94d5b187ff15427d87cd0debead2))
* **hermes:** use exception-aware liveness in getStreakConfig and post-put PutByVal in BannerGroup ([c86b2d7](https://github.com/RyuuseiAkira/locket-patches/commit/c86b2d7fce731e898619a3d0e214eb1796594fc2))
* **history:** reload globalThis on onTouchEnd cold path and clear reactToMoment on own moments ([cf0b06d](https://github.com/RyuuseiAkira/locket-patches/commit/cf0b06d123f7f070d167f7a167f0f459e8fac090))
* **patches:** regenerate patches-list.json with kotlin-reflect types and dedupe appendJsonString ([98d8ba6](https://github.com/RyuuseiAkira/locket-patches/commit/98d8ba60a0117797f40e4b05d253606064cefa38))
* **qol:** resolve final-review share lifecycle, async UI, persist race, and emoji validation ([4810778](https://github.com/RyuuseiAkira/locket-patches/commit/4810778c81e6da435fd715d6437e03172200a47f))
* **share:** ignore Recents relaunch and recreated-Activity ACTION_SEND replays ([e9aa875](https://github.com/RyuuseiAkira/locket-patches/commit/e9aa875d6ff900012272ef482dc5ed9f90eee38e))

## [2.0.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0...v2.0.0-dev.1) (2026-12-09)

### ⚠ BREAKING CHANGES

* **patches:** consolidate Social, Share, Captions, UI, and History patches (68 -> 58)
* **patches:** consolidate Camera, Gold, and Video patches (80 -> 68)

### ✨ New Features

* **patches:** consolidate Camera, Gold, and Video patches (80 -> 68) ([69f493d](https://github.com/RyuuseiAkira/locket-patches/commit/69f493d2ee9415f2457f691aed6467f23e9e3c61))
* **patches:** consolidate Social, Share, Captions, UI, and History patches (68 -> 58) ([2484c22](https://github.com/RyuuseiAkira/locket-patches/commit/2484c22e713282a2f56cdf21ff4b3507d1b5383f))

## [1.6.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0...v1.6.0) (2026-12-08)

### ⚠ BREAKING CHANGES

* **locket:** fix project-wide review bugs and consolidate overlapping patches

### refactor

* **locket:** fix project-wide review bugs and consolidate overlapping patches ([6206cff](https://github.com/RyuuseiAkira/locket-patches/commit/6206cff4c53f7cc8b3ac1d07bafa2eb89db52055))

### ✨ New Features

* **cover-screen,settings:** crescent stacked avatars, post-capture draft pill, swipe-down top bar & author spotlight credits ([087a533](https://github.com/RyuuseiAkira/locket-patches/commit/087a533f56c39e21c9e0496fabc62302775305a8))
* **locket:** add Cover screen & Z Flip layout patch ([#87](https://github.com/RyuuseiAkira/locket-patches/issues/87)) ([4576358](https://github.com/RyuuseiAkira/locket-patches/commit/4576358b130b44bb5e3008657c0c3957fbcf56e6))
* **locket:** add live Now Playing sync, weather SWR, widget privacy blur, and history search ([23d3751](https://github.com/RyuuseiAkira/locket-patches/commit/23d3751b03e6635e9f5cb829b9ae6cba6605b34d))
* **locket:** add Moment drafts patch with post-capture DRAFT button, preview badge & Saved Drafts sheet ([a877315](https://github.com/RyuuseiAkira/locket-patches/commit/a877315e119ba30232a00bad616dde331c5765cd))
* **locket:** add Tier 1 & Tier 2 patches (10 new, 2 upgrades; 85 total) ([6a9b94b](https://github.com/RyuuseiAkira/locket-patches/commit/6a9b94b520c3ae30d60389c1f14335d59ce40e6c))
* **locket:** harden Media3 video transcoding for 10 MiB limit with adaptive resolution, overshoot retry & 120s recording ([d5da5d0](https://github.com/RyuuseiAkira/locket-patches/commit/d5da5d05be94e48a67fe93c42da226a5d5204c80))
* **locket:** implement Wave A — Keep reaction animations, History Speed Boost V2 & Unlock Groups/Rollcall/Birthday ([65eb278](https://github.com/RyuuseiAkira/locket-patches/commit/65eb278adf2c11a26aab525c09a0a0a994632fe0))
* **locket:** upgrade Custom Caption Studio with HSV color picker and live overlay hot-reload ([9180a96](https://github.com/RyuuseiAkira/locket-patches/commit/9180a964a4af6b5edc9210c24bdf0aa42ae27c9d))

### 🐛 Bug Fixes

* **camera:** match collapsed viewfinder drawer fill to native Flash/Zoom BLACK20 ([759fdb3](https://github.com/RyuuseiAkira/locket-patches/commit/759fdb38cbf31aa412c1701798696c679394692c))
* **ci:** use testDebugUnitTest for :extensions:extension under AGP 9 ([a06ba72](https://github.com/RyuuseiAkira/locket-patches/commit/a06ba72c7d8930fa4df7c5f673250455e13135bb))
* **cover-screen,drafts,settings:** dismiss cover top bar on horizontal swipe, deduplicate drafts config check, and clean up credits UI ([22b896f](https://github.com/RyuuseiAkira/locket-patches/commit/22b896fd381c0309757a2e07c704fc59c86e148b))
* **cover-screen:** stack ActivityPill avatars vertically at 1.0x with 90-degree crescent cutout ([7b8caaa](https://github.com/RyuuseiAkira/locket-patches/commit/7b8caaaa8e8f3983f983bd5c9c10a8bfe143a486))
* **layout:** move cover-screen History reaction and activity bar to vertical right rail ([52d1503](https://github.com/RyuuseiAkira/locket-patches/commit/52d15032de36f9461e6ebcfda2196b65be7154dc))
* **layout:** optimize cover-screen History photo, caption, metadata, and reaction bar ([e184047](https://github.com/RyuuseiAkira/locket-patches/commit/e18404706fda6ae303aa85f6ada733b5670aeeab))
* **layout:** polish Z Flip cover History reaction rail, stacked avatars, and live fold/unfold remount ([19de950](https://github.com/RyuuseiAkira/locket-patches/commit/19de9508b1152891642e3e70581b27f241d85d57))
* **locket:** bound cover shutter vertically and add compact nav headroom ([497d168](https://github.com/RyuuseiAkira/locket-patches/commit/497d168758b8d766285595be1580e8186a0872aa))
* **locket:** enlarge cover shutter/send buttons and polish cover screen UX ([f316264](https://github.com/RyuuseiAkira/locket-patches/commit/f3162645890d6185f94cf90833e629cd1ab991df))
* **locket:** fix HistorySpeedBoost 0-local hook, Muted Friends clipped toggles & add 1.247.2 minSdk=27 ([1ef0e37](https://github.com/RyuuseiAkira/locket-patches/commit/1ef0e3709d23c435f325ef41302e4e22392ccfb3))
* **locket:** GUI overhaul (F1-F10) and full-codebase security, HBC & DEX hardening ([ac17954](https://github.com/RyuuseiAkira/locket-patches/commit/ac17954438338757550fc058b55279d039197646))
* **locket:** harden CoverScreenRewriter and address code review findings ([ca15745](https://github.com/RyuuseiAkira/locket-patches/commit/ca15745c2b228525adc494cb1676d2b368130664))
* **locket:** hide cover top bar, expand viewfinder, and fix live unfold layout ([15608c8](https://github.com/RyuuseiAkira/locket-patches/commit/15608c82249b0a05ef49c42b006d41b80341f889))
* **locket:** remove unreleased LiveReloadCaptionOverlays references from HbcMutations ([abdfbd7](https://github.com/RyuuseiAkira/locket-patches/commit/abdfbd775c123c59fdafba42dec071223f3c99a5))
* **locket:** rename Camera roll home preview to Force camera roll home preview ([15ca895](https://github.com/RyuuseiAkira/locket-patches/commit/15ca8951cfb0806deee23e2e5490aceea22adf53))
* **locket:** scope CopyTextPatch away from interactive OverlayItem caption pills ([9bc355c](https://github.com/RyuuseiAkira/locket-patches/commit/9bc355c5529594bb303c2b7e97e818644657d5bc))
* **widget:** use square monochrome heart icon for Quick Settings tiles ([5c8df47](https://github.com/RyuuseiAkira/locket-patches/commit/5c8df474aa2d9bcdbc4b5405698de318a1772bca))

## [1.6.0-dev.17](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.16...v1.6.0-dev.17) (2026-12-08)

### 🐛 Bug Fixes

* **cover-screen:** stack ActivityPill avatars vertically at 1.0x with 90-degree crescent cutout ([7b8caaa](https://github.com/RyuuseiAkira/locket-patches/commit/7b8caaaa8e8f3983f983bd5c9c10a8bfe143a486))

## [1.6.0-dev.16](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.15...v1.6.0-dev.16) (2026-12-08)

### 🐛 Bug Fixes

* **cover-screen,drafts,settings:** dismiss cover top bar on horizontal swipe, deduplicate drafts config check, and clean up credits UI ([22b896f](https://github.com/RyuuseiAkira/locket-patches/commit/22b896fd381c0309757a2e07c704fc59c86e148b))

## [1.6.0-dev.15](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.14...v1.6.0-dev.15) (2026-12-08)

### ✨ New Features

* **cover-screen,settings:** crescent stacked avatars, post-capture draft pill, swipe-down top bar & author spotlight credits ([087a533](https://github.com/RyuuseiAkira/locket-patches/commit/087a533f56c39e21c9e0496fabc62302775305a8))

## [1.6.0-dev.14](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.13...v1.6.0-dev.14) (2026-12-08)

### 🐛 Bug Fixes

* **layout:** polish Z Flip cover History reaction rail, stacked avatars, and live fold/unfold remount ([19de950](https://github.com/RyuuseiAkira/locket-patches/commit/19de9508b1152891642e3e70581b27f241d85d57))

## [1.6.0-dev.13](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.12...v1.6.0-dev.13) (2026-12-08)

### 🐛 Bug Fixes

* **layout:** move cover-screen History reaction and activity bar to vertical right rail ([52d1503](https://github.com/RyuuseiAkira/locket-patches/commit/52d15032de36f9461e6ebcfda2196b65be7154dc))

## [1.6.0-dev.12](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.11...v1.6.0-dev.12) (2026-12-08)

### 🐛 Bug Fixes

* **layout:** optimize cover-screen History photo, caption, metadata, and reaction bar ([e184047](https://github.com/RyuuseiAkira/locket-patches/commit/e18404706fda6ae303aa85f6ada733b5670aeeab))

## [1.6.0-dev.11](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.10...v1.6.0-dev.11) (2026-12-08)

### 🐛 Bug Fixes

* **camera:** match collapsed viewfinder drawer fill to native Flash/Zoom BLACK20 ([759fdb3](https://github.com/RyuuseiAkira/locket-patches/commit/759fdb38cbf31aa412c1701798696c679394692c))

## [1.6.0-dev.10](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.9...v1.6.0-dev.10) (2026-12-08)

### 🐛 Bug Fixes

* **widget:** use square monochrome heart icon for Quick Settings tiles ([5c8df47](https://github.com/RyuuseiAkira/locket-patches/commit/5c8df474aa2d9bcdbc4b5405698de318a1772bca))

## [1.6.0-dev.9](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.8...v1.6.0-dev.9) (2026-12-08)

### 🐛 Bug Fixes

* **ci:** use testDebugUnitTest for :extensions:extension under AGP 9 ([a06ba72](https://github.com/RyuuseiAkira/locket-patches/commit/a06ba72c7d8930fa4df7c5f673250455e13135bb))
* **locket:** GUI overhaul (F1-F10) and full-codebase security, HBC & DEX hardening ([ac17954](https://github.com/RyuuseiAkira/locket-patches/commit/ac17954438338757550fc058b55279d039197646))

## [1.6.0-dev.8](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.7...v1.6.0-dev.8) (2026-12-08)

### ⚠ BREAKING CHANGES

* **locket:** fix project-wide review bugs and consolidate overlapping patches

### refactor

* **locket:** fix project-wide review bugs and consolidate overlapping patches ([6206cff](https://github.com/RyuuseiAkira/locket-patches/commit/6206cff4c53f7cc8b3ac1d07bafa2eb89db52055))

### ✨ New Features

* **locket:** implement Wave A — Keep reaction animations, History Speed Boost V2 & Unlock Groups/Rollcall/Birthday ([65eb278](https://github.com/RyuuseiAkira/locket-patches/commit/65eb278adf2c11a26aab525c09a0a0a994632fe0))

## [1.6.0-dev.7](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.6...v1.6.0-dev.7) (2026-12-07)

### ✨ New Features

* **locket:** add live Now Playing sync, weather SWR, widget privacy blur, and history search ([23d3751](https://github.com/RyuuseiAkira/locket-patches/commit/23d3751b03e6635e9f5cb829b9ae6cba6605b34d))

### 🐛 Bug Fixes

* **locket:** bound cover shutter vertically and add compact nav headroom ([497d168](https://github.com/RyuuseiAkira/locket-patches/commit/497d168758b8d766285595be1580e8186a0872aa))
* **locket:** enlarge cover shutter/send buttons and polish cover screen UX ([f316264](https://github.com/RyuuseiAkira/locket-patches/commit/f3162645890d6185f94cf90833e629cd1ab991df))

## [1.6.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.5...v1.6.0-dev.6) (2026-12-07)

### 🐛 Bug Fixes

* **locket:** hide cover top bar, expand viewfinder, and fix live unfold layout ([15608c8](https://github.com/RyuuseiAkira/locket-patches/commit/15608c82249b0a05ef49c42b006d41b80341f889))

## [1.6.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.4...v1.6.0-dev.5) (2026-12-07)

### 🐛 Bug Fixes

* **locket:** scope CopyTextPatch away from interactive OverlayItem caption pills ([9bc355c](https://github.com/RyuuseiAkira/locket-patches/commit/9bc355c5529594bb303c2b7e97e818644657d5bc))

## [1.6.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.3...v1.6.0-dev.4) (2026-12-07)

### ✨ New Features

* **locket:** upgrade Custom Caption Studio with HSV color picker and live overlay hot-reload ([9180a96](https://github.com/RyuuseiAkira/locket-patches/commit/9180a964a4af6b5edc9210c24bdf0aa42ae27c9d))

## [1.6.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-12-07)

### ✨ New Features

* **locket:** add Cover screen & Z Flip layout patch ([#87](https://github.com/RyuuseiAkira/locket-patches/issues/87)) ([4576358](https://github.com/RyuuseiAkira/locket-patches/commit/4576358b130b44bb5e3008657c0c3957fbcf56e6))

### 🐛 Bug Fixes

* **locket:** harden CoverScreenRewriter and address code review findings ([ca15745](https://github.com/RyuuseiAkira/locket-patches/commit/ca15745c2b228525adc494cb1676d2b368130664))
* **locket:** remove unreleased LiveReloadCaptionOverlays references from HbcMutations ([abdfbd7](https://github.com/RyuuseiAkira/locket-patches/commit/abdfbd775c123c59fdafba42dec071223f3c99a5))

## [1.6.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-12-07)

### 🐛 Bug Fixes

* **locket:** fix HistorySpeedBoost 0-local hook, Muted Friends clipped toggles & add 1.247.2 minSdk=27 ([1ef0e37](https://github.com/RyuuseiAkira/locket-patches/commit/1ef0e3709d23c435f325ef41302e4e22392ccfb3))

## [1.6.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0...v1.6.0-dev.1) (2026-12-07)

### ✨ New Features

* **locket:** add Moment drafts patch with post-capture DRAFT button, preview badge & Saved Drafts sheet ([a877315](https://github.com/RyuuseiAkira/locket-patches/commit/a877315e119ba30232a00bad616dde331c5765cd))
* **locket:** add Tier 1 & Tier 2 patches (10 new, 2 upgrades; 85 total) ([6a9b94b](https://github.com/RyuuseiAkira/locket-patches/commit/6a9b94b520c3ae30d60389c1f14335d59ce40e6c))
* **locket:** harden Media3 video transcoding for 10 MiB limit with adaptive resolution, overshoot retry & 120s recording ([d5da5d0](https://github.com/RyuuseiAkira/locket-patches/commit/d5da5d05be94e48a67fe93c42da226a5d5204c80))

### 🐛 Bug Fixes

* **locket:** rename Camera roll home preview to Force camera roll home preview ([15ca895](https://github.com/RyuuseiAkira/locket-patches/commit/15ca8951cfb0806deee23e2e5490aceea22adf53))

## [1.5.0-dev.15](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.14...v1.5.0-dev.15) (2026-12-07)

### ✨ New Features

* **locket:** add Tier 1 & Tier 2 patches (10 new, 2 upgrades; 85 total) ([6a9b94b](https://github.com/RyuuseiAkira/locket-patches/commit/6a9b94b520c3ae30d60389c1f14335d59ce40e6c))

### 🐛 Bug Fixes

* **locket:** rename Camera roll home preview to Force camera roll home preview ([15ca895](https://github.com/RyuuseiAkira/locket-patches/commit/15ca8951cfb0806deee23e2e5490aceea22adf53))

## [1.5.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0...v1.5.0) (2026-12-07)

### ✨ New Features

* Add Wave-5 Stage 1 patches, settings backup/restore, and audit fixes ([ffcbeda](https://github.com/RyuuseiAkira/locket-patches/commit/ffcbeda72c0150311875c81ddca129eb0bde37fc))
* **camera:** add Always-on flash (hold icon) patch ([a34974e](https://github.com/RyuuseiAkira/locket-patches/commit/a34974e8f08c9488f126197842ec716d4f0b7276))
* **locket:** add 5 community patches (keep deleted Lockets, holiday captions, music caption, gold colour, custom font) ([b211fc6](https://github.com/RyuuseiAkira/locket-patches/commit/b211fc6876ece2e1fd4e6b6f697558ee68fccf2b))
* **locket:** expand to 82 non-root patches, unmuted video playback, live mic toggle, creative studios & post-review hardening ([28a3212](https://github.com/RyuuseiAkira/locket-patches/commit/28a3212da13c8927a8bec7304545a59915991634))
* **locket:** merge patches to 75, fix Fabric video mute, front-flash boost, Deleted badge, Akira Patches UI & Captions picker shortcuts ([8c581a7](https://github.com/RyuuseiAkira/locket-patches/commit/8c581a711f01e196b578a0315b291196201bbc2a)), closes [fn#38400](https://github.com/RyuuseiAkira/fn/issues/38400) [fn#51707](https://github.com/RyuuseiAkira/fn/issues/51707) [fn#52236](https://github.com/RyuuseiAkira/fn/issues/52236) [fn#33298](https://github.com/RyuuseiAkira/fn/issues/33298) [fn#33307](https://github.com/RyuuseiAkira/fn/issues/33307) [fn#55354](https://github.com/RyuuseiAkira/fn/issues/55354)
* **locket:** streamline to 79 patches, fix video audio & silent mute icon, unify Ghost/No-Crop/Bulk/Overlays, reorganize Settings UI & harden post-review ([7f0d19f](https://github.com/RyuuseiAkira/locket-patches/commit/7f0d19f162b15c2f2870408fbf7ebb3cd83b32d7))
* **settings:** add credits section with GitHub and Discord links ([1da4178](https://github.com/RyuuseiAkira/locket-patches/commit/1da4178e41fe0631b0b703cc6632f3537865e693))
* **video,camera:** mute uploaded videos, add play/pause badge, and hide drawer on selected media ([8fa3554](https://github.com/RyuuseiAkira/locket-patches/commit/8fa35541d938b6985adf53b8c1f8d3db49b9dd22))
* **wave5-stage2:** add local friend mute, notif mute, bulk save, chat export, and video playback control ([09f7ad7](https://github.com/RyuuseiAkira/locket-patches/commit/09f7ad77635ccb316c69b3ebcbfd094d69619b00))

### 🐛 Bug Fixes

* **app-lock,camera:** fix lock shield layout width and preserve front-camera register for flash ([33d884d](https://github.com/RyuuseiAkira/locket-patches/commit/33d884d0b927aca06e04efa1486f83fbb585502d))
* **backup:** initialize content view before WindowInsetsController in LocketBackupDialog ([8fd4315](https://github.com/RyuuseiAkira/locket-patches/commit/8fd43153d327adde47d79257671fd63b9c3df6b1))
* **camera:** fix selfie screen-flash warm-up timing and stuck max brightness ([a520e00](https://github.com/RyuuseiAkira/locket-patches/commit/a520e00b22974b68ea5919723439e6de95306347))
* **locket:** harden all 79 patches across Hermes HBC v96, Java runtime/UI, DEX hooks & CI ([cf912d1](https://github.com/RyuuseiAkira/locket-patches/commit/cf912d1dc9c8cb1240ccc6ffee5b07600cf81779))
* **locket:** preserve branch labels on RNFB getAllValuesForApp hooks & add live ON/OFF toggles to Spoofer dialog ([ee5b2ef](https://github.com/RyuuseiAkira/locket-patches/commit/ee5b2ef4c9dc65dddaf522e8e5b55f7a43e2e919))
* **video:** use audio-aware sub-5 MiB bitrate budget and log transcoded output size ([c4d1b62](https://github.com/RyuuseiAkira/locket-patches/commit/c4d1b624456b07328acbdc1ce55c4e99e4744247))

## [1.5.0-dev.14](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.13...v1.5.0-dev.14) (2026-12-07)

### 🐛 Bug Fixes

* **locket:** preserve branch labels on RNFB getAllValuesForApp hooks & add live ON/OFF toggles to Spoofer dialog ([ee5b2ef](https://github.com/RyuuseiAkira/locket-patches/commit/ee5b2ef4c9dc65dddaf522e8e5b55f7a43e2e919))

## [1.5.0-dev.13](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.12...v1.5.0-dev.13) (2026-12-06)

### ✨ New Features

* **locket:** merge patches to 75, fix Fabric video mute, front-flash boost, Deleted badge, Akira Patches UI & Captions picker shortcuts ([8c581a7](https://github.com/RyuuseiAkira/locket-patches/commit/8c581a711f01e196b578a0315b291196201bbc2a)), closes [fn#38400](https://github.com/RyuuseiAkira/fn/issues/38400) [fn#51707](https://github.com/RyuuseiAkira/fn/issues/51707) [fn#52236](https://github.com/RyuuseiAkira/fn/issues/52236) [fn#33298](https://github.com/RyuuseiAkira/fn/issues/33298) [fn#33307](https://github.com/RyuuseiAkira/fn/issues/33307) [fn#55354](https://github.com/RyuuseiAkira/fn/issues/55354)

## [1.5.0-dev.12](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.11...v1.5.0-dev.12) (2026-12-06)

### 🐛 Bug Fixes

* **locket:** harden all 79 patches across Hermes HBC v96, Java runtime/UI, DEX hooks & CI ([cf912d1](https://github.com/RyuuseiAkira/locket-patches/commit/cf912d1dc9c8cb1240ccc6ffee5b07600cf81779))

## [1.5.0-dev.11](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.10...v1.5.0-dev.11) (2026-12-06)

### ✨ New Features

* **locket:** add 5 community patches (keep deleted Lockets, holiday captions, music caption, gold colour, custom font) ([b211fc6](https://github.com/RyuuseiAkira/locket-patches/commit/b211fc6876ece2e1fd4e6b6f697558ee68fccf2b))
* **locket:** streamline to 79 patches, fix video audio & silent mute icon, unify Ghost/No-Crop/Bulk/Overlays, reorganize Settings UI & harden post-review ([7f0d19f](https://github.com/RyuuseiAkira/locket-patches/commit/7f0d19f162b15c2f2870408fbf7ebb3cd83b32d7))

## [1.5.0-dev.11](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.10...v1.5.0-dev.11) (2026-12-06)

### ✨ New Features

* **locket:** add 5 community patches (keep deleted Lockets, holiday captions, music caption, gold colour, custom font) ([b211fc6](https://github.com/RyuuseiAkira/locket-patches/commit/b211fc6876ece2e1fd4e6b6f697558ee68fccf2b))

## [1.5.0-dev.10](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.9...v1.5.0-dev.10) (2026-12-06)

### ✨ New Features

* **locket:** expand to 82 non-root patches, unmuted video playback, live mic toggle, creative studios & post-review hardening ([28a3212](https://github.com/RyuuseiAkira/locket-patches/commit/28a3212da13c8927a8bec7304545a59915991634))

## [1.5.0-dev.9](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.8...v1.5.0-dev.9) (2026-12-06)

### 🐛 Bug Fixes

* **backup:** initialize content view before WindowInsetsController in LocketBackupDialog ([8fd4315](https://github.com/RyuuseiAkira/locket-patches/commit/8fd43153d327adde47d79257671fd63b9c3df6b1))

## [1.5.0-dev.8](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.7...v1.5.0-dev.8) (2026-12-06)

### ✨ New Features

* **video,camera:** mute uploaded videos, add play/pause badge, and hide drawer on selected media ([8fa3554](https://github.com/RyuuseiAkira/locket-patches/commit/8fa35541d938b6985adf53b8c1f8d3db49b9dd22))

## [1.5.0-dev.7](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.6...v1.5.0-dev.7) (2026-12-06)

### 🐛 Bug Fixes

* **video:** use audio-aware sub-5 MiB bitrate budget and log transcoded output size ([c4d1b62](https://github.com/RyuuseiAkira/locket-patches/commit/c4d1b624456b07328acbdc1ce55c4e99e4744247))

## [1.5.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.5...v1.5.0-dev.6) (2026-12-05)

### ✨ New Features

* **wave5-stage2:** add local friend mute, notif mute, bulk save, chat export, and video playback control ([09f7ad7](https://github.com/RyuuseiAkira/locket-patches/commit/09f7ad77635ccb316c69b3ebcbfd094d69619b00))

## [1.5.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.4...v1.5.0-dev.5) (2026-12-05)

### 🐛 Bug Fixes

* **camera:** fix selfie screen-flash warm-up timing and stuck max brightness ([a520e00](https://github.com/RyuuseiAkira/locket-patches/commit/a520e00b22974b68ea5919723439e6de95306347))

## [1.5.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-12-05)

### ✨ New Features

* **camera:** add Always-on flash (hold icon) patch ([a34974e](https://github.com/RyuuseiAkira/locket-patches/commit/a34974e8f08c9488f126197842ec716d4f0b7276))

## [1.5.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-12-05)

### 🐛 Bug Fixes

* **app-lock,camera:** fix lock shield layout width and preserve front-camera register for flash ([33d884d](https://github.com/RyuuseiAkira/locket-patches/commit/33d884d0b927aca06e04efa1486f83fbb585502d))

## [1.5.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-12-05)

### ✨ New Features

* Add Wave-5 Stage 1 patches, settings backup/restore, and audit fixes ([ffcbeda](https://github.com/RyuuseiAkira/locket-patches/commit/ffcbeda72c0150311875c81ddca129eb0bde37fc))

## [1.5.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0...v1.5.0-dev.1) (2026-12-05)

### ✨ New Features

* **settings:** add credits section with GitHub and Discord links ([1da4178](https://github.com/RyuuseiAkira/locket-patches/commit/1da4178e41fe0631b0b703cc6632f3537865e693))

## [1.4.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0...v1.4.0) (2026-12-05)

### ✨ New Features

* add Wave-4 Phase 2 (anti-unsend, copy captions, avatar save, volume zoom & self-timer) ([809be9c](https://github.com/RyuuseiAkira/locket-patches/commit/809be9c915f803900a09bfc20ce57b736a6a2116))
* **camera:** add viewfinder self-timer icon and hide/show viewfinder icon toggles ([017638a](https://github.com/RyuuseiAkira/locket-patches/commit/017638ae15b3f958f0e1a10110e6f80be95a7486))
* **camera:** anchor collapsible viewfinder drawer at bottom-right and expand upward ([ce80cae](https://github.com/RyuuseiAkira/locket-patches/commit/ce80cae9f1d37a55a606eabc5a6b677564691cf2))
* **camera:** support self-timer in video mode with synchronized native countdown ([ee10381](https://github.com/RyuuseiAkira/locket-patches/commit/ee10381ead45e5fc0b82119587f208bab1443f58))
* custom zoom tap stop lists and viewfinder quick grid toggle button ([2c00d99](https://github.com/RyuuseiAkira/locket-patches/commit/2c00d99f706be52e4d58587e2184f042d8ce6278))
* **privacy:** add manual mark-as-read and mark-as-viewed eye icons for ghost mode ([8f77bb6](https://github.com/RyuuseiAkira/locket-patches/commit/8f77bb6c90586fc712cd05f550c13e6dd4e9b85e))
* **privacy:** add persistent 1-on-1 anti-unsend vault and auto-delete interval ([1e014b4](https://github.com/RyuuseiAkira/locket-patches/commit/1e014b401f37eb749f56126601428a7b9d29943c))
* **settings,camera:** add custom self-timer duration and settings search bar ([a53c0c3](https://github.com/RyuuseiAkira/locket-patches/commit/a53c0c333e7406c685e973fc0a14624e15d1a013))
* wave-4 phase 1 (grid, zoom stops, exact timestamps, RC explorer, widget interval) ([913bf15](https://github.com/RyuuseiAkira/locket-patches/commit/913bf15a99557c4bf2292d10aa322f378e650622))
* wave-4 phase 3 (AMOLED black, streak & nudge silencer, force-silent shutter, widget stealth open) ([9156762](https://github.com/RyuuseiAkira/locket-patches/commit/91567628af6c6adca7683e888e4b4d22db0fb4ea))

### 🐛 Bug Fixes

* **avatar:** use passive View onTouchStart so avatar taps open Settings ([03429d0](https://github.com/RyuuseiAkira/locket-patches/commit/03429d065e825fa0938732d7fdaed28fe017850a))
* **camera:** fix volume zoom jump target and unify viewfinder icons into collapsible '<' drawer ([5ab2adf](https://github.com/RyuuseiAkira/locket-patches/commit/5ab2adfc085d80f3747cd8858faa845158c14dee))
* **hermes:** bind bridge callbacks via Function.prototype.apply to drop SyntheticEvent arg ([4a5c464](https://github.com/RyuuseiAkira/locket-patches/commit/4a5c46470f777e23bd7c1a941e9851d740dc6d48))
* **test:** update ExtensionSyncTest for 24 options and fail loudly when repo root missing ([a114a5c](https://github.com/RyuuseiAkira/locket-patches/commit/a114a5c4ed5173f8bd2030caf07e0e7ce77c03b1))
* use Morphe MutableClass in DexHookEngine and align junit-platform to 1.14.5 ([bba903a](https://github.com/RyuuseiAkira/locket-patches/commit/bba903ae87da2b6c30e19633ebe7c72df22940c1))

## [1.4.0-dev.13](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.12...v1.4.0-dev.13) (2026-12-05)

### ✨ New Features

* **settings,camera:** add custom self-timer duration and settings search bar ([a53c0c3](https://github.com/RyuuseiAkira/locket-patches/commit/a53c0c333e7406c685e973fc0a14624e15d1a013))

## [1.4.0-dev.12](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.11...v1.4.0-dev.12) (2026-12-05)

### ✨ New Features

* **privacy:** add persistent 1-on-1 anti-unsend vault and auto-delete interval ([1e014b4](https://github.com/RyuuseiAkira/locket-patches/commit/1e014b401f37eb749f56126601428a7b9d29943c))

## [1.4.0-dev.11](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.10...v1.4.0-dev.11) (2026-12-05)

### ✨ New Features

* **privacy:** add manual mark-as-read and mark-as-viewed eye icons for ghost mode ([8f77bb6](https://github.com/RyuuseiAkira/locket-patches/commit/8f77bb6c90586fc712cd05f550c13e6dd4e9b85e))

## [1.4.0-dev.10](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.9...v1.4.0-dev.10) (2026-12-05)

### ✨ New Features

* **camera:** support self-timer in video mode with synchronized native countdown ([ee10381](https://github.com/RyuuseiAkira/locket-patches/commit/ee10381ead45e5fc0b82119587f208bab1443f58))

## [1.4.0-dev.9](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.8...v1.4.0-dev.9) (2026-12-05)

### ✨ New Features

* wave-4 phase 3 (AMOLED black, streak & nudge silencer, force-silent shutter, widget stealth open) ([9156762](https://github.com/RyuuseiAkira/locket-patches/commit/91567628af6c6adca7683e888e4b4d22db0fb4ea))

## [1.4.0-dev.8](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.7...v1.4.0-dev.8) (2026-12-05)

### ✨ New Features

* **camera:** anchor collapsible viewfinder drawer at bottom-right and expand upward ([ce80cae](https://github.com/RyuuseiAkira/locket-patches/commit/ce80cae9f1d37a55a606eabc5a6b677564691cf2))

## [1.4.0-dev.7](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.6...v1.4.0-dev.7) (2026-12-05)

### 🐛 Bug Fixes

* **camera:** fix volume zoom jump target and unify viewfinder icons into collapsible '<' drawer ([5ab2adf](https://github.com/RyuuseiAkira/locket-patches/commit/5ab2adfc085d80f3747cd8858faa845158c14dee))

## [1.4.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.5...v1.4.0-dev.6) (2026-12-05)

### ✨ New Features

* **camera:** add viewfinder self-timer icon and hide/show viewfinder icon toggles ([017638a](https://github.com/RyuuseiAkira/locket-patches/commit/017638ae15b3f958f0e1a10110e6f80be95a7486))

### 🐛 Bug Fixes

* **test:** update ExtensionSyncTest for 24 options and fail loudly when repo root missing ([a114a5c](https://github.com/RyuuseiAkira/locket-patches/commit/a114a5c4ed5173f8bd2030caf07e0e7ce77c03b1))

## [1.4.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.4...v1.4.0-dev.5) (2026-12-05)

### 🐛 Bug Fixes

* **hermes:** bind bridge callbacks via Function.prototype.apply to drop SyntheticEvent arg ([4a5c464](https://github.com/RyuuseiAkira/locket-patches/commit/4a5c46470f777e23bd7c1a941e9851d740dc6d48))

## [1.4.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.3...v1.4.0-dev.4) (2026-12-05)

### 🐛 Bug Fixes

* **avatar:** use passive View onTouchStart so avatar taps open Settings ([03429d0](https://github.com/RyuuseiAkira/locket-patches/commit/03429d065e825fa0938732d7fdaed28fe017850a))

## [1.4.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.2...v1.4.0-dev.3) (2026-12-05)

### ✨ New Features

* add Wave-4 Phase 2 (anti-unsend, copy captions, avatar save, volume zoom & self-timer) ([809be9c](https://github.com/RyuuseiAkira/locket-patches/commit/809be9c915f803900a09bfc20ce57b736a6a2116))

### 🐛 Bug Fixes

* use Morphe MutableClass in DexHookEngine and align junit-platform to 1.14.5 ([bba903a](https://github.com/RyuuseiAkira/locket-patches/commit/bba903ae87da2b6c30e19633ebe7c72df22940c1))

## [1.4.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.4.0-dev.1...v1.4.0-dev.2) (2026-12-05)

### ✨ New Features

* custom zoom tap stop lists and viewfinder quick grid toggle button ([2c00d99](https://github.com/RyuuseiAkira/locket-patches/commit/2c00d99f706be52e4d58587e2184f042d8ce6278))

## [1.4.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0...v1.4.0-dev.1) (2026-12-05)

### ✨ New Features

* wave-4 phase 1 (grid, zoom stops, exact timestamps, RC explorer, widget interval) ([913bf15](https://github.com/RyuuseiAkira/locket-patches/commit/913bf15a99557c4bf2292d10aa322f378e650622))

## [1.3.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0...v1.3.0) (2026-12-04)

### ✨ New Features

* Add QR code & scanner, Catch Up deck, Custom quick reactions, Account export & copy link, and History caption uncap ([84ec4de](https://github.com/RyuuseiAkira/locket-patches/commit/84ec4de3e134d876aa0643ac09bf405f6ec4299b))
* **logging:** add live Off/Standard/Detailed diagnostic logging modes and Morphe default ([7e53a55](https://github.com/RyuuseiAkira/locket-patches/commit/7e53a554d0caded2e92184cf9cec1a5eb78ea1aa))
* **settings:** expose all 13 Morphe patch options as runtime in-app settings ([f000307](https://github.com/RyuuseiAkira/locket-patches/commit/f00030799685e2426e91499c9ef9802d5d5f1efc))
* **ui:** collapse settings sub-options into recessed trays and polish option picker ([9a12744](https://github.com/RyuuseiAkira/locket-patches/commit/9a12744c195e0f1cc9f16cc144eb18e42a1277c9))
* Wave-3 camera/media patches (video passthrough, smooth render, double-shutter guard) & upgrades (Crashlytics/Sessions, adaptive bitrate, toggleable back camera) ([eef55f8](https://github.com/RyuuseiAkira/locket-patches/commit/eef55f8a4bceafe0d8c64187a379a7284b219456))

### 🐛 Bug Fixes

* Aggregate Hermes mutation failures, commit settings before restart, and enforce quick-reaction frame size ([d78033e](https://github.com/RyuuseiAkira/locket-patches/commit/d78033e02fcf1baa93341f8be903f43477d26bf6))
* **catch-up:** hook native widget gate, expose Settings preview, bypass isBeta ([a4f4323](https://github.com/RyuuseiAkira/locket-patches/commit/a4f43239f8311a2e9aad629a30f5bf766742d4e6))

## [1.3.0-dev.7](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0-dev.6...v1.3.0-dev.7) (2026-12-04)

### ✨ New Features

* **ui:** collapse settings sub-options into recessed trays and polish option picker ([9a12744](https://github.com/RyuuseiAkira/locket-patches/commit/9a12744c195e0f1cc9f16cc144eb18e42a1277c9))

## [1.3.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0-dev.5...v1.3.0-dev.6) (2026-12-04)

### ✨ New Features

* **logging:** add live Off/Standard/Detailed diagnostic logging modes and Morphe default ([7e53a55](https://github.com/RyuuseiAkira/locket-patches/commit/7e53a554d0caded2e92184cf9cec1a5eb78ea1aa))

## [1.3.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0-dev.4...v1.3.0-dev.5) (2026-12-04)

### ✨ New Features

* **settings:** expose all 13 Morphe patch options as runtime in-app settings ([f000307](https://github.com/RyuuseiAkira/locket-patches/commit/f00030799685e2426e91499c9ef9802d5d5f1efc))

## [1.3.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0-dev.3...v1.3.0-dev.4) (2026-12-04)

### 🐛 Bug Fixes

* **catch-up:** hook native widget gate, expose Settings preview, bypass isBeta ([a4f4323](https://github.com/RyuuseiAkira/locket-patches/commit/a4f43239f8311a2e9aad629a30f5bf766742d4e6))

## [1.3.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-12-04)

### ✨ New Features

* Wave-3 camera/media patches (video passthrough, smooth render, double-shutter guard) & upgrades (Crashlytics/Sessions, adaptive bitrate, toggleable back camera) ([eef55f8](https://github.com/RyuuseiAkira/locket-patches/commit/eef55f8a4bceafe0d8c64187a379a7284b219456))

## [1.3.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-12-04)

### 🐛 Bug Fixes

* Aggregate Hermes mutation failures, commit settings before restart, and enforce quick-reaction frame size ([d78033e](https://github.com/RyuuseiAkira/locket-patches/commit/d78033e02fcf1baa93341f8be903f43477d26bf6))

## [1.3.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0...v1.3.0-dev.1) (2026-12-04)

### ✨ New Features

* Add QR code & scanner, Catch Up deck, Custom quick reactions, Account export & copy link, and History caption uncap ([84ec4de](https://github.com/RyuuseiAkira/locket-patches/commit/84ec4de3e134d876aa0643ac09bf405f6ec4299b))

## [1.2.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.1.1...v1.2.0) (2026-12-04)

### ✨ New Features

* Add 7 new Locket patches (HQ media, overlays, save moments, captions, unmirror, chat ghost, screenshot privacy) ([44b9a08](https://github.com/RyuuseiAkira/locket-patches/commit/44b9a08f9362f1b494c27d22d352b1d603b7db83))
* Add in-app Settings menu, faster camera shutter, and History reactions fix ([c87f025](https://github.com/RyuuseiAkira/locket-patches/commit/c87f0253c78f52f2f05f132db5d9f74543f790e4))
* Add Locket Gold ring & cosmetic/UX patches, Locket-native Settings UI, and toggleability docs ([4c770fc](https://github.com/RyuuseiAkira/locket-patches/commit/4c770fcf1140fa44aaf1051632054b78c41971d7))
* add persistent diagnostic logging, crash recorder, and Export log in Settings ([c2b6400](https://github.com/RyuuseiAkira/locket-patches/commit/c2b640030127a4dd5b5f3ef979261180baa7ae47))
* Add Unsend & delete patch (Group Chat, >24h DM, History) and update docs for all 23 patches ([2480c16](https://github.com/RyuuseiAkira/locket-patches/commit/2480c16ad0a649eb3647c68c97bfa51acddec39b))
* Modularize Hermes engine, single-pass bundle pipeline, declarative feature registry, cached JS guards, and async logger ([a778d12](https://github.com/RyuuseiAkira/locket-patches/commit/a778d1231d94ad2bd192ba32f6989be54cc60cb4))
* polish Settings UI, add patch categories & options, fix runtime toggle gaps ([a62cbbe](https://github.com/RyuuseiAkira/locket-patches/commit/a62cbbe71aa1cb683e50f60f9971c3c2801e80ad))
* Scope Gold heart badge to self, enable all patches by default, default badge/ghost/haptics OFF in settings ([8c861eb](https://github.com/RyuuseiAkira/locket-patches/commit/8c861eb2a5d105053eb2bf4aed52db98a15b1471))

### 🐛 Bug Fixes

* Harden Hermes assembler/relocator/validator, optimize string spans, and fix Android logger & delete icon ([e3a83e6](https://github.com/RyuuseiAkira/locket-patches/commit/e3a83e6c523604ca094c7b5546422f2b3b230910))
* **high-quality-media:** Add configurable upload quality (default 92%) so 2160px uploads stay within storage limits ([42bbee3](https://github.com/RyuuseiAkira/locket-patches/commit/42bbee376cdabb11f42156be1af7ef5998ec0146))
* reserve 8 Call2 outgoing StackFrameLayout slots in GuardWithRNFBConfig ([4fcddeb](https://github.com/RyuuseiAkira/locket-patches/commit/4fcddeba79708555327e05f5a468bb232dcd6aa3))
* resolve RNFBConfigModule via Bridgeless __turboModuleProxy and preserve stack-top frameSize ([0c509fa](https://github.com/RyuuseiAkira/locket-patches/commit/0c509fa476bc68086625cb746a7701c6aff31f24))
* **test:** Handle nullable Patch.description in FasterCameraShutterPatchTest ([2a7ceda](https://github.com/RyuuseiAkira/locket-patches/commit/2a7ceda92db43e5ae243056d5cd2793e247d3db0))
* use GetByVal for non-identifier config keys and call getConstants() first on JavaInteropTurboModule ([6b00327](https://github.com/RyuuseiAkira/locket-patches/commit/6b00327804ddfdf37eb0fc9bc82a83bcea2a51be))

## [1.2.0-dev.11](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.10...v1.2.0-dev.11) (2026-12-04)

### ✨ New Features

* Add Unsend & delete patch (Group Chat, >24h DM, History) and update docs for all 23 patches ([2480c16](https://github.com/RyuuseiAkira/locket-patches/commit/2480c16ad0a649eb3647c68c97bfa51acddec39b))

## [1.2.0-dev.10](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.9...v1.2.0-dev.10) (2026-12-04)

### 🐛 Bug Fixes

* **high-quality-media:** Add configurable upload quality (default 92%) so 2160px uploads stay within storage limits ([42bbee3](https://github.com/RyuuseiAkira/locket-patches/commit/42bbee376cdabb11f42156be1af7ef5998ec0146))

## [1.2.0-dev.9](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.8...v1.2.0-dev.9) (2026-12-04)

### ✨ New Features

* Add 7 new Locket patches (HQ media, overlays, save moments, captions, unmirror, chat ghost, screenshot privacy) ([44b9a08](https://github.com/RyuuseiAkira/locket-patches/commit/44b9a08f9362f1b494c27d22d352b1d603b7db83))

## [1.2.0-dev.8](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.7...v1.2.0-dev.8) (2026-12-04)

### 🐛 Bug Fixes

* Harden Hermes assembler/relocator/validator, optimize string spans, and fix Android logger & delete icon ([e3a83e6](https://github.com/RyuuseiAkira/locket-patches/commit/e3a83e6c523604ca094c7b5546422f2b3b230910))

## [1.2.0-dev.7](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.6...v1.2.0-dev.7) (2026-12-04)

### ✨ New Features

* Modularize Hermes engine, single-pass bundle pipeline, declarative feature registry, cached JS guards, and async logger ([a778d12](https://github.com/RyuuseiAkira/locket-patches/commit/a778d1231d94ad2bd192ba32f6989be54cc60cb4))
* Scope Gold heart badge to self, enable all patches by default, default badge/ghost/haptics OFF in settings ([8c861eb](https://github.com/RyuuseiAkira/locket-patches/commit/8c861eb2a5d105053eb2bf4aed52db98a15b1471))

## [1.2.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.5...v1.2.0-dev.6) (2026-12-04)

### ✨ New Features

* add persistent diagnostic logging, crash recorder, and Export log in Settings ([c2b6400](https://github.com/RyuuseiAkira/locket-patches/commit/c2b640030127a4dd5b5f3ef979261180baa7ae47))

### 🐛 Bug Fixes

* reserve 8 Call2 outgoing StackFrameLayout slots in GuardWithRNFBConfig ([4fcddeb](https://github.com/RyuuseiAkira/locket-patches/commit/4fcddeba79708555327e05f5a468bb232dcd6aa3))

## [1.2.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.4...v1.2.0-dev.5) (2026-12-04)

### 🐛 Bug Fixes

* use GetByVal for non-identifier config keys and call getConstants() first on JavaInteropTurboModule ([6b00327](https://github.com/RyuuseiAkira/locket-patches/commit/6b00327804ddfdf37eb0fc9bc82a83bcea2a51be))

## [1.2.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.3...v1.2.0-dev.4) (2026-12-04)

### 🐛 Bug Fixes

* resolve RNFBConfigModule via Bridgeless __turboModuleProxy and preserve stack-top frameSize ([0c509fa](https://github.com/RyuuseiAkira/locket-patches/commit/0c509fa476bc68086625cb746a7701c6aff31f24))

## [1.2.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-12-04)

### ✨ New Features

* polish Settings UI, add patch categories & options, fix runtime toggle gaps ([a62cbbe](https://github.com/RyuuseiAkira/locket-patches/commit/a62cbbe71aa1cb683e50f60f9971c3c2801e80ad))

## [1.2.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-12-04)

### ✨ New Features

* Add Locket Gold ring & cosmetic/UX patches, Locket-native Settings UI, and toggleability docs ([4c770fc](https://github.com/RyuuseiAkira/locket-patches/commit/4c770fcf1140fa44aaf1051632054b78c41971d7))

## [1.2.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.1.1...v1.2.0-dev.1) (2026-12-03)

### ✨ New Features

* Add in-app Settings menu, faster camera shutter, and History reactions fix ([c87f025](https://github.com/RyuuseiAkira/locket-patches/commit/c87f0253c78f52f2f05f132db5d9f74543f790e4))

### 🐛 Bug Fixes

* **test:** Handle nullable Patch.description in FasterCameraShutterPatchTest ([2a7ceda](https://github.com/RyuuseiAkira/locket-patches/commit/2a7ceda92db43e5ae243056d5cd2793e247d3db0))

## [1.1.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.1.0...v1.1.1) (2026-12-03)

### 🐛 Bug Fixes

* Remove GmsCore support patch ([4a1d6f3](https://github.com/RyuuseiAkira/locket-patches/commit/4a1d6f311c105d49199fe83d75bd667e5484383f))

## [1.1.0](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0...v1.1.0) (2026-12-03)

### ✨ New Features

* Add camera-roll video upload patch ([2af3143](https://github.com/RyuuseiAkira/locket-patches/commit/2af314330cec1740dd0f6446622d7eae164ef54b))
* Add GmsCore (MicroG-RE) support and default back camera patches ([b80b507](https://github.com/RyuuseiAkira/locket-patches/commit/b80b507c968f56e8938608c42fd28d1dd450b106))
* Harden tracking, ad SDK startup, and HBC batching ([d1aad50](https://github.com/RyuuseiAkira/locket-patches/commit/d1aad5058fc96a9de1d8494bac8bdbdb4a3817f4))

### 🐛 Bug Fixes

* **Disable tracking and analytics:** Resolve native analytics helper via AnalyticsModule and target 1.247.3 ([857b2a3](https://github.com/RyuuseiAkira/locket-patches/commit/857b2a3f5f653f2521b2fac2ff9349e173ff8b9e))
* Downgrade JUnit to 5.11.4 / 1.11.4 for JVM 11 compatibility ([6ab04db](https://github.com/RyuuseiAkira/locket-patches/commit/6ab04db27bc8152b984e183829706f02beb4ce53))
* Pin semantic-release to ^25.0.9 for gradle plugin compatibility ([28f2f72](https://github.com/RyuuseiAkira/locket-patches/commit/28f2f72c1f83a26673692a9bc132dda2a5a8d28d))

## [1.1.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.1.0-dev.2...v1.1.0-dev.3) (2026-12-02)

### ✨ New Features

* Harden tracking, ad SDK startup, and HBC batching ([d1aad50](https://github.com/RyuuseiAkira/locket-patches/commit/d1aad5058fc96a9de1d8494bac8bdbdb4a3817f4))

## [1.1.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-11-28)

### ✨ New Features

* Add camera-roll video upload patch ([2af3143](https://github.com/RyuuseiAkira/locket-patches/commit/2af314330cec1740dd0f6446622d7eae164ef54b))

## [1.1.0-dev.1](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-11-28)

### ✨ New Features

* Add GmsCore (MicroG-RE) support and default back camera patches ([b80b507](https://github.com/RyuuseiAkira/locket-patches/commit/b80b507c968f56e8938608c42fd28d1dd450b106))

### 🐛 Bug Fixes

* Downgrade JUnit to 5.11.4 / 1.11.4 for JVM 11 compatibility ([6ab04db](https://github.com/RyuuseiAkira/locket-patches/commit/6ab04db27bc8152b984e183829706f02beb4ce53))
* Pin semantic-release to ^25.0.9 for gradle plugin compatibility ([28f2f72](https://github.com/RyuuseiAkira/locket-patches/commit/28f2f72c1f83a26673692a9bc132dda2a5a8d28d))

## 1.0.0 (2026-11-27)

### ✨ New Features

* Add ad removal, update bypass, telemetry blocking, prompt hiding, and watermark removal patches ([028b9c3](https://github.com/RyuuseiAkira/locket-patches/commit/028b9c30f26b47ce8a585afe52be8de8120e00e0))
* Add Unlock Gold patch for Locket Widget ([7ea8486](https://github.com/RyuuseiAkira/locket-patches/commit/7ea8486e8481864c26d126158bcf9c919bebed49))
* Add zoom gesture smoothness and telephoto zoom toggle patches ([b1ec15e](https://github.com/RyuuseiAkira/locket-patches/commit/b1ec15e027d5e55402eb59bf6c9af9f73e74287b))

### 🐛 Bug Fixes

* Add mavenCentral to plugin repositories and enable Gradle cache ([2d0841b](https://github.com/RyuuseiAkira/locket-patches/commit/2d0841b52ab91ad563c1efcbfec5df9d360a40e5))
* Align morphe-patches-library 2.3.1 and guava dependency ([92ca3a6](https://github.com/RyuuseiAkira/locket-patches/commit/92ca3a699fac87ba41a86ee50a6ac4219d44c687))
* Remove camera patches and harden HBC instruction scanning ([26e4457](https://github.com/RyuuseiAkira/locket-patches/commit/26e44573bf8d1c30085af195a2f3270394600d86))
* Reserve outgoing Hermes call frame slots across camera patches ([fba4c49](https://github.com/RyuuseiAkira/locket-patches/commit/fba4c4916e2d9b4b02cf97f78c28018fe625c687))
* Resolve relocated functions when scanning HBC batches ([c28bd9e](https://github.com/RyuuseiAkira/locket-patches/commit/c28bd9e847a7d37ae2ad490e136d472068409513))

## [1.0.0-dev.6](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0-dev.5...v1.0.0-dev.6) (2026-11-27)

### 🐛 Bug Fixes

* Remove camera patches and harden HBC instruction scanning ([26e4457](https://github.com/RyuuseiAkira/locket-patches/commit/26e44573bf8d1c30085af195a2f3270394600d86))

## [1.0.0-dev.5](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0-dev.4...v1.0.0-dev.5) (2026-11-27)

### 🐛 Bug Fixes

* Reserve outgoing Hermes call frame slots across camera patches ([fba4c49](https://github.com/RyuuseiAkira/locket-patches/commit/fba4c4916e2d9b4b02cf97f78c28018fe625c687))

## [1.0.0-dev.4](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0-dev.3...v1.0.0-dev.4) (2026-11-27)

### ✨ New Features

* Add zoom gesture smoothness and telephoto zoom toggle patches ([b1ec15e](https://github.com/RyuuseiAkira/locket-patches/commit/b1ec15e027d5e55402eb59bf6c9af9f73e74287b))

### 🐛 Bug Fixes

* Resolve relocated functions when scanning HBC batches ([c28bd9e](https://github.com/RyuuseiAkira/locket-patches/commit/c28bd9e847a7d37ae2ad490e136d472068409513))

## [1.0.0-dev.3](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-11-27)

### ✨ New Features

* Add ad removal, update bypass, telemetry blocking, prompt hiding, and watermark removal patches ([028b9c3](https://github.com/RyuuseiAkira/locket-patches/commit/028b9c30f26b47ce8a585afe52be8de8120e00e0))

### 🐛 Bug Fixes

* Add mavenCentral to plugin repositories and enable Gradle cache ([2d0841b](https://github.com/RyuuseiAkira/locket-patches/commit/2d0841b52ab91ad563c1efcbfec5df9d360a40e5))

## [1.0.0-dev.2](https://github.com/RyuuseiAkira/locket-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-11-27)

### 🐛 Bug Fixes

* Align morphe-patches-library 2.3.1 and guava dependency ([92ca3a6](https://github.com/RyuuseiAkira/locket-patches/commit/92ca3a699fac87ba41a86ee50a6ac4219d44c687))

## 1.0.0-dev.1 (2026-11-27)

### ✨ New Features

* Add Unlock Gold patch for Locket Widget ([7ea8486](https://github.com/RyuuseiAkira/locket-patches/commit/7ea8486e8481864c26d126158bcf9c919bebed49))
