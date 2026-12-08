// Offline end-to-end proof for the attended broker provider.
//
// The real pinned SDK and the real broker server run against a private Unix
// socket. The broker's only upstream is an injected fake fetch returning
// synthetic SSE; no operator credential, provider URL, or TCP connection is
// used. The sandbox runner executes the real entry in-process, and the probe
// is a synthetic restricted result.

import {
  afterAll,
  afterEach,
  beforeEach,
  describe,
  expect,
  test,
} from 'bun:test';
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import type {
  EvidencePacket,
  ProviderJobRequest,
  ReviewConfig,
} from '../types';
import { getBundledModel } from '@oh-my-pi/pi-catalog/models';
import {
  closeModelCache,
  writeModelCache,
} from '@oh-my-pi/pi-catalog/model-cache';
import type { AuthStorage } from '@oh-my-pi/pi-coding-agent/session/auth-storage';
import {
  createAttendedBrokerProvider,
  resolveCachedMistralModel,
  selectAttendedMistralCredential,
  type AttendedBrokerProviderDeps,
} from './attended-broker-provider';
import { BROKER_ENTRY_RESULT_FILE, runBrokerEntry } from './omp-broker-entry';
import type { LinuxHandoffOptions } from './linux-handoff';
import type {
  BrokerSandboxProbeOptions,
  BrokerSandboxWorkerPlan,
} from './sandbox-profile-broker';

const root = mkdtempSync(join(tmpdir(), 'insights-attended-provider-'));
afterAll(() => rmSync(root, { recursive: true, force: true }));

const SYNTHETIC_KEY = 'synthetic-attended-test-key';
const MODEL_ID = 'mistral-large-4';
const SELECTOR = `mistral/${MODEL_ID}:off`;
const AUTHORIZATION = {
  kind: 'operator-attended-benchmark' as const,
  authorizedAtIso: '2026-01-01T00:00:00.000Z',
};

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
      wallTimeMs: 30_000,
    },
  };
}

function config(
  overrides: Partial<ReviewConfig['provider']> = {},
): ReviewConfig {
  return {
    schemaVersion: 1,
    datasetPath: join(root, 'insights'),
    manifestPath: join(root, 'insights/historical/backfill-manifest.json'),
    storagePath: join(root, 'state/review.sqlite'),
    provider: {
      kind: 'omp',
      roles: {
        extractor: { selector: SELECTOR },
        analyst: { selector: SELECTOR },
        reviewer: { selector: SELECTOR },
      },
      workDir: join(root, 'work'),
      ...overrides,
    },
    limits: {
      concurrency: 1,
      maxTasksPerRun: 1,
      maxRequestsPerAttempt: 6,
      maxToolCallsPerAttempt: 4,
      maxInputTokensPerRequest: 1000,
      maxOutputTokensPerRequest: 500,
      maxCostUsdPerRun: null,
      maxRetriesPerTask: 0,
      wallTimeMsPerRun: 30_000,
      wallTimeMsPerAttempt: 30_000,
      reviewSampling: { rate: 0, seed: 'seed' },
    },
    benchmarkGate: null,
    apply: { allowedPaths: [] },
  };
}

interface UpstreamRequest {
  url: string;
  headers: Record<string, string>;
  body: Record<string, unknown>;
}

