import {
  createHmac,
  createPrivateKey,
  createSign,
  timingSafeEqual,
} from 'node:crypto';
import type { KeyObject } from 'node:crypto';

/**
 * GitHub App authentication and REST transport for the promotion gate.
 *
 * This module owns GitHub-specific transport only: app JWTs, installation
 * tokens, webhook verification, and typed REST calls. Review policy, report
 * state and approval decisions live in the scheduler; nothing here decides
 * whether a promotion is allowed.
 *
 * The API origin is fixed, installation tokens are requested for exactly one
 * configured repository, and errors never carry credentials or response
 * bodies. `fetch` and the clock are injected so tests are fully offline.
 */

export const GITHUB_API_ORIGIN = 'https://api.github.com';
export const GITHUB_API_VERSION = '2022-11-28';
export const PROMOTION_CHECK_NAME = 'Insights Promotion Gate';
const MERGE_QUEUE_MAX_PAGES = 20;
export const PROMOTION_CANDIDATE_BRANCH = 'dev';
export const PROMOTION_BASE_BRANCH = 'main';

/** Least-privilege installation permissions requested for the promotion app. */
export const INSTALLATION_PERMISSIONS = {
  checks: 'write',
  contents: 'read',
  issues: 'write',
  metadata: 'read',
  pull_requests: 'write',
} as const;

export type InstallationPermissionName = keyof typeof INSTALLATION_PERMISSIONS;
export type InstallationPermissionLevel = 'read' | 'write' | 'admin';

// ============================================================================
// Errors
// ============================================================================

export class GitHubPromotionError extends Error {
  readonly code: string;

  constructor(code: string, message: string) {
    super(message);
    this.name = 'GitHubPromotionError';
    this.code = code;
  }
}

export class GitHubConfigurationError extends GitHubPromotionError {
  constructor(message: string) {
    super('github_configuration', message);
    this.name = 'GitHubConfigurationError';
  }
}

export class GitHubTransportError extends GitHubPromotionError {
  readonly method: string;
  readonly path: string;

  constructor(method: string, path: string) {
    super(
      'github_transport',
      `GitHub request ${method} ${path} failed before a response was received`,
    );
    this.name = 'GitHubTransportError';
    this.method = method;
    this.path = path;
  }
}

export interface GitHubRateLimitInfo {
  limit: number | null;
  remaining: number | null;
  /** ISO timestamp derived from `x-ratelimit-reset`, when present. */
  resetAt: string | null;
  retryAfterSeconds: number | null;
}

export class GitHubApiError extends GitHubPromotionError {
  readonly status: number;
  readonly method: string;
  readonly path: string;
  readonly rateLimit: GitHubRateLimitInfo | null;

  constructor(
    method: string,
    path: string,
    status: number,
    rateLimit: GitHubRateLimitInfo | null,
  ) {
    super('github_api_error', `${method} ${path} failed with HTTP ${status}`);
    this.name = 'GitHubApiError';
    this.status = status;
    this.method = method;
    this.path = path;
    this.rateLimit = rateLimit;
  }
}

export class GitHubRateLimitError extends GitHubPromotionError {
  readonly status: number;
  readonly method: string;
  readonly path: string;
  readonly rateLimit: GitHubRateLimitInfo;

  constructor(
    method: string,
    path: string,
    status: number,
    rateLimit: GitHubRateLimitInfo,
  ) {
    const details: string[] = [`HTTP ${status}`];
    if (rateLimit.resetAt) details.push(`reset at ${rateLimit.resetAt}`);
    if (rateLimit.retryAfterSeconds !== null)
      details.push(`retry after ${rateLimit.retryAfterSeconds}s`);
    super(
      'github_rate_limit',
      `GitHub API rate limit exhausted for ${method} ${path}: ${details.join(', ')}`,
    );
    this.name = 'GitHubRateLimitError';
    this.status = status;
    this.method = method;
    this.path = path;
    this.rateLimit = rateLimit;
  }
}

export class GitHubProtocolError extends GitHubPromotionError {
  readonly responsePart: string;

  constructor(responsePart: string) {
    super('github_protocol', `GitHub API returned an invalid ${responsePart}`);
    this.name = 'GitHubProtocolError';
    this.responsePart = responsePart;
  }
}

export type WebhookRejectionReason =
  | 'missing-header'
  | 'invalid-signature'
  | 'malformed-delivery'
  | 'unsupported-event'
  | 'malformed-payload'
  | 'repository-mismatch'
  | 'configuration';

const webhookErrorCodes: Record<WebhookRejectionReason, string> = {
  'missing-header': 'webhook_missing_header',
  'invalid-signature': 'webhook_invalid_signature',
  'malformed-delivery': 'webhook_malformed_delivery',
  'unsupported-event': 'webhook_unsupported_event',
  'malformed-payload': 'webhook_malformed_payload',
  'repository-mismatch': 'webhook_repository_mismatch',
  configuration: 'webhook_configuration',
};

export class WebhookVerificationError extends GitHubPromotionError {
  readonly reason: WebhookRejectionReason;

  constructor(reason: WebhookRejectionReason, message: string) {
    super(webhookErrorCodes[reason], message);
    this.name = 'WebhookVerificationError';
    this.reason = reason;
  }
}

// ============================================================================
// Injected transport types
// ============================================================================

export interface GitHubResponseHeaders {
  get(name: string): string | null;
}

export interface GitHubFetchResponse {
  status: number;
  headers: GitHubResponseHeaders;
  text(): Promise<string>;
}

export interface GitHubFetchInit {
  method: string;
  headers: Record<string, string>;
  body?: string;
}

export type GitHubFetch = (
  url: string,
  init: GitHubFetchInit,
) => Promise<GitHubFetchResponse>;

export interface GitHubPromotionConfig {
  appId: number | string;
  installationId: number | string;
  /** PKCS#8 or PKCS#1 RSA private key PEM supplied by the operator. */
  privateKeyPem: string;
  /** The single canonical repository, as `owner/name`. */
  repository: string;
  fetch?: GitHubFetch;
  /** Milliseconds since the Unix epoch; defaults to `Date.now`. */
  now?: () => number;
}

// ============================================================================
// Configuration and JWT
// ============================================================================

const shaPattern = /^[0-9a-f]{40}(?:[0-9a-f]{24})?(?![\s\S])/;
const repositoryPattern =
  /^([A-Za-z0-9][A-Za-z0-9._-]{0,99})\/([A-Za-z0-9][A-Za-z0-9._-]{0,99})(?![\s\S])/;
const branchPattern = /^[A-Za-z0-9._/-]+(?![\s\S])/;
const gitRefPattern = /^(?:heads|tags)\/[A-Za-z0-9._/-]+(?![\s\S])/;
const webhookRefPattern = /^refs\/(?:heads|tags)\/[A-Za-z0-9._/-]+(?![\s\S])/;
const deliveryIdPattern =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}(?![\s\S])/i;
const signaturePattern = /^sha256=([0-9a-f]{64})(?![\s\S])/i;
const loginPattern = /^[A-Za-z0-9][A-Za-z0-9._[\]-]{0,99}(?![\s\S])/;

function positiveInteger(value: unknown, label: string): number {
  const parsed =
    typeof value === 'number'
      ? value
      : typeof value === 'string' && /^[0-9]+(?![\s\S])/.test(value)
        ? Number(value)
        : Number.NaN;
  if (!Number.isSafeInteger(parsed) || parsed <= 0)
    throw new GitHubConfigurationError(
      `GitHub ${label} is not a positive integer`,
    );
  return parsed;
}

function currentMilliseconds(value: unknown): number {
  if (typeof value !== 'number' || !Number.isFinite(value) || value < 0)
    throw new GitHubConfigurationError('GitHub clock returned an invalid time');
  return Math.floor(value);
}

function parseRepository(value: unknown): {
  owner: string;
  name: string;
  fullName: string;
} {
  if (typeof value !== 'string')
    throw new GitHubConfigurationError('GitHub repository is not configured');
  const match = repositoryPattern.exec(value);
  if (!match)
    throw new GitHubConfigurationError(
      'GitHub repository must be exactly owner/name',
    );
  return {
    owner: match[1],
    name: match[2],
    fullName: `${match[1]}/${match[2]}`,
  };
}

function parsePrivateKey(pem: unknown): KeyObject {
  if (typeof pem !== 'string' || pem.trim().length === 0 || pem.length > 32768)
    throw new GitHubConfigurationError('GitHub App private key is missing');
  let key: KeyObject;
  try {
    key = createPrivateKey(pem);
  } catch {
    throw new GitHubConfigurationError(
      'GitHub App private key is not a valid PEM private key',
    );
  }
  if (key.type !== 'private' || key.asymmetricKeyType !== 'rsa')
    throw new GitHubConfigurationError(
      'GitHub App private key must be an RSA private key',
    );
  const modulusLength = key.asymmetricKeyDetails?.modulusLength ?? 0;
  if (modulusLength < 2048)
    throw new GitHubConfigurationError(
      'GitHub App private key must be at least 2048 bits',
    );
  return key;
}

