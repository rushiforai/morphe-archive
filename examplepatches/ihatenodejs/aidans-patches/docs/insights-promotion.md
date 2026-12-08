# Insights promotion gate: implementation and configuration

Status: **deployed and enforcing on `main`**.

Branch synchronization: `dev` includes the live `main` head `ff73a41`. The synchronization is merge-only for the research tree; it does not authorize promotion or change the gate state. The repository
contains report and GitHub App components, authenticated build artifact
verification, and a single-instance webhook service with local report ingestion
and periodic reconciliation. The service is deployed on `ovh` at
`https://gate.patch.p0ntus.com`; the GitHub App webhook is active. The `main`
ruleset requires the pinned `Insights Promotion Gate` check with strict
up-to-date enforcement, and the verification ruleset requires
`Test & Build Gate`. A maintainer-approved report and merge have completed.

Canonical policy is in [`../insights/AGENTS.md`](../insights/AGENTS.md) and
[`../.github/AGENTS.md`](../.github/AGENTS.md); proposed repository protections
are in [`insights-ci-governance.md`](insights-ci-governance.md). Plans 07
(review-engine scheduler), 12 (CI and release integration) and 17 (review-engine
deployment) define the intended behavior; they are operator planning notes, not
a repository path.

## Implemented modules

Modules below the service take dependencies as constructor or function options.
`scripts/insights/promotion-service.ts` is the entrypoint that loads strict JSON
and secret files, constructs the store, GitHub client, gate app and detection
scheduler, and serves the webhook. A deployment must provide the values in the
next section.

| Module                                            | Exports                                                                                                                                                          | Responsibility and boundary                                                                                                                                              |
| ------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `tools/insights-review/src/promotion-report.ts`   | `buildPromotionReport`, `signPromotionReport`, `verifyPromotionReportIntegrity`, `verifyPromotionReportEnvelope`, fingerprint helpers                            | Canonical signed report bytes, Ed25519 envelope verification and target-scoped signer enrollment. Never authorizes promotion by itself.                                  |
| `tools/insights-review/src/promotion-producer.ts` | `producePromotionReportEnvelope`, `PromotionProducerError`                                                                                                       | Derives report bytes from pinned candidate inputs through injected read-only resolver, validator and review adapters, then signs with a dedicated producer key.          |
| `tools/insights-review/src/promotion-store.ts`    | `createPromotionStore`, `promotionApprovalAttribution`, store types                                                                                              | SQLite ledger for reports, approvals, carry-forward comparisons, event deliveries and target leases. Append-only report/approval/revocation records.                     |
| `scripts/insights/promotion-inputs.ts`            | `derivePromotionCandidateInputs`, `createGitPromotionProducerResolver`, `createPromotionValidatorAdapter`, `derivePromotionCurrentState`, `PromotionInputsError` | Trusted offline Git/input derivation: protected refs, ancestry, changed paths, byte-pinned relevant inputs, deterministic validation and exact current-state derivation. |
| `scripts/insights/promotion-service.ts`           | `loadPromotionServiceConfig`, `createPromotionRuntime`, `runPromotionServiceCli`                                                                                 | Strict config and secret loading, real composition, `POST /webhook` and `GET /healthz`, `serve`/`revalidate` CLI, single-instance publication writer.                    |
| `scripts/insights/promotion-detection.ts`         | `PromotionDetectionScheduler`, `createPromotionDetectionScheduler`                                                                                               | HMAC push, operator dispatch and hourly recovery detection; independent `dev`/`main` resolution; replay deduplication, burst coalescing and superseded records.          |
| `scripts/insights/promotion-github.ts`            | `GitHubPromotionClient`, `createAppJwt`, `verifyWebhookSignature`, `parseWebhookDelivery`, `isMaintainerPermission`                                              | Fixed-origin GitHub App transport: App JWT, repository-scoped installation token, webhook parsing, permission lookup, dashboard, comments, check runs.                   |
| `scripts/insights/promotion-app.ts`               | `PromotionApp`, `parsePromotionApprovalCommand`, `promotionApprovalCommand`                                                                                      | Gate evaluation, idempotent dashboard and check publication, exact approval command parsing, live approver revalidation, failure reasons.                                |
| `scripts/insights/reviewer-attestation.ts`        | `verifyReviewerAttestation`                                                                                                                                      | Offline v1 reviewer-attestation signature check. It does not make a report an independent review or an approval.                                                         |

