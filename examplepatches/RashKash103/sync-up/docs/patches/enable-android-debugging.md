---
patch: Enable Android debugging
---

Marks the app as debuggable, which is only useful when debugging it. Off by default.

## What it changes

- **Developer debugging.** Tools that need a debuggable app, such as reading its files with
  `run-as` or taking a heap dump, can reach it.
- **Not only for Sync.** It comes from upstream and applies to any app.

## Limits

- **It slows the app down.** A debuggable app is not compiled ahead of time in the same way, so
  leave this off for everyday use.
