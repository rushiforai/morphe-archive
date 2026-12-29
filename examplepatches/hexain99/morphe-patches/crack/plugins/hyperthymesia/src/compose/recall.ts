// Automatic recall: which of the room's entries a draft calls for without the player picking them.
// It runs on the room's prepared view and on what was last read of the chat, all in memory.
//
// An entry qualifies when two of the draft's words are words of the entry, so a name alone, or one
// shared everyday word, recalls nothing; such an entry is still found with `@`. Of the entries that
// answer to the same words, only the best one is recalled, and none when two are equally good: the
// player picks between them with `@`. An entry whose statement the chat already holds is left out,
// and so is one learned only from messages recent enough that the story's model still reads them.
//
// What the draft's words recall brings what the room's graph links to it: the states, promises,
// scenes, and reports one role away, so a draft about the key also gets who holds it and what was
// promised about it, although the key's own entry answered those words. A link is followed one
// step, and never to an entity, whose entry only describes it: who takes part in something does not
// make everything about them relevant.
import { isEventMessage, lastOfPlayer } from '../../../lib/crack-chat.ts';
import type { ChatMemories } from '../../../lib/crack-chat.ts';
import { fold, terms } from '../store/search.ts';
import type { Match } from '../store/search.ts';
import type { Entry, RoomView } from '../store/view.ts';

/** A message of the chat, as far as recall reads it. */
export interface Turn {
  /** The stored message's ID, when it was read from Crack. */
  id?: string;
  role: string;
  content: string;
  /** Names a story event's own message, which is neither the player's nor a reply. */
  kind?: string;
}

/** What was last read of the chat. A part that is null was not read, or is out of date. */
export interface ChatContext {
  /** The newest messages, oldest first. */
  recent: ReadonlyArray<Turn> | null;
  memory: ChatMemories | null;
  /** The chat's messages that nothing was learned from yet, oldest first. */
  tail?: ReadonlyArray<{ id: string; text: string }>;
  /** The hashes of the chat's messages as the learner last read them, oldest first. */
  hashes?: ReadonlyArray<string>;
}

/** How many of the draft's words an entry must hold to be recalled without being picked. */
export const WORDS_NEEDED = 2;
/** The most reminders one draft gets by links alone. */
const LINKED = 3;
/** The most reminders one draft gets by the words of the reply it answers. */
const REPLIED = 2;
/** How many of the chat's newest messages the story's model surely still reads with the next reply. */
const IN_CONTEXT = 6;

/** The sentence an entry adds to a message: its text on one line. */
export const statement = (entry: Pick<Entry, 'body'>): string =>
  entry.body.replace(/\s*\n\s*/g, ' ').trim();

/** A statement as it is compared with other text: folded, without the punctuation that ends it. */
export const claim = (entry: Pick<Entry, 'body'>): string =>
  fold(statement(entry)).replace(/[.!?。…]+$/, '');

/** Whether two entries say the same thing in the same words. */
export const sameClaim = (a: Pick<Entry, 'body'>, b: Pick<Entry, 'body'>): boolean =>
  claim(a) === claim(b);

/**
 * Whether the next reply already has the entry's statement, so repeating it adds nothing: the
 * player wrote it in the draft, the last exchange or the reply recall searched holds it, or one of
 * Crack's memories that go with every reply does. Only the statement itself counts, never a shared
 * name or similar wording. A long-term memory may not reach the reply, so it covers nothing, and neither does anything that
 * was not read. A learned entry is covered also when every message it cites is one of the newest
 * `IN_CONTEXT`, which the story's model reads with the reply however the entry words it.
 */
function isCovered(
  entry: Pick<Entry, 'body' | 'cites'>,
  draft: string,
  context: ChatContext,
  reply = '',
): boolean {
  const said = claim(entry);
  if (!said) {
    return true;
  }
  const seen = context.hashes?.slice(-IN_CONTEXT) || [];
  if (entry.cites?.length && entry.cites.every((hash) => seen.includes(hash))) {
    return true;
  }
  const lastUser = context.recent ? lastOfPlayer(context.recent) : -1;
  const lastExchange = context.recent ? context.recent.slice(Math.max(lastUser, 0)) : [];
  const fresh = context.memory
    ? [...context.memory.shortTerm, ...context.memory.relationship, ...context.memory.goal]
    : [];
  return [draft, reply, ...lastExchange.map((turn) => turn.content), ...fresh].some((text) =>
    fold(text).includes(said),
  );
}

