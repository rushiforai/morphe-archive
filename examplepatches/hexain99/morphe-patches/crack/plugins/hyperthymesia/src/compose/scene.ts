// What a decision model says of memories and the scene the chat's newest messages show: one request
// for any number of them, and the answers kept for each reply.
//
// An answer belongs to the reply it was asked after, as that reply reads, so an edited or rerolled
// one gets its own. It is kept while that reply is among the newest messages. A request that failed is
// not repeated for the same reply. What is asked, of which memories, and what an answer does is for
// those who ask: the standing list (standing.ts), and what a draft recalls (found.ts), which keeps its
// answers with the draft instead.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Ai, AiError, NoulQuestion } from '../../../ai/src/api.ts';
import { isEventMessage } from '../../../lib/crack-chat.ts';
import type { Entry } from '../store/view.ts';
import type { Turn } from './recall.ts';

const TIMEOUT_MS = 15_000;

export interface SceneDeps {
  ai: Pick<Ai, 'decide'>;
  /** The AI connection the room asks, by its ID, or undefined when it may not ask. */
  credential(chatId: string): string | undefined;
  warn(message: string): void;
  log(message: string): void;
}

/** How probably the answer to what `ask` asks of each entry about the scene `turns` show is yes, by revision, asked in one request. */
export async function askScene(
  deps: Pick<SceneDeps, 'ai' | 'log'>,
  about: string,
  turns: ReadonlyArray<Pick<Turn, 'role' | 'content'>>,
  entries: ReadonlyArray<Entry>,
  ask: (entry: Entry) => NoulQuestion,
  options: { credential: string; timeoutMs: number; signal: AbortSignalLike },
): Promise<{ ok: true; chances: Map<number, number> } | { ok: false; error: AiError }> {
  const answer = await deps.ai.decide(
    {
      recent_chat: turns
        .filter((turn) => turn.content.trim())
        .map((turn) => ({ by: turn.role === 'user' ? 'player' : 'story', text: turn.content })),
    },
    Object.fromEntries(entries.map((entry, index) => [`memory_${index}`, ask(entry)])),
    options,
  );
  if (!answer.ok) {
    return answer;
  }
  for (const usage of answer.usage) {
    deps.log(`${about}: ${entries.length} memories, ${usage.inTok} in, ${usage.outTok} out`);
  }
  return {
    ok: true,
    chances: new Map(
      entries.map((entry, index) => [
        entry.revision,
        answer.value.probabilities[`memory_${index}`],
      ]),
    ),
  };
}

/** The replies among the messages, newest first, each by its ID and text. */
export const repliesOf = (recent: ReadonlyArray<Turn>): Array<string> =>
  recent
    .filter((turn) => turn.role === 'assistant' && !isEventMessage(turn) && turn.content.trim())
    .map((turn) => JSON.stringify([turn.id, turn.content]))
    .reverse();

/** What is asked of each memory after a reply. */
export interface SceneCheck {
  question: (entry: Entry) => NoulQuestion;
  /** Names a request in the log. */
  about(chatId: string): string;
  /** Says what a failed request means, before its error. */
  failed(chatId: string): string;
}

export interface SceneAnswers {
  /** Asks about those of `entries` that were not asked about after the newest reply of `recent`. */
  read(chatId: string, entries: ReadonlyArray<Entry>, recent: ReadonlyArray<Turn>): void;
  /** How probably the answer is yes, by revision, after `recent`, or after the reply last read when null. Undefined before any answer. */
  of(chatId: string, recent: ReadonlyArray<Turn> | null): ReadonlyMap<number, number> | undefined;
  /** Forgets the answers of the chat, or with null of every chat, and cancels its requests. */
  close: (chatId: string | null) => void;
  /** Calls back with the chat that got an answer. */
  onChange: (listener: (chatId: string) => void) => () => void;
}

interface Room {
  /** The answers for each reply still among the newest messages, by revision. */
  answers: Map<string, Map<number, number>>;
  /** The reply last read. */
  newest: string;
  /** The reply whose request failed, which is not asked about again. */
  failed?: string;
  asking?: { reply: string; revisions: ReadonlySet<number>; cancel(): void };
}

export function createSceneAnswers(deps: SceneDeps, check: SceneCheck): SceneAnswers {
  const rooms = new Map<string, Room>();
  const listeners = new Set<(chatId: string) => void>();

  async function ask(
    chatId: string,
    held: Room,
    reply: string,
    entries: ReadonlyArray<Entry>,
    recent: ReadonlyArray<Turn>,
    credential: string,
    signal: AbortSignalLike,
  ): Promise<void> {
    const answer = await askScene(deps, check.about(chatId), recent, entries, check.question, {
      credential,
      timeoutMs: TIMEOUT_MS,
      signal,
    });
    if (signal.aborted) {
      return;
    }
    held.asking = undefined;
    if (!answer.ok) {
      held.failed = reply;
      return deps.warn(`${check.failed(chatId)}: ${answer.error.message}`);
    }
    const known = held.answers.get(reply) ?? new Map<number, number>();
    answer.chances.forEach((chance, revision) => known.set(revision, chance));
    held.answers.set(reply, known);
    listeners.forEach((listener) => listener(chatId));
  }

  return {
    read(chatId, entries, recent) {
      const replies = repliesOf(recent);
      if (!replies.length) {
        return;
      }
      const [reply] = replies;
      const held: Room = rooms.get(chatId) ?? { answers: new Map(), newest: reply };
      rooms.set(chatId, held);
      held.newest = reply;
      for (const each of held.answers.keys()) {
        if (!replies.includes(each)) {
          held.answers.delete(each);
        }
      }
      const known = held.answers.get(reply);
      const unknown = entries.filter((entry) => !known?.has(entry.revision));
      const going = held.asking;
      if (going?.reply === reply && unknown.every((entry) => going.revisions.has(entry.revision))) {
        return;
      }
      going?.cancel();
      held.asking = undefined;
      const credential = deps.credential(chatId);
      if (!credential || !unknown.length || held.failed === reply) {
        return;
      }
      const controller = new AbortController();
      held.asking = {
        reply,
        revisions: new Set(unknown.map((entry) => entry.revision)),
        cancel: () => controller.abort(),
      };
      void ask(chatId, held, reply, unknown, recent, credential, controller.signal);
    },
    of(chatId, recent) {
      const held = rooms.get(chatId);
      const reply = recent ? repliesOf(recent)[0] : held?.newest;
      return reply === undefined ? undefined : held?.answers.get(reply);
    },
    close(chatId) {
      for (const [id, held] of rooms) {
        if (chatId === null || id === chatId) {
          held.asking?.cancel();
          rooms.delete(id);
        }
      }
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
