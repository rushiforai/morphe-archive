# Insights contributor guidance

Scope: the Git-tracked research dataset under `insights/`. Read [README.md](README.md), [methodology.md](methodology.md), [architecture.md](architecture.md), the [schema contract](schema/README.md), and the relevant [ADRs](adr/) before changing research. The architecture and ADRs describe adopted implementation policy, not maintainer approval or an implemented publication gate.

- Keep registry inventory, original-app observations, patch coverage, and verification separate. Cite immutable evidence; do not infer absence from silence, behavior from an SDK name, or mitigation from patch application. Documentation-only records are not artifact verification.
- Preserve exact package and version identity, unresolved nulls, provenance, and full historical records. Allocate new IDs without reuse. Correct by appending; coverage's set-once `supersededBy` link is the sole record-mutation exception and must accompany its successor. Pending or rejected successors do not hide accepted predecessors.
- Use the schema and shared types, `canonicalJson` for storage, and the applicable fingerprint rules. Sort arrays as specified before serialization. Writers must validate before an atomic temporary-file-and-rename write, reject unsafe paths and collisions, and never silently remove existing records. Do not hand-edit generated `patches-list.json`.
- Registry lookup is lowercase-trimmed exact matching in typed namespaces, never fuzzy merging. Keep Firebase Analytics (including Android App Measurement), Firebase Performance, and Crashlytics separate; first-party classification is specific to the app observation.
- Do not put proprietary artifacts, extracted code, raw dumps, secrets, personal identifiers, private paths or bypass instructions in Git or public output. Apply the redaction and public-field policy in [methodology.md](methodology.md) and ADR-0006; a digest does not sanitize evidence.
- `validateDocument` validates one parsed document, not external facts, all dataset joins, historical changes, or publication. Do not describe its success as artifact verification or release acceptance. Future required CI and publication checks must be deterministic, offline and model-free; do not claim they exist before implementation.
- Keep source and claim acceptance independent and explicit. Do not manufacture release bindings, reviewers, observations, migrations, or verification results. Do not publish or deploy as part of research changes.
- Keep historical discovery deterministic and model-free: read local Git objects through the read-only helper, never execute historical scripts or source, and make no network or AI calls. Fetching refs is an explicit operator action outside the command; do not make discovery fetch, and do not hide shallow or incomplete history.
- Preserve unresolved discovery items with their exact diagnostic code, reason and evidence citation. Unparseable metadata or an unresolved constant reference stays unresolved (`apps: null` or a null package name/version) with a diagnostic; never guess a package, version, version code, variant or interval, and never drop the item.
- Do not infer support from silence. A version absent from one snapshot was not necessarily removed, and a later reappearance is a reintroduced interval, not continuous support. Deduplicate equivalent metadata blobs across backmerges and release commits while keeping support intervals and channel provenance.
- Keep chronology, semantic version order and APK release dates distinct. `commitIndex` and commit time are repository chronology, not semver order and not evidence of when an APK was released or acquired; `predecessor` follows commit order.
- `insights/historical/backfill-manifest.json` is a generated deterministic export with committed source references, not a research document or a `contract.schema.json` document kind. Regenerate it from discovery output; never hand-edit it. Discovery and planning do not authenticate provenance, establish release bindings, accept records or authorize publication.

## Agent workflow

Read the cited schema, methodology, architecture, and ADRs before editing, then:

1. **Discover stale work first.** Run `bun run insights:discover --write` to regenerate the historical manifest, then `bun run insights:plan` to list missing, stale, and unresolved targets. Do not begin a version update without checking what already exists.
2. **Collect exact pinned evidence.** Use `apk-lab insights scan` for candidate findings and `apk-lab insights evidence` / `apk-lab insights verify` for a target-scoped document. Record package, version name/code, variant, digests, catalog identity, scope, and limitations; an unresolved identity stays unresolved.
3. **Update version-specific observations and coverage.** Append new observations and coverage; correct by appending successors. Never edit, copy, or carry forward an accepted historical record without an independently accepted, source-bound no-impact rationale.
4. **Run the actual checks.** `bun run insights:check` (and `insights:status` when inspecting state). Report every diagnostic and uncertainty; never narrow a check or convert a blocking error into a warning to make a change pass.
5. **Retain history.** Do not delete records, rewrite old evidence, reuse another version's artifact, or hand-edit the generated manifest.

A **no-impact review** is a reviewed determination that a specific unrelated change does not alter a record's evidence or defined source closure. It is not permission to skip research for a target, version, variant, or coverage change, and it is never self-approved or inferred from matching hashes across different revisions.

The review engine is bounded and proposal-only. Run it from the repository root:

```bash
bun tools/insights-review/src/cli.ts discover
bun tools/insights-review/src/cli.ts plan --dry-run
bun tools/insights-review/src/cli.ts run --app <package>   # or --pending (gated)
bun tools/insights-review/src/cli.ts backfill --mode plan
bun tools/insights-review/src/cli.ts benchmark --config <path> --mode smoke --out <dir>
```

Workers and subagents are read-only over evidence; output is a proposed document, not accepted research. `apply` writes allowlisted paths in an isolated worktree, and `publish --draft` writes a non-publishable draft. Publication requires explicit operator action after independent review; no agent, command, or PR may claim it is automatic. Artifact evidence is read only from the configured `artifacts.evidencePath`; raw artifacts never enter Git.

See `../tools/insights-review/AGENTS.md` for the review-engine ownership map and disabled provider path.
