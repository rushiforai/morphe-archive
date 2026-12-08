import { describe, expect, test } from 'bun:test';
import { Database } from 'bun:sqlite';
import { mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { createStorage } from './storage';
import { computeTaskKey } from './taskkey';
import type {
  PlannedTask,
  TaskIdentity,
  UsageRecord,
  ValidatedOutput,
  WorkerOutput,
} from './types';

function identity(
  packageName: string,
  overrides: Partial<TaskIdentity> = {},
): TaskIdentity {
  return {
    packageName,
    version: '1.0.0',
    variant: null,
    reviewType: 'observation',
    classification: 'baseline',
    targetId: 'bf-target',
    predecessorTargetId: null,
    evidenceDigests: ['a'.repeat(64)],
    methodologyVersion: '1',
    registrySubsetDigest: 'b'.repeat(64),
    promptPolicyDigest: 'c'.repeat(64),
    schemaPolicyDigest: 'd'.repeat(64),
    ...overrides,
  };
}

function makeTask(
  packageName: string,
  overrides: Partial<PlannedTask> = {},
): PlannedTask {
  const taskIdentity = identity(packageName);
  return {
    identity: taskIdentity,
    taskKey: computeTaskKey(taskIdentity),
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs: [],
    ...overrides,
  };
}

function usage(totalTokens: number): UsageRecord {
  return {
    requests: 1,
    inputTokens: Math.max(0, totalTokens - 2),
    outputTokens: Math.min(2, totalTokens),
    cacheReadTokens: 0,
    cacheWriteTokens: 0,
    reasoningTokens: 0,
    totalTokens,
    toolCalls: 0,
    costUsd: 0.001,
    costUnknown: false,
  };
}

function workerOutput(): WorkerOutput {
  return {
    kind: 'observation-proposal',
    proposals: [],
    evidenceIds: [],
    requestedEvidence: [],
    uncertainty: { level: 'low', reasons: [] },
    noImpactReason: null,
    notes: null,
  };
}

function validResult(): ValidatedOutput {
  return { status: 'valid', output: workerOutput(), reasons: [] };
}

describe('storage: schema and dedup', () => {
  test('migrates, registers targets and keeps one row per content-addressed key', () => {
    const storage = createStorage(':memory:');
    try {
      storage.migrate();
      storage.registerTarget({
        packageName: 'com.example.app',
        version: '1.0.0',
        variant: null,
        classification: 'baseline',
        targetId: 'bf-com-example-app-1-0-0',
      });
      storage.registerTarget({
        packageName: 'com.example.app',
        version: '1.0.0',
        variant: null,
        classification: 'baseline',
        targetId: 'bf-com-example-app-1-0-0',
      });
      const task = makeTask('com.example.app');
      storage.upsertTask(task, 'pending');
      storage.upsertTask(task, 'pending');
      expect(storage.listTasks('all')).toHaveLength(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');
      const ledger = storage.exportLedger() as { targets: unknown[] };
      expect(ledger.targets).toHaveLength(1);
      expect(storage.summary().tasks.pending).toBe(1);
    } finally {
      storage.close();
    }
  });

  test('migrates legacy usage and durably preserves completeness per attempt', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-usage-migration-'));
    const path = join(root, 'review.sqlite');
    try {
      let storage = createStorage(path);
      const runId = storage.beginRun('run', 'config-digest', 0);
      storage.recordUsage({
        runId,
        taskKey: 'legacy',
        attemptId: null,
        role: 'extractor',
        usage: usage(7),
        nowMs: 1,
      });
      storage.close();

      // Recreate the previous schema/version with an existing legacy usage row.
      const db = new Database(path);
      db.run('ALTER TABLE usage DROP COLUMN completeness');
      db.run('DELETE FROM schema_migrations WHERE version = 2');
      db.run('UPDATE schema_version SET version = 1');
      db.close();

      storage = createStorage(path);
      storage.recordUsage({
        runId,
        taskKey: 'new',
        attemptId: null,
        role: 'extractor',
        usage: {
          ...usage(5),
          costUsd: null,
          costUnknown: true,
          completeness: 'lower-bound',
        },
        nowMs: 2,
      });
      storage.close();
      storage = createStorage(path);
      try {
        const ledger = storage.exportLedger() as {
          usage: Array<{
            taskKey: string;
            completeness?: string;
            costUnknown: boolean;
          }>;
        };
        expect(ledger.usage[0]!.taskKey).toBe('legacy');
        expect(ledger.usage[0]!.completeness).toBeUndefined();
        expect(ledger.usage[1]).toMatchObject({
          taskKey: 'new',
          completeness: 'lower-bound',
          costUnknown: true,
        });
      } finally {
        storage.close();
      }
    } finally {
      rmSync(root, { recursive: true, force: true });
    }
  });
});

describe('storage: leases and fencing', () => {
  test('claims each task exclusively and honours priority order', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const baseline = makeTask('com.example.zzz');
      const coverage = makeTask('com.example.aaa', {
        identity: identity('com.example.aaa', {
          classification: 'coverage-change',
        }),
      });
      storage.upsertTask(baseline, 'pending');
      storage.upsertTask(coverage, 'pending');

      const filter = {
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      };
      const first = storage.claimNext(filter);
      const second = storage.claimNext(filter);
      const third = storage.claimNext(filter);
      expect(first?.taskKey).toBe(baseline.taskKey.key);
      expect(second?.taskKey).toBe(coverage.taskKey.key);
      expect(third).toBeNull();
      expect(storage.listTasks('leased')).toHaveLength(2);
    } finally {
      storage.close();
    }
  });

  test('concurrent claims lease each key exactly once and order fencing tokens', async () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const first = makeTask('com.example.aaa');
      const second = makeTask('com.example.bbb');
      storage.upsertTask(first, 'pending');
      storage.upsertTask(second, 'pending');
      const filter = {
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      };
      const [left, right] = await Promise.all([
        Promise.resolve().then(() => storage.claimNext(filter)),
        Promise.resolve().then(() => storage.claimNext(filter)),
      ]);
      expect(left).not.toBeNull();
      expect(right).not.toBeNull();
      // Each task key is claimed by exactly one lease.
      expect(new Set([left!.taskKey, right!.taskKey]).size).toBe(2);
      expect(left!.fencingToken).toBeLessThan(right!.fencingToken);
      expect(storage.claimNext(filter)).toBeNull();
      expect(storage.listTasks('leased')).toHaveLength(2);
      const ledger = storage.exportLedger() as {
        attempts: Array<{ fencingToken: number }>;
      };
      expect(ledger.attempts.map((attempt) => attempt.fencingToken)).toEqual([
        left!.fencingToken,
        right!.fencingToken,
      ]);
    } finally {
      storage.close();
    }
  });

  test('heartbeat extends a lease and expiry returns the fencing token for reclaim', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const task = makeTask('com.example.app');
      storage.upsertTask(task, 'pending');
      const lease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      });
      expect(lease).not.toBeNull();
      expect(storage.heartbeat(lease!, 500)).toBe(true);
      expect(storage.expireLeases(1000)).toEqual([]);
      expect(storage.expireLeases(1500)).toEqual([lease!.fencingToken]);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');

      const reclaimed = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 1500,
      });
      expect(reclaimed?.taskKey).toBe(task.taskKey.key);
      expect(reclaimed!.fencingToken).toBeGreaterThan(lease!.fencingToken);
    } finally {
      storage.close();
    }
  });

  test('rejects late results from expired and stale leases but still records usage', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const task = makeTask('com.example.app');
      storage.upsertTask(task, 'pending');
      const firstLease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      });
      expect(firstLease).not.toBeNull();
      storage.expireLeases(1000);
      const secondLease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 1000,
      });
      expect(secondLease).not.toBeNull();

      // The original attempt ended; its late result is rejected.
      const late = storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: firstLease!.attemptId,
        fencingToken: firstLease!.fencingToken,
        result: validResult(),
        usage: {
          ...usage(7),
          completeness: 'lower-bound',
          costUsd: null,
          costUnknown: true,
        },
        model: null,
        nowMs: 1001,
      });
      expect(late.persisted).toBe(false);
      expect(late.reason).toBe('attempt-not-active');

      // A live attempt presented with an older fencing token is also stale.
      const staleToken = storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: secondLease!.attemptId,
        fencingToken: firstLease!.fencingToken,
        result: validResult(),
        usage: usage(9),
        model: null,
        nowMs: 1001,
      });
      expect(staleToken.persisted).toBe(false);
      expect(staleToken.reason).toBe('stale-fencing-token');

      expect(storage.getTask(task.taskKey.key)?.state).toBe('leased');
      const ledger = storage.exportLedger() as {
        results: unknown[];
        usage: Array<{
          totalTokens: number;
          attemptId: number | null;
          completeness?: string;
        }>;
      };
      expect(ledger.results).toHaveLength(0);
      // Both late calls remain visible for cost accounting.
      expect(ledger.usage).toHaveLength(2);
      expect(ledger.usage[0]!.attemptId).toBe(firstLease!.attemptId);
      expect(ledger.usage[0]!.completeness).toBe('lower-bound');

      const accepted = storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: secondLease!.attemptId,
        fencingToken: secondLease!.fencingToken,
        result: validResult(),
        usage: { ...usage(11), completeness: 'complete' },
        model: null,
        nowMs: 1002,
      });
      expect(accepted).toEqual({ persisted: true, reason: null });
      const updatedLedger = storage.exportLedger() as {
        usage: Array<{ completeness?: string }>;
      };
      expect(updatedLedger.usage[2]!.completeness).toBe('complete');
      storage.recordReview({
        taskKey: task.taskKey.key,
        attemptId: secondLease!.attemptId,
        decision: 'accept',
        reviewerModel: null,
        reasons: ['ok'],
        nowMs: 1003,
      });
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
    } finally {
      storage.close();
    }
  });

  test('malformed results are persisted as failed and never acknowledged', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const task = makeTask('com.example.app');
      storage.upsertTask(task, 'pending');
      const lease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      })!;
      const result = storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: lease.attemptId,
        fencingToken: lease.fencingToken,
        result: {
          validationFailed: true,
          status: 'invalid-json',
          reasons: ['not json'],
        },
        usage: usage(4),
        model: null,
        nowMs: 1,
      });
      expect(result.persisted).toBe(true);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('failed');
      expect(storage.summary().reviews).toEqual({
        accept: 0,
        reject: 0,
        defer: 0,
      });
      const ledger = storage.exportLedger() as {
        results: Array<{ validationStatus: string; reasons: string[] }>;
      };
      expect(ledger.results).toHaveLength(1);
      expect(ledger.results[0]!.validationStatus).toBe('invalid-json');
    } finally {
      storage.close();
    }
  });
});

