// Everything the injector persists, in the plugin's SQLite database through Drizzle (schema.ts): a
// table for each of its tables (key, value), `state` for the settings and the tables' next numbers,
// and `kv` for the values. All of it is read once at startup and kept in memory; a change schedules
// a save, which writes what changed since the last one in one transaction. A save that fails is tried
// again later, also when nothing else changes.
import { migrate, palaceOrm } from '../../../lib/database.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';
import { sql } from 'drizzle-orm/sql';
import { migrations } from '../migrations.ts';
import { createDatabase, nextIdKey, TABLE_NAMES } from './db.ts';
import type { Database } from './db.ts';
import { packHistory } from './history.ts';
import type { HistoryBinary } from './history.ts';
import { commit, sqlTable, writer } from './sql.ts';
import type { SqlTableName } from './sql.ts';
import { createSettings, createValues, SETTINGS_KEY } from './state.ts';
import type { Settings, Values } from './state.ts';

export interface Store {
  db: Database;
  settings: Settings;
  values: Values;
  /** Reads what the database holds. Rejects when it cannot be read, and saves are then refused. */
  load(): Promise<void>;
  /**
   * Resolves when every change is in the database, trying again what an earlier save failed to store.
   * Rejects with the last save's error, and nothing is then saved until the next change or flush.
   */
  flush(): Promise<void>;
}

const SAVE_DELAY_MS = 250;
/** Far apart, since a save after a failed one writes everything. */
const RETRY_DELAY_MS = 30_000;

export function createStore(
  db: PalaceDatabase,
  binary: HistoryBinary,
  onError: (message: string) => void,
): Store {
  const orm = palaceOrm(db);
  const write = writer(orm);
  let timer: ReturnType<typeof setTimeout> | null = null;
  let retryTimer: ReturnType<typeof setTimeout> | null = null;
  let writing: Promise<void> = Promise.resolve();
  let lastError: unknown = null;
  /** Why the database could not be read. Saving would then store changes to data never loaded. */
  let unreadable: unknown = null;

  function changed(): void {
    if (timer == null) {
      timer = setTimeout(startSave, SAVE_DELAY_MS);
    }
  }

  const tables = createDatabase(changed);
  const settings = createSettings(changed);
  const values = createValues(changed);
  const parts = [tables, settings, values];

  function startSave(): void {
    timer = null;
    if (unreadable) {
      lastError = unreadable;
      onError(
        "Not saving the lore injector's data: it could not be read, and saving would change data that was never loaded",
      );
      return;
    }
    writing = writing.then(async () => {
      try {
        await packHistory(tables, binary);
      } catch (error) {
        onError(
          `Cannot compress the lore history, so it is saved as it is: ${errorMessage(error)}`,
        );
      }
      // Collected when the save starts, so it holds every change made while it waited.
      return commit(
        orm,
        parts.flatMap((part) => part.takeChanges(write)),
      ).then(
        () => {
          lastError = null;
        },
        (error: unknown) => {
          lastError = error;
          // The transaction stored none of it, so the next save stores everything.
          parts.forEach((part) => part.changedAll());
          onError(`Cannot save the lore injector's data: ${errorMessage(error)}`);
          retryTimer ??= setTimeout(() => {
            retryTimer = null;
            changed();
          }, RETRY_DELAY_MS);
        },
      );
    });
  }

  return {
    db: tables,
    settings,
    values,
    async load() {
      /** A table's rows, in the order of their numbers or, in a table of names, the order they came in. */
      const read = (name: SqlTableName) =>
        orm
          .select()
          .from(sqlTable(name))
          .orderBy(sql`rowid`);
      let stored: Array<Array<{ key: string | number; value: unknown }>>;
      try {
        await migrate(db, migrations);
        stored = await Promise.all([read('state'), read('kv'), ...TABLE_NAMES.map(read)]);
      } catch (error) {
        unreadable = error;
        throw new Error(`Cannot read the lore injector's data: ${errorMessage(error)}`);
      }

      const [state, kv, ...rowsOf] = stored;
      const stateOf = new Map(state.map((row) => [String(row.key), row.value]));
      tables.load((name) => {
        const rows = rowsOf[TABLE_NAMES.indexOf(name)].map((row) => row.value);
        // A number is never used again, also when the stored next number is missing.
        const nextId = rows.reduce<number>(
          (next, row) => {
            const key = isRecord(row) ? row.id : undefined;
            return typeof key === 'number' ? Math.max(next, key + 1) : next;
          },
          Number(stateOf.get(nextIdKey(name))) || 1,
        );
        return { rows, nextId };
      });
      settings.load(stateOf.get(SETTINGS_KEY));
      values.load(Object.fromEntries(kv.map((row) => [String(row.key), row.value])));
    },
    async flush() {
      if (timer != null || lastError) {
        clearTimeout(timer ?? undefined);
        startSave();
      }
      await writing;
      if (lastError) {
        clearTimeout(retryTimer ?? undefined);
        retryTimer = null;
        throw lastError instanceof Error ? lastError : new Error(errorMessage(lastError));
      }
    },
  };
}
