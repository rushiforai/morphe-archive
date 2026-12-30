---
patch: Show the feed while a post is swiped away
capture:
  swiped-away:
    open: "https://www.reddit.com/r/SampleTrails/"
    between: 0.3
    then: ["tap: Sunrise from the ridge after a cold night up top", "sleep 3", "input motionevent DOWN 200 1300", "input motionevent MOVE 260 1300", "input motionevent MOVE 400 1305", "input motionevent MOVE 560 1310", "input motionevent MOVE 640 1310"]
    after: ["input motionevent UP 640 1310"]
pictures:
  - {shot: swiped-away.webp, caption: "A post half swiped away, with the feed it was opened from beneath it"}
---
Shows the feed behind a post as you drag the post aside, instead of a black screen.

## What it changes

- **The feed behind a dragged post.** Sync asked Android to make a post's screen see-through in
  a way Android has since stopped honoring, so the uncovered half was simply black. The
  supported way is used now, on Android 11 and later.
- **A subreddit held in the search panel.** It opens in a window of its own, and is see-through
  only while the feed is what lies beneath it. Once you have been home or to another app, it
  stays opaque, so the home screen never shows through. Rotating or unfolding the phone, or
  opening another of Sync's screens over it, does not count as leaving.
- **No flicker while screens open and close.** A screen becomes see-through only once it has
  finished sliding in, and is not made opaque just before it opens another screen or closes, so
  a post no longer arrives half-transparent and the main feed no longer slides across a
  subreddit as a picture opens.
- **No black flash at the start of a slow drag**, and no smear when dragging a window kept
  opaque.

## Limits

- **Android 10 and earlier** are left to Sync's own request, which still worked there.