const appJwtBackdateSeconds = 60;
const appJwtLifetimeSeconds = 600;

function signAppJwt(appId: number, key: KeyObject, nowMs: number): string {
  const issuedAt = Math.floor(nowMs / 1000) - appJwtBackdateSeconds;
  const expiresAt = issuedAt + appJwtLifetimeSeconds;
  const header = Buffer.from(
    JSON.stringify({ alg: 'RS256', typ: 'JWT' }),
  ).toString('base64url');
  const payload = Buffer.from(
    JSON.stringify({ iat: issuedAt, exp: expiresAt, iss: appId }),
  ).toString('base64url');
  const signer = createSign('RSA-SHA256');
  signer.update(`${header}.${payload}`);
  signer.end();
  const signature = signer.sign(key).toString('base64url');
  return `${header}.${payload}.${signature}`;
}

export interface AppJwtInput {
  appId: number | string;
  privateKeyPem: string;
  /** Milliseconds since the Unix epoch. */
  now: number;
}

/**
 * Create a short-lived RS256 GitHub App JWT.
 *
 * `iat` is backdated 60 seconds for clock skew and `exp` is 10 minutes after
 * `iat`, within GitHub's maximum accepted lifetime.
 */
export function createAppJwt(input: AppJwtInput): string {
  const appId = positiveInteger(input.appId, 'App ID');
  const now = currentMilliseconds(input.now);
  return signAppJwt(appId, parsePrivateKey(input.privateKeyPem), now);
}

// ============================================================================
// Webhook verification
// ============================================================================

export type HeaderSource =
  { get(name: string): string | null } | Record<string, string | undefined>;

function hasGetHeader(
  headers: HeaderSource,
): headers is { get(name: string): string | null } {
  return 'get' in headers && typeof headers.get === 'function';
}

function readHeader(headers: HeaderSource, name: string): string | null {
  if (hasGetHeader(headers)) return headers.get(name);
  const wanted = name.toLowerCase();
  for (const [key, value] of Object.entries(headers)) {
    if (key.toLowerCase() === wanted) return value ?? null;
  }
  return null;
}

type RawBody = string | Uint8Array | ArrayBuffer;

function rawBodyBuffer(raw: RawBody): Buffer {
  if (typeof raw === 'string') return Buffer.from(raw, 'utf8');
  if (raw instanceof Uint8Array) return Buffer.from(raw);
  if (raw instanceof ArrayBuffer) return Buffer.from(new Uint8Array(raw));
  throw new GitHubConfigurationError('Webhook body must be bytes or a string');
}

function webhookSecret(secret: unknown): string {
  if (typeof secret !== 'string' || secret.length === 0)
    throw new GitHubConfigurationError(
      'GitHub webhook secret is not configured',
    );
  return secret;
}

function constantTimeHexEqual(
  expectedHex: string,
  providedHex: string,
): boolean {
  if (!/^[0-9a-f]{64}(?![\s\S])/i.test(providedHex)) return false;
  const expected = Buffer.from(expectedHex, 'hex');
  const provided = Buffer.from(providedHex, 'hex');
  return (
    expected.length === provided.length && timingSafeEqual(expected, provided)
  );
}

/**
 * Verify `X-Hub-Signature-256` over the exact raw request body.
 *
 * Malformed or missing signatures return `false`; a missing secret is a
 * configuration error. The secret never appears in an error.
 */
export function verifyWebhookSignature(
  secret: string,
  rawBody: RawBody,
  signature: string | null | undefined,
): boolean {
  const key = webhookSecret(secret);
  if (typeof signature !== 'string') return false;
  const match = signaturePattern.exec(signature);
  if (!match) return false;
  const expected = createHmac('sha256', key)
    .update(rawBodyBuffer(rawBody))
    .digest('hex');
  return constantTimeHexEqual(expected, match[1]);
}

export interface GitHubActor {
  id: number;
  login: string;
  type: string;
}

export interface WebhookRepository {
  fullName: string;
}

export interface PushWebhookPayload {
  ref: string;
  before: string;
  after: string;
  created: boolean;
  deleted: boolean;
  forced: boolean;
  repository: WebhookRepository;
  sender: GitHubActor | null;
}

export interface IssueCommentWebhookPayload {
  action: string;
  issue: {
    number: number;
    pullRequest: boolean;
  };
  comment: {
    id: number;
    body: string;
    user: GitHubActor;
    authorAssociation: string | null;
  };
  repository: WebhookRepository;
  sender: GitHubActor | null;
}

export interface PullRequestWebhookPayload {
  action: string;
  number: number;
  pullRequest: {
    number: number;
    state: string;
    title: string;
    body: string | null;
    draft: boolean;
    merged: boolean;
    mergeCommitSha: string | null;
    head: { ref: string; sha: string; repository: string | null };
    base: { ref: string; sha: string; repository: string | null };
    user: GitHubActor;
  };
  repository: WebhookRepository;
  sender: GitHubActor | null;
}

/**
 * A GitHub merge-queue group. `headRef` is the ephemeral read-only queue ref
 * and `headSha` is the synthetic group commit; neither may be treated as the
 * `dev` candidate or resolved from a branch name alone.
 */
export interface MergeGroupWebhookPayload {
  action: string;
  mergeGroup: {
    headRef: string;
    headSha: string;
    baseRef: string;
    baseSha: string;
  };
  repository: WebhookRepository;
  sender: GitHubActor | null;
}

export type WebhookEventName =
  'push' | 'issue_comment' | 'pull_request' | 'merge_group';

export type ParsedWebhookDelivery =
  | { deliveryId: string; event: 'push'; payload: PushWebhookPayload }
  | {
      deliveryId: string;
      event: 'issue_comment';
      payload: IssueCommentWebhookPayload;
    }
  | {
      deliveryId: string;
      event: 'pull_request';
      payload: PullRequestWebhookPayload;
    }
  | {
      deliveryId: string;
      event: 'merge_group';
      payload: MergeGroupWebhookPayload;
    };

const supportedWebhookEvents: readonly WebhookEventName[] = [
  'push',
  'issue_comment',
  'pull_request',
  'merge_group',
];

export interface ParseWebhookOptions {
  secret: string;
  headers: HeaderSource;
  rawBody: RawBody;
  /** The single configured repository; payloads for any other repo reject. */
  repository: string;
  events?: readonly WebhookEventName[];
}

function invalidWebhook(message: string): never {
  throw new WebhookVerificationError('malformed-payload', message);
}

function webhookRecord(value: unknown, part: string): Record<string, unknown> {
  if (typeof value !== 'object' || value === null || Array.isArray(value))
    invalidWebhook(`Webhook ${part} is malformed`);
  return value as Record<string, unknown>;
}

function webhookString(
  record: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const value = webhookText(record, key, part);
  if (value.length === 0) invalidWebhook(`Webhook ${part} is malformed`);
  return value;
}

function webhookText(
  record: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const value = record[key];
  if (typeof value !== 'string') invalidWebhook(`Webhook ${part} is malformed`);
  return value;
}

function webhookLogin(
  record: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const login = webhookString(record, key, part);
  if (!loginPattern.test(login)) invalidWebhook(`Webhook ${part} is malformed`);
  return login;
}

function webhookSha(
  record: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const value = webhookString(record, key, part);
  if (!shaPattern.test(value)) invalidWebhook(`Webhook ${part} is malformed`);
  return value;
}

function optionalWebhookString(
  record: Record<string, unknown>,
  key: string,
): string | null {
  const value = record[key];
  return typeof value === 'string' ? value : null;
}

function optionalWebhookSha(
  record: Record<string, unknown>,
  key: string,
  part: string,
): string | null {
  const value = record[key];
  if (value === undefined || value === null) return null;
  if (typeof value !== 'string' || !shaPattern.test(value))
    invalidWebhook(`Webhook ${part} is malformed`);
  return value;
}

function optionalWebhookBoolean(
  record: Record<string, unknown>,
  key: string,
  part: string,
): boolean {
  const value = record[key];
  if (value === undefined) return false;
  if (typeof value !== 'boolean')
    invalidWebhook(`Webhook ${part} is malformed`);
  return value;
}

function webhookPositiveInteger(
  record: Record<string, unknown>,
  key: string,
  part: string,
): number {
  const value = record[key];
  if (typeof value !== 'number' || !Number.isSafeInteger(value) || value <= 0)
    invalidWebhook(`Webhook ${part} is malformed`);
  return value;
}

function webhookActor(
  record: Record<string, unknown>,
  key: string,
  part: string,
): GitHubActor | null {
  const value = record[key];
  if (value === undefined || value === null) return null;
  const actor = webhookRecord(value, part);
  const login = webhookString(actor, 'login', part);
  if (!loginPattern.test(login)) invalidWebhook(`Webhook ${part} is malformed`);
  return {
    id: webhookPositiveInteger(actor, 'id', part),
    login,
    type: webhookString(actor, 'type', part),
  };
}

