---
patch: Load threads whose text contains a dollar sign
---

Stops a thread failing with "Error loading page" when a post or a comment in it contains a dollar
sign in a code block or a link.

## What it changes

- **Dollar signs stay dollar signs.** Sync rewrites code blocks and links before drawing them,
  and in the way it put the text back, a dollar sign had a meaning of its own. Text such as
  `${SYS_USER}` aborted the whole thread. It is now put back exactly as written.
