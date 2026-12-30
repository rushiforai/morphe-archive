---
patch: Slide through a gallery while peeking
settings:
  - key: sync_up_peek_album_swipe
    where: Settings > Media
capture:
  gallery-peek:
    open: "https://www.reddit.com/r/SampleClips/"
    settings: {ui_mode_new: 3}
    record:
      steps: ["input motionevent DOWN 1123 1156", "input motionevent MOVE 1123 1160", "input motionevent MOVE 1123 1080", "input motionevent MOVE 1123 1000", "input motionevent MOVE 1123 920", "input motionevent MOVE 1123 840", "input motionevent MOVE 1123 760", "input motionevent MOVE 1123 680", "input motionevent MOVE 1123 760", "input motionevent MOVE 1123 840", "input motionevent MOVE 1123 920", "input motionevent UP 1123 920"]
      between: 0.5
      seconds: 1
pictures:
  - {shot: gallery-peek.mp4, caption: "Holding a gallery's picture to peek, and sliding up and back down through it"}
---

Lets you step through a Reddit gallery while holding it to peek, instead of seeing only its
first picture.

## What it changes

- **Slide the held finger to step through.** Right goes to the next picture and left goes back,
  with a small label over the top of the picture saying which one is showing.
- **Down or up where there is no room to the right**, as with the icon at the right of a row.
  The label's arrow says which way.
- **Sync asks Reddit for the gallery as the peek opens.**

<!-- settings -->

## Limits

- **Needs Sync's own *Peek media*.** Without it there is no peek to slide through.
