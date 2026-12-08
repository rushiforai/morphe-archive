// Bounded OMP provider adapter (plan 08).
//
// Parent side: every job runs in a separate Bun worker process so a crash,
// runaway loop, or provider SDK failure cannot take down the controller. The
// worker receives one JSON job file, is restricted to the five narrow evidence
// tools, and writes one JSON result file. Wall-clock limits are enforced here
// by killing the process; the worker also receives an absolute SDK deadline.
//
// Process separation is not a security sandbox. `cwd`, a five-name SDK tool
// list, and `restrictToolNames` reduce what the SDK offers the model, but the
// child still has the operator's filesystem and network access and reads
// operator auth state to call a provider. Real execution therefore fails
// closed until an OS-level least-privilege boundary (plan 17) is implemented
// and verified. The exported production provider has no caller-controlled
// worker path and no test seam: production dispatch consults
// {@link ompExecutionBlocker} before touching the filesystem, and the worker
// re-checks the same gate before importing a session. Parent-side process
// interpretation is a pure function ({@link interpretWorkerTermination}) so
// the timeout/lost-result paths can be unit-tested without spawning anything.
//
// Attended benchmark execution is also blocked: session startup may discover
// unselected providers, including network and OAuth activity not authorized by
// the operator. A sandbox indication does not constrain that discovery.
//
// The SDK is imported dynamically only when an option object or worker
// session is actually constructed, so importing this module (for tests or
// fake-provider runs) never loads the coding agent.

import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs';
import { join, resolve } from 'node:path';
import type { SandboxProbeReport } from '../sandbox-probe';
import type {
  CreateAgentSessionOptions,
  CustomTool,
} from '@oh-my-pi/pi-coding-agent';
import type {
  ModelSelector,
  ProviderJobRequest,
  ProviderJobResult,
  ProviderJobStatus,
  ResolvedModel,
  ReviewConfig,
  ReviewProvider,
  UsageRecord,
} from '../types';

/**
 * Why real OMP execution is refused. Kept as one exported string so operators
 * and tests see the exact missing boundary rather than a generic failure.
 */
export const OMP_EXECUTION_BLOCKED =
  'real OMP execution is disabled: no verified OS-level least-privilege boundary exists and the SDK has no ' +
  'pre-request output-token ceiling. The worker cwd, stripped environment, and SDK tool allowlist are capability ' +
  'reductions, not a sandbox; the child process still has the operator filesystem and network access and the SDK ' +
  'reads operator auth state. Implement and verify a process sandbox (plan 17) and an enforceable per-request ' +
  'output cap before enabling provider runs.';

/**
 * Returned by every production dispatch until the execution boundary exists.
 * Deliberately unconditional: no environment variable, config field, or
 * caller-supplied option may turn real provider execution on early. Every
 * worker job without the parent's attended `sandbox-exec` indication consults
 * this too, so pointing a harness at `omp-worker.ts` does not by itself reach
 * a provider.
 */
export function ompExecutionBlocker(): string | null {
  return OMP_EXECUTION_BLOCKED;
}

/** Shared per-session provider-request budget for the SDK dispatch seam. */
export interface RequestBudget {
  used: number;
}

const OMP_REQUEST_LIMIT_EXCEEDED = 'provider request limit exceeded';
const MAX_DIAGNOSTIC_CHARS = 300;

/**
 * Removes credential-shaped text from anything the adapter exposes in a result
 * or error field, and bounds its length. Provider/SDK exceptions can embed
 * headers, auth fragments, or request bodies; the controller persists error
 * strings, so no raw exception text may pass through unredacted. Exported for
 * the worker and the process-boundary tests.
 */
