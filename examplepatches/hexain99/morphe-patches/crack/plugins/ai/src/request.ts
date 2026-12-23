// What a request to write asks of each provider: the system prompts, the options the provider takes,
// and the shapes to try in turn on servers that differ in what they accept. Each function here is for
// one provider, or one format of an OpenAI-compatible server, and provider.ts picks it.
import { CODEX_INSTRUCTIONS } from './codex.ts';
import type { GenerateOptions } from './generate.ts';
import type { Ask, AskReasoning } from './protocol.ts';
import type { ReasoningOf } from './reasoning.ts';

const OPENAI_JSON_SYSTEM =
  'Return only valid JSON. Do not output markdown fences, explanations, comments, or trailing text.';
const DEEPSEEK_JSON_SYSTEM =
  'You are a strict JSON API. Return only one valid json object that matches the requested shape. Do not output markdown fences, explanations, comments, or trailing text. If there is no useful result, return the empty object shape requested by the user.';
/** Claude's effort levels. A call that names none of them gets the model's default. */
const ANTHROPIC_EFFORTS = new Set(['low', 'medium', 'high', 'xhigh', 'max']);
/** Claude's answer and its thinking share max_tokens, so a call that sets no limit leaves room for both. */
const ANTHROPIC_MAX_TOKENS = 16_000;
/** OpenRouter's normalized reasoning effort levels. A call that names none of them leaves reasoning unset. */
const OPENROUTER_EFFORTS = new Set(['none', 'minimal', 'low', 'medium', 'high', 'xhigh', 'max']);

/** The efforts OpenAI's models take. One a model lacks, such as "none" on GPT-6.2 Sol, is refused, and the call is asked without it. */
const OPENAI_EFFORTS = new Set(['none', 'low', 'medium', 'high', 'xhigh', 'max']);

/** What a call asks of its request, whichever provider it goes to. An option for another provider is ignored. */
export interface RequestOptions extends Pick<
  GenerateOptions,
  'temperature' | 'unfiltered' | 'deepSeekJsonSystemPrompt' | 'maxOutputTokens'
> {
  /** Whether the answer is to be JSON. */
  json: boolean;
}

