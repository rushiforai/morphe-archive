# Best Mix

An action that reorders the songs coming up in the queue so the transitions between them are as
good as they can be. Asked for 2026-11-28 (master relaying the user's plan). The method is Orchard's
"Best Mix" (research/Orchard.md §3.2, research/BitChord.md "Best Mix"), not its code:

- a cheap predicted cost for every pair, from tempo, key, sub-bass, energy, loudness and vocals;
- a path through all of them at once: nearest neighbour, then Or-opt moves;
- then the app's own planner checks the pairs next to each other, and its answer replaces the
  prediction, at a budget of 3 plans per song.

Functions on the PC: `fromOurs` and `fromApple` (the summaries), `predict`, `planned`, `optimize`, `sortQueue` in
`src/automix/best-mix.js` (pure, no DOM); the queue read and rewrite in
`src/automix/crossfade-page.js`; the button in the Automix overview (`src/automix-overview.js`).
Test: `node scripts/best_mix_tests.mjs` (the cases in `best-mix-cases.json`).

## Rules

1. **[all] The action.** "Best Mix order" in the Automix overview, never run on its own. Pressed
   once, it keeps going (rule 9) until the queue is replaced, Shuffle is turned on, or "Restore
   order" is pressed. "Restore order" ends it and puts the songs not played yet back in the order
   they have in the playlist (rule 9.6). Neither runs while a mix is playing ("a mix is playing"):
   rewriting the queue would end it. (Until 2026-12-02 it sorted the queue's next 50 songs once,
   and Restore put back the order they had before.)

2. **[all] Which songs.** The song playing stays where it is and is where the path starts. The
   songs come from the whole playlist it plays from (analyse-queue.md rule 1: the queue, then the
   rest of the playlist), in blocks of up to 50 (rule 9). YouTube Music's own Autoplay suggestions
   (the "automix" items after the queue) are not part of it.
   - The song playing is the queue entry that plays it (or its song/video counterpart), not the
     queue's selected index as it stands: opened by a `watch?v=X&list=…` link, YouTube Music can keep
     the index at 0 while X plays further down (seen 2026-12-08, X 40 songs down). Its own Next goes on
     from X. When the same song is in the queue twice: the entry marked selected, else the one nearest
     the index. When nothing in the queue plays: the index.
   - A song with no summary (rule 3) keeps its place. It splits the songs into runs; each run is
     sorted on its own, starting from the song before it.
   - Fewer than 3 songs with a summary: nothing is sorted ("not enough songs with an analysis").

3. **[all] A song's summaries.** Two per song: its **head** (the first 30 s) and its **tail** (the
   last 30 s). From the song's saved analysis when it has one (source "ours"), else from Apple's
   analysis (apple-analysis.md rule 2, only while its setting is on; no audio downloaded and no
   offset check, since a summary needs no beat times; source "apple"), else none.

   | Field | From our analysis | From Apple's |
   |---|---|---|
   | `bpm` | head: `headBeats.bpm`, else `bpm`; tail: `tailGrid.bpm`, else `tailBeats.bpm`, else `bpm` | 60 over the median gap of the beats in the edge (8 at least), else `bpm.beginning` / `bpm.ending` |
   | `key` | `camelot` when `keyConfidence` ≥ 0.5 | `key.main` as apple-analysis.md rule 5.4 |
   | `subBass` | `subBassRatio` | none |
   | `loudness` | from `loudnessCurve` over the edge: 10 · log10(mean of 10^(v / 10)) − 0.691 (LUFS-like, ungated) | `loudness.beginning.value` / `loudness.ending.value` |
   | `energy` | the mean of `energyCurve` over the edge, over `energy` | `energy.beginning` / `energy.ending`, over `energy.main` |
   | `vocal` | the share of the edge where `vocals` is 0.25 or more (only the part its windows cover; none when they cover under 10 s of it) | the share of the edge in spans of strength `low` or more |

   A field the source lacks is none, and the terms of rule 4 that need it are left out.

