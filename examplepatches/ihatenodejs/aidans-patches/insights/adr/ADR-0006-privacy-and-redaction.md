# ADR-0006: Privacy and redaction

Status: Proposed
Date: 2026-11-27
Contract: insights contract v1 §PRIVACY, §CLOSED ENUMS, §OBSERVATION
Protected settings and deployment approval remain separate.

## Context

Insights evidence is produced from proprietary Android artifacts, decompiled
output, and device observations. The repository is public, and the future site
publishes derived research. Publishing raw material would expose proprietary
code, personal data, credentials, and operations that could be misused to bypass
integrity or consent mechanisms.

At the same time, the dataset must remain useful and honest: integrity checks,
consent flows, and identifier APIs are inventory categories, not accusations,
and omitting them would make coverage look better than it is.

## Decision

The public dataset contains only validated, redacted research. Raw evidence
stays outside Git.

### Never published or committed

- Proprietary APKs, APKM/XAPK containers, `.mpp` payloads used as evidence, or
  extracted proprietary code. Patch bundles remain release assets published
  outside the insights dataset; they are not research evidence.
- Raw decompiler output, full Smali dumps, large resource dumps, or unredacted
  stack traces.
- Credentials, tokens, keys, account identifiers, or private endpoints.
- Personal data, including device or user identifiers, contact data, and
  device-local paths.
- Exploit or bypass procedures, patch-evasion instructions, or operational
  details whose purpose is to defeat integrity, consent, or anti-tamper systems.
- Sensitive endpoints published in a form that enables abuse rather than
  describing observed behavior.

Artifact-derived original-app observations use original, unpatched distribution artifacts.
Patched, rebuilt or re-signed outputs never establish an original-app observation
or inherit the original identity. A separately typed sanitized verification
report may describe patch application or bounded mitigation behavior observed on
an output, linked to the original input, exact released bundle and configuration,
and output digest. This is verification of that configuration, not evidence of
original-app contents or a guarantee of network silence.

### Allowed evidence refs

Repository refs use `{type, path?, commit?, lines?, kind, asOf, note}`:
`git-commit` requires a full 40-hex commit; `git-blob` requires a
repository-relative path and full commit; `docs-path` additionally requires the
path under `docs/`. Paths cannot be absolute or escape the repository. Use
inclusive line ranges when a claim depends on a particular region. No branch,
tag, `HEAD`, short SHA, local workspace path, or mutable URL is an immutable ref.

Non-Git refs use these distinct types; every SHA-256 is lowercase 64-hex:

| Type                               | Required fields and meaning                                                                                                                                                                                                                                                                                   |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `original-artifact-digest`         | `digest`, `retention`: SHA-256 of the original distribution artifact bytes, not a sanitized report or signer.                                                                                                                                                                                                 |
| `sanitized-report-digest`          | `digest`, `inputArtifactDigest`, `scope`, `retention`: SHA-256 of exact sanitized static, device or dynamic report bytes; input digest identifies the original artifact.                                                                                                                                      |
| `patch-verification-report-digest` | `digest`, `inputArtifactDigest`, `metadataSha256`, `bundleAssetSha256`, `packageName`, `patchId`, `optionPredicate`, `outputArtifactDigest`, `scope`, `retention`: SHA-256 of exact sanitized verification report bytes, linked to the original input, exact published bundle/configuration and output bytes. |

`scope` describes collection method and limits. `retention` is
`{custodian, accessPolicyRef, retentionPolicyRef, retainedUntil}`: a named
authorized custodian, immutable policy references, and an ISO date or null if
the policy specifies no fixed expiry. It must identify how an authorized
reviewer can request access and verify exact retained bytes against the digest;
it must not expose credentials, personal information, or private paths.
Retain original artifacts only where authorized; when originals are not
retained, document authorized acquisition and re-verification through the
referenced access policy. Reports must be retained and retrievable for the
stated policy period. Expired, unavailable, or unverifiable evidence cannot
support a new acceptance or carry-forward. A digest alone neither sanitizes
bytes nor proves a claim.

Each evidence entry also carries `kind` (`documented-source`, `git-history`,
`artifact-static`, `artifact-dynamic`, `device-observation`,
`patch-verification`, or `review-decision`), an ISO `asOf` date, and a short
`note`. The note does not embed proprietary content, secrets, personal data,
or reproduction steps. Validators reject incompatible type/kind combinations;
patch-verification refs are valid only on coverage verification, not observations.

### Neutral inventory categories

`integrity` and `consent` are ordinary category enum values. Recording an
integrity or consent mechanism means the app contains a mechanism classified as
such; it is not a claim of malicious behavior, a tracking verdict, or an
instruction to defeat it. Presence, coverage, and verification remain separate
(ADR-0003), and no category implies network activity.

### Redaction gate

- `scripts/insights/validate.ts` must fail closed on forbidden evidence forms:
  absolute or escaping paths, mutable Git refs, missing commit pins, malformed
  digests, and evidence entries that embed artifact bytes or obvious secrets.
- Publication consumes only the validated, redacted view.
  Unvalidated or unreviewed artifacts are never published.
- Redaction preserves meaning: a redacted ref must still identify an immutable
  source or digest, and a redacted note must not turn a documented observation
  into an unsupported one.
- Future APK Lab evidence supplies digests, hashes, and bounded
  observations. It must not commit raw artifacts into `insights/`.

## Consequences

- Public research can be reviewed and reproduced without redistributing
  proprietary code or personal data.
- Evidence remains auditable through immutable commit or digest references, even
  after documentation is reorganized.
- Integrity and consent findings remain visible and neutral rather than being
  suppressed or overstated.
- A dataset that fails redaction is not published, even if its research claims
  are otherwise valid.
- Reviewers must summarize sensitive behavior instead of pasting it; that
  summary is itself reviewable.
