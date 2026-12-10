# Apple's analysis

Apple Music keeps its own audio analysis for every catalog song: a beat and bar grid, the key, the
tempo, loudness, energy and vocal activity. An app may read it in place of its two models (the beat
model and the vocal model) and skip them. Asked for 2026-11-28 (master relaying the user's plan):
"Apple analysis shortcut".

The models are most of an analysis's time. On the PC one bench song took 23.6 s with them and 5.3 s
without (the rest: the decode, the low end, the key, the energy curve). The song's audio is still
downloaded: it is what plays, and rule 3 checks Apple's times on it.

Our own analysis stays the fallback for every song Apple doesn't have or rule 4 refuses.

Functions on the PC: `onsetEnvelope`, `checkOffset`, `toAnalysis` in `src/automix/apple-analysis.js`
(pure, no DOM); the lookup in `src/automix/bg-apple-analysis.js`; the wiring in `src/automix/host.js`
`analyzeSong`. Test: `node scripts/apple_analysis_tests.mjs` (the cases in `apple-cases.json`).

## Rules

1. **[all] The setting.** "Use Apple Music's analysis", on by default, under Automix. Off: every song
   is analysed by the app's own models, as before. Turning it either way redoes no saved analysis; a
   song analysed one way keeps it until the analysis is redone for another reason (rule 6).

2. **[all] Finding the song on Apple.**
   - The token: music.apple.com's web player token (the one the Apple animated covers use,
     canvas.md). Storefront `us`.
   - ISRC first, when the app knows it (protocol.md §7): `GET /v1/catalog/us/songs?filter[isrc]=<isrc>`;
     of several songs, the one closest in length.
   - Else a search: `GET /v1/catalog/us/search?term=<title artist>&types=songs&limit=10`, and the
     addon track matcher (protocol.md §7, `matcher-cases.json`) picks the row for the song (title,
     artist, length). No row the matcher accepts: not found.
   - Then `GET https://amp-api.music.apple.com/v1/catalog/us/audio-analysis?ids=<id,…>` (up to 50 ids
     a request; a song Apple hasn't analysed is missing from `data`). Read from each `attributes`:

     | Field | What |
     |---|---|
     | `beats.beatsInMilliseconds` | every beat, ms on Apple's audio |
     | `beats.barsInMilliseconds` | every bar line, ms (near a beat, not always on it) |
     | `key.main` | `{ tonic: "F#", mode: "major" }` (also `beginning`, `ending`; only `main` is used) |
     | `vocalActivity` | `[{ startInMilliseconds, endInMilliseconds, strength }]`, strength `very-low` … `very-high` |
     | `bpm`, `loudness`, `energy` | `{ beginning, ending, main }`: not used by the planner (Best Mix reads them, best-mix.md) |

   - Kept per video id with the analysis (rule 6): the Apple song id, its length (`durationInMillis`)
     and the attributes.

3. **[all] Our copy's onset envelope.** Apple's times are on Apple's audio; our copy can start
   earlier or later (other silence, another master). The check reads our copy through this envelope:
   - mono, at 22,050 Hz (the beat model's input; any rate works with the same frame length in
     seconds);
   - frames of the power of two at or over 46 ms (1024 points at 22,050 Hz), every 10 ms, Hann
     window;
   - per frame: log(1 + 1000 · |X|) for every bin; the flux is the sum of the rises from the frame
     before (falls count 0);
   - its 0.5 s moving mean taken off, floored at 0, divided by its own mean;
   - value i stands for time (i · hop + frame / 2 − hop / 2) / rate + 0.011 s: the flux peaks 11 ms
     before a beat as Apple and Spotify place it (measured on the bench).

4. **[all] The offset check.** Before Apple's beats are used, where they sit on our copy:
   - Refused at once: fewer than 16 beats; a tempo (60 over the median beat gap, gaps more than 20%
     off it left out) outside 40–220 BPM; our copy and Apple's more than 2.5 s apart in length (another
     cut: a music video, an extended or radio edit).
   - The comb score at lag L: the mean, over Apple's beats moved by L, of the strongest of the three
     envelope values nearest each beat.
   - The peak: the L with the best score from −½ to +½ beat in 5 ms steps; on a flat top, its middle
     (the mean of the lags within 15 ms of it that score at least 0.99 of the best).
   - Then, in order:
     1. the peak within 20 ms of 0: the offset is the peak;
     2. else, when the peak scores at least 1.7 × the score at 0, and the peaks of the first 60 s and
        the last 60 s on their own (16 beats each at least) agree within 50 ms (folded by the beat):
        the offset is the peak (our copy is moved);
     3. else, when the score at 0 is at least the score at ½ beat: the offset is 0 (Apple's own
        times);
     4. else refused: Apple's beats are not on our copy.
   - YouTube time = Apple time + offset. A refused song is analysed by the app's own models.
   - On the bench (rule 8) this takes 285 of 315 songs; 6 of them come out more than 25 ms from
     Spotify's beats (2%, half of them by about half a beat), and 12 of the 14 copies that really are
     shifted (by 80–285 ms) are found.