describe('storage: restart and recovery', () => {
  test('reopens with the same ledger, reclaims expired work and never re-claims accepted tasks', () => {
    const dir = mkdtempSync(join(tmpdir(), 'insights-review-storage-'));
    const path = join(dir, 'state.sqlite');
    const task = makeTask('com.example.app');
    try {
      let storage = createStorage(path);
      const runId = storage.beginRun('run', 'config-digest', 0);
      storage.upsertTask(task, 'pending');
      const lease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      })!;
      storage.close();

      storage = createStorage(path);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('leased');
      expect(storage.expireLeases(1000)).toEqual([lease.fencingToken]);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');
      const reclaimed = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 1000,
      })!;
      const persisted = storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: reclaimed.attemptId,
        fencingToken: reclaimed.fencingToken,
        result: validResult(),
        usage: usage(12),
        model: null,
        nowMs: 1001,
      });
      expect(persisted.persisted).toBe(true);
      storage.recordReview({
        taskKey: task.taskKey.key,
        attemptId: reclaimed.attemptId,
        decision: 'accept',
        reviewerModel: 'reviewer-1',
        reasons: ['accepted'],
        nowMs: 1002,
      });
      storage.close();

      storage = createStorage(path);
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
      // Re-planning accepted work never downgrades or re-claims it.
      storage.upsertTask(task, 'pending');
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
      const claim = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 2000,
      });
      expect(claim).toBeNull();
      expect(storage.summary().reviews.accept).toBe(1);
      storage.close();
    } finally {
      rmSync(dir, { recursive: true, force: true });
    }
  });
});

