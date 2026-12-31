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
//
// How a character speaks to others is the exception to the two words: whoever is named may be about
// to speak, so a character's name alone recalls it. Only what is recalled of it goes with a message
// (preview.ts), so it is recalled also when the chat already holds it, and only when both characters
// were found. The one the player plays is in every scene and rarely named, so they count as found.
// While no memory has that one's name, one of the two is enough, or how others speak to the player
// would stay out.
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
  /** The turn a reply answers, shared with its rerolls. */
  parentTurnId?: string;
}

/** What was last read of the chat. A part that is null was not read, or is out of date. */
export interface ChatContext {
  /** The newest messages, oldest first. */
  recent: ReadonlyArray<Turn> | null;
  memory: ChatMemories | null;
  /** The name of the character the player plays, or null when Crack gave none. */
  persona?: string | null;
  /** The hashes of the chat's messages as the learner last read them, oldest first. */
  hashes?: ReadonlyArray<string>;
}

/** How many of the draft's words an entry must hold to be recalled without being picked. */
export const WORDS_NEEDED = 2;
/** How many of the story's newest replies recall also searches: what a scene called for still counts an exchange later. */
const REPLIES = 2;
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
 * Says of an entry whether the next reply already has its statement, so repeating it adds nothing: the
 * player wrote it in the draft, the last exchange or a reply recall searched holds it, or one of
 * Crack's memories that go with every reply does. Only the statement itself counts, never a shared
 * name or similar wording. A long-term memory may not reach the reply, so it covers nothing, and neither does anything that
 * was not read. A learned entry is covered also when every message it cites is one of the newest
 * `IN_CONTEXT`, which the story's model reads with the reply however the entry words it.
 */
function coverage(
  draft: string,
  context: ChatContext,
  replies: ReadonlyArray<string>,
): (entry: Pick<Entry, 'body' | 'cites'>) => boolean {
  const seen = context.hashes?.slice(-IN_CONTEXT) || [];
  const lastUser = context.recent ? lastOfPlayer(context.recent) : -1;
  const lastExchange = context.recent ? context.recent.slice(Math.max(lastUser, 0)) : [];
  const fresh = context.memory
    ? [...context.memory.shortTerm, ...context.memory.relationship, ...context.memory.goal]
    : [];
  const texts = [draft, ...replies, ...lastExchange.map((turn) => turn.content), ...fresh].map(
    fold,
  );
  return (entry) => {
    const said = claim(entry);
    return (
      !said ||
      (!!entry.cites?.length && entry.cites.every((hash) => seen.includes(hash))) ||
      texts.some((text) => text.includes(said))
    );
  };
}

/** The texts of the story's `REPLIES` newest replies among the messages, newest first. */
export const lastReplies = (recent: ReadonlyArray<Turn> | null): Array<string> =>
  (recent || [])
    .filter((turn) => turn.role === 'assistant' && !isEventMessage(turn) && turn.content.trim())
    .slice(-REPLIES)
    .reverse()
    .map((turn) => turn.content);

const shares = (a: Match, b: Match) => a.terms.some((term) => b.terms.includes(term));

/** An entry a draft is semantically close to: what semantic search gives recall. */
export interface Near {
  revision: number;
}

/**
 * Why an entry was recalled without being picked: the words of the draft it shares, as the player
 * wrote them, the words of one of the story's last replies it shares, the entry the draft's words recalled
 * that the graph links it to, how semantically close it is, that the player repaired a reply the
 * continuity check found contradicting it, that it is a line of the standing list, or that it says how
 * one character speaks to another.
 */
