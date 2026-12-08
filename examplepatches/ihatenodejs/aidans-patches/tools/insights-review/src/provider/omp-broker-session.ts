// Broker-only OMP session bootstrap (worker-side building block).
//
// This module is NOT imported by omp.ts or omp-worker.ts. Real production and
// attended OMP execution stay refused by the unconditional blockers in
// `./omp.ts`; nothing here wires them on. It exists so a future, independently
// verified Unix-socket broker path can be built without repeating the pinned
// SDK's transport and discovery traps.
//
// Pinned SDK findings this module encodes (19.2.1):
// - `CreateAgentSessionOptions` has no fetch/streamFn option. The supported
//   per-session seam is the public mutable `Agent.streamFn` (pi-agent-core
//   `agent.ts:540`, used at `:2195`), reached through `AgentSession.agent`.
// - pi-ai honors `options.fetch` for every provider attempt
//   (`pi-ai/src/utils/transport-fetch.ts:101`,
//   `providers/openai-completions.ts:1089`).
// - Supplying both `model` and `modelRegistry` skips `discoverAuthStorage` and
//   `modelRegistry.refreshInBackground()` (`pi-coding-agent/src/sdk.ts`).
//   Supplying only `model` still starts operator auth discovery.
// - `modelPattern` can trigger online provider discovery; an explicit `model`
//   does not.
// - The prompt preflight calls `modelRegistry.getApiKey()` directly
//   (`agent-session.ts:10081`), so the registry's credential resolution is
//   overridden to the no-auth sentinel rather than supplying a credential.
// - `cacheWarming` defaults to "idle" and its warmer calls a different
//   streamFn closure; it must be "off".
// - Naming an explicit, concrete effort is required. Omitting the suffix can
//   fall back to ambient `defaultThinkingLevel: auto`, which starts the
//   difficulty classifier outside the broker transport. `models.noJudge`
//   only restricts judge candidates to the session provider; it does not
//   disable judgment. An initialized effort that differs from the selector
//   (SDK ladder clamping) is refused rather than silently substituted.
// - `Settings.init` is a process-global singleton and reads project settings
//   plus `PI_CONFIG_FILES`. This module uses `Settings.isolated` overrides so
//   sessions never inherit another session's or the operator's settings.
// - `compat.extraBody` is applied after request construction with
//   `Object.assign`, so it can replace messages, tools, model, stream, or the
//   output-token cap. It is rebuilt as exactly `metadata.call_source` and
//   frozen; the transport also refuses a capped or extra-metadata body.
// - `promptTemplates` and `slashCommands` are passed as explicit empty arrays.
//   The SDK treats a supplied array as authoritative, so ambient project/user
//   commands and templates are not discovered or expanded into a prompt.
// - `thinking.unverified` descriptors are refused: pi-ai's thinking probe
//   issues extra inference requests outside the counted main-loop dispatch.
// - `images.describeForTextModels` is off: the SDK's vision-description
//   fallback uses an independent direct transport outside the broker.
//
// None of this is an OS network boundary. A verified egress denial is still
// required before any real job runs.
// - `NO_AUTH_SENTINEL === "N/A"` suppresses `Authorization` in the OpenAI
//   completions transport (`pi-ai/src/providers/openai-shared.ts:397`).
//
// The only destination this transport can reach is a private Unix socket. The
// SDK sees a reserved, non-catalog sentinel origin, never the socket path and
// never a public provider URL.

import { isAbsolute, join } from 'node:path';
import type { FetchImpl, Model } from '@oh-my-pi/pi-ai';
import type { AuthStorage } from '@oh-my-pi/pi-ai/auth-storage';
import { NO_AUTH_SENTINEL } from '@oh-my-pi/pi-ai/auth-retry';
import type {
  AgentSession,
  CreateAgentSessionOptions,
  CustomTool,
  ModelRegistry,
  Settings,
} from '@oh-my-pi/pi-coding-agent';
import { OMP_EVIDENCE_TOOL_NAMES } from './omp';
import {
  MISTRAL_CALL_SOURCE,
  MISTRAL_PROVIDER_ID,
  MISTRAL_REQUIRED_API,
  MISTRAL_VIBE_USER_AGENT,
} from './omp-mistral';

/** Reserved origin the SDK names in its request; never dialed directly. */
export const BROKER_ORIGIN = 'http://broker.invalid';
/** The only endpoint the broker contract accepts. */
export const BROKER_PATH = '/v1/chat/completions';
/** Model base URL handed to the SDK. It is a sentinel, not a network host. */
export const BROKER_BASE_URL = `${BROKER_ORIGIN}/v1`;

const FORBIDDEN_HEADERS: ReadonlySet<string> = new Set([
  'authorization',
  'proxy-authorization',
  'x-api-key',
  'api-key',
  'x-mistral-api-key',
  'x-goog-api-key',
  'cookie',
  'set-cookie',
]);

const EFFORTS: Readonly<Record<string, BrokerThinkingLevel>> = {
  off: 'off',
  minimal: 'minimal',
  min: 'minimal',
  low: 'low',
  medium: 'medium',
  med: 'medium',
  high: 'high',
  xhigh: 'xhigh',
  xhi: 'xhigh',
  max: 'max',
  ma: 'max',
};

