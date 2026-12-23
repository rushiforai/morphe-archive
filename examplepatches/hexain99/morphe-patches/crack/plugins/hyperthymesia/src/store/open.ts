// Opens the plugin's database: foreign keys on, then the migrations.
import { migrations } from '../migrations.ts';
import { openDatabase } from '../../../lib/database.ts';
import type { Orm } from '../../../lib/database.ts';

/**
 * Drizzle on the database, and a promise that resolves once it can be used. The tables rely on
 * foreign keys, which SQLite checks only on a connection that turned them on, and ignores a request
 * to turn on inside a transaction. A query runs outside one, where `execute` would open its own.
 * A database that will not check them is not written to: the promise rejects.
 */
export function openStore(db: PalaceDatabase): { orm: Orm; ready: Promise<void> } {
  const enabled = db
    .query('PRAGMA foreign_keys = ON')
    .then(() => db.values('PRAGMA foreign_keys'))
    .then((rows) => {
      if (rows[0]?.[0] !== 1) {
        throw new Error('SQLite does not check foreign keys on this connection');
      }
    });
  const { orm, ready } = openDatabase(db, migrations);
  return { orm, ready: Promise.all([enabled, ready]).then(() => {}) };
}
