# KazeXor REA Known Limitations & Honest Boundaries

Generated: 2026-12-15 20:07 UTC

## 1. Selective Full-Source Decompilation vs Complete Bytecode Indexing
- All 19 apps have **100% complete DEX class, method, field, package dependency, and string pool indexing** stored in `rea/apps/<slug>/indexes/rea_index.sqlite`.
- Full Java `.java` decompilation and `.smali` disassembly are prioritized for **Application/Entry-Point classes, core app-package classes, and KazeXor patch-referenced classes** (up to 120 Java + 60 Smali per app) so 35-DEX applications (Facebook, CapCut, Instagram) complete reliably within 16 GB RAM without OOM.
- Any additional class can be decompiled on demand using `tools/rea-engine/ReaExtractor.java --targets <fqcn>`.

## 2. Obfuscation & Dynamic Dispatch
- Heavily obfuscated Meta/Google/ByteDance apps (`X.*`, `p.*`, `o.*`, R8/ProGuard minified names) require structural/behavioral fingerprint matching rather than class-name assumptions.
- Dynamic frameworks (React Native / Hermes bytecode in Locket Widget, Flutter/AOT or C++ JNI engines in CapCut/Waze/Netflix/Spotify) carry logic inside native `.so` or JS/Hermes bundles beyond DEX bytecode.

## 3. Decompilation Error Counts Recorded Per App

| App | Java Decompiled | Java Errors | Smali Disassembled | Smali Errors |
|---|---:|---:|---:|---:|
| 1.1.1.1 WARP | 120 | 0 | 60 | 0 |
| Booking | 120 | 0 | 60 | 0 |
| CapCut | 120 | 0 | 60 | 0 |
| Duolingo | 120 | 0 | 60 | 0 |
| Facebook | 120 | 0 | 60 | 0 |
| Facebook Lite | 57 | 0 | 57 | 0 |
| Google Maps | 120 | 0 | 60 | 0 |
| Google Photos | 120 | 0 | 60 | 0 |
| Instagram | 120 | 0 | 60 | 0 |
| Locket Widget | 34 | 0 | 34 | 0 |
| Messenger | 120 | 0 | 60 | 0 |
| Netflix | 120 | 0 | 60 | 0 |
| Reddit | 120 | 0 | 60 | 0 |
| SoundCloud | 120 | 0 | 60 | 0 |
| Spotify | 120 | 0 | 60 | 0 |
| Threads | 120 | 0 | 60 | 0 |
| Tinder | 120 | 0 | 60 | 0 |
| Waze | 120 | 0 | 60 | 0 |
| Zalo | 120 | 0 | 60 | 0 |

## 4. Runtime vs Static Verification
- Static REA confirms symbol/resource presence in stock APKs. It does **not** replace physical non-root Android device testing.
- No proprietary APKs, decompiled host source code, or signing keys are committed to public GitHub.
