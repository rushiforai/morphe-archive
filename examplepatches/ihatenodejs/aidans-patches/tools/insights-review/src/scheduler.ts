// Deterministic task ordering and readiness (plan 07).
//
// Priority bands, lowest first:
//   0 current missing targets   (baseline)
//   1 stale coverage            (coverage-change)
//   2 historical gaps           (version-transition, correction, registry-conflict)
//   3 no-impact reviews         (no-impact-review)
//   4 independent verification  (independent-verification)
//
// Ties break on the human-readable task-key slug, then the content-addressed
// key, so ordering is reproducible across runs and machines.

import type { PlannedTask, TaskClassification, TaskState } from './types';

const PRIORITY_BY_CLASSIFICATION: Record<TaskClassification, number> = {
  baseline: 0,
  'coverage-change': 1,
  'version-transition': 2,
  correction: 2,
  'registry-conflict': 2,
  'no-impact-review': 3,
  'independent-verification': 4,
};

/** Score for a classification; smaller runs first. */
export function classificationPriority(
  classification: TaskClassification,
): number {
  return PRIORITY_BY_CLASSIFICATION[classification];
}

/** Priority for a planned task; the scheduler and storage must agree on this. */
export function taskPriority(task: PlannedTask): number {
  return classificationPriority(task.identity.classification);
}

/** Terminal states satisfy dependency edges and are never re-claimed. */
export function isTerminalState(state: TaskState): boolean {
  return state === 'completed-accepted' || state === 'completed-rejected';
}

function compareTasks(a: PlannedTask, b: PlannedTask): number {
  const priority = taskPriority(a) - taskPriority(b);
  if (priority !== 0) return priority;
  if (a.taskKey.slug !== b.taskKey.slug)
    return a.taskKey.slug < b.taskKey.slug ? -1 : 1;
  if (a.taskKey.key !== b.taskKey.key)
    return a.taskKey.key < b.taskKey.key ? -1 : 1;
  // Fully equal keys cannot happen for distinct tasks; keep insertion order
  // stable for defensive determinism.
  return 0;
}

/**
 * Sorts tasks in dispatch order without mutating the input. Dependency
 * readiness is the controller's concern; this only ranks eligible work.
 */
export function orderTasks(tasks: PlannedTask[]): PlannedTask[] {
  return [...tasks].sort(compareTasks);
}

/**
 * A task is ready when discovery left no unresolved input and every
 * dependency has reached an accepted or rejected terminal state. A failed or
 * pending dependency keeps the dependent waiting (it is not silently skipped).
 */
export function isReady(
  task: PlannedTask,
  stateOf: (key: string) => TaskState | undefined,
): boolean {
  if (task.unresolvedReasons.length > 0) return false;
  for (const dependencyKey of task.dependencyKeys) {
    const state = stateOf(dependencyKey);
    if (state === undefined || !isTerminalState(state)) return false;
  }
  return true;
}
