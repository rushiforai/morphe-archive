import { createHash } from 'node:crypto';
import {
  PROMOTION_BASE_BRANCH,
  PROMOTION_CANDIDATE_BRANCH,
  WebhookVerificationError,
  parseWebhookDelivery,
} from './promotion-github';
import type {
  GitHubCommitInfo,
  GitHubRef,
  HeaderSource,
} from './promotion-github';
import type {
  PromotionAcquireLeaseInput,
  PromotionEventAuthenticationMethod,
  PromotionEventDeliveryInput,
  PromotionEventDeliveryRecord,
  PromotionEventDeliveryResult,
  PromotionEventKind,
  PromotionEventSource,
  PromotionReleaseLeaseInput,
  PromotionTarget,
  PromotionTargetLease,
} from '../../tools/insights-review/src/promotion-store';

/**
 * Authenticated event/recovery detection for the `dev` -> `main` promotion
 * gate (plans 07 and 12).
 *
 * This module is the scheduler-side adapter between authenticated inputs and
 * the durable promotion ledger. It owns:
 *
 *   * GitHub push verification through `parseWebhookDelivery` (HMAC over the
 *     exact raw body, delivery ID, configured repository and event name),
 *   * independent resolution of the current `dev` and `main` heads through an
 *     injected GitHub client; the event payload's `after` SHA is ignored,
 *   * durable replay records and completion lookups through the promotion
 *     store,
 *   * a single-flight queue that coalesces a burst to the newest pending
 *     detection and records the superseded pending detections,
 *   * explicit operator and hourly recovery entry points that never hold a
 *     provider credential and never perform inference.
 *
 * Delivery records are receipt evidence, not completion. For ordinary events,
 * a durably completed delivery or a current, unexpired report for the exact
 * candidate/base suppresses replay. Recovery still enqueues reconciliation:
 * neither a report nor delivery completion proves that publication occurred.
 * A crash between recording and enqueue therefore cannot suppress recovery.
 *
 * Concurrent dispatchers are serialized by the promotion store's durable
 * per-target lease (`acquireTargetLease` / `releaseTargetLease`) with a
 * monotonic fencing token. The lease is held only across the enqueue handoff
 * and released immediately afterwards; the downstream writer acquires its own
 * lease for the fenced write and completion. A stale holder's release or
 * completion fails `STALE_LEASE`; an expired lease is recoverable with a new
 * token. There is no in-process mutex fallback.
 *
 * The scheduler never executes provider work itself. It calls exactly one
 * typed enqueue callback with a frozen detection target and the frozen dispatch
 * lease. Pull-request, fork and comment events
 * are never detection authority: only a verified push to the configured
 * repository's `refs/heads/dev`, an explicit operator invocation, or the
 * recovery sweep can enqueue work.
 */

export const PROMOTION_DETECTION_DETECTOR_VERSION = '1';
export const PROMOTION_DETECTION_DEFAULT_CHANNEL = 'stable';
export const PROMOTION_CANDIDATE_REF = `refs/heads/${PROMOTION_CANDIDATE_BRANCH}`;
export const PROMOTION_BASE_REF = `refs/heads/${PROMOTION_BASE_BRANCH}`;

const DELIVERY_ID = /^[A-Za-z0-9][A-Za-z0-9._:-]{0,127}$/;
const REPOSITORY =
  /^[A-Za-z0-9][A-Za-z0-9_.-]{0,99}\/[A-Za-z0-9][A-Za-z0-9_.-]{0,99}$/;
const DETECTOR_VERSION = /^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$/;
const CHANNEL = /^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$/;
const OPERATOR = /^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$/;
const HOLDER = /^[A-Za-z0-9][A-Za-z0-9._:-]{0,199}$/;
const COALESCE_PREFIX = 'd';
const DEFAULT_LEASE_TTL_MS = 60_000;
const MAX_LEASE_TTL_MS = 3_600_000;

export type PromotionDetectionErrorCode =
  | 'invalid-configuration'
  | 'invalid-delivery'
  | 'invalid-operator'
  | 'untrusted-ref'
  | 'deleted-ref'
  | 'head-not-a-commit'
  | 'head-resolution-failed'
  | 'candidate-head-unresolved'
  | 'delivery-conflict'
  | 'enqueue-failed'
  | 'lease-failed';

export class PromotionDetectionError extends Error {
  readonly code: PromotionDetectionErrorCode;

  constructor(
    code: PromotionDetectionErrorCode,
    message: string,
    options: { cause?: unknown } = {},
  ) {
    super(message);
    this.name = 'PromotionDetectionError';
    this.code = code;
    if (options.cause !== undefined) this.cause = options.cause;
  }
}

// ============================================================================
// Injected boundaries
// ============================================================================