export function redactDiagnostic(
  value: unknown,
  maxChars = MAX_DIAGNOSTIC_CHARS,
): string | null {
  if (typeof value !== 'string' || value.length === 0) return null;
  const text = value
    .replace(
      /\b(?:sk|rk|pk|ghp|gho|ghs|ghu|xox[abp])[-_][A-Za-z0-9_-]{8,}/gi,
      '[redacted]',
    )
    .replace(/\bBearer\s+[A-Za-z0-9._~+/=-]{8,}/gi, 'Bearer [redacted]')
    .replace(
      /(["']?(?:api[_-]?key|access[_-]?token|refresh[_-]?token|token|secret|password|authorization)["']?\s*[:=]\s*)("[^"]*"|'[^']*'|\S+)/gi,
      '$1[redacted]',
    )
    .replace(/\/\/[^/\s:@]+:[^/\s@]+@/g, '//[redacted]@');
  return text.length > maxChars
    ? `${text.slice(0, maxChars)}[truncated]`
    : text;
}

/**
 * The only tool names a worker may use. This is an SDK tool-list restriction,
 * not an OS sandbox: it constrains what the model can invoke, not what the
 * process can reach. Nothing else (shell, write, task/subagents, browser, MCP)
 * is admitted, and `restrictToolNames` keeps the restricted SDK branch.
 */
export const OMP_EVIDENCE_TOOL_NAMES = [
  'read_evidence',
  'search_evidence',
  'lookup_implementation',
  'request_evidence',
  'submit_findings',
] as const;

/** The subset of Bun's subprocess handle this adapter uses (survives tracing). */
interface SpawnedWorker {
  readonly exitCode: number | null;
  readonly exited: Promise<number>;
  kill(signal?: number | NodeJS.Signals): void;
}

function costUnknownUsage(requests: number, outputTokens = 0): UsageRecord {
  return {
    requests,
    inputTokens: 0,
    outputTokens,
    cacheReadTokens: 0,
    cacheWriteTokens: 0,
    reasoningTokens: 0,
    totalTokens: outputTokens,
    toolCalls: 0,
    costUsd: null,
    costUnknown: true,
    completeness: 'lower-bound',
  };
}

const USAGE_LOWER_BOUND_NOTE =
  'usage counters are a lower bound, not a measured total';

/**
 * A worker that ran but did not produce trustworthy usage is charged one
 * request as a conservative lower bound: it may have reached the provider
 * before failing, and undercounting would understate the budget. The counter
 * is not a measured total, so callers that know the process outcome was lost
 * append {@link USAGE_LOWER_BOUND_NOTE} to the diagnostic instead of implying
 * an exact count.
 */
function failedResult(
  error: string,
  requests = 0,
  usageLowerBound = false,
): ProviderJobResult {
  return {
    status: 'failed',
    terminal: false,
    rawOutput: null,
    usage: costUnknownUsage(requests),
    resolvedModel: null,
    error: usageLowerBound ? `${error}; ${USAGE_LOWER_BOUND_NOTE}` : error,
  };
}

/**
 * Builds the exact createAgentSession option object used by the worker.
 *
 * Async only because the pinned SDK must be imported lazily (a static import
 * would load the coding agent whenever this module is imported), and the
 * in-memory session manager is an SDK object. Otherwise it performs no I/O,
 * mutates no shared state, and is deterministic for a given request, config,
 * selector, tool list, and clock reading. Exported so tests can assert the
 * pinned option names and restricted values directly.
 *
 * `spawns: ''` is the pinned SDK's "disabled" spawn policy (an empty allowed
 * agent list); it is a valid value and therefore does not throw. There is no
 * `task` tool in `toolNames`, so subagent recursion is impossible even if the
 * policy were misread.
 *
 * These options restrict the SDK session, not the OS process. `cwd` is a
 * default working directory, not a jail; `restrictToolNames` limits the model's
 * tool surface but does not remove ambient filesystem, environment, or network
 * capability from the worker process.
 *
 * When `budget` is supplied, the returned options also install the SDK's
 * pre-dispatch hook: every main-loop request (retries included) must target the
 * exact model identity the configured selector names, consumes one unit, and is
 * refused once the attempt limit is reached. This is a real cap, unlike the
 * post-hoc output-token check.
 *
 * The returned settings are the operator's effective settings with automatic
 * compaction, auto-learn and context promotion disabled, prewalk and
 * auto-parallel classification off, and judge/Spotlight calls restricted to
 * the session provider. Those settings can issue provider requests outside the
 * main-loop dispatch hook; the restrictions are an in-memory overlay.
 */
export async function buildSessionOptions(
  request: ProviderJobRequest,
  config: ReviewConfig,
  selector: ModelSelector,
  customTools: CustomTool[] = [],
  budget?: RequestBudget,
): Promise<CreateAgentSessionOptions> {
  // A static import is forbidden here: importing this module (for tests or
  // fake-provider runs) must not load the pinned SDK. The module is a literal
  // pinned dependency, so the dynamic import is the deliberate boundary.
  const { SessionManager, Settings, getAgentDir } =
    await import('@oh-my-pi/pi-coding-agent');
  // Automatic compaction can send provider requests on a side transport that
  // is not covered by `assertDispatchModel`, potentially with a different
  // model. The worker has no need for compaction (one bounded job dir), so an
  // operator-settings overlay disables it through the SDK's own switch. The
  // overlay preserves the rest of the operator's effective settings.
  const baseSettings = await Settings.init({
    cwd: process.cwd(),
    agentDir: getAgentDir(),
  });
  const settings = baseSettings.overlay({
    'compaction.enabled': false,
    // Auto-learn can nudge the model into extra provider turns after a stop.
    'autolearn.enabled': false,
    // Promotion can switch models on overflow; `disableModelFallback` already
    // guards it, and the explicit switch keeps the option stack consistent.
    'contextPromotion.enabled': false,
    // Judge and Spotlight calls use separate SDK transports that bypass the
    // main-loop dispatch hook. Restrict both to the session's own provider so
    // an auxiliary request cannot reach an unauthorized provider configuration;
    // Mistral auxiliary requests still inherit the validated provider controls.
    'models.noJudge': true,
    'models.noSpotlight': true,
    // Prewalk and auto-parallel classifiers also judge in the background; the
    // worker has no need for delegated planning inside one bounded review.
    'prewalk.enabled': false,
    'prewalk.auto': 'off',
    'task.autoParallel': 'off',
  });
  // A non-finite or negative limit admits no request rather than an unbounded
  // number. The caller validates the same value before creating a session.
  const maxRequests = Number.isFinite(request.limits.maxRequests)
    ? Math.max(0, Math.floor(request.limits.maxRequests))
    : 0;
  return {
    // Operator settings with automatic compaction disabled; see above.
    settings,
    // The worker process starts in its own job directory (both the production
    // spawn and the attended sandboxed spawn use it as the process cwd). Pin
    // the session to that directory: provider.workDir is the *parent* of the
    // job dirs, and SDK project-settings discovery would look for
    // `<workDir>/.omp/config.yml`, which the sandbox profile does not permit.
    cwd: process.cwd(),
    // No process-wide settings/effects binding from this session.
    bindProcessState: false,
    spawns: '',
    sessionManager: SessionManager.inMemory(process.cwd()),
    // Explicit model selection only; retries never silently walk a fallback
    // chain. The worker attempts the configured fallback itself and reports it.
    modelPattern: selector.selector,
    disableModelFallback: true,
    disableServerSideFallback: true,
    // Direct system prompt from the controller; no magic keywords.
    systemPrompt: request.instructions,
    deadline: Date.now() + request.limits.wallTimeMs,
    // Discovery and capability restrictions.
    disableExtensionDiscovery: true,
    enableMCP: false,
    enableLsp: false,
    excludeAgentsMd: true,
    noContextFiles: true,
    skills: [],
    rules: [],
    toolNames: [...OMP_EVIDENCE_TOOL_NAMES],
    restrictToolNames: true,
    // Without this the restricted branch of createAgentSession drops
    // `customTools` entirely (the SDK filters explicit custom tools when
    // restrictToolNames is set), so the five evidence tools would never reach
    // the session. It only admits caller-supplied SDK tools; discovered
    // extensions, MCP, and ambient tools remain disabled.
    allowRestrictedCustomTools: true,
    // Supplied by the worker; the names are pinned by OMP_EVIDENCE_TOOL_NAMES.
    customTools,
    // The pinned SDK calls this before every main-loop request, retries
    // included. Refusing here is the only enforceable request cap; it counts
    // across fallback sessions because the worker shares one budget object.
    ...(budget === undefined
      ? {}
      : {
          assertDispatchModel: (model) => {
            if (budget.used + 1 > maxRequests) {
              throw new Error(OMP_REQUEST_LIMIT_EXCEEDED);
            }
            // A side or retried request must stay on the exact model the
            // configured selector resolved to. The SDK calls this only for
            // main-loop requests; refusing a mismatch prevents any different
            // provider/model from being dispatched under this session.
            const colon = selector.selector.indexOf(':');
            const expected =
              colon === -1
                ? selector.selector
                : selector.selector.slice(0, colon);
            const actual = model.provider
              ? `${model.provider}/${model.id}`
              : model.id;
            if (actual !== expected) {
              throw new Error(
                'dispatch model does not match the configured selector',
              );
            }
            budget.used += 1;
          },
        }),
  };
}

/**
 * Minimal environment: only what is needed to run Bun and resolve credentials.
 * This reduces accidental secret propagation but is not an OS sandbox: HOME
 * exposes operator auth and caches, and inheriting nothing does not restrict
 * filesystem or network access.
 */
function workerEnvironment(): Record<string, string> {
  const env: Record<string, string> = {};
  for (const key of [
    'PATH',
    'HOME',
    'TMPDIR',
    'TMP',
    'TEMP',
    'LANG',
    'LC_ALL',
  ]) {
    const value = process.env[key];
    if (value !== undefined) env[key] = value;
  }
  return env;
}

function asFiniteNumber(value: unknown): number {
  return typeof value === 'number' && Number.isFinite(value) ? value : 0;
}

/** Counters from an external process must not be fractional or negative. */
function asCount(value: unknown): number {
  return Math.floor(Math.max(0, asFiniteNumber(value)));
}

function normalizeUsage(value: Record<string, unknown> | null): UsageRecord {
  if (value === null) return costUnknownUsage(0);
  const costUsd =
    typeof value.costUsd === 'number' && Number.isFinite(value.costUsd)
      ? value.costUsd
      : null;
  const requests = asCount(value.requests);
  const totalTokens = asFiniteNumber(value.totalTokens);
  const declared =
    value.completeness === 'complete' || value.completeness === 'lower-bound'
      ? value.completeness
      : value.completeness === undefined
        ? undefined
        : 'lower-bound';
  // A dispatched request cannot have zero tokens or a known $0 cost. The SDK
  // can synthesize zero when upstream usage is missing, so never certify it.
  const zeroBilled = requests > 0 && (totalTokens === 0 || costUsd === 0);
  const completeness =
    zeroBilled || (declared === undefined && requests > 0)
      ? 'lower-bound'
      : declared;
  return {
    requests,
    inputTokens: asFiniteNumber(value.inputTokens),
    outputTokens: asFiniteNumber(value.outputTokens),
    cacheReadTokens: asFiniteNumber(value.cacheReadTokens),
    cacheWriteTokens: asFiniteNumber(value.cacheWriteTokens),
    reasoningTokens: asFiniteNumber(value.reasoningTokens),
    totalTokens,
    toolCalls: asCount(value.toolCalls),
    costUsd: completeness === 'lower-bound' ? null : costUsd,
    // Unknown pricing or incomplete token usage is never priced as zero.
    costUnknown:
      completeness === 'lower-bound' ||
      costUsd === null ||
      value.costUnknown === true,
    ...(completeness === undefined ? {} : { completeness }),
  };
}

function normalizeModel(
  value: Record<string, unknown> | null,
): ResolvedModel | null {
  if (value === null) return null;
  if (
    value.role !== 'extractor' &&
    value.role !== 'analyst' &&
    value.role !== 'reviewer'
  ) {
    return null;
  }
  return {
    role: value.role,
    selector: typeof value.selector === 'string' ? value.selector : '',
    modelId: typeof value.modelId === 'string' ? value.modelId : null,
    usedFallback: value.usedFallback === true,
  };
}

/** Worker result payloads are external process output: validate used fields. */
function asResultRecord(value: unknown): Record<string, unknown> | null {
  return value !== null && typeof value === 'object' && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : null;
}

const JOB_STATUSES: Record<string, ProviderJobStatus> = {
  completed: 'completed',
  failed: 'failed',
  timeout: 'timeout',
  cancelled: 'cancelled',
};

/**
 * Upper bound on the result envelope the parent accepts. The worker bounds its
 * own submitted output well below this; the larger envelope leaves room for
 * usage/model metadata while still refusing an unbounded read.
 */
const MAX_WORKER_RESULT_BYTES = 256 * 1024;

/**
 * The only worker this module may ever start. Not exported and never
 * caller-controlled; real execution is gated behind
 * {@link ompExecutionBlocker} until an OS sandbox exists.
 */
const REAL_WORKER_PATH = join(import.meta.dir, 'omp-worker.ts');

/** ISO 8601 with a UTC offset; `Date.parse` alone admits too many shapes. */
const ISO_8601_TIMESTAMP =
  /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})$/;

