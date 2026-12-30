# morphe-patches — project conventions

Personal Morphe (ReVanced-style Android APK patching) patches. Framework: `Ch4s3r/morphe-patches` on github.com.

## Workflow
- Feature branch → PR into `dev` → semantic-release publishes to `main`.
- Patches are Kotlin: `patch{}` for web/JS-asset rewrites via `resourceFile`, `bytecodePatch{}` for smali.
- Each app's Compatibility lives in `patches/src/main/kotlin/app/ch4s3r/patches/shared/Constants.kt`.
- Extension logic (runtime Java injected into the app) lives in `extensions/extension/src/main/java/app/ch4s3r/extension/<app>/`.

## Build
Enter `devenv shell` (JDK21 + Android SDK) and set GitHub Packages auth for the Morphe Gradle plugin:
```
export GITHUB_ACTOR=Ch4s3r GITHUB_TOKEN="$(gh auth token)"
devenv shell -- ./gradlew :extensions:extension:test :patches:buildAndroid
```
The `:extensions:extension:test` task is a plain JUnit suite (no `--tests` filter support — it runs them all). Output bundle: `patches/build/libs/patches-*.mpp`.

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
Prefer patches that survive app updates over ones pinned to one build:
- In each app's `Compatibility.targets` (`patches/src/main/kotlin/app/ch4s3r/patches/shared/Constants.kt`), keep an `AppTarget(version = null, isExperimental = true)` entry so the patch is offered for any version. Add a concrete `AppTarget(version = "x.y.z")` only to record a build you have verified — don't drop the `null` target to pin to one release.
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

## Code style
- Install tooling via `nix shell` (`nix search nixpkgs <app>`). Use `zword` for decompiling.
- No comments except `ponytail:` markers on deliberate shortcuts; prefer self-explanatory names.
- Meaningful, readable identifiers — no raw API abbreviations.
- Add a readable test derived from the use case for non-trivial logic; trivial one-liners need no test.
- Update `README.md` for user-facing features.
