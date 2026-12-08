// Offline end-to-end tests: the actual pinned SDK talks only to a fake Unix
// socket, never to a provider or an operator credential store.
import {
  afterAll,
  afterEach,
  beforeEach,
  describe,
  expect,
  test,
  vi,
} from 'bun:test';
import { mkdirSync, mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { getBundledModel } from '@oh-my-pi/pi-catalog/models';
import type { EvidencePacket, ProviderJobRequest } from '../types';
import {
  awaitSettlementWithin,
  createBrokerEventAccounting,
  reconcileBrokerUsage,
  resolveBrokerSessionOutcome,
  runBrokerAccountedSession,
  runBrokerWorkerJob,
  type BrokerWorkerJob,
} from './omp-broker-worker';
import {
  createSessionEventAccounting,
  createSubmitState,
  finalizeWorkerResult,
  runAccountedSession,
  usageFromStatistics,
  type AccountedSession,
} from './omp-worker';
import type {
  AgentSessionEvent,
  UsageStatistics,
} from '@oh-my-pi/pi-coding-agent';

const root = mkdtempSync(join(tmpdir(), 'insights-broker-worker-'));
afterAll(() => rmSync(root, { recursive: true, force: true }));
const originalFetch = globalThis.fetch;
let escaped = 0;
beforeEach(() => {
  escaped = 0;
  globalThis.fetch = Object.assign(
    (() => {
      escaped += 1;
      throw new Error('unexpected network');
    }) as unknown as typeof fetch,
    { preconnect: originalFetch.preconnect },
  );
});
afterEach(() => {
  globalThis.fetch = originalFetch;
  expect(escaped).toBe(0);
});

const packet: EvidencePacket = {
  packetId: 'packet',
  taskKey: 'task',
  createdAtIso: '2026-01-01T00:00:00.000Z',
  priorAccepted: null,
  selectedDiff: [],
  sourceSnapshots: [
    {
      evidenceId: 'ev-001',
      content: 'Pinned source evidence.',
      lineRange: null,
      truncated: false,
    },
  ],
  metadataSubset: null,
  registrySubset: null,
  evidenceIndex: [
    {
      id: 'ev-001',
      kind: 'source-snapshot',
      revision: 'a'.repeat(40),
      path: 'src/main.ts',
      lineRange: null,
      sha256: 'b'.repeat(64),
      note: 'snapshot',
    },
  ],
  caps: {
    maxTotalBytes: 262144,
    maxSnapshotsPerPacket: 12,
    maxDiffEntriesPerPacket: 40,
    maxBytesPerSnapshot: 16384,
  },
  limitations: [],
};
const output = {
  kind: 'no-change',
  proposals: [],
  evidenceIds: ['ev-001'],
  requestedEvidence: [],
  uncertainty: { level: 'low', reasons: [] },
  noImpactReason: 'Evidence supports no change.',
  notes: null,
};
function request(): ProviderJobRequest {
  return {
    taskKey: packet.taskKey,
    role: 'extractor',
    instructions: 'Review the evidence.',
    envelope: {
      packetId: packet.packetId,
      taskKey: packet.taskKey,
      packetJson: JSON.stringify(packet),
    },
    outputSchemaDescription: 'Return a WorkerOutput.',
    limits: {
      maxRequests: 6,
      maxToolCalls: 4,
      maxOutputTokens: null,
      wallTimeMs: 30000,
    },
  };
}

type Turn = { name: string; arguments: unknown } | { text: string };
function fakeBroker(turns: Turn[], omittedUsage: number[] = []) {
  const socketPath = join(root, `${crypto.randomUUID().slice(0, 8)}.sock`);
  const requests: Array<{ headers: Headers; body: Record<string, unknown> }> =
    [];
  const server = Bun.serve({
    unix: socketPath,
    async fetch(req) {
      requests.push({
        headers: new Headers(req.headers),
        body: (await req.json()) as Record<string, unknown>,
      });
      const turn = turns[requests.length - 1] ?? { text: 'done' };
      const delta =
        'name' in turn
          ? {
              role: 'assistant',
              tool_calls: [
                {
                  index: 0,
                  id: `call_${requests.length}`,
                  type: 'function',
                  function: {
                    name: turn.name,
                    arguments: JSON.stringify(turn.arguments),
                  },
                },
              ],
            }
          : { role: 'assistant', content: turn.text };
      const event = (
        deltaValue: unknown,
        finish: string | null,
        usage?: unknown,
      ) =>
        `data: ${JSON.stringify({
          id: 'cmpl',
          object: 'chat.completion.chunk',
          created: 0,
          model: 'mistral-large-4',
          choices: [{ index: 0, delta: deltaValue, finish_reason: finish }],
          ...(usage ? { usage } : {}),
        })}\n\n`;
      const body =
        event(delta, null) +
        event(
          {},
          'name' in turn ? 'tool_calls' : 'stop',
          omittedUsage.includes(requests.length)
            ? undefined
            : { prompt_tokens: 7, completion_tokens: 2, total_tokens: 9 },
        ) +
        'data: [DONE]\n\n';
      return new Response(body, {
        headers: { 'content-type': 'text/event-stream' },
      });
    },
  });
  return { socketPath, requests, stop: () => server.stop(true) };
}
function job(socketPath: string): BrokerWorkerJob {
  const model = getBundledModel('mistral', 'mistral-large-4');
  if (!model) throw new Error('bundled Mistral model is missing');
  const base = join(root, crypto.randomUUID());
  const cwd = join(base, 'work');
  const agentDir = join(base, 'agent');
  mkdirSync(cwd, { recursive: true });
  mkdirSync(agentDir, { recursive: true });
  return {
    model,
    selector: 'mistral/mistral-large-4:off',
    socketPath,
    cwd,
    agentDir,
    request: request(),
    attended: true,
  };
}

function statistics(): UsageStatistics {
  return {
    input: 12,
    output: 6,
    cacheRead: 2,
    cacheWrite: 1,
    totalTokens: 21,
    orchestrationInput: 0,
    orchestrationOutput: 0,
    orchestrationCacheRead: 0,
    premiumRequests: 0,
    cost: 0,
    subagentCost: 0,
  };
}

describe('one-job broker worker', () => {
  test('broker usage treats cache buckets as non-additive and keeps cost unknown', () => {
    const accounting = createSessionEventAccounting();
    accounting.observe({
      type: 'message_end',
      message: {
        role: 'assistant',
        usage: {
          input: 10,
          output: 5,
          cacheRead: 7,
          cacheWrite: 3,
          totalTokens: 27,
          reasoningTokens: 0,
        },
        stopReason: 'stop',
      },
    } as unknown as AgentSessionEvent);
    const usage = usageFromStatistics(
      {
        input: 10,
        output: 5,
        cacheRead: 7,
        cacheWrite: 3,
        totalTokens: 27,
        cost: 1,
      },
      1,
      0,
      accounting.snapshot(),
    );
    expect(usage.costUnknown).toBe(false);
    const reconciled = reconcileBrokerUsage(
      usage,
      {
        usage: [
          {
            attempt: 1,
            httpStatus: 200,
            complete: true,
            outcome: 'complete',
            promptTokens: 20,
            completionTokens: 5,
            totalTokens: 25,
          },
        ],
        usageComplete: true,
      },
      false,
      null,
    );
    expect(reconciled.usage.inputTokens).toBe(20);
    expect(reconciled.usage.outputTokens).toBe(5);
    expect(reconciled.usage.totalTokens).toBe(27);
    // Not input + cacheRead + cacheWrite + output: cache is already included.
    expect(reconciled.usage.totalTokens).not.toBe(20 + 7 + 3 + 5);
    expect(reconciled.usage.costUsd).toBeNull();
    expect(reconciled.usage.costUnknown).toBe(true);
    expect(reconciled.usage.completeness).toBe('complete');
    expect(reconciled.failClosedError).toBeNull();
  });

  test('settlement cleanup bound interrupts a never-settling barrier', async () => {
    vi.useFakeTimers();
    try {
      const { promise: neverSettles } = Promise.withResolvers<void>();
      const pending = awaitSettlementWithin(neverSettles, { timeoutMs: 5000 });
      vi.advanceTimersByTime(5000);
      await expect(pending).resolves.toBe('interrupted');
    } finally {
      vi.useRealTimers();
    }
  });

  test('an abandoned response body is bounded and still closes the broker', async () => {
    vi.useFakeTimers();
    try {
      let closed = 0;
      const { promise: settlementStarted, resolve: markStarted } =
        Promise.withResolvers<void>();
      const { promise: neverSettles } = Promise.withResolvers<void>();
      const broker = {
        session: {
          async prompt() {
            return true;
          },
          async waitForRunEnd() {},
          subscribe() {
            return () => {};
          },
          sessionManager: { getUsageStatistics: statistics },
          async dispose() {},
        },
        transport: {
          awaitUsageSettled() {
            markStarted();
            return neverSettles;
          },
        },
        async close() {
          closed += 1;
        },
      };
      const accounting = createBrokerEventAccounting();
      const pending = runBrokerAccountedSession(broker, request(), accounting, {
        timeoutMs: 5000,
      });
      await settlementStarted;
      vi.advanceTimersByTime(5000);
      const run = await pending;
      expect(run.settlementInterrupted).toBe(true);
      expect(run.outcome.completed).toBe(true);
      expect(closed).toBe(1);
      const usage = usageFromStatistics(undefined, 1, 0, accounting.snapshot());
      const reconciled = reconcileBrokerUsage(
        usage,
        { usage: [], usageComplete: false },
        true,
        1000,
      );
      expect(reconciled.usage.completeness).toBe('lower-bound');
      expect(reconciled.usage.costUnknown).toBe(true);
      expect(reconciled.failClosedError).toContain('incomplete');
    } finally {
      vi.useRealTimers();
    }
  }, 1000);

  test('supervisor cancellation interrupts settlement and still closes the broker', async () => {
    const controller = new AbortController();
    let closed = 0;
    const { promise: settlementStarted, resolve: markStarted } =
      Promise.withResolvers<void>();
    const broker = {
      session: {
        async prompt() {
          return true;
        },
        async waitForRunEnd() {},
        subscribe() {
          return () => {};
        },
        sessionManager: { getUsageStatistics: statistics },
        async dispose() {},
      },
      transport: {
        awaitUsageSettled(options?: { signal?: AbortSignal }) {
          markStarted();
          const { promise, reject } = Promise.withResolvers<void>();
          options?.signal?.addEventListener(
            'abort',
            () => reject(new Error('settlement cancelled')),
            { once: true },
          );
          return promise;
        },
      },
      async close() {
        closed += 1;
      },
    };
    const accounting = createBrokerEventAccounting();
    const pending = runBrokerAccountedSession(broker, request(), accounting, {
      timeoutMs: 60_000,
      signal: controller.signal,
    });
    await settlementStarted;
    controller.abort();
    const run = await pending;
    expect(run.settlementInterrupted).toBe(true);
    expect(closed).toBe(1);
  }, 1000);

  test('recovered SDK retry permits submission, while final errors and aborts fail', async () => {
    const accounting = createBrokerEventAccounting();
    const state = createSubmitState();
    let listener: (event: AgentSessionEvent) => void = () => {};
    const session = {
      subscribe(callback: (event: AgentSessionEvent) => void) {
        listener = callback;
        return () => {};
      },
      async prompt() {
        for (const event of [
          {
            type: 'message_end',
            message: {
              role: 'assistant',
              stopReason: 'error',
              errorMessage: 'temporary error',
            },
          },
          { type: 'auto_retry_start', attempt: 1, maxAttempts: 2, delayMs: 0 },
          {
            type: 'message_end',
            message: { role: 'assistant', stopReason: 'toolUse' },
          },
          {
            type: 'message_end',
            message: { role: 'assistant', stopReason: 'stop' },
          },
        ])
          listener(event as unknown as AgentSessionEvent);
        state.submitted = true;
        state.output = output;
        return true;
      },
      async waitForRunEnd() {},
      sessionManager: { getUsageStatistics: () => undefined },
      async dispose() {},
    } as unknown as AccountedSession;
    const outcome = await runAccountedSession(
      session,
      'synthetic task',
      accounting,
    );
    const snapshot = accounting.snapshot();
    const recovered = resolveBrokerSessionOutcome(
      snapshot,
      accounting.lastStopReason(),
      outcome.completed,
      outcome.error,
    );
    const usage = usageFromStatistics(undefined, 3, 0, snapshot);
    const result = finalizeWorkerResult(
      request(),
      state,
      recovered.completed,
      recovered.error,
      recovered.observed,
      usage,
      null,
    );
    expect(result.status).toBe('completed');
    expect(JSON.parse(result.rawOutput!)).toEqual(output);
    for (const reason of ['error', 'aborted', 'toolUse', null]) {
      const failed = resolveBrokerSessionOutcome(snapshot, reason, true, null);
      expect(failed.completed).toBe(false);
      expect(
        finalizeWorkerResult(
          request(),
          state,
          failed.completed,
          failed.error,
          failed.observed,
          usage,
          null,
        ).rawOutput,
      ).toBeNull();
    }
  });

  test('a missing usage block preserves attended output as an explicit lower bound', async () => {
    const broker = fakeBroker(
      [
        { name: 'read_evidence', arguments: { evidenceId: 'ev-001' } },
        { name: 'submit_findings', arguments: { output } },
        { text: 'done' },
      ],
      [2],
    );
    try {
      const result = await runBrokerWorkerJob(job(broker.socketPath));
      expect(result.status).toBe('completed');
      expect(JSON.parse(result.rawOutput!)).toEqual(output);
      expect(result.usage.completeness).toBe('lower-bound');
      expect(result.usage.costUsd).toBeNull();
      expect(result.usage.costUnknown).toBe(true);
      expect(result.usage.outputTokens).toBeGreaterThanOrEqual(4);
    } finally {
      broker.stop();
    }
  });

  test('a numeric ceiling fails closed if any response omits usage', async () => {
    const broker = fakeBroker(
      [{ name: 'submit_findings', arguments: { output } }, { text: 'done' }],
      [1],
    );
    try {
      const base = job(broker.socketPath);
      const result = await runBrokerWorkerJob({
        ...base,
        attended: false,
        request: {
          ...base.request,
          limits: { ...base.request.limits, maxOutputTokens: 1000 },
        },
      });
      expect(result.status).toBe('failed');
      expect(result.rawOutput).toBeNull();
      expect(result.error).toContain('usage is incomplete');
      expect(result.usage.completeness).toBe('lower-bound');
      expect(result.usage.costUnknown).toBe(true);
    } finally {
      broker.stop();
    }
  });

  test('runs evidence and submission tools across real SDK turns', async () => {
    const broker = fakeBroker([
      { name: 'read_evidence', arguments: { evidenceId: 'ev-001' } },
      { name: 'submit_findings', arguments: { output } },
      { text: 'done' },
    ]);
    try {
      const result = await runBrokerWorkerJob(job(broker.socketPath));
      expect(result.status).toBe('completed');
      expect(result.terminal).toBe(true);
      expect(JSON.parse(result.rawOutput!)).toEqual(output);
      expect(result.usage.requests).toBe(3);
      expect(result.usage.toolCalls).toBe(1);
      expect(result.usage.totalTokens).toBeGreaterThanOrEqual(27);
      expect(result.usage.inputTokens).toBeGreaterThanOrEqual(21);
      expect(result.usage.outputTokens).toBeGreaterThanOrEqual(6);
      expect(result.usage.costUsd).toBeNull();
      expect(result.usage.costUnknown).toBe(true);
      expect(result.usage.completeness).toBe('complete');
      expect(broker.requests).toHaveLength(3);
      expect(JSON.stringify(broker.requests[1]!.body.messages)).toContain(
        'Pinned source evidence.',
      );
      expect(JSON.stringify(broker.requests[1]!.body.messages)).toContain(
        'ev-001',
      );
      expect(
        broker.requests.every(
          ({ headers, body }) =>
            !headers.has('authorization') &&
            !Object.hasOwn(body, 'max_tokens') &&
            !Object.hasOwn(body, 'max_completion_tokens'),
        ),
      ).toBe(true);
      expect(escaped).toBe(0);
    } finally {
      broker.stop();
    }
  });

  test('does not fabricate completion when the model does not submit', async () => {
    const broker = fakeBroker([{ text: 'finished without a submission' }]);
    try {
      const result = await runBrokerWorkerJob(job(broker.socketPath));
      expect(result.status).toBe('failed');
      expect(result.rawOutput).toBeNull();
      expect(result.error).toContain('never called submit_findings');
      expect(result.usage.requests).toBeGreaterThanOrEqual(1);
      expect(result.usage.costUnknown).toBe(true);
    } finally {
      broker.stop();
    }
  });

  test('rejects malformed submission without treating it as accepted', async () => {
    const broker = fakeBroker([
      { name: 'submit_findings', arguments: { output: { kind: 'no-change' } } },
      { text: 'done' },
    ]);
    try {
      const result = await runBrokerWorkerJob(job(broker.socketPath));
      expect(result.status).toBe('failed');
      expect(result.rawOutput).toBeNull();
      expect(JSON.stringify(broker.requests[1]!.body.messages)).toContain(
        'missing field',
      );
    } finally {
      broker.stop();
    }
  });

  test('a dispatch limit after submission never turns an incomplete run into success', async () => {
    const broker = fakeBroker([
      { name: 'read_evidence', arguments: { evidenceId: 'ev-001' } },
      { name: 'submit_findings', arguments: { output } },
      { text: 'done' },
    ]);
    try {
      const base = job(broker.socketPath);
      const result = await runBrokerWorkerJob({
        ...base,
        request: {
          ...base.request,
          limits: { ...base.request.limits, maxRequests: 2 },
        },
      });
      expect(result.status).toBe('failed');
      expect(result.rawOutput).toBeNull();
      expect(result.usage.requests).toBeGreaterThanOrEqual(2);
      expect(result.usage.costUnknown).toBe(true);
      expect(broker.requests).toHaveLength(2);
    } finally {
      broker.stop();
    }
  });

  test('enforces a non-attended post-turn output ceiling', async () => {
    const broker = fakeBroker([
      { name: 'submit_findings', arguments: { output } },
      { text: 'done' },
    ]);
    try {
      const base = job(broker.socketPath);
      const result = await runBrokerWorkerJob({
        ...base,
        attended: false,
        request: {
          ...base.request,
          limits: { ...base.request.limits, maxOutputTokens: 1 },
        },
      });
      expect(result.status).toBe('failed');
      expect(result.rawOutput).toBeNull();
      expect(result.error).toContain('output token limit');
    } finally {
      broker.stop();
    }
  });

  test('refuses an inexact selector and unattended null ceiling before dispatch', async () => {
    const broker = fakeBroker([]);
    try {
      const base = job(broker.socketPath);
      const selector = await runBrokerWorkerJob({
        ...base,
        selector: 'mistral/other:off',
      });
      expect(selector.status).toBe('failed');
      expect(selector.resolvedModel).toBeNull();
      expect(selector.usage.requests).toBe(0);
      const unattended = await runBrokerWorkerJob({ ...base, attended: false });
      expect(unattended.status).toBe('failed');
      expect(unattended.error).toContain('ceiling');
      expect(broker.requests).toHaveLength(0);
    } finally {
      broker.stop();
    }
  });
});