function webhookRepository(
  payload: Record<string, unknown>,
  configured: string,
): WebhookRepository {
  const repository = webhookRecord(payload.repository, 'repository');
  const fullName = webhookString(repository, 'full_name', 'repository');
  if (fullName.toLowerCase() !== configured.toLowerCase())
    throw new WebhookVerificationError(
      'repository-mismatch',
      'Webhook is for a repository that is not configured',
    );
  return { fullName };
}

function webhookRef(value: string): string {
  if (
    !webhookRefPattern.test(value) ||
    value.includes('..') ||
    value.includes('//') ||
    value.endsWith('/') ||
    value.endsWith('.')
  )
    invalidWebhook('Webhook ref is malformed');
  return value;
}

function parsePushPayload(
  payload: Record<string, unknown>,
  repository: WebhookRepository,
): PushWebhookPayload {
  return {
    ref: webhookRef(webhookString(payload, 'ref', 'push')),
    before: webhookSha(payload, 'before', 'push'),
    after: webhookSha(payload, 'after', 'push'),
    created: optionalWebhookBoolean(payload, 'created', 'push'),
    deleted: optionalWebhookBoolean(payload, 'deleted', 'push'),
    forced: optionalWebhookBoolean(payload, 'forced', 'push'),
    repository,
    sender: webhookActor(payload, 'sender', 'push sender'),
  };
}

function parseIssueCommentPayload(
  payload: Record<string, unknown>,
  repository: WebhookRepository,
): IssueCommentWebhookPayload {
  const issue = webhookRecord(payload.issue, 'issue comment issue');
  const comment = webhookRecord(payload.comment, 'issue comment');
  const user = webhookRecord(comment.user, 'issue comment user');
  const pullRequest = issue.pull_request;
  if (pullRequest !== undefined && pullRequest !== null)
    webhookRecord(pullRequest, 'issue comment pull request');
  return {
    action: webhookString(payload, 'action', 'issue comment'),
    issue: {
      number: webhookPositiveInteger(issue, 'number', 'issue comment issue'),
      pullRequest: pullRequest !== undefined && pullRequest !== null,
    },
    comment: {
      id: webhookPositiveInteger(comment, 'id', 'issue comment'),
      body: webhookText(comment, 'body', 'issue comment'),
      user: {
        id: webhookPositiveInteger(user, 'id', 'issue comment user'),
        login: webhookLogin(user, 'login', 'issue comment user'),
        type: webhookString(user, 'type', 'issue comment user'),
      },
      authorAssociation: optionalWebhookString(comment, 'author_association'),
    },
    repository,
    sender: webhookActor(payload, 'sender', 'issue comment sender'),
  };
}

function parsePullRequestBranch(
  value: unknown,
  part: string,
): { ref: string; sha: string; repository: string | null } {
  const branch = webhookRecord(value, part);
  const ref = webhookString(branch, 'ref', part);
  if (
    !branchPattern.test(ref) ||
    ref.includes('..') ||
    ref.includes('//') ||
    ref.endsWith('/')
  )
    invalidWebhook(`Webhook ${part} is malformed`);
  const repo = branch.repo;
  const repository =
    repo === undefined || repo === null
      ? null
      : webhookString(
          webhookRecord(repo, `${part} repository`),
          'full_name',
          part,
        );
  return { ref, sha: webhookSha(branch, 'sha', part), repository };
}

function parsePullRequestPayload(
  payload: Record<string, unknown>,
  repository: WebhookRepository,
): PullRequestWebhookPayload {
  const number = webhookPositiveInteger(payload, 'number', 'pull request');
  const pullRequest = webhookRecord(
    payload.pull_request,
    'pull request payload',
  );
  if (
    webhookPositiveInteger(pullRequest, 'number', 'pull request payload') !==
    number
  )
    invalidWebhook('Webhook pull request number is inconsistent');
  const user = webhookRecord(pullRequest.user, 'pull request user');
  const body = pullRequest.body;
  if (body !== null && typeof body !== 'string')
    invalidWebhook('Webhook pull request payload is malformed');
  const state = webhookString(pullRequest, 'state', 'pull request payload');
  const title = webhookString(pullRequest, 'title', 'pull request payload');
  return {
    action: webhookString(payload, 'action', 'pull request'),
    number,
    pullRequest: {
      number,
      state,
      title,
      body,
      draft: optionalWebhookBoolean(
        pullRequest,
        'draft',
        'pull request payload',
      ),
      merged: optionalWebhookBoolean(
        pullRequest,
        'merged',
        'pull request payload',
      ),
      mergeCommitSha: optionalWebhookSha(
        pullRequest,
        'merge_commit_sha',
        'pull request payload',
      ),
      head: parsePullRequestBranch(pullRequest.head, 'pull request head'),
      base: parsePullRequestBranch(pullRequest.base, 'pull request base'),
      user: {
        id: webhookPositiveInteger(user, 'id', 'pull request user'),
        login: webhookLogin(user, 'login', 'pull request user'),
        type: webhookString(user, 'type', 'pull request user'),
      },
    },
    repository,
    sender: webhookActor(payload, 'sender', 'pull request sender'),
  };
}

function parseMergeGroupPayload(
  payload: Record<string, unknown>,
  repository: WebhookRepository,
): MergeGroupWebhookPayload {
  const mergeGroup = webhookRecord(payload.merge_group, 'merge group');
  return {
    action: webhookString(payload, 'action', 'merge group'),
    mergeGroup: {
      headRef: webhookRef(webhookString(mergeGroup, 'head_ref', 'merge group')),
      headSha: webhookSha(mergeGroup, 'head_sha', 'merge group'),
      baseRef: webhookRef(webhookString(mergeGroup, 'base_ref', 'merge group')),
      baseSha: webhookSha(mergeGroup, 'base_sha', 'merge group'),
    },
    repository,
    sender: webhookActor(payload, 'sender', 'merge group sender'),
  };
}

/**
 * Verify and parse one GitHub webhook delivery.
 *
 * The HMAC is checked over the exact raw body before JSON parsing. Delivery
 * IDs must be GitHub GUIDs, only the configured repository is accepted, and
 * only explicitly supported events are parsed.
 */
export function parseWebhookDelivery(
  options: ParseWebhookOptions,
): ParsedWebhookDelivery {
  const secret = webhookSecret(options.secret);
  const configured = parseRepository(options.repository).fullName;
  const deliveryId = readHeader(options.headers, 'x-github-delivery');
  if (!deliveryId)
    throw new WebhookVerificationError(
      'missing-header',
      'Missing X-GitHub-Delivery header',
    );
  const event = readHeader(options.headers, 'x-github-event');
  if (!event)
    throw new WebhookVerificationError(
      'missing-header',
      'Missing X-GitHub-Event header',
    );
  const signature = readHeader(options.headers, 'x-hub-signature-256');
  if (!signature)
    throw new WebhookVerificationError(
      'missing-header',
      'Missing X-Hub-Signature-256 header',
    );
  const body = rawBodyBuffer(options.rawBody);
  if (!verifyWebhookSignature(secret, body, signature))
    throw new WebhookVerificationError(
      'invalid-signature',
      'GitHub webhook signature verification failed',
    );
  if (!deliveryIdPattern.test(deliveryId))
    throw new WebhookVerificationError(
      'malformed-delivery',
      'GitHub webhook delivery ID is malformed',
    );
  const events = options.events ?? supportedWebhookEvents;
  if (!events.includes(event as WebhookEventName))
    throw new WebhookVerificationError(
      'unsupported-event',
      'GitHub webhook event is not supported',
    );
  let parsed: unknown;
  try {
    parsed = JSON.parse(body.toString('utf8'));
  } catch {
    throw new WebhookVerificationError(
      'malformed-payload',
      'GitHub webhook payload is not valid JSON',
    );
  }
  const payload = webhookRecord(parsed, 'payload');
  const repository = webhookRepository(payload, configured);
  if (event === 'push')
    return {
      deliveryId,
      event: 'push',
      payload: parsePushPayload(payload, repository),
    };
  if (event === 'issue_comment')
    return {
      deliveryId,
      event: 'issue_comment',
      payload: parseIssueCommentPayload(payload, repository),
    };
  if (event === 'pull_request')
    return {
      deliveryId,
      event: 'pull_request',
      payload: parsePullRequestPayload(payload, repository),
    };
  if (event === 'merge_group')
    return {
      deliveryId,
      event: 'merge_group',
      payload: parseMergeGroupPayload(payload, repository),
    };
  throw new WebhookVerificationError(
    'unsupported-event',
    'GitHub webhook event is not supported',
  );
}

// ============================================================================
// REST response validation
// ============================================================================

function record(value: unknown, part: string): Record<string, unknown> {
  if (typeof value !== 'object' || value === null || Array.isArray(value))
    throw new GitHubProtocolError(part);
  return value as Record<string, unknown>;
}

function stringField(
  value: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const field = value[key];
  if (typeof field !== 'string') throw new GitHubProtocolError(part);
  return field;
}

function nonEmptyStringField(
  value: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const field = stringField(value, key, part);
  if (field.length === 0) throw new GitHubProtocolError(part);
  return field;
}

