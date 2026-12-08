import { createHmac } from 'node:crypto';
import { mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { afterEach, describe, expect, test } from 'bun:test';
import {
  PROMOTION_BASE_REF,
  PROMOTION_CANDIDATE_REF,
  PromotionDetectionError,
  createPromotionDetectionScheduler,
  type PromotionDetectionEnqueue,
  type PromotionDetectionGitHub,
  type PromotionDetectionOutcome,
  type PromotionDetectionReportSummary,
  type PromotionDetectionScheduler,
  type PromotionDetectionStore,
  type PromotionPushRequest,
} from './promotion-detection';
import { WebhookVerificationError } from './promotion-github';
import { createPromotionStore } from '../../tools/insights-review/src/promotion-store';
import type {
  PromotionStore,
  PromotionTarget,
  PromotionTargetLease,
} from '../../tools/insights-review/src/promotion-store';

const repository = 'owner/repo';
const otherRepository = 'other/repo';
const webhookSecret = 'promotion-webhook-secret';
const D1 = '1'.repeat(40);
const D2 = '2'.repeat(40);
const D3 = '3'.repeat(40);
const D4 = '4'.repeat(40);
const D5 = '5'.repeat(40);
const STALE = '9'.repeat(40);
const MAIN = 'b'.repeat(40);
const MAIN2 = 'd'.repeat(40);
const T0 = Date.parse('2026-12-04T00:00:00.000Z');
const TTL = 1_000;

const temporaryDirectories: string[] = [];

afterEach(() => {
  for (const directory of temporaryDirectories.splice(0)) {
    rmSync(directory, { recursive: true, force: true });
  }
});

function temporaryDatabase(name: string): string {
  const directory = mkdtempSync(join(tmpdir(), 'promotion-detection-'));
  temporaryDirectories.push(directory);
  return join(directory, `${name}.sqlite`);
}

function createStore(): PromotionStore {
  return createPromotionStore(temporaryDatabase('store'), {
    enrollment: { signers: [], revokedSignerIds: [] },
  });
}

interface MutableClock {
  now(): number;
  advance(milliseconds: number): void;
}

function mutableClock(start = T0): MutableClock {
  let value = start;
  return {
    now: () => value,
    advance(milliseconds) {
      value += milliseconds;
    },
  };
}

function refFor(branch: string, sha: string, type = 'commit') {
  return {
    ref: `refs/heads/${branch}`,
    nodeId: null,
    object: { type, sha },
  };
}

interface FakeGitHub extends PromotionDetectionGitHub {
  readonly branches: string[];
  readonly commits: string[];
}

function fakeGitHub(
  options: {
    dev?: readonly string[];
    main?: readonly string[];
    commitError?: Error;
    headType?: string;
  } = {},
): FakeGitHub {
  const dev = options.dev ?? [D1];
  const main = options.main ?? [MAIN];
  const branches: string[] = [];
  const commits: string[] = [];
  let devIndex = 0;
  let mainIndex = 0;
  return {
    repository,
    branches,
    commits,
    async getBranchHead(branch: string) {
      branches.push(branch);
      if (branch === 'dev') {
        const sha = dev[Math.min(devIndex, dev.length - 1)];
        devIndex += 1;
        return refFor('dev', sha, options.headType ?? 'commit');
      }
      const sha = main[Math.min(mainIndex, main.length - 1)];
      mainIndex += 1;
      return refFor('main', sha);
    },
    async getCommit(sha: string) {
      commits.push(sha);
      if (options.commitError) throw options.commitError;
      return {
        sha,
        message: 'test commit',
        treeSha: 'c'.repeat(40),
        parents: [],
      };
    },
  };
}

function pushBody(
  overrides: {
    ref?: string;
    after?: string;
    before?: string;
    deleted?: boolean;
    repository?: string;
  } = {},
): string {
  return JSON.stringify({
    ref: overrides.ref ?? PROMOTION_CANDIDATE_REF,
    before: overrides.before ?? STALE,
    after: overrides.after ?? STALE,
    created: false,
    deleted: overrides.deleted ?? false,
    forced: false,
    repository: { full_name: overrides.repository ?? repository },
    sender: { id: 1, login: 'developer', type: 'User' },
  });
}

function sign(body: string, secret = webhookSecret): string {
  return `sha256=${createHmac('sha256', secret).update(body).digest('hex')}`;
}

function pushRequest(
  deliveryId: string,
  body = pushBody(),
  options: { event?: string; signatureSecret?: string } = {},
): PromotionPushRequest {
  return {
    headers: {
      'x-github-delivery': deliveryId,
      'x-github-event': options.event ?? 'push',
      'x-hub-signature-256': sign(body, options.signatureSecret),
      'content-type': 'application/json',
    },
    rawBody: body,
  };
}

function scheduler(options: {
  github?: FakeGitHub;
  store?: PromotionDetectionStore;
  enqueue?: PromotionDetectionEnqueue;
  now?: () => number;
  channel?: string;
  holderId?: string;
}): PromotionDetectionScheduler {
  return createPromotionDetectionScheduler({
    repository,
    webhookSecret,
    github: options.github ?? fakeGitHub(),
    store: options.store ?? createStore(),
    holderId: options.holderId ?? 'scheduler-test',
    enqueue: options.enqueue ?? (() => undefined),
    detectorVersion: 'test-detector',
    channel: options.channel ?? 'stable',
    leaseTtlMs: TTL,
    now: options.now ?? (() => T0),
  });
}

function storeWithReports(
  base: PromotionStore,
  reports: readonly PromotionDetectionReportSummary[],
): PromotionDetectionStore {
  return {
    getEventDelivery: (deliveryId) => base.getEventDelivery(deliveryId),
    recordEventDelivery: (input) => base.recordEventDelivery(input),
    listEventDeliveries: () => base.listEventDeliveries(),
    listReports: () => reports,
    isEventDeliveryCompleted: (deliveryId) =>
      base.isEventDeliveryCompleted(deliveryId),
    getTargetLease: (target) => base.getTargetLease(target),
    acquireTargetLease: (input) => base.acquireTargetLease(input),
    releaseTargetLease: (input) => base.releaseTargetLease(input),
  };
}

function reportSummary(
  candidateRevision: string,
  baseRevision: string,
  overrides: Partial<PromotionDetectionReportSummary> = {},
): PromotionDetectionReportSummary {
  return {
    target: {
      repository,
      candidateBranch: 'dev',
      baseBranch: 'main',
      channel: 'stable',
    },
    candidateRevision,
    baseRevision,
    status: 'current',
    createdAtMs: T0 - 1_000,
    expiresAtMs: T0 + 60_000,
    ...overrides,
  };
}

function fail(message: string): never {
  throw new Error(message);
}

async function waitFor(condition: () => boolean): Promise<void> {
  for (let attempt = 0; attempt < 200 && !condition(); attempt += 1) {
    await Promise.resolve();
  }
  if (!condition()) fail('condition did not become true');
}

function assertDispatched(
  outcome: PromotionDetectionOutcome,
  revision: string,
): void {
  if (outcome.status !== 'dispatched') fail(`unexpected ${outcome.status}`);
  expect(outcome.resolvedRevision).toBe(revision);
  expect(outcome.reason).toBe('enqueued');
  expect(outcome.completed).toBe(false);
  expect(outcome.lease).not.toBeNull();
}

function leaseTarget(): PromotionTarget {
  return {
    repository,
    candidateBranch: 'dev',
    baseBranch: 'main',
    channel: 'stable',
  };
}

describe('promotion detection: authenticated webhook', () => {
  test('dispatches a verified dev push using resolved heads, not payload SHA', async () => {
    const github = fakeGitHub({ dev: [D1] });
    const enqueued: string[] = [];
    const leases: PromotionTargetLease[] = [];
    const store = createStore();
    const detection = scheduler({
      github,
      store,
      enqueue: (target, lease) => {
        expect(Object.isFrozen(target)).toBe(true);
        expect(Object.isFrozen(lease)).toBe(true);
        enqueued.push(target.resolvedRevision);
        leases.push(lease);
      },
    });

    const outcome = await detection.handlePush(
      pushRequest(
        '11111111-1111-4111-8111-111111111111',
        pushBody({ after: STALE }),
      ),
    );

    assertDispatched(outcome, D1);
    expect(outcome.baseRevision).toBe(MAIN);
    expect(outcome.channel).toBe('stable');
    expect(outcome.ref).toBe(PROMOTION_CANDIDATE_REF);
    expect(outcome.baseRef).toBe(PROMOTION_BASE_REF);
    expect(outcome.resolvedRevision).not.toBe(STALE);
    expect(enqueued).toEqual([D1]);
    expect(leases).toHaveLength(1);
    expect(leases[0]?.fencingToken).toBeGreaterThan(0);
    expect(github.branches).toEqual(['dev', 'main']);
    expect(github.commits).toEqual([D1]);

    const deliveries = store.listEventDeliveries();
    expect(deliveries).toHaveLength(1);
    expect(deliveries[0]).toMatchObject({
      deliveryId: '11111111-1111-4111-8111-111111111111',
      source: 'webhook',
      eventKind: 'push',
      repository,
      ref: PROMOTION_CANDIDATE_REF,
      resolvedRevision: D1,
      authentication: { authenticated: true, method: 'hmac' },
    });
    expect(deliveries[0]?.coalescingKey).toStartWith(
      `d${outcome.detectionKey}:p`,
    );
    expect(deliveries[0]?.coalescingKey).toHaveLength(131);
  });

  test('rejects a forged signature without recording or dispatching', async () => {
    const store = createStore();
    const enqueued: string[] = [];
    const detection = scheduler({
      store,
      enqueue: (target) => enqueued.push(target.deliveryId),
    });

    const error = await detection
      .handlePush(
        pushRequest('22222222-2222-4222-8222-222222222222', undefined, {
          signatureSecret: 'different-secret',
        }),
      )
      .catch((caught: unknown) => caught);

    expect(error).toBeInstanceOf(WebhookVerificationError);
    expect((error as WebhookVerificationError).reason).toBe(
      'invalid-signature',
    );
    expect(enqueued).toEqual([]);
    expect(store.listEventDeliveries()).toEqual([]);
  });

  test('rejects a correctly signed push for another repository', async () => {
    const detection = scheduler({});
    const error = await detection
      .handlePush(
        pushRequest(
          '33333333-3333-4333-8333-333333333333',
          pushBody({ repository: otherRepository }),
        ),
      )
      .catch((caught: unknown) => caught);

    expect(error).toBeInstanceOf(WebhookVerificationError);
    expect((error as WebhookVerificationError).reason).toBe(
      'repository-mismatch',
    );
  });

  test('rejects wrong refs, deleted refs and non-push events', async () => {
    const store = createStore();
    const enqueued: string[] = [];
    const detection = scheduler({
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });

    const wrongRef = await detection
      .handlePush(
        pushRequest(
          '44444444-4444-4444-8444-444444444444',
          pushBody({ ref: PROMOTION_BASE_REF }),
        ),
      )
      .catch((caught: unknown) => caught);
    expect(wrongRef).toBeInstanceOf(PromotionDetectionError);
    expect((wrongRef as PromotionDetectionError).code).toBe('untrusted-ref');
    expect((wrongRef as Error).message).toContain(PROMOTION_BASE_REF);

    const deleted = await detection
      .handlePush(
        pushRequest(
          '55555555-5555-4555-8555-555555555555',
          pushBody({ deleted: true }),
        ),
      )
      .catch((caught: unknown) => caught);
    expect(deleted).toBeInstanceOf(PromotionDetectionError);
    expect((deleted as PromotionDetectionError).code).toBe('deleted-ref');

    const comment = await detection
      .handlePush(
        pushRequest('66666666-6666-4666-8666-666666666666', undefined, {
          event: 'issue_comment',
        }),
      )
      .catch((caught: unknown) => caught);
    expect(comment).toBeInstanceOf(WebhookVerificationError);
    expect((comment as WebhookVerificationError).reason).toBe(
      'unsupported-event',
    );
    expect(enqueued).toEqual([]);
    expect(store.listEventDeliveries()).toEqual([]);
  });
});

describe('promotion detection: replay is not completion', () => {
  test('replaying the same delivery defers awaiting durable completion', async () => {
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const request = pushRequest('77777777-7777-4777-8777-777777777777');

    assertDispatched(await detection.handlePush(request), D1);
    const replay = await detection.handlePush(request);

    expect(replay.status).toBe('deferred');
    expect(replay.reason).toBe('awaiting-completion');
    expect(replay.completed).toBe(false);
    expect(replay.delivery.deduplicatedBy).toBe('delivery-id');
    expect(enqueued).toEqual([D1]);
  });

  test('a new delivery ID with the same signed body dedupes on the coalescing key', async () => {
    const enqueued: string[] = [];
    const store = createStore();
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const body = pushBody();

    assertDispatched(
      await detection.handlePush(
        pushRequest('88888888-8888-4888-8888-888888888888', body),
      ),
      D1,
    );
    const replay = await detection.handlePush(
      pushRequest('99999999-9999-4999-8999-999999999999', body),
    );

    expect(replay.status).toBe('deferred');
    expect(replay.reason).toBe('awaiting-completion');
    expect(replay.delivery.recorded).toBe(false);
    expect(replay.delivery.deduplicatedBy).toBe('coalescing-key');
    expect(enqueued).toEqual([D1]);
    expect(store.listEventDeliveries()).toHaveLength(1);
  });

  test('a different body for the same resolved head defers without suppressing recovery', async () => {
    const enqueued: string[] = [];
    const store = createStore();
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });

    assertDispatched(
      await detection.handlePush(
        pushRequest(
          'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
          pushBody({ before: '0'.repeat(40) }),
        ),
      ),
      D1,
    );
    const second = await detection.handlePush(
      pushRequest(
        'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb',
        pushBody({ before: 'f'.repeat(40) }),
      ),
    );

    expect(second.status).toBe('deferred');
    expect(second.reason).toBe('awaiting-completion');
    expect(second.delivery.recorded).toBe(true);
    expect(second.completed).toBe(false);
    expect(enqueued).toEqual([D1]);
    expect(store.listEventDeliveries()).toHaveLength(2);
  });

  test('concurrent identical deliveries dispatch once', async () => {
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D1] }),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const request = pushRequest('cccccccc-cccc-4ccc-8ccc-cccccccccccc');

    const outcomes = await Promise.all([
      detection.handlePush(request),
      detection.handlePush(request),
    ]);

    expect(outcomes.map((outcome) => outcome.status).sort()).toEqual([
      'deferred',
      'dispatched',
    ]);
    expect(enqueued).toEqual([D1]);
  });
});

