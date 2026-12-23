// Default values, taken from userscript version 1.4.0.260706-universal.40: its core defaults
// (C.DEFAULTS) and its settings (defaultSettings). Settings for what this plugin leaves out, the
// Vertex provider, have no defaults here; a backup that carries them keeps them. The same goes for
// the userscript's API keys: the app's are the ai plugin's credentials, and the settings here only
// say which of them to use (autoExtCredential, embeddingCredential).
import { allRefinerTopics, buildDynamicPrompt, isStockRefinerPrompt } from './core/refine.ts';
import type { ChatMap, ExtLogItem, InjLogItem, RefLogItem } from './types.ts';
import * as prompts from './upstream/prompts.ts';
import { isRecord } from '../../lib/util.ts';

export const MAX_INPUT_CHARS = 2000;
export const TIMELINE_EVENT_TYPE = 'timeline_event';
export const TIMELINE_SCHEMA_VERSION = 1;

const RERANK_PROMPT = `Given the current RP conversation context, score each lore entry for INJECTION PRIORITY (1-5).

Scoring criteria:
5 = Directly referenced or contradicted in current scene
4 = Active character/location in current scene
3 = Related to active relationship or pending promise
2 = Background info that adds depth
1 = Not relevant to current scene

Rules:
- Pending promises near trigger conditions → boost to 4-5
- Inactive characters not in scene → cap at 2
- Return JSON array: [{"i":<index>,"s":<score>}]
- Sort by score descending
- Omit entries scoring 1

Context: "{context}"
Query: "{query}"

Entries:
{candidates}`;

/** Fallbacks the core functions use when a setting is absent. */
export const CORE_DEFAULTS = {
  loreBudgetChars: 350,
  loreBudgetMax: 600,
  sceneTagChars: 90,
  targetCharsPerEntry: { full: 140, compact: 70, micro: 35 },
  scanRange: 4,
  scanOffset: 2,
  maxEntries: 4,
  decayHalfLife: {
    identity: 15,
    character: 15,
    relationship: 8,
    first_encounter: 8,
    promise: 5,
    event: 4,
    scene: 2,
    default: 6,
  } as Record<string, number>,
  aiMemoryTurns: 3,
  nativeContextTokenBudget: 10_000,
  nativeContextMinTurns: 3,
  nativeContextMaxTurns: 16,
  embeddingModel: 'gemini-embedding-001',
  embeddingDimensions: 768,
  embeddingTaskType: 'RETRIEVAL_DOCUMENT',
  embeddingWeight: 0.4,
  embeddingThreshold: 0.3,
  temporalWeight: 0.18,
  activeEntityWeight: 0.25,
  relationshipGraphWeight: 0.22,
  unresolvedWeight: 0.28,
  maintenanceWeight: 0.12,
  timelineRecallWeight: 0.32,
  timelineNoCuePenalty: 0.35,
  temporalHintChars: 180,
  temporalEventMaxTriggers: 12,
  temporalEventMaxHooks: 8,
  temporalEventMaxLinkedLore: 12,
  temporalEventDefaultCompression: 'compact',
  activeCharBoost: 3.0,
  inactiveCharPenalty: 0.15,
  honorificMatrixChars: 80,
  prefix: '**OOC:Lore',
  suffix: '**',
  rerankPrompt: RERANK_PROMPT,
};

const ALL_TOPICS = {
  identityState: true,
  relationships: true,
  obligations: true,
  worldContinuity: true,
  majorScenes: true,
  importantLines: true,
};

export type ExtractTopic = keyof typeof ALL_TOPICS;

/** What an extraction looks for. A topic is on unless it is set to false: stored settings may name only some. */
const allTopics = (): Partial<Record<ExtractTopic, boolean>> => ({ ...ALL_TOPICS });

