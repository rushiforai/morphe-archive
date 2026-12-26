## [1.8.13](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.12...v1.8.13) (2026-12-25)

### 🐛 Bug Fixes

* **protonvpn:** remove v11 override causing split tunneling crash ([fa8bf56](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/fa8bf56ecd7d95d0d56a88e89d54d871865e5768))

## [1.8.12](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.11...v1.8.12) (2026-12-25)

### 🐛 Bug Fixes

* **protonvpn:** match ez4.j signature and clear v11 default mask in domainSplitTunnelingRow ([245d325](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/245d325aa5a2a892abe62edb5970f0b64182b7a2))

## [1.8.11](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.10...v1.8.11) (2026-12-17)

### 🐛 Bug Fixes

* **protonvpn:** ensure v5 enabled flag is set before invoke-static/range in domainSplitTunnelingRow ([d6df0f7](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/d6df0f7e9f187f046aa0eb91578f70d86565d3a4))

## [1.8.10](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.9...v1.8.10) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** override feb.c() in p59.invokeSuspend so switch click triggers toggle ([2f6a116](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/2f6a116957ef2162b1fb0dd05685e3abf8e22ac8))

## [1.8.9](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.8...v1.8.9) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** use raw Smali descriptors Lkb0;, Lfeb;, Ly09; ([247bb48](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/247bb4886c38936df2564f2c7cda251ee07020eb))

## [1.8.8](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.7...v1.8.8) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** override feb.d() tier check in kb0.a to enable VPN Accelerator toggle ([8375b14](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/8375b14b7212cbdd78efde921d17c0156f45581f))

## [1.8.7](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.6...v1.8.7) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** use const/16 on lock flag slot in p59.invokeSuspend ([43d3589](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/43d35899f81497b236970c8fc67f2f0242dcd090))

## [1.8.6](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.5...v1.8.6) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** use built-in unlockUserSetting helper for VPN Accelerator ([2f4de53](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/2f4de53db19ba0770b1d6b64b13f36418c336e74))

## [1.8.5](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.4...v1.8.5) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** simplify UnlockVpnAcceleratorPatch to restriction guard only ([795f3b3](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/795f3b37216746e625081a5625e77d72724b6f23))

## [1.8.4](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.3...v1.8.4) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** use safe freeUserCheckFingerprint for VPN Accelerator ([4974b58](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/4974b58d32f31b9a7ab0cfa5d7bf3753f1c7d6e1))

## [1.8.3](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.2...v1.8.3) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** clear lock flag register directly in p59.invokeSuspend ([050579e](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/050579e0efa4798d255954fd532a2404e7fa002f))

## [1.8.2](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.1...v1.8.2) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** skip upsell rendering only on headline branch in yw7.C ([b372e97](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/b372e973d755bfc11d69d0befd05fb3fd940eafd))

## [1.8.1](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.8.0...v1.8.1) (2026-12-16)

### 🐛 Bug Fixes

* **protonvpn:** resolve startup crash in upsell and VPN Accelerator patches ([f17ecf2](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/f17ecf2ec79565cab6fcbea709dfcef04b25b2ef))

## [1.8.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.7.0...v1.8.0) (2026-12-16)

### ✨ New Features

* **protonvpn:** fix domain row click, hide upsell banner, and unlock VPN Accelerator ([19aa680](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/19aa680e014c6b3981a92598968194a7bc80e8fa))

## [1.7.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.6.0...v1.7.0) (2026-12-15)

### ✨ New Features

* **malwarebytes:** add Korean localization ([c59edd7](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/c59edd76487330f2348e5af6a4bc7642391616f1))

### 🐛 Bug Fixes

* **malwarebytes:** specify packageName and app name in Compatibility ([decf8e0](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/decf8e053ca455249d1c1927778a1a82832c0701))

## [1.6.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.5.1...v1.6.0) (2026-12-10)

### ✨ New Features

* add search button triggering p5 system-apps toggle refresh ([3c3c211](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/3c3c211e47c6f7936f7e2eebc8b3a0b91856009e))

## [1.5.1](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.5.0...v1.5.1) (2026-12-10)

### 🐛 Bug Fixes

* call Snapshot.sendApplyNotifications() and subscribe LazyList lambda ([1e5b8ea](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/1e5b8ea8525d193640af9ce9b3fbea3b655a7094))

## [1.5.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.4.1...v1.5.0) (2026-12-10)

### ✨ New Features

* use Compose MutableState subscription for instant search recomposition ([77ecbb8](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/77ecbb8f2346f0e4afcb590abbc8e2747d84a30b))

## [1.4.1](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.4.0...v1.4.1) (2026-12-10)

### 🐛 Bug Fixes

