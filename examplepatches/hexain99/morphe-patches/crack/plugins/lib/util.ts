// Small helpers every plugin needs, for values whose type nothing guarantees.

/** Whether a value is a plain object, whose properties can be read by name. Arrays are not. */
export function isRecord(value: unknown): value is Record<string, unknown> {
  return value != null && typeof value === 'object' && !Array.isArray(value);
}

/** Whether a value can be called. Nothing says what it takes or returns. */
export function isFunction(value: unknown): value is (...args: Array<unknown>) => void {
  return typeof value === 'function';
}

/** A text as it is, or '' for a value of any other type. */
export function text(value: unknown): string {
  return typeof value === 'string' ? value : '';
}

/** What a thrown value says, for a log or the user. */
export function errorMessage(error: unknown): string {
  // Drizzle's DrizzleQueryError puts the query's arguments in its message, and those can be secrets
  // the query stores, such as credentials. The query and the error it caused say what failed.
  if (
    error instanceof Error &&
    'params' in error &&
    'query' in error &&
    typeof error.query === 'string'
  ) {
    return `Failed query: ${error.query}: ${errorMessage('cause' in error ? error.cause : undefined)}`;
  }
  return error instanceof Error ? error.message : String(error);
}

/**
 * Records the cursors one paged read follows. Throws when a page points to a cursor the read already
 * followed, since following it again would fetch the same pages forever.
 */
export function cursorTrail(): (cursor: unknown) => void {
  const followed = new Set<string>();
  return (cursor) => {
    const key = String(cursor);
    if (followed.has(key)) {
      throw new Error('Crack repeated a page of messages');
    }
    followed.add(key);
  };
}

/** A count with thousands separators. Hermes's toLocaleString may leave them out. */
export function formatCount(count: number): string {
  return String(count).replace(/\B(?=(\d{3})+(?!\d))/g, ',');
}

/** A time as a file's name has it, in the device's time zone, such as "20261221-1735". */
export function fileStamp(at: Date): string {
  const two = (n: number) => String(n).padStart(2, '0');
  return `${at.getFullYear()}${two(at.getMonth() + 1)}${two(at.getDate())}-${two(at.getHours())}${two(at.getMinutes())}`;
}

export function sleep(ms: number): Promise<void> {
  return new Promise((resolve) => {
    setTimeout(resolve, ms);
  });
}

/** The set with the item added, or without it when it has it. */
export function toggled<T>(set: ReadonlySet<T>, item: T): ReadonlySet<T> {
  const next = new Set(set);
  if (!next.delete(item)) {
    next.add(item);
  }
  return next;
}
