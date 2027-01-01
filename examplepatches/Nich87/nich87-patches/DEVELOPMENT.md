# Development

## Prerequisites

- JDK 21 for Gradle, matching the upstream release workflow.
- Android SDK Platform 36, Android SDK Build Tools 36.0.0, and an Android NDK
  installation (for compiling `libvoidhack_usb_audio.so` and `libvoidhack_sing_fft.so`). The Morphe extension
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
7.0.1 (1622), 7.0.2 (1624), 7.0.3 (1626), 7.1.0-beta (1629), and 7.1.0 (1635). Their tested
input is an APK merged from an arm64 split set. Merge APKM or XAPK splits before
applying the patches. Each patch can be selected independently.
Android 13+ provides live refraction. Older versions retain the native blur;
that fallback has not been verified on a device.

### Apple Music clone support

Select `Apple Music clone support` together with Morphe's `Clone app`. Morphe
orders patches by name and finalizes them in reverse: `Clone app` renames the
package, the support patch reads the actual manifest provider authorities, and its
bytecode dependency then rebinds the library artwork URI, the provider's static
URI matcher and the diagnostic attachment FileProvider. This avoids a runtime
context lookup during class initialization and honors `updateProviders=false`.
Without a rename the patch leaves the original authorities, shared UID and
layout behaviors intact.

### Wear OS media controls

