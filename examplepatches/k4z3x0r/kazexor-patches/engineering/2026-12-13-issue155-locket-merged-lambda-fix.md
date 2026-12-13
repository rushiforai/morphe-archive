# 2026-12-13 — Issue #155 Locket 2.2.3 Feed Swipe Crash Fix & Issue Triage (#150, #156)

## Root Cause (#155 — Locket 2.2.3 Immediate Crash on Swipe from Camera to Friends Feed)
- In Locket Native `2.2.3 (671)`, R8 merges Kotlin `Function1` lambdas into shared `switch (this.a)` dispatchers:
  - `ig6.invoke(Object)` merges 29 lambdas including Room SQLite `SELECT moment FROM history_actions WHERE kind = 'delete'` (`case 15`, `case 16`) alongside Compose `AnimatedContent` transitionSpec (`case 27`, returning `n33`/`ContentTransform`), `Long` (`case 1`), `String` (`case 2/6/13`), and `Unit` lambdas. Furthermore, D8 hoists the shared SQL `const-string` BEFORE `packed-switch`.
  - `mo1.invoke(Object)` merges 15+ lambdas including Room SQLite `SELECT EXISTS(SELECT 1 FROM history_actions WHERE kind = 'delete' AND moment = ?)` (`case 5`) alongside `group_messages`, `group_commands`, `Preference`, and Compose Semantics lambdas.
- `KeepDeletedLocketsPatch.kt` previously called `guardObjectReturnStaticOrEmptyList(...)` at instruction index `0` of both methods (before `switch (this.a)`), forcing ALL sibling cases in `ig6` to return `Collections.emptyList()` and ALL sibling cases in `mo1` to return `Boolean.FALSE` whenever `KEEP_DELETED_LOCKETS` was active — causing an immediate `ClassCastException` upon swiping from Camera into the History feed.
- Additionally, `LocketPatchesLogger.getRecentRedactedExcerpt(int)` only read the in-memory `RING` of the newly relaunched process rather than `readPersistentLog()`, omitting prior-session uncaught crash stack traces from in-app bug reports.

## Changes Implemented
- `patches/src/main/kotlin/app/zaxor/patches/locket/shared/DexHookEngine.kt`: Added `guardObjectReturnAtStringMatch(featureId, needle, staticFieldDescriptor)` handling both inline `const-string` cases (`mo1` case 5) and D8/R8-hoisted pre-switch `const-string` cases (`ig6` cases 15 & 16) by guarding each post-switch `(Ljava/lang/String;)` call site and reloading `const-string` on the fallthrough path.
- `patches/src/main/kotlin/app/zaxor/patches/locket/history/KeepDeletedLocketsPatch.kt`: Switched both `history_actions` Room hooks from index-0 `guardObjectReturnStaticOrEmptyList` to `guardObjectReturnAtStringMatch`.
- `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesLogger.java`: Updated `getRecentRedactedExcerpt(int)` to prefer `readPersistentLog()` (falling back to `RING`) so post-crash bug reports preserve the previous session's uncaught crash trace.
- `patches/src/test/kotlin/app/zaxor/patches/locket/history/KeepDeletedLocketsPatchTest.kt`: Added 2 regression tests covering both inline and D8-hoisted `packed-switch` merged lambdas.

## Verification
- `:patches:test --tests "app.zaxor.patches.locket.history.KeepDeletedLocketsPatchTest"` — **PASS** (2/2)
- `:patches:test --tests "app.zaxor.patches.locket.shared.ExtensionSyncTest"` & `:extensions:locket:test` & `:patches:checkAndroidApi` — **PASS**
- `python scripts/provenance_attribution_gate.py --strict` — **PASS** (`errors=0, warnings=0`)
- `python scripts/bytecode_safety_gate.py` — **PASS** (`HIGH=0, MEDIUM=0, LOW=0`)
- Real APK patching via Morphe CLI (`morphe-desktop-2.6.3-all.jar`) on stock `com.locket.Locket 2.2.3 (671)` + `jadx` decompilation verification of `ig6.invoke` and `mo1.invoke` — **PASS** (`switch (this.a)` untouched; guards placed strictly inside `ig6` cases 15 & 16 and `mo1` case 5).
- Real-device swipe test on Android 17 (Samsung SM-A556E) — `REAL_DEVICE_TEST_REQUIRED` (awaiting reporter confirmation on next `dev` pre-release).
