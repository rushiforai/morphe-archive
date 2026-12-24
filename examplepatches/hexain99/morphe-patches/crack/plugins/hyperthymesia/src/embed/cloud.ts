// Encoders that run at a model provider instead of on the device, with the player's own AI
// connection: Gemini's embedding API with a Gemini API key, and OpenAI's, at OpenAI itself or at a
// compatible server. A room that chose one sends its entries and its rested drafts there.
// The ai plugin makes the request; which connection, model, and side a text is sent for is decided here.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Ai, AiConnection, AiFeatureRef } from '../../../ai/src/api.ts';

export interface CloudModel {
  /** The providers that serve it. The player's connection may be of any of them. */
  providers: ReadonlyArray<'gemini' | 'openai-api' | 'openai'>;
  model: string;
  /** The length asked of the vectors, for a model that can give shorter ones. */
  dimensions?: number;
  /** Gemini's task type for each side, for a model that takes one in the request. */
  task?: { query: string; passage: string };
}

export type Side = 'query' | 'passage';

const RATE_LIMITED = 'RateLimited';
/** The provider refused a request for its rate limit or quota: the same request may succeed later. */
export const rateLimited = (message: string): Error =>
  Object.assign(new Error(message), { name: RATE_LIMITED });
export const isRateLimited = (error: unknown): boolean =>
  error instanceof Error && error.name === RATE_LIMITED;

/**
 * Encodes texts with a provider, only on the connection with the ID the player chose for the
 * model. Rejects when none was chosen, it was removed, it lacks something, or the call fails, with
 * `rateLimited` when the provider's rate limit is why.
 */
export interface CloudEncoder {
  /** Why the provider cannot be asked, or '' when the chosen connection to it is ready. */
  missing(model: CloudModel, credential?: string): string;
  embed(
    model: CloudModel,
    texts: ReadonlyArray<string>,
    side: Side,
    credential?: string,
    signal?: AbortSignalLike,
  ): Promise<Array<Array<number>>>;
}

const TIMEOUT_MS = 20_000;

export const PLUGIN = { id: 'hyperthymesia', name: 'Hyperthymesia' };
/** A cloud pack's feature as the ai plugin's usage counts it, by its model: the call that encodes has the model and not the pack. */
export const packFeatureRef = (model: Pick<CloudModel, 'model'>): AiFeatureRef => ({
  plugin: PLUGIN.id,
  feature: `semantic:${model.model}`,
});

const serves = (model: Pick<CloudModel, 'providers'>, connection: AiConnection): boolean =>
  model.providers.some((provider) => provider === connection.provider);

/** The connection chosen for a model, when it is still there and of one of the model's providers. No other stands in for it. */
export const packConnection = (
  connections: ReadonlyArray<AiConnection>,
  model: Pick<CloudModel, 'providers'>,
  id: string | undefined,
): AiConnection | undefined =>
  id ? connections.find((each) => each.id === id && serves(model, each)) : undefined;

/** Whether a connection has what an embedding request takes: a Gemini or OpenAI key, or a compatible server's URL. */
export const usable = (connection: AiConnection): boolean => !connection.availability.embed;

/** The encoder on the ai plugin's connections, which the plugin also makes the request with. */
export function cloudEncoder(ai: Pick<Ai, 'connections' | 'embed'>): CloudEncoder {
  const connection = (model: CloudModel, id: string | undefined) =>
    packConnection(ai.connections(), model, id);

  return {
    missing(model, id) {
      const credential = connection(model, id);
      if (credential && usable(credential)) {
        return '';
      }
      if (credential) {
        return credential.provider === 'openai'
          ? '고른 연결에 URL이 없습니다.'
          : '고른 연결에 API 키가 없습니다.';
      }
      if (!ai.connections().some((each) => serves(model, each) && usable(each))) {
        return model.providers.includes('gemini')
          ? 'AI 설정에 API 키가 있는 Gemini 연결이 필요합니다.'
          : 'AI 설정에 API 키가 있는 OpenAI API 연결이나 URL이 있는 OpenAI 호환 연결이 필요합니다.';
      }
      return id
        ? '고른 연결이 사라졌습니다. 다시 골라 주세요.'
        : '보낼 AI 연결을 아직 고르지 않았습니다.';
    },

    async embed(model, texts, side, id, signal) {
      const credential = connection(model, id);
      if (!credential || !usable(credential)) {
        throw new Error(
          `The chosen ${model.providers.join(' or ')} connection is missing or unusable`,
        );
      }
      // A pack words its texts for its task itself (its prefixes), so a task is named only for a model that takes one as a request field.
      const result = await ai.embed(texts, {
        credential: credential.id,
        model: model.model,
        dimensions: model.dimensions,
        task: model.task?.[side],
        timeoutMs: TIMEOUT_MS,
        retries: 0,
        signal,
        feature: packFeatureRef(model),
      });
      if (!result.ok) {
        const { code, message } = result.error;
        throw code === 'rate-limit' ? rateLimited(message) : new Error(message);
      }
      return result.value.vectors;
    },
  };
}
