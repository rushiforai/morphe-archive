// The models each provider offers, for the plugins that let the user choose one, and the model a
// call without one asks. Antigravity offers each account its own, so a list is for a credential.
// Users can also define custom models in AI settings, which are appended under "사용자 정의" for
// every plugin's picker.
import * as v from 'valibot';
import type { Option, OptionGroup } from '../../lib/kit.tsx';
import { ANTIGRAVITY_DEFAULT_MODEL, antigravityModels } from './antigravity.ts';
import { CODEX_DEFAULT_MODEL, CODEX_MODELS } from './codex.ts';
import type { AiOperation } from './connections.ts';
import { providerSchema } from './credentials.ts';
import type { CredentialOf, Provider } from './credentials.ts';
import { decisionModels, decisionProviderOf } from './decide.ts';
import { REASONING_OVERRIDES, reasoningControls } from './reasoning.ts';
import type { AiBudget, ReasoningOverride } from './reasoning.ts';
import { lineField, listById, record, textField } from './util.ts';

/** A model the user added in AI settings, shown in every plugin's model picker for its provider. */
const customModelSchema = v.object({
  /** Never changes, so edits keep their identity. */
  id: v.string(),
  provider: providerSchema,
  /** The model ID sent to the provider, trimmed. */
  model: lineField,
  /** What pickers show for the model, as typed. Falls back to `model` when empty. */
  label: textField,
  /** How the model takes its reasoning, when its provider and name do not tell: '' leaves it to them. */
  reasoning: v.fallback(v.picklist(['', ...REASONING_OVERRIDES]), ''),
});
export type CustomModel = v.InferOutput<typeof customModelSchema>;

/** A stored document of custom models. One without an ID or a known provider is left out. */
const customModelsFileSchema = v.pipe(
  record,
  v.object({
    models: listById(customModelSchema),
  }),
);

/** The document of the plugin's database that holds the custom models. */
export const CUSTOM_MODELS_DOCUMENT = 'custom-models';

/** A custom model with the fields given. What is missing or of another type gets its default. */
export function customModelOf(
  id: string,
  provider: Provider,
  fields: Record<string, unknown>,
): CustomModel {
  // Every other field falls back to its default, so only an ID or provider the types rule out fails.
  return v.parse(customModelSchema, { ...fields, id, provider });
}

/** The custom models in a stored document. One without an ID or a known provider is left out. */
export function readCustomModels(stored: unknown): Array<CustomModel> {
  const result = v.safeParse(customModelsFileSchema, stored);
  return result.success ? result.output.models : [];
}

/** What a custom model shows as in a picker: its label, or its model ID while it has none. */
export function customModelLabel(entry: Pick<CustomModel, 'label' | 'model'>): string {
  return entry.label.trim() || entry.model;
}

/** Gemini's, with an API key or through Firebase AI Logic. */
const GEMINI: Array<OptionGroup> = [
  [
    'Gemini 4',
    [
      ['Helium', 'gemini-helium'],
      ['4 Carbon', 'gemini-4-carbon'],
      ['4 Neon', 'gemini-4-neon'],
      ['4 Hydrogen', 'gemini-4-hydrogen'],
    ],
  ],
  [
    'Gemini 3.x',
    [
      ['3.5 Flash Lite', 'gemini-3.5-flash-lite'],
      ['3.1 Flash Lite', 'gemini-3.1-flash-lite'],
      ['3.8 Flash', 'gemini-3.8-flash'],
      ['3.6 Flash', 'gemini-3.6-flash'],
      ['3.0 Flash (Preview)', 'gemini-3-flash-preview'],
      ['3.1 Pro (Preview)', 'gemini-3.1-pro-preview'],
    ],
  ],
  ['Gemini 2.5', [['2.5 Flash Lite', 'gemini-2.5-flash-lite']]],
];

const CLAUDE: Array<Option> = [
  ['Fable 5.2', 'claude-fable-5-2'],
  ['Opus 5.5', 'claude-opus-5-5'],
  ['Sonnet 5.5', 'claude-sonnet-5-5'],
  ['Haiku 5.5', 'claude-haiku-5-5'],
];

/** OpenRouter's names for the models of Gemini, Claude, and ChatGPT, which name Claude's versions with a dot. */
const OPENROUTER_MIRRORS: Array<OptionGroup> = [
  [
    'Google',
    GEMINI.flatMap(([, options]) =>
      options.map(([label, id]): Option => [
        label.startsWith('Gemini') ? label : `Gemini ${label}`,
        `google/${id}`,
      ]),
    ),
  ],
  [
    'Anthropic',
    CLAUDE.map(([label, id]) => [
      `Claude ${label}`,
      `anthropic/${id.replace(/-(\d+)-(\d+)$/, '-$1.$2')}`,
    ]),
  ],
  ['OpenAI', CODEX_MODELS.map(([label, id]) => [label, `openai/${id}`])],
];

