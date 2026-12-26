// The player's questions about what a room remembers, and the answers of a model that looks the
// memories up with tools (tools.ts). A question is one run of the ai plugin's tool loop on the
// connection and model rooms learn with, and goes on until the model answers or the player stops it. The
// model can only read: nothing here stores, learns, or sends anything to the story.
//
// What was asked and answered is kept in memory until the app closes, the player clears it, or the
// room's memories are reset. A question goes on when its screen closes. The model says which
// memories an answer rests on; the code only checks that the room has them.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Agent, Ai } from '../../../ai/src/api.ts';
import { errorMessage } from '../../../lib/util.ts';
import { describeRow, KNOWN_LIMIT, knownRows } from '../learn/contract.ts';
import type { Learner } from '../learn/learner.ts';
import type { Sources } from '../learn/lookup.ts';
import { featureRef } from '../room/destinations.ts';
import type { LearnModel } from '../room/learning.ts';
import type { Changelog } from '../store/changelog.ts';
import type { Facts } from '../store/facts.ts';
import type { Known, RoomView } from '../store/view.ts';
import renderRequest from './request.hbs';
import { askingTools } from './tools.ts';

/** The longest question, in UTF-16 units, as a text box counts them. */
export const QUESTION_LIMIT = 1000;
/** How many of the newest answered questions a follow-up is asked with. */
const EARLIER = 6;

/** A memory an answer rests on. */
export interface Cite {
  nodeId: string;
  title: string;
}

/** A question with what became of it. It is replaced, never changed, when something happens. */
export type Exchange = { id: number; question: string } & (
  | {
      state: 'asking';
      /** The tool the model called last, with what it searched for, or null before the first. */
      doing: { tool: string; query?: string } | null;
    }
  | {
      state: 'answered';
      /** The answer to show, with each memory it rests on as its number in `cites`, such as [1]. */
      text: string;
      cites: ReadonlyArray<Cite>;
      /** Whether a length limit cut the answer off. */
      cutOff: boolean;
      /** The answer as the model wrote it. */
      said: string;
    }
  | { state: 'stopped' }
  | { state: 'failed'; why: string }
);

export interface Asker {
  /** The room's questions, oldest first, the same list until something changes. */
  of(chatId: string): ReadonlyArray<Exchange>;
  /** Asks, unless a question of the room is still being answered. */
  ask(chatId: string, question: string): void;
  /** Asks a question that was stopped or failed again, in place of it. */
  retry(chatId: string, id: number): void;
  /** Stops the question being answered: its request is cancelled and nothing more is asked. */
  stop(chatId: string): void;
  /** Stops what is being answered and forgets the room's questions. */
  clear(chatId: string): void;
  onChange(listener: () => void): () => void;
  /** Stops every question. */
  close(): void;
}

export interface AskerDeps {
  ai: Pick<Ai, 'ready'>;
  agent: Agent;
  /** The model rooms learn with, or undefined before the player chose one. */
  model(): LearnModel | undefined;
  view(chatId: string): Promise<RoomView>;
  /** Orders rows by how near they are to texts, or null when it cannot now. */
  rank(
    rows: ReadonlyArray<Known>,
    texts: ReadonlyArray<string>,
    signal: AbortSignalLike,
  ): Promise<ReadonlyArray<number> | null>;
  lines: Learner['lines'];
  cited(chatId: string, revisions: ReadonlyArray<number>): ReturnType<Sources['cited']>;
  versions: Facts['versions'];
  changelog(chatId: string, limit: number): Promise<Changelog>;
  warn(message: string): void;
  log(message: string): void;
}

/**
 * The answer as the player reads it: the IDs the model put in brackets become numbers, and each
 * number a memory to open. An ID the room does not hold is left out. A promise's phase stands for
 * its promise, which is what the memory page shows.
 */
function readCites(said: string, rows: ReadonlyArray<Known>): { text: string; cites: Array<Cite> } {
  const byNode = new Map(rows.map((row) => [row.nodeId, row]));
  const shown = (id: string): Known | undefined => {
    const row = byNode.get(id);
    return row?.predicate === 'phase'
      ? byNode.get(row.roles.find((role) => role.name === 'subject')?.target || '')
      : row;
  };
  const cites: Array<Cite> = [];
  const text = said.replace(
    /[ \t]*(\[{1,2})([^[\]]+)\]{1,2}/g,
    (whole, open: string, inside: string) => {
      const ids = inside.split(/[\s,]+/).filter(Boolean);
      // Single brackets may be the answer's own.
      if (open.length === 1 && !ids.every((id) => byNode.has(id))) {
        return whole;
      }
      const numbers = new Set<number>();
      for (const row of ids.flatMap((id) => shown(id) || [])) {
        let at = cites.findIndex((cite) => cite.nodeId === row.nodeId);
        if (at < 0) {
          at = cites.push({ nodeId: row.nodeId, title: row.title }) - 1;
        }
        numbers.add(at + 1);
      }
      return numbers.size ? ` ${[...numbers].map((number) => `[${number}]`).join('')}` : '';
    },
  );
  return { text: text.trim(), cites };
}

interface Conversation {
  exchanges: ReadonlyArray<Exchange>;
  /** Cancels the question being answered. */
  abort: AbortController | null;
}

