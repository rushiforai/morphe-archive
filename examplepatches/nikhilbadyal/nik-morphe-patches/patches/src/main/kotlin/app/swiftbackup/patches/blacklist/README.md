# Blacklist limit (Swift Backup 5.1.x)

The patch raises the shared limit for Hide and APK-only entries to 1,000. Inspection of the
stock APKs identified six enforcement and counter sites:

| Site | Stock behavior | Patched behavior |
| --- | --- | --- |
| Normalizer `static (BlacklistData) -> BlacklistData` | Keeps the first 100 entries when loading/saving | Keeps the first 1,000 |
| Add button `onClick(View)` with the `(100/100)` message | Allows adding only below 100; reports `(100/100)` | Allows adding below 1,000; reports `(1000/1000)` |
| App-menu coroutine `invokeSuspend(Object)` reading the list items | Rejects a new entry at 100 | Rejects a new entry at 1,000 |
| Selection listener `onClick(DialogInterface, int, boolean)` | Disables confirmation above 100 and updates selection count | Allows confirmation through 1,000 and updates the count against 1,000 |
| Toolbar counter, shared `invoke(Object)` lambda calling `Const.p` | Toolbar counter uses 100 | Toolbar counter uses 1,000 |
| Initial dialog counter, shared `invoke(Object)` lambda calling `Const.p` | Initial selection dialog counter uses 100 | Initial selection dialog counter uses 1,000 |

The patch preserves existing registers and instruction positions, validates exactly one limit constant
per limit method, and resolves every fingerprint before changing instructions. Counter edits load 1,000 into
the maximum register right before `Const.p` (5.1.1 hoists the 100 into a register shared by every
switch branch), preserving unrelated percentage constants in shared lambdas. It does not change
blacklist modes, authentication, or persistence.

## Reinstall recovery

The stock repository setter `(BlacklistData, boolean)` normalizes the list and writes it to local preferences under
the `blacklist_data` preference key. It skips the `blacklistApps` database write for anonymous users.
The repository's on-demand loader also reads local preferences instead of fetching the database for anonymous users. Therefore
the offline anonymous session used by the premium patch does not gain blacklist recovery merely by
connecting the same Google Drive account again. The metadata journal patch cannot sync writes that
the app never sends to its database.

With **Swift Backup Local Cloud Metadata**, signed-in users recover the account blacklist automatically
when the metadata journal is loaded or the connected cloud sends its first copy. Edits made before that
pull are replayed per app, preserving entries the device has yet to download. A settings import also
writes the blacklist to the signed-in account so subsequent installs can recover it automatically.

Anonymous users can recover their blacklist through the settings export and import flow. Keep the
export outside private app storage. Apply the limit patch before importing more than 100 entries.

## Verification

Compile and apply the patch against a stock 5.1.x APK with Morphe's `--validate` flag. Inspect the
resulting APK to confirm all six methods use 1,000 and the blacklist-screen message no longer says
100/100. Also apply it together with the existing Swift Backup patches to check composition.

```sh
# Inspect all six DEX sites independently of the patch fingerprints (JDK 17+ and Morphe's runtime jar).
java -cp /path/to/morphe.jar patches/tests/swiftbackup/BlacklistLimitDexTest.java /path/to/patched.apk
```

For the live boundary check, open the blacklist's add dialog, select at least 101 entries, confirm
the counter uses `/ 1000` and **Add apps** remains enabled, then cancel to preserve the saved list.
