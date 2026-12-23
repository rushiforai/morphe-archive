// The search index of one room's view. It is built from the entries the view kept, so it can find
// nothing the room may not show. Two readers use it: the `@` search, by what the player typed after
// the sign, and automatic recall, by the words of a draft.
//
// Words are compared by terms. A run of Hangul gives its first two syllables, which a noun keeps
// whatever particle follows it ("열쇠를" and "열쇠로만" both give "열쇠"); a run of Latin letters and
// digits gives itself from three characters on. Text in other scripts gives no terms, so it is found
// by `@` only, which also compares whole text. An entry's cues count as its words for both readers,
// and are never shown.
//
// Words that place a time relative to when they were said, such as "오늘", "내일도", and "아까는",
// give no term: the "오늘" of a draft is rarely the day an entry was written about, so sharing it
// says nothing. Neither do the words too common to say what a text is about, such as "있는",
// "확인하자", and "무슨" (generic.ts). `@` still finds both in an entry's title and text.
//
// `@` also finds the entries whose title, or a word of its title or cues, starts with what was typed,
// letter by letter: Hangul is compared as its jamo, so "ㅎ", "하", "한", and "하느" all start "하늘",
// as they do while the keyboard is still composing it.
import { disassemble } from 'es-hangul';
import { isGeneric } from './generic.ts';
import type { Entry } from './view.ts';

/** How one entry matched a text: the terms they share, and how well, by BM25 over the room's entries. */
export interface Match {
  entry: Entry;
  /** The distinct terms the text and the entry share. */
  terms: ReadonlyArray<string>;
  score: number;
}

export interface SearchIndex {
  /**
   * The entries for what was typed after `@`, best first: those whose title starts with it, then a
   * word of whose title, then of whose cues, then whose title holds it, then whose text holds it,
   * then those that share a term with it. All of them for ''.
   */
  find(query: string): Array<Entry>;
  /** The entries that share a term with the text, best first. */
  matches(text: string): Array<Match>;
}

/** Text as it is compared: composed, in lower case, with every run of white space as one space. */
export const fold = (text: string): string =>
  text.normalize('NFC').toLowerCase().replace(/\s+/g, ' ').trim();

const WORDS = /[\uAC00-\uD7A3]+|[a-z0-9]+/g;
const isHangul = (word: string) => word >= '\uAC00';

const RELATIVE_TIME = new Set([
  '오늘',
  '내일',
  '어제',
  '어젯',
  '모레',
  '그제',
  '지금',
  '방금',
  '금방',
  '아까',
  '이따',
  '나중',
  '이번',
  '저번',
  '지난',
  '다음',
  '요즘',
]);

/** The terms of a text, one per word that gives one, in order and with repeats. */
export function terms(text: string): Array<string> {
  const words = fold(text).match(WORDS) || [];
  return words.flatMap((word) => {
    if (!isHangul(word)) {
      return word.length >= 3 ? [word] : [];
    }
    const term = word.slice(0, 2);
    return word.length >= 2 && !RELATIVE_TIME.has(term) && !isGeneric(word) ? [term] : [];
  });
}

const K1 = 1.2;
const B = 0.75;

export function indexEntries(entries: ReadonlyArray<Entry>): SearchIndex {
  const documents = entries.map((entry) => {
    const counts = new Map<string, number>();
    const found = `${entry.title} ${entry.body} ${(entry.cues || []).join(' ')}`;
    const all = terms(found);
    all.forEach((term) => counts.set(term, (counts.get(term) || 0) + 1));
    const title = fold(entry.title);
    const titleWords = title.split(' ').map(disassemble);
    const cueWords = fold((entry.cues || []).join(' '))
      .split(' ')
      .map(disassemble);
    return {
      entry,
      counts,
      length: all.length,
      title,
      titleJamo: disassemble(title),
      titleWords,
      cueWords,
      text: fold(found),
    };
  });
  const average =
    documents.reduce((sum, document) => sum + document.length, 0) / (documents.length || 1) || 1;
  const holders = new Map<string, number>();
  documents.forEach((document) =>
    document.counts.forEach((_, term) => holders.set(term, (holders.get(term) || 0) + 1)),
  );

  function matches(text: string): Array<Match> {
    const asked = [...new Set(terms(text))];
    const found = documents.flatMap((document): Array<Match> => {
      const shared = asked.filter((term) => document.counts.has(term));
      if (!shared.length) {
        return [];
      }
      const score = shared.reduce((sum, term) => {
        const count = document.counts.get(term) || 0;
        const held = holders.get(term) || 0;
        const rarity = Math.log(1 + (documents.length - held + 0.5) / (held + 0.5));
        return (
          sum +
          (rarity * count * (K1 + 1)) / (count + K1 * (1 - B + (B * document.length) / average))
        );
      }, 0);
      return [{ entry: document.entry, terms: shared, score }];
    });
    // Array.prototype.sort is stable, so entries that score the same keep the order they were written in.
    return found.sort((a, b) => b.score - a.score);
  }

  return {
    matches,
    find(query) {
      const asked = fold(query);
      if (!asked) {
        return entries.slice();
      }
      const jamo = disassemble(asked);
      const tier = (document: (typeof documents)[number]) =>
        document.titleJamo.startsWith(jamo)
          ? 0
          : document.titleWords.some((word) => word.startsWith(jamo))
            ? 1
            : document.cueWords.some((word) => word.startsWith(jamo))
              ? 2
              : document.title.includes(asked)
                ? 3
                : document.text.includes(asked)
                  ? 4
                  : 5;
      const exact = documents
        .map((document) => ({ entry: document.entry, tier: tier(document) }))
        .filter((each) => each.tier < 5)
        .sort((a, b) => a.tier - b.tier)
        .map((each) => each.entry);
      const seen = new Set(exact);
      return exact.concat(
        matches(query).flatMap((match) => (seen.has(match.entry) ? [] : [match.entry])),
      );
    },
  };
}
