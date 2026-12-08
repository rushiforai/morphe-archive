// GitHub App-side promotion controller for the canonical `dev` -> `main`
// dashboard (plans 07 and 12).
//
// This module is the only place that turns authenticated GitHub events and
// maintainer comments into promotion decisions. It owns no durable truth:
// signed report envelopes, approvals, carry-forward comparisons and replay
// records live in `promotion-store.ts`; report digests, reviewed-input
// fingerprints and signed-envelope verification live in `promotion-report.ts`;
// and all GitHub API access goes through `promotion-github.ts`.
//
// Safety invariants enforced here:
//   * every incoming signed envelope is authenticated against the store's
//     protected target-scoped enrollment (integrity, signer revocation,
//     Ed25519 signature, target and expiry) before any GitHub call; the
//     final append still re-verifies against independently resolved state,
//   * a report is accepted only through the store's signed-envelope verifier
//     with pinned report ID/digest and an independently resolved current
//     state; a missing or failing current-state resolver fails closed,
//   * incoming report fields never seed the trusted current state; they are
//     used only for the pre-GitHub authentication above and are re-verified
//     against independently derived state before storage,
//   * every approval and every later use re-reads the actor's live GitHub
//     permission; bots, apps and non-maintainers never authorize anything,
//   * the approval command is exact, parsed without shell interpolation and
//     bound to the canonical dashboard PR,
//   * check and comment publication is idempotent and keyed by the exact
//     candidate revision; foreign or duplicate comments are never touched,
//   * no code path merges, releases, deploys, executes candidate code or reads
//     provider credentials.

import {
  PROMOTION_BASE_BRANCH,
  PROMOTION_CANDIDATE_BRANCH,
  PROMOTION_CHECK_NAME,
  isMaintainerPermission,
  parseWebhookDelivery,
} from './promotion-github';
import type {
  GitHubActor,
  GitHubBranchRef,
  GitHubCheckRun,
  GitHubCheckRunInput,
  GitHubCommitInfo,
  GitHubComparison,
  GitHubIssueComment,
  GitHubMergeQueueEntry,
  GitHubPullRequest,
  GitHubRepositoryPermission,
  HeaderSource,
  ParsedWebhookDelivery,
} from './promotion-github';
import {
  promotionReportDigest,
  type PromotionCurrentState,
  type PromotionReportEnvelope,
} from '../../tools/insights-review/src/promotion-report';
import type { PromotionMergeGroupContext } from '../../tools/insights-review/src/promotion-producer';
import {
  PromotionStoreError,
  promotionApprovalAttribution,
  type PromotionActor,
  type PromotionDecision,
  type PromotionEventDeliveryRecord,
  type PromotionReportRecord,
  type PromotionStore,
  type PromotionTargetLease,
} from '../../tools/insights-review/src/promotion-store';
import { sha256Hex } from '../../tools/insights-review/src/paths';

export const PROMOTION_DASHBOARD_TITLE = 'Promotion: dev → main';
export const PROMOTION_DASHBOARD_START_MARKER =
  '<!-- insights-promotion-dashboard:v1:start -->';
export const PROMOTION_DASHBOARD_END_MARKER =
  '<!-- insights-promotion-dashboard:v1:end -->';
export const PROMOTION_COMMENT_START_MARKER =
  '<!-- insights-promotion-comment:v1:start -->';
export const PROMOTION_COMMENT_END_MARKER =
  '<!-- insights-promotion-comment:v1:end -->';
export const PROMOTION_APPROVAL_COMMAND_PREFIX = '/insights-approve';
export const PROMOTION_ATTRIBUTION_VERSION = 'promotion-attribution-v1';
export const PROMOTION_CHANNEL = 'stable';
export const PROMOTION_LEASE_TTL_MS = 120_000;
export const PROMOTION_EXTERNAL_PROTECTION_REQUIREMENT =
  'Required externally: strict up-to-date branch protection/ruleset on main must require the Insights Promotion Gate. Periodic revalidation and this controller do not replace that boundary.';

/**
 * Deployment-enforced single-writer boundary. `serialize` must drain all
 * previously in-flight publications and prevent another process from running
 * a publication concurrently. An ordinary in-process mutex does not satisfy
 * this contract.
 */
export interface PromotionPublicationWriter {
  serialize<T>(task: () => Promise<T>): Promise<T>;
}

export type PromotionPublicationSerialization = 'enforced' | 'unresolved';

type PromotionEvaluation = Omit<PromotionGateResult, 'dashboard' | 'check'>;

const REVISION = /^[0-9a-f]{40}$/;
const OBJECT_ID = /^[0-9a-f]{40}(?:[0-9a-f]{24})?$/;
const APPROVAL_COMMAND =
  /^\/insights-approve report=(rpt-[0-9a-f]{64}) fingerprint=([0-9a-f]{64})$/;
const MERGE_GROUP_REF_PREFIX = 'refs/heads/gh-readonly-queue/main/pr-';
const MERGE_GROUP_BASE_REF = `refs/heads/${PROMOTION_BASE_BRANCH}`;

/**
 * Canonical queued-PR membership and synthetic parent binding. A success also
 * exposes the exact live `dev` revision bound by the sole queue entry.
 */
interface MergeGroupMembership {
  readonly reason: string | null;
  readonly sourceRevision: string | null;
}

/**
 * An exact merge-queue head ref, never a normal branch. The payload's head
 * SHA is still unverified until GitHub resolves this ref to it.
 */
function hasUnsafeRefCharacter(value: string): boolean {
  for (const character of value) {
    const code = character.codePointAt(0) ?? 0;
    if (code <= 0x20 || code === 0x7f) return true;
    if ('~^:?*[\\'.includes(character)) return true;
  }
  return false;
}

