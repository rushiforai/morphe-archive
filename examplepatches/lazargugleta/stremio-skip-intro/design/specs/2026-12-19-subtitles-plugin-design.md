# Subtitles plugin: design

**Why:** Torrentio streams often come without subtitles. Stremio then greys out its subtitles button, and it has no visible way to load a file. The user wants subtitles on anything, as a feature separate from Skip Intro.

## What it does
- A new "Add subtitles" button in the player bar opens a panel.
- **Open file from PC:** `.srt`, `.vtt`, `.ass`, `.ssa`, by file picker or by dropping the file on the player. Files that Stremio would reject (BOM, missing or odd numbering, loose timestamps, old encodings) are repaired first.
- **Search online:** OpenSubtitles' Stremio service, no account. The language defaults to Stremio's own subtitle language. Results closest to the playing file come first.
- The chosen subtitle turns on at once and is listed in Stremio's own subtitles menu, so its size and delay controls work.
- It has its own file and its own on/off switch, and works with or without Skip Intro.

## Not in this version
macOS, Linux, Android, other subtitle sites, accounts. Online search needs an IMDb or Kitsu id.

## Approaches
1. **Page plugin (picked).** Reuses the Skip Intro watcher.
2. Subtitles addon. Can't add a button or open a local file, and would duplicate OpenSubtitles v3.
3. File button only, next to the OpenSubtitles v3 addon. Smaller, but the user chose the full version.

## How
- Subtitles are handed to Stremio as a synthetic file drop on `window`. Stremio Web already turns dropped files into a local track and selects it, so nothing in the player is patched.
- Stremio recognises a dropped file by MIME type or first bytes (`1\n` for SRT, `WEBVTT`), so every file is rewritten as UTF-8 that starts that way. ASS files get a leading `1` line, which ASS parsers ignore.
- Kitsu ids are converted through the Anime Kitsu addon's metadata (`imdb_id`, `imdbSeason`, `imdbEpisode`).
- Ranking: same source (WEB, BluRay, ...) counts most because it decides sync, then release group, then resolution. Forced subtitles go last.
- The watcher handles a list of plugins. `launcher/disabled.txt` names the ones that are off, and `launcher/Set-StremioPlugin.ps1` edits it.

## Automatic timing (added 2026-12-20)
**Why:** the best match for a film was about 0.95 s early. Release names can't reveal that, only the audio can.

- The plugin reads the stream's audio from Stremio's own local server (`/hlsv2`, 4-second audio pieces), measures how loud the speech band is every 20 ms, and slides the subtitle's on/off pattern over it to find the best fit. Nothing leaves the PC.
- It starts with the 3 minutes around the playing position (already downloaded) and extends to 9 if the result isn't clear. Measured on a real film: 3 minutes gave the right answer in 10 of 10 places, within about 0.1 s. Subtitles of another show never passed the threshold.
- A second step lines up only the moments where speech begins, because many files keep lines on screen too long. This brought repeated checks of the test film to within about 0.04 s in most places (one was 0.14 s off).
- Stremio's server runs one audio job at a time and answers one request at a time, so the plugin does too. Asking for all channels avoids a conversion (about 1 s instead of 9 s for 3 minutes).
- It also tries the usual frame-rate ratios (23.976, 24, 25), which make subtitles drift.
- While the video plays it checks again every 5 minutes, which catches drift and different cuts. It stops when the user picks something in Stremio's subtitles menu or presses C.
- No clear result: the subtitle is left exactly as it was, and the panel says so.
- Alternatives dropped: matching by file hash (rarely available), and running ffmpeg from the watcher (faster, but Windows-only and more moving parts).
