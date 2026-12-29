// How requests go out for a ChatGPT or Antigravity sign-in. provider.ts writes a request of the
// OpenAI Responses or the Gemini format; here it is sent as the sign-in's CLI sends it, with the
// sign-in's access token, and the stream that answers is given back as the one JSON answer the
// format reads.
import type { AbortSignalLike } from '@azure/abort-controller';
import { errorMessage, isRecord } from '../../lib/util.ts';
import {
  ANTIGRAVITY_ENDPOINTS,
  ANTIGRAVITY_MODELS,
  bootstrapHeaders,
  modelUnavailable,
} from './antigravity.ts';
import { cancelled, isError, logged, post } from './call.ts';
import type { Answered } from './call.ts';
import type { CredentialOf, SignInCredential } from './credentials.ts';
import type { RenewSignIn } from './renew.ts';
import type { AiError } from './result.ts';
import { parse, sseData } from './util.ts';
import {
  antigravityBody,
  antigravitySession,
  joinAntigravityStream,
} from './antigravity-request.ts';

/** A request to a model: always a POST. */
export interface Outgoing {
  url: string;
  headers: Record<string, string>;
  body: string;
}

/** Sends one request, and resolves to its answer or to why there is none. Never rejects. */
export type Send = (request: Outgoing) => Promise<Answered | AiError>;

export interface SignIn<C extends SignInCredential> {
  fetch: typeof globalThis.fetch;
  /** Per request. */
  timeoutMs: number;
  signal?: AbortSignalLike | null;
  credential: C;
  renew: RenewSignIn<C>;
  /** Told what the result of a call leaves out: what a provider wrote, and why a renewal failed. */
  warn: (message: string) => void;
  /** Told each time a request is sent again with a renewed token or to another host. */
  resent: () => void;
}

/** What a renewal gives, or `cancelled` as soon as `signal` aborts. The renewal goes on, for the calls that share it. */
function unlessAborted<C>(
  renewal: Promise<C | AiError>,
  signal?: AbortSignalLike | null,
): Promise<C | AiError> {
  return new Promise((resolve, reject) => {
    const abort = () => resolve(cancelled());
    if (signal?.aborted) {
      abort();
    }
    signal?.addEventListener('abort', abort);
    void renewal.then(resolve, reject).then(() => signal?.removeEventListener('abort', abort));
  });
}

/**
 * Sends with the sign-in's access token as it is stored when the request goes out: renewed first
 * when it is about to expire. When the server turns it away, the request is sent once more, with the
 * token another call has stored meanwhile or else a renewed one. When the provider cannot be asked
 * to renew it now, that is the error, and only a refused renewal asks for a new sign-in.
 */
function signedSend<C extends SignInCredential>(
  signIn: SignIn<C>,
  attempt: (signedIn: C, request: Outgoing) => Promise<Answered | AiError>,
  renewalFailed: string,
): Send {
  let signedIn = signIn.credential;
  return async (request) => {
    try {
      let renewed = await unlessAborted(signIn.renew(signedIn), signIn.signal);
      if (isError(renewed)) {
        return renewed;
      }
      signedIn = renewed;
      let response = await attempt(signedIn, request);
      if (!isError(response) && response.status === 401) {
        renewed = await unlessAborted(signIn.renew(signedIn, signedIn.accessToken), signIn.signal);
        if (isError(renewed)) {
          return renewed;
        }
        signedIn = renewed;
        signIn.resent();
        response = await attempt(signedIn, request);
      }
      return response;
    } catch (error) {
      signIn.warn(`Cannot renew the sign-in: ${logged(errorMessage(error))}`);
      return { code: 'authentication', message: renewalFailed, retryable: false };
    }
  };
}

/**
 * A Codex answer, which streams as server-sent events, as the response object the completed (or
 * incomplete) event carries. Codex may leave that object's output empty, so it is then the items
 * the stream finished one by one. Throws when the stream says the response failed, or breaks off
 * before either event.
 */
