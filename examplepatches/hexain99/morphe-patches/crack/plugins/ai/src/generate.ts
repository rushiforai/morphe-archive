// Text generation with the user's own API key or sign-in: the AI SDK's generateText on the model of a
// connection (sdk.ts), with the options each provider takes, whose prompts and limits follow the lore
// injector's userscript (callGeminiApi and friends) that they were tuned against. What the SDK does
// not do is here: the request shapes tried in turn on servers that differ in what they accept, and
// asking again for an answer without a text.
import type { AbortSignalLike } from '@azure/abort-controller';
import { generateText, Output } from 'ai';
import { uid } from 'uid/single';
import { errorMessage, isRecord } from '../../lib/util.ts';
import {
  cancelled,
  isError,
  logged,
  missingConnection,
  reasonWord,
  retrying,
  unreadable,
} from './call.ts';
import { CODEX_INSTRUCTIONS } from './codex.ts';
import { type Credential, normalizeOpenAIFormat } from './credentials.ts';
import type { AiFeatureRef } from './features.ts';
import { type CustomModel, defaultModel, reasoningOverride } from './models.ts';
import { type ProviderReasoning, providerReasoning } from './reasoning.ts';
import { createRenew, type Renew } from './renew.ts';
import type { AiError, AiGeneration, AiResult } from './result.ts';
import { hostOf, nothingSent, reportedUsage, sdkModel } from './sdk.ts';

/** What one call asks for. An option for another provider than the credential's is ignored. */
export interface GenerateOptions {
  /** The ID of the stored credential to call with. Its provider is the one called. */
  credential: string;
  /** Default: the provider's fast model. An OpenAI-compatible server has no default. */
  model?: string;
  /**
   * How hard the model is to think, the same for every provider: one of the values the model's
   * descriptor lists (`AiReasoning`). The plugin puts it in the provider's own terms. A value the
   * model does not take asks nothing.
   */
  reasoning?: string;
  /** The thinking tokens for the reasoning "budget", within the limits the model's descriptor gives. */
  reasoningBudget?: number;
  /** Gemini, also through Firebase and Antigravity. */
  temperature?: number;
  /** Gemini, also through Firebase: asks it to block no answer for its content. */
  unfiltered?: boolean;
  /** DeepSeek: the system prompt of a call that asks for JSON, in place of the plugin's own. */
  deepSeekJsonSystemPrompt?: string;
  /** How often a request that failed and may succeed later is sent again. Default 1. */
  maxRetries?: number;
  /** "application/json" asks for a JSON answer, in each provider's own way. */
  responseMimeType?: string;
  signal?: AbortSignalLike | null;
  /** Per request. Default 90 seconds. */
  timeoutMs?: number;
  maxOutputTokens?: number | null;
  /** What the call belongs to, such as a chat. A server that keeps sessions gets one per scope. */
  scope?: string;
  /** The registered feature the call is made for (`registerFeatures`), which the session's usage counts its answers under. */
  feature?: AiFeatureRef;
}

/** The tokens one answer took. */
export interface Usage {
  model: string;
  /** Both 0 when `tokens` is 'unknown'. */
  inTok: number;
  outTok: number;
  /**
   * Where the counts are from: the provider reported them, or it gave none and a token was taken as
   * four characters, or it gave none and no count was made, as for an embedding.
   */
  tokens: 'reported' | 'estimated' | 'unknown';
  cacheHitTok: number;
  cacheMissTok: number;
  /** The call's USD cost when the provider reports it directly, as OpenRouter does. */
  cost?: number;
}

/**
 * Sends the request at once, alongside the calls still waiting for their answers: a plugin whose
 * calls should wait for each other queues them itself. Never rejects: a call that fails resolves to
 * a failure, with the tokens of every answer the provider gave, those without a usable text included.
 */
export type Generate = (prompt: string, opts: GenerateOptions) => Promise<AiResult<AiGeneration>>;

const SAFETY = [
  { category: 'HARM_CATEGORY_HARASSMENT', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_HATE_SPEECH', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_SEXUALLY_EXPLICIT', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_DANGEROUS_CONTENT', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_CIVIC_INTEGRITY', threshold: 'BLOCK_NONE' },
];
const OPENAI_JSON_SYSTEM =
  'Return only valid JSON. Do not output markdown fences, explanations, comments, or trailing text.';