/** Concrete effort suffixes accepted over the broker; `auto` is refused. */
export type BrokerThinkingLevel =
  'off' | 'minimal' | 'low' | 'medium' | 'high' | 'xhigh' | 'max';

/**
 * Captured at import so tests can replace `globalThis.fetch` with a trap after
 * importing this module and still let the broker transport reach the local
 * Unix socket. Every non-broker SDK call then hits the trap.
 */
const runtimeFetch: FetchImpl = globalThis.fetch;

function isPlainRecord(value: unknown): value is Record<string, unknown> {
  return value !== null && typeof value === 'object' && !Array.isArray(value);
}

function assertAbsolutePath(
  label: string,
  value: unknown,
): asserts value is string {
  if (typeof value !== 'string' || value.length === 0) {
    throw new Error(`${label} must be a non-empty absolute path`);
  }
  if (!isAbsolute(value)) {
    throw new Error(`${label} must be an absolute path`);
  }
}

/**
 * The only tools a broker session may expose. Built-in tools (`read`,
 * `shell`, `edit`, …) can start independent inference or filesystem work
 * outside the broker; only the canonical evidence tools are admitted. A
 * caller must supply a custom tool for every name, so `restrictToolNames`
 * can never fall back to a built-in implementation.
 */
function validateEvidenceTools(
  toolNames: readonly string[] | undefined,
  customTools: readonly CustomTool[] | undefined,
): { readonly toolNames: string[]; readonly customTools: CustomTool[] } {
  const expected: string[] = [...OMP_EVIDENCE_TOOL_NAMES];
  const requested = [...(toolNames ?? expected)];
  if (
    requested.length !== expected.length ||
    new Set(requested).size !== requested.length ||
    expected.some((name) => !requested.includes(name))
  ) {
    throw new Error(
      'broker session toolNames must be exactly OMP_EVIDENCE_TOOL_NAMES',
    );
  }
  const tools = [...(customTools ?? [])];
  if (tools.length !== expected.length) {
    throw new Error(
      'broker session requires one custom tool for every OMP evidence tool',
    );
  }
  const supplied = new Set<string>();
  for (const tool of tools) {
    if (
      !isPlainRecord(tool) ||
      typeof tool.name !== 'string' ||
      !expected.includes(tool.name)
    ) {
      throw new Error(
        'broker session customTools may only supply OMP evidence tools',
      );
    }
    if (supplied.has(tool.name)) {
      throw new Error(`broker session customTools duplicate ${tool.name}`);
    }
    supplied.add(tool.name);
  }
  if (expected.some((name) => !supplied.has(name))) {
    throw new Error(
      'broker session customTools do not cover every OMP evidence tool',
    );
  }
  return { toolNames: expected, customTools: tools };
}

function stripForbiddenHeaders(
  headers: Record<string, string> | undefined,
): Record<string, string> {
  const out: Record<string, string> = {};
  for (const [name, value] of Object.entries(headers ?? {})) {
    if (!FORBIDDEN_HEADERS.has(name.toLowerCase())) out[name] = value;
  }
  return out;
}

/**
 * Strict allowlist for `compat.extraBody`. The SDK applies extraBody after
 * building the request with `Object.assign`, so a supplied `max_tokens`,
 * `messages`, `tools`, `model`, or `stream` key would otherwise replace the
 * request. Only the forced Vibe metadata survives; every other key is
 * dropped. The result is frozen so later mutation cannot reintroduce one.
 */
function vibeExtraBody(): Record<string, unknown> {
  return Object.freeze({
    metadata: Object.freeze({ call_source: MISTRAL_CALL_SOURCE }),
  });
}

/**
 * Clones an explicit model onto the broker sentinel. It refuses a provider,
 * API, or transport the Vibe contract cannot cover, forces the exact
 * User-Agent and `metadata.call_source`, and drops credential-bearing model
 * headers instead of forwarding them. It performs no I/O and no discovery.
 */
export function prepareBrokerModel(base: Model): Model {
  if (base.provider !== MISTRAL_PROVIDER_ID) {
    throw new Error(
      `broker model provider must be exactly ${MISTRAL_PROVIDER_ID}`,
    );
  }
  if (base.api !== MISTRAL_REQUIRED_API) {
    throw new Error(`broker model api must be exactly ${MISTRAL_REQUIRED_API}`);
  }
  if (typeof base.id !== 'string' || base.id.length === 0) {
    throw new Error('broker model id is missing');
  }
  if (base.transport !== undefined) {
    throw new Error('broker model may not select a streaming transport');
  }
  if (base.remoteCompaction !== undefined) {
    throw new Error('broker model may not configure remote compaction');
  }
  const thinking = base.thinking as unknown;
  if (isPlainRecord(thinking) && thinking.unverified === true) {
    throw new Error(
      'broker model thinking metadata is unverified; offline capability verification is required',
    );
  }

  const headers = {
    ...stripForbiddenHeaders(base.headers),
    'User-Agent': MISTRAL_VIBE_USER_AGENT,
  };
  const compat = base.compat as unknown;
  if (isPlainRecord(compat) && compat.whenThinking !== undefined) {
    throw new Error(
      'broker model may not vary Mistral controls by thinking state',
    );
  }
  return {
    ...base,
    baseUrl: BROKER_BASE_URL,
    headers,
    // The base model's resolver may execute operator config or return
    // credentials. The broker path needs only these static headers.
    resolveHeaders: async () => ({ ...headers }),
    // The attended no-preset-token contract: the SDK may otherwise default
    // stream options from `base.maxTokens` and emit max_tokens /
    // max_completion_tokens. Keep the descriptor's context window and
    // maxTokens metadata for budgeting, but never put a cap on the wire.
    omitMaxOutputTokens: true,
    // Freeze the compat object as well so the allowlisted extraBody cannot be
    // replaced after construction.
    compat: Object.freeze({
      ...base.compat,
      extraBody: vibeExtraBody(),
    }) as Model['compat'],
  };
}

