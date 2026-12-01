---
name: jptt-new-version
description: Move the JPTT patches to a new JPTT release, or check what a new release broke. Use when a new JPTT APK/APKS/XAPK shows up, when the user asks what a JPTT update changed, or when patches stop applying to the latest JPTT.
---

# Moving the patches to a new JPTT release

Only the latest JPTT release is supported. Since 3.9.8, JPTT obfuscates its libraries (Fresco, androidx) with R8, and the obfuscated names can change with every build. JPTT's own `com.joshua.jptt` classes keep their names.

## 1. Let the script do the mechanical part

```bash
python -I scripts/jptt-update/jptt_update.py all <the .apks / .xapk / .apk>
```

The script works without help. Don't repeat its steps by hand. It:
- extracts `JPTT_<version>.apk` into the repo root
- decodes it to `.work/smali<digits>`
- diffs it against the previous `JPTT_*.apk` (in-app changelog, how much of the libraries is obfuscated, app classes/members/strings)
- runs `verifyAgainstApk` and summarises the result.

Its output is the work list:
- `FAILED <patch>`: the patch's fingerprint no longer matches.
- `unresolved calls by extension class`: the extension calls library methods that this release renamed or dropped. The patch applies, but the app crashes when the code runs.
- `problem(s) the Android verifier would reject`: the injected smali is broken (a `move-result` that does not follow an invoke, or a register out of range).

The diff's string changes usually tell you which PTT screen change the release follows. Report them to the user, together with the in-app changelog.

## 2. Fix each item

Follow CONTRIBUTING.md, sections 「函式庫被混淆了（3.9.8 起）」, 「不要假設有暫存器可借」 and 「一行換成多行」. In short:
- Fingerprints never name an obfuscated class or method. Match instead by:
  - app class and method names
  - strings
  - call shape: `methodCall` with only `definingClass`, parameters and return type
  - `"L"` for an obfuscated parameter type.
- Extensions use platform APIs instead of obfuscated libraries. If a library is unavoidable, the patch resolves this build's names while patching and injects the call.
- To find what a library class or member became, run `map <old> <new> <filter>`. It lines up the app's own methods in both releases and lists every renamed library name, with the full table in `.work/`. Members the app overrides keep their names. For anything `map` does not cover, grep `.work/smali<digits>` for a string, a constant or a signature.
- Extension code reaches obfuscated libraries through bridges: stub methods filled in while patching with `fillBridge()` (`jptt/shared/Bridges.kt`). Fresco's names are read in `jptt/shared/Fresco.kt`. Reuse those helpers instead of writing new lookups.

After each fix:

```bash
python -I scripts/jptt-update/jptt_update.py verify <version>
python -I scripts/jptt-update/jptt_update.py disasm <version> <class> <method> [--orig]
```

Run `disasm` on every method a patch injects into. Check that each register holds the value the injected code expects. `verifyAgainstApk` cannot see that.

## 3. Finish

When `verify` prints `all patches applied`, update:
- `VERIFIED_TARGETS` in `patches/.../jptt/shared/Constants.kt`: set it to the new version only.
- `KNOWN_VERSION` and `KNOWN_APK_SHA256` in `patches/src/main/kotlin/util/VerifyAgainstApk.kt`. The script's `extract` line prints the SHA-256.
- The version in `docs/JPTT.md`, plus the `adb pull` and `extract` examples in `CONTRIBUTING.md`.

Some things can only be checked on the phone, such as how dialogs look and whether GIFs play. List them for the user.

Commit only when the user asks. A release that only moves to a new version is `fix: Support JPTT <version>` with a patch version bump. Patch fixes get their own `fix:` commits, because commit subjects become the release notes.
