import { sleep } from '../../lib/util.ts';

/** The userscript's string hash. Stored rows hold its values, so it must not change. */
export function simpleHash(text: string): string {
  let h = 0;
  for (let i = 0; i < text.length; i++) {
    h = ((h << 5) - h + text.charCodeAt(i)) | 0;
  }
  return h.toString(36);
}

/** Length in code points, the unit the userscript counts Crack's 2,000-character input limit in. */
export function charLen(text: string): number {
  return Array.from(text).length;
}

export { klona as cloneJson } from 'klona/json';

/**
 * Fills each `{name}` placeholder of a prompt template where it first stands. What is filled in is
 * never read as a placeholder or a replacement pattern, so chat text that says "{query}" or "$&"
 * stays as it is.
 */
export function fill(template: string, values: Partial<Record<string, string>>): string {
  const used = new Set<string>();
  return template.replace(/\{([A-Za-z]+)\}/g, (placeholder, name: string) => {
    const value = values[name];
    if (value === undefined || used.has(name)) {
      return placeholder;
    }
    used.add(name);
    return value;
  });
}

export function escapeRegExp(text: string): string {
  return text.replace(/[.*+?^${}()|[\]\\]/g, String.raw`\$&`);
}

/** A copy of the object with only the given keys whose values are defined. */
export function pick<T extends object, K extends keyof T>(
  value: T,
  keys: ReadonlyArray<K>,
): Partial<Pick<T, K>> {
  const out: Partial<Pick<T, K>> = {};
  for (const key of keys) {
    if (value[key] !== undefined) {
      out[key] = value[key];
    }
  }
  return out;
}

/**
 * A queue that runs one task at a time, in the order they were added, each starting at least
 * `spacingMs` after the one before it started. A task added to an idle queue starts at once, and
 * one that fails does not stop the ones after it.
 */
export function serial(spacingMs = 0): <T>(task: () => Promise<T>) => Promise<T> {
  let last: Promise<unknown> = Promise.resolve();
  let waiting = 0;
  let startedAt = 0;
  const done = () => {
    waiting--;
  };
  return (task) => {
    const start = async () => {
      const waitMs = startedAt + spacingMs - Date.now();
      if (waitMs > 0) {
        await sleep(waitMs);
      }
      startedAt = Date.now();
      return task();
    };
    const run = waiting++ ? last.then(start) : start();
    last = run.then(done, done);
    return run;
  };
}
