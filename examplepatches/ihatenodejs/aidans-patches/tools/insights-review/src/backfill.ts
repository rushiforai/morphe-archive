// Historical backfill planning and reporting (review-engine backfill surface).
//
// This module is pure: it never reads Git, the manifest, the network, or the
// clock. `commands/backfill.ts` supplies discovery output, the manifest's
// explicit target classifications, and the disposable ledger; every ordering
// and selection decision here is deterministic so two runs over the same
// inputs produce byte-identical documents.
//
// Global selection priority (lowest first) comes from the manifest target
// classification, not from the review type:
//   0 current/supported target   (`current` or `reintroduced`)
//   1 version-transition         (explicit predecessor edge)
//   2 everything else
//
// Only the selected slice is grouped into per-package batches. Non-dispatchable
// tasks (unresolved input, terminal-rejected, failed, broken dependency edges)
// and work beyond the cap are emitted as gaps instead of consuming the cap.

import { isPlainObject } from './paths';
import { orderTasks } from './scheduler';
import type {
  DiscoveryResult,
  PlannedTask,
  ReviewConfig,
  TaskClassification,
  TaskInput,
  TaskState,
  WorkerOutput,
} from './types';

export const BACKFILL_BATCH_KIND = 'insights-backfill-batch';
export const BACKFILL_REPORT_KIND = 'insights-backfill-report';
export const BACKFILL_RUN_KIND = 'insights-backfill-run';
export const BACKFILL_DEFAULT_EVIDENCE_SCOPE = 'historical-documented';

/**
 * `historical-documented` tasks are derived only from historical documents and
 * pinned Git evidence. `artifact-evidence` additionally carries at least one
 * `apk-lab insights` document input for the exact package/version.
 */
export type BackfillEvidenceScope =
  typeof BACKFILL_DEFAULT_EVIDENCE_SCOPE | 'artifact-evidence';

export interface BackfillBatch {
  packageName: string;
  /** 0 current/supported, 1 version transition, 2 the remaining work. */
  priority: number;
  /** Dispatch order: stable scheduler ordering, never an arbitrary set order. */
  taskKeys: string[];
  /** Sorted unique classifications represented by the selected tasks. */
  classifications: TaskClassification[];
  /** Selected tasks are dispatchable, so this stays 0; gaps carry reasons. */
  blocked: number;
  reasons: string[];
}

export interface BackfillGap {
  packageName: string;
  targetId: string;
  taskKey: string;
  classification: TaskClassification;
  /** Ledger state, or null when the task has never been scheduled. */
  state: TaskState | null;
  evidenceScope: BackfillEvidenceScope;
  reasons: string[];
}

export interface BackfillBatchDocument {
  schemaVersion: 1;
  kind: typeof BACKFILL_BATCH_KIND;
  batches: BackfillBatch[];
  /** Every task intentionally not selected, with stable reasons. */
  gaps: BackfillGap[];
  /** Discovery diagnostics, including fatal inventory failures. */
  diagnostics: Array<{ code: string; detail: string }>;
  /** Manifest/discovery skips that never became tasks. */
  skipped: Array<{ targetId: string; reason: string }>;
  inventoryStatus: 'ok' | 'failed';
  totals: {
    batches: number;
    tasks: number;
    blocked: number;
    skipped: number;
    deferred: number;
  };
}

export interface BuildBackfillPlanOptions {
  /** Accepted task keys from the disposable ledger; never re-queued. */
  acceptedKeys?: Iterable<string>;
  /** Ledger states used to exclude work the storage will not claim again. */
  ledgerStates?: ReadonlyMap<string, TaskState>;
  /** Explicit manifest target classification keyed by target ID. */
  targetClassifications?: ReadonlyMap<string, string>;
  /** Optional exact package filter. */
  apps?: readonly string[];
  /** Selection cap across all packages; defaults to unbounded. */
  maxTasks?: number;
  diagnostics?: Array<{ code: string; detail: string }>;
  skippedTargets?: Array<{ targetId: string; reason: string }>;
  /** True when discovery reported a fatal inventory failure. */
  inventoryFailed?: boolean;
}

