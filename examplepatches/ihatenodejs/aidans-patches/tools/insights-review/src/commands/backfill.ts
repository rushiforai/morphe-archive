// `backfill`: the historical-review backfill surface.
//
// One command with three modes:
//   plan   deterministic, capped batches over discovery output (no provider)
//   report per-app ledger/discovery counts, gaps, telemetry, resume command
//   run    dry-run the selected slice through the existing controller
//
// There is deliberately no provider loop here. Selection and its cap are
// computed before grouping so an early app's historical work cannot consume
// another app's current-work budget. Production OMP execution keeps the
// benchmark gate as its first check and then refuses fail-closed; the
// deterministic fake provider is always dispatched as a dry run, so a backfill
// probe can never persist synthetic accepted research into the disposable
// ledger.

import { spawnSync } from 'node:child_process';
import {
  existsSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, resolve } from 'node:path';
import {
  BACKFILL_RUN_KIND,
  buildBackfillPlan,
  buildBackfillReport,
  inventoryFailureCodes,
  isArtifactBlockedTask,
  parseLedgerTasks,
  parseLedgerValidOutputs,
} from '../backfill';
import type {
  BackfillBatch,
  BackfillBatchDocument,
  BackfillGap,
  BackfillReportDocument,
  LedgerTaskRecord,
} from '../backfill';
import {
  assertAndroidPackageName,
  assertDatasetRelativePath,
  isPlainObject,
  sha256Hex,
} from '../paths';
import { OMP_EXECUTION_BLOCKED } from '../provider/omp';
import { applyDocuments, canonicalJson } from '../publisher';
import type { ApplyChange, ApplyDocument } from '../publisher';
import { versionSlug } from '../taskkey';
import { EXIT_FAILURE, EXIT_INCOMPLETE, EXIT_OK } from '../types';
import type {
  DiscoveryResult,
  PlannedTask,
  ReviewConfig,
  ReviewProvider,
  ReviewStorage,
  RunReport,
  TaskState,
} from '../types';
import {
  acceptedTaskKeys,
  asUsage,
  buildDiscoveryRequest,
  parseOptions,
  UsageError,
} from './shared';
import type { CommandDeps, CommandOutcome, ParsedOptions } from './shared';
import { assertBenchmarkGate } from './run';

type BackfillMode = 'plan' | 'report' | 'run' | 'apply';

export interface BackfillApplySkipped {
  taskKey: string;
  path: string;
  reason: string;
}

export interface BackfillApplyApp {
  packageName: string;
  tasks: number;
  documents: number;
  result: {
    changes: ApplyChange[];
    applied: string[];
    skipped: string[];
  };
  skipped: BackfillApplySkipped[];
}

export interface BackfillApplyDocument {
  schemaVersion: 1;
  kind: 'insights-backfill-apply';
  dryRun: boolean;
  apps: BackfillApplyApp[];
  totals: {
    apps: number;
    tasks: number;
    documents: number;
    applied: number;
    skipped: number;
  };
  error: { code: string; message: string } | null;
}

export interface BackfillRunDocument {
  schemaVersion: 1;
  kind: typeof BACKFILL_RUN_KIND;
  mode: 'run';
  /** Exact package filters; an empty array means every app. */
  apps: string[];
  maxTasks: number;
  /** Work discovery derived before any acceptance filtering. */
  totalTasks: number;
  /** Tasks not selected under `--max-tasks` before the run started. */
  remainingBefore: number;
  selectedBatches: BackfillBatch[];
  /** Every task intentionally not selected, with stable reasons. */
  gaps: BackfillGap[];
  progress: {
    discovered: number;
    selected: number;
    dispatched: number;
    accepted: number;
    rejected: number;
    failed: number;
    blocked: number;
    /** Work discovery still needs after this run (including unscheduled). */
    remaining: number;
  };
  report: RunReport | null;
  execution: {
    provider: 'fake' | 'omp' | 'none';
    status: 'completed' | 'dry-run' | 'blocked' | 'empty';
    code: string | null;
    message: string | null;
  };
  diagnostics: Array<{ code: string; detail: string }>;
  skipped: Array<{ targetId: string; reason: string }>;
  inventoryStatus: 'ok' | 'failed';
}