describe('promotion detection: burst coalescing', () => {
  test('five pushes coalesce to the newest head, superseding pending work', async () => {
    const gate = Promise.withResolvers<void>();
    const firstStarted = Promise.withResolvers<void>();
    const enqueued: string[] = [];
    const store = createStore();
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D2, D3, D4, D5] }),
      store,
      enqueue: async (target) => {
        enqueued.push(target.resolvedRevision);
        if (enqueued.length === 1) {
          firstStarted.resolve();
          await gate.promise;
        }
      },
    });

    const first = detection.handlePush(
      pushRequest('dddddddd-dddd-4ddd-8ddd-dddddddddddd'),
    );
    await firstStarted.promise;

    const followers = [
      detection.handlePush(pushRequest('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee')),
      detection.handlePush(pushRequest('ffffffff-ffff-4fff-8fff-ffffffffffff')),
      detection.handlePush(pushRequest('12121212-1212-4212-8212-121212121212')),
      detection.handlePush(pushRequest('13131313-1313-4313-8313-131313131313')),
    ];

    await waitFor(() => store.listEventDeliveries().length === 5);
    gate.resolve();

    const firstOutcome = await first;
    const followerOutcomes = await Promise.all(followers);

    assertDispatched(firstOutcome, D1);
    expect(followerOutcomes[0]?.status).toBe('superseded');
    expect(followerOutcomes[1]?.status).toBe('superseded');
    expect(followerOutcomes[2]?.status).toBe('superseded');
    assertDispatched(followerOutcomes[3] as PromotionDetectionOutcome, D5);
    expect(
      followerOutcomes.slice(0, 3).map((outcome) => outcome.status),
    ).toEqual(['superseded', 'superseded', 'superseded']);
    expect(enqueued).toEqual([D1, D5]);

    const superseded = detection.listSupersededDetections();
    expect(superseded.map((record) => record.resolvedRevision)).toEqual([
      D2,
      D3,
      D4,
    ]);
    for (const record of superseded) {
      expect(record.reason).toBe('newer-detection');
      expect(record.supersededAtMs).toBe(T0);
    }
    expect(
      followerOutcomes[0]?.superseded.map((record) => record.resolvedRevision),
    ).toEqual([D2]);
  });

  test('a stale payload SHA is ignored after dev moves', async () => {
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D2] }),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });

    assertDispatched(
      await detection.handlePush(
        pushRequest(
          '14141414-1414-4414-8414-141414141414',
          pushBody({ after: STALE }),
        ),
      ),
      D1,
    );
    const moved = await detection.handlePush(
      pushRequest(
        '15151515-1515-4515-8515-151515151515',
        pushBody({ after: D1 }),
      ),
    );

    assertDispatched(moved, D2);
    expect(moved.resolvedRevision).not.toBe(D1);
    expect(enqueued).toEqual([D1, D2]);
  });
});

