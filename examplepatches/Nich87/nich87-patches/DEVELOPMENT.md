# Development

## Prerequisites

- JDK 21 for Gradle, matching the upstream release workflow.
- Android SDK Platform 36, Android SDK Build Tools 36.0.0, and an Android NDK
  installation (for compiling `libvoidhack_usb_audio.so`). The Morphe extension
  plugin currently selects `compileSdk = 36`.
- Git, GitHub CLI, and a GitHub account with access to GitHub Packages.
- Optional: Android Studio or IntelliJ IDEA with Kotlin support, jadx,
  apktool, and ADB for work on actual applications.
- Node.js and npm are needed for release automation, not a local `.mpp`
  build. GitHub Actions installs them in the existing workflow.

Set `ANDROID_HOME` to your SDK installation, or set `sdk.dir` in ignored
`local.properties`. Do not commit a machine-specific SDK path.

## Authentication and building

Public packages on GitHub Packages also require authentication:

```sh
gh auth login --hostname github.com --scopes read:packages
# For an already authenticated account:
gh auth refresh --hostname github.com --scopes read:packages

git switch dev
./scripts/gradle.sh buildAndroid
```

`scripts/gradle.sh` forwards Gradle arguments and reads the token directly
from GitHub CLI. Existing `GITHUB_ACTOR` and `GITHUB_TOKEN` environment values
take precedence. The token is not written to a project file or passed as a
command-line property.

The default Gradle cache is `${TMPDIR:-/tmp}/nich87-patches-gradle-${UID}`.
Temporary caches may disappear after a reboot; Gradle will download
dependencies again. Set `GRADLE_USER_HOME` to a private, persistent directory
if preferred. Any `gpr.user` or `gpr.key` properties there must be current
because the upstream plugin reads those properties before environment
credentials.

The underlying upstream command is still `./gradlew buildAndroid`. It works
when the Gradle user home has valid `gpr.user` / `gpr.key` properties or when
`GITHUB_ACTOR` / `GITHUB_TOKEN` are set without conflicting Gradle properties.
Use the wrapper rather than the system `gradle` installation.

The bundle is `patches/build/libs/patches-<version>.mpp`. A successful
`buildAndroid` adds `classes.dex` for Android; an ordinary JVM build alone
does not prove the Android bundle was produced.

## Loading and testing patches

Download the official Morphe Desktop release into ignored `.local/tools/`
or use an existing installation. Check its `--help` for the current listing
and patching commands. Desktop `v1.20.0` is compatible with the pinned Patcher:

```sh
mkdir -p .local/tools
gh release download v1.20.0 --repo MorpheApp/morphe-desktop \
  --pattern 'morphe-desktop-1.20.0-all.jar' --dir .local/tools
java -jar .local/tools/morphe-desktop-1.20.0-all.jar --help
java -jar .local/tools/morphe-desktop-1.20.0-all.jar list-patches \
  --patches patches/build/libs/patches-1.0.0.mpp \
  --with-packages --with-versions
```

Select the actual `.mpp` filename for the version being built.
Desktop `v1.20.0` and this project both use Patcher `2.1.0`. Use a compatible
Desktop/Patcher version when upgrading `gradle/libs.versions.toml`.
Load the local `.mpp` before testing it on a
target APK. Do not run `generatePatchesList` merely to validate loading:
that task replaces the release-managed `patches-list.json`.

The Apple Music patches target `com.apple.android.music` 7.0.0 (1614),
7.0.1 (1622), 7.0.2 (1624), and 7.0.3 (1626). Their tested input is an APK
merged from an arm64 split set. Merge APKM or XAPK splits before applying the
patches. Each patch can be selected independently.
Android 13+ provides live refraction. Older versions retain the native blur;
that fallback has not been verified on a device.

### Audio quality signal path & USB DAC bit-perfect output

Audio quality inspection and USB DAC playback are split into two independently
selectable patches sharing an internal sheet/observation base (`AudioQualityBasePatch`):

