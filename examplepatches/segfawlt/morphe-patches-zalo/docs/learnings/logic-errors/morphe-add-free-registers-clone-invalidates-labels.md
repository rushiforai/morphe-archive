---
title: Morphe addFreeRegisters Clones MutableMethod and Invalidates Pre-Captured Labels
category: logic-errors
module: patches/src/main/kotlin/io/github/segfawlt/zalo/patches/messages/BlockOfficialAccountsPatch.kt
tags: [morphe, bytecode, registers, external-label]
problem_type: logic-error
date: 2026-12-10
---

# Morphe addFreeRegisters Clones MutableMethod and Invalidates Pre-Captured Labels

## Problem

When adding free registers to a Zalo method in Morphe (`method.addFreeRegisters(n)`), capturing an `ExternalLabel` target `BuilderInstruction` (or instruction indices) before calling `addFreeRegisters` points into the discarded original `MutableMethodImplementation`, not the cloned method returned by `addFreeRegisters`.

## Symptoms

- In `app.morphe.patcher.util.BytecodeUtilsKt.addFreeRegisters`, `cloneMutable(..., additionalRegisters = n)` allocates a brand-new `MutableMethod` with cloned `BuilderInstruction` instances and prepends `added` register-shift `move` instructions at index `0`.
- An `ExternalLabel` built from `origMethod.getInstruction(idx)` before `addFreeRegisters` refers to an instruction node outside `clonedMethod.implementation`, causing invalid label resolution or missed shifts at DEX write time.
- Separately, in methods where `Y6` overwrites parameter `p1` immediately via `move-result-object` (`ConversationContextMenuView.W6`), saving `p1` requires inserting `move-object/from16` after the `added` prologue moves and adjusting post-call insertion offsets by `+ added`.

## What Didn't Work

Storing `dismissTarget` from `clickDispatchOrig` before calling `clickDispatchOrig.addFreeRegisters(1)` or assuming `origMethod` and `returnedMethod` share the same instruction object identity.

## Solution

Always unpack `(clonedMethod, added) = origMethod.addFreeRegisters(n)` first, compute original parameter/free registers using `origRegs = origMethod.implementation!!.registerCount`, and resolve all insertion indices (`added + idx`) and `ExternalLabel` target instructions directly from `clonedMethod`.

```kotlin
val origRegs = clickDispatchOrig.implementation!!.registerCount
val (r5Method, r5Added) = clickDispatchOrig.addFreeRegisters(1)
val freeReg = "v$origRegs"
val dismissTarget = (r5Method.getInstruction(r5Added + 3) as BuilderInstruction21t)
    .target.location.instruction!!
```

Also enforce explicit non-static and register-range/aliasing guards (`origRegs <= 15`, `listReg != thisReg`, non-wide parameters when addressing `pN` directly) so 4-bit `invoke-static` opcodes never silently exceed `v15` or alias live arguments.

## Why This Works

`cloneMutable` copies parameters upward by `n` slots and inserts `added` prologue moves at index `0` to copy arguments back into their original `v(origRegs - paramCount)..v(origRegs - 1)` registers, leaving `v(origRegs)..v(origRegs + n - 1)` free inside `clonedMethod`. Resolving instruction objects from `clonedMethod` guarantees `ExternalLabel` targets point to live nodes in the final instruction list, and offsetting indices by `added` preserves the register-restoring prologue.

## Prevention

Never hold `BuilderInstruction` references or raw indices across `addFreeRegisters(n)`; treat `(clonedMethod, added)` as the sole source of truth for instructions, labels, and insertion offsets. See also [Morphe Fingerprint Filters Enforce Exact Bytecode Order](./morphe-fingerprint-filter-order-and-messages-boxes.md).

## References

0
