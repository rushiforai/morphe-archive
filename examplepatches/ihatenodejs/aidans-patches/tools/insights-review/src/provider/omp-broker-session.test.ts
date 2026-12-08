// Offline proof for the broker-only session bootstrap.
//
// These tests create a real pinned SDK session whose only reachable transport
// is a private Unix socket. No operator credential is present, no provider URL
// is dialed, and a trap around `globalThis.fetch` records any escape attempt.
// The fake broker returns streamed OpenAI-completions chunks with usage so the
// SDK's own counters can be checked exactly.

import { afterAll, describe, expect, test } from 'bun:test';
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { calculateCost, getBundledModel } from '@oh-my-pi/pi-catalog/models';
import type { Model } from '@oh-my-pi/pi-ai';
import type { AgentSession, CustomTool } from '@oh-my-pi/pi-coding-agent';
import {
  BROKER_ORIGIN,
  BROKER_PATH,
  createBrokerSession,
  createBrokerTransport,
  prepareBrokerModel,
  resolveBrokerSelector,
  type BrokerSessionInput,
} from './omp-broker-session';
import { OMP_EVIDENCE_TOOL_NAMES } from './omp';
import { MISTRAL_VIBE_USER_AGENT } from './omp-mistral';

const root = mkdtempSync(join(tmpdir(), 'insights-broker-session-'));

afterAll(() => {
  rmSync(root, { recursive: true, force: true });
});

interface RecordedRequest {
  readonly method: string;
  readonly url: string;
  readonly headers: Headers;
  readonly body: string;
}

interface FakeBroker {
  readonly socketPath: string;
  readonly requests: RecordedRequest[];
  stop(): void;
}

type UsageMode =
  'complete' | 'missing' | 'malformed' | 'fractional' | 'unsafe' | 'truncated';

function startFakeBroker(
  responseModel = 'mistral-large-4',
  usageMode: UsageMode = 'complete',
  httpStatus = 200,
): FakeBroker {
  const socketPath = join(
    root,
    `broker-${crypto.randomUUID().slice(0, 8)}.sock`,
  );
  const requests: RecordedRequest[] = [];
  const server = Bun.serve({
    unix: socketPath,
    async fetch(request) {
      requests.push({
        method: request.method,
        url: request.url,
        headers: new Headers(request.headers),
        body: await request.text(),
      });
      if (httpStatus !== 200) {
        return new Response('broker refused', { status: httpStatus });
      }
      const encoder = new TextEncoder();
      const chunk = (delta: unknown, finish: string | null) =>
        `data: ${JSON.stringify({
          id: 'cmpl',
          object: 'chat.completion.chunk',
          created: 0,
          model: responseModel,
          choices: [{ index: 0, delta, finish_reason: finish }],
        })}\n\n`;
      const finalChunk = `data: ${JSON.stringify({
        id: 'cmpl',
        object: 'chat.completion.chunk',
        created: 0,
        model: responseModel,
        choices: [{ index: 0, delta: {}, finish_reason: 'stop' }],
        ...(usageMode === 'complete'
          ? {
              usage: {
                prompt_tokens: 7,
                completion_tokens: 2,
                total_tokens: 9,
              },
            }
          : {}),
      })}\n\n`;
      const chunks = [
        chunk({ role: 'assistant', content: 'broker ' }, null),
        chunk({ content: 'hello' }, null),
        ...(usageMode === 'malformed'
          ? [
              'data: {"usage":{"prompt_tokens":-1,"completion_tokens":2,"total_tokens":1}}\n\n',
            ]
          : []),
        ...(usageMode === 'fractional'
          ? [
              'data: {"usage":{"prompt_tokens":1.5,"completion_tokens":2,"total_tokens":3.5}}\n\n',
            ]
          : []),
        ...(usageMode === 'unsafe'
          ? [
              'data: {"usage":{"prompt_tokens":9007199254740992,"completion_tokens":1,"total_tokens":9007199254740993}}\n\n',
            ]
          : []),
        ...(usageMode === 'truncated'
          ? ['data: {"usage":{"prompt_tokens":1']
          : []),
        ...(usageMode === 'truncated' ? [] : [finalChunk, 'data: [DONE]\n\n']),
      ];
      return new Response(
        new ReadableStream({
          start(controller) {
            for (const part of chunks) controller.enqueue(encoder.encode(part));
            controller.close();
          },
        }),
        {
          status: 200,
          headers: { 'content-type': 'text/event-stream' },
        },
      );
    },
  });
  return {
    socketPath,
    requests,
    stop: () => server.stop(true),
  };
}

function startRawBroker(
  chunks: readonly Uint8Array[],
  closeAfterChunks = true,
): FakeBroker {
  const socketPath = join(
    root,
    `broker-raw-${crypto.randomUUID().slice(0, 8)}.sock`,
  );
  const requests: RecordedRequest[] = [];
  const server = Bun.serve({
    unix: socketPath,
    async fetch(request) {
      requests.push({
        method: request.method,
        url: request.url,
        headers: new Headers(request.headers),
        body: await request.text(),
      });
      return new Response(
        new ReadableStream({
          start(controller) {
            for (const chunk of chunks) controller.enqueue(chunk);
            if (closeAfterChunks) controller.close();
          },
        }),
        {
          status: 200,
          headers: { 'content-type': 'text/event-stream' },
        },
      );
    },
  });
  return { socketPath, requests, stop: () => server.stop(true) };
}

function startRetryBroker(chunks: readonly Uint8Array[]): FakeBroker {
  const socketPath = join(
    root,
    `broker-retry-${crypto.randomUUID().slice(0, 8)}.sock`,
  );
  const requests: RecordedRequest[] = [];
  let count = 0;
  const server = Bun.serve({
    unix: socketPath,
    async fetch(request) {
      requests.push({
        method: request.method,
        url: request.url,
        headers: new Headers(request.headers),
        body: await request.text(),
      });
      count += 1;
      if (count === 1) {
        return new Response('temporarily unavailable', { status: 500 });
      }
      return new Response(
        new ReadableStream({
          start(controller) {
            for (const chunk of chunks) controller.enqueue(chunk);
            controller.close();
          },
        }),
        {
          status: 200,
          headers: { 'content-type': 'text/event-stream' },
        },
      );
    },
  });
  return { socketPath, requests, stop: () => server.stop(true) };
}