Trust boundaries:

- The report builder, producer and store perform no GitHub write or network
  request of their own. The producer delegates provider work to an injected
  review adapter and refuses to fabricate a report when that adapter reports
  `OMP_EXECUTION_BLOCKED`.
- Only `PromotionApp` publishes the dashboard and `Insights Promotion Gate`
  check, and only through an injected `PromotionGitHub` transport. The GitHub
  App cannot merge, approve or deploy.
- A signed report proves byte integrity and possession of an enrolled,
  target-scoped key. It does not prove the claims inside it, reviewer
  independence or promotion authorization.

### Trusted input derivation

`scripts/insights/promotion-inputs.ts` is the offline bridge between a real
checkout and the pure promotion contract. It exports:

- `derivePromotionCandidateInputs` — resolves candidate/base revisions from
  local Git, checks ancestry, pins relevant inputs and verifies enrolled
  build-signed `.mpp`, metadata and target-binding bytes for production. The
  signature authenticates the builder's assertion, not build isolation or
  source-closure completeness.
- `createGitPromotionProducerResolver` — read-only `PromotionProducerResolver`
  over local Git objects (`resolveBranch`, `readBlob`).
- `createPromotionValidatorAdapter` — synchronous producer validator that
  recomputes its implementation identity from trusted local tool source bytes
  and derives validation status through the canonical metadata parser, dataset
  loader, document validator, target bindings and enforcement policy. A caller
  cannot assert a passing result or an arbitrary validator identity.
- `derivePromotionCurrentState` — builds the exact `PromotionCurrentState` the
  report verifier compares against, computing both fingerprints through the
  report contract so the helper cannot drift from verification.

The service wires this derivation, the validator and a GitHub check resolver
into `PromotionApp`. The independent builder and its protected artifact
transport must be provisioned separately.

```bash
bun run promotion:serve --config <protected-config.json>
bun run promotion:revalidate --config <protected-config.json>
bun scripts/insights/promotion-service.ts ingest --config <protected-config.json> --report <private-envelope.json>
```

Local ingestion verifies a signed envelope and never approves it. With the
service running, an optional group-restricted Unix socket also accepts:

```bash
bun scripts/insights/promotion-service.ts submit --socket <handoff-directory>/report.sock --report <private-envelope.json>
```

The submitter does not load the service configuration or open its database.
On `ovh`, a Linux cross-user test exercised the real socket and submit CLI with
a stubbed gate app: group members could submit, another user could not connect,
and the submitter could not read a synthetic private service configuration.
The fixture did not test signatures, GitHub or durable storage across users.
There is no HTTP report-ingestion route. The service and offline CLI take the
local database-writer lock; after an unclean exit, remove a stale lock only
after confirming that every old writer has stopped.

To enable the separate socket, configure both `handoffDirectory` and
`handoffGroupId`. Provision a dedicated group and add both service and submitter
identities before starting them; the unprivileged service must be able to set
that group on the directory and socket. Every ancestor must be traversable by
the submitter, and the parent must be service-owned and not group/world writable.
All group members can connect; signer enrollment authenticates reports. Keep the
service configuration, GitHub App key and database inaccessible to that group.

After an unclean exit, the service refuses to reclaim an existing handoff
directory automatically. Stop and confirm every prior writer and service using
it has terminated, then verify the path is a real directory (not a symlink),
owned by the service user with mode `0700` or `0710`, and remove only a verified
`report.sock` followed by the empty directory with `rmdir`. Never remove it
recursively or reuse a directory with an unexpected owner or mode.

### Provider authorization for a future attended test

Mistral requests are authorized only against the operator's **Vibe Code**
balance. The operator supplied this OMP `models.yml` configuration:

```yaml
mistral:
  compat:
    extraBody:
      metadata:
        call_source: vibe_code
  headers:
    User-Agent: mistral-client-python/Mistral-Vibe/3.1.5
```

