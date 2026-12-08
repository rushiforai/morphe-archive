// Synthetic end-to-end test of the promotion gate composition.
//
// HARNESS-ONLY: this file makes no GitHub network request, no provider/model
// call and no deployment. The signed report below declares an OMP-shaped
// production review provider solely to exercise the gate mechanics. That
// declaration is test-shaped, not evidence that a production provider ran, and
// must never be cited as production evidence or as an approved promotion.
//
// The test composes the real report builder/signer, the real SQLite promotion
// store and the real `PromotionApp` gate with an in-memory GitHub transport
// that simulates branch, pull-request, comment, dashboard and check APIs.

import { describe, expect, test } from 'bun:test';
import { createHmac, generateKeyPairSync } from 'node:crypto';
import {
  PROMOTION_BASE_BRANCH,
  PROMOTION_CANDIDATE_BRANCH,
  PROMOTION_CHECK_NAME,
} from './promotion-github';
import type {
  GitHubBranchRef,
  GitHubCheckRun,
  GitHubCheckRunInput,
  GitHubCommitInfo,
  GitHubComparison,
  GitHubIssueComment,
  GitHubMergeQueueEntry,
  GitHubPullRequest,
  GitHubRepositoryPermission,
} from './promotion-github';
import {
  PromotionApp,
  promotionApprovalCommand,
  type PromotionGitHub,
  type PromotionPublicationWriter,
} from './promotion-app';
import {
  buildPromotionReport,
  signPromotionReport,
  type PromotionCurrentState,
  type PromotionReport,
  type PromotionReportEnvelope,
  type PromotionReportInput,
  type PromotionSignerEnrollment,
} from '../../tools/insights-review/src/promotion-report';
import {
  createPromotionStore,
  type PromotionStore,
} from '../../tools/insights-review/src/promotion-store';
import { sha256Hex } from '../../tools/insights-review/src/paths';

const REPOSITORY = 'owner/repo';
const BOT_USER_ID = 9001;
const DASHBOARD = 7;
const WEBHOOK_SECRET = 'promotion-e2e-webhook-secret';
const MAINTAINER_ID = 1001;
const MAINTAINER_LOGIN = 'maintainer';
const NOW = Date.parse('2026-12-03T12:00:00.000Z');
const CREATED = '2026-12-03T00:00:00.000Z';
const EXPIRES = '2026-12-04T00:00:00.000Z';
const CANDIDATE = 'a'.repeat(40);
const BASE = 'b'.repeat(40);

const TARGET = {
  repository: REPOSITORY,
  candidateBranch: PROMOTION_CANDIDATE_BRANCH,
  baseBranch: PROMOTION_BASE_BRANCH,
  channel: 'stable',
} as const;

const digest = (label: string): string => sha256Hex(`e2e:${label}`);

const { privateKey, publicKey } = generateKeyPairSync('ed25519');
const privateKeyPem = privateKey
  .export({ type: 'pkcs8', format: 'pem' })
  .toString();
const signerId = 'e2e-promotion-signer';

