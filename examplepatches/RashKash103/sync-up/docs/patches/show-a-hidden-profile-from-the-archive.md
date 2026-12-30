---
patch: Show a hidden profile from the archive
capture:
  hidden-profile:
    settings: {ui_mode_new: 1}
    open: https://www.reddit.com/user/sample_quiet
    crop: [0, 0, 1, 0.56]
    wait: 8
pictures:
  - {shot: hidden-profile.webp, caption: "A profile Reddit lists as empty, filled in from the archive"}
---
Fills in a profile whose owner has hidden their posts and comments, from what Project Arctic
Shift recorded while they were public.

## What it changes

- **An empty profile is filled in.** An account can hide its own posts and comments, which
  Sync showed as a user with nothing to their name. The archive's copies are shown instead.
- **Only where the profile comes back empty**, and only its posts, comments, and overview tabs.
  A profile Reddit lists normally is left alone.
- **A busy archive is asked again.** A page that still fails shows Sync's own *Retry*, rather
  than the profile simply ending there.

## Limits

- **Newest first only.** The archive can only be read in order of time, so Top and Hot cannot be
  rebuilt from it.
- **Scores are frozen.** The archive keeps the score it saw when it recorded a post, which can be
  far from the score now.
- **Only what was recorded.** Anything posted and hidden before the archive saw it is missing.