The isolated adapter pins the official Mistral endpoint, requires the
`openai-completions` transport that applies `compat.extraBody`, refuses
transport, discovery, API, endpoint and compaction overrides, and requires a
concrete credential provenance. It refuses case-variant `mistral` provider ids,
configured `apiKey`/`authHeader` overrides, credential-bearing headers, and
model-level header/compat overrides that could change the markers. Role
selectors may not use `:auto`, and the session overlays restrict judge and
Spotlight calls to the session provider while disabling prewalk and
auto-parallel classification; those auxiliary requests are not fully counted by
the main-loop request cap. An offline transport test exercises the real SDK
request path with an injected fetch and checks the URL, exact `User-Agent` and
`metadata.call_source` together; it makes no network request. That proves the
adapter emits both markers for that request, not that Mistral bills the Vibe
Code balance. Production OMP execution remains blocked. The attended
`benchmark --mode attended-smoke` path uses a credential-holding broker; its
macOS worker runs under a default-deny profile with only the broker Unix socket.
Linux handoff is wired for separately provisioned identities. A synthetic
provider-level host test exercised the transition and pinned SDK, not the CLI
or a least-privilege sudoers policy. Verify deployment policy separately.
Live billing remains operator-verified.

The first authorized experiment is one attended review with no preset token
limit. Record its usage and outcome before choosing settings for subsequent
runs; do not run bulk reviews as the first experiment.

## Required configuration

### GitHub App and transport

`GitHubPromotionClient` requires:

| Requirement              | Exact input / value                                                                                                            |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------ |
| GitHub App ID            | `appId`, positive integer or decimal string                                                                                    |
| App installation ID      | `installationId`, positive integer or decimal string; exactly one installation, scoped to the one repository                   |
| App private key          | `privateKeyPem`, PKCS#8 or PKCS#1 RSA PEM; never committed                                                                     |
| Repository               | `repository`, exact canonical `owner/name`                                                                                     |
| Installation permissions | `checks: write`, `contents: read`, `issues: write`, `metadata: read`, `pull_requests: write`; the client rejects extras/misses |
| Trusted check App ID     | `trustedCheckAppId`, positive numeric ID of the App that produces prerequisite checks                                          |
| API origin               | fixed `https://api.github.com`, API version `2022-11-28`; not configurable                                                     |

The installation token must be scoped to exactly the configured repository.
The App is a write transport, not an approver: it writes check runs, issues and
pull request comments/branches only. Do not give it merge, release, deploy or
protected-branch write authority.

Create the App through GitHub's manifest flow without printing secrets:

```bash
bun scripts/insights/github-app-setup.ts create --repo ihatenodejs/aidans-patches
# install the App for the single repository, then:
bun scripts/insights/github-app-setup.ts discover
```

The script writes the App ID, private key path, webhook secret path and
installation ID under `~/.config/insights-promotion/` at mode `0600`. It
creates an inactive webhook with a placeholder URL; it does not install the
App or activate any check. Configure and verify the webhook endpoint and
remaining deployment secrets before the service can receive events.

### Promotion app (dashboard and gate)

`PromotionApp` requires:

- `repository` — the same canonical `owner/name`.
- `webhookSecret` — same secret GitHub uses for the webhook; non-empty.
- `trustedBotUserId` — the immutable numeric user ID of this App's bot account.
  Only comments authored by this bot, with the promotion marker, are updated in
  place; multiple matching bot comments fail closed.
- `store` — the promotion store below.
- `github` — the App client above.
- `leaseHolderId` — stable non-empty identity (≤200 chars) for the durable
  target lease. Missing means no GitHub writes and gate failure
  `LEASE_UNAVAILABLE`.
- `resolveCurrentState` — resolver rebuilt from repository/tooling, not solely
  from the report. Missing fails closed with `CURRENT_STATE_RESOLVER_MISSING`.
  The service supplies a resolver, but its artifact input assumptions do not
  yet match the normal build and evidence and engine identities still come
  from the signed report.
- `resolvePrerequisites` — trusted per-candidate prerequisite check state.
  Missing or failed fails closed.
- `publicationWriter` — deployment-enforced single-writer `serialize` boundary.
  Without it the gate fails with `PUBLICATION_RACE_UNRESOLVED` and publishes no
  dashboard or check; it never claims serialized publication.
- `channel` — optional, default `stable`.
- `dashboardTitle` — optional, default `Promotion: dev → main`.
- `dashboardDraft` — optional, default `false`.

