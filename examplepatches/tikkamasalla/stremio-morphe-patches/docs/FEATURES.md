# Feature guide

The [README](../README.md) covers the technical requirements, thresholds, and core code for the Stremio Intro Skip and Morphe patches. It applies to Android devices, Android TV, Google TV, Fire TV, and Vimu.

## Skipping

Chapter-aware skip sources either bypass introductions, recaps, and credits automatically using `Auto` mode or show an on-screen skip button with `Manual` mode. The embedded chapters have priority. This process does not require API keys.

### Skip settings

These configurations can be adjusted within the Mod settings; with the following options for each feature.
* **`Intro skip`:** Main switch (on/off). Turning this off stops all lookups and hides the skip button. On Stremio, the `Next episode` pill still appears for series.
* **Anime openings:** On/off.
* **Mode:** `Auto`, or `Manual`.
* **Recaps:** On/`Off`.
* **`Skip credits`:** `Auto`, `Button`, or `Off` (default `Auto` on Stremio, `Button` on Vimu).
* **`Skip previews`:** On/off (default on on Stremio, off on Vimu).
* **`Show skip marks`:** This is enabled by default. It is represented by colored segment markers on the progress bar on all Stremio platforms (`1.6.12`, `1.10.4`-`1.14.1`, `2.4.0`, `2.5.0`, `2.7.1`) and Vimu `12.00`; yellow (`#F2C849`) for intro, coral-red (`#EB5E6B`) for recaps, blue (`#57A7E7`) for credits, and green (`#63A665`) for previews.

### Timestamp sources and lookup rules

The patch checks sources in this order:
1. Embedded chapters in the video file
2. This project's published timings
3. AniSkip (anime)
4. TheIntroDB
5. IntroDB.app (fills in missing segment types)
6. SkipDB (final fallback)

#### Runtime verification

Online timestamps are used if your file's runtime matches the source and differs by no more than 2 seconds. If the player has not processed the file's duration, it waits until the duration loads to enable this.

#### Retries

Nothing waits for a slow or offline server before playing. The system uses whatever sources respond immediately. Failed sources retry after 5, 20, and 60 seconds. Late answers slot in without causing a second skip.

#### Anime and ID matching

The new patch first identifies the specific season and cour, or broadcast block like "Part 2" of an anime series, for each anime. Then it queries AniSkip. It keeps recaps that start at `0:00` and last between 10 and 180 seconds. To provide a comprehensive service, Stremio provides either the IMDb or Kitsu id from its video metadata. AniSkip works with Kitsu ids. IntroDB.app and SkipDB only work with IMDb ids and are ignored for Kitsu-only anime.

#### Playback controls

Picking up an episode inside its opening still triggers the skip. If you seek or rewind into a skipped section, the Skip button remains visible. The player does not jump automatically in this case. Remote keys always work and are never blocked.

### Chapter rules

Intros: `Opening`, `OP`, `Opening Credits`, `Main Titles`, `Title Sequence`, and `Theme` are intro chapters or close variations. Their edges determine the online timestamps. Generic `"Intro"` chapters: An `"Intro"` chapter counts as an intro only if AniSkip, TheIntroDB, or IntroDB.app agree within 15 seconds. If no intro chapters are online, Vimu accepts a standalone "Intro" chapter if it is 20-150 seconds long and starts after `0:00`. Stremio ignores solitary "Intro" chapters not confirmed by other sources. Credits and `post-credit` scenes: Using Skip credits moves the file to the end of the credits, leaving `post-credit` scenes. Post-credit chapters titled `mid-credit`, `stinger`, `epilogue`, or `bonus scene` are never skipped. They mark the end of any credits segment. `Ending` chapters: `Ending` chapters are part of the story unless they start in the final 20% of the file, are 240 seconds or less, and are confirmed by an online credits entry within 15 seconds, followed by another preview or credits chapter, or are the final chapter of the file. Previews: Previews from specific chapters or online sources follow your `Skip previews` setting for automatic skip or button. Previews predicted by the patch, such as the brief tail after credits or parts found in the first few subtitle dialogue lines, always show a button, even in `Auto` mode.

### Safety checks

