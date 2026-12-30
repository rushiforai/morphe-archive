---
patch: Scrub through GIFs
capture:
  gif-as-video:
    open: "https://www.reddit.com/r/SampleClips/comments/smp016/"
    settings: {sync_up_inline_comment_media: true}
    wait: 14
    between: 0.5
    then: ["input tap 436 1470", "sleep 1.5"]
    crop: [0, 0.2, 1, 1]
pictures:
  - {shot: gif-as-video.webp, caption: "A GIF from a comment, playing as its video, with a position bar"}
---

Opens a GIF Reddit hosts, such as one linked in a comment, as a video with a position bar, so
it can be paused and scrubbed.

## What it changes

- **The video Reddit keeps of the GIF is played instead.** Sync's GIF decoder has no controls.
  Reddit keeps an MP4 of every such GIF and sends it beside the comment, so the viewer plays
  that, with the position bar, pausing, and the rest of the video controls.

## Limits

- **A GIF Reddit sent no MP4 for** opens as before.
