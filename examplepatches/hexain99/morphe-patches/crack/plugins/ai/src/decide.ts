// Decision models: models that answer typed questions about a state with probabilities instead of
// text. Three APIs serve them, each with its own request shape: OpenRouter's Decisions API
// (TypeSafe's Jev and others, openrouter.ai/docs/guides/community/jev), OpenAI's
// (platform.openai.com/docs/guides/decisions, GPT-6 Luna), and Gemini's (Gemini Decision). Only
// yes-or-no questions are asked here.
import type { AbortSignalLike } from '@azure/abort-controller';
import { isRecord } from '../../lib/util.ts';
import { isError, logged, missingConnection, post, refused, retrying, unreadable } from './call.ts';
import type { Credential, CredentialOf, Provider } from './credentials.ts';
import type { AiFeatureRef } from './features.ts';
import type { Usage } from './generate.ts';
import type { AiDecision, AiError, AiResult } from './result.ts';
import type { Option, OptionGroup } from '../../lib/kit.tsx';

export type DecisionProvider = 'openrouter' | 'openai-api' | 'openai' | 'gemini';

/** OpenAI's Decisions API serves this model alone. */
const OPENAI_DECISION_MODEL = 'gpt-6-luna';
const GEMINI_DECISION_MODELS = ['gemini-decision-2', 'gemini-decision-1'];
const OPENROUTER_DECISION_MODEL = '~typesafe/jev-latest';
/**
 * OpenRouter's latest aliases of the general decision models, each following the newest model of
 * its family, by maker. OpenAI's, Microsoft's, and Cloudflare's have no alias, so they are listed
 * by their own IDs.
 */
const OPENROUTER_DECISION_MODELS: Array<OptionGroup> = [
  ['TypeSafe', [['Jev', OPENROUTER_DECISION_MODEL]]],
  ['OpenAI', [['GPT-6 Luna Decisions', 'openai/gpt-6-luna-decisions']]],
  ['Microsoft', [['Microsoft Decision 1.1', 'microsoft/microsoft-decision-1.1']]],
  ['Google', [['Gemini Decision', '~google/gemini-decision-latest']]],
  [
    'Perplexity',
    [
      ['Decider', '~perplexity/pplx-decider-latest'],
      ['Decider Flash (무료)', '~perplexity/pplx-decider-flash-latest:free'],
    ],
  ],
  ['Cloudflare', [['Clef 2', 'cloudflare/clef-2']]],
  [
    'Liquid AI',
    [
      ['d1', '~liquid/d1-latest'],
      ['d1-ultra', '~liquid/d1-ultra-latest'],
    ],
  ],
];

/** The Decisions API a credential's provider has, or null when it has none. */
export function decisionProviderOf(provider: Provider): DecisionProvider | null {
  return provider === 'gemini' ||
    provider === 'openai-api' ||
    provider === 'openai' ||
    provider === 'openrouter'
    ? provider
    : null;
}

/** Whether a credential's provider has a Decisions API. */
export const decides = (credential: Credential): credential is CredentialOf<DecisionProvider> =>
  decisionProviderOf(credential.provider) !== null;

/** The decision model a Decisions API is asked when the call names none. */
export function defaultDecisionModel(provider: DecisionProvider): string {
  return provider === 'openai-api' || provider === 'openai'
    ? OPENAI_DECISION_MODEL
    : provider === 'gemini'
      ? GEMINI_DECISION_MODELS[0]
      : OPENROUTER_DECISION_MODEL;
}

/** The decision models a Decisions API offers, by maker. */
export function decisionModels(provider: DecisionProvider): Array<OptionGroup> {
  if (provider === 'openai-api' || provider === 'openai') {
    return [['OpenAI', [['GPT-6 Luna', OPENAI_DECISION_MODEL]]]];
  }
  return provider === 'gemini'
    ? [['Google', GEMINI_DECISION_MODELS.map((id): Option => [id, id])]]
    : OPENROUTER_DECISION_MODELS;
}

/** A question whose answer is the probability that its statement is true. */
export interface NoulQuestion {
  instructions: string;
  criteria: { true: string; false: string };
}

