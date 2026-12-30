---
patch: Show posts hidden from a profile
capture:
  hidden-posts-shown:
    settings: {ui_mode_new: 1}
    open: https://www.reddit.com/user/sample_hiker
    then: ["sleep 3", "tap: Show hidden posts"]
    crop: [0, 0, 1, 0.88]
    wait: 8
pictures:
  - {shot: hidden-posts-shown.webp, caption: "A post its author kept off their profile, filled back in and marked hidden"}
---
Adds a *Show hidden posts* chip to a profile, which fills in the posts and comments Reddit
keeps off it from Project Arctic Shift.

## What it changes

- **A chip on the profile.** Reddit lets an author keep a post off their own profile while it
  stays readable at its link, so a profile can be missing its latest entry with nothing to say
  so. Tapping *Show hidden posts* fills those back in.
- **Marked as hidden.** Each one filled in says *hidden* on the line under its author.
- **A whole thread's worth at once.** Reddit hides the comments an author left on a hidden post
  as well, so a day's conversation can come back from one tap.
- **Nothing is asked until the chip is tapped**, so a profile with nothing hidden costs the
  archive nothing.

## Limits

- **Only a listing sorted by New.** The archive can only be read newest first, and Reddit's Top
  is ranked over the whole profile. On any other sort the listing is left as Reddit sent it, and
  the chip says so.
- **Top and Hot are declined on an archive-only profile.** Where Reddit will not list a profile
  at all, choosing either says why rather than emptying the screen.
- **Scores are as the archive saw them**, which can be far from the score now.
