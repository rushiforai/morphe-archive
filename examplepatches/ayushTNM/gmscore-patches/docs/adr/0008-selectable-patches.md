# One required patch and one for accounts

Until the first beta the bundle had separate patches for isolation, Morphe compatibility and the target SDK. None of
them was useful alone, and the names described how the work was done instead of what a user gets. **microG companion**
now holds all three and is required. **Accounts in YouTube and YouTube Music** stays a choice, because sharing accounts
with other apps is the one part someone may reasonably refuse.

## Consequences

- The accounts patch changes one method body and nothing else, so one reviewed change list covers both selections.
- Push has no switch of its own. It needs no account and shares nothing with other apps.
- No name of the project or a patch contains "Morphe": the template's NOTICE allows it only in descriptions.
- An old phone has no reason to skip the target SDK change: the minimum stays Android 4.4 and the new rules only apply
  on Android versions that have them.
