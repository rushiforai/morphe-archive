import { describe, expect, jest, test } from 'bun:test';
import { request as httpRequest } from 'node:http';
import {
  chmod,
  mkdtemp,
  readdir,
  realpath,
  rm,
  stat,
  symlink,
} from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import {
  startMistralBroker,
  type MistralBroker,
  type MistralBrokerFetch,
} from './mistral-broker';
import { MISTRAL_CALL_SOURCE, MISTRAL_VIBE_USER_AGENT } from './omp-mistral';

const key = 'synthetic-broker-secret';
const model = 'example-model';
const body = JSON.stringify({
  model,
  messages: [],
  metadata: { call_source: 'wrong', note: 'kept' },
});

type Fetch = MistralBrokerFetch;

async function withBroker(
  fetch: Fetch,
  run: (broker: MistralBroker) => Promise<void>,
  bodyTimeoutMs?: number,
  upstreamIdleTimeoutMs: number | null = null,
  signal?: AbortSignal,
): Promise<void> {
  const parentDirectory = await mkdtemp(join(await realpath(tmpdir()), 'mb-'));
  try {
    const broker = await startMistralBroker({
      model,
      apiKey: key,
      fetch,
      parentDirectory,
      bodyTimeoutMs,
      upstreamIdleTimeoutMs,
      signal,
    });
    try {
      await run(broker);
    } finally {
      await broker.close();
    }
  } finally {
    await rm(parentDirectory, { recursive: true, force: true });
  }
}

function send(
  socketPath: string,
  options: {
    method?: string;
    path?: string;
    headers?: Record<string, string>;
    body?: string | Uint8Array;
  } = {},
): Promise<{
  status: number | undefined;
  body: string;
  headers: Record<string, unknown>;
}> {
  const { promise, resolve, reject } = Promise.withResolvers<{
    status: number | undefined;
    body: string;
    headers: Record<string, unknown>;
  }>();
  const req = httpRequest(
    {
      socketPath,
      method: options.method ?? 'POST',
      path: options.path ?? '/v1/chat/completions',
      headers: { 'content-type': 'application/json', ...options.headers },
    },
    (res) => {
      const chunks: Buffer[] = [];
      res.on('data', (chunk: Buffer) => chunks.push(chunk));
      res.on('error', reject);
      res.on('end', () =>
        resolve({
          status: res.statusCode,
          body: Buffer.concat(chunks).toString(),
          headers: res.headers,
        }),
      );
    },
  );
  req.on('error', reject);
  req.end(options.body ?? body);
  return promise;
}

