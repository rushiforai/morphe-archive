// The injector's tables in its database, from which migrations.mjs writes its migrations. Each of
// its tables (store/db.ts) is a table of a key and the row as JSON, in the shape the userscript
// stores it, so a backup passes through unchanged; `state` holds the settings and each numbered
// table's next number, and `kv` the values the userscript keeps in localStorage (store/state.ts).
import { customType, sqliteTable, text } from 'drizzle-orm/sqlite-core';

/**
 * A row's key: a number in a numbered table, where it is SQLite's rowid, so rows read back in the
 * order of their numbers, as from the userscript's IndexedDB; text in the others, read back in the
 * order they were added.
 */
const key = (type: 'integer' | 'text') =>
  customType<{ data: string | number; notNull: true }>({ dataType: () => type })(
    'key',
  ).primaryKey();

function keyValueTable(name: string, keyType: 'integer' | 'text') {
  return sqliteTable(name, {
    key: key(keyType),
    value: text('value', { mode: 'json' }).$type<unknown>().notNull(),
  });
}

export type KeyValueTable = ReturnType<typeof keyValueTable>;

export const entries = keyValueTable('entries', 'integer');
export const packs = keyValueTable('packs', 'text');
export const embeddings = keyValueTable('embeddings', 'integer');
export const workingMemory = keyValueTable('workingMemory', 'text');
export const encounters = keyValueTable('encounters', 'integer');
export const entryVersions = keyValueTable('entryVersions', 'integer');
export const snapshots = keyValueTable('snapshots', 'integer');
/** Never read or written. */
export const cleanupQueue = keyValueTable('cleanupQueue', 'text');
export const state = keyValueTable('state', 'text');
export const kv = keyValueTable('kv', 'text');