5. **[all] Into our analysis** (analysis.schema.json). Apple's beats and bars, moved by the offset,
   kept within 0 … the song's length:
   1. **The grid** (`bpm`, `beatIntervalSec`, `firstDownbeatSec`, `gridConfidence`): each beat gets
      an index (the one before plus its gap over the median gap, rounded, at least 1); the interval and
      phase are the least-squares line through (index, time); `gridConfidence` is the share of beats
      within 0.1 beat of that line. The bar phase is the beat index (mod 4) most of Apple's bars fall
      on (each bar taken to the nearest grid index); `firstDownbeatSec` is the first grid beat at or
      after the first beat with that phase.
      A grid under 0.6 (a tempo that moves: I Like To Move It, 127.4 BPM at the start and 130 at the
      end, fits no one grid at 0.14) gives way to the same fit over the first 59 s, the grid the next
      song comes in on; under 0.6 that too, the grid and `headBeats` stay none and the beat model gives
      them (rule 5.8).
      `tailGrid`: the same, over the beats of the last 59 s (16 at least, else null); under 0.6 it and
      `tailBeats` stay none.
   2. **The beat tracks** (`headBeats`, `tailBeats`): Apple's beats over the first 59 s and the last
      59 s (the beat model's two windows; no `tailBeats` for a song of 59 s or less), each bar moved
      onto its nearest beat for `downbeats` when that beat is within half a beat of it (a bar outside
      the window is not moved onto its edge); `bpm` 60 over the median gap; `confidence` 0.35 + 0.6 ×
      the share of gaps within 10% of it, at most 0.95 (Orchard `apple.rs`).
   3. **Half or double tempo:** kept as Apple counts it, as analysis-cases.md "Half or full tempo"
      says for a beat model. (Apple counts 63 of the bench's songs at half Spotify's tempo, the PC's
      own analysis 34; where both agree with Spotify's tempo, Apple's beats and bars score the same as
      the PC's: beats F 0.998 both, bar lines 0.990 and 0.991.)
   4. **The key:** `key.main` as `keyName` with the spellings C, C#, D, Eb, E, F, F#, G, Ab, A, Bb, B
      and `major`/`minor`; `camelot` from it; `keyConfidence` 0.8 (Apple gives none; the bench's
      keys: Apple right on 224 of 315, the PC on 230 of 323). No usable `key.main`: no key (null).
   5. **The vocal mask** (`vocals`): the app's own vocal windows (where its vocal model would have
      run), at 10 values a second; each value the strongest span covering that moment: none 0,
      very-low 0.05, low 0.3, medium 0.4, high 0.7, very-high 0.9. So `low` and over are sung (0.25,
      the planner's VOCAL_SUNG). (Bench vocal IoU with Spotify: median 0.796; the PC's model 0.765.)
   6. **The rest** comes from our copy as before, without the models: the music's end, the bass and
      sub-bass, the chroma, the loudness curve, the energy curve and intro/outro.
   7. `appleAnalysis`: `{ id, offsetSec, why }`, the Apple song id, the offset of rule 4 and its step
      ("on Apple's times", "moved", "Apple's own times"). Absent: the app's own models made it.
   8. **A field Apple doesn't give keeps ours** (the user, 2026-11-28). Where 1-5 give none (null or
      missing: no usable key, too few beats for `tailGrid` or a beat track, no `vocalActivity`), the
      field is our model's: the key is always measured; the beat model runs on the song's beat windows
      when `headBeats`, or (a song over 59 s) `tailGrid` or `tailBeats`, is none; the vocal model on
      its windows when `vocals` is none. The key's three fields (`keyName`, `camelot`,
      `keyConfidence`) go together. A field none of them gives stays none (`tailBeats` of a song of
      59 s or less). `appleAnalysis` is kept: the grid is Apple's.

6. **[all] Saved like any analysis.** Under the song's video id, with the app's analysis version
   plus `+apple3` (extension `bc8.v1+apple3`; `+apple1` before rule 5.8, `+apple2` before the 0.6
   floor of rule 5.1). A later change to rule 3, 4 or 5 raises that number, which redoes only the
   songs Apple's analysis made; an `+apple2` analysis whose grids are both 0.6 or more is kept, as
   the floor changes nothing in it.

7. **[all] Failures are quiet.** No token, no network, a song not found, no analysis, a refused
   offset: the app's own analysis, and one log line saying why. A song is never left without an
   analysis because Apple failed. When Apple answers "too many requests" (429), no Apple request is
   made for 5 minutes, doubling up to an hour while the 429s go on (its Retry-After when it sends
   one), and back to normal at the first good answer; a lookup in that time is a failed one, not
   "not on Apple Music", so it is tried again later. (Seen 2026-12-02 after about 800 lookups in 20
   minutes of Best Mix tests.)

8. **[all] The bench.** Checked on the Spotify benchmark's songs (spotify-benchmark.md, its key
   file as the answer): Apple's analysis is fetched by each song's ISRC and run through rules 3–5 as
   the app "apple". The numbers above are from 2026-11-28 (315 of the bench's songs on Apple).
   Like the Spotify key, Apple's data for the bench is never committed to an app's repo.

9. **[all] Live checks** use Vaina Loca → SI NO ES CONTIGO only (both on Apple: 1433976958 and
   1746602973).
