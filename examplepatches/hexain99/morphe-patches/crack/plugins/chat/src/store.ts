// The plugin's tables (schema.ts) as rooms.ts and messages.ts store in them.
import type { Room } from './api.ts';
import type { RecordStore } from './messages.ts';
import type { Choice, RoomStore } from './rooms.ts';
import { message, roomPlugin } from './schema.ts';
import type { openDatabase } from '../../lib/database.ts';
import { and, asc, eq } from 'drizzle-orm/sql';

type Database = ReturnType<typeof openDatabase>;

export function roomStore({ orm, ready }: Database): RoomStore {
  return {
    async read() {
      await ready;
      const rows = await orm.select().from(roomPlugin).orderBy(asc(roomPlugin.place));
      const rooms = new Map<string, [Room, Choice]>();
      for (const { kind, chatId, pluginId, place, on } of rows) {
        const key = `${kind}:${chatId}`;
        const [room, choice] = rooms.get(key) ?? [
          { kind, chatId },
          { order: [], on: [], off: [] },
        ];
        rooms.set(key, [
          room,
          {
            order: place === null ? choice.order : [...choice.order, pluginId],
            on: on === true ? [...choice.on, pluginId] : choice.on,
            off: on === false ? [...choice.off, pluginId] : choice.off,
          },
        ]);
      }
      return [...rooms.values()];
    },
    async write({ kind, chatId }, { order, on, off }) {
      await ready;
      const rows = [...new Set([...order, ...on, ...off])].map((pluginId) => ({
        kind,
        chatId,
        pluginId,
        place: order.includes(pluginId) ? order.indexOf(pluginId) : null,
        on: on.includes(pluginId) ? true : off.includes(pluginId) ? false : null,
      }));
      const clear = orm
        .delete(roomPlugin)
        .where(and(eq(roomPlugin.kind, kind), eq(roomPlugin.chatId, chatId)));
      await orm.batch(rows.length ? [clear, orm.insert(roomPlugin).values(rows)] : [clear]);
    },
  };
}

export function recordStore({ orm, ready }: Database): RecordStore {
  return {
    async read() {
      await ready;
      const rows = await orm.select().from(message).orderBy(asc(message.id));
      return rows.map(({ kind, chatId, messageId, original, blocks, text, tried, attempts }) => ({
        room: { kind, chatId },
        messageId,
        original,
        blocks,
        text,
        tried,
        attempts,
      }));
    },
    async write(put, removed) {
      await ready;
      const writes = [
        ...removed.map(({ room, messageId }) =>
          orm
            .delete(message)
            .where(
              and(
                eq(message.kind, room.kind),
                eq(message.chatId, room.chatId),
                eq(message.messageId, messageId),
              ),
            ),
        ),
        ...put.map(({ room, messageId, ...rest }) => {
          const row = { ...room, ...rest };
          // An upsert updates the row in place; INSERT OR REPLACE would move it to the end.
          return orm
            .insert(message)
            .values({ messageId, ...row })
            .onConflictDoUpdate({
              target: [message.kind, message.chatId, message.messageId],
              set: row,
            });
        }),
      ];
      if (writes.length) {
        const [first, ...rest] = writes;
        await orm.batch([first, ...rest]);
      }
    },
  };
}
