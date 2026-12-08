import { describe, expect, test } from 'bun:test';
import { createHmac, generateKeyPairSync } from 'node:crypto';
import {
  chmodSync,
  mkdirSync,
  mkdtempSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  PROMOTION_BASE_BRANCH,
  PROMOTION_CANDIDATE_BRANCH,
  PROMOTION_CHECK_NAME,
} from './promotion-github';
import type {
  GitHubCheckRun,
  GitHubCheckRunInput,
  GitHubCommitInfo,
  GitHubIssueComment,
  GitHubMergeQueueEntry,
  GitHubPullRequest,
  GitHubRepositoryPermission,
} from './promotion-github';
import {
  PROMOTION_ATTRIBUTION_VERSION,
  PromotionApp,
  parsePromotionApprovalCommand,
  promotionApprovalCommand,
  type PromotionCurrentStateResolver,
  type PromotionPrerequisiteResolver,
  type PromotionPublicationWriter,
} from './promotion-app';
import {
  createPromotionCurrentStateResolver,
  runPromotionServiceCli,
  type PromotionServiceConfig,
  type PromotionServiceRuntime,
} from './promotion-service';
import type {
  DerivedPromotionCandidateInputs,
  PromotionInputDerivationOptions,
} from './promotion-inputs';
import {
  buildPromotionReport,
  promotionReportDigest,
  signPromotionReport,
  type PromotionCurrentState,
  type PromotionReport,
  type PromotionReportEnvelope,
  type PromotionReportInput,
} from '../../tools/insights-review/src/promotion-report';
import {
  createPromotionStore,
  type PromotionSignerEnrollment,
  type PromotionStore,
} from '../../tools/insights-review/src/promotion-store';
import { sha256Hex } from '../../tools/insights-review/src/paths';

const REPOSITORY = 'owner/repo';
const BOT_USER_ID = 9001;
const DASHBOARD = 7;
const NOW = Date.parse('2026-12-03T12:00:00.000Z');
const CREATED = '2026-12-03T00:00:00.000Z';
const EXPIRES = '2026-12-04T00:00:00.000Z';
const WEBHOOK_SECRET = 'promotion-webhook-secret';
const CANDIDATE_A = 'a'.repeat(40);
const BASE_A = 'b'.repeat(40);
const CANDIDATE_B = 'c'.repeat(40);
const BASE_B = 'd'.repeat(40);

const TARGET = {
  repository: REPOSITORY,
  candidateBranch: PROMOTION_CANDIDATE_BRANCH,
  baseBranch: PROMOTION_BASE_BRANCH,
  channel: 'stable',
} as const;

const digest = (label: string): string => sha256Hex(`fixture:${label}`);

const { privateKey, publicKey } = generateKeyPairSync('ed25519');
const privateKeyPem = privateKey
  .export({ type: 'pkcs8', format: 'pem' })
  .toString();
const signerId = 'promotion-signer';

function enrollmentFor(): PromotionSignerEnrollment {
  return {
    signers: [
      {
        signerId,
        publicKeyPem: publicKey
          .export({ type: 'spki', format: 'pem' })
          .toString(),
        targets: [{ ...TARGET }],
      },
    ],
    revokedSignerIds: [],
  };
}

function reportInput(
  candidateRevision: string,
  baseRevision: string,
  overrides: Partial<PromotionReportInput> = {},
): PromotionReportInput {
  const relevantInputs = overrides.relevantInputs ?? [
    {
      path: 'patches-list.json',
      kind: 'compiled-metadata' as const,
      sha256: digest('metadata'),
    },
    {
      path: 'insights/methodology.md',
      kind: 'policy' as const,
      sha256: digest('methodology'),
    },
  ];
  return {
    target: { ...TARGET },
    candidateRevision,
    baseRevision,
    intendedUse: 'real-approval',
    reviewProvider: {
      kind: 'omp',
      production: true,
      identityDigest: digest('review-provider'),
    },
    relevantInputs,
    metadata: { path: 'patches-list.json', sha256: digest('metadata') },
    bundle: { version: '1.2.3', sha256: digest('bundle') },
    targetFingerprint: digest('target-fingerprint'),
    sourceClosure: {
      revision: candidateRevision,
      fingerprint: digest('source-closure'),
      completeness: 'unverified',
    },
    validation: {
      status: 'passed',
      validatorVersion: 'validator-1',
      validatorDigest: digest('validator'),
      resultDigest: digest('validation-result'),
    },
    evidenceDigest: digest('evidence'),
    engine: { version: 'engine-1', digest: digest('engine') },
    promptPolicyDigest: digest('prompt-policy'),
    schemaPolicyDigest: digest('schema-policy'),
    modelConfigDigest: digest('model-config'),
    enforcementPolicyDigest: digest('enforcement-policy'),
    research: {
      status: 'completed',
      agent: 'fixture-agent',
      result: 'advisory fixture research',
      verdictRefs: [],
    },
    createdAtIso: CREATED,
    expiresAtIso: EXPIRES,
    ...overrides,
  };
}

function signedReport(input: PromotionReportInput): {
  report: PromotionReport;
  envelope: PromotionReportEnvelope;
} {
  const report = buildPromotionReport(input);
  return {
    report,
    envelope: signPromotionReport({ report, signerId, privateKeyPem }),
  };
}

