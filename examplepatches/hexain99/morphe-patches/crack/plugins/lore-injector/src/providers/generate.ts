// The lore injector's model calls: the generation options its settings call for, and the cost of
// each call. The provider, which of its connections to use, and each feature's model are the
// injector's own settings. The connections themselves are the ai plugin's, and so is the requester
// the calls go through. That requester sends every call at once, so the injector's calls wait for
// each other here, as the userscript's do (callGeminiApi).
import { aiHelpers } from '../../../ai/src/api.ts';
import type {
  Ai,
  AiChoice,
  AiErrorCode,
  AiFeatureRef,
  GenerateOptions,
  Provider,
  Usage,
} from '../../../ai/src/api.ts';
import type { Config, ThinkingFeature } from '../defaults.ts';
import { serial } from '../util.ts';
import { sleep } from '../../../lib/util.ts';
import type { CallCost } from '../types.ts';
import type { CostContext, CostLog } from './cost.ts';

/** The ai plugin's options, reasoning as `reasoning` and `reasoningBudget`, with the provider and credential as the injector's settings name them, and where the cost goes. */
export interface GenerationOpts extends Omit<
  GenerateOptions,
  'credential' | 'unfiltered' | 'scope'
> {
  /** The provider, as the userscript names it: "key", the default, is Gemini. */
  apiType?: string;
  /** The ID of the provider's connection to call. Empty: the provider's first. One that is gone is not replaced, and the call is not made. */
  credential?: string;
  deepSeekPromptOverridesEnabled?: boolean;
  costContext?: CostContext | null;
  /** Run now instead of after the calls already waiting, for a call a send is waiting on. */
  skipGenerationQueue?: boolean;
}

/** What a call resolves to, as the injector's features and its logs have it: the ai plugin's result with the cost of the answer. */
export interface GenerationResult {
  /** The model's answer, or null with `error` saying why there is none. */
  text: string | null;
  /** The HTTP status of the last answer, or 0 when there was none. */
  status: number;
  error: string | null;
  /** Why there is no answer, as the ai plugin's stable code, for a feature to branch on. */
  code?: AiErrorCode;
  retries: number;
  cost?: CallCost | null;
  finishReason?: string;
}

export type Generate = (prompt: string, opts?: GenerationOpts) => Promise<GenerationResult>;

const PROVIDER_OF: Partial<Record<string, Provider>> = {
  key: 'gemini',
  deepseek: 'deepseek',
  anthropic: 'anthropic',
  'openai-api': 'openai-api',
  openrouter: 'openrouter',
  openai: 'openai',
  firebase: 'firebase',
  codex: 'codex',
  antigravity: 'antigravity',
};

/** The ai plugin's provider for an API type, or undefined for one this plugin cannot call, such as the userscript's Vertex mode. */
export function providerOf(apiType: string | undefined): Provider | undefined {
  return PROVIDER_OF[apiType || 'key'];
}

/** The API type that calls a provider: the inverse of providerOf. */
export function apiTypeOf(provider: Provider): string {
  return provider === 'gemini' ? 'key' : provider;
}

/**
 * Whom settings have answer a provider: the connection with the stored ID, or the provider's first
 * while the ID is empty, as it is until the user chooses. The stored ID is never changed here.
 */
export const connectionChoice = (provider: Provider, id: string | undefined): AiChoice =>
  id ? { kind: 'explicit', id, provider } : { kind: 'automatic', provider };

export const PLUGIN = { id: 'lore-injector', name: '로어 인젝터' };

/** The features the injector registers with the ai plugin, by what the cost log calls a call's feature. Every other writing call is the extraction's. */
const REGISTERED: Partial<Record<string, string>> = {
  rerank: 'rerank',
  judge: 'judge',
  refine: 'refine',
  refineDecision: 'refine-decision',
  decide: 'refine-decision',
  embed: 'embed',
  importEmbed: 'embed',
  serverRestoreEmbed: 'embed',
};