export interface BrokerSelectorTarget {
  /** Exact `provider/model` identity the selector names. */
  readonly identity: string;
  /** Concrete effort suffix, or undefined when the selector has none. */
  readonly thinkingLevel: BrokerThinkingLevel | undefined;
}

/**
 * Parses a worker selector without resolving a model. The first colon is the
 * effort separator, matching the existing worker contract. A concrete effort
 * is mandatory: an omitted suffix can inherit ambient `auto` and start the
 * difficulty classifier, and `auto` itself is refused for the same reason.
 */
export function resolveBrokerSelector(
  selector: string,
  model: Model,
): BrokerSelectorTarget {
  const trimmed = selector.trim();
  const colon = trimmed.indexOf(':');
  const identity = colon === -1 ? trimmed : trimmed.slice(0, colon);
  const suffix = colon === -1 ? undefined : trimmed.slice(colon + 1);
  const expected = `${model.provider}/${model.id}`;
  if (identity !== expected) {
    throw new Error(
      `selector ${trimmed} does not name the explicit model ${expected}`,
    );
  }
  if (suffix === undefined) {
    throw new Error(
      'broker selectors require an explicit concrete thinking effort',
    );
  }
  if (suffix === 'auto') {
    throw new Error('auto thinking is not permitted over the broker transport');
  }
  const effort = Object.hasOwn(EFFORTS, suffix) ? EFFORTS[suffix] : undefined;
  if (effort === undefined) {
    throw new Error(`selector ${trimmed} has an unknown effort suffix`);
  }
  return { identity, thinkingLevel: effort };
}

/** Outcome of one broker wire attempt's usage observation. */
export type BrokerUsageOutcome =
  | 'pending'
  | 'complete'
  | 'missing-usage'
  | 'malformed-usage'
  | 'truncated'
  | 'no-body'
  | 'http-error'
  | 'transport-error'
  | 'aborted';

/** One validated broker attempt's wire usage. */
export interface BrokerUsageRecord {
  /** 1-based validated fetch attempt for this transport. */
  readonly attempt: number;
  readonly httpStatus: number | null;
  /** `complete` only when a valid final usage block was observed. */
  readonly complete: boolean;
  readonly outcome: BrokerUsageOutcome;
  readonly promptTokens: number | null;
  readonly completionTokens: number | null;
  readonly totalTokens: number | null;
}

interface MutableUsageRecord {
  attempt: number;
  httpStatus: number | null;
  complete: boolean;
  outcome: BrokerUsageOutcome;
  promptTokens: number | null;
  completionTokens: number | null;
  totalTokens: number | null;
}

function tokenCount(value: unknown): number | null {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0
    ? value
    : null;
}

/**
 * Streaming SSE usage observer. It never buffers the response: only the
 * current SSE line buffer is retained, and the original bytes are passed
 * through unchanged. Usage is complete only when a well-formed usage block
 * with non-negative finite prompt/completion tokens is observed and the
 * stream ends on an event boundary.
 */
/** Upper bound retained for one SSE event, measured in UTF-8 bytes. */
const MAX_SSE_EVENT_BYTES = 256 * 1024;
/** Finish reasons the SDK treats as a completed assistant turn. */
const ALLOWED_FINISH_REASONS: ReadonlySet<string> = new Set([
  'stop',
  'length',
  'tool_calls',
  'function_call',
  'content_filter',
  'model_length',
]);

