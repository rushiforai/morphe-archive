// What the steps of one save share: requests, progress, and stopping.
import type { AbortSignalLike } from '@azure/abort-controller';
import { statusOf } from '../../lib/crack-chat.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { errorMessage, sleep } from '../../lib/util.ts';

/** Where the plugin keeps its files, under the app's files. */
export const DIRECTORY = 'crack-inject/chat-archive';

export interface Job {
  signal: AbortSignalLike;
  /** Throws once the user stopped the save. */
  check(): void;
  /** Waits, and then checks. */
  pause(ms: number): Promise<void>;
  /** Tells the user what the save is doing, and how much of it is done, from 0 to 1, when that is known. */
  notify(step: string, detail: string, portion?: number): void;
  /** Reads from Crack's chat API, and again when it fails in a way that may pass. */
  request<Answer>(path: string, params?: Record<string, unknown>): Promise<Answer>;
  statusOf(error: unknown): number;
}

/** What a stopped save throws. */
export const STOPPED = new Error('stopped');

/** An error whose message is for the user as it is. */
export function userError(message: string): Error {
  return Object.assign(new Error(message), { forUser: true });
}

const isUserError = (error: unknown): error is Error =>
  error instanceof Error && 'forUser' in error;

/** What to tell the user of an error. */
export function describe(error: unknown): string {
  if (isUserError(error)) {
    return error.message;
  }
  const status = statusOf(error);
  if (status === 401) {
    return '크랙 로그인이 만료됐습니다. 다시 로그인해 주세요.';
  }
  if (status === 403) {
    return '현재 계정으로 이 자료를 읽을 수 없습니다.';
  }
  if (status === 429) {
    return '요청이 많습니다. 잠시 후 다시 시도하세요.';
  }
  return status
    ? `크랙 요청 실패 (HTTP ${status})`
    : `저장 중 문제가 발생했습니다. ${errorMessage(error).slice(0, 120)}`;
}

const TEMPORARY = new Set([0, 408, 429, 500, 502, 503, 504, 520]);
const ATTEMPTS = 3;

export function createJob(
  signal: AbortSignalLike,
  request: CrackRequest,
  notify: Job['notify'],
): Job {
  const job: Job = {
    signal,
    check() {
      if (signal.aborted) {
        throw STOPPED;
      }
    },
    async pause(ms) {
      await sleep(ms);
      job.check();
    },
    notify,
    async request<Answer>(path: string, params?: Record<string, unknown>) {
      for (let attempt = 1; ; attempt++) {
        job.check();
        try {
          const answer = await request<Answer>('CrackGen', 'get', path, params);
          job.check();
          return answer;
        } catch (error) {
          job.check();
          const status = statusOf(error);
          if (attempt === ATTEMPTS || !TEMPORARY.has(status)) {
            throw error;
          }
          await job.pause(500 * 2 ** (attempt - 1) * (status === 429 ? 4 : 1));
        }
      }
    },
    statusOf,
  };
  return job;
}