const DEEPSEEK_JSON_SYSTEM =
  'You are a strict JSON API. Return only one valid json object that matches the requested shape. Do not output markdown fences, explanations, comments, or trailing text. If there is no useful result, return the empty object shape requested by the user.';
/** Claude's effort levels. A call that names none of them gets the model's default. */
const ANTHROPIC_EFFORTS = ['low', 'medium', 'high', 'xhigh', 'max'];
/** Claude's answer and its thinking share max_tokens, so a call that sets no limit leaves room for both. */
const ANTHROPIC_MAX_TOKENS = 16000;
/** OpenRouter's normalized reasoning effort levels. A call that names none of them leaves reasoning unset. */
const OPENROUTER_EFFORTS = ['none', 'minimal', 'low', 'medium', 'high', 'xhigh', 'max'];

/** Asks for JSON in the provider's own way and gives the text as it came: the caller parses it. */
const JSON_TEXT = { ...Output.text(), responseFormat: Promise.resolve({ type: 'json' as const }) };

type TextRequest = Parameters<typeof generateText>[0];

/** One form of a request to try, for servers that differ in what they accept. */
interface Shape {
  /** Tells it from the request's other shapes, to remember the one a server took. */
  id: string;
  /** Whether it asks for JSON mode, which some servers answer with nothing, so that the next shape is worth trying. */
  json: boolean;
  /** Whether it uses something a server may reject with a 400, so that the next shape is worth trying. */
  optional: boolean;
  maxOutputTokens?: number;
  /** The provider's own options, under its name in the SDK. */
  providerOptions?: TextRequest['providerOptions'];
}

/** Where a chat completions request states the reasoning effort: `reasoning_effort`, `reasoning.effort`, or nowhere. */
type ReasoningStyle = 'flat' | 'nested' | 'none';

interface Variant {
  withJsonMode: boolean;
  tokenField: 'max_tokens' | 'max_completion_tokens' | null;
  reasoningStyle: ReasoningStyle;
}

function variantId(variant: Variant): string {
  return [
    variant.withJsonMode ? 'json' : 'plain',
    variant.tokenField || 'no_token',
    variant.reasoningStyle,
  ].join('|');
}

/**
 * The request shapes to try in turn, since OpenAI-compatible servers differ in what they accept:
 * with the reasoning effort in each of `reasoningStyles`, then without it; with JSON mode, then
 * without it; and with a token limit, under its older name, then under its newer one.
 */
function buildOpenAICompatVariants(
  jsonMode: boolean,
  limited: boolean,
  reasoningStyles: ('flat' | 'nested')[],
): Variant[] {
  const token = limited ? 'max_tokens' : null;
  const jsonModes = jsonMode ? [true, false] : [false];
  return [
    ...reasoningStyles.map((reasoningStyle): Variant => ({
      withJsonMode: jsonMode,
      tokenField: token,
      reasoningStyle,
    })),
    ...jsonModes.map((withJsonMode): Variant => ({
      withJsonMode,
      tokenField: token,
      reasoningStyle: 'none',
    })),
    ...(limited
      ? jsonModes.map((withJsonMode): Variant => ({
          withJsonMode,
          tokenField: 'max_completion_tokens',
          reasoningStyle: 'none',
        }))
      : []),
  ];
}

/** What an answer without a text says of itself. */
interface Empty {
  /** The one word it gives as the reason it ended, or ''. */
  reason: string;
  /** Whether the model thought and then wrote nothing. */
  thought: boolean;
}

/** One provider's request. */
interface ProviderRequest {
  instructions?: string;
  /** Asks for JSON in every shape. A shape's own `json` is for servers that may not take it. */
  json?: boolean;
  temperature?: number;
  /** The shapes each attempt tries in turn. The one a server answered is tried first by later calls with the same `cacheKey`. */
  shapes: Shape[];
  cacheKey?: string;
  /** The message for an answer without a text. */
  empty: (answer: Empty) => string;
}

/** The one shape of a request that servers all take the same way. */
const only = (shape: Partial<Shape>): Shape[] => [
  { id: '', json: false, optional: false, ...shape },
];

const bracketed = (reason: string): string => (reason ? ` [${reason}]` : '');
const emptyGemini = ({ reason }: Empty): string =>
  reason ? `AI 응답이 비어 있음: ${reason}` : 'AI 응답이 비어 있음';
