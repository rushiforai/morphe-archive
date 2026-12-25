## [2.0.0](https://github.com/fynnaly/morphe-patches/compare/v1.0.0...v2.0.0) (2026-12-24)

### ⚠ BREAKING CHANGES

* bundle scope expands from a single app to two
supported apps; version moves to 2.0.0.

### 🐛 Bug Fixes

* make Al-Quran ads and tracking patches compile and match 3.1.76 ([b1c426f](https://github.com/fynnaly/morphe-patches/commit/b1c426fb7ae573e9b8a5a6be28a6a1f6a4cb32c7))
* make Al-Quran ads and tracking patches compile and match 3.1.76 ([3e38553](https://github.com/fynnaly/morphe-patches/commit/3e3855315d170de3589aa6662c4efe020e3b77fd))
* **minutestilldawn:** fold the WorkManager column repair into the PairIP bypass ([4e6b4b1](https://github.com/fynnaly/morphe-patches/commit/4e6b4b1b1fe0edbe6cafcaa2e8826ff704be74bb))
* **minutestilldawn:** fold the WorkManager column repair into the PairIP bypass ([f873c47](https://github.com/fynnaly/morphe-patches/commit/f873c47ba4e0c55857b9c361bbaf2646052abcde))
* **minutestilldawn:** restore the Room column name that PairIP moved into the string pool ([1ec4891](https://github.com/fynnaly/morphe-patches/commit/1ec4891e413ed99a464cf8ad95d14c521e9a4c93))
* **minutestilldawn:** restore the Room column name that PairIP moved into the string pool ([a9dc534](https://github.com/fynnaly/morphe-patches/commit/a9dc5348f329b61c22ae72c43f54ff0bb3c9004a))
* revert Al-Quran patch suite that does not compile ([15bb308](https://github.com/fynnaly/morphe-patches/commit/15bb3083d7f3dcf68ce4bc74a3f9ac96b31cbd8d))
* revert Al-Quran patch suite that does not compile ([d4344d3](https://github.com/fynnaly/morphe-patches/commit/d4344d3a04ad87faad474225a8e2d76994587be8))
* **spaceflightsimulator:** correct the patch description and scope to the four gates actually patched ([deea6a8](https://github.com/fynnaly/morphe-patches/commit/deea6a8bd6aaf8500e4518ba808f59c94d92fff8))
* **spaceflightsimulator:** correct the patch description and scope to the four gates actually patched ([ffa1510](https://github.com/fynnaly/morphe-patches/commit/ffa15104f753f807aa2e90e8fd8dd3b8cf9d4fe1))
* **spaceflightsimulator:** drop the forced call sites, keep the ownership patch minimal ([e0eda29](https://github.com/fynnaly/morphe-patches/commit/e0eda29be4bc3e645de6294a00d5a293be5ecbf0))
* **spaceflightsimulator:** drop the forced call sites, keep the ownership patch minimal ([925ee30](https://github.com/fynnaly/morphe-patches/commit/925ee30a0f29ec8ebc8ee54439f64e002c253d61))
* **spaceflightsimulator:** force the per-SKU ownership predicate the shop actually uses ([54abc27](https://github.com/fynnaly/morphe-patches/commit/54abc2785803d9f6d6cca5c865e55eafd232e007))
* **spaceflightsimulator:** force the per-SKU ownership predicate the shop actually uses ([9737e22](https://github.com/fynnaly/morphe-patches/commit/9737e223ab7df5d0ce9c50c595e430e45ff04d63))
* **spaceflightsimulator:** unlock expansions without faking the ownership state ([a7e470d](https://github.com/fynnaly/morphe-patches/commit/a7e470d0b2dbdd316fa80aa6239d46a4f2938ff4))
* **spaceflightsimulator:** unlock expansions without faking the ownership state ([ca21e85](https://github.com/fynnaly/morphe-patches/commit/ca21e855841af5648794fc361293ae1587fe880e))

### ✨ New Features

* add Al-Quran Indonesia patch suite - ads removal, premium unlock, and tracking blocker for com.andi.alquran.id v3.1.76 ([ebf4272](https://github.com/fynnaly/morphe-patches/commit/ebf4272d9f05a35ead7c66f10055cef7eae4949a))
* add Al-Quran Indonesia patch suite - ads removal, premium unlock, and tracking blocker for com.andi.alquran.id v3.1.76 ([2bb653c](https://github.com/fynnaly/morphe-patches/commit/2bb653c3d7b745774a53528c336a163d7ecdad0a))
* add Al-Quran Indonesia patch suite - ads removal, premium unlock, and tracking blocker for com.andi.alquran.id v3.1.76 ([bb26520](https://github.com/fynnaly/morphe-patches/commit/bb265206cae0362d7a51fee3b35d8bd94fa41310))
* add Al-Quran Indonesia patch suite - ads removal, premium unlock, and tracking blocker for com.andi.alquran.id v3.1.76 ([4a390c8](https://github.com/fynnaly/morphe-patches/commit/4a390c84098f179a4acf96ae58479341f27856ff))
* **spaceflightsimulator:** add a patch for buttons that do not react ([a4d372d](https://github.com/fynnaly/morphe-patches/commit/a4d372d6dbf16f846811993468716cf595f0b859))
* **spaceflightsimulator:** add a patch for buttons that do not react ([133c21c](https://github.com/fynnaly/morphe-patches/commit/133c21cdf068199750e874de140486f6e736de8a))
* **spaceflightsimulator:** force the store, planets and skins call sites of the entitlement accessor ([08e4e0f](https://github.com/fynnaly/morphe-patches/commit/08e4e0fb242d75845baf8884301cd4852a2978f0))
* **spaceflightsimulator:** force the store, planets and skins call sites of the entitlement accessor ([4f09be9](https://github.com/fynnaly/morphe-patches/commit/4f09be9769b91f8fc6698a9b875c18ff53a2fb0c))
* **spaceflightsimulator:** make every SKU start out owned, not just the shop predicate ([da6cfb9](https://github.com/fynnaly/morphe-patches/commit/da6cfb9d1415581aad88e3c3f17ad4b1f56ead7d))
* **spaceflightsimulator:** make every SKU start out owned, not just the shop predicate ([8469bc1](https://github.com/fynnaly/morphe-patches/commit/8469bc1c9150502290f65ebc262cb186135d5c5b))
* **spaceflightsimulator:** native expansion/cheats unlock patch + il2cpp gate-patching skill ([8600278](https://github.com/fynnaly/morphe-patches/commit/8600278221b0f7e6e4dab9f69cc75c3bb0e634c0))
* **spaceflightsimulator:** native expansion/cheats unlock patch + il2cpp gate-patching skill ([33fe99c](https://github.com/fynnaly/morphe-patches/commit/33fe99cfd1de22439c43a8d67d767c65da5bbf6e))
* **spaceflightsimulator:** remove experimental SFS patches ([688c65a](https://github.com/fynnaly/morphe-patches/commit/688c65a3d235971fb61b2141311d14a331dae447))
* **spaceflightsimulator:** remove experimental SFS patches ([65e891b](https://github.com/fynnaly/morphe-patches/commit/65e891bb2eeca12f0067dad7d09542a76740ebad))
* support Al-Quran Indonesia alongside 20 Minutes Till Dawn ([ff0e1ea](https://github.com/fynnaly/morphe-patches/commit/ff0e1ea2452e06fdb17901ab0ec84c3227c75c51))

## [2.0.0-dev.1](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.12...v2.0.0-dev.1) (2026-12-24)

### ⚠ BREAKING CHANGES

* bundle scope expands from a single app to two
supported apps; version moves to 2.0.0.

### ✨ New Features

* support Al-Quran Indonesia alongside 20 Minutes Till Dawn ([ff0e1ea](https://github.com/fynnaly/morphe-patches/commit/ff0e1ea2452e06fdb17901ab0ec84c3227c75c51))

## [1.1.0-dev.12](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.11...v1.1.0-dev.12) (2026-12-24)

### 🐛 Bug Fixes

* make Al-Quran ads and tracking patches compile and match 3.1.76 ([3e38553](https://github.com/fynnaly/morphe-patches/commit/3e3855315d170de3589aa6662c4efe020e3b77fd))

### ✨ New Features

* add Al-Quran Indonesia patch suite - ads removal, premium unlock, and tracking blocker for com.andi.alquran.id v3.1.76 ([bb26520](https://github.com/fynnaly/morphe-patches/commit/bb265206cae0362d7a51fee3b35d8bd94fa41310))

## [1.1.0-dev.11](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.10...v1.1.0-dev.11) (2026-12-24)

### 🐛 Bug Fixes

* revert Al-Quran patch suite that does not compile ([d4344d3](https://github.com/fynnaly/morphe-patches/commit/d4344d3a04ad87faad474225a8e2d76994587be8))

### ✨ New Features

* add Al-Quran Indonesia patch suite - ads removal, premium unlock, and tracking blocker for com.andi.alquran.id v3.1.76 ([4a390c8](https://github.com/fynnaly/morphe-patches/commit/4a390c84098f179a4acf96ae58479341f27856ff))

## [1.1.0-dev.10](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.9...v1.1.0-dev.10) (2026-11-02)

### ✨ New Features

* **spaceflightsimulator:** remove experimental SFS patches ([65e891b](https://github.com/fynnaly/morphe-patches/commit/65e891bb2eeca12f0067dad7d09542a76740ebad))

## [1.1.0-dev.9](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.8...v1.1.0-dev.9) (2026-10-20)

### 🐛 Bug Fixes

* **spaceflightsimulator:** unlock expansions without faking the ownership state ([ca21e85](https://github.com/fynnaly/morphe-patches/commit/ca21e855841af5648794fc361293ae1587fe880e))

## [1.1.0-dev.8](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.7...v1.1.0-dev.8) (2026-10-20)

### 🐛 Bug Fixes

* **minutestilldawn:** fold the WorkManager column repair into the PairIP bypass ([f873c47](https://github.com/fynnaly/morphe-patches/commit/f873c47ba4e0c55857b9c361bbaf2646052abcde))

## [1.1.0-dev.7](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.6...v1.1.0-dev.7) (2026-10-20)

### 🐛 Bug Fixes

* **minutestilldawn:** restore the Room column name that PairIP moved into the string pool ([a9dc534](https://github.com/fynnaly/morphe-patches/commit/a9dc5348f329b61c22ae72c43f54ff0bb3c9004a))

## [1.1.0-dev.6](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.5...v1.1.0-dev.6) (2026-10-19)

### 🐛 Bug Fixes

* **spaceflightsimulator:** drop the forced call sites, keep the ownership patch minimal ([925ee30](https://github.com/fynnaly/morphe-patches/commit/925ee30a0f29ec8ebc8ee54439f64e002c253d61))

## [1.1.0-dev.5](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.4...v1.1.0-dev.5) (2026-10-19)

### ✨ New Features

* **spaceflightsimulator:** add a patch for buttons that do not react ([133c21c](https://github.com/fynnaly/morphe-patches/commit/133c21cdf068199750e874de140486f6e736de8a))

## [1.1.0-dev.4](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.3...v1.1.0-dev.4) (2026-10-19)

### ✨ New Features

* **spaceflightsimulator:** make every SKU start out owned, not just the shop predicate ([8469bc1](https://github.com/fynnaly/morphe-patches/commit/8469bc1c9150502290f65ebc262cb186135d5c5b))

## [1.1.0-dev.3](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.2...v1.1.0-dev.3) (2026-10-19)

### 🐛 Bug Fixes

* **spaceflightsimulator:** force the per-SKU ownership predicate the shop actually uses ([9737e22](https://github.com/fynnaly/morphe-patches/commit/9737e223ab7df5d0ce9c50c595e430e45ff04d63))

## [1.1.0-dev.2](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-10-18)

### ✨ New Features

* **spaceflightsimulator:** force the store, planets and skins call sites of the entitlement accessor ([4f09be9](https://github.com/fynnaly/morphe-patches/commit/4f09be9769b91f8fc6698a9b875c18ff53a2fb0c))

## [1.1.0-dev.1](https://github.com/fynnaly/morphe-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-10-18)

### 🐛 Bug Fixes

* **spaceflightsimulator:** correct the patch description and scope to the four gates actually patched ([ffa1510](https://github.com/fynnaly/morphe-patches/commit/ffa15104f753f807aa2e90e8fd8dd3b8cf9d4fe1))

### ✨ New Features

* **spaceflightsimulator:** native expansion/cheats unlock patch + il2cpp gate-patching skill ([33fe99c](https://github.com/fynnaly/morphe-patches/commit/33fe99cfd1de22439c43a8d67d767c65da5bbf6e))

## [1.1.0-dev.2](https://github.com/fynnaly/morphe-patches/compare/v1.1.0-dev.1...v1.1.0-dev.2) (2026-10-18)

### 🐛 Bug Fixes

* **spaceflightsimulator:** correct the patch description and scope to the four gates actually patched ([22ce7e6](https://github.com/fynnaly/morphe-patches/commit/22ce7e6869c2c567dc66a8470f63f7c107083b1c))

## [1.1.0-dev.1](https://github.com/fynnaly/morphe-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-10-18)

### ✨ New Features

* **spaceflightsimulator:** native expansion/cheats unlock patch + il2cpp gate-patching skill ([bb1068b](https://github.com/fynnaly/morphe-patches/commit/bb1068b4e94c3b4107d487e703559b95c0b610ad))

## 1.0.0 (2026-10-17)

### 🐛 Bug Fixes

* match PairIP StartupLauncher without exact access flags ([22a988b](https://github.com/fynnaly/morphe-patches/commit/22a988b9fc293c70c3a43af429c3ce4d145a32a3)), closes [#1](https://github.com/fynnaly/morphe-patches/issues/1)
* remove trailing comma breaking patches build script ([354ce29](https://github.com/fynnaly/morphe-patches/commit/354ce2962e8563c3a4046ee27221eb0bd10c0281))
* stop neutralizing VMRunner, it force-closes via Facebook provider ([42a8106](https://github.com/fynnaly/morphe-patches/commit/42a81066b76aec86574f0e39d4bc87fe82bb4129))

### ✨ New Features

* add PairIP bypass for 20 Minutes Till Dawn 8.6 ([4a50bf2](https://github.com/fynnaly/morphe-patches/commit/4a50bf21d879aed19187d991ecb6ddec198751a1))
* bypass PairIP signature, license and VM gate for 20MTD ([fc766ae](https://github.com/fynnaly/morphe-patches/commit/fc766ae4a1660f4e681e47d904a5e74c6a879761))
* fully unlock 20 Minutes Till Dawn runtime (PairIP VM, string pool, ads SDK) ([9dea8ac](https://github.com/fynnaly/morphe-patches/commit/9dea8ac660d1a772448fa8fa8325452b3c535fb2))
* skip rewarded ads to instantly grant unlock rewards ([a70095f](https://github.com/fynnaly/morphe-patches/commit/a70095f52b649bac1f70984c68612ecc21f466b4))

## [1.0.0-dev.6](https://github.com/fynnaly/morphe-patches/compare/v1.0.0-dev.5...v1.0.0-dev.6) (2026-10-17)

### ✨ New Features

* skip rewarded ads to instantly grant unlock rewards ([a70095f](https://github.com/fynnaly/morphe-patches/commit/a70095f52b649bac1f70984c68612ecc21f466b4))

## [1.0.0-dev.5](https://github.com/fynnaly/morphe-patches/compare/v1.0.0-dev.4...v1.0.0-dev.5) (2026-10-17)

### ✨ New Features

* fully unlock 20 Minutes Till Dawn runtime (PairIP VM, string pool, ads SDK) ([9dea8ac](https://github.com/fynnaly/morphe-patches/commit/9dea8ac660d1a772448fa8fa8325452b3c535fb2))

## [1.0.0-dev.4](https://github.com/fynnaly/morphe-patches/compare/v1.0.0-dev.3...v1.0.0-dev.4) (2026-10-16)

### 🐛 Bug Fixes

* match PairIP StartupLauncher without exact access flags ([22a988b](https://github.com/fynnaly/morphe-patches/commit/22a988b9fc293c70c3a43af429c3ce4d145a32a3)), closes [#1](https://github.com/fynnaly/morphe-patches/issues/1)

## [1.0.0-dev.3](https://github.com/fynnaly/morphe-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-10-15)

### ✨ New Features

* bypass PairIP signature, license and VM gate for 20MTD ([fc766ae](https://github.com/fynnaly/morphe-patches/commit/fc766ae4a1660f4e681e47d904a5e74c6a879761))

## [1.0.0-dev.2](https://github.com/fynnaly/morphe-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-10-15)

### 🐛 Bug Fixes

* stop neutralizing VMRunner, it force-closes via Facebook provider ([42a8106](https://github.com/fynnaly/morphe-patches/commit/42a81066b76aec86574f0e39d4bc87fe82bb4129))

## 1.0.0-dev.1 (2026-10-15)

### 🐛 Bug Fixes

* remove trailing comma breaking patches build script ([354ce29](https://github.com/fynnaly/morphe-patches/commit/354ce2962e8563c3a4046ee27221eb0bd10c0281))

### ✨ New Features

* add PairIP bypass for 20 Minutes Till Dawn 8.6 ([4a50bf2](https://github.com/fynnaly/morphe-patches/commit/4a50bf21d879aed19187d991ecb6ddec198751a1))