- **`Audio quality signal path`** (`default = true`) replaces Apple Music's
  plain audio-quality alert on the Now Playing screen (when tapping the Lossless
  or Hi-Res Lossless badge, and makes the Dolby Atmos badge tappable as well)
  with a read-only dark bottom sheet. It does not intercept `DefaultAudioSink`
  playback or bundle `libvoidhack_usb_audio.so`. **Current Output** identifies
  the active route, **Output Paths** lists OS/HAL routes, and the 3-stage
  signal path shows:
  - **Source**: track quality tier (Hi-Res Lossless, Lossless, Dolby Atmos, Dolby
    Audio, High Quality / High Efficiency AAC), codec (`ALAC`, `E-AC-3 JOC`,
    `AAC`, etc.), bit depth, sample rate, channel layout, bitrate, and catalog
    Hi-Res availability.
  - **Playback device**: device name, live `AudioTrack` / `DefaultAudioSink`
    output format, Android AudioFlinger native HAL sample rate, Android 13+ direct
    playback / Android 14+ `AudioMixerAttributes` (Bit-Perfect / Direct / Mixer /
    Bitstream Passthrough), and Sound Check / EQ status.
  - **Connected output device**: dynamically identified routed hardware (USB
    DAC / USB Audio, Bluetooth A2DP / LE Audio, 3.5mm wired headphones / line
    out, HDMI / ARC / eARC, Optical S/PDIF, built-in speaker, or remote Cast)
    with device product name, effective output format, supported capabilities,
    live hot-plug updates, and optional Bluetooth A2DP codec detection
    (`ACTION_CODEC_CONFIG_CHANGED` with `BLUETOOTH_CONNECT`).
- **`USB DAC bit-perfect output`** (`default = false`) enables USB DAC output
  controls inside the Now Playing audio quality sheet (`Output Options`) and
  adds the `DefaultAudioSink` / `NoisyAudioReceiver` hooks and native library:
  - **USB Bit-Perfect (Android)** uses `MIXER_BEHAVIOR_BIT_PERFECT` (or native-rate
    USB mixer attributes) when the Android 14+ USB HAL supports it.
  - **USB Direct** is opt-in and experimental. Its userspace UAC 1.0 / UAC 2.0
    driver (`libvoidhack_usb_audio.so`, adapted from the MIT-licensed
    `decent-usb-audio-driver` in `Ma145/decent-player`) sends music PCM directly
    to the DAC. When the DAC exposes UAC hardware volume, its gain follows
    Android's media volume and can be adjusted in the sheet.
  - USB Direct playback and reconnection were verified on Apple Music 7.0.3 with
    a UAC 1.0 DAC. UAC 2.0 clock validation is covered by host tests.

### LRCLIB lyrics

`LRCLIB lyrics` loads synced and unsynced lyrics from LRCLIB, per-song local
LRC files, an auto-matched local LRC folder, or directly pasted plain-text/LRC
lyrics (even for tracks without official or LRCLIB lyrics). It provides a
source indicator pill (`Official` / `LRCLIB` / `Local`) and Lyrics Source sheet
for per-song manual search/overrides, millisecond timing offsets, and LRC
export, and bundles internal scroll-sync recovery after manual scrolling.

### On-device pronunciation guides

`On-device pronunciation guides` is an opt-in patch (`default = false`) that
works standalone on Apple Music official/custom lyrics or together with
`LRCLIB lyrics` and `Lyrics editor`. Enable **Generate pronunciation guide**
in Settings, then select **Show Pronunciation** in Apple Music's playback
lyrics controls. Apple Music's existing pronunciation guides take precedence.
Missing readings are generated on-device using Kuromoji IPADIC for Japanese and
Android ICU for supported scripts. For Japanese lyrics containing kanji,
download the 13.3 MB Kuromoji IPADIC dictionary once from Settings. The app
verifies the archive's SHA-256 and reads the dictionary entries from
app-private storage so subsequent Japanese readings work offline.
Readings are approximate, especially for names and unusual spellings. The
original lyrics and their timing are preserved. In word-synced Japanese lyrics,
generated readings appear on a separate row and highlight at the corresponding
source timings; a reading spanning multiple source segments uses their combined
interval, and unaligned rows highlight with the active line. The pronunciation
menu shows the source of the guide.

### Lyrics editor

`Lyrics editor` is a standalone Apple Music patch (`default = true`) that can
be used alone on Apple Music official/custom lyrics or alongside `LRCLIB
lyrics` and `On-device pronunciation guides`. Long-press any lyric line (or
open the Lyrics Source sheet when `LRCLIB lyrics` is also enabled) to launch
the full-screen Apple Music-native Lyrics Editor. It supports batch editing, a
docked live playback bar with tap-to-sync, unsynced-to-synced conversion,
per-line and cascade/batch timing shifts, automatic detection and manual
insertion of interludes (including animated native three-dot indicators for
interludes `>= 2.5 s` mid-song and `>= 3.0 s` intro), line
splitting/insertion/deletion, find & replace, bulk text/LRC editing, undo/redo,
direct LRC export from the editor's `More` menu, and one-tap restore to
original. When `On-device pronunciation guides` is not installed or disabled
and the current track has no existing readings, Romaji/pronunciation editing
tabs and actions stay hidden automatically. Changes are stored locally per
lyric source document, remain backwards compatible with legacy per-line edits,
and bundle internal scroll-sync recovery after manual scrolling.

