// Changing many settings at once: the quick presets, and the reset. Both start from the defaults
// and keep the API connection and everything stored per chat, as the userscript does.
import { defaultSettings, THINKING_FEATURES } from '../defaults.ts';
import type { Config } from '../defaults.ts';
import type { Store } from '../store/store.ts';
import { cloneJson } from '../util.ts';

const REASONING_SUFFIXES = ['Reasoning', 'Budget', 'OpenAIReasoning', 'DeepSeekReasoning'];

/** The settings of the API connection and of each feature's model. */
const API_KEYS = [
  'autoExtApiType',
  'autoExtCredential',
  'embeddingCredential',
  'refinerDecisionCredential',
  'autoExtKey',
  'autoExtVertexJson',
  'autoExtVertexLocation',
  'autoExtVertexProjectId',
  'autoExtFirebaseScript',
  'autoExtFirebaseAppCheckToken',
  'autoExtFirebaseEmbedKey',
  'autoExtGeminiEmbedKey',
  'autoExtDeepSeekKey',
  'autoExtDeepSeekThinking',
  'autoExtOpenAIBaseUrl',
  'autoExtOpenAIKey',
  'autoExtOpenAIFormat',
  'deepSeekPromptOverridesEnabled',
  'deepSeekJsonSystemPrompt',
  'autoExtModel',
  'autoExtCustomModel',
  'embeddingModel',
  'rerankModel',
  'rerankCustomModel',
  'refinerModel',
  'refinerCustomModel',
  'temporalRecallJudgeModel',
  'temporalRecallJudgeCustomModel',
  // Each feature's reasoning settings.
  ...THINKING_FEATURES.flatMap((feature) => REASONING_SUFFIXES.map((suffix) => feature + suffix)),
];

/** What a chat has accumulated, and the prompts the user wrote. */
const DURABLE_KEYS = [
  'urlPacks',
  'urlDisabledEntries',
  'urlAutoExtPacks',
  'urlCooldownMaps',
  'urlExtLogs',
  'urlInjLogs',
  'urlRefinerLogs',
  'urlTurnCounters',
  'autoPacks',
  'templates',
  'activeTemplateId',
  'temporalExtractPrompt',
  'temporalExtractSchema',
  'importPrompt',
  'importSchema',
  'temporalRecallJudgePrompt',
  'temporalRecallJudgeSchema',
  'refinerCustomPrompt',
  'refinerUseDynamic',
  'refinerTopics',
  'refinerPromptVersion',
  'prefix',
  'suffix',
  'oocFormat',
  'oocPromptVersion',
  'autoExtractPromptVersion',
  'migrationStatus',
  'localMigrationVersion',
  // The cloud save login is not in the userscript's list, which loses it on a reset.
  'backupServerId',
  'backupServerPassword',
  'backupServerToken',
  'backupServerTokenExpiresAt',
];

export interface Preset {
  name: string;
  desc: string;
  /** What the preset changes. Every setting it does not name gets its default (defaults.ts). */
  config: Partial<Config>;
}

export const PRESETS: Record<'beginner' | 'minimal' | 'advanced', Preset> = {
  beginner: {
    name: '기본 추천',
    desc: '의미 검색 + 8턴마다 로어 추출. 일반 RP용.',
    config: { autoExtTurns: 8, scanOffset: 3, maxEntries: 4, cooldownTurns: 8, aiMemoryTurns: 4 },
  },
  minimal: {
    name: '수동 검색',
    desc: '자동 추출을 끄고 수동 추출만 사용함. API 호출을 최소화함.',
    config: {
      autoExtEnabled: false,
      cooldownTurns: 6,
      loreBudgetChars: 250,
      loreBudgetMax: 400,
      firstEncounterWarning: false,
    },
  },
  advanced: {
    name: '정밀',
    desc: '5턴마다 로어 추출 + 후보 재정렬 + 응답 교정. 장문 RP용.',
    config: {
      embeddingWeight: 0.4,
      scanOffset: 3,
      maxEntries: 5,
      cooldownTurns: 8,
      loreBudgetChars: 400,
      loreBudgetMax: 700,
      importanceThreshold: 10,
      aiMemoryTurns: 4,
      rerankEnabled: true,
      refinerEnabled: true,
      refinerLoreMode: 'semantic',
    },
  },
};

/** The named settings that are set, including ones only the userscript knows, which a backup can bring. */
function pick(config: Config, keys: Array<string>): Record<string, unknown> {
  const all: Record<string, unknown> = config;
  return Object.fromEntries(
    keys.filter((key) => all[key] !== undefined).map((key) => [key, cloneJson(all[key])]),
  );
}

/** Sets every setting to its default, then the preset's, keeping the API connection and per-chat state. */
export function applyPreset(store: Store, preset: Preset): void {
  const { config } = store.settings;
  store.settings.replace({
    ...defaultSettings(),
    ...pick(config, DURABLE_KEYS),
    ...pick(config, API_KEYS),
    ...cloneJson(preset.config),
  });
}

/** Sets every setting to its default, keeping the API connection and per-chat state. */
export function resetSettings(store: Store): void {
  const { config } = store.settings;
  store.settings.replace({
    ...defaultSettings(),
    ...pick(config, API_KEYS),
    ...pick(config, DURABLE_KEYS),
  });
}
