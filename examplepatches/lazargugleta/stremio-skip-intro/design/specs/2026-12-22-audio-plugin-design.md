# Audio plugin: design

**Why:** a stream often lacks the language the user wants. Subtitles can already be added from outside; audio should work the same way. The subtitles panel should also be grouped by language.

## What it does
- A new "Add audio" button in the player bar opens a panel with languages on the left (with counts) and releases on the right. The preferred audio language opens first.
- Releases come from the user's own stream addons, for the same film or episode. Well-seeded, smaller releases from the same source (WEB, BluRay) come first.
- **Open file from PC** for a local audio file, matched to the film in the same way.
- Picking one reloads the film at the same spot with the new audio selected. The original audio stays in Stremio's audio menu. If the new audio fails, the original stream comes back.
- The real languages in a release are checked before it is used, because release names can be wrong.
- The new audio is shifted to match the film. When unsure, the panel says so and offers a manual delay.
- The subtitles panel uses the same two-column layout.

## Not in this version
macOS, Linux, Android. Audio that runs at a different speed (some TV versions) is refused.

## Approaches
1. **Join the two sources inside mpv (picked).** Stremio's shell refuses `audio-add`, but accepts `loadfile` with any address, including mpv's `edl://`, which plays one file with another file's audio. mpv keeps them in sync, and the tracks appear in Stremio's own audio menu.
2. Play the second audio in the page and mute mpv. Two clocks that drift apart, and Stremio's menus wouldn't know about it.
3. Merge the files with ffmpeg first. Exact, but needs the whole download before playing.

The user chose other releases as the source, knowing that each pick downloads a second copy of the film.

## How
- `edl://!new_stream;!no_clip;!no_chapters;<film>;!new_stream;!no_chapters;<release>,start=<s>`. Addresses use mpv's `%length%` quoting, which counts bytes.
- Stremio's server opens a release (`POST /<hash>/create`) and reports its length and audio languages (`/hlsv2/probe`).
- Matching compares the two waveforms (phase correlation at 8 kHz), because the shared music and effects are the same recording. Loudness patterns were tried first and were too weak: speech drowns them out.
- Measured on one real film (Thai film, Hindi dub from another release): right matches scored 12 to 33 against 7 to 11 for the runner-up, wrong ones never above 9.1. The limit is 11.5 and 1.4 times the runner-up. Mostly spoken stretches can need up to 90 seconds of audio.
- Both samples are faded in and out over half a second. Without that, a plain test tone matched a film with a score of 38, only because both started with a sharp cut.
- All tracks in a file share their timing, so the release's other tracks are tried too. One in the film's own language matches at once (score above 200).
- The decoder drops the start-up samples listed in each file's header (`elst`: 1024 or 2048, so 21 or 43 ms), and they are added to a piece's start time. Checked against ffmpeg with AAC, AC-3 and E-AC-3 in MP4 and MKV.
- Speed differences of 0.1 % are handled by cutting the added audio into 80-second pieces.
- A release that starts later than the film would need silence at the start, which `edl://` can't express, so its own first seconds fill the gap.
- Files from the PC: a page can't see a file's path, so the watcher asks for it over the debugging port (`DOM.getFileInfo`).

## One click per language (added 2026-12-22)
The user found picking releases, or any setup outside Stremio, too much work. Their plan is unlimited, so a second copy is fine when the connection can carry it. The one that worked in the test was 3.2 GB, larger than the film's own file.
- The panel lists languages only. A click tries that language's releases until one works.
- Only releases that fit are used: size / length must stay under 80 % of what the connection has left beside the film. Without a higher measurement it assumes 1 MB/s.
- Five releases are opened at a time, 20 seconds each. Measured on one film: 3 of 11 dubbed releases answered, all within 10 seconds; waiting 50 seconds added none.
- A release is dropped after 20 seconds of too little speed, or 40 seconds without usable audio. The second case is a file without an index: Stremio downloads it from the beginning to reach the current spot.
- Releases marked "Multi" that don't name their languages are tried last.
- A release whose timing can't be confirmed is only used when no other one can.
- "Try another release" goes back to the one that was playing, with its timing and manual shift, when no other works.
- English that is only known from a flag beside another one is shown as "not sure": the flag often stands for subtitles.
- Rejected: extracting the audio on a private server (copyright complaints), and Seedr or Webtor (manual steps, or a paid plan).