The patch either removes or leaves out incomplete or contradictory timestamps to avoid cutting into the story:
* **Series confirmation:** Skipping stays off until the video id or Stremio’s meta data confirms the title is a series episode.
* **Missing boundaries:** Segments that do not have an end time are disregarded. Introduction, recap and credit segments that do not have a start time are also ignored.
* **Open-ended credits:** One exception to this is certain credits that only have a starting time and no end time, only applying after the file runtime loads, only if they begin in the last 40% of the file and only if the source's file length matches yours.
* **Long credits:** In shows with online credits lasting more than 180 seconds, the Skip button is always displayed instead of the `Auto`-skip function, even when in `Auto` mode (although a shorter window can still overlap an unmarked scene).
* **Source overlap:** When two online sources closely agree on a segment, only their overlapping time range is skipped.
* **Early-outro guard:** An early credits entry on an episode with no intro is dropped so an early outro is not offered as `Skip intro`. The only exception is TheIntroDB, which occasionally mislabels a real opening as credits; those entries are treated as the intro.
* **Conflicts at `0:00`:** When there is a disagreement between sources regarding a segment beginning at `0:00`, the Skip button is displayed, rather than automatically skipping.

### Local audio detection and fallbacks

* **Fingerprint Lookahead (`Fingerprint Lookahead`, on by default):** Cross-episode audio fingerprinting. When `Prepare next episode` locates the next episode's file, an isolated background process fingerprints the audio at the start and end of that file and matches it against other episodes of the show. Because the analyzer runs in its own process, a crash inside it never interrupts playback. At least 2 other episodes must match to report a segment. Results rank below all other sources, follow your `Auto` or `Manual` setting, and apply strictly to the exact file analyzed. If analysis finishes while you are already watching inside the detected segment, the player shows a Skip button and never jumps automatically. Quotas cap usage at 1 attempt per episode per day, 24 episodes per show per day, and 100 GB of data read per day.
* **Borrowed chapters with audio-proof alignment (`Borrow chapters from other releases`, on by default):** This function works on its own apart from `Fingerprint Lookahead`. It copies the intro and credit chapter marks from another release of the same episode after confirming that both audio files match through an audio alignment check. If the alignment does not match, none of the chapter marks are copied. In a test that was conducted using 40 pairs of files, 44 out of the 45 copied segments were within 1 second, with a median error of 0.001 seconds and zero story cuts, and all 62 deliberately mismatched pairs were rejected.
* **Theme-song fingerprints:** Runs when `Fingerprint Lookahead` is on. It grabs the show's fingerprint file from the `fingerprints` branch of this repository (over 4,000 shows, 4 to 25 KB each), listens to the first 6 minutes of the episode, and skips the opening in one jump as soon as it finds the song. The skip begins 2 seconds into the song as a safety margin, and only fills in intros that are missing.
* **Credits from on-screen text (`Read credits text`, on by default):** It checks for credit cues that appear on the screen in the final few moments of an episode and denotes where the end credits begin. This feature remains inactive until the text models have been installed.
* **Anime theme-song matching:** This runs when `Fingerprint Lookahead` is on, and an anime with a Kitsu id still lacks an intro or credits. It matches the show's official opening and ending songs from AnimeThemes.moe against the episode audio. It uses a single episode, so it works where comparing episodes cannot. It only fills in missing segment types and does nothing if the exact show cannot be confirmed. In a test across 123 episodes on a PC, it found 82 of 114 intros and 80 of 105 credits, with no incorrect skips, and took Blood+ from 0 of 5 intros found to 5 of 5. The App matcher agreed with the PC build on all 99 episodes compared.

## Streams

### Auto-pick best stream

This feature lets users start playing an episode using the highest rated stream. Users do not need to open the stream list for that episode. By default, the `Auto-pick` function is enabled. The stream list is not shown by default. To access the stream list, users must long-press the episode.

If a cached stream is available, `Auto-pick` waits 4 seconds before playing. If none are available, it waits 8 seconds. It filters out CAM, telesync, screener copies, wrong season or episode numbers, addon warning cards, and external web links. If all streams are filtered out, it shows the stream list.

The remaining streams are then ordered as such:
1. Single-episode file before a season pack
2. Cached before uncached
3. Resolution (requires an explicit 4K label such as `2160p` or `4K`; a bare `UHD` tag does not count)
4. HDR or Dolby Vision
5. File size (no size cap)
6. Codec
7. Seeders

### Preload and spoiler controls

