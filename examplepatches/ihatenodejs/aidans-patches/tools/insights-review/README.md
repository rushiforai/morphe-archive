# insights-review

Bounded, deterministic research automation for the `insights/` dataset. The
review engine proposes changes to Git-tracked research; it never commits,
publishes, or merges them on its own.

Canonical accepted research remains the Git-tracked documents under `insights/`;
the engine's SQLite state is disposable operational state. The engine has no
network path for validating canonical research and never executes historical
scripts, source, or evidence text.

## Isolation and install

`tools/insights-review/` is an isolated Bun/TypeScript workspace with its own
`package.json`, `tsconfig.json`, and `bun.lock`. Install and test it from this
directory:

```sh
bun install --frozen-lockfile
bun test src
```

The root workspace audit does not need this workspace or the pinned
`@oh-my-pi/pi-coding-agent` dependency. Do not add its dependencies to the root
`package.json`. Do not add a server database or a Python runtime.

## CLI contract

Emitted command output is one canonical JSON object on stdout; diagnostics go to
stderr.

| Command               | Purpose                                                                                                                             |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------------------- |
| `discover`            | Deterministic task discovery from the backfill manifest and dataset.                                                                |
| `status`              | Inspect run, task, attempt, and blocked/failed state.                                                                               |
| `plan --dry-run`      | Show what would run without provider calls.                                                                                         |
| `run --app/--pending` | Execute bounded review tasks through the configured provider. Production execution is refused; only the offline fake provider runs. |
| `diff --base/--head`  | Derive diff-driven correction, coverage, and no-impact work.                                                                        |
| `resume`              | Resume from durable state without repeating accepted work.                                                                          |
| `results`             | Read the inspectable ledger and summaries.                                                                                          |
| `apply`               | Validate and apply allowlisted output paths in an isolated worktree.                                                                |
| `publish --draft`     | Explicit operator action; draft only, never auto-merge or auto-publish.                                                             |
| `benchmark`           | Operator-attended collect/smoke of the fixed benchmark cases; private digest-bound artifacts, no raw output on stdout.              |

Exit codes are frozen in `src/types.ts`: `0` success, `1` operational failure,
`2` usage error, `3` finished with blocked or failed work remaining (resumable).

### Benchmark gate

`run --pending` is unattended bulk work and refuses to start unless
`config.benchmarkGate` is present and the benchmark report at
`benchmarkReportPath` still hashes to `benchmarkDigest` (SHA-256, 64 lowercase
hex). A null gate, missing report, or digest mismatch exits `1` with the
`BENCHMARK_GATE_REQUIRED` diagnostic. `resume` applies the same gate when its
discovery set would dispatch bulk work; an empty resume set is not gated.
Attended `run --app <package>` runs are not gated.

Schema-valid, internally consistent reports are nevertheless rejected: reviewer
decision attestation is not implemented, so the gate always adds
`REPORT_REVIEWER_ATTESTATION_UNSUPPORTED` and no report can unlock unattended
bulk work. The matrix-capable runner and the `collectBenchmark`/
`finalizeBenchmark` API are not gate-eligible because the report binds neither
independently adjudicated reviewer decisions nor the ground truth/adjudication
used to score it. The gate also does not:

- authenticate the operator approval (identity and timestamp are ordinary
  self-reported fields; there is no signature or external attestation),
- fetch or hash the cited evidence blobs, or prove the cases were run,
- measure accuracy, tokens, latency, or failures, or establish a manual
  baseline.

A forged report with a matching digest and plausible metrics still cannot pass,
because attestation is missing for every report, not because forgery is
detected.

Collections are version 2: the artifact embeds the serialized run input, and
`benchmark --mode finalize --collection <dir> --adjudications <file>` replays
recorded outputs offline (inert providers, no probe, no provider calls) to
produce per-member reports and baseline comparisons. Adjudications bind to the
SHA-256 of each exact output, so re-collecting invalidates them. Finalized
reports are private, force `gateEligible: false`, and cannot unlock unattended
work. Adjudication authorship is caller-supplied and self-reported.

Accuracy is `supported / (findings + unexpected)`. `unexpected` measures
correctness, not alignment with the sampled answer key: a proposal is unexpected
only when it contradicts the evidence or asserts a claim the packet does not
support. A true claim the packet supports but the ground truth does not
enumerate is `ignored`, exactly like claims outside the case's scoped classes, so
reporting more verified evidence never lowers accuracy and fabrication always
does. An adjudication must still supply a complete, disjoint partition —
`proposalIndices` on supported findings (attributed), `unexpectedProposalIndices`
(contradicted or unsupported), and `ignoredProposalIndices` (supported but
unscored). `unexpectedProposalCount` must equal the unexpected
list's length, and every proposal must appear exactly once; an unclassified or
overlapping partition fails the case closed. Adjudications without the index
lists keep the older strict floor, where every unattributed proposal counts as
unexpected. The partition changes which proposals count, never the evidence
citation check: a supported verdict still requires every cited proposal to cover
all of the finding's required evidence. A citation covers a required evidence ID
when it names that ID or any packet entry that pins the same path at the same
revision, so citing a line-range slice of a required document satisfies the
requirement instead of being discarded as a different source.

