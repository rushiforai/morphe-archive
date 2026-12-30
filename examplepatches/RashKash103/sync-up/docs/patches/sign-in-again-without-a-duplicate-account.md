---
patch: Sign in again without a duplicate account
---
Signing in to an account Sync already has replaces it, instead of adding a second copy to the
account switcher.

## What it changes

- **No duplicate accounts.** Sync only ever added an account, so signing in again left two
  identical entries. One of them held the older sign-in, and picking it later quietly put you
  back on it.
- **A working way to re-authorize.** Signing in again is the only way to change what an account
  is permitted to do, since that is fixed when it is authorized. *Add account* on an account you
  already have now does it, without removing the account first.
- **Your settings are not touched.** Sync keeps each account's settings in a file of their own
  and never deletes it, so they are picked straight back up.

## Limits

- **The *Start setup* button overwrites settings.** On the *Account added* sheet it re-runs the
  setup wizard over your header, navigation, and view type. Tap *Skip* and nothing is touched.
