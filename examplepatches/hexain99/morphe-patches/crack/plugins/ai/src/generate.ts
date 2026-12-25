// Text generation with the user's own API key or sign-in: one request to the model of a connection
// (provider.ts), with the options each provider takes, whose prompts and limits follow the lore
// injector's userscript (callGeminiApi and friends) that they were tuned against, the request
// shapes tried in turn on servers that differ in what they accept, and asking again for an answer
// without a text.
import type { AbortSignalLike } from '@azure/abort-controller';
import { uid } from 'uid/single';
import { isRecord } from '../../lib/util.ts';
import {
  cancelled,
  isError,
  logged,
  missingConnection,
  reasonWord,
  retrying,
  unusable,
} from './call.ts';
import type { Credential, SignInCredential } from './credentials.ts';
import type { AiFeatureRef } from './features.ts';
import type { CustomModel } from './models.ts';
import { createRenew } from './renew.ts';
import type { Renew } from './renew.ts';
import type { AiError, AiGeneration, AiResult } from './result.ts';
import { textOf } from './protocol.ts';
import { providerModel } from './provider.ts';

/** What one call asks for. An option for another provider than the credential's is ignored. */
export interface GenerateOptions {
  /** The ID of the stored credential to call with. Its provider is the one called. */
  credential: string;
  /** Default: the provider's fast model. An OpenAI-compatible server has no default. */
  model?: string;
  /**
   * How hard the model is to think, the same for every provider: one of the values the model's
   * descriptor lists (`AiReasoning`). The plugin puts it in the provider's own terms. A value the
   * model does not take asks nothing.
   */
  reasoning?: string;
  /** The thinking tokens for the reasoning "budget", within the limits the model's descriptor gives. */
  reasoningBudget?: number;
  /** Gemini, also through Firebase and Antigravity. */
  temperature?: number;
  /** Gemini, also through Firebase: asks it to block no answer for its content. */
  unfiltered?: boolean;
  /** DeepSeek: the system prompt of a call that asks for JSON, in place of the plugin's own. */
  deepSeekJsonSystemPrompt?: string;
  /** How often a request that failed and may succeed later is sent again. Default 1. */
  maxRetries?: number;
  /** "application/json" asks for a JSON answer, in each provider's own way. */
  responseMimeType?: string;
  signal?: AbortSignalLike | null;
  /** Per request. Default 90 seconds. */
  timeoutMs?: number;
  maxOutputTokens?: number | null;
  /** What the call belongs to, such as a chat. A server that keeps sessions gets one per scope. */
  scope?: string;
  /** The registered feature the call is made for (`registerFeatures`), which the session's usage counts its answers under. */
  feature?: AiFeatureRef;
}

/** The tokens one answer took. */
export interface Usage {
  model: string;
  /** Both 0 when `tokens` is 'unknown'. */
  inTok: number;
  outTok: number;
  /**
   * Where the counts are from: the provider reported them, or it gave none and a token was taken as
   * four characters, or it gave none and no count was made, as for an embedding.
   */
  tokens: 'reported' | 'estimated' | 'unknown';
  cacheHitTok: number;
  cacheMissTok: number;
  /** The call's USD cost when the provider reports it directly, as OpenRouter does. */
  cost?: number;
}

/**
 * Sends the request at once, alongside the calls still waiting for their answers: a plugin whose
 * calls should wait for each other queues them itself. Never rejects: a call that fails resolves to
 * a failure, with the tokens of every answer the provider gave, those without a usable text included.
 */
export type Generate = (prompt: string, opts: GenerateOptions) => Promise<AiResult<AiGeneration>>;

/** The first item of a list a provider answered with, or an empty object. */
const firstOf = (list: unknown): Record<string, unknown> => {
  const first: unknown = Array.isArray(list) ? list[0] : undefined;
  return isRecord(first) ? first : {};
};

/** The result of a call that was never sent. */
const unsent = (error: AiError): AiResult<AiGeneration> => ({
  ok: false,
  error,
  usage: [],
  retries: 0,
});

/**
 * The requester. `stored` gives the credential with an ID as it is when a call starts, and
 * `renewed` stores the tokens a ChatGPT or Antigravity sign-in was renewed with, unless `renew` is
 * given, which then renews them. `backoffMs` is the
 * wait before the first retry, which doubles with each one after it. `warn` is told what a provider
 * said when it refused a request or answered without a text, which the result leaves out.
 */
