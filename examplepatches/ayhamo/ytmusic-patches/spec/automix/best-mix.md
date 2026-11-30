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

1. **[all] The action.** "Best Mix order" in the Automix overview, never run on its own. "Restore
   order" undoes it: the songs it moved go back to the order they had, the songs added since stay
   after them. Restore is offered until the queue is replaced (a new playlist, a radio: fewer than
   half of the songs it would move are still in it) and not while a sort runs. Neither runs while a
   mix is playing ("a mix is playing"): rewriting the queue would end it.

2. **[all] Which songs.** The song playing stays where it is and is where the path starts. The up to
   50 songs after it are sorted; any further songs stay after them as they were. YouTube Music's
   own Autoplay suggestions (the "automix" items after the queue) are not part of it.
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
       the gap is max(|r − 1|, |1/r − 1|). Up to 0.08: a beat-matched mix, **9 + 0.5 × gap / 0.08**;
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
   planner the way the Spotify bench plans (spotify-benchmark.md rule 5: Auto, default settings,
   playhead 30 s, earliest 34.5 s). The plan's answer replaces the prediction:

   | The plan | Cost |
   |---|---|
   | a beat-matched blend or filter mix with no warnings | 0 |
   | a beat-matched blend or filter mix with warnings (shortened, a length not used, …) | 4 |
   | a beatless bridge | 8 |
   | a fade that isn't beat-matched | 12 |
   | a straight hand-over or the plain fallback fade | 20 |
   | the planner failed | 40 |

   The pair's cost is then that, plus the prediction's part on top of its kind (the tempo gap's
   0.5 × gap / 0.08 and the soft terms of rule 4), so pairs the planner mixes alike keep the order
   the prediction gave them. (Classic's planner beat-matches nearly every pair; without these terms
   every checked pair would cost the same.)

   Then the search of rule 5 runs again from the current path (no new nearest neighbour), and the
   new neighbours are planned, until every pair next to another in the path that can be planned has
   been, or 3 plans per song of the run were spent (the run's last round plans only as many pairs
   as the budget has left, in path order). A pair is planned once per sort.

   **[PC]** The plan's flags: `fallback` or `handoff`: 20; `bridge`: 8; style `crossfade`: 12;
   style `blend` or `filter`: 0, or 4 with `warnings`.

7. **[all] Writing the queue.** The sorted songs replace the upcoming part in one step: nothing is
   added or removed, the playing song plays on, and the songs keep everything YouTube Music knows
   about them (each queue entry is moved, not fetched again). Restore (rule 1) is one step too.
   Analyses are not waited for: Best Mix uses the saved ones and Apple's; Automix analyses the next
   songs as usual.

8. **[all] What it says.** One line: "Best Mix: N songs sorted, M pairs checked by the planner (K
   mix on the beat)", N the songs with a summary. Nothing moved: "Best Mix: the queue is already in its best order". Refused:
   the reason.
