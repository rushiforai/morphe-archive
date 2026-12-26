# AGENTS.md

Concise guide for coding agents working in `Kevz-ozz/Bettercord-Patches`.

## Repo Rules & Branch Safety

- **Never modify `main` or `dev`**, force-push, rewrite release tags, or publish releases without explicit user approval.
- Keep `main` on the latest stable release and `dev` on pre-release (read current versions from `gradle.properties`, never hardcode here). Promote `dev` → `main` via PR only; experimental builds belong in the private lab repo (`bettercord-patch-lab`).
- Keep `.github/FUNDING.yml` intact (`Kevz-ozz` / `kpatch`).
- Be transparent about what ran vs. what is unconfirmed on device. Never claim a patch is fixed from lint alone.

## Key Paths

- `patches/src/main/js/*.js` — modular JS patch sources (stitched into `patches/src/main/resources/bettercord/bootstrap.js`).
- `patches/src/main/kotlin/` — Morphe Kotlin bytecode, manifest, and resource patches.
- `extensions/` — Android Kotlin runtime extensions (diagnostics, media, image editor, etc.).
- `patches/src/main/resources/bettercord/i18n/` — localization packs (29 non-English languages + English fallbacks).
- `scripts/build.py` — stitches/builds/signs `.mpp` and regenerates `PATCHES.md`.
- `scripts/sync_release_meta.py` — verifies/syncs `README.md`, `PATCHES.md`, `patches-list.json`, and GitHub About metadata.
- `scripts/hbc/signature_audit.py` & `scripts/hbc/runtime_audit.cjs` — HBC98 contract, AST, Rules-of-Hooks, and Node UI render audits.
- `tests/` — regression hooks and UI lint checks.

## Critical Runtime Safety Rules

- **Metro / Hermes safety:** Never call raw `global.__r(...)`, `require(...)`, or read lazy module getters inside timers, early boot (~first 2s), or read-only probes (such as `phoenixBridge.probe`). Uninitialized IDs throw `unknownModuleError`. Prefer read-only initialized checks (`global.__c()`).
- **Record cloning:** Always use `cloneRecord(record, patch)` instead of `Object.assign({}, record)` or `{...record}` on Discord / Static Hermes records (avoids `undefined is not a function` React `ErrorBoundary` crashes).
- **Phoenix / no-`adb` diagnostics:** Persist compact Phoenix session snapshots to app `files/` so users can paste `--- Last Phoenix Session ---` straight from the in-app Troubleshooting report.
- **Keep hooks throw-isolated** and ensure turning a toggle off restores stock behavior without repatching.

## UI & Compatibility Constraints

- Support **320–600+ dp** phones, foldables, and fractional DPI without clipped headers or overlapping pills.
- Respect **0.85×–1.5×+ font scaling** with wrapping rows instead of fixed-height truncation.
- Support **Light, Dark, Darker, AMOLED, and Material You** themes (no hardcoded low-contrast colors).
- Keep tap targets **≥ 44–48 dp** and handle **Android 12–17** edge-to-edge / cutout insets cleanly.

## Required Verification

Use Node.js **24** (`.nvmrc`), Python **3.10+**, and Java **21**:

```bash
python3 scripts/build.py
python3 scripts/build.py --check-metadata
python3 scripts/hbc/signature_audit.py
node scripts/hbc/runtime_audit.cjs --built
```