/** The registered feature a call is made for, which the ai plugin's usage counts its answers under. */
export const featureRef = (
  context: CostContext | null | undefined,
  fallback: string,
): AiFeatureRef => ({ plugin: PLUGIN.id, feature: REGISTERED[context?.feature ?? ''] ?? fallback });

const UNSUPPORTED_API =
  '앱 버전은 Vertex 모드를 지원하지 않음. API 설정에서 Gemini API 키, DeepSeek, Anthropic API, OpenAI API, OpenRouter, OpenAI 호환, Firebase AI Logic, ChatGPT (Codex), Google Antigravity 중 하나를 선택할 것.';

const unsent = (error: string, code?: AiErrorCode): GenerationResult => ({
  text: null,
  status: 0,
  error,
  ...(code ? { code } : null),
  retries: 0,
});

/** How long after one queued call ends the next one starts, as in the userscript. */
const GENERATION_GAP_MS = 250;

/**
 * The ai plugin's requester as the injector calls it: unfiltered, and with every answer in the cost
 * log. Calls run one at a time, `gapMs` apart, except those that skip the queue.
 */
export function createGenerate(
  ai: Pick<Ai, 'resolve' | 'generate'>,
  costs: CostLog,
  gapMs = GENERATION_GAP_MS,
): Generate {
  const queue = serial();
  let lastEndedAt = 0;

  function record(usage: Usage, context: CostContext | null | undefined): CallCost | null {
    try {
      const ctx = context || { feature: 'unknown', chatKey: 'global' };
      const { tokens, ...counts } = usage;
      return costs.record({
        chatKey: ctx.chatKey,
        feature: ctx.feature,
        ...counts,
        estimated: tokens === 'estimated',
        uncounted: tokens === 'unknown',
      });
    } catch {
      return null;
    }
  }

  async function callNow(prompt: string, opts: GenerationOpts): Promise<GenerationResult> {
    const {
      apiType,
      credential: chosen,
      costContext,
      deepSeekPromptOverridesEnabled: _overrides,
      skipGenerationQueue: _skip,
      ...options
    } = opts;
    const provider = providerOf(apiType);
    // A backup from the userscript can name its Vertex mode.
    if (!provider) {
      return unsent(UNSUPPORTED_API);
    }
    // Asked when the call leaves the queue, so a connection removed while it waited is not called, and no other is.
    const connection = ai.resolve('generate', connectionChoice(provider, chosen));
    if (!connection.ok) {
      return unsent(connection.reason);
    }
    const answer = await ai.generate(prompt, {
      ...options,
      credential: connection.connection.id,
      unfiltered: true,
      scope: costContext?.chatKey,
      feature: featureRef(costContext, 'extract'),
    });
    const logged = answer.usage.map((usage) => record(usage, costContext));
    if (!answer.ok) {
      return {
        text: null,
        status: answer.error.status ?? 0,
        error: answer.error.message,
        code: answer.error.code,
        retries: answer.retries,
      };
    }
    return {
      text: answer.value.text,
      status: 200,
      error: null,
      retries: answer.retries,
      cost: logged[logged.length - 1],
      finishReason: answer.value.finishReason,
    };
  }

  return (prompt, opts = {}) => {
    if (opts.skipGenerationQueue) {
      return callNow(prompt, opts);
    }
    return queue(async () => {
      const waitMs = lastEndedAt + gapMs - Date.now();
      if (waitMs > 0) {
        await sleep(waitMs);
      }
      if (opts.signal?.aborted) {
        return unsent('취소됨', 'cancelled');
      }
      try {
        return await callNow(prompt, opts);
      } finally {
        lastEndedAt = Date.now();
      }
    });
  };
}

// region Options from settings

/** The settings that name a feature's model, each with the setting that holds a model name the user typed. */
export const CUSTOM_MODEL_SETTING = {
  autoExtModel: 'autoExtCustomModel',
  rerankModel: 'rerankCustomModel',
  temporalRecallJudgeModel: 'temporalRecallJudgeCustomModel',
  refinerModel: 'refinerCustomModel',
} as const;
export type ModelSetting = keyof typeof CUSTOM_MODEL_SETTING;
export const MODEL_SETTINGS: Array<ModelSetting> = [
  'autoExtModel',
  'rerankModel',
  'temporalRecallJudgeModel',
  'refinerModel',
];

