// Offline transport-level proof for the Mistral authorization controls.
//
// The preflight tests in `omp-mistral.test.ts` inspect configuration and
// resolved model values. This file goes one layer deeper: it invokes the
// installed SDK's real OpenAI-completions transport with an injected fetch and
// asserts the exact outbound request carries BOTH controls together:
//
//   body.metadata.call_source === "vibe_code"
//   User-Agent: mistral-client-python/Mistral-Vibe/3.1.5
//
// No network is reached: the injected fetch records the request and throws, and
// the global fetch is replaced with a trap for the duration of the test. This
// proves transport emission, not billing. It does not prove the credential is
// charged to the Vibe Code balance, and it does not replace the operator's
// authorization or the sandbox verification.

import { afterAll, beforeAll, describe, expect, test } from 'bun:test';
import { getBundledModel } from '@oh-my-pi/pi-catalog/models';
import { streamSimple, type FetchImpl, type Model } from '@oh-my-pi/pi-ai';
import {
  MISTRAL_CALL_SOURCE,
  MISTRAL_REQUIRED_BASE_URL,
  MISTRAL_VIBE_USER_AGENT,
} from './omp-mistral';

interface CapturedRequest {
  readonly url: string;
  readonly headers: Headers;
  readonly body: string;
}

function modelWithControls(options: {
  readonly extraBody?: unknown;
  readonly userAgent?: string;
}): Model {
  const base = getBundledModel('mistral', 'mistral-large-4');
  if (base === undefined) throw new Error('bundled Mistral model is missing');
  const model = {
    ...base,
    baseUrl: MISTRAL_REQUIRED_BASE_URL,
    ...(options.userAgent === undefined
      ? {}
      : {
          resolveHeaders: async () => ({ 'User-Agent': options.userAgent }),
        }),
    compat: {
      ...base.compat,
      ...(options.extraBody === undefined
        ? {}
        : { extraBody: options.extraBody }),
    },
  };
  // The bundled row's compat union is already resolved for its api; the
  // override preserves that exact shape with an added extraBody.
  return model as Model;
}

function capturingFetch(
  captured: CapturedRequest[],
  controller: AbortController,
): FetchImpl {
  return async (input, init) => {
    const request = input instanceof Request ? input : new Request(input, init);
    captured.push({
      url: request.url,
      headers: new Headers(request.headers),
      body: await request.text(),
    });
    // Abort the stream so the transport does not retry after the capture.
    controller.abort();
    throw new Error('offline transport captured');
  };
}

async function runTransport(model: Model): Promise<CapturedRequest[]> {
  const captured: CapturedRequest[] = [];
  const controller = new AbortController();
  const stream = streamSimple(
    model,
    { messages: [{ role: 'user', content: 'hello', timestamp: 0 }] },
    {
      apiKey: 'offline-test-key',
      signal: controller.signal,
      fetch: capturingFetch(captured, controller),
    },
  );
  // The fake fetch rejects; the transport reports that as an error result.
  await stream.result().catch(() => undefined);
  return captured;
}

describe('Mistral outbound transport request', () => {
  const originalFetch = globalThis.fetch;

  beforeAll(() => {
    globalThis.fetch = Object.assign(
      async () => {
        throw new Error('network disabled in Mistral transport test');
      },
      { preconnect: originalFetch.preconnect },
    );
  });

  afterAll(() => {
    globalThis.fetch = originalFetch;
  });

  test('emits call_source and User-Agent together on one request', async () => {
    const captured = await runTransport(
      modelWithControls({
        extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
        userAgent: MISTRAL_VIBE_USER_AGENT,
      }),
    );
    expect(captured).toHaveLength(1);
    const request = captured[0]!;
    // Destination is the exact authorized inference root.
    expect(request.url).toBe(`${MISTRAL_REQUIRED_BASE_URL}/chat/completions`);
    // Header is emitted by the transport from the model's resolved headers.
    expect(request.headers.get('user-agent')).toBe(MISTRAL_VIBE_USER_AGENT);
    // Compat extraBody is merged into the actual JSON request body.
    const body = JSON.parse(request.body) as Record<string, unknown>;
    expect(body.metadata).toEqual({ call_source: MISTRAL_CALL_SOURCE });
  });

  test('does not emit a call_source when extraBody is absent', async () => {
    const captured = await runTransport(
      modelWithControls({ userAgent: MISTRAL_VIBE_USER_AGENT }),
    );
    expect(captured).toHaveLength(1);
    const body = JSON.parse(captured[0]!.body) as Record<string, unknown>;
    expect(body.metadata).toBeUndefined();
  });

  test('does not emit the Vibe User-Agent when headers are absent', async () => {
    const captured = await runTransport(
      modelWithControls({
        extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
      }),
    );
    expect(captured).toHaveLength(1);
    expect(captured[0]!.headers.get('user-agent')).not.toBe(
      MISTRAL_VIBE_USER_AGENT,
    );
  });
});