export interface LedgerTaskRecord {
  taskKey: string;
  state: TaskState;
  identity: {
    packageName: string;
    targetId: string;
    classification: TaskClassification;
    version: string;
  };
  unresolvedReasons: string[];
  inputs: TaskInput[];
  hasArtifactEvidence: boolean;
}

export interface LedgerTargetRecord {
  targetId: string;
  packageName: string;
}

export interface BackfillAppCounts {
  /** Tasks discovery derives today for the package. */
  discovered: number;
  /** Accepted ledger rows for the package (canonical research evidence). */
  accepted: number;
  /** Non-accepted ledger rows no longer derived by current discovery. */
  stale: number;
  /** Ledger rows the controller marked blocked. */
  blocked: number;
  /** Ledger rows the controller marked failed. */
  failed: number;
  /** Derived tasks discovery left with unresolved input. */
  unresolved: number;
  /** Discovery skips attributable to the package (up-to-date/already-reviewed). */
  skipped: number;
}

export interface BackfillAppReport {
  packageName: string;
  counts: BackfillAppCounts;
  evidenceScope: BackfillEvidenceScope;
  gaps: BackfillGap[];
}

export interface BackfillReportTotals extends BackfillAppCounts {
  apps: number;
  gaps: number;
  /** Skips with no exact package attribution; never guessed from a target id. */
  unattributedSkipped: number;
}

export interface BackfillReportDocument {
  schemaVersion: 1;
  kind: typeof BACKFILL_REPORT_KIND;
  apps: BackfillAppReport[];
  totals: BackfillReportTotals;
  diagnostics: Array<{ code: string; detail: string }>;
  skipped: Array<{ targetId: string; reason: string }>;
  inventoryStatus: 'ok' | 'failed';
  budget: {
    maxTasksPerRun: number;
    maxCostUsdPerRun: number | null;
    costUnknown: boolean;
    usage: {
      totalTokens: number;
      requests: number;
      costUsd: number | null;
      costUnknownCount: number;
    };
  };
  resume: {
    command: string;
    apps: string[];
    maxTasks: number;
  };
}

export interface BackfillUsageTelemetry {
  totalTokens: number;
  requests: number;
  costUsd: number | null;
  costUnknownCount: number;
}

export interface BuildBackfillReportOptions {
  discovery: DiscoveryResult;
  /** Raw `ReviewStorage.exportLedger()` value; parsed defensively. */
  ledger: unknown;
  usage: BackfillUsageTelemetry;
  config: ReviewConfig;
  apps?: readonly string[];
  maxTasks: number;
  /** Config path for the deterministic resume command. */
  configPath: string;
}

const TASK_STATES: readonly TaskState[] = [
  'pending',
  'leased',
  'blocked',
  'completed-accepted',
  'completed-rejected',
  'failed',
];

const TASK_CLASSIFICATIONS: readonly TaskClassification[] = [
  'baseline',
  'version-transition',
  'coverage-change',
  'no-impact-review',
  'correction',
  'registry-conflict',
  'independent-verification',
];

const CURRENT_TARGET_CLASSIFICATIONS: Record<string, true> = {
  current: true,
  reintroduced: true,
};

/** Discovery codes that mean the inventory itself could not be read. */
const FATAL_INVENTORY_CODES: Record<string, true> = {
  DISCOVERY_MANIFEST_MISSING: true,
  DISCOVERY_MANIFEST_UNPARSEABLE: true,
  DISCOVERY_MANIFEST_UNSUPPORTED: true,
  DISCOVERY_UNSAFE_PATH: true,
};

function compareStrings(left: string, right: string): number {
  return left < right ? -1 : left > right ? 1 : 0;
}

function sortedUnique(values: Iterable<string>): string[] {
  return [...new Set(values)].sort(compareStrings);
}