describe('promotion detection: base and head movement', () => {
  test('a completion for a superseded base does not suppress new-base work', async () => {
    const store = createStore();
    const clock = mutableClock();
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D1], main: [MAIN, MAIN2] }),
      store,
      now: clock.now,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const body = pushBody();
    const first = await detection.handlePush(
      pushRequest('2a2a2a2a-2a2a-4a2a-8a2a-2a2a2a2a2a2a', body),
    );
    assertDispatched(first, D1);
    expect(first.baseRevision).toBe(MAIN);

    const workerLease = store.acquireTargetLease({
      target: leaseTarget(),
      holderId: 'downstream-worker',
      leaseMs: TTL,
      nowMs: clock.now(),
    });
    store.completeEventDelivery({
      deliveryId: first.deliveryId,
      completionId: 'completion-base-one',
      completedAtMs: T0,
      resultDigest: 'f'.repeat(64),
      target: leaseTarget(),
      holderId: workerLease.holderId,
      fencingToken: workerLease.fencingToken,
    });
    store.releaseTargetLease({
      target: leaseTarget(),
      holderId: workerLease.holderId,
      fencingToken: workerLease.fencingToken,
      nowMs: clock.now(),
    });

    // main moved; the same authenticated delivery must produce new-base work,
    // not reuse the old base's completion.
    const replay = await detection.handlePush(
      pushRequest('2a2a2a2a-2a2a-4a2a-8a2a-2a2a2a2a2a2a', body),
    );
    assertDispatched(replay, D1);
    expect(replay.baseRevision).toBe(MAIN2);
    expect(replay.completed).toBe(false);
    expect(enqueued).toEqual([D1, D1]);
  });

  test('the same delivery body after the head moves is stale, not a conflict', async () => {
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D2] }),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const body = pushBody();
    const first = await detection.handlePush(
      pushRequest('2b2b2b2b-2b2b-4b2b-8b2b-2b2b2b2b2b2b', body),
    );
    assertDispatched(first, D1);

    const moved = await detection.handlePush(
      pushRequest('2b2b2b2b-2b2b-4b2b-8b2b-2b2b2b2b2b2b', body),
    );
    expect(moved.status).toBe('superseded');
    expect(moved.reason).toBe('stale-head');
    expect(moved.completed).toBe(false);
    expect(enqueued).toEqual([D1]);
    const superseded = detection.listSupersededDetections();
    expect(superseded).toHaveLength(1);
    expect(superseded[0]?.resolvedRevision).toBe(D1);
    expect(superseded[0]?.reason).toBe('stale-head');
  });
});

