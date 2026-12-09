# Morphe settings migration and composition

The v2.0.2 release targets Morphe Patches 2.5.0 and 2.6.0-dev.2. It builds with Gradle 9.9.3, the Morphe patches plugin 2.2.0, Patcher 2.8.2 and Android SDK 36 for the extension. SDK 36 retains the Android APIs used by the existing Robolectric tests.

Plugin 2.2.0 writes an index at `META-INF/morphe/patch-classes` and ships the patch classes as JVM bytecode and Android DEX. The supported minimums are Desktop 2.6.3 and Manager 2.10.2, the first stable versions of those tools with Patcher 2.8.2. In that Patcher release, the Desktop loader enumerates the class entries and the Manager loader enumerates the same entries and loads their DEX counterparts. The archive check verifies both forms for all four indexed classes. Manager compatibility was checked against its stable loader and the built archive.

## Publication

### v2.0.3

- [GitHub Release v2.0.3](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.0.3) was published by [release.yml](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48096689946) from `69e7b4c1e525c0411736451df4522a8d8e3c546b`. The release commit and tag point to `37138a9781428151d8173548fcfedd028ce5817f`, and the workflow backmerged that commit to `dev`.
- [`patches-2.0.3.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.0.3/patches-2.0.3.mpp) is 485,519 bytes with SHA-256 `ad03d04fc6985ecf1e1a2cbcb987a814e77cf3dcdc23c52de28a537ce847675e`. The downloaded asset matches the release archive. `gh attestation verify` verified its provenance against `release.yml` at the source commit, and the anonymous Morphe Manager source check passed.
- [Dev validation](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48095806119) passed. The [release verification archive](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48096689946/artifacts/16183707591) records 93 translation-core and 167 extension JVM tests with no failures, errors, or skips. The separate [main push validation](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48096680157) failed in `TranslationSchedulingContractTest.permanentlyBadPaidRepliesReachAnAbandonmentBudget` with an assertion caused by a `JSONException`. That test passed during release verification.

### v2.0.2

- [GitHub Release v2.0.2](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.0.2) uses the existing tag `v2.0.2` at `b8b91eefd2210a323f3fd853d4804d721ed46e49`.
- [`patches-2.0.2.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.0.2/patches-2.0.2.mpp) is 484,303 bytes with SHA-256 `61da6b5b830957a28e5dc9e6daa585d6ad684c4866aa440ab0deb0979be135ae`.
- The [recovery workflow](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47817381668) rebuilt from the tagged commit, verified the bundle, and published the attested bytes. Its comparison to the [original CI archive](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47813735540/artifacts/16057462365) found differences only in the build timestamps. [GitHub Build Provenance](https://github.com/YYDarlinker/morphe-ai-caption-translator/attestations/77480196) was verified for the downloaded release asset with `gh attestation verify`.
- The [original release workflow](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47813735540) pushed the release commit and tag before the remote rejected its Git notes ref.

## Settings and playback

- The settings patch writes `morphe_addon_prefs.xml` during execution. Morphe inserts `ai_caption_settings_screen` at **Playback → Captions → AI caption translation**, immediately after `morphe_captions_presentation`, in all three icon variants. The child uses `cap_ai_title` and `cap_ai_summary` and has no icon.
- The merge replaces declarations for the AI screen key and preserves other add-ons. The stock settings fixture receives the page in both settings fragments. Existing Morphe templates, including empty templates, suppress the stock fallback.
- Morphe's search index traverses the AI screen, indexes its titled settings and records its key in the navigation path.
- A committed native source track and an auto-translated selection with an authored target track both render in the AI overlay with zero model requests. Other auto-translated selections use the preferred source and model translation. Switching between valid tracks replaces the render session atomically and revokes the previous session's output.
- The active display session masks the whole native window, including native child views and Morphe's dual-caption overlay. The mask stays in place during source loading and retries, cue gaps, page changes, the 180 ms glyph transition, and temporary watch or Shorts layout transitions.
- Turning AI or native CC off, losing the committed track, leaving the supported player surface (including PiP), yielding to NekoCap, or reaching a terminal failure restores the original window alpha and requests a redraw. A first source render fault clears the overlay and retries with the mask held. A second fault before a successful draw ends display ownership.
- For Morphe Dual, the bridge resolves the logical primary when the committed track is a source carrier. A same-track selection replay preserves the session across signature and format changes. Timed Text observation is scoped to the current visit and committed revision and must match video, track ID, language, kind, name and target. A matching native primary request with fresh signature or PO Token parameters can update or wake an unfinished source load. Format-only and secondary requests cannot replace its URL.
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
