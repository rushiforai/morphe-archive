# 0004. Pin Reddit to Morphe's newest Reddit target and test on the APKMirror APKM

- **Status:** `accepted`
- **Date:** `2026-12-09`
- **Scope:** `reddit`
- **Summary:** Reddit patches pin exactly the versions they were validated on, choosing them from Morphe's own Reddit targets (starting with 2026.49.0) so that both bundles can be applied in one run.
- **Related:** [Reddit dossier](../apps/reddit/README.md), [journal 2026-12-09](../journal/2026-12-09-reddit-preparation-and-chat-stack.md)

## Context

Users apply Morphe's own Reddit patches alongside ours. If our pins differ from Morphe's, a user cannot run both bundles on the same APK. Morphe's Reddit `Compatibility` uses the APKMirror APKM, Reddit's signing certificate, and targets `2026.49.0`, `2026.48.0` and `2026.47.0` (experimental), plus older stable versions.

## Options

### A. Track the newest Reddit release independently

**Cons:** often incompatible with Morphe's bundle, and too much re-validation.

### B. Follow Morphe's newest Reddit target

Validate ours on it and add older Morphe targets only when someone tests them.

## Decision

**B.** Start with `2026.49.0` (version code `2649050`, APKM, minimum SDK 32), using Morphe's signature pin and app icon colour. When Morphe adds a newer Reddit target, re-run L2 on it before adding the pin. Every pinned version must appear in the spec's verification record (`npm run check` → `spec-targets`).

## Consequences

- Each app update means: decompile, check anchors, `--validate`, record the result in a journal entry, and pin.
- The APKMirror universal and arm64 bundles have identical code, so fingerprint research is shared across them. The universal bundle feeds the x86_64 emulator, and arm64 is for phones.

## Revisit when

Morphe drops Reddit, or users ask for a version Morphe does not target.