const PROPOSAL_DOCUMENT_KINDS: Record<string, true> = {
  observations: true,
  'coverage-candidate': true,
  coverage: true,
};

function isProposalDocumentKind(value: unknown): boolean {
  return typeof value === 'string' && PROPOSAL_DOCUMENT_KINDS[value] === true;
}

/**
 * Only proposals from a `valid` result are applicable. Structural validation
 * already happened before persistence; this parse refuses rows whose persisted
 * shape no longer matches instead of guessing.
 */
function isApplicableOutput(value: unknown): value is WorkerOutput {
  if (!isPlainObject(value) || !Array.isArray(value.proposals)) return false;
  return value.proposals.every(
    (proposal) =>
      isPlainObject(proposal) &&
      isProposalDocumentKind(proposal.documentKind) &&
      (isPlainObject(proposal.document) || Array.isArray(proposal.document)),
  );
}

function isTaskState(value: unknown): value is TaskState {
  return (
    typeof value === 'string' &&
    (TASK_STATES as readonly string[]).includes(value)
  );
}

function isTaskClassification(value: unknown): value is TaskClassification {
  return (
    typeof value === 'string' &&
    (TASK_CLASSIFICATIONS as readonly string[]).includes(value)
  );
}

function stringArray(value: unknown): string[] {
  if (!Array.isArray(value)) return [];
  return value.filter((item): item is string => typeof item === 'string');
}

/**
 * Fatal inventory diagnostics. A result that produced no tasks and no skips
 * while reporting diagnostics is also treated as a failed inventory: an empty
 * successful report must mean the manifest was read and simply had no work.
 */
export function inventoryFailureCodes(
  result: Pick<DiscoveryResult, 'tasks' | 'skipped' | 'diagnostics'>,
): string[] {
  const codes = result.diagnostics
    .filter((diagnostic) => FATAL_INVENTORY_CODES[diagnostic.code] === true)
    .map((diagnostic) => diagnostic.code);
  if (
    result.tasks.length === 0 &&
    result.skipped.length === 0 &&
    result.diagnostics.length > 0
  ) {
    for (const diagnostic of result.diagnostics) codes.push(diagnostic.code);
  }
  return sortedUnique(codes);
}

const ARTIFACT_EVIDENCE_REASON_PREFIX = 'DISCOVERY_ARTIFACT_EVIDENCE_';

/**
 * Discovery keeps an accepted task when its artifacts are invalid/unreadable so
 * the new evidence gap surfaces; such a task is reported but never dispatched.
 */
export function isArtifactBlockedTask(
  task: Pick<PlannedTask, 'unresolvedReasons'>,
): boolean {
  return task.unresolvedReasons.some((reason) =>
    reason.startsWith(ARTIFACT_EVIDENCE_REASON_PREFIX),
  );
}

function hasArtifactEvidence(inputs: readonly TaskInput[]): boolean {
  return inputs.some((input) => input.kind === 'artifact-evidence');
}

function evidenceScopeForInputs(
  inputs: readonly TaskInput[],
): BackfillEvidenceScope {
  return hasArtifactEvidence(inputs)
    ? 'artifact-evidence'
    : BACKFILL_DEFAULT_EVIDENCE_SCOPE;
}

/**
 * Defensive parse of the disposable ledger. Underspecified rows (no exact
 * package/target identity) are ignored for per-app accounting instead of being
 * guessed from a slug or a target-id substring.
 */