describe('storage: budget ledger', () => {
  test('tracks reserved worst-case tokens against a cap and reconciles measured usage', () => {
    const storage = createStorage(':memory:', { tokenCap: 100 });
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      storage.reserveBudget(runId, 60, 0);
      expect(storage.budgetState(runId)).toEqual({
        reserved: 60,
        measured: 0,
        cap: 100,
        exhausted: false,
      });
      storage.reserveBudget(runId, 50, 0);
      expect(storage.budgetState(runId)).toEqual({
        reserved: 110,
        measured: 0,
        cap: 100,
        exhausted: true,
      });
      storage.reconcileBudget(runId, 10);
      expect(storage.budgetState(runId)).toEqual({
        reserved: 50,
        measured: 10,
        cap: 100,
        exhausted: false,
      });
      storage.reconcileBudget(runId, 70);
      expect(storage.budgetState(runId).measured).toBe(80);
      expect(storage.budgetState(runId).reserved).toBe(0);
      storage.endRun(runId, 'completed', 1);
      const ledger = storage.exportLedger() as {
        runs: Array<{
          runId: number;
          measuredTokens: number;
          tokenCap: number | null;
        }>;
        budgetReservations: Array<{ reconciled: boolean }>;
      };
      expect(ledger.runs[0]!.measuredTokens).toBe(80);
      expect(ledger.runs[0]!.tokenCap).toBe(100);
      expect(
        ledger.budgetReservations.filter((item) => item.reconciled),
      ).toHaveLength(2);
    } finally {
      storage.close();
    }
  });

  test('summary aggregates task, attempt, usage and review state', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const task = makeTask('com.example.app');
      storage.upsertTask(task, 'pending');
      const lease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      })!;
      storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: lease.attemptId,
        fencingToken: lease.fencingToken,
        result: validResult(),
        usage: usage(15),
        model: {
          role: 'extractor',
          selector: 'fake/model',
          modelId: 'fake-1',
          usedFallback: false,
        },
        nowMs: 1,
      });
      storage.recordReview({
        taskKey: task.taskKey.key,
        attemptId: lease.attemptId,
        decision: 'accept',
        reviewerModel: null,
        reasons: ['auto'],
        nowMs: 2,
      });
      const summary = storage.summary();
      expect(summary.tasks['completed-accepted']).toBe(1);
      expect(summary.attempts.total).toBe(1);
      expect(summary.attempts.completed).toBe(1);
      expect(summary.usage.requests).toBe(1);
      expect(summary.usage.totalTokens).toBe(15);
      expect(summary.usage.costUsd).toBeCloseTo(0.001, 6);
      expect(summary.usage.costUnknownCount).toBe(0);
      expect(summary.reviews).toEqual({ accept: 1, reject: 0, defer: 0 });
      expect(summary.runs).toBe(1);
    } finally {
      storage.close();
    }
  });
});

