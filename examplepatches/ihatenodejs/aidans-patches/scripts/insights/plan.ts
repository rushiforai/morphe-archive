// Deterministic backfill planning over a discovery manifest and the local
// insights dataset. Planning is a pure data join: it never calls a model or the
// network, never executes historical content, and never infers a decision.
import type { Dataset } from './dataset';
import type {
  BackfillManifest,
  BackfillTarget,
  PlanReport,
  PlanRequest,
  PlanTask,
  PlanTaskStatus,
} from './historical-types';
import { packageSlug, versionSlug } from './ids';
import type { ObservationsDocument, ReviewDecision } from './types';

const limitation =
  'Planning is a deterministic local join of the discovery manifest to accepted dataset decisions. ' +
  'estimatedWorkUnits is a fixed heuristic (2 + evidence kinds for a missing target, 1 for a stale target, 0 otherwise); ' +
  'it is not a token cost, model call, duration, or price estimate. ' +
  'No model or AI call is made to determine reviewed, missing, stale, unresolved, dependency, or independent status.';

function byteCompare(left: string, right: string): number {
  return Buffer.compare(Buffer.from(left), Buffer.from(right));
}

/** Mirror the dataset decision-chain rule: the single terminal decision wins. */
function lastDecision(
  decisions: ReviewDecision[],
  id: string,
): ReviewDecision | undefined {
  const events = decisions.filter((decision) => decision.recordId === id);
  const predecessors = new Set(
    events
      .map((decision) => decision.previousDecision)
      .filter((value): value is string => value !== null),
  );
  const terminals = events.filter((decision) => !predecessors.has(decision.id));
  return terminals.length === 1 ? terminals[0] : undefined;
}

function observationsDocument(
  dataset: Dataset,
  target: BackfillTarget,
): ObservationsDocument | undefined {
  // Dataset directories use the exact package name (validated as a safe slug)
  // and the encoded version directory.
  packageSlug(target.packageName);
  const key =
    `apps/${target.packageName}/${versionSlug(target.version)}` +
    '/observations.json';
  const document = dataset.documents.get(key);
  if (!document || document.documentType !== 'observations') return undefined;
  return document;
}

/** A target is reviewed only when its exact package/version artifact has an
 * accepted terminal decision in that version's observations document. */
function isReviewed(
  document: ObservationsDocument,
  target: BackfillTarget,
): boolean {
  return document.observations.some(
    (observation) =>
      observation.artifact !== null &&
      observation.artifact.packageName === target.packageName &&
      observation.artifact.versionName === target.version &&
      lastDecision(document.decisions, observation.id)?.disposition ===
        'accepted',
  );
}

/**
 * Commit indexes supplied by discovery chronology. The manifest carries no
 * separate commit list, so only revisions named by targets and their support
 * intervals can be ordered; any other revision remains unorderable on purpose.
 */
function chronologyIndexes(manifest: BackfillManifest): Map<string, number> {
  const indexes = new Map<string, number>();
  function record(revision: string, index: number): void {
    const current = indexes.get(revision);
    indexes.set(
      revision,
      current === undefined ? index : Math.max(current, index),
    );
  }
  for (const target of manifest.targets) {
    record(target.sourceRevision, target.chronology.firstCommitIndex);
    for (const interval of target.supportIntervals) {
      record(interval.firstRevision, interval.firstCommitIndex);
      if (interval.lastRevision !== null && interval.lastCommitIndex !== null)
        record(interval.lastRevision, interval.lastCommitIndex);
    }
  }
  return indexes;
}

function newestTargetIndex(
  target: BackfillTarget,
  indexes: Map<string, number>,
): number {
  let newest = target.chronology.firstCommitIndex;
  if (target.chronology.lastCommitIndex !== null)
    newest = Math.max(newest, target.chronology.lastCommitIndex);
  for (const provenance of target.provenance) {
    const index = indexes.get(provenance.revision);
    if (index !== undefined) newest = Math.max(newest, index);
  }
  return newest;
}

function observationCommits(document: ObservationsDocument): string[] {
  const commits: string[] = [];
  for (const observation of document.observations)
    for (const evidence of observation.evidence)
      if (
        'commit' in evidence &&
        /^[0-9a-f]{40}(?![\s\S])/.test(evidence.commit)
      )
        commits.push(evidence.commit);
  return commits;
}