function integerField(
  value: Record<string, unknown>,
  key: string,
  part: string,
  allowZero = false,
): number {
  const field = value[key];
  if (
    typeof field !== 'number' ||
    !Number.isSafeInteger(field) ||
    field < (allowZero ? 0 : 1)
  )
    throw new GitHubProtocolError(part);
  return field;
}

function booleanField(
  value: Record<string, unknown>,
  key: string,
  part: string,
): boolean {
  const field = value[key];
  if (typeof field !== 'boolean') throw new GitHubProtocolError(part);
  return field;
}

function arrayField(
  value: Record<string, unknown>,
  key: string,
  part: string,
): unknown[] {
  const field = value[key];
  if (!Array.isArray(field)) throw new GitHubProtocolError(part);
  return field;
}

function shaField(
  value: Record<string, unknown>,
  key: string,
  part: string,
): string {
  const field = stringField(value, key, part);
  if (!shaPattern.test(field)) throw new GitHubProtocolError(part);
  return field;
}

function assertSha(value: unknown, label: string): string {
  if (typeof value !== 'string' || !shaPattern.test(value))
    throw new GitHubConfigurationError(`${label} must be a Git object ID`);
  return value;
}

function normalizeBranch(value: unknown, label: string): string {
  if (
    typeof value !== 'string' ||
    value.length === 0 ||
    value.length > 255 ||
    !branchPattern.test(value) ||
    value.startsWith('/') ||
    value.endsWith('/') ||
    value.startsWith('.') ||
    value.includes('..') ||
    value.includes('//') ||
    value.endsWith('.lock')
  )
    throw new GitHubConfigurationError(`${label} is not a safe branch name`);
  return value;
}

function normalizeGitRef(value: unknown): string {
  if (typeof value !== 'string')
    throw new GitHubConfigurationError('Git reference is not a string');
  const ref = value.startsWith('refs/') ? value.slice(5) : value;
  if (
    !gitRefPattern.test(ref) ||
    ref.includes('..') ||
    ref.includes('//') ||
    ref.endsWith('/') ||
    ref.endsWith('.')
  )
    throw new GitHubConfigurationError('Git reference is not a safe ref');
  return ref;
}

function normalizeLogin(value: unknown): string {
  if (typeof value !== 'string' || !loginPattern.test(value))
    throw new GitHubConfigurationError('GitHub login is invalid');
  return value;
}

function normalizeRevision(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.length === 0 || value.length > 255)
    throw new GitHubConfigurationError(`${label} is not a safe revision`);
  if (shaPattern.test(value)) return value;
  const ref = value.startsWith('refs/') ? value.slice(5) : value;
  if (ref.startsWith('heads/') || ref.startsWith('tags/')) {
    if (
      !gitRefPattern.test(ref) ||
      ref.includes('..') ||
      ref.includes('//') ||
      ref.endsWith('/') ||
      ref.endsWith('.')
    )
      throw new GitHubConfigurationError(`${label} is not a safe Git ref`);
    return ref;
  }
  if (
    !branchPattern.test(ref) ||
    ref.startsWith('/') ||
    ref.startsWith('.') ||
    ref.includes('..') ||
    ref.includes('//') ||
    ref.endsWith('/') ||
    ref.endsWith('.lock')
  )
    throw new GitHubConfigurationError(`${label} is not a safe branch name`);
  return ref;
}

function parseActor(value: unknown, part: string): GitHubActor {
  const actor = record(value, part);
  const login = stringField(actor, 'login', part);
  if (!loginPattern.test(login)) throw new GitHubProtocolError(part);
  return {
    id: integerField(actor, 'id', part),
    login,
    type: stringField(actor, 'type', part),
  };
}

function parseNullableActor(value: unknown, part: string): GitHubActor | null {
  if (value === null || value === undefined) return null;
  return parseActor(value, part);
}

export interface GitHubRef {
  ref: string;
  nodeId: string | null;
  object: {
    type: string;
    sha: string;
  };
}

/** Branch/queue refs share the exact Git ref response shape. */
export type GitHubBranchRef = GitHubRef;

/** Pull-request identity from a merge queue entry; this is not a group SHA. */
export interface GitHubMergeQueueEntry {
  number: number;
  state: string;
  headRef: string;
  headSha: string;
  headRepository: string;
  baseRef: string;
  baseRepository: string;
  repository: string;
}

function parseRef(value: unknown): GitHubRef {
  const ref = record(value, 'git reference');
  const object = record(ref.object, 'git reference object');
  return {
    ref: stringField(ref, 'ref', 'git reference'),
    nodeId: typeof ref.node_id === 'string' ? ref.node_id : null,
    object: {
      type: stringField(object, 'type', 'git reference object'),
      sha: shaField(object, 'sha', 'git reference object'),
    },
  };
}

export interface GitHubCommitInfo {
  sha: string;
  message: string;
  treeSha: string;
  parents: string[];
}

function parseCommit(value: unknown): GitHubCommitInfo {
  const commit = record(value, 'commit');
  const inner = record(commit.commit, 'commit detail');
  const tree = record(inner.tree, 'commit tree');
  return {
    sha: shaField(commit, 'sha', 'commit'),
    message: stringField(inner, 'message', 'commit detail'),
    treeSha: shaField(tree, 'sha', 'commit tree'),
    parents: arrayField(commit, 'parents', 'commit parents').map((parent) =>
      shaField(record(parent, 'commit parent'), 'sha', 'commit parent'),
    ),
  };
}

export type GitHubComparisonStatus =
  'ahead' | 'behind' | 'diverged' | 'identical';

export interface GitHubComparison {
  status: GitHubComparisonStatus;
  aheadBy: number;
  behindBy: number;
  totalCommits: number;
}

const comparisonStatuses: readonly GitHubComparisonStatus[] = [
  'ahead',
  'behind',
  'diverged',
  'identical',
];

function parseComparison(value: unknown): GitHubComparison {
  const comparison = record(value, 'comparison');
  const status = stringField(comparison, 'status', 'comparison');
  if (!comparisonStatuses.includes(status as GitHubComparisonStatus))
    throw new GitHubProtocolError('comparison');
  return {
    status: status as GitHubComparisonStatus,
    aheadBy: integerField(comparison, 'ahead_by', 'comparison', true),
    behindBy: integerField(comparison, 'behind_by', 'comparison', true),
    totalCommits: integerField(comparison, 'total_commits', 'comparison', true),
  };
}

export interface GitHubPullRequestRef {
  ref: string;
  sha: string;
  repository: string | null;
}

export interface GitHubPullRequest {
  number: number;
  state: string;
  title: string;
  body: string | null;
  draft: boolean;
  merged: boolean;
  head: GitHubPullRequestRef;
  base: GitHubPullRequestRef;
  user: GitHubActor;
  htmlUrl: string;
  updatedAt: string;
}

function parsePullRequestBranchRef(
  value: unknown,
  part: string,
): GitHubPullRequestRef {
  const branch = record(value, part);
  const repository = branch.repo;
  return {
    ref: stringField(branch, 'ref', part),
    sha: shaField(branch, 'sha', part),
    repository:
      repository === null || repository === undefined
        ? null
        : stringField(
            record(repository, `${part} repository`),
            'full_name',
            part,
          ),
  };
}

function parsePullRequest(value: unknown): GitHubPullRequest {
  const pullRequest = record(value, 'pull request');
  const body = pullRequest.body;
  if (body !== null && typeof body !== 'string')
    throw new GitHubProtocolError('pull request');
  return {
    number: integerField(pullRequest, 'number', 'pull request'),
    state: stringField(pullRequest, 'state', 'pull request'),
    title: stringField(pullRequest, 'title', 'pull request'),
    body,
    draft:
      pullRequest.draft === undefined
        ? false
        : booleanField(pullRequest, 'draft', 'pull request'),
    merged:
      pullRequest.merged === undefined
        ? false
        : booleanField(pullRequest, 'merged', 'pull request'),
    head: parsePullRequestBranchRef(pullRequest.head, 'pull request head'),
    base: parsePullRequestBranchRef(pullRequest.base, 'pull request base'),
    user: parseActor(pullRequest.user, 'pull request user'),
    htmlUrl: stringField(pullRequest, 'html_url', 'pull request'),
    updatedAt: stringField(pullRequest, 'updated_at', 'pull request'),
  };
}

export interface GitHubIssueComment {
  id: number;
  body: string;
  user: GitHubActor;
  createdAt: string;
  updatedAt: string;
  htmlUrl: string;
}

function parseIssueComment(value: unknown): GitHubIssueComment {
  const comment = record(value, 'issue comment');
  return {
    id: integerField(comment, 'id', 'issue comment'),
    body: stringField(comment, 'body', 'issue comment'),
    user: parseActor(comment.user, 'issue comment user'),
    createdAt: stringField(comment, 'created_at', 'issue comment'),
    updatedAt: stringField(comment, 'updated_at', 'issue comment'),
    htmlUrl: stringField(comment, 'html_url', 'issue comment'),
  };
}

