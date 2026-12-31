# Changelog

## 1.0.1 (2026-12-30)

* Signed the Morphe bundle with Ed25519. Check fingerprint `2276 b684 c192 8653` before trusting the source.
* Updated Bouncy Castle, Guava, jose4j, JDOM and Commons Lang on the build and patching classpaths. See AUDIT.md for remaining release tooling advisories.
* Kept the same 15 patches, defaults and Android extension as v1.0.0.

All 64 local unit tests and 27 patching checks passed. This release has not been tested on a phone.

## 1.0.0 (2026-12-29)

### ✨ New Features

* add DeLens patches ([a4e1fca](https://github.com/jxjoel/delens/commit/a4e1fca694e53618e2805088104d617813484981))

## 0.1.0-dev.10

- Change the default DeLens ID to `app.lensenhanced.delens`.
- Prepare a manual release workflow and source registration.

## 0.1.0-dev.9 · Private audit candidate

- Remove an unused stock handoff path and update the host test JSON parser.
- Restore missing annotations attribution and sources. Normalize the Windows wrapper in Git.
- Cover every patch alone and extend checks for consent, links and grants.
- Document privacy boundaries and outstanding [release risks](AUDIT.md).

## 0.1.0-dev.8

- Add Change package name with the editable DeLens ID, app label and
  package-specific permissions, provider addresses and internal intent.
- Pre-select every patch except Advanced → Offline only.
- Start with Google Lens when available and preserve saved destinations.

## 0.1.0-dev.7

- Show a persistent Liquid glass switch in Settings only when the optional
  patch is installed. Start enabled for patched builds.
- Give camera controls a visible tint and brighten the local backdrop behind
  the translucent review sheet. Keep the camera feed and crop unchanged.

## 0.1.0-dev.6

- Optional Liquid glass (translucent fallback) appearance patch. Off by default.
  Uses native translucent fills and outlines without Compose or shader effects.

## 0.1.0-dev.5

- Material 3 styling for camera controls, review, dialogs and settings. Lucide
  icons, consistent touch targets and native motion with system animation scale.
- Theme and accent choices apply in place. Six fixed palettes plus supported
  Android 12+ system palettes. The previous AMOLED option sets the initial theme.
- No new providers, permissions, network clients or capture modes.

## 0.1.0-dev.4

- Local camera starts on launch with a provider switcher, torch, gallery and
  round capture control. Review uses the same oriented frame as the preview.
- The optional Google Lens patch shares only the reviewed JPEG on Search.
- Offline QR and barcode scan runs automatically on camera frames and saved
  images. A result chip replaces the scan button. Links need an explicit tap.

## 0.1.0-dev.3

- Open validated results in a Custom Tab using Brave or the default browser.
  Request a resizable sheet with slide transitions and retain the current
  crop on return. Search shows progress and ignores duplicate taps. A failed
  tab launch can be retried without repeating the upload.

## 0.1.0-dev.2

- Full-screen review for shared, picked or captured photos. Drag the crop on
  the image, choose a patched provider in the bottom sheet and tap the named
  Search button to submit. The gear holds settings. Yandex transport and
  result parsing are unchanged.
- Optional **Allow screenshots** patch for review, dialogs and local capture.
  Off by default. It also permits screen recording where Android allows it.

## 0.1.0-dev.1

First experimental Lens launcher bundle. Adds local review and explicit
destination selection, direct Yandex and experimental Bing adapters, an
optional manual TinEye link, the private native Lens path, metadata removal,
local cropping and scaling, local rear-camera capture, ZXing scanning, strict
and offline manifests, targeted telemetry reduction and review appearance
options. No Google app patch. See STATUS.md for evidence and limitations.