function parseMaxTasks(raw: string): number {
  if (!/^[1-9][0-9]*$/.test(raw)) {
    throw new UsageError('--max-tasks must be a positive integer');
  }
  const value = Number(raw);
  if (!Number.isSafeInteger(value)) {
    throw new UsageError('--max-tasks must be a positive safe integer');
  }
  return value;
}

function writeArtifact(path: string, value: unknown): void {
  mkdirSync(dirname(path), { recursive: true });
  writeFileSync(path, canonicalJson(value), 'utf8');
}

/** Write the mode document to `--json` and/or `<out>/<mode>.json`. */
function writeArtifacts(
  mode: BackfillMode,
  options: ParsedOptions,
  document: unknown,
): void {
  const jsonPath = options.values.get('--json');
  if (jsonPath !== undefined) writeArtifact(jsonPath, document);
  const outDir = options.values.get('--out');
  if (outDir !== undefined)
    writeArtifact(join(outDir, `${mode}.json`), document);
}

function filterApps(
  tasks: readonly PlannedTask[],
  apps: readonly string[],
): PlannedTask[] {
  if (apps.length === 0) return [...tasks];
  const allowed = new Set(apps);
  return tasks.filter((task) => allowed.has(task.identity.packageName));
}

function ledgerStates(
  storage: Pick<ReviewStorage, 'listTasks'>,
): Map<string, TaskState> {
  return new Map(
    storage.listTasks('all').map((task) => [task.taskKey, task.state]),
  );
}

/**
 * The manifest's explicit target classification is the only priority source.
 * A missing/unreadable manifest is reported by discovery; this map simply
 * stays empty and never guesses a "current" target.
 */
function readTargetClassifications(manifestPath: string): Map<string, string> {
  try {
    const parsed: unknown = JSON.parse(readFileSync(manifestPath, 'utf8'));
    if (
      !isPlainObject(parsed) ||
      parsed.kind !== 'insights-backfill-manifest' ||
      parsed.manifestVersion !== 1 ||
      !Array.isArray(parsed.targets)
    ) {
      return new Map();
    }
    const classifications = new Map<string, string>();
    for (const row of parsed.targets) {
      if (!isPlainObject(row)) continue;
      if (
        typeof row.id === 'string' &&
        typeof row.classification === 'string'
      ) {
        classifications.set(row.id, row.classification);
      }
    }
    return classifications;
  } catch {
    return new Map();
  }
}

async function executePlan(
  options: ParsedOptions,
  deps: CommandDeps,
  config: ReviewConfig,
  apps: string[],
  maxTasks: number,
): Promise<CommandOutcome> {
  const storage = await deps.createStorage(config.storagePath);
  try {
    storage.migrate();
    const accepted = acceptedTaskKeys(storage);
    const discovered = await deps.discover(
      buildDiscoveryRequest(config, {
        knownAcceptedKeys: accepted,
        acceptedModels: storage.getAcceptedModels(),
        nowMs: deps.nowMs(),
      }),
    );
    const failures = inventoryFailureCodes(discovered);
    const document = buildBackfillPlan(filterApps(discovered.tasks, apps), {
      acceptedKeys: accepted,
      ledgerStates: ledgerStates(storage),
      targetClassifications: readTargetClassifications(config.manifestPath),
      apps,
      maxTasks,
      diagnostics: discovered.diagnostics,
      skippedTargets: discovered.skipped,
      inventoryFailed: failures.length > 0,
    });
    writeArtifacts('plan', options, document);
    return {
      result: document,
      exitCode: failures.length > 0 ? EXIT_FAILURE : EXIT_OK,
    };
  } finally {
    storage.close();
  }
}

async function executeReport(
  options: ParsedOptions,
  deps: CommandDeps,
  config: ReviewConfig,
  apps: string[],
  maxTasks: number,
  configPath: string,
): Promise<CommandOutcome> {
  const storage = await deps.createStorage(config.storagePath);
  try {
    storage.migrate();
    const accepted = acceptedTaskKeys(storage);
    // Accepted keys are passed so discovery emits selector-drift
    // re-verification tasks as fresh gaps instead of treating them as done.
    const discovered = await deps.discover(
      buildDiscoveryRequest(config, {
        knownAcceptedKeys: accepted,
        acceptedModels: storage.getAcceptedModels(),
        nowMs: deps.nowMs(),
      }),
    );
    const summary = storage.summary();
    const document: BackfillReportDocument = buildBackfillReport({
      discovery: discovered,
      ledger: storage.exportLedger(),
      usage: summary.usage,
      config,
      apps,
      maxTasks,
      configPath,
    });
    writeArtifacts('report', options, document);
    return {
      result: document,
      exitCode: document.inventoryStatus === 'failed' ? EXIT_FAILURE : EXIT_OK,
    };
  } finally {
    storage.close();
  }
}