function fakeUpstream(): {
  fetch: typeof globalThis.fetch;
  requests: UpstreamRequest[];
} {
  const requests: UpstreamRequest[] = [];
  const fetchImpl = (async (
    input: RequestInfo | URL,
    init?: RequestInit,
  ): Promise<Response> => {
    const url =
      typeof input === 'string'
        ? input
        : input instanceof URL
          ? input.href
          : input.url;
    const body = JSON.parse(String(init?.body ?? '{}')) as Record<
      string,
      unknown
    >;
    const headers: Record<string, string> = {};
    new Headers(init?.headers).forEach((value, name) => {
      headers[name] = value;
    });
    requests.push({ url, headers, body });
    const toolTurn = requests.length === 1;
    const deltaEvent = (delta: unknown, finish: string | null) =>
      `data: ${JSON.stringify({
        id: 'cmpl',
        object: 'chat.completion.chunk',
        created: 0,
        model: MODEL_ID,
        choices: [{ index: 0, delta, finish_reason: finish }],
        ...(finish === null
          ? {}
          : {
              usage: {
                prompt_tokens: 7,
                completion_tokens: 2,
                total_tokens: 9,
              },
            }),
      })}\n\n`;
    const delta = toolTurn
      ? {
          role: 'assistant',
          tool_calls: [
            {
              index: 0,
              id: 'call_1',
              type: 'function',
              function: {
                name: 'submit_findings',
                arguments: JSON.stringify({ output }),
              },
            },
          ],
        }
      : { role: 'assistant', content: 'done' };
    const bodyText =
      deltaEvent(delta, null) +
      deltaEvent({}, toolTurn ? 'tool_calls' : 'stop') +
      'data: [DONE]\n\n';
    return new Response(bodyText, {
      status: 200,
      headers: { 'content-type': 'text/event-stream' },
    });
  }) as typeof globalThis.fetch;
  return { fetch: fetchImpl, requests };
}

function fakeCredential(state: {
  closed: number;
}): NonNullable<AttendedBrokerProviderDeps['resolveCredential']> {
  return () => ({
    apiKey: SYNTHETIC_KEY,
    close() {
      state.closed += 1;
    },
  });
}

function restrictedProbe(
  calls: BrokerSandboxProbeOptions[],
): NonNullable<AttendedBrokerProviderDeps['probeSandbox']> {
  return (options) => {
    calls.push(options);
    return {
      status: 'restricted',
      checks: [],
      failures: [],
      limitations: [],
    };
  };
}

function entryRunner(
  calls: BrokerSandboxWorkerPlan[],
  captures: { job?: string; result?: string; credentialClosedAtRun?: number },
  credentialState: { closed: number },
): NonNullable<AttendedBrokerProviderDeps['runSandboxedWorker']> {
  return async (plan) => {
    calls.push(plan);
    captures.credentialClosedAtRun = credentialState.closed;
    captures.job = readFileSync(join(plan.jobDir, 'job.json'), 'utf8');
    await runBrokerEntry(plan.jobDir);
    captures.result = readFileSync(
      join(plan.jobDir, BROKER_ENTRY_RESULT_FILE),
      'utf8',
    );
    return {
      exitCode: 0,
      signal: null,
      timedOut: false,
      cancelled: false,
      error: null,
    };
  };
}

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