export function readCodexResponse(body: string): Record<string, unknown> {
  let response: Record<string, unknown> | null = null;
  const items: Array<unknown> = [];
  for (const data of sseData(body)) {
    const event = parse(data);
    const { type } = event;
    if (type === 'response.output_item.done' && isRecord(event.item)) {
      items.push(event.item);
    } else if (
      (type === 'response.completed' || type === 'response.incomplete') &&
      isRecord(event.response)
    ) {
      response = event.response;
    } else if (type === 'response.failed' || type === 'error') {
      const failed =
        isRecord(event.response) && isRecord(event.response.error) ? event.response.error : event;
      throw new Error(
        `Codex response failed: ${typeof failed.message === 'string' ? failed.message : type}`,
      );
    }
  }
  // A server that answered with plain JSON.
  if (!response) {
    response = parse(body);
    if (!Object.keys(response).length) {
      throw new Error('Codex stream ended before response.completed');
    }
  }
  return Array.isArray(response.output) && response.output.length
    ? response
    : { ...response, output: items };
}

/** The answer with its stream as the one JSON answer `read` makes of it, or an error to try again when that throws. */
function joined<C extends SignInCredential>(
  signIn: SignIn<C>,
  response: Answered,
  read: (body: string) => Record<string, unknown>,
  failed: string,
): Answered | AiError {
  try {
    return { ...response, text: JSON.stringify(read(response.text)) };
  } catch (error) {
    signIn.warn(logged(errorMessage(error)));
    return {
      code: 'invalid-response',
      message: failed,
      status: response.status,
      retryable: true,
    };
  }
}

/** A ChatGPT sign-in: the Responses request, streamed as Codex's backend requires, with the Codex CLI's headers. */
export function codexSend(signIn: SignIn<CredentialOf<'codex'>>): Send {
  return signedSend(
    signIn,
    async (tokens, request) => {
      const headers: Record<string, string> = {
        'Content-Type': 'application/json',
        Accept: 'text/event-stream',
        Authorization: `Bearer ${tokens.accessToken}`,
        originator: 'codex_cli_rs',
      };
      if (tokens.accountId) {
        headers['ChatGPT-Account-ID'] = tokens.accountId;
      }
      const body = JSON.stringify({ ...parse(request.body), stream: true });
      const response = await post(
        signIn.fetch,
        { url: request.url, headers, body },
        signIn.timeoutMs,
        signIn.signal,
      );
      return isError(response) || !response.ok
        ? response
        : joined(signIn, response, readCodexResponse, 'Codex 응답 실패');
    },
    'ChatGPT 로그인 갱신 실패. 다시 로그인할 것',
  );
}

/**
 * An Antigravity sign-in: the Gemini request as the agy CLI sends one step of a conversation, for
 * the route `model`, to the daily host and then, when that is out of capacity, down, or out of
 * reach, to production. One Send is one conversation.
 */
export function antigravitySend(
  signIn: SignIn<CredentialOf<'antigravity'>>,
  model: string,
  requested: string,
): Send {
  const session = antigravitySession();
  return signedSend(
    signIn,
    async (signedIn, request) => {
      const body = antigravityBody(
        parse(request.body),
        { model, projectId: signedIn.projectId },
        session,
      );
      const headers = bootstrapHeaders(signedIn.accessToken);
      const at = (endpoint: string) =>
        post(
          signIn.fetch,
          { url: `${endpoint}/v1internal:streamGenerateContent?alt=sse`, headers, body },
          signIn.timeoutMs,
          signIn.signal,
        );
      const [daily, prod] = ANTIGRAVITY_ENDPOINTS;
      let response = await at(daily);
      if (
        isError(response)
          ? response.code === 'network' || response.code === 'timeout'
          : response.status === 429 || response.status >= 500
      ) {
        signIn.resent();
        response = await at(prod);
      }
      if (isError(response)) {
        return response;
      }
      if (modelUnavailable(response.status, response.text)) {
        const label = ANTIGRAVITY_MODELS.find(([, id]) => id === requested)?.[0] ?? requested;
        return {
          code: 'provider',
          message: `이 Google 계정은 Antigravity에서 ${label} 모델을 쓸 수 없음. 다른 모델을 고를 것`,
          status: response.status,
          retryable: false,
        };
      }
      return response.ok
        ? joined(signIn, response, joinAntigravityStream, 'Antigravity 응답 실패')
        : response;
    },
    'Google 로그인 갱신 실패. 다시 로그인할 것',
  );
}
