// One-job broker worker building block. This is not a sandbox or a production
// entrypoint: the caller must establish and verify the process boundary before
// providing a private broker socket. No CLI or provider factory exposes it.
import type { Model } from '@oh-my-pi/pi-ai';
import type {
  EvidencePacket,
  ProviderJobRequest,
  ProviderJobResult,
  ResolvedModel,
  UsageRecord,
} from '../types';
import { OMP_EVIDENCE_TOOL_NAMES, redactDiagnostic } from './omp';
import {
  createBrokerSession,
  type BrokerSession,
  type BrokerUsageRecord,
} from './omp-broker-session';
import {
  buildPrompt,
  countProviderRequests,
  createEvidenceTools,
  createSessionEventAccounting,
  createSubmitState,
  finalizeWorkerResult,
  runAccountedSession,
  usageFromStatistics,
  type AccountedSession,
  type AccountedSessionOutcome,
  type SessionEventSnapshot,
  type SessionEventAccounting,
} from './omp-worker';

/** Cleanup bound for wire usage settlement; never an inference deadline. */
export const BROKER_SETTLEMENT_TIMEOUT_MS = 5_000;

export interface BrokerWorkerJob {
  readonly model: Model;
  /** Exact provider/model:effort; no discovery or fallback is performed. */
  readonly selector: string;
  readonly socketPath: string;
  readonly agentDir: string;
  readonly cwd: string;
  readonly request: ProviderJobRequest;
  /** Trusted caller designation, not a field in the untrusted evidence packet. */
  readonly attended: boolean;
  /** Supervisor cancellation; an interrupted settlement is a lower bound. */
  readonly cancelSignal?: AbortSignal;
  /** Bounded cleanup wait for a dropped response body. Not a token/time cap. */
  readonly settlementTimeoutMs?: number;
}

/** Narrow session surface needed to run and settle one broker job. */
export interface BrokerSessionSurface {
  readonly session: AccountedSession;
  readonly transport: {
    awaitUsageSettled(options?: {
      readonly signal?: AbortSignal;
      readonly timeoutMs?: number;
    }): Promise<void>;
  };
  close(): Promise<void>;
}

/**
 * Waits for all started response bodies to settle, but never past the cleanup
 * bound or supervisor cancellation. Callers must still close the session.
 */
export async function awaitSettlementWithin(
  settled: Promise<void>,
  options: { readonly timeoutMs: number; readonly signal?: AbortSignal },
): Promise<'settled' | 'interrupted'> {
  if (!Number.isFinite(options.timeoutMs) || options.timeoutMs <= 0) {
    throw new Error('settlement timeout must be a positive finite number');
  }
  if (options.signal?.aborted) {
    void settled.catch(() => {});
    return 'interrupted';
  }
  const { promise: interrupted, resolve } =
    Promise.withResolvers<'interrupted'>();
  const timer = setTimeout(() => resolve('interrupted'), options.timeoutMs);
  const onAbort = () => resolve('interrupted');
  options.signal?.addEventListener('abort', onAbort, { once: true });
  if (options.signal?.aborted) resolve('interrupted');
  try {
    return await Promise.race([
      settled.then(
        () => 'settled' as const,
        () => 'interrupted' as const,
      ),
      interrupted,
    ]);
  } finally {
    clearTimeout(timer);
    options.signal?.removeEventListener('abort', onAbort);
    // The barrier contract never rejects; keep a late rejection unhandled-safe.
    void settled.catch(() => {});
  }
}

export interface BrokerSessionRun {
  readonly outcome: AccountedSessionOutcome;
  readonly settlementInterrupted: boolean;
}

/**
 * Runs the accounted prompt and closes the broker in a finally. An abandoned
 * response body cannot keep the job alive past the settlement cleanup bound.
 */
export async function runBrokerAccountedSession(
  broker: BrokerSessionSurface,
  request: ProviderJobRequest,
  accounting: SessionEventAccounting,
  options: { readonly timeoutMs: number; readonly signal?: AbortSignal },
): Promise<BrokerSessionRun> {
  let settlementInterrupted = false;
  const outcome = await runAccountedSession(
    {
      prompt: (text) => broker.session.prompt(text),
      waitForRunEnd: () => broker.session.waitForRunEnd(),
      subscribe: (listener) => broker.session.subscribe(listener),
      sessionManager: broker.session.sessionManager,
      dispose: async () => {
        try {
          const settlement = await awaitSettlementWithin(
            broker.transport.awaitUsageSettled(options),
            options,
          );
          if (settlement === 'interrupted') settlementInterrupted = true;
        } catch {
          settlementInterrupted = true;
        } finally {
          await broker.close();
        }
      },
    },
    buildPrompt(request),
    accounting,
  );
  return { outcome, settlementInterrupted };
}