/** The subset of `GitHubPromotionClient` detection needs. */
export interface PromotionDetectionGitHub {
  readonly repository: string;
  getBranchHead(branch: string): Promise<GitHubRef>;
  getCommit(sha: string): Promise<GitHubCommitInfo>;
}

/**
 * The durable completion record detection needs from a promotion report.
 * `PromotionReportRecord` structurally satisfies this shape.
 */
export interface PromotionDetectionReportSummary {
  readonly target: {
    readonly repository: string;
    readonly candidateBranch: string;
    readonly baseBranch: string;
    readonly channel: string;
  };
  readonly candidateRevision: string;
  readonly baseRevision: string;
  readonly status: string;
  readonly createdAtMs: number;
  readonly expiresAtMs: number;
}

/**
 * The durable delivery, completion and target-lease operations detection
 * needs from `PromotionStore`. The concrete store implements all of them.
 */
export interface PromotionDetectionStore {
  getEventDelivery(deliveryId: string): PromotionEventDeliveryRecord | null;
  recordEventDelivery(
    input: PromotionEventDeliveryInput,
  ): PromotionEventDeliveryResult;
  listEventDeliveries(): PromotionEventDeliveryRecord[];
  listReports(): readonly PromotionDetectionReportSummary[];
  isEventDeliveryCompleted(deliveryId: string): boolean;
  getTargetLease(target: PromotionTarget): PromotionTargetLease | null;
  acquireTargetLease(input: PromotionAcquireLeaseInput): PromotionTargetLease;
  releaseTargetLease(input: PromotionReleaseLeaseInput): boolean;
}

/**
 * Typed dispatch boundary. The scheduler holds the target lease across this
 * callback and releases it immediately afterwards; the callback must not
 * retain the lease. The downstream writer acquires its own target lease,
 * renews it while it runs, and completes the delivery with that holder/fencing
 * token before committing; `STALE_LEASE` means its work lost the fence and must
 * be discarded. The scheduler never inspects, executes or supplies credentials
 * to the downstream work.
 *
 * Handoff limitation: the scheduler holds the target lease only across this
 * callback and releases it when the callback returns. A callback must only
 * schedule work; it must not synchronously run a component that tries to
 * acquire the same target lease. If release fails, the outcome reports
 * `leaseReleaseError` and the lease remains held until expiry; dispatch success
 * is never silently converted into completion.
 */
export type PromotionDetectionEnqueue = (
  target: PromotionDetectionTarget,
  lease: PromotionTargetLease,
) => void | Promise<void>;

export interface PromotionDetectionConfig {
  /** The single configured repository, `owner/name`. */
  repository: string;
  /** GitHub webhook secret used to verify `X-Hub-Signature-256`. */
  webhookSecret: string;
  github: PromotionDetectionGitHub;
  store: PromotionDetectionStore;
  /** Stable lease holder identity for this scheduler process. */
  holderId: string;
  enqueue: PromotionDetectionEnqueue;
  /** Stable detector version bound into every detection key. */
  detectorVersion?: string;
  /** Promotion channel bound into the target identity; default `stable`. */
  channel?: string;
  /** Durable target lease lifetime; default 60s. */
  leaseTtlMs?: number;
  /** Injected clock; defaults to `Date.now`. */
  now?: () => number;
}

// ============================================================================
// Outcomes
// ============================================================================

export interface PromotionDetectionTarget {
  readonly repository: string;
  readonly ref: typeof PROMOTION_CANDIDATE_REF;
  readonly baseRef: typeof PROMOTION_BASE_REF;
  /** Independently resolved current `dev` head, never the payload SHA. */
  readonly resolvedRevision: string;
  /** Independently resolved current `main` head. */
  readonly baseRevision: string;
  readonly channel: string;
  readonly detectionKey: string;
  readonly detectorVersion: string;
  readonly deliveryId: string;
}

export type PromotionSupersededReason = 'newer-detection' | 'stale-head';

export interface PromotionSupersededDetection {
  readonly repository: string;
  readonly ref: string;
  readonly resolvedRevision: string;
  readonly baseRevision: string;
  readonly channel: string;
  readonly detectionKey: string;
  readonly deliveryId: string;
  readonly reason: PromotionSupersededReason;
  readonly supersededAtMs: number;
}

export type PromotionDetectionStatus =
  'dispatched' | 'deferred' | 'duplicate' | 'superseded';

export interface PromotionDetectionOutcome {
  readonly status: PromotionDetectionStatus;
  /**
   * True only when the store records durable completion for the authenticated
   * work key or a current, unexpired report exists for the exact resolved
   * candidate and base. A dispatched or deferred outcome is never completion.
   */
  readonly completed: boolean;
  readonly repository: string;
  readonly ref: string;
  readonly baseRef: string;
  readonly deliveryId: string;
  readonly detectionKey: string;
  readonly resolvedRevision: string;
  readonly baseRevision: string;
  readonly channel: string;
  readonly detectorVersion: string;
  readonly delivery: PromotionEventDeliveryResult;
  readonly lease: PromotionTargetLease | null;
  /** Set when the dispatch lease could not be released; the lease then
   * remains held until expiry and the next dispatch is deferred. */
  readonly leaseReleaseError: string | null;
  readonly reason: string;
  readonly superseded: readonly PromotionSupersededDetection[];
}

