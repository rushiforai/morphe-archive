## 1.0.0 (2026-12-03)

### ✨ New Features

* add Clarify setting descriptions patch ([5428a76](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/5428a769d615bcbe4e10fa0d9dfcf78853d0eeed))
* Add Disable web browser patch ([ae7d82f](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/ae7d82ffbd32c91ed521ce8e419d7c94baec319c))
* add Don't steal audio focus patch ([dabdb06](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/dabdb065185a2d27b654e78cb0384592d1149cbe))
* Add Enable file logging patch ([125584f](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/125584fd1a5fc855740a2e66da216fc0ff8f9343))
* Add Fix recording storage detection patch ([377a93d](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/377a93d763dbb79ac13289f80c063738f3a66577))
* Add StationTV patch bundle ([28e10c4](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/28e10c4950e4d6cae4bebf72009917ab031a04bc))
* Clarify setting descriptions - state actual differences for device-unique settings and video decode ([293cfd1](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/293cfd1de0aab5c274a7589b7f9d14b83f8856f0))
* fabricate SdCardInfo from StatFs so recording can start ([35067dc](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/35067dcbfa58f45ecc9402f2bbe410070865fc95))
* Remove 3 patches, default debug displays on, add Disable reservation background services ([eea16b8](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/eea16b8eca08704d628ed3140dd347b25a224397))

### 🐛 Bug Fixes

* copy params to low registers before Fabricate guard checks ([fa0f4ca](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/fa0f4ca977f0eb759f5d8af286019e651030da1b))
* Correct appendChild lambda in storage permission patch ([cbf448d](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/cbf448d33f936e8beada20bd4ae854d1bebf2e59))
* give Fabricate SD card info skip label a target instruction ([449e542](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/449e5422021e99af6e681854db1f18efc6aba1ef))
* initialize FS recording once per process in a fresh directory ([52bb2fd](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/52bb2fdf1ef788cc112b1daf84d22cf99b2cc807))
* insert Fabricate prologue at index 0 so its skip label resolves correctly ([0045f73](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/0045f739c9c1772a542711b47ea5847f2ff2dab2))
* Make Enable file logging un-gate the release logger ([56578ee](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/56578ee0916ce6221aec7f9e801ab636c295b444))
* move recording storage target to app-private internal storage ([33c82f2](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/33c82f29d41eb8ea8797f643c10608035c9a48fb))
* point recording storage at the app-owned external files directory ([22b570b](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/22b570b9d8b05e1d7e65e3104f8edf978a141109))
* redirect FS internal dir away from stateful app_nvram ([430bfef](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/430bfef9257c88e573a72be40cb0152e5b221722))
* remove Dont steal audio focus and Enable camera launch patches ([0e742cb](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/0e742cbdbcb80bd0397ecb96f558ae2aa775dfe9))
* remove Grant storage permissions patch and shorten descriptions ([4a30d03](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/4a30d0323286455cdcac54a95d2f3b5aa4aa55b1))
* remove recording patches - PX01 native recording engine is a stub ([3800f65](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/3800f654051a87afc2cb4ecc85cc93611fb54ecd))
* remove Relax reception thresholds patch ([8bcfd70](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/8bcfd7072a4d27e676db95aac2d708ad31514fc9))
* remove Replace web pages patch, default Shorten reception refresh on ([cfb32b6](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/cfb32b6e120fea6fafdbbcb767ecd8fff1f5a629))
* Rewrite storage permission patch with the binary XML API ([867d8a3](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/867d8a3703ee29607d7feada04940ed001de9f3d))
* Trim Enable debug displays to the one live config key ([119c895](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/119c895e96ff013a5cd3a2baa14c54fedf3e09e0))
* Update README patch list to match the current bundle ([6046343](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/6046343a466f089c3a6f0024c18663cd1b09578c))
* use addFreeRegisters in Fabricate SD card info patch ([31f2213](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/31f2213c85c9841d228b9343a915ec1038012e1b))
* use implementation instructions in Don't steal audio focus patch ([29e8965](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/29e8965dab08312779cf71d3e51e575a04a07000))