export function defaultSettings() {
  return {
    enabled: true,
    injectionControlVersion: 'split1',
    position: 'before' as 'before' | 'after',
    prefix: prompts.OOC_FORMATS.default.prefix,
    suffix: prompts.OOC_FORMATS.default.suffix,
    scanRange: 5,
    scanOffset: 2,
    maxEntries: 3,
    cooldownEnabled: true,
    cooldownTurns: 3,
    injectionCleanupEnabled: true,
    injectionCleanupTurns: 8,
    statusBadgeEnabled: true,
    strictMatch: true,
    similarityMatch: true,
    activeProject: '',

    autoExtEnabled: true,
    /** Plugin-only: automatic injection and extraction run only in chats with a lore pack switched on. */
    autoOnlyWithPacks: false,
    autoExtTurns: 5,
    autoExtScanRange: 5,
    autoExtOffset: 3,
    autoExtPack: '자동추출',
    autoExtMaxRetries: 2,
    autoExtApiType: 'key',
    /** The ID of the ai plugin's connection that generation uses, among those of the API type. Empty: the first. One that is gone is not replaced: nothing is generated until the user chooses again. */
    autoExtCredential: '',
    /** Likewise for embeddings, among the Gemini connections. */
    embeddingCredential: '',
    autoExtDeepSeekThinking: false,
    autoExtDeepSeekReasoning: 'high',
    autoExtOpenAIReasoning: 'off',
    deepSeekPromptOverridesEnabled: true,
    deepSeekJsonSystemPrompt:
      'Return only one valid json object. Do not output markdown fences, explanations, comments, or trailing text. Preserve the language of the source content. Follow the exact object shape requested by the user.',
    deepSeekPromptWithoutDb: prompts.DEFAULT_DEEPSEEK_AUTO_EXTRACT_PROMPT_WITHOUT_DB,
    deepSeekPromptWithDb: prompts.DEFAULT_DEEPSEEK_AUTO_EXTRACT_PROMPT_WITH_DB,
    deepSeekTemporalExtractPrompt: prompts.DEFAULT_DEEPSEEK_TEMPORAL_EXTRACT_PROMPT,
    deepSeekImportPrompt: prompts.DEFAULT_DEEPSEEK_IMPORT_PROMPT,
    autoExtModel: 'gemini-3-flash-preview',
    autoExtCustomModel: '',
    autoExtReasoning: 'medium',
    autoExtBudget: 2048,
    manualExtScanRange: 5,
    manualExtOffset: 3,
    autoExtractTopics: allTopics(),
    manualExtractTopics: allTopics(),
    batchExtReasoning: 'medium',
    batchExtBudget: 2048,
    autoExtPrefix: '',
    autoExtSuffix: '',
    autoExtIncludeDb: true,
    autoExtIncludePersona: true,
    autoExtPatchMode: true,
    autoExtDbDigestLimit: 40,

    temporalExtractEnabled: true,
    temporalExtractAutoEnabled: false,
    temporalExtractBatchEnabled: false,
    temporalExtractMode: 'after_general',
    temporalCriticEnabled: false,
    temporalMaxEventsPerPass: 5,
    temporalExtractReasoning: 'medium',
    temporalExtractBudget: 2048,
    temporalExtractPrompt: prompts.DEFAULT_TEMPORAL_EXTRACT_PROMPT,
    temporalExtractSchema: prompts.DEFAULT_TEMPORAL_EXTRACT_SCHEMA,
    timelineRetrievalEnabled: true,
    timelineRecallWeight: 0.32,
    timelineNoCuePenalty: 0.35,
    timelineRecallPoolLimit: 12,
    temporalInjectionEnabled: true,
    temporalRecallChars: 450,
    temporalRecallNaturalChars: 260,
    temporalRecallMaxEvents: 2,
    temporalRecallExplicitMaxEvents: 3,
    temporalRecallReserveChars: 120,
    temporalCompressionEnabled: true,
    temporalCompressionMinChars: 40,
    temporalCompressionApiEnabled: false,
    temporalCompressionTargetChars: 140,
    temporalCompressionPreserveFields: ['participants', 'location', 'hooks'],
    temporalRecallJudgeEnabled: false,
    temporalRecallJudgeModel: 'gemini-3.1-flash-lite',
    temporalRecallJudgeCustomModel: '',
    temporalRecallJudgeReasoning: 'minimal',
    temporalRecallJudgeBudget: 512,
    temporalRecallJudgeTimeoutMs: 8000,
    temporalRecallJudgeCandidateLimit: 6,
    temporalRecallFallbackMode: 'deterministic',
    temporalRecallJudgePrompt: prompts.DEFAULT_TEMPORAL_RECALL_JUDGE_PROMPT,
    temporalRecallJudgeSchema: prompts.DEFAULT_TEMPORAL_RECALL_JUDGE_SCHEMA,

    activeTemplateId: 'default',
    templates: [
      {
        id: 'default',
        name: '기본 프롬프트',
        isDefault: true,
        schema: prompts.DEFAULT_AUTO_EXTRACT_SCHEMA,
        promptWithoutDb: prompts.DEFAULT_AUTO_EXTRACT_PROMPT_WITHOUT_DB,
        promptWithDb: prompts.DEFAULT_AUTO_EXTRACT_PROMPT_WITH_DB,
        deepSeekPromptWithoutDb: prompts.DEFAULT_DEEPSEEK_AUTO_EXTRACT_PROMPT_WITHOUT_DB,
        deepSeekPromptWithDb: prompts.DEFAULT_DEEPSEEK_AUTO_EXTRACT_PROMPT_WITH_DB,
        deepSeekTemporalExtractPrompt: prompts.DEFAULT_DEEPSEEK_TEMPORAL_EXTRACT_PROMPT,
        deepSeekImportPrompt: prompts.DEFAULT_DEEPSEEK_IMPORT_PROMPT,
      },
    ] as Array<ExtractTemplate>,

    // Per-chat state, keyed by chat key ("chat:<id>").
    autoPacks: ['자동추출'],
    urlPacks: {} as ChatMap<Array<string>>,
    urlDisabledEntries: {} as ChatMap<Array<number>>,
    urlTurnCounters: {} as ChatMap<number>,
    urlCooldownMaps: {} as ChatMap<Record<string, number>>,
    urlAutoExtPacks: {} as ChatMap<string>,
    urlExtLogs: {} as ChatMap<Array<ExtLogItem>>,
    urlInjLogs: {} as ChatMap<Array<InjLogItem>>,
    urlRefinerLogs: {} as ChatMap<Array<RefLogItem>>,

    embeddingEnabled: true,
    activeCharDetection: true,
    decayEnabled: true,
    periodicRecallEnabled: true,
    loreBudgetChars: 300,
    loreBudgetMax: 500,
    compressionMode: 'auto',
    embeddingWeight: 0.35,
    useCompressedFormat: true,
    honorificMatrixEnabled: true,
    firstEncounterWarning: true,
    activeCharBoostEnabled: true,
    decayHalfLife: { ...CORE_DEFAULTS.decayHalfLife },
    embeddingModel: 'gemini-embedding-001',
    autoEmbedOnExtract: true,
    extractStatusBadgeEnabled: true,
    aiMemoryTurns: 3,
    adaptiveAiMemory: true,
    nativeContextTokenBudget: 10_000,
    nativeContextMinTurns: 3,
    nativeContextMaxTurns: 16,
    importanceGating: true,
    importanceThreshold: 12,
    pendingPromiseBoost: true,
    oocFormat: 'default',
    oocPromptVersion: prompts.OOC_FORMAT_VERSION,
    autoExtractPromptVersion: prompts.AUTO_EXTRACT_PROMPT_VERSION,
    rerankEnabled: false,
    rerankModel: 'gemini-3-flash-preview',
    rerankCustomModel: '',
    rerankReasoning: 'minimal',
    rerankBudget: 512,
    importReasoning: 'medium',
    importBudget: 2048,
    mergeReasoning: 'medium',
    mergeBudget: 2048,
    rerankPrompt: RERANK_PROMPT,

    // The response refiner.
    refinerEnabled: false,
    /** Applies a correction at once, without asking. */
    refinerAutoMode: false,
    refinerPassKeyword: 'PASS',
    refinerModel: 'gemini-3.1-flash-lite',
    refinerCustomModel: '',
    refinerReasoning: 'minimal',
    refinerBudget: 512,
    refinerContextTurns: 3,
    /** The prompt in use. With `refinerUseDynamic` it is the one built from `refinerTopics`. */
    refinerCustomPrompt: buildDynamicPrompt(allRefinerTopics()),
    refinerLoreMode: 'semantic',
    refinerMatchTurns: 5,
    refinerUseDynamic: true,
    refinerTopics: allRefinerTopics(),
    refinerPromptVersion: prompts.REFINER_PROMPT_VERSION,
    /** Asks a decision model first, and checks only the replies it doubts. */
    refinerDecisionEnabled: false,
    /**
     * The ID of the ai plugin's credential whose decision model is asked. Empty: the API connection's,
     * when its provider has a Decisions API. Otherwise none is asked until one is chosen (decide.ts).
     */
    refinerDecisionCredential: '',
    /** The model on OpenRouter's Decisions API. */
    refinerDecisionModel: '~typesafe/jev-latest',
    /** The model on Gemini's Decisions API. OpenAI's serves only gpt-6-luna. */
    refinerDecisionGeminiModel: 'gemini-decision-2',
    /** The decision model's probability, in percent, that a reply needs correcting, from which the refiner checks it. */
    refinerDecisionThreshold: 30,

    backupServerId: '',
    backupServerPassword: '',
    backupServerToken: '',
    backupServerTokenExpiresAt: 0,
  };
}

