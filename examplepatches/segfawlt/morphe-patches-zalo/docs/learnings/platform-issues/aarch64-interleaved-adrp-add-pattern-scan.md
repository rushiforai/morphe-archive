---
title: Interleaved ADRP and ADD Break Consecutive AArch64 Scans
category: platform-issues
module: patches/src/main/kotlin/io/github/segfawlt/zalo/patches/integrity/NativeIntegrityBypassPatch.kt
tags: [aarch64, native, pattern-scan]
problem_type: bug-fix
date: 2026-12-02
---

# Interleaved ADRP and ADD Break Consecutive AArch64 Scans

## Problem

Scanning `lib/arm64-v8a/libnative_utils.so` for consecutive `ADRP` + `ADD` instructions loading `"java/lang/System\0"` returned zero matches on Zalo `26.11.02`.

## Symptoms

- Python prototype and scanner checking `offset` (`ADRP`) and `offset + 4` (`ADD`) printed `hits: []` despite `"java/lang/System\0"` existing at `0x1614f`.
- Disassembly (`llvm-objdump -d`) around `0x2ab60` showed:
  - `0x2ab78`: `adrp x1, 0x16000`
  - `0x2ab7c`: `mov x20, x0` (compiler-interleaved unrelated instruction)
  - `0x2ab80`: `add x1, x1, #0x14f`

## What Didn't Work

Assuming AArch64 compilers emit `ADRP xR, page` immediately adjacent to `ADD xR, xR, #imm12` misses valid xrefs whenever instruction scheduling places an independent `mov` between them.

## Solution

Scan a 1–4 instruction window (`delta in 1..4`) after each `ADRP` for `ADD Xd, Xn, #imm12` sharing the exact same register `rd == rn`, then walk backward up to 64 bytes (`4..64 step 4`) for the frame prologue `STP x29, x30, [sp, #-imm]!` (`(insn & 0xffc07fff) == 0xa9807bfd`). Assert uniqueness (`prologues.size == 1`) before overwriting `0x2ab60` with `RET` (`0xd65f03c0`).

## Why This Works

Instruction schedulers hide pipeline latency by placing unrelated register moves between `ADRP` and `ADD`, without altering register identity or relative page+offset math. Checking `delta in 1..4` preserves strict register equality while tolerating compiler scheduling across Zalo builds.

## Prevention

Never write consecutive-pair (`+4` byte) `ADRP`+`ADD` matchers for ELF64 binaries; always allow a bounded lookahead window verifying matching destination/source registers and uniqueness across the `.text` section.

## References

0
