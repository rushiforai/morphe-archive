// Drizzle ORM on a plugin's own database (api.db). A plugin declares its tables with Drizzle in
// src/schema.ts, and `npm run migrations` writes the SQL that creates and changes them to
// <id>/drizzle/ and src/migrations.ts, which `openDatabase` applies.
//
// `orm.transaction(async (tx) => ...)` is Palace's transaction (api.db.transaction): `tx` is Drizzle
// on it, and the plugin's other calls wait until it ends. A call through tx that fails dooms it, so
// it rolls back however `work` ends, and transactions do not nest. Writes that need no reads in
// between are cheaper as `batch`: one bridge call, one transaction.
import { drizzle } from 'drizzle-orm/sqlite-proxy';
import type { SqliteRemoteDatabase } from 'drizzle-orm/sqlite-proxy';

/** A migration as drizzle-kit writes it, read by migrations.mjs. */
export interface Migration {
  sql: Array<string>;
  folderMillis: number;
  hash: string;
}

/** Drizzle on a plugin's database, whose `transaction` is Palace's. */
export type Orm = Omit<SqliteRemoteDatabase, 'transaction'> & {
  transaction<T>(work: (tx: Orm) => Promise<T>): Promise<T>;
};

/** Drizzle's own record of the migrations a database has had, as its migrators create it. */
const MIGRATIONS_TABLE =
  'CREATE TABLE IF NOT EXISTS "__drizzle_migrations" (id SERIAL PRIMARY KEY, hash text NOT NULL, created_at numeric)';

const isSqlValue = (value: unknown): value is PalaceSqlValue =>
  value === null ||
  typeof value === 'string' ||
  typeof value === 'number' ||
  typeof value === 'boolean' ||
  value instanceof ArrayBuffer;

/** A query's arguments, which Drizzle leaves untyped. */
function sqlValues(params: ReadonlyArray<unknown>): Array<PalaceSqlValue> {
  return params.map((value) => {
    if (!isSqlValue(value)) {
      throw new TypeError(`SQLite cannot store a ${typeof value}`);
    }
    return value;
  });
}

/** Drizzle on `db`. Values are what SQLite stores: Drizzle passes strings, numbers, and null. */
export function palaceOrm(db: PalaceDatabase): Orm {
  const orm = drizzle(
    async (query, params, method) => {
      // Drizzle's own transactions send these; ours go through db.transaction instead.
      if (/^\s*(begin|savepoint)\b/i.test(query)) {
        throw new Error('Use orm.transaction for a transaction');
      }
      const args = sqlValues(params);
      if (method === 'run') {
        await db.execute(query, args);
        return { rows: [] };
      }
      const rows = await db.values(query, args);
      // Drizzle takes the one row of `get` in place of the rows, and undefined when there is none.
      return { rows: method === 'get' ? rows[0] : rows };
    },
    async (queries) => {
      const read = queries.find((query) => query.method !== 'run');
      if (read) {
        throw new Error(`A batch only writes; it cannot read: ${read.sql}`);
      }
      await db.transaction(
        queries.map(({ sql, params }): PalaceStatement => [sql, sqlValues(params)]),
      );
      return queries.map(() => ({ rows: [] }));
    },
  );
  return Object.assign(orm, {
    transaction: <T>(work: (tx: Orm) => Promise<T>) => db.transaction((tx) => work(palaceOrm(tx))),
  });
}

/**
 * Applies the migrations the database has not had, all in one transaction, as Drizzle's migrators
 * do: those newer than the newest it records. It reads the record in the same transaction, so two
 * that run at once, such as two parts of a plugin opening its database, apply each migration once.
 */
export async function migrate(
  db: PalaceDatabase,
  migrations: ReadonlyArray<Migration>,
): Promise<void> {
  await db.transaction(async (tx) => {
    await tx.execute(MIGRATIONS_TABLE);
    const newest = await tx.values(
      'SELECT created_at FROM "__drizzle_migrations" ORDER BY created_at DESC LIMIT 1',
    );
    const pending = migrations.filter(
      (migration) => !newest.length || Number(newest[0][0]) < migration.folderMillis,
    );
    if (!pending.length) {
      return;
    }
    await tx.transaction(
      pending.flatMap((migration): Array<PalaceStatement> => [
        ...migration.sql.filter((statement) => statement.trim()),
        [
          'INSERT INTO "__drizzle_migrations" ("hash", "created_at") VALUES (?, ?)',
          [migration.hash, migration.folderMillis],
        ],
      ]),
    );
  });
}

/** Drizzle on the plugin's database, and a promise that resolves once its migrations are applied. */
export function openDatabase(
  db: PalaceDatabase,
  migrations: ReadonlyArray<Migration>,
): { orm: Orm; ready: Promise<void> } {
  return { orm: palaceOrm(db), ready: migrate(db, migrations) };
}