export type Why =
  | { by: 'words'; words: ReadonlyArray<string> }
  | { by: 'reply'; words: ReadonlyArray<string> }
  | { by: 'link'; from: Entry }
  | { by: 'meaning' }
  | { by: 'repair' }
  | { by: 'standing' }
  | { by: 'speech' };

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
function spokenOf(qualified: ReadonlyArray<Match>, answered: Set<string>): Array<Entry> {
  return qualified.flatMap((match) => {
    if (match.terms.some((term) => answered.has(term))) {
      return [];
    }
    match.terms.forEach((term) => answered.add(term));
    const tied = qualified.some(
      (other) => other !== match && other.score === match.score && shares(other, match),
    );
    return tied ? [] : [match.entry];
  });
}

/** The characters a text names, among others, with the terms that name them. */
const namedIn = (matches: ReadonlyArray<Match>): Array<{ entity: Entry; by: Array<string> }> =>
  matches.flatMap(({ entry, terms: shared }) => {
    const names = terms([entry.title, ...(entry.cues || [])].join(' '));
    const by = entry.kind === 'entity' ? shared.filter((term) => names.includes(term)) : [];
    return by.length ? [{ entity: entry, by }] : [];
  });

/** How the characters found in a text speak and are spoken to, with the words that name them: first where both were found, then the ones written later. */
function speechOf(
  view: RoomView,
  text: string,
  found: ReadonlyArray<{ entity: Entry; by: ReadonlyArray<string> }>,
): Array<{ entry: Entry; words: Array<string> }> {
  const named = found.map(({ entity, by }) => ({ by, linked: new Set(view.linked(entity)) }));
  return view.entries
    .filter((entry) => entry.address)
    .flatMap((entry) => {
      const of = named.filter(({ linked }) => linked.has(entry));
      return of.length
        ? [
            {
              entry,
              count: of.length,
              words: wordsGiving(
                text,
                of.flatMap(({ by }) => by),
              ),
            },
          ]
        : [];
    })
    .reverse()
    .sort((a, b) => b.count - a.count);
}

/**
 * The entries the draft recalls, best first: the ones its words recall, then the ones the story's
 * last replies recall, then the ones linked to what the draft speaks of, so that where space is short a
 * link never takes that of a direct match. Nothing limits how many. `skip` says which entries are
 * out: those the player picked or removed. Such an entry, or one already said, still brings what is
 * linked to it, since the draft speaks of it all the same. With `context` null, nothing is left out for
 * being said already.
 *
 * `replies` are the story's last replies, newest first, in a room that also recalls by them, so a
 * draft that only answers one ("of course") gets what the reply asked about, also an exchange later.
 * Their words recall as the draft's do, except for words that the draft's own reminders or those of a
 * newer reply answer to. They bring nothing linked, which only the draft's own
 * words do.
 *
 * `semantic` is given in a room that finds by semantic search: no entry is recalled by the words of
 * the draft or the replies. `semantic.near` are the entries semantically close to the draft, nearest
 * first, and `semantic.replies` those close to each of the replies, empty when the text could not be
 * encoded. All of them are recalled that pass the same checks, and those close to the draft bring
 * what the graph links to them.
 *
 * How one character speaks to another is recalled by words when the text names either of them, and takes
 * no word from another memory. By semantic search it is recalled when it is close to the text itself
 * or either of them is, also for a reply. What the replies bring of it goes last, so it takes no space
 * from a link, and after that what the checks would leave out of other memories. In the end only what
 * is between characters that the draft and the replies found together stays, or any that was found
 * while the room does not know the player's own character by `context.persona`.
 */
