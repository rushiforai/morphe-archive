// Which long-term memories a message calls for, by the words it shares with them: the userscript's
// ranking, which weighs a word by how rare it is among the memories (as BM25 does), by whether it is
// in a memory's title, and by how recently it was said.
import { hasNote } from '../../lib/reply-notes.ts';
import { frame, withoutNotes, writeMemories, writeMemory } from './notes.ts';
import type { Format, Memory } from './notes.ts';
import { NOISE } from './prompts.ts';

const POSTPOSITION =
  /(?:으로부터|으로만|으로도|에게만|이라도|로만|로도|과는|와는|에서만|이라는|한테는|에게서|한테서|에서부터|에서까지|에게는|에게도|께서는|에서는|으로는|이라면|로부터|이라고|이라고는|한테|에게|에서|까지|부터|으로|처럼|보다|한테도|이랑|라고|과의|와의|하고|에는|에도|로는|로서|로써|만을|이나|인가|인데|이야|이다|이며|은|는|이|가|을|를|에|로|의|와|과|도|만|랑|야|아)$/u;
const TOKEN =
  /[가-힣]+|[a-z][a-z\d_-]*|[\p{Script=Han}\p{Script=Hiragana}\p{Script=Katakana}]+|\d{3,5}/gu;

const normal = (text: string) => text.normalize('NFKC').toLowerCase().trim();
const bareOf = (word: string) => word.replace(POSTPOSITION, '');

/** The words of a text that say something, each also without its postposition. */
function wordsOf(text: string, shortNames: ReadonlySet<string>): Array<string> {
  const found: Array<string> = [];
  for (const token of normal(text).match(TOKEN) ?? []) {
    if (token.length > 42 || NOISE.has(token)) {
      continue;
    }
    if (token.length === 1) {
      if (shortNames.has(token)) {
        found.push(token);
      }
      continue;
    }
    const bare = bareOf(token);
    if (bare.length === 1 && shortNames.has(bare)) {
      found.push(bare);
    }
    if (bare.length >= 2 && NOISE.has(bare)) {
      continue;
    }
    found.push(token);
    if (bare !== token && bare.length >= 2) {
      found.push(bare);
    }
  }
  return found;
}

interface Posting {
  /** The memory's place among the memories, newest first. */
  at: number;
  count: number;
  titled: boolean;
}

/** A chat's long-term memories, newest first, by their words. */
export interface MemoryIndex {
  memories: ReadonlyArray<Memory>;
  postings: ReadonlyMap<string, ReadonlyArray<Posting>>;
  /** The memories' titles that are a single letter, which are names. */
  shortNames: ReadonlySet<string>;
  averageLength: number;
}

export function indexOf(memories: ReadonlyArray<Memory>): MemoryIndex {
  const shortNames = new Set(
    memories.map(({ title }) => title).filter((title) => /^[가-힣]$/.test(title)),
  );
  const postings = new Map<string, Array<Posting>>();
  let total = 0;
  memories.forEach((memory, at) => {
    const own = new Map<string, Posting>();
    const postingOf = (word: string) => {
      const posting = own.get(word) ?? { at, count: 0, titled: false };
      own.set(word, posting);
      return posting;
    };
    const text = withoutNotes(memory.summary);
    total += text.length;
    wordsOf(text, shortNames).forEach((word) => postingOf(word).count++);
    wordsOf(memory.title, shortNames).forEach((word) => (postingOf(word).titled = true));
    own.forEach((posting, word) => postings.set(word, [...(postings.get(word) ?? []), posting]));
  });
  return {
    memories,
    postings,
    shortNames,
    averageLength: Math.max(1, total / Math.max(1, memories.length)),
  };
}

/** How much a word counts by where it was said: in the message, then in each message before it. */
const WEIGHTS = [5, 1.6, 1, 0.65, 0.4];
const weightOf = (source: number) => WEIGHTS[source] ?? 0.4 * Math.pow(0.88, source - 4);

export interface Hit {
  memory: Memory;
  at: number;
  score: number;
  /** Whether the message itself calls for it, and not only the messages before. */
  direct: boolean;
  /** The words that called for it, the message's first and the weightiest first. */
  words: ReadonlyArray<string>;
}

