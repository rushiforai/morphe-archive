// How the characters of a scene speak to each other: which of these lines a message takes. It is apart
// from recall (recall.ts), because only who is there matters and not what a text is about.
//
// A character is there when the draft or one of the story's last replies names them, by a word of their
// title or all words of a cue. Closeness in meaning does not tell who is in a scene, so this goes by
// words also in a room that finds memories by semantic search, and waits for none. Each word has to be in
// the text whole, though a particle may follow. The two syllables that other memories go by are too few
// for one word: "협회" would name whoever has the cue "협회장". A code block names nobody: replies often
// end in a status panel in one that lists every character.
//
// A line goes when both of its characters are there. The one the player plays is in every scene and
// rarely named, so they count as there. While no memory has that one's name, one of the two is enough,
// or how others speak to the player would stay out.
import { fold, isHangul, wordsOf } from '../store/search.ts';
import type { Entry, RoomView } from '../store/view.ts';
import { bare } from './recall.ts';
import type { Recalled } from './recall.ts';

/** A code block as Crack's Markdown draws it, up to the end of the text when nothing closes it, or a line's part between triple backticks. */
const CODE =
  /^ {0,3}(`{3,}(?=[^`\n]*$)|~{3,})[^\n]*(?:\n[\s\S]*?)?(?:^ {0,3}\1[~`]* *$|$(?![\s\S]))|`{3}[^`\n]+`{3}/gm;

/** The words of a text that name the entity, or none when it does not. */
function naming(entity: Entry, said: ReadonlyArray<string>): Array<string> {
  const giving = (name: string) =>
    said.filter((word) => (isHangul(name) ? word.startsWith(name) : word === name));
  const cues = (entity.cues || []).map((cue) => wordsOf(cue).map(giving));
  return [
    ...wordsOf(entity.title).map(giving),
    ...cues.filter((words) => words.every((found) => found.length)).flat(),
  ].flat();
}

/**
 * How the characters speak whom the draft and the replies, newest first, name together: those of the
 * draft first, then of each reply, and of each text those between two it names, then the ones written
 * later. `persona` is the name of the character the player plays.
 */
export function speechFor(
  view: RoomView,
  draft: string,
  replies: ReadonlyArray<string>,
  persona?: string | null,
): Array<Recalled> {
  const entities = view.entries.filter((entry) => entry.kind === 'entity');
  const player = fold(persona || '');
  const players = entities.filter(
    (entity) =>
      player && [entity.title, ...(entity.cues || [])].some((name) => fold(name) === player),
  );
  const present = new Set(players);
  const lines = view.entries
    .filter((entry) => entry.address)
    .map((entry) => ({
      entry,
      between: view.linked(entry).filter((other) => other.kind === 'entity'),
    }))
    .reverse();
  const found = [draft, ...replies].flatMap((text, index) => {
    const written = text
      .replace(CODE, ' ')
      .split(/\s+/)
      .map((word) => ({ word, gives: wordsOf(word) }));
    const said = [...new Set(written.flatMap(({ gives }) => gives))];
    const named = new Map(
      entities.flatMap((entity) => {
        const words = naming(entity, said);
        return words.length ? [[entity, words] as const] : [];
      }),
    );
    named.forEach((_, entity) => present.add(entity));
    const by = index ? 'reply' : 'words';
    return lines
      .map((line) => ({
        ...line,
        of: line.between.flatMap((other) => named.get(other) ?? []),
        count: line.between.filter((other) => named.has(other)).length,
      }))
      .filter(({ count }) => count)
      .sort((a, b) => b.count - a.count)
      .map(({ entry, between, of }) => ({
        entry,
        between,
        why: {
          by,
          words: [
            ...new Set(
              written.flatMap(({ word, gives }) =>
                gives.some((each) => of.includes(each)) ? [bare(word)] : [],
              ),
            ),
          ],
        } as const,
      }));
  });
  const taken = new Set<Entry>();
  return found.flatMap(({ entry, between, why }) => {
    if (taken.has(entry) || (players.length && !between.every((other) => present.has(other)))) {
      return [];
    }
    taken.add(entry);
    return [{ entry, why }];
  });
}