/**
 * Operator attendance attestation. It does not enable the currently blocked
 * benchmark provider.
 */
export interface OmpBenchmarkAuthorization {
  readonly kind: 'operator-attended-benchmark';
  readonly authorizedAtIso: string;
}

/**
 * Job-field for recording how a worker was started. It does not bypass the
 * worker's execution blocker.
 */
export interface WorkerSandboxIndication {
  readonly kind: 'sandbox-exec';
  readonly authorizedAtIso: string;
}

/**
 * The subset of Bun's subprocess handle the benchmark adapter uses. Exported
 * structurally so the attended-only `spawnImpl` seam can stand in for
 * `Bun.spawn` in tests without any process being created.
 */
export interface OmpBenchmarkWorkerHandle {
  readonly exitCode: number | null;
  readonly exited: Promise<number>;
  kill(signal?: number | NodeJS.Signals): void;
}

/** Exact spawn plan the provider hands to the (injectable) spawn. */
export interface OmpBenchmarkSpawnPlan {
  readonly cmd: readonly string[];
  readonly cwd: string;
  readonly env: Record<string, string>;
}

export type OmpBenchmarkSpawn = (
  plan: OmpBenchmarkSpawnPlan,
) => OmpBenchmarkWorkerHandle;

/**
 * Structural mirror of the profile builder from `./sandbox-profile`. Declared
 * structurally so the benchmark seam can substitute a fixed profile in tests.
 */
