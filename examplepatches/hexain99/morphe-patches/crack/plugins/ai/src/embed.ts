// Embeddings: the vectors of texts, for semantic search. Two APIs serve them: Gemini's, with a
// Gemini API key, and OpenAI's, at OpenAI itself or at a compatible server, which may need no key.
// A call names its connection by ID and resolves to the result every call to a model is to have
// (result.ts). The vectors come back as the provider gave them: a caller that wants them at unit
// length scales them itself.
import type { AbortSignalLike } from '@azure/abort-controller';
import { isRecord } from '../../lib/util.ts';
import { isError, logged, missingConnection, post, refused, retrying, unreadable } from './call.ts';
import type { Credential, CredentialOf } from './credentials.ts';
import type { AiFeatureRef } from './features.ts';
import type { Usage } from './generate.ts';
import type { AiEmbedding, AiError, AiResult } from './result.ts';

/** What one call to `Embed` asks for. */
export interface EmbedOptions {
  /** The ID of the stored credential to call with: a Gemini or OpenAI API key's, or an OpenAI-compatible server's. */
  credential: string;
  model: string;
  /** The length asked of each vector, for a model that can give shorter ones. Default: the model's own. */
  dimensions?: number;
  /**
   * What the texts are for, as one of Gemini's task types, such as RETRIEVAL_QUERY. Gemini Embedding
   * 001 takes it as a field of the request, and Gemini Embedding 2 as a prefix this call puts on each
   * text. Any other model is sent the texts alone, so a caller that words its texts for a task
   * itself names none.
   */
  task?: string;
  /** Default 20 seconds, for each time the request is sent. */
  timeoutMs?: number;
  /** How often a request that may succeed later is sent again, at most 5. Default 0. */
  retries?: number;
  signal?: AbortSignalLike | null;
  /** The registered feature the call is made for (`registerFeatures`), which the session's usage counts its answers under. */
  feature?: AiFeatureRef;
}

/**
 * Asks the embedding model of the credential's provider for one vector per text, in the order of
 * the texts, in one request. Never rejects. A caller with more texts than a request should hold
 * splits them, and queues its calls when they should wait for each other.
 */
export type Embed = (
  texts: ReadonlyArray<string>,
  options: EmbedOptions,
) => Promise<AiResult<AiEmbedding>>;

/** Whether a credential's provider has an embedding API this plugin calls. */
export const embeds = (
  credential: Credential,
): credential is CredentialOf<'gemini' | 'openai-api' | 'openai'> =>
  credential.provider === 'gemini' ||
  credential.provider === 'openai-api' ||
  credential.provider === 'openai';

const GEMINI = 'https://generativelanguage.googleapis.com/v1beta/models/';
const OPENAI = 'https://api.openai.com/v1';
const MAX_RETRIES = 5;

/** Gemini Embedding 2 takes its task as a prefix on the text instead of a request field. */
const TASK_PREFIX: Partial<Record<string, (text: string) => string>> = {
  RETRIEVAL_QUERY: (text) => `task: search result | query: ${text}`,
  RETRIEVAL_DOCUMENT: (text) => `title: none | text: ${text}`,
};

interface Wire {
  url: string;
  headers: Record<string, string>;
  body: unknown;
  /** Whether the provider gives vectors of the length the request asks for. A compatible server may ignore the field. */
  sized: boolean;
  /** What stands where each text's vector should, in the order of the texts, or why the answer has none. */
  read(body: Record<string, unknown>): Array<unknown> | string;
  /** The input tokens the answer reports, when it does. */
  tokens(body: Record<string, unknown>): number | undefined;
}

const num = (value: unknown) =>
  typeof value === 'number' && Number.isFinite(value) ? value : undefined;
const fieldOf = (value: unknown, name: string): unknown =>
  isRecord(value) ? value[name] : undefined;

const UNUSABLE = '임베딩 결과에 사용할 수 없는 벡터가 포함되어 있습니다.';
const MISCOUNTED = '임베딩 결과 수가 요청 수와 다릅니다.';

function geminiWire(
  key: string,
  texts: ReadonlyArray<string>,
  { model, dimensions, task }: EmbedOptions,
): Wire {
  const prefix = task && model === 'gemini-embedding-2' ? TASK_PREFIX[task] : undefined;
  const sent = prefix ? texts.map(prefix) : texts;
  const taskType = task && model.includes('embedding-001') ? { taskType: task } : {};
  const single = sent.length === 1;
  return {
    url: `${GEMINI}${model}:${single ? 'embedContent' : 'batchEmbedContents'}`,
    headers: { 'Content-Type': 'application/json', 'x-goog-api-key': key },
    body: single
      ? {
          content: { parts: [{ text: sent[0] }] },
          ...(dimensions ? { output_dimensionality: dimensions } : null),
          ...taskType,
        }
      : {
          requests: sent.map((text) => ({
            model: `models/${model}`,
            content: { parts: [{ text }] },
            ...(dimensions ? { outputDimensionality: dimensions } : null),
            ...taskType,
          })),
        },
    sized: true,
    read(body) {
      const embeddings = Array.isArray(body.embeddings)
        ? (body.embeddings as Array<unknown>)
        : body.embedding === undefined
          ? []
          : [body.embedding];
      return embeddings.map((each) => fieldOf(each, 'values'));
    },
    tokens: (body) => num(fieldOf(body.usageMetadata, 'promptTokenCount')),
  };
}