describe('storage: accepted model records', () => {
  test('records the resolved model of an accepted result', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const task = makeTask('com.example.app');
      storage.upsertTask(task, 'pending');
      const lease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
      })!;
      storage.persistResult({
        taskKey: task.taskKey.key,
        attemptId: lease.attemptId,
        fencingToken: lease.fencingToken,
        result: validResult(),
        usage: usage(10),
        model: {
          role: 'analyst',
          selector: 'fake/analyst',
          modelId: 'fake-analyst-1',
          usedFallback: false,
        },
        nowMs: 1,
      });
      storage.recordReview({
        taskKey: task.taskKey.key,
        attemptId: lease.attemptId,
        decision: 'accept',
        reviewerModel: null,
        reasons: ['ok'],
        nowMs: 2,
      });
      expect(storage.getAcceptedModels()).toEqual({
        [task.taskKey.key]: {
          role: 'analyst',
          selector: 'fake/analyst',
          modelId: 'fake-analyst-1',
        },
      });
    } finally {
      storage.close();
    }
  });

  test('rejected and failed work never yields an accepted model record', () => {
    const storage = createStorage(':memory:');
    try {
      const runId = storage.beginRun('run', 'config-digest', 0);
      const rejected = makeTask('com.example.rejected');
      const failed = makeTask('com.example.failed');
      storage.upsertTask(rejected, 'pending');
      storage.upsertTask(failed, 'pending');
      const rejectedLease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 0,
        taskKeys: [rejected.taskKey.key],
      })!;
      storage.persistResult({
        taskKey: rejected.taskKey.key,
        attemptId: rejectedLease.attemptId,
        fencingToken: rejectedLease.fencingToken,
        result: validResult(),
        usage: usage(10),
        model: {
          role: 'extractor',
          selector: 'fake/extractor',
          modelId: 'fake-extractor-1',
          usedFallback: false,
        },
        nowMs: 1,
      });
      storage.recordReview({
        taskKey: rejected.taskKey.key,
        attemptId: rejectedLease.attemptId,
        decision: 'reject',
        reviewerModel: null,
        reasons: ['unsupported'],
        nowMs: 2,
      });
      const failedLease = storage.claimNext({
        dependencySatisfied: () => true,
        runId,
        leaseMs: 1000,
        nowMs: 2,
        taskKeys: [failed.taskKey.key],
      })!;
      expect(failedLease.taskKey).toBe(failed.taskKey.key);
      storage.persistResult({
        taskKey: failed.taskKey.key,
        attemptId: failedLease.attemptId,
        fencingToken: failedLease.fencingToken,
        result: {
          validationFailed: true,
          status: 'schema-violation',
          reasons: ['bad-shape'],
        },
        usage: usage(5),
        model: {
          role: 'extractor',
          selector: 'fake/extractor',
          modelId: 'fake-extractor-2',
          usedFallback: false,
        },
        nowMs: 3,
      });
      expect(storage.getTask(rejected.taskKey.key)?.state).toBe(
        'completed-rejected',
      );
      expect(storage.getTask(failed.taskKey.key)?.state).toBe('failed');
      expect(storage.getAcceptedModels()).toEqual({});
    } finally {
      storage.close();
    }
  });
});