/** The model a model setting stands for: the typed name when the setting says "custom". */
export function configuredModel(config: Config, key: ModelSetting): string {
  return config[key] === '_custom' ? config[CUSTOM_MODEL_SETTING[key]] : config[key];
}

/** The default model of the provider in use, as the ai plugin has it. An API type this plugin cannot call gets Gemini's. */
export function generationFallbackModel(config: Config): string {
  return aiHelpers().defaultModel(providerOf(config.autoExtApiType) ?? 'gemini');
}

/** The settings prefix that holds a feature's reasoning options. */
function featureThinkingKey(feature: string | undefined): ThinkingFeature {
  if (feature === 'batchExtract' || feature === 'batchExtractRetry') {
    return 'batchExt';
  }
  if (feature === 'temporalExtract') {
    return 'temporalExtract';
  }
  if (
    feature === 'urlImport' ||
    feature === 'wikiImport' ||
    feature === 'textImport' ||
    feature === 'import'
  ) {
    return 'import';
  }
  if (feature === 'merge') {
    return 'merge';
  }
  if (feature === 'rerank') {
    return 'rerank';
  }
  if (feature === 'judge') {
    return 'temporalRecallJudge';
  }
  if (feature === 'refine') {
    return 'refiner';
  }
  return 'autoExt';
}

/**
 * A feature's reasoning setting for an OpenAI-compatible API. A feature without one of its own
 * uses the extraction's. The settings screen shows this value, and requests are built from it.
 */
function openAIReasoningSetting(config: Config, feature: ThinkingFeature): string {
  return (config[`${feature}OpenAIReasoning`] || config.autoExtOpenAIReasoning).trim() || 'off';
}

/** A feature's reasoning setting for Gemini, with the same fallback to the extraction's. */
function geminiReasoningSetting(config: Config, feature: ThinkingFeature): string {
  return config[`${feature}Reasoning`] || config.autoExtReasoning || 'default';
}

/** A feature's thinking budget for Gemini 2.5, with the same fallback. */
function geminiBudgetSetting(config: Config, feature: ThinkingFeature): number {
  return config[`${feature}Budget`] || config.autoExtBudget || 2048;
}

/**
 * The settings that hold a feature's reasoning for each provider, which the userscript keeps apart:
 * Gemini's with a budget, DeepSeek's, and one for every provider that takes an effort.
 */
const REASONING_SETTINGS: Record<Provider, 'Reasoning' | 'DeepSeekReasoning' | 'OpenAIReasoning'> =
  {
    gemini: 'Reasoning',
    firebase: 'Reasoning',
    deepseek: 'DeepSeekReasoning',
    anthropic: 'OpenAIReasoning',
    'openai-api': 'OpenAIReasoning',
    openrouter: 'OpenAIReasoning',
    openai: 'OpenAIReasoning',
    codex: 'OpenAIReasoning',
    antigravity: 'OpenAIReasoning',
  };

/**
 * Whether an API type has Gemini's own models and reasoning settings. Antigravity serves Gemini models
 * too, but has a list and settings of its own. An API type this plugin cannot call counts as Gemini.
 */
export function usesGeminiModels(apiType: string | undefined): boolean {
  return REASONING_SETTINGS[providerOf(apiType) ?? 'gemini'] === 'Reasoning';
}

/** DeepSeek's reasoning for every feature without a choice of its own: the switch and the strength of the API connection. */
const deepSeekMainReasoning = (config: Config): string =>
  config.autoExtDeepSeekThinking ? config.autoExtDeepSeekReasoning || 'high' : 'off';

/** A feature's stored reasoning for the provider in use. */
export interface SavedReasoning {
  /** What requests name, with what the feature inherits worked out. The ai plugin puts it in the provider's terms. */
  reasoning: string;
  /** The thinking tokens for "budget", where the provider's setting has them. */
  budget?: number;
  /** What the settings screen shows as chosen. */
  shown: string;
  /** Stores a choice the settings screen made. */
  set: (target: Config, value: string) => void;
}