const OPENROUTER_URL = 'https://openrouter.ai/api/v1/decisions';
const OPENAI_URL = 'https://api.openai.com/v1/decisions';
const GEMINI_URL = 'https://generativelanguage.googleapis.com/v1beta/decisions';

/** The Decisions endpoint of an OpenAI-compatible server, from the URL its credential names for chat. */
function openAIDecisionsUrl(baseUrl: string): string {
  let base = baseUrl
    .trim()
    .replace(/\/+$/, '')
    .replace(/\/(chat\/completions|responses|messages)$/i, '');
  if (/^https?:\/\/api\.openai\.com$/i.test(base)) {
    base += '/v1';
  }
  return `${base}/decisions`;
}

interface Wire {
  model: string;
  url: string;
  headers: Record<string, string>;
  body: unknown;
  /** The probability each question's statement is true, by question ID, or why the answer has none. */
  read(body: Record<string, unknown>): Record<string, number> | string;
  /** The input and output tokens the answer reports, when it does. */
  tokens(usage: Record<string, unknown>): [number | undefined, number | undefined];
}

const num = (value: unknown) =>
  typeof value === 'number' && Number.isFinite(value) ? value : undefined;

/** The request to the credential's Decisions API, or why it cannot be asked. */
function wireOf(
  credential: Credential,
  named: string | undefined,
  state: Record<string, unknown>,
  questions: Record<string, NoulQuestion>,
): Wire | AiError {
  if (!decides(credential)) {
    return {
      code: 'unsupported-operation',
      message: '판단 모델 API가 없는 연결',
      retryable: false,
    };
  }
  if (!credential.key) {
    return { code: 'authentication', message: 'API 키 없음', retryable: false };
  }
  const model = named || defaultDecisionModel(credential.provider);
  const ids = Object.keys(questions);
  const json = { 'Content-Type': 'application/json' };
  if (credential.provider === 'openai-api' || credential.provider === 'openai') {
    return {
      model,
      url:
        credential.provider === 'openai' && credential.baseUrl
          ? openAIDecisionsUrl(credential.baseUrl)
          : OPENAI_URL,
      headers: { ...json, Authorization: `Bearer ${credential.key}` },
      // A predicate has no criteria, so they go in its instructions.
      body: {
        model,
        input: [{ role: 'user', content: [{ type: 'input_json', data: state }] }],
        questions: ids.map((id) => ({
          type: 'predicate',
          name: id,
          instructions: `${questions[id].instructions}\nTrue when: ${questions[id].criteria.true}\nFalse when: ${questions[id].criteria.false}`,
        })),
      },
      read(body) {
        const answers = Array.isArray(body.answers) ? body.answers.filter(isRecord) : [];
        const out: Record<string, number> = {};
        for (const id of ids) {
          const answer = answers.find((item) => item.name === id);
          if (answer?.type === 'refusal') {
            return `"${id}" 답변 거부`;
          }
          const probability = num(answer?.probability);
          if (probability === undefined) {
            return `"${id}" 답 없음`;
          }
          out[id] = probability;
        }
        return out;
      },
      tokens: (usage) => [num(usage.input_tokens), num(usage.output_tokens)],
    };
  }
  const readNouls = (body: Record<string, unknown>): Record<string, number> | string => {
    const answers = isRecord(body.answers) ? body.answers : {};
    const out: Record<string, number> = {};
    for (const id of ids) {
      const answer = answers[id];
      const noul = num(isRecord(answer) ? answer.noul : undefined);
      if (noul === undefined) {
        return `"${id}" 답 없음`;
      }
      out[id] = noul;
    }
    return out;
  };
  if (credential.provider === 'gemini') {
    return {
      model,
      url: GEMINI_URL,
      headers: { ...json, 'x-goog-api-key': credential.key },
      body: {
        model,
        input: JSON.stringify(state, null, 2),
        questions: Object.fromEntries(
          ids.map((id) => [
            id,
            {
              type: 'noul',
              instructions: questions[id].instructions,
              criteria: {
                true_description: questions[id].criteria.true,
                false_description: questions[id].criteria.false,
              },
            },
          ]),
        ),
      },
      read(body) {
        const feedback = isRecord(body.prompt_feedback) ? body.prompt_feedback : {};
        if (typeof feedback.block_reason === 'string') {
          return `입력 차단됨 (${feedback.block_reason})`;
        }
        return readNouls(body);
      },
      tokens: (usage) => [num(usage.total_input_tokens), num(usage.total_output_tokens)],
    };
  }
  return {
    model,
    url: OPENROUTER_URL,
    headers: { ...json, Authorization: `Bearer ${credential.key}` },
    body: {
      model,
      state,
      questions: Object.fromEntries(ids.map((id) => [id, { type: 'noul', ...questions[id] }])),
    },
    read: readNouls,
    tokens: (usage) => [num(usage.input_tokens), num(usage.output_tokens)],
  };
}