function stateFrom(report: PromotionReport): PromotionCurrentState {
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

function maintainerPermission(
  id: number,
  login: string,
): GitHubRepositoryPermission {
  return {
    permission: 'write',
    roleName: 'maintain',
    user: { id, login, type: 'User' },
    userPermissions: {
      admin: false,
      maintain: true,
      push: true,
      triage: true,
      pull: true,
    },
    raw: {},
  };
}

function pullRequest(
  head: string,
  base: string,
  body: string,
): GitHubPullRequest {
  return {
    number: DASHBOARD,
    state: 'open',
    title: 'Promotion: dev → main',
    body,
    draft: false,
    merged: false,
    head: {
      ref: PROMOTION_CANDIDATE_BRANCH,
      sha: head,
      repository: REPOSITORY,
    },
    base: {
      ref: PROMOTION_BASE_BRANCH,
      sha: base,
      repository: REPOSITORY,
    },
    user: { id: BOT_USER_ID, login: 'promotion-bot', type: 'Bot' },
    htmlUrl: `https://github.com/${REPOSITORY}/pull/${DASHBOARD}`,
    updatedAt: CREATED,
  };
}

class FakeGitHub {
  heads: Record<string, string> = {
    [PROMOTION_CANDIDATE_BRANCH]: CANDIDATE_A,
    [PROMOTION_BASE_BRANCH]: BASE_A,
  };
  queueHeads: Record<string, string> = {};
  mergeQueueEntries: GitHubMergeQueueEntry[] = [];
  commits = new Map<string, GitHubCommitInfo>();
  commitFailure = false;
  commitCalls: string[] = [];
  compareFailuresRemaining = 0;
  queueFailure = false;
  queueCallHook: ((call: number) => void) | null = null;
  queueCalls = 0;
  refCalls: string[] = [];
  permissions = new Map<string, GitHubRepositoryPermission | Error>();
  reviewComments = new Map<number, GitHubIssueComment>();
  pullRequest: GitHubPullRequest | null = null;
  checks: GitHubCheckRun[] = [];
  checkInputs: GitHubCheckRunInput[] = [];
  comments: GitHubIssueComment[] = [];
  dashboardWrites = 0;
  getPermissionCalls = 0;
  checkFailuresRemaining = 0;
  checkPublishGate: (() => Promise<void>) | null = null;
  checkPublishStarted: (() => void) | null = null;
  headCallHook: ((branch: string, call: number) => void) | null = null;
  headCalls = 0;
  private devHeadCalls = 0;
  private baseHeadCalls = 0;
  private nextCheckId = 100;
  private nextCommentId = 200;

  async getBranchHead(branch: string) {
    this.headCalls += 1;
    const call =
      branch === PROMOTION_CANDIDATE_BRANCH
        ? (this.devHeadCalls += 1)
        : (this.baseHeadCalls += 1);
    this.headCallHook?.(branch, call);
    const sha = this.heads[branch];
    if (!sha) throw new Error(`unknown branch ${branch}`);
    return {
      ref: `refs/heads/${branch}`,
      nodeId: null,
      object: { type: 'commit', sha },
    };
  }

  async getRef(ref: string) {
    this.refCalls.push(ref);
    if (ref.startsWith('refs/heads/gh-readonly-queue/')) {
      const sha = this.queueHeads[ref];
      if (!sha) throw new Error(`unknown ref ${ref}`);
      return {
        ref,
        nodeId: null,
        object: { type: 'commit', sha },
      };
    }
    if (ref.startsWith('refs/heads/')) {
      const branch = ref.slice('refs/heads/'.length);
      return this.getBranchHead(branch);
    }
    throw new Error(`unsupported ref ${ref}`);
  }

  async compareCommits(base: string, head: string) {
    if (this.compareFailuresRemaining > 0) {
      this.compareFailuresRemaining -= 1;
      throw new Error('compare unavailable');
    }
    if (base === head)
      return { status: 'identical', aheadBy: 0, behindBy: 0, totalCommits: 0 };
    return { status: 'ahead', aheadBy: 1, behindBy: 0, totalCommits: 1 };
  }

  async getMergeQueueEntries(_branch: string) {
    this.queueCallHook?.(++this.queueCalls);
    if (this.queueFailure) throw new Error('merge queue unavailable');
    return [...this.mergeQueueEntries];
  }

  async getCommit(sha: string) {
    this.commitCalls.push(sha);
    if (this.commitFailure) throw new Error('commit unavailable');
    const commit = this.commits.get(sha);
    if (!commit) throw new Error(`unknown commit ${sha}`);
    return commit;
  }

  async listPullRequests(query: {
    state?: 'open' | 'closed' | 'all';
    head?: string;
    base?: string;
  }) {
    if (
      this.pullRequest &&
      (query.head === undefined || query.head === PROMOTION_CANDIDATE_BRANCH) &&
      (query.base === undefined || query.base === PROMOTION_BASE_BRANCH)
    )
      return [this.pullRequest];
    return [];
  }

  async getRepositoryPermission(login: string) {
    this.getPermissionCalls += 1;
    const value = this.permissions.get(login);
    if (value instanceof Error) throw value;
    if (!value) throw new Error(`no permission configured for ${login}`);
    return value;
  }

  async getIssueComment(commentId: number) {
    const comment = this.reviewComments.get(commentId);
    if (!comment) throw new Error(`no comment ${commentId}`);
    return comment;
  }

  async ensurePromotionDashboard(input: {
    title: string;
    body: string;
    draft?: boolean;
  }) {
    this.dashboardWrites += 1;
    if (!this.pullRequest) {
      this.pullRequest = {
        ...pullRequest(
          this.heads[PROMOTION_CANDIDATE_BRANCH]!,
          this.heads[PROMOTION_BASE_BRANCH]!,
          input.body,
        ),
        title: input.title,
      };
      return { pullRequest: this.pullRequest, created: true, updated: false };
    }
    const updated =
      this.pullRequest.title !== input.title ||
      this.pullRequest.body !== input.body;
    this.pullRequest = {
      ...this.pullRequest,
      title: input.title,
      body: input.body,
      head: {
        ...this.pullRequest.head,
        sha: this.heads[PROMOTION_CANDIDATE_BRANCH]!,
      },
      base: {
        ...this.pullRequest.base,
        sha: this.heads[PROMOTION_BASE_BRANCH]!,
      },
    };
    return { pullRequest: this.pullRequest, created: false, updated };
  }

  async upsertPullRequestComment(
    number: number,
    marker: string,
    body: string,
    trustedBotUserId: number,
  ) {
    if (number !== DASHBOARD) throw new Error('unexpected pull request number');
    if (trustedBotUserId !== BOT_USER_ID)
      throw new Error('unexpected trusted bot user ID');
    const owned = this.comments.filter(
      (comment) =>
        comment.body.includes(marker) &&
        comment.user.id === trustedBotUserId &&
        comment.user.type === 'Bot',
    );
    if (owned.length > 1) throw new Error('multiple owned marker comments');
    const existing = owned[0];
    if (existing) {
      existing.body = body;
      existing.updatedAt = CREATED;
      return { comment: existing, created: false };
    }
    const comment: GitHubIssueComment = {
      id: this.nextCommentId++,
      body,
      user: { id: trustedBotUserId, login: 'promotion-bot', type: 'Bot' },
      createdAt: CREATED,
      updatedAt: CREATED,
      htmlUrl: `https://github.com/${REPOSITORY}/pull/${DASHBOARD}#issuecomment-1`,
    };
    this.comments.push(comment);
    return { comment, created: true };
  }

  async upsertCheckRun(input: GitHubCheckRunInput) {
    if (this.checkFailuresRemaining > 0) {
      this.checkFailuresRemaining -= 1;
      throw new Error('check API unavailable');
    }
    if (this.checkPublishGate) {
      const gate = this.checkPublishGate;
      this.checkPublishGate = null;
      this.checkPublishStarted?.();
      await gate();
    }
    this.checkInputs.push(input);
    const existing = this.checks
      .filter(
        (check) =>
          check.name === input.name &&
          check.headSha === input.headSha &&
          check.appId === 42,
      )
      .sort((a, b) => b.id - a.id)[0];
    if (existing) {
      existing.status = input.status;
      existing.conclusion = input.conclusion ?? null;
      existing.output = input.output ?? null;
      return { checkRun: existing, created: false };
    }
    const check: GitHubCheckRun = {
      id: this.nextCheckId++,
      name: input.name,
      headSha: input.headSha,
      status: input.status,
      conclusion: input.conclusion ?? null,
      htmlUrl: `https://github.com/${REPOSITORY}/runs/1`,
      appId: 42,
      output: input.output ?? null,
    };
    this.checks.push(check);
    return { checkRun: check, created: true };
  }
}

class FakeWriter implements PromotionPublicationWriter {
  active = 0;
  maxActive = 0;
  private tail: Promise<unknown> = Promise.resolve();

  serialize<T>(task: () => Promise<T>): Promise<T> {
    const run = this.tail.then(
      async () => {
        this.active += 1;
        this.maxActive = Math.max(this.maxActive, this.active);
        try {
          return await task();
        } finally {
          this.active -= 1;
        }
      },
      async () => {
        this.active += 1;
        this.maxActive = Math.max(this.maxActive, this.active);
        try {
          return await task();
        } finally {
          this.active -= 1;
        }
      },
    );
    this.tail = run.then(
      () => undefined,
      () => undefined,
    );
    return run;
  }
}

interface Harness {
  app: PromotionApp;
  github: FakeGitHub;
  store: PromotionStore;
  writer: FakeWriter;
  clock: { nowMs: number };
  setCurrent(report: PromotionReport): void;
}

function harness(
  options: {
    current?: PromotionReport;
    resolveCurrentState?: PromotionCurrentStateResolver | null;
    resolvePrerequisites?: PromotionPrerequisiteResolver | null;
    permissions?: Map<string, GitHubRepositoryPermission | Error>;
    leaseHolderId?: string | null;
    publicationWriter?: PromotionPublicationWriter | null;
    enrollment?: PromotionSignerEnrollment;
  } = {},
): Harness {
  const clock = { nowMs: NOW };
  const github = new FakeGitHub();
  github.permissions =
    options.permissions ??
    new Map<string, GitHubRepositoryPermission | Error>([
      ['maintainer', maintainerPermission(1001, 'maintainer')],
      ['admin', maintainerPermission(1002, 'admin')],
    ]);
  const store = createPromotionStore(':memory:', {
    enrollment: options.enrollment ?? enrollmentFor(),
    migrationNowMs: NOW,
  });
  let current = options.current ?? null;
  const resolver: PromotionCurrentStateResolver | null =
    options.resolveCurrentState === undefined
      ? () => (current ? stateFrom(current) : null)
      : options.resolveCurrentState;
  const prerequisites: PromotionPrerequisiteResolver | null =
    options.resolvePrerequisites === undefined
      ? () => [
          { name: 'insights-verification', status: 'success' },
          { name: 'compatibility', status: 'success' },
        ]
      : options.resolvePrerequisites;
  const writer = new FakeWriter();
  const app = new PromotionApp({
    github,
    store,
    repository: REPOSITORY,
    webhookSecret: WEBHOOK_SECRET,
    trustedBotUserId: BOT_USER_ID,
    resolveCurrentState: resolver,
    resolvePrerequisites: prerequisites,
    leaseHolderId:
      options.leaseHolderId === undefined
        ? 'reconciler-test'
        : options.leaseHolderId,
    publicationWriter:
      options.publicationWriter === undefined
        ? writer
        : options.publicationWriter,
    now: () => clock.nowMs,
  });
  return {
    app,
    github,
    store,
    writer,
    clock,
    setCurrent(report: PromotionReport) {
      current = report;
    },
  };
}

function signedBody(body: unknown): string {
  return JSON.stringify(body);
}

function webhookHeaders(
  event: string,
  body: string,
  deliveryId: string,
  secret = WEBHOOK_SECRET,
) {
  return {
    'x-github-delivery': deliveryId,
    'x-github-event': event,
    'x-hub-signature-256': `sha256=${createHmac('sha256', secret).update(body).digest('hex')}`,
  };
}

function issueCommentBody(options: {
  number?: number;
  body: string;
  userId?: number;
  login?: string;
  type?: string;
  action?: string;
  commentId?: number;
  senderId?: number;
  senderLogin?: string;
  senderType?: string;
}) {
  const user = {
    id: options.userId ?? 1001,
    login: options.login ?? 'maintainer',
    type: options.type ?? 'User',
  };
  return {
    action: options.action ?? 'created',
    issue: { number: options.number ?? DASHBOARD, pull_request: {} },
    comment: {
      id: options.commentId ?? 555,
      body: options.body,
      user,
      author_association: 'MEMBER',
    },
    repository: { full_name: REPOSITORY },
    sender: {
      id: options.senderId ?? user.id,
      login: options.senderLogin ?? user.login,
      type: options.senderType ?? 'User',
    },
  };
}

const MERGE_GROUP_REF =
  'refs/heads/gh-readonly-queue/main/pr-42-feature-branch';

function mergeGroupBody(
  options: {
    action?: string;
    headRef?: string;
    headSha?: string;
    baseRef?: string;
    baseSha?: string;
  } = {},
) {
  return {
    action: options.action ?? 'checks_requested',
    merge_group: {
      head_ref: options.headRef ?? MERGE_GROUP_REF,
      head_sha: options.headSha ?? CANDIDATE_B,
      base_ref: options.baseRef ?? 'refs/heads/main',
      base_sha: options.baseSha ?? BASE_B,
    },
    repository: { full_name: REPOSITORY },
    sender: { id: 1, login: 'sender', type: 'User' },
  };
}

function pushBody(after: string, ref = 'refs/heads/dev') {
  return {
    ref,
    before: '0'.repeat(40),
    after,
    created: false,
    deleted: false,
    forced: false,
    repository: { full_name: REPOSITORY },
    sender: { id: 1, login: 'sender', type: 'User' },
  };
}

async function approve(
  h: Harness,
  report: PromotionReport,
  options: {
    fingerprint?: string;
    login?: string;
    userId?: number;
    type?: string;
    number?: number;
    body?: string;
    commentId?: number;
    action?: string;
    senderId?: number;
    senderLogin?: string;
    senderType?: string;
  } = {},
) {
  const payload = issueCommentBody({
    body:
      options.body ??
      promotionApprovalCommand(
        report.reportId,
        options.fingerprint ?? report.reviewedRelevantInputFingerprint,
      ),
    login: options.login,
    userId: options.userId,
    type: options.type,
    number: options.number,
    commentId: options.commentId,
    action: options.action,
    senderId: options.senderId,
    senderLogin: options.senderLogin,
    senderType: options.senderType,
  });
  if (payload.action === 'deleted') {
    h.github.reviewComments.delete(payload.comment.id);
  } else {
    h.github.reviewComments.set(payload.comment.id, {
      id: payload.comment.id,
      body: payload.comment.body,
      user: payload.comment.user,
      createdAt: CREATED,
      updatedAt: CREATED,
      htmlUrl: `https://github.com/${REPOSITORY}/pull/${DASHBOARD}#issuecomment-${payload.comment.id}`,
    });
  }
  const body = signedBody(payload);
  return h.app.handleWebhook({
    headers: webhookHeaders(
      'issue_comment',
      body,
      '01234567-89ab-4cde-8f01-23456789abcd',
    ),
    rawBody: body,
  });
}

describe('promotion approval command', () => {
  test('accepts only the exact report and fingerprint command', () => {
    const reportId = `rpt-${'a'.repeat(64)}`;
    const fingerprint = 'b'.repeat(64);
    expect(
      parsePromotionApprovalCommand(
        promotionApprovalCommand(reportId, fingerprint),
      ),
    ).toEqual({
      reportId,
      fingerprint,
      text: `/insights-approve report=${reportId} fingerprint=${fingerprint}`,
    });
    expect(
      parsePromotionApprovalCommand(
        `${promotionApprovalCommand(reportId, fingerprint)} extra`,
      ),
    ).toBeNull();
    expect(
      parsePromotionApprovalCommand(
        `/insights-approve report=${reportId} fingerprint=${fingerprint} dry-run`,
      ),
    ).toBeNull();
    expect(
      parsePromotionApprovalCommand(
        `/insights-approve report=${reportId} fingerprint=${'B'.repeat(64)}`,
      ),
    ).toBeNull();
    expect(
      parsePromotionApprovalCommand(
        `/insights-approve report=${reportId.replace('rpt-', '')} fingerprint=${fingerprint}`,
      ),
    ).toBeNull();
  });
});

describe('promotion webhook authentication', () => {
  test('rejects tampered event bytes before touching GitHub or the store', async () => {
    const h = harness();
    const body = signedBody(pushBody(CANDIDATE_A));
    const result = await h.app.handleWebhook({
      headers: webhookHeaders(
        'push',
        body,
        '01234567-89ab-4cde-8f01-23456789abcd',
        'wrong-secret',
      ),
      rawBody: body,
    });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('WEBHOOK_INVALID_SIGNATURE');
    expect(h.github.dashboardWrites).toBe(0);
    expect(h.github.checkInputs).toEqual([]);
    expect(h.store.listEventDeliveries()).toEqual([]);
  });

  test('records an authenticated dev push once and coalesces replays', async () => {
    const report = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: report.report });
    const body = signedBody(pushBody(CANDIDATE_A));
    const deliveryId = '11111111-2222-4333-8444-555555555555';
    const first = await h.app.handleWebhook({
      headers: webhookHeaders('push', body, deliveryId),
      rawBody: body,
    });
    expect(first.status).toBe('processed');
    expect(first.gate?.candidateRevision).toBe(CANDIDATE_A);
    expect(h.store.listEventDeliveries()).toHaveLength(1);

    const replay = await h.app.handleWebhook({
      headers: webhookHeaders('push', body, deliveryId),
      rawBody: body,
    });
    expect(replay.status).toBe('duplicate');
    expect(replay.reason).toBe('delivery-id');
    expect(replay.gate).not.toBeNull();
    expect(h.github.checks).toHaveLength(1);
    expect(h.github.comments).toHaveLength(1);
    expect(h.store.listEventDeliveries()).toHaveLength(1);

    const otherDelivery = await h.app.handleWebhook({
      headers: webhookHeaders(
        'push',
        body,
        '99999999-2222-4333-8444-555555555555',
      ),
      rawBody: body,
    });
    expect(otherDelivery.status).toBe('duplicate');
    expect(otherDelivery.reason).toBe('coalescing-key');
    expect(otherDelivery.gate).not.toBeNull();
    expect(h.github.checks).toHaveLength(1);
  });

  test('reconciles the same authenticated delivery after dev moved', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);
    const body = signedBody(pushBody(CANDIDATE_A));
    const deliveryId = '55555555-2222-4333-8444-555555555555';
    const first = await h.app.handleWebhook({
      headers: webhookHeaders('push', body, deliveryId),
      rawBody: body,
    });
    expect(first.status).toBe('processed');
    expect(h.store.listEventDeliveries()).toHaveLength(1);

    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_B;
    const replay = await h.app.handleWebhook({
      headers: webhookHeaders('push', body, deliveryId),
      rawBody: body,
    });
    expect(replay.status).toBe('duplicate');
    expect(replay.reason).toBe('DELIVERY_HEAD_MOVED');
    expect(replay.gate?.candidateRevision).toBe(CANDIDATE_B);
    expect(replay.gate?.gateStatus).toBe('failure');
    expect(h.store.listEventDeliveries()).toHaveLength(1);
    expect(
      h.github.checks.find((check) => check.headSha === CANDIDATE_B)
        ?.conclusion,
    ).toBe('failure');
  });

  test('ignores pushes to refs other than the trusted dev branch', async () => {
    const h = harness();
    const body = signedBody(pushBody('e'.repeat(40), 'refs/heads/feature'));
    const result = await h.app.handleWebhook({
      headers: webhookHeaders(
        'push',
        body,
        '22222222-2222-4333-8444-555555555555',
      ),
      rawBody: body,
    });
    expect(result.status).toBe('ignored');
    expect(result.reason).toBe('UNTRUSTED_PUSH_REF');
    expect(h.store.listEventDeliveries()).toEqual([]);
  });
});