/** The chat without the unlearned messages from this one on. What was read of it apart from them stays. */
export function chatBefore(context: ChatContext, messageId: string | undefined): ChatContext {
  const at = context.tail?.findIndex(({ id }) => id === messageId) ?? -1;
  return at < 0 ? context : { ...context, tail: context.tail?.slice(0, at) };
}

/** The text of the story's newest reply among the messages, or '' when they hold none. */
export const lastReply = (recent: ReadonlyArray<Turn> | null): string =>
  (recent || []).filter((turn) => turn.role === 'assistant' && !isEventMessage(turn)).pop()
    ?.content || '';

/** The entries later turns can change that a message not learned from yet speaks of, by revision: they may have changed with it. */
export const unsureOf = (view: RoomView, tail: ReadonlyArray<string>): Set<number> =>
  new Set(
    tail.flatMap((text) =>
      view
        .matches(text)
        .flatMap((match) =>
          match.entry.mutable && match.terms.length >= WORDS_NEEDED ? [match.entry.revision] : [],
        ),
    ),
  );

const shares = (a: Match, b: Match) => a.terms.some((term) => b.terms.includes(term));

/** An entry a draft is semantically close to: what semantic search gives recall. */
export interface Near {
  revision: number;
}

/**
 * Why an entry was recalled without being picked: the words of the draft it shares, as the player
 * wrote them, the words of the story's last reply it shares, the entry the draft's words recalled
 * that the graph links it to, how semantically close it is, that the player repaired a reply the
 * continuity check found contradicting it, or that it is a line of the standing list.
 */
export type Why =
  | { by: 'words'; words: ReadonlyArray<string> }
  | { by: 'reply'; words: ReadonlyArray<string> }
  | { by: 'link'; from: Entry }
  | { by: 'meaning' }
  | { by: 'repair' }
  | { by: 'standing' };

/** An entry recalled without being picked, with why. */
export interface Recalled {
  entry: Entry;
  why: Why;
}

/** The draft's words that give any of the terms, without the punctuation around them, each once. */
const wordsGiving = (draft: string, shared: ReadonlyArray<string>): Array<string> => [
  ...new Set(
    draft
      .split(/\s+/)
      .flatMap((word) =>
        terms(word).some((term) => shared.includes(term))
          ? [word.replace(/^[^\p{L}\p{N}]+|[^\p{L}\p{N}]+$/gu, '')]
          : [],
      ),
  ),
];

/** What holds now, a state or a promise, goes before what happened or was said. */
const standing = (entry: Entry): boolean => entry.kind === 'state' || entry.kind === 'promise';

/**
 * The entries linked to the ones the draft speaks of, best first: what holds now, then what
 * happened; of those, the ones that share more with the draft, then the ones written later. Each
 * is from the first of `spoken` that links to it.
 */
function linkedTo(
  view: RoomView,
  spoken: ReadonlyArray<Entry>,
  matches: ReadonlyArray<Match>,
): Array<Recalled> {
  const score = new Map(matches.map((match) => [match.entry, match.score]));
  const from = new Map<Entry, Entry>();
  for (const entry of spoken) {
    for (const other of view.linked(entry)) {
      if (other.kind !== 'entity' && !spoken.includes(other) && !from.has(other)) {
        from.set(other, entry);
      }
    }
  }
  return view.entries
    .flatMap((entry) => {
      const linker = from.get(entry);
      return linker ? [{ entry, why: { by: 'link', from: linker } as const }] : [];
    })
    .reverse()
    .sort(
      (a, b) =>
        Number(standing(b.entry)) - Number(standing(a.entry)) ||
        (score.get(b.entry) || 0) - (score.get(a.entry) || 0),
    );
}

/**
 * Of the matches that share enough words with a text, the entries the text speaks of: the best of
 * those that answer to the same words, none where two are equally good, and none for the words
 * already `answered`, which it adds the words it answers to.
 */
function spokenOf(
  qualified: ReadonlyArray<Match>,
  answered: Set<string>,
  unsure: ReadonlySet<number>,
): Array<Entry> {
  return qualified.flatMap((match) => {
    if (match.terms.some((term) => answered.has(term))) {
      return [];
    }
    match.terms.forEach((term) => answered.add(term));
    const tied = qualified.some(
      (other) => other !== match && other.score === match.score && shares(other, match),
    );
    return tied || unsure.has(match.entry.revision) ? [] : [match.entry];
  });
}