function emptyRunDocument(
  tasks: number,
  selected: PlannedTask[],
  plan: BackfillBatchDocument,
  discovered: DiscoveryResult,
  apps: string[],
  maxTasks: number,
  execution: BackfillRunDocument['execution'],
): BackfillRunDocument {
  return {
    schemaVersion: 1,
    kind: BACKFILL_RUN_KIND,
    mode: 'run',
    apps,
    maxTasks,
    totalTasks: tasks,
    remainingBefore: tasks - selected.length,
    selectedBatches: plan.batches,
    gaps: plan.gaps,
    progress: {
      discovered: tasks,
      selected: selected.length,
      dispatched: 0,
      accepted: 0,
      rejected: 0,
      failed: 0,
      blocked: 0,
      remaining: tasks,
    },
    report: null,
    execution,
    diagnostics: discovered.diagnostics,
    skipped: discovered.skipped,
    inventoryStatus:
      inventoryFailureCodes(discovered).length > 0 ? 'failed' : 'ok',
  };
}

async function executeRun(
  options: ParsedOptions,
  deps: CommandDeps,
  config: ReviewConfig,
  apps: string[],
  maxTasks: number,
): Promise<CommandOutcome> {
  const storage = await deps.createStorage(config.storagePath);
  let provider: ReviewProvider | null = null;
  try {
    storage.migrate();
    const accepted = acceptedTaskKeys(storage);
    const request = buildDiscoveryRequest(config, {
      knownAcceptedKeys: accepted,
      acceptedModels: storage.getAcceptedModels(),
      nowMs: deps.nowMs(),
    });
    // Real OMP execution is fail-closed, but the benchmark gate is checked
    // first: a production bulk path must never bypass the approved gate on its
    // way to the refusal. The fake provider is a dry-run probe and is exempt.
    if (config.provider.kind === 'omp') {
      await assertBenchmarkGate(config, request);
    }
    const discovered = await deps.discover(request);
    const inventoryFailures = inventoryFailureCodes(discovered);
    const acceptedSet = new Set(accepted);
    const tasks = filterApps(discovered.tasks, apps).filter(
      (task) =>
        !acceptedSet.has(task.taskKey.key) || isArtifactBlockedTask(task),
    );
    const targetClassifications = readTargetClassifications(
      config.manifestPath,
    );
    const plan = buildBackfillPlan(tasks, {
      acceptedKeys: accepted,
      ledgerStates: ledgerStates(storage),
      targetClassifications,
      apps,
      maxTasks,
      diagnostics: discovered.diagnostics,
      skippedTargets: discovered.skipped,
      inventoryFailed: inventoryFailures.length > 0,
    });
    const byKey = new Map(tasks.map((task) => [task.taskKey.key, task]));
    const selectedTasks = plan.batches
      .flatMap((batch) => batch.taskKeys)
      .map((key) => byKey.get(key))
      .filter((task): task is PlannedTask => task !== undefined);

    if (inventoryFailures.length > 0) {
      const document = emptyRunDocument(
        tasks.length,
        selectedTasks,
        plan,
        discovered,
        apps,
        maxTasks,
        {
          provider: 'none',
          status: 'empty',
          code: 'DISCOVERY_FAILED',
          message: inventoryFailures.join('; '),
        },
      );
      writeArtifacts('run', options, document);
      return { result: document, exitCode: EXIT_FAILURE };
    }

    // Real execution was gated before discovery; the refusal below is the
    // fail-closed production outcome once the gate is satisfied.
    if (selectedTasks.length === 0) {
      const document = emptyRunDocument(
        tasks.length,
        selectedTasks,
        plan,
        discovered,
        apps,
        maxTasks,
        {
          provider: 'none',
          status: 'empty',
          code: null,
          message: null,
        },
      );
      writeArtifacts('run', options, document);
      return {
        result: document,
        exitCode: tasks.length > 0 ? EXIT_INCOMPLETE : EXIT_OK,
      };
    }

    // Production execution is fail-closed today. Record the exact refusal and
    // leave the selected work untouched; never start a provider or invent
    // evidence to simulate a completed backfill.
    if (config.provider.kind === 'omp') {
      const document = emptyRunDocument(
        tasks.length,
        selectedTasks,
        plan,
        discovered,
        apps,
        maxTasks,
        {
          provider: 'omp',
          status: 'blocked',
          code: 'OMP_EXECUTION_BLOCKED',
          message: OMP_EXECUTION_BLOCKED,
        },
      );
      writeArtifacts('run', options, document);
      return { result: document, exitCode: EXIT_INCOMPLETE };
    }

    // The fake provider is a scheduling probe, not research. Dry-run dispatch
    // never calls the provider, never begins a run, and never writes accepted
    // task state; a synthetic acceptance would make discovery skip real work.
    provider = await deps.createFakeProvider();
    const report = await deps.runController({
      config,
      storage,
      tasks: selectedTasks,
      provider,
      buildPacket: deps.buildPacket,
      validateOutput: deps.validateOutput,
      dryRun: true,
    });
    const remaining = Math.max(0, tasks.length - report.accepted);
    const document: BackfillRunDocument = {
      schemaVersion: 1,
      kind: BACKFILL_RUN_KIND,
      mode: 'run',
      apps,
      maxTasks,
      totalTasks: tasks.length,
      remainingBefore: tasks.length - selectedTasks.length,
      selectedBatches: plan.batches,
      gaps: plan.gaps,
      progress: {
        discovered: tasks.length,
        selected: selectedTasks.length,
        dispatched: report.dispatched,
        accepted: report.accepted,
        rejected: report.rejected,
        failed: report.failed,
        blocked: report.blocked,
        remaining,
      },
      report,
      execution: {
        provider: 'fake',
        status: 'dry-run',
        code: null,
        message: null,
      },
      diagnostics: discovered.diagnostics,
      skipped: discovered.skipped,
      inventoryStatus: 'ok',
    };
    writeArtifacts('run', options, document);
    return {
      result: document,
      exitCode:
        remaining > 0 || report.blocked > 0 || report.failed > 0
          ? EXIT_INCOMPLETE
          : EXIT_OK,
    };
  } finally {
    try {
      if (provider) await provider.dispose();
    } finally {
      storage.close();
    }
  }
}