## 1.0.0 (2026-12-03)

### ✨ New Features

* add Clarify setting descriptions patch ([5428a76](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/5428a769d615bcbe4e10fa0d9dfcf78853d0eeed))
* Add Disable web browser patch ([ae7d82f](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/ae7d82ffbd32c91ed521ce8e419d7c94baec319c))
* add Don't steal audio focus patch ([dabdb06](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/dabdb065185a2d27b654e78cb0384592d1149cbe))
* Add Enable file logging patch ([125584f](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/125584fd1a5fc855740a2e66da216fc0ff8f9343))
* Add Fix recording storage detection patch ([377a93d](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/377a93d763dbb79ac13289f80c063738f3a66577))
* Add StationTV patch bundle ([28e10c4](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/28e10c4950e4d6cae4bebf72009917ab031a04bc))
* Clarify setting descriptions - state actual differences for device-unique settings and video decode ([293cfd1](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/293cfd1de0aab5c274a7589b7f9d14b83f8856f0))
* fabricate SdCardInfo from StatFs so recording can start ([35067dc](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/35067dcbfa58f45ecc9402f2bbe410070865fc95))
* Remove 3 patches, default debug displays on, add Disable reservation background services ([eea16b8](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/eea16b8eca08704d628ed3140dd347b25a224397))

### 🐛 Bug Fixes

* copy params to low registers before Fabricate guard checks ([fa0f4ca](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/fa0f4ca977f0eb759f5d8af286019e651030da1b))
* Correct appendChild lambda in storage permission patch ([cbf448d](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/cbf448d33f936e8beada20bd4ae854d1bebf2e59))
* give Fabricate SD card info skip label a target instruction ([449e542](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/449e5422021e99af6e681854db1f18efc6aba1ef))
* initialize FS recording once per process in a fresh directory ([52bb2fd](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/52bb2fdf1ef788cc112b1daf84d22cf99b2cc807))
* insert Fabricate prologue at index 0 so its skip label resolves correctly ([0045f73](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/0045f739c9c1772a542711b47ea5847f2ff2dab2))
* Make Enable file logging un-gate the release logger ([56578ee](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/56578ee0916ce6221aec7f9e801ab636c295b444))
* move recording storage target to app-private internal storage ([33c82f2](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/33c82f29d41eb8ea8797f643c10608035c9a48fb))
* point recording storage at the app-owned external files directory ([22b570b](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/22b570b9d8b05e1d7e65e3104f8edf978a141109))
* redirect FS internal dir away from stateful app_nvram ([430bfef](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/430bfef9257c88e573a72be40cb0152e5b221722))
* remove Dont steal audio focus and Enable camera launch patches ([0e742cb](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/0e742cbdbcb80bd0397ecb96f558ae2aa775dfe9))
* remove Grant storage permissions patch and shorten descriptions ([4a30d03](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/4a30d0323286455cdcac54a95d2f3b5aa4aa55b1))
* remove recording patches - PX01 native recording engine is a stub ([3800f65](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/3800f654051a87afc2cb4ecc85cc93611fb54ecd))
* remove Relax reception thresholds patch ([8bcfd70](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/8bcfd7072a4d27e676db95aac2d708ad31514fc9))
* remove Replace web pages patch, default Shorten reception refresh on ([cfb32b6](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/cfb32b6e120fea6fafdbbcb767ecd8fff1f5a629))
* Rewrite storage permission patch with the binary XML API ([867d8a3](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/867d8a3703ee29607d7feada04940ed001de9f3d))
* Trim Enable debug displays to the one live config key ([119c895](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/119c895e96ff013a5cd3a2baa14c54fedf3e09e0))
* Update README patch list to match the current bundle ([6046343](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/6046343a466f089c3a6f0024c18663cd1b09578c))
* use addFreeRegisters in Fabricate SD card info patch ([31f2213](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/31f2213c85c9841d228b9343a915ec1038012e1b))
* use implementation instructions in Don't steal audio focus patch ([29e8965](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/29e8965dab08312779cf71d3e51e575a04a07000))