/**
 * Stale means the dataset document may predate the target's discovered
 * evidence. With no orderable git-commit evidence in the document, or with a
 * document commit absent from manifest chronology, freshness cannot be proved
 * and the target is conservatively stale.
 */
function isStale(
  document: ObservationsDocument,
  target: BackfillTarget,
  indexes: Map<string, number>,
): boolean {
  const commits = observationCommits(document);
  if (!commits.length) return true;
  let newestDocumentIndex: number | undefined;
  for (const commit of commits) {
    const index = indexes.get(commit);
    if (index === undefined) return true;
    newestDocumentIndex =
      newestDocumentIndex === undefined
        ? index
        : Math.max(newestDocumentIndex, index);
  }
  return newestTargetIndex(target, indexes) > newestDocumentIndex!;
}

function statusFor(
  target: BackfillTarget,
  document: ObservationsDocument | undefined,
  indexes: Map<string, number>,
): PlanTaskStatus {
  if (
    target.classification === 'unresolved' ||
    target.evidenceAvailability === 'none'
  )
    return 'unresolved';
  if (!document) return 'missing';
  if (isStale(document, target, indexes)) return 'stale';
  return 'up-to-date';
}

/** Resolve a target's predecessor version to its pending manifest target IDs. */
function pendingDependencies(
  target: BackfillTarget,
  targets: BackfillTarget[],
  statuses: Map<string, PlanTaskStatus>,
): string[] {
  if (target.predecessor === null) return [];
  const matches = targets.filter(
    (candidate) =>
      candidate.id !== target.id &&
      candidate.packageName === target.packageName &&
      (candidate.id === target.predecessor ||
        candidate.version === target.predecessor),
  );
  return matches
    .filter((candidate) => statuses.get(candidate.id) !== 'up-to-date')
    .map((candidate) => candidate.id)
    .sort(byteCompare);
}

export function planBackfill(request: PlanRequest): PlanReport {
  const { dataset, manifest } = request;
  const indexes = chronologyIndexes(manifest);
  const entries = manifest.targets.map((target) => {
    const document = observationsDocument(dataset, target);
    return {
      target,
      document,
      status: statusFor(target, document, indexes),
      reviewed: document !== undefined && isReviewed(document, target),
    };
  });
  const byTarget = new Map(entries.map((entry) => [entry.target.id, entry]));
  const statuses = new Map(
    [...byTarget].map(([id, entry]) => [id, entry.status]),
  );
  const dependencies = new Map(
    manifest.targets.map((target) => [
      target.id,
      pendingDependencies(target, manifest.targets, statuses),
    ]),
  );
  const hasPendingDependent = new Set<string>();
  for (const ids of dependencies.values())
    for (const id of ids) hasPendingDependent.add(id);

  const tasks: PlanTask[] = [...byTarget.values()]
    .map(({ target, status, reviewed }) => {
      const pending = status !== 'up-to-date';
      const taskDependencies = dependencies.get(target.id)!;
      return {
        targetId: target.id,
        packageName: target.packageName,
        version: target.version,
        status,
        reviewed,
        dependencies: taskDependencies,
        independent:
          pending &&
          taskDependencies.length === 0 &&
          !hasPendingDependent.has(target.id),
        estimatedWorkUnits:
          status === 'missing'
            ? 2 + target.evidenceKinds.length
            : status === 'stale'
              ? 1
              : 0,
      };
    })
    .sort(
      (left, right) =>
        byteCompare(left.packageName, right.packageName) ||
        byteCompare(left.targetId, right.targetId),
    );

  const count = (status: PlanTaskStatus) =>
    tasks.filter((task) => task.status === status).length;
  const reviewed = tasks.filter((task) => task.reviewed).length;
  return {
    manifestRepository: manifest.repository,
    dryRun: true,
    tasks,
    summary: {
      total: tasks.length,
      missing: count('missing'),
      stale: count('stale'),
      upToDate: count('up-to-date'),
      unresolved: count('unresolved'),
      reviewed,
      unreviewed: tasks.length - reviewed,
      independentBranches: tasks.filter((task) => task.independent).length,
      estimatedWorkUnits: tasks.reduce(
        (total, task) => total + task.estimatedWorkUnits,
        0,
      ),
    },
    limitation,
  };
}