function createSseUsageTracker(): {
  consume(text: string): void;
  terminalComplete(): boolean;
  finish(
    override?: 'aborted' | 'transport-error' | 'truncated',
  ): Omit<MutableUsageRecord, 'attempt' | 'httpStatus'>;
} {
  let event = '';
  let eventBytes = 0;
  let carryCR = '';
  let overflow = false;
  let sawDone = false;
  let sawFinishReason = false;
  let sawUsage = false;
  let usageIsFinal = false;
  let malformed = false;
  let promptTokens: number | null = null;
  let completionTokens: number | null = null;
  let totalTokens: number | null = null;

  const inspect = (block: string): void => {
    if (sawDone) return;
    const data = block
      .split('\n')
      .filter((line) => line.startsWith('data:'))
      .map((line) => line.slice(5).replace(/^ /, ''))
      .join('\n');
    if (data.length === 0) return;
    if (data === '[DONE]') {
      sawDone = true;
      return;
    }
    let parsed: unknown;
    try {
      parsed = JSON.parse(data);
    } catch {
      malformed = true;
      return;
    }
    if (!isPlainRecord(parsed)) return;
    const choices = Array.isArray(parsed.choices) ? parsed.choices : [];
    for (const choice of choices) {
      if (
        isPlainRecord(choice) &&
        typeof choice.finish_reason === 'string' &&
        ALLOWED_FINISH_REASONS.has(choice.finish_reason)
      ) {
        sawFinishReason = true;
      }
    }
    let usage = parsed.usage;
    if (usage === undefined || usage === null) {
      for (const choice of choices) {
        if (
          isPlainRecord(choice) &&
          choice.usage !== undefined &&
          choice.usage !== null
        ) {
          usage = choice.usage;
          break;
        }
      }
    }
    if (usage === undefined || usage === null) {
      if (sawUsage) usageIsFinal = false;
      return;
    }
    if (!isPlainRecord(usage)) {
      malformed = true;
      return;
    }
    const hasTokenField =
      Object.hasOwn(usage, 'prompt_tokens') ||
      Object.hasOwn(usage, 'completion_tokens') ||
      Object.hasOwn(usage, 'total_tokens');
    if (!hasTokenField) {
      // Details-only usage (for example prompt_tokens_details) carries no
      // token contract. Ignore it rather than poisoning an earlier valid
      // usage block or clearing its finality.
      return;
    }
    if (sawUsage) usageIsFinal = false;
    const prompt = tokenCount(usage.prompt_tokens);
    const completion = tokenCount(usage.completion_tokens);
    if (prompt === null || completion === null) {
      malformed = true;
      return;
    }
    let total: number | null = null;
    if (usage.total_tokens !== undefined) {
      total = tokenCount(usage.total_tokens);
      if (total === null || total !== prompt + completion) {
        malformed = true;
        return;
      }
    }
    promptTokens = prompt;
    completionTokens = completion;
    totalTokens = total ?? prompt + completion;
    sawUsage = true;
    usageIsFinal = true;
  };

  return {
    consume(text) {
      if (sawDone || overflow) return;
      let normalized = carryCR.length > 0 ? carryCR + text : text;
      carryCR = '';
      if (normalized.endsWith('\r')) {
        carryCR = '\r';
        normalized = normalized.slice(0, -1);
      }
      normalized = normalized.replace(/\r\n?/g, '\n');
      let pos = 0;
      while (pos < normalized.length) {
        if (event.endsWith('\n') && normalized[pos] === '\n') {
          inspect(event);
          event = '';
          eventBytes = 0;
          pos += 1;
          if (sawDone) return;
          continue;
        }
        const boundary = normalized.indexOf('\n\n', pos);
        if (boundary === -1) {
          const remaining = normalized.slice(pos);
          const bytes = Buffer.byteLength(remaining, 'utf8');
          if (eventBytes + bytes > MAX_SSE_EVENT_BYTES) {
            overflow = true;
            event = '';
            eventBytes = 0;
            return;
          }
          event += remaining;
          eventBytes += bytes;
          return;
        }
        const segment = normalized.slice(pos, boundary);
        const bytes = Buffer.byteLength(segment, 'utf8');
        if (eventBytes + bytes > MAX_SSE_EVENT_BYTES) {
          overflow = true;
          event = '';
          eventBytes = 0;
          return;
        }
        event += segment;
        eventBytes += bytes;
        inspect(event);
        event = '';
        eventBytes = 0;
        pos = boundary + 2;
        if (sawDone) return;
      }
    },
    terminalComplete() {
      return (
        (sawDone || sawFinishReason) &&
        sawUsage &&
        usageIsFinal &&
        !malformed &&
        !overflow
      );
    },
    finish(override) {
      if (!sawDone) {
        const pending = event.trim();
        if (pending === 'data: [DONE]' || pending === 'data:[DONE]') {
          inspect(pending);
          event = '';
          eventBytes = 0;
          carryCR = '';
        }
      }
      const truncated = event.length > 0 || carryCR.length > 0;
      const outcome: BrokerUsageOutcome = override
        ? override
        : overflow
          ? 'truncated'
          : malformed
            ? 'malformed-usage'
            : truncated
              ? 'truncated'
              : !sawDone && !sawFinishReason
                ? 'truncated'
                : !sawUsage
                  ? 'missing-usage'
                  : !usageIsFinal
                    ? 'malformed-usage'
                    : 'complete';
      return {
        complete: outcome === 'complete',
        outcome,
        promptTokens,
        completionTokens,
        totalTokens,
      };
    },
  };
}

export interface BrokerTransportStats {
  /**
   * Validated broker fetch attempts. This counts wire attempts, not main-loop
   * dispatches: transport retries each pass through here again.
   */
  requests: number;
  /** Model id from the last validated request body. */
  lastModel: string | null;
  /** One record per validated wire attempt, updated as its SSE body drains. */
  readonly usage: readonly BrokerUsageRecord[];
  /**
   * True only when every attempt recorded a complete, well-formed usage
   * block. False for an empty transport, pending streams, missing/malformed/
   * truncated usage, aborts, and HTTP/transport errors.
   */
  readonly usageComplete: boolean;
}

export interface UsageSettlementOptions {
  /** Cleanup-only abort; rejection means the worker records a lower bound. */
  readonly signal?: AbortSignal;
  /** Cleanup-only maximum wait. Not an inference or request limit. */
  readonly timeoutMs?: number;
}