const emptyClaude = ({ reason }: Empty): string =>
  reason === 'max_tokens'
    ? 'Claude 응답이 max_tokens 제한으로 잘림'
    : reason === 'refusal'
      ? 'Claude가 응답을 거부함'
      : `Claude 최종 응답이 비어 있음${bracketed(reason)}`;
const emptyOpenAI = ({ reason }: Empty): string =>
  reason === 'length'
    ? 'OpenAI 호환 응답이 max_tokens 또는 컨텍스트 제한으로 잘림'
    : `OpenAI 호환 최종 응답이 비어 있음${bracketed(reason)}`;

/** The first item of a list a provider answered with, or an empty object. */
const firstOf = (list: unknown): Record<string, unknown> => {
  const first: unknown = Array.isArray(list) ? list[0] : undefined;
  return isRecord(first) ? first : {};
};

/** A model that declines says so apart from its answer, in the Chat Completions and Responses formats. The SDK gives it as text. */
function refusalIn(body: Record<string, unknown>): string {
  const { message } = firstOf(body.choices);
  if (isRecord(message) && typeof message.refusal === 'string') return message.refusal;
  const items = Array.isArray(body.output) ? (body.output as unknown[]).filter(isRecord) : [];
  const parts = items.flatMap(({ content }) =>
    Array.isArray(content) ? (content as unknown[]).filter(isRecord) : [],
  );
  const refused = parts.find((part) => part.type === 'refusal');
  return typeof refused?.refusal === 'string' ? refused.refusal : '';
}

/** A request to a Gemini model, which the Gemini API and Firebase AI Logic take alike. */
function geminiRequest(
  opts: GenerateOptions,
  model: string,
  { thinkingConfig = {} }: ProviderReasoning,
  json: boolean,
): ProviderRequest {
  const google = (thinking: typeof thinkingConfig) => ({
    maxOutputTokens: opts.maxOutputTokens ?? undefined,
    providerOptions: {
      google: {
        ...(Object.keys(thinking).length ? { thinkingConfig: { ...thinking } } : {}),
        ...(opts.unfiltered ? { safetySettings: SAFETY } : {}),
      },
    },
  });
  const request = { json, temperature: opts.temperature, empty: emptyGemini };
  if (thinkingConfig.thinkingLevel !== 'minimal')
    return { ...request, shapes: only(google(thinkingConfig)) };
  // A model that does not take the "minimal" thinking level is asked with "low".
  return {
    ...request,
    shapes: [
      { id: 'minimal', json: false, optional: true, ...google(thinkingConfig) },
      { id: 'low', json: false, optional: false, ...google({ thinkingLevel: 'low' }) },
    ],
    cacheKey: `${opts.credential}|${model}|minimal`,
  };
}

function deepSeekRequest(
  opts: GenerateOptions,
  reasoning: ProviderReasoning,
  json: boolean,
): ProviderRequest {
  const thinking = reasoning.deepSeekThinking !== false;
  return {
    json,
    instructions: json
      ? (opts.deepSeekJsonSystemPrompt || '').trim() || DEEPSEEK_JSON_SYSTEM
      : undefined,
    shapes: only({
      maxOutputTokens: opts.maxOutputTokens ?? undefined,
      providerOptions: {
        deepseek: {
          thinking: { type: thinking ? 'enabled' : 'disabled' },
          ...(thinking ? { reasoningEffort: reasoning.deepSeekReasoning ?? 'high' } : {}),
        },
      },
    }),
    empty: ({ reason, thought }) =>
      reason === 'length'
        ? 'DeepSeek 응답이 max_tokens 또는 컨텍스트 제한으로 잘림'
        : `DeepSeek 최종 응답이 비어 있음${thought ? ' (reasoning_content만 반환됨)' : ''}${bracketed(reason)}`,
  };
}

function anthropicRequest(
  opts: GenerateOptions,
  { effort = '' }: ProviderReasoning,
  json: boolean,
): ProviderRequest {
  return {
    instructions: json ? OPENAI_JSON_SYSTEM : undefined,
    shapes: only({
      maxOutputTokens: opts.maxOutputTokens ?? ANTHROPIC_MAX_TOKENS,
      // Current models think adaptively and take no thinking budget: the effort sets how much.
      ...(ANTHROPIC_EFFORTS.includes(effort) ? { providerOptions: { anthropic: { effort } } } : {}),
    }),
    empty: emptyClaude,
  };
}

