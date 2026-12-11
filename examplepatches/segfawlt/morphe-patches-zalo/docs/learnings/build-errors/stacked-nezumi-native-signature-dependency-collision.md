---
title: Stacked Nezumi Builds Run NativeSignaturePatch via dependsOn Under Exclusive Mode
category: build-errors
module: patches/src/main/kotlin/io/github/segfawlt/zalo/patches/integrity/NativeIntegrityBypassPatch.kt
tags: [morphe, nezumi, companion-mode, native]
problem_type: build-error
date: 2026-12-10
---

# Stacked Nezumi Builds Run NativeSignaturePatch via dependsOn Under Exclusive Mode

## Problem

Running Morphe CLI in `--exclusive` companion mode with both `patches-1.2.0.mpp` and `nezumi-patches-1.10.0.mpp` caused `Bypass native signature check` to fail with `Expected 1 native signer failure pattern, found 0`, even though `Bypass native signature check` succeeded standalone on `26.11.01` and `Native signature fix` was omitted from `-e`.

## Symptoms

- Morphe CLI logged `Skipping disabled: Native signature fix (default)` under `--exclusive`, yet failed later in `NativeIntegrityBypassPatch.findSignerFailureOffset`:
  `Patch "Bypass native signature check" failed: Expected 1 native signer failure pattern, found 0`
- Byte-diffing `lib/arm64-v8a/libnative_utils.so` against stock `26.11.01` showed `0x2a3f4..0x2a3f7` was already patched from `MOV W0, WZR` (`0x2a1f03e0`) to `MOV W0, #1` (`0x52800020`), while the System.exit helper offset `0x2ab60` remained unpatched in previous stacked builds.

## What Didn't Work

Omitting `-e "Native signature fix"` from the Nezumi bundle argument list under `--exclusive`, assuming Morphe would skip Nezumi's native patch completely.

## Solution

When building stacked `26.11.01` companion APKs alongside `nezumi-patches-1.10.0.mpp`, disable or omit `Bypass native signature check` from our bundle and explicitly keep Nezumi's `Native signature fix`:

```bash
java -jar morphe-desktop-2.6.3-all.jar patch --exclusive --unsigned \
  -p patches-1.2.0.mpp -e "Remove ads and telemetry" ... \
  -p nezumi-patches-1.10.0.mpp ... -e "Native signature fix" ... \
  <stock-26.11.01.apkm>
```

With that pairing, all `24/24` patches (`9` local + `15` Nezumi) apply cleanly in `5.1s` and pass `zipalign -c -p 4`.

## Why This Works

All feature patches inside `nezumi-patches-1.10.0.mpp` declare `dependsOn(nativeSignaturePatch)` (`NativeSignaturePatchKt`). Morphe automatically executes declared dependencies ahead of dependents even when `--exclusive` skips their top-level selection, rewriting `libnative_utils.so` at `0x2a3f4` before `Bypass native signature check` scans for `MOV_W0_WZR`. Keeping standalone builds on our `Bypass native signature check` preserves both the `0x2a3f4` signer patch and `0x2ab60` `System.exit` guard, while letting Nezumi's dependency satisfy `0x2a3f4` in companion builds avoids the double-patch scan collision.

## Prevention

Never enable both `Bypass native signature check` and Nezumi feature patches in the same Morphe CLI invocation; treat native signature bypass as mutually exclusive in stacked builds.

## References

0