interface MappedProposal {
  path: string;
  document: unknown;
}

function compareStrings(left: string, right: string): number {
  return left < right ? -1 : left > right ? 1 : 0;
}

/** Dataset-relative proposal path; never an absolute or operator-supplied path. */
function proposalPath(
  packageName: string,
  version: string,
  documentKind: string,
): string {
  switch (documentKind) {
    case 'observations':
      return `apps/${packageName}/${versionSlug(version)}/observations.json`;
    case 'coverage-candidate':
      return `apps/${packageName}/coverage-candidates.json`;
    case 'coverage':
      return `apps/${packageName}/coverage.json`;
    default:
      throw new Error(`unsupported document kind: ${documentKind}`);
  }
}

class ApplyRefusal extends Error {
  constructor(
    readonly code: 'stale-base' | 'apply-failed' | 'invalid-document',
    message: string,
  ) {
    super(message);
  }
}

const VALIDATOR_SCRIPT = 'scripts/insights/validate-document.ts';

interface ValidatorOutputLine {
  path?: unknown;
  ok?: unknown;
  error?: unknown;
}

/**
 * Default apply-time validator: stage canonical documents in a throwaway tree,
 * run the repository validator script with a fixed argv (no shell), and map
 * per-document failures back to dataset-relative reasons. The dataset itself is
 * never opened for writing, and staged paths never reach the result.
 */