function openRouterRequest(
  opts: GenerateOptions,
  model: string,
  reasoning: ProviderReasoning,
  json: boolean,
): ProviderRequest {
  const effort = OPENROUTER_EFFORTS.includes(reasoning.effort || '') ? reasoning.effort : undefined;
  const limited = opts.maxOutputTokens != null;
  const shape = (withJson: boolean, withReasoning: boolean): Shape => ({
    id: `${withJson ? 'json' : 'plain'}|${withReasoning ? 'reasoning' : 'none'}`,
    json: withJson,
    optional: withJson || withReasoning,
    maxOutputTokens: opts.maxOutputTokens ?? undefined,
    providerOptions: {
      openrouter: { stream: false, ...(withReasoning && effort ? { reasoning: { effort } } : {}) },
    },
  });
  return {
    instructions: json ? OPENAI_JSON_SYSTEM : undefined,
    shapes: [
      ...(json && effort ? [shape(true, true)] : []),
      ...(json ? [shape(true, false)] : []),
      ...(effort ? [shape(false, true)] : []),
      shape(false, false),
    ],
    cacheKey: ['openrouter', model, json, limited, effort].join('|'),
    empty: ({ reason, thought }) =>
      reason === 'length'
        ? 'OpenRouter 응답이 max_tokens 또는 컨텍스트 제한으로 잘림'
        : `OpenRouter 최종 응답이 비어 있음${thought ? ' (reasoning만 반환됨)' : ''}${bracketed(reason)}`,
  };
}

/** The Responses format's options that state a reasoning effort, whichever model it is: a compatible server's is not in the SDK's list. */
const responsesEffort = (effort: string) =>
  effort && !['off', 'default', 'none'].includes(effort)
    ? { forceReasoning: true, reasoningEffort: effort, reasoningSummary: null }
    : undefined;

function openAIRequest(
  opts: GenerateOptions,
  credential: Credential,
  { effort = '' }: ProviderReasoning,
  json: boolean,
): ProviderRequest {
  const format = normalizeOpenAIFormat(credential.format);
  const instructions = json ? OPENAI_JSON_SYSTEM : undefined;
  const limit = opts.maxOutputTokens ?? undefined;
  if (format === 'anthropic_messages')
    return {
      instructions,
      shapes: only({ maxOutputTokens: Math.max(1, limit || 4096) }),
      empty: emptyOpenAI,
    };
  const cacheKey = [credential.baseUrl, format, opts.model, json, limit != null, effort].join('|');
  if (format === 'responses') {
    const reasoning = responsesEffort(effort);
    const shape = (withJson: boolean, withReasoning: boolean): Shape => ({
      id: `${withJson ? 'json' : 'plain'}|${withReasoning ? 'reasoning' : 'none'}`,
      json: withJson,
      optional: withJson || withReasoning,
      maxOutputTokens: limit,
      providerOptions: {
        openai: {
          store: false,
          ...(instructions ? { instructions } : {}),
          ...(withReasoning ? reasoning : {}),
        },
      },
    });
    return {
      shapes: [
        ...(json ? [shape(true, !!reasoning)] : []),
        ...(reasoning ? [shape(false, true)] : []),
        shape(false, false),
      ],
      cacheKey,
      empty: emptyOpenAI,
    };
  }
  // OpenRouter documents the nested form; most other servers take the flat one.
  const styles: ('flat' | 'nested')[] =
    !effort || effort === 'off'
      ? []
      : /openrouter\.ai/i.test(credential.baseUrl)
        ? ['nested', 'flat']
        : ['flat', 'nested'];
  return {
    instructions,
    shapes: buildOpenAICompatVariants(json, limit != null, styles).map((variant) => ({
      id: variantId(variant),
      json: variant.withJsonMode,
      optional:
        variant.withJsonMode ||
        variant.tokenField === 'max_tokens' ||
        variant.reasoningStyle !== 'none',
      maxOutputTokens: variant.tokenField === 'max_tokens' ? limit : undefined,
      providerOptions: {
        openaiCompatible: {
          stream: false,
          ...(variant.tokenField === 'max_completion_tokens' && limit != null
            ? { max_completion_tokens: limit }
            : {}),
          ...(variant.reasoningStyle === 'flat' ? { reasoningEffort: effort } : {}),
          ...(variant.reasoningStyle === 'nested' ? { reasoning: { effort } } : {}),
        },
      },
    })),
    cacheKey,
    empty: emptyOpenAI,
  };
}