describe('promotion merge-group handling', () => {
  function groupHarness(options: Parameters<typeof harness>[0] = {}) {
    const h = harness(options);
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    h.github.queueHeads[MERGE_GROUP_REF] = CANDIDATE_B;
    h.github.pullRequest = pullRequest(CANDIDATE_A, BASE_B, '');
    h.github.mergeQueueEntries = [
      {
        number: DASHBOARD,
        state: 'OPEN',
        headRef: 'dev',
        headSha: CANDIDATE_A,
        headRepository: REPOSITORY,
        baseRef: 'main',
        baseRepository: REPOSITORY,
        repository: REPOSITORY,
      },
    ];
    h.github.commits.set(CANDIDATE_B, {
      sha: CANDIDATE_B,
      message: 'merge group',
      treeSha: CANDIDATE_A,
      parents: [BASE_B, CANDIDATE_A],
    });
    return h;
  }

  function groupReportHarness(options: Parameters<typeof harness>[0] = {}) {
    const h = groupHarness(options);
    const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
    h.setCurrent(fixture.report);
    h.store.appendReport(fixture.envelope, {
      nowMs: NOW,
      current: stateFrom(fixture.report),
      expectedReportId: fixture.report.reportId,
      expectedReportDigest: promotionReportDigest(fixture.report),
    });
    return { h, ...fixture };
  }

  function seedApproval(
    h: Harness,
    report: PromotionReport,
    options: {
      commentId?: number;
      actorId?: number;
      login?: string;
      permission?: 'maintain' | 'admin';
      body?: string;
      approvedAtMs?: number;
    } = {},
  ) {
    const commentId = options.commentId ?? 555;
    const actorId = options.actorId ?? 1001;
    const login = options.login ?? 'maintainer';
    const approvedAtMs = options.approvedAtMs ?? NOW;
    const body =
      options.body ??
      promotionApprovalCommand(
        report.reportId,
        report.reviewedRelevantInputFingerprint,
      );
    h.github.reviewComments.set(commentId, {
      id: commentId,
      body,
      user: { id: actorId, login, type: 'User' },
      createdAt: CREATED,
      updatedAt: CREATED,
      htmlUrl: `https://github.com/${REPOSITORY}/pull/${DASHBOARD}#issuecomment-${commentId}`,
    });
    const record = h.store.getReport(report.reportId)!;
    return h.store.appendApproval(
      {
        approvalId: `ap-group-${commentId}`,
        reportId: record.reportId,
        reportDigest: record.reportDigest,
        reviewedRelevantInputFingerprint:
          record.reviewedRelevantInputFingerprint,
        actor: {
          numericId: actorId,
          login,
          permission: options.permission ?? 'maintain',
          kind: 'user',
        },
        sourceCommentId: commentId,
        commandDigest: sha256Hex(body),
        approvedAtMs,
        expiresAtMs: null,
        attributionVersion: PROMOTION_ATTRIBUTION_VERSION,
      },
      {
        nowMs: approvedAtMs,
        current: stateFrom(report),
        expectedReportId: record.reportId,
        expectedReportDigest: record.reportDigest,
      },
    );
  }

  async function deliver(
    h: Harness,
    body: unknown,
    deliveryId = '33333333-2222-4333-8444-555555555555',
  ) {
    const text = signedBody(body);
    return h.app.handleWebhook({
      headers: webhookHeaders('merge_group', text, deliveryId),
      rawBody: text,
    });
  }

  test('records the exact group and publishes only failure on the queue head', async () => {
    const h = groupHarness();
    const result = await deliver(h, mergeGroupBody());

    expect(result.status).toBe('processed');
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.reason).toBe(
      'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
    );
    expect(result.gate?.reasons).toContain(
      'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
    );
    expect(result.gate?.candidateRevision).toBe(CANDIDATE_B);
    expect(result.gate?.baseRevision).toBe(BASE_B);
    expect(result.gate?.report).toBeNull();
    expect(result.gate?.dashboard).toBeNull();
    expect(result.gate?.check).toMatchObject({
      headSha: CANDIDATE_B,
      conclusion: 'failure',
    });
    expect(h.github.checks).toHaveLength(1);
    expect(h.github.checks[0]!.conclusion).toBe('failure');
    expect(h.github.checkInputs[0]!.headSha).toBe(CANDIDATE_B);
    expect(h.github.checkInputs[0]!.output?.text).toContain(
      `Candidate: ${MERGE_GROUP_REF}@${CANDIDATE_B}`,
    );
    expect(h.github.dashboardWrites).toBe(0);
    expect(h.github.comments).toEqual([]);
    expect(h.github.refCalls).toContain(MERGE_GROUP_REF);

    const delivery = h.store.listEventDeliveries()[0]!;
    expect(delivery).toMatchObject({
      source: 'webhook',
      eventKind: 'merge_group',
      ref: MERGE_GROUP_REF,
      resolvedRevision: CANDIDATE_B,
      mergeGroup: { baseRef: 'refs/heads/main', baseSha: BASE_B },
    });

    const replay = await deliver(h, mergeGroupBody());
    expect(replay.status).toBe('duplicate');
    expect(replay.gate?.check?.headSha).toBe(CANDIDATE_B);
    expect(h.github.checks).toHaveLength(1);
  });

  test('replaces a previously published group success with failure', async () => {
    const h = groupHarness();
    h.github.checks.push({
      id: 999,
      name: PROMOTION_CHECK_NAME,
      headSha: CANDIDATE_B,
      status: 'completed',
      conclusion: 'success',
      htmlUrl: `https://github.com/${REPOSITORY}/runs/999`,
      appId: 42,
      output: null,
    });

    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.check?.created).toBe(false);
    expect(h.github.checks[0]!.conclusion).toBe('failure');
    expect(h.github.checks).toHaveLength(1);
  });

  test('rejects identities that the event alone cannot prove', async () => {
    const h = groupHarness();
    for (const body of [
      mergeGroupBody({ action: 'destroyed' }),
      mergeGroupBody({ baseRef: 'refs/heads/dev' }),
      mergeGroupBody({
        headRef: 'refs/heads/gh-readonly-queue/dev/pr-42-feature',
      }),
      mergeGroupBody({ headSha: BASE_B }),
      mergeGroupBody({ headRef: 'refs/heads/dev' }),
    ]) {
      const result = await deliver(h, body);
      expect(result.gate).toBeNull();
    }
    expect(h.github.checks).toEqual([]);
    expect(h.store.listEventDeliveries()).toEqual([]);
  });

  test('rejects a moved queue ref before any store or check write', async () => {
    const h = groupHarness();
    h.github.queueHeads[MERGE_GROUP_REF] = CANDIDATE_A;
    const result = await deliver(h, mergeGroupBody());
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('WEBHOOK_MERGE_GROUP_REF_MOVED');
    expect(result.gate).toBeNull();
    expect(h.github.checks).toEqual([]);
    expect(h.store.listEventDeliveries()).toEqual([]);
  });

  test('rejects an ancestor base when main has advanced', async () => {
    const h = groupHarness();
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_A;
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.reasons).toContain('MERGE_GROUP_BASE_NOT_CURRENT');
    expect(result.gate?.reason).toBe('MERGE_GROUP_BASE_NOT_CURRENT');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('rechecks main and queue head under serialization before publication', async () => {
    for (const moved of ['base', 'queue'] as const) {
      const h = groupHarness();
      h.github.headCallHook = (branch, call) => {
        if (branch === PROMOTION_BASE_BRANCH && call === 2) {
          if (moved === 'base') h.github.heads[branch] = BASE_A;
          else h.github.queueHeads[MERGE_GROUP_REF] = CANDIDATE_A;
        }
      };
      const result = await deliver(h, mergeGroupBody());
      expect(result.gate?.reason).toBe(
        moved === 'base'
          ? 'MERGE_GROUP_BASE_NOT_CURRENT'
          : 'MERGE_GROUP_STATE_CHANGED',
      );
      expect(result.gate?.check?.conclusion).toBe('failure');
      expect(result.gate?.check?.headSha).toBe(CANDIDATE_B);
    }
  });

  test('rechecks queue membership after initially finding the group', async () => {
    const h = groupHarness();
    h.github.queueCallHook = (call) => {
      if (call === 2) h.github.mergeQueueEntries = [];
    };
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.reason).toBe('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.check?.headSha).toBe(CANDIDATE_B);
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails closed without exact queue membership but still publishes failure', async () => {
    const h = groupHarness();
    h.github.mergeQueueEntries = [];
    const result = await deliver(h, mergeGroupBody());
    expect(result.status).toBe('processed');
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.reason).toBe('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.reasons).toContain('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.check?.conclusion).toBe('failure');
    expect(h.store.listEventDeliveries()).toHaveLength(1);
  });

  test('rejects other PRs, repositories, extra entries, and moved dev', async () => {
    for (const variant of [
      'pr',
      'repository',
      'head-repository',
      'base-repository',
      'extra',
      'dev',
    ] as const) {
      const h = groupHarness();
      const entry = h.github.mergeQueueEntries[0]!;
      if (variant === 'pr') entry.number += 1;
      if (variant === 'repository') entry.repository = 'other/repo';
      if (variant === 'head-repository') entry.headRepository = 'other/repo';
      if (variant === 'base-repository') entry.baseRepository = 'other/repo';
      if (variant === 'extra') h.github.mergeQueueEntries.push({ ...entry });
      if (variant === 'dev') h.github.heads.dev = CANDIDATE_B;
      const result = await deliver(h, mergeGroupBody());
      expect(result.gate?.reasons).toContain('MERGE_GROUP_NOT_QUEUED');
      expect(result.gate?.check?.conclusion).toBe('failure');
    }
  });

  test('rechecks live dev before publishing', async () => {
    const h = groupHarness();
    h.github.headCallHook = (branch, call) => {
      if (branch === PROMOTION_CANDIDATE_BRANCH && call === 2)
        h.github.heads.dev = CANDIDATE_B;
    };
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.reason).toBe('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.reasons).toContain('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('binds the group head to the exact two-parent synthetic merge', async () => {
    const h = groupHarness();
    h.github.commits.set(CANDIDATE_B, {
      sha: CANDIDATE_B,
      message: 'merge group',
      treeSha: CANDIDATE_A,
      parents: [CANDIDATE_A, BASE_B],
    });
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.reason).toBe(
      'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
    );
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.check?.conclusion).toBe('failure');
    expect(h.github.commitCalls).toContain(CANDIDATE_B);
  });

  test('rejects missing, extra, foreign, or mismatched parents', async () => {
    for (const parents of [
      [BASE_B],
      [BASE_B, CANDIDATE_A, 'e'.repeat(40)],
      [BASE_B, 'f'.repeat(40)],
      [BASE_B, CANDIDATE_B],
    ]) {
      const h = groupHarness();
      h.github.commits.set(CANDIDATE_B, {
        sha: CANDIDATE_B,
        message: 'merge group',
        treeSha: CANDIDATE_A,
        parents,
      });
      const result = await deliver(h, mergeGroupBody());
      expect(result.gate?.reason).toBe('MERGE_GROUP_SYNTHETIC_BINDING_INVALID');
      expect(result.gate?.check?.conclusion).toBe('failure');
    }
  });

  test('rejects a commit whose SHA or tree is not exact', async () => {
    for (const commit of [
      {
        sha: CANDIDATE_A,
        message: 'merge group',
        treeSha: CANDIDATE_A,
        parents: [BASE_B, CANDIDATE_A],
      },
      {
        sha: CANDIDATE_B,
        message: 'merge group',
        treeSha: 'not-an-object-id',
        parents: [BASE_B, CANDIDATE_A],
      },
    ]) {
      const h = groupHarness();
      h.github.commits.set(CANDIDATE_B, commit);
      const result = await deliver(h, mergeGroupBody());
      expect(result.gate?.reason).toBe('MERGE_GROUP_SYNTHETIC_BINDING_INVALID');
      expect(result.gate?.check?.conclusion).toBe('failure');
    }
  });

  test('fails closed when the group commit cannot be read', async () => {
    const h = groupHarness();
    h.github.commitFailure = true;
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.reason).toBe('MERGE_GROUP_REVALIDATION_UNAVAILABLE');
    expect(result.gate?.reasons).toContain(
      'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
    );
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails closed when the transport has no membership capability', async () => {
    const h = groupHarness();
    Object.defineProperty(h.github, 'getMergeQueueEntries', {
      value: undefined,
    });
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.reasons).toContain(
      'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
    );
    expect(result.gate?.reason).toBe('MERGE_GROUP_REVALIDATION_UNAVAILABLE');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('does not trust the event when base or membership lookups fail', async () => {
    const h = groupHarness();
    h.github.compareFailuresRemaining = 1;
    const moved = await deliver(
      h,
      mergeGroupBody(),
      '44444444-2222-4333-8444-555555555555',
    );
    expect(moved.gate?.gateStatus).toBe('failure');
    expect(moved.gate?.reason).toBe('MERGE_GROUP_STATE_UNAVAILABLE');
    expect(moved.gate?.check?.conclusion).toBe('failure');

    const h2 = groupHarness();
    h2.github.queueFailure = true;
    const unavailable = await deliver(h2, mergeGroupBody());
    expect(unavailable.gate?.gateStatus).toBe('failure');
    expect(unavailable.gate?.reason).toBe(
      'MERGE_GROUP_REVALIDATION_UNAVAILABLE',
    );
    expect(unavailable.gate?.reasons).toContain(
      'MERGE_GROUP_MEMBERSHIP_UNAVAILABLE',
    );
    expect(unavailable.gate?.check?.conclusion).toBe('failure');
  });

  test('never reuses a dev report or approval for a group candidate', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);
    const devCheck = h.github.checks.find(
      (check) => check.headSha === CANDIDATE_A,
    )!;
    expect(devCheck.conclusion).toBe('success');

    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    h.github.queueHeads[MERGE_GROUP_REF] = CANDIDATE_B;
    h.github.mergeQueueEntries = [
      {
        number: DASHBOARD,
        state: 'OPEN',
        headRef: 'dev',
        headSha: CANDIDATE_A,
        headRepository: REPOSITORY,
        baseRef: 'main',
        baseRepository: REPOSITORY,
        repository: REPOSITORY,
      },
    ];
    h.github.commits.set(CANDIDATE_B, {
      sha: CANDIDATE_B,
      message: 'merge group',
      treeSha: CANDIDATE_A,
      parents: [BASE_B, CANDIDATE_A],
    });
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe(
      'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
    );
    expect(
      h.github.checks.find((check) => check.headSha === CANDIDATE_B)
        ?.conclusion,
    ).toBe('failure');
    expect(
      h.github.checks.find((check) => check.headSha === CANDIDATE_A)
        ?.conclusion,
    ).toBe('success');
  });

  test('publishes success for an exact synthetic report and live approval', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    const result = await deliver(h, mergeGroupBody());

    expect(result.status).toBe('processed');
    expect(result.gate?.ok).toBe(true);
    expect(result.gate?.gateStatus).toBe('success');
    expect(result.gate?.reason).toBe('AUTHORIZED');
    expect(result.gate?.candidateRevision).toBe(CANDIDATE_B);
    expect(result.gate?.baseRevision).toBe(BASE_B);
    expect(result.gate?.report?.reportId).toBe(report.reportId);
    expect(result.gate?.verificationStatus).toBe('current');
    expect(result.gate?.decision?.mode).toBe('direct');
    expect(result.gate?.actor).toMatchObject({
      numericId: 1001,
      login: 'maintainer',
      permission: 'maintain',
      kind: 'user',
    });
    expect(result.gate?.prerequisites).toEqual([
      { name: 'insights-verification', status: 'success' },
      { name: 'compatibility', status: 'success' },
    ]);
    expect(result.gate?.check).toMatchObject({
      headSha: CANDIDATE_B,
      conclusion: 'success',
    });
    expect(result.gate?.dashboard).toBeNull();
    const lastCheck = h.github.checkInputs.at(-1)!;
    expect(lastCheck.headSha).toBe(CANDIDATE_B);
    expect(lastCheck.conclusion).toBe('success');
    expect(lastCheck.output?.text).toContain(
      `Candidate: ${MERGE_GROUP_REF}@${CANDIDATE_B}`,
    );
    expect(
      h.github.checks.filter((check) => check.headSha === CANDIDATE_A),
    ).toEqual([]);
    expect(h.github.comments).toEqual([]);
  });

  test('rejects a report for another candidate or base', async () => {
    for (const [candidate, base] of [
      [CANDIDATE_A, BASE_B],
      [CANDIDATE_B, BASE_A],
    ] as const) {
      const h = groupHarness();
      const fixture = signedReport(reportInput(candidate, base));
      h.store.appendReport(fixture.envelope, {
        nowMs: NOW,
        current: stateFrom(fixture.report),
        expectedReportId: fixture.report.reportId,
        expectedReportDigest: promotionReportDigest(fixture.report),
      });
      seedApproval(h, fixture.report);
      const result = await deliver(h, mergeGroupBody());
      expect(result.gate?.ok).toBe(false);
      expect(result.gate?.reason).toBe(
        'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
      );
      expect(result.gate?.check?.conclusion).toBe('failure');
    }
  });

  test('rejects a nonproduction report for the group candidate', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    const record = h.store.getReport(report.reportId)!;
    // Envelope verification normally refuses these reports outright. Simulate
    // a legacy stored record to exercise the handler's independent gate.
    h.store.listReports = () => [
      {
        ...record,
        report: { ...record.report, intendedUse: 'controlled-test' },
      },
    ];
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('NON_PRODUCTION_REPORT');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when main has moved past the report base', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_A;
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('MERGE_GROUP_BASE_NOT_CURRENT');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails if dev moves immediately before publication', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.headCallHook = (branch, call) => {
      if (branch === PROMOTION_CANDIDATE_BRANCH && call === 2)
        h.github.heads.dev = CANDIDATE_B;
    };
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails if the queue membership disappears before publication', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.queueCallHook = (call) => {
      if (call === 2) h.github.mergeQueueEntries = [];
    };
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('MERGE_GROUP_NOT_QUEUED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails if the queue ref moves immediately before publication', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.headCallHook = (branch, call) => {
      if (branch === PROMOTION_BASE_BRANCH && call === 3)
        h.github.queueHeads[MERGE_GROUP_REF] = CANDIDATE_A;
    };
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('MERGE_GROUP_STATE_CHANGED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails without an approval for the exact synthetic report', async () => {
    const { h } = groupReportHarness();
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('NO_APPROVAL');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when the exact build identity does not match current state', async () => {
    let current: PromotionCurrentState | null = null;
    const seen: Parameters<PromotionCurrentStateResolver>[0][] = [];
    const h = groupHarness({
      resolveCurrentState: (input) => {
        seen.push(input);
        return current;
      },
    });
    const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
    h.store.appendReport(fixture.envelope, {
      nowMs: NOW,
      current: stateFrom(fixture.report),
      expectedReportId: fixture.report.reportId,
      expectedReportDigest: promotionReportDigest(fixture.report),
    });
    seedApproval(h, fixture.report);
    current = {
      ...stateFrom(fixture.report),
      bundleSha256: 'e'.repeat(64),
    };
    const result = await deliver(h, mergeGroupBody());
    expect(seen[0]).toMatchObject({
      candidateRevision: CANDIDATE_B,
      baseRevision: BASE_B,
      reportId: fixture.report.reportId,
    });
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when the live approval fingerprint no longer matches', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.reviewComments.get(555)!.body = promotionApprovalCommand(
      report.reportId,
      'f'.repeat(64),
    );
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('APPROVAL_COMMENT_FINGERPRINT_MISMATCH');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when the approver loses maintainer permission', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.permissions.set('maintainer', {
      ...maintainerPermission(1001, 'maintainer'),
      roleName: 'write',
      userPermissions: {
        admin: false,
        maintain: false,
        push: true,
        triage: true,
        pull: true,
      },
    });
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('APPROVER_NOT_MAINTAINER');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when the approval is revoked before publication', async () => {
    const { h, report } = groupReportHarness();
    const approval = seedApproval(h, report);
    h.store.revokeApproval({
      revocationId: 'rv-group',
      approvalId: approval.approvalId,
      reason: 'withdrawn before publication',
      revokedAtMs: NOW,
      actor: { numericId: 1001, login: 'maintainer', kind: 'user' },
    });
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('APPROVAL_REVOKED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when the live approval comment is unavailable', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.github.reviewComments.delete(555);
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('APPROVAL_COMMENT_UNAVAILABLE');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails when prerequisites fail for the group head', async () => {
    const seen: Parameters<PromotionPrerequisiteResolver>[0][] = [];
    const { h, report } = groupReportHarness({
      resolvePrerequisites: (input) => {
        seen.push(input);
        return [{ name: 'compatibility', status: 'failure' }];
      },
    });
    seedApproval(h, report);
    const result = await deliver(h, mergeGroupBody());
    expect(seen[0]).toMatchObject({
      candidateRevision: CANDIDATE_B,
      baseRevision: BASE_B,
      reportId: report.reportId,
    });
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('PREREQUISITES_FAILED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('fails closed when exact group current state is unavailable', async () => {
    const h = groupHarness({ resolveCurrentState: () => null });
    const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
    h.store.appendReport(fixture.envelope, {
      nowMs: NOW,
      current: stateFrom(fixture.report),
      expectedReportId: fixture.report.reportId,
      expectedReportDigest: promotionReportDigest(fixture.report),
    });
    seedApproval(h, fixture.report);
    const result = await deliver(h, mergeGroupBody());
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('CURRENT_STATE_UNAVAILABLE');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('does not claim success when the lease is lost after the check write', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    const delay = Promise.withResolvers<void>();
    const started = Promise.withResolvers<void>();
    h.github.checkPublishGate = () => delay.promise;
    h.github.checkPublishStarted = () => started.resolve();
    const pending = deliver(
      h,
      mergeGroupBody(),
      '66666666-2222-4333-8444-555555555555',
    );
    await started.promise;
    const lease = h.store.getTargetLease({ ...TARGET })!;
    h.store.releaseTargetLease({
      target: { ...TARGET },
      holderId: 'reconciler-test',
      fencingToken: lease.fencingToken,
      nowMs: NOW,
    });
    delay.resolve();
    const result = await pending;
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.reason).toBe('LEASE_LOST');
    expect(h.github.checks).toHaveLength(1);
    expect(h.github.checks[0]!.conclusion).toBe('failure');
  });

  test('claims no success when the serialized writer rejects', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.writer.serialize = async <T>(_task: () => Promise<T>): Promise<T> => {
      throw new Error('writer unavailable');
    };
    const result = await deliver(
      h,
      mergeGroupBody(),
      '77777777-2222-4333-8444-555555555555',
    );
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.reason).toBe('PUBLICATION_SERIALIZATION_FAILED');
    expect(result.gate?.reasons).toContain('PUBLICATION_SERIALIZATION_FAILED');
    expect(result.gate?.check).toBeNull();
    expect(h.github.checkInputs).toEqual([]);
  });

  test('claims no success when the lease is lost before the writer task begins', async () => {
    const { h, report } = groupReportHarness();
    seedApproval(h, report);
    h.writer.serialize = async <T>(task: () => Promise<T>): Promise<T> => {
      const live = h.store.getTargetLease({ ...TARGET })!;
      h.store.releaseTargetLease({
        target: { ...TARGET },
        holderId: 'reconciler-test',
        fencingToken: live.fencingToken,
        nowMs: NOW,
      });
      return task();
    };
    const result = await deliver(
      h,
      mergeGroupBody(),
      '77777777-2222-4333-8444-555555555556',
    );
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.reason).toBe('LEASE_LOST');
    expect(result.gate?.reasons).toContain('LEASE_LOST');
    expect(result.gate?.check).toBeNull();
    expect(h.github.checkInputs).toEqual([]);
  });

  test('rejects a synthetic approval without a recorded group delivery', async () => {
    const { h, report } = groupReportHarness();
    const result = await approve(h, report);
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('SYNTHETIC_DELIVERY_UNAVAILABLE');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('approves a stored synthetic report after a recorded group delivery', async () => {
    const { h, report } = groupReportHarness();
    const initial = await deliver(h, mergeGroupBody());
    expect(initial.gate?.reason).toBe('NO_APPROVAL');
    expect(h.store.listApprovals()).toEqual([]);

    const approved = await approve(h, report);
    expect(approved.status).toBe('processed');
    expect(approved.approval?.created).toBe(true);
    expect(approved.gate).toBeNull();
    const approvals = h.store.listApprovals(report.reportId);
    expect(approvals).toHaveLength(1);
    expect(approvals[0]!.sourceCommentId).toBe('555');

    const result = await deliver(
      h,
      mergeGroupBody(),
      '88888888-2222-4333-8444-555555555555',
    );
    expect(result.gate?.ok).toBe(true);
    expect(result.gate?.gateStatus).toBe('success');
    expect(result.gate?.check?.conclusion).toBe('success');
    expect(result.gate?.report?.reportId).toBe(report.reportId);
  });

  test('rejects a synthetic approval after the group leaves the queue', async () => {
    const { h, report } = groupReportHarness();
    await deliver(h, mergeGroupBody());
    h.github.mergeQueueEntries = [];
    const result = await approve(h, report);
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('MERGE_GROUP_NOT_QUEUED');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects a synthetic approval when the group binding is not two-parent', async () => {
    const { h, report } = groupReportHarness();
    await deliver(h, mergeGroupBody());
    h.github.commits.set(CANDIDATE_B, {
      sha: CANDIDATE_B,
      message: 'merge group',
      treeSha: CANDIDATE_A,
      parents: [BASE_B, 'f'.repeat(40)],
    });
    const result = await approve(h, report);
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('MERGE_GROUP_SYNTHETIC_BINDING_INVALID');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects a synthetic approval when main moved past the recorded base', async () => {
    const { h, report } = groupReportHarness();
    await deliver(h, mergeGroupBody());
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_A;
    const result = await approve(h, report);
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('MERGE_GROUP_BASE_NOT_CURRENT');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects a synthetic approval when the recorded queue ref moved', async () => {
    const { h, report } = groupReportHarness();
    await deliver(h, mergeGroupBody());
    h.github.queueHeads[MERGE_GROUP_REF] = CANDIDATE_A;
    const result = await approve(h, report);
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('MERGE_GROUP_STATE_CHANGED');
    expect(h.store.listApprovals()).toEqual([]);
  });

  describe('queue report ingestion', () => {
    const MOVED_HEAD = 'e'.repeat(40);

    function queueFixture() {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const inputs: Parameters<PromotionCurrentStateResolver>[0][] = [];
      const h = groupHarness({
        resolveCurrentState: (input) => {
          inputs.push(input);
          return stateFrom(fixture.report);
        },
      });
      return { h, fixture, inputs };
    }

    test('stores a verified queue report and later uses it for the group', async () => {
      const { h, fixture, inputs } = queueFixture();
      const record = await h.app.ingestReport(fixture.envelope, {
        queueRef: MERGE_GROUP_REF,
      });
      expect(record.reportId).toBe(fixture.report.reportId);
      expect(h.store.getReport(fixture.report.reportId)?.report).toEqual(
        fixture.report,
      );
      expect(h.store.listReports()).toHaveLength(1);
      expect(inputs).toHaveLength(1);
      expect(inputs[0]).toMatchObject({
        candidateBranch: PROMOTION_CANDIDATE_BRANCH,
        baseBranch: PROMOTION_BASE_BRANCH,
        candidateRevision: CANDIDATE_B,
        baseRevision: BASE_B,
        reportId: fixture.report.reportId,
      });
      expect(inputs[0]!.queueContext).toEqual({
        kind: 'merge-group',
        queueRef: MERGE_GROUP_REF,
        candidateRevision: CANDIDATE_B,
        baseRevision: BASE_B,
        sourceRevision: CANDIDATE_A,
      });
      expect(inputs[0]!.incomingReport?.reportId).toBe(fixture.report.reportId);

      // The stored synthetic report is usable for the exact group later.
      const result = await deliver(h, mergeGroupBody());
      expect(result.status).toBe('processed');
      expect(result.gate?.report?.reportId).toBe(fixture.report.reportId);
      expect(result.gate?.candidateRevision).toBe(CANDIDATE_B);
      expect(result.gate?.reason).not.toBe(
        'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
      );
      expect(inputs[1]!.queueContext).toEqual(inputs[0]!.queueContext);
    });

    test('rejects an envelope whose candidate or base is not the verified group', async () => {
      for (const [candidate, base] of [
        [CANDIDATE_A, BASE_B],
        [CANDIDATE_B, BASE_A],
      ] as const) {
        const fixture = signedReport(reportInput(candidate, base));
        const h = groupHarness({ current: fixture.report });
        await expect(
          h.app.ingestReport(fixture.envelope, { queueRef: MERGE_GROUP_REF }),
        ).rejects.toThrow('QUEUE_REPORT_REVISION_MISMATCH');
        expect(h.store.listReports()).toHaveLength(0);
      }
    });

    test('rejects a dev report even when a queue ref is supplied', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_A, BASE_B));
      const h = groupHarness({ current: fixture.report });
      await expect(
        h.app.ingestReport(fixture.envelope, { queueRef: MERGE_GROUP_REF }),
      ).rejects.toThrow('QUEUE_REPORT_REVISION_MISMATCH');
      expect(h.store.listReports()).toHaveLength(0);
    });

    test('rejects missing, ambiguous and noncanonical queue membership', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const entry: GitHubMergeQueueEntry = {
        number: DASHBOARD,
        state: 'OPEN',
        headRef: PROMOTION_CANDIDATE_BRANCH,
        headSha: CANDIDATE_A,
        headRepository: REPOSITORY,
        baseRef: PROMOTION_BASE_BRANCH,
        baseRepository: REPOSITORY,
        repository: REPOSITORY,
      };
      for (const entries of [
        [],
        [entry, entry],
        [{ ...entry, number: DASHBOARD + 1 }],
        [{ ...entry, headRepository: 'other/repo' }],
      ] as GitHubMergeQueueEntry[][]) {
        const h = groupHarness({ current: fixture.report });
        h.github.mergeQueueEntries = entries;
        await expect(
          h.app.ingestReport(fixture.envelope, { queueRef: MERGE_GROUP_REF }),
        ).rejects.toThrow('MERGE_GROUP_NOT_QUEUED');
        expect(h.store.listReports()).toHaveLength(0);
      }
    });

    test('rejects a queue head that already moved', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const h = groupHarness({ current: fixture.report });
      h.github.queueHeads[MERGE_GROUP_REF] = MOVED_HEAD;
      await expect(
        h.app.ingestReport(fixture.envelope, { queueRef: MERGE_GROUP_REF }),
      ).rejects.toThrow('QUEUE_REPORT_REVISION_MISMATCH');
      expect(h.store.listReports()).toHaveLength(0);
    });

    test('rejects a queue ref that moves during state derivation', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const holder = {
        armed: false,
        h: null as Harness | null,
      };
      const h = groupHarness({
        resolveCurrentState: () => {
          if (holder.armed)
            holder.h!.github.queueHeads[MERGE_GROUP_REF] = MOVED_HEAD;
          return stateFrom(fixture.report);
        },
      });
      holder.h = h;
      holder.armed = true;
      await expect(
        h.app.ingestReport(fixture.envelope, { queueRef: MERGE_GROUP_REF }),
      ).rejects.toThrow('QUEUE_REF_MOVED');
      expect(h.store.listReports()).toHaveLength(0);
    });

    test('rejects a non-production report for the group', async () => {
      const fixture = signedReport(
        reportInput(CANDIDATE_B, BASE_B, {
          intendedUse: 'controlled-test',
        }),
      );
      const h = groupHarness({ current: fixture.report });
      await expect(
        h.app.ingestReport(fixture.envelope, { queueRef: MERGE_GROUP_REF }),
      ).rejects.toThrow('NON_PRODUCTION_REPORT');
      expect(h.store.listReports()).toHaveLength(0);
    });

    test('rejects a tampered queue envelope before resolving the queue ref', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const tampered: PromotionReportEnvelope = {
        ...fixture.envelope,
        report: {
          ...fixture.envelope.report,
          bundle: {
            ...fixture.envelope.report.bundle,
            sha256: digest('tampered-bundle'),
          },
        },
      };
      const h = groupHarness();
      await expect(
        h.app.ingestReport(tampered, { queueRef: MERGE_GROUP_REF }),
      ).rejects.toThrow();
      expect(h.store.listReports()).toHaveLength(0);
      expect(h.github.refCalls).toEqual([]);
    });

    test('rejects a synthetic report without queue context', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const h = groupHarness({ current: fixture.report });
      await expect(h.app.ingestReport(fixture.envelope)).rejects.toThrow(
        'REPORT_NOT_FOR_CURRENT_DEV_HEAD',
      );
      expect(h.store.listReports()).toHaveLength(0);
      expect(h.github.refCalls).toEqual([]);
    });

    test('rejects an invalid or non-queue ref before any GitHub read', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_B, BASE_B));
      const h = groupHarness({ current: fixture.report });
      for (const queueRef of [
        'refs/heads/dev',
        'refs/heads/gh-readonly-queue/dev/pr-42-dev',
      ]) {
        await expect(
          h.app.ingestReport(fixture.envelope, { queueRef }),
        ).rejects.toThrow('QUEUE_REF_INVALID');
      }
      expect(h.github.refCalls).toEqual([]);
      expect(h.store.listReports()).toHaveLength(0);
    });

    test('leaves ordinary dev ingestion unchanged', async () => {
      const fixture = signedReport(reportInput(CANDIDATE_A, BASE_B));
      const inputs: Parameters<PromotionCurrentStateResolver>[0][] = [];
      const h = groupHarness({
        resolveCurrentState: (input) => {
          inputs.push(input);
          return stateFrom(fixture.report);
        },
      });
      const record = await h.app.ingestReport(fixture.envelope);
      expect(record.reportId).toBe(fixture.report.reportId);
      expect(h.store.listReports()).toHaveLength(1);
      expect(inputs).toHaveLength(1);
      expect('queueContext' in inputs[0]!).toBe(false);
      expect(inputs[0]!.candidateRevision).toBe(CANDIDATE_A);
      expect(h.github.refCalls).toEqual([]);
    });
  });
});

