---
name: patch-docs
description: Use when writing or updating docs/<app>/ notes for a Morphe patch. Defines the tracked documentation pattern for recording decompiled anchors, fingerprint selectors, dead ends, and per-version static/packaging/runtime verification so future upstream app updates can be checked without redoing the investigation.
---

# Patch documentation (`docs/`)

Tracked notes under `docs/<app>/` are part of the patch. They let a future version bump start from known anchors instead of repeating the decompilation. Decompiled trees and APKs stay in `tmp/` and out of git; commit only concise notes and small anchor excerpts.

## Layout

```text
docs/
  README.md              # index of apps and doc conventions
  <app>/
    README.md            # app identity, targets, patch summary, verification matrix
    <area>.md            # optional per-surface anchor maps (for large apps)
```

Use the app name from `Constants.kt` lowercase for the directory, for example `docs/pocketpal/README.md`.

## What to record

For the app:

- Package name, APK file type, supported `Constants.kt` targets, and where the tested APK came from.
- A verification matrix with one row per tested version and separate `static` / `packaging` / `runtime` columns. Leave unknown cells explicitly unverified.
- Patch list with patch name, source file, and target artifact (dex class/method, resource, Hermes function, native library).

For each gate or patch:

- **Anchor:** exact class/method/proto or Hermes function name, stable strings, resource IDs/names, framework calls, and fingerprint filters. Explain why the selector should survive an app update.
- **Observed behavior:** what the original code does, including inputs and edge cases.
- **Patch effect:** what the patch changes (forced return, literal replacement, injected call, resource edit).
- **Drift symptoms:** what a failure looks like (fingerprint resolves zero/multiple times, Hermes function missing, format version mismatch). The patch itself must throw a clear error in those cases.
- **Dead ends:** candidates checked and rejected, with the reason, so they are not retried.
- **Re-verification commands:** short commands to extract/decompile the new APK, check the anchors, build, apply, and inspect the output.

Do not record unstable absolute offsets as selectors. If an offset or index is useful as evidence for one version, label it as observed on that version and keep the patch independent of it.

## Template

```markdown
# App Name

- Package: `com.example.app`
- APK type: APK / APKM / XAPK
- Source tested: <where the APK came from>
- Supported targets (`Constants.kt`): `1.2.3`

## Patches

| Patch | Source | Target | Summary |
|---|---|---|---|
| Unlock Premium | `.../FreePlusPatch.kt` | `com.example.Gate.isPremium()` | Forces the gate true |

## Anchors

### `isPremium` gate

- Class/method: `com.example.Gate.isPremium()Z`
- Fingerprint file: `patches/.../Fingerprints.kt`
- Selectors: `string("is_premium")`, `returnType("Z")`
- Observed original behavior: reads prefs flag and returns false when unset.
- Patch effect: replace body with `const/4 v0, 0x1; return v0`.
- Why stable: plain Java method, keyed by a stable prefs string.
- Drift symptoms: zero matches / `PatchException`.
- Dead ends: `...` (reason).
- Re-verify: extract dex, run `jadx`/`apktool`, confirm method and string, apply patch, re-disassemble.

## Verification matrix

| Version | Static | Packaging | Runtime | Notes |
|---|---|---|---|---|
| `1.2.3` | pass | unverified | unverified | Fingerprints resolve once; bundle builds. |
```

## Rules

- Update the app's doc in the same change as the patch or compatibility bump.
- Never claim runtime success without a device observation. Use only the labels `static`, `packaging`, and `runtime` from `AGENTS.md`.
- Keep notes concise; do not paste whole decompiled classes or APKs into git.
- Use `app-bump` when supporting a new upstream version, and re-check every listed anchor against the new APK.