function validateDocumentsWithEngine(
  datasetRoot: string,
  documents: Array<{ path: string; document: unknown }>,
): { ok: boolean; reasons: string[] } {
  if (documents.length === 0) return { ok: true, reasons: [] };
  const script = join(dirname(resolve(datasetRoot)), VALIDATOR_SCRIPT);
  if (!existsSync(script)) {
    return {
      ok: false,
      reasons: [`document validation engine unavailable: ${VALIDATOR_SCRIPT}`],
    };
  }

  const stage = mkdtempSync(join(tmpdir(), 'insights-document-validation-'));
  try {
    const relativePaths: string[] = [];
    for (const document of documents) {
      assertDatasetRelativePath(document.path);
      const staged = join(stage, document.path);
      mkdirSync(dirname(staged), { recursive: true });
      writeFileSync(staged, canonicalJson(document.document), {
        encoding: 'utf8',
        mode: 0o600,
      });
      relativePaths.push(document.path);
    }

    const result = spawnSync('bun', [script, ...relativePaths], {
      cwd: stage,
      encoding: 'utf8',
      shell: false,
    });
    if (result.error !== undefined) {
      return {
        ok: false,
        reasons: [
          `document validation engine unavailable: ${result.error.message}`,
        ],
      };
    }

    const reasons: string[] = [];
    for (const line of (result.stdout ?? '').split('\n')) {
      if (line.trim() === '') continue;
      let entry: ValidatorOutputLine;
      try {
        entry = JSON.parse(line) as ValidatorOutputLine;
      } catch {
        reasons.push('document validator produced malformed output');
        continue;
      }
      if (entry.ok === false) {
        const path = typeof entry.path === 'string' ? entry.path : '<document>';
        const detail =
          typeof entry.error === 'string' ? entry.error : 'invalid document';
        reasons.push(`${path}: ${detail}`);
      }
    }
    if (result.status === 0) return { ok: true, reasons: [] };
    if (reasons.length === 0) {
      const diagnostics = (result.stderr ?? '')
        .trim()
        .split(stage)
        .join('<staged>');
      reasons.push(
        diagnostics !== ''
          ? diagnostics
          : `document validation failed (exit ${result.status ?? 'signal'})`,
      );
    }
    return { ok: false, reasons };
  } finally {
    rmSync(stage, { recursive: true, force: true });
  }
}

interface DatasetFingerprint {
  sha256: string;
  bytes: number;
}

function readDatasetFingerprint(
  datasetPath: string,
  path: string,
): DatasetFingerprint | null {
  const absolute = join(datasetPath, path);
  let stat;
  try {
    stat = lstatSync(absolute);
  } catch (error) {
    if ((error as NodeJS.ErrnoException).code === 'ENOENT') return null;
    throw error;
  }
  if (stat.isSymbolicLink() || !stat.isFile()) {
    throw new ApplyRefusal(
      'apply-failed',
      `expected a regular dataset file: ${path}`,
    );
  }
  const bytes = readFileSync(absolute);
  return { sha256: sha256Hex(bytes), bytes: bytes.byteLength };
}

function datasetRelativeInputPath(path: string): string {
  return path.startsWith('insights/') ? path.slice('insights/'.length) : path;
}

/**
 * The base a task was reviewed against. Observations contribute
 * `prior-accepted` inputs; package coverage documents contribute identity-only
 * `prior-document` inputs. Worktree inputs win over revision-pinned duplicates.
 */
function reviewedBaseFor(task: LedgerTaskRecord, path: string): string | null {
  const matches = task.inputs.filter(
    (input) =>
      (input.kind === 'prior-accepted' || input.kind === 'prior-document') &&
      datasetRelativeInputPath(input.path) === path,
  );
  if (matches.length === 0) return null;
  const worktree = matches.find((input) => input.revision === null);
  if (worktree !== undefined) return worktree.sha256;
  const ordered = [...matches].sort((left, right) =>
    compareStrings(left.revision ?? '', right.revision ?? ''),
  );
  return ordered[0]!.sha256;
}

function sanitizeApplyError(error: unknown, datasetPath: string): string {
  const message = error instanceof Error ? error.message : String(error);
  const absolute = resolve(datasetPath);
  return message
    .split(absolute)
    .join('<dataset>')
    .split(dirname(absolute))
    .join('<dataset-parent>');
}

type ApplyPathState = 'changed' | 'unchanged' | 'stale-create' | 'stale-base';

interface ApplyPathPlan {
  path: string;
  document: unknown;
  canonical: string;
  reviewedBase: string | null;
  todayBytes: number;
  nextSha256: string;
  nextBytes: number;
  state: ApplyPathState;
}

type TaskSelection =
  'unresolved' | 'empty' | 'unchanged' | 'selected' | 'capped';

