---
patch: Stop comments ghosting as a thread folds
capture:
  comments-fold:
    open: "https://www.reddit.com/r/SampleTrails/comments/smp001/"
    settings: {collapse_parent: true}
    crop: [0, 0.5, 1, 0.9]
    record: {steps: ["true", "input swipe 400 1160 400 1160 900", "input swipe 400 1160 400 1160 900"], between: 1.5, seconds: 1.5}
pictures:
  - {shot: comments-fold.mp4, caption: "A thread folded and opened again, with Collapse parent comment on"}
---
Collapsing or expanding a comment no longer draws the thread twice over for a moment. The
comments fold into the space they take up, so nothing is drawn over anything.

## What it changes

- **No more ghosting.** Sync left the comments being folded away at full height and only faded
  them, so the comments below slid straight through them: two copies of the thread, text across
  text, for about a fifth of a second. Expanding made the same mistake in reverse, slicing a
  comment through the middle of a line.
- **The hidden block shrinks into its own space.** It is packed together and trimmed to the share
  still showing, with its lower edge against the comment below, on every frame, in both
  directions.
- **Unfolding grows downward** out of the comment above and never reaches up over what is being
  revealed.
- **Long threads fold too.** Where the folded comments run off the bottom of the screen, they
  collect toward the comment that was tapped.
- **No sliver snapped away at the end.** The fold starts and ends where it should, with no space
  left over.
- **The comments arriving and leaving at the bottom keep pace** with the rest, rather than being
  drawn out of step over their neighbors.
- **With *Collapse parent comment* on**, the comment's own body is let out at the pace the
  comments below make room for it, so a picture or gif is no longer drawn behind its neighbor.
  Collapsing, the room its body leaves is taken up as the fold goes rather than in one jump.
- **Just as quick.** The fold takes as long as Sync's always did.

## Limits

- **Only comments.** The feed's own animation is untouched.
- **Sync's *Animate comment collapse*** still removes the animation entirely when turned off.