export interface BrokerTransport {
  readonly fetch: FetchImpl;
  readonly stats: BrokerTransportStats;
  /**
   * Resolves once every response body this transport has started has been
   * finalized (EOF, cancellation, or failure). The worker awaits this after
   * the prompt and before snapshotting stats: the SDK may drain a terminal
   * `[DONE]` in the background after the assistant turn ends. There is no
   * internal deadline; process supervision owns cancellation.
   */
  awaitUsageSettled(options?: UsageSettlementOptions): Promise<void>;
  /**
   * Cleanup: finalize every unfinished response body as `aborted` and cancel
   * its underlying reader. Idempotent; safe to call before session disposal.
   */
  cancelPending(): Promise<void>;
}

export interface BrokerTransportOptions {
  readonly socketPath: string;
  /** Exact model id every request body must name. */
  readonly expectedModelId: string;
  /**
   * Hard wire-attempt cap. Each validated POST — including one issued by an
   * SDK retry — consumes one attempt; an attempt over the cap is refused
   * before touching the socket. Omitted means unbounded for direct transport
   * tests; the session bootstrap always supplies its configured limit.
   */
  readonly maxWireRequests?: number;
}

/**
 * Builds the only fetch the session may use. It rejects any origin, path,
 * method, credential header, model id, or non-streaming body outside the
 * broker contract before touching the socket. The returned response is the
 * broker's own status and body, streamed through unchanged.
 */
