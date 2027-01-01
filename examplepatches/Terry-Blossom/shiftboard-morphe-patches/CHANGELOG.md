## [1.0.5](https://github.com/Terry-Blossom/shiftboard-morphe-patches/compare/v1.0.4...v1.0.5) (2026-12-31)

### 🐛 Bug Fixes

* **export:** save workplace salary settings from the salary screen's group-list response (`Ly6/j.onSuccess`) and read the activity's fresh `GroupDto` list before the static list, so the snapshot is taken even when the parallel target-figure callback returns first; resolve the current salary term, normalize decimal/full-width/unit-suffixed amounts, derive `night_premium_percent` from the night wage amount, map close day `99` to `31`, and show GroupDto/snapshot counts in the export toast ([84ca354](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/84ca354a4f1fe5149d2032239296f4ce03a5db8a))

## [1.0.4](https://github.com/Terry-Blossom/shiftboard-morphe-patches/compare/v1.0.3...v1.0.4) (2026-12-31)

### ✨ Features

* **export:** persist workplace salary settings in a SharedPreferences snapshot taken right after the salary screen's GroupDto list is copied into memory, merge memory → saved snapshot → shop.db → shift history when exporting, and report matched salary-setting counts by source in the success toast ([dce2cd1](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/dce2cd121cb05aff455a186053843cc269ef4883))

## [1.0.3](https://github.com/Terry-Blossom/shiftboard-morphe-patches/compare/v1.0.2...v1.0.3) (2026-12-31)

### 🐛 Bug Fixes

* **export:** fix workplace CSV failure (NullPointerException when the GroupDto list is empty or unloaded) with snapshotting, public-field reads, and shop.db → GroupDto → TS_SHIFT_DATA fallbacks ([88d326b](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/88d326b9a23c5f219355d1db885e8707c4b0146d))

## [1.0.2](https://github.com/Terry-Blossom/shiftboard-morphe-patches/compare/v1.0.1...v1.0.2) (2026-12-30)

### 🐛 Bug Fixes

* **export:** add workplace CSV export alongside shift CSV ([c9229e7](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/c9229e768bbef81ab9ebf0b1e4bddb8241d5a954))

## [1.0.1](https://github.com/Terry-Blossom/shiftboard-morphe-patches/compare/v1.0.0...v1.0.1) (2026-12-29)

### 🚀 Updated App Support

* support ShiftBoard 6.4.1 ([7fae30c](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/7fae30c3caa2aece76872124d46b0a06bd461059))

## [1.0.1-dev.1](https://github.com/Terry-Blossom/shiftboard-morphe-patches/compare/v1.0.0...v1.0.1-dev.1) (2026-12-29)

### 🚀 Updated App Support

* support ShiftBoard 6.4.1 ([7fae30c](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/7fae30c3caa2aece76872124d46b0a06bd461059))

## 1.0.0 (2026-12-29)

### ✨ New Features

* add CSV export patch for ShiftBoard ([281d8ea](https://github.com/Terry-Blossom/shiftboard-morphe-patches/commit/281d8eabc0f69fdf734e08de1786c30ffde90a6e))
