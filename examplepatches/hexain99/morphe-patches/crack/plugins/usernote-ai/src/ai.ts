// The userscript's logic without its page: its own settings, the prompts it builds, and what it
// asks of a model. Wording is upstream's (crack-usernote-ai.user.js 0.9.0). Which provider to ask,
// with which of its credentials, and each purpose's model are settings here. The credentials
// themselves and the request are the ai plugin's, shared with the other plugins.
import * as v from 'valibot';
import { aiHelpers, getAi } from '../../ai/src/api.ts';
import type {
  Ai,
  AiChoice,
  AiConnection,
  AiError,
  AiFeature,
  AiGeneration,
  AiModel,
  GenerateOptions,
  Provider,
} from '../../ai/src/api.ts';
import { formatCount, isRecord } from '../../lib/util.ts';
import {
  COMMON_COMPRESSION_PROMPT,
  CONTROLLED_COMPRESSION_PROMPT,
  REVIEW_PROMPT,
} from './prompts.ts';

const LEVELS = ['low', 'medium', 'high', 'maximum'] as const;
const REASONINGS = ['low', 'medium', 'high'] as const;
export type Level = (typeof LEVELS)[number];
export type Reasoning = (typeof REASONINGS)[number];
export type Purpose = 'generate' | 'review';

/**
 * The setting that holds each purpose's model, per provider. Firebase AI Logic calls Gemini, so it
 * shares Gemini's. OpenRouter takes a curated model or any model slug, and an OpenAI-compatible
 * server a typed name.
 */
const MODEL_SETTINGS = {
  gemini: { generate: 'geminiModel', review: 'geminiReviewModel' },
  firebase: { generate: 'geminiModel', review: 'geminiReviewModel' },
  deepseek: { generate: 'deepSeekModel', review: 'deepSeekReviewModel' },
  anthropic: { generate: 'anthropicModel', review: 'anthropicReviewModel' },
  'openai-api': { generate: 'openAIApiModel', review: 'openAIApiReviewModel' },
  openrouter: { generate: 'openRouterModel', review: 'openRouterReviewModel' },
  openai: { generate: 'openAIModel', review: 'openAIReviewModel' },
  codex: { generate: 'codexModel', review: 'codexReviewModel' },
  antigravity: { generate: 'antigravityModel', review: 'antigravityReviewModel' },
} as const satisfies Record<Provider, Record<Purpose, string>>;

export type ModelSetting = (typeof MODEL_SETTINGS)[Provider][Purpose];

/** What a purpose asks of Gemini and DeepSeek when the user has not chosen. The other providers have one default, the ai plugin's. */
const DEFAULT_GEMINI_MODEL: Record<Purpose, string> = {
  generate: 'gemini-3.8-flash',
  review: 'gemini-3.1-pro-preview',
};
const DEFAULT_DEEPSEEK_MODEL: Record<Purpose, string> = {
  generate: 'deepseek-v4-flash',
  review: 'deepseek-v4-pro',
};
/** The models this feature recommends for a purpose, which their labels say. */
export const RECOMMENDED: Record<Purpose, Array<string>> = {
  generate: ['gemini-3.8-flash', 'gemini-3.6-flash'],
  review: ['gemini-3.1-pro-preview'],
};

/** The setting that holds a purpose's model for a provider. */
export const modelSetting = (provider: Provider, purpose: Purpose): ModelSetting =>
  MODEL_SETTINGS[provider][purpose];

export const LEVEL_LABELS: Record<Level, string> = {
  low: '하',
  medium: '중',
  high: '상',
  maximum: '최상',
};
export const REASONING_LABELS: Record<Reasoning, string> = { low: '하', medium: '중', high: '상' };

/** A text, or '' when it is missing or not one. */
const anyText = v.fallback(v.string(), '');
/** One of `options`, or `fallback`. */
const oneOf = <T extends string>(options: ReadonlyArray<T>, fallback: T) =>
  v.fallback(v.picklist(options), fallback);
/** A trimmed text, or `fallback` when it is missing, not a text, or blank. */
const trimmed = (fallback: string) =>
  v.fallback(
    v.pipe(
      v.string(),
      v.trim(),
      v.transform((value) => value || fallback),
    ),
    fallback,
  );