Branches are fixed: candidate `dev`, base `main`.

### Signer enrollment and report producer

The producer requires `signer: { signerId, privateKeyPem }` where the key is a
**dedicated Ed25519 producer key**, not a GitHub App or installation token.
Missing signer fails with `SIGNER_UNAVAILABLE`.

The service loads protected `PromotionSignerEnrollment` from `enrollmentPath`,
outside Git and accessible only to its operator. Its shape is:

```json
{
  "signers": [
    {
      "signerId": "<stable signer id>",
      "publicKeyPem": "-----BEGIN PUBLIC KEY-----...",
      "targets": [
        {
          "repository": "owner/name",
          "candidateBranch": "dev",
          "baseBranch": "main",
          "channel": "stable"
        }
      ]
    }
  ],
  "revokedSignerIds": [],
  "revokedPublicKeySha256": []
}
```

`publicKeyPem` is an SPKI Ed25519 public key. Each key is limited to the exact
target scopes listed; a report for another repository, branch pair or channel
fails verification. Duplicate signer IDs or public keys, a private key in the
enrollment, unknown signer IDs and revoked keys/digests fail closed.

The service rechecks both report and build enrollments during ingestion and
revalidation. A detected change or unreadable file blocks further verification
until the service is restarted with the updated protected configuration.

### Build authority and artifacts

The separate build authority uses a different Ed25519 key from every report
signer. Configure `buildEnrollmentPath` as a protected JSON file containing
only `{"publicKeyPem":"..."}` and `buildArtifactDirectory` as a protected
absolute directory outside the checkout. The service requires packages for both
the current candidate and exact current base revision.

Private configuration and enrollment files live in a root-owned
`/etc/insights-promotion` directory with group `insights-promotion` and mode
`0750`; each private file is service-owned and mode `0600`. The loader accepts
the root-owned immediate directory but rejects a root-owned private file, any
group- or world-writable directory, and any private file readable by group or
world.

For each revision, the service reads exactly:

```text
<buildArtifactDirectory>/<revision-sha>/
  statement.json
  signature.txt
  bundle.mpp
  metadata.json
  binding.json
```

The build directory may be root-owned for the separate builder. Each
`<revision-sha>` directory is `root:insights-promotion` mode `0750`; the five
files are `root:insights-promotion` mode `0640`, single-link regular files, and
never group- or world-writable or symlinks. `loadPromotionBuildPackage`
enforces those path, ownership and byte-snapshot rules; it is the reusable
loader for both this service and the separately provisioned producer. A
same-UID builder may instead use service-owned `0700`/`0600` entries.

The builder signs the exact target, candidate revision and output digests.
`derivation.bundlePath` must name the compiled dataset `.mpp` (for example
`patches-bundle.mpp`), not the `patches-bundle.json` release descriptor; the
service configuration loader rejects any other suffix. Verification rejects
missing or altered bytes and a reused signer key. The signature authenticates
the builder's assertion; operators must establish the build environment and
provenance separately.

The operator-only build producer accepts `"mode": "base"` in its protected
config to attest already-built base outputs; its default mode is `"candidate"`.
Base mode checks the pinned base ref but does not independently recompute the
base dataset binding. Existing installations must supply a base package before
production report ingestion or current-state revalidation can succeed.

The Git producer resolver accepts an independently supplied base artifact with
explicit target and base-revision pins. It verifies the artifact and current
base ref before exposing defensive copies to the report producer. Enrollment
keys must come from protected operator configuration; caller-supplied keys are
not independently trusted.

### Promotion coverage and review dispatch

The producer can bind one advisory review to an exact target set enumerated
from the candidate compiled metadata. Real-approval reports require both signed
build packages, a non-empty exact target mapping, and a durable append-only
dispatch log. For each target it freezes a packet, runs the configured proposer,
then runs a separate reviewer over only the frozen packet and proposal. The
dispatch log records the exact packet digest, semantic packet identity, proposal
and verdict digests, reviewer model, and explicit failure reasons.

A proposal with no evidence citations, an empty proposal set, or an unexplained
no-change result is rejected. Binary evidence is rejected rather than decoded.
Coverage targets are bounded and each target requires two provider attempts.

