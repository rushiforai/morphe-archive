// The plugin's tables, from which migrations.mjs writes its migrations: what was read of each
// account's history, chats, and replies, so that opening the statistics reads only what is new.
import { index, integer, primaryKey, sqliteTable, text } from 'drizzle-orm/sqlite-core';
import type { Mode } from './breakdown.ts';

/** A row of the usage history. No two of an account have the same time. */
export const charge = sqliteTable(
  'charge',
  {
    account: text('account').notNull(),
    at: integer('at').notNull(),
    kind: text('kind').notNull(),
    title: text('title').notNull(),
    total: integer('total').notNull(),
    thinking: integer('thinking').notNull(),
    wiki: integer('wiki').notNull(),
  },
  (table) => [primaryKey({ columns: [table.account, table.at] })],
);

/** An account whose usage history was read to its end. */
export const historyRead = sqliteTable('history_read', { account: text('account').primaryKey() });

/** A story's reply. A branched chat's copies have the ID of the original. */
export const reply = sqliteTable(
  'reply',
  {
    id: text('id').primaryKey(),
    account: text('account').notNull(),
    story: text('story').notNull(),
    start: integer('start').notNull(),
    modeId: text('mode_id').notNull(),
  },
  (table) => [index('reply_account_start').on(table.account, table.start)],
);

/** How much of a chat's messages was read: all from `oldest` to `newest`. */
export const chatRead = sqliteTable('chat_read', {
  chatId: text('chat_id').primaryKey(),
  /** When the chat last got a message, as Crack gave it at the time of the read. */
  messagedAt: text('messaged_at').notNull(),
  newest: integer('newest').notNull(),
  oldest: integer('oldest').notNull(),
  /** Where the messages before `oldest` go on, or null at the chat's start. */
  cursor: text('cursor'),
});

/** A payment. No two of an account have the same time. */
export const payment = sqliteTable(
  'payment',
  {
    account: text('account').notNull(),
    at: integer('at').notNull(),
    total: integer('total').notNull(),
    status: text('status').notNull(),
  },
  (table) => [primaryKey({ columns: [table.account, table.at] })],
);

/** A story chat, as it was when its account's chats were last listed. */
export const chat = sqliteTable(
  'chat',
  {
    id: text('id').primaryKey(),
    account: text('account').notNull(),
    storyId: text('story_id').notNull(),
    story: text('story').notNull(),
    messagedAt: text('messaged_at').notNull(),
  },
  (table) => [index('chat_account').on(table.account)],
);

/** Which of an account's chats are stored: the pinned ones, and all last used from `oldest` to `newest`. */
export const chatList = sqliteTable('chat_list', {
  account: text('account').primaryKey(),
  newest: integer('newest').notNull(),
  oldest: integer('oldest').notNull(),
  /** Where the chats before `oldest` go on, or null at the list's end. */
  cursor: text('cursor'),
});

/** Crack's prices as an account last read them. */
export const prices = sqliteTable('prices', {
  account: text('account').primaryKey(),
  readAt: integer('read_at').notNull(),
  modes: text('modes', { mode: 'json' }).$type<Array<Mode>>().notNull(),
  notePrice: integer('note_price').notNull(),
});
