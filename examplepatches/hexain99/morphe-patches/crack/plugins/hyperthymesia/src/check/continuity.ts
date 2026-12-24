// The continuity check: when the story has finished a reply, whether one of its sentences
// contradicts what the room remembers. The sentences worth asking about are found as recall finds
// memories (candidates.ts): by semantic search alone in a room that finds by it, a cloud encoder
// included, and by their words in a room that does not. A reply with none, such as one that cannot
// be encoded in a room that finds by semantic search, asks nothing. The others go to a decision model in one
// request, one yes-or-no question per pair, and only the surest contradiction is kept, as a flag on
// that reply for the player to read. Nothing here changes a message, and nothing waits for it: the
// check starts after the reply and is dropped when the chat moves on.
//
// It sends sentences of the reply, the player's message before it, and the memories they are
// checked against, and a cloud encoder the reply's sentences, so only rooms whose player turned it on ask.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Ai, NoulQuestion } from '../../../ai/src/api.ts';
import { statement } from '../compose/recall.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { candidates, sentences } from './candidates.ts';
import type { Pair } from './candidates.ts';
import type { Criteria, PromptEdit } from '../prompts.ts';
import renderQuestion from './question.hbs';

/** The probability from which a sentence counts as contradicting a memory. A first guess, not measured. */
export const CONTRADICTS = 0.9;
const TIMEOUT_MS = 15_000;

/** A sentence of a reply that contradicts an entry, as the decision model found. */
export interface Flag {
  messageId: string;
  /** The reply's text when it was checked. The flag stands only for this text. */
  reply: string;
  passage: string;
  entry: Entry;
  probability: number;
}

export interface Continuity {
  /** The story finished the reply. Checks it when the room asks for that. */
  replied(chatId: string, messageId: string, reply: string): void;
  /** The player sent a message, as typed. */
  sent(chatId: string, message: string): void;
  /** A reroll goes out, so the newest reply is about to be another. */
  rerolled(chatId: string): void;
  /** The player edited a stored message. */
  edited(chatId: string, messageId: string): void;
  /** The flag on the message, or undefined: the same object until it changes. */
  flag(chatId: string, messageId: string): Flag | undefined;
  /** The player read the flag and wants it gone. */
  dismiss(chatId: string): void;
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
  /** The texts of the chat's messages nothing was learned from yet. */
  tail(chatId: string): ReadonlyArray<string>;
  /**
   * For each text, the entries semantically close to it, nearest first, by the room's encoder, a
   * cloud one included. Null when the texts cannot be encoded.
   */
  near?(
    chatId: string,
    entries: ReadonlyArray<Entry>,
    texts: ReadonlyArray<string>,
  ): Promise<ReadonlyArray<ReadonlyArray<{ revision: number; score: number }>> | null>;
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

const CONTRADICTION_BY_RULES: Criteria = {
  true: 'By the rules, the sentence contradicts the memory.',
  false: 'By the rules, the sentence does not contradict the memory.',
};

function question(pair: Pair, edit: PromptEdit): NoulQuestion {
  return {
    instructions: renderQuestion({
      ...edit,
      memory: statement(pair.entry),
      passage: pair.passage,
      around: pair.around,
    }),
    criteria: edit.own ? CONTRADICTION_BY_RULES : CONTRADICTION,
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

  /**
   * In a room that finds by semantic search, the entries semantically close to each of the reply's
   * sentences, by the sentence's place, and none for a reply that cannot be encoded. Undefined in a
   * room that pairs by words.
   */
  async function nearOf(
    chatId: string,
    view: RoomView,
    reply: string,
  ): Promise<Map<number, ReadonlyArray<{ revision: number; score: number }>> | undefined> {
    if (!deps.semantic?.()) {
      return undefined;
    }
    const all = sentences(reply);
    const found = all.length ? await deps.near?.(chatId, view.entries, all) : null;
    return new Map(found ? all.map((_, index) => [index, found[index] ?? []]) : []);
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
    const tail = deps.tail(chatId).filter((text) => text !== reply);
    const near = await nearOf(chatId, view, reply);
    if (stopped()) {
      return;
    }
    const pairs = candidates(view, reply, tail, near);
    if (!pairs.length) {
      held.cancel = undefined;
      return;
    }
    const questions = Object.fromEntries(
      pairs.map((pair, index) => [`pair_${index}`, question(pair, deps.prompt())]),
    );
    const answer = await deps.ai.decide({ player_message: held.asked }, questions, {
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
    const { pair, probability } = scored.reduce((surest, each) =>
      each.probability > surest.probability ? each : surest,
    );
    held.flag = { messageId, reply, passage: pair.passage, entry: pair.entry, probability };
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
    rerolled(chatId) {
      const held = rooms.get(chatId);
      if (held) {
        reset(held);
      }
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
    dismiss(chatId) {
      const held = rooms.get(chatId);
      if (held) {
        reset(held);
      }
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