export function parseLedgerTasks(ledger: unknown): LedgerTaskRecord[] {
  if (!isPlainObject(ledger) || !Array.isArray(ledger.tasks)) return [];
  const records: LedgerTaskRecord[] = [];
  for (const row of ledger.tasks) {
    if (!isPlainObject(row)) continue;
    const taskKey = row.taskKey;
    const state = row.state;
    const identity = row.identity;
    if (
      typeof taskKey !== 'string' ||
      !isTaskState(state) ||
      !isPlainObject(identity)
    ) {
      continue;
    }
    const packageName = identity.packageName;
    const targetId = identity.targetId;
    const classification = identity.classification;
    const version = identity.version;
    if (
      typeof packageName !== 'string' ||
      typeof targetId !== 'string' ||
      !isTaskClassification(classification) ||
      typeof version !== 'string'
    ) {
      continue;
    }
    const task = isPlainObject(row.task) ? row.task : null;
    const inputs = Array.isArray(task?.inputs)
      ? (task.inputs as TaskInput[])
      : [];
    records.push({
      taskKey,
      state,
      identity: { packageName, targetId, classification, version },
      unresolvedReasons: stringArray(task?.unresolvedReasons),
      inputs,
      hasArtifactEvidence: hasArtifactEvidence(inputs),
    });
  }
  return records;
}

export function parseLedgerTargets(ledger: unknown): LedgerTargetRecord[] {
  if (!isPlainObject(ledger) || !Array.isArray(ledger.targets)) return [];
  const records: LedgerTargetRecord[] = [];
  for (const row of ledger.targets) {
    if (!isPlainObject(row)) continue;
    const targetId = row.targetId;
    const packageName = row.packageName;
    if (typeof targetId !== 'string' || typeof packageName !== 'string')
      continue;
    records.push({ targetId, packageName });
  }
  return records;
}

/**
 * Last valid result per task. Later attempts supersede earlier ones; only
 * `validationStatus: 'valid'` rows with structurally applicable proposals are
 * returned, so apply never reinterprets raw model output.
 */
export function parseLedgerValidOutputs(
  ledger: unknown,
): Map<string, WorkerOutput> {
  if (!isPlainObject(ledger) || !Array.isArray(ledger.results))
    return new Map();
  const latest = new Map<string, { attemptId: number; output: WorkerOutput }>();
  for (const row of ledger.results) {
    if (!isPlainObject(row)) continue;
    const taskKey = row.taskKey;
    const attemptId = row.attemptId;
    const output = row.output;
    if (
      typeof taskKey !== 'string' ||
      typeof attemptId !== 'number' ||
      row.validationStatus !== 'valid' ||
      !isApplicableOutput(output)
    ) {
      continue;
    }
    const existing = latest.get(taskKey);
    if (existing === undefined || attemptId >= existing.attemptId) {
      latest.set(taskKey, { attemptId, output });
    }
  }
  return new Map(
    [...latest.entries()].map(([taskKey, entry]) => [taskKey, entry.output]),
  );
}

/** Manifest target classification drives the global priority tier. */
function taskPriority(
  task: PlannedTask,
  targetClassifications: ReadonlyMap<string, string> | undefined,
): number {
  const targetClassification = targetClassifications?.get(
    task.identity.targetId,
  );
  if (
    targetClassification !== undefined &&
    CURRENT_TARGET_CLASSIFICATIONS[targetClassification] === true
  ) {
    return 0;
  }
  if (task.identity.classification === 'version-transition') return 1;
  return 2;
}

function compareByPriority(
  left: PlannedTask,
  right: PlannedTask,
  targetClassifications: ReadonlyMap<string, string> | undefined,
): number {
  return (
    taskPriority(left, targetClassifications) -
      taskPriority(right, targetClassifications) ||
    compareStrings(left.identity.packageName, right.identity.packageName) ||
    compareStrings(left.identity.targetId, right.identity.targetId) ||
    compareStrings(left.taskKey.key, right.taskKey.key)
  );
}

function packageFilter(
  apps: readonly string[] | undefined,
): Set<string> | null {
  if (apps === undefined || apps.length === 0) return null;
  return new Set(apps);
}

function gapFor(
  task: PlannedTask,
  state: TaskState | null,
  reasons: readonly string[],
): BackfillGap {
  return {
    packageName: task.identity.packageName,
    targetId: task.identity.targetId,
    taskKey: task.taskKey.key,
    classification: task.identity.classification,
    state,
    evidenceScope: evidenceScopeForInputs(task.inputs),
    reasons: sortedUnique(reasons),
  };
}