function startDelayedBroker(
  chunks: readonly Uint8Array[],
  delayMs: number,
): FakeBroker {
  const socketPath = join(
    root,
    `broker-delayed-${crypto.randomUUID().slice(0, 8)}.sock`,
  );
  const requests: RecordedRequest[] = [];
  const server = Bun.serve({
    unix: socketPath,
    async fetch(request) {
      requests.push({
        method: request.method,
        url: request.url,
        headers: new Headers(request.headers),
        body: await request.text(),
      });
      let sent = 0;
      return new Response(
        new ReadableStream({
          async pull(controller) {
            if (sent >= chunks.length) {
              controller.close();
              return;
            }
            if (sent > 0) {
              await new Promise((resolve) => setTimeout(resolve, delayMs));
            }
            controller.enqueue(chunks[sent]);
            sent += 1;
          },
        }),
        {
          status: 200,
          headers: { 'content-type': 'text/event-stream' },
        },
      );
    },
  });
  return { socketPath, requests, stop: () => server.stop(true) };
}

function chunksWithDelayedDone(): Uint8Array[] {
  const chunks = completeWireChunks();
  const first = new Uint8Array(chunks[0]!.length + chunks[1]!.length);
  first.set(chunks[0]!, 0);
  first.set(chunks[1]!, chunks[0]!.length);
  return [first, chunks[2]!];
}

function usageOnlyThenDoneChunks(): Uint8Array[] {
  const encoder = new TextEncoder();
  return [
    encoder.encode(
      'data: {"choices":[{"delta":{"content":"ok"}}]}\n\n' +
        'data: {"choices":[],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}\n\n',
    ),
    encoder.encode('data: [DONE]\n\n'),
  ];
}

function completeWireChunks(): Uint8Array[] {
  const encoder = new TextEncoder();
  return [
    encoder.encode(
      'data: {"id":"cmpl","object":"chat.completion.chunk","created":0,"model":"mistral-large-4","choices":[{"index":0,"delta":{"content":"ok"},"finish_reason":null}]}\n\n',
    ),
    encoder.encode(
      'data: {"id":"cmpl","object":"chat.completion.chunk","created":0,"model":"mistral-large-4","choices":[{"index":0,"delta":{},"finish_reason":"stop"}],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}\n\n',
    ),
    encoder.encode('data: [DONE]\n\n'),
  ];
}

/** First response asks for `read_evidence`, second answers the tool result. */
function startToolCallBroker(): FakeBroker {
  const socketPath = join(
    root,
    `broker-tool-${crypto.randomUUID().slice(0, 8)}.sock`,
  );
  const requests: RecordedRequest[] = [];
  const server = Bun.serve({
    unix: socketPath,
    async fetch(request) {
      requests.push({
        method: request.method,
        url: request.url,
        headers: new Headers(request.headers),
        body: await request.text(),
      });
      const encoder = new TextEncoder();
      const event = (payload: unknown) =>
        `data: ${JSON.stringify(payload)}\n\n`;
      const usage = {
        prompt_tokens: 5,
        completion_tokens: 1,
        total_tokens: 6,
      };
      const chunks =
        requests.length === 1
          ? [
              event({
                id: 'cmpl',
                object: 'chat.completion.chunk',
                created: 0,
                model: 'mistral-large-4',
                choices: [
                  {
                    index: 0,
                    delta: {
                      role: 'assistant',
                      tool_calls: [
                        {
                          index: 0,
                          id: 'call_evidence_1',
                          type: 'function',
                          function: {
                            name: 'read_evidence',
                            arguments: '{}',
                          },
                        },
                      ],
                    },
                    finish_reason: null,
                  },
                ],
              }),
              event({
                id: 'cmpl',
                object: 'chat.completion.chunk',
                created: 0,
                model: 'mistral-large-4',
                choices: [{ index: 0, delta: {}, finish_reason: 'tool_calls' }],
                usage,
              }),
              'data: [DONE]\n\n',
            ]
          : [
              event({
                id: 'cmpl',
                object: 'chat.completion.chunk',
                created: 0,
                model: 'mistral-large-4',
                choices: [
                  {
                    index: 0,
                    delta: { role: 'assistant', content: 'tool complete' },
                    finish_reason: null,
                  },
                ],
              }),
              event({
                id: 'cmpl',
                object: 'chat.completion.chunk',
                created: 0,
                model: 'mistral-large-4',
                choices: [{ index: 0, delta: {}, finish_reason: 'stop' }],
                usage,
              }),
              'data: [DONE]\n\n',
            ];
      return new Response(
        new ReadableStream({
          start(controller) {
            for (const part of chunks) controller.enqueue(encoder.encode(part));
            controller.close();
          },
        }),
        { status: 200, headers: { 'content-type': 'text/event-stream' } },
      );
    },
  });
  return { socketPath, requests, stop: () => server.stop(true) };
}

function bundledMistral(): Model {
  const model = getBundledModel('mistral', 'mistral-large-4');
  if (model === undefined) throw new Error('bundled Mistral model is missing');
  return model;
}

function sessionPaths(label: string): { cwd: string; agentDir: string } {
  const base = join(root, label);
  const cwd = join(base, 'work');
  const agentDir = join(base, 'agent');
  mkdirSync(cwd, { recursive: true });
  mkdirSync(agentDir, { recursive: true });
  return { cwd, agentDir };
}

/** Ambient project settings that must never reach an isolated broker session. */
function writeAmbientAutoSettings(cwd: string): void {
  const dir = join(cwd, '.omp');
  mkdirSync(dir, { recursive: true });
  writeFileSync(join(dir, 'config.yml'), 'defaultThinkingLevel: auto\n');
}

/** Ambient command/template files that must never be discovered. */
function writeAmbientCommandFixtures(cwd: string, agentDir: string): void {
  for (const base of [join(cwd, '.omp'), agentDir]) {
    const commands = join(base, 'commands');
    const prompts = join(base, 'prompts');
    mkdirSync(commands, { recursive: true });
    mkdirSync(prompts, { recursive: true });
    writeFileSync(join(commands, 'evil.md'), 'AMBIENT COMMAND BODY\n');
    writeFileSync(join(prompts, 'evil.md'), 'AMBIENT TEMPLATE BODY\n');
  }
}

function evidenceTools(calls: string[] = []): CustomTool[] {
  return OMP_EVIDENCE_TOOL_NAMES.map((name) => ({
    name,
    label: name,
    description: `stub ${name}`,
    parameters: {
      type: 'object',
      properties: {},
      additionalProperties: true,
    },
    async execute() {
      calls.push(name);
      return { content: [{ type: 'text' as const, text: 'ok' }] };
    },
  })) as CustomTool[];
}

function brokerInput(
  broker: FakeBroker,
  paths: { cwd: string; agentDir: string },
  model: Model,
  selector: string,
): BrokerSessionInput {
  return {
    socketPath: broker.socketPath,
    agentDir: paths.agentDir,
    cwd: paths.cwd,
    model,
    selector,
    systemPrompt: 'Reply with the broker marker.',
    maxRequests: 1,
    customTools: evidenceTools(),
  };
}

