---
patch: Clone Sync app
---

Changes the app's package name so Sync can be installed more than once, side by side, each with
its own settings and account.

## What it changes

- **A package name of its own.** `.morphe` is added to it unless the *Package name* option says
  otherwise. Each cloned install needs a different one.
- **A name of its own**, through the *App name* option, so the copies can be told apart on the
  home screen.
- **A clone that works.** Two installed apps cannot declare the same content provider, so
  *Update providers* renames Sync's. Sync also writes its providers' addresses into its code,
  seventy-odd of them, and this patch rewrites those to match. Without that, the app comes up
  unable to read or write anything.

## Limits

- **Use this rather than the universal *Clone app* patch, and select only one of the two.** The
  universal one renames the providers without the addresses, which leaves the app broken.
- **With *Update providers* off, the clone cannot be installed beside Sync**, since both would
  hold the same provider. The app's code is then left untouched.
