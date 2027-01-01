---
name: app-bump
description: Use when adding or updating support for a new upstream version of a patched Android app. Drives inspecting the new APK, re-checking documented anchors and fingerprint selectors against the new version, updating compatibility metadata and docs, and re-verifying with a real apply and device test when possible.
---

# Supporting a new upstream app version

A new app version is normal; a patch that stops applying or applies wrongly is expected until its anchors are re-checked. Use `docs/<app>/` as the starting map.

## 1. Inspect the new APK

- Record package name, version name, version code, and APK type with `aapt dump badging`.
- Decompile into `tmp/<package>-<version>/` with `jadx`/`apktool` (or extract `assets/index.android.bundle` for Hermes apps).
- Check whether the target artifact format changed (dex/smali, resources, Hermes bundle magic/version, native ABI/snapshot).
- Put the APK and decompiled tree under `tmp/`; never commit them.

## 2. Re-check every documented anchor

Read `docs/<app>/`. For each patch:

1. Confirm the class/method/function or resource still exists. For obfuscated dex code, check the stable anchor first (strings, resource IDs, framework calls), then re-derive any obfuscated sibling/descriptor that was documented.
2. Confirm every fingerprint selector still matches exactly the expected method(s), usually exactly once. If a selector drifts to zero or multiple matches, record the new observed anchor and update the fingerprint and docs.
3. Confirm the method body/format is still what the patch expects. If the gate moved to a shared callee or changed shape, reconsider the target instead of forcing the old edit.
4. Check the docs' dead ends before trying old candidates again.
5. If the patch relies on a version/format constant (for example an HBC version or parser layout), verify it against the new artifact and make the patch fail loudly on mismatch.

## 3. Update code and metadata

- Update only the smallest reliable selector/patch change.
- Add the new tested version to `Constants.kt` with `AppTarget`. Set `minSdk` to the APK's declared `minSdkVersion`; Morphe reports a compatibility error if a target omits it when the APK declares one.
- Keep compatibility scoped to tested versions unless a version-independent parser/fingerprint is proven safe.
- If a feature is only present in some supported versions, give its patches a filtered compatibility list and a safe `methodOrNull` guard; otherwise use `.method` so drift fails.
- Update `docs/<app>/README.md` and any area notes: new anchors, changed behavior, new dead ends, and verification matrix row.

## 4. Re-verify and label

```bash
GRADLE_USER_HOME=$PWD/tmp/gradle-home ./gradlew buildAndroid
java -jar tmp/morphe-desktop.jar patch \
  -p patches/build/libs/patches-*.mpp \
  -o tmp/patched.apk --unsigned -f app.apk
```

- **Static:** build passes, artifact inspected, selectors resolve once in decompiled code.
- **Packaging:** apply the built `.mpp` to the real new APK, then re-extract/disassemble the output to confirm the change is present.
- **Runtime:** install with `adb install -r tmp/patched.apk`, compare stock vs patched when possible, and record the observation.

Update the docs matrix with one column/row per version using those labels. Unknown runtime stays `unverified`.

## 5. Commit

Use a scoped conventional commit, for example `bump(PocketPal): support 1.2.3` or `feat(PocketPal): support 1.2.3`, include `Constants.kt`, patch code, and matching `docs/<app>/` updates. Do not edit generated files or commit, push, or release without explicit confirmation.
