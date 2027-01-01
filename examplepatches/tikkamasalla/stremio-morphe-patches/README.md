<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Intro Skip and Morphe Patches for Android phones, Android TV, Google TV, Fire TV, and Vimu. A player plays an episode, a Skip Intro button slides in, and the playhead jumps over the intro.">
</picture>
</p>

# Stremio Intro Skip & Morphe Patches (Android Phones, Android TV & Vimu)

**Website:** [tikkamasalla.github.io/stremio-morphe-patches](https://tikkamasalla.github.io/stremio-morphe-patches/) | [Add to Morphe](https://morphe.software/add-source?github=tikkamasalla/stremio-morphe-patches) | [Latest release](https://github.com/tikkamasalla/stremio-morphe-patches/releases/latest) | [Feature guide](https://github.com/tikkamasalla/stremio-morphe-patches/blob/main/docs/FEATURES.md)

Free, open-source **Stremio intro skip**, recap skip, and credits skip patches for **Android phones** (`2.4.0`, `2.5.0`, `2.7.1`), **Android TV / Google TV / Fire TV** (`1.6.12`, `1.10.4`–`1.14.1`), and **Vimu Media Player** (`12.00`), built for the [Morphe](https://morphe.software) (ReVanced-style) app patcher. No Stremio Supporters subscription, API keys, or separate media server required. Along with intro skipping from embedded chapters, four online databases, and on-device audio fingerprinting (plus theme-song fingerprints for more than 4,000 shows), the patches add coloured progress bar skip marks, a player clock overlay for Stremio 1.6.12, automatic best stream selection, per-show audio and subtitle memory, an SDH subtitle filter, external player progress and binge playback, spoiler hiding, and tracking/ad-permission removal.

## At a glance

| Feature | What you get | Where you turn it on |
|---|---|---|
| [Fingerprint Lookahead](#fingerprint-lookahead) | Skip times for episodes no online source covers, worked out from the season's audio while you watch the previous episode. | Mod settings, `Fingerprint Lookahead` (on by default) |
| [Chapter-aware skip sources](#chapter-aware-skip-sources) | Intros, recaps, and credits skipped from the file's chapters first, then this project's timings and four online sources, with distinct progress bar mark colours. | `Intro Skip` patch |
| [Borrowed chapters](#borrowed-chapters-with-audio-proof-alignment) | Intro and credits marks for a release that has none, copied from another release once audio proves the files match. | Mod settings, `Borrow chapters from other releases` (on by default) |
| [Anime theme-song matching](#anime-theme-song-matching) | Anime intros and credits found from the show's official theme songs, in a single episode. | Runs with `Fingerprint Lookahead` |
| [Theme-song fingerprints](#theme-song-fingerprints) | The opening skipped in one jump, seconds into the first episode you play, from a small published fingerprint of the show's theme song. More than 4,000 shows so far. | Runs with `Fingerprint Lookahead` |
| [Credits from on-screen text](#credits-from-on-screen-text) | The start of the end credits found by reading the credit lines on screen. | Mod settings, `Read credits text` (on by default; needs the text models installed) |
| [Early-outro guard](#early-outro-guard) | An early outro is never offered as "Skip intro". | Always on |
| [Player clock](#also-included) | Shows the current time and estimated finish time (`Ends at`) in the player overlay on Stremio 1.6.12, matching newer Stremio TV versions. | `Player clock` patch (on by default) |
| [Auto-pick best stream](#auto-pick-best-stream) | Press play and the best stream starts, without a selection list. | `Auto-pick best stream` patch (on by default) |
| [Per-show track memory](#per-show-track-memory) | Choose audio and subtitle languages once. Every later episode of the show starts with them. | `Remember tracks per show` patch |
| [External player hand-off](#external-player-hand-off) | Your external player gets the episode, position, and subtitles. Progress comes back, and the next episode starts there. | `External player progress` and `Binge with external players` patches |
| [Spoiler shield](#spoiler-shield) | Browse a series without seeing what happens next. | `Hide spoilers` patch (on by default; in-app toggle off by default) |
| [Tracking & ad-permission removal](#also-included) | Turns off Firebase Analytics and Facebook SDK automatic events and removes ad-only permissions. | `Block tracking` and `Remove unneeded permissions` patches (on by default) |

## Install

1. Add this patch source in Morphe Manager: https://morphe.software/add-source?github=tikkamasalla/stremio-morphe-patches
2. Select Stremio or Vimu and choose your patches, such as "Intro Skip".
3. Patch and install the APK.

**Keep your original Stremio app.** The patched APK replaces your existing Stremio installation by default. Enable the `Side-by-side install` patch (off by default) to install the build as "Stremio Morphe" (`com.stremio.one.morphe`) alongside your original app.

**Patch a clean Vimu 12.00 APK.** Do not use pre-modified APKs from third parties, which include extra tamper checks these patches do not remove. Stock Vimu also closes if its signing certificate changes. Keep the `Re-sign check (Vimu)` patch enabled so the re-signed build runs.

**Open Mod settings.** Every patch option lives in Mod settings:
* **Android TV (1.10.4 and newer):** Select `Mod settings` from the top row of Stremio Settings, or hold `Back` anywhere outside the player.
* **Android TV (1.6.12):** Patch options appear directly inside Stremio Settings (`Interface` for `Hide spoilers`, `Playback` for everything else).
* **Phone (2.4.0, 2.5.0, 2.7.1):** Select `Mod settings` at the top of Stremio Settings (above `Account`), long-press the Stremio icon on your home screen, or open Android App info -> Settings.

## Supported versions

The patch list at the end of this page names every patch. Only `Side-by-side install` is off by default; all other patches are on by default (`Hide spoilers` starts with its in-app toggle off).

| App | Version | Notes |
|---|---|---|
| Stremio TV (`com.stremio.one`, Android TV) | 1.6.12 | Reference build. Settings live inside Stremio Settings; adds the `Player clock` overlay, exact seeks, progress bar skip marks, and cold-start external player recovery. |
| Stremio TV | 1.10.4 | `arm64` and `armeabi-v7a` builds. Exact seeks, progress bar skip marks, and Stremio's built-in player clock. |
| Stremio TV | 1.12.0 | `arm64` and `armeabi-v7a` (bundle). Exact seeks, progress bar skip marks, and Stremio's built-in player clock. |
| Stremio TV | 1.13.1, 1.14.0, 1.14.1 | `arm64` and `armeabi-v7a` (bundle). Exact seeks, progress bar skip marks, and Mod settings (top of Settings or hold `Back`). |
| Stremio phone (`com.stremio.one`, touch UI) | 2.4.0, 2.5.0, 2.7.1 | Touch skip button, exact seeks, progress bar skip marks, and native Mod settings at the top of Stremio Settings (or via launcher shortcut / App info). |
| Vimu Media Player (`net.gtvbox.videoplayer`) | 12.00 | Seven dedicated Vimu patches, including exact seeks and progress bar skip marks. |

Exact seeks (on ExoPlayer and mpv) and coloured progress bar skip marks work across all supported Stremio versions (`1.6.12`, `1.10.4` through `1.14.1`, `2.4.0`, `2.5.0`, and `2.7.1`) as well as Vimu `12.00`. Progress bar marks use four distinct colours: **yellow** for intros, **coral-red** for recaps, **blue** for credits, and **green** for previews. See the [feature guide](docs/FEATURES.md) for the full version breakdown.

## Features

### Fingerprint Lookahead

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="While episode 4 plays, the audio of episode 5 is fingerprinted. The audio waveforms of episodes 2 and 3 slide into line with it, and the stretch all three share is marked as the intro.">
</picture>
</p>

A Skip button on episodes no database has timed: new releases, niche shows, and files the online sources never indexed. The next episode is analysed in the background while you watch, so its intro and credits are ready when it starts.

**In plain terms.** Most shows play the same opening in every episode. While you watch, the app listens to the start of the next episode and compares it with the episodes around it. The stretch of sound they share is the opening. Nothing is looked up online and the file needs no chapters.

**What to expect.** The current detector was tested on 127 shows. For each show, the third episode of season 1 was given to the app with nothing but the sound of its neighbouring episodes. No database, no chapters and no theme-song fingerprint were allowed. Every result was checked against the true opening times.

| 127 shows | Opened cold from the menu | Prepared as the next episode |
|---|---:|---:|
| Whole opening found, start and end within 2 seconds | 61 | 59 |
| Start and end within 5 seconds | 79 | 76 |
| Some opening found | 104 | 101 |
| Story cut by mistake | 0 seconds | 0 seconds |

It works best where one song opens every episode. Of the 61 full matches, 58 are anime, 1 is a Korean drama and 2 are Western series. Dramas with a short or changing opening are mostly missed, and that is the gap the theme-song fingerprints and the online sources fill.

For the next-episode case, the other 68 shows split like this: an opening was found with one edge more than 2 seconds off on 29, the reference times were in dispute and not judged on 13, fewer than two neighbouring episodes were available on 11, and nothing was found on 15.

| Speed and data on the current version | Result |
|---|---:|
| First answer on a cold episode, reading time at 4 MB per second (median of 121 shows, replay) | 34 seconds |
| Download for one episode's analysis (median, replay) | 364 MB |
| Next episode's opening ready, counted from the start of the current episode (TV streamer, median of 3 runs) | 151 seconds |

Fingerprint Lookahead is the only on-device skip detection for Stremio on Android TV that we have found. <img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio reads the chapters stored in the video file and three online databases, and does not detect anything itself. Jellyfin Intro Skipper detects on a media server instead of in the player.

An isolated background process fingerprints the audio at the start and end of the next episode, matches it against other episodes of the show, and reports an intro or credits when at least 2 other episodes agree. Detected times rank below every other source and follow your Auto or Manual setting.

**Against <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper.** This comparison is from v1.8.0 and has not been rerun. The shipped v1.8.0 detector and Intro Skipper v12.0.6.0 at default settings ran on the same 150 episodes (intros and credits), checked against the same hand-verified times. A wrong skip means it cut more than 1 second of the story.

**Story skipped by mistake, in seconds (lower is better)**

| Shows | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| Western series, 72 episodes | **45.6** | 2,052.2 |
| Western shows not used for tuning, 18 episodes | **0.0** | 21.4 |
| Korean drama set 1, 36 episodes | **124.8** | 1,567.0 |
| Korean drama set 2, 18 episodes | **104.6** | 1,269.3 |
| Korean drama set 3, 6 episodes | **42.8** | 70.0 |

**Wrong skips (lower is better)**

| Shows | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| Western series, 72 episodes | **6** | 46 |
| Western shows not used for tuning, 18 episodes | **0** | 8 |
| Korean drama set 1, 36 episodes | **18** | 42 |
| Korean drama set 2, 18 episodes | **8** | 29 |
| Korean drama set 3, 6 episodes | 5 | 5 |

**Intros and credits found (higher is better)**

| Shows | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| Western series, 72 episodes | 50 | **55** |
| Western shows not used for tuning, 18 episodes | **17** | 16 |
| Korean drama set 1, 36 episodes | **16** | 8 |
| Korean drama set 2, 18 episodes | **4** | 0 |
| Korean drama set 3, 6 episodes | 0 | **6** |

Intro Skipper finds more intros and credits on two sets, at the cost of the wrong skips shown above. On the Western series it found 55 and Fingerprint Lookahead found 50. On the third Korean drama set it found 6 and Fingerprint Lookahead found 0.

**Against <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0, intros only.** This test ran on the v1.8.1 detector, just before its last small update. Both tools used the same audio and the same hand-verified times, covering 183 intros across 32 shows with 6 episodes per season, each compared against the other 5.

| Measure | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| Story skipped, in seconds | **0** | 331 |
| Wrong skips | **0** | 37 |
| Intros found | **125** | 113 |
| Skips where the episode has no intro | **0** | 7 |
| Intros left unmarked | 58 | **33** |

When each episode is compared against only 3 other episodes (averaged over runs), Fingerprint Lookahead finds 112.2 intros with 3.8 wrong skips and 64.5 seconds of story skipped. Skiptro finds 111.8 intros with 30.0 wrong skips and 271.8 seconds skipped. Plex was not tested.

Results apply only to the exact file analyzed, with one attempt per episode per day. If analysis finishes while you are inside the detected intro or credits, the player shows a Skip button and never jumps.

### Chapter-aware skip sources

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="A TV player with chapter marks on its progress bar. The Skip Intro button slides in and the playhead jumps to the end of the Opening chapter. A list shows the seven skip sources in order, with file chapters used.">
</picture>
</p>

Intros, recaps, and credits skip automatically, or on a button press in Manual mode, from seven sources in a fixed priority order. No API keys are needed. Community timestamps drift between releases, so every online time is verified against your file first. Movies and post-credit scenes never skip. Credits skip to the end of the credits instead of the end of the file.

| Order | Source | Notes |
|---:|---|---|
| 1 | Embedded video chapters | Matroska and WebM files streamed over `http(s)`. Online timestamps snap to chapter start and end times. |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | This project's published timings |
| 3 | AniSkip | Anime, matched to the exact season and broadcast block first |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | Fills in whichever of intro, recap, or credits is missing |
| 6 | SkipDB | Final online fallback |
| 7 | Fingerprint Lookahead | Lowest priority; on by default (can be toggled in Mod settings) |

Online timestamps apply only when your file's duration matches the source's runtime to within 2 seconds. Playback never waits for a slow or offline server. Failed sources retry at 5, 20, and 60 seconds.

### Borrowed chapters with audio-proof alignment

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="Two releases of the same episode. Release A has intro and credits chapters, release B has none. Their audio slides into alignment, the shift is checked, and the chapter marks move down onto release B.">
</picture>
</p>

A release with no chapters gets the intro and credits marks of another release of the same episode. Releases of the same episode are cut differently, so a copied timestamp is safe only once audio proves how far the two files are shifted. Both files are lined up and the match is checked before any mark is copied. If the files cannot be lined up, nothing is copied. `Borrow chapters from other releases` is on by default and works independently of `Fingerprint Lookahead`.

| Offline test, 40 file pairs | Result |
|---|---:|
| Copied intros and credits that landed within 1 second | 44 of 45 |
| Median error, in seconds | 0.001 |
| Story cuts | 0 |
| Deliberately mismatched pairs refused | 62 of 62 |

### Anime theme-song matching

<p>
<picture>
  <source srcset="assets/theme-matching@2x.webp" type="image/webp">
  <img src="assets/theme-matching.png" width="100%" alt="An official opening song slides across one episode's spectrogram. The match score peaks where it locks, and that stretch is marked as the opening.">
</picture>
</p>

Intro and credits for anime episodes no source has timed, found from the show's own theme songs. It needs a single episode, so it works where comparing episodes cannot. It matches the official opening and ending songs from AnimeThemes.moe against the episode audio, runs with `Fingerprint Lookahead`, requires a Kitsu id, fills only an intro or credits that is missing, and never overrides another source.

| Standalone PC test, 123 episodes | Result |
|---|---:|
| Intros found | 82 of 114 |
| Credits found | 80 of 105 |
| Real wrong skips | 0 |
| Blood+ intros found | 0 of 5, then 5 of 5 |
| Episodes where the app matcher agreed | 99 of 99 compared |

### Theme-song fingerprints

<p>
<picture>
  <source srcset="assets/theme-fingerprints@2x.webp" type="image/webp">
  <img src="assets/theme-fingerprints.png" width="100%" alt="A list of small fingerprint files, one per show. The file for the show being played is matched against the first minutes of the episode's sound. The opening is found after 4 seconds and the playhead jumps over it once.">
</picture>
</p>

The opening is skipped in one jump on the first episode you play. No other episode is needed. A fingerprint is a small file that describes a show's theme song in a compact form that cannot be played back. The player fetches the file for the show you open, listens to the start of the episode, and skips the opening once the song is found. The files are cut from episodes and published on this repository's `fingerprints` branch. For anime, the official songs from AnimeThemes.moe are tried first.

| Measured | Result |
|---|---:|
| Shows with a published fingerprint (22 December 2026) | 4,033 |
| Fingerprint files | 6,551 |
| Size of one file | 4 to 25 KB |
| First picture to the skip, opening at the start of the episode (TV streamer, 5 plays) | 4.2 to 8.6 seconds |
| Where the skip lands, counted from the start of the opening (TV streamer, 6 plays) | 0.02 to 1.0 seconds |
| Openings skipped in a single jump (TV streamer, one test round) | 11 of 11 |

The skip starts 2 seconds into the song on purpose. That margin keeps a slightly-off match from cutting story.

**Replay test.** One episode from each of 232 shows was replayed with only this feature active, from a cold start, and every skip was checked against the sound of the episode.

| Replay of 232 shows | Shows |
|---|---:|
| Opening skipped in a single jump | 166 |
| Of those, the skip ended within 5 seconds of the true end | 136 |
| Two or more jumps, with part of the song left playing | 25 |
| Song present in the episode but not skipped | 9 |
| Published file did not match the episode | 23 |
| Could not be judged | 8 |
| A skip that may run past the song, not confirmed | 1 |
| Confirmed story cuts | 0 |

Skip times from online databases were also compared with the sound in that test. On 75 of 174 shows they were more than 2 seconds off for the copy being played, which is why every online time is checked against your file.

### Credits from on-screen text

<p>
<picture>
  <source srcset="assets/credits-text@2x.webp" type="image/webp">
  <img src="assets/credits-text.png" width="100%" alt="A player shows end credits. Boxes are drawn around three credit lines, the lines are read into a list, the start of the credits is marked on the progress bar, and the playhead jumps to the end.">
</picture>
</p>

`Read credits text` finds where the end credits start by looking for credit lines on screen in the last minutes of an episode. It is a fallback for shows no other source covers, and it reads Latin, Korean, Chinese and Japanese text. The text models are not bundled with the patches yet. The option does nothing until they are installed.

| Measured on a TV streamer | Result |
|---|---:|
| Credits start found | 112 of 141 scans |
| Time for one scan, in the background | 15 to 85 seconds |
| Memory used by a scan | 38 to 54 MB |

### Early-outro guard

<p>
<picture>
  <source srcset="assets/early-outro-guard@2x.webp" type="image/webp">
  <img src="assets/early-outro-guard.png" width="100%" alt="An online credits entry at 0:38 with no intro arrives while an episode starts. The early-outro guard blocks it, and no Skip Intro button is offered.">
</picture>
</p>

"Skip intro" never appears on an outro. On episodes with no intro, an online credits entry near the start would be offered as one. The guard drops that entry and keeps openings that TheIntroDB mislabels as credits. Self-tests cover it in Stremio's player and Vimu.

### Auto-pick best stream

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="A stream list for an episode. The CAM and telesync rows are struck out, the rest re-rank, and the list collapses to the cached 2160p single-episode stream, which starts.">
</picture>
</p>

Press play and the best stream starts. Addon results mix in CAM copies, wrong episodes, and warning cards, so the filter removes CAM, telesync, and screener copies, wrong season or episode numbers, addon warning cards, and external web links before ranking the rest. If every stream fails, the list stays on screen.

| Rank | Rule |
|---:|---|
| 1 | Single-episode file before a season pack |
| 2 | Cached before uncached |
| 3 | Resolution (requires an explicit 4K label such as `2160p` or `4K`; a bare `UHD` tag does not count) |
| 4 | HDR or Dolby Vision, then file size, codec, and seeders |

Next-episode prefetch (`Prepare next episode`) resolves the next episode's best stream in the background, so pressing Next, finishing the episode, or using Binge starts it immediately.

### Per-show track memory

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="A player with an audio and subtitle panel. Japanese audio and English subtitles are picked once, and the show's next episodes switch from default tracks to those choices.">
</picture>
</p>

Choose Japanese audio and English subtitles once, and every later episode of that show starts with them, in Stremio's player and Vimu. The SDH subtitle filter (`Avoid SDH subtitles`) selects standard dialogue tracks over hearing-impaired subtitles.

### External player hand-off

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio hands the episode, start position and subtitles to an external player window. Positions flow back every 10 seconds, and when the episode finishes the next one starts in the same player.">
</picture>
</p>

Watch in your own player and keep Stremio's progress and your binge. The title, episode, start position, and subtitles go to the player, progress is recorded, and the next episode starts in the same player. Vimu writes its position every 10 seconds, so progress survives a crash. Pressing Back, Home, or stopping early never launches the next episode. Vimu, mpv, and Just Player are tested.

### Spoiler shield

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="An episode list. Watched episodes show their picture and title. Unwatched ones are blurred and titled Episode 3 and Episode 4. Once episode 3 is watched, its blur lifts and its title appears.">
</picture>
</p>

`Hide spoilers` hides thumbnails and synopses of unwatched episodes and replaces their titles with `Episode N`. Each episode is revealed once you watch it.

### Also included

| Feature | What it does |
|---|---|
| Player clock | Shows the current time and estimated finish time (`Ends at`) in the top-right player overlay on Stremio 1.6.12 (`With controls`, `Always`, or `Off` in Playback settings), matching the native clock built into Stremio 1.10.4 and newer. |
| Block tracking | Disables Google Analytics for Firebase and Facebook SDK automatic event collection via AndroidManifest flags. |
| Remove unneeded permissions | Strips ad-only permissions (Advertising ID, Android AdServices, and Play install referrer) from the manifest. |
| Smoother playback | Frame-rate matching in Stremio's own player: `Seamless only`, `Always`, or `Off`. |
| Larger playback buffer | Buffers 50-120 seconds ahead (up to 256 MB), on by default, to cut stalls on high-bitrate streams. |
| Skip broken styled subtitle lines | A styled (ASS/SSA) subtitle line with a single time is skipped instead of stopping playback (Stremio `1.6.12`, `1.10.4`, `2.4.0`, `2.5.0`, and `2.7.1`). In 25 days of logs on one streamer this caused 14 of 39 playback failures. |
| Faster matching | Matching runs as native code on 32-bit and 64-bit ARM (`armeabi-v7a` and `arm64-v8a`). On two test shows the skip came 8.1 instead of 10.2 seconds, and 5.7 instead of 7.3 seconds, after the first picture. The next episode's opening was ready 43 seconds sooner. |
| Resume after a crash | When the external player and Stremio both stop mid-episode, the position saved every 10 seconds is restored at the next start (cold-start recovery on `1.6.12`). In 2 of 2 tests the episode resumed 9 seconds before the cut. |
| Mod settings | One screen with every patch option (top of Stremio Settings or hold `Back` on TV `1.10.4`+, top of Stremio Settings, launcher shortcut, or App info on phone `2.x`). |
| Side-by-side install | Installs the patched app as Stremio Morphe next to the original. Off by default. |

## How it compares

Most Stremio intro skip projects target desktop Stremio Enhanced or Stremio Web and rely only on community timestamp databases. Stremio Morphe Patches runs natively inside the official **Stremio Android phone** and **Android TV** apps (plus Vimu) and adds on-device audio detection when no database has timings.

| Project | Platforms | Timestamp sources | On-device audio detection | Cost / License |
|---|---|---|---|---|
| **Stremio Morphe Patches** (this project) | Android phones, Android TV, Google TV, Fire TV, Vimu | Embedded chapters, IntroKiller Engine, AniSkip, TheIntroDB, IntroDB.app, SkipDB | Yes (Fingerprint Lookahead, borrowed chapters, theme-song fingerprints, AnimeThemes matching) | Free, GPLv3 |
| Stremio Enhanced plugins (`stremio-skip-button`, `TheIntroDB/stremio-enhanced-plugin`) | Desktop (Stremio Enhanced) | Community databases | No | Open source |
| `stremio-web-intro-skip-userscript` | Stremio Web (browser) | Community databases | No | Open source |
| Nuvio | Android TV / mobile | Embedded chapters + 3 online databases | No | — |
| Jellyfin Intro Skipper | Jellyfin server (not Stremio) | Server-side audio analysis | Server-side (not on device) | Open source |

## FAQ

### How do I skip intros in Stremio on Android phones?

Install [Morphe Manager](https://morphe.software), add this patch source (`https://morphe.software/add-source?github=tikkamasalla/stremio-morphe-patches`), select **Stremio** (`2.4.0`, `2.5.0`, or `2.7.1`), keep **Intro Skip** enabled, and patch and install the APK. You get a touch Skip button, coloured progress bar skip marks, exact seeking, and a native **Mod settings** section at the top of Stremio Settings.

### How do I skip intros in Stremio on Android TV, Google TV, or Fire TV?

Add this source in Morphe Manager and patch **Stremio TV** (`1.6.12` or `1.10.4`–`1.14.1`). Remote-friendly intro, recap, and credits skipping works in both Auto and Manual modes. On TV `1.10.4` and newer, open **Mod settings** from the top row of Stremio Settings or hold `Back` anywhere outside the player.

### Is Stremio Intro Skip free and open source?

Yes. All patches in this repository are free and released under the GPLv3 license. You do not need a Stremio Supporters subscription, API keys, or a separate media server.

### Does intro skip work without online database timestamps or chapters?

Yes. **Fingerprint Lookahead** compares the audio of neighboring episodes on device to find intros and credits no database covers. **Theme-song fingerprints** cover more than 4,000 shows on the very first episode you play, and **Anime theme-song matching** matches official openings and endings from AnimeThemes.moe. **Borrowed chapters** copies marks from another release of the same episode only after audio alignment confirms both files match.

### Does it support external players like Vimu, mpv, and Just Player?

Yes. **External player progress** and **Binge with external players** pass episode info, start position, and subtitles to external players, save progress back to Stremio, and launch the next episode when one finishes. Vimu `12.00` also has seven dedicated patches including native **Intro Skip (Vimu)** and crash recovery.

### Can I keep the official Stremio app installed side by side?

Yes. Enable the optional **Side-by-side install** patch (off by default) to install the patched build as **Stremio Morphe** (`com.stremio.one.morphe`) alongside the original Stremio app.

### Are these ReVanced patches for Stremio?

They use the Morphe patch format (ReVanced-style patches) applied with Morphe Manager or Morphe Desktop.

## Known limits

* **Embedded chapters:** Read from Matroska and WebM files streamed over `http(s)`.
* **Unmarked scenes:** Online credits timestamps can skip over an unmarked mid-credits or post-credits scene.
* **Theme-song fingerprints:** The song is searched in the first 6 minutes of an episode. On very large files or slow connections an opening can be skipped in two jumps.
* **Next-episode previews:** Finding preview cards from on-screen text is not reliable yet. None was found in 148 test scans.
* **Required settings:** `Remember tracks` requires Stremio's built-in "auto select" option on builds newer than 1.6.12. `Auto-pick` requires `Always show stream list` to be turned off.

## Network connections

Outside of standard Stremio traffic, your addons, and your debrid service, the patches connect only to these hosts:

* **Skip timestamps:** `api.aniskip.com`, `api.theintrodb.org`, `api.introdb.app`, `api.skipdb.tv`, and `raw.githubusercontent.com` (for this project's published timings file).
* **Theme-song fingerprints (only when `Fingerprint Lookahead` is on):** `raw.githubusercontent.com` (this repository's `fingerprints` branch). The request names only the show's IMDb id.
* **Anime theme-song backup (only when `Fingerprint Lookahead` is on):** `kitsu.app`, `graphql.anilist.co`, `graphql.animethemes.moe`, and AnimeThemes' audio host.
* **Show matching:** `graphql.anilist.co`, `kitsu.app`, and `v3-cinemeta.strem.io`.

Requests send only the show id or title, season, episode number, and file duration (where required by the source). The patches never send account credentials, stream URLs, or debrid keys.

## Help

If patching fails or a feature misbehaves, open an issue with your app version, device model, the Morphe log, and relevant logcat lines. See the [feature guide](docs/FEATURES.md) for logcat filter tags.

To build the patches from source, run `./gradlew :patches:build` and load `patches/build/libs/patches-*.mpp` in Morphe Desktop.

## Documentation

* [Feature guide](https://github.com/tikkamasalla/stremio-morphe-patches/blob/main/docs/FEATURES.md): skip sources, chapter rules, safety checks, streams, tracks, external players, Vimu patches and logcat tags.
* [Changelog](https://github.com/tikkamasalla/stremio-morphe-patches/blob/main/CHANGELOG.md): what changed in every release.
* [Website](https://tikkamasalla.github.io/stremio-morphe-patches/): the same documentation with a page for every patch.

<!-- PATCHES_START -->
> **[v1.12.0](https://github.com/tikkamasalla/stremio-morphe-patches/releases/tag/v1.12.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;25 patches total
<details>
<summary> Vimu&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

**Supported versions:**

| 12.00 ST | 12.00 |
| :---: | :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| [Addon subtitles in subtitle menu (Vimu)](#addon-subtitles-in-subtitle-menu-vimu) | Lists the addon subtitles from Stremio in Vimu's subtitle menu. Runs with the Intro Skip (Vimu) patch. |  |
| [External player result (Vimu)](#external-player-result-vimu) | Returns position and duration from Vimu so Stremio saves progress. Runs with the Intro Skip (Vimu) patch. |  |
| [Intro Skip (Vimu)](#intro-skip-vimu) | Adds intro and recap skip for TV shows and anime in Vimu.<br><br>Intro Skip v1.0.0<br>Repository: https://github.com/tikkamasalla/stremio-morphe-patches |  |
| [Intro Skip native fix (Vimu)](#intro-skip-native-fix-vimu) | Fixes native crashes on rapid seeks in the Vimu media engine. Runs with the Intro Skip (Vimu) patch. |  |
| [Intro Skip settings row (Vimu)](#intro-skip-settings-row-vimu) | Adds the Intro Skip settings to Vimu Settings. Runs with the Intro Skip (Vimu) patch. |  |
| [Progress journal provider (Vimu)](#progress-journal-provider-vimu) | Declares the progress journal provider. Runs with External player result (Vimu). |  |
| [Re-sign check (Vimu)](#re-sign-check-vimu) | Lets the app run after re-signing. |  |

</details>

<details>
<summary> Stremio&nbsp;&nbsp;•&nbsp;&nbsp;18 patches</summary>
<br>

**Supported versions:**

| 1.6.12 | 1.10.4 | 1.12.0 | 1.13.1 | 1.14.0 | 1.14.1 | 2.4.0 | 2.5.0 | 2.7.1 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| [Auto-pick best stream](#auto-pick-best-stream) | Skips the stream list and plays the top ranked stream. Enable Always show stream list to see every stream. |  |
| [Avoid SDH subtitles](#avoid-sdh-subtitles) | Prefers full dialogue subtitles over SDH/CC tracks and strips sound notes when none remain.<br><br>Avoid SDH v1.0.0<br>Repository: https://github.com/tikkamasalla/stremio-morphe-patches |  |
| [Binge with external players](#binge-with-external-players) | Auto-plays the next episode in the same external player when an episode finishes in Vimu, MX Player, VLC or mpv. |  |
| [Block tracking](#block-tracking) | Turns off Google Analytics for Firebase and the Facebook SDK's automatic events. |  |
| [External player progress](#external-player-progress) | Saves watch progress in Stremio when playing in an external player, and starts the player at the saved position. |  |
| [External player progress manifest](#external-player-progress-manifest) | Declares the keep-alive service for External player progress. Runs with that patch. |  |
| [Fix blank Home screen](#fix-blank-home-screen) | Fixes Stremio's Home screen rendering completely blank on Android phone when all catalog rows are hidden, so Continue Watching still displays. |  |
| [Hide spoilers](#hide-spoilers) | Hides thumbnails and synopses for unwatched episodes in Stremio.<br><br>Hide spoilers v1.0.0<br>Repository: https://github.com/tikkamasalla/stremio-morphe-patches |  |
| [Intro Skip](#intro-skip) | Adds intro and recap skip controls for TV shows and anime in Stremio.<br><br>Intro Skip v1.0.0<br>Repository: https://github.com/tikkamasalla/stremio-morphe-patches | • Enable debug mode |
| [LiveEar tap](#liveear-tap) | Copies the player's buffered audio ahead of playback so the detector can build features with no extra download. Runs only while Fingerprint Lookahead is on. |  |
| [Mod settings](#mod-settings) | Adds one Mod settings screen with every setting of these patches: from the top of Stremio Settings or by holding Back on TV 1.10.4 and newer, and from the top of Stremio Settings, the launcher shortcut, or App info on phone 2.x. |  |
| [Mod settings manifest](#mod-settings-manifest) | Declares the Mod settings screen in the manifest. Runs with Mod settings. |  |
| [Player clock](#player-clock) | Shows the current time and estimated finish time ('Ends at') in the player overlay on Stremio 1.6.12, matching the player clock built into newer Stremio TV versions. |  |
| [Remember tracks per show](#remember-tracks-per-show) | Remembers the last audio and subtitle choice for each series and applies it to other episodes. |  |
| [Remove unneeded permissions](#remove-unneeded-permissions) | Removes permissions that only serve ads: the advertising ID, Android's ad services, and the Play install referrer. |  |
| [Side-by-side install](#side-by-side-install) | Installs the patched app separately as Stremio Morphe (package com.stremio.one.morphe) so it can sit next to the normal Stremio instead of replacing it. Off by default. |  |
| [Skip broken styled subtitle lines](#skip-broken-styled-subtitle-lines) | A styled (ASS/SSA) subtitle entry with a single time is skipped instead of stopping the video. |  |
| [Smoother playback](#smoother-playback) | Frame-rate matching (Seamless only / Always / Off), a larger, debrid-friendly playback buffer, and no stream re-open freeze when arriving addon subtitles would not change what is on screen, for Stremio's own player. |  |

</details>

<!-- PATCHES_END -->

## Credits

Started from [aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio) by AzukiSensei, GPLv3. Rewritten with chapter-based skipping, IntroDB support and new skip logic. The SDH annotation rules are adapted from liongalahad-nuviotv-morphe-patches (GPLv3).

## License

GPLv3, see [LICENSE](LICENSE).