interface SelectionResult {
  selected: PlannedTask[];
  gaps: BackfillGap[];
}

/**
 * Select dispatchable work in global priority order. A task is skipped before
 * the cap when discovery left unresolved input or the ledger marks it
 * terminal-rejected/failed (the storage will not claim it again). Dependencies
 * are pulled in ahead of their dependants; when a dependency is unavailable or
 * the cap is reached, the dependant is skipped instead of dispatched half-way.
 */
function selectTasks(
  tasks: readonly PlannedTask[],
  options: BuildBackfillPlanOptions,
): SelectionResult {
  const accepted = new Set(options.acceptedKeys ?? []);
  const states = options.ledgerStates;
  const maxTasks = options.maxTasks ?? Number.POSITIVE_INFINITY;
  const byKey = new Map(tasks.map((task) => [task.taskKey.key, task]));
  const ordered = [...tasks].sort((left, right) =>
    compareByPriority(left, right, options.targetClassifications),
  );
  const selected: PlannedTask[] = [];
  const selectedKeys = new Set<string>();
  const gaps = new Map<string, BackfillGap>();
  const deferred = new Set<string>();
  const visiting = new Set<string>();

  const addGap = (task: PlannedTask, reasons: readonly string[]): void => {
    if (gaps.has(task.taskKey.key)) return;
    gaps.set(
      task.taskKey.key,
      gapFor(task, states?.get(task.taskKey.key) ?? null, reasons),
    );
  };

  const intrinsicReasons = (task: PlannedTask): string[] => {
    const reasons = [...task.unresolvedReasons];
    const state = states?.get(task.taskKey.key);
    // Failed attempts remain retryable on a later run; only terminal
    // rejection is excluded. Accepted work is filtered before selection.
    if (state === 'completed-rejected') {
      reasons.push(`state:${state}`);
    }
    return sortedUnique(reasons);
  };

  const dependencySatisfied = (dependencyKey: string): boolean =>
    accepted.has(dependencyKey) ||
    selectedKeys.has(dependencyKey) ||
    states?.get(dependencyKey) === 'completed-rejected';

  const select = (task: PlannedTask): boolean => {
    const key = task.taskKey.key;
    if (accepted.has(key) || states?.get(key) === 'completed-accepted') {
      // Accepted work is normally satisfied without dispatch. Artifact-blocked
      // accepted work is the exception: new/invalid evidence must surface even
      // though the old research remains accepted.
      if (isArtifactBlockedTask(task)) {
        gaps.set(
          key,
          gapFor(
            task,
            states?.get(key) ?? 'completed-accepted',
            task.unresolvedReasons,
          ),
        );
      }
      return true;
    }
    if (selectedKeys.has(key)) return true;
    if (states?.get(key) === 'completed-rejected') {
      // Terminal rejection satisfies dependants but is never dispatched again.
      addGap(task, ['state:completed-rejected']);
      return false;
    }
    if (selected.length >= maxTasks) {
      deferred.add(key);
      addGap(task, ['deferred:max-tasks']);
      return false;
    }
    const intrinsic = intrinsicReasons(task);
    if (intrinsic.length > 0) {
      addGap(task, intrinsic);
      return false;
    }
    if (visiting.has(key)) {
      addGap(task, [`dependency-cycle:${key}`]);
      return false;
    }
    visiting.add(key);
    for (const dependencyKey of task.dependencyKeys) {
      if (dependencySatisfied(dependencyKey)) {
        continue;
      }
      const dependency = byKey.get(dependencyKey);
      if (dependency === undefined) {
        visiting.delete(key);
        addGap(task, [`dependency-unavailable:${dependencyKey}`]);
        return false;
      }
      if (!select(dependency)) {
        visiting.delete(key);
        addGap(task, [
          deferred.has(dependencyKey)
            ? `dependency-deferred:${dependencyKey}`
            : `dependency-unavailable:${dependencyKey}`,
        ]);
        return false;
      }
    }
    visiting.delete(key);
    if (selected.length >= maxTasks) {
      deferred.add(key);
      addGap(task, ['deferred:max-tasks']);
      return false;
    }
    selected.push(task);
    selectedKeys.add(key);
    return true;
  };

  for (const task of ordered) {
    const key = task.taskKey.key;
    if (accepted.has(key) && !isArtifactBlockedTask(task)) continue;
    if (selectedKeys.has(key)) continue;
    if (
      states?.get(key) === 'completed-accepted' &&
      !isArtifactBlockedTask(task)
    ) {
      continue;
    }
    select(task);
  }

  return {
    selected,
    gaps: [...gaps.values()].sort(
      (left, right) =>
        compareStrings(left.packageName, right.packageName) ||
        compareStrings(left.targetId, right.targetId) ||
        compareStrings(left.taskKey, right.taskKey),
    ),
  };
}

