<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Intro Skip and Morphe Patches for Android phones, Android TV, Google TV, Fire TV, and Vimu. A player plays an episode, a Skip Intro button slides in, and the playhead jumps over the intro.">
</picture>
</p>

# Stremio Intro Skip & Morphe Patches (Android Phones, Android TV & Vimu)

**Website:** [tikkamasalla.github.io/stremio-morphe-patches](https://tikkamasalla.github.io/stremio-morphe-patches/) | [Add to Morphe](https://morphe.software/add-source?github=tikkamasalla/stremio-morphe-patches) | [Latest release](https://github.com/tikkamasalla/stremio-morphe-patches/releases/latest) | [Feature guide](https://github.com/tikkamasalla/stremio-morphe-patches/blob/main/docs/FEATURES.md)

Free, open-source **Stremio intro skip**, recap skip, credits skip, and preview skip patches for **Android phones** (`2.4.0`, `2.5.0`, `2.7.1`), **Android TV / Google TV / Fire TV** (`1.6.12`, `1.10.4`–`1.14.1`), and **Vimu Media Player** (`12.00`), built for the [Morphe](https://morphe.software) (ReVanced-style) app patcher. No Stremio Supporters subscription, API keys, or separate media server required.

Along with intro skipping from embedded chapters, four online databases, and on-device audio fingerprinting (plus theme-song fingerprints for more than 4,000 shows), the patches add coloured progress bar skip marks, a player clock overlay for Stremio 1.6.12, automatic best stream selection, per-show audio and subtitle memory, an SDH subtitle filter, external player progress and binge playback, spoiler hiding, and tracking/ad-permission removal.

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

### Keep your original Stremio app

By default, installing this patched APK will overwrite your current Stremio settings. You can avoid this by enabling the `Side-by-side install` patch. This patch is disabled by default. It allows you to install this build as "Stremio Morphe" (`com.stremio.one.morphe`) alongside your original Stremio app.

### Patch a clean Vimu 12.00 APK

Do not use third-party pre-modified APKs. They may have extra tamper checks that these patches do not remove. The stock Vimu will not run if the signing certificate is modified. Keep the `Re-sign check (Vimu)` patch enabled for the repackaged build to run.

### Open Mod settings

Every patch option lives in Mod settings:
* **Android TV (1.10.4 and newer):** The app prompts the user to open the menu by either selecting `Mod settings` at the top of the Stremio Settings or by holding `Back` anywhere outside the player.
* **Android TV (1.6.12):** Patch options are available in the Stremio settings (`Interface` for `Hide spoilers`, `Playback` for any other system).
* **Phone (2.4.0, 2.5.0, 2.7.1):** You either click `Mod settings`, at the top of Stremio Settings (above `Account`), long-press the Stremio icon on your home screen or go to Android App info -> Settings.

## Supported versions

While all other patches are enabled by default, `Hide spoilers` is the only patch that begins with its  in-app toggle switched off. The only patch that isn't enabled by default is `Side-by-side install`. All patches are mentioned in the list at the bottom of the page.

| App | Version | Notes |
|---|---|---|
| Stremio TV (`com.stremio.one`, Android TV) | 1.6.12 | Reference build. Settings live inside Stremio Settings; adds the `Player clock` overlay, exact seeks, progress bar skip marks, and cold-start external player recovery. |
| Stremio TV | 1.10.4 | `arm64` and `armeabi-v7a` builds. Exact seeks, progress bar skip marks, and Stremio's built-in player clock. |
| Stremio TV | 1.12.0 | `arm64` and `armeabi-v7a` (bundle). Exact seeks, progress bar skip marks, and Stremio's built-in player clock. |
| Stremio TV | 1.13.1, 1.14.0, 1.14.1 | `arm64` and `armeabi-v7a` (bundle). Exact seeks, progress bar skip marks, and Mod settings (top of Settings or hold `Back`). |
| Stremio phone (`com.stremio.one`, touch UI) | 2.4.0, 2.5.0, 2.7.1 | Touch skip button, exact seeks, progress bar skip marks, and native Mod settings at the top of Stremio Settings (or via launcher shortcut / App info). |
| Vimu Media Player (`net.gtvbox.videoplayer`) | 12.00 | Seven dedicated Vimu patches, including exact seeks and progress bar skip marks. |

Direct seeks work on ExoPlayer and mpv. The multicolored skip marks on the progress bar also work on all supported Stremio versions via `1.6.12`, `1.10.4` through `1.14.1`, `2.4.0`, `2.5.0`, and `2.7.1`. They also work on Vimu `12.00`. The progress bar has four marker colors: yellow for intros, coral-red for recaps, blue for credits, and green for previews. For a full list of which Stremio version supports which features, see [feature guide](docs/FEATURES.md).

## Features

### Fingerprint Lookahead

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="While episode 4 plays, the audio of episode 5 is fingerprinted. The audio waveforms of episodes 2 and 3 slide into line with it, and the stretch all three share is marked as the intro.">
</picture>
</p>

Every new release, obscure, or unregistered show still gets a Skip button for the next episode, analysed in the background as you watch so its intro and end credits are ready to skip as soon as it starts.

#### In plain terms

Most shows have a similar intro in every episode. While you watch a show, the app listens to the start of the next episode. It compares this to previous episodes. The app detects the similar audio as the intro. It does not need an internet search. It does not need individual chapters in the file.

#### What to expect

The current detector ran on 127 shows. For each show, it used the third episode of season 1 as input. It only had the sound from the neighbouring episodes. No database, chapters, or theme-song fingerprint was used. Every result was checked against the actual opening times.

| 127 shows | Opened cold from the menu | Prepared as the next episode |
|---|---:|---:|
| Whole opening found, start and end within 2 seconds | 61 | 59 |
| Start and end within 5 seconds | 79 | 76 |
| Some opening found | 104 | 101 |
| Story cut by mistake | 0 seconds | 0 seconds |

This works best when a drama has the same song opening every episode. Out of 61 full matches, 58 were anime, 1 was a Korean drama, and 2 were Western series. Dramas with short or frequently changing openings usually go unnoticed. Theme-song fingerprints and online sources fill this gap.

For the next-episode case, out of the other 68 shows, 29 had an opening with one edge more than 2 seconds off, 13 had contentious reference times and were not judged, 11 had fewer than 2 neighboring episodes available, and 15 had no opening found.

| Speed and data on the current version | Result |
|---|---:|
| First answer on a cold episode, reading time at 4 MB per second (median of 121 shows, replay) | 34 seconds |
| Download for one episode's analysis (median, replay) | 364 MB |
| Next episode's opening ready, counted from the start of the current episode (TV streamer, median of 3 runs) | 151 seconds |

Fingerprint Lookahead is the only on-device skip detection for Stremio on Android TV. <img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio reads chapters stored in the video file and three online databases. It does not detect anything itself. Jellyfin Intro Skipper detects on a media server, not in the player.

A separate, isolated background process fingerprints the start and end audio of the next episode and compares it with other episodes of the show. It reports an intro or credits when at least 2 other episodes agree. Detected times rank below every other source and follow your Auto or Manual setting.

**Against <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper.** This comparison uses v1.8.0 and has not been rerun. The shipped v1.8.0 detector and Intro Skipper v12.0.6.0 at default settings ran on the same 150 episodes (intros and credits), checked against the same hand-verified times. A wrong skip means it cut more than 1 second of the story.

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

Intro Skipper detects more intros and credits on two sets. This comes at the cost of wrong skips, as shown above. On the Western series, it detected 55 intros. Fingerprint Lookahead detected 50. On the third Korean drama set, Intro Skipper detected 6 intros. Fingerprint Lookahead detected 0.

**Against <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0, intros only.** This test used the v1.8.1 detector just before its last minor update. It used the same audio and hand-verified times for both tools. The test covered 183 intros from 32 shows. Each show had 6 episodes per season. Each episode was compared with the other 5.

| Measure | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| Story skipped, in seconds | **0** | 331 |
| Wrong skips | **0** | 37 |
| Intros found | **125** | 113 |
| Skips where the episode has no intro | **0** | 7 |
| Intros left unmarked | 58 | **33** |

When each episode is compared to only 3 others on average, Fingerprint Lookahead finds 112.2 intros. It makes 3.8 wrong skips and skips 64.5 seconds of story. Skiptro finds 111.8 intros. It makes 30.0 wrong skips and skips 271.8 seconds of story. Plex was not tested.

The results apply only to the specific file analyzed. Only one analysis can run per episode each day. If the analysis finishes while the user is still on the intro or outro, the player shows a Skip button. It does not skip ahead automatically.

### Chapter-aware skip sources

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="A TV player with chapter marks on its progress bar. The Skip Intro button slides in and the playhead jumps to the end of the Opening chapter. A list shows the seven skip sources in order, with file chapters used.">
</picture>
</p>

Intros, recaps, and credits skip from seven sources in a fixed priority order. Skipping can happen automatically or manually with a button. API keys are not needed. Community-provided timestamps vary by version release. The system checks every online timestamp against the user’s file first. Beginning and post-credit scenes are never skipped. Credits are skipped only to the end of the credits, not to the end of the file.

| Order | Source | Notes |
|---:|---|---|
| 1 | Embedded video chapters | Matroska and WebM files streamed over `http(s)`. Online timestamps snap to chapter start and end times. |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | This project's published timings |
| 3 | AniSkip | Anime, matched to the exact season and broadcast block first |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | Fills in whichever of intro, recap, or credits is missing |
| 6 | SkipDB | Final online fallback |
| 7 | Fingerprint Lookahead | Lowest priority; on by default (can be toggled in Mod settings) |

Online timestamps apply only if your file's duration is within 2 seconds of the source's runtime. Playback does not delay due to slow or offline servers. Failed sources retry after 5, 20, and 60 seconds.

### Borrowed chapters with audio-proof alignment

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="Two releases of the same episode. Release A has intro and credits chapters, release B has none. Their audio slides into alignment, the shift is checked, and the chapter marks move down onto release B.">
</picture>
</p>

Some releases have no chapters. These episodes get intro and credits marks from another release of the same episode. Different releases of the same episode have different cuts. A copied timestamp is safe only after the audio shows the shift between the two files. Both files are lined up and the match is verified before copying marks. If the files cannot be lined up, nothing is copied. `Borrow chapters from other releases` is on by default and works independently of `Fingerprint Lookahead`.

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

For anime with no timed intros or credits from any source, the show's unique opening and ending tracks are used as official. This method works with just one episode. It works where comparing episodes does not. The intro and credits are detected by matching the official opening and ending tracks from AnimeThemes.moe to the audio in the file. It runs with `Fingerprint Lookahead`. It requires a Kitsu id to run. It only fills intros or credits that are not already filled. It never overwrites data from another source.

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

On the first episode played, the opening is skipped in one jump without needing an episode. A fingerprint is a small file that describes a show's theme song in a compact form. It cannot be played back. The player fetches the fingerprint file for the show you open. It listens to the start of the episode and skips the opening once it finds the song. These files are cut from episodes and posted on this repository `fingerprints` branch. For animes, the official theme songs from AnimeThemes.moe are tried first.

| Measured | Result |
|---|---:|
| Shows with a published fingerprint (22 December 2026) | 4,033 |
| Fingerprint files | 6,551 |
| Size of one file | 4 to 25 KB |
| First picture to the skip, opening at the start of the episode (TV streamer, 5 plays) | 4.2 to 8.6 seconds |
| Where the skip lands, counted from the start of the opening (TV streamer, 6 plays) | 0.02 to 1.0 seconds |
| Openings skipped in a single jump (TV streamer, one test round) | 11 of 11 |

The skip begins 2 seconds into the song, intentionally. Margin allowing a slightly-off match from cutting story.

#### Replay test

Out of 232 shows, one episode replayed with only this feature enabled from a cold start. Each skip was monitored. The skips were compared to the episode's audio.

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

Skip times from web databases were compared with the audio from the test. For 75 of the 174 shows, the times were more than 2 seconds off for the copy being played. This is why every web time is checked against your file.

### Credits from on-screen text

<p>
<picture>
  <source srcset="assets/credits-text@2x.webp" type="image/webp">
  <img src="assets/credits-text.png" width="100%" alt="A player shows end credits. Boxes are drawn around three credit lines, the lines are read into a list, the start of the credits is marked on the progress bar, and the playhead jumps to the end.">
</picture>
</p>

One source identifies the start of the end credits using `Read credits text`. It scans the last few minutes of an episode for "credit" lines on screen with text recognition. This acts as a backup for shows not covered by other sources. It can read English, Korean, Chinese, and Japanese text. The text source patches do not include text modes yet. When Vol0 is installed, it does nothing until Vol0-Eng is also installed.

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

If an episode has no opening sequence, a credits entry near the start may appear as an opening sequence. This guard filters out those credits entries. It keeps openings that TheIntroDB wrongly tags as credits. Self-tests show it works in Stremio’s player and Vimu.

### Auto-pick best stream

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="A stream list for an episode. The CAM and telesync rows are struck out, the rest re-rank, and the list collapses to the cached 2160p single-episode stream, which starts.">
</picture>
</p>

The best available stream plays instantly with one tap of Play. Addon results often include CAM copies, wrong episodes, or warning cards. These are filtered out by removing CAM, telesync, and screener copies, wrong season or episode numbers, addon warning cards, and external web links. The remaining results are then ranked. If no available streams work, the list stays onscreen.

| Rank | Rule |
|---:|---|
| 1 | Single-episode file before a season pack |
| 2 | Cached before uncached |
| 3 | Resolution (requires an explicit 4K label such as `2160p` or `4K`; a bare `UHD` tag does not count) |
| 4 | HDR or Dolby Vision, then file size, codec, and seeders |

Next-episode prefetch (`Prepare next episode`) finds the optimal stream of the next episode in the background. It lets the next episode start immediately when Next is pressed, the episode ends, or Binge is used.

### Per-show track memory

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="A player with an audio and subtitle panel. Japanese audio and English subtitles are picked once, and the show's next episodes switch from default tracks to those choices.">
</picture>
</p>

The Vimu and Stremio players always default to Japanese audio and English subtitles after the user sets those preferences once. The SDH subtitle filter `Avoid SDH subtitles` prefers subtitle tracks that are not for the hearing-impaired.

### External player hand-off

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio hands the episode, start position and subtitles to an external player window. Positions flow back every 10 seconds, and when the episode finishes the next one starts in the same player.">
</picture>
</p>

Stremio tracks your viewing progress and binge watching. You can keep watching with your player. The start position, episode, title, and subtitles are sent to the player. Progress is tracked, and the next episode starts in the same player. Vimu updates its position every 10 seconds. This keeps your progress even after a crash. If you press Back, Home, or quit early, the next episode will not start. All three players (Vimu, mpv, and Just Player) are tested and work fine.

### Spoiler shield

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="An episode list. Watched episodes show their picture and title. Unwatched ones are blurred and titled Episode 3 and Episode 4. Once episode 3 is watched, its blur lifts and its title appears.">
</picture>
</p>

`Hide spoilers` disables thumbnails and information for unreleased episodes. It replaces their titles with `Episode N`. Each episode appears after you watch it.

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

Most Stremio intro skip implementations target desktop Stremio Enhanced or Stremio Web. They rely only on community timestamp databases. Stremio Morphe Patches run natively inside the official Stremio Android phone and Android TV apps, plus Vimu. They add on-device audio detection for cases when no database timings exist.

| Project | Platforms | Timestamp sources | On-device audio detection | Cost / License |
|---|---|---|---|---|
| **Stremio Morphe Patches** (this project) | Android phones, Android TV, Google TV, Fire TV, Vimu | Embedded chapters, IntroKiller Engine, AniSkip, TheIntroDB, IntroDB.app, SkipDB | Yes (Fingerprint Lookahead, borrowed chapters, theme-song fingerprints, AnimeThemes matching) | Free, GPLv3 |
| Stremio Enhanced plugins (`stremio-skip-button`, `TheIntroDB/stremio-enhanced-plugin`) | Desktop (Stremio Enhanced) | Community databases | No | Open source |
| `stremio-web-intro-skip-userscript` | Stremio Web (browser) | Community databases | No | Open source |
| Nuvio | Android TV / mobile | Embedded chapters + 3 online databases | No | Unknown |
| Jellyfin Intro Skipper | Jellyfin server (not Stremio) | Server-side audio analysis | Server-side (not on device) | Open source |

## FAQ

### How do I skip intros in Stremio on Android phones?

Install [Morphe Manager](https://morphe.software). Add this patch source (`https://morphe.software/add-source?github=tikkamasalla/stremio-morphe-patches`). Select **Stremio** (`2.4.0`, `2.5.0`, or `2.7.1`). Keep **Intro Skip** enabled. Patch and install the APK. You get a touch Skip button, coloured progress bar skip marks, exact seeking, and a native **Mod settings** section at the top of Stremio Settings.

### How do I skip intros in Stremio on Android TV, Google TV, or Fire TV?

Add this source using Morphe Manager. Update Stremio TV (`1.6.12` or `1.10.4`–`1.14.1`). The remote-friendly intro, recap, and credits skipping works in Auto and Manual modes on these devices. On TV `1.10.4` and above, access Mod settings from the top row of Stremio Settings. You can also hold the `Back` button anywhere outside the player.

### Is Stremio Intro Skip free and open source?

All the mods in this repository are free. They are released under the GPLv3 license. You do not need an API key, Stremio Supporters subscription, or a separate media server.

### Does intro skip work without online database timestamps or chapters?

Fingerprint Lookahead compares surrounding episode audio on the device. It detects intros and credits not found in any database. Theme-song fingerprints depend on a database. They cover over 4,000 shows on the first episode you play. Anime theme-song matching finds official openings and endings from AnimeThemes.moe. Borrowed chapters copy marks only from another release of the same episode. Audio alignment must confirm both files are identical first.

### Does it support external players like Vimu, mpv, and Just Player?

Yes, Stremio can send episode information about the currently playing episode to external players. It can also send the user's position and subtitles. Stremio saves progress back to itself. It launches the next episode when one finishes. Vimu `12.00` has seven dedicated patches. These include native Intro Skip (Vimu) and crash recovery.

### Can I keep the official Stremio app installed side by side?

Yes. Users can permanently install the patched build on their device using the optional **Side-by-side install** patch. This patch is off by default. It installs the patched build as **Stremio Morphe** (`com.stremio.one.morphe`) alongside the original Stremio app.

### Are these ReVanced patches for Stremio?

These patches use the Morphe patch format, similar to ReVanced patches, and are applied via Morphe Manager or Morphe Desktop.

## Known limits

* **Embedded chapters:** Read from Matroska and WebM files streamed over `http(s)`.
* **Unmarked scenes:** Online credits timestamps can skip over an unmarked mid-credits or post-credits scene.
* **Theme-song fingerprints:** The first 6 minutes of each episode is scanned to find the song. This allows users with very large files or especially slow connections to skip the opening in two jumps.
* **Next-episode previews:** At the moment, the process of identifying preview cards from on-screen text is not dependable. Out of 148 test scans, none was found.
* **Required settings:** The `Remember tracks` torrent streaming function requires Stremio's built-in "auto select" option on builds newer than 1.6.12. The `Auto-pick` torrent streaming function requires `Always show stream list` to be turned off.

## Network connections

Besides the regular traffic from Stremio, your add-ons, and your debrid service, the only other hosts that the patches connect to are:

* **Skip timestamps:** `api.aniskip.com`, `api.theintrodb.org`, `api.introdb.app`, `api.skipdb.tv`, and `raw.githubusercontent.com` (for this project's published timings file).
* **Theme-song fingerprints (only when `Fingerprint Lookahead` is on):** `raw.githubusercontent.com` (this repository's `fingerprints` branch). The request names only the show's IMDb id.
* **Anime theme-song backup (only when `Fingerprint Lookahead` is on):** `kitsu.app`, `graphql.anilist.co`, `graphql.animethemes.moe`, and AnimeThemes' audio host.
* **Show matching:** `graphql.anilist.co`, `kitsu.app`, and `v3-cinemeta.strem.io`.

The patches send only the show or movie title or ID, the season, episode number, and file duration if the source requires it. They never send account credentials, stream URLs, or debrid keys.

## Help

If a patch fails or malfunctions, submit an issue. Include your app version, device model, the Morphe log, and relevant logcat lines. You can find logcat filter tags in the [feature guide](docs/FEATURES.md).

To build the patches from source, run `./gradlew :patches:build` and then load `patches/build/libs/patches-*.mpp` in Morphe Desktop.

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

AzukiSensei began this project at [aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio) under GPLv3. They rewrote it to add chapter-based skipping, IntroDB support, and new skip logic. The SDH annotation rules come from the liongalahad-nuviotv-morphe-patches (GPLv3).

## License

GPLv3, see [LICENSE](LICENSE).
