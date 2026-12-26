# AGENTS.md

## Repository Layout
```
.opencode/
  agents/    # MorphePatcher (primary), apk-analyst, patch-coder
  skills/    # apk-analysis, morphe-patching, patch-maintenance (+ references/)
docs/        # Morphe Patcher API reference
tools/       # Stdlib-only Python pipeline helpers
cli.js       # Install / update / doctor for this workspace
AGENTS.md, CLAUDE.md, GEMINI.md
```

## Git Workflow Rule
**Strict `main`-only workflow for target patch repositories.** All work happens on `main`. Never create, switch to, merge from, or push a `dev` branch. When deployment/commit/push is requested, run the gates, commit on `main`, and push directly to `origin main`. Never substitute a `dev` branch or PR.

## Verify Morphe APIs
**Always verify Morphe APIs in `docs/` before writing code.** Never invent or rely on memory.
- `docs/4_apis.md` - bytecode/resource APIs, `resourceXml`, manifest and ARSCLib edits.
- `docs/5_patcher_changes.md` - version-specific API changes and deprecated APIs.
- `docs/2_2_1_fingerprinting.md` - fingerprint DSL and `compatiblePackages`.
- `docs/3_structure_and_conventions.md` - patch structure, naming and conventions.

## Token Efficiency (Tool-First)
- Always run `python tools/*.py` helpers instead of raw `jadx`, `apktool`, or verbose `./gradlew` commands when a helper exists.
  - Start with `python tools/pipeline.py doctor|decompile|dexcheck|update-app|auto-extract|loop ...`.
  - Use `python tools/auto_extract.py ...`, `python tools/fingerprints.py ...`, and `python tools/verify.py ...` for focused work.
- Never read entire decompiled files or full build logs into context; read only targeted line ranges (`rg -n`, `sed -n`, Read `offset`/`limit`) or compact script summaries.
- Never dump raw bulk stdout/files when a `tools/` script can filter, summarize, or verify the result.

## Verification Commands
```bash
python tools/pipeline.py doctor
python tools/verify.py --all
./gradlew test
node cli.js --doctor
```
- `verify.py --all` is the preferred compact build/android/bundle/fingerprint gate.
- `./gradlew test` is the mandatory Kotlin smoke-test gate.
- `buildAndroid` runs `checkAndroidApi`, which rejects JDK APIs missing on Android API 26.
- `--doctor` checks Node, Java/JDK, `bin/morphe-cli.jar`, `jadx`, `apktool`, `adb` and `python`.

## Agents
- `MorphePatcher` (primary): intake, dispatch, verification, commit.
- `apk-analyst` (subagent): recon, decompilation, target hunting -> `workspace/<app>/targets.md`.
- `patch-coder` (subagent): reads `targets.md` + `docs/`, writes patches/tests, runs Gradle gates.