export function createBrokerTransport(
  options: BrokerTransportOptions,
): BrokerTransport {
  assertAbsolutePath('socketPath', options.socketPath);
  if (
    typeof options.expectedModelId !== 'string' ||
    options.expectedModelId.length === 0
  ) {
    throw new Error('expectedModelId must be non-empty');
  }
  if (
    options.maxWireRequests !== undefined &&
    (!Number.isInteger(options.maxWireRequests) || options.maxWireRequests < 1)
  ) {
    throw new Error('maxWireRequests must be a positive integer');
  }
  const usageRecords: MutableUsageRecord[] = [];
  const activeBodies = new Set<{
    finish(override?: 'aborted' | 'transport-error' | 'truncated'): void;
    reader: ReadableStreamDefaultReader<Uint8Array>;
  }>();
  let pendingBodies = 0;
  const settleWaiters = new Set<() => void>();
  const beginPending = (): void => {
    pendingBodies += 1;
  };
  const endPending = (): void => {
    if (pendingBodies > 0) pendingBodies -= 1;
    if (pendingBodies === 0) {
      for (const resolve of settleWaiters) resolve();
      settleWaiters.clear();
    }
  };
  const awaitUsageSettled = (
    options: UsageSettlementOptions = {},
  ): Promise<void> => {
    if (pendingBodies === 0) return Promise.resolve();
    const { signal, timeoutMs } = options;
    if (signal?.aborted) {
      return Promise.reject(
        signal.reason ??
          new DOMException('usage settlement aborted', 'AbortError'),
      );
    }
    if (
      timeoutMs !== undefined &&
      (!Number.isFinite(timeoutMs) || timeoutMs <= 0)
    ) {
      return Promise.reject(
        new Error('usage settlement timeout must be a positive number'),
      );
    }
    return new Promise<void>((resolve, reject) => {
      let timer: ReturnType<typeof setTimeout> | undefined;
      const cleanup = (): void => {
        settleWaiters.delete(settle);
        if (timer !== undefined) clearTimeout(timer);
        signal?.removeEventListener('abort', onAbort);
      };
      const settle = (): void => {
        cleanup();
        resolve();
      };
      const onAbort = (): void => {
        cleanup();
        reject(
          signal?.reason ??
            new DOMException('usage settlement aborted', 'AbortError'),
        );
      };
      settleWaiters.add(settle);
      if (timeoutMs !== undefined) {
        timer = setTimeout(() => {
          cleanup();
          reject(new Error('usage settlement timed out'));
        }, timeoutMs);
      }
      signal?.addEventListener('abort', onAbort, { once: true });
    });
  };
  const cancelPending = async (): Promise<void> => {
    const bodies = [...activeBodies];
    await Promise.allSettled(
      bodies.map(async (body) => {
        body.finish('aborted');
        try {
          await body.reader.cancel('broker transport closed');
        } catch {
          // The reader may already be closed; finalization above is enough.
        }
      }),
    );
  };
  const stats: BrokerTransportStats = {
    requests: 0,
    lastModel: null,
    usage: usageRecords,
    get usageComplete(): boolean {
      // Attempts that never produced a completion (non-2xx, transport
      // failures, or a 2xx with no body) do not require usage. Every 2xx
      // attempt that did carry a body must be complete, and at least one
      // completion must have complete usage.
      const completionAttempts = usageRecords.filter(
        (record) =>
          record.httpStatus !== null &&
          record.httpStatus >= 200 &&
          record.httpStatus < 300 &&
          record.outcome !== 'no-body',
      );
      return (
        usageRecords.some((record) => record.complete) &&
        completionAttempts.every((record) => record.complete)
      );
    },
  };

  const transportFetch: FetchImpl = async (input, init) => {
    const request = new Request(input, init);
    const url = new URL(request.url);
    if (
      url.origin !== BROKER_ORIGIN ||
      url.pathname !== BROKER_PATH ||
      url.search !== '' ||
      url.hash !== ''
    ) {
      throw new Error('broker transport refused a non-broker destination');
    }
    if (request.method !== 'POST') {
      throw new Error('broker transport accepts POST only');
    }

    for (const name of request.headers.keys()) {
      if (FORBIDDEN_HEADERS.has(name.toLowerCase())) {
        throw new Error(`broker transport refused credential header ${name}`);
      }
    }
    const contentType = request.headers.get('content-type') ?? '';
    if (!contentType.toLowerCase().startsWith('application/json')) {
      throw new Error('broker transport requires a JSON request body');
    }
    if (request.headers.get('accept') !== 'text/event-stream') {
      throw new Error('broker transport requires SSE accept');
    }
    if (request.headers.get('user-agent') !== MISTRAL_VIBE_USER_AGENT) {
      throw new Error('broker transport requires the exact Vibe User-Agent');
    }

    const serialized = await request.text();
    let parsed: unknown;
    try {
      parsed = JSON.parse(serialized);
    } catch {
      throw new Error('broker transport requires a valid JSON body');
    }
    if (!isPlainRecord(parsed)) {
      throw new Error('broker transport requires a JSON object body');
    }
    if (parsed.model !== options.expectedModelId) {
      throw new Error(
        'broker transport refused a request for a different model',
      );
    }
    if (parsed.stream !== true) {
      throw new Error('broker transport requires a streamed request');
    }
    if (
      Object.hasOwn(parsed, 'max_tokens') ||
      Object.hasOwn(parsed, 'max_completion_tokens')
    ) {
      throw new Error('broker transport refused an output-token cap');
    }
    const metadata = parsed.metadata;
    if (
      !isPlainRecord(metadata) ||
      Object.keys(metadata).length !== 1 ||
      metadata.call_source !== MISTRAL_CALL_SOURCE
    ) {
      throw new Error(
        'broker transport requires the Vibe call_source metadata',
      );
    }

    if (
      options.maxWireRequests !== undefined &&
      stats.requests + 1 > options.maxWireRequests
    ) {
      throw new Error('broker transport wire attempt limit exceeded');
    }
    stats.requests += 1;
    const attempt = stats.requests;
    stats.lastModel = options.expectedModelId;

    let response: Response;
    try {
      response = await runtimeFetch(`http://localhost${BROKER_PATH}`, {
        method: 'POST',
        headers: new Headers({
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        }),
        body: serialized,
        signal: request.signal,
        redirect: 'error',
        unix: options.socketPath,
      } as RequestInit & { unix: string });
    } catch (error) {
      usageRecords.push({
        attempt,
        httpStatus: null,
        complete: false,
        outcome: 'transport-error',
        promptTokens: null,
        completionTokens: null,
        totalTokens: null,
      });
      throw error;
    }

    const record: MutableUsageRecord = {
      attempt,
      httpStatus: response.status,
      complete: false,
      outcome: 'pending',
      promptTokens: null,
      completionTokens: null,
      totalTokens: null,
    };
    usageRecords.push(record);

    if (!response.ok) {
      record.outcome = 'http-error';
      return response;
    }
    if (response.body === null || response.status === 204) {
      record.outcome = 'no-body';
      return response;
    }

    const tracker = createSseUsageTracker();
    const decoder = new TextDecoder('utf-8', { fatal: true });
    const reader = response.body.getReader();
    let finished = false;
    let decodeFailed = false;
    beginPending();
    const activeBody = {
      reader,
      finish: (override?: 'aborted' | 'transport-error' | 'truncated') => {
        if (finished) return;
        finished = true;
        activeBodies.delete(activeBody);
        const result = tracker.finish(override);
        record.complete = result.complete;
        record.outcome = result.outcome;
        record.promptTokens = result.promptTokens;
        record.completionTokens = result.completionTokens;
        record.totalTokens = result.totalTokens;
        endPending();
      },
    };
    const finish = activeBody.finish;
    activeBodies.add(activeBody);
    const body = new ReadableStream<Uint8Array>(
      {
        async pull(controller) {
          try {
            const { done, value } = await reader.read();
            if (done) {
              if (!decodeFailed) {
                try {
                  const tail = decoder.decode();
                  if (tail.length > 0) tracker.consume(tail);
                } catch {
                  finish('truncated');
                }
              }
              finish();
              controller.close();
              return;
            }
            if (value !== undefined) {
              if (!decodeFailed) {
                try {
                  tracker.consume(decoder.decode(value, { stream: true }));
                } catch {
                  decodeFailed = true;
                  finish('truncated');
                }
              }
              controller.enqueue(value);
            }
          } catch (error) {
            finish('transport-error');
            controller.error(error);
          }
        },
        async cancel(reason) {
          // The SDK exits its iterator as soon as it observes [DONE] and
          // cancels the underlying reader. That is a normal successful
          // completion only when the final usage block was already read.
          finish(tracker.terminalComplete() ? undefined : 'aborted');
          await reader.cancel(reason);
        },
      },
      // No read-ahead queue: `pull` runs only for an outstanding consumer
      // read, so the observer cannot certify a prefetched, unread [DONE].
      { highWaterMark: 0 },
    );
    return new Response(body, {
      status: response.status,
      statusText: response.statusText,
      headers: response.headers,
    });
  };

  return { fetch: transportFetch, stats, awaitUsageSettled, cancelPending };
}

