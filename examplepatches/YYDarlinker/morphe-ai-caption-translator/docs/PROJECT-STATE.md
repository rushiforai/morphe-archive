# Morphe settings migration and composition

The v2.0.2 release targets Morphe Patches 2.5.0 and 2.6.0-dev.2. It builds with Gradle 9.9.3, the Morphe patches plugin 2.2.0, Patcher 2.8.2 and Android SDK 36 for the extension. SDK 36 retains the Android APIs used by the existing Robolectric tests.

Plugin 2.2.0 writes an index at `META-INF/morphe/patch-classes` and ships the patch classes as JVM bytecode and Android DEX. The supported minimums are Desktop 2.6.3 and Manager 2.10.2, the first stable versions of those tools with Patcher 2.8.2. In that Patcher release, the Desktop loader enumerates the class entries and the Manager loader enumerates the same entries and loads their DEX counterparts. The archive check verifies both forms for all four indexed classes. Manager compatibility was checked against its stable loader and the built archive.

## Publication

- [GitHub Release v2.0.2](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.0.2) uses the existing tag `v2.0.2` at `b8b91eefd2210a323f3fd853d4804d721ed46e49`.
- [`patches-2.0.2.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.0.2/patches-2.0.2.mpp) is 484,303 bytes with SHA-256 `61da6b5b830957a28e5dc9e6daa585d6ad684c4866aa440ab0deb0979be135ae`.
- The [recovery workflow](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47817381668) rebuilt from the tagged commit, verified the bundle, and published the attested bytes. Its comparison to the [original CI archive](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47813735540/artifacts/16057462365) found differences only in the build timestamps. [GitHub Build Provenance](https://github.com/YYDarlinker/morphe-ai-caption-translator/attestations/77480196) was verified for the downloaded release asset with `gh attestation verify`.
- The [original release workflow](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47813735540) pushed the release commit and tag before the remote rejected its Git notes ref.

## Settings and playback

- The settings patch writes `morphe_addon_prefs.xml` during execution. Morphe inserts `ai_caption_settings_screen` at **Playback → Captions → AI caption translation**, immediately after `morphe_captions_presentation`, in all three icon variants. The child uses `cap_ai_title` and `cap_ai_summary` and has no icon.
- The merge replaces declarations for the AI screen key and preserves other add-ons. The stock settings fixture receives the page in both settings fragments. Existing Morphe templates, including empty templates, suppress the stock fallback.
- Morphe's search index traverses the AI screen, indexes its titled settings and records its key in the navigation path.
- Native draw suppression follows the active AI display session through page changes, cue gaps and the 180 ms glyph transition. The existing renderer attach hook registers each window. While AI owns drawing, the extension makes the whole window transparent, including native children and Morphe's official dual-caption overlay. Window visibility and layout remain available to YouTube and Morphe throughout.
- Turning off AI captions, selecting a native source, leaving the player, encountering a terminal failure or yielding to NekoCap restores the window's original alpha and invalidates it. The official dual-caption frame keeps updating in place and can draw immediately on release.
- For Morphe Dual, the bridge resolves the logical primary when the committed native track serves as its source carrier. A replay with the same track identity keeps the active session even if the URL signature or format changes. Timed Text wakes at most once per player visit and committed translated revision, using video, source language, kind, name, track ID and target. A native source selection delegates display to YouTube and Morphe and uses no model requests.
- The track bridge verifies that the model initializer and manual selection share the committed-track dispatcher. This supports the new initializer shape in 21.49.124. The Timed Text hook observes the same Cronet engine and URL through the official cookie wrapper. The flyout hook retains the official panel and updated insertion index.
- The independent settings dialog uses the selected locale for action direction and start/end spacing. The migration paths for 1.6.2 and 2.0.1 retain profile data and the AES-GCM Keystore alias.

## Verification on 2026-12-07

The candidate passed 93 translation-core and 159 extension JVM tests with zero failures, errors or skips. These cover the 135-row display timeline, all 16 original capture fixtures, the 1.6.2 and 2.0.1 profile and AES-GCM migration, bottom avoidance, the glyph transition, and native and official dual-caption ownership during re-enabling, page gaps and handoffs. The 49 Python contract tests, the published metadata check, the 14 locale catalogs, three settings resource fixtures and `:patches:buildAndroid` passed.

| Original YouTube APK | Official bundle | Desktop 2.6.3 `--validate` and APK rebuild | Settings XML | DEX audit |
| --- | --- | --- | --- | --- |
| 21.35.448 | 2.5.0 | Pass | 3 of 3 | Pass |
| 21.47.483 | 2.5.0 | Pass | 3 of 3 | Pass |
| 21.35.448 | 2.6.0-dev.2 | Pass | 3 of 3 | Pass |
| 21.49.124 | 2.6.0-dev.2 | Pass | 3 of 3 | Pass |

Each Desktop run selected Captions, Shorts autoplay, Mark as watched, Autoplay control and AI caption translator. The DEX audit checked the current window's draw and attach hooks, the reversible alpha mask and the official dual-caption primary-track and overlay methods. On-device playback with the new candidate remains open.

The frozen candidate is `build/verification/native-caption-ownership-a/patches-2.0.1.mpp` (484,303 bytes), SHA-256 `1fb2bf3719be7f9ebe705290b3d52a424dacde806f346de77f4514e68f101d3e`. The JVM and Python summary and the Desktop matrix receipt are under `validation/runs/native-caption-ownership-a/`. The four Desktop reports, decoded XML variants and DEX audits are under `work/upstream-2.5/native-caption-ownership-a-desktop/`.
