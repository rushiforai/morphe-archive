// The plugin's table, from which migrations.mjs writes its migrations.
import { sqliteTable, text } from 'drizzle-orm/sqlite-core';

/** What the player wrote for a chat mode. A mode without a prompt has no row. */
export const prompt = sqliteTable('prompt', {
  /** The mode's key (modes.ts). */
  mode: text('mode').primaryKey(),
  /** The mode's name when the prompt was written, for one Crack no longer lists. */
  name: text('name').notNull(),
  text: text('text').notNull(),
  /** Which side of what the player typed the prompt goes on. */
  position: text('position').$type<'before' | 'after'>().notNull().default('after'),
});
