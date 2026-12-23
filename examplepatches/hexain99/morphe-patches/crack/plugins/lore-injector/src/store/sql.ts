// The writes the store makes to its tables in the plugin's database (schema.ts), as Drizzle
// statements that one batch runs in one transaction.
import type { Orm } from '../../../lib/database.ts';
import type { BatchItem } from 'drizzle-orm/batch';
import { eq, sql } from 'drizzle-orm/sql';
import * as schema from '../schema.ts';

/** A table of schema.ts by name: one of the injector's tables, `state`, or `kv`. */
export type SqlTableName = Exclude<keyof typeof schema, 'KeyValueTable'>;
export type Write = BatchItem<'sqlite'>;
type Key = string | number;

export interface Writer {
  /** Stores the value under the key, keeping the row's place when it has one. */
  upsert(name: SqlTableName, key: Key, value: unknown): Write;
  insert(name: SqlTableName, key: Key, value: unknown): Write;
  delete(name: SqlTableName, key: Key): Write;
  clear(name: SqlTableName): Write;
}

export const sqlTable = (name: SqlTableName): schema.KeyValueTable => schema[name];

/**
 * The value to store. Drizzle binds null as SQL NULL without encoding it as JSON, which the NOT NULL
 * column refuses, so null is stored as the JSON text it is.
 */
const json = (value: unknown) => (value === null ? sql`'null'` : value);

export function writer(orm: Orm): Writer {
  return {
    upsert(name, key, value) {
      const table = sqlTable(name);
      // An upsert updates the row in place; INSERT OR REPLACE would move it to the end.
      return orm
        .insert(table)
        .values({ key, value: json(value) })
        .onConflictDoUpdate({ target: table.key, set: { value: json(value) } });
    },
    insert: (name, key, value) => orm.insert(sqlTable(name)).values({ key, value: json(value) }),
    delete: (name, key) => orm.delete(sqlTable(name)).where(eq(sqlTable(name).key, key)),
    clear: (name) => orm.delete(sqlTable(name)),
  };
}

/** Runs the writes in one transaction. */
export async function commit(orm: Orm, writes: Array<Write>): Promise<void> {
  if (writes.length) {
    const [first, ...rest] = writes;
    await orm.batch([first, ...rest]);
  }
}
