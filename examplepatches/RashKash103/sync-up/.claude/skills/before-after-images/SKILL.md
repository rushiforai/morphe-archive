---
name: before-after-images
description: Make labeled before-and-after comparison images, and videos of anything that moves, of Sync Up's visual changes, for showing an issue's reporters what changed. Use when asked for comparison pictures or videos, before/after images, or recordings to show people on an issue.
---

# Before-and-after images for Sync Up

Pictures for the people on an issue, showing what a change looks like. The layout below is the
one the user approved; keep to it.

## Which changes

Only visual changes the issue's reporters asked for, not bug fixes and not things the user asked
for on their own, unless the user lists them. Group related changes into one image (sizes of the
bar and the button together; everything about the unfolded layout together).

## The layout

One image per group, built by `scripts/compose.py`:

- A bold title, and one line under it saying what every column shares (mode, style, the settings
  held fixed, and that the feed behind differs from shot to shot where it does).
- Columns left to right. **The leftmost is labeled "Before"** with a gray header naming the build
  it came from (the last prerelease the reporters ran). Every later column has a pale blue header:
  a short bold name, then **the settings path and the option chosen**, written as
  `Settings → General → Bar style → Floating bar size: Smaller`. The first after column is the
  defaults.
- **One row or a grid.** A single row when the changes vary along one thing (sizes, one
  setting's choices). A grid of rows and columns when two independent things vary and every
  pairing is worth seeing: light and dark mode against each choice (the video controls), a
  style (Stock and Glass) against each choice, or phone and unfolded against each layout. The
  columns are the choices, with Before leftmost in every row; each row is labeled at its left
  with what it holds. Use a grid rather than a long row whenever a second thing changes how
  each choice looks, and keep to two dimensions: a third makes a second image instead.
- Small, local things are cropped to the area (the bottom bar, the video controls, the foot of
  the screen); layouts are whole screens. Every column of one image uses the same crop and scale.
- A thin border round each capture so neighbors are easy to tell apart.

## How to capture

1. **Before** is a build of the last prerelease tag: `git worktree add <scratch>/wt <tag>`, build
   the bundle there, and patch it with the same options file. Patching keeps the version code and
   the keystore is the same, so `adb install -r` swaps builds over the test copy and keeps it
   signed in. Take every before shot, then install the current build for the after shots. Remove
   the worktree afterwards.
2. `scripts/capture.py <shot> <out.png> key=s:value key=b:true key=-:` writes the settings into
   the signed-in account's file (the per-account file, named after the account in lower case,
   which `capture.py` finds from `username` in the app-wide file; never the app-wide one), opens the screen, and saves a capture. Shots: `feed` (scrolls a little so the bottom bar
   is up), `tablet` (no scroll, so the header sits at the top), `sheet`, `casual` (a subreddit in
   its own window), and `video` (runs `openvid.sh`). Keep a base set of settings in a file and
   pass it with every call.
3. Lay the sheet out with `scripts/compose.py` (edit the groups at the bottom), look at every
   result before sending, and send them with `SendUserFile`.

## Videos, for anything that moves

An animation, a transition, or anything a still cannot show (an entrance, a reveal, a drag, a
collapse) gets a video in the same layout instead of, or as well as, an image. Video rather than
a GIF: GitHub plays an MP4 inline in an issue comment, it is a fraction of a GIF's size, and it
keeps the colors. Pass `gif=True` only where a GIF is asked for.

**Always show it at two speeds, in one video**: at real speed, which is what a reader will see on
a phone, and then slowed (4× by default) so the motion itself can be followed, each run labeled
*Real speed* or *4× slower* in the corner and held a moment at its end. `compose_video.py` writes
both runs into `<out>.mp4`, so one upload shows both; `separate=True` writes `<out>_real.mp4`
and `<out>_slow.mp4` instead.

1. **Record each column smoothly** with `scripts/record.sh <out.webm> 10 '<action>'`. It wakes
   the emulator, slows every animation 10×, records with the emulator's own 60fps recorder (on
   the host side), runs the action a second in, and puts the speeds back. Set the screen up first
   (open the feed, write the settings with `capture.py`'s settings step or the scratch helper);
   the action is the one command that starts what is being shown, such as the `am start` that
   opens a thread. Record the Before build's clips first, then the current build's, as for stills.
   `HOLD` sets how many seconds to keep recording after the action (default 13, which covers about
   a second of real time at 10×).
2. **Lay them out** with `scripts/compose_video.py`: `clip(name, box, scale, title, lines,
   before)` per column, cropped to the area as an image would be (the bar, the foot of the
   screen), and `video_sheet(title, note, columns, out, slowdown=10, slow=4)`; `rows` and
   `row_labels` make a grid as in `compose.py`, and `trim=(start, end)` keeps only that stretch of
   real time. Every clip is held on its last frame until the longest ends.
3. **Look before sending**: pull a few frames from the slowed half (`ffmpeg -ss <t> -i ... -frames:v
   1`) and check every column moves and the Before really shows the old motion. It prints each
   file's size and warns past 10 MB, GitHub's limit on a free account; crop tighter or trim.

Why it is done this way, so it is not relearned: `adb shell screenrecord` keeps 10-15 frames a
second on this emulator, and the emulator itself draws only three or four frames of a short
animation, so a recording at real speed is choppy however it is captured. Slowing the animations
gives the app time to draw every step, the emulator's recorder keeps all of them at 60fps, and
speeding the video back up restores real time with every frame different. Anything not driven by
an animation (loading, a network wait) plays 10× faster in the result, so a screen can appear
to load instantly; say so in the note where it matters. **A sleeping emulator records solid
black**, from its recorder and its screenshot alike; `record.sh` wakes it, but check a frame.

## Things that cost a round

- **Neutral content, and nothing of the user's.** Set `default_sub` to `aww` (r/all once opened
  on a political post). Never capture the Explore list or anything else showing the account's
  subscriptions or visited subreddits; leave that change out and say why. Put `default_sub` back
  to `Frontpage` afterwards, and every other setting changed for the captures.
- **zsh does not split an unquoted variable.** `B=$(cat base.txt); capture.py ... $B` passes one
  argument; write `${=B}`.
- **Wake the emulator first** (`input keyevent WAKEUP`, `wm dismiss-keyguard`,
  `svc power stayon true`): an asleep screen reads as the feed not opening.
- **A bar showing labels keeps its full height at every size**, by design, so show the floating
  bar's sizes with `navigation_bottom_labels_new` false and say so in the header.
- **Sync hides the floating button until the feed scrolls** where Autohide FAB is on, so a shot
  that needs the button in the feed scrolls first.
- **Check that the before shot really shows the old look.** A fix may not reproduce on the
  emulator (the Explore list already had its rounded foot in dev.2); leave it out rather than
  send a before and after that look the same.
- Unfolded is `wm size 2076x2152` with `wm density 360` and `tablet_mode` true; reset both after.