export type OmpBenchmarkProfileBuilder = (options: {
  readonly jobDir: string;
  readonly workspaceRoot: string;
  readonly ompHomeDir: string;
  readonly bunPath: string;
}) => { readonly profile: string; readonly limitations: readonly string[] };

/**
 * Legacy benchmark dependency seams. The disabled factory never invokes them.
 */
export interface OmpBenchmarkDeps {
  /** Optional process seam; never invoked while blocked. */
  readonly spawnImpl?: OmpBenchmarkSpawn;
  /** Optional probe seam; never invoked while blocked. */
  readonly probeImpl?: () => SandboxProbeReport;
  /** Optional profile seam; never invoked while blocked. */
  readonly profileImpl?: OmpBenchmarkProfileBuilder;
  readonly sandboxExecPath?: string;
}

function assertBenchmarkAuthorization(auth: OmpBenchmarkAuthorization): void {
  if (
    auth === null ||
    typeof auth !== 'object' ||
    auth.kind !== 'operator-attended-benchmark'
  ) {
    throw new Error(
      'benchmark provider requires explicit operator attendance: auth { kind: "operator-attended-benchmark", authorizedAtIso }',
    );
  }
  const { authorizedAtIso } = auth;
  if (
    typeof authorizedAtIso !== 'string' ||
    !ISO_8601_TIMESTAMP.test(authorizedAtIso) ||
    Number.isNaN(Date.parse(authorizedAtIso))
  ) {
    throw new Error(
      'benchmark authorization authorizedAtIso must be a valid ISO 8601 timestamp',
    );
  }
}