## [1.0.0-dev.24](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.23...v1.0.0-dev.24) (2026-12-03)

### 🐛 Bug Fixes

* Trim Enable debug displays to the one live config key ([119c895](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/119c895e96ff013a5cd3a2baa14c54fedf3e09e0))

## [1.0.0-dev.23](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.22...v1.0.0-dev.23) (2026-12-02)

### ✨ New Features

* Remove 3 patches, default debug displays on, add Disable reservation background services ([eea16b8](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/eea16b8eca08704d628ed3140dd347b25a224397))

## [1.0.0-dev.23](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.22...v1.0.0-dev.23) (2026-12-02)

### ✨ New Features

* Remove 3 patches, default debug displays on, add Disable reservation background services ([eea16b8](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/eea16b8eca08704d628ed3140dd347b25a224397))

## [1.0.0-dev.22](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.21...v1.0.0-dev.22) (2026-12-02)

### ✨ New Features

* Clarify setting descriptions - state actual differences for device-unique settings and video decode ([293cfd1](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/293cfd1de0aab5c274a7589b7f9d14b83f8856f0))

## [1.0.0-dev.21](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.20...v1.0.0-dev.21) (2026-12-02)

### ✨ New Features

* add Clarify setting descriptions patch ([5428a76](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/5428a769d615bcbe4e10fa0d9dfcf78853d0eeed))

## [1.0.0-dev.20](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.19...v1.0.0-dev.20) (2026-12-02)

### 🐛 Bug Fixes

* remove Relax reception thresholds patch ([8bcfd70](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/8bcfd7072a4d27e676db95aac2d708ad31514fc9))

## [1.0.0-dev.19](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.18...v1.0.0-dev.19) (2026-12-02)

### 🐛 Bug Fixes

* remove Dont steal audio focus and Enable camera launch patches ([0e742cb](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/0e742cbdbcb80bd0397ecb96f558ae2aa775dfe9))

## [1.0.0-dev.18](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.17...v1.0.0-dev.18) (2026-12-02)

### 🐛 Bug Fixes

* remove Replace web pages patch, default Shorten reception refresh on ([cfb32b6](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/cfb32b6e120fea6fafdbbcb767ecd8fff1f5a629))

## [1.0.0-dev.17](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.16...v1.0.0-dev.17) (2026-12-02)

### 🐛 Bug Fixes

* remove Grant storage permissions patch and shorten descriptions ([4a30d03](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/4a30d0323286455cdcac54a95d2f3b5aa4aa55b1))

## [1.0.0-dev.16](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.15...v1.0.0-dev.16) (2026-12-02)

### 🐛 Bug Fixes

* remove recording patches - PX01 native recording engine is a stub ([3800f65](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/3800f654051a87afc2cb4ecc85cc93611fb54ecd))

## [1.0.0-dev.15](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.14...v1.0.0-dev.15) (2026-12-02)

### 🐛 Bug Fixes

* copy params to low registers before Fabricate guard checks ([fa0f4ca](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/fa0f4ca977f0eb759f5d8af286019e651030da1b))

## [1.0.0-dev.14](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.13...v1.0.0-dev.14) (2026-12-02)

### 🐛 Bug Fixes

* insert Fabricate prologue at index 0 so its skip label resolves correctly ([0045f73](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/0045f739c9c1772a542711b47ea5847f2ff2dab2))

## [1.0.0-dev.13](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.12...v1.0.0-dev.13) (2026-12-02)

### 🐛 Bug Fixes

* give Fabricate SD card info skip label a target instruction ([449e542](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/449e5422021e99af6e681854db1f18efc6aba1ef))

## [1.0.0-dev.13](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.12...v1.0.0-dev.13) (2026-12-01)

### 🐛 Bug Fixes

* give Fabricate SD card info skip label a target instruction ([449e542](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/449e5422021e99af6e681854db1f18efc6aba1ef))

