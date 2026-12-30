---
patch: Resizable panes
settings:
  - screen: Tablet
    where: Settings > Tablet
capture:
  panes-resize:
    # The split dragged narrower and then wider, then the side bar widened until its names show.
    tablet: true
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input tap 598 861", "sleep 6"]
    # The unfolded layout is fitted inside the emulator's taller screen, so the bands above and
    # below it are cropped off.
    crop: [0, 0.172, 1, 0.828]
    record:
      slowdown: 2
      between: 0.08
      seconds: 2
      steps: ["input motionevent DOWN 1051 1076", "input motionevent MOVE 1000 1076", "input motionevent MOVE 940 1076", "input motionevent MOVE 880 1076", "input motionevent MOVE 820 1076", "input motionevent MOVE 780 1076", "input motionevent MOVE 820 1076", "input motionevent MOVE 900 1076", "input motionevent MOVE 1000 1076", "input motionevent MOVE 1100 1076", "input motionevent MOVE 1200 1076", "input motionevent MOVE 1300 1076", "input motionevent MOVE 1380 1076", "input motionevent UP 1380 1076", "sleep 1.5", "input motionevent DOWN 192 1076", "input motionevent MOVE 230 1076", "input motionevent MOVE 280 1076", "input motionevent MOVE 330 1076", "input motionevent MOVE 380 1076", "input motionevent MOVE 430 1076", "input motionevent MOVE 470 1076", "input motionevent UP 470 1076", "sleep 1.5"]
pictures:
  - {shot: panes-resize.mp4, caption: "Dragging the split between the panes, then widening the side bar"}
compare:
  sync_up_panes_handles_shown:
    tablet: true
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input tap 598 861"]
    wait: 12
notes:
  sync_up_panes_resize: >-
    Turned off, the dots go and the panes are halves again, with Sync's thin line between them.
  sync_up_panes_rail_resize: Turned off, the side bar goes back to Sync's width.
---
In tablet mode, drag the line between the two panes to make the feed or the post wider, and
drag the side bar to widen it so it shows each button's name.

## What it changes

- **Three dots mark what can be dragged.** Faint at rest, bright while held, fading back a moment
  after they are let go. With two panes, a narrow gap opens between them with the dots in it.
- **It follows your finger** on a tight spring, catching up with a fast move a moment later.
- **It snaps to Sync's split.** Near the middle, a ghost of the handle lights up where Sync has
  the split, and letting go there snaps to it.
- **Kept per orientation.** Landscape and portrait each keep their own split, so turning the
  device puts back the one chosen for that way round.
- **Room to draw.** The feed keeps at least 320dp beside the side bar, and the post at least
  320dp.
- **A wider side bar.** From 160dp wide, each button's name shows beside its icon, with the
  chosen button's pill running under both. Let go any narrower and it goes back to Sync's width. With
  two panes, the extra room comes from the post rather than the feed.
- **Double-tap the dots** to put back what Sync had.
- **Lock a size.** Hold a handle without moving it for *Lock size*. A locked handle does not
  drag or reset until it is held again and *Unlock size* is chosen. Each handle locks on its own.

<!-- settings -->