### On-device vocal separation

Enable `On-device vocal separation` for a merged arm64 Apple Music 7.0.0
(1614), 7.0.1 (1622), 7.0.2 (1624), or 7.0.3 (1626) APK. Tap the microphone
above the lyrics screen's playback controls.
Select `Prepare model` to download the approximately 30 MB UVR-MDX-NET 3 model.
After preparation, drag the vertical slider between accompaniment, the
original mix and isolated vocals.

Ultimate Vocal Remover and its core developers Anjok07 and aufr33 provide the
model under MIT terms. The downloaded file is verified against the SHA-256 of
the original release's `UVR_MDXNET_3_9662.onnx`. [UVR license and credits](https://github.com/Anjok07/ultimatevocalremovergui#license)

Separation runs on-device for decoded PCM (mono, stereo, and multichannel
surround / Dolby Atmos up to 24 channels, including 5.1, 7.1, 5.1.4 and 7.1.4)
at 24, 32, 44.1, 48, 88.2, 96, 176.4 and 192 kHz. For Dolby Atmos
(`audio/eac3-joc`) and Dolby Audio (`audio/eac3`, `audio/ac3`, `audio/ac4`)
played through `SVMediaCodecAudioRenderer`, encoded bitstream passthrough is
bypassed when the device provides a platform `MediaCodec` decoder so decoded
PCM flows through `SingAudioProcessor`; multichannel streams run one MDX-Net
pass on the stereo downmix and apply per-bin Wiener masks to all audible
non-LFE channels (skipping silent channels) to preserve spatial placement and
subwoofer bass without extra neural inference passes. On first model preparation, calibration prefers GPU-free low-load CPU
(2 threads at `nice +6`, escalating to 4 threads if needed) whenever CPU
inference comfortably meets real-time, avoiding shared mobile GPU contention
with `SurfaceFlinger` and system UI rendering. Only when CPU alone exceeds the
real-time budget does Android 10+ probe hardware accelerators (NNAPI FP16 with
CPU disabled, then WebGPU over Vulkan batched with `maxNumPendingDispatches=16`
and capped at 1.2 s) against the CPU reference output, caching the verified
backend per OS build, blocking accelerators that fail or crash natively, and
falling back to CPU at runtime on failure. Memory pattern allocation is disabled
to avoid duplicate large buffers while keeping the CPU/NNAPI arena warm during
playback to prevent per-window page-fault stalls. Playback paces output frames
against decoded input to preserve lookahead pipelining across 1024/1536-frame
decoder chunks, seamlessly streams original audio if an inference window ever
runs late, and pauses inference when the mix remains at `Original mix`. The model
receives a 44.1 kHz copy of the decoded audio. The estimated vocals are
converted back to the original sample rate before mixing, so playback retains
its original rate and frame count. The first processed audio requires a window
of approximately 5.92 seconds. Other formats use the app's normal audio path.

### Liquid Glass rendering

The bottom tabs and mini-player use the active, untinted Regular material
from iOS 26 beta 2 (`23A5276f`) as their reference. `GlassPyramid` crops the
live Apple Music backdrop, prepares a quarter-resolution base, and repeatedly
halves it with the recovered 13-sample filter. `GlassShaders` evaluates a
continuous-corner signed distance field and blends adjacent blur levels at
the inner and outer refraction coordinates. The face, ambient bleed and
shadow use the recovered size and color equations.

The selected tab uses separate backdrop refraction and lifted-content warp.
The shape field blends toward circular ends as the bounds narrow. The
backdrop refraction tapers at the lens centerline, where the sampling
direction changes sides. The renderer uses the Android tab views and springs
with RenderNode sampling and compositing. The centerline taper, highlight
settings and chromatic edge are Android adaptations.
Fidelity depends on the Android backdrop boundaries and on the material the
iOS compositor selected for the reference frame.

### Library metadata repair

`Repair Japanese library metadata` is a separate Apple Music patch.
It adds a settings entry that scans existing cloud library items, compares
their exact catalog IDs with Japanese catalog data, and previews metadata
changes before selected or bulk repair. Playlist-only items are excluded.
The default view shows suspected romanization in titles, artists or albums;
disabling its filter also shows candidates with differences in other fields.
Candidates start unselected, and search includes current and proposed values.

The repair updates existing cloud items through the app's authenticated DAAP
transport. It does not remove or add library items. Before writing, it checks
the account/library identity and the reviewed values; after writing, it reads
the server values again. A stopped batch finishes verification of its current
request and leaves subsequent items unprocessed. No credentials are extracted
or stored by the extension.

