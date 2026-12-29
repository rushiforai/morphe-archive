// A connection as a model to ask, for everything that asks a model to write (generate.ts) or to
// call tools (agent.ts): the format its provider speaks (protocol.ts), the address and headers of
// its requests, and the plugin's own sending and errors (call.ts), those of a ChatGPT or
// Antigravity sign-in the way the sign-in's CLI sends them (signin.ts), and those of Firebase with
// its App Check token (firebase.ts).
import { isRecord } from '../../lib/util.ts';
import { wireModel } from './antigravity.ts';
import { isError, logged, post, refused, unreadable } from './call.ts';
import { CODEX_INSTRUCTIONS } from './codex.ts';
import { firebaseApp } from './credentials.ts';
import type {
  Credential,
  CredentialOf,
  OpenAIFormat,
  Provider,
  SignInCredential,
} from './credentials.ts';
import { firebaseSend } from './firebase.ts';
import { defaultModel, reasoningOverride } from './models.ts';
import type { CustomModel } from './models.ts';
import { PROTOCOLS } from './protocol.ts';
import type { Answer, Ask, Format, Protocol } from './protocol.ts';
import { providerReasoning } from './reasoning.ts';
import type { ReasoningOf } from './reasoning.ts';
import type { Renew } from './renew.ts';
import {
  anthropicRequest,
  antigravityRequest,
  codexRequest,
  deepSeekRequest,
  geminiRequest,
  openAIChatRequest,
  openAIMessagesRequest,
  openAIRequest,
  openAIResponsesRequest,
  openRouterRequest,
} from './request.ts';
import type { ProviderRequest, RequestOptions } from './request.ts';
import type { AiError } from './result.ts';
import { antigravitySend, codexSend } from './signin.ts';
import type { Send, SignIn } from './signin.ts';

const GEMINI_BASE = 'https://generativelanguage.googleapis.com/v1beta';
const FIREBASE_BASE = 'https://firebasevertexai.googleapis.com/v1beta';
const DEEPSEEK_URL = 'https://api.deepseek.com/chat/completions';
const ANTHROPIC_URL = 'https://api.anthropic.com/v1/messages';
const OPENAI_URL = 'https://api.openai.com/v1/responses';
const OPENROUTER_URL = 'https://openrouter.ai/api/v1/chat/completions';
const CODEX_URL = 'https://chatgpt.com/backend-api/codex/responses';
const ANTHROPIC_VERSION = '2023-06-01';

