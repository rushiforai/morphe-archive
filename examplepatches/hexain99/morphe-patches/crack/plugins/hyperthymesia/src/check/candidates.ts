// Which of the room's entries a finished reply is checked against with a decision model. It runs on
// the room's prepared view, in memory, and decides nothing: that recall brings an entry says a text
// speaks of the same thing, never that the reply contradicts it.
//
// They are what recall brings (compose/recall.ts), by its rules and as many as it finds: for each of
// the reply's sentences as for a draft, and for the player's message the reply answers with the
// replies before it, as when that message was sent. An entry a sentence recalled is checked against
// that sentence, and one only the message or an earlier reply recalled against the whole reply, since no
// sentence is known to speak of it.
//
// Three things differ from recall. What the recent chat already says is checked too: recall leaves it
// out because the story's model reads it anyway, but the reply can contradict it all the same. A reply
// that holds an entry's statement as it stands agrees with it. And how one character speaks to another
// is left out, since it is about every line they say.
import { fold } from '../store/search.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { claim, recall } from '../compose/recall.ts';

/** A finished reply with what came before it. */
export interface Exchange {
  reply: string;
  /** The player's message it answers, or '' when it is not known. */
  message: string;
  /** The replies before it that recall searches too, newest first. */
  earlier: ReadonlyArray<string>;
}

/** An entry a reply may contradict. */
export interface Pair {
  entry: Entry;
  /** The sentence that may contradict it, as the reply has it. Absent when no sentence found the entry. */
  passage?: string;
  /** The sentence with the ones around it, to tell who speaks and when. */
  around?: string;
}

/** How many sentences before a sentence go with it, and how many after. */
const BEFORE = 2;
const AFTER = 1;

const SENTENCES = /[^.!?。…\n]+[.!?。…]*["'”’」』)\]*]*/g;

/** The reply's sentences, in order, without the white space around them. */
export function sentences(reply: string): Array<string> {
  return (reply.match(SENTENCES) || []).map((sentence) => sentence.trim()).filter(Boolean);
}

/** An entry semantically close to a text, and how close. */
export interface Close {
  revision: number;
  score: number;
}

/** What is semantically close to each of the texts, nearest first. A text that could not be encoded has nothing. */
export interface CloseTo {
  /** By the sentence's place in `sentences(reply)`. */
  sentences: ReadonlyArray<ReadonlyArray<Close>>;
  message: ReadonlyArray<Close>;
  /** By the reply's place in `earlier`. */
  earlier: ReadonlyArray<ReadonlyArray<Close>>;
}

const isAddress = (entry: Entry) => entry.address === true;

/**
 * What to ask about, each statement once: with the sentence that shares most with it of those that
 * recalled it, or without one. `close` is given in a room that finds by semantic search, where nothing
 * is recalled by words.
 */
export function candidates(view: RoomView, exchange: Exchange, close?: CloseTo): Array<Pair> {
  const { reply, message, earlier } = exchange;
  const said = fold(reply);
  const all = sentences(reply);
  const found = new Map<string, { entry: Entry; index?: number; score: number }>();
  all.forEach((sentence, index) => {
    const near = close && (close.sentences[index] ?? []);
    const scores = new Map(
      near
        ? near.map(({ revision, score }) => [revision, score])
        : view.matches(sentence).map(({ entry, score }) => [entry.revision, score]),
    );
    const semantic = near && { near, replies: [] };
    for (const { entry } of recall(view, sentence, null, isAddress, [], semantic)) {
      const score = scores.get(entry.revision) ?? 0;
      const held = found.get(claim(entry));
      if (!held || score > held.score) {
        found.set(claim(entry), { entry, index, score });
      }
    }
  });
  const semantic = close && { near: close.message, replies: close.earlier };
  for (const { entry } of recall(view, message, null, isAddress, earlier, semantic)) {
    if (!found.has(claim(entry))) {
      found.set(claim(entry), { entry, score: 0 });
    }
  }
  return [...found].flatMap(([statement, { entry, index }]): Array<Pair> => {
    if (said.includes(statement)) {
      return [];
    }
    return index === undefined
      ? [{ entry }]
      : [
          {
            entry,
            passage: all[index],
            around: all.slice(Math.max(0, index - BEFORE), index + AFTER + 1).join(' '),
          },
        ];
  });
}