Provider kind and model attribution are adapter assertions, not authenticated
proof that a provider ran. Production OMP execution remains blocked; a report
produced through a fake or controlled-test provider is not approvable. The
report still carries the fixed advisory, human-authorization provenance. No
production entrypoint currently invokes this coverage path.

### SQLite store

`createPromotionStore(sqlitePath, { enrollment })` requires a non-empty SQLite
path and the protected enrollment above. The path is operator-selected
(deployment state directory), not committed and not inside a report. The store
enables foreign keys, a 5 s busy timeout and best-effort WAL, and applies
versioned migrations. Treat it as durable operational state, not research
source: the research record remains Git-tracked under `insights/`.

### Detection and recovery

`PromotionDetectionScheduler` requires:

- `repository`, `webhookSecret`, `github` (scoped to the same repository),
  `store` (delivery/lease API), `enqueue` callback, and `holderId`
  (stable lease-holder identity, same character rules as above).
- Optional `detectorVersion` (default `"1"`, bound into detection keys),
  `channel` (default `stable`), `leaseTtlMs` (default 60 s, maximum 1 h) and an
  injected clock.

Entry points are `handlePush` (HMAC-verified `push` only, exact
`refs/heads/dev`, payload SHA ignored), `handleOperator` (trusted scheduler
dispatch with a stable operator identity) and `runRecovery` (deterministic,
credential-free hourly sweep). Pull requests, comments, forks and other refs are
rejected or ignored.

### Webhook endpoint

The service exposes `POST /webhook`; a deployment must provision HTTPS and
forward requests to it:

- GitHub webhook secret must equal `webhookSecret`; `X-Hub-Signature-256` is
  checked over the **exact raw request body** before JSON parsing.
- `X-GitHub-Delivery` is required (UUID) and is the replay key.
- `X-GitHub-Event` must be the expected event; detection accepts only `push`.
- The payload repository must match the configured repository.
- The endpoint must not be publicly invokable by other parties and must not run
  inference or provider work. GitHub is the only intended source; keep the URL
  and secret in the deployment secret store.
- The service binds only `127.0.0.1:<port>` (the example uses `8787`). If it is
  containerized, use a private Docker bridge and expose the exact port only on
  host `127.0.0.1` or inside the bridge; never as a `0.0.0.0` or public
  listener.
- `GET /healthz` is HTTP-process liveness only and returns
  `{"status":"ok"}` while the local listener accepts requests. It does not
  validate the gate, query GitHub, or prove that a report exists; a green
  response is not gate health and must not be proxied publicly.

The endpoint exists only as the observe-only deployment described in
[`deploy-insights-promotion.md`](deploy-insights-promotion.md); no enforcement
or provider execution is configured.

### Report validity window

Report expiry is explicit: the producer requires `createdAtIso` and
`expiresAtIso` (ISO-8601 UTC), with expiry after creation and the current time
inside the window. There is **no default TTL**. A stored report at or past
`expiresAtMs` is treated as `invalid` with `REPORT_EXPIRED` and blocks the gate.
The store API supports an optional approval `expiresAtMs`; `PromotionApp`
records approvals with no expiry, so invalidation there comes from fingerprint,
target, authorization or explicit revocation changes. Choose a report TTL long
enough for review but short enough to bound stale evidence; a fresh report and
carry-forward comparison are required after expiry.

## Gate behavior

- The check name is fixed: `Insights Promotion Gate`, published on the current
  candidate head. A repeat/retry updates the same check by repository, head SHA
  and name; it does not stack duplicates.
- One open canonical `dev` → `main` dashboard PR is reused by lookup; the body
  and one marker-delimited bot comment are updated in place. Multiple matching
  PRs or bot comments fail closed.
- `success` requires a current unexpired report, trusted current state and
  prerequisites, a valid approval (direct or recorded carry-forward) matching
  the reviewed relevant-input fingerprint, target/evidence/policy binding and
  live approver authorization. Missing, stale, invalid, errored, non-production
  or unapproved states publish `failure` with explicit reasons. Work in flight
  publishes `in_progress`.
- Real approval requires a signed report declaring a production `omp` provider.
  This declaration is supplied by the adapter; the signature alone does not
  prove which provider ran. `controlled-test` or fake-provider reports fail
  with `NON_PRODUCTION_REPORT`.