/** Each provider's models. An Antigravity sign-in's account may have only some of its catalog. */
const MODELS: Record<
  Provider,
  (credential?: Pick<CredentialOf<'antigravity'>, 'models'> | null) => Array<OptionGroup>
> = {
  gemini: () => GEMINI,
  firebase: () => GEMINI,
  deepseek: () => [
    [
      'DeepSeek V4',
      [
        ['V4 Flash', 'deepseek-v4-flash'],
        ['V4 Pro', 'deepseek-v4-pro'],
      ],
    ],
  ],
  anthropic: () => [['Claude', CLAUDE]],
  // Codex's models are the ones OpenAI's API serves, under the same names.
  'openai-api': () => [['OpenAI', CODEX_MODELS]],
  openrouter: () => [
    [
      'OpenRouter',
      [
        ['Auto Router', 'openrouter/auto'],
        ['Free Models Router', 'openrouter/free'],
      ],
    ],
    ...OPENROUTER_MIRRORS,
    [
      'DeepSeek',
      [
        ['DeepSeek V4.1 Flash', 'deepseek/deepseek-v4.1-flash'],
        ['DeepSeek V4 Flash', 'deepseek/deepseek-v4-flash'],
        ['DeepSeek V4 Pro', 'deepseek/deepseek-v4-pro'],
      ],
    ],
  ],
  // An OpenAI-compatible server serves whatever its owner set up: the user types the name.
  openai: () => [],
  codex: () => [['ChatGPT (Codex)', CODEX_MODELS]],
  antigravity: (credential) => [['Google Antigravity', antigravityModels(credential)]],
};

const DEFAULT_MODEL: Record<Provider, string> = {
  gemini: 'gemini-3-flash-preview',
  firebase: 'gemini-3-flash-preview',
  deepseek: 'deepseek-v4-flash',
  anthropic: 'claude-haiku-5-5',
  'openai-api': 'gpt-6-luna',
  openrouter: 'google/gemini-3-flash-preview',
  openai: '',
  codex: CODEX_DEFAULT_MODEL,
  antigravity: ANTIGRAVITY_DEFAULT_MODEL,
};

/**
 * The models a provider offers, grouped under headings: those the chosen credential can call, or
 * all of the provider's without one, followed by any custom models the user added for that
 * provider. Empty for a provider that takes a typed name and has no custom models.
 */
export function providerModels(
  provider: Provider,
  credential?: Pick<CredentialOf<'antigravity'>, 'models'> | null,
  customModels: ReadonlyArray<CustomModel> = [],
): Array<OptionGroup> {
  const builtIn = MODELS[provider](credential);
  const seen = new Set(builtIn.flatMap(([, options]) => options.map(([, id]) => id)));
  const custom: Array<Option> = [];
  for (const entry of customModels) {
    // Firebase AI Logic calls Gemini's models, so Gemini custom models apply to Firebase too.
    const matches =
      entry.provider === provider || (provider === 'firebase' && entry.provider === 'gemini');
    if (!matches || !entry.model || seen.has(entry.model)) {
      continue;
    }
    seen.add(entry.model);
    custom.push([customModelLabel(entry), entry.model]);
  }
  return custom.length ? [...builtIn, ['사용자 정의', custom]] : builtIn;
}

/** The names of every model of a provider, built-in and custom, whichever credential calls it. */
export function providerModelIds(
  provider: Provider,
  customModels: ReadonlyArray<CustomModel> = [],
): Array<string> {
  return providerModels(provider, undefined, customModels).flatMap(([, options]) =>
    options.map(([, id]) => id),
  );
}

/** The model a call asks when it names none: the provider's fast one. '' for a provider that has no default. */
export function defaultModel(provider: Provider): string {
  return DEFAULT_MODEL[provider];
}

/** The embedding models of the providers that list them. An OpenAI-compatible server's is a typed name. */
const EMBEDDING_MODELS: Partial<Record<Provider, Array<OptionGroup>>> = {
  gemini: [
    [
      'Gemini Embedding',
      [
        ['gemini-embedding-001', 'gemini-embedding-001'],
        ['gemini-embedding-2', 'gemini-embedding-2'],
      ],
    ],
  ],
  'openai-api': [
    [
      'OpenAI Embedding',
      [
        ['text-embedding-3-small', 'text-embedding-3-small'],
        ['text-embedding-3-large', 'text-embedding-3-large'],
      ],
    ],
  ],
};