## [1.0.0-dev.12](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.11...v1.0.0-dev.12) (2026-12-01)

### ✨ New Features

* fabricate SdCardInfo from StatFs so recording can start ([35067dc](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/35067dcbfa58f45ecc9402f2bbe410070865fc95))

### 🐛 Bug Fixes

* use addFreeRegisters in Fabricate SD card info patch ([31f2213](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/31f2213c85c9841d228b9343a915ec1038012e1b))

## [1.0.0-dev.11](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.10...v1.0.0-dev.11) (2026-12-01)

### 🐛 Bug Fixes

* redirect FS internal dir away from stateful app_nvram ([430bfef](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/430bfef9257c88e573a72be40cb0152e5b221722))

## [1.0.0-dev.10](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.9...v1.0.0-dev.10) (2026-12-01)

### 🐛 Bug Fixes

* initialize FS recording once per process in a fresh directory ([52bb2fd](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/52bb2fdf1ef788cc112b1daf84d22cf99b2cc807))

## [1.0.0-dev.9](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.8...v1.0.0-dev.9) (2026-12-01)

### ✨ New Features

* add Don't steal audio focus patch ([dabdb06](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/dabdb065185a2d27b654e78cb0384592d1149cbe))

### 🐛 Bug Fixes

* use implementation instructions in Don't steal audio focus patch ([29e8965](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/29e8965dab08312779cf71d3e51e575a04a07000))

## [1.0.0-dev.8](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.7...v1.0.0-dev.8) (2026-12-01)

### 🐛 Bug Fixes

* move recording storage target to app-private internal storage ([33c82f2](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/33c82f29d41eb8ea8797f643c10608035c9a48fb))

## [1.0.0-dev.7](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.6...v1.0.0-dev.7) (2026-12-01)

### 🐛 Bug Fixes

* point recording storage at the app-owned external files directory ([22b570b](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/22b570b9d8b05e1d7e65e3104f8edf978a141109))

## [1.0.0-dev.6](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.5...v1.0.0-dev.6) (2026-12-01)

### 🐛 Bug Fixes

* Make Enable file logging un-gate the release logger ([56578ee](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/56578ee0916ce6221aec7f9e801ab636c295b444))

## [1.0.0-dev.5](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.4...v1.0.0-dev.5) (2026-12-01)

### ✨ New Features

* Add Enable file logging patch ([125584f](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/125584fd1a5fc855740a2e66da216fc0ff8f9343))

## [1.0.0-dev.4](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.3...v1.0.0-dev.4) (2026-12-01)

### ✨ New Features

* Add Fix recording storage detection patch ([377a93d](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/377a93d763dbb79ac13289f80c063738f3a66577))

## [1.0.0-dev.3](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.2...v1.0.0-dev.3) (2026-12-01)

### ✨ New Features

* Add Disable web browser patch ([ae7d82f](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/ae7d82ffbd32c91ed521ce8e419d7c94baec319c))

### 🐛 Bug Fixes

* Correct appendChild lambda in storage permission patch ([cbf448d](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/cbf448d33f936e8beada20bd4ae854d1bebf2e59))
* Rewrite storage permission patch with the binary XML API ([867d8a3](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/867d8a3703ee29607d7feada04940ed001de9f3d))

## [1.0.0-dev.2](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/compare/v1.0.0-dev.1...v1.0.0-dev.2) (2026-12-01)

### 🐛 Bug Fixes

* Update README patch list to match the current bundle ([6046343](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/6046343a466f089c3a6f0024c18663cd1b09578c))

## 1.0.0-dev.1 (2026-12-01)

### ✨ New Features

* Add StationTV patch bundle ([28e10c4](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/28e10c4950e4d6cae4bebf72009917ab031a04bc))

## 1.0.0-dev.1 (2026-12-01)

### ✨ New Features

* Add StationTV patch bundle ([a9d3b8b](https://github.com/SyameimaruKoa/stationtv-tweaks-patches/commit/a9d3b8bd9ebd5777052445912cbcb8e0d84c6da5))