describe('promotion approval authorization', () => {
  async function approvedHarness() {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    return { h, ...fixture };
  }

  test('records a human maintainer approval with exact attribution', async () => {
    const { h, report, envelope } = await approvedHarness();
    const result = await approve(h, report);
    expect(result.status).toBe('processed');
    expect(result.approval?.created).toBe(true);
    expect(result.gate?.ok).toBe(true);
    expect(result.gate?.gateStatus).toBe('success');
    expect(result.gate?.decision?.mode).toBe('direct');
    expect(result.gate?.decision?.actor).toMatchObject({
      numericId: 1001,
      login: 'maintainer',
      permission: 'maintain',
      kind: 'user',
    });
    const approval = h.store.listApprovals(report.reportId)[0]!;
    expect(approval.reportDigest).toBe(
      h.store.getReport(report.reportId)!.reportDigest,
    );
    expect(approval.reviewedRelevantInputFingerprint).toBe(
      report.reviewedRelevantInputFingerprint,
    );
    expect(approval.attribution).toContain('did not independently verify');
    expect(approval.attribution).toContain('not a GitHub code review');
    const comment = h.github.comments[0]!;
    expect(comment.body).toContain('Approved by @maintainer');
    expect(comment.body).toContain(
      `report ${report.reportId} fingerprint ${report.reviewedRelevantInputFingerprint}`,
    );
    const check = h.github.checkInputs.at(-1)!;
    expect(check.name).toBe(PROMOTION_CHECK_NAME);
    expect(check.headSha).toBe(CANDIDATE_A);
    expect(check.conclusion).toBe('success');
    expect(check.output?.text).toContain('did not independently verify');
    expect(JSON.stringify(envelope)).toContain('signatureBase64');
  });

  test('rejects bot actors', async () => {
    const { h, report } = await approvedHarness();
    const result = await approve(h, report, { type: 'Bot' });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('APPROVER_NOT_HUMAN');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects a non-maintainer even with a valid command', async () => {
    const { h, report } = await approvedHarness();
    h.github.permissions.set('contributor', {
      ...maintainerPermission(2001, 'contributor'),
      roleName: 'write',
      userPermissions: {
        admin: false,
        maintain: false,
        push: true,
        triage: true,
        pull: true,
      },
    });
    const result = await approve(h, report, {
      login: 'contributor',
      userId: 2001,
    });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('APPROVER_NOT_MAINTAINER');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('fails closed when the permission API is unavailable', async () => {
    const { h, report } = await approvedHarness();
    h.github.permissions.set('maintainer', new Error('503'));
    const result = await approve(h, report);
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('PERMISSION_LOOKUP_FAILED');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects an approval comment on a PR other than the canonical dashboard', async () => {
    const { h, report } = await approvedHarness();
    const result = await approve(h, report, { number: 8 });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('NOT_DASHBOARD_PULL_REQUEST');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects unknown reports, fingerprint mismatches and extra arguments', async () => {
    const { h, report } = await approvedHarness();
    const unknown = await approve(h, report, {
      body: promotionApprovalCommand(
        `rpt-${'f'.repeat(64)}`,
        report.reviewedRelevantInputFingerprint,
      ),
    });
    expect(unknown.status).toBe('rejected');
    expect(unknown.reason).toBe('REPORT_UNKNOWN');

    const fingerprint = await approve(h, report, {
      fingerprint: 'f'.repeat(64),
    });
    expect(fingerprint.status).toBe('rejected');
    expect(fingerprint.reason).toBe('FINGERPRINT_MISMATCH');

    const extra = await approve(h, report, {
      body: `${promotionApprovalCommand(report.reportId, report.reviewedRelevantInputFingerprint)} --force`,
    });
    expect(extra.status).toBe('rejected');
    expect(extra.reason).toBe('INVALID_APPROVAL_COMMAND');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('is idempotent for a replayed approval comment and does not create a second approval', async () => {
    const { h, report } = await approvedHarness();
    const first = await approve(h, report);
    expect(first.gate?.ok).toBe(true);
    const commentId = 555;
    const replay = await approve(h, report, { commentId });
    expect(replay.status).toBe('processed');
    expect(replay.approval?.created).toBe(false);
    expect(h.store.listApprovals()).toEqual(
      h.store.listApprovals(report.reportId),
    );
    expect(h.store.listApprovals(report.reportId)).toHaveLength(1);
  });
});

describe('promotion decision current state', () => {
  test('private file ingestion verifies signatures and never grants approval', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    const directory = realpathSync(mkdtempSync(join(tmpdir(), 'pa-')));
    const path = join(directory, 'report.json');
    const sqlitePath = join(directory, 'db');
    mkdirSync(`${sqlitePath}.promotion-writer-lock`, { mode: 0o700 });
    const config = {
      sqlitePath,
      port: 8080,
      repository: REPOSITORY,
    } as PromotionServiceConfig;
    const runtime = {
      config,
      app: {
        verifyIncomingEnvelope: (envelope: unknown) =>
          h.app.verifyIncomingEnvelope(envelope),
        ingestReport: (envelope: PromotionReportEnvelope) =>
          h.app.ingestReport(envelope),
        revalidate: async () => ({ ok: true }),
      },
      service: { drain: async () => {} },
      close: () => {},
    } as unknown as PromotionServiceRuntime;
    const ready = Promise.withResolvers<void>();
    const shutdown = Promise.withResolvers<void>();
    const service = runPromotionServiceCli(
      ['serve', '--config', 'private.json'],
      {
        stdout: (message) => {
          if (message.includes('listening')) ready.resolve();
        },
        stderr: () => {},
        loadConfig: () => config,
        createRuntime: () => runtime,
        serve: () => ({ port: 8080, stop: () => {} }),
        waitForShutdown: () => shutdown.promise,
        scheduleRecovery: () => () => {},
      },
    );
    const submit = () =>
      runPromotionServiceCli(
        ['ingest', '--config', 'private.json', '--report', path],
        {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => config,
          createRuntime: () => {
            throw new Error('must not open a second writer');
          },
        },
      );
    const invalid = {
      ...fixture.envelope,
      signature: {
        ...fixture.envelope.signature,
        signatureBase64: Buffer.alloc(64).toString('base64'),
      },
    };
    try {
      await ready.promise;
      writeFileSync(path, JSON.stringify(invalid), { mode: 0o600 });
      expect(await submit()).toBe(2);
      expect(h.store.listReports()).toHaveLength(0);
      chmodSync(path, 0o644);
      expect(await submit()).toBe(2);
      chmodSync(path, 0o600);
      writeFileSync(path, JSON.stringify(fixture.envelope));
      expect(await submit()).toBe(0);
      expect(await submit()).toBe(0);
      expect(h.store.listReports()).toHaveLength(1);
      expect(h.store.getReport(fixture.report.reportId)?.report).toEqual(
        fixture.report,
      );
      expect(h.store.listApprovals()).toHaveLength(0);
      expect(h.github.checkInputs).toHaveLength(0);
    } finally {
      shutdown.resolve();
      await service;
      h.store.close();
      rmSync(directory, { recursive: true, force: true });
    }
  });

  for (const mode of ['ingest', 'reconcile'] as const) {
    test(`${mode} verifies a first report using the service resolver before storing it`, async () => {
      const relevantInputs = [
        {
          path: 'prompt.md',
          kind: 'prompt' as const,
          sha256: digest('prompt-policy'),
        },
        {
          path: 'schema.json',
          kind: 'schema' as const,
          sha256: digest('schema-policy'),
        },
        {
          path: 'model.json',
          kind: 'model-config' as const,
          sha256: digest('model-config'),
        },
        {
          path: 'policy.json',
          kind: 'policy' as const,
          sha256: digest('enforcement-policy'),
        },
      ];
      const input = reportInput(CANDIDATE_A, BASE_A, { relevantInputs });
      const fixture = signedReport(input);
      const report = fixture.report;
      const derived = {
        target: report.target,
        candidateRevision: CANDIDATE_A,
        buildOrigin: 'attested',
        baseRevision: BASE_A,
        inputs: relevantInputs,
        metadata: report.metadata,
        bundle: report.bundle,
        targetBinding: { sha256: report.targetFingerprint },
        sourceClosure: { fingerprint: report.sourceClosure.fingerprint },
      } as unknown as DerivedPromotionCandidateInputs;
      const config = {
        repository: REPOSITORY,
        candidateBranch: PROMOTION_CANDIDATE_BRANCH,
        baseBranch: PROMOTION_BASE_BRANCH,
        channel: 'stable',
        derivation: {},
        intendedUse: report.intendedUse,
        reviewProvider: report.reviewProvider,
      } as PromotionServiceConfig;
      let resolver: PromotionCurrentStateResolver;
      const h = harness({ resolveCurrentState: (input) => resolver(input) });
      resolver = createPromotionCurrentStateResolver(config, {
        validator: {
          version: report.validation.validatorVersion,
          digest: report.validation.validatorDigest,
          validate: () => report.validation,
        },
        getReport: (id) => h.store.getReport(id),
        listReports: () => h.store.listReports(),
        deriveInputs: () => derived,
      });
      const badSignature: PromotionReportEnvelope = {
        ...fixture.envelope,
        signature: {
          ...fixture.envelope.signature,
          signatureBase64: Buffer.alloc(64).toString('base64'),
        },
      };
      const stale = signedReport({
        ...input,
        metadata: { ...input.metadata, sha256: digest('stale-metadata') },
      });
      if (mode === 'ingest') {
        await expect(h.app.ingestReport(badSignature)).rejects.toThrow();
        expect(h.store.listReports()).toHaveLength(0);
        await expect(h.app.ingestReport(stale.envelope)).rejects.toThrow();
        expect(h.store.listReports()).toHaveLength(0);
        expect((await h.app.ingestReport(fixture.envelope)).reportId).toBe(
          report.reportId,
        );
      } else {
        const invalid = await h.app.reconcile({ reportEnvelope: badSignature });
        expect(invalid.reason).toBe('REPORT_VERIFICATION_FAILED');
        expect(h.store.listReports()).toHaveLength(0);
        const mismatched = await h.app.reconcile({
          reportEnvelope: stale.envelope,
        });
        expect(mismatched.reason).toBe('CURRENT_STATE_RESOLVER_FAILED');
        expect(h.store.listReports()).toHaveLength(0);
        await h.app.reconcile({ reportEnvelope: fixture.envelope });
      }
      expect(h.store.getReport(report.reportId)?.report).toEqual(report);
      expect(h.store.listReports()).toHaveLength(1);
    });
  }

  test('passes verified queue context into trusted candidate derivation', async () => {
    const relevantInputs = [
      {
        path: 'prompt.md',
        kind: 'prompt' as const,
        sha256: digest('prompt-policy'),
      },
      {
        path: 'schema.json',
        kind: 'schema' as const,
        sha256: digest('schema-policy'),
      },
      {
        path: 'model.json',
        kind: 'model-config' as const,
        sha256: digest('model-config'),
      },
      {
        path: 'policy.json',
        kind: 'policy' as const,
        sha256: digest('enforcement-policy'),
      },
    ];
    const report = signedReport(
      reportInput(CANDIDATE_B, BASE_B, { relevantInputs }),
    ).report;
    const derived = {
      target: report.target,
      candidateRevision: CANDIDATE_B,
      buildOrigin: 'attested',
      baseRevision: BASE_B,
      inputs: relevantInputs,
      metadata: report.metadata,
      bundle: report.bundle,
      targetBinding: { sha256: report.targetFingerprint },
      sourceClosure: { fingerprint: report.sourceClosure.fingerprint },
    } as unknown as DerivedPromotionCandidateInputs;
    const queueContext = {
      kind: 'merge-group' as const,
      queueRef: MERGE_GROUP_REF,
      candidateRevision: CANDIDATE_B,
      baseRevision: BASE_B,
      sourceRevision: CANDIDATE_A,
    };
    const seen: PromotionInputDerivationOptions[] = [];
    const config = {
      repository: REPOSITORY,
      candidateBranch: PROMOTION_CANDIDATE_BRANCH,
      baseBranch: PROMOTION_BASE_BRANCH,
      channel: 'stable',
      derivation: {},
      intendedUse: report.intendedUse,
      reviewProvider: report.reviewProvider,
    } as PromotionServiceConfig;
    const resolver = createPromotionCurrentStateResolver(config, {
      validator: {
        version: report.validation.validatorVersion,
        digest: report.validation.validatorDigest,
        validate: () => report.validation,
      },
      getReport: () => undefined,
      listReports: () => [],
      deriveInputs: (options) => {
        seen.push(options);
        return derived;
      },
    });
    const current = await resolver({
      repository: REPOSITORY,
      candidateBranch: PROMOTION_CANDIDATE_BRANCH,
      candidateRevision: CANDIDATE_B,
      baseBranch: PROMOTION_BASE_BRANCH,
      baseRevision: BASE_B,
      reportId: report.reportId,
      incomingReport: report,
      queueContext,
    });
    expect(current).not.toBeNull();
    expect(seen).toHaveLength(1);
    expect(seen[0]!.queueContext).toEqual(queueContext);
    expect(seen[0]!.expectedCandidateRevision).toBe(CANDIDATE_B);
    expect(seen[0]!.expectedBaseRevision).toBe(BASE_B);
  });

  test('rejects forged and revoked signatures before any GitHub call', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const forged: PromotionReportEnvelope = {
      ...fixture.envelope,
      signature: {
        ...fixture.envelope.signature,
        signatureBase64: Buffer.alloc(64).toString('base64'),
      },
    };
    let resolverCalls = 0;
    const h = harness({
      current: fixture.report,
      resolveCurrentState: () => {
        resolverCalls += 1;
        return stateFrom(fixture.report);
      },
    });
    expect(() => h.app.verifyIncomingEnvelope(forged)).toThrow(
      'PROMOTION_SIGNATURE_INVALID',
    );
    expect(() => h.app.verifyIncomingEnvelope(fixture.envelope)).not.toThrow();
    await expect(h.app.ingestReport(forged)).rejects.toThrow(
      'promotion report verification failed',
    );
    expect(h.github.headCalls).toBe(0);
    const forgedResult = await h.app.reconcile({ reportEnvelope: forged });
    expect(forgedResult.ok).toBe(false);
    expect(forgedResult.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(forgedResult.check).toBeNull();
    expect(forgedResult.dashboard).toBeNull();
    expect(h.github.headCalls).toBe(0);
    expect(h.github.checkInputs).toHaveLength(0);
    expect(h.github.dashboardWrites).toBe(0);
    expect(h.github.getPermissionCalls).toBe(0);
    expect(resolverCalls).toBe(0);
    expect(h.store.listReports()).toHaveLength(0);

    const revoked = harness({
      current: fixture.report,
      enrollment: {
        ...enrollmentFor(),
        revokedSignerIds: [signerId],
      },
    });
    await expect(revoked.app.ingestReport(fixture.envelope)).rejects.toThrow(
      'PROMOTION_SIGNER_REVOKED',
    );
    const revokedResult = await revoked.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(revokedResult.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(revokedResult.reasons.join(' ')).toContain(
      'PROMOTION_SIGNER_REVOKED',
    );
    expect(revoked.github.headCalls).toBe(0);
    expect(revoked.github.checkInputs).toHaveLength(0);
    expect(revoked.github.dashboardWrites).toBe(0);
    expect(revoked.store.listReports()).toHaveLength(0);
  });

  test('rejects expired and wrong-target envelopes before any GitHub call', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const expired = harness({ current: fixture.report });
    expired.clock.nowMs = Date.parse(EXPIRES) + 1;
    const expiredResult = await expired.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(expiredResult.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(expiredResult.reasons.join(' ')).toContain(
      'PROMOTION_REPORT_EXPIRED',
    );
    expect(expired.github.headCalls).toBe(0);
    expect(expired.store.listReports()).toHaveLength(0);

    const wrongTarget = signedReport(
      reportInput(CANDIDATE_A, BASE_A, {
        target: { ...TARGET, channel: 'next' },
      }),
    );
    const h = harness({ current: wrongTarget.report });
    const targetResult = await h.app.reconcile({
      reportEnvelope: wrongTarget.envelope,
    });
    expect(targetResult.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(targetResult.reasons.join(' ')).toContain(
      'PROMOTION_TARGET_MISMATCH',
    );
    expect(h.github.headCalls).toBe(0);
    expect(h.store.listReports()).toHaveLength(0);
  });

  test('fails closed when the trusted current-state resolver is missing', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ resolveCurrentState: null });
    const result = await h.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('CURRENT_STATE_RESOLVER_MISSING');
    expect(result.check?.conclusion).toBe('failure');
  });

  test('rejects a tampered signed report before recording an approval', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);

    const tampered: PromotionReportEnvelope = {
      ...fixture.envelope,
      report: {
        ...fixture.envelope.report,
        candidateRevision: CANDIDATE_B,
        sourceClosure: {
          ...fixture.envelope.report.sourceClosure,
          revision: CANDIDATE_B,
        },
      },
    };
    const result = await h.app.reconcile({ reportEnvelope: tampered });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(result.reasons.join(' ')).toContain('PROMOTION_REPORT');
    expect(h.store.listReports()).toHaveLength(1);
  });

  test('fails closed on a missing report', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    const result = await h.app.reconcile();
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('REPORT_MISSING');
    expect(result.check?.conclusion).toBe('failure');
    expect(h.github.dashboardWrites).toBe(1);
  });

  test('selects the newest report for the exact revisions after rollback', async () => {
    const first = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const latestMatch = signedReport(
      reportInput(CANDIDATE_A, BASE_A, {
        createdAtIso: '2026-12-03T00:30:00.000Z',
      }),
    );
    const otherCandidate = signedReport(
      reportInput(CANDIDATE_B, BASE_A, {
        createdAtIso: '2026-12-03T01:00:00.000Z',
      }),
    );
    const otherBase = signedReport(
      reportInput(CANDIDATE_A, BASE_B, {
        createdAtIso: '2026-12-03T02:00:00.000Z',
      }),
    );
    let current = first.report;
    const resolvedIds: (string | null)[] = [];
    const h = harness({
      resolveCurrentState: (input) => {
        resolvedIds.push(input.reportId);
        return stateFrom(current);
      },
    });
    await h.app.reconcile({ reportEnvelope: first.envelope });
    current = latestMatch.report;
    await h.app.reconcile({ reportEnvelope: latestMatch.envelope });
    expect((await approve(h, latestMatch.report)).gate?.ok).toBe(true);

    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_B;
    current = otherCandidate.report;
    await h.app.ingestReport(otherCandidate.envelope);
    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_A;
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    current = otherBase.report;
    await h.app.ingestReport(otherBase.envelope);

    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_A;
    current = latestMatch.report;
    resolvedIds.length = 0;
    const rolledBack = await h.app.reconcile();
    expect(rolledBack.ok).toBe(true);
    expect(rolledBack.report?.reportId).toBe(latestMatch.report.reportId);
    expect(resolvedIds).toContain(latestMatch.report.reportId);
    expect(resolvedIds).not.toContain(otherBase.report.reportId);

    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_B;
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    resolvedIds.length = 0;
    const missing = await h.app.reconcile();
    expect(missing.ok).toBe(false);
    expect(missing.reason).toBe('REPORT_MISSING');
    expect(missing.report).toBeNull();
    expect(missing.check?.conclusion).toBe('failure');
    expect(resolvedIds).toEqual([]);
  });

  test('fails when dev and main are identical', async () => {
    const h = harness();
    h.github.heads[PROMOTION_BASE_BRANCH] = CANDIDATE_A;
    const result = await h.app.reconcile();
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('NO_PROMOTION_DELTA');
    expect(result.check).toBeNull();
    expect(result.dashboard).toBeNull();
  });

  test('rejects a report whose exact candidate/base moved', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const moved = signedReport(reportInput(CANDIDATE_B, BASE_B));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_B;
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    h.setCurrent(moved.report);
    const result = await h.app.reconcile({ reportId: fixture.report.reportId });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(result.reasons.join(' ')).toContain('CANDIDATE');
    expect(result.check?.conclusion).toBe('failure');
  });

  test('fails an expired report', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    h.clock.nowMs = Date.parse(EXPIRES) + 1;
    const result = await h.app.reconcile({ reportId: fixture.report.reportId });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(result.reasons.join(' ')).toContain('PROMOTION_REPORT_EXPIRED');
    expect(result.check?.conclusion).toBe('failure');
  });

  test('re-checks actor permission on every use and fails closed on revocation', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    expect((await approve(h, fixture.report)).gate?.ok).toBe(true);
    h.github.permissions.set('maintainer', new Error('revoked'));
    const result = await h.app.reconcile({ reportId: fixture.report.reportId });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('PERMISSION_LOOKUP_FAILED');
    expect(result.check?.conclusion).toBe('failure');
  });

  test('treats pending prerequisites as in-progress, not success', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({
      current: fixture.report,
      resolvePrerequisites: () => [
        { name: 'insights-verification', status: 'success' },
        { name: 'compatibility', status: 'pending' },
      ],
    });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);
    const result = await h.app.reconcile({ reportId: fixture.report.reportId });
    expect(result.ok).toBe(false);
    expect(result.gateStatus).toBe('in_progress');
    expect(result.reason).toBe('PREREQUISITES_PENDING');
    expect(result.check?.status).toBe('in_progress');
    expect(result.check?.conclusion).toBeNull();
  });

  test('fails when a prerequisite fails and when its resolver throws', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const failed = harness({
      current: fixture.report,
      resolvePrerequisites: () => [
        { name: 'insights-verification', status: 'failure' },
      ],
    });
    failed.github.permissions = new Map([
      ['maintainer', maintainerPermission(1001, 'maintainer')],
    ]);
    await failed.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(failed, fixture.report);
    const failedResult = await failed.app.reconcile({
      reportId: fixture.report.reportId,
    });
    expect(failedResult.ok).toBe(false);
    expect(failedResult.reason).toBe('PREREQUISITES_FAILED');

    const broken = harness({
      current: fixture.report,
      resolvePrerequisites: () => {
        throw new Error('unavailable');
      },
    });
    await broken.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(broken, fixture.report);
    const brokenResult = await broken.app.reconcile({
      reportId: fixture.report.reportId,
    });
    expect(brokenResult.ok).toBe(false);
    expect(brokenResult.reason).toBe('PREREQUISITES_UNAVAILABLE');
  });
});