4. **[all] The predicted cost** of A's tail into B's head (lower is better):
   - **The kind first:**
     - sub-bass contrast |A − B| ≥ 0.9 (two production styles): a play-out, **20**;
     - else the tempo gap, folded: r = B / A, halved while over 1.5 and doubled while under 0.67;
       the gap is max(|r − 1|, |1/r − 1|). Up to 0.12 (the planner's limit, `V2_MAX_STRETCH`; 0.08 until 2026-12-01): a beat-matched mix, **9 + 0.5 × gap / 0.12**;
     - else (further apart, or no tempo): a play-out, **20**.
   - **Then on top** (they order pairs within a kind; together at most 1.85, so none moves a pair to
     another kind):
     - harmony: 0.5 × (1 − h), h from the table below (no key on either side: left out);
     - style: 0.4 × min(1, contrast / 0.9);
     - energy: 0.3 × min(1, |A − B| / 1.5);
     - loudness: 0.3 × min(1, |A − B| / 12 dB);
     - both sung: 0.35 × clamp(2 × (A − 0.5)) × clamp(2 × (B − 0.5)) (clamp to 0 … 1).
   - The harmony table, by the semitones between the two tonics (folded to 0 … 6) and whether the
     modes match. A minor key and the major key 3 semitones above it (Camelot: same number) are
     "relative".

     | Same mode | h | Other mode | h |
     |---|---|---|---|
     | same key (0) | 1.0 | relative | 0.95 |
     | fourth or fifth (5) | 0.85 | same tonic (parallel) | 0.7 |
     | whole tone (2) | 0.65 | the relative's fifth (Camelot: neighbour number, other letter) | 0.6 |
     | minor or major third (3, 4) | 0.4 | anything else | 0.3 |
     | semitone (1) | 0.3 | | |
     | tritone (6) | 0 | | |

   - The first song of a run: the same cost from the song before the run (the playing song, or the
     song without a summary before it); 0 when that song has no summary.
   - A song never follows itself, nor another copy of itself (the same video twice in the queue, or
     the playing song again): such a pair costs 1000 and is never planned.

5. **[all] The search.** For each run:
   1. Nearest neighbour: from the song before the run, each next song is the cheapest one left (a tie:
      the one earlier in the queue).
   2. Or-opt: take a block of 1, 2 or 3 songs out and put it back anywhere else in the run; keep the
      move when the path's total cost drops by more than 1e-9. Try lengths 1, 2, 3, then each
      start from the first song on, then each place from the first on, and take the first move that
      helps; start again after each kept move; stop when none helps.

6. **[all] Checked by the planner.** The pairs next to each other in the path, where both songs have
   a saved analysis (a summary from Apple only is never planned), are planned by the app's own
   planner the way the Spotify bench plans (spotify-benchmark.md rule 5: Automix v2, Auto, default settings,
   playhead 30 s, earliest 34.5 s). The plan's answer replaces the prediction:

   | The plan | Cost |
   |---|---|
   | a beat-matched blend with no warnings | 0 |
   | a beat-matched blend with warnings (shortened, a length not used, …) | 4 |
   | a beatless bridge | 8 |
   | a fade that isn't beat-matched, a filter mix or an echo out (0 or 4 until 2026-12-22) | 12 |
   | a straight hand-over or the plain fallback fade | 20 |
   | the planner failed | 40 |

   The pair's cost is then that, plus the prediction's part on top of its kind (the tempo gap's
   0.5 × gap / 0.12 and the soft terms of rule 4), so pairs the planner mixes alike keep the order
   the prediction gave them. (Many pairs plan to the same kind; without these terms
   they would all cost the same.)

   Then the search of rule 5 runs again from the current path (no new nearest neighbour), and the
   new neighbours are planned, until every pair next to another in the path that can be planned has
   been, or 3 plans per song of the run were spent (the run's last round plans only as many pairs
   as the budget has left, in path order). A pair is planned once per sort.

   **[PC]** The plan's flags: `fallback` or `handoff`: 20; `bridge`: 8; style `crossfade`
   or `filter`, or shape `echo`: 12; any other `blend`: 0, or 4 with `warnings`.

7. **[all] Writing the queue.** The sorted songs replace the upcoming part in one step: nothing is
   added or removed, the playing song plays on, and the songs keep everything YouTube Music knows
   about them (each queue entry is moved, not fetched again). Restore (rule 1) is one step too.
   Analyses are not waited for: Best Mix uses the saved ones and Apple's; Automix analyses the next
   songs as usual. Once the queue is written (Best Mix order or Restore), the song now next is asked for at once,
   its download and then its analysis first in line, also while the song is paused (2026-12-02: pressed
   while paused, the new next song was downloaded but never analysed).
   **[phone]** Restore and the first block are written song by song with Add to queue, in order: Morphe's
   Jam bridge has no call that writes many songs at once. A Restore of 615 songs takes about 5 min, and
   Best Mix can't be pressed while it runs.

8. **[all] What it says.** One line: "Best Mix: N songs sorted, M pairs checked by the planner (K
   mix on the beat)", N the songs with a summary. Nothing moved: "Best Mix: the queue is already in its best order". Refused:
   the reason.