/**
 * Installs the broker fetch on the session's main agent loop. The wrapper
 * refuses any model other than the explicit one before the SDK's own dispatch
 * hook runs. The bootstrap disables the cache warmer and known auxiliary
 * triggers; streams outside the main loop are not covered by this wrapper,
 * which is why OS-level egress denial remains required.
 */
export function installBrokerTransport(
  session: AgentSession,
  expected: { readonly provider: string; readonly id: string },
  brokerFetch: FetchImpl,
): () => void {
  if (
    session.agent === undefined ||
    typeof session.agent.streamFn !== 'function'
  ) {
    throw new Error('SDK session does not expose a mutable agent.streamFn');
  }
  const original = session.agent.streamFn;
  session.agent.streamFn = (model, context, options) => {
    if (model.provider !== expected.provider || model.id !== expected.id) {
      throw new Error(
        `broker transport refused model ${model.provider}/${model.id}`,
      );
    }
    return original(model, context, { ...options, fetch: brokerFetch });
  };
  return () => {
    session.agent.streamFn = original;
  };
}

export interface BrokerSessionInput {
  /** Private Unix socket owned by the broker process. */
  readonly socketPath: string;
  /** Job-local SDK config directory. Never the operator's `~/.omp/agent`. */
  readonly agentDir: string;
  /** Job working directory; the session manager is in-memory. */
  readonly cwd: string;
  /** Explicitly resolved model; no pattern lookup or discovery follows. */
  readonly model: Model;
  /** Configured `provider/model[:effort]` selector, checked exactly. */
  readonly selector: string;
  readonly systemPrompt: string;
  readonly customTools?: readonly CustomTool[];
  readonly toolNames?: readonly string[];
  /**
   * Total main-loop dispatch cap and hard wire-attempt cap. Every validated
   * socket POST, including an SDK retry, consumes one attempt; a retry beyond
   * this count is refused before touching the socket. Defaults to one.
   */
  readonly maxRequests?: number;
  readonly wallTimeMs?: number;
}

export interface BrokerSession {
  readonly session: AgentSession;
  readonly model: Model;
  readonly transport: BrokerTransport;
  /** The job-isolated settings instance used by this session. */
  readonly settings: Settings;
  /** Main-loop dispatches counted by the SDK pre-dispatch hook. */
  dispatches(): number;
  /** Restores the stream function, disposes the session, closes the store. */
  close(): Promise<void>;
}

/**
 * Injectable lifecycle seams used only by cleanup tests. Production callers
 * omit these and the real SDK constructors are used.
 */
export interface BrokerSessionDeps {
  readonly createSettings?: () => Settings;
  readonly createSession?: (
    options: CreateAgentSessionOptions,
  ) => Promise<{ session: AgentSession }>;
  readonly createRegistry?: (
    auth: AuthStorage,
    settings: Settings,
  ) => ModelRegistry;
  readonly closeAuth?: (auth: AuthStorage) => void;
}

/**
 * Creates an isolated session for one explicit model. All SDK state that
 * would otherwise read the operator: auth storage, model registry, model
 * config, cache database, session manager, and settings directory is either
 * in-memory or rooted under the caller-supplied `agentDir`. Registry and
 * discovery fetches are refused, and the main agent loop's only transport is
 * the Unix socket broker. Auxiliary streams are disabled or restricted rather
 * than brokered, so an OS-level egress denial is still required.
 */