/** A set of extraction prompts the user can switch between. A prompt it leaves out falls back to the built-in one. */
export interface ExtractTemplate {
  id: string;
  name: string;
  isDefault?: boolean;
  schema?: string;
  promptWithoutDb?: string;
  promptWithDb?: string;
  deepSeekPromptWithoutDb?: string;
  deepSeekPromptWithDb?: string;
  deepSeekTemporalExtractPrompt?: string;
  deepSeekImportPrompt?: string;
}

/**
 * The features with reasoning settings of their own, by the prefix of those settings:
 * "<prefix>Reasoning", "<prefix>Budget", "<prefix>OpenAIReasoning", "<prefix>DeepSeekReasoning".
 */
export const THINKING_FEATURES = [
  'autoExt',
  'batchExt',
  'temporalExtract',
  'import',
  'merge',
  'rerank',
  'temporalRecallJudge',
  'refiner',
] as const;
export type ThinkingFeature = (typeof THINKING_FEATURES)[number];

type FeatureText = `${ThinkingFeature}${'Reasoning' | 'OpenAIReasoning' | 'DeepSeekReasoning'}`;
type FeatureNumber = `${ThinkingFeature}Budget`;

/** The settings that have no default: absent until the user or a backup sets them. */
const OPTIONAL_SETTINGS = {
  temporalGraphEnabled: 'boolean',
  autoTuneEmbeddingWeight: 'boolean',
  deltaSkipEnabled: 'boolean',
  deltaSkipTurns: 'number',
  activeEntityWeight: 'number',
  relationshipGraphWeight: 'number',
  temporalWeight: 'number',
  unresolvedWeight: 'number',
  maintenanceWeight: 'number',
  temporalHintChars: 'number',
  // Whole-chat extraction: turns a stretch holds, turns it shares with the one before, and tries per stretch.
  batchExtTurnsPerBatch: 'number',
  batchExtOverlap: 'number',
  batchExtMaxAttempts: 'number',
  // Text and URL conversion's prompt and schema, as the userscript's prompt editor saves them.
  importPrompt: 'string',
  importSchema: 'string',
} as const;

