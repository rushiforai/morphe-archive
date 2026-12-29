// What every call to a model shares, whichever operation it is: sending a request within a time
// limit, sending it again while that may help, stopping when the caller aborts, and the errors a
// call resolves to (result.ts). The only retry loop of the plugin.
import type { AbortSignalLike } from '@azure/abort-controller';
import { timedOut, timeoutSignal } from '../../lib/timeout.ts';
import { errorMessage } from '../../lib/util.ts';
import type { Usage } from './generate.ts';
import type { Answer } from './protocol.ts';
import type { AiError, AiResult } from './result.ts';

export const cancelled = (): AiError => ({
  code: 'cancelled',
  message: '취소됨',
  retryable: false,
});
export const missingConnection = (): AiError => ({
  code: 'missing-connection',
  message: '연결 없음',
  retryable: false,
});
/** An answer that arrived and cannot be read. */
export const unreadable = (status?: number): AiError => ({
  code: 'invalid-response',
  message: '응답 해석 실패',
  ...(status ? { status } : null),
  retryable: false,
});

/**
 * Why an answer that was read is not to be used, whatever text or tool calls it holds: the model
 * refused, a filter stopped it, or the provider failed partway. Undefined for any other answer.
 */
export function unusable(
  { refusal, ended, finishReason }: Answer,
  status: number,
): AiError | undefined {
  if (!refusal && ended !== 'content-filter' && ended !== 'error') {
    return undefined;
  }
  const message =
    ended === 'error' ? '제공자 오류로 응답이 중단됨' : 'AI가 응답을 거부했거나 필터가 차단함';
  // A model that refuses in words of its own may end its answer as any other.
  const reason = refusal ? '' : reasonWord(finishReason);
  return {
    code: 'invalid-response',
    message: reason ? `${message}: ${reason}` : message,
    status,
    retryable: true,
  };
}

/** The error of an HTTP status that is no success. It says nothing of what the provider wrote. */
export function refused(status: number): AiError {
  if (status === 401 || status === 403) {
    return {
      code: 'authentication',
      message: `연결의 키 또는 로그인이 거부됨 (HTTP ${status})`,
      status,
      retryable: false,
    };
  }
  if (status === 429) {
    return {
      code: 'rate-limit',
      message: `요청 한도 초과 (HTTP ${status})`,
      status,
      retryable: true,
    };
  }
  if (status === 400) {
    return {
      code: 'provider',
      message: `요청이 거부됨 (HTTP ${status}). 모델과 설정을 확인할 것`,
      status,
      retryable: false,
    };
  }
  if (status === 402) {
    return {
      code: 'provider',
      message: `결제 또는 크레딧 필요 (HTTP ${status})`,
      status,
      retryable: false,
    };
  }
  if (status === 404) {
    return {
      code: 'provider',
      message: `모델 또는 주소를 찾지 못함 (HTTP ${status})`,
      status,
      retryable: false,
    };
  }
  return {
    code: 'provider',
    message: `HTTP ${status}`,
    status,
    retryable: status === 408 || status === 409 || status === 425 || status >= 500,
  };
}

/** What a provider wrote, cut to a line for the plugin's own log. A result never holds it. */
export const logged = (text: string): string => text.slice(0, 300).replace(/\s+/g, ' ');

/** An HTTP answer, whatever its status. */
export interface Answered {
  ok: boolean;
  status: number;
  text: string;
}

export const isError = (outcome: object): outcome is AiError =>
  'code' in outcome && 'retryable' in outcome;

/**
 * Posts a request once and resolves to its answer, or to why there is none: the time ran out, the
 * caller aborted, or the request did not arrive. Never rejects.
 */
export async function post(
  fetch: typeof globalThis.fetch,
  request: { url: string; headers: Record<string, string>; body: string },
  timeoutMs: number,
  signal?: AbortSignalLike | null,
): Promise<Answered | AiError> {
  try {
    const response = await fetch(request.url, {
      method: 'POST',
      headers: request.headers,
      body: request.body,
      signal: timeoutSignal(timeoutMs, signal),
    });
    return { ok: response.ok, status: response.status, text: await response.text() };
  } catch (error) {
    if (timedOut(error, signal)) {
      return {
        code: 'timeout',
        message: `타임아웃 (${Math.round(timeoutMs / 1000)}초)`,
        retryable: true,
      };
    }
    if (signal?.aborted) {
      return cancelled();
    }
    return { code: 'network', message: `네트워크 오류: ${errorMessage(error)}`, retryable: true };
  }
}

/**
 * Posts a sign-in's refresh token and resolves to the server's answer, or to why the server cannot
 * be asked now, which says nothing of the sign-in. Rejects when the server turns the token away.
 */
export async function postRenewal(
  fetch: typeof globalThis.fetch,
  request: { url: string; headers: Record<string, string>; body: string },
): Promise<Answered | AiError> {
  const response = await post(fetch, request, 45_000);
  if (isError(response) || response.ok) {
    return response;
  }
  const error = refused(response.status);
  if (error.retryable) {
    return error;
  }
  throw new Error(`HTTP ${response.status} ${logged(response.text)}`);
}

/** Resolves after `ms`, or as soon as `signal` aborts. */
function pause(ms: number, signal?: AbortSignalLike | null): Promise<void> {
  return new Promise((resolve) => {
    if (signal?.aborted) {
      resolve();
      return;
    }
    const done = () => {
      clearTimeout(timer);
      signal?.removeEventListener('abort', done);
      resolve();
    };
    const timer = setTimeout(done, ms);
    signal?.addEventListener('abort', done);
  });
}

export interface Retrying {
  /** How often a request that failed is sent again, at most. */
  limit: number;
  /** The wait before the first retry, which doubles with each one after it, up to `maxBackoffMs`. */
  backoffMs: number;
  maxBackoffMs: number;
  signal?: AbortSignalLike | null;
  /** The answers the provider billed, which `attempt` adds to, those of failed attempts included. */
  usage: Array<Usage>;
}

/**
 * Makes `attempt` until it has a value, its error says another try cannot help, or the limit is
 * reached, and resolves to the call's result. An abort ends it at once, also during a wait, and no
 * request follows it.
 */
export async function retrying<T>(
  attempt: () => Promise<{ value: T } | AiError>,
  { limit, backoffMs, maxBackoffMs, signal, usage }: Retrying,
): Promise<AiResult<T>> {
  let retries = 0;
  const failed = (error: AiError): AiResult<T> => ({ ok: false, error, usage, retries });
  for (;;) {
    if (signal?.aborted) {
      return failed(cancelled());
    }
    const outcome = await attempt();
    if (!isError(outcome)) {
      return { ok: true, value: outcome.value, usage, retries };
    }
    if (signal?.aborted) {
      return failed(cancelled());
    }
    if (!outcome.retryable || retries >= limit) {
      return failed(outcome);
    }
    await pause(Math.min(maxBackoffMs, backoffMs * 2 ** retries * (1 + Math.random())), signal);
    if (signal?.aborted) {
      return failed(cancelled());
    }
    retries++;
  }
}

/** A reason a provider names with one word, such as a finish reason, for a message: '' for anything longer or of other characters. */
export const reasonWord = (value: unknown): string =>
  typeof value === 'string' && /^[\w.:-]{1,40}$/.test(value) ? value : '';