export async function createBrokerSession(
  input: BrokerSessionInput,
  deps: BrokerSessionDeps = {},
): Promise<BrokerSession> {
  assertAbsolutePath('agentDir', input.agentDir);
  assertAbsolutePath('cwd', input.cwd);
  assertAbsolutePath('socketPath', input.socketPath);
  if (input.agentDir === input.cwd) {
    // Not a security boundary by itself; kept explicit so the two roots stay
    // independently auditable in the job layout.
    throw new Error('agentDir and cwd must be separate directories');
  }

  const model = prepareBrokerModel(input.model);
  const selector = resolveBrokerSelector(input.selector, model);
  const evidenceTools = validateEvidenceTools(
    input.toolNames,
    input.customTools,
  );
  const maxRequests = input.maxRequests ?? 1;
  if (!Number.isInteger(maxRequests) || maxRequests < 1) {
    throw new Error('maxRequests must be a positive integer');
  }
  if (
    input.wallTimeMs !== undefined &&
    (!Number.isFinite(input.wallTimeMs) || input.wallTimeMs <= 0)
  ) {
    throw new Error('wallTimeMs must be a positive finite number');
  }

  const sdk = await import('@oh-my-pi/pi-coding-agent');
  const { AuthStorage, SqliteAuthCredentialStore } =
    await import('@oh-my-pi/pi-ai/auth-storage');
  const { Database } = await import('bun:sqlite');

  const auth = new AuthStorage(
    new SqliteAuthCredentialStore(new Database(':memory:')),
  );
  let authClosed = false;
  const closeAuth = (): void => {
    if (authClosed) return;
    authClosed = true;
    if (deps.closeAuth) deps.closeAuth(auth);
    else auth.close();
  };
  let handedOff = false;
  let session: AgentSession | undefined;
  let transport: BrokerTransport | undefined;
  try {
    // `Settings.init` is a process-global singleton and loads project settings
    // plus `PI_CONFIG_FILES`. The in-memory isolated factory neither installs
    // that singleton nor reads ambient files; the overrides below are the only
    // settings this session sees.
    const settings = deps.createSettings
      ? deps.createSettings()
      : sdk.Settings.isolated({
          'compaction.enabled': false,
          'autolearn.enabled': false,
          'contextPromotion.enabled': false,
          // These restrict auxiliary candidates; they do not disable judgment.
          // Auxiliary routes stay unbrokered, so they must not be triggered.
          'models.noJudge': true,
          'models.noSpotlight': true,
          // A text-only model must not trigger the SDK's independent vision-model
          // description request, which bypasses the broker transport.
          'images.describeForTextModels': false,
          'prewalk.enabled': false,
          'prewalk.auto': 'off',
          'task.autoParallel': 'off',
        });

    const registry = deps.createRegistry
      ? deps.createRegistry(auth, settings)
      : new sdk.ModelRegistry(auth, join(input.agentDir, 'models.yml'), {
          settings,
          ignoreLocalModelConfig: true,
          cacheDbPath: join(input.agentDir, 'models.db'),
          fetch: () => {
            throw new Error('broker session model discovery is disabled');
          },
        });
    // Prompt preflight calls the registry directly. Returning the sentinel is
    // truthy (so preflight passes) and suppresses Authorization on every SDK
    // credential path this session can still reach.
    Object.assign(registry, {
      getApiKey: async () => NO_AUTH_SENTINEL,
      getApiKeyWithCredentialForProvider: async () => ({
        apiKey: NO_AUTH_SENTINEL,
      }),
    });

    const activeTransport = createBrokerTransport({
      socketPath: input.socketPath,
      expectedModelId: model.id,
      maxWireRequests: maxRequests,
    });
    transport = activeTransport;
    let dispatches = 0;
    const options: CreateAgentSessionOptions = {
      cwd: input.cwd,
      agentDir: input.agentDir,
      settings,
      authStorage: auth,
      modelRegistry: registry,
      model,
      thinkingLevel:
        selector.thinkingLevel as CreateAgentSessionOptions['thinkingLevel'],
      rebindModelAfterDiscovery: false,
      disableModelFallback: true,
      disableServerSideFallback: true,
      getApiKey: () => NO_AUTH_SENTINEL,
      assertDispatchModel: (dispatch) => {
        if (dispatch.provider !== model.provider || dispatch.id !== model.id) {
          throw new Error('broker session dispatch model mismatch');
        }
        if (dispatches + 1 > maxRequests) {
          throw new Error('broker session main-loop dispatch limit exceeded');
        }
        dispatches += 1;
      },
      sessionManager: sdk.SessionManager.inMemory(input.cwd),
      bindProcessState: false,
      spawns: '',
      systemPrompt: input.systemPrompt,
      deadline:
        input.wallTimeMs === undefined
          ? undefined
          : Date.now() + input.wallTimeMs,
      disableExtensionDiscovery: true,
      enableMCP: false,
      enableLsp: false,
      excludeAgentsMd: true,
      noContextFiles: true,
      skills: [],
      rules: [],
      toolNames: evidenceTools.toolNames,
      restrictToolNames: true,
      allowRestrictedCustomTools: true,
      customTools: evidenceTools.customTools,
      // Both empty arrays are truthy in the SDK's options check, so explicit
      // emptiness suppresses ambient prompt-template and slash-command
      // discovery instead of falling back to project/user files.
      promptTemplates: [],
      slashCommands: [],
      cacheWarming: 'off',
      deferHintCompression: true,
      autoTitle: false,
    };

    const created = deps.createSession
      ? await deps.createSession(options)
      : await sdk.createAgentSession(options);
    const activeSession = created.session;
    session = activeSession;

    if (
      activeSession.model?.provider !== model.provider ||
      activeSession.model.id !== model.id
    ) {
      throw new Error('SDK session model does not match the explicit model');
    }
    const actualThinkingLevel = activeSession.thinkingLevel as
      string | undefined;
    const configuredThinkingLevel = activeSession.configuredThinkingLevel() as
      string | undefined;
    if (
      actualThinkingLevel !== selector.thinkingLevel ||
      configuredThinkingLevel !== selector.thinkingLevel
    ) {
      throw new Error(
        `SDK thinking level ${String(actualThinkingLevel)} (configured ${String(configuredThinkingLevel)}) does not match requested ${selector.thinkingLevel}`,
      );
    }

    const restore = installBrokerTransport(
      activeSession,
      { provider: model.provider, id: model.id },
      activeTransport.fetch,
    );

    let closed = false;
    handedOff = true;
    return {
      session: activeSession,
      model,
      transport: activeTransport,
      settings,
      dispatches: () => dispatches,
      close: async () => {
        if (closed) return;
        closed = true;
        try {
          restore();
          await activeTransport.cancelPending();
          await activeSession.dispose();
        } finally {
          closeAuth();
        }
      },
    };
  } catch (error) {
    if (transport !== undefined) {
      try {
        await transport.cancelPending();
      } catch {
        // Cleanup must not mask the construction error.
      }
    }
    if (session !== undefined) {
      try {
        await session.dispose();
      } catch {
        // Disposal failure must not prevent the auth store from closing or
        // mask the construction error that triggered this cleanup.
      }
    }
    throw error;
  } finally {
    if (!handedOff) closeAuth();
  }
}