/** Codex's backend stores nothing, takes instructions only as a field and requires them, and takes no token limit. */
const codexRequest = ({ effort = '' }: ProviderReasoning, json: boolean): ProviderRequest => ({
  shapes: only({
    providerOptions: {
      openai: {
        store: false,
        instructions: json ? OPENAI_JSON_SYSTEM : CODEX_INSTRUCTIONS,
        ...responsesEffort(effort),
      },
    },
  }),
  empty: ({ reason }) => `Codex 최종 응답이 비어 있음${bracketed(reason)}`,
});

function requestOf(
  opts: GenerateOptions,
  credential: Credential,
  model: string,
  reasoning: ProviderReasoning,
): ProviderRequest {
  const json = !!opts.responseMimeType?.includes('json');
  switch (credential.provider) {
    case 'gemini':
    case 'firebase':
      return geminiRequest(opts, model, reasoning, json);
    case 'antigravity':
      return {
        json,
        instructions: json ? OPENAI_JSON_SYSTEM : undefined,
        temperature: opts.temperature,
        shapes: only({ maxOutputTokens: opts.maxOutputTokens ?? undefined }),
        empty: emptyGemini,
      };
    case 'deepseek':
      return deepSeekRequest(opts, reasoning, json);
    case 'anthropic':
      return anthropicRequest(opts, reasoning, json);
    case 'openrouter':
      return openRouterRequest(opts, model, reasoning, json);
    case 'openai':
      return openAIRequest(opts, credential, reasoning, json);
    case 'codex':
      return codexRequest(reasoning, json);
  }
}

/** A call's reasoning as the provider takes it. A call that names none asks for the model's own. */
export function reasoningFor(
  opts: Pick<GenerateOptions, 'model' | 'reasoning' | 'reasoningBudget'>,
  { provider }: Credential,
  customModels: readonly CustomModel[],
): ProviderReasoning {
  const model = opts.model || defaultModel(provider);
  const reasoning = opts.reasoning ?? (opts.reasoningBudget == null ? 'default' : 'budget');
  return providerReasoning(
    provider,
    model,
    reasoning,
    opts.reasoningBudget,
    reasoningOverride(provider, model, customModels),
  );
}

/**
 * The provider's own options that state a reasoning, as the shapes a request with it tries in turn:
 * the next is for a server that rejects one that is `optional` with a 400.
 */
export const reasoningShapes = (
  credential: Credential,
  model: string,
  reasoning: ProviderReasoning,
): Pick<Shape, 'optional' | 'providerOptions'>[] =>
  requestOf({ credential: credential.id, model }, credential, model, reasoning).shapes;

/** The result of a call that was never sent. */
const unsent = (error: AiError): AiResult<AiGeneration> => ({
  ok: false,
  error,
  usage: [],
  retries: 0,
});

/**
 * The requester. `stored` gives the credential with an ID as it is when a call starts, and
 * `renewed` stores the tokens a ChatGPT or Antigravity sign-in was renewed with, unless `renew` is
 * given, which then renews them. `backoffMs` is the
 * wait before the first retry, which doubles with each one after it. `warn` is told what a provider
 * said when it refused a request or answered without a text, which the result leaves out.
 */