describe('promotion detection: durable completion', () => {
  test('a current report for the exact candidate/base completes without dispatching', async () => {
    const base = createStore();
    const enqueued: string[] = [];
    const store = storeWithReports(base, [reportSummary(D1, MAIN)]);
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });

    const outcome = await detection.handlePush(
      pushRequest('1a1a1a1a-1a1a-4a1a-8a1a-1a1a1a1a1a1a'),
    );

    expect(outcome.status).toBe('duplicate');
    expect(outcome.reason).toBe('detection-complete');
    expect(outcome.completed).toBe(true);
    expect(outcome.lease).toBeNull();
    expect(enqueued).toEqual([]);
    expect(base.listEventDeliveries()).toHaveLength(1);
  });

  test('a store delivery completion suppresses a replay with a fresh delivery ID', async () => {
    const store = createStore();
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const body = pushBody();
    const first = await detection.handlePush(
      pushRequest('1a2a1a2a-1a2a-4a2a-8a2a-1a2a1a2a1a2a', body),
    );
    assertDispatched(first, D1);

    // The downstream writer owns the fenced write and its own lease.
    const workerLease = store.acquireTargetLease({
      target: leaseTarget(),
      holderId: 'downstream-worker',
      leaseMs: TTL,
      nowMs: T0,
    });
    store.completeEventDelivery({
      deliveryId: first.deliveryId,
      completionId: 'completion-1',
      completedAtMs: T0,
      resultDigest: 'e'.repeat(64),
      target: leaseTarget(),
      holderId: workerLease.holderId,
      fencingToken: workerLease.fencingToken,
    });

    const replay = await detection.handlePush(
      pushRequest('1a3a1a3a-1a3a-4a3a-8a3a-1a3a1a3a1a3a', body),
    );
    expect(replay.status).toBe('duplicate');
    expect(replay.reason).toBe('detection-complete');
    expect(replay.completed).toBe(true);
    expect(replay.delivery.completed).toBe(true);
    expect(enqueued).toEqual([D1]);
  });

  test('stale, expired, or wrong-base reports do not count as completion', async () => {
    const enqueued: string[] = [];
    const staleBase = createStore();
    const stale = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store: storeWithReports(staleBase, [
        reportSummary(D1, MAIN, { status: 'stale' }),
      ]),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    assertDispatched(
      await stale.handlePush(
        pushRequest('1b1b1b1b-1b1b-4b1b-8b1b-1b1b1b1b1b1b'),
      ),
      D1,
    );

    const expiredBase = createStore();
    const expired = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store: storeWithReports(expiredBase, [
        reportSummary(D1, MAIN, { expiresAtMs: T0 - 1 }),
      ]),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    assertDispatched(
      await expired.handlePush(
        pushRequest('1c1c1c1c-1c1c-4c1c-8c1c-1c1c1c1c1c1c'),
      ),
      D1,
    );

    const movedBaseStore = createStore();
    const movedBase = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store: storeWithReports(movedBaseStore, [reportSummary(D1, D2)]),
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    assertDispatched(
      await movedBase.handlePush(
        pushRequest('1d1d1d1d-1d1d-4d1d-8d1d-1d1d1d1d1d1d'),
      ),
      D1,
    );
    expect(enqueued).toEqual([D1, D1, D1]);
  });
});