export type GitHubRepositoryPermissionLevel =
  'admin' | 'maintain' | 'write' | 'triage' | 'read';

const repositoryPermissionLevels: readonly GitHubRepositoryPermissionLevel[] = [
  'admin',
  'maintain',
  'write',
  'triage',
  'read',
];

export interface GitHubUserPermissions {
  admin: boolean;
  maintain: boolean;
  push: boolean;
  triage: boolean;
  pull: boolean;
}

export interface GitHubRepositoryPermission {
  /**
   * Legacy coarse permission. GitHub collapses `maintain` to `write` here, so
   * this field must not by itself decide maintainer authorization.
   */
  permission: GitHubRepositoryPermissionLevel;
  /** Effective role name, including a custom role name when one is assigned. */
  roleName: string | null;
  user: GitHubActor | null;
  /** Boolean role flags returned on `user.permissions`. */
  userPermissions: GitHubUserPermissions | null;
  /** Complete response body, preserved for audit and forward compatibility. */
  raw: Readonly<Record<string, unknown>>;
}

function parseUserPermissions(value: unknown): GitHubUserPermissions | null {
  if (value === null || value === undefined) return null;
  const permissions = record(value, 'user permissions');
  const flag = (key: keyof GitHubUserPermissions): boolean =>
    permissions[key] === undefined
      ? false
      : booleanField(permissions, key, 'user permissions');
  return {
    admin: flag('admin'),
    maintain: flag('maintain'),
    push: flag('push'),
    triage: flag('triage'),
    pull: flag('pull'),
  };
}

function parseRepositoryPermission(value: unknown): GitHubRepositoryPermission {
  const permission = record(value, 'repository permission');
  const level = stringField(permission, 'permission', 'repository permission');
  if (
    !repositoryPermissionLevels.includes(
      level as GitHubRepositoryPermissionLevel,
    )
  )
    throw new GitHubProtocolError('repository permission');
  const roleName = permission.role_name;
  if (
    roleName !== undefined &&
    roleName !== null &&
    typeof roleName !== 'string'
  )
    throw new GitHubProtocolError('repository permission');
  let userPermissions: GitHubUserPermissions | null = null;
  const user = permission.user;
  if (user !== null && user !== undefined) {
    const parsedUser = record(user, 'repository permission user');
    userPermissions = parseUserPermissions(parsedUser.permissions);
  }
  return {
    permission: level as GitHubRepositoryPermissionLevel,
    roleName: typeof roleName === 'string' ? roleName : null,
    user: parseNullableActor(user, 'repository permission user'),
    userPermissions,
    raw: permission,
  };
}

/**
 * Whether a collaborator-permission response proves repository `maintain` or
 * `admin` access.
 *
 * GitHub's legacy `permission` value maps `maintain` to `write`, so it is not
 * sufficient. The effective `role_name` or the authoritative boolean
 * `user.permissions` flags must show maintainer access. Custom role names are
 * never inferred to be equivalent; only the returned flags can qualify them.
 */
export function isMaintainerPermission(
  permission: GitHubRepositoryPermission,
): boolean {
  if (!permission.user) return false;
  if (permission.roleName === 'maintain' || permission.roleName === 'admin')
    return true;
  return (
    permission.userPermissions?.maintain === true ||
    permission.userPermissions?.admin === true
  );
}

export type GitHubCheckStatus = 'queued' | 'in_progress' | 'completed';
export type GitHubCheckConclusion =
  | 'action_required'
  | 'cancelled'
  | 'failure'
  | 'neutral'
  | 'success'
  | 'skipped'
  | 'stale'
  | 'timed_out';

const checkStatuses: readonly GitHubCheckStatus[] = [
  'queued',
  'in_progress',
  'completed',
];
const checkConclusions: readonly GitHubCheckConclusion[] = [
  'action_required',
  'cancelled',
  'failure',
  'neutral',
  'success',
  'skipped',
  'stale',
  'timed_out',
];

export interface GitHubCheckOutput {
  title: string;
  summary: string;
  text?: string;
}

export interface GitHubCheckRunInput {
  name: string;
  headSha: string;
  status: GitHubCheckStatus;
  conclusion?: GitHubCheckConclusion | null;
  detailsUrl?: string;
  externalId?: string;
  output?: GitHubCheckOutput;
  startedAt?: string;
  completedAt?: string;
}

export interface GitHubCheckRunUpdate {
  status: GitHubCheckStatus;
  conclusion?: GitHubCheckConclusion | null;
  detailsUrl?: string;
  externalId?: string;
  output?: GitHubCheckOutput;
  startedAt?: string;
  completedAt?: string;
}

export interface GitHubCheckRun {
  id: number;
  name: string;
  headSha: string;
  status: string;
  conclusion: string | null;
  htmlUrl: string;
  appId: number | null;
  output: GitHubCheckOutput | null;
}

function parseCheckOutput(value: unknown): GitHubCheckOutput | null {
  if (value === null || value === undefined) return null;
  const output = record(value, 'check run output');
  // GitHub Actions check runs commonly report null title/summary. Those
  // fields are optional in check-run output; only a wrong non-null type is
  // invalid.
  return {
    title:
      output.title === null || output.title === undefined
        ? ''
        : stringField(output, 'title', 'check run output'),
    summary:
      output.summary === null || output.summary === undefined
        ? ''
        : stringField(output, 'summary', 'check run output'),
    text: typeof output.text === 'string' ? output.text : undefined,
  };
}

function parseCheckRun(value: unknown): GitHubCheckRun {
  const checkRun = record(value, 'check run');
  const app = checkRun.app;
  return {
    id: integerField(checkRun, 'id', 'check run'),
    name: stringField(checkRun, 'name', 'check run'),
    headSha: shaField(checkRun, 'head_sha', 'check run'),
    status: stringField(checkRun, 'status', 'check run'),
    conclusion:
      checkRun.conclusion === null || checkRun.conclusion === undefined
        ? null
        : stringField(checkRun, 'conclusion', 'check run'),
    htmlUrl: stringField(checkRun, 'html_url', 'check run'),
    appId:
      app === null || app === undefined
        ? null
        : integerField(record(app, 'check run app'), 'id', 'check run app'),
    output: parseCheckOutput(checkRun.output),
  };
}

function validateCheckTransition(
  status: GitHubCheckStatus,
  conclusion: GitHubCheckConclusion | null | undefined,
): void {
  if (!checkStatuses.includes(status))
    throw new GitHubConfigurationError('GitHub check run status is invalid');
  if (conclusion !== undefined && conclusion !== null) {
    if (!checkConclusions.includes(conclusion))
      throw new GitHubConfigurationError(
        'GitHub check run conclusion is invalid',
      );
    if (status !== 'completed')
      throw new GitHubConfigurationError(
        'A GitHub check run conclusion requires completed status',
      );
  }
  if (
    status === 'completed' &&
    (conclusion === undefined || conclusion === null)
  )
    throw new GitHubConfigurationError(
      'A completed GitHub check run requires a conclusion',
    );
}

// ============================================================================
// Client
// ============================================================================

type HttpMethod = 'GET' | 'POST' | 'PATCH';

interface InstallationTokenState {
  value: string;
  expiresAtMs: number;
  refreshAtMs: number;
}

interface InstallationTokenResponse {
  token: string;
  expiresAtMs: number;
  refreshAtMs: number;
}

function parseRateLimit(headers: GitHubResponseHeaders): GitHubRateLimitInfo {
  const integerHeader = (name: string): number | null => {
    const raw = headers.get(name);
    if (!raw || !/^[0-9]+(?![\s\S])/.test(raw)) return null;
    const parsed = Number(raw);
    return Number.isSafeInteger(parsed) ? parsed : null;
  };
  const reset = integerHeader('x-ratelimit-reset');
  const resetDate = reset === null ? null : new Date(reset * 1000);
  const retryAfterRaw = headers.get('retry-after');
  let retryAfterSeconds: number | null = null;
  if (retryAfterRaw && /^[0-9]+(?![\s\S])/.test(retryAfterRaw)) {
    const parsed = Number(retryAfterRaw);
    if (Number.isSafeInteger(parsed)) retryAfterSeconds = parsed;
  }
  return {
    limit: integerHeader('x-ratelimit-limit'),
    remaining: integerHeader('x-ratelimit-remaining'),
    resetAt:
      resetDate && Number.isFinite(resetDate.getTime())
        ? resetDate.toISOString()
        : null,
    retryAfterSeconds,
  };
}

function permissionSatisfies(
  actual: unknown,
  required: InstallationPermissionLevel,
): boolean {
  if (actual === 'admin') return true;
  if (actual === 'write') return required !== 'admin';
  if (actual === 'read') return required === 'read';
  return false;
}

const installationPermissionLimits: Record<
  string,
  InstallationPermissionLevel
> = INSTALLATION_PERMISSIONS;

