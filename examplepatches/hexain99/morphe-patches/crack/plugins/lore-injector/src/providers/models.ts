// The models and reasoning levels the settings offer for each provider, and the fix-up that keeps
// the chosen models valid when the provider changes. Each provider's models are the ai plugin's
// (ai/src/models.ts). The userscript's Vertex provider is left out; its Firebase mode is the ai
// plugin's Firebase AI Logic here.
import { aiHelpers, getAi } from '../../../ai/src/api.ts';
import type { AiBudget, AiConnection } from '../../../ai/src/api.ts';
import type { Option, OptionGroup } from '../../../lib/kit.tsx';
import type { Config, ThinkingFeature } from '../defaults.ts';
import {
  configuredModel,
  CUSTOM_MODEL_SETTING,
  generationFallbackModel,
  MODEL_SETTINGS,
  providerOf,
  savedReasoning,
} from './generate.ts';
import type { ModelSetting } from './generate.ts';

export type { Option, OptionGroup };

export const CUSTOM_MODEL = '_custom';

/** The providers, by the userscript's name for each, which `autoExtApiType` holds. "key" is Gemini with an API key. */
const API_TYPES: Array<Option> = [
  ['Gemini API Key', 'key'],
  ['DeepSeek', 'deepseek'],
  ['Anthropic API', 'anthropic'],
  ['OpenAI API', 'openai-api'],
  ['OpenRouter', 'openrouter'],
  ['OpenAI 호환', 'openai'],
  ['Firebase AI Logic', 'firebase'],
  ['ChatGPT (Codex)', 'codex'],
  ['Google Antigravity', 'antigravity'],
];

export function apiTypeLabel(apiType: string): string {
  const known = API_TYPES.find(([, value]) => value === (apiType || 'key'));
  if (known) {
    return known[0];
  }
  return apiType === 'vertex' ? 'Vertex JSON' : apiType;
}

/** The embedding models the ai plugin lists for Gemini, whose connections embed whichever provider generates. */
export const embeddingModels = (): Array<Option> =>
  getAi()
    .models('embed', { provider: 'gemini' })
    .map((model) => [model.label, model.id]);

/** The features with a model of their own. The others use the extraction model. */
const FEATURE_MODEL: Partial<Record<ThinkingFeature, ModelSetting>> = {
  rerank: 'rerankModel',
  temporalRecallJudge: 'temporalRecallJudgeModel',
  refiner: 'refinerModel',
};

export interface ReasoningChoice {
  options: Array<Option>;
  value: string;
  /** The limits of the thinking budget, when the choice is "budget". */
  budget: AiBudget | undefined;
  set(config: Config, value: string): void;
}

/**
 * One feature's reasoning choice: the values its model takes, as the ai plugin describes the model,
 * the one in use, and how to store one. The value is what a request with the stored setting acts as,
 * so a feature without a setting of its own shows the one it inherits, and a stored value the model
 * does not take shows as the one it is called with.
 */
export function reasoningChoice(config: Config, feature: ThinkingFeature): ReasoningChoice {
  const ai = getAi();
  const name =
    configuredModel(config, FEATURE_MODEL[feature] ?? 'autoExtModel') || config.autoExtModel;
  const model = ai.describeModel(
    'generate',
    { provider: providerOf(config.autoExtApiType) ?? 'gemini' },
    name,
  );
  const saved = savedReasoning(config, feature);
  if (!model) {
    return { options: [], value: saved.shown, budget: undefined, set: saved.set };
  }
  const value = ai.reasoningOf(model, saved.shown, saved.budget);
  return {
    options: model.reasoning,
    value,
    budget: value === 'budget' ? model.budget : undefined,
    set: saved.set,
  };
}

/** The API type whose model list a model is from, or '' for a name the user typed. Gemini's list ("key") is Firebase's too. */
function listOf(
  m: string,
):
  | 'key'
  | 'deepseek'
  | 'anthropic'
  | 'openai-api'
  | 'openrouter'
  | 'openai'
  | 'codex'
  | 'antigravity'
  | '' {
  if (m.startsWith('antigravity-')) {
    return 'antigravity';
  }
  if (m.startsWith('deepseek-')) {
    return 'deepseek';
  }
  if (m.startsWith('claude-')) {
    return 'anthropic';
  }
  if (m.startsWith('gemini-')) {
    return 'key';
  }
  if (m.startsWith('openrouter/')) {
    return 'openrouter';
  }
  const { providerModelIds } = aiHelpers();
  for (const [apiType, provider] of [
    ['openrouter', 'openrouter'],
    ['codex', 'codex'],
    ['openai-api', 'openai-api'],
    ['openai', 'openai'],
    ['key', 'gemini'],
    ['deepseek', 'deepseek'],
    ['anthropic', 'anthropic'],
    ['antigravity', 'antigravity'],
  ] as const) {
    if (providerModelIds(provider).includes(m)) {
      return apiType;
    }
  }
  return '';
}