/** Wire usage subset needed to reconcile reported totals. */
export interface BrokerUsageStats {
  readonly usage: readonly BrokerUsageRecord[];
  readonly usageComplete: boolean;
}

export interface BrokerUsageReconciliation {
  readonly usage: UsageRecord;
  readonly failClosedError: string | null;
}

/**
 * Merges completed wire totals with the SDK/event lower bounds. Cost stays
 * unknown because complete wire pricing, including cache categories, is not
 * established. An incomplete settlement fails a numeric output cap closed.
 */
export function reconcileBrokerUsage(
  usage: UsageRecord,
  stats: BrokerUsageStats | undefined,
  settlementInterrupted: boolean,
  maxOutputTokens: number | null,
): BrokerUsageReconciliation {
  let wireInput = 0;
  let wireOutput = 0;
  let wireTotal = 0;
  for (const record of stats?.usage ?? []) {
    if (!record.complete) continue;
    wireInput = Math.min(
      Number.MAX_SAFE_INTEGER,
      wireInput + (record.promptTokens ?? 0),
    );
    wireOutput = Math.min(
      Number.MAX_SAFE_INTEGER,
      wireOutput + (record.completionTokens ?? 0),
    );
    wireTotal = Math.min(
      Number.MAX_SAFE_INTEGER,
      wireTotal +
        (record.totalTokens ??
          (record.promptTokens ?? 0) + (record.completionTokens ?? 0)),
    );
  }
  // Wire prompt tokens include cache hits; cache buckets remain a separately
  // observed breakdown and must not be added to that inclusive count.
  const inputTokens = Math.max(usage.inputTokens, wireInput);
  const outputTokens = Math.max(usage.outputTokens, wireOutput);
  // A reported total already includes cache/reasoning buckets where present.
  // Never derive a new total by adding the cache breakdown to input again.
  const totalTokens = Math.max(
    usage.totalTokens,
    wireTotal,
    Math.min(Number.MAX_SAFE_INTEGER, inputTokens + outputTokens),
  );
  const completeness =
    !settlementInterrupted && stats?.usageComplete === true
      ? 'complete'
      : 'lower-bound';
  return {
    usage: {
      ...usage,
      inputTokens,
      outputTokens,
      totalTokens,
      completeness,
      // SDK pricing may cover only a subset of wire attempts or cache categories.
      costUsd: null,
      costUnknown: true,
    },
    failClosedError:
      completeness === 'lower-bound' && maxOutputTokens !== null
        ? 'output token usage is incomplete; reported usage is a lower bound'
        : null,
  };
}

/** Account the shared event totals and the terminal assistant turn together. */
export function createBrokerEventAccounting(): SessionEventAccounting & {
  lastStopReason(): string | null;
} {
  const accounting = createSessionEventAccounting();
  let lastStopReason: string | null = null;
  return {
    observe(event) {
      if (event.type === 'message_end' && event.message.role === 'assistant') {
        lastStopReason = event.message.stopReason;
      }
      accounting.observe(event);
    },
    snapshot: () => accounting.snapshot(),
    lastStopReason: () => lastStopReason,
  };
}

/** Resolve the final SDK turn without treating a recovered retry as terminal. */
export function resolveBrokerSessionOutcome(
  snapshot: SessionEventSnapshot,
  lastAssistantStopReason: string | null,
  completed: boolean,
  error: string | null,
): {
  observed: SessionEventSnapshot;
  completed: boolean;
  error: string | null;
} {
  const observed =
    lastAssistantStopReason === 'stop'
      ? { ...snapshot, lastErrorMessage: null }
      : snapshot;
  const eventError = redactDiagnostic(observed.lastErrorMessage);
  if (lastAssistantStopReason !== 'stop' && eventError !== null) {
    completed = false;
    error ??= eventError;
  }
  if (completed && lastAssistantStopReason !== 'stop') {
    completed = false;
    error ??= 'session ended without a completed assistant turn';
  }
  return { observed, completed, error };
}

