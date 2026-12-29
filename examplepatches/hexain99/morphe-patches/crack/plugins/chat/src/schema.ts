// The plugin's tables, from which migrations.mjs writes its migrations: what each chat chose about
// each contributing plugin (rooms.ts), and the stored messages that hold blocks (messages.ts).
import type { Room } from './api.ts';
import type { Tracked } from './messages.ts';
import { integer, primaryKey, sqliteTable, text, unique } from 'drizzle-orm/sqlite-core';

/** What the player chose about one plugin in one chat. A plugin without a row is as it says itself. */
export const roomPlugin = sqliteTable(
  'room_plugin',
  {
    kind: text('kind').$type<Room['kind']>().notNull(),
    chatId: text('chat_id').notNull(),
    pluginId: text('plugin_id').notNull(),
    /** Its place in the chat's order, from 0 for the one that gets space first. Null when the player never placed it. */
    place: integer('place'),
    /** The player's switch. Null when they never set it. */
    on: integer('on', { mode: 'boolean' }),
  },
  (table) => [primaryKey({ columns: [table.kind, table.chatId, table.pluginId] })],
);

/** A stored message that holds blocks, once per chat: a branch copies messages with their IDs. */
export const message = sqliteTable(
  'message',
  {
    /** Orders the records from the oldest. A record that changes keeps its place. */
    id: integer('id').primaryKey(),
    messageId: text('message_id').notNull(),
    kind: text('kind').$type<Room['kind']>().notNull(),
    chatId: text('chat_id').notNull(),
    /** What the player typed. */
    original: text('original').notNull(),
    /** The blocks the message holds, in the order of their texts. */
    blocks: text('blocks', { mode: 'json' }).$type<Tracked['blocks']>().notNull(),
    /** The message as Crack is last known to have stored it. */
    text: text('text').notNull(),
    /** What the last edit wrote when it failed: the message may read so instead. */
    tried: text('tried', { mode: 'json' }).$type<NonNullable<Tracked['tried']>>(),
    /** In how many of the chat's turns taking a block out has failed since the last edit Crack took. */
    attempts: integer('attempts').notNull(),
  },
  (table) => [unique().on(table.kind, table.chatId, table.messageId)],
);