/** A feature's reasoning as the settings hold it for the provider in use. An API type this plugin cannot call reads Gemini's. */
export function savedReasoning(config: Config, feature: ThinkingFeature): SavedReasoning {
  const family = REASONING_SETTINGS[providerOf(config.autoExtApiType) ?? 'gemini'];
  if (family === 'OpenAIReasoning') {
    const reasoning = openAIReasoningSetting(config, feature);
    return {
      reasoning,
      shown: reasoning,
      set: (target, value) => void (target[`${feature}OpenAIReasoning`] = value),
    };
  }
  if (family === 'Reasoning') {
    const reasoning = geminiReasoningSetting(config, feature);
    return {
      reasoning,
      budget: geminiBudgetSetting(config, feature),
      shown: reasoning,
      set: (target, value) => void (target[`${feature}Reasoning`] = value),
    };
  }
  const main = deepSeekMainReasoning(config);
  if (feature === 'autoExt') {
    return {
      reasoning: main,
      shown: main,
      set(target, value) {
        target.autoExtDeepSeekThinking = value !== 'off';
        if (value === 'high' || value === 'max') {
          target.autoExtDeepSeekReasoning = value;
        }
      },
    };
  }
  const own = (config[`${feature}DeepSeekReasoning`] || 'default').trim() || 'default';
  return {
    reasoning: ['off', 'high', 'max'].includes(own) ? own : main,
    shown: own,
    set: (target, value) => void (target[`${feature}DeepSeekReasoning`] = value),
  };
}

/** The generation options the settings call for, for one feature. */
export function buildGenerationOpts(
  config: Config,
  overrides: GenerationOpts = {},
  costContext: CostContext | null = null,
): GenerationOpts {
  const feature = costContext?.feature;
  const saved = savedReasoning(config, featureThinkingKey(feature));
  return {
    apiType: config.autoExtApiType || 'key',
    credential: config.autoExtCredential,
    reasoning: saved.reasoning,
    ...(saved.budget === undefined ? null : { reasoningBudget: saved.budget }),
    deepSeekJsonSystemPrompt: config.deepSeekJsonSystemPrompt || '',
    deepSeekPromptOverridesEnabled: config.deepSeekPromptOverridesEnabled,
    model: configuredModel(config, 'autoExtModel') || generationFallbackModel(config),
    maxRetries: config.autoExtMaxRetries || 1,
    responseMimeType: 'application/json',
    costContext,
    ...overrides,
  };
}

/** Whom the settings have embed: a Gemini connection, whichever provider generates. */
export const embeddingChoice = (config: Config): AiChoice =>
  connectionChoice('gemini', config.embeddingCredential);

/**
 * Why the API the settings choose cannot be called on the ai plugin's connections, or '' when it
 * can. Embeddings are Gemini's whichever provider generates, so they need a Gemini connection.
 */
export function apiMissingReason(
  config: Config,
  resolve: Ai['resolve'],
  purpose: 'generate' | 'embed' = 'generate',
): string {
  if (purpose === 'embed') {
    const embedder = resolve('embed', embeddingChoice(config));
    return embedder.ok ? '' : embedder.reason;
  }
  const provider = providerOf(config.autoExtApiType);
  if (!provider) {
    return UNSUPPORTED_API;
  }
  const writer = resolve('generate', connectionChoice(provider, config.autoExtCredential));
  if (!writer.ok) {
    return writer.reason;
  }
  return provider === 'openai' && !configuredModel(config, 'autoExtModel')
    ? 'OpenAI 호환 모델명 필요.'
    : '';
}

/** The model a feature uses: its own setting, else the extraction model, else the provider's default. */
export function featureModel(config: Config, key: ModelSetting, fallback: string): string {
  return (
    configuredModel(config, key) ||
    configuredModel(config, 'autoExtModel') ||
    generationFallbackModel(config) ||
    fallback
  );
}
