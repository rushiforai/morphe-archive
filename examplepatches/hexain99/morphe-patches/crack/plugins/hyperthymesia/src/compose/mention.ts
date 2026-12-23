// The `@` search token of a draft: an `@` at the start of a word, with what follows it up to the
// cursor. An `@` inside a word, as in an email address, is text like any other.

export interface Mention {
  /** Where the `@` is in the draft. */
  start: number;
  /** Where the token ends: the cursor. */
  end: number;
  /** What was typed after the `@`. */
  query: string;
}

/** The token the cursor is at the end of, or null. `cursor` is an index into the draft. */
export function mentionAt(draft: string, cursor: number): Mention | null {
  const before = draft.slice(0, cursor);
  const start = before.lastIndexOf('@');
  if (start < 0 || (start > 0 && !/\s/.test(before[start - 1]))) {
    return null;
  }
  const query = before.slice(start + 1);
  return /\s/.test(query) ? null : { start, end: cursor, query };
}

/** The draft without the token, and with one space where the token stood between two words. */
export function withoutMention(draft: string, mention: Mention): string {
  const before = draft.slice(0, mention.start);
  const after = draft.slice(mention.end);
  return before && after && /\s$/.test(before) && /^\s/.test(after)
    ? before + after.slice(1)
    : before + after;
}

/**
 * Opens or closes an `@` search at `[start, end]`: removes an active token at a collapsed cursor,
 * or inserts `@` with a leading space when it would otherwise touch the preceding word.
 */
export function toggleMention(
  draft: string,
  start: number,
  end: number,
): { draft: string; cursor: number } {
  const from = Math.max(0, Math.min(start, draft.length));
  const to = Math.max(from, Math.min(end, draft.length));
  const found = from === to ? mentionAt(draft, to) : null;
  if (found) {
    return { draft: withoutMention(draft, found), cursor: found.start };
  }
  const prefix = from > 0 && !/\s/.test(draft[from - 1]) ? ' @' : '@';
  return { draft: draft.slice(0, from) + prefix + draft.slice(to), cursor: from + prefix.length };
}