export interface PromotionPushRequest {
  readonly headers: HeaderSource;
  readonly rawBody: string | Uint8Array | ArrayBuffer;
}

export interface PromotionOperatorRequest {
  readonly deliveryId: string;
  /** Authenticated operator/workflow identity, for example a login. */
  readonly operator: string;
}

export interface PromotionRecoveryRequest {
  readonly deliveryId: string;
}

interface DetectionFacts {
  readonly deliveryId: string;
  readonly source: PromotionEventSource;
  readonly eventKind: PromotionEventKind;
  readonly authenticationMethod: PromotionEventAuthenticationMethod;
  readonly payloadDigest: string;
  readonly evidenceDigest: string;
}

interface PendingDetection {
  readonly target: PromotionDetectionTarget;
  readonly delivery: PromotionEventDeliveryResult;
  readonly resolve: (outcome: PromotionDetectionOutcome) => void;
  readonly reject: (error: unknown) => void;
}

interface DetectionQueue {
  running: boolean;
  inFlight: PromotionDetectionTarget | null;
  pending: PendingDetection | null;
  /** In-process dispatch memory; recovery deliberately bypasses it. */
  readonly dispatched: Set<string>;
}

// ============================================================================
// Helpers
// ============================================================================

function sha256Hex(value: string | Uint8Array): string {
  return createHash('sha256').update(value).digest('hex');
}

function digest(parts: readonly string[]): string {
  const hash = createHash('sha256');
  for (const part of parts) {
    hash.update(String(part.length));
    hash.update(':');
    hash.update(part);
    hash.update('\n');
  }
  return hash.digest('hex');
}

function rawBodyBytes(raw: string | Uint8Array | ArrayBuffer): Buffer {
  if (typeof raw === 'string') return Buffer.from(raw, 'utf8');
  if (raw instanceof Uint8Array) return Buffer.from(raw);
  if (raw instanceof ArrayBuffer) return Buffer.from(new Uint8Array(raw));
  throw new PromotionDetectionError(
    'invalid-delivery',
    'Webhook body must be bytes or a string',
  );
}

function readHeader(headers: HeaderSource, name: string): string | null {
  if ('get' in headers && typeof headers.get === 'function') {
    return headers.get(name);
  }
  const wanted = name.toLowerCase();
  for (const [key, value] of Object.entries(headers)) {
    if (key.toLowerCase() === wanted) return value ?? null;
  }
  return null;
}

function errorMessage(error: unknown): string {
  return error instanceof Error && error.message.length > 0
    ? error.message
    : 'unknown error';
}

function storeErrorCode(error: unknown): string | null {
  if (!(error instanceof Error) || !('code' in error)) return null;
  return typeof error.code === 'string' ? error.code : null;
}

function assertRepository(value: unknown): string {
  if (typeof value !== 'string' || !REPOSITORY.test(value)) {
    throw new PromotionDetectionError(
      'invalid-configuration',
      'Promotion detection repository must be owner/name',
    );
  }
  return value;
}

function assertDeliveryId(value: unknown, label: string): string {
  if (typeof value !== 'string' || !DELIVERY_ID.test(value)) {
    throw new PromotionDetectionError(
      'invalid-delivery',
      `${label} is not a valid delivery identifier`,
    );
  }
  return value;
}

function assertPattern(
  value: unknown,
  pattern: RegExp,
  message: string,
): string {
  if (typeof value !== 'string' || !pattern.test(value)) {
    throw new PromotionDetectionError('invalid-configuration', message);
  }
  return value;
}

function assertCommitRef(
  ref: GitHubRef,
  expectedRef: string,
  label: string,
): string {
  if (ref.ref !== expectedRef) {
    throw new PromotionDetectionError(
      'head-resolution-failed',
      `GitHub resolved ${label} as ${ref.ref}, expected ${expectedRef}`,
    );
  }
  if (ref.object.type !== 'commit') {
    throw new PromotionDetectionError(
      'head-not-a-commit',
      `GitHub resolved ${label} to a ${ref.object.type}, not a commit`,
    );
  }
  return ref.object.sha;
}

function nowMilliseconds(now: () => number): number {
  const value = now();
  if (!Number.isSafeInteger(value) || value < 0) {
    throw new PromotionDetectionError(
      'invalid-configuration',
      'Promotion detection clock must return a non-negative safe integer',
    );
  }
  return value;
}