interface Kinds {
  string: string;
  number: number;
  boolean: boolean;
}

type OptionalSettings = {
  -readonly [K in keyof typeof OPTIONAL_SETTINGS]?: Kinds[(typeof OPTIONAL_SETTINGS)[K]];
} & { [K in FeatureText]?: string } & { [K in FeatureNumber]?: number };

export type Config = ReturnType<typeof defaultSettings> & OptionalSettings;

type Defaults = ReturnType<typeof defaultSettings>;
/** The settings of one type that always have a value, for code that reads or writes a setting it is given the name of. */
type SettingsOf<T> = {
  [K in keyof Defaults]: [Defaults[K]] extends [T]
    ? [T] extends [Defaults[K]]
      ? K
      : never
    : never;
}[keyof Defaults];
export type ToggleSetting = SettingsOf<boolean>;
export type NumberSetting = SettingsOf<number>;
export type TextSetting = SettingsOf<string>;

function kindOf(value: unknown): string {
  return Array.isArray(value) ? 'array' : value === null ? 'null' : typeof value;
}

function optionalKind(key: string): string | undefined {
  const optional: Record<string, string> = OPTIONAL_SETTINGS;
  if (key in optional) {
    return optional[key];
  }
  const feature = THINKING_FEATURES.find((prefix) => key.startsWith(prefix));
  if (!feature) {
    return undefined;
  }
  const rest = key.slice(feature.length);
  if (rest === 'Budget') {
    return 'number';
  }
  return rest === 'Reasoning' || rest === 'OpenAIReasoning' || rest === 'DeepSeekReasoning'
    ? 'string'
    : undefined;
}

/**
 * The settings in `stored`, which is a settings file or the settings of a backup. This is where
 * settings become typed: a value of another type than its setting's is dropped, and a setting that
 * is missing gets its default. A setting this plugin does not know is kept as it is, so a backup
 * from the userscript loses nothing on the way through.
 */
export function readSettings(stored: unknown): Config {
  const config: Config = defaultSettings();
  const settings: Record<string, unknown> = config;
  if (isRecord(stored)) {
    for (const [key, value] of Object.entries(stored)) {
      const kind = key in settings ? kindOf(settings[key]) : optionalKind(key);
      if (kind === undefined || kindOf(value) === kind) {
        settings[key] = value;
      }
    }
  }
  return adoptRefinerPrompt(config);
}

/**
 * Settings stored by a userscript with an older refiner prompt: a prompt that was the default of
 * its day becomes today's, with every topic on. A prompt the user wrote stays.
 */
function adoptRefinerPrompt(config: Config): Config {
  if (config.refinerPromptVersion === prompts.REFINER_PROMPT_VERSION) {
    return config;
  }
  if (isStockRefinerPrompt(config.refinerCustomPrompt)) {
    config.refinerTopics = allRefinerTopics();
    config.refinerUseDynamic = true;
    config.refinerCustomPrompt = buildDynamicPrompt(config.refinerTopics);
    config.refinerContextTurns = Math.max(config.refinerContextTurns || 0, 3);
  }
  config.refinerPromptVersion = prompts.REFINER_PROMPT_VERSION;
  return config;
}
