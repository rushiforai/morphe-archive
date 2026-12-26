# CLAUDE.md

## Repository Layout
```
.opencode/agents/   # MorphePatcher (primary), apk-analyst, patch-coder
.opencode/skills/   # apk-analysis, morphe-patching, patch-maintenance
docs/               # Morphe Patcher API reference
tools/              # Stdlib-only Python pipeline helpers
cli.js              # Install / update / doctor for this workspace
```

## Rules
- **`main` only.** Never create or switch to a `dev` branch. When deploying/committing/pushing: run gates, commit on `main`, push `origin main` directly.
- **Verify Morphe APIs in `docs/` before coding.** Never rely on memory. Required docs:
  - `docs/4_apis.md` - patch APIs, `hexPatch` verification, ARSCLib manifest/resource edits
  - `docs/5_patcher_changes.md` - never use deprecated ReVanced or old Morphe APIs
  - `docs/3_structure_and_conventions.md` - Gradle setup, naming and folder layout
  - `docs/2_2_1_fingerprinting.md` - fingerprint DSL and `compatiblePackages`
- **Token Efficiency (Tool-First):**
  - Always run `python tools/*.py` scripts instead of raw `jadx`, `apktool`, or verbose `./gradlew` commands when a helper exists (`pipeline.py`, `auto_extract.py`, `fingerprints.py`, `verify.py`, `dexcheck.py`).
  - Never read entire decompiled files or full build logs into context; read only targeted line ranges (`rg -n`, `sed -n`, Read `offset`/`limit`) or compact script summaries.
  - Never dump raw bulk stdout/files when a `tools/` script can filter, summarize, or verify the result.
- **Per-checklist before commit:**
  - `python tools/verify.py --all` passes (includes clean `buildAndroid`, bundle/DEX and fingerprints)
  - `./gradlew test` passes (or a skipped smoke test is explained)
  - Commit message uses semantic format (`feat(<app>): ...`, `fix(<app>): ...`, `chore: ...`)
  - No generated files staged (`patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`, README block, `gradle.properties` version)
  - No `analysis/`, `workspace/`, `bin/`, `.env` or `*.apk` staged or tracked

## Verification Commands
```bash
python tools/pipeline.py doctor
python tools/verify.py --all
./gradlew test
node cli.js --doctor
```

## Agent Routing
| Task | Agent |
|---|---|
| Intake, dispatch, verification, commit | `MorphePatcher` |
| APK analysis and target hunting | `apk-analyst` |
| Write Morphe 2.9.0+ Kotlin patches | `patch-coder` |