/**
 * The entries the draft recalls, best first: the ones its words recall, then at most `LINKED` of
 * the ones linked to what its words speak of. `skip` says which entries are out: those the player
 * picked or removed. Such an entry, or one already said, still brings what is linked to it, since
 * the draft speaks of it all the same; an entry that waits for unlearned turns does not, since its
 * links may have changed with it.
 *
 * `reply` is the story's last reply, in a room that also recalls by it, so a draft that only answers
 * it ("of course") gets what the reply asked about. Its words recall as the draft's do, except for
 * words the draft's own reminders answer to, and at most `REPLIED` such entries go after everything
 * the draft recalls. They bring nothing linked, which only the draft's own words do.
 *
 * `semantic` is given in a room that finds by semantic search: no entry is recalled by the words of
 * the draft or the reply. `semantic.near` are the entries semantically close to the draft, nearest
 * first, and `semantic.reply` those close to the reply, both empty when the text could not be
 * encoded. Only the nearest entry is taken, as only the best of the entries that answer to the same
 * words is, and it passes the same checks and brings what the graph links to it. The reply recalls
 * the first of its close entries that passes and is not recalled already.
 */
export function recall(
  view: RoomView,
  draft: string,
  context: ChatContext,
  skip: (entry: Entry) => boolean,
  reply = '',
  semantic?: { near: ReadonlyArray<Near>; reply: ReadonlyArray<Near> },
): Array<Recalled> {
  const matches = semantic ? [] : view.matches(draft);
  const qualified = matches.filter((match) => match.terms.length >= WORDS_NEEDED);
  const unsure = unsureOf(
    view,
    (context.tail || []).map(({ text }) => text),
  );
  const passes = (entry: Entry) =>
    !unsure.has(entry.revision) && !skip(entry) && !isCovered(entry, draft, context, reply);
  const answered = new Set<string>();
  const nearest = semantic?.near.length
    ? view.entries.find((entry) => entry.revision === semantic.near[0].revision)
    : undefined;
  const spoken = semantic
    ? nearest && !unsure.has(nearest.revision)
      ? [nearest]
      : []
    : spokenOf(qualified, answered, unsure);
  // An entity and what is linked to it do not compete: the draft speaks of the entity also when one of those answered its words.
  const behind = qualified.flatMap((match) =>
    match.entry.kind === 'entity' &&
    !spoken.includes(match.entry) &&
    spoken.some((entry) => view.linked(entry).includes(match.entry))
      ? [match.entry]
      : [],
  );
  const found: Array<Recalled> = semantic
    ? spoken.filter(passes).map((entry) => ({ entry, why: { by: 'meaning' } }))
    : qualified.flatMap((match): Array<Recalled> =>
        spoken.includes(match.entry) && passes(match.entry)
          ? [{ entry: match.entry, why: { by: 'words', words: wordsGiving(draft, match.terms) } }]
          : [],
      );
  const linked = linkedTo(view, spoken.concat(behind), matches).filter(
    (each) =>
      passes(each.entry) &&
      !(semantic && found.some((other) => sameClaim(other.entry, each.entry))),
  );
  const own = found.concat(linked.slice(0, LINKED));
  if (!reply.trim()) {
    return own;
  }
  if (semantic) {
    const close = semantic.reply.flatMap(
      (found) => view.entries.find((entry) => entry.revision === found.revision) || [],
    );
    const first = close.find(
      (entry) => passes(entry) && !own.some((found) => sameClaim(found.entry, entry)),
    );
    return first ? own.concat({ entry: first, why: { by: 'reply', words: [] } }) : own;
  }
  const heard = view.matches(reply).filter((match) => match.terms.length >= WORDS_NEEDED);
  const replied = spokenOf(heard, answered, unsure);
  const byReply = heard.flatMap((match): Array<Recalled> =>
    replied.includes(match.entry) &&
    passes(match.entry) &&
    !own.some((found) => sameClaim(found.entry, match.entry))
      ? [{ entry: match.entry, why: { by: 'reply', words: wordsGiving(reply, match.terms) } }]
      : [],
  );
  return own.concat(byReply.slice(0, REPLIED));
}