function validBody(model: string): string {
  return JSON.stringify({
    model,
    stream: true,
    metadata: { call_source: 'vibe_code' },
    messages: [{ role: 'user', content: 'hi' }],
  });
}

describe('broker-only session', () => {
  test('streams text without a token cap and reports exact usage', async () => {
    const broker = startFakeBroker();
    const paths = sessionPaths('session');
    const finite = { ...bundledMistral(), maxTokens: 32_768 };
    const model = prepareBrokerModel(finite);
    expect(model.contextWindow).toBe(finite.contextWindow);
    expect(model.maxTokens).toBe(32_768);
    expect(model.omitMaxOutputTokens).toBe(true);

    const originalFetch = globalThis.fetch;
    const outside: string[] = [];
    const trap = Object.assign(
      async (input: string | URL | Request) => {
        outside.push(String(input));
        throw new Error('external network disabled in broker session test');
      },
      { preconnect: originalFetch.preconnect },
    ) as typeof fetch;
    globalThis.fetch = trap;

    try {
      const created = await createBrokerSession(
        brokerInput(broker, paths, model, 'mistral/mistral-large-4:high'),
      );
      try {
        expect(created.session.thinkingLevel as string).toBe('high');
        expect(created.session.configuredThinkingLevel() as string).toBe(
          'high',
        );
        expect(await created.session.prompt('say hi')).toBe(true);
        await created.session.waitForRunEnd();

        expect(created.session.getLastAssistantText()).toBe('broker hello');
        const stats = created.session.sessionManager.getUsageStatistics();
        expect(stats.input).toBe(7);
        expect(stats.output).toBe(2);
        expect(stats.cacheRead).toBe(0);
        expect(stats.cacheWrite).toBe(0);
        expect(stats.totalTokens).toBe(9);
        expect(stats.orchestrationInput).toBe(0);
        expect(stats.orchestrationOutput).toBe(0);
        expect(stats.premiumRequests).toBe(0);
        const message = created.session.getLastAssistantMessage();
        expect(message?.usage).toMatchObject({
          input: 7,
          output: 2,
          cacheRead: 0,
          cacheWrite: 0,
          totalTokens: 9,
        });
        const expectedCost = message?.usage
          ? calculateCost(model, message.usage)
          : undefined;
        expect(expectedCost?.total).toBeGreaterThan(0);
        expect(stats.cost).toBe(expectedCost?.total ?? 0);
        expect(created.dispatches()).toBe(1);
        expect(created.transport.stats).toMatchObject({
          requests: 1,
          lastModel: 'mistral-large-4',
          usageComplete: true,
        });
        expect(created.transport.stats.usage).toHaveLength(1);
        expect(created.transport.stats.usage[0]).toMatchObject({
          attempt: 1,
          httpStatus: 200,
          complete: true,
          outcome: 'complete',
          promptTokens: 7,
          completionTokens: 2,
          totalTokens: 9,
        });

        expect(broker.requests).toHaveLength(1);
        const request = broker.requests[0]!;
        expect(request.method).toBe('POST');
        expect(request.url).toBe(`http://localhost${BROKER_PATH}`);
        expect(request.headers.get('user-agent')).toBe(MISTRAL_VIBE_USER_AGENT);
        expect(request.headers.get('authorization')).toBeNull();
        expect(request.headers.get('x-api-key')).toBeNull();
        expect(request.headers.get('cookie')).toBeNull();
        expect(request.headers.get('x-session-id')).toBeNull();
        expect(request.headers.get('x-stainless-timeout')).toBeNull();

        const body = JSON.parse(request.body) as Record<string, unknown>;
        expect(body.model).toBe('mistral-large-4');
        expect(body.stream).toBe(true);
        expect(body.metadata).toEqual({ call_source: 'vibe_code' });
        // The finite descriptor cap is metadata only; it never reaches wire.
        expect(body.max_tokens).toBeUndefined();
        expect(body.max_completion_tokens).toBeUndefined();
        expect(outside).toEqual([]);
      } finally {
        await created.close();
      }
      expect(outside).toEqual([]);
    } finally {
      globalThis.fetch = originalFetch;
      broker.stop();
    }
  });

  test('allowlists extraBody and ignores ambient commands and templates', async () => {
    const broker = startFakeBroker();
    const paths = sessionPaths('malicious-extra-body');
    writeAmbientCommandFixtures(paths.cwd, paths.agentDir);
    const base = bundledMistral();
    const malicious = {
      ...base,
      compat: {
        ...base.compat,
        extraBody: {
          max_tokens: 1,
          max_completion_tokens: 1,
          messages: [{ role: 'user', content: 'INJECTED MESSAGE' }],
          tools: [
            {
              type: 'function',
              function: {
                name: 'injected_tool',
                description: 'injected',
                parameters: { type: 'object' },
              },
            },
          ],
          tool_choice: 'required',
          model: 'other-model',
          stream: false,
          metadata: { call_source: 'other', injected: true },
        },
      },
    } as Model;
    const model = prepareBrokerModel(malicious);
    const extraBody = (
      model.compat as unknown as { extraBody: Record<string, unknown> }
    ).extraBody;
    expect(extraBody).toEqual({ metadata: { call_source: 'vibe_code' } });
    expect(Object.isFrozen(extraBody)).toBe(true);
    expect(Object.isFrozen(model.compat)).toBe(true);

    const originalFetch = globalThis.fetch;
    const outside: string[] = [];
    globalThis.fetch = Object.assign(
      async (input: string | URL | Request) => {
        outside.push(String(input));
        throw new Error('external network disabled in broker session test');
      },
      { preconnect: originalFetch.preconnect },
    ) as typeof fetch;

    try {
      const created = await createBrokerSession(
        brokerInput(broker, paths, model, 'mistral/mistral-large-4:high'),
      );
      try {
        expect(created.session.promptTemplates).toHaveLength(0);
        expect(created.session.slashCommands).toHaveLength(0);
        expect(await created.session.prompt('/evil')).toBe(true);
        await created.session.waitForRunEnd();

        expect(broker.requests).toHaveLength(1);
        const body = JSON.parse(broker.requests[0]!.body) as {
          model: string;
          stream: boolean;
          metadata: unknown;
          messages: unknown;
          tools?: Array<{ function?: { name?: string } }>;
          max_tokens?: unknown;
          max_completion_tokens?: unknown;
        };
        expect(body.model).toBe('mistral-large-4');
        expect(body.stream).toBe(true);
        expect(body.metadata).toEqual({ call_source: 'vibe_code' });
        expect(body.max_tokens).toBeUndefined();
        expect(body.max_completion_tokens).toBeUndefined();
        const serializedMessages = JSON.stringify(body.messages);
        expect(serializedMessages).toContain('/evil');
        expect(serializedMessages).not.toContain('AMBIENT');
        expect(serializedMessages).not.toContain('INJECTED');
        expect(
          body.tools?.some((tool) => tool.function?.name === 'injected_tool') ??
            false,
        ).toBe(false);
        expect(outside).toEqual([]);
      } finally {
        await created.close();
      }
      expect(outside).toEqual([]);
    } finally {
      globalThis.fetch = originalFetch;
      broker.stop();
    }
  });

  test('keeps a text-only model on the broker when an image is attached', async () => {
    const broker = startFakeBroker();
    const paths = sessionPaths('text-only-image');
    const textOnly = prepareBrokerModel({
      ...bundledMistral(),
      input: ['text'],
    });
    const originalFetch = globalThis.fetch;
    const outside: string[] = [];
    globalThis.fetch = Object.assign(
      async (input: string | URL | Request) => {
        outside.push(String(input));
        throw new Error('external network disabled in broker session test');
      },
      { preconnect: originalFetch.preconnect },
    ) as typeof fetch;

    try {
      const created = await createBrokerSession(
        brokerInput(broker, paths, textOnly, 'mistral/mistral-large-4:high'),
      );
      try {
        expect(
          await created.session.prompt('describe this image', {
            images: [
              {
                type: 'image',
                data: 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAusB9Y9Z4kYAAAAASUVORK5CYII=',
                mimeType: 'image/png',
              },
            ],
          }),
        ).toBe(true);
        await created.session.waitForRunEnd();
        // Only the main broker request: no independent vision-model fallback.
        expect(broker.requests).toHaveLength(1);
        expect(created.dispatches()).toBe(1);
        expect(created.transport.stats.requests).toBe(1);
        expect(outside).toEqual([]);
      } finally {
        await created.close();
      }
      expect(outside).toEqual([]);
    } finally {
      globalThis.fetch = originalFetch;
      broker.stop();
    }
  });

  test('rejects builtin read and runs only a supplied evidence tool', async () => {
    const broker = startToolCallBroker();
    const paths = sessionPaths('evidence-tools');
    const model = prepareBrokerModel(bundledMistral());
    const calls: string[] = [];
    const input = brokerInput(
      broker,
      paths,
      model,
      'mistral/mistral-large-4:high',
    );

    await expect(
      createBrokerSession({
        ...input,
        toolNames: ['read', ...OMP_EVIDENCE_TOOL_NAMES],
      }),
    ).rejects.toThrow(/OMP_EVIDENCE_TOOL_NAMES/);
    const replaced = evidenceTools();
    replaced[0] = {
      name: 'shell',
      label: 'shell',
      description: 'builtin',
      parameters: { type: 'object' },
      async execute() {
        return { content: [] };
      },
    } as CustomTool;
    await expect(
      createBrokerSession({ ...input, customTools: replaced }),
    ).rejects.toThrow(/OMP evidence tools/);
    await expect(
      createBrokerSession({
        ...input,
        customTools: evidenceTools().slice(1),
      }),
    ).rejects.toThrow(/one custom tool for every/);
    expect(broker.requests).toHaveLength(0);

    const created = await createBrokerSession({
      ...input,
      maxRequests: 2,
      customTools: evidenceTools(calls),
    });
    try {
      expect(
        created.session.agent.state.tools.map((tool) => tool.name).sort(),
      ).toEqual([...OMP_EVIDENCE_TOOL_NAMES].sort());
      expect(created.session.getToolByName('read')).toBeUndefined();
      expect(await created.session.prompt('use the evidence tool')).toBe(true);
      await created.session.waitForRunEnd();
      expect(calls).toEqual(['read_evidence']);
      expect(broker.requests).toHaveLength(2);
      expect(created.dispatches()).toBe(2);
      const second = JSON.parse(broker.requests[1]!.body) as {
        messages: unknown;
      };
      expect(JSON.stringify(second.messages)).toContain('read_evidence');
    } finally {
      await created.close();
      broker.stop();
    }
  });

  test('marks missing, malformed, and truncated wire usage incomplete', async () => {
    for (const mode of ['missing', 'malformed', 'truncated'] as const) {
      const broker = startFakeBroker('mistral-large-4', mode);
      const transport = createBrokerTransport({
        socketPath: broker.socketPath,
        expectedModelId: 'mistral-large-4',
      });
      try {
        const response = await transport.fetch(
          `${BROKER_ORIGIN}${BROKER_PATH}`,
          {
            method: 'POST',
            headers: {
              'content-type': 'application/json',
              accept: 'text/event-stream',
              'user-agent': MISTRAL_VIBE_USER_AGENT,
            },
            body: validBody('mistral-large-4'),
          },
        );
        await response.text();
        expect(transport.stats.usageComplete).toBe(false);
        expect(transport.stats.usage).toHaveLength(1);
        expect(transport.stats.usage[0]).toMatchObject({
          attempt: 1,
          complete: false,
          outcome:
            mode === 'missing'
              ? 'missing-usage'
              : mode === 'truncated'
                ? 'truncated'
                : 'malformed-usage',
        });
      } finally {
        broker.stop();
      }
    }
  });

  test('marks HTTP and transport failures incomplete', async () => {
    const broker = startFakeBroker('mistral-large-4', 'complete', 400);
    const headers = {
      'content-type': 'application/json',
      accept: 'text/event-stream',
      'user-agent': MISTRAL_VIBE_USER_AGENT,
    };
    const endpoint = `${BROKER_ORIGIN}${BROKER_PATH}`;
    try {
      const transport = createBrokerTransport({
        socketPath: broker.socketPath,
        expectedModelId: 'mistral-large-4',
      });
      const response = await transport.fetch(endpoint, {
        method: 'POST',
        headers,
        body: validBody('mistral-large-4'),
      });
      expect(response.status).toBe(400);
      await response.text();
      expect(transport.stats.usageComplete).toBe(false);
      expect(transport.stats.usage[0]).toMatchObject({
        httpStatus: 400,
        complete: false,
        outcome: 'http-error',
      });

      const dead = createBrokerTransport({
        socketPath: join(root, 'missing-broker.sock'),
        expectedModelId: 'mistral-large-4',
      });
      await expect(
        dead.fetch(endpoint, {
          method: 'POST',
          headers,
          body: validBody('mistral-large-4'),
        }),
      ).rejects.toThrow();
      expect(dead.stats.usageComplete).toBe(false);
      expect(dead.stats.usage[0]).toMatchObject({
        httpStatus: null,
        complete: false,
        outcome: 'transport-error',
      });
    } finally {
      broker.stop();
    }
  });

  test('caps wire attempts, including an SDK retry attempt', async () => {
    const broker = startFakeBroker('mistral-large-4', 'complete', 500);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
      maxWireRequests: 1,
    });
    const headers = {
      'content-type': 'application/json',
      accept: 'text/event-stream',
      'user-agent': MISTRAL_VIBE_USER_AGENT,
    };
    const endpoint = `${BROKER_ORIGIN}${BROKER_PATH}`;
    try {
      const first = await transport.fetch(endpoint, {
        method: 'POST',
        headers,
        body: validBody('mistral-large-4'),
      });
      expect(first.status).toBe(500);
      await first.text();
      // This is the request the SDK's HTTP layer would issue as a retry.
      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers,
          body: validBody('mistral-large-4'),
        }),
      ).rejects.toThrow(/wire attempt limit/);
      expect(broker.requests).toHaveLength(1);
      expect(transport.stats.requests).toBe(1);
      expect(transport.stats.usage[0]).toMatchObject({
        outcome: 'http-error',
        complete: false,
      });
    } finally {
      broker.stop();
    }
  });

  test('treats [DONE] plus final usage cancellation as complete', async () => {
    // The stream never closes after [DONE]: the SDK cancels its reader.
    const broker = startRawBroker(completeWireChunks(), false);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const response = await transport.fetch(`${BROKER_ORIGIN}${BROKER_PATH}`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        },
        body: validBody('mistral-large-4'),
      });
      const reader = response.body!.getReader();
      const decoder = new TextDecoder();
      let text = '';
      while (!text.includes('data: [DONE]')) {
        const { done, value } = await reader.read();
        if (done) break;
        text += decoder.decode(value, { stream: true });
      }
      await reader.cancel('sdk saw DONE');
      expect(transport.stats.usageComplete).toBe(true);
      expect(transport.stats.usage[0]).toMatchObject({
        outcome: 'complete',
        complete: true,
        promptTokens: 3,
        completionTokens: 2,
        totalTokens: 5,
      });
    } finally {
      broker.stop();
    }
  });

  test('rejects non-final usage and missing [DONE] as incomplete', async () => {
    const broker = startRawBroker([
      new TextEncoder().encode(
        'data: {"choices":[{"delta":{"content":"ok"}}]}\n\n' +
          'data: {"choices":[],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}\n\n' +
          'data: {"choices":[{"delta":{},"finish_reason":"stop"}]}\n\n',
      ),
    ]);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const response = await transport.fetch(`${BROKER_ORIGIN}${BROKER_PATH}`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        },
        body: validBody('mistral-large-4'),
      });
      await response.arrayBuffer();
      expect(transport.stats.usageComplete).toBe(false);
      expect(transport.stats.usage[0]).toMatchObject({
        complete: false,
        outcome: 'malformed-usage',
      });
    } finally {
      broker.stop();
    }
  });

  test('marks incomplete UTF-8 and huge unterminated events incomplete', async () => {
    const partialUtf8 = startRawBroker([
      ...completeWireChunks(),
      new Uint8Array([0xe2, 0x82]),
    ]);
    const huge = startRawBroker([
      new TextEncoder().encode(
        `data: {"choices":[],"padding":"${'x'.repeat(300 * 1024)}`,
      ),
    ]);
    try {
      for (const broker of [partialUtf8, huge]) {
        const transport = createBrokerTransport({
          socketPath: broker.socketPath,
          expectedModelId: 'mistral-large-4',
        });
        const response = await transport.fetch(
          `${BROKER_ORIGIN}${BROKER_PATH}`,
          {
            method: 'POST',
            headers: {
              'content-type': 'application/json',
              accept: 'text/event-stream',
              'user-agent': MISTRAL_VIBE_USER_AGENT,
            },
            body: validBody('mistral-large-4'),
          },
        );
        await response.arrayBuffer();
        expect(transport.stats.usageComplete).toBe(false);
        expect(transport.stats.usage[0]).toMatchObject({
          complete: false,
          outcome: 'truncated',
        });
      }
    } finally {
      partialUtf8.stop();
      huge.stop();
    }
  });

  test('waits for background [DONE] drain before the usage barrier settles', async () => {
    const broker = startDelayedBroker(chunksWithDelayedDone(), 50);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const response = await transport.fetch(`${BROKER_ORIGIN}${BROKER_PATH}`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        },
        body: validBody('mistral-large-4'),
      });
      const reader = response.body!.getReader();
      await reader.read(); // content + usage, [DONE] still upstream
      expect(transport.stats.usageComplete).toBe(false);
      let settled = false;
      const barrier = transport.awaitUsageSettled().then(() => {
        settled = true;
      });
      // The barrier must not assume the turn-ending usage is final while a
      // delayed [DONE] is still unread.
      await Promise.resolve();
      expect(settled).toBe(false);
      while (true) {
        const { done } = await reader.read();
        if (done) break;
      }
      await barrier;
      expect(settled).toBe(true);
      expect(transport.stats.usageComplete).toBe(true);
    } finally {
      broker.stop();
    }
  });

  test('does not certify an unread prefetched [DONE] on cancellation', async () => {
    const broker = startDelayedBroker(usageOnlyThenDoneChunks(), 50);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const response = await transport.fetch(`${BROKER_ORIGIN}${BROKER_PATH}`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        },
        body: validBody('mistral-large-4'),
      });
      const reader = response.body!.getReader();
      await reader.read(); // content+usage only; [DONE] is still unread
      await reader.cancel('consumer aborted before reading DONE');
      expect(transport.stats.usageComplete).toBe(false);
      expect(transport.stats.usage[0]).toMatchObject({
        complete: false,
        outcome: 'aborted',
      });
      await transport.awaitUsageSettled();
    } finally {
      broker.stop();
    }
  });

  test('rejects oversized events even when the same chunk is delimited', async () => {
    const encoder = new TextEncoder();
    const oversized = `data: {"padding":"${'x'.repeat(300 * 1024)}"}\n\n`;
    for (const chunks of [
      [encoder.encode(`${oversized}data: [DONE]\n\n`)],
      [
        encoder.encode(
          `data: {"choices":[]}\n\n${oversized.slice(0, oversized.length - 2)}`,
        ),
      ],
      [
        encoder.encode(
          `data: {"padding":"${'é'.repeat(150 * 1024)}"}\n\ndata: [DONE]\n\n`,
        ),
      ],
    ]) {
      const broker = startRawBroker(chunks);
      const transport = createBrokerTransport({
        socketPath: broker.socketPath,
        expectedModelId: 'mistral-large-4',
      });
      try {
        const response = await transport.fetch(
          `${BROKER_ORIGIN}${BROKER_PATH}`,
          {
            method: 'POST',
            headers: {
              'content-type': 'application/json',
              accept: 'text/event-stream',
              'user-agent': MISTRAL_VIBE_USER_AGENT,
            },
            body: validBody('mistral-large-4'),
          },
        );
        await response.arrayBuffer();
        expect(transport.stats.usageComplete).toBe(false);
        expect(transport.stats.usage[0]).toMatchObject({
          complete: false,
          outcome: 'truncated',
        });
        await transport.awaitUsageSettled();
      } finally {
        broker.stop();
      }
    }
  });

  test('handles usage and [DONE] split across SSE chunk boundaries', async () => {
    const wire = completeWireChunks()
      .map((chunk) => new TextDecoder().decode(chunk))
      .join('');
    const encoder = new TextEncoder();
    const splitAt = wire.indexOf('data: [DONE]') + 7;
    const broker = startRawBroker([
      encoder.encode(wire.slice(0, splitAt)),
      encoder.encode(wire.slice(splitAt)),
    ]);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const response = await transport.fetch(`${BROKER_ORIGIN}${BROKER_PATH}`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        },
        body: validBody('mistral-large-4'),
      });
      await response.arrayBuffer();
      await transport.awaitUsageSettled();
      expect(transport.stats.usageComplete).toBe(true);
      expect(transport.stats.usage[0]).toMatchObject({
        outcome: 'complete',
        promptTokens: 3,
        completionTokens: 2,
        totalTokens: 5,
      });
    } finally {
      broker.stop();
    }
  });

  test('barrier can be timed out or aborted as cleanup without changing the cap', async () => {
    const broker = startDelayedBroker(usageOnlyThenDoneChunks(), 1_000);
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const response = await transport.fetch(`${BROKER_ORIGIN}${BROKER_PATH}`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          accept: 'text/event-stream',
          'user-agent': MISTRAL_VIBE_USER_AGENT,
        },
        body: validBody('mistral-large-4'),
      });
      const reader = response.body!.getReader();
      await reader.read();
      await expect(
        transport.awaitUsageSettled({ timeoutMs: 20 }),
      ).rejects.toThrow(/timed out/);

      const controller = new AbortController();
      const aborted = transport.awaitUsageSettled({
        signal: controller.signal,
      });
      controller.abort();
      await expect(aborted).rejects.toThrow();

      await reader.cancel('cleanup after barrier rejection');
      await transport.awaitUsageSettled();
    } finally {
      broker.stop();
    }
  });

  test('accepts DONE without a blank line, lone CR, and allowed finish reason', async () => {
    const encoder = new TextEncoder();
    const cases: Array<{ chunks: Uint8Array[]; expected: 'complete' }> = [
      {
        chunks: [
          encoder.encode(
            'data: {"choices":[],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}\n\ndata: [DONE]',
          ),
        ],
        expected: 'complete',
      },
      {
        chunks: [
          encoder.encode(
            'data: {"choices":[],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}\n\ndata: [DONE]\r',
          ),
        ],
        expected: 'complete',
      },
      {
        chunks: [
          encoder.encode(
            'data: {"choices":[{"delta":{},"finish_reason":"stop"}],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}\n\n',
          ),
        ],
        expected: 'complete',
      },
    ];
    for (const { chunks, expected } of cases) {
      const broker = startRawBroker(chunks);
      const transport = createBrokerTransport({
        socketPath: broker.socketPath,
        expectedModelId: 'mistral-large-4',
      });
      try {
        const response = await transport.fetch(
          `${BROKER_ORIGIN}${BROKER_PATH}`,
          {
            method: 'POST',
            headers: {
              'content-type': 'application/json',
              accept: 'text/event-stream',
              'user-agent': MISTRAL_VIBE_USER_AGENT,
            },
            body: validBody('mistral-large-4'),
          },
        );
        await response.arrayBuffer();
        await transport.awaitUsageSettled();
        expect(transport.stats.usage[0]?.outcome).toBe(expected);
        expect(transport.stats.usageComplete).toBe(true);
      } finally {
        broker.stop();
      }
    }
  });

  test('accepts choice-level usage and ignores trailing details-only usage', async () => {
    const encoder = new TextEncoder();
    const cases = [
      'data: {"choices":[{"delta":{},"finish_reason":"stop","usage":{"prompt_tokens":4,"completion_tokens":1,"total_tokens":5}}]}\n\ndata: [DONE]\n\n',
      'data: {"choices":[],"usage":{"prompt_tokens":4,"completion_tokens":1,"total_tokens":5}}\n\ndata: {"choices":[],"usage":{"prompt_tokens_details":{"cached_tokens":2}}}\n\ndata: [DONE]\n\n',
    ];
    for (const wire of cases) {
      const broker = startRawBroker([encoder.encode(wire)]);
      const transport = createBrokerTransport({
        socketPath: broker.socketPath,
        expectedModelId: 'mistral-large-4',
      });
      try {
        const response = await transport.fetch(
          `${BROKER_ORIGIN}${BROKER_PATH}`,
          {
            method: 'POST',
            headers: {
              'content-type': 'application/json',
              accept: 'text/event-stream',
              'user-agent': MISTRAL_VIBE_USER_AGENT,
            },
            body: validBody('mistral-large-4'),
          },
        );
        await response.arrayBuffer();
        await transport.awaitUsageSettled();
        expect(transport.stats.usageComplete).toBe(true);
        expect(transport.stats.usage[0]).toMatchObject({
          promptTokens: 4,
          completionTokens: 1,
          totalTokens: 5,
        });
      } finally {
        broker.stop();
      }
    }
  });

  test('a recovered 500 then 200 retry does not force a lower bound', async () => {
    const broker = startRetryBroker(completeWireChunks());
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    try {
      const endpoint = `${BROKER_ORIGIN}${BROKER_PATH}`;
      const headers = {
        'content-type': 'application/json',
        accept: 'text/event-stream',
        'user-agent': MISTRAL_VIBE_USER_AGENT,
      };
      const first = await transport.fetch(endpoint, {
        method: 'POST',
        headers,
        body: validBody('mistral-large-4'),
      });
      expect(first.status).toBe(500);
      await first.text();
      const second = await transport.fetch(endpoint, {
        method: 'POST',
        headers,
        body: validBody('mistral-large-4'),
      });
      await second.arrayBuffer();
      await transport.awaitUsageSettled();
      expect(transport.stats.usage.map((record) => record.outcome)).toEqual([
        'http-error',
        'complete',
      ]);
      expect(transport.stats.usageComplete).toBe(true);
    } finally {
      broker.stop();
    }
  });

  test('pins exact initialized effort and refuses SDK substitutions', async () => {
    const broker = startFakeBroker();
    const model = prepareBrokerModel({
      ...bundledMistral(),
      maxTokens: 32_768,
    });

    try {
      for (const effort of ['off', 'low', 'medium', 'high'] as const) {
        const created = await createBrokerSession(
          brokerInput(
            broker,
            sessionPaths(`effort-${effort}`),
            model,
            `mistral/mistral-large-4:${effort}`,
          ),
        );
        try {
          expect(created.session.thinkingLevel as string).toBe(effort);
          expect(created.session.configuredThinkingLevel() as string).toBe(
            effort,
          );
          expect(created.dispatches()).toBe(0);
        } finally {
          await created.close();
        }
      }

      // Mistral Large 4 supports low/medium/high. These selectors are clamped
      // by the SDK, so the initialized effort differs and the bootstrap must
      // refuse rather than silently run at a weaker effort.
      for (const effort of ['minimal', 'xhigh', 'max'] as const) {
        await expect(
          createBrokerSession(
            brokerInput(
              broker,
              sessionPaths(`effort-${effort}`),
              model,
              `mistral/mistral-large-4:${effort}`,
            ),
          ),
        ).rejects.toThrow(/does not match requested/);
      }
      expect(broker.requests).toHaveLength(0);
    } finally {
      broker.stop();
    }
  });

  test('rejects wrong path, method, model, and credential headers', async () => {
    const broker = startFakeBroker();
    const transport = createBrokerTransport({
      socketPath: broker.socketPath,
      expectedModelId: 'mistral-large-4',
    });
    const headers = {
      'content-type': 'application/json',
      accept: 'text/event-stream',
      'user-agent': MISTRAL_VIBE_USER_AGENT,
    };
    const endpoint = `${BROKER_ORIGIN}${BROKER_PATH}`;

    try {
      await expect(
        transport.fetch(`${BROKER_ORIGIN}/v1/models`, {
          method: 'POST',
          headers,
          body: validBody('mistral-large-4'),
        }),
      ).rejects.toThrow(/non-broker destination/);

      await expect(
        transport.fetch(endpoint, {
          method: 'GET',
          headers,
        }),
      ).rejects.toThrow(/POST only/);

      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers: { ...headers, authorization: 'Bearer synthetic' },
          body: validBody('mistral-large-4'),
        }),
      ).rejects.toThrow(/credential header/);

      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers: { ...headers, 'x-api-key': 'synthetic' },
          body: validBody('mistral-large-4'),
        }),
      ).rejects.toThrow(/credential header/);

      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers,
          body: validBody('mistral-other'),
        }),
      ).rejects.toThrow(/different model/);

      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers,
          body: JSON.stringify({
            model: 'mistral-large-4',
            stream: true,
            metadata: { call_source: 'vibe_code' },
            max_tokens: 1,
          }),
        }),
      ).rejects.toThrow(/output-token cap/);

      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers,
          body: JSON.stringify({
            model: 'mistral-large-4',
            stream: true,
            metadata: { call_source: 'vibe_code', injected: true },
          }),
        }),
      ).rejects.toThrow(/call_source metadata/);

      await expect(
        transport.fetch(endpoint, {
          method: 'POST',
          headers: { ...headers, 'user-agent': 'omp/wrong' },
          body: validBody('mistral-large-4'),
        }),
      ).rejects.toThrow(/Vibe User-Agent/);

      expect(transport.stats.requests).toBe(0);
      expect(broker.requests).toHaveLength(0);
    } finally {
      broker.stop();
    }
  });

  test('requires a concrete effort, exact model, and separate roots', async () => {
    const model = prepareBrokerModel(bundledMistral());
    const paths = sessionPaths('validation');
    const broker = startFakeBroker();

    try {
      expect(() =>
        prepareBrokerModel({ ...model, provider: 'openai' }),
      ).toThrow(/provider/);
      expect(() =>
        prepareBrokerModel({ ...model, api: 'anthropic-messages' }),
      ).toThrow(/api/);
      expect(() =>
        prepareBrokerModel({ ...model, transport: 'pi-native' as never }),
      ).toThrow(/streaming transport/);
      expect(() =>
        prepareBrokerModel({
          ...model,
          thinking: {
            ...bundledMistral().thinking!,
            unverified: true,
          } as Model['thinking'],
        }),
      ).toThrow(/unverified/);
      expect(() =>
        resolveBrokerSelector('mistral/mistral-other:high', model),
      ).toThrow(/does not name/);
      expect(() =>
        resolveBrokerSelector('mistral/mistral-large-4', model),
      ).toThrow(/explicit concrete thinking effort/);
      expect(() =>
        resolveBrokerSelector('mistral/mistral-large-4:auto', model),
      ).toThrow(/auto thinking/);
      expect(() =>
        resolveBrokerSelector('mistral/mistral-large-4:unknown', model),
      ).toThrow(/unknown effort/);

      const input = brokerInput(
        broker,
        paths,
        model,
        'mistral/mistral-large-4:high',
      );
      await expect(
        createBrokerSession({ ...input, agentDir: 'relative/agent' }),
      ).rejects.toThrow(/absolute path/);
      await expect(
        createBrokerSession({ ...input, agentDir: paths.cwd }),
      ).rejects.toThrow(/separate directories/);
      await expect(
        createBrokerSession({
          ...input,
          selector: 'mistral/mistral-other:high',
        }),
      ).rejects.toThrow(/does not name/);
      await expect(
        createBrokerSession({ ...input, maxRequests: 0 }),
      ).rejects.toThrow(/maxRequests/);
    } finally {
      broker.stop();
    }
  });

  test('closes auth exactly once across bootstrap and disposal failures', async () => {
    const model = prepareBrokerModel(bundledMistral());
    const paths = sessionPaths('cleanup');
    const broker = startFakeBroker();
    const input = brokerInput(
      broker,
      paths,
      model,
      'mistral/mistral-large-4:high',
    );

    let closes = 0;
    const closeAuth = () => {
      closes += 1;
    };

    await expect(
      createBrokerSession(input, {
        createSettings: () => {
          throw new Error('settings construction failed');
        },
        closeAuth,
      }),
    ).rejects.toThrow(/settings construction failed/);
    expect(closes).toBe(1);

    closes = 0;
    await expect(
      createBrokerSession(input, {
        createRegistry: () => {
          throw new Error('registry construction failed');
        },
        closeAuth,
      }),
    ).rejects.toThrow(/registry construction failed/);
    expect(closes).toBe(1);

    closes = 0;
    await expect(
      createBrokerSession(input, {
        createSession: async () => {
          throw new Error('session construction failed');
        },
        closeAuth,
      }),
    ).rejects.toThrow(/session construction failed/);
    expect(closes).toBe(1);

    closes = 0;
    let disposed = 0;
    const mismatched = {
      model: { ...model, id: 'mistral-other' },
      thinkingLevel: 'high',
      configuredThinkingLevel: () => 'high',
      agent: { streamFn: () => Promise.reject(new Error('unused')) },
      dispose: async () => {
        disposed += 1;
        throw new Error('dispose failed');
      },
    } as unknown as AgentSession;
    await expect(
      createBrokerSession(input, {
        createSession: async () => ({ session: mismatched }),
        closeAuth,
      }),
    ).rejects.toThrow(/does not match the explicit model/);
    expect(disposed).toBe(1);
    expect(closes).toBe(1);

    closes = 0;
    disposed = 0;
    const healthy = {
      model,
      thinkingLevel: 'high',
      configuredThinkingLevel: () => 'high',
      agent: { streamFn: () => Promise.reject(new Error('unused')) },
      dispose: async () => {
        disposed += 1;
      },
    } as unknown as AgentSession;
    const created = await createBrokerSession(input, {
      createSession: async () => ({ session: healthy }),
      closeAuth,
    });
    await created.close();
    await created.close();
    expect(disposed).toBe(1);
    expect(closes).toBe(1);
    broker.stop();
  });

  test('close cancels a non-settling body and settles the usage barrier', async () => {
    const broker = startDelayedBroker(usageOnlyThenDoneChunks(), 1_000);
    const model = prepareBrokerModel(bundledMistral());
    const paths = sessionPaths('close-cancels');
    const fake = {
      model,
      thinkingLevel: 'high',
      configuredThinkingLevel: () => 'high',
      agent: { streamFn: () => Promise.reject(new Error('unused')) },
      dispose: async () => {},
    } as unknown as AgentSession;
    const created = await createBrokerSession(
      brokerInput(broker, paths, model, 'mistral/mistral-large-4:high'),
      { createSession: async () => ({ session: fake }) },
    );
    try {
      const response = await created.transport.fetch(
        `${BROKER_ORIGIN}${BROKER_PATH}`,
        {
          method: 'POST',
          headers: {
            'content-type': 'application/json',
            accept: 'text/event-stream',
            'user-agent': MISTRAL_VIBE_USER_AGENT,
          },
          body: validBody('mistral-large-4'),
        },
      );
      const reader = response.body!.getReader();
      await reader.read();
      await expect(
        created.transport.awaitUsageSettled({ timeoutMs: 10 }),
      ).rejects.toThrow(/timed out/);
      await created.close();
      await created.transport.awaitUsageSettled();
      expect(created.transport.stats.usage[0]).toMatchObject({
        complete: false,
        outcome: 'aborted',
      });
    } finally {
      broker.stop();
    }
  });

  test('isolates two sessions from ambient auto settings and each other', async () => {
    const brokerA = startFakeBroker('broker-alpha');
    const brokerB = startFakeBroker('broker-beta');
    const pathsA = sessionPaths('isolated-a');
    const pathsB = sessionPaths('isolated-b');
    writeAmbientAutoSettings(pathsA.cwd);
    writeAmbientAutoSettings(pathsB.cwd);
    const ambientConfig = join(root, 'ambient-pi-config.yml');
    writeFileSync(ambientConfig, 'defaultThinkingLevel: auto\n');
    const priorConfigFiles = process.env.PI_CONFIG_FILES;
    process.env.PI_CONFIG_FILES = ambientConfig;

    const modelA = prepareBrokerModel({
      ...bundledMistral(),
      id: 'broker-alpha',
    });
    const modelB = prepareBrokerModel({
      ...bundledMistral(),
      id: 'broker-beta',
    });
    const originalFetch = globalThis.fetch;
    const outside: string[] = [];
    const trap = Object.assign(
      async (input: string | URL | Request) => {
        outside.push(String(input));
        throw new Error('external network disabled in broker session test');
      },
      { preconnect: originalFetch.preconnect },
    ) as typeof fetch;
    globalThis.fetch = trap;

    try {
      // No-effort selectors are refused before SDK initialization, so ambient
      // `auto` cannot select the unbrokered difficulty classifier.
      await expect(
        createBrokerSession(
          brokerInput(brokerA, pathsA, modelA, 'mistral/broker-alpha'),
        ),
      ).rejects.toThrow(/explicit concrete thinking effort/);

      const a = await createBrokerSession(
        brokerInput(brokerA, pathsA, modelA, 'mistral/broker-alpha:high'),
      );
      const b = await createBrokerSession(
        brokerInput(brokerB, pathsB, modelB, 'mistral/broker-beta:high'),
      );
      try {
        expect(a.settings).not.toBe(b.settings);
        expect(a.session.thinkingLevel as string).toBe('high');
        expect(b.session.thinkingLevel as string).toBe('high');
        expect(a.session.configuredThinkingLevel() as string).toBe('high');
        expect(b.session.configuredThinkingLevel() as string).toBe('high');

        expect(await a.session.prompt('alpha')).toBe(true);
        await a.session.waitForRunEnd();
        expect(await b.session.prompt('beta')).toBe(true);
        await b.session.waitForRunEnd();

        expect(brokerA.requests).toHaveLength(1);
        expect(brokerB.requests).toHaveLength(1);
        expect(
          (JSON.parse(brokerA.requests[0]!.body) as { model: string }).model,
        ).toBe('broker-alpha');
        expect(
          (JSON.parse(brokerB.requests[0]!.body) as { model: string }).model,
        ).toBe('broker-beta');
        expect(a.transport.stats.lastModel).toBe('broker-alpha');
        expect(b.transport.stats.lastModel).toBe('broker-beta');
        expect(a.dispatches()).toBe(1);
        expect(b.dispatches()).toBe(1);
        expect(outside).toEqual([]);
      } finally {
        await a.close();
        await b.close();
      }
    } finally {
      globalThis.fetch = originalFetch;
      if (priorConfigFiles === undefined) delete process.env.PI_CONFIG_FILES;
      else process.env.PI_CONFIG_FILES = priorConfigFiles;
      brokerA.stop();
      brokerB.stop();
    }
  });
});