/** One form of a request to try, for servers that differ in what they accept. */
export interface Shape {
  /** Tells it from the request's other shapes, to remember the one a server took. */
  id: string;
  /** Whether it asks for JSON mode, which some servers answer with nothing, so that the next shape is worth trying. */
  json: boolean;
  /** Whether it uses something a server may reject with a 400, so that the next shape is worth trying. */
  optional: boolean;
  maxOutputTokens?: number;
  tokenField?: Ask['tokenField'];
  reasoning?: AskReasoning;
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
  reasoningStyles: Array<'flat' | 'nested'>,
): Array<Variant> {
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
export interface ProviderRequest {
  /** The system prompts, in order. */
  system?: Array<string>;
  /** Asks for JSON in every shape. A shape's own `json` is for servers that may not take it. */
  json?: boolean;
  temperature?: number;
  unfiltered?: boolean;
  /** The shapes each attempt tries in turn. The one a server answered is tried first by later calls with the same `cacheKey`. */
  shapes: Array<Shape>;
  cacheKey?: string;
  /** The message for an answer without a text. */
  empty: (answer: Empty) => string;
}

/** The one shape of a request that servers all take the same way. */
const only = (shape: Partial<Shape>): Array<Shape> => [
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

/** A request to a Gemini model, which the Gemini API and Firebase AI Logic take alike. */
export function geminiRequest(
  opts: RequestOptions,
  credential: string,
  model: string,
  { thinkingConfig }: ReasoningOf<'gemini' | 'firebase'>,
): ProviderRequest {
  const google = (thinking: typeof thinkingConfig) => ({
    maxOutputTokens: opts.maxOutputTokens ?? undefined,
    reasoning: { thinkingConfig: thinking },
  });
  const request = {
    json: opts.json,
    temperature: opts.temperature,
    unfiltered: opts.unfiltered,
    empty: emptyGemini,
  };
  if (thinkingConfig.thinkingLevel !== 'minimal') {
    return { ...request, shapes: only(google(thinkingConfig)) };
  }
  // A model that does not take the "minimal" thinking level is asked with "low".
  return {
    ...request,
    shapes: [
      { id: 'minimal', json: false, optional: true, ...google(thinkingConfig) },
      { id: 'low', json: false, optional: false, ...google({ thinkingLevel: 'low' }) },
    ],
    cacheKey: `${credential}|${model}|minimal`,
  };
}

export function deepSeekRequest(
  opts: RequestOptions,
  reasoning: ReasoningOf<'deepseek'>,
): ProviderRequest {
  const { json } = opts;
  return {
    json,
    // DeepSeek refuses JSON mode unless a prompt names JSON.
    system: json
      ? ['Return JSON.', (opts.deepSeekJsonSystemPrompt || '').trim() || DEEPSEEK_JSON_SYSTEM]
      : undefined,
    shapes: only({
      maxOutputTokens: opts.maxOutputTokens ?? undefined,
      reasoning: {
        thinking: reasoning.thinking,
        ...(reasoning.thinking ? { effort: reasoning.effort } : null),
      },
    }),
    empty: ({ reason, thought }) =>
      reason === 'length'
        ? 'DeepSeek 응답이 max_tokens 또는 컨텍스트 제한으로 잘림'
        : `DeepSeek 최종 응답이 비어 있음${thought ? ' (reasoning_content만 반환됨)' : ''}${bracketed(reason)}`,
  };
}

export function anthropicRequest(
  opts: RequestOptions,
  { effort }: ReasoningOf<'anthropic'>,
): ProviderRequest {
  return {
    system: opts.json ? [OPENAI_JSON_SYSTEM] : undefined,
    shapes: only({
      maxOutputTokens: opts.maxOutputTokens ?? ANTHROPIC_MAX_TOKENS,
      // Current models think adaptively and take no thinking budget: the effort sets how much.
      ...(ANTHROPIC_EFFORTS.has(effort) ? { reasoning: { effort } } : null),
    }),
    empty: emptyClaude,
  };
}

export function openRouterRequest(
  opts: RequestOptions,
  model: string,
  reasoning: ReasoningOf<'openrouter'>,
): ProviderRequest {
  const { json } = opts;
  const effort = OPENROUTER_EFFORTS.has(reasoning.effort) ? reasoning.effort : undefined;
  const limited = opts.maxOutputTokens != null;
  const shape = (withJson: boolean, withReasoning: boolean): Shape => ({
    id: `${withJson ? 'json' : 'plain'}|${withReasoning ? 'reasoning' : 'none'}`,
    json: withJson,
    optional: withJson || withReasoning,
    maxOutputTokens: opts.maxOutputTokens ?? undefined,
    reasoning: withReasoning && effort ? { effort, nested: true } : undefined,
  });
  return {
    system: json ? [OPENAI_JSON_SYSTEM] : undefined,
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

/** The reasoning effort a Responses request states, when it states one. */
const responsesEffort = (effort: string): AskReasoning | undefined =>
  effort && !['off', 'default', 'none'].includes(effort) ? { effort } : undefined;

/** An OpenAI-compatible server that copies Anthropic's Messages. */
export const openAIMessagesRequest = (opts: RequestOptions): ProviderRequest => ({
  system: opts.json ? [OPENAI_JSON_SYSTEM] : undefined,
  shapes: only({ maxOutputTokens: Math.max(1, opts.maxOutputTokens || 4096) }),
  empty: emptyOpenAI,
});

/** A Responses request, asked again without the reasoning and without JSON mode where the server refuses them. */
function responsesRequest(
  opts: RequestOptions,
  url: string,
  model: string,
  reasoning: AskReasoning | undefined,
  empty: ProviderRequest['empty'],
): ProviderRequest {
  const { json } = opts;
  const limit = opts.maxOutputTokens ?? undefined;
  const shape = (withJson: boolean, withReasoning: boolean): Shape => ({
    id: `${withJson ? 'json' : 'plain'}|${withReasoning ? 'reasoning' : 'none'}`,
    json: withJson,
    optional: withJson || withReasoning,
    maxOutputTokens: limit,
    reasoning: withReasoning ? reasoning : undefined,
  });
  return {
    system: json ? [OPENAI_JSON_SYSTEM] : undefined,
    shapes: [
      ...(json ? [shape(true, !!reasoning)] : []),
      ...(reasoning ? [shape(false, true)] : []),
      shape(false, false),
    ],
    cacheKey: ['responses', url, model, json, limit != null, reasoning?.effort].join('|'),
    empty,
  };
}

/** OpenAI's own Responses. */
export const openAIRequest = (
  opts: RequestOptions,
  url: string,
  model: string,
  { effort }: ReasoningOf<'openai-api'>,
): ProviderRequest =>
  responsesRequest(
    opts,
    url,
    model,
    OPENAI_EFFORTS.has(effort) ? { effort } : undefined,
    ({ reason }) =>
      reason === 'max_output_tokens'
        ? 'OpenAI 응답이 max_output_tokens 제한으로 잘림'
        : `OpenAI 최종 응답이 비어 있음${bracketed(reason)}`,
  );

/** An OpenAI-compatible server's Responses. */
export const openAIResponsesRequest = (
  opts: RequestOptions,
  url: string,
  model: string,
  { effort }: ReasoningOf<'openai'>,
): ProviderRequest => responsesRequest(opts, url, model, responsesEffort(effort), emptyOpenAI);

/** An OpenAI-compatible server's Chat Completions. */
export function openAIChatRequest(
  opts: RequestOptions,
  url: string,
  model: string,
  { effort }: ReasoningOf<'openai'>,
): ProviderRequest {
  const { json } = opts;
  const limit = opts.maxOutputTokens ?? undefined;
  // OpenRouter documents the nested form; most other servers take the flat one.
  const styles: Array<'flat' | 'nested'> =
    !effort || effort === 'off'
      ? []
      : /openrouter\.ai/i.test(url)
        ? ['nested', 'flat']
        : ['flat', 'nested'];
  return {
    system: json ? [OPENAI_JSON_SYSTEM] : undefined,
    shapes: buildOpenAICompatVariants(json, limit != null, styles).map((variant) => ({
      id: variantId(variant),
      json: variant.withJsonMode,
      optional:
        variant.withJsonMode ||
        variant.tokenField === 'max_tokens' ||
        variant.reasoningStyle !== 'none',
      maxOutputTokens: variant.tokenField ? limit : undefined,
      tokenField: variant.tokenField ?? undefined,
      reasoning:
        variant.reasoningStyle === 'none'
          ? undefined
          : { effort, nested: variant.reasoningStyle === 'nested' },
    })),
    cacheKey: ['chat', url, model, json, limit != null, effort].join('|'),
    empty: emptyOpenAI,
  };
}

/** Codex's backend stores nothing, takes instructions only as a field and requires them, and takes no token limit. */
export const codexRequest = (
  { json }: RequestOptions,
  { effort }: ReasoningOf<'codex'>,
): ProviderRequest => ({
  system: [json ? OPENAI_JSON_SYSTEM : CODEX_INSTRUCTIONS],
  shapes: only({ reasoning: responsesEffort(effort) }),
  empty: ({ reason }) => `Codex 최종 응답이 비어 있음${bracketed(reason)}`,
});

/** The model's route states the thinking level (provider.ts), so the request does not. */
export const antigravityRequest = (opts: RequestOptions): ProviderRequest => ({
  json: opts.json,
  system: opts.json ? [OPENAI_JSON_SYSTEM] : undefined,
  temperature: opts.temperature,
  shapes: only({ maxOutputTokens: opts.maxOutputTokens ?? undefined }),
  empty: emptyGemini,
});
