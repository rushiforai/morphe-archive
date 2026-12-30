---
patch: Let Android say what was copied
---

Drops Sync's own message after copying something on Android 13 and later, which show their own
preview of what was copied.

## What it changes

- **Said once, not twice.** From Android 13, Android shows its own preview whenever an app puts
  something on the clipboard, so Sync's *Text copied to clipboard* or *URL copied to clipboard*
  said the same thing again over the top of it. Those messages are left out.
- **Older versions keep them.** Below Android 13, where there is no preview, Sync's messages are
  shown as before.
- **Failures are always said.** A message that something could not be copied is always shown.
