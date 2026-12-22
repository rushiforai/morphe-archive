// A connection as a language model of the AI SDK (ai-sdk.dev), for everything that asks a model to
// write (generate.ts) or to call tools (agent.ts). The SDK's provider packages have the request and
// answer formats. The requests go out with the plugin's own sending and errors (call.ts), those of a
// ChatGPT or Antigravity sign-in the way the sign-in's CLI sends them (signin.ts). build.mjs gives
// the SDK's modules the web globals Crack's runtime lacks (lib/web/globals.ts) and takes out of the
// provider packages what is not called here, streaming included.
import { createAnthropic } from '@ai-sdk/anthropic';
import { createDeepSeek } from '@ai-sdk/deepseek';
import { createGoogleGenerativeAI } from '@ai-sdk/google';
import { createOpenAI } from '@ai-sdk/openai';
import { createOpenAICompatible } from '@ai-sdk/openai-compatible';
import { AbortError } from '@azure/abort-controller';
import type { LanguageModel, LanguageModelUsage } from 'ai';
import { isRecord } from '../../lib/util.ts';
import { ReadableStream, TextEncoder } from '../../lib/web/globals.ts';
import { wireModel } from './antigravity.ts';
import { isError, logged, post, refused } from './call.ts';
import { firebaseApp, normalizeOpenAIFormat } from './credentials.ts';
import type { Usage } from './generate.ts';
import { defaultModel } from './models.ts';
import type { AiError } from './result.ts';
import { antigravitySend, codexSend, type SdkRequest, type Send, type SignIn } from './signin.ts';

/** What the requests of one call came to so far. */
export interface Sent {
  /** How many requests had no usable answer. */
  failures: number;
  /** How many requests a sign-in sent again by itself: with a renewed token, or to another host. */
  resent: number;
  /** Why the last request has no usable answer, when it has none. */
  failure?: AiError;
  /** The HTTP status of the last answer. */
  status?: number;
}

export const nothingSent = (): Sent => ({ failures: 0, resent: 0 });

/** The SDK's providers post JSON with plain headers, and read an answer's status, headers, and body. */
type SdkFetch = (
  url: string,
  init: { headers: Record<string, string>; body: string },
) => Promise<{
  ok: boolean;
  status: number;
  statusText: string;
  headers: object;
  body: InstanceType<typeof ReadableStream>;
}>;

/**
 * The `fetch` the SDK's providers call, which posts with `send`. The answer's body is read whole,
 * then given as a stream of one chunk. A request without an answer throws what the SDK sends again
 * when the failure is one that may pass, and `sent` keeps why. The SDK's name for itself is left out:
 * the app's requests go out under the runtime's own user agent.
 */
function sdkFetch(send: Send, sent: Sent, warn: (message: string) => void): SdkFetch {
  return async (url, { headers: { 'user-agent': _sdk, ...headers }, body }) => {
    const response = await send({ url, headers, body });
    sent.status = response.status;
    if (isError(response)) {
      sent.failures++;
      sent.failure = response;
      if (response.code === 'cancelled') throw new AbortError(response.message);
      // The SDK sends a request again after a network error it knows by such a code.
      throw Object.assign(
        new Error(response.message),
        response.retryable ? { code: 'ECONNRESET' } : {},
      );
    }
    sent.failure = response.ok ? undefined : refused(response.status);
    if (!response.ok) {
      sent.failures++;
      warn(`The request was refused: HTTP ${response.status} ${logged(response.text)}`);
    }
    const bytes = TextEncoder().encode(response.text);
    return {
      ok: response.ok,
      status: response.status,
      statusText: '',
      headers: new Headers(),
      body: new ReadableStream({
        start(controller) {
          controller.enqueue(bytes);
          controller.close();
        },
      }),
    };
  };
}

const GEMINI_BASE = 'https://generativelanguage.googleapis.com/v1beta';
const FIREBASE_BASE = 'https://firebasevertexai.googleapis.com/v1beta';
const OPENROUTER_BASE = 'https://openrouter.ai/api/v1';
const CODEX_BASE = 'https://chatgpt.com/backend-api/codex';

