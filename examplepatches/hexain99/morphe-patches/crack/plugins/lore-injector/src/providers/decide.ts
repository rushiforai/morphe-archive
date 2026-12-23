// The refiner's decision model: which of the ai plugin's connections and which model the settings
// choose, and the call, which the ai plugin makes, with its cost logged.
import { aiHelpers } from '../../../ai/src/api.ts';
import type {
  Ai,
  AiChoice,
  AiConnection,
  DecisionProvider,
  NoulQuestion,
} from '../../../ai/src/api.ts';
import type { Config } from '../defaults.ts';
import type { CallCost } from '../types.ts';
import type { CostContext, CostLog } from './cost.ts';
import { connectionChoice, featureRef, providerOf } from './generate.ts';
import { apiTypeLabel } from './models.ts';

/** The decision model the settings choose for a Decisions API. OpenAI's serves one model alone. */
function decisionModel(config: Config, provider: DecisionProvider): string {
  const chosen =
    provider === 'gemini'
      ? config.refinerDecisionGeminiModel
      : provider === 'openrouter'
        ? config.refinerDecisionModel
        : '';
  return chosen || aiHelpers().defaultDecisionModel(provider);
}

/** The connection and model the refiner's decision model is asked on, or why there is none, for the user to read. */
export type DecisionChoice =
  | { credential: AiConnection; provider: DecisionProvider; model: string }
  | { reason: string };

/**
 * Whom the settings have judge a reply: the decision connection chosen for it, or else the API
 * connection, which the empty setting inherits, when its provider has a Decisions API. A connection
 * is never stood in for: one that was chosen and then removed judges nothing, whether it was chosen
 * to judge or is the API connection, and an API connection without a Decisions API, such as
 * DeepSeek's, does not send the judgment to another provider's connection.
 */
export function decisionChoice(config: Config, resolve: Ai['resolve']): DecisionChoice {
  if (config.refinerDecisionCredential) {
    const judge = resolve('decide', { kind: 'explicit', id: config.refinerDecisionCredential });
    if (judge.ok) {
      return chosen(config, judge.connection);
    }
    if (judge.code === 'missing-connection') {
      return { reason: '고른 판단 연결이 삭제됨. 판단 연결을 다시 고를 것.' };
    }
    return {
      reason:
        judge.code === 'unsupported-operation'
          ? '고른 판단 연결에 판단 모델 API가 없음. 판단 연결을 다시 고를 것.'
          : judge.reason,
    };
  }
  const inherited = inheritedJudge(config);
  if (!inherited) {
    return {
      reason: `${apiTypeLabel(config.autoExtApiType)} 연결에는 판단 모델 API가 없음. 판단 연결을 따로 고를 것.`,
    };
  }
  const judge = resolve('decide', inherited);
  return judge.ok ? chosen(config, judge.connection) : { reason: judge.reason };
}

/** Whom the empty decision setting inherits: the API connection, when its provider has a Decisions API, and otherwise nobody. */
export function inheritedJudge(config: Config): AiChoice | null {
  const writer = providerOf(config.autoExtApiType);
  return writer && aiHelpers().decisionProviderOf(writer)
    ? connectionChoice(writer, config.autoExtCredential)
    : null;
}

function chosen(config: Config, credential: AiConnection): DecisionChoice {
  const provider = aiHelpers().decisionProviderOf(credential.provider);
  return provider
    ? { credential, provider, model: decisionModel(config, provider) }
    : { reason: '고른 판단 연결에 판단 모델 API가 없음. 판단 연결을 다시 고를 것.' };
}

/** A call of a decision model, with what its cost is logged under. */
export interface DecideRequest {
  /** The ID of the ai plugin's connection to ask. */
  credential: string;
  model: string;
  /** What the questions are about. */
  state: Record<string, unknown>;
  questions: Record<string, NoulQuestion>;
  timeoutMs?: number;
  costContext?: CostContext | null;
}

/** The probability of each question's statement, by question ID, or why there is none. */
export type DecideResult =
  | { nouls: Record<string, number>; cost: CallCost | null }
  | { error: string };

/** Never rejects: a call that fails resolves to an error. */
export type Decide = (request: DecideRequest) => Promise<DecideResult>;

export function createDecide(ai: Pick<Ai, 'decide'>, costs: CostLog): Decide {
  return async ({ credential, model, state, questions, timeoutMs, costContext }) => {
    const answer = await ai.decide(state, questions, {
      credential,
      model,
      timeoutMs,
      feature: featureRef(costContext, 'refine-decision'),
    });
    let cost: CallCost | null = null;
    try {
      const ctx = costContext || { feature: 'decide', chatKey: 'global' };
      // Every answer the provider billed is logged, also one that cannot be used. Tokens it did not report are logged as a call of unknown cost, never with a guess.
      for (const usage of answer.usage) {
        cost = costs.record({
          chatKey: ctx.chatKey,
          feature: ctx.feature,
          model,
          inTok: usage.tokens === 'reported' ? usage.inTok : 0,
          outTok: usage.tokens === 'reported' ? usage.outTok : 0,
          uncounted: usage.tokens !== 'reported',
          cost: usage.cost,
        });
      }
    } catch {
      // The cost log is not worth failing a decision for.
    }
    return answer.ok
      ? { nouls: answer.value.probabilities, cost }
      : { error: answer.error.message };
  };
}
