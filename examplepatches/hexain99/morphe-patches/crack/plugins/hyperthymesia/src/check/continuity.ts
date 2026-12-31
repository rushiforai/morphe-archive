// The continuity check: when the story has finished a reply, whether it contradicts what the room
// remembers. The memories worth asking about are found by the reply, the player's message it answers,
// and the replies before it in a room that recalls by them, as recall finds memories (candidates.ts):
// by semantic search alone in a room that finds by it, a cloud encoder included, and by their words in
// a room that does not. A reply for which none is found, such as one that cannot be encoded in a room
// that finds by semantic search, asks nothing. The others go to a decision model in one
// request, one yes-or-no question per memory, and only the surest contradiction is kept, as a flag on
// that reply for the player to read. Nothing here changes a message, and nothing waits for it: the
// check starts after the reply and is dropped when the chat moves on.
//
// It sends sentences of the reply or all of it, the player's message before it, and the memories they
// are checked against, and a cloud encoder every text it finds memories by, so only rooms whose player
// turned it on ask.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Ai, NoulQuestion } from '../../../ai/src/api.ts';
import { statement } from '../compose/recall.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { errorMessage } from '../../../lib/util.ts';
import { candidates, sentences } from './candidates.ts';
import type { Close, CloseTo, Exchange, Pair } from './candidates.ts';
import type { Criteria, PromptEdit } from '../prompts.ts';
import renderQuestion from './question.hbs';

/** The probability from which a reply counts as contradicting a memory. A first guess, not measured. */
export const CONTRADICTS = 0.9;
const TIMEOUT_MS = 15_000;

/** A reply that contradicts an entry, as the decision model found. */
export interface Flag {
  messageId: string;
  /** The reply's text when it was checked. The flag stands only for this text. */
  reply: string;
  /** The sentence that contradicts it, or absent when the whole reply was asked about. */
  passage?: string;
  entry: Entry;
}

export interface Continuity {
  /** The story finished a reply. Checks it when the room asks for that. */
  replied(chatId: string, messageId: string, reply: string): void;
  /** The player sent a message, as typed. */
  sent(chatId: string, message: string): void;
  /** The player edited a stored message. */
  edited(chatId: string, messageId: string): void;
  /** The flag on the message, or undefined: the same object until it changes. */
  flag(chatId: string, messageId: string): Flag | undefined;
  /** Drops the flag of the chat, or with null of every chat, and cancels its request. */
  close(chatId: string | null): void;
  onChange(listener: () => void): () => void;
}

export interface ContinuityDeps {
  ai: Pick<Ai, 'decide'>;
  /** The AI connection the room asks, by its ID, or undefined when it may not ask. */
  credential(chatId: string): string | undefined;
  /** The room's prepared view, when it is in memory. */
  view(chatId: string): RoomView | undefined;
  /**
   * What came before a stored reply: the player's message it answers, and the earlier replies the room
   * recalls by. Null when the chat's messages do not hold the reply. Rejects when they cannot be read.
   */
  before(chatId: string, messageId: string): Promise<Omit<Exchange, 'reply'> | null>;
  /**
   * For each text, the entries semantically close to it, nearest first, by the room's encoder, a
   * cloud one included. Null when the texts cannot be encoded.
   */
  near?(
    entries: ReadonlyArray<Entry>,
    texts: ReadonlyArray<string>,
  ): Promise<ReadonlyArray<ReadonlyArray<Close>> | null>;
  /** Whether rooms find memories by semantic search, never by words, as recall does. */
  semantic?(): boolean;
  /** The player's edit of what counts as a contradiction. */
  prompt(): PromptEdit;
  warn(message: string): void;
  log(message: string): void;
}

/** What a pair is asked, whose criteria the player may replace. */
export const CONTRADICTION: Criteria = {
  true: 'The sentence states as fact, in the present of the story, something that cannot be true while the memory holds, and nothing in the reply or player_message explains the change.',
  false:
    'The sentence agrees with the memory or is about something else, or the reply or player_message shows the change happening, such as a handover, a move, or a kept promise, or the sentence is a flashback, a lie, a guess, a wish, or a hypothetical, or who or what it speaks of is unclear.',
};

/** The same of a whole reply. */
const REPLY_CONTRADICTION: Criteria = {
  true: 'The reply states as fact, in the present of the story, something that cannot be true while the memory holds, and nothing in the reply or player_message explains the change.',
  false:
    'The reply agrees with the memory or says nothing of what it is about, or the reply or player_message shows the change happening, such as a handover, a move, or a kept promise, or what contradicts it is a flashback, a lie, a guess, a wish, or a hypothetical, or who or what it speaks of is unclear.',
};

const byRules = (asked: string): Criteria => ({
  true: `By the rules, the ${asked} contradicts the memory.`,
  false: `By the rules, the ${asked} does not contradict the memory.`,
});

function question(pair: Pair, edit: PromptEdit): NoulQuestion {
  return {
    instructions: renderQuestion({
      ...edit,
      memory: statement(pair.entry),
      passage: pair.passage,
      around: pair.around,
    }),
    criteria: edit.own
      ? byRules(pair.passage ? 'sentence' : 'reply')
      : pair.passage
        ? CONTRADICTION
        : REPLY_CONTRADICTION,
  };
}