- The only accepted command is exactly
  `/insights-approve report=rpt-<64 hex> fingerprint=<64 hex>` on the dashboard
  PR. The actor must be a human `User` whose freshly read repository permission
  is `maintain` or `admin`. Bots, Apps, workflow tokens, wildcards, extra
  arguments, wrong IDs/fingerprints and expired reports fail closed.
- Every approval and rendered surface states that the approver relied on the
  agent report, did not independently verify each claim, and that this is not a
  code review or independent second review.

Controlled merge-group derivation can pin a synthetic queue ref and exact
candidate, `main` base and `dev` source revisions. It rechecks the refs after
reading and signing and requires a build attested to the synthetic candidate.
The controller can bind a sole canonical `dev` → `main` queued pull request to
the exact synthetic group head by requiring the group commit to have exactly
two parents, the exact `main` base and the live `dev` head. A merge-group check
succeeds only when a stored real-approval report matches that exact synthetic
candidate/base, its production provider, fingerprint, live human approval and
permission, and prerequisites for the group head all verify under the serialized
writer. Missing or ambiguous reports publish failure; in-flight prerequisites
publish `in_progress`. A synthetic report can be ingested only with an explicit
`--queue-ref`; the service independently verifies the sole canonical PR,
two-parent group binding, queue/main refs and signed report before storing it.
No synthetic report has been produced against a real provider.

## Required external protections

These are **not applied** by this code and cannot be verified from a checkout:

- A strict up-to-date branch protection rule or ruleset on `main` that requires
  the exact check `Insights Promotion Gate` for direct branch updates. Do **not**
  require it for merge-group SHAs yet: authenticated merge-group deliveries
  currently fail closed because an approval-eligible signed synthetic
  build/report path is unavailable. Periodic revalidation and the controller
  do not replace the required check.
- The App permissions above and an installation limited to the one repository.
  The App is installed with those permissions. Its webhook is not connected to
  a deployed endpoint; its current active status has not been verified.
- Secret custody for the App private key, webhook secret, producer private key
  and enrollment file; environment protection with required reviewers for any
  deployment that could publish or deploy.
- Separation of identities: producer, approver and deployer differ from the
  worker; no agent or workflow token can satisfy the approval.

A maintainer with admin access must apply and evidence those settings. Until
then, the gate is not enforcing, even if the offline controller reports a green
result.

## Failure modes and recovery

| Failure                                              | Result                                                                                                             | Recovery                                                                                                                    |
| ---------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------- |
| Bad/missing webhook signature, delivery ID or repo   | `rejected`/`ignored`; no work, check or comment                                                                    | Correct the secret/endpoint configuration; redeliver from GitHub.                                                           |
| Replayed delivery or retried workflow                | `duplicate`; recorded delivery is not reprocessed                                                                  | None needed. Do not delete delivery rows to force a rerun.                                                                  |
| Five rapid pushes / newer head                       | Older pending detections marked superseded (`newer-detection`/`stale-head`)                                        | Let the newest detection complete; recovery will enqueue a missed current head.                                             |
| Deleted, unknown or non-`dev` ref, unavailable refs  | Rejected (`untrusted-ref`, `deleted-ref`, `REFS_UNAVAILABLE`)                                                      | Restore branch/API access; do not trust payload SHAs.                                                                       |
| Store lease held or expired                          | Gate `LEASE_UNAVAILABLE`/`STALE_LEASE`; no write claimed                                                           | Wait for lease expiry or restart the single holder; never release another holder's lease.                                   |
| Missing current-state or prerequisite resolver       | `CURRENT_STATE_RESOLVER_MISSING`, `PREREQUISITES_RESOLVER_MISSING`/`UNAVAILABLE`                                   | Wire the trusted resolver; `promotion-inputs` supplies current-state derivation, but service/deployment wiring is not live. |
| Missing/expired/invalid report                       | `REPORT_MISSING`, `REPORT_EXPIRED`, `REPORT_UNKNOWN`, or report status/reasons                                     | Produce and ingest a fresh signed report; re-approve if the fingerprint changed.                                            |
| Non-production provider                              | `NON_PRODUCTION_REPORT`                                                                                            | Only after production authorization can a real-approval report be created; do not fake the provider.                        |
| Approval from bot/non-maintainer or permission error | `APPROVER_NOT_HUMAN`, `APPROVER_NOT_MAINTAINER`, `PERMISSION_LOOKUP_FAILED`                                        | Use a human maintainer/admin; retry when the permission API is available.                                                   |
| Approval comment edited/deleted or author changed    | Live revalidation returns `APPROVAL_COMMENT_*` and the gate fails                                                  | Re-issue the exact command as the recorded approver; do not edit an existing approval comment.                              |
| Relevant input or target binding changed             | Prior approval invalidated; new fingerprint required                                                               | Produce a fresh report and approve the new report/fingerprint.                                                              |
| Unrelated `dev`/`main` revision moved                | Fresh report/check bound to exact candidate/base; approval carries forward only on an exact fingerprint comparison | No new command if comparison matches; otherwise re-approve.                                                                 |
| Signer lost/compromised                              | Verification fails after the key is revoked                                                                        | Revoke the signer/digest, enroll a new public key and reissue the report.                                                   |
| GitHub rate limit or transport failure               | Typed `github_rate_limit`/`github_transport`; reconciliation cannot establish a fresh result                       | Restore access and reconcile; an earlier published success may remain until updated, so do not rely on this gate yet.       |
| Two open dashboards or duplicate bot comments        | Configuration error; no ambiguous update                                                                           | Close/merge all but the canonical PR and delete duplicate bot comments, then reconcile.                                     |
| Publication serialization unresolved                 | Gate cannot claim serialized publication                                                                           | Supply a real deployment-enforced single-writer boundary; an in-process mutex is insufficient.                              |