function hostOf(url: string): string {
  const match = /^[a-z][a-z0-9+.-]*:\/\/(?:[^/?#@]*@)?([^/?#:]+)/i.exec(url);
  return match ? match[1].toLowerCase() : '';
}

function pathOf(url: string): string {
  const match = /^[a-z][a-z0-9+.-]*:\/\/[^/?#]+([^?#]*)/i.exec(url);
  return match ? match[1] : '';
}

/** The address an OpenAI-compatible server is called at, or '' without a base URL. */
export function openAIUrl(baseUrl: string, format: OpenAIFormat): string {
  if (!baseUrl || format === 'custom') {
    return baseUrl;
  }
  let base = baseUrl.replace(/\/+$/, '');
  const suffix =
    format === 'responses'
      ? '/responses'
      : format === 'anthropic_messages'
        ? '/messages'
        : '/chat/completions';
  if (base.toLowerCase().endsWith(suffix)) {
    return base;
  }
  const path = pathOf(base);
  if ((!path || path === '/') && /(^|\.)api\.(openai|anthropic)\.com$/i.test(hostOf(base))) {
    base += '/v1';
  }
  return base + suffix;
}

/** Whom a call asks, how hard it is to think, and how its requests are sent. */
interface ModelCall extends Omit<SignIn<SignInCredential>, 'credential' | 'renew'> {
  credential: Credential;
  renew: Renew;
  customModels: ReadonlyArray<CustomModel>;
  /** Default: the provider's fast model. An OpenAI-compatible server has no default. */
  model?: string;
  reasoning?: string;
  reasoningBudget?: number;
  /** The headers OpenCode's server gets besides the format's own, their names in lower case. */
  openCodeHeaders?: () => Record<string, string>;
}

/** A Gemini model's name as part of an address. A name may hold slashes, as a tuned model's does. */
function geminiName(model: string): string {
  return model
    .trim()
    .replace(/^models\//, '')
    .split('/')
    .map(encodeURIComponent)
    .join('/');
}

/** A credential with the reasoning of the same provider, which `provider` tells apart. */
type ProviderCallOf<P extends Provider> = {
  [K in P]: { provider: K; credential: CredentialOf<K>; reasoning: ReasoningOf<K> };
}[P];
/** A credential with a call's reasoning as its provider takes it. A call that names none asks for the model's own. */
function providerCall<P extends Provider>(
  credential: CredentialOf<P> & { provider: P },
  opts: Pick<ModelCall, 'model' | 'reasoning' | 'reasoningBudget' | 'customModels'>,
): ProviderCallOf<P> {
  const provider: P = credential.provider;
  const model = opts.model || defaultModel(provider);
  const reasoning = providerReasoning(
    provider,
    model,
    opts.reasoning ?? (opts.reasoningBudget == null ? 'default' : 'budget'),
    opts.reasoningBudget,
    reasoningOverride(provider, model, opts.customModels),
  );
  return { provider, credential, reasoning };
}

/** An answer that arrived and was read. */
export interface Asked {
  answer: Answer;
  /** The answer as the provider wrote it, for what only one provider says. */
  body: Record<string, unknown>;
  status: number;
}

/** A model to ask, with all that is particular to its provider settled: no caller asks which provider it is. */
export interface ProviderModel {
  /** The model's name in the usage a call reports. */
  id: string;
  protocol: Protocol;
  /** The instructions of a call that gives none, for a provider that requires some. */
  instructions?: string;
  /** Why it cannot call tools, for the user to read, when it cannot. */
  toolless?: string;
  /** What a request to write asks of this provider, with the call's reasoning. */
  request(opts: RequestOptions): ProviderRequest;
  /** Sends one request with the conversation `turns`, and resolves to its answer or to why there is none. Never rejects. */
  ask(
    ask: Omit<Ask, 'model' | 'unstreamed'>,
    turns: ReadonlyArray<unknown>,
  ): Promise<Asked | AiError>;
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

/** The model of the call's credential, or why it has none. The one place that tells the providers apart to write a request. */
export function providerModel(call: ModelCall): ProviderModel | AiError {
  const { renew, warn } = call;
  const { provider, credential, reasoning } = providerCall(call.credential, call);
  const model = call.model || defaultModel(provider);
  const plain: Send = (request) => post(call.fetch, request, call.timeoutMs, call.signal);

  const made = ({
    format,
    url,
    headers = {},
    send = plain,
    id = model,
    wire = model,
    unstreamed,
    ...rest
  }: Pick<ProviderModel, 'request' | 'instructions' | 'toolless'> & {
    format: Format;
    url: string;
    headers?: Record<string, string>;
    send?: Send;
    /** The model's name in the usage. */
    id?: string;
    /** The model's name in a request. */
    wire?: string;
    /** For OpenRouter and the servers that copy Chat Completions, which may stream unless told not to. */
    unstreamed?: boolean;
  }): ProviderModel => {
    const protocol = PROTOCOLS[format];
    return {
      id,
      protocol,
      ...rest,
      async ask(ask, turns) {
        const response = await send({
          url,
          headers: { 'content-type': 'application/json', ...headers },
          body: JSON.stringify(protocol.body({ ...ask, model: wire, unstreamed }, turns)),
        });
        if (isError(response)) {
          return response;
        }
        const { status } = response;
        if (!response.ok) {
          warn(`The request was refused: HTTP ${status} ${logged(response.text)}`);
          return refused(status);
        }
        try {
          const body: unknown = JSON.parse(response.text);
          if (!isRecord(body)) {
            throw new Error('not an object');
          }
          // OpenRouter says so when a provider fails after the request was accepted.
          const { error } = body;
          if (
            format === 'chat' &&
            isRecord(error) &&
            typeof error.code === 'number' &&
            !('choices' in body)
          ) {
            warn(`The provider failed: ${logged(response.text)}`);
            return refused(error.code);
          }
          return { answer: protocol.read(body), body, status };
        } catch (error) {
          warn(`The answer cannot be read: ${logged(String(error))}`);
          return unreadable(status);
        }
      },
    };
  };
  const bearer = (token: string) => ({ authorization: `Bearer ${token}` });

  switch (provider) {
    case 'gemini':
      if (!credential.key) {
        return unsigned('API 키 누락');
      }
      return made({
        format: 'gemini',
        url: `${GEMINI_BASE}/models/${geminiName(model)}:generateContent`,
        headers: { 'x-goog-api-key': credential.key },
        request: (opts) => geminiRequest(opts, credential.id, model, reasoning),
      });
    case 'firebase': {
      const app = firebaseApp(credential.firebaseConfig);
      if (!app.apiKey || !app.projectId) {
        return unsigned('Firebase 설정에서 apiKey와 projectId를 찾지 못함');
      }
      const project = `projects/${encodeURIComponent(app.projectId)}`;
      const path =
        credential.firebaseBackend === 'vertexAI'
          ? `${project}/locations/${encodeURIComponent(credential.firebaseLocation || 'global')}/publishers/google`
          : project;
      const debugToken = credential.firebaseDebugToken;
      if (debugToken && !app.appId) {
        return unsigned('App Check 디버그 토큰을 쓰려면 Firebase 설정에 appId가 필요함');
      }
      return made({
        format: 'gemini',
        url: `${FIREBASE_BASE}/${path}/models/${geminiName(model)}:generateContent`,
        headers: {
          'x-goog-api-key': app.apiKey,
          'x-goog-api-client': 'gl-js/fire-cuai',
          ...(app.appId ? { 'x-firebase-appid': app.appId } : null),
        },
        send: firebaseSend({ fetch: call.fetch, warn, send: plain }, app, debugToken),
        request: (opts) => geminiRequest(opts, credential.id, model, reasoning),
      });
    }
    case 'deepseek':
      if (!credential.key) {
        return unsigned('DeepSeek API 키 누락');
      }
      return made({
        format: 'chat',
        url: DEEPSEEK_URL,
        headers: bearer(credential.key),
        request: (opts) => deepSeekRequest(opts, reasoning),
      });
    case 'anthropic':
      if (!credential.key) {
        return unsigned('Anthropic API 키 누락');
      }
      return made({
        format: 'messages',
        url: ANTHROPIC_URL,
        headers: { 'x-api-key': credential.key, 'anthropic-version': ANTHROPIC_VERSION },
        request: (opts) => anthropicRequest(opts, reasoning),
      });
    case 'openai-api':
      if (!credential.key) {
        return unsigned('OpenAI API 키 누락');
      }
      return made({
        format: 'responses',
        url: OPENAI_URL,
        headers: bearer(credential.key),
        request: (opts) => openAIRequest(opts, OPENAI_URL, model, reasoning),
      });
    case 'openrouter':
      if (!credential.key) {
        return unsigned('OpenRouter API 키 누락');
      }
      return made({
        format: 'chat',
        url: OPENROUTER_URL,
        headers: bearer(credential.key),
        unstreamed: true,
        request: (opts) => openRouterRequest(opts, model, reasoning),
      });
    case 'openai': {
      const { key, format } = credential;
      const url = openAIUrl(credential.baseUrl, format);
      if (!url) {
        return incomplete('OpenAI 호환 URL 누락');
      }
      if (!key) {
        return unsigned('OpenAI 호환 API 키 누락');
      }
      if (!model) {
        return incomplete('OpenAI 호환 모델명 누락');
      }
      const host = hostOf(url);
      const extra = /(^|\.)opencode\.ai$/i.test(host) ? call.openCodeHeaders?.() : undefined;
      if (format === 'anthropic_messages') {
        return made({
          format: 'messages',
          url,
          headers: {
            // Anthropic takes the key in a header of its own, and the servers that copy its format as a token.
            ...(/(^|\.)anthropic\.com$/i.test(host) ? { 'x-api-key': key } : bearer(key)),
            'anthropic-version': ANTHROPIC_VERSION,
            ...extra,
          },
          request: openAIMessagesRequest,
        });
      }
      const headers = { ...bearer(key), ...extra };
      if (format === 'responses') {
        return made({
          format: 'responses',
          url,
          headers,
          request: (opts) => openAIResponsesRequest(opts, url, model, reasoning),
        });
      }
      return made({
        format: 'chat',
        url,
        headers,
        unstreamed: true,
        toolless:
          format === 'custom'
            ? '이 OpenAI 호환 형식은 도구 호출을 지원하지 않음. Chat Completions 형식을 쓸 것'
            : undefined,
        request: (opts) => openAIChatRequest(opts, url, model, reasoning),
      });
    }
    case 'codex':
      if (!credential.refreshToken) {
        return unsigned('ChatGPT 로그인 필요');
      }
      return made({
        format: 'responses',
        url: CODEX_URL,
        send: codexSend({ ...call, credential, renew: renew.codex }),
        instructions: CODEX_INSTRUCTIONS,
        request: (opts) => codexRequest(opts, reasoning),
      });
    case 'antigravity': {
      if (!credential.refreshToken) {
        return unsigned('Google 로그인 필요');
      }
      const route = wireModel(model, reasoning.effort);
      return made({
        format: 'gemini',
        url: GEMINI_BASE,
        send: antigravitySend({ ...call, credential, renew: renew.antigravity }, route, model),
        // Under the catalog's name, which no price list prices: the calls count against the account's quota.
        id: `antigravity-${route}`,
        wire: route,
        request: antigravityRequest,
      });
    }
  }
}