function validateInstallationPermissions(value: unknown): void {
  const permissions = record(value, 'installation token permissions');
  for (const [name, required] of Object.entries(INSTALLATION_PERMISSIONS)) {
    if (!(name in permissions))
      throw new GitHubConfigurationError(
        'GitHub App installation token is missing a required permission',
      );
    if (
      !permissionSatisfies(
        permissions[name],
        required as InstallationPermissionLevel,
      )
    )
      throw new GitHubConfigurationError(
        'GitHub App installation token permissions are insufficient',
      );
  }
  for (const [name, level] of Object.entries(permissions)) {
    const required = installationPermissionLimits[name];
    if (!required)
      throw new GitHubConfigurationError(
        'GitHub App installation token granted an unexpected permission',
      );
    if (!permissionSatisfies(level, required))
      throw new GitHubConfigurationError(
        'GitHub App installation token permissions are insufficient',
      );
  }
}

function validateInstallationToken(
  value: unknown,
  now: number,
  repository: string,
): InstallationTokenResponse {
  const token = record(value, 'installation token');
  const secret = nonEmptyStringField(token, 'token', 'installation token');
  if (!/^[A-Za-z0-9_.-]{8,4096}(?![\s\S])/.test(secret))
    throw new GitHubProtocolError('installation token');
  const expiresAtRaw = nonEmptyStringField(
    token,
    'expires_at',
    'installation token',
  );
  const expiresAtMs = Date.parse(expiresAtRaw);
  if (!Number.isFinite(expiresAtMs) || expiresAtMs <= now)
    throw new GitHubProtocolError('installation token expiry');
  if (expiresAtMs - now > 2 * 60 * 60 * 1000)
    throw new GitHubProtocolError('installation token lifetime');
  const repositories = arrayField(token, 'repositories', 'installation token');
  if (repositories.length !== 1)
    throw new GitHubConfigurationError(
      'GitHub App installation token is not scoped to exactly one repository',
    );
  const scoped = stringField(
    record(repositories[0], 'installation token repository'),
    'full_name',
    'installation token repository',
  );
  if (scoped.toLowerCase() !== repository.toLowerCase())
    throw new GitHubConfigurationError(
      'GitHub App installation token is not scoped to the configured repository',
    );
  if (!('permissions' in token))
    throw new GitHubConfigurationError(
      'GitHub App installation token did not report its permissions',
    );
  validateInstallationPermissions(token.permissions);
  const lifetime = expiresAtMs - now;
  const refreshAtMs = expiresAtMs - Math.min(300_000, Math.floor(lifetime / 4));
  return { token: secret, expiresAtMs, refreshAtMs };
}

function withPage(path: string, page: number): string {
  const url = new URL(path, GITHUB_API_ORIGIN);
  url.searchParams.set('per_page', '100');
  url.searchParams.set('page', String(page));
  return `${url.pathname}${url.search}`;
}

function queryPath(
  path: string,
  params: Record<string, string | number | undefined>,
): string {
  const url = new URL(path, GITHUB_API_ORIGIN);
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined) url.searchParams.set(key, String(value));
  }
  return `${url.pathname}${url.search}`;
}

/**
 * GitHub App client for exactly one repository.
 *
 * Every REST path is derived from the configured repository and checked
 * against the fixed API origin; callers cannot supply hosts or URLs.
 */
export class GitHubPromotionClient {
  readonly repository: string;

  private readonly appId: number;
  private readonly installationId: number;
  private readonly privateKey: KeyObject;
  private readonly owner: string;
  private readonly name: string;
  private readonly fetchImpl: GitHubFetch;
  private readonly nowFn: () => number;
  private token: InstallationTokenState | null = null;
  private tokenInFlight: Promise<string> | null = null;

  constructor(config: GitHubPromotionConfig) {
    if (typeof config !== 'object' || config === null)
      throw new GitHubConfigurationError(
        'GitHub App configuration is not an object',
      );
    this.appId = positiveInteger(config.appId, 'App ID');
    this.installationId = positiveInteger(
      config.installationId,
      'installation ID',
    );
    this.privateKey = parsePrivateKey(config.privateKeyPem);
    const repository = parseRepository(config.repository);
    this.repository = repository.fullName;
    this.owner = repository.owner;
    this.name = repository.name;
    const fetchImpl =
      config.fetch ?? ((url, init) => globalThis.fetch(url, init));
    if (typeof fetchImpl !== 'function')
      throw new GitHubConfigurationError(
        'GitHub fetch implementation is missing',
      );
    this.fetchImpl = fetchImpl;
    this.nowFn = config.now ?? Date.now;
  }

  private repoPath(suffix: string): string {
    return `/repos/${this.owner}/${this.name}${suffix}`;
  }

  private async graphqlRequest(
    query: string,
    variables: Record<string, string>,
  ): Promise<unknown> {
    const url = new URL('/graphql', GITHUB_API_ORIGIN);
    if (url.origin !== GITHUB_API_ORIGIN)
      throw new GitHubConfigurationError('Rejected unsafe GitHub API path');
    const token = await this.installationToken();
    let response: GitHubFetchResponse;
    try {
      response = await this.fetchImpl(url.toString(), {
        method: 'POST',
        headers: {
          accept: 'application/vnd.github+json',
          authorization: `Bearer ${token}`,
          'content-type': 'application/json',
          'user-agent': 'aidans-patches-insights-promotion',
          'x-github-api-version': GITHUB_API_VERSION,
        },
        body: JSON.stringify({ query, variables }),
      });
    } catch {
      throw new GitHubTransportError('POST', url.pathname);
    }
    if (response.status < 200 || response.status >= 300)
      this.fail('POST', url, response);
    const envelope = record(
      await this.parseJson(response, 'graphql response'),
      'graphql response',
    );
    if (envelope.errors !== undefined)
      throw new GitHubProtocolError('graphql response');
    return envelope.data;
  }

  private repositoryApiUrl(path: string): URL {
    let url: URL;
    try {
      url = new URL(path, GITHUB_API_ORIGIN);
    } catch {
      throw new GitHubConfigurationError('Rejected unsafe GitHub API path');
    }
    const prefix = `/repos/${this.owner}/${this.name}/`;
    let unsafeCharacter = false;
    for (const character of path) {
      const code = character.codePointAt(0) ?? 0;
      if (code <= 0x20 || code === 0x7f || character.trim() === '') {
        unsafeCharacter = true;
        break;
      }
    }
    if (
      url.origin !== GITHUB_API_ORIGIN ||
      !url.pathname.startsWith(prefix) ||
      !path.startsWith('/repos/') ||
      path.includes('\\') ||
      path.includes('://') ||
      unsafeCharacter
    )
      throw new GitHubConfigurationError('Rejected unsafe GitHub API path');
    return url;
  }

  private tokenApiUrl(): URL {
    const url = new URL(
      `/app/installations/${this.installationId}/access_tokens`,
      GITHUB_API_ORIGIN,
    );
    if (url.origin !== GITHUB_API_ORIGIN)
      throw new GitHubConfigurationError('Rejected unsafe GitHub API path');
    return url;
  }

  private async parseJson(
    response: GitHubFetchResponse,
    part: string,
  ): Promise<unknown> {
    let text: string;
    try {
      text = await response.text();
    } catch {
      throw new GitHubProtocolError(part);
    }
    if (text.length === 0) return undefined;
    try {
      return JSON.parse(text) as unknown;
    } catch {
      throw new GitHubProtocolError(part);
    }
  }

  private fail(method: string, url: URL, response: GitHubFetchResponse): never {
    const rateLimit = parseRateLimit(response.headers);
    if (
      response.status === 429 ||
      (response.status === 403 && rateLimit.remaining === 0)
    )
      throw new GitHubRateLimitError(
        method,
        url.pathname,
        response.status,
        rateLimit,
      );
    throw new GitHubApiError(method, url.pathname, response.status, rateLimit);
  }

  private async request(
    method: HttpMethod,
    path: string,
    body?: unknown,
  ): Promise<unknown> {
    const url = this.repositoryApiUrl(path);
    const token = await this.installationToken();
    const headers: Record<string, string> = {
      accept: 'application/vnd.github+json',
      authorization: `Bearer ${token}`,
      'user-agent': 'aidans-patches-insights-promotion',
      'x-github-api-version': GITHUB_API_VERSION,
    };
    if (body !== undefined) headers['content-type'] = 'application/json';
    let response: GitHubFetchResponse;
    try {
      response = await this.fetchImpl(url.toString(), {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
      });
    } catch {
      throw new GitHubTransportError(method, url.pathname);
    }
    if (response.status < 200 || response.status >= 300)
      this.fail(method, url, response);
    return this.parseJson(response, 'response');
  }

  private async requestApp(
    method: 'POST',
    url: URL,
    jwt: string,
    body: unknown,
  ): Promise<unknown> {
    const headers: Record<string, string> = {
      accept: 'application/vnd.github+json',
      authorization: `Bearer ${jwt}`,
      'content-type': 'application/json',
      'user-agent': 'aidans-patches-insights-promotion',
      'x-github-api-version': GITHUB_API_VERSION,
    };
    let response: GitHubFetchResponse;
    try {
      response = await this.fetchImpl(url.toString(), {
        method,
        headers,
        body: JSON.stringify(body),
      });
    } catch {
      throw new GitHubTransportError(method, url.pathname);
    }
    if (response.status < 200 || response.status >= 300)
      this.fail(method, url, response);
    return this.parseJson(response, 'installation token');
  }