The durable ledger is append-only for reports, approvals, revocations and
carry-forward comparisons. Failures are superseded by new records, never edited
into success. Recovery is a new detection (`runRecovery`), a `retry`/`reconcile`,
or a fresh report plus approval, depending on the failure; it is never a direct
protected-branch write.

## Disabled today

Do not enable this gate or make its check required yet. Independent review
identified these additional implementation blockers:

- **Report ingestion:** a separate-user Linux fixture exercised the real socket
  and CLI with a stubbed app, but a signed, durable producer-to-service run
  across separate identities has not been verified.
- **Build and validator provenance:** the service verifies signed actual `.mpp`,
  metadata and target-binding bytes against an enrolled builder. A signature
  proves the builder's assertion, not that the build was isolated. Source
  selectors can omit dependencies, and complete validator identity is not yet
  established.
- **Check and recovery correctness:** the service revalidates periodically, but
  a GitHub outage can prevent it from replacing an earlier success. A
  single-writer local lock does not coordinate different hosts or databases.
- **Provider provenance:** production-provider identity is an adapter assertion,
  not independently verified evidence that the provider ran. The actual OMP
  adapter, authorized Vibe Code configuration, sandbox and benchmark must be
  implemented and verified before real reviews.

- **Production OMP execution:** `OMP_EXECUTION_BLOCKED`. No production provider
  credential, sandbox/OS-isolation verification or benchmark authorization
  exists, so no real-approval report can be produced. Only offline fixture and
  controlled-test paths are exercisable, and those reports are not approvable.
- **Service execution:** an observe-only systemd service is running on `ovh`
  behind the existing reverse proxy at `https://gate.patch.p0ntus.com`. The
  local `/healthz` liveness endpoint returns `ok` when the HTTP process accepts
  requests; it is not gate health. A signed synthetic push was accepted and
  reconciled to `REPORT_MISSING`. No report exists and the service is not
  enforcing. Publication remains serialized only in-process and requires a
  deployment-enforced single instance with overlap drain.
- **Live workflow:** the GitHub App webhook is connected, but no production
  workflow or provider run has produced a report. A synthetic push exercised
  signature verification and dispatch; it is not a live GitHub delivery.
- **Repository protections:** no ruleset, required check, merge queue or
  strict-up-to-date setting is applied. No deployment environment or secret has
  been configured.
- **Merge/approval:** no merge, approval or promotion has been performed.
- **Stable publication and deployment:** unimplemented and separately gated;
  a successful promotion would not release, publish or deploy anything.
- **Reviewer attestation:** the v1 verifier exists, but the signing service,
  independent authentication and agent acceptance path do not. An agent report
  is advisory, not an authenticated independent review.