function detectionKeyFor(
  repository: string,
  ref: string,
  resolvedRevision: string,
  baseRevision: string,
  channel: string,
  detectorVersion: string,
): string {
  return digest([
    'promotion-detection',
    repository.toLowerCase(),
    ref,
    resolvedRevision,
    baseRevision,
    channel,
    detectorVersion,
  ]);
}

function coalescingKeyFor(detectionKey: string, payloadDigest: string): string {
  return `${COALESCE_PREFIX}${detectionKey}:p${payloadDigest}`;
}

// ============================================================================
// Scheduler
// ============================================================================

export class PromotionDetectionScheduler {
  readonly repository: string;
  readonly channel: string;
  readonly detectorVersion: string;
  readonly holderId: string;

  private readonly webhookSecret: string;
  private readonly github: PromotionDetectionGitHub;
  private readonly store: PromotionDetectionStore;
  private readonly enqueue: PromotionDetectionEnqueue;
  private readonly leaseTtlMs: number;
  private readonly now: () => number;
  private readonly queues = new Map<string, DetectionQueue>();
  private readonly supersededLog: PromotionSupersededDetection[] = [];

  constructor(config: PromotionDetectionConfig) {
    if (config === null || typeof config !== 'object') {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection configuration is required',
      );
    }
    this.repository = assertRepository(config.repository);
    if (
      typeof config.webhookSecret !== 'string' ||
      config.webhookSecret.length === 0
    ) {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection requires a non-empty webhook secret',
      );
    }
    this.webhookSecret = config.webhookSecret;
    if (config.github === null || typeof config.github !== 'object') {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection requires a GitHub resolver',
      );
    }
    if (
      config.github.repository.toLowerCase() !== this.repository.toLowerCase()
    ) {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection GitHub client is scoped to a different repository',
      );
    }
    if (
      typeof config.github.getBranchHead !== 'function' ||
      typeof config.github.getCommit !== 'function'
    ) {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection GitHub resolver is missing methods',
      );
    }
    if (
      config.store === null ||
      typeof config.store !== 'object' ||
      typeof config.store.getEventDelivery !== 'function' ||
      typeof config.store.recordEventDelivery !== 'function' ||
      typeof config.store.listEventDeliveries !== 'function' ||
      typeof config.store.listReports !== 'function' ||
      typeof config.store.isEventDeliveryCompleted !== 'function' ||
      typeof config.store.getTargetLease !== 'function' ||
      typeof config.store.acquireTargetLease !== 'function' ||
      typeof config.store.releaseTargetLease !== 'function'
    ) {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection requires the durable delivery, completion and lease store API',
      );
    }
    this.holderId = assertPattern(
      config.holderId,
      HOLDER,
      'Promotion detection holderId must be a stable lease holder identity',
    );
    if (typeof config.enqueue !== 'function') {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection requires an enqueue callback',
      );
    }
    if (config.now !== undefined && typeof config.now !== 'function') {
      throw new PromotionDetectionError(
        'invalid-configuration',
        'Promotion detection clock must be a function',
      );
    }
    this.github = config.github;
    this.store = config.store;
    this.enqueue = config.enqueue;
    this.channel = assertPattern(
      config.channel ?? PROMOTION_DETECTION_DEFAULT_CHANNEL,
      CHANNEL,
      'Promotion channel must be a short stable identifier',
    );
    this.detectorVersion = assertPattern(
      config.detectorVersion ?? PROMOTION_DETECTION_DETECTOR_VERSION,
      DETECTOR_VERSION,
      'Promotion detector version must be a short stable identifier',
    );
    this.leaseTtlMs = config.leaseTtlMs ?? DEFAULT_LEASE_TTL_MS;
    if (
      !Number.isSafeInteger(this.leaseTtlMs) ||
      this.leaseTtlMs <= 0 ||
      this.leaseTtlMs > MAX_LEASE_TTL_MS
    ) {
      throw new PromotionDetectionError(
        'invalid-configuration',
        `Promotion lease TTL must be between 1 and ${MAX_LEASE_TTL_MS} ms`,
      );
    }
    this.now = config.now ?? Date.now;
  }

  // --------------------------------------------------------------------------
  // Authenticated entry points
  // --------------------------------------------------------------------------

  /**
   * Verify and process one GitHub webhook delivery.
   *
   * Only `push` is parsed; pull requests, comments and forks are rejected as
   * unsupported events. The event must be for this repository and exactly
   * `refs/heads/dev`, and its payload SHA is never used.
   */
  async handlePush(
    request: PromotionPushRequest,
  ): Promise<PromotionDetectionOutcome> {
    const parsed = parseWebhookDelivery({
      secret: this.webhookSecret,
      headers: request.headers,
      rawBody: request.rawBody,
      repository: this.repository,
      events: ['push'] as const,
    });
    if (parsed.event !== 'push') {
      throw new WebhookVerificationError(
        'unsupported-event',
        'Only push deliveries are accepted for promotion detection',
      );
    }
    const payload = parsed.payload;
    if (payload.ref !== PROMOTION_CANDIDATE_REF) {
      throw new PromotionDetectionError(
        'untrusted-ref',
        `Push ref ${payload.ref} is not the trusted candidate ref ${PROMOTION_CANDIDATE_REF}`,
      );
    }
    if (payload.deleted) {
      throw new PromotionDetectionError(
        'deleted-ref',
        `Push deleted the trusted candidate ref ${PROMOTION_CANDIDATE_REF}`,
      );
    }

    const body = rawBodyBytes(request.rawBody);
    const signature = readHeader(request.headers, 'x-hub-signature-256') ?? '';
    return this.detect({
      deliveryId: parsed.deliveryId,
      source: 'webhook',
      eventKind: 'push',
      authenticationMethod: 'hmac',
      payloadDigest: sha256Hex(body),
      evidenceDigest: sha256Hex(`github-hmac-sha256\n${signature}`),
    });
  }

  /**
   * Explicit trusted operator dispatch.
   *
   * The caller is trusted scheduler code; no webhook signature is involved.
   * Work still requires an authenticated ledger delivery and independently
   * resolved GitHub head.
   */
  async handleOperator(
    request: PromotionOperatorRequest,
  ): Promise<PromotionDetectionOutcome> {
    const deliveryId = assertDeliveryId(
      request.deliveryId,
      'Operator delivery ID',
    );
    if (
      typeof request.operator !== 'string' ||
      !OPERATOR.test(request.operator)
    ) {
      throw new PromotionDetectionError(
        'invalid-operator',
        'Operator invocation requires a stable authenticated operator identity',
      );
    }
    const evidence = `operator\n${request.operator}`;
    return this.detect({
      deliveryId,
      source: 'operator',
      eventKind: 'dispatch',
      authenticationMethod: 'operator-dispatch',
      payloadDigest: sha256Hex(evidence),
      evidenceDigest: sha256Hex(evidence),
    });
  }

  /**
   * Hourly recovery entry point.
   *
   * Deterministic and credential-free: it resolves the current trusted heads,
   * records the sweep and enqueues reconciliation even if a report or delivery
   * is complete, since publication may still have been missed. It never calls
   * a provider, never infers a revision and never converts a resolution error
   * into success.
   */
  async runRecovery(
    request: PromotionRecoveryRequest,
  ): Promise<PromotionDetectionOutcome> {
    const deliveryId = assertDeliveryId(
      request.deliveryId,
      'Recovery delivery ID',
    );
    const evidence = `recovery\n${deliveryId}`;
    return this.detect({
      deliveryId,
      source: 'recovery',
      eventKind: 'schedule',
      authenticationMethod: 'recovery',
      payloadDigest: sha256Hex(evidence),
      evidenceDigest: sha256Hex(evidence),
    });
  }

  /** Superseded pending detections recorded by this scheduler instance. */
  listSupersededDetections(): readonly PromotionSupersededDetection[] {
    return this.supersededLog.slice();
  }

  // --------------------------------------------------------------------------
  // Detection pipeline
  // --------------------------------------------------------------------------

  private async detect(
    facts: DetectionFacts,
  ): Promise<PromotionDetectionOutcome> {
    const { resolvedRevision, baseRevision } = await this.resolveCurrentState();
    const nowMs = nowMilliseconds(this.now);
    const detectionKey = detectionKeyFor(
      this.repository,
      PROMOTION_CANDIDATE_REF,
      resolvedRevision,
      baseRevision,
      this.channel,
      this.detectorVersion,
    );
    const coalescingKey = coalescingKeyFor(detectionKey, facts.payloadDigest);
    const target: PromotionDetectionTarget = Object.freeze({
      repository: this.repository,
      ref: PROMOTION_CANDIDATE_REF,
      baseRef: PROMOTION_BASE_REF,
      resolvedRevision,
      baseRevision,
      channel: this.channel,
      detectionKey,
      detectorVersion: this.detectorVersion,
      deliveryId: facts.deliveryId,
    });

    const prior = this.findPriorDetection(detectionKey);
    const priorCompleted = prior
      ? this.store.isEventDeliveryCompleted(prior.deliveryId)
      : false;

    let delivery: PromotionEventDeliveryResult | null = null;
    let staleHead: PromotionEventDeliveryRecord | null = null;
    const existing = this.store.getEventDelivery(facts.deliveryId);
    if (existing) {
      if (
        existing.payloadDigest !== facts.payloadDigest ||
        existing.ref !== PROMOTION_CANDIDATE_REF ||
        existing.repository.toLowerCase() !== this.repository.toLowerCase()
      ) {
        throw new PromotionDetectionError(
          'delivery-conflict',
          `Delivery ${facts.deliveryId} is already recorded with different authenticated facts`,
        );
      }
      if (existing.resolvedRevision !== resolvedRevision) {
        staleHead = existing;
      }
      delivery = {
        recorded: false,
        duplicate: true,
        deduplicatedBy: 'delivery-id',
        completed: false,
        record: existing,
      };
    } else {
      try {
        delivery = this.store.recordEventDelivery({
          deliveryId: facts.deliveryId,
          source: facts.source,
          eventKind: facts.eventKind,
          repository: this.repository,
          ref: PROMOTION_CANDIDATE_REF,
          resolvedRevision,
          payloadDigest: facts.payloadDigest,
          coalescingKey,
          authentication: {
            authenticated: true,
            method: facts.authenticationMethod,
            evidenceDigest: facts.evidenceDigest,
          },
          receivedAtMs: nowMs,
        });
      } catch (error) {
        if (storeErrorCode(error) === 'CONFLICTING_DELIVERY') {
          const recorded = this.store.getEventDelivery(facts.deliveryId);
          if (recorded) {
            if (recorded.payloadDigest !== facts.payloadDigest) {
              throw new PromotionDetectionError(
                'delivery-conflict',
                `Delivery ${facts.deliveryId} lost a conflicting race with different authenticated bytes`,
                { cause: error },
              );
            }
            if (recorded.resolvedRevision !== resolvedRevision) {
              staleHead = recorded;
            }
            delivery = {
              recorded: false,
              duplicate: true,
              deduplicatedBy: 'delivery-id',
              completed: false,
              record: recorded,
            };
          } else {
            throw new PromotionDetectionError(
              'delivery-conflict',
              `Coalescing key for ${resolvedRevision} is already bound to different authenticated bytes`,
              { cause: error },
            );
          }
        } else {
          throw error;
        }
      }
    }
    if (!delivery) {
      throw new PromotionDetectionError(
        'invalid-delivery',
        'Promotion delivery was neither recorded nor found',
      );
    }

    if (staleHead) {
      const record = this.recordStaleHead(staleHead, baseRevision);
      return this.outcome(
        target,
        delivery,
        'superseded',
        'stale-head',
        false,
        null,
        [record],
      );
    }

    const currentWork =
      delivery.record.coalescingKey !== null &&
      delivery.record.coalescingKey.startsWith(`d${detectionKey}:`);
    const completed =
      facts.source !== 'recovery' &&
      ((currentWork && (delivery.completed || priorCompleted)) ||
        this.hasCompletedReport(resolvedRevision, baseRevision, nowMs));
    if (completed) {
      return this.outcome(
        target,
        delivery,
        'duplicate',
        'detection-complete',
        true,
        null,
      );
    }
    // A non-recovery event is a request, not completion. If this exact
    // detection was already requested and no durable completion exists, defer
    // to the hourly recovery path instead of enqueueing a second copy. A
    // delivery recorded for a superseded base is not a request for the
    // current base and proceeds.
    const alreadyRequested =
      prior !== null || (currentWork && delivery.duplicate);
    if (facts.source !== 'recovery' && alreadyRequested) {
      return this.outcome(
        target,
        delivery,
        'deferred',
        'awaiting-completion',
        false,
        null,
      );
    }
    return this.submit(target, delivery, facts.source === 'recovery');
  }

  private recordStaleHead(
    delivery: PromotionEventDeliveryRecord,
    baseRevision: string,
  ): PromotionSupersededDetection {
    return this.recordSuperseded(
      {
        repository: delivery.repository,
        ref: PROMOTION_CANDIDATE_REF,
        baseRef: PROMOTION_BASE_REF,
        resolvedRevision: delivery.resolvedRevision,
        baseRevision,
        channel: this.channel,
        detectionKey: detectionKeyFor(
          delivery.repository,
          PROMOTION_CANDIDATE_REF,
          delivery.resolvedRevision,
          baseRevision,
          this.channel,
          this.detectorVersion,
        ),
        detectorVersion: this.detectorVersion,
        deliveryId: delivery.deliveryId,
      },
      'stale-head',
    );
  }

  private findPriorDetection(
    detectionKey: string,
  ): PromotionEventDeliveryRecord | null {
    const prefix = `${COALESCE_PREFIX}${detectionKey}:`;
    return (
      this.store
        .listEventDeliveries()
        .find(
          (record) =>
            record.coalescingKey !== null &&
            record.coalescingKey.startsWith(prefix),
        ) ?? null
    );
  }

  private async resolveCurrentState(): Promise<{
    resolvedRevision: string;
    baseRevision: string;
  }> {
    const [candidate, base] = await Promise.all([
      this.resolveHead(PROMOTION_CANDIDATE_BRANCH, PROMOTION_CANDIDATE_REF),
      this.resolveHead(PROMOTION_BASE_BRANCH, PROMOTION_BASE_REF),
    ]);
    let commit: GitHubCommitInfo;
    try {
      commit = await this.github.getCommit(candidate);
    } catch (error) {
      throw new PromotionDetectionError(
        'candidate-head-unresolved',
        `Resolved ${PROMOTION_CANDIDATE_REF} head ${candidate} is not reachable through the GitHub API: ${errorMessage(error)}`,
        { cause: error },
      );
    }
    if (commit.sha !== candidate) {
      throw new PromotionDetectionError(
        'candidate-head-unresolved',
        `GitHub returned commit ${commit.sha} for resolved head ${candidate}`,
      );
    }
    return { resolvedRevision: candidate, baseRevision: base };
  }

  private async resolveHead(
    branch: string,
    expectedRef: string,
  ): Promise<string> {
    let ref: GitHubRef;
    try {
      ref = await this.github.getBranchHead(branch);
    } catch (error) {
      throw new PromotionDetectionError(
        'head-resolution-failed',
        `Failed to resolve current ${expectedRef}: ${errorMessage(error)}`,
        { cause: error },
      );
    }
    return assertCommitRef(ref, expectedRef, expectedRef);
  }

  /**
   * Completion is a current, unexpired report for the exact resolved
   * candidate/base/channel. Delivery records never count as completion.
   */
  private hasCompletedReport(
    candidateRevision: string,
    baseRevision: string,
    nowMs: number,
  ): boolean {
    return this.store
      .listReports()
      .some(
        (report) =>
          report.target.repository.toLowerCase() ===
            this.repository.toLowerCase() &&
          report.target.candidateBranch === PROMOTION_CANDIDATE_BRANCH &&
          report.target.baseBranch === PROMOTION_BASE_BRANCH &&
          report.target.channel === this.channel &&
          report.candidateRevision === candidateRevision &&
          report.baseRevision === baseRevision &&
          report.status === 'current' &&
          report.createdAtMs <= nowMs &&
          report.expiresAtMs > nowMs,
      );
  }

  // --------------------------------------------------------------------------
  // Single-flight coalescing queue
  // --------------------------------------------------------------------------

  private promotionTarget(target: PromotionDetectionTarget): PromotionTarget {
    return {
      repository: target.repository,
      candidateBranch: PROMOTION_CANDIDATE_BRANCH,
      baseBranch: PROMOTION_BASE_BRANCH,
      channel: target.channel,
    };
  }

  private queueFor(target: PromotionDetectionTarget): DetectionQueue {
    const key = `${target.repository.toLowerCase()}\n${target.ref}`;
    let queue = this.queues.get(key);
    if (!queue) {
      queue = {
        running: false,
        inFlight: null,
        pending: null,
        dispatched: new Set<string>(),
      };
      this.queues.set(key, queue);
    }
    return queue;
  }

  private submit(
    target: PromotionDetectionTarget,
    delivery: PromotionEventDeliveryResult,
    force: boolean,
  ): Promise<PromotionDetectionOutcome> {
    const queue = this.queueFor(target);
    if (!force && queue.dispatched.has(target.detectionKey)) {
      return Promise.resolve(
        this.outcome(
          target,
          delivery,
          'deferred',
          'already-dispatched',
          false,
          null,
        ),
      );
    }
    if (queue.inFlight?.detectionKey === target.detectionKey) {
      return Promise.resolve(
        this.outcome(
          target,
          delivery,
          'deferred',
          'detection-in-flight',
          false,
          null,
        ),
      );
    }
    if (queue.pending?.target.detectionKey === target.detectionKey) {
      return Promise.resolve(
        this.outcome(
          target,
          delivery,
          'deferred',
          'detection-pending',
          false,
          null,
        ),
      );
    }

    const { promise, resolve, reject } =
      Promise.withResolvers<PromotionDetectionOutcome>();
    const incoming: PendingDetection = {
      target,
      delivery,
      resolve,
      reject,
    };
    const previous = queue.pending;
    queue.pending = incoming;
    if (previous) {
      const record = this.recordSuperseded(previous.target, 'newer-detection');
      previous.resolve(
        this.supersededOutcome(previous.target, previous.delivery, record),
      );
    }
    if (!queue.running) void this.drain(queue);
    return promise;
  }

  private async drain(queue: DetectionQueue): Promise<void> {
    if (queue.running) return;
    queue.running = true;
    try {
      while (queue.pending) {
        const item = queue.pending;
        queue.pending = null;
        queue.inFlight = item.target;
        try {
          await this.dispatch(item, queue);
        } finally {
          queue.inFlight = null;
        }
      }
    } finally {
      queue.running = false;
    }
  }

  private async dispatch(
    item: PendingDetection,
    queue: DetectionQueue,
  ): Promise<void> {
    const target = item.target;
    const promoTarget = this.promotionTarget(target);
    let nowMs: number;
    try {
      nowMs = nowMilliseconds(this.now);
    } catch (error) {
      item.reject(error);
      return;
    }

    const existing = this.store.getTargetLease(promoTarget);
    if (existing && existing.expiresAtMs > nowMs) {
      item.resolve(
        this.outcome(
          target,
          item.delivery,
          'deferred',
          'lease-held',
          false,
          existing,
        ),
      );
      return;
    }

    let lease: PromotionTargetLease;
    try {
      lease = this.store.acquireTargetLease({
        target: promoTarget,
        holderId: this.holderId,
        leaseMs: this.leaseTtlMs,
        nowMs,
      });
    } catch (error) {
      if (storeErrorCode(error) === 'LEASE_HELD') {
        item.resolve(
          this.outcome(
            target,
            item.delivery,
            'deferred',
            'lease-held',
            false,
            this.store.getTargetLease(promoTarget),
          ),
        );
        return;
      }
      item.reject(
        new PromotionDetectionError(
          'lease-failed',
          `Durable lease acquisition failed for ${target.repository} ${target.ref} at ${target.resolvedRevision}: ${errorMessage(error)}`,
          { cause: error },
        ),
      );
      return;
    }

    const frozenLease: PromotionTargetLease = Object.freeze({
      target: Object.freeze({ ...lease.target }),
      holderId: lease.holderId,
      fencingToken: lease.fencingToken,
      acquiredAtMs: lease.acquiredAtMs,
      updatedAtMs: lease.updatedAtMs,
      expiresAtMs: lease.expiresAtMs,
    });

    try {
      await this.enqueue(target, frozenLease);
      queue.dispatched.add(target.detectionKey);
      const releaseError = this.releaseLease(frozenLease, nowMs);
      item.resolve(
        this.outcome(
          target,
          item.delivery,
          'dispatched',
          'enqueued',
          false,
          frozenLease,
          [],
          releaseError,
        ),
      );
    } catch (error) {
      queue.dispatched.delete(target.detectionKey);
      const releaseError = this.releaseLease(frozenLease, nowMs);
      const suffix = releaseError
        ? `; lease release also failed: ${releaseError}`
        : '';
      item.reject(
        new PromotionDetectionError(
          'enqueue-failed',
          `Enqueue failed for ${target.repository} ${target.ref} at ${target.resolvedRevision}: ${errorMessage(error)}${suffix}`,
          { cause: error },
        ),
      );
    }
  }

  private releaseLease(
    lease: PromotionTargetLease,
    nowMs: number,
  ): string | null {
    try {
      this.store.releaseTargetLease({
        target: lease.target,
        holderId: lease.holderId,
        fencingToken: lease.fencingToken,
        nowMs,
      });
      return null;
    } catch (error) {
      return errorMessage(error);
    }
  }

  private recordSuperseded(
    target: PromotionDetectionTarget,
    reason: PromotionSupersededReason,
  ): PromotionSupersededDetection {
    const record: PromotionSupersededDetection = Object.freeze({
      repository: target.repository,
      ref: target.ref,
      resolvedRevision: target.resolvedRevision,
      baseRevision: target.baseRevision,
      channel: target.channel,
      detectionKey: target.detectionKey,
      deliveryId: target.deliveryId,
      reason,
      supersededAtMs: nowMilliseconds(this.now),
    });
    this.supersededLog.push(record);
    return record;
  }

  // --------------------------------------------------------------------------
  // Outcome construction
  // --------------------------------------------------------------------------

  private outcome(
    target: PromotionDetectionTarget,
    delivery: PromotionEventDeliveryResult,
    status: PromotionDetectionStatus,
    reason: string,
    completed: boolean,
    lease: PromotionTargetLease | null,
    superseded: readonly PromotionSupersededDetection[] = [],
    leaseReleaseError: string | null = null,
  ): PromotionDetectionOutcome {
    return {
      status,
      completed,
      repository: target.repository,
      ref: target.ref,
      baseRef: target.baseRef,
      deliveryId: target.deliveryId,
      detectionKey: target.detectionKey,
      resolvedRevision: target.resolvedRevision,
      baseRevision: target.baseRevision,
      channel: target.channel,
      detectorVersion: target.detectorVersion,
      delivery,
      lease,
      leaseReleaseError,
      reason,
      superseded,
    };
  }

  private supersededOutcome(
    target: PromotionDetectionTarget,
    delivery: PromotionEventDeliveryResult,
    record: PromotionSupersededDetection,
  ): PromotionDetectionOutcome {
    return this.outcome(
      target,
      delivery,
      'superseded',
      record.reason,
      false,
      null,
      [record],
    );
  }
}

export function createPromotionDetectionScheduler(
  config: PromotionDetectionConfig,
): PromotionDetectionScheduler {
  return new PromotionDetectionScheduler(config);
}
