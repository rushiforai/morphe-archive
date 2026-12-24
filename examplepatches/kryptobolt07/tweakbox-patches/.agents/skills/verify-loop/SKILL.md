---
name: verify-loop
description: Spec-first build and verify loop for Tweakbox Morphe patches. Use when adding, fixing, updating (new app version), testing, verifying, or releasing patches, fingerprints, or extension code.
---

# Verify Loop

Follow the [repository rules](../../../AGENTS.md) and the [verification guide](../../../docs/guides/verify-loop.md).

1. **Startup:** `npm run brief <feature>` (pins, decompile status, TODO, spec, anchors, notes).
2. **Domain rules (load only what you touch):** `patches/AGENTS.md` (fingerprints/Smali), `extensions/AGENTS.md` (`.mpe`/ProGuard), `docs/guides/verify-loop.md` (L0–L3).
3. **Plan behaviour first:** for any user-facing change, write or update the spec's `## Interaction contract` with the [interaction-contract skill](../interaction-contract/SKILL.md) before editing code. Turn each reported surprise into a general rule plus a contract row.
   - Before a device run, trace every exposed option using the [functional coverage checklist](../interaction-contract/references/invariants.md#11-functional-coverage). Test real effects in fixtures and run the relevant test target. After changes to host-side controls, exercise each branch on device. Keep any gaps explicit.
4. **Fast inner loop (edit → build → validate):**
   - Inspect a single target method with `npm run apk:slice -- <pkg> <ver> <target>` (includes inline anchor and `DEAD_END` annotations).
   - Iterate strictly with `scripts/patch-apk.sh --quiet <apk>` (`--validate`, add `--install` + `adb logcat` for L3). For an opt-in patch append `-- -e "<Patch name>"`. Use `--no-build` for a default control of the same bundle.
   - Do **not** run `npm run check` between inner-loop edits.
5. **Commit gate (once L1–L3 pass):**
   - Update the feature spec (`docs/specs/<app>-<feature>.md`) and `docs/TODO.md` (plus `docs/apps/<app>/README.md` only if adding a new patch/app file).
   - Run `npm run verify` and, for app changes, `npm run verify:behavior`. Report any unrun level as **not verified (reason)**.
6. **Test, push or release:** follow [Release testing](../../../docs/guides/release-testing.md) without waiting to be told each step.
