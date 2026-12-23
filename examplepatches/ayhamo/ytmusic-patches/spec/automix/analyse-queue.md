# Analyse the queue

An action that analyses every song in the queue and saves the result, so Best Mix (best-mix.md
rule 3) and the mixes have our own analysis for all of them, not Apple's or none. Asked for
2026-12-02 by the user ("anyway to like analyze all songs in a playlist? like a button"). Each
song costs a whole-song download (1.5 to 3 MB) and 20 to 35 s of analysis, so an 800-song playlist
takes several hours; songs analysed before cost nothing.

Functions on the PC: `analyseQueue`, `stopAnalyseQueue`, `analyseQueueState` and `onAnalyseQueue`
in `src/automix/crossfade.js`; the song list (`allQueueSongs`) and the download slot
(`spareFiles`) in `src/automix/crossfade-page.js`; the button in the Automix overview
(`src/automix-overview.js`). Test: `node scripts/automix_engine_audit_tests.mjs` ("Analyse the
queue").

## Rules

1. **[all] Which songs.** The song playing, the songs after it in the queue, then the rest of the
   playlist it plays from (the playing queue entry's own playlist id; the `list` of the player page's address only when
   the entry has none, since the page can show another playlist: audit 2026-12-22 [all]), each once, in that order. YouTube
   Music loads a long playlist into the queue about 50 songs at a time, so the playlist's own pages
   (100 songs each, up to 10,000 songs) give the rest. Radios and mixes (`RD…`) have no end: only
   the part already in the queue. If the playlist's pages fail, the queue alone. Songs YouTube
   Music can't play here ("Video blocked in country" in the queue, greyed out in the playlist) are
   left out, the playing one aside: it skips them anyway.

2. **[all] Skipped songs.** A song with a saved analysis is counted ("analysed before") and not
   downloaded. A song already marked too long (versions.md "Analysis length": over 15 minutes) is counted as too long.

3. **[all] One at a time, in its own slot.** One song is downloaded, then analysed, then the next.
   Its download has a slot of its own on the page (one song), apart from the mix's own three, so it
   never pushes out the file of the song playing or the next one; when the mix's own copy of the
   song is already there, that one is used, as is a copy an earlier run left in the slot (stopped
   before its analysis). The slot is emptied once the analysis has the bytes.
   A download waits 2 minutes at most and an analysis 5 minutes; then the song counts as failed and
   the next one starts. A failed song is not retried in the same run; a new run downloads it again
   (until 2026-12-16 a song failed or left in the slot by the run before got no answer on the PC, and
   waited out its 2 minutes).

4. **[all] A short rest.** 2 s between two songs that were downloaded.

5. **[all] Mixes first.** Nothing new starts while a mix is playing: the next download, and the
   analysis of a song already downloaded, wait for the mix to end ("waiting for the mix to end").
   The mix's own analyses go first in the analyser's line; this action's songs join at its end.

6. **[all] Start and stop.** Only from the button "Analyse the queue" in the Automix overview,
   never on its own. Not while Automix is off ("Automix is off"), and it stops if Automix is
   turned off. While it runs the same button reads "Stop analysing"; a stop takes effect before
   the next song (the song being analysed finishes). One run at a time, from the press on: while the queue
   and its playlist are still being read, a second press (from an overview opened again) is
   refused ("already analysing"). A stop or Automix turned off during that read ends it before any
   song. (Until 2026-12-16 the run counted only once the read was done.)

7. **[all] Progress.** The queue row's note shows "checked / total" and, when not zero, how many
   were analysed now, analysed before, failed, and too long; then "Queue analysed" or "Analysis
   stopped" with the same counts ("Analysis stopped" also when Automix was turned off, rule 6;
   until 2026-12-16 that showed "Queue analysed"). Reopening the overview during a run shows it again.
