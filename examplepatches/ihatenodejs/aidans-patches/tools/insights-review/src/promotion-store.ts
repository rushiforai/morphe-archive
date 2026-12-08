// Durable promotion state for the review engine's `dev` -> `main` gate
// (plans 07 and 12).
//
// This module owns the scheduler-side half of the promotion contract only:
// immutable signed report envelopes, explicit maintainer approvals, recorded
// carry-forward comparisons, approval revocations and authenticated
// event-delivery replay records. It never talks to GitHub, holds no token and
// never publishes a check or a comment. A separate GitHub-side controller is
// expected to authenticate the event/approver, parse the command and pass the
// resulting facts in; report provenance, evidence truth and external
// authorization freshness remain that controller's responsibility.
//
// The report schema and reviewed-input fingerprint are owned by
// `promotion-report.ts`. This store never rebuilds either: it persists the
// exact signed envelope, uses `promotionReportDigest(report)` for the report
// digest and treats `report.reviewedRelevantInputFingerprint` as the
// authoritative approval/carry-forward identity. Protected enrollment is
// required; every append/use path calls the shared signed-envelope verifier
// with pinned report ID/digest and independently supplied current state. A
// valid signature proves possession of an enrolled key only, never evidence
// truth or a promotion authorization by itself.
//
// Invariants enforced here, not in callers:
//   * every report/approval/revocation/comparison/delivery is append-only
//     (SQLite triggers reject UPDATE/DELETE),
//   * rows are identified by unique content-addressed IDs/digests; an
//     identical retry is idempotent and a conflicting duplicate is rejected,
//   * a report's canonical envelope is preserved byte-for-byte as stored
//     canonical JSON, including its detached signature,
//   * a report is accepted only when target-scoped enrollment verifies the
//     signature and the caller-supplied current state, and every later use
//     re-verifies with pinned report ID/digest,
//   * an approval binds one report ID/digest and one reviewed fingerprint and
//     is rejected for unknown, stale, invalid or expired reports,
//   * a changed candidate/base never implicitly carries an approval: a
//     recorded comparison must explicitly match the fresh report's
//     fingerprint, target, evidence and policy before authorization uses it,
//   * revocations and expiry are checked whenever an approval is used,
//   * event deliveries accept only trusted dev push/dispatch/recovery source,
//     event-kind, authentication-method and ref combinations, plus an
//     authenticated merge_group delivery bound to the exact ephemeral queue
//     head ref and base SHA; delivery identity excludes the receipt clock and
//     cross-ID dedup requires an explicit deterministic coalescing key,
//   * per-target leases are acquired/renewed/released atomically under
//     BEGIN IMMEDIATE, carry a durable monotonic fencing token and expire so a
//     crashed holder can be replaced; stale holders are rejected,
//   * delivery completion is append-only, keyed by the authenticated event,
//     and impossible without the live matching target lease/fencing token; a
//     replay reports completed only after that success record exists,
//   * all domain clocks are caller-supplied; this module never reads the
//     system clock.

import { Database } from 'bun:sqlite';
import {
  PROMOTION_REPORT_ENVELOPE_KIND,
  PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION,
  PROMOTION_REPORT_SIGNATURE_ALGORITHM,
  PROMOTION_REPORT_SIGNATURE_DOMAIN,
  promotionReportDigest,
  verifyPromotionReportEnvelope,
  verifyPromotionReportEnvelopePreflight,
  type PromotionCurrentState,
  type PromotionReport,
  type PromotionReportEnvelope,
  type PromotionReportEnvelopeVerification,
  type PromotionReportStatus,
  type PromotionSignerEnrollment,
  type PromotionTarget,
  type PromotionVerdictReference,
  type PromotionVerificationOptions,
} from './promotion-report';
import { canonicalJson } from './publisher';
import { sha256Hex } from './paths';

export type {
  PromotionReport,
  PromotionReportEnvelope,
  PromotionReportStatus,
  PromotionTarget,
} from './promotion-report';

/** Exact attribution every approval row carries (plan 07 attribution contract). */
export function promotionApprovalAttribution(
  login: string,
  reportId: string,
  fingerprint: string,
): string {
  return (
    `Approved by @${login} on report ${reportId} fingerprint ${fingerprint}; ` +
    'the approver relied on the agent report and did not independently verify ' +
    'each claim; this is not a GitHub code review and not an independent second review.'
  );
}

export class PromotionStoreError extends Error {
  readonly code: PromotionStoreErrorCode;

  constructor(code: PromotionStoreErrorCode, message: string) {
    super(message);
    this.name = 'PromotionStoreError';
    this.code = code;
  }
}

export type PromotionStoreErrorCode =
  | 'INVALID_INPUT'
  | 'CONFLICTING_REPORT_ID'
  | 'CONFLICTING_REPORT_DIGEST'
  | 'CONFLICTING_REPORT_ENVELOPE'
  | 'CONFLICTING_APPROVAL_ID'
  | 'CONFLICTING_APPROVAL_COMMENT'
  | 'CONFLICTING_REVOCATION'
  | 'CONFLICTING_COMPARISON'
  | 'CONFLICTING_DELIVERY'
  | 'UNKNOWN_REPORT'
  | 'UNKNOWN_APPROVAL'
  | 'REPORT_NOT_CURRENT'
  | 'REPORT_EXPIRED'
  | 'APPROVAL_EXPIRED'
  | 'APPROVAL_REVOKED'
  | 'REPORT_DIGEST_MISMATCH'
  | 'FINGERPRINT_MISMATCH'
  | 'TARGET_MISMATCH'
  | 'UNAUTHENTICATED_DELIVERY'
  | 'UNTRUSTED_DELIVERY'
  | 'COALESCING_KEY_REQUIRED'
  | 'REPORT_VERIFICATION_FAILED'
  | 'INCOMPATIBLE_SCHEMA'
  | 'LEASE_HELD'
  | 'LEASE_NOT_HELD'
  | 'LEASE_EXPIRED'
  | 'STALE_LEASE'
  | 'UNKNOWN_DELIVERY'
  | 'CONFLICTING_COMPLETION'
  | 'INVALID_CLOCK';

export type PromotionEffectiveReportStatus = PromotionReportStatus | 'unknown';

export interface PromotionReportRecord {
  reportId: string;
  /** `promotionReportDigest(report)` over the exact canonical report bytes. */
  reportDigest: string;
  /** SHA-256 of the exact canonical envelope bytes, including the signature. */
  envelopeDigest: string;
  /** Authoritative `report.reviewedRelevantInputFingerprint`. */
  reviewedRelevantInputFingerprint: string;
  target: PromotionTarget;
  candidateRevision: string;
  baseRevision: string;
  status: PromotionReportStatus;
  statusReason: string;
  createdAtIso: string;
  expiresAtIso: string;
  createdAtMs: number;
  expiresAtMs: number;
  /** Exact signed report envelope preserved as supplied (canonicalized only). */
  envelope: PromotionReportEnvelope;
  report: PromotionReport;
}

export interface PromotionActor {
  /** GitHub numeric user ID; positive safe integer. */
  numericId: number;
  login: string;
  /** Permission read from GitHub at approval time. */
  permission: 'maintain' | 'admin';
  /** Only human `User` actors are accepted here. */
  kind: 'user';
}

export interface PromotionApprovalInput {
  approvalId: string;
  /** Report whose exact bytes and fingerprint were approved. */
  reportId: string;
  reportDigest: string;
  reviewedRelevantInputFingerprint: string;
  actor: PromotionActor;
  /** GitHub issue-comment ID that carried the exact approval command. */
  sourceCommentId: string | number;
  /** SHA-256 of the canonical approval command text. */
  commandDigest: string;
  approvedAtMs: number;
  /** Null means authorization lives until explicitly revoked. */
  expiresAtMs: number | null;
  attributionVersion: string;
}

export interface PromotionApprovalPayload {
  approvalId: string;
  reportId: string;
  reportDigest: string;
  reviewedRelevantInputFingerprint: string;
  target: PromotionTarget;
  candidateRevision: string;
  baseRevision: string;
  actor: PromotionActor;
  sourceCommentId: string;
  commandDigest: string;
  approvedAtMs: number;
  expiresAtMs: number | null;
  attributionVersion: string;
  attribution: string;
}

export interface PromotionApprovalRecord extends PromotionApprovalPayload {
  /** SHA-256 over canonical JSON of the approval payload. */
  approvalDigest: string;
}

export interface PromotionApprovalRevocationInput {
  revocationId: string;
  approvalId: string;
  reason: string;
  revokedAtMs: number;
  /** Caller-authenticated operator identity; no GitHub call is made here. */
  actor: {
    numericId: number;
    login: string;
    kind: 'user';
  };
}

export interface PromotionApprovalRevocationPayload {
  revocationId: string;
  approvalId: string;
  reason: string;
  revokedAtMs: number;
  actor: {
    numericId: number;
    login: string;
    kind: 'user';
  };
}

export interface PromotionApprovalRevocationRecord extends PromotionApprovalRevocationPayload {
  revocationDigest: string;
}

export interface PromotionCarryForwardInput {
  comparisonId: string;
  approvalId: string;
  /** Fresh report being bound to the current candidate/base. */
  reportId: string;
  /** Caller-supplied comparison clock. */
  comparedAtMs: number;
  /** Independently supplied current state; never derived from the report. */
  current: PromotionCurrentState;
}

/**
 * Exact field-level comparison. Values are copied from the signed reports;
 * this is not a second fingerprint algorithm.
 */
export interface PromotionCarryForwardComparisonPayload {
  comparisonId: string;
  approvalId: string;
  targetReportId: string;
  /** Report the approval originally authorized, for provenance. */
  approvalReportId: string;
  approvalReportDigest: string;
  targetReportDigest: string;
  approvalTarget: PromotionTarget;
  target: PromotionTarget;
  approvedFingerprint: string;
  targetFingerprint: string;
  approvalRelevantInputFingerprint: string;
  targetRelevantInputFingerprint: string;
  approvalEvidenceDigest: string;
  targetEvidenceDigest: string;
  approvalMetadataSha256: string;
  targetMetadataSha256: string;
  approvalBundleVersion: string;
  targetBundleVersion: string;
  approvalBundleSha256: string;
  targetBundleSha256: string;
  approvalTargetFingerprint: string;
  targetTargetFingerprint: string;
  approvalSourceClosureFingerprint: string;
  targetSourceClosureFingerprint: string;
  approvalValidationStatus: string;
  targetValidationStatus: string;
  approvalValidatorVersion: string;
  targetValidatorVersion: string;
  approvalValidatorDigest: string;
  targetValidatorDigest: string;
  approvalValidationResultDigest: string;
  targetValidationResultDigest: string;
  approvalResearchStatus: string;
  targetResearchStatus: string;
  approvalResearchAgent: string;
  targetResearchAgent: string;
  approvalResearchResultSha256: string;
  targetResearchResultSha256: string;
  approvalResearchVerdictRefs: readonly PromotionVerdictReference[];
  targetResearchVerdictRefs: readonly PromotionVerdictReference[];
  approvalEngineVersion: string;
  targetEngineVersion: string;
  approvalEngineDigest: string;
  targetEngineDigest: string;
  approvalPromptPolicyDigest: string;
  targetPromptPolicyDigest: string;
  approvalSchemaPolicyDigest: string;
  targetSchemaPolicyDigest: string;
  approvalModelConfigDigest: string;
  targetModelConfigDigest: string;
  approvalEnforcementPolicyDigest: string;
  targetEnforcementPolicyDigest: string;
  approvalPermission: 'maintain' | 'admin';
  revoked: boolean;
  approvalExpired: boolean;
  reportStatus: PromotionEffectiveReportStatus;
  reportStatusReason: string | null;
  comparedAtMs: number;
  result: 'match' | 'mismatch';
  reasons: string[];
}

export interface PromotionCarryForwardComparisonRecord extends PromotionCarryForwardComparisonPayload {
  comparisonDigest: string;
}

export interface PromotionCarryForwardResult {
  /** True only when the recorded comparison matched and the approval is live. */
  carried: boolean;
  record: PromotionCarryForwardComparisonRecord;
}

export type PromotionEventSource =
  'webhook' | 'workflow' | 'operator' | 'recovery';

export type PromotionEventKind =
  'push' | 'dispatch' | 'recovery' | 'schedule' | 'merge_group';

export type PromotionEventAuthenticationMethod =
  'hmac' | 'workflow-identity' | 'operator-dispatch' | 'recovery';

/** Exact merge-queue group base carried by an authenticated delivery. */
export interface PromotionMergeGroupMetadata {
  readonly baseRef: string;
  readonly baseSha: string;
}

export interface PromotionEventDeliveryInput {
  /** Authenticated delivery ID (for example GitHub's `X-GitHub-Delivery`). */
  deliveryId: string;
  source: PromotionEventSource;
  eventKind: PromotionEventKind;
  repository: string;
  /** Fully qualified ref, for example `refs/heads/dev`. */
  ref: string;
  /** Independently resolved revision, never the event payload's SHA. */
  resolvedRevision: string;
  /** SHA-256 of the authenticated payload bytes. */
  payloadDigest: string;
  /**
   * Optional deterministic event key (for example a digest over repository,
   * ref, resolved revision, detector version and relevant-input digest).
   * Fresh delivery IDs are recorded separately unless this key proves the same
   * event; a matching key with different authenticated bytes is rejected.
   */
  coalescingKey?: string | null;
  /**
   * Required for `merge_group` and rejected for every other event kind.
   * Present only on merge-queue deliveries so push replay identities and
   * digests remain byte-for-byte unchanged.
   */
  mergeGroup?: PromotionMergeGroupMetadata;
  authentication: {
    /** Must be exactly true; unauthenticated events are rejected. */
    authenticated: boolean;
    method: PromotionEventAuthenticationMethod;
    /** SHA-256 of the authentication evidence (never a token). */
    evidenceDigest: string;
  };
  receivedAtMs: number;
}

export interface PromotionEventDeliveryPayload {
  deliveryId: string;
  source: PromotionEventSource;
  eventKind: PromotionEventKind;
  repository: string;
  ref: string;
  resolvedRevision: string;
  payloadDigest: string;
  coalescingKey: string | null;
  mergeGroup?: PromotionMergeGroupMetadata;
  authentication: {
    authenticated: true;
    method: PromotionEventAuthenticationMethod;
    evidenceDigest: string;
  };
  receivedAtMs: number;
}

export interface PromotionEventDeliveryRecord extends PromotionEventDeliveryPayload {
  /** Stable identity digest; excludes the receipt clock. */
  deliveryDigest: string;
}

export interface PromotionEventDeliveryResult {
  /** False for an idempotent replay of the same authenticated delivery. */
  recorded: boolean;
  duplicate: boolean;
  /** Why an unrecorded delivery was treated as a duplicate. */
  deduplicatedBy: 'delivery-id' | 'coalescing-key' | null;
  /** True only after work for this event has been durably completed. */
  completed: boolean;
  record: PromotionEventDeliveryRecord;
}

export interface PromotionTargetLease {
  target: PromotionTarget;
  holderId: string;
  fencingToken: number;
  acquiredAtMs: number;
  updatedAtMs: number;
  expiresAtMs: number;
}

export interface PromotionAcquireLeaseInput {
  target: PromotionTarget;
  holderId: string;
  leaseMs: number;
  nowMs: number;
}