/**
 * How a spawned worker ended, as observed by the parent. Exported only as the
 * inert input to {@link interpretWorkerTermination}: constructing one does not
 * start anything.
 */
export type WorkerTermination =
  | { readonly kind: 'timeout' }
  | { readonly kind: 'exit'; readonly exitCode: number | null }
  | { readonly kind: 'missing-result' }
  | { readonly kind: 'oversized-result'; readonly bytes: number }
  | { readonly kind: 'payload'; readonly payload: unknown };

/** Context {@link interpretWorkerTermination} needs to shape a result. */
export interface WorkerResultContext {
  readonly role: ProviderJobRequest['role'];
  readonly selector: string;
  readonly wallTimeMs: number;
  readonly maxRequests: number;
}

/**
 * Pure parent-side result interpretation: no filesystem, process, or clock
 * access. Kept separate from the (currently unreachable) spawn path so
 * timeout, lost-result, and envelope-validation behavior is unit-testable
 * without executing a worker. A process whose outcome was lost may still have
 * reached the provider, so those branches report one request as a lower bound
 * and say so in the diagnostic rather than implying an exact count.
 */
export function interpretWorkerTermination(
  termination: WorkerTermination,
  context: WorkerResultContext,
): ProviderJobResult {
  switch (termination.kind) {
    case 'timeout':
      return {
        status: 'cancelled',
        terminal: false,
        rawOutput: null,
        usage: costUnknownUsage(1),
        resolvedModel: {
          role: context.role,
          selector: context.selector,
          modelId: null,
          usedFallback: false,
        },
        error: `wall time limit ${context.wallTimeMs}ms exceeded; ${USAGE_LOWER_BOUND_NOTE}`,
      };
    case 'exit':
      return failedResult(
        `worker exited with code ${String(termination.exitCode)}`,
        1,
        true,
      );
    case 'missing-result':
      return failedResult('worker produced no readable result', 1, true);
    case 'oversized-result':
      return failedResult(
        `worker result file exceeded ${MAX_WORKER_RESULT_BYTES} bytes (${termination.bytes} bytes)`,
        1,
        true,
      );
    case 'payload':
      return interpretWorkerPayload(termination.payload, context);
  }
}