/** The memories that share words with the message or the messages before it, newest of those first. */
export function rank(
  index: MemoryIndex,
  message: string,
  history: ReadonlyArray<string>,
  prefix: string,
): Array<Hit> {
  const { memories, postings, shortNames, averageLength } = index;
  /** Where each word was said last. */
  const said = new Map<string, number>();
  [message, ...history].forEach((source, from) => {
    const text = withoutNotes(source, prefix).slice(from ? -1400 : -6000);
    const words = new Set(wordsOf(text, shortNames));
    // A name written with a space in the message may be one word in a memory.
    for (const match of text.matchAll(/(?=([가-힣]{1,12})[ \t]+([가-힣]{1,15}))/gu)) {
      if (match.index && /[가-힣]/.test(text[match.index - 1])) {
        continue;
      }
      const pair = match[1] + match[2];
      [pair, bareOf(pair)].filter((word) => postings.has(word)).forEach((word) => words.add(word));
    }
    for (const word of words) {
      const bare = bareOf(word);
      // A word and the same word without its postposition are one mention.
      const twice = word !== bare && bare.length > 1 && words.has(bare) && postings.has(bare);
      if (postings.has(word) && !said.has(word) && !twice) {
        said.set(word, from);
      }
    }
  });

  const hits = new Map<number, { score: number; words: Array<[string, number, number]> }>();
  const { length } = memories;
  for (const [word, from] of said) {
    const found = postings.get(word) ?? [];
    const rarity = Math.log(1 + (length - found.length + 0.5) / (found.length + 0.5));
    for (const { at, count, titled } of found) {
      const { summary } = memories[at];
      if (!summary || (length > 10 && found.length / length > 0.57 && !titled)) {
        continue;
      }
      const often =
        (2.2 * count) / (count + 1.2 * (0.25 + (0.75 * summary.length) / averageLength));
      const score = weightOf(from) * (rarity * (often + (titled ? 2.8 : 0)) + (titled ? 0.64 : 0));
      const hit = hits.get(at) ?? { score: 0, words: [] };
      hit.score += score;
      hit.words.push([word, from, score]);
      hits.set(at, hit);
    }
  }
  return [...hits]
    .map(([at, { score, words }]): Hit => {
      const direct = words.some(([, from]) => from === 0);
      const counted = words.filter(([, from]) => !direct || from === 0);
      return {
        memory: memories[at],
        at,
        score: counted.length >= 2 ? score * 1.18 : score,
        direct,
        words: words.sort((a, b) => a[1] - b[1] || b[2] - a[2]).map(([word]) => word),
      };
    })
    .sort((a, b) => Number(b.direct) - Number(a.direct) || b.score - a.score || a.at - b.at);
}

export interface RecallOptions extends Format {
  rule: string;
  /** The most memories that go with a message. */
  limit: number;
}

/**
 * The best memories whose framed text is at most `maxLength` long, and that text, with the memories
 * oldest first. Null when none is close enough or fits.
 */
export function recall(
  hits: ReadonlyArray<Hit>,
  options: RecallOptions,
  maxLength: number,
): { text: string; hits: ReadonlyArray<Hit> } | null {
  const textOf = (chosen: ReadonlyArray<Hit>) =>
    frame(
      options.rule,
      writeMemories(
        [...chosen].sort((a, b) => b.at - a.at).map(({ memory }) => memory),
        options,
      ),
    );
  const chosen: Array<Hit> = [];
  const used = new Set<string>();
  for (const hit of hits) {
    if (chosen.length >= options.limit) {
      break;
    }
    const least = hits[0].direct && !hit.direct ? 0.36 : 0.28;
    const summary = normal(hit.memory.summary.replace(/\s+/g, ' '));
    if (
      hit.score < hits[0].score * least ||
      used.has(summary) ||
      hasNote(writeMemory(hit.memory, options)) ||
      textOf([...chosen, hit]).length > maxLength
    ) {
      continue;
    }
    used.add(summary);
    chosen.push(hit);
  }
  return chosen.length ? { text: textOf(chosen), hits: chosen } : null;
}
