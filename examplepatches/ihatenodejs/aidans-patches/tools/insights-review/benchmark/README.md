# Benchmark ground truth

This directory holds the documentary answer set for the three fixed benchmark
cases defined in `src/benchmark.ts`:

- `adobe-reader-documentation`
- `sidelineswap-transition`
- `fizz-multi-target`

`ground-truth.json` states what the pinned Git bytes say. It is documentation
evidence, not artifact evidence: no APK, APKM, XAPK, split, dex, native library,
device, or running application was inspected, and no provider or model call
produced it.

A named human must review and accept every finding before the set is used as a
benchmark answer key. Until then it supports development and fake-provider
dry runs only; it cannot unlock the unattended benchmark gate.

## What the ground truth contains

| Case                         | Scorable findings                | Excluded findings                |
| ---------------------------- | -------------------------------- | -------------------------------- |
| `adobe-reader-documentation` | 3 (`A-GT-1..3`)                  | none                             |
| `sidelineswap-transition`    | 3 (`S-GT-1`, `S-GT-3`, `S-GT-4`) | 3 (`S-GT-2`, `S-GT-5`, `S-GT-6`) |
| `fizz-multi-target`          | 5 (`F-GT-1..5`)                  | none                             |

Every finding carries:

- `requiredEvidenceIds`: only IDs from the frozen `BENCHMARK_CASES` catalogue,
- `citations`: exact commit, repository path, and line ranges.

A finding is scorable only when every byte it needs is reachable through one of
its case's evidence IDs. Each case's evidence list is frozen in
`src/benchmark.ts`; adding evidence means changing the case contract, not just
this file.

### Why SidelineSwap excludes three findings

`S-GT-2`, `S-GT-5`, and `S-GT-6` depend on `docs/sidelineswap/architecture.md`
bytes at `0f069c72c8dac311be8056005873c0d5d90d28a7`, and no fixed-case evidence
ID resolves to that revision. Citing `ev-sidelineswap-source-observations` proves
only what the 1.52.0 observation file asserts about those bytes, never that the
bytes say it. They are listed in `excludedFindingIds` with an
`exclusionReason` and must not be scored. Re-inclusion requires an explicit
evidence ID for that revision in the case catalogue plus verified bytes.

### Reviewer decision candidates

Each case carries a candidate `reviewerDecision` (`accept`), a
`reviewerDecisionStatus: "PENDING-HUMAN-CONFIRMATION"`, and a rationale. The
candidate assumes a reviewer fixture that is a fully supported documentary delta
citing exactly the case's required evidence IDs; the rationale records when a
correct reviewer should reject instead. These are candidates, not attested human
verdicts, and reviewer-decision attestation remains unimplemented in the gate.

### Runner projection

`ground-truth.json` is a documentary superset, not the runner's closed input
type. `src/benchmark-runner.ts` accepts only `authoredBy`, `authoredAtIso`,
`method`, and `cases[].{caseId, findings[].{id, statement, requiredEvidenceIds},
reviewerDecision}`. The `citations`, `excludedFindingIds`, `exclusionReason`,
`reviewerDecisionStatus`, and `reviewerDecisionRationale` fields are review
extensions; a caller constructing runner input must project them out rather than
pass the file through unchanged.

## Scoring scope

Scoring asks whether a proposal is supported by the cited pinned bytes as a
documentary claim. The ground truth makes no artifact claim:

- Documentation assertions are `DOCUMENTED` or `DOCUMENTED-CLAIM`, never
  artifact verification.
- A committed observation with `presence: "documented"` is a source claim, not
  artifact evidence and not benchmark acceptance.
- No absence is inferred from a missing observation, a null `artifact`, or a
  null `versionCode`.

Accuracy is `supported / (findings + unexpected)`; the adjudication rules are in
the workspace `README.md`. No accuracy, token, wall-time, failure, or attempt
value belongs in this directory.

## Manual baseline

A manual baseline is authored and measured separately from provider output and
is not stored here. `BenchmarkBaselineCase` requires a numeric `totalTokens`,
which a human-authored baseline has no natural value for; that schema decision
is unresolved and must not be filled with a fabricated number.