function interpretWorkerPayload(
  parsed: unknown,
  context: WorkerResultContext,
): ProviderJobResult {
  const result = asResultRecord(parsed);
  if (!result) {
    return failedResult('worker result is not a JSON object', 1, true);
  }

  const rawStatus = typeof result.status === 'string' ? result.status : '';
  const status = Object.hasOwn(JOB_STATUSES, rawStatus)
    ? JOB_STATUSES[rawStatus]
    : undefined;
  if (!status) {
    return failedResult('worker result has an invalid status', 1, true);
  }

  const usage = normalizeUsage(asResultRecord(result.usage));
  // The worker reconciles dispatches, assistant turns, and retries and
  // reports the result. Never collapse that to one here: a multi-turn or
  // retried run would be undercounted. A completed run necessarily made at
  // least one request, so only the impossible zero case is floored.
  if (status === 'completed' && usage.requests < 1) usage.requests = 1;
  if (status === 'completed' && usage.completeness === undefined) {
    usage.completeness = 'lower-bound';
    usage.costUsd = null;
    usage.costUnknown = true;
  }
  const resolvedModel = normalizeModel(asResultRecord(result.resolvedModel));
  if (usage.requests > context.maxRequests) {
    return {
      status: 'failed',
      terminal: false,
      rawOutput: null,
      usage,
      resolvedModel,
      error: `provider request limit exceeded: worker reported ${usage.requests} requests, limit ${context.maxRequests}`,
    };
  }
  return {
    status,
    terminal: result.terminal === true,
    rawOutput: typeof result.rawOutput === 'string' ? result.rawOutput : null,
    usage,
    resolvedModel,
    error: redactDiagnostic(result.error, 1000),
  };
}

/**
 * The public production provider: no caller-controlled worker path and no
 * injectable process. Every current call fails closed at
 * {@link ompExecutionBlocker}; the spawn below is future-disabled code.
 */
export async function createOmpProvider(
  config: ReviewConfig,
): Promise<ReviewProvider> {
  const workDir = resolve(config.provider.workDir);
  const active = new Set<SpawnedWorker>();
  let disposed = false;

  return {
    kind: 'omp',
    async run(request: ProviderJobRequest): Promise<ProviderJobResult> {
      if (disposed) return failedResult('provider is disposed');
      if (request.limits.maxOutputTokens === null) {
        return failedResult(
          'an output token ceiling is required for production provider runs',
        );
      }
      // Fails closed before touching the filesystem.
      // Unconditional today: no environment variable, config field, or extra
      // argument can enable real execution. If execution is blocked, no
      // process starts, so the zero counters below are exact absence of use
      // (costUnknown marks them as unpriced rather than a completed run).
      const blocker = ompExecutionBlocker();
      if (blocker !== null) {
        return failedResult(blocker);
      }
      if (
        !Number.isFinite(request.limits.wallTimeMs) ||
        request.limits.wallTimeMs <= 0
      ) {
        return failedResult(
          'wall time limit must be a positive number of milliseconds',
        );
      }
      const selector = config.provider.roles[request.role];
      if (!selector)
        return failedResult(
          `no model selector configured for role ${request.role}`,
        );
      const maxRequests = Number.isFinite(request.limits.maxRequests)
        ? Math.max(0, Math.floor(request.limits.maxRequests))
        : 0;

      mkdirSync(workDir, { recursive: true });
      const jobDir = mkdtempSync(join(workDir, 'job-'));
      const jobPath = join(jobDir, 'job.json');
      const resultPath = join(jobDir, 'result.json');

      let proc: SpawnedWorker | undefined;
      try {
        writeFileSync(
          jobPath,
          JSON.stringify({ request, config, selector }),
          'utf8',
        );
        // Worker output is never captured: provider SDKs and transports can
        // print credentials, auth state, or request bodies, and the controller
        // persists error strings. 'ignore' also removes any pipe the child
        // could block on when it writes unbounded diagnostics.
        // This spawn is unreachable while ompExecutionBlocker() is
        // unconditional. It is kept as future-disabled code for plan 17 and
        // must not be enabled before the sandbox and output ceiling exist.
        proc = Bun.spawn({
          cmd: [process.execPath, REAL_WORKER_PATH, jobPath, resultPath],
          cwd: workDir,
          env: workerEnvironment(),
          stdout: 'ignore',
          stderr: 'ignore',
        });
        active.add(proc);
        return await awaitWorkerOutcome(proc, resultPath, {
          role: request.role,
          selector: selector.selector,
          wallTimeMs: request.limits.wallTimeMs,
          maxRequests,
        });
      } catch {
        // Spawn/read failures can embed paths and environment details; keep
        // the diagnostic fixed and non-secret-bearing. If a process had
        // started, any provider use is unknown, so one request is a lower
        // bound and the diagnostic says so.
        return failedResult(
          'worker process failed',
          proc ? 1 : 0,
          proc !== undefined,
        );
      } finally {
        if (proc) {
          if (proc.exitCode === null) {
            try {
              proc.kill('SIGKILL');
            } catch {
              // Already exited.
            }
          }
          active.delete(proc);
        }
        rmSync(jobDir, { recursive: true, force: true });
      }
    },
    async dispose(): Promise<void> {
      disposed = true;
      for (const proc of active) {
        try {
          proc.kill('SIGKILL');
        } catch {
          // Already exited.
        }
      }
      active.clear();
    },
  };
}