export function recall(
  view: RoomView,
  draft: string,
  context: ChatContext | null,
  skip: (entry: Entry) => boolean,
  replies: ReadonlyArray<string> = [],
  semantic?: { near: ReadonlyArray<Near>; replies: ReadonlyArray<ReadonlyArray<Near>> },
): Array<Recalled> {
  const byRevision = new Map(view.entries.map((entry) => [entry.revision, entry]));
  const entriesOf = (near: ReadonlyArray<Near>) =>
    near.flatMap(({ revision }) => byRevision.get(revision) || []);
  const matching = (text: string) => view.matches(text).filter((match) => !match.entry.address);
  const matches = semantic ? [] : matching(draft);
  const qualified = matches.filter((match) => match.terms.length >= WORDS_NEEDED);
  const isCovered = context ? coverage(draft, context, replies) : () => false;
  const answered = new Set<string>();
  const spoken = semantic ? entriesOf(semantic.near) : spokenOf(qualified, answered);
  // An entity and what is linked to it do not compete: the draft speaks of the entity also when one of those answered its words.
  const behind = qualified.flatMap((match) =>
    match.entry.kind === 'entity' &&
    !spoken.includes(match.entry) &&
    spoken.some((entry) => view.linked(entry).includes(match.entry))
      ? [match.entry]
      : [],
  );
  const named = namedIn(matches);
  /** The characters found, among other entries. */
  const present = new Set([...spoken, ...behind, ...named.map(({ entity }) => entity)]);
  const recalled: Array<Recalled> = [];
  const claims = new Set<string>();
  /** How the characters speak where the chat already holds it. */
  const heldSpeech: Array<Recalled> = [];
  /** Adds those that pass and that say what none before them does. */
  const add = (found: ReadonlyArray<Recalled>) => {
    for (const each of found) {
      const said = claim(each.entry);
      if (claims.has(said) || skip(each.entry)) {
        continue;
      }
      const covered = isCovered(each.entry);
      if (!covered || view.speech.includes(each.entry)) {
        claims.add(said);
        (covered ? heldSpeech : recalled).push(each);
      }
    }
  };
  add(
    semantic
      ? spoken.map((entry) => ({ entry, why: { by: 'meaning' } }))
      : qualified.flatMap((match): Array<Recalled> =>
          spoken.includes(match.entry)
            ? [{ entry: match.entry, why: { by: 'words', words: wordsGiving(draft, match.terms) } }]
            : [],
        ),
  );
  add(
    speechOf(view, draft, named).map(({ entry, words }) => ({
      entry,
      why: { by: 'words', words },
    })),
  );
  const speech: Array<Recalled> = [];
  for (const near of semantic?.replies || []) {
    const by = (entry: Entry): Recalled => ({ entry, why: { by: 'reply', words: [] } });
    const close = entriesOf(near);
    close.forEach((entry) => present.add(entry));
    add(close.filter((entry) => !entry.address).map(by));
    const characters = close.flatMap((entity) =>
      entity.kind === 'entity' ? [{ entity, by: [] }] : [],
    );
    speech.push(
      ...close.filter((entry) => entry.address).map(by),
      ...speechOf(view, '', characters).map(({ entry }) => by(entry)),
    );
  }
  for (const reply of semantic ? [] : replies) {
    const matched = matching(reply);
    const namedThere = namedIn(matched);
    namedThere.forEach(({ entity }) => present.add(entity));
    const heard = matched.filter((match) => match.terms.length >= WORDS_NEEDED);
    const replied = spokenOf(heard, answered);
    add(
      heard.flatMap((match): Array<Recalled> =>
        replied.includes(match.entry)
          ? [{ entry: match.entry, why: { by: 'reply', words: wordsGiving(reply, match.terms) } }]
          : [],
      ),
    );
    speech.push(
      ...speechOf(view, reply, namedThere).map(({ entry, words }): Recalled => ({
        entry,
        why: { by: 'reply', words },
      })),
    );
  }
  add(linkedTo(view, spoken.concat(behind), matches));
  add(speech);
  const persona = fold(context?.persona || '');
  const players = view.entries.filter(
    (entry) =>
      entry.kind === 'entity' &&
      persona &&
      [entry.title, ...(entry.cues || [])].some((name) => fold(name) === persona),
  );
  players.forEach((entry) => present.add(entry));
  const together = (entry: Entry) =>
    view.linked(entry).every((other) => other.kind !== 'entity' || present.has(other));
  return recalled
    .concat(heldSpeech)
    .filter(({ entry }) => !players.length || !view.speech.includes(entry) || together(entry));
}