describe('promotion detection: operator and recovery', () => {
  test('operator dispatch is explicit, recorded and deferrable', async () => {
    const enqueued: string[] = [];
    const store = createStore();
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });

    assertDispatched(
      await detection.handleOperator({
        deliveryId: 'operator-1',
        operator: 'maintainer',
      }),
      D1,
    );
    const replay = await detection.handleOperator({
      deliveryId: 'operator-2',
      operator: 'maintainer',
    });

    expect(replay.status).toBe('deferred');
    expect(replay.reason).toBe('awaiting-completion');
    expect(replay.delivery.deduplicatedBy).toBe('coalescing-key');
    expect(enqueued).toEqual([D1]);
    expect(store.listEventDeliveries()[0]).toMatchObject({
      source: 'operator',
      eventKind: 'dispatch',
      authentication: { method: 'operator-dispatch' },
    });
  });

  test('hourly recovery enqueues missed commits and never invents state', async () => {
    const enqueued: string[] = [];
    const store = createStore();
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D1, D2] }),
      store,
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });

    assertDispatched(
      await detection.runRecovery({ deliveryId: 'recovery-1' }),
      D1,
    );
    const sameHead = await detection.runRecovery({
      deliveryId: 'recovery-2',
    });
    assertDispatched(sameHead, D1);
    expect(enqueued).toEqual([D1, D1]);

    assertDispatched(
      await detection.runRecovery({ deliveryId: 'recovery-3' }),
      D2,
    );
    expect(enqueued).toEqual([D1, D1, D2]);
    expect(store.listEventDeliveries()).toHaveLength(3);
    for (const record of store.listEventDeliveries()) {
      expect(record.source).toBe('recovery');
      expect(record.eventKind).toBe('schedule');
      expect(record.authentication.method).toBe('recovery');
    }
  });

  test('recovery reconciles a current report even after delivery completion', async () => {
    const base = createStore();
    const enqueued: { candidate: string; base: string }[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store: storeWithReports(base, [reportSummary(D1, MAIN)]),
      enqueue: (target) =>
        enqueued.push({
          candidate: target.resolvedRevision,
          base: target.baseRevision,
        }),
    });
    const request = pushRequest('19191919-1919-4919-8919-191919191919');

    const first = await detection.handlePush(request);
    expect(first.status).toBe('duplicate');
    expect(first.completed).toBe(true);
    expect(enqueued).toEqual([]);

    const workerLease = base.acquireTargetLease({
      target: leaseTarget(),
      holderId: 'downstream-worker',
      leaseMs: TTL,
      nowMs: T0,
    });
    base.completeEventDelivery({
      deliveryId: first.deliveryId,
      completionId: 'completed-before-publication',
      completedAtMs: T0,
      resultDigest: 'e'.repeat(64),
      target: leaseTarget(),
      holderId: workerLease.holderId,
      fencingToken: workerLease.fencingToken,
    });
    base.releaseTargetLease({
      target: leaseTarget(),
      holderId: workerLease.holderId,
      fencingToken: workerLease.fencingToken,
      nowMs: T0,
    });

    const recovery = await detection.runRecovery({
      deliveryId: 'recovery-reconcile-current',
    });
    assertDispatched(recovery, D1);
    expect(recovery.baseRevision).toBe(MAIN);
    expect(enqueued).toEqual([{ candidate: D1, base: MAIN }]);

    const replay = await detection.handlePush(request);
    expect(replay.status).toBe('duplicate');
    expect(replay.completed).toBe(true);
    expect(enqueued).toEqual([{ candidate: D1, base: MAIN }]);
  });

  test('recovery retries a detection whose enqueue failed', async () => {
    const enqueued: string[] = [];
    let failNext = true;
    const store = createStore();
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      enqueue: (target) => {
        enqueued.push(target.resolvedRevision);
        if (failNext) {
          failNext = false;
          throw new Error('scheduler unavailable');
        }
      },
    });

    const error = await detection
      .handlePush(pushRequest('16161616-1616-4616-8616-161616161616'))
      .catch((caught: unknown) => caught);
    expect(error).toBeInstanceOf(PromotionDetectionError);
    expect((error as PromotionDetectionError).code).toBe('enqueue-failed');
    expect((error as Error).message).toContain(D1);
    expect((error as Error).message).toContain('scheduler unavailable');

    assertDispatched(
      await detection.runRecovery({ deliveryId: 'recovery-retry' }),
      D1,
    );
    expect(enqueued).toEqual([D1, D1]);
  });

  test('enqueue failure does not block a newer queued detection', async () => {
    let calls = 0;
    const enqueued: string[] = [];
    const detection = scheduler({
      github: fakeGitHub({ dev: [D1, D2] }),
      enqueue: (target) => {
        calls += 1;
        enqueued.push(target.resolvedRevision);
        if (calls === 1) throw new Error('first enqueue failed');
      },
    });

    const failed = detection
      .handlePush(pushRequest('17171717-1717-4717-8717-171717171717'))
      .catch((caught: unknown) => caught);
    const next = detection.handlePush(
      pushRequest('18181818-1818-4818-8818-181818181818'),
    );

    const [failure, success] = await Promise.all([failed, next]);
    expect(failure).toBeInstanceOf(PromotionDetectionError);
    expect((failure as PromotionDetectionError).code).toBe('enqueue-failed');
    assertDispatched(success as PromotionDetectionOutcome, D2);
    expect(enqueued).toEqual([D1, D2]);
  });
});

