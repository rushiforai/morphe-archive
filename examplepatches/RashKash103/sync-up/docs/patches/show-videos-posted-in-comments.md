---
patch: Show videos posted in comments
capture:
  video-in-a-comment:
    open: "https://www.reddit.com/r/SampleClips/comments/smp016/"
    settings: {sync_up_inline_comment_media: true}
    wait: 14
    then: ["input keyevent BACK", "sleep 1", "am start -f 0x10008000 -a android.intent.action.VIEW -d https://www.reddit.com/r/SampleClips/comments/smp016/ -n com.laurencedawson.reddit_sync.docs/com.laurencedawson.reddit_sync.ui.activities.IntentActivity", "sleep 8", "input swipe 624 1600 624 600 800", "sleep 4"]
    crop: [0, 0.52, 1, 0.9]
pictures:
  - {shot: video-in-a-comment.webp, caption: "A video posted in a comment, drawn where it sits, ready to play"}
---

Plays a video posted in a comment in Sync's own player. Reddit writes one as a link to a player
page on its site, which opened in a browser and showed a banned notice.

## What it changes

- **The link points at the video itself**, so it is drawn beside the comment like any other
  media and plays in Sync's player.

## Limits

- **Whether it is drawn follows Sync's own *Inline image previews* setting.**