/** What one call to `Decide` asks for. */
export interface DecideOptions {
  /** The ID of the stored credential to call with. Its provider's Decisions API is the one called. */
  credential: string;
  /** Default: the provider's decision model. */
  model?: string;
  /** Default 15 seconds. */
  timeoutMs?: number;
  signal?: AbortSignalLike | null;
  /** The registered feature the call is made for (`registerFeatures`), which the session's usage counts its answers under. */
  feature?: AiFeatureRef;
}

/**
 * Asks the decision model of the credential's provider the questions about the state, once, and
 * resolves to the probability that each question's statement is true. Never rejects.
 */
export type Decide = (
  state: Record<string, unknown>,
  questions: Record<string, NoulQuestion>,
  options: DecideOptions,
) => Promise<AiResult<AiDecision>>;

/**
 * `credentialOf` gives the credential with an ID as it is when a call starts. `warn` is told what
 * a provider said when it refused a request, which the result leaves out.
 */
export function createDecide(
  fetch: typeof globalThis.fetch,
  credentialOf: (id: string) => Credential | undefined,
  options: { warn?: (message: string) => void } = {},
): Decide {
  const { warn = () => {} } = options;

  return async (state, questions, { credential: id, model: named, timeoutMs, signal }) => {
    const usage: Array<Usage> = [];
    const failed = (error: AiError): AiResult<AiDecision> => ({
      ok: false,
      error,
      usage,
      retries: 0,
    });
    const credential = credentialOf(id);
    if (!credential) {
      return failed(missingConnection());
    }
    const wire = wireOf(credential, named, state, questions);
    if (isError(wire)) {
      return failed(wire);
    }
    const { model } = wire;
    const body = JSON.stringify(wire.body);

    const attempt = async (): Promise<{ value: AiDecision } | AiError> => {
      const response = await post(
        fetch,
        { url: wire.url, headers: wire.headers, body },
        timeoutMs ?? 15_000,
        signal,
      );
      if (isError(response)) {
        return response;
      }
      if (!response.ok) {
        warn(`The decision request was refused: HTTP ${response.status} ${logged(response.text)}`);
        return refused(response.status);
      }
      let answer: unknown;
      try {
        answer = JSON.parse(response.text);
      } catch {
        return unreadable();
      }
      const fields = isRecord(answer) ? answer : {};
      const reported = isRecord(fields.usage) ? fields.usage : {};
      const [inTok, outTok] = wire.tokens(reported);
      const counted = inTok !== undefined || outTok !== undefined;
      const cost = num(reported.cost);
      // Without the provider's counts, a token is taken as four characters of the request.
      usage.push({
        model,
        inTok: counted ? (inTok ?? 0) : Math.ceil(body.length / 4),
        outTok: outTok ?? 0,
        tokens: counted ? 'reported' : 'estimated',
        cacheHitTok: 0,
        cacheMissTok: 0,
        ...(cost !== undefined && cost >= 0 ? { cost } : null),
      });
      const probabilities = wire.read(fields);
      return typeof probabilities === 'string'
        ? { code: 'invalid-response', message: probabilities, retryable: false }
        : { value: { probabilities } };
    };

    // A decision is asked once: what waits on it is better served by doing without.
    return retrying(attempt, { limit: 0, backoffMs: 0, maxBackoffMs: 0, signal, usage });
  };
}