export function createGenerate(
  fetch: typeof globalThis.fetch,
  stored: (id: string) => Credential | undefined,
  options: {
    renewed?: (id: string, tokens: Partial<SignInCredential>) => void;
    renew?: Renew;
    backoffMs?: number;
    customModels?: () => ReadonlyArray<CustomModel>;
    warn?: (message: string) => void;
  } = {},
): Generate {
  const { renewed = () => {}, backoffMs = 1000, warn = () => {} } = options;
  const renew = options.renew ?? createRenew(fetch, stored, renewed);
  /** Per request kind, the ID of the shape a server answered last. */
  const shapeCache = new Map<string, string>();
  const openCodeSessions = new Map<string, string>();

  /** OpenCode's server keeps a session per scope, which a header names. */
  function openCodeHeaders(scope: string): Record<string, string> {
    let id = openCodeSessions.get(scope);
    if (!id) {
      id = `crack-lore-${Date.now().toString(36)}${uid(8)}`;
      openCodeSessions.set(scope, id);
    }
    return { 'x-opencode-session': id, 'user-agent': 'crack-lore-injector/1.4' };
  }

  return async (prompt, opts) => {
    // Read when the call starts, so that it has the tokens a call before it renewed.
    const credential = stored(opts.credential);
    if (!credential) {
      return unsent(missingConnection());
    }
    const { signal } = opts;
    if (signal?.aborted) {
      return unsent(cancelled());
    }
    let resent = 0;
    const made = providerModel({
      credential,
      customModels: options.customModels?.() ?? [],
      fetch,
      timeoutMs: opts.timeoutMs ?? 90_000,
      signal,
      model: opts.model,
      reasoning: opts.reasoning,
      reasoningBudget: opts.reasoningBudget,
      openCodeHeaders: () => openCodeHeaders(opts.scope || 'global'),
      renew,
      warn,
      resent: () => {
        resent++;
      },
    });
    if (isError(made)) {
      return unsent(made);
    }
    const model = made;
    const request = model.request({
      ...opts,
      json: !!opts.responseMimeType?.includes('json'),
    });
    const { cacheKey, empty } = request;
    const cached = cacheKey ? shapeCache.get(cacheKey) : undefined;
    const shapes = [
      ...request.shapes.filter((shape) => shape.id === cached),
      ...request.shapes.filter((shape) => shape.id !== cached),
    ];
    const usage: Array<Usage> = [];

    /**
     * Tries the request's shapes in turn, going on to the next when a server rejects an optional one
     * with a 400 or answers a JSON one with nothing. An answer without a text is billed like any other.
     */
    async function attempt(): Promise<{ value: AiGeneration } | AiError> {
      for (let index = 0; ; index++) {
        const shape = shapes[index];
        const more = index < shapes.length - 1;
        const asked = await model.ask(
          {
            system: request.system ?? [],
            temperature: request.temperature,
            maxOutputTokens: shape.maxOutputTokens,
            json: request.json || shape.json,
            unfiltered: request.unfiltered,
            tokenField: shape.tokenField,
            reasoning: shape.reasoning,
          },
          model.protocol.start(prompt),
        );
        if (isError(asked)) {
          if (asked.status === 400 && shape.optional && more) {
            continue;
          }
          return asked;
        }
        const { answer, body, status } = asked;
        const written = textOf(answer);
        // A model that declines says so apart from its answer, and that is no answer.
        const text = answer.refusal || !written.trim() ? '' : written;
        usage.push(
          answer.usage.tokens === 'reported'
            ? { model: model.id, ...answer.usage }
            : {
                model: model.id,
                ...answer.usage,
                inTok: Math.ceil(prompt.length / 4),
                outTok: Math.ceil(text.length / 4),
                tokens: 'estimated',
              },
        );
        const { finishReason } = answer;
        const error = unusable(answer, status);
        if (text) {
          if (cacheKey) {
            shapeCache.set(cacheKey, shape.id);
          }
          if (!error) {
            return {
              value: {
                text,
                ...(finishReason ? { finishReason } : null),
                ...(answer.ended === 'length' ? { cutOff: true } : null),
              },
            };
          }
        } else if (shape.json && more) {
          // Only for an answer without a text: one refused partway shows that the server takes this shape.
          continue;
        }
        const feedback = isRecord(body.promptFeedback) ? body.promptFeedback : {};
        const said =
          answer.refusal || feedback.blockReasonMessage || firstOf(body.candidates).finishMessage;
        if (typeof said === 'string' && said) {
          warn(`The model answered without a ${text ? 'whole ' : ''}text: ${logged(said)}`);
        }
        if (text && error) {
          return error;
        }
        return {
          code: 'invalid-response',
          message: empty({
            reason: reasonWord(feedback.blockReason || finishReason),
            thought: answer.said.some((each) => each.type === 'reasoning' && !!each.text),
          }),
          status,
          retryable: true,
        };
      }
    }

    const result = await retrying(attempt, {
      limit: Math.max(0, Math.floor(opts.maxRetries ?? 1)),
      backoffMs,
      maxBackoffMs: 10 * backoffMs,
      signal,
      usage,
    });
    return { ...result, retries: result.retries + resent };
  };
}