export function hostOf(url: string): string {
  const match = /^[a-z][a-z0-9+.-]*:\/\/(?:[^/?#@]*@)?([^/?#:]+)/i.exec(url);
  return match ? match[1].toLowerCase() : '';
}

function pathOf(url: string): string {
  const match = /^[a-z][a-z0-9+.-]*:\/\/[^/?#]+([^?#]*)/i.exec(url);
  return match ? match[1] : '';
}

export function normalizeOpenAICompatUrl(
  baseUrl: string | undefined,
  format: string | undefined,
): string {
  let base = (baseUrl || '').trim();
  if (!base) return '';
  const normalized = normalizeOpenAIFormat(format);
  if (normalized === 'custom') return base;
  base = base.replace(/\/+$/, '');
  const suffix =
    normalized === 'responses'
      ? '/responses'
      : normalized === 'anthropic_messages'
        ? '/messages'
        : '/chat/completions';
  if (base.toLowerCase().endsWith(suffix)) return base;
  const path = pathOf(base);
  if ((!path || path === '/') && /(^|\.)api\.(openai|anthropic)\.com$/i.test(hostOf(base)))
    base += '/v1';
  return base + suffix;
}

/** A Gemini model's name as the SDK puts it in an address. A name with slashes, as a tuned model's, is taken as a whole path. */
function geminiPath(model: string): string {
  const name = model
    .trim()
    .replace(/^models\//, '')
    .split('/')
    .map(encodeURIComponent)
    .join('/');
  return name.includes('/') ? `models/${name}` : name;
}

/** Firebase AI Logic takes the thinking level in upper case, which the SDK's options do not. */
function firebaseRequest(request: SdkRequest): SdkRequest {
  const body: unknown = JSON.parse(request.body);
  const config = isRecord(body) && isRecord(body.generationConfig) ? body.generationConfig : {};
  const thinking = config.thinkingConfig;
  if (!isRecord(thinking) || typeof thinking.thinkingLevel !== 'string') return request;
  thinking.thinkingLevel = thinking.thinkingLevel.toUpperCase();
  return { ...request, body: JSON.stringify(body) };
}

/** Whom a call asks, and how its requests are sent. */
export interface ModelCall extends Omit<SignIn, 'resent'> {
  /** Default: the provider's fast model. An OpenAI-compatible server has no default. */
  model?: string;
  /** The thinking level that picks an Antigravity model's route. Default: the model's own. */
  effort?: string;
  /** Headers an OpenAI-compatible server gets besides the format's own, their names in lower case. */
  headers?: Record<string, string>;
}

export interface SdkModel {
  model: Exclude<LanguageModel, string>;
  /** The model's name in the usage a call reports. */
  id: string;
}

const unsigned = (message: string): AiError => ({
  code: 'authentication',
  message,
  retryable: false,
});
const incomplete = (message: string): AiError => ({
  code: 'unsupported-operation',
  message,
  retryable: false,
});

/** The SDK's model for the call's credential, whose requests `sent` keeps count of, or why it has none. */
export function sdkModel(call: ModelCall, sent: Sent): SdkModel | AiError {
  const { credential } = call;
  const { key } = credential;
  const id = call.model || defaultModel(credential.provider);
  const signIn: SignIn = {
    ...call,
    resent: () => {
      sent.resent++;
    },
  };
  // The providers type `fetch` as the browser's, which this project's types leave out.
  const over = (send: Send) => ({ fetch: sdkFetch(send, sent, call.warn) as never });
  const plain: Send = (request) => post(call.fetch, request, call.timeoutMs, call.signal);
  // To one address, whichever the provider makes: with React Native's `URL` it would end with a slash.
  const at = (url: string) =>
    over((request) => plain({ ...request, url, headers: { ...request.headers, ...call.headers } }));
  switch (credential.provider) {
    case 'gemini':
      if (!key) return unsigned('API 키 누락');
      return {
        id,
        model: createGoogleGenerativeAI({ ...over(plain), apiKey: key, baseURL: GEMINI_BASE })(
          geminiPath(id),
        ),
      };
    case 'firebase': {
      const app = firebaseApp(credential.firebaseConfig);
      if (!app.apiKey || !app.projectId)
        return unsigned('Firebase 설정에서 apiKey와 projectId를 찾지 못함');
      const project = `projects/${encodeURIComponent(app.projectId)}`;
      const path =
        credential.firebaseBackend === 'vertexAI'
          ? `${project}/locations/${encodeURIComponent(credential.firebaseLocation || 'global')}/publishers/google`
          : project;
      const headers: Record<string, string> = { 'x-goog-api-client': 'gl-js/fire-cuai' };
      if (app.appId) headers['X-Firebase-Appid'] = app.appId;
      return {
        id,
        model: createGoogleGenerativeAI({
          ...over((request) => plain(firebaseRequest(request))),
          apiKey: app.apiKey,
          baseURL: `${FIREBASE_BASE}/${path}`,
          headers,
        })(geminiPath(id)),
      };
    }
    case 'deepseek':
      if (!key) return unsigned('DeepSeek API 키 누락');
      return { id, model: createDeepSeek({ ...over(plain), apiKey: key })(id) };
    case 'anthropic':
      if (!key) return unsigned('Anthropic API 키 누락');
      return { id, model: createAnthropic({ ...over(plain), apiKey: key })(id) };
    case 'openrouter':
      if (!key) return unsigned('OpenRouter API 키 누락');
      return {
        id,
        model: createOpenAICompatible({
          ...at(`${OPENROUTER_BASE}/chat/completions`),
          name: 'openrouter',
          apiKey: key,
          baseURL: OPENROUTER_BASE,
        })(id),
      };
    case 'openai': {
      const format = normalizeOpenAIFormat(credential.format);
      const url = normalizeOpenAICompatUrl(credential.baseUrl, format);
      if (!url) return incomplete('OpenAI 호환 URL 누락');
      if (!key) return unsigned('OpenAI 호환 API 키 누락');
      if (!id) return incomplete('OpenAI 호환 모델명 누락');
      const server = { ...at(url), baseURL: url };
      if (format === 'anthropic_messages') {
        // Anthropic takes the key in a header of its own, and the servers that copy its format as a token.
        const auth = /(^|\.)anthropic\.com$/i.test(hostOf(url))
          ? { apiKey: key }
          : { authToken: key };
        return { id, model: createAnthropic({ ...server, ...auth })(id) };
      }
      if (format === 'responses')
        return { id, model: createOpenAI({ ...server, apiKey: key }).responses(id) };
      return {
        id,
        model: createOpenAICompatible({ ...server, name: 'openaiCompatible', apiKey: key })(id),
      };
    }
    case 'codex':
      if (!credential.refreshToken) return unsigned('ChatGPT 로그인 필요');
      return {
        id,
        model: createOpenAI({
          ...over(codexSend(signIn)),
          apiKey: 'signed-in',
          baseURL: CODEX_BASE,
        }).responses(id),
      };
    case 'antigravity': {
      if (!credential.refreshToken) return unsigned('Google 로그인 필요');
      const route = wireModel(id, call.effort);
      // Under the catalog's name, which no price list prices: the calls count against the account's quota.
      return {
        id: `antigravity-${route}`,
        model: createGoogleGenerativeAI({
          ...over(antigravitySend(signIn, route, id)),
          apiKey: 'signed-in',
          baseURL: GEMINI_BASE,
        })(route),
      };
    }
  }
}

/** The tokens of one answer as its provider reported them, or as unknown. DeepSeek's cache misses and OpenRouter's cost are fields of their own. */
export function reportedUsage(model: string, usage: LanguageModelUsage): Usage {
  const { prompt_cache_miss_tokens: miss, cost } = (usage.raw ?? {}) as Record<string, unknown>;
  return {
    model,
    inTok: usage.inputTokens ?? 0,
    outTok: usage.outputTokens ?? 0,
    tokens: usage.inputTokens == null && usage.outputTokens == null ? 'unknown' : 'reported',
    cacheHitTok: usage.inputTokenDetails.cacheReadTokens ?? 0,
    cacheMissTok: typeof miss === 'number' ? miss : 0,
    ...(typeof cost === 'number' && Number.isFinite(cost) && cost >= 0 ? { cost } : {}),
  };
}
