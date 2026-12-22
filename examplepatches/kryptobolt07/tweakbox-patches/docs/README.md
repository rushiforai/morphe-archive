# Docs Knowledge Base

Minimal, 5-bucket knowledge base built for **progressive disclosure** and **two-file session wrap-ups** ([ADR 0007](decisions/0007-five-doc-buckets-nested-agents-and-fast-inner-loop.md)). Start every session with `npm run brief [feature]` instead of reading multiple files by hand.

## The 5 Buckets

| Bucket | Path | Role | Lifecycle |
|---|---|---|---|
| **Specs** | `docs/specs/<app>-<feature>.md` (or `<app>-<feature>/README.md` + `Parent:` parts) | Starts as a 5-line `brief` and grows into the code-synced patch + `.mpe` spec | Living. `brief` → `proposed` → `in-progress` → `shipped` (or `retired`) |
| **App dossiers** | `docs/apps/<app>/README.md` (+ optional `<topic>.md` parts) | App-level RE facts, obfuscation pitfalls, and the single feature/patch source table | Living hub. Split independently useful topics via `Parent:` |
| **Backlog** | `docs/TODO.md` | The only active backlog and "what's next" checklist (`T-NNN`) | Rolling, review at 120 lines |
| **Decisions (ADRs)** | `docs/decisions/NNNN-<slug>.md` | Permanent architectural and repo decisions | Write once; supersede via a new ADR |
| **Journal (optional)** | `docs/journal/YYYY-MM-DD-<slug>.md` | Scratchpad for messy multi-session RE; distill durable facts into the spec/dossier | Append-only; bidirectional `Corrects:` / `Corrected by:` |

**Two-file wrap-up:** At the end of a feature session, update only `docs/specs/<app>-<feature>.md` and `docs/TODO.md` (plus `docs/apps/<app>/README.md` only when adding new patch/extension source paths).

**Conditional spec sections:** Feature-specific dead ends live in the spec's `## Dead ends` (tagged `@v<version>`); app-wide dead ends live in the dossier's `## Pitfalls`. Features with 3+ steps add an `## Execution plan` table in the spec (single owner of step status; `TODO.md` stays one line per feature). Both sections are conditional—omit them when not needed, never leave empty placeholders ([ADR 0008](decisions/0008-conditional-guardrails-and-single-owners.md)).

## Code Sync, Freshness & Traceability

- **Code-first specs:** Kotlin (`Fingerprints.kt`, `*Patch.kt`) owns all anchors and extension bridge calls. `npm run docs:index` updates `<!-- code-ref:start -->` blocks in specs; `npm run check` (`spec-code-sync`) catches drift. Export JSON on demand with `npm run anchors -- --json`.
- **Freshness & evidence:** Tag version-sensitive facts with `@v<version>` (and `- **Verified:** \`<version>\``) so `npm run docs:find -- --stale` lists what needs re-checking on a pin bump. Point back to local decompile notes with `[note:<topic>]` (`analysis/<pkg>/<ver>/notes/<topic>.md`).
- **No vendor code in Git ([ADR 0002](decisions/0002-sanitized-research-in-git.md)):** Never commit decompiled Java/Kotlin, smali, smali member refs, obfuscated identifiers, or `jadx/`/`apktool/` paths.

## Review prompts

Run `npm run audit:sizes` for the 25 longest Git-visible text files, including new work. Use `npm run --silent audit:sizes -- --json` for all paths, line counts and bytes, including generated files.

`file-growth` advises on source, tests, scripts, XML and workflows growing against HEAD at 500 lines or 32 KiB. Staged and unstaged edits count together. New files count too. The prompt appears in checks, tooling tests and `verify:behavior`. No Git baseline means no growth prompt. Review distinct responsibilities and keep cohesive files intact when a split would only add indirection. No waiver is required.

`npm run check` and `npm run verify` display review prompts separately from blocking checks. [ADR 0011](decisions/0011-review-responsibilities-and-document-size.md) explains the policy.

- `doc-budget` flags authored content above 12 KB for specs, dossiers and their parts, 8 KB for journals and 6 KB for ADRs. Generated parts and Kotlin reference tables do not count. Review the backlog above 120 lines.
- Split when a topic has its own audience or update cycle. Keep related evidence together, including any detail needed to reproduce a check. Use [a child part](templates/doc-part.md) and run `npm run docs:index` after a split.
- `code-focus` points to a file and line where responsibilities might change independently. The [repository rule](../AGENTS.md#responsibilities-across-the-repository) applies to all work. Automated hints cover first-party Java, Kotlin, Gradle Kotlin DSL, JavaScript and shell, including tests. See [extension examples](guides/patch-conventions.md#extension-responsibilities) and [tooling examples](../scripts/AGENTS.md#responsibilities).
- Review what owns the state and what can change independently. The checker recognizes selected operations and UI declarations. It can miss unrelated logic or flag components that belong together.

## Shared agent workflows

Start with [AGENTS.md](../AGENTS.md). Edit [shared skills](../.agents/skills) once. [Claude instructions](../CLAUDE.md) point to the same files. A relative symlink preserves the Claude skills path. On a checkout without working symlinks, follow the direct links in the instructions. See [ADR 0012](decisions/0012-shared-agent-workflows-and-review-scope.md).

## Commands

- **Startup:** `npm run brief [feature]` (<30 lines: pins, decompile status, TODO, spec, anchors, notes)
- **Search / stale / notes:** `npm run docs:find -- <query> [--local|--stale|--notes]`
- **Surgical APK slice:** `npm run apk:slice -- <pkg> <ver> <Class#method|anchor>` (single method + callers/callees + inline anchor/`DEAD_END` annotations)
- **Anchor export / verify:** `npm run anchors -- --json` · `npm run anchors:check -- <pkg> <ver> [--compare <old>]`
- **Commit gate:** `npm run verify` runs `docs:index`, `check:strict` and `test:tooling` in order. CI checks the committed files without regenerating them.

## Templates

`docs/templates/`: [spec.md](templates/spec.md), [doc-part.md](templates/doc-part.md), [app-dossier.md](templates/app-dossier.md), [decision.md](templates/decision.md), [journal.md](templates/journal.md).