* invoke ay7.d() for Compose invalidation and restore original th9 lists ([0b878cc](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/0b878cc98f8d711e82b4e60955aab8dee094b8c9))
* typo WeakWeakHashMap -> WeakHashMap ([10a9925](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/10a9925f8bd32715447003a15a05770b2523a9ab))

## [1.4.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.3.3...v1.4.0) (2026-12-10)

### ✨ New Features

* capture ay7 RecomposeScope after endRestartGroup for live filtering ([ae45fd5](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/ae45fd52349927b6ccfce18fea93528ea25ee301))

## [1.3.3](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.3.2...v1.3.3) (2026-12-10)

### 🐛 Bug Fixes

* remove premature Composer.s() call causing group stack underflow ([9b7295b](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/9b7295bd5b13a1cd22c7adcd770857cb8a0bfdfa))

## [1.3.2](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.3.1...v1.3.2) (2026-12-10)

### 🐛 Bug Fixes

* clone MutableMethodImplementation with +2 registers for ot4.p ([a34a1e9](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/a34a1e92c5dff47cca8600fa43fde1c3853bcc06))
* restore valid ot4.p hook and guard initial empty query ([409bc4b](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/409bc4bc8be687e871c3568eeadd57c626ee3dfc))

## [1.3.1](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.3.0...v1.3.1) (2026-12-10)

### 🐛 Bug Fixes

* use move-object/from16 for high parameter registers in ot4.p ([d472e27](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/d472e271ab151db75830aea36356bfe3b6255bf2))

## [1.3.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.2.0...v1.3.0) (2026-12-10)

### ✨ New Features

* hook ot4.p Compose render state and trigger RecomposeScope invalidation ([c950042](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/c9500425f935967ce5f07d1be546cba85c3703d4))

## [1.2.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.8...v1.2.0) (2026-12-10)

### ✨ New Features

* capture ek9 state flows to trigger live list filtering ([9daa107](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/9daa10729e7de58abc15e6ad539b987253654d60))

## [1.1.8](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.7...v1.1.8) (2026-12-10)

### 🐛 Bug Fixes

* remove bi9 hook to prevent BooleanConstant VerifyError ([7b6f87c](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/7b6f87c91ddd3f636deddab0bc7113f55c4dad55))

## [1.1.7](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.6...v1.1.7) (2026-12-10)

### 🐛 Bug Fixes

* filter th9 state rows and adjust search overlay position ([3d4cd14](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/3d4cd14336212737f80889f2d03d5d654d928e76))

## [1.1.6](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.5...v1.1.6) (2026-12-10)

### 🐛 Bug Fixes

* trigger release for decorView search overlay ([93f7094](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/93f7094ec4ce8e5c08a6faf6785747ef93b500e0))

## [1.1.5](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.4...v1.1.5) (2026-12-10)

### 🐛 Bug Fixes

* attach split tunneling search overlay via decorView post ([fcb183d](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/fcb183da40bcaa97b09f92227421f55d8062e8bb))

## [1.1.4](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.3...v1.1.4) (2026-12-09)

### 🐛 Bug Fixes

* move attachSearchOverlay hook to index 0 in onCreate ([6f7744f](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/6f7744ff08150cabe759092266ada47faa5247fc))

## [1.1.3](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.2...v1.1.3) (2026-12-09)

### 🐛 Bug Fixes

* pass p0 explicitly to attachSearchOverlay to avoid v3 String clash ([705d728](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/705d72815ff4e61ce4840b12ec49a966e7ef1b37))

## [1.1.2](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.1...v1.1.2) (2026-12-09)

### 🐛 Bug Fixes

* handle all return sites and register mapping in SettingsSplitTunnelAppsActivity ([4522f38](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/4522f38f4a7b1ab27fefe9eed42badff84448261))
* handle all return sites and register mapping in SettingsSplitTunnelAppsActivity ([155dda3](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/155dda377e1e08c076d5573c4e6d172f737296f6))

## [1.1.1](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.1.0...v1.1.1) (2026-12-09)

### 🐛 Bug Fixes

* resolve register indexing in split tunneling search patch ([405342f](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/405342fd5d6bfdd19783f2c3a4778ce960418371))

## [1.1.0](https://github.com/chriskim121225-ui/Cat-s-Patches/compare/v1.0.0...v1.1.0) (2026-12-09)

### ✨ New Features

* relax home upsell fingerprint for Proton VPN 5.22.38.0 ([8c3a22b](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/8c3a22b1ee3457e5dbfd1b60bbb1fd32927c5dbb))

## 1.0.0 (2026-12-09)

### ✨ New Features

* add split tunneling search and 5.22.38+ upsell hide ([11930d6](https://github.com/chriskim121225-ui/Cat-s-Patches/commit/11930d6ebb57af5a865987f5b0ebeda57e54692d))
