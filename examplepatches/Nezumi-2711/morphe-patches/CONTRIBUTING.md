# Ticket linking

The release workflow comments on tickets automatically.

- Reference tickets in commit messages or PR bodies with `Refs #123`.
  `Closes/Fixes #123` also works, but GitHub then closes the ticket as soon as `dev` is merged into `main`, before the release finishes.
- Push to `dev`: pre-release is published, the bot comments on each referenced ticket and labels it `in-prerelease`. The ticket stays open.
- Merge `dev` into `main` with a **merge commit** (not squash) so the original commit references are kept.
- Stable release: the bot comments, labels the ticket `released` and closes it.

# What's new

A `feat(Zalo)` change that users can see and that deserves a tour gets one entry in
`extensions/.../zalo/update/WhatsNew.java`: a new id (never reuse one), its settings row key or patch
id, a mock screen and 1–3 steps (a spotlight, or a before/after compare). Draw a new mock screen from a
real screenshot in `ChatMock` or `MediaMock` (shared parts in `MockScreen`), and reuse the feature's own
UI code or colours when Nezumi owns them. `WhatsNewTest` checks the entry. Long-press "Nezumi Patches"
in Nezumi's Settings to replay the carousel.