export interface PromotionRenewLeaseInput {
  target: PromotionTarget;
  holderId: string;
  fencingToken: number;
  leaseMs: number;
  nowMs: number;
}

export interface PromotionReleaseLeaseInput {
  target: PromotionTarget;
  holderId: string;
  fencingToken: number;
  nowMs: number;
}

export interface PromotionEventDeliveryCompletionInput {
  deliveryId: string;
  completionId: string;
  completedAtMs: number;
  /** SHA-256 of the exact successful work result. */
  resultDigest: string;
  /** Promotion target whose lease fences this completion. */
  target: PromotionTarget;
  holderId: string;
  fencingToken: number;
}

export interface PromotionEventDeliveryCompletionRecord {
  completionId: string;
  completionDigest: string;
  deliveryId: string;
  workKey: string;
  coalescingKey: string | null;
  target: PromotionTarget;
  holderId: string;
  fencingToken: number;
  completedAtMs: number;
  resultDigest: string;
}

export interface PromotionDecisionInput {
  reportId: string;
  /** When supplied, only that approval (direct or recorded carry-forward) is used. */
  approvalId?: string;
  nowMs: number;
  /** Independently supplied current state; never derived from the report. */
  current: PromotionCurrentState;
}

export interface PromotionDecision {
  authorized: boolean;
  /** `AUTHORIZED` or a stable machine-readable refusal code. */
  reason: string;
  reasons: string[];
  reportId: string | null;
  reportDigest: string | null;
  reviewedRelevantInputFingerprint: string | null;
  reportStatus: PromotionEffectiveReportStatus;
  approvalId: string | null;
  approvalDigest: string | null;
  mode: 'direct' | 'carried-forward' | null;
  comparisonId: string | null;
  actor: PromotionActor | null;
  attribution: string | null;
}

export interface PromotionStoreOptions {
  /** Protected signer enrollment; verification fails closed without it. */
  enrollment: PromotionSignerEnrollment;
  /** Explicit migration clock for SQLite bookkeeping; default 0. */
  migrationNowMs?: number;
}

const ID = /^[A-Za-z0-9][A-Za-z0-9._:-]{0,127}$/;
const REPOSITORY =
  /^[A-Za-z0-9][A-Za-z0-9_.-]{0,99}\/[A-Za-z0-9][A-Za-z0-9_.-]{0,99}$/;
const BRANCH = /^[A-Za-z0-9][A-Za-z0-9._/-]{0,254}$/;
const CHANNEL = /^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$/;
const REVISION = /^[0-9a-f]{40}$/;
const SHA256 = /^[0-9a-f]{64}$/;
const LOGIN = /^[A-Za-z0-9](?:[A-Za-z0-9-]{0,38})$/;
const COALESCING_KEY = /^[A-Za-z0-9][A-Za-z0-9._:-]{0,199}$/;
const TRUSTED_CANDIDATE_REF = 'refs/heads/dev';
const TRUSTED_MERGE_GROUP_BASE_REF = 'refs/heads/main';
const MERGE_GROUP_REF_PREFIX = 'refs/heads/gh-readonly-queue/main/pr-';

const REPORT_STATUSES: readonly PromotionReportStatus[] = [
  'current',
  'stale',
  'invalid',
  'error',
];

const EVENT_SOURCES: readonly PromotionEventSource[] = [
  'webhook',
  'workflow',
  'operator',
  'recovery',
];

const EVENT_KINDS: readonly PromotionEventKind[] = [
  'push',
  'dispatch',
  'recovery',
  'schedule',
  'merge_group',
];

const AUTH_METHODS: readonly PromotionEventAuthenticationMethod[] = [
  'hmac',
  'workflow-identity',
  'operator-dispatch',
  'recovery',
];

const MIGRATIONS: readonly string[] = [
  `
  CREATE TABLE promotion_reports (
    report_id TEXT PRIMARY KEY,
    report_digest TEXT NOT NULL UNIQUE,
    envelope_digest TEXT NOT NULL UNIQUE,
    reviewed_relevant_input_fingerprint TEXT NOT NULL,
    repository TEXT NOT NULL,
    candidate_branch TEXT NOT NULL,
    base_branch TEXT NOT NULL,
    channel TEXT NOT NULL,
    candidate_revision TEXT NOT NULL,
    base_revision TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('current', 'stale', 'invalid', 'error')),
    status_reason TEXT NOT NULL,
    created_at_ms INTEGER NOT NULL,
    expires_at_ms INTEGER NOT NULL,
    created_at_iso TEXT NOT NULL,
    expires_at_iso TEXT NOT NULL,
    envelope_json TEXT NOT NULL
  );
  CREATE INDEX promotion_reports_by_target
    ON promotion_reports (repository, base_branch, channel, created_at_ms);

  CREATE TABLE promotion_approvals (
    approval_id TEXT PRIMARY KEY,
    approval_digest TEXT NOT NULL UNIQUE,
    report_id TEXT NOT NULL REFERENCES promotion_reports (report_id) ON DELETE RESTRICT,
    report_digest TEXT NOT NULL,
    reviewed_relevant_input_fingerprint TEXT NOT NULL,
    repository TEXT NOT NULL,
    candidate_branch TEXT NOT NULL,
    base_branch TEXT NOT NULL,
    channel TEXT NOT NULL,
    candidate_revision TEXT NOT NULL,
    base_revision TEXT NOT NULL,
    actor_numeric_id INTEGER NOT NULL CHECK (actor_numeric_id > 0),
    actor_login TEXT NOT NULL,
    actor_permission TEXT NOT NULL CHECK (actor_permission IN ('maintain', 'admin')),
    actor_kind TEXT NOT NULL CHECK (actor_kind = 'user'),
    source_comment_id TEXT NOT NULL,
    command_digest TEXT NOT NULL,
    approved_at_ms INTEGER NOT NULL,
    expires_at_ms INTEGER,
    attribution_version TEXT NOT NULL,
    attribution_text TEXT NOT NULL,
    approval_json TEXT NOT NULL
  );
  CREATE INDEX promotion_approvals_by_report ON promotion_approvals (report_id, approved_at_ms);
  CREATE UNIQUE INDEX promotion_approvals_by_comment
    ON promotion_approvals (repository, source_comment_id);

  CREATE TABLE promotion_approval_revocations (
    revocation_id TEXT PRIMARY KEY,
    revocation_digest TEXT NOT NULL UNIQUE,
    approval_id TEXT NOT NULL UNIQUE
      REFERENCES promotion_approvals (approval_id) ON DELETE RESTRICT,
    reason TEXT NOT NULL,
    revoked_at_ms INTEGER NOT NULL,
    actor_numeric_id INTEGER NOT NULL CHECK (actor_numeric_id > 0),
    actor_login TEXT NOT NULL,
    revocation_json TEXT NOT NULL
  );

  CREATE TABLE promotion_carry_forward_comparisons (
    comparison_id TEXT PRIMARY KEY,
    comparison_digest TEXT NOT NULL UNIQUE,
    approval_id TEXT NOT NULL REFERENCES promotion_approvals (approval_id) ON DELETE RESTRICT,
    target_report_id TEXT NOT NULL REFERENCES promotion_reports (report_id) ON DELETE RESTRICT,
    result TEXT NOT NULL CHECK (result IN ('match', 'mismatch')),
    reasons_json TEXT NOT NULL,
    compared_at_ms INTEGER NOT NULL,
    comparison_json TEXT NOT NULL,
    UNIQUE (approval_id, target_report_id)
  );
  CREATE INDEX promotion_comparisons_by_report
    ON promotion_carry_forward_comparisons (target_report_id, compared_at_ms);

  CREATE TABLE promotion_event_deliveries (
    delivery_id TEXT PRIMARY KEY,
    delivery_digest TEXT NOT NULL UNIQUE,
    source TEXT NOT NULL CHECK (source IN ('webhook', 'workflow', 'operator', 'recovery')),
    event_kind TEXT NOT NULL CHECK (event_kind IN ('push', 'dispatch', 'recovery', 'schedule')),
    repository TEXT NOT NULL,
    ref TEXT NOT NULL,
    resolved_revision TEXT NOT NULL,
    payload_digest TEXT NOT NULL,
    coalescing_key TEXT,
    coalesce_digest TEXT NOT NULL,
    authentication_method TEXT NOT NULL CHECK
      (authentication_method IN ('hmac', 'workflow-identity', 'operator-dispatch', 'recovery')),
    authentication_digest TEXT NOT NULL,
    authenticated INTEGER NOT NULL CHECK (authenticated = 1),
    received_at_ms INTEGER NOT NULL,
    delivery_json TEXT NOT NULL
  );
  CREATE UNIQUE INDEX promotion_event_deliveries_coalescing
    ON promotion_event_deliveries (coalescing_key)
    WHERE coalescing_key IS NOT NULL;

  CREATE TABLE promotion_target_leases (
    repository TEXT NOT NULL,
    candidate_branch TEXT NOT NULL,
    base_branch TEXT NOT NULL,
    channel TEXT NOT NULL,
    holder_id TEXT NOT NULL,
    fencing_token INTEGER NOT NULL CHECK (fencing_token > 0),
    acquired_at_ms INTEGER NOT NULL,
    updated_at_ms INTEGER NOT NULL,
    expires_at_ms INTEGER NOT NULL,
    PRIMARY KEY (repository, candidate_branch, base_branch, channel)
  );

  CREATE TABLE promotion_lease_counter (
    name TEXT PRIMARY KEY,
    value INTEGER NOT NULL
  );
  INSERT INTO promotion_lease_counter (name, value) VALUES ('fencing', 0);

  CREATE TABLE promotion_event_delivery_completions (
    completion_id TEXT PRIMARY KEY,
    completion_digest TEXT NOT NULL UNIQUE,
    work_key TEXT NOT NULL UNIQUE,
    delivery_id TEXT NOT NULL
      REFERENCES promotion_event_deliveries (delivery_id) ON DELETE RESTRICT,
    coalescing_key TEXT,
    repository TEXT NOT NULL,
    candidate_branch TEXT NOT NULL,
    base_branch TEXT NOT NULL,
    channel TEXT NOT NULL,
    holder_id TEXT NOT NULL,
    fencing_token INTEGER NOT NULL CHECK (fencing_token > 0),
    completed_at_ms INTEGER NOT NULL,
    result_digest TEXT NOT NULL,
    completion_json TEXT NOT NULL
  );

  CREATE TRIGGER promotion_reports_append_only_update
    BEFORE UPDATE ON promotion_reports
    BEGIN SELECT RAISE(ABORT, 'promotion reports are append-only'); END;
  CREATE TRIGGER promotion_reports_append_only_delete
    BEFORE DELETE ON promotion_reports
    BEGIN SELECT RAISE(ABORT, 'promotion reports are append-only'); END;

  CREATE TRIGGER promotion_approvals_append_only_update
    BEFORE UPDATE ON promotion_approvals
    BEGIN SELECT RAISE(ABORT, 'promotion approvals are append-only'); END;
  CREATE TRIGGER promotion_approvals_append_only_delete
    BEFORE DELETE ON promotion_approvals
    BEGIN SELECT RAISE(ABORT, 'promotion approvals are append-only'); END;

  CREATE TRIGGER promotion_revocations_append_only_update
    BEFORE UPDATE ON promotion_approval_revocations
    BEGIN SELECT RAISE(ABORT, 'promotion revocations are append-only'); END;
  CREATE TRIGGER promotion_revocations_append_only_delete
    BEFORE DELETE ON promotion_approval_revocations
    BEGIN SELECT RAISE(ABORT, 'promotion revocations are append-only'); END;

  CREATE TRIGGER promotion_comparisons_append_only_update
    BEFORE UPDATE ON promotion_carry_forward_comparisons
    BEGIN SELECT RAISE(ABORT, 'promotion comparisons are append-only'); END;
  CREATE TRIGGER promotion_comparisons_append_only_delete
    BEFORE DELETE ON promotion_carry_forward_comparisons
    BEGIN SELECT RAISE(ABORT, 'promotion comparisons are append-only'); END;

  CREATE TRIGGER promotion_deliveries_append_only_update
    BEFORE UPDATE ON promotion_event_deliveries
    BEGIN SELECT RAISE(ABORT, 'promotion event deliveries are append-only'); END;
  CREATE TRIGGER promotion_deliveries_append_only_delete
    BEFORE DELETE ON promotion_event_deliveries
    BEGIN SELECT RAISE(ABORT, 'promotion event deliveries are append-only'); END;

  CREATE TRIGGER promotion_completions_append_only_update
    BEFORE UPDATE ON promotion_event_delivery_completions
    BEGIN SELECT RAISE(ABORT, 'promotion delivery completions are append-only'); END;
  CREATE TRIGGER promotion_completions_append_only_delete
    BEFORE DELETE ON promotion_event_delivery_completions
    BEGIN SELECT RAISE(ABORT, 'promotion delivery completions are append-only'); END;
  `,
  `
  CREATE TABLE promotion_event_deliveries_v2 (
    delivery_id TEXT PRIMARY KEY,
    delivery_digest TEXT NOT NULL UNIQUE,
    source TEXT NOT NULL CHECK (source IN ('webhook', 'workflow', 'operator', 'recovery')),
    event_kind TEXT NOT NULL CHECK (event_kind IN ('push', 'dispatch', 'recovery', 'schedule', 'merge_group')),
    repository TEXT NOT NULL,
    ref TEXT NOT NULL,
    resolved_revision TEXT NOT NULL,
    payload_digest TEXT NOT NULL,
    coalescing_key TEXT,
    coalesce_digest TEXT NOT NULL,
    authentication_method TEXT NOT NULL CHECK
      (authentication_method IN ('hmac', 'workflow-identity', 'operator-dispatch', 'recovery')),
    authentication_digest TEXT NOT NULL,
    authenticated INTEGER NOT NULL CHECK (authenticated = 1),
    received_at_ms INTEGER NOT NULL,
    delivery_json TEXT NOT NULL
  );

  CREATE TABLE promotion_event_delivery_completions_v2 (
    completion_id TEXT PRIMARY KEY,
    completion_digest TEXT NOT NULL UNIQUE,
    work_key TEXT NOT NULL UNIQUE,
    delivery_id TEXT NOT NULL
      REFERENCES promotion_event_deliveries_v2 (delivery_id) ON DELETE RESTRICT,
    coalescing_key TEXT,
    repository TEXT NOT NULL,
    candidate_branch TEXT NOT NULL,
    base_branch TEXT NOT NULL,
    channel TEXT NOT NULL,
    holder_id TEXT NOT NULL,
    fencing_token INTEGER NOT NULL CHECK (fencing_token > 0),
    completed_at_ms INTEGER NOT NULL,
    result_digest TEXT NOT NULL,
    completion_json TEXT NOT NULL
  );

  INSERT INTO promotion_event_deliveries_v2 (
    delivery_id, delivery_digest, source, event_kind, repository, ref,
    resolved_revision, payload_digest, coalescing_key, coalesce_digest,
    authentication_method, authentication_digest, authenticated,
    received_at_ms, delivery_json
  )
  SELECT
    delivery_id, delivery_digest, source, event_kind, repository, ref,
    resolved_revision, payload_digest, coalescing_key, coalesce_digest,
    authentication_method, authentication_digest, authenticated,
    received_at_ms, delivery_json
  FROM promotion_event_deliveries;

  INSERT INTO promotion_event_delivery_completions_v2 (
    completion_id, completion_digest, work_key, delivery_id, coalescing_key,
    repository, candidate_branch, base_branch, channel, holder_id,
    fencing_token, completed_at_ms, result_digest, completion_json
  )
  SELECT
    completion_id, completion_digest, work_key, delivery_id, coalescing_key,
    repository, candidate_branch, base_branch, channel, holder_id,
    fencing_token, completed_at_ms, result_digest, completion_json
  FROM promotion_event_delivery_completions;

  DROP TRIGGER promotion_deliveries_append_only_update;
  DROP TRIGGER promotion_deliveries_append_only_delete;
  DROP TRIGGER promotion_completions_append_only_update;
  DROP TRIGGER promotion_completions_append_only_delete;
  DROP INDEX promotion_event_deliveries_coalescing;
  DROP TABLE promotion_event_delivery_completions;
  DROP TABLE promotion_event_deliveries;
  ALTER TABLE promotion_event_deliveries_v2 RENAME TO promotion_event_deliveries;
  ALTER TABLE promotion_event_delivery_completions_v2 RENAME TO promotion_event_delivery_completions;

  CREATE UNIQUE INDEX promotion_event_deliveries_coalescing
    ON promotion_event_deliveries (coalescing_key)
    WHERE coalescing_key IS NOT NULL;

  CREATE TRIGGER promotion_deliveries_append_only_update
    BEFORE UPDATE ON promotion_event_deliveries
    BEGIN SELECT RAISE(ABORT, 'promotion event deliveries are append-only'); END;
  CREATE TRIGGER promotion_deliveries_append_only_delete
    BEFORE DELETE ON promotion_event_deliveries
    BEGIN SELECT RAISE(ABORT, 'promotion event deliveries are append-only'); END;

  CREATE TRIGGER promotion_completions_append_only_update
    BEFORE UPDATE ON promotion_event_delivery_completions
    BEGIN SELECT RAISE(ABORT, 'promotion delivery completions are append-only'); END;
  CREATE TRIGGER promotion_completions_append_only_delete
    BEFORE DELETE ON promotion_event_delivery_completions
    BEGIN SELECT RAISE(ABORT, 'promotion delivery completions are append-only'); END;
  `,
];

