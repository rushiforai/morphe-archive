// Which of a finished reply's sentences are worth asking a decision model about, and against which
// of the room's entries. It runs on the room's prepared view, in memory, and decides nothing: sharing
// words with an entry says a sentence speaks of the same thing, never that it contradicts it.
//
// A sentence is paired with an entry that holds two of its words, as automatic recall asks of a
// draft, and with what holds now, a state or an open promise, one link away from such an entry. Only
// what can still be contradicted is an entry to check against: a rule, a state, an open promise, or
// what an entity is. A scene happened and a report was said, whatever the story does next. An entry
// later turns can change is left out while a message not learned from yet speaks of it, since the
// reply may be right about what changed. A reply that holds an entry's statement as it stands agrees
// with it.
//
// Words miss a sentence that says the same thing otherwise. In a room that finds by semantic search
// (embed/semantic.ts), every sentence is paired by semantic search instead: with the entry nearest to
// it and what holds now one link from that entry, and with nothing for its words. Being semantically
// near decides as little as sharing words does.
import { fold } from '../store/search.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { statement } from '../compose/recall.ts';

/** A sentence of a reply with an entry it may contradict. */
export interface Pair {
  /** The sentence, as the reply has it. */
  passage: string;
  /** The sentence with the ones around it, to tell who speaks and when. */
  around: string;
  entry: Entry;
}

/** How many of a sentence's words an entry must hold. */
const WORDS_NEEDED = 2;
/** The most pairs one reply is checked for. */
const PAIRS = 3;
/** How many sentences before a sentence go with it, and how many after. */
const BEFORE = 2;
const AFTER = 1;

const SENTENCES = /[^.!?。…\n]+[.!?。…]*["'”’」』)\]*]*/g;

/** The reply's sentences, in order, without the white space around them. */
export function sentences(reply: string): Array<string> {
  return (reply.match(SENTENCES) || []).map((sentence) => sentence.trim()).filter(Boolean);
}

/** What holds whatever happens next comes first: a rule, then a state, a promise, and what an entity is. */
const RANK: Partial<Record<string, number>> = { rule: 0, state: 1, promise: 2, entity: 3 };

/**
 * The pairs to ask about, best first, at most `PAIRS`: each entry once, with the sentence that
 * shares most with it. `tail` are the texts of the chat's messages nothing was learned from yet,
 * the reply itself left out. `near`, given in a room that finds by semantic search, holds the
 * entries semantically close to each sentence, nearest first, by the sentence's place in
 * `sentences(reply)`, and no sentence is paired by its words: the nearest entry ranks by how near it
 * is and brings what is linked to it. A sentence `near` lacks is paired with nothing.
 */
export function candidates(
  view: RoomView,
  reply: string,
  tail: ReadonlyArray<string>,
  near?: ReadonlyMap<number, ReadonlyArray<{ revision: number; score: number }>>,
): Array<Pair> {
  const said = fold(reply);
  const unsure = new Set(
    tail.flatMap((text) =>
      view
        .matches(text)
        .flatMap((match) =>
          match.entry.mutable && match.terms.length >= WORDS_NEEDED ? [match.entry.revision] : [],
        ),
    ),
  );
  const checkable = (entry: Entry) =>
    RANK[entry.kind] !== undefined &&
    !unsure.has(entry.revision) &&
    !said.includes(fold(statement(entry)).replace(/[.!?。…]+$/, ''));
  const all = sentences(reply);
  const best = new Map<Entry, { index: number; score: number }>();
  const offer = (entry: Entry, index: number, score: number) => {
    const held = best.get(entry);
    if (checkable(entry) && (!held || score > held.score)) {
      best.set(entry, { index, score });
    }
  };
  // What is linked ranks under every entry the sentence's own words, or its meaning, found.
  const withLinked = (entry: Entry, index: number, score: number) => {
    offer(entry, index, score);
    for (const linked of view.linked(entry)) {
      if (linked.mutable) {
        offer(linked, index, 0);
      }
    }
  };
  if (!near) {
    all.forEach((sentence, index) => {
      for (const match of view.matches(sentence)) {
        if (match.terms.length >= WORDS_NEEDED) {
          withLinked(match.entry, index, match.score);
        }
      }
    });
  }
  near?.forEach((found, index) => {
    const nearest =
      found.length && index < all.length
        ? view.entries.find((entry) => entry.revision === found[0].revision)
        : undefined;
    if (nearest) {
      withLinked(nearest, index, found[0].score);
    }
  });
  return [...best]
    .sort(([a, x], [b, y]) => (RANK[a.kind] ?? 0) - (RANK[b.kind] ?? 0) || y.score - x.score)
    .slice(0, PAIRS)
    .map(([entry, { index }]) => ({
      passage: all[index],
      around: all.slice(Math.max(0, index - BEFORE), index + AFTER + 1).join(' '),
      entry,
    }));
}
