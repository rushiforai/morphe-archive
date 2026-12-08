import { describe, expect, test } from 'bun:test';
import {
  classificationPriority,
  isReady,
  isTerminalState,
  orderTasks,
  taskPriority,
} from './scheduler';
import { computeTaskKey } from './taskkey';
import type {
  PlannedTask,
  TaskClassification,
  TaskIdentity,
  TaskState,
} from './types';

function identity(overrides: Partial<TaskIdentity> = {}): TaskIdentity {
  return {
    packageName: 'com.example.app',
    version: '1.0.0',
    variant: null,
    reviewType: 'observation',
    classification: 'baseline',
    targetId: 'bf-com-example-app-1-0-0',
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
  classification: TaskClassification,
  overrides: Partial<PlannedTask> = {},
): PlannedTask {
  const taskIdentity = identity({ packageName, classification });
  return {
    identity: taskIdentity,
    taskKey: computeTaskKey(taskIdentity),
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs: [],
    ...overrides,
  };
}

describe('orderTasks', () => {
  test('orders priority bands before slug tie-breaks', () => {
    const verification = makeTask(
      'com.example.aaa',
      'independent-verification',
    );
    const baseline = makeTask('com.example.zzz', 'baseline');
    const coverage = makeTask('com.example.mmm', 'coverage-change');
    const historical = makeTask('com.example.hhh', 'version-transition');
    const noImpact = makeTask('com.example.nnn', 'no-impact-review');

    const ordered = orderTasks([
      verification,
      baseline,
      coverage,
      historical,
      noImpact,
    ]);
    expect(ordered.map((task) => task.identity.classification)).toEqual([
      'baseline',
      'coverage-change',
      'version-transition',
      'no-impact-review',
      'independent-verification',
    ]);
  });

  test('tie-breaks deterministically on the task-key slug', () => {
    const aaa = makeTask('com.example.aaa', 'baseline');
    const zzz = makeTask('com.example.zzz', 'baseline');
    const first = orderTasks([zzz, aaa]);
    const second = orderTasks([aaa, zzz]);
    expect(first.map((task) => task.taskKey.key)).toEqual(
      second.map((task) => task.taskKey.key),
    );
    expect(first[0]!.taskKey.slug < first[1]!.taskKey.slug).toBe(true);
  });

  test('does not mutate the input array', () => {
    const verification = makeTask(
      'com.example.aaa',
      'independent-verification',
    );
    const baseline = makeTask('com.example.zzz', 'baseline');
    const input = [verification, baseline];
    const ordered = orderTasks(input);
    expect(input[0]).toBe(verification);
    expect(ordered[0]).toBe(baseline);
  });

  test('classification priorities are stable and explicit', () => {
    expect(classificationPriority('baseline')).toBe(0);
    expect(classificationPriority('coverage-change')).toBe(1);
    expect(classificationPriority('version-transition')).toBe(2);
    expect(classificationPriority('correction')).toBe(2);
    expect(classificationPriority('registry-conflict')).toBe(2);
    expect(classificationPriority('no-impact-review')).toBe(3);
    expect(classificationPriority('independent-verification')).toBe(4);
    expect(taskPriority(makeTask('com.example.app', 'correction'))).toBe(2);
  });
});

describe('isReady', () => {
  test('requires no unresolved reasons', () => {
    const task = makeTask('com.example.app', 'baseline', {
      unresolvedReasons: ['missing metadata'],
    });
    expect(isReady(task, () => 'completed-accepted')).toBe(false);
  });

  test('waits for every dependency to reach an accepted/rejected terminal state', () => {
    const task = makeTask('com.example.app', 'no-impact-review', {
      dependencyKeys: ['tk-dep-one', 'tk-dep-two'],
    });
    const states = new Map<string, TaskState>([
      ['tk-dep-one', 'completed-accepted'],
      ['tk-dep-two', 'pending'],
    ]);
    expect(isReady(task, (key) => states.get(key))).toBe(false);
    states.set('tk-dep-two', 'completed-rejected');
    expect(isReady(task, (key) => states.get(key))).toBe(true);
  });

  test('a failed or missing dependency keeps the task waiting', () => {
    const task = makeTask('com.example.app', 'no-impact-review', {
      dependencyKeys: ['tk-dep-one'],
    });
    expect(isReady(task, () => 'failed')).toBe(false);
    expect(isReady(task, () => undefined)).toBe(false);
  });

  test('terminal predicate excludes failed and leased states', () => {
    expect(isTerminalState('completed-accepted')).toBe(true);
    expect(isTerminalState('completed-rejected')).toBe(true);
    expect(isTerminalState('failed')).toBe(false);
    expect(isTerminalState('leased')).toBe(false);
    expect(isTerminalState('pending')).toBe(false);
    expect(isTerminalState('blocked')).toBe(false);
  });
});