describe('promotion carry-forward and idempotence', () => {
  test('carries an approval across an unrelated head move and records the comparison', async () => {
    const first = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const next = signedReport(reportInput(CANDIDATE_B, BASE_B));
    expect(next.report.reviewedRelevantInputFingerprint).toBe(
      first.report.reviewedRelevantInputFingerprint,
    );
    const h = harness({ current: first.report });
    await h.app.reconcile({ reportEnvelope: first.envelope });
    const approval = await approve(h, first.report);
    expect(approval.gate?.ok).toBe(true);

    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_B;
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    h.setCurrent(next.report);
    const result = await h.app.reconcile({ reportEnvelope: next.envelope });
    expect(result.ok).toBe(true);
    expect(result.decision?.mode).toBe('carried-forward');
    expect(result.decision?.comparisonId).toBeTruthy();
    expect(result.check?.headSha).toBe(CANDIDATE_B);
    expect(result.report?.candidateRevision).toBe(CANDIDATE_B);
    const comparison = h.store.getCarryForward(result.decision!.comparisonId!);
    expect(comparison?.result).toBe('match');
    expect(comparison?.approvalId).toBe(result.decision?.approvalId ?? '');
    expect(comparison?.targetReportId).toBe(next.report.reportId);
  });

  test('invalidates carry-forward when a relevant input changes', async () => {
    const first = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: first.report });
    await h.app.reconcile({ reportEnvelope: first.envelope });
    await approve(h, first.report);

    const changedInputs = [
      {
        path: 'patches-list.json',
        kind: 'compiled-metadata' as const,
        sha256: digest('metadata-changed'),
      },
      {
        path: 'insights/methodology.md',
        kind: 'policy' as const,
        sha256: digest('methodology'),
      },
    ];
    const changed = signedReport(
      reportInput(CANDIDATE_B, BASE_B, {
        relevantInputs: changedInputs,
        metadata: {
          path: 'patches-list.json',
          sha256: digest('metadata-changed'),
        },
      }),
    );
    expect(changed.report.reviewedRelevantInputFingerprint).not.toBe(
      first.report.reviewedRelevantInputFingerprint,
    );
    h.github.heads[PROMOTION_CANDIDATE_BRANCH] = CANDIDATE_B;
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    h.setCurrent(changed.report);
    const result = await h.app.reconcile({ reportEnvelope: changed.envelope });
    expect(result.ok).toBe(false);
    expect(result.decision?.mode).toBeNull();
    expect(result.reason).toBe('NO_APPROVAL');
    expect(result.check?.headSha).toBe(CANDIDATE_B);
    const comparisons = h.store.listCarryForwards(changed.report.reportId);
    expect(comparisons).toHaveLength(1);
    expect(comparisons[0]!.result).toBe('mismatch');
    expect(comparisons[0]!.reasons.join(' ')).toContain('FINGERPRINT_MISMATCH');
  });

  test('updates one check run and one bot comment across identical reconciliations', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    const first = await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);
    const second = await h.app.reconcile({
      reportId: fixture.report.reportId,
    });
    const third = await h.app.reconcile({
      reportId: fixture.report.reportId,
    });
    expect(second.ok).toBe(true);
    expect(third.ok).toBe(true);
    expect(first.check?.created).toBe(true);
    expect(second.check?.created).toBe(false);
    expect(third.check?.created).toBe(false);
    expect(second.check?.checkRunId).toBe(third.check?.checkRunId);
    expect(
      h.github.checkInputs.filter((input) => input.headSha === CANDIDATE_A)
        .length,
    ).toBeGreaterThan(0);
    expect(h.github.comments).toHaveLength(1);
    expect(second.dashboard?.commentId).toBe(third.dashboard?.commentId);
    expect(third.dashboard?.commentCreated).toBe(false);
  });
});

