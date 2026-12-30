// Which memories of the standing list go first when it holds more than a message takes. The learning
// model puts on the list whatever the story must not forget, and only the scene tells which of that
// the next reply needs. So once a reply is there, a decision model reads the chat's newest messages
// and answers for each memory the model listed, in one request. What the player put on the list goes
// first without asking, then what the scene needs, surest first, then the rest as the list has them,
// since nobody can tell who comes back without warning.
//
// Nothing waits for the answer. Until it is there, and when it fails, the list keeps its own order.
// An answer belongs to the reply it was asked after, as that reply reads, so an edited or rerolled
// one gets its own, and a reroll goes by the reply before the message it answers.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Ai, AiError, NoulQuestion } from '../../../ai/src/api.ts';
import { isEventMessage } from '../../../lib/crack-chat.ts';
import type { Criteria, PromptEdit } from '../prompts.ts';
import { LISTED } from '../store/view.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { size } from './preview.ts';
import { statement } from './recall.ts';
import type { Turn } from './recall.ts';
import renderQuestion from './standing.hbs';

/** The probability from which the scene counts as needing a memory. */
const NEEDED = 0.5;
const TIMEOUT_MS = 15_000;

export interface StandingOrder {
  /** Something of the chat is newly in memory: asks about its newest reply when the list is too long for a message and that was not asked yet. */
  read(chatId: string, view: RoomView, recent: ReadonlyArray<Turn>): void;
  /**
   * The standing list in the order its memories get space after `recent`, the chat's newest messages
   * up to where the message goes, or null while they are not known, which means after the reply last read.
   */
  order(chatId: string, view: RoomView, recent: ReadonlyArray<Turn> | null): ReadonlyArray<Entry>;
  /** Forgets the answers of the chat, or with null of every chat, and cancels its request. */
  close(chatId: string | null): void;
  /** Calls back with the chat whose order an answer changed. */
  onChange(listener: (chatId: string) => void): () => void;
}

export interface StandingDeps {
  ai: Pick<Ai, 'decide'>;
  /** The AI connection the room asks, by its ID, or undefined when it may not ask. */
  credential(chatId: string): string | undefined;
  /** How many code points of the list go with a message. */
  limit(): number;
  /** The player's edit of when the scene needs a memory. */
  prompt(): PromptEdit;
  warn(message: string): void;
  log(message: string): void;
}

/** What a listed memory is asked, whose criteria the player may replace. */
export const SCENE_NEEDS: Criteria = {
  true: 'A person, place, thing, or situation of the current scene is what this fact is about, also when the chat does not name it, so the storyteller needs it to stay consistent.',
  false:
    'The fact is about someone or something that is not part of the current scene, or it would only turn the story to another topic.',
};

const NEEDS_BY_RULES: Criteria = {
  true: 'By the rules, the storyteller should be reminded of the fact.',
  false: 'By the rules, the storyteller should not be reminded of the fact.',
};

const question = (entry: Entry, edit: PromptEdit): NoulQuestion => ({
  instructions: renderQuestion({ ...edit, memory: statement(entry) }),
  criteria: edit.own ? NEEDS_BY_RULES : SCENE_NEEDS,
});

/** How probably the next reply of the scene `turns` show needs each entry, by revision, asked in one request. */
export async function askScene(
  deps: Pick<StandingDeps, 'ai' | 'prompt' | 'log'>,
  about: string,
  turns: ReadonlyArray<Pick<Turn, 'role' | 'content'>>,
  entries: ReadonlyArray<Entry>,
  options: { credential: string; timeoutMs: number; signal: AbortSignalLike },
): Promise<{ ok: true; chances: Map<number, number> } | { ok: false; error: AiError }> {
  const answer = await deps.ai.decide(
    {
      recent_chat: turns
        .filter((turn) => turn.content.trim())
        .map((turn) => ({ by: turn.role === 'user' ? 'player' : 'story', text: turn.content })),
    },
    Object.fromEntries(
      entries.map((entry, index) => [`memory_${index}`, question(entry, deps.prompt())]),
    ),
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

interface Room {
  /** For each reply still among the newest messages, how probably the scene after it needs a memory, by revision. */
  answers: Map<string, Map<number, number>>;
  /** The reply last read. */
  newest: string;
  /** The reply whose request failed, which is not asked about again. */
  failed?: string;
  asking?: { reply: string; revisions: ReadonlySet<number>; cancel: () => void };
}

export function createStandingOrder(deps: StandingDeps): StandingOrder {
  const rooms = new Map<string, Room>();
  const listeners = new Set<(chatId: string) => void>();

  /** The list's memories the player put on, and those the model did, each in the list's order. */
  function split(view: RoomView): { own: Array<Entry>; learned: Array<Entry> } {
    const byPlayer = new Set(
      view.known.flatMap((row) => (row.list === LISTED.player ? [row.nodeId] : [])),
    );
    return {
      own: view.standing.filter((entry) => byPlayer.has(entry.nodeId)),
      learned: view.standing.filter((entry) => !byPlayer.has(entry.nodeId)),
    };
  }

  async function ask(
    chatId: string,
    held: Room,
    reply: string,
    entries: ReadonlyArray<Entry>,
    recent: ReadonlyArray<Turn>,
    credential: string,
    signal: AbortSignalLike,
  ): Promise<void> {
    const answer = await askScene(deps, `Standing list of chat ${chatId}`, recent, entries, {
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
      return deps.warn(
        `Cannot tell which memories of chat ${chatId}'s standing list its scene needs, so the list keeps its order: ${answer.error.message}`,
      );
    }
    const scored = held.answers.get(reply) ?? new Map<number, number>();
    answer.chances.forEach((chance, revision) => scored.set(revision, chance));
    held.answers.set(reply, scored);
    listeners.forEach((listener) => listener(chatId));
  }

  return {
    read(chatId, view, recent) {
      const replies = repliesOf(recent);
      const credential = deps.credential(chatId);
      if (!replies.length || !credential) {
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
      if (held.asking && held.asking.reply !== reply) {
        held.asking.cancel();
        held.asking = undefined;
      }
      const scored = held.answers.get(reply);
      const entries = split(view).learned.filter((entry) => !scored?.has(entry.revision));
      if (
        held.failed === reply ||
        !entries.length ||
        size(view.standing.map(statement).join('\n')) <= deps.limit() ||
        entries.every((entry) => held.asking?.revisions.has(entry.revision))
      ) {
        return;
      }
      held.asking?.cancel();
      const controller = new AbortController();
      held.asking = {
        reply,
        revisions: new Set(entries.map((entry) => entry.revision)),
        cancel: () => controller.abort(),
      };
      void ask(chatId, held, reply, entries, recent, credential, controller.signal);
    },
    order(chatId, view, recent) {
      const held = rooms.get(chatId);
      const reply = recent ? repliesOf(recent)[0] : held?.newest;
      const scored = reply === undefined ? undefined : held?.answers.get(reply);
      if (!scored) {
        return view.standing;
      }
      const { own, learned } = split(view);
      const chance = (entry: Entry) => scored.get(entry.revision) ?? 0;
      const needed = learned
        .filter((entry) => chance(entry) >= NEEDED)
        .sort((a, b) => chance(b) - chance(a));
      return [...own, ...needed, ...learned.filter((entry) => !needed.includes(entry))];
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