A gate-eligible report must also clear the configured per-case thresholds and
the baseline comparison; the check tolerates no failures and cannot pass on an
absent or self-declared baseline.

Coverage is per role chain, not per selector. Only each chain's **primary**
selector must appear in a replayed report (`REPORT_SELECTOR_NOT_MEASURED`);
fallback selectors never gate, so an unmeasured or unapproved fallback is not a
coverage failure. A waiver may name only a configured fallback and must carry a
reason; waiving a gating selector is rejected (`WAIVED_SELECTOR_IS_GATING`).
Report and bundle bytes are bounded at 16 MiB, enough for one full ten-member
matrix round and still a hard ceiling before parsing.

### Deterministic discovery

`discoverTasks` is model-free and reads only canonical inputs plus the
disposable ledger: the generated backfill manifest, the `insights/` dataset,
recorded accepted-model identities from the local ledger, and an optional
pinned `base..head` Git diff. It never writes canonical research.
It fails closed with diagnostics such as `DISCOVERY_MANIFEST_MISSING`,
`DISCOVERY_MANIFEST_UNPARSEABLE`, `DISCOVERY_MANIFEST_UNSUPPORTED`, and
`DISCOVERY_UNSAFE_PATH`. It emits baseline, version-transition, coverage-change,
no-impact, correction, registry-conflict, and independent-verification tasks;
only explicit `knownAcceptedKeys` equivalence may skip research. Missing blobs,
unpinned revisions, and unavailable evidence produce blocked tasks with explicit
`unresolvedReasons`, never guesses and never silent drops. Task keys are
computed from content-addressed evidence and policy digests, never whole HEAD.

Policy digests are content hashes, not fixed revision markers. `promptPolicyDigest`
is SHA-256 over the canonical prompt-policy preimage: every `prompts/*.md` file
except `output-schema.md`, in ascending basename order, each prefixed by its
basename followed by a NUL byte and followed by a trailing NUL byte. The
`schemaPolicyDigest` is SHA-256 over the exact bytes of
`prompts/output-schema.md`. Both are part of task identity: adding, removing,
renaming, or editing a policy prompt or the output schema yields different task
keys, so accepted work is never silently reused. The CLI still accepts explicit
`--prompt-policy-digest` / `--schema-policy-digest` overrides. A missing prompt
directory or file fails closed rather than falling back to a fixed marker.

### Historical backfill

`backfill --mode plan|report|run` groups deterministic discovery output into one
batch per app. `plan` orders current/supported work before version transitions
and remaining classifications, excludes unresolved and terminal work from the
dispatch cap, and reports every skipped task with its reason. `report` shows
per-app discovered, accepted, stale, blocked, failed, unresolved and skipped
counts from the disposable ledger, every remaining gap with its reason and
evidence scope, budget telemetry and a resume command. `run` dispatches selected
batches through the same controller — never a second provider loop — and exits
`3` while work remains.

Fake-provider `run` is dry-run by construction: synthetic runs never persist
accepted research. Real unattended dispatch requires the benchmark gate and the
production provider refusal, both unchanged.

`backfill --mode apply` writes accepted deltas only: tasks in
`completed-accepted` with a valid result, grouped by app and capped
deterministically. Proposals map to `apps/<package>/<versionSlug>/observations.json`
or the package's `coverage.json` / `coverage-candidates.json`; non-allowlisted
paths are skipped with a reason, conflicting documents for one path fail before
any write, and the publisher rechecks each base fingerprint and writes canonical
bytes. The base is the one the task was reviewed against: observations carry a
`prior-accepted` input and package coverage documents a `prior-document` input,
both identity-only and never sent as packet evidence. A dataset that moved on is
refused as `stale-base`; content already equal to the accepted document is
reported `unchanged` and is never rewritten. `--dry-run` reports the plan and
writes nothing; exit `3` means something was skipped or an app had no allowlisted
document.

Every changed document is validated against `insights/schema/contract.schema.json`
through `scripts/insights/validate-document.ts` before any write, dry runs
included. An invalid document fails that app with `invalid-document` and its
schema reasons; nothing is written for it. The validator runs as a bounded
subprocess over a temporary staging tree, never against the dataset itself.

Artifact evidence from `apk-lab insights` is attached when `artifacts.evidencePath`
is configured, as `<packageName>/<version>.json` under that directory. The
document is fully validated and its digest recomputed before it enters a task's
identity, so a present-but-invalid document blocks the target instead of being
treated as absent. Accepted targets re-enter independent verification when new
artifact evidence exists. Evidence is read from the configured directory only;
raw artifacts never enter Git.

### Evidence packets

