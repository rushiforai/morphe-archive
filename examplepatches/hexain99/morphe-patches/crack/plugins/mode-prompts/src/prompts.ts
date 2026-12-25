// The prompts the player wrote, one for each chat mode. Kept in memory, so a message going out waits
// on nothing, and stored a mode at a time, so an edit never writes over another mode's prompt.
import type { openDatabase } from '../../lib/database.ts';
import { errorMessage } from '../../lib/util.ts';
import { eq } from 'drizzle-orm/sql';
import type { Mode } from './modes.ts';
import { prompt } from './schema.ts';

export type Prompt = typeof prompt.$inferSelect;

export type Prompts = ReturnType<typeof createPrompts>;

export function createPrompts(
  { orm, ready }: ReturnType<typeof openDatabase>,
  failed: (message: string) => void,
) {
  /** By the mode's key. */
  let prompts: ReadonlyMap<string, Prompt> = new Map();
  const listeners = new Set<() => void>();

  function change(next: ReadonlyMap<string, Prompt>): void {
    prompts = next;
    listeners.forEach((listener) => listener());
  }

  void ready
    .then(() => orm.select().from(prompt))
    .then((rows) => change(new Map([...rows.map((row) => [row.mode, row] as const), ...prompts])))
    .catch((error: unknown) => failed(`Cannot read the prompts: ${errorMessage(error)}`));

  return {
    all: (): ReadonlyArray<Prompt> => [...prompts.values()].filter(({ text }) => text.trim()),
    /** The text as the player wrote it, or '' for a mode without one. */
    textOf: (mode: string): string => prompts.get(mode)?.text ?? '',
    positionOf: (mode: string): Prompt['position'] => prompts.get(mode)?.position ?? 'after',
    set({ key, name }: Mode, edit: Partial<Pick<Prompt, 'text' | 'position'>>): void {
      const row: Prompt = {
        text: '',
        position: 'after',
        ...prompts.get(key),
        mode: key,
        name,
        ...edit,
      };
      change(new Map([...prompts, [key, row]]));
      const write = row.text.trim()
        ? orm.insert(prompt).values(row).onConflictDoUpdate({ target: prompt.mode, set: row })
        : orm.delete(prompt).where(eq(prompt.mode, key));
      void ready
        .then(() => write)
        .catch((error: unknown) => failed(`Cannot save a prompt: ${errorMessage(error)}`));
    },
    onChange(listener: () => void): () => void {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