9. **[all] It keeps going** (asked for 2026-12-02 by the user: "first 50, then at 45 or so, check
   the next 50 and add them to the queue", random so each session meets new pairs, no duplicates).
   1. **The pool.** At the press: every song of the playlist (rule 2) but the one playing. A song
      leaves the pool once it is put in the queue, and never comes back in this run: no song is
      queued twice. Songs YouTube Music can't play here are not in it (analyse-queue.md rule 1).
   2. **A block.** Up to 100 songs drawn at random from the pool (all of it when fewer). The drawn
      songs with no summary (rule 3) get their share of the 50: as many as their share of the draw,
      rounded (24 of 100 drawn: 12). The rest of the block is the drawn songs with a summary,
      chained from the song the block follows: each next one the cheapest left by rule 4 (too few
      of them: more songs with no summary). The ones with no summary come after them: they cannot
      be judged. That is the block; it is then sorted as rules 2 to 6 sort, from the song before it.
      The drawn songs not taken go back to the pool, so none is left out, only later. (Pool 50 or
      less: all of it.) (Until the first live test, 2026-12-02, every drawn song with no summary was
      taken: 24 of a block of 50 could not be judged.)
   3. **The first block** replaces everything after the playing song.
   4. **The next block** is added after the last song of the queue once 5 or fewer songs are left
      after the playing one, never while a mix is playing (it waits for the mix to end). Songs the
      listener added themselves stay where they are. When the pool is empty it ends ("every song of
      the playlist has been queued"). One block at a time: a check that comes while another is
      still working does nothing. A block takes a while to draw (Apple's lookups, 10-30 s): before it is
      added the queue is read again, and a mix begun meanwhile (waited out), a queue that is no longer
      the run's own (rule 9.6) or Shuffle turned on gets none of it; its songs go back to the pool (until
      2026-12-16 the PC added it without looking). After the append the queue is read again (once more when that read
      fails); only the songs found in it leave the pool, the rest go back to it. When it can't be read
      at all, the whole block counts as written and none goes back, so none can be queued twice (rule
      9.1; 2026-12-09, from the phone's audit: a failed read had put every appended song back). A block of which no song landed is tried again at the
      next check; three such blocks in a row end it ("the next block could not be added").
   5. **The queue is ours.** It is written the way YouTube Music's own "Add to queue" writes one
      (music/get_queue, the new queue context kept), and YouTube Music's own "load the playlist's
      next part" is turned off first: it fetches the next 50 songs of the playlist whenever fewer
      than 5 are left, as long as it holds the playlist's continuation, and without this its songs
      came after ours (duplicates, and one of ours skipped; seen 2026-12-02). Mix files' "Play these
      mixes" (mix-file.md rule 7) turns it off the same way. A platform that can't keep YouTube Music
      from adding songs again (its radio, the playlist's next part) and takes them out takes out only
      a run of 3 or more songs it didn't write that is mostly the playlist's own songs; anything else
      stays, so a whole album the listener adds is never taken out (2026-12-09). **[PC]** takes
      nothing out: the top-ups are off.
   6. **It ends** when the song playing is not one of the queue it wrote (a new playlist, a radio,
      a song picked elsewhere; a song the listener added with Play next or Add to queue is one of
      it: any song that was after the playing one at the last check, or songs it wrote still wait
      after it, 2026-12-09, from the phone's audit; a queue entry's song version playing in place of its video, as
      music-only plays it, is that entry: seen 2026-12-02, it ended Best Mix 4 s after the press), when YouTube Music's Shuffle is turned on (it reorders the whole
      queue, songs already played too, so they would play again), and on "Restore order". Restore
      writes the songs of the pool, and the ones queued but not played yet, in the playlist's
      order after the playing song. Best Mix ends once that order is written: while Restore writes it,
      no block is added and Best Mix order is refused, and a write that fails leaves Best Mix running
      with Restore to press again (until 2026-12-16 the PC ended it first, and a failed write left the
      sorted queue with no Restore). The same holds for "Best Mix order" pressed again and for "Play these
      mixes": the running one ends only once the new queue is written. Pressed again, the playlist's order
      stays the first press's (the queue is sorted by then), with songs new to it added at the end. When
      YouTube Music gives no songs the queue stays as it is. With Shuffle on, Best Mix order is refused
      and says so (audit 2026-12-22).
   7. **What it says**: rule 8's line for the first block, then "Best Mix keeps going: block N,
      Q of T songs queued".
