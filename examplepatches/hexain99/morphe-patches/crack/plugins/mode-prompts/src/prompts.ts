// The prompts the player wrote, one for each chat mode. Kept in memory, so a message going out waits
// on nothing, and stored a mode at a time, so an edit never writes over another mode's prompt. Nothing
// is written until the stored prompts were read: opening a settings screen or an edit reads them again.
import type { openDatabase } from '../../lib/database.ts';
import { errorMessage } from '../../lib/util.ts';
import { eq } from 'drizzle-orm/sql';
import type { Mode } from './modes.ts';
import { prompt } from './schema.ts';

export type Prompt = typeof prompt.$inferSelect;

type Edit = Partial<Pick<Prompt, 'text' | 'position'>>;

function edited(
  prompts: ReadonlyMap<string, Prompt>,
  { key, name }: Mode,
  edit: Edit,
): Map<string, Prompt> {
  const before = prompts.get(key);
  return new Map([
    ...prompts,
    [key, { text: '', position: 'after', ...before, mode: key, name, ...edit }],
  ]);
}

export type Prompts = ReturnType<typeof createPrompts>;

export function createPrompts(
  { orm, ready }: ReturnType<typeof openDatabase>,
  failed: (message: string) => void,
) {
  /** By the mode's key. */
  let prompts: ReadonlyMap<string, Prompt> = new Map();
  let loaded = false;
  /** The edits made before the stored prompts were read, to make again on what is read. */
  let early: Array<[mode: Mode, edit: Edit]> = [];
  /** The modes whose prompt is not stored yet, by key. */
  const unsaved = new Set<string>();
  const listeners = new Set<() => void>();

  function change(next: ReadonlyMap<string, Prompt>): void {
    prompts = next;
    listeners.forEach((listener) => listener());
  }

  async function load(): Promise<void> {
    if (loaded) {
      return;
    }
    await ready;
    const rows = await orm.select().from(prompt);
    loaded = true;
    const stored = new Map(rows.map((row) => [row.mode, row]));
    change(early.reduce((current, [mode, edit]) => edited(current, mode, edit), stored));
    early = [];
  }

  async function save(): Promise<void> {
    await load();
    for (const key of unsaved) {
      unsaved.delete(key);
      const row = prompts.get(key);
      await (row?.text.trim()
        ? orm.insert(prompt).values(row).onConflictDoUpdate({ target: prompt.mode, set: row })
        : orm.delete(prompt).where(eq(prompt.mode, key)));
    }
  }

  let work = Promise.resolve();
  function queue(task: () => Promise<void>, failure: string): void {
    work = work.then(task).catch((error: unknown) => failed(`${failure}: ${errorMessage(error)}`));
  }

  const read = () => queue(load, 'Cannot read the prompts');
  read();

  return {
    all: (): ReadonlyArray<Prompt> => [...prompts.values()].filter(({ text }) => text.trim()),
    /** The text as the player wrote it, or '' for a mode without one. */
    textOf: (mode: string): string => prompts.get(mode)?.text ?? '',
    positionOf: (mode: string): Prompt['position'] => prompts.get(mode)?.position ?? 'after',
    /** Reads the stored prompts again if they could not be read. */
    read,
    set(mode: Mode, edit: Edit): void {
      if (!loaded) {
        early.push([mode, edit]);
      }
      unsaved.add(mode.key);
      change(edited(prompts, mode, edit));
      queue(save, 'Cannot save a prompt');
    },
    onChange(listener: () => void): () => void {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