* **Next-episode prefetch (`Prepare next episode`):** While the user is watching an episode, the best stream for the next episode gets chosen in the background and readied, so pressing Next, finishing the current episode, or using Binge launches the next episode instantly. This feature requires `Auto-pick` to be on, `Always show stream list` to be off, and `Prepare next episode` enabled. If the prepared stream cannot be launched within 25 seconds, the patch will drop the stream.
* **Spoiler shield (`Hide spoilers`):** This is an optional toggle that hides thumbnails of unwatched episodes and synopses, instead displaying “`Episode N`” as the title.

## Tracks and subtitles

Each show has a memory bank for the set track. You choose an audio or subtitle language once. Every following episode of that show uses your choice by default. This saved preference works across both IMDb and Kitsu ids. It applies to Stremio's built-in player and Vimu.

On Stremio `1.6.12`, the remembered languages are set as the player's preferred tracks before playback starts. This avoids changing tracks while streaming and prevents rebuffering. Vimu first checks your saved preferences for that show. If none exist, it uses its default rules for language. Without saved preferences, Vimu defaults to Japanese for anime, then the user's Stremio selected audio language, and then English. For anime subtitles, it prefers a full dialogue track in your language over a Signs and Songs track. The client always prefers a regular dialogue track over an SDH track. If only an SDH track is available, the sound cues are removed. This also applies to subtitle tracks embedded in the video file in Vimu. When opening Vimu, Stremio sends your preferred subtitle and up to five backup subtitles. It starts with your preferred language, then English. If your preferred subtitle is not in the video file, Vimu selects the best add-on subtitle by default. It also shows other options in its subtitle menu. You can use the remote's `GREEN` or `GUIDE` key to cycle through available add-on and embedded subtitles. You can also turn subtitles off with these keys.

## External players

External player hand-off has been tested only with Vimu, mpv, and Just Player. Public Android intent APIs have been used for MX Player and VLC. Their compatibility has not been tested yet.

If no default player is set and Vimu is not installed, Android shows the system app chooser. Choosing MX Player saves it as your default player. This remains until you press `Forget remembered player` in the Mod settings.

* **Progress and crash recovery:** An episode will not be marked as watched if the Back or Home button is used in any external player. An episode is only marked as watched at a 90% watch progress or if the episode ends genuinely. Vimu stores its episode playback progress in a local journal every 10 seconds, and on pause, permanently saving its progress, ensuring you do not lose your position even upon crashing. Stremio accesses this journal when the player is open and on cold starts (cold-start recovery works on `1.6.12` only).
* **Binge with external players:** This feature is enabled by default, but only for series. When an episode ends genuinely, the next one starts automatically in the same external player. Utilizing the Back or Home buttons, or stopping the playback early, will never launch the next episode, though. Since VLC and mpv do not return results on a normal exit, the patch verifies the known file runtime to differentiate an early exit from a genuinely finished episode, and does not launch the next episode if the runtime is unknown.

## Settings and playback extras

