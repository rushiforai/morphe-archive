## [1.9.1](https://github.com/neoKushan/smortthings/compare/v1.9.0...v1.9.1) (2026-12-08)

### 🐛 Bug Fixes

* resolve CryptoManager via Hilt generatedComponent so extraction works on 1.8.55.6 ([1ec1555](https://github.com/neoKushan/smortthings/commit/1ec1555321f5e7c037355eea13a81af6e4a00cee)), closes [localthings#435](https://github.com/neoKushan/localthings/issues/435)

## [1.9.0](https://github.com/neoKushan/smortthings/compare/v1.8.1...v1.9.0) (2026-12-07)

### ✨ New Features

* add experimental Block Samsung telemetry patch ([64f15c7](https://github.com/neoKushan/smortthings/commit/64f15c7254352304c39c4a928dd579b7413ed839))

## [1.8.1](https://github.com/neoKushan/smortthings/compare/v1.8.0...v1.8.1) (2026-12-06)

### 🐛 Bug Fixes

* SmartThings 1.8.55.6 support — Samsung device gate slot moved mm.e → om.e ([d234f52](https://github.com/neoKushan/smortthings/commit/d234f524f7e30adb0642f1236c2f9e7b92e06f02))

## [1.8.0](https://github.com/neoKushan/smortthings/compare/v1.7.2...v1.8.0) (2026-12-06)

### ✨ New Features

* LAN OCF di resolution for TV/soundbar keys, with unmatched-key fallback ([51aede4](https://github.com/neoKushan/smortthings/commit/51aede41a0214fafe024b2c90b98f04babada7dd))
* resolve TV/soundbar cloud deviceId to OCF di via LAN OCF discovery ([235f4fb](https://github.com/neoKushan/smortthings/commit/235f4fb8fed9a5b6f22138baa10ada299ac0271f))
* show unmatched harvested keys as a clearly-labelled fallback ([4e6d0ba](https://github.com/neoKushan/smortthings/commit/4e6d0baec323c44ffe2635e956139aa0c4373d1b))

### 🐛 Bug Fixes

* bind Wi-Fi/subnet sweep, fix NearbyDeviceItem join, harden Tier-1 IP & cache ([6426a77](https://github.com/neoKushan/smortthings/commit/6426a777c184ffe039c6481c60f6a9acfead5313))

## [1.7.2](https://github.com/neoKushan/smortthings/compare/v1.7.1...v1.7.2) (2026-12-06)

### 🐛 Bug Fixes

* match cloud deviceId -> OCF di by normalised id (dashed or dashless) ([4a38c5c](https://github.com/neoKushan/smortthings/commit/4a38c5c2e6d4914e735b3bab8bcf97cb46916316))

## [1.7.1](https://github.com/neoKushan/smortthings/compare/v1.7.0...v1.7.1) (2026-12-05)

### 🐛 Bug Fixes

* log resolveDi scan (dbs, co-located UUIDs) to diagnose unresolved di ([7049589](https://github.com/neoKushan/smortthings/commit/7049589fe4f869b41662e467c8ca9ed6e16589f6))

## [1.7.0](https://github.com/neoKushan/smortthings/compare/v1.6.1...v1.7.0) (2026-12-05)

### ✨ New Features

* match TV/soundbar keys via cloud-deviceId -> OCF di resolution ([78ba91f](https://github.com/neoKushan/smortthings/commit/78ba91fa53924a87c8d917b303989b739ebfdbab))

### 🐛 Bug Fixes

* stop device discovery crashing on Samsung phones ([b675c64](https://github.com/neoKushan/smortthings/commit/b675c64308a081da1f1bcef895d5e3cc94445dd4))

## [1.6.1](https://github.com/neoKushan/smortthings/compare/v1.6.0...v1.6.1) (2026-12-05)

### 🐛 Bug Fixes

* log device id vs stored di(s) when a device shows no key ([c94869f](https://github.com/neoKushan/smortthings/commit/c94869fa8b2aea8962d7b2ed91bf7ed8db0ead8a))

## [1.6.0](https://github.com/neoKushan/smortthings/compare/v1.5.0...v1.6.0) (2026-12-05)

### ✨ New Features

* distinguish non-OCF devices in the no-key message ([f0e6e8b](https://github.com/neoKushan/smortthings/commit/f0e6e8b69852b21cce704ff04f6e735e88d6563b))

## [1.6.0](https://github.com/neoKushan/smortthings/compare/v1.5.0...v1.6.0) (2026-12-05)

### ✨ New Features

* distinguish non-OCF devices in the no-key message ([f0e6e8b](https://github.com/neoKushan/smortthings/commit/f0e6e8b69852b21cce704ff04f6e735e88d6563b))

## [1.5.0](https://github.com/neoKushan/smortthings/compare/v1.4.0...v1.5.0) (2026-11-27)

### ✨ New Features

* experimental "Install alongside SmartThings" side-by-side patch ([6ae6a2d](https://github.com/neoKushan/smortthings/commit/6ae6a2dbea9a4eb999924ca23db3893113570676))

## [1.4.0](https://github.com/neoKushan/smortthings/compare/v1.3.1...v1.4.0) (2026-11-23)

### ✨ New Features

* support SmartThings 1.8.54.23 and allow testing any build ([34261e6](https://github.com/neoKushan/smortthings/commit/34261e682fbd43d343a5cb5ffc222770720160e0))

## [1.3.1](https://github.com/neoKushan/smortthings/compare/v1.3.0...v1.3.1) (2026-11-22)

### 🐛 Bug Fixes

* avoid device-open crash on Samsung (skip signature-protected keyboard provider query) ([e36c3b7](https://github.com/neoKushan/smortthings/commit/e36c3b7e09276426dd672b5bded1822c436ebfc3))

## [1.3.0](https://github.com/neoKushan/smortthings/compare/v1.2.0...v1.3.0) (2026-11-22)

### ✨ New Features

* web-login patch also forces the Samsung Account SDK down the browser path ([e7703d9](https://github.com/neoKushan/smortthings/commit/e7703d9a7ed51643604bc76a2450517251363d4b))

## [1.2.0](https://github.com/neoKushan/smortthings/compare/v1.1.0...v1.2.0) (2026-11-22)

### ✨ New Features

* add opt-in 'Use web login on Samsung phones' patch ([6a1d2e8](https://github.com/neoKushan/smortthings/commit/6a1d2e85f0cab78c7228053c0625c9255967049f))

## [1.1.0](https://github.com/neoKushan/smortthings/compare/v1.0.1...v1.1.0) (2026-11-22)

### ✨ New Features

* add opt-in 'Allow install on Samsung phones' patch ([5d22268](https://github.com/neoKushan/smortthings/commit/5d222685a871f011307114601fdbf37f64cc45bd))

## [1.0.1](https://github.com/neoKushan/smortthings/compare/v1.0.0...v1.0.1) (2026-11-20)

### 🐛 Bug Fixes

* sign patch releases so Morphe can verify updates ([9f25d9c](https://github.com/neoKushan/smortthings/commit/9f25d9c3570a28b0b2370ebe320c4465e38392d3))

## 1.0.0 (2026-11-20)

### ✨ New Features

* LocalThings Owner PSK on the SmartThings device Edit screen ([c20c66a](https://github.com/neoKushan/smortthings/commit/c20c66ab1bcc427e6eb0908d558ab3074f56ae18))