export function createGenerate(
  fetch: typeof globalThis.fetch,
  stored: (id: string) => Credential | undefined,
  options: {
    renewed?: (id: string, tokens: Partial<Credential>) => void;
    renew?: Renew;
    backoffMs?: number;
    customModels?: () => readonly CustomModel[];
    warn?: (message: string) => void;
  } = {},
): Generate {
  const { renewed = () => {}, backoffMs = 1000, warn = () => {} } = options;
  const renew = options.renew ?? createRenew(fetch, renewed);
  /** Per request kind, the ID of the shape a server answered last. */
  const shapeCache = new Map<string, string>();
  const openCodeSessions = new Map<string, string>();

  /** OpenCode's server keeps a session per scope, which a header names. */
  function openCodeHeaders(scope: string): Record<string, string> {
    let id = openCodeSessions.get(scope);
    if (!id) {
      id = `crack-lore-${Date.now().toString(36)}${uid(8)}`;
      openCodeSessions.set(scope, id);
    }
    return { 'x-opencode-session': id, 'user-agent': 'crack-lore-injector/1.4' };
  }

  return async (prompt, opts) => {
    // Read when the call starts, so that it has the tokens a call before it renewed.
    const credential = stored(opts.credential);
    if (!credential) return unsent(missingConnection());
    const { signal } = opts;
    if (signal?.aborted) return unsent(cancelled());
    const reasoning = reasoningFor(opts, credential, options.customModels?.() ?? []);
    const sent = nothingSent();
    const made = sdkModel(
      {
        fetch,
        timeoutMs: opts.timeoutMs ?? 90000,
        signal,
        credential,
        model: opts.model,
        effort: reasoning.effort,
        headers:
          credential.provider === 'openai' &&
          /(^|\.)opencode\.ai$/i.test(hostOf(credential.baseUrl.trim()))
            ? openCodeHeaders(opts.scope || 'global')
            : undefined,
        renew,
        warn,
      },
      sent,
    );
    if (isError(made)) return unsent(made);
    const { id, model } = made;

    const request = requestOf(
      opts,
      credential,
      opts.model || defaultModel(credential.provider),
      reasoning,
    );
    const { cacheKey, empty } = request;
    const cached = cacheKey ? shapeCache.get(cacheKey) : undefined;
    const shapes = [
      ...request.shapes.filter((shape) => shape.id === cached),
      ...request.shapes.filter((shape) => shape.id !== cached),
    ];
    const usage: Usage[] = [];

    /** Asks once, in one shape: resolves to the answer, or to why there is none. */
    async function ask(shape: Shape) {
      try {
        return await generateText({
          model,
          prompt,
          instructions: request.instructions,
          temperature: request.temperature,
          maxOutputTokens: shape.maxOutputTokens,
          providerOptions: shape.providerOptions,
          ...(request.json || shape.json ? { output: JSON_TEXT } : {}),
          // An answer without a text is asked for again too, so the retries are the plugin's own (call.ts).
          maxRetries: 0,
          include: { responseBody: true },
        });
      } catch (error) {
        if (sent.failure) return sent.failure;
        warn(`The answer cannot be read: ${logged(errorMessage(error))}`);
        return unreadable(sent.status);
      }
    }

    /**
     * Tries the request's shapes in turn, going on to the next when a server rejects an optional one
     * with a 400 or answers a JSON one with nothing. An answer without a text is billed like any other.
     */
    async function attempt(): Promise<{ value: AiGeneration } | AiError> {
      for (let index = 0; ; index++) {
        const shape = shapes[index];
        const more = index < shapes.length - 1;
        const answer = await ask(shape);
        if (isError(answer)) {
          if (answer.status === 400 && shape.optional && more) continue;
          return answer;
        }
        const body = isRecord(answer.response.body) ? answer.response.body : {};
        const refusal = refusalIn(body);
        const text = refusal || !answer.text.trim() ? '' : answer.text;
        const reported = reportedUsage(id, answer.usage);
        usage.push(
          reported.tokens === 'reported'
            ? reported
            : {
                ...reported,
                inTok: Math.ceil(prompt.length / 4),
                outTok: Math.ceil(text.length / 4),
                tokens: 'estimated',
              },
        );
        // The Responses format says how an answer that is whole ended only as its status.
        const finishReason =
          answer.rawFinishReason ?? (typeof body.status === 'string' ? body.status : '');
        if (text) {
          if (cacheKey) shapeCache.set(cacheKey, shape.id);
          return { value: { text, ...(finishReason ? { finishReason } : {}) } };
        }
        if (shape.json && more) continue;
        const feedback = isRecord(body.promptFeedback) ? body.promptFeedback : {};
        const said =
          refusal || feedback.blockReasonMessage || firstOf(body.candidates).finishMessage;
        if (typeof said === 'string' && said)
          warn(`The model answered without a text: ${logged(said)}`);
        return {
          code: 'invalid-response',
          message: empty({
            reason: reasonWord(feedback.blockReason || finishReason),
            thought: !!answer.reasoningText,
          }),
          status: sent.status,
          retryable: true,
        };
      }
    }

    const result = await retrying(attempt, {
      limit: Math.max(0, Math.floor(opts.maxRetries ?? 1)),
      backoffMs,
      maxBackoffMs: 10 * backoffMs,
      signal,
      usage,
    });
    return { ...result, retries: result.retries + sent.resent };
  };
}