After cloud verification, the selected catalog item is refreshed in the native
local library with cloud-library addition disabled. This keeps the Android
library view consistent after metadata imports. On the tested sample, the
existing persistent ID, added date and play count were preserved. A local
refresh failure is reported separately from a verified cloud save.

The field registry covers titles, artists, albums, album artists, composers,
genres, their sort names, works, movements, grouping, comments, release year,
track/disc numbers and counts, BPM, and movement numbers/counts. A field is
offered only when the exact catalog item supplies a nonempty replacement.
Rich catalog fields are used only when their names agree with the forced
Japanese lookup. Missing data is not invented or used to clear existing
values. Play counts, ratings, favorites, membership and asset identifiers are
outside the writable registry. The transport uses private app APIs, so a new
Apple Music version requires fresh compatibility and server verification.

UI brief: review possible name changes, select songs, then verify the cloud
save. Layout: a full-screen native page with fixed toolbar, search/filter and
repair action; the candidate ListView owns the remaining vertical area.
Expanded details stay inside that list; the confirmation page has one
ScrollView. It reuses the app's SF fonts, native icons and semantic color
resources in both themes. The normal scrollbar sits outside row controls;
fast scrolling is disabled so its touch area cannot cover disclosure buttons.
Text controls use small software layers to avoid disappearing cached text
after list invalidations on the tested Android renderer; the list remains
hardware accelerated.

### Unavailable library tracks repair

`Repair unavailable library tracks` is a separate Apple Music patch modeled on
`Repair Japanese library metadata`. It adds a settings entry that scans the
native local library and editable user playlists for tracks that have become
unavailable in the user's region (`!isAvailable() || !isPlayableContent()`).

For each unavailable track, it resolves playable replacements across three
tiers via Apple Music's authenticated AMP catalog API (`amp-api.music.apple.com`):

- **Apple match (`filter[equivalents]`)**: Apple Music's official catalog
  equivalents mapping for the active storefront (the same automatic resolution
  Replay uses).
- **Same master (`filter[isrc]`)**: other playable album editions sharing the
  exact same ISRC master recording, allowing users to compare and switch
  between editions (for example, an EP vs a compilation album) before repairing.
- **Catalog match (`/search`)**: fallback catalog search for tracks without an
  official equivalent, ranked by title, artist, and duration while penalizing
  mismatched variants (instrumental, off-vocal, live, remix, TV size).

Users review side-by-side metadata, original vs replacement album artwork,
duration deltas, affected playlists, and alternative album editions in a
full-screen native UI, and can audition replacement candidates in-place via
Apple Music's catalog audio preview before confirming. Selected repairs add
the chosen playable version to the library (or reuse an existing playable
library copy), restore favorite/like state, replace unavailable tracks
in-place inside affected editable playlists via `SVPlaylistEditSession` without
disturbing track order, and optionally delete the verified original unavailable
items from the library so changes sync to iCloud Music Library.

### Classic playlist collage artwork

`Classic playlist collage artwork` (`default = false`) is an Apple Music
bytecode patch that restores classic 4-up track collage artwork when creating
playlists instead of Apple Music's client-generated title-gradient covers:

- Prevents playlist sessions from writing the deferred auto-generation recipe
  (`CoverArtworkRecipe` version `"0.1"`) that triggers later Expression 9
  rendering on playlist open.
- Defaults the classic dialog cover carousel (`NewPlaylistPageController`) to
  slot `0` (no generated cover) rather than Expression 9 when creating a new
  playlist with tracks.
- Disables `PlaylistEditViewModel.getDefaultCover()` for direct saves from the
  Compose/Anthem playlist editor, stops `PlaylistEditCoverFragment` from
  forcing cover slot `1` when saving on slot `0` without a custom photo, and
  avoids stamping `"0.0"` when native `PLAYLIST_ARTWORK_URL` is `""`.
- Skips deferred `"0.1"` auto-generation in `PlaylistPageController` and allows
  classic 4-up artwork loading for playlists carrying `"0.1"`, while preserving
  custom photo uploads (`"0.0"`) and manually selected gradient styles (`"1.0"`).

### Twitter/X Spaces local mute

`Spaces local mute` targets `com.twitter.android` `12.19.1-release.0`
(`versionCode = 312191000`, `ApkFileType.APKM`). It is a pure bytecode patch
with no resource modifications, avoiding resource ID and hook collisions with
`crimera/piko` (`app.voidhack.extension.twitter.spaces.mute.*` hooks only
`com.twitter.rooms.*`, `tv.periscope.*`, ExoPlayer2 `DefaultAudioSink`, and
Media3 `AudioTrackAudioOutput`).

