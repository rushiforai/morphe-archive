// The plugin's tables, from which migrations.mjs writes its migrations: its documents
// (lib/documents.ts), and what each reply cost.
import { integer, primaryKey, sqliteTable, text } from 'drizzle-orm/sqlite-core';

export { documents } from '../../lib/documents.ts';

/** What a reply that is not looked up again cost, by the chat it was read in. */
export const replyCost = sqliteTable(
  'reply_cost',
  {
    chatId: text('chat_id').notNull(),
    messageId: text('message_id').notNull(),
    /** In crackers. Null for a reply without a charge. */
    cost: integer('cost'),
  },
  (table) => [primaryKey({ columns: [table.chatId, table.messageId] })],
);
