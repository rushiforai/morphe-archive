## 1.0.6 (2026-12-28)

Double-tap to like now reacts with your chosen emoji on eligible sent and received messages. To edit a sent message, press and hold it and choose **Edit**.

Targets Signal Android **8.39.5**.

## 1.0.5 (2026-12-28)

Targets Signal Android 8.39.5.

- Save view-once media automatically exports opened photos and videos on Android 10 and later.
- Double-tap to like adds a configurable emoji reaction for received messages. Choose **Double-tap emoji** in Morphe Manager before patching.
- Export a chat with media creates a ZIP for the selected conversation with a readable transcript, quoted replies, reactions, and locally available attachments.

## 1.0.4 (2026-12-22)

Update the Pure Black dark mode patch target to Signal Android **8.39.5**.

## 1.0.3 (2026-12-16)

### ✨ Changes

* Pin Signal Android target version to **8.38.5** ([0276a16](https://github.com/atharvsshete/lumen/commit/0276a1677a80b81643714ef46b5332aae60b0aa5))

## 1.0.2 (2026-12-16)

### ✨ Changes

* Rebrand patch bundle and repository to **Lumen** (`atharvsshete/lumen`) for multi-app Morphe patches ([c266425](https://github.com/atharvsshete/lumen/commit/c2664251471656d305307889ab1aa8717bd04042))

## 1.0.1 (2026-12-15)

### 🐛 Bug Fixes

* Fix Compose dark theme fingerprint order in `SignalThemeKt.<clinit>()` so all Jetpack Compose screens are patched consistently alongside XML views ([e2e31d9](https://github.com/atharvsshete/lumen/commit/e2e31d9cbeea242375cccd022fb4b709fa806146))
* Derive intermediate dark surface tokens from selected options and override Material 3 `m3_sys_color_dark_*` and remaining Signal night XML surfaces

## 1.0.0 (2026-12-15)

### ✨ New Features

* Add Pure Black dark mode patch for Signal Android ([35e67f3](https://github.com/atharvsshete/lumen/commit/35e67f3ff29339a1dac57d783ef903da9d93bc5e))