function invalid(message: string): never {
  throw new PromotionStoreError('INVALID_INPUT', message);
}

const REQUIRED_SCHEMA_COLUMNS: Readonly<Record<string, readonly string[]>> = {
  promotion_reports: [
    'report_id',
    'report_digest',
    'envelope_digest',
    'reviewed_relevant_input_fingerprint',
    'repository',
    'candidate_branch',
    'base_branch',
    'channel',
    'candidate_revision',
    'base_revision',
    'status',
    'status_reason',
    'created_at_ms',
    'expires_at_ms',
    'created_at_iso',
    'expires_at_iso',
    'envelope_json',
  ],
  promotion_approvals: [
    'approval_id',
    'approval_digest',
    'report_id',
    'report_digest',
    'reviewed_relevant_input_fingerprint',
    'candidate_branch',
    'base_branch',
    'channel',
    'actor_numeric_id',
    'actor_login',
    'actor_permission',
    'actor_kind',
    'source_comment_id',
    'command_digest',
    'approved_at_ms',
    'expires_at_ms',
    'attribution_version',
    'attribution_text',
    'approval_json',
  ],
  promotion_approval_revocations: [
    'revocation_id',
    'revocation_digest',
    'approval_id',
    'reason',
    'revoked_at_ms',
    'revocation_json',
  ],
  promotion_carry_forward_comparisons: [
    'comparison_id',
    'comparison_digest',
    'approval_id',
    'target_report_id',
    'result',
    'reasons_json',
    'compared_at_ms',
    'comparison_json',
  ],
  promotion_event_deliveries: [
    'delivery_id',
    'delivery_digest',
    'source',
    'event_kind',
    'repository',
    'ref',
    'resolved_revision',
    'payload_digest',
    'coalescing_key',
    'coalesce_digest',
    'authentication_method',
    'authentication_digest',
    'authenticated',
    'received_at_ms',
    'delivery_json',
  ],
  promotion_target_leases: [
    'repository',
    'candidate_branch',
    'base_branch',
    'channel',
    'holder_id',
    'fencing_token',
    'acquired_at_ms',
    'updated_at_ms',
    'expires_at_ms',
  ],
  promotion_lease_counter: ['name', 'value'],
  promotion_event_delivery_completions: [
    'completion_id',
    'completion_digest',
    'work_key',
    'delivery_id',
    'coalescing_key',
    'repository',
    'candidate_branch',
    'base_branch',
    'channel',
    'holder_id',
    'fencing_token',
    'completed_at_ms',
    'result_digest',
    'completion_json',
  ],
};

const REQUIRED_SCHEMA_INDEXES: readonly string[] = [
  'promotion_approvals_by_comment',
  'promotion_event_deliveries_coalescing',
];