interface Room {
  /** What the player last sent, as typed, or '' when it is not known. */
  asked: string;
  /** The reply that was last checked for. */
  messageId?: string;
  flag?: Flag;
  cancel?: () => void;
}

export function createContinuity(deps: ContinuityDeps): Continuity {
  const rooms = new Map<string, Room>();
  const listeners = new Set<() => void>();
  const notify = () => listeners.forEach((listener) => listener());

  function room(chatId: string): Room {
    let held = rooms.get(chatId);
    if (!held) {
      held = { asked: '' };
      rooms.set(chatId, held);
    }
    return held;
  }

  /** The chat moved on: its flag and its request are for a reply that is no longer the newest. */
  function reset(held: Room): void {
    held.cancel?.();
    held.cancel = undefined;
    if (!held.flag) {
      return;
    }
    held.flag = undefined;
    notify();
  }

  /** The reply with what came before it as stored, or with what the player last sent when that cannot be read. */
  async function exchangeOf(
    chatId: string,
    held: Room,
    messageId: string,
    reply: string,
  ): Promise<Exchange> {
    const before = await deps.before(chatId, messageId).catch((error: unknown) => {
      deps.warn(
        `Cannot read what came before the reply ${messageId} of chat ${chatId}: ${errorMessage(error)}`,
      );
      return null;
    });
    return { reply, ...(before ?? { message: held.asked, earlier: [] }) };
  }

  /**
   * In a room that finds by semantic search, the entries semantically close to each text, and none when
   * they cannot be encoded. Undefined in a room that finds by words.
   */
  async function closeTo(
    view: RoomView,
    { reply, message, earlier }: Exchange,
  ): Promise<CloseTo | undefined> {
    if (!deps.semantic?.()) {
      return undefined;
    }
    const own = sentences(reply);
    const asked = message.trim() ? [message] : [];
    const texts = [...own, ...asked, ...earlier];
    const found = (texts.length && (await deps.near?.(view.entries, texts))) || [];
    const replies = own.length + asked.length;
    return {
      sentences: found.slice(0, own.length),
      message: found.slice(own.length, replies).flat(),
      earlier: found.slice(replies),
    };
  }

  async function check(
    chatId: string,
    held: Room,
    messageId: string,
    reply: string,
    credential: string,
    view: RoomView,
    signal: AbortSignalLike,
  ): Promise<void> {
    // Read through a function, since the chat can move on during each wait.
    const stopped = () => signal.aborted;
    const exchange = await exchangeOf(chatId, held, messageId, reply);
    if (stopped()) {
      return;
    }
    const close = await closeTo(view, exchange);
    if (stopped()) {
      return;
    }
    const pairs = candidates(view, exchange, close);
    if (!pairs.length) {
      held.cancel = undefined;
      return;
    }
    const questions = Object.fromEntries(
      pairs.map((pair, index) => [`pair_${index}`, question(pair, deps.prompt())]),
    );
    const state = {
      player_message: exchange.message,
      ...(pairs.some((pair) => !pair.passage) && { reply }),
    };
    const answer = await deps.ai.decide(state, questions, {
      credential,
      timeoutMs: TIMEOUT_MS,
      signal,
    });
    if (stopped()) {
      return;
    }
    held.cancel = undefined;
    if (!answer.ok) {
      return deps.warn(
        `Cannot check the reply ${messageId} of chat ${chatId} against its memories, so it is left alone: ${answer.error.message}`,
      );
    }
    for (const usage of answer.usage) {
      deps.log(
        `Continuity check for chat ${chatId}: ${pairs.length} pairs, ${usage.inTok} in, ${usage.outTok} out`,
      );
    }
    const scored = pairs
      .map((pair, index) => ({ pair, probability: answer.value.probabilities[`pair_${index}`] }))
      .filter((each) => each.probability >= CONTRADICTS);
    if (!scored.length) {
      return;
    }
    const { pair } = scored.reduce((surest, each) =>
      each.probability > surest.probability ? each : surest,
    );
    held.flag = { messageId, reply, passage: pair.passage, entry: pair.entry };
    notify();
  }

  return {
    replied(chatId, messageId, reply) {
      const held = room(chatId);
      reset(held);
      held.messageId = messageId;
      const credential = deps.credential(chatId);
      const view = deps.view(chatId);
      if (!credential || !view) {
        return;
      }
      const controller = new AbortController();
      held.cancel = () => controller.abort();
      void check(chatId, held, messageId, reply, credential, view, controller.signal);
    },
    sent(chatId, message) {
      const held = room(chatId);
      reset(held);
      held.asked = message;
    },
    edited(chatId, messageId) {
      const held = rooms.get(chatId);
      if (!held) {
        return;
      }
      // An edit of the reply makes it another text; one of any other message may be of what the player asked.
      if (held.messageId === messageId) {
        reset(held);
      } else {
        held.asked = '';
      }
    },
    flag: (chatId, messageId) => {
      const flag = rooms.get(chatId)?.flag;
      return flag?.messageId === messageId ? flag : undefined;
    },
    close(chatId) {
      for (const [id, held] of rooms) {
        if (chatId === null || id === chatId) {
          reset(held);
        }
      }
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
