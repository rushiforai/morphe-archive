# NuvioTV 1.1.1 validation

Tested on 27 November 2026 in Brisbane. GitHub identified NuvioTV 1.1.1 as the latest stable release. All five full APKs had package `com.nuvio.tv`, version code 1081 and the SHA-256 published for their ABI. Each of the five original DEX files matched its counterpart byte for byte across those APKs. [Official NuvioTV release](https://github.com/NuvioMedia/NuvioTV/releases/tag/1.1.1)

## Repository update verification, 2 December 2026

The beta.2 Android bundle passed local Manager import. Its public GitHub source metadata contained a timezone suffix that Morphe Manager 1.27.0 rejected. Beta.3 retains the same five patches and uses an offset-free date and time. CI checks the date format.

GitHub still identified 1.1.1 as the latest stable app release. All five cached official APKs matched their published SHA-256 digests. The generated patch catalog and the CI matrix agree on stable version 1.1.1, version code 1081 and the five retained patches.

| Artifact | SHA-256 |
| --- | --- |
| Android patch bundle `1.0.0-beta.2` | `a0febb545e1df3f8dd094706e0b2adaf8225be1c13c3bef04c0d7fd63b917eee` |
| Fresh Morphe Desktop universal TV APK | `8fa3b3348e935ec5d953150bca69ac6b845bf1f73091cc570c2baf0a0521e094` |
| Morphe Manager x86_64 TV APK | `e6257c40efaedda231071d0ed8b74095f9c4a71564aa3eb5a6a2cc7ca351945d` |

The patch bundle contains a 241,852-byte `classes.dex`. Morphe Desktop applied all five patches to the official universal APK. Android APK verification confirmed package `com.nuvio.morphe`, version code 1081, all four native ABIs, v2/v3 signatures, and 16 KiB alignment. All 1,147 ordinary APK contents matched the previous tested build byte for byte.

The fresh automated run passed 218 extension and nine patcher tests. Android lint completed with zero errors and 56 warnings. All 25 isolated applications of the same frozen Android bundle passed, one per patch and official APK variant. Each output passed its manifest and DEX checks and the applicable disassembled-hook checks.

- **Subtitles and player** — On `Television_4K` (API 36, x86_64), the fresh universal APK opened CC with a trackless H.264 video. Back returned focus to the import action, and importing the SRT displayed its cue and exactly one selected row. The same title restored its import. Another title showed only its own automatically loaded sidecar. None suppressed the cue and persisted across an app restart. Native delay and font-size controls responded to the remote. Turning SDH marking off changed the existing import label from English SDH to English. Switching to Libmpv kept native CC and omitted the import action.
- **Library Storage** — On `Shield_API30_QA` (API 30, x86), the fresh universal APK showed the permission-denied and private-folder options. With broad storage access granted on the disposable emulator, the path chooser verified its write probe. Library Storage showed the disposable video, selected its English sidecar, sought to a different frame, and returned to Storage. Cancelling Delete File preserved the video. Confirming removed the video and its matching subtitle, and kept an unrelated text file.
- **Downloads** — On the same Shield emulator, the source menu offered Play and Download. The transfer completed with the expected H.264 and English SRT bytes and a Downloaded badge on the exact episode. With the fixture server stopped, Play local file rendered the subtitle from disk and seeking displayed the later cue. Cancelling a slow transfer stopped the connection and left no partial download. Cancelling the completed episode's delete kept the files. Confirming removed its video, subtitle and badge and preserved the unrelated sentinel.
- **Android Manager and side-by-side install** — Morphe Manager 1.27.0 (Patcher 1.10.0) on the Pixel 10 API 37 emulator imported the local bundle and listed five selectable patches. All five succeeded against the official x86_64 APK. The signed export installed beside the official build on `AndroidTV_API36_QA`, and both package digests matched their respective input files. Both apps launched. In the Manager-built app, the native About page showed version 1.1.1, Privacy Policy, Support and Licenses. Morphe Playback, Subtitles and About all expanded. The Downloads list showed its empty state and the subtitle import switch responded to the remote. Library Storage played a fixture with visible cues from its same-folder `English.srt` and Back restored Storage.

The Manager-built app also responded to the D-pad capacity slider from 80% to 85% and back. The Allow local downloads and Autoplay local storage when available switches both changed and restored.

This rerun used synthetic media on Android TV emulators. Physical TV acceptance, reopening a deliberately hidden download-progress dialog, and Android Manager validation of a future public release asset are outside these results. Earlier removable media and Android document-provider results are recorded below. Raw evidence and APKs remain under the ignored `local/` directory.

## Same-folder subtitle update

The updated universal APK is Nuvio Morphe 1.1.1, package `com.nuvio.morphe`, version code 1081. It is 139,345,764 bytes with SHA-256 `f9f0784b41ace3f7519b3291295c4fd05b1d63f114d01d48ed1bc5fd779ac0e5`. The side-by-side app has the same signing certificate as the earlier test build. The universal APK applied all five patches, includes all four native architectures, and passed Android v2/v3 signature and 16 KiB alignment checks.

The original APK reproduced two problems. With English preferred, `ExactClip.eng.srt` appeared under Unknown and playback started with None selected. A differently named subtitle in a one-video folder could be missing from the player altogether. The update passes each file's display name and language to the native player. When normal subtitle preferences are enabled, the player can also select a single untagged local track after its normal language search finds no match. Explicit None, global None and forced-only mode retain the app's native behavior.

Each updated patch also applied independently to all five official APK variants. All ten isolated runs passed their manifest and bytecode inspections. The updated bundle passed 218 extension tests and 9 patcher tests. Android lint reported 0 errors and 56 warnings. Inspection resolved every Media3 member referenced by the three subtitle helpers against the official stable APK. The scanner tests cover opaque document IDs, folders with duplicate display paths, separate segmented bundles, matching episode names, and deletion that preserves unrelated files. The bundle is `1.0.0-beta.2` with SHA-256 `d3d6adff68df6c2230367403ec7a863c0ff0a350daf45aa679f0b486704db2e8` and a 241,852-byte primary DEX.

### Playback checks on the updated APK

| TV emulator | Playback result |
| --- | --- |
| AndroidTV_API28_QA, API 28 / x86 | A local English-tagged WebVTT rendered before opening the subtitle menu. Replacing it with one untagged WebVTT also displayed its distinct cue automatically. |
| Shield_API30_QA, API 30 / x86 | Played both a copied video from Library → Storage and an indexed download. The English SRT displayed its unique local cue while the add-on returned zero subtitle results and its remote SRT was unavailable. The offline test ran before the final folder-picker correction. Disassembly confirmed the final APK has identical instructions for download attachment, filename lookup, local sidecar configuration, and native track selection. |
| Television_4K, API 36 / x86_64 | With English preferred, fresh titles displayed both a generic `English.srt` and a sole untagged `FreeCaption.srt`. Explicit None removed the current cue. Global None kept both types off on new titles while their tracks remained available in the menu. |

A second folder-selection issue affected TVs where the standard Google and AOSP file pickers were absent. The picker now resolves a registered handler before launching it. On the final API 36 APK, a real Android DocumentsProvider returned a persistent read/write tree grant. After restarting the app, Library → Storage played `SafClip.mp4` and automatically displayed the cue from `English.srt`. Provider logs confirmed reads of both opaque document IDs. Setting Preferred Language to None and restarting the same signed app left the English track available in the subtitle menu and suppressed its cue during playback.

Each emulator's installed APK hash matched the updated universal APK. Earlier iterations of the fix also exercised switching between English, French and untagged subtitles, and verified two videos sharing a folder each exposed only their own tracks. Screenshots and player logs for this update are in `local/sidecar-fix/`.

## Original stable-port test APK

| Property | Verified value |
| --- | --- |
| Application | Nuvio Morphe 1.1.1, package `com.nuvio.morphe`, version code 1081 |
| Local file | `local/test-apks/Nuvio-Morphe-1.1.1-universal.apk` |
| Size | 139,341,668 bytes |
| SHA-256 | `b1cea4fa6eb9642d2ca7b9714b992f87ff8db88970e62d9b818c7f70a6332b08` |
| Native libraries | arm64-v8a, armeabi-v7a, x86, x86_64 |
| Signing and alignment | Android SDK verified v2 and v3 signatures with the project's local test certificate. The 16 KiB page alignment check passed. |
| Local patch bundle | Version `1.0.0-beta.2`, SHA-256 `b603625f419170bc0f39461566b3103fb1895f0ce22893ab6a60923774ba0a26`, 231,928-byte `classes.dex` |

The bundle version identifies this development build of the patches. Each patch advertises the exact stable app version 1.1.1 and version code 1081 for every supported ABI. All five were successfully applied to the delivery APK. The earlier 0.9.0-beta input matched zero patches. APK inspection confirmed the two retired patch implementations are absent.

The following results describe the original stable port and its test iterations.

## What was exercised

| Patch | Functional and visual evidence |
| --- | --- |
| Side-by-side installation | Installed and launched both the official app and Nuvio Morphe on the same TV emulator. Checked each app's identity, launcher and home screen. The patched About page retained its privacy entry, hid the upstream updater, and registered no updater jobs. |
| Local Media | Used the TV remote to open Library â†’ Storage, browse folders and start H.264 playback. Checked changing frames, player readiness and return to the library. A two-part video appeared as one item and played through a real part boundary. Deleting that bundle preserved an unrelated file. |
| Local Downloads | Downloaded direct H.264 from the native source picker. Inspected progress, completion, exact-episode badge, downloaded MP4 and preferred English SRT. In Manual mode the downloaded episode exposed Play local file and Delete local file on both the episode card and the resumed title. Played it with its sidecar, then deleted it and verified the unrelated file remained. |
| Allow Importing Subs from Local Storage | Opened the CC menu on a video with zero native subtitle tracks. Imported SRT using the TV Downloads fallback and a genuine Android file provider. Verified the rendered cue against the video timestamp, one selection tick, the saved filename, restoration on replay, independent same-name imports on two titles, and persistence of None. Switching to MPV hid the ExoPlayer import action. On the delivery APK, WebVTT, TTML and ASS each rendered its own fixture text. Media3 logged one cue per file and preserved the playback buffer. |
| Mark SDH Subtitles | The local English SRT with repeated annotations acquired the SDH label. The same file displayed English SDH, English, then English SDH as the setting was toggled on, off and on again. It continued to render while marking was off. The rendering check showed the expected cue text over the video. Tests cover explicit metadata in multiple languages, English content sampling, false positives and duplicate suffixes. |

The synthetic catalog and direct H.264 sources were served from the test host. Source and downloaded bytes were compared with SHA-256. TV screenshots, UI hierarchies and Media3 logs are kept locally under `local/port-1.1.1/` and `local/patches/local-downloads/screens/`. The delivered APK is signed for local installation.

## TV emulator coverage

All seven TV AVDs configured in this workspace were used with temporary, headless state. The other configured AVD is a phone. Functional and visual checks used combined APKs. The storage and download scenarios used a direct H.264 file, an English SRT, and controls navigated with the TV remote. Earlier iterations supplied the multipart, menu-deletion and offline-card regression evidence. All seven profiles installed the exact delivery APK and exercised it with real local or downloaded H.264. Television_4K used its indexed SD-card episode for the subtitle checks.

| TV profile | Android API / guest ABI | Observations |
| --- | --- | --- |
| Television_4K | 36 / x86_64 | Tested both subtitle picker routes, on-screen cues, selection persistence, switching player engines and toggling SDH. Selected a public SD-card directory through the TV UI, downloaded to it and replayed the indexed episode. Removing the card forced a new destination choice. Cancelling left internal storage untouched. The indexed episode played again after reconnecting. |
| AndroidTV_API36_QA | 36 / x86_64 | Launched both apps independently. Checked Morphe settings, stock About, the movie download control, the native manual-source episode action, the downloaded badge, local AVC playback and subtitle attachment. |
| Television_4K_Morphe_POC | 36 / x86_64 | Used a 3840 × 2160 display. Played a separate local file and downloaded an episode. Both the episode card and Resume dialog offered the exact local copy. Confirmed deletion removed the video and SRT and preserved the independent local fixture. |
| Stremio_Morphe_Public_QA | 36 / x86_64 | Used a 3840 × 2160 display. A movie download created the expected MP4 and SRT. Trying an HLS source for a different title showed the direct-HTTP guidance, created no index or media, and preserved the first title across restart. Played both the indexed movie and an independent file from Library → Storage. |
| Shield_API30_QA | 30 / x86 | Compared stock and patched Library. Played an ordinary and a two-part video. Checked cross-part seeks, end of stream and selective deletion. A delivery-build repeat verified the installed APK digest, a fresh download, matching video and subtitle hashes, moving frames on indexed playback, and Media3 attachment of the downloaded English sidecar. |
| Shield_Diagnostic_QA | 36 / x86_64 | Tested on the delivery APK. Scanned and played a local file, returned to Storage, then downloaded a second file through the native picker. Played and sought the indexed episode in Manual mode and checked its video and SRT hashes. |
| AndroidTV_API28_QA | 28 / x86 | An emulated FAT32 card was visible in the TV folder chooser. Android denied the public-folder grant and offered an app-private directory on the same card. The selected folder survived relaunch. Played and sought an ordinary file, downloaded and replayed an episode, then deleted the indexed video and subtitle while preserving the ordinary file. |

### Removable media

On API 36 the public folder was `/storage/0000-0000/NuvioStableQA`. On API 28 the first fallback was `/storage/4AB7-091C/Android/data/com.nuvio.morphe/files/Downloads`. A repeat with the delivered APK used a newly mounted card at `/storage/61A0-09F6/Android/data/com.nuvio.morphe/files/Downloads`. Android can remove files in those app-private directories when the patched app is uninstalled. The request to confirm this fallback now uses device-neutral wording.

The verified download was 16,090,018 bytes, SHA-256 `d986ce995dab3cff088adcc71c2049119af1a0b5d8209df9500550998b570b7c`. Its 487-byte English SRT was `21766baf78a723c6d2cc54762edf5d40171be82ea6195eae45ec7fea9c0b8670`. On the Shield-style API 30 emulator the separate two-part fixture had a real boundary at byte 4,046,848 and reached natural end at 60.043 seconds.

## Automated checks

All 25 isolated applications of the delivery bundle passed, one per patch and official APK variant. Each result contained exactly the requested patch. The inspections checked its manifest registration and DEX contract, plus disassembled hook instructions where specified.

The extension test suite passed 206 tests and the patcher suite passed 9, with zero failures, errors or skips. There were 52 subtitle-focused tests. Android debug lint reported zero errors and 56 warnings. The combined APK for every official variant applied all five patches, retained its expected native libraries and package identity, and passed v2/v3 signature and 16 KiB alignment checks.

## Hardware scope

The TV profiles use Android x86 or x86_64 system images. Shield-named profiles exercise those Android versions, settings and storage paths. Physical NVIDIA Tegra decoding, a real USB controller, Fire OS and an actual transfer larger than 4 GiB require hardware testing. The split-file emulator test used real video data and a small part boundary. ARM packages received patch and APK inspection coverage.
