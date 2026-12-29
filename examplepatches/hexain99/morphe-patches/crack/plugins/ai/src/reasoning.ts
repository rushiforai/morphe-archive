// Reasoning: how hard a model is asked to think. A call names it with one of a few values, the same
// for every provider, and this file says which of them a model takes and what each becomes in its
// provider's request. A plugin offers a model's values and stores the one chosen; it never names a
// provider's own option.
import type { Option } from '../../lib/kit.tsx';
import { thinkingLevel } from './antigravity.ts';
import type { Provider } from './credentials.ts';

/**
 * How hard a call asks its model to think:
 * - `default`: nothing is asked, and the model thinks as it does by itself.
 * - `off`: no thinking, where the model can do without. Left out of a request that has no way to say it.
 * - `none`, `minimal`, `low`, `medium`, `high`, `xhigh`, `max`: the provider's level of that name.
 * - `budget`: as many thinking tokens as the call's `reasoningBudget`, for a model that takes a budget.
 */
export type AiReasoning =
  | 'default'
  | 'off'
  | 'none'
  | 'minimal'
  | 'low'
  | 'medium'
  | 'high'
  | 'xhigh'
  | 'max'
  | 'budget';

/** The fewest and the most thinking tokens a model takes as its budget. -1 lets the model decide. */
export interface AiBudget {
  min: number;
  max: number;
}

/** What a custom model says of its own reasoning, in place of what its provider and name suggest: none, levels, or a token budget. */
export type ReasoningOverride = 'none' | 'levels' | 'budget';
export const REASONING_OVERRIDES: ReadonlyArray<ReasoningOverride> = ['none', 'levels', 'budget'];

/** Gemini's thinking options: a level for Gemini 3, a token budget for Gemini 2.5. */
export interface ThinkingConfig {
  thinkingLevel?: string;
  thinkingBudget?: number;
}

/** The values a model takes, as the options a picker shows, with the limits of its budget when it takes one. */
export interface ReasoningControls {
  reasoning: Array<Option>;
  budget?: AiBudget;
}

const DEFAULT: Option = ['기본값', 'default'];
const MODEL_DEFAULT: Option = ['기본값 (모델 기본)', 'default'];
const GEMINI_LEVELS: Array<Option> = [
  ['최소', 'minimal'],
  ['낮음', 'low'],
  ['보통', 'medium'],
  ['높음', 'high'],
];
const EFFORTS: Array<Option> = [
  ['Low', 'low'],
  ['Medium', 'medium'],
  ['High', 'high'],
];
/** An OpenAI-style request leaves the effort out for the first two, and states each of the others. */
const OPENAI_STYLE: Array<Option> = [
  DEFAULT,
  ['보내지 않음', 'off'],
  ['None', 'none'],
  ['Minimal', 'minimal'],
  ...EFFORTS,
  ['XHigh', 'xhigh'],
  ['Max', 'max'],
];

const NONE: ReasoningControls = { reasoning: [DEFAULT] };

type GeminiKind = 'levels' | 'budget' | 'none';