describe('promotion publication safety boundary', () => {
  test('fails closed without a durable lease or without a serialized writer', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));

    const noLease = harness({
      current: fixture.report,
      leaseHolderId: null,
    });
    const leaseResult = await noLease.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(leaseResult.ok).toBe(false);
    expect(leaseResult.reason).toBe('LEASE_UNAVAILABLE');
    expect(noLease.github.dashboardWrites).toBe(0);
    expect(noLease.github.checkInputs).toEqual([]);

    const noWriter = harness({
      current: fixture.report,
      publicationWriter: null,
    });
    const writerResult = await noWriter.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(writerResult.ok).toBe(false);
    expect(writerResult.reason).toBe('PUBLICATION_RACE_UNRESOLVED');
    expect(writerResult.publicationSerialization).toBe('unresolved');
    expect(noWriter.github.dashboardWrites).toBe(0);
    expect(noWriter.github.checkInputs).toEqual([]);
  });

  test('does not publish when another holder owns the target lease', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    h.store.acquireTargetLease({
      target: { ...TARGET },
      holderId: 'other-reconciler',
      leaseMs: 60_000,
      nowMs: NOW,
    });
    const result = await h.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('LEASE_UNAVAILABLE');
    expect(result.dashboard).toBeNull();
    expect(result.check).toBeNull();
    expect(h.github.dashboardWrites).toBe(0);
    expect(h.github.checkInputs).toEqual([]);
  });

  test('does not let a recorded delivery suppress a retry after publication failure', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);
    const body = signedBody(pushBody(CANDIDATE_A));
    const deliveryId = '44444444-2222-4333-8444-555555555555';
    h.github.checkFailuresRemaining = 1;
    const first = await h.app.handleWebhook({
      headers: webhookHeaders('push', body, deliveryId),
      rawBody: body,
    });
    expect(first.status).toBe('processed');
    expect(first.gate?.reason).toBe('CHECK_PUBLICATION_FAILED');
    expect(first.gate?.check).toBeNull();
    const retried = await h.app.handleWebhook({
      headers: webhookHeaders('push', body, deliveryId),
      rawBody: body,
    });
    expect(retried.status).toBe('duplicate');
    expect(retried.gate?.ok).toBe(true);
    expect(retried.gate?.check?.conclusion).toBe('success');
  });

  test('retries a failed check publication instead of treating it as complete', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    await approve(h, fixture.report);
    h.github.checkFailuresRemaining = 1;
    const failed = await h.app.reconcile({
      reportId: fixture.report.reportId,
    });
    expect(failed.ok).toBe(false);
    expect(failed.reason).toBe('CHECK_PUBLICATION_FAILED');
    expect(failed.check).toBeNull();
    const retried = await h.app.retry();
    expect(retried.ok).toBe(true);
    expect(retried.check?.conclusion).toBe('success');
  });

  test('serializes delayed publications so a stale success cannot overwrite a fresh failure', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    const approved = await approve(h, fixture.report);
    expect(approved.gate?.ok).toBe(true);

    const delay = Promise.withResolvers<void>();
    const started = Promise.withResolvers<void>();
    h.github.checkPublishGate = () => delay.promise;
    h.github.checkPublishStarted = () => started.resolve();

    const first = h.app.reconcile({ reportId: fixture.report.reportId });
    await started.promise;
    const live = h.store.getTargetLease({ ...TARGET })!;
    h.store.releaseTargetLease({
      target: { ...TARGET },
      holderId: 'reconciler-test',
      fencingToken: live.fencingToken,
      nowMs: NOW,
    });
    const approval = h.store.listApprovals(fixture.report.reportId)[0]!;
    h.store.revokeApproval({
      revocationId: 'rv-race',
      approvalId: approval.approvalId,
      reason: 'revoked during in-flight publication',
      revokedAtMs: NOW,
      actor: { numericId: 1001, login: 'maintainer', kind: 'user' },
    });
    const second = h.app.reconcile({ reportId: fixture.report.reportId });
    delay.resolve();
    const firstResult = await first;
    const secondResult = await second;

    expect(firstResult.gateStatus).toBe('failure');
    expect(firstResult.reason).toBe('LEASE_LOST');
    expect(firstResult.check?.conclusion).not.toBe('success');
    expect(firstResult.check?.conclusion).toBe('failure');
    expect(secondResult.ok).toBe(false);
    expect(secondResult.reason).toBe('APPROVAL_REVOKED');
    expect(h.writer.maxActive).toBe(1);
    expect(h.github.checks).toHaveLength(1);
    expect(h.github.checks[0]!.conclusion).toBe('failure');
    expect(h.github.comments).toHaveLength(1);
    expect(h.github.comments[0]!.body).not.toContain('Approved by @maintainer');
  });
});

