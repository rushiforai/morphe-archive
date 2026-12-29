// The plugin's tables (schema.ts) as library.ts stores in them.
import type { openDatabase } from '../../lib/database.ts';
import { eq } from 'drizzle-orm/sql';
import type { WorkStore } from './library.ts';
import { work } from './schema.ts';

type Database = ReturnType<typeof openDatabase>;

export function workStore({ orm, ready }: Database): WorkStore {
  return {
    async read(story) {
      await ready;
      const rows = await orm.select().from(work).where(eq(work.story, story));
      return rows.length ? { ...rows[0], errors: [] } : null;
    },
    async write({ story, name, main, version, docs, foreign, at }) {
      await ready;
      const row = { story, name, main, version, docs, foreign, at };
      await orm.insert(work).values(row).onConflictDoUpdate({ target: work.story, set: row });
    },
    async remove(story) {
      await ready;
      await orm.delete(work).where(eq(work.story, story));
    },
  };
}