describe('attended broker provider', () => {
  test('Linux handoff receives a credential-free attended job and dedicated broker group', async () => {
    const credentialState = { closed: 0 };
    let closed = false;
    let group: number | undefined;
    const captured: LinuxHandoffOptions[] = [];
    const provider = await createAttendedBrokerProvider(
      config(),
      AUTHORIZATION,
      {
        brokerParentDirectory: root,
        resolveModel: () => ({
          ...getBundledModel('mistral', MODEL_ID),
          headers: { Authorization: `Bearer ${SYNTHETIC_KEY}` },
        }),
        resolveCredential: fakeCredential(credentialState),
        startBroker: async (options) => {
          group = options.workerGroup?.gid;
          return {
            socketPath: '/synthetic/broker.sock',
            async close() {
              closed = true;
            },
          };
        },
        linuxHandoff: {
          sudoPath: '/trusted/sudo',
          runtimePath: '/trusted/bun',
          handoffEntryPath: '/trusted/handoff.ts',
          guardPath: '/trusted/guard',
          codeRoot: '/trusted/code',
          workerEntryPath: '/trusted/code/entry.ts',
          workerUid: 1201,
          workerGid: 1301,
        },
        runLinuxHandoff: async (options) => {
          captured.push(options);
          expect(credentialState.closed).toBe(1);
          return {
            termination: {
              code: 0,
              signal: null,
              stdout: '',
              stderr: '',
              timedOut: false,
              cancelled: false,
              error: null,
            },
            result: {
              status: 'completed',
              terminal: true,
              rawOutput: JSON.stringify(output),
              usage: { requests: 1 },
            },
          };
        },
      },
    );
    const result = await provider.run(request());
    await provider.dispose();
    expect(group).toBe(1301);
    expect(captured[0]?.brokerSocketPath).toBe('/synthetic/broker.sock');
    expect(captured[0]?.job.attended).toBe(true);
    expect(JSON.stringify(captured[0]?.job)).not.toContain(SYNTHETIC_KEY);
    expect(result.status).toBe('completed');
    expect(JSON.parse(result.rawOutput!)).toEqual(output);
    expect(closed).toBe(true);
  });

  test('Linux deadline aborts the handoff and closes its broker', async () => {
    let aborted = false;
    let closed = false;
    const provider = await createAttendedBrokerProvider(
      config(),
      AUTHORIZATION,
      {
        brokerParentDirectory: root,
        resolveModel: () => getBundledModel('mistral', MODEL_ID),
        resolveCredential: fakeCredential({ closed: 0 }),
        startBroker: async () => ({
          socketPath: '/synthetic/broker.sock',
          async close() {
            closed = true;
          },
        }),
        linuxHandoff: {
          sudoPath: '/trusted/sudo',
          runtimePath: '/trusted/bun',
          handoffEntryPath: '/trusted/handoff.ts',
          guardPath: '/trusted/guard',
          codeRoot: '/trusted/code',
          workerEntryPath: '/trusted/code/entry.ts',
          workerUid: 1201,
          workerGid: 1301,
        },
        runLinuxHandoff: (options) => {
          const { promise, reject } = Promise.withResolvers<never>();
          options.signal!.addEventListener(
            'abort',
            () => {
              aborted = true;
              reject(new Error('cancelled'));
            },
            { once: true },
          );
          return promise;
        },
      },
    );
    const job = request();
    job.limits.wallTimeMs = 10;
    const result = await provider.run(job);
    await provider.dispose();
    expect(result.status).toBe('cancelled');
    expect(aborted).toBe(true);
    expect(closed).toBe(true);
  });

  test('actual SDK reaches only the broker socket and completes one smoke job', async () => {
    const upstream = fakeUpstream();
    const credentialState = { closed: 0 };
    const probeCalls: BrokerSandboxProbeOptions[] = [];
    const runCalls: BrokerSandboxWorkerPlan[] = [];
    const captures: {
      job?: string;
      result?: string;
      credentialClosedAtRun?: number;
    } = {};
    const provider = await createAttendedBrokerProvider(
      config(),
      AUTHORIZATION,
      {
        upstreamFetch: upstream.fetch,
        resolveModel: () => ({
          ...getBundledModel('mistral', MODEL_ID),
          headers: { Authorization: `Bearer ${SYNTHETIC_KEY}` },
        }),
        resolveCredential: fakeCredential(credentialState),
        probeSandbox: restrictedProbe(probeCalls),
        runSandboxedWorker: entryRunner(runCalls, captures, credentialState),
      },
    );
    const result = await provider.run(request());
    await provider.dispose();

    expect(result.status).toBe('completed');
    expect(result.terminal).toBe(true);
    expect(result.error).toBeNull();
    expect(JSON.parse(result.rawOutput!)).toEqual(output);
    expect(result.resolvedModel).toEqual({
      role: 'extractor',
      selector: SELECTOR,
      modelId: `mistral/${MODEL_ID}`,
      usedFallback: false,
    });
    expect(result.usage.completeness).toBe('complete');

    // The only real call is the broker's upstream fetch.
    expect(upstream.requests.length).toBeGreaterThanOrEqual(2);
    const first = upstream.requests[0]!;
    expect(first.url).toBe('https://api.mistral.ai/v1/chat/completions');
    expect(first.headers['authorization']).toBe(`Bearer ${SYNTHETIC_KEY}`);
    expect(first.headers['user-agent']).toBe(
      'mistral-client-python/Mistral-Vibe/3.1.5',
    );
    expect(first.body['model']).toBe(MODEL_ID);
    expect(first.body['max_tokens']).toBeUndefined();
    expect(first.body['max_completion_tokens']).toBeUndefined();
    expect(
      (first.body['metadata'] as Record<string, unknown>)['call_source'],
    ).toBe('vibe_code');

    // Credential database is closed before the worker starts.
    expect(captures.credentialClosedAtRun).toBe(1);
    expect(probeCalls).toHaveLength(1);
    expect(runCalls).toHaveLength(1);
    const probe = probeCalls[0]!;
    const run = runCalls[0]!;
    expect(probe.profile).toBe(run.profile);
    expect(probe.brokerSocketPath).toBe(run.brokerSocketPath);
    expect(probe.profile).toContain('(deny default)');
    expect(probe.profile).toContain(
      `(allow network-outbound (remote unix-socket (path "${run.brokerSocketPath}")))`,
    );
    expect(probe.profile).not.toMatch(/\(allow\s+network-outbound\s*\)/);

    // The worker input/output never contain the credential or OMP home.
    expect(captures.job).toBeDefined();
    expect(captures.result).toBeDefined();
    expect(captures.job).not.toContain(SYNTHETIC_KEY);
    expect(captures.result).not.toContain(SYNTHETIC_KEY);
    expect(captures.job).not.toContain('authorization');
    expect(captures.job).not.toContain('api.mistral.ai');
    expect(captures.job).toContain('"attended":true');

    // Job, broker directory, and temporary files are gone.
    expect(existsSync(run.jobDir)).toBe(false);
    expect(existsSync(run.brokerSocketPath)).toBe(false);
  });

  test('a fake Unix broker sees only the socket request, never the credential', async () => {
    const brokerDirectory = join(root, 'broker');
    mkdirSync(brokerDirectory, { recursive: true });
    const socketPath = join(
      brokerDirectory,
      `fake-broker-${crypto.randomUUID().slice(0, 8)}.sock`,
    );
    let brokerRequests = 0;
    const brokerHeaders: Record<string, string>[] = [];
    const brokerBodies: Record<string, unknown>[] = [];
    const server = Bun.serve({
      unix: socketPath,
      async fetch(req) {
        brokerRequests += 1;
        const headers: Record<string, string> = {};
        req.headers.forEach((value, name) => {
          headers[name] = value;
        });
        brokerHeaders.push(headers);
        brokerBodies.push((await req.json()) as Record<string, unknown>);
        const toolTurn = brokerRequests === 1;
        const event = (delta: unknown, finish: string | null) =>
          `data: ${JSON.stringify({
            id: 'cmpl',
            object: 'chat.completion.chunk',
            created: 0,
            model: MODEL_ID,
            choices: [{ index: 0, delta, finish_reason: finish }],
            ...(finish === null
              ? {}
              : {
                  usage: {
                    prompt_tokens: 5,
                    completion_tokens: 1,
                    total_tokens: 6,
                  },
                }),
          })}\n\n`;
        const delta = toolTurn
          ? {
              role: 'assistant',
              tool_calls: [
                {
                  index: 0,
                  id: 'call_1',
                  type: 'function',
                  function: {
                    name: 'submit_findings',
                    arguments: JSON.stringify({ output }),
                  },
                },
              ],
            }
          : { role: 'assistant', content: 'done' };
        return new Response(
          event(delta, null) +
            event({}, toolTurn ? 'tool_calls' : 'stop') +
            'data: [DONE]\n\n',
          { headers: { 'content-type': 'text/event-stream' } },
        );
      },
    });
    const credentialState = { closed: 0 };
    const captures: {
      job?: string;
      result?: string;
      credentialClosedAtRun?: number;
    } = {};
    try {
      const provider = await createAttendedBrokerProvider(
        config(),
        AUTHORIZATION,
        {
          resolveModel: () => getBundledModel('mistral', MODEL_ID),
          resolveCredential: fakeCredential(credentialState),
          startBroker: async () => ({
            socketPath,
            async close() {
              server.stop(true);
            },
          }),
          probeSandbox: () => ({
            status: 'restricted',
            checks: [],
            failures: [],
            limitations: [],
          }),
          runSandboxedWorker: entryRunner([], captures, credentialState),
        },
      );
      const result = await provider.run(request());
      await provider.dispose();
      expect(result.status).toBe('completed');
      expect(JSON.parse(result.rawOutput!)).toEqual(output);
      expect(brokerRequests).toBe(2);
      for (const headers of brokerHeaders) {
        expect(headers['authorization']).toBeUndefined();
        expect(headers['x-api-key']).toBeUndefined();
        expect(headers['cookie']).toBeUndefined();
      }
      for (const body of brokerBodies) {
        expect(body['model']).toBe(MODEL_ID);
        expect(body['stream']).toBe(true);
      }
      expect(captures.job).not.toContain(SYNTHETIC_KEY);
      expect(captures.result).not.toContain(SYNTHETIC_KEY);
    } finally {
      server.stop(true);
    }
  });

  test('a failed sandbox probe refuses before any worker or upstream call', async () => {
    const upstream = fakeUpstream();
    const credentialState = { closed: 0 };
    const runCalls: BrokerSandboxWorkerPlan[] = [];
    const provider = await createAttendedBrokerProvider(
      config(),
      AUTHORIZATION,
      {
        upstreamFetch: upstream.fetch,
        resolveModel: () => getBundledModel('mistral', MODEL_ID),
        resolveCredential: fakeCredential(credentialState),
        startBroker: async ({ parentDirectory }) => {
          const directory = join(parentDirectory, 'synthetic-broker');
          mkdirSync(directory, { recursive: true });
          return {
            socketPath: join(directory, 'broker.sock'),
            async close() {
              rmSync(directory, { recursive: true, force: true });
            },
          };
        },
        probeSandbox: () => ({
          status: 'failed',
          checks: [],
          failures: ['tcp was reachable'],
          limitations: [],
        }),
        runSandboxedWorker: async (plan) => {
          runCalls.push(plan);
          return {
            exitCode: 0,
            signal: null,
            timedOut: false,
            cancelled: false,
            error: null,
          };
        },
      },
    );
    const result = await provider.run(request());
    await provider.dispose();
    expect(result.status).toBe('failed');
    expect(result.error).toContain('broker sandbox probe did not pass');
    expect(result.rawOutput).toBeNull();
    expect(runCalls).toEqual([]);
    expect(upstream.requests).toEqual([]);
    expect(credentialState.closed).toBe(1);
  });

  test('wall time aborts the shared signal and returns a cancelled result', async () => {
    const credentialState = { closed: 0 };
    let cancelled = false;
    let jobDir: string | undefined;
    const provider = await createAttendedBrokerProvider(
      config(),
      AUTHORIZATION,
      {
        resolveModel: () => getBundledModel('mistral', MODEL_ID),
        resolveCredential: fakeCredential(credentialState),
        startBroker: async ({ parentDirectory }) => {
          const directory = join(parentDirectory, 'synthetic-broker');
          mkdirSync(directory, { recursive: true });
          return {
            socketPath: join(directory, 'broker.sock'),
            async close() {
              rmSync(directory, { recursive: true, force: true });
            },
          };
        },
        probeSandbox: () => ({
          status: 'restricted',
          checks: [],
          failures: [],
          limitations: [],
        }),
        runSandboxedWorker: (plan) => {
          jobDir = plan.jobDir;
          const { promise, resolve } = Promise.withResolvers<{
            exitCode: number | null;
            signal: NodeJS.Signals | null;
            timedOut: boolean;
            cancelled: boolean;
            error: string | null;
          }>();
          plan.signal?.addEventListener('abort', () => {
            cancelled = true;
            resolve({
              exitCode: null,
              signal: null,
              timedOut: false,
              cancelled: true,
              error: null,
            });
          });
          return promise;
        },
      },
    );
    const narrowed = request();
    narrowed.limits.wallTimeMs = 50;
    const result = await provider.run(narrowed);
    await provider.dispose();
    expect(cancelled).toBe(true);
    expect(result.status).toBe('cancelled');
    expect(result.terminal).toBe(false);
    expect(result.rawOutput).toBeNull();
    expect(jobDir).toBeDefined();
    expect(existsSync(jobDir!)).toBe(false);
    expect(credentialState.closed).toBe(1);
  });

  test('factory rejects non-attended authorization and non-omp configs', async () => {
    await expect(
      createAttendedBrokerProvider(config(), {
        kind: 'operator-attended-benchmark',
        authorizedAtIso: 'not-a-date',
      }),
    ).rejects.toThrow('operator attendance');
    await expect(
      createAttendedBrokerProvider(
        { ...config(), provider: { ...config().provider, kind: 'fake' } },
        AUTHORIZATION,
      ),
    ).rejects.toThrow('requires an omp config');
  });

  test('missing offline model fails without reading credentials', async () => {
    let credentialReads = 0;
    const provider = await createAttendedBrokerProvider(
      config({
        roles: {
          extractor: { selector: 'mistral/not-a-bundled-model:off' },
          analyst: { selector: SELECTOR },
          reviewer: { selector: SELECTOR },
        },
      }),
      AUTHORIZATION,
      {
        resolveModel: () => undefined,
        resolveCredential: () => {
          credentialReads += 1;
          return { apiKey: SYNTHETIC_KEY, close() {} };
        },
      },
    );
    const result = await provider.run(request());
    await provider.dispose();
    expect(result.status).toBe('failed');
    expect(result.error).toContain('offline cache');
    expect(credentialReads).toBe(0);
  });
});