Per-user listener-side muting is exposed in two native surfaces using the app's
`ConstraintSet` (`androidx.constraintlayout.widget.d`):

- Directly inside Twitter's Space User Profile popup (`com.twitter.rooms.ui.utils.profile.r0.O`)
  as a 1-tap toggle row (automatically hidden on the current user's own profile).
- Via a compact Mute pill injected into live Space (`a2.O`) and Space replay
  (`l0.O`) headers that opens a speaker-list control sheet with live talking
  indicators, one-tap mute/unmute, unmute-all, and Smart vs Strict overlap mode.
- Uses per-speaker `org.webrtc.AudioTrack.setVolume(0.0d)` isolation in WebRTC
  mode (`tv.periscope.android.hydra.janus.b.{d,g}`, `tv.periscope.android.hydra.media.d.b`)
  and a real-time active-speaker `AudioTrack` volume gate (400ms word-gap
  hangover and smooth volume ramp) in HLS listener and Replay modes.

Build the bundle and run the tests with:

```sh
./scripts/gradle.sh :patches:test buildAndroid
```

The spring is Android-independent. The JVM patch module runs its tests against
the actual extension source because the extension plugin disables Android unit
test variants. Tests cover settling, collision rebound, retargeting momentum
and agreement across refresh rates.

Apply only the real patch to a local APK with Morphe Desktop:

```sh
java -jar .local/tools/morphe-desktop-1.20.0-all.jar patch \
  --patches patches/build/libs/patches-1.0.0.mpp --exclusive \
  --enable 'Liquid Glass bottom bar' --validate --bytecode-mode=FULL \
  --out .local/applemusic/applemusic-7.0.0-liquid.apk \
  .local/applemusic/applemusic-7.0.0-merged.apk
```

A successful build or patch listing is not an APK or device test. Local
validation uses a separately signed QA copy with a different package, preserving
the original installation and data. Package renaming is not part of the patch.
Sign in to the QA copy when verifying account-dependent flows.
Keep all test APKs, signing keys and local evidence out of Git.

## Release workflow

Develop on `dev` and use semantic commits. Prefer `feat:`, `fix:` and
`chore:`; only `feat:` and `fix:` among those produce a release. `dev`
publishes pre-releases, while `main` publishes stable releases. Users must
enable pre-releases in their Morphe Manager source to use development builds.

Merge `dev` into `main` without squashing or rebasing. The upstream release
automation also backmerges `main` into `dev`. Keep the long-lived branches.

The GitHub repository must allow Actions to create and approve pull requests.
The release job declares its own write permissions; the repository's default
workflow token can remain read-only. Merge commits are enabled and squash /
rebase merges are disabled to match the upstream release model.

GitHub template generation with all branches can create `main` and `dev`
with separate root commits. Check `git merge-base origin/main origin/dev`
before the first release merge. If there is no common ancestor, join those
histories once with an explicitly requested, non-squash merge; preserve both
histories rather than replacing or force-pushing a branch.

Use the existing `release.yml` and `.releaserc`. Generated metadata,
CHANGELOG, release versions and the README patch list belong to that workflow.
Do not create manual release tags or upload `.mpp` files as releases.

Release signing is optional and has not been enabled by this setup. When
requested, use the upstream `generateSigningKey` task, commit only
`morphe-signing.pub`, and put the private key in the repository's
`MORPHE_SIGNING_KEY` Actions secret. Retain a private backup.

## Agent instructions

Read `AGENTS.md` and `.agents/skills/nich87-patches-dev/SKILL.md` when working
here. Codex discovers the repository skill when this repository is the open
workspace; the parent `GitHub` folder is not itself this repository.

## Upstream references

This setup started from template commit
`f4da72f66e008c5bb021a9f19b33dcf5f0523772` on 2026-11-01. Re-check upstream
instructions when changing dependencies or release behavior.

- [Template setup and release rules](https://github.com/MorpheApp/morphe-patches-template/blob/f4da72f66e008c5bb021a9f19b33dcf5f0523772/README.md)
- [Naming restrictions](https://github.com/MorpheApp/morphe-patches-template/blob/f4da72f66e008c5bb021a9f19b33dcf5f0523772/NOTICE)
- [Patcher setup and Packages authentication](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md)
- [Patches and fingerprints](https://github.com/MorpheApp/morphe-patcher/tree/main/docs)
- [Morphe development environment](https://github.com/MorpheApp/morphe-documentation/tree/main/docs/morphe-development)
- [Codex repository skill discovery](https://developers.openai.com/codex/skills/)