describe('promotion approval withdrawal and base movement', () => {
  async function approved() {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    const result = await approve(h, fixture.report);
    expect(result.gate?.ok).toBe(true);
    return { h, ...fixture };
  }

  test('rejects a comment whose signed sender is not the comment author', async () => {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    const result = await approve(h, fixture.report, {
      senderId: 1002,
      senderLogin: 'admin',
    });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('COMMENT_SENDER_MISMATCH');
    expect(h.store.listApprovals()).toEqual([]);
  });

  test('rejects an alternate editor of an existing approval comment', async () => {
    const { h, report } = await approved();
    const result = await approve(h, report, {
      action: 'edited',
      body: 'withdrawn',
      senderId: 1002,
      senderLogin: 'admin',
    });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('ALTERNATE_COMMENT_EDITOR');
    expect(h.store.listApprovals(report.reportId)).toHaveLength(1);
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.check?.conclusion).toBe('failure');
    expect(h.github.checks[0]?.conclusion).toBe('failure');
  });

  test('revalidates a deleted approval even when the sender is a bot', async () => {
    const { h, report } = await approved();
    const result = await approve(h, report, {
      action: 'deleted',
      senderId: 9002,
      senderLogin: 'moderation-bot',
      senderType: 'Bot',
    });
    expect(result.status).toBe('rejected');
    expect(result.reason).toBe('WEBHOOK_SENDER_NOT_HUMAN');
    expect(result.gate?.ok).toBe(false);
    expect(h.github.checks[0]?.conclusion).toBe('failure');
  });

  test('a failed check write leaves the remote success until recovery', async () => {
    const { h, report } = await approved();
    h.github.checkFailuresRemaining = 1;
    const result = await approve(h, report, {
      action: 'edited',
      body: 'withdrawn',
    });
    expect(result.gate?.reason).toBe('CHECK_PUBLICATION_FAILED');
    expect(result.gate?.ok).toBe(false);
    expect(h.github.checks[0]?.conclusion).toBe('success');
    const recovered = await h.app.revalidate();
    expect(recovered.check?.conclusion).toBe('failure');
    expect(h.github.checks[0]?.conclusion).toBe('failure');
  });

  test('revoking through an edited-away command invalidates the check immediately', async () => {
    const { h, report } = await approved();
    const approval = h.store.listApprovals(report.reportId)[0]!;
    const result = await approve(h, report, {
      action: 'edited',
      body: 'approval withdrawn',
    });
    expect(result.status).toBe('processed');
    expect(result.reason).toBe('APPROVAL_COMMAND_WITHDRAWN');
    expect(h.store.getRevocation(approval.approvalId)).not.toBeNull();
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.reason).toBe('APPROVAL_REVOKED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('deleting the approval comment revokes authorization', async () => {
    const { h, report } = await approved();
    const approval = h.store.listApprovals(report.reportId)[0]!;
    const result = await approve(h, report, {
      action: 'deleted',
      body: promotionApprovalCommand(
        report.reportId,
        report.reviewedRelevantInputFingerprint,
      ),
    });
    expect(result.status).toBe('processed');
    expect(result.reason).toBe('APPROVAL_COMMENT_DELETED');
    expect(h.store.getRevocation(approval.approvalId)).not.toBeNull();
    expect(result.gate?.reason).toBe('APPROVAL_REVOKED');
    expect(result.gate?.check?.conclusion).toBe('failure');
  });

  test('an authenticated main push re-reconciles and invalidates without new research', async () => {
    const { h, report } = await approved();
    const reportsBefore = h.store.listReports().length;
    const movedBase = signedReport(reportInput(CANDIDATE_A, BASE_B));
    h.github.heads[PROMOTION_BASE_BRANCH] = BASE_B;
    h.setCurrent(movedBase.report);
    const body = signedBody(pushBody(BASE_B, 'refs/heads/main'));
    const result = await h.app.handleWebhook({
      headers: webhookHeaders(
        'push',
        body,
        '33333333-2222-4333-8444-555555555555',
      ),
      rawBody: body,
    });
    expect(result.status).toBe('processed');
    expect(result.reason).toBe('BASE_REF_CHANGED');
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.candidateRevision).toBe(CANDIDATE_A);
    expect(result.gate?.check?.conclusion).toBe('failure');
    expect(h.store.listReports()).toHaveLength(reportsBefore);
    expect(h.store.getReport(report.reportId)?.baseRevision).toBe(BASE_A);
  });

  test('revalidate expires an old approval and republishes failure', async () => {
    const { h, report } = await approved();
    h.clock.nowMs = Date.parse(EXPIRES) + 1;
    const result = await h.app.revalidate();
    expect(result.ok).toBe(false);
    expect(result.check?.conclusion).toBe('failure');
    expect(result.reasons.join(' ')).toContain('PROMOTION_REPORT_EXPIRED');
    expect(h.store.getReport(report.reportId)).not.toBeNull();
  });
});