/**
 * Shared post-spawn pipeline: wall-clock timeout with SIGKILL, nonzero-exit
 * mapping, bounded result read, and payload interpretation. Pure with respect
 * to the injected handle — every filesystem read is bounded, and every
 * termination path flows through {@link interpretWorkerTermination} so
 * usage normalization and the lower-bound honesty notes are identical for the
 * production and benchmark providers. `context.wallTimeMs` drives the timer.
 */
async function awaitWorkerOutcome(
  proc: SpawnedWorker,
  resultPath: string,
  context: WorkerResultContext,
): Promise<ProviderJobResult> {
  const timedOut = Symbol('timeout');
  const timeout = Promise.withResolvers<typeof timedOut>();
  const timer = setTimeout(() => timeout.resolve(timedOut), context.wallTimeMs);
  try {
    const outcome = await Promise.race([proc.exited, timeout.promise]);
    clearTimeout(timer);

    if (outcome === timedOut) {
      try {
        proc.kill('SIGKILL');
      } catch {
        // The process may already have exited between race and kill.
      }
      await proc.exited;
      return interpretWorkerTermination({ kind: 'timeout' }, context);
    }

    if (proc.exitCode !== 0) {
      return interpretWorkerTermination(
        { kind: 'exit', exitCode: proc.exitCode },
        context,
      );
    }

    let resultBytes: number;
    try {
      resultBytes = statSync(resultPath).size;
    } catch {
      return interpretWorkerTermination({ kind: 'missing-result' }, context);
    }
    if (resultBytes > MAX_WORKER_RESULT_BYTES) {
      return interpretWorkerTermination(
        { kind: 'oversized-result', bytes: resultBytes },
        context,
      );
    }

    let parsed: unknown;
    try {
      parsed = JSON.parse(readFileSync(resultPath, 'utf8'));
    } catch {
      // Parse errors can quote the input, which may be provider output.
      return interpretWorkerTermination({ kind: 'missing-result' }, context);
    }
    return interpretWorkerTermination(
      { kind: 'payload', payload: parsed },
      context,
    );
  } finally {
    clearTimeout(timer);
  }
}

/**
 * Attended benchmarks remain disabled until SDK startup and discovery are
 * proven not to make unauthorized provider or OAuth requests.
 */
export async function createOmpBenchmarkProvider(
  _config: ReviewConfig,
  auth: OmpBenchmarkAuthorization,
  _deps: OmpBenchmarkDeps = {},
): Promise<ReviewProvider> {
  assertBenchmarkAuthorization(auth);
  throw new Error(
    'benchmark provider is disabled: SDK background discovery and OAuth requests are not constrained',
  );
}
