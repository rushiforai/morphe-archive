# Enforcement policy record

`enforcement.json` is the approved enforcement policy for the insights dataset. Maintainer Aidan approved the seed baseline and this policy on 2026-11-27. The record binds to the exact digests it lists; it takes repository-binding effect when committed, and any later dataset or metadata change requires re-approval or a scoped approved exception recorded here.

## Schema

Canonical JSON (UTF-8, two-space indent, trailing newline, object keys recursively sorted by unescaped UTF-8 bytes), matching the dataset's storage convention:

| Field                    | Meaning                                                                                                                    |
| ------------------------ | -------------------------------------------------------------------------------------------------------------------------- |
| `kind`                   | Always `insights-enforcement-policy`.                                                                                      |
| `policyVersion`          | Policy schema version; `1`.                                                                                                |
| `approvedBy`             | Human approver of record.                                                                                                  |
| `approvedAt`             | Approval date (ISO `YYYY-MM-DD`).                                                                                          |
| `approvalNote`           | Approval scope and binding caveats, recorded at approval time.                                                             |
| `baselineMetadataSha256` | Lowercase SHA-256 of the exact approved compiled metadata bytes (`patches-list.json` at approval time).                    |
| `baselineDocuments`      | Map of dataset-relative document paths to the lowercase SHA-256 of each file's exact approved bytes.                       |
| `stages`                 | Enforcement stage per research class: `historical: "warning"`, `current: "error"`, `new: "error"`.                         |
| `exceptions`             | Scoped, dated, approver-bound exceptions; empty in the current record. Each must bind an exact scope, expiry and approver. |

## Verification and activation

`scripts/insights/policy.ts` implements the record's lifecycle:

- `loadEnforcementPolicy(datasetRoot)` returns `null` when `insights/policy/enforcement.json` is absent, and otherwise shape-checks the record strictly: canonical bytes, no missing or unknown fields, well-formed digests and dates, and no broad exception scopes. Local commands call it automatically (`policy: 'auto'`).
- `verifyPolicy(policy, metadataBytes, datasetRoot)` rehashes the exact compiled metadata bytes against `baselineMetadataSha256` and every `baselineDocuments` entry against the actual file bytes. Any digest mismatch or missing referenced file fails verification.
- `policyFingerprint(policy)` is the SHA-256 of the record's RFC 8785 canonical JSON, for referencing the policy itself in diagnostics and approvals.

When a record is present and verifies, the global `INS014` authorization error is replaced by staged enforcement. Research documents whose bytes match a `baselineDocuments` digest are historical-stage: their existing gaps (missing or unaccepted target research) are reported as warnings exactly as before. Any research document absent from the baseline, or whose bytes differ from its recorded digest — new or changed research — is enforced at the error stage: missing or non-accepted (copied, self-approved or stale-review) version-specific evidence, a missing independent accepted decision chain, and unsupported `versionCode` or variant claims are errors with remediation guidance.

When the record is absent, or present but failing verification (a tampered dataset document, a tampered policy or a changed metadata digest), `INS014` remains a blocking error; a failed verification of a present record is itself reported as an approved-policy enforcement failure and stays blocking. Expired or over-broad exceptions fail closed; they are never silently skipped.

## Boundaries

Byte verification here is deterministic, local and offline. A matching digest proves only that the approved bytes are unchanged; it does not authenticate artifact or release provenance, establish evidence sufficiency or reviewer independence, accept any seed decision, or authorize publication. The trusted-boundary obligations in [methodology.md](../methodology.md) — authenticated fresh compiled metadata, trusted base/head history, complete source-closure assessment and the publication gate — remain separate and unimplemented.

Amending this record — rebasing the baseline, changing stages, or adding an exception — requires maintainer re-approval and an updated record with new digests; a Git revert of a committed record is the rollback path, never an in-place silent edit.