/** Whether an API type can be asked for a model: one of its own list, or a typed name, except that DeepSeek takes only its own. */
function compatible(m: string, apiType: string): boolean {
  if (!m || m === CUSTOM_MODEL) {
    return true;
  }
  const provider = providerOf(apiType);
  if (provider && aiHelpers().providerModelIds(provider).includes(m)) {
    return true;
  }
  const list = listOf(m);
  if (apiType === 'deepseek') {
    return list === 'deepseek';
  }
  // An OpenAI-compatible server has no built-in list, and may well serve a model the OpenAI, Codex, Claude, or OpenRouter list names.
  if (apiType === 'openai') {
    return (
      list === '' ||
      list === 'codex' ||
      list === 'openai-api' ||
      list === 'anthropic' ||
      list === 'openrouter'
    );
  }
  return (
    list === '' ||
    list ===
      (apiType === 'codex' ||
      apiType === 'anthropic' ||
      apiType === 'openai-api' ||
      apiType === 'openrouter' ||
      apiType === 'antigravity'
        ? apiType
        : 'key')
  );
}

const RETIRED_MODELS: Partial<Record<string, string>> = {
  'gemini-3.1-flash-lite-preview': 'gemini-3.1-flash-lite',
  'gemini-3-pro-preview': 'gemini-3.1-pro-preview',
  'gemini-4-argon': 'gemini-4-carbon',
  'gemini-3.7-flash': 'gemini-3.8-flash',
  'gemini-3.5-flash': 'gemini-3.8-flash',
  'gemini-2.5-pro': 'gemini-3.8-flash',
  'gemini-2.5-flash': 'gemini-3.5-flash-lite',
  'gemini-2.0-flash': 'gemini-3.8-flash',
  'gemini-2.0-flash-001': 'gemini-3.8-flash',
  'gemini-2.0-flash-lite': 'gemini-3.1-flash-lite',
};

/**
 * Makes each feature's model one the chosen connection can be asked: a model it cannot be asked
 * for, as when a sign-in's account lacks it, gives way to the one the ai plugin offers in its
 * place. A typed name stays. Changes the config in place.
 */
export function keepOfferedModels(config: Config, connection: Pick<AiConnection, 'id'>): void {
  const ai = getAi();
  for (const key of MODEL_SETTINGS) {
    const model = configuredModel(config, key);
    const offered = ai.offeredModel('generate', connection.id, model);
    if (offered !== model) {
      config[key] = offered;
    }
  }
}

/**
 * Makes each feature's model one the provider in use can serve: after the provider changes, and for
 * settings that name a model Google has retired. Changes the config in place.
 */
export function normalizeApiModelDefaults(config: Config): void {
  for (const key of MODEL_SETTINGS) {
    config[key] = RETIRED_MODELS[config[key]] ?? config[key];
  }
  if (config.embeddingModel === 'gemini-embedding-2-preview') {
    config.embeddingModel = 'gemini-embedding-2';
  }

  const apiType = config.autoExtApiType || 'key';
  const fallback = generationFallbackModel(config);
  if (!compatible(config.autoExtModel, apiType)) {
    config.autoExtModel = fallback;
  }

  if (apiType === 'deepseek') {
    if (!config.autoExtModel || config.autoExtModel === CUSTOM_MODEL) {
      config.autoExtModel = fallback;
    }
    for (const key of ['rerankModel', 'temporalRecallJudgeModel', 'refinerModel'] as const) {
      if (!config[key] || !compatible(config[key], apiType)) {
        config[key] = fallback;
      }
    }
    return;
  }
  if (apiType === 'openai') {
    const listed = aiHelpers().providerModelIds('openai');
    for (const key of MODEL_SETTINGS) {
      const current = config[key];
      const customKey = CUSTOM_MODEL_SETTING[key];
      if (listed.length && current && listed.includes(current)) {
        continue;
      }
      if (listed.length && current === CUSTOM_MODEL && config[customKey].trim()) {
        continue;
      }
      const preset =
        !current ||
        current === CUSTOM_MODEL ||
        current === 'gpt-4.1-mini' ||
        !compatible(current, apiType);
      if (listed.length && preset) {
        config[key] = listed[0];
        continue;
      }
      if (!preset && !config[customKey]) {
        config[customKey] = current;
      }
      config[key] = CUSTOM_MODEL;
    }
    return;
  }
  const invalid = (key: ModelSetting) => {
    const model = configuredModel(config, key).trim();
    return !model || !compatible(model, apiType);
  };
  if (
    apiType === 'codex' ||
    apiType === 'anthropic' ||
    apiType === 'openai-api' ||
    apiType === 'openrouter' ||
    apiType === 'antigravity'
  ) {
    for (const key of MODEL_SETTINGS) {
      if (invalid(key)) {
        config[key] = fallback;
      }
    }
    return;
  }
  if (invalid('autoExtModel')) {
    config.autoExtModel = fallback;
  }
  if (invalid('rerankModel')) {
    config.rerankModel = 'gemini-3-flash-preview';
  }
  if (invalid('temporalRecallJudgeModel')) {
    config.temporalRecallJudgeModel = 'gemini-3.1-flash-lite';
  }
  if (invalid('refinerModel')) {
    config.refinerModel = 'gemini-3.1-flash-lite';
  }
}