  /** Return a cached, short-lived installation token scoped to this repository. */
  async installationToken(): Promise<string> {
    const now = currentMilliseconds(this.nowFn());
    if (this.token && now < this.token.refreshAtMs) return this.token.value;
    if (!this.tokenInFlight) {
      this.tokenInFlight = this.issueInstallationToken(now).finally(() => {
        this.tokenInFlight = null;
      });
    }
    return this.tokenInFlight;
  }

  private async issueInstallationToken(now: number): Promise<string> {
    const jwt = signAppJwt(this.appId, this.privateKey, now);
    const url = this.tokenApiUrl();
    const data = await this.requestApp('POST', url, jwt, {
      // GitHub expects bare repository names within the installation; the
      // full owner/name is used only to verify the token response scope.
      repositories: [this.name],
      permissions: INSTALLATION_PERMISSIONS,
    });
    const token = validateInstallationToken(data, now, this.repository);
    this.token = {
      value: token.token,
      expiresAtMs: token.expiresAtMs,
      refreshAtMs: token.refreshAtMs,
    };
    return token.token;
  }

  // --------------------------------------------------------------------------
  // References and commits
  // --------------------------------------------------------------------------

  async getRef(ref: string): Promise<GitHubRef> {
    const value = normalizeGitRef(ref);
    return parseRef(
      await this.request('GET', this.repoPath(`/git/ref/${value}`)),
    );
  }

  async getBranchHead(branch: string): Promise<GitHubRef> {
    return this.getRef(`heads/${normalizeBranch(branch, 'Branch')}`);
  }

  /**
   * Read every queue entry without deduplicating it. A queue entry's pull
   * request identifies its source, not the synthetic merge-group commit.
   */
  async getMergeQueueEntries(
    branch: string,
  ): Promise<readonly GitHubMergeQueueEntry[]> {
    const base = normalizeBranch(branch, 'Merge queue branch');
    const result: GitHubMergeQueueEntry[] = [];
    let cursor: string | null = null;
    for (let page = 0; page < MERGE_QUEUE_MAX_PAGES; page += 1) {
      const data = record(
        await this.graphqlRequest(
          `query($owner: String!, $name: String!, $branch: String!, $cursor: String) {
            repository(owner: $owner, name: $name) {
              mergeQueue(branch: $branch) {
                entries(first: 100, after: $cursor) {
                  nodes {
                    pullRequest {
                      number state headRefName headRefOid baseRefName
                      headRepository { nameWithOwner }
                      baseRepository { nameWithOwner }
                      repository { nameWithOwner }
                    }
                  }
                  pageInfo { hasNextPage endCursor }
                }
              }
            }
          }`,
          {
            owner: this.owner,
            name: this.name,
            branch: base,
            ...(cursor === null ? {} : { cursor }),
          },
        ),
        'graphql data',
      );
      const repository = record(data.repository, 'graphql repository');
      const mergeQueue = repository.mergeQueue;
      if (mergeQueue === null || mergeQueue === undefined)
        throw new GitHubProtocolError('merge queue unavailable');
      const entries = record(
        record(mergeQueue, 'merge queue').entries,
        'merge queue entries',
      );
      for (const node of arrayField(entries, 'nodes', 'merge queue entries')) {
        const pr = record(
          record(node, 'merge queue entry').pullRequest,
          'queued pull request',
        );
        const repoName = (value: unknown) =>
          nonEmptyStringField(
            record(value, 'queued pull request repository'),
            'nameWithOwner',
            'queued pull request repository',
          );
        result.push({
          number: integerField(pr, 'number', 'queued pull request'),
          state: nonEmptyStringField(pr, 'state', 'queued pull request'),
          headRef: nonEmptyStringField(
            pr,
            'headRefName',
            'queued pull request',
          ),
          headSha: shaField(pr, 'headRefOid', 'queued pull request'),
          headRepository: repoName(pr.headRepository),
          baseRef: nonEmptyStringField(
            pr,
            'baseRefName',
            'queued pull request',
          ),
          baseRepository: repoName(pr.baseRepository),
          repository: repoName(pr.repository),
        });
      }
      const pageInfo = record(entries.pageInfo, 'merge queue page info');
      if (!booleanField(pageInfo, 'hasNextPage', 'merge queue page info'))
        return result;
      const endCursor = pageInfo.endCursor;
      if (
        typeof endCursor !== 'string' ||
        endCursor.length === 0 ||
        endCursor === cursor
      )
        throw new GitHubProtocolError('merge queue pagination');
      cursor = endCursor;
    }
    throw new GitHubProtocolError('merge queue pagination');
  }

  async getCommit(sha: string): Promise<GitHubCommitInfo> {
    return parseCommit(
      await this.request(
        'GET',
        this.repoPath(`/commits/${assertSha(sha, 'Commit SHA')}`),
      ),
    );
  }

  async compareCommits(base: string, head: string): Promise<GitHubComparison> {
    const baseValue = normalizeRevision(base, 'Comparison base');
    const headValue = normalizeRevision(head, 'Comparison head');
    return parseComparison(
      await this.request(
        'GET',
        this.repoPath(`/compare/${baseValue}...${headValue}`),
      ),
    );
  }

  // --------------------------------------------------------------------------
  // Pull requests and comments
  // --------------------------------------------------------------------------

  async listPullRequests(
    query: {
      state?: 'open' | 'closed' | 'all';
      head?: string;
      base?: string;
    } = {},
  ): Promise<GitHubPullRequest[]> {
    const state = query.state ?? 'open';
    if (state !== 'open' && state !== 'closed' && state !== 'all')
      throw new GitHubConfigurationError('Pull request state is invalid');
    const params: Record<string, string> = { state };
    if (query.head)
      params.head = `${this.owner}:${normalizeBranch(query.head, 'Head branch')}`;
    if (query.base) params.base = normalizeBranch(query.base, 'Base branch');
    return this.paginate(
      queryPath(this.repoPath('/pulls'), params),
      parsePullRequest,
    );
  }

  async getPullRequest(number: number): Promise<GitHubPullRequest> {
    const id = positiveInteger(number, 'pull request number');
    return parsePullRequest(
      await this.request('GET', this.repoPath(`/pulls/${id}`)),
    );
  }

  async createPullRequest(input: {
    title: string;
    head: string;
    base: string;
    body: string;
    draft?: boolean;
  }): Promise<GitHubPullRequest> {
    const title = nonEmptyString(input.title, 'Pull request title');
    const head = normalizeBranch(input.head, 'Head branch');
    const base = normalizeBranch(input.base, 'Base branch');
    if (head === base)
      throw new GitHubConfigurationError(
        'Pull request head and base must differ',
      );
    if (typeof input.body !== 'string')
      throw new GitHubConfigurationError('Pull request body must be a string');
    if (input.draft !== undefined && typeof input.draft !== 'boolean')
      throw new GitHubConfigurationError('Pull request draft flag is invalid');
    return parsePullRequest(
      await this.request('POST', this.repoPath('/pulls'), {
        title,
        head,
        base,
        body: input.body,
        draft: input.draft ?? false,
      }),
    );
  }

  async updatePullRequest(
    number: number,
    patch: { title?: string; body?: string },
  ): Promise<GitHubPullRequest> {
    const id = positiveInteger(number, 'pull request number');
    const body: Record<string, string> = {};
    if (patch.title !== undefined) {
      body.title = nonEmptyString(patch.title, 'Pull request title');
    }
    if (patch.body !== undefined) {
      if (typeof patch.body !== 'string')
        throw new GitHubConfigurationError(
          'Pull request body must be a string',
        );
      body.body = patch.body;
    }
    if (Object.keys(body).length === 0)
      throw new GitHubConfigurationError(
        'Pull request update has no supported fields',
      );
    return parsePullRequest(
      await this.request('PATCH', this.repoPath(`/pulls/${id}`), body),
    );
  }

  async listPullRequestComments(number: number): Promise<GitHubIssueComment[]> {
    const id = positiveInteger(number, 'pull request number');
    return this.paginate(
      this.repoPath(`/issues/${id}/comments`),
      parseIssueComment,
    );
  }

  async getIssueComment(commentId: number): Promise<GitHubIssueComment> {
    const id = positiveInteger(commentId, 'comment ID');
    return parseIssueComment(
      await this.request('GET', this.repoPath(`/issues/comments/${id}`)),
    );
  }

  async createPullRequestComment(
    number: number,
    body: string,
  ): Promise<GitHubIssueComment> {
    const id = positiveInteger(number, 'pull request number');
    if (typeof body !== 'string')
      throw new GitHubConfigurationError('Comment body must be a string');
    return parseIssueComment(
      await this.request('POST', this.repoPath(`/issues/${id}/comments`), {
        body,
      }),
    );
  }