/**
 * Run one job using only the fixed evidence tools and the local broker.
 * A numeric output ceiling is checked after the run; the SDK transport does
 * not enforce it before a request, so it cannot prevent overspending.
 */
export async function runBrokerWorkerJob(
  job: BrokerWorkerJob,
): Promise<ProviderJobResult> {
  const { request } = job;
  const state = createSubmitState();
  const accounting = createBrokerEventAccounting();
  let broker: BrokerSession | undefined;
  let resolvedModel: ResolvedModel | null = null;
  let completed = false;
  let error: string | null = null;
  let settlementInterrupted = false;
  let stats: AccountedSessionOutcome['stats'];
  try {
    if (request.limits.maxOutputTokens === null && job.attended !== true) {
      throw new Error(
        'an output token ceiling is required for non-attended worker jobs',
      );
    }
    if (
      request.limits.maxOutputTokens !== null &&
      (!Number.isFinite(request.limits.maxOutputTokens) ||
        request.limits.maxOutputTokens <= 0)
    ) {
      throw new Error('output token ceiling must be positive');
    }
    if (job.selector !== job.selector.trim()) {
      throw new Error('selector must exactly name the pinned model and effort');
    }
    const settlementTimeoutMs =
      job.settlementTimeoutMs ?? BROKER_SETTLEMENT_TIMEOUT_MS;
    if (!Number.isFinite(settlementTimeoutMs) || settlementTimeoutMs <= 0) {
      throw new Error('settlement timeout must be a positive finite number');
    }
    let packet: EvidencePacket;
    try {
      packet = JSON.parse(request.envelope.packetJson) as EvidencePacket;
    } catch {
      throw new Error('evidence packet JSON is unreadable');
    }
    const tools = createEvidenceTools(packet, request, state);
    broker = await createBrokerSession({
      socketPath: job.socketPath,
      agentDir: job.agentDir,
      cwd: job.cwd,
      model: job.model,
      selector: job.selector,
      systemPrompt: request.instructions,
      customTools: tools,
      toolNames: [...OMP_EVIDENCE_TOOL_NAMES],
      maxRequests: request.limits.maxRequests,
      wallTimeMs: request.limits.wallTimeMs,
    });
    resolvedModel = {
      role: request.role,
      selector: job.selector,
      modelId: `${broker.model.provider}/${broker.model.id}`,
      usedFallback: false,
    };
    // The cleanup wait is bounded and cancelable, so an abandoned response
    // body cannot keep the job alive; close still runs in a finally.
    const run = await runBrokerAccountedSession(broker, request, accounting, {
      timeoutMs: settlementTimeoutMs,
      signal: job.cancelSignal,
    });
    stats = run.outcome.stats;
    completed = run.outcome.completed;
    error = redactDiagnostic(run.outcome.error);
    settlementInterrupted = run.settlementInterrupted;
  } catch (cause) {
    error =
      redactDiagnostic(
        cause instanceof Error ? cause.message : String(cause),
      ) ?? 'worker failed';
    if (broker) {
      try {
        await broker.close();
      } catch {
        // Preserve the original failure; neither failure authorizes output.
      }
    }
  }
  const terminal = resolveBrokerSessionOutcome(
    accounting.snapshot(),
    accounting.lastStopReason(),
    completed,
    error,
  );
  const observed = terminal.observed;
  completed = terminal.completed;
  error = terminal.error;
  const requests = countProviderRequests(
    Math.max(broker?.dispatches() ?? 0, broker?.transport.stats.requests ?? 0),
    observed,
    broker !== undefined,
  );
  const usage = usageFromStatistics(
    stats,
    requests,
    Math.max(state.toolCalls, observed.evidenceToolStarts),
    observed,
  );
  const reconciliation = reconcileBrokerUsage(
    usage,
    broker?.transport.stats,
    settlementInterrupted,
    request.limits.maxOutputTokens,
  );
  if (reconciliation.failClosedError !== null) {
    completed = false;
    error ??= reconciliation.failClosedError;
  }
  const result = finalizeWorkerResult(
    request,
    state,
    completed,
    error,
    observed,
    reconciliation.usage,
    resolvedModel,
  );
  return result;
}