describe('promotion production report and live approval comment', () => {
  async function approvedFixture() {
    const fixture = signedReport(reportInput(CANDIDATE_A, BASE_A));
    const h = harness({ current: fixture.report });
    await h.app.reconcile({ reportEnvelope: fixture.envelope });
    const result = await approve(h, fixture.report);
    expect(result.gate?.ok).toBe(true);
    return { h, ...fixture };
  }

  test('rejects controlled-test reports with NON_PRODUCTION_REPORT before approval', async () => {
    const fixture = signedReport(
      reportInput(CANDIDATE_A, BASE_A, { intendedUse: 'controlled-test' }),
    );
    const h = harness({ current: fixture.report });
    const result = await h.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('NON_PRODUCTION_REPORT');
    expect(result.check?.conclusion).toBe('failure');
    expect(h.store.listReports()).toEqual([]);
  });

  test('rejects fake/non-production providers with NON_PRODUCTION_REPORT', async () => {
    const fakeProvider = {
      kind: 'fake' as const,
      production: false,
      identityDigest: digest('fake-provider'),
    };
    expect(() =>
      buildPromotionReport(
        reportInput(CANDIDATE_A, BASE_A, {
          reviewProvider: fakeProvider,
        }),
      ),
    ).toThrow();

    const fixture = signedReport(
      reportInput(CANDIDATE_A, BASE_A, {
        intendedUse: 'controlled-test',
        reviewProvider: fakeProvider,
      }),
    );
    const h = harness({ current: fixture.report });
    const result = await h.app.reconcile({
      reportEnvelope: fixture.envelope,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('NON_PRODUCTION_REPORT');
    expect(result.check?.conclusion).toBe('failure');
    expect(h.store.listReports()).toEqual([]);
  });

  test('invalidates authorization when the live approval comment was withdrawn without a delivery', async () => {
    const { h, report } = await approvedFixture();
    h.github.reviewComments.set(555, {
      ...h.github.reviewComments.get(555)!,
      body: 'withdrawn quietly',
    });
    const result = await h.app.reconcile({
      reportId: report.reportId,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('APPROVAL_COMMENT_WITHDRAWN');
    expect(result.check?.conclusion).toBe('failure');
  });

  test('invalidates authorization when the live comment author no longer matches', async () => {
    const { h, report } = await approvedFixture();
    h.github.reviewComments.set(555, {
      ...h.github.reviewComments.get(555)!,
      user: { id: 9999, login: 'impostor', type: 'User' },
    });
    const result = await h.app.reconcile({
      reportId: report.reportId,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('APPROVAL_COMMENT_AUTHOR_MISMATCH');
    expect(result.check?.conclusion).toBe('failure');
  });

  test('invalidates authorization when the live approval comment is gone', async () => {
    const { h, report } = await approvedFixture();
    h.github.reviewComments.delete(555);
    const result = await h.app.reconcile({
      reportId: report.reportId,
    });
    expect(result.ok).toBe(false);
    expect(result.reason).toBe('APPROVAL_COMMENT_UNAVAILABLE');
    expect(result.check?.conclusion).toBe('failure');
  });
});
