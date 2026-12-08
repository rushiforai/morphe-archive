---
name: update-kim-support
description: Use when the user gives a path to a Kim Launcher APK (`/update-kim-support <path-to-apk>`) and wants the patches checked, updated or re-verified against that Kim version, or older Kim versions dropped.
argument-hint: <path-to-kim-launcher.apk>
---

# Retarget the patches to the Kim version in the APK the user provides

**Input: the APK path the user passes as the argument.** If it is missing, ask for it. Don't search
`refer-apk/` for one.

**Policy: only the provided APK's version is supported.** Older versions are dropped, not kept
working: every extra target is another fingerprint layout to maintain.

## Steps

1. **Resolve the APK.** Take the path from the argument, check the file exists, and read its real
   `versionName` (`java -jar C:/Workspace/tools/apktool.jar d -s -f -o .work/meta <apk>` then `apktool.yml`,
   or `aapt dump badging`); don't trust the filename. Call it `<app-ver>`; `<apk>` is the given path.
   If `<app-ver>` is already the only `AppTarget` in `KimCompatibility.kt` and the patch run below passes, stop: nothing to do.
2. **Set the target first.** Put `<app-ver>` in `KimCompatibility.kt` as the single `AppTarget`, otherwise the CLI rejects the APK.
3. **Build the bundle:** `set -a; source .env; set +a; ./gradlew build --no-daemon`
   (credentials: `docs/build-setup.md`; never modify `.env`).
4. **Run the patches on the APK** (the real applicability test):
   ```bash
   java -jar morphe/morphe-desktop-2.3.0-dev.2-all.jar patch --continue-on-error \
     -p patches/build/libs/patches-<ver>.mpp -o .work/check/<app-ver>.apk "<apk>"
   ```
   Output per patch must say it applied. A fingerprint miss or `PatchException` = broken patch.
5. **If a patch fails**, find the moved code:
   - Cheap first: smali-only extraction, `java -jar C:/Workspace/tools/apktool.jar d -r -f -o .work/s<app-ver> "<apk>"`
     then grep for the fingerprint's strings. Only use `bash tools/decompile.sh "<apk>"` (slow, JADX + blutter,
     regenerates `decompiled/`) when smali isn't enough.
   - Obfuscated class names change every version: re-find the method by the strings/signature in the
     patch's `Fingerprint`, then adjust the fingerprint (strings, parameters, flags), never hardcode the new name.
     `docs/decompiled-code.md` maps where each feature lives.
   - A miss can also come from the patch's derived helpers (e.g. the record parser's parameter order/types
     failing a uniqueness lookup), not just the main `Fingerprint`.
   - Rebuild, rerun step 4.
6. **Even when fingerprints match, read the patched method's smali** in the new version.
   A match doesn't prove the inserted code is valid: register counts change (e.g. `p2` stopped
   fitting `const/4`, `p0` stopped fitting `iget-object`). Check inserted registers still exist and
   the record/parse/save helpers the patch derives are still unique.
7. **Drop old versions:**
   - `KimCompatibility.kt`: exactly one `AppTarget` (`<app-ver>`).
   - README "Tested" table: keep only that row; update status from what step 4 proved
     (patched APK builds ≠ run on a device: say which).
   - Update KDoc/docs that cite old obfuscated names ("K1/uc.c in 1.0.2781, ...") to the new version only
     (`grep -rn "<old-ver-prefix>" patches docs README.md`).
   - Ask before deleting other APKs from `refer-apk/` (large, git-ignored, may be wanted for analysis).
8. **Verify:** rerun steps 3-4 after all edits; both patches must apply.
9. **Hand off to the `release` skill** (dropping versions = at least a minor bump). Do not push or tag here.

## Common mistakes

| Mistake | Fix |
|---|---|
| Globbing `refer-apk/` for "the newest" | The user supplies the path; use exactly that file |
| Trusting the APK filename for the version | Read `versionName` from the APK itself |
| Keeping the old `AppTarget` "just in case" | Policy is the provided version only; remove the rest |
| Declaring success from a green Gradle build | The build never touches an APK; step 4 is the test |
| Fixing a miss by hardcoding the new obfuscated name | Fix the fingerprint instead; names rotate each release |