const NONE: ReadonlyArray<Exchange> = [];

export function createAsker(deps: AskerDeps): Asker {
  const rooms = new Map<string, Conversation>();
  const listeners = new Set<() => void>();
  let made = 0;

  function put(room: Conversation, exchanges: ReadonlyArray<Exchange>): void {
    room.exchanges = exchanges;
    listeners.forEach((listener) => listener());
  }

  const replace = (room: Conversation, next: Exchange) =>
    put(
      room,
      room.exchanges.map((each) => (each.id === next.id ? next : each)),
    );

  /** Asks the model. Resolves to what became of the question. */
  async function run(
    chatId: string,
    { id, question }: Pick<Exchange, 'id' | 'question'>,
    before: ReadonlyArray<Exchange>,
    signal: AbortSignalLike,
    calling: (tool: string, query?: string) => void,
  ): Promise<Exchange> {
    const failed = (why: string): Exchange => ({ id, question, state: 'failed', why });
    const model = deps.model();
    if (!model) {
      return failed('AI 연결을 아직 고르지 않음');
    }
    await deps.ai.ready;
    const { rows } = await deps.view(chatId);
    const rank = (among: ReadonlyArray<Known>, texts: ReadonlyArray<string>) =>
      deps.rank(among, texts, signal);
    const told = rows.length <= KNOWN_LIMIT;
    const exchanges = before
      .flatMap((each) =>
        each.state === 'answered' ? [{ question: each.question, answer: each.said }] : [],
      )
      .slice(-EARLIER);
    // A follow-up may name nothing by itself, so the question before it counts too.
    const about = [question, ...exchanges.slice(-1).map((each) => each.question)];
    const facts = knownRows(rows, told ? [] : ((await rank(rows, about)) ?? []));
    if (signal.aborted) {
      return { id, question, state: 'stopped' };
    }
    const result = await deps.agent(
      renderRequest({ facts: facts.map(describeRow), total: rows.length, exchanges, question }),
      {
        credential: model.credential,
        ...(model.model ? { model: model.model } : null),
        reasoning: model.reasoning,
        reasoningBudget: model.reasoningBudget,
        signal,
        feature: featureRef('ask'),
        tools: askingTools({
          rows,
          told,
          rank,
          sources: {
            lines: () => deps.lines(chatId),
            cited: (revisions) => deps.cited(chatId, revisions),
          },
          versions: (nodeIds) => deps.versions(chatId, nodeIds),
          changelog: (limit) => deps.changelog(chatId, limit),
          calling,
        }),
      },
    );
    for (const usage of result.usage) {
      deps.log(
        `Question about chat ${chatId}: ${usage.model} ${usage.inTok} in, ${usage.outTok} out`,
      );
    }
    if (!result.ok) {
      return failed(result.error.message);
    }
    const said = result.value.text.trim();
    if (!said) {
      return failed('빈 답이 옴');
    }
    return {
      id,
      question,
      state: 'answered',
      said,
      cutOff: result.value.finishReason === 'length',
      ...readCites(said, rows),
    };
  }

  function start(chatId: string, given: string, kept?: ReadonlyArray<Exchange>): void {
    const question = given.trim().slice(0, QUESTION_LIMIT);
    const room = rooms.get(chatId) ?? { exchanges: NONE, abort: null };
    if (!question || room.abort) {
      return;
    }
    rooms.set(chatId, room);
    const abort = new AbortController();
    room.abort = abort;
    const before = kept ?? room.exchanges;
    const asked = { id: ++made, question };
    put(room, [...before, { ...asked, state: 'asking', doing: null }]);
    const going = () => room.abort === abort;
    void run(chatId, asked, before, abort.signal, (tool, query) => {
      if (going()) {
        replace(room, { ...asked, state: 'asking', doing: { tool, query } });
      }
    })
      .catch((error: unknown): Exchange => {
        deps.warn(`Cannot answer a question about chat ${chatId}: ${errorMessage(error)}`);
        return { ...asked, state: 'failed', why: errorMessage(error) };
      })
      .then((ended) => {
        // A question the player stopped or cleared has ended already.
        if (going()) {
          room.abort = null;
          replace(room, ended);
        }
      });
  }

  function stop(chatId: string): void {
    const room = rooms.get(chatId);
    const abort = room?.abort;
    if (!room || !abort) {
      return;
    }
    room.abort = null;
    put(
      room,
      room.exchanges.map((each): Exchange =>
        each.state === 'asking' ? { id: each.id, question: each.question, state: 'stopped' } : each,
      ),
    );
    abort.abort();
  }

  return {
    of: (chatId) => rooms.get(chatId)?.exchanges ?? NONE,
    ask: (chatId, question) => start(chatId, question),
    retry(chatId, id) {
      const exchanges = rooms.get(chatId)?.exchanges ?? NONE;
      const again = exchanges.find((each) => each.id === id);
      if (again && (again.state === 'stopped' || again.state === 'failed')) {
        start(
          chatId,
          again.question,
          exchanges.filter((each) => each !== again),
        );
      }
    },
    stop,
    clear(chatId) {
      stop(chatId);
      if (rooms.delete(chatId)) {
        listeners.forEach((listener) => listener());
      }
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    close: () => [...rooms.keys()].forEach(stop),
  };
}