interface TaskApplyPlan {
  task: LedgerTaskRecord;
  proposalPaths: string[];
  paths: ApplyPathPlan[];
  skippedPaths: Array<{ path: string; reason: string }>;
  selection: TaskSelection;
}

/**
 * Apply accepted, valid, resolved ledger deltas. Bases come from each task's
 * reviewed `prior-accepted` input, never today's bytes; `--max-tasks` counts
 * only outstanding changed tasks, and already-equal documents are reported as
 * unchanged without consuming a slot or being rewritten.
 */
async function executeApply(
  options: ParsedOptions,
  deps: CommandDeps,
  config: ReviewConfig,
  apps: string[],
  maxTasks: number,
): Promise<CommandOutcome> {
  const storage = await deps.createStorage(config.storagePath);
  try {
    storage.migrate();
    const ledger = storage.exportLedger();
    const outputs = parseLedgerValidOutputs(ledger);
    const allowedApps = new Set(apps);
    const eligible = parseLedgerTasks(ledger)
      .filter(
        (task) =>
          task.state === 'completed-accepted' && outputs.has(task.taskKey),
      )
      .filter(
        (task) =>
          apps.length === 0 || allowedApps.has(task.identity.packageName),
      )
      .sort(
        (left, right) =>
          compareStrings(
            left.identity.packageName,
            right.identity.packageName,
          ) || compareStrings(left.taskKey, right.taskKey),
      );

    const taskPlans: TaskApplyPlan[] = [];
    let outstandingSlots = 0;
    for (const task of eligible) {
      const output = outputs.get(task.taskKey)!;
      const exactPackage = assertAndroidPackageName(
        task.identity.packageName,
        'ledger package name',
      );
      const proposals: MappedProposal[] = output.proposals.map((proposal) => ({
        path: proposalPath(
          exactPackage,
          task.identity.version,
          proposal.documentKind,
        ),
        document: proposal.document,
      }));
      const proposalPaths = proposals.map((proposal) => proposal.path);

      if (task.unresolvedReasons.length > 0) {
        taskPlans.push({
          task,
          proposalPaths,
          paths: [],
          skippedPaths: [],
          selection: 'unresolved',
        });
        continue;
      }

      const paths: ApplyPathPlan[] = [];
      const skippedPaths: Array<{ path: string; reason: string }> = [];
      for (const proposal of proposals) {
        if (!config.apply.allowedPaths.includes(proposal.path)) {
          skippedPaths.push({
            path: proposal.path,
            reason: 'path-not-allowlisted',
          });
          continue;
        }
        const today = readDatasetFingerprint(config.datasetPath, proposal.path);
        const canonical = canonicalJson(proposal.document);
        const nextSha256 = sha256Hex(canonical);
        const nextBytes = Buffer.byteLength(canonical, 'utf8');
        const reviewedBase = reviewedBaseFor(task, proposal.path);
        let state: ApplyPathState;
        if (today?.sha256 === nextSha256) {
          state = 'unchanged';
        } else if (reviewedBase === null) {
          state = today === null ? 'changed' : 'stale-create';
        } else {
          state = today?.sha256 === reviewedBase ? 'changed' : 'stale-base';
        }
        paths.push({
          path: proposal.path,
          document: proposal.document,
          canonical,
          reviewedBase,
          todayBytes: today?.bytes ?? 0,
          nextSha256,
          nextBytes,
          state,
        });
      }

      const outstanding = paths.some((path) => path.state !== 'unchanged');
      let selection: TaskSelection;
      if (paths.length === 0) {
        selection = 'empty';
      } else if (!outstanding) {
        selection = 'unchanged';
      } else if (outstandingSlots < maxTasks) {
        selection = 'selected';
        outstandingSlots += 1;
      } else {
        selection = 'capped';
      }
      taskPlans.push({
        task,
        proposalPaths,
        paths,
        skippedPaths,
        selection,
      });
    }

    const byApp = new Map<string, TaskApplyPlan[]>();
    for (const plan of taskPlans) {
      const group = byApp.get(plan.task.identity.packageName);
      if (group) group.push(plan);
      else byApp.set(plan.task.identity.packageName, [plan]);
    }

    const dryRun = options.flags.has('--dry-run');
    const appliedApps: BackfillApplyApp[] = [];
    let error: BackfillApplyDocument['error'] = null;
    for (const packageName of [...byApp.keys()].sort(compareStrings)) {
      const plans = byApp.get(packageName)!;
      const skipped: BackfillApplySkipped[] = [];
      try {
        for (const plan of plans) {
          const taskKey = plan.task.taskKey;
          for (const skip of plan.skippedPaths) {
            skipped.push({ taskKey, path: skip.path, reason: skip.reason });
          }
          if (plan.selection === 'unresolved') {
            const reason = plan.task.unresolvedReasons.join('; ');
            for (const path of plan.proposalPaths.length > 0
              ? plan.proposalPaths
              : ['']) {
              skipped.push({ taskKey, path, reason });
            }
          }
          if (plan.selection === 'capped') {
            for (const pathPlan of plan.paths) {
              skipped.push({
                taskKey,
                path: pathPlan.path,
                reason: 'max-tasks',
              });
            }
          }
        }

        const byPath = new Map<
          string,
          { document: unknown; canonical: string; paths: ApplyPathPlan[] }
        >();
        for (const plan of plans) {
          if (plan.selection !== 'selected' && plan.selection !== 'unchanged') {
            continue;
          }
          for (const pathPlan of plan.paths) {
            const existing = byPath.get(pathPlan.path);
            if (existing === undefined) {
              byPath.set(pathPlan.path, {
                document: pathPlan.document,
                canonical: pathPlan.canonical,
                paths: [pathPlan],
              });
              continue;
            }
            if (pathPlan.canonical !== existing.canonical) {
              throw new ApplyRefusal(
                'apply-failed',
                `conflicting documents for path: ${pathPlan.path}`,
              );
            }
            existing.paths.push(pathPlan);
          }
        }

        const changedDocuments: ApplyDocument[] = [];
        const unchangedChanges: ApplyChange[] = [];
        const unchangedPaths: string[] = [];
        for (const path of [...byPath.keys()].sort(compareStrings)) {
          const entry = byPath.get(path)!;
          const stale = entry.paths.find(
            (pathPlan) =>
              pathPlan.state === 'stale-create' ||
              pathPlan.state === 'stale-base',
          );
          if (stale !== undefined) {
            throw new ApplyRefusal(
              'stale-base',
              stale.state === 'stale-create'
                ? `stale create: ${path}`
                : `stale base: ${path}`,
            );
          }
          const changed = entry.paths.find(
            (pathPlan) => pathPlan.state === 'changed',
          );
          if (changed === undefined) {
            const first = entry.paths[0]!;
            unchangedChanges.push({
              path,
              status: 'unchanged',
              baseSha256: first.reviewedBase,
              nextSha256: first.nextSha256,
              previousBytes: first.todayBytes,
              nextBytes: first.nextBytes,
            });
            unchangedPaths.push(path);
            continue;
          }
          const reviewedBases = new Set(
            entry.paths.map((pathPlan) => pathPlan.reviewedBase ?? ''),
          );
          if (reviewedBases.size > 1) {
            throw new ApplyRefusal(
              'apply-failed',
              `conflicting reviewed bases for path: ${path}`,
            );
          }
          changedDocuments.push({
            path,
            baseSha256: changed.reviewedBase,
            document: changed.document,
          });
        }

        if (changedDocuments.length > 0) {
          const validator =
            deps.validateDocuments ?? validateDocumentsWithEngine;
          const validation = validator(
            config.datasetPath,
            changedDocuments.map((document) => ({
              path: document.path,
              document: document.document,
            })),
          );
          if (!validation.ok) {
            const reasons =
              validation.reasons.length > 0
                ? validation.reasons
                : ['document validation failed'];
            throw new ApplyRefusal(
              'invalid-document',
              `invalid documents for ${packageName}: ${reasons.join('; ')}`,
            );
          }
        }

        const outcome =
          changedDocuments.length > 0
            ? applyDocuments({
                datasetPath: config.datasetPath,
                documents: changedDocuments,
                allowedPaths: config.apply.allowedPaths,
                dryRun,
              })
            : null;
        const changes = [...(outcome?.changes ?? []), ...unchangedChanges].sort(
          (left, right) => compareStrings(left.path, right.path),
        );
        const applied = outcome?.applied ?? [];
        const unchangedSet = new Set(unchangedPaths);
        const resultSkipped = sortedUniqueStrings([
          ...(outcome?.skipped ?? []),
          ...unchangedPaths,
        ]);
        skipped.sort(
          (left, right) =>
            compareStrings(left.taskKey, right.taskKey) ||
            compareStrings(left.path, right.path) ||
            compareStrings(left.reason, right.reason),
        );
        const dedupedSkipped: BackfillApplySkipped[] = [];
        const seenSkip = new Set<string>();
        for (const skip of skipped) {
          const key = `${skip.taskKey}\u0000${skip.path}\u0000${skip.reason}`;
          if (seenSkip.has(key)) continue;
          seenSkip.add(key);
          dedupedSkipped.push(skip);
        }
        appliedApps.push({
          packageName,
          tasks: plans.length,
          documents: changedDocuments.length + unchangedSet.size,
          result: {
            changes,
            applied,
            skipped: resultSkipped,
          },
          skipped: dedupedSkipped,
        });
      } catch (caught) {
        const message = sanitizeApplyError(caught, config.datasetPath);
        error = {
          code:
            caught instanceof ApplyRefusal
              ? caught.code
              : message.includes('base fingerprint')
                ? 'stale-base'
                : 'apply-failed',
          message,
        };
        break;
      }
    }

    if (error === null) {
      const present = new Set(appliedApps.map((app) => app.packageName));
      for (const packageName of apps) {
        if (present.has(packageName) || byApp.has(packageName)) continue;
        appliedApps.push({
          packageName,
          tasks: 0,
          documents: 0,
          result: { changes: [], applied: [], skipped: [] },
          skipped: [],
        });
      }
      appliedApps.sort((left, right) =>
        compareStrings(left.packageName, right.packageName),
      );
    }

    const totals: BackfillApplyDocument['totals'] = {
      apps: appliedApps.length,
      tasks: appliedApps.reduce((total, app) => total + app.tasks, 0),
      documents: appliedApps.reduce((total, app) => total + app.documents, 0),
      applied: appliedApps.reduce(
        (total, app) => total + app.result.applied.length,
        0,
      ),
      skipped: appliedApps.reduce(
        (total, app) => total + app.skipped.length,
        0,
      ),
    };
    const document: BackfillApplyDocument = {
      schemaVersion: 1,
      kind: 'insights-backfill-apply',
      dryRun,
      apps: appliedApps,
      totals,
      error,
    };
    writeArtifacts('apply', options, document);

    const incomplete =
      appliedApps.some((app) => app.documents === 0) || totals.skipped > 0;
    return {
      result: document,
      exitCode: error ? EXIT_FAILURE : incomplete ? EXIT_INCOMPLETE : EXIT_OK,
    };
  } finally {
    storage.close();
  }
}

