## [1.2.0](https://github.com/liongalahad/morphe-patches/releases/tag/v1.2.0) (2026-12-02)

- The combined beta adds Stremio Android TV 1.13.1 and retains Stremio 1.10.4 and NuvioTV 1.1.1. [Add the combined regular source](https://morphe.software/add-source?github=liongalahad/morphe-patches).

## [1.1.0-beta.1](https://github.com/liongalahad/morphe-patches/releases/tag/v1.1.0-beta.1) (2026-12-02)

- This source now downloads the [combined Morphe bundle](https://github.com/liongalahad/morphe-patches/releases/tag/v1.1.0-beta.1) for NuvioTV and Stremio. New installs can [add the combined source directly](https://morphe.software/add-source?github=liongalahad/morphe-patches). Enable **Pre-release patches** for this bundle. If you added both original links, keep one source enabled to avoid duplicate patch choices.

# 1.0.0-beta.3

Five Morphe patches for the official stable NuvioTV 1.1.1 Android TV APK (version code 1081).

- Use the public GitHub source in Morphe Manager. Expand it, enable **Pre-release patches**, and refresh to select 1.0.0-beta.3.
- The GitHub source metadata uses the date format expected by Android Morphe Manager.
- Includes local storage and downloads, automatic same-folder subtitles, local subtitle import, SDH marking, and side-by-side installation.

Physical Android TV acceptance remains a stable-release gate. The [validation report](https://github.com/liongalahad/liongalahad-nuviotv-morphe-patches/blob/main/testing/VALIDATION_1.1.1.md) covers the NuvioTV 1.1.1 emulator results.

# 1.0.0-beta.2

Superseded by 1.0.0-beta.3. Morphe Manager 1.27.0 rejects the timestamp in this release's GitHub source metadata.

Five Morphe patches for the official stable NuvioTV 1.1.1 Android TV APK (version code 1081).

- Local Media discovers same-folder subtitles and passes their languages to the player.
- Local Downloads plays indexed files and their preferred subtitles offline.
- Local subtitle import, SDH marking, and side-by-side installation remain available.
- Verified all five patches in Android Morphe Manager, all 25 isolated patch and APK combinations, and 227 automated tests. See the repository's validation report for the emulator results.

This patch bundle is a prerelease. Physical Android TV acceptance is pending. Obtain the official NuvioTV APK separately.

# 1.0.0-beta.1

First beta targeting NuvioTV 0.9.0-beta only, with all seven Morphe patches.

- Port native settings, Storage, playback, download and subtitle hooks to 0.9.0-beta.
- Fix local MP4 playback, Storage grid crashes, fresh-entry download actions and imported subtitle identity.
- Translate Morphe settings into Spanish, Italian, German, French, Portuguese, Japanese, Korean, Simplified Chinese and Traditional Chinese; keep the Morphe title in every locale.
- Validation: 304 automated tests, 28 isolated patch/ABI combinations, seven TV emulator profiles and 30 final-build cold launches. Exact staged coverage and limits are documented in testing/VALIDATION_0.9.0-beta.md.

This is a prerelease for physical-TV acceptance. ARM hardware, physical USB/FAT32 files over 4 GB and long-duration soak testing remain outstanding. Only patch bundles and metadata are distributed; obtain the official NuvioTV APK separately.

## [1.0.0-dev.31](https://github.com/liongalahad/liongalahad-nuviotv-morphe-patches/compare/v1.0.0-dev.30...v1.0.0-dev.31) (2026-08-31)

### ✨ New Features

* add persistent random playback and disable in-app updates ([e250441](https://github.com/liongalahad/liongalahad-nuviotv-morphe-patches/commit/e250441fca92e60c90feb348499de9415190540d))

## [1.0.0-dev.30](https://github.com/liongalahad/liongalahad-nuviotv-morphe-patches/compare/v1.0.0-dev.29...v1.0.0-dev.30) (2026-08-30)

### ✨ New Features

* update patches for NuvioTV 0.8.11 ([97c7753](https://github.com/liongalahad/liongalahad-nuviotv-morphe-patches/commit/97c77538711715d859fb960c1f004541ac53c599))

## [1.0.0-dev.29](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.28...v1.0.0-dev.29) (2026-08-25)

### 🐛 Bug Fixes

* support writable removable storage on Fire OS ([8502549](https://github.com/liongalahad/nuviotv-morphe-patches/commit/8502549fa8f3a707a711af18e3bc3bd62301ed61))

## [1.0.0-dev.28](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.27...v1.0.0-dev.28) (2026-08-24)

### 🐛 Bug Fixes

* publish Android-compatible patch bundles ([85c5119](https://github.com/liongalahad/nuviotv-morphe-patches/commit/85c5119028d62d66b8600f36f6c588afa1d1c34d))

## [1.0.0-dev.27](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.26...v1.0.0-dev.27) (2026-08-24)

### 🐛 Bug Fixes

* stabilize detail and download storage flows ([e5ecc5c](https://github.com/liongalahad/nuviotv-morphe-patches/commit/e5ecc5ceb76c830a601dc9eb7dc29aef0d0d6c9c))

## [1.0.0-dev.26](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.25...v1.0.0-dev.26) (2026-08-23)

### 🚀 Updated App Support

* support NuvioTV 0.8.7-beta ([13b0346](https://github.com/liongalahad/nuviotv-morphe-patches/commit/13b0346b7054591956116bc3668de12f59512197))

## [1.0.0-dev.25](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.24...v1.0.0-dev.25) (2026-08-19)

### 🚀 Updated App Support

* support NuvioTV 0.8.6-beta ([fb75801](https://github.com/liongalahad/nuviotv-morphe-patches/commit/fb7580145e60235dec5de0742c663270d38f7d6f))

## [1.0.0-dev.24](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.23...v1.0.0-dev.24) (2026-08-18)

### 🐛 Bug Fixes

* repair Nuvio 0.8.5 runtime compatibility ([d493069](https://github.com/liongalahad/nuviotv-morphe-patches/commit/d4930694efde4faba33101b05bb58a899cbbabcb))

## [1.0.0-dev.23](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.22...v1.0.0-dev.23) (2026-08-18)

### 🐛 Bug Fixes

* release corrected Morphe settings header ([4a31937](https://github.com/liongalahad/nuviotv-morphe-patches/commit/4a31937e0f272280cb2e759849d4e62e6f8bf65c))

## [1.0.0-dev.22](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.21...v1.0.0-dev.22) (2026-08-18)

### ✨ New Features

* support NuvioTV 0.8.5-beta ([e80d483](https://github.com/liongalahad/nuviotv-morphe-patches/commit/e80d483dac9230f2bb82111c758acae59c0c3bef))

## [1.0.0-dev.21](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.20...v1.0.0-dev.21) (2026-08-16)

### ✨ New Features

* update patch suite and add side-by-side installs ([d18802b](https://github.com/liongalahad/nuviotv-morphe-patches/commit/d18802ba3daf75fb056af26dd62c4763c300dcf2))

## [1.0.0-dev.20](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.19...v1.0.0-dev.20) (2026-08-13)

### 🐛 Bug Fixes

* resolve subtitle workers across architectures ([f288334](https://github.com/liongalahad/nuviotv-morphe-patches/commit/f28833422cbcb47975346743a93e08ad23698c77))

### ✨ New Features

* restore source picker selection ([e6d2a79](https://github.com/liongalahad/nuviotv-morphe-patches/commit/e6d2a79dc54d5bfec08b28278d9a98151d87d764))

## [1.0.0-dev.19](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.18...v1.0.0-dev.19) (2026-08-13)

### ✨ New Features

* update patch suite for NuvioTV 0.8.4-beta ([277db5e](https://github.com/liongalahad/nuviotv-morphe-patches/commit/277db5ef0a7de362ba34b5efb8a140b3d0236c43))

## [1.0.0-dev.18](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.17...v1.0.0-dev.18) (2026-08-10)

### ✨ New Features

* update patch suite for NuvioTV 0.8.3-beta ([a23474f](https://github.com/liongalahad/nuviotv-morphe-patches/commit/a23474f17591793195eb5505867eeac25a8f45e9))

## [1.0.0-dev.17](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.16...v1.0.0-dev.17) (2026-08-10)

### 🐛 Bug Fixes

* **local-subtitles:** isolate imports by content ([6adc7b3](https://github.com/liongalahad/nuviotv-morphe-patches/commit/6adc7b31a5a8737a77e331ceda65cb556f7f5a30))
* **settings:** match native category spacing ([920f9b6](https://github.com/liongalahad/nuviotv-morphe-patches/commit/920f9b62dc13b00d9fbc67da670108996afd2e75))

## [1.0.0-dev.16](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.15...v1.0.0-dev.16) (2026-08-07)

### ✨ New Features

* add local subtitle importing ([cf8f055](https://github.com/liongalahad/nuviotv-morphe-patches/commit/cf8f0559c1fcf4f8834c926915749b1c056adc01))

## [1.0.0-dev.15](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.14...v1.0.0-dev.15) (2026-08-07)

### 🐛 Bug Fixes

* **playback:** add binge group manual fallback ([d95e919](https://github.com/liongalahad/nuviotv-morphe-patches/commit/d95e919ae96273f6f05a41bc5229d2abc650d595))

### ✨ New Features

* **detail:** add random episode patch ([5040790](https://github.com/liongalahad/nuviotv-morphe-patches/commit/50407900cc6a0de7d8ddc586bf1840613dcc2723))

## [1.0.0-dev.14](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.13...v1.0.0-dev.14) (2026-08-06)

### ✨ New Features

* add SDH subtitle marking and shared settings layout ([563e257](https://github.com/liongalahad/nuviotv-morphe-patches/commit/563e257c6bf96f92fc29703419ab7403e8028a0f))

## [1.0.0-dev.13](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.12...v1.0.0-dev.13) (2026-08-05)

### 🐛 Bug Fixes

* intercept all Media3 subtitle cue groups ([c471059](https://github.com/liongalahad/nuviotv-morphe-patches/commit/c471059fa5db240437172799b41ed39b64f527f9))

## [1.0.0-dev.12](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.11...v1.0.0-dev.12) (2026-08-05)

### 🐛 Bug Fixes

* fetch release tags before semantic-release ([7e151f7](https://github.com/liongalahad/nuviotv-morphe-patches/commit/7e151f72a7786484912d049014080f1950ab87c3))
* fetch semantic-release channel notes ([68ac430](https://github.com/liongalahad/nuviotv-morphe-patches/commit/68ac4302a4131d5d8a8d2f62d65d28c624c31388))

## [1.0.0-dev.11](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.10...v1.0.0-dev.11) (2026-08-05)

### ✨ New Features

* support NuvioTV 0.8.2 and rating controls ([8eefa2c](https://github.com/liongalahad/nuviotv-morphe-patches/commit/8eefa2ce0ef0a3ae8f568cb29dfe8b4a6591f5bc))

## [1.0.0-dev.10](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.9...v1.0.0-dev.10) (2026-08-05)

### 🐛 Bug Fixes

* stabilize SDH dialog position ([2de520b](https://github.com/liongalahad/nuviotv-morphe-patches/commit/2de520b650a2066fd4f63225d5e4ad31b60de2c4))

## [1.0.0-dev.9](https://github.com/liongalahad/nuviotv-morphe-patches/compare/v1.0.0-dev.8...v1.0.0-dev.9) (2026-08-05)

### ✨ New Features

* rebrand source and add prerelease warning ([ddd9428](https://github.com/liongalahad/nuviotv-morphe-patches/commit/ddd9428f7febce0112c919beff399e50df560d1e))

## [1.0.0-dev.8](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.7...v1.0.0-dev.8) (2026-08-05)

### 🐛 Bug Fixes

* use Nuvio SDH choice dialog ([e9a9f85](https://github.com/liongalahad/nuviotv-patches/commit/e9a9f855bef80389d9663959f43b182f0103861c))

### ✨ New Features

* add three SDH cleanup modes ([9711232](https://github.com/liongalahad/nuviotv-patches/commit/971123200995d196e92e8f4ca4743840fe3b0972))

## [1.0.0-dev.7](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.6...v1.0.0-dev.7) (2026-08-04)

### 🐛 Bug Fixes

* restore full SDH annotation removal ([b498bf4](https://github.com/liongalahad/nuviotv-patches/commit/b498bf4a1292ddf9b6cace3ef9bc1611b21592ce))

## [1.0.0-dev.6](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.5...v1.0.0-dev.6) (2026-08-04)

### 🐛 Bug Fixes

* make local Morphe builds reproducible ([5adc26d](https://github.com/liongalahad/nuviotv-patches/commit/5adc26dc6b6b62afbd4e44bbbdcf6501d46675e4))

## [1.0.0-dev.5](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.4...v1.0.0-dev.5) (2026-08-04)

### 🐛 Bug Fixes

* integrate native Morphe subtitle settings ([4fd6897](https://github.com/liongalahad/nuviotv-patches/commit/4fd68972fe2b46e60f16d76fbf2d41ae8e1dab0b))

## [1.0.0-dev.4](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.3...v1.0.0-dev.4) (2026-08-04)

### ✨ New Features

* support official universal APK ([1eea66f](https://github.com/liongalahad/nuviotv-patches/commit/1eea66f4e8d16039abdf0bf7cd411e8f575defc8))

## [1.0.0-dev.3](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-08-04)

### 🐛 Bug Fixes

* open Morphe settings from TV rail ([6452d86](https://github.com/liongalahad/nuviotv-patches/commit/6452d86cbeb9f0b5e03a079b58c5f74d9b5e1a0e))

## [1.0.0-dev.2](https://github.com/liongalahad/nuviotv-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-08-04)

### 🐛 Bug Fixes

* select runtime patch bundle in CI ([b9c2ec2](https://github.com/liongalahad/nuviotv-patches/commit/b9c2ec2cc7df865f990e38ef2e349bec55b61ee8))

## 1.0.0-dev.1 (2026-08-04)

### ✨ New Features

* add isolated NuvioTV SDH patch workflow ([60a546b](https://github.com/liongalahad/nuviotv-patches/commit/60a546b45004d0c94f0e9e4b028184cc88c2595f))