describe('Mistral broker', () => {
  test('pins destination, credentials and Vibe controls while preserving status and streaming body', async () => {
    const encoder = new TextEncoder();
    const fake: Fetch = async (input, init) => {
      expect(input).toBe('https://api.mistral.ai/v1/chat/completions');
      expect(init?.method).toBe('POST');
      expect(init?.redirect).toBe('manual');
      expect((init as RequestInit & { timeout?: boolean }).timeout).toBe(false);
      const headers = new Headers(init?.headers);
      expect(headers.get('authorization')).toBe(`Bearer ${key}`);
      expect(headers.get('user-agent')).toBe(MISTRAL_VIBE_USER_AGENT);
      const parsed = JSON.parse(init?.body as string);
      expect(parsed.model).toBe(model);
      expect(parsed.metadata).toEqual({
        call_source: MISTRAL_CALL_SOURCE,
        note: 'kept',
      });
      expect(parsed.max_tokens).toBeUndefined();
      return new Response(
        new ReadableStream({
          start(controller) {
            controller.enqueue(encoder.encode('first\n'));
            controller.enqueue(encoder.encode('second\n'));
            controller.close();
          },
        }),
        {
          status: 201,
          headers: { 'content-type': 'text/event-stream', 'x-secret': key },
        },
      );
    };
    await withBroker(fake, async ({ socketPath }) => {
      expect((await stat(dirname(socketPath))).mode & 0o777).toBe(0o700);
      expect((await stat(socketPath)).mode & 0o777).toBe(0o600);
      const result = await send(socketPath);
      expect(result.status).toBe(201);
      expect(result.body).toBe('first\nsecond\n');
      expect(result.headers['content-type']).toBe('text/event-stream');
      expect(JSON.stringify(result)).not.toContain(key);
    });
  });

  test('refuses wrong routes, methods, models, headers and malformed bodies before fetch', async () => {
    let calls = 0;
    const fake: Fetch = async () => {
      calls++;
      return new Response('unexpected');
    };
    await withBroker(fake, async ({ socketPath }) => {
      const cases: Array<NonNullable<Parameters<typeof send>[1]>> = [
        { path: '/v1/models' },
        { path: '/v1/chat/completions?url=https://example.test/' },
        { method: 'GET' },
        { body: JSON.stringify({ model: 'wrong' }) },
        { body: JSON.stringify({ model, metadata: [] }) },
        { headers: { authorization: 'Bearer worker-secret' } },
        { headers: { 'x-api-key': 'worker-secret' } },
        { headers: { 'x-forwarded-host': 'example.test' } },
        { headers: { 'user-agent': 'wrong' } },
        { headers: { 'content-type': 'text/plain' } },
        { body: '{' },
        { body: new Uint8Array([0xff, 0xfe]) },
        { body: '[]' },
        { body: 'x'.repeat(8 * 1024 * 1024 + 1) },
      ];
      for (const input of cases) {
        const result = await send(socketPath, input);
        expect(result.status).toBeGreaterThanOrEqual(400);
        expect(result.body).not.toContain('worker-secret');
        expect(result.body).not.toContain(key);
      }
      expect(calls).toBe(0);
    });
  });

  test('does not follow redirects or disclose transport exceptions', async () => {
    for (const fake of [
      (async () =>
        new Response('redirect-body', {
          status: 302,
          headers: { location: 'https://example.test/' },
        })) as Fetch,
      (async () => {
        throw new Error(`failure ${key}`);
      }) as Fetch,
    ]) {
      await withBroker(fake, async ({ socketPath }) => {
        const result = await send(socketPath);
        expect(result.status).toBe(502);
        expect(JSON.stringify(result)).not.toContain(key);
        expect(result.body).not.toContain('redirect-body');
        expect(result.headers.location).toBeUndefined();
      });
    }
  });

  test('hides upstream error bodies while preserving safe retry controls', async () => {
    const fake: Fetch = async () =>
      new Response(`provider error ${key}`, {
        status: 429,
        headers: {
          'retry-after': '13',
          'x-ratelimit-limit-req-minute': '0',
          'x-secret': key,
        },
      });
    await withBroker(fake, async ({ socketPath }) => {
      const result = await send(socketPath);
      expect(result.status).toBe(429);
      expect(result.headers['retry-after']).toBe('13');
      expect(result.headers['x-ratelimit-limit-req-minute']).toBe('0');
      expect(JSON.stringify(result)).not.toContain(key);
      expect(result.body).not.toContain('provider error');
    });
  });

  test('rejects a slow request body without contacting upstream', async () => {
    let calls = 0;
    const fake: Fetch = async () => {
      calls++;
      return new Response('unexpected');
    };
    await withBroker(
      fake,
      async ({ socketPath }) => {
        const result = Promise.withResolvers<number | undefined>();
        const req = httpRequest(
          {
            socketPath,
            method: 'POST',
            path: '/v1/chat/completions',
            headers: {
              'content-type': 'application/json',
              'content-length': '100',
            },
          },
          (res) => {
            res.resume();
            res.on('end', () => result.resolve(res.statusCode));
          },
        );
        req.on('error', result.reject);
        req.write('{');
        expect(await result.promise).toBe(408);
        expect(calls).toBe(0);
      },
      100,
    );
  });

  test('bounds concurrent client connections', async () => {
    const allStarted = Promise.withResolvers<void>();
    let started = 0;
    const fake: Fetch = async (_input, init) => {
      started++;
      if (started === 8) allStarted.resolve();
      const pending = Promise.withResolvers<Response>();
      init?.signal?.addEventListener(
        'abort',
        () => pending.reject(new Error('cancelled')),
        { once: true },
      );
      return pending.promise;
    };
    await withBroker(fake, async ({ socketPath }) => {
      const clients = Array.from({ length: 8 }, () => {
        const req = httpRequest({
          socketPath,
          method: 'POST',
          path: '/v1/chat/completions',
          headers: { 'content-type': 'application/json' },
        });
        req.on('error', () => {});
        req.end(body);
        return req;
      });
      try {
        await allStarted.promise;
        await expect(send(socketPath)).rejects.toThrow();
        expect(started).toBe(8);
      } finally {
        for (const client of clients) client.destroy();
      }
    });
  });

  test('idle timeout cancels a stalled upstream and releases capacity', async () => {
    let calls = 0;
    let cancelled = false;
    const fake: Fetch = async (_input, init) => {
      calls++;
      if (calls > 1) return new Response('recovered');
      const pending = Promise.withResolvers<Response>();
      init?.signal?.addEventListener(
        'abort',
        () => {
          cancelled = true;
          pending.reject(new Error('cancelled'));
        },
        { once: true },
      );
      return pending.promise;
    };
    await withBroker(
      fake,
      async ({ socketPath }) => {
        expect((await send(socketPath)).status).toBe(504);
        expect(cancelled).toBe(true);
        expect((await send(socketPath)).body).toBe('recovered');
      },
      undefined,
      100,
    );
  });

  test('idle timeout cancels a stalled response stream', async () => {
    const cancelled = Promise.withResolvers<void>();
    const fake: Fetch = async () =>
      new Response(
        new ReadableStream({
          start(controller) {
            controller.enqueue(new TextEncoder().encode('first'));
          },
          cancel() {
            cancelled.resolve();
          },
        }),
        { headers: { 'content-type': 'text/event-stream' } },
      );
    await withBroker(
      fake,
      async ({ socketPath }) => {
        const first = Promise.withResolvers<string>();
        const closed = Promise.withResolvers<void>();
        const req = httpRequest(
          {
            socketPath,
            method: 'POST',
            path: '/v1/chat/completions',
            headers: { 'content-type': 'application/json' },
          },
          (res) => {
            res.once('data', (chunk: Buffer) =>
              first.resolve(chunk.toString()),
            );
            res.once('close', () => closed.resolve());
            res.on('error', () => {});
          },
        );
        req.on('error', first.reject);
        req.end(body);
        expect(await first.promise).toBe('first');
        await cancelled.promise;
        await closed.promise;
      },
      undefined,
      100,
    );
  });

  test('does not count downstream backpressure as upstream idle time', async () => {
    let aborted = false;
    const fake: Fetch = async (_input, init) => {
      init?.signal?.addEventListener(
        'abort',
        () => {
          aborted = true;
        },
        { once: true },
      );
      return new Response(
        new ReadableStream({
          start(controller) {
            controller.enqueue(new Uint8Array(32 * 1024 * 1024));
            controller.close();
          },
        }),
        { headers: { 'content-type': 'text/event-stream' } },
      );
    };
    jest.useFakeTimers();
    try {
      await withBroker(
        fake,
        async ({ socketPath }) => {
          const received = Promise.withResolvers<number>();
          const paused = Promise.withResolvers<void>();
          const resume = Promise.withResolvers<void>();
          const req = httpRequest(
            {
              socketPath,
              method: 'POST',
              path: '/v1/chat/completions',
              headers: { 'content-type': 'application/json' },
            },
            (res) => {
              res.pause();
              paused.resolve();
              let size = 0;
              res.on('data', (chunk: Buffer) => {
                size += chunk.length;
              });
              res.on('end', () => received.resolve(size));
              res.on('error', received.reject);
              void resume.promise.then(() => res.resume());
            },
          );
          req.on('error', received.reject);
          req.end(body);
          await paused.promise;
          jest.advanceTimersByTime(400);
          expect(aborted).toBe(false);
          resume.resolve();
          expect(await received.promise).toBe(32 * 1024 * 1024);
        },
        undefined,
        100,
      );
    } finally {
      jest.useRealTimers();
    }
  });

  test('controller cancellation releases a backpressured stream', async () => {
    const controller = new AbortController();
    const aborted = Promise.withResolvers<void>();
    const cancelled = Promise.withResolvers<void>();
    const paused = Promise.withResolvers<void>();
    const fake: Fetch = async (_input, init) => {
      init?.signal?.addEventListener('abort', () => aborted.resolve(), {
        once: true,
      });
      return new Response(
        new ReadableStream({
          start(stream) {
            stream.enqueue(new Uint8Array(32 * 1024 * 1024));
          },
          cancel() {
            cancelled.resolve();
          },
        }),
        { headers: { 'content-type': 'text/event-stream' } },
      );
    };
    await withBroker(
      fake,
      async ({ socketPath }) => {
        const req = httpRequest(
          {
            socketPath,
            method: 'POST',
            path: '/v1/chat/completions',
            headers: { 'content-type': 'application/json' },
          },
          (res) => {
            res.pause();
            res.on('error', () => {});
            paused.resolve();
          },
        );
        req.on('error', paused.reject);
        req.end(body);
        await paused.promise;
        controller.abort();
        await aborted.promise;
        await cancelled.promise;
        expect((await send(socketPath)).status).toBe(503);
      },
      undefined,
      10_000,
      controller.signal,
    );
  });

  test('controller cancellation stops active requests and refuses new ones', async () => {
    const controller = new AbortController();
    const started = Promise.withResolvers<void>();
    const cancelled = Promise.withResolvers<void>();
    const fake: Fetch = async (_input, init) => {
      const pending = Promise.withResolvers<Response>();
      init?.signal?.addEventListener(
        'abort',
        () => {
          cancelled.resolve();
          pending.reject(new Error('cancelled'));
        },
        { once: true },
      );
      started.resolve();
      return pending.promise;
    };
    await withBroker(
      fake,
      async ({ socketPath }) => {
        const result = send(socketPath).catch(() => null);
        await started.promise;
        controller.abort();
        await cancelled.promise;
        await result;
        expect((await send(socketPath)).status).toBe(503);
      },
      undefined,
      null,
      controller.signal,
    );
  });

  test('closes the server and removes its directory after startup failure', async () => {
    const parentDirectory = await mkdtemp(
      join(await realpath(tmpdir()), 'mb-'),
    );
    try {
      const fake: Fetch = async () => new Response('unexpected');
      await expect(
        startMistralBroker({
          model,
          apiKey: key,
          fetch: fake,
          parentDirectory,
          upstreamIdleTimeoutMs: null,
          workerGroup: { gid: 4_294_967_296 },
        }),
      ).rejects.toThrow('Could not start broker');
      expect(await readdir(parentDirectory)).toEqual([]);
    } finally {
      await rm(parentDirectory, { recursive: true, force: true });
    }
  });

  test('assigns the dedicated group and rejects insecure or symlinked parents', async () => {
    const gid = process.getgid?.();
    if (gid === undefined) throw new Error('Unix group IDs are required');
    const parent = await mkdtemp(
      join(await realpath(tmpdir()), 'broker-parent-'),
    );
    const link = `${parent}-link`;
    const fake: Fetch = async () => new Response('ok');
    try {
      await chmod(parent, 0o711);
      const broker = await startMistralBroker({
        model,
        apiKey: key,
        fetch: fake,
        parentDirectory: parent,
        upstreamIdleTimeoutMs: null,
        workerGroup: { gid },
      });
      try {
        const directory = await stat(dirname(broker.socketPath));
        const socket = await stat(broker.socketPath);
        expect(directory.mode & 0o777).toBe(0o710);
        expect(socket.mode & 0o777).toBe(0o620);
        expect(directory.gid).toBe(gid);
        expect(socket.gid).toBe(gid);
        expect((await send(broker.socketPath)).body).toBe('ok');
      } finally {
        await broker.close();
      }
      await symlink(parent, link);
      await expect(
        startMistralBroker({
          model,
          apiKey: key,
          fetch: fake,
          parentDirectory: link,
          upstreamIdleTimeoutMs: null,
          workerGroup: { gid },
        }),
      ).rejects.toThrow('Could not start broker');
      await expect(
        startMistralBroker({
          model,
          apiKey: key,
          fetch: fake,
          parentDirectory: link,
          upstreamIdleTimeoutMs: null,
        }),
      ).rejects.toThrow('Could not start broker');
      await chmod(parent, 0o777);
      await expect(
        startMistralBroker({
          model,
          apiKey: key,
          fetch: fake,
          parentDirectory: parent,
          upstreamIdleTimeoutMs: null,
          workerGroup: { gid },
        }),
      ).rejects.toThrow('Could not start broker');
      await expect(
        startMistralBroker({
          model,
          apiKey: key,
          fetch: fake,
          parentDirectory: parent,
          upstreamIdleTimeoutMs: null,
        }),
      ).rejects.toThrow('Could not start broker');
    } finally {
      await rm(link, { force: true });
      await rm(parent, { recursive: true, force: true });
    }
  });

  test('forwards a chunk before upstream completion and cancels when the client disconnects', async () => {
    const started = Promise.withResolvers<void>();
    const cancelled = Promise.withResolvers<void>();
    const fake: Fetch = async (_input, init) => {
      init?.signal?.addEventListener('abort', () => cancelled.resolve(), {
        once: true,
      });
      return new Response(
        new ReadableStream({
          start(controller) {
            controller.enqueue(new TextEncoder().encode('partial'));
            started.resolve();
          },
          cancel() {
            cancelled.resolve();
          },
        }),
        { headers: { 'content-type': 'text/event-stream' } },
      );
    };
    await withBroker(fake, async ({ socketPath }) => {
      const first = Promise.withResolvers<string>();
      const req = httpRequest(
        {
          socketPath,
          method: 'POST',
          path: '/v1/chat/completions',
          headers: { 'content-type': 'application/json' },
        },
        (res) => {
          res.once('data', (chunk: Buffer) => {
            first.resolve(chunk.toString());
            res.destroy();
          });
        },
      );
      req.on('error', first.reject);
      req.end(body);
      await started.promise;
      expect(await first.promise).toBe('partial');
      await cancelled.promise;
    });
  });
});
