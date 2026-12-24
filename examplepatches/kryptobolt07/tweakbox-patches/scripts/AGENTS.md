# Tooling & CLI Rules (`scripts/`)

Loaded when editing Node.js scripts under `scripts/` or tests under `tests/tooling/`.

## Responsibilities

Apply the [repository responsibility rule](../AGENTS.md#responsibilities-across-the-repository) to scripts and tests. Keep CLI parsing and output close to the command. Extract independently testable parsing, policy or external operations when they change separately. Group tests around the behaviour they verify.

## Constraints

- **Zero external dependencies:** Use Node.js built-ins (`node:fs`, `node:path`, `node:child_process`, `node:url`, `node:test`, `node:assert/strict`) only. Never add runtime or dev npm dependencies to `package.json`.
- **ESM + JSDoc types:** All `.mjs` scripts start with `// @ts-check` (and `#!/usr/bin/env node` for CLI entrypoints) and support `--root <dir>` where applicable so `tests/tooling/*.test.mjs` can test them against isolated temp fixtures.
- **Token-efficient output:** CLIs default to compact, scannable plain text (`<30 lines` for `brief.mjs`, `path:line` for `docs-find.mjs`) with optional `--json` for scripting.

## Script Map

- `scripts/file-sizes.mjs` — full size inventory and advisory growth against HEAD. Keep growth separate from correctness checks.
- `scripts/check-spec-tables.mjs` — validates execution plans, contracts and dead ends.

- `scripts/brief.mjs` (`npm run brief [feature]`) — single-call <30-line startup brief.
- `scripts/apk-slice.mjs` (`npm run apk:slice`) — slices one method + callers/callees from local `analysis/` with inline `anchors.mjs` and `local-note.mjs` (`DEAD_END`) annotations.
- `scripts/anchors-lib.mjs` / `scripts/anchors.mjs` (`npm run anchors`, `npm run anchors:check`) — parses Kotlin fingerprints/hooks and verifies anchor counts against local decompiles.
- `scripts/docs-lib.mjs` / `scripts/docs-index.mjs` (`npm run docs:index`) — 5-bucket doc model, README indexes, hub `parts` tables, and spec Kotlin `code-ref` sync.
- `scripts/docs-find.mjs` (`npm run docs:find`) — sub-document search, `--stale` freshness audit, `--notes` pointer resolver.
- `scripts/local-note.mjs` (`npm run analysis:note`) — scaffolds git-ignored `analysis/<pkg>/<ver>/notes/<topic>.md`.
- `scripts/check-repo-health.mjs` (`npm run check`) — commit-time / CI L0 validator. Keep advisory checks in `scripts/review-boundaries.mjs`. Review prompts never fail strict mode.
- `scripts/check-sources.mjs` (`npm run check:sources`) — patches with other patch sources in every order, using temporary downloads that it deletes.
- `scripts/verify-classes.sh` — has Android's compiler verify every class of a patched APK on a rooted emulator, which catches `VerifyError` crashes before a screen is opened.
- `scripts/device-ui.mjs` — reads or taps the connected device's screen as text.
- `scripts/decompile.sh` / `scripts/patch-apk.sh` — APK unpack and inner-loop build/patch/validate helpers.

## Disk retention

`patch-apk.sh` keeps the **3 newest run directories** per source APK (`artifacts/patched/<name>/`) and deletes the rest on successful exit. Each run holds ~85 MB (the patched APK), so the cap is ~255 MB per source APK. Override with `PATCH_KEEP=<n>` (e.g. `PATCH_KEEP=1` during CI, `PATCH_KEEP=0` to disable).

The AVD image at `/opt/dev/android-home/avd/tweakbox-api35.avd/` is not managed by this script. Its `userdata-qemu.img.qcow2` grows to ~8 GB from accumulated app data; wipe it manually with `adb emu avd snapshot delete default_boot && avdmanager delete avd -n tweakbox-api35` and recreate when you want a clean slate.

## Verification

After changing any script, run `npm run test:tooling && npm run check:strict`.
