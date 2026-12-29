// The plugin's tables, from which migrations.mjs writes its migrations: the wikis it read and
// the settings document.
import type { Work } from './wiki.ts';
import { integer, sqliteTable, text } from 'drizzle-orm/sqlite-core';

export { documents } from '../../lib/documents.ts';

/** A story's wiki, stored only when every page of it was read. */
export const work = sqliteTable('work', {
  story: text('story').primaryKey(),
  name: text('name').notNull(),
  main: text('main').notNull(),
  version: text('version').notNull(),
  docs: text('docs', { mode: 'json' }).$type<Work['docs']>().notNull(),
  foreign: integer('foreign_pages').notNull(),
  at: integer('at').notNull(),
});
