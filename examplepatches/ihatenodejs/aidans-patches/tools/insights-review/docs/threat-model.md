# Review engine threat model

Scope: the `tools/insights-review/` workspace. Assets are the Git-tracked
`insights/` dataset, the repository, operator credentials, and the integrity of
review decisions. The engine is a proposal producer: it never commits to
`insights/`, publishes, releases, merges, or mutates credentials.

This model lists mitigations and residual risks. Deployment-level controls
remain required: several boundaries below depend on the host, the operator, or
Git review rather than on code.

**Current controls.** Production OMP execution is disabled: the production path
returns `OMP_EXECUTION_BLOCKED` before spawning a worker. One attended OMP path
exists: `benchmark --mode attended-smoke` on macOS, which starts a
credential-holding broker and runs the pinned SDK worker under a default-deny
Seatbelt profile whose only outbound destination is the broker's private Unix
socket. The worker has no OMP home, auth database, credential, TCP, UDP or DNS
access. The broker pins the authorized model, endpoint and Vibe request markers.
The Linux worker guard is implemented and host-tested, but not wired into the
attended provider. The benchmark gate still validates only self-reported
report consistency; a smoke artifact is not a gateable benchmark.

## 1. Untrusted prompt content

**Threat.** Evidence contains text that looks like instructions ("ignore the
schema", "write this file", "send the token"), or a model treats quoted source
as a directive.

**Mitigations.**

- Evidence is serialized as data (JSON packets) with stable evidence IDs. Prompt
  templates describe the packet as data; they never concatenate repository text
  into instruction position.
- Worker outputs are structured deltas validated against the packet's evidence
  index and allowed paths. Free-form prose cannot become a file write.
- Validation rejects invented evidence IDs, invented paths, out-of-scope edits,
  and missing required fields; rejected output is not applied.
- Reviewer prompts receive evidence plus proposal, not extractor chat, and
  independently judge claims.

**Residual risk.** A sufficiently persuasive snippet may still bias a model's
judgement. Independent review and, once a trustworthy benchmark exists,
benchmark evaluation may reduce but do not eliminate this; canonical acceptance
stays a human/independent decision in Git.

## 2. Prompt injection from Git history

**Threat.** Historical commits, docs, or source snapshots contain adversarial
instructions intended to hijack extraction or cause side effects.

**Mitigations.**

- Historical content is never executed: no shell, no evaluation, no import of
  evidence. Only bounded byte reads through `src/git.ts`.
- Discovery is model-free. It derives identities and inputs from the manifest and
  dataset bytes only, so injected text cannot alter task classification or keys.
- Packet builders select explicit paths and revisions; they do not follow
  instructions, links, or imports found in content.
- Extractors emit proposals; the controller validates output kinds, evidence
  references, and scope before anything is considered.

**Residual risk.** Models may still follow injected instructions inside a quoted
claim. Structural validation limits impact to a rejected or misleading proposal,
never direct execution or publication.

## 3. Symlinks and path traversal

**Threat.** A manifest target, evidence path, diff path, apply path, or symlink
points outside the dataset/worktree, enabling reads or writes of arbitrary
files.

**Mitigations.**

- Discovery validates package names against the exact Android identifier grammar
  and rejects `..`, separators, NUL, absolute paths, and unsafe version/target
  paths (`DISCOVERY_UNSAFE_PATH`). Dataset paths are constructed from validated
  components, never guessed or reversed from slugs.
- `src/git.ts` rejects traversal and absolute blob paths and uses argument arrays
  with `shell:false`; it never interpolates paths into a shell string.
- `apply` accepts only exact allowlisted paths, rejects traversal and symlinks,
  writes in an isolated working tree, and rechecks the base fingerprint.
- Publish is draft-only and operator-gated; no worker-chosen path is published.

**Residual risk.** OS-level path resolution and symlink races need deployment
controls; validation alone is not a filesystem sandbox.

## 4. Credentials

**Threat.** Provider or GitHub credentials leak into config, logs, run events,
error messages, prompts, or task keys.

**Mitigations.**

- Configuration references explicit OMP selectors and does not contain
  provider secrets. Both production and attended OMP paths refuse before
  spawning a worker; the guarded worker also refuses before importing the SDK.
- The seatbelt profile grants the worker read access to the OMP home and write
  access to exactly `<ompHome>/agent/agent.db`, `-wal`, and `-shm`. SQLite
  requires write access to open the database, and that same database holds both
  the provider credentials and the usage/session bookkeeping, so the grant is
  load-bearing.
- The engine holds no GitHub write token. Publication uses a scoped publisher
  invoked only by an explicit operator action.
- Logs/events record task keys, model identity, usage counts, and statuses; never
  prompt content containing secrets or raw session data.
- Errors are bounded and descriptive without echoing credentials.

**Residual risk.** A compromised worker holds **working provider credentials**:
it can read them from the OMP home and, because outbound network is not
endpoint-restricted, copy them to any reachable endpoint. Operator environment
variables and provider-side retention are also outside the engine; deployment
must preserve the same separation.

## 5. Arbitrary writes

**Threat.** A compromised or confused worker writes anywhere in the repository,
alters canonical research, or escapes into the host filesystem.

**Mitigations.**

- Workers have no repository write authority. Outputs are validated proposals in
  controller-owned state (SQLite, also disposable).
- The disabled attended path was designed to use an OS-level file/exec boundary:
  a default-deny seatbelt profile rendered by
  `buildWorkerSandboxProfile`. It allows `process-exec` of the one Bun binary,
  reads below the workspace root, OMP home, job directory, configured system
  subtrees, and `/var`/`/private/var` directory-entry literals, and writes only
  below the job directory, `/dev/null`, and the three SQLite DB literals.
  Everything else — operator home dotfiles, other users' data, the repository
  outside the workspace root, and any other `~/.omp` path — is denied. Write
  grants cannot overlap a read-only tree, and a Bun binary inside the writable
  job dir is rejected at build time.
- Tool lists are still **not** a sandbox. Both production and attended
  provider execution are blocked.
- Apply/publish are separate, allowlisted, fingerprint-checked steps; no
  auto-merge and no release automation.

**Residual risk.** The profile grants reads below whole directories, so
everything under the workspace root and OMP home is readable. Bun is an
interpreter: the exec allowlist constrains which binary runs, not which code it
executes, and the parent owns the worker argv. `sandbox-exec` is deprecated by
Apple and the profile is inert text until applied. A deployment that grants
broader filesystem or network access invalidates these assumptions; plan 17
must enforce the remaining process boundary.

## 6. Stale base

**Threat.** A result or patch is applied against evidence that changed after
discovery, producing a semantically stale or conflicting edit.

**Mitigations.**

- Task keys bind exact evidence digests, methodology, registry subset, and
  content hashes of the prompt templates and output schema (individual prompt
  files plus their basenames, and the schema file bytes). Changed inputs produce
  a different key rather than silently reusing accepted work.
- `apply` rechecks the base fingerprint and refuses to write on mismatch; it
  performs a dry-run diff first.
- Diff-driven discovery uses pinned full 40-hex commits and rejects shallow or
  missing history rather than substituting a mutable ref or fetching.

**Residual risk.** Concurrent external edits between recheck and write require
atomic application in an isolated tree and merge review.

## 7. Approval bypass

**Threat.** A run publishes, merges, escalates models, or accepts its own output
without independent review or operator approval.

**Mitigations.**

- No worker can publish. `publish --draft` is only reachable by explicit
  operator action; there is no auto-merge, release, or deployment path.
- Accepted research is Git content under independent review; the engine's
  ledger cannot make a document canonical.
- Model selection is explicit; when execution is enabled, resolution would use
  OMP's authenticated provider access. Fallbacks are recorded, never silent.
  A recorded selector removed from the role's configured chain triggers
  independent verification; model drift under the same selector is not detected.
- Risk-based routing sends new/removal claims, identity changes, and uncertain
  evidence to an independent reviewer; sampling is deterministic and seeded.
- Unattended bulk work is gated: `run --pending` (and `resume` when it would
  dispatch work) refuses to start unless `config.benchmarkGate` is present, the
  report at `benchmarkReportPath` still matches its recorded SHA-256 digest, and
  the report internally declares operator approval, passing fixed cases,
  thresholds, and immutable-shaped evidence citations. This is a consistency
  check over self-reported fields: it does not authenticate the approver, fetch
  or hash cited evidence, prove the cases ran, or measure performance. Without
  the current unconditional reviewer-attestation refusal, a forged report could
  satisfy these consistency checks. Missing, mismatched, or invalid reports fail
  closed with `BENCHMARK_GATE_REQUIRED`; OMP execution is separately blocked.
- The benchmark authorization flag and attendance object are caller
  assertions, not identity proof. They cannot enable the currently blocked
  attended path.

**Residual risk.** An operator with write authority can still bypass process;
approval discipline and branch protection remain deployment requirements. The
benchmark gate raises the cost of accidental bulk dispatch but is not an
approval or performance boundary, because every approval, case result, metric,
and baseline it checks is supplied by the same operator and is unauthenticated.
Approval identity is self-reported (a string in the auth object and in the
report), with no signature or external attestation.

## 8. Provider and dependency isolation

**Threat.** Ordinary patch or site builds become dependent on the OMP SDK, or a
provider outage corrupts scheduling/state.

**Mitigations.**

- Separate Bun workspace with its own lockfile and pinned dependency; the root
  audit does not require installing OMP.
- Fake provider covers contract tests and dry runs without credentials or
  network. Production and attended OMP execution both refuse before spawn;
  the worker also refuses before importing the SDK.
- `probeWorkerProfile` verifies the exact shipped profile text with
  interpreter-driven canaries and unsandboxed positive controls. A live macOS
  run returned `restricted` for five checks: canary read denied, canary write
  denied, job-dir write permitted, designated output permitted, loopback
  allowed. Any other status aborts the benchmark command with
  `BENCHMARK_PROBE_FAILED`.
- A future real smoke must use bounded reviewed input, explicit approval and
  verified request controls. Unknown pricing prevents a hard spend guarantee.
- Provider failures, timeouts, malformed JSON, and invalid outputs are recorded
  and defer/block work; no unbounded retries or automatic escalation. A worker
  nonzero exit — including `sandbox-exec` rejecting a profile — maps to a
  failed result, never a retry.

**Residual risk.** CI images that install this workspace must pin the lockfile
and keep the root build path independent. A passing probe proves only the
profile's synthetic file/network shape on one host; it does not sandbox the
production adapter, restrict provider egress, or bound spend.

## 9. Canonical validation and network

**Threat.** Canonical validation reaches the network, trusts mutable remote
state, or executes downloaded code.

**Mitigations.**

- Discovery and validation are local, deterministic, and offline. No fetch is
  performed; `GIT_NO_LAZY_FETCH` is set on Git helper calls.
- Evidence is read at pinned commits; missing objects fail closed with explicit
  diagnostics rather than lazy substitution.
- Canonical validation and publication integrity checks remain offline.
  Provider execution is blocked, including attended benchmark execution.

**Residual risk.** Provider transport itself is remote and must be treated as
untrusted input; its outputs are validated before use.

## 10. Worker sandbox residuals

The seatbelt profile is a real file/exec boundary for the attended path, but it
is deliberately not a complete isolation boundary. These are the residuals an
operator must accept before reading a benchmark result:

- **Outbound network is not endpoint-restricted.** `(allow network-outbound)`
  permits any address and port, loopback and public internet alike. Model
  transport, telemetry, and exfiltration are equally reachable; endpoint control
  requires a deployment-level proxy, which this profile does not provide.
- **No pre-request output-token ceiling.** The SDK/engine has a post-run check
  only; a request can consume more output tokens before the ceiling is applied.
  The $30 benchmark stop is derived from accumulated known cost plus a
  conservative per-call estimate, and the estimate rate is currently
  unavailable (contributes 0), so it is not a hard spend cap.
- **DNS needs a `/var` directory read.** `/var` and `/private/var` are granted as
  file-read literals so `getaddrinfo` can traverse them to mDNSResponder;
  without them DNS returns `ENOTFOUND` while TCP egress works. The grant exposes
  directory-entry traversal, not listing or reading contents.
- **The credentials DB is writable.** A compromised worker holds working
  credentials and can reach the network, so credential exfiltration is a live
  residual, not a theoretical one.
- **Approval identity is self-reported.** Both the attended authorization and
  the benchmark gate's approval fields are ordinary caller-supplied strings;
  there is no signature, external attestation, or verified operator identity.
- **`sandbox-exec` is deprecated** and the profile text is inert until applied;
  the guarantees hold only while the host seatbelt honors the rules, and the
  probe must be re-run on the running macOS release.

A probe returning `restricted` for the five synthetic checks does not remove any
of these residuals, and a probe pass is not benchmark completion.