function isPlainObject(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

function assertRecord(
  value: unknown,
  label: string,
): asserts value is Record<string, unknown> {
  if (!isPlainObject(value)) invalid(`${label} must be an object`);
}

function assertText(
  value: unknown,
  label: string,
  maxLength = 500,
  allowEmpty = false,
): string {
  if (typeof value !== 'string' || (!allowEmpty && value.length === 0)) {
    invalid(`${label} must be a non-empty string`);
  }
  if (value.length > maxLength) {
    invalid(`${label} exceeds ${maxLength} characters`);
  }
  if (!value.isWellFormed() || value.includes('\0')) {
    invalid(`${label} must be well-formed text without NUL characters`);
  }
  return value;
}

function assertId(value: unknown, label: string): string {
  const id = assertText(value, label, 128);
  if (!ID.test(id)) {
    invalid(`${label} must match ${ID.source}: ${String(value)}`);
  }
  return id;
}

function assertRevision(value: unknown, label: string): string {
  if (typeof value !== 'string' || !REVISION.test(value)) {
    invalid(`${label} must be a full 40-character lowercase commit SHA`);
  }
  return value;
}

function assertDigest(value: unknown, label: string): string {
  if (typeof value !== 'string' || !SHA256.test(value)) {
    invalid(`${label} must be 64 lowercase hex characters`);
  }
  return value;
}

function assertRepository(value: unknown, label = 'repository'): string {
  if (typeof value !== 'string' || !REPOSITORY.test(value)) {
    invalid(`${label} must be a GitHub owner/name string: ${String(value)}`);
  }
  return value;
}

function assertBranch(value: unknown, label: string): string {
  if (typeof value !== 'string' || !BRANCH.test(value)) {
    invalid(`${label} must be a non-empty branch name: ${String(value)}`);
  }
  return value;
}

function assertRef(value: unknown, label: string): string {
  const ref = assertText(value, label, 300);
  if (!ref.startsWith('refs/'))
    invalid(`${label} must be a fully qualified ref`);
  return ref;
}

/**
 * A merge-queue head ref is the ephemeral `gh-readonly-queue/main/pr-<n>-<...>`
 * ref, never a normal branch. Exact ref identity is part of replay identity.
 */
function hasUnsafeRefCharacter(value: string): boolean {
  for (const character of value) {
    const code = character.codePointAt(0) ?? 0;
    if (code <= 0x20 || code === 0x7f) return true;
    if ('~^:?*[\\'.includes(character)) return true;
  }
  return false;
}

function isTrustedMergeGroupRef(ref: string): boolean {
  if (!ref.startsWith(MERGE_GROUP_REF_PREFIX)) return false;
  const rest = ref.slice(MERGE_GROUP_REF_PREFIX.length);
  const separator = rest.indexOf('-');
  if (separator <= 0) return false;
  const prNumber = rest.slice(0, separator);
  const branch = rest.slice(separator + 1);
  if (!/^[1-9][0-9]{0,19}$/.test(prNumber)) return false;
  if (!/^[A-Za-z0-9][A-Za-z0-9._/-]{0,240}$/.test(branch)) return false;
  return (
    !branch.includes('..') &&
    !branch.includes('//') &&
    !branch.includes('@{') &&
    !branch.endsWith('/') &&
    !branch.endsWith('.') &&
    !branch.endsWith('.lock') &&
    !hasUnsafeRefCharacter(branch)
  );
}

function assertClock(value: unknown, label: string): number {
  if (!Number.isSafeInteger(value) || (value as number) < 0) {
    throw new PromotionStoreError(
      'INVALID_CLOCK',
      `${label} must be a non-negative safe integer: ${String(value)}`,
    );
  }
  return value as number;
}

function assertPositiveInteger(value: unknown, label: string): number {
  if (!Number.isSafeInteger(value) || (value as number) <= 0) {
    invalid(`${label} must be a positive safe integer: ${String(value)}`);
  }
  return value as number;
}

function assertTarget(value: unknown): PromotionTarget {
  assertRecord(value, 'target');
  const repository = assertRepository(value.repository, 'target.repository');
  if (typeof value.channel !== 'string' || !CHANNEL.test(value.channel)) {
    invalid(`target.channel must match ${CHANNEL.source}`);
  }
  return {
    repository,
    candidateBranch: assertBranch(
      value.candidateBranch,
      'target.candidateBranch',
    ),
    baseBranch: assertBranch(value.baseBranch, 'target.baseBranch'),
    channel: value.channel,
  };
}

function assertActor(value: unknown): PromotionActor {
  assertRecord(value, 'actor');
  if (value.kind !== 'user') {
    invalid("actor.kind must be 'user'; bot/app/workflow actors are rejected");
  }
  const login = assertText(value.login, 'actor.login', 39);
  if (!LOGIN.test(login) || login.endsWith('[bot]')) {
    invalid(`actor.login is not a human GitHub login: ${login}`);
  }
  if (value.permission !== 'maintain' && value.permission !== 'admin') {
    invalid("actor.permission must be 'maintain' or 'admin'");
  }
  return {
    numericId: assertPositiveInteger(value.numericId, 'actor.numericId'),
    login,
    permission: value.permission,
    kind: 'user',
  };
}

function sortStrings(values: readonly string[]): string[] {
  return [...values].sort((left, right) =>
    left < right ? -1 : left > right ? 1 : 0,
  );
}

function targetsEqual(left: PromotionTarget, right: PromotionTarget): boolean {
  return (
    left.repository === right.repository &&
    left.candidateBranch === right.candidateBranch &&
    left.baseBranch === right.baseBranch &&
    left.channel === right.channel
  );
}

function sameVerdictRefs(left: unknown, right: unknown): boolean {
  if (!Array.isArray(left) || !Array.isArray(right)) return false;
  if (left.length !== right.length) return false;
  for (let index = 0; index < left.length; index++) {
    const leftRef = left[index];
    const rightRef = right[index];
    if (!isPlainObject(leftRef) || !isPlainObject(rightRef)) return false;
    if (leftRef.id !== rightRef.id || leftRef.digest !== rightRef.digest) {
      return false;
    }
  }
  return true;
}

function currentStateForReport(report: PromotionReport): PromotionCurrentState {
  return {
    target: report.target,
    candidateRevision: report.candidateRevision,
    baseRevision: report.baseRevision,
    intendedUse: report.intendedUse,
    reviewProvider: report.reviewProvider,
    relevantInputFingerprint: report.relevantInputFingerprint,
    reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
    metadataSha256: report.metadata.sha256,
    bundleVersion: report.bundle.version,
    bundleSha256: report.bundle.sha256,
    targetFingerprint: report.targetFingerprint,
    sourceClosureFingerprint: report.sourceClosure.fingerprint,
  };
}

function sameResearch(
  left: PromotionReport['research'],
  right: PromotionReport['research'],
): boolean {
  return (
    left.status === right.status &&
    left.agent === right.agent &&
    left.resultSha256 === right.resultSha256 &&
    sameVerdictRefs(left.verdictRefs, right.verdictRefs)
  );
}

function parseJsonRecord(
  value: string,
  label: string,
): Record<string, unknown> {
  let parsed: unknown;
  try {
    parsed = JSON.parse(value);
  } catch {
    throw new Error(`corrupt promotion store: ${label} is not valid JSON`);
  }
  if (!isPlainObject(parsed)) {
    throw new Error(`corrupt promotion store: ${label} is not an object`);
  }
  return parsed;
}

interface PreparedEnvelope {
  envelope: PromotionReportEnvelope;
  report: PromotionReport;
  reportDigest: string;
  envelopeDigest: string;
  envelopeJson: string;
  createdAtMs: number;
  expiresAtMs: number;
}

/**
 * Structural guard only. Signature authenticity and report freshness are the
 * caller's responsibility; this store cannot verify either.
 */
function prepareEnvelope(value: unknown): PreparedEnvelope {
  assertRecord(value, 'promotion report envelope');
  if (value.schemaVersion !== PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION) {
    invalid('promotion report envelope schemaVersion is not supported');
  }
  if (value.kind !== PROMOTION_REPORT_ENVELOPE_KIND) {
    invalid('promotion report envelope kind is not recognized');
  }
  assertRecord(value.report, 'promotion report');
  assertRecord(value.signature, 'promotion report signature');
  if (value.signature.algorithm !== PROMOTION_REPORT_SIGNATURE_ALGORITHM) {
    invalid('promotion report signature algorithm is not recognized');
  }
  if (value.signature.domain !== PROMOTION_REPORT_SIGNATURE_DOMAIN) {
    invalid('promotion report signature domain is not recognized');
  }
  assertText(value.signature.signerId, 'signature.signerId', 256);
  assertDigest(value.signature.publicKeySha256, 'signature.publicKeySha256');
  assertText(value.signature.signatureBase64, 'signature.signatureBase64', 512);

  const report = value.report as unknown as PromotionReport;
  assertText(report.reportId, 'report.reportId', 128);
  assertTarget(report.target);
  assertRevision(report.candidateRevision, 'report.candidateRevision');
  assertRevision(report.baseRevision, 'report.baseRevision');
  assertDigest(
    report.reviewedRelevantInputFingerprint,
    'report.reviewedRelevantInputFingerprint',
  );
  if (!REPORT_STATUSES.includes(report.status)) {
    invalid(`report status must be one of ${REPORT_STATUSES.join(', ')}`);
  }
  assertText(report.statusReason, 'report.statusReason', 200);
  const createdAtIso = assertText(
    report.createdAtIso,
    'report.createdAtIso',
    100,
  );
  const expiresAtIso = assertText(
    report.expiresAtIso,
    'report.expiresAtIso',
    100,
  );
  const createdAtMs = Date.parse(createdAtIso);
  const expiresAtMs = Date.parse(expiresAtIso);
  if (!Number.isFinite(createdAtMs) || !Number.isFinite(expiresAtMs)) {
    invalid('report creation/expiry timestamps must be ISO-8601 UTC');
  }
  if (expiresAtMs <= createdAtMs) {
    invalid('report expiresAtIso must be after createdAtIso');
  }

  let reportDigest: string;
  let envelopeDigest: string;
  let envelopeJson: string;
  try {
    reportDigest = promotionReportDigest(report);
    envelopeJson = canonicalJson(value);
    envelopeDigest = sha256Hex(envelopeJson);
  } catch (error) {
    invalid(
      `promotion report envelope cannot be canonicalized: ${
        error instanceof Error ? error.message : String(error)
      }`,
    );
  }

  return {
    envelope: value as unknown as PromotionReportEnvelope,
    report,
    reportDigest,
    envelopeDigest,
    envelopeJson,
    createdAtMs,
    expiresAtMs,
  };
}

function effectiveReportStatus(
  status: PromotionReportStatus,
  statusReason: string,
  expiresAtMs: number,
  nowMs: number,
): { status: PromotionEffectiveReportStatus; reason: string | null } {
  if (status !== 'current') return { status, reason: statusReason };
  if (nowMs >= expiresAtMs)
    return { status: 'invalid', reason: 'REPORT_EXPIRED' };
  return { status: 'current', reason: null };
}

interface ReportRow {
  report_id: string;
  report_digest: string;
  envelope_digest: string;
  reviewed_relevant_input_fingerprint: string;
  repository: string;
  candidate_branch: string;
  base_branch: string;
  channel: string;
  candidate_revision: string;
  base_revision: string;
  status: PromotionReportStatus;
  status_reason: string;
  created_at_ms: number;
  expires_at_ms: number;
  created_at_iso: string;
  expires_at_iso: string;
  envelope_json: string;
}

interface ApprovalRow {
  approval_id: string;
  approval_digest: string;
  report_id: string;
  report_digest: string;
  reviewed_relevant_input_fingerprint: string;
  repository: string;
  candidate_branch: string;
  base_branch: string;
  channel: string;
  candidate_revision: string;
  base_revision: string;
  actor_numeric_id: number;
  actor_login: string;
  actor_permission: 'maintain' | 'admin';
  actor_kind: 'user';
  source_comment_id: string;
  command_digest: string;
  approved_at_ms: number;
  expires_at_ms: number | null;
  attribution_version: string;
  attribution_text: string;
  approval_json: string;
}

interface RevocationRow {
  revocation_id: string;
  revocation_digest: string;
  approval_id: string;
  reason: string;
  revoked_at_ms: number;
  actor_numeric_id: number;
  actor_login: string;
  revocation_json: string;
}

interface ComparisonRow {
  comparison_id: string;
  comparison_digest: string;
  approval_id: string;
  target_report_id: string;
  result: 'match' | 'mismatch';
  reasons_json: string;
  compared_at_ms: number;
  comparison_json: string;
}

interface DeliveryRow {
  delivery_id: string;
  delivery_digest: string;
  source: PromotionEventSource;
  event_kind: PromotionEventKind;
  repository: string;
  ref: string;
  resolved_revision: string;
  payload_digest: string;
  coalescing_key: string | null;
  coalesce_digest: string;
  authentication_method: PromotionEventAuthenticationMethod;
  authentication_digest: string;
  authenticated: number;
  received_at_ms: number;
  delivery_json: string;
}

interface LeaseRow {
  repository: string;
  candidate_branch: string;
  base_branch: string;
  channel: string;
  holder_id: string;
  fencing_token: number;
  acquired_at_ms: number;
  updated_at_ms: number;
  expires_at_ms: number;
}

interface CompletionRow {
  completion_id: string;
  completion_digest: string;
  work_key: string;
  delivery_id: string;
  coalescing_key: string | null;
  repository: string;
  candidate_branch: string;
  base_branch: string;
  channel: string;
  holder_id: string;
  fencing_token: number;
  completed_at_ms: number;
  result_digest: string;
  completion_json: string;
}

function leaseRecord(row: LeaseRow): PromotionTargetLease {
  return {
    target: {
      repository: row.repository,
      candidateBranch: row.candidate_branch,
      baseBranch: row.base_branch,
      channel: row.channel,
    },
    holderId: row.holder_id,
    fencingToken: row.fencing_token,
    acquiredAtMs: row.acquired_at_ms,
    updatedAtMs: row.updated_at_ms,
    expiresAtMs: row.expires_at_ms,
  };
}

function completionRecord(
  row: CompletionRow,
): PromotionEventDeliveryCompletionRecord {
  const parsed = parseJsonRecord(
    row.completion_json,
    `delivery completion ${row.completion_id}`,
  ) as unknown as Omit<
    PromotionEventDeliveryCompletionRecord,
    'completionDigest'
  >;
  return { ...parsed, completionDigest: row.completion_digest };
}

function deliveryWorkKey(delivery: {
  deliveryId: string;
  coalescingKey: string | null;
}): string {
  return delivery.coalescingKey === null
    ? `d:${delivery.deliveryId}`
    : `c:${delivery.coalescingKey}`;
}

function reportRecord(row: ReportRow): PromotionReportRecord {
  const envelope = parseJsonRecord(
    row.envelope_json,
    `report ${row.report_id}`,
  ) as unknown as PromotionReportEnvelope;
  return {
    reportId: row.report_id,
    reportDigest: row.report_digest,
    envelopeDigest: row.envelope_digest,
    reviewedRelevantInputFingerprint: row.reviewed_relevant_input_fingerprint,
    target: {
      repository: row.repository,
      candidateBranch: row.candidate_branch,
      baseBranch: row.base_branch,
      channel: row.channel,
    },
    candidateRevision: row.candidate_revision,
    baseRevision: row.base_revision,
    status: row.status,
    statusReason: row.status_reason,
    createdAtIso: row.created_at_iso,
    expiresAtIso: row.expires_at_iso,
    createdAtMs: row.created_at_ms,
    expiresAtMs: row.expires_at_ms,
    envelope,
    report: envelope.report,
  };
}

function approvalRecord(row: ApprovalRow): PromotionApprovalRecord {
  const parsed = parseJsonRecord(
    row.approval_json,
    `approval ${row.approval_id}`,
  ) as unknown as PromotionApprovalPayload;
  return { ...parsed, approvalDigest: row.approval_digest };
}

function revocationRecord(
  row: RevocationRow,
): PromotionApprovalRevocationRecord {
  const parsed = parseJsonRecord(
    row.revocation_json,
    `revocation ${row.revocation_id}`,
  ) as unknown as PromotionApprovalRevocationPayload;
  return { ...parsed, revocationDigest: row.revocation_digest };
}

function comparisonRecord(
  row: ComparisonRow,
): PromotionCarryForwardComparisonRecord {
  const parsed = parseJsonRecord(
    row.comparison_json,
    `comparison ${row.comparison_id}`,
  ) as unknown as PromotionCarryForwardComparisonPayload;
  return { ...parsed, comparisonDigest: row.comparison_digest };
}

function deliveryRecord(row: DeliveryRow): PromotionEventDeliveryRecord {
  const parsed = parseJsonRecord(
    row.delivery_json,
    `delivery ${row.delivery_id}`,
  ) as unknown as PromotionEventDeliveryPayload;
  return { ...parsed, deliveryDigest: row.delivery_digest };
}

class SqlitePromotionStore {
  private readonly db: Database;
  private readonly options: PromotionStoreOptions;
  private readonly enrollment: PromotionSignerEnrollment;
  private migrated = false;

  constructor(sqlitePath: string, options: PromotionStoreOptions) {
    if (sqlitePath.length === 0) {
      throw new Error('promotion store path must be non-empty');
    }
    if (!isPlainObject(options) || !isPlainObject(options.enrollment)) {
      throw new PromotionStoreError(
        'INVALID_INPUT',
        'promotion store requires protected signer enrollment',
      );
    }
    this.options = options;
    this.enrollment = options.enrollment;
    this.db = new Database(sqlitePath, { create: true });
    this.db.run('PRAGMA foreign_keys = ON');
    this.db.run('PRAGMA busy_timeout = 5000');
    try {
      this.db.run('PRAGMA journal_mode = WAL');
    } catch {
      // Best effort; in-memory and some filesystems cannot use WAL.
    }
    try {
      this.migrate();
    } catch (error) {
      this.db.close();
      throw error;
    }
  }

  migrate(): void {
    if (this.migrated) return;
    this.db.run(
      `CREATE TABLE IF NOT EXISTS promotion_schema_migrations (
        version INTEGER PRIMARY KEY,
        applied_at_ms INTEGER NOT NULL
      )`,
    );
    this.db.run(
      'CREATE TABLE IF NOT EXISTS promotion_schema_version (version INTEGER NOT NULL)',
    );
    if (
      !this.db
        .query<{ version: number }, []>(
          'SELECT version FROM promotion_schema_version',
        )
        .get()
    ) {
      this.db.run('INSERT INTO promotion_schema_version (version) VALUES (0)');
    }
    const row = this.db
      .query<{ version: number | null }, []>(
        'SELECT MAX(version) AS version FROM promotion_schema_migrations',
      )
      .get();
    let current = row?.version ?? 0;
    if (current > MIGRATIONS.length) {
      throw new PromotionStoreError(
        'INCOMPATIBLE_SCHEMA',
        `promotion schema version ${current} is newer than supported ${MIGRATIONS.length}`,
      );
    }
    const migrationNowMs = assertClock(
      this.options.migrationNowMs ?? 0,
      'migrationNowMs',
    );
    while (current < MIGRATIONS.length) {
      const version = current + 1;
      const sql = MIGRATIONS[current];
      if (sql === undefined) throw new Error(`missing migration ${version}`);
      const apply = this.db.transaction(() => {
        this.db.run(sql);
        this.db.run(
          'INSERT INTO promotion_schema_migrations (version, applied_at_ms) VALUES (?, ?)',
          [version, migrationNowMs],
        );
        this.db.run('UPDATE promotion_schema_version SET version = ?', [
          version,
        ]);
      });
      apply.immediate();
      current = version;
    }
    this.db.run('UPDATE promotion_schema_version SET version = ?', [current]);
    this.assertCompatibleSchema();
    this.migrated = true;
  }

  private assertCompatibleSchema(): void {
    for (const [table, required] of Object.entries(REQUIRED_SCHEMA_COLUMNS)) {
      const columns = new Set(
        this.db
          .query<{ name: string }, []>(`PRAGMA table_info(${table})`)
          .all()
          .map((column) => column.name),
      );
      const missing = required.filter((column) => !columns.has(column));
      if (columns.size === 0 || missing.length > 0) {
        throw new PromotionStoreError(
          'INCOMPATIBLE_SCHEMA',
          `promotion schema ${table} is incompatible${
            missing.length > 0 ? ` (missing: ${missing.join(', ')})` : ''
          }; refusing to use this database`,
        );
      }
    }
    for (const index of REQUIRED_SCHEMA_INDEXES) {
      const row = this.db
        .query<{ name: string }, [string]>(
          "SELECT name FROM sqlite_master WHERE type = 'index' AND name = ?",
        )
        .get(index);
      if (!row) {
        throw new PromotionStoreError(
          'INCOMPATIBLE_SCHEMA',
          `promotion schema index ${index} is missing; refusing to use this database`,
        );
      }
    }
  }

  /** Preliminary authentication only; appendReport still requires trusted state. */
  verifyIncomingEnvelope(
    envelope: unknown,
    nowMs: number,
    target: PromotionTarget,
  ): { readonly ok: boolean; readonly reasons: readonly string[] } {
    return verifyPromotionReportEnvelopePreflight(envelope, {
      enrollment: this.enrollment,
      nowMs,
      target,
    });
  }

  private verifyEnvelope(
    envelope: PromotionReportEnvelope,
    options: PromotionVerificationOptions,
  ): PromotionReportEnvelopeVerification {
    return verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: this.enrollment,
    });
  }

  private verifyStoredReport(
    report: PromotionReportRecord,
    options: PromotionVerificationOptions,
  ): PromotionReportEnvelopeVerification {
    const verified = this.verifyEnvelope(report.envelope, {
      ...options,
      expectedReportId: report.reportId,
      expectedReportDigest: report.reportDigest,
    });
    if (
      verified.reportId !== report.reportId ||
      verified.reportDigest !== report.reportDigest ||
      verified.reviewedRelevantInputFingerprint !==
        report.reviewedRelevantInputFingerprint
    ) {
      return {
        ...verified,
        ok: false,
        status: 'invalid',
        reasons: [
          ...verified.reasons,
          'PROMOTION_STORED_REPORT_IDENTITY_MISMATCH',
        ],
        signatureVerified: false,
      };
    }
    return verified;
  }

  /**
   * Verify an older approval report's signed envelope, enrollment, target
   * scope and pinned identity without requiring it to match the current refs
   * or remain unexpired. The synthetic clock sits just before its own expiry;
   * this is a historical signature/integrity check only.
   */
  private verifyHistoricalReport(
    report: PromotionReportRecord,
  ): PromotionReportEnvelopeVerification {
    const nowMs = report.expiresAtMs - 1;
    return this.verifyEnvelope(report.envelope, {
      nowMs,
      current: currentStateForReport(report.report),
      expectedReportId: report.reportId,
      expectedReportDigest: report.reportDigest,
    });
  }

  appendReport(
    envelope: PromotionReportEnvelope,
    verification: PromotionVerificationOptions,
  ): PromotionReportRecord {
    assertRecord(verification, 'report verification');
    assertText(verification.expectedReportId, 'expectedReportId', 128);
    assertDigest(verification.expectedReportDigest, 'expectedReportDigest');
    const verified = this.verifyEnvelope(envelope, verification);
    if (!verified.ok) {
      throw new PromotionStoreError(
        'REPORT_VERIFICATION_FAILED',
        `promotion report verification failed: ${
          verified.reasons.length > 0
            ? verified.reasons.join(', ')
            : verified.status
        }`,
      );
    }
    const prepared = prepareEnvelope(envelope);
    if (
      verified.reportId !== prepared.report.reportId ||
      verified.reportDigest !== prepared.reportDigest ||
      verified.reviewedRelevantInputFingerprint !==
        prepared.report.reviewedRelevantInputFingerprint
    ) {
      throw new PromotionStoreError(
        'REPORT_VERIFICATION_FAILED',
        'verified report identity differs from persisted report identity',
      );
    }
    const tx = this.db.transaction((): PromotionReportRecord => {
      const existing = this.db
        .query<ReportRow, [string]>(
          'SELECT * FROM promotion_reports WHERE report_id = ?',
        )
        .get(prepared.report.reportId);
      if (existing) {
        if (
          existing.report_digest === prepared.reportDigest &&
          existing.envelope_digest === prepared.envelopeDigest
        ) {
          return reportRecord(existing);
        }
        if (existing.report_digest !== prepared.reportDigest) {
          throw new PromotionStoreError(
            'CONFLICTING_REPORT_ID',
            `report ID ${prepared.report.reportId} already exists with different report bytes`,
          );
        }
        throw new PromotionStoreError(
          'CONFLICTING_REPORT_ENVELOPE',
          `report ID ${prepared.report.reportId} already exists with a different signature/envelope`,
        );
      }
      const digestOwner = this.db
        .query<{ report_id: string }, [string]>(
          'SELECT report_id FROM promotion_reports WHERE report_digest = ?',
        )
        .get(prepared.reportDigest);
      if (digestOwner) {
        throw new PromotionStoreError(
          'CONFLICTING_REPORT_DIGEST',
          `report digest ${prepared.reportDigest} already belongs to ${digestOwner.report_id}`,
        );
      }
      const envelopeOwner = this.db
        .query<{ report_id: string }, [string]>(
          'SELECT report_id FROM promotion_reports WHERE envelope_digest = ?',
        )
        .get(prepared.envelopeDigest);
      if (envelopeOwner) {
        throw new PromotionStoreError(
          'CONFLICTING_REPORT_ENVELOPE',
          `report envelope digest ${prepared.envelopeDigest} already belongs to ${envelopeOwner.report_id}`,
        );
      }
      this.db.run(
        `INSERT INTO promotion_reports (
           report_id, report_digest, envelope_digest,
           reviewed_relevant_input_fingerprint, repository, candidate_branch,
           base_branch, channel, candidate_revision, base_revision, status,
           status_reason, created_at_ms, expires_at_ms, created_at_iso,
           expires_at_iso, envelope_json
         ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          prepared.report.reportId,
          prepared.reportDigest,
          prepared.envelopeDigest,
          prepared.report.reviewedRelevantInputFingerprint,
          prepared.report.target.repository,
          prepared.report.target.candidateBranch,
          prepared.report.target.baseBranch,
          prepared.report.target.channel,
          prepared.report.candidateRevision,
          prepared.report.baseRevision,
          prepared.report.status,
          prepared.report.statusReason,
          prepared.createdAtMs,
          prepared.expiresAtMs,
          prepared.report.createdAtIso,
          prepared.report.expiresAtIso,
          prepared.envelopeJson,
        ],
      );
      const stored = this.db
        .query<ReportRow, [string]>(
          'SELECT * FROM promotion_reports WHERE report_id = ?',
        )
        .get(prepared.report.reportId);
      if (!stored) throw new Error('promotion report insert failed');
      return reportRecord(stored);
    });
    return tx.immediate();
  }

  getReport(reportId: string): PromotionReportRecord | null {
    assertId(reportId, 'reportId');
    const row = this.db
      .query<ReportRow, [string]>(
        'SELECT * FROM promotion_reports WHERE report_id = ?',
      )
      .get(reportId);
    return row ? reportRecord(row) : null;
  }

  listReports(): PromotionReportRecord[] {
    return this.db
      .query<ReportRow, []>(
        'SELECT * FROM promotion_reports ORDER BY created_at_ms, report_id',
      )
      .all()
      .map(reportRecord);
  }

  appendApproval(
    input: PromotionApprovalInput,
    verification: PromotionVerificationOptions,
  ): PromotionApprovalRecord {
    assertRecord(input, 'approval input');
    const approvalId = assertId(input.approvalId, 'approvalId');
    const reportId = assertId(input.reportId, 'reportId');
    const reportDigest = assertDigest(input.reportDigest, 'reportDigest');
    const reviewedRelevantInputFingerprint = assertDigest(
      input.reviewedRelevantInputFingerprint,
      'reviewedRelevantInputFingerprint',
    );
    const actor = assertActor(input.actor);
    if (
      typeof input.sourceCommentId !== 'string' &&
      typeof input.sourceCommentId !== 'number'
    ) {
      invalid('sourceCommentId must be a string or number');
    }
    const sourceCommentId = assertText(
      String(input.sourceCommentId),
      'sourceCommentId',
      100,
    );
    const commandDigest = assertDigest(input.commandDigest, 'commandDigest');
    const approvedAtMs = assertClock(input.approvedAtMs, 'approvedAtMs');
    const expiresAtMs =
      input.expiresAtMs === null
        ? null
        : assertClock(input.expiresAtMs, 'expiresAtMs');
    if (expiresAtMs !== null && expiresAtMs <= approvedAtMs) {
      invalid('approval expiresAtMs must be after approvedAtMs');
    }
    const attributionVersion = assertText(
      input.attributionVersion,
      'attributionVersion',
      100,
    );

    const tx = this.db.transaction((): PromotionApprovalRecord => {
      const report = this.getReport(reportId);
      if (!report) {
        throw new PromotionStoreError(
          'UNKNOWN_REPORT',
          `cannot approve unknown report: ${reportId}`,
        );
      }
      const verified = this.verifyStoredReport(report, verification);
      if (!verified.ok) {
        throw new PromotionStoreError(
          'REPORT_VERIFICATION_FAILED',
          `cannot approve unverified report ${reportId}: ${
            verified.reasons.length > 0
              ? verified.reasons.join(', ')
              : verified.status
          }`,
        );
      }
      if (report.reportDigest !== reportDigest) {
        throw new PromotionStoreError(
          'REPORT_DIGEST_MISMATCH',
          `approval report digest does not match report ${reportId}`,
        );
      }
      if (
        report.reviewedRelevantInputFingerprint !==
        reviewedRelevantInputFingerprint
      ) {
        throw new PromotionStoreError(
          'FINGERPRINT_MISMATCH',
          `approval fingerprint does not match report ${reportId}`,
        );
      }
      if (approvedAtMs < report.createdAtMs) {
        invalid('approval time precedes report creation');
      }
      const state = effectiveReportStatus(
        report.status,
        report.statusReason,
        report.expiresAtMs,
        approvedAtMs,
      );
      if (state.status !== 'current') {
        if (state.reason === 'REPORT_EXPIRED') {
          throw new PromotionStoreError(
            'REPORT_EXPIRED',
            `cannot approve expired report: ${reportId}`,
          );
        }
        throw new PromotionStoreError(
          'REPORT_NOT_CURRENT',
          `cannot approve non-current report ${reportId}: ${state.status}${
            state.reason ? `:${state.reason}` : ''
          }`,
        );
      }

      const attribution = promotionApprovalAttribution(
        actor.login,
        report.reportId,
        report.reviewedRelevantInputFingerprint,
      );
      const payload: PromotionApprovalPayload = {
        approvalId,
        reportId: report.reportId,
        reportDigest: report.reportDigest,
        reviewedRelevantInputFingerprint:
          report.reviewedRelevantInputFingerprint,
        target: report.target,
        candidateRevision: report.candidateRevision,
        baseRevision: report.baseRevision,
        actor,
        sourceCommentId,
        commandDigest,
        approvedAtMs,
        expiresAtMs,
        attributionVersion,
        attribution,
      };
      const approvalDigest = sha256Hex(canonicalJson(payload));

      const existing = this.db
        .query<ApprovalRow, [string]>(
          'SELECT * FROM promotion_approvals WHERE approval_id = ?',
        )
        .get(approvalId);
      if (existing) {
        if (existing.approval_digest === approvalDigest) {
          return approvalRecord(existing);
        }
        throw new PromotionStoreError(
          'CONFLICTING_APPROVAL_ID',
          `approval ID ${approvalId} already exists with different bytes`,
        );
      }
      const commentOwner = this.db
        .query<ApprovalRow, [string, string]>(
          `SELECT * FROM promotion_approvals
           WHERE repository = ? AND source_comment_id = ?`,
        )
        .get(payload.target.repository, payload.sourceCommentId);
      if (commentOwner) {
        const existingRecord = approvalRecord(commentOwner);
        const existingIdentity: Record<string, unknown> = {
          ...existingRecord,
        };
        delete existingIdentity.approvalId;
        delete existingIdentity.approvalDigest;
        const newIdentity: Record<string, unknown> = { ...payload };
        delete newIdentity.approvalId;
        if (canonicalJson(existingIdentity) === canonicalJson(newIdentity)) {
          return existingRecord;
        }
        throw new PromotionStoreError(
          'CONFLICTING_APPROVAL_COMMENT',
          `approval comment ${payload.sourceCommentId} on ${payload.target.repository} already carries a different approval payload`,
        );
      }

      this.db.run(
        `INSERT INTO promotion_approvals (
           approval_id, approval_digest, report_id, report_digest,
           reviewed_relevant_input_fingerprint, repository, candidate_branch,
           base_branch, channel, candidate_revision, base_revision,
           actor_numeric_id, actor_login, actor_permission, actor_kind,
           source_comment_id, command_digest, approved_at_ms, expires_at_ms,
           attribution_version, attribution_text, approval_json
         ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          payload.approvalId,
          approvalDigest,
          payload.reportId,
          payload.reportDigest,
          payload.reviewedRelevantInputFingerprint,
          payload.target.repository,
          payload.target.candidateBranch,
          payload.target.baseBranch,
          payload.target.channel,
          payload.candidateRevision,
          payload.baseRevision,
          payload.actor.numericId,
          payload.actor.login,
          payload.actor.permission,
          payload.actor.kind,
          payload.sourceCommentId,
          payload.commandDigest,
          payload.approvedAtMs,
          payload.expiresAtMs,
          payload.attributionVersion,
          payload.attribution,
          canonicalJson(payload),
        ],
      );
      const stored = this.db
        .query<ApprovalRow, [string]>(
          'SELECT * FROM promotion_approvals WHERE approval_id = ?',
        )
        .get(approvalId);
      if (!stored) throw new Error('promotion approval insert failed');
      return approvalRecord(stored);
    });
    return tx.immediate();
  }

  getApproval(approvalId: string): PromotionApprovalRecord | null {
    assertId(approvalId, 'approvalId');
    const row = this.db
      .query<ApprovalRow, [string]>(
        'SELECT * FROM promotion_approvals WHERE approval_id = ?',
      )
      .get(approvalId);
    return row ? approvalRecord(row) : null;
  }

  listApprovals(reportId?: string): PromotionApprovalRecord[] {
    if (reportId !== undefined) assertId(reportId, 'reportId');
    const rows =
      reportId === undefined
        ? this.db
            .query<ApprovalRow, []>(
              'SELECT * FROM promotion_approvals ORDER BY approved_at_ms, approval_id',
            )
            .all()
        : this.db
            .query<ApprovalRow, [string]>(
              `SELECT * FROM promotion_approvals
               WHERE report_id = ? ORDER BY approved_at_ms, approval_id`,
            )
            .all(reportId);
    return rows.map(approvalRecord);
  }

  revokeApproval(
    input: PromotionApprovalRevocationInput,
  ): PromotionApprovalRevocationRecord {
    assertRecord(input, 'revocation input');
    const revocationId = assertId(input.revocationId, 'revocationId');
    const approvalId = assertId(input.approvalId, 'approvalId');
    const reason = assertText(input.reason, 'reason', 2000);
    const revokedAtMs = assertClock(input.revokedAtMs, 'revokedAtMs');
    assertRecord(input.actor, 'revocation actor');
    if (input.actor.kind !== 'user') {
      invalid("revocation actor.kind must be 'user'");
    }
    const actor = {
      numericId: assertPositiveInteger(
        input.actor.numericId,
        'revocation actor.numericId',
      ),
      login: assertText(input.actor.login, 'revocation actor.login', 39),
      kind: 'user' as const,
    };
    if (!LOGIN.test(actor.login) || actor.login.endsWith('[bot]')) {
      invalid(`revocation actor.login is not a human login: ${actor.login}`);
    }

    const tx = this.db.transaction((): PromotionApprovalRevocationRecord => {
      const approval = this.getApproval(approvalId);
      if (!approval) {
        throw new PromotionStoreError(
          'UNKNOWN_APPROVAL',
          `cannot revoke unknown approval: ${approvalId}`,
        );
      }
      if (revokedAtMs < approval.approvedAtMs) {
        invalid('revocation time precedes approval');
      }
      const payload: PromotionApprovalRevocationPayload = {
        revocationId,
        approvalId,
        reason,
        revokedAtMs,
        actor,
      };
      const revocationDigest = sha256Hex(canonicalJson(payload));
      const existingById = this.db
        .query<RevocationRow, [string]>(
          'SELECT * FROM promotion_approval_revocations WHERE revocation_id = ?',
        )
        .get(revocationId);
      if (existingById) {
        if (existingById.revocation_digest === revocationDigest) {
          return revocationRecord(existingById);
        }
        throw new PromotionStoreError(
          'CONFLICTING_REVOCATION',
          `revocation ID ${revocationId} already exists with different bytes`,
        );
      }
      const existingForApproval = this.db
        .query<RevocationRow, [string]>(
          'SELECT * FROM promotion_approval_revocations WHERE approval_id = ?',
        )
        .get(approvalId);
      if (existingForApproval) {
        if (existingForApproval.revocation_digest === revocationDigest) {
          return revocationRecord(existingForApproval);
        }
        throw new PromotionStoreError(
          'CONFLICTING_REVOCATION',
          `approval ${approvalId} is already revoked`,
        );
      }
      this.db.run(
        `INSERT INTO promotion_approval_revocations (
           revocation_id, revocation_digest, approval_id, reason, revoked_at_ms,
           actor_numeric_id, actor_login, revocation_json
         ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          payload.revocationId,
          revocationDigest,
          payload.approvalId,
          payload.reason,
          payload.revokedAtMs,
          payload.actor.numericId,
          payload.actor.login,
          canonicalJson(payload),
        ],
      );
      const stored = this.db
        .query<RevocationRow, [string]>(
          'SELECT * FROM promotion_approval_revocations WHERE revocation_id = ?',
        )
        .get(revocationId);
      if (!stored) throw new Error('promotion revocation insert failed');
      return revocationRecord(stored);
    });
    return tx.immediate();
  }

  getRevocation(approvalId: string): PromotionApprovalRevocationRecord | null {
    assertId(approvalId, 'approvalId');
    const row = this.db
      .query<RevocationRow, [string]>(
        'SELECT * FROM promotion_approval_revocations WHERE approval_id = ?',
      )
      .get(approvalId);
    return row ? revocationRecord(row) : null;
  }

  recordCarryForward(
    input: PromotionCarryForwardInput,
  ): PromotionCarryForwardResult {
    assertRecord(input, 'carry-forward input');
    const comparisonId = assertId(input.comparisonId, 'comparisonId');
    const approvalId = assertId(input.approvalId, 'approvalId');
    const reportId = assertId(input.reportId, 'reportId');
    const comparedAtMs = assertClock(input.comparedAtMs, 'comparedAtMs');

    const tx = this.db.transaction((): PromotionCarryForwardResult => {
      const approval = this.getApproval(approvalId);
      if (!approval) {
        throw new PromotionStoreError(
          'UNKNOWN_APPROVAL',
          `cannot compare unknown approval: ${approvalId}`,
        );
      }
      const report = this.getReport(reportId);
      if (!report) {
        throw new PromotionStoreError(
          'UNKNOWN_REPORT',
          `cannot compare unknown report: ${reportId}`,
        );
      }
      const verified = this.verifyStoredReport(report, {
        nowMs: comparedAtMs,
        current: input.current,
      });
      if (!verified.ok) {
        throw new PromotionStoreError(
          'REPORT_VERIFICATION_FAILED',
          `cannot compare unverified report ${reportId}: ${
            verified.reasons.length > 0
              ? verified.reasons.join(', ')
              : verified.status
          }`,
        );
      }
      if (approval.approvedAtMs > comparedAtMs) {
        invalid('comparison time precedes approval');
      }
      if (report.createdAtMs > comparedAtMs) {
        invalid('comparison time precedes report creation');
      }
      const originalReport = this.getReport(approval.reportId);
      if (!originalReport) {
        throw new PromotionStoreError(
          'UNKNOWN_REPORT',
          `approval ${approvalId} references unknown report ${approval.reportId}`,
        );
      }
      const historical = this.verifyHistoricalReport(originalReport);
      if (!historical.ok) {
        throw new PromotionStoreError(
          'REPORT_VERIFICATION_FAILED',
          `approval ${approvalId} original report is no longer validly signed: ${
            historical.reasons.length > 0
              ? historical.reasons.join(', ')
              : historical.status
          }`,
        );
      }

      const existing = this.db
        .query<ComparisonRow, [string, string]>(
          'SELECT * FROM promotion_carry_forward_comparisons WHERE approval_id = ? AND target_report_id = ?',
        )
        .get(approvalId, reportId);
      if (existing) {
        if (existing.comparison_id !== comparisonId) {
          throw new PromotionStoreError(
            'CONFLICTING_COMPARISON',
            `approval ${approvalId} and report ${reportId} already have comparison ${existing.comparison_id}`,
          );
        }
        const record = comparisonRecord(existing);
        return {
          carried:
            sameResearch(
              originalReport.report.research,
              report.report.research,
            ) && this.carriedAt(record, approvalId, comparedAtMs),
          record,
        };
      }
      const idOwner = this.db
        .query<ComparisonRow, [string]>(
          'SELECT * FROM promotion_carry_forward_comparisons WHERE comparison_id = ?',
        )
        .get(comparisonId);
      if (idOwner) {
        throw new PromotionStoreError(
          'CONFLICTING_COMPARISON',
          `comparison ID ${comparisonId} already exists for another approval/report pair`,
        );
      }

      const revocation = this.getRevocation(approvalId);
      const approvalExpired =
        approval.expiresAtMs !== null && comparedAtMs >= approval.expiresAtMs;
      const reportState = effectiveReportStatus(
        report.status,
        report.statusReason,
        report.expiresAtMs,
        comparedAtMs,
      );
      const reasons: string[] = [];
      if (revocation) reasons.push('APPROVAL_REVOKED');
      if (approvalExpired) reasons.push('APPROVAL_EXPIRED');
      if (reportState.status !== 'current') {
        reasons.push(
          `REPORT_${reportState.status.toUpperCase()}${
            reportState.reason ? `:${reportState.reason}` : ''
          }`,
        );
      }
      if (!targetsEqual(approval.target, report.target)) {
        reasons.push('TARGET_MISMATCH');
      }
      if (
        approval.reviewedRelevantInputFingerprint !==
        report.reviewedRelevantInputFingerprint
      ) {
        reasons.push('FINGERPRINT_MISMATCH');
      }
      if (
        originalReport.report.relevantInputFingerprint !==
        report.report.relevantInputFingerprint
      ) {
        reasons.push('RELEVANT_INPUT_FINGERPRINT_MISMATCH');
      }
      if (
        originalReport.report.evidenceDigest !== report.report.evidenceDigest
      ) {
        reasons.push('EVIDENCE_MISMATCH');
      }
      if (
        originalReport.report.metadata.sha256 !== report.report.metadata.sha256
      ) {
        reasons.push('METADATA_MISMATCH');
      }
      if (
        originalReport.report.bundle.version !== report.report.bundle.version ||
        originalReport.report.bundle.sha256 !== report.report.bundle.sha256
      ) {
        reasons.push('BUNDLE_MISMATCH');
      }
      if (
        originalReport.report.targetFingerprint !==
        report.report.targetFingerprint
      ) {
        reasons.push('TARGET_FINGERPRINT_MISMATCH');
      }
      if (
        originalReport.report.sourceClosure.fingerprint !==
        report.report.sourceClosure.fingerprint
      ) {
        reasons.push('SOURCE_CLOSURE_MISMATCH');
      }
      if (
        originalReport.report.validation.status !==
          report.report.validation.status ||
        originalReport.report.validation.validatorVersion !==
          report.report.validation.validatorVersion ||
        originalReport.report.validation.validatorDigest !==
          report.report.validation.validatorDigest ||
        originalReport.report.validation.resultDigest !==
          report.report.validation.resultDigest
      ) {
        reasons.push('VALIDATION_MISMATCH');
      }
      if (
        originalReport.report.research.status !== report.report.research.status
      ) {
        reasons.push('RESEARCH_STATUS_MISMATCH');
      }
      if (
        originalReport.report.research.agent !== report.report.research.agent
      ) {
        reasons.push('RESEARCH_AGENT_MISMATCH');
      }
      if (
        originalReport.report.research.resultSha256 !==
        report.report.research.resultSha256
      ) {
        reasons.push('RESEARCH_RESULT_MISMATCH');
      }
      if (
        !sameVerdictRefs(
          originalReport.report.research.verdictRefs,
          report.report.research.verdictRefs,
        )
      ) {
        reasons.push('RESEARCH_VERDICTS_MISMATCH');
      }
      if (
        originalReport.report.engine.version !== report.report.engine.version ||
        originalReport.report.engine.digest !== report.report.engine.digest
      ) {
        reasons.push('ENGINE_MISMATCH');
      }
      if (
        originalReport.report.promptPolicyDigest !==
          report.report.promptPolicyDigest ||
        originalReport.report.schemaPolicyDigest !==
          report.report.schemaPolicyDigest ||
        originalReport.report.modelConfigDigest !==
          report.report.modelConfigDigest ||
        originalReport.report.enforcementPolicyDigest !==
          report.report.enforcementPolicyDigest
      ) {
        reasons.push('POLICY_MISMATCH');
      }
      const result: 'match' | 'mismatch' =
        reasons.length === 0 ? 'match' : 'mismatch';
      const payload: PromotionCarryForwardComparisonPayload = {
        comparisonId,
        approvalId,
        targetReportId: report.reportId,
        approvalReportId: approval.reportId,
        approvalReportDigest: approval.reportDigest,
        targetReportDigest: report.reportDigest,
        approvalTarget: approval.target,
        target: report.target,
        approvedFingerprint: approval.reviewedRelevantInputFingerprint,
        targetFingerprint: report.reviewedRelevantInputFingerprint,
        approvalRelevantInputFingerprint:
          originalReport.report.relevantInputFingerprint,
        targetRelevantInputFingerprint: report.report.relevantInputFingerprint,
        approvalEvidenceDigest: originalReport.report.evidenceDigest,
        targetEvidenceDigest: report.report.evidenceDigest,
        approvalMetadataSha256: originalReport.report.metadata.sha256,
        targetMetadataSha256: report.report.metadata.sha256,
        approvalBundleVersion: originalReport.report.bundle.version,
        targetBundleVersion: report.report.bundle.version,
        approvalBundleSha256: originalReport.report.bundle.sha256,
        targetBundleSha256: report.report.bundle.sha256,
        approvalTargetFingerprint: originalReport.report.targetFingerprint,
        targetTargetFingerprint: report.report.targetFingerprint,
        approvalSourceClosureFingerprint:
          originalReport.report.sourceClosure.fingerprint,
        targetSourceClosureFingerprint: report.report.sourceClosure.fingerprint,
        approvalValidationStatus: originalReport.report.validation.status,
        targetValidationStatus: report.report.validation.status,
        approvalValidatorVersion:
          originalReport.report.validation.validatorVersion,
        targetValidatorVersion: report.report.validation.validatorVersion,
        approvalValidatorDigest:
          originalReport.report.validation.validatorDigest,
        targetValidatorDigest: report.report.validation.validatorDigest,
        approvalValidationResultDigest:
          originalReport.report.validation.resultDigest,
        targetValidationResultDigest: report.report.validation.resultDigest,
        approvalResearchStatus: originalReport.report.research.status,
        targetResearchStatus: report.report.research.status,
        approvalResearchAgent: originalReport.report.research.agent,
        targetResearchAgent: report.report.research.agent,
        approvalResearchResultSha256:
          originalReport.report.research.resultSha256,
        targetResearchResultSha256: report.report.research.resultSha256,
        approvalResearchVerdictRefs: originalReport.report.research.verdictRefs,
        targetResearchVerdictRefs: report.report.research.verdictRefs,
        approvalEngineVersion: originalReport.report.engine.version,
        targetEngineVersion: report.report.engine.version,
        approvalEngineDigest: originalReport.report.engine.digest,
        targetEngineDigest: report.report.engine.digest,
        approvalPromptPolicyDigest: originalReport.report.promptPolicyDigest,
        targetPromptPolicyDigest: report.report.promptPolicyDigest,
        approvalSchemaPolicyDigest: originalReport.report.schemaPolicyDigest,
        targetSchemaPolicyDigest: report.report.schemaPolicyDigest,
        approvalModelConfigDigest: originalReport.report.modelConfigDigest,
        targetModelConfigDigest: report.report.modelConfigDigest,
        approvalEnforcementPolicyDigest:
          originalReport.report.enforcementPolicyDigest,
        targetEnforcementPolicyDigest: report.report.enforcementPolicyDigest,
        approvalPermission: approval.actor.permission,
        revoked: revocation !== null,
        approvalExpired,
        reportStatus: reportState.status,
        reportStatusReason: reportState.reason,
        comparedAtMs,
        result,
        reasons: sortStrings(reasons),
      };
      const comparisonDigest = sha256Hex(canonicalJson(payload));
      this.db.run(
        `INSERT INTO promotion_carry_forward_comparisons (
           comparison_id, comparison_digest, approval_id, target_report_id,
           result, reasons_json, compared_at_ms, comparison_json
         ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
        [
          payload.comparisonId,
          comparisonDigest,
          payload.approvalId,
          payload.targetReportId,
          payload.result,
          JSON.stringify(payload.reasons),
          payload.comparedAtMs,
          canonicalJson(payload),
        ],
      );
      const stored = this.db
        .query<ComparisonRow, [string]>(
          'SELECT * FROM promotion_carry_forward_comparisons WHERE comparison_id = ?',
        )
        .get(comparisonId);
      if (!stored) throw new Error('promotion comparison insert failed');
      const record = comparisonRecord(stored);
      return {
        carried:
          record.result === 'match' &&
          !record.revoked &&
          !record.approvalExpired &&
          record.reportStatus === 'current',
        record,
      };
    });
    return tx.immediate();
  }

  private carriedAt(
    record: PromotionCarryForwardComparisonRecord,
    approvalId: string,
    nowMs: number,
  ): boolean {
    if (record.result !== 'match') return false;
    const approval = this.getApproval(approvalId);
    if (!approval) return false;
    if (this.getRevocation(approvalId)) return false;
    if (approval.expiresAtMs !== null && nowMs >= approval.expiresAtMs) {
      return false;
    }
    const report = this.getReport(record.targetReportId);
    if (!report) return false;
    return (
      effectiveReportStatus(
        report.status,
        report.statusReason,
        report.expiresAtMs,
        nowMs,
      ).status === 'current'
    );
  }

  getCarryForward(
    comparisonId: string,
  ): PromotionCarryForwardComparisonRecord | null {
    assertId(comparisonId, 'comparisonId');
    const row = this.db
      .query<ComparisonRow, [string]>(
        'SELECT * FROM promotion_carry_forward_comparisons WHERE comparison_id = ?',
      )
      .get(comparisonId);
    return row ? comparisonRecord(row) : null;
  }

  listCarryForwards(
    reportId?: string,
  ): PromotionCarryForwardComparisonRecord[] {
    if (reportId !== undefined) assertId(reportId, 'reportId');
    const rows =
      reportId === undefined
        ? this.db
            .query<ComparisonRow, []>(
              'SELECT * FROM promotion_carry_forward_comparisons ORDER BY compared_at_ms, comparison_id',
            )
            .all()
        : this.db
            .query<ComparisonRow, [string]>(
              `SELECT * FROM promotion_carry_forward_comparisons
               WHERE target_report_id = ? ORDER BY compared_at_ms, comparison_id`,
            )
            .all(reportId);
    return rows.map(comparisonRecord);
  }

  recordEventDelivery(
    input: PromotionEventDeliveryInput,
  ): PromotionEventDeliveryResult {
    assertRecord(input, 'delivery input');
    const deliveryId = assertId(input.deliveryId, 'deliveryId');
    if (!EVENT_SOURCES.includes(input.source)) {
      invalid(`delivery source is not recognized: ${String(input.source)}`);
    }
    if (!EVENT_KINDS.includes(input.eventKind)) {
      invalid(
        `delivery eventKind is not recognized: ${String(input.eventKind)}`,
      );
    }
    const repository = assertRepository(
      input.repository,
      'delivery.repository',
    );
    const ref = assertRef(input.ref, 'delivery.ref');
    const mergeGroupEvent = input.eventKind === 'merge_group';
    if (mergeGroupEvent) {
      if (!isTrustedMergeGroupRef(ref)) {
        throw new PromotionStoreError(
          'UNTRUSTED_DELIVERY',
          `delivery ref ${ref} is not a trusted merge-queue head ref`,
        );
      }
    } else if (ref !== TRUSTED_CANDIDATE_REF) {
      throw new PromotionStoreError(
        'UNTRUSTED_DELIVERY',
        `delivery ref ${ref} is not the trusted candidate ref ${TRUSTED_CANDIDATE_REF}`,
      );
    }
    const resolvedRevision = assertRevision(
      input.resolvedRevision,
      'delivery.resolvedRevision',
    );
    let mergeGroup: PromotionMergeGroupMetadata | undefined;
    if (mergeGroupEvent) {
      assertRecord(input.mergeGroup, 'delivery.mergeGroup');
      const metadata = input.mergeGroup;
      if (metadata.baseRef !== TRUSTED_MERGE_GROUP_BASE_REF) {
        throw new PromotionStoreError(
          'UNTRUSTED_DELIVERY',
          `merge-group base ref ${String(metadata.baseRef)} is not ${TRUSTED_MERGE_GROUP_BASE_REF}`,
        );
      }
      const baseSha = assertRevision(
        metadata.baseSha,
        'delivery.mergeGroup.baseSha',
      );
      if (baseSha === resolvedRevision) {
        invalid('merge-group base and head revisions must differ');
      }
      mergeGroup = { baseRef: TRUSTED_MERGE_GROUP_BASE_REF, baseSha };
    } else if (input.mergeGroup !== undefined) {
      invalid('delivery.mergeGroup is allowed only for merge_group events');
    }
    const payloadDigest = assertDigest(
      input.payloadDigest,
      'delivery.payloadDigest',
    );
    assertRecord(input.authentication, 'delivery.authentication');
    if (input.authentication.authenticated !== true) {
      throw new PromotionStoreError(
        'UNAUTHENTICATED_DELIVERY',
        'event delivery must be authenticated before it is recorded',
      );
    }
    if (!AUTH_METHODS.includes(input.authentication.method)) {
      invalid(
        `delivery authentication method is not recognized: ${String(
          input.authentication.method,
        )}`,
      );
    }
    const method = input.authentication.method;
    const trustedCombination =
      (input.source === 'webhook' &&
        input.eventKind === 'push' &&
        method === 'hmac') ||
      (input.source === 'webhook' &&
        input.eventKind === 'merge_group' &&
        method === 'hmac') ||
      (input.source === 'workflow' &&
        input.eventKind === 'push' &&
        method === 'workflow-identity') ||
      (input.source === 'operator' &&
        input.eventKind === 'dispatch' &&
        method === 'operator-dispatch') ||
      (input.source === 'recovery' &&
        (input.eventKind === 'recovery' || input.eventKind === 'schedule') &&
        method === 'recovery');
    if (!trustedCombination) {
      throw new PromotionStoreError(
        'UNTRUSTED_DELIVERY',
        `source ${input.source}, event ${input.eventKind} and authentication ${method} are not a trusted combination`,
      );
    }
    const authenticationEvidenceDigest = assertDigest(
      input.authentication.evidenceDigest,
      'delivery.authentication.evidenceDigest',
    );
    let coalescingKey: string | null = null;
    if (input.coalescingKey !== undefined && input.coalescingKey !== null) {
      coalescingKey = assertText(
        input.coalescingKey,
        'delivery.coalescingKey',
        200,
      );
      if (!COALESCING_KEY.test(coalescingKey)) {
        invalid(`delivery.coalescingKey must match ${COALESCING_KEY.source}`);
      }
    }
    const receivedAtMs = assertClock(input.receivedAtMs, 'receivedAtMs');
    if (input.source === 'webhook' && coalescingKey === null) {
      throw new PromotionStoreError(
        'COALESCING_KEY_REQUIRED',
        'webhook push deliveries require a controller coalescing key derived from the authenticated body, repository, ref and resolved revision; X-GitHub-Delivery is not authentication',
      );
    }
    const authentication = {
      authenticated: true as const,
      method,
      evidenceDigest: authenticationEvidenceDigest,
    };
    const identity = {
      deliveryId,
      source: input.source,
      eventKind: input.eventKind,
      repository,
      ref,
      resolvedRevision,
      payloadDigest,
      coalescingKey,
      ...(mergeGroup === undefined ? {} : { mergeGroup }),
      authentication,
    };
    const payload: PromotionEventDeliveryPayload = {
      ...identity,
      receivedAtMs,
    };
    const deliveryDigest = sha256Hex(canonicalJson(identity));
    const coalesceDigest = sha256Hex(
      canonicalJson({
        source: identity.source,
        eventKind: identity.eventKind,
        repository: identity.repository,
        ref: identity.ref,
        resolvedRevision: identity.resolvedRevision,
        payloadDigest: identity.payloadDigest,
        coalescingKey: identity.coalescingKey,
        ...(mergeGroup === undefined ? {} : { mergeGroup }),
        authentication: identity.authentication,
      }),
    );
    const tx = this.db.transaction((): PromotionEventDeliveryResult => {
      const existing = this.db
        .query<DeliveryRow, [string]>(
          'SELECT * FROM promotion_event_deliveries WHERE delivery_id = ?',
        )
        .get(deliveryId);
      if (existing) {
        if (existing.delivery_digest === deliveryDigest) {
          const record = deliveryRecord(existing);
          return {
            recorded: false,
            duplicate: true,
            deduplicatedBy: 'delivery-id',
            completed:
              this.completionForWorkKey(deliveryWorkKey(record)) !== null,
            record,
          };
        }
        throw new PromotionStoreError(
          'CONFLICTING_DELIVERY',
          `delivery ID ${deliveryId} already exists with different authenticated bytes`,
        );
      }
      if (coalescingKey !== null) {
        const coalesced = this.db
          .query<DeliveryRow, [string]>(
            'SELECT * FROM promotion_event_deliveries WHERE coalescing_key = ?',
          )
          .get(coalescingKey);
        if (coalesced) {
          if (coalesced.coalesce_digest === coalesceDigest) {
            const record = deliveryRecord(coalesced);
            return {
              recorded: false,
              duplicate: true,
              deduplicatedBy: 'coalescing-key',
              completed:
                this.completionForWorkKey(deliveryWorkKey(record)) !== null,
              record,
            };
          }
          throw new PromotionStoreError(
            'CONFLICTING_DELIVERY',
            `coalescing key ${coalescingKey} already belongs to a different authenticated event`,
          );
        }
      }
      this.db.run(
        `INSERT INTO promotion_event_deliveries (
           delivery_id, delivery_digest, source, event_kind, repository, ref,
           resolved_revision, payload_digest, coalescing_key, coalesce_digest,
           authentication_method, authentication_digest, authenticated,
           received_at_ms, delivery_json
         ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, ?)`,
        [
          payload.deliveryId,
          deliveryDigest,
          payload.source,
          payload.eventKind,
          payload.repository,
          payload.ref,
          payload.resolvedRevision,
          payload.payloadDigest,
          payload.coalescingKey,
          coalesceDigest,
          payload.authentication.method,
          payload.authentication.evidenceDigest,
          payload.receivedAtMs,
          canonicalJson(payload),
        ],
      );
      const stored = this.db
        .query<DeliveryRow, [string]>(
          'SELECT * FROM promotion_event_deliveries WHERE delivery_id = ?',
        )
        .get(deliveryId);
      if (!stored) throw new Error('promotion delivery insert failed');
      return {
        recorded: true,
        duplicate: false,
        deduplicatedBy: null,
        completed: false,
        record: deliveryRecord(stored),
      };
    });
    return tx.immediate();
  }

  getEventDelivery(deliveryId: string): PromotionEventDeliveryRecord | null {
    assertId(deliveryId, 'deliveryId');
    const row = this.db
      .query<DeliveryRow, [string]>(
        'SELECT * FROM promotion_event_deliveries WHERE delivery_id = ?',
      )
      .get(deliveryId);
    return row ? deliveryRecord(row) : null;
  }

  listEventDeliveries(): PromotionEventDeliveryRecord[] {
    return this.db
      .query<DeliveryRow, []>(
        'SELECT * FROM promotion_event_deliveries ORDER BY received_at_ms, delivery_id',
      )
      .all()
      .map(deliveryRecord);
  }

  acquireTargetLease(input: PromotionAcquireLeaseInput): PromotionTargetLease {
    assertRecord(input, 'lease acquisition');
    const target = assertTarget(input.target);
    const holderId = assertText(input.holderId, 'holderId', 200);
    const leaseMs = assertPositiveInteger(input.leaseMs, 'leaseMs');
    const nowMs = assertClock(input.nowMs, 'nowMs');
    if (!Number.isSafeInteger(nowMs + leaseMs)) {
      throw new PromotionStoreError(
        'INVALID_CLOCK',
        'lease expiry exceeds the safe integer clock range',
      );
    }
    const expiresAtMs = nowMs + leaseMs;
    const tx = this.db.transaction((): PromotionTargetLease => {
      const existing = this.db
        .query<LeaseRow, [string, string, string, string]>(
          `SELECT * FROM promotion_target_leases
           WHERE repository = ? AND candidate_branch = ? AND base_branch = ? AND channel = ?`,
        )
        .get(
          target.repository,
          target.candidateBranch,
          target.baseBranch,
          target.channel,
        );
      if (existing && existing.expires_at_ms > nowMs) {
        if (existing.holder_id === holderId) {
          this.db.run(
            `UPDATE promotion_target_leases
             SET updated_at_ms = ?, expires_at_ms = ?
             WHERE repository = ? AND candidate_branch = ? AND base_branch = ?
               AND channel = ? AND holder_id = ? AND fencing_token = ?
               AND expires_at_ms > ?`,
            [
              nowMs,
              expiresAtMs,
              target.repository,
              target.candidateBranch,
              target.baseBranch,
              target.channel,
              holderId,
              existing.fencing_token,
              nowMs,
            ],
          );
          const refreshed = this.db
            .query<LeaseRow, [string, string, string, string]>(
              `SELECT * FROM promotion_target_leases
               WHERE repository = ? AND candidate_branch = ? AND base_branch = ? AND channel = ?`,
            )
            .get(
              target.repository,
              target.candidateBranch,
              target.baseBranch,
              target.channel,
            );
          if (!refreshed || refreshed.holder_id !== holderId)
            throw new PromotionStoreError(
              'STALE_LEASE',
              'same-holder lease refresh lost its fencing identity',
            );
          return leaseRecord(refreshed);
        }
        throw new PromotionStoreError(
          'LEASE_HELD',
          `target lease is held by ${existing.holder_id} until ${existing.expires_at_ms}`,
        );
      }
      const fencingToken = this.nextFencingToken();
      this.db.run(
        `INSERT INTO promotion_target_leases (
           repository, candidate_branch, base_branch, channel, holder_id,
           fencing_token, acquired_at_ms, updated_at_ms, expires_at_ms
         ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
         ON CONFLICT (repository, candidate_branch, base_branch, channel)
         DO UPDATE SET
           holder_id = excluded.holder_id,
           fencing_token = excluded.fencing_token,
           acquired_at_ms = excluded.acquired_at_ms,
           updated_at_ms = excluded.updated_at_ms,
           expires_at_ms = excluded.expires_at_ms`,
        [
          target.repository,
          target.candidateBranch,
          target.baseBranch,
          target.channel,
          holderId,
          fencingToken,
          nowMs,
          nowMs,
          expiresAtMs,
        ],
      );
      return {
        target,
        holderId,
        fencingToken,
        acquiredAtMs: nowMs,
        updatedAtMs: nowMs,
        expiresAtMs,
      };
    });
    return tx.immediate();
  }

  renewTargetLease(input: PromotionRenewLeaseInput): PromotionTargetLease {
    assertRecord(input, 'lease renewal');
    const target = assertTarget(input.target);
    const holderId = assertText(input.holderId, 'holderId', 200);
    const fencingToken = assertPositiveInteger(
      input.fencingToken,
      'fencingToken',
    );
    const leaseMs = assertPositiveInteger(input.leaseMs, 'leaseMs');
    const nowMs = assertClock(input.nowMs, 'nowMs');
    if (!Number.isSafeInteger(nowMs + leaseMs)) {
      throw new PromotionStoreError(
        'INVALID_CLOCK',
        'lease expiry exceeds the safe integer clock range',
      );
    }
    const tx = this.db.transaction((): PromotionTargetLease => {
      const existing = this.db
        .query<LeaseRow, [string, string, string, string]>(
          `SELECT * FROM promotion_target_leases
           WHERE repository = ? AND candidate_branch = ? AND base_branch = ? AND channel = ?`,
        )
        .get(
          target.repository,
          target.candidateBranch,
          target.baseBranch,
          target.channel,
        );
      if (!existing) {
        throw new PromotionStoreError(
          'LEASE_NOT_HELD',
          'cannot renew a target lease that is not held',
        );
      }
      if (
        existing.holder_id !== holderId ||
        existing.fencing_token !== fencingToken
      ) {
        throw new PromotionStoreError(
          'STALE_LEASE',
          `lease holder/token is stale (current holder ${existing.holder_id}, token ${existing.fencing_token})`,
        );
      }
      if (existing.expires_at_ms <= nowMs) {
        throw new PromotionStoreError(
          'LEASE_EXPIRED',
          'cannot renew an expired target lease; reacquire it',
        );
      }
      const expiresAtMs = nowMs + leaseMs;
      const updated = this.db.run(
        `UPDATE promotion_target_leases
         SET updated_at_ms = ?, expires_at_ms = ?
         WHERE repository = ? AND candidate_branch = ? AND base_branch = ?
           AND channel = ? AND holder_id = ? AND fencing_token = ?
           AND expires_at_ms > ?`,
        [
          nowMs,
          expiresAtMs,
          target.repository,
          target.candidateBranch,
          target.baseBranch,
          target.channel,
          holderId,
          fencingToken,
          nowMs,
        ],
      );
      if (updated.changes !== 1) {
        throw new PromotionStoreError(
          'STALE_LEASE',
          'target lease changed during renewal',
        );
      }
      return { ...leaseRecord(existing), updatedAtMs: nowMs, expiresAtMs };
    });
    return tx.immediate();
  }

  releaseTargetLease(input: PromotionReleaseLeaseInput): boolean {
    assertRecord(input, 'lease release');
    const target = assertTarget(input.target);
    const holderId = assertText(input.holderId, 'holderId', 200);
    const fencingToken = assertPositiveInteger(
      input.fencingToken,
      'fencingToken',
    );
    assertClock(input.nowMs, 'nowMs');
    const tx = this.db.transaction((): boolean => {
      const existing = this.db
        .query<LeaseRow, [string, string, string, string]>(
          `SELECT * FROM promotion_target_leases
           WHERE repository = ? AND candidate_branch = ? AND base_branch = ? AND channel = ?`,
        )
        .get(
          target.repository,
          target.candidateBranch,
          target.baseBranch,
          target.channel,
        );
      if (!existing) return false;
      if (
        existing.holder_id !== holderId ||
        existing.fencing_token !== fencingToken
      ) {
        throw new PromotionStoreError(
          'STALE_LEASE',
          `cannot release a stale target lease (current holder ${existing.holder_id}, token ${existing.fencing_token})`,
        );
      }
      const deleted = this.db.run(
        `DELETE FROM promotion_target_leases
         WHERE repository = ? AND candidate_branch = ? AND base_branch = ?
           AND channel = ? AND holder_id = ? AND fencing_token = ?`,
        [
          target.repository,
          target.candidateBranch,
          target.baseBranch,
          target.channel,
          holderId,
          fencingToken,
        ],
      );
      return deleted.changes === 1;
    });
    return tx.immediate();
  }

  getTargetLease(target: PromotionTarget): PromotionTargetLease | null {
    const checked = assertTarget(target);
    const row = this.db
      .query<LeaseRow, [string, string, string, string]>(
        `SELECT * FROM promotion_target_leases
         WHERE repository = ? AND candidate_branch = ? AND base_branch = ? AND channel = ?`,
      )
      .get(
        checked.repository,
        checked.candidateBranch,
        checked.baseBranch,
        checked.channel,
      );
    return row ? leaseRecord(row) : null;
  }

  listTargetLeases(): PromotionTargetLease[] {
    return this.db
      .query<LeaseRow, []>(
        `SELECT * FROM promotion_target_leases
         ORDER BY repository, candidate_branch, base_branch, channel`,
      )
      .all()
      .map(leaseRecord);
  }

  private nextFencingToken(): number {
    const row = this.db
      .query<{ value: number }, []>(
        "SELECT value FROM promotion_lease_counter WHERE name = 'fencing'",
      )
      .get();
    if (!row) {
      this.db.run(
        "INSERT INTO promotion_lease_counter (name, value) VALUES ('fencing', 0)",
      );
    }
    const current = row?.value ?? 0;
    if (!Number.isSafeInteger(current) || current < 0) {
      throw new Error('promotion lease counter is corrupt');
    }
    if (current >= Number.MAX_SAFE_INTEGER) {
      throw new Error('promotion lease counter is exhausted');
    }
    const next = current + 1;
    this.db.run(
      "UPDATE promotion_lease_counter SET value = ? WHERE name = 'fencing'",
      [next],
    );
    return next;
  }

  private completionForWorkKey(
    workKey: string,
  ): PromotionEventDeliveryCompletionRecord | null {
    const row = this.db
      .query<CompletionRow, [string]>(
        'SELECT * FROM promotion_event_delivery_completions WHERE work_key = ?',
      )
      .get(workKey);
    return row ? completionRecord(row) : null;
  }

  completeEventDelivery(
    input: PromotionEventDeliveryCompletionInput,
  ): PromotionEventDeliveryCompletionRecord {
    assertRecord(input, 'delivery completion input');
    const deliveryId = assertId(input.deliveryId, 'deliveryId');
    const completionId = assertId(input.completionId, 'completionId');
    const completedAtMs = assertClock(input.completedAtMs, 'completedAtMs');
    const resultDigest = assertDigest(input.resultDigest, 'resultDigest');
    const target = assertTarget(input.target);
    const holderId = assertText(input.holderId, 'holderId', 200);
    const fencingToken = assertPositiveInteger(
      input.fencingToken,
      'fencingToken',
    );

    const tx = this.db.transaction(
      (): PromotionEventDeliveryCompletionRecord => {
        const deliveryRow = this.db
          .query<DeliveryRow, [string]>(
            'SELECT * FROM promotion_event_deliveries WHERE delivery_id = ?',
          )
          .get(deliveryId);
        if (!deliveryRow) {
          throw new PromotionStoreError(
            'UNKNOWN_DELIVERY',
            `cannot complete unknown delivery: ${deliveryId}`,
          );
        }
        const delivery = deliveryRecord(deliveryRow);
        if (target.repository !== delivery.repository) {
          throw new PromotionStoreError(
            'TARGET_MISMATCH',
            'completion target repository does not match the delivery',
          );
        }
        if (delivery.ref !== `refs/heads/${target.candidateBranch}`) {
          throw new PromotionStoreError(
            'TARGET_MISMATCH',
            'completion target candidate branch does not match the delivery ref',
          );
        }
        const workKey = deliveryWorkKey(delivery);
        const payload: Omit<
          PromotionEventDeliveryCompletionRecord,
          'completionDigest'
        > = {
          completionId,
          deliveryId: delivery.deliveryId,
          workKey,
          coalescingKey: delivery.coalescingKey,
          target,
          holderId,
          fencingToken,
          completedAtMs,
          resultDigest,
        };

        const existingById = this.db
          .query<CompletionRow, [string]>(
            'SELECT * FROM promotion_event_delivery_completions WHERE completion_id = ?',
          )
          .get(completionId);
        if (existingById) {
          const existing = completionRecord(existingById);
          if (
            existing.workKey === workKey &&
            existing.resultDigest === resultDigest &&
            targetsEqual(existing.target, target)
          ) {
            return existing;
          }
          throw new PromotionStoreError(
            'CONFLICTING_COMPLETION',
            `completion ID ${completionId} already exists with different bytes`,
          );
        }
        const existingByWork = this.completionForWorkKey(workKey);
        if (existingByWork) {
          if (
            existingByWork.resultDigest === resultDigest &&
            targetsEqual(existingByWork.target, target)
          ) {
            return existingByWork;
          }
          throw new PromotionStoreError(
            'CONFLICTING_COMPLETION',
            `event work key ${workKey} was already completed with a different result`,
          );
        }

        const lease = this.db
          .query<LeaseRow, [string, string, string, string]>(
            `SELECT * FROM promotion_target_leases
             WHERE repository = ? AND candidate_branch = ? AND base_branch = ? AND channel = ?`,
          )
          .get(
            target.repository,
            target.candidateBranch,
            target.baseBranch,
            target.channel,
          );
        if (!lease) {
          throw new PromotionStoreError(
            'LEASE_NOT_HELD',
            'cannot complete delivery without a live target lease',
          );
        }
        if (
          lease.holder_id !== holderId ||
          lease.fencing_token !== fencingToken
        ) {
          throw new PromotionStoreError(
            'STALE_LEASE',
            `completion holder/token is stale (current holder ${lease.holder_id}, token ${lease.fencing_token})`,
          );
        }
        if (completedAtMs < lease.acquired_at_ms) {
          throw new PromotionStoreError(
            'STALE_LEASE',
            'completion time precedes the current lease acquisition',
          );
        }
        if (lease.expires_at_ms <= completedAtMs) {
          throw new PromotionStoreError(
            'LEASE_EXPIRED',
            'cannot complete delivery after the target lease expired',
          );
        }

        const completionDigest = sha256Hex(canonicalJson(payload));
        this.db.run(
          `INSERT INTO promotion_event_delivery_completions (
             completion_id, completion_digest, work_key, delivery_id,
             coalescing_key, repository, candidate_branch, base_branch, channel,
             holder_id, fencing_token, completed_at_ms, result_digest,
             completion_json
           ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
          [
            payload.completionId,
            completionDigest,
            payload.workKey,
            payload.deliveryId,
            payload.coalescingKey,
            payload.target.repository,
            payload.target.candidateBranch,
            payload.target.baseBranch,
            payload.target.channel,
            payload.holderId,
            payload.fencingToken,
            payload.completedAtMs,
            payload.resultDigest,
            canonicalJson(payload),
          ],
        );
        return { ...payload, completionDigest };
      },
    );
    return tx.immediate();
  }

  getEventDeliveryCompletion(
    deliveryId: string,
  ): PromotionEventDeliveryCompletionRecord | null {
    const delivery = this.getEventDelivery(deliveryId);
    if (!delivery) return null;
    return this.completionForWorkKey(deliveryWorkKey(delivery));
  }

  isEventDeliveryCompleted(deliveryId: string): boolean {
    return this.getEventDeliveryCompletion(deliveryId) !== null;
  }

  /** Resolve whether a specific report currently has usable authorization. */
  evaluatePromotion(input: PromotionDecisionInput): PromotionDecision {
    assertRecord(input, 'decision input');
    const reportId = assertId(input.reportId, 'reportId');
    const nowMs = assertClock(input.nowMs, 'nowMs');
    const approvalId =
      input.approvalId === undefined
        ? null
        : assertId(input.approvalId, 'approvalId');
    const report = this.getReport(reportId);
    if (!report) {
      return {
        authorized: false,
        reason: 'REPORT_UNKNOWN',
        reasons: ['REPORT_UNKNOWN'],
        reportId: null,
        reportDigest: null,
        reviewedRelevantInputFingerprint: null,
        reportStatus: 'unknown',
        approvalId,
        approvalDigest: null,
        mode: null,
        comparisonId: null,
        actor: null,
        attribution: null,
      };
    }
    const verified = this.verifyStoredReport(report, {
      nowMs,
      current: input.current,
    });
    if (!verified.ok) {
      return {
        authorized: false,
        reason: 'REPORT_VERIFICATION_FAILED',
        reasons:
          verified.reasons.length > 0
            ? [...verified.reasons]
            : ['REPORT_VERIFICATION_FAILED'],
        reportId: report.reportId,
        reportDigest: report.reportDigest,
        reviewedRelevantInputFingerprint:
          report.reviewedRelevantInputFingerprint,
        reportStatus:
          verified.status === 'missing' ? 'invalid' : verified.status,
        approvalId,
        approvalDigest: null,
        mode: null,
        comparisonId: null,
        actor: null,
        attribution: null,
      };
    }
    const state = effectiveReportStatus(
      report.status,
      report.statusReason,
      report.expiresAtMs,
      nowMs,
    );
    const base: PromotionDecision = {
      authorized: false,
      reason: 'REPORT_NOT_CURRENT',
      reasons: [],
      reportId: report.reportId,
      reportDigest: report.reportDigest,
      reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
      reportStatus: state.status,
      approvalId,
      approvalDigest: null,
      mode: null,
      comparisonId: null,
      actor: null,
      attribution: null,
    };
    if (state.status !== 'current') {
      base.reason =
        state.reason === 'REPORT_EXPIRED'
          ? 'REPORT_EXPIRED'
          : 'REPORT_NOT_CURRENT';
      base.reasons = [
        state.reason === 'REPORT_EXPIRED'
          ? 'REPORT_EXPIRED'
          : `REPORT_${state.status.toUpperCase()}`,
      ];
      return base;
    }

    const candidates =
      approvalId !== null
        ? this.directOrCarriedApproval(report, approvalId, nowMs)
        : this.findApproval(report, nowMs);
    if (!candidates) {
      base.reason = approvalId !== null ? 'APPROVAL_UNKNOWN' : 'NO_APPROVAL';
      base.reasons = [base.reason];
      return base;
    }
    if (!candidates.authorized) {
      base.reason = candidates.reason;
      base.reasons = candidates.reasons;
      base.approvalId = candidates.approvalId;
      base.approvalDigest = candidates.approvalDigest;
      base.mode = candidates.mode;
      base.comparisonId = candidates.comparisonId;
      base.actor = candidates.actor;
      base.attribution = candidates.attribution;
      return base;
    }
    return {
      ...base,
      authorized: true,
      reason: 'AUTHORIZED',
      reasons: [],
      approvalId: candidates.approvalId,
      approvalDigest: candidates.approvalDigest,
      mode: candidates.mode,
      comparisonId: candidates.comparisonId,
      actor: candidates.actor,
      attribution: candidates.attribution,
    };
  }

  private findApproval(
    report: PromotionReportRecord,
    nowMs: number,
  ): {
    authorized: boolean;
    reason: string;
    reasons: string[];
    approvalId: string | null;
    approvalDigest: string | null;
    mode: 'direct' | 'carried-forward' | null;
    comparisonId: string | null;
    actor: PromotionActor | null;
    attribution: string | null;
  } | null {
    const direct = this.db
      .query<ApprovalRow, [string, number]>(
        `SELECT * FROM promotion_approvals
         WHERE report_id = ? AND approved_at_ms <= ?
         ORDER BY approved_at_ms DESC, approval_id ASC`,
      )
      .all(report.reportId, nowMs);
    let lastRefusal: {
      authorized: boolean;
      reason: string;
      reasons: string[];
      approvalId: string | null;
      approvalDigest: string | null;
      mode: 'direct' | 'carried-forward' | null;
      comparisonId: string | null;
      actor: PromotionActor | null;
      attribution: string | null;
    } | null = null;
    for (const row of direct) {
      const decision = this.inspectApproval(report, row, 'direct', null, nowMs);
      if (decision.authorized) return decision;
      lastRefusal = decision;
    }
    const comparisons = this.db
      .query<ComparisonRow, [string]>(
        `SELECT * FROM promotion_carry_forward_comparisons
         WHERE target_report_id = ? AND result = 'match'
         ORDER BY compared_at_ms DESC, comparison_id ASC`,
      )
      .all(report.reportId);
    for (const comparison of comparisons) {
      const approvalRow = this.db
        .query<ApprovalRow, [string]>(
          'SELECT * FROM promotion_approvals WHERE approval_id = ?',
        )
        .get(comparison.approval_id);
      if (!approvalRow) continue;
      const record = comparisonRecord(comparison);
      const decision = this.inspectApproval(
        report,
        approvalRow,
        'carried-forward',
        record,
        nowMs,
      );
      if (decision.authorized) return decision;
      lastRefusal = decision;
    }
    return lastRefusal;
  }

  private directOrCarriedApproval(
    report: PromotionReportRecord,
    approvalId: string,
    nowMs: number,
  ) {
    const approvalRow = this.db
      .query<ApprovalRow, [string]>(
        'SELECT * FROM promotion_approvals WHERE approval_id = ?',
      )
      .get(approvalId);
    if (!approvalRow) return null;
    if (approvalRow.report_id === report.reportId) {
      return this.inspectApproval(report, approvalRow, 'direct', null, nowMs);
    }
    const comparison = this.db
      .query<ComparisonRow, [string, string]>(
        `SELECT * FROM promotion_carry_forward_comparisons
         WHERE approval_id = ? AND target_report_id = ?`,
      )
      .get(approvalId, report.reportId);
    if (!comparison) {
      return {
        authorized: false,
        reason: 'APPROVAL_NOT_BOUND',
        reasons: ['APPROVAL_NOT_BOUND'],
        approvalId,
        approvalDigest: approvalRow.approval_digest,
        mode: null,
        comparisonId: null,
        actor: null,
        attribution: null,
      };
    }
    return this.inspectApproval(
      report,
      approvalRow,
      'carried-forward',
      comparisonRecord(comparison),
      nowMs,
    );
  }

  private inspectApproval(
    report: PromotionReportRecord,
    row: ApprovalRow,
    mode: 'direct' | 'carried-forward',
    comparison: PromotionCarryForwardComparisonRecord | null,
    nowMs: number,
  ): {
    authorized: boolean;
    reason: string;
    reasons: string[];
    approvalId: string | null;
    approvalDigest: string | null;
    mode: 'direct' | 'carried-forward' | null;
    comparisonId: string | null;
    actor: PromotionActor | null;
    attribution: string | null;
  } {
    const approval = approvalRecord(row);
    const reasons: string[] = [];
    if (this.getRevocation(approval.approvalId)) {
      reasons.push('APPROVAL_REVOKED');
    }
    if (approval.expiresAtMs !== null && nowMs >= approval.expiresAtMs) {
      reasons.push('APPROVAL_EXPIRED');
    }
    if (approval.approvedAtMs > nowMs) reasons.push('APPROVAL_NOT_YET_VALID');
    if (approval.reportDigest !== report.reportDigest && mode === 'direct') {
      reasons.push('REPORT_DIGEST_MISMATCH');
    }
    if (
      approval.reviewedRelevantInputFingerprint !==
      report.reviewedRelevantInputFingerprint
    ) {
      reasons.push('FINGERPRINT_MISMATCH');
    }
    if (!targetsEqual(approval.target, report.target)) {
      reasons.push('TARGET_MISMATCH');
    }
    if (mode === 'carried-forward') {
      if (!comparison) {
        reasons.push('CARRY_FORWARD_MISSING');
      } else {
        const originalReport = this.getReport(approval.reportId);
        if (!originalReport) {
          reasons.push('ORIGINAL_REPORT_MISSING');
        } else {
          const historical = this.verifyHistoricalReport(originalReport);
          if (!historical.ok) {
            reasons.push('ORIGINAL_REPORT_VERIFICATION_FAILED');
          }
        }
        if (comparison.result !== 'match') {
          reasons.push('CARRY_FORWARD_MISMATCH');
        }
        if (comparison.targetReportDigest !== report.reportDigest) {
          reasons.push('REPORT_DIGEST_MISMATCH');
        }
        if (
          comparison.targetFingerprint !==
          report.reviewedRelevantInputFingerprint
        ) {
          reasons.push('FINGERPRINT_MISMATCH');
        }
        if (!targetsEqual(comparison.target, report.target)) {
          reasons.push('TARGET_MISMATCH');
        }
        if (comparison.targetEvidenceDigest !== report.report.evidenceDigest) {
          reasons.push('EVIDENCE_MISMATCH');
        }
        if (comparison.targetResearchStatus !== report.report.research.status) {
          reasons.push('RESEARCH_STATUS_MISMATCH');
        }
        if (comparison.targetResearchAgent !== report.report.research.agent) {
          reasons.push('RESEARCH_AGENT_MISMATCH');
        }
        if (
          comparison.targetResearchResultSha256 !==
          report.report.research.resultSha256
        ) {
          reasons.push('RESEARCH_RESULT_MISMATCH');
        }
        if (
          !sameVerdictRefs(
            comparison.targetResearchVerdictRefs,
            report.report.research.verdictRefs,
          )
        ) {
          reasons.push('RESEARCH_VERDICTS_MISMATCH');
        }
        if (
          comparison.result === 'match' &&
          (comparison.approvalResearchStatus !==
            comparison.targetResearchStatus ||
            comparison.approvalResearchAgent !==
              comparison.targetResearchAgent ||
            comparison.approvalResearchResultSha256 !==
              comparison.targetResearchResultSha256 ||
            !sameVerdictRefs(
              comparison.approvalResearchVerdictRefs,
              comparison.targetResearchVerdictRefs,
            ))
        ) {
          reasons.push('RESEARCH_MISMATCH');
        }
      }
    }
    const uniqueReasons = [...new Set(reasons)];
    return {
      authorized: uniqueReasons.length === 0,
      reason: uniqueReasons[0] ?? 'AUTHORIZED',
      reasons: uniqueReasons,
      approvalId: approval.approvalId,
      approvalDigest: approval.approvalDigest,
      mode,
      comparisonId: comparison?.comparisonId ?? null,
      actor: approval.actor,
      attribution: approval.attribution,
    };
  }

  close(): void {
    this.db.close();
  }
}

export type PromotionStore = SqlitePromotionStore;

export function createPromotionStore(
  sqlitePath: string,
  options: PromotionStoreOptions,
): PromotionStore {
  if (typeof sqlitePath !== 'string' || sqlitePath.length === 0) {
    throw new Error('promotion store path must be a non-empty string');
  }
  return new SqlitePromotionStore(sqlitePath, options);
}