/**
 * Upstream's settings (sanitizeSettings), each field its default when it is missing or invalid.
 * The model lists are the ai plugin's at the time of reading, which include the user's own models.
 */
function settingsSchema() {
  const { defaultModel, isProvider, providerModelIds } = aiHelpers();
  const gemini = [...new Set([...providerModelIds('gemini'), ...providerModelIds('firebase')])];
  const deepSeek = providerModelIds('deepseek');
  const anthropic = providerModelIds('anthropic');
  const openAIApi = providerModelIds('openai-api');
  const codex = providerModelIds('codex');
  const antigravity = providerModelIds('antigravity');
  return v.pipe(
    v.fallback(v.custom<Record<string, unknown>>(isRecord), {}),
    v.object({
      provider: v.fallback(v.custom<Provider>(isProvider), 'gemini'),
      /** The ID of the ai plugin's connection to use, among the provider's. Empty: the first. */
      credential: anyText,
      compressionLevel: v.fallback(v.nullable(v.picklist(LEVELS)), null),
      /** Upstream's switch before its levels: on was the strongest level. */
      compressionEnabled: v.fallback(v.boolean(), false),
      additionalCompressionPrompt: anyText,
      /** The additional prompt's name before upstream renamed it. */
      compressionPrompt: anyText,
      geminiModel: oneOf(gemini, DEFAULT_GEMINI_MODEL.generate),
      geminiReviewModel: oneOf(gemini, DEFAULT_GEMINI_MODEL.review),
      deepSeekModel: oneOf(deepSeek, DEFAULT_DEEPSEEK_MODEL.generate),
      deepSeekReviewModel: oneOf(deepSeek, DEFAULT_DEEPSEEK_MODEL.review),
      anthropicModel: oneOf(anthropic, defaultModel('anthropic')),
      anthropicReviewModel: oneOf(anthropic, defaultModel('anthropic')),
      openAIApiModel: oneOf(openAIApi, defaultModel('openai-api')),
      openAIApiReviewModel: oneOf(openAIApi, defaultModel('openai-api')),
      openRouterModel: trimmed(defaultModel('openrouter')),
      /** Empty when the user emptied it: reviews then use the writing model. */
      openRouterReviewModel: v.fallback(v.pipe(v.string(), v.trim()), defaultModel('openrouter')),
      openAIModel: trimmed(''),
      openAIReviewModel: trimmed(''),
      codexModel: oneOf(codex, defaultModel('codex')),
      codexReviewModel: oneOf(codex, defaultModel('codex')),
      antigravityModel: oneOf(antigravity, defaultModel('antigravity')),
      antigravityReviewModel: oneOf(antigravity, defaultModel('antigravity')),
      reasoningLevel: oneOf(REASONINGS, 'medium'),
      reviewReasoningLevel: oneOf(REASONINGS, 'medium'),
    }),
    v.transform(
      ({
        compressionLevel,
        compressionEnabled,
        additionalCompressionPrompt,
        compressionPrompt,
        ...settings
      }) => ({
        ...settings,
        compressionLevel: compressionLevel ?? (compressionEnabled ? 'maximum' : 'low'),
        additionalCompressionPrompt: additionalCompressionPrompt || compressionPrompt,
      }),
    ),
  );
}

/** The provider and which of its credentials to call with, each purpose's model per kind of provider, and how hard it thinks. */
export type Settings = v.InferOutput<ReturnType<typeof settingsSchema>>;

/** Stored settings, with upstream's defaults for what is missing or invalid. */
export const readSettings = (stored: unknown): Settings => v.parse(settingsSchema(), stored);

/** Whom the settings have answer: the connection chosen, or the provider's first while none is chosen. */
export const connectionChoice = (settings: Pick<Settings, 'provider' | 'credential'>): AiChoice =>
  settings.credential
    ? { kind: 'explicit', id: settings.credential, provider: settings.provider }
    : { kind: 'automatic', provider: settings.provider };