  async updateIssueComment(
    commentId: number,
    body: string,
  ): Promise<GitHubIssueComment> {
    const id = positiveInteger(commentId, 'comment ID');
    if (typeof body !== 'string')
      throw new GitHubConfigurationError('Comment body must be a string');
    return parseIssueComment(
      await this.request('PATCH', this.repoPath(`/issues/comments/${id}`), {
        body,
      }),
    );
  }

  /**
   * Create or update the single comment carrying `marker` on a pull request.
   *
   * Only comments authored by the configured trusted App bot are eligible:
   * the immutable numeric user ID must match and `user.type` must be `Bot`.
   * A foreign commenter's marker is ignored. If the trusted bot itself has
   * more than one marker comment, the operation fails closed instead of
   * choosing one.
   */
  async upsertPullRequestComment(
    number: number,
    marker: string,
    body: string,
    trustedBotUserId: number,
  ): Promise<{ comment: GitHubIssueComment; created: boolean }> {
    const id = positiveInteger(number, 'pull request number');
    const tag = nonEmptyString(marker, 'Comment marker');
    const botId = positiveInteger(trustedBotUserId, 'trusted bot user ID');
    if (!body.includes(tag))
      throw new GitHubConfigurationError(
        'Comment body must contain its marker',
      );
    const comments = await this.listPullRequestComments(id);
    const owned = comments.filter(
      (comment) =>
        comment.user.id === botId &&
        comment.user.type === 'Bot' &&
        comment.body.includes(tag),
    );
    if (owned.length > 1)
      throw new GitHubConfigurationError(
        'Multiple trusted bot comments carry the promotion marker',
      );
    const existing = owned[0];
    if (existing)
      return {
        comment: await this.updateIssueComment(existing.id, body),
        created: false,
      };
    return {
      comment: await this.createPullRequestComment(id, body),
      created: true,
    };
  }

  // --------------------------------------------------------------------------
  // Permissions
  // --------------------------------------------------------------------------

  /**
   * Read the complete collaborator-permission response for a login.
   *
   * The endpoint is permitted for the installation token. Callers must use
   * `isMaintainerPermission` (or inspect `roleName`/`userPermissions`) rather
   * than the legacy `permission` value, which collapses `maintain` to `write`.
   */
  async getRepositoryPermission(
    login: string,
  ): Promise<GitHubRepositoryPermission> {
    const user = normalizeLogin(login);
    return parseRepositoryPermission(
      await this.request(
        'GET',
        this.repoPath(`/collaborators/${encodeURIComponent(user)}/permission`),
      ),
    );
  }

  // --------------------------------------------------------------------------
  // Checks
  // --------------------------------------------------------------------------

  private checkBody(input: GitHubCheckRunUpdate): Record<string, unknown> {
    validateCheckTransition(input.status, input.conclusion);
    const body: Record<string, unknown> = { status: input.status };
    if (input.conclusion !== undefined && input.conclusion !== null)
      body.conclusion = input.conclusion;
    if (input.detailsUrl !== undefined)
      body.details_url = nonEmptyString(
        input.detailsUrl,
        'Check run details URL',
      );
    if (input.externalId !== undefined)
      body.external_id = nonEmptyString(
        input.externalId,
        'Check run external ID',
      );
    if (input.output !== undefined)
      body.output = {
        title: nonEmptyString(input.output.title, 'Check run output title'),
        summary: nonEmptyString(
          input.output.summary,
          'Check run output summary',
        ),
        ...(input.output.text === undefined ? {} : { text: input.output.text }),
      };
    if (input.startedAt !== undefined)
      body.started_at = nonEmptyString(input.startedAt, 'Check run start time');
    if (input.completedAt !== undefined)
      body.completed_at = nonEmptyString(
        input.completedAt,
        'Check run completion time',
      );
    return body;
  }

  async createCheckRun(input: GitHubCheckRunInput): Promise<GitHubCheckRun> {
    const name = nonEmptyString(input.name, 'Check run name');
    const headSha = assertSha(input.headSha, 'Check run head SHA');
    const body = {
      name,
      head_sha: headSha,
      ...this.checkBody(input),
    };
    return parseCheckRun(
      await this.request('POST', this.repoPath('/check-runs'), body),
    );
  }

  async updateCheckRun(
    checkRunId: number,
    update: GitHubCheckRunUpdate,
  ): Promise<GitHubCheckRun> {
    const id = positiveInteger(checkRunId, 'check run ID');
    return parseCheckRun(
      await this.request(
        'PATCH',
        this.repoPath(`/check-runs/${id}`),
        this.checkBody(update),
      ),
    );
  }

  async listCheckRuns(
    ref: string,
    checkName?: string,
  ): Promise<GitHubCheckRun[]> {
    const value = normalizeRevision(ref, 'Check run ref');
    const params: Record<string, string> = { filter: 'latest' };
    if (checkName !== undefined)
      params.check_name = nonEmptyString(checkName, 'Check run name');
    const runs: GitHubCheckRun[] = [];
    for (let page = 1; page <= 20; page += 1) {
      const data = record(
        await this.request(
          'GET',
          queryPath(this.repoPath(`/commits/${value}/check-runs`), {
            ...params,
            per_page: 100,
            page,
          }),
        ),
        'check runs',
      );
      const pageRuns = arrayField(data, 'check_runs', 'check runs').map(
        parseCheckRun,
      );
      runs.push(...pageRuns);
      if (pageRuns.length < 100) return runs;
    }
    throw new GitHubProtocolError('check run pagination');
  }

  /**
   * The newest check run with this name and head SHA owned by this GitHub App.
   * Other apps' runs with the same name are never updated.
   */
  async findCheckRun(
    headSha: string,
    name: string,
  ): Promise<GitHubCheckRun | null> {
    const sha = assertSha(headSha, 'Check run head SHA');
    const checkName = nonEmptyString(name, 'Check run name');
    const runs = await this.listCheckRuns(sha, checkName);
    const owned = runs.filter(
      (run) => run.name === checkName && run.appId === this.appId,
    );
    if (owned.length === 0) return null;
    return owned.reduce((latest, run) => (run.id > latest.id ? run : latest));
  }

  async upsertCheckRun(
    input: GitHubCheckRunInput,
  ): Promise<{ checkRun: GitHubCheckRun; created: boolean }> {
    const existing = await this.findCheckRun(input.headSha, input.name);
    if (existing)
      return {
        checkRun: await this.updateCheckRun(existing.id, {
          status: input.status,
          conclusion: input.conclusion,
          detailsUrl: input.detailsUrl,
          externalId: input.externalId,
          output: input.output,
          startedAt: input.startedAt,
          completedAt: input.completedAt,
        }),
        created: false,
      };
    return { checkRun: await this.createCheckRun(input), created: true };
  }

  // --------------------------------------------------------------------------
  // Promotion dashboard
  // --------------------------------------------------------------------------

  /**
   * Reuse the single open `dev`→`main` dashboard pull request, creating it
   * only when absent and leaving it untouched when the rendered title and body
   * already match.
   */
  async ensurePromotionDashboard(input: {
    title: string;
    body: string;
    draft?: boolean;
  }): Promise<{
    pullRequest: GitHubPullRequest;
    created: boolean;
    updated: boolean;
  }> {
    const title = nonEmptyString(input.title, 'Dashboard title');
    if (typeof input.body !== 'string')
      throw new GitHubConfigurationError('Dashboard body must be a string');
    if (input.draft !== undefined && typeof input.draft !== 'boolean')
      throw new GitHubConfigurationError('Dashboard draft flag is invalid');
    const matches = await this.listPullRequests({
      state: 'open',
      head: PROMOTION_CANDIDATE_BRANCH,
      base: PROMOTION_BASE_BRANCH,
    });
    if (matches.length > 1)
      throw new GitHubConfigurationError(
        'Multiple open promotion dashboard pull requests exist',
      );
    const existing = matches[0];
    if (existing) {
      if (existing.title === title && existing.body === input.body)
        return { pullRequest: existing, created: false, updated: false };
      const pullRequest = await this.updatePullRequest(existing.number, {
        title,
        body: input.body,
      });
      return { pullRequest, created: false, updated: true };
    }
    const pullRequest = await this.createPullRequest({
      title,
      head: PROMOTION_CANDIDATE_BRANCH,
      base: PROMOTION_BASE_BRANCH,
      body: input.body,
      draft: input.draft,
    });
    return { pullRequest, created: true, updated: false };
  }

  private async paginate<T>(
    path: string,
    parse: (value: unknown) => T,
  ): Promise<T[]> {
    const items: T[] = [];
    for (let page = 1; page <= 20; page += 1) {
      const data = await this.request('GET', withPage(path, page));
      if (!Array.isArray(data))
        throw new GitHubProtocolError('paginated response');
      for (const item of data) items.push(parse(item));
      if (data.length < 100) return items;
    }
    throw new GitHubProtocolError('paginated response length');
  }
}

function nonEmptyString(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.length === 0)
    throw new GitHubConfigurationError(`${label} must be a non-empty string`);
  return value;
}
