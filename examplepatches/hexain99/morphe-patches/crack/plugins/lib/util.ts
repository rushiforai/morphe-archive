// Small helpers every plugin needs, for values whose type nothing guarantees.

/** Whether a value is a plain object, whose properties can be read by name. Arrays are not. */
export function isRecord(value: unknown): value is Record<string, unknown> {
  return value != null && typeof value === 'object' && !Array.isArray(value);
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
    return `Failed query: ${error.query}: ${errorMessage((error as { cause?: unknown }).cause)}`;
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
    if (followed.has(key)) throw new Error('Crack repeated a page of messages');
    followed.add(key);
  };
}

export function sleep(ms: number): Promise<void> {
  return new Promise((resolve) => {
    setTimeout(resolve, ms);
  });
}