`Fix Wear OS media controls` is enabled by default. On Android 11 and later,
package visibility can prevent Media3 from recognizing a watch companion
with notification access. Apple Music then shares song information but
withholds playback commands. See [AndroidX Media issue #3507](https://github.com/androidx/media/issues/3507).

The patch adds two manifest queries. Some companions export a notification
listener. Others, including the Galaxy Watch6 and Watch7 plugins, keep that
listener private and export a companion device service. Apple Music still
checks the caller's permissions and decides which commands the queue supports.

Apple Music leaves Media3's `seekTo(index, positionMs)` empty. The patch routes
selections of upcoming songs to Apple's `seekToDefaultPosition(index)`, which
looks up the queue ID and plays the selected song from the start. The index
belongs to the published queue, where row zero is the current song. The patch
leaves row zero, in-track seeking and Android Auto's extra queue IDs alone.

To verify, grant the watch companion notification access on the phone and
play track three of a five-track album. From the watch, tap track five in
the queue and check that the phone switches directly to track five. Skip
back, pause, resume and skip forward. Check the playback state and track
on the phone after each step. With a Media3 controller, repeat the jump using
`seekTo(2, 0L)` and `seekTo(2, C.TIME_UNSET)`, starting on track three each time.

### Mini-player previous button

`Mini-player previous button` keeps the phone layout and uses Apple Music's
675dp data binding for previous, play/pause and next. The binding also expects
an overflow button, which stays hidden on phones. Wider layouts are unchanged.
Apple Music controls the button's availability and restart/skip behavior.

### Minimize bottom bar on scroll

Select the optional `Minimize bottom bar on scroll` patch to combine the phone
tab bar and mini-player into one row as you scroll down. Scroll back up or tap
the left button to expand the bar. With no active mini-player, Apple Music
keeps its usual navigation.

In **Settings → Nich87 Patches → Navigation**, choose **Left button
when minimized**. The default follows the current tab. Choose a specific tab
to keep a shortcut to it on the left. Tapping that shortcut opens the tab
unless it is already selected. If the chosen tab becomes unavailable, the
button follows the current tab again. Search appears on the right unless it
is selected, hidden or already on the left.

The compact row keeps the native artwork, title, artist and play/pause control.
Tap or swipe up on the mini-player to open Now Playing directly from the
compact row. Dismissing it or reversing the drag returns to the same row.
Long-press still opens Apple Music's song menu. Expanding the navigation bar
restores the track buttons, including the optional previous button.
The transition works with or without `Liquid Glass bottom bar`. A fast
dismissal lets the mini-player dip briefly before settling. A slow drag,
a cancelled expansion or disabled system animations skip the rebound.
The compact player opens at a similar pace to the regular mini-player.
The native sheet handles the drag, chooses its destination and dispatches
slide callbacks. Check both bar sizes with a tap, a short reversed drag,
a fast dismissal and a slow dismissal. On a fast return, the artwork should
reach its lowest point just before the title, with no pause at the resting
position.

During a fade, HWUI composites the partially transparent navigation bar into
a separate layer. Damage from the smaller mip atlas does not cover the full
glass output in that layer. Invalidate the live navigation view on each fade
step, not just when it becomes visible. The capture and mip chain stay cached.

While the phone player is collapsed, the minimizer hides only its fully
transparent artwork layer. The native resume path checks ownership so a
window-focus change cannot restart that layer's rotations. The latest deferred
lyrics tick is posted when the sheet opens or minimization is disabled, not on
a transient change to mini-player visibility. Native word-emphasis timers are
not independent playback clocks: a per-word `AnimatorSet` cancels its paired
`TimeAnimator` on completion. The timer has no stable reference to the player
view, and pausing it alone would leave the owning animation advancing.

### Audio quality signal path & USB DAC bit-perfect output

Audio quality inspection and USB DAC playback are split into two independently
selectable patches sharing an internal sheet/observation base (`AudioQualityBasePatch`):

- **`Audio quality signal path`** (`default = true`) replaces Apple Music's
  plain audio-quality alert on the Now Playing screen (when tapping the Lossless
  or Hi-Res Lossless badge, and makes the Dolby Atmos badge tappable as well)
  with a read-only dark bottom sheet. An AAC badge opens the same sheet when
  the current track plays AAC and has no native quality badge. It does not intercept `DefaultAudioSink`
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

For USB output diagnostics, run `adb logcat -s VoidhackUsbDirect VoidhackBitPerfect`
and test the two output modes separately. USB Direct accepts repeated active
configuration values only when the descriptors are complete and the interface
associations and USB audio descriptors match. A configuration lookup failure
occurs before any interface claim. The Android mixer can retry another lossless
PCM format at the same rate and channel layout if Android rejects its first
choice. Check `rawSupported` for the requested rate. A 384 kHz maximum alone
does not guarantee a 44.1 kHz mixer profile.

### Binaural playback

The Now Playing **Playback quality switch** offers Apple's binaural mix on speakers
and headphones. Tap the left-hand choice to select Dolby Atmos or Binaural when
both are available. If the current stream has not exposed its renditions, **Check
for binaural mix** requests the spatial stream. Unavailable mixes fall back to the
app's selected format. **Highest Quality** selects the best stereo source.
While playing AAC, tap the AAC label to open the audio quality sheet.
The Binaural label appears when the player reports the binaural mix.

On Android 13 and later the optional `Binaural playback` patch prefers Apple's
headphone mix when streaming to wired, USB or Bluetooth headsets on a device
without native Atmos playback. For classic Bluetooth, open **Settings → Nich87 Patches → Audio & Playback
→ Binaural playback → Identify Bluetooth devices** and allow Nearby devices.
Apple Music uses its usual selection when a playable binaural mix is unavailable.
During online playback it requests the streaming variants again if the cached
rendition does not match the current binaural preference.

Turn on **Use on speakers** in the same menu to include
the phone's speakers and identified Bluetooth speakers, even on an Atmos-capable
phone. This takes effect when selecting the next stream. An explicit playback
quality selection takes priority. Choose **Use automatic quality** in this
menu to clear a manual selection. Automatic selection preserves downloaded audio. A manual selection can stream an alternate rendition when online.

### Discord Rich Presence

Enable the `Discord Rich Presence` patch, then turn on **Share playback on Discord**
in Apple Music settings. IPC connects to the signed-in Discord Android app on
the same device. To share through OAuth, turn on **Use OAuth** and select
**Link Discord account**. The song and project buttons can be toggled separately.
The song button appears when the track has an Apple Music catalog ID.

In **Playback text**, choose the heading, either detail line, artwork text
or icon text. Enter a fixed label or tap placeholders to build a format such
as `{title} / {artist}`. Available fields are `{title}`, `{artist}`, `{album}`,
`{duration}`, `{status}` and `{applemusic}` (the catalog song link). Clearing
the heading restores **Apple Music**. Clearing another field hides its text.
Discord localizes “Listening to” for each viewer.

With **Hide when paused** enabled, pausing clears the shared activity and
resuming restores it. This works with both IPC and OAuth.

For OAuth, open **Discord Social SDK → Getting Started** for the selected
application in the Developer Portal and submit the setup form to enable
the `sdk.social_layer_presence` permission. Under **OAuth2**, enable
**Public Client** and register `discord-YOUR_APP_ID:/authorize/callback` as its mobile
redirect URI. The default ID is `1578746577605103749`. If you change the ID
in Apple Music after patching, OAuth requires a browser that supports Android
Auth Tab. You can also set the ID when applying the patch to register its
callback in the APK manifest. [Discord mobile account linking](https://docs.discord.com/developers/discord-social-sdk/development-guides/account-linking-on-mobile)

### LRCLIB lyrics & Local LRC lyrics

External lyrics providers are split into two independently selectable patches
sharing an internal bytecode hook base (`ExternalLyricsBasePatch`) and
`LyricsBasePatch` / `LyricsScrollSyncPatch`:

- **`Local LRC lyrics`** (`default = true`) loads LRC and Apple TTML files
  offline. Long-press the lyrics button to load a file for the current song
  or paste plain text, LRC, or raw Apple TTML. In **Local lyrics settings**,
  choose a folder to automatically match its files to songs. The
  source indicator shows **Official** or **Local lyrics**. Per-song
  overrides, millisecond timing offsets, and LRC export are also available.
- **`LRCLIB lyrics`** (`default = true`) loads synced and unsynced lyrics from
  LRCLIB (`lrclib.net`) with automatic matching, manual search, per-song
  overrides, millisecond timing offsets, LRC export, and a source indicator pill
  (`Official` / `LRCLIB`).

Either patch can be installed standalone or together. When both are installed,
**Lyrics settings** provides separate independent toggles and dedicated
sub-menus for **Local lyrics** and **LRCLIB**. Turning LRCLIB off stops its
lookups and prefetches. Local lyrics work offline.

### Keep playback controls visible in lyrics

Select the standalone `Keep playback controls visible in lyrics` patch, then turn on
**Lyrics settings → Keep playback controls visible**. The switch defaults to off.
When enabled, the seek bar and playback buttons stay visible while lyrics play
and scroll. Up Next, the embedded landscape preview and split-view controls
retain their usual behavior. The switch works with Apple Music lyrics alone
and with either external lyrics provider.

### Lyrics frame rate limit

Select the standalone `Lyrics frame rate limit` patch and choose **60 fps** or
**90 fps** in **Lyrics settings**. The default is **Off**. When enabled, the
expanded player uses the selected limit for syllable-synced lyrics and a
60 fps limit for line-synced lyrics, including the landscape preview.
Static lyrics, the collapsed player and browsing retain their usual frame rates.

The patch asks Android for a compatible refresh rate and paces drawing when
the display runs faster. Audio playback and lyric timestamps are unchanged.
The physical display rate and power savings depend on the device.

### On-device pronunciation guides

`On-device pronunciation guides` is an opt-in patch (`default = false`) that
works standalone on Apple Music official/custom lyrics or together with
`LRCLIB lyrics`, `Local LRC lyrics`, and `Lyrics editor`. Enable **Generate pronunciation guide**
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
lyrics`, `Local LRC lyrics`, and `On-device pronunciation guides`. Long-press
any lyric line (or open the Lyrics Source sheet when `LRCLIB lyrics` or
`Local LRC lyrics` is also enabled) to launch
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
(1614), 7.0.1 (1622), 7.0.2 (1624), 7.0.3 (1626), 7.1.0-beta (1629), or 7.1.0 (1635) APK.
Tap the microphone above the lyrics screen's playback controls.
Select `Prepare model` to download the approximately 30 MB UVR-MDX-NET 3 model.
After preparation, tap the microphone to turn Sing on. The button grows into
a vertical slider. Drag up toward isolated vocals or down toward accompaniment.
The midpoint is the original mix. Tap again to turn Sing off. The next tap
restores the last nonzero level. Tablets use a larger button and slider.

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
subwoofer bass without extra neural inference passes.

Under Nich87 Patches → Audio & Playback → Vocal separation CPU threads, Automatic
uses the calibration below by default. Adaptive starts from the cached CPU
choice or two threads and adjusts between one and four workers. Fixed
modes request one to four workers, capped by the available processors.
Changes apply before the next active inference window and preserve the
automatic calibration cache. Switching back to Automatic without a cached
result runs calibration once.

The dedicated inference thread sets its Linux nice value to +15 before
creating the ONNX Runtime pool. This gives interactive work priority without
pinning workers to specific cores. If the native helper is unavailable, the
worker uses Android nice +9. AudioTrack and the UI keep their own priorities.

On devices with at least four cores, calibration starts with two CPU threads.
A probe over 2.9 s and at most 3.9 s runs once more in the same session to
account for cold starts. If two threads remain in that range, calibration
tries three before four. Slower results go straight to four. If two threads
meet the 2.9 s budget, calibration also tries a single thread. The single
worker must reproduce the reference output exactly and meet the same budget
at lower estimated CPU cost. Its CPU time is bounded by elapsed time to
exclude excess process CPU usage from concurrent playback and rendering.
Older multi-thread CPU choices are rechecked once, retaining verified single
workers and blocked accelerators.

Playback allows 3.2 s per 4.92 s stride, including resampling and surround
processing. In Adaptive mode two consecutive windows over 3.2 s or one at
least 3.9 s add a worker. Six consecutive windows projected to take at most
2.6 s with one fewer worker remove one. Automatic uses the same recovery
rules between one and two workers when calibration selected a single thread.
A temporary slowdown leaves the saved choice intact.

On arm64, `libvoidhack_sing_fft.so` runs the radix-2 stages of the forward
and inverse FFTs. The kernel uses the Java sine and cosine coefficients and
disables floating-point contraction to preserve rounding. It copies one FFT
into bounded native scratch so that preemption does not hold a JNI critical
section across a scheduling delay. The Java FFT remains available if the
native library cannot load.

To avoid GPU contention with `SurfaceFlinger` and system UI rendering,
Android 10+ probes hardware accelerators only if CPU inference exceeds the
budget. It compares NNAPI FP16 with CPU disabled, then WebGPU over Vulkan
with `maxNumPendingDispatches=16` and a 1.2 s cap, against the CPU reference
output. It caches the verified backend per OS build, blocks accelerators
that fail or crash natively, and falls back to CPU on runtime failure.
Memory pattern allocation is disabled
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

All Liquid Glass surfaces on both phones and tablets (bottom navigation bar,
mini-player, mini-player-to-Now-Playing morph transition, floating search bar,
top overflow/option buttons, tablet top navigation bar and tablet sidebar drawer)
use AGSL ports of the QuartzCore Liquid Glass shaders on Android 13+.
`GlassPyramid` crops the live Apple Music backdrop to a half-resolution base and
builds up to 6 mip levels using the clamped 13-tap QuartzCore filter.
Each surface records the source once. A chain of image filters appends smaller
tiles beside the base tile, preserving earlier levels without adding more
display-list paths to the source. HWUI propagates the source's dirty rectangle
through node transforms, not through the coordinates sampled by AGSL. The
downsample pass therefore offsets its output tile inside the capture and moves
the capture back by the same amount. This keeps the atlas coordinates fixed
while refreshing the first affected half-resolution column and the top row of
the adjacent mip stack when a child scrolls inside a stationary source.

Animated artwork can dirty just one card while both bottom bars stay still.
On a dirty backdrop frame, the visible bars re-record their existing capture
before drawing. This refreshes all sampled tiles without rebuilding the filter
chain or scheduling another frame. To check this, pause a song and scroll
Home until the animated New Music card sits behind both bars. Stop scrolling
and watch a full loop. The glass should follow the artwork across the width
of the card, with no vertical seam, flashes or frozen text from earlier frames.
In a wide window, open the sidebar over an animated station in Top Picks
and leave it still. The artwork should keep moving through the glass without
flashing. Close and reopen the sidebar, then repeat over static album covers.

In compact mode only solid off-target gutters
are cropped; the sampling grid and edge padding stay fixed. During a row
animation eight alpha texels below the tiles carry four little-endian 16-bit
values: left and right insets, vertical offset biased by 32768, and normalized
button fade. This lets the shader read changing geometry without rebuilding its
`RenderEffect`. Settled surfaces use ordinary uniforms. The two phone blur views
keep their layout slots but unregister native pre-draw updates while live glass
owns them; fallback rendering keeps the native controllers.

`GlassShaders.REGULAR` evaluates the QuartzCore continuous-corner supercircle
SDF in dp and applies the full background pipeline: contact ring shadow,
backdrop-tinted Gaussian drop shadow, inner refraction with distance-ramped
blur and 7-tap oblique (`-15°`) rim chromatic dispersion, blur-fill contrast
blending, outer refraction lip, luma-compressed YCC face treatment, ambient edge
bleed, inline key/fill highlight, hue-preserving highlight clamping and a
dual-lobe specular/diffuse SDF rim.

On Android 13 and later, **Settings → Nich87 Patches → Appearance → Liquid Glass** provides
separate blur and opacity sliders. Both default to 50%, preserving the original
rendering. Opacity tints the glass face toward white in light mode and charcoal
in dark mode. Small circular buttons use a midtone sampled from the artwork
at high opacity so both light and dark icons remain visible. The controls,
selection pill and transition alpha stay independent.
Dragging previews each change immediately. Releasing a slider saves both values
and invalidates attached surfaces, including cached Compose Haze effects.

The interactive preview inflates Apple Music’s current `mini_player` layout,
including its width variants and the optional previous button. The resource
patch copies the phone navigation and tablet drawer widgets without their host
fragments. The tablet preview supplies local tab bounds to `GlassTopNav`. These
controls use a sample queue and the same gesture and glass rendering code as the
app. They do not navigate away from settings or send playback commands.

On the phone bottom navigation bar, the resting selected tab is rendered inside
the bar shader as a supercircle capsule vibrancy pill that crossfades into a
chained `RenderEffect` port of the 6-stage tab lens on press and drag:
`belowGlass` + `glassBody` (with medial-axis taper, bevel refraction, ring
shadow and inline contour highlight), `warpMaterialInk` (portal warp and slight
icon/label magnification), 7-tap oblique `chromaticDispersion` over both glass
and warped tab ink, dual-lobe `rimHighlight` with the QuartzCore rim vibrancy
matrix, and gamma-2.4 `innerShadow`.

At window widths of 600 dp and above, `TabletGlass` also binds the tablet
sidebar (`drawer_blur`, clearing its opaque theme slab on Android 13+ and
disabling the `NavigationView` inset scrim so cutouts do not draw a shaded
stripe), top navigation (`top_nav_blur`) and mini-player (`mini_player_blur`),
while `floating_search_bar_blur` and `option_button_blur` bind across both
phones and tablets.

On Compose pages without a local `BlurTarget`, floating actions and the
7.1.0 and 7.1.0-beta search fields use Haze instead. `GlassHaze` filters Haze's own
cropped layer with a small pre-blur and the same surface optics, without
sampling an ancestor that also draws the control. Its effect cache uses the
theme, scaled pixel density, surface dimensions, crop offset and glass settings.
Masked and progressive blur,
larger panels and Android versions below 13 retain the native effect.

In XML playlist and album headers, `GlassCollectionButton` sits behind the
native icon in `button_c`, leaving Play, click handling and
accessibility on the original controls. It uses the page color and, for
full-bleed headers, draws the still artwork, `motion_view` texture and gradient
in their native order. The buttons reuse the hardware texture on frame updates
without copying bitmaps or replacing Apple Music's surface listener. Off-screen
buttons defer redraws until visible. The glass layer follows `minimum_button_height`
so it cannot stretch the action row. Compose album pages use their own Haze
source instead of `button_c`.

### Playlist header metadata

`Fix playlist header metadata` is an independent, opt-in patch for Apple Music
7.1.0-beta (1629) and 7.1.0 (1635). At the playlist track-count merge, it fills missing audio
traits and last-modified dates from the matching library response. Existing
catalog values take priority. It does not cache metadata between playlists,
derive badges from individual songs or override the app's display rules.

### Material You accent and launcher icon

The two appearance patches can be selected independently in Morphe.

- **Material You accent** accepts a six-digit HEX value such as `#12AB67` in the **Custom accent color** patch option. The color applies in light and dark mode, including on Android 11. Filled controls with white labels use a darker shade when needed for contrast. Leave the option empty to follow the system palette on Android 12+ or keep Apple Music’s original colors on Android 11.
- **Custom launcher icon** uses a classic-style white music note on a pink-to-red gradient by default. To use your own artwork, choose a square PNG in the patch's **Custom icon** option before applying it. Keep important details near the center so different launcher masks can crop the edges.
- On Android 13+, enable **Themed icons** in a compatible launcher's settings to use its palette. To change the shape of that icon, choose a square PNG with a transparent background in **Themed icon** when applying the patch. Leaving this option empty uses a music note.

### Tablet split-view Now Playing

Select `Tablet split-view Now Playing` to let Apple Music follow the device's
rotation setting and adapt to the current app window in fullscreen, split-screen
and freeform modes. A window wider than it is tall uses the tablet drawer,
top tabs and two-column player. Square and taller windows use the phone's
bottom tabs and single-column player. The patch compares window bounds in
pixels so rounding to dp cannot change the decision near a square. It requests
recreation only when a retained window crosses that boundary. Android still
reloads size-specific resources as needed, including compact player controls.

Compact wide windows put artwork beside track details and playback controls.
On phones, an embedded native lyrics preview appears above the track metadata
when lyrics are available. Opening lyrics or Up Next places that panel beside
the artwork and track details. Playback buttons sit directly below the timeline.
All three Now Playing views (song, lyrics and Up Next) share the same 5-button bottom row
(translation/pronunciation, lyrics, cast, Up Next and vocal separation), and the
translation/pronunciation menu opens above the button when anchored at the
bottom edge. The lyrics source button sits below the lyrics.

Wide windows with at least 720 dp of available width and a smallest width
of 600 dp show the same unified 5-button row on the song view and in the left
column of both lyrics and Up Next, giving the right-hand lyrics and Up Next
panels full top-to-bottom height with a compact 12 dp edge fade and a centered
source pill footer when LRCLIB is active.

### Playback history

Select **Playback history** and open **Library → Playback History**. The
patch works on its own or alongside **Music recommendations**.

- **This Device** reads the history in the Apple Music queue, newest first.
  Repeat plays stay separate. Clearing the native history also clears this
  view on refresh.
- **Apple Music** shows recent songs for the signed-in account.
- **Albums & More** opens recently played albums, playlists and stations
  in Apple Music.

Use **Refresh** to reload the selected list. **Show More** appears when
Apple returns another page. Apple controls how far the history goes back.
The patch does not keep a separate listening log or send history to third
parties.

Tap a song to play it in place while keeping the existing queue. Tap the
current song to pause or resume. Songs without a usable Apple Music
catalog ID remain visible with playback disabled.

### Local smart playlists

Enable **Local smart playlists** and open **Library → Playlists**. Tap **+**
or the empty screen’s **New Playlist** button. Choose **New Playlist** for
Apple Music’s usual creation flow or **New Smart Playlist** to build a local
mix. If Apple Music hides regular creation, **+** opens the smart playlist
editor directly.

For a mix of recent additions, name the playlist, tap **Choose Playlists**,
select several mixes from your Library and leave **Match any** selected.
Each song appears once. Turn on **Limit selection** and choose **25 songs**
and **Most recently added**. Tap **Preview** to see the songs in order
before saving. The addition date comes from Apple Music's Library metadata.

- **Match all** requires every rule. For example, combine a playlist rule
  with **Artist** and a range of release years.
- **Add Group** lets each group use its own matching mode. To combine
  Commute and Weekend and exclude Listen Later, put the first two in a
  **Match any** group. Add a **Playlist** → **is not in** → **Listen Later**
  rule outside the group and select **Match all** at the top level.
- **Add Rule** also supports title, album, composer, genre, duration in
  seconds, play count, date added, last played, favorite, downloaded and
  explicit status. Dates accept fixed days, ranges or rolling periods.
  Metadata availability depends on the Android library. Genre comes from
  the album. Android does not expose the desktop checked-item flag.
- Turn off **Match rules** to choose from your entire Library. Selection
  limits support song count, minutes, hours, MB and GB. A time or size
  limit skips songs whose duration or file size is unknown, and any song
  that would exceed the remaining budget.

Tap **?** for interactive diagrams with sample songs and examples of groups
and limits. Existing local mixes retain their original inclusion and
exclusion logic when edited in the new rule editor.

Saved mixes appear above ordinary playlists with Apple Music’s smart
playlist artwork. Searching filters them by name. They stay out of playlist
folders, Favorites, Downloaded Music and the screens for adding music.
Long-press a mix or open **More** on its playlist page to play, shuffle,
edit rules, change artwork, delete the mix or open the diagrams. **Change
Artwork** saves a square center crop of the selected image on this device.
**Reset Artwork** restores the default icon. Neither action changes the
original image or any song artwork.

The patch saves names and rules on this device. With **Live Updating** on,
it evaluates them on open and again when starting playback. Turn it off
to save the matching track IDs and order each time you save the rules.
Songs no longer accessible through the Library or source playlists are
skipped. Apple Music’s playlist screen displays
the matching songs. **Play**, **Shuffle** and song taps queue the playable
tracks in Apple Music. While searching within a mix, only playable search
results enter the queue, in displayed order. An empty search result leaves
playback unchanged. The standard mini player and Now Playing remain available.

Use the **More** menu to edit or delete a rule. If a source disappears,
choose **Edit Rules** to remove or replace it. Saving reloads the mix.
**Close** returns to Playlists. If the screen rotates during editing, reopen
the same editor to resume the draft. Going back discards unsaved changes.

Editing or deleting a mix leaves the original playlists and song ratings
unchanged. Desktop smart playlist rules are not imported or synced.

### Music recommendations

Select the optional **Music recommendations** patch and open **Library →
Recommendations**. The page opens on the mix after the last one you viewed.
Choose **Genres**, **Artists** or **Discover** to switch directly, or tap
**Next mix** to cycle through them. **Refresh** also reloads listening history.
Each mix favors songs outside the last two lists, including reissues with
the same artist and title. Songs may repeat if the catalog has few matches.

Tap a song to play it without closing the page. The selected song and the
remaining visible suggestions, excluding tracks you have disliked, are
inserted before the previous current song. The existing queue is preserved.
Tap the current song to pause or resume. The controls at the bottom follow
the Apple Music session and remain available when you switch mixes.

Use **Like** or **Dislike** beside a song to personalize future mixes.
Tap the selected rating again to undo it or select the other rating to
change it. Ratings influence the artists and genres queried and the ranking
of new songs. Disliked songs and matching reissues are excluded from future
mixes. Rating a song leaves the active queue and Apple Music favorites
unchanged. **Reset recommendation ratings** clears these preferences.

To test queue retention, start an album and manually queue another song
while tracks remain. Select a recommendation in the middle of the list.
Check that no queue replacement prompt appears, the selected title becomes
current, and the original queue follows the recommendations in order.
Verify audible playback separately with an active subscription.

The patch reads the device’s history playlist, including repeat plays and
tracks outside the library. It checks album genres and can request recent
tracks from Apple to fill gaps. If neither source returns tracks, it uses
library tracks with a play count or last-played date. Genre percentages
use plays with a known genre. Recent plays get extra weight when selecting
artists and genres for recommendations.

Apple catalog matches are cached in the app's cache directory by storefront
and search. Artist and album matches expire after seven days and genre charts
after one day. The cache holds up to 96 successful searches. A failed or
empty search can be retried. Each mix filters the cached songs against the
listening profile. Private preferences store the mix counter, song IDs and
artist/title hashes from the last two lists, and the latest 256 ratings
per storefront. Ratings include the song ID, artist, title and genre.
No audio, history playlist or Discogs credentials are cached.

The patch sends up to two artist names to MusicBrainz and looks up band
members, collaborators and shared tags. It queries Apple for genre charts,
artists and releases in the Apple storefront region, falling back to the
device region. Only streamable catalog matches are shown. The patch skips
known plays and duplicate artist/title pairs and limits each artist to two
songs. Search terms can include artists from liked songs. The patch does
not send the history playlist, play counts or ratings to these services.

For release credits, choose **Connect Discogs** and enter a personal access
token from [Discogs developer settings](https://www.discogs.com/settings/developers).
The token stays in memory until you disconnect or close the page. Only
requests to the Discogs API carry it. When MusicBrainz links the artist to
Discogs, the patch checks up to 100 recent releases for credits on other
artists’ records. Tap the attribution below a match to open its source.

This application uses Discogs’ API but is not affiliated with, sponsored or
endorsed by Discogs. ‘Discogs’ is a trademark of Zink Media, LLC.
See the [Discogs API Terms of Use](https://support.discogs.com/hc/en-us/articles/360009334593-API-Terms-of-Use).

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

### Classic Replay highlight reel

`Classic Replay highlight reel` (`default = false`) hooks Apple Music's
in-app Replay WebView (`ReplayFragment.onCreateView`) and bridge logging hooks
(`ReplayViewModel.fetchPageData`, `ReplayViewModel.shareFromWebView`) to render
Apple Music Replay 2026 (and newer) highlight reels in any supported Replay
generation—**2025**, **2024**, **2023**, or **2026 Default**—with an optional
toggle to apply the selected classic format to earlier years (2022–2025):

- Wraps the Replay `WebViewClient` and `WebChromeClient` (preserving Apple's
  domain checks, error dialogs, and transparent `getDefaultVideoPoster()`),
  registers a `@JavascriptInterface` (`window.VoidhackReplay`) backed by
  `SharedPreferences("voidhack_replay_reel")` (defaulting to `2025` style,
  past years unmodified), and adds a compact bottom-center switcher pill in
  `ReplayFragment`'s `action_sheet_list` overlay that opens an Apple Music-styled
  dark bottom sheet (`ReplayStyleSheet`) with a one-tap **Hide Button** option
  for clean screenshots/recordings.
- Intercepts `replay.music.apple.com` / `beta-replay.music.apple.com`
  `/assets/index-*.js` via `shouldInterceptRequest`, caches the transformed
  bundle in memory, and applies minify-resilient structural rewrites
  (`ReplayBundleRewriter`) routed through a runtime `__vhResolveStyle(year)`
  helper. Supports all four formats cleanly:
  - **2025**: Skottie templates (`/api/replay-assets/2025/*.json`), 15 artworks,
    image/MP4 video sharing, `Replay’26` wordmark SVG, dynamic summary year,
    share filename, and `AMWeb.Replay.25.*` year localization before token
    interpolation.
  - **2024**: Skottie templates (`/api/replay-assets/2024/*.json`), 15 artworks,
    image/MP4 video sharing, dynamic `Landing_Year.png` recap year, and share
    filename.
  - **2023**: Classic templates (`/api/replay-assets/2023/*.json`), 8 artworks,
    DOM header year badge, image-only sharing (`canShareVideo = false`), and
    share filename.
  - **2026 Default**: Original `HighlightsPlayer2026Mobile/Desktop`,
    `CoverSlide2026`, `ShareSlide2026`, and lazy `config-*.js`.
  If any required rule fails to match a future upstream bundle, the hook logs
  the failed rule names and falls back to the unmodified script.
- Emits structured diagnostics under `adb logcat -s VoidhackReplay25` (including
  active style selection, intercepted bundle rule counts, `/api/replay-assets/`
  requests, sanitized bridge calls, and forwarded WebView JS console messages).
  Run `adb shell setprop log.tag.VoidhackReplay25 VERBOSE` before opening Replay
  to also enable Chrome DevTools WebView inspection
  (`setWebContentsDebuggingEnabled`).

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

### Discord message translation

`Message translation` is an optional patch for Discord `356.11 - Stable`
(`versionCode = 356011`, arm64-v8a). Merge the extracted base and configuration
splits into one APK before applying the patch.

Tap the language icon beside a message and open **Settings** in the translation
sheet. Choose a provider, source language, and default target
language. The source defaults to automatic detection and the target defaults
to the device language when available. **Change target language** applies to
the current message. **Test connection** uses a built-in sample sentence.

- **DeepL** requires an API key and the matching Free or Pro plan.
- **Google Cloud Translation** requires an API key for Cloud Translation Basic (v2).
- **LibreTranslate** requires an HTTPS instance URL. Enter an API key if the
  instance requires one. Language availability depends on the instance.

Message text is sent to the selected provider when a translation is requested.
Spoiler text is omitted. API keys are encrypted with Android Keystore and stored
in the app's private preferences.

Build the bundle and run the tests with:

```sh
./scripts/gradle.sh :patches:buildAndroid test testDebugUnitTest --no-daemon
```

This runs the JVM patch tests and every extension Android unit test before
building the bundle.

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