function sortedUniqueStrings(values: readonly string[]): string[] {
  return [...new Set(values)].sort(compareStrings);
}

export async function backfillCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {
    values: ['--mode', '--max-tasks', '--out', '--json'],
    lists: ['--app'],
    flags: ['--dry-run'],
  });
  const mode = options.values.get('--mode');
  if (
    mode !== 'plan' &&
    mode !== 'report' &&
    mode !== 'run' &&
    mode !== 'apply'
  ) {
    throw new UsageError('--mode must be one of plan, report, run, apply');
  }
  if (mode !== 'apply' && options.flags.has('--dry-run')) {
    throw new UsageError('--dry-run is only supported with --mode apply');
  }
  const apps = [...new Set(options.lists.get('--app') ?? [])].sort();
  for (const app of apps) asUsage(() => assertAndroidPackageName(app, '--app'));
  const configPath =
    options.values.get('--config') ?? 'insights-review.config.json';
  const config = deps.loadConfig(configPath);
  const maxTasksRaw = options.values.get('--max-tasks');
  const maxTasks =
    maxTasksRaw === undefined
      ? config.limits.maxTasksPerRun
      : parseMaxTasks(maxTasksRaw);

  switch (mode) {
    case 'plan':
      return executePlan(options, deps, config, apps, maxTasks);
    case 'report':
      return executeReport(options, deps, config, apps, maxTasks, configPath);
    case 'run':
      return executeRun(options, deps, config, apps, maxTasks);
    case 'apply':
      return executeApply(options, deps, config, apps, maxTasks);
  }
}