const ENROLLMENT: PromotionSignerEnrollment = {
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

function reportInput(
  overrides: Partial<PromotionReportInput> = {},
): PromotionReportInput {
  return {
    target: { ...TARGET },
    candidateRevision: CANDIDATE,
    baseRevision: BASE,
    intendedUse: 'real-approval',
    // HARNESS-ONLY provider shape: no provider call occurs in this test.
    reviewProvider: {
      kind: 'omp',
      production: true,
      identityDigest: digest('review-provider'),
    },
    relevantInputs: [
      {
        path: 'patches-list.json',
        kind: 'compiled-metadata',
        sha256: digest('metadata'),
      },
      {
        path: 'insights/methodology.md',
        kind: 'policy',
        sha256: digest('methodology'),
      },
    ],
    metadata: { path: 'patches-list.json', sha256: digest('metadata') },
    bundle: { version: '1.2.3', sha256: digest('bundle') },
    targetFingerprint: digest('target-fingerprint'),
    sourceClosure: {
      revision: CANDIDATE,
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
      agent: 'e2e-agent',
      result: 'advisory synthetic research',
      verdictRefs: [],
    },
    createdAtIso: CREATED,
    expiresAtIso: EXPIRES,
    ...overrides,
  };
}

function signedFixture(overrides: Partial<PromotionReportInput> = {}): {
  report: PromotionReport;
  envelope: PromotionReportEnvelope;
} {
  const report = buildPromotionReport(reportInput(overrides));
  return {
    report,
    envelope: signPromotionReport({ report, signerId, privateKeyPem }),
  };
}

const MAINTAINER_PERMISSION: GitHubRepositoryPermission = {
  permission: 'write',
  roleName: 'maintain',
  user: { id: MAINTAINER_ID, login: MAINTAINER_LOGIN, type: 'User' },
  userPermissions: {
    admin: false,
    maintain: true,
    push: true,
    triage: true,
    pull: true,
  },
  raw: {},
};

/**
 * Minimal in-memory stand-in for the GitHub App transport. It never opens a
 * socket or reads credentials; every branch, comment, dashboard and check
 * value is local test state.
 */
class InMemoryPromotionGitHub implements PromotionGitHub {
  readonly heads = new Map<string, string>([
    [PROMOTION_CANDIDATE_BRANCH, CANDIDATE],
    [PROMOTION_BASE_BRANCH, BASE],
  ]);
  readonly queueHeads = new Map<string, string>();
  mergeQueueEntries: GitHubMergeQueueEntry[] = [];
  readonly commits = new Map<string, GitHubCommitInfo>();
  readonly permissions = new Map<string, GitHubRepositoryPermission>([
    [MAINTAINER_LOGIN, MAINTAINER_PERMISSION],
  ]);
  /** Issue comments visible to the live revalidation API. */
  readonly issueComments = new Map<number, GitHubIssueComment>();
  pullRequest: GitHubPullRequest | null = null;
  readonly checks: GitHubCheckRun[] = [];
  readonly checkInputs: GitHubCheckRunInput[] = [];
  readonly comments: GitHubIssueComment[] = [];
  dashboardWrites = 0;
  private nextCheckId = 100;
  private nextCommentId = 200;

  async getBranchHead(branch: string): Promise<GitHubBranchRef> {
    const sha = this.heads.get(branch);
    if (!sha) throw new Error(`unknown branch ${branch}`);
    return {
      ref: `refs/heads/${branch}`,
      nodeId: null,
      object: { type: 'commit', sha },
    };
  }

  async getRef(ref: string): Promise<GitHubBranchRef> {
    const queueSha = this.queueHeads.get(ref);
    if (queueSha)
      return {
        ref,
        nodeId: null,
        object: { type: 'commit', sha: queueSha },
      };
    const branch = ref.startsWith('refs/heads/')
      ? ref.slice('refs/heads/'.length)
      : null;
    if (branch) return this.getBranchHead(branch);
    throw new Error(`unsupported ref ${ref}`);
  }

  async compareCommits(base: string, head: string): Promise<GitHubComparison> {
    if (base === head)
      return { status: 'identical', aheadBy: 0, behindBy: 0, totalCommits: 0 };
    return { status: 'ahead', aheadBy: 1, behindBy: 0, totalCommits: 1 };
  }

  async getMergeQueueEntries(): Promise<readonly GitHubMergeQueueEntry[]> {
    return [...this.mergeQueueEntries];
  }

  async getCommit(sha: string): Promise<GitHubCommitInfo> {
    const commit = this.commits.get(sha);
    if (!commit) throw new Error(`unknown commit ${sha}`);
    return commit;
  }

  async listPullRequests(query: {
    state?: 'open' | 'closed' | 'all';
    head?: string;
    base?: string;
  }): Promise<GitHubPullRequest[]> {
    if (
      this.pullRequest &&
      (query.head === undefined || query.head === PROMOTION_CANDIDATE_BRANCH) &&
      (query.base === undefined || query.base === PROMOTION_BASE_BRANCH)
    )
      return [this.pullRequest];
    return [];
  }

  async getRepositoryPermission(
    login: string,
  ): Promise<GitHubRepositoryPermission> {
    const permission = this.permissions.get(login);
    if (!permission) throw new Error(`no permission configured for ${login}`);
    return permission;
  }

  async getIssueComment(commentId: number): Promise<GitHubIssueComment> {
    const comment = this.issueComments.get(commentId);
    if (!comment) throw new Error(`no comment ${commentId}`);
    return comment;
  }

  async ensurePromotionDashboard(input: {
    title: string;
    body: string;
    draft?: boolean;
  }): Promise<{
    pullRequest: GitHubPullRequest;
    created: boolean;
    updated: boolean;
  }> {
    this.dashboardWrites += 1;
    const head = await this.getBranchHead(PROMOTION_CANDIDATE_BRANCH);
    const base = await this.getBranchHead(PROMOTION_BASE_BRANCH);
    if (!this.pullRequest) {
      this.pullRequest = {
        number: DASHBOARD,
        state: 'open',
        title: input.title,
        body: input.body,
        draft: input.draft ?? false,
        merged: false,
        head: {
          ref: PROMOTION_CANDIDATE_BRANCH,
          sha: head.object.sha,
          repository: REPOSITORY,
        },
        base: {
          ref: PROMOTION_BASE_BRANCH,
          sha: base.object.sha,
          repository: REPOSITORY,
        },
        user: { id: BOT_USER_ID, login: 'promotion-bot', type: 'Bot' },
        htmlUrl: `https://example.invalid/${REPOSITORY}/pull/${DASHBOARD}`,
        updatedAt: CREATED,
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
      head: { ...this.pullRequest.head, sha: head.object.sha },
      base: { ...this.pullRequest.base, sha: base.object.sha },
    };
    return { pullRequest: this.pullRequest, created: false, updated };
  }

  async upsertPullRequestComment(
    number: number,
    marker: string,
    body: string,
    trustedBotUserId: number,
  ): Promise<{ comment: GitHubIssueComment; created: boolean }> {
    if (number !== DASHBOARD) throw new Error('unexpected dashboard number');
    if (trustedBotUserId !== BOT_USER_ID)
      throw new Error('unexpected trusted bot user');
    const existing = this.comments.find(
      (comment) =>
        comment.body.includes(marker) &&
        comment.user.id === trustedBotUserId &&
        comment.user.type === 'Bot',
    );
    if (existing) {
      existing.body = body;
      return { comment: existing, created: false };
    }
    const comment: GitHubIssueComment = {
      id: this.nextCommentId++,
      body,
      user: { id: BOT_USER_ID, login: 'promotion-bot', type: 'Bot' },
      createdAt: CREATED,
      updatedAt: CREATED,
      htmlUrl: `https://example.invalid/${REPOSITORY}/pull/${DASHBOARD}#issuecomment`,
    };
    this.comments.push(comment);
    return { comment, created: true };
  }

  async upsertCheckRun(input: GitHubCheckRunInput): Promise<{
    checkRun: GitHubCheckRun;
    created: boolean;
  }> {
    this.checkInputs.push(input);
    const existing = this.checks.find(
      (check) => check.name === input.name && check.headSha === input.headSha,
    );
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
      htmlUrl: `https://example.invalid/${REPOSITORY}/runs`,
      appId: 42,
      output: input.output ?? null,
    };
    this.checks.push(check);
    return { checkRun: check, created: true };
  }
}

class SerialPublicationWriter implements PromotionPublicationWriter {
  private tail: Promise<unknown> = Promise.resolve();

  serialize<T>(task: () => Promise<T>): Promise<T> {
    const run = this.tail.then(task, task);
    this.tail = run.then(
      () => undefined,
      () => undefined,
    );
    return run;
  }
}

interface Harness {
  readonly app: PromotionApp;
  readonly github: InMemoryPromotionGitHub;
  readonly store: PromotionStore;
  readonly clock: { nowMs: number };
  setCurrent(report: PromotionReport): void;
}

function currentStateFrom(report: PromotionReport): PromotionCurrentState {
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

function harness(): Harness {
  const clock = { nowMs: NOW };
  const github = new InMemoryPromotionGitHub();
  const store = createPromotionStore(':memory:', {
    enrollment: ENROLLMENT,
    migrationNowMs: NOW,
  });
  let current: PromotionReport | null = null;
  const app = new PromotionApp({
    github,
    store,
    repository: REPOSITORY,
    webhookSecret: WEBHOOK_SECRET,
    trustedBotUserId: BOT_USER_ID,
    resolveCurrentState: () => (current ? currentStateFrom(current) : null),
    resolvePrerequisites: () => [
      { name: 'Test & Build Gate', status: 'success' },
      { name: 'Insights Verification', status: 'success' },
    ],
    leaseHolderId: 'e2e-harness',
    publicationWriter: new SerialPublicationWriter(),
    now: () => clock.nowMs,
  });
  return {
    app,
    github,
    store,
    clock,
    setCurrent(report) {
      current = report;
    },
  };
}

function webhookHeaders(
  event: string,
  body: string,
  deliveryId: string,
): Record<string, string> {
  return {
    'x-github-delivery': deliveryId,
    'x-github-event': event,
    'x-hub-signature-256': `sha256=${createHmac('sha256', WEBHOOK_SECRET)
      .update(body)
      .digest('hex')}`,
  };
}

function issueCommentBody(options: {
  body: string;
  action?: 'created' | 'edited' | 'deleted';
  commentId?: number;
}): Record<string, unknown> {
  const user = {
    id: MAINTAINER_ID,
    login: MAINTAINER_LOGIN,
    type: 'User',
  };
  return {
    action: options.action ?? 'created',
    issue: { number: DASHBOARD, pull_request: {} },
    comment: {
      id: options.commentId ?? 555,
      body: options.body,
      user,
      author_association: 'MEMBER',
    },
    repository: { full_name: REPOSITORY },
    sender: user,
  };
}

function mergeGroupBody(
  headSha: string,
  baseSha: string,
  headRef = MERGE_GROUP_REF,
): Record<string, unknown> {
  return {
    action: 'checks_requested',
    merge_group: {
      head_ref: headRef,
      head_sha: headSha,
      base_ref: `refs/heads/${PROMOTION_BASE_BRANCH}`,
      base_sha: baseSha,
    },
    repository: { full_name: REPOSITORY },
    sender: { id: 1, login: 'sender', type: 'User' },
  };
}

const MERGE_GROUP_REF = 'refs/heads/gh-readonly-queue/main/pr-42-e2e-feature';

async function approve(
  h: Harness,
  report: PromotionReport,
  options: {
    fingerprint?: string;
    body?: string;
    action?: 'created' | 'edited' | 'deleted';
    commentId?: number;
  } = {},
) {
  const commentId = options.commentId ?? 555;
  const body =
    options.body ??
    promotionApprovalCommand(
      report.reportId,
      options.fingerprint ?? report.reviewedRelevantInputFingerprint,
    );
  const payload = issueCommentBody({
    body,
    action: options.action,
    commentId,
  });
  if (options.action === 'deleted') {
    h.github.issueComments.delete(commentId);
  } else {
    h.github.issueComments.set(commentId, {
      id: commentId,
      body,
      user: { id: MAINTAINER_ID, login: MAINTAINER_LOGIN, type: 'User' },
      createdAt: CREATED,
      updatedAt: CREATED,
      htmlUrl: `https://example.invalid/${REPOSITORY}/pull/${DASHBOARD}#issuecomment-${commentId}`,
    });
  }
  const text = JSON.stringify(payload);
  return h.app.handleWebhook({
    headers: webhookHeaders(
      'issue_comment',
      text,
      '01234567-89ab-4cde-8f01-e2e000000001',
    ),
    rawBody: text,
  });
}

async function deliverMergeGroup(
  h: Harness,
  headSha: string,
  baseSha: string,
  deliveryId = '01234567-89ab-4cde-8f01-e2e000000002',
) {
  const text = JSON.stringify(mergeGroupBody(headSha, baseSha));
  return h.app.handleWebhook({
    headers: webhookHeaders('merge_group', text, deliveryId),
    rawBody: text,
  });
}

describe('synthetic promotion gate end to end [harness-only]', () => {
  test('ingests only an intact signed envelope and fails without approval', async () => {
    const h = harness();
    const { report, envelope } = signedFixture();
    h.setCurrent(report);

    const tampered = JSON.parse(JSON.stringify(envelope)) as {
      report: { bundle: { version: string; sha256: string } };
    };
    tampered.report.bundle = {
      ...tampered.report.bundle,
      sha256: digest('tampered'),
    };
    expect(() => h.app.verifyIncomingEnvelope(tampered)).toThrow();
    expect(h.store.listReports()).toEqual([]);

    await h.app.ingestReport(envelope);
    expect(h.store.listReports()).toHaveLength(1);

    const gate = await h.app.reconcile();
    expect(gate.ok).toBe(false);
    expect(gate.gateStatus).toBe('failure');
    expect(gate.reason).toBe('NO_APPROVAL');
    expect(gate.report?.reportId).toBe(report.reportId);
    expect(gate.verificationStatus).toBe('current');
    expect(gate.check).toMatchObject({
      headSha: CANDIDATE,
      conclusion: 'failure',
    });
    expect(h.store.listApprovals()).toEqual([]);
    expect(h.github.pullRequest?.body).toContain(
      promotionApprovalCommand(
        report.reportId,
        report.reviewedRelevantInputFingerprint,
      ),
    );
  });

  test('publishes success only for a current report, live human maintainer approval and matching fingerprint, reusing one check', async () => {
    const h = harness();
    const { report, envelope } = signedFixture();
    h.setCurrent(report);
    await h.app.ingestReport(envelope);

    const pending = await h.app.reconcile();
    expect(pending.reason).toBe('NO_APPROVAL');
    const checkId = pending.check!.checkRunId;
    expect(pending.check?.conclusion).toBe('failure');

    const approved = await approve(h, report);
    expect(approved.status).toBe('processed');
    expect(approved.approval?.created).toBe(true);
    expect(approved.gate?.ok).toBe(true);
    expect(approved.gate?.gateStatus).toBe('success');
    expect(approved.gate?.reason).toBe('AUTHORIZED');
    expect(approved.gate?.verificationStatus).toBe('current');
    expect(approved.gate?.report?.reviewedRelevantInputFingerprint).toBe(
      report.reviewedRelevantInputFingerprint,
    );
    expect(approved.gate?.decision).toMatchObject({
      authorized: true,
      mode: 'direct',
      reportId: report.reportId,
    });
    expect(approved.gate?.actor).toMatchObject({
      numericId: MAINTAINER_ID,
      login: MAINTAINER_LOGIN,
      permission: 'maintain',
      kind: 'user',
    });
    expect(approved.gate?.check).toMatchObject({
      checkRunId: checkId,
      headSha: CANDIDATE,
      conclusion: 'success',
      created: false,
    });

    const retry = await h.app.reconcile();
    expect(retry.gateStatus).toBe('success');
    expect(retry.check?.checkRunId).toBe(checkId);
    expect(h.github.checks).toHaveLength(1);
    expect(h.github.checks[0]).toMatchObject({
      id: checkId,
      name: PROMOTION_CHECK_NAME,
      headSha: CANDIDATE,
      conclusion: 'success',
    });
    expect(h.github.comments).toHaveLength(1);
    expect(h.github.comments[0]!.body).toContain(
      `Approved by @${MAINTAINER_LOGIN}`,
    );
    expect(h.github.comments[0]!.body).toContain(
      'did not independently verify',
    );
  });

  test('rejects a wrong fingerprint and an unknown report before recording approval', async () => {
    const h = harness();
    const { report, envelope } = signedFixture();
    h.setCurrent(report);
    await h.app.ingestReport(envelope);
    await h.app.reconcile();

    const wrongFingerprint = await approve(h, report, {
      fingerprint: 'f'.repeat(64),
    });
    expect(wrongFingerprint.status).toBe('rejected');
    expect(wrongFingerprint.reason).toBe('FINGERPRINT_MISMATCH');

    const unknownReport = await approve(h, report, {
      body: promotionApprovalCommand(
        `rpt-${'f'.repeat(64)}`,
        report.reviewedRelevantInputFingerprint,
      ),
    });
    expect(unknownReport.status).toBe('rejected');
    expect(unknownReport.reason).toBe('REPORT_UNKNOWN');
    expect(h.store.listApprovals()).toEqual([]);

    const gate = await h.app.reconcile();
    expect(gate.gateStatus).toBe('failure');
    expect(gate.reason).toBe('NO_APPROVAL');
    expect(gate.check?.conclusion).toBe('failure');
  });

  test('fails and overwrites success when the approved report expires', async () => {
    const h = harness();
    const { report, envelope } = signedFixture();
    h.setCurrent(report);
    await h.app.ingestReport(envelope);
    await h.app.reconcile();
    const approved = await approve(h, report);
    expect(approved.gate?.gateStatus).toBe('success');
    const checkId = approved.gate!.check!.checkRunId;

    h.clock.nowMs = Date.parse(EXPIRES) + 1;
    const stale = await h.app.reconcile();
    expect(stale.ok).toBe(false);
    expect(stale.gateStatus).toBe('failure');
    expect(stale.reason).toBe('REPORT_VERIFICATION_FAILED');
    expect(stale.reasons).toContain('PROMOTION_REPORT_EXPIRED');
    expect(stale.verificationStatus).toBe('invalid');
    expect(stale.check).toMatchObject({
      checkRunId: checkId,
      headSha: CANDIDATE,
      conclusion: 'failure',
    });
    expect(h.github.checks).toHaveLength(1);
  });

  test('fails after the approval comment is deleted and the approval revoked', async () => {
    const h = harness();
    const { report, envelope } = signedFixture();
    h.setCurrent(report);
    await h.app.ingestReport(envelope);
    await h.app.reconcile();
    const approved = await approve(h, report);
    expect(approved.gate?.gateStatus).toBe('success');
    const approval = h.store.listApprovals(report.reportId)[0]!;
    const checkId = approved.gate!.check!.checkRunId;

    // Live revalidation must not trust the stored approval after the comment
    // disappears, even before a deletion delivery is handled.
    h.github.issueComments.delete(555);
    const disappeared = await h.app.reconcile();
    expect(disappeared.gateStatus).toBe('failure');
    expect(disappeared.reason).toBe('APPROVAL_COMMENT_UNAVAILABLE');
    expect(disappeared.check).toMatchObject({
      checkRunId: checkId,
      conclusion: 'failure',
    });

    const revocation = await approve(h, report, { action: 'deleted' });
    expect(revocation.status).toBe('processed');
    expect(revocation.reason).toBe('APPROVAL_COMMENT_DELETED');
    expect(revocation.gate?.gateStatus).toBe('failure');
    expect(revocation.gate?.reason).toBe('APPROVAL_REVOKED');
    expect(revocation.gate?.check).toMatchObject({
      checkRunId: checkId,
      conclusion: 'failure',
    });
    expect(h.store.getRevocation(approval.approvalId)).not.toBeNull();

    const after = await h.app.reconcile();
    expect(after.gateStatus).toBe('failure');
    expect(after.reason).toBe('APPROVAL_REVOKED');
  });

  test('fails when a changed relevant-input fingerprint invalidates prior approval', async () => {
    const h = harness();
    const first = signedFixture();
    h.setCurrent(first.report);
    await h.app.ingestReport(first.envelope);
    await h.app.reconcile();
    const approved = await approve(h, first.report);
    expect(approved.gate?.gateStatus).toBe('success');
    const checkId = approved.gate!.check!.checkRunId;

    const changed = signedFixture({
      relevantInputs: [
        {
          path: 'patches-list.json',
          kind: 'compiled-metadata',
          sha256: digest('metadata-changed'),
        },
        {
          path: 'insights/methodology.md',
          kind: 'policy',
          sha256: digest('methodology'),
        },
      ],
    });
    expect(changed.report.reviewedRelevantInputFingerprint).not.toBe(
      first.report.reviewedRelevantInputFingerprint,
    );
    h.setCurrent(changed.report);

    const invalidated = await h.app.reconcile({
      reportEnvelope: changed.envelope,
    });
    expect(invalidated.ok).toBe(false);
    expect(invalidated.gateStatus).toBe('failure');
    expect(invalidated.reason).toBe('NO_APPROVAL');
    expect(invalidated.report?.reportId).toBe(changed.report.reportId);
    expect(invalidated.check).toMatchObject({
      checkRunId: checkId,
      headSha: CANDIDATE,
      conclusion: 'failure',
    });
  });

  test('never publishes merge-group success and overwrites a prior success on the group SHA', async () => {
    const h = harness();
    const groupSha = 'c'.repeat(40);
    const priorCheck: GitHubCheckRun = {
      id: 4242,
      name: PROMOTION_CHECK_NAME,
      headSha: groupSha,
      status: 'completed',
      conclusion: 'success',
      htmlUrl: `https://example.invalid/${REPOSITORY}/runs/4242`,
      appId: 42,
      output: null,
    };
    h.github.checks.push(priorCheck);
    h.github.queueHeads.set(MERGE_GROUP_REF, groupSha);
    h.github.pullRequest = {
      number: DASHBOARD,
      state: 'open',
      title: 'Promotion: dev → main',
      body: '',
      draft: false,
      merged: false,
      head: { ref: 'dev', sha: CANDIDATE, repository: REPOSITORY },
      base: { ref: 'main', sha: BASE, repository: REPOSITORY },
      user: { id: BOT_USER_ID, login: 'promotion-bot', type: 'Bot' },
      htmlUrl: `https://github.com/${REPOSITORY}/pull/${DASHBOARD}`,
      updatedAt: CREATED,
    };
    h.github.mergeQueueEntries = [
      {
        number: DASHBOARD,
        state: 'OPEN',
        headRef: 'dev',
        headSha: CANDIDATE,
        headRepository: REPOSITORY,
        baseRef: 'main',
        baseRepository: REPOSITORY,
        repository: REPOSITORY,
      },
    ];
    h.github.commits.set(groupSha, {
      sha: groupSha,
      message: 'merge group',
      treeSha: CANDIDATE,
      parents: [BASE, CANDIDATE],
    });

    const result = await deliverMergeGroup(h, groupSha, BASE);
    expect(result.status).toBe('processed');
    expect(result.gate?.ok).toBe(false);
    expect(result.gate?.gateStatus).toBe('failure');
    expect(result.gate?.reason).toBe(
      'MERGE_GROUP_MEMBERSHIP_VERIFIED_REPORT_UNAVAILABLE',
    );
    expect(result.gate?.candidateRevision).toBe(groupSha);
    expect(result.gate?.report).toBeNull();
    expect(result.gate?.decision).toBeNull();
    expect(result.gate?.dashboard).toBeNull();
    expect(result.gate?.check).toMatchObject({
      checkRunId: 4242,
      headSha: groupSha,
      conclusion: 'failure',
      created: false,
    });

    expect(h.github.checks).toHaveLength(1);
    expect(h.github.checks[0]).toMatchObject({
      id: 4242,
      headSha: groupSha,
      conclusion: 'failure',
    });
    expect(h.github.dashboardWrites).toBe(0);
    expect(h.github.comments).toEqual([]);
  });

  test('rejects foreign and noncanonical queued pull requests', async () => {
    for (const variant of ['foreign', 'noncanonical'] as const) {
      const h = harness();
      const groupSha = 'c'.repeat(40);
      await h.github.ensurePromotionDashboard({
        title: 'Promotion: dev → main',
        body: '',
      });
      h.github.queueHeads.set(MERGE_GROUP_REF, groupSha);
      h.github.mergeQueueEntries = [
        {
          number: variant === 'noncanonical' ? DASHBOARD + 1 : DASHBOARD,
          state: 'OPEN',
          headRef: 'dev',
          headSha: CANDIDATE,
          headRepository: variant === 'foreign' ? 'other/repo' : REPOSITORY,
          baseRef: 'main',
          baseRepository: REPOSITORY,
          repository: REPOSITORY,
        },
      ];
      const result = await deliverMergeGroup(h, groupSha, BASE);
      expect(result.gate?.reasons).toContain('MERGE_GROUP_NOT_QUEUED');
      expect(result.gate?.check?.conclusion).toBe('failure');
    }
  });

  test('publishes success after a group report is approved through the webhook', async () => {
    const h = harness();
    const groupSha = 'c'.repeat(40);
    const fixture = signedFixture({
      candidateRevision: groupSha,
      baseRevision: BASE,
      sourceClosure: {
        revision: groupSha,
        fingerprint: digest('source-closure'),
        completeness: 'unverified',
      },
    });
    h.setCurrent(fixture.report);
    await h.github.ensurePromotionDashboard({
      title: 'Promotion: dev → main',
      body: '',
    });
    h.github.queueHeads.set(MERGE_GROUP_REF, groupSha);
    h.github.mergeQueueEntries = [
      {
        number: DASHBOARD,
        state: 'OPEN',
        headRef: 'dev',
        headSha: CANDIDATE,
        headRepository: REPOSITORY,
        baseRef: 'main',
        baseRepository: REPOSITORY,
        repository: REPOSITORY,
      },
    ];
    h.github.commits.set(groupSha, {
      sha: groupSha,
      message: 'merge group',
      treeSha: CANDIDATE,
      parents: [BASE, CANDIDATE],
    });

    await h.app.ingestReport(fixture.envelope, {
      queueRef: MERGE_GROUP_REF,
    });
    expect(h.store.listReports()).toHaveLength(1);

    // The group event records the authenticated delivery and publishes the
    // unapproved failure; it cannot attach an approval by itself.
    const pending = await deliverMergeGroup(h, groupSha, BASE);
    expect(pending.status).toBe('processed');
    expect(pending.gate?.ok).toBe(false);
    expect(pending.gate?.gateStatus).toBe('failure');
    expect(pending.gate?.reason).toBe('NO_APPROVAL');
    expect(h.store.listApprovals()).toEqual([]);

    // Approval must go through the signed issue_comment webhook, which finds
    // the recorded merge_group delivery, re-verifies queue membership and
    // resolves the synthetic queue context before appending anything.
    const approved = await approve(h, fixture.report);
    expect(approved.status).toBe('processed');
    expect(approved.approval?.created).toBe(true);
    expect(approved.gate).toBeNull();
    expect(h.store.listApprovals(fixture.report.reportId)).toHaveLength(1);

    // A subsequent checks_requested delivery re-evaluates the exact group and
    // publishes success on that synthetic head.
    const result = await deliverMergeGroup(
      h,
      groupSha,
      BASE,
      '01234567-89ab-4cde-8f01-e2e000000003',
    );
    expect(result.status).toBe('duplicate');
    expect(result.reason).toBe('coalescing-key');
    expect(result.gate?.ok).toBe(true);
    expect(result.gate?.gateStatus).toBe('success');
    expect(result.gate?.reason).toBe('AUTHORIZED');
    expect(result.gate?.candidateRevision).toBe(groupSha);
    expect(result.gate?.baseRevision).toBe(BASE);
    expect(result.gate?.report?.reportId).toBe(fixture.report.reportId);
    expect(result.gate?.check).toMatchObject({
      headSha: groupSha,
      conclusion: 'success',
    });
    expect(result.gate?.dashboard).toBeNull();
    expect(h.github.dashboardWrites).toBe(1);
    expect(h.github.comments).toEqual([]);
  });
});
