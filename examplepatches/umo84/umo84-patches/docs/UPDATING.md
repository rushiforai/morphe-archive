# Updating the Telegram patches for a new release

Telegram's code is obfuscated (R8) and the names change on most releases. Two scripts (pure Python 3, run in
Termux after `pkg install python`) do the hard part. Both accept the `.apkm` bundle straight from APKMirror.

## 1. Check what still works
    python3 tools/dex-audit/check_update.py /path/to/telegram.apkm
Prints `OK` / `BROKEN` per patch (and the reason). It checks the fingerprints AND that each hooked method still
"looks like" the original (field reads, strings, called types), because R8 can reuse the same short name for a
different method.

* **All OK** -> in `patches/src/main/kotlin/app/template/patches/shared/Constants.kt` set the single target of
  `TELEGRAM_COMPATIBILITY_LATEST` to the new version:
  `AppTarget(version = "X.Y.Z", versionCode = <versioncode from info.json inside the .apkm>),`
  (or just run `add_version.py`, step 2, which does this for you).
* **BROKEN** -> go to step 2.

## 2. Wire the new release in (automatic)
    python3 tools/dex-audit/add_version.py /path/to/telegram.apkm 1347      # 1347 = next free block number
It runs `discover.py`, appends a `Telegram1347...` fingerprint block, puts each new fingerprint in front of the
older one in every patch, adds the build to Anti-delete / the MessageObject class to Anti-disappearing media /
the update-cache field to Disable auto-update, and sets `TELEGRAM_COMPATIBILITY_LATEST` to ONLY the new version
(so Morphe Manager shows just that version; older fingerprints stay in the code).
Then run `check_update.py` again (all 15 should be OK) and look at `git diff`. If `discover.py` cannot find a hook
uniquely it stops without editing anything - send me the `.apkm`.
(`discover.py <apkm>` alone just prints what it found; `--kotlin 1347` prints the block.)

## Caveats
* "OK" is not a runtime guarantee - always test the patched app.
* Short R8 names are reused between releases: a fingerprint written for another build can match an unrelated
  method (e.g. 13.4.4's `zz6.n5` also exists in 13.4.3). Patches that choose between several builds must
  check the method body (see Anti-disappearing media).
* Morphe Settings and the Plus/Web variants are not covered.

## Publishing a release (no "test" in the version)
1. Push your changes to `main` (`git push origin test:main` if you work on `test`).
2. GitHub -> Actions -> **Release** -> Run workflow, branch `main`. It builds `patches-<version>.mpp`, creates the
   GitHub release, and updates `patches-bundle.json`, `patches-list.json`, `CHANGELOG.md` and the README tables.
3. Pull the bot's commit before your next push: `git pull --rebase origin main`.
(**Build Test MPP** is only for private test builds; its version is `test.<number>`.)
