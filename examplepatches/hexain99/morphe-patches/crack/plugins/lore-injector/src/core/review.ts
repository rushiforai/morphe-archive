// What the user reviews of a corrected reply: where it differs from the original, change by change.
import { DELETE, EQUAL, words } from '@lukeed/diff';

/** A stretch of both texts. It is a change where they differ; either side of a change may be empty. */
export interface Part {
  from: string;
  to: string;
}

export interface Review {
  parts: Array<Part>;
  /** Whether so little of the original is left that its changes are better read as two whole texts. */
  rewritten: boolean;
}

export const isChange = (part: Part): boolean => part.from !== part.to;

/** Changes in one sentence with at most this many words between them are one change, as a reworded clause is. */
const MAX_WORDS_BETWEEN = 2;
/** The share of the original that must be left for its changes to be shown one by one. */
const MIN_LEFT = 0.3;

const lengthOf = (text: string) => text.replace(/\s/g, '').length;

function joinsChanges(text: string): boolean {
  const between = text.split(/[\s,~*"'“”‘’]+/).filter(Boolean);
  return !/[\n.!?…]/.test(text) && between.length <= MAX_WORDS_BETWEEN;
}

export function reviewOf(original: string, corrected: string): Review {
  const diff = words(original, corrected);
  const parts: Array<Part> = [];
  let left = 0;
  diff.forEach(([op, text], at) => {
    const last = parts[parts.length - 1];
    const afterChange = parts.length > 0 && isChange(last);
    if (op === EQUAL) {
      left += lengthOf(text);
      if (afterChange && at < diff.length - 1 && joinsChanges(text)) {
        last.from += text;
        last.to += text;
      } else {
        parts.push({ from: text, to: text });
      }
      return;
    }
    const change = op === DELETE ? { from: text, to: '' } : { from: '', to: text };
    if (afterChange) {
      last.from += change.from;
      last.to += change.to;
    } else {
      parts.push(change);
    }
  });
  return { parts, rewritten: left < lengthOf(original) * MIN_LEFT };
}

/** The reply with every change but the refused ones, which are given by their place in `parts`. */
export function resolveParts(parts: Array<Part>, refused: ReadonlySet<number>): string {
  return parts.map((part, at) => (refused.has(at) ? part.from : part.to)).join('');
}

/** Where a sentence ends: at its mark, with a closing quote if there is one, or at a line break. */
const SENTENCE_END = /[.!?…]["'”’*]*(?=\s|$)|\n/;

/** The rest of the sentence a change is in, as the reply would have it now. */
export function sentenceAround(
  parts: Array<Part>,
  at: number,
  refused: ReadonlySet<number>,
): { before: string; after: string } {
  const before = resolveParts(parts.slice(0, at), refused).split(SENTENCE_END);
  const texts = parts.map((part, index) => (refused.has(index) ? part.from : part.to));
  const after = texts.slice(at + 1).join('');
  const end = SENTENCE_END.exec(after);
  return {
    before: before[before.length - 1].trimStart(),
    after: end ? after.slice(0, end.index + end[0].length).trimEnd() : after,
  };
}
