# Tweakbox Patches

Third-party patch source for Morphe (never use "Morphe" in project branding). Follow the user's current instructions first.

## Invariants

- **No vendor code or secrets in Git:** Never commit APKs, decompiled sources, smali, obfuscated names, `.mpp` bundles, `morphe-signing.key`, or tokens. Raw RE goes only in git-ignored `analysis/` and `artifacts/`.
- **Git & releases:** Inspect status and stage explicit paths. Keep exploratory changes on `poc/<slug>` until the spec and plan are agreed. Patch work goes to `dev`. Safe docs/tooling changes may go to `main`. Get authorization before pushing (except to `dev` under [Release testing](docs/guides/release-testing.md)), rewriting history or discarding work. Promote with `git switch main && git merge --no-ff dev`. Commits: `feat:`, `fix:`, `chore:`. Never edit generated release files (`patches-*.json`, `PATCHES.md`, `CHANGELOG.md`, README `PATCHES_START..END`).
- **Device testing:** User's emulator/device only, read-only (no credentials, CAPTCHAs, posting, or account changes).
- **Behaviour before code:** For any user-facing change, write the spec's `## Interaction contract` first, then check it on the device. A reported surprise means a rule was missing: add a general rule and a checked contract row, not just a fix.
- **Controls must work end to end.** For each exposed choice trace creation, binding, action, state, request or local operation, rendered result and reset. Include host defaults, restored state and omitted or unsupported backend options. Test the actual effect with distinguishing inputs, including a negative control. Never count compilation, a visible button or an accepted request alone as verification. See the [control checklist](.agents/skills/interaction-contract/references/invariants.md#11-functional-coverage).
- **Session wrap-up:** Update the feature spec (`docs/specs/<app>-<feature>.md`) and `docs/TODO.md`, then run `npm run verify`. If an approach was rejected, record it in the spec's `## Dead ends` (dossier `## Pitfalls` for app-level) with `@v<version>`.

## Responsibilities across the repository

Keep each file focused on one job, including patch hooks, extensions, tools, build scripts, tests, documentation and skills. Before adding a behaviour, ask what owns the state, what can be tested separately and what changes for a different reason. Extract independent work behind a small interface. Keep closely related helpers together. There is no line cap. Review optional `file-growth`, `code-focus` and `doc-budget` prompts during verification. See [review guidance](docs/README.md#review-prompts).

## Loops

- **Start:** `npm run brief [feature]` (<30-line status brief).
- **Inner loop:** `scripts/patch-apk.sh --quiet <apk>` (+ `npm run apk:slice`). Skip `npm run check` between edits.
- **Commit gate:** `npm run verify` regenerates documentation, runs strict checks and tests the tooling. For app changes run `npm run verify:behavior` as well.

## Routing

Use [.agents/skills](.agents/skills) for shared workflows. Read the relevant `SKILL.md` directly if your tool does not discover it. Keep harness-specific entry points as pointers. The nearest domain instructions below refine the repository rules.

| Need | Path |
|---|---|
| Patch & fingerprint rules | `patches/AGENTS.md` |
| Extension `.mpe` & ProGuard rules | `extensions/AGENTS.md` |
| Node tooling & CLI scripts | `scripts/AGENTS.md` |
| App RE dossier & status table | `docs/apps/<app>/README.md` |
| Feature brief → living spec | `docs/specs/README.md` |
| Active backlog | `docs/TODO.md` |
| Architecture decisions (ADRs) | `docs/decisions/README.md` |
| Port an app version | [Port an app](.agents/skills/port-app/SKILL.md) |
| Test, push and release (standard procedure) | [Release testing](docs/guides/release-testing.md) |
| Build & verify workflow | [Verify loop](.agents/skills/verify-loop/SKILL.md) · [Full guide](docs/guides/verify-loop.md) |
| Plan UI behaviour before coding | [Interaction contract](.agents/skills/interaction-contract/SKILL.md) |
| Spec a Reddit Tweaks feature | [Reddit feature spec](.agents/skills/reddit-feature-spec/SKILL.md) |
| RE, toolchain & release guides | `docs/guides/{reverse-engineering,development,release-process}.md` |