/** The prompt for the writing model (buildPrompt). */
export function buildPrompt(source: string, additionalPrompt: string, level: Level): string {
  const extra = additionalPrompt.trim() ? `\n\n[사용자 추가 지침]\n${additionalPrompt.trim()}` : '';
  if (level === 'maximum') {
    return `${COMMON_COMPRESSION_PROMPT}${extra}\n\n[현재 작업]\n아래 원본 프롬프트를 위 절대 규칙대로 압축하라. 분석/설명/서문 없이 최종 압축 프롬프트만 출력.\n\n[원본 프롬프트]\n${source}`;
  }
  const selectedRule = {
    low: '[선택 강도: 하]\n원문 뉘앙스·의도·세부정보를 최대한 유지하고 표현만 정리하라. 중복도 의미 차이가 있으면 보존하라.',
    medium:
      '[선택 강도: 중]\n모든 의미와 제한을 보존하면서 중복을 제거하고 목록형·규칙형 문장으로 압축하라.',
    high: '[선택 강도: 상]\n글자수 절약을 우선하라. 의미·제한을 보존하면서 중복을 적극 제거하고 약어·한자·기호를 효율 원칙 범위에서 적극 사용하라.',
  }[level];
  return `${CONTROLLED_COMPRESSION_PROMPT}\n\n${selectedRule}${extra}\n\n[현재 작업]\n분석/설명/서문 없이 최종 결과만 출력.\n\n[원본 프롬프트]\n${source}`;
}

/** The prompt for the review model. */
export const buildReviewPrompt = (target: string): string =>
  `${REVIEW_PROMPT}\n\n[분석할 프롬프트]\n${target}`;

const TIMEOUT_MS = 120_000;
/** Each provider as error messages name it. */
const PROVIDER_NAMES: Record<Provider, string> = {
  gemini: 'Gemini',
  firebase: 'Firebase AI Logic',
  deepseek: 'DeepSeek',
  anthropic: 'Anthropic',
  'openai-api': 'OpenAI',
  openrouter: 'OpenRouter',
  openai: 'OpenAI 호환',
  codex: 'ChatGPT (Codex)',
  antigravity: 'Google Antigravity',
};

/** The thinking tokens upstream gives a model that takes a budget, for each level (buildGenerationConfig). */
const BUDGETS: Record<Reasoning, number> = { low: 1024, medium: 8192, high: 24_576 };
/** Where each level falls among the values of a model that lacks one of the three: the weakest, the middle one, and the strongest. */
const POSITION: Record<Reasoning, number> = { low: 0, medium: 0.5, high: 1 };

/**
 * A level as the model takes it, by what the ai plugin says of the model. A model with a thinking
 * budget gets upstream's budget and temperature. A model that lacks one of the three levels has them spread
 * over its own values, so DeepSeek, which thinks at "high" or "max" or not at all, has its thinking
 * off for 하, "high" for 중, and "max" for 상.
 */
function reasoningOptions(
  model: AiModel | undefined,
  level: Reasoning,
): Pick<GenerateOptions, 'temperature' | 'reasoning' | 'reasoningBudget'> {
  if (!model) {
    return {};
  }
  if (model.budget) {
    return {
      temperature: 0.2,
      reasoning: 'budget',
      reasoningBudget: Math.min(BUDGETS[level], model.budget.max),
    };
  }
  const values = model.reasoning.map(([, value]) => value).filter((value) => value !== 'default');
  if (REASONINGS.every((each) => values.includes(each))) {
    return { reasoning: level };
  }
  return values.length
    ? { reasoning: values[Math.round((values.length - 1) * POSITION[level])] }
    : {};
}

/**
 * What a purpose asks of the provider, apart from the credential to call with: its model, and its
 * reasoning level as that model takes it.
 */
export function requestOptions(
  settings: Settings,
  purpose: Purpose,
): Omit<GenerateOptions, 'credential'> {
  const { provider } = settings;
  const review = purpose === 'review';
  const level = review ? settings.reviewReasoningLevel : settings.reasoningLevel;
  const model =
    settings[modelSetting(provider, purpose)].trim() ||
    (review ? settings[modelSetting(provider, 'generate')].trim() : '');
  // As upstream calls: at once, one time, and with Gemini's own content filter.
  return {
    model,
    timeoutMs: TIMEOUT_MS,
    maxRetries: 0,
    ...reasoningOptions(getAi().describeModel('generate', { provider }, model), level),
  };
}

