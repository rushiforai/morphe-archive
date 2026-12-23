// Small JSON documents, such as a plugin's settings, by name in the plugin's own database (api.db).
// A plugin that keeps documents exports `documents` from its src/schema.ts, so its migrations create
// the table.
import { eq } from 'drizzle-orm/sql';
import { sqliteTable, text } from 'drizzle-orm/sqlite-core';
import { openDatabase } from './database.ts';
import type { Migration } from './database.ts';

export const documents = sqliteTable('documents', {
  name: text('name').primaryKey(),
  text: text('text').notNull(),
});

export interface Documents {
  /** The document's text, or null when none is stored. */
  read(name: string): Promise<string | null>;
  write(name: string, text: string): Promise<void>;
}

/** A plugin's stored documents, which it can also take away. */
export interface StoredDocuments extends Documents {
  remove(name: string): Promise<void>;
}

/** `migrations` are the plugin's, from its src/migrations.ts. */
export function pluginDocuments(
  db: PalaceDatabase,
  migrations: ReadonlyArray<Migration>,
): StoredDocuments {
  const { orm, ready } = openDatabase(db, migrations);

  return {
    async read(name) {
      await ready;
      const rows = await orm
        .select({ text: documents.text })
        .from(documents)
        .where(eq(documents.name, name));
      return rows.length ? rows[0].text : null;
    },
    async write(name, text) {
      await ready;
      await orm
        .insert(documents)
        .values({ name, text })
        .onConflictDoUpdate({ target: documents.name, set: { text } });
    },
    async remove(name) {
      await ready;
      await orm.delete(documents).where(eq(documents.name, name));
    },
  };
}