describe('promotion detection: crash and cross-instance recovery', () => {
  test('a crashed lease holder does not suppress recovery after expiry', async () => {
    const store = createStore();
    const clock = mutableClock();
    const enqueued: string[] = [];

    // Another process acquired the target lease, then died before enqueueing.
    const crashed = store.acquireTargetLease({
      target: leaseTarget(),
      holderId: 'crashed-process',
      leaseMs: TTL,
      nowMs: clock.now(),
    });
    expect(crashed.fencingToken).toBeGreaterThan(0);

    const detection = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      now: clock.now,
      holderId: 'restarted-process',
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    const deferred = await detection.handlePush(
      pushRequest('1e1e1e1e-1e1e-4e1e-8e1e-1e1e1e1e1e1e'),
    );
    expect(deferred.status).toBe('deferred');
    expect(deferred.reason).toBe('lease-held');
    expect(deferred.completed).toBe(false);
    expect(enqueued).toEqual([]);
    expect(store.listEventDeliveries()).toHaveLength(1);

    clock.advance(TTL + 1);
    const restarted = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      now: clock.now,
      holderId: 'recovery-process',
      enqueue: (target) => enqueued.push(target.resolvedRevision),
    });
    assertDispatched(
      await restarted.runRecovery({ deliveryId: 'recovery-after-crash' }),
      D1,
    );
    expect(enqueued).toEqual([D1]);
  });

  test('restart after an enqueue failure re-enqueues instead of trusting the delivery record', async () => {
    const store = createStore();
    const clock = mutableClock();
    const failedEnqueues: string[] = [];
    const first = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      now: clock.now,
      holderId: 'failed-process',
      enqueue: (target) => {
        failedEnqueues.push(target.resolvedRevision);
        throw new Error('process died before enqueue accepted');
      },
    });
    const error = await first
      .handlePush(pushRequest('1a4a1a4a-1a4a-4a4a-8a4a-1a4a1a4a1a4a'))
      .catch((caught: unknown) => caught);
    expect(error).toBeInstanceOf(PromotionDetectionError);
    expect((error as PromotionDetectionError).code).toBe('enqueue-failed');
    expect(store.listEventDeliveries()).toHaveLength(1);

    const restartedEnqueues: string[] = [];
    const restarted = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      now: clock.now,
      holderId: 'restarted-process',
      enqueue: (target) => restartedEnqueues.push(target.resolvedRevision),
    });
    assertDispatched(
      await restarted.runRecovery({ deliveryId: 'recovery-after-restart' }),
      D1,
    );
    expect(failedEnqueues).toEqual([D1]);
    expect(restartedEnqueues).toEqual([D1]);
  });

  test('two instances cannot dispatch concurrently and stale tokens lose the fence', async () => {
    const store = createStore();
    const clock = mutableClock();
    const gate = Promise.withResolvers<void>();
    const started = Promise.withResolvers<void>();
    const firstLeases: PromotionTargetLease[] = [];
    const secondLeases: PromotionTargetLease[] = [];
    const firstEnqueued: string[] = [];
    const secondEnqueued: string[] = [];

    const first = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store,
      now: clock.now,
      holderId: 'first-process',
      enqueue: async (target, heldLease) => {
        firstEnqueued.push(target.resolvedRevision);
        firstLeases.push(heldLease);
        started.resolve();
        await gate.promise;
      },
    });
    const second = scheduler({
      github: fakeGitHub({ dev: [D2] }),
      store,
      now: clock.now,
      holderId: 'second-process',
      enqueue: (target, heldLease) => {
        secondEnqueued.push(target.resolvedRevision);
        secondLeases.push(heldLease);
      },
    });

    const firstRun = first.handlePush(
      pushRequest('1f1f1f1f-1f1f-4f1f-8f1f-1f1f1f1f1f1f'),
    );
    await started.promise;

    const overlap = await second.handlePush(
      pushRequest('20202020-2020-4020-8020-202020202020'),
    );
    expect(overlap.status).toBe('deferred');
    expect(overlap.reason).toBe('lease-held');
    expect(secondEnqueued).toEqual([]);

    gate.resolve();
    assertDispatched(await firstRun, D1);
    expect(firstEnqueued).toEqual([D1]);

    const firstLease = firstLeases[0];
    if (!firstLease) fail('first lease missing');
    // Detection releases the dispatch lease; the downstream writer acquires
    // its own lease for the fenced write.
    expect(store.getTargetLease(leaseTarget())).toBeNull();

    clock.advance(TTL + 1);
    assertDispatched(
      await second.runRecovery({ deliveryId: 'recovery-after-overlap' }),
      D2,
    );
    expect(secondEnqueued).toEqual([D2]);
    const secondLease = secondLeases[0];
    if (!secondLease) fail('second lease missing');
    const successor = store.acquireTargetLease({
      target: leaseTarget(),
      holderId: 'newer-process',
      leaseMs: TTL,
      nowMs: clock.now(),
    });
    expect(successor.fencingToken).not.toBe(secondLease.fencingToken);
    expect(store.getTargetLease(leaseTarget())?.fencingToken).toBe(
      successor.fencingToken,
    );
    const staleRelease = (() => {
      try {
        store.releaseTargetLease({
          target: leaseTarget(),
          holderId: firstLease.holderId,
          fencingToken: firstLease.fencingToken,
          nowMs: clock.now(),
        });
        return null;
      } catch (error) {
        return error;
      }
    })();
    expect(staleRelease).toBeInstanceOf(Error);
    expect((staleRelease as { code?: string }).code).toBe('STALE_LEASE');
    expect(store.getTargetLease(leaseTarget())?.fencingToken).toBe(
      successor.fencingToken,
    );
  });
});

