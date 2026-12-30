---
patch: Play Reddit video links in Sync
capture:
  video-link-plays:
    open: "https://www.reddit.com/r/SampleClips/comments/smp016/"
    settings: {sync_up_inline_comment_media: true}
    wait: 14
    between: 0.5
    then: ["input keyevent BACK", "sleep 1", "am start -f 0x10008000 -a android.intent.action.VIEW -d https://www.reddit.com/r/SampleClips/comments/smp016/ -n com.laurencedawson.reddit_sync.docs/com.laurencedawson.reddit_sync.ui.activities.IntentActivity", "sleep 8", "input swipe 624 1600 624 600 800", "sleep 4", "input tap 475 1458", "sleep 2"]
pictures:
  - {shot: video-link-plays.webp, caption: "A video from a comment's reddit.com/link address, playing in Sync's player"}
---

Plays a video uploaded into a post's text or a comment in Sync's own player, where Sync opened
it in a browser.

## What it changes

- **In the app, like any Reddit video.** Such a video is written as a
  `reddit.com/link/…/video/…` address, which Sync handed to a browser. Tapping it now plays it
  in Sync's player.