/**
 * Group the globally selected slice into deterministic per-package batches.
 * Batch priority is the minimum manifest-driven tier in the batch.
 */
export function buildBackfillPlan(
  tasks: readonly PlannedTask[],
  options: BuildBackfillPlanOptions = {},
): BackfillBatchDocument {
  const filter = packageFilter(options.apps);
  const inScope = tasks.filter(
    (task) => filter === null || filter.has(task.identity.packageName),
  );
  const selection = selectTasks(inScope, options);
  const byPackage = new Map<string, PlannedTask[]>();
  for (const task of selection.selected) {
    const group = byPackage.get(task.identity.packageName);
    if (group) group.push(task);
    else byPackage.set(task.identity.packageName, [task]);
  }

  const batches: BackfillBatch[] = [];
  for (const [packageName, group] of byPackage) {
    const ordered = orderTasks(group);
    const classifications = sortedUnique(
      ordered.map((task) => task.identity.classification),
    ) as TaskClassification[];
    batches.push({
      packageName,
      priority: Math.min(
        ...ordered.map((task) =>
          taskPriority(task, options.targetClassifications),
        ),
      ),
      taskKeys: ordered.map((task) => task.taskKey.key),
      classifications,
      blocked: 0,
      reasons: [],
    });
  }
  batches.sort(
    (left, right) =>
      left.priority - right.priority ||
      compareStrings(left.packageName, right.packageName),
  );

  const gaps = selection.gaps;
  const deferred = gaps.filter((gap) =>
    gap.reasons.some(
      (reason) =>
        reason === 'deferred:max-tasks' ||
        reason.startsWith('dependency-deferred:'),
    ),
  ).length;
  const blocked = gaps.filter((gap) => {
    const task = inScope.find((item) => item.taskKey.key === gap.taskKey);
    return (task?.unresolvedReasons.length ?? 0) > 0;
  }).length;
  const diagnostics = options.diagnostics ?? [];
  const skipped = options.skippedTargets ?? [];

  return {
    schemaVersion: 1,
    kind: BACKFILL_BATCH_KIND,
    batches,
    gaps,
    diagnostics,
    skipped,
    inventoryStatus: options.inventoryFailed ? 'failed' : 'ok',
    totals: {
      batches: batches.length,
      tasks: selection.selected.length,
      blocked,
      skipped: gaps.length,
      deferred,
    },
  };
}

