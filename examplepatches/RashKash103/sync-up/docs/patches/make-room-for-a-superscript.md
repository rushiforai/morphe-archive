---
patch: Make room for a superscript
pictures:
  - {shot: citations-in-a-post.webp, caption: "Lines holding a raised citation, with room above them"}
---

Stops a comment that starts with superscript text from being drawn with its top cut off.

## What it changes

- **Superscript on the first line is fully visible.** Reddit's `^(…)` raises and shrinks the
  text, but Android doesn't make room for that on the first line, so the tops of the letters
  were clipped by the author's name above.
- **Only the first line gets the extra room.** Superscript further down already draws correctly,
  so other lines keep their spacing.

## Limits

- This was Sync's own behavior, not something another patch caused. It's corrected here because
  clipped text can't be read.
