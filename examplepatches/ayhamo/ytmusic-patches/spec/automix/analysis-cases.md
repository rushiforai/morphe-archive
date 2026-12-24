# Analysis cases

Each app runs its own song analysis (beats, downbeats, tempo, key, vocals).
These cases check the analysers and the mixes they lead to. Cases and thresholds:
`analysis-cases.json`. Runner on the extension: `scripts/analysis_cases.mjs`.

## Rules

1. **Neither side is tuned to copy the other.** Each platform runs its analyser as it is: its own
   resampler and model runtime. A case that fails is a finding to look at, not a number to chase.
2. **Two layers**, both strict (on real songs, layer 1 is reported instead: see below):

   **Layer 1: the analysers agree.** Both sides analyse the same decoded file of each song, so this
   tests the analysers and not the streams.

   | What | Must |
   |---|---|
   | Tempo | equal within 0.5 BPM; a half or double reading fails |
   | Beats | at least 95% of each side's beats within 25 ms of a beat of the other side |
   | Downbeat | the same bar start (within the same 25 ms) on at least 90% of bars (every 4th beat from each side's first downbeat) |
   | Vocals | sung frames (the vocal curve at 0.25 or more, the planner's `VOCAL_SUNG`) overlap with an IoU of at least 0.8 |

   25 ms is one frame of the beat model (Beat This! reads 50 frames a second, so a beat is placed to
   20 ms) plus a few ms of rounding.

   **Layer 2: the mixes agree.** Each pair of `pairs/` is planned on each side's analysis (the analyser's
   fields swapped into the captured pair, everything else as captured), loaded as the extension loads an
   analysis: the bar vote ("The bar") and the weak-grid refit ("A weak grid at the other end's tempo")
   applied, so a side that saves its analyses after them compares the same. Both must make the same
   loop / blend / hand-over choice, with mix points within one beat.

   One exception: when the deciding number sits within 5% of a planner threshold, the pair is reported
   as a **threshold case**, not a failure, and the report shows the number and the threshold. The
   thresholds are listed in `analysis-cases.json` (LOOP_MARGIN 0.02, the key score 0.55,
   V2_SUB_BASS_VETO 0.9, SWAP_CLEAR 0.3). A threshold the plan carries no number for (`constant` in
   the list, such as SWAP_CLEAR) counts as the deciding one when both sides agree once it moves by 5%
   either way.
3. **Real songs are allowed.** They make the best test. Their audio stays out of git:
   - Each song is decoded once into a local cache (the extension's is `.cache/analysis/`, git-ignored)
     as `<videoId>.wav`: 44100 Hz, stereo, 32-bit float, from `ffmpeg -i <audio> -ar 44100 -ac 2 -c:a pcm_f32le`.
   - Both sides read that same file.
   - Each side writes its analysis to `<cache>/<side>/<videoId>.json`, with the analysis.schema.json
     field names.
   - `--compare` checks one side's folder against the other's.
   - These cases run on the developer's machine, not in GitHub CI. The songs: every song of
     `pairs/*.json`, plus `real.extra`.
4. **Synthetic songs run everywhere,** CI included, against the truth they were built from (the same
   tolerances as layer 1). `scripts/analysis_signals.mjs` renders them, and its comments spell out every
   sound: mulberry32 noise, a click track, a drum kit with a bar marker, a voice-like tone, a chord pad.
   Each song is rendered once, at 44100 Hz. The beat model's 22050 Hz input is that render through the
   resampler `half` spelled out there (129-tap Blackman-windowed sinc, cut-off 10143 Hz, every second
   sample), so both sides analyse the same samples at both rates; neither uses its own resampler here.
   Real songs are different: there each side resamples as it does in use.
5. **Every synthetic case passes with room:** at least 3 points over each share it needs (beats 98% or
   more for 95%, downbeats 93% or more for 90%, vocal IoU 83% or more for 80%) on the extension's
   analyser, so a second analyser on the same samples isn't failed by rounding. A case that passes
   with less is changed (its song, never the rule), and the change is noted in its `what`.
6. **A song over 15 minutes (900 s) isn't analysed** (versions.md "Analysis length"). The
   check `tooLong` needs no render: the apps answer "too long" from the decoded length, before any
   model runs. The extension's runner reads the cap from `automix.js` and `host.js` and fails when
   they differ.

## The key [all]

An exception to rule 1: every app finds the key the same way, step by step as below, because the
planner's key rules rest on this method's confidence scale. It is Essentia's `KeyExtractor` with its
defaults (PC: `src/vendor/automix/analysis.worker.js`).

**What it feeds.** The key isn't only displayed: it is fed to the planner.
- `keyName` and `keyConfidence` (`camelot` is shown only) feed:
  - The key score and its trust.
    - Both keys are trusted when the square root of the two confidences is 0.65 or more.
    - Under 0.2: no blend or loop.
    - Under 0.55: a short blend.
    - See versions.md "Keys".
- So `keyConfidence` must be on this method's scale: mostly 0.77 to 0.93 on real songs.

**Input.** The whole song, mono (the mean of the channels), at 44100 Hz. That is the same decode the
rest of the analysis uses.

**Steps.**

1. **Frames:** 4096 samples, hop 4096.
   - Frame k starts at sample −2048 + 4096·k, so the first frame is centred on sample 0. Samples
     outside the song are 0.
   - The last frame is the first one whose centre is at or past the song's end.
   - Essentia adds −100 dB noise to all-zero frames. It changes nothing measurable, so it can be
     left out.
2. **Window:** Hann, w[i] = 0.5 − 0.5·cos(2πi / 4095), then scaled so that Σw = 2.
   - Zero phase: FFT input k is frame[(k + 2048) mod 4096]·w[(k + 2048) mod 4096]. This only
     changes the phase, not the magnitudes.
3. **Spectrum:** the magnitude |FFT| of bins 0..2048, linear and unscaled. Bin b is b·44100/4096 Hz.
4. **Peaks** (Essentia `PeakDetection`):
   - The search starts at bin ceil(25 / (44100/4096)).
   - Going up the spectrum: skip while falling or level, climb while rising, then take a run of
     equal values j as a plateau.
   - A peak is where the next bin falls and the value is over 1e-4.
   - Position and value:
     - A plateau's position is the middle of the run, its value the run's value.
     - Otherwise interpolate a parabola through (j−1, j, j+1): with L, M, R the three values,
       d = 0.5·(L − R)/(L − 2M + R), position j + d, value M − 0.25·(L − R)·d.
   - Stop at the first peak above 3500 Hz.
   - Keep the 60 largest by value; on a tie the lower frequency goes first.
5. **Whitening** (Essentia `SpectralWhitening`, maxFrequency 3500, which it raises to 4200):
   - **Envelope:** for f = 0, 100, … up to 4200 Hz:
     - from bf = f − max(50, 0.34f) to ef = f + max(50, 0.58f);
     - b = round(bf/22050·2048), clamped to [0, 2048]; e = round(ef/22050·2048), at least b + 1 and
       at most 2049;
     - c = (b + e)/2;
     - for each bin i in [b, e): weight = (1 − |i − c|/(e − c))⁴ × spectrum[i]². Add
       spectrum[i]²·weight to a sum, and the weight to a total;
     - the point's value is sum/total.
     - Replace the last point's value with the one before it.
     - Turn every point into dB: 10·log10 of it, or −200 for a value under 1e-20.
     - Between points, interpolate linearly.
   - **For each peak:** a = 20·log10(its value) in dB, env = the envelope at its frequency.
     - From 4100 Hz up: w = a.
     - Below that:
       - w = 0 if a > env; a − env if a > env − 30; else −200.
       - Then w −= 20·f/4000.
     - The peak's new value is 10^(w/20).
6. **Pitch-class profile** (Essentia `HPCP`):
   - 12 bins, bin 0 is A at 440 Hz.
   - Settings: cosine weighting, window 1 semitone, 4 harmonics, no band split, peaks from 25 to
     3500 Hz.
   - Each whitened peak (f, m) adds into 3 bins, each at a shifted frequency f′ = f·2^(−s/12):
     - s = 0, weight 3;
     - s = 12·log2(3) − 12 = 7.01955, weight 1;
     - s = 12·log2(5) − 24 = 3.86314, weight 1/(12·log2(5)/24) = 0.861357.
   - At p = 12·log2(f′/440), for each integer i from ceil(p − 0.5) to floor(p + 0.5):
     bin (i mod 12) += cos(π·|p − i|) · m² · weight².
   - No normalising per frame.
7. **Song profile:**
   - The mean of all frames' profiles.
   - Divide by its largest bin.
   - Set every bin under 0.2 to 0.
8. **Key** (Essentia `Key`, profile "bgate", no polyphony, no three chords, so the tables are used
   as they are):
   - major = 1, 0, 0.42, 0, 0.53, 0.37, 0, 0.77, 0, 0.38, 0.21, 0.30;
   - minor = 1, 0, 0.36, 0.39, 0, 0.38, 0, 0.74, 0.27, 0, 0.42, 0.23.
   - For each table and each shift s = 0..11:
     r = Σᵢ (pᵢ − p̄)(T[(i − s) mod 12] − T̄) / (σp·σT), where σ = √Σ(x − x̄)² (not divided by 12);
     r = 0 if either σ is 0.
   - For each table keep the first s with the largest r.
   - Major only if its r is strictly larger than minor's. A tie is minor.
   - The key is the note names A, Bb, B, C, C#, D, Eb, E, F, F#, G, Ab at index s, with "major"
     or "minor".
     - `keyName` = "<note> <major|minor>".
     - `keyConfidence` = that r: a correlation, 0 to 1 in practice (analysis.schema.json; Essentia's
       `strength`). Not Essentia's `firstToSecondRelativeStrength`, (r₁ − r₂) / r₁, which runs about
       0 to 0.05 and would fail every floor here (the 0.5 of best-mix.md rule 3 and editor.md §14
       rule 8, the trust of versions.md "Keys").
     - `camelot` from the name (major B: C 8, G 9, D 10, A 11, E 12, B 1, F# 2, C# 3, Ab 4, Eb 5,
       Bb 6, F 7; minor A: A 8, E 9, B 10, F# 11, C# 12, Ab 1, Eb 2, Bb 3, F 4, C 5, G 6, D 7).

**Checked:**
- `scripts/key_port.mjs` is a plain-JS port of these steps, the reference for every port.
- An app's port is done when its `keyName` matches the PC's analysis in `bench/pc/` on at least
  98% of the benchmark songs (rounding in its FFT may move a song whose two best keys are close),
  and its key score on the benchmark (spotify-benchmark.md) is near the PC's 71%.

## The bar [all]

A grid's bars start where most of the beat model's downbeats fall, not at the first one: one stray
downbeat (a pickup in the intro, a fill) would shift every bar of the song.

**Rule.** For each grid, the head and the tail separately:
1. Take the beat model's downbeats from the same window: `headBeats.downbeats` for the head grid,
   `tailBeats.downbeats` for `tailGrid`.
2. Each downbeat votes for its place in the bar. Let k = round((downbeat − firstDownbeatSec) /
   beatIntervalSec). It votes for place k mod 4 when it is within a quarter beat of that grid beat;
   otherwise it doesn't vote.
3. The place with the most votes wins. A tie keeps place 0, the first downbeat's.
4. The new `firstDownbeatSec` is the old one + place × `beatIntervalSec`. That is the same grid, only
   later by 0–3 beats.

Applying it a second time changes nothing. It is applied to every analysis as it is loaded, so a
saved one is phased too (PC: `automix.js` `withBarPhase`).

Don't add a rule that moves the bar to the strongest low end (30–150 Hz): over the benchmark songs it
does worse than the model's downbeats.

## A beat window kept [all]

An imported mix plays without beat match when its grid is missing or weak at A's end or B's start
(editor.md §6). These rules keep a beat model window whose music has a beat.

**Rules.**
1. **Double time is halved, not thrown away.** The beat model's tempo for a window (60 over the median
   gap of the gaps within 20% of the median gap, or of all gaps when fewer than 4 are) is halved
   while it is over 220 BPM, then kept when it is 40 to 220 BPM. The window's beats stay as the model
   marked them (every eighth note); its grid folds to 70–180 BPM as every grid does.
2. **A beatless end reads the music before it.** When the last 59 s give no beats (fewer than 8,
   or no tempo in range), the beat model runs on the 59 s before them (from the song's length
   − 118 s, only when that is 0 or later), and `tailBeats` and `tailGrid` come from there. The end
   grid then carries on through the beatless end.
3. **Saved analyses.** An analysis of the version before these rules (extension `8.v1`, phone
   `ayham.4`) is kept unless a beat window of it is empty (no `headBeats`, or no `tailBeats` on a song
   over 59 s): that one is analysed again. New analyses are `8.v2` and `ayham.5`. Apple's:
   apple-analysis.md rule 6.

## A weak grid at the other end's tempo [all]

A window whose model beats hold stray extra beats (a fill, a hi-hat) has its median gap pulled off the
beat, so its grid takes the wrong tempo and a low confidence, while the song's other window found the
beat. The refit is applied on load, before the bar vote, so saved analyses get it too (PC:
`automix.js` `refitWeakGrid`).

**Rule.** When one grid (the head grid or `tailGrid`) has `gridConfidence` under 0.6, the other 0.6
or more, and both windows have model beats (`headBeats`, `tailBeats`; not Apple's analysis):
1. On the weak window's model beats, try beat lengths from 0.99 to 1.01 × the strong grid's
   `beatIntervalSec` in 200 equal steps (201 lengths). For each, the phase coherence
   R = |Σ e^(2πi·t/length)| / (number of beats); keep the largest R (the first on a tie).
2. The phase: offset = (atan2(Σ sin, Σ cos) / 2π mod 1) × length; the grid beat nearest the
   window's first downbeat (else its first beat). Then move it by the median offset of the model
   beats it hits (step 3's nearest beat per grid beat).
3. The hit share: over the grid beats from the window's first beat − 70 ms to its last + 70 ms, the
   share that have a model beat within 70 ms.
4. Kept when that share is 0.6 or more and higher than the weak grid's own share (step 3 on its own
   `firstDownbeatSec` and `beatIntervalSec`): the weak grid takes `beatIntervalSec` = length,
   `bpm` = 60 / length, `firstDownbeatSec` = step 2's beat and `gridConfidence` = the share.
   Otherwise it stays as it was.
5. Then the bar vote ("The bar") as for any grid. A second pass changes nothing (the grid is no
   longer weak).

## Half or full tempo [all]

No rule: an app keeps its beat model's tempo. Trap and rap at 140–200 BPM often read as 70–90; don't
double them.
- Nothing in the audio tells them apart from songs that really are at 73–94 BPM: neither onset
  strength between the beats nor hi-hats.
- It doesn't matter for mixing: the planner folds half and double tempos when it beat-matches
  (`foldRate`).
- The Spotify benchmark scores these songs "half". That is a known difference, not a target.

## Where the mix leaves the song [all]

No rule beyond the planners' own mix-out: on the Spotify benchmark no fixed time or bar count before
the end, and no sung-line rule, came clearly closer to Spotify's mixes. The loop mix stays as it is; a
plain blend leaves earlier, as people mixing in Spotify's editor do (the next section).

## The curator blend [all]

PC: `automix.js` (`plan`'s `curator`, `CURATOR_*`), `crossfade.js`.

**When it applies.**
1. Auto chooses between the loop mix and the blend on the usual blend's numbers (`loopOrBlend`). When
   it picks the loop mix, that plan plays.
2. When it picks the beat-matched blend, that blend is re-planned the curator's way. Not covered:
   the drop-in and the muffle (they exist because both songs sing), the filter mix, the echo out and
   the hand-overs (no beat match), and anything the user picked (a preset, a length, a window, "Up
   to N bars").

**The curator blend.**
- **Mix-out:** the downbeat nearest 31 s before the song's music ends, on the song's end grid (its
  tail grid when it has one). The music's end is where the planner already takes it: the analysis's
  content end, cut by at most 20 s.
- **Length:** 8 bars of the playing song. A weak grid still shortens it as for any blend (under 0.6
  grid confidence: at most 8; under 0.45: 4).
- **Mix-in:** where the planner already puts it: the next song's full-energy phrase lands at the
  blend's end, no further than a quarter into the song. No vocal reroute, no anchor search: they
  would move the mix-out.
- Everything else as for any blend: the tempo ramp or glide, the bass swap, the loudness trim, the
  curves.
- The plan carries `curator: true` (plan.schema.json).

**Fallbacks: the usual blend** when any of these holds:
1. **Keys:** not both trusted (the square root of the two key confidences under 0.65), or the key
   score under 0.55, where the usual rules already shorten the blend.
2. **Voices:** both songs sing over more than 30% of the 8 bars (`V2_CLASH_MAX`, the same test that
   sends the usual blend to a drop-in or a muffle), or the next song has no intro for the 8 bars.
3. **Short song:** the playing song's music is under 120 s.
4. **Too late:** the mix-out is before the earliest point the blend can start (a seek near the end).

The curator's point is a taste choice, a time before the end as Spotify's editors place theirs. It
lands on Spotify's own cues less often than the usual blend; the benchmark isn't asked to improve.

## Where the song ends [all]

**Rule:** plan against the music's end, `contentEndSec` (the end with trailing silence cut), the
way the PC's `musicEnd` does:
- only when the music ends more than 1 s before the file does;
- never cutting more than 20 s.

Every mix point that counts from the song's end uses it: the blend's natural mix-out, the
anchors, and the curator blend's 31 s.

Cutting the whole silence instead is no better and risks cutting a long quiet outro, so the 1 s and
20 s guards stay.

## Known misses

Limits of the shared models (`beat_this_final0_q8`, `vocals_umxhq_int8`), seen on the extension's
analyser. A port should match them, not tune them away. A known miss prints as KNOWN and doesn't
fail; a side that gets it right should say so.

- `drums-85`: tempo and beats are right, but the bar start is half a bar late, every bar.
- `tempo-change-100-110`: a beat is lost 3 to 5 s after the jump to 110 BPM, so the bars after it
  start half a bar off.
- `no-voice`: noise snares and hats read as voice in about 29% of frames.
- `voice-over-chord`: a held sine chord reads as voice.

The last two matter to the loop planner when a song has no synced lyrics: it allows at most 3% sung
frames over a loop, so a song whose drums or pads trip the vocal model loses its loop mixes.

## Real songs: layer 1 is reported, not failed

On real songs, layer 1 differences are reported per platform pair and don't fail the run; layer 2
still does. Known: bar starts differ on `exHJb5t-6e8`, `JBbSlADtG-g` and `2mUTNSMcezg`, which pass
layer 2; UNETHICAL → Escapism on Automix v2 is a threshold case of SWAP_CLEAR.

## Running

```
node scripts/analysis_cases.mjs                         synthetic cases (about a minute)
node scripts/analysis_cases.mjs --only a,b --debug      some of them, with the beats each one missed
node scripts/analysis_cases.mjs --real                  analyse .cache/analysis/*.wav into .cache/analysis/pc/
node scripts/analysis_cases.mjs --compare pc phone      layers 1 (reported) and 2, PC against the phone's results
```