function shellArg(value: string): string {
  return /^[A-Za-z0-9_./:@+-]+$/.test(value)
    ? value
    : `'${value.replaceAll("'", `'\\''`)}'`;
}

function resumeCommand(
  configPath: string,
  apps: readonly string[],
  maxTasks: number,
): string {
  const parts = [
    'bun',
    'run',
    'src/cli.ts',
    'backfill',
    '--config',
    shellArg(configPath),
    '--mode',
    'run',
    '--max-tasks',
    String(maxTasks),
  ];
  for (const app of apps) parts.push('--app', app);
  return parts.join(' ');
}

function appNeedsWork(counts: BackfillAppCounts): boolean {
  return (
    counts.discovered > 0 ||
    counts.stale > 0 ||
    counts.blocked > 0 ||
    counts.failed > 0 ||
    counts.unresolved > 0
  );
}

/**
 * Per-package operational summary over discovery plus the disposable ledger.
 *
 * Discovery runs with the ledger's accepted keys so selector-drift
 * re-verification tasks appear as fresh gaps. Accepted counts are read from
 * the ledger, never inferred from discovery: `discovered` is current work,
 * `accepted` is canonical research already recorded. `stale` means a
 * non-accepted ledger row whose task key current discovery no longer derives.
 * Counts are orthogonal operational telemetry, not a partition.
 */
export function buildBackfillReport(
  options: BuildBackfillReportOptions,
): BackfillReportDocument {
  const filter = packageFilter(options.apps);
  const inScope = (packageName: string): boolean =>
    filter === null || filter.has(packageName);

  const tasks = options.discovery.tasks.filter((task) =>
    inScope(task.identity.packageName),
  );
  const ledgerTasks = parseLedgerTasks(options.ledger).filter((record) =>
    inScope(record.identity.packageName),
  );
  const targets = parseLedgerTargets(options.ledger);

  const packageToTarget = new Map<string, string>();
  for (const target of targets) {
    packageToTarget.set(target.targetId, target.packageName);
  }
  for (const record of ledgerTasks) {
    if (!packageToTarget.has(record.identity.targetId)) {
      packageToTarget.set(
        record.identity.targetId,
        record.identity.packageName,
      );
    }
  }

  const packages = new Set<string>(filter ?? []);
  for (const task of tasks) packages.add(task.identity.packageName);
  for (const record of ledgerTasks) packages.add(record.identity.packageName);
  for (const skipped of options.discovery.skipped) {
    const packageName = packageToTarget.get(skipped.targetId);
    if (packageName !== undefined && inScope(packageName))
      packages.add(packageName);
  }

  const taskByKey = new Map(tasks.map((task) => [task.taskKey.key, task]));
  const skippedByPackage = new Map<string, number>();
  let unattributedSkipped = 0;
  for (const skipped of options.discovery.skipped) {
    const packageName = packageToTarget.get(skipped.targetId);
    if (packageName === undefined) {
      unattributedSkipped += 1;
      continue;
    }
    // A filtered report is scoped to the requested packages; skips belonging
    // to other apps are neither reported nor miscounted as unattributed.
    if (!inScope(packageName)) continue;
    packages.add(packageName);
    skippedByPackage.set(
      packageName,
      (skippedByPackage.get(packageName) ?? 0) + 1,
    );
  }

  const apps: BackfillAppReport[] = [];
  for (const packageName of [...packages].sort(compareStrings)) {
    const appTasks = tasks.filter(
      (task) => task.identity.packageName === packageName,
    );
    const appLedger = ledgerTasks.filter(
      (record) => record.identity.packageName === packageName,
    );
    const ledgerByKey = new Map(
      appLedger.map((record) => [record.taskKey, record]),
    );
    const counts: BackfillAppCounts = {
      discovered: appTasks.length,
      accepted: appLedger.filter(
        (record) => record.state === 'completed-accepted',
      ).length,
      stale: appLedger.filter(
        (record) =>
          record.state !== 'completed-accepted' &&
          !taskByKey.has(record.taskKey),
      ).length,
      blocked: appLedger.filter((record) => record.state === 'blocked').length,
      failed: appLedger.filter((record) => record.state === 'failed').length,
      unresolved: appTasks.filter((task) => task.unresolvedReasons.length > 0)
        .length,
      skipped: skippedByPackage.get(packageName) ?? 0,
    };
    const gaps: BackfillGap[] = [];
    for (const task of appTasks) {
      const record = ledgerByKey.get(task.taskKey.key);
      const state = record?.state ?? null;
      if (state === 'completed-accepted' && !isArtifactBlockedTask(task)) {
        continue;
      }
      const reasons = [...task.unresolvedReasons];
      if (state === null) reasons.push('not-scheduled');
      else reasons.push(`state:${state}`);
      if (task.identity.predecessorTaskKey !== undefined) {
        reasons.push('selector-reverification');
      }
      gaps.push({
        packageName: task.identity.packageName,
        targetId: task.identity.targetId,
        taskKey: task.taskKey.key,
        classification: task.identity.classification,
        state,
        evidenceScope: evidenceScopeForInputs(task.inputs),
        reasons: sortedUnique(reasons),
      });
    }
    for (const record of appLedger) {
      if (record.state === 'completed-accepted') continue;
      if (taskByKey.has(record.taskKey)) continue;
      gaps.push({
        packageName: record.identity.packageName,
        targetId: record.identity.targetId,
        taskKey: record.taskKey,
        classification: record.identity.classification,
        state: record.state,
        evidenceScope: record.hasArtifactEvidence
          ? 'artifact-evidence'
          : BACKFILL_DEFAULT_EVIDENCE_SCOPE,
        reasons: sortedUnique([
          'stale-task-key',
          `state:${record.state}`,
          ...record.unresolvedReasons,
        ]),
      });
    }
    gaps.sort(
      (left, right) =>
        compareStrings(left.targetId, right.targetId) ||
        compareStrings(left.taskKey, right.taskKey),
    );
    apps.push({
      packageName,
      counts,
      evidenceScope:
        appTasks.some((task) => hasArtifactEvidence(task.inputs)) ||
        appLedger.some((record) => record.hasArtifactEvidence)
          ? 'artifact-evidence'
          : BACKFILL_DEFAULT_EVIDENCE_SCOPE,
      gaps,
    });
  }

  const totals: BackfillReportTotals = {
    apps: apps.length,
    discovered: apps.reduce((total, app) => total + app.counts.discovered, 0),
    accepted: apps.reduce((total, app) => total + app.counts.accepted, 0),
    stale: apps.reduce((total, app) => total + app.counts.stale, 0),
    blocked: apps.reduce((total, app) => total + app.counts.blocked, 0),
    failed: apps.reduce((total, app) => total + app.counts.failed, 0),
    unresolved: apps.reduce((total, app) => total + app.counts.unresolved, 0),
    skipped: apps.reduce((total, app) => total + app.counts.skipped, 0),
    gaps: apps.reduce((total, app) => total + app.gaps.length, 0),
    unattributedSkipped,
  };

  const resumeApps = (
    filter === null
      ? apps
          .filter((app) => appNeedsWork(app.counts))
          .map((app) => app.packageName)
      : [...filter]
  ).sort(compareStrings);

  return {
    schemaVersion: 1,
    kind: BACKFILL_REPORT_KIND,
    apps,
    totals,
    diagnostics: options.discovery.diagnostics,
    skipped: options.discovery.skipped,
    inventoryStatus:
      inventoryFailureCodes(options.discovery).length > 0 ? 'failed' : 'ok',
    budget: {
      maxTasksPerRun: options.config.limits.maxTasksPerRun,
      maxCostUsdPerRun: options.config.limits.maxCostUsdPerRun,
      costUnknown:
        options.config.limits.maxCostUsdPerRun === null ||
        options.usage.costUnknownCount > 0,
      usage: {
        totalTokens: options.usage.totalTokens,
        requests: options.usage.requests,
        costUsd: options.usage.costUsd,
        costUnknownCount: options.usage.costUnknownCount,
      },
    },
    resume: {
      command: resumeCommand(options.configPath, resumeApps, options.maxTasks),
      apps: resumeApps,
      maxTasks: options.maxTasks,
    },
  };
}
