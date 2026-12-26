---
name: patch-maintenance
description: Re-anchor broken fingerprints, update compatibility, and run release and signing workflows. Load after morphe-patching.
---

# Patch Maintenance

## When to Use
- Existing fingerprints break after an app update (new APK decompilation).
- Compatibility constants need updating for a new app version.
- Preparing a signed release with updated metadata/changelog.
- Re-anchoring fingerprints during an `Update-app` workflow.

## Workflow
1. **Tool-first mandatory:** run `python tools/pipeline.py update-app --apk <new.apk> --app <key>`
   (recon + `dexcheck.py`, decompiles only when fingerprints fail) before any
   raw `jadx`/`apktool` command. If a tree is needed, use
   `python tools/pipeline.py decompile --apk <new.apk> --app <key>`.
2. Compare existing `Fingerprints.kt` entries against the new smali via
   `python tools/fingerprints.py --app <key>` and targeted line ranges only.
3. If a fingerprint broke, re-anchor using update-surviving anchors: unique
   string constants, stable library calls, field types, interface loads,
   resource IDs, opcode neighbors. Record old and new deciding methods.
4. If a fingerprint is new, add a `<Behavior>Fingerprint` entry with stable
   traits only (no obfuscated names).
5. Update `shared/Constants.kt` compatibility version and `minSdk` values to
   match the new recon manifest.
6. Run `python tools/verify.py --all` and validate metadata self-checks:
   unique non-empty names, descriptions ending with a period, exact
   `compatiblePackages` entries, no duplicate names or malformed versions.
7. For `Update-app`: run existing smoke tests against the new APK first. If
   fingerprints resolve, only append the new version to compatibility. If any
   fingerprint broke, re-anchor before proceeding.
8. Summarize changed fingerprints, compatibility updates and new targets.
9. Sign/build the release with `python tools/verify.py --all`; verify `X-Android-Cert`,
   Digital Asset Links and PairIP checks are preserved or deliberately patched.
10. Commit with semantic format (`feat(<app>): ...`, `fix(<app>): ...`,
    `chore: ...`). Never hand-edit generated files.

## Hard Anti-Patterns
- Never dump raw bulk stdout/files (full decompiled trees or build logs) when a
  `tools/` script can filter, summarize, or verify the result. Use targeted
  ranges or compact script summaries.
- Never skip `tools/` helpers in favor of raw `jadx`, `apktool`, or verbose
  `./gradlew` commands when a helper exists.
- Never ship an app-specific patch without `compatibleWith(...)`.
- Never set `minSdk = null` or omit it on an `AppTarget`; use recon manifest
  values.
- Never edit `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`,
  `gradle.properties` version, or the generated README block.
- Never add a dependency for a few lines.
- Never leave a TODO or stub; a named hole is a `FILL` comment with one line.
- Never weaken a fingerprint by adding obfuscated names.
- Never force a patch when no update-surviving anchor exists; mark the target
  `INCONCLUSIVE` and report.
- Never copy real third-party app package names; use `com.example.app` only.

## References (load on demand)
- `references/update-and-reanchor.md` - step-by-step re-anchoring procedure.
- `references/release-and-signing.md` - release build signing and provenance.