function isMergeGroupHeadRef(ref: string): boolean {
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

export interface PromotionApprovalCommand {
  reportId: string;
  fingerprint: string;
  /** Exact trimmed command text that was hashed into the approval record. */
  text: string;
}

/**
 * Parse only the exact approval command accepted on the dashboard PR.
 * Wildcards, extra arguments, alternate spacing and trailing text reject.
 */
export function parsePromotionApprovalCommand(
  body: string,
): PromotionApprovalCommand | null {
  if (typeof body !== 'string') return null;
  const text = body.trim();
  const match = APPROVAL_COMMAND.exec(text);
  if (!match) return null;
  return { reportId: match[1]!, fingerprint: match[2]!, text };
}

/** Render the exact command a maintainer must post on the dashboard PR. */
export function promotionApprovalCommand(
  reportId: string,
  fingerprint: string,
): string {
  return `${PROMOTION_APPROVAL_COMMAND_PREFIX} report=${reportId} fingerprint=${fingerprint}`;
}

export type PromotionPrerequisiteStatus =
  'success' | 'pending' | 'failure' | 'skipped';

export interface PromotionPrerequisite {
  readonly name: string;
  readonly status: PromotionPrerequisiteStatus;
  readonly details?: string;
}

export interface PromotionPrerequisiteInput {
  readonly repository: string;
  readonly candidateBranch: string;
  readonly candidateRevision: string;
  readonly baseBranch: string;
  readonly baseRevision: string;
  readonly reportId: string | null;
}

export type PromotionPrerequisiteResolver = (
  input: PromotionPrerequisiteInput,
) =>
  readonly PromotionPrerequisite[] | Promise<readonly PromotionPrerequisite[]>;

export interface PromotionCurrentStateInput {
  readonly repository: string;
  readonly candidateBranch: string;
  readonly candidateRevision: string;
  readonly baseBranch: string;
  readonly baseRevision: string;
  readonly reportId: string | null;
  /** Unverified ingestion candidate, not a substitute for trusted state. */
  readonly incomingReport?: PromotionReportEnvelope['report'];
  /**
   * Independently verified synthetic-group context. The candidate revision is
   * the queue ref's exact head, not the `dev` branch, and the derived source is
   * the pinned `dev` revision. Absent for ordinary `dev` ingestion.
   */
  readonly queueContext?: PromotionMergeGroupContext;
}

/**
 * Trusted current-state resolver. Rebuild content-bound state from the
 * repository and trusted tooling, independently matching any incoming report.
 */
export type PromotionCurrentStateResolver = (
  input: PromotionCurrentStateInput,
) => PromotionCurrentState | null | Promise<PromotionCurrentState | null>;

/** Operator input for one signed-envelope ingestion. */
export interface PromotionIngestOptions {
  /**
   * Exact ephemeral merge-group queue ref. Supplying it selects the synthetic
   * path: this app re-resolves the ref, verifies the sole canonical queued PR
   * and two-parent binding, and requires the envelope's candidate/base to be
   * that verified group head/base. Omitted means ordinary `dev` ingestion.
   */
  readonly queueRef?: string;
}

/** The GitHub transport operations this controller needs. */
export interface PromotionGitHub {
  getBranchHead(branch: string): Promise<GitHubBranchRef>;
  /** Resolve one fully qualified ref; queue refs are not branches. */
  getRef(ref: string): Promise<GitHubBranchRef>;
  compareCommits(base: string, head: string): Promise<GitHubComparison>;
  /** Missing capability means queue membership cannot be verified. */
  getMergeQueueEntries?(
    branch: string,
  ): Promise<readonly GitHubMergeQueueEntry[]>;
  /** Missing capability means synthetic-group binding cannot be verified. */
  getCommit?(sha: string): Promise<GitHubCommitInfo>;
  listPullRequests(query: {
    state?: 'open' | 'closed' | 'all';
    head?: string;
    base?: string;
  }): Promise<GitHubPullRequest[]>;
  getRepositoryPermission(login: string): Promise<GitHubRepositoryPermission>;
  getIssueComment(commentId: number): Promise<GitHubIssueComment>;
  ensurePromotionDashboard(input: {
    title: string;
    body: string;
    draft?: boolean;
  }): Promise<{
    pullRequest: GitHubPullRequest;
    created: boolean;
    updated: boolean;
  }>;
  upsertPullRequestComment(
    number: number,
    marker: string,
    body: string,
    trustedBotUserId: number,
  ): Promise<{ comment: GitHubIssueComment; created: boolean }>;
  upsertCheckRun(
    input: GitHubCheckRunInput,
  ): Promise<{ checkRun: GitHubCheckRun; created: boolean }>;
}

export interface PromotionAppOptions {
  github: PromotionGitHub;
  store: PromotionStore;
  /** Exact canonical repository (`owner/name`). */
  repository: string;
  /** Webhook HMAC secret; never rendered or logged. */
  webhookSecret: string;
  /** Immutable numeric user ID of this App's bot account. */
  trustedBotUserId: number;
  /**
   * Independent current-state resolver. When absent, reconciliation fails
   * closed instead of trusting the incoming report.
   */
  resolveCurrentState?: PromotionCurrentStateResolver | null;
  /** Resolves prerequisite check state for the exact candidate. */
  resolvePrerequisites?: PromotionPrerequisiteResolver | null;
  /**
   * Stable identity of this reconciler for the store's durable target lease.
   * Missing means GitHub writes fail closed.
   */
  leaseHolderId?: string | null;
  /** Deployment-enforced serialized publication boundary. */
  publicationWriter?: PromotionPublicationWriter | null;
  /** Milliseconds since the Unix epoch; defaults to `Date.now`. */
  now?: () => number;
  channel?: string;
  dashboardTitle?: string;
  dashboardDraft?: boolean;
}

export type PromotionGateStatus = 'success' | 'failure' | 'in_progress';

export interface PromotionGateCheckPublication {
  readonly checkRunId: number;
  readonly headSha: string;
  readonly status: GitHubCheckRunInput['status'];
  readonly conclusion: GitHubCheckRunInput['conclusion'];
  readonly created: boolean;
}

export interface PromotionDashboardPublication {
  readonly pullRequestNumber: number;
  readonly created: boolean;
  readonly updated: boolean;
  readonly commentId: number;
  readonly commentCreated: boolean;
}

export interface PromotionGateResult {
  /** True only when every required condition for the exact candidate passed. */
  readonly ok: boolean;
  readonly reason: string;
  readonly reasons: readonly string[];
  readonly nowMs: number;
  readonly candidateRevision: string | null;
  readonly baseRevision: string | null;
  readonly report: PromotionReportRecord | null;
  readonly verificationStatus: string | null;
  readonly decision: PromotionDecision | null;
  /** Live actor permission re-read at decision time. */
  readonly actor: PromotionActor | null;
  readonly prerequisites: readonly PromotionPrerequisite[];
  readonly dashboard: PromotionDashboardPublication | null;
  readonly check: PromotionGateCheckPublication | null;
  /** Stable gate marker for a check summary: success/failure/in_progress. */
  readonly gateStatus: PromotionGateStatus;
  /** `enforced` only when a deployment serialized writer was supplied. */
  readonly publicationSerialization: PromotionPublicationSerialization;
}

export interface PromotionReconcileOptions {
  /** A signed report envelope to verify and append before deciding. */
  reportEnvelope?: PromotionReportEnvelope;
  /** Pin one stored report; otherwise the newest report for the target. */
  reportId?: string;
}

export type PromotionWebhookStatus =
  'processed' | 'duplicate' | 'ignored' | 'rejected';

export interface PromotionWebhookResult {
  readonly status: PromotionWebhookStatus;
  readonly deliveryId: string | null;
  readonly event: string | null;
  readonly reason: string | null;
  readonly approval: {
    readonly approvalId: string;
    readonly created: boolean;
  } | null;
  readonly gate: PromotionGateResult | null;
}

export interface PromotionWebhookRequest {
  readonly headers: HeaderSource;
  readonly rawBody: string | Uint8Array | ArrayBuffer;
}

const PULL_REQUEST_ACTIONS: Record<string, true> = {
  opened: true,
  synchronize: true,
  reopened: true,
  edited: true,
  converted_to_draft: true,
  ready_for_review: true,
};

interface ActorVerification {
  ok: boolean;
  reasons: string[];
  actor: PromotionActor | null;
}

function uniqueReasons(values: readonly string[]): string[] {
  return [...new Set(values)];
}

function sameTarget(
  a: {
    repository: string;
    candidateBranch: string;
    baseBranch: string;
    channel: string;
  },
  b: {
    repository: string;
    candidateBranch: string;
    baseBranch: string;
    channel: string;
  },
): boolean {
  return (
    a.repository === b.repository &&
    a.candidateBranch === b.candidateBranch &&
    a.baseBranch === b.baseBranch &&
    a.channel === b.channel
  );
}

function rawBodyBuffer(raw: string | Uint8Array | ArrayBuffer): Buffer {
  if (typeof raw === 'string') return Buffer.from(raw, 'utf8');
  if (raw instanceof Uint8Array) return Buffer.from(raw);
  return Buffer.from(new Uint8Array(raw));
}

function webhookErrorReason(error: unknown): string {
  if (
    typeof error === 'object' &&
    error !== null &&
    'code' in error &&
    typeof error.code === 'string'
  )
    return error.code.toUpperCase().replace(/-/g, '_');
  return 'WEBHOOK_REJECTED';
}

function storeErrorReason(error: unknown): {
  reason: string;
  reasons: string[];
} {
  if (error instanceof PromotionStoreError) {
    return { reason: error.code, reasons: [error.code, error.message] };
  }
  return {
    reason: 'STORE_ERROR',
    reasons: [
      'STORE_ERROR',
      error instanceof Error ? error.message : 'unknown',
    ],
  };
}

function isPositiveInteger(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value > 0;
}

function validatePrerequisite(value: unknown): PromotionPrerequisite | null {
  if (typeof value !== 'object' || value === null) return null;
  const record = value as Record<string, unknown>;
  if (typeof record.name !== 'string' || record.name.trim().length === 0)
    return null;
  if (
    record.status !== 'success' &&
    record.status !== 'pending' &&
    record.status !== 'failure' &&
    record.status !== 'skipped'
  )
    return null;
  if (record.details !== undefined && typeof record.details !== 'string')
    return null;
  return {
    name: record.name,
    status: record.status,
    ...(record.details === undefined ? {} : { details: record.details }),
  };
}

/**
 * Promotion decision/controller. All side effects are GitHub checks, the
 * canonical dashboard PR body and one marker-owned bot comment; it never
 * merges, releases, deploys or executes candidate code.
 */
export class PromotionApp {
  private readonly github: PromotionGitHub;
  private readonly store: PromotionStore;
  private readonly repository: string;
  private readonly webhookSecret: string;
  private readonly trustedBotUserId: number;
  private readonly resolveCurrentState: PromotionCurrentStateResolver | null;
  private readonly resolvePrerequisites: PromotionPrerequisiteResolver | null;
  private readonly leaseHolderId: string | null;
  private readonly publicationWriter: PromotionPublicationWriter | null;
  private readonly nowFn: () => number;
  private readonly channel: string;
  private readonly dashboardTitle: string;
  private readonly dashboardDraft: boolean;

  constructor(options: PromotionAppOptions) {
    if (typeof options !== 'object' || options === null)
      throw new Error('Promotion app options are required');
    if (
      typeof options.repository !== 'string' ||
      !/^[A-Za-z0-9][A-Za-z0-9_.-]{0,99}\/[A-Za-z0-9][A-Za-z0-9_.-]{0,99}$/.test(
        options.repository,
      )
    )
      throw new Error('Promotion app repository must be exactly owner/name');
    if (
      typeof options.webhookSecret !== 'string' ||
      options.webhookSecret.length === 0
    )
      throw new Error('Promotion app webhook secret is required');
    if (!isPositiveInteger(options.trustedBotUserId))
      throw new Error('Promotion app trusted bot user ID is required');
    if (typeof options.github !== 'object' || options.github === null)
      throw new Error('Promotion app GitHub transport is required');
    if (typeof options.store !== 'object' || options.store === null)
      throw new Error('Promotion app store is required');
    if (
      options.resolveCurrentState !== undefined &&
      options.resolveCurrentState !== null &&
      typeof options.resolveCurrentState !== 'function'
    )
      throw new Error('Promotion app current-state resolver is invalid');
    if (
      options.resolvePrerequisites !== undefined &&
      options.resolvePrerequisites !== null &&
      typeof options.resolvePrerequisites !== 'function'
    )
      throw new Error('Promotion app prerequisite resolver is invalid');
    if (
      options.leaseHolderId !== undefined &&
      options.leaseHolderId !== null &&
      (typeof options.leaseHolderId !== 'string' ||
        options.leaseHolderId.length === 0 ||
        options.leaseHolderId.length > 200)
    )
      throw new Error('Promotion app lease holder ID is invalid');
    if (
      options.publicationWriter !== undefined &&
      options.publicationWriter !== null &&
      typeof options.publicationWriter.serialize !== 'function'
    )
      throw new Error('Promotion app publication writer is invalid');
    if (options.now !== undefined && typeof options.now !== 'function')
      throw new Error('Promotion app clock is invalid');
    this.github = options.github;
    this.store = options.store;
    this.repository = options.repository;
    this.webhookSecret = options.webhookSecret;
    this.trustedBotUserId = options.trustedBotUserId;
    this.resolveCurrentState = options.resolveCurrentState ?? null;
    this.resolvePrerequisites = options.resolvePrerequisites ?? null;
    this.leaseHolderId = options.leaseHolderId ?? null;
    this.publicationWriter = options.publicationWriter ?? null;
    this.nowFn = options.now ?? Date.now;
    this.channel = options.channel ?? PROMOTION_CHANNEL;
    this.dashboardTitle = options.dashboardTitle ?? PROMOTION_DASHBOARD_TITLE;
    this.dashboardDraft = options.dashboardDraft ?? false;
  }

  private now(): number {
    const value = this.nowFn();
    if (!Number.isFinite(value) || value < 0)
      throw new Error('Promotion app clock returned an invalid time');
    return Math.floor(value);
  }

  private target() {
    return {
      repository: this.repository,
      candidateBranch: PROMOTION_CANDIDATE_BRANCH,
      baseBranch: PROMOTION_BASE_BRANCH,
      channel: this.channel,
    } as const;
  }

  private latestReport(revisions?: {
    candidateRevision: string;
    baseRevision: string;
  }): PromotionReportRecord | null {
    const target = this.target();
    const reports = this.store
      .listReports()
      .filter(
        (record) =>
          sameTarget(record.target, target) &&
          (!revisions ||
            (record.candidateRevision === revisions.candidateRevision &&
              record.baseRevision === revisions.baseRevision)),
      );
    if (reports.length === 0) return null;
    return reports.reduce((latest, record) =>
      record.createdAtMs > latest.createdAtMs ||
      (record.createdAtMs === latest.createdAtMs &&
        record.reportId > latest.reportId)
        ? record
        : latest,
    );
  }

  private async resolveState(
    candidateRevision: string,
    baseRevision: string,
    reportId: string | null,
    incomingReport?: PromotionReportEnvelope['report'],
    queueContext?: PromotionMergeGroupContext,
  ): Promise<{ current: PromotionCurrentState | null; reason: string | null }> {
    if (!this.resolveCurrentState)
      return {
        current: null,
        reason: 'CURRENT_STATE_RESOLVER_MISSING',
      };
    try {
      const current = await this.resolveCurrentState({
        repository: this.repository,
        candidateBranch: PROMOTION_CANDIDATE_BRANCH,
        candidateRevision,
        baseBranch: PROMOTION_BASE_BRANCH,
        baseRevision,
        reportId,
        ...(incomingReport === undefined ? {} : { incomingReport }),
        ...(queueContext === undefined ? {} : { queueContext }),
      });
      if (!current)
        return { current: null, reason: 'CURRENT_STATE_UNAVAILABLE' };
      return { current, reason: null };
    } catch {
      return { current: null, reason: 'CURRENT_STATE_RESOLVER_FAILED' };
    }
  }

  private async actorPermission(
    numericId: number,
    login: string,
  ): Promise<ActorVerification> {
    let permission: GitHubRepositoryPermission;
    try {
      permission = await this.github.getRepositoryPermission(login);
    } catch {
      return { ok: false, reasons: ['PERMISSION_LOOKUP_FAILED'], actor: null };
    }
    if (!permission.user)
      return {
        ok: false,
        reasons: ['APPROVER_IDENTITY_MISSING'],
        actor: null,
      };
    if (permission.user.type !== 'User')
      return { ok: false, reasons: ['APPROVER_NOT_HUMAN'], actor: null };
    if (permission.user.id !== numericId)
      return {
        ok: false,
        reasons: ['APPROVER_IDENTITY_MISMATCH'],
        actor: null,
      };
    if (!isMaintainerPermission(permission))
      return {
        ok: false,
        reasons: ['APPROVER_NOT_MAINTAINER'],
        actor: null,
      };
    const level: 'maintain' | 'admin' =
      permission.roleName === 'admin' ||
      permission.userPermissions?.admin === true
        ? 'admin'
        : 'maintain';
    return {
      ok: true,
      reasons: [],
      actor: {
        numericId: permission.user.id,
        login: permission.user.login,
        permission: level,
        kind: 'user',
      },
    };
  }

  private reportApprovalBlocker(
    report: PromotionReportRecord['report'],
  ): string | null {
    if (report.intendedUse !== 'real-approval') return 'NON_PRODUCTION_REPORT';
    if (
      report.reviewProvider.kind !== 'omp' ||
      report.reviewProvider.production !== true
    )
      return 'NON_PRODUCTION_REPORT';
    return null;
  }

  /**
   * Re-read the approval comment from GitHub on every authorization use so a
   * lost edit/delete delivery cannot leave stale authorization. The command
   * must still be exact, still name the approved report/fingerprint, and the
   * comment author must still be the recorded human approver.
   */
  private async liveApprovalRevalidation(
    decision: PromotionDecision,
  ): Promise<string[]> {
    if (!decision.approvalId) return ['APPROVAL_MISSING'];
    const approval = this.store.getApproval(decision.approvalId);
    if (!approval) return ['APPROVAL_MISSING'];
    const commentId = Number(approval.sourceCommentId);
    if (!Number.isSafeInteger(commentId) || commentId <= 0)
      return ['APPROVAL_COMMENT_INVALID'];
    let comment: GitHubIssueComment;
    try {
      comment = await this.github.getIssueComment(commentId);
    } catch {
      return ['APPROVAL_COMMENT_UNAVAILABLE'];
    }
    if (comment.user.type !== 'User')
      return ['APPROVAL_COMMENT_AUTHOR_INVALID'];
    if (comment.user.id !== approval.actor.numericId)
      return ['APPROVAL_COMMENT_AUTHOR_MISMATCH'];
    const command = parsePromotionApprovalCommand(comment.body.trim());
    if (!command) return ['APPROVAL_COMMENT_WITHDRAWN'];
    if (command.reportId !== approval.reportId)
      return ['APPROVAL_COMMENT_REPORT_MISMATCH'];
    if (command.fingerprint !== approval.reviewedRelevantInputFingerprint)
      return ['APPROVAL_COMMENT_FINGERPRINT_MISMATCH'];
    if (sha256Hex(command.text) !== approval.commandDigest)
      return ['APPROVAL_COMMENT_CHANGED'];
    return [];
  }

  private recordCarryForwards(
    report: PromotionReportRecord,
    current: PromotionCurrentState,
    nowMs: number,
  ): string[] {
    const failures: string[] = [];
    const target = this.target();
    for (const approval of this.store.listApprovals()) {
      if (approval.reportId === report.reportId) continue;
      if (!sameTarget(approval.target, target)) continue;
      const comparisonId = `cf-${sha256Hex(
        `${approval.approvalId}\n${report.reportId}`,
      )}`;
      try {
        this.store.recordCarryForward({
          comparisonId,
          approvalId: approval.approvalId,
          reportId: report.reportId,
          comparedAtMs: nowMs,
          current,
        });
      } catch (error) {
        failures.push(storeErrorReason(error).reason);
      }
    }
    return failures;
  }

  private async evaluatePrerequisites(
    candidateRevision: string,
    baseRevision: string,
    reportId: string | null,
  ): Promise<{
    items: PromotionPrerequisite[];
    reasons: string[];
    failed: boolean;
    pending: boolean;
    unavailable: string | null;
  }> {
    if (!this.resolvePrerequisites)
      return {
        items: [],
        reasons: ['PREREQUISITES_RESOLVER_MISSING'],
        failed: true,
        pending: false,
        unavailable: 'PREREQUISITES_RESOLVER_MISSING',
      };
    let values: readonly PromotionPrerequisite[];
    try {
      values = await this.resolvePrerequisites({
        repository: this.repository,
        candidateBranch: PROMOTION_CANDIDATE_BRANCH,
        candidateRevision,
        baseBranch: PROMOTION_BASE_BRANCH,
        baseRevision,
        reportId,
      });
    } catch {
      return {
        items: [],
        reasons: ['PREREQUISITES_UNAVAILABLE'],
        failed: true,
        pending: false,
        unavailable: 'PREREQUISITES_UNAVAILABLE',
      };
    }
    if (!Array.isArray(values))
      return {
        items: [],
        reasons: ['PREREQUISITES_MALFORMED'],
        failed: true,
        pending: false,
        unavailable: 'PREREQUISITES_MALFORMED',
      };
    const items: PromotionPrerequisite[] = [];
    for (const value of values) {
      const item = validatePrerequisite(value);
      if (!item)
        return {
          items,
          reasons: ['PREREQUISITES_MALFORMED'],
          failed: true,
          pending: false,
          unavailable: 'PREREQUISITES_MALFORMED',
        };
      items.push(item);
    }
    const failedItems = items.filter(
      (item) => item.status === 'failure' || item.status === 'skipped',
    );
    const pendingItems = items.filter((item) => item.status === 'pending');
    return {
      items,
      reasons: [
        ...failedItems.map((item) => `PREREQUISITE_FAILED:${item.name}`),
        ...pendingItems.map((item) => `PREREQUISITE_PENDING:${item.name}`),
      ],
      failed: failedItems.length > 0,
      pending: pendingItems.length > 0,
      unavailable: null,
    };
  }

  private renderDashboard(
    result: Omit<PromotionGateResult, 'dashboard' | 'check'>,
  ): string {
    const target = this.target();
    const report = result.report;
    const decision = result.decision;
    const actor = result.actor;
    const blockers =
      result.reasons.length === 0
        ? ['- none']
        : result.reasons.map((reason) => `- \`${reason}\``);
    const approval = actor
      ? [
          `- Approved by @${actor.login} (\`${actor.permission}\`) via approval \`${
            decision?.approvalId ?? 'unknown'
          }\` (${decision?.mode ?? 'direct'}).`,
          `- ${promotionApprovalAttribution(
            actor.login,
            report?.reportId ?? 'unknown',
            report?.reviewedRelevantInputFingerprint ?? 'unknown',
          )}`,
        ]
      : ['- No valid maintainer approval is recorded for this candidate.'];
    const command =
      report &&
      report.status === 'current' &&
      result.verificationStatus === 'current'
        ? promotionApprovalCommand(
            report.reportId,
            report.reviewedRelevantInputFingerprint,
          )
        : null;
    return [
      PROMOTION_DASHBOARD_START_MARKER,
      `## ${this.dashboardTitle}`,
      '',
      `- Repository: \`${target.repository}\``,
      `- Candidate: \`${target.candidateBranch}@${
        result.candidateRevision ?? 'unknown'
      }\``,
      `- Base: \`${target.baseBranch}@${result.baseRevision ?? 'unknown'}\``,
      `- Channel: \`${target.channel}\``,
      `- Gate: **${result.gateStatus}** (\`${result.reason}\`)`,
      report
        ? `- Report: \`${report.reportId}\` — status \`${report.status}\`, digest \`${report.reportDigest}\``
        : '- Report: none',
      report
        ? `- Reviewed-input fingerprint: \`${report.reviewedRelevantInputFingerprint}\``
        : '- Reviewed-input fingerprint: none',
      report ? `- Report expiry: \`${report.expiresAtIso}\`` : null,
      report ? `- Report created: \`${report.createdAtIso}\`` : null,
      '',
      '### Approval',
      '',
      ...approval,
      '',
      'The agent report is advisory evidence. Approval is a GitHub-authenticated maintainer action, not independent verification, a reviewer verdict or proof that the report claims are true.',
      '',
      '### Blockers',
      '',
      ...blockers,
      '',
      '### Required external protection',
      '',
      PROMOTION_EXTERNAL_PROTECTION_REQUIREMENT,
      '',
      ...(command
        ? ['### Approval command', '', '```', command, '```', '']
        : [
            'No approval command is available until a current report exists.',
            '',
          ]),
      PROMOTION_DASHBOARD_END_MARKER,
    ]
      .filter((line): line is string => line !== null)
      .join('\n');
  }

  private renderComment(content: string): string {
    return [
      PROMOTION_COMMENT_START_MARKER,
      content
        .replace(PROMOTION_DASHBOARD_START_MARKER, '')
        .replace(PROMOTION_DASHBOARD_END_MARKER, '')
        .trim(),
      PROMOTION_COMMENT_END_MARKER,
    ].join('\n');
  }

  private async publishDashboard(
    result: Omit<PromotionGateResult, 'dashboard' | 'check'>,
  ): Promise<PromotionDashboardPublication> {
    const body = this.renderDashboard(result);
    const { pullRequest, created, updated } =
      await this.github.ensurePromotionDashboard({
        title: this.dashboardTitle,
        body,
        draft: this.dashboardDraft,
      });
    if (
      pullRequest.head.ref !== PROMOTION_CANDIDATE_BRANCH ||
      pullRequest.base.ref !== PROMOTION_BASE_BRANCH
    )
      throw new Error(
        'Promotion dashboard pull request does not have the canonical dev -> main shape',
      );
    const comment = await this.github.upsertPullRequestComment(
      pullRequest.number,
      PROMOTION_COMMENT_START_MARKER,
      this.renderComment(body),
      this.trustedBotUserId,
    );
    return {
      pullRequestNumber: pullRequest.number,
      created,
      updated,
      commentId: comment.comment.id,
      commentCreated: comment.created,
    };
  }

  private checkSummary(
    result: Omit<PromotionGateResult, 'dashboard' | 'check'>,
    candidateLabel = PROMOTION_CANDIDATE_BRANCH,
    baseLabel = PROMOTION_BASE_BRANCH,
  ): { title: string; summary: string; text: string } {
    const title =
      result.gateStatus === 'success'
        ? `Promotion gate passed for ${result.candidateRevision ?? 'candidate'}`
        : `Promotion gate ${result.gateStatus}: ${result.reason}`;
    const lines = [
      `Candidate: ${candidateLabel}@${result.candidateRevision ?? 'unknown'}`,
      `Base: ${baseLabel}@${result.baseRevision ?? 'unknown'}`,
      `Report: ${result.report?.reportId ?? 'none'}`,
      `Report digest: ${result.report?.reportDigest ?? 'none'}`,
      `Reviewed-input fingerprint: ${
        result.report?.reviewedRelevantInputFingerprint ?? 'none'
      }`,
      `Reasons: ${result.reasons.length === 0 ? 'none' : result.reasons.join(', ')}`,
      PROMOTION_EXTERNAL_PROTECTION_REQUIREMENT,
    ];
    if (result.actor)
      lines.push(
        promotionApprovalAttribution(
          result.actor.login,
          result.report?.reportId ?? 'unknown',
          result.report?.reviewedRelevantInputFingerprint ?? 'unknown',
        ),
      );
    return {
      title,
      summary: title,
      text: lines.join('\n'),
    };
  }

  private async publishCheck(
    result: Omit<PromotionGateResult, 'dashboard' | 'check'>,
    candidateLabel = PROMOTION_CANDIDATE_BRANCH,
    baseLabel = PROMOTION_BASE_BRANCH,
  ): Promise<PromotionGateCheckPublication> {
    if (!result.candidateRevision)
      throw new Error('Cannot publish a promotion check without a candidate');
    const status: GitHubCheckRunInput['status'] =
      result.gateStatus === 'in_progress' ? 'in_progress' : 'completed';
    const conclusion: GitHubCheckRunInput['conclusion'] =
      status === 'completed'
        ? result.gateStatus === 'success'
          ? 'success'
          : 'failure'
        : undefined;
    const output = this.checkSummary(result, candidateLabel, baseLabel);
    const { checkRun, created } = await this.github.upsertCheckRun({
      name: PROMOTION_CHECK_NAME,
      headSha: result.candidateRevision,
      status,
      ...(conclusion === undefined ? {} : { conclusion }),
      output,
      startedAt: new Date(result.nowMs).toISOString(),
      ...(status === 'completed'
        ? { completedAt: new Date(result.nowMs).toISOString() }
        : {}),
      ...(result.report
        ? { externalId: `insights-promotion:${result.report.reportDigest}` }
        : {}),
    });
    return {
      checkRunId: checkRun.id,
      headSha: result.candidateRevision,
      status,
      conclusion: conclusion ?? null,
      created,
    };
  }

  /** Authenticate before queueing or consulting GitHub; this does not accept a report. */
  verifyIncomingEnvelope(envelope: unknown): void {
    const verification = this.store.verifyIncomingEnvelope(
      envelope,
      this.now(),
      this.target(),
    );
    if (!verification.ok) {
      throw new PromotionStoreError(
        'REPORT_VERIFICATION_FAILED',
        `promotion report verification failed: ${verification.reasons.join(', ')}`,
      );
    }
  }

  /**
   * Verify, append and return one signed report for the exact current state.
   *
   * Without `queueRef` this is ordinary `dev` ingestion. With a queue ref this
   * independently resolves the ephemeral group ref, verifies the sole canonical
   * queued PR and two-parent binding, and requires the envelope to name that
   * exact group candidate/base. A `dev` report is never accepted as a group
   * report and a queue report is never accepted without its queue ref.
   */
  async ingestReport(
    envelope: PromotionReportEnvelope,
    options: PromotionIngestOptions = {},
  ): Promise<PromotionReportRecord> {
    this.verifyIncomingEnvelope(envelope);
    const blocker = this.reportApprovalBlocker(envelope.report);
    if (blocker) throw new Error(blocker);
    if (options.queueRef !== undefined)
      return this.ingestQueueReport(envelope, options.queueRef);
    const devRef = await this.github.getBranchHead(PROMOTION_CANDIDATE_BRANCH);
    const mainRef = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    const candidateRevision = devRef.object.sha;
    const baseRevision = mainRef.object.sha;
    if (!REVISION.test(candidateRevision) || !REVISION.test(baseRevision))
      throw new Error('GitHub returned an invalid branch revision');
    // A synthetic group report names the queue head, not the live `dev` head.
    // Refuse it here rather than relying on a resolver to notice the mismatch.
    if (
      envelope.report.candidateRevision !== candidateRevision ||
      envelope.report.baseRevision !== baseRevision
    )
      throw new Error('REPORT_NOT_FOR_CURRENT_DEV_HEAD');
    const { current, reason } = await this.resolveState(
      candidateRevision,
      baseRevision,
      envelope.report.reportId,
      envelope.report,
    );
    if (!current) throw new Error(reason ?? 'CURRENT_STATE_UNAVAILABLE');
    return this.appendVerifiedReport(envelope, current);
  }

  /**
   * Ingest one signed report for a synthetic merge-group head. Every input is
   * re-derived: the caller's queue ref is only a locator. The envelope must
   * match the verified group head/base, membership and parents are rechecked
   * before and after state derivation, and the signature is accepted only
   * against the resulting synthetic current state.
   */
  private async ingestQueueReport(
    envelope: PromotionReportEnvelope,
    queueRef: string,
  ): Promise<PromotionReportRecord> {
    if (!isMergeGroupHeadRef(queueRef)) throw new Error('QUEUE_REF_INVALID');
    let head: GitHubBranchRef;
    try {
      head = await this.github.getRef(queueRef);
    } catch {
      throw new Error('QUEUE_REF_UNAVAILABLE');
    }
    if (head.object.type !== 'commit' || !REVISION.test(head.object.sha))
      throw new Error('QUEUE_REF_INVALID');
    const headSha = head.object.sha;
    let baseHead: GitHubBranchRef;
    try {
      baseHead = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    } catch {
      throw new Error('QUEUE_BASE_UNAVAILABLE');
    }
    if (
      baseHead.object.type !== 'commit' ||
      !REVISION.test(baseHead.object.sha)
    )
      throw new Error('QUEUE_BASE_INVALID');
    const baseSha = baseHead.object.sha;
    if (
      envelope.report.candidateRevision !== headSha ||
      envelope.report.baseRevision !== baseSha
    )
      throw new Error('QUEUE_REPORT_REVISION_MISMATCH');
    const membership = await this.mergeGroupMembership({ headSha, baseSha });
    if (membership.reason !== null || membership.sourceRevision === null)
      throw new Error(
        membership.reason ?? 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
      );
    const queueContext: PromotionMergeGroupContext = {
      kind: 'merge-group',
      queueRef,
      candidateRevision: headSha,
      baseRevision: baseSha,
      sourceRevision: membership.sourceRevision,
    };
    const { current, reason } = await this.resolveState(
      headSha,
      baseSha,
      envelope.report.reportId,
      envelope.report,
      queueContext,
    );
    if (!current) throw new Error(reason ?? 'CURRENT_STATE_UNAVAILABLE');
    // State derivation can take time. Re-resolve the group and membership so a
    // moved ref or queue change during derivation is never stored.
    let settledHead: GitHubBranchRef;
    let settledBase: GitHubBranchRef;
    try {
      settledHead = await this.github.getRef(queueRef);
      settledBase = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    } catch {
      throw new Error('QUEUE_STATE_CHANGED');
    }
    if (
      settledHead.object.type !== 'commit' ||
      settledHead.object.sha !== headSha
    )
      throw new Error('QUEUE_REF_MOVED');
    if (
      settledBase.object.type !== 'commit' ||
      settledBase.object.sha !== baseSha
    )
      throw new Error('QUEUE_BASE_MOVED');
    const settled = await this.mergeGroupMembership({ headSha, baseSha });
    if (settled.reason !== null || settled.sourceRevision === null)
      throw new Error(settled.reason ?? 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE');
    if (settled.sourceRevision !== queueContext.sourceRevision)
      throw new Error('QUEUE_SOURCE_MOVED');
    return this.appendVerifiedReport(envelope, current);
  }

  private appendVerifiedReport(
    envelope: PromotionReportEnvelope,
    current: PromotionCurrentState,
  ): PromotionReportRecord {
    return this.store.appendReport(envelope, {
      nowMs: this.now(),
      current,
      expectedReportId: envelope.report.reportId,
      expectedReportDigest: promotionReportDigest(envelope.report),
    });
  }

  /**
   * Recompute the exact current candidate/base, independently resolve state,
   * evaluate the signed report and approval, re-check the actor, publish the
   * idempotent check and update the dashboard.
   *
   * All GitHub writes require a durable fenced lease and a deployment-serialized
   * writer; otherwise the gate fails closed without claiming success. Strict
   * branch protection remains an external requirement.
   */
  async reconcile(
    options: PromotionReconcileOptions = {},
  ): Promise<PromotionGateResult> {
    const nowMs = this.now();
    const serialization: PromotionPublicationSerialization = this
      .publicationWriter
      ? 'enforced'
      : 'unresolved';
    if (options.reportEnvelope) {
      try {
        this.verifyIncomingEnvelope(options.reportEnvelope);
      } catch (error) {
        const failure = storeErrorReason(error);
        return {
          ...this.failureEvaluation(nowMs, failure.reason, failure.reasons),
          dashboard: null,
          check: null,
          publicationSerialization: serialization,
        };
      }
    }
    if (!this.leaseHolderId) {
      return {
        ...this.failureEvaluation(nowMs, 'LEASE_UNAVAILABLE', [
          'LEASE_UNAVAILABLE',
        ]),
        dashboard: null,
        check: null,
        publicationSerialization: serialization,
      };
    }
    let lease: PromotionTargetLease;
    try {
      lease = this.store.acquireTargetLease({
        target: this.target(),
        holderId: this.leaseHolderId,
        leaseMs: PROMOTION_LEASE_TTL_MS,
        nowMs,
      });
    } catch {
      return {
        ...this.failureEvaluation(nowMs, 'LEASE_UNAVAILABLE', [
          'LEASE_UNAVAILABLE',
        ]),
        dashboard: null,
        check: null,
        publicationSerialization: serialization,
      };
    }
    try {
      return await this.reconcileWithLease(
        options,
        nowMs,
        lease,
        serialization,
      );
    } finally {
      try {
        this.store.releaseTargetLease({
          target: this.target(),
          holderId: this.leaseHolderId,
          fencingToken: lease.fencingToken,
          nowMs: this.now(),
        });
      } catch {
        // A stale token must never delete a successor's lease.
      }
    }
  }

  /** Periodic expiry/revalidation entry point for the trusted service. */
  async revalidate(): Promise<PromotionGateResult> {
    return this.reconcile();
  }

  /** Recovery retry after a failed publication. Never deduplicates failures. */
  async retry(): Promise<PromotionGateResult> {
    return this.reconcile();
  }

  private failureEvaluation(
    nowMs: number,
    reason: string,
    reasons: readonly string[],
    candidateRevision: string | null = null,
    baseRevision: string | null = null,
  ): PromotionEvaluation {
    return {
      ok: false,
      reason,
      reasons: uniqueReasons(reasons),
      nowMs,
      candidateRevision,
      baseRevision,
      report: null,
      verificationStatus: null,
      decision: null,
      actor: null,
      prerequisites: [],
      gateStatus: 'failure',
      publicationSerialization: this.publicationWriter
        ? 'enforced'
        : 'unresolved',
    };
  }

  private async reconcileWithLease(
    options: PromotionReconcileOptions,
    nowMs: number,
    lease: PromotionTargetLease,
    serialization: PromotionPublicationSerialization,
  ): Promise<PromotionGateResult> {
    const baseResult: Omit<PromotionGateResult, 'reason' | 'reasons'> = {
      ok: false,
      nowMs,
      candidateRevision: null,
      baseRevision: null,
      report: null,
      verificationStatus: null,
      decision: null,
      actor: null,
      prerequisites: [],
      gateStatus: 'failure',
      dashboard: null,
      check: null,
      publicationSerialization: serialization,
    };

    let candidateRevision: string;
    try {
      const devRef = await this.github.getBranchHead(
        PROMOTION_CANDIDATE_BRANCH,
      );
      candidateRevision = devRef.object.sha;
    } catch {
      const fallback = this.latestReport()?.candidateRevision ?? null;
      if (fallback) {
        return this.publishWithGuards(
          {
            ...baseResult,
            candidateRevision: fallback,
            reason: 'REFS_UNAVAILABLE',
            reasons: ['REFS_UNAVAILABLE'],
          },
          lease,
          serialization,
        );
      }
      return {
        ...baseResult,
        reason: 'REFS_UNAVAILABLE',
        reasons: ['REFS_UNAVAILABLE'],
      };
    }
    if (!REVISION.test(candidateRevision))
      return {
        ...baseResult,
        candidateRevision,
        reason: 'REFS_INVALID',
        reasons: ['REFS_INVALID'],
      };
    baseResult.candidateRevision = candidateRevision;

    let baseRevision: string;
    try {
      const mainRef = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
      baseRevision = mainRef.object.sha;
    } catch {
      return this.publishWithGuards(
        {
          ...baseResult,
          candidateRevision,
          reason: 'BASE_REFS_UNAVAILABLE',
          reasons: ['BASE_REFS_UNAVAILABLE'],
        },
        lease,
        serialization,
      );
    }
    if (!REVISION.test(baseRevision))
      return this.publishWithGuards(
        {
          ...baseResult,
          candidateRevision,
          baseRevision,
          reason: 'REFS_INVALID',
          reasons: ['REFS_INVALID'],
        },
        lease,
        serialization,
      );
    baseResult.baseRevision = baseRevision;

    if (candidateRevision === baseRevision)
      return {
        ...baseResult,
        reason: 'NO_PROMOTION_DELTA',
        reasons: ['NO_PROMOTION_DELTA'],
      };

    let report: PromotionReportRecord | null =
      options.reportEnvelope || options.reportId
        ? null
        : this.latestReport({ candidateRevision, baseRevision });
    let reportFailure: { reason: string; reasons: string[] } | null = null;

    const implicitReportMissing =
      !options.reportEnvelope && !options.reportId && !report;
    const { current, reason: currentReason } = implicitReportMissing
      ? { current: null, reason: 'REPORT_MISSING' }
      : await this.resolveState(
          candidateRevision,
          baseRevision,
          options.reportEnvelope?.report.reportId ??
            options.reportId ??
            report?.reportId ??
            null,
          options.reportEnvelope?.report,
        );
    if (!current) {
      reportFailure = {
        reason: currentReason ?? 'CURRENT_STATE_UNAVAILABLE',
        reasons: [currentReason ?? 'CURRENT_STATE_UNAVAILABLE'],
      };
    }

    if (options.reportEnvelope) {
      const blocker = this.reportApprovalBlocker(options.reportEnvelope.report);
      if (blocker) {
        reportFailure = { reason: blocker, reasons: [blocker] };
      } else if (!current) {
        // reportFailure already reflects the unavailable trusted state.
      } else {
        try {
          report = this.store.appendReport(options.reportEnvelope, {
            nowMs,
            current,
            expectedReportId: options.reportEnvelope.report.reportId,
            expectedReportDigest: promotionReportDigest(
              options.reportEnvelope.report,
            ),
          });
        } catch (error) {
          reportFailure = storeErrorReason(error);
        }
      }
    } else if (options.reportId) {
      report = this.store.getReport(options.reportId);
      if (!report)
        reportFailure = {
          reason: 'REPORT_UNKNOWN',
          reasons: ['REPORT_UNKNOWN'],
        };
    }

    let decision: PromotionDecision | null = null;
    let actor: PromotionActor | null = null;
    let verificationStatus: string | null = null;
    const reasons: string[] = [];

    if (report && !reportFailure) {
      const blocker = this.reportApprovalBlocker(report.report);
      if (blocker) reportFailure = { reason: blocker, reasons: [blocker] };
    }
    if (!report && !reportFailure)
      reportFailure = { reason: 'REPORT_MISSING', reasons: ['REPORT_MISSING'] };

    if (report && current && !reportFailure) {
      reasons.push(...this.recordCarryForwards(report, current, nowMs));
      try {
        decision = this.store.evaluatePromotion({
          reportId: report.reportId,
          nowMs,
          current,
        });
      } catch (error) {
        reasons.push(storeErrorReason(error).reason);
      }
      verificationStatus = decision?.reportStatus ?? null;
      if (decision) {
        if (decision.authorized && decision.actor) {
          const live = await this.liveApprovalRevalidation(decision);
          if (live.length > 0) {
            reasons.push(...live);
            decision = {
              ...decision,
              authorized: false,
              reason: live[0]!,
              reasons: uniqueReasons([...decision.reasons, ...live]),
            };
          } else {
            const verified = await this.actorPermission(
              decision.actor.numericId,
              decision.actor.login,
            );
            if (!verified.ok) {
              reasons.push(...verified.reasons);
              decision = {
                ...decision,
                authorized: false,
                reason: verified.reasons[0] ?? 'APPROVER_UNAUTHORIZED',
                reasons: uniqueReasons([
                  ...decision.reasons,
                  ...verified.reasons,
                ]),
              };
            } else {
              actor = verified.actor;
            }
          }
        } else if (decision.authorized) {
          reasons.push('APPROVER_MISSING');
          decision = {
            ...decision,
            authorized: false,
            reason: 'APPROVER_MISSING',
            reasons: uniqueReasons([...decision.reasons, 'APPROVER_MISSING']),
          };
        }
      }
    }

    const prerequisite = await this.evaluatePrerequisites(
      candidateRevision,
      baseRevision,
      report?.reportId ?? null,
    );
    reasons.push(...prerequisite.reasons);

    let gateStatus: PromotionGateStatus = 'failure';
    let gateReason: string;
    if (reportFailure) {
      gateReason = reportFailure.reason;
      reasons.unshift(...reportFailure.reasons);
    } else if (!decision) {
      gateReason = 'DECISION_UNAVAILABLE';
      reasons.push('DECISION_UNAVAILABLE');
    } else if (!decision.authorized) {
      gateReason = decision.reason;
      reasons.unshift(...decision.reasons);
    } else if (prerequisite.unavailable) {
      gateReason = prerequisite.unavailable;
    } else if (prerequisite.failed) {
      gateReason = 'PREREQUISITES_FAILED';
      reasons.push('PREREQUISITES_FAILED');
    } else if (prerequisite.pending) {
      gateStatus = 'in_progress';
      gateReason = 'PREREQUISITES_PENDING';
    } else {
      gateStatus = 'success';
      gateReason = 'AUTHORIZED';
    }

    const result: Omit<PromotionGateResult, 'dashboard' | 'check'> = {
      ok: gateStatus === 'success',
      reason: gateReason,
      reasons: uniqueReasons(reasons),
      nowMs,
      candidateRevision,
      baseRevision,
      report,
      verificationStatus,
      decision,
      actor,
      prerequisites: prerequisite.items,
      gateStatus,
      publicationSerialization: serialization,
    };

    return this.publishWithGuards(result, lease, serialization);
  }

  private downgradeEvaluation(
    evaluation: PromotionEvaluation,
    reason: string,
    extraReasons: readonly string[] = [],
    status: PromotionGateStatus = 'failure',
  ): PromotionEvaluation {
    return {
      ...evaluation,
      ok: false,
      gateStatus: status,
      reason,
      reasons: uniqueReasons([...evaluation.reasons, ...extraReasons, reason]),
    };
  }

  private renewLease(lease: PromotionTargetLease): boolean {
    if (!this.leaseHolderId) return false;
    try {
      this.store.renewTargetLease({
        target: this.target(),
        holderId: this.leaseHolderId,
        fencingToken: lease.fencingToken,
        leaseMs: PROMOTION_LEASE_TTL_MS,
        nowMs: this.now(),
      });
      return true;
    } catch {
      return false;
    }
  }

  private async guardBeforePublish(
    evaluation: PromotionEvaluation,
    lease: PromotionTargetLease,
  ): Promise<PromotionEvaluation | null> {
    if (!this.leaseHolderId) return null;
    let next = evaluation;
    if (!this.renewLease(lease)) return null;
    if (!next.candidateRevision) return next;

    let devRevision: string | null = null;
    try {
      devRevision = (
        await this.github.getBranchHead(PROMOTION_CANDIDATE_BRANCH)
      ).object.sha;
    } catch {
      return this.downgradeEvaluation(next, 'REFS_UNAVAILABLE_ON_REVALIDATION');
    }
    if (!REVISION.test(devRevision))
      return this.downgradeEvaluation(next, 'REFS_INVALID_ON_REVALIDATION');
    if (devRevision !== next.candidateRevision) {
      next = this.downgradeEvaluation(
        { ...next, candidateRevision: devRevision },
        'CANDIDATE_MOVED_DURING_EVALUATION',
      );
    }

    let baseRevision: string | null = null;
    try {
      baseRevision = (await this.github.getBranchHead(PROMOTION_BASE_BRANCH))
        .object.sha;
    } catch {
      return this.downgradeEvaluation(
        next,
        'BASE_REFS_UNAVAILABLE_ON_REVALIDATION',
      );
    }
    if (!REVISION.test(baseRevision))
      return this.downgradeEvaluation(next, 'REFS_INVALID_ON_REVALIDATION');
    if (baseRevision !== next.baseRevision) {
      next = this.downgradeEvaluation(
        { ...next, baseRevision },
        'BASE_MOVED_DURING_EVALUATION',
      );
    }

    if (next.gateStatus !== 'success') return next;

    if (!next.candidateRevision)
      return this.downgradeEvaluation(next, 'CANDIDATE_REVISION_UNAVAILABLE');
    if (!next.baseRevision)
      return this.downgradeEvaluation(next, 'BASE_REVISION_UNAVAILABLE');
    const candidate = next.candidateRevision;
    const base = next.baseRevision;
    const reportId = next.report?.reportId ?? null;
    const prerequisite = await this.evaluatePrerequisites(
      candidate,
      base,
      reportId,
    );
    if (prerequisite.unavailable)
      return this.downgradeEvaluation(next, prerequisite.unavailable);
    if (prerequisite.failed)
      return this.downgradeEvaluation(next, 'PREREQUISITES_FAILED');
    if (prerequisite.pending)
      return this.downgradeEvaluation(
        next,
        'PREREQUISITES_PENDING',
        [],
        'in_progress',
      );

    const state = await this.resolveState(candidate, base, reportId);
    if (!state.current)
      return this.downgradeEvaluation(
        next,
        state.reason ?? 'CURRENT_STATE_UNAVAILABLE',
      );
    if (!next.report) return this.downgradeEvaluation(next, 'REPORT_MISSING');
    const productionBlocker = this.reportApprovalBlocker(next.report.report);
    if (productionBlocker)
      return this.downgradeEvaluation(next, productionBlocker);
    const approvedReportId = next.report.reportId;
    let decision: PromotionDecision;
    try {
      decision = this.store.evaluatePromotion({
        reportId: approvedReportId,
        nowMs: this.now(),
        current: state.current,
      });
    } catch (error) {
      return this.downgradeEvaluation(next, storeErrorReason(error).reason);
    }
    if (!decision.authorized)
      return this.downgradeEvaluation(
        { ...next, decision, actor: null },
        decision.reason,
        decision.reasons,
      );
    if (!decision.actor)
      return this.downgradeEvaluation(
        { ...next, decision, actor: null },
        'APPROVER_MISSING',
      );
    const live = await this.liveApprovalRevalidation(decision);
    if (live.length > 0)
      return this.downgradeEvaluation(
        { ...next, decision, actor: null },
        live[0]!,
        live,
      );
    const verified = await this.actorPermission(
      decision.actor.numericId,
      decision.actor.login,
    );
    if (!verified.ok || !verified.actor)
      return this.downgradeEvaluation(
        { ...next, decision, actor: null },
        verified.reasons[0] ?? 'APPROVER_UNAUTHORIZED',
        verified.reasons,
      );
    next = { ...next, decision, actor: verified.actor };
    if (!this.renewLease(lease)) return null;
    return next;
  }

  private async publishWithGuards(
    evaluation: PromotionEvaluation,
    lease: PromotionTargetLease,
    serialization: PromotionPublicationSerialization,
  ): Promise<PromotionGateResult> {
    const writer = this.publicationWriter;
    if (!writer) {
      return {
        ...evaluation,
        ok: false,
        gateStatus: 'failure',
        reason: 'PUBLICATION_RACE_UNRESOLVED',
        reasons: uniqueReasons([
          ...evaluation.reasons,
          'PUBLICATION_RACE_UNRESOLVED',
          PROMOTION_EXTERNAL_PROTECTION_REQUIREMENT,
        ]),
        dashboard: null,
        check: null,
        publicationSerialization: 'unresolved',
      };
    }
    if (!evaluation.candidateRevision)
      return {
        ...evaluation,
        ok: false,
        gateStatus: 'failure',
        reason: 'CANDIDATE_REVISION_UNAVAILABLE',
        reasons: uniqueReasons([
          ...evaluation.reasons,
          'CANDIDATE_REVISION_UNAVAILABLE',
        ]),
        dashboard: null,
        check: null,
        publicationSerialization: serialization,
      };

    let dashboard: PromotionDashboardPublication | null = null;
    let check: PromotionGateCheckPublication | null = null;
    const publicationReasons: string[] = [];
    let published: PromotionEvaluation | null = null;
    let serializationFailed = false;
    try {
      published = await writer.serialize(async () => {
        const guarded = await this.guardBeforePublish(evaluation, lease);
        if (!guarded) return null;
        let effective = guarded;
        if (!this.renewLease(lease)) return null;
        try {
          dashboard = await this.publishDashboard(effective);
        } catch {
          publicationReasons.push('DASHBOARD_PUBLICATION_FAILED');
          effective = this.downgradeEvaluation(
            effective,
            'DASHBOARD_PUBLICATION_FAILED',
          );
        }
        if (!this.renewLease(lease)) return null;
        try {
          check = await this.publishCheck(effective);
        } catch {
          publicationReasons.push('CHECK_PUBLICATION_FAILED');
          effective = this.downgradeEvaluation(
            effective,
            'CHECK_PUBLICATION_FAILED',
          );
        }
        if (!this.renewLease(lease)) {
          // The success check may already be remote. The lease is gone, so do
          // not claim success: overwrite it with a failure best-effort and
          // null the publication if compensation cannot be observed.
          effective = this.downgradeEvaluation(effective, 'LEASE_LOST');
          try {
            check = await this.publishCheck(effective);
          } catch {
            check = null;
          }
        }
        return effective;
      });
    } catch {
      serializationFailed = true;
    }

    if (serializationFailed)
      return {
        ...evaluation,
        ok: false,
        gateStatus: 'failure',
        reason: 'PUBLICATION_SERIALIZATION_FAILED',
        reasons: uniqueReasons([
          ...evaluation.reasons,
          'PUBLICATION_SERIALIZATION_FAILED',
        ]),
        dashboard: null,
        check: null,
        publicationSerialization: 'enforced',
      };
    if (!published)
      return {
        ...evaluation,
        ok: false,
        gateStatus: 'failure',
        reason: 'LEASE_LOST',
        reasons: uniqueReasons([...evaluation.reasons, 'LEASE_LOST']),
        dashboard: null,
        check: null,
        publicationSerialization: 'enforced',
      };

    return {
      ...published,
      ok: published.gateStatus === 'success',
      reasons: uniqueReasons([...published.reasons, ...publicationReasons]),
      dashboard,
      check,
      publicationSerialization: 'enforced',
    };
  }

  private approvalIdForComment(commentId: number): string {
    return `ap-${sha256Hex(`${this.repository}\n${commentId}`)}`;
  }

  private revokeApprovalForComment(
    commentId: number,
    sender: GitHubActor,
    reason: string,
  ): { approvalId: string; revoked: boolean } | null {
    const approvalId = this.approvalIdForComment(commentId);
    const approval = this.store.getApproval(approvalId);
    if (!approval) return { approvalId, revoked: false };
    if (this.store.getRevocation(approvalId))
      return { approvalId, revoked: true };
    try {
      this.store.revokeApproval({
        revocationId: `rv-${sha256Hex(`${this.repository}\n${commentId}`)}`,
        approvalId,
        reason,
        revokedAtMs: this.now(),
        actor: {
          numericId: sender.id,
          login: sender.login,
          kind: 'user',
        },
      });
    } catch {
      return null;
    }
    return { approvalId, revoked: true };
  }

  private async dashboardPullRequest(): Promise<GitHubPullRequest | null> {
    const matches = await this.github.listPullRequests({
      state: 'open',
      head: PROMOTION_CANDIDATE_BRANCH,
      base: PROMOTION_BASE_BRANCH,
    });
    if (matches.length > 1)
      throw new Error('Multiple open promotion dashboard pull requests exist');
    return matches[0] ?? null;
  }

  /**
   * Find the recorded, authenticated merge-group delivery that names exactly
   * this stored synthetic report's candidate and base. A report field or a
   * caller-supplied queue ref is never itself evidence: only a delivery the
   * controller previously authenticated and recorded can select the queue ref
   * that the approval path then re-resolves against live GitHub state.
   */
  private syntheticApprovalDelivery(record: PromotionReportRecord): {
    delivery: PromotionEventDeliveryRecord | null;
    reason: string | null;
  } {
    const matches = this.store.listEventDeliveries().filter((delivery) => {
      const mergeGroup = delivery.mergeGroup;
      return (
        delivery.eventKind === 'merge_group' &&
        delivery.source === 'webhook' &&
        delivery.authentication.authenticated === true &&
        delivery.authentication.method === 'hmac' &&
        delivery.repository.toLowerCase() === this.repository.toLowerCase() &&
        isMergeGroupHeadRef(delivery.ref) &&
        delivery.resolvedRevision === record.candidateRevision &&
        mergeGroup !== undefined &&
        mergeGroup.baseRef === MERGE_GROUP_BASE_REF &&
        mergeGroup.baseSha === record.baseRevision
      );
    });
    if (matches.length === 0)
      return { delivery: null, reason: 'SYNTHETIC_DELIVERY_UNAVAILABLE' };
    const refs = new Set(matches.map((delivery) => delivery.ref));
    if (refs.size !== 1)
      return { delivery: null, reason: 'SYNTHETIC_DELIVERY_AMBIGUOUS' };
    return { delivery: matches[0]!, reason: null };
  }

  /**
   * Resolve trusted state for a stored synthetic report using only the queue
   * ref from a recorded authenticated delivery. The live main head, queue ref
   * head, sole canonical queued PR and two-parent group binding are rechecked
   * before and after state derivation; a moved ref or source fails closed.
   */
  private async resolveSyntheticApprovalState(
    record: PromotionReportRecord,
  ): Promise<{
    current: PromotionCurrentState | null;
    reason: string | null;
  }> {
    const match = this.syntheticApprovalDelivery(record);
    if (!match.delivery)
      return {
        current: null,
        reason: match.reason ?? 'SYNTHETIC_DELIVERY_UNAVAILABLE',
      };
    const delivery = match.delivery;
    const mergeGroup = delivery.mergeGroup;
    if (
      !mergeGroup ||
      delivery.resolvedRevision !== record.candidateRevision ||
      mergeGroup.baseSha !== record.baseRevision
    )
      return { current: null, reason: 'SYNTHETIC_DELIVERY_MISMATCH' };
    const candidateRevision = delivery.resolvedRevision;
    const baseRevision = mergeGroup.baseSha;

    let head: GitHubBranchRef;
    let baseHead: GitHubBranchRef;
    try {
      head = await this.github.getRef(delivery.ref);
      baseHead = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    } catch {
      return {
        current: null,
        reason: 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
      };
    }
    if (
      head.object.type !== 'commit' ||
      head.object.sha !== candidateRevision ||
      baseHead.object.type !== 'commit' ||
      !REVISION.test(baseHead.object.sha)
    )
      return { current: null, reason: 'MERGE_GROUP_STATE_CHANGED' };
    if (baseHead.object.sha !== baseRevision)
      return { current: null, reason: 'MERGE_GROUP_BASE_NOT_CURRENT' };

    const membership = await this.mergeGroupMembership({
      headSha: candidateRevision,
      baseSha: baseRevision,
    });
    if (membership.reason !== null || membership.sourceRevision === null)
      return {
        current: null,
        reason: membership.reason ?? 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
      };
    const queueContext: PromotionMergeGroupContext = {
      kind: 'merge-group',
      queueRef: delivery.ref,
      candidateRevision,
      baseRevision,
      sourceRevision: membership.sourceRevision,
    };
    const { current, reason } = await this.resolveState(
      candidateRevision,
      baseRevision,
      record.reportId,
      undefined,
      queueContext,
    );
    if (!current) return { current: null, reason };

    // State derivation can take time. Re-resolve the ref, base and membership
    // so a group that moved or left the queue during derivation is never
    // approved against a stale queue context.
    let settledHead: GitHubBranchRef;
    let settledBase: GitHubBranchRef;
    try {
      settledHead = await this.github.getRef(delivery.ref);
      settledBase = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    } catch {
      return { current: null, reason: 'QUEUE_STATE_CHANGED' };
    }
    if (
      settledHead.object.type !== 'commit' ||
      settledHead.object.sha !== candidateRevision
    )
      return { current: null, reason: 'QUEUE_REF_MOVED' };
    if (
      settledBase.object.type !== 'commit' ||
      settledBase.object.sha !== baseRevision
    )
      return { current: null, reason: 'QUEUE_BASE_MOVED' };
    const settled = await this.mergeGroupMembership({
      headSha: candidateRevision,
      baseSha: baseRevision,
    });
    if (settled.reason !== null || settled.sourceRevision === null)
      return {
        current: null,
        reason: settled.reason ?? 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
      };
    if (settled.sourceRevision !== membership.sourceRevision)
      return { current: null, reason: 'QUEUE_SOURCE_MOVED' };
    return { current, reason: null };
  }

  private async recordApproval(
    payload: Extract<
      ParsedWebhookDelivery,
      { event: 'issue_comment' }
    >['payload'],
    command: PromotionApprovalCommand,
  ): Promise<{
    approvalId: string | null;
    created: boolean;
    reason: string | null;
    synthetic?: boolean;
  }> {
    if (payload.comment.user.type !== 'User')
      return { approvalId: null, created: false, reason: 'APPROVER_NOT_HUMAN' };

    let dashboard: GitHubPullRequest | null;
    try {
      dashboard = await this.dashboardPullRequest();
    } catch (error) {
      return {
        approvalId: null,
        created: false,
        reason:
          error instanceof Error &&
          error.message.includes('Multiple open promotion')
            ? 'DASHBOARD_AMBIGUOUS'
            : 'DASHBOARD_UNAVAILABLE',
      };
    }
    if (!dashboard)
      return {
        approvalId: null,
        created: false,
        reason: 'DASHBOARD_MISSING',
      };
    if (payload.issue.number !== dashboard.number)
      return {
        approvalId: null,
        created: false,
        reason: 'NOT_DASHBOARD_PULL_REQUEST',
      };

    const record = this.store.getReport(command.reportId);
    if (!record)
      return { approvalId: null, created: false, reason: 'REPORT_UNKNOWN' };
    const productionBlocker = this.reportApprovalBlocker(record.report);
    if (productionBlocker)
      return {
        approvalId: null,
        created: false,
        reason: productionBlocker,
      };
    if (!sameTarget(record.target, this.target()))
      return { approvalId: null, created: false, reason: 'TARGET_MISMATCH' };
    if (record.reviewedRelevantInputFingerprint !== command.fingerprint)
      return {
        approvalId: null,
        created: false,
        reason: 'FINGERPRINT_MISMATCH',
      };

    const nowMs = this.now();
    let devRef: GitHubBranchRef;
    let mainRef: GitHubBranchRef;
    try {
      devRef = await this.github.getBranchHead(PROMOTION_CANDIDATE_BRANCH);
      mainRef = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    } catch {
      return { approvalId: null, created: false, reason: 'REFS_UNAVAILABLE' };
    }
    if (!REVISION.test(devRef.object.sha) || !REVISION.test(mainRef.object.sha))
      return { approvalId: null, created: false, reason: 'REFS_INVALID' };

    // A live dev report keeps the ordinary path. Anything else must be a
    // stored synthetic group report backed by a recorded authenticated
    // merge_group delivery and re-verified queue membership; report fields
    // alone never select a queue context.
    const liveReport =
      record.candidateRevision === devRef.object.sha &&
      record.baseRevision === mainRef.object.sha;
    const { current, reason: currentReason } = liveReport
      ? await this.resolveState(
          devRef.object.sha,
          mainRef.object.sha,
          record.reportId,
        )
      : await this.resolveSyntheticApprovalState(record);
    if (!current)
      return {
        approvalId: null,
        created: false,
        reason: currentReason ?? 'CURRENT_STATE_UNAVAILABLE',
      };

    const verified = this.store.evaluatePromotion({
      reportId: record.reportId,
      nowMs,
      current,
    });
    if (verified.reportStatus !== 'current') {
      return {
        approvalId: null,
        created: false,
        reason: verified.reason,
      };
    }

    const permission = await this.actorPermission(
      payload.comment.user.id,
      payload.comment.user.login,
    );
    if (!permission.ok || !permission.actor)
      return {
        approvalId: null,
        created: false,
        reason: permission.reasons[0] ?? 'APPROVER_UNAUTHORIZED',
      };

    const approvalId = this.approvalIdForComment(payload.comment.id);
    const commandDigest = sha256Hex(command.text);
    const existing = this.store.getApproval(approvalId);
    if (existing) {
      if (
        existing.reportId !== record.reportId ||
        existing.reportDigest !== record.reportDigest ||
        existing.sourceCommentId !== String(payload.comment.id) ||
        existing.commandDigest !== commandDigest
      )
        return {
          approvalId: null,
          created: false,
          reason: 'APPROVAL_CONFLICT',
        };
      return {
        approvalId,
        created: false,
        reason: null,
        ...(liveReport ? {} : { synthetic: true }),
      };
    }

    const input = {
      approvalId,
      reportId: record.reportId,
      reportDigest: record.reportDigest,
      reviewedRelevantInputFingerprint: record.reviewedRelevantInputFingerprint,
      actor: permission.actor,
      sourceCommentId: String(payload.comment.id),
      commandDigest,
      approvedAtMs: nowMs,
      expiresAtMs: null,
      attributionVersion: PROMOTION_ATTRIBUTION_VERSION,
    };
    try {
      this.store.appendApproval(input, {
        nowMs,
        current,
        expectedReportId: record.reportId,
        expectedReportDigest: record.reportDigest,
      });
    } catch (error) {
      return {
        approvalId: null,
        created: false,
        reason: storeErrorReason(error).reason,
      };
    }
    return {
      approvalId,
      created: true,
      reason: null,
      ...(liveReport ? {} : { synthetic: true }),
    };
  }

  /**
   * Verify the sole queued PR is the exact canonical dashboard at the live
   * `dev` head, and that the group head is the two-parent synthetic merge of
   * the live base and that same `dev` head. A queue entry alone only names a
   * PR, so the parent set — never ancestry — binds it to the group.
   *
   * Returns a failure reason unless every check holds. The commit SHA must
   * equal the exact resolved group head and the tree SHA must be a complete
   * object id. On success the live `dev` revision is returned so callers can
   * pin it in the synthetic current-state queue context.
   */
  private async mergeGroupMembership(group: {
    headSha: string;
    baseSha: string;
  }): Promise<MergeGroupMembership> {
    if (!this.github.getMergeQueueEntries || !this.github.getCommit)
      return {
        reason: 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
        sourceRevision: null,
      };
    try {
      const entries = await this.github.getMergeQueueEntries(
        PROMOTION_BASE_BRANCH,
      );
      const dashboard = await this.dashboardPullRequest();
      const dev = await this.github.getBranchHead(PROMOTION_CANDIDATE_BRANCH);
      const entry = entries[0];
      if (
        entries.length !== 1 ||
        !entry ||
        !dashboard ||
        entry.number !== dashboard.number ||
        entry.state !== 'OPEN' ||
        dashboard.state !== 'open' ||
        dashboard.merged ||
        entry.repository.toLowerCase() !== this.repository.toLowerCase() ||
        entry.headRepository.toLowerCase() !== this.repository.toLowerCase() ||
        entry.baseRepository.toLowerCase() !== this.repository.toLowerCase() ||
        dashboard.head.repository?.toLowerCase() !==
          this.repository.toLowerCase() ||
        dashboard.base.repository?.toLowerCase() !==
          this.repository.toLowerCase() ||
        entry.headRef !== PROMOTION_CANDIDATE_BRANCH ||
        entry.baseRef !== PROMOTION_BASE_BRANCH ||
        dashboard.head.ref !== PROMOTION_CANDIDATE_BRANCH ||
        dashboard.base.ref !== PROMOTION_BASE_BRANCH ||
        dev.object.type !== 'commit' ||
        !REVISION.test(dev.object.sha) ||
        entry.headSha !== dev.object.sha ||
        dashboard.head.sha !== dev.object.sha
      )
        return { reason: 'MERGE_GROUP_NOT_QUEUED', sourceRevision: null };
      const commit = await this.github.getCommit(group.headSha);
      const parents = new Set(commit.parents);
      if (
        commit.sha !== group.headSha ||
        !OBJECT_ID.test(commit.treeSha) ||
        commit.parents.length !== 2 ||
        parents.size !== 2 ||
        !parents.has(group.baseSha) ||
        !parents.has(dev.object.sha)
      )
        return {
          reason: 'MERGE_GROUP_SYNTHETIC_BINDING_INVALID',
          sourceRevision: null,
        };
      return { reason: null, sourceRevision: dev.object.sha };
    } catch {
      return {
        reason: 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
        sourceRevision: null,
      };
    }
  }

  private mergeGroupFailure(
    group: {
      headRef: string;
      headSha: string;
      baseRef: string;
      baseSha: string;
    },
    nowMs: number,
    reason: string,
    extraReasons: readonly string[] = [],
  ): PromotionEvaluation {
    return {
      ok: false,
      reason,
      reasons: uniqueReasons([...extraReasons, reason]),
      nowMs,
      candidateRevision: group.headSha,
      baseRevision: group.baseSha,
      report: null,
      verificationStatus: null,
      decision: null,
      actor: null,
      prerequisites: [],
      gateStatus: 'failure',
      publicationSerialization: this.publicationWriter
        ? 'enforced'
        : 'unresolved',
    };
  }

  /**
   * Evaluate a merge-group candidate end to end. Success requires the exact
   * live base, a verified sole canonical queued PR bound to the synthetic
   * two-parent group head, an exact stored report for that group candidate and
   * base, exact current state, a real-approval production report, a live human
   * maintainer approval/comment and passing prerequisites. No `dev` report,
   * approval or build is ever reused.
   */
  private async evaluateMergeGroupCandidate(
    group: {
      headRef: string;
      headSha: string;
      baseRef: string;
      baseSha: string;
    },
    nowMs: number,
  ): Promise<PromotionEvaluation> {
    const fail = (
      reason: string,
      extraReasons: readonly string[] = [],
    ): PromotionEvaluation =>
      this.mergeGroupFailure(group, nowMs, reason, extraReasons);

    let baseHead: GitHubBranchRef;
    try {
      baseHead = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
    } catch {
      return fail('MERGE_GROUP_STATE_UNAVAILABLE');
    }
    if (
      baseHead.object.type !== 'commit' ||
      !REVISION.test(baseHead.object.sha)
    )
      return fail('MERGE_GROUP_BASE_INVALID');
    if (baseHead.object.sha !== group.baseSha)
      return fail('MERGE_GROUP_BASE_NOT_CURRENT');

    try {
      const candidateOnBase = await this.github.compareCommits(
        group.baseSha,
        group.headSha,
      );
      if (candidateOnBase.status !== 'ahead')
        return fail('MERGE_GROUP_CANDIDATE_NOT_DESCENDANT');
    } catch {
      return fail('MERGE_GROUP_STATE_UNAVAILABLE');
    }

    const membership = await this.mergeGroupMembership(group);
    if (membership.reason !== null || membership.sourceRevision === null)
      return fail(membership.reason ?? 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE');

    // Only a report for this exact synthetic candidate/base and configured
    // target may authorize the group; a `dev` report is never reused.
    const reports = this.store
      .listReports()
      .filter(
        (record) =>
          sameTarget(record.target, this.target()) &&
          record.candidateRevision === group.headSha &&
          record.baseRevision === group.baseSha,
      );
    if (reports.length === 0)
      return fail('MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE');
    if (reports.length > 1) return fail('MERGE_GROUP_REPORT_AMBIGUOUS');
    const report = reports[0]!;
    if (this.reportApprovalBlocker(report.report))
      return fail('NON_PRODUCTION_REPORT');

    // Exact state for the synthetic candidate and main base, derived from the
    // verified queue ref with the pinned dev source. A resolver that cannot
    // derive inputs or build artifacts for this exact group commit fails
    // closed instead of authorizing from the report alone.
    const queueContext: PromotionMergeGroupContext = {
      kind: 'merge-group',
      queueRef: group.headRef,
      candidateRevision: group.headSha,
      baseRevision: group.baseSha,
      sourceRevision: membership.sourceRevision,
    };
    const { current, reason: currentReason } = await this.resolveState(
      group.headSha,
      group.baseSha,
      report.reportId,
      undefined,
      queueContext,
    );
    if (!current) return fail(currentReason ?? 'CURRENT_STATE_UNAVAILABLE');

    let decision: PromotionDecision;
    try {
      decision = this.store.evaluatePromotion({
        reportId: report.reportId,
        nowMs,
        current,
      });
    } catch (error) {
      return fail(storeErrorReason(error).reason);
    }
    const withDecision = (
      reason: string,
      reasons: readonly string[],
    ): PromotionEvaluation => ({
      ...fail(reason, reasons),
      report,
      verificationStatus: decision.reportStatus,
      decision,
      // A refused gate is never rendered as approved, even when the stored
      // decision still names an actor.
      actor: null,
    });
    if (!decision.authorized)
      return withDecision(decision.reason, decision.reasons);
    if (!decision.actor)
      return withDecision('APPROVER_MISSING', ['APPROVER_MISSING']);

    const live = await this.liveApprovalRevalidation(decision);
    if (live.length > 0) return withDecision(live[0]!, live);
    const verified = await this.actorPermission(
      decision.actor.numericId,
      decision.actor.login,
    );
    if (!verified.ok || !verified.actor)
      return withDecision(
        verified.reasons[0] ?? 'APPROVER_UNAUTHORIZED',
        verified.reasons,
      );

    const prerequisite = await this.evaluatePrerequisites(
      group.headSha,
      group.baseSha,
      report.reportId,
    );
    if (prerequisite.unavailable)
      return withDecision(prerequisite.unavailable, prerequisite.reasons);
    if (prerequisite.failed)
      return withDecision('PREREQUISITES_FAILED', prerequisite.reasons);

    const base: PromotionEvaluation = {
      ...this.mergeGroupFailure(group, nowMs, 'AUTHORIZED'),
      report,
      verificationStatus: decision.reportStatus,
      decision,
      actor: verified.actor,
      prerequisites: prerequisite.items,
    };
    if (prerequisite.pending)
      return this.downgradeEvaluation(
        base,
        'PREREQUISITES_PENDING',
        prerequisite.reasons,
        'in_progress',
      );
    return {
      ...base,
      ok: true,
      gateStatus: 'success',
      reason: 'AUTHORIZED',
      reasons: [],
    };
  }

  /**
   * Publish a merge-group gate check on the independently resolved group head
   * only. A success is re-evaluated from scratch under the serialized writer
   * immediately before the write; refs, membership, approval and lease are
   * then rechecked. Any movement, revocation or outage downgrades to failure.
   * A lease lost after a success write is overwritten with a failure
   * best-effort; this claims no atomicity.
   */
  private async publishMergeGroupResult(
    group: {
      headRef: string;
      headSha: string;
      baseRef: string;
      baseSha: string;
    },
    nowMs: number,
    evaluation: PromotionEvaluation,
  ): Promise<PromotionGateResult> {
    const serialization: PromotionPublicationSerialization = this
      .publicationWriter
      ? 'enforced'
      : 'unresolved';
    if (!this.leaseHolderId || !this.publicationWriter) {
      const refused = this.downgradeEvaluation(
        evaluation,
        'PUBLICATION_RACE_UNRESOLVED',
      );
      return {
        ...refused,
        dashboard: null,
        check: null,
        publicationSerialization: 'unresolved',
      };
    }
    let lease: PromotionTargetLease;
    try {
      lease = this.store.acquireTargetLease({
        target: this.target(),
        holderId: this.leaseHolderId,
        leaseMs: PROMOTION_LEASE_TTL_MS,
        nowMs,
      });
    } catch {
      const refused = this.downgradeEvaluation(evaluation, 'LEASE_UNAVAILABLE');
      return {
        ...refused,
        dashboard: null,
        check: null,
        publicationSerialization: serialization,
      };
    }
    let published: {
      evaluation: PromotionEvaluation;
      check: PromotionGateCheckPublication | null;
    } | null = null;
    let serializationFailed = false;
    try {
      published = await this.publicationWriter.serialize(async () => {
        if (!this.renewLease(lease)) return null;
        let effective = evaluation;
        if (evaluation.gateStatus === 'success') {
          // A success must survive a complete fresh evaluation under the
          // serialized writer, including report state and live approval.
          const fresh = await this.evaluateMergeGroupCandidate(
            group,
            this.now(),
          );
          effective =
            fresh.gateStatus === 'success'
              ? fresh
              : this.downgradeEvaluation(fresh, fresh.reason, fresh.reasons);
        } else {
          const membership = await this.mergeGroupMembership(group);
          if (membership.reason === 'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE') {
            effective = this.downgradeEvaluation(
              effective,
              'MERGE_GROUP_REVALIDATION_UNAVAILABLE',
            );
          } else if (membership.reason !== null) {
            effective = this.downgradeEvaluation(effective, membership.reason);
          }
        }
        try {
          const base = await this.github.getBranchHead(PROMOTION_BASE_BRANCH);
          const head = await this.github.getRef(group.headRef);
          if (
            base.object.type !== 'commit' ||
            base.object.sha !== group.baseSha
          ) {
            effective = this.downgradeEvaluation(
              effective,
              'MERGE_GROUP_BASE_NOT_CURRENT',
            );
          }
          if (
            head.object.type !== 'commit' ||
            head.object.sha !== group.headSha
          ) {
            effective = this.downgradeEvaluation(
              effective,
              'MERGE_GROUP_STATE_CHANGED',
            );
          }
        } catch {
          effective = this.downgradeEvaluation(
            effective,
            'MERGE_GROUP_REVALIDATION_UNAVAILABLE',
          );
        }
        if (!this.renewLease(lease))
          effective = this.downgradeEvaluation(effective, 'LEASE_LOST');
        let check: PromotionGateCheckPublication | null = null;
        try {
          check = await this.publishCheck(
            effective,
            group.headRef,
            PROMOTION_BASE_BRANCH,
          );
        } catch {
          effective = this.downgradeEvaluation(
            effective,
            'CHECK_PUBLICATION_FAILED',
          );
        }
        if (!this.renewLease(lease)) {
          // The success check may already be remote. The lease is gone, so do
          // not claim success: overwrite it with a failure best-effort.
          effective = this.downgradeEvaluation(effective, 'LEASE_LOST');
          try {
            check = await this.publishCheck(
              effective,
              group.headRef,
              PROMOTION_BASE_BRANCH,
            );
          } catch {
            check = null;
          }
        }
        return { evaluation: effective, check };
      });
    } catch {
      serializationFailed = true;
    } finally {
      try {
        this.store.releaseTargetLease({
          target: this.target(),
          holderId: this.leaseHolderId,
          fencingToken: lease.fencingToken,
          nowMs: this.now(),
        });
      } catch {
        // A stale token must never delete a successor's lease.
      }
    }
    if (serializationFailed)
      return {
        ...evaluation,
        ok: false,
        gateStatus: 'failure',
        reason: 'PUBLICATION_SERIALIZATION_FAILED',
        reasons: uniqueReasons([
          ...evaluation.reasons,
          'PUBLICATION_SERIALIZATION_FAILED',
        ]),
        dashboard: null,
        check: null,
        publicationSerialization: 'enforced',
      };
    if (!published)
      return {
        ...evaluation,
        ok: false,
        gateStatus: 'failure',
        reason: 'LEASE_LOST',
        reasons: uniqueReasons([...evaluation.reasons, 'LEASE_LOST']),
        dashboard: null,
        check: null,
        publicationSerialization: 'enforced',
      };
    return {
      ...published.evaluation,
      ok: published.evaluation.gateStatus === 'success',
      dashboard: null,
      check: published.check,
      publicationSerialization: 'enforced',
    };
  }

  private async handleMergeGroup(
    delivery: Extract<ParsedWebhookDelivery, { event: 'merge_group' }>,
    rawBody: string | Uint8Array | ArrayBuffer,
  ): Promise<PromotionWebhookResult> {
    const payload = delivery.payload;
    const group = payload.mergeGroup;
    if (payload.action !== 'checks_requested')
      return {
        status: 'ignored',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: 'UNSUPPORTED_MERGE_GROUP_ACTION',
        approval: null,
        gate: null,
      };
    if (
      group.baseRef !== MERGE_GROUP_BASE_REF ||
      !isMergeGroupHeadRef(group.headRef) ||
      !REVISION.test(group.headSha) ||
      !REVISION.test(group.baseSha) ||
      group.headSha === group.baseSha
    )
      return {
        status: 'rejected',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: 'WEBHOOK_MERGE_GROUP_IDENTITY_INVALID',
        approval: null,
        gate: null,
      };

    // The signed payload is not trusted for SHAs. Resolve the ephemeral queue
    // ref independently and require the exact head before any store or check
    // write. A moved ref means this event no longer describes the live group.
    let head: GitHubBranchRef;
    try {
      head = await this.github.getRef(group.headRef);
    } catch {
      return {
        status: 'rejected',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: 'MERGE_GROUP_REF_UNAVAILABLE',
        approval: null,
        gate: null,
      };
    }
    if (head.object.type !== 'commit' || head.object.sha !== group.headSha)
      return {
        status: 'rejected',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: 'WEBHOOK_MERGE_GROUP_REF_MOVED',
        approval: null,
        gate: null,
      };

    const nowMs = this.now();
    const payloadDigest = sha256Hex(rawBodyBuffer(rawBody));
    let recorded;
    try {
      recorded = this.store.recordEventDelivery({
        deliveryId: delivery.deliveryId,
        source: 'webhook',
        eventKind: 'merge_group',
        repository: this.repository,
        ref: group.headRef,
        resolvedRevision: group.headSha,
        payloadDigest,
        coalescingKey: sha256Hex(
          [
            this.repository,
            group.headRef,
            group.baseRef,
            group.baseSha,
            group.headSha,
          ].join('\n'),
        ),
        mergeGroup: { baseRef: group.baseRef, baseSha: group.baseSha },
        authentication: {
          authenticated: true,
          method: 'hmac',
          evidenceDigest: payloadDigest,
        },
        receivedAtMs: nowMs,
      });
    } catch (error) {
      return {
        status: 'rejected',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: storeErrorReason(error).reason,
        approval: null,
        gate: null,
      };
    }

    // Recompute the whole decision from live state. Membership and parent
    // binding are necessary but not sufficient: an exact synthetic report and
    // a live human approval for the group commit are still required.
    let evaluation: PromotionEvaluation;
    try {
      evaluation = await this.evaluateMergeGroupCandidate(group, nowMs);
    } catch {
      evaluation = this.mergeGroupFailure(
        group,
        nowMs,
        'MERGE_GROUP_STATE_UNAVAILABLE',
      );
    }
    const gate = await this.publishMergeGroupResult(group, nowMs, evaluation);
    return {
      status: recorded.recorded ? 'processed' : 'duplicate',
      deliveryId: delivery.deliveryId,
      event: delivery.event,
      reason: recorded.recorded
        ? null
        : (recorded.deduplicatedBy ?? 'DELIVERY_REPLAY'),
      approval: null,
      gate,
    };
  }

  /**
   * Verify and dispatch one signed GitHub webhook. Duplicate deliveries are
   * recorded separately and never republish checks or comments.
   */
  async handleWebhook(
    request: PromotionWebhookRequest,
  ): Promise<PromotionWebhookResult> {
    let delivery: ParsedWebhookDelivery;
    try {
      delivery = parseWebhookDelivery({
        secret: this.webhookSecret,
        headers: request.headers,
        rawBody: request.rawBody,
        repository: this.repository,
      });
    } catch (error) {
      return {
        status: 'rejected',
        deliveryId: null,
        event: null,
        reason: webhookErrorReason(error),
        approval: null,
        gate: null,
      };
    }

    if (delivery.event === 'push') {
      if (delivery.payload.ref === `refs/heads/${PROMOTION_BASE_BRANCH}`) {
        const gate = await this.reconcile();
        return {
          status: 'processed',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'BASE_REF_CHANGED',
          approval: null,
          gate,
        };
      }
      if (delivery.payload.ref !== 'refs/heads/dev' || delivery.payload.deleted)
        return {
          status: 'ignored',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'UNTRUSTED_PUSH_REF',
          approval: null,
          gate: null,
        };
      let resolvedRevision: string;
      try {
        const head = await this.github.getBranchHead(
          PROMOTION_CANDIDATE_BRANCH,
        );
        resolvedRevision = head.object.sha;
      } catch {
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'REFS_UNAVAILABLE',
          approval: null,
          gate: null,
        };
      }
      if (!REVISION.test(resolvedRevision))
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'REFS_INVALID',
          approval: null,
          gate: null,
        };
      const payloadDigest = sha256Hex(rawBodyBuffer(request.rawBody));
      // Replays are authenticated by the same delivery bytes even when `dev`
      // has since moved. Reusing the existing record instead of attempting a
      // conflicting insert keeps the replay able to reconcile the new head.
      const existing = this.store.getEventDelivery(delivery.deliveryId);
      let recordedNow = false;
      let deduplicatedBy: string | null = null;
      let headMoved = false;
      if (existing) {
        if (
          existing.source !== 'webhook' ||
          existing.eventKind !== 'push' ||
          existing.ref !== delivery.payload.ref ||
          existing.repository.toLowerCase() !== this.repository.toLowerCase() ||
          existing.payloadDigest !== payloadDigest
        )
          return {
            status: 'rejected',
            deliveryId: delivery.deliveryId,
            event: delivery.event,
            reason: 'DELIVERY_CONFLICT',
            approval: null,
            gate: null,
          };
        deduplicatedBy = 'delivery-id';
        headMoved = existing.resolvedRevision !== resolvedRevision;
      } else {
        try {
          const recorded = this.store.recordEventDelivery({
            deliveryId: delivery.deliveryId,
            source: 'webhook',
            eventKind: 'push',
            repository: this.repository,
            ref: delivery.payload.ref,
            resolvedRevision,
            payloadDigest,
            coalescingKey: sha256Hex(
              `${this.repository}\n${delivery.payload.ref}\n${resolvedRevision}`,
            ),
            authentication: {
              authenticated: true,
              method: 'hmac',
              evidenceDigest: payloadDigest,
            },
            receivedAtMs: this.now(),
          });
          recordedNow = recorded.recorded;
          deduplicatedBy = recorded.deduplicatedBy;
        } catch (error) {
          return {
            status: 'rejected',
            deliveryId: delivery.deliveryId,
            event: delivery.event,
            reason: storeErrorReason(error).reason,
            approval: null,
            gate: null,
          };
        }
      }
      // A recorded delivery is not proof that publication completed. Always
      // reconcile so a failed publication is retried on replay, including a
      // replay whose current candidate head has moved past the stored one.
      const gate = await this.reconcile();
      return {
        status: recordedNow ? 'processed' : 'duplicate',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: recordedNow
          ? null
          : headMoved
            ? 'DELIVERY_HEAD_MOVED'
            : (deduplicatedBy ?? 'DELIVERY_REPLAY'),
        approval: null,
        gate,
      };
    }

    if (delivery.event === 'merge_group')
      return this.handleMergeGroup(delivery, request.rawBody);

    if (delivery.event === 'issue_comment') {
      if (!delivery.payload.issue.pullRequest)
        return {
          status: 'ignored',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'UNAPPROVAL_COMMENT_EVENT',
          approval: null,
          gate: null,
        };
      const action = delivery.payload.action;
      if (action !== 'created' && action !== 'edited' && action !== 'deleted')
        return {
          status: 'ignored',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'UNAPPROVAL_COMMENT_EVENT',
          approval: null,
          gate: null,
        };
      const comment = delivery.payload.comment;
      const approvalId = this.approvalIdForComment(comment.id);
      const existing = this.store.getApproval(approvalId);
      // Even an untrusted editor can change or delete an existing comment.
      // Re-read live state without treating that editor as an approver.
      const reconcileExisting = () =>
        action !== 'created' && existing ? this.reconcile() : null;
      const sender = delivery.payload.sender;
      if (!sender)
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'WEBHOOK_SENDER_MISSING',
          approval: null,
          gate: await reconcileExisting(),
        };
      if (sender.type !== 'User')
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'WEBHOOK_SENDER_NOT_HUMAN',
          approval: null,
          gate: await reconcileExisting(),
        };
      if (action === 'edited' && sender.id !== comment.user.id)
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'ALTERNATE_COMMENT_EDITOR',
          approval: null,
          gate: await reconcileExisting(),
        };

      if (action !== 'created') {
        if (!existing)
          return {
            status: 'ignored',
            deliveryId: delivery.deliveryId,
            event: delivery.event,
            reason: 'NO_APPROVAL_TO_REVOKE',
            approval: null,
            gate: null,
          };
        const command = parsePromotionApprovalCommand(comment.body.trim());
        let revocationReason: string | null = null;
        if (action === 'deleted') revocationReason = 'APPROVAL_COMMENT_DELETED';
        else if (!command) revocationReason = 'APPROVAL_COMMAND_WITHDRAWN';
        else if (
          command.reportId !== existing.reportId ||
          sha256Hex(command.text) !== existing.commandDigest ||
          command.fingerprint !== existing.reviewedRelevantInputFingerprint
        )
          revocationReason = 'APPROVAL_COMMAND_CHANGED';
        if (!revocationReason) {
          const gate = await this.reconcile({
            reportId: existing.reportId,
          });
          return {
            status: 'processed',
            deliveryId: delivery.deliveryId,
            event: delivery.event,
            reason: null,
            approval: { approvalId, created: false },
            gate,
          };
        }
        const revoked = this.revokeApprovalForComment(
          comment.id,
          sender,
          revocationReason,
        );
        if (revoked === null)
          return {
            status: 'rejected',
            deliveryId: delivery.deliveryId,
            event: delivery.event,
            reason: 'REVOCATION_FAILED',
            approval: null,
            gate: null,
          };
        const gate = await this.reconcile({
          reportId: existing.reportId,
        });
        return {
          status: 'processed',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: revocationReason,
          approval: { approvalId, created: false },
          gate,
        };
      }

      if (sender.id !== comment.user.id)
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'COMMENT_SENDER_MISMATCH',
          approval: null,
          gate: null,
        };

      const body = comment.body.trim();
      const command = parsePromotionApprovalCommand(body);
      if (!command) {
        if (body.startsWith(PROMOTION_APPROVAL_COMMAND_PREFIX))
          return {
            status: 'rejected',
            deliveryId: delivery.deliveryId,
            event: delivery.event,
            reason: 'INVALID_APPROVAL_COMMAND',
            approval: null,
            gate: null,
          };
        return {
          status: 'ignored',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'NOT_AN_APPROVAL_COMMAND',
          approval: null,
          gate: null,
        };
      }
      const approval = await this.recordApproval(delivery.payload, command);
      if (!approval.approvalId)
        return {
          status: 'rejected',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: approval.reason ?? 'APPROVAL_REJECTED',
          approval: null,
          gate: null,
        };
      const gate = approval.synthetic
        ? null
        : await this.reconcile({ reportId: command.reportId });
      return {
        status: 'processed',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: null,
        approval: {
          approvalId: approval.approvalId,
          created: approval.created,
        },
        gate,
      };
    }

    if (delivery.event === 'pull_request') {
      if (
        delivery.payload.pullRequest.head.ref !== PROMOTION_CANDIDATE_BRANCH ||
        delivery.payload.pullRequest.base.ref !== PROMOTION_BASE_BRANCH
      )
        return {
          status: 'ignored',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'NOT_CANONICAL_DASHBOARD_EVENT',
          approval: null,
          gate: null,
        };
      if (!Object.hasOwn(PULL_REQUEST_ACTIONS, delivery.payload.action))
        return {
          status: 'ignored',
          deliveryId: delivery.deliveryId,
          event: delivery.event,
          reason: 'UNSUPPORTED_PULL_REQUEST_ACTION',
          approval: null,
          gate: null,
        };
      const gate = await this.reconcile();
      return {
        status: 'processed',
        deliveryId: delivery.deliveryId,
        event: delivery.event,
        reason: null,
        approval: null,
        gate,
      };
    }

    return {
      status: 'ignored',
      deliveryId: delivery.deliveryId,
      event: delivery.event,
      reason: 'UNSUPPORTED_EVENT',
      approval: null,
      gate: null,
    };
  }
}
