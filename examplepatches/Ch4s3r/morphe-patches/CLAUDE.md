# morphe-patches — project conventions

Personal Morphe (ReVanced-style Android APK patching) patches. Framework: `Ch4s3r/morphe-patches` on github.com.

## Workflow
- Feature branch → PR into `dev` → semantic-release publishes to `main`.
- Patches are Kotlin: `patch{}` for web/JS-asset rewrites via `resourceFile`, `bytecodePatch{}` for smali.
- Each app's Compatibility lives in `patches/src/main/kotlin/app/ch4s3r/patches/shared/Constants.kt`.
- Extension logic (runtime Java injected into the app) lives in `extensions/extension/src/main/java/app/ch4s3r/extension/<app>/`.

## Build
Bump `version` in `gradle.properties` before each deploy you want Morphe to treat as new (the on-disk bundle swap below works regardless, but a distinct version avoids confusion when inspecting which build is installed). Then enter `devenv shell` (JDK21 + Android SDK) and set GitHub Packages auth for the Morphe Gradle plugin:
```
export GITHUB_ACTOR=Ch4s3r GITHUB_TOKEN="$(gh auth token)"
devenv shell -- ./gradlew :extensions:extension:test :patches:test :patches:buildAndroid
```
`:extensions:extension:test` (extension JUnit) and `:patches:test` (patch unit tests) are plain JUnit suites (no `--tests` filter support — each runs all). Output bundle: `patches/build/libs/patches-<version>.mpp`. The `.mpp` is the patch bundle jar; its bundled extension is a bare Dalvik dex at `extensions/extension.mpe` inside it (not a nested zip — `strings` it, don't `unzip` it, to confirm an extension class landed).

## Analysing a target app
Pull the installed APK + splits from the device (rooted, `su` available) and analyse them with `zword` — prefer it over ad-hoc `unzip`+`grep` or other decompilers. These apps ship as APKM multi-split bundles, so pull **every** split, not just the base:
```bash
adb -s 37151FDJG003MX shell pm path <package>
adb -s 37151FDJG003MX pull <each printed /data/app/.../*.apk> ./target-apk/
# if a split isn't directly pullable, copy it out with root first:
adb -s 37151FDJG003MX shell su -c 'cp /data/app/.../split_config.xxhdpi.apk /sdcard/'
adb -s 37151FDJG003MX pull /sdcard/split_config.xxhdpi.apk ./target-apk/
```
`zword` imports a path on first use (no manual import/sweep needed) and prints JSON:
- `zword inspect <file>` — list archive members without extracting (locate DEX, native libs, and for Capacitor/Ionic hybrid apps the `assets/public/*.js` web bundle).
- `zword find-string <file> <text>` — find an i18n key, error message, or URL.
- `zword find-function <file> <name> [--contains]` — find a method by name.
- `zword dex-class-methods <file>` then `zword dex-decompile <file> <method>` (or `zword decompile <file> <name-or-0xaddress> --text`) — decompile to pseudocode.

For web/JS-asset patches (e.g. getcards) the logic is in `assets/public/*.js`, not the DEX: `inspect` the base APK, pull those scripts, and search them for the code the patch rewrites.

## Writing version-agnostic patches
**Default goal: write every patch so it keeps applying to the NEXT app version automatically, without a re-pin or re-pull.** Treat a patch that only works on one exact build as a bug. A new app release should "just patch" with the existing bundle; only touch the patch if the update actually moved an anchor you depend on. Prefer patches that survive app updates over ones pinned to one build:
- In each app's `Compatibility.targets` (`patches/src/main/kotlin/app/ch4s3r/patches/shared/Constants.kt`), ALWAYS keep the `AppTarget(version = null, isExperimental = true)` entry — this is what makes the patch get offered on (and auto-apply to) future versions. Add a concrete `AppTarget(version = "x.y.z")` only to record a build you have verified; never drop the `null` target to pin to one release, and never gate patch logic on the running app's version string.
- Anchor on stable, semantic markers, not build-specific detail: match i18n/resource keys, stable string literals, and structural shapes (as getcards does with a regex over the minified login-error handler) rather than minified variable names, byte offsets, or line numbers. For smali/`bytecodePatch{}`, anchor fingerprints on behaviour/strings/signatures, not on class or method names the obfuscator renames between releases.
- Fail loudly: if no anchor matches, `throw PatchException(...)` (getcards throws when it rewrites zero scripts) so a broken patch surfaces at build/apply time instead of silently no-op'ing.
- After a target-app update, re-pull and rebuild rather than editing for a specific version; only touch the anchors if the update actually moved them.

## Delivery to the device (Pixel 8 Pro, adb serial `37151FDJG003MX`)
Never uninstall the app and sideload a re-signed APK — that wipes app data.

The device is rooted (APatch/Magisk, `su` available). **Update the existing local bundle in place** rather than re-importing — the VIEW import intent (`application/zip` → `MainActivity`) creates a *new* local bundle each time and leaves soft-deleted tombstone rows, so it churns the source list. Morphe stores each local bundle as `app_patch_bundles/<uid>/patches.jar`, tracked in the `patch_bundles` table of the `databases/manager` SQLite DB. To update, overwrite that jar and bump the row:

```bash
UID=441620514   # the canonical local "Ch4s3r Patches" bundle uid; check: sqlite3 manager "SELECT uid,name,source,removed FROM patch_bundles WHERE source='local' AND removed=0;"
D=/data/data/app.morphe.manager/databases/manager
BDIR=/data/data/app.morphe.manager/app_patch_bundles/$UID
adb -s 37151FDJG003MX push patches/build/libs/patches-1.0.1.mpp /data/local/tmp/patches-new.mpp
adb -s 37151FDJG003MX shell "su -c '
  am force-stop app.morphe.manager;
  cp /data/local/tmp/patches-new.mpp $BDIR/patches.jar;
  chown u0_a433:u0_a433_cache $BDIR/patches.jar; chmod 400 $BDIR/patches.jar;
  rm -rf $BDIR/oat;   # drop the stale AOT cache so the new jar is re-optimized
  sqlite3 $D \"UPDATE patch_bundles SET updated_at=\$(date +%s)000 WHERE uid=$UID; PRAGMA wal_checkpoint(TRUNCATE);\";
  rm -f /data/local/tmp/patches-new.mpp
'"
```

Force-stop before touching the DB (WAL), back it up to `/data/local/tmp` first, and `PRAGMA foreign_keys=ON` when deleting bundle rows (dependent tables cascade). Note the app's data-dir owner uid (`u0_a433` here) can change on reinstall — read it from `ls -la $BDIR` before chowning. The `https://morphe.software/add-source` deep link is for remote sources, not a local file.

**Always update the bundle jar on disk (above) yourself — do not tell the user to re-import the `.mpp`.** Morphe Manager's VIEW-import often re-applies a *stale cached bundle* instead of the file just imported (it caches by bundle, and a same-version re-import is treated as unchanged), so an "I re-applied it" cycle repeatedly reinstalls the *old* patch. Swapping `patches.jar` + clearing `oat` is the only reliable way to get new code into the next patch run.

### Why a swapped bundle sometimes still patches the OLD code (the force-stop trap)
Morphe Manager keeps the **parsed patch bundle in memory** while it's running. If you overwrite `patches.jar` *without* killing Manager first, the next Patch run uses the stale in-memory copy — it even renders the *old* patch description — so you ship old code and waste a whole patch+test cycle. This bit us repeatedly. Rules:
- **`am force-stop app.morphe.manager` BEFORE `cp`-ing the new jar** (the swap block above already does this — don't skip it). Clearing `oat` alone is not enough; the live process must die.
- **Confirm Manager re-parsed it before patching:** after relaunch, the app card must show **"New patches"** / **"Patch update available"**, and on the patch-selection screen the patch **description must match the one you just built** (bump the description text when behaviour changes so this is an unambiguous tell). If it shows the old text, Manager didn't reload — force-stop again.

## Patch the app & verify it's live
After the bundle jar is swapped and Manager was force-stopped, drive the patch — **you can do the whole UI flow headless via `adb` screencap + `input tap`** (no user needed). Screenshot (`adb exec-out screencap -p > s.png`) between taps to confirm each screen; coordinates below are for this device's 1008x2244 screen:
```bash
S=37151FDJG003MX
adb -s $S shell monkey -p app.morphe.manager -c android.intent.category.LAUNCHER 1   # Apps list
adb -s $S shell input tap 503 645     # Beeper card (top; shows "New patches")
adb -s $S shell input tap 503 640     # "Patch" on the "Patch update available" banner
adb -s $S shell input tap 503 1281    # "Use saved copy vX.Y.Z" (Manager's stored unpatched base)
# -> patch-selection screen: SCREENSHOT and verify the description is your new build
adb -s $S shell input tap 503 2169    # "Patch" (bottom bar) -> patches, signs, auto-mounts in place
```
Manager patches **in place**, re-signing with its own key (`/data/data/app.morphe.manager/app_signing/morphe.keystore`, signer `cf52406f`), so data is preserved (it replaces the APK via root mount, so `dumpsys package … lastUpdateTime` does NOT change — don't use that to detect a re-patch; use `base.apk` size / dex contents). The result screen reads **"Mounted" / Source: Ch4s3r Patches `<version>`**. Re-screenshot after each build since Manager's layout/coords can shift.

**Verify the new code is actually installed before testing the feature** (the installed `base.apk` size being unchanged from the prior patch is the tell-tale that Manager re-used the old bundle):
```bash
S=37151FDJG003MX
BASE=$(adb -s $S shell su -c 'pm path com.beeper.android' | grep base.apk | sed 's/package://' | tr -d '\r')
adb -s $S shell "su -c 'cp $BASE /sdcard/ib.apk'"; adb -s $S pull /sdcard/ib.apk ./installed-base.apk; adb -s $S shell rm /sdcard/ib.apk
nix shell nixpkgs#apktool -c apktool d -f -r ./installed-base.apk -o ./installed-dec
# confirm the patch's injected marker/class/hook is present, e.g.:
grep -rn "startMergeWatcher" installed-dec/smali*/com/beeper/chat/booper/BooperApplication.smali
find installed-dec -path '*ch4s3r/extension*'      # injected extension classes
```
For an extension that runs at startup, also tail `adb logcat` for its log tag after relaunch to confirm it executed. Only tell the user to exercise the feature once these checks pass.

## Emulator tests (every patch gets one)
Every patch is verified end-to-end in an emulator via `emulator-tests/`, run entirely from the dev environment:
```bash
devenv --profile emulator shell -- test-myrecipebox target-apk/recettek/my-recipe-box-8.11.7.apks patches/build/libs/patches-<version>.mpp --keep-emulator
```
The profile adds the emulator + system image + Python + the Morphe **Desktop CLI** (`morphe-desktop`, pinned in `devenv.nix`). The test script patches the app headlessly and asserts on the UI:
```bash
morphe-desktop patch --patches <mpp> --exclusive --enable "<patch name>" --result-file report.json --out patched.apk <bundle.apks>
```
`report.json`'s `appliedPatches` must be exactly the patch under test — that alone proves the fingerprints matched a real build. New apps: copy `myrecipebox.py` (the simplest template), set PACKAGE/patch name/constants and the UI assertion, add a `scripts.test-<app>` in `devenv.nix`. Snapshots are content-addressed (`<app>-ready-<digest>` over the patched APK bytes); bump `SNAPSHOT_VERSION` when the provisioning flow changes. Root-mount testing via Morphe Manager exists too (`recipekeeper.py --root-mount-with`, `morphe_manager.py`) but plain `adb install` is the default — the Manager UI flows shift between versions, so prefer the plain install path when asserting a feature.

### Emulator/UI gotchas (all learned the hard way)
- **Install the patched APK over a store install fails silently on signatures** (Morphe's test key ≠ Play key): `adb install -r` prints "Success"-ish and keeps the old app. Always `adb uninstall` first, and verify by md5-comparing the pulled `base.apk` against the patched file before trusting any UI check.
- **`monkey -p <pkg> -c android.intent.category.LAUNCHER 1` goes stale across reinstalls** and silently launches nothing; use `am start -n $(adb shell cmd package resolve-activity --brief <pkg> | tail -1)`.
- **uiautomator dumps are flaky on Compose apps**: they fail intermittently, land mid-animation, and a *leaf* `Element` is falsy in Python (`node or None` → `None`!) — always compare `is not None`. `screen_nodes()` in `emulator.py` retries; modal bottom sheets hide the whole hierarchy below them, so dismiss sheets before asserting on background nodes.
- **First launch of wiped data raises late sheets**: the Google UMP GDPR consent sheet appears only after its network fetch (tens of seconds after the activity starts), and some apps stack a promo sheet ("Get the most out of Premium … Later") on top. `launch()` in the test scripts waits for either and dismisses.
- **screencap/uiautomator go black/empty after `adb reboot` on a headless emulator**; restarting the emulator *process* (keeping userdata, `-no-snapshot-load`) restores capture. Don't debug the app — restart the emulator.
- **Pick assertion UI that the app computes locally.** My Recipe Box's free-tier home banner is a remote-config promo with a server-set time window (`HomePromoConfig` start/end) — it vanished mid-testing and nearly sent us chasing a phantom. The nav-menu plan badge (Free/Premium) is derived from the patched state and is stable.

## Onboarding a new app: what the DEX analysis actually looked like
Worked example: My Recipe Box (`fr.recettetek`, RevenueCat-gated). The reusable shape:
1. **Identify the app**: `pm list packages -3` on the phone, `dumpsys window | grep mCurrentFocus` with the app in the foreground, `aapt2 dump badging` for the label.
2. **Pull + inspect**: every split via `pm path`; `zword inspect` paginates at 100 members (`--offset/--limit`) — page through all of them before concluding an entry is missing. `find-string`/`find-function` only work on materialized members (a DEX file), not on the APK zip; for discovery, `unzip` the `classes*.dex` and `strings` them.
3. **Map the app's own classes**: parse the DEX `class_defs` table (Python + `struct`, ~20 lines) to get class-descriptor → class-index maps per dex; R8 keeps manifest-referenced classes (`…Application`, activities) and Kotlin coroutine class names (`Foo$Companion$bar$1`) unminified even when the real classes are renamed to `a`, `b`, `a$a` — the coroutine names tell you what the obfuscated class does.
4. **Decompile with zword**: `zword import <dex>` → binary_id; `dex-class-methods <binary_id> <class_index>` → method indices; `dex-decompile <binary_id> <class> <method>` → artifact_id; `dex-read-decompilation …` → pseudocode. (`dex-sweep-prepare`/`dex-sweep-page` exist for whole-dex sweeps but paging 47k methods is slow; targeted decompile is faster.)
5. **Find the single source of truth for the gate**, don't patch every call site: trace the coroutine classes back to the state holder (here: `MyApplication$a.e(String, boolean)` was the only writer of the premium `StateFlow`, and `<clinit>` seeded it) and patch the setter + initial value — two instructions unlock every feature.
6. **Fingerprint pitfalls**: `Fingerprint(definingClass, name = "<clinit>")` **fails when `accessFlags = listOf(AccessFlags.STATIC)` is set** — drop the access-flags constraint on `<clinit>`. Anchor `fingerprint { strings(...) }` on log/error strings the app owns ("isPremium false ignored until purchase sync") and validate the matched method's shape (`parameterTypes`) in code, throwing `PatchException` when it misses.
7. **Test the pure logic** (method-shape predicates, instruction-stream scans over a `ScannedInstruction` list) as plain functions; the smali wiring stays thin.

## How Beeper's chat merge actually works (the `relatedChatId` mechanism)
A merged chat in Beeper is **not** one special row — it is several per-network rooms that all point their `Rooms.relatedChatId` at a single primary `Chat`. Beeper loads a conversation's messages with roughly `Messages M JOIN Rooms Rm ON M.roomId = Rm.roomId JOIN ChatPreview R ON R.chatId = Rm.relatedChatId WHERE R.chatId = <openedChat>`, so **whatever rooms share a `relatedChatId` interleave into one timeline**. The inbox row / "Merged Chat" label and the Signal-primary choice come from `RoomUnion` (`dormant`), `Chat.spaceRoomId`, `MatrixSpaceChild` and `ChatPreview.isMergedChat`/`hideFromInbox`; the actual message interleaving comes only from `relatedChatId`. The `MergeCompleter` watcher sets all of these: it picks the Signal room as primary, activates the union, hides the secondaries' inbox rows, and repoints every member room's `relatedChatId` to the primary chat. On a paid account the server emits a `com.beeper.union` echo (via the native Go SDK, `FFIBeeperSdk.createRoomUnion`) and Beeper's own promote does the same DB writes — so this is a faithful local reconstruction, not a workaround. The watcher's `Chat JOIN ChatPreview` means **every member chat must have a `ChatPreview` row**; a real split always does, but manual DB surgery can drop one and then the watcher silently skips that union (member count < 2).

## Code style
- Install tooling via `nix shell` (`nix search nixpkgs <app>`). Use `zword` for decompiling.
- No comments except `ponytail:` markers on deliberate shortcuts; prefer self-explanatory names.
- Meaningful, readable identifiers — no raw API abbreviations.
- Add a readable test derived from the use case for non-trivial logic; trivial one-liners need no test.
- Update `README.md` for user-facing features.