describe('promotion detection: resolution and configuration errors', () => {
  test('rejects a branch head that is not a commit', async () => {
    const detection = scheduler({
      github: fakeGitHub({ headType: 'tag' }),
    });
    const error = await detection
      .handlePush(pushRequest('21212121-2121-4121-8121-212121212121'))
      .catch((caught: unknown) => caught);

    expect(error).toBeInstanceOf(PromotionDetectionError);
    expect((error as PromotionDetectionError).code).toBe('head-not-a-commit');
  });

  test('reports an unreachable resolved head with the revision in the message', async () => {
    const detection = scheduler({
      github: fakeGitHub({ commitError: new Error('commit vanished') }),
    });
    const error = await detection
      .handlePush(pushRequest('22222222-2222-4222-8222-222222222223'))
      .catch((caught: unknown) => caught);

    expect(error).toBeInstanceOf(PromotionDetectionError);
    expect((error as PromotionDetectionError).code).toBe(
      'candidate-head-unresolved',
    );
    expect((error as Error).message).toContain(D1);
    expect((error as Error).message).toContain('commit vanished');
  });

  test('lease release failures are reported without masking enqueue success or failure', async () => {
    const base = createStore();
    const failingRelease: PromotionDetectionStore = {
      getEventDelivery: (deliveryId) => base.getEventDelivery(deliveryId),
      recordEventDelivery: (input) => base.recordEventDelivery(input),
      listEventDeliveries: () => base.listEventDeliveries(),
      listReports: () => base.listReports(),
      isEventDeliveryCompleted: (deliveryId) =>
        base.isEventDeliveryCompleted(deliveryId),
      getTargetLease: (target) => base.getTargetLease(target),
      acquireTargetLease: (input) => base.acquireTargetLease(input),
      releaseTargetLease: () => {
        throw new Error('lease store offline');
      },
    };

    const success = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store: failingRelease,
      enqueue: () => undefined,
    });
    const dispatched = await success.handlePush(
      pushRequest('2c2c2c2c-2c2c-4c2c-8c2c-2c2c2c2c2c2c'),
    );
    assertDispatched(dispatched, D1);
    expect(dispatched.leaseReleaseError).toContain('lease store offline');

    const secondBase = createStore();
    const failingBoth: PromotionDetectionStore = {
      ...failingRelease,
      getEventDelivery: (deliveryId) => secondBase.getEventDelivery(deliveryId),
      recordEventDelivery: (input) => secondBase.recordEventDelivery(input),
      listEventDeliveries: () => secondBase.listEventDeliveries(),
      listReports: () => secondBase.listReports(),
      isEventDeliveryCompleted: (deliveryId) =>
        secondBase.isEventDeliveryCompleted(deliveryId),
      getTargetLease: (target) => secondBase.getTargetLease(target),
      acquireTargetLease: (input) => secondBase.acquireTargetLease(input),
      releaseTargetLease: () => {
        throw new Error('lease store offline');
      },
    };
    const failure = scheduler({
      github: fakeGitHub({ dev: [D1] }),
      store: failingBoth,
      enqueue: () => {
        throw new Error('queue offline');
      },
    });
    const error = await failure
      .handlePush(pushRequest('2d2d2d2d-2d2d-4d2d-8d2d-2d2d2d2d2d2d'))
      .catch((caught: unknown) => caught);
    expect(error).toBeInstanceOf(PromotionDetectionError);
    expect((error as PromotionDetectionError).code).toBe('enqueue-failed');
    expect((error as Error).message).toContain('queue offline');
    expect((error as Error).message).toContain('lease store offline');
  });

  test('requires a durable lease and rejects resolver scope mismatch', () => {
    expect(() =>
      createPromotionDetectionScheduler({
        repository,
        webhookSecret,
        github: { ...fakeGitHub(), repository: otherRepository },
        store: createStore(),
        holderId: 'test-holder',
        enqueue: () => undefined,
      }),
    ).toThrow('different repository');

    expect(() =>
      createPromotionDetectionScheduler({
        repository,
        webhookSecret,
        github: fakeGitHub(),
        store: createStore(),
        holderId: '',
        enqueue: () => undefined,
      }),
    ).toThrow('holderId');
  });

  test('rejects missing webhook credentials and invalid delivery IDs', async () => {
    expect(() =>
      createPromotionDetectionScheduler({
        repository,
        webhookSecret: '',
        github: fakeGitHub(),
        store: createStore(),
        holderId: 'test-holder',
        enqueue: () => undefined,
      }),
    ).toThrow('webhook secret');

    const detection = scheduler({});
    const error = await detection
      .handleOperator({ deliveryId: 'bad id', operator: 'maintainer' })
      .catch((caught: unknown) => caught);
    expect(error).toBeInstanceOf(PromotionDetectionError);
    expect((error as PromotionDetectionError).code).toBe('invalid-delivery');
  });
});