/** How a Gemini model takes its thinking, by its name: a level from Gemini 3 on, a token budget for Gemini 2.5, and nothing for a name that tells neither. */
function geminiKind(model: string, override?: ReasoningOverride | ''): GeminiKind {
  if (override) {
    return override;
  }
  const name = model
    .trim()
    .toLowerCase()
    .replace(/^models\//, '');
  if (/^gemini-(([3-9]|\d{2,})(\.|-)|[a-z]+$)/.test(name)) {
    return 'levels';
  }
  return name.includes('gemini-2.5') ? 'budget' : 'none';
}

/** Gemini 2.5 Pro thinks with up to 32,768 tokens, and the Flash models with up to 24,576. */
const geminiBudget = (model: string): AiBudget => ({
  min: -1,
  max: model.toLowerCase().includes('pro') ? 32_768 : 24_576,
});

/** The fewest tokens a Gemini 2.5 model thinks with when it thinks at all. */
function geminiLeast(model: string): number {
  const name = model.toLowerCase();
  return name.includes('pro') ? 128 : name.includes('flash-lite') ? 512 : 1;
}

/**
 * The reasoning values a provider's model takes. A model whose name tells nothing, such as a typed
 * one, gets what every model of the provider takes, and for Gemini only the default: a custom
 * model's `override` says more.
 */
export function reasoningControls(
  provider: Provider,
  model: string,
  override?: ReasoningOverride | '',
): ReasoningControls {
  if (override === 'none') {
    return NONE;
  }
  switch (provider) {
    case 'gemini':
    case 'firebase': {
      const kind = geminiKind(model, override);
      if (kind === 'levels') {
        return { reasoning: [DEFAULT, ...GEMINI_LEVELS] };
      }
      if (kind === 'budget') {
        return {
          reasoning: [DEFAULT, ['끄기(2.5)', 'off'], ...GEMINI_LEVELS, ['예산', 'budget']],
          budget: geminiBudget(model),
        };
      }
      return NONE;
    }
    case 'deepseek':
      return { reasoning: [DEFAULT, ['끄기', 'off'], ['High', 'high'], ['Max', 'max']] };
    case 'anthropic':
      return { reasoning: [MODEL_DEFAULT, ...EFFORTS, ['XHigh', 'xhigh'], ['Max', 'max']] };
    case 'openai-api':
      return {
        reasoning: [
          MODEL_DEFAULT,
          ['None', 'none'],
          ...EFFORTS,
          ['XHigh', 'xhigh'],
          ['Max', 'max'],
        ],
      };
    case 'antigravity':
      return { reasoning: [MODEL_DEFAULT, ...EFFORTS, ['XHigh (Neon, Hydrogen)', 'xhigh']] };
    case 'openrouter':
    case 'openai':
    case 'codex':
      return { reasoning: OPENAI_STYLE };
  }
}

const clean = (reasoning: string | undefined): string =>
  (reasoning || '').trim().toLowerCase() || 'default';

/** The level a Gemini model that takes levels is asked at for a token budget. */
const levelOfBudget = (budget: number): string =>
  budget >= 4096 ? 'high' : budget >= 2048 ? 'medium' : budget >= 1024 ? 'low' : 'minimal';

const DEFAULT_BUDGET = 2048;

/**
 * The value among a model's own that a call with `reasoning` acts as, for a settings screen to show
 * what a call does with a stored value the model does not take. `default` when it acts as none.
 */
export function effectiveReasoning(
  model: { provider: Provider; reasoning: ReadonlyArray<Option>; budget?: AiBudget },
  reasoning: string | undefined,
  budget?: number,
): string {
  const value = clean(reasoning);
  const takes = (each: string) => model.reasoning.some(([, allowed]) => allowed === each);
  if (takes(value)) {
    return value;
  }
  let acted = 'default';
  if (model.provider === 'antigravity') {
    acted = thinkingLevel(value) ?? 'default';
  } else if (model.provider === 'deepseek') {
    acted = value === 'xhigh' ? 'max' : 'default';
  } else if ((model.provider === 'gemini' || model.provider === 'firebase') && !model.budget) {
    acted =
      value === 'budget'
        ? levelOfBudget(budget ?? DEFAULT_BUDGET)
        : value === 'off'
          ? 'minimal'
          : 'default';
  }
  return takes(acted) ? acted : 'default';
}

/** Gemini's thinking options for a value, as the model takes them. Empty when nothing is to be asked. */
function geminiThinking(
  model: string,
  kind: GeminiKind,
  value: string,
  budget: number,
): ThinkingConfig {
  if (value === 'default' || kind === 'none') {
    return {};
  }
  if (kind === 'levels') {
    const level =
      value === 'budget'
        ? levelOfBudget(Math.max(0, budget))
        : value === 'off'
          ? 'minimal'
          : ['minimal', 'low', 'medium', 'high'].includes(value)
            ? value
            : '';
    if (!level) {
      return {};
    }
    // A Pro model has no "minimal" level.
    return {
      thinkingLevel: level === 'minimal' && model.toLowerCase().includes('pro') ? 'low' : level,
    };
  }
  // Gemini 2.5 Pro cannot stop thinking.
  if (value === 'off') {
    return model.toLowerCase().includes('pro') ? {} : { thinkingBudget: 0 };
  }
  if (value === 'budget') {
    // -1 lets the model decide, and 0 stops the thinking of a model that can do without.
    if (budget < 0 || (budget === 0 && !model.toLowerCase().includes('pro'))) {
      return { thinkingBudget: Math.max(-1, budget) };
    }
    return {
      thinkingBudget: Math.min(geminiBudget(model).max, Math.max(geminiLeast(model), budget)),
    };
  }
  const budgets: Partial<Record<string, number>> = {
    minimal: 512,
    low: 1024,
    medium: 2048,
    high: 4096,
  };
  const thinkingBudget = budgets[value];
  return thinkingBudget === undefined ? {} : { thinkingBudget };
}

/** Gemini, also through Firebase. The options are empty when nothing is to be asked. */
interface GeminiReasoning {
  thinkingConfig: ThinkingConfig;
}
/** DeepSeek's thinking is on at one of two efforts, or off. */
type DeepSeekReasoning = { thinking: true; effort: 'high' | 'max' } | { thinking: false };
/** Every other provider takes a level, or "off" to leave it out of the request. */
interface EffortReasoning {
  effort: string;
}

interface Reasonings {
  gemini: GeminiReasoning;
  firebase: GeminiReasoning;
  deepseek: DeepSeekReasoning;
  anthropic: EffortReasoning;
  'openai-api': EffortReasoning;
  openrouter: EffortReasoning;
  openai: EffortReasoning;
  codex: EffortReasoning;
  antigravity: EffortReasoning;
}
/** A call's reasoning in the request options of one provider. */
export type ReasoningOf<P extends Provider> = Reasonings[P];

/** A call's reasoning as the call names it. */
interface NamedReasoning {
  model: string;
  value: string;
  budget: number;
  override?: ReasoningOverride | '';
}

const geminiReasoning = ({ model, value, budget, override }: NamedReasoning): GeminiReasoning => ({
  thinkingConfig: geminiThinking(model, geminiKind(model, override), value, budget),
});

const effortReasoning = ({ value, override }: NamedReasoning): EffortReasoning => ({
  effort: override === 'none' || value === 'default' || value === 'budget' ? 'off' : value,
});

const PROVIDER_REASONING: { [P in Provider]: (named: NamedReasoning) => ReasoningOf<P> } = {
  gemini: geminiReasoning,
  firebase: geminiReasoning,
  deepseek: ({ value }) =>
    value === 'off'
      ? { thinking: false }
      : { thinking: true, effort: value === 'max' || value === 'xhigh' ? 'max' : 'high' },
  anthropic: effortReasoning,
  'openai-api': effortReasoning,
  openrouter: effortReasoning,
  openai: effortReasoning,
  codex: effortReasoning,
  antigravity: effortReasoning,
};

/**
 * What a call's reasoning becomes for its provider's request:
 * - Gemini, also through Firebase: a thinking level or a token budget, as the model takes it.
 * - DeepSeek: thinking off, or on at "high" or "max". Any other value is asked at "high".
 * - Claude: its effort. OpenAI, OpenRouter, an OpenAI-compatible server, and Codex: the reasoning effort,
 *   left out for "default" and "off". Antigravity: the model's thinking tier.
 * Apart from DeepSeek's, a value the model does not take asks nothing, so the model thinks as it
 * does by itself.
 */
export function providerReasoning<P extends Provider>(
  provider: P,
  model: string,
  reasoning: string | undefined,
  budget?: number,
  override?: ReasoningOverride | '',
): ReasoningOf<P> {
  return PROVIDER_REASONING[provider]({
    model,
    value: clean(reasoning),
    budget: budget ?? DEFAULT_BUDGET,
    override,
  });
}