/**
 * A model as a plugin's picker and its calls need to know it: what to show, what it can be asked,
 * and how hard it can be asked to think. Plain data, made anew whenever it is asked for.
 */
export interface AiModel {
  /** The name a call asks for it by. */
  id: string;
  label: string;
  /** The heading a picker shows it under. '' for a typed name. */
  group: string;
  provider: Provider;
  /** The operations the provider lists it for. A typed name has the one it was described for. */
  operations: ReadonlyArray<AiOperation>;
  /** The reasoning values a writing call may name, as the options a picker shows. Empty for a model that does not write. */
  reasoning: Array<Option>;
  /** The limits of `reasoningBudget`, when `reasoning` has "budget". */
  budget?: AiBudget;
  /** Whether a list has it. False for a name the user typed, which the provider may serve all the same. */
  listed: boolean;
  /** False when the provider lists it and the connection's account cannot call it. A typed name is taken on the user's word. */
  available: boolean;
}

const idsOf = (groups: ReadonlyArray<OptionGroup>): Array<string> =>
  groups.flatMap(([, options]) => options.map(([, id]) => id));

/** The models a provider lists for an operation, whichever connection calls it. */
function listedGroups(
  operation: AiOperation,
  provider: Provider,
  customModels: ReadonlyArray<CustomModel>,
): Array<OptionGroup> {
  if (operation === 'generate') {
    return providerModels(provider, undefined, customModels);
  }
  if (operation === 'embed') {
    return EMBEDDING_MODELS[provider] ?? [];
  }
  const decisions = decisionProviderOf(provider);
  return decisions ? decisionModels(decisions) : [];
}

const OPERATIONS: ReadonlyArray<AiOperation> = ['generate', 'decide', 'embed'];

/** What a custom model says of its own reasoning, or '' for a built-in model, a typed name, and a custom model that says nothing. */
export function reasoningOverride(
  provider: Provider,
  model: string,
  customModels: ReadonlyArray<CustomModel>,
): ReasoningOverride | '' {
  if (idsOf(MODELS[provider]()).includes(model)) {
    return '';
  }
  const entry = customModels.find(
    (each) =>
      each.model === model &&
      (each.provider === provider || (provider === 'firebase' && each.provider === 'gemini')),
  );
  return entry ? entry.reasoning : '';
}

function descriptor(
  provider: Provider,
  id: string,
  label: string,
  group: string,
  described: AiOperation,
  customModels: ReadonlyArray<CustomModel>,
  listed: boolean,
  available: boolean,
): AiModel {
  const listedFor = OPERATIONS.filter((operation) =>
    idsOf(listedGroups(operation, provider, customModels)).includes(id),
  );
  const operations = listedFor.includes(described) ? listedFor : [...listedFor, described];
  const controls = operations.includes('generate')
    ? reasoningControls(provider, id, reasoningOverride(provider, id, customModels))
    : { reasoning: [] };
  return { id, label, group, provider, operations, ...controls, listed, available };
}

/**
 * The models a provider offers for an operation, in the order a picker shows them. `writing` is the
 * writing models of one connection, which may be fewer than the provider's; without it they are the
 * provider's.
 */
export function modelDescriptors(
  operation: AiOperation,
  provider: Provider,
  customModels: ReadonlyArray<CustomModel> = [],
  writing?: ReadonlyArray<OptionGroup>,
): Array<AiModel> {
  const groups =
    operation === 'generate' && writing ? writing : listedGroups(operation, provider, customModels);
  return groups.flatMap(([group, options]) =>
    options.map(([label, id]) =>
      descriptor(provider, id, label, group, operation, customModels, true, true),
    ),
  );
}

/**
 * One model of a provider for an operation: the listed one with the name, or the name as the user
 * typed it, which gets what every model of the provider takes and nothing its name does not tell.
 */
export function describeModel(
  operation: AiOperation,
  provider: Provider,
  id: string,
  customModels: ReadonlyArray<CustomModel> = [],
  writing?: ReadonlyArray<OptionGroup>,
): AiModel {
  const offered = modelDescriptors(operation, provider, customModels, writing).find(
    (model) => model.id === id,
  );
  if (offered) {
    return offered;
  }
  const elsewhere = idsOf(listedGroups(operation, provider, customModels)).includes(id);
  return descriptor(provider, id, id, '', operation, customModels, false, !elsewhere);
}
