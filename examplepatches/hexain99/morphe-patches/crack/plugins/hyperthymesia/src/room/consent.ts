// The switches every room shares, stored by name in `setting` and kept in memory so a reply that
// finishes reads them without waiting.
import { inArray } from 'drizzle-orm/sql';
import { setting } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

export interface Switch {
  /** Resolves once the stored value is in memory. It never rejects: what cannot load counts as off. */
  loaded: Promise<void>;
  /** Whether the switch is on. False while the value still loads. */
  on(): boolean;
  /** Stores the value, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  set(on: boolean): Promise<void>;
  /** Calls back when the value changed or loaded. Returns the undo. */
  onChange(listener: () => void): () => void;
}

/** Stores settings by name, replacing what they held. */
export async function storeSettings(orm: Orm, values: Record<string, string>): Promise<void> {
  for (const [name, value] of Object.entries(values)) {
    await orm
      .insert(setting)
      .values({ name, value })
      .onConflictDoUpdate({ target: setting.name, set: { value } });
  }
}

/** Reads settings by name. */
export async function readSettings(
  orm: Orm,
  names: ReadonlyArray<string>,
): Promise<Map<string, string>> {
  const rows = await orm
    .select()
    .from(setting)
    .where(inArray(setting.name, [...names]));
  return new Map(rows.map((row) => [row.name, row.value]));
}

/** A switch that is off until the player turns it on. `ready` resolves once the database can be read. */
export function createSwitch(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
  name: string,
): Switch {
  let value = false;
  const listeners = new Set<() => void>();
  const notify = () => listeners.forEach((listener) => listener());

  const loaded = ready
    .then(() => readSettings(orm, [name]))
    .then(
      (settings) => {
        value = settings.get(name) === '1';
      },
      (error: unknown) =>
        warn(`Cannot read the switch ${name}, so it is off: ${errorMessage(error)}`),
    )
    .then(notify);

  return {
    loaded,
    on: () => value,
    async set(on) {
      await loaded;
      if (value === on) {
        return;
      }
      await storeSettings(orm, { [name]: on ? '1' : '0' });
      value = on;
      notify();
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