function openAIWire(
  { key, baseUrl }: Pick<CredentialOf<'openai'>, 'key' | 'baseUrl'>,
  texts: ReadonlyArray<string>,
  { model, dimensions }: EmbedOptions,
): Wire {
  const base = baseUrl
    .replace(/\/+$/, '')
    .replace(/\/(chat\/completions|responses|embeddings)$/, '');
  return {
    url: `${base}/embeddings`,
    headers: {
      'Content-Type': 'application/json',
      ...(key ? { Authorization: `Bearer ${key}` } : null),
    },
    body: { model, input: texts, ...(dimensions ? { dimensions } : null) },
    sized: false,
    read(body) {
      const data = Array.isArray(body.data) ? (body.data as Array<unknown>) : [];
      // Each vector names the text it is of. One that names none is of the text at its own place.
      const placed: Array<unknown> = [];
      for (const [position, item] of data.entries()) {
        const index = fieldOf(item, 'index');
        const at = typeof index === 'number' && Number.isInteger(index) ? index : position;
        if (at in placed) {
          return UNUSABLE;
        }
        placed[at] = fieldOf(item, 'embedding');
      }
      return placed.length === data.length ? placed : MISCOUNTED;
    },
    tokens: (body) => num(fieldOf(body.usage, 'prompt_tokens')),
  };
}

/** The request to the credential's embedding API, or why it cannot be asked. */
function wireOf(
  credential: Credential,
  texts: ReadonlyArray<string>,
  opts: EmbedOptions,
): Wire | AiError {
  switch (credential.provider) {
    case 'gemini':
      return credential.key
        ? geminiWire(credential.key, texts, opts)
        : { code: 'authentication', message: 'API 키 없음', retryable: false };
    case 'openai-api':
      return credential.key
        ? openAIWire({ key: credential.key, baseUrl: OPENAI }, texts, opts)
        : { code: 'authentication', message: 'API 키 없음', retryable: false };
    case 'openai':
      return credential.baseUrl
        ? openAIWire(credential, texts, opts)
        : { code: 'unsupported-operation', message: '연결에 URL 없음', retryable: false };
    default:
      return {
        code: 'unsupported-operation',
        message: '임베딩 API가 없는 연결',
        retryable: false,
      };
  }
}

/** The vectors of an answer, or why they cannot be used. */
function vectorsOf(
  placed: Array<unknown>,
  count: number,
  dimensions: number | undefined,
): Array<Array<number>> | string {
  if (placed.length !== count) {
    return MISCOUNTED;
  }
  const vectors: Array<Array<number>> = [];
  for (let at = 0; at < count; at++) {
    const vector: unknown = placed[at];
    if (
      !Array.isArray(vector) ||
      !vector.length ||
      !vector.every((value): value is number => typeof value === 'number' && Number.isFinite(value))
    ) {
      return UNUSABLE;
    }
    if (vector.length !== (dimensions || vectors[0]?.length || vector.length)) {
      return '임베딩 벡터의 크기가 요청과 다릅니다.';
    }
    vectors.push(vector);
  }
  return vectors;
}

/**
 * `stored` gives the credential with an ID as it is when a call starts. `backoffMs` is the wait
 * before the first retry, which doubles with each one after it. `warn` is told what a provider
 * said when it refused a request, which the result leaves out.
 */
export function createEmbed(
  fetch: typeof globalThis.fetch,
  stored: (id: string) => Credential | undefined,
  options: { backoffMs?: number; warn?: (message: string) => void } = {},
): Embed {
  const { backoffMs = 1500, warn = () => {} } = options;

  return async (texts, opts) => {
    const usage: Array<Usage> = [];
    const failed = (error: AiError): AiResult<AiEmbedding> => ({
      ok: false,
      error,
      usage,
      retries: 0,
    });

    const credential = stored(opts.credential);
    if (!credential) {
      return failed(missingConnection());
    }
    const wire = wireOf(credential, texts, opts);
    if (isError(wire)) {
      return failed(wire);
    }
    if (!texts.length) {
      return { ok: true, value: { vectors: [] }, usage, retries: 0 };
    }

    const body = JSON.stringify(wire.body);
    /** Sends the request once. */
    const attempt = async (): Promise<{ value: AiEmbedding } | AiError> => {
      const response = await post(
        fetch,
        { url: wire.url, headers: wire.headers, body },
        opts.timeoutMs ?? 20_000,
        opts.signal,
      );
      if (isError(response)) {
        return response;
      }
      if (!response.ok) {
        warn(`The embedding request was refused: HTTP ${response.status} ${logged(response.text)}`);
        return refused(response.status);
      }
      let answer: unknown;
      try {
        answer = JSON.parse(response.text);
      } catch {
        return unreadable();
      }
      const fields = isRecord(answer) ? answer : {};
      const reported = wire.tokens(fields);
      usage.push({
        model: opts.model,
        inTok: reported ?? 0,
        outTok: 0,
        tokens: reported === undefined ? 'unknown' : 'reported',
        cacheHitTok: 0,
        cacheMissTok: 0,
      });
      const placed = wire.read(fields);
      const vectors =
        typeof placed === 'string'
          ? placed
          : vectorsOf(placed, texts.length, wire.sized ? opts.dimensions : undefined);
      return typeof vectors === 'string'
        ? { code: 'invalid-response', message: vectors, retryable: false }
        : { value: { vectors } };
    };

    return retrying(attempt, {
      limit: Math.max(0, Math.min(MAX_RETRIES, Math.floor(opts.retries ?? 0))),
      backoffMs,
      maxBackoffMs: 20 * backoffMs,
      signal: opts.signal,
      usage,
    });
  };
}
