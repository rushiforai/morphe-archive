# equiv

The before-and-after proof for refactors that must not change anything a person sees (the ES modules
plan: https://claude.ai/artifact/LYeTj16WjiyGR1LWeTvbA1). A refactor step is finished only when the
capture of the new code matches the capture of the code before it.

```sh
node tools/equiv/capture.js --out /tmp/eq-before            # on the commit before the step
node tools/equiv/capture.js --out /tmp/eq-after             # on the step's commit
node tools/equiv/compare.js /tmp/eq-before /tmp/eq-after    # exits 1 on any difference
```

`tools/run-parallel.js --equiv <dir>` runs it at both phone sizes alongside regress and animcheck.

## What it captures

At 412x896 by default (`--size 360x740` for the small phone), on the App view build and the web
preview (`--target app|web|both`):

| Part (`--part`) | Captures |
| --- | --- |
| `screens` | for each UI design (Original, Morphe, Glass) x list design (Morphe, Switches, Clean) x grouped or not: the first screen, the menu, every screen at its top and scrolled to the end; with Clean and grouped also the restart dialog and search; the tutorial pages at 300, 1000, 2000 and 3500 ms |
| `cards` | every card opened, 400 ms after the tap, in each UI design (Clean list, grouped) |
| `stories` | every story and demo, for every option animcheck plays, at 0, 100, 250, 500, 1000, 2000, 3500 and 5000 ms after the tap or the pick |

About 10,700 captures for both targets at one size. Both targets share one queue of tasks, longest
first, so no worker idles while the other target finishes; each design's cards are walked in 4 jobs; the
served files are read once. Between pictures the clock moves in steps of at least 100 ms (`--step`), each
one frame: every step is a round trip to the browser, and that waiting, not the CPU, sets the run's speed.
A run stops by itself once 20 tasks crash.

`--lite` shoots the stories at 4 moments instead of 8: the check after each refactor step, compared with a
lite baseline (the moments shot change the clock's steps, so lite and full runs are not comparable). The
full set runs at each phase's end.

Each capture is a fingerprint, not a file: SHA-256 of the screenshot, a hash of the page's markup
(scripts and styles left out) and a hash of the running animations (keyframes, timing, state, current
time). `--png` also keeps the screenshots, `--dump` the markup and animation lists, for looking at a
difference. `--grep text` limits the run to captures whose name contains the text (`a|b` for any of several) (for cards, the
setting key, for example `--grep m3/fullscreen/morphe_swipe`).

## Why the same code gives the same fingerprints

- **Virtual clock from the first byte.** The page loads and runs on Chromium's virtual time with
  begin-frame control (as in animcheck): timers, `performance.now()`, frames and CSS or scripted
  animations all move only when the tool advances them. The page's start is checked at fixed moments
  of virtual time, never "when loading finished" on the real clock.
- **Whole-millisecond page clock.** `performance.now()` and event time stamps are rounded to whole
  milliseconds: Chromium blurs them by up to 0.1 ms at random (a timing-attack guard), which made the
  Niconico comments start at slightly different offsets on every run.
- **Frozen wall clock and zone.** `Date` starts at a fixed moment (Nov 30 2026, 9:41 in Zurich) and
  moves with `performance.now()`; the time zone and language are fixed.
- **Fresh page per story, own browser per screens, cards or tutorial run,** so what one capture
  shows never depends on what the same worker played before it.
- **Left out of the fingerprints:** `data-fit` time stamps in the markup, animations still waiting for
  their first frame (`pending`, whose start time comes from the compositor thread on the real clock),
  and animations on parts that are not drawn (the closed menu).

Measured on the cloud container (4 cores): three runs of 320 story captures with 12 browsers on 4
cores matched each other and a one-at-a-time run, except one markup hash in one run that did not come
back in five later runs. So a difference counts only if it **comes back on a re-capture** of that item
on both commits (`--grep <its name>`); one that does not is noise, and it is listed in the step's report.

## Tolerance (Max, Nov 30)

Markup and animations must match exactly. Pictures need not be byte-identical: each capture also keeps a
small picture (the screenshot averaged over 4x4 blocks, `small/`), and `compare.js` counts a picture as
different only when a block is more than 24 colour levels apart (png.js). Measured Nov 30: two runs of
the same code differ by at most 16 (moving Niconico text a fraction of a pixel apart); a 1 px padding
change differs by 48 on 200 to 350 blocks of every affected card. A change smaller than that, on the
picture alone, would be missed.

## Unstable captures

Some captures still depend on the machine's timing (Nov 30 on the PC: 495 of 21,476, in cards, stories,
the tutorial and the web preview's screens). Capture the baseline twice from the same code and save
the differences as the unstable list; later comparisons list differences on those captures apart and do not
fail on them:

```sh
node tools/equiv/compare.js /tmp/eq-before /tmp/eq-before2 --save-unstable /tmp/unstable.txt
node tools/equiv/compare.js /tmp/eq-before /tmp/eq-after --unstable /tmp/unstable.txt
```

The list is a property of the machine and the baseline, so it stays next to the baseline, not in the repo.

## Checking a refactor step

```sh
node tools/equiv/capture.js --out /tmp/eq-after --jobs 24                         # and --size 360x740
node tools/equiv/compare.js <baseline> /tmp/eq-after --unstable <unstable.txt>
node tools/equiv/recheck.js <baseline> /tmp/eq-after --before-root <editor dir of a checkout of the baseline commit> --unstable <unstable.txt>
```

The unstable list does not catch every capture whose timing depends on the machine: a third run of the
same code on the PC (Nov 30) still counted 206 of 21,476 that were not on the list from the first two.
`recheck.js` draws those counted captures again, twice on each commit; only a difference that comes back
is REAL. For a refactor step, REAL must be 0.

## Rules

- Compare only captures from the same kind of machine and the same Playwright (1.63.0); `compare.js`
  warns when the machines differ, because fonts and rasterizing differ between machines.
- Keep the baseline of the commit before each step: re-capturing "before" later from the same commit is
  fine (it is deterministic), but never compare against a capture from a different machine.