The `Mod settings` option compiles all patching options into one screen. On TV `1.10.4` and newer, open `Mod settings` from the top of Stremio Settings or hold `Back` anywhere outside the player. On phone `2.x`, you can select the mod settings at the top of Stremio settings, launch it using a shortcut, or open App info -> Settings. It adds several playback and privacy settings.
* **`Player clock` (`Player clock` patch, Stremio 1.6.12):** Displays the current time on the top right corner of the video player (based on the user's device settings, either 12-hour or 24-hour clock), and the expected time the media will finish (`Ends at HH:MM`, modified according to playback speed). This matches the in-built clock that was introduced in Stremio TV `1.10.4+`. To toggle this, modify the `Show clock in player` in Stremio Settings > Playback (by default, this is set to `With controls`, but can be changed to `Always`, or `Off`). If this is used on Stremio `1.10.4` and newer, it cleanly no-ops, so there is never a duplicate overlay.
* **`Block tracking` (`Block tracking` patch):** Sets manifest `<meta-data>` flags that disable Google Analytics for Firebase (`firebase_analytics_collection_deactivated`, ad storage/personalization defaults) and Facebook SDK automatic event logging and auto-init.
* **`Remove unneeded permissions` (`Remove unneeded permissions` patch):** Removes ad-only manifest permissions (`AD_ID`, Android `ACCESS_ADSERVICES_*`, and `BIND_GET_INSTALL_REFERRER_SERVICE`).
* **Smoother playback (Stremio player):** Allows for frame-rate matching under `Match frame rate` (`Seamless only`, `Always`, or `Off`).
* **Larger playback buffer (Stremio player):** On by default. Buffers 50-120 seconds ahead (up to 256 MB) to reduce stalling on high-bitrate streams.
* **Playback diary:** Enabled by default, it creates a small local log file that can be accessed using `adb pull`. It never logs stream URLs or account information.
* **Enable debug mode (Intro Skip patch option):** Whenever a user starts a playback, it opens an on-screen log window showing the detected title, season, episode, and the API responses.

## Stremio version differences

Stremio 1.6.12 is the baseline build, displaying patch options as rows in its settings menu (`Hide spoilers` in `Interface`, everything else in `Playback`).
Skips use an exact seek. The progress bar shows colored skip marks. It also receives the `Player clock` patch, which matches the built-in clock on newer Stremio TV versions. It supports cold-start external player recovery.

Stremio versions 1.10.4, 1.12.0, 1.13.1, 1.14.0, 1.14.1, 2.4.0, 2.5.0, and 2.7.1 use the Compose player architecture. The patches hook the app's core layer, Compose seek bar, and playback engines directly. `Intro Skip`, `Auto-pick`, `Hide spoilers`, `Remember tracks per show`, `Avoid SDH subtitles`, `External player progress`, `Binge`, `Mod settings`, `Block tracking`, and `Remove unneeded permissions` work on these versions with some version-specific caveats.
* **Progress bar skip marks:** Skip marks of different colours are displayed on the compose seek bar in Stremio across the TV interface from `1.10.4` to `1.14.1`, and on the phone from `2.4.0` to `2.7.1`; yellow for introductions, coral-red for recaps, blue for credits, and green for previews.
* **Exact seeking:** With the use of ExoPlayer and mpv as engines, the skips land on the exact time, just as they do on `1.6.12`. Skips which are performed by you, maintain Stremio's keyframe increments.
* **Mod settings access:** For TV users `1.10.4`–`1.14.1`, you can access `Mod settings` from the top row in the Stremio Settings menu or by holding `Back` from anywhere outside the Stremio player. On mobile devices `2.4.0`–`2.7.1`, you can do so by selecting `Mod settings` at the top of the Stremio settings (above `Account`), long pressing the Stremio app icon, or through App info -> Settings.
* **Player clock:** Still, for the newer Stremio TV builds (`1.10.4`+), the built-in player clock from Stremio is already included, so the `Player clock` patch is simply unused and does not interfere with these builds.
* **Remember tracks:** It simply recalls the language, does not remember "Subtitles off," and needs the built-in "auto select" Stremio option enabled.
* **Avoid SDH:** It disables subtitle formatting designed for hearing-impaired viewers when using the Exoplayer engine and enables the filtering of such formatting when using the MPV engine.
* **Skip broken styled subtitle lines:** This functionality is available on `1.6.12`, `1.10.4`, `2.4.0`, `2.5.0`, and `2.7.1`, as well as on Media3 `SsaParser` builds that have been obfuscated with R8.
* **Next episode launch:** If the next episode was prepared during playback, it starts right away. Otherwise, the stream page for the next episode opens and `Auto-pick` starts it.

## Vimu patches

Vimu `12.00` (`net.gtvbox.videoplayer`) has seven dedicated patches:
* **Intro Skip (Vimu):** Utilizes the same timestamp sources and safety guidelines as Stremio. Adds options in the Vimu Settings menu for skipping intros, anime openings, `Auto`/`Manual` operation, recaps, credits (`Auto`/`Button`/`Off`), previews, and preferred audio language.
* **Intro Skip native fix (Vimu):** Utilizes a 2 byte fix in the `libmediaengine.so` file to avoid a native crash during quick seeks. Supports both `armeabi-v7a` and `arm64-v8a` (`arm64` support was added in 1.7).

## Reporting a problem

Report any issues with the app version you are using. Include your device model. Provide the Morphe log if patching failed. Attach the required logcat lines.
* **Stremio log tags:** `IntroSkip`, `IntroSkipPort` (hooks on `1.10.4` and newer), `AutoPick`, `TrackMemory`, `ExtProgress`, `BingeDbg`, `SdhAvoid`, and `ModSettings`.
* **Vimu log tags:** `VimuIntroSkip`, `VimuResult`, `VimuTracks`, `VimuAddonSubs`, `VimuSubDialog`, and `VimuFix`.

To filter the Stremio logs use:

```bash
adb logcat -s IntroSkip IntroSkipPort AutoPick TrackMemory ExtProgress BingeDbg SdhAvoid ModSettings
```
