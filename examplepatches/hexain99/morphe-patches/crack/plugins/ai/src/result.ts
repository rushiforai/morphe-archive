// What a call to a model resolves to: the same shape for writing, deciding, and embedding, so a
// plugin handles each the same way. Only types, for the plugins that call a model to import.
// call.ts makes the errors.
import type { Usage } from './generate.ts';

/**
 * Why a call has no answer. The codes stay as they are, so a plugin may branch on them:
 * - `missing-connection`: no connection has the ID the call named, such as one the user removed.
 * - `unsupported-operation`: the connection's provider cannot do what the call asked of it.
 * - `authentication`: the provider turned the key or sign-in away, or the connection lacks one.
 * - `rate-limit`: the provider's quota or rate limit.
 * - `timeout`: no answer within the call's time limit.
 * - `cancelled`: the caller's signal aborted the call.
 * - `network`: the request did not reach the provider.
 * - `invalid-response`: an answer that could not be read, lacks what was asked for, such as a text,
 *   or was refused, filtered, or broken off by a provider's error, also when it has a text by then.
 * - `provider`: any other failure the provider answered with.
 */
export type AiErrorCode =
  | 'missing-connection'
  | 'unsupported-operation'
  | 'authentication'
  | 'rate-limit'
  | 'timeout'
  | 'cancelled'
  | 'network'
  | 'invalid-response'
  | 'provider';

export interface AiError {
  code: AiErrorCode;
  /**
   * For the user to read. Holds no key or token and nothing a provider wrote, apart from the one
   * word it gives as the reason an answer cannot be used. The `ai` plugin's log has what it wrote.
   */
  message: string;
  /** The HTTP status of the provider's last answer, when it gave one. */
  status?: number;
  /** Whether the same call may succeed when made again later. */
  retryable: boolean;
}

/**
 * A call's outcome. A call resolves to a failure for what can be expected to go wrong, and does not
 * reject. Either way `usage` lists every answer the provider billed, those of failed attempts
 * included, and `retries` says how often the request was sent again.
 */
export type AiResult<T> =
  | { ok: true; value: T; usage: Array<Usage>; retries: number }
  | { ok: false; error: AiError; usage: Array<Usage>; retries: number };

/** What a writing model answered. */
export interface AiGeneration {
  text: string;
  /** Why the model stopped, as its provider names it. */
  finishReason?: string;
  /** Set when a length limit cut the text off, whatever the provider calls that. */
  cutOff?: true;
}

/** What a decision model answered: the probability that each question's statement is true, by question ID. */
export interface AiDecision {
  probabilities: Record<string, number>;
}

/** What an embedding model answered: one vector per text, in the order of the texts. */
export interface AiEmbedding {
  vectors: Array<Array<number>>;
}