/**
 * The models to store when `connection` is chosen: each purpose's model that the connection cannot
 * be asked for, as when a sign-in's account lacks it, gives way to the one the ai plugin offers in
 * its place. A typed name stays.
 */
export function offeredModels(
  settings: Settings,
  connection: Pick<AiConnection, 'id' | 'provider'>,
): Partial<Settings> {
  const ai = getAi();
  const change: Partial<Settings> = {};
  for (const purpose of ['generate', 'review'] as const) {
    const key = modelSetting(connection.provider, purpose);
    const model = ai.offeredModel('generate', connection.id, settings[key]);
    if (model !== settings[key]) {
      change[key] = model;
    }
  }
  return change;
}

export const PLUGIN = { id: 'usernote-ai', name: '유저노트 AI' };
const FEATURES: Record<Purpose, { label: string; sends: Array<string> }> = {
  generate: { label: '유저노트 작성·압축', sends: ['유저노트', '추가 지침'] },
  review: { label: '유저노트 검토', sends: ['작성·압축 결과'] },
};

/** What the settings have each purpose ask of which connection, for the ai plugin's list of the features that use each. Both ask only when the user presses their button. */
export function featuresOf(settings: Settings): Array<AiFeature> {
  return (['generate', 'review'] as const).map((purpose) => ({
    id: purpose,
    label: FEATURES[purpose].label,
    operation: 'generate',
    choice: connectionChoice(settings),
    model: requestOptions(settings, purpose).model,
    sends: FEATURES[purpose].sends,
    settings: { place: '유저노트 편집 화면 > AI 작성·압축·검토' },
  }));
}

/** Sends the prompt and resolves to the model's answer, its text trimmed, or rejects with a message for the user. */
export async function generate(
  ai: Pick<Ai, 'resolve' | 'generate'>,
  prompt: string,
  settings: Settings,
  purpose: Purpose,
): Promise<AiGeneration> {
  if (!prompt.trim()) {
    throw new Error('AI에 보낼 내용이 비어 있음');
  }
  const chosen = ai.resolve('generate', connectionChoice(settings));
  if (!chosen.ok) {
    throw new Error(chosen.reason);
  }
  const result = await ai.generate(prompt, {
    ...requestOptions(settings, purpose),
    credential: chosen.connection.id,
    feature: { plugin: PLUGIN.id, feature: purpose },
  });
  if (!result.ok) {
    throw new Error(failure(PROVIDER_NAMES[settings.provider], result.error));
  }
  const text = result.value.text.trim();
  if (!text) {
    throw new Error('AI 응답에서 텍스트를 찾지 못함');
  }
  return { ...result.value, text };
}

/**
 * Why a call failed, for the user: upstream's wording for what a provider refused, by the ai
 * plugin's code for it, and the ai plugin's own account of anything else.
 */
function failure(name: string, error: AiError): string {
  if (error.code === 'authentication' && error.status) {
    return `${name} 인증 실패 (HTTP ${error.status})`;
  }
  if (error.code === 'rate-limit') {
    return `${name} 사용량/요청 한도 초과${error.status ? ` (HTTP ${error.status})` : ''}`;
  }
  if (error.code === 'provider' && error.status) {
    return `${name} API 오류 (${error.status}): ${error.message}`;
  }
  return error.message;
}

/** Drops the code fence a model may wrap its answer in. */
export function cleanupOutput(answer: string): string {
  return answer
    .replace(/^```(?:markdown|md|text)?\s*/i, '')
    .replace(/\s*```$/i, '')
    .trim();
}

/** The user note after adding the result under it or replacing it with the result. */
export function applyToNote(note: string, result: string, mode: 'append' | 'replace'): string {
  return mode === 'append'
    ? [note.trimEnd(), result.trim()].filter(Boolean).join('\n\n')
    : result.trim();
}

/** How much shorter the result is than the source, as the stats line shows it. Empty when either is empty. */
export function ratioText(source: string, result: string): string {
  if (!source.length || !result.length) {
    return '';
  }
  const reduction = Math.round((1 - result.length / source.length) * 1000) / 10;
  return `→ ${formatCount(result.length)}자 (${reduction >= 0 ? '-' : '+'}${Math.abs(reduction)}%)`;
}