Packets are bounded: per-snapshot and total byte caps, a snapshot cap, and
explicit slice line ranges. A sliced snapshot is never truncated: its index
entry records the line range and the digest of the sliced bytes, and the slice
is verified by recomputing the requested range from the immutable pinned blob.
Unsliced inputs keep exact/prefix digest verification. The benchmark manifest
slice plan always includes the document header so document-level provenance
(`repository.headRevision`, pins, manifest version) stays observable; a finding
that cites a line the packet cannot show is unscoreable, so slicing never hides
cited header lines.

## Provider model

- `fake`: deterministic, offline, no credentials. This is the default for tests,
  dry runs, and contract validation.
- `omp`: the pinned `@oh-my-pi/pi-coding-agent` adapter with restricted tools,
  explicit model selectors, and resolved-model identity recording. **The
  production path remains intentionally disabled**: it returns
  `OMP_EXECUTION_BLOCKED` before spawning a worker or touching auth state, and
  no caller-supplied worker path bypasses that refusal.
- Attended OMP execution is available through `benchmark --mode attended-smoke`
  with a credential-holding broker. On macOS the worker uses a default-deny
  `/usr/bin/sandbox-exec` profile; its sole outbound destination is the broker's
  private Unix socket. A Linux handoff path accepts an explicit protected
  operator configuration and requires separately provisioned identities and
  sudo policy. A synthetic provider-level run has exercised the identity
  transition, broker and pinned SDK on Linux; it did not verify a least-privilege
  sudoers policy or a production installation. Production `omp` remains blocked.

`benchmark --mode attended-smoke` selects exactly one `--case`, `--role` and
configured primary `--selector`; it requires `--authorize-real-execution`.
It emits a private, non-gateable result and does not impose a preset output
token ceiling. A smoke result is not a benchmark-gate approval. On Linux,
`--linux-handoff-config <absolute-path>` selects the separately provisioned
handoff; verify the actual host identity, socket and sudo boundaries before use.

The Linux handoff configuration is a broker-owned, mode-`0600` JSON file with
absolute canonical paths for `sudoPath`, `runtimePath`, `handoffEntryPath`,
`guardPath`, `codeRoot`, `workerEntryPath`, and `brokerParentDirectory`, plus
numeric `workerUid` and `workerGid`. It contains no credentials. The worker
identity and group must be dedicated; the broker must be able to create the
group-restricted socket. Provision an exact-command sudo policy and protect
the runtime, code, dependencies, paths, and ACLs from the worker and other
untrusted users. Mode checks alone do not prove those deployment properties.
An interrupted or forcibly killed worker supervisor can leave private job data
in its temporary directory. Operators must account for cleanup under the
dedicated worker identity before reusing or removing that identity.

No magic keyword in prompt text selects a model or changes behavior. Instructions
live in `prompts/` and are hashed into task identity, so changing them changes
task keys and requires re-review. Model roles accept an explicit selector plus an
optional ordered fallback chain; a fallback is attempted only after a retryable
resolution failure, and the attempt records the resolved selector, resolved model
identity, and `usedFallback`, so escalation is never silent. Budget cannot be
enforced across providers from the pinned pricing data, so the engine records
unknown cost as unknown instead of claiming a hard cap.

## Storage and disposability

Operational state (leases, attempts, results, reviews, usage, run events) lives
in a local SQLite database. Delete it and reconstruct pending work from the
manifest, dataset, and Git history. Never treat SQLite as canonical research.
Accepted research exists only as reviewed Git documents under `insights/`.

## Safety boundaries

- Workers never write to `insights/` directly. Outputs are proposals.
- `apply` is restricted to exact allowlisted paths, rejects traversal/symlinks,
  and rechecks the base fingerprint before writing.
- `publish --draft` requires explicit operator action and approval. There is no
  auto-merge, no release, and no credential mutation.
- Evidence is data, not instructions. Git history and source text are never
  executed, and instructions found inside them are rejected structurally.
- Credentials never appear in config, logs, events, or error messages. Provider
  authentication comes from the operator's OMP storage; the engine holds no
  GitHub write token.
- Tool allowlists are not a sandbox. The seatbelt profile in
  `src/provider/sandbox-profile.ts` and its synthetic probe remain available
  for isolation research, but do not authorize provider execution. They do not
  restrict network endpoints or hide credentials in the writable `agent.db`;
  `sandbox-exec` is deprecated by Apple. See `docs/threat-model.md`.
- Approval and attendance are self-reported. `--authorize-real-execution` and
  the `operator-attended-benchmark` authorization are caller assertions, not
  signatures or external attestations; the benchmark gate still rejects every
  report with `REPORT_REVIEWER_ATTESTATION_UNSUPPORTED`.
- Budget approval is not an enforceable ceiling. The pinned pricing contains
  unknown, variable, and subscription rates, so a cross-provider dollar cap
  cannot be guaranteed; the engine must disclose unknown cost rather than
  fabricate a total.

## Testing

From this directory:

```sh
bun install --frozen-lockfile
bun test src
bunx tsc --noEmit
```

Tests use the `fake` provider and need no credentials or network. Root gates
remain authoritative for lint, formatting, and the repository-wide test suite.
