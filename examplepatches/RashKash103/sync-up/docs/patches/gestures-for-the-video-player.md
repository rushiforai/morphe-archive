---
patch: Gestures for the video player
settings:
  - key: sync_up_video_double_tap
    where: Settings > General
  - key: sync_up_video_seek
    where: Settings > General
  - key: sync_up_video_seek_span
    where: Settings > General
  - key: sync_up_video_seek_precision
    where: Settings > General
  - key: sync_up_video_seek_double_tap
    where: Settings > General
  - key: sync_up_video_volume
    where: Settings > General
notes:
  sync_up_video_seek: >-
    Outside galleries unless changed, since an album already uses a sideways drag to move between
    items.
  sync_up_video_seek_span: >-
    Capped at the video's length, so a short clip is always reachable end to end.
  sync_up_video_seek_precision: >-
    Changes in steps, with the overlay naming the step it is in.
capture:
  video-gestures:
    open: "https://www.reddit.com/r/SampleClips/"
    settings: {ui_mode_new: 3, sync_up_video_seek_span: "30", quick_dismiss_preference: false}
    then: ["input tap 1123 828", "sleep 0.6"]
    record:
      slowdown: 1
      between: 0.35
      seconds: 1.5
      # Sync hides its controls a few seconds after a video opens. With Tap to close off, a tap
      # brings them back, so the scrubber is up for the whole drag. The first move goes with the
      # touch, or a slow emulator delivers it late enough for Sync to take a long press, which
      # hides the controls.
      steps: ["input tap 624 1000", "sleep 0.8", "input motionevent DOWN 300 1000; input motionevent MOVE 330 1000", "input motionevent MOVE 400 1000", "input motionevent MOVE 520 1000", "input motionevent MOVE 640 1000", "input motionevent MOVE 760 1000", "input motionevent MOVE 880 1000", "input motionevent UP 880 1000", "sleep 1", "input tap 624 1000; input tap 624 1000", "sleep 1", "input tap 624 1000; input tap 624 1000"]
pictures:
  - {shot: video-gestures.mp4, caption: "Dragging sideways to seek, then a double tap to pause and another to play"}
---

Gives a video or GIF the gestures a video player usually has: double tap to play or pause rather
than zoom, drag sideways to seek, and drag up or down after a double tap for volume.

## What it changes

- **Double tap plays and pauses** where it would have zoomed.
- **Drag sideways to seek**, with an overlay. You choose how much of the video a drag from edge
  to edge covers, and moving up or down from where the drag began covers more or less of it.
- **Drag up or down after a double tap for volume.** It moves the device's own volume, in the
  steps the device has.
- **Each can be turned off.** Each has its own switch under *Gestures*, read as the gesture is
  made, so nothing needs repatching. With all of them off the viewer behaves exactly as it did.
- **A long press still shows and hides the controls**, as it does without the patch.

<!-- settings -->