describe('offline model cache resolution', () => {
  test('resolves a custom cached model that is not in the bundled catalog', async () => {
    const agentDir = mkdtempSync(join(root, 'agent-cache-'));
    const cacheDbPath = join(agentDir, 'models.db');
    const base = getBundledModel('mistral', MODEL_ID);
    expect(base).toBeDefined();
    const customId = 'synthetic-cache-only-model';
    expect(getBundledModel('mistral', customId) as unknown).toBeUndefined();
    const custom = {
      ...base!,
      id: customId,
      name: 'Cached custom Mistral model',
    };
    writeModelCache(
      'mistral',
      Date.now(),
      [custom],
      true,
      'synthetic-test',
      cacheDbPath,
    );
    try {
      const resolved = await resolveCachedMistralModel(
        `mistral/${customId}:high`,
        { agentDir, cacheDbPath },
      );
      expect(resolved?.provider).toBe('mistral');
      expect(resolved?.id).toBe(customId);
      expect(resolved?.api).toBe('openai-completions');
    } finally {
      closeModelCache();
    }
  });

  test('fails closed when the offline cache is absent', async () => {
    const agentDir = mkdtempSync(join(root, 'agent-missing-'));
    const resolved = await resolveCachedMistralModel(
      'mistral/deepseek-v4-1-flash-1017:high',
      { agentDir },
    );
    expect(resolved).toBeUndefined();
  });
});

describe('selectAttendedMistralCredential', () => {
  function storageWith(rows: unknown[]): AuthStorage {
    return {
      credentials: {
        list: () => rows,
      },
    } as unknown as AuthStorage;
  }

  function row(
    id: number,
    overrides: Record<string, unknown> = {},
  ): Record<string, unknown> {
    return {
      id,
      provider: 'mistral',
      credential: {
        type: 'api_key',
        key: `synthetic-key-${id}`,
        source: 'login',
      },
      disabledCause: null,
      ...overrides,
    };
  }

  test('selects exactly one enabled login API key', () => {
    const selected = selectAttendedMistralCredential(storageWith([row(7)]));
    expect(selected).toEqual({
      apiKey: 'synthetic-key-7',
      credentialId: 7,
      billing: 'unverified',
    });
  });

  test('refuses zero, multiple, disabled, and non-login rows', () => {
    expect(() => selectAttendedMistralCredential(storageWith([]))).toThrow(
      'exactly one enabled login API key',
    );
    expect(() =>
      selectAttendedMistralCredential(storageWith([row(1), row(2)])),
    ).toThrow('found 2');
    expect(() =>
      selectAttendedMistralCredential(
        storageWith([row(1, { disabledCause: 'revoked' })]),
      ),
    ).toThrow('found 0');
    expect(() =>
      selectAttendedMistralCredential(
        storageWith([
          row(1, {
            credential: {
              type: 'api_key',
              key: 'synthetic-key',
              source: 'config',
            },
          }),
        ]),
      ),
    ).toThrow('found 0');
    expect(() =>
      selectAttendedMistralCredential(
        storageWith([
          row(1, {
            credential: { type: 'oauth', access: 'synthetic', refresh: 'x' },
          }),
        ]),
      ),
    ).toThrow('found 0');
  });

  test('rejects duplicate storage rows for the selected id', () => {
    const storage = {
      credentials: {
        list: () => [row(1), row(1)],
      },
    } as unknown as AuthStorage;
    expect(() => selectAttendedMistralCredential(storage)).toThrow('found 2');
  });
});
